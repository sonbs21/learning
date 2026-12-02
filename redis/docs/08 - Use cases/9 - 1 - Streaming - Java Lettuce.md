# Redis streaming với Lettuce (Redis streaming with Lettuce)

> Nguồn: <https://redis.io/docs/latest/develop/use-cases/streaming/java-lettuce/>
> Xây dựng một pipeline event-streaming dựa trên Redis Streams trong Java với Lettuce

Hướng dẫn này trình bày cách xây dựng một pipeline event-streaming dựa trên Redis trong Java với client library [Lettuce](https://redis.io/docs/latest/develop/clients/lettuce). Nó kèm một web server cục bộ nhỏ được xây dựng trên `com.sun.net.httpserver` của JDK, để bạn có thể sinh (produce) event vào một Redis Stream duy nhất, quan sát hai consumer group độc lập đọc stream đó theo tốc độ riêng của mỗi bên, và khôi phục các lượt giao (delivery) bị kẹt bằng `XAUTOCLAIM` sau khi mô phỏng một consumer bị crash.

## Tổng quan (Overview)

Redis Stream là một log chỉ-ghi-thêm (append-only) gồm các entry field/value, với ID được tạo tự động và có thứ tự theo thời gian. Producer ghi thêm bằng [`XADD`](https://redis.io/docs/latest/commands/xadd); consumer thuộc về các *consumer group* và đọc bằng [`XREADGROUP`](https://redis.io/docs/latest/commands/xreadgroup). Cả group theo dõi chung một con trỏ `last-delivered-id`, và mỗi consumer có danh sách pending-entries (PEL) riêng gồm các message đã được giao cho nó nhưng chưa được xác nhận (acknowledge). Khi một consumer đã xử lý xong một entry, nó gọi [`XACK`](https://redis.io/docs/latest/commands/xack) để xoá entry đó khỏi PEL; các entry bị bỏ không xác nhận quá một ngưỡng thời gian rảnh (idle) có thể được giao lại cho một consumer khoẻ mạnh bằng [`XAUTOCLAIM`](https://redis.io/docs/latest/commands/xautoclaim).

Điều đó mang lại cho bạn:

* Lịch sử có thứ tự, bền vững, mà nhiều consumer group độc lập có thể đọc theo tốc độ riêng
* Phân phối at-least-once, với danh sách pending theo từng consumer và tự động khôi phục consumer bị crash
* Mở rộng theo chiều ngang trong một group — thêm một consumer và Redis tự động chia việc
* Phát lại (replay) bất kỳ khoảng nào bằng [`XRANGE`](https://redis.io/docs/latest/commands/xrange), độc lập với trạng thái consumer group
* Giới hạn thời gian lưu giữ (retention) qua [`XADD MAXLEN ~`](https://redis.io/docs/latest/commands/xadd) hoặc
  [`XTRIM MINID ~`](https://redis.io/docs/latest/commands/xtrim), không cần một job dọn dẹp riêng

Trong ví dụ này, producer ghi thêm các event đơn hàng (`order.placed`, `order.paid`, `order.shipped`, `order.cancelled`) vào một stream duy nhất tại `demo:events:orders`. Hai consumer group đọc cùng stream đó:

* **`notifications`** — hai consumer (`worker-a`, `worker-b`) chia nhau công việc, mô phỏng một pool worker fan-out.
* **`analytics`** — một consumer (`worker-c`) tự xử lý toàn bộ luồng event.

## Cách hoạt động (How it works)

Luồng xử lý như sau:

1. Ứng dụng gọi `stream.produce(eventType, payload)`, chạy [`XADD`](https://redis.io/docs/latest/commands/xadd) với giới hạn xấp xỉ [`MAXLEN ~`](https://redis.io/docs/latest/commands/xadd). Redis gán một ID tự động có thứ tự theo thời gian.
2. Mỗi `ConsumerWorker` chạy một daemon thread lặp [`XREADGROUP`](https://redis.io/docs/latest/commands/xreadgroup) với ID đặc biệt `>` (nghĩa là "giao các entry mà group này chưa giao cho ai") và một timeout chặn ngắn.
3. Sau khi xử lý mỗi entry, consumer gọi [`XACK`](https://redis.io/docs/latest/commands/xack) để Redis có thể bỏ nó khỏi danh sách pending của group.
4. Nếu một consumer bị kill (hoặc crash) trước khi ack, các entry của nó nằm lại trong PEL của group. Một lượt quét [`XAUTOCLAIM`](https://redis.io/docs/latest/commands/xautoclaim) định kỳ giao lại các entry rảnh cho một consumer khoẻ mạnh.
5. Bất kỳ ai — kể cả code nằm ngoài các consumer group — đều có thể đọc lịch sử bằng [`XRANGE`](https://redis.io/docs/latest/commands/xrange) mà không ảnh hưởng tới con trỏ của group nào.

Mỗi consumer group có con trỏ riêng (`last-delivered-id`) và danh sách pending riêng, nên hai group trong demo này xử lý cùng các event mà không cần phối hợp với nhau.

## Helper event-stream (The event-stream helper)

Class `EventStream` bọc các thao tác trên stream
([source](https://github.com/redis/docs/blob/main/content/develop/use-cases/streaming/java-lettuce/EventStream.java)):

```java
import io.lettuce.core.RedisClient;
import io.lettuce.core.RedisURI;
import io.lettuce.core.api.StatefulRedisConnection;

RedisClient client = RedisClient.create(
        RedisURI.builder().withHost("localhost").withPort(6379).build());
StatefulRedisConnection<String, String> connection = client.connect();

EventStream stream = new EventStream(
        connection,
        "demo:events:orders",
        2000L,    // approximate MAXLEN retention guardrail
        5000L);   // XAUTOCLAIM idle threshold (ms)

// Producer
Map<String, String> payload = new LinkedHashMap<>();
payload.put("order_id", "o-1234");
payload.put("customer", "alice");
payload.put("amount", "49.50");
String streamId = stream.produce("order.placed", payload);

// Consumer group + one consumer
stream.ensureGroup("notifications", "0-0");
List<EventStream.Entry> entries = stream.consume(
        "notifications", "worker-a", 10L, 500L);
for (EventStream.Entry entry : entries) {
    handle(entry.fields);                                     // your processing
    stream.ack("notifications", List.of(entry.id));           // XACK
}

// Recover stuck PEL entries by reaping them into a healthy consumer.
// The textbook pattern: each consumer periodically calls XAUTOCLAIM
// with itself as the target and processes whatever it claimed.
// ConsumerWorker.reapIdlePel() wraps that flow; the low-level helper
// stream.autoclaim(group, target, ...) is also available if you want
// to drive XAUTOCLAIM directly.
ConsumerWorker.ReapResult result = workerB.reapIdlePel();
// result.claimed, result.processed, result.deletedIds
// deletedIds are PEL entries whose payload was already trimmed.
// Redis 7+ has already removed those slots from the PEL, so no XACK
// is needed — log them and route to a dead-letter store for audit.

// Replay history (independent of any group's cursor)
for (EventStream.Entry entry : stream.replay("-", "+", 50L)) {
    System.out.println(entry.id + " " + entry.fields);
}
```

Tóm tắt các comment trong code trên:

* Tham số `2000L` là ngưỡng `MAXLEN` xấp xỉ, đóng vai rào chắn giới hạn retention; `5000L` là ngưỡng idle (ms) cho `XAUTOCLAIM`.
* Phần khôi phục: pattern chuẩn là mỗi consumer định kỳ gọi `XAUTOCLAIM` với *chính nó* làm đích, rồi xử lý những gì nó nhận về. `ConsumerWorker.reapIdlePel()` bọc luồng đó; helper cấp thấp `stream.autoclaim(group, target, ...)` cũng có sẵn nếu bạn muốn tự điều khiển `XAUTOCLAIM`.
* `deletedIds` là các entry trong PEL mà payload đã bị cắt bỏ (trim). Redis 7+ đã tự xoá các slot đó khỏi PEL, nên không cần `XACK` — chỉ cần ghi log và chuyển chúng vào một dead-letter store để kiểm toán.
* Phần replay đọc lịch sử, độc lập với con trỏ của mọi group.

### Mô hình dữ liệu (Data model)

Mỗi event là một entry trong stream — một map phẳng gồm các chuỗi field/value — với một ID tự động có thứ tự theo thời gian:

```text
demo:events:orders
  1716998413541-0   type=order.placed     order_id=o-1234   customer=alice  amount=49.50  ts_ms=...
  1716998413542-0   type=order.paid       order_id=o-1234   customer=alice  amount=49.50  ts_ms=...
  1716998413542-1   type=order.shipped    order_id=o-1235   customer=bob    amount=12.00  ts_ms=...
  ...
```

ID có dạng `{milliseconds}-{sequence}`, tăng đơn điệu trong stream, nên bạn có thể truy vấn theo khoảng thời gian thực xấp xỉ mà không cần thêm index. (ID có thứ tự trong một stream, không phải giữa các stream — hai event được ghi vào hai stream khác nhau trong cùng một mili giây có thể có cùng ID.) Bản hiện thực dùng:

* [`XADD`](https://redis.io/docs/latest/commands/xadd) với [`XAddArgs.maxlen(n).approximateTrimming()`](https://github.com/redis/lettuce/) ở mỗi lần ghi thêm, để stream luôn có giới hạn khi nó trôi về phía trước
* [`XREADGROUP`](https://redis.io/docs/latest/commands/xreadgroup) với `XReadArgs.StreamOffset.lastConsumed(...)` (offset `>` trong CLI) cho các lượt giao mới
* [`XACK`](https://redis.io/docs/latest/commands/xack) cho mỗi entry đã xử lý
* [`XAUTOCLAIM`](https://redis.io/docs/latest/commands/xautoclaim) để quét các entry pending đang rảnh sang một consumer khoẻ mạnh
* [`XRANGE`](https://redis.io/docs/latest/commands/xrange) cho phát lại và kiểm toán
* [`XPENDING`](https://redis.io/docs/latest/commands/xpending) để kiểm tra danh sách pending của từng group
* [`XINFO STREAM`](https://redis.io/docs/latest/commands/xinfo-stream),
  [`XINFO GROUPS`](https://redis.io/docs/latest/commands/xinfo-groups) và
  [`XINFO CONSUMERS`](https://redis.io/docs/latest/commands/xinfo-consumers) để quan sát ở mức tổng quan
* [`XTRIM`](https://redis.io/docs/latest/commands/xtrim) để áp dụng retention một cách tường minh

## Sinh event (Producing events)

`produceBatch` xếp hàng nhiều lời gọi `XADD` qua API async của Lettuce. Mỗi lời gọi mang một giới hạn xấp xỉ `MAXLEN ~`, để stream luôn có giới hạn khi nó trôi về phía trước:

```java
public List<String> produceBatch(Iterable<Map.Entry<String, Map<String, String>>> events) {
    RedisAsyncCommands<String, String> async = connection.async();
    List<RedisFuture<String>> futures = new ArrayList<>();
    for (Map.Entry<String, Map<String, String>> event : events) {
        Map<String, String> fields = encodeFields(event.getKey(), event.getValue());
        XAddArgs args = XAddArgs.Builder.maxlen(maxlenApprox).approximateTrimming();
        futures.add(async.xadd(streamKey, args, fields));
    }
    List<String> ids = new ArrayList<>(futures.size());
    for (RedisFuture<String> future : futures) {
        ids.add(future.get());
    }
    return ids;
}
```

Dạng `~` của `MAXLEN` (đặt bằng `approximateTrimming()`) cho phép Redis cắt tại ranh giới của một macro-node, rẻ hơn nhiều so với cắt chính xác, và là thứ bạn muốn khi giới hạn đóng vai *rào chắn* retention chứ không phải ràng buộc kích thước cứng. Với 300 event được sinh ra và `MAXLEN ~ 50`, bạn có thể còn lại 100 entry — Redis đã giải phóng nguyên macro-node cũ nhất rồi dừng. Lệnh `XADD` tiếp theo giữ độ dài ổn định.

Nếu bạn thực sự cần một giới hạn chính xác (hiếm khi), hãy gọi `.exactTrimming()` thay cho `.approximateTrimming()`. Chênh lệch hiệu năng là đáng kể trên các stream bận rộn.

Một điểm riêng của Lettuce về gom lô: pattern "pipeline thực thụ" hiển nhiên gồm `setAutoFlushCommands(false)` + xếp hàng + `flushCommands()` + chờ hàng loạt là **gắn với kết nối** — tắt auto-flush trên kết nối dùng chung sẽ làm đứng mọi thread *khác* đang gửi lệnh sync trên cùng kết nối đó. Trong demo này, vòng lặp `XREADGROUP` của các consumer worker dùng API sync trên cùng kết nối, nên lật cờ auto-flush của kết nối để gom lô produce sẽ làm đóng băng mọi thread consumer cho tới khi lô hoàn tất. Helper tránh điều đó bằng cách để nguyên auto-flush bật; Lettuce vẫn pipeline các lời gọi `XADD` async đã xếp hàng khi chúng đến nhanh hơn độ trễ round trip. Với các lô produce thực sự lớn, bạn sẽ dùng một `RedisClient.connect()` riêng cho producer và chỉ bật/tắt `setAutoFlushCommands(false)` trên *kết nối đó*.

## Đọc bằng consumer group (Reading with a consumer group)

Mỗi consumer trong một group chạy cùng một vòng lặp `XREADGROUP`. Offset `XReadArgs.StreamOffset.lastConsumed(streamKey)` chính là `>` trong CLI — "giao các entry mà group này chưa giao cho *bất kỳ ai*":

```java
public List<Entry> consume(String group, String consumer, long count, long blockMs) {
    XReadArgs.StreamOffset<String> offset =
            XReadArgs.StreamOffset.lastConsumed(streamKey);
    XReadArgs args = XReadArgs.Builder.count(count).block(blockMs);
    List<StreamMessage<String, String>> raw = connection.sync()
            .xreadgroup(Consumer.from(group, consumer), args, offset);
    return toEntries(raw);
}
```

`blockMs` giúp lời gọi hiệu quả ngay cả khi stream đang rảnh: client chờ trên server cho tới khi có entry đến hoặc hết timeout, nên consumer không phải lặp bận (busy-loop).

Đọc với một ID tường minh như `0` (qua `XReadArgs.StreamOffset.from(streamKey, "0")`) làm một việc khác — nó phát lại các entry đã giao cho *chính* tên consumer này (PEL riêng của nó). Đó là đường khôi phục chuẩn khi cùng một consumer khởi động lại: bắt kịp các entry pending của chính nó trước, rồi tiếp tục đọc entry mới. `EventStream` cung cấp việc này dưới tên `consumeOwnPel`.

## Xác nhận entry (Acknowledging entries)

Khi consumer đã xử lý xong một entry, `XACK` báo cho Redis rằng nó có thể bỏ entry đó khỏi danh sách pending của group:

```java
public long ack(String group, Collection<String> ids) {
    if (ids == null || ids.isEmpty()) return 0L;
    Long n = connection.sync().xack(streamKey, group, ids.toArray(new String[0]));
    return n == null ? 0L : n;
}
```

Đây là then chốt của phân phối at-least-once: một entry không bao giờ được ack sẽ nằm lại trong PEL cho tới khi một lượt claim chuyển nó đi nơi khác. Nếu thread consumer của bạn crash giữa lúc xử lý và lúc ack, lượt quét claim tiếp theo sẽ nhặt lại entry đó. Lưu ý duy nhất là retention: `XADD MAXLEN ~` và `XTRIM` có thể giải phóng *payload* của entry ngay cả khi ID của nó vẫn còn trong PEL. Lệnh `XAUTOCLAIM` tiếp theo trả về các ID đó trong danh sách deleted-IDs và xoá chúng khỏi PEL ngay trong cùng lệnh — entry đó không thể thử lại, nên bên gọi nên ghi log và chuyển nó vào một dead-letter store để kiểm toán.

Sự đánh đổi ngược với pub/sub: một consumer chậm hoặc bị crash không làm mất message, nhưng điều đó có nghĩa là hệ thống phía sau của bạn phải idempotent. Nếu bạn xử lý một đơn hàng hai lần vì lần thử đầu chết sau khi đã gây tác dụng phụ nhưng trước khi ack, lần thử thứ hai phải an toàn.

## Nhiều consumer group, một stream (Multiple consumer groups, one stream)

Khác biệt lớn giữa Redis Streams và một job queue là bất kỳ số lượng consumer group độc lập nào cũng có thể đọc cùng một stream. Demo thiết lập hai group trên `demo:events:orders`:

```java
stream.ensureGroup("notifications", "0-0");
stream.ensureGroup("analytics",     "0-0");
```

Mỗi group có con trỏ riêng. Sinh ra 5 event thì `notifications` và `analytics` mỗi bên đều nhận đủ 5, không cần phối hợp giữa chúng. Bên trong `notifications`, công việc được chia giữa `worker-a` và `worker-b`: Redis giao cho mỗi lời gọi `XREADGROUP` những entry chưa được giao cho ai trong group, nên thêm worker thứ hai sẽ nhân đôi thông lượng mà không cần logic cân bằng lại (rebalance) nào.

ID bắt đầu `"0-0"` nghĩa là "giao mọi thứ trong stream từ đầu" — hữu ích trong demo và cho các group mới cần khởi tạo từ lịch sử. Trong production, một group hoàn toàn mới đọc một stream đã tồn tại lâu thường bắt đầu từ `$` ("chỉ các event sau thời điểm này") và dùng [`XRANGE`](https://redis.io/docs/latest/commands/xrange) một cách tường minh nếu cần lịch sử.

## Khôi phục consumer bị crash bằng XAUTOCLAIM (Recovering crashed consumers with XAUTOCLAIM)

Nút "Crash next 3" của demo bảo một consumer được chọn bỏ qua ba lượt giao kế tiếp mà không ack chúng — cùng hiệu ứng với một process worker chết giữa chừng khi đang xử lý message. Các entry đó nằm lại trong PEL của group với bộ đếm số lần giao được tăng lên. Khi chúng đã rảnh ít nhất `claim_min_idle_ms`, bất kỳ consumer khoẻ mạnh nào trong group cũng có thể cứu chúng bằng cách gọi `XAUTOCLAIM` *với chính nó làm đích*. `ConsumerWorker.reapIdlePel` bọc pattern đó
([source](https://github.com/redis/docs/blob/main/content/develop/use-cases/streaming/java-lettuce/ConsumerWorker.java)):

```java
public ReapResult reapIdlePel() {
    EventStream.AutoClaimResult result = stream.autoclaim(
            group, name, 100L, "0-0", 10);
    int processedThisCall = 0;
    for (EventStream.Entry entry : result.claimed) {
        try {
            handleEntry(entry.id, entry.fields);
            processedThisCall += 1;
        } catch (Exception exc) {
            System.err.printf("[%s/%s] reap failed on %s: %s%n",
                    group, name, entry.id, exc.getMessage());
        }
    }
    return new ReapResult(
            result.claimed.size(), processedThisCall, result.deletedIds);
}
```

Helper bên dưới `stream.autoclaim` duyệt từng trang PEL của group bằng con trỏ tiếp tục (continuation cursor) của `XAUTOCLAIM`:

```java
public AutoClaimResult autoclaim(
        String group, String consumer, long pageCount, String startId, int maxPages) {
    List<Entry> claimedAll = new ArrayList<>();
    List<String> deletedAll = new ArrayList<>();
    String cursor = startId == null ? "0-0" : startId;
    String lastCursor = cursor;
    for (int i = 0; i < maxPages; i++) {
        AutoClaimPage page = autoclaimPage(group, consumer, pageCount, cursor);
        claimedAll.addAll(page.claimed);
        deletedAll.addAll(page.deletedIds);
        lastCursor = page.nextCursor;
        if ("0-0".equals(page.nextCursor)) break;
        cursor = page.nextCursor;
    }
    return new AutoClaimResult(claimedAll, deletedAll, lastCursor);
}
```

Một lời gọi `XAUTOCLAIM` quét tối đa `pageCount` entry trong PEL bắt đầu từ `startId`, giao lại những entry đã rảnh ít nhất `min_idle_time` cho consumer được chỉ định, và trả về một con trỏ tiếp tục ở vị trí đầu tiên của reply. Để quét toàn bộ, hãy lặp cho tới khi con trỏ quay về `"0-0"` (kèm lưới an toàn `maxPages` để một lời gọi không độc chiếm một PEL rất lớn). Bộ đếm số lần giao được tăng ở mỗi lần claim — sau vài vòng, bạn có thể dùng nó để phát hiện một message *poison-pill* (message "thuốc độc") làm crash mọi consumer chạm vào nó, và chuyển nó vào một dead-letter stream để entry xấu thôi quay vòng. (Các entry mới vẫn tiếp tục chảy qua poison pill — `XREADGROUP >` vẫn giao việc mới — nhưng việc claim lại entry xấu nhiều lần làm phí thời gian của consumer và khiến PEL lớn hơn mức cần thiết.)

Danh sách `deletedIds` chứa các ID entry trong PEL mà payload trong stream đã bị cắt bỏ vào lúc lệnh claim chạy (thường vì retention `MAXLEN ~` chạy nhanh hơn một consumer chậm). `XAUTOCLAIM` trên Redis 7+ tự xoá các slot lơ lửng đó khỏi PEL, nên bên gọi *không* cần `XACK` chúng — nhưng các entry đó cũng không thể thử lại, nên hãy ghi log và chuyển chúng vào một dead-letter store để kiểm tra offline. Redis 7.0 bổ sung phần tử trả về thứ ba này; vì lý do đó ví dụ yêu cầu Redis 7.0+.

Một điểm kỳ quặc riêng của Lettuce: method có kiểu `xautoclaim` của Lettuce trả về một object `ClaimedMessages` chỉ cung cấp con trỏ tiếp tục và các message đã claim — nó **không** cung cấp slot thứ ba (deleted-IDs). Để giữ hình dạng chuẩn `(cursor, claimed, deletedIds)` mà các client khác trả về, `EventStream.autoclaim` tự dispatch lệnh với một `NestedMultiOutput` và phân tích thủ công cả ba slot. Đó là một chút code lặp lại, nhưng cho tới khi Lettuce mở rộng `ClaimedMessages`, không có cách gọn gàng nào để đọc các deleted ID qua helper có kiểu.

`reapIdlePel` là thao tác nền đúng đắn cho đường khôi phục vì nó claim và xử lý trong một bước: mọi entry mà lời gọi trả về giờ nằm trong PEL của *consumer này*, nên chính consumer đó chịu trách nhiệm xử lý và ack nó. Trong production, mỗi thread consumer chạy `reapIdlePel` định kỳ (vài giây một lần, theo timer) để entry của một consumer bị crash không bao giờ nằm im không ai thấy. Demo cung cấp nó dưới dạng một nút bấm thủ công để bạn kích hoạt việc thu hồi sau khi chờ qua ngưỡng idle.

`XCLAIM` (số ít, không có auto) làm cùng việc đó cho một danh sách ID entry cụ thể mà bạn đã có sẵn — hữu ích khi bạn muốn nhận quyền sở hữu một entry bị kẹt đã biết, hoặc khi cần chuyển PEL của một consumer cụ thể sang một consumer khác (trường hợp mà nút "Remove consumer" của demo xử lý qua `handoverPending`). `XAUTOCLAIM` không lọc được theo consumer nguồn, nên không thể dùng nó để bàn giao theo từng consumer.

## Phát lại bằng XRANGE (Replay with XRANGE)

`XRANGE` đọc một lát cắt lịch sử. Nó hoàn toàn độc lập với mọi consumer group — không con trỏ nào di chuyển, không ack nào xảy ra — nên gọi bao nhiêu lần cũng an toàn, từ bất kỳ process nào:

```java
public List<Entry> replay(String startId, String endId, long count) {
    Range<String> range = Range.create(
            startId == null ? "-" : startId,
            endId == null ? "+" : endId);
    List<StreamMessage<String, String>> raw = connection.sync()
            .xrange(streamKey, range, Limit.from(count));
    return toEntries(raw);
}
```

Các ID đặc biệt `-` và `+` nghĩa là "từ đầu tiên" và "tới cuối cùng". Bạn cũng có thể truyền ID thật (`1716998413541-0`) hoặc chỉ phần mili giây (`1716998413541`, Redis hiểu là "bất kỳ entry nào có timestamp này").

Các trường hợp dùng điển hình:

* **Khởi tạo một projection mới** — đọc toàn bộ stream từ `-` và xây một view dẫn xuất trong một store khác (search index, bảng SQL, một cache khác). Làm việc này qua một consumer group sẽ tiêu thụ các entry; `XRANGE` cho phép làm mà không gây xáo trộn các consumer đang chạy.
* **Kiểm toán hoạt động gần đây** — đọc vài phút gần nhất theo khoảng ID mà không chạm tới con trỏ của group nào.
* **Gỡ lỗi** — lấy một entry cụ thể theo ID, hoặc một khoảng hẹp quanh timestamp của một sự cố, để xem chính xác producer đã ghi gì.

## Thread consumer worker (The consumer worker thread)

`ConsumerWorker` bọc vòng lặp `XREADGROUP` → xử lý → `XACK` trong một daemon thread:

```java
private void run() {
    while (!stopRequested) {
        if (paused) {
            sleepQuietly(50L);
            continue;
        }
        List<EventStream.Entry> entries;
        try {
            entries = stream.consume(group, name, 10L, 500L);
        } catch (Exception exc) {
            System.err.printf("[%s/%s] read failed: %s%n",
                    group, name, exc.getMessage());
            sleepQuietly(500L);
            continue;
        }
        if (entries == null || entries.isEmpty()) continue;
        for (EventStream.Entry entry : entries) {
            dispatch(entry.id, entry.fields);
        }
    }
}
```

`dispatch` hoặc ack (đường bình thường), hoặc — khi demo yêu cầu worker "crash" — bỏ qua entry và tăng một bộ đếm, để giao diện có thể hiển thị những gì đang nằm trong PEL chờ được claim.

Việc khôi phục các entry bị kẹt trong PEL — của consumer này sau khi khởi động lại, hoặc của consumer khác sau khi crash — chạy qua một method `reapIdlePel` riêng thay vì qua vòng lặp đọc. Method đó gọi `XAUTOCLAIM` với consumer này làm đích, rồi xử lý những gì đã claim theo cùng luồng như entry mới. Đây là pattern chuẩn của Streams: mỗi consumer tự là bên thu hồi của mình, chạy `XAUTOCLAIM(self)` định kỳ (hoặc theo yêu cầu) để entry của một consumer bị crash không bao giờ nằm im trong PEL. Nút "XAUTOCLAIM to selected" của demo gọi `reapIdlePel` trên consumer được chọn; trong production bạn sẽ chạy nó từ một timer vài giây một lần.

Lưu ý rằng vòng lặp đọc chính của worker cố ý *không* đọc PEL của chính nó ở mỗi vòng (helper `consumeOwnPel` tồn tại cho trường hợp khôi phục tường minh). Giao lại mọi entry pending ở mỗi vòng lặp sẽ *đặt lại bộ đếm idle của chúng về 0* mỗi lần, khiến các entry bị crash mãi mãi nằm dưới ngưỡng `XAUTOCLAIM`. Dùng `XAUTOCLAIM(self)` làm thao tác khôi phục — vốn chỉ kích hoạt với các entry rảnh lâu hơn `min_idle_time` — tránh được toàn bộ nhóm lỗi đó.

Các cần gạt pause và crash chỉ tồn tại cho demo. Một consumer thực tế chỉ là vòng lặp đọc-xử lý-ack — mọi thứ khác trong class này là phần đo đạc (instrumentation).

## Điều kiện tiên quyết (Prerequisites)

* Redis 7.0 trở lên. `XAUTOCLAIM` được bổ sung từ Redis 6.2, nhưng reply của nó có thêm phần tử thứ ba (danh sách deleted ID) từ 7.0; ví dụ dựa vào hình dạng đó.
* JDK 17 trở lên (demo dùng text block của Java cho HTML viết inline).
* File JAR của Lettuce (cùng các dependency Netty + Reactor của nó) nằm trên classpath. Lấy chúng từ
  [Maven Central](https://repo1.maven.org/maven2/io/lettuce/lettuce-core/),
  hoặc qua Maven/Gradle trong một project.

Nếu Redis server của bạn chạy ở nơi khác, hãy khởi động demo với `--redis-host` và `--redis-port`.

## Chạy demo (Running the demo)

### Lấy các file source (Get the source files)

Demo gồm ba file Java. Tải chúng từ [thư mục source `java-lettuce`](https://github.com/redis/docs/tree/main/content/develop/use-cases/streaming/java-lettuce) trên GitHub, hoặc lấy bằng `curl`:

```bash
mkdir streaming-demo && cd streaming-demo
BASE=https://raw.githubusercontent.com/redis/docs/main/content/develop/use-cases/streaming/java-lettuce
curl -O $BASE/EventStream.java
curl -O $BASE/ConsumerWorker.java
curl -O $BASE/DemoServer.java
```

Lúc chạy, Lettuce cần Netty, Reactor và một vài file jar khác, và `javac` cũng như `java` cần chúng nằm trên classpath. Cách đơn giản nhất để gom chúng lại là dùng Maven. Trong thư mục demo, tạo một file `pom.xml` tối giản, rồi copy các dependency của nó vào một thư mục `lib/` cục bộ:

```bash
cat > pom.xml <<'EOF'
<project xmlns="http://maven.apache.org/POM/4.0.0">
  <modelVersion>4.0.0</modelVersion>
  <groupId>demo</groupId>
  <artifactId>demo</artifactId>
  <version>1</version>
  <dependencies>
    <dependency>
      <groupId>io.lettuce</groupId>
      <artifactId>lettuce-core</artifactId>
      <version>7.9.0.RELEASE</version>
    </dependency>
  </dependencies>
</project>
EOF
mvn -q dependency:copy-dependencies -DoutputDirectory=lib
```

### Khởi động demo server (Start the demo server)

Từ thư mục demo:

```bash
javac -cp 'lib/*' EventStream.java ConsumerWorker.java DemoServer.java
java -cp '.:lib/*' DemoServer
```

Bạn sẽ thấy:

```text
Deleting any existing data at key 'demo:events:orders' for a clean demo run (pass --no-reset to keep it).
Redis streaming demo server listening on http://127.0.0.1:8784
Using Redis at localhost:6379 with stream key 'demo:events:orders' (MAXLEN ~ 2000)
Seeded 3 consumer(s) across 2 group(s)
```

Mặc định, demo xoá key stream đã cấu hình lúc khởi động, để mỗi lần chạy bắt đầu từ trạng thái sạch. Truyền `--no-reset` để giữ dữ liệu đang có tại key (hữu ích khi chạy lại trên cùng stream để kiểm tra trạng thái trước đó), hoặc `--stream-key <name>` để trỏ demo sang một key hoàn toàn khác. Các flag khác được hỗ trợ: `--port`, `--redis-host`, `--redis-port`, `--maxlen`, `--claim-idle-ms`.

Mở [http://127.0.0.1:8784](http://127.0.0.1:8784) trong trình duyệt. Bạn có thể:

* **Produce** bất kỳ số lượng event nào thuộc một loại được chọn (hoặc loại ngẫu nhiên). Quan sát độ dài stream tăng lên và phần đuôi được cập nhật.
* Xem từng **consumer group**: `last-delivered-id` của nó, kích thước danh sách pending, và các consumer bên trong. Mỗi consumer hiển thị số đã xử lý, số pending và thời gian idle.
* **Thêm hoặc bớt** consumer trong một group khi đang chạy, để thấy Redis chia việc theo cấu hình mới.
* Nhấn **Crash next 3** trên một consumer để bỏ qua ba lượt giao kế tiếp của nó — cùng hiệu ứng với một process worker chết sau `XREADGROUP` nhưng trước `XACK`. Quan sát khung **Pending entries (XPENDING)** đầy lên.
* Chờ cho tới khi thời gian idle vượt ngưỡng (mặc định 5000 ms), chọn một consumer đích khoẻ mạnh, và nhấn **XAUTOCLAIM to selected** — các entry bị kẹt được giao lại và bộ đếm số lần giao tăng lên.
* **Replay (XRANGE)** bất kỳ khoảng nào để xác nhận toàn bộ lịch sử độc lập với trạng thái consumer group.
* **XTRIM** với `MAXLEN` xấp xỉ để giới hạn retention. Lưu ý rằng cắt xấp xỉ chỉ giải phóng nguyên macro-node — `MAXLEN ~ 50` trên một stream nhỏ có thể không xoá gì; trên một stream 300 entry nó thường dừng ở khoảng 100.
* Nhấn **Reset demo** để xoá stream và tạo lại các group mặc định.

## Sử dụng trong production (Production usage)

### Chọn retention theo độ dài hoặc theo ID tối thiểu (Pick retention by length or by minimum ID)

Demo dùng `MAXLEN ~` ở mỗi `XADD`. Có hai phương án khác đáng cân nhắc:

* `MINID ~ <id>` — chỉ giữ các entry mới hơn một ID. Nếu bạn muốn "24 giờ gần nhất", hãy tính mốc thời gian thực và gọi `stream.trimMinid(...)` (hoặc `XTRIM MINID ~ <ms>-0`). Đây là pattern đúng khi retention bị giới hạn theo thời gian.
* Không giới hạn ở `XADD` cộng với một job `XTRIM` định kỳ — hữu ích nếu producer của bạn rất bận và phần việc ở mỗi `XADD` phải giữ tối thiểu, hoặc nếu quy tắc retention phức tạp (một process riêng còn có thể tính đến độ trễ của consumer group).

Trong cả ba trường hợp, việc cắt mặc định là xấp xỉ. Chỉ dùng cắt chính xác (`.exactTrimming()`) khi bạn thực sự cần con số chính xác.

### Đừng để độ trễ của consumer group âm thầm tăng (Don't let consumer-group lag silently grow)

`XINFO GROUPS` báo cáo `lag` của mỗi group (số entry group chưa đọc) và `pending` (số entry đã giao nhưng chưa ack). Trong production, hãy cảnh báo khi một trong hai vượt ngưỡng — số pending tăng đều thường có nghĩa là consumer đang crash mà không có `XAUTOCLAIM` chạy, còn lag tăng nghĩa là consumer không theo kịp producer.

Điều tương tự áp dụng bên trong một group: `XINFO CONSUMERS` báo cáo số pending và thời gian idle theo từng consumer, để bạn phát hiện một consumer chậm đang giữ những entry mà phần còn lại của group đang chờ.

### Viết logic consumer idempotent (Make consumer logic idempotent)

`XAUTOCLAIM` có thể giao lại một entry cho một consumer khác sau khi crash. Nếu việc xử lý của bạn có tác dụng phụ (gửi email, trừ tiền thẻ, cập nhật store phía sau), hãy đảm bảo cùng một entry được xử lý hai lần cho ra cùng kết quả — dùng idempotency key, upsert có kiểm tra điều kiện, hoặc một bảng chặn xử lý-một-lần-theo-id. Bản thân Redis Streams không thể cho bạn ngữ nghĩa exactly-once.

### Giới hạn bộ đếm số lần giao như một tín hiệu poison-pill (Bound the delivery counter as a poison-pill signal)

`XPENDING` trả về số lần giao của mỗi entry, tăng ở mỗi lần claim. Nếu một entry đã được giao (và bị bỏ) nhiều lần, consumer kế tiếp khó có khả năng làm tốt hơn. Sau một ngưỡng nào đó — chẳng hạn `deliveries >= 5` — hãy chuyển entry vào một *dead-letter stream*, ack nó trên group gốc, và phát cảnh báo. Các entry mới vẫn chảy qua poison pill (`XREADGROUP >` vẫn giao việc mới), nhưng việc claim lại entry xấu nhiều lần làm phí thời gian của consumer và khiến PEL lớn hơn mức cần thiết — không có ngưỡng DLQ, nó còn có thể từ từ kích hoạt các cảnh báo về retention/lag.

### Phân vùng theo tenant hoặc thực thể để mở rộng (Partition by tenant or entity for scale)

Một Redis Stream là một key duy nhất, và trên Redis Cluster một key duy nhất nằm trên một shard duy nhất. Nếu thông lượng của bạn vượt quá khả năng của một shard, hãy phân vùng stream — ví dụ theo tenant ID (`events:orders:{tenant_a}`, `events:orders:{tenant_b}`) — để các tenant khác nhau rơi vào các shard khác nhau. Hash-tag (`{tenant_a}`) giữ mọi stream liên quan trên cùng một shard nếu bạn cần thao tác nguyên tử trên nhiều stream.

Phân vùng theo thực thể (`events:order:{order_id}`) là pattern chuẩn khi bạn coi stream của mỗi thực thể là log event-sourcing của thực thể đó: mọi thay đổi trạng thái của một đơn hàng nằm trên stream riêng của nó, và kích thước stream cũng bị giới hạn bởi vòng đời của thực thể.

### Dùng pool consumer riêng cho mỗi group (Use a separate consumer pool per group)

Demo chạy mọi consumer trong một process. Trong production, mỗi consumer group thường là một deployment riêng — pool pod hoặc VM riêng — để một projection chậm trong `analytics` không thể kéo các worker của `notifications` ra khỏi stream của chúng. Mỗi pod chạy một thread consumer cho mỗi lõi CPU, với `XAUTOCLAIM` hoặc được nhúng trong vòng lặp consumer (cứ N lượt đọc thì claim các entry rảnh về cho chính mình) hoặc được chạy bởi một reaper riêng.

### Đừng đọc bằng XREAD (không có group) rồi cố ack (Don't read with XREAD (no group) and then try to ack)

`XREAD` và `XREADGROUP` là hai cơ chế khác nhau. `XREAD` là kiểu đọc theo đuôi log, không có trạng thái consumer group — entry không được thêm vào PEL nào, và bạn không thể `XACK` chúng. Nếu bạn muốn phân phối at-least-once và khôi phục khi crash, bạn phải đọc qua một consumer group.

`XREAD` vẫn hữu ích cho các client chỉ đọc theo đuôi (một UI stream event, một debugger, một công cụ dòng lệnh kiểu `tail -f`). Nó chỉ không thuộc đường at-least-once.

### Dùng kết nối riêng (hoặc pool) cho các lô produce (Use a dedicated connection (or a pool) for batched produces)

Demo dùng chung một `StatefulRedisConnection` giữa các HTTP handler và các thread consumer. Lettuce thread-safe với từng lệnh riêng lẻ, nhưng `setAutoFlushCommands(false)` có hiệu lực **trên toàn kết nối**: tắt auto-flush để một lô async có thể flush trong một round trip sẽ làm đứng mọi thread khác đang thực hiện lệnh trên cùng kết nối — và các lời gọi sync trên những thread đó sẽ âm thầm treo cho tới khi có thứ khác kích hoạt flush. Vì vậy `produceBatch` của helper để nguyên auto-flush bật và dựa vào việc Lettuce tự nhiên pipeline các lượt ghi đến nhanh hơn RTT. Với các lô produce lớn, hãy dùng [`ConnectionPoolSupport`](https://github.com/redis/lettuce/wiki/Connection-Pooling) (hoặc một `RedisClient.connect()` thứ hai dành riêng cho producer) và chỉ bật/tắt `setAutoFlushCommands(false)` trên kết nối chuyên dụng đó.

Nếu bạn trộn `setAutoFlushCommands(false)` với API **sync** trên cùng kết nối, lời gọi sẽ deadlock âm thầm — mỗi lời gọi sync chờ future của chính nó, và khi auto-flush tắt thì các future đó không bao giờ hoàn tất. Luôn dùng API async (`connection.async()`) bên trong khoảng tắt auto-flush và chờ các future hàng loạt; khôi phục auto-flush về `true` trong một khối `finally`.

### Kiểm tra trực tiếp stream bằng redis-cli (Inspect the stream directly with redis-cli)

Khi test hoặc xử lý sự cố, hãy kiểm tra trực tiếp stream để xác nhận trạng thái consumer đúng như bạn mong đợi:

```bash
# Stream summary
redis-cli XLEN demo:events:orders
redis-cli XINFO STREAM demo:events:orders

# Group cursors and pending counts
redis-cli XINFO GROUPS demo:events:orders

# Consumers within a group
redis-cli XINFO CONSUMERS demo:events:orders notifications

# Pending entries with idle time and delivery count
redis-cli XPENDING demo:events:orders notifications - + 20

# Tail the stream live (no consumer-group state — like tail -f)
redis-cli XREAD BLOCK 0 STREAMS demo:events:orders '$'

# Replay a range
redis-cli XRANGE demo:events:orders - + COUNT 50
```

(Lần lượt: tóm tắt stream; con trỏ và số pending của các group; các consumer trong một group; các entry pending kèm thời gian idle và số lần giao; theo dõi đuôi stream trực tiếp — không có trạng thái consumer group, giống `tail -f`; và phát lại một khoảng.)

Nếu `lag` của một group đang tăng trong khi thời gian `idle` của các consumer ngắn, thì consumer vẫn khoẻ nhưng producer đang vượt nhanh hơn chúng — hãy thêm consumer. Nếu `pending` đang tăng trong khi `lag` nhỏ, thì consumer đang *nhận* entry nhưng không *ack* chúng — hoặc chúng đang crash giữa chừng khi xử lý message, hoặc logic ack của bạn có lỗi.

## Tìm hiểu thêm (Learn more)

Ví dụ này dùng các lệnh Redis sau:

* [`XADD`](https://redis.io/docs/latest/commands/xadd) để ghi thêm một event với giới hạn `MAXLEN` xấp xỉ.
* [`XREADGROUP`](https://redis.io/docs/latest/commands/xreadgroup) để đọc entry mới cho một consumer trong một group.
* [`XACK`](https://redis.io/docs/latest/commands/xack) để xác nhận một entry đã xử lý.
* [`XAUTOCLAIM`](https://redis.io/docs/latest/commands/xautoclaim) để giao lại các entry pending đang rảnh cho một consumer khoẻ mạnh.
* [`XRANGE`](https://redis.io/docs/latest/commands/xrange) cho phát lại và kiểm toán, độc lập với trạng thái consumer group.
* [`XPENDING`](https://redis.io/docs/latest/commands/xpending) để kiểm tra danh sách pending của từng group kèm thời gian idle và số lần giao.
* [`XTRIM`](https://redis.io/docs/latest/commands/xtrim) để áp dụng retention một cách tường minh.
* [`XGROUP CREATE`](https://redis.io/docs/latest/commands/xgroup-create) và
  [`XGROUP DELCONSUMER`](https://redis.io/docs/latest/commands/xgroup-delconsumer) để quản lý group và consumer.
* [`XINFO STREAM`](https://redis.io/docs/latest/commands/xinfo-stream),
  [`XINFO GROUPS`](https://redis.io/docs/latest/commands/xinfo-groups) và
  [`XINFO CONSUMERS`](https://redis.io/docs/latest/commands/xinfo-consumers) để quan sát.

Xem [hướng dẫn Lettuce](https://redis.io/docs/latest/develop/clients/lettuce) để có tham chiếu đầy đủ về client, và [tổng quan về Streams](https://redis.io/docs/latest/develop/data-types/streams) để hiểu sâu hơn mô hình khái niệm — consumer group, PEL, ngữ nghĩa claim, stream có giới hạn, và những khác biệt so với partition của Kafka.

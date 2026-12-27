# Redis pub/sub messaging với Java (Lettuce)

> Nguồn: <https://redis.io/docs/latest/develop/use-cases/pub-sub/java-lettuce/>
> Hiện thực một bộ phát tin pub/sub dựa trên Redis trong Java với Lettuce

Hướng dẫn này trình bày cách hiện thực một bộ phát tin (broadcaster) pub/sub dựa trên Redis trong Java với client library [Lettuce](https://redis.io/docs/latest/develop/clients/lettuce). Nó kèm một web server cục bộ nhỏ được xây dựng trên `com.sun.net.httpserver` của JDK, để bạn có thể publish message lên các channel có tên, thêm và bớt subscriber ngay khi đang chạy, và quan sát Redis phân phát (fan out) từng message tới mọi listener quan tâm.

## Tổng quan (Overview)

Pub/sub cho phép ứng dụng phát các event — tin nhắn chat, tín hiệu vô hiệu hoá cache, cập nhật trạng thái online (presence), thông báo — tới nhiều consumer mà không phải nối dây từng cặp. Publisher chỉ định một *channel*; mọi client đang subscribe channel đó sẽ nhận được message, theo đúng thứ tự publish, với độ trễ phân phát dưới một mili giây.

Điều đó mang lại cho bạn:

* Phân phối event nhiều-tới-nhiều mà không tốn chi phí lưu trữ message trong Redis
* Subscription khớp chính xác (`SUBSCRIBE orders:new`) cho các topic đã biết
* Subscription theo pattern (`PSUBSCRIBE notifications:*`) cho cả một cây phân cấp topic
* Quan sát trực tiếp trạng thái phía server qua `PUBSUB CHANNELS`, `PUBSUB NUMSUB` và `PUBSUB NUMPAT`
* Phân phối at-most-once (nhiều nhất một lần): subscriber nào đang offline lúc message được publish sẽ bỏ lỡ nó, nên trạng thái cần bền vững phải nằm trong key hoặc Stream, không phải trong chính channel pub/sub

Trong ví dụ này, phía publisher gọi `PUBLISH` với phần thân được mã hoá JSON và đếm số subscriber mà Redis báo đã phân phát tới. Mỗi subscriber trong process sở hữu kết nối pub/sub riêng và một listener của Lettuce, chuyển các message đến vào một callback.

## Cách hoạt động (How it works)

Luồng xử lý như sau:

1. Ứng dụng gọi `hub.subscribe(name, channels)` hoặc `hub.psubscribe(name, patterns)`
2. Helper mở một `StatefulRedisPubSubConnection` chuyên dụng, gắn một `RedisPubSubListener`, và gửi `SUBSCRIBE` hoặc `PSUBSCRIBE` trên kết nối đó
3. Ứng dụng (hoặc một process khác) gọi `hub.publish(channel, message)`
4. Redis phân phát message qua socket đang mở của mọi client đã subscribe
5. Listener của mỗi subscriber bọc message thô thành một `ReceivedMessage`, thêm nó vào ring buffer riêng của subscriber đó, và tăng bộ đếm số message đã nhận
6. Publisher nhận lại từ `PUBLISH` một số nguyên là số subscriber, tức số client mà Redis đã phân phát tới ngay tại thời điểm đó

Subscription theo pattern khớp channel bằng glob (`*`, `?`, `[abc]`). Một message khớp với cả một subscription chính xác lẫn một subscription theo pattern sẽ được phân phát hai lần — một lần qua `RedisPubSubListener.message(channel, msg)` và một lần qua `RedisPubSubListener.message(pattern, channel, msg)`.

## Helper pub/sub hub (The pub/sub hub helper)

Class `RedisPubSubHub` bọc các thao tác publish, subscribe và quan sát trạng thái
([source](https://github.com/redis/docs/blob/main/content/develop/use-cases/pub-sub/java-lettuce/RedisPubSubHub.java)):

```java
import io.lettuce.core.RedisClient;
import io.lettuce.core.RedisURI;
import io.lettuce.core.api.StatefulRedisConnection;

import java.util.Arrays;

RedisClient client = RedisClient.create(
    RedisURI.builder().withHost("localhost").withPort(6379).build());
StatefulRedisConnection<String, String> connection = client.connect();
RedisPubSubHub hub = new RedisPubSubHub(client, connection);

// Exact-match subscriber.
hub.subscribe("orders-listener", Arrays.asList("orders:new"));

// Pattern subscriber covering an entire topic hierarchy.
hub.psubscribe("all-notifications", Arrays.asList("notifications:*"));

// Publish — returns Redis' delivered count for this PUBLISH.
java.util.Map<String, Object> payload = new java.util.LinkedHashMap<>();
payload.put("order_id", 42);
payload.put("total", 199.0);
int delivered = hub.publish("orders:new", payload);
System.out.printf("Redis delivered to %d subscriber(s)%n", delivered);

// Look at what each subscriber received.
for (RedisPubSubHub.Subscription sub : hub.subscriptions()) {
    System.out.println(sub.name() + " " + sub.receivedTotal() + " messages");
    for (RedisPubSubHub.ReceivedMessage m : sub.messages(5)) {
        System.out.println("  " + m.channel + " " + m.payload);
    }
}

hub.unsubscribe("orders-listener");
hub.shutdown();  // closes every remaining subscription
connection.close();
client.shutdown();
```

### Mô hình dữ liệu (Data model)

Pub/sub không chiếm chỗ nào trong keyspace của Redis — channel là các mục định tuyến phía server, không phải giá trị được lưu trữ. Hub tự giữ sổ sách của nó trong bộ nhớ process:

```text
RedisPubSubHub                                    (in-process)
  subscriptions             Map<String, Subscription>
  publishedTotal            AtomicLong
  deliveredTotal            AtomicLong
  channelPublished          Map<channel, Long>

Subscription                                      (in-process, one per subscriber)
  name                      String
  targets                   List<channel | pattern>
  isPattern                 boolean
  buffer                    Deque<ReceivedMessage>      (capped, default 50)
  received                  long
  psConnection              StatefulRedisPubSubConnection<String, String>
  listener                  RedisPubSubListener<String, String>
```

(`in-process` nghĩa là nằm trong bộ nhớ process; mỗi subscriber có một `Subscription`; `buffer` bị giới hạn kích thước, mặc định 50.)

Bản hiện thực dùng:

* [`PUBLISH`](https://redis.io/docs/latest/commands/publish) để phân phát một message mã hoá JSON tới mọi subscriber của một channel
* [`SUBSCRIBE`](https://redis.io/docs/latest/commands/subscribe) cho các subscriber khớp chính xác
* [`PSUBSCRIBE`](https://redis.io/docs/latest/commands/psubscribe) cho các subscriber theo pattern kiểu glob
* [`PUBSUB CHANNELS`](https://redis.io/docs/latest/commands/pubsub-channels) để liệt kê các channel có ít nhất một subscriber khớp chính xác đang hoạt động
* [`PUBSUB NUMSUB`](https://redis.io/docs/latest/commands/pubsub-numsub) để đếm số subscriber theo từng channel
* [`PUBSUB NUMPAT`](https://redis.io/docs/latest/commands/pubsub-numpat) để đếm số subscription theo pattern đang hoạt động trên toàn server
* Interface `RedisPubSubListener` của Lettuce để điều phối message mà không phải tự viết vòng lặp thread — message được giao trên một thread event-loop của Netty

## Publish message (Publishing messages)

`publish()` mã hoá JSON phần thân message, gọi `PUBLISH`, và cập nhật bộ đếm publish theo từng channel:

```java
public int publish(String channel, Object message) {
    String payload = JsonCodec.encode(message);
    long delivered = connection.sync().publish(channel, payload);
    publishedTotal.incrementAndGet();
    deliveredTotal.addAndGet(delivered);
    channelPublished.merge(channel, 1L, Long::sum);
    return (int) delivered;
}
```

Số nguyên mà `PUBLISH` trả về là con số do chính Redis báo cáo — số subscriber (trực tiếp và theo pattern) đã nhận message trong lời gọi đó. Đây là một phép kiểm tra hữu ích xem tên channel có thực sự đang được lắng nghe hay không: một chuỗi đều đặn các số `0` nghĩa là bạn gõ sai tên ở đâu đó hoặc subscriber của bạn đã bị crash.

Việc publish dùng lại `StatefulRedisConnection` dùng chung, vốn thread-safe với từng lệnh riêng lẻ, nên các HTTP handler đồng thời có thể publish mà không cần phối hợp.

## Subscribe channel (Subscribing to channels)

`subscribe()` tạo một `Subscription` có tên trong process, sở hữu kết nối pub/sub riêng:

```java
public Subscription subscribe(String name, List<String> channels) {
    return register(name, channels, false);
}
```

Bên trong constructor của `Subscription`, helper mở một kết nối pub/sub chuyên dụng, đăng ký một listener, rồi gửi `SUBSCRIBE`:

```java
this.psConnection = client.connectPubSub();

this.psConnection.addListener(new RedisPubSubListener<String, String>() {
    @Override public void message(String channel, String msg) {
        record(channel, null, msg);
    }
    @Override public void message(String pattern, String channel, String msg) {
        record(channel, pattern, msg);
    }
    @Override public void subscribed(String channel, long count) {}
    @Override public void psubscribed(String pattern, long count) {}
    @Override public void unsubscribed(String channel, long count) {}
    @Override public void punsubscribed(String pattern, long count) {}
});

if (isPattern) {
    psConnection.sync().psubscribe(targets.toArray(new String[0]));
} else {
    psConnection.sync().subscribe(targets.toArray(new String[0]));
}
```

Có vài chi tiết quan trọng ở đây:

* Mỗi `Subscription` có `StatefulRedisPubSubConnection` riêng (và do đó có socket Redis riêng). Lettuce chuyển một kết nối pub/sub sang chế độ chỉ-subscribe sau lệnh `SUBSCRIBE` hoặc `PSUBSCRIBE` đầu tiên, nên dùng chung một kết nối giữa các subscriber nghiệp vụ sẽ ràng buộc vòng đời của chúng với nhau — đóng một subscriber sẽ đóng channel của những subscriber còn lại.
* `RedisPubSubListener` overload `message()` hai lần: dạng hai tham số cho các message từ `SUBSCRIBE` thông thường, và dạng ba tham số cho các message từ `PSUBSCRIBE` có kèm pattern gốc. Helper chuyển cả hai vào một method `record()` duy nhất, ghi vào một ring buffer có giới hạn.
* Message đến trên một thread event-loop của Netty, không phải trên thread HTTP handler đang gọi. Buffer được bảo vệ bằng một khối `synchronized`, để một request `/state` đang poll có thể đọc nó an toàn trong khi một lượt publish đang diễn ra.
* Constructor dùng API `sync()` của Lettuce (không phải `async()`) để nó chặn cho tới khi Redis xác nhận lệnh SUBSCRIBE cho mọi channel, trước khi `Subscription` được trả về cho bên gọi. Với phiên bản `async()` không chờ kết quả, một lệnh `PUBLISH` được gửi ngay sau khi subscribe có thể chạy trước lời xác nhận, và message đầu tiên sẽ bị mất.

## Subscription theo pattern với PSUBSCRIBE (Pattern subscriptions with PSUBSCRIBE)

`psubscribe()` hoạt động theo cùng cách nhưng định tuyến message qua `PSUBSCRIBE`, nên mỗi liên kết là một glob chứ không phải một tên channel cụ thể:

```java
hub.psubscribe("all-notifications", Arrays.asList("notifications:*"));
hub.psubscribe("cache-invalidator", Arrays.asList("cache:invalidate:*"));
```

Khi một channel được publish khớp với một pattern, Lettuce điều phối qua overload ba tham số `message(String pattern, String channel, String body)` và helper ghi lại cả channel đã khớp lẫn pattern gốc:

```java
@Override
public void message(String pattern, String channel, String msg) {
    record(channel, pattern, msg);  // exact subscriptions pass null for pattern
}
```

(Comment trong code: subscription khớp chính xác truyền `null` cho pattern.)

Sự phân biệt đó hữu ích cho việc định tuyến: một subscriber theo pattern có thể làm một việc chung cho cả cây phân cấp (ví dụ: tăng một bộ đếm) và điều phối theo channel cụ thể bên trong callback của nó (ví dụ: "vô hiệu hoá cache của vùng này").

## Kiểm tra các subscriber đang hoạt động (Inspecting active subscribers)

Redis cung cấp một nhóm nhỏ lệnh quan sát pub/sub, báo cáo trạng thái subscriber mà không phải duyệt keyspace nào:

```java
hub.activeChannels("*");                                            // PUBSUB CHANNELS *
hub.channelSubscriberCounts(Arrays.asList("orders:new"));            // PUBSUB NUMSUB ...
hub.patternSubscriberCount();                                        // PUBSUB NUMPAT
```

Lettuce cung cấp chúng như các lệnh thông thường trên `RedisCommands`: `pubsubChannels(pattern)`, `pubsubNumsub(channels...)` và `pubsubNumpat()`. Helper chạy từng lệnh trên `StatefulRedisConnection` dùng chung.

`PUBSUB CHANNELS` chỉ báo cáo các channel có ít nhất một subscriber khớp chính xác — subscriber theo pattern không xuất hiện ở đây. Đây là một lựa chọn thiết kế có chủ đích của Redis: nếu không, một glob như `*` sẽ hiện ra như một subscriber của mọi channel có thể có. `PUBSUB NUMPAT` bao quát phía pattern bằng một con số tổng duy nhất trên toàn server.

## Thống kê và lịch sử (Stats and history)

`stats()` báo cáo các bộ đếm publish và nhận, cùng kích thước của danh sách subscription:

```java
public Map<String, Object> stats() {
    List<Subscription> subs = subscriptions();
    long received = 0;
    for (Subscription sub : subs) received += sub.receivedTotal();
    Map<String, Object> out = new LinkedHashMap<>();
    out.put("published_total", publishedTotal.get());
    out.put("delivered_total", deliveredTotal.get());           // sum of PUBLISH return values
    out.put("received_total", received);
    out.put("active_subscriptions", (long) subs.size());
    out.put("channel_published", new LinkedHashMap<>(channelPublished));
    out.put("pattern_subscriptions", patternSubscriberCount());
    return out;
}
```

`delivered_total` là con số do chính Redis đếm (tổng các giá trị trả về của `PUBLISH`); `received_total` là số message mà các subscriber trong bộ nhớ của process này đã thấy. Trong một demo chỉ có một process, hai con số này phải bám sát nhau — một độ lệch kéo dài thường có nghĩa là một listener đã ném exception, hoặc kết nối pub/sub của một subscriber đã bị rớt trong khi publisher vẫn tiếp tục publish. (Pub/sub là at-most-once: nếu subscriber của bạn không kết nối vào lúc publish, message đó mất luôn.)

## Điều kiện tiên quyết (Prerequisites)

* Redis 6.2 trở lên chạy cục bộ ở port mặc định (6379). Các phiên bản cũ hơn vẫn chạy được với `PUBLISH`/`SUBSCRIBE` thông thường; `PUBSUB NUMPAT` có từ trước cả phiên bản đó.
* JDK 11 trở lên.
* File JAR của Lettuce (6.1 trở lên) cùng các dependency Netty + Reactor của nó nằm trên classpath. Lấy chúng từ [Maven Central](https://repo1.maven.org/maven2/io/lettuce/lettuce-core/), hoặc qua Maven/Gradle trong một project.

## Chạy demo (Running the demo)

### Lấy các file source (Get the source files)

Demo gồm hai file Java. Tải chúng từ [thư mục source `java-lettuce`](https://github.com/redis/docs/tree/main/content/develop/use-cases/pub-sub/java-lettuce) trên GitHub, hoặc lấy bằng `curl`:

```bash
mkdir pub-sub-demo && cd pub-sub-demo
BASE=https://raw.githubusercontent.com/redis/docs/main/content/develop/use-cases/pub-sub/java-lettuce
curl -O $BASE/RedisPubSubHub.java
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

Từ thư mục chứa `RedisPubSubHub.java`, `DemoServer.java` và `lib/`:

```bash
javac -cp 'lib/*' RedisPubSubHub.java DemoServer.java
java -cp '.:lib/*' DemoServer --port 8099 --redis-host localhost --redis-port 6379
```

Bạn sẽ thấy:

```text
Redis pub/sub demo server listening on http://127.0.0.1:8099
Using Redis at localhost:6379
Seeded 3 default subscription(s)
```

Mở [http://127.0.0.1:8099](http://127.0.0.1:8099) trong trình duyệt. Bạn có thể:

* Publish message với nội dung bất kỳ lên bất kỳ tên channel nào, với kích thước lô tuỳ ý.
* Thêm các subscriber có tên, lắng nghe hoặc một channel cụ thể (`orders:new`) hoặc một pattern glob (`notifications:*`). Một subscriber có thể lắng nghe nhiều target — nhập chúng cách nhau bằng dấu phẩy.
* Quan sát khung message đến của từng subscriber được cập nhật mỗi 800 ms.
* Xem góc nhìn phía server: `PUBSUB CHANNELS` liệt kê các channel khớp chính xác có subscriber, `PUBSUB NUMSUB` cho số lượng theo từng channel, và `PUBSUB NUMPAT` đếm số subscription theo pattern đang hoạt động.
* Nhấn **Reset** để bỏ mọi subscription, đưa các bộ đếm về 0, và tạo lại ba subscriber mặc định.

Nếu Redis server của bạn chạy ở nơi khác, hãy khởi động demo với `--redis-host` và `--redis-port`.

## Sử dụng trong production (Production usage)

### Pub/sub là at-most-once — kết hợp với trạng thái bền vững nếu cần phát lại (Pub/sub is at-most-once — pair it with durable state if you need replay)

Một subscriber đang offline lúc message được publish sẽ bỏ lỡ nó vĩnh viễn. Với những event bạn không thể để mất, hãy ghi bản ghi bền vững (dòng đơn hàng, phiên bản của key cache, mục audit log) vào store chính của nó, rồi `PUBLISH` một thông báo để các consumer đang online nhận được ngay. Khi kết nối lại, consumer đối chiếu bằng cách đọc store bền vững, chứ không chờ các message pub/sub đã lỡ. Nếu bạn thực sự cần phát lại (replay) hoặc phân phối at-least-once, hãy chuyển sang [Redis Streams](https://redis.io/docs/latest/develop/data-types/streams) với consumer group.

### Dùng một `StatefulRedisPubSubConnection` riêng cho mỗi subscriber (Use a separate `StatefulRedisPubSubConnection` per subscriber)

Lettuce chuyển một kết nối pub/sub sang chế độ chỉ-subscribe sau `SUBSCRIBE` hoặc `PSUBSCRIBE`: các lệnh thông thường (`GET`, `HSET`, v.v.) trên kết nối đó sẽ bị chặn hoặc thất bại. Luôn tạo kết nối pub/sub từ `RedisClient.connectPubSub()` — tách biệt với kết nối bạn dùng cho `PUBLISH` và các lệnh khác — và cấp cho mỗi subscriber nghiệp vụ một kết nối riêng. Dùng chung một kết nối pub/sub giữa các subscriber sẽ ràng buộc vòng đời của chúng (đóng một cái sẽ đóng channel của những cái khác) và tuần tự hoá việc gọi listener trên một thread event-loop Netty duy nhất.

### Đừng làm việc nặng bên trong callback của listener (Don't do heavy work inside the listener callback)

`RedisPubSubListener.message()` chạy trên một thread event-loop của Netty. Nếu listener của bạn bị chặn (gọi HTTP đồng bộ, tính toán lớn, ghi JDBC chậm), nó sẽ giữ chân một thread I/O lẽ ra phải xử lý các kết nối khác, và message kế tiếp trên cùng socket phải chờ phía sau. Với công việc nặng hơn, listener nên chuyển message cho một pool worker `ExecutorService`, một `BlockingQueue`, hoặc — để bàn giao bền vững thực sự — một consumer group của [Redis Streams](https://redis.io/docs/latest/develop/data-types/streams).

### Chọn quy ước đặt tên topic ngay từ đầu (Choose a topic naming convention up front)

Một namespace phẳng sẽ nhanh chóng trở nên lộn xộn — `email`, `email_high_priority`, `email_high_priority_billing`. Hãy chọn một cây phân cấp phân tách bằng dấu hai chấm (`notifications:billing:invoice`, `cache:invalidate:products:p-001`) để consumer có thể subscribe ở đúng cấp: service billing dùng `notifications:billing:*`, còn audit logger dùng `notifications:*`. Các pattern glob được đánh giá cho mọi message được publish, nên đừng dùng quá nhiều wildcard trên các đường nóng — `*:*:*` khớp với mọi thứ và tốn kém hơn một `notifications:*` phẳng.

### Tinh chỉnh buffer của subscriber theo dạng lưu lượng (Tune the subscriber buffer for your traffic shape)

Demo giới hạn buffer message trong bộ nhớ của mỗi subscriber ở 50 entry. Như vậy là phù hợp để hiển thị hoạt động gần đây trên giao diện, nhưng một subscriber thực tế thường xử lý từng message rồi bỏ đi — buffer chỉ ở đó để con người kiểm tra. Nếu bạn giữ buffer, hãy đảm bảo nó có giới hạn; một ring không giới hạn trên một subscriber theo pattern nhận nhiều message cuối cùng sẽ làm process hết bộ nhớ (OOM).

### Sharded pub/sub trên Redis Cluster (Sharded pub/sub on a Redis Cluster)

Trên Redis Cluster, lệnh `PUBLISH` thông thường phân phát mọi message tới mọi node qua cluster bus, thứ trở thành điểm nóng ở thông lượng cao. Redis 7.0 bổ sung [sharded pub/sub](https://redis.io/docs/latest/develop/pubsub#sharded-pubsub): channel được băm vào các slot, và `SPUBLISH` / `SSUBSCRIBE` chỉ chạm tới shard sở hữu slot đó. Lettuce cung cấp chúng dưới dạng `spublish()` và `ssubscribe()` trên kết nối cluster. Nếu bạn đang mở rộng pub/sub trên cluster, hãy ưu tiên các lệnh sharded và chọn tên channel có phân bố băm khớp với lưu lượng của bạn.

### Kiểm tra trực tiếp trạng thái pub/sub trong Redis (Inspect pub/sub state directly in Redis)

Vì pub/sub không có keyspace, `KEYS`/`SCAN` sẽ không cho bạn thấy gì. Hãy dùng các lệnh quan sát thay thế:

```bash
# Which channels currently have at least one exact-match subscriber?
redis-cli pubsub channels '*'

# How many subscribers does each channel have?
redis-cli pubsub numsub orders:new notifications:billing chat:lobby

# How many active pattern subscriptions across the whole server?
redis-cli pubsub numpat

# Subscribe interactively from the CLI to watch traffic on a pattern
redis-cli psubscribe 'orders:*'
```

(Lần lượt: những channel nào đang có ít nhất một subscriber khớp chính xác; mỗi channel có bao nhiêu subscriber; có bao nhiêu subscription theo pattern đang hoạt động trên toàn server; và subscribe tương tác từ CLI để theo dõi lưu lượng trên một pattern.)

`redis-cli` ở chế độ subscribe chỉ thoát bằng `Ctrl-C` — nó không thể gửi lệnh nào khác trong khi đang subscribe.

## Tìm hiểu thêm (Learn more)

Ví dụ này dùng các lệnh Redis sau:

* [`PUBLISH`](https://redis.io/docs/latest/commands/publish) để phân phát một message tới mọi subscriber của một channel.
* [`SUBSCRIBE`](https://redis.io/docs/latest/commands/subscribe) và [`UNSUBSCRIBE`](https://redis.io/docs/latest/commands/unsubscribe) cho các subscription topic khớp chính xác.
* [`PSUBSCRIBE`](https://redis.io/docs/latest/commands/psubscribe) và [`PUNSUBSCRIBE`](https://redis.io/docs/latest/commands/punsubscribe) cho các subscription theo pattern kiểu glob.
* [`PUBSUB CHANNELS`](https://redis.io/docs/latest/commands/pubsub-channels) để liệt kê các channel có ít nhất một subscriber khớp chính xác đang hoạt động.
* [`PUBSUB NUMSUB`](https://redis.io/docs/latest/commands/pubsub-numsub) để đếm số subscriber theo từng channel có tên.
* [`PUBSUB NUMPAT`](https://redis.io/docs/latest/commands/pubsub-numpat) để đếm số subscription theo pattern đang hoạt động trên toàn server.

Xem [hướng dẫn Lettuce](https://redis.io/docs/latest/develop/clients/lettuce) để có tham chiếu đầy đủ về client, bao gồm các kiểu `StatefulRedisPubSubConnection` và `RedisPubSubListener` được dùng trong ví dụ này.

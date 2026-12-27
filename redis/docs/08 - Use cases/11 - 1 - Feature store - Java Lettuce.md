# Redis feature store với Lettuce (Redis feature store with Lettuce)

> Nguồn: <https://redis.io/docs/latest/develop/use-cases/feature-store/java-lettuce/>
> Xây dựng một online feature store dựa trên Redis trong Java với Lettuce

Hướng dẫn này trình bày cách xây dựng một online feature store (kho đặc trưng phục vụ trực tuyến) nhỏ dựa trên Redis trong Java với [Lettuce](https://redis.io/docs/latest/develop/clients/lettuce), Redis client dựa trên Netty và mặc định chạy bất đồng bộ. Demo chạy trên `com.sun.net.httpserver.HttpServer` của JDK, để bạn có thể nạp hàng loạt một lô user với TTL ở cấp key, chạy một streaming worker ghi đè các đặc trưng thời gian thực với TTL theo từng field, lấy bất kỳ tập con đặc trưng nào của một user trong dưới 2 ms, và pipeline `HMGET` qua một trăm user để chấm điểm theo lô (batch scoring).

[Bài hướng dẫn Jedis](https://redis.io/docs/latest/develop/use-cases/feature-store/java-jedis) trình bày cùng luồng xử lý với một client đồng bộ, mượn kết nối từ pool. Trang này tập trung vào những gì khác biệt ở Lettuce — kết nối đa hợp (multiplexed), bề mặt `RedisAsyncCommands`, và mô hình pipelining bằng auto-flush — thay vì giải thích lại các khái niệm chung.

## Tổng quan (Overview)

Mỗi thực thể (ở đây là một user) là một Redis [Hash](https://redis.io/docs/latest/develop/data-types/hashes) tại một key xác định — `fs:user:{id}`. Hash chứa mọi đặc trưng (feature) của thực thể đó, mỗi đặc trưng một field: các giá trị tổng hợp được vật chất hoá theo lô (làm mới mỗi ngày một lần) nằm cùng các tín hiệu được cập nhật theo luồng (làm mới vài giây một lần). Một lệnh [`HMGET`](https://redis.io/docs/latest/commands/hmget) trả về bất kỳ tập con nào model cần trong một lần round trip mạng.

Hai lớp TTL giải quyết bài toán *độ cũ hỗn hợp* (mixed staleness) mà không cần một bộ dọn dẹp phía ứng dụng:

* Một [`EXPIRE`](https://redis.io/docs/latest/commands/expire) **ở cấp key**, khớp với chu kỳ vật chất hoá theo lô (24 giờ trong demo). Nếu bộ làm mới theo lô thất bại, toàn bộ thực thể biến mất ở chu kỳ kế tiếp và tầng inference thấy một thực thể bị thiếu — điều mà handler của model có thể phát hiện và chuyển sang phương án dự phòng — thay vì âm thầm dùng các giá trị đã lỗi thời.
* Một [`HEXPIRE`](https://redis.io/docs/latest/commands/hexpire) **theo từng field** (Redis 7.4+) trên mỗi đặc trưng streaming cho field đó thời hạn riêng ngắn hơn, độc lập với phần còn lại của hash. Nếu pipeline streaming ngừng cập nhật một đặc trưng, field đó tự dọn dẹp trong khi các field theo lô vẫn còn dữ liệu.

Điều đó mang lại cho bạn:

* Một lần round trip duy nhất để lấy dữ liệu — bất kỳ tập con đặc trưng nào của một thực thể trong một [`HMGET`](https://redis.io/docs/latest/commands/hmget).
* Đường nóng dưới một mili giây. Phần việc phía Redis chỉ tốn vài micro giây; trên thực tế, nút thắt cổ chai là round trip mạng cộng với bước chuẩn bị đặc trưng của chính model.
* Chấm điểm theo lô bằng pipeline — một round trip cho `N` user cùng lúc.
* Độ tươi độc lập cho từng đặc trưng, được biểu diễn bằng TTL phía server thay vì logic của ứng dụng.
* Tự dọn dẹp khi pipeline gặp sự cố: một bộ làm mới theo lô bị đứng sẽ để các thực thể hết hạn đúng lịch, và một streaming worker bị đứng sẽ để mỗi field bị ảnh hưởng hết hạn theo bộ đếm giờ riêng của nó.

## Lettuce khác Jedis như thế nào (How Lettuce differs from Jedis)

Khác biệt lớn về mô hình tư duy với người chuyển từ Jedis sang:

* **Một kết nối dùng chung, đa hợp.** Một `StatefulRedisConnection<K, V>` là thread-safe và phục vụ cả process. Không có kiểu mượn kết nối mỗi lần gọi như `JedisPool` — mọi handler trong thread pool HTTP *và* streaming worker đều dùng chung một kết nối, và Netty lo việc tuần tự hoá lên socket bên dưới.
* **API mặc định bất đồng bộ.** Mọi method trên `RedisAsyncCommands<K, V>` trả về một `RedisFuture<T>` (vừa là `CompletionStage<T>` vừa là `Future<T>`). Với các đường code đồng bộ, helper chặn chờ bằng `.get()`; với các pipeline reactive, bạn sẽ nối chuỗi bằng `.thenApply()` / `.thenCompose()` hoặc dùng trực tiếp API reactive (`connection.commands(RedisReactiveCommands.factory())`).
* **Pipelining qua auto-flush ở cấp kết nối.** Lettuce không có builder kiểu `pipelined()`. Thay vào đó, bạn bật/tắt `conn.setAutoFlushCommands(false)` trên kết nối, xếp hàng các lệnh như các lời gọi async bình thường (mỗi lời gọi trả về `RedisFuture` riêng), gọi `conn.flushCommands()` để gửi cả lô đi, rồi bật auto-flush trở lại. `LettuceFutures.awaitAll(...)` chờ mọi future hoàn tất.

Tóm lại: chọn **Lettuce** khi bạn cần kết hợp async/reactive hoặc bạn đã ở trong một stack reactive (Spring WebFlux, Project Reactor); chọn **Jedis** khi các lệnh chặn (blocking) phổ biến hoặc bạn muốn một API sync đơn giản với vòng đời kết nối tường minh theo từng lời gọi. Các hướng dẫn client [Lettuce](https://redis.io/docs/latest/develop/clients/lettuce) và [Jedis](https://redis.io/docs/latest/develop/clients/jedis) trình bày các tiêu chí lựa chọn sâu hơn.

Trong ví dụ này, các đặc trưng theo lô mô tả hình dạng dài hạn của một user và được nạp hàng loạt bởi `BuildFeatures.java`. Các đặc trưng streaming mô tả user đang làm gì ngay lúc này và được ghi bởi `StreamingWorker.java` trên một daemon thread. Các handler inference của demo server đọc bất kỳ tập con nào của các đặc trưng đó qua class helper trong `FeatureStore.java`. Cả bốn nguồn dùng chung một `StatefulRedisConnection` được mở trong `DemoServer.java`.

## Helper feature-store (The feature-store helper)

Class `FeatureStore` bọc các đường đọc/ghi
([source](https://github.com/redis/docs/blob/main/content/develop/use-cases/feature-store/java-lettuce/FeatureStore.java)):

```java
import io.lettuce.core.RedisClient;
import io.lettuce.core.api.StatefulRedisConnection;

RedisClient client = RedisClient.create("redis://localhost:6379");
try (StatefulRedisConnection<String, String> conn = client.connect()) {
    FeatureStore store = new FeatureStore(conn,
        "fs:user:",
        24L * 60L * 60L,    // whole-entity TTL aligned with the daily batch cycle
        5L * 60L            // per-field TTL on each streaming feature
    );

    // Batch materialization: one HSET + EXPIRE per user, all pipelined
    // through a single connection-level flush.
    Map<String, Map<String, Object>> rows = Map.of(
        "u0001", Map.of(
            "country_iso", "US", "risk_segment", "low",
            "tx_count_7d", 14, "avg_amount_30d", 92.40,
            "account_age_days", 612, "chargeback_count_180d", 0));
    store.bulkLoad(rows);

    // Streaming write: HSET + HEXPIRE on just the fields that changed.
    store.updateStreaming("u0001", Map.of(
        "last_login_ts", System.currentTimeMillis(),
        "last_device_id", "ios-9f02",
        "tx_count_5m", 3,
        "failed_logins_15m", 0,
        "session_country", "US"));

    // Inference read: HMGET of whatever the model needs.
    Map<String, String> features = store.getFeatures("u0001", List.of(
        "risk_segment", "tx_count_7d", "avg_amount_30d",
        "tx_count_5m", "failed_logins_15m"));

    // Batch scoring: pipelined HMGET across many users.
    Map<String, Map<String, String>> batch = store.batchGetFeatures(
        List.of("u0001", "u0002", "u0003"),
        List.of("risk_segment", "tx_count_5m", "failed_logins_15m"));
} finally {
    client.shutdown();
}
```

Tóm tắt các comment trong code trên:

* `24L * 60L * 60L` là TTL cho toàn bộ thực thể, khớp với chu kỳ lô hằng ngày; `5L * 60L` là TTL theo từng field cho mỗi đặc trưng streaming.
* Vật chất hoá theo lô: mỗi user một `HSET` + `EXPIRE`, tất cả được pipeline qua một lần flush ở cấp kết nối.
* Ghi streaming: `HSET` + `HEXPIRE` chỉ trên những field đã thay đổi.
* Đọc cho inference: `HMGET` những gì model cần.
* Chấm điểm theo lô: `HMGET` được pipeline qua nhiều user.

### Mô hình dữ liệu (Data model)

Mỗi user là một Redis Hash. Mọi giá trị được lưu dưới dạng chuỗi — các field của Redis hash là byte trên đường truyền, nên helper mã hoá boolean thành `"true"` / `"false"` (`encodeValue(Object)` trong `FeatureStore.java`) và biểu diễn mọi thứ khác bằng `Object.toString()`. Model server chịu trách nhiệm phân tích ngược lại về đúng kiểu, giống như khi đọc bất kỳ feature store nào được tuần tự hoá.

```text
fs:user:u0001                                   TTL = 86400 s (key-level)
  country_iso=US                                <no field TTL>
  risk_segment=low                              <no field TTL>
  account_age_days=612                          <no field TTL>
  tx_count_7d=14                                <no field TTL>
  avg_amount_30d=92.40                          <no field TTL>
  chargeback_count_180d=0                       <no field TTL>
  last_login_ts=1716998413541                   TTL = 300 s (per field, HEXPIRE)
  last_device_id=ios-9f02                       TTL = 300 s (per field, HEXPIRE)
  tx_count_5m=3                                 TTL = 300 s (per field, HEXPIRE)
  failed_logins_15m=0                           TTL = 300 s (per field, HEXPIRE)
  session_country=US                            TTL = 300 s (per field, HEXPIRE)
```

(Key có TTL 86400 giây ở cấp key; các field theo lô không có TTL riêng; các field streaming có TTL 300 giây theo từng field, đặt bằng `HEXPIRE`.)

### Nạp hàng loạt các đặc trưng theo lô (Bulk-loading batch features)

`bulkLoad` xếp hàng một `HSET` và một `EXPIRE` cho mỗi user khi auto-flush đã tắt, flush một lần, rồi chờ mọi `RedisFuture` hoàn tất.

```java
public int bulkLoad(Map<String, Map<String, Object>> rows, long ttlSeconds) {
    if (rows.isEmpty()) return 0;

    List<RedisFuture<?>> futures = new ArrayList<>(rows.size() * 2);
    conn.setAutoFlushCommands(false);
    try {
        for (Map.Entry<String, Map<String, Object>> e : rows.entrySet()) {
            String key = keyFor(e.getKey());
            Map<String, String> encoded = encode(e.getValue());
            futures.add(async.hset(key, encoded));
            futures.add(async.expire(key, ttlSeconds));
        }
        conn.flushCommands();
    } finally {
        conn.setAutoFlushCommands(true);
    }
    if (!LettuceFutures.awaitAll(BATCH_TIMEOUT, futures.toArray(new RedisFuture[0]))) {
        throw new IllegalStateException("bulkLoad: timed out after " + BATCH_TIMEOUT);
    }
    ...
}
```

Hai điều quan trọng cần để ý:

1. **`setAutoFlushCommands(false)` nằm trên kết nối, không phải trên async commands.** Nó ảnh hưởng tới *mọi* lời gọi đi qua `StatefulRedisConnection` đó cho tới khi được bật lại. Khối `finally` khôi phục auto-flush ngay cả khi một bước xếp hàng ném exception — nếu không làm vậy, mọi lệnh tiếp theo trong JVM sẽ âm thầm bị hỏng.
2. **`LettuceFutures.awaitAll` chặn chờ kèm timeout.** Khi auto-flush tắt, các lệnh đã xếp hàng có thể nằm mãi trong buffer pipeline cục bộ nếu có gì đó bên dưới bước flush gặp lỗi. Timeout cho `bulkLoad` một cách thất bại rõ ràng thay vì treo vĩnh viễn.

Trong production, phần tương đương của script này chạy như một pipeline offline (một job Spark hoặc Feast `materialize`) đọc từ data warehouse và ghi vào Redis. Provider [Feast `RedisOnlineStore`](https://docs.feast.dev/reference/online-stores/redis) làm đúng việc này bên dưới; tích hợp [Redis Feature Form](https://redis.io/docs/latest/develop/ai/featureform) của chính Redis bao phủ trọn vẹn đường materialize + phục vụ.

### Ghi streaming với TTL theo từng field (Streaming writes with per-field TTL)

`updateStreaming` là then chốt của câu chuyện độ cũ hỗn hợp:

```java
public void updateStreaming(String entityId, Map<String, Object> fields, long ttlSeconds) {
    if (fields.isEmpty()) return;
    String key = keyFor(entityId);
    Map<String, String> encoded = encode(fields);
    String[] names = encoded.keySet().toArray(new String[0]);

    RedisFuture<Long> hsetFut;
    RedisFuture<List<Long>> hexpireFut;
    conn.setAutoFlushCommands(false);
    try {
        hsetFut = async.hset(key, encoded);
        hexpireFut = async.hexpire(key, ttlSeconds, names);
        conn.flushCommands();
    } finally {
        conn.setAutoFlushCommands(true);
    }
    awaitOne(hsetFut);
    List<Long> codes = awaitOne(hexpireFut);
    for (Long code : codes) {
        if (code == null || code != 1L) {
            throw new IllegalStateException(
                "HEXPIRE did not set every field TTL for " + key + ": " + codes);
        }
    }
    ...
}
```

[`HEXPIRE`](https://redis.io/docs/latest/commands/hexpire) đặt TTL trên *từng* field của hash, không phải trên cả key. Hai lệnh được xếp hàng trong một lần flush nên Redis chạy chúng theo thứ tự pipeline: `HSET` trước tiên tạo hoặc ghi đè các field, rồi `HEXPIRE` gắn TTL vào đúng từng field đó. `HEXPIRE` trả về một mã trạng thái cho mỗi field — `1` nếu TTL đã được đặt, `2` nếu thời hạn là 0 hoặc trong quá khứ (nên Redis xoá luôn field đó), `0` nếu có đặt cờ điều kiện `NX | XX | GT | LT` mà không thoả (ở đây chúng ta không bao giờ dùng), `-2` nếu field không tồn tại trên key. Helper ném exception nếu bất kỳ mã nào khác `1`, để bất biến "mọi lượt ghi streaming đều làm mới TTL của nó" thất bại một cách ồn ào thay vì âm thầm để lại một field streaming không có thời hạn.

Nếu một pipeline streaming dừng lại, các field streaming lần lượt biến mất khi TTL theo từng field của chúng hết. [`HTTL`](https://redis.io/docs/latest/commands/httl) cho phía model kiểm tra TTL còn lại trên bất kỳ field nào, hữu ích cả cho việc gỡ lỗi lẫn làm tín hiệu độ tươi ngay trong model.

> **HEXPIRE cần Redis 7.4 trở lên.** `HEXPIRE` và các lệnh TTL theo field được bổ sung từ Redis 7.4. Lettuce 6.4 là bản phát hành đầu tiên có binding cho chúng; `pom.xml` của demo cố định phiên bản 7.9.0.RELEASE.

### Đọc cho inference bằng HMGET (Inference reads with HMGET)

`getFeatures` là một lệnh `HMGET`:

```java
public Map<String, String> getFeatures(String entityId, List<String> fieldNames) {
    String key = keyFor(entityId);
    Map<String, String> out = new LinkedHashMap<>();
    if (fieldNames == null) {
        Map<String, String> all = awaitOne(async.hgetall(key));
        if (all != null) out.putAll(all);
        return out;
    }
    if (fieldNames.isEmpty()) return out;
    List<KeyValue<String, String>> values = awaitOne(
        async.hmget(key, fieldNames.toArray(new String[0])));
    for (KeyValue<String, String> kv : values) {
        if (kv != null && kv.hasValue()) {
            out.put(kv.getKey(), kv.getValue());
        }
    }
    return out;
}
```

`hmget` của Lettuce trả về `List<KeyValue<K, V>>` thay vì một `List<V>` song song như Jedis. `KeyValue` là wrapper giống `Optional` của Lettuce: `kv.hasValue()` cho biết Redis trả về một giá trị hay nil cho field đó, và `kv.getValue()` lấy giá trị ra. Helper bỏ các entry có `hasValue()==false`, để `Map<String, String>` của bên gọi chỉ chứa các field thực sự tồn tại trên hash.

### Chấm điểm theo lô bằng HMGET được pipeline (Batch scoring with pipelined HMGET)

Cùng pattern flush ở cấp kết nối được áp dụng cho việc đọc theo lô:

```java
public Map<String, Map<String, String>> batchGetFeatures(
        List<String> entityIds, List<String> fieldNames) {
    if (entityIds.isEmpty() || fieldNames.isEmpty()) {
        return Collections.emptyMap();
    }
    String[] names = fieldNames.toArray(new String[0]);

    List<RedisFuture<List<KeyValue<String, String>>>> futures =
        new ArrayList<>(entityIds.size());
    conn.setAutoFlushCommands(false);
    try {
        for (String id : entityIds) {
            futures.add(async.hmget(keyFor(id), names));
        }
        conn.flushCommands();
    } finally {
        conn.setAutoFlushCommands(true);
    }

    Map<String, Map<String, String>> out = new LinkedHashMap<>();
    for (int i = 0; i < entityIds.size(); i++) {
        List<KeyValue<String, String>> values = awaitOne(futures.get(i));
        Map<String, String> row = new LinkedHashMap<>();
        for (KeyValue<String, String> kv : values) {
            if (kv != null && kv.hasValue()) row.put(kv.getKey(), kv.getValue());
        }
        out.put(entityIds.get(i), row);
    }
    return out;
}
```

Một round trip cho cả lô. Lời gọi đầu tiên sau khi server khởi động có thêm vài mili giây để làm nóng event-loop của Netty và kết nối; ở trạng thái ổn định, demo trả về một lô 100 user trong 2-5 ms với Redis cục bộ.

Redis Cluster thì khác: một lô auto-flush duy nhất bị gắn với một shard, vì mọi lệnh đã xếp hàng được gửi qua một kết nối tới một node. Để đọc theo lô trên cluster, hãy dùng [`RedisClusterClient`](https://redis.io/docs/latest/develop/clients/lettuce) — `StatefulRedisClusterConnection` của nó cung cấp `getConnection(slot)` để gom lô auto-flush theo từng shard, và `RedisAdvancedClusterAsyncCommands` cấp cao tự động phân tán các lời gọi không pipeline tới từng shard.

Một hash tag như `fs:user:{vip}:u0001` buộc một tập key đã biết nằm trên cùng một shard, để một lô auto-flush có thể bao phủ tất cả chúng trong một round trip.

## Streaming worker (The streaming worker)

`StreamingWorker.java` đóng vai thay thế trong demo cho bất kỳ Flink, Kafka Streams, hay service tự viết nào tính toán các đặc trưng thời gian thực
([source](https://github.com/redis/docs/blob/main/content/develop/use-cases/feature-store/java-lettuce/StreamingWorker.java)).
Nó chạy như một daemon `Thread` bên cạnh demo server để giao diện có thể khởi động, tạm dừng và tiếp tục nó; trong production, code này sẽ nằm ở tầng streaming.

Vòng đời (start / stop / pause / resume / waitForIdle) giống hệt demo Jedis — bản thân thread worker không quan tâm nó đang nói chuyện với client nào, chỉ cần `FeatureStore.updateStreaming` pipeline `HSET` + `HEXPIRE` theo đúng thứ tự trong một lần flush. Helper Lettuce đạt được điều đó qua việc flush ở cấp kết nối đã mô tả ở trên.

Tạm dừng worker là thứ thể hiện hành vi độ cũ hỗn hợp: để nó tạm dừng lâu hơn `streamingTtlSeconds` và các field streaming sẽ lần lượt biến mất khỏi hash của mọi user, trong khi các field theo lô vẫn còn dưới `EXPIRE` ở cấp key dài hơn. Nút `Pause / resume` của demo cho bạn thấy điều này diễn ra theo thời gian thực.

`pause()` chỉ chặn các nhịp (tick) *tương lai* chạy. Một lượt reset sắp `DEL` mọi key còn cần chờ một nhịp đang chạy dở kết thúc, và đó là việc của `waitForIdle()`. Handler `Reset` của demo gọi `worker.pause()` *và* `worker.waitForIdle()` trước khi thực hiện lượt quét `DEL`, để một nhịp đang chạy giữa chừng không thể tạo lại một user dưới dạng hash chỉ có field streaming và không có TTL ở cấp key.

## Bộ xây dựng theo lô (The batch builder)

`BuildFeatures.java` là bộ vật chất hoá hằng đêm của demo
([source](https://github.com/redis/docs/blob/main/content/develop/use-cases/feature-store/java-lettuce/BuildFeatures.java)).
Nó sinh các dòng đặc trưng tổng hợp và gọi `store.bulkLoad` một lần. Bản thân việc tổng hợp không phải trọng tâm — trong một deployment thực tế, code tương đương đọc từ offline store (Snowflake, BigQuery, Iceberg) và ghi các hash kết quả vào Redis.

Chạy riêng builder (độc lập với demo server) để nạp dữ liệu vào Redis từ dòng lệnh:

```bash
mvn exec:java -Dexec.mainClass=BuildFeatures -Dexec.args="--count 500 --ttl-seconds 3600"
```

Lệnh đó ghi 500 user tại `fs:user:*` với TTL ở cấp key là một giờ, đây là cách một người vận hành điển hình nạp sẵn dữ liệu cho feature store từ dòng lệnh khi gỡ lỗi.

## Demo tương tác (The interactive demo)

`DemoServer.java` chạy `HttpServer` của JDK ở port 8089 với một thread pool cố định. Trang HTML cho phép bạn:

* **Nạp hàng loạt** bất kỳ số lượng user nào (mặc định 200) với TTL ở cấp key có thể cấu hình.
* Xem **trạng thái store**: số user, TTL theo lô / streaming, các bộ đếm đọc/ghi tích luỹ.
* Xem trạng thái **streaming worker** và **tạm dừng hoặc tiếp tục** nó.
* Chạy một **lượt đọc inference** cho bất kỳ user nào với một tập con đặc trưng được chọn, và xem giá trị, TTL theo từng field, cùng độ trễ đọc.
* Chạy **chấm điểm theo lô** với `HMGET` được pipeline qua `N` user.
* **Kiểm tra** toàn bộ hash của bất kỳ user nào, kèm TTL theo từng field và TTL ở cấp key.

Server giữ một `FeatureStore`, một `StreamingWorker`, một `RedisClient` và một `StatefulRedisConnection` trong suốt vòng đời process. Mọi HTTP handler và streaming worker dùng chung kết nối duy nhất đó — Lettuce tự động đa hợp các lệnh giữa chúng. Các endpoint:

| Endpoint                  | Chức năng                                                                           |
|---------------------------|-------------------------------------------------------------------------------------|
| `GET  /state`             | Số user, cấu hình TTL, các bộ đếm thống kê, trạng thái worker.                      |
| `POST /bulk-load`         | `HSET` + `EXPIRE` gom lô bằng auto-flush trên N user tổng hợp với TTL được chọn.    |
| `POST /worker/toggle`     | Tạm dừng / tiếp tục streaming worker.                                               |
| `POST /read`              | `HMGET` một tập con đặc trưng cho một user; báo cáo độ trễ và TTL theo từng field.  |
| `POST /batch-read`        | Pipeline `HMGET` qua N user; báo cáo tổng độ trễ và số field theo từng thực thể.    |
| `GET  /inspect`           | `HGETALL` + `HTTL` cho một user; xem toàn bộ hash kèm TTL theo từng field.          |
| `POST /reset`             | Xoá mọi user dưới tiền tố key (dùng cho nút reset của demo).                        |

## Điều kiện tiên quyết (Prerequisites)

* **Redis 7.4 trở lên.** [`HEXPIRE`](https://redis.io/docs/latest/commands/hexpire) và [`HTTL`](https://redis.io/docs/latest/commands/httl) được bổ sung từ Redis 7.4; demo dựa vào TTL theo từng field cho câu chuyện độ cũ hỗn hợp.
* **Java 17 trở lên.** Demo dùng switch expression với nhãn mũi tên (`case "..." -> ...`), record và text block.
* **Lettuce 6.4 trở lên.** `pom.xml` của demo cố định phiên bản 7.9.0.RELEASE. Các binding TTL theo field (`hexpire`, `httl`, `hpersist`) có từ Lettuce 6.4.

Nếu Redis server của bạn chạy ở nơi khác, hãy khởi động demo với `--redis-uri redis://host:port`.

## Chạy demo (Running the demo)

### Lấy các file source (Get the source files)

Demo nằm trong một project Maven nhỏ dưới [`feature-store/java-lettuce`](https://github.com/redis/docs/tree/main/content/develop/use-cases/feature-store/java-lettuce). Clone repo hoặc copy thư mục đó:

```bash
git clone https://github.com/redis/docs.git
cd docs/content/develop/use-cases/feature-store/java-lettuce
mvn package
```

### Khởi động demo server (Start the demo server)

Từ thư mục project:

```bash
mvn exec:java -Dexec.mainClass=DemoServer
```

Bạn sẽ thấy:

```text
Dropping any existing users under 'fs:user:*' for a clean demo run (pass --no-reset to keep them).
Redis feature-store demo server listening on http://127.0.0.1:8089
Using Redis at redis://localhost:6379 with key prefix 'fs:user:' (batch TTL 86400s, streaming TTL 300s)
Materialized 200 user(s); streaming worker running.
```

Mở [http://127.0.0.1:8089](http://127.0.0.1:8089). Lượt đọc inference đầu tiên sau khi khởi động chậm hơn các lượt sau vài mili giây vì Lettuce / Netty đang làm nóng event loop và socket bên dưới; các lượt đọc sau ổn định ở mức 1-2 ms với Redis cục bộ.

Những điều hữu ích nên thử:

* Chọn một user và nhấn **Read features** với một tập con trộn lẫn đặc trưng theo lô/streaming — bạn sẽ thấy các field theo lô không có TTL theo field (được bao phủ bởi TTL ở cấp key) và các field streaming có TTL theo field dương.
* Nhấn **Pipeline HMGET** với `count=100` để xem độ trễ của một lượt đọc theo lô 100 user.
* Nhấn **Pause / resume** trên streaming worker và để nó tạm dừng khoảng 5 phút (hoặc khởi động lại server với `--streaming-ttl-seconds 30` để thấy trong vài giây). Chạy lại **Read features** trên bất kỳ user nào và quan sát các field streaming biến mất trong khi các field theo lô vẫn còn.
* Nhấn **Inspect** trên một user để xem toàn bộ hash kèm TTL theo từng field.
* Nhấn **Reset** để xoá mọi user và bắt đầu lại.

Server đọc/ghi trên Redis cục bộ của bạn. Tiền tố key mặc định là `fs:user:`. Truyền `--no-reset` để giữ dữ liệu đang có qua các lần khởi động lại, hoặc `--redis-uri` để trỏ tới một Redis khác.

## Sử dụng trong production (Production usage)

Hướng dẫn dưới đây tập trung vào các mối quan tâm production đặc thù khi chạy feature store trên Redis. Với checklist production chung cho Lettuce — tinh chỉnh `ClientResources`, AUTH/ACL, chính sách retry, failover sentinel/cluster — hãy xem [hướng dẫn client Lettuce](https://redis.io/docs/latest/develop/clients/lettuce). Riêng về TLS, hãy làm theo [hướng dẫn kết nối với TLS](https://redis.io/docs/latest/develop/clients/lettuce/connect#tls-connection). Demo feature store chạy với `localhost` và các giá trị mặc định; một deployment thực tế nên gia cố client trước.

### Chọn TTL theo lô đủ dài để vượt qua một lần làm mới thất bại (Pick the batch TTL to outlast a failed refresher)

`EXPIRE` cho toàn bộ thực thể là lưới an toàn của bạn trước tình trạng dữ liệu cũ âm thầm do pipeline theo lô bị hỏng. Hãy đặt nó dài hơn thời gian gián đoạn lô trong trường hợp xấu nhất, để một lần chạy bị lỡ không làm feature store ngừng hoạt động, nhưng đủ ngắn để một sự cố kéo dài gây ra lỗi rõ ràng (thực thể bị thiếu) thay vì lỗi âm thầm (đặc trưng của hôm qua bị dùng để chấm điểm như của hôm nay). Lựa chọn tiêu chuẩn là một chu kỳ "khoảng làm mới dự kiến × 2" — với lô hằng ngày là 48 giờ; với lô 6 giờ là 12 giờ.

Logic tương tự áp dụng cho TTL streaming theo từng field: vài lần khoảng cập nhật dự kiến, để một streaming worker chậm nhưng vẫn sống không làm đặc trưng bị xoá/tạo lại không cần thiết, nhưng đủ ngắn để một worker bị đứng gây ra lỗi độ tươi có thể nhìn thấy.

### Đừng dùng chung trạng thái auto-flush giữa các đường code không liên quan (Don't share auto-flush state across unrelated code paths)

`conn.setAutoFlushCommands(false)` lật một công tắc *ở cấp kết nối*, ảnh hưởng tới mọi lời gọi đi qua kết nối đó cho tới khi được bật lại. Nếu hai thread chạy các lượt ghi pipeline đồng thời trên cùng kết nối, chúng sẽ tranh giành cờ này — `flushCommands()` của thread này sẽ gửi đi các lệnh thread kia vẫn đang xếp hàng, hoặc việc khôi phục về true của nó sẽ flush hàng đợi của thread kia quá sớm. Tệ hơn, một lượt đọc không pipeline trên cùng kết nối đó sẽ âm thầm bị xếp hàng (và không bao giờ được flush) trong lúc cờ đang tắt.

Demo xử lý điều này bằng cách mở **hai** kết nối từ cùng một `RedisClient`:

* **Kết nối đọc dùng chung** giữ nguyên chế độ mặc định auto-flush=true. Mọi HTTP handler và streaming worker dùng nó cho các lệnh không pipeline (`HMGET`, `HTTL`, `TTL`, `SCAN`, `DEL`, `HGETALL`).
* **Kết nối pipeline chuyên dụng** được dành riêng cho `bulkLoad`, `updateStreaming` và `batchGetFeatures`. Tất cả chúng đều lấy một `pipelineLock` duy nhất bên trong instance `FeatureStore` trước khi chạm vào cờ auto-flush, để các lô đồng thời chặn nhau thay vì làm hỏng trạng thái. Với một khoá và một kết nối, phía pipeline có nhiều nhất một lô đang chạy tại một thời điểm; kết nối đọc không bị ảnh hưởng.

Để có mức đồng thời theo lô vượt quá khả năng của một kết nối, hãy mở rộng pattern này thành một [`BoundedAsyncPool<StatefulRedisConnection<K, V>>`](https://redis.io/docs/latest/develop/clients/lettuce) nhỏ gồm các kết nối pipeline và thuê một kết nối cho mỗi lô.

### Pipeline các lượt đọc theo lô qua nhiều shard (Pipeline batch reads across shards)

Trên một Redis instance đơn, một `HMGET` gom lô bằng auto-flush qua `N` user chỉ là một round trip. Redis Cluster thì khác: một lô auto-flush duy nhất bị gắn với một shard, vì mọi lệnh đã xếp hàng được gửi tới một node. Để đọc theo lô trên cluster, hãy dùng [`RedisClusterClient`](https://redis.io/docs/latest/develop/clients/lettuce) và một trong hai cách:

* Phân tán qua `RedisAdvancedClusterAsyncCommands` — client cluster tự định tuyến mỗi `hmGet` tới đúng shard một cách trong suốt. Dễ viết hơn, chi phí mỗi lời gọi cao hơn một chút.
* Chia key theo slot bằng `SlotHash.getSlot(key)` và mở một kết nối cho mỗi shard liên quan; gom lô auto-flush cho từng nhóm riêng. Nhiều code hơn, nhưng mỗi shard chỉ một round trip.

Với một số ít user được truy vấn thường xuyên (ví dụ danh sách top-N khách hàng), một hash tag như `fs:user:{vip}:u0001` buộc một tập key đã biết nằm trên cùng shard, để một lô có thể bao phủ tất cả.

### Biến HEXPIRE thành một phần của mọi lượt ghi streaming (Make HEXPIRE part of every streaming write)

Đòn bẩy lớn nhất cho tính đúng đắn trong thiết kế này là lượt ghi streaming áp dụng `HEXPIRE` *mọi lần*. Nếu một streaming worker ghi một field mà không làm mới TTL của nó, field đó mang theo bất kỳ thời hạn nào đã có trước đó — có thể không có, có thể đã cũ — và bất biến độ cũ hỗn hợp bị phá vỡ. Hãy giữ `HSET` và `HEXPIRE` trong cùng một ranh giới flush (hoặc, an toàn hơn nữa, trong cùng một [Lua script](https://redis.io/docs/latest/develop/programmability/eval-intro) nếu bạn không tin tưởng nơi gọi).

### Tránh HGETALL trên đường xử lý request (Avoid HGETALL on the request path)

`HGETALL` đọc mọi field trên hash, kể cả những field model không cần. Với hàng chục đặc trưng mỗi thực thể, đó là công sức tuần tự hoá lãng phí trên server và băng thông lãng phí trên đường truyền. Luôn chỉ định danh sách field tường minh bằng `hmget` trong model server.

Ngoại lệ là gỡ lỗi và khám phá tập đặc trưng, khi bạn thực sự muốn toàn bộ hash. Nút "Inspect" của demo dùng `hgetall` chính vì lý do đó.

### Kiểm tra trực tiếp store bằng redis-cli (Inspect the store directly with redis-cli)

Khi test hoặc xử lý sự cố, cli cho bạn biết mọi thứ:

```bash
# How many users currently in the store
redis-cli --scan --pattern 'fs:user:*' | wc -l

# One user's full hash and key-level TTL
redis-cli HGETALL fs:user:u0001
redis-cli TTL    fs:user:u0001

# Per-field TTL on the streaming fields
redis-cli HTTL fs:user:u0001 FIELDS 5 \
  last_login_ts last_device_id tx_count_5m failed_logins_15m session_country

# Sample HMGET as the model would issue it
redis-cli HMGET fs:user:u0001 risk_segment tx_count_7d avg_amount_30d tx_count_5m
```

(Lần lượt: đếm số user hiện có trong store; toàn bộ hash và TTL ở cấp key của một user; TTL theo từng field trên các field streaming; và một lệnh `HMGET` mẫu giống như model sẽ gửi.)

Một field streaming trả về `-2` từ `HTTL` là không tồn tại trên hash (hoặc chưa bao giờ được ghi, hoặc đã hết hạn); `-1` nghĩa là field không có TTL (và do đó chỉ được bao phủ bởi `EXPIRE` ở cấp key); mọi giá trị dương là TTL còn lại tính bằng giây.

## Tìm hiểu thêm (Learn more)

Ví dụ này dùng các lệnh Redis sau:

* [`HSET`](https://redis.io/docs/latest/commands/hset) để ghi một đặc trưng hoặc cả một dòng đặc trưng trong một lời gọi.
* [`HMGET`](https://redis.io/docs/latest/commands/hmget) để lấy bất kỳ tập con đặc trưng nào của một thực thể trong một round trip.
* [`HGETALL`](https://redis.io/docs/latest/commands/hgetall) cho gỡ lỗi và khám phá tập đặc trưng.
* [`HEXPIRE`](https://redis.io/docs/latest/commands/hexpire) và [`HTTL`](https://redis.io/docs/latest/commands/httl) cho TTL theo từng field trên các đặc trưng streaming (Redis 7.4+).
* [`EXPIRE`](https://redis.io/docs/latest/commands/expire) và [`TTL`](https://redis.io/docs/latest/commands/ttl) cho TTL toàn thực thể khớp với chu kỳ vật chất hoá theo lô.
* `HMGET` được pipeline qua nhiều thực thể để chấm điểm theo lô với một round trip mạng, qua auto-flush ở cấp kết nối của Lettuce.

Xem [tài liệu Lettuce](https://redis.io/docs/latest/develop/clients/lettuce) để có tham chiếu đầy đủ về client, và [tổng quan về Hash](https://redis.io/docs/latest/develop/data-types/hashes) để hiểu sâu hơn mô hình khái niệm.

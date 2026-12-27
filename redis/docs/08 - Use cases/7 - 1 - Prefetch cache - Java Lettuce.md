# Redis prefetch cache với Java (Lettuce)

> Nguồn: <https://redis.io/docs/latest/develop/use-cases/prefetch-cache/java-lettuce/>
> Hiện thực một prefetch cache dựa trên Redis trong Java với Lettuce

Hướng dẫn này trình bày cách hiện thực một prefetch cache (cache nạp trước) bằng Redis trong Java với client library [Lettuce](https://redis.io/docs/latest/develop/clients/lettuce). Nó kèm một web server cục bộ nhỏ được xây dựng trên `com.sun.net.httpserver` của JDK, để bạn có thể quan sát cache được nạp trước lúc khởi động, thấy một sync worker chạy nền áp dụng các thay đổi của database chính trong vài mili giây, và cố tình làm hỏng cache để xác nhận rằng các lượt đọc không bao giờ quay về database chính.

## Tổng quan (Overview)

Prefetch caching nạp trước một tập dữ liệu tham chiếu (reference data) đang làm việc vào Redis trước khi request đầu tiên đến, để mọi lượt đọc trên đường xử lý request đều là cache hit. Một sync worker riêng giữ cho cache luôn cập nhật khi nguồn dữ liệu gốc (source of truth) thay đổi — không có đường dự phòng quay về database chính trên đường đọc.

Điều đó mang lại cho bạn:

* Tỷ lệ cache hit gần 100% cho dữ liệu tham chiếu và dữ liệu gốc (master data)
* Lượt đọc dưới một mili giây cho các đường xử lý tra cứu nhiều, kể cả lúc lưu lượng cao điểm
* Chuyển toàn bộ lượt đọc dữ liệu tham chiếu ra khỏi database chính
* Các thay đổi của database nguồn được lan truyền vào Redis trong vòng vài mili giây
* Một TTL dài làm lưới an toàn (safety-net), giới hạn bộ nhớ nếu pipeline đồng bộ bị dừng

Trong ví dụ này, mỗi danh mục (category) được cache được lưu dưới dạng một Redis hash tại key dạng `cache:category:{id}`. Hash chứa các field của danh mục (`id`, `name`, `display_order`, `featured`, `parent_id`) và key có một TTL dài làm lưới an toàn, được sync worker làm mới ở mỗi event thêm hoặc cập nhật. Event xoá thì xoá thẳng key trong cache, nên trong trường hợp đó không có TTL nào cần làm mới.

Hướng dẫn này dùng API lệnh đồng bộ của Lettuce (`StatefulRedisConnection.sync()`) cho việc đọc và áp dụng event, và API bất đồng bộ (`async()`) bên trong `bulkLoad`, để pipeline lúc khởi động gồm các bộ ba `DEL` + `HSET` + `EXPIRE` có thể gom vào một lần round trip duy nhất mà không phải để mỗi lệnh chặn chờ future riêng của nó. API reactive của Lettuce cũng dùng tốt như vậy cho cả hai đường.

## Cách hoạt động (How it works)

Luồng xử lý có ba đường độc lập:

1. **Lúc khởi động**, demo server gọi `cache.bulkLoad(primary.listRecords())`, thực hiện pipeline `DEL` + `HSET` + `EXPIRE` cho mọi bản ghi trong một lần round trip.
2. **Ở mỗi lượt đọc**, ứng dụng gọi `cache.get(entityId)`, chỉ chạy `HGETALL` trên Redis. Một lượt miss được coi là lỗi, không phải tín hiệu để truy vấn database chính.
3. **Ở mỗi thay đổi trên database chính**, database chính thêm một change event vào một hàng đợi trong process. Thread sync worker lấy hết các event trong hàng đợi và gọi `cache.applyChange(event)`. Với `upsert`, helper ghi lại hash trong cache và làm mới TTL lưới an toàn; với `delete`, nó xoá key trong cache.

Trong một hệ thống thực, hàng đợi thay đổi trong process được thay bằng một pipeline CDC — [Redis Data Integration](https://redis.io/docs/latest/integrate/redis-data-integration), Debezium kèm một consumer gọn nhẹ, hoặc một công cụ tương đương theo dõi binlog/WAL của nguồn và đẩy event vào Redis.

## Helper prefetch-cache (The prefetch-cache helper)

Class `PrefetchCache` bọc các thao tác cache
([source](https://github.com/redis/docs/blob/main/content/develop/use-cases/prefetch-cache/java-lettuce/PrefetchCache.java)):

```java
import io.lettuce.core.RedisClient;
import io.lettuce.core.RedisURI;
import io.lettuce.core.api.StatefulRedisConnection;

RedisClient client = RedisClient.create(
    RedisURI.builder().withHost("localhost").withPort(6379).build());
StatefulRedisConnection<String, String> connection = client.connect();

MockPrimaryStore primary = new MockPrimaryStore(80);
PrefetchCache cache = new PrefetchCache(connection, "cache:category:", 3600);

// Pre-load every primary record into Redis in one pipelined round trip.
cache.bulkLoad(primary.listRecords());

// Start the sync worker so primary mutations propagate into Redis.
SyncWorker sync = new SyncWorker(primary, cache);
sync.start();

// Read paths now go to Redis only.
PrefetchCache.Result result = cache.get("cat-001");
```

### Mô hình dữ liệu (Data model)

Mỗi danh mục được cache được lưu trong một Redis hash:

```text
cache:category:cat-001
  id            = cat-001
  name          = Beverages
  display_order = 1
  featured      = true
  parent_id     = 
```

Bản hiện thực dùng:

* [`HSET`](https://redis.io/docs/latest/commands/hset) + [`EXPIRE`](https://redis.io/docs/latest/commands/expire), chạy qua pipeline, cho lượt nạp hàng loạt và mọi sync event
* [`HGETALL`](https://redis.io/docs/latest/commands/hgetall) trên đường đọc
* [`DEL`](https://redis.io/docs/latest/commands/del) cho các sync event xoá và việc vô hiệu hoá tường minh
* [`SCAN`](https://redis.io/docs/latest/commands/scan) để liệt kê keyspace đã cache và để xoá theo tiền tố
* [`TTL`](https://redis.io/docs/latest/commands/ttl) để hiển thị thời gian lưới an toàn còn lại trên giao diện demo
* [`MULTI`](https://redis.io/docs/latest/commands/multi)/[`EXEC`](https://redis.io/docs/latest/commands/exec) cho đường upsert có transaction trong `applyChange`

## Nạp hàng loạt lúc khởi động (Bulk load on startup)

Method `bulkLoad` chạy pipeline một bộ ba `DEL` + `HSET` + `EXPIRE` cho mọi bản ghi, dùng API async của Lettuce với `setAutoFlushCommands(false)`. Toàn bộ lô được flush trong một lần round trip mạng duy nhất, nên việc nạp hàng nghìn bản ghi chỉ tốn một RTT cộng với thời gian Redis thực thi các lệnh cục bộ — thường chỉ vài chục mili giây, kể cả với một bảng tham chiếu lớn:

```java
public int bulkLoad(Iterable<Map<String, String>> records) {
    RedisAsyncCommands<String, String> async = connection.async();
    connection.setAutoFlushCommands(false);
    List<RedisFuture<?>> futures = new ArrayList<>();
    int loaded = 0;
    try {
        for (Map<String, String> record : records) {
            if (record == null) continue;
            String entityId = record.get("id");
            if (entityId == null || entityId.isEmpty()) continue;
            String cacheKey = cacheKey(entityId);
            futures.add(async.del(cacheKey));
            futures.add(async.hset(cacheKey, record));
            futures.add(async.expire(cacheKey, ttlSeconds));
            loaded += 1;
        }
        connection.flushCommands();
        for (RedisFuture<?> future : futures) {
            future.get();
        }
    } finally {
        connection.setAutoFlushCommands(true);
    }
    if (loaded > 0) prefetched.addAndGet(loaded);
    return loaded;
}
```

Lượt nạp hàng loạt cố ý không dùng transaction: trên đường khởi động chưa có ai đọc cache, các bản ghi không cần được áp dụng nguyên tử như một tập hợp, và bỏ qua `MULTI`/`EXEC` giúp pipeline nhanh. Cùng method này được dùng cho lượt nạp lại trực tiếp `/reprefetch`, điều này an toàn vì demo tạm dừng sync worker trong suốt chuỗi xoá-rồi-nạp-lại — xem [Nạp lại khi đang có tải](https://redis.io/docs/latest/develop/use-cases/prefetch-cache/java-lettuce/#re-prefetch-under-load) bên dưới. Nếu bạn gọi `bulkLoad` trực tiếp từ code của mình trên một cache đang phục vụ lượt đọc, hãy hoặc tạm dừng các bên ghi trước, hoặc viết lại nó thành một khối `MULTI`/`EXEC` duy nhất để bên gọi không thể thấy một bản ghi mới nạp được một nửa.

Dùng API async ở đây là quan trọng: API sync chặn chờ future của từng lệnh, điều này sẽ phá vỡ việc gom lô ngay cả khi đã tắt auto-flush. API async xếp hàng các lệnh cục bộ và chỉ flush chúng khi `flushCommands()` được gọi, rồi chờ các future kết quả theo lô.

## Chỉ đọc từ Redis (Reads from Redis only)

Method `get` chạy `HGETALL` và trả về hash đã cache. **Nó không quay về database chính khi miss.** Trong một hệ thống khoẻ mạnh, miss không bao giờ xảy ra; nếu có, ứng dụng báo nó lên như một lỗi và coi đó là sự cố của pipeline đồng bộ:

```java
public Result get(String entityId) {
    RedisCommands<String, String> sync = connection.sync();
    String cacheKey = cacheKey(entityId);

    long startedNs = System.nanoTime();
    Map<String, String> cached = sync.hgetall(cacheKey);
    double redisLatencyMs = (System.nanoTime() - startedNs) / 1_000_000.0;

    if (cached != null && !cached.isEmpty()) {
        hits.incrementAndGet();
        return new Result(cached, true, redisLatencyMs);
    }
    misses.incrementAndGet();
    return new Result(null, false, redisLatencyMs);
}
```

Đây là điểm khác biệt hành vi then chốt so với [cache-aside](https://redis.io/docs/latest/develop/use-cases/cache-aside): đường xử lý request không bao giờ chạm tới database chính, nên các lượt đọc dữ liệu tham chiếu không thể góp phần vào tải của database chính.

## Áp dụng sync event (Applying sync events)

Sync worker gọi `applyChange` cho mỗi thay đổi trên database chính. Với `upsert`, helper ghi lại hash trong cache và làm mới TTL lưới an toàn trong một khối `MULTI`/`EXEC`, để cache không bao giờ giữ một hỗn hợp cũ lẫn mới giữa các field. Với `delete`, nó xoá key trong cache:

```java
public void applyChange(Map<String, Object> change) {
    // ... validate op and id ...
    if ("upsert".equals(op)) {
        Map<String, String> fields = (Map<String, String>) change.get("fields");
        if (fields == null || fields.isEmpty()) return;
        txLock.lock();
        try {
            sync.multi();
            sync.del(cacheKey);
            sync.hset(cacheKey, fields);
            sync.expire(cacheKey, ttlSeconds);
            sync.exec();
        } finally {
            txLock.unlock();
        }
    } else if ("delete".equals(op)) {
        sync.del(cacheKey);
    }
    // ... record sync_events_applied counter and lag sample ...
}
```

Lệnh `DEL` trước `HSET` đảm bảo hash trong cache chứa đúng các field mà bản ghi ở database chính đang có — những field đã bị bỏ khỏi database chính sẽ không còn sót lại trong Redis.

Một điểm riêng của Lettuce: một `StatefulRedisConnection` duy nhất là thread-safe với từng lời gọi lệnh riêng lẻ, nhưng `MULTI`/`EXEC` là trạng thái gắn với kết nối. Nếu hai thread cùng lúc thực hiện transaction trên cùng một kết nối, các lệnh được xếp hàng của chúng sẽ đan xen vào nhau. Demo dùng chung một kết nối giữa các HTTP handler và sync worker, nên `txLock` (một `ReentrantLock`) tuần tự hoá mọi chuỗi có transaction. Trong production, bạn sẽ cấp cho mỗi bên gọi có dùng transaction một kết nối riêng từ một pool (xem [Sử dụng trong production](https://redis.io/docs/latest/develop/use-cases/prefetch-cache/java-lettuce/#production-usage)) hoặc chuyển đường upsert vào một Lua script để tính nguyên tử nằm ở phía server và không cần khoá phía client.

## Sync worker (The sync worker)

`SyncWorker` chạy một daemon thread chặn chờ trên hàng đợi thay đổi của database chính với một timeout ngắn. Mỗi thay đổi được áp dụng vào Redis ngay khi nó đến
([source](https://github.com/redis/docs/blob/main/content/develop/use-cases/prefetch-cache/java-lettuce/SyncWorker.java)):

```java
private void run() {
    while (!stopRequested) {
        if (pauseRequested) {
            // park until resume() ...
            continue;
        }
        Map<String, Object> change = primary.nextChange(pollTimeoutMs);
        if (change == null) continue;
        try {
            cache.applyChange(change);
        } catch (Exception exc) {
            System.err.printf("[sync] failed to apply %s: %s%n",
                    change, exc.getMessage());
        }
    }
}
```

Trong production, vòng lặp này được thay bằng một consumer CDC đọc từ output stream Redis của RDI, Kafka topic của Debezium, hoặc một change feed tương đương. Hình dạng vẫn giữ nguyên: lấy hết event, áp dụng chúng vào Redis, tiến offset của consumer lên.

## Vô hiệu hoá và nạp lại (Invalidation and re-prefetch)

Có hai helper dùng cho test và khôi phục:

* `invalidate(entityId)` xoá một key cache. Demo dùng nó để mô phỏng một sự cố pipeline đồng bộ trên một bản ghi.
* `clear()` chạy `SCAN MATCH cache:category:*` và xoá mọi key dưới tiền tố đó. Demo dùng nó để mô phỏng việc mất toàn bộ cache.

Trong cả hai trường hợp, đường khôi phục là gọi lại `bulkLoad(primary.listRecords())` — nạp lại từ database chính. Demo cung cấp việc này dưới dạng nút "Re-prefetch", để bạn thấy cache trở lại trạng thái được làm nóng hoàn toàn chỉ trong một thao tác.

### Nạp lại khi đang có tải (Re-prefetch under load)

`clear()` và `bulkLoad()` không nguyên tử so với sync worker. Nếu một change event đến trong khoảng giữa lúc chụp snapshot (`primary.listRecords()`) và lúc ghi hàng loạt, lượt ghi hàng loạt có thể ghi đè một giá trị mới hơn; nếu một change event đến trong khoảng giữa `SCAN` và `DEL` của `clear()`, entry vừa bị xoá có thể lập tức được tạo lại. Các handler `/clear` và `/reprefetch` của demo giải quyết điều này bằng cách tạm dừng sync worker quanh thao tác đó:

```java
sync.pause(2000);
try {
    cache.clear();
    cache.bulkLoad(primary.listRecords());
} finally {
    sync.resume();
}
```

`pause()` chờ worker xử lý xong event nó đang áp dụng, cho vòng lặp chạy tạm dừng, rồi trả về. Các change event đến trong lúc tạm dừng nằm lại trong hàng đợi của database chính và được áp dụng theo thứ tự khi `resume()` được gọi, nên không event nào bị mất.

## Thống kê hit/miss (Hit/miss accounting)

Helper giữ các bộ đếm trong process cho số lần hit, miss, số bản ghi đã nạp trước, số sync event đã áp dụng, và độ trễ trung bình giữa một thay đổi ở database chính và lúc nó được áp dụng vào Redis. Giao diện demo hiển thị chúng để bạn xác nhận cache đang gánh mọi lượt đọc và sync worker đang theo kịp:

```java
public Map<String, Object> stats() {
    long h = hits.get();
    long m = misses.get();
    long total = h + m;
    double hitRate = total == 0 ? 0.0 : Math.round(1000.0 * h / total) / 10.0;
    double avgLag;
    synchronized (lagLock) {
        avgLag = syncLagSamples == 0
                ? 0.0
                : Math.round(100.0 * syncLagMsTotal / syncLagSamples) / 100.0;
    }
    Map<String, Object> stats = new LinkedHashMap<>();
    stats.put("hits", h);
    stats.put("misses", m);
    stats.put("hit_rate_pct", hitRate);
    stats.put("prefetched", prefetched.get());
    stats.put("sync_events_applied", syncEventsApplied.get());
    stats.put("sync_lag_ms_avg", avgLag);
    return stats;
}
```

Trong production, bạn sẽ phát các số liệu này dưới dạng counter và gauge của Micrometer hoặc đẩy chúng vào pipeline metric của bạn. Metric độ trễ đồng bộ (sync lag) là quan trọng nhất: một sự tăng đột ngột cho thấy pipeline CDC đang bị tụt lại phía sau.

## Điều kiện tiên quyết (Prerequisites)

Trước khi chạy demo, hãy đảm bảo rằng:

* Redis đang chạy và có thể truy cập được. Mặc định, demo kết nối tới `localhost:6379`.
* Đã cài JDK 17 trở lên (demo dùng text block của Java cho HTML viết inline).
* File JAR của Lettuce (cùng các dependency Netty + Reactor của nó) nằm trên classpath.
  Lấy chúng từ
  [Maven Central](https://repo1.maven.org/maven2/io/lettuce/lettuce-core/),
  hoặc qua Maven/Gradle trong một project.

Nếu Redis server của bạn chạy ở nơi khác, hãy khởi động demo với `--redis-host` và `--redis-port`.

## Chạy demo (Running the demo)

### Lấy các file source (Get the source files)

Demo gồm bốn file Java. Tải chúng từ [thư mục source `java-lettuce`](https://github.com/redis/docs/tree/main/content/develop/use-cases/prefetch-cache/java-lettuce) trên GitHub, hoặc lấy bằng `curl`:

```bash
mkdir prefetch-cache-demo && cd prefetch-cache-demo
BASE=https://raw.githubusercontent.com/redis/docs/main/content/develop/use-cases/prefetch-cache/java-lettuce
curl -O $BASE/PrefetchCache.java
curl -O $BASE/MockPrimaryStore.java
curl -O $BASE/SyncWorker.java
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
javac -cp 'lib/*' PrefetchCache.java MockPrimaryStore.java SyncWorker.java DemoServer.java
java -cp '.:lib/*' DemoServer --port 8786 --redis-host localhost --redis-port 6379
```

(Trong đó `lib/` chứa `lettuce-core`, `reactor-core`, `reactive-streams`, và các file jar Netty liên quan.)

Bạn sẽ thấy kết quả tương tự như:

```text
Redis prefetch-cache demo server listening on http://127.0.0.1:8786
Using Redis at localhost:6379 with cache prefix 'cache:category:' and TTL 3600s
Prefetched 5 records in 90.9 ms; sync worker running
```

Sau khi khởi động server, mở `http://localhost:8786`.

Demo server chỉ dùng các thư viện JDK tiêu chuẩn cho xử lý HTTP và đồng thời:

* [`com.sun.net.httpserver.HttpServer`](https://docs.oracle.com/en/java/javase/21/docs/api/jdk.httpserver/com/sun/net/httpserver/HttpServer.html) cho web server
* [`java.util.concurrent.Executors`](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/Executors.html) cho thread pool xử lý request và daemon của sync worker
* [`java.util.concurrent.LinkedBlockingQueue`](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/LinkedBlockingQueue.html) cho change feed trong process của database chính

Nó cung cấp một trang tương tác nhỏ, nơi bạn có thể:

* Xem những ID nào đang có trong cache và trong database chính, đặt cạnh nhau
* Đọc một danh mục qua cache và xác nhận mọi lượt đọc đều là hit
* Cập nhật một field ở database chính và quan sát sync worker ghi lại hash trong cache
* Thêm và xoá danh mục, và quan sát chúng xuất hiện rồi biến mất khỏi cache
* Vô hiệu hoá một key hoặc xoá toàn bộ cache để mô phỏng sự cố pipeline đồng bộ
* Nạp lại từ database chính để khôi phục từ trạng thái cache bị hỏng
* Theo dõi độ trễ đồng bộ trung bình, và xác nhận số lượt đọc database chính vẫn là một cho tới khi bạn nạp lại — mỗi lần `/reprefetch` thêm một lượt đọc database chính để chụp snapshot, nhưng lưu lượng request thông thường không bao giờ chạm tới database chính

## Store chính giả lập (The mock primary store)

Để demo tự chứa đủ mọi thứ, ví dụ có kèm một `MockPrimaryStore` đóng vai một database nguồn gốc (source-of-truth)
([source](https://github.com/redis/docs/blob/main/content/develop/use-cases/prefetch-cache/java-lettuce/MockPrimaryStore.java)):

```java
public class MockPrimaryStore {
    public MockPrimaryStore(int readLatencyMs) { ... }

    public List<Map<String, String>> listRecords() {
        Thread.sleep(readLatencyMs);
        // ...
    }

    public boolean updateField(String entityId, String field, String value) {
        synchronized (lock) {
            // ... mutate the record ...
            emitChangeLocked(CHANGE_OP_UPSERT, entityId, copy);
        }
        return true;
    }
}
```

Mỗi thay đổi thêm một change event vào một [`LinkedBlockingQueue`](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/LinkedBlockingQueue.html) trong process. Sync worker lấy event từ hàng đợi với timeout 50 ms và áp dụng từng event vào Redis. Khoá thay đổi (mutation lock) được giữ suốt cả việc cập nhật bản ghi lẫn lệnh `offer` vào hàng đợi, nên các cập nhật đồng thời sinh ra change event theo đúng thứ tự thay đổi của chúng — một yêu cầu về tính đúng đắn mà bài test race condition pause/resume của demo dựa vào. Trong một hệ thống thực, hàng đợi được thay bằng một pipeline CDC — RDI trên Redis Enterprise hoặc Debezium kèm một Redis consumer trên Redis mã nguồn mở.

## Sử dụng trong production (Production usage)

Hướng dẫn này cố ý dùng một demo cục bộ nhỏ để bạn có thể tập trung vào pattern prefetch-cache. Trong production, bạn thường sẽ muốn gia cố một số khía cạnh của nó.

### Dùng connection pool cho transaction (Use a connection pool for transactions)

Demo dùng chung một `StatefulRedisConnection` giữa các HTTP handler và sync worker, và tuần tự hoá mọi khối `MULTI`/`EXEC` bằng một `ReentrantLock` trong process. Trong production, hãy dùng [`ConnectionPoolSupport`](https://github.com/redis/lettuce/wiki/Connection-Pooling) để mỗi bên gọi có dùng transaction (hoặc mỗi partition của sync worker, nếu bạn chia shard change feed) nhận một kết nối riêng. Khi mỗi transaction đã có kết nối chuyên dụng, bạn có thể bỏ hẳn `txLock`. Một phương án khác là gộp upsert `DEL`+`HSET`+`EXPIRE` vào một Lua script nhỏ được gọi bằng `EVAL` — nguyên tử ở phía server, không cần khoá phía client, và chỉ một lần round trip mạng cho mỗi event.

### Thay hàng đợi thay đổi trong process bằng một pipeline CDC thực sự (Replace the in-process change queue with a real CDC pipeline)

Hàng đợi trong process của demo là thứ thay thế đơn giản nhất có thể cho một change feed CDC. Trong production, change feed nằm bên ngoài process của ứng dụng: một pipeline RDI được cấu hình với database chính của bạn, các connector Debezium ghi vào Kafka hoặc một Redis stream, hoặc ứng dụng của bạn tự publish change event một cách tường minh từ đường ghi. Dù chọn cách nào, phía consumer vẫn giữ nguyên — đọc event, áp dụng chúng vào Redis, tiến offset lên.

### Dùng TTL dài làm lưới an toàn, không phải TTL để giữ dữ liệu tươi (Use a long safety-net TTL, not a freshness TTL)

TTL trên mỗi key cache là một **lưới an toàn**: nó giới hạn bộ nhớ nếu pipeline đồng bộ âm thầm dừng lại, để một consumer bị kẹt không thể để dữ liệu cũ nằm trong Redis vô thời hạn. TTL không phải là cơ chế giữ dữ liệu tươi — độ tươi đến từ sync worker, thứ làm mới TTL ở mỗi event thêm hoặc cập nhật (event xoá thì xoá key). Hãy chọn một TTL dài hơn thoải mái so với độ trễ đồng bộ trong trường hợp xấu nhất cộng với khoảng thời gian cảnh báo của bạn, để một trục trặc đồng bộ tạm thời không bao giờ làm hết hạn các key nóng.

### Quyết định làm gì khi cache miss (Decide what to do on a cache miss)

Một prefetch cache coi miss là lỗi hoặc là bản ghi không tồn tại. Hai chiến lược hợp lý là:

* **Trả 404 cho user.** Phù hợp khi cache là nguồn có thẩm quyền cho việc tra cứu — ví dụ, khi user yêu cầu một danh mục theo ID và ID đó không có trong cache.
* **Gọi người trực (page on-call).** Một tỷ lệ miss kéo dài trên các ID mà bạn biết là tồn tại là một sự cố: hoặc việc nạp trước đã không chạy, hoặc pipeline đồng bộ bị hỏng.

Dù chọn cách nào, đừng quay về database chính trên đường đọc — đó là việc của cache-aside, và trộn lẫn hai pattern sẽ phá vỡ đảm bảo cô lập tải mà prefetch mang lại.

### Giới hạn tập dữ liệu làm việc trong phạm vi vừa bộ nhớ (Bound the working set to what fits in memory)

Prefetch chỉ hoạt động nếu toàn bộ tập dữ liệu vừa trong bộ nhớ Redis, kèm khoảng dư. Hãy ước lượng kích thước dữ liệu tham chiếu của bạn, nhân với một hệ số tăng trưởng, và xác nhận kết quả vừa trong `maxmemory` của Redis instance trừ đi phần mà các use case khác cần. Nếu tập dữ liệu làm việc tăng vượt quá khả năng chứa của Redis, hãy chuyển tập dữ liệu đó sang pattern cache-aside — đường xử lý request sẽ phải chịu độ trễ khi miss, nhưng bạn sẽ không bị hết bộ nhớ (OOM).

### Định kỳ đối chiếu với database chính (Reconcile periodically against the primary)

Các pipeline CDC có tính nhất quán sau cùng (eventually consistent): một event có thể bị mất (broker gặp sự cố, consumer bị crash, cấu hình bị lệch) và cache có thể âm thầm lệch khỏi nguồn. Hãy chạy một job đối chiếu định kỳ, đọc lại toàn bộ bản ghi ở database chính, so sánh chúng với cache, rồi hoặc nạp lại toàn bộ hoặc sửa từng entry. Ngay cả chạy mỗi ngày một lần cũng bắt được những độ lệch mà việc kiểm tra tuỳ hứng sẽ bỏ sót.

### Cân nhắc các API async hoặc reactive (Consider the async or reactive APIs)

Với các ứng dụng thông lượng cao hoặc hướng sự kiện, API `async()` (dựa trên `CompletionStage`) hoặc `reactive()` (Project Reactor) của Lettuce cho phép các thread xử lý request trả về ngay lập tức trong khi công việc trên Redis tiếp tục. Cấu trúc prefetch-cache vẫn y hệt — thay các lời gọi đồng bộ `hgetall` / `multi`/`exec` bằng các phiên bản async tương ứng và nối chuỗi chúng lại. Đường nạp hàng loạt trong helper này vốn đã dùng API async để gom lô pipeline.

### Đặt namespace cho key cache trong các Redis deployment dùng chung (Namespace cache keys in shared Redis deployments)

Nếu nhiều ứng dụng dùng chung một Redis deployment, hãy thêm tiền tố là tên ứng dụng vào key cache (`cache:billing:category:{id}`) để các service khác nhau không ghi đè entry của nhau. Helper nhận tham số `prefix` chính là cho mục đích này.

### Kiểm tra trực tiếp các entry đã cache trong Redis (Inspect cached entries directly in Redis)

Khi test hoặc xử lý sự cố, hãy kiểm tra trực tiếp các key cache đã lưu để xác nhận lượt nạp hàng loạt và sync worker đang ghi đúng những gì bạn mong đợi:

```bash
redis-cli --scan --pattern 'cache:category:*'
redis-cli HGETALL cache:category:cat-001
redis-cli TTL cache:category:cat-001
```

Nếu thiếu key cho một ID vẫn còn tồn tại ở database chính, thì hoặc việc nạp trước đã không chạy, hoặc key đã hết hạn mà không được làm mới bởi sync, hoặc ai đó đã vô hiệu hoá nó. Nếu key vẫn còn cho một ID đã bị xoá ở database chính, thì event xoá chưa được áp dụng. Nếu TTL trên một key nóng thấp hơn nhiều so với giá trị lưới an toàn đã cấu hình, thì sync worker đang không theo kịp.

## Tìm hiểu thêm (Learn more)

* [Hướng dẫn Lettuce](https://redis.io/docs/latest/develop/clients/lettuce) - Cài đặt và sử dụng Redis client Lettuce
* [Lệnh HSET](https://redis.io/docs/latest/commands/hset) - Ghi các field của hash
* [Lệnh HGETALL](https://redis.io/docs/latest/commands/hgetall) - Đọc mọi field của một hash
* [Lệnh EXPIRE](https://redis.io/docs/latest/commands/expire) - Đặt thời hạn hết hạn cho key, tính bằng giây
* [Lệnh DEL](https://redis.io/docs/latest/commands/del) - Xoá một key khi vô hiệu hoá hoặc khi có sync event xoá
* [Lệnh SCAN](https://redis.io/docs/latest/commands/scan) - Duyệt keyspace đã cache mà không chặn server
* [Lệnh TTL](https://redis.io/docs/latest/commands/ttl) - Kiểm tra thời gian lưới an toàn còn lại trên một key
* [Lệnh MULTI](https://redis.io/docs/latest/commands/multi) / [Lệnh EXEC](https://redis.io/docs/latest/commands/exec) - Đường upsert có transaction trong `applyChange`
* [Redis Data Integration](https://redis.io/docs/latest/integrate/redis-data-integration) - CDC vào Redis dựa trên cấu hình, trên Redis Enterprise và Redis Cloud

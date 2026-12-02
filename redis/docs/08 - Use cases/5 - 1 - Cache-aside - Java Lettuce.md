# Redis cache-aside với Java (Lettuce)

> Nguồn: <https://redis.io/docs/latest/develop/use-cases/cache-aside/java-lettuce/>
> Hiện thực một lớp cache-aside dựa trên Redis trong Java với Lettuce

Hướng dẫn này trình bày cách hiện thực một lớp cache-aside bằng Redis trong Java với client library [Lettuce](https://redis.io/docs/latest/develop/clients/lettuce). Nó kèm một web server cục bộ nhỏ được xây dựng trên `com.sun.net.httpserver` của JDK, để bạn có thể thấy cache hit, cache miss, việc vô hiệu hoá (invalidation) khi ghi, và cơ chế chống stampede hoạt động thực tế.

## Tổng quan (Overview)

Cache-aside là một trong những use case Redis phổ biến nhất cho các ứng dụng đọc nhiều. Thay vì truy vấn database chính ở mỗi request, ứng dụng kiểm tra Redis trước và chỉ quay về database chính khi bị miss. Kết quả được ghi trở lại Redis kèm một TTL, để lần đọc tiếp theo được phục vụ từ bộ nhớ.

Điều đó mang lại cho bạn:

* Lượt đọc dưới một mili giây cho tập dữ liệu nóng (hot working set)
* Độ cũ có giới hạn — mọi entry đều hết hạn trong một khoảng thời gian đã biết
* Giảm tải cho database chính tương ứng với tỷ lệ hit
* Cập nhật theo từng field mà không phải serialize lại toàn bộ bản ghi
* Bảo vệ trước cache stampede khi các key phổ biến hết hạn lúc tải cao

Trong ví dụ này, mỗi sản phẩm được cache được lưu dưới dạng một Redis hash tại key dạng `cache:product:{id}`. Hash chứa các field của sản phẩm (`id`, `name`, `price_cents`, `stock`) và key có một TTL để độ cũ của dữ liệu được giới hạn tự động.

Hướng dẫn này dùng API lệnh đồng bộ của Lettuce (`StatefulRedisConnection.sync()`). Lettuce cũng cung cấp các API bất đồng bộ (`async()`) và reactive (`reactive()`) trên cùng kết nối — pattern cache-aside áp dụng gọn gàng cho cả hai, nhưng code đồng bộ giúp helper ngắn gọn và dễ theo dõi.

## Cách hoạt động (How it works)

Luồng xử lý ở mỗi lần đọc như sau:

1. Ứng dụng gọi `cache.get(productId, primary::read)`
2. Helper chạy `HGETALL` trên `cache:product:{id}`
3. Khi hit, hash đã cache được trả về trực tiếp
4. Khi miss, helper lấy một khoá single-flight (chỉ cho một luồng đi nạp dữ liệu) dựa trên Lua và gọi loader để lấy dữ liệu từ database chính
5. Helper ghi kết quả trở lại Redis bằng `HSET` cùng với `EXPIRE` rồi nhả khoá
6. Các thread đồng thời không lấy được khoá sẽ chờ một chút để cache được điền dữ liệu, rồi trả về giá trị đó thay vì tự đọc từ database chính

Khi ghi, ứng dụng cập nhật database chính rồi xoá key trong cache, để lần đọc tiếp theo điền lại dữ liệu từ giá trị nguồn mới.

## Helper cache-aside (The cache-aside helper)

Class `RedisCache` bọc các thao tác cache-aside
([source](https://github.com/redis/docs/blob/main/content/develop/use-cases/cache-aside/java-lettuce/RedisCache.java)):

```java
import io.lettuce.core.RedisClient;
import io.lettuce.core.RedisURI;
import io.lettuce.core.api.StatefulRedisConnection;

RedisClient client = RedisClient.create(
    RedisURI.builder().withHost("localhost").withPort(6379).build());
StatefulRedisConnection<String, String> connection = client.connect();

MockPrimaryStore primary = new MockPrimaryStore(150);
RedisCache cache = new RedisCache(connection);

// Read through the cache.
RedisCache.Result result = cache.get("p-001", primary::read);
System.out.printf("hit=%s latency=%.2fms record=%s%n",
    result.hit, result.redisLatencyMs, result.record);

// Update a single field without rewriting the whole record.
cache.updateField("p-001", "stock", "41");

// Invalidate the cache key on a write to the primary.
primary.updateField("p-001", "price_cents", "699");
cache.invalidate("p-001");
```

### Mô hình dữ liệu (Data model)

Mỗi sản phẩm được cache được lưu trong một Redis hash:

```text
cache:product:p-001
  id          = p-001
  name        = Sourdough Loaf
  price_cents = 650
  stock       = 42
```

Bản hiện thực dùng:

* [`HGETALL`](https://redis.io/docs/latest/commands/hgetall) để đọc bản ghi đã cache
* [`HSET`](https://redis.io/docs/latest/commands/hset) cùng với [`EXPIRE`](https://redis.io/docs/latest/commands/expire) để điền lại dữ liệu sau khi miss
* [`DEL`](https://redis.io/docs/latest/commands/del) để vô hiệu hoá khi ghi
* [`TTL`](https://redis.io/docs/latest/commands/ttl) để hiển thị thời gian còn lại trước khi dữ liệu bị coi là cũ trên giao diện demo
* [`EVAL`](https://redis.io/docs/latest/commands/eval) cho khoá single-flight bằng Lua để ngăn stampede
* [`WATCH`](https://redis.io/docs/latest/commands/watch)/[`MULTI`](https://redis.io/docs/latest/commands/multi)/[`EXEC`](https://redis.io/docs/latest/commands/exec) cho luồng cập nhật field có điều kiện

## Đọc theo cache-aside (Cache-aside reads)

Method `get()` chạy `HGETALL` trên key cache trước. Khi hit, nó trả về hash đã cache và tăng bộ đếm hit. Khi miss, nó giao cho một loader single-flight:

```java
public Result get(String entityId, Function<String, Map<String, String>> loader) {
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
    Map<String, String> record = loadWithSingleFlight(entityId, loader);
    return new Result(record, false, redisLatencyMs);
}
```

`Result` được trả về có kèm thời gian round trip tới Redis đã đo được, để giao diện demo có thể hiển thị sự khác biệt về độ trễ giữa một lần hit và một lần miss.

## Chống stampede bằng khoá Lua (Stampede protection with a Lua lock)

Khi một key phổ biến hết hạn, mọi reader đồng thời đều thấy miss cùng một lúc. Nếu không có phối hợp, tất cả sẽ truy vấn database chính và ghi đè cache một cách dư thừa — đây là *cache stampede*.

Helper dùng một Lua script rất nhỏ để lấy một khoá có thời hạn ngắn một cách nguyên tử. Chỉ thread thắng lệnh `SET NX` mới trở thành bên nạp dữ liệu từ database chính; các thread còn lại poll cache một lúc và trả về giá trị mà bên giữ khoá ghi vào:

```lua
-- Acquire a short-lived lock with SET NX PX. Returns 1 on acquire, 0 otherwise.
if redis.call('SET', KEYS[1], ARGV[1], 'NX', 'PX', ARGV[2]) then
    return 1
end
return 0
```

Một script thứ hai chỉ nhả khoá nếu bên gọi vẫn còn sở hữu nó, để một khoá đã hết hạn và được người khác lấy lại sẽ không bị nhả nhầm:

```lua
if redis.call('GET', KEYS[1]) == ARGV[1] then
    return redis.call('DEL', KEYS[1])
end
return 0
```

Phía Java chạy cả hai script qua `eval()` ở mỗi lần miss:

```java
private Map<String, String> loadWithSingleFlight(
        String entityId,
        Function<String, Map<String, String>> loader) {
    RedisCommands<String, String> sync = connection.sync();
    String cacheKey = cacheKey(entityId);
    String lockKey = lockKey(entityId);
    String token = randomToken();

    Long acquired = sync.eval(
            ACQUIRE_LOCK_SCRIPT,
            ScriptOutputType.INTEGER,
            new String[]{lockKey},
            token,
            Integer.toString(lockTtlMs));
    if (acquired != null && acquired == 1L) {
        try {
            Map<String, String> record = loader.apply(entityId);
            if (record == null) return null;
            txLock.lock();
            try {
                sync.multi();
                sync.del(cacheKey);
                sync.hset(cacheKey, record);
                sync.expire(cacheKey, ttl);
                sync.exec();
            } finally {
                txLock.unlock();
            }
            return record;
        } finally {
            sync.eval(RELEASE_LOCK_SCRIPT, ScriptOutputType.INTEGER,
                new String[]{lockKey}, token);
        }
    }

    stampedesSuppressed.incrementAndGet();
    long deadline = System.nanoTime() + (long) lockTtlMs * 1_000_000L;
    while (System.nanoTime() < deadline) {
        Thread.sleep(waitPollMs);
        Map<String, String> cached = sync.hgetall(cacheKey);
        if (cached != null && !cached.isEmpty()) return cached;
    }
    return loader.apply(entityId);
}
```

`token` duy nhất cho mỗi bên gọi chính là thứ khiến script nhả khoá trở nên an toàn — chỉ thread thực sự đang giữ khoá mới có thể nhả nó.

## Vô hiệu hoá khi ghi (Invalidation on write)

Khi có một lượt ghi vào database chính, ứng dụng vô hiệu hoá key trong cache. Lần đọc tiếp theo sẽ lấy dữ liệu mới từ database chính:

```java
public boolean invalidate(String entityId) {
    return connection.sync().del(cacheKey(entityId)) == 1L;
}
```

Đây là pattern đơn giản và an toàn nhất: đừng bao giờ cố gắng giữ cache và database chính đồng bộ trực tiếp, chỉ cần xoá entry trong cache và để lần đọc tiếp theo điền lại dữ liệu.

## Cập nhật theo field (Field-level updates)

Vì mỗi bản ghi được lưu dưới dạng hash, helper cache cũng có thể cập nhật một field ngay tại chỗ mà không phải serialize lại toàn bộ bản ghi. Lượt cập nhật chỉ ghi nếu entry đã có trong cache, nên một bản ghi không đầy đủ sẽ không bao giờ xuất hiện trong Redis:

```java
public boolean updateField(String entityId, String field, String value) {
    RedisCommands<String, String> sync = connection.sync();
    String cacheKey = cacheKey(entityId);
    txLock.lock();
    try {
        while (true) {
            sync.watch(cacheKey);
            if (sync.exists(cacheKey) == 0L) {
                sync.unwatch();
                return false;
            }
            sync.multi();
            sync.hset(cacheKey, field, value);
            sync.expire(cacheKey, ttl);
            TransactionResult result = sync.exec();
            if (result.wasDiscarded()) continue; // WATCH detected a change — retry.
            return true;
        }
    } finally {
        txLock.unlock();
    }
}
```

Một điểm tinh tế riêng của Lettuce: một `StatefulRedisConnection` duy nhất là thread-safe với từng lời gọi lệnh riêng lẻ, nhưng `WATCH`/`MULTI`/`EXEC` là trạng thái gắn với kết nối (connection-scoped). Hai thread cùng lúc thực hiện transaction trên cùng một kết nối sẽ đan xen vào nhau — các lệnh dành cho transaction này sẽ bị xếp hàng vào bên trong transaction kia. Demo dùng chung một kết nối cho các HTTP handler, nên `txLock` tuần tự hoá mọi khối transaction: cả việc cập nhật theo field ở trên *lẫn* việc điền lại dữ liệu khi miss bên trong `loadWithSingleFlight`. Trong production, bạn sẽ cấp cho mỗi bên gọi có dùng transaction một kết nối riêng từ một pool (xem [Sử dụng trong production](https://redis.io/docs/latest/develop/use-cases/cache-aside/java-lettuce/#production-usage)) và bỏ hẳn khoá này.

## Thống kê hit/miss (Hit/miss accounting)

Helper giữ các bộ đếm trong process cho số lần hit, miss, và số stampede đã bị khoá single-flight chặn lại. Giao diện demo hiển thị chúng để bạn thấy cache đang gánh tải:

```java
public Map<String, Object> stats() {
    long h = hits.get();
    long m = misses.get();
    long total = h + m;
    double hitRate = total == 0 ? 0.0 : ((long) (1000.0 * h / total)) / 10.0;
    Map<String, Object> stats = new HashMap<>();
    stats.put("hits", h);
    stats.put("misses", m);
    stats.put("stampedes_suppressed", stampedesSuppressed.get());
    stats.put("hit_rate_pct", hitRate);
    return stats;
}
```

Trong production, bạn sẽ phát (emit) các số liệu này dưới dạng counter của Micrometer hoặc đẩy chúng vào pipeline metric của bạn, thay vì giữ chúng dưới dạng `AtomicLong` trong bộ nhớ process.

## Điều kiện tiên quyết (Prerequisites)

Trước khi chạy demo, hãy đảm bảo rằng:

* Redis đang chạy và có thể truy cập được. Mặc định, demo kết nối tới `localhost:6379`.
* Đã cài JDK 11 trở lên.
* File JAR của Lettuce (cùng các dependency Netty + Reactor của nó) nằm trên classpath.
  Lấy chúng từ
  [Maven Central](https://repo1.maven.org/maven2/io/lettuce/lettuce-core/),
  hoặc qua Maven/Gradle trong một project.

Nếu Redis server của bạn chạy ở nơi khác, hãy khởi động demo với `--redis-host` và `--redis-port`.

## Chạy demo (Running the demo)

### Lấy Lettuce và các dependency của nó (Get Lettuce and its dependencies)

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

Một demo server cục bộ được kèm theo để cho thấy lớp cache-aside hoạt động thực tế
([source](https://github.com/redis/docs/blob/main/content/develop/use-cases/cache-aside/java-lettuce/DemoServer.java)):

```bash
javac -cp 'lib/*' RedisCache.java MockPrimaryStore.java DemoServer.java
java -cp '.:lib/*' DemoServer --port 8080 --redis-host localhost --redis-port 6379
```

(Trong đó `lib/` chứa `lettuce-core`, `reactor-core`, `reactive-streams`, và các file jar Netty liên quan.)

Demo server dùng các thư viện Java tiêu chuẩn cho xử lý HTTP và đồng thời:

* [`com.sun.net.httpserver.HttpServer`](https://docs.oracle.com/en/java/javase/21/docs/api/jdk.httpserver/com/sun/net/httpserver/HttpServer.html) cho web server
* [`java.util.concurrent`](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/package-summary.html) cho thread pool của bài test stampede
* [`java.security.SecureRandom`](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/security/SecureRandom.html) cho token khoá riêng của mỗi bên gọi

Nó cung cấp một trang tương tác nhỏ, nơi bạn có thể:

* Đọc một sản phẩm qua cache và xem đó là hit hay miss
* So sánh thời gian round trip tới Redis đo được với độ trễ đọc database chính được mô phỏng
* Xem TTL của cache đếm ngược giữa các request
* Cập nhật một field ở database chính và thấy cache tự động bị vô hiệu hoá
* Chạy một bài test stampede, bắn nhiều lượt đọc đồng thời vào một key vừa bị vô hiệu hoá và xác nhận chỉ một trong số đó tới được database chính
* Đặt lại các bộ đếm hit/miss bất cứ lúc nào

Sau khi khởi động server, mở `http://localhost:8080`.

## Store chính giả lập (The mock primary store)

Để demo tự chứa đủ mọi thứ, ví dụ có kèm một `MockPrimaryStore` đóng vai một database chậm dựa trên đĩa
([source](https://github.com/redis/docs/blob/main/content/develop/use-cases/cache-aside/java-lettuce/MockPrimaryStore.java)):

```java
public Map<String, String> read(String id) {
    try {
        Thread.sleep(readLatencyMs);
    } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
        return null;
    }
    // ...
}
```

Mỗi lần gọi `read()` đều sleep trong `readLatencyMs`, để sự khác biệt giữa cache hit và miss hiện rõ trên giao diện. Store cũng theo dõi tổng số lượt đọc database chính, thứ mà bài test stampede dùng để xác nhận single-flight đang hoạt động — với N reader đồng thời trên một key lạnh (chưa có trong cache), bạn sẽ thấy đúng một lượt đọc database chính.

Trong một ứng dụng thực tế, store này sẽ được thay bằng một truy vấn JDBC, một lời gọi HTTP tới service phía sau, hoặc bất kỳ nguồn nào chậm nhưng có thẩm quyền (authoritative).

## Sử dụng trong production (Production usage)

Hướng dẫn này cố ý dùng một demo cục bộ nhỏ để bạn có thể tập trung vào pattern cache-aside. Trong production, bạn thường sẽ muốn gia cố một số khía cạnh của nó.

### Chọn TTL khớp với mức chịu đựng dữ liệu cũ (Choose a TTL that matches your staleness tolerance)

TTL là giới hạn trên cho khoảng thời gian một giá trị cũ có thể được trả về. TTL ngắn hơn nghĩa là tỷ lệ hit thấp hơn và tải lên database chính nhiều hơn; TTL dài hơn nghĩa là tỷ lệ hit cao hơn và nhiều lượt đọc dữ liệu cũ hơn giữa các lần ghi. Hãy chọn giá trị khớp với mức chịu đựng dữ liệu cũ của nghiệp vụ, và kết hợp nó với việc vô hiệu hoá tường minh khi ghi cho những trường hợp bạn không thể chấp nhận bất kỳ dữ liệu cũ nào.

### Vô hiệu hoá, đừng cố giữ cache đồng bộ (Invalidate, don't try to keep the cache in sync)

Khi bản ghi gốc thay đổi, hãy xoá key trong cache thay vì ghi lại nó. Cache-aside bền vững chính vì nó không bao giờ giả định cache đang giữ giá trị mới nhất — khi miss, lần đọc tiếp theo luôn lấy lại từ database chính.

### Dùng connection pool cho transaction (Use a connection pool for transactions)

Demo dùng chung một `StatefulRedisConnection` giữa các thread và tuần tự hoá các khối WATCH/MULTI/EXEC bằng một khoá trong process. Trong production, hãy dùng [`ConnectionPoolSupport`](https://github.com/redis/lettuce/wiki/Connection-Pooling) để mỗi bên gọi có dùng transaction nhận một kết nối riêng. Bạn có thể bỏ khoá ở tầng ứng dụng khi mỗi transaction đã có kết nối chuyên dụng của riêng nó.

### Xử lý tường minh các bản ghi không tồn tại (Handle missing records explicitly)

Trong demo này, một bản ghi không tồn tại sẽ trả về `null` và không có gì được cache. Trong một hệ thống thực, bạn có thể muốn cache các giá trị đánh dấu "không tìm thấy" (sentinel) với TTL ngắn để hấp thụ tải từ các lượt dò tìm ID không tồn tại, đồng thời đảm bảo TTL của sentinel ngắn hơn TTL của entry có dữ liệu, để một bản ghi mới được tạo nhanh chóng hiển thị.

### Tinh chỉnh TTL của khoá single-flight (Tune the single-flight lock TTL)

TTL của khoá cần dài hơn độ trễ đọc database chính trong trường hợp xấu nhất, để một loader chậm không bị mất khoá giữa chừng. Token duy nhất trong `RELEASE_LOCK_SCRIPT` đảm bảo bên gọi ban đầu không xoá khoá của người khác nếu khoá của nó đã hết hạn.

### Cân nhắc các API async hoặc reactive (Consider the async or reactive APIs)

Với các ứng dụng thông lượng cao hoặc hướng sự kiện, API `async()` (dựa trên `CompletionStage`) hoặc `reactive()` (Project Reactor) của Lettuce cho phép bạn giữ các thread xử lý request rảnh rỗi trong khi loader đang chạy. Cấu trúc cache-aside vẫn y hệt — thay các lời gọi đồng bộ `hgetall` / `eval` / `multi` bằng các phiên bản async tương ứng và nối chuỗi chúng lại.

### Đặt namespace cho key cache trong các Redis deployment dùng chung (Namespace cache keys in shared Redis deployments)

Nếu nhiều ứng dụng dùng chung một Redis deployment, hãy thêm tiền tố là tên ứng dụng vào key cache (`cache:billing:product:{id}`) để các service khác nhau không ghi đè entry của nhau.

### Kiểm tra trực tiếp các entry đã cache trong Redis (Inspect cached entries directly in Redis)

Khi test hoặc xử lý sự cố, hãy kiểm tra trực tiếp key cache đã lưu để xác nhận ứng dụng đang ghi đúng các field và TTL bạn mong đợi:

```bash
redis-cli HGETALL cache:product:p-001
redis-cli TTL cache:product:p-001
```

## Tìm hiểu thêm (Learn more)

* [Hướng dẫn Lettuce](https://redis.io/docs/latest/develop/clients/lettuce) - Cài đặt và sử dụng Redis client Lettuce
* [Lệnh SET](https://redis.io/docs/latest/commands/set) - Đặt một string với các option TTL (`EX`, `PX`, `NX`)
* [Lệnh HSET](https://redis.io/docs/latest/commands/hset) - Ghi các field của hash
* [Lệnh HGETALL](https://redis.io/docs/latest/commands/hgetall) - Đọc mọi field của một hash
* [Lệnh EXPIRE](https://redis.io/docs/latest/commands/expire) - Đặt thời hạn hết hạn cho key, tính bằng giây
* [Lệnh DEL](https://redis.io/docs/latest/commands/del) - Xoá một key khi vô hiệu hoá
* [Lua scripting](https://redis.io/docs/latest/develop/programmability/eval-intro) - Khoá single-flight nguyên tử và giảm thiểu stampede

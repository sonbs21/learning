# Token bucket rate limiter với Redis và Java (Lettuce)

> Nguồn: <https://redis.io/docs/latest/develop/use-cases/rate-limiter/java-lettuce/>
> Hiện thực rate limiter theo thuật toán token bucket bằng Redis và Lua script trong Java với Lettuce

Hướng dẫn này trình bày cách hiện thực một rate limiter phân tán theo thuật toán token bucket bằng Redis và Lua script trong Java, với client library [`Lettuce`](https://redis.io/docs/latest/develop/clients/lettuce).

## Tổng quan (Overview)

Rate limiting (giới hạn tần suất) là một kỹ thuật quan trọng để kiểm soát tốc độ thực hiện các thao tác. Các trường hợp sử dụng phổ biến gồm:

* Giới hạn số request API theo từng user hoặc địa chỉ IP
* Ngăn chặn lạm dụng và bảo vệ trước các cuộc tấn công từ chối dịch vụ (denial-of-service)
* Đảm bảo phân bổ tài nguyên công bằng giữa nhiều client
* Điều tiết (throttle) các job nền hoặc các thao tác theo lô (batch)

**Thuật toán token bucket** là một cách tiếp cận rate limiting phổ biến, cho phép các đợt lưu lượng tăng đột biến (burst) trong khi vẫn duy trì giới hạn tốc độ trung bình theo thời gian. Hướng dẫn này trình bày bản hiện thực Java dùng client library [`Lettuce`](https://redis.io/docs/latest/develop/clients/lettuce), tận dụng `RedisClient` của Lettuce để quản lý kết nối, `StatefulRedisConnection` cho các kết nối đa hợp (multiplexed), và khả năng thực thi lệnh theo kiểu đồng bộ (synchronous), bất đồng bộ (asynchronous) và reactive.

## Cách hoạt động (How it works)

Thuật toán token bucket hoạt động giống như một cái xô (bucket) chứa các token:

1. **Khởi tạo (Initialization)**: Xô bắt đầu với số token tối đa (capacity)
2. **Nạp lại (Refill)**: Token được thêm vào xô với tốc độ không đổi (ví dụ: 1 token mỗi giây)
3. **Tiêu thụ (Consumption)**: Mỗi request tiêu thụ một token từ xô
4. **Quyết định (Decision)**: Nếu còn token, request được cho phép; ngược lại, nó bị từ chối
5. **Giới hạn dung lượng (Capacity limit)**: Xô không bao giờ vượt quá dung lượng tối đa

Cách tiếp cận này cho phép lưu lượng tăng đột biến (dùng các token đã tích luỹ) trong khi vẫn áp đặt giới hạn tốc độ trung bình theo thời gian.

### Vì sao dùng Redis? (Why use Redis?)

Redis lý tưởng cho rate limiting phân tán vì:

* **Thao tác nguyên tử (Atomic operations)**: Lua script được thực thi một cách nguyên tử, ngăn chặn race condition
* **Trạng thái dùng chung (Shared state)**: Nhiều application server có thể dùng chung cùng các bộ đếm rate limit
* **Hiệu năng cao (High performance)**: Các thao tác trong bộ nhớ cho độ trễ ở mức micro giây
* **Tự động hết hạn (Automatic expiration)**: Key có thể được đặt để tự động hết hạn (dù bản hiện thực này không dùng)

## Lua script (The Lua script)

Cốt lõi của bản hiện thực này là một Lua script chạy một cách nguyên tử trên Redis server. Điều này đảm bảo việc kiểm tra và cập nhật token bucket diễn ra trong một thao tác duy nhất, ngăn chặn race condition trong môi trường phân tán.

Script hoạt động như sau:

```lua
local key = KEYS[1]
local capacity = tonumber(ARGV[1])
local refill_rate = tonumber(ARGV[2])
local refill_interval = tonumber(ARGV[3])
local now = tonumber(ARGV[4])

-- Get current state or initialize
local bucket = redis.call('HMGET', key, 'tokens', 'last_refill')
local tokens = tonumber(bucket[1])
local last_refill = tonumber(bucket[2])

-- Initialize if this is the first request
if tokens == nil then
    tokens = capacity
    last_refill = now
end

-- Calculate token refill
local time_passed = now - last_refill
local refills = math.floor(time_passed / refill_interval)

if refills > 0 then
    tokens = math.min(capacity, tokens + (refills * refill_rate))
    last_refill = last_refill + (refills * refill_interval)
end

-- Try to consume a token
local allowed = 0
if tokens >= 1 then
    tokens = tokens - 1
    allowed = 1
end

-- Update state
redis.call('HMSET', key, 'tokens', tokens, 'last_refill', last_refill)

-- Return result: allowed (1 or 0) and remaining tokens
return {allowed, tokens}
```

### Phân tích script (Script breakdown)

1. **Lấy trạng thái (State retrieval)**: Dùng [`HMGET`](https://redis.io/docs/latest/commands/hmget) để lấy số token hiện tại và thời điểm nạp lại gần nhất từ một hash
2. **Khởi tạo (Initialization)**: Ở lần dùng đầu tiên, đặt số token bằng dung lượng tối đa
3. **Tính số token cần nạp lại (Token refill calculation)**: Tính xem cần thêm bao nhiêu token dựa trên thời gian đã trôi qua
4. **Áp đặt dung lượng (Capacity enforcement)**: Dùng `math.min()` để đảm bảo số token không bao giờ vượt quá dung lượng
5. **Tiêu thụ token (Token consumption)**: Giảm số token nếu còn
6. **Cập nhật trạng thái (State update)**: Dùng [`HMSET`](https://redis.io/docs/latest/commands/hmset) để lưu trạng thái mới
7. **Giá trị trả về (Return value)**: Trả về cả quyết định (cho phép/từ chối) lẫn số token còn lại

### Vì sao tính nguyên tử quan trọng (Why atomicity matters)

Nếu không thực thi nguyên tử, race condition có thể xảy ra:

* **Tiêu hai lần (Double spending)**: Hai request có thể đọc cùng một số token và cả hai đều thành công trong khi lẽ ra chỉ một request được phép
* **Mất cập nhật (Lost updates)**: Các cập nhật đồng thời có thể ghi đè thay đổi của nhau
* **Trạng thái không nhất quán (Inconsistent state)**: Số token và thời điểm nạp lại có thể bị lệch nhau

Dùng [`EVAL`](https://redis.io/docs/latest/commands/eval) hoặc [`EVALSHA`](https://redis.io/docs/latest/commands/evalsha) đảm bảo toàn bộ thao tác được thực thi nguyên tử, giúp an toàn cho các hệ thống phân tán.

## Cài đặt (Installation)

Thêm dependency Lettuce vào project của bạn:

* Nếu bạn dùng **Maven**:

  ```xml
  <dependency>
      <groupId>io.lettuce</groupId>
      <artifactId>lettuce-core</artifactId>
      <version>7.9.0.RELEASE</version>
  </dependency>
  ```

* Nếu bạn dùng **Gradle**:

  ```groovy
  implementation 'io.lettuce:lettuce-core:7.9.0.RELEASE'
  ```

### Lettuce so với Jedis (Lettuce vs Jedis)

Khác với [`Jedis`](https://redis.io/docs/latest/develop/clients/jedis), vốn dùng một connection pool (`JedisPool`) với mỗi kết nối một thread, Lettuce dùng một `RedisClient` duy nhất với các kết nối đa hợp thông qua `StatefulRedisConnection`. Điều này có nghĩa là:

* **Không cần connection pool**: Một kết nối duy nhất xử lý được nhiều request đồng thời
* **Thread-safe mặc định**: `StatefulRedisConnection` và các command interface của nó đều thread-safe
* **Sync, async và reactive**: Bạn có thể chọn mô hình thực thi phù hợp với ứng dụng của mình

## Sử dụng Java class (Using the Java class)

Class `TokenBucket` cung cấp một interface thread-safe cho rate limiting
([source](https://github.com/redis/docs/blob/main/content/develop/use-cases/rate-limiter/java-lettuce/TokenBucket.java)):

```java
import io.lettuce.core.RedisClient;
import io.lettuce.core.api.StatefulRedisConnection;

public class Main {
    public static void main(String[] args) {
        // Create a Redis client and connection
        RedisClient redisClient = RedisClient.create("redis://localhost:6379");
        StatefulRedisConnection<String, String> connection = redisClient.connect();

        // Create a rate limiter: 10 requests per second
        TokenBucket limiter = new TokenBucket(10, 1, 1.0, connection.sync());

        // Check if a request should be allowed
        TokenBucket.RateLimitResult result = limiter.allow("user:123");

        if (result.allowed()) {
            System.out.printf("Request allowed. %.0f tokens remaining.%n", result.remaining());
            // Process the request
        } else {
            System.out.println("Request denied. Rate limit exceeded.");
            // Return 429 Too Many Requests
        }

        // Clean up
        connection.close();
        redisClient.shutdown();
    }
}
```

Lưu ý rằng Lettuce nhận trực tiếp một `StatefulRedisConnection` thay vì một connection pool. Kết nối này là đa hợp, nên một kết nối duy nhất có thể xử lý an toàn các request đồng thời từ nhiều thread. Method `allow()` trả về một record `RateLimitResult` chứa cả quyết định lẫn số token còn lại.

### Các tham số cấu hình (Configuration parameters)

* **capacity**: Số token tối đa trong xô (quyết định kích thước burst)
* **refillRate**: Số token được thêm vào sau mỗi khoảng nạp lại
* **refillInterval**: Khoảng thời gian (tính bằng giây) giữa hai lần nạp lại

Ví dụ:
* `capacity=10, refillRate=1, refillInterval=1.0` cho phép 1 request mỗi giây, burst tối đa 10
* `capacity=100, refillRate=10, refillInterval=1.0` cho phép 10 request mỗi giây, burst tối đa 100
* `capacity=60, refillRate=1, refillInterval=60.0` cho phép 1 request mỗi phút, burst tối đa 60

### Key cho rate limit (Rate limit keys)

Tham số `key` xác định đối tượng mà bạn đang giới hạn. Các pattern phổ biến:

* **Theo user**: `user:{userId}` - Giới hạn riêng cho từng user
* **Theo địa chỉ IP**: `ip:{ipAddress}` - Giới hạn theo IP của client
* **Theo API endpoint**: `api:{endpoint}:{userId}` - Giới hạn khác nhau cho từng endpoint
* **Toàn cục (Global)**: `global:api` - Một giới hạn duy nhất dùng chung cho tất cả request

### Cache script với EVALSHA (Script caching with EVALSHA)

Bản hiện thực Java dùng [`EVALSHA`](https://redis.io/docs/latest/commands/evalsha) để đạt hiệu năng tối ưu. Ở lần dùng đầu tiên, Lua script được nạp vào Redis bằng lệnh `scriptLoad()` của Lettuce, và các lần gọi sau dùng mã hash SHA1 đã được cache. Nếu script bị đẩy ra khỏi cache, class sẽ tự động quay về dùng [`EVAL`](https://redis.io/docs/latest/commands/eval) và nạp lại script. SHA của script được tính một lần ở lần dùng đầu tiên và được cache cho các lần gọi sau.

```java
// The class handles script caching automatically.
// First call loads the script, subsequent calls use EVALSHA.
TokenBucket.RateLimitResult result1 = limiter.allow("user:123"); // Uses EVAL + caches
TokenBucket.RateLimitResult result2 = limiter.allow("user:123"); // Uses EVALSHA (faster)
```

### An toàn luồng (Thread safety)

Class `TokenBucket` là thread-safe vì `StatefulRedisConnection` của Lettuce vốn thread-safe và đa hợp các lệnh trên một kết nối duy nhất. Bạn có thể dùng chung một instance trong toàn bộ ứng dụng:

```java
// Create shared resources
RedisClient redisClient = RedisClient.create("redis://localhost:6379");
StatefulRedisConnection<String, String> connection = redisClient.connect();
TokenBucket limiter = new TokenBucket(10, 1, 1.0, connection.sync());

// Safe to call from multiple threads
ExecutorService executor = Executors.newFixedThreadPool(10);
for (int i = 0; i < 20; i++) {
    final int id = i;
    executor.submit(() -> {
        TokenBucket.RateLimitResult result = limiter.allow("shared:resource");
        System.out.printf("thread %d: allowed=%b remaining=%.0f%n",
                id, result.allowed(), result.remaining());
    });
}
executor.shutdown();

// Clean up when done
connection.close();
redisClient.shutdown();
```

### Sử dụng bất đồng bộ (Asynchronous usage)

Lettuce cũng hỗ trợ thực thi lệnh bất đồng bộ. Phiên bản async của rate limiter
([source](https://github.com/redis/docs/blob/main/content/develop/use-cases/rate-limiter/java-lettuce/AsyncTokenBucket.java)) trả về một `CompletableFuture<RateLimitResult>`:

```java
import io.lettuce.core.RedisClient;
import io.lettuce.core.api.StatefulRedisConnection;

RedisClient redisClient = RedisClient.create("redis://localhost:6379");
StatefulRedisConnection<String, String> connection = redisClient.connect();

AsyncTokenBucket limiter = new AsyncTokenBucket(10, 1, 1.0, connection.async());

limiter.allow("user:123").thenAccept(result -> {
    if (result.allowed()) {
        System.out.printf("Request allowed. %.0f tokens remaining.%n", result.remaining());
    } else {
        System.out.println("Request denied. Rate limit exceeded.");
    }
}).join();

connection.close();
redisClient.shutdown();
```

### Sử dụng reactive (Reactive usage)

API reactive của Lettuce hữu ích khi bạn đã dùng Reactor trong một ứng dụng non-blocking.
Phiên bản reactive của rate limiter ([source](https://github.com/redis/docs/blob/main/content/develop/use-cases/rate-limiter/java-lettuce/ReactiveTokenBucket.java)) trả về một `Mono<RateLimitResult>`:

```java
import io.lettuce.core.RedisClient;
import io.lettuce.core.api.StatefulRedisConnection;
import io.lettuce.core.api.reactive.RedisReactiveCommands;

RedisClient redisClient = RedisClient.create("redis://localhost:6379");
StatefulRedisConnection<String, String> connection = redisClient.connect();

ReactiveTokenBucket limiter = new ReactiveTokenBucket(10, 1, 1.0, connection.commands(RedisReactiveCommands.factory()));

limiter.allow("user:123")
        .doOnNext(result -> {
            if (result.allowed()) {
                System.out.printf("Request allowed. %.0f tokens remaining.%n", result.remaining());
            } else {
                System.out.println("Request denied. Rate limit exceeded.");
            }
        })
        .block();

connection.close();
redisClient.shutdown();
```

## Chạy demo (Running the demo)

### Lấy các file source (Get the source files)

Demo gồm bốn file Java. Tải chúng từ [thư mục source `java-lettuce`](https://github.com/redis/docs/tree/main/content/develop/use-cases/rate-limiter/java-lettuce) trên GitHub, hoặc lấy bằng `curl`:

```bash
mkdir rate-limiter-demo && cd rate-limiter-demo
BASE=https://raw.githubusercontent.com/redis/docs/main/content/develop/use-cases/rate-limiter/java-lettuce
curl -O $BASE/TokenBucket.java
curl -O $BASE/AsyncTokenBucket.java
curl -O $BASE/ReactiveTokenBucket.java
curl -O $BASE/DemoServer.java
```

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

Một HTTP server minh hoạ được kèm theo để cho thấy rate limiter hoạt động thực tế
([source](https://github.com/redis/docs/blob/main/content/develop/use-cases/rate-limiter/java-lettuce/DemoServer.java)):

```bash
# Compile
javac -cp 'lib/*' TokenBucket.java DemoServer.java

# Run the demo server
java -cp '.:lib/*' DemoServer
```

Demo cung cấp một giao diện web tương tác, nơi bạn có thể:

* Gửi request và thấy chúng được cho phép hoặc bị từ chối theo thời gian thực
* Xem số token hiện tại
* Điều chỉnh các tham số rate limit một cách động
* Thử nghiệm các kịch bản rate limiting khác nhau

Demo mặc định Redis đang chạy ở `localhost:6379`, nhưng bạn có thể chỉ định host và port khác bằng các tham số dòng lệnh `--redis-host HOST` và `--redis-port PORT`. Mở `http://localhost:8080` trong trình duyệt để dùng thử.

## Response header (Response headers)

Việc đưa thông tin rate limit vào HTTP response header là khá phổ biến:

```java
int capacity = 10;
double refillInterval = 1.0;
RedisClient redisClient = RedisClient.create("redis://localhost:6379");
StatefulRedisConnection<String, String> connection = redisClient.connect();
TokenBucket limiter = new TokenBucket(capacity, 1, refillInterval, connection.sync());

TokenBucket.RateLimitResult result = limiter.allow("user:" + userId);

// Add standard rate limit headers
response.setHeader("X-RateLimit-Limit", String.valueOf(capacity));
response.setHeader("X-RateLimit-Remaining", String.valueOf((int) result.remaining()));
response.setHeader("X-RateLimit-Reset",
        String.valueOf(System.currentTimeMillis() / 1000 + (long) refillInterval));

if (!result.allowed()) {
    response.setHeader("Retry-After", String.valueOf((int) refillInterval));
    response.setStatus(429); // Too Many Requests
}
```

## Tuỳ biến (Customization)

### Dùng làm servlet filter (Using as a servlet filter)

Bạn có thể bọc rate limiter thành một servlet filter để dùng với bất kỳ Java web framework nào:

```java
public class RateLimitFilter implements Filter {
    private RedisClient redisClient;
    private StatefulRedisConnection<String, String> connection;
    private TokenBucket limiter;

    @Override
    public void init(FilterConfig config) {
        redisClient = RedisClient.create("redis://localhost:6379");
        connection = redisClient.connect();
        limiter = new TokenBucket(10, 1, 1.0, connection.sync());
    }

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpReq = (HttpServletRequest) req;
        HttpServletResponse httpRes = (HttpServletResponse) res;

        String key = "ip:" + httpReq.getRemoteAddr();
        TokenBucket.RateLimitResult result = limiter.allow(key);

        httpRes.setHeader("X-RateLimit-Remaining",
                String.valueOf((int) result.remaining()));

        if (!result.allowed()) {
            httpRes.setStatus(429);
            httpRes.getWriter().write("{\"error\": \"Rate limit exceeded\"}");
            return;
        }
        chain.doFilter(req, res);
    }

    @Override
    public void destroy() {
        if (connection != null) connection.close();
        if (redisClient != null) redisClient.shutdown();
    }
}
```

Lưu ý rằng khác với phiên bản Jedis, servlet filter dùng Lettuce có thêm method `destroy()` để tắt `RedisClient` và đóng kết nối đúng cách. Điều này quan trọng vì Lettuce tự quản lý các thread event loop của riêng nó, và chúng cần được dọn dẹp.

### Xử lý lỗi (Error handling)

Method `allow()` có thể ném ra `RedisException` nếu mất kết nối tới Redis. Hãy bọc các lời gọi trong khối try/catch khi dùng cho production:

```java
import io.lettuce.core.RedisException;

try {
    TokenBucket.RateLimitResult result = limiter.allow("user:123");
    // Handle result
} catch (RedisException e) {
    System.err.println("Rate limiter error: " + e.getMessage());
    // Fail open: allow the request when Redis is unavailable
    // Or fail closed: deny the request
}
```

(Trong đoạn code trên, *fail open* nghĩa là cho phép request khi Redis không khả dụng, còn *fail closed* nghĩa là từ chối request.)

Lettuce cũng hỗ trợ tự động kết nối lại (automatic reconnection) theo mặc định. Nếu kết nối tới Redis tạm thời bị mất, Lettuce sẽ thử kết nối lại và chạy lại (replay) các lệnh đang xếp hàng, mang lại khả năng phục hồi tốt hơn Jedis ngay khi dùng mặc định.

## Các thuật toán rate limiting thay thế (Alternative rate limiting algorithms)

Thuật toán token bucket ở trên đáp ứng hầu hết các trường hợp sử dụng, nhưng Redis hỗ trợ
các pattern rate limiter khác có thể phù hợp hơn với yêu cầu của bạn. Bảng
dưới đây liệt kê bốn thuật toán khác bên cạnh token bucket và tóm tắt
đặc điểm của chúng:

| Thuật toán | Bộ nhớ | Độ chính xác | Hành vi burst | Phù hợp nhất cho |
|---|---|---|---|---|
| [Token bucket](https://redis.io/docs/latest/develop/use-cases/rate-limiter/java-lettuce/#how-it-works) | 1 key (hash) | Chính xác | Burst có kiểm soát | API có lưu lượng tăng đột biến |
| [Fixed window counter](#fixed-window-counter) | 1 key (string) | Xấp xỉ | Burst gấp 2 lần tại ranh giới cửa sổ | Giới hạn API đơn giản |
| [Sliding window log](#sliding-window-log) | O(n) entry | Chính xác | Không có burst | API giá trị cao, dấu vết kiểm toán (audit trail) |
| [Sliding window counter](#sliding-window-counter) | 2 key (string) | Gần chính xác | Ranh giới được làm mượt | API đa dụng |
| [Leaky bucket (policing)](#leaky-bucket-policing) | 1 key (hash) | Chính xác | Không có burst | Áp đặt nghiêm ngặt không burst |

Các phần dưới đây đưa ra các bản hiện thực mẫu cho những thuật toán khác này.
Ba thuật toán dựa trên thời gian gọi `redis.call('TIME')` bên trong Lua
script để lấy timestamp hiện tại từ đồng hồ của Redis server. Điều này
loại bỏ hiện tượng lệch đồng hồ (clock drift) khi limiter chạy trên nhiều application
server. Fixed window counter không đọc đồng hồ nào: TTL của key xác định
cửa sổ thời gian.

### Fixed window counter

Đếm số request trong các khoảng thời gian rời rạc, không chồng lấn nhau.
Đây là thuật toán đơn giản nhất — mỗi cửa sổ một key, một lần round trip `EVAL`.

```java
import java.util.List;

import io.lettuce.core.ScriptOutputType;
import io.lettuce.core.api.sync.RedisCommands;

public class FixedWindowLimiter {

    private static final String SCRIPT = """
            local key    = KEYS[1]
            local limit  = tonumber(ARGV[1])
            local window = tonumber(ARGV[2])

            local count = redis.call('INCR', key)
            if count == 1 then
                redis.call('EXPIRE', key, window)
            end

            local ttl = redis.call('PTTL', key)

            if count > limit then
                return {0, ttl}
            end
            return {1, ttl}
            """;

    public record Decision(boolean allowed, long retryAfterMs) {}

    public static Decision allow(RedisCommands<String, String> commands, String key,
                                 int limit, int windowSeconds) {
        List<Long> result = commands.eval(
                SCRIPT,
                ScriptOutputType.MULTI,
                new String[]{key},
                String.valueOf(limit), String.valueOf(windowSeconds));

        boolean allowed = result.get(0) == 1L;
        return new Decision(allowed, allowed ? 0L : result.get(1));
    }
}
```

**Đánh đổi (Trade-off)**: Một client có thể gửi gấp 2 lần số request bằng cách gửi `limit` request
ở cuối một cửa sổ và `limit` request ở đầu cửa sổ kế tiếp.

### Sliding window log

Ghi lại timestamp chính xác của mọi request trong một sorted set.
Cung cấp một cửa sổ trượt thực sự, không có burst tại ranh giới.

```java
import java.util.List;
import java.util.UUID;

import io.lettuce.core.ScriptOutputType;
import io.lettuce.core.api.sync.RedisCommands;

public class SlidingWindowLogLimiter {

    private static final String SCRIPT = """
            local key    = KEYS[1]
            local limit  = tonumber(ARGV[1])
            local window = tonumber(ARGV[2])
            local member = ARGV[3]

            local t      = redis.call('TIME')
            local now    = tonumber(t[1]) + tonumber(t[2]) / 1e6
            local cutoff = now - window

            redis.call('ZREMRANGEBYSCORE', key, '-inf', cutoff)

            local count = redis.call('ZCARD', key)

            if count < limit then
                redis.call('ZADD', key, now, member)
                redis.call('EXPIRE', key, window * 2)
                return {1, 0}
            end

            local oldest = redis.call('ZRANGE', key, 0, 0, 'WITHSCORES')
            local retry_after_ms = 0
            if oldest[2] then
                retry_after_ms = math.floor((tonumber(oldest[2]) + window - now) * 1000)
            end

            return {0, retry_after_ms}
            """;

    public record Decision(boolean allowed, long retryAfterMs) {}

    public static Decision allow(RedisCommands<String, String> commands, String key,
                                 int limit, int windowSeconds) {
        List<Long> result = commands.eval(
                SCRIPT,
                ScriptOutputType.MULTI,
                new String[]{key},
                String.valueOf(limit),
                String.valueOf(windowSeconds),
                UUID.randomUUID().toString());

        return new Decision(result.get(0) == 1L, result.get(1));
    }
}
```

**Đánh đổi (Trade-off)**: Bộ nhớ tăng theo O(n) với lượng request. Không lý tưởng cho
rate limiting với lưu lượng lớn và số lượng key lớn (high-cardinality).

### Sliding window counter

Trộn hai bộ đếm fixed window bằng một trung bình có trọng số để xấp xỉ
một cửa sổ trượt thực sự. Độ chính xác gần như tuyệt đối với mức tiêu thụ bộ nhớ
thấp như fixed window. Hai key dùng hash tag để chúng được ánh xạ
vào cùng một slot trong Redis Cluster.

```java
import java.util.List;

import io.lettuce.core.ScriptOutputType;
import io.lettuce.core.api.sync.RedisCommands;

public class SlidingWindowCounterLimiter {

    private static final String SCRIPT = """
            local base   = KEYS[1]
            local limit  = tonumber(ARGV[1])
            local window = tonumber(ARGV[2])

            local t   = redis.call('TIME')
            local now = tonumber(t[1]) + tonumber(t[2]) / 1e6

            local window_num = math.floor(now / window)
            local elapsed     = (now % window) / window

            local curr_key = base .. ':' .. window_num
            local prev_key = base .. ':' .. (window_num - 1)

            local prev = tonumber(redis.call('GET', prev_key) or 0)
            local curr = tonumber(redis.call('GET', curr_key) or 0)

            local estimate = prev * (1 - elapsed) + curr

            if estimate >= limit then
                return {0, 0}
            end

            local new_count = redis.call('INCR', curr_key)
            if new_count == 1 then
                redis.call('EXPIRE', curr_key, window * 2)
            end

            return {1, 0}
            """;

    public static boolean allow(RedisCommands<String, String> commands, String key,
                                int limit, int windowSeconds) {
        List<Long> result = commands.eval(
                SCRIPT,
                ScriptOutputType.MULTI,
                new String[]{"{" + key + "}"},
                String.valueOf(limit), String.valueOf(windowSeconds));

        return result.get(0) == 1L;
    }
}
```

**Đánh đổi (Trade-off)**: Giá trị ước lượng có trọng số có thể cho qua nhiều hơn hoặc ít hơn một chút
so với giới hạn chính xác. Không đáng kể với hầu hết ứng dụng.

### Leaky bucket (policing)

Một cái xô ảo được lấp đầy bởi các request đến và rò rỉ (drain) với tốc độ cố định.
Nếu xô đầy, request bị từ chối ngay lập tức. Đây là biến thể
policing — request được cho phép hoặc từ chối ngay tức thì, không có độ trễ.

```java
import java.util.List;

import io.lettuce.core.ScriptOutputType;
import io.lettuce.core.api.sync.RedisCommands;

public class LeakyBucketLimiter {

    private static final String SCRIPT = """
            local key       = KEYS[1]
            local capacity  = tonumber(ARGV[1])
            local leak_rate = tonumber(ARGV[2])

            local t   = redis.call('TIME')
            local now = tonumber(t[1]) + tonumber(t[2]) / 1e6

            local data      = redis.call('HGETALL', key)
            local level     = 0
            local last_leak = now

            if #data > 0 then
                for i = 1, #data, 2 do
                    if data[i] == 'level' then
                        level = tonumber(data[i+1])
                    elseif data[i] == 'last_leak' then
                        last_leak = tonumber(data[i+1])
                    end
                end
            end

            local elapsed = now - last_leak
            level = math.max(0, level - elapsed * leak_rate)

            if level + 1 > capacity then
                return {0, math.floor((level + 1 - capacity) / leak_rate * 1000)}
            end

            level = level + 1
            local ttl = math.ceil(capacity / leak_rate) + 1

            redis.call('HSET', key, 'level', level, 'last_leak', now)
            redis.call('EXPIRE', key, ttl)

            return {1, 0}
            """;

    public record Decision(boolean allowed, long retryAfterMs) {}

    public static Decision allow(RedisCommands<String, String> commands, String key,
                                 int capacity, double leakRate) {
        List<Long> result = commands.eval(
                SCRIPT,
                ScriptOutputType.MULTI,
                new String[]{key},
                String.valueOf(capacity), String.valueOf(leakRate));

        return new Decision(result.get(0) == 1L, result.get(1));
    }
}
```

**Đánh đổi (Trade-off)**: Lưu lượng vượt mức bị từ chối ngay lập tức. Client phải
xử lý `429 Too Many Requests` và thử lại với cơ chế backoff (tăng dần thời gian chờ).

## Tìm hiểu thêm (Learn more)

* [Lệnh EVAL](https://redis.io/docs/latest/commands/eval) - Thực thi Lua script
* [Lệnh EVALSHA](https://redis.io/docs/latest/commands/evalsha) - Thực thi Lua script đã được cache
* [Lua scripting](https://redis.io/docs/latest/develop/programmability/eval-intro) - Giới thiệu về Lua scripting trong Redis
* [Lệnh HMGET](https://redis.io/docs/latest/commands/hmget) - Lấy nhiều field của hash
* [Lệnh HMSET](https://redis.io/docs/latest/commands/hmset) - Đặt nhiều field của hash
* [Lettuce client](https://redis.io/docs/latest/develop/clients/lettuce) - Tài liệu về client Lettuce cho Redis

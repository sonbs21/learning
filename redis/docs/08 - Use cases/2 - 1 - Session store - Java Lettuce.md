# Redis session store với Java (Lettuce)

> Nguồn: <https://redis.io/docs/latest/develop/use-cases/session-store/java-lettuce/>
> Hiện thực một session store dựa trên Redis trong Java với Lettuce

Hướng dẫn này trình bày cách hiện thực một session store dựa trên Redis trong Java với [`Lettuce`](https://redis.io/docs/latest/develop/clients/lettuce). Nó gồm cả API store bất đồng bộ (asynchronous) lẫn reactive, cùng một demo server cục bộ nhỏ được xây dựng trên `HttpServer` có sẵn của Java.

## Tổng quan (Overview)

Lưu trữ session là một use case Redis phổ biến cho ứng dụng web. Thay vì giữ trạng thái session trong bộ nhớ của process cục bộ, bạn lưu nó trong Redis và chỉ gửi cho trình duyệt một session ID mờ (opaque — không mang ý nghĩa gì nếu đọc trực tiếp) nằm trong cookie.

Điều đó mang lại cho bạn:

* Session dùng chung giữa nhiều app server
* Tự động hết hạn nhờ TTL của Redis
* Đọc và cập nhật nhanh các mẩu trạng thái nhỏ theo từng user
* Sự tách biệt rõ ràng giữa cookie của trình duyệt và dữ liệu session phía server

Trong ví dụ này, mỗi session được lưu dưới dạng một Redis hash với key dạng `session:{session_id}`. Hash chứa các field nhẹ như username, số lượt xem trang, các timestamp, và TTL đã cấu hình của session. Key cũng có thời hạn hết hạn để các session không hoạt động được tự động xoá.

## Vì sao dùng async và reactive (Why async and reactive)

Với Lettuce, chúng tôi thường minh hoạ các API bất đồng bộ và reactive thay vì API đồng bộ:

* Async với `RedisAsyncCommands` phù hợp với các ứng dụng Java thông thường dùng `CompletableFuture`
* Reactive với `RedisReactiveCommands` phù hợp khi bạn đã dùng Reactor
* Với các ví dụ session store Java đồng bộ, chúng tôi khuyên dùng [Jedis](https://redis.io/docs/latest/develop/use-cases/session-store/java-jedis)

## Cách hoạt động (How it works)

Luồng xử lý như sau:

1. User gửi form đăng nhập
2. Server sinh một session ID ngẫu nhiên bằng `SecureRandom`
3. Server lưu dữ liệu session trong Redis dưới key `session:{id}`
4. Server gửi một cookie `sid` chỉ chứa session ID
5. Các request sau đọc cookie, nạp hash từ Redis, và làm mới TTL
6. Đăng xuất sẽ xoá key trong Redis và xoá cookie

Vì cookie chỉ chứa một định danh mờ, trình duyệt không bao giờ nhận được dữ liệu session thực sự. Dữ liệu đó nằm lại trong Redis.

## Các session store dùng Lettuce (The Lettuce session stores)

Các class session store async và reactive bọc lại các thao tác session cơ bản:

* API async: [AsyncSessionStore.java](https://github.com/redis/docs/blob/main/content/develop/use-cases/session-store/java-lettuce/AsyncSessionStore.java)
* API reactive: [ReactiveSessionStore.java](https://github.com/redis/docs/blob/main/content/develop/use-cases/session-store/java-lettuce/ReactiveSessionStore.java)

### Sử dụng async (Async usage)

```java
import io.lettuce.core.RedisClient;
import io.lettuce.core.api.StatefulRedisConnection;
import java.util.Map;

RedisClient redisClient = RedisClient.create("redis://localhost:6379");
StatefulRedisConnection<String, String> connection = redisClient.connect();

AsyncSessionStore store = new AsyncSessionStore(connection.async(), "session:", 1800);

store.createSession(Map.of(
        "username", "andrew",
        "page_views", "0"
), null)
    .thenCompose(sessionId -> store.getSession(sessionId, true))
    .thenAccept(session -> {
        if (session != null) {
            System.out.println(session.get("username"));
        }
    })
    .join();

connection.close();
redisClient.shutdown();
```

### Sử dụng reactive (Reactive usage)

```java
import io.lettuce.core.RedisClient;
import io.lettuce.core.api.StatefulRedisConnection;
import io.lettuce.core.api.reactive.RedisReactiveCommands;
import java.util.Map;

RedisClient redisClient = RedisClient.create("redis://localhost:6379");
StatefulRedisConnection<String, String> connection = redisClient.connect();

ReactiveSessionStore store = new ReactiveSessionStore(connection.commands(RedisReactiveCommands.factory()), "session:", 1800);

store.createSession(Map.of(
        "username", "andrew",
        "page_views", "0"
), null)
    .flatMap(sessionId -> store.getSession(sessionId, true))
    .doOnNext(session -> System.out.println(session.get("username")))
    .block();

connection.close();
redisClient.shutdown();
```

## Mô hình dữ liệu (Data model)

Mỗi session được lưu trong một Redis hash:

```text
session:abc123...
  username = andrew
  page_views = 3
  session_ttl = 15
  created_at = 2026-04-08T12:34:56Z
  last_accessed_at = 2026-04-08T12:40:10Z
```

Bản hiện thực dùng:

* [`HSET`](https://redis.io/docs/latest/commands/hset) để tạo và cập nhật các field của session
* [`HGETALL`](https://redis.io/docs/latest/commands/hgetall) để nạp session
* [`HINCRBY`](https://redis.io/docs/latest/commands/hincrby) để cập nhật các bộ đếm
* [`EXPIRE`](https://redis.io/docs/latest/commands/expire) để hiện thực hết hạn trượt (sliding expiration)
* [`DEL`](https://redis.io/docs/latest/commands/del) để xoá session khi đăng xuất

Store coi `created_at`, `last_accessed_at` và `session_ttl` là các field nội bộ được dành riêng (reserved), nên dữ liệu session do bên gọi truyền vào không thể ghi đè chúng.

## Hiện thực session store (Session store implementation)

Method `createSession()` sinh một session ID ngẫu nhiên, ghi các field ban đầu của hash, và đặt TTL:

```java
public CompletableFuture<String> createSession(Map<String, String> data, Integer ttl) {
    String sessionId = createSessionId();
    String key = sessionKey(sessionId);
    String now = timestamp();
    int sessionTtl = normalizeTtl(ttl);

    Map<String, String> payload = sessionPayload(data, now, sessionTtl);

    return commands.hset(key, payload)
            .toCompletableFuture()
            .thenCompose(ignore -> commands.expire(key, sessionTtl).toCompletableFuture())
            .thenApply(ignore -> sessionId);
}
```

Khi ứng dụng đọc một session, nó làm mới TTL đã cấu hình để các user đang hoạt động vẫn giữ trạng thái đăng nhập:

```java
public CompletableFuture<Map<String, String>> getSession(String sessionId, boolean refreshTtl) {
    String key = sessionKey(sessionId);

    return commands.hgetall(key).toCompletableFuture().thenCompose(session -> {
        if (!isValidSession(session)) {
            return CompletableFuture.completedFuture(null);
        }
        if (!refreshTtl) {
            return CompletableFuture.completedFuture(session);
        }

        int sessionTtl = normalizeTtl(Integer.parseInt(session.get("session_ttl")));
        return commands.hset(key, "last_accessed_at", timestamp()).toCompletableFuture()
                .thenCompose(ignore -> commands.expire(key, sessionTtl).toCompletableFuture())
                .thenCompose(ignore -> commands.hgetall(key).toCompletableFuture())
                .thenApply(refreshed -> isValidSession(refreshed) ? refreshed : null);
    });
}
```

Đây là một pattern đơn giản và hiệu quả cho nhiều ứng dụng. Với các yêu cầu phức tạp hơn, bạn có thể thêm các key metadata riêng, xoay vòng (rotate) session ID sau khi đăng nhập, hoặc lưu những dữ liệu ít được truy cập ở nơi khác.

## Cài đặt (Installation)

Thêm Lettuce vào project của bạn:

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

## Chạy demo (Running the demo)

### Lấy các file source (Get the source files)

Demo gồm ba file Java. Tải chúng từ [thư mục source `java-lettuce`](https://github.com/redis/docs/tree/main/content/develop/use-cases/session-store/java-lettuce) trên GitHub, hoặc lấy bằng `curl`:

```bash
mkdir session-store-demo && cd session-store-demo
BASE=https://raw.githubusercontent.com/redis/docs/main/content/develop/use-cases/session-store/java-lettuce
curl -O $BASE/AsyncSessionStore.java
curl -O $BASE/ReactiveSessionStore.java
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

Một demo server cục bộ được kèm theo để cho thấy session store hoạt động thực tế
([source](https://github.com/redis/docs/blob/main/content/develop/use-cases/session-store/java-lettuce/DemoServer.java)):

```bash
javac -cp 'lib/*' AsyncSessionStore.java DemoServer.java
java -cp '.:lib/*' DemoServer
```

Demo dùng API async của Lettuce và cung cấp một trang tương tác nhỏ, nơi bạn có thể:

* Bắt đầu một session với một username
* Chọn một TTL ngắn và quan sát session hết hạn
* Xem dữ liệu session lưu trong Redis được hiển thị trên trình duyệt
* Tăng một bộ đếm lượt xem trang được lưu trong Redis
* Thay đổi TTL của session đang hoạt động ngay trên trang
* Đăng xuất và xoá session

Demo mặc định Redis đang chạy ở `localhost:6379`, nhưng bạn có thể ghi đè bằng `--redis-host` và `--redis-port`. Sau khi khởi động server, mở `http://localhost:8080`.

## Xử lý cookie (Cookie handling)

Cookie của trình duyệt chỉ nên chứa session ID:

```java
exchange.getResponseHeaders().add(
        "Set-Cookie",
        "sid=" + sessionId + "; Path=/; HttpOnly; SameSite=Lax"
);
```

Tránh lưu hồ sơ user, vai trò (role), hoặc các dữ liệu session nhạy cảm khác trực tiếp trong cookie. Hãy giữ những thông tin đó trong Redis và để cookie chỉ đóng vai trò một token dùng để tra cứu.

## Sử dụng trong production (Production usage)

Hướng dẫn này cố ý dùng một demo cục bộ nhỏ để bạn có thể tập trung vào pattern session với Redis. Trong production, bạn thường sẽ muốn gia cố (harden) cookie, vòng đời session, và các chi tiết triển khai xung quanh nó.

### Bảo mật session cookie (Secure the session cookie)

Đặt các thuộc tính cookie phù hợp với môi trường triển khai và mô hình mối đe doạ (threat model) của bạn:

* Giữ `HttpOnly` được bật để JavaScript không thể đọc session cookie
* Dùng thuộc tính `Secure` khi phục vụ ứng dụng qua HTTPS
* Chọn chính sách `SameSite` phù hợp với luồng đăng nhập và hành vi cross-site của bạn

### Giữ dữ liệu session gọn nhẹ (Keep session data lightweight)

Session dựa trên Redis hoạt động tốt nhất khi mỗi session lưu các giá trị nhỏ, được truy cập thường xuyên:

* Username, ID và feature flag là những thứ phù hợp
* Hồ sơ lớn, các khối tài liệu (document blob), hoặc luồng hoạt động (activity feed) thường nên nằm ở nơi khác
* Cân nhắc chỉ lưu tham chiếu (reference) nếu session cần trỏ tới dữ liệu lớn hơn

### Xử lý việc hết hạn một cách có chủ đích (Handle expiration deliberately)

Hết hạn trượt (sliding expiration) rất tiện, nhưng nó cũng quyết định một cookie bị đánh cắp (hijacked) còn dùng được trong bao lâu. Với các ứng dụng production, hãy cân nhắc:

* TTL không hoạt động (inactivity TTL) ngắn hơn cho các ứng dụng nhạy cảm
* Giới hạn hết hạn tuyệt đối (absolute expiration) riêng cho các session sống lâu
* Xoay vòng session ID sau khi đăng nhập hoặc khi thay đổi quyền hạn

### Dùng tích hợp framework khi phù hợp (Use a framework integration where appropriate)

Ví dụ này giữ mọi thứ tường minh để bạn thấy rõ pattern session với Redis. Trong một ứng dụng thực tế, bạn thường sẽ bọc cùng các thao tác Redis đó sau middleware cho Spring WebFlux, Vert.x, Micronaut, hoặc một Java framework khác dùng I/O non-blocking.

## Bước tiếp theo (Next steps)

Giờ bạn đã có các ví dụ session dựa trên Redis trong Java với cả Jedis lẫn Lettuce. Từ đây bạn có thể:

* Chọn Jedis cho các ứng dụng đồng bộ, hoặc Lettuce cho các ứng dụng async/reactive
* Thêm xoay vòng session ID hoặc hết hạn tuyệt đối
* Lưu thêm metadata session gọn nhẹ trong cùng Redis hash
* Dùng lại cùng một Redis deployment cho nhiều instance ứng dụng

Để tìm hiểu thêm các pattern mô hình hoá dữ liệu với Redis, xem:

* [Tổng quan session store](https://redis.io/docs/latest/develop/use-cases/session-store)
* [Hướng dẫn Lettuce](https://redis.io/docs/latest/develop/clients/lettuce)
* [Session store với Jedis](https://redis.io/docs/latest/develop/use-cases/session-store/java-jedis)

# Redis cache-aside

> Nguồn: <https://redis.io/docs/latest/develop/use-cases/cache-aside/>
> Cache các lượt đọc database trong Redis, với độ cũ (staleness) của dữ liệu được giới hạn bởi TTL

## Khi nào nên dùng Redis cache-aside (When to use Redis cache-aside)

Dùng Redis cache-aside khi bạn cần phục vụ các lượt đọc lặp lại với độ trễ dưới một mili giây mà không làm quá tải database chính, và chỉ cache những dữ liệu thực sự được yêu cầu.

## Vì sao bài toán này khó (Why the problem is hard)

Các workload đọc nhiều (danh mục sản phẩm, hồ sơ user, response của API) truy cập cùng một bản ghi hàng nghìn lần giữa hai lần cập nhật. Các database chính được tối ưu cho tính bền vững (durability) phải trả toàn bộ chi phí của một lần tra cứu trên đĩa cho mỗi request; khi lưu lượng tăng, độ trễ P95 tăng lên, connection pool cạn kiệt, và các đợt tăng đột biến ngắn có thể lan thành sự suy giảm rộng hơn của cả dịch vụ.

Một cache trong process (in-process cache) giải quyết được vấn đề này cho một instance, nhưng không còn đúng khi có nhiều service phi trạng thái (stateless): mỗi instance tự làm nóng (warm) cache riêng, nhân đôi bộ nhớ, và không thể bị vô hiệu hoá (invalidate) một cách nhất quán. Khi một key được cache phổ biến hết hạn trong lúc có nhiều request đồng thời, hàng chục process cùng lúc truy vấn database cho cùng một bản ghi — hiện tượng cache stampede, khuếch đại chính đợt tăng tải mà việc cache lẽ ra phải ngăn chặn.

Use case này khác với write-through hoặc write-behind caching, nơi cache phản chiếu toàn bộ tập dữ liệu ở mỗi lần ghi. Nó cũng khác với semantic caching, vốn so khớp response của LLM theo độ tương đồng embedding thay vì tra cứu chính xác theo key.

## Bạn có thể kỳ vọng gì từ giải pháp Redis (What you can expect from a Redis solution)

Bạn có thể:

-   Giữ độ trễ đọc P95 dưới 5 ms cho các thực thể đã được cache, kể cả lúc lưu lượng cao điểm.
-   Giảm tải cho database chính tương ứng với tỷ lệ cache hit, mà không cần cấp phát read replica.
-   Chỉ cache những dữ liệu đang được yêu cầu, giữ bộ nhớ giới hạn trong tập dữ liệu đang làm việc (working set).
-   Invalidate khi ghi, để khoảng thời gian dữ liệu cũ nằm trong một giới hạn đã cấu hình.
-   Chịu được việc key phổ biến hết hạn dưới tải mà không gây stampede lên database.
-   Cập nhật từng field riêng lẻ trong một thực thể được cache mà không phải deserialize rồi ghi lại toàn bộ object.

## Redis hỗ trợ giải pháp như thế nào (How Redis supports the solution)

Trong thực tế, mỗi thực thể được cache được lưu dưới một key dạng `cache:{entity}:{id}`, với một TTL giới hạn thời gian dữ liệu cũ có thể được trả về. Ứng dụng đọc từ Redis ở mỗi request, quay về database chính khi bị miss, và ghi kết quả trở lại Redis. Khi cập nhật, ứng dụng ghi vào database chính và invalidate key trong cache.

Redis cung cấp các tính năng sau, khiến nó phù hợp cho cache-aside:

-   [`GET`](https://redis.io/docs/latest/commands/get) và
    [`SET`](https://redis.io/docs/latest/commands/set) với TTL
    [`EX`/`PX`](https://redis.io/docs/latest/commands/set) theo từng key, để mọi entry đều có khoảng thời gian
    dữ liệu cũ bị giới hạn, và [`DEL`](https://redis.io/docs/latest/commands/del) khi ghi để invalidate
    tường minh — giữ dữ liệu cũ trong một giới hạn đã biết và có thể cấu hình.
-   [Hashes](https://redis.io/docs/latest/develop/data-types/hashes)
    ([`HSET`](https://redis.io/docs/latest/commands/hset),
    [`HGET`](https://redis.io/docs/latest/commands/hget)) và truy cập theo path của
    [JSON](https://redis.io/docs/latest/develop/data-types/json) gốc
    ([`JSON.SET`](https://redis.io/docs/latest/commands/json.set),
    [`JSON.GET`](https://redis.io/docs/latest/commands/json.get)) cho việc cache dữ liệu có cấu trúc và
    cache một phần field, tránh phải serialize lại toàn bộ object ở mỗi lần đọc hoặc cập nhật — một
    thiếu sót thực sự của các store chỉ hỗ trợ string như Memcached.
-   [Lua scripting](https://redis.io/docs/latest/develop/programmability/eval-intro) với
    [`EVAL`](https://redis.io/docs/latest/commands/eval) để giảm thiểu stampede một cách nguyên tử (atomic): khoá mutex
    hoặc làm mới sớm theo xác suất (probabilistic early refresh) được thực thi trong một bước nguyên tử duy nhất, không cần khoá bên ngoài.
-   [`TTL`](https://redis.io/docs/latest/commands/ttl) để theo dõi thời gian còn lại trước khi dữ liệu bị coi là cũ, trên bất kỳ key
    được cache nào, mà không cần tính toán lại.
-   Đọc từ bộ nhớ với độ trễ dưới một mili giây, nên bước kiểm tra cache gần như không thêm chi phí trên
    đường xử lý request. Nếu Redis đã có trong stack cho session, rate limiting, hoặc queue,
    cache-aside chạy trên cùng instance đó mà không phát sinh thêm chi phí hạ tầng.

## Hệ sinh thái (Ecosystem)

Các thư viện và framework sau cung cấp tích hợp cache-aside dựa trên Redis:

-   **Java**:
    [Spring Data Redis (`@Cacheable`/`@CacheEvict`)](https://redis.io/docs/latest/integrate/spring-framework-cache/cache),
    [Redis Smart Cache](https://github.com/redis-field-engineering/redis-smart-cache)
    (cache-aside trong suốt ở tầng JDBC)
-   **Python**: [Flask-Caching](https://redis.io/docs/latest/integrate/flask#cache-views-and-functions)
    (backend Redis),
    [Django cache framework](https://redis.io/docs/latest/integrate/django#cache-data)
    (kèm [redis-py](https://redis.readthedocs.io/))
-   **Node.js**: [node-redis](https://github.com/redis/node-redis),
    [ioredis](https://github.com/redis/ioredis) (bọc các route handler bằng một helper cache-aside)
-   **.NET**: [FusionCache](https://redis.io/docs/latest/integrate/fusioncache#cache-data-with-the-cache-aside-pattern)
    (cache lai giữa bộ nhớ và Redis, có chống stampede và cơ chế Fail-Safe)
-   **API gateway**:
    [Kong Redis response caching](https://redis.io/docs/latest/integrate/kong#kong-gateway-enterprise)
    (chỉ có trong Kong Gateway Enterprise; TTL cấu hình được theo từng route),
    [OpenResty](https://redis.io/docs/latest/integrate/openresty#cache-responses-with-redis) (NGINX kèm Lua)
-   **Java**: [Redisson](https://redisson.pro/docs/integration-with-spring/#spring-cache)
    (Spring Cache manager dựa trên Redis).

## Code mẫu để tự xây dựng Redis cache-aside (Code examples to build your own Redis cache-aside)

Các hướng dẫn sau trình bày cách xây dựng một lớp cache-aside đơn giản dựa trên Redis, đặt phía trước
một store chính chậm. Mỗi hướng dẫn có một demo tương tác chạy được cho từng
client library sau:

* [redis-py (Python)](https://redis.io/docs/latest/develop/use-cases/cache-aside/redis-py)
* [node-redis (Node.js)](https://redis.io/docs/latest/develop/use-cases/cache-aside/nodejs)
* [go-redis (Go)](https://redis.io/docs/latest/develop/use-cases/cache-aside/go)
* [Jedis (Java)](https://redis.io/docs/latest/develop/use-cases/cache-aside/java-jedis)
* [Lettuce (Java)](https://redis.io/docs/latest/develop/use-cases/cache-aside/java-lettuce)
* [StackExchange.Redis (C#)](https://redis.io/docs/latest/develop/use-cases/cache-aside/dotnet)
* [Predis (PHP)](https://redis.io/docs/latest/develop/use-cases/cache-aside/php)
* [redis-rb (Ruby)](https://redis.io/docs/latest/develop/use-cases/cache-aside/ruby)
* [redis-rs (Rust)](https://redis.io/docs/latest/develop/use-cases/cache-aside/rust)

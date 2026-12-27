# Redis rate limiter (Giới hạn tần suất request với Redis)

> Nguồn: <https://redis.io/docs/latest/develop/use-cases/rate-limiter/>
> Áp đặt hạn mức (quota) request trên các service phân tán với Redis

## Khi nào nên dùng Redis rate limiter (When to use a Redis rate limiter)

Dùng Redis rate limiter khi bạn cần áp đặt hạn mức request theo từng user, từng API, hoặc từng tenant một cách nhất quán trên nhiều instance của service phân tán.

## Vì sao bài toán này khó (Why the problem is hard)

API và service có thể bị quá tải bởi các đợt tăng đột biến lưu lượng (traffic spike), các client lạm dụng, hoặc các tích hợp bị cấu hình sai. Nếu không có rate limiting, các hệ thống phía sau (downstream) — database, API bên thứ ba, nhà cung cấp LLM, cổng thanh toán (payment gateway) — sẽ trở nên không khả dụng hoặc phát sinh chi phí không giới hạn.

Các bộ đếm cục bộ theo từng process sẽ không còn đúng khi đặt sau load balancer: cùng một client có thể vượt qua giới hạn bằng cách gửi request tới các instance khác nhau. Rate limiter cần một kho lưu trữ tập trung (centralized store) đủ nhanh để nằm trên đường xử lý request (request path) mà không làm tăng độ trễ đáng kể.

## Bạn có thể kỳ vọng gì từ giải pháp Redis (What you can expect from a Redis solution)

Bạn có thể:

-   Áp đặt hạn mức theo user, IP, API key, tenant, hoặc model trên tất cả các instance.
-   Chạy các thuật toán fixed window, sliding window và token bucket trên cùng một Redis deployment.
-   Thêm bước kiểm tra rate đồng bộ (synchronous) vào bất kỳ gateway hay service nào trên đường xử lý request.
-   Bảo vệ các hệ thống downstream khỏi bị quá tải mà không làm tăng độ trễ đáng kể.

## Redis hỗ trợ giải pháp như thế nào (How Redis supports the solution)

Trong thực tế, Redis rate limiter là một kho lưu trữ dùng chung duy nhất mà mọi instance của service truy vấn ở mỗi request, trả về quyết định cho phép/từ chối (allow/deny) trong thời gian dưới một mili giây. Các bộ đếm (counter) nằm sau các key được phân phạm vi (scoped) theo chiều mà bạn muốn giới hạn (user, IP, API key, tenant, model), và các cửa sổ thời gian (time window) được chính Redis dọn dẹp.

Redis cung cấp các tính năng sau, khiến nó phù hợp cho rate limiting:

-   [`INCR`](https://redis.io/docs/latest/commands/incr) và [`EXPIRE`](https://redis.io/docs/latest/commands/expire)
    cho bạn các bộ đếm fixed-window nguyên tử (atomic), với cửa sổ thời gian được dọn dẹp tự động.
-   [Hashes](https://redis.io/docs/latest/develop/data-types/hashes),
    [sorted sets](https://redis.io/docs/latest/develop/data-types/sorted-sets), và
    [strings](https://redis.io/docs/latest/develop/data-types/strings) đáp ứng các dạng dữ liệu cần thiết cho
    thuật toán sliding window và token bucket.
-   Tính năng hết hạn theo field của hash trong Redis 8
    ([`HEXPIRE`](https://redis.io/docs/latest/commands/hexpire)) còn đơn giản hoá thêm việc rate limiting
    có giới hạn thời gian ở mức field.
-   [Lua scripting](https://redis.io/docs/latest/develop/programmability/eval-intro) với
    [`EVAL`](https://redis.io/docs/latest/commands/eval) giữ cho chu trình đọc–quyết định–cập nhật (read-decide-update) là nguyên tử, nên
    các request đồng thời không thể tiêu một token hai lần (double-spend) hoặc làm mất cập nhật của bộ đếm.
-   Độ trễ dưới một mili giây nghĩa là bước kiểm tra rate có thể nằm trên đường xử lý request đồng bộ
    mà không gây thêm độ trễ đáng kể, kể cả ở mức hàng triệu request mỗi giây.
-   [Active-Active replication](https://redis.io/docs/latest/operate/rs/databases/active-active)
    cung cấp tính nhất quán toàn cục (global consistency) dựa trên CRDT cho các rate limit được áp đặt trên nhiều region.

## Hệ sinh thái (Ecosystem)

Các thư viện và framework sau cung cấp rate limiting dựa trên Redis:

-   **Node.js**:
    [rate-limiter-flexible](https://github.com/animir/node-rate-limiter-flexible),
    [express-rate-limit](https://github.com/express-rate-limit/express-rate-limit)
    (kèm một Redis store)
-   **Python**: [limits](https://limits.readthedocs.io/),
    cùng với các bản hiện thực tự viết dựa trên [redis-py](https://redis.readthedocs.io/)
-   **Go**: [go-redis/redis_rate](https://github.com/go-redis/redis_rate)
-   **API gateway**:
    [Apache APISIX](https://redis.io/docs/latest/integrate/apisix),
    [Kong](https://redis.io/docs/latest/integrate/kong), và
    [Envoy](https://redis.io/docs/latest/integrate/envoy)
    dùng Redis cho rate limiting phân tán, và
    [OpenResty](https://redis.io/docs/latest/integrate/openresty) (NGINX kèm Lua) cũng có thể làm điều tương tự
-   **Định tuyến LLM (LLM routing)**: router của [LiteLLM](https://redis.io/docs/latest/integrate/litellm) đếm
    số request và số token theo từng model deployment trong Redis, nhờ đó nhiều process có thể dùng chung một giới hạn

## Code mẫu để tự xây dựng Redis rate limiter (Code examples to build your own Redis rate limiter)

Các hướng dẫn sau trình bày cách xây dựng một rate limiter theo thuật toán token bucket bằng Redis và Lua script.
Mỗi hướng dẫn có một demo tương tác chạy được cho từng client library sau:

* [redis-py (Python)](https://redis.io/docs/latest/develop/use-cases/rate-limiter/redis-py)
* [node-redis (Node.js)](https://redis.io/docs/latest/develop/use-cases/rate-limiter/nodejs)
* [go-redis (Go)](https://redis.io/docs/latest/develop/use-cases/rate-limiter/go)
* [Jedis (Java)](https://redis.io/docs/latest/develop/use-cases/rate-limiter/java-jedis)
* [Lettuce (Java)](https://redis.io/docs/latest/develop/use-cases/rate-limiter/java-lettuce)
* [StackExchange.Redis (C#)](https://redis.io/docs/latest/develop/use-cases/rate-limiter/dotnet)
* [Predis (PHP)](https://redis.io/docs/latest/develop/use-cases/rate-limiter/php)
* [redis-rb (Ruby)](https://redis.io/docs/latest/develop/use-cases/rate-limiter/ruby)
* [redis-rs (Rust)](https://redis.io/docs/latest/develop/use-cases/rate-limiter/rust)

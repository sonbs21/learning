# Redis session store (Lưu trữ session với Redis)

> Nguồn: <https://redis.io/docs/latest/develop/use-cases/session-store/>
> Lưu web session trong Redis

## Khi nào nên dùng session store (When to use a session store)

Dùng Redis session store khi bạn cần chia sẻ trạng thái session theo từng user (ngữ cảnh đăng nhập, giỏ hàng, tuỳ chọn cá nhân) giữa các application server phi trạng thái (stateless), mà không cần sticky session hay các lượt truy vấn khứ hồi (round-trip) tới database.

## Vì sao bài toán này khó (Why the problem is hard)

HTTP là phi trạng thái (stateless), nên bạn phải dựa vào trạng thái bên ngoài để nhận ra một user quay lại giữa các request.
Một số cách tiếp cận hiển nhiên có những nhược điểm đáng kể:

-   **Lưu session trên từng app server riêng lẻ**: cách này đòi hỏi
    [sticky routing](https://en.wikipedia.org/wiki/Load_balancing_(computing)#Persistence) (định tuyến cố định user vào một server), dẫn tới
    các điểm nóng (hot spot) và không thể [failover](https://en.wikipedia.org/wiki/Failover) (chuyển đổi dự phòng).
-   **Chuyển việc đọc session sang một database quan hệ**: cách này thêm 5–20 ms cho mỗi request. Nếu bạn có
    hàng nghìn user đồng thời thì việc đọc session sẽ chiếm phần lớn connection pool. Điều này biến mỗi lần tải trang
    thành một điểm tranh chấp (contention point), làm suy giảm database chính đối với tất cả các workload khác.

Session cần được dọn dẹp tự động mà không cần các job quét (sweep job) bên ngoài. Bạn sẽ chịu
chi phí kinh doanh trực tiếp (giỏ hàng bị bỏ dở, buộc phải xác thực lại, quy trình thanh toán bị gián đoạn) nếu
làm mất session, nên tính bền vững (durability) quan trọng hơn so với khi chỉ dùng làm cache thuần tuý.

Ở quy mô vận hành, bạn còn cần chạy các truy vấn trên nhiều session (ví dụ: tìm tất cả
giỏ hàng chứa một sản phẩm bị thu hồi, đếm số session theo từng tenant), việc này phức tạp hơn nhiều so với chỉ đọc từng session riêng lẻ.

## Bạn có thể kỳ vọng gì từ giải pháp Redis (What you can expect from a Redis solution)

Bạn có thể:

-   Loại bỏ sticky session để bất kỳ instance nào cũng có thể phục vụ bất kỳ user nào phía sau load balancer.
-   Tự động cho hết hạn các session không hoạt động mà không cần job dọn dẹp hay quét database.
-   Cập nhật từng field riêng lẻ của session mà không phải serialize lại toàn bộ session.
-   Theo dõi session trên nhiều thiết bị của mỗi user, bao gồm cả đăng xuất khỏi tất cả thiết bị (logout-all).
-   Truy vấn trên các session đang hoạt động cho các tác vụ vận hành và bảo mật mà không phải quét key (key scanning).
-   Giữ lại dữ liệu session qua các lần deploy và khởi động lại node, với mức độ bền vững có thể cấu hình.

## Redis hỗ trợ giải pháp như thế nào (How Redis supports the solution)

Trong thực tế, mỗi session được lưu dưới dạng một Redis hash — mỗi session ID một hash — và key được đặt để tự động hết hạn, nhờ đó các session không hoạt động được dọn dẹp mà không cần job bên ngoài nào.

Hình động (animation) minh hoạ một user tên Andrew đăng nhập vào một web app từ trình duyệt. App chạy trên hai
server, và mỗi request có thể đi tới bất kỳ server nào. Cả hai server đều lưu session trong cùng một Redis database.

> *(Hình động không có trong bản Markdown gốc; xem trên [trang gốc](https://redis.io/docs/latest/develop/use-cases/session-store/).)*

Redis cung cấp các tính năng sau, khiến nó phù hợp cho việc lưu trữ session:

-   [Hashes](https://redis.io/docs/latest/develop/data-types/hashes) cho phép truy cập session ở mức field mà không cần
    deserialize toàn bộ khối (blob) session.
-   [`EXPIRE`](https://redis.io/docs/latest/commands/expire) với TTL trượt (sliding TTL), được đặt lại ở mỗi request, để các session đang hoạt động
    luôn được duy trì, còn các session không hoạt động được dọn dẹp tự động.
-   [Sets](https://redis.io/docs/latest/develop/data-types/sets) ([`SADD`](https://redis.io/docs/latest/commands/sadd),
    [`SMEMBERS`](https://redis.io/docs/latest/commands/smembers)) để theo dõi tất cả session của mỗi user, phục vụ quản lý
    nhiều thiết bị ([`DEL`](https://redis.io/docs/latest/commands/del) cùng với [`SREM`](https://redis.io/docs/latest/commands/srem)
    xử lý việc đăng xuất tường minh hoặc đăng xuất khỏi tất cả thiết bị).
-   [Persistence](https://redis.io/docs/latest/operate/oss_and_stack/management/persistence) AOF và RDB cho phép
    session tồn tại qua các lần khởi động lại process và node, trong khoảng thời gian trước khi hết hạn của chúng.
-   Đánh chỉ mục phụ (secondary indexing — truy vấn theo giá trị field thay vì theo key) thông qua
    [Redis Search](https://redis.io/docs/latest/develop/ai/search-and-query), để hỗ trợ
    các truy vấn xuyên session lúc runtime (tìm các giỏ hàng bị ảnh hưởng, đếm session theo tenant)
    mà không phải quét key.
-   Độ trễ dưới một mili giây trên đường xử lý request, mà trong hầu hết các stack thì Redis instance này
    vốn đã có sẵn.

## Hệ sinh thái (Ecosystem)

Các thư viện và framework sau cung cấp tích hợp Redis session store:

-   **Java**:
    [Spring Session Data Redis](https://redis.io/docs/latest/integrate/spring-framework-cache/session)
-   **Node.js**: [`connect-redis`](https://www.npmjs.com/package/connect-redis)
    (store cho [express-session](https://www.npmjs.com/package/express-session))
-   **Python**: [Flask-Session](https://redis.io/docs/latest/integrate/flask#store-sessions),
    [django-redis](https://redis.io/docs/latest/integrate/django#store-sessions)
-   **API gateway**: [Apache APISIX](https://redis.io/docs/latest/integrate/apisix#other-plugins)
    (plugin `openid-connect` có thể lưu session trong Redis)

## Code mẫu để tự xây dựng Redis session store (Code examples to build your own Redis session store)

Các hướng dẫn sau trình bày cách xây dựng một session store đơn giản dựa trên Redis.
Mỗi hướng dẫn có một ví dụ chạy được, minh hoạ cách dùng session store với một web server cục bộ
cơ bản, cho từng client library sau:

* [redis-py (Python)](https://redis.io/docs/latest/develop/use-cases/session-store/redis-py)
* [node-redis (Node.js)](https://redis.io/docs/latest/develop/use-cases/session-store/nodejs)
* [go-redis (Go)](https://redis.io/docs/latest/develop/use-cases/session-store/go)
* [Jedis (Java)](https://redis.io/docs/latest/develop/use-cases/session-store/java-jedis)
* [Lettuce (Java)](https://redis.io/docs/latest/develop/use-cases/session-store/java-lettuce)
* [StackExchange.Redis (C#)](https://redis.io/docs/latest/develop/use-cases/session-store/dotnet)
* [Predis (PHP)](https://redis.io/docs/latest/develop/use-cases/session-store/php)
* [redis-rb (Ruby)](https://redis.io/docs/latest/develop/use-cases/session-store/ruby)
* [redis-rs (Rust)](https://redis.io/docs/latest/develop/use-cases/session-store/rust)

# Redis pub/sub messaging (Nhắn tin pub/sub với Redis)

> Nguồn: <https://redis.io/docs/latest/develop/use-cases/pub-sub/>
> Phát (broadcast) event thời gian thực tới nhiều consumer bằng Redis pub/sub

## Khi nào nên dùng Redis pub/sub (When to use Redis pub/sub)

Dùng Redis pub/sub khi bạn cần phát (broadcast) các event thời gian thực — thông báo, tin nhắn chat, tín hiệu vô hiệu hoá cache (cache invalidation), cập nhật giao diện (UI) — từ một hoặc nhiều producer tới nhiều consumer mà không bị phụ thuộc chặt (tight coupling).

## Vì sao bài toán này khó (Why the problem is hard)

Giao tiếp điểm-tới-điểm (point-to-point) giữa các service tạo ra sự phụ thuộc chặt, trở nên dễ vỡ khi
số lượng producer và consumer tăng lên. Mỗi subscriber mới lại đồng nghĩa với một tích hợp mới.
Một số cách xử lý tạm hiển nhiên có những nhược điểm thực sự:

-   **Event bus trong process** không hoạt động giữa các instance hay service — mỗi pod hoặc worker mới
    đều bắt đầu với một bus trống.
-   **Message broker đầy đủ** (Kafka, RabbitMQ) thêm gánh nặng vận hành và độ trễ, là quá mức cần thiết
    khi bạn không cần lưu trữ bền vững message, phát lại (replay), hay đảm bảo phân phối.
-   **Kết nối trực tiếp theo từng cặp** (một publisher, một subscriber, URL được hard-code) không fan
    out được và không chịu được việc instance thay đổi liên tục (churn) — thêm consumer thứ tư nghĩa là phải sửa producer.

Một lớp broadcast dùng được cần có fan-out dưới một mili giây, không cần cấu hình theo từng subscriber ở
phía publisher, và một cách để định tuyến event qua các topic có tên, để subscriber có thể chọn những gì
mình quan tâm mà không cần phối hợp với publisher.

Nếu bạn còn cần lưu trữ bền vững, phát lại, hoặc phân phối at-least-once (ít nhất một lần), thì câu trả lời là
[Redis Streams](https://redis.io/docs/latest/develop/data-types/streams), không phải pub/sub — hai thứ này giải quyết
các bài toán khác nhau trên cùng một hạ tầng.

## Bạn có thể kỳ vọng gì từ giải pháp Redis (What you can expect from a Redis solution)

Bạn có thể:

-   Fan out event tới các microservice, pod, hoặc edge node mà không cần gọi trực tiếp giữa các service.
-   Phát tín hiệu cache invalidation tới tất cả các instance của ứng dụng cùng lúc.
-   Đẩy cập nhật thời gian thực tới các WebSocket client trên nhiều server node (pattern
    Redis adapter của [Socket.IO](https://socket.io/)).
-   Báo hiệu trạng thái online (presence) của user, chỉ báo đang gõ (typing indicator), hoặc cập nhật dashboard trực tiếp với độ trễ dưới một
    mili giây.
-   Subscribe vào các cây phân cấp topic linh hoạt bằng glob pattern — chỉ một subscription `orders:*`
    là bắt được tất cả event về đơn hàng mà không phải nối dây cho từng channel.
-   Giữ trạng thái bền vững trong các key Redis thông thường hoặc hệ thống bên ngoài, và chỉ dùng pub/sub thuần tuý làm
    tầng vận chuyển (transport).

## Redis hỗ trợ giải pháp như thế nào (How Redis supports the solution)

Trong thực tế, publisher gọi `PUBLISH channel payload` và Redis fan out message tới mọi
client đang subscribe channel đó, theo đúng thứ tự các message được publish.
Subscriber đăng ký quan tâm bằng `SUBSCRIBE channel` (khớp chính xác) hoặc `PSUBSCRIBE pattern`
(khớp theo glob), và kết nối sau đó chuyển sang chế độ chỉ-subscribe, đẩy các message đến
qua cùng socket đó. Việc phân phối là at-most-once (tối đa một lần): subscriber nào offline khi
message được publish sẽ bỏ lỡ nó vĩnh viễn.

Hình động (animation) minh hoạ một cửa hàng publish message về các đơn hàng của mình. Ba service subscribe
để nhận chúng: một dashboard, một service gửi thông báo (notifier), và một luồng tin trực tiếp (live feed).

> *(Hình động không có trong bản Markdown gốc; xem trên [trang gốc](https://redis.io/docs/latest/develop/use-cases/pub-sub/).)*

Redis cung cấp các tính năng sau, khiến nó phù hợp cho nhắn tin broadcast:

-   [`PUBLISH`](https://redis.io/docs/latest/commands/publish) để fan out từ bất kỳ client nào tới mọi subscriber
    đang hoạt động của một channel, chỉ mất một bước dưới một mili giây qua Redis.
-   [`SUBSCRIBE`](https://redis.io/docs/latest/commands/subscribe) và
    [`UNSUBSCRIBE`](https://redis.io/docs/latest/commands/unsubscribe) cho subscription theo channel
    khớp chính xác, mô hình định tuyến theo topic đơn giản nhất.
-   [`PSUBSCRIBE`](https://redis.io/docs/latest/commands/psubscribe) và
    [`PUNSUBSCRIBE`](https://redis.io/docs/latest/commands/punsubscribe) cho subscription theo pattern
    kiểu glob (`cache:invalidate:*`, `news.*.headline`), để subscriber có thể lắng nghe toàn bộ
    cây phân cấp topic mà không phải đăng ký trước từng channel.
-   [`PUBSUB CHANNELS`](https://redis.io/docs/latest/commands/pubsub-channels),
    [`PUBSUB NUMSUB`](https://redis.io/docs/latest/commands/pubsub-numsub), và
    [`PUBSUB NUMPAT`](https://redis.io/docs/latest/commands/pubsub-numpat) để quan sát nội bộ (introspection) — liệt kê các channel
    đang hoạt động, đếm số subscriber của mỗi channel, đếm số subscription theo pattern đang hoạt động.
-   [Sharded pub/sub](https://redis.io/docs/latest/develop/pubsub#sharded-pubsub)
    ([`SSUBSCRIBE`](https://redis.io/docs/latest/commands/ssubscribe),
    [`SPUBLISH`](https://redis.io/docs/latest/commands/spublish)) trong Redis 7.0+ để cùng pattern đó mở rộng
    theo chiều ngang trên Redis Cluster mà không phải để mọi message đi qua mọi node.
-   Không tốn chi phí lưu trữ message — message được gửi tới các subscriber đang hoạt động rồi bị huỷ
    ngay lập tức, giữ cho đường truyền message phi trạng thái (stateless) và nhanh.
-   [Keyspace notifications](https://redis.io/docs/latest/develop/pubsub/keyspace-notifications) để
    nhận event về các thay đổi của key (`SET`, hết hạn, bị evict) thông qua cùng tầng vận chuyển
    pub/sub.

## Hệ sinh thái (Ecosystem)

Các framework và thư viện sau dùng Redis pub/sub cho nhắn tin broadcast:

-   **Node.js**: Redis adapter của [Socket.IO](https://socket.io/) để fan out WebSocket giữa các node
-   **Python**: các subscriber [`redis-py`](https://redis.readthedocs.io/) kết hợp với
    [FastAPI](https://redis.io/docs/latest/integrate/fastapi) hoặc [Django Channels](https://redis.io/docs/latest/integrate/django#broadcast-messages-with-channels)
    để đẩy WebSocket và lắng nghe event
-   **Java**: các message listener container của [Spring Data Redis](https://redis.io/docs/latest/integrate/spring-framework-cache/pub-sub)
    cho nhắn tin giữa các service
-   **Ruby**: Redis adapter của [Action Cable](https://guides.rubyonrails.org/action_cable_overview.html)
    để broadcast WebSocket trong Rails
-   **Go**: `PubSub` của [`go-redis`](https://github.com/redis/go-redis) cho các event listener và
    thông báo trên toàn cluster
-   **Hạ tầng (Infrastructure)**: các event hook của [Kong](https://konghq.com/) và [NGINX](https://www.nginx.com/);
    event bus trên toàn cluster Kubernetes thông qua một Redis instance dùng chung
-   **Java**: [Redisson](https://redisson.pro/docs/data-and-services/publish-subscribe/#topic)
    (`RTopic`) để publish và subscribe vào các channel.

## Code mẫu để tự xây dựng Redis pub/sub broadcaster (Code examples to build your own Redis pub/sub broadcaster)

Các hướng dẫn sau trình bày cách xây dựng một pub/sub broadcaster đơn giản dựa trên Redis.
Mỗi hướng dẫn có một demo tương tác chạy được cho từng client library sau:

* [redis-py (Python)](https://redis.io/docs/latest/develop/use-cases/pub-sub/redis-py)
* [node-redis (Node.js)](https://redis.io/docs/latest/develop/use-cases/pub-sub/nodejs)
* [go-redis (Go)](https://redis.io/docs/latest/develop/use-cases/pub-sub/go)
* [Jedis (Java)](https://redis.io/docs/latest/develop/use-cases/pub-sub/java-jedis)
* [Lettuce (Java)](https://redis.io/docs/latest/develop/use-cases/pub-sub/java-lettuce)
* [StackExchange.Redis (C#)](https://redis.io/docs/latest/develop/use-cases/pub-sub/dotnet)
* [Predis (PHP)](https://redis.io/docs/latest/develop/use-cases/pub-sub/php)
* [redis-rb (Ruby)](https://redis.io/docs/latest/develop/use-cases/pub-sub/ruby)
* [redis-rs (Rust)](https://redis.io/docs/latest/develop/use-cases/pub-sub/rust)

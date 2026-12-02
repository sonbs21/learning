# Redis streaming (Xử lý luồng sự kiện với Redis)

> Nguồn: <https://redis.io/docs/latest/develop/use-cases/streaming/>
> Xử lý các luồng event có thứ tự với consumer group, khả năng phát lại (replay) và thời gian lưu giữ (retention) có thể cấu hình

## Khi nào nên dùng Redis streaming (When to use Redis streaming)

Dùng Redis streaming khi bạn cần xử lý và phân phối các luồng event có thứ tự — hành động của user, telemetry, giao dịch, message giữa các service — với consumer group, khả năng phát lại và thời gian lưu giữ có thể cấu hình, mà không phải dựng một nền tảng streaming chuyên dụng.

## Vì sao bài toán này khó (Why the problem is hard)

Các luồng event liên tục được đẩy qua database chính hoặc các hàng đợi tự chế sẽ làm tăng độ trễ trên đường xử lý request, khiến backpressure (cơ chế kìm tải khi consumer xử lý không kịp) khó kiểm soát, và làm producer phụ thuộc chặt vào consumer. Một số cách xử lý tạm hiển nhiên có những nhược điểm thực sự:

-   **Một nền tảng streaming chuyên dụng** (Kafka, Pulsar) giải quyết được tất cả những điều này nhưng thêm
    gánh nặng vận hành đáng kể — cluster riêng, quản lý partition, cân bằng lại consumer (rebalancing) — điều này
    là không tương xứng khi khoảng thời gian lưu giữ chỉ tính bằng giờ hoặc ngày, chứ không phải tháng.
-   **Pub/sub** ([Redis Pub/Sub](https://redis.io/docs/latest/develop/pubsub), MQTT) là tầng vận chuyển kiểu fire-and-forget (bắn rồi quên):
    message được gửi tới ai đang kết nối rồi bị huỷ, không có lưu trữ bền vững,
    phát lại, hay theo dõi consumer.
-   **Polling database chính để tìm các dòng mới** tạo ra tải liên tục lên hệ thống lưu trữ gốc (system of record),
    khó sắp xếp thứ tự event từ các writer đồng thời, và không có khả năng phát lại hay con trỏ (cursor) riêng cho từng consumer.

Một lớp streaming dùng được cần có một log có thứ tự và bền vững, khả năng theo dõi consumer độc lập kèm
xác nhận (acknowledgment), phân phối at-least-once (ít nhất một lần), và các điều khiển retention — tất cả mà không phải thêm
một broker riêng cho các workload quy mô vừa phải.

Pattern này khác với [pub/sub](https://redis.io/docs/latest/develop/use-cases/pub-sub), vốn là
tầng vận chuyển at-most-once (tối đa một lần) không có lịch sử: subscriber nào offline khi message được publish
sẽ bỏ lỡ nó vĩnh viễn. Nó cũng khác với
[job queue](https://redis.io/docs/latest/develop/use-cases/job-queue), nơi mỗi task được đúng
một worker nhận và bị huỷ sau khi hoàn thành. Streaming giữ lại lịch sử có thứ tự, nên nhiều
consumer group độc lập có thể đọc cùng các event theo tốc độ riêng của mình và phát lại từ bất kỳ điểm nào.

## Bạn có thể kỳ vọng gì từ giải pháp Redis (What you can expect from a Redis solution)

Bạn có thể:

-   Phân phối event có thứ tự tới nhiều consumer group độc lập, mỗi group xử lý toàn bộ
    stream theo tốc độ riêng.
-   Mở rộng consumer theo chiều ngang trong một group để chia sẻ công việc giữa các worker, với phân phối at-least-once
    và theo dõi theo từng consumer.
-   Phát lại các event trong quá khứ để debug, khởi tạo (bootstrap) một projection mới, hoặc dựng lại một
    hệ thống phía sau từ đầu.
-   Giới hạn bộ nhớ bằng cách giữ event theo độ dài hoặc theo ID nhỏ nhất, không cần job dọn dẹp riêng.
-   Khôi phục các entry chưa được xác nhận từ các consumer bị crash, để một worker chết giữa lúc xử lý message không
    âm thầm làm mất công việc (các entry bị `MAXLEN ~` cắt bỏ trước khi được ack sẽ xuất hiện trong
    danh sách ID đã bị xoá của `XAUTOCLAIM`, nhờ đó bên gọi có thể chuyển chúng vào một dead-letter store thay vì
    thử lại với một payload không còn tồn tại).
-   Phân vùng (partition) stream theo tenant, region, hoặc thực thể để phân tải và event sourcing
    theo từng thực thể.
-   Thay thế một Kafka deployment chuyên dụng cho các workload streaming quy mô vừa, retention ngắn,
    bằng hạ tầng bạn vốn đã vận hành.

## Redis hỗ trợ giải pháp như thế nào (How Redis supports the solution)

Trong thực tế, producer thêm event vào cuối một stream bằng
[`XADD`](https://redis.io/docs/latest/commands/xadd) và Redis gán cho mỗi entry một ID tự sinh,
có thứ tự theo thời gian. Consumer hoặc đọc stream trực tiếp bằng
[`XREAD`](https://redis.io/docs/latest/commands/xread), hoặc tham gia một *consumer group* và đọc bằng
[`XREADGROUP`](https://redis.io/docs/latest/commands/xreadgroup). Mỗi consumer có danh sách
pending-entries (các entry đang chờ xác nhận) riêng chứa các message đang được xử lý, trong khi cả group theo dõi một con trỏ
`last-delivered-id` duy nhất, tiến lên mỗi khi entry được giao cho bất kỳ consumer nào. Khi một consumer xử lý xong một
entry, nó xác nhận bằng [`XACK`](https://redis.io/docs/latest/commands/xack); các entry chưa được xác nhận
quá một khoảng timeout có thể được giao lại cho một consumer khoẻ mạnh bằng
[`XCLAIM`](https://redis.io/docs/latest/commands/xclaim) hoặc
[`XAUTOCLAIM`](https://redis.io/docs/latest/commands/xautoclaim).

> *(Hình minh hoạ không có trong bản Markdown gốc; xem trên [trang gốc](https://redis.io/docs/latest/develop/use-cases/streaming/).)*

Redis cung cấp các tính năng sau, khiến nó phù hợp cho streaming:

-   [Streams](https://redis.io/docs/latest/develop/data-types/streams)
    ([`XADD`](https://redis.io/docs/latest/commands/xadd),
    [`XLEN`](https://redis.io/docs/latest/commands/xlen)) cung cấp một log chỉ-ghi-thêm (append-only) với ID tự sinh
    có thứ tự thời gian, nên thứ tự là đặc tính có sẵn của cấu trúc dữ liệu chứ không phải thứ mà
    ứng dụng phải tự duy trì.
-   [Consumer groups](https://redis.io/docs/latest/develop/data-types/streams#consumer-groups)
    ([`XREADGROUP`](https://redis.io/docs/latest/commands/xreadgroup),
    [`XACK`](https://redis.io/docs/latest/commands/xack)) cho phân phối at-least-once với con trỏ
    và cơ chế xác nhận theo từng consumer, nên các worker trong một group chia sẻ công việc của stream, và nhiều group
    đọc cùng một stream một cách độc lập.
-   [`XRANGE`](https://redis.io/docs/latest/commands/xrange) và
    [`XREVRANGE`](https://redis.io/docs/latest/commands/xrevrange) hỗ trợ phát lại và truy vấn theo khoảng —
    khởi tạo một projection mới từ đầu stream, kiểm tra (audit) các event gần đây, hoặc đọc dữ liệu tại một
    thời điểm (point-in-time) theo khoảng ID.
-   [`XPENDING`](https://redis.io/docs/latest/commands/xpending),
    [`XCLAIM`](https://redis.io/docs/latest/commands/xclaim), và
    [`XAUTOCLAIM`](https://redis.io/docs/latest/commands/xautoclaim) khôi phục các message mà một consumer bị crash
    để lại khi đang xử lý, nên không event nào bị kẹt âm thầm quá khung thời gian xử lý của nó.
-   Các điều khiển retention — [`XADD ... MAXLEN ~ n`](https://redis.io/docs/latest/commands/xadd) và
    [`XTRIM MINID ~ id`](https://redis.io/docs/latest/commands/xtrim) — giới hạn kích thước stream theo độ dài hoặc theo
    event cũ nhất, nên bộ nhớ luôn có giới hạn khi stream tiếp tục trôi về phía trước.
-   Đọc và ghi từ bộ nhớ với độ trễ dưới một mili giây, nên streaming chạy được trên cùng Redis instance
    vốn đang xử lý cache, session, hoặc rate limiting mà không phát sinh thêm chi phí.

## Hệ sinh thái (Ecosystem)

Các thư viện và framework sau dùng Redis Streams cho các workload hướng sự kiện (event-driven):

-   **Java**:
    [Spring Data Redis Streams](https://redis.io/docs/latest/integrate/spring-framework-cache/streams)
    cho xử lý theo consumer group, với các abstraction producer/consumer và xử lý pending-entries.
-   **Node.js**: [`node-redis`](https://github.com/redis/node-redis) và
    [`ioredis`](https://github.com/redis/ioredis) cho stream producer và consumer trong
    các API hướng sự kiện.
-   **Python**: [`redis-py`](https://redis.readthedocs.io/) kết hợp với
    [FastAPI](https://redis.io/docs/latest/integrate/fastapi) hoặc [Django](https://www.djangoproject.com/) cho
    các pipeline event giữa các microservice.
-   **Hạ tầng (Infrastructure)**:
    [Active-Active geo-distribution](https://redis.io/docs/latest/operate/rs/databases/active-active) trên
    Redis Enterprise / Redis Cloud để replicate stream giữa các region;
    [Azure Managed Redis](https://azure.microsoft.com/en-us/products/managed-redis) kết hợp với
    [Azure Functions](https://azure.microsoft.com/en-us/products/functions) làm xương sống event
    serverless.
-   **Java**: [Redisson](https://redisson.pro/docs/data-and-services/queues/#stream)
    (`RStream`) cho stream producer và consumer.

## Code mẫu để tự xây dựng Redis streaming pipeline (Code examples to build your own Redis streaming pipeline)

Các hướng dẫn sau trình bày cách xây dựng một event stream đơn giản dựa trên Redis, với producer và
consumer group. Mỗi hướng dẫn có một demo tương tác chạy được, cho phép bạn tạo event,
mở rộng consumer trong một group, phát lại lịch sử từ bất kỳ điểm nào, và quan sát các group độc lập
đọc cùng một stream theo tốc độ riêng của chúng.

* [redis-py (Python)](https://redis.io/docs/latest/develop/use-cases/streaming/redis-py)
* [node-redis (Node.js)](https://redis.io/docs/latest/develop/use-cases/streaming/nodejs)
* [go-redis (Go)](https://redis.io/docs/latest/develop/use-cases/streaming/go)
* [Jedis (Java)](https://redis.io/docs/latest/develop/use-cases/streaming/java-jedis)
* [Lettuce (Java)](https://redis.io/docs/latest/develop/use-cases/streaming/java-lettuce)
* [StackExchange.Redis (C#)](https://redis.io/docs/latest/develop/use-cases/streaming/dotnet)
* [Predis (PHP)](https://redis.io/docs/latest/develop/use-cases/streaming/php)
* [redis-rb (Ruby)](https://redis.io/docs/latest/develop/use-cases/streaming/ruby)
* [redis-rs (Rust)](https://redis.io/docs/latest/develop/use-cases/streaming/rust)

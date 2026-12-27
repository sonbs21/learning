# Redis job queue (Hàng đợi công việc với Redis)

> Nguồn: <https://redis.io/docs/latest/develop/use-cases/job-queue/>
> Chạy một hàng đợi job nền đáng tin cậy với Redis

## Khi nào nên dùng job queue (When to use a job queue)

Dùng Redis job queue khi bạn cần chuyển các công việc nền (background work) — gửi email, xử lý thanh toán, xử lý ảnh, ML inference, webhook — ra khỏi đường xử lý request hướng tới user, và phân phối chúng một cách đáng tin cậy cho một nhóm (pool) worker.

## Vì sao bài toán này khó (Why the problem is hard)

Xử lý đồng bộ các công việc nền sẽ chặn request của user và làm tăng độ trễ khi tải cao.
Một hành động của user thường kích hoạt nhiều tác vụ phía sau (gửi email, cập nhật analytics,
thông báo cho billing), và nếu không có một hàng đợi dùng chung thì mỗi service cần tích hợp điểm-tới-điểm (point-to-point),
thứ sẽ trở nên dễ vỡ khi mở rộng quy mô. Một số cách xử lý tạm hiển nhiên có những nhược điểm thực sự:

-   **Hàng đợi đơn giản trong process** làm mất job khi crash và không thể phân phối công việc cho nhiều
    worker hay service.
-   **Polling database để tìm các dòng đang chờ xử lý** tạo ra tải liên tục lên database chính và
    gây ra race condition khi chuyển giao giữa các worker cùng tranh giành một dòng.
-   **Thêm một message broker chuyên dụng** (RabbitMQ, Kafka, SQS) nghĩa là thêm một thành phần
    hạ tầng nữa cần triển khai, giám sát và trả tiền — thường chỉ để chuyển job qua vài bước.

Một job queue dùng được cần có phân phối at-least-once (ít nhất một lần), chuyển giao nguyên tử (atomic handoff) từ queue sang worker, và
một cách để thu hồi (reclaim) job từ những worker bị crash giữa chừng khi đang xử lý. Bạn cũng cần theo dõi trạng thái của từng job,
số lần thử lại (retry) và kết quả hoàn thành, mà không để các bản ghi đó tồn tại mãi mãi.

## Bạn có thể kỳ vọng gì từ giải pháp Redis (What you can expect from a Redis solution)

Bạn có thể:

-   Tách rời (decouple) API và service khỏi worker, để độ trễ phía user luôn thấp kể cả khi tải tăng đột biến.
-   Phân phối job cho nhiều worker với cơ chế at-least-once và tự động thử lại các job
    bị lỗi hoặc quá thời gian (timed-out).
-   Chạy các hàng đợi FIFO, LIFO, theo độ ưu tiên (priority), và thực thi trễ (delayed-execution) trên các cấu trúc dữ liệu cốt lõi của Redis.
-   Thu hồi job từ các worker bị crash bằng visibility timeout, để không job nào bị mất khi một
    worker chết giữa chừng.
-   Lan toả (fan out) một hành động của user tới nhiều service phía sau thông qua stream và consumer
    group.
-   Dùng các thư viện đã được kiểm chứng — Sidekiq, Celery, Bull/BullMQ, RQ — vốn đã hiện thực sẵn các
    pattern hàng đợi đáng tin cậy trên Redis.

## Redis hỗ trợ giải pháp như thế nào (How Redis supports the solution)

Trong thực tế, một Redis job queue lưu ID của các job đang chờ trong một list, và chuyển mỗi job đã được nhận
một cách nguyên tử sang một list *processing* (đang xử lý), để job của một worker bị crash có thể được thu hồi sau đó.
Metadata của job (payload, trạng thái, số lần thử, kết quả) nằm trong một hash, và các job đã hoàn thành được dọn dẹp
tự động bằng TTL.

> *(Hình minh hoạ không có trong bản Markdown gốc; xem trên [trang gốc](https://redis.io/docs/latest/develop/use-cases/job-queue/).)*

Redis cung cấp các tính năng sau, khiến nó phù hợp cho các job nền:

-   [`LPUSH`](https://redis.io/docs/latest/commands/lpush) và [`BRPOPLPUSH`](https://redis.io/docs/latest/commands/brpoplpush)
    (hoặc [`BLMOVE`](https://redis.io/docs/latest/commands/blmove)) để đưa job vào hàng đợi một cách nguyên tử và nhận job theo kiểu chặn (blocking claim),
    nhờ đó worker lấy job ra khỏi hàng đợi và đăng ký nó vào list processing chỉ trong một lần round trip.
-   [Lists](https://redis.io/docs/latest/develop/data-types/lists) cho pattern visibility timeout với *list processing*
    — job được chuyển nguyên tử từ pending sang processing, và một tiến trình thu hồi (reclaimer) quét tìm
    các job quá thời gian rồi chuyển chúng trở lại.
-   [Sorted sets](https://redis.io/docs/latest/develop/data-types/sorted-sets)
    ([`ZADD`](https://redis.io/docs/latest/commands/zadd),
    [`ZRANGEBYSCORE`](https://redis.io/docs/latest/commands/zrangebyscore)) cho hàng đợi thực thi trễ và
    hàng đợi ưu tiên, với score là timestamp thời điểm chạy hoặc độ ưu tiên.
-   [Streams](https://redis.io/docs/latest/develop/data-types/streams) với
    [consumer groups](https://redis.io/docs/latest/develop/data-types/streams#consumer-groups) để fan-out
    tới nhiều worker pool, mỗi pool theo dõi tiến độ độc lập.
-   [Hashes](https://redis.io/docs/latest/develop/data-types/hashes) cho metadata của job, kèm
    [`EXPIRE`](https://redis.io/docs/latest/commands/expire) để các job đã hoàn thành được dọn dẹp tự động.
-   [Pub/Sub](https://redis.io/docs/latest/develop/pubsub)
    ([`PUBLISH`](https://redis.io/docs/latest/commands/publish),
    [`SUBSCRIBE`](https://redis.io/docs/latest/commands/subscribe)) để báo hiệu job hoàn thành, nhờ đó
    bên gửi job được thông báo mà không cần polling.
-   Độ trễ dưới một mili giây khi đưa vào và lấy ra khỏi hàng đợi, giúp phía producer luôn nhẹ nhàng.

## Hệ sinh thái (Ecosystem)

Các thư viện sau hiện thực các pattern job queue đáng tin cậy trên Redis:

-   **Python**: [Celery](https://redis.io/docs/latest/integrate/celery),
    [RQ](https://redis.io/docs/latest/integrate/rq),
    [Dramatiq](https://redis.io/docs/latest/integrate/dramatiq)
-   **Ruby**: [Sidekiq](https://redis.io/docs/latest/integrate/sidekiq),
    [Resque](https://redis.io/docs/latest/integrate/resque)
-   **Node.js**: [Bull](https://github.com/OptimalBits/bull),
    [BullMQ](https://redis.io/docs/latest/integrate/bullmq)
-   **Go**: [Asynq](https://redis.io/docs/latest/integrate/asynq)
-   **Java**: [Redisson](https://redisson.org/)
-   **.NET**: [Hangfire](https://redis.io/docs/latest/integrate/hangfire) (package lưu trữ Redis do cộng đồng phát triển)

## Code mẫu để tự xây dựng Redis job queue (Code examples to build your own Redis job queue)

Các hướng dẫn sau trình bày cách xây dựng một job queue đơn giản dựa trên Redis.
Mỗi hướng dẫn có một demo tương tác chạy được cho từng client library sau:

* [redis-py (Python)](https://redis.io/docs/latest/develop/use-cases/job-queue/redis-py)
* [node-redis (Node.js)](https://redis.io/docs/latest/develop/use-cases/job-queue/nodejs)
* [go-redis (Go)](https://redis.io/docs/latest/develop/use-cases/job-queue/go)
* [Jedis (Java)](https://redis.io/docs/latest/develop/use-cases/job-queue/java-jedis)
* [Lettuce (Java)](https://redis.io/docs/latest/develop/use-cases/job-queue/java-lettuce)
* [StackExchange.Redis (C#)](https://redis.io/docs/latest/develop/use-cases/job-queue/dotnet)
* [Predis (PHP)](https://redis.io/docs/latest/develop/use-cases/job-queue/php)
* [redis-rb (Ruby)](https://redis.io/docs/latest/develop/use-cases/job-queue/ruby)
* [redis-rs (Rust)](https://redis.io/docs/latest/develop/use-cases/job-queue/rust)

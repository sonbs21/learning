# Redis prefetch cache (Cache nạp trước với Redis)

> Nguồn: <https://redis.io/docs/latest/develop/use-cases/prefetch-cache/>
> Nạp trước dữ liệu tham chiếu vào Redis để mọi lượt đọc đều là cache hit

## Khi nào nên dùng Redis prefetch cache (When to use Redis prefetch cache)

Dùng Redis prefetch cache khi bạn cần nạp trước dữ liệu tham chiếu (reference data) hoặc dữ liệu gốc (master data) vào cache trước khi request đầu tiên đến, để mọi lượt đọc đều là cache hit và không request nào phải rơi xuống database chính.

## Vì sao bài toán này khó (Why the problem is hard)

Cache-aside chắc chắn sẽ có các lượt miss khi khởi động lạnh (cold-start): request đầu tiên cho mỗi key đều đi tới database chính, và trong khoảng giữa lúc TTL hết hạn với lần đọc tiếp theo, mọi service lại phải lấy lại cùng các dòng dữ liệu đó từ một backend chậm. Ở quy mô lớn, điều này tạo ra các đợt tăng đột biến độ trễ và áp lực đọc liên tục lên hệ thống lưu trữ gốc (system of record) — kiểu tải này tệ nhất đúng vào lúc lưu lượng cao nhất.

Prefetch giải quyết vấn đề này bằng cách chủ động nạp dữ liệu, nhưng điều đó lại kéo theo các ràng buộc riêng. Toàn bộ tập dữ liệu đang làm việc (working set) phải vừa trong bộ nhớ, và phải luôn được cập nhật khi nguồn dữ liệu gốc (source of truth) thay đổi. Xây dựng và duy trì pipeline đồng bộ (sync) từ database nguồn tốn thêm công sức kỹ thuật và gánh nặng vận hành lâu dài — một khi cache là đường đọc duy nhất, bất kỳ độ trễ đồng bộ nào cũng trở thành vấn đề về tính đúng đắn (correctness) chứ không chỉ là vấn đề về độ tươi (freshness) của dữ liệu.

Pattern này khác với cache-aside, nơi cache được điền dữ liệu một cách bị động khi miss và database chính luôn sẵn sàng làm phương án dự phòng (fall-back). Với prefetch, ứng dụng coi cache là nguồn có thẩm quyền (authoritative) trên đường đọc; khi miss, nó không quay về database chính (và một tỷ lệ miss kéo dài được coi là một sự cố). Nó cũng khác với write-through caching, nơi mỗi lần ứng dụng ghi đều ghi cả vào cache lẫn database chính một cách đồng bộ khoá bước (lock-step) — prefetch tách rời đường ghi khỏi cache và để một pipeline đồng bộ riêng bắt kịp sau.

## Bạn có thể kỳ vọng gì từ giải pháp Redis (What you can expect from a Redis solution)

Bạn có thể:

-   Đạt tỷ lệ cache hit gần 100% cho mã quốc gia, danh mục sản phẩm, bản dịch, cấu hình, và các bảng tham chiếu khác.
-   Giữ độ trễ đọc P95 dưới 1 ms cho các đường xử lý request tra cứu nhiều, kể cả lúc lưu lượng cao điểm (nghĩa là 95% request có độ trễ từ 1 ms trở xuống).
-   Đồng bộ các thay đổi của database nguồn vào cache trong vòng vài giây bằng một pipeline CDC được quản lý (như Redis Data Integration), hoặc một consumer nhỏ đặt phía trước Debezium, Kafka, hay một Redis stream.
-   Chuyển toàn bộ lượt đọc dữ liệu tham chiếu ra khỏi database chính, tránh chi phí cho các read replica chuyên dụng.
-   Làm nóng trước (pre-warm) cache khi deploy hoặc khởi động lại, để các lần khởi động lạnh không bao giờ chạm tới backend.
-   Giới hạn bộ nhớ bằng một TTL dài làm lưới an toàn (safety-net), cho các entry hết hạn nếu pipeline đồng bộ bị dừng, để một lỗi âm thầm không bao giờ trả về dữ liệu cũ mãi mãi.

## Redis hỗ trợ giải pháp như thế nào (How Redis supports the solution)

Trong thực tế, ứng dụng nạp toàn bộ working set vào Redis một lần khi khởi động bằng một lượt ghi hàng loạt (bulk write) qua pipeline, sau đó một sync worker riêng giữ cho Redis luôn cập nhật khi source of truth thay đổi. Mọi lượt đọc dữ liệu tham chiếu chỉ đi tới Redis — không có đường dự phòng quay về database chính trên đường xử lý request quan trọng (critical path).

Redis cung cấp các tính năng sau, khiến nó phù hợp cho prefetch caching:

-   [Hashes](https://redis.io/docs/latest/develop/data-types/hashes)
    ([`HSET`](https://redis.io/docs/latest/commands/hset),
    [`HGETALL`](https://redis.io/docs/latest/commands/hgetall)) và document
    [JSON](https://redis.io/docs/latest/develop/data-types/json) gốc
    ([`JSON.SET`](https://redis.io/docs/latest/commands/json.set),
    [`JSON.GET`](https://redis.io/docs/latest/commands/json.get)) ánh xạ trực tiếp vào các
    pattern tra cứu dữ liệu tham chiếu phổ biến — các bản ghi theo id với một tập field cố định,
    hoặc các document lồng nhau phong phú hơn được truy cập bằng JSONPath.
-   Các lô (batch) [`HSET`](https://redis.io/docs/latest/commands/hset) hoặc
    [`MSET`](https://redis.io/docs/latest/commands/mset) chạy qua [pipeline](https://redis.io/docs/latest/develop/clients/pools-and-muxing)
    giúp lượt nạp hàng loạt ban đầu diễn ra nhanh: vài nghìn bản ghi được nạp chỉ trong một lần round trip, nên ứng dụng
    bắt đầu phục vụ từ một cache đã được làm nóng hoàn toàn chỉ vài giây sau khi khởi động.
-   [`EXPIRE`](https://redis.io/docs/latest/commands/expire) đặt một TTL dài làm lưới an toàn cho
    mỗi entry, để bộ nhớ luôn có giới hạn kể cả khi pipeline đồng bộ âm thầm dừng lại —
    không phải là cơ chế giữ dữ liệu tươi, mà là một rào chắn bảo vệ (guardrail).
-   [`SCAN`](https://redis.io/docs/latest/commands/scan) duyệt qua keyspace đã được nạp trước
    mà không chặn server, nên ứng dụng có thể kiểm tra mức độ bao phủ của cache,
    liệt kê các ID hiện có, hoặc chạy một lượt đối chiếu (reconciliation) định kỳ với nguồn.
-   [Streams](https://redis.io/docs/latest/develop/data-types/streams)
    ([`XADD`](https://redis.io/docs/latest/commands/xadd),
    [`XREAD`](https://redis.io/docs/latest/commands/xread)) cung cấp một luồng thay đổi (change feed) bền vững, có thể phát lại (replayable),
    khi sync worker cần tiếp tục từ một offset đã biết sau khi
    khởi động lại — pattern chuẩn cho các consumer CDC đẩy dữ liệu vào Redis.
-   Đọc từ bộ nhớ với độ trễ dưới một mili giây, nên các lượt tra cứu dữ liệu tham chiếu không bao giờ xuất hiện trên
    flame graph. Nếu Redis đã có trong stack cho session, rate limiting,
    hoặc cache-aside, prefetch chạy trên cùng instance đó mà không phát sinh thêm chi phí.

## Hệ sinh thái (Ecosystem)

Các thư viện và framework sau hỗ trợ prefetch caching dựa trên Redis:

-   **Java**:
    [Spring Cache abstraction (`@Cacheable` với Redis cache store)](https://redis.io/docs/latest/integrate/spring-framework-cache/cache),
    được điền dữ liệu bởi một `ApplicationRunner` lúc khởi động để nạp hàng loạt.
-   **Node.js**:
    [Redis OM](https://redis.io/docs/latest/integrate/redisom-for-node-js) để ánh xạ object (object-mapping)
    cho các JSON document được nạp trước.
-   Các pipeline **Change-data-capture (CDC)** stream các thay đổi của database nguồn
    vào Redis mà không cần code ứng dụng tự viết:
    [Redis Data Integration (RDI)](https://redis.io/docs/latest/integrate/redis-data-integration)
    cho các nguồn quan hệ và NoSQL trên Redis Enterprise / Redis Cloud;
    [Debezium](https://debezium.io/) kèm một Redis consumer gọn nhẹ cho
    Redis mã nguồn mở;
    [Redis Sink connector for Confluent Cloud](https://redis.io/docs/latest/integrate/confluent-with-redis-cloud)
    để ghi các Kafka topic vào Redis Cloud.
-   **API gateway**:
    các plugin của [Kong](https://docs.konghq.com/hub/) để định tuyến các lượt đọc dữ liệu tham chiếu trực tiếp tới
    Redis, bỏ qua hoàn toàn service backend.

## Code mẫu để tự xây dựng Redis prefetch cache (Code examples to build your own Redis prefetch cache)

Các hướng dẫn sau trình bày cách xây dựng một prefetch cache đơn giản dựa trên Redis, đặt phía trước một store chính chứa dữ liệu tham chiếu. Mỗi hướng dẫn có một demo tương tác chạy được, nạp trước các bản ghi khi khởi động, chạy một sync worker nền áp dụng các thay đổi của store chính vào Redis trong vòng vài mili giây, và cho phép bạn quan sát cache luôn được cập nhật khi các bản ghi được thêm, sửa, xoá ở nguồn.

* [redis-py (Python)](https://redis.io/docs/latest/develop/use-cases/prefetch-cache/redis-py)
* [node-redis (Node.js)](https://redis.io/docs/latest/develop/use-cases/prefetch-cache/nodejs)
* [go-redis (Go)](https://redis.io/docs/latest/develop/use-cases/prefetch-cache/go)
* [Jedis (Java)](https://redis.io/docs/latest/develop/use-cases/prefetch-cache/java-jedis)
* [Lettuce (Java)](https://redis.io/docs/latest/develop/use-cases/prefetch-cache/java-lettuce)
* [StackExchange.Redis (C#)](https://redis.io/docs/latest/develop/use-cases/prefetch-cache/dotnet)
* [Predis (PHP)](https://redis.io/docs/latest/develop/use-cases/prefetch-cache/php)
* [redis-rb (Ruby)](https://redis.io/docs/latest/develop/use-cases/prefetch-cache/ruby)
* [redis-rs (Rust)](https://redis.io/docs/latest/develop/use-cases/prefetch-cache/rust)

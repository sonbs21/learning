# Redis feature store (Kho feature cho ML với Redis)

> Nguồn: <https://redis.io/docs/latest/develop/use-cases/feature-store/>
> Phục vụ các ML feature đã tính sẵn trên đường xử lý request trong ngân sách độ trễ khắt khe, với các feature batch và streaming được giữ tươi trong cùng một store

## Khi nào nên dùng Redis làm feature store (When to use Redis as a feature store)

Dùng Redis làm tầng online của một feature store khi các model production — chấm điểm
gian lận (fraud scoring), gợi ý, định giá động (dynamic pricing) — cần hàng chục feature đã tính sẵn
cho mỗi lần dự đoán ở mọi request, với lượt đọc dưới một mili giây, độ tươi (freshness) kết hợp giữa batch và streaming,
và thông lượng ghi cao từ các pipeline thu nạp (ingestion) chạy đồng thời.

## Vì sao bài toán này khó (Why the problem is hard)

Một online feature store phải phục vụ hàng chục feature cho mỗi lần gọi suy luận (inference) trong
một ngân sách request tính bằng mili giây, trong khi các batch job và streaming
pipeline cập nhật chính các feature đó theo những nhịp độ rất khác nhau. Một số
cách xử lý tạm hiển nhiên có những nhược điểm thực sự:

-   **Truy vấn trực tiếp vào kho dữ liệu offline (offline warehouse)** thêm hàng trăm mili giây cho mỗi
    lần gọi inference, khiến việc phục vụ thời gian thực là không thể.
-   **Một cache tự chế đặt trước warehouse** giải quyết được độ trễ nhưng lại gây ra
    *training-serving skew* (lệch giữa lúc huấn luyện và lúc phục vụ): các feature được trả về lúc inference dần lệch khỏi những gì
    model đã được huấn luyện, âm thầm làm giảm độ chính xác mỗi khi một phép biến đổi (transform) thay đổi
    ở phía này mà không thay đổi ở phía kia.
-   **Các online store dựa trên đĩa** chạm tới giới hạn thông lượng khi mỗi hành động của user
    phải cập nhật cùng lúc hàng chục feature trên hàng triệu thực thể —
    kiểu I/O gồm nhiều lượt ghi nhỏ đồng thời chính là thứ chúng chậm nhất.
-   **Các store chỉ có một TTL** không xử lý được độ cũ hỗn hợp (mixed staleness): các feature batch được làm mới
    hằng đêm cùng tồn tại với các feature streaming được cập nhật vài giây một lần, và
    một thời hạn duy nhất cho mỗi key không thể biểu diễn cả hai. Tệ hơn, một pipeline thu nạp
    bị lỗi phải khiến các feature của nó *hết hạn* thay vì âm thầm trả về giá trị cũ.

Một online feature store dùng được cần có lượt đọc dưới một mili giây ở tốc độ request,
thông lượng ghi đồng thời cao từ việc thu nạp hỗn hợp batch và streaming,
điều khiển độ tươi độc lập cho từng feature, và khả năng tự dọn dẹp khi một
pipeline phía trên (upstream) bị lỗi — mà không phải dựng một thành phần
hạ tầng chuyên dụng bên cạnh phần còn lại của stack phục vụ model.

## Bạn có thể kỳ vọng gì từ giải pháp Redis (What you can expect from a Redis solution)

Bạn có thể:

-   Phục vụ các feature vector cho các endpoint inference với độ trễ P99 dưới 1 ms
    (99% request có độ trễ từ 1 ms trở xuống) ở mức hàng triệu
    lượt đọc mỗi giây từ một shard duy nhất, và mở rộng theo chiều ngang vượt quá mức đó
    với Redis Cluster.
-   Chạy đồng thời việc thu nạp batch và streaming trên cùng các thực thể
    mà không cần khoá hay cột phiên bản (version column) — Redis đơn luồng trên mỗi shard, nên
    từng lượt ghi field riêng lẻ là nguyên tử (atomic) theo bản chất thiết kế.
-   Áp dụng các đảm bảo độ tươi *khác nhau* cho từng feature trong cùng một
    hash thực thể: vài giây cho tín hiệu thời gian thực, vài giờ cho các tổng hợp batch, với
    TTL theo từng field qua [`HEXPIRE`](https://redis.io/docs/latest/commands/hexpire).
-   Để các feature streaming bị cũ tự hết hạn khi pipeline thu nạp của chúng
    bị lỗi, nhờ đó model nhận được feature bị thiếu thay vì feature âm thầm lỗi thời.
-   Truy xuất feature cho hàng trăm thực thể chỉ trong một lần round trip để chấm điểm theo batch,
    bằng [`HMGET`](https://redis.io/docs/latest/commands/hmget) chạy qua pipeline.
-   Kết nối với [Redis Feature Form](https://redis.io/docs/latest/develop/ai/featureform) —
    tầng materialize / serve của chính Redis — hoặc
    [Feast](https://docs.feast.dev/) chỉ bằng việc thay đổi connection string, nên không cần
    code phục vụ tự viết.
-   Đặt chung online feature store trên cùng Redis instance vốn đang
    xử lý cache, session, hoặc rate limiting trong stack — không cần thêm
    hạ tầng.

## Redis hỗ trợ giải pháp như thế nào (How Redis supports the solution)

Trong thực tế, mỗi thực thể (một user, một tài khoản, một item) là một
[Hash](https://redis.io/docs/latest/develop/data-types/hashes) duy nhất tại một key xác định như
`fs:user:{id}`. Hash chứa mọi feature của thực thể đó, mỗi feature là một field
— các tổng hợp được materialize theo batch nằm cạnh các tín hiệu được cập nhật theo streaming —
nên một lần gọi [`HMGET`](https://redis.io/docs/latest/commands/hmget) trả về bất kỳ tập con nào
model cần chỉ trong một lần round trip. Một
[`EXPIRE`](https://redis.io/docs/latest/commands/expire) ở mức key được căn theo chu kỳ
materialize batch, để toàn bộ thực thể tự dọn dẹp khi pipeline của nó ngừng
làm mới, và [`HEXPIRE`](https://redis.io/docs/latest/commands/hexpire) theo từng field
cho phép mỗi feature streaming mang thời hạn ngắn hơn của riêng nó, độc lập với
phần còn lại của hash.

Redis cung cấp các tính năng sau, khiến nó phù hợp làm online
feature store:

-   [Hashes](https://redis.io/docs/latest/develop/data-types/hashes) gom mọi feature
    của một thực thể dưới một key, nên bước truy xuất đọc được mọi thứ model cần
    chỉ trong một lần round trip mạng với [`HMGET`](https://redis.io/docs/latest/commands/hmget),
    và các hash nhỏ dùng encoding *listpack* để biểu diễn gọn trong bộ nhớ.
-   [`HSET`](https://redis.io/docs/latest/commands/hset) ghi bất kỳ tập con field nào
    một cách nguyên tử, nên các pipeline batch và streaming có thể cập nhật đồng thời các feature
    chồng lấn hoặc rời nhau trên cùng một thực thể mà không cần khoá hay cột
    phiên bản.
-   [`HEXPIRE`](https://redis.io/docs/latest/commands/hexpire) và
    [`HTTL`](https://redis.io/docs/latest/commands/httl) (Redis 7.4+) cung cấp TTL theo từng field,
    nên các feature streaming (độ tươi 5 phút) và feature batch (độ tươi 24
    giờ) có thể nằm trong cùng một hash với thời hạn độc lập — bài toán
    *độ cũ hỗn hợp* trở thành một đảm bảo phía server chỉ bằng một dòng lệnh.
-   [`EXPIRE`](https://redis.io/docs/latest/commands/expire) ở mức key cho phép một
    thực thể biến mất hoàn toàn nếu tiến trình làm mới batch của nó bị lỗi, nên inference thấy
    một thực thể bị thiếu (thứ mà handler của model có thể phát hiện và dùng phương án dự phòng)
    thay vì các giá trị âm thầm lỗi thời.
-   [Pipelining](https://redis.io/docs/latest/develop/using-commands/pipelining) gom
    các lệnh [`HMGET`](https://redis.io/docs/latest/commands/hmget) cho nhiều thực thể vào
    một lần round trip, đây là công cụ cơ bản phù hợp cho chấm điểm theo batch, nơi
    model cần feature của hàng trăm thực thể cùng lúc.
-   Đọc và ghi từ bộ nhớ với độ trễ dưới một mili giây giữ cho feature store không nằm trên
    đường găng (critical path) của inference, nên ngân sách request của model server được dành
    cho model thay vì cho việc truy xuất feature.

## Hệ sinh thái (Ecosystem)

Các thư viện và nền tảng sau dùng Redis làm online feature store:

-   **[Redis Feature Form](https://redis.io/docs/latest/develop/ai/featureform)** là
    nền tảng feature engineering của chính Redis. Nó định nghĩa feature, label và
    feature view trong một file định nghĩa Python, materialize chúng thông qua một
    [provider đã đăng ký](https://redis.io/docs/latest/develop/ai/featureform/register-providers),
    và [phục vụ](https://redis.io/docs/latest/develop/ai/featureform/serve-features)
    chúng từ Redis như một online store độ trễ thấp. Xem
    [quickstart](https://redis.io/docs/latest/develop/ai/featureform/quickstart) để có
    hướng dẫn từ đầu đến cuối.
-   **Python**: [Feast](https://docs.feast.dev/reference/online-stores/redis)
    hỗ trợ Redis như một online store provider hạng nhất — trỏ block
    `online_store` của Feast tới một Redis connection string và backend
    `RedisOnlineStore` sẽ lo việc materialize và phục vụ.
-   **Tính toán (Compute)**: các batch job của [Apache Spark](https://spark.apache.org/) chạy
    việc materialize hằng đêm, ghi vào Redis thông qua các lệnh materialize của Redis Feature Form /
    Feast hoặc trực tiếp bằng connector
    [`spark-redis`](https://github.com/RedisLabs/spark-redis).
-   **Streaming**: [Apache Flink](https://flink.apache.org/) hoặc
    [Kafka Streams](https://kafka.apache.org/documentation/streams/) tính toán các
    feature thời gian thực và `HSET` chúng vào Redis kèm
    [`HEXPIRE`](https://redis.io/docs/latest/commands/hexpire) theo từng field, để mỗi tín hiệu streaming
    mang khung độ tươi riêng của nó.
-   **Hạ tầng (Infrastructure)**: [Kubernetes](https://kubernetes.io/) đặt chung các pod Redis
    cạnh các container phục vụ model, với horizontal-pod autoscaling
    trên các read replica để theo kịp tải inference;
    [Active-Active geo-distribution](https://redis.io/docs/latest/operate/rs/databases/active-active)
    trên Redis Enterprise / Redis Cloud replicate online store giữa các
    region để đọc với độ trễ thấp ở gần mỗi cluster inference.

## Code mẫu để tự xây dựng Redis feature store (Code examples to build your own Redis feature store)

Các hướng dẫn sau trình bày cách xây dựng một online feature store nhỏ dựa trên Redis
cho một model chấm điểm gian lận. Mỗi hướng dẫn có một demo tương tác chạy được,
cho phép bạn nạp hàng loạt các feature batch, chạy một streaming worker
cập nhật các feature thời gian thực với TTL theo từng field, truy xuất bất kỳ tập con feature nào
cho một user dưới 1 ms, và đọc theo batch qua pipeline cho một trăm user.

* [redis-py (Python)](https://redis.io/docs/latest/develop/use-cases/feature-store/redis-py)
* [node-redis (Node.js)](https://redis.io/docs/latest/develop/use-cases/feature-store/nodejs)
* [go-redis (Go)](https://redis.io/docs/latest/develop/use-cases/feature-store/go)
* [Jedis (Java)](https://redis.io/docs/latest/develop/use-cases/feature-store/java-jedis)
* [Lettuce (Java)](https://redis.io/docs/latest/develop/use-cases/feature-store/java-lettuce)
* [redis-rs (Rust)](https://redis.io/docs/latest/develop/use-cases/feature-store/rust)
* [StackExchange.Redis (C#)](https://redis.io/docs/latest/develop/use-cases/feature-store/dotnet)
* [Predis (PHP)](https://redis.io/docs/latest/develop/use-cases/feature-store/php)
* [redis-rb (Ruby)](https://redis.io/docs/latest/develop/use-cases/feature-store/ruby)

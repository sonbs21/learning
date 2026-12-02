# Demo biểu đồ cảm biến cuộn theo thời gian với Redis (Rolling sensor graph demo with Redis)

> Nguồn: <https://redis.io/docs/latest/develop/use-cases/time-series-dashboard/>
> Xây dựng demo biểu đồ cảm biến cuộn theo thời gian (rolling) với dữ liệu time series của Redis

## Khi nào nên dùng Redis time series (When to use Redis time series)

Dùng Redis time series khi bạn cần thu nạp (ingest), truy vấn và lưu giữ dữ liệu số có thứ tự thời gian với tốc độ cao — số đo cảm biến, metric của ứng dụng, dữ liệu telemetry, hoặc giá cả — với độ trễ dưới một mili giây và tự động giảm mẫu (downsampling).

## Vì sao bài toán này khó (Why the problem is hard)

Workload time series đảo ngược tỷ lệ đọc nhiều thường gặp: việc thu nạp có thể lên tới hàng trăm nghìn mẫu (sample) mỗi giây, trong khi việc đọc diễn ra tương đối ít. Các database quan hệ và database document không được thiết kế cho khối lượng ghi này, và sẽ suy giảm hiệu năng dưới tải liên tục.

Nếu không có một cấu trúc chuyên dụng, các team thường mô phỏng time series bằng sorted set hoặc Lua script tự viết. Cách này chạy được ở quy mô nhỏ nhưng thiếu khả năng tổng hợp (aggregation) gốc, downsampling tự động và lưu giữ (retention) theo từng sample — dẫn tới các job dọn dẹp dễ vỡ và chi phí bộ nhớ ngày càng tăng.

Các database time series chuyên dụng như InfluxDB hay TimescaleDB xử lý được việc lưu trữ dữ liệu lạnh (cold archival) ở quy mô petabyte và phân tích theo lô (batch analytics), nhưng lại thêm một hệ thống riêng cần cấp phát, mở rộng và giám sát, trong khi yêu cầu chỉ là độ trễ thời gian thực trên một instance vốn đã có trong stack. ([Redis Streams](https://redis.io/docs/latest/develop/data-types/streams) giải quyết một bài toán khác — log event có thứ tự với cơ chế phân phối theo consumer group, chứ không phải tổng hợp số liệu theo khung thời gian.)

## Bạn có thể kỳ vọng gì từ giải pháp Redis (What you can expect from a Redis solution)

Bạn có thể:

-   Thu nạp telemetry của thiết bị hoặc metric của ứng dụng ở khối lượng cao liên tục mà không cần một pipeline thu nạp riêng.
-   Chạy các truy vấn khoảng (range query) có tổng hợp trên các khung thời gian tuỳ ý cho dashboard và cảnh báo (alerting), với thời gian phản hồi chỉ vài mili giây.
-   Định nghĩa downsampling nhiều tầng (dữ liệu thô → trung bình 1 phút → trung bình 1 giờ), tự động chạy khi dữ liệu đến.
-   Áp đặt chính sách lưu giữ (retention policy) giúp bộ nhớ luôn có giới hạn mà không cần job dọn dẹp thủ công.
-   Truy vấn trên hàng nghìn series theo label để phân tích nguyên nhân gốc (root-cause analysis) và giám sát vận hành.
-   Cung cấp dữ liệu cho các dashboard vận hành thời gian thực mà không cần một backend metric riêng.

## Redis hỗ trợ giải pháp như thế nào (How Redis supports the solution)

Trong thực tế, mỗi metric được lưu dưới dạng một key [time series](https://redis.io/docs/latest/develop/data-types/timeseries) của Redis, có thể kèm label cho các chiều mà bạn muốn truy vấn theo (region, host, loại cảm biến), cùng các quy tắc nén (compaction rule) để ghi các bản tóm tắt đã downsample vào các key đi kèm mỗi khi có sample mới.

Hình động (animation) minh hoạ một cảm biến công suất thêm một sample vào time series mỗi giây, và một dashboard đọc sample mới nhất, các sample trong một khoảng thời gian, và giá trị trung bình theo từng chu kỳ 3 giây. Time series giữ 12 giây dữ liệu sample, tính ngược từ sample mới nhất chứ không phải từ đồng hồ. Redis chỉ xoá một sample cũ khi có sample mới hơn đến. Để giữ cho đơn giản, hình động dùng một time series không có label hay compaction rule, retention chỉ 12 giây, và timestamp bắt đầu gần 0. Một ứng dụng thực tế thường dùng Unix time tính bằng mili giây làm timestamp.

> *(Hình động không có trong bản Markdown gốc; xem trên [trang gốc](https://redis.io/docs/latest/develop/use-cases/time-series-dashboard/).)*

Redis cung cấp các tính năng sau, khiến nó phù hợp cho các workload time series:

-   Cấu trúc dữ liệu [time series](https://redis.io/docs/latest/develop/data-types/timeseries)
    (các lệnh `TS.*`) được thiết kế cho việc thu nạp tốc độ cao liên tục, với độ trễ ghi
    dưới một mili giây.
-   [`TS.RANGE`](https://redis.io/docs/latest/commands/ts.range) và
    [`TS.MRANGE`](https://redis.io/docs/latest/commands/ts.mrange) trả về kết quả đã tổng hợp
    (`avg`, `sum`, `min`, `max`, `count`, `std.p`, `std.s`, `twa`, và các hàm khác) trên
    các khung thời gian tuỳ ý chỉ trong vài mili giây, loại bỏ logic tổng hợp ở phía
    ứng dụng.
-   [`TS.CREATERULE`](https://redis.io/docs/latest/commands/ts.createrule) định nghĩa việc nén từ key nguồn sang key đích
    với một hàm tổng hợp và độ dài bucket, nên downsampling chạy bên trong
    Redis mà không cần pipeline bên ngoài.
-   Tham số `RETENTION` của [`TS.CREATE`](https://redis.io/docs/latest/commands/ts.create) áp đặt
    việc cắt bỏ theo từng sample, tính tương đối so với sample mới nhất, giúp bộ nhớ luôn có giới hạn mà không cần
    dọn dẹp thủ công hay [`EXPIRE`](https://redis.io/docs/latest/commands/expire) ở mức key.
-   Đánh chỉ mục phụ (secondary indexing) dựa trên label cho phép truy vấn xuyên nhiều series
    ([`TS.MRANGE`](https://redis.io/docs/latest/commands/ts.mrange) … `FILTER`) trên hàng nghìn key
    theo bất kỳ chiều nào — region, host, loại cảm biến — chỉ trong một lần gọi.

## Hệ sinh thái (Ecosystem)

Các công cụ và thư viện sau tích hợp với Redis time series:

-   **Grafana**:
    [Redis Data Source plugin](https://grafana.com/grafana/plugins/redis-datasource/)
    cho dashboard time series thời gian thực
-   **Prometheus**: adapter remote read/write cho RedisTimeSeries
-   **Telegraf**: output plugin để stream các metric thu thập được vào Redis
-   **Client library**: các lệnh `TS.*` có sẵn thông qua các Redis client
    library tiêu chuẩn, bao gồm [redis-py](https://redis.readthedocs.io/),
    [Jedis](https://github.com/redis/jedis),
    [ioredis](https://github.com/redis/ioredis), và
    [go-redis](https://github.com/redis/go-redis)
-   **Hạ tầng (Infrastructure)**: [Redis Cloud](https://redis.io/docs/latest/operate/rc) cho các deployment được quản lý (managed),
    có hỗ trợ time series sẵn

## Code mẫu để tự xây dựng Redis time series dashboard (Code examples to build your own Redis time series dashboard)

Các hướng dẫn sau trình bày cách xây dựng một demo biểu đồ cảm biến cuộn theo thời gian dựa trên Redis time series.
Mỗi hướng dẫn có một ví dụ chạy được với ba cảm biến mô phỏng, một biểu đồ cuộn của các số đo
thô, các bản tóm tắt min/max/trung bình theo bucket trên cùng trục thời gian, và một khung
retention ngắn để có thể thấy các sample cũ hết hạn:

* [redis-py (Python)](https://redis.io/docs/latest/develop/use-cases/time-series-dashboard/redis-py)
* [node-redis (Node.js)](https://redis.io/docs/latest/develop/use-cases/time-series-dashboard/nodejs)
* [go-redis (Go)](https://redis.io/docs/latest/develop/use-cases/time-series-dashboard/go)
* [Jedis (Java)](https://redis.io/docs/latest/develop/use-cases/time-series-dashboard/java-jedis)
* [Lettuce (Java)](https://redis.io/docs/latest/develop/use-cases/time-series-dashboard/java-lettuce)
* [NRedisStack (C#)](https://redis.io/docs/latest/develop/use-cases/time-series-dashboard/dotnet)
* [Predis (PHP)](https://redis.io/docs/latest/develop/use-cases/time-series-dashboard/php)
* [redis-rb (Ruby)](https://redis.io/docs/latest/develop/use-cases/time-series-dashboard/ruby)
* [redis-rs (Rust)](https://redis.io/docs/latest/develop/use-cases/time-series-dashboard/rust)

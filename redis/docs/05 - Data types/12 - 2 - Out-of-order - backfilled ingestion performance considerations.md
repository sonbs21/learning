# Các lưu ý về hiệu năng khi nạp dữ liệu không theo thứ tự / nạp bù (Out-of-order / backfilled ingestion performance considerations)

> Nguồn: <https://redis.io/docs/latest/develop/data-types/timeseries/out-of-order_performance_considerations/>
> Các lưu ý về hiệu năng khi nạp dữ liệu không theo thứ tự / nạp bù (backfilled)

Khi một timestamp cũ hơn được chèn vào time series, chunk bộ nhớ tương ứng với khung thời gian của mẫu mới có thể sẽ phải được lấy ra từ bộ nhớ chính (bạn có thể đọc thêm về các chunk này [ở đây](https://redislabs.com/blog/redistimeseries-ga-making-4th-dimension-truly-immersive/)). Khi chunk này là chunk đã nén, nó còn phải được giải mã (decode) trước khi ta có thể chèn/cập nhật vào nó. Đây là các thao tác tốn nhiều bộ nhớ — và trong trường hợp giải mã thì tốn cả tính toán — sẽ ảnh hưởng tới tốc độ nạp dữ liệu (ingestion rate) tổng thể có thể đạt được.


Hiệu năng nạp dữ liệu rất quan trọng với chúng tôi, điều này thúc đẩy chúng tôi đánh giá và minh bạch về tác động của tỷ lệ dữ liệu không theo thứ tự/nạp bù lên TSDB (time series database) hiệu năng cao tổng thể của chúng tôi.


Để làm vậy, chúng tôi đã tạo một client benchmark bằng Go cho phép kiểm soát các yếu tố then chốt quyết định hiệu năng tổng thể của hệ thống, như tỷ lệ dữ liệu không theo thứ tự, việc nén series, số client đồng thời được dùng, và pipelining lệnh. Để biết chi tiết đầy đủ về cấu hình và tham số của benchmark driver, vui lòng xem [link GitHub này](https://github.com/RedisTimeSeries/redistimeseries-ooo-benchmark).


Hơn nữa, mọi biến thể benchmark đều được chạy trên các instance Amazon Web Services, được cấp phát thông qua hạ tầng kiểm thử benchmark của chúng tôi. Cả client benchmark lẫn các server database đều chạy trên các instance c5.9xlarge riêng biệt. Các bài kiểm thử được thực thi trên cấu hình một shard, với RedisTimeSeries phiên bản 1.4.


Dưới đây bạn có thể thấy mối tương quan giữa số ops/sec (thao tác/giây) có thể đạt được và tỷ lệ dữ liệu không theo thứ tự cho cả chunk nén và chunk không nén.


## Phân tích tác động của dữ liệu không theo thứ tự/nạp bù với chunk nén (Compressed chunks out-of-order/backfilled impact analysis)

Với chunk nén, vì chỉ một điểm dữ liệu không theo thứ tự cũng kéo theo việc giải nén toàn bộ chunk từ dạng double delta, bạn nên dự kiến chi phí cao hơn cho các thao tác ghi không theo thứ tự.

Theo kinh nghiệm chung, để tăng hiệu năng ghi không theo thứ tự với chunk nén, hãy giảm kích thước chunk nhiều nhất có thể. Chunk nhỏ hơn đồng nghĩa với ít tính toán hơn khi giải nén double-delta và do đó tác động tổng thể ít hơn, với nhược điểm là tỷ lệ nén thấp hơn.

Các biểu đồ và bảng bên dưới cho thấy những điểm chính sau:

- Nếu database nhận 1% mẫu không theo thứ tự với kích thước chunk mặc định hiện tại tính bằng byte (4096), tác động tổng thể lên tốc độ nạp sẽ là 10%.

- Ở tỷ lệ không theo thứ tự cao hơn, như 5%, 10%, hoặc thậm chí 25%, tác động tổng thể sẽ là giảm từ 35% tới 75% ops/sec. Ở mức tỷ lệ không theo thứ tự này, bạn thực sự nên cân nhắc giảm kích thước chunk.

- Chúng tôi đã quan sát mức giảm tối đa 95% số ops/sec có thể đạt được ngay cả ở mức nạp 99% không theo thứ tự. (Một lần nữa, giảm kích thước chunk có thể cắt giảm một nửa tác động này.)

![compressed-overall-ops-sec-vs-out-of-order-percentage](https://redis.io/docs/latest/images/timeseries/compressed-overall-ops-sec-vs-out-of-order-percentage.webp)

![compressed-overall-p50-lat-vs-out-of-order-percentage](https://redis.io/docs/latest/images/timeseries/compressed-overall-p50-lat-vs-out-of-order-percentage.webp)

![compressed-out-of-order-overhead-table](https://redis.io/docs/latest/images/timeseries/compressed-out-of-order-overhead-table.webp)

## Phân tích tác động của dữ liệu không theo thứ tự/nạp bù với chunk không nén (Uncompressed chunks out-of-order/backfilled impact analysis)

Như có thể thấy trên các biểu đồ và bảng bên dưới, kích thước chunk không ảnh hưởng tới tác động tổng thể của dữ liệu không theo thứ tự lên việc nạp (nghĩa là nếu tôi có kích thước chunk 256 byte và kích thước chunk 4096 byte, tác động dự kiến của việc nạp không theo thứ tự là như nhau — đúng như mong đợi).
Ngoài ra, ta có thể rút ra các điểm chính sau:

- Nếu database nhận 1% mẫu không theo thứ tự, tác động tổng thể lên tốc độ nạp sẽ thấp hoặc thậm chí không đo được.

- Ở tỷ lệ không theo thứ tự cao hơn, như 5%, 10%, hoặc thậm chí 25%, tác động tổng thể sẽ là giảm từ 5% tới 19% ops/sec.

- Chúng tôi đã quan sát mức giảm tối đa 45% số ops/sec có thể đạt được, ngay cả ở mức nạp 99% không theo thứ tự.

![uncompressed-overall-ops-sec-vs-out-of-order-percentage](https://redis.io/docs/latest/images/timeseries/uncompressed-overall-ops-sec-vs-out-of-order-percentage.webp)

![uncompressed-overall-p50-lat-vs-out-of-order-percentage](https://redis.io/docs/latest/images/timeseries/uncompressed-overall-p50-lat-vs-out-of-order-percentage.webp)

![uncompressed-out-of-order-overhead-table](https://redis.io/docs/latest/images/timeseries/uncompressed-out-of-order-overhead-table.webp)

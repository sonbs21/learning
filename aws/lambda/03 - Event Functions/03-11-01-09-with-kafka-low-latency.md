# Low latency processing for Kafka event sources

> Nguồn: **AWS Lambda Developer Guide — Low latency processing for Kafka event sources**
> <https://docs.aws.amazon.com/lambda/latest/dg/with-kafka-low-latency.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Bật xử lý độ trễ thấp](#1-bật-xử-lý-độ-trễ-thấp)
2. [Tinh chỉnh Kafka ESM độ trễ thấp](#2-tinh-chỉnh-kafka-esm-độ-trễ-thấp)
   - [2.1. Cấu hình provisioned mode](#21-cấu-hình-provisioned-mode)
   - [2.2. Các điểm cần cân nhắc khác](#22-các-điểm-cần-cân-nhắc-khác)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

AWS Lambda hỗ trợ sẵn việc xử lý event độ trễ thấp cho các ứng dụng cần độ trễ đầu-cuối ổn định dưới 100 mili giây. Trang này cung cấp chi tiết cấu hình và khuyến nghị để có các luồng xử lý độ trễ thấp.

## 1. Bật xử lý độ trễ thấp

**📘 Theo docs AWS**

Để bật xử lý độ trễ thấp trên một Kafka event source mapping, cần cấu hình cơ bản sau:

- Bật provisioned mode. Để biết thêm thông tin, xem [Provisioned mode](03-11-01-03-kafka-scaling-modes.md).
- Đặt tham số `MaximumBatchingWindowInSeconds` của event source mapping là 0. Để biết thêm thông tin, xem [Batching behavior](03-08-03-00-invocation-eventsourcemapping.md).

## 2. Tinh chỉnh Kafka ESM độ trễ thấp

**📘 Theo docs AWS**

Cân nhắc các khuyến nghị sau để tối ưu Kafka event source mapping cho độ trễ thấp:

### 2.1. Cấu hình provisioned mode

**📘 Theo docs AWS**

Ở provisioned mode cho Kafka event source mapping, bạn có thể tinh chỉnh throughput của event source mapping bằng cách cấu hình số lượng tối thiểu và tối đa của các tài nguyên gọi là **event poller**. Một event poller (hoặc **poller**) là một tài nguyên tính toán làm nền cho event source mapping ở provisioned mode, và cấp tối đa 5 MB/s throughput. Mỗi event poller hỗ trợ tối đa 5 Lambda invocation đồng thời.

Để xác định cấu hình poller tối ưu cho ứng dụng, hãy xét tốc độ nạp dữ liệu cao điểm và yêu cầu xử lý của bạn. Hãy xem một ví dụ đơn giản:

Với batch size 20 record và thời gian chạy trung bình của Event Function đích là 50ms, mỗi poller xử lý được 2.000 record mỗi giây, trong giới hạn 5 MB/s. Con số này được tính là: (20 record × 1000ms/50ms) × 5 Lambda invocation đồng thời. Do đó, nếu tốc độ nạp cao điểm bạn mong muốn là 20.000 record mỗi giây, bạn cần ít nhất 10 event poller.

> **Lưu ý**
>
> Chúng tôi khuyến nghị cấp thêm event poller làm vùng đệm để tránh thường xuyên hoạt động ở công suất tối đa.

Provisioned mode tự động scale event poller theo kiểu traffic, trong khoảng số **event poller** tối thiểu và tối đa đã cấu hình. Việc này có thể kích hoạt rebalance và do đó gây thêm độ trễ. Bạn có thể tắt auto-scaling bằng cách cấu hình cùng một giá trị cho số **event poller** tối thiểu và tối đa.

### 2.2. Các điểm cần cân nhắc khác

**📘 Theo docs AWS**

Một số điểm cần cân nhắc khác gồm:

- Cold start khi gọi Lambda function đích có thể làm tăng độ trễ đầu-cuối. Để giảm rủi ro này, cân nhắc bật [provisioned concurrency](03-09-02-provisioned-concurrency.md) hoặc [SnapStart](03-13-00-snapstart.md) trên function đích của event source mapping. Ngoài ra, hãy tối ưu mức memory cấp cho function để đảm bảo việc thực thi ổn định và tối ưu.
- Khi `MaximumBatchingWindowInSeconds` được đặt là 0, Lambda xử lý ngay mọi record có sẵn mà không chờ lấp đầy batch size. Ví dụ, nếu batch size là 1.000 record nhưng chỉ có 100 record, Lambda xử lý ngay 100 record đó thay vì chờ gom đủ 1.000 record.

> **Quan trọng**
>
> Cấu hình tối ưu cho xử lý độ trễ thấp khác nhau đáng kể tùy workload cụ thể của bạn. Chúng tôi đặc biệt khuyến nghị thử nghiệm các cấu hình khác nhau với workload thực tế để xác định cài đặt tốt nhất cho trường hợp của bạn.

**💡 Giải thích thêm**

Phép tính trong ví dụ, tách từng bước:

| Bước | Kết quả |
| --- | --- |
| Một invocation mất 50ms, nên mỗi giây chạy được 1000 / 50 | 20 lần |
| Mỗi lần xử lý 20 record: 20 × 20 | 400 record/giây |
| Một poller chạy 5 invocation đồng thời: 400 × 5 | 2.000 record/giây |
| Cần 20.000 record/giây: 20.000 / 2.000 | 10 poller |

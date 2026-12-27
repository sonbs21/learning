# Predictive scaling for Amazon EC2 Auto Scaling

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Predictive scaling for Amazon EC2 Auto Scaling**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/ec2-auto-scaling-predictive-scaling.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Thuật ngữ *predictive scaling*, *forecast*, *dynamic scaling*, *scheduled scaling* giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [08-00-scale-your-group.md](08-00-scale-your-group.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Các trang con](#1-các-trang-con)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Predictive scaling hoạt động bằng cách phân tích dữ liệu tải trong quá khứ để phát hiện các mẫu theo ngày hoặc theo tuần của luồng traffic. Nó dùng thông tin này để dự báo (forecast) nhu cầu capacity trong tương lai, để Amazon EC2 Auto Scaling có thể chủ động tăng capacity của Auto Scaling group cho khớp với tải được dự đoán.

Predictive scaling rất phù hợp với các tình huống bạn có:

- Traffic có chu kỳ, như dùng nhiều tài nguyên trong giờ làm việc thông thường và dùng ít tài nguyên vào buổi tối và cuối tuần
- Các mẫu workload bật-tắt lặp lại, như batch processing, testing, hoặc phân tích dữ liệu định kỳ
- Ứng dụng mất nhiều thời gian để khởi tạo, gây ảnh hưởng độ trễ đáng kể tới hiệu năng ứng dụng trong các sự kiện scale-out

Nói chung, nếu bạn có các mẫu tăng traffic đều đặn và ứng dụng mất nhiều thời gian khởi tạo, bạn nên cân nhắc dùng predictive scaling. Predictive scaling có thể giúp bạn scale nhanh hơn bằng cách launch capacity trước khi tải được dự báo tới, so với chỉ dùng dynamic scaling, vốn có bản chất phản ứng. Predictive scaling cũng có thể giúp bạn tiết kiệm tiền trên hóa đơn EC2 bằng cách giúp bạn tránh phải over-provision capacity.

Ví dụ, xét một ứng dụng dùng nhiều trong giờ làm việc và dùng ít vào ban đêm. Vào đầu mỗi ngày làm việc, predictive scaling có thể thêm capacity trước đợt traffic đầu tiên đổ vào. Điều này giúp ứng dụng duy trì tính khả dụng cao và hiệu năng khi chuyển từ giai đoạn sử dụng thấp sang giai đoạn sử dụng cao. Bạn không phải chờ dynamic scaling phản ứng với traffic thay đổi. Bạn cũng không phải mất thời gian xem xét mẫu tải của ứng dụng và cố gắng lên lịch đúng lượng capacity bằng scheduled scaling.

**💡 Giải thích thêm**

| | Dynamic scaling | Scheduled scaling | Predictive scaling |
|---|---|---|---|
| Khi nào thêm capacity | **Sau** khi tải thay đổi (phản ứng) | Theo lịch bạn tự đặt | **Trước** tải được dự báo |
| Ai xác định mẫu tải | — | Bạn tự xem xét | Tự phân tích dữ liệu quá khứ |

Ba dấu hiệu phù hợp với predictive scaling theo trang: traffic có chu kỳ, workload bật-tắt lặp lại, ứng dụng khởi tạo lâu.

---

## 1. Các trang con

- [08-07-01 — How predictive scaling works](08-07-01-predictive-scaling-policy-overview.md)
- [08-07-02 — Create a predictive scaling policy](08-07-02-predictive-scaling-create-policy.md)
- [08-07-03 — Evaluate your predictive scaling policies](08-07-03-00-predictive-scaling-graphs.md)
- [08-07-04 — Override the forecast](08-07-04-predictive-scaling-overriding-forecast-capacity.md)
- [08-07-05 — Use custom metrics](08-07-05-00-predictive-scaling-customized-metric-specification.md)

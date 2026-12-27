# Multipath resilience metrics and dimensions

> Nguồn: **Amazon VPC Peering Guide — Multipath resilience metrics and dimensions**
> <https://docs.aws.amazon.com/vpc/latest/peering/multipath-resilience-metrics-peering.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Các metric sau có cho những VPC peering connection đã bật multipath resilience. Để biết thêm về cách bật multipath resilience, xem [Enable multipath resilience for a VPC peering connection](03-06-00-enable-multipath-resilience-peering.md). Cột mô tả gồm [đơn vị](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/cloudwatch_concepts.html#Unit) và [statistic](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/Statistics-definitions.html) của từng metric.

Amazon VPC publish các metric này trong namespace `AWS/EC2`. Mỗi metric báo cáo lưu lượng theo một chiều giữa Region này và Region peer. Metric `MultipathResilienceSLANonCompliantSecondsToPeer` giúp bạn theo dõi việc phân phối packet so với service level agreement (SLA). Để biết thêm về SLA, xem [Multipath Resilience SLA](https://aws.amazon.com/vpc/features/vpc-multipath-resilience/sla) trên website của AWS.

Bảng sau liệt kê các metric của multipath resilience và mô tả của chúng.

| Metric | Mô tả |
| --- | --- |
| MultipathResiliencePacketsSentToPeer | Số packet mà multipath resilience nhận được ở Region này để gửi tới Region peer.<br />Đơn vị: Count<br />Statistics: Statistic hữu ích nhất là `Sum`. |
| MultipathResiliencePacketsReceivedByPeer | Số packet mà Region peer nhận được từ Region này.<br />Đơn vị: Count<br />Statistics: Statistic hữu ích nhất là `Sum`. |
| MultipathResilienceAvailabilityToPeer | Tỷ lệ phần trăm số packet gửi tới Region peer trong khoảng một phút mà multipath resilience đo được là đã tới nơi. Giá trị được tính từ tổng số packet đã gửi và đã nhận trong phút đó. Giá trị 100 nghĩa là multipath resilience không đo thấy packet nào bị mất trong phút đó. Những phút có quá ít lưu lượng để đo luôn hiển thị 100, còn những phút không có lưu lượng thì không hiển thị giá trị.<br />Đơn vị: Percent<br />Statistics: Statistic hữu ích nhất là `Minimum`. |
| MultipathResilienceSLANonCompliantSecondsToPeer | Số giây mà việc phân phối packet của bạn từ Region này tới Region peer thấp hơn ngưỡng SLA.<br />Đơn vị: Count<br />Statistics: Statistic hữu ích nhất là `Sum`. |

Để lọc dữ liệu metric, dùng tổ hợp các dimension sau.

| Dimension | Mô tả |
| --- | --- |
| ConnectionId | Lọc dữ liệu metric theo ID của VPC peering connection. |
| SourceRegion | Lọc dữ liệu metric theo Region nguồn. |
| DestinationRegion | Lọc dữ liệu metric theo Region đích. |

**💡 Giải thích thêm**

- Giá trị availability bằng 100 không phải lúc nào cũng nghĩa là "đã đo và tốt": những phút quá ít lưu lượng cũng hiển thị 100.

# Advanced predictive scaling policy using custom metrics

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Advanced predictive scaling policy using custom metrics**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/predictive-scaling-customized-metric-specification.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *Load metric*, *scaling metric*, *aggregate*, *metric math*, tên API và permission giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [08-07-00-ec2-auto-scaling-predictive-scaling.md](08-07-00-ec2-auto-scaling-predictive-scaling.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Best practice](#1-best-practice)
2. [Điều kiện tiên quyết](#2-điều-kiện-tiên-quyết)
3. [Giới hạn](#3-giới-hạn)
4. [Các trang con](#4-các-trang-con)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Trong predictive scaling policy, bạn có thể dùng predefined metric hoặc custom metric. Custom metric hữu ích khi các predefined metric (CPU, network I/O và Application Load Balancer request count) không mô tả đủ tải của ứng dụng.

Khi tạo predictive scaling policy với custom metric, bạn có thể chỉ định các CloudWatch metric khác do AWS cung cấp, hoặc chỉ định metric do bạn tự định nghĩa và publish. Bạn cũng có thể dùng metric math để tổng hợp và biến đổi metric hiện có thành một time series mới mà AWS không tự động theo dõi. Khi bạn kết hợp các giá trị trong dữ liệu, ví dụ bằng cách tính tổng hoặc trung bình mới, việc đó gọi là *aggregating* (tổng hợp). Dữ liệu kết quả gọi là *aggregate*.

Phần sau chứa các best practice và ví dụ về cách xây dựng cấu trúc JSON cho policy.

---

## 1. Best practice

**📘 Theo docs AWS**

Các best practice sau có thể giúp bạn dùng custom metric hiệu quả hơn:

- Với load metric specification, metric hữu ích nhất là metric thể hiện tải trên **toàn bộ** Auto Scaling group, bất kể capacity của group.
- Với scaling metric specification, metric hữu ích nhất để scale theo là metric throughput hoặc utilization trung bình **trên mỗi instance**.
- Scaling metric phải tỉ lệ nghịch với capacity. Tức là, nếu số instance trong Auto Scaling group tăng, scaling metric nên giảm theo gần cùng tỉ lệ. Để đảm bảo predictive scaling hoạt động như mong đợi, load metric và scaling metric cũng phải tương quan mạnh với nhau.
- Target utilization phải khớp với loại scaling metric. Với cấu hình policy dùng CPU utilization, đây là phần trăm mục tiêu. Với cấu hình policy dùng throughput, như số request hoặc message, đây là số request hoặc message mục tiêu trên mỗi instance trong một khoảng một phút bất kỳ.
- Nếu không làm theo các khuyến nghị này, giá trị tương lai được dự báo của time series có thể sẽ không chính xác. Để xác thực dữ liệu đúng, bạn có thể xem các giá trị dự báo trên Amazon EC2 Auto Scaling console. Hoặc, sau khi tạo predictive scaling policy, kiểm tra các object `LoadForecast` và `CapacityForecast` trả về từ lời gọi API [GetPredictiveScalingForecast](https://docs.aws.amazon.com/autoscaling/ec2/APIReference/API_GetPredictiveScalingForecast.html).
- AWS **rất khuyến nghị** bạn cấu hình predictive scaling ở chế độ forecast only để có thể đánh giá dự báo trước khi predictive scaling bắt đầu chủ động scale capacity.

**💡 Giải thích thêm**

| Metric | Nên là | Ví dụ loại giá trị |
|---|---|---|
| Load metric | Tải của **cả group**, không phụ thuộc capacity | Tổng |
| Scaling metric | Trung bình **mỗi instance**, tỉ lệ nghịch với capacity | Utilization, throughput |
| Target utilization | Cùng đơn vị với scaling metric | % CPU, hoặc số request/message mỗi instance mỗi phút |

Load metric và scaling metric phải tương quan mạnh. Kiểm tra bằng console hoặc `GetPredictiveScalingForecast`, và bắt đầu ở forecast only.

---

## 2. Điều kiện tiên quyết

**📘 Theo docs AWS**

Để thêm custom metric vào predictive scaling policy, bạn phải có permission `cloudwatch:GetMetricData`.

Để chỉ định metric của riêng bạn thay vì metric AWS cung cấp, trước tiên bạn phải publish metric lên CloudWatch. Để biết thêm, xem [Publishing custom metrics](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/publishingMetrics.html) trong *Amazon CloudWatch User Guide*.

Nếu bạn publish metric của riêng mình, hãy đảm bảo publish data point với tần suất tối thiểu năm phút. Amazon EC2 Auto Scaling lấy data point từ CloudWatch dựa trên độ dài period nó cần. Ví dụ, load metric specification dùng metric theo giờ để đo tải của ứng dụng. CloudWatch dùng dữ liệu metric bạn đã publish để cung cấp một giá trị dữ liệu duy nhất cho bất kỳ khoảng một giờ nào, bằng cách tổng hợp mọi data point có timestamp nằm trong mỗi khoảng một giờ.

**💡 Giải thích thêm**

- Permission: `cloudwatch:GetMetricData`.
- Metric tự publish: ít nhất mỗi 5 phút một data point; CloudWatch gộp các data point trong mỗi giờ thành một giá trị cho load metric.

---

## 3. Giới hạn

**📘 Theo docs AWS**

- Bạn có thể query data point của tối đa 10 metric trong một metric specification.
- Với mục đích của giới hạn này, một expression được tính là một metric.

---

## 4. Các trang con

- [08-07-05-01 — Constructing the JSON for custom metrics](08-07-05-01-00-construct-json-custom-metrics.md)
- [08-07-05-02 — Considerations for custom metrics in a predictive scaling policy](08-07-05-02-custom-metrics-troubleshooting.md)

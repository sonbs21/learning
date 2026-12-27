# Monitor CloudWatch metrics for your Auto Scaling groups and instances

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Monitor CloudWatch metrics for your Auto Scaling groups and instances**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/ec2-auto-scaling-cloudwatch-monitoring.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *Metric*, *data point*, *namespace* và tên namespace giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [10-00-as-monitoring-features.md](10-00-as-monitoring-features.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Các trang con](#1-các-trang-con)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

*Metric* là khái niệm nền tảng trong Amazon CloudWatch. Một metric đại diện cho một tập data point được sắp theo thời gian và được publish lên CloudWatch. Hãy coi metric như một biến cần giám sát, còn các data point là giá trị của biến đó theo thời gian. Bạn có thể dùng các metric này để xác minh hệ thống của mình đang hoạt động như mong đợi.

Các metric của Amazon EC2 Auto Scaling thu thập thông tin về Auto Scaling group nằm trong namespace `AWS/AutoScaling`. Các metric của Amazon EC2 instance thu thập dữ liệu CPU và các dữ liệu sử dụng khác từ các instance Auto Scaling nằm trong namespace `AWS/EC2`.

Amazon EC2 Auto Scaling console hiển thị một loạt biểu đồ cho group metric và cho instance metric đã aggregate của group. Tùy nhu cầu, bạn có thể thích truy cập dữ liệu về Auto Scaling group và instance từ Amazon CloudWatch thay vì từ Amazon EC2 Auto Scaling console.

Để biết thêm thông tin, xem [Amazon CloudWatch User Guide](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/).

**💡 Giải thích thêm**

| Namespace | Chứa gì |
|---|---|
| `AWS/AutoScaling` | Metric về Auto Scaling group (do Amazon EC2 Auto Scaling publish) |
| `AWS/EC2` | Metric của instance: CPU và các dữ liệu sử dụng khác |

---

## 1. Các trang con

- [10-03-01 — View monitoring graphs in the Amazon EC2 Auto Scaling console](10-03-01-viewing-monitoring-graphs.md)
- [10-03-02 — Amazon CloudWatch metrics for Amazon EC2 Auto Scaling](10-03-02-ec2-auto-scaling-metrics.md)
- [10-03-03 — Configure monitoring for Auto Scaling instances](10-03-03-enable-as-instance-metrics.md)

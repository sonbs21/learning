# Health checks for instances in an Auto Scaling group

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Health checks for instances in an Auto Scaling group**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/ec2-auto-scaling-health-checks.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *Health check*, *health status* (`Healthy`/`Unhealthy`), *grace period*, *status check* giữ nguyên.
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

Amazon EC2 Auto Scaling liên tục theo dõi health status của các instance trong Auto Scaling group để duy trì desired capacity.

Mọi instance trong Auto Scaling group bắt đầu với status `Healthy`. Instance được giả định là healthy trừ khi Amazon EC2 Auto Scaling nhận được thông báo rằng chúng unhealthy. Nó có thể nhận thông báo từ nhiều nguồn khi một instance trở nên unhealthy và phải được thay. Các nguồn này gồm:

- Amazon EC2
- Elastic Load Balancing
- VPC Lattice
- Amazon EBS
- Custom health check do bạn định nghĩa

Khi Amazon EC2 Auto Scaling xác định một instance `InService` unhealthy, nó thay bằng một instance mới để duy trì desired capacity của group. Instance mới launch bằng thiết lập hiện tại của Auto Scaling group và launch template hoặc launch configuration gắn với nó.

Sơ đồ luồng sau minh họa quá trình launch một instance mới trong Auto Scaling group. Nó bắt đầu bằng việc launch instance. Nếu launch thành công, instance được thêm vào Auto Scaling group. Sau đó, Amazon EC2 Auto Scaling thực hiện health check trên instance bằng các Amazon EC2 status check có sẵn, và sau một grace period, mọi health check tùy chọn bạn đã bật cho group. Các health check này tiếp tục chạy định kỳ. Nếu bất kỳ health check nào thất bại, instance bị thay.

![Sơ đồ tổng quát cho thấy khi nào health check bắt đầu.](https://docs.aws.amazon.com/autoscaling/ec2/userguide/images/how-health-checks-work.png)

Instance unhealthy cũng có thể xảy ra khi một instance bị terminate bất ngờ, như do Spot Instance interruption hoặc người dùng terminate thủ công. Một lần nữa, Amazon EC2 Auto Scaling sẽ tự động launch instance thay thế trong các trường hợp này để duy trì desired capacity.

**💡 Giải thích thêm**

```
launch → thêm vào group (Healthy) → EC2 status check (ngay)
       → hết grace period → health check tùy chọn (ELB, VPC Lattice, EBS, custom)
       → chạy định kỳ → bất kỳ cái nào fail → Unhealthy → thay instance mới
```

---

## 1. Các trang con

- [10-01-01 — About health checks](10-01-01-health-checks-overview.md)
- [10-01-02 — Set the health check grace period](10-01-02-health-check-grace-period.md)
- [10-01-03-00 — Monitor for impaired Amazon EBS volumes](10-01-03-00-monitor-and-replace-instances-with-impaired-ebs-volumes.md)
- [10-01-04 — Set up a custom health check](10-01-04-set-up-a-custom-health-check.md)
- [10-01-05 — View the reason for health check failures](10-01-05-replace-unhealthy-instance.md)
- [10-01-06 — Use application status checks](10-01-06-use-application-status-checks-auto-scaling-group.md)
- [10-01-07 — Troubleshoot unhealthy instances](10-01-07-ts-as-healthchecks.md)

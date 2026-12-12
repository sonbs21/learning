# Suspend and resume Amazon EC2 Auto Scaling processes

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Suspend and resume Amazon EC2 Auto Scaling processes**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/as-suspend-resume-processes.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên process (`Launch`, `Terminate`, `AZRebalance`…), *suspend/resume*, tên thiết lập trên console và lệnh CLI giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [08-00-scale-your-group.md](08-00-scale-your-group.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Các loại process](#1-các-loại-process)
2. [Các trang con](#2-các-trang-con)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Chủ đề này mô tả cách suspend rồi resume một hoặc nhiều process của Auto Scaling group để tạm thời tắt một số thao tác.

Suspend process có thể hữu ích khi bạn cần điều tra hoặc xử lý sự cố mà không bị scaling policy hay scheduled action can thiệp. Nó cũng giúp ngăn Amazon EC2 Auto Scaling đánh dấu instance unhealthy và thay thế chúng trong khi bạn đang thay đổi Auto Scaling group.

> **Lưu ý**
> Ngoài các lần suspend do bạn khởi động, Amazon EC2 Auto Scaling cũng có thể suspend process của các Auto Scaling group liên tục launch instance thất bại. Việc này gọi là *administrative suspension*. Administrative suspension thường áp dụng nhất cho các Auto Scaling group đã cố launch instance hơn 24 giờ nhưng không launch thành công instance nào. Bạn có thể resume các process bị Amazon EC2 Auto Scaling suspend vì lý do quản trị.

**💡 Giải thích thêm**

| Ai suspend | Khi nào |
|---|---|
| Bạn | Điều tra/xử lý sự cố; tránh bị đánh dấu unhealthy và thay thế khi đang sửa group |
| Amazon EC2 Auto Scaling (*administrative suspension*) | Group cố launch > 24 giờ mà không launch được instance nào — bạn resume được |

---

## 1. Các loại process

**📘 Theo docs AWS**

Tính năng suspend-resume hỗ trợ các process sau:

- `Launch` – Thêm instance vào Auto Scaling group khi group scale out, hoặc khi Amazon EC2 Auto Scaling chọn launch instance vì lý do khác, như khi thêm instance vào warm pool.
- `Terminate` – Gỡ instance khỏi Auto Scaling group khi group scale in, hoặc khi Amazon EC2 Auto Scaling chọn terminate instance vì lý do khác, như khi một instance bị terminate do vượt maximum lifetime duration hoặc không qua health check.
- `AddToLoadBalancer` – Thêm instance vào target group của load balancer hoặc Classic Load Balancer được attach khi chúng được launch. Để biết thêm, xem [Use Elastic Load Balancing to distribute incoming application traffic in your Auto Scaling group](../11%20-%20Work%20with%20other%20services/11-06-00-autoscaling-load-balancer.md).
- `AlarmNotification` – Nhận thông báo từ các CloudWatch alarm gắn với dynamic scaling policy. Để biết thêm, xem [Dynamic scaling for Amazon EC2 Auto Scaling](08-06-00-as-scale-based-on-demand.md).
- `AZRebalance` – Cân bằng số EC2 instance trong group đều qua mọi Availability Zone chỉ định khi group mất cân bằng, ví dụ khi một Availability Zone trước đó không khả dụng trở lại trạng thái khỏe mạnh. Để biết thêm, xem [Rebalancing activities](../01%20-%20What%20is%20Amazon%20EC2%20Auto%20Scaling/01-01-auto-scaling-benefits.md#32-các-hoạt-động-rebalancing).
- `HealthCheck` – Kiểm tra health của instance và đánh dấu instance unhealthy nếu Amazon EC2 hoặc Elastic Load Balancing báo cho Amazon EC2 Auto Scaling rằng instance unhealthy. Process này có thể ghi đè health status của instance mà bạn đặt thủ công. Để biết thêm, xem [Health checks for instances in an Auto Scaling group](../10%20-%20Monitor/10-01-00-ec2-auto-scaling-health-checks.md).
- `InstanceRefresh` – Terminate và thay thế instance bằng tính năng instance refresh. Để biết thêm, xem [Use an instance refresh to update instances in an Auto Scaling group](../09%20-%20Replace%20your%20instances/09-01-00-asg-instance-refresh.md).
- `ReplaceUnhealthy` – Terminate các instance bị đánh dấu unhealthy rồi tạo instance mới thay thế. Để biết thêm, xem [Health checks for instances in an Auto Scaling group](../10%20-%20Monitor/10-01-00-ec2-auto-scaling-health-checks.md).
- `ScheduledActions` – Thực hiện các scheduled scaling action bạn tạo, hoặc được tạo cho bạn khi bạn tạo AWS Auto Scaling scaling plan và bật predictive scaling. Để biết thêm, xem [Scheduled scaling for Amazon EC2 Auto Scaling](08-05-00-ec2-auto-scaling-scheduled-scaling.md).

**💡 Giải thích thêm**

| Process | Làm gì |
|---|---|
| `Launch` | Thêm instance (scale out, warm pool…) |
| `Terminate` | Gỡ instance (scale in, max lifetime, health check…) |
| `AddToLoadBalancer` | Đăng ký instance mới launch vào load balancer |
| `AlarmNotification` | Nhận alarm của dynamic scaling policy |
| `AZRebalance` | Cân bằng lại instance giữa các AZ |
| `HealthCheck` | Đánh dấu unhealthy theo EC2/ELB |
| `InstanceRefresh` | Thay instance qua instance refresh |
| `ReplaceUnhealthy` | Terminate instance unhealthy rồi launch thay thế |
| `ScheduledActions` | Chạy scheduled action |

---

## 2. Các trang con

- [08-09-01 — Considerations for suspending processes](08-09-01-suspend-resume-considerations.md)
- [08-09-02 — Suspend processes](08-09-02-suspend-processes.md)
- [08-09-03 — Resume processes](08-09-03-resume-processes.md)
- [08-09-04 — How suspended processes affect other processes](08-09-04-understand-how-suspending-processes-affects-other-processes.md)

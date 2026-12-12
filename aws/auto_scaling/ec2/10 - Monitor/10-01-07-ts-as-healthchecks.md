# Troubleshoot unhealthy instances in Amazon EC2 Auto Scaling

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Troubleshoot unhealthy instances in Amazon EC2 Auto Scaling**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/ts-as-healthchecks.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Thông báo lỗi (tiêu đề các mục), tên status check, metric, API và tính năng giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [10-01-00-ec2-auto-scaling-health-checks.md](10-01-00-ec2-auto-scaling-health-checks.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [An instance was taken out of service in response to an EC2 instance status check failure](#1-an-instance-was-taken-out-of-service-in-response-to-an-ec2-instance-status-check-failure)
2. [An instance was taken out of service in response to an EC2 health check that indicated it had been terminated or stopped](#2-an-instance-was-taken-out-of-service-in-response-to-an-ec2-health-check-that-indicated-it-had-been-terminated-or-stopped)
3. [An instance was taken out of service in response to an ELB system health check failure](#3-an-instance-was-taken-out-of-service-in-response-to-an-elb-system-health-check-failure)
4. [Tài liệu bổ sung](#4-tài-liệu-bổ-sung)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Sau đây là các thông báo lỗi do Amazon EC2 Auto Scaling trả về, các nguyên nhân có thể, và các bước bạn có thể làm để giải quyết.

Để lấy thông báo lỗi, xem [View the reason for health check failures](10-01-05-replace-unhealthy-instance.md).

**💡 Giải thích thêm**

| Thông báo lỗi (cột **Cause**) | Mục |
|---|---|
| `... in response to an EC2 instance status check failure` | [1](#1-an-instance-was-taken-out-of-service-in-response-to-an-ec2-instance-status-check-failure) |
| `... in response to an EC2 health check that indicated it had been terminated or stopped` | [2](#2-an-instance-was-taken-out-of-service-in-response-to-an-ec2-health-check-that-indicated-it-had-been-terminated-or-stopped) |
| `... in response to an ELB system health check failure` | [3](#3-an-instance-was-taken-out-of-service-in-response-to-an-elb-system-health-check-failure) |

---

## 1. An instance was taken out of service in response to an EC2 instance status check failure

**📘 Theo docs AWS**

**Vấn đề**: Các instance Auto Scaling fail Amazon EC2 status check.

**Nguyên nhân 1**: Nếu có vấn đề khiến Amazon EC2 coi các instance trong Auto Scaling group của bạn là impaired, Amazon EC2 Auto Scaling tự động thay thế các instance đó như một phần của health check.

> **Lưu ý**
> Amazon EC2 cung cấp hai status check: **system status check**, phát hiện vấn đề với host hoặc hạ tầng bên dưới, và **instance status check**, phát hiện vấn đề với cấu hình hoặc trạng thái của chính instance. Thông báo lỗi này áp dụng khi instance status check hoặc system status check fail. Để xác định check nào đã fail với một instance cụ thể, xem chi tiết status check của instance trong Amazon EC2 console, hoặc gọi API `DescribeInstanceStatus`. Bạn cũng có thể dùng các metric Amazon CloudWatch `StatusCheckFailed_System` và `StatusCheckFailed_Instance` để xem check nào đã fail. Để biết thêm thông tin, xem [Status checks for your instances](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/monitoring-system-instance-status-check.html) trong *Amazon EC2 User Guide*.

**Giải pháp 1**: Khi một status check fail, thông thường bạn phải tự xử lý vấn đề bằng cách thay đổi cấu hình instance cho tới khi ứng dụng không còn biểu hiện vấn đề gì. Để giải quyết, làm theo các bước sau:

1. Tạo thủ công một Amazon EC2 instance không thuộc Auto Scaling group và điều tra vấn đề. Để được trợ giúp chung về việc điều tra instance bị impaired, xem [Troubleshoot instances with failed status checks](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/TroubleshootingInstances.html) trong *Amazon EC2 User Guide*.
2. Sau khi xác nhận instance đã launch thành công và healthy, deploy một cấu hình instance mới, không lỗi, cho Auto Scaling group.
3. Xóa instance bạn đã tạo để tránh phát sinh phí liên tục cho tài khoản AWS của bạn.

**💡 Giải thích thêm**

| Status check | Phát hiện | Metric CloudWatch |
|---|---|---|
| System status check | Vấn đề với host / hạ tầng bên dưới | `StatusCheckFailed_System` |
| Instance status check | Vấn đề với cấu hình / trạng thái của chính instance | `StatusCheckFailed_Instance` |

---

## 2. An instance was taken out of service in response to an EC2 health check that indicated it had been terminated or stopped

**📘 Theo docs AWS**

**Vấn đề**: Các instance Auto Scaling đã bị stop, reboot hoặc terminate bị thay thế.

**Nguyên nhân 1**: Một người dùng đã stop, reboot hoặc terminate instance thủ công.

**Giải pháp 1**: Nếu bạn cần stop hoặc reboot các instance trong Auto Scaling group, chúng tôi khuyến nghị đưa các instance vào standby trước. Để biết thêm thông tin, xem [Temporarily remove instances from your Auto Scaling group](../07%20-%20Auto%20Scaling%20groups/07-12-as-enter-exit-standby.md).

**Nguyên nhân 2**: Amazon EC2 Auto Scaling cố gắng thay thế Spot Instance sau khi dịch vụ Amazon EC2 Spot interrupt các instance đó, vì Spot price tăng cao hơn maximum price của bạn hoặc capacity không còn khả dụng.

**Giải pháp 2**: Không có gì bảo đảm rằng luôn có Spot Instance để đáp ứng request tại bất kỳ thời điểm nào. Tuy nhiên, bạn có thể thử:
- Dùng Spot maximum price cao hơn (có thể bằng giá On-Demand). Đặt maximum price cao hơn giúp dịch vụ Amazon EC2 Spot có cơ hội tốt hơn để launch và duy trì lượng capacity bạn cần.
- Tăng số lượng capacity pool khác nhau mà bạn có thể launch instance từ đó, bằng cách chạy nhiều instance type trong nhiều Availability Zone. Để biết thêm thông tin, xem [Auto Scaling groups with multiple instance types and purchase options](../07%20-%20Auto%20Scaling%20groups/07-01-03-00-ec2-auto-scaling-mixed-instances-groups.md).
- Nếu bạn dùng nhiều instance type, hãy cân nhắc bật tính năng Capacity Rebalancing. Tính năng này hữu ích nếu bạn muốn dịch vụ Amazon EC2 Spot cố gắng launch một Spot Instance mới trước khi một instance đang chạy bị terminate. Để biết thêm thông tin, xem [Capacity Rebalancing in Auto Scaling to replace at-risk Spot Instances](../11%20-%20Work%20with%20other%20services/11-01-00-ec2-auto-scaling-capacity-rebalancing.md).

**Nguyên nhân 3**: Với Capacity Blocks, Amazon EC2 terminate mọi instance vẫn còn chạy 30 phút trước thời điểm kết thúc của Capacity Block. Việc terminate đột ngột này khiến Auto Scaling group cố launch instance mới để duy trì desired capacity, ngay cả khi Capacity Block đang kết thúc.

**Giải pháp 3**: Để giải quyết, hãy thử:
- Giảm desired capacity của Auto Scaling group để ngăn nó cố launch instance mới. Để biết thêm thông tin, xem [Manual scaling for Amazon EC2 Auto Scaling](../08%20-%20Scale%20your%20group/08-04-ec2-auto-scaling-scaling-manually.md).
- Đảm bảo bạn scale in Auto Scaling group 30 phút trước thời điểm kết thúc Capacity Block để không thường xuyên gặp lỗi này. Đảm bảo mọi lifecycle hook đã hoàn tất 30 phút trước thời điểm kết thúc Capacity Block. Để biết thêm thông tin, xem [Target Capacity Blocks or interruptible Capacity Reservations from a launch template](../11%20-%20Work%20with%20other%20services/11-02-02-capacity-reservation-create-asg-procedure.md#2-target-capacity-block-hoặc-interruptible-capacity-reservation-từ-launch-template).

**💡 Giải thích thêm**

| Nguyên nhân | Giải pháp |
|---|---|
| 1. Người dùng tự stop/reboot/terminate | Đưa instance vào standby trước |
| 2. Spot interruption (giá vượt max price / hết capacity) | Tăng max price; nhiều instance type × nhiều AZ; bật Capacity Rebalancing |
| 3. Capacity Block sắp hết (EC2 terminate trước 30 phút) | Giảm desired capacity; scale in và xong lifecycle hook trước 30 phút |

---

## 3. An instance was taken out of service in response to an ELB system health check failure

**📘 Theo docs AWS**

**Vấn đề**: Các instance Auto Scaling có thể vượt qua EC2 status check. Nhưng chúng có thể fail Elastic Load Balancing health check của các target group hoặc Classic Load Balancer mà Auto Scaling group được đăng ký vào.

**Nguyên nhân 1**: Nếu Auto Scaling group của bạn dựa vào health check do Elastic Load Balancing cung cấp, Amazon EC2 Auto Scaling xác định health status của các instance bằng cách kiểm tra kết quả của cả EC2 status check lẫn Elastic Load Balancing health check. Load balancer thực hiện health check bằng cách gửi request tới mỗi instance và chờ response đúng, hoặc bằng cách thiết lập kết nối với instance. Một instance có thể fail Elastic Load Balancing health check vì ứng dụng chạy trên instance gặp vấn đề khiến load balancer coi instance là out of service.

**Giải pháp 1**: Để vượt qua Elastic Load Balancing health check:
- Xác minh rằng các thiết lập health check của target group được cấu hình đúng. Bạn định nghĩa thiết lập health check cho load balancer theo từng target group. Để biết thêm thông tin, xem [Configure health checks for targets](../11%20-%20Work%20with%20other%20services/11-06-01-getting-started-elastic-load-balancing.md#1-cấu-hình-health-check-cho-target).
- Ghi lại các success code mà load balancer mong đợi, và xác minh rằng ứng dụng của bạn được cấu hình đúng để trả về các code này khi thành công.
- Xác minh rằng security group của load balancer và của Auto Scaling group được cấu hình đúng.
- Xác minh rằng load balancer được cấu hình trong cùng các Availability Zone với Auto Scaling group.

**Giải pháp 2**: Cập nhật Auto Scaling group để tắt Elastic Load Balancing health check. Để xem hướng dẫn tắt các health check này, xem [Detach a target group or Classic Load Balancer](../11%20-%20Work%20with%20other%20services/11-06-02-attach-load-balancer-asg.md#2-detach-target-group-hoặc-classic-load-balancer).

**Nguyên nhân 2**: Có sự không khớp giữa health check grace period và thời gian khởi động instance.

**Giải pháp 3**: Chỉnh health check grace period của Auto Scaling group. Đặt grace period đủ dài để hỗ trợ số lần health check thành công liên tiếp cần có trước khi Elastic Load Balancing coi một instance mới launch là healthy. Để biết thêm thông tin, xem [Set the health check grace period for an Auto Scaling group](10-01-02-health-check-grace-period.md).

**💡 Giải thích thêm**

- Trang gốc đánh số giải pháp liên tục (1, 2, 3) dù chỉ có 2 nguyên nhân: Giải pháp 1 và 2 cho Nguyên nhân 1, Giải pháp 3 cho Nguyên nhân 2. Bản dịch giữ nguyên cách đánh số này.

| Nguyên nhân | Giải pháp |
|---|---|
| 1. Ứng dụng trên instance có vấn đề → load balancer coi là out of service | Kiểm tra health check settings của target group, success code, security group, cùng AZ; hoặc tắt ELB health check |
| 2. Grace period không khớp thời gian khởi động instance | Tăng health check grace period |

---

## 4. Tài liệu bổ sung

**📘 Theo docs AWS**

Nếu bạn gặp vấn đề khác, xem các bài viết AWS re:Post sau để được trợ giúp xử lý sự cố thêm:
- [Why did Amazon EC2 Auto Scaling terminate an instance?](https://repost.aws/knowledge-center/auto-scaling-instance-how-terminated)
- [Why didn't Amazon EC2 Auto Scaling terminate an unhealthy instance?](https://repost.aws/knowledge-center/auto-scaling-terminate-instance)

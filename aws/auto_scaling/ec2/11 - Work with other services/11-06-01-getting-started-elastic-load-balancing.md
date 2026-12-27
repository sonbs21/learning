# Prepare to attach an Elastic Load Balancing load balancer

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Prepare to attach an Elastic Load Balancing load balancer**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/getting-started-elastic-load-balancing.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *Load balancer*, *target group*, *security group*, *health check*, *lifecycle hook* giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [11-06-00-autoscaling-load-balancer.md](11-06-00-autoscaling-load-balancer.md)

---

## Mục lục

0. [Điều kiện tiên quyết](#0-điều-kiện-tiên-quyết)
1. [Cấu hình health check cho target](#1-cấu-hình-health-check-cho-target)

---

## 0. Điều kiện tiên quyết

**📘 Theo docs AWS**

Trước khi attach một Elastic Load Balancing load balancer vào Auto Scaling group, bạn phải hoàn thành các điều kiện tiên quyết sau:
- Bạn phải đã tạo load balancer và target group dùng để định tuyến traffic tới Auto Scaling group.

  Có hai cách tạo load balancer và target group:
  - **Dùng Elastic Load Balancing** – Làm theo các quy trình trong tài liệu Elastic Load Balancing để tạo và cấu hình load balancer và target group trước khi tạo Auto Scaling group. Bỏ qua bước đăng ký Amazon EC2 instance. Amazon EC2 Auto Scaling tự động lo việc đăng ký (và hủy đăng ký) instance khi bạn attach một target group vào Auto Scaling group. Để biết thêm thông tin, xem [Getting started with Elastic Load Balancing](https://docs.aws.amazon.com/elasticloadbalancing/latest/userguide/load-balancer-getting-started.html) trong *Elastic Load Balancing User Guide*.
  - **Dùng Amazon EC2 Auto Scaling** – Tạo, cấu hình và attach load balancer và target group với cấu hình cơ bản từ Amazon EC2 Auto Scaling console. Để biết thêm thông tin, xem [Configure an Application Load Balancer or Network Load Balancer from the console](11-06-03-as-create-load-balancer-console.md).
- Trước khi tạo load balancer, hãy biết loại load balancer bạn cần. Để biết thêm thông tin, xem [Elastic Load Balancing types](11-06-00-autoscaling-load-balancer.md#1-các-loại-elastic-load-balancing).
- Load balancer và target group của nó phải ở cùng AWS account, VPC và Region với Auto Scaling group.
- Target group phải chỉ định target type là `instance`. Bạn không thể chỉ định target type `ip` khi dùng Auto Scaling group.
- Nếu launch template của Auto Scaling group không chứa security group đúng để cho phép inbound traffic cần thiết từ load balancer, bạn phải cập nhật launch template. Các rule được khuyến nghị phụ thuộc vào loại load balancer và loại backend mà load balancer dùng. Ví dụ, để định tuyến traffic tới web server, hãy cho phép truy cập HTTP inbound trên port 80 từ load balancer. Các instance hiện có không được cập nhật thiết lập mới khi launch template bị sửa. Để cập nhật instance hiện có, bạn có thể bắt đầu một instance refresh để thay thế các instance. Để biết thêm thông tin, xem [Use an instance refresh to update instances in an Auto Scaling group](../09%20-%20Replace%20your%20instances/09-01-00-asg-instance-refresh.md).
- Các security group trong launch template cũng phải cho phép truy cập từ load balancer trên đúng port để Elastic Load Balancing thực hiện health check.
- Khi triển khai virtual appliance phía sau Gateway Load Balancer, Amazon Machine Image (AMI) trong launch template phải chỉ định ID của một AMI hỗ trợ giao thức GENEVE để Auto Scaling group có thể trao đổi traffic với Gateway Load Balancer. Ngoài ra, các security group trong launch template phải cho phép UDP traffic trên port 6081.

> **Tip**
> Nếu bạn có các bootstrapping script cần một lúc mới hoàn thành, bạn có thể tùy chọn thêm một launch lifecycle hook vào Auto Scaling group để trì hoãn việc instance đăng ký sau load balancer cho tới khi bootstrap script hoàn thành thành công và ứng dụng trên instance sẵn sàng nhận traffic. Bạn không thể thêm lifecycle hook khi tạo Auto Scaling group lần đầu trong Amazon EC2 Auto Scaling console. Tuy nhiên, bạn có thể thêm lifecycle hook sau khi group được tạo. Để biết thêm thông tin, xem [Amazon EC2 Auto Scaling lifecycle hooks](../07%20-%20Auto%20Scaling%20groups/07-07-00-lifecycle-hooks.md).

**💡 Giải thích thêm**

Checklist trước khi attach:

| Hạng mục | Yêu cầu |
|---|---|
| Load balancer + target group | Đã tạo sẵn (qua ELB, bỏ bước register instance) hoặc tạo từ Auto Scaling console |
| Vị trí | Cùng account, VPC, Region với group |
| Target type | `instance` (không dùng `ip`) |
| Security group trong launch template | Cho phép traffic từ load balancer (ví dụ HTTP port 80) và port health check |
| Gateway Load Balancer | AMI hỗ trợ GENEVE + cho phép UDP port 6081 |
| Sửa launch template | Instance cũ không tự cập nhật → dùng instance refresh |
| Bootstrap lâu | Thêm launch lifecycle hook sau khi group đã tạo |

---

## 1. Cấu hình health check cho target

**📘 Theo docs AWS**

Bạn có thể cấu hình health check cho các target đã đăng ký với một Elastic Load Balancing load balancer để đảm bảo chúng có thể xử lý traffic đúng cách. Các bước cụ thể thay đổi theo loại load balancer bạn dùng. Để biết thêm thông tin, xem các tài nguyên sau:
- **Application Load Balancer** – Xem [Health checks for your target groups](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/target-group-health-checks.html) trong *User Guide for Application Load Balancers*.
- **Network Load Balancer** – Xem [Health checks for your target groups](https://docs.aws.amazon.com/elasticloadbalancing/latest/network/target-group-health-checks.html) trong *User Guide for Network Load Balancers*.
- **Gateway Load Balancer** – Xem [Health checks for your target groups](https://docs.aws.amazon.com/elasticloadbalancing/latest/gateway/health-checks.html) trong *User Guide for Gateway Load Balancers*.
- **Classic Load Balancer** – Xem [Configure health checks for your Classic Load Balancer](https://docs.aws.amazon.com/elasticloadbalancing/latest/classic/elb-healthchecks.html) trong *User Guide for Classic Load Balancers*.

Theo mặc định, Amazon EC2 Auto Scaling không coi một instance là unhealthy và thay thế nó nếu instance đó fail Elastic Load Balancing health check. Health check mặc định của Auto Scaling group chỉ là EC2 health check. Để biết thêm thông tin, xem [Health checks for instances in an Auto Scaling group](../10%20-%20Monitor/10-01-00-ec2-auto-scaling-health-checks.md).

Để Amazon EC2 Auto Scaling thay thế các instance được Elastic Load Balancing báo là unhealthy, bạn có thể cấu hình Auto Scaling group dùng Elastic Load Balancing health check. Khi đó, Amazon EC2 Auto Scaling coi instance là unhealthy nếu nó fail EC2 health check hoặc Elastic Load Balancing health check. Nếu bạn attach nhiều load balancer target group hoặc Classic Load Balancer vào group, tất cả chúng phải báo instance là healthy thì instance mới được coi là healthy. Nếu bất kỳ cái nào báo instance là unhealthy, Auto Scaling group sẽ thay thế instance, kể cả khi những cái khác báo nó healthy.

Để biết cách bật các health check này cho Auto Scaling group, xem [Attach an Elastic Load Balancing load balancer to your Auto Scaling group](11-06-02-attach-load-balancer-asg.md).

> **Note**
> Để đảm bảo các health check này bắt đầu sớm nhất có thể, hãy đảm bảo health check grace period của group không đặt quá cao, nhưng đủ cao để Elastic Load Balancing health check xác định được target có sẵn sàng xử lý request hay không. Để biết thêm thông tin, xem [Set the health check grace period for an Auto Scaling group](../10%20-%20Monitor/10-01-02-health-check-grace-period.md).

**💡 Giải thích thêm**

| Cấu hình health check của group | Instance bị coi là unhealthy khi |
|---|---|
| Mặc định (chỉ EC2) | Fail EC2 health check; fail ELB health check **không** làm instance bị thay |
| Bật ELB health check | Fail EC2 **hoặc** ELB health check |
| Bật ELB + nhiều target group / Classic Load Balancer | Chỉ cần **một** cái báo unhealthy là bị thay |

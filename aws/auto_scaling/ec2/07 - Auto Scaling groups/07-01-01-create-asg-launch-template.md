# Create an Auto Scaling group using a launch template

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Create an Auto Scaling group using a launch template**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/create-asg-launch-template.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên nút, tên trang trên console và lệnh CLI giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [07-01-00-create-auto-scaling-groups-launch-template.md](07-01-00-create-auto-scaling-groups-launch-template.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Tạo Auto Scaling group bằng launch template (console)](#1-tạo-auto-scaling-group-bằng-launch-template-console)
2. [Tạo Auto Scaling group bằng command line](#2-tạo-auto-scaling-group-bằng-command-line)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Khi tạo Auto Scaling group, bạn phải chỉ định các thông tin cần thiết để cấu hình Amazon EC2 instance, các Availability Zone và VPC subnet cho instance, desired capacity, và giới hạn capacity minimum và maximum.

Để cấu hình các Amazon EC2 instance do Auto Scaling group launch, bạn có thể chỉ định launch template hoặc launch configuration. Quy trình sau minh họa cách tạo Auto Scaling group dùng launch template.

**Điều kiện tiên quyết**

- Bạn phải đã tạo một launch template. Để biết thêm, xem [Create a launch template for an Auto Scaling group](../05%20-%20Launch%20templates/05-01-create-launch-template.md).

---

## 1. Tạo Auto Scaling group bằng launch template (console)

**📘 Theo docs AWS**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/), và chọn **Auto Scaling Groups** từ navigation pane.
2. Trên thanh điều hướng phía trên màn hình, chọn cùng AWS Region mà bạn đã dùng khi tạo launch template.
3. Chọn **Create an Auto Scaling group**.
4. Trên trang **Choose launch template or configuration**, làm như sau:
   1. Ở **Auto Scaling group name**, nhập tên cho Auto Scaling group.
   2. Ở **Launch template**, chọn một launch template có sẵn.
   3. Ở **Launch template version**, chọn Auto Scaling group dùng version default, latest, hay một version cụ thể của launch template khi scale out.
   4. Kiểm tra launch template hỗ trợ mọi tùy chọn bạn định dùng, rồi chọn **Next**.
5. Trên trang **Choose instance launch options**, nếu bạn không dùng nhiều instance type, có thể bỏ qua phần **Instance type requirements** để dùng EC2 instance type đã chỉ định trong launch template.

   Để dùng nhiều instance type, xem [Auto Scaling groups with multiple instance types and purchase options](07-01-03-00-ec2-auto-scaling-mixed-instances-groups.md).

6. Dưới **Network**, ở **VPC**, chọn một VPC. Auto Scaling group phải được tạo trong **cùng VPC** với security group bạn đã chỉ định trong launch template.
7. Ở **Availability Zones and subnets**, chọn một hoặc nhiều subnet trong VPC đã chỉ định. Dùng subnet ở nhiều Availability Zone để có tính sẵn sàng cao. Để biết thêm, xem [Considerations when choosing VPC subnets](../11%20-%20Work%20with%20other%20services/11-09-asg-in-vpc.md#3-lưu-ý-khi-chọn-vpc-subnet).
8. Ở **Availability Zone distribution**, chọn một chiến lược phân bố. Để biết thêm, xem [Auto Scaling group Availability Zone distribution](07-10-ec2-auto-scaling-availability-zone-balanced.md).
9. Nếu bạn đã tạo launch template có chỉ định instance type, bạn có thể tiếp tục bước tiếp theo để tạo Auto Scaling group dùng instance type trong launch template.

   Hoặc, bạn có thể chọn tùy chọn **Override launch template** nếu launch template không chỉ định instance type, hoặc nếu bạn muốn dùng nhiều instance type để scale tự động. Để biết thêm, xem [Auto Scaling groups with multiple instance types and purchase options](07-01-03-00-ec2-auto-scaling-mixed-instances-groups.md).

10. Chọn **Next** để sang bước tiếp theo.

    Hoặc, bạn có thể chấp nhận các giá trị mặc định còn lại và chọn **Skip to review**.

11. (Tùy chọn) Trên trang **Integrate with other services**, cấu hình các tùy chọn sau, rồi chọn **Next**:
    1. Ở **Load balancing**, chọn có gắn Auto Scaling group vào một load balancer hay không. Để biết thêm, xem [Elastic Load Balancing](../11%20-%20Work%20with%20other%20services/11-06-00-autoscaling-load-balancer.md).
    2. Ở **VPC Lattice integration options**, chọn có dùng VPC Lattice hay không. Để biết thêm, xem [Manage traffic flow with a VPC Lattice target group](../11%20-%20Work%20with%20other%20services/11-07-00-ec2-auto-scaling-vpc-lattice.md).
    3. Ở **Amazon Application Recovery Controller (ARC) zonal shift**, tick checkbox để bật zonal shift. Để biết thêm, xem [Auto Scaling group zonal shift](07-09-00-ec2-auto-scaling-zonal-shift.md).
       1. Nếu bật zonal shift, ở **Health check behavior**, chọn Ignore unhealthy hoặc Replace unhealthy. Để biết thêm, xem [How zonal shift works for Auto Scaling groups](07-09-00-ec2-auto-scaling-zonal-shift.md#2-zonal-shift-hoạt-động-thế-nào-với-auto-scaling-group).
    4. Dưới **Health checks**, ở **Additional health check types**, chọn **Turn on Amazon EBS health checks**. Để biết thêm, xem [Monitor Auto Scaling instances with impaired Amazon EBS volumes using health checks](../10%20-%20Monitor/10-01-03-00-monitor-and-replace-instances-with-impaired-ebs-volumes.md).
    5. Ở **Health check grace period**, nhập khoảng thời gian, tính bằng giây. Đây là thời gian Amazon EC2 Auto Scaling cần chờ trước khi kiểm tra tình trạng health của một instance sau khi nó vào trạng thái `InService`. Để biết thêm, xem [Set the health check grace period for an Auto Scaling group](../10%20-%20Monitor/10-01-02-health-check-grace-period.md).
12. (Tùy chọn) Trên trang **Configure group size and scaling**, cấu hình các tùy chọn sau, rồi chọn **Next**:
    1. Dưới **Group size**, ở **Desired capacity**, nhập số instance ban đầu cần launch.
    2. Dưới **Scaling**, **Scaling limits**, nếu giá trị **Desired capacity** mới của bạn lớn hơn **Min desired capacity** và **Max desired capacity**, thì **Max desired capacity** tự động được tăng lên bằng giá trị desired capacity mới. Bạn có thể đổi các giới hạn này khi cần. Để biết thêm, xem [Set scaling limits for your Auto Scaling group](../08%20-%20Scale%20your%20group/08-02-asg-capacity-limits.md).
    3. Ở **Automatic scaling**, chọn có muốn tạo target tracking scaling policy hay không. Bạn cũng có thể tạo policy này sau khi tạo Auto Scaling group.

       Nếu chọn **Target tracking scaling policy**, làm theo hướng dẫn trong [Create a target tracking scaling policy](../08%20-%20Scale%20your%20group/08-06-01-01-policy_creating.md) để tạo policy.

    4. Dưới **Instance maintenance policy**, chọn có muốn tạo instance maintenance policy hay không. Bạn cũng có thể tạo policy này sau khi tạo Auto Scaling group. Làm theo hướng dẫn trong [Set an instance maintenance policy](07-06-02-01-set-instance-maintenance-policy.md) để tạo policy.
    5. Dưới **Additional capacity settings**, **Capacity Reservation preference**, chọn có muốn dùng Capacity Reservation preference hay không. Để biết thêm, xem [Use Capacity Reservations in your Auto Scaling group](../11%20-%20Work%20with%20other%20services/11-02-00-use-ec2-capacity-reservations.md).
    6. Dưới **Additional settings**, **Instance scale-in protection**, chọn có bật instance scale-in protection hay không. Để biết thêm, xem [Use instance scale-in protection to control instance termination](../08%20-%20Scale%20your%20group/08-08-03-ec2-auto-scaling-instance-protection.md).
    7. Ở **Monitoring**, chọn có bật thu thập CloudWatch group metrics hay không. Các metric này cung cấp số đo có thể là dấu hiệu của vấn đề tiềm ẩn, như số instance đang terminating hoặc số instance đang pending. Để biết thêm, xem [Monitor CloudWatch metrics for your Auto Scaling groups and instances](../10%20-%20Monitor/10-03-00-ec2-auto-scaling-cloudwatch-monitoring.md).
    8. Ở **default instance warmup**, chọn tùy chọn này và chọn thời gian warmup cho ứng dụng. Nếu bạn đang tạo Auto Scaling group có scaling policy, tính năng default instance warmup cải thiện các Amazon CloudWatch metric dùng cho dynamic scaling. Để biết thêm, xem [Set the default instance warmup for an Auto Scaling group](../08%20-%20Scale%20your%20group/08-03-00-ec2-auto-scaling-default-instance-warmup.md).
13. (Tùy chọn) Trên trang **Add notifications**, cấu hình notification, rồi chọn **Next**. Để biết thêm, xem [Amazon SNS notification options for Amazon EC2 Auto Scaling](../10%20-%20Monitor/10-05-ec2-auto-scaling-sns-notifications.md).
14. (Tùy chọn) Trên trang **Add tags**, chọn **Add tag**, nhập tag key và value cho mỗi tag, rồi chọn **Next**. Để biết thêm, xem [Tag Auto Scaling groups and instances](07-05-00-ec2-auto-scaling-tagging.md).
15. Trên trang **Review**, chọn **Create Auto Scaling group**.

**💡 Giải thích thêm**

Các trang của wizard theo thứ tự trong quy trình trên:

| Trang wizard | Nội dung chính | Bắt buộc? |
|---|---|---|
| Choose launch template or configuration | Tên group, launch template, version | Có |
| Choose instance launch options | Instance type (hoặc override), VPC, subnet, AZ distribution | Có |
| Integrate with other services | Load balancer, VPC Lattice, zonal shift, EBS health check, grace period | Tùy chọn |
| Configure group size and scaling | Desired/min/max, target tracking, maintenance policy, Capacity Reservation, scale-in protection, monitoring, warmup | Tùy chọn |
| Add notifications | SNS | Tùy chọn |
| Add tags | Tag | Tùy chọn |
| Review | Create Auto Scaling group | Có |

---

## 2. Tạo Auto Scaling group bằng command line

**📘 Theo docs AWS**

Bạn có thể dùng một trong các lệnh sau:

- [create-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/create-auto-scaling-group.html) (AWS CLI)
- [New-ASAutoScalingGroup](https://docs.aws.amazon.com/powershell/latest/reference/items/New-ASAutoScalingGroup.html) (AWS Tools for Windows PowerShell)

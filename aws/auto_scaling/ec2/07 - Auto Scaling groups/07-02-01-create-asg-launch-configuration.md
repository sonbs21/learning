# Create an Auto Scaling group using a launch configuration

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Create an Auto Scaling group using a launch configuration**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/create-asg-launch-configuration.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên nút, tên trang trên console và lệnh CLI giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [07-02-00-create-auto-scaling-groups-launch-configuration.md](07-02-00-create-auto-scaling-groups-launch-configuration.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Tạo Auto Scaling group bằng launch configuration (console)](#1-tạo-auto-scaling-group-bằng-launch-configuration-console)
2. [Tạo Auto Scaling group bằng command line](#2-tạo-auto-scaling-group-bằng-command-line)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

> **Quan trọng**
> Chúng tôi cung cấp thông tin về launch configuration cho những khách hàng chưa migrate từ launch configuration sang launch template. Để biết cách migrate Auto Scaling group sang launch template, xem [Migrate your Auto Scaling groups to launch templates](../05%20-%20Launch%20templates/05-03-migrate-to-launch-templates.md).

Khi tạo Auto Scaling group, bạn phải chỉ định các thông tin cần thiết để cấu hình Amazon EC2 instance, các Availability Zone và VPC subnet cho instance, desired capacity, và giới hạn capacity minimum và maximum.

Quy trình sau minh họa cách tạo Auto Scaling group dùng launch configuration. Bạn không thể sửa launch configuration sau khi tạo, nhưng bạn có thể thay launch configuration cho Auto Scaling group. Để biết thêm, xem [Change the launch configuration for an Auto Scaling group](../06%20-%20Launch%20configurations/06-02-change-launch-config.md).

**Điều kiện tiên quyết**

- Bạn phải đã tạo một launch configuration. Để biết thêm, xem [Create a launch configuration](../06%20-%20Launch%20configurations/06-01-create-launch-config.md).

---

## 1. Tạo Auto Scaling group bằng launch configuration (console)

**📘 Theo docs AWS**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/), và chọn **Auto Scaling Groups** từ navigation pane.
2. Trên thanh điều hướng phía trên màn hình, chọn cùng AWS Region mà bạn đã dùng khi tạo launch configuration.
3. Chọn **Create an Auto Scaling group**.
4. Trên trang **Choose launch template or configuration**, ở **Auto Scaling group name**, nhập tên cho Auto Scaling group.
5. Để chọn launch configuration, làm như sau:
   1. Ở **Launch template**, chọn **Switch to launch configuration**.
   2. Ở **Launch configuration**, chọn một launch configuration có sẵn.
   3. Kiểm tra launch configuration hỗ trợ mọi tùy chọn bạn định dùng, rồi chọn **Next**.
6. Trên trang **Configure instance launch options**, dưới **Network**, ở **VPC**, chọn một VPC. Auto Scaling group phải được tạo trong cùng VPC với security group bạn đã chỉ định trong launch configuration.
7. Ở **Availability Zones and subnets**, chọn một hoặc nhiều subnet trong VPC đã chỉ định. Dùng subnet ở nhiều Availability Zone để có tính sẵn sàng cao. Để biết thêm, xem [Considerations when choosing VPC subnets](../11%20-%20Work%20with%20other%20services/11-09-asg-in-vpc.md#3-lưu-ý-khi-chọn-vpc-subnet).
8. Chọn **Next**.

   Hoặc, bạn có thể chấp nhận các giá trị mặc định còn lại và chọn **Skip to review**.

9. (Tùy chọn) Trên trang **Configure advanced options**, cấu hình các tùy chọn sau, rồi chọn **Next**:
   1. (Tùy chọn) Ở **Health checks**, **Additional health check types**, chọn **Turn on Amazon EBS health checks**. Để biết thêm, xem [Monitor Auto Scaling instances with impaired Amazon EBS volumes using health checks](../10%20-%20Monitor/10-01-03-00-monitor-and-replace-instances-with-impaired-ebs-volumes.md).
   2. (Tùy chọn) Ở **Health check grace period**, nhập khoảng thời gian, tính bằng giây. Đây là thời gian Amazon EC2 Auto Scaling cần chờ trước khi kiểm tra tình trạng health của một instance sau khi nó vào trạng thái `InService`. Để biết thêm, xem [Set the health check grace period for an Auto Scaling group](../10%20-%20Monitor/10-01-02-health-check-grace-period.md).
   3. Dưới **Additional settings**, **Monitoring**, chọn có bật thu thập CloudWatch group metrics hay không. Các metric này cung cấp số đo có thể là dấu hiệu của vấn đề tiềm ẩn, như số instance đang terminating hoặc số instance đang pending. Để biết thêm, xem [Monitor CloudWatch metrics for your Auto Scaling groups and instances](../10%20-%20Monitor/10-03-00-ec2-auto-scaling-cloudwatch-monitoring.md).
   4. Ở **Enable default instance warmup**, chọn tùy chọn này và chọn thời gian warmup cho ứng dụng. Nếu bạn đang tạo Auto Scaling group có scaling policy, tính năng default instance warmup cải thiện các Amazon CloudWatch metric dùng cho dynamic scaling. Để biết thêm, xem [Set the default instance warmup for an Auto Scaling group](../08%20-%20Scale%20your%20group/08-03-00-ec2-auto-scaling-default-instance-warmup.md).
10. (Tùy chọn) Trên trang **Configure group size and scaling policies**, cấu hình các tùy chọn sau, rồi chọn **Next**:
    1. Dưới **Group size**, ở **Desired capacity**, nhập số instance ban đầu cần launch.
    2. Trong phần **Scaling**, dưới **Scaling limits**, nếu giá trị **Desired capacity** mới lớn hơn **Min desired capacity** và **Max desired capacity**, thì **Max desired capacity** tự động được tăng lên bằng giá trị desired capacity mới. Bạn có thể đổi các giới hạn này khi cần. Để biết thêm, xem [Set scaling limits for your Auto Scaling group](../08%20-%20Scale%20your%20group/08-02-asg-capacity-limits.md).
    3. Ở **Automatic scaling**, chọn có muốn tạo target tracking scaling policy hay không. Bạn cũng có thể tạo policy này sau khi tạo Auto Scaling group.

       Nếu chọn **Target tracking scaling policy**, làm theo hướng dẫn trong [Create a target tracking scaling policy](../08%20-%20Scale%20your%20group/08-06-01-01-policy_creating.md) để tạo policy.

    4. Ở **Instance maintenance policy**, chọn có muốn tạo instance maintenance policy hay không. Bạn cũng có thể tạo policy này sau khi tạo Auto Scaling group. Làm theo hướng dẫn trong [Set an instance maintenance policy](07-06-02-01-set-instance-maintenance-policy.md) để tạo policy.
    5. Dưới **Instance scale-in protection**, chọn có bật instance scale-in protection hay không. Để biết thêm, xem [Use instance scale-in protection to control instance termination](../08%20-%20Scale%20your%20group/08-08-03-ec2-auto-scaling-instance-protection.md).
11. (Tùy chọn) Để nhận notification, ở **Add notification**, cấu hình notification, rồi chọn **Next**. Để biết thêm, xem [Amazon SNS notification options for Amazon EC2 Auto Scaling](../10%20-%20Monitor/10-05-ec2-auto-scaling-sns-notifications.md).
12. (Tùy chọn) Để thêm tag, chọn **Add tag**, nhập tag key và value cho mỗi tag, rồi chọn **Next**. Để biết thêm, xem [Tag Auto Scaling groups and instances](07-05-00-ec2-auto-scaling-tagging.md).
13. Trên trang **Review**, chọn **Create Auto Scaling group**.

**💡 Giải thích thêm**

Khác biệt so với [tạo group bằng launch template](07-01-01-create-asg-launch-template.md), theo nội dung hai trang: ở bước 5 phải chọn **Switch to launch configuration**; không có phần chọn instance type / override, Availability Zone distribution, load balancer, VPC Lattice, zonal shift hay Capacity Reservation trong quy trình này.

---

## 2. Tạo Auto Scaling group bằng command line

**📘 Theo docs AWS**

Bạn có thể dùng một trong các lệnh sau:

- [create-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/create-auto-scaling-group.html) (AWS CLI)
- [New-ASAutoScalingGroup](https://docs.aws.amazon.com/powershell/latest/reference/items/New-ASAutoScalingGroup.html) (AWS Tools for Windows PowerShell)

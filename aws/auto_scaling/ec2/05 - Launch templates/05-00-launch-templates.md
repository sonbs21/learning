# Auto Scaling launch templates

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Auto Scaling launch templates**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/launch-templates.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên khái niệm (launch template, launch configuration, AMI…) và tên API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Quyền để làm việc với launch template](#1-quyền-để-làm-việc-với-launch-template)
2. [Các API operation được launch template hỗ trợ](#2-các-api-operation-được-launch-template-hỗ-trợ)

**Các trang con**

- [Create a launch template for an Auto Scaling group](05-01-create-launch-template.md)
- [Create a launch template using advanced settings](05-02-00-advanced-settings-for-launch-template.md)
  - [Request Spot Instances](05-02-01-request-spot-instances.md)
- [Migrate your Auto Scaling groups to launch templates](05-03-migrate-to-launch-templates.md)
- [Migrate AWS CloudFormation stacks to launch templates](05-04-migrate-cloudformation-stacks-to-launch-templates.md)
- [Examples for creating and managing launch templates with the AWS CLI](05-05-examples-launch-templates-aws-cli.md)
- [Use AWS Systems Manager parameters instead of AMI IDs in launch templates](05-06-using-systems-manager-parameters.md)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Launch template tương tự [launch configuration](../06%20-%20Launch%20configurations/06-00-launch-configurations.md) ở chỗ nó chỉ định thông tin cấu hình instance. Nó bao gồm ID của Amazon Machine Image (AMI), instance type, key pair, security group, và các tham số khác dùng để launch EC2 instance. Tuy nhiên, định nghĩa launch template thay vì launch configuration cho phép bạn có **nhiều version** của một launch template.

Với versioning của launch template, bạn có thể tạo một tập con trong toàn bộ tập tham số. Sau đó, bạn có thể dùng lại nó để tạo các version khác của cùng launch template. Ví dụ, bạn có thể tạo một launch template định nghĩa cấu hình nền (base configuration) không có AMI hay user data script. Sau khi tạo launch template, bạn có thể tạo một version mới và thêm AMI và user data chứa phiên bản mới nhất của ứng dụng để kiểm thử. Kết quả là launch template có hai version. Việc lưu một cấu hình nền giúp bạn duy trì các tham số cấu hình chung cần thiết. Bạn có thể tạo version mới của launch template từ cấu hình nền bất kỳ lúc nào. Bạn cũng có thể xóa các version dùng để kiểm thử ứng dụng khi không còn cần chúng.

Chúng tôi khuyên bạn dùng launch template để đảm bảo bạn được dùng các tính năng và cải tiến mới nhất. Không phải mọi tính năng Amazon EC2 Auto Scaling đều có khi bạn dùng launch configuration. Ví dụ, bạn không thể tạo một Auto Scaling group launch cả Spot và On-Demand Instance, hoặc chỉ định nhiều instance type. Bạn phải dùng launch template để cấu hình những tính năng này. Để biết thêm, xem [Auto Scaling groups with multiple instance types and purchase options](../07%20-%20Auto%20Scaling%20groups/07-01-03-00-ec2-auto-scaling-mixed-instances-groups.md).

Với launch template, bạn cũng có thể dùng các tính năng mới hơn của Amazon EC2. Có thể kể ra như Systems Manager parameter (cho AMI ID), thế hệ hiện tại của EBS Provisioned IOPS volume (io2), gắn tag cho EBS volume, T2 Unlimited instance, Capacity Reservation, Capacity Block và Dedicated Host.

Khi bạn tạo launch template, **mọi tham số đều là tùy chọn**. Tuy nhiên, nếu launch template không chỉ định AMI, bạn **không thể** thêm AMI khi tạo Auto Scaling group. Nếu bạn chỉ định AMI nhưng không có instance type, bạn có thể thêm một hoặc nhiều instance type khi tạo Auto Scaling group.

**💡 Giải thích thêm**

| | Launch template | Launch configuration |
|---|---|---|
| Nhiều version | Có | Không (trang này nêu versioning là điểm khác biệt) |
| Trộn Spot + On-Demand, nhiều instance type trong group | Có | Không |
| Tính năng EC2 mới (SSM parameter cho AMI, io2, tag EBS, Capacity Reservation…) | Có | — |
| AWS khuyến nghị | **Có** | — |

Quy tắc về tham số còn thiếu trong launch template:

- Thiếu **AMI** → không bổ sung được lúc tạo group.
- Có AMI nhưng thiếu **instance type** → bổ sung được một hoặc nhiều instance type lúc tạo group.

---

## 1. Quyền để làm việc với launch template

**📘 Theo docs AWS**

Các quy trình trong phần này giả định bạn đã có quyền cần thiết để tạo launch template. Để biết cách administrator cấp quyền cho bạn, xem [Control access to launch templates with IAM permissions](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/permissions-for-launch-templates.html) trong *Amazon EC2 User Guide*.

Lưu ý rằng nếu bạn không có đủ quyền để dùng và tạo các tài nguyên được chỉ định trong launch template, bạn sẽ nhận lỗi rằng bạn không được phép dùng launch template khi cố chỉ định nó cho một Auto Scaling group. Để biết thêm, xem [Troubleshoot Amazon EC2 Auto Scaling: Launch templates](../16%20-%20Troubleshoot/16-04-ts-as-launch-template.md).

Ví dụ về IAM policy cho phép bạn gọi các API operation `CreateAutoScalingGroup`, `UpdateAutoScalingGroup` và `RunInstances` với launch template, xem [Control Amazon EC2 launch template usage in Auto Scaling groups](../12%20-%20Security/12-04-07-ec2-auto-scaling-launch-template-permissions.md).

---

## 2. Các API operation được launch template hỗ trợ

**📘 Theo docs AWS**

Danh sách các API operation được launch template hỗ trợ, xem [Amazon EC2 actions](https://docs.aws.amazon.com/AWSEC2/latest/APIReference/OperationList-query-ec2.html) trong *[Amazon EC2 API Reference](https://docs.aws.amazon.com/AWSEC2/latest/APIReference/)*.

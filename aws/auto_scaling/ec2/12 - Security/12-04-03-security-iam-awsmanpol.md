# AWS managed policies for Amazon EC2 Auto Scaling

> Nguồn: **Amazon EC2 Auto Scaling User Guide — AWS managed policies for Amazon EC2 Auto Scaling**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/security-iam-awsmanpol.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *AWS managed policy*, *customer managed policy*, *least-privilege*, tên policy và tên API action giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [12-04-00-security-iam.md](12-04-00-security-iam.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Các managed policy của Amazon EC2 Auto Scaling](#1-các-managed-policy-của-amazon-ec2-auto-scaling)
2. [AWS managed policy AutoScalingServiceRolePolicy](#2-aws-managed-policy-autoscalingservicerolepolicy)
3. [Các cập nhật của Amazon EC2 Auto Scaling cho AWS managed policy](#3-các-cập-nhật-của-amazon-ec2-auto-scaling-cho-aws-managed-policy)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

AWS managed policy là một policy độc lập được AWS tạo và quản lý. AWS managed policy được thiết kế để cung cấp quyền cho nhiều trường hợp sử dụng phổ biến, để bạn có thể bắt đầu gán quyền cho user, group và role.

Hãy nhớ rằng AWS managed policy có thể không cấp quyền theo nguyên tắc least-privilege (đặc quyền tối thiểu) cho trường hợp sử dụng cụ thể của bạn, vì chúng dành cho mọi khách hàng AWS. AWS khuyến nghị bạn thu hẹp quyền hơn nữa bằng cách định nghĩa [customer managed policy](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies_managed-vs-inline.html#customer-managed-policies) phù hợp riêng với trường hợp sử dụng của bạn.

Bạn không thể thay đổi quyền được định nghĩa trong AWS managed policy. Nếu AWS cập nhật quyền được định nghĩa trong một AWS managed policy, bản cập nhật sẽ ảnh hưởng tới mọi principal identity (user, group và role) mà policy được attach vào. AWS thường cập nhật AWS managed policy nhất khi một AWS service mới ra mắt hoặc khi có API operation mới cho service hiện có.

Để biết thêm, xem [AWS managed policies](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies_managed-vs-inline.html#aws-managed-policies) trong *IAM User Guide*.

---

## 1. Các managed policy của Amazon EC2 Auto Scaling

**📘 Theo docs AWS**

Bạn có thể attach các managed policy sau vào các IAM identity (user hoặc role) của mình. Mỗi policy cấp quyền truy cập toàn bộ hoặc một phần API action của Amazon EC2 Auto Scaling.

- [AutoScalingConsoleFullAccess](https://docs.aws.amazon.com/aws-managed-policy/latest/reference/AutoScalingConsoleFullAccess.html) – Cấp toàn quyền truy cập Amazon EC2 Auto Scaling qua AWS Management Console. Policy này hoạt động khi bạn dùng launch configuration, nhưng không hoạt động khi bạn dùng launch template.
- [AutoScalingConsoleReadOnlyAccess](https://docs.aws.amazon.com/aws-managed-policy/latest/reference/AutoScalingConsoleReadOnlyAccess.html) – Cấp quyền chỉ đọc Amazon EC2 Auto Scaling qua AWS Management Console. Policy này hoạt động khi bạn dùng launch configuration, nhưng không hoạt động khi bạn dùng launch template.
- [AutoScalingFullAccess](https://docs.aws.amazon.com/aws-managed-policy/latest/reference/AutoScalingFullAccess.html) – Cấp toàn quyền truy cập Amazon EC2 Auto Scaling cho các IAM identity cần toàn quyền Amazon EC2 Auto Scaling từ AWS CLI hoặc SDK, nhưng không cần truy cập AWS Management Console.
- [AutoScalingReadOnlyAccess](https://docs.aws.amazon.com/aws-managed-policy/latest/reference/AutoScalingReadOnlyAccess.html) – Cấp quyền chỉ đọc Amazon EC2 Auto Scaling cho các IAM identity chỉ gọi qua AWS CLI hoặc SDK.

Khi dùng launch template từ console, bạn cần cấp thêm các quyền riêng cho launch template, được trình bày trong [Control Amazon EC2 launch template usage in Auto Scaling groups](12-04-07-ec2-auto-scaling-launch-template-permissions.md). Console của Amazon EC2 Auto Scaling cần quyền cho các action `ec2` để có thể hiển thị thông tin về launch template và launch instance bằng launch template.

**💡 Giải thích thêm**

| Policy | Quyền | Dùng qua | Ghi chú |
|---|---|---|---|
| `AutoScalingConsoleFullAccess` | Toàn quyền | Console | Chỉ đủ với launch configuration |
| `AutoScalingConsoleReadOnlyAccess` | Chỉ đọc | Console | Chỉ đủ với launch configuration |
| `AutoScalingFullAccess` | Toàn quyền | CLI / SDK | Không gồm console |
| `AutoScalingReadOnlyAccess` | Chỉ đọc | CLI / SDK | |

Dùng launch template trên console → phải cấp thêm quyền `ec2` liên quan tới launch template.

---

## 2. AWS managed policy AutoScalingServiceRolePolicy

**📘 Theo docs AWS**

Policy này được attach vào một service-linked role cho phép Amazon EC2 Auto Scaling thực hiện action thay mặt bạn. Để biết thêm, xem [Service-linked roles for Amazon EC2 Auto Scaling](12-04-04-autoscaling-service-linked-role.md).

Để xem các quyền của policy này, xem [AutoScalingServiceRolePolicy](https://docs.aws.amazon.com/aws-managed-policy/latest/reference/AutoScalingServiceRolePolicy.html) trong *AWS Managed Policy Reference*.

---

## 3. Các cập nhật của Amazon EC2 Auto Scaling cho AWS managed policy

**📘 Theo docs AWS**

Xem chi tiết về các cập nhật cho AWS managed policy của Amazon EC2 Auto Scaling kể từ khi service này bắt đầu theo dõi các thay đổi. Để nhận cảnh báo tự động về thay đổi của trang này, hãy subscribe RSS feed trên trang Document history của Amazon EC2 Auto Scaling.

| Thay đổi | Mô tả | Ngày |
|---|---|---|
| Amazon EC2 Auto Scaling cập nhật quyền cho service-linked role | Policy `AutoScalingServiceRolePolicy` giờ bao gồm quyền `ec2:CreateReplaceRootVolumeTask` cho phép bạn thay root volume trên instance như một phần của instance refresh. Ngoài ra, quyền `events:DescribeRule` đã bị gỡ khỏi policy. Để biết thêm, xem [Service-linked roles for Amazon EC2 Auto Scaling](12-04-04-autoscaling-service-linked-role.md). | 18/11/2025 |
| Amazon EC2 Auto Scaling thêm quyền cho service-linked role | Policy `AutoScalingServiceRolePolicy` giờ bao gồm quyền gọi API action [ListGroupResources](https://docs.aws.amazon.com/ARG/latest/APIReference/API_ListGroupResources.html) của AWS Resource Groups để lấy tên (ARN) của mọi tài nguyên là thành viên của một resource group chỉ định. Để biết thêm, xem [Service-linked roles for Amazon EC2 Auto Scaling](12-04-04-autoscaling-service-linked-role.md). | 20/11/2024 |
| Amazon EC2 Auto Scaling thêm quyền cho service-linked role | Policy `AutoScalingServiceRolePolicy` giờ cấp quyền gọi API action [GetSecurityGroupsForVpc](https://docs.aws.amazon.com/AWSEC2/latest/APIReference/API_GetSecurityGroupsForVpc.html) của Amazon EC2 để lấy mọi security group của một VPC nhằm cải thiện việc kiểm tra hợp lệ, và API action [GetInstanceTypesFromInstanceRequirements](https://docs.aws.amazon.com/AWSEC2/latest/APIReference/API_GetInstanceTypesFromInstanceRequirements.html) của Amazon EC2 để lấy thông tin instance type nào đáp ứng một bộ instance requirement nhất định. Để biết thêm, xem [Service-linked roles for Amazon EC2 Auto Scaling](12-04-04-autoscaling-service-linked-role.md). | 29/02/2024 |
| Amazon EC2 Auto Scaling thêm quyền cho service-linked role | Policy `AutoScalingServiceRolePolicy` giờ cấp cho service quyền truy cập các API action nó cần để tích hợp với VPC Lattice.<br>• Action `GetTargetGroup` và `ListTargetGroup`: cần để lấy thông tin về VPC Lattice target group.<br>• Action `RegisterTargets` và `DeregisterTargets`: cần để đăng ký và hủy đăng ký instance khỏi VPC Lattice target group.<br>• `ListTargets`: cho phép Amazon EC2 Auto Scaling lấy thông tin health của các instance đã đăng ký vào VPC Lattice target group.<br>Để biết thêm, xem [Service-linked roles for Amazon EC2 Auto Scaling](12-04-04-autoscaling-service-linked-role.md). | 06/12/2022 |
| Amazon EC2 Auto Scaling thêm quyền cho service-linked role | Để hỗ trợ dùng một AWS Systems Manager Parameter làm alias cho AMI ID khi tạo launch template, policy `AutoScalingServiceRolePolicy` giờ cấp quyền gọi API action [GetParameters](https://docs.aws.amazon.com/systems-manager/latest/APIReference/API_GetParameters.html) của AWS Systems Manager. Để biết thêm, xem [Service-linked roles for Amazon EC2 Auto Scaling](12-04-04-autoscaling-service-linked-role.md). | 28/03/2022 |
| Amazon EC2 Auto Scaling thêm quyền cho service-linked role | Để hỗ trợ predictive scaling, policy `AutoScalingServiceRolePolicy` giờ bao gồm quyền gọi API action [GetMetricData](https://docs.aws.amazon.com/AmazonCloudWatch/latest/APIReference/API_GetMetricData.html) của CloudWatch. Để biết thêm, xem [Service-linked roles for Amazon EC2 Auto Scaling](12-04-04-autoscaling-service-linked-role.md). | 19/05/2021 |
| Amazon EC2 Auto Scaling bắt đầu theo dõi thay đổi | Amazon EC2 Auto Scaling bắt đầu theo dõi các thay đổi cho AWS managed policy của mình. | 19/05/2021 |

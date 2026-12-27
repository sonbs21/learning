# AWS managed policies for Amazon Virtual Private Cloud

> Nguồn: **Amazon VPC User Guide — AWS managed policies for Amazon Virtual Private Cloud**
> <https://docs.aws.amazon.com/vpc/latest/userguide/security-iam-awsmanpol.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [AWS managed policy: AmazonVPCFullAccess](#1-aws-managed-policy-amazonvpcfullaccess)
2. [AWS managed policy: AmazonVPCReadOnlyAccess](#2-aws-managed-policy-amazonvpcreadonlyaccess)
3. [AWS managed policy: AmazonVPCCrossAccountNetworkInterfaceOperations](#3-aws-managed-policy-amazonvpccrossaccountnetworkinterfaceoperations)
4. [AWS managed policy: AWSServiceRoleForNATGateway](#4-aws-managed-policy-awsservicerolefornatgateway)
5. [Các cập nhật của Amazon VPC đối với AWS managed policy](#5-các-cập-nhật-của-amazon-vpc-đối-với-aws-managed-policy)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

AWS managed policy là policy độc lập do AWS tạo và quản trị. AWS managed policy được thiết kế để cung cấp quyền cho nhiều use case phổ biến, để bạn có thể bắt đầu gán quyền cho user, group và role.

Lưu ý rằng AWS managed policy có thể không cấp quyền least-privilege cho use case cụ thể của bạn, vì chúng dành cho mọi khách hàng AWS. AWS khuyến nghị bạn giảm quyền hơn nữa bằng cách định nghĩa các [customer managed policy](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies_managed-vs-inline.html#customer-managed-policies) riêng cho use case của mình.

Bạn không thể thay đổi các quyền định nghĩa trong AWS managed policy. Nếu AWS cập nhật các quyền định nghĩa trong một AWS managed policy, bản cập nhật ảnh hưởng tới mọi principal identity (user, group và role) được gắn policy đó. AWS thường cập nhật một AWS managed policy khi có dịch vụ AWS mới ra mắt hoặc có thao tác API mới cho các dịch vụ hiện có.

Để biết thêm thông tin, xem [AWS managed policies](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies_managed-vs-inline.html#aws-managed-policies) trong *IAM User Guide*.

---

<a id="security-iam-awsmanpol-AmazonVPCFullAccess"></a>

## 1. AWS managed policy: AmazonVPCFullAccess

**📘 Theo docs AWS**

Bạn có thể gắn policy `AmazonVPCFullAccess` vào các IAM identity. Policy này cấp các quyền cho phép toàn quyền truy cập Amazon VPC.

Để xem các quyền của policy này, xem [AmazonVPCFullAccess](https://docs.aws.amazon.com/aws-managed-policy/latest/reference/AmazonVPCFullAccess.html) trong *AWS Managed Policy Reference*.

---

<a id="security-iam-awsmanpol-AmazonVPCReadOnlyAccess"></a>

## 2. AWS managed policy: AmazonVPCReadOnlyAccess

**📘 Theo docs AWS**

Bạn có thể gắn policy `AmazonVPCReadOnlyAccess` vào các IAM identity. Policy này cấp các quyền cho phép truy cập chỉ đọc Amazon VPC.

Để xem các quyền của policy này, xem [AmazonVPCReadOnlyAccess](https://docs.aws.amazon.com/aws-managed-policy/latest/reference/AmazonVPCReadOnlyAccess.html) trong *AWS Managed Policy Reference*.

---

<a id="security-iam-awsmanpol-AmazonVPCCrossAccountNetworkInterfaceOperations"></a>

## 3. AWS managed policy: AmazonVPCCrossAccountNetworkInterfaceOperations

**📘 Theo docs AWS**

Bạn có thể gắn policy `AmazonVPCCrossAccountNetworkInterfaceOperations` vào các IAM identity. Policy này cấp các quyền cho phép identity tạo network interface và gắn chúng vào các tài nguyên xuyên tài khoản.

Để xem các quyền của policy này, xem [AmazonVPCCrossAccountNetworkInterfaceOperations](https://docs.aws.amazon.com/aws-managed-policy/latest/reference/AmazonVPCCrossAccountNetworkInterfaceOperations.html) trong *AWS Managed Policy Reference*.

---

<a id="security-iam-awsmanpol-AWSServiceRoleForNATGateway"></a>

## 4. AWS managed policy: AWSServiceRoleForNATGateway

**📘 Theo docs AWS**

Bạn có thể gắn policy `AWSServiceRoleForNATGateway` vào các IAM identity. Policy này cấp các quyền cho phép identity làm việc thay bạn để tự động scale regional NAT Gateway.

Để xem các quyền của policy này, xem [AWSServiceRoleForNATGateway](https://docs.aws.amazon.com/aws-managed-policy/latest/reference/AWSServiceRoleForNATGateway.html) trong *AWS Managed Policy Reference*.

---

<a id="security-iam-awsmanpol-updates"></a>

## 5. Các cập nhật của Amazon VPC đối với AWS managed policy

**📘 Theo docs AWS**

Xem chi tiết các cập nhật của AWS managed policy cho Amazon VPC kể từ khi dịch vụ này bắt đầu theo dõi các thay đổi vào tháng 3, 2021.

| Thay đổi | Mô tả | Ngày |
| --- | --- | --- |
| [AmazonVPCFullAccess](#security-iam-awsmanpol-AmazonVPCFullAccess) – Cập nhật policy đang có | Các action được thêm vào managed policy AWSIPAMServiceRolePolicy (ec2:ModifyManagedPrefixList, ec2:DescribeManagedPrefixLists và ec2:GetManagedPrefixListEntries) để cho phép IPAM sửa và đọc managed prefix list. | 31 tháng 10, 2025 |
| [AWSServiceRoleForNATGateway](#security-iam-awsmanpol-AWSServiceRoleForNATGateway) – Policy mới | Policy AWSServiceRoleForNATGateway mới cho phép identity tự động scale regional NAT Gateway. | 19 tháng 11, 2025 |
| [AmazonVPCFullAccess](#security-iam-awsmanpol-AmazonVPCFullAccess) – Cập nhật policy đang có | Thêm các action AssociateSecurityGroupVpc, DescribeSecurityGroupVpcAssociations và DisassociateSecurityGroupVpc, cho phép bạn liên kết, hủy liên kết và xem các liên kết của security group với VPC. | 9 tháng 12, 2024 |
| [AmazonVPCReadOnlyAccess](#security-iam-awsmanpol-AmazonVPCReadOnlyAccess) – Cập nhật policy đang có | Thêm action DescribeSecurityGroupVpcAssociations, cho phép bạn xem các liên kết của security group với VPC. | 9 tháng 12, 2024 |
| [AmazonVPCFullAccess](#security-iam-awsmanpol-AmazonVPCFullAccess) – Cập nhật policy đang có | Thêm action GetSecurityGroupsForVpc, cho phép bạn lấy các security group dùng được trong VPC. | 8 tháng 2, 2024 |
| [AmazonVPCReadOnlyAccess](#security-iam-awsmanpol-AmazonVPCReadOnlyAccess) – Cập nhật policy đang có | Thêm action GetSecurityGroupsForVpc, cho phép bạn lấy các security group dùng được trong VPC. | 8 tháng 2, 2024 |
| [AmazonVPCCrossAccountNetworkInterfaceOperations](#security-iam-awsmanpol-AmazonVPCCrossAccountNetworkInterfaceOperations) – Cập nhật policy đang có | Thêm các action AssignIpv6Addresses và UnassignIpv6Addresses, cho phép bạn quản lý các địa chỉ IPv6 liên kết với network interface. | 25 tháng 9, 2023 |
| [AmazonVPCReadOnlyAccess](#security-iam-awsmanpol-AmazonVPCReadOnlyAccess) – Cập nhật policy đang có | Thêm action DescribeSecurityGroupRules, cho phép bạn xem [các quy tắc security group](09-05-01-security-group-rules.md). | 2 tháng 8, 2021 |
| [AmazonVPCFullAccess](#security-iam-awsmanpol-AmazonVPCFullAccess) – Cập nhật policy đang có | Thêm các action DescribeSecurityGroupRules và ModifySecurityGroupRules, cho phép bạn xem và sửa [các quy tắc security group](09-05-01-security-group-rules.md). | 2 tháng 8, 2021 |
| [AmazonVPCFullAccess](#security-iam-awsmanpol-AmazonVPCFullAccess) – Cập nhật policy đang có | Thêm các action cho carrier gateway, IPv6 pool, local gateway và local gateway route table. | 23 tháng 6, 2021 |
| [AmazonVPCReadOnlyAccess](#security-iam-awsmanpol-AmazonVPCReadOnlyAccess) – Cập nhật policy đang có | Thêm các action cho carrier gateway, IPv6 pool, local gateway và local gateway route table. | 23 tháng 6, 2021 |

**💡 Giải thích thêm**

- Dòng đầu bảng ghi thay đổi thuộc `AmazonVPCFullAccess`, nhưng phần mô tả lại nói về `AWSIPAMServiceRolePolicy`. Đây là điểm không khớp trong trang gốc.

# AWS-managed prefix lists

> Nguồn: **Amazon VPC User Guide — AWS-managed prefix lists**
> <https://docs.aws.amazon.com/vpc/latest/userguide/working-with-aws-managed-prefix-lists.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Các AWS-managed prefix list hiện có](#1-các-aws-managed-prefix-list-hiện-có)
2. [Weight của AWS-managed prefix list](#2-weight-của-aws-managed-prefix-list)
3. [Dùng AWS-managed prefix list](#3-dùng-aws-managed-prefix-list)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

AWS-managed prefix list là các tập dải địa chỉ IP của các dịch vụ AWS. Các prefix list này do Amazon Web Services duy trì và cung cấp cách tham chiếu các địa chỉ IP mà nhiều dịch vụ AWS sử dụng. Điều này đặc biệt hữu ích khi cấu hình security group hoặc các biện pháp kiểm soát cấp mạng khác trong VPC.

Các prefix list bao phủ nhiều dịch vụ AWS, gồm S3, DynamoDB và nhiều dịch vụ khác. Khi dùng managed prefix list, bạn đảm bảo cấu hình mạng của mình luôn cập nhật và tính đúng các địa chỉ IP mà các dịch vụ AWS bạn phụ thuộc đang dùng. Điều này giúp đơn giản hóa các tác vụ mạng và giảm công sức duy trì thủ công danh sách địa chỉ IP.

Ngoài lợi ích thực tế, dùng managed prefix list còn phù hợp với các thực hành bảo mật tốt nhất của AWS. Nhờ dựa vào thông tin địa chỉ IP chính thức do AWS cung cấp, bạn giảm thiểu rủi ro cấu hình sai hoặc các sự cố kết nối ngoài dự kiến. Điều này đặc biệt quan trọng với các ứng dụng trọng yếu hoặc workload có yêu cầu tuân thủ nghiêm ngặt.

---

<a id="available-aws-managed-prefix-lists"></a>

## 1. Các AWS-managed prefix list hiện có

**📘 Theo docs AWS**

Các dịch vụ sau cung cấp AWS-managed prefix list.

| Dịch vụ | Tên prefix list | Weight |
| --- | --- | --- |
| [Amazon CloudFront](https://docs.aws.amazon.com/AmazonCloudFront/latest/DeveloperGuide/LocationsOfEdgeServers.html#managed-prefix-list) | com.amazonaws.global.cloudfront.origin-facing (IPv4)<br />com.amazonaws.global.ipv6.cloudfront.origin-facing (IPv6) | 55 |
| Amazon DynamoDB | com.amazonaws.*region*.dynamodb | 1 |
| [Amazon EC2 Instance Connect](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/ec2-instance-connect-prerequisites.html#ec2-instance-connect-setup-security-group) | com.amazonaws.*region*.ec2-instance-connect | 2 |
| | com.amazonaws.*region*.ipv6.ec2-instance-connect | 2 |
| AWS Ground Station | com.amazonaws.global.groundstation | 5 |
| [Amazon Route 53](https://docs.aws.amazon.com/Route53/latest/DeveloperGuide/dns-failover-router-firewall-rules.html) | com.amazonaws.*region*.ipv6.route53-healthchecks | 25 |
| | com.amazonaws.*region*.route53-healthchecks | 25 |
| Amazon S3 | com.amazonaws.*region*.s3 | 1 |
| Amazon S3 Express One Zone | com.amazonaws.*region*.s3express | 6 |
| AWS Secrets Manager | com.amazonaws.*region*.secretsmanager-managed-external-secrets | 20 |
| [Amazon VPC Lattice](https://docs.aws.amazon.com/vpc-lattice/latest/ug/security-groups.html#managed-prefix-list) | com.amazonaws.*region*.vpc-lattice | 10 |
| | com.amazonaws.*region*.ipv6.vpc-lattice | 10 |

**Xem các AWS-managed prefix list bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Managed Prefix Lists**.
1. Trong ô tìm kiếm, thêm bộ lọc **Owner ID: AWS**.

**Xem các AWS-managed prefix list bằng AWS CLI**

Dùng lệnh [describe-managed-prefix-lists](https://docs.aws.amazon.com/cli/latest/reference/ec2/describe-managed-prefix-lists.html) như sau.

```
aws ec2 describe-managed-prefix-lists --filters Name=owner-id,Values=AWS
```

---

<a id="aws-managed-prefix-list-weights"></a>

## 2. Weight của AWS-managed prefix list

**📘 Theo docs AWS**

Weight của một AWS-managed prefix list là số entry mà nó chiếm trong một tài nguyên.

Ví dụ, weight của managed prefix list của Amazon CloudFront là 55. Điều này ảnh hưởng tới các quota Amazon VPC của bạn như sau:

- **Security group** – [Quota mặc định](../13%20-%20Quotas/13-00-amazon-vpc-limits.md#vpc-limits-security-groups) là 60 quy tắc, chỉ còn chỗ cho 5 quy tắc nữa trong một security group. Bạn có thể [yêu cầu tăng quota](https://console.aws.amazon.com/servicequotas/home/services/vpc/quotas/L-0EA8095F) này. Hoặc, bạn có thể đặt giá trị MaxRules cao hơn cho security group. Để biết thêm thông tin, xem [Maximum rules (MaxRules)](../09%20-%20Security/09-05-01-security-group-rules.md#security-group-max-rules).
- **Route table** – [Quota mặc định](../13%20-%20Quotas/13-00-amazon-vpc-limits.md#vpc-limits-route-tables) là 50 route, nên bạn phải [yêu cầu tăng quota](https://console.aws.amazon.com/servicequotas/home/services/vpc/quotas/L-93826ACB) trước khi có thể thêm prefix list này vào route table.

**💡 Giải thích thêm**

- Phép tính: security group 60 − 55 = còn **5** quy tắc. Route table 50 < 55 → **không đủ chỗ** nếu chưa tăng quota.

---

<a id="use-aws-managed-prefix-list"></a>

## 3. Dùng AWS-managed prefix list

**📘 Theo docs AWS**

AWS-managed prefix list do AWS tạo và duy trì, bất kỳ ai có tài khoản AWS đều dùng được. Bạn không thể tạo, sửa, chia sẻ hay xóa AWS-managed prefix list.

Cũng như customer-managed prefix list, bạn có thể dùng AWS-managed prefix list với các tài nguyên AWS như security group và route table. Để biết thêm thông tin, xem [Optimize AWS infrastructure management with prefix lists](04-04-03-managed-prefix-lists-referencing.md).

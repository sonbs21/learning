# Control traffic to your AWS resources using security groups

> Nguồn: **Amazon VPC User Guide — Control traffic to your AWS resources using security groups**
> <https://docs.aws.amazon.com/vpc/latest/userguide/vpc-security-groups.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Kiến thức cơ bản về security group](#1-kiến-thức-cơ-bản-về-security-group)
2. [Ví dụ về security group](#2-ví-dụ-về-security-group)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

*Security group* kiểm soát traffic được phép tới và rời các tài nguyên liên kết với nó. Ví dụ, sau khi bạn liên kết security group với một EC2 instance, nó kiểm soát inbound và outbound traffic của instance.

Khi bạn tạo VPC, VPC đi kèm một default security group. Bạn có thể tạo thêm security group cho VPC, mỗi cái có các quy tắc inbound và outbound riêng. Bạn có thể chỉ định nguồn, dải cổng và giao thức cho mỗi quy tắc inbound. Bạn có thể chỉ định đích, dải cổng và giao thức cho mỗi quy tắc outbound.

Sơ đồ sau cho thấy một VPC có một subnet, một internet gateway và một security group. Subnet chứa một EC2 instance. Security group được gán cho instance. Security group hoạt động như một firewall ảo. Chỉ traffic được các quy tắc security group cho phép mới tới được instance. Ví dụ, nếu security group chứa một quy tắc cho phép ICMP traffic tới instance từ mạng của bạn, bạn có thể ping instance từ máy tính của mình. Nếu security group không chứa quy tắc cho phép SSH traffic, bạn không thể kết nối tới instance bằng SSH.

![Security group hoạt động như firewall ảo cho EC2 instance trong subnet của VPC.](https://docs.aws.amazon.com/vpc/latest/userguide/images/security-group-overview.png)

**Các chủ đề**

- [Security group rules](09-05-01-security-group-rules.md)
- [Default security groups](09-05-02-default-security-group.md)
- [Create a security group](09-05-03-creating-security-groups.md)
- [Configure security group rules](09-05-04-working-with-security-group-rules.md)
- [Set maximum rules](09-05-05-set-security-group-max-rules.md)
- [Delete a security group](09-05-06-deleting-security-groups.md)
- [Associate security groups with multiple VPCs](09-05-07-security-group-assoc.md)
- [Share security groups with AWS Organizations](09-05-08-security-group-sharing.md)

**Giá**

Không mất thêm phí khi dùng security group.

---

<a id="security-group-basics"></a>

## 1. Kiến thức cơ bản về security group

**📘 Theo docs AWS**

- Bạn có thể gán security group cho các tài nguyên được tạo trong cùng VPC với security group, hoặc cho các tài nguyên trong VPC khác nếu dùng [tính năng Security Group VPC Association](09-05-07-security-group-assoc.md) để liên kết security group với các VPC khác trong cùng Region. Bạn cũng có thể gán nhiều security group cho một tài nguyên.
- Khi tạo security group, bạn phải cung cấp tên và mô tả. Các quy tắc sau được áp dụng:
  - Tên security group phải là duy nhất trong VPC.
  - Tên security group không phân biệt chữ hoa chữ thường.
  - Tên và mô tả có thể dài tối đa 255 ký tự.
  - Tên và mô tả chỉ được dùng các ký tự sau: a-z, A-Z, 0-9, dấu cách, và .\_-:/()\#,@[]\+=&;{}\!$\*.
  - Khi tên có dấu cách ở cuối, AWS cắt bỏ dấu cách đó. Ví dụ, nếu bạn nhập "Test Security Group " làm tên, AWS lưu là "Test Security Group".
  - Tên security group không được bắt đầu bằng `sg-`.
- Security group là stateful. Ví dụ, nếu bạn gửi request từ một instance, response traffic của request đó được phép tới instance bất kể các quy tắc security group inbound. Phản hồi cho inbound traffic được cho phép thì được phép rời instance, bất kể các quy tắc outbound.
- Security group không lọc traffic tới và từ các mục sau:
  - Amazon Domain Name Services (DNS)
  - Amazon Dynamic Host Configuration Protocol (DHCP)
  - Amazon EC2 instance metadata
  - Amazon ECS task metadata endpoint
  - Kích hoạt license cho Windows instance
  - Amazon Time Sync Service
  - Các địa chỉ IP dành riêng do default VPC router dùng
- Có các quota về số security group bạn có thể tạo cho mỗi VPC, số quy tắc bạn có thể thêm vào mỗi security group, và số security group bạn có thể liên kết với một network interface.

  Để biết thêm thông tin, xem [Amazon VPC quotas](../13%20-%20Quotas/13-00-amazon-vpc-limits.md).

  Bạn cũng có thể đặt số quy tắc tối đa (MaxRules) trên từng security group. Với MaxRules, các security group liên kết với cùng một network interface có thể có các giới hạn khác nhau. Để biết thêm thông tin, xem [Set the maximum number of rules for a security group](09-05-05-set-security-group-max-rules.md).

**Best practice**

- Chỉ cấp quyền tạo và sửa security group cho các IAM principal cụ thể.
- Tạo số security group tối thiểu bạn cần, để giảm nguy cơ sai sót. Dùng mỗi security group để quản lý quyền truy cập các tài nguyên có chức năng và yêu cầu bảo mật tương tự.
- Khi thêm các quy tắc inbound cho cổng 22 (SSH) hoặc 3389 (RDP) để truy cập EC2 instance, chỉ cho phép các dải địa chỉ IP cụ thể. Nếu bạn chỉ định 0.0.0.0/0 (IPv4) và ::/ (IPv6), bất kỳ ai cũng có thể truy cập instance từ mọi địa chỉ IP bằng giao thức đã chỉ định.
- Không mở các dải cổng lớn. Đảm bảo việc truy cập qua mỗi cổng chỉ giới hạn cho các nguồn hoặc đích cần nó.
- Cân nhắc tạo network ACL có các quy tắc tương tự security group, để thêm một lớp bảo mật cho VPC. Để biết thêm về khác biệt giữa security group và network ACL, xem [Compare security groups and network ACLs](09-04-infrastructure-security.md#VPC_Security_Comparison).

**💡 Giải thích thêm**

- `::/ (IPv6)` là lỗi thiếu ký tự trong trang gốc. Dải "mọi địa chỉ IPv6" viết đúng là `::/0`.

---

<a id="security-group-example-details"></a>

## 2. Ví dụ về security group

**📘 Theo docs AWS**

Sơ đồ sau cho thấy một VPC có hai security group và hai subnet. Các instance trong subnet A có cùng yêu cầu kết nối, nên được liên kết với security group 1. Các instance trong subnet B có cùng yêu cầu kết nối, nên được liên kết với security group 2. Các quy tắc security group cho phép traffic như sau:

- Quy tắc inbound thứ nhất trong security group 1 cho phép SSH traffic tới các instance trong subnet A từ dải địa chỉ đã chỉ định (ví dụ, một dải trong mạng của bạn).
- Quy tắc inbound thứ hai trong security group 1 cho phép các instance trong subnet A giao tiếp với nhau bằng mọi giao thức và cổng.
- Quy tắc inbound thứ nhất trong security group 2 cho phép các instance trong subnet B giao tiếp với nhau bằng mọi giao thức và cổng.
- Quy tắc inbound thứ hai trong security group 2 cho phép các instance trong subnet A giao tiếp với các instance trong subnet B bằng SSH.
- Cả hai security group dùng quy tắc outbound mặc định, cho phép mọi traffic.

![VPC có hai subnet, mỗi subnet liên kết với một security group khác nhau.](https://docs.aws.amazon.com/vpc/latest/userguide/images/security-group-details.png)

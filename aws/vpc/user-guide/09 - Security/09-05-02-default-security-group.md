# Default security groups for your VPCs

> Nguồn: **Amazon VPC User Guide — Default security groups for your VPCs**
> <https://docs.aws.amazon.com/vpc/latest/userguide/default-security-group.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Kiến thức cơ bản về default security group](#1-kiến-thức-cơ-bản-về-default-security-group)
2. [Các quy tắc mặc định](#2-các-quy-tắc-mặc-định)
3. [Ví dụ](#3-ví-dụ)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Các default VPC và mọi VPC bạn tạo đều đi kèm một default security group. Tên của default security group là "default".

AWS khuyến nghị bạn tạo security group cho các tài nguyên hoặc nhóm tài nguyên cụ thể thay vì dùng default security group. Tuy nhiên, nếu bạn không liên kết security group với một số tài nguyên lúc tạo, AWS liên kết chúng với default security group. Ví dụ, nếu bạn không chỉ định security group khi khởi chạy EC2 instance, AWS liên kết instance với default security group của VPC.

---

<a id="default-security-group-basics"></a>

## 1. Kiến thức cơ bản về default security group

**📘 Theo docs AWS**

- Bạn có thể thay đổi các quy tắc của default security group.
- Bạn có thể đặt số quy tắc tối đa (MaxRules) cho default security group. Để biết thêm thông tin, xem [Maximum rules (MaxRules)](09-05-01-security-group-rules.md#security-group-max-rules).
- Bạn không thể xóa default security group. Nếu bạn cố xóa default security group, AWS trả về error code sau: `Client.CannotDelete`.

---

<a id="default-security-group-default-rules"></a>

## 2. Các quy tắc mặc định

**📘 Theo docs AWS**

Bảng sau mô tả các quy tắc inbound mặc định của default security group.

| Nguồn | Giao thức | Dải cổng | Mô tả |
| --- | --- | --- | --- |
| *sg-1234567890abcdef0* | Tất cả | Tất cả | Cho phép inbound traffic từ mọi tài nguyên được gán security group này. Nguồn là ID của security group này. |

Bảng sau mô tả các quy tắc outbound mặc định của default security group.

| Đích | Giao thức | Dải cổng | Mô tả |
| --- | --- | --- | --- |
| 0.0.0.0/0 | Tất cả | Tất cả | Cho phép toàn bộ outbound IPv4 traffic. |
| ::/0 | Tất cả | Tất cả | Cho phép toàn bộ outbound IPv6 traffic. Quy tắc này chỉ được thêm nếu VPC có IPv6 CIDR block liên kết. |

---

<a id="default-security-group-example"></a>

## 3. Ví dụ

**📘 Theo docs AWS**

Sơ đồ sau cho thấy một VPC có một default security group, một internet gateway và một NAT gateway. Default security group chỉ chứa các quy tắc mặc định, và được liên kết với hai EC2 instance chạy trong VPC. Trong tình huống này, mỗi instance có thể nhận inbound traffic từ instance kia trên mọi cổng và giao thức. Các quy tắc mặc định không cho phép instance nhận traffic từ internet gateway hoặc NAT gateway. Nếu các instance phải nhận thêm traffic, AWS khuyến nghị bạn tạo một security group có các quy tắc cần thiết và liên kết security group mới với instance thay cho default security group.

![VPC có hai subnet, default security group, hai EC2 instance, internet gateway và NAT gateway.](https://docs.aws.amazon.com/vpc/latest/userguide/images/default-security-group.png)

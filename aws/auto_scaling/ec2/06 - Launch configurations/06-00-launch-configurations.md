# Auto Scaling launch configurations

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Auto Scaling launch configurations**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/launch-configurations.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Thuật ngữ kỹ thuật (launch configuration, Auto Scaling group, AMI…) giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Launch configuration là gì](#1-launch-configuration-là-gì)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

> **Quan trọng**
> Giới hạn:
> - Kể từ ngày **1 tháng 1 năm 2023**, launch configuration không còn hỗ trợ các instance type mới của Amazon EC2. Điều này bao gồm mọi instance type được thêm vào một AWS Region sau lần ra mắt ban đầu của Region đó.
> - Các tài khoản tạo vào hoặc sau ngày **1 tháng 6 năm 2023** không thể tạo launch configuration mới bằng console.
> - Các tài khoản tạo vào hoặc sau ngày **1 tháng 10 năm 2024** không thể tạo launch configuration mới bằng **bất kỳ cách nào** (console, API, AWS CLI hay CloudFormation).
>
> Hãy migrate sang launch template để chắc chắn bạn không cần tạo launch configuration mới, bây giờ hay trong tương lai. Để biết cách migrate Auto Scaling group sang launch template, xem [Migrate your Auto Scaling groups to launch templates](../05%20-%20Launch%20templates/05-03-migrate-to-launch-templates.md).

> **Lưu ý**
> Có thể bạn vẫn tạo được launch configuration với một instance type không còn được hỗ trợ ở một Region. Chúng tôi khuyên bạn migrate sang launch template.

**💡 Giải thích thêm**

| Mốc | Hạn chế |
|---|---|
| 2023-01-01 | Launch configuration không hỗ trợ instance type mới |
| Tài khoản tạo từ 2023-06-01 | Không tạo launch configuration mới qua console |
| Tài khoản tạo từ 2024-10-01 | Không tạo launch configuration mới bằng bất kỳ cách nào |

---

## 1. Launch configuration là gì

**📘 Theo docs AWS**

Chúng tôi cung cấp thông tin về launch configuration cho những khách hàng chưa migrate từ launch configuration sang launch template. *Launch configuration* là một template cấu hình instance mà Auto Scaling group dùng để launch EC2 instance. Khi tạo launch configuration, bạn chỉ định thông tin cho instance. Bao gồm ID của Amazon Machine Image (AMI), instance type, một key pair, một hoặc nhiều security group, và một block device mapping. Nếu bạn từng launch EC2 instance, bạn đã chỉ định chính những thông tin này để launch instance.

Bạn có thể dùng một launch configuration cho nhiều Auto Scaling group. Tuy nhiên, mỗi Auto Scaling group tại một thời điểm chỉ dùng được **một** launch configuration, và bạn **không thể sửa** launch configuration sau khi đã tạo. Để thay đổi launch configuration của một Auto Scaling group, bạn phải tạo một launch configuration mới rồi cập nhật Auto Scaling group dùng nó.

**Các trang con**

- [Create a launch configuration](06-01-create-launch-config.md)
- [Change the launch configuration for an Auto Scaling group](06-02-change-launch-config.md)

**💡 Giải thích thêm**

```
launch configuration (không sửa được)
   ├── dùng chung cho nhiều Auto Scaling group được
   └── muốn đổi cấu hình → tạo launch configuration mới → cập nhật group trỏ sang nó
```

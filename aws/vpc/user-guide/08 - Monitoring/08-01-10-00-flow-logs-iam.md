# Identity and access management in VPC Flow Logs

> Nguồn: **Amazon VPC User Guide — Identity and access management in VPC Flow Logs**
> <https://docs.aws.amazon.com/vpc/latest/userguide/flow-logs-iam.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

AWS dùng security credential để nhận diện bạn và cấp cho bạn quyền truy cập các tài nguyên AWS. Bạn có thể dùng các tính năng của AWS Identity and Access Management (IAM) để cho phép user, dịch vụ và ứng dụng khác dùng tài nguyên AWS của bạn, đầy đủ hoặc giới hạn, mà không phải chia sẻ security credential.

Phần này mô tả các AWS service-linked role được tạo riêng cho VPC Flow Logs và các managed policy gắn với service-linked role của VPC Flow Logs. Để biết thêm về AWS IAM role và policy, xem [Roles terms and concepts](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_roles.html#id_roles_terms-and-concepts) trong *IAM User Guide*.

Để biết thêm về identity and access management cho VPC, xem [Identity and access management for Amazon VPC](../09%20-%20Security/09-03-00-security-iam.md) trong *Amazon VPC User Guide*.

**Các chủ đề**

- [Using service-linked roles for VPC Flow Logs](08-01-10-01-flow-logs-slr.md)
- [AWS managed policies for VPC Flow Logs](08-01-10-02-flow-logs-managed-policy.md)

# AWS managed policies for AWS PrivateLink

> Nguồn: **AWS PrivateLink Guide — AWS managed policies for AWS PrivateLink**
> <https://docs.aws.amazon.com/vpc/latest/privatelink/security-iam-awsmanpol.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Các cập nhật của AWS PrivateLink đối với AWS managed policy](#1-các-cập-nhật-của-aws-privatelink-đối-với-aws-managed-policy)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

AWS managed policy là policy độc lập do AWS tạo và quản trị. AWS managed policy được thiết kế để cung cấp quyền cho nhiều use case phổ biến, để bạn có thể bắt đầu gán quyền cho user, group và role.

Lưu ý rằng AWS managed policy có thể không cấp quyền least-privilege cho use case cụ thể của bạn, vì chúng dành cho mọi khách hàng AWS. AWS khuyến nghị bạn giảm quyền hơn nữa bằng cách định nghĩa các [customer managed policy](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies_managed-vs-inline.html#customer-managed-policies) riêng cho use case của mình.

Bạn không thể thay đổi các quyền định nghĩa trong AWS managed policy. Nếu AWS cập nhật các quyền định nghĩa trong một AWS managed policy, bản cập nhật ảnh hưởng tới mọi principal identity (user, group và role) được gắn policy đó. AWS thường cập nhật một AWS managed policy khi có dịch vụ AWS mới ra mắt hoặc có thao tác API mới cho các dịch vụ hiện có.

Để biết thêm thông tin, xem [AWS managed policies](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies_managed-vs-inline.html#aws-managed-policies) trong *IAM User Guide*.

---

<a id="security-iam-awsmanpol-updates"></a>

## 1. Các cập nhật của AWS PrivateLink đối với AWS managed policy

**📘 Theo docs AWS**

Xem chi tiết các cập nhật của AWS managed policy cho AWS PrivateLink kể từ khi dịch vụ này bắt đầu theo dõi các thay đổi. Để nhận cảnh báo tự động về các thay đổi của trang này, đăng ký RSS feed trên trang Document history của AWS PrivateLink.

| Thay đổi | Mô tả | Ngày |
| --- | --- | --- |
| AWS PrivateLink bắt đầu theo dõi các thay đổi | AWS PrivateLink bắt đầu theo dõi các thay đổi của AWS managed policy của mình. | 1 tháng 3, 2021 |

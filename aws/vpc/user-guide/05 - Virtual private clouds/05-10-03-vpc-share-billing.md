# Billing and metering for owner and participants

> Nguồn: **Amazon VPC User Guide — Billing and metering for owner and participants**
> <https://docs.aws.amazon.com/vpc/latest/userguide/vpc-share-billing.html>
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

Phần này nêu chi tiết về thanh toán và đo lường cho bên sở hữu shared subnet và cho bên làm việc với shared subnet:

- Trong một shared VPC, mỗi participant trả tiền cho tài nguyên ứng dụng của mình, gồm Amazon EC2 instance, database Amazon Relational Database Service, Amazon Redshift cluster và AWS Lambda function. Participant cũng trả phí truyền dữ liệu giữa các Availability Zone, cũng như phí truyền dữ liệu qua VPC peering connection, qua internet gateway và qua AWS Direct Connect gateway.
- VPC owner trả phí theo giờ (khi áp dụng), phí xử lý dữ liệu và phí truyền dữ liệu qua NAT gateway, virtual private gateway, transit gateway, AWS PrivateLink và VPC endpoint. Ngoài ra, địa chỉ public IPv4 dùng trong shared VPC được tính phí cho VPC owner. Để biết thêm về giá địa chỉ public IPv4, xem tab **Public IPv4 Address** trên [trang giá Amazon VPC](https://aws.amazon.com/vpc/pricing/).
- Truyền dữ liệu trong cùng một Availability Zone (định danh duy nhất bằng AZ-ID) là miễn phí, bất kể tài nguyên giao tiếp thuộc tài khoản nào.

**💡 Giải thích thêm**

| Khoản phí | Participant | Owner |
| --- | --- | --- |
| Tài nguyên ứng dụng (EC2, RDS, Redshift, Lambda) | ✔ | |
| Truyền dữ liệu giữa các AZ, qua peering, internet gateway, Direct Connect gateway | ✔ | |
| NAT gateway, virtual private gateway, transit gateway, PrivateLink, VPC endpoint | | ✔ |
| Địa chỉ public IPv4 | | ✔ |

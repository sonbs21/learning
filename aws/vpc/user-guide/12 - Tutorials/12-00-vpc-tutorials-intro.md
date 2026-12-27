# VPC Tutorials

> Nguồn: **Amazon VPC User Guide — VPC Tutorials**
> <https://docs.aws.amazon.com/vpc/latest/userguide/vpc-tutorials-intro.html>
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

Amazon Virtual Private Cloud (VPC) là nền tảng của hạ tầng mạng trên AWS. Trong khi AWS Management Console cung cấp giao diện thân thiện với người dùng, AWS Command Line Interface (CLI) linh hoạt hơn và có khả năng tự động hóa tốt hơn để tạo và quản lý tài nguyên VPC.

Hướng dẫn này trình bày hai tình huống triển khai VPC thiết yếu:

- Thiết lập VPC cơ bản có public subnet, lý tưởng cho các ứng dụng web đơn giản
- Cấu hình VPC nâng cao có cả private subnet và public subnet dùng NAT gateway, phù hợp cho các ứng dụng nhiều tầng

Khi làm theo các tutorial này, bạn sẽ học cách:

- Tạo VPC với các cấu hình subnet khác nhau
- Thiết lập internet gateway và NAT gateway
- Cấu hình route table và security group
- Dùng các lệnh AWS CLI để quản lý hạ tầng mạng
- Áp dụng các best practice về mạng của AWS

Hãy bắt đầu xây dựng hạ tầng mạng AWS bằng dòng lệnh.

**Các chủ đề**

- [Getting started with Amazon VPC using the AWS CLI](12-01-getting-started-with-amazon-vpc-using-the-aws-cli.md)
- [Create a VPC with private subnets and NAT gateways using AWS CLI](12-02-create-a-vpc-with-private-subnets-and-nat-gateways-using-aws-cli.md)

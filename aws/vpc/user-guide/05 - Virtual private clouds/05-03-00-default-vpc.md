# Default VPCs

> Nguồn: **Amazon VPC User Guide — Default VPCs**
> <https://docs.aws.amazon.com/vpc/latest/userguide/default-vpc.html>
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

Khi bắt đầu dùng Amazon VPC, bạn có một default VPC trong mỗi AWS Region. Default VPC có sẵn một public subnet trong mỗi Availability Zone, một internet gateway và các thiết lập để bật phân giải DNS. Vì vậy, bạn có thể bắt đầu khởi chạy Amazon EC2 instance vào default VPC ngay lập tức. Bạn cũng có thể dùng các dịch vụ như Elastic Load Balancing, Amazon RDS và Amazon EMR trong default VPC.

Default VPC phù hợp để bắt đầu nhanh và để khởi chạy các instance công khai như blog hoặc website đơn giản. Bạn có thể sửa các thành phần của default VPC khi cần.

Bạn có thể thêm subnet vào default VPC. Để biết thêm thông tin, xem [Create a subnet](../06%20-%20Subnets/06-01-create-subnets.md).

**Các chủ đề**

- [Default VPC components](05-03-01-default-vpc-components.md)
- [Default subnets](05-03-02-default-subnet.md)
- [Work with your default VPC and default subnets](05-03-03-work-with-default-vpc.md)

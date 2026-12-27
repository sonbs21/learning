# Considerations for subnets associated with route server route tables

> Nguồn: **Amazon VPC User Guide — Considerations for subnets associated with route server route tables**
> <https://docs.aws.amazon.com/vpc/latest/userguide/route-server-subnet-considerations.html>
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

Nếu một route table của VPC có dynamic route từ route server, nó phải luôn được liên kết tường minh với ít nhất một subnet. Vì vậy:

- Bạn có thể xóa các subnet liên kết với route table, miễn là còn ít nhất một subnet khác liên kết với nó.
- Nếu bạn cố xóa subnet cuối cùng liên kết với route table trong khi vẫn còn dynamic route, request thất bại với lỗi `DependencyViolation`. Thông báo lỗi nói rằng route table có một dynamic route phụ thuộc.

Để xóa subnet liên kết cuối cùng, trước tiên làm một trong các việc sau:

- Rút lại các prefix đã quảng bá từ các route server peer, hoặc tắt route propagation tới route table.
- Liên kết route table với một subnet khác.

Để biết thêm thông tin, xem [Delete a subnet](06-07-subnet-deleting.md).

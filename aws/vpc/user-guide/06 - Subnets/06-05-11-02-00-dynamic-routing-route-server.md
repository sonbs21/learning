# Dynamic routing in your VPC using VPC Route Server

> Nguồn: **Amazon VPC User Guide — Dynamic routing in your VPC using VPC Route Server**
> <https://docs.aws.amazon.com/vpc/latest/userguide/dynamic-routing-route-server.html>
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

Amazon VPC Route Server đơn giản hóa việc định tuyến traffic giữa các workload triển khai trong một VPC và các internet gateway của VPC đó. Với tính năng này, VPC Route Server tự động cập nhật route table của VPC và của internet gateway bằng các route IPv4 hoặc IPv6 bạn ưu tiên, để đạt khả năng chịu lỗi định tuyến cho các workload đó. Nhờ vậy, bạn có thể tự động định tuyến lại traffic bên trong VPC, giúp việc quản lý định tuyến VPC dễ hơn và tăng khả năng tương tác với workload của bên thứ ba.

Route server hỗ trợ các loại route table sau:

- Route table của VPC không liên kết với subnet
- Subnet route table
- Route table của internet gateway

Route server không hỗ trợ các route table liên kết với virtual private gateway. Để propagate route vào một transit gateway route table, dùng [Transit Gateway Connect](https://docs.aws.amazon.com/vpc/latest/tgw/tgw-connect.html).

**Quota**

Để biết các quota liên quan tới Amazon VPC Route Server, xem [Route server quotas](../13%20-%20Quotas/13-00-amazon-vpc-limits.md#vpc-limits-route-servers).

**Giá**

Để biết chi phí liên quan tới Amazon VPC Route Server, xem tab [VPC Route Server](https://aws.amazon.com/vpc/pricing/) trên trang giá Amazon VPC.

**Các chủ đề**

- [Terminology](06-05-11-02-01-route-server-terms.md)
- [How Amazon VPC Route Server works](06-05-11-02-02-route-server-how-it-works.md)
- [Route server peer logging](06-05-11-02-03-route-server-peer-logging.md)
- [Considerations for subnets associated with route server route tables](06-05-11-02-04-route-server-subnet-considerations.md)
- [Get started tutorial](06-05-11-02-05-00-route-server-tutorial.md)

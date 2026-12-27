# VPC peering connections

> Nguồn: **Amazon VPC Peering Guide — VPC peering connections**
> <https://docs.aws.amazon.com/vpc/latest/peering/working-with-vpc-peering.html>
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

VPC peering cho phép bạn kết nối hai VPC ở cùng hoặc khác AWS Region. Nhờ đó, các instance trong một VPC có thể giao tiếp với các instance trong VPC kia như thể tất cả đều thuộc cùng một mạng.

VPC peering tạo một đường mạng trực tiếp giữa hai VPC bằng địa chỉ IPv4 private hoặc địa chỉ IPv6. Lưu lượng gửi giữa các VPC được kết nối không đi qua internet, kết nối VPN hay kết nối AWS Direct Connect. Điều này làm cho VPC peering trở thành cách an toàn để chia sẻ tài nguyên, chẳng hạn database hoặc web server, qua ranh giới VPC.

Để thiết lập VPC peering connection, bạn tạo một peering connection request từ một VPC và chủ sở hữu của VPC kia chấp nhận request. Sau khi kết nối được thiết lập, bạn có thể cập nhật route table để định tuyến lưu lượng giữa các VPC. Nhờ đó, các instance trong một VPC truy cập được tài nguyên trong VPC kia.

VPC peering là công cụ quan trọng để xây dựng kiến trúc nhiều VPC và chia sẻ tài nguyên qua ranh giới tổ chức trong AWS. Nó cung cấp một cách đơn giản, độ trễ thấp để kết nối các VPC mà không phải chịu sự phức tạp của việc cấu hình VPN hay dịch vụ mạng khác.

Dùng các quy trình sau để tạo và làm việc với VPC peering connection.

**Các chủ đề**

- [Create a VPC peering connection](03-01-create-vpc-peering-connection.md)
- [Accept or reject a VPC peering connection](03-02-accept-vpc-peering-connection.md)
- [Update your route tables for a VPC peering connection](03-03-vpc-peering-routing.md)
- [Update your security groups to reference peer security groups](03-04-vpc-peering-security-groups.md)
- [Enable DNS resolution for a VPC peering connection](03-05-vpc-peering-dns.md)
- [Enable multipath resilience for a VPC peering connection](03-06-00-enable-multipath-resilience-peering.md)
- [Delete a VPC peering connection](03-07-delete-vpc-peering-connection.md)
- [Troubleshoot a VPC peering connection](03-08-troubleshoot-vpc-peering-connections.md)

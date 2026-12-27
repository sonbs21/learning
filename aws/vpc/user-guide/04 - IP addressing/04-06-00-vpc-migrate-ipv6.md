# IPv6 support for your VPC

> Nguồn: **Amazon VPC User Guide — IPv6 support for your VPC**
> <https://docs.aws.amazon.com/vpc/latest/userguide/vpc-migrate-ipv6.html>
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

Nếu bạn có một VPC chỉ hỗ trợ IPv4, và các tài nguyên trong subnet được cấu hình chỉ dùng IPv4, bạn có thể thêm hỗ trợ IPv6 cho VPC và các tài nguyên. VPC có thể hoạt động ở chế độ dual-stack — các tài nguyên có thể giao tiếp qua IPv4, IPv6, hoặc cả hai. Giao tiếp IPv4 và IPv6 độc lập với nhau.

Bạn không thể tắt hỗ trợ IPv4 cho VPC và subnet; đây là hệ thống đánh địa chỉ IP mặc định của Amazon VPC và Amazon EC2.

**Các điểm cần cân nhắc**

- Không có lộ trình chuyển từ subnet IPv4-only sang subnet IPv6-only.
- Ví dụ này giả định bạn đã có một VPC với public subnet và private subnet. Để biết cách tạo VPC mới dùng với IPv6, xem [Create a VPC](../05%20-%20Virtual%20private%20clouds/05-04-create-vpc.md).
- Trước khi bắt đầu dùng IPv6, hãy đảm bảo bạn đã đọc về các đặc điểm của địa chỉ IPv6 trong Amazon VPC: [Compare IPv4 and IPv6](04-03-ipv4-ipv6-comparison.md).

**Các chủ đề**

- [Add IPv6 support for your VPC](04-06-01-vpc-migrate-ipv6-add.md)
- [Example dual-stack VPC configuration](04-06-02-vpc-migrate-ipv6-example.md)

**💡 Giải thích thêm**

- **Dual-stack** là chạy song song hai giao thức. Thêm IPv6 là **bổ sung**, không thay thế IPv4.

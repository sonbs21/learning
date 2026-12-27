# Associate Elastic IP addresses with resources in your VPC

> Nguồn: **Amazon VPC User Guide — Associate Elastic IP addresses with resources in your VPC**
> <https://docs.aws.amazon.com/vpc/latest/userguide/vpc-eips.html>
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

Địa chỉ Elastic IP là một địa chỉ IPv4 public, tĩnh, được thiết kế riêng cho tính chất động của điện toán đám mây. Tính năng này cho phép bạn liên kết một địa chỉ Elastic IP với bất kỳ instance hoặc network interface nào trong bất kỳ Virtual Private Cloud (VPC) nào thuộc tài khoản AWS của bạn. Dùng địa chỉ Elastic IP mang lại nhiều lợi ích, giúp đơn giản hóa việc quản lý và tăng khả năng phục hồi của hạ tầng trên cloud.

Một trong những lợi thế chính của địa chỉ Elastic IP là khả năng che giấu lỗi của một instance. Nếu một instance gặp sự cố bất ngờ hoặc cần được thay thế, bạn có thể ánh xạ lại địa chỉ Elastic IP liên kết sang một instance khác trong VPC. Quá trình failover này đảm bảo ứng dụng và dịch vụ của bạn duy trì một public endpoint nhất quán và đáng tin cậy, giảm thiểu downtime và mang lại trải nghiệm người dùng tốt hơn.

Ngoài ra, địa chỉ Elastic IP cho bạn sự linh hoạt trong cách quản lý tài nguyên mạng. Bạn có thể liên kết và hủy liên kết các địa chỉ này bằng chương trình khi cần, để hướng traffic tới các instance khác nhau theo yêu cầu kinh doanh thay đổi. Việc cấp phát động các địa chỉ public IP này giúp bạn thích ứng với nhu cầu thay đổi, scale hạ tầng và triển khai các kiến trúc sáng tạo mà không bị ràng buộc bởi việc gán IP tĩnh.

Ngoài việc dùng cho failover instance, địa chỉ Elastic IP còn có thể làm định danh ổn định cho các tài nguyên trên cloud. Điều này có ích khi cấu hình các dịch vụ bên ngoài, chẳng hạn DNS record hoặc quy tắc firewall, để giao tiếp với các ứng dụng chạy trên AWS. Bằng cách liên kết một địa chỉ public IP cố định, bạn chuẩn bị sẵn cấu hình mạng cho tương lai và tránh phải cập nhật các tham chiếu bên ngoài khi các instance bên dưới được thay thế hoặc scale.

**Các chủ đề**

- [Elastic IP address concepts and rules](07-04-01-vpc-eip-overview.md)
- [Start using Elastic IP addresses](07-04-02-WorkWithEIPs.md)

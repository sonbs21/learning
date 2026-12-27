# Use Amazon VPC with other AWS services

> Nguồn: **Amazon VPC User Guide — Use Amazon VPC with other AWS services**
> <https://docs.aws.amazon.com/vpc/latest/userguide/related-services.html>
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

Amazon Virtual Private Cloud (VPC) là một dịch vụ AWS nền tảng, cung cấp môi trường mạng an toàn và tùy chỉnh được cho hạ tầng cloud của bạn. Ngoài việc tạo và quản lý VPC của riêng mình, bạn có thể dùng sự tích hợp giữa VPC và các dịch vụ AWS khác để xây dựng giải pháp toàn diện phù hợp với nhu cầu cụ thể.

Bạn có thể kết nối VPC tới nhiều dịch vụ AWS bằng AWS PrivateLink. Điều này cho phép kết nối private giữa VPC và các dịch vụ AWS được hỗ trợ hoặc ứng dụng on-premises, giữ network traffic trong mạng AWS và tránh để lộ ra public internet. Cách này đặc biệt hữu ích để duy trì ranh giới bảo mật và yêu cầu tuân thủ nghiêm ngặt.

Để tăng cường thêm bảo mật cho VPC, bạn có thể dùng AWS Network Firewall. Dịch vụ firewall được quản lý này cho phép bạn định nghĩa và thực thi các chính sách bảo mật ở mức mạng, lọc cả traffic north-south và east-west trong VPC. Khi kết hợp Network Firewall với VPC, bạn có thể nâng cao chiến lược phòng thủ và bảo vệ tài nguyên cloud khỏi truy cập trái phép hoặc hoạt động độc hại.

Ngoài ra, bạn có thể lọc DNS traffic trong VPC bằng Route 53 Resolver DNS Firewall. Khả năng này cho phép bạn tạo các quy tắc lọc DNS tùy chỉnh để kiểm soát những domain mà tài nguyên trong VPC có thể phân giải, cung cấp thêm một lớp bảo mật và thực thi tuân thủ.

Nếu gặp sự cố về khả năng kết nối giữa các tài nguyên trong VPC hoặc kết nối tới VPC, bạn có thể dùng Reachability Analyzer. Reachability Analyzer thực hiện các phép thử kết nối ảo, cung cấp thông tin chi tiết từng chặng của đường đi và xác định các thành phần gây chặn. Công cụ xử lý sự cố này giúp bạn nhanh chóng xác định và giải quyết vấn đề kết nối mạng.

Bằng cách tích hợp các dịch vụ AWS bổ trợ này với VPC, bạn có thể xây dựng các giải pháp cloud mạnh mẽ, an toàn và bền bỉ, đáp ứng yêu cầu kinh doanh và kiến trúc riêng của mình.

**Các chủ đề**

- [Connect your VPC to services using AWS PrivateLink](10-01-endpoint-services-overview.md)
- [Filter network traffic using AWS Network Firewall](10-02-network-firewall.md)
- [Filter DNS traffic using Route 53 Resolver DNS Firewall](10-03-resolver-dns-firewall.md)
- [Troubleshoot reachability issues using Reachability Analyzer](10-04-reachability-analyzer.md)

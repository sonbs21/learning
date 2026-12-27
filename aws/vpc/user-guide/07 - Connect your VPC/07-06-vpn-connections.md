# Connect your VPC to remote networks using AWS Virtual Private Network

> Nguồn: **Amazon VPC User Guide — Connect your VPC to remote networks using AWS Virtual Private Network**
> <https://docs.aws.amazon.com/vpc/latest/userguide/vpn-connections.html>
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

Bạn có thể kết nối VPC tới các mạng và người dùng từ xa bằng các tùy chọn kết nối VPN sau.

| Tùy chọn kết nối VPN | Mô tả |
| --- | --- |
| AWS Site-to-Site VPN | Bạn có thể tạo kết nối IPsec VPN giữa VPC và mạng từ xa. Ở phía AWS của kết nối Site-to-Site VPN, một virtual private gateway hoặc transit gateway cung cấp hai VPN endpoint (tunnel) để tự động failover. Bạn cấu hình customer gateway device ở phía từ xa của kết nối Site-to-Site VPN. Để biết thêm thông tin, xem [AWS Site-to-Site VPN User Guide](https://docs.aws.amazon.com/vpn/latest/s2svpn/VPC_VPN.html). |
| AWS Client VPN | AWS Client VPN là dịch vụ VPN được quản lý, dựa trên client, cho phép bạn truy cập an toàn các tài nguyên AWS hoặc mạng on-premises. Với AWS Client VPN, bạn cấu hình một endpoint để người dùng kết nối tới và thiết lập một phiên TLS VPN an toàn. Nhờ đó các client truy cập được tài nguyên trên AWS hoặc on-premises từ bất kỳ đâu bằng một VPN client dựa trên OpenVPN. Để biết thêm thông tin, xem [AWS Client VPN Administrator Guide](https://docs.aws.amazon.com/vpn/latest/clientvpn-admin/). |
| AWS VPN CloudHub | Nếu có nhiều hơn một mạng từ xa (ví dụ nhiều văn phòng chi nhánh), bạn có thể tạo nhiều kết nối AWS Site-to-Site VPN qua virtual private gateway để cho phép các mạng này giao tiếp với nhau. Để biết thêm thông tin, xem [Providing secure communication between sites using VPN CloudHub](https://docs.aws.amazon.com/vpn/latest/s2svpn/VPN_CloudHub.html) trong AWS Site-to-Site VPN User Guide. |
| Software VPN appliance của bên thứ ba | Bạn có thể tạo kết nối VPN tới mạng từ xa bằng một Amazon EC2 instance trong VPC chạy software VPN appliance của bên thứ ba. AWS không cung cấp hay bảo trì các software VPN appliance của bên thứ ba; tuy nhiên, bạn có thể chọn trong nhiều sản phẩm do các đối tác và cộng đồng mã nguồn mở cung cấp. Tìm software VPN appliance của bên thứ ba trên [AWS Marketplace](https://aws.amazon.com/marketplace/search/results/ref=brs_navgno_search_box?searchTerms=vpn). |

Bạn cũng có thể dùng Direct Connect để tạo kết nối riêng chuyên dụng từ mạng từ xa tới VPC. Bạn có thể kết hợp kết nối này với AWS Site-to-Site VPN để tạo kết nối được mã hóa bằng IPsec. Để biết thêm thông tin, xem [What is Direct Connect?](https://docs.aws.amazon.com/directconnect/latest/UserGuide/Welcome.html) trong *Direct Connect User Guide*.

# Connect your VPC to other networks

> Nguồn: **Amazon VPC User Guide — Connect your VPC to other networks**
> <https://docs.aws.amazon.com/vpc/latest/userguide/extend-intro.html>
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

Bạn có thể kết nối virtual private cloud (VPC) với các mạng khác, chẳng hạn các VPC khác, internet hoặc mạng on-premises của bạn.

![Các tùy chọn kết nối VPC.](https://docs.aws.amazon.com/vpc/latest/userguide/images/connectivity-overview.png)

Sơ đồ minh họa một số tùy chọn kết nối này. VPC A kết nối với internet qua một internet gateway, và EC2 instance trong private subnet có thể kết nối internet bằng một NAT gateway trong public subnet. VPC B cũng kết nối với internet, nhưng trực tiếp qua một internet gateway, cho phép EC2 instance trong public subnet truy cập internet.

Ngoài ra, VPC A và VPC B kết nối với nhau qua một VPC peering connection và một transit gateway. Transit gateway có một VPN attachment tới một data center, và VPC B có một kết nối Direct Connect tới chính data center đó. Khả năng kết nối này cho phép tổ chức tích hợp tài nguyên cloud với hạ tầng on-premises, tạo ra một môi trường hybrid cloud.

Kết nối VPC với các mạng khác là một khía cạnh quan trọng khi xây dựng hạ tầng cloud trong AWS. Nó mang lại cho tổ chức sự linh hoạt và quyền kiểm soát đối với cấu hình mạng, cho phép thiết kế các kiến trúc VPC phù hợp với yêu cầu nghiệp vụ và nhu cầu bảo mật. Các tùy chọn kết nối này giúp dữ liệu lưu thông hiệu quả giữa các thành phần của một hệ thống IT phân tán, dù chúng nằm trên cloud hay on-premises.

AWS cung cấp nhiều công cụ và tính năng cho các kết nối VPC này, gồm internet gateway, NAT gateway, VPC peering, transit gateway và Direct Connect. Bằng cách dùng những khả năng này, tổ chức có thể tạo ra các môi trường cloud an toàn, tích hợp liền mạch với hạ tầng IT đang có.

Để biết thêm thông tin, xem [Amazon Virtual Private Cloud Connectivity Options](https://docs.aws.amazon.com/whitepapers/latest/aws-vpc-connectivity-options/).

**Các chủ đề**

- [Enable internet access for a VPC using an internet gateway](07-01-00-VPC_Internet_Gateway.md)
- [Enable outbound IPv6 traffic using an egress-only internet gateway](07-02-00-egress-only-internet-gateway.md)
- [Connect to the internet or other networks using NAT devices](07-03-00-vpc-nat.md)
- [Associate Elastic IP addresses with resources in your VPC](07-04-00-vpc-eips.md)
- [Connect your VPC to other VPCs and networks using a transit gateway](07-05-extend-tgw.md)
- [Connect your VPC to remote networks using AWS Virtual Private Network](07-06-vpn-connections.md)
- [Connect VPCs using VPC peering](07-07-vpc-peering.md)

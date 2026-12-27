# VPC examples

> Nguồn: **Amazon VPC User Guide — VPC examples**
> <https://docs.aws.amazon.com/vpc/latest/userguide/vpc-examples-intro.html>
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

Amazon Virtual Private Cloud (VPC) là một khối xây dựng cơ bản trong hệ sinh thái AWS, cho phép bạn tạo các mạng ảo cô lập phù hợp với nhu cầu cụ thể. Khi tạo và quản lý VPC của riêng mình, bạn có toàn quyền kiểm soát môi trường mạng, gồm khả năng định nghĩa dải địa chỉ IP, subnet, route table và các tùy chọn kết nối.

Phần này có ba cấu hình ví dụ cho virtual private cloud (VPC), mỗi cấu hình được thiết kế để đáp ứng một tập yêu cầu khác nhau:

- VPC cho môi trường test: Cấu hình này cho thấy cách tạo một VPC bạn có thể dùng làm môi trường development hoặc test.
- VPC cho web server và database server: Cấu hình này cho thấy cách tạo một VPC bạn có thể dùng cho kiến trúc bền bỉ trong môi trường production.
- VPC có server trong private subnet và NAT: Trong cấu hình nâng cao hơn này, mọi EC2 instance được tạo trong private subnet, với NAT gateway hỗ trợ truy cập outbound internet an toàn. Đây là ví dụ cho trường hợp bạn cần hạn chế kết nối internet trực tiếp tới tài nguyên mà vẫn cho phép các giao tiếp outbound cần thiết.

Bằng các cấu hình VPC ví dụ này, AWS hy vọng minh họa sự linh hoạt và các tùy chọn tùy chỉnh có sẵn khi thiết kế môi trường mạng cloud. Thiết lập VPC cụ thể bạn chọn nên dựa trên kiến trúc ứng dụng, yêu cầu bảo mật và mục tiêu kinh doanh tổng thể. Lên kế hoạch hạ tầng VPC cẩn thận có thể giúp bạn tạo một mạng ảo vững chắc, mở rộng được và an toàn, hỗ trợ sự phát triển của các workload trên cloud.

**Các chủ đề**

- [Test environment](11-01-vpc-example-dev-test.md)
- [Web and database servers](11-02-vpc-example-web-database-servers.md)
- [Private servers](11-03-vpc-example-private-subnets-nat.md)

**Các ví dụ liên quan**

- Để kết nối các VPC với nhau, xem [VPC peering configurations](https://docs.aws.amazon.com/vpc/latest/peering/peering-configurations.html) trong *Amazon VPC Peering Guide*.
- Để kết nối VPC với mạng của bạn, xem [Site-to-Site VPN scenarios](https://docs.aws.amazon.com/vpn/latest/s2svpn/site-site-architectures.html) trong *AWS Site-to-Site VPN User Guide*.
- Để kết nối các VPC với nhau và với mạng của bạn, xem [Example transit gateway scenarios](https://docs.aws.amazon.com/vpc/latest/tgw/how-transit-gateways-work.html#TGW_Scenarios) trong *Amazon VPC Transit Gateways*.

**Tài nguyên bổ sung**

- [Understand resiliency patterns and trade-offs](https://aws.amazon.com/blogs/architecture/understand-resiliency-patterns-and-trade-offs-to-architect-efficiently-in-the-cloud/) (AWS Architecture Blog)
- [Plan your network topology](https://docs.aws.amazon.com/wellarchitected/latest/reliability-pillar/plan-your-network-topology.html) (AWS Well-Architected Framework)
- [Amazon Virtual Private Cloud Connectivity Options](https://docs.aws.amazon.com/whitepapers/latest/aws-vpc-connectivity-options/introduction.html) (AWS Whitepapers)

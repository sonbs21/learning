# NAT gateways

> Nguồn: **Amazon VPC User Guide — NAT gateways**
> <https://docs.aws.amazon.com/vpc/latest/userguide/vpc-nat-gateway.html>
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

NAT gateway là một dịch vụ Network Address Translation (NAT). Bạn có thể dùng NAT gateway để các instance trong private subnet kết nối được tới các dịch vụ bên ngoài VPC, nhưng các dịch vụ bên ngoài không thể khởi tạo kết nối tới các instance đó.

Khi tạo NAT gateway, bạn chỉ định một trong các loại kết nối sau:

- **Public** – (Mặc định) Các instance trong private subnet có thể kết nối internet qua một public NAT gateway, nhưng không thể nhận các kết nối inbound không được yêu cầu trước từ internet. Bạn tạo public NAT gateway trong một public subnet và phải liên kết một địa chỉ Elastic IP với NAT gateway lúc tạo. Bạn định tuyến traffic từ NAT gateway tới internet gateway của VPC. Hoặc, bạn có thể dùng public NAT gateway để kết nối tới các VPC khác hoặc mạng on-premises. Trong trường hợp này, bạn định tuyến traffic từ NAT gateway qua transit gateway hoặc virtual private gateway.
- **Private** – Các instance trong private subnet có thể kết nối tới các VPC khác hoặc mạng on-premises qua một private NAT gateway, nhưng không thể nhận các kết nối inbound không được yêu cầu trước từ các VPC khác hoặc mạng on-premises. Bạn có thể định tuyến traffic từ NAT gateway qua transit gateway hoặc virtual private gateway. Bạn không thể liên kết địa chỉ Elastic IP với private NAT gateway. Bạn có thể gắn internet gateway vào một VPC có private NAT gateway, nhưng nếu bạn định tuyến traffic từ private NAT gateway tới internet gateway, internet gateway sẽ loại bỏ (drop) traffic.

NAT gateway dùng cho traffic IPv4 hoặc IPv6 (bằng [DNS64 và NAT64](07-03-01-05-nat-gateway-nat64-dns64.md)). Một tùy chọn khác để chỉ cho phép giao tiếp internet outbound qua IPv6 là dùng [egress-only internet gateway](07-02-00-egress-only-internet-gateway.md).

Cả private và public NAT gateway đều ánh xạ địa chỉ private IPv4 nguồn của instance sang địa chỉ private IPv4 của NAT gateway. Với public NAT gateway, internet gateway sau đó ánh xạ địa chỉ private IPv4 của public NAT gateway sang địa chỉ Elastic IP liên kết với NAT gateway.

Khi gửi traffic phản hồi về instance, dù là public hay private NAT gateway, NAT gateway dịch địa chỉ trở lại địa chỉ IP nguồn ban đầu.

**Các điểm cần cân nhắc**

- Kết nối phải luôn được khởi tạo từ bên trong VPC chứa NAT gateway.
- Bạn có thể dùng public hoặc private NAT gateway để định tuyến traffic tới transit gateway và virtual private gateway.
- Nếu bạn dùng private NAT gateway để kết nối tới transit gateway hoặc virtual private gateway, traffic tới đích sẽ đến từ địa chỉ private IP của private NAT gateway.
- Nếu bạn dùng public NAT gateway để kết nối tới transit gateway hoặc virtual private gateway, traffic tới đích sẽ đến từ địa chỉ private IP của public NAT gateway. Public NAT gateway chỉ dùng địa chỉ Elastic IP làm địa chỉ IP nguồn khi dùng cùng với internet gateway trong cùng VPC.

**Các chủ đề**

- [NAT gateway basics](07-03-01-01-nat-gateway-basics.md)
- [Work with NAT gateways](07-03-01-02-nat-gateway-working-with.md)
- [Regional NAT gateways for automatic multi-AZ expansion](07-03-01-03-nat-gateways-regional.md)
- [Use cases](07-03-01-04-nat-gateway-scenarios.md)
- [DNS64 and NAT64](07-03-01-05-nat-gateway-nat64-dns64.md)
- [Inspect traffic from NAT gateways](07-03-01-06-nat-gateway-inspect-traffic.md)
- [CloudWatch metrics](07-03-01-07-00-vpc-nat-gateway-cloudwatch.md)
- [Troubleshooting](07-03-01-08-nat-gateway-troubleshooting.md)
- [Pricing](07-03-01-09-nat-gateway-pricing.md)

**💡 Giải thích thêm**

| | Public NAT gateway | Private NAT gateway |
| --- | --- | --- |
| Elastic IP | Bắt buộc | Không gắn được |
| Ra internet | Được, qua internet gateway | Không (internet gateway drop traffic) |
| Tới VPC khác / on-premises | Được | Được |

# Example dual-stack VPC configuration

> Nguồn: **Amazon VPC User Guide — Example dual-stack VPC configuration**
> <https://docs.aws.amazon.com/vpc/latest/userguide/vpc-migrate-ipv6-example.html>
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

Với cấu hình dual-stack, bạn có thể dùng cả địa chỉ IPv4 và IPv6 để giao tiếp giữa các tài nguyên trong VPC và các tài nguyên trên internet.

Sơ đồ sau thể hiện kiến trúc của VPC. VPC có một public subnet và một private subnet. VPC và các subnet đều có cả IPv4 CIDR block và IPv6 CIDR block. Trong private subnet có một EC2 instance mang cả địa chỉ IPv4 và địa chỉ IPv6. Instance này có thể gửi outbound IPv4 traffic ra internet qua NAT gateway và outbound IPv6 traffic ra internet qua egress-only internet gateway.

![Một VPC với public subnet, private subnet, NAT gateway, internet gateway và egress-only internet gateway.](https://docs.aws.amazon.com/vpc/latest/userguide/images/vpc-example-dual-stack.png)

**Route table cho public subnet**

Sau đây là route table của public subnet. Hai entry đầu là các local route. Entry thứ ba gửi toàn bộ IPv4 traffic tới internet gateway. Lưu ý rằng entry thứ tư chỉ cần thiết nếu bạn định khởi chạy EC2 instance có địa chỉ IPv6 trong public subnet.

| Destination | Target |
| --- | --- |
| *VPC IPv4 CIDR* | local |
| *VPC IPv6 CIDR* | local |
| 0.0.0.0/0 | *internet-gateway-id* |
| ::/0 | *internet-gateway-id* |

**Route table cho private subnet**

Sau đây là route table của private subnet. Hai entry đầu là các local route. Entry thứ ba gửi toàn bộ IPv4 traffic tới NAT gateway. Entry cuối cùng gửi toàn bộ IPv6 traffic tới egress-only internet gateway.

| Destination | Target |
| --- | --- |
| *VPC IPv4 CIDR* | local |
| *VPC IPv6 CIDR* | local |
| 0.0.0.0/0 | *nat-gateway-id* |
| ::/0 | *egress-only-gateway-id* |

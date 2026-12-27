# Compare IPv4 and IPv6

> Nguồn: **Amazon VPC User Guide — Compare IPv4 and IPv6**
> <https://docs.aws.amazon.com/vpc/latest/userguide/ipv4-ipv6-comparison.html>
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

Bảng sau tóm tắt các điểm khác nhau giữa IPv4 và IPv6 trong Amazon EC2 và Amazon VPC.

Để xem danh sách các dịch vụ AWS hỗ trợ cấu hình dual-stack (IPv4 và IPv6) và cấu hình IPv6-only, xem [Services that support IPv6](04-07-aws-ipv6-support.md#ipv6-service-support).

| Đặc điểm | IPv4 | IPv6 |
| --- | --- | --- |
| Kích thước VPC | Tối đa 5 CIDR từ /16 đến /28. [Quota](../13%20-%20Quotas/13-00-amazon-vpc-limits.md#vpc-limits-vpcs-subnets) này điều chỉnh được. | Tối đa 5 CIDR từ /44 đến /60 theo bước nhảy /4. [Quota](../13%20-%20Quotas/13-00-amazon-vpc-limits.md#vpc-limits-vpcs-subnets) này điều chỉnh được. |
| Kích thước subnet | Từ /16 đến /28. | Từ /44 đến /64 theo bước nhảy /4. |
| Chọn địa chỉ | Bạn có thể chọn IPv4 CIDR block cho VPC, hoặc cấp phát một CIDR block từ Amazon VPC IP Address Manager (IPAM). Để biết thêm thông tin, xem [What is IPAM?](https://docs.aws.amazon.com/vpc/latest/ipam/what-it-is-ipam.html) trong Amazon VPC IPAM User Guide. | Bạn có thể mang IPv6 CIDR block của mình lên AWS cho VPC, chọn IPv6 CIDR block do Amazon cung cấp, hoặc cấp phát một CIDR block từ Amazon VPC IP Address Manager (IPAM). Để biết thêm thông tin, xem [What is IPAM?](https://docs.aws.amazon.com/vpc/latest/ipam/what-it-is-ipam.html) trong Amazon VPC IPAM User Guide. |
| Truy cập internet | Cần có [internet gateway](../07%20-%20Connect%20your%20VPC/07-01-00-VPC_Internet_Gateway.md). | Cần có internet gateway. Hỗ trợ giao tiếp chỉ đi ra (outbound-only) bằng [egress-only internet gateway](../07%20-%20Connect%20your%20VPC/07-02-00-egress-only-internet-gateway.md). |
| Địa chỉ Elastic IP | Được hỗ trợ. Cho EC2 instance một địa chỉ public IPv4 tĩnh, lâu dài. | Không được hỗ trợ. EIP giữ địa chỉ public IPv4 của instance không đổi khi instance khởi động lại. Địa chỉ IPv6 vốn đã tĩnh theo mặc định. |
| NAT gateway | Được hỗ trợ. Các instance trong private subnet có thể kết nối tới internet bằng public NAT gateway, hoặc tới tài nguyên trong các VPC khác bằng private NAT gateway. | Được hỗ trợ. Bạn có thể dùng NAT gateway với NAT64 để cho phép các instance trong subnet IPv6-only giao tiếp với các tài nguyên IPv4-only bên trong VPC, giữa các VPC, trong mạng on-premises của bạn, hoặc qua internet. |
| Tên DNS | Instance nhận tên DNS do Amazon cung cấp dựa trên IPBN hoặc RBN. Tên DNS phân giải ra các DNS record được chọn cho instance. | Instance nhận tên DNS do Amazon cung cấp dựa trên IPBN hoặc RBN. Tên DNS phân giải ra các DNS record được chọn cho instance. |

**💡 Giải thích thêm**

- Khác biệt dễ nhớ nhất: IPv4 cần **NAT** để đi ra một chiều, IPv6 dùng **egress-only internet gateway**; IPv4 cần **Elastic IP** để có địa chỉ tĩnh, IPv6 thì tĩnh sẵn.

# How route priority works

> Nguồn: **Amazon VPC User Guide — How route priority works**
> <https://docs.aws.amazon.com/vpc/latest/userguide/route-tables-priority.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Longest prefix match](#1-longest-prefix-match)
2. [Ưu tiên giữa static route và route được propagate động](#2-ưu-tiên-giữa-static-route-và-route-được-propagate-động)
3. [Ưu tiên route với prefix list](#3-ưu-tiên-route-với-prefix-list)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Nói chung, AWS chuyển traffic bằng route cụ thể nhất khớp với traffic. Cách này gọi là longest prefix match. Nếu route table có các route chồng lấn hoặc trùng nhau, sẽ có thêm các quy tắc khác.

Danh sách sau tóm tắt thứ tự ưu tiên của route, kèm link tới các mục bên dưới có thông tin chi tiết và ví dụ:

1. [Longest prefix](#route-table-longest-prefix-match) (ví dụ, 10.10.2.15/32 được ưu tiên hơn 10.10.2.0/24)
1. [Static route](#route-table-priority-propagated-routes) (như kết nối VPC peering và internet gateway)
1. [Prefix list route](#route-priority-managed-prefix-list)
1. [Propagated route](#route-table-priority-propagated-routes)
   1. Route BGP của Direct Connect (dynamic route)
   1. Static route của VPN
   1. Route BGP của VPN (dynamic route) (như virtual private gateway)

---

<a id="route-table-longest-prefix-match"></a>

## 1. Longest prefix match

**📘 Theo docs AWS**

Route tới địa chỉ hoặc CIDR block IPv4 và IPv6 độc lập với nhau. AWS dùng route cụ thể nhất khớp với traffic IPv4 hoặc traffic IPv6 để quyết định cách định tuyến traffic.

Subnet route table ví dụ sau có một route cho traffic IPv4 ra internet (`0.0.0.0/0`) trỏ tới một internet gateway, và một route cho traffic IPv4 `172.31.0.0/16` trỏ tới một peering connection (`pcx-11223344556677889`). Mọi traffic từ subnet có đích là dải địa chỉ IP `172.31.0.0/16` dùng peering connection, vì route này cụ thể hơn route tới internet gateway. Mọi traffic có đích nằm trong VPC (`10.0.0.0/16`) do `local` route đảm nhận, nên được định tuyến bên trong VPC. Toàn bộ traffic còn lại từ subnet dùng internet gateway.

| Destination | Target |
| --- | --- |
| 10.0.0.0/16 | local |
| 172.31.0.0/16 | pcx-11223344556677889 |
| 0.0.0.0/0 | igw-12345678901234567 |

---

<a id="route-table-priority-propagated-routes"></a>

## 2. Ưu tiên giữa static route và route được propagate động

**📘 Theo docs AWS**

Nếu bạn đã gắn virtual private gateway vào VPC và bật route propagation trên subnet route table, các route đại diện cho kết nối Site-to-Site VPN tự động xuất hiện dưới dạng propagated route trong route table.

Nếu destination của một propagated route giống hệt destination của một static route, static route được ưu tiên. Các tài nguyên sau dùng static route:

- Internet gateway
- NAT gateway
- Network interface
- Instance ID
- Gateway VPC endpoint
- Transit gateway
- VPC peering connection
- Gateway Load Balancer endpoint

Để biết thêm thông tin, xem [Route tables and VPN route priority](https://docs.aws.amazon.com/vpn/latest/s2svpn/VPNRoutingTypes.html#vpn-route-priority) trong *AWS Site-to-Site VPN User Guide*.

Route table ví dụ sau có một static route tới internet gateway và một propagated route tới virtual private gateway. Cả hai route đều có destination là `172.31.0.0/24`. Vì static route tới internet gateway được ưu tiên, toàn bộ traffic có đích là `172.31.0.0/24` được định tuyến tới internet gateway.

| Destination | Target | Propagated |
| --- | --- | --- |
| 10.0.0.0/16 | local | No |
| 172.31.0.0/24 | vgw-11223344556677889 | Yes |
| 172.31.0.0/24 | igw-12345678901234567 | No |

---

<a id="route-priority-managed-prefix-list"></a>

## 3. Ưu tiên route với prefix list

**📘 Theo docs AWS**

Nếu route table tham chiếu một prefix list, các quy tắc sau được áp dụng:

- Nếu route table chứa một propagated route khớp với một route tham chiếu prefix list, route tham chiếu prefix list được ưu tiên. Lưu ý rằng với các route chồng lấn, route cụ thể hơn luôn được ưu tiên, bất kể đó là propagated route, static route hay route tham chiếu prefix list.
- Nếu route table tham chiếu nhiều prefix list có các CIDR block chồng lấn tới những target khác nhau, AWS chọn ngẫu nhiên route nào được ưu tiên. Sau đó, cùng route đó luôn được ưu tiên.

**💡 Giải thích thêm**

- So sánh theo từng bước: bước 1 luôn là **route cụ thể hơn thắng**. Chỉ khi hai route **cụ thể như nhau** mới xét tới loại route: static → prefix list → propagated.

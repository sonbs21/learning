# Route table concepts

> Nguồn: **Amazon VPC User Guide — Route table concepts**
> <https://docs.aws.amazon.com/vpc/latest/userguide/RouteTables.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [VPC ví dụ với các route table](#1-vpc-ví-dụ-với-các-route-table)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Sau đây là các khái niệm chính về route table:

- **Main route table**—Route table tự động có sẵn cùng VPC. Nó kiểm soát việc định tuyến cho mọi subnet không được liên kết tường minh với route table nào khác.
- **Custom route table**—Route table bạn tạo cho VPC.
- **Destination**—Dải địa chỉ IP mà bạn muốn traffic đi tới (CIDR đích). Ví dụ, một mạng công ty bên ngoài có CIDR `172.16.0.0/12`.
- **Target**—Gateway, network interface hoặc kết nối dùng để gửi traffic tới destination; ví dụ một internet gateway.
- **Local route**—Route mặc định cho việc giao tiếp bên trong VPC. Nếu VPC có cả địa chỉ IPv4 và IPv6, sẽ có một local route cho IPv4 và một local route cho IPv6.
- **Route table association**—Liên kết giữa một route table và một subnet, internet gateway hoặc virtual private gateway.
- **Subnet route table**—Route table liên kết với một subnet.
- **Propagation**—Nếu bạn đã gắn virtual private gateway vào VPC và bật route propagation, AWS tự động thêm các route cho kết nối VPN vào các subnet route table. Nghĩa là bạn không cần tự thêm hay gỡ các route VPN. Để biết thêm thông tin, xem [Site-to-Site VPN routing options](https://docs.aws.amazon.com/vpn/latest/s2svpn/VPNRoutingTypes.html) trong *Site-to-Site VPN User Guide*.
- **Gateway route table**—Route table liên kết với một internet gateway hoặc virtual private gateway.
- **Edge association**—Route table bạn dùng để định tuyến inbound VPC traffic tới một appliance. Bạn liên kết route table với internet gateway hoặc virtual private gateway, và chỉ định network interface của appliance làm target cho VPC traffic.
- **Transit gateway route table**—Route table liên kết với một transit gateway. Để biết thêm thông tin, xem [Transit gateway route tables](https://docs.aws.amazon.com/vpc/latest/tgw/tgw-route-tables.html) trong *Amazon VPC Transit Gateways*.
- **Local gateway route table**—Route table liên kết với một Outposts local gateway. Để biết thêm thông tin, xem [Local gateways](https://docs.aws.amazon.com/outposts/latest/userguide/outposts-local-gateways.html) trong *AWS Outposts User Guide*.

**💡 Giải thích thêm**

- Phân biệt theo **thứ mà route table gắn vào**: gắn vào subnet → *subnet route table*, điều khiển traffic **rời** subnet; gắn vào internet gateway hoặc virtual private gateway → *gateway route table*, điều khiển traffic **đi vào** VPC.

---

<a id="route-table-example-diagram"></a>

## 1. VPC ví dụ với các route table

**📘 Theo docs AWS**

Sơ đồ sau cho thấy một VPC với năm subnet, một main route table và ba custom route table. Cả bốn route table đều có local route. Custom route table 1 có một route tới internet gateway, và được liên kết với public subnet ở Availability Zone A. Custom route table 2 có một route tới một VPC peering, và được liên kết với private subnet ở Availability Zone B. Custom route table 3 có một route tới virtual private gateway, và được liên kết với các VPN-only subnet ở cả hai Availability Zone.

![VPC với các subnet trong 2 AZ, các route table và các gateway.](https://docs.aws.amazon.com/vpc/latest/userguide/images/route-tables.png)

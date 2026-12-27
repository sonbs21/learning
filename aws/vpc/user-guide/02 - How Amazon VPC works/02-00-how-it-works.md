# How Amazon VPC works

> Nguồn: **Amazon VPC User Guide — How Amazon VPC works**
> <https://docs.aws.amazon.com/vpc/latest/userguide/how-it-works.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [VPC và subnet](#1-vpc-và-subnet)
2. [Default VPC và nondefault VPC](#2-default-vpc-và-nondefault-vpc)
3. [Route table](#3-route-table)
4. [Truy cập internet](#4-truy-cập-internet)
5. [Truy cập mạng công ty hoặc mạng gia đình](#5-truy-cập-mạng-công-ty-hoặc-mạng-gia-đình)
6. [Kết nối các VPC và các mạng](#6-kết-nối-các-vpc-và-các-mạng)
7. [Mạng toàn cầu riêng của AWS](#7-mạng-toàn-cầu-riêng-của-aws)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Với Amazon Virtual Private Cloud (Amazon VPC), bạn có thể khởi chạy (launch) các tài nguyên AWS trong một mạng ảo được cô lập về mặt logic do chính bạn định nghĩa. Mạng ảo này rất giống với một mạng truyền thống mà bạn vận hành trong data center của mình, đồng thời có thêm lợi ích từ việc sử dụng hạ tầng có khả năng mở rộng của AWS.

Hình sau biểu diễn trực quan một VPC và các tài nguyên của nó, lấy từ khung **Preview** hiển thị khi bạn tạo VPC bằng AWS Management Console. Với một VPC đã có, bạn xem hình này ở tab [**Resource map**](../05%20-%20Virtual%20private%20clouds/05-05-view-vpc-resource-map.md). Ví dụ này cho thấy các tài nguyên được chọn sẵn trên trang **Create VPC** khi bạn chọn tạo VPC cùng với các tài nguyên mạng khác. VPC này được cấu hình với một IPv4 CIDR và một IPv6 CIDR do Amazon cung cấp, các subnet trong hai Availability Zone, ba route table, một internet gateway và một gateway endpoint. Vì internet gateway đang được chọn, hình cho thấy traffic từ các public subnet được định tuyến ra internet, do route table tương ứng gửi traffic tới internet gateway.

![VPC với các subnet trong 2 AZ, 3 route table, internet gateway và gateway endpoint.](https://docs.aws.amazon.com/vpc/latest/userguide/images/vpc-resource-map-update.PNG)

**💡 Giải thích thêm**

- **Resource map** cho phép nhìn thấy đường đi của traffic: subnet → route table → gateway. Trong hình, chính **route table** quyết định public subnet ra được internet.

---

<a id="how-it-works-subnet"></a>

## 1. VPC và subnet

**📘 Theo docs AWS**

*Virtual private cloud* (VPC) là một mạng ảo dành riêng cho tài khoản AWS của bạn. Nó được cô lập về mặt logic với các mạng ảo khác trong AWS Cloud. Bạn có thể chỉ định dải địa chỉ IP cho VPC, thêm subnet, thêm gateway và liên kết các security group.

*Subnet* là một dải địa chỉ IP trong VPC của bạn. Bạn khởi chạy các tài nguyên AWS, chẳng hạn Amazon EC2 instance, vào các subnet. Bạn có thể kết nối một subnet với internet, với các VPC khác và với data center của riêng bạn, và định tuyến traffic đến và đi từ các subnet bằng route table.

**Tìm hiểu thêm**

- [IP addressing for your VPCs and subnets](../04%20-%20IP%20addressing/04-00-vpc-ip-addressing.md)
- [Configure a virtual private cloud](../05%20-%20Virtual%20private%20clouds/05-00-configure-your-vpc.md)
- [Subnets for your VPC](../06%20-%20Subnets/06-00-configure-subnets.md)

**💡 Giải thích thêm**

- VPC là **cả mạng**, subnet là **một phần dải địa chỉ** của mạng đó. Tài nguyên được đặt vào subnet, không đặt thẳng vào VPC.

---

<a id="what-is-default-nondefault"></a>

## 2. Default VPC và nondefault VPC

**📘 Theo docs AWS**

Nếu tài khoản của bạn được tạo sau ngày 4 tháng 12 năm 2013, nó có sẵn một *default VPC* trong mỗi Region. Default VPC đã được cấu hình và sẵn sàng để dùng. Ví dụ, nó có một *default subnet* trong mỗi Availability Zone của Region, một internet gateway đã được gắn, một route trong main route table gửi toàn bộ traffic tới internet gateway, và các thiết lập DNS tự động gán public DNS hostname cho những instance có địa chỉ public IP và bật phân giải DNS qua DNS server do Amazon cung cấp (xem [DNS attributes for your VPC](../05%20-%20Virtual%20private%20clouds/05-08-01-AmazonDNS-concepts.md#vpc-dns-support)). Vì vậy, một EC2 instance được khởi chạy trong default subnet tự động có quyền truy cập internet. Nếu bạn có default VPC trong một Region và không chỉ định subnet khi khởi chạy EC2 instance vào Region đó, AWS chọn một trong các default subnet và khởi chạy instance vào subnet đó.

Bạn cũng có thể tạo VPC của riêng mình và cấu hình theo nhu cầu. VPC này được gọi là *nondefault VPC*. Các subnet bạn tạo trong nondefault VPC, và các subnet bạn tạo thêm trong default VPC, được gọi là *nondefault subnet*.

**Tìm hiểu thêm**

- [Default VPCs](../05%20-%20Virtual%20private%20clouds/05-03-00-default-vpc.md)
- [Create a VPC](../05%20-%20Virtual%20private%20clouds/05-04-create-vpc.md)

**💡 Giải thích thêm**

- **Default VPC** có sẵn mọi mảnh ghép để ra internet: default subnet, internet gateway, route và DNS. Vì vậy instance trong đó ra được internet ngay.
- **Nondefault subnet** không chỉ nằm trong nondefault VPC: subnet do bạn tự thêm vào default VPC cũng là nondefault subnet.

---

<a id="what-is-route-tables"></a>

## 3. Route table

**📘 Theo docs AWS**

*Route table* chứa một tập các quy tắc, gọi là route, dùng để xác định network traffic từ VPC của bạn được chuyển tới đâu. Bạn có thể liên kết tường minh (explicitly) một subnet với một route table cụ thể. Nếu không, subnet được liên kết ngầm định (implicitly) với main route table.

Mỗi route trong route table chỉ định dải địa chỉ IP mà bạn muốn traffic đi tới (destination) và gateway, network interface hoặc kết nối dùng để gửi traffic đi (target).

**Tìm hiểu thêm**

- [Configure route tables](../06%20-%20Subnets/06-05-00-VPC_Route_Tables.md)

**💡 Giải thích thêm**

- Một route trả lời hai câu hỏi: **đi tới đâu** (destination) và **đi qua cái gì** (target).
- Subnet nào cũng luôn có route table: hoặc cái bạn chỉ định, hoặc main route table.

---

<a id="what-is-connectivity"></a>

## 4. Truy cập internet

**📘 Theo docs AWS**

Bạn kiểm soát cách các instance khởi chạy trong VPC truy cập những tài nguyên bên ngoài VPC.

Default VPC có sẵn internet gateway, và mỗi default subnet là một public subnet. Mỗi instance bạn khởi chạy vào default subnet có một địa chỉ private IPv4 và một địa chỉ public IPv4. Các instance này có thể giao tiếp với internet qua internet gateway. Internet gateway cho phép các instance kết nối tới internet qua rìa mạng (network edge) của Amazon EC2.

Theo mặc định, mỗi instance bạn khởi chạy vào nondefault subnet có một địa chỉ private IPv4 nhưng không có địa chỉ public IPv4, trừ khi bạn chủ động gán khi khởi chạy, hoặc sửa thuộc tính địa chỉ public IP của subnet. Các instance này có thể giao tiếp với nhau, nhưng không truy cập được internet.

Bạn có thể bật truy cập internet cho một instance trong nondefault subnet bằng cách gắn internet gateway vào VPC của nó (nếu VPC đó không phải default VPC) và liên kết một địa chỉ Elastic IP với instance.

Một cách khác: để cho phép instance trong VPC khởi tạo kết nối ra internet nhưng ngăn các kết nối không mong muốn từ internet đi vào, bạn có thể dùng thiết bị NAT (network address translation). NAT ánh xạ nhiều địa chỉ private IPv4 vào một địa chỉ public IPv4 duy nhất. Bạn có thể cấu hình thiết bị NAT với một địa chỉ Elastic IP và kết nối nó ra internet qua internet gateway. Nhờ đó, instance trong private subnet kết nối được tới internet thông qua thiết bị NAT; thiết bị này định tuyến traffic từ instance tới internet gateway và đưa các phản hồi về lại instance.

Nếu bạn liên kết một IPv6 CIDR block với VPC và gán địa chỉ IPv6 cho các instance, chúng có thể kết nối tới internet bằng IPv6 qua internet gateway. Hoặc, các instance có thể khởi tạo kết nối ra internet bằng IPv6 qua egress-only internet gateway. IPv6 traffic tách biệt với IPv4 traffic; các route table của bạn phải có route riêng cho IPv6 traffic.

**Tìm hiểu thêm**

- [Enable internet access for a VPC using an internet gateway](../07%20-%20Connect%20your%20VPC/07-01-00-VPC_Internet_Gateway.md)
- [Enable outbound IPv6 traffic using an egress-only internet gateway](../07%20-%20Connect%20your%20VPC/07-02-00-egress-only-internet-gateway.md)
- [Connect to the internet or other networks using NAT devices](../07%20-%20Connect%20your%20VPC/07-03-00-vpc-nat.md)

**💡 Giải thích thêm**

| Nhu cầu | IPv4 | IPv6 |
| --- | --- | --- |
| Kết nối với internet | Internet gateway + địa chỉ public IPv4 | Internet gateway + địa chỉ IPv6 |
| Chỉ cho **đi ra**, chặn kết nối không mong muốn đi vào | Thiết bị NAT | Egress-only internet gateway |

- Instance trong nondefault subnet không ra được internet theo mặc định vì **không có địa chỉ public IPv4**.

---

<a id="what-is-vpn"></a>

## 5. Truy cập mạng công ty hoặc mạng gia đình

**📘 Theo docs AWS**

Bạn có thể tùy chọn kết nối VPC với data center của công ty bằng kết nối IPsec AWS Site-to-Site VPN, biến AWS Cloud thành phần mở rộng của data center.

Một kết nối Site-to-Site VPN gồm hai VPN tunnel giữa virtual private gateway hoặc transit gateway ở phía AWS, và customer gateway device đặt tại data center của bạn. Customer gateway device là một thiết bị vật lý hoặc phần mềm (software appliance) mà bạn cấu hình ở phía mình của kết nối Site-to-Site VPN.

**Tìm hiểu thêm**

- [AWS Site-to-Site VPN User Guide](https://docs.aws.amazon.com/vpn/latest/s2svpn/)
- [Amazon VPC Transit Gateways](https://docs.aws.amazon.com/vpc/latest/tgw/)

**💡 Giải thích thêm**

- Hai đầu của kết nối: **phía AWS** là virtual private gateway hoặc transit gateway, **phía bạn** là customer gateway device. Ở giữa là hai tunnel.

---

<a id="vpc-other-networks"></a>

## 6. Kết nối các VPC và các mạng

**📘 Theo docs AWS**

Bạn có thể tạo *VPC peering connection* giữa hai VPC để định tuyến traffic giữa chúng một cách riêng tư. Các instance ở hai VPC có thể giao tiếp với nhau như thể chúng nằm trong cùng một mạng.

Bạn cũng có thể tạo *transit gateway* và dùng nó để kết nối các VPC và các mạng on-premises với nhau. Transit gateway hoạt động như một router ảo cấp Region cho traffic đi giữa các attachment của nó; attachment có thể là VPC, kết nối VPN, Direct Connect gateway và transit gateway peering connection.

**Tìm hiểu thêm**

- [Amazon VPC Peering Guide](https://docs.aws.amazon.com/vpc/latest/peering/)
- [Amazon VPC Transit Gateways](https://docs.aws.amazon.com/vpc/latest/tgw/)

**💡 Giải thích thêm**

- **Peering** nối đúng **hai** VPC. **Transit gateway** là một router ở giữa, nối được nhiều VPC và cả mạng on-premises.

---

<a id="what-is-aws-global-network"></a>

## 7. Mạng toàn cầu riêng của AWS

**📘 Theo docs AWS**

AWS cung cấp một mạng toàn cầu riêng có hiệu năng cao, độ trễ thấp, mang lại môi trường điện toán đám mây an toàn để hỗ trợ nhu cầu mạng của bạn. Các AWS Region được kết nối với nhiều nhà cung cấp dịch vụ internet (ISP) cũng như với một backbone mạng toàn cầu riêng, giúp cải thiện hiệu năng mạng cho cross-Region traffic do khách hàng gửi.

Các gói tin xuất phát từ mạng AWS và có đích nằm trên mạng AWS sẽ ở lại trong mạng toàn cầu của AWS, ngoại trừ traffic đến hoặc đi từ các AWS China Region và AWS European Sovereign Cloud Region. Điều này đúng dù đích là địa chỉ private IP hay public IP. Ví dụ, nếu các EC2 instance trong hai VPC giao tiếp với nhau bằng địa chỉ public IP, traffic vẫn ở trong mạng toàn cầu riêng. Đích có thể ở cùng Availability Zone, ở Availability Zone khác trong cùng Region, hoặc ở Region khác.

Mất gói tin trên mạng có thể do nhiều yếu tố gây ra, bao gồm xung đột luồng mạng (network flow collision), lỗi ở tầng thấp hơn (Layer 2) và các sự cố mạng khác. AWS thiết kế và vận hành mạng của mình để giảm thiểu mất gói tin. AWS đo tỷ lệ mất gói tin (packet-loss rate, PLR) trên toàn backbone toàn cầu kết nối các AWS Region, và vận hành backbone với mục tiêu p99 của PLR theo giờ nhỏ hơn 0.0001%.

**💡 Giải thích thêm**

- Dùng địa chỉ **public IP** không có nghĩa là traffic đi qua internet công cộng: nếu cả hai đầu đều ở trong AWS thì traffic vẫn nằm trên mạng của AWS (trừ các Region ngoại lệ đã nêu).
- **p99 của PLR theo giờ < 0.0001%**: trong 99% số giờ đo, tỷ lệ mất gói tin thấp hơn mức này. Đây là mục tiêu vận hành.

# Example routing options

> Nguồn: **Amazon VPC User Guide — Example routing options**
> <https://docs.aws.amazon.com/vpc/latest/userguide/route-table-options.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Định tuyến tới internet gateway](#1-định-tuyến-tới-internet-gateway)
2. [Định tuyến tới thiết bị NAT](#2-định-tuyến-tới-thiết-bị-nat)
3. [Định tuyến tới virtual private gateway](#3-định-tuyến-tới-virtual-private-gateway)
4. [Định tuyến tới AWS Outposts local gateway](#4-định-tuyến-tới-aws-outposts-local-gateway)
5. [Định tuyến tới VPC peering connection](#5-định-tuyến-tới-vpc-peering-connection)
6. [Định tuyến tới gateway VPC endpoint](#6-định-tuyến-tới-gateway-vpc-endpoint)
7. [Định tuyến tới egress-only internet gateway](#7-định-tuyến-tới-egress-only-internet-gateway)
8. [Định tuyến cho transit gateway](#8-định-tuyến-cho-transit-gateway)
9. [Định tuyến cho middlebox appliance](#9-định-tuyến-cho-middlebox-appliance)
10. [Định tuyến bằng prefix list](#10-định-tuyến-bằng-prefix-list)
11. [Định tuyến tới Gateway Load Balancer endpoint](#11-định-tuyến-tới-gateway-load-balancer-endpoint)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Các chủ đề sau mô tả cách định tuyến cho từng gateway hoặc kết nối cụ thể trong VPC.

---

<a id="route-tables-internet-gateway"></a>

## 1. Định tuyến tới internet gateway

**📘 Theo docs AWS**

Bạn có thể biến một subnet thành public subnet bằng cách thêm vào subnet route table một route tới internet gateway. Để làm vậy, tạo và gắn một internet gateway vào VPC, rồi thêm một route có destination là `0.0.0.0/0` cho traffic IPv4 hoặc `::/0` cho traffic IPv6, và target là ID của internet gateway (`igw-xxxxxxxxxxxxxxxxx`).

| Destination | Target |
| --- | --- |
| 0.0.0.0/0 | *igw-id* |
| ::/0 | *igw-id* |

Để biết thêm thông tin, xem [Enable internet access for a VPC using an internet gateway](../07%20-%20Connect%20your%20VPC/07-01-00-VPC_Internet_Gateway.md).

---

<a id="route-tables-nat"></a>

## 2. Định tuyến tới thiết bị NAT

**📘 Theo docs AWS**

Để các instance trong private subnet kết nối được tới internet, bạn có thể tạo NAT gateway hoặc khởi chạy NAT instance trong một public subnet. Sau đó thêm vào route table của private subnet một route đưa traffic IPv4 ra internet (`0.0.0.0/0`) tới thiết bị NAT.

| Destination | Target |
| --- | --- |
| 0.0.0.0/0 | *nat-gateway-id* |

Bạn cũng có thể tạo các route cụ thể hơn tới những target khác để tránh phí xử lý dữ liệu không cần thiết khi dùng NAT gateway, hoặc để định tuyến riêng tư một số traffic. Trong ví dụ sau, traffic Amazon S3 (pl-xxxxxxxx, một prefix list chứa các dải địa chỉ IP của Amazon S3 trong một Region cụ thể) được định tuyến tới gateway VPC endpoint, và traffic 10.25.0.0/16 được định tuyến tới một VPC peering connection. Các dải địa chỉ IP này cụ thể hơn 0.0.0.0/0. Khi instance gửi traffic tới Amazon S3 hoặc VPC peering, traffic được gửi tới gateway VPC endpoint hoặc VPC peering connection. Toàn bộ traffic còn lại được gửi tới NAT gateway.

| Destination | Target |
| --- | --- |
| 0.0.0.0/0 | *nat-gateway-id* |
| pl-*xxxxxxxx* | *vpce-id* |
| 10.25.0.0/16 | *pcx-id* |

Để biết thêm thông tin, xem [NAT devices](../07%20-%20Connect%20your%20VPC/07-03-00-vpc-nat.md).

---

<a id="route-tables-vgw"></a>

## 3. Định tuyến tới virtual private gateway

**📘 Theo docs AWS**

Bạn có thể dùng kết nối AWS Site-to-Site VPN để các instance trong VPC giao tiếp với mạng của riêng bạn. Để làm vậy, tạo và gắn một virtual private gateway vào VPC. Sau đó thêm vào subnet route table một route có destination là mạng của bạn và target là virtual private gateway (`vgw-xxxxxxxxxxxxxxxxx`).

| Destination | Target |
| --- | --- |
| 10.0.0.0/16 | *vgw-id* |

Sau đó, bạn có thể tạo và cấu hình kết nối Site-to-Site VPN. Để biết thêm thông tin, xem [What is AWS Site-to-Site VPN?](https://docs.aws.amazon.com/vpn/latest/s2svpn/VPC_VPN.html) và [Route tables and VPN route priority](https://docs.aws.amazon.com/vpn/latest/s2svpn/VPNRoutingTypes.html#vpn-route-priority) trong *AWS Site-to-Site VPN User Guide*.

Kết nối Site-to-Site VPN trên virtual private gateway không hỗ trợ traffic IPv6. Tuy nhiên, AWS hỗ trợ traffic IPv6 được định tuyến qua virtual private gateway tới một kết nối Direct Connect. Để biết thêm thông tin, xem [Direct Connect User Guide](https://docs.aws.amazon.com/directconnect/latest/UserGuide/).

---

<a id="route-tables-lgw"></a>

## 4. Định tuyến tới AWS Outposts local gateway

**📘 Theo docs AWS**

Phần này mô tả các cấu hình route table để định tuyến tới AWS Outposts local gateway.

<a id="route-tables-lgw-on-prem"></a>

### 4.1. Bật traffic giữa các subnet Outpost và mạng on-premises

Subnet nằm trong VPC liên kết với AWS Outposts có thể có thêm một loại target là local gateway. Xét trường hợp bạn muốn local gateway định tuyến traffic có địa chỉ đích 192.168.10.0/24 tới mạng khách hàng. Để làm vậy, thêm route sau với destination là mạng đích và target là local gateway (`lgw-xxxx`).

| Destination | Target |
| --- | --- |
| 192.168.10.0/24 | *lgw-id* |

<a id="route-tables-lgw-intra-vpc"></a>

### 4.2. Bật traffic giữa các subnet trong cùng VPC trên nhiều Outpost

Bạn có thể thiết lập giao tiếp giữa các subnet trong cùng VPC nhưng nằm trên các Outpost khác nhau, bằng Outpost local gateway và mạng on-premises của bạn.

Bạn có thể dùng tính năng này để xây các kiến trúc tương tự kiến trúc multi-Availability Zone (AZ) cho ứng dụng on-premises chạy trên Outposts rack, bằng cách thiết lập kết nối giữa các Outposts rack neo vào các AZ khác nhau.

![Traffic giữa các subnet trong cùng VPC trên nhiều Outpost dùng local gateway.](https://docs.aws.amazon.com/vpc/latest/userguide/images/outpost-intra-vpc-connection.png)

Để bật tính năng này, thêm vào route table của subnet Outpost rack một route cụ thể hơn local route trong route table đó và có loại target là local gateway. Destination của route phải khớp với toàn bộ IPv4 block của subnet trong VPC nằm ở Outpost kia. Lặp lại cấu hình này cho mọi subnet Outpost cần giao tiếp.

> **Quan trọng**
>
> - Để dùng tính năng này, bạn phải dùng [direct VPC routing](https://docs.aws.amazon.com/outposts/latest/userguide/routing.html#direct-vpc-routing). Bạn không thể dùng [customer-owned IP address](https://docs.aws.amazon.com/outposts/latest/userguide/routing.html#ip-addressing) của riêng mình.
> - Mạng on-premises mà các Outposts local gateway kết nối tới phải có định tuyến cần thiết để các subnet truy cập được lẫn nhau.
> - Nếu muốn dùng security group cho tài nguyên trong các subnet, bạn phải dùng các quy tắc có source hoặc destination là dải địa chỉ IP trong các subnet Outpost. Bạn không thể dùng security group ID.
> - Các Outposts rack đang có có thể cần được cập nhật để hỗ trợ giao tiếp nội bộ VPC trên nhiều Outpost. Nếu tính năng này không hoạt động với bạn, [hãy liên hệ AWS Support](https://docs.aws.amazon.com/awssupport/latest/user/case-management.html).

**Ví dụ**

Với một VPC có CIDR 10.0.0.0/16, một subnet Outpost 1 có CIDR 10.0.1.0/24 và một subnet Outpost 2 có CIDR 10.0.2.0/24, entry trong route table của subnet Outpost 1 như sau:

| Destination | Target |
| --- | --- |
| 10.0.0.0/16 | Local |
| 10.0.2.0/24 | *lgw-1-id* |

Entry trong route table của subnet Outpost 2 như sau:

| Destination | Target |
| --- | --- |
| 10.0.0.0/16 | Local |
| 10.0.1.0/24 | *lgw-2-id* |

---

<a id="route-tables-vpc-peering"></a>

## 5. Định tuyến tới VPC peering connection

**📘 Theo docs AWS**

VPC peering connection là một kết nối mạng giữa hai VPC, cho phép bạn định tuyến traffic giữa chúng bằng địa chỉ private IPv4. Instance ở một trong hai VPC có thể giao tiếp với nhau như thể chúng thuộc cùng một mạng.

Để bật định tuyến traffic giữa các VPC trong một VPC peering connection, bạn phải thêm vào một hoặc nhiều subnet route table một route trỏ tới VPC peering connection. Việc này cho phép bạn truy cập toàn bộ hoặc một phần CIDR block của VPC kia trong peering connection. Tương tự, chủ của VPC kia phải thêm vào subnet route table của họ một route để định tuyến traffic trở lại VPC của bạn.

Ví dụ, bạn có một VPC peering connection (`pcx-11223344556677889`) giữa hai VPC, với thông tin sau:

- VPC A: CIDR block là 10.0.0.0/16
- VPC B: CIDR block là 172.31.0.0/16

Để bật traffic giữa hai VPC và cho phép truy cập toàn bộ IPv4 CIDR block của mỗi VPC, route table của VPC A được cấu hình như sau.

| Destination | Target |
| --- | --- |
| 10.0.0.0/16 | Local |
| 172.31.0.0/16 | pcx-11223344556677889 |

Route table của VPC B được cấu hình như sau.

| Destination | Target |
| --- | --- |
| 172.31.0.0/16 | Local |
| 10.0.0.0/16 | pcx-11223344556677889 |

VPC peering connection cũng có thể hỗ trợ giao tiếp IPv6 giữa các instance trong hai VPC, nếu các VPC và instance được bật giao tiếp IPv6.

Để bật định tuyến traffic IPv6 giữa các VPC, thêm vào route table một route trỏ tới VPC peering connection để truy cập toàn bộ hoặc một phần IPv6 CIDR block của VPC peering.

Ví dụ, vẫn dùng VPC peering connection ở trên (`pcx-11223344556677889`), giả sử các VPC có thông tin sau:

- VPC A: IPv6 CIDR block là `2001:db8:1234:1a00::/56`
- VPC B: IPv6 CIDR block là `2001:db8:5678:2b00::/56`

Để bật giao tiếp IPv6 qua VPC peering connection, thêm route sau vào subnet route table của VPC A.

| Destination | Target |
| --- | --- |
| 10.0.0.0/16 | Local |
| 172.31.0.0/16 | pcx-11223344556677889 |
| 2001:db8:5678:2b00::/56 | pcx-11223344556677889 |

Thêm route sau vào route table của VPC B.

| Destination | Target |
| --- | --- |
| 172.31.0.0/16 | Local |
| 10.0.0.0/16 | pcx-11223344556677889 |
| 2001:db8:1234:1a00::/56 | pcx-11223344556677889 |

Để biết thêm về VPC peering connection, xem [Amazon VPC Peering Guide](https://docs.aws.amazon.com/vpc/latest/peering/).

**💡 Giải thích thêm**

- Peering cần route ở **cả hai phía**: mỗi bên trỏ CIDR của bên kia về cùng một `pcx-…`. Thiếu một phía thì traffic trả về không có đường.

---

<a id="route-tables-vpce"></a>

## 6. Định tuyến tới gateway VPC endpoint

**📘 Theo docs AWS**

Gateway VPC endpoint cho phép bạn tạo một kết nối riêng tư giữa VPC và một dịch vụ AWS khác. Khi tạo gateway endpoint, bạn chỉ định các subnet route table trong VPC mà gateway endpoint sẽ dùng. Một route tự động được thêm vào mỗi route table đó, với destination là prefix list ID của dịch vụ (`pl-xxxxxxxx`) và target là endpoint ID (`vpce-xxxxxxxxxxxxxxxxx`). Bạn không thể tự xóa hay sửa route của endpoint, nhưng có thể đổi các route table mà endpoint dùng.

Để biết thêm về định tuyến cho endpoint và ảnh hưởng tới các route đến dịch vụ AWS, xem [Routing for gateway endpoints](https://docs.aws.amazon.com/vpc/latest/privatelink/gateway-endpoints.html#gateway-endpoint-routing).

---

<a id="route-tables-eigw"></a>

## 7. Định tuyến tới egress-only internet gateway

**📘 Theo docs AWS**

Bạn có thể tạo egress-only internet gateway cho VPC để các instance trong private subnet chủ động khởi tạo giao tiếp outbound tới internet, nhưng ngăn internet khởi tạo kết nối tới các instance đó. Egress-only internet gateway chỉ dùng cho traffic IPv6. Để cấu hình định tuyến cho egress-only internet gateway, thêm vào route table của private subnet một route đưa traffic IPv6 ra internet (`::/0`) tới egress-only internet gateway.

| Destination | Target |
| --- | --- |
| ::/0 | *eigw-id* |

Để biết thêm thông tin, xem [Enable outbound IPv6 traffic using an egress-only internet gateway](../07%20-%20Connect%20your%20VPC/07-02-00-egress-only-internet-gateway.md).

---

<a id="route-tables-tgw"></a>

## 8. Định tuyến cho transit gateway

**📘 Theo docs AWS**

Khi gắn một VPC vào transit gateway, bạn cần thêm một route vào subnet route table để traffic đi qua transit gateway.

Xét kịch bản sau, bạn có ba VPC gắn vào một transit gateway. Trong kịch bản này, mọi attachment đều liên kết với transit gateway route table và propagate vào transit gateway route table. Do đó, mọi attachment đều có thể định tuyến gói tin tới nhau, với transit gateway đóng vai trò một hub IP layer 3 đơn giản.

Ví dụ, bạn có hai VPC, với thông tin sau:

- VPC A: 10.1.0.0/16, attachment ID tgw-attach-11111111111111111
- VPC B: 10.2.0.0/16, attachment ID tgw-attach-22222222222222222

Để bật traffic giữa các VPC và cho phép truy cập transit gateway, route table của VPC A được cấu hình như sau.

| Destination | Target |
| --- | --- |
| 10.1.0.0/16 | local |
| 10.0.0.0/8 | *tgw-id* |

Sau đây là ví dụ về các entry trong transit gateway route table cho các VPC attachment.

| Destination | Target |
| --- | --- |
| 10.1.0.0/16 | tgw-attach-11111111111111111 |
| 10.2.0.0/16 | tgw-attach-22222222222222222 |

Để biết thêm về transit gateway route table, xem [Routing](https://docs.aws.amazon.com/vpc/latest/tgw/how-transit-gateways-work.html#tgw-routing-overview) trong *Amazon VPC Transit Gateways*.

---

<a id="route-tables-appliance-routing"></a>

## 9. Định tuyến cho middlebox appliance

**📘 Theo docs AWS**

Bạn có thể thêm middlebox appliance vào các đường định tuyến của VPC. Sau đây là các use case có thể có:

- Chặn bắt traffic đi vào VPC qua internet gateway hoặc virtual private gateway bằng cách chuyển nó tới một middlebox appliance trong VPC. Bạn có thể dùng middlebox routing wizard để AWS tự động cấu hình các route table phù hợp cho gateway, middlebox và subnet đích. Để biết thêm thông tin, xem [Middlebox routing wizard](06-06-00-middlebox-routing-console.md).
- Chuyển traffic giữa hai subnet tới một middlebox appliance. Bạn có thể làm vậy bằng cách tạo trong route table của một subnet một route khớp với CIDR của subnet kia, và chỉ định Gateway Load Balancer endpoint, NAT gateway, Network Firewall endpoint hoặc network interface của appliance làm target. Hoặc, để chuyển hướng toàn bộ traffic từ subnet tới bất kỳ subnet nào khác, thay target của local route bằng Gateway Load Balancer endpoint, NAT gateway hoặc network interface.

Bạn có thể cấu hình appliance theo nhu cầu. Ví dụ, bạn có thể cấu hình một security appliance rà quét toàn bộ traffic, hoặc một WAN acceleration appliance. Appliance được triển khai dưới dạng một Amazon EC2 instance trong một subnet của VPC, và được đại diện bằng một elastic network interface (network interface) trong subnet.

Nếu bật route propagation cho route table của subnet đích, hãy lưu ý tới thứ tự ưu tiên của route. AWS ưu tiên route cụ thể nhất, và nếu các route trùng nhau, AWS ưu tiên static route hơn propagated route.

Xem lại các route để đảm bảo traffic được định tuyến đúng và không có hậu quả ngoài ý muốn khi bật hoặc tắt route propagation (ví dụ, route propagation là bắt buộc với kết nối Direct Connect có hỗ trợ jumbo frame).

Để định tuyến inbound VPC traffic tới một appliance, bạn liên kết một route table với internet gateway hoặc virtual private gateway, và chỉ định network interface của appliance làm target cho VPC traffic. Để biết thêm thông tin, xem [Gateway route tables](06-05-03-gateway-route-tables.md). Bạn cũng có thể định tuyến outbound traffic từ subnet của mình tới một middlebox appliance trong subnet khác.

Để xem các ví dụ định tuyến middlebox, xem [Middlebox scenarios](06-06-02-00-middlebox-routing-examples.md).

<a id="appliance-considerations"></a>

### 9.1. Các điểm cần cân nhắc với appliance

Bạn có thể chọn một appliance của bên thứ ba từ [AWS Marketplace](https://aws.amazon.com/marketplace), hoặc tự cấu hình appliance của mình. Khi tạo hoặc cấu hình appliance, lưu ý các điểm sau:

- Appliance phải được cấu hình trong một subnet riêng, khác với subnet của traffic nguồn hoặc đích.
- Bạn phải tắt source/destination check trên appliance. Để biết thêm thông tin, xem [Changing the Source or Destination Checking](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/using-eni.html#change_source_dest_check) trong *Amazon EC2 User Guide*.
- Bạn không thể định tuyến traffic giữa các host trong cùng subnet qua một appliance.
- Appliance không nhất thiết phải thực hiện network address translation (NAT).
- Bạn có thể thêm vào route table một route cụ thể hơn local route. Bạn có thể dùng các route cụ thể hơn để chuyển hướng traffic giữa các subnet trong một VPC (East-West traffic) tới một middlebox appliance. Destination của route phải khớp với toàn bộ IPv4 hoặc IPv6 CIDR block của một subnet trong VPC.
- Để chặn bắt traffic IPv6, đảm bảo VPC, subnet và appliance đều hỗ trợ IPv6.

> **Quan trọng**
>
> Đừng định tuyến traffic từ các dịch vụ do AWS quản lý — chẳng hạn transit gateway, NAT gateway hoặc Network Load Balancer — qua một middlebox appliance rồi quay lại chính subnet mà dịch vụ đó được gắn vào. Cấu hình này gây ra hành vi định tuyến không đoán trước được và không được hỗ trợ.

<a id="appliance-routing-configuration"></a>

### 9.2. Định tuyến traffic giữa gateway và appliance

Để định tuyến inbound VPC traffic tới một appliance, bạn liên kết một route table với internet gateway hoặc virtual private gateway, và chỉ định network interface của appliance làm target cho VPC traffic. Trong ví dụ sau, VPC có một internet gateway, một appliance và một subnet chứa các instance. Traffic từ internet được định tuyến qua appliance.

![Định tuyến inbound traffic qua một appliance.](https://docs.aws.amazon.com/vpc/latest/userguide/images/gateway-appliance-routing.png)

Liên kết route table này với internet gateway hoặc virtual private gateway. Entry đầu là local route. Entry thứ hai gửi traffic IPv4 có đích là subnet tới network interface của appliance. Route này cụ thể hơn local route.

| Destination | Target |
| --- | --- |
| *VPC CIDR* | Local |
| *Subnet CIDR* | *Appliance network interface ID* |

Hoặc, bạn có thể thay target của local route bằng network interface của appliance. Cách này đảm bảo toàn bộ traffic tự động được định tuyến tới appliance, kể cả traffic có đích là những subnet bạn thêm vào VPC sau này.

| Destination | Target |
| --- | --- |
| *VPC CIDR* | *Appliance network interface ID* |

Để định tuyến traffic từ subnet của bạn tới một appliance ở subnet khác, thêm vào subnet route table một route đưa traffic tới network interface của appliance. Destination phải kém cụ thể hơn destination của local route. Ví dụ, với traffic có đích là internet, chỉ định `0.0.0.0/0` (mọi địa chỉ IPv4) làm destination.

| Destination | Target |
| --- | --- |
| *VPC CIDR* | Local |
| 0.0.0.0/0 | *Appliance network interface ID* |

Sau đó, trong route table liên kết với subnet của appliance, thêm một route gửi traffic trở lại internet gateway hoặc virtual private gateway.

| Destination | Target |
| --- | --- |
| *VPC CIDR* | Local |
| 0.0.0.0/0 | *igw-id* |

<a id="appliance-routing-configuration-inter-subnet"></a>

### 9.3. Định tuyến traffic liên subnet tới appliance

Bạn có thể định tuyến traffic có đích là một subnet cụ thể tới network interface của một appliance. Trong ví dụ sau, VPC có hai subnet và một appliance. Traffic giữa hai subnet được định tuyến qua appliance.

![Định tuyến traffic giữa các subnet qua một appliance.](https://docs.aws.amazon.com/vpc/latest/userguide/images/inter-subnet-appliance-routing.png)

**Security group**

Khi bạn định tuyến traffic giữa các instance ở những subnet khác nhau qua một middlebox appliance, security group của cả hai instance phải cho phép traffic đi giữa hai instance. Security group của mỗi instance phải tham chiếu tới địa chỉ private IP của instance kia, hoặc dải CIDR của subnet chứa instance kia, làm source. Nếu bạn tham chiếu security group của instance kia làm source, traffic sẽ không được phép đi giữa hai instance.

**Định tuyến**

Sau đây là route table ví dụ cho subnet A. Entry đầu cho phép các instance trong VPC giao tiếp với nhau. Entry thứ hai định tuyến toàn bộ traffic từ subnet A tới subnet B qua network interface của appliance.

| Destination | Target |
| --- | --- |
| *VPC CIDR* | Local |
| *Subnet B CIDR* | *Appliance network interface ID* |

Sau đây là route table ví dụ cho subnet B. Entry đầu cho phép các instance trong VPC giao tiếp với nhau. Entry thứ hai định tuyến toàn bộ traffic từ subnet B tới subnet A qua network interface của appliance.

| Destination | Target |
| --- | --- |
| *VPC CIDR* | Local |
| *Subnet A CIDR* | *Appliance network interface ID* |

Hoặc, bạn có thể thay target của local route bằng network interface của appliance. Cách này đảm bảo toàn bộ traffic tự động được định tuyến tới appliance, kể cả traffic có đích là những subnet bạn thêm vào VPC sau này.

| Destination | Target |
| --- | --- |
| *VPC CIDR* | *Appliance network interface ID* |

**💡 Giải thích thêm**

- **Middlebox appliance**: một máy đứng **giữa đường** để xem hoặc xử lý traffic (tường lửa, tăng tốc WAN…). Muốn traffic đi qua nó, bạn sửa route ở **cả chiều đi lẫn chiều về** để trỏ vào network interface của appliance.

---

<a id="route-tables-managed-prefix-list"></a>

## 10. Định tuyến bằng prefix list

**📘 Theo docs AWS**

Nếu thường xuyên tham chiếu cùng một tập CIDR block trên nhiều tài nguyên AWS, bạn có thể tạo một [customer-managed prefix list](../04%20-%20IP%20addressing/04-04-00-managed-prefix-lists.md) để gom chúng lại. Sau đó, bạn có thể chỉ định prefix list làm destination trong entry của route table. Về sau, bạn có thể thêm hoặc gỡ entry của prefix list mà không cần cập nhật các route table.

Ví dụ, bạn có một transit gateway với nhiều VPC attachment. Các VPC phải giao tiếp được với hai VPC attachment cụ thể có các CIDR block sau:

- 10.0.0.0/16
- 10.2.0.0/16

Bạn tạo một prefix list có cả hai entry. Trong các subnet route table, bạn tạo một route, chỉ định prefix list làm destination và transit gateway làm target.

| Destination | Target |
| --- | --- |
| 172.31.0.0/16 | Local |
| pl-123abc123abc123ab | *tgw-id* |

Số entry tối đa của prefix list được tính bằng đúng số entry đó trong route table.

---

<a id="route-tables-gwlbe"></a>

## 11. Định tuyến tới Gateway Load Balancer endpoint

**📘 Theo docs AWS**

Gateway Load Balancer cho phép bạn phân phối traffic tới một nhóm virtual appliance, chẳng hạn firewall. Bạn có thể tạo Gateway Load Balancer, cấu hình một [Gateway Load Balancer endpoint service](https://docs.aws.amazon.com/vpc/latest/privatelink/create-gateway-load-balancer-endpoint-service.html), rồi tạo một [Gateway Load Balancer endpoint](https://docs.aws.amazon.com/vpc/latest/privatelink/gateway-load-balancer-endpoints.html) trong VPC để kết nối VPC tới dịch vụ đó.

Để định tuyến traffic tới Gateway Load Balancer (ví dụ để kiểm tra bảo mật), chỉ định Gateway Load Balancer endpoint làm target trong các route table.

Để xem ví dụ về các security appliance đứng sau Gateway Load Balancer, xem [Configure middlebox traffic routing and inspection in a VPC](06-06-02-02-gwlb-route.md).

Để chỉ định Gateway Load Balancer endpoint trong route table, dùng ID của VPC endpoint. Ví dụ, để định tuyến traffic của 10.0.1.0/24 tới một Gateway Load Balancer endpoint, thêm route sau.

| Destination | Target |
| --- | --- |
| 10.0.1.0/24 | *vpc-endpoint-id* |

Khi dùng Gateway Load Balancer endpoint làm target, bạn không thể chỉ định prefix list làm destination. Nếu cố tạo hoặc thay một prefix list route có target là VPC Endpoint, bạn sẽ nhận lỗi: "Cannot create or replace a prefix list route targeting a VPC Endpoint."

Để biết thêm thông tin, xem [Gateway Load Balancers](https://docs.aws.amazon.com/elasticloadbalancing/latest/gateway/introduction.html).

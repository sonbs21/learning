# Subnets for your VPC

> Nguồn: **Amazon VPC User Guide — Subnets for your VPC**
> <https://docs.aws.amazon.com/vpc/latest/userguide/configure-subnets.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Kiến thức cơ bản về subnet](#1-kiến-thức-cơ-bản-về-subnet)
2. [Bảo mật subnet](#2-bảo-mật-subnet)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

*Subnet* là một dải địa chỉ IP trong VPC. Bạn có thể tạo các tài nguyên AWS, chẳng hạn EC2 instance, trong những subnet cụ thể.

**Các chủ đề**

- [Create a subnet](06-01-create-subnets.md)
- [Add or remove an IPv6 CIDR block from your subnet](06-02-subnet-associate-ipv6-cidr.md)
- [Modify the IP addressing attributes of your subnet](06-03-subnet-public-ip.md)
- [Subnet CIDR reservations](06-04-subnet-cidr-reservation.md)
- [Route tables](06-05-00-VPC_Route_Tables.md)
- [Middlebox routing wizard](06-06-00-middlebox-routing-console.md)
- [Delete a subnet](06-07-subnet-deleting.md)

---

<a id="subnet-basics"></a>

## 1. Kiến thức cơ bản về subnet

**📘 Theo docs AWS**

Mỗi subnet phải nằm trọn trong một Availability Zone và không thể trải qua nhiều zone. Bằng cách khởi chạy tài nguyên AWS trong các Availability Zone riêng biệt, bạn bảo vệ được ứng dụng trước sự cố của một Availability Zone đơn lẻ.

<a id="subnet-ip-address-range"></a>

### 1.1. Dải địa chỉ IP của subnet

Khi tạo subnet, bạn chỉ định địa chỉ IP của nó, tùy vào cấu hình của VPC:

- **IPv4 only** – Subnet có một IPv4 CIDR block nhưng không có IPv6 CIDR block. Tài nguyên trong subnet IPv4-only phải giao tiếp qua IPv4.
- **Dual stack** – Subnet có cả IPv4 CIDR block và IPv6 CIDR block. VPC phải có cả IPv4 CIDR block và IPv6 CIDR block. Tài nguyên trong subnet dual-stack có thể giao tiếp qua IPv4 và IPv6.
- **IPv6 only** – Subnet có một IPv6 CIDR block nhưng không có IPv4 CIDR block. VPC phải có IPv6 CIDR block. Tài nguyên trong subnet IPv6-only phải giao tiếp qua IPv6.

> **Lưu ý**
>
> Tài nguyên trong subnet IPv6-only được gán địa chỉ IPv4 link-local từ CIDR block 169.254.0.0/16. Các địa chỉ này dùng để giao tiếp với những dịch vụ chỉ có trong VPC. Để xem ví dụ, xem [Link-local addresses](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/using-instance-addressing.html#link-local-addresses) trong *Amazon EC2 User Guide*.

Để biết thêm thông tin, xem [IP addressing for your VPCs and subnets](../04%20-%20IP%20addressing/04-00-vpc-ip-addressing.md).

<a id="subnet-types"></a>

### 1.2. Các loại subnet

Loại subnet do cách bạn cấu hình định tuyến cho subnet quyết định. Ví dụ:

- **Public subnet** – Subnet có route trực tiếp tới một [internet gateway](../07%20-%20Connect%20your%20VPC/07-01-00-VPC_Internet_Gateway.md). Tài nguyên trong public subnet truy cập được internet công cộng.
- **Private subnet** – Subnet không có route trực tiếp tới internet gateway. Tài nguyên trong private subnet cần một [thiết bị NAT](../07%20-%20Connect%20your%20VPC/07-03-00-vpc-nat.md) để truy cập internet công cộng.
- **VPN-only subnet** – Subnet có route tới một [kết nối Site-to-Site VPN](https://docs.aws.amazon.com/vpn/latest/s2svpn/) qua virtual private gateway. Subnet không có route tới internet gateway.
- **Isolated subnet** – Subnet không có route tới đích nào bên ngoài VPC. Tài nguyên trong isolated subnet chỉ có thể truy cập, hoặc được truy cập bởi, các tài nguyên khác trong cùng VPC.
- **EVS subnet** – Loại subnet này được tạo bằng Amazon EVS. Để biết thêm thông tin, xem [VLAN subnet](https://docs.aws.amazon.com/evs/latest/userguide/concepts.html#concepts-evs-network) trong *Amazon EVS User Guide*.

<a id="subnet-diagram"></a>

### 1.3. Sơ đồ subnet

Sơ đồ sau cho thấy một VPC với các subnet trong hai Availability Zone và một internet gateway. Mỗi Availability Zone có một public subnet và một private subnet.

![Một VPC với các subnet trong hai Availability Zone.](https://docs.aws.amazon.com/vpc/latest/userguide/images/subnet-diagram.png)

Để xem các sơ đồ có subnet trong Local Zone và Wavelength Zone, xem [How AWS Local Zones work](https://docs.aws.amazon.com/local-zones/latest/ug/how-local-zones-work.html) và [How AWS Wavelength works](https://docs.aws.amazon.com/wavelength/latest/developerguide/how-wavelengths-work.html).

<a id="subnet-routing"></a>

### 1.4. Định tuyến của subnet

Mỗi subnet phải liên kết với một route table; route table chỉ định các route được phép cho outbound traffic rời subnet. Mọi subnet bạn tạo tự động được liên kết với main route table của VPC. Bạn có thể đổi liên kết này, và có thể đổi nội dung của main route table. Để biết thêm thông tin, xem [Configure route tables](06-05-00-VPC_Route_Tables.md).

<a id="subnet-settings"></a>

### 1.5. Thiết lập của subnet

Mọi subnet đều có một thuộc tính sửa được, quyết định network interface tạo trong subnet đó có được gán địa chỉ public IPv4 và, nếu áp dụng, địa chỉ IPv6 hay không. Điều này gồm cả network interface chính (ví dụ eth0) được tạo cho instance khi bạn khởi chạy instance trong subnet đó. Bất kể thuộc tính của subnet là gì, bạn vẫn có thể ghi đè thiết lập này cho một instance cụ thể lúc khởi chạy.

Sau khi tạo subnet, bạn có thể sửa các thiết lập sau:

- **Auto-assign IP settings**: Cho phép cấu hình các thiết lập tự động gán IP, để tự động yêu cầu địa chỉ public IPv4 hoặc IPv6 cho một network interface mới trong subnet này.
- **Resource-based Name (RBN) settings**: Cho phép chỉ định loại hostname cho các EC2 instance trong subnet này và cấu hình cách xử lý các truy vấn DNS A record và AAAA record. Để biết thêm thông tin, xem [Amazon EC2 instance hostname types](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/ec2-instance-naming.html) trong *Amazon EC2 User Guide*.

**💡 Giải thích thêm**

| Loại subnet | Route ra ngoài VPC |
| --- | --- |
| Public | Trực tiếp tới internet gateway |
| Private | Không trực tiếp tới internet gateway; cần thiết bị NAT để ra internet |
| VPN-only | Tới kết nối VPN qua virtual private gateway |
| Isolated | Không có |

---

<a id="subnet-security"></a>

## 2. Bảo mật subnet

**📘 Theo docs AWS**

Để bảo vệ tài nguyên AWS, AWS khuyến nghị dùng private subnet. Hãy dùng bastion host hoặc thiết bị NAT để cung cấp truy cập internet cho các tài nguyên, chẳng hạn EC2 instance, trong private subnet.

AWS cung cấp các tính năng giúp tăng cường bảo mật cho tài nguyên trong VPC. *Security group* cho phép inbound và outbound traffic cho các tài nguyên liên kết, chẳng hạn EC2 instance. *Network ACL* cho phép hoặc từ chối inbound và outbound traffic ở cấp subnet. Trong hầu hết trường hợp, security group đáp ứng được nhu cầu của bạn. Tuy nhiên, bạn có thể dùng network ACL nếu muốn có thêm một lớp bảo mật. Để biết thêm thông tin, xem [Compare security groups and network ACLs](../09%20-%20Security/09-04-infrastructure-security.md#VPC_Security_Comparison).

Theo thiết kế, mỗi subnet phải liên kết với một network ACL. Mọi subnet bạn tạo tự động được liên kết với default network ACL của VPC. Default network ACL cho phép toàn bộ inbound và outbound traffic. Bạn có thể cập nhật default network ACL, hoặc tạo network ACL tùy chỉnh và liên kết với các subnet. Để biết thêm thông tin, xem [Control subnet traffic with network access control lists](../09%20-%20Security/09-06-00-vpc-network-acls.md).

Bạn có thể tạo flow log trên VPC hoặc subnet để ghi lại traffic đi vào và đi ra các network interface trong VPC hoặc subnet. Bạn cũng có thể tạo flow log trên từng network interface riêng lẻ. Để biết thêm thông tin, xem [Logging IP traffic using VPC Flow Logs](../08%20-%20Monitoring/08-01-00-flow-logs.md).

**💡 Giải thích thêm**

- **Security group** gắn với **tài nguyên**, chỉ có quy tắc cho phép. **Network ACL** gắn với **subnet**, có cả cho phép lẫn từ chối.

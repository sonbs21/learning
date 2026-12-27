# What is Amazon VPC?

> Nguồn: **Amazon VPC User Guide — What is Amazon VPC?**
> <https://docs.aws.amazon.com/vpc/latest/userguide/what-is-amazon-vpc.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm (VPC, subnet, route table, gateway, endpoint, Availability Zone…), tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Các tính năng](#1-các-tính-năng)
2. [Bắt đầu với Amazon VPC](#2-bắt-đầu-với-amazon-vpc)
3. [Làm việc với Amazon VPC](#3-làm-việc-với-amazon-vpc)
4. [Giá của Amazon VPC](#4-giá-của-amazon-vpc)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Với Amazon Virtual Private Cloud (Amazon VPC), bạn có thể khởi chạy (launch) các tài nguyên AWS trong một mạng ảo được cô lập về mặt logic (logically isolated) do chính bạn định nghĩa. Mạng ảo này rất giống với một mạng truyền thống mà bạn vận hành trong data center của mình, đồng thời có thêm lợi ích từ việc sử dụng hạ tầng có khả năng mở rộng (scalable) của AWS.

Sơ đồ sau minh họa một VPC ví dụ. VPC này có một subnet trong mỗi Availability Zone của Region, các EC2 instance trong mỗi subnet, và một internet gateway để cho phép các tài nguyên trong VPC giao tiếp với internet.

![Một VPC với một internet gateway và các subnet trong ba Availability Zone.](https://docs.aws.amazon.com/vpc/latest/userguide/images/how-it-works.png)

Để biết thêm thông tin, xem [Amazon Virtual Private Cloud (Amazon VPC)](https://aws.amazon.com/vpc/).

**💡 Giải thích thêm**

- **VPC là gì**: một mạng riêng của bạn trên AWS. "Ảo" vì bạn không phải vận hành data center như với mạng truyền thống; "cô lập về mặt logic" nghĩa là mạng này được tách biệt bằng cách định nghĩa, chứ không nhất thiết bằng thiết bị vật lý riêng.
- **Đọc sơ đồ từ ngoài vào trong**:

| Lớp | Trong sơ đồ |
| --- | --- |
| Region | Khung ngoài cùng, chứa ba Availability Zone |
| VPC | Trải ngang qua cả ba Availability Zone |
| Subnet | Mỗi Availability Zone có một subnet, nằm gọn trong Availability Zone đó |
| EC2 instance | Nằm bên trong subnet |
| Internet gateway | Nằm ở rìa VPC, nối VPC với internet |

---

## 1. Các tính năng

**📘 Theo docs AWS**

Các tính năng sau giúp bạn cấu hình một VPC để cung cấp khả năng kết nối mà ứng dụng của bạn cần:

**Virtual private cloud (VPC)**

Một [VPC](../05%20-%20Virtual%20private%20clouds/05-00-configure-your-vpc.md) là một mạng ảo rất giống với một mạng truyền thống mà bạn vận hành trong data center của mình. Sau khi tạo VPC, bạn có thể thêm các subnet.

**Subnet**

Một [subnet](../06%20-%20Subnets/06-00-configure-subnets.md) là một dải địa chỉ IP trong VPC của bạn. Một subnet phải nằm trong một Availability Zone duy nhất. Sau khi thêm subnet, bạn có thể triển khai các tài nguyên AWS trong VPC.

**Đánh địa chỉ IP (IP addressing)**

Bạn có thể gán [địa chỉ IP](../04%20-%20IP%20addressing/04-00-vpc-ip-addressing.md), cả IPv4 lẫn IPv6, cho các VPC và subnet của mình. Bạn cũng có thể mang các địa chỉ public IPv4 và địa chỉ IPv6 GUA của mình lên AWS rồi cấp phát chúng cho các tài nguyên trong VPC, chẳng hạn EC2 instance, NAT gateway và Network Load Balancer.

**Định tuyến (routing)**

Dùng [route table](../06%20-%20Subnets/06-05-00-VPC_Route_Tables.md) để xác định network traffic từ subnet hoặc gateway của bạn được chuyển tới đâu.

**Gateway và endpoint**

Một [gateway](../07%20-%20Connect%20your%20VPC/07-00-extend-intro.md) kết nối VPC của bạn với một mạng khác. Ví dụ, dùng [internet gateway](../07%20-%20Connect%20your%20VPC/07-01-00-VPC_Internet_Gateway.md) để kết nối VPC với internet. Dùng [VPC endpoint](https://docs.aws.amazon.com/vpc/latest/privatelink/privatelink-access-aws-services.html) để kết nối riêng tư (privately) tới các dịch vụ AWS mà không cần internet gateway hay thiết bị NAT.

**Peering connection**

Dùng [VPC peering connection](https://docs.aws.amazon.com/vpc/latest/peering/) để định tuyến traffic giữa các tài nguyên trong hai VPC.

**Traffic Mirroring**

[Sao chép network traffic](https://docs.aws.amazon.com/vpc/latest/mirroring/) từ các network interface và gửi tới các appliance bảo mật và giám sát để kiểm tra gói tin chuyên sâu (deep packet inspection).

**Transit gateway**

Dùng [transit gateway](../07%20-%20Connect%20your%20VPC/07-05-extend-tgw.md), đóng vai trò là một hub trung tâm, để định tuyến traffic giữa các VPC, các kết nối VPN và các kết nối Direct Connect của bạn.

**VPC Flow Logs**

Một [flow log](../08%20-%20Monitoring/08-01-00-flow-logs.md) ghi lại thông tin về IP traffic đi vào và đi ra các network interface trong VPC của bạn.

**Kết nối VPN**

Kết nối các VPC với các mạng on-premises của bạn bằng [AWS Virtual Private Network (Site-to-Site VPN)](../07%20-%20Connect%20your%20VPC/07-06-vpn-connections.md).

**💡 Giải thích thêm**

- Có thể gom các tính năng trên thành ba nhóm theo **việc chúng giải quyết**:

| Bạn cần | Dùng |
| --- | --- |
| **Dựng mạng** | VPC, subnet, địa chỉ IP, route table |
| **Nối mạng với nơi khác** | Gateway, endpoint, peering connection, transit gateway, VPN |
| **Quan sát traffic** | Traffic Mirroring, VPC Flow Logs |

- Trong nhóm nối mạng, chọn theo **đầu bên kia là gì**:
  - Internet → **internet gateway**.
  - Dịch vụ AWS, đi đường riêng tư → **VPC endpoint**.
  - Một VPC khác → **VPC peering connection** (nối hai VPC).
  - Nhiều VPC, kết nối VPN và Direct Connect qua một điểm trung tâm → **transit gateway**.
  - Mạng on-premises → **Site-to-Site VPN**.
- **Traffic Mirroring khác Flow Logs**: Traffic Mirroring sao chép **chính traffic** để kiểm tra sâu tới gói tin; Flow Logs chỉ ghi lại **thông tin về** traffic.
- **VPC và subnet**: VPC là cả mạng, subnet là một dải địa chỉ IP bên trong mạng đó. Vì mỗi subnet chỉ nằm trong một Availability Zone, muốn có mặt ở nhiều Availability Zone thì cần nhiều subnet, như sơ đồ ở phần mở đầu.

---

## 2. Bắt đầu với Amazon VPC

**📘 Theo docs AWS**

Tài khoản AWS của bạn có sẵn một [default VPC](../05%20-%20Virtual%20private%20clouds/05-03-00-default-vpc.md) trong mỗi AWS Region. Các default VPC được cấu hình sao cho bạn có thể bắt đầu khởi chạy và kết nối tới các EC2 instance ngay lập tức. Để biết thêm thông tin, xem [Plan your VPC](../03%20-%20Plan%20your%20VPC/03-00-vpc-getting-started.md).

Bạn có thể chọn tạo thêm các VPC với những subnet, địa chỉ IP, gateway và định tuyến mà bạn cần. Để biết thêm thông tin, xem [Create a VPC](../05%20-%20Virtual%20private%20clouds/05-04-create-vpc.md).

**💡 Giải thích thêm**

- **Default VPC**: AWS đã tạo và cấu hình sẵn, dùng được ngay.
- **VPC tự tạo**: bạn tự quyết định subnet, địa chỉ IP, gateway và định tuyến. Tạo thêm khi bạn cần cấu hình riêng.

---

<a id="VPCInterfaces"></a>

## 3. Làm việc với Amazon VPC

**📘 Theo docs AWS**

Bạn có thể tạo và quản lý các VPC bằng bất kỳ giao diện nào sau đây:

- **AWS Management Console** — Cung cấp giao diện web để bạn truy cập các VPC của mình.
- **AWS Command Line Interface (AWS CLI)** — Cung cấp các lệnh cho nhiều dịch vụ AWS, trong đó có Amazon VPC, và được hỗ trợ trên Windows, Mac và Linux. Để biết thêm thông tin, xem [AWS Command Line Interface](https://aws.amazon.com/cli/).
- **AWS SDK** — Cung cấp các API dành riêng cho từng ngôn ngữ và lo giúp bạn nhiều chi tiết kết nối, chẳng hạn tính toán chữ ký (signature), xử lý việc thử lại (retry) request và xử lý lỗi. Để biết thêm thông tin, xem [AWS SDKs](https://aws.amazon.com/developer/tools/).
- **Query API** — Cung cấp các API action cấp thấp mà bạn gọi bằng HTTPS request. Dùng Query API là cách trực tiếp nhất để truy cập Amazon VPC, nhưng ứng dụng của bạn phải tự xử lý các chi tiết cấp thấp như tạo hash để ký request và xử lý lỗi. Để biết thêm thông tin, xem [Amazon VPC actions](https://docs.aws.amazon.com/AWSEC2/latest/APIReference/OperationList-query-vpc.html) trong *Amazon EC2 API Reference*.

**💡 Giải thích thêm**

| Giao diện | Bạn dùng qua | Việc ký request và xử lý lỗi |
| --- | --- | --- |
| Console | Trang web | Trang này không nhắc tới |
| AWS CLI | Dòng lệnh | Trang này không nhắc tới |
| AWS SDK | Code, bằng ngôn ngữ bạn dùng | SDK lo giúp |
| Query API | HTTPS request | Ứng dụng của bạn tự lo |

- Nếu gọi từ code, khác biệt chính giữa **SDK** và **Query API** nằm ở cột cuối: SDK đã làm sẵn phần ký request, retry và xử lý lỗi.

---

## 4. Giá của Amazon VPC

**📘 Theo docs AWS**

Không có phụ phí khi sử dụng VPC. Tuy nhiên, một số thành phần của VPC có tính phí, chẳng hạn NAT gateway, IP Address Manager, traffic mirroring, Reachability Analyzer và Network Access Analyzer. Để biết thêm thông tin, xem [Amazon VPC Pricing](https://aws.amazon.com/vpc/pricing/).

Gần như mọi tài nguyên bạn khởi chạy trong virtual private cloud (VPC) đều cung cấp cho bạn một địa chỉ IP để kết nối. Phần lớn tài nguyên trong VPC dùng địa chỉ private IPv4. Tuy nhiên, những tài nguyên cần truy cập trực tiếp tới internet qua IPv4 thì dùng địa chỉ public IPv4.

Amazon VPC cho phép bạn khởi chạy các managed service, chẳng hạn Elastic Load Balancing, Amazon RDS và Amazon EMR, mà không cần thiết lập VPC từ trước. Nó làm điều này bằng cách dùng [default VPC](../05%20-%20Virtual%20private%20clouds/05-03-00-default-vpc.md) trong tài khoản của bạn, nếu có. Mọi địa chỉ public IPv4 mà managed service cấp phát cho tài khoản của bạn đều sẽ bị tính phí. Các khoản phí này sẽ được gắn với dịch vụ Amazon VPC trong AWS Cost and Usage Report của bạn.

**Giá của địa chỉ public IPv4**

*Địa chỉ public IPv4* là địa chỉ IPv4 có thể định tuyến được từ internet. Một tài nguyên cần có địa chỉ public IPv4 để có thể được truy cập trực tiếp từ internet qua IPv4.

Nếu bạn là khách hàng [AWS Free Tier](https://aws.amazon.com/free/) hiện tại hoặc mới, bạn được dùng miễn phí 750 giờ địa chỉ public IPv4 với dịch vụ EC2. Nếu bạn không dùng dịch vụ EC2 trong AWS Free Tier, địa chỉ public IPv4 sẽ bị tính phí. Để biết giá cụ thể, xem tab *Public IPv4 address* trong [Amazon VPC Pricing](https://aws.amazon.com/vpc/pricing/).

Địa chỉ private IPv4 ([RFC 1918](https://datatracker.ietf.org/doc/html/rfc1918)) không bị tính phí. Để biết thêm về cách tính phí địa chỉ public IPv4 cho các shared VPC, xem [Billing and metering for the owner and participants](../05%20-%20Virtual%20private%20clouds/05-10-00-vpc-sharing.md#vpc-sharing-permissions).

Địa chỉ public IPv4 có các loại sau:

- **Địa chỉ Elastic IP (EIP)**: Các địa chỉ public IPv4 tĩnh do Amazon cung cấp, bạn có thể liên kết chúng với một EC2 instance, elastic network interface hoặc tài nguyên AWS.
- **Địa chỉ public IPv4 của EC2**: Các địa chỉ public IPv4 được Amazon gán cho một EC2 instance (nếu EC2 instance được khởi chạy vào một default subnet, hoặc vào một subnet đã được cấu hình để tự động gán địa chỉ public IPv4).
- **Địa chỉ BYOIPv4**: Các địa chỉ public IPv4 thuộc dải địa chỉ IPv4 mà bạn đã mang lên AWS bằng [Bring your own IP addresses (BYOIP)](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/ec2-byoip.html).
- **Địa chỉ IPv4 do dịch vụ quản lý (service-managed)**: Các địa chỉ public IPv4 được tự động cấp phát trên các tài nguyên AWS và do một dịch vụ AWS quản lý. Ví dụ, các địa chỉ public IPv4 trên Amazon ECS, Amazon RDS hoặc Amazon WorkSpaces.

Danh sách sau cho thấy các dịch vụ AWS phổ biến nhất có thể dùng địa chỉ public IPv4.

- Amazon WorkSpaces Applications
- [AWS Client VPN](https://docs.aws.amazon.com/vpn/latest/clientvpn-admin/what-is.html#what-is-pricing)
- AWS Database Migration Service
- Amazon EC2
- Amazon Elastic Container Service
- Amazon EKS
- Amazon EMR
- Amazon GameLift Servers
- AWS Global Accelerator
- AWS Mainframe Modernization
- Amazon Managed Streaming for Apache Kafka
- Amazon MQ
- Amazon RDS
- Amazon Redshift
- AWS Site-to-Site VPN
- Amazon VPC NAT gateway
- Amazon WorkSpaces
- Elastic Load Balancing

**💡 Giải thích thêm**

- **Cái gì miễn phí, cái gì tính tiền**:

| Không tính phí | Có tính phí |
| --- | --- |
| Bản thân VPC | NAT gateway, IP Address Manager, traffic mirroring, Reachability Analyzer, Network Access Analyzer |
| Địa chỉ private IPv4 | Địa chỉ public IPv4 (trừ 750 giờ dùng với EC2 trong Free Tier) |

- **Public và private IPv4 khác nhau ở đâu**: địa chỉ public định tuyến được từ internet, nên tài nguyên có nó mới có thể được truy cập *trực tiếp* từ internet qua IPv4. Phần lớn tài nguyên trong VPC chỉ dùng địa chỉ private.
- **Điểm dễ bất ngờ trên hóa đơn**: managed service có thể tự cấp phát địa chỉ public IPv4 trong default VPC của bạn. Khoản phí đó nằm ở mục **Amazon VPC** trong Cost and Usage Report, chứ không nằm ở mục của managed service kia.
- **Phân biệt bốn loại địa chỉ public IPv4**, theo nguồn gốc của địa chỉ:
  - **EIP**: Amazon cung cấp, *tĩnh*, bạn tự liên kết với tài nguyên.
  - **Public IPv4 của EC2**: Amazon gán cho instance khi khởi chạy vào subnet phù hợp.
  - **BYOIPv4**: địa chỉ *của bạn*, mang lên AWS.
  - **Service-managed**: dịch vụ AWS tự cấp phát và quản lý.

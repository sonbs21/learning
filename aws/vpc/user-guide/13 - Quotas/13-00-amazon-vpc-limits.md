# Amazon VPC quotas

> Nguồn: **Amazon VPC User Guide — Amazon VPC quotas**
> <https://docs.aws.amazon.com/vpc/latest/userguide/amazon-vpc-limits.html>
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
2. [DNS](#2-dns)
3. [Địa chỉ Elastic IP](#3-địa-chỉ-elastic-ip)
4. [Gateway](#4-gateway)
5. [Customer-managed prefix list](#5-customer-managed-prefix-list)
6. [Network ACL](#6-network-acl)
7. [Network interface](#7-network-interface)
8. [Route table](#8-route-table)
9. [Route server](#9-route-server)
10. [Security group](#10-security-group)
11. [Chia sẻ VPC subnet](#11-chia-sẻ-vpc-subnet)
12. [Network Address Usage](#12-network-address-usage)
13. [Amazon EC2 API throttling](#13-amazon-ec2-api-throttling)
14. [Các tài liệu quota khác](#14-các-tài-liệu-quota-khác)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Các bảng sau liệt kê các quota (trước đây gọi là limit) của tài nguyên Amazon VPC cho tài khoản AWS. Trừ khi có ghi chú khác, các quota này tính theo Region.

Nếu bạn yêu cầu tăng một quota áp dụng theo từng tài nguyên, AWS tăng quota đó cho mọi tài nguyên trong Region.

**💡 Giải thích thêm**

- Cột **Tên** giữ nguyên tiếng Anh, vì đó là tên bạn sẽ thấy và tìm trong Service Quotas console.
- Dấu phẩy trong số là dấu phân cách hàng nghìn: `1,000` là một nghìn.

---

<a id="vpc-limits-vpcs-subnets"></a>

## 1. VPC và subnet

**📘 Theo docs AWS**

| Tên | Mặc định | Điều chỉnh được | Ghi chú |
| --- | --- | --- | --- |
| VPCs per Region | 5 | [Có](https://console.aws.amazon.com/servicequotas/home/services/vpc/quotas/L-F678F1CE) | Tăng quota này cũng tăng quota Internet gateways per Region thêm cùng một lượng.<br />Bạn có thể tăng giới hạn này để có hàng trăm VPC mỗi Region. |
| Subnets per VPC | 200 | [Có](https://console.aws.amazon.com/servicequotas/home/services/vpc/quotas/L-407747CB) |  |
| IPv4 CIDR blocks per VPC | 5 | [Có](https://console.aws.amazon.com/servicequotas/home/services/vpc/quotas/L-83CA0A9D) (tới 50) | CIDR block chính này và mọi CIDR block phụ được tính vào quota này. |
| IPv6 CIDR blocks per VPC | 5 | [Có](https://console.aws.amazon.com/servicequotas/home/services/vpc/quotas/L-085A6257) (tới 50) | Số CIDR bạn có thể cấp phát cho một VPC. |
| VPC Block Public Access exclusions per account per Region | 50 | Có. Để yêu cầu tăng, xem [Request a service quota increase](https://docs.aws.amazon.com/awssupport/latest/user/create-service-quota-increase.html) trong AWS Support User Guide. | Số [VPC BPA exclusion](../09%20-%20Security/09-09-01-security-vpc-bpa-basics.md#security-vpc-bpa-exclusions) bạn có thể tạo trong một tài khoản. |

---

<a id="vpc-limits-dns"></a>

## 2. DNS

**📘 Theo docs AWS**

Mỗi EC2 instance có thể gửi 1024 gói tin mỗi giây trên mỗi network interface tới Route 53 Resolver (cụ thể là địa chỉ .2, chẳng hạn 10.0.0.2 và 169.254.169.253). Không thể tăng quota này. Số DNS query mỗi giây mà Route 53 Resolver hỗ trợ thay đổi theo loại query, kích thước phản hồi và giao thức đang dùng. Để biết thêm thông tin và khuyến nghị về kiến trúc DNS mở rộng được, xem Technical Guide [AWS Hybrid DNS with Active Directory](https://d1.awsstatic.com/whitepapers/aws-hybrid-dns-with-active-directory.pdf).

---

<a id="vpc-limits-eips"></a>

## 3. Địa chỉ Elastic IP

**📘 Theo docs AWS**

| Tên | Mặc định | Điều chỉnh được | Ghi chú |
| --- | --- | --- | --- |
| Elastic IP addresses per Region | 5 | [Có](https://console.aws.amazon.com/servicequotas/home/services/ec2/quotas/L-0263D0A3) | Quota này áp dụng cho các VPC của từng tài khoản AWS và các VPC được chia sẻ. |
| Elastic IP addresses per public NAT gateway | 2 | [Có](https://console.aws.amazon.com/servicequotas/home/services/vpc/quotas/L-5F53652F) | Bạn có thể yêu cầu tăng quota tới 8. |

---

<a id="vpc-limits-gateways"></a>

## 4. Gateway

**📘 Theo docs AWS**

| Tên | Mặc định | Điều chỉnh được | Ghi chú |
| --- | --- | --- | --- |
| Egress-only internet gateways per Region | 5 | [Có](https://console.aws.amazon.com/servicequotas/home/services/vpc/quotas/L-45FE3B85) | Để tăng quota này, tăng quota VPCs per Region. Bạn chỉ có thể gắn một egress-only internet gateway vào một VPC tại một thời điểm. |
| Internet gateways per Region | 5 | [Có](https://console.aws.amazon.com/servicequotas/home/services/vpc/quotas/L-A4707A72) | Để tăng quota này, tăng quota VPCs per Region. Bạn chỉ có thể gắn một internet gateway vào một VPC tại một thời điểm. |
| NAT gateways per Availability Zone | 5 | [Có](https://console.aws.amazon.com/servicequotas/home/services/vpc/quotas/L-FE5A380F) | NAT gateway chỉ được tính vào quota khi ở các trạng thái pending, active và deleting. |
| Private IP address quota per NAT gateway | 8 | [Có](https://console.aws.amazon.com/servicequotas/home/services/vpc/quotas/L-DFA99DE7) |  |
| Carrier gateways per VPC | 1 | Không |  |

---

<a id="vpc-quotas-managed-prefix-lists"></a>

## 5. Customer-managed prefix list

**📘 Theo docs AWS**

Dù các quota mặc định của customer-managed prefix list điều chỉnh được, bạn không thể yêu cầu tăng bằng Service Quotas console. Bạn phải mở một support case. Xem [Request a service quota increase](https://docs.aws.amazon.com/awssupport/latest/user/create-service-quota-increase.html) trong *AWS Support User Guide*.

| Tên | Mặc định | Điều chỉnh được | Ghi chú |
| --- | --- | --- | --- |
| Prefix lists per Region | 100 | Có |  |
| Versions per prefix list | 1,000 | Có | Nếu một prefix list có 1,000 phiên bản được lưu và bạn thêm một phiên bản mới, phiên bản cũ nhất bị gỡ để thêm được phiên bản mới. |
| Maximum number of entries per prefix list | 1,000 | Có | Bạn có thể đổi kích thước một customer-managed prefix list tới 1000. Để biết thêm thông tin, xem [Resize a prefix list](../04%20-%20IP%20addressing/04-04-01-01-00-work-with-cust-managed-prefix-lists.md#resize-managed-prefix-list). Khi bạn tham chiếu một prefix list trong một tài nguyên, số mục tối đa của prefix list được tính vào quota số mục của tài nguyên đó. Ví dụ, nếu bạn tạo một prefix list có tối đa 20 mục và tham chiếu prefix list đó trong một quy tắc security group, nó được tính là 20 quy tắc security group. |
| References to a prefix list per resource type | 10,000 | Có | Quota này áp dụng cho mỗi loại tài nguyên có thể tham chiếu prefix list. Ví dụ, bạn có thể có 10,000 tham chiếu tới một prefix list trên mọi security group, cộng 10,000 tham chiếu tới một prefix list trên mọi subnet route table. Nếu bạn chia sẻ prefix list với các tài khoản AWS khác, các tham chiếu của tài khoản khác tới prefix list của bạn được tính vào quota của bạn. |

---

<a id="vpc-limits-nacls"></a>

## 6. Network ACL

**📘 Theo docs AWS**

| Tên | Mặc định | Điều chỉnh được | Ghi chú |
| --- | --- | --- | --- |
| Network ACLs per VPC | 200 | [Có](https://console.aws.amazon.com/servicequotas/home/services/vpc/quotas/L-B4A6D682) | Bạn có thể liên kết một network ACL với một hoặc nhiều subnet trong một VPC. |
| Rules per network ACL | 20 | [Có](https://console.aws.amazon.com/servicequotas/home/services/vpc/quotas/L-2AEEBF1A) | Quota này quyết định cả số quy tắc inbound tối đa và số quy tắc outbound tối đa. Quota này có thể được tăng tới tối đa 40 quy tắc inbound và 40 quy tắc outbound (tổng cộng 80 quy tắc), nhưng hiệu năng mạng có thể bị ảnh hưởng. |

---

<a id="vpc-limits-enis"></a>

## 7. Network interface

**📘 Theo docs AWS**

| Tên | Mặc định | Điều chỉnh được | Ghi chú |
| --- | --- | --- | --- |
| Network interfaces per instance | Thay đổi theo instance type | Không | Trên các instance type hỗ trợ cấp phát ENA queue cấu hình được, số network interface bạn có thể gắn còn phụ thuộc vào số ENA queue của mỗi network interface. Để biết thêm thông tin, xem [Maximum IP addresses per network interface](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/AvailableIpPerENI.html) và [ENA queues](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/ena-queues.html) trong Amazon EC2 User Guide. |
| Network interfaces per Region | 5,000 | [Có](https://console.aws.amazon.com/servicequotas/home/services/vpc/quotas/L-DF5E4CA3) | Quota này áp dụng cho các VPC của từng tài khoản AWS và các VPC được chia sẻ. Giới hạn này được áp dụng theo từng Availability Zone (AZ). Ví dụ, nếu các network interface nằm ở ba AZ, mỗi AZ có giới hạn 5,000 và Region có giới hạn 15,000. |

---

<a id="vpc-limits-route-tables"></a>

## 8. Route table

**📘 Theo docs AWS**

| Tên | Mặc định | Điều chỉnh được | Ghi chú |
| --- | --- | --- | --- |
| Route tables per VPC | 200 | [Có](https://console.aws.amazon.com/servicequotas/home/services/vpc/quotas/L-589F43AA) | Main route table được tính vào quota này. Lưu ý rằng nếu yêu cầu tăng quota cho route table, bạn có thể cũng muốn yêu cầu tăng quota cho subnet. Trong khi route table có thể dùng chung cho nhiều subnet, một subnet chỉ có thể liên kết với một route table. |
| Routes per route table (non-propagated routes) | 500 | [Có](https://console.aws.amazon.com/servicequotas/home/services/vpc/quotas/L-93826ACB) | Bạn có thể tăng quota này tới tối đa 1,000; tuy nhiên, hiệu năng mạng có thể bị ảnh hưởng. Quota này được áp dụng riêng cho route IPv4 và route IPv6. Nếu có hơn 125 route, AWS khuyến nghị bạn phân trang các lời gọi mô tả route table để có hiệu năng tốt hơn. |
| Propagated routes per route table | 100 | Không | Nếu cần thêm prefix, hãy quảng bá một default route. |

---

<a id="vpc-limits-route-servers"></a>

## 9. Route server

**📘 Theo docs AWS**

| Tên | Mặc định | Điều chỉnh được | Ghi chú |
| --- | --- | --- | --- |
| Route servers per VPC | 5 | Có. Để yêu cầu tăng, xem [Request a service quota increase](https://docs.aws.amazon.com/awssupport/latest/user/create-service-quota-increase.html) trong AWS Support User Guide. |  |
| Route server endpoints per route server | 10 | Có. Để yêu cầu tăng, xem [Request a service quota increase](https://docs.aws.amazon.com/awssupport/latest/user/create-service-quota-increase.html) trong AWS Support User Guide. |  |
| Peering sessions per network interface | 20 | Có. Để yêu cầu tăng, xem [Request a service quota increase](https://docs.aws.amazon.com/awssupport/latest/user/create-service-quota-increase.html) trong AWS Support User Guide. |  |
| Route server endpoints per route server and subnet | 2 | Không | Bạn chỉ có thể có hai endpoint trong cùng subnet cho cùng route server, để dự phòng. |
| Routes per route server peer | 100 | Không | Đây là số route có thể được quảng bá động qua một route server peer. |
| Routes per route server | 100 | Không | Đây là số route có thể được cài vào Forwarding Information Base (FIB) của một route server. |

---

<a id="vpc-limits-security-groups"></a>

## 10. Security group

**📘 Theo docs AWS**

| Tên | Mặc định | Điều chỉnh được | Ghi chú |
| --- | --- | --- | --- |
| VPC security groups per Region | 2,500 | [Có](https://console.aws.amazon.com/servicequotas/home/services/vpc/quotas/L-E79EC296) | Quota này áp dụng cho các VPC của từng tài khoản AWS và các VPC được chia sẻ. Nếu bạn tăng quota này lên hơn 5,000 security group trong một Region, AWS khuyến nghị bạn phân trang các lời gọi mô tả security group để có hiệu năng tốt hơn. |
| Inbound or outbound rules per security group | 60 | [Có](https://console.aws.amazon.com/servicequotas/home/services/vpc/quotas/L-0EA8095F) | Quota này được áp dụng riêng cho quy tắc inbound và outbound. Với tài khoản có quota mặc định 60 quy tắc, một security group có thể có 60 quy tắc inbound và 60 quy tắc outbound. Ngoài ra, quota này được áp dụng riêng cho quy tắc IPv4 và quy tắc IPv6. Với tài khoản có quota mặc định 60 quy tắc, một security group có thể có 60 quy tắc inbound cho IPv4 traffic và 60 quy tắc inbound cho IPv6 traffic. Để biết thêm thông tin, xem [Security group size](../09%20-%20Security/09-05-01-security-group-rules.md#security-group-size). Thay đổi quota áp dụng cho cả quy tắc inbound và outbound.<br />Quota này áp dụng cho các security group không đặt MaxRules. Với security group có MaxRules, giới hạn là giá trị MaxRules. Quota Security group rules per network interface chi phối tổng số trên một network interface. Nếu bạn không dùng MaxRules, quota này nhân với quota Security groups per network interface không được vượt quá 1,000. |
| Security groups per network interface | 5 | [Có](https://console.aws.amazon.com/servicequotas/home/services/vpc/quotas/L-2AFB9258) (tới 16) | Quota này nhân với quota số quy tắc mỗi security group không được vượt quá 1,000. Để giảm quota Security groups per network interface xuống dưới giá trị mặc định 5, xem [Request a service quota increase](https://docs.aws.amazon.com/awssupport/latest/user/create-service-quota-increase.html) trong AWS Support User Guide. Quy trình yêu cầu giảm giống quy trình yêu cầu tăng. Quota này không áp dụng cho network interface có ít nhất một security group có MaxRules. Nếu bạn dùng MaxRules, tổng các giá trị MaxRules của mọi security group liên kết với một network interface không được vượt quota Security group rules per network interface. |
| Security group rules per network interface | 300 | [Có](https://console.aws.amazon.com/servicequotas/home/services/vpc/quotas/L-47CDD2C2) | Nếu mọi security group trên một network interface đều đặt MaxRules, tổng các giá trị đó không được vượt quota này. Nếu chỉ một số security group đặt MaxRules, xem [Security groups with and without MaxRules on a network interface](../09%20-%20Security/09-05-01-security-group-rules.md#security-group-max-rules-mixed). Quota này áp dụng riêng cho quy tắc inbound và outbound, và cho quy tắc IPv4 và IPv6. Bạn có thể tăng quota này tới tối đa 1,000. |
| Maximum rules (MaxRules) for a single security group | Không có (tùy chọn) | Không áp dụng | MaxRules là tùy chọn. Bạn đặt MaxRules trên từng security group. Giá trị có thể từ 1 tới quota Security group rules per network interface của bạn. Giá trị áp dụng riêng cho các quy tắc IPv4 inbound, IPv4 outbound, IPv6 inbound và IPv6 outbound. Để biết thêm thông tin, xem [Maximum rules (MaxRules)](../09%20-%20Security/09-05-01-security-group-rules.md#security-group-max-rules). |

Để biết cách đặt giới hạn quy tắc khác nhau cho từng security group, xem [Maximum rules (MaxRules)](../09%20-%20Security/09-05-01-security-group-rules.md#security-group-max-rules).

---

<a id="vpc-share-limits"></a>

## 11. Chia sẻ VPC subnet

**📘 Theo docs AWS**

Mọi quota VPC tiêu chuẩn áp dụng cho các VPC subnet được chia sẻ.

| Tên | Mặc định | Điều chỉnh được | Ghi chú |
| --- | --- | --- | --- |
| Participant accounts per VPC | 100 | [Có](https://console.aws.amazon.com/servicequotas/home/services/vpc/quotas/L-2C462E13) | Số tài khoản participant riêng biệt tối đa mà các subnet trong một VPC có thể được chia sẻ cùng. Đây là quota theo VPC và áp dụng trên mọi subnet được chia sẻ trong một VPC. Chủ sở hữu VPC có thể xem các network interface và security group gắn với tài nguyên của participant. |
| Subnets that can be shared with an account | 100 | [Có](https://console.aws.amazon.com/servicequotas/home/services/vpc/quotas/L-44499CD2) | Đây là số subnet tối đa có thể được chia sẻ với một tài khoản AWS. |

---

<a id="vpc-size-limits"></a>

## 12. Network Address Usage

**📘 Theo docs AWS**

Network Address Usage (NAU) gồm các địa chỉ IP, network interface và CIDR trong managed prefix list. NAU là một metric áp dụng cho các tài nguyên trong VPC, giúp bạn lên kế hoạch và giám sát kích thước của VPC. Để biết thêm thông tin, xem [Network Address Usage](../05%20-%20Virtual%20private%20clouds/05-09-network-address-usage.md).

Các tài nguyên tạo nên số đếm NAU có service quota riêng của chúng. Kể cả khi một VPC còn dung lượng NAU, bạn sẽ không khởi chạy được tài nguyên vào VPC nếu các tài nguyên đã vượt service quota của chúng.

| Tên | Mặc định | Điều chỉnh được | Ghi chú |
| --- | --- | --- | --- |
| Network Address Usage | 64,000 | [Có](https://console.aws.amazon.com/servicequotas/home/services/vpc/quotas/L-BB24F6E5) (tới 256,000) | Số NAU unit tối đa cho mỗi VPC. |
| Peered Network Address Usage | 128,000 | [Có](https://console.aws.amazon.com/servicequotas/home/services/vpc/quotas/L-CD17FD4B) (tới 512,000) | Số NAU unit tối đa cho một VPC và mọi VPC peer trong cùng Region của nó. Các VPC được peer giữa các Region khác nhau không đóng góp vào con số này. |

---

<a id="api-limits"></a>

## 13. Amazon EC2 API throttling

**📘 Theo docs AWS**

Để biết về việc throttling của Amazon EC2, xem [Request throttling](https://docs.aws.amazon.com/ec2/latest/devguide/ec2-api-throttling.html) trong *Amazon EC2 Developer Guide*.

---

<a id="additional-quotas"></a>

## 14. Các tài liệu quota khác

**📘 Theo docs AWS**

Để biết thêm thông tin, xem các mục sau:

- [AWS Client VPN quotas](https://docs.aws.amazon.com/vpn/latest/clientvpn-admin/limits.html) trong *AWS Client VPN Administrator Guide*
- [Direct Connect quotas](https://docs.aws.amazon.com/directconnect/latest/UserGuide/limits.html) trong *AWS Direct Connect User Guide*
- [Peering quotas](https://docs.aws.amazon.com/vpc/latest/peering/vpc-peering-connection-quotas.html) trong *Amazon VPC Peering Guide*
- [PrivateLink quotas](https://docs.aws.amazon.com/vpc/latest/privatelink/vpc-limits-endpoints.html) trong *AWS PrivateLink Guide*
- [Site-to-Site VPN quotas](https://docs.aws.amazon.com/vpn/latest/s2svpn/vpn-limits.html) trong *AWS Site-to-Site VPN User Guide*
- [Traffic Mirroring quotas](https://docs.aws.amazon.com/vpc/latest/mirroring/traffic-mirroring-quotas.html) trong *Amazon VPC Traffic Mirroring Guide*
- [Transit gateway quotas](https://docs.aws.amazon.com/vpc/latest/tgw/transit-gateway-quotas.html) trong *Amazon VPC Transit Gateways Guide*

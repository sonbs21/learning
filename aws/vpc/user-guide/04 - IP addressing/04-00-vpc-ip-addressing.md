# IP addressing for your VPCs and subnets

> Nguồn: **Amazon VPC User Guide — IP addressing for your VPCs and subnets**
> <https://docs.aws.amazon.com/vpc/latest/userguide/vpc-ip-addressing.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Địa chỉ private IPv4](#1-địa-chỉ-private-ipv4)
2. [Địa chỉ public IPv4](#2-địa-chỉ-public-ipv4)
3. [Địa chỉ IPv6](#3-địa-chỉ-ipv6)
4. [Dùng địa chỉ IP của riêng bạn](#4-dùng-địa-chỉ-ip-của-riêng-bạn)
5. [Dùng Amazon VPC IP Address Manager](#5-dùng-amazon-vpc-ip-address-manager)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Địa chỉ IP cho phép các tài nguyên trong VPC giao tiếp với nhau và với các tài nguyên trên internet.

Ký pháp Classless Inter-Domain Routing (CIDR) là một cách biểu diễn địa chỉ IP cùng network mask của nó. Định dạng của các địa chỉ này như sau:

- Một địa chỉ IPv4 đơn lẻ dài 32 bit, gồm 4 nhóm, mỗi nhóm tối đa 3 chữ số thập phân, từ 0-255. Ví dụ: 10.0.1.0.
- Một IPv4 CIDR block gồm một địa chỉ IPv4, theo sau là dấu gạch chéo và một số từ 0 đến 32. Ví dụ, 10.0.0.0/16 biểu diễn 65,536 địa chỉ IPv4 từ 10.0.0.0 đến 10.0.255.255.
- Một địa chỉ IPv6 đơn lẻ dài 128 bit, gồm 8 đoạn (segment), mỗi đoạn 4 chữ số thập lục phân. Ví dụ: 2001:0db8:85a3:0000:0000:8a2e:0370:7334. Không cần ghi các số 0 đứng đầu trong một đoạn. Bạn cũng có thể thay các đoạn toàn số 0 liên tiếp bằng dấu hai chấm kép (::), một lần trong mỗi địa chỉ. Vì vậy, địa chỉ ví dụ có thể rút gọn thành 2001:db8:85a3::8a2e:370:7334.
- Một IPv6 CIDR block gồm một địa chỉ IPv6 kết thúc bằng các đoạn toàn số 0, trong đó các đoạn này được thay bằng dấu hai chấm kép, theo sau là dấu gạch chéo và một số từ 0 đến 128. Ví dụ, 2001:db8:1234:1a00::/56 biểu diễn 2^72 địa chỉ IPv6 từ 2001:db8:1234:1a00:0000:0000:0000:0000 đến 2001:db8:1234:1aff:ffff:ffff:ffff:ffff.

Để biết thêm thông tin, xem [What is CIDR?](https://aws.amazon.com/what-is/cidr/)

**Các chủ đề**

- [VPC CIDR blocks](04-01-vpc-cidr-blocks.md)
- [Subnet CIDR blocks](04-02-subnet-sizing.md)
- [Compare IPv4 and IPv6](04-03-ipv4-ipv6-comparison.md)
- [Managed prefix lists](04-04-00-managed-prefix-lists.md)
- [AWS IP address ranges](04-05-00-aws-ip-ranges.md)
- [IPv6 support for your VPC](04-06-00-vpc-migrate-ipv6.md)
- [IPv6 support on AWS](04-07-aws-ipv6-support.md)

**💡 Giải thích thêm**

- Số sau dấu `/` cho biết **bao nhiêu bit đầu được giữ cố định**. Phần còn lại là số bit tự do, nên số `/` càng **lớn** thì block càng **nhỏ**.
  - `/16` của IPv4: 32 − 16 = 16 bit tự do → 2^16 = 65,536 địa chỉ.
  - `/56` của IPv6: 128 − 56 = 72 bit tự do → 2^72 địa chỉ.

---

<a id="vpc-private-ipv4-addresses"></a>

## 1. Địa chỉ private IPv4

**📘 Theo docs AWS**

Địa chỉ private IPv4 (trong chủ đề này còn gọi là *địa chỉ private IP*) không truy cập được qua internet, và có thể dùng để giao tiếp giữa các instance trong VPC. Khi bạn khởi chạy một instance vào VPC, một địa chỉ private IP chính (primary) lấy từ dải địa chỉ IPv4 của subnet được gán cho network interface chính (ví dụ eth0) của instance. Mỗi instance cũng được cấp một private DNS hostname (nội bộ) phân giải ra địa chỉ private IP của instance. Hostname có thể thuộc hai loại: dựa trên tài nguyên (resource-based) hoặc dựa trên IP (IP-based). Để biết thêm thông tin, xem [EC2 instance naming](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/ec2-instance-naming.html). Nếu bạn không chỉ định địa chỉ private IP chính, AWS chọn giúp bạn một địa chỉ IP còn trống trong dải của subnet. Để biết thêm về network interface, xem [Elastic Network Interfaces](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/using-eni.html) trong *Amazon EC2 User Guide*.

Bạn có thể gán thêm các địa chỉ private IP, gọi là địa chỉ private IP phụ (secondary), cho các instance đang chạy trong VPC. Khác với địa chỉ private IP chính, bạn có thể gán lại một địa chỉ private IP phụ từ network interface này sang network interface khác. Địa chỉ private IP vẫn gắn với network interface khi instance bị stop rồi khởi động lại, và được giải phóng khi instance bị terminate. Để biết thêm về địa chỉ IP chính và phụ, xem [Multiple IP Addresses](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/MultipleIP.html) trong *Amazon EC2 User Guide*.

Trong tài liệu này, địa chỉ private IP là các địa chỉ IP nằm trong dải IPv4 CIDR của VPC. Hầu hết dải địa chỉ IP của VPC nằm trong các dải địa chỉ private IP (không định tuyến công khai được) quy định trong RFC 1918; tuy nhiên, bạn có thể dùng các CIDR block định tuyến công khai được cho VPC. Bất kể dải địa chỉ IP của VPC là gì, AWS không hỗ trợ truy cập internet trực tiếp từ CIDR block của VPC, kể cả khi đó là CIDR block định tuyến công khai được. Bạn phải thiết lập truy cập internet qua một gateway; ví dụ internet gateway, virtual private gateway, kết nối AWS Site-to-Site VPN hoặc Direct Connect.

AWS không bao giờ quảng bá (advertise) dải địa chỉ IPv4 của subnet ra internet.

**💡 Giải thích thêm**

| | Private IP chính | Private IP phụ |
| --- | --- | --- |
| Có khi nào | Luôn được gán khi khởi chạy instance | Bạn gán thêm |
| Chuyển sang network interface khác | Không | Được |

- "Private" trong tài liệu này nghĩa là **nằm trong CIDR của VPC**, kể cả khi CIDR đó không thuộc RFC 1918.

---

<a id="vpc-public-ipv4-addresses"></a>

## 2. Địa chỉ public IPv4

**📘 Theo docs AWS**

Mọi subnet đều có một thuộc tính quyết định network interface được tạo trong subnet có tự động nhận địa chỉ public IPv4 (trong chủ đề này còn gọi là *địa chỉ public IP*) hay không. Vì vậy, khi bạn khởi chạy một instance vào subnet đã bật thuộc tính này, một địa chỉ public IP được gán cho network interface chính được tạo cho instance. Địa chỉ public IP được ánh xạ tới địa chỉ private IP chính thông qua network address translation (NAT).

> **Lưu ý**
>
> AWS tính phí mọi địa chỉ public IPv4, bao gồm địa chỉ public IPv4 gắn với các instance đang chạy và địa chỉ Elastic IP. Để biết thêm thông tin, xem tab **Public IPv4 Address** trên [trang giá Amazon VPC](https://aws.amazon.com/vpc/pricing/).

Bạn có thể kiểm soát việc instance có nhận địa chỉ public IP hay không bằng các cách sau:

- Sửa thuộc tính đánh địa chỉ public IP của subnet. Để biết thêm thông tin, xem [Modify the IP addressing attributes of your subnet](../06%20-%20Subnets/06-03-subnet-public-ip.md).
- Bật hoặc tắt tính năng đánh địa chỉ public IP trong lúc khởi chạy instance; thiết lập này ghi đè thuộc tính đánh địa chỉ public IP của subnet.
- Bạn có thể bỏ gán địa chỉ public IP khỏi instance sau khi khởi chạy bằng cách quản lý các địa chỉ IP gắn với network interface. Để biết thêm thông tin, xem [Manage IP addresses](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/using-eni.html#managing-network-interface-ip-addresses) trong *Amazon EC2 User Guide*.

Địa chỉ public IP được gán từ pool địa chỉ public IP của Amazon; nó không gắn với tài khoản của bạn. Khi địa chỉ public IP bị hủy liên kết khỏi instance, nó được trả lại pool và bạn không còn dùng được nữa. Trong một số trường hợp, AWS giải phóng địa chỉ public IP khỏi instance của bạn hoặc gán cho nó một địa chỉ mới. Để biết thêm thông tin, xem [Public IP addresses](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/using-instance-addressing.html#concepts-public-addresses) trong *Amazon EC2 User Guide*.

Nếu bạn cần một địa chỉ public IP lâu dài, được cấp phát cho tài khoản của mình và có thể gán vào hoặc gỡ khỏi instance khi cần, hãy dùng địa chỉ Elastic IP. Để biết thêm thông tin, xem [Associate Elastic IP addresses with resources in your VPC](../07%20-%20Connect%20your%20VPC/07-04-00-vpc-eips.md).

Nếu VPC của bạn được bật hỗ trợ DNS hostname, mỗi instance nhận địa chỉ public IP hoặc địa chỉ Elastic IP cũng được cấp một public DNS hostname. AWS phân giải public DNS hostname thành địa chỉ public IP của instance khi truy vấn từ bên ngoài mạng của instance, và thành địa chỉ private IP của instance khi truy vấn từ bên trong mạng của instance. Để biết thêm thông tin, xem [DNS attributes for your VPC](../05%20-%20Virtual%20private%20clouds/05-08-00-vpc-dns.md).

Nếu bạn đang dùng Amazon VPC IP Address Manager (IPAM), bạn có thể lấy từ AWS một block địa chỉ public IPv4 liền kề và dùng nó để cấp phát các địa chỉ Elastic IP tuần tự cho tài nguyên AWS. Dùng các block địa chỉ IPv4 liền kề có thể giảm đáng kể công sức quản lý các danh sách kiểm soát truy cập bảo mật, đồng thời đơn giản hóa việc cấp phát và theo dõi địa chỉ IP cho các doanh nghiệp đang mở rộng trên AWS. Để biết thêm thông tin, xem [Allocate sequential Elastic IP addresses from an IPAM pool](https://docs.aws.amazon.com/vpc/latest/ipam/tutorials-eip-pool.html) trong *Amazon VPC IPAM User Guide*.

**💡 Giải thích thêm**

- **Public IP tự gán** là đồ mượn từ pool của Amazon: gỡ ra là mất, và có thể bị đổi. **Elastic IP** được cấp cho tài khoản của bạn nên giữ được lâu dài.
- Thiết lập lúc khởi chạy instance **thắng** thuộc tính của subnet.

---

<a id="vpc-ipv6-addresses"></a>

## 3. Địa chỉ IPv6

**📘 Theo docs AWS**

Khi internet tiếp tục phát triển, nhu cầu về địa chỉ IP cũng tăng theo. Định dạng địa chỉ IP phổ biến nhất là IPv4. Định dạng mới là IPv6, cung cấp không gian địa chỉ lớn hơn IPv4. IPv6 giải quyết vấn đề cạn kiệt địa chỉ IPv4 và cho phép bạn kết nối nhiều thiết bị hơn với internet. Quá trình chuyển đổi diễn ra dần dần, nhưng khi IPv6 được áp dụng nhiều hơn, bạn có thể đơn giản hóa mạng và tận dụng các khả năng nâng cao của IPv6 để có kết nối, hiệu năng và bảo mật tốt hơn.

Nhiều dịch vụ AWS, chẳng hạn Amazon EC2, Amazon S3 và Amazon CloudFront, có hỗ trợ dual-stack (IPv4 và IPv6) hoặc IPv6-only, cho phép gán địa chỉ IPv6 cho tài nguyên và truy cập chúng qua giao thức IPv6. Điều này đơn giản hóa việc cấu hình và quản lý mạng cho những khách hàng áp dụng IPv6.

Các dịch vụ khác hỗ trợ dual-stack và IPv6-only ở mức hạn chế hoặc một phần.

Để biết thêm về các dịch vụ hỗ trợ IPv6, xem [AWS services that support IPv6](04-07-aws-ipv6-support.md).

Lưu ý rằng một số địa chỉ IPv6 được Internet Engineering Task Force dành riêng. Để biết thêm về các dải địa chỉ IPv6 dành riêng, xem [IANA IPv6 Special-Purpose Address Registry](http://www.iana.org/assignments/iana-ipv6-special-registry/iana-ipv6-special-registry.xhtml) và [RFC4291](https://tools.ietf.org/html/rfc4291).

> **Lưu ý**
>
> AWS có cả địa chỉ IPv6 public và private. AWS định nghĩa địa chỉ public IP là những địa chỉ được quảng bá ra internet từ AWS, còn địa chỉ private IP là những địa chỉ không được và không thể được quảng bá ra internet từ AWS.

<a id="vpc-ipv6-addresses-public"></a>

### 3.1. Địa chỉ public IPv6

Địa chỉ IPv6 do Amazon cung cấp luôn được quảng bá trên internet. Chúng là duy nhất trên toàn cầu, nên truy cập được qua internet. Bạn có thể kiểm soát việc các tài nguyên như EC2 instance có truy cập được bằng địa chỉ IPv6 hay không bằng cách kiểm soát định tuyến cho subnet, hoặc dùng security group và network ACL.

Sau đây là một số cách chuẩn bị để dùng địa chỉ public IPv6 cho workload của bạn:

- Tạo một IPAM bằng Amazon VPC IP Address Manager và cấp phát (provision) một dải địa chỉ public IPv6 thuộc sở hữu của Amazon vào một IPAM address pool. Để biết thêm thông tin, xem [Create IPv6 pools](https://docs.aws.amazon.com/vpc/latest/ipam/intro-create-ipv6-pools.html) trong *Amazon VPC IPAM User Guide*.
- Nếu bạn có IPAM và sở hữu một dải địa chỉ public IPv6, hãy mang một phần hoặc toàn bộ dải đó vào IPAM rồi cấp phát vào một IPAM address pool. Để biết thêm thông tin, xem [Tutorial: Bring your IP addresses to IPAM](https://docs.aws.amazon.com/vpc/latest/ipam/tutorials-byoip-ipam.html) trong *Amazon VPC IPAM User Guide*.
- Nếu bạn không có IPAM nhưng sở hữu một dải địa chỉ public IPv6, hãy mang một phần hoặc toàn bộ dải đó lên AWS. Để biết thêm thông tin, xem [Bring your own IP addresses (BYOIP) to Amazon EC2](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/ec2-byoip.html) trong *Amazon EC2 User Guide*.

Khi đã sẵn sàng dùng địa chỉ public IPv6, bạn có thể gán chúng cho instance (xem [IPv6 addresses](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/working-with-ipv6-addresses.html) trong *Amazon EC2 User Guide*), cấp phát một public IPv6 CIDR block cho VPC (xem [Add or remove a CIDR block from your VPC](../05%20-%20Virtual%20private%20clouds/05-06-add-ipv4-cidr.md)) và liên kết IPv6 CIDR block đó với các subnet (xem [Modify the IP addressing attributes of your subnet](../06%20-%20Subnets/06-03-subnet-public-ip.md)).

<a id="vpc-ipv6-addresses-private"></a>

### 3.2. Địa chỉ private IPv6

Địa chỉ private IPv6 là các địa chỉ IPv6 không được quảng bá và không thể được quảng bá trên internet từ AWS.

Bạn có thể dùng địa chỉ private IPv6 nếu muốn các mạng riêng của mình hỗ trợ IPv6 và không có ý định định tuyến traffic từ các địa chỉ này ra internet. Nếu bạn muốn kết nối ra internet từ một tài nguyên có địa chỉ private IPv6 thì vẫn được, nhưng phải định tuyến traffic qua một tài nguyên có địa chỉ public IPv6 trong một subnet khác.

Có hai loại địa chỉ private IPv6:

- **Dải IPv6 ULA**: các địa chỉ IPv6 theo định nghĩa trong [RFC4193](https://datatracker.ietf.org/doc/html/rfc4193). Các dải này luôn bắt đầu bằng "fc" hoặc "fd" nên rất dễ nhận ra. Không gian IPv6 ULA hợp lệ là bất kỳ dải nào thuộc fd00::/8 mà không chồng lấn với dải fd00::/16 do Amazon dành riêng.
- **Dải IPv6 GUA**: các địa chỉ IPv6 theo định nghĩa trong [RFC3587](https://datatracker.ietf.org/doc/html/rfc3587). Tùy chọn dùng dải IPv6 GUA làm địa chỉ private IPv6 bị tắt theo mặc định và phải được bật trước khi dùng. Để biết thêm thông tin, xem [Enable provisioning private IPv6 GUA CIDRs](https://docs.aws.amazon.com/vpc/latest/ipam/enable-prov-ipv6-gua.html) trong *Amazon VPC IPAM User Guide*.

Lưu ý các điểm sau:

- Địa chỉ private IPv6 chỉ có thông qua [Amazon VPC IP Address Manager (IPAM)](https://docs.aws.amazon.com/vpc/latest/ipam/what-it-is-ipam.html). IPAM phát hiện các tài nguyên có địa chỉ IPv6 ULA và GUA, và giám sát các pool để tìm không gian địa chỉ IPv6 ULA và GUA bị chồng lấn.
- Khi dùng dải private IPv6 GUA, AWS yêu cầu bạn dùng dải IPv6 GUA do bạn sở hữu.
- Địa chỉ private IPv6 không được và không thể được AWS quảng bá trên internet. AWS không cho phép đi thẳng ra internet công cộng từ một dải private IPv6, kể cả khi VPC có internet gateway hoặc egress-only internet gateway. Địa chỉ private IPv6 bị tự động loại bỏ (drop) tại rìa internet gateway, đảm bảo chúng không được định tuyến công khai.
- AWS dành riêng 4 địa chỉ private IPv6 đầu tiên và địa chỉ cuối cùng của subnet.
- Các dải hợp lệ cho private IPv6 ULA là từ /9 đến /60, bắt đầu với fd80::/9.
- Nếu bạn có một dải private IPv6 GUA được cấp phát cho VPC, bạn không thể dùng không gian public IPv6 GUA chồng lấn với không gian private IPv6 GUA đó trong cùng VPC.
- Có hỗ trợ giao tiếp giữa các tài nguyên có dải địa chỉ private IPv6 ULA và GUA (chẳng hạn qua Direct Connect, VPC peering, transit gateway hoặc kết nối VPN).
- Bạn có thể dùng địa chỉ private IPv6 với các [VPC subnet](../06%20-%20Subnets/06-00-configure-subnets.md#subnet-ip-address-range), [elastic load balancer](https://docs.aws.amazon.com/elasticloadbalancing/latest/userguide/load-balancer-getting-started.html) và [AWS Global Accelerator endpoint](https://docs.aws.amazon.com/global-accelerator/latest/dg/about-endpoints.html) loại IPv6-only và dual-stack.
- Địa chỉ private IPv6 không bị tính phí.

Sau đây là một số cách chuẩn bị để dùng địa chỉ private IPv6 cho workload của bạn:

- Tạo một IPAM bằng Amazon VPC IP Address Manager và cấp phát một dải private IPv6 *ULA* vào một IPAM address pool. Để biết thêm thông tin, xem [Create IPv6 pools](https://docs.aws.amazon.com/vpc/latest/ipam/intro-create-ipv6-pools.html) trong *Amazon VPC IPAM User Guide*.
- Tạo một IPAM bằng Amazon VPC IP Address Manager và cấp phát một dải private IPv6 *GUA* vào một IPAM address pool. Tùy chọn dùng dải IPv6 GUA làm địa chỉ private IPv6 bị tắt theo mặc định và phải được bật trên IPAM trước khi dùng. Để biết thêm thông tin, xem [Enable provisioning private IPv6 GUA CIDRs](https://docs.aws.amazon.com/vpc/latest/ipam/enable-prov-ipv6-gua.html) trong *Amazon VPC IPAM User Guide*.

Khi đã sẵn sàng dùng địa chỉ private IPv6, bạn có thể cấp phát một private IPv6 CIDR block từ IPAM pool cho VPC (xem [Add or remove a CIDR block from your VPC](../05%20-%20Virtual%20private%20clouds/05-06-add-ipv4-cidr.md)) và liên kết IPv6 CIDR block đó với các subnet (xem [Modify the IP addressing attributes of your subnet](../06%20-%20Subnets/06-03-subnet-public-ip.md)).

**💡 Giải thích thêm**

| | Public IPv6 | Private IPv6 |
| --- | --- | --- |
| Quảng bá ra internet | Có | Không bao giờ |
| Đi thẳng ra internet qua gateway | Được | Không, bị drop ở internet gateway |
| Cần IPAM | Không bắt buộc | Bắt buộc |

- **ULA** nhận ra ngay nhờ bắt đầu bằng `fc`/`fd`. **GUA** dùng làm private thì phải do bạn sở hữu và phải bật tùy chọn trước.

---

<a id="vpc-using-own-ip-address"></a>

## 4. Dùng địa chỉ IP của riêng bạn

**📘 Theo docs AWS**

Bạn có thể mang một phần hoặc toàn bộ dải địa chỉ public IPv4 hoặc dải địa chỉ IPv6 của mình vào tài khoản AWS. Bạn vẫn sở hữu dải địa chỉ, nhưng theo mặc định AWS quảng bá nó trên internet. Sau khi bạn mang dải địa chỉ lên AWS, nó xuất hiện trong tài khoản dưới dạng một address pool. Bạn có thể tạo địa chỉ Elastic IP từ IPv4 address pool, và có thể liên kết một IPv6 CIDR block từ IPv6 address pool với VPC.

Để biết thêm thông tin, xem [Bring your own IP addresses (BYOIP)](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/ec2-byoip.html) trong *Amazon EC2 User Guide*.

---

<a id="vpc-using-ipam"></a>

## 5. Dùng Amazon VPC IP Address Manager

**📘 Theo docs AWS**

Amazon VPC IP Address Manager (IPAM) là một tính năng của VPC giúp bạn dễ dàng lập kế hoạch, theo dõi và giám sát địa chỉ IP cho các workload AWS. Bạn có thể dùng IPAM để cấp phát IP address CIDR cho các VPC theo các quy tắc nghiệp vụ cụ thể.

Để biết thêm thông tin, xem [What is IPAM?](https://docs.aws.amazon.com/vpc/latest/ipam/what-it-is-ipam.html) trong *Amazon VPC IPAM User Guide*.

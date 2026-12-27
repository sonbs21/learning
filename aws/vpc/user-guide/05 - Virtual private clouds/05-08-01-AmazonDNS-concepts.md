# Understanding Amazon DNS

> Nguồn: **Amazon VPC User Guide — Understanding Amazon DNS**
> <https://docs.aws.amazon.com/vpc/latest/userguide/AmazonDNS-concepts.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Amazon DNS server](#1-amazon-dns-server)
2. [Quy tắc và các điểm cần cân nhắc](#2-quy-tắc-và-các-điểm-cần-cân-nhắc)
3. [DNS hostname cho EC2 instance](#3-dns-hostname-cho-ec2-instance)
4. [Các thuộc tính DNS của VPC](#4-các-thuộc-tính-dns-của-vpc)
5. [Quota DNS](#5-quota-dns)
6. [Private hosted zone](#6-private-hosted-zone)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Là một kiến trúc sư hay quản trị viên AWS, một trong những thành phần mạng nền tảng bạn sẽ gặp là Amazon DNS server, còn gọi là Route 53 Resolver. Dịch vụ DNS resolver này được tích hợp sẵn trong mỗi Availability Zone của AWS Region, mang lại giải pháp phân giải tên miền đáng tin cậy và có khả năng mở rộng trong Virtual Private Cloud (VPC). Trong phần này, bạn sẽ tìm hiểu về địa chỉ IP của Amazon DNS server, các private DNS hostname mà nó phân giải được, và các quy tắc chi phối việc sử dụng nó.

---

<a id="AmazonDNS"></a>

## 1. Amazon DNS server

**📘 Theo docs AWS**

Route 53 Resolver (còn gọi là "Amazon DNS server" hay "AmazonProvidedDNS") là một dịch vụ DNS Resolver được tích hợp sẵn trong mỗi Availability Zone của một AWS Region. Route 53 Resolver nằm ở `169.254.169.253` (IPv4), `fd00:ec2::253` (IPv6), và ở địa chỉ đầu của dải private IPv4 CIDR chính cấp cho VPC cộng hai. Ví dụ, nếu bạn có một VPC với IPv4 CIDR `10.0.0.0/16` và IPv6 CIDR `2001:db8::/32`, bạn có thể truy cập Route 53 Resolver ở `169.254.169.253` (IPv4), `fd00:ec2::253` (IPv6) hoặc `10.0.0.2` (IPv4). Các tài nguyên trong VPC dùng một [địa chỉ link local](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/using-instance-addressing.html#link-local-addresses) cho các truy vấn DNS. Các truy vấn này được chuyển tới Route 53 Resolver một cách riêng tư và không nhìn thấy được trên mạng. Trong subnet IPv6-only, địa chỉ link-local IPv4 (169.254.169.253) vẫn truy cập được, miễn là "AmazonProvidedDNS" là name server trong DHCP option set.

Khi bạn khởi chạy một instance vào VPC, AWS cấp cho instance một private DNS hostname. AWS cũng cấp một public DNS hostname nếu instance được cấu hình với địa chỉ public IPv4 và các thuộc tính DNS của VPC được bật.

Định dạng của private DNS hostname phụ thuộc vào cách bạn cấu hình EC2 instance khi khởi chạy. Để biết thêm về các loại private DNS hostname, xem [Amazon EC2 instance hostname types](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/ec2-instance-naming.html) trong *Amazon EC2 User Guide*.

Amazon DNS server trong VPC được dùng để phân giải các tên miền DNS bạn chỉ định trong một private hosted zone của Route 53. Để biết thêm về private hosted zone, xem [Working with private hosted zones](https://docs.aws.amazon.com/Route53/latest/DeveloperGuide/hosted-zones-private.html) trong *Amazon Route 53 Developer Guide*.

**💡 Giải thích thêm**

- Quy tắc nhớ: DNS server của VPC = **địa chỉ đầu của CIDR chính + 2**. VPC `10.0.0.0/16` → `10.0.0.2`.

---

<a id="amazon-dns-rules"></a>

## 2. Quy tắc và các điểm cần cân nhắc

**📘 Theo docs AWS**

Khi dùng Amazon DNS server, các quy tắc và điểm cần cân nhắc sau được áp dụng.

- Bạn không thể lọc traffic đến hoặc đi từ Amazon DNS server bằng network ACL hay security group.
- Các dịch vụ dùng framework Hadoop, chẳng hạn Amazon EMR, yêu cầu instance phân giải được fully qualified domain name (FQDN) của chính mình. Trong trường hợp đó, việc phân giải DNS có thể thất bại nếu tùy chọn `domain-name-servers` được đặt giá trị tùy chỉnh. Để đảm bảo phân giải DNS đúng, hãy cân nhắc thêm một conditional forwarder trên DNS server của bạn để chuyển tiếp các truy vấn cho tên miền `region-name.compute.internal` tới Amazon DNS server. Để biết thêm thông tin, xem [Setting up a VPC to host clusters](https://docs.aws.amazon.com/emr/latest/ManagementGuide/emr-vpc-host-job-flows.html) trong *Amazon EMR Management Guide*.
- Amazon Route 53 Resolver chỉ hỗ trợ truy vấn DNS đệ quy (recursive).

---

<a id="vpc-dns-hostnames"></a>

## 3. DNS hostname cho EC2 instance

**📘 Theo docs AWS**

Khi khởi chạy, instance luôn nhận một địa chỉ private IPv4 và một private DNS hostname tương ứng với địa chỉ private IPv4 đó. Nếu instance có địa chỉ public IPv4, các thuộc tính DNS của VPC quyết định nó có nhận public DNS hostname tương ứng với địa chỉ public IPv4 hay không. Để biết thêm thông tin, xem [Các thuộc tính DNS của VPC](#vpc-dns-support).

Khi DNS server do Amazon cung cấp được bật, DNS hostname được phân giải như sau.

**Tên DNS private IPv4**

Private IPv4 DNS hostname của một instance phân giải ra địa chỉ private IPv4 của nó. Bạn có thể dùng private IPv4 DNS hostname để giao tiếp giữa các instance trong cùng VPC hoặc trong các VPC được kết nối. Để biết thêm thông tin, xem [Private IPv4 addresses](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/using-instance-addressing.html#concepts-private-addresses) trong *Amazon EC2 User Guide*.

**Tên DNS public IPv4**

Public IPv4 DNS hostname của một instance phân giải ra địa chỉ public IPv4 của nó (khi ở ngoài mạng của instance) hoặc địa chỉ private IPv4 của nó (khi ở trong mạng của instance). Để biết thêm thông tin, xem [Public IPv4 addresses](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/using-instance-addressing.html#concepts-public-addresses) trong *Amazon EC2 User Guide*.

Để phân giải tên DNS public IPv4 thành địa chỉ private IPv4 qua một VPC peering connection, bạn phải bật phân giải DNS cho peering connection đó. Để biết thêm thông tin, xem [Enable DNS resolution for a VPC peering connection](https://docs.aws.amazon.com/vpc/latest/peering/vpc-peering-dns.html).

**Tên DNS private resource**

Tên DNS dựa trên RBN, có thể phân giải ra các DNS record A và AAAA được chọn cho instance này. DNS hostname này hiển thị trong chi tiết instance với các instance ở subnet dual-stack và IPv6-only. Để biết thêm về RBN, xem [EC2 instance hostname types](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/ec2-instance-naming.html) trong *Amazon EC2 User Guide*.

---

<a id="vpc-dns-support"></a>

## 4. Các thuộc tính DNS của VPC

**📘 Theo docs AWS**

Các thuộc tính VPC sau quyết định hỗ trợ DNS dành cho VPC. Nếu cả hai thuộc tính đều được bật, một instance khởi chạy vào VPC nhận public DNS hostname nếu nó được gán địa chỉ public IPv4 hoặc địa chỉ Elastic IP lúc tạo. Nếu bạn bật cả hai thuộc tính cho một VPC trước đó chưa bật cả hai, các instance đã khởi chạy sẵn trong VPC đó nhận public DNS hostname nếu chúng có địa chỉ public IPv4 hoặc địa chỉ Elastic IP.

Để kiểm tra các thuộc tính này có được bật cho VPC hay không, xem [View and update DNS attributes for your VPC](05-08-03-vpc-dns-updating.md).

| Thuộc tính | Mô tả |
| --- | --- |
| enableDnsHostnames | Quyết định VPC có hỗ trợ gán public DNS hostname cho các instance có địa chỉ public IP hay không.<br />Mặc định của thuộc tính này là `false`, trừ khi VPC là default VPC. Xem **Quy tắc và các điểm cần cân nhắc** cho thuộc tính này ở dưới. |
| enableDnsSupport | Quyết định VPC có hỗ trợ phân giải DNS qua DNS server do Amazon cung cấp hay không.<br />Nếu thuộc tính này là `true`, các truy vấn tới DNS server do Amazon cung cấp sẽ thành công. Để biết thêm thông tin, xem [Amazon DNS server](#AmazonDNS).<br />Mặc định của thuộc tính này là `true`. Xem **Quy tắc và các điểm cần cân nhắc** cho thuộc tính này ở dưới. |

**Quy tắc và các điểm cần cân nhắc**

- Nếu cả hai thuộc tính là `true`, điều sau xảy ra:
  - Các instance có địa chỉ public IP nhận public DNS hostname tương ứng.
  - Route 53 Resolver server phân giải được các private DNS hostname do Amazon cung cấp.
- Nếu ít nhất một trong hai thuộc tính là `false`, điều sau xảy ra:
  - Các instance có địa chỉ public IP không nhận public DNS hostname tương ứng.
  - Route 53 Resolver không phân giải được các private DNS hostname do Amazon cung cấp.
  - Các instance nhận private DNS hostname tùy chỉnh nếu có tên miền tùy chỉnh trong [DHCP options set](05-07-00-VPC_DHCP_Options.md). Nếu bạn không dùng Route 53 Resolver server, các domain name server tùy chỉnh của bạn phải phân giải hostname cho phù hợp.
- Nếu bạn dùng tên miền DNS tùy chỉnh định nghĩa trong một private hosted zone của Amazon Route 53, hoặc dùng private DNS với interface VPC endpoint (AWS PrivateLink), bạn phải đặt cả hai thuộc tính `enableDnsHostnames` và `enableDnsSupport` thành `true`.
- Route 53 Resolver có thể phân giải private DNS hostname thành địa chỉ private IPv4 cho mọi không gian địa chỉ, kể cả khi dải địa chỉ IPv4 của VPC nằm ngoài các dải địa chỉ private IPv4 quy định trong [RFC 1918](https://tools.ietf.org/html/rfc1918). Tuy nhiên, nếu bạn tạo VPC trước tháng 10 năm 2016, Route 53 Resolver không phân giải private DNS hostname nếu dải địa chỉ IPv4 của VPC nằm ngoài các dải này. Để bật hỗ trợ cho trường hợp này, hãy liên hệ [Support](https://aws.amazon.com/contact-us/).

**💡 Giải thích thêm**

- **enableDnsSupport** trả lời "VPC có dùng được DNS server của Amazon không". **enableDnsHostnames** trả lời "instance có public IP có được đặt tên DNS public không".
- Với VPC bạn tự tạo, `enableDnsHostnames` mặc định là `false`, nên instance có public IP mà không thấy public DNS hostname thường là do thuộc tính này.

---

<a id="vpc-dns-limits"></a>

## 5. Quota DNS

**📘 Theo docs AWS**

Có giới hạn 1024 gói tin mỗi giây (PPS) đối với các dịch vụ dùng địa chỉ [link-local](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/using-instance-addressing.html#link-local-addresses). Giới hạn này tính gộp các truy vấn DNS tới Route 53 Resolver, các request tới [Instance Metadata Service (IMDS)](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/instancedata-data-retrieval.html), các request [Amazon Time Service Network Time Protocol (NTP)](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/set-time.html), và các request [Windows Licensing Service (với các instance dựa trên Microsoft Windows)](https://aws.amazon.com/windows/resources/licensing/). Không thể tăng quota này.

Số truy vấn DNS mỗi giây mà Route 53 Resolver hỗ trợ thay đổi tùy loại truy vấn, kích thước phản hồi và giao thức sử dụng. Để biết thêm thông tin và các khuyến nghị cho một kiến trúc DNS có khả năng mở rộng, xem Technical Guide [AWS Hybrid DNS with Active Directory](https://d1.awsstatic.com/whitepapers/aws-hybrid-dns-with-active-directory.pdf).

Nếu bạn chạm quota, Route 53 Resolver từ chối traffic. Một số nguyên nhân chạm quota có thể là vấn đề DNS throttling, hoặc các truy vấn instance metadata dùng network interface của Route 53 Resolver. Để biết cách giải quyết các vấn đề VPC DNS throttling, xem [How can I determine whether my DNS queries to the Amazon provided DNS server are failing due to VPC DNS throttling](https://repost.aws/knowledge-center/vpc-find-cause-of-failed-dns-queries). Để biết về việc lấy instance metadata, xem [Retrieve instance metadata](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/instancedata-data-retrieval.html) trong *Amazon EC2 User Guide*.

---

<a id="vpc-private-hosted-zones"></a>

## 6. Private hosted zone

**📘 Theo docs AWS**

Để truy cập các tài nguyên trong VPC bằng tên miền DNS tùy chỉnh, chẳng hạn `example.com`, thay vì dùng địa chỉ private IPv4 hoặc private DNS hostname do AWS cung cấp, bạn có thể tạo một private hosted zone trong Route 53. Private hosted zone là một nơi chứa thông tin về cách bạn muốn định tuyến traffic cho một tên miền và các tên miền con của nó bên trong một hoặc nhiều VPC, mà không để lộ tài nguyên ra internet. Sau đó, bạn có thể tạo các Route 53 resource record set, quyết định cách Route 53 trả lời truy vấn cho tên miền và các tên miền con. Ví dụ, nếu muốn các request từ trình duyệt tới example.com được định tuyến tới một web server trong VPC, bạn tạo một A record trong private hosted zone và chỉ định địa chỉ IP của web server đó. Để biết thêm về việc tạo private hosted zone, xem [Working with private hosted zones](https://docs.aws.amazon.com/Route53/latest/DeveloperGuide/hosted-zones-private.html) trong *Amazon Route 53 Developer Guide*.

Để truy cập tài nguyên bằng tên miền DNS tùy chỉnh, bạn phải kết nối tới một instance bên trong VPC. Từ instance đó, bạn có thể kiểm tra tài nguyên trong private hosted zone có truy cập được bằng tên DNS tùy chỉnh hay không bằng lệnh `ping`; ví dụ `ping mywebserver.example.com`. (Bạn phải đảm bảo các quy tắc security group của instance cho phép inbound ICMP traffic thì lệnh `ping` mới hoạt động.)

Private hosted zone không hỗ trợ quan hệ bắc cầu (transitive) ra ngoài VPC; ví dụ, bạn không thể truy cập tài nguyên bằng tên private DNS tùy chỉnh từ đầu bên kia của kết nối VPN.

> **Quan trọng**
>
> Nếu bạn dùng tên miền DNS tùy chỉnh định nghĩa trong một private hosted zone của Amazon Route 53, bạn phải đặt cả hai thuộc tính `enableDnsHostnames` và `enableDnsSupport` thành `true`.

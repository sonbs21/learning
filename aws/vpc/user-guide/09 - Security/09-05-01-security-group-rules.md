# Security group rules

> Nguồn: **Amazon VPC User Guide — Security group rules**
> <https://docs.aws.amazon.com/vpc/latest/userguide/security-group-rules.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Kiến thức cơ bản về quy tắc security group](#1-kiến-thức-cơ-bản-về-quy-tắc-security-group)
2. [Các thành phần của quy tắc security group](#2-các-thành-phần-của-quy-tắc-security-group)
3. [Tham chiếu security group](#3-tham-chiếu-security-group)
4. [Kích thước security group](#4-kích-thước-security-group)
5. [Số quy tắc tối đa (MaxRules)](#5-số-quy-tắc-tối-đa-maxrules)
6. [Quy tắc security group cũ (stale)](#6-quy-tắc-security-group-cũ-stale)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Các quy tắc của security group kiểm soát inbound traffic được phép tới các tài nguyên liên kết với security group. Các quy tắc cũng kiểm soát outbound traffic được phép rời các tài nguyên đó.

Bạn có thể thêm hoặc gỡ quy tắc của security group (còn gọi là *authorize* hoặc *revoke* quyền truy cập inbound hoặc outbound). Một quy tắc áp dụng cho inbound traffic (ingress) hoặc outbound traffic (egress). Bạn có thể cấp quyền truy cập cho một nguồn hoặc đích cụ thể.

---

<a id="security-group-rule-characteristics"></a>

## 1. Kiến thức cơ bản về quy tắc security group

**📘 Theo docs AWS**

Sau đây là các đặc điểm của quy tắc security group:

- Bạn có thể chỉ định quy tắc allow, nhưng không thể chỉ định quy tắc deny.
- Khi bạn mới tạo security group, nó không có quy tắc inbound nào. Do đó, không có inbound traffic nào được phép cho tới khi bạn thêm quy tắc inbound vào security group.
- Khi bạn mới tạo security group, nó có một quy tắc outbound cho phép mọi outbound traffic từ tài nguyên. Bạn có thể gỡ quy tắc này và thêm các quy tắc outbound chỉ cho phép outbound traffic cụ thể. Nếu security group không có quy tắc outbound nào, không có outbound traffic nào được phép.
- Khi bạn liên kết nhiều security group với một tài nguyên, các quy tắc của từng security group được gộp lại thành một tập quy tắc duy nhất, dùng để quyết định có cho phép truy cập hay không.
- Khi bạn thêm, cập nhật hoặc gỡ quy tắc, các thay đổi tự động áp dụng cho mọi tài nguyên liên kết với security group. Để xem hướng dẫn, xem [Configure security group rules](09-05-04-working-with-security-group-rules.md).
- Tác dụng của một số thay đổi quy tắc có thể phụ thuộc vào cách traffic được theo dõi. Để biết thêm thông tin, xem [Connection tracking](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/security-group-connection-tracking.html) trong *Amazon EC2 User Guide*.
- Khi bạn tạo một quy tắc security group, AWS gán cho quy tắc một ID duy nhất. Bạn có thể dùng ID của quy tắc khi dùng API hoặc CLI để sửa hoặc xóa quy tắc đó.

**Giới hạn**

Security group không thể chặn các DNS request tới hoặc từ Route 53 Resolver, đôi khi được gọi là 'VPC\+2 IP address' (xem [Amazon Route 53 Resolver](https://docs.aws.amazon.com/Route53/latest/DeveloperGuide/resolver.html) trong *Amazon Route 53 Developer Guide*), hoặc là [AmazonProvidedDNS](../05%20-%20Virtual%20private%20clouds/05-07-02-DHCPOptionSet.md). Để lọc các DNS request qua Route 53 Resolver, dùng [Route 53 Resolver DNS Firewall](https://docs.aws.amazon.com/Route53/latest/DeveloperGuide/resolver-dns-firewall.html).

---

<a id="security-group-rule-components"></a>

## 2. Các thành phần của quy tắc security group

**📘 Theo docs AWS**

Sau đây là các thành phần của quy tắc security group inbound và outbound:

- **Protocol**: Giao thức được cho phép. Các giao thức phổ biến nhất là 6 (TCP), 17 (UDP) và 1 (ICMP).
- **Port range**: Với TCP, UDP hoặc giao thức tùy chỉnh, dải cổng được cho phép. Bạn có thể chỉ định một số cổng (ví dụ `22`), hoặc một dải số cổng (ví dụ `7000-8000`).
- **ICMP type và code**: Với ICMP, ICMP type và code. Ví dụ, dùng type 8 cho ICMP Echo Request hoặc type 128 cho ICMPv6 Echo Request. Để biết thêm thông tin, xem [Rules for ping/ICMP](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/security-group-rules-reference.html#sg-rules-ping) trong *Amazon EC2 User Guide*.
- **Source hoặc destination**: Nguồn (quy tắc inbound) hoặc đích (quy tắc outbound) của traffic được cho phép. Chỉ định một trong các mục sau:
  - Một địa chỉ IPv4. Bạn phải dùng prefix length `/32`. Ví dụ, `203.0.113.1/32`.
  - Một địa chỉ IPv6. Bạn phải dùng prefix length `/128`. Ví dụ, `2001:db8:1234:1a00::123/128`.
  - Một dải địa chỉ IPv4, theo ký pháp CIDR block. Ví dụ, `203.0.113.0/24`.
  - Một dải địa chỉ IPv6, theo ký pháp CIDR block. Ví dụ, `2001:db8:1234:1a00::/64`.
  - ID của một prefix list. Ví dụ, `pl-1234abc1234abc123`. Để biết thêm thông tin, xem [Managed prefix lists](../04%20-%20IP%20addressing/04-04-00-managed-prefix-lists.md).
  - ID của một security group. Ví dụ, `sg-1234567890abcdef0`. Để biết thêm thông tin, xem [Tham chiếu security group](#security-group-referencing).
- **(Tùy chọn) Description**: Bạn có thể thêm mô tả cho quy tắc, giúp nhận ra nó về sau. Mô tả có thể dài tối đa 255 ký tự. Các ký tự được phép là a-z, A-Z, 0-9, dấu cách, và .\_-:/()\#,@[]\+=;{}\!$\*.

Để xem ví dụ, xem [Security group rules for different use cases](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/security-group-rules-reference.html) trong *Amazon EC2 User Guide*.

---

<a id="security-group-referencing"></a>

## 3. Tham chiếu security group

**📘 Theo docs AWS**

Khi bạn chỉ định một security group làm nguồn hoặc đích của quy tắc, quy tắc ảnh hưởng tới mọi instance liên kết với các security group đó. Các instance có thể giao tiếp theo chiều đã chỉ định, bằng địa chỉ private IP của chúng, qua giao thức và cổng đã chỉ định.

Ví dụ, nội dung sau thể hiện một quy tắc inbound của security group tham chiếu security group sg-0abcdef1234567890. Quy tắc này cho phép inbound SSH traffic từ các instance liên kết với sg-0abcdef1234567890.

| Nguồn | Giao thức | Dải cổng |
| --- | --- | --- |
| *sg-0abcdef1234567890* | TCP | 22 |

Khi tham chiếu một security group trong quy tắc security group, lưu ý các điều sau:

- Bạn có thể tham chiếu một security group trong quy tắc inbound của security group khác nếu một trong các điều sau đúng:
  - Các security group liên kết với cùng một VPC.
  - Có peering connection giữa các VPC mà các security group liên kết.
  - Có transit gateway giữa các VPC mà các security group liên kết.
- Bạn có thể tham chiếu một security group trong quy tắc outbound nếu một trong các điều sau đúng:
  - Các security group liên kết với cùng một VPC.
  - Có peering connection giữa các VPC mà các security group liên kết.
- Không có quy tắc nào của security group được tham chiếu được thêm vào security group tham chiếu nó.
- Với quy tắc inbound, các EC2 instance liên kết với một security group có thể nhận inbound traffic từ các địa chỉ private IP của network interface thuộc những EC2 instance liên kết với security group được tham chiếu.
- Với quy tắc outbound, các EC2 instance liên kết với một security group có thể gửi outbound traffic tới các địa chỉ private IP của network interface thuộc những EC2 instance liên kết với security group được tham chiếu.
- AWS không kiểm tra quyền đối với các security group được tham chiếu trong các action sau: `AuthorizeSecurityGroupIngress`, `AuthorizeSecurityGroupEgress`, `RevokeSecurityGroupIngress` và `RevokeSecurityGroupEgress`. AWS chỉ kiểm tra security group có tồn tại hay không. Điều này dẫn tới các hệ quả sau:
  - Chỉ định security group được tham chiếu trong IAM policy cho các action này không có tác dụng.
  - Khi security group được tham chiếu thuộc sở hữu của tài khoản khác, tài khoản sở hữu không nhận CloudTrail event cho các action này.

**Giới hạn**

Nếu bạn cấu hình route để chuyển tiếp traffic giữa hai instance ở các subnet khác nhau qua một middlebox appliance, bạn phải đảm bảo security group của cả hai instance cho phép traffic đi giữa các instance. Security group của mỗi instance phải tham chiếu địa chỉ private IP của instance kia, hoặc dải CIDR của subnet chứa instance kia, làm nguồn. Nếu bạn tham chiếu security group của instance kia làm nguồn, điều này không cho phép traffic đi giữa các instance.

**Ví dụ**

Sơ đồ sau cho thấy một VPC có các subnet ở hai Availability Zone, một internet gateway và một Application Load Balancer. Mỗi Availability Zone có một public subnet cho web server và một private subnet cho database server. Có các security group riêng cho load balancer, web server và database server. Tạo các quy tắc security group sau để cho phép traffic.

- Thêm quy tắc vào security group của load balancer để cho phép HTTP và HTTPS traffic từ internet. Nguồn là 0.0.0.0/0.
- Thêm quy tắc vào security group của web server để chỉ cho phép HTTP và HTTPS traffic từ load balancer. Nguồn là security group của load balancer.
- Thêm quy tắc vào security group của database server để cho phép các database request từ web server. Nguồn là security group của web server.

![Kiến trúc có web server, db server, security group, internet gateway và load balancer.](https://docs.aws.amazon.com/vpc/latest/userguide/images/security-group-referencing.png)

**💡 Giải thích thêm**

- Tham chiếu security group = "cho phép mọi máy đang mang security group kia", không cần biết IP. Thêm hay bớt instance không phải sửa quy tắc.
- Khác biệt dễ sót: qua **transit gateway** chỉ tham chiếu được ở quy tắc **inbound**, không được ở outbound.

---

<a id="security-group-size"></a>

## 4. Kích thước security group

**📘 Theo docs AWS**

Loại nguồn hoặc đích quyết định mỗi quy tắc được tính thế nào vào số quy tắc tối đa bạn có thể có cho mỗi security group. Mức tối đa là giá trị MaxRules của security group, hoặc quota Inbound or outbound rules per security group nếu không đặt MaxRules.

- Quy tắc tham chiếu một CIDR block được tính là một quy tắc.
- Quy tắc tham chiếu một security group khác được tính là một quy tắc, bất kể kích thước của security group được tham chiếu.
- Quy tắc tham chiếu một customer-managed prefix list được tính bằng kích thước tối đa của prefix list. Ví dụ, nếu kích thước tối đa của prefix list là 20, một quy tắc tham chiếu prefix list này được tính là 20 quy tắc.
- Quy tắc tham chiếu một AWS-managed prefix list được tính bằng weight của prefix list. Ví dụ, nếu weight của prefix list là 10, một quy tắc tham chiếu prefix list này được tính là 10 quy tắc. Để biết thêm thông tin, xem [Available AWS-managed prefix lists](../04%20-%20IP%20addressing/04-04-02-working-with-aws-managed-prefix-lists.md#available-aws-managed-prefix-lists).

Cách tính prefix list áp dụng cho MaxRules giống như áp dụng cho quota. MaxRules áp dụng riêng cho các quy tắc IPv4 inbound, IPv4 outbound, IPv6 inbound và IPv6 outbound.

---

<a id="security-group-max-rules"></a>

## 5. Số quy tắc tối đa (MaxRules)

**📘 Theo docs AWS**

Mặc định, mọi security group trong tài khoản có cùng số quy tắc tối đa. Quota Inbound or outbound rules per security group (mặc định 60) đặt mức tối đa này. Với MaxRules, bạn có thể đặt mức tối đa khác cho từng security group, và liên kết các security group có giới hạn quy tắc khác nhau với cùng một network interface.

Dùng MaxRules để cho một security group nhiều quy tắc hơn khi workload cần. Bạn có thể giữ các security group khác nhỏ hơn. Không có MaxRules, bạn phải tăng quota ở cấp tài khoản, vốn áp dụng cho mọi security group trong tài khoản và có thể để lại các quy tắc không dùng tới ở một số security group. Với MaxRules, bạn đặt giới hạn quy tắc riêng cho từng security group.

Ví dụ, bạn có thể liên kết các security group sau với một network interface:

- Security group A có giá trị MaxRules là 150, cho tầng database.
- Security group B có giá trị MaxRules là 80, cho tầng ứng dụng.
- Security group C có giá trị MaxRules là 70, cho truy cập quản trị.

Tổng các giá trị MaxRules là 300, bằng giá trị mặc định của quota Security group rules per network interface.

MaxRules là tùy chọn. Nếu bạn không đặt MaxRules trên một security group, security group tiếp tục dùng quota Inbound or outbound rules per security group. Bạn không cần thay đổi gì.

<a id="security-group-max-rules-how"></a>

### 5.1. MaxRules hoạt động thế nào

MaxRules hoạt động theo các cách sau:

- MaxRules áp dụng riêng cho quy tắc IPv4 inbound, IPv4 outbound, IPv6 inbound và IPv6 outbound. Ví dụ, nếu bạn đặt MaxRules là 100, security group có thể có tối đa 100 quy tắc ở mỗi loại trong bốn loại đó.
- Giá trị MaxRules phải ít nhất là 1 và không thể lớn hơn quota Security group rules per network interface của bạn. Với security group đang có, giá trị phải lớn hơn hoặc bằng số quy tắc cao nhất trong bốn loại.
- Tổng các giá trị MaxRules của mọi security group liên kết với một network interface không được vượt quota Security group rules per network interface. Mặc định là 300, và bạn có thể yêu cầu tăng lên tối đa 1,000. Amazon VPC kiểm tra tổng này khi bạn liên kết security group với network interface và khi bạn thay đổi giá trị MaxRules.
- Quota Security groups per network interface không áp dụng cho network interface có ít nhất một security group có MaxRules. Network interface như vậy có thể có tối đa 16 security group, miễn là nằm trong quota Security group rules per network interface.
- Các quy tắc được tính vào MaxRules giống như cách tính vào quota. Ví dụ, một quy tắc tham chiếu customer-managed prefix list được tính bằng kích thước tối đa của prefix list.

<a id="security-group-max-rules-mixed"></a>

### 5.2. Security group có và không có MaxRules trên một network interface

Bạn có thể liên kết cả security group có MaxRules và security group không có MaxRules với cùng một network interface. Nhờ vậy, bạn có thể chuyển sang MaxRules từng security group một. Các security group không có MaxRules tiếp tục dùng quota Inbound or outbound rules per security group.

Khi một network interface có sự kết hợp này, mọi security group trên đó được tính bằng toàn bộ quota Inbound or outbound rules per security group (mặc định 60) vào quota Security group rules per network interface. Ngoài ra, không giá trị MaxRules nào được cao hơn quota Inbound or outbound rules per security group. Với các quota mặc định, điều này cho phép 5 security group (5 × 60 = 300). Để dùng giá trị cao hơn hoặc nhiều security group hơn, đặt MaxRules trên mọi security group của network interface. Để xem hướng dẫn, xem [Move existing network interfaces to MaxRules](09-05-05-set-security-group-max-rules.md#move-network-interfaces-max-rules).

<a id="security-group-max-rules-shared"></a>

### 5.3. Security group được chia sẻ

Chỉ chủ sở hữu của một security group được chia sẻ mới có thể đặt hoặc gỡ giá trị MaxRules của nó. Giá trị áp dụng cho mọi network interface dùng security group đó, gồm cả network interface trong tài khoản participant. Khi một participant liên kết security group được chia sẻ với network interface, Amazon VPC kiểm tra tổng các giá trị MaxRules. Amazon VPC so sánh tổng này với quota Security group rules per network interface của chủ sở hữu network interface. Để biết thêm thông tin, xem [Share security groups with AWS Organizations](09-05-08-security-group-sharing.md).

<a id="security-group-max-rules-supported"></a>

### 5.4. Các tài nguyên được hỗ trợ

MaxRules được hỗ trợ cho các network interface mà Amazon EC2 instance (gồm cả Amazon EC2 Auto Scaling group), Amazon EKS, Elastic Load Balancing (Application Load Balancer, Network Load Balancer và Classic Load Balancer), Amazon RDS, Amazon API Gateway và AWS Client VPN sử dụng.

<a id="security-group-max-rules-manage"></a>

### 5.5. Đặt và quản lý MaxRules

Để tạo security group có MaxRules, xem [Create a security group for your VPC](09-05-03-creating-security-groups.md). Để đổi, xem hoặc gỡ MaxRules, xem [Set the maximum number of rules for a security group](09-05-05-set-security-group-max-rules.md).

---

<a id="vpc-stale-security-group-rules"></a>

## 6. Quy tắc security group cũ (stale)

**📘 Theo docs AWS**

Nếu VPC có VPC peering connection với một VPC khác, hoặc dùng một VPC do tài khoản khác chia sẻ, một quy tắc security group trong VPC của bạn có thể tham chiếu security group trong peer VPC hoặc VPC được chia sẻ đó. Điều này cho phép các tài nguyên liên kết với security group được tham chiếu và các tài nguyên liên kết với security group tham chiếu giao tiếp với nhau. Để biết thêm thông tin, xem [Update your security groups to reference peer security groups](https://docs.aws.amazon.com/vpc/latest/peering/vpc-peering-security-groups.html) trong *Amazon VPC Peering Guide*.

Nếu bạn có một quy tắc security group tham chiếu security group trong peer VPC hoặc VPC được chia sẻ, quy tắc đó được đánh dấu là stale khi security group được tham chiếu bị xóa hoặc VPC peering connection bị xóa. Bạn có thể xóa các quy tắc security group stale như mọi quy tắc security group khác.

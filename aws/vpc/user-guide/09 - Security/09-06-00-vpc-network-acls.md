# Control subnet traffic with network access control lists

> Nguồn: **Amazon VPC User Guide — Control subnet traffic with network access control lists**
> <https://docs.aws.amazon.com/vpc/latest/userguide/vpc-network-acls.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Kiến thức cơ bản về network ACL](#1-kiến-thức-cơ-bản-về-network-acl)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

*Network access control list (ACL)* cho phép hoặc từ chối inbound hoặc outbound traffic cụ thể ở mức subnet. Bạn có thể dùng default network ACL của VPC, hoặc tạo custom network ACL cho VPC với các quy tắc tương tự quy tắc security group. Custom network ACL thêm một lớp bảo mật cho VPC.

Không mất thêm phí khi dùng network ACL.

Sơ đồ sau cho thấy một VPC có hai subnet. Mỗi subnet có một network ACL. Khi traffic vào VPC (ví dụ từ peered VPC, VPN connection hoặc internet), router gửi traffic tới đích của nó. Network ACL A quyết định traffic nào có đích là subnet 1 được phép vào subnet 1, và traffic nào có đích ngoài subnet 1 được phép rời subnet 1. Tương tự, network ACL B quyết định traffic nào được phép vào và rời subnet 2.

![VPC có hai subnet, mỗi subnet có một network ACL.](https://docs.aws.amazon.com/vpc/latest/userguide/images/network-acl.png)

Để biết khác biệt giữa security group và network ACL, xem [Compare security groups and network ACLs](09-04-infrastructure-security.md#VPC_Security_Comparison).

**Các chủ đề**

- [Network ACL rules](09-06-01-nacl-rules.md)
- [Default network ACL for a VPC](09-06-02-default-network-acl.md)
- [Custom network ACLs for your VPC](09-06-03-custom-network-acl.md)
- [Path MTU Discovery and network ACLs](09-06-04-path_mtu_discovery.md)
- [Create a network ACL for your VPC](09-06-05-create-network-acl.md)
- [Manage network ACL associations for your VPC](09-06-06-network-acl-associations.md)
- [Delete a network ACL for your VPC](09-06-07-delete-network-acl.md)
- [Example: Control access to instances in a subnet](09-06-08-nacl-examples.md)

---

<a id="nacl-basics"></a>

## 1. Kiến thức cơ bản về network ACL

**📘 Theo docs AWS**

Sau đây là những điều cơ bản cần biết về network ACL trước khi bắt đầu.

**Liên kết network ACL**

- Mỗi subnet trong VPC phải được liên kết với một network ACL. Nếu bạn không liên kết tường minh một subnet với network ACL, subnet tự động được liên kết với [default network ACL](09-06-02-default-network-acl.md).
- Bạn có thể tạo [custom network ACL](09-06-03-custom-network-acl.md) và liên kết nó với một subnet để cho phép hoặc từ chối inbound hoặc outbound traffic cụ thể ở mức subnet.
- Bạn có thể liên kết một network ACL với nhiều subnet. Tuy nhiên, tại một thời điểm một subnet chỉ có thể liên kết với một network ACL. Khi bạn liên kết network ACL với một subnet, liên kết trước đó bị gỡ.

**Quy tắc network ACL**

- Network ACL có các quy tắc inbound và outbound. Có [quota (hay giới hạn) về số quy tắc bạn có thể có cho mỗi network ACL](../13%20-%20Quotas/13-00-amazon-vpc-limits.md#vpc-limits-nacls). Mỗi quy tắc có thể cho phép hoặc từ chối traffic. Mỗi quy tắc có một số từ 1 đến 32766. AWS đánh giá các quy tắc theo thứ tự, bắt đầu từ quy tắc có số nhỏ nhất, khi quyết định cho phép hay từ chối traffic. Nếu traffic khớp một quy tắc, quy tắc đó được áp dụng và AWS không đánh giá thêm quy tắc nào. AWS khuyến nghị bạn bắt đầu bằng cách tạo quy tắc theo các bước nhảy (ví dụ, bước nhảy 10 hoặc 100) để có thể chèn quy tắc mới về sau nếu cần.
- AWS đánh giá các quy tắc network ACL khi traffic vào và rời subnet, không phải khi nó được định tuyến bên trong subnet.
- NACL là *stateless*, nghĩa là thông tin về traffic đã gửi hoặc nhận trước đó không được lưu. Ví dụ, nếu bạn tạo một quy tắc NACL để cho phép inbound traffic cụ thể vào subnet, phản hồi cho traffic đó không tự động được cho phép. Điều này trái với cách security group hoạt động. Security group là *stateful*, nghĩa là thông tin về traffic đã gửi hoặc nhận trước đó được lưu. Ví dụ, nếu một security group cho phép inbound traffic tới EC2 instance, phản hồi tự động được cho phép bất kể các quy tắc security group outbound.

**Giới hạn**

- Có các quota (còn gọi là giới hạn) cho network ACL. Để biết thêm thông tin, xem [Network ACLs](../13%20-%20Quotas/13-00-amazon-vpc-limits.md#vpc-limits-nacls).
- Network ACL không thể chặn DNS request tới hoặc từ Route 53 Resolver (còn gọi là VPC\+2 IP address hoặc AmazonProvidedDNS). Để lọc DNS request qua Route 53 Resolver, bạn có thể bật [Route 53 Resolver DNS Firewall](https://docs.aws.amazon.com/Route53/latest/DeveloperGuide/resolver-dns-firewall.html).
- Network ACL không thể chặn traffic tới Instance Metadata Service (IMDS). Để quản lý quyền truy cập IMDS, xem [Configure the instance metadata options](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/configuring-instance-metadata-options.html) trong *Amazon EC2 User Guide*.
- Network ACL không lọc traffic tới và từ các mục sau:
  - Amazon Domain Name Services (DNS)
  - Amazon Dynamic Host Configuration Protocol (DHCP)
  - Amazon EC2 instance metadata
  - Amazon ECS task metadata endpoint
  - Kích hoạt license cho Windows instance
  - Amazon Time Sync Service
  - Các địa chỉ IP dành riêng do default VPC router dùng

**💡 Giải thích thêm**

- Hệ quả thực tế của **stateless**: mở cổng 443 chiều vào thôi chưa đủ. Phải mở thêm quy tắc outbound cho phản hồi, nếu không client sẽ không nhận được gì.
- Hai instance trong **cùng subnet** nói chuyện với nhau không đi qua network ACL. Muốn chặn chúng, dùng security group.

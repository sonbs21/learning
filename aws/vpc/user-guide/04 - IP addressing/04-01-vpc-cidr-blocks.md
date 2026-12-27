# VPC CIDR blocks

> Nguồn: **Amazon VPC User Guide — VPC CIDR blocks**
> <https://docs.aws.amazon.com/vpc/latest/userguide/vpc-cidr-blocks.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [IPv4 CIDR block của VPC](#1-ipv4-cidr-block-của-vpc)
2. [Quản lý IPv4 CIDR block của VPC](#2-quản-lý-ipv4-cidr-block-của-vpc)
3. [Các hạn chế khi liên kết IPv4 CIDR block](#3-các-hạn-chế-khi-liên-kết-ipv4-cidr-block)
4. [IPv6 CIDR block của VPC](#4-ipv6-cidr-block-của-vpc)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Địa chỉ IP của virtual private cloud (VPC) được biểu diễn bằng ký pháp Classless Inter-Domain Routing (CIDR). Một VPC phải có một IPv4 CIDR block liên kết với nó. Bạn có thể tùy chọn liên kết thêm các IPv4 CIDR block và một hoặc nhiều IPv6 CIDR block. Để biết thêm thông tin, xem [IP addressing for your VPCs and subnets](04-00-vpc-ip-addressing.md).

---

<a id="vpc-sizing-ipv4"></a>

## 1. IPv4 CIDR block của VPC

**📘 Theo docs AWS**

Khi tạo VPC, bạn phải chỉ định một IPv4 CIDR block cho nó. Kích thước block được phép nằm giữa netmask `/16` (65,536 địa chỉ IP) và netmask `/28` (16 địa chỉ IP). Sau khi tạo VPC, bạn có thể liên kết thêm các IPv4 CIDR block. Để biết thêm thông tin, xem [Add or remove a CIDR block from your VPC](../05%20-%20Virtual%20private%20clouds/05-06-add-ipv4-cidr.md).

Khi tạo VPC, AWS khuyến nghị bạn chỉ định một CIDR block thuộc các dải địa chỉ private IPv4 quy định trong [RFC 1918](http://www.faqs.org/rfcs/rfc1918.html).

| Dải RFC 1918 | CIDR block ví dụ |
| --- | --- |
| 10.0.0.0 - 10.255.255.255 (prefix 10/8) | 10.0.0.0/16 |
| 172.16.0.0 - 172.31.255.255 (prefix 172.16/12) | 172.31.0.0/16 |
| 192.168.0.0 - 192.168.255.255 (prefix 192.168/16) | 192.168.0.0/20 |

**Các điểm cần cân nhắc**

- Bạn không thể chỉ định các CIDR block sau cho VPC:
  - 0.0.0.0/8
  - 127.0.0.0/8 (dải địa chỉ loopback nội bộ của host)
  - 169.254.0.0/16 ([dải địa chỉ link-local](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/using-instance-addressing.html#link-local-addresses))
  - 224.0.0.0/4 (dải địa chỉ multicast)
- Khi tạo VPC để dùng với một dịch vụ AWS, hãy xem tài liệu của dịch vụ đó để biết có yêu cầu cụ thể nào về cấu hình không.
- Một số dịch vụ AWS dùng dải CIDR `172.17.0.0/16`. Các dịch vụ có thể bị xung đột địa chỉ IP nếu dải này đã được dùng trong mạng của bạn. Ví dụ, AWS Cloud9 và Amazon SageMaker AI dùng `172.17.0.0/16`. Để tránh xung đột, đừng dùng dải này khi tạo VPC. Để biết thêm thông tin, xem [Can't connect to EC2 environment because VPC's IP addresses are used by Docker](https://docs.aws.amazon.com/cloud9/latest/user-guide/troubleshooting.html#docker-bridge) trong *AWS Cloud9 User Guide*.
- Bạn có thể tạo VPC với một CIDR block định tuyến công khai được, nằm ngoài các dải địa chỉ private IPv4 quy định trong RFC 1918. Tuy nhiên, trong phạm vi tài liệu này, *địa chỉ private IP* là các địa chỉ IPv4 nằm trong dải CIDR của VPC.
- Nếu bạn tạo VPC bằng công cụ dòng lệnh hoặc Amazon EC2 API, CIDR block tự động được sửa về dạng chuẩn (canonical). Ví dụ, nếu bạn chỉ định 100.68.0.18/18 cho CIDR block, AWS tạo CIDR block 100.68.0.0/18.

**💡 Giải thích thêm**

- **Dạng chuẩn**: CIDR block bắt đầu ở địa chỉ đầu tiên của block. `100.68.0.18` nằm giữa block `/18`, nên AWS đưa về địa chỉ đầu là `100.68.0.0`.

---

<a id="vpc-resize"></a>

## 2. Quản lý IPv4 CIDR block của VPC

**📘 Theo docs AWS**

Bạn có thể liên kết các IPv4 CIDR block phụ (secondary) với VPC. Khi bạn liên kết một CIDR block với VPC, một route tự động được thêm vào các route table của VPC để bật định tuyến bên trong VPC (destination là CIDR block và target là `local`).

Trong ví dụ sau, VPC có cả CIDR block chính lẫn CIDR block phụ. CIDR block của Subnet A và Subnet B lấy từ CIDR block chính của VPC. CIDR block của Subnet C lấy từ CIDR block phụ của VPC.

![Các VPC có một CIDR block và nhiều CIDR block.](https://docs.aws.amazon.com/vpc/latest/userguide/images/vpc-multiple-cidrs.png)

Route table sau cho thấy các local route của VPC.

| Destination | Target |
| --- | --- |
| 10.0.0.0/16 | Local |
| 10.2.0.0/16 | Local |

Khi thêm CIDR block vào VPC, các quy tắc sau được áp dụng:

- Kích thước block được phép nằm giữa netmask `/28` và netmask `/16`.
- CIDR block không được chồng lấn với bất kỳ CIDR block nào đang liên kết với VPC.
- Có những hạn chế về dải địa chỉ IPv4 bạn có thể dùng. Để biết thêm thông tin, xem [Các hạn chế khi liên kết IPv4 CIDR block](#add-cidr-block-restrictions).
- Bạn không thể tăng hoặc giảm kích thước của một CIDR block đã có.
- Bạn có quota về số CIDR block có thể liên kết với một VPC và số route có thể thêm vào một route table. Bạn không thể liên kết một CIDR block nếu việc đó làm bạn vượt quota. Để biết thêm thông tin, xem [Amazon VPC quotas](../13%20-%20Quotas/13-00-amazon-vpc-limits.md).
- CIDR block không được bằng hoặc lớn hơn dải CIDR đích (destination) của một route trong bất kỳ route table nào của VPC. Ví dụ, trong một VPC có CIDR block chính là `10.2.0.0/16`, bạn đã có một route trong route table với destination `10.0.0.0/24` tới một virtual private gateway. Bạn muốn liên kết một CIDR block phụ thuộc dải `10.0.0.0/16`. Vì route đã có đó, bạn không thể liên kết CIDR block `10.0.0.0/24` hoặc lớn hơn. Tuy nhiên, bạn có thể liên kết CIDR block phụ `10.0.0.0/25` hoặc nhỏ hơn.
- Các quy tắc sau áp dụng khi bạn thêm IPv4 CIDR block vào một VPC thuộc một VPC peering connection:
  - Nếu VPC peering connection ở trạng thái `active`, bạn có thể thêm CIDR block vào một VPC miễn là chúng không chồng lấn với CIDR block của VPC ở đầu bên kia (peer VPC).
  - Nếu VPC peering connection ở trạng thái `pending-acceptance`, chủ sở hữu của requester VPC không thể thêm bất kỳ CIDR block nào vào VPC, dù nó có chồng lấn với CIDR block của accepter VPC hay không. Hoặc chủ sở hữu của accepter VPC phải chấp nhận peering connection, hoặc chủ sở hữu của requester VPC phải xóa yêu cầu VPC peering connection, thêm CIDR block, rồi yêu cầu một VPC peering connection mới.
  - Nếu VPC peering connection ở trạng thái `pending-acceptance`, chủ sở hữu của accepter VPC có thể thêm CIDR block vào VPC. Nếu một CIDR block phụ chồng lấn với CIDR block của requester VPC, yêu cầu VPC peering connection sẽ thất bại và không thể được chấp nhận.
- Nếu bạn dùng Direct Connect để kết nối tới nhiều VPC qua một Direct Connect gateway, các VPC liên kết với Direct Connect gateway đó không được có CIDR block chồng lấn. Nếu bạn thêm CIDR block vào một trong các VPC liên kết với Direct Connect gateway, hãy đảm bảo CIDR block mới không chồng lấn với CIDR block đang có của bất kỳ VPC nào khác được liên kết. Để biết thêm thông tin, xem [Direct Connect gateways](https://docs.aws.amazon.com/directconnect/latest/UserGuide/direct-connect-gateways.html) trong *Direct Connect User Guide*.
- Khi bạn thêm hoặc gỡ một CIDR block, nó có thể trải qua nhiều trạng thái: `associating` \| `associated` \| `disassociating` \| `disassociated` \| `failing` \| `failed`. CIDR block sẵn sàng để dùng khi ở trạng thái `associated`.

Bạn có thể hủy liên kết một CIDR block mà bạn đã liên kết với VPC; tuy nhiên, bạn không thể hủy liên kết CIDR block dùng khi tạo VPC ban đầu (CIDR block chính). Để xem CIDR chính của VPC trong Amazon VPC console, chọn **Your VPCs**, tích checkbox của VPC, rồi chọn tab **CIDRs**. Để xem CIDR chính bằng AWS CLI, dùng lệnh [describe-vpcs](https://docs.aws.amazon.com/cli/latest/reference/ec2/describe-vpcs.html) như sau. CIDR chính được trả về trong `CidrBlock element` ở cấp cao nhất.

```
aws ec2 describe-vpcs --vpc-id vpc-1a2b3c4d --query Vpcs[*].CidrBlock --output text
```

Sau đây là output ví dụ.

```
10.0.0.0/16
```

**💡 Giải thích thêm**

- Không thể **đổi kích thước** CIDR block; muốn thêm địa chỉ thì **liên kết thêm** CIDR block phụ. CIDR block chính thì giữ nguyên suốt đời VPC.
- Ví dụ về route `10.0.0.0/24`: CIDR mới sẽ sinh ra một local route. AWS không cho CIDR mới bằng hoặc bao trùm destination của route đã có, chỉ cho phần **nhỏ hơn** nằm trong đó (từ `/25` trở xuống).

---

<a id="add-cidr-block-restrictions"></a>

## 3. Các hạn chế khi liên kết IPv4 CIDR block

**📘 Theo docs AWS**

Bảng sau cho cái nhìn tổng quan về các liên kết CIDR block được phép và bị hạn chế, tùy theo CIDR block VPC đang có. Lý do của các hạn chế là một số dịch vụ AWS dùng những tính năng cross-VPC và cross-account, đòi hỏi các CIDR block không xung đột ở phía dịch vụ AWS.

| Dải địa chỉ IPv4 đang có | Liên kết bị hạn chế | Liên kết được phép |
| --- | --- | --- |
| 10.0.0.0/8 | CIDR block thuộc các dải RFC 1918\* khác (172.16.0.0/12 và 192.168.0.0/16).<br />Nếu bất kỳ CIDR block nào liên kết với VPC thuộc dải 10.0.0.0/15 (10.0.0.0 đến 10.1.255.255), bạn không thể thêm CIDR block thuộc dải 10.0.0.0/16 (10.0.0.0 đến 10.0.255.255).<br />CIDR block thuộc dải 198.19.0.0/16. | Bất kỳ CIDR block nào khác thuộc dải 10.0.0.0/8, từ netmask /16 đến /28, không bị hạn chế.<br />Bất kỳ IPv4 CIDR block nào định tuyến công khai được (không thuộc RFC 1918) từ netmask /16 đến /28, hoặc CIDR block từ netmask /16 đến /28 thuộc dải 100.64.0.0/10. |
| 169.254.0.0/16 | CIDR block thuộc khối "link local" được dành riêng như mô tả trong [RFC 5735](https://www.rfc-editor.org/rfc/rfc5735) và không thể gán cho VPC. | |
| 172.16.0.0/12 | CIDR block thuộc các dải RFC 1918\* khác (10.0.0.0/8 và 192.168.0.0/16).<br />CIDR block thuộc dải 172.31.0.0/16.<br />CIDR block thuộc dải 198.19.0.0/16. | Bất kỳ CIDR block nào khác thuộc dải 172.16.0.0/12, từ netmask /16 đến /28, không bị hạn chế.<br />Bất kỳ IPv4 CIDR block nào định tuyến công khai được (không thuộc RFC 1918) từ netmask /16 đến /28, hoặc CIDR block từ netmask /16 đến /28 thuộc dải 100.64.0.0/10. |
| 192.168.0.0/16 | CIDR block thuộc các dải RFC 1918\* khác (10.0.0.0/8 và 172.16.0.0/12).<br />CIDR block thuộc dải 198.19.0.0/16. | Bất kỳ CIDR block nào khác thuộc dải 192.168.0.0/16, từ netmask /16 đến /28.<br />Bất kỳ IPv4 CIDR block nào định tuyến công khai được (không thuộc RFC 1918) từ netmask /16 đến /28, hoặc CIDR block thuộc dải 100.64.0.0/10 từ netmask /16 đến /28. |
| 198.19.0.0/16 | CIDR block thuộc các dải RFC 1918\*. | Bất kỳ IPv4 CIDR block nào định tuyến công khai được (không thuộc RFC 1918) từ netmask /16 đến /28, hoặc CIDR block thuộc dải 100.64.0.0/10 từ netmask /16 đến /28. |
| CIDR block định tuyến công khai được (không thuộc RFC 1918), hoặc CIDR block thuộc dải 100.64.0.0/10 | CIDR block thuộc các dải RFC 1918\*.<br />CIDR block thuộc dải 198.19.0.0/16. | Bất kỳ IPv4 CIDR block nào khác định tuyến công khai được (không thuộc RFC 1918) từ netmask /16 đến /28, hoặc CIDR block từ netmask /16 đến /28 thuộc dải 100.64.0.0/10.<br />Bạn cũng có thể liên kết một CIDR thuộc một trong các dải RFC 1918, nhưng khi đó phải thêm CIDR này trước, lúc tạo VPC, rồi mới thêm CIDR không thuộc RFC 1918. |

\* Các dải RFC 1918 là các dải địa chỉ private IPv4 quy định trong [RFC 1918](http://www.faqs.org/rfcs/rfc1918.html).

**💡 Giải thích thêm**

Rút gọn bảng trên:

- Đã ở một dải RFC 1918 thì **không trộn** với hai dải RFC 1918 còn lại. Muốn thêm địa chỉ, lấy tiếp trong cùng dải, hoặc lấy từ dải công khai hay 100.64.0.0/10.
- 198.19.0.0/16 không đi chung với các dải RFC 1918.
- Muốn dùng cả RFC 1918 lẫn không RFC 1918: **RFC 1918 phải là CIDR lúc tạo VPC**.

---

<a id="vpc-sizing-ipv6"></a>

## 4. IPv6 CIDR block của VPC

**📘 Theo docs AWS**

Bạn có thể liên kết một IPv6 CIDR block khi tạo VPC mới, hoặc liên kết tối đa năm IPv6 CIDR block từ `/44` đến `/60` theo bước nhảy `/4`. Bạn có thể yêu cầu một IPv6 CIDR block từ pool địa chỉ IPv6 của Amazon. Để biết thêm thông tin, xem [Add or remove a CIDR block from your VPC](../05%20-%20Virtual%20private%20clouds/05-06-add-ipv4-cidr.md).

Nếu đã liên kết một IPv6 CIDR block với VPC, bạn có thể liên kết một IPv6 CIDR block với một subnet đang có trong VPC, hoặc khi tạo subnet mới. Để biết thêm thông tin, xem [Subnet sizing for IPv6](04-02-subnet-sizing.md#subnet-sizing-ipv6).

Ví dụ, bạn tạo một VPC và chỉ định muốn liên kết một IPv6 CIDR block do Amazon cung cấp với VPC. Amazon gán IPv6 CIDR block sau cho VPC: `2001:db8:1234:1a00::/56`. Bạn không thể tự chọn dải địa chỉ IP. Bạn có thể tạo một subnet và liên kết một IPv6 CIDR block thuộc dải này; ví dụ `2001:db8:1234:1a00::/64`.

Bạn có thể hủy liên kết một IPv6 CIDR block khỏi VPC. Sau khi hủy liên kết, bạn không thể trông đợi nhận lại đúng CIDR đó nếu sau này lại liên kết một IPv6 CIDR block với VPC.

**💡 Giải thích thêm**

- "Bước nhảy `/4`" nghĩa là chỉ dùng được `/44`, `/48`, `/52`, `/56`, `/60`.

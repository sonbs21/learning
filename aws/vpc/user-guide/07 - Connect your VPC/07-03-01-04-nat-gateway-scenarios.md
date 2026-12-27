# NAT gateway use cases

> Nguồn: **Amazon VPC User Guide — NAT gateway use cases**
> <https://docs.aws.amazon.com/vpc/latest/userguide/nat-gateway-scenarios.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Truy cập internet từ private subnet](#1-truy-cập-internet-từ-private-subnet)
2. [Truy cập mạng của bạn bằng các địa chỉ IP trong allow list](#2-truy-cập-mạng-của-bạn-bằng-các-địa-chỉ-ip-trong-allow-list)
3. [Cho phép giao tiếp giữa các mạng chồng lấn](#3-cho-phép-giao-tiếp-giữa-các-mạng-chồng-lấn)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Sau đây là các use case ví dụ cho public và private NAT gateway.

---

<a id="public-nat-internet-access"></a>

## 1. Truy cập internet từ private subnet

**📘 Theo docs AWS**

Bạn có thể dùng public NAT gateway để các instance trong private subnet gửi outbound traffic ra internet, đồng thời ngăn internet thiết lập kết nối tới các instance.

<a id="public-nat-gateway-overview"></a>

### 1.1. Tổng quan

Sơ đồ sau minh họa use case này. Có hai Availability Zone, mỗi Availability Zone có hai subnet. Route table của mỗi subnet quyết định cách định tuyến traffic. Ở Availability Zone A, các instance trong public subnet tới được internet qua một route tới internet gateway, còn các instance trong private subnet không có route ra internet. Ở Availability Zone B, public subnet chứa một NAT gateway, và các instance trong private subnet tới được internet qua một route tới NAT gateway trong public subnet.

Cả private và public NAT gateway đều ánh xạ địa chỉ private IPv4 nguồn của instance sang địa chỉ private IPv4 của NAT gateway; nhưng với public NAT gateway, internet gateway sau đó ánh xạ địa chỉ private IPv4 của public NAT gateway sang địa chỉ Elastic IP liên kết với NAT gateway. Khi gửi traffic phản hồi về instance, dù là public hay private NAT gateway, NAT gateway dịch địa chỉ trở lại địa chỉ IP nguồn ban đầu.

![Một VPC với public subnet và private subnet, một NAT gateway và một internet gateway.](https://docs.aws.amazon.com/vpc/latest/userguide/images/public-nat-gateway-diagram.png)

Lưu ý rằng nếu các instance trong private subnet ở Availability Zone A cũng cần tới internet, bạn có thể tạo một route từ subnet này tới NAT gateway ở Availability Zone B. Hoặc, bạn có thể tăng khả năng chịu lỗi bằng cách tạo một NAT gateway trong mỗi Availability Zone chứa tài nguyên cần truy cập internet. Để xem sơ đồ ví dụ, xem [Example: VPC with servers in private subnets and NAT](../11%20-%20Examples/11-03-vpc-example-private-subnets-nat.md).

<a id="public-nat-gateway-routing"></a>

### 1.2. Định tuyến

Sau đây là route table liên kết với public subnet ở Availability Zone A. Entry đầu là local route; nó cho phép các instance trong subnet giao tiếp với các instance khác trong VPC bằng địa chỉ private IP. Entry thứ hai gửi toàn bộ traffic còn lại của subnet tới internet gateway, cho phép các instance trong subnet truy cập internet.

| Destination | Target |
| --- | --- |
| *VPC CIDR* | local |
| 0.0.0.0/0 | *internet-gateway-id* |

Sau đây là route table liên kết với private subnet ở Availability Zone A. Entry này là local route, cho phép các instance trong subnet giao tiếp với các instance khác trong VPC bằng địa chỉ private IP. Các instance trong subnet này không truy cập được internet.

| Destination | Target |
| --- | --- |
| *VPC CIDR* | local |

Sau đây là route table liên kết với public subnet ở Availability Zone B. Entry đầu là local route, cho phép các instance trong subnet giao tiếp với các instance khác trong VPC bằng địa chỉ private IP. Entry thứ hai gửi toàn bộ traffic còn lại của subnet tới internet gateway, cho phép NAT gateway trong subnet truy cập internet.

| Destination | Target |
| --- | --- |
| *VPC CIDR* | local |
| 0.0.0.0/0 | *internet-gateway-id* |

Sau đây là route table liên kết với private subnet ở Availability Zone B. Entry đầu là local route; nó cho phép các instance trong subnet giao tiếp với các instance khác trong VPC bằng địa chỉ private IP. Entry thứ hai gửi toàn bộ traffic còn lại của subnet tới NAT gateway.

| Destination | Target |
| --- | --- |
| *VPC CIDR* | local |
| 0.0.0.0/0 | *nat-gateway-id* |

Để biết thêm thông tin, xem [Manage subnet route tables](../06%20-%20Subnets/06-05-07-WorkWithRouteTables.md).

<a id="public-nat-gateway-testing"></a>

### 1.3. Kiểm tra public NAT gateway

Sau khi đã tạo NAT gateway và cập nhật các route table, bạn có thể ping các địa chỉ từ xa trên internet từ một instance trong private subnet để kiểm tra nó có kết nối được internet không. Để xem ví dụ, xem [Kiểm tra kết nối internet](#nat-gateway-testing-example).

Nếu kết nối được internet, bạn cũng có thể kiểm tra internet traffic có được định tuyến qua NAT gateway không:

- Truy vết đường đi của traffic từ một instance trong private subnet. Để làm vậy, chạy lệnh `traceroute` từ một Linux instance trong private subnet. Trong output, bạn sẽ thấy địa chỉ private IP của NAT gateway ở một trong các hop (thường là hop đầu tiên).
- Dùng một website hoặc công cụ của bên thứ ba hiển thị địa chỉ IP nguồn khi bạn kết nối tới nó từ một instance trong private subnet. Địa chỉ IP nguồn phải là địa chỉ Elastic IP của NAT gateway.

Nếu các kiểm tra này thất bại, xem [Troubleshoot NAT gateways](07-03-01-08-nat-gateway-troubleshooting.md).

<a id="nat-gateway-testing-example"></a>

#### Kiểm tra kết nối internet

Ví dụ sau minh họa cách kiểm tra một instance trong private subnet có kết nối được internet không.

1. Khởi chạy một instance trong public subnet (dùng làm bastion host). Trong launch wizard, đảm bảo bạn chọn một Amazon Linux AMI và gán địa chỉ public IP cho instance.

   Đảm bảo các quy tắc security group cho phép inbound SSH traffic từ dải địa chỉ IP của mạng cục bộ của bạn, và outbound SSH traffic tới dải địa chỉ IP của private subnet. Bạn cũng có thể dùng `0.0.0.0/0` cho cả inbound và outbound SSH traffic trong bài kiểm tra này.
1. Khởi chạy một instance trong private subnet. Trong launch wizard, đảm bảo bạn chọn một Amazon Linux AMI. Không gán địa chỉ public IP cho instance. Đảm bảo các quy tắc security group cho phép inbound SSH traffic từ địa chỉ private IP của instance bạn đã khởi chạy trong public subnet, và toàn bộ outbound ICMP traffic. Bạn phải chọn cùng key pair đã dùng để khởi chạy instance trong public subnet.
1. Cấu hình SSH agent forwarding trên máy tính cục bộ, rồi kết nối tới bastion host trong public subnet. Để biết thêm thông tin, xem [Cấu hình SSH agent forwarding cho Linux hoặc macOS](#ssh-forwarding-linux) hoặc [Cấu hình SSH agent forwarding cho Windows](#ssh-forwarding-windows).
1. Từ bastion host, kết nối tới instance trong private subnet, rồi kiểm tra kết nối internet từ instance trong private subnet. Để biết thêm thông tin, xem [Các bước kiểm tra kết nối internet](#test-internet-connection).

<a id="ssh-forwarding-linux"></a>

**Cấu hình SSH agent forwarding cho Linux hoặc macOS**

1. Từ máy cục bộ, thêm private key vào authentication agent.

   Với Linux, dùng lệnh sau.

   ```
   ssh-add -c mykeypair.pem
   ```

   Với macOS, dùng lệnh sau.

   ```
   ssh-add -K mykeypair.pem
   ```

1. Kết nối tới instance trong public subnet bằng tùy chọn `-A` để bật SSH agent forwarding, và dùng địa chỉ public của instance, như ví dụ sau.

   ```
   ssh -A ec2-user@54.0.0.123
   ```

<a id="ssh-forwarding-windows"></a>

**Cấu hình SSH agent forwarding cho Windows**

Bạn có thể dùng OpenSSH client có sẵn trong Windows, hoặc cài SSH client ưa thích (ví dụ PuTTY).

**OpenSSH**

Cài OpenSSH cho Windows như mô tả trong bài này: [Getting started with OpenSSH for Windows](https://learn.microsoft.com/en-us/windows-server/administration/openssh/openssh_install_firstuse). Sau đó thêm key vào authentication agent. Để biết thêm thông tin, xem [Key-based authentication in OpenSSH for Windows](https://learn.microsoft.com/en-us/windows-server/administration/openssh/openssh_keymanagement).

**PuTTY**

1. Tải và cài Pageant từ [trang tải PuTTY](https://www.chiark.greenend.org.uk/~sgtatham/putty/), nếu chưa cài.
1. Chuyển private key sang định dạng .ppk. Để biết thêm thông tin, xem [Convert your private key using PuTTYgen](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/connect-linux-inst-from-windows.html#putty-private-key) trong *Amazon EC2 User Guide*.
1. Khởi động Pageant, mở context menu của biểu tượng Pageant trên taskbar (có thể đang bị ẩn), rồi chọn **Add Key**. Chọn file .ppk bạn đã tạo, nhập passphrase nếu cần, rồi chọn **Open**.
1. Mở một PuTTY session và kết nối tới instance trong public subnet bằng địa chỉ public IP của nó. Để biết thêm thông tin, xem [Connect to your Linux instance using PuTTY](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/connect-linux-inst-from-windows.html). Ở nhóm **Auth**, đảm bảo bạn chọn tùy chọn **Allow agent forwarding**, và để trống ô **Private key file for authentication**.

<a id="test-internet-connection"></a>

**Các bước kiểm tra kết nối internet**

1. Từ instance trong public subnet, kết nối tới instance trong private subnet bằng địa chỉ private IP của nó như ví dụ sau.

   ```
   ssh ec2-user@10.0.1.123
   ```

1. Từ private instance, kiểm tra kết nối internet bằng cách chạy lệnh `ping` tới một website có bật ICMP.

   ```
   ping ietf.org
   ```

   ```
   PING ietf.org (4.31.198.44) 56(84) bytes of data.
   64 bytes from mail.ietf.org (4.31.198.44): icmp_seq=1 ttl=47 time=86.0 ms
   64 bytes from mail.ietf.org (4.31.198.44): icmp_seq=2 ttl=47 time=75.6 ms
   ...
   ```

   Nhấn **Ctrl+C** trên bàn phím để hủy lệnh `ping`. Nếu lệnh `ping` thất bại, xem [Instances cannot access the internet](07-03-01-08-nat-gateway-troubleshooting.md#nat-gateway-troubleshooting-no-internet-connection).
1. (Tùy chọn) Nếu không còn cần các instance, hãy terminate chúng. Để biết thêm thông tin, xem [Terminate your instance](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/terminating-instances.html) trong *Amazon EC2 User Guide*.

**💡 Giải thích thêm**

Hai route table quyết định tất cả:

- Private subnet: `0.0.0.0/0` → **NAT gateway**.
- Public subnet (nơi đặt NAT gateway): `0.0.0.0/0` → **internet gateway**.

---

<a id="private-nat-allowed-range"></a>

## 2. Truy cập mạng của bạn bằng các địa chỉ IP trong allow list

**📘 Theo docs AWS**

Bạn có thể dùng private NAT gateway để cho phép giao tiếp từ các VPC tới mạng on-premises bằng một pool các địa chỉ nằm trong allow list.

Thay vì gán cho mỗi instance một địa chỉ IP riêng từ dải được phép, bạn có thể định tuyến traffic từ subnet qua một private NAT gateway có địa chỉ IP thuộc dải được phép.

<a id="private-nat-allowed-range-overview"></a>

### 2.1. Tổng quan

Sơ đồ sau cho thấy cách các instance truy cập tài nguyên on-premises qua Site-to-Site VPN. Traffic từ instance được định tuyến tới virtual private gateway, qua kết nối VPN, tới customer gateway, rồi tới đích trong mạng on-premises. Tuy nhiên, giả sử đích chỉ cho phép traffic từ một dải địa chỉ IP cụ thể, chẳng hạn 100.64.1.0/28. Điều này sẽ ngăn traffic từ các instance này tới được mạng on-premises.

![Truy cập mạng on-premises bằng kết nối Site-to-Site VPN.](https://docs.aws.amazon.com/vpc/latest/userguide/images/allowed-range.png)

Sơ đồ sau cho thấy các thành phần chính của cấu hình cho kịch bản này. VPC có dải địa chỉ IP ban đầu cộng thêm dải địa chỉ IP được phép. VPC có một subnet từ dải địa chỉ IP được phép, chứa một private NAT gateway. Traffic từ các instance có đích là mạng on-premises được gửi tới NAT gateway trước khi được định tuyến tới kết nối VPN. Mạng on-premises nhận traffic từ các instance với địa chỉ IP nguồn của NAT gateway, là địa chỉ thuộc dải được phép.

![Traffic của subnet trong VPC được định tuyến qua private NAT gateway.](https://docs.aws.amazon.com/vpc/latest/userguide/images/private-nat-allowed-range.png)

<a id="private-nat-allowed-range-resources"></a>

### 2.2. Tài nguyên

Tạo hoặc cập nhật tài nguyên như sau:

- Liên kết dải địa chỉ IP được phép với VPC.
- Tạo một subnet trong VPC từ dải địa chỉ IP được phép.
- Tạo một private NAT gateway trong subnet mới.
- Cập nhật route table của subnet chứa các instance để gửi traffic có đích là mạng on-premises tới NAT gateway. Thêm vào route table của subnet chứa private NAT gateway một route gửi traffic có đích là mạng on-premises tới virtual private gateway.

<a id="private-nat-allowed-range-routing"></a>

### 2.3. Định tuyến

Sau đây là route table liên kết với subnet thứ nhất. Có một local route cho mỗi VPC CIDR. Local route cho phép tài nguyên trong subnet giao tiếp với các tài nguyên khác trong VPC bằng địa chỉ private IP. Entry thứ ba gửi traffic có đích là mạng on-premises tới private NAT gateway.

| Destination | Target |
| --- | --- |
| *10.0.0.0/16* | local |
| *100.64.1.0/24* | local |
| *192.168.0.0/16* | *nat-gateway-id* |

Sau đây là route table liên kết với subnet thứ hai. Có một local route cho mỗi VPC CIDR. Local route cho phép tài nguyên trong subnet giao tiếp với các tài nguyên khác trong VPC bằng địa chỉ private IP. Entry thứ ba gửi traffic có đích là mạng on-premises tới virtual private gateway.

| Destination | Target |
| --- | --- |
| *10.0.0.0/16* | local |
| *100.64.1.0/24* | local |
| *192.168.0.0/16* | *vgw-id* |

---

<a id="private-nat-overlapping-networks"></a>

## 3. Cho phép giao tiếp giữa các mạng chồng lấn

**📘 Theo docs AWS**

Bạn có thể dùng private NAT gateway để cho phép giao tiếp giữa các mạng kể cả khi chúng có dải CIDR chồng lấn. Ví dụ, giả sử các instance trong VPC A cần truy cập các dịch vụ do instance trong VPC B cung cấp.

![Hai VPC có dải CIDR chồng lấn.](https://docs.aws.amazon.com/vpc/latest/userguide/images/overlapping-networks.png)

<a id="private-nat-overlapping-networks-overview"></a>

### 3.1. Tổng quan

Sơ đồ sau cho thấy các thành phần chính của cấu hình cho kịch bản này. Trước tiên, đội quản lý IP của bạn xác định dải địa chỉ nào được phép chồng lấn (dải địa chỉ non-routable) và dải nào không được (dải địa chỉ routable). Đội quản lý IP cấp phát các dải địa chỉ từ pool dải địa chỉ routable cho các dự án khi có yêu cầu.

Mỗi VPC có dải địa chỉ IP ban đầu, là non-routable, cộng thêm dải địa chỉ IP routable do đội quản lý IP cấp. VPC A có một subnet từ dải routable của nó, chứa một private NAT gateway. Private NAT gateway lấy địa chỉ IP từ subnet của nó. VPC B có một subnet từ dải routable của nó, chứa một Application Load Balancer. Application Load Balancer lấy các địa chỉ IP từ các subnet của nó.

Traffic từ một instance trong subnet non-routable của VPC A, có đích là các instance trong subnet non-routable của VPC B, được gửi qua private NAT gateway. Sau đó nó được định tuyến tới transit gateway.

Transit gateway gửi traffic tới Application Load Balancer, và Application Load Balancer định tuyến traffic tới một trong các target instance trong subnet non-routable của VPC B. Traffic từ transit gateway tới Application Load Balancer có địa chỉ IP nguồn của private NAT gateway. Do đó, traffic phản hồi từ load balancer dùng địa chỉ của private NAT gateway làm đích. Traffic phản hồi được gửi tới transit gateway rồi được định tuyến tới private NAT gateway; private NAT gateway dịch đích thành instance trong subnet non-routable của VPC A.

![VPC với private NAT gateway và transit gateway cho giao tiếp giữa các VPC có CIDR chồng lấn.](https://docs.aws.amazon.com/vpc/latest/userguide/images/private-nat-overlapping-networks.png)

<a id="private-nat-overlapping-networks-resources"></a>

### 3.2. Tài nguyên

Tạo hoặc cập nhật tài nguyên như sau:

- Liên kết các dải địa chỉ IP routable được cấp với VPC tương ứng.
- Tạo một subnet trong VPC A từ dải địa chỉ IP routable của nó, và tạo một private NAT gateway trong subnet mới này.
- Tạo một subnet trong VPC B từ dải địa chỉ IP routable của nó, và tạo một Application Load Balancer trong subnet mới này. Đăng ký các instance trong subnet non-routable với target group của load balancer.
- Tạo một transit gateway để kết nối các VPC. Nhớ tắt route propagation. Khi bạn gắn từng VPC vào transit gateway, dùng dải địa chỉ routable của VPC.
- Cập nhật route table của subnet non-routable trong VPC A để gửi toàn bộ traffic có đích là dải địa chỉ routable của VPC B tới private NAT gateway. Cập nhật route table của subnet routable trong VPC A để gửi toàn bộ traffic có đích là dải địa chỉ routable của VPC B tới transit gateway.
- Cập nhật route table của subnet routable trong VPC B để gửi toàn bộ traffic có đích là dải địa chỉ routable của VPC A tới transit gateway.

<a id="private-nat-overlapping-networks-routing"></a>

### 3.3. Định tuyến

Sau đây là route table của subnet non-routable trong VPC A.

| Destination | Target |
| --- | --- |
| *10.0.0.0/16* | local |
| *100.64.1.0/24* | local |
| *100.64.2.0/24* | *nat-gateway-id* |

Sau đây là route table của subnet routable trong VPC A.

| Destination | Target |
| --- | --- |
| *10.0.0.0/16* | local |
| *100.64.1.0/24* | local |
| *100.64.2.0/24* | *transit-gateway-id* |

Sau đây là route table của subnet non-routable trong VPC B.

| Destination | Target |
| --- | --- |
| *10.0.0.0/16* | local |
| *100.64.2.0/24* | local |

Sau đây là route table của subnet routable trong VPC B.

| Destination | Target |
| --- | --- |
| *10.0.0.0/16* | local |
| *100.64.2.0/24* | local |
| *100.64.1.0/24* | *transit-gateway-id* |

Sau đây là transit gateway route table.

| CIDR | Attachment | Route type |
| --- | --- | --- |
| *100.64.1.0/24* | *Attachment for VPC A* | Static |
| *100.64.2.0/24* | *Attachment for VPC B* | Static |

**💡 Giải thích thêm**

- Mẹo của kịch bản này: hai VPC trùng dải `10.0.0.0/16` nên không gọi thẳng nhau được. Mỗi bên mượn thêm một dải **không trùng** (`100.64.1.0/24` và `100.64.2.0/24`) và chỉ nói chuyện qua dải đó: bên gọi đi ra bằng **private NAT gateway**, bên nhận đón bằng **Application Load Balancer**.

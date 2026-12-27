# Add IPv6 support for your VPC

> Nguồn: **Amazon VPC User Guide — Add IPv6 support for your VPC**
> <https://docs.aws.amazon.com/vpc/latest/userguide/vpc-migrate-ipv6-add.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Bước 1: Liên kết IPv6 CIDR block với VPC và các subnet](#1-bước-1-liên-kết-ipv6-cidr-block-với-vpc-và-các-subnet)
2. [Bước 2: Cập nhật route table](#2-bước-2-cập-nhật-route-table)
3. [Bước 3: Cập nhật quy tắc security group](#3-bước-3-cập-nhật-quy-tắc-security-group)
4. [Bước 4: Gán địa chỉ IPv6 cho các instance](#4-bước-4-gán-địa-chỉ-ipv6-cho-các-instance)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bảng sau cho cái nhìn tổng quan về quy trình bật IPv6 cho VPC.

| Bước | Ghi chú |
| --- | --- |
| [Bước 1: Liên kết IPv6 CIDR block với VPC và các subnet](#vpc-migrate-ipv6-cidr) | Liên kết một IPv6 CIDR block do Amazon cung cấp hoặc BYOIP với VPC và với các subnet. |
| [Bước 2: Cập nhật route table](#vpc-migrate-ipv6-routes) | Cập nhật route table để định tuyến IPv6 traffic. Với public subnet, tạo một route đưa toàn bộ IPv6 traffic từ subnet tới internet gateway. Với private subnet, tạo một route đưa toàn bộ IPv6 traffic hướng ra internet từ subnet tới egress-only internet gateway. |
| [Bước 3: Cập nhật quy tắc security group](#vpc-migrate-ipv6-sg-rules) | Cập nhật quy tắc security group để có các quy tắc cho địa chỉ IPv6. Nhờ đó IPv6 traffic có thể đi vào và đi ra các instance. Nếu bạn đã tạo quy tắc network ACL tùy chỉnh để kiểm soát traffic vào và ra subnet, bạn phải thêm quy tắc cho IPv6 traffic. |
| [Bước 4: Gán địa chỉ IPv6 cho các instance](#vpc-migrate-assign-ipv6-address) | Gán địa chỉ IPv6 cho các instance từ dải địa chỉ IPv6 của subnet. |

---

<a id="vpc-migrate-ipv6-cidr"></a>

## 1. Bước 1: Liên kết IPv6 CIDR block với VPC và các subnet

**📘 Theo docs AWS**

Bạn có thể liên kết một IPv6 CIDR block với VPC, rồi liên kết một CIDR block `/64` thuộc dải đó với mỗi subnet.

**Liên kết IPv6 CIDR block với VPC**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Your VPCs**.
1. Chọn VPC của bạn.
1. Chọn **Actions**, **Edit CIDRs** rồi chọn **Add new IPv6 CIDR**.
1. Chọn một trong các tùy chọn sau, rồi chọn **Select CIDR**:
   - **Amazon-provided IPv6 CIDR block** – Dùng một IPv6 CIDR block từ pool địa chỉ IPv6 của Amazon. Với **Network Border Group**, chọn group mà từ đó AWS quảng bá địa chỉ IP.
   - **IPAM-allocated IPv6 CIDR block** – Dùng một IPv6 CIDR block từ [IPAM pool](https://docs.aws.amazon.com/vpc/latest/ipam/how-it-works-ipam.html). Chọn IPAM pool và IPv6 CIDR block.
   - **IPv6 CIDR owned by me** – Dùng một IPv6 CIDR block từ IPv6 address pool của bạn ([BYOIP](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/ec2-byoip.html)). Chọn IPv6 address pool và IPv6 CIDR block.
1. Chọn **Close**.

**Liên kết IPv6 CIDR block với subnet**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Subnets**.
1. Chọn một subnet.
1. Chọn **Actions**, **Edit IPv6 CIDRs** rồi chọn **Add IPv6 CIDR**.
1. Sửa CIDR block nếu cần (ví dụ, thay `00`).
1. Chọn **Save**.
1. Lặp lại quy trình này cho các subnet khác trong VPC.

Để biết thêm thông tin, xem [IPv6 VPC CIDR blocks](04-01-vpc-cidr-blocks.md#vpc-sizing-ipv6).

---

<a id="vpc-migrate-ipv6-routes"></a>

## 2. Bước 2: Cập nhật route table

**📘 Theo docs AWS**

Khi bạn liên kết một IPv6 CIDR block với VPC, AWS tự động thêm một local route vào mỗi route table của VPC để cho phép IPv6 traffic bên trong VPC.

Bạn phải cập nhật route table của các public subnet để các instance (chẳng hạn web server) dùng được internet gateway cho IPv6 traffic. Bạn cũng phải cập nhật route table của các private subnet để các instance (chẳng hạn database instance) dùng được egress-only internet gateway cho IPv6 traffic, vì NAT gateway không hỗ trợ IPv6.

**Cập nhật route table cho public subnet**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Subnets**. Chọn public subnet. Ở tab **Route table**, chọn ID của route table để mở trang chi tiết của route table.
1. Chọn route table. Ở tab **Routes**, chọn **Edit routes**.
1. Chọn **Add route**. Chọn `::/0` cho **Destination**. Chọn ID của internet gateway cho **Target**.
1. Chọn **Save changes**.

**Cập nhật route table cho private subnet**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Egress-only internet gateways**. Chọn **Create egress only internet gateway**. Chọn VPC của bạn ở **VPC**, rồi chọn **Create egress only internet gateway**.

   Để biết thêm thông tin, xem [Enable outbound IPv6 traffic using an egress-only internet gateway](../07%20-%20Connect%20your%20VPC/07-02-00-egress-only-internet-gateway.md).
1. Trong navigation pane, chọn **Subnets**. Chọn private subnet. Ở tab **Route table**, chọn ID của route table để mở trang chi tiết của route table.
1. Chọn route table. Ở tab **Routes**, chọn **Edit routes**.
1. Chọn **Add route**. Chọn `::/0` cho **Destination**. Chọn ID của egress-only internet gateway cho **Target**.
1. Chọn **Save changes**.

> **Lưu ý**
>
> Một route table không thể có cùng một destination (::/0) trỏ đồng thời tới cả internet gateway và egress-only internet gateway. Nếu bạn nhận được thông báo lỗi "There are existing ipv6 routes with next hop as internet Gateway" khi cấu hình egress-only internet gateway, trước tiên bạn phải gỡ route IPv6 đang trỏ tới internet gateway rồi mới thêm route tới egress-only internet gateway.

Để biết thêm thông tin, xem [Example routing options](../06%20-%20Subnets/06-05-05-route-table-options.md).

**💡 Giải thích thêm**

- `::/0` là "mọi địa chỉ IPv6". Public subnet trỏ nó tới **internet gateway**; private subnet trỏ nó tới **egress-only internet gateway**.

---

<a id="vpc-migrate-ipv6-sg-rules"></a>

## 3. Bước 3: Cập nhật quy tắc security group

**📘 Theo docs AWS**

Để các instance gửi và nhận được traffic qua IPv6, bạn phải cập nhật quy tắc security group để có các quy tắc cho địa chỉ IPv6. Ví dụ, trong ví dụ ở trên, bạn có thể cập nhật security group của web server (`sg-11aa22bb11aa22bb1`) để thêm các quy tắc cho phép truy cập inbound HTTP, HTTPS và SSH từ các địa chỉ IPv6. Bạn không cần thay đổi gì ở quy tắc inbound của security group cho database; quy tắc cho phép mọi giao tiếp từ `sg-11aa22bb11aa22bb1` đã bao gồm giao tiếp IPv6.

**Cập nhật quy tắc inbound của security group**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Security groups** rồi chọn security group của web server.
1. Ở tab **Inbound rules**, chọn **Edit inbound rules**.
1. Với mỗi quy tắc cho phép IPv4 traffic, chọn **Add rule** và cấu hình quy tắc để cho phép IPv6 traffic tương ứng. Ví dụ, để thêm quy tắc cho phép toàn bộ HTTP traffic qua IPv6, chọn **HTTP** cho **Type** và `::/0` cho **Source**.
1. Khi thêm quy tắc xong, chọn **Save rules**.

**Cập nhật quy tắc outbound của security group**

Khi bạn liên kết một IPv6 CIDR block với VPC, AWS tự động thêm vào các security group của VPC một quy tắc outbound cho phép toàn bộ IPv6 traffic. Tuy nhiên, nếu bạn đã sửa các quy tắc outbound ban đầu của security group, quy tắc này không được tự động thêm, và bạn phải thêm các quy tắc outbound tương đương cho IPv6 traffic.

<a id="vpc-migrate-ipv6-nacl-rules"></a>

**Cập nhật quy tắc network ACL**

Khi bạn liên kết một IPv6 CIDR block với VPC, AWS tự động thêm quy tắc vào default network ACL để cho phép IPv6 traffic. Tuy nhiên, nếu bạn đã sửa default network ACL hoặc đã tạo network ACL tùy chỉnh, bạn phải tự thêm quy tắc cho IPv6 traffic. Để biết thêm thông tin, xem [Add and delete rules](../09%20-%20Security/09-06-05-create-network-acl.md#Rules).

**💡 Giải thích thêm**

- Quy tắc tham chiếu **CIDR IPv4** thì cần thêm bản IPv6 tương ứng. Quy tắc tham chiếu **security group khác** thì tự động gồm cả IPv6.

---

<a id="vpc-migrate-assign-ipv6-address"></a>

## 4. Bước 4: Gán địa chỉ IPv6 cho các instance

**📘 Theo docs AWS**

Mọi instance type thế hệ hiện tại đều hỗ trợ IPv6. Nếu instance type của bạn không hỗ trợ IPv6, bạn phải đổi sang một instance type được hỗ trợ trước khi gán được địa chỉ IPv6. Quy trình cần dùng phụ thuộc vào việc instance type mới có tương thích với instance type hiện tại hay không. Để biết thêm thông tin, xem [Change the instance type](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/ec2-instance-resize.html) trong *Amazon EC2 User Guide*. Nếu phải khởi chạy instance từ một AMI mới để hỗ trợ IPv6, bạn có thể gán địa chỉ IPv6 cho instance trong lúc khởi chạy.

Sau khi đã xác nhận instance type hỗ trợ IPv6, bạn có thể gán địa chỉ IPv6 cho instance bằng Amazon EC2 console. Địa chỉ IPv6 được gán cho network interface chính (ví dụ eth0) của instance. Để biết thêm thông tin, xem [Assign an IPv6 address to an instance](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/using-instance-addressing.html#assign-ipv6-address) trong *Amazon EC2 User Guide*.

Bạn có thể kết nối tới instance bằng địa chỉ IPv6 của nó. Để biết thêm thông tin, xem [Connect to your Linux instance using an SSH client](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/connect-linux-inst-ssh.html#connect-linux-inst-sshClient) trong *Amazon EC2 User Guide*.

Nếu bạn khởi chạy instance bằng AMI của một phiên bản hệ điều hành hiện hành, instance đã được cấu hình cho IPv6. Nếu không ping được một địa chỉ IPv6 từ instance, hãy xem tài liệu của hệ điều hành để cấu hình IPv6.

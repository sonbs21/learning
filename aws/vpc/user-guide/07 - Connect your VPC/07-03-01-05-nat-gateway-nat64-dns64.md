# DNS64 and NAT64

> Nguồn: **Amazon VPC User Guide — DNS64 and NAT64**
> <https://docs.aws.amazon.com/vpc/latest/userguide/nat-gateway-nat64-dns64.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [DNS64 là gì?](#1-dns64-là-gì)
2. [NAT64 là gì?](#2-nat64-là-gì)
3. [Cấu hình DNS64 và NAT64](#3-cấu-hình-dns64-và-nat64)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

NAT gateway hỗ trợ dịch địa chỉ mạng từ IPv6 sang IPv4, thường gọi là NAT64. NAT64 giúp các tài nguyên AWS dùng IPv6 giao tiếp với tài nguyên IPv4 trong cùng VPC hoặc VPC khác, trong mạng on-premises hoặc qua internet. Bạn có thể dùng NAT64 cùng DNS64 trên Amazon Route 53 Resolver, hoặc dùng DNS64 server của riêng bạn.

---

<a id="nat-gateway-dns64-what-is"></a>

## 1. DNS64 là gì?

**📘 Theo docs AWS**

Các workload IPv6-only chạy trong VPC chỉ gửi và nhận được gói tin mạng IPv6. Nếu không có DNS64, một truy vấn DNS cho dịch vụ IPv4-only sẽ trả về một địa chỉ đích IPv4, và dịch vụ IPv6-only của bạn không giao tiếp được với nó. Để lấp khoảng trống giao tiếp này, bạn có thể bật DNS64 cho một subnet, và nó áp dụng cho mọi tài nguyên AWS trong subnet đó. Với DNS64, Amazon Route 53 Resolver tra DNS record của dịch vụ bạn truy vấn và làm một trong các việc sau:

- Nếu record chứa một địa chỉ IPv6, nó trả về record gốc và kết nối được thiết lập qua IPv6 mà không cần dịch.
- Nếu không có địa chỉ IPv6 nào liên kết với đích trong DNS record, Route 53 Resolver tổng hợp ra một địa chỉ bằng cách gắn prefix `/96` phổ biến, định nghĩa trong RFC6052 (`64:ff9b::/96`), vào trước địa chỉ IPv4 trong record.

  Dịch vụ IPv6-only của bạn gửi các gói tin mạng tới địa chỉ IPv6 được tổng hợp. Sau đó bạn định tuyến traffic này qua NAT gateway; NAT gateway thực hiện việc dịch cần thiết trên traffic để các dịch vụ IPv6 trong subnet truy cập được các dịch vụ IPv4 bên ngoài subnet đó.

Bạn có thể bật hoặc tắt DNS64 trên một subnet bằng lệnh [modify-subnet-attribute](https://docs.aws.amazon.com/cli/latest/reference/ec2/modify-subnet-attribute.html) của AWS CLI, hoặc bằng VPC console bằng cách chọn một subnet rồi chọn **Actions** > **Edit subnet settings**.

---

<a id="nat-gateway-nat64-what-is"></a>

## 2. NAT64 là gì?

**📘 Theo docs AWS**

NAT64 cho phép các dịch vụ IPv6-only trong Amazon VPC giao tiếp với các dịch vụ IPv4-only trong cùng VPC (ở các subnet khác) hoặc các VPC được kết nối, trong mạng on-premises hoặc qua internet.

NAT64 tự động có sẵn trên các NAT gateway đang có hoặc trên mọi NAT gateway mới bạn tạo. Đây không phải tính năng bạn bật hay tắt. Subnet chứa NAT gateway không cần là subnet dual-stack để NAT64 hoạt động.

Sau khi bạn bật DNS64, nếu dịch vụ IPv6-only gửi các gói tin mạng tới một địa chỉ IPv6 được tổng hợp qua NAT gateway, điều sau xảy ra:

- Từ prefix `64:ff9b::/96`, NAT gateway nhận ra đích ban đầu là IPv4 và dịch các gói tin IPv6 sang IPv4 bằng cách thay:
  - IPv6 nguồn bằng private IP của chính nó; địa chỉ này được internet gateway dịch thành địa chỉ Elastic IP.
  - IPv6 đích thành IPv4 bằng cách cắt bỏ prefix `64:ff9b::/96`.
- NAT gateway gửi các gói tin IPv4 đã dịch tới đích qua internet gateway, virtual private gateway hoặc transit gateway, và khởi tạo một kết nối.
- Host IPv4-only gửi lại các gói tin phản hồi IPv4. Sau khi kết nối được thiết lập, NAT gateway chấp nhận các gói tin phản hồi IPv4 từ các host bên ngoài.
- Các gói tin phản hồi IPv4 có đích là NAT gateway; NAT gateway nhận các gói tin và giải NAT bằng cách thay IP của nó (IP đích) bằng địa chỉ IPv6 của host và gắn lại `64:ff9b::/96` vào trước địa chỉ IPv4 nguồn. Gói tin sau đó đi tới host theo local route.

Bằng cách này, NAT gateway cho phép các workload IPv6-only trong một subnet giao tiếp với các dịch vụ IPv4-only bên ngoài subnet.

**💡 Giải thích thêm**

- **DNS64** lo phần **tên**: biến địa chỉ IPv4 thành một địa chỉ IPv6 "giả" có prefix `64:ff9b::/96`.
- **NAT64** lo phần **gói tin**: thấy prefix đó thì dịch gói IPv6 thành IPv4 và ngược lại.
- Thiếu một trong hai thì dịch vụ IPv6-only vẫn không nói chuyện được với dịch vụ IPv4-only.

---

<a id="nat-gateway-nat64-dns64-walkthrough"></a>

## 3. Cấu hình DNS64 và NAT64

**📘 Theo docs AWS**

Làm theo các bước trong phần này để cấu hình DNS64 và NAT64 nhằm cho phép giao tiếp với các dịch vụ IPv4-only.

<a id="nat-gateway-nat64-dns64-walkthrough-internet"></a>

### 3.1. Cho phép giao tiếp với các dịch vụ IPv4-only trên internet bằng AWS CLI

Nếu bạn có một subnet chứa các workload IPv6-only cần giao tiếp với các dịch vụ IPv4-only bên ngoài subnet, ví dụ này cho thấy cách cho phép các dịch vụ IPv6-only đó giao tiếp với các dịch vụ IPv4-only trên internet.

Trước tiên bạn nên cấu hình một NAT gateway trong một public subnet (tách khỏi subnet chứa các workload IPv6-only). Ví dụ, subnet chứa NAT gateway nên có một route `0.0.0.0/0` trỏ tới internet gateway.

Hoàn thành các bước sau để các dịch vụ IPv6-only này kết nối được với các dịch vụ IPv4-only trên internet:

1. Thêm ba route sau vào route table của subnet chứa các workload IPv6-only:
   - Route IPv4 (nếu có) trỏ tới NAT gateway.
   - Route `64:ff9b::/96` trỏ tới NAT gateway. Route này cho phép traffic từ các workload IPv6-only có đích là các dịch vụ IPv4-only được định tuyến qua NAT gateway.
   - Route IPv6 `::/0` trỏ tới egress-only internet gateway (hoặc internet gateway).

   Lưu ý rằng trỏ `::/0` tới internet gateway sẽ cho phép các host IPv6 bên ngoài (ngoài VPC) khởi tạo kết nối qua IPv6.

   ```
   aws ec2 create-route --route-table-id rtb-34056078 --destination-cidr-block
   0.0.0.0/0 --nat-gateway-id nat-05dba92075d71c408
   ```

   ```
   aws ec2 create-route --route-table-id rtb-34056078 --destination-ipv6-cidr-block
   64:ff9b::/96 --nat-gateway-id nat-05dba92075d71c408
   ```

   ```
   aws ec2 create-route --route-table-id rtb-34056078 --destination-ipv6-cidr-block
   ::/0 --egress-only-internet-gateway-id eigw-c0a643a9
   ```

1. Bật khả năng DNS64 trong subnet chứa các workload IPv6-only.

   ```
   aws ec2 modify-subnet-attribute --subnet-id subnet-1a2b3c4d --enable-dns64
   ```

Giờ đây, các tài nguyên trong private subnet có thể thiết lập kết nối stateful với cả các dịch vụ IPv4 và IPv6 trên internet. Cấu hình security group và NACL phù hợp để cho phép traffic egress và ingress tới `64:ff9b::/96`.

<a id="nat-gateway-nat64-dns64-walkthrough-on-prem"></a>

### 3.2. Cho phép giao tiếp với các dịch vụ IPv4-only trong môi trường on-premises

Amazon Route 53 Resolver cho phép bạn chuyển tiếp truy vấn DNS từ VPC tới mạng on-premises và ngược lại. Bạn có thể làm điều này như sau:

- Bạn tạo một Route 53 Resolver outbound endpoint trong VPC và gán cho nó các địa chỉ IPv4 mà bạn muốn Route 53 Resolver chuyển tiếp truy vấn từ đó. Với DNS resolver on-premises của bạn, đây là các địa chỉ IP nơi truy vấn DNS xuất phát, do đó phải là địa chỉ IPv4.
- Bạn tạo một hoặc nhiều quy tắc chỉ định tên miền của các truy vấn DNS mà bạn muốn Route 53 Resolver chuyển tiếp tới các resolver on-premises. Bạn cũng chỉ định địa chỉ IPv4 của các resolver on-premises.
- Khi đã thiết lập Route 53 Resolver outbound endpoint, bạn cần bật DNS64 trên subnet chứa các workload IPv6-only. Bạn cũng cần định tuyến mọi dữ liệu có đích là mạng on-premises qua một NAT gateway.

DNS64 hoạt động như thế nào với các đích IPv4-only trong mạng on-premises:

1. Bạn gán một địa chỉ IPv4 cho Route 53 Resolver outbound endpoint trong VPC.
1. Truy vấn DNS từ dịch vụ IPv6 của bạn đi tới Route 53 Resolver qua IPv6. Route 53 Resolver đối chiếu truy vấn với quy tắc chuyển tiếp và lấy được địa chỉ IPv4 của resolver on-premises.
1. Route 53 Resolver chuyển gói tin truy vấn từ IPv6 sang IPv4 và chuyển tiếp nó tới outbound endpoint. Mỗi địa chỉ IP của endpoint đại diện cho một ENI chuyển tiếp request tới địa chỉ IPv4 on-premises của DNS resolver.
1. Resolver on-premises gửi gói tin phản hồi qua IPv4 ngược lại qua outbound endpoint tới Route 53 Resolver.
1. Giả sử truy vấn được thực hiện từ một subnet đã bật DNS64, Route 53 Resolver làm hai việc:
   1. Kiểm tra nội dung gói tin phản hồi. Nếu record có địa chỉ IPv6, nó giữ nguyên nội dung; nếu chỉ chứa một IPv4 record, nó tổng hợp thêm một IPv6 record bằng cách gắn `64:ff9b::/96` vào trước địa chỉ IPv4.
   1. Đóng gói lại nội dung và gửi tới dịch vụ trong VPC qua IPv6.

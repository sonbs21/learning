# Subnet route tables

> Nguồn: **Amazon VPC User Guide — Subnet route tables**
> <https://docs.aws.amazon.com/vpc/latest/userguide/subnet-route-tables.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Route](#1-route)
2. [Main route table](#2-main-route-table)
3. [Custom route table](#3-custom-route-table)
4. [Liên kết subnet với route table](#4-liên-kết-subnet-với-route-table)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

VPC có một router ngầm định, và bạn dùng route table để kiểm soát network traffic được chuyển tới đâu. Mỗi subnet trong VPC phải liên kết với một route table, là bảng kiểm soát định tuyến cho subnet đó (subnet route table). Bạn có thể liên kết tường minh một subnet với một route table cụ thể. Nếu không, subnet được liên kết ngầm định với main route table. Tại một thời điểm, một subnet chỉ có thể liên kết với một route table, nhưng bạn có thể liên kết nhiều subnet với cùng một subnet route table.

---

<a id="route-table-routes"></a>

## 1. Route

**📘 Theo docs AWS**

Mỗi route trong bảng chỉ định một destination và một target. Ví dụ, để subnet truy cập được internet qua internet gateway, thêm route sau vào subnet route table. Destination của route là `0.0.0.0/0`, đại diện cho mọi địa chỉ IPv4. Target là internet gateway gắn với VPC.

| Destination | Target |
| --- | --- |
| 0.0.0.0/0 | *igw-id* |

CIDR block của IPv4 và IPv6 được xử lý riêng. Ví dụ, một route có destination CIDR là `0.0.0.0/0` không tự động bao gồm mọi địa chỉ IPv6. Bạn phải tạo một route có destination CIDR là `::/0` cho mọi địa chỉ IPv6.

Nếu thường xuyên tham chiếu cùng một tập CIDR block trên nhiều tài nguyên AWS, bạn có thể tạo một [customer-managed prefix list](../04%20-%20IP%20addressing/04-04-00-managed-prefix-lists.md) để gom chúng lại. Sau đó, bạn có thể chỉ định prefix list làm destination trong entry của route table.

Mọi route table đều chứa một local route để giao tiếp bên trong VPC. Route này mặc định được thêm vào mọi route table. Nếu VPC có nhiều hơn một IPv4 CIDR block, các route table chứa một local route cho mỗi IPv4 CIDR block. Nếu bạn đã liên kết một IPv6 CIDR block với VPC, các route table chứa một local route cho IPv6 CIDR block đó. Bạn có thể [thay thế hoặc khôi phục](06-05-10-replace-local-route-target.md) target của từng local route khi cần.

<a id="route-table-rule-considerations"></a>

**Quy tắc và các điểm cần cân nhắc**

- Bạn có thể thêm vào route table một route cụ thể hơn local route. Destination phải khớp với toàn bộ IPv4 hoặc IPv6 CIDR block của một subnet trong VPC. Target phải là NAT gateway, network interface hoặc Gateway Load Balancer endpoint.
- Nếu route table có nhiều route, AWS dùng route cụ thể nhất khớp với traffic (longest prefix match) để quyết định cách định tuyến traffic.
- Bạn không thể thêm route tới các địa chỉ IPv4 khớp chính xác hoặc là tập con của dải sau: 169.254.168.0/22. Dải này nằm trong không gian địa chỉ link-local và được dành riêng cho các dịch vụ AWS. Ví dụ, Amazon EC2 dùng các địa chỉ trong dải này cho những dịch vụ chỉ truy cập được từ EC2 instance, chẳng hạn Instance Metadata Service (IMDS) và Amazon DNS server. Bạn có thể dùng một CIDR block lớn hơn nhưng chồng lấn với 169.254.168.0/22, tuy nhiên các gói tin có đích là địa chỉ trong 169.254.168.0/22 sẽ không được chuyển tiếp.
- Bạn không thể thêm route tới các địa chỉ IPv6 khớp chính xác hoặc là tập con của dải sau: fd00:ec2::/32. Dải này nằm trong không gian unique local address (ULA) và được dành riêng cho các dịch vụ AWS. Ví dụ, Amazon EC2 dùng các địa chỉ trong dải này cho những dịch vụ chỉ truy cập được từ EC2 instance, chẳng hạn Instance Metadata Service (IMDS) và Amazon DNS server. Bạn có thể dùng một CIDR block lớn hơn nhưng chồng lấn với fd00:ec2::/32, tuy nhiên các gói tin có đích là địa chỉ trong fd00:ec2::/32 sẽ không được chuyển tiếp.
- Bạn có thể thêm middlebox appliance vào các đường định tuyến của VPC. Để biết thêm thông tin, xem [Routing for a middlebox appliance](06-05-05-route-table-options.md#route-tables-appliance-routing).

**Ví dụ**

Trong ví dụ sau, giả sử VPC có cả một IPv4 CIDR block và một IPv6 CIDR block. Traffic IPv4 và IPv6 được xử lý riêng, như trong route table sau.

| Destination | Target |
| --- | --- |
| 10.0.0.0/16 | Local |
| 2001:db8:1234:1a00::/56 | Local |
| 172.31.0.0/16 | pcx-11223344556677889 |
| 0.0.0.0/0 | igw-12345678901234567 |
| ::/0 | eigw-aabbccddee1122334 |

- Traffic IPv4 cần định tuyến bên trong VPC (10.0.0.0/16) do Local route đảm nhận.
- Traffic IPv6 cần định tuyến bên trong VPC (2001:db8:1234:1a00::/56) do Local route đảm nhận.
- Route cho 172.31.0.0/16 gửi traffic tới một peering connection.
- Route cho toàn bộ traffic IPv4 (0.0.0.0/0) gửi traffic tới một internet gateway. Do đó, toàn bộ traffic IPv4, trừ traffic bên trong VPC và traffic tới peering connection, được định tuyến tới internet gateway.
- Route cho toàn bộ traffic IPv6 (::/0) gửi traffic tới một egress-only internet gateway. Do đó, toàn bộ traffic IPv6, trừ traffic bên trong VPC, được định tuyến tới egress-only internet gateway.

**💡 Giải thích thêm**

- Đọc một route như một câu: "traffic đi tới **destination** thì gửi qua **target**". Nhiều câu cùng khớp thì câu có destination **hẹp nhất** thắng.

---

<a id="main-route-table"></a>

## 2. Main route table

**📘 Theo docs AWS**

Khi bạn tạo VPC, nó tự động có một main route table. Khi một subnet không có route table nào liên kết tường minh, main route table được dùng mặc định. Trên trang **Route tables** trong Amazon VPC console, bạn có thể xem main route table của một VPC bằng cách tìm **Yes** ở cột **Main**.

Theo mặc định, khi bạn tạo nondefault VPC, main route table chỉ chứa một local route. Nếu bạn [Create a VPC](../05%20-%20Virtual%20private%20clouds/05-04-create-vpc.md) và chọn một NAT gateway, Amazon VPC tự động thêm các route cho gateway vào main route table.

Các quy tắc sau áp dụng cho main route table:

- Bạn có thể thêm, gỡ và sửa route trong main route table.
- Bạn không thể xóa main route table.
- Bạn không thể đặt một gateway route table làm main route table.
- Bạn có thể thay thế main route table bằng cách liên kết một custom route table với một subnet.
- Bạn có thể liên kết tường minh một subnet với main route table, kể cả khi nó đã được liên kết ngầm định.

  Bạn có thể muốn làm vậy nếu định đổi bảng nào là main route table. Khi bạn đổi main route table, mặc định cho các subnet mới, hoặc cho những subnet không liên kết tường minh với route table nào khác, cũng đổi theo. Để biết thêm thông tin, xem [Replace the main route table](06-05-08-Route_Replacing_Main_Table.md).

---

<a id="custom-route-tables"></a>

## 3. Custom route table

**📘 Theo docs AWS**

Theo mặc định, một route table chứa một local route để giao tiếp bên trong VPC. Nếu bạn [Create a VPC](../05%20-%20Virtual%20private%20clouds/05-04-create-vpc.md) và chọn một public subnet, Amazon VPC tạo một custom route table và thêm một route trỏ tới internet gateway. Một cách bảo vệ VPC là để main route table ở trạng thái mặc định ban đầu. Sau đó, liên kết tường minh mỗi subnet mới bạn tạo với một trong các custom route table bạn đã tạo. Điều này đảm bảo bạn kiểm soát tường minh cách mỗi subnet định tuyến traffic.

Bạn có thể thêm, gỡ và sửa route trong custom route table. Bạn chỉ có thể xóa một custom route table nếu nó không có liên kết nào.

---

<a id="route-table-assocation"></a>

## 4. Liên kết subnet với route table

**📘 Theo docs AWS**

Mỗi subnet trong VPC phải liên kết với một route table. Một subnet có thể liên kết tường minh với custom route table, hoặc liên kết ngầm định hay tường minh với main route table. Để biết thêm về cách xem các liên kết giữa subnet và route table, xem [Determine the explicit associations](06-05-07-WorkWithRouteTables.md#Route_Which_Associations).

Subnet nằm trong VPC liên kết với Outposts có thể có thêm một loại target là local gateway. Đây là khác biệt duy nhất về định tuyến so với subnet không thuộc Outposts.

**Ví dụ 1: Liên kết subnet ngầm định và tường minh**

Sơ đồ sau cho thấy định tuyến của một VPC có internet gateway, virtual private gateway, một public subnet và một VPN-only subnet.

![Private subnet liên kết với main route table và public subnet liên kết với custom route table.](https://docs.aws.amazon.com/vpc/latest/userguide/images/subnet-association.png)

Route table A là một custom route table được liên kết tường minh với public subnet. Nó có một route gửi toàn bộ traffic tới internet gateway, và chính điều này khiến subnet trở thành public subnet.

| Destination | Target |
| --- | --- |
| *VPC CIDR* | Local |
| 0.0.0.0/0 | *igw-id* |

Route table B là main route table. Nó được liên kết ngầm định với private subnet. Nó có một route gửi toàn bộ traffic tới virtual private gateway, nhưng không có route tới internet gateway, và chính điều này khiến subnet trở thành VPN-only subnet. Nếu bạn tạo một subnet khác trong VPC này mà không liên kết custom route table, subnet đó cũng sẽ được liên kết ngầm định với route table này vì nó là main route table.

| Destination | Target |
| --- | --- |
| *VPC CIDR* | Local |
| 0.0.0.0/0 | *vgw-id* |

**Ví dụ 2: Thay thế main route table**

Bạn có thể muốn thay đổi main route table. Để tránh gián đoạn traffic, AWS khuyến nghị thử các thay đổi route bằng một custom route table trước. Khi đã hài lòng với kết quả thử, bạn có thể thay main route table bằng bảng tùy chỉnh mới.

Sơ đồ sau cho thấy hai subnet và hai route table. Subnet A được liên kết ngầm định với route table A, là main route table. Subnet B được liên kết ngầm định với route table A. Route table B, một custom route table, không liên kết với subnet nào.

![Hai subnet liên kết ngầm định với route table A, là main route table.](https://docs.aws.amazon.com/vpc/latest/userguide/images/replace-route-table-initial.png)

Để thay main route table, bắt đầu bằng cách tạo liên kết tường minh giữa subnet B và route table B. Kiểm thử route table B.

![Subnet B giờ liên kết tường minh với route table B, một custom route table.](https://docs.aws.amazon.com/vpc/latest/userguide/images/replace-route-table-step1.png)

Sau khi đã kiểm thử route table B, đặt nó làm main route table. Subnet B vẫn có liên kết tường minh với route table B. Còn subnet A giờ có liên kết ngầm định với route table B, vì route table B là main route table mới. Route table A không còn liên kết với subnet nào.

![Subnet A liên kết với main route table B và subnet B liên kết với route table B.](https://docs.aws.amazon.com/vpc/latest/userguide/images/replace-route-table-step2.png)

(Tùy chọn) Nếu bạn hủy liên kết subnet B khỏi route table B, vẫn còn liên kết ngầm định giữa subnet B và route table B. Nếu không cần route table A nữa, bạn có thể xóa nó.

![Cả hai subnet đều liên kết ngầm định với route table B.](https://docs.aws.amazon.com/vpc/latest/userguide/images/replace-route-table-step3.png)

**💡 Giải thích thêm**

- **Tường minh** (explicit): bạn tự gán subnet vào bảng. **Ngầm định** (implicit): bạn không gán gì, nên subnet dùng main route table. Đổi main route table thì mọi subnet ngầm định đổi theo.

# Update your route tables for a VPC peering connection

> Nguồn: **Amazon VPC Peering Guide — Update your route tables for a VPC peering connection**
> <https://docs.aws.amazon.com/vpc/latest/peering/vpc-peering-routing.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Để lưu lượng IPv4 private đi được giữa các instance trong các VPC được peer, bạn phải thêm một route vào route table liên kết với subnet của cả hai instance. Destination của route là CIDR block (hoặc một phần của CIDR block) của VPC peer, còn target là ID của VPC peering connection. Để biết thêm thông tin, xem [Configure route tables](https://docs.aws.amazon.com/vpc/latest/userguide/VPC_Route_Tables.html) trong *Amazon VPC User Guide*.

Dưới đây là ví dụ về các route table cho phép giao tiếp giữa các instance trong hai VPC được peer, VPC A và VPC B. Mỗi bảng có một local route và một route gửi lưu lượng dành cho VPC peer tới VPC peering connection.

| Route table | Destination | Target |
| --- | --- | --- |
| **VPC A** | *VPC A CIDR* | Local |
|  | *VPC B CIDR* | pcx-*11112222* |
| **VPC B** | *VPC B CIDR* | Local |
|  | *VPC A CIDR* | pcx-*11112222* |

Tương tự, nếu các VPC trong VPC peering connection có IPv6 CIDR block liên kết, bạn có thể thêm các route cho phép giao tiếp với VPC peer qua IPv6.

Để biết thêm về các cấu hình route table được hỗ trợ cho VPC peering connection, xem [Common VPC peering connection configurations](../04%20-%20Common%20VPC%20peering%20configurations/04-00-peering-configurations.md).

**Các lưu ý**

- Nếu bạn có một VPC peer với nhiều VPC có IPv4 CIDR block chồng lấn hoặc trùng nhau, đảm bảo route table được cấu hình để tránh gửi lưu lượng phản hồi từ VPC của bạn tới nhầm VPC. AWS hiện không hỗ trợ unicast reverse path forwarding trong VPC peering connection, tức cơ chế kiểm tra IP nguồn của packet và định tuyến packet trả lời về lại nguồn. Để biết thêm thông tin, xem [Routing for response traffic](../04%20-%20Common%20VPC%20peering%20configurations/04-02-peering-configurations-partial-access.md#peering-incorrect-response-routing).
- Tài khoản của bạn có [quota](https://docs.aws.amazon.com/vpc/latest/userguide/amazon-vpc-limits.html) về số mục bạn có thể thêm cho mỗi route table. Nếu số VPC peering connection trong VPC vượt quota về số mục của một route table, hãy cân nhắc dùng nhiều subnet, mỗi subnet liên kết với một custom route table.
- Bạn có thể thêm route cho một VPC peering connection đang ở trạng thái `pending-acceptance`. Tuy nhiên, route đó có trạng thái `blackhole` và không có tác dụng cho tới khi VPC peering connection ở trạng thái `active`.

**Để thêm route IPv4 cho VPC peering connection**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Route tables**.
1. Chọn checkbox bên cạnh route table liên kết với subnet chứa instance của bạn.

   Nếu không có route table nào liên kết tường minh với subnet đó, main route table của VPC được liên kết ngầm định với subnet.
1. Chọn **Actions**, **Edit routes**.
1. Chọn **Add route**.
1. Với **Destination**, nhập dải địa chỉ IPv4 mà lưu lượng mạng trong VPC peering connection phải được chuyển tới. Bạn có thể chỉ định toàn bộ IPv4 CIDR block của VPC peer, một dải cụ thể, hoặc một địa chỉ IPv4 riêng lẻ, chẳng hạn địa chỉ IP của instance cần giao tiếp. Ví dụ, nếu CIDR block của VPC peer là `10.0.0.0/16`, bạn có thể chỉ định một phần là `10.0.0.0/24`, hoặc một địa chỉ IP cụ thể là `10.0.0.7/32`.
1. Với **Target**, chọn VPC peering connection.
1. Chọn **Save changes**.

Chủ sở hữu của VPC peer cũng phải hoàn thành các bước này để thêm một route chuyển lưu lượng trở lại VPC của bạn qua VPC peering connection.

Nếu bạn có các tài nguyên ở những AWS Region khác nhau dùng địa chỉ IPv6, bạn có thể tạo một inter-Region peering connection. Sau đó bạn có thể thêm một route IPv6 để các tài nguyên giao tiếp với nhau.

**Để thêm route IPv6 cho VPC peering connection**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Route tables**.
1. Chọn checkbox bên cạnh route table liên kết với subnet chứa instance của bạn.

   > **Lưu ý**
   >
   > Nếu bạn không có route table nào liên kết với subnet đó, chọn main route table của VPC, vì khi đó subnet dùng route table này theo mặc định.
1. Chọn **Actions**, **Edit routes**.
1. Chọn **Add route**.
1. Với **Destination**, nhập dải địa chỉ IPv6 của VPC peer. Bạn có thể chỉ định toàn bộ IPv6 CIDR block của VPC peer, một dải cụ thể, hoặc một địa chỉ IPv6 riêng lẻ. Ví dụ, nếu CIDR block của VPC peer là `2001:db8:1234:1a00::/56`, bạn có thể chỉ định một phần là `2001:db8:1234:1a00::/64`, hoặc một địa chỉ IP cụ thể là `2001:db8:1234:1a00::123/128`.
1. Với **Target**, chọn VPC peering connection.
1. Chọn **Save changes**.

Để biết thêm thông tin, xem [Route tables](https://docs.aws.amazon.com/vpc/latest/userguide/VPC_Route_Tables.html) trong *Amazon VPC User Guide*.

**Để thêm hoặc thay thế route bằng command line**

- [create-route](https://docs.aws.amazon.com/cli/latest/reference/ec2/create-route.html) và [replace-route](https://docs.aws.amazon.com/cli/latest/reference/ec2/replace-route.html) (AWS CLI)
- [New-EC2Route](https://docs.aws.amazon.com/powershell/latest/reference/items/New-EC2Route.html) và [Set-EC2Route](https://docs.aws.amazon.com/powershell/latest/reference/items/Set-EC2Route.html) (AWS Tools for Windows PowerShell)

**💡 Giải thích thêm**

- **Route phải có ở cả hai phía.** Thiếu một phía thì lưu lượng tới nơi được nhưng không có đường về.
- **Local** trong bảng là đường đi bên trong chính VPC đó; **pcx-…** là ID của VPC peering connection.

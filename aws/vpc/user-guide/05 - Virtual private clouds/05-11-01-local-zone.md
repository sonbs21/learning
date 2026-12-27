# Subnets in AWS Local Zones

> Nguồn: **Amazon VPC User Guide — Subnets in AWS Local Zones**
> <https://docs.aws.amazon.com/vpc/latest/userguide/local-zone.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Các điểm cần cân nhắc với internet gateway](#1-các-điểm-cần-cân-nhắc-với-internet-gateway)
2. [Truy cập Local Zone bằng Direct Connect gateway](#2-truy-cập-local-zone-bằng-direct-connect-gateway)
3. [Kết nối subnet của Local Zone với transit gateway](#3-kết-nối-subnet-của-local-zone-với-transit-gateway)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

AWS Local Zones cho phép bạn đặt tài nguyên gần người dùng hơn, và kết nối liền mạch tới toàn bộ dịch vụ trong AWS Region bằng các API và bộ công cụ quen thuộc. Khi bạn tạo một subnet trong Local Zone, bạn mở rộng VPC tới Local Zone đó.

Để dùng Local Zone, bạn làm theo quy trình sau:

- Đăng ký sử dụng (opt in) Local Zone.
- Tạo một subnet trong Local Zone.
- Khởi chạy tài nguyên trong subnet của Local Zone, để ứng dụng ở gần người dùng hơn.

Sơ đồ sau minh họa một VPC ở Region US West (Oregon) (`us-west-2`) trải trên các Availability Zone và một Local Zone.

![Một VPC với các Availability Zone và một Local Zone.](https://docs.aws.amazon.com/vpc/latest/userguide/images/region-with-lzs.png)

Khi tạo VPC, bạn có thể chọn gán cho VPC một tập địa chỉ public IP do Amazon cung cấp. Bạn cũng có thể đặt một network border group cho các địa chỉ để giới hạn chúng trong group đó. Khi bạn đặt network border group, các địa chỉ IP không thể di chuyển giữa các network border group. Network traffic của Local Zone đi thẳng ra internet hoặc tới các point-of-presence (PoP) mà không đi qua Region mẹ của Local Zone, nhờ đó truy cập được compute có độ trễ thấp. Để xem danh sách đầy đủ các Local Zone và Region mẹ tương ứng, xem [Available Local Zones](https://docs.aws.amazon.com/local-zones/latest/ug/available-local-zones.html) trong *AWS Local Zones User Guide*.

Các quy tắc sau áp dụng cho Local Zone:

- Subnet của Local Zone theo cùng các quy tắc định tuyến như subnet của Availability Zone, gồm route table, security group và network ACL.
- Outbound internet traffic rời Local Zone ngay từ Local Zone.
- Bạn phải cấp phát địa chỉ public IP để dùng trong Local Zone. Khi cấp phát địa chỉ, bạn có thể chỉ định vị trí mà từ đó địa chỉ IP được quảng bá. AWS gọi vị trí này là network border group, và bạn có thể đặt tham số này để giới hạn các địa chỉ trong vị trí đó. Sau khi cấp phát địa chỉ IP, bạn không thể di chuyển chúng giữa Local Zone và Region mẹ (ví dụ từ `us-west-2-lax-1a` sang `us-west-2`).
- Nếu Local Zone hỗ trợ IPv6, bạn có thể yêu cầu các địa chỉ IPv6 do Amazon cung cấp và liên kết chúng với network border group cho một VPC mới hoặc đang có. Để xem danh sách các Local Zone hỗ trợ IPv6, xem [Considerations](https://docs.aws.amazon.com/local-zones/latest/ug/how-local-zones-work.html#considerations) trong *AWS Local Zones User Guide*.
- Bạn không thể tạo VPC endpoint trong subnet của Local Zone.

Để biết thêm về cách làm việc với Local Zone, xem [AWS Local Zones User Guide](https://docs.aws.amazon.com/local-zones/latest/ug/).

---

<a id="internet-gateway-local-zone-considerations"></a>

## 1. Các điểm cần cân nhắc với internet gateway

**📘 Theo docs AWS**

Hãy lưu ý các thông tin sau khi dùng internet gateway (ở Region mẹ) trong Local Zone:

- Bạn có thể dùng internet gateway trong Local Zone với địa chỉ Elastic IP hoặc địa chỉ public IP do Amazon tự động gán. Địa chỉ Elastic IP bạn liên kết phải thuộc network border group của Local Zone. Để biết thêm thông tin, xem [Associate Elastic IP addresses with resources in your VPC](../07%20-%20Connect%20your%20VPC/07-04-00-vpc-eips.md).

  Bạn không thể liên kết một địa chỉ Elastic IP được đặt cho Region.
- Địa chỉ Elastic IP dùng trong Local Zone có cùng quota như địa chỉ Elastic IP trong một Region. Để biết thêm thông tin, xem [Elastic IP addresses](../13%20-%20Quotas/13-00-amazon-vpc-limits.md#vpc-limits-eips).
- Bạn có thể dùng internet gateway trong các route table liên kết với tài nguyên của Local Zone. Để biết thêm thông tin, xem [Routing to an internet gateway](../06%20-%20Subnets/06-05-05-route-table-options.md#route-tables-internet-gateway).

---

<a id="access-local-zone"></a>

## 2. Truy cập Local Zone bằng Direct Connect gateway

**📘 Theo docs AWS**

Xét kịch bản bạn muốn một data center on-premises truy cập các tài nguyên trong Local Zone. Bạn dùng một virtual private gateway của VPC liên kết với Local Zone để kết nối tới một Direct Connect gateway. Direct Connect gateway kết nối tới một Direct Connect location trong một Region. Data center on-premises có một kết nối Direct Connect tới Direct Connect location đó.

> **Lưu ý**
>
> Traffic có đích là một subnet trong Local Zone, đi bằng Direct Connect, không đi qua Region mẹ của Local Zone. Thay vào đó, traffic đi theo đường ngắn nhất tới Local Zone. Điều này giảm độ trễ và giúp ứng dụng phản hồi nhanh hơn.

Bạn cấu hình các tài nguyên sau cho mô hình này:

- Một virtual private gateway cho VPC liên kết với subnet của Local Zone. Bạn có thể xem VPC của subnet trên trang chi tiết subnet trong Amazon VPC console, hoặc dùng lệnh [describe-subnets](https://docs.aws.amazon.com/cli/latest/reference/ec2/describe-subnets.html).

  Để biết cách tạo virtual private gateway, xem [Create a target gateway](https://docs.aws.amazon.com/vpn/latest/s2svpn/SetUpVPNConnections.html#vpn-create-target-gateway) trong *AWS Site-to-Site VPN User Guide*.
- Một kết nối Direct Connect. Để có độ trễ tốt nhất, AWS khuyến nghị dùng Direct Connect location gần nhất với Local Zone mà bạn sẽ mở rộng subnet tới.

  Để biết cách đặt một kết nối, xem [Cross connects](https://docs.aws.amazon.com/directconnect/latest/UserGuide/Colocation.html#cross-connect-us-west-1) trong *Direct Connect User Guide*.
- Một Direct Connect gateway. Để biết cách tạo Direct Connect gateway, xem [Create a Direct Connect gateway](https://docs.aws.amazon.com/directconnect/latest/UserGuide/direct-connect-gateways-intro.html#create-direct-connect-gateway) trong *Direct Connect User Guide*.
- Một liên kết virtual private gateway (association) để kết nối VPC với Direct Connect gateway. Để biết cách tạo liên kết này, xem [Associating and disassociating virtual private gateways](https://docs.aws.amazon.com/directconnect/latest/UserGuide/virtualgateways.html#associate-vgw-with-direct-connect-gateway) trong *Direct Connect User Guide*.
- Một private virtual interface trên kết nối từ Direct Connect location tới data center on-premises. Để biết cách tạo, xem [Creating a private virtual interface to the Direct Connect gateway](https://docs.aws.amazon.com/directconnect/latest/UserGuide/virtualgateways.html#create-private-vif-for-gateway) trong *Direct Connect User Guide*.

---

<a id="connect-local-zone-tgw"></a>

## 3. Kết nối subnet của Local Zone với transit gateway

**📘 Theo docs AWS**

Bạn không thể tạo transit gateway attachment cho một subnet trong Local Zone. Sơ đồ sau cho thấy cách cấu hình mạng để các subnet trong Local Zone kết nối tới transit gateway thông qua Availability Zone mẹ. Tạo các subnet trong Local Zone và các subnet trong Availability Zone mẹ. Kết nối các subnet trong Availability Zone mẹ với transit gateway, rồi tạo một route trong route table của mỗi VPC, đưa traffic có đích là CIDR của VPC kia tới network interface của transit gateway attachment.

> **Lưu ý**
>
> Traffic có đích là một subnet trong Local Zone và xuất phát từ transit gateway sẽ đi qua Region mẹ trước.

![Từ Local Zone tới transit gateway.](https://docs.aws.amazon.com/vpc/latest/userguide/images/lz-tgw.png)

Tạo các tài nguyên sau cho kịch bản này:

- Một subnet trong mỗi Availability Zone mẹ. Để biết thêm thông tin, xem [Create a subnet](../06%20-%20Subnets/06-01-create-subnets.md).
- Một transit gateway. Để biết thêm thông tin, xem [Create a transit gateway](https://docs.aws.amazon.com/vpc/latest/tgw/tgw-transit-gateways.html#create-tgw) trong *Amazon VPC Transit Gateways*.
- Một transit gateway attachment cho mỗi VPC, dùng Availability Zone mẹ. Để biết thêm thông tin, xem [Create a transit gateway attachment to a VPC](https://docs.aws.amazon.com/vpc/latest/tgw/tgw-vpc-attachments.html#create-vpc-attachment) trong *Amazon VPC Transit Gateways*.
- Một transit gateway route table liên kết với transit gateway attachment. Để biết thêm thông tin, xem [Transit gateway route tables](https://docs.aws.amazon.com/vpc/latest/tgw/tgw-route-tables.html) trong *Amazon VPC Transit Gateways*.
- Với mỗi VPC, một entry trong subnet route table của các subnet Local Zone, có destination là CIDR của VPC kia và target là ID network interface của transit gateway attachment. Để tìm network interface của transit gateway attachment, hãy tìm ID của transit gateway attachment trong phần mô tả của các network interface. Để biết thêm thông tin, xem [Routing for a transit gateway](../06%20-%20Subnets/06-05-05-route-table-options.md#route-tables-tgw).

Sau đây là route table ví dụ cho VPC 1.

| Destination | Target |
| --- | --- |
| *VPC 1 CIDR* | *local* |
| *VPC 2 CIDR* | *vpc1-attachment-network-interface-id* |

Sau đây là route table ví dụ cho VPC 2.

| Destination | Target |
| --- | --- |
| *VPC 2 CIDR* | *local* |
| *VPC 1 CIDR* | *vpc2-attachment-network-interface-id* |

Sau đây là ví dụ về transit gateway route table. CIDR block của mỗi VPC được propagate vào transit gateway route table.

| CIDR | Attachment | Route type |
| --- | --- | --- |
| *VPC 1 CIDR* | *Attachment for VPC 1* | propagated |
| *VPC 2 CIDR* | *Attachment for VPC 2* | propagated |

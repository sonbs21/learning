# Manage subnet route tables

> Nguồn: **Amazon VPC User Guide — Manage subnet route tables**
> <https://docs.aws.amazon.com/vpc/latest/userguide/WorkWithRouteTables.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Xác định route table của một subnet](#1-xác-định-route-table-của-một-subnet)
2. [Xác định các liên kết tường minh](#2-xác-định-các-liên-kết-tường-minh)
3. [Thêm, sửa và gỡ route](#3-thêm-sửa-và-gỡ-route)
4. [Bật hoặc tắt route propagation](#4-bật-hoặc-tắt-route-propagation)
5. [Đổi route table của một subnet](#5-đổi-route-table-của-một-subnet)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Dùng các quy trình sau để quản lý định tuyến của VPC bằng route table.

---

<a id="SubnetRouteTables"></a>

## 1. Xác định route table của một subnet

**📘 Theo docs AWS**

Bạn có thể xác định subnet liên kết với route table nào bằng cách xem chi tiết subnet trong Amazon VPC console.

**Xác định route table của subnet bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Subnets**.
1. Chọn subnet.
1. Chọn tab **Route table** để xem thông tin về route table và các route của nó. Để xác định liên kết có phải tới main route table hay không, và liên kết đó có tường minh hay không, xem [Xác định các liên kết tường minh](#Route_Which_Associations).

---

<a id="Route_Which_Associations"></a>

## 2. Xác định các liên kết tường minh

**📘 Theo docs AWS**

Bạn có thể xác định có bao nhiêu và những subnet hoặc gateway nào liên kết tường minh với một route table.

Main route table có thể có các liên kết subnet tường minh và ngầm định. Custom route table chỉ có liên kết tường minh.

Subnet không liên kết tường minh với route table nào thì có liên kết ngầm định với main route table. Bạn có thể liên kết tường minh một subnet với main route table. Để xem ví dụ về lý do nên làm vậy, xem [Replace the main route table](06-05-08-Route_Replacing_Main_Table.md).

**Xác định các subnet được liên kết tường minh bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Route tables**.
1. Xem cột **Explicit subnet association** để xác định các subnet được liên kết tường minh, và cột **Main** để xác định đây có phải main route table hay không.
1. Chọn route table rồi chọn tab **Subnet associations**.
1. Các subnet ở mục **Explicit subnet associations** được liên kết tường minh với route table. Các subnet ở mục **Subnets without explicit associations** thuộc cùng VPC với route table nhưng không liên kết với route table nào, nên chúng được liên kết ngầm định với main route table của VPC.

**Xác định các gateway được liên kết tường minh bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Route tables**.
1. Chọn route table rồi chọn tab **Edge associations**.

**Mô tả một hoặc nhiều route table và xem các liên kết của nó bằng AWS CLI**

Dùng lệnh [describe-route-tables](https://docs.aws.amazon.com/cli/latest/reference/ec2/describe-route-tables.html).

---

<a id="AddRemoveRoutes"></a>

## 3. Thêm, sửa và gỡ route

**📘 Theo docs AWS**

Bạn có thể thêm, sửa và xóa route trong các route table.

Để biết thêm về cách làm việc với static route cho kết nối Site-to-Site VPN, xem [Editing Static Routes for a Site-to-Site VPN Connection](https://docs.aws.amazon.com/vpn/latest/s2svpn/SetUpVPNConnections.html#vpn-edit-static-routes) trong *AWS Site-to-Site VPN User Guide*.

**Các điểm cần cân nhắc**

- Bạn chỉ có thể sửa những route do bạn thêm.
- Khi bạn sửa hoặc xóa một route, các kết nối đang có dùng route đó bị ảnh hưởng. Các kết nối dùng route khác không bị ảnh hưởng.
- Có quota về số route bạn có thể thêm vào mỗi route table. Để biết thêm thông tin, xem [Amazon VPC quotas](../13%20-%20Quotas/13-00-amazon-vpc-limits.md).

**Cập nhật route của route table bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Route tables**, rồi chọn route table.
1. Chọn **Actions**, **Edit routes**.
1. Để thêm một route, chọn **Add route**. Với **Destination**, nhập một dải địa chỉ IP, một địa chỉ IP đơn lẻ, hoặc ID của một prefix list. Với **Target**, chọn loại tài nguyên rồi nhập ID của tài nguyên.
1. Để sửa một route, nhập destination CIDR block hoặc prefix list ID mới rồi chọn một target.
1. Để xóa một route, chọn **Remove**.
1. Chọn **Save changes**.

**Cập nhật route của route table bằng AWS CLI**

Nếu bạn thêm route bằng công cụ dòng lệnh hoặc API, destination CIDR block tự động được sửa về dạng chuẩn (canonical form). Ví dụ, nếu bạn chỉ định `100.68.0.18/18` làm CIDR block, AWS tạo một route có destination CIDR block là `100.68.0.0/18`.

- [create-route](https://docs.aws.amazon.com/cli/latest/reference/ec2/create-route.html)
- [replace-route](https://docs.aws.amazon.com/cli/latest/reference/ec2/replace-route.html)
- [delete-route](https://docs.aws.amazon.com/cli/latest/reference/ec2/delete-route.html)

---

<a id="EnableDisableRouteProp"></a>

## 4. Bật hoặc tắt route propagation

**📘 Theo docs AWS**

Route propagation cho phép virtual private gateway tự động propagate route vào các route table. Nghĩa là bạn không cần tự thêm hay gỡ các route VPN.

Để hoàn thành quy trình này, bạn phải có một virtual private gateway.

Để biết thêm thông tin, xem [Site-to-Site VPN routing options](https://docs.aws.amazon.com/vpn/latest/s2svpn/VPNRoutingTypes.html) trong *Site-to-Site VPN User Guide*.

**Bật hoặc tắt route propagation bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Route tables**, rồi chọn route table.
1. Chọn **Actions**, **Edit route propagation**.
1. Tích hoặc bỏ tích checkbox **Enable** bên cạnh virtual private gateway.
1. Chọn **Save**.

**Bật hoặc tắt route propagation bằng AWS CLI**

- [enable-vgw-route-propagation](https://docs.aws.amazon.com/cli/latest/reference/ec2/enable-vgw-route-propagation.html)
- [disable-vgw-route-propagation](https://docs.aws.amazon.com/cli/latest/reference/ec2/disable-vgw-route-propagation.html)

---

<a id="ChangeRouteTable"></a>

## 5. Đổi route table của một subnet

**📘 Theo docs AWS**

Bạn có thể đổi liên kết route table của một subnet.

Khi bạn đổi route table, các kết nối đang có trong subnet bị ngắt, trừ khi route table mới chứa một route cho cùng traffic đó tới cùng target.

**Đổi liên kết route table của subnet bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Subnets**, rồi chọn subnet.
1. Từ tab **Route table**, chọn **Edit route table association**.
1. Với **Route table ID**, chọn route table mới.
1. Chọn **Save**.

**Đổi route table liên kết với subnet bằng AWS CLI**

Dùng lệnh [replace-route-table-association](https://docs.aws.amazon.com/cli/latest/reference/ec2/replace-route-table-association.html).

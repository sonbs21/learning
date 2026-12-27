# Create a route table for your VPC

> Nguồn: **Amazon VPC User Guide — Create a route table for your VPC**
> <https://docs.aws.amazon.com/vpc/latest/userguide/create-vpc-route-table.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Tạo route table](#1-tạo-route-table)
2. [Thêm route vào route table](#2-thêm-route-vào-route-table)
3. [Liên kết subnet với route table](#3-liên-kết-subnet-với-route-table)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Hoàn thành các tác vụ sau để tạo và cấu hình một custom route table cho VPC. Theo mặc định, route table mới chứa các local route cho phép giao tiếp bên trong VPC. Bạn có thể thêm route để chuyển network traffic tới các target cụ thể dựa trên dải địa chỉ IP đích.

Để áp các route của route table cho một subnet cụ thể, bạn phải liên kết route table với subnet đó. Một route table có thể liên kết với nhiều subnet. Tuy nhiên, tại một thời điểm một subnet chỉ có thể liên kết với một route table. Subnet nào không liên kết tường minh với bảng nào thì mặc định được liên kết ngầm định với main route table.

Bạn có thể hủy liên kết một subnet khỏi route table. Cho đến khi bạn liên kết subnet đó với một route table khác, nó được liên kết ngầm định với main route table.

> **Lưu ý**
>
> Có quota về số route table bạn có thể tạo cho mỗi VPC. Cũng có quota về số route bạn có thể thêm vào mỗi route table. Để biết thêm thông tin, xem [Amazon VPC quotas](../13%20-%20Quotas/13-00-amazon-vpc-limits.md).

---

<a id="CustomRouteTable"></a>

## 1. Tạo route table

**📘 Theo docs AWS**

**Tạo route table bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Route tables**.
1. Chọn **Create route table**.
1. (Tùy chọn) Với **Name**, nhập tên cho route table.
1. Với **VPC**, chọn VPC của bạn.
1. (Tùy chọn) Để thêm tag, chọn **Add new tag** rồi nhập tag key và tag value.
1. Chọn **Create route table**.

**Tạo route table bằng AWS CLI**

Dùng lệnh [create-route-table](https://docs.aws.amazon.com/cli/latest/reference/ec2/create-route-table.html).

---

<a id="AddRoutes"></a>

## 2. Thêm route vào route table

**📘 Theo docs AWS**

**Thêm route vào route table bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Route tables**, rồi chọn route table.
1. Chọn **Actions**, **Edit routes**.
1. Chọn **Add route**.
1. Với **Destination**, nhập một trong các giá trị sau:
   - Một dải địa chỉ IP - Ví dụ, 192.168.0.0/16
   - Một địa chỉ IP đơn lẻ - Ví dụ, 192.168.10.1/32
   - ID của một prefix list - Ví dụ, pl-0abcdef1234567890
1. Với **Target**, chọn một loại tài nguyên (ví dụ network interface) rồi nhập ID của tài nguyên (ví dụ eni-11223344556677889).
1. Chọn **Save changes**.

**Thêm route vào route table bằng AWS CLI**

Dùng lệnh [create-route](https://docs.aws.amazon.com/cli/latest/reference/ec2/create-route.html).

---

<a id="AssociateSubnet"></a>

## 3. Liên kết subnet với route table

**📘 Theo docs AWS**

**Liên kết route table với subnet bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Route tables**, rồi chọn route table.
1. Ở tab **Subnet associations**, chọn **Edit subnet associations**.
1. Tích checkbox của subnet cần liên kết với route table.
1. Chọn **Save associations**.

**Liên kết hoặc hủy liên kết subnet với route table bằng AWS CLI**

- [associate-route-table](https://docs.aws.amazon.com/cli/latest/reference/ec2/associate-route-table.html)
- [disassociate-route-table](https://docs.aws.amazon.com/cli/latest/reference/ec2/disassociate-route-table.html)

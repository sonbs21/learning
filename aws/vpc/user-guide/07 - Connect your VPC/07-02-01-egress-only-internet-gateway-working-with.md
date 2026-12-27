# Add egress-only internet access to a subnet

> Nguồn: **Amazon VPC User Guide — Add egress-only internet access to a subnet**
> <https://docs.aws.amazon.com/vpc/latest/userguide/egress-only-internet-gateway-working-with.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Tạo egress-only internet gateway](#1-tạo-egress-only-internet-gateway)
2. [Tạo custom route table](#2-tạo-custom-route-table)
3. [Xóa egress-only internet gateway](#3-xóa-egress-only-internet-gateway)
4. [Tổng quan dòng lệnh](#4-tổng-quan-dòng-lệnh)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Các tác vụ sau mô tả cách tạo một egress-only (outbound) internet gateway cho private subnet và cấu hình định tuyến cho subnet.

---

<a id="egress-only-internet-gateway-create"></a>

## 1. Tạo egress-only internet gateway

**📘 Theo docs AWS**

Bạn có thể tạo egress-only internet gateway cho VPC bằng Amazon VPC console.

**Tạo egress-only internet gateway**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Egress Only Internet Gateways**.
1. Chọn **Create Egress Only Internet Gateway**.
1. (Tùy chọn) Thêm hoặc gỡ tag.

   [Thêm tag] Chọn **Add new tag** và làm như sau:
   - Với **Key**, nhập tên key.
   - Với **Value**, nhập giá trị của key.

   [Gỡ tag] Chọn **Remove** ở bên phải Key và Value của tag.
1. Chọn VPC để tạo egress-only internet gateway trong đó.
1. Chọn **Create**.

---

<a id="egress-only-internet-gateway-routing"></a>

## 2. Tạo custom route table

**📘 Theo docs AWS**

Để gửi traffic có đích bên ngoài VPC tới egress-only internet gateway, bạn phải tạo một custom route table, thêm một route gửi traffic tới gateway, rồi liên kết nó với subnet.

**Tạo custom route table và thêm route tới egress-only internet gateway**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Route Tables**, **Create route table**.
1. Trong hộp thoại **Create route table**, có thể đặt tên cho route table, rồi chọn VPC và chọn **Create route table**.
1. Chọn custom route table vừa tạo. Khung chi tiết hiển thị các tab để làm việc với route, association và route propagation của nó.
1. Ở tab **Routes**, chọn **Edit routes**, chỉ định `::/0` trong ô **Destination**, chọn ID của egress-only internet gateway trong danh sách **Target**, rồi chọn **Save changes**.
1. Ở tab **Subnet associations**, chọn **Edit subnet associations**, rồi tích checkbox của subnet. Chọn **Save**.

Hoặc, bạn có thể thêm route vào một route table đang có đã liên kết với subnet. Chọn route table đang có, rồi làm theo bước 5 và 6 ở trên để thêm route cho egress-only internet gateway.

Để biết thêm về route table, xem [Configure route tables](../06%20-%20Subnets/06-05-00-VPC_Route_Tables.md).

---

<a id="egress-only-internet-gateway-delete"></a>

## 3. Xóa egress-only internet gateway

**📘 Theo docs AWS**

Nếu không còn cần egress-only internet gateway, bạn có thể xóa nó. Mọi route trong route table trỏ tới egress-only internet gateway đã xóa vẫn ở trạng thái `blackhole` cho đến khi bạn tự xóa hoặc cập nhật route đó.

**Xóa egress-only internet gateway**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Egress Only Internet Gateways**, rồi chọn egress-only internet gateway.
1. Chọn **Delete**.
1. Chọn **Delete Egress Only Internet Gateway** trong hộp thoại xác nhận.

---

<a id="egress-only-internet-gateway-api-cli"></a>

## 4. Tổng quan dòng lệnh

**📘 Theo docs AWS**

Bạn có thể thực hiện các tác vụ mô tả trên trang này bằng dòng lệnh.

**Tạo egress-only internet gateway**

- [create-egress-only-internet-gateway](https://docs.aws.amazon.com/cli/latest/reference/ec2/create-egress-only-internet-gateway.html) (AWS CLI)
- [New-EC2EgressOnlyInternetGateway](https://docs.aws.amazon.com/powershell/latest/reference/items/New-EC2EgressOnlyInternetGateway.html) (AWS Tools for Windows PowerShell)

**Mô tả egress-only internet gateway**

- [describe-egress-only-internet-gateways](https://docs.aws.amazon.com/cli/latest/reference/ec2/describe-egress-only-internet-gateways.html) (AWS CLI)
- [Get-EC2EgressOnlyInternetGatewayList](https://docs.aws.amazon.com/powershell/latest/reference/items/Get-EC2EgressOnlyInternetGatewayList.html) (AWS Tools for Windows PowerShell)

**Xóa egress-only internet gateway**

- [delete-egress-only-internet-gateway](https://docs.aws.amazon.com/cli/latest/reference/ec2/delete-egress-only-internet-gateway.html) (AWS CLI)
- [Remove-EC2EgressOnlyInternetGateway](https://docs.aws.amazon.com/powershell/latest/reference/items/Remove-EC2EgressOnlyInternetGateway.html) (AWS Tools for Windows PowerShell)

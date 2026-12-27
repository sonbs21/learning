# Create a VPC peering connection

> Nguồn: **Amazon VPC Peering Guide — Create a VPC peering connection**
> <https://docs.aws.amazon.com/vpc/latest/peering/create-vpc-peering-connection.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Điều kiện cần có](#1-điều-kiện-cần-có)
2. [Tạo peering connection bằng console](#2-tạo-peering-connection-bằng-console)
3. [Tạo peering connection bằng command line](#3-tạo-peering-connection-bằng-command-line)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Để tạo VPC peering connection, trước hết tạo một request để peer với VPC khác. Để kích hoạt request, chủ sở hữu accepter VPC phải chấp nhận request. Các peering connection sau được hỗ trợ:

- Giữa các VPC trong cùng tài khoản và cùng Region
- Giữa các VPC trong cùng tài khoản và khác Region
- Giữa các VPC khác tài khoản và cùng Region
- Giữa các VPC khác tài khoản và khác Region

Với inter-Region VPC peering connection, request phải được tạo từ Region của requester VPC, và phải được chấp nhận từ Region của accepter VPC. Để biết thêm thông tin, xem [Accept or reject a VPC peering connection](03-02-accept-vpc-peering-connection.md).

---

<a id="vpc-peering-connection-prerequisites"></a>

## 1. Điều kiện cần có

**📘 Theo docs AWS**

- Xem lại các [giới hạn](../02%20-%20How%20peering%20connections%20work/02-00-vpc-peering-basics.md#vpc-peering-limitations) của VPC peering connection.
- Đảm bảo các VPC không có IPv4 CIDR block chồng lấn. Nếu chúng chồng lấn, trạng thái của VPC peering connection lập tức chuyển sang `failed`. Giới hạn này áp dụng kể cả khi các VPC có IPv6 CIDR block riêng biệt.

---

<a id="create-vpc-peering-connection-console"></a>

## 2. Tạo peering connection bằng console

**📘 Theo docs AWS**

Dùng quy trình sau để tạo VPC peering connection.

**Để tạo peering connection bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Peering connections**.
1. Chọn **Create peering connection**.
1. (Tùy chọn) Với **Name**, chỉ định một tên cho VPC peering connection. Việc này tạo một tag có key là Name và value là giá trị bạn chỉ định.
1. Với **VPC ID (Requester)**, chọn một VPC từ tài khoản hiện tại.
1. Dưới **Select another VPC to peer with**, làm như sau:
   1. Với **Account**, để peer với một VPC trong tài khoản khác, chọn **Another account** rồi nhập account ID. Nếu không, giữ nguyên **My account**.
   1. Với **Region**, để peer với một VPC ở Region khác, chọn **Another Region** rồi chọn Region. Nếu không, giữ nguyên **This Region**.
   1. Với **VPC ID (Accepter)**, chọn một VPC từ tài khoản và Region đã chỉ định.
1. (Tùy chọn) Để thêm tag, chọn **Add new tag** rồi nhập tag key và tag value.
1. Chọn **Create peering connection**.
1. Chủ sở hữu của tài khoản accepter phải chấp nhận peering connection. Để biết thêm thông tin, xem [Accept or reject a VPC peering connection](03-02-accept-vpc-peering-connection.md).
1. Cập nhật route table của cả hai VPC để chúng giao tiếp được với nhau. Để biết thêm thông tin, xem [Update your route tables for a VPC peering connection](03-03-vpc-peering-routing.md).

---

<a id="create-vpc-peering-connection-command-line"></a>

## 3. Tạo peering connection bằng command line

**📘 Theo docs AWS**

Bạn có thể tạo VPC peering connection bằng các lệnh sau:

- [create-vpc-peering-connection](https://docs.aws.amazon.com/cli/latest/reference/ec2/create-vpc-peering-connection.html) (AWS CLI)
- [New-EC2VpcPeeringConnection](https://docs.aws.amazon.com/powershell/latest/reference/items/New-EC2VpcPeeringConnection.html) (AWS Tools for Windows PowerShell)

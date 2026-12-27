# Add internet access to a subnet

> Nguồn: **Amazon VPC User Guide — Add internet access to a subnet**
> <https://docs.aws.amazon.com/vpc/latest/userguide/working-with-igw.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Bước 1: Tạo internet gateway](#1-bước-1-tạo-internet-gateway)
2. [Bước 2: Gắn internet gateway vào VPC](#2-bước-2-gắn-internet-gateway-vào-vpc)
3. [Bước 3: Thêm route vào subnet route table](#3-bước-3-thêm-route-vào-subnet-route-table)
4. [Thêm kiểm tra firewall cho internet gateway](#4-thêm-kiểm-tra-firewall-cho-internet-gateway)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

> **Lưu ý**
>
> Bạn có thể áp dụng bảo vệ internet cho VPC bằng automated internet firewall. Một firewall được quản lý được áp ngay tại internet gateway để kiểm tra toàn bộ traffic đi vào hoặc rời các VPC, mà không phải đổi route. Để biết thêm thông tin, xem [Automated Internet Firewall](https://docs.aws.amazon.com/network-firewall/latest/developerguide/internet-gateway-firewall.html) trong *AWS Network Firewall Developer Guide*.

Phần sau mô tả cách hỗ trợ truy cập internet từ một subnet trong nondefault VPC bằng internet gateway. Bạn phải tạo internet gateway, gắn nó vào VPC và cấu hình định tuyến cho subnet.

Sau khi cấu hình truy cập internet cho subnet, bạn phải đảm bảo các tài nguyên trong subnet truy cập được internet. Ví dụ, EC2 instance phải có địa chỉ public IPv4 hoặc IPv6, và security group của instance phải cho phép traffic cụ thể tới và từ internet.

Hoặc, để cung cấp truy cập internet cho instance mà không gán địa chỉ public IP, hãy dùng thiết bị NAT. Để biết thêm thông tin, xem [NAT devices](07-03-00-vpc-nat.md).

Để gỡ bỏ truy cập internet, bạn có thể tháo internet gateway khỏi VPC rồi xóa nó. Để biết thêm thông tin, xem [Delete an internet gateway](07-01-02-delete-igw.md).

---

<a id="create-igw"></a>

## 1. Bước 1: Tạo internet gateway

**📘 Theo docs AWS**

Dùng quy trình sau để tạo internet gateway.

**Tạo internet gateway bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Internet gateways**.
1. Chọn **Create internet gateway**.
1. (Tùy chọn) Nhập tên cho internet gateway.
1. (Tùy chọn) Để thêm tag, chọn **Add new tag** rồi nhập tag key và value.
1. Chọn **Create internet gateway**.
1. (Tùy chọn) Để gắn internet gateway vào VPC ngay, chọn **Attach to a VPC** từ banner ở đầu màn hình, chọn một VPC khả dụng, rồi chọn **Attach internet gateway**. Nếu không, bạn có thể gắn internet gateway vào VPC vào lúc khác.

**Tạo internet gateway bằng dòng lệnh**

- [create-internet-gateway](https://docs.aws.amazon.com/cli/latest/reference/ec2/create-internet-gateway.html) (AWS CLI)
- [New-EC2InternetGateway](https://docs.aws.amazon.com/powershell/latest/reference/items/New-EC2InternetGateway.html) (AWS Tools for Windows PowerShell)

---

<a id="attach-igw"></a>

## 2. Bước 2: Gắn internet gateway vào VPC

**📘 Theo docs AWS**

Để dùng internet gateway, bạn phải gắn nó vào một VPC.

**Gắn internet gateway vào VPC bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Internet gateways**.
1. Tích checkbox của internet gateway.
1. Để gắn, chọn **Actions**, Attach to VPC, chọn một VPC khả dụng, rồi chọn **Attach internet gateway**.
1. Để tháo, chọn **Actions**, **Detach from VPC** rồi chọn **Detach internet gateway**. Khi được yêu cầu xác nhận, chọn **Detach internet gateway**.

**Gắn internet gateway vào VPC bằng dòng lệnh**

- [attach-internet-gateway](https://docs.aws.amazon.com/cli/latest/reference/ec2/attach-internet-gateway.html) (AWS CLI)
- [Add-EC2InternetGateway](https://docs.aws.amazon.com/powershell/latest/reference/items/Add-EC2InternetGateway.html) (AWS Tools for Windows PowerShell)

---

<a id="routing-igw"></a>

## 3. Bước 3: Thêm route vào subnet route table

**📘 Theo docs AWS**

Route table của subnet phải có một route gửi internet traffic tới internet gateway.

**Cấu hình subnet route table bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Route tables**.
1. Chọn route table của subnet. Theo mặc định, subnet dùng main route table của VPC. Hoặc, bạn có thể [tạo một route table](../06%20-%20Subnets/06-05-06-create-vpc-route-table.md#CustomRouteTable) rồi [liên kết subnet với route table mới](../06%20-%20Subnets/06-05-06-create-vpc-route-table.md#AssociateSubnet).
1. Ở tab **Routes**, chọn **Edit routes** rồi chọn **Add route**.
1. Nhập 0.0.0.0/0 cho **Destination** và chọn internet gateway cho **Target**.
1. Chọn **Save changes**.

**Cấu hình subnet route table bằng dòng lệnh**

- [create-route](https://docs.aws.amazon.com/cli/latest/reference/ec2/create-route.html) (AWS CLI)
- [New-EC2Route](https://docs.aws.amazon.com/powershell/latest/reference/items/New-EC2Route.html) (AWS Tools for Windows PowerShell)

---

<a id="igw-firewall-inspection"></a>

## 4. Thêm kiểm tra firewall cho internet gateway

**📘 Theo docs AWS**

Sau khi tạo và gắn internet gateway, bạn có thể dùng automated internet firewall để kiểm tra traffic đi vào và rời các VPC qua internet gateway, và để áp dụng network address translation (NAT) được quản lý. Bạn thiết lập và quản lý automated internet firewall tập trung trong Network Security Manager, và không phải thay đổi route table. Để biết thêm thông tin, xem [Getting started with Automated Internet Firewall](https://docs.aws.amazon.com/network-firewall/latest/developerguide/internet-gateway-firewall-getting-started.html) trong *AWS Network Firewall Developer Guide*.

> **Lưu ý**
>
> Automated internet firewall đang ở giai đoạn public preview tại mọi AWS commercial Region, trừ Europe (Milan) (eu-south-1). Trong giai đoạn preview, nó không hoạt động với Regional NAT, **noNAT** ingress routing, hoặc VPC Block Public Access kiểu ingress-only. Trong giai đoạn preview, nó cũng không thực hiện NAT64 cho traffic IPv6 có đích là IPv4. Nó cũng không hỗ trợ Amazon EC2 [Mac instance](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/ec2-mac-instances.html) hoặc các machine learning instance type sau: p4d, p4de, p6-b200, p6-b300, p6e-gb200, trn2, trn2u và g7e.

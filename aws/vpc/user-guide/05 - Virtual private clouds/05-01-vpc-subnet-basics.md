# VPC basics

> Nguồn: **Amazon VPC User Guide — VPC basics**
> <https://docs.aws.amazon.com/vpc/latest/userguide/vpc-subnet-basics.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Dải địa chỉ IP của VPC](#1-dải-địa-chỉ-ip-của-vpc)
2. [Sơ đồ VPC](#2-sơ-đồ-vpc)
3. [Tài nguyên của VPC](#3-tài-nguyên-của-vpc)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Một VPC trải trên tất cả các Availability Zone trong một Region. Sau khi tạo VPC, bạn có thể thêm một hoặc nhiều subnet trong mỗi Availability Zone. Để biết thêm thông tin, xem [Subnets for your VPC](../06%20-%20Subnets/06-00-configure-subnets.md).

---

<a id="vpc-ip-address-range"></a>

## 1. Dải địa chỉ IP của VPC

**📘 Theo docs AWS**

Khi tạo VPC, bạn chỉ định địa chỉ IP của nó như sau:

- **IPv4 only** – VPC có một IPv4 CIDR block nhưng không có IPv6 CIDR block.
- **Dual stack** – VPC có cả IPv4 CIDR block và IPv6 CIDR block.

Để biết thêm thông tin, xem [IP addressing for your VPCs and subnets](../04%20-%20IP%20addressing/04-00-vpc-ip-addressing.md).

**💡 Giải thích thêm**

- Không có lựa chọn "IPv6 only" cho **VPC**: VPC luôn có IPv4 CIDR block.

---

<a id="vpc-diagram"></a>

## 2. Sơ đồ VPC

**📘 Theo docs AWS**

Sơ đồ sau cho thấy một VPC không có thêm tài nguyên VPC nào. Để xem các cấu hình VPC ví dụ, xem [VPC examples](../11%20-%20Examples/11-00-vpc-examples-intro.md).

![Một VPC trải trên các Availability Zone trong Region của nó.](https://docs.aws.amazon.com/vpc/latest/userguide/images/vpc-diagram.png)

---

<a id="vpc-resources"></a>

## 3. Tài nguyên của VPC

**📘 Theo docs AWS**

Mỗi VPC tự động có sẵn các tài nguyên sau:

- [Default DHCP option set](05-07-01-DHCPOptionSetConcepts.md#ArchitectureDiagram)
- [Default network ACL](../09%20-%20Security/09-06-02-default-network-acl.md)
- [Default security group](../09%20-%20Security/09-05-02-default-security-group.md)
- [Main route table](../06%20-%20Subnets/06-05-02-subnet-route-tables.md#main-route-table)

Bạn có thể tạo các tài nguyên sau cho VPC:

- [Network ACL](../09%20-%20Security/09-06-00-vpc-network-acls.md)
- [Custom route table](../06%20-%20Subnets/06-05-00-VPC_Route_Tables.md)
- [Security group](../09%20-%20Security/09-05-00-vpc-security-groups.md)
- [Internet gateway](../07%20-%20Connect%20your%20VPC/07-01-00-VPC_Internet_Gateway.md)
- [NAT gateway](../07%20-%20Connect%20your%20VPC/07-03-01-00-vpc-nat-gateway.md)

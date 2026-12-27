# Inspect traffic between subnets

> Nguồn: **Amazon VPC User Guide — Inspect traffic between subnets**
> <https://docs.aws.amazon.com/vpc/latest/userguide/intra-vpc-route.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Custom route table cho subnet A](#1-custom-route-table-cho-subnet-a)
2. [Custom route table cho subnet B](#2-custom-route-table-cho-subnet-b)
3. [Main route table](#3-main-route-table)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Xét kịch bản bạn có nhiều subnet trong một VPC và muốn kiểm tra traffic giữa chúng bằng một firewall appliance. Cấu hình và cài firewall appliance trên một EC2 instance trong một subnet riêng của VPC.

Sơ đồ sau cho thấy một firewall appliance cài trên một EC2 instance trong subnet C. Appliance kiểm tra toàn bộ traffic đi từ subnet A tới subnet B (xem 1) và từ subnet B tới subnet A (xem 2).

![Kiểm tra traffic của subnet.](https://docs.aws.amazon.com/vpc/latest/userguide/images/middlebox-intra-vpc_updated.png)

Bạn dùng main route table cho VPC và subnet của middlebox. Subnet A và B mỗi subnet có một custom route table.

Middlebox routing wizard tự động thực hiện các thao tác sau:

- Tạo các route table.
- Thêm các route cần thiết vào các route table mới.
- Hủy liên kết các route table hiện tại đang liên kết với các subnet.
- Liên kết các route table do middlebox routing wizard tạo với các subnet.
- Tạo một tag cho biết nó được middlebox routing wizard tạo, và một tag cho biết ngày tạo.

Middlebox routing wizard không sửa các route table đang có của bạn. Nó tạo các route table mới, rồi liên kết chúng với tài nguyên gateway và subnet. Nếu tài nguyên của bạn đã được liên kết tường minh với các route table đang có, các route table đó trước tiên bị hủy liên kết, rồi các route table mới được liên kết với tài nguyên. Các route table đang có của bạn không bị xóa.

Nếu không dùng middlebox routing wizard, bạn phải tự cấu hình rồi gán các route table cho subnet và internet gateway.

---

<a id="subneta-route-table-table"></a>

## 1. Custom route table cho subnet A

**📘 Theo docs AWS**

Route table của subnet A có các route sau.

| Destination | Target | Mục đích |
| --- | --- | --- |
| *VPC CIDR* | Local | Local route |
| *Subnet B CIDR* | *appliance-eni* | Định tuyến traffic có đích là subnet B tới middlebox |

Khi bạn dùng middlebox routing wizard, nó gắn các tag sau vào route table:

- Key là "Origin" và value là "Middlebox wizard"
- Key là "date_created" và value là thời điểm tạo (ví dụ "2021-02-18T22:25:49.137Z")

---

<a id="subnetb-route-table-table"></a>

## 2. Custom route table cho subnet B

**📘 Theo docs AWS**

Route table của subnet B có các route sau.

| Destination | Target | Mục đích |
| --- | --- | --- |
| *VPC CIDR* | Local | Local route |
| *Subnet A CIDR* | *appliance-eni* | Định tuyến traffic có đích là subnet A tới middlebox |

Khi bạn dùng middlebox routing wizard, nó gắn các tag sau vào route table:

- Key là "Origin" và value là "Middlebox wizard"
- Key là "date_created" và value là thời điểm tạo (ví dụ "2021-02-18T22:25:49.137Z")

---

<a id="example-main-route-table"></a>

## 3. Main route table

**📘 Theo docs AWS**

Subnet C dùng main route table. Main route table có route sau.

| Destination | Target | Mục đích |
| --- | --- | --- |
| *VPC CIDR* | Local | Local route |

Khi bạn dùng middlebox routing wizard, nó gắn các tag sau vào route table:

- Key là "Origin" và value là "Middlebox wizard"
- Key là "date_created" và value là thời điểm tạo (ví dụ "2021-02-18T22:25:49.137Z")

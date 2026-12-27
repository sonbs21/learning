# Inspect traffic destined for a subnet

> Nguồn: **Amazon VPC User Guide — Inspect traffic destined for a subnet**
> <https://docs.aws.amazon.com/vpc/latest/userguide/internet-gateway-subnet.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Route table của internet gateway](#1-route-table-của-internet-gateway)
2. [Route table của subnet đích](#2-route-table-của-subnet-đích)
3. [Route table của subnet middlebox](#3-route-table-của-subnet-middlebox)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Xét kịch bản bạn có traffic đi vào VPC qua internet gateway và muốn kiểm tra toàn bộ traffic có đích là một subnet, gọi là subnet B, bằng một firewall appliance cài trên EC2 instance. Firewall appliance nên được cài và cấu hình trên một EC2 instance nằm ở subnet khác subnet B trong VPC, gọi là subnet C. Sau đó, bạn có thể dùng middlebox routing wizard để cấu hình route cho traffic giữa subnet B và internet gateway.

Middlebox routing wizard tự động thực hiện các thao tác sau:

- Tạo các route table sau:
  - Một route table cho internet gateway
  - Một route table cho subnet đích
  - Một route table cho subnet của middlebox
- Thêm các route cần thiết vào các route table mới như mô tả trong các phần sau.
- Hủy liên kết các route table hiện tại đang liên kết với internet gateway, subnet B và subnet C.
- Liên kết route table A với internet gateway (**Source** trong middlebox routing wizard), route table C với subnet C (**Middlebox** trong middlebox routing wizard), và route table B với subnet B (**Destination** trong middlebox routing wizard).
- Tạo một tag cho biết nó được middlebox routing wizard tạo, và một tag cho biết ngày tạo.

Middlebox routing wizard không sửa các route table đang có của bạn. Nó tạo các route table mới, rồi liên kết chúng với tài nguyên gateway và subnet. Nếu tài nguyên của bạn đã được liên kết tường minh với các route table đang có, các route table đó trước tiên bị hủy liên kết, rồi các route table mới được liên kết với tài nguyên. Các route table đang có của bạn không bị xóa.

Nếu không dùng middlebox routing wizard, bạn phải tự cấu hình rồi gán các route table cho subnet và internet gateway.

![Định tuyến inbound vào VPC.](https://docs.aws.amazon.com/vpc/latest/userguide/images/ingress-routing-firewall-ipv6.png)

**💡 Giải thích thêm**

Đường đi của traffic trong kịch bản này:

- **Vào**: internet → internet gateway → appliance (subnet C) → subnet B.
- **Ra**: subnet B → appliance (subnet C) → internet gateway → internet.

Mỗi chặng cần một route table riêng, nên wizard tạo **ba** bảng.

---

<a id="internet-gateway-igw-route-table"></a>

## 1. Route table của internet gateway

**📘 Theo docs AWS**

Thêm các route sau vào route table của internet gateway.

| Destination | Target | Mục đích |
| --- | --- | --- |
| *10.0.0.0/16* | Local | Local route cho IPv4 |
| *10.0.1.0/24* | *appliance-eni* | Định tuyến traffic IPv4 có đích là subnet B tới middlebox |
| *2001:db8:1234:1a00::/56* | Local | Local route cho IPv6 |
| *2001:db8:1234:1a00::/64* | *appliance-eni* | Định tuyến traffic IPv6 có đích là subnet B tới middlebox |

Có một edge association giữa internet gateway và VPC.

Khi bạn dùng middlebox routing wizard, nó gắn các tag sau vào route table:

- Key là "Origin" và value là "Middlebox wizard"
- Key là "date_created" và value là thời điểm tạo (ví dụ "2021-02-18T22:25:49.137Z")

---

<a id="internet-gateway-subnet-route-table"></a>

## 2. Route table của subnet đích

**📘 Theo docs AWS**

Thêm các route sau vào route table của subnet đích (subnet B trong sơ đồ ví dụ).

| Destination | Target | Mục đích |
| --- | --- | --- |
| *10.0.0.0/16* | Local | Local route cho IPv4 |
| 0.0.0.0/0 | *appliance-eni* | Định tuyến traffic IPv4 có đích là internet tới middlebox |
| *2001:db8:1234:1a00::/56* | Local | Local route cho IPv6 |
| ::/0 | *appliance-eni* | Định tuyến traffic IPv6 có đích là internet tới middlebox |

Có một subnet association với subnet của middlebox.

Khi bạn dùng middlebox routing wizard, nó gắn các tag sau vào route table:

- Key là "Origin" và value là "Middlebox wizard"
- Key là "date_created" và value là thời điểm tạo (ví dụ "2021-02-18T22:25:49.137Z")

---

<a id="internet-gateway-middlebox-subnet-route-table"></a>

## 3. Route table của subnet middlebox

**📘 Theo docs AWS**

Thêm các route sau vào route table của subnet middlebox (subnet C trong sơ đồ ví dụ).

| Destination | Target | Mục đích |
| --- | --- | --- |
| *10.0.0.0/16* | Local | Local route cho IPv4 |
| 0.0.0.0/0 | *igw-id* | Định tuyến traffic IPv4 tới internet gateway |
| *2001:db8:1234:1a00::/56* | Local | Local route cho IPv6 |
| ::/0 | *eigw-id* | Định tuyến traffic IPv6 tới egress-only internet gateway |

Có một subnet association với subnet đích.

Khi bạn dùng middlebox routing wizard, nó gắn các tag sau vào route table:

- Key là "Origin" và value là "Middlebox wizard"
- Key là "date_created" và value là thời điểm tạo (ví dụ "2021-02-18T22:25:49.137Z")

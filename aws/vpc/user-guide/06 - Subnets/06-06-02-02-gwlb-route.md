# Configure middlebox traffic routing and inspection in a VPC

> Nguồn: **Amazon VPC User Guide — Configure middlebox traffic routing and inspection in a VPC**
> <https://docs.aws.amazon.com/vpc/latest/userguide/gwlb-route.html>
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
2. [Route table của application subnet](#2-route-table-của-application-subnet)
3. [Route table của provider subnet](#3-route-table-của-provider-subnet)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Xét kịch bản bạn cần kiểm tra traffic đi vào VPC từ internet gateway và có đích là một subnet, bằng một nhóm security appliance được cấu hình đứng sau Gateway Load Balancer. Chủ của service consumer VPC tạo một Gateway Load Balancer endpoint trong một subnet của VPC (được đại diện bằng một endpoint network interface). Toàn bộ traffic đi vào VPC qua internet gateway trước tiên được định tuyến tới Gateway Load Balancer endpoint để kiểm tra, rồi mới được định tuyến tới application subnet. Tương tự, toàn bộ traffic rời application subnet trước tiên được định tuyến tới Gateway Load Balancer endpoint để kiểm tra, rồi mới được định tuyến ra internet.

Middlebox routing wizard tự động thực hiện các thao tác sau:

- Tạo các route table.
- Thêm các route cần thiết vào các route table mới.
- Hủy liên kết các route table hiện tại đang liên kết với các subnet.
- Liên kết các route table do middlebox routing wizard tạo với các subnet.
- Tạo một tag cho biết nó được middlebox routing wizard tạo, và một tag cho biết ngày tạo.

Middlebox routing wizard không sửa các route table đang có của bạn. Nó tạo các route table mới, rồi liên kết chúng với tài nguyên gateway và subnet. Nếu tài nguyên của bạn đã được liên kết tường minh với các route table đang có, các route table đó trước tiên bị hủy liên kết, rồi các route table mới được liên kết với tài nguyên. Các route table đang có của bạn không bị xóa.

Nếu không dùng middlebox routing wizard, bạn phải tự cấu hình rồi gán các route table cho subnet và internet gateway.

![Dùng Gateway Load Balancer endpoint để truy cập một endpoint service.](https://docs.aws.amazon.com/vpc/latest/userguide/images/vpc-endpoint-service-gwlbe.png)

---

<a id="igw-route-table-table"></a>

## 1. Route table của internet gateway

**📘 Theo docs AWS**

Route table của internet gateway có các route sau.

| Destination | Target | Mục đích |
| --- | --- | --- |
| *Consumer VPC CIDR* | Local | Local route |
| *Application subnet CIDR* | *endpoint-id* | Định tuyến traffic có đích là application subnet tới Gateway Load Balancer endpoint |

Có một edge association với gateway.

Khi bạn dùng middlebox routing wizard, nó gắn các tag sau vào route table:

- Key là "Origin" và value là "Middlebox wizard"
- Key là "date_created" và value là thời điểm tạo (ví dụ "2021-02-18T22:25:49.137Z")

---

<a id="subnet1-route-table-table"></a>

## 2. Route table của application subnet

**📘 Theo docs AWS**

Route table của application subnet có các route sau.

| Destination | Target | Mục đích |
| --- | --- | --- |
| *Consumer VPC CIDR* | Local | Local route |
| 0.0.0.0/0 | *endpoint-id* | Định tuyến traffic từ các application server tới Gateway Load Balancer endpoint trước khi được định tuyến ra internet |

Khi bạn dùng middlebox routing wizard, nó gắn các tag sau vào route table:

- Key là "Origin" và value là "Middlebox wizard"
- Key là "date_created" và value là thời điểm tạo (ví dụ "2021-02-18T22:25:49.137Z")

---

<a id="subnet2-route-table"></a>

## 3. Route table của provider subnet

**📘 Theo docs AWS**

Route table của provider subnet có các route sau.

| Destination | Target | Mục đích |
| --- | --- | --- |
| *Provider VPC CIDR* | Local | Local route. Đảm bảo traffic xuất phát từ internet được định tuyến tới các application server |
| 0.0.0.0/0 | *igw-id* | Định tuyến toàn bộ traffic tới internet gateway |

Khi bạn dùng middlebox routing wizard, nó gắn các tag sau vào route table:

- Key là "Origin" và value là "Middlebox wizard"
- Key là "date_created" và value là thời điểm tạo (ví dụ "2021-02-18T22:25:49.137Z")

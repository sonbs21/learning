# Example: Control access to instances in a subnet

> Nguồn: **Amazon VPC User Guide — Example: Control access to instances in a subnet**
> <https://docs.aws.amazon.com/vpc/latest/userguide/nacl-examples.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Quy tắc network ACL](#1-quy-tắc-network-acl)
2. [Quy tắc security group](#2-quy-tắc-security-group)
3. [Khác biệt giữa network ACL và security group](#3-khác-biệt-giữa-network-acl-và-security-group)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Trong ví dụ này, các instance trong subnet có thể giao tiếp với nhau, và truy cập được từ một máy tính từ xa đáng tin cậy để thực hiện các tác vụ quản trị. Máy tính từ xa có thể là một máy trong mạng cục bộ của bạn, như trong sơ đồ, hoặc là một instance ở subnet hoặc VPC khác. Các quy tắc network ACL của subnet, và các quy tắc security group của instance, cho phép truy cập từ địa chỉ IP của máy tính từ xa. Mọi traffic khác từ internet hoặc các mạng khác bị từ chối.

![Dùng security group kết hợp với network ACL.](https://docs.aws.amazon.com/vpc/latest/userguide/images/nacl-example-diagram.png)

Dùng network ACL cho bạn sự linh hoạt để thay đổi security group hoặc quy tắc security group của instance, trong khi vẫn dựa vào network ACL làm lớp phòng thủ dự phòng.

Ví dụ, nếu bạn vô ý cập nhật security group để cho phép inbound SSH từ mọi nơi, network ACL vẫn giới hạn truy cập chỉ từ dải địa chỉ IP của máy tính từ xa. Network ACL từ chối inbound SSH traffic từ mọi địa chỉ IP khác.

---

<a id="nacl-examples-network-acl-rules"></a>

## 1. Quy tắc network ACL

**📘 Theo docs AWS**

Sau đây là các quy tắc inbound ví dụ của network ACL liên kết với subnet. Các quy tắc này áp dụng cho mọi instance trong subnet.

| Rule \# | Type | Protocol | Dải cổng | Nguồn | Allow/Deny | Ghi chú |
| --- | --- | --- | --- | --- | --- | --- |
| 100 | SSH | TCP | 22 | *172.31.1.2/32* | ALLOW | Cho phép inbound traffic từ máy tính từ xa. |
| \* | All traffic | Tất cả | Tất cả | 0.0.0.0/0 | DENY | Từ chối mọi inbound traffic khác. |

Sau đây là các quy tắc outbound ví dụ của network ACL liên kết với subnet. Network ACL là stateless. Do đó, bạn phải có một quy tắc cho phép phản hồi cho inbound traffic.

| Rule \# | Type | Protocol | Dải cổng | Đích | Allow/Deny | Ghi chú |
| --- | --- | --- | --- | --- | --- | --- |
| 100 | Custom TCP | TCP | 1024-65535 | *172.31.1.2/32* | ALLOW | Cho phép phản hồi outbound tới máy tính từ xa. |
| \* | All traffic | Tất cả | Tất cả | 0.0.0.0/0 | DENY | Từ chối mọi outbound traffic khác. |

---

<a id="nacl-examples-security-group-rules"></a>

## 2. Quy tắc security group

**📘 Theo docs AWS**

Sau đây là các quy tắc inbound ví dụ của security group liên kết với các instance. Các quy tắc này áp dụng cho mọi instance liên kết với security group. Một user có private key của key pair liên kết với các instance có thể kết nối tới instance từ máy tính từ xa bằng SSH.

| Loại giao thức | Giao thức | Dải cổng | Nguồn | Ghi chú |
| --- | --- | --- | --- | --- |
| All traffic | Tất cả | Tất cả | *sg-1234567890abcdef0* | Cho phép giao tiếp giữa các instance liên kết với security group này. |
| SSH | TCP | 22 | *172.31.1.2/32* | Cho phép inbound SSH từ máy tính từ xa. |

Sau đây là các quy tắc outbound ví dụ của security group liên kết với các instance. Security group là stateful. Do đó, bạn không cần quy tắc cho phép phản hồi cho inbound traffic.

| Loại giao thức | Giao thức | Dải cổng | Đích | Ghi chú |
| --- | --- | --- | --- | --- |
| All traffic | Tất cả | Tất cả | *sg-1234567890abcdef0* | Cho phép giao tiếp giữa các instance liên kết với security group này. |

---

<a id="compare-security-layers"></a>

## 3. Khác biệt giữa network ACL và security group

**📘 Theo docs AWS**

Bảng sau tóm tắt các khác biệt cơ bản giữa network ACL và security group.

| Đặc điểm | Network ACL | Security group |
| --- | --- | --- |
| Cấp hoạt động | Cấp subnet | Cấp instance |
| Phạm vi | Áp dụng cho mọi instance trong các subnet liên kết | Áp dụng cho mọi instance liên kết với security group |
| Loại quy tắc | Quy tắc allow và deny | Chỉ có quy tắc allow |
| Đánh giá quy tắc | Đánh giá các quy tắc theo thứ tự tăng dần cho tới khi có quy tắc khớp với traffic | Đánh giá mọi quy tắc trước khi quyết định có cho phép traffic hay không |
| Traffic trả về | Phải được cho phép tường minh (stateless) | Tự động được cho phép (stateful) |

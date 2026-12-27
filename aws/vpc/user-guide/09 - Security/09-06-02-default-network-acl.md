# Default network ACL for a VPC

> Nguồn: **Amazon VPC User Guide — Default network ACL for a VPC**
> <https://docs.aws.amazon.com/vpc/latest/userguide/default-network-acl.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Virtual private cloud (VPC) của bạn tự động đi kèm một default network ACL. Default network ACL được cấu hình để cho phép mọi traffic vào và ra các subnet liên kết với nó. Mỗi network ACL cũng có các quy tắc mà rule number là dấu sao (\*). Các quy tắc này đảm bảo nếu một gói tin không khớp quy tắc có số nào khác, nó bị từ chối.

Bạn có thể sửa default network ACL bằng cách thêm quy tắc hoặc gỡ các quy tắc có số mặc định. Bạn không thể xóa quy tắc có rule number là dấu sao.

**Quy tắc inbound mặc định**

Bảng sau cho thấy các quy tắc inbound mặc định của default network ACL. Các quy tắc cho IPv6 chỉ được thêm nếu bạn tạo VPC có IPv6 CIDR block liên kết, hoặc liên kết một IPv6 CIDR block với VPC. Tuy nhiên, nếu bạn đã sửa các quy tắc inbound của default network ACL, AWS không thêm quy tắc cho phép mọi inbound IPv6 traffic khi bạn liên kết IPv6 block với VPC.

| Rule \# | Type | Protocol | Dải cổng | Nguồn | Allow/Deny |
| --- | --- | --- | --- | --- | --- |
| 100 | All IPv4 traffic | Tất cả | Tất cả | 0.0.0.0/0 | ALLOW |
| 101 | All IPv6 traffic | Tất cả | Tất cả | ::/0 | ALLOW |
| \* | All traffic | Tất cả | Tất cả | 0.0.0.0/0 | DENY |
| \* | All IPv6 traffic | Tất cả | Tất cả | ::/0 | DENY |

**Quy tắc outbound mặc định**

Bảng sau cho thấy các quy tắc outbound mặc định của default network ACL. Các quy tắc cho IPv6 chỉ được thêm nếu bạn tạo VPC có IPv6 CIDR block liên kết, hoặc liên kết một IPv6 CIDR block với VPC. Tuy nhiên, nếu bạn đã sửa các quy tắc outbound của default network ACL, AWS không thêm quy tắc cho phép mọi outbound IPv6 traffic khi bạn liên kết IPv6 block với VPC.

| Rule \# | Type | Protocol | Dải cổng | Đích | Allow/Deny |
| --- | --- | --- | --- | --- | --- |
| 100 | All traffic | Tất cả | Tất cả | 0.0.0.0/0 | ALLOW |
| 101 | All IPv6 traffic | Tất cả | Tất cả | ::/0 | ALLOW |
| \* | All traffic | Tất cả | Tất cả | 0.0.0.0/0 | DENY |
| \* | All IPv6 traffic | Tất cả | Tất cả | ::/0 | DENY |

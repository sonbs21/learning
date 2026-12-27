# Path MTU Discovery and network ACLs

> Nguồn: **Amazon VPC User Guide — Path MTU Discovery and network ACLs**
> <https://docs.aws.amazon.com/vpc/latest/userguide/path_mtu_discovery.html>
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

Path MTU Discovery được dùng để xác định path MTU giữa hai thiết bị. Path MTU là kích thước gói tin tối đa được hỗ trợ trên đường đi giữa host gửi và host nhận.

Với IPv4, khi một host gửi gói tin lớn hơn MTU của host nhận hoặc của một thiết bị trên đường đi, host nhận hoặc thiết bị đó loại bỏ gói tin. Sau đó nó trả về thông điệp ICMP sau: `Destination Unreachable: Fragmentation Needed and Don't Fragment was Set` (Type 3, Code 4).

Thông điệp này yêu cầu host gửi chia payload thành nhiều gói tin nhỏ hơn, rồi gửi lại chúng.

Giao thức IPv6 không hỗ trợ phân mảnh trong mạng. Khi một host gửi gói tin lớn hơn MTU của host nhận hoặc của một thiết bị trên đường đi, host nhận hoặc thiết bị đó loại bỏ gói tin. Sau đó nó trả về thông điệp ICMP sau: `ICMPv6 Packet Too Big (PTB)` (Type 2).

Thông điệp này yêu cầu host gửi chia payload thành nhiều gói tin nhỏ hơn, rồi gửi lại chúng.

Nếu maximum transmission unit (MTU) giữa các host trong các subnet khác nhau, hoặc các instance giao tiếp với peer qua internet, bạn phải thêm quy tắc network ACL sau, cả inbound và outbound. Điều này đảm bảo Path MTU Discovery hoạt động đúng và tránh mất gói tin. Chọn **Custom ICMP Rule** cho type và **Destination Unreachable**, **fragmentation required, and DF flag set** cho dải cổng (type 3, code 4). Nếu bạn dùng traceroute, cũng thêm quy tắc sau: chọn **Custom ICMP Rule** cho type và **Time Exceeded**, **TTL expired transit** cho dải cổng (type 11, code 0). Để biết thêm thông tin, xem [Network maximum transmission unit (MTU) for your EC2 instance](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/network_mtu.html) trong *Amazon EC2 User Guide*.

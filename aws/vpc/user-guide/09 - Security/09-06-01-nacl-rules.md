# Network ACL rules

> Nguồn: **Amazon VPC User Guide — Network ACL rules**
> <https://docs.aws.amazon.com/vpc/latest/userguide/nacl-rules.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Các điểm cần cân nhắc](#1-các-điểm-cần-cân-nhắc)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể thêm hoặc gỡ quy tắc của default network ACL, hoặc tạo thêm network ACL cho VPC. Khi bạn thêm hoặc gỡ quy tắc của một network ACL, các thay đổi tự động áp dụng cho các subnet liên kết với nó.

Sau đây là các phần của một quy tắc network ACL:

- **Rule number**. Các quy tắc được đánh giá bắt đầu từ quy tắc có số nhỏ nhất. Ngay khi một quy tắc khớp với traffic, nó được áp dụng bất kể quy tắc có số lớn hơn nào có thể mâu thuẫn với nó.
- **Type**. Loại traffic; ví dụ SSH. Bạn cũng có thể chỉ định mọi traffic hoặc một dải tùy chỉnh.
- **Protocol**. Bạn có thể chỉ định bất kỳ giao thức nào có protocol number tiêu chuẩn. Để biết thêm thông tin, xem [Protocol Numbers](http://www.iana.org/assignments/protocol-numbers/protocol-numbers.xhtml). Nếu chỉ định ICMP làm giao thức, bạn có thể chỉ định bất kỳ hoặc tất cả các ICMP type và code.
- **Port range**. Cổng hoặc dải cổng lắng nghe của traffic. Ví dụ, 80 cho HTTP traffic.
- **Source**. [Chỉ quy tắc inbound] Nguồn của traffic (dải CIDR).
- **Destination**. [Chỉ quy tắc outbound] Đích của traffic (dải CIDR).
- **Allow/Deny**. *Cho phép* hay *từ chối* traffic đã chỉ định.

Để xem các quy tắc ví dụ, xem [Example: Control access to instances in a subnet](09-06-08-nacl-examples.md).

---

<a id="nacl-rule-considerations"></a>

## 1. Các điểm cần cân nhắc

**📘 Theo docs AWS**

- Có các quota (còn gọi là giới hạn) về số quy tắc cho mỗi network ACL. Để biết thêm thông tin, xem [Amazon VPC quotas](../13%20-%20Quotas/13-00-amazon-vpc-limits.md).
- Khi bạn thêm hoặc xóa một quy tắc của ACL, mọi subnet liên kết với ACL đều chịu thay đổi đó. Các thay đổi có hiệu lực sau một khoảng thời gian ngắn.
- Nếu bạn thêm quy tắc bằng công cụ dòng lệnh hoặc Amazon EC2 API, dải CIDR tự động được sửa về dạng chuẩn. Ví dụ, nếu bạn chỉ định `100.68.0.18/18` làm dải CIDR, AWS tạo quy tắc với dải CIDR `100.68.0.0/18`.
- Bạn có thể muốn thêm quy tắc deny khi phải mở một dải cổng rộng, nhưng có một số cổng trong dải mà bạn muốn từ chối. Đảm bảo quy tắc deny có số nhỏ hơn quy tắc cho phép dải cổng rộng hơn.
- Nếu bạn thêm và xóa quy tắc của một network ACL cùng lúc, hãy cẩn thận. Nếu bạn xóa các quy tắc inbound hoặc outbound rồi thêm nhiều mục mới hơn mức cho phép (xem [Amazon VPC quotas](../13%20-%20Quotas/13-00-amazon-vpc-limits.md)), các mục được chọn để xóa bị gỡ và các mục mới *không được thêm*. Điều này có thể gây ra sự cố kết nối ngoài dự kiến và chặn truy cập tới và từ VPC.

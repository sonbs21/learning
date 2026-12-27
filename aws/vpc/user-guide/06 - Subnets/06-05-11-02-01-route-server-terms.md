# Terminology

> Nguồn: **Amazon VPC User Guide — Terminology**
> <https://docs.aws.amazon.com/vpc/latest/userguide/route-server-terms.html>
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

Các thuật ngữ sau được dùng trong hướng dẫn này:

- **FIB**: [Forwarding Information Base (FIB)](https://en.wikipedia.org/wiki/Forwarding_information_base) đóng vai trò bảng chuyển tiếp chứa những gì route server đã xác định là route có đường đi tốt nhất trong RIB, sau khi đánh giá mọi thông tin và chính sách định tuyến hiện có. Các route trong FIB là các route được cài vào route table. FIB được tính lại mỗi khi RIB thay đổi.
- **RIB**: [Routing Information Base (RIB)](https://en.wikipedia.org/wiki/Routing_table) đóng vai trò cơ sở dữ liệu lưu toàn bộ thông tin định tuyến và dữ liệu topology mạng do một router hoặc hệ thống định tuyến thu thập, chẳng hạn các route học được từ BGP peer. RIB được cập nhật liên tục khi nhận thông tin định tuyến mới hoặc khi các route đang có thay đổi. Điều này đảm bảo route server luôn có cái nhìn mới nhất về topology mạng và đưa ra được quyết định định tuyến tối ưu.
- **Route server**: Thành phần route server cập nhật route table của VPC và của internet gateway bằng các route IPv4 hoặc IPv6 trong Forwarding Information Base (FIB) của bạn. Route server đại diện cho một FIB và một Routing Information Base (RIB).
- **Route server association**: Kết nối được thiết lập giữa một route server và một VPC.
- **Route server endpoint**: Một thành phần do AWS quản lý nằm trong subnet, giúp thực hiện các kết nối [BGP (Border Gateway Protocol)](https://en.wikipedia.org/wiki/Border_Gateway_Protocol) giữa route server và các BGP peer của bạn.
- **Route server peer**: Một session giữa route server endpoint và thiết bị triển khai trong AWS (chẳng hạn một firewall appliance hoặc chức năng bảo mật mạng khác chạy trên EC2 instance). Thiết bị phải đáp ứng các yêu cầu sau:
  - Có elastic network interface trong VPC
  - Hỗ trợ BGP (Border Gateway Protocol)
  - Có thể khởi tạo BGP session
- **Route server propagation**: Khi được bật, route server propagation cài các route trong FIB vào route table bạn đã chỉ định. Route server hỗ trợ propagate route IPv4 và IPv6.

**💡 Giải thích thêm**

- **RIB** = tất cả các đường biết được. **FIB** = các đường **tốt nhất** được chọn ra từ RIB. **Propagation** = chép FIB vào route table.

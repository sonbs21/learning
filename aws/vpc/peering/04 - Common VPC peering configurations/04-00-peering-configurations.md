# Common VPC peering connection configurations

> Nguồn: **Amazon VPC Peering Guide — Common VPC peering connection configurations**
> <https://docs.aws.amazon.com/vpc/latest/peering/peering-configurations.html>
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

Phần này mô tả hai loại cấu hình VPC peering phổ biến mà bạn có thể triển khai:

- **Cấu hình VPC peering với route tới toàn bộ VPC**: Trong cấu hình này, bạn tạo một route trong route table của mỗi VPC để gửi mọi lưu lượng dành cho VPC peer tới VPC peering connection. Nhờ đó, bất kỳ tài nguyên nào trong một VPC cũng giao tiếp được với bất kỳ tài nguyên nào trong VPC peer, giúp việc quản lý đơn giản hơn. Tuy nhiên, điều này cũng nghĩa là mọi lưu lượng giữa các VPC sẽ đi qua peering connection, và nó có thể trở thành nút thắt nếu lượng lưu lượng lớn.
- **Cấu hình VPC peering với các route cụ thể**: Ngoài ra, bạn có thể tạo các route chi tiết hơn trong route table của mỗi VPC, chỉ gửi lưu lượng tới các subnet hoặc tài nguyên cụ thể trong VPC peer. Nhờ đó, bạn giới hạn lưu lượng đi qua peering connection ở mức cần thiết, có thể hiệu quả hơn. Tuy nhiên, cách này cũng cần bảo trì nhiều hơn, vì bạn sẽ phải cập nhật route table mỗi khi thêm tài nguyên mới cần giao tiếp trong VPC peer.

Cách tốt nhất phụ thuộc vào các yếu tố như quy mô và độ phức tạp của kiến trúc VPC, lượng lưu lượng dự kiến giữa các VPC, và nhu cầu của tổ chức về bảo mật và truy cập tài nguyên. Nhiều doanh nghiệp dùng cách kết hợp: route rộng cho các mẫu lưu lượng thông thường và route cụ thể cho những use case nhạy cảm hơn hoặc tốn băng thông hơn.

**Các chủ đề**

- [VPC peering configurations with routes to an entire VPC](04-01-peering-configurations-full-access.md)
- [VPC peering configurations with specific routes](04-02-peering-configurations-partial-access.md)

**💡 Giải thích thêm**

- Trang này nói peering connection "có thể trở thành nút thắt" khi lưu lượng lớn, còn trang [What is VPC peering?](../01%20-%20What%20is%20VPC%20peering/01-00-what-is-vpc-peering.md) nói **không có** nút thắt băng thông. Hai trang của AWS không khớp nhau ở điểm này.

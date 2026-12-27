# Pricing for NAT gateways

> Nguồn: **Amazon VPC User Guide — Pricing for NAT gateways**
> <https://docs.aws.amazon.com/vpc/latest/userguide/nat-gateway-pricing.html>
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

Khi cấp phát (provision) một NAT gateway, bạn bị tính phí cho mỗi giờ NAT gateway khả dụng và mỗi gigabyte dữ liệu nó xử lý. Để biết thêm thông tin, xem [Amazon VPC Pricing](https://aws.amazon.com/vpc/pricing/).

Các chiến lược sau có thể giúp bạn giảm phí truyền dữ liệu cho NAT gateway:

- Nếu tài nguyên AWS của bạn gửi hoặc nhận lượng traffic đáng kể giữa các Availability Zone, đảm bảo tài nguyên nằm trong cùng Availability Zone với NAT gateway. Hoặc, tạo một NAT gateway trong mỗi Availability Zone có tài nguyên.
- Nếu phần lớn traffic qua NAT gateway là tới các dịch vụ AWS hỗ trợ interface endpoint hoặc gateway endpoint, hãy cân nhắc tạo interface endpoint hoặc gateway endpoint cho các dịch vụ này. Để biết thêm về mức tiết kiệm chi phí có thể đạt được, xem [AWS PrivateLink pricing](https://aws.amazon.com/privatelink/pricing/).

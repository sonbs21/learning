# Monitor NAT gateways with Amazon CloudWatch

> Nguồn: **Amazon VPC User Guide — Monitor NAT gateways with Amazon CloudWatch**
> <https://docs.aws.amazon.com/vpc/latest/userguide/vpc-nat-gateway-cloudwatch.html>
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

Bạn có thể giám sát NAT gateway bằng CloudWatch, dịch vụ thu thập thông tin từ NAT gateway và tạo ra các metric dễ đọc, gần thời gian thực. Bạn có thể dùng thông tin này để giám sát và xử lý sự cố NAT gateway. Các metric này cho bạn cái nhìn về tình trạng và hiệu năng của NAT gateway, giúp theo dõi sát hoạt động của nó và nhanh chóng xử lý sự cố.

Các NAT gateway metric do CloudWatch thu thập gồm các điểm dữ liệu như số byte đã xử lý, số gói tin, số kết nối và tỷ lệ lỗi. Điều này giúp bạn hiểu rõ traffic đi qua NAT gateway và nhận ra bất thường hoặc điểm nghẽn. CloudWatch cung cấp dữ liệu metric này theo chu kỳ 1 phút, cho bạn cái nhìn chi tiết, cập nhật từng phút về hành vi của NAT gateway.

Ngoài ra, CloudWatch lưu dữ liệu metric của NAT gateway trong thời gian dài 15 tháng, cho phép bạn phân tích xu hướng và quy luật theo thời gian. Bạn có thể dùng dữ liệu lịch sử này để lập kế hoạch dung lượng, tối ưu hiệu năng và hiểu sự thay đổi dài hạn trong việc sử dụng NAT gateway.

Để dùng các khả năng giám sát này, bạn có thể tạo các CloudWatch dashboard và alarm tùy chỉnh theo nhu cầu cụ thể. Ví dụ, bạn có thể thiết lập cảnh báo khi lượng dữ liệu truyền outbound của NAT gateway vượt một ngưỡng nhất định, để chủ động xử lý các giới hạn băng thông có thể xảy ra.

Để biết thêm về giá, xem [Amazon CloudWatch Pricing](https://aws.amazon.com/cloudwatch/pricing/).

**Các chủ đề**

- [NAT gateway metrics and dimensions](07-03-01-07-01-metrics-dimensions-nat-gateway.md)
- [View NAT gateway CloudWatch metrics](07-03-01-07-02-viewing-metrics.md)
- [Create CloudWatch alarms to monitor a NAT gateway](07-03-01-07-03-creating-alarms-nat-gateway.md)

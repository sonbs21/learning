# Troubleshooting issues in Lambda

> Nguồn: **AWS Lambda Developer Guide — Troubleshooting issues in Lambda**
> <https://docs.aws.amazon.com/lambda/latest/dg/lambda-troubleshooting.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Nội dung](#0-nội-dung)

---

## 0. Nội dung

**📘 Theo docs AWS**

Các chủ đề sau đưa ra lời khuyên xử lý sự cố cho các lỗi và vấn đề bạn có thể gặp khi dùng Lambda API, console hoặc các công cụ. Nếu bạn gặp một vấn đề không có trong danh sách ở đây, bạn có thể dùng nút **Feedback** trên trang này để báo cáo.

Để có thêm lời khuyên xử lý sự cố và câu trả lời cho các câu hỏi hỗ trợ thường gặp, truy cập [AWS Knowledge Center](https://aws.amazon.com/premiumsupport/knowledge-center/#AWS_Lambda).

Để biết thêm về debug và xử lý sự cố ứng dụng Lambda, xem [Debugging](https://serverlessland.com/content/service/lambda/guides/aws-lambda-operator-guide/debugging-ops) trên Serverless Land.

**Các trang con**

- [Troubleshoot configuration issues in Lambda](03-18-01-troubleshooting-configuration.md)
- [Troubleshoot deployment issues in Lambda](03-18-02-troubleshooting-deployment.md)
- [Troubleshoot invocation issues in Lambda](03-18-03-troubleshooting-invocation.md)
- [Troubleshoot execution issues in Lambda](03-18-04-troubleshooting-execution.md)
- [Troubleshoot event source mapping issues in Lambda](03-18-05-troubleshooting-event-source-mapping.md)
- [Troubleshoot networking issues in Lambda](03-18-06-troubleshooting-networking.md)

**💡 Giải thích thêm**

Chọn trang theo thời điểm lỗi xuất hiện:

| Triệu chứng | Trang nên đọc |
| --- | --- |
| Không upload hay cập nhật được function, báo không tìm thấy class hoặc handler | Deployment |
| Gọi function bị từ chối, function kẹt ở `Pending`, cold start bất thường | Invocation |
| Function chạy nhưng code lỗi, chậm, hoặc thiếu log | Execution |
| Function chậm, hết bộ nhớ, hay bị timeout | Configuration |
| Message trong SQS, Kafka… bị ùn lại | Event source mapping |
| Mất kết nối internet hoặc VPC, lỗi DNS | Networking |

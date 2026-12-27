# Monitoring Lambda Managed Instances

> Nguồn: **AWS Lambda Developer Guide — Monitoring Lambda Managed Instances**
> <https://docs.aws.amazon.com/lambda/latest/dg/lambda-managed-instances-monitoring.html>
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

Lambda cung cấp hai loại dữ liệu giám sát cho capacity provider: metric và system log. Cùng nhau, chúng cho bạn thấy mức sử dụng tài nguyên, các sự kiện vòng đời instance và các vấn đề vận hành.

- **Metric** – Lambda tự động publish các CloudWatch metric cho capacity provider để giúp bạn giám sát mức sử dụng tài nguyên, theo dõi chi phí và tối ưu hiệu năng. Để biết thêm thông tin, xem [CloudWatch metrics for Lambda Managed Instances](03-15-08-01-lambda-managed-instances-monitoring-metrics.md).
- **System log** – Lambda tự động gửi system log tới CloudWatch Logs, ghi lại các sự kiện vòng đời instance và lỗi của capacity provider. Để biết thêm thông tin, xem [Capacity provider system logs for Lambda Managed Instances](03-15-08-02-00-lambda-managed-instances-monitoring-system-logs.md).

**💡 Giải thích thêm**

| Câu hỏi | Xem ở đâu |
| --- | --- |
| Có đang quá tải không? | Metric |
| Vì sao không scale, vì sao instance bị thay? | System log của capacity provider |
| Code của tôi lỗi gì? | Log của chính function (log group riêng) |

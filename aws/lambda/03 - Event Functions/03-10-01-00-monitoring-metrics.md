# Using CloudWatch metrics with Lambda

> Nguồn: **AWS Lambda Developer Guide — Using CloudWatch metrics with Lambda**
> <https://docs.aws.amazon.com/lambda/latest/dg/monitoring-metrics.html>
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

Khi AWS Lambda Event Function xử lý xong một event, Lambda tự động gửi metric về invocation đó tới Amazon CloudWatch. Bạn không cần cấp thêm permission nào cho execution role để nhận metric của Event Function, và các metric này không mất thêm phí.

Có nhiều loại metric gắn với Lambda Event Function. Chúng gồm invocation metric, performance metric, concurrency metric, asynchronous invocation metric và event source mapping metric. Xem thêm [Types of metrics for Lambda Event Functions](03-10-01-02-monitoring-metrics-types.md).

Trong CloudWatch console, bạn có thể [xem các metric này](03-10-01-01-monitoring-metrics-view.md) và dựng đồ thị, dashboard từ chúng. Bạn cũng có thể đặt alarm để phản ứng với thay đổi về mức sử dụng, hiệu năng hoặc tỷ lệ lỗi. Lambda gửi dữ liệu metric tới CloudWatch theo chu kỳ 1 phút.

Để có thông tin tức thời hơn về Lambda Event Function, bạn có thể tạo [custom metric độ phân giải cao](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/publishingMetrics.html). Custom metric và CloudWatch alarm có tính phí. Xem thêm [Amazon CloudWatch Pricing](https://aws.amazon.com/cloudwatch/pricing/).

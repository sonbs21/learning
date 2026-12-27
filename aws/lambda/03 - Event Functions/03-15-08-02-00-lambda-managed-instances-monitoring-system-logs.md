# Capacity provider system logs for Lambda Managed Instances

> Nguồn: **AWS Lambda Developer Guide — Capacity provider system logs for Lambda Managed Instances**
> <https://docs.aws.amazon.com/lambda/latest/dg/lambda-managed-instances-monitoring-system-logs.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Cấu hình đích nhận log](#1-cấu-hình-đích-nhận-log)
2. [Cấu hình các điều khiển logging cho capacity provider](#2-cấu-hình-các-điều-khiển-logging-cho-capacity-provider)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Để giúp bạn giám sát và xử lý sự cố môi trường Lambda Managed Instances, Lambda tự động tạo system log cho các capacity provider. Bạn có thể xem log của capacity provider bằng Lambda console, CloudWatch console, AWS Command Line Interface (AWS CLI) hoặc CloudWatch API. Bạn cũng có thể định tuyến log tới Amazon S3 và Firehose bằng subscription filter của CloudWatch Logs.

Miễn là [operator role](03-15-02-05-lambda-managed-instances-operator-role.md) của capacity provider có các quyền cần thiết, Lambda thu thập system log và gửi chúng tới Amazon CloudWatch Logs, là đích mặc định.

> **Lưu ý**
>
> System log của capacity provider được bật mặc định. Lambda tự động gửi system log tới CloudWatch Logs khi bạn tạo một capacity provider.

- **CloudWatch Logs** là đích logging mặc định cho system log của capacity provider. CloudWatch Logs cung cấp khả năng xem và phân tích log theo thời gian thực, hỗ trợ tạo metric và alarm dựa trên dữ liệu log.
- **Amazon S3** tiết kiệm cho việc lưu trữ lâu dài, và có thể dùng các service như Athena để phân tích log. Độ trễ thường cao hơn.
- **Firehose** cung cấp việc stream log có quản lý tới nhiều đích khác nhau. Nếu bạn cần gửi log tới các AWS service khác (ví dụ, OpenSearch Service hoặc Redshift Data API) hoặc các nền tảng bên thứ ba (như Datadog, New Relic hoặc Splunk), Firehose đơn giản hóa quá trình đó bằng các tích hợp dựng sẵn.

## 1. Cấu hình đích nhận log

**📘 Theo docs AWS**

Lambda hỗ trợ nhiều đích cho system log của capacity provider. Dù bạn chọn đích nào, Lambda cũng cung cấp các lựa chọn để kiểm soát việc lọc và gửi log.

System log của capacity provider chỉ dùng định dạng JSON có cấu trúc. Log JSON có cấu trúc dễ tìm kiếm hơn và cho phép phân tích tự động. Bạn có thể kiểm soát log nào được Lambda gửi tới đích đã chọn bằng cách cấu hình system log level. Việc lọc giúp bạn quản lý chi phí lưu trữ và dễ tìm các log entry liên quan khi debug.

Để biết thêm về cách thiết lập từng đích, xem các chủ đề sau:

- [Sending capacity provider system logs to CloudWatch Logs](03-15-08-02-05-00-lambda-managed-instances-monitoring-cwl.md)
- [Sending capacity provider system logs to Firehose](03-15-08-02-06-lambda-managed-instances-monitoring-firehose.md)
- [Sending capacity provider system logs to Amazon S3](03-15-08-02-07-lambda-managed-instances-monitoring-s3.md)

## 2. Cấu hình các điều khiển logging cho capacity provider

**📘 Theo docs AWS**

Để bạn kiểm soát nhiều hơn cách system log của capacity provider được thu thập, xử lý và sử dụng, Lambda cung cấp các tùy chọn cấu hình logging sau:

- **Log level** — chọn mức chi tiết của system log mà Lambda gửi tới CloudWatch Logs: `DEBUG`, `INFO` hoặc `WARN`.
- **Log group** — chọn CloudWatch Logs log group mà capacity provider gửi log tới.

Để biết thêm về cấu hình các điều khiển logging, xem các chủ đề sau:

- [Log-level filtering for capacity provider system logs](03-15-08-02-02-lambda-managed-instances-monitoring-log-levels.md)
- [Capacity provider system log event reference](03-15-08-02-03-lambda-managed-instances-monitoring-system-log-events.md)
- [Using capacity provider system logs](03-15-08-02-04-lambda-managed-instances-monitoring-system-logs-usage.md)

# Working with Lambda Event Function logs

> Nguồn: **AWS Lambda Developer Guide — Working with Lambda Event Function logs**
> <https://docs.aws.amazon.com/lambda/latest/dg/monitoring-logs.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Chọn service để gửi log tới](#1-chọn-service-để-gửi-log-tới)
2. [Cấu hình log destination](#2-cấu-hình-log-destination)
3. [Cấu hình advanced logging controls cho Lambda Event Function](#3-cấu-hình-advanced-logging-controls-cho-lambda-event-function)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Để giúp bạn xử lý sự cố, AWS Lambda tự động giám sát Lambda Event Function thay bạn. Bạn có thể xem log của Lambda Event Function bằng Lambda console, CloudWatch console, AWS Command Line Interface (AWS CLI), hoặc CloudWatch API. Bạn cũng có thể cấu hình Lambda gửi log tới Amazon S3 và Firehose.

Miễn là [execution role](03-23-01-00-lambda-intro-execution-role.md) của Event Function có các permission cần thiết, Lambda thu log của mọi request mà Event Function xử lý và gửi chúng tới Amazon CloudWatch Logs, là destination mặc định. Bạn cũng có thể dùng Lambda console để cấu hình Amazon S3 hoặc Firehose làm logging destination.

- **CloudWatch Logs** là logging destination mặc định của Lambda Event Function. CloudWatch Logs cho phép xem và phân tích log theo thời gian thực, có hỗ trợ tạo metric và alarm dựa trên dữ liệu log.
- **Amazon S3** kinh tế cho lưu trữ dài hạn, và có thể dùng các service như Athena để phân tích log. Độ trễ thường cao hơn.
- **Firehose** cung cấp dịch vụ stream log được quản lý tới nhiều destination. Nếu bạn cần gửi log tới các AWS service khác (ví dụ OpenSearch Service hoặc Redshift Data API) hoặc nền tảng bên thứ ba (như Datadog, New Relic hoặc Splunk), Firehose đơn giản hóa việc này bằng các tích hợp dựng sẵn. Bạn cũng có thể stream tới HTTP endpoint tùy chỉnh mà không cần dựng thêm hạ tầng.

## 1. Chọn service để gửi log tới

**📘 Theo docs AWS**

Cân nhắc các yếu tố chính sau khi chọn service làm destination cho log của Event Function:

- **Quản lý chi phí khác nhau tùy service.** Amazon S3 thường là lựa chọn kinh tế nhất cho lưu trữ dài hạn, còn CloudWatch Logs cho phép xem log, xử lý log và đặt cảnh báo theo thời gian thực. Chi phí Firehose gồm cả dịch vụ stream lẫn chi phí của nơi bạn cấu hình nó stream tới.
- **Khả năng phân tích khác nhau giữa các service.** CloudWatch Logs mạnh về giám sát thời gian thực và tích hợp sẵn với các tính năng CloudWatch khác, như Logs Insights và Live Tail. Amazon S3 dùng tốt với các công cụ phân tích như Athena và tích hợp được với nhiều service, dù có thể cần thiết lập thêm. Firehose đơn giản hóa việc stream trực tiếp tới các AWS service cụ thể (như OpenSearch Service và Redshift Data API) và các nền tảng bên thứ ba được hỗ trợ (như Datadog và Splunk) bằng các tích hợp dựng sẵn, có thể giảm công cấu hình.
- **Cách thiết lập và độ dễ dùng khác nhau tùy service.** CloudWatch Logs là log destination mặc định: nó hoạt động ngay mà không cần cấu hình thêm, và cho phép xem, phân tích log dễ dàng qua CloudWatch console. Nếu cần gửi log tới Amazon S3, bạn sẽ phải thiết lập ban đầu trong Lambda console và cấu hình permission cho bucket. Nếu cần gửi log trực tiếp tới các service như OpenSearch Service hoặc nền tảng phân tích bên thứ ba, Firehose có thể đơn giản hóa việc đó.

## 2. Cấu hình log destination

**📘 Theo docs AWS**

AWS Lambda hỗ trợ nhiều destination cho log của Event Function. Hướng dẫn này giải thích các logging destination hiện có và giúp bạn chọn phương án phù hợp với nhu cầu. Dù chọn destination nào, Lambda đều có các tùy chọn để kiểm soát định dạng log, việc lọc và việc gửi log.

Lambda hỗ trợ cả định dạng JSON lẫn plain text cho log của Event Function. Log có cấu trúc JSON dễ tìm kiếm hơn và cho phép phân tích tự động, còn log plain text đơn giản hơn và có thể giảm chi phí lưu trữ. Bạn có thể kiểm soát Lambda gửi log nào tới destination đã chọn bằng cách cấu hình log level cho cả system log và application log. Việc lọc giúp bạn quản lý chi phí lưu trữ và dễ tìm log entry liên quan khi debug.

Để xem hướng dẫn thiết lập chi tiết cho từng destination, xem các phần sau:

- [Sending Lambda Event Function logs to CloudWatch Logs](03-10-02-03-00-monitoring-cloudwatchlogs.md)
- [Sending Lambda Event Function logs to Firehose](03-10-02-04-logging-with-firehose.md)
- [Sending Lambda Event Function logs to Amazon S3](03-10-02-05-logging-with-s3.md)

## 3. Cấu hình advanced logging controls cho Lambda Event Function

**📘 Theo docs AWS**

Để bạn kiểm soát tốt hơn cách log của Event Function được thu, xử lý và sử dụng, Lambda cung cấp các tùy chọn cấu hình logging sau:

- **Log format** - chọn giữa plain text và định dạng JSON có cấu trúc cho log của Event Function.
- **Log level** - với log có cấu trúc JSON, chọn mức chi tiết của log mà Lambda gửi tới CloudWatch, như `FATAL`, `ERROR`, `WARN`, `INFO`, `DEBUG` và `TRACE`.
- **Log group** - chọn CloudWatch log group mà Event Function gửi log tới.

Để biết thêm về cách cấu hình advanced logging controls, xem các phần sau:

- [Configuring JSON and plain text log formats](03-10-02-01-monitoring-cloudwatchlogs-logformat.md)
- [Log-level filtering](03-10-02-02-monitoring-cloudwatchlogs-log-level.md)
- [Configuring CloudWatch log groups](03-10-02-03-01-monitoring-cloudwatchlogs-loggroups.md)

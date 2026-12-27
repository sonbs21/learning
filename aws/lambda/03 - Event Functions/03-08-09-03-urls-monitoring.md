# Monitoring Lambda function URLs

> Nguồn: **AWS Lambda Developer Guide — Monitoring Lambda function URLs**
> <https://docs.aws.amazon.com/lambda/latest/dg/urls-monitoring.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Giám sát function URL bằng CloudTrail](#1-giám-sát-function-url-bằng-cloudtrail)
2. [CloudWatch metric cho function URL](#2-cloudwatch-metric-cho-function-url)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể dùng AWS CloudTrail và Amazon CloudWatch để giám sát function URL.

## 1. Giám sát function URL bằng CloudTrail

**📘 Theo docs AWS**

Với function URL, Lambda tự động hỗ trợ ghi các thao tác API sau thành event trong CloudTrail log file:

- [CreateFunctionUrlConfig](https://docs.aws.amazon.com/lambda/latest/api/API_CreateFunctionUrlConfig.html)
- [UpdateFunctionUrlConfig](https://docs.aws.amazon.com/lambda/latest/api/API_UpdateFunctionUrlConfig.html)
- [DeleteFunctionUrlConfig](https://docs.aws.amazon.com/lambda/latest/api/API_DeleteFunctionUrlConfig.html)
- [GetFunctionUrlConfig](https://docs.aws.amazon.com/lambda/latest/api/API_GetFunctionUrlConfig.html)
- [ListFunctionUrlConfigs](https://docs.aws.amazon.com/lambda/latest/api/API_ListFunctionUrlConfigs.html)

Mỗi log entry chứa thông tin về identity của bên gọi, thời điểm gửi request, và các chi tiết khác. Bạn có thể xem mọi event trong 90 ngày gần nhất bằng cách xem **Event history** của CloudTrail. Để giữ record quá 90 ngày, bạn có thể tạo một trail.

Mặc định, CloudTrail không ghi log các request `InvokeFunctionUrl`, vốn được coi là data event. Tuy nhiên, bạn có thể bật ghi log data event trong CloudTrail. Xem thêm [Logging data events for trails](https://docs.aws.amazon.com/awscloudtrail/latest/userguide/logging-data-events-with-cloudtrail.html) trong *AWS CloudTrail User Guide*.

## 2. CloudWatch metric cho function URL

**📘 Theo docs AWS**

Lambda gửi các metric tổng hợp về request tới function URL cho CloudWatch. Với các metric này, bạn có thể giám sát function URL, dựng dashboard và cấu hình alarm trong CloudWatch console.

Function URL hỗ trợ các invocation metric sau. Chúng tôi khuyến nghị xem các metric này với statistic `Sum`.

- `UrlRequestCount` – Số request gửi tới function URL này.
- `Url4xxCount` – Số request trả về HTTP status code 4XX. Các mã 4XX cho biết lỗi phía client, như request sai.
- `Url5xxCount` – Số request trả về HTTP status code 5XX. Các mã 5XX cho biết lỗi phía server, như lỗi function và timeout.

Function URL cũng hỗ trợ performance metric sau. Chúng tôi khuyến nghị xem metric này với statistic `Average` hoặc `Maximum`.

- `UrlRequestLatency` – Khoảng thời gian từ lúc function URL nhận request tới lúc function URL trả về response.

Mỗi invocation metric và performance metric này hỗ trợ các dimension sau:

- `FunctionName` – Xem metric tổng hợp cho các function URL gán cho version chưa publish `$LATEST` của function, hoặc cho bất kỳ alias nào của function. Ví dụ, `hello-world-function`.
- `Resource` – Xem metric cho một function URL cụ thể. Dimension này được xác định bằng tên function, cùng với version chưa publish `$LATEST` của function hoặc một trong các alias của function. Ví dụ, `hello-world-function:$LATEST`.
- `ExecutedVersion` – Xem metric cho một function URL cụ thể dựa trên version đã chạy. Bạn có thể dùng dimension này chủ yếu để theo dõi function URL gán cho version chưa publish `$LATEST`.

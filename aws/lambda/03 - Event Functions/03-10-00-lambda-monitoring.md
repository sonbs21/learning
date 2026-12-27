# Monitoring, debugging, and troubleshooting Lambda Event Functions

> Nguồn: **AWS Lambda Developer Guide — Monitoring, debugging, and troubleshooting Lambda Event Functions**
> <https://docs.aws.amazon.com/lambda/latest/dg/lambda-monitoring.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Giá](#1-giá)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

AWS Lambda tích hợp với các AWS service khác để giúp bạn giám sát và xử lý sự cố Lambda Event Function. Lambda tự động giám sát Event Function thay bạn và báo cáo metric qua Amazon CloudWatch. Để giúp bạn giám sát code khi nó chạy, Lambda tự động theo dõi số request, thời gian invocation của mỗi request, và số request dẫn tới lỗi.

Bạn có thể dùng các AWS service khác để xử lý sự cố Lambda Event Function. Phần này mô tả cách dùng các AWS service đó để giám sát, trace, debug và xử lý sự cố Lambda Event Function và ứng dụng. Để biết chi tiết về logging và lỗi của Event Function trong từng runtime, xem phần của từng runtime. Các chủ đề gồm [giám sát ứng dụng](03-10-07-applications-console-monitoring.md), [Application Signals](03-10-08-monitoring-application-signals.md), và [ghi log Lambda API call bằng CloudTrail](03-10-03-logging-using-cloudtrail.md).

**Các trang con**

- [Using CloudWatch metrics with Lambda](03-10-01-00-monitoring-metrics.md)
- [Working with Lambda Event Function logs](03-10-02-00-monitoring-logs.md)
- [Logging AWS Lambda API calls using AWS CloudTrail](03-10-03-logging-using-cloudtrail.md)
- [Visualize Lambda Event Function invocations using AWS X-Ray](03-10-04-services-xray.md)
- [Lambda Function state events in Amazon EventBridge](03-10-05-monitoring-eventbridge-function-state.md)
- [Monitor Event Function performance with Amazon CloudWatch Lambda Insights](03-10-06-monitoring-insights.md)
- [Monitoring Lambda applications](03-10-07-applications-console-monitoring.md)
- [Monitor application performance with Amazon CloudWatch Application Signals](03-10-08-monitoring-application-signals.md)
- [Remotely debug Lambda Event Functions with Visual Studio Code](03-10-09-debugging.md)

## 1. Giá

**📘 Theo docs AWS**

CloudWatch có free tier vĩnh viễn. Vượt ngưỡng free tier, CloudWatch tính phí cho metric, dashboard, alarm, log và insight. Xem thêm [Amazon CloudWatch pricing](https://aws.amazon.com/cloudwatch/pricing/#Vended_Logs).

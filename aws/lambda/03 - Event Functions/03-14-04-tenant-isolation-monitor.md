# Monitoring Lambda Event Functions with tenant isolation

> Nguồn: **AWS Lambda Developer Guide — Monitoring Lambda Event Functions with tenant isolation**
> <https://docs.aws.amazon.com/lambda/latest/dg/tenant-isolation-monitor.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Hiểu cách ghi log ở tenant isolation mode](#1-hiểu-cách-ghi-log-ở-tenant-isolation-mode)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể giám sát các Lambda function được cô lập theo tenant bằng Amazon CloudWatch, AWS X-Ray, và bằng cách truy cập dữ liệu telemetry theo thời gian thực cho extension [qua Telemetry API](03-17-04-00-telemetry-api.md).

## 1. Hiểu cách ghi log ở tenant isolation mode

**📘 Theo docs AWS**

Với các function dùng tenant isolation, Lambda tự động đưa tenant identifier vào [log của function](03-10-02-00-monitoring-logs.md) khi bạn [bật JSON logging](03-10-02-01-monitoring-cloudwatchlogs-logformat.md), giúp việc giám sát và debug các vấn đề riêng của từng tenant dễ hơn. Lambda tạo một [CloudWatch log stream](https://docs.aws.amazon.com/AmazonCloudWatch/latest/logs/Working-with-log-groups-and-streams.html) riêng cho mỗi execution environment. Bạn có thể dùng CloudWatch Logs Insights để tìm các log stream thuộc về một tenant cụ thể bằng cách lọc theo tenant identifier:

```
fields @logStream, @message
| filter tenantId=='BlueTenant' or record.tenantId=='BlueTenant'
| stats count() as logCount by @logStream
| sort @timestamp desc
```

Bạn cũng có thể dùng tham số này để lấy log riêng của một tenant trên mọi log stream:

```
fields @message
| filter tenantId=='BlueTenant' or record.tenantId=='BlueTenant'
| limit 1000
```

Thuộc tính `tenantId` có trong các platform event (như `platform.start` và `platform.report`) và trong các log tùy chỉnh mà bạn in ra trong code function, như dưới đây:

```json
{
    "time": "2025-10-13T19:48:06.990Z",
    "type": "platform.start",
    "record": {
        "requestId": "a0f40320-b43c-44b3-91bf-d5b5240a1bed",
        "functionArn": "arn:aws:lambda:us-east-1:xxxxxx:function:multitenant-function-1",
        "version": "$LATEST",
        "tenantId": "BlueTenant""
    }
}
{
    "timestamp": "2025-10-13T19:48:06.992Z",
    "level": "INFO",
    "requestId": "a0f40320-b43c-44b3-91bf-d5b5240a1bed",
    "tenantId": "BlueTenant"",
    "message": "custom log line1"
}
{
    "timestamp": "2025-10-13T19:48:07.022Z",
    "level": "WARN",
    "requestId": "a0f40320-b43c-44b3-91bf-d5b5240a1bed",
    "tenantId": "BlueTenant"",
    "message": "custom log line2"
}
```

**💡 Giải thích thêm**

- Truy vấn lọc theo cả hai field vì tenant ID nằm ở hai chỗ khác nhau: `record.tenantId` với platform event, `tenantId` ở cấp ngoài cùng với log do code in ra.
- Các dòng `"tenantId": "BlueTenant""` trong JSON mẫu bị thừa một dấu `"` ở cuối; log thật là `"tenantId": "BlueTenant"`.
- Nếu function vẫn dùng log dạng text thì tenant ID không được tự động thêm vào. Bạn phải bật JSON logging trước khi dùng hai truy vấn trên.

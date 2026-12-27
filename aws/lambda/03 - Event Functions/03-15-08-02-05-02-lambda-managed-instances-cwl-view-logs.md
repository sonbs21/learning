# Viewing CloudWatch logs for capacity providers

> Nguồn: **AWS Lambda Developer Guide — Viewing CloudWatch logs for capacity providers**
> <https://docs.aws.amazon.com/lambda/latest/dg/lambda-managed-instances-cwl-view-logs.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Stream log bằng CloudWatch Logs Live Tail](#1-stream-log-bằng-cloudwatch-logs-live-tail)
2. [Xem log trong Lambda console](#2-xem-log-trong-lambda-console)
3. [Xem log trong CloudWatch console](#3-xem-log-trong-cloudwatch-console)
4. [Xem log bằng AWS CLI](#4-xem-log-bằng-aws-cli)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể xem log Amazon CloudWatch Logs của capacity provider bằng Lambda console, CloudWatch console hoặc AWS Command Line Interface (AWS CLI). Làm theo hướng dẫn trong các mục sau để truy cập log của capacity provider.

## 1. Stream log bằng CloudWatch Logs Live Tail

**📘 Theo docs AWS**

Amazon CloudWatch Logs Live Tail giúp bạn nhanh chóng xử lý sự cố capacity provider bằng cách hiển thị một danh sách log event mới, stream theo thời gian thực. Bạn có thể xem và lọc các log được nạp vào từ capacity provider, giúp phát hiện và giải quyết vấn đề nhanh chóng.

> **Lưu ý**
>
> Các phiên Live Tail tính phí theo thời gian sử dụng phiên, tính bằng phút. Để biết thêm về giá, xem [Amazon CloudWatch Pricing](https://aws.amazon.com/cloudwatch/pricing/).

Để bắt đầu một phiên Live Tail, mở log group của capacity provider trong CloudWatch console và chọn **Live Tail**. Để biết thêm thông tin, xem [Use Live Tail to view logs in near real time](https://docs.aws.amazon.com/AmazonCloudWatch/latest/logs/CloudWatchLogs_LiveTail.html) trong *Amazon CloudWatch User Guide*.

## 2. Xem log trong Lambda console

**📘 Theo docs AWS**

**Để xem log trong Lambda console, làm theo:**

1. Mở [trang Capacity providers](https://console.aws.amazon.com/lambda/home#/capacity-providers) của Lambda console.
2. Chọn một capacity provider.
3. Chọn tab **Monitor**.
4. Chọn **View logs in CloudWatch** để mở log group trong CloudWatch console.

## 3. Xem log trong CloudWatch console

**📘 Theo docs AWS**

**Để xem log trong CloudWatch console, làm theo:**

1. Mở CloudWatch console tại [console.aws.amazon.com/cloudwatch/](https://console.aws.amazon.com/cloudwatch/).
2. Trong khung điều hướng, chọn **Logs**, rồi chọn **Log groups**.
3. Chọn log group của capacity provider. Mặc định, log group có tên `/aws/lambda/capacity-provider/<capacity-provider-name>`.
4. Chọn một log stream để xem các log event.

## 4. Xem log bằng AWS CLI

**📘 Theo docs AWS**

Để xem log bằng AWS CLI, dùng các lệnh `aws logs`. Ví dụ sau lấy các log event gần nhất của một capacity provider:

```
aws logs get-log-events \
  --log-group-name /aws/lambda/capacity-provider/my-capacity-provider \
  --log-stream-name my-capacity-provider/managed-instances
```

Bạn cũng có thể dùng CloudWatch Logs Insights để truy vấn và phân tích system log của capacity provider. Ví dụ sau truy vấn mọi sự kiện ở mức ERROR:

```
aws logs start-query \
  --log-group-name /aws/lambda/capacity-provider/my-capacity-provider \
  --start-time $(date -d '1 hour ago' +%s) \
  --end-time $(date +%s) \
  --query-string 'fields @timestamp, @message | filter level = "ERROR" | sort @timestamp desc'
```

**💡 Giải thích thêm**

- `start-query` chỉ trả về một `queryId`, chưa có kết quả. Lấy kết quả bằng `aws logs get-query-results --query-id <queryId>`.
- `date -d '1 hour ago'` là cú pháp của Linux. Trên macOS dùng `date -v-1H +%s`.
- Muốn theo dõi log ngay trong terminal, dùng `aws logs tail /aws/lambda/capacity-provider/my-capacity-provider --follow`.

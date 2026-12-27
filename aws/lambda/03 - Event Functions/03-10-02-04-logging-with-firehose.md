# Sending Lambda Event Function logs to Firehose

> Nguồn: **AWS Lambda Developer Guide — Sending Lambda Event Function logs to Firehose**
> <https://docs.aws.amazon.com/lambda/latest/dg/logging-with-firehose.html>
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
2. [Permission cần có cho log destination Firehose](#2-permission-cần-có-cho-log-destination-firehose)
3. [Gửi log của Lambda Event Function tới Firehose](#3-gửi-log-của-lambda-event-function-tới-firehose)
4. [Logging giữa các account](#4-logging-giữa-các-account)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Lambda console giờ có tùy chọn gửi log của Event Function tới Firehose. Điều này cho phép stream log theo thời gian thực tới nhiều destination mà Firehose hỗ trợ, gồm các công cụ phân tích bên thứ ba và endpoint tùy chỉnh.

> **Lưu ý**
>
> Bạn có thể cấu hình gửi log của Lambda Event Function tới Firehose bằng Lambda console, AWS CLI, AWS CloudFormation và mọi AWS SDK.

## 1. Giá

**📘 Theo docs AWS**

Để biết chi tiết về giá, xem [Amazon CloudWatch pricing](https://aws.amazon.com/cloudwatch/pricing/#Vended_Logs).

## 2. Permission cần có cho log destination Firehose

**📘 Theo docs AWS**

Khi dùng Lambda console để cấu hình Firehose làm log destination của Event Function, bạn cần:

1. [Các IAM permission cần có](03-10-02-03-00-monitoring-cloudwatchlogs.md) để dùng CloudWatch Logs với Lambda.
2. [Thiết lập subscription filter với Firehose](https://docs.aws.amazon.com/AmazonCloudWatch/latest/logs/SubscriptionFilters.html#FirehoseExample). Filter này định nghĩa log event nào được gửi tới Firehose stream của bạn.

## 3. Gửi log của Lambda Event Function tới Firehose

**📘 Theo docs AWS**

Trong Lambda console, bạn có thể gửi log của Event Function trực tiếp tới Firehose sau khi tạo Event Function mới. Để làm vậy, làm theo các bước sau:

1. Đăng nhập AWS Management Console và mở Lambda console.
2. Chọn tên Event Function.
3. Chọn tab **Configuration**.
4. Chọn tab **Monitoring and operations tools**.
5. Trong phần "Logging configuration", chọn **Edit**.
6. Trong phần "Log content", chọn một log format.
7. Trong phần "Log destination", làm các bước sau:
   1. Chọn một destination service.
   2. Chọn **Create a new log group** hoặc dùng một **Existing log group**.

      > **Lưu ý**
      >
      > Nếu chọn log group có sẵn cho destination Firehose, hãy bảo đảm log group bạn chọn thuộc loại log group `Delivery`.
   3. Chọn một Firehose stream.
   4. Log group CloudWatch `Delivery` sẽ hiện ra.
8. Chọn **Save**.

> **Lưu ý**
>
> Nếu IAM role cung cấp trong console không có permission cần thiết, việc thiết lập destination sẽ thất bại. Để sửa, xem phần Permission cần có cho log destination Firehose để cấp các permission cần thiết.

## 4. Logging giữa các account

**📘 Theo docs AWS**

Bạn có thể cấu hình Lambda gửi log tới Firehose delivery stream ở một AWS account khác. Việc này cần thiết lập một destination và cấu hình permission phù hợp ở cả hai account.

Để xem hướng dẫn chi tiết về thiết lập logging giữa các account, gồm các IAM role và policy cần có, xem [Setting up a new cross-account subscription](https://docs.aws.amazon.com/AmazonCloudWatch/latest/logs/CrossAccountSubscriptions.html) trong tài liệu CloudWatch Logs.

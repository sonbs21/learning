# Sending capacity provider system logs to Amazon S3

> Nguồn: **AWS Lambda Developer Guide — Sending capacity provider system logs to Amazon S3**
> <https://docs.aws.amazon.com/lambda/latest/dg/lambda-managed-instances-monitoring-s3.html>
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
2. [Thiết lập việc gửi log tới Amazon S3](#2-thiết-lập-việc-gửi-log-tới-amazon-s3)
3. [Ghi log giữa các account](#3-ghi-log-giữa-các-account)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể gửi system log của capacity provider tới Amazon Simple Storage Service. Với Amazon S3, bạn có thể lưu log với chi phí hợp lý cho việc lưu giữ lâu dài và phân tích chúng bằng các service như Athena.

> **Lưu ý**
>
> Bạn có thể cấu hình việc gửi system log của capacity provider tới Amazon S3 bằng AWS CLI, AWS CloudFormation và mọi AWS SDK.

## 1. Giá

**📘 Theo docs AWS**

Để biết thêm về giá, xem [Amazon CloudWatch pricing](https://aws.amazon.com/cloudwatch/pricing/#Vended_Logs).

## 2. Thiết lập việc gửi log tới Amazon S3

**📘 Theo docs AWS**

Để gửi system log của capacity provider tới Amazon S3, tạo một subscription filter của CloudWatch Logs trên log group của capacity provider. Subscription filter định tuyến các log event tới Amazon S3 bucket của bạn.

Mặc định, log group của capacity provider có tên `/aws/lambda/capacity-provider/<capacity-provider-name>`. Dùng log group này khi tạo subscription filter.

Để xem hướng dẫn thiết lập subscription filter cho Amazon S3, gồm việc tạo IAM role và quyền của bucket, xem [Sending Lambda Event Function logs to Amazon S3](03-10-02-05-logging-with-s3.md).

## 3. Ghi log giữa các account

**📘 Theo docs AWS**

Bạn có thể cấu hình capacity provider gửi log tới một Amazon S3 bucket trong một AWS account khác. Việc này cần thiết lập một destination và cấu hình các quyền phù hợp ở cả hai account.

Để xem hướng dẫn thiết lập ghi log giữa các account, gồm các IAM role và policy cần thiết, xem [Setting up a new cross-account subscription](https://docs.aws.amazon.com/AmazonCloudWatch/latest/logs/CrossAccountSubscriptions.html) trong *Amazon CloudWatch User Guide*.

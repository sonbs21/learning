# Sending Lambda Event Function logs to CloudWatch Logs

> Nguồn: **AWS Lambda Developer Guide — Sending Lambda Event Function logs to CloudWatch Logs**
> <https://docs.aws.amazon.com/lambda/latest/dg/monitoring-cloudwatchlogs.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [IAM permission cần có](#1-iam-permission-cần-có)
2. [Giá](#2-giá)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Mặc định, Lambda tự động thu log của mọi Event Function invocation và gửi chúng tới CloudWatch Logs, miễn là execution role của Event Function có các permission cần thiết. Các log này mặc định được lưu trong một log group tên /aws/lambda/*&lt;function-name&gt;*. Để debug tốt hơn, bạn có thể chèn các câu lệnh logging tùy chỉnh vào code, và Lambda tích hợp chúng liền mạch với CloudWatch Logs. Nếu cần, bạn có thể cấu hình Event Function gửi log tới một group khác bằng Lambda console, AWS CLI hoặc Lambda API. Xem [Configuring CloudWatch log groups](03-10-02-03-01-monitoring-cloudwatchlogs-loggroups.md) để biết thêm.

Bạn có thể xem log của Lambda Event Function bằng Lambda console, CloudWatch console, AWS Command Line Interface (AWS CLI) hoặc CloudWatch API. Xem thêm [Viewing CloudWatch logs for Lambda Event Functions](03-10-02-03-02-monitoring-cloudwatchlogs-view.md).

> **Lưu ý**
>
> Có thể mất từ 5 tới 10 phút để log hiện ra sau một Event Function invocation.

## 1. IAM permission cần có

**📘 Theo docs AWS**

[Execution role](03-23-01-00-lambda-intro-execution-role.md) cần các permission sau để tải log lên CloudWatch Logs:

- `logs:CreateLogGroup`
- `logs:CreateLogStream`
- `logs:PutLogEvents`

Để biết thêm, xem [Using identity-based policies (IAM policies) for CloudWatch Logs](https://docs.aws.amazon.com/AmazonCloudWatch/latest/logs/iam-identity-based-access-control-cwl.html) trong *Amazon CloudWatch User Guide*.

Bạn có thể thêm các permission CloudWatch Logs này bằng AWS managed policy `AWSLambdaBasicExecutionRole` do Lambda cung cấp. Để thêm policy này vào role, chạy lệnh sau:

```
aws iam attach-role-policy --role-name your-role --policy-arn arn:aws:iam::aws:policy/service-role/AWSLambdaBasicExecutionRole
```

Xem thêm [Working with AWS managed policies in the execution role](03-23-01-02-permissions-managed-policies.md).

## 2. Giá

**📘 Theo docs AWS**

Dùng Lambda log không mất thêm phí; tuy nhiên, phí CloudWatch Logs tiêu chuẩn vẫn áp dụng. Xem thêm [CloudWatch pricing.](https://aws.amazon.com/cloudwatch/pricing/)

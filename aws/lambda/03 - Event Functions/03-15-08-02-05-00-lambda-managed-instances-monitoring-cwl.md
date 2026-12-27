# Sending capacity provider system logs to CloudWatch Logs

> Nguồn: **AWS Lambda Developer Guide — Sending capacity provider system logs to CloudWatch Logs**
> <https://docs.aws.amazon.com/lambda/latest/dg/lambda-managed-instances-monitoring-cwl.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Các quyền IAM cần thiết](#1-các-quyền-iam-cần-thiết)
2. [Giá](#2-giá)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Mặc định, Lambda tự động thu thập system log của capacity provider và gửi chúng tới CloudWatch Logs, miễn là [operator role](03-15-02-05-lambda-managed-instances-operator-role.md) của capacity provider có các quyền cần thiết. Các log này được lưu trong một log group tên `/aws/lambda/capacity-provider/<capacity-provider-name>`. Nếu cần, bạn có thể cấu hình capacity provider gửi log tới một log group khác bằng Lambda console, AWS CLI hoặc Lambda API. Để biết thêm thông tin, xem [Configuring CloudWatch log groups](03-15-08-02-05-01-lambda-managed-instances-cwl-configure.md).

Bạn có thể xem log của capacity provider bằng Lambda console, CloudWatch console, AWS Command Line Interface (AWS CLI) hoặc CloudWatch API. Để biết thêm thông tin, xem [Viewing CloudWatch logs for capacity providers](03-15-08-02-05-02-lambda-managed-instances-cwl-view-logs.md).

## 1. Các quyền IAM cần thiết

**📘 Theo docs AWS**

[Operator role](03-15-02-05-lambda-managed-instances-operator-role.md) của capacity provider cần các quyền sau để upload log lên CloudWatch Logs:

- `logs:CreateLogGroup`
- `logs:CreateLogStream`
- `logs:PutLogEvents`

Để tìm hiểu thêm, xem [Using identity-based policies (IAM policies) for CloudWatch Logs](https://docs.aws.amazon.com/AmazonCloudWatch/latest/logs/iam-identity-based-access-control-cwl.html) trong *Amazon CloudWatch User Guide*.

Bạn có thể thêm các quyền CloudWatch Logs này bằng AWS managed policy `AWSLambdaManagedEC2ResourceOperator` do Lambda cung cấp. Để thêm policy này vào role, chạy lệnh sau:

```
aws iam attach-role-policy --role-name your-role --policy-arn arn:aws:iam::aws:policy/AWSLambdaManagedEC2ResourceOperator
```

Để biết thêm thông tin, xem [Lambda operator role for Lambda Managed Instances](03-15-02-05-lambda-managed-instances-operator-role.md).

> **Quan trọng**
>
> Nếu operator role không có các quyền cần thiết, Lambda không gửi system log và không trả về lỗi. Hãy đảm bảo operator role có đúng quyền để tránh việc gửi log thất bại trong im lặng.

**💡 Giải thích thêm**

Có hai loại log, do hai role khác nhau ghi:

| Log | Log group | Role cần quyền |
| --- | --- | --- |
| System log của capacity provider | `/aws/lambda/capacity-provider/<tên>` | Operator role |
| Log của function (code của bạn) | `/aws/lambda/<tên function>` | Execution role |

Log của function còn cần đường mạng từ VPC của bạn tới CloudWatch Logs.

## 2. Giá

**📘 Theo docs AWS**

Không có phí bổ sung khi dùng system log của capacity provider; tuy nhiên, phí CloudWatch Logs tiêu chuẩn vẫn áp dụng. Để biết thêm thông tin, xem [CloudWatch pricing](https://aws.amazon.com/cloudwatch/pricing/).

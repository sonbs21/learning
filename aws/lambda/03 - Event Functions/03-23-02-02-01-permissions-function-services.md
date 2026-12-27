# Granting Event Function access to AWS services

> Nguồn: **AWS Lambda Developer Guide — Granting Event Function access to AWS services**
> <https://docs.aws.amazon.com/lambda/latest/dg/permissions-function-services.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Dùng một full JSON policy (khuyến nghị)](#1-dùng-một-full-json-policy-khuyến-nghị)
2. [Dùng add-permission](#2-dùng-add-permission)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Khi [dùng một AWS service để invoke function](03-11-00-lambda-services.md), bạn cấp quyền trong một statement trên resource-based policy. Bạn có thể áp dụng statement cho toàn bộ function, hoặc giới hạn statement vào một version hoặc alias duy nhất.

> **Lưu ý**
>
> Khi bạn thêm một trigger vào function bằng Lambda console, console cập nhật resource-based policy của function để cho phép service invoke nó. Để cấp quyền cho các account hoặc service khác không có trong Lambda console, bạn có thể dùng AWS CLI.

Chúng tôi khuyến nghị dùng `put-resource-policy` để định nghĩa một full JSON policy. Với `put-resource-policy`, bạn có thể thêm statement deny, dùng toàn bộ IAM condition key, và quản lý mọi quyền trong một tài liệu duy nhất. Bạn cũng có thể dùng `add-permission` để thêm từng statement cho các use case đơn giản.

> **Quan trọng**
>
> Dùng `put-resource-policy` sẽ thay thế mọi resource-based policy có sẵn trên tài nguyên. Nếu tài nguyên đã có quyền được định nghĩa bằng `add-permission`, `put-resource-policy` ghi đè chúng. Dùng `get-resource-policy` để lấy policy hiện có trước khi thay đổi.

## 1. Dùng một full JSON policy (khuyến nghị)

**📘 Theo docs AWS**

Policy ví dụ sau cấp cho Amazon Simple Notification Service quyền invoke một function tên `my-function`, nhưng chỉ với một topic cụ thể. Nó cũng từ chối các invocation từ một topic nhất định.

```json
{
    "Version": "2012-10-17",
    "Statement": [
        {
            "Sid": "allow-sns-my-topic",
            "Effect": "Allow",
            "Principal": {
                "Service": "sns.amazonaws.com"
            },
            "Action": "lambda:InvokeFunction",
            "Resource": "arn:aws:lambda:us-east-2:123456789012:function:my-function",
            "Condition": {
                "ArnLike": {
                    "aws:SourceArn": "arn:aws:sns:us-east-2:123456789012:my-topic"
                }
            }
        },
        {
            "Sid": "deny-sns-other-topic",
            "Effect": "Deny",
            "Principal": {
                "Service": "sns.amazonaws.com"
            },
            "Action": "lambda:InvokeFunction",
            "Resource": [
                "arn:aws:lambda:us-east-2:123456789012:function:my-function",
                "arn:aws:lambda:us-east-2:123456789012:function:my-function:*"
            ],
            "Condition": {
                "ArnLike": {
                    "aws:SourceArn": "arn:aws:sns:us-east-2:123456789012:restricted-topic"
                }
            }
        }
    ]
}
```

Lưu policy vào một file tên `policy.json` và áp dụng nó bằng `put-resource-policy`:

```
aws lambda put-resource-policy \
  --resource-arn arn:aws:lambda:us-east-2:123456789012:function:my-function \
  --policy file://policy.json
```

Với Amazon S3, nguồn là một bucket có ARN không chứa account ID. Có khả năng bạn xóa một bucket và một account khác tạo một bucket cùng tên. Dùng condition key `aws:SourceAccount` để đảm bảo chỉ các tài nguyên trong account của bạn có thể invoke function:

```json
{
    "Version": "2012-10-17",
    "Statement": [
        {
            "Sid": "allow-s3",
            "Effect": "Allow",
            "Principal": {
                "Service": "s3.amazonaws.com"
            },
            "Action": "lambda:InvokeFunction",
            "Resource": "arn:aws:lambda:us-east-2:123456789012:function:my-function",
            "Condition": {
                "StringEquals": {
                    "aws:SourceAccount": "123456789012"
                },
                "ArnLike": {
                    "aws:SourceArn": "arn:aws:s3:::my-bucket"
                }
            }
        }
    ]
}
```

**💡 Giải thích thêm**

Hai dòng quan trọng nhất là `Principal` (service nào) và `aws:SourceArn` (tài nguyên nào của service đó). Nếu chỉ có `Principal: sns.amazonaws.com`, SNS topic của **bất kỳ ai** trên AWS cũng có thể invoke function của bạn.

## 2. Dùng add-permission

**📘 Theo docs AWS**

Với các use case đơn giản, bạn có thể dùng `add-permission` để thêm từng statement. Lệnh sau cấp cho Amazon Simple Notification Service quyền invoke một function tên `my-function`:

```
aws lambda add-permission \
  --function-name my-function \
  --action lambda:InvokeFunction \
  --statement-id sns \
  --principal sns.amazonaws.com \
  --output text
```

Bạn sẽ thấy output sau:

```
{"Sid":"sns","Effect":"Allow","Principal":{"Service":"sns.amazonaws.com"},"Action":"lambda:InvokeFunction","Resource":"arn:aws:lambda:us-east-2:123456789012:function:my-function"}
```

> **Lưu ý**
>
> Nếu bạn gọi `add-permission` sau `put-resource-policy`, statement mới được nối vào JSON policy có sẵn.

Để giới hạn invocation vào một tài nguyên cụ thể, dùng tùy chọn `source-arn`:

```
aws lambda add-permission \
  --function-name my-function \
  --action lambda:InvokeFunction \
  --statement-id sns-my-topic \
  --principal sns.amazonaws.com \
  --source-arn arn:aws:sns:us-east-2:123456789012:my-topic
```

Với Amazon S3, dùng tùy chọn `source-account` với account ID của bạn:

```
aws lambda add-permission \
  --function-name my-function \
  --action lambda:InvokeFunction \
  --statement-id s3-account \
  --principal s3.amazonaws.com \
  --source-arn arn:aws:s3:::amzn-s3-demo-bucket \
  --source-account 123456789012
```

**💡 Giải thích thêm**

Lệnh đầu tiên không có `source-arn`, nên chỉ dùng để làm quen. Trong thực tế, luôn thêm `source-arn`, và thêm `source-account` khi nguồn là S3.

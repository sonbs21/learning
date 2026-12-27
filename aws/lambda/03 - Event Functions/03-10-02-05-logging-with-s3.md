# Sending Lambda Event Function logs to Amazon S3

> Nguồn: **AWS Lambda Developer Guide — Sending Lambda Event Function logs to Amazon S3**
> <https://docs.aws.amazon.com/lambda/latest/dg/logging-with-s3.html>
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
2. [Permission cần có cho log destination Amazon S3](#2-permission-cần-có-cho-log-destination-amazon-s3)
3. [Thiết lập CloudWatch Logs subscription filter để gửi log của Lambda Event Function tới Amazon S3](#3-thiết-lập-cloudwatch-logs-subscription-filter-để-gửi-log-của-lambda-event-function-tới-amazon-s3)
4. [Gửi log của Lambda Event Function tới Amazon S3](#4-gửi-log-của-lambda-event-function-tới-amazon-s3)
5. [Logging giữa các account](#5-logging-giữa-các-account)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể cấu hình Lambda Event Function gửi log trực tiếp tới Amazon S3 bằng Lambda console. Tính năng này là giải pháp tiết kiệm cho lưu trữ log dài hạn và cho phép phân tích mạnh mẽ bằng các service như Athena.

> **Lưu ý**
>
> Bạn có thể cấu hình gửi log của Lambda Event Function tới Amazon S3 bằng Lambda console, AWS CLI, AWS CloudFormation và mọi AWS SDK.

## 1. Giá

**📘 Theo docs AWS**

Để biết chi tiết về giá, xem [Amazon CloudWatch pricing](https://aws.amazon.com/cloudwatch/pricing/#Vended_Logs).

## 2. Permission cần có cho log destination Amazon S3

**📘 Theo docs AWS**

Khi dùng Lambda console để cấu hình Amazon S3 làm log destination của Event Function, bạn cần:

1. [Các IAM permission cần có](03-10-02-03-00-monitoring-cloudwatchlogs.md) để dùng CloudWatch Logs với Lambda.
2. [Thiết lập CloudWatch Logs subscription filter để gửi log của Lambda Event Function tới Amazon S3](#3-thiết-lập-cloudwatch-logs-subscription-filter-để-gửi-log-của-lambda-event-function-tới-amazon-s3). Filter này định nghĩa log event nào được gửi tới Amazon S3 bucket của bạn.

## 3. Thiết lập CloudWatch Logs subscription filter để gửi log của Lambda Event Function tới Amazon S3

**📘 Theo docs AWS**

Để gửi log từ CloudWatch Logs tới Amazon S3, bạn cần tạo một subscription filter. Filter này định nghĩa log event nào được gửi tới Amazon S3 bucket. Amazon S3 bucket phải ở cùng Region với log group.

### 3.1 Để tạo subscription filter cho Amazon S3

**📘 Theo docs AWS**

1. Tạo một Amazon Simple Storage Service (Amazon S3) bucket. Chúng tôi khuyến nghị dùng một bucket được tạo riêng cho CloudWatch Logs. Tuy nhiên, nếu muốn dùng bucket có sẵn, chuyển sang bước 2.

   Chạy lệnh sau, thay Region giữ chỗ bằng Region bạn muốn dùng:

```bash
aws s3api create-bucket --bucket amzn-s3-demo-bucket2 --create-bucket-configuration LocationConstraint=region
```

   > **Lưu ý**
   >
   > `amzn-s3-demo-bucket2` là tên Amazon S3 bucket ví dụ. Tên này đã được *giữ riêng*. Để quy trình này hoạt động, bạn phải thay nó bằng tên Amazon S3 bucket duy nhất của bạn.

   Đây là output ví dụ:

```json
{
    "Location": "/amzn-s3-demo-bucket2"
}
```

2. Tạo IAM role cấp cho CloudWatch Logs permission đưa dữ liệu vào Amazon S3 bucket. Policy này có global condition context key aws:SourceArn để giúp ngăn vấn đề bảo mật confused deputy. Xem thêm [Confused deputy prevention](https://docs.aws.amazon.com/AmazonCloudWatch/latest/logs/Subscriptions-confused-deputy.html).

   1. Dùng text editor tạo một trust policy trong file `~/TrustPolicyForCWL.json` như sau:

```json
{
    "Statement": {
        "Effect": "Allow",
        "Principal": { "Service": "logs.amazonaws.com" },
        "Condition": { 
            "StringLike": {
                "aws:SourceArn": "arn:aws:logs:region:123456789012:*"
            } 
         },
        "Action": "sts:AssumeRole"
    } 
}
```

   2. Dùng lệnh create-role để tạo IAM role, chỉ định file trust policy. Ghi lại giá trị Role.Arn trả về, vì bạn cần nó ở bước sau:

```bash
aws iam create-role \
 --role-name CWLtoS3Role \
 --assume-role-policy-document file://~/TrustPolicyForCWL.json
{
    "Role": {
        "AssumeRolePolicyDocument": {
            "Statement": {
                "Action": "sts:AssumeRole",
                "Effect": "Allow",
                "Principal": {
                    "Service": "logs.amazonaws.com"
                },
                "Condition": { 
                    "StringLike": {
                        "aws:SourceArn": "arn:aws:logs:region:123456789012:*"
                    } 
                }
            }
        },
        "RoleId": "AAOIIAH450GAB4HC5F431",
        "CreateDate": "2015-05-29T13:46:29.431Z",
        "RoleName": "CWLtoS3Role",
        "Path": "/",
        "Arn": "arn:aws:iam::123456789012:role/CWLtoS3Role"
    }
}
```

3. Tạo một permissions policy để định nghĩa CloudWatch Logs được làm những action nào trên account của bạn. Trước tiên, dùng text editor tạo một permissions policy trong file `~/PermissionsForCWL.json`:

```json
{
  "Statement": [
    {
      "Effect": "Allow",
      "Action": ["s3:PutObject"],
      "Resource": ["arn:aws:s3:::amzn-s3-demo-bucket2/*"]
    }
  ]
}
```

   Gắn permissions policy với role bằng lệnh `put-role-policy` sau:

```bash
aws iam put-role-policy --role-name CWLtoS3Role --policy-name Permissions-Policy-For-S3 --policy-document file://~/PermissionsForCWL.json
```

4. Tạo một log group `Delivery` hoặc dùng một log group `Delivery` có sẵn.

```bash
aws logs create-log-group --log-group-name my-logs --log-group-class DELIVERY --region REGION_NAME
```

5. `PutSubscriptionFilter` để thiết lập destination

```bash
aws logs put-subscription-filter
--log-group-name my-logs
--filter-name my-lambda-delivery
--filter-pattern ""
--destination-arn arn:aws:s3:::amzn-s3-demo-bucket2
--role-arn arn:aws:iam::123456789012:role/CWLtoS3Role
--region REGION_NAME
```

**💡 Giải thích thêm**

- Khối code tạo role gồm cả lệnh lẫn output: lệnh kết thúc ở dòng `--assume-role-policy-document`, phần JSON phía sau là kết quả trả về, đừng copy vào.
- Lệnh `put-subscription-filter` ở trang gốc thiếu dấu `\` cuối mỗi dòng. Dán nguyên văn thì shell coi mỗi dòng là một lệnh riêng. Thêm ` \` vào cuối mọi dòng trừ dòng cuối, hoặc viết trên một dòng.
- Thay `region`, `REGION_NAME`, `123456789012` và tên bucket bằng giá trị của bạn.

## 4. Gửi log của Lambda Event Function tới Amazon S3

**📘 Theo docs AWS**

Trong Lambda console, bạn có thể gửi log của Event Function trực tiếp tới Amazon S3 sau khi tạo Event Function mới. Để làm vậy, làm theo các bước sau:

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
      > Nếu chọn log group có sẵn cho destination Amazon S3, hãy bảo đảm log group bạn chọn thuộc loại log group `Delivery`.
   3. Chọn một Amazon S3 bucket làm destination cho log của Event Function.
   4. Log group CloudWatch `Delivery` hiện ra.
8. Chọn **Save**.

> **Lưu ý**
>
> Nếu IAM role cung cấp trong console không có các permission cần thiết, việc thiết lập destination sẽ thất bại. Để sửa, xem [Permission cần có cho log destination Amazon S3](#2-permission-cần-có-cho-log-destination-amazon-s3).

## 5. Logging giữa các account

**📘 Theo docs AWS**

Bạn có thể cấu hình Lambda gửi log tới Amazon S3 bucket ở một AWS account khác. Việc này cần thiết lập một destination và cấu hình permission phù hợp ở cả hai account.

Để xem hướng dẫn chi tiết về thiết lập logging giữa các account, gồm các IAM role và policy cần có, xem [Setting up a new cross-account subscription](https://docs.aws.amazon.com/AmazonCloudWatch/latest/logs/CrossAccountSubscriptions.html) trong tài liệu CloudWatch Logs.

# Working with AWS managed policies in the execution role

> Nguồn: **AWS Lambda Developer Guide — Working with AWS managed policies in the execution role**
> <https://docs.aws.amazon.com/lambda/latest/dg/permissions-managed-policies.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Nội dung](#0-nội-dung)

---

## 0. Nội dung

**📘 Theo docs AWS**

Các AWS managed policy sau cung cấp các quyền cần thiết để dùng tính năng của Lambda.

| Thay đổi | Mô tả | Ngày |
| --- | --- | --- |
| **[AWSLambdaMSKExecutionRole](https://console.aws.amazon.com/iam/home#policies/arn:aws:iam::aws:policy/service-role/AWSLambdaMSKExecutionRole)** – Lambda thêm quyền [kafka:DescribeClusterV2](https://docs.aws.amazon.com/MSK/2.0/APIReference/v2-clusters-clusterarn.html#v2-clusters-clusterarnget) vào policy này. | `AWSLambdaMSKExecutionRole` cấp quyền đọc và truy cập bản ghi từ một Amazon Managed Streaming for Apache Kafka (Amazon MSK) cluster, quản lý elastic network interface (ENI), và ghi vào CloudWatch Logs. | 17/06/2022 |
| **[AWSLambdaBasicExecutionRole](https://console.aws.amazon.com/iam/home#policies/arn:aws:iam::aws:policy/service-role/AWSLambdaBasicExecutionRole)** – Lambda bắt đầu theo dõi thay đổi của policy này. | `AWSLambdaBasicExecutionRole` cấp quyền upload log lên CloudWatch. | 14/02/2022 |
| **[AWSLambdaDynamoDBExecutionRole](https://console.aws.amazon.com/iam/home#policies/arn:aws:iam::aws:policy/service-role/AWSLambdaDynamoDBExecutionRole)** – Lambda bắt đầu theo dõi thay đổi của policy này. | `AWSLambdaDynamoDBExecutionRole` cấp quyền đọc bản ghi từ một Amazon DynamoDB stream và ghi vào CloudWatch Logs. | 14/02/2022 |
| **[AWSLambdaKinesisExecutionRole](https://console.aws.amazon.com/iam/home#policies/arn:aws:iam::aws:policy/service-role/AWSLambdaKinesisExecutionRole)** – Lambda bắt đầu theo dõi thay đổi của policy này. | `AWSLambdaKinesisExecutionRole` cấp quyền đọc event từ một Amazon Kinesis data stream và ghi vào CloudWatch Logs. | 14/02/2022 |
| **[AWSLambdaMSKExecutionRole](https://console.aws.amazon.com/iam/home#policies/arn:aws:iam::aws:policy/service-role/AWSLambdaMSKExecutionRole)** – Lambda bắt đầu theo dõi thay đổi của policy này. | `AWSLambdaMSKExecutionRole` cấp quyền đọc và truy cập bản ghi từ một Amazon Managed Streaming for Apache Kafka (Amazon MSK) cluster, quản lý elastic network interface (ENI), và ghi vào CloudWatch Logs. | 14/02/2022 |
| **[AWSLambdaSQSQueueExecutionRole](https://console.aws.amazon.com/iam/home#policies/arn:aws:iam::aws:policy/service-role/AWSLambdaSQSQueueExecutionRole)** – Lambda bắt đầu theo dõi thay đổi của policy này. | `AWSLambdaSQSQueueExecutionRole` cấp quyền đọc message từ một Amazon Simple Queue Service (Amazon SQS) queue và ghi vào CloudWatch Logs. | 14/02/2022 |
| **[AWSLambdaVPCAccessExecutionRole](https://console.aws.amazon.com/iam/home#policies/arn:aws:iam::aws:policy/service-role/AWSLambdaVPCAccessExecutionRole)** – Lambda bắt đầu theo dõi thay đổi của policy này. | `AWSLambdaVPCAccessExecutionRole` cấp quyền quản lý ENI trong một Amazon VPC và ghi vào CloudWatch Logs. | 14/02/2022 |
| **[AWSXRayDaemonWriteAccess](https://console.aws.amazon.com/iam/home#policies/arn:aws:iam::aws:policy/AWSXRayDaemonWriteAccess)** – Lambda bắt đầu theo dõi thay đổi của policy này. | `AWSXRayDaemonWriteAccess` cấp quyền upload dữ liệu trace lên X-Ray. | 14/02/2022 |
| **[CloudWatchLambdaInsightsExecutionRolePolicy](https://console.aws.amazon.com/iam/home#policies/arn:aws:iam::aws:policy/CloudWatchLambdaInsightsExecutionRolePolicy)** – Lambda bắt đầu theo dõi thay đổi của policy này. | `CloudWatchLambdaInsightsExecutionRolePolicy` cấp quyền ghi runtime metric vào CloudWatch Lambda Insights. | 14/02/2022 |
| **[AmazonS3ObjectLambdaExecutionRolePolicy](https://console.aws.amazon.com/iam/home#policies/arn:aws:iam::aws:policy/service-role/AmazonS3ObjectLambdaExecutionRolePolicy)** – Lambda bắt đầu theo dõi thay đổi của policy này. | `AmazonS3ObjectLambdaExecutionRolePolicy` cấp quyền tương tác với Amazon Simple Storage Service (Amazon S3) Object Lambda và ghi vào CloudWatch Logs. | 14/02/2022 |

Với một số tính năng, Lambda console cố thêm các quyền còn thiếu vào execution role trong một customer managed policy. Các policy này có thể trở nên rất nhiều. Để tránh tạo thêm policy, hãy thêm các AWS managed policy liên quan vào execution role trước khi bật tính năng.

Khi bạn dùng một [event source mapping](03-08-03-00-invocation-eventsourcemapping.md) để invoke function, Lambda dùng execution role để đọc dữ liệu event. Ví dụ, một event source mapping cho Kinesis đọc event từ một data stream và gửi chúng tới function theo batch.

Khi một service assume một role trong account của bạn, bạn có thể đưa các global condition context key `aws:SourceAccount` và `aws:SourceArn` vào trust policy của role để giới hạn quyền truy cập role chỉ cho các request do những tài nguyên dự kiến tạo ra. Để biết thêm thông tin, xem [Cross-service confused deputy prevention for AWS Security Token Service](https://docs.aws.amazon.com/IAM/latest/UserGuide/confused-deputy.html#cross-service-confused-deputy-prevention).

Ngoài các AWS managed policy, Lambda console cung cấp các template để tạo một custom policy với quyền cho các use case khác. Khi tạo một function trong Lambda console, bạn có thể chọn tạo một execution role mới với quyền từ một hoặc nhiều template. Các template này cũng được áp dụng tự động khi bạn tạo một function từ một blueprint, hoặc khi bạn cấu hình các tùy chọn cần truy cập service khác. Các template ví dụ có trong [GitHub repository](https://github.com/awsdocs/aws-lambda-developer-guide/tree/master/iam-policies) của hướng dẫn này.

**💡 Giải thích thêm**

Bảng trên thực ra là nhật ký thay đổi. Khi chọn policy, dùng bảng này nhanh hơn:

| Function của bạn | Policy cần gắn |
| --- | --- |
| Chỉ ghi log | `AWSLambdaBasicExecutionRole` |
| Nhận message từ SQS | `AWSLambdaSQSQueueExecutionRole` |
| Đọc DynamoDB Streams | `AWSLambdaDynamoDBExecutionRole` |
| Đọc Kinesis | `AWSLambdaKinesisExecutionRole` |
| Đọc Amazon MSK | `AWSLambdaMSKExecutionRole` |
| Kết nối VPC, ví dụ tới RDS | `AWSLambdaVPCAccessExecutionRole` |
| Bật tracing X-Ray | `AWSXRayDaemonWriteAccess` |

Các policy có quyền ghi CloudWatch Logs trong phần mô tả thì không cần gắn thêm `AWSLambdaBasicExecutionRole`. Chúng chỉ lo phần **nhận event**; quyền để code của bạn gọi service khác vẫn phải tự thêm.

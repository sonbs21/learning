# Capturing discarded batches for Amazon MSK and self-managed Apache Kafka event sources

> Nguồn: **AWS Lambda Developer Guide — Capturing discarded batches for Amazon MSK and self-managed Apache Kafka event sources**
> <https://docs.aws.amazon.com/lambda/latest/dg/kafka-on-failure.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Cấu hình on-failure destination cho Kafka event source mapping](#1-cấu-hình-on-failure-destination-cho-kafka-event-source-mapping)
   - [1.1. Best practice bảo mật cho Amazon S3 destination](#11-best-practice-bảo-mật-cho-amazon-s3-destination)
   - [1.2. Invocation record ví dụ cho SNS và SQS](#12-invocation-record-ví-dụ-cho-sns-và-sqs)
   - [1.3. Invocation record ví dụ cho S3 destination](#13-invocation-record-ví-dụ-cho-s3-destination)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Để giữ lại record của các event source mapping invocation thất bại, thêm một destination vào event source mapping của Event Function. Mỗi record gửi tới destination là một tài liệu JSON chứa metadata về invocation thất bại. Với Amazon S3 destination, Lambda cũng gửi toàn bộ invocation record cùng với metadata. Bạn có thể cấu hình bất kỳ Amazon SNS topic, Amazon SQS queue, Amazon S3 bucket hoặc Kafka làm destination.

Với Amazon S3 destination, bạn có thể dùng tính năng [Amazon S3 Event Notifications](https://docs.aws.amazon.com/) để nhận thông báo khi có object được upload lên S3 bucket đích. Bạn cũng có thể cấu hình S3 Event Notifications để gọi một Lambda Event Function khác nhằm xử lý tự động các batch thất bại.

Execution role của bạn phải có permission cho destination:

- **Với SQS destination:** [sqs:SendMessage](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_SendMessage.html)
- **Với SNS destination:** [sns:Publish](https://docs.aws.amazon.com/sns/latest/api/API_Publish.html)
- **Với S3 destination:** [s3:PutObject](https://docs.aws.amazon.com/AmazonS3/latest/API/API_PutObject.html) và [s3:ListBucket](https://docs.aws.amazon.com/AmazonS3/latest/API/ListObjectsV2.html)
- **Với Kafka destination:** [kafka-cluster:WriteData](https://docs.aws.amazon.com/msk/latest/developerguide/kafka-actions.html)

Bạn có thể cấu hình một Kafka topic làm on-failure destination cho Kafka event source mapping. Khi Lambda không xử lý được record sau khi dùng hết số lần retry, hoặc khi record vượt quá tuổi tối đa, Lambda gửi các record thất bại tới Kafka topic đã chỉ định để xử lý sau. Xem [Using a Kafka topic as an on-failure destination](03-11-01-12-kafka-on-failure-destination.md).

Bạn phải triển khai một VPC endpoint cho service làm on-failure destination bên trong VPC của Kafka cluster.

Ngoài ra, nếu bạn đã cấu hình KMS key trên destination, Lambda cần các permission sau tùy loại destination:

- Nếu bạn bật mã hóa bằng KMS key riêng cho S3 destination, cần [kms:GenerateDataKey](https://docs.aws.amazon.com/kms/latest/APIReference/API_GenerateDataKey.html). Nếu KMS key và S3 bucket đích nằm ở account khác với Lambda Event Function và execution role, cấu hình KMS key để tin cậy execution role, cho phép kms:GenerateDataKey.
- Nếu bạn bật mã hóa bằng KMS key riêng cho SQS destination, cần [kms:Decrypt](https://docs.aws.amazon.com/kms/latest/APIReference/API_Decrypt.html) và [kms:GenerateDataKey](https://docs.aws.amazon.com/kms/latest/APIReference/API_GenerateDataKey.html). Nếu KMS key và SQS queue đích nằm ở account khác với Lambda Event Function và execution role, cấu hình KMS key để tin cậy execution role, cho phép kms:Decrypt, kms:GenerateDataKey, [kms:DescribeKey](https://docs.aws.amazon.com/kms/latest/APIReference/API_DescribeKey.html) và [kms:ReEncrypt](https://docs.aws.amazon.com/kms/latest/APIReference/API_ReEncrypt.html).
- Nếu bạn bật mã hóa bằng KMS key riêng cho SNS destination, cần [kms:Decrypt](https://docs.aws.amazon.com/kms/latest/APIReference/API_Decrypt.html) và [kms:GenerateDataKey](https://docs.aws.amazon.com/kms/latest/APIReference/API_GenerateDataKey.html). Nếu KMS key và SNS topic đích nằm ở account khác với Lambda Event Function và execution role, cấu hình KMS key để tin cậy execution role, cho phép kms:Decrypt, kms:GenerateDataKey, [kms:DescribeKey](https://docs.aws.amazon.com/kms/latest/APIReference/API_DescribeKey.html) và [kms:ReEncrypt](https://docs.aws.amazon.com/kms/latest/APIReference/API_ReEncrypt.html).

**💡 Giải thích thêm**

| Destination | Permission trong execution role | Nội dung nhận được |
| --- | --- | --- |
| SQS | `sqs:SendMessage` | Chỉ metadata |
| SNS | `sns:Publish` | Chỉ metadata |
| S3 | `s3:PutObject`, `s3:ListBucket` | Metadata và toàn bộ invocation record |
| Kafka topic | `kafka-cluster:WriteData` | Các record thất bại |

## 1. Cấu hình on-failure destination cho Kafka event source mapping

**📘 Theo docs AWS**

Để cấu hình on-failure destination bằng console, làm theo các bước sau:

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn một function.
3. Trong **Function overview**, chọn **Add destination**.
4. Với **Source**, chọn **Event source mapping invocation**.
5. Với **Event source mapping**, chọn một event source đã cấu hình cho function này.
6. Với **Condition**, chọn **On failure**. Với event source mapping invocation, đây là điều kiện duy nhất được chấp nhận.
7. Với **Destination type**, chọn loại destination mà Lambda gửi invocation record tới.
8. Với **Destination**, chọn một resource.
9. Chọn **Save**.

Bạn cũng có thể cấu hình on-failure destination bằng AWS CLI. Ví dụ, lệnh [create-event-source-mapping](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/create-event-source-mapping.html) sau thêm một event source mapping có SQS on-failure destination vào `MyFunction`:

```
aws lambda create-event-source-mapping \
--function-name "MyFunction" \
--event-source-arn arn:aws:kafka:us-east-1:123456789012:cluster/vpc-2priv-2pub/751d2973-a626-431c-9d4e-d7975eb44dd7-2 \
--destination-config '{"OnFailure": {"Destination": "arn:aws:sqs:us-east-1:123456789012:dest-queue"}}'
```

Lệnh [update-event-source-mapping](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/update-event-source-mapping.html) sau thêm một S3 on-failure destination vào event source gắn với `uuid` đầu vào:

```
aws lambda update-event-source-mapping \
--uuid f89f8514-cdd9-4602-9e1f-01a5b77d449b \
--destination-config '{"OnFailure": {"Destination": "arn:aws:s3:::dest-bucket"}}'
```

Để gỡ một destination, truyền chuỗi rỗng làm đối số cho tham số `destination-config`:

```
aws lambda update-event-source-mapping \
--uuid f89f8514-cdd9-4602-9e1f-01a5b77d449b \
--destination-config '{"OnFailure": {"Destination": ""}}'
```

### 1.1. Best practice bảo mật cho Amazon S3 destination

**📘 Theo docs AWS**

Xóa một S3 bucket đang được cấu hình làm destination mà không gỡ destination khỏi cấu hình function có thể tạo ra rủi ro bảo mật. Nếu một người dùng khác biết tên bucket đích của bạn, họ có thể tạo lại bucket đó trong AWS account của họ. Record của các invocation thất bại sẽ được gửi tới bucket của họ, có thể làm lộ dữ liệu từ function của bạn.

> **Cảnh báo**
>
> Để đảm bảo invocation record từ Event Function không thể bị gửi tới một S3 bucket ở AWS account khác, thêm một condition vào execution role của function để giới hạn permission `s3:PutObject` ở các bucket trong account của bạn.

Ví dụ sau cho thấy một IAM policy giới hạn permission `s3:PutObject` của function ở các bucket trong account của bạn. Policy này cũng cấp cho Lambda permission `s3:ListBucket` cần để dùng S3 bucket làm destination.

```json
{
    "Version": "2012-10-17",		 	 	 
    "Statement": [
        {
            "Sid": "S3BucketResourceAccountWrite",
            "Effect": "Allow",
            "Action": [
                "s3:PutObject",
                "s3:ListBucket"
            ],
            "Resource": [
                "arn:aws:s3:::*/*",
                "arn:aws:s3:::*"
            ],
            "Condition": {
                "StringEquals": {
                    "s3:ResourceAccount": "111122223333"
                }
            }
        }
    ]
}
```

Để thêm permissions policy vào execution role của function bằng AWS Management Console hoặc AWS CLI, xem hướng dẫn trong các quy trình sau:

**Console**

**Để thêm permissions policy vào execution role của function (console)**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn Lambda Event Function có execution role bạn muốn sửa.
3. Trong tab **Configuration**, chọn **Permissions**.
4. Trong tab **Execution role**, chọn **Role name** của function để mở trang IAM console của role.
5. Thêm permissions policy vào role bằng cách làm như sau:
   1. Trong khung **Permissions policies**, chọn **Add permissions** và chọn **Create inline policy**.
   2. Trong **Policy editor**, chọn **JSON**.
   3. Dán policy bạn muốn thêm vào editor (thay thế JSON có sẵn), rồi chọn **Next**.
   4. Trong **Policy details**, nhập **Policy name**.
   5. Chọn **Create policy**.

**AWS CLI**

**Để thêm permissions policy vào execution role của Event Function (CLI)**

1. Tạo một JSON policy document có các permission cần thiết và lưu vào một thư mục trên máy.
2. Dùng lệnh IAM CLI `put-role-policy` để thêm permission vào execution role của function. Chạy lệnh sau từ thư mục bạn đã lưu JSON policy document, và thay role name, policy name cùng policy document bằng giá trị của bạn.

```
aws iam put-role-policy \
--role-name my_lambda_role \
--policy-name LambdaS3DestinationPolicy \
--policy-document file://my_policy.json
```

### 1.2. Invocation record ví dụ cho SNS và SQS

**📘 Theo docs AWS**

Ví dụ sau cho thấy những gì Lambda gửi tới một SNS topic hoặc SQS queue đích cho một Kafka event source invocation thất bại. Mỗi key bên dưới `recordsInfo` chứa cả Kafka topic và partition, phân tách bằng dấu gạch ngang. Ví dụ, với key `"Topic-0"`, `Topic` là Kafka topic và `0` là partition. Với mỗi topic và partition, bạn có thể dùng offset và dữ liệu timestamp để tìm các invocation record gốc.

```json
{
    "requestContext": {
        "requestId": "316aa6d0-8154-xmpl-9af7-85d5f4a6bc81",
        "functionArn": "arn:aws:lambda:us-east-1:123456789012:function:myfunction",
        "condition": "RetryAttemptsExhausted" | "MaximumPayloadSizeExceeded",
        "approximateInvokeCount": 1
    },
    "responseContext": { // null if record is MaximumPayloadSizeExceeded
        "statusCode": 200,
        "executedVersion": "$LATEST",
        "functionError": "Unhandled"
    },
    "version": "1.0",
    "timestamp": "2019-11-14T00:38:06.021Z",
    "KafkaBatchInfo": {
        "batchSize": 500,
        "eventSourceArn": "arn:aws:kafka:us-east-1:123456789012:cluster/vpc-2priv-2pub/751d2973-a626-431c-9d4e-d7975eb44dd7-2",
        "bootstrapServers": "...",
        "payloadSize": 2039086, // In bytes
        "recordsInfo": {
            "Topic-0": {
                "firstRecordOffset": "49601189658422359378836298521827638475320189012309704722",
                "lastRecordOffset": "49601189658422359378836298522902373528957594348623495186",
                "firstRecordTimestamp": "2019-11-14T00:38:04.835Z",
                "lastRecordTimestamp": "2019-11-14T00:38:05.580Z",
            },
            "Topic-1": {
                "firstRecordOffset": "49601189658422359378836298521827638475320189012309704722",
                "lastRecordOffset": "49601189658422359378836298522902373528957594348623495186",
                "firstRecordTimestamp": "2019-11-14T00:38:04.835Z",
                "lastRecordTimestamp": "2019-11-14T00:38:05.580Z",
            }
        }
    }
}
```

### 1.3. Invocation record ví dụ cho S3 destination

**📘 Theo docs AWS**

Với S3 destination, Lambda gửi toàn bộ invocation record cùng với metadata tới destination. Ví dụ sau cho thấy những gì Lambda gửi tới một S3 bucket đích cho một Kafka event source invocation thất bại. Ngoài mọi field của ví dụ trước cho SNS và SQS destination, field `payload` chứa invocation record gốc dưới dạng chuỗi JSON đã escape.

```json
{
    "requestContext": {
        "requestId": "316aa6d0-8154-xmpl-9af7-85d5f4a6bc81",
        "functionArn": "arn:aws:lambda:us-east-1:123456789012:function:myfunction",
        "condition": "RetryAttemptsExhausted" | "MaximumPayloadSizeExceeded",
        "approximateInvokeCount": 1
    },
    "responseContext": { // null if record is MaximumPayloadSizeExceeded
        "statusCode": 200,
        "executedVersion": "$LATEST",
        "functionError": "Unhandled"
    },
    "version": "1.0",
    "timestamp": "2019-11-14T00:38:06.021Z",
    "KafkaBatchInfo": {
        "batchSize": 500,
        "eventSourceArn": "arn:aws:kafka:us-east-1:123456789012:cluster/vpc-2priv-2pub/751d2973-a626-431c-9d4e-d7975eb44dd7-2",
        "bootstrapServers": "...",
        "payloadSize": 2039086, // In bytes
        "recordsInfo": {
            "Topic-0": {
                "firstRecordOffset": "49601189658422359378836298521827638475320189012309704722",
                "lastRecordOffset": "49601189658422359378836298522902373528957594348623495186",
                "firstRecordTimestamp": "2019-11-14T00:38:04.835Z",
                "lastRecordTimestamp": "2019-11-14T00:38:05.580Z",
            },
            "Topic-1": {
                "firstRecordOffset": "49601189658422359378836298521827638475320189012309704722",
                "lastRecordOffset": "49601189658422359378836298522902373528957594348623495186",
                "firstRecordTimestamp": "2019-11-14T00:38:04.835Z",
                "lastRecordTimestamp": "2019-11-14T00:38:05.580Z",
            }
        }
    },
    "payload": "<Whole Event>" // Only available in S3
}
```

> **Mẹo**
>
> Chúng tôi khuyến nghị bật S3 versioning trên bucket đích.

**💡 Giải thích thêm**

Hai mẫu JSON trên có comment `//` và dạng `"A" | "B"` để liệt kê các giá trị có thể có. Đây là cách mô tả, không phải JSON parse được nguyên văn.

# Retain discarded batch records for a Kinesis Data Streams event source in Lambda

> Nguồn: **AWS Lambda Developer Guide — Retain discarded batch records for a Kinesis Data Streams event source in Lambda**
> <https://docs.aws.amazon.com/lambda/latest/dg/kinesis-on-failure-destination.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Cấu hình destination cho invocation thất bại](#1-cấu-hình-destination-cho-invocation-thất-bại)
   - [1.1. Best practice bảo mật cho Amazon S3 destination](#11-best-practice-bảo-mật-cho-amazon-s3-destination)
   - [1.2. Invocation record ví dụ cho Amazon SNS và Amazon SQS](#12-invocation-record-ví-dụ-cho-amazon-sns-và-amazon-sqs)
   - [1.3. Invocation record ví dụ cho Amazon S3](#13-invocation-record-ví-dụ-cho-amazon-s3)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Việc xử lý lỗi của Kinesis event source mapping phụ thuộc vào lỗi xảy ra trước khi Event Function được gọi hay trong lúc gọi function:

- **Trước invocation:** Nếu Lambda event source mapping không gọi được function do throttling hoặc vấn đề khác, nó retry cho tới khi record hết hạn hoặc vượt quá tuổi tối đa đã cấu hình trên event source mapping ([MaximumRecordAgeInSeconds](https://docs.aws.amazon.com/lambda/latest/api/API_CreateEventSourceMapping.html#lambda-CreateEventSourceMapping-request-MaximumRecordAgeInSeconds)).
- **Trong lúc invocation:** Nếu function được gọi nhưng trả về lỗi, Lambda retry cho tới khi record hết hạn, vượt quá tuổi tối đa ([MaximumRecordAgeInSeconds](https://docs.aws.amazon.com/lambda/latest/api/API_CreateEventSourceMapping.html#lambda-CreateEventSourceMapping-request-MaximumRecordAgeInSeconds)), hoặc đạt hạn mức retry đã cấu hình ([MaximumRetryAttempts](https://docs.aws.amazon.com/lambda/latest/api/API_CreateEventSourceMapping.html#lambda-CreateEventSourceMapping-request-MaximumRetryAttempts)). Với function error, bạn cũng có thể cấu hình [BisectBatchOnFunctionError](https://docs.aws.amazon.com/lambda/latest/api/API_CreateEventSourceMapping.html#lambda-CreateEventSourceMapping-response-BisectBatchOnFunctionError), chia một batch thất bại thành hai batch nhỏ hơn, giúp cô lập record xấu và tránh timeout. Việc chia batch không tiêu tốn hạn mức retry.

Nếu các biện pháp xử lý lỗi thất bại, Lambda loại bỏ các record đó và tiếp tục xử lý các batch từ stream. Với thiết lập mặc định, điều này nghĩa là một record xấu có thể chặn việc xử lý trên shard bị ảnh hưởng tới một tuần. Để tránh việc này, cấu hình event source mapping của function với số lần retry hợp lý và tuổi record tối đa phù hợp với use case của bạn.

**💡 Giải thích thêm**

| | Lỗi trước invocation | Lỗi trong lúc invocation |
| --- | --- | --- |
| Ví dụ | Bị throttle | Function trả về lỗi |
| Dừng retry khi | Record hết hạn hoặc quá tuổi tối đa | Như bên trái, hoặc hết `MaximumRetryAttempts` |
| Chia đôi batch được không | Không áp dụng | Có, qua `BisectBatchOnFunctionError` |

## 1. Cấu hình destination cho invocation thất bại

**📘 Theo docs AWS**

Để giữ lại record của các event source mapping invocation thất bại, thêm một destination vào event source mapping của Event Function. Mỗi record gửi tới destination là một tài liệu JSON chứa metadata về invocation thất bại. Với Amazon S3 destination, Lambda cũng gửi toàn bộ invocation record cùng với metadata. Bạn có thể cấu hình bất kỳ Amazon SNS topic, Amazon SQS queue, Amazon S3 bucket hoặc Kafka làm destination.

Với Amazon S3 destination, bạn có thể dùng tính năng [Amazon S3 Event Notifications](https://docs.aws.amazon.com/) để nhận thông báo khi có object được upload lên S3 bucket đích. Bạn cũng có thể cấu hình S3 Event Notifications để gọi một Lambda Event Function khác nhằm xử lý tự động các batch thất bại.

Execution role của bạn phải có permission cho destination:

- **Với SQS destination:** [sqs:SendMessage](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_SendMessage.html)
- **Với SNS destination:** [sns:Publish](https://docs.aws.amazon.com/sns/latest/api/API_Publish.html)
- **Với S3 destination:** [s3:PutObject](https://docs.aws.amazon.com/AmazonS3/latest/API/API_PutObject.html) và [s3:ListBucket](https://docs.aws.amazon.com/AmazonS3/latest/API/ListObjectsV2.html)
- **Với Kafka destination:** [kafka-cluster:WriteData](https://docs.aws.amazon.com/msk/latest/developerguide/kafka-actions.html)

Bạn có thể cấu hình một Kafka topic làm on-failure destination cho Kafka event source mapping. Khi Lambda không xử lý được record sau khi dùng hết số lần retry, hoặc khi record vượt quá tuổi tối đa, Lambda gửi các record thất bại tới Kafka topic đã chỉ định để xử lý sau. Xem [Using a Kafka topic as an on-failure destination](03-11-01-12-kafka-on-failure-destination.md).

Nếu bạn đã bật mã hóa bằng KMS key riêng cho S3 destination, execution role của function cũng phải có permission gọi [kms:GenerateDataKey](https://docs.aws.amazon.com/kms/latest/APIReference/API_GenerateDataKey.html). Nếu KMS key và S3 bucket đích nằm ở account khác với Lambda Event Function và execution role, cấu hình KMS key để tin cậy execution role, cho phép kms:GenerateDataKey.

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

Bạn cũng có thể cấu hình on-failure destination bằng AWS Command Line Interface (AWS CLI). Ví dụ, lệnh [create-event-source-mapping](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/create-event-source-mapping.html) sau thêm một event source mapping có SQS on-failure destination vào `MyFunction`:

```
aws lambda create-event-source-mapping \
--function-name "MyFunction" \
--event-source-arn arn:aws:kinesis:us-east-2:123456789012:stream/lambda-stream \
--destination-config '{"OnFailure": {"Destination": "arn:aws:sqs:us-east-1:123456789012:dest-queue"}}'
```

Lệnh [update-event-source-mapping](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/update-event-source-mapping.html) sau cập nhật một event source mapping để gửi các invocation record thất bại tới một SNS destination sau hai lần retry, hoặc khi record cũ hơn một giờ.

```
aws lambda update-event-source-mapping \
--uuid f89f8514-cdd9-4602-9e1f-01a5b77d449b \
--maximum-retry-attempts 2 \
--maximum-record-age-in-seconds 3600 \
--destination-config '{"OnFailure": {"Destination": "arn:aws:sns:us-east-1:123456789012:dest-topic"}}'
```

Thiết lập đã cập nhật được áp dụng bất đồng bộ và chưa phản ánh trong output cho tới khi quá trình hoàn tất. Dùng lệnh [get-event-source-mapping](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/get-event-source-mapping.html) để xem trạng thái hiện tại.

Để gỡ một destination, truyền chuỗi rỗng làm đối số cho tham số `destination-config`:

```
aws lambda update-event-source-mapping \
--uuid f89f8514-cdd9-4602-9e1f-01a5b77d449b \
--destination-config '{"OnFailure": {"Destination": ""}}'
```

**💡 Giải thích thêm**

Lệnh create mẫu thiếu `--starting-position`. Tham số này là bắt buộc với Kinesis (xem [Lambda parameters for Amazon Kinesis Data Streams event source mappings](03-11-11-05-services-kinesis-parameters.md)), nên hãy thêm ví dụ `--starting-position TRIM_HORIZON`.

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

### 1.2. Invocation record ví dụ cho Amazon SNS và Amazon SQS

**📘 Theo docs AWS**

Ví dụ sau cho thấy những gì Lambda gửi tới một SQS queue hoặc SNS topic cho một Kinesis event source invocation thất bại. Vì Lambda chỉ gửi metadata cho các loại destination này, dùng các field `streamArn`, `shardId`, `startSequenceNumber` và `endSequenceNumber` để lấy record gốc đầy đủ. Mọi field hiển thị trong property `KinesisBatchInfo` luôn có mặt.

```json
{
    "requestContext": {
        "requestId": "c9b8fa9f-5a7f-xmpl-af9c-0c604cde93a5",
        "functionArn": "arn:aws:lambda:us-east-2:123456789012:function:myfunction",
        "condition": "RetryAttemptsExhausted",
        "approximateInvokeCount": 1
    },
    "responseContext": {
        "statusCode": 200,
        "executedVersion": "$LATEST",
        "functionError": "Unhandled"
    },
    "version": "1.0",
    "timestamp": "2019-11-14T00:38:06.021Z",
    "KinesisBatchInfo": {
        "shardId": "shardId-000000000001",
        "startSequenceNumber": "49601189658422359378836298521827638475320189012309704722",
        "endSequenceNumber": "49601189658422359378836298522902373528957594348623495186",
        "approximateArrivalOfFirstRecord": "2019-11-14T00:38:04.835Z",
        "approximateArrivalOfLastRecord": "2019-11-14T00:38:05.580Z",
        "batchSize": 500,
        "streamArn": "arn:aws:kinesis:us-east-2:123456789012:stream/mystream"
    }
}
```

Bạn có thể dùng thông tin này để lấy các record bị ảnh hưởng từ stream nhằm xử lý sự cố. Các record thực tế không có trong đó, nên bạn phải xử lý record này và lấy chúng từ stream trước khi chúng hết hạn và bị mất.

**💡 Giải thích thêm**

Các field trong `KinesisBatchInfo` cho biết phải tìm ở đâu: `streamArn` (stream nào), `shardId` (shard nào), và khoảng từ `startSequenceNumber` tới `endSequenceNumber` (những record nào).

### 1.3. Invocation record ví dụ cho Amazon S3

**📘 Theo docs AWS**

Ví dụ sau cho thấy những gì Lambda gửi tới một Amazon S3 bucket cho một Kinesis event source invocation thất bại. Ngoài mọi field trong ví dụ trước cho SQS và SNS destination, field `payload` chứa invocation record gốc dưới dạng một chuỗi JSON đã escape.

```json
{
    "requestContext": {
        "requestId": "c9b8fa9f-5a7f-xmpl-af9c-0c604cde93a5",
        "functionArn": "arn:aws:lambda:us-east-2:123456789012:function:myfunction",
        "condition": "RetryAttemptsExhausted",
        "approximateInvokeCount": 1
    },
    "responseContext": {
        "statusCode": 200,
        "executedVersion": "$LATEST",
        "functionError": "Unhandled"
    },
    "version": "1.0",
    "timestamp": "2019-11-14T00:38:06.021Z",
    "KinesisBatchInfo": {
        "shardId": "shardId-000000000001",
        "startSequenceNumber": "49601189658422359378836298521827638475320189012309704722",
        "endSequenceNumber": "49601189658422359378836298522902373528957594348623495186",
        "approximateArrivalOfFirstRecord": "2019-11-14T00:38:04.835Z",
        "approximateArrivalOfLastRecord": "2019-11-14T00:38:05.580Z",
        "batchSize": 500,
        "streamArn": "arn:aws:kinesis:us-east-2:123456789012:stream/mystream"
    },
    "payload": "<Whole Event>" // Only available in S3
}
```

S3 object chứa invocation record dùng quy ước đặt tên sau:

```
aws/lambda/<ESM-UUID>/<shardID>/YYYY/MM/DD/YYYY-MM-DDTHH.MM.SS-<Random UUID>
```

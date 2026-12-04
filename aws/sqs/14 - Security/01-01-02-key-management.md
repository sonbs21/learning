# Quản lý key trong Amazon SQS (Amazon SQS Key management)

> Nguồn: [Amazon SQS Key management](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-key-management.html)

Amazon SQS tích hợp với AWS Key Management Service (KMS) để quản lý các [KMS key](https://docs.aws.amazon.com/kms/latest/developerguide/concepts.html#master_keys) cho mã hóa phía server (SSE). Xem [Encryption at rest in Amazon SQS](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-server-side-encryption.html) để biết thông tin về SSE và các định nghĩa về quản lý key. Amazon SQS dùng KMS key để xác thực và bảo vệ các data key dùng để mã hóa và giải mã message. Các phần sau cung cấp thông tin về làm việc với KMS key và data key trong service Amazon SQS.

## Cấu hình permission AWS KMS (Configuring AWS KMS permissions)

Mỗi KMS key đều phải có một key policy. Lưu ý rằng bạn không thể sửa key policy của AWS managed KMS key cho Amazon SQS. Policy của KMS key này chứa permission cho tất cả các principal trong account (những principal được phép dùng Amazon SQS) để dùng các queue được mã hóa.

Amazon SQS phân biệt các bên gọi (caller) dựa trên AWS credentials của họ, dù họ dùng các AWS account, IAM user, hay IAM role khác nhau. Ngoài ra, cùng một IAM role nhưng với các scoping policy khác nhau sẽ được coi là các requester khác nhau. Tuy nhiên, khi dùng IAM role session, nếu chỉ thay đổi `RoleSessionName` mà giữ nguyên IAM role và scoping policy, thì sẽ không tạo ra các requester khác nhau. Do đó, khi chỉ định principal trong AWS KMS key policy, đừng chỉ dựa vào khác biệt về `RoleSessionName`, vì các session này sẽ được coi là cùng một requester.

Ngoài ra, bạn có thể chỉ định các permission cần thiết trong một IAM policy gán cho các principal sản xuất (produce) và tiêu thụ (consume) message đã mã hóa. Để biết thêm thông tin, xem [Using IAM Policies with AWS KMS](https://docs.aws.amazon.com/kms/latest/developerguide/iam-policies.html) trong *AWS Key Management Service Developer Guide*.

> **Lưu ý (Note)**
>
> Mặc dù bạn có thể cấu hình permission toàn cục (global) để gửi tới và nhận từ Amazon SQS, AWS KMS yêu cầu ghi rõ ARN đầy đủ của các KMS key ở các region cụ thể trong phần `Resource` của một IAM policy.

### Cấu hình permission KMS cho các AWS service (Configure KMS permissions for AWS services)

Một số AWS service đóng vai trò event source (nguồn sự kiện) có thể gửi event tới các Amazon SQS queue. Để cho phép các event source này hoạt động với queue được mã hóa, bạn phải tạo một customer managed KMS key và thêm permission vào key policy để service đó được dùng các AWS KMS API method cần thiết. Thực hiện các bước sau để cấu hình permission.

> **Cảnh báo (Warning)**
>
> Khi thay đổi KMS key dùng để mã hóa các Amazon SQS message, hãy lưu ý rằng các message hiện có đã được mã hóa bằng KMS key cũ sẽ vẫn được mã hóa bằng key đó. Để giải mã các message này, bạn phải giữ lại KMS key cũ và đảm bảo key policy của nó cấp cho Amazon SQS các permission `kms:Decrypt` và `kms:GenerateDataKey`. Sau khi chuyển sang KMS key mới để mã hóa các message mới, hãy đảm bảo tất cả message hiện có được mã hóa bằng KMS key cũ đã được xử lý và xóa khỏi queue trước khi xóa hoặc vô hiệu hóa KMS key cũ.

1. Tạo một customer managed KMS key. Để biết thêm thông tin, xem [Creating Keys](https://docs.aws.amazon.com/kms/latest/developerguide/create-keys.html) trong *AWS Key Management Service Developer Guide*.

2. Để cho phép event source của AWS service dùng các API method `kms:Decrypt` và `kms:GenerateDataKey`, hãy thêm statement sau vào KMS key policy.

   ```json
   {
      "Version":"2012-10-17",
         "Statement": [{
            "Effect": "Allow",
            "Principal": {
               "Service": "service.amazonaws.com"
            },
            "Action": [
               "kms:Decrypt",
               "kms:GenerateDataKey"
            ],
            "Resource": "*"
          }]
   }
   ```

   Thay "service" trong ví dụ trên bằng *Service name* của event source. Các event source bao gồm các service sau.

   | Event source | Service name |
   | --- | --- |
   | [Amazon CloudWatch Events](https://docs.aws.amazon.com/AmazonCloudWatch/latest/events/Create-CloudWatch-Events-Rule.html) | `events.amazonaws.com` |
   | [Amazon S3 event notifications](https://docs.aws.amazon.com/AmazonS3/latest/userguide/NotificationHowTo.html) | `s3.amazonaws.com` |
   | [Amazon SNS topic subscriptions](https://docs.aws.amazon.com/sns/latest/dg/sns-tutorial-create-subscribe-endpoint-to-topic.html) | `sns.amazonaws.com` |

3. [Cấu hình một SSE queue hiện có (Configure an existing SSE queue)](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-configure-sse-existing-queue.html) bằng ARN của KMS key của bạn.

4. Cung cấp ARN của queue được mã hóa cho event source.

### Cấu hình permission AWS KMS cho producer (Configure AWS KMS permissions for producers)

Khi [data key reuse period](#hiểu-về-data-key-reuse-period-understanding-the-data-key-reuse-period) hết hạn, lời gọi `SendMessage` hoặc `SendMessageBatch` tiếp theo của producer cũng sẽ kích hoạt các lời gọi tới `kms:Decrypt` và `kms:GenerateDataKey`. Lời gọi `kms:Decrypt` nhằm xác minh tính toàn vẹn của data key mới trước khi dùng nó. Do đó, producer phải có các permission `kms:Decrypt` và `kms:GenerateDataKey` cho KMS key.

Thêm statement sau vào IAM policy của producer. Nhớ dùng đúng giá trị ARN cho key resource và queue resource.

```json
{
    "Version":"2012-10-17",
    "Statement": [
        {
            "Effect": "Allow",
            "Action": [
                "kms:Decrypt",
                "kms:GenerateDataKey"
            ],
            "Resource": "arn:aws:kms:us-east-2:123456789012:key/111112222233333"
        },
        {
            "Effect": "Allow",
            "Action": [
                "sqs:SendMessage"
            ],
            "Resource": "arn:aws:sqs:*:123456789012:MyQueue"
        }
    ]
}
```

### Cấu hình permission AWS KMS cho consumer (Configure AWS KMS permissions for consumers)

Khi data key reuse period hết hạn, lời gọi `ReceiveMessage` tiếp theo của consumer cũng sẽ kích hoạt một lời gọi tới `kms:Decrypt`, để xác minh tính toàn vẹn của data key mới trước khi dùng nó. Do đó, consumer phải có permission `kms:Decrypt` cho mọi KMS key được dùng để mã hóa message trong queue được chỉ định. Nếu queue đóng vai trò là một [dead-letter queue](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-dead-letter-queues.html), consumer cũng phải có permission `kms:Decrypt` cho mọi KMS key được dùng để mã hóa message trong source queue. Thêm statement sau vào IAM policy của consumer. Nhớ dùng đúng giá trị ARN cho key resource và queue resource.

```json
{
    "Version":"2012-10-17",
    "Statement": [
        {
            "Effect": "Allow",
            "Action": [
                "kms:Decrypt"
            ],
            "Resource": "arn:aws:kms:us-east-2:123456789012:key/111112222233333"
        },
        {
            "Effect": "Allow",
            "Action": [
                "sqs:ReceiveMessage"
            ],
            "Resource": "arn:aws:sqs:*:123456789012:MyQueue"
        }
    ]
}
```

### Cấu hình permission AWS KMS có bảo vệ khỏi confused deputy (Configure AWS KMS permissions with confused deputy protection)

Khi principal trong một statement của key policy là một [AWS service principal](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_elements_principal.html#principal-services), bạn có thể dùng các global condition key [`aws:SourceArn`](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_condition-keys.html#condition-keys-sourcearn) hoặc [`aws:SourceAccount`](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_condition-keys.html#condition-keys-sourceaccount) để bảo vệ khỏi [kịch bản confused deputy (confused deputy scenario)](https://docs.aws.amazon.com/IAM/latest/UserGuide/confused-deputy.html). Để dùng các condition key này, hãy đặt giá trị là Amazon Resource Name (ARN) của resource đang được mã hóa. Nếu bạn không biết ARN của resource, hãy dùng `aws:SourceAccount` thay thế.

Trong KMS key policy này, một resource cụ thể thuộc *service*, được sở hữu bởi account `111122223333`, được phép gọi KMS cho các action `Decrypt` và `GenerateDataKey` — những action xảy ra khi dùng SSE của Amazon SQS.

```json
{
    "Version":"2012-10-17",
    "Statement": [
        {
            "Effect": "Allow",
            "Principal": {
                "Service": "sqs.amazonaws.com"
            },
            "Action": [
                "kms:GenerateDataKey",
                "kms:Decrypt"
            ],
            "Resource": "*",
            "Condition": {
                "ArnEquals": {
                    "aws:SourceArn": [
                        "arn:aws:sqs:us-west-1:111122223333:resource"
                    ]
                }
            }
        }
    ]
}
```

Khi dùng các Amazon SQS queue có bật SSE, các service sau hỗ trợ `aws:SourceArn`:

- Amazon SNS
- Amazon S3
- CloudWatch Events
- AWS Lambda
- CodeBuild
- Connect Customer Customer Profiles
- AWS Auto Scaling
- Amazon Chime

> **Ghi chú của người dịch:** "Connect Customer Customer Profiles" trong bản gốc bị lặp chữ; tên đúng là *Amazon Connect Customer Profiles*.

## Hiểu về data key reuse period (Understanding the data key reuse period)

[Data key reuse period](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-server-side-encryption.html#sqs-sse-key-terms) xác định khoảng thời gian tối đa để Amazon SQS tái sử dụng cùng một data key. Khi data key reuse period kết thúc, Amazon SQS tạo một data key mới. Lưu ý các hướng dẫn sau về reuse period.

- Reuse period ngắn hơn mang lại bảo mật tốt hơn nhưng dẫn tới nhiều lời gọi tới AWS KMS hơn, có thể phát sinh chi phí vượt Free Tier.
- Mặc dù data key được cache riêng cho mã hóa và cho giải mã, reuse period áp dụng cho cả hai bản sao của data key.
- Khi data key reuse period kết thúc, lời gọi `SendMessage` hoặc `SendMessageBatch` tiếp theo thường kích hoạt một lời gọi tới method `GenerateDataKey` của AWS KMS để lấy data key mới. Ngoài ra, các lời gọi `SendMessage` và `ReceiveMessage` tiếp theo sẽ mỗi cái kích hoạt một lời gọi tới `Decrypt` của AWS KMS để xác minh tính toàn vẹn của data key trước khi dùng nó.
- Các [principal](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_elements.html#Principal) (AWS account hoặc user) không dùng chung data key (message được gửi bởi các principal khác nhau luôn có data key riêng). Do đó, số lượng lời gọi tới AWS KMS là bội số của số principal khác nhau được dùng trong data key reuse period.

## Ước tính chi phí AWS KMS (Estimating AWS KMS costs)

Để dự đoán chi phí và hiểu rõ hơn hóa đơn AWS, bạn có thể muốn biết Amazon SQS dùng KMS key của bạn thường xuyên như thế nào.

> **Lưu ý (Note)**
>
> Mặc dù công thức sau có thể cho bạn ý niệm khá tốt về chi phí dự kiến, chi phí thực tế có thể cao hơn do tính chất phân tán của Amazon SQS.

Để tính số lượng API request (`R`) *cho mỗi queue*, dùng công thức sau:

```
R = (B / D) * (2 * P + C)
```

`B` là chu kỳ tính phí (billing period, tính bằng giây).

`D` là [data key reuse period](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-server-side-encryption.html#sqs-sse-key-terms) (tính bằng giây).

`P` là số [principal](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_elements.html#Principal) sản xuất (producing) gửi message tới Amazon SQS queue.

`C` là số principal tiêu thụ (consuming) nhận message từ Amazon SQS queue.

> **Quan trọng (Important)**
>
> Nhìn chung, principal sản xuất tốn gấp đôi chi phí so với principal tiêu thụ. Để biết thêm thông tin, xem [Understanding the data key reuse period](#hiểu-về-data-key-reuse-period-understanding-the-data-key-reuse-period).
>
> Nếu producer và consumer là các user khác nhau, chi phí sẽ tăng.

Sau đây là các ví dụ tính toán. Để biết thông tin giá chính xác, xem [AWS Key Management Service Pricing](https://aws.amazon.com/kms/pricing/).

### Ví dụ 1: Tính số lời gọi AWS KMS API cho 2 principal và 1 queue (Example 1: Calculating the number of AWS KMS API calls for 2 principals and 1 queue)

Ví dụ này giả định:

- Chu kỳ tính phí là từ 1 đến 31 tháng 1 (2.678.400 giây).
- Data key reuse period được đặt là 5 phút (300 giây).
- Có 1 queue.
- Có 1 principal sản xuất và 1 principal tiêu thụ.

```
(2,678,400 / 300) * (2 * 1 + 1) = 26,784
```

### Ví dụ 2: Tính số lời gọi AWS KMS API cho nhiều producer, consumer và 2 queue (Example 2: Calculating the number of AWS KMS API calls for multiple producers and consumers and 2 queues)

Ví dụ này giả định:

- Chu kỳ tính phí là từ 1 đến 28 tháng 2 (2.419.200 giây).
- Data key reuse period được đặt là 24 giờ (86.400 giây).
- Có 2 queue.
- Queue thứ nhất có 3 principal sản xuất và 1 principal tiêu thụ.
- Queue thứ hai có 5 principal sản xuất và 2 principal tiêu thụ.

```
(2,419,200 / 86,400 * (2 * 3 + 1)) + (2,419,200 / 86,400 * (2 * 5 + 2)) = 532
```

> **Ghi chú của người dịch:** kiểm tra lại phép tính: 2.419.200 / 86.400 = 28; 28 × 7 = 196; 28 × 12 = 336; 196 + 336 = 532. Ở ví dụ 1: 2.678.400 / 300 = 8.928; 8.928 × 3 = 26.784.

## Lỗi AWS KMS (AWS KMS errors)

Khi làm việc với Amazon SQS và AWS KMS, bạn có thể gặp lỗi. Các tài liệu tham khảo sau mô tả các lỗi và giải pháp xử lý có thể có.

- [Common AWS KMS errors](https://docs.aws.amazon.com/kms/latest/APIReference/CommonErrors.html)
- [AWS KMS Decrypt errors](https://docs.aws.amazon.com/kms/latest/APIReference/API_Decrypt.html#API_Decrypt_Errors)
- [AWS KMS GenerateDataKey errors](https://docs.aws.amazon.com/kms/latest/APIReference/API_GenerateDataKey.html#API_GenerateDataKey_Errors)

# Sử dụng mã hóa phía server với Amazon SQS queue (Using server-side encryption with Amazon SQS queues)

> Nguồn: [Using server-side encryption with Amazon SQS queues](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-java-configure-sse.html)

Sử dụng AWS SDK for Java để thêm mã hóa phía server (server-side encryption – SSE) cho một Amazon SQS queue. Mỗi queue sử dụng một KMS key của AWS Key Management Service (AWS KMS) để sinh ra các data encryption key. Ví dụ này sử dụng AWS managed KMS key dành cho Amazon SQS.

Để biết thêm thông tin về việc sử dụng SSE và vai trò của KMS key, xem [Encryption at rest in Amazon SQS](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-server-side-encryption.html).

## Thêm SSE cho một queue đã tồn tại (Adding SSE to an existing queue)

Để bật mã hóa phía server cho một queue đã tồn tại, hãy dùng method [`SetQueueAttributes`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_SetQueueAttributes.html) để đặt attribute `KmsMasterKeyId`.

Ví dụ code sau đặt AWS KMS key là AWS managed KMS key dành cho Amazon SQS. Ví dụ cũng đặt [thời gian tái sử dụng AWS KMS key (AWS KMS key reuse period)](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-server-side-encryption.html#sqs-sse-key-terms) là 140 giây.

Trước khi chạy code ví dụ, hãy đảm bảo bạn đã thiết lập AWS credentials. Để biết thêm thông tin, xem [Set up AWS Credentials and Region for Development](https://docs.aws.amazon.com/sdk-for-java/latest/developer-guide/setup.html#setup-credentials) trong *AWS SDK for Java 2.x Developer Guide*.

```java
    public static void addEncryption(String queueName, String kmsMasterKeyAlias) {
        SqsClient sqsClient = SqsClient.create();

        GetQueueUrlRequest urlRequest = GetQueueUrlRequest.builder()
                .queueName(queueName)
                .build();

        GetQueueUrlResponse getQueueUrlResponse;
        try {
            getQueueUrlResponse = sqsClient.getQueueUrl(urlRequest);
        } catch (QueueDoesNotExistException e) {
            LOGGER.error(e.getMessage(), e);
            throw new RuntimeException(e);
        }
        String queueUrl = getQueueUrlResponse.queueUrl();


        Map<QueueAttributeName, String> attributes = Map.of(
                QueueAttributeName.KMS_MASTER_KEY_ID, kmsMasterKeyAlias,
                QueueAttributeName.KMS_DATA_KEY_REUSE_PERIOD_SECONDS, "140" // Đặt data key reuse period là 140 giây.
        );                                                                  // Đây là khoảng thời gian SQS có thể tái sử dụng data key trước khi yêu cầu key mới từ KMS.

        SetQueueAttributesRequest attRequest = SetQueueAttributesRequest.builder()
                .queueUrl(queueUrl)
                .attributes(attributes)
                .build();
        try {
            sqsClient.setQueueAttributes(attRequest);
            LOGGER.info("The attributes have been applied to {}", queueName);
        } catch (InvalidAttributeNameException | InvalidAttributeValueException e) {
            LOGGER.error(e.getMessage(), e);
            throw new RuntimeException(e);
        } finally {
            sqsClient.close();
        }
    }
```

## Tắt SSE cho một queue (Disabling SSE for a queue)

Để tắt mã hóa phía server cho một queue đã tồn tại, hãy đặt attribute `KmsMasterKeyId` thành chuỗi rỗng (empty string) bằng method `SetQueueAttributes`.

> **Quan trọng (Important)**
>
> `null` không phải là giá trị hợp lệ cho `KmsMasterKeyId`.

## Tạo queue có SSE (Creating a queue with SSE)

Để bật SSE ngay khi tạo queue, hãy thêm attribute `KmsMasterKeyId` vào API method [`CreateQueue`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_CreateQueue.html).

Ví dụ sau tạo một queue mới với SSE được bật. Queue sử dụng AWS managed KMS key dành cho Amazon SQS. Ví dụ cũng đặt [AWS KMS key reuse period](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-server-side-encryption.html#sqs-sse-key-terms) là 160 giây.

> **Ghi chú của người dịch:** văn bản gốc ghi 160 giây, nhưng code bên dưới thực tế đặt giá trị `"140"`.

Trước khi chạy code ví dụ, hãy đảm bảo bạn đã thiết lập AWS credentials. Để biết thêm thông tin, xem [Set up AWS Credentials and Region for Development](https://docs.aws.amazon.com/sdk-for-java/latest/developer-guide/setup.html#setup-credentials) trong *AWS SDK for Java 2.x Developer Guide*.

```java
// Tạo một SqsClient cho Region được chỉ định.
SqsClient sqsClient = SqsClient.builder().region(Region.US_WEST_1).build();

// Tạo một hashmap chứa các attribute. Thêm key alias và reuse period vào hashmap.
HashMap<QueueAttributeName, String> attributes = new HashMap<QueueAttributeName, String>();
final String kmsMasterKeyAlias = "alias/aws/sqs";  // alias của AWS managed KMS key dành cho Amazon SQS.
attributes.put(QueueAttributeName.KMS_MASTER_KEY_ID, kmsMasterKeyAlias);
attributes.put(QueueAttributeName.KMS_DATA_KEY_REUSE_PERIOD_SECONDS, "140");

// Thêm các attribute vào CreateQueueRequest.
CreateQueueRequest createQueueRequest =
                CreateQueueRequest.builder()
                        .queueName(queueName)
                        .attributes(attributes)
                        .build();
sqsClient.createQueue(createQueueRequest);
```

## Lấy các attribute SSE (Retrieving SSE attributes)

Để biết thông tin về việc lấy các attribute của queue, xem [Examples](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_GetQueueAttributes.html#API_GetQueueAttributes_Examples) trong *Amazon Simple Queue Service API Reference*.

Để lấy KMS key ID hoặc data key reuse period của một queue cụ thể, hãy chạy method [`GetQueueAttributes`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_GetQueueAttributes.html) và lấy các giá trị `KmsMasterKeyId` và `KmsDataKeyReusePeriodSeconds`.

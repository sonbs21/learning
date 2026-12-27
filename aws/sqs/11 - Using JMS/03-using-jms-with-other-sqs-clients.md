# Sử dụng Java Message Service với các Amazon SQS client khác (Using the Java Message Service with other Amazon SQS clients)

> Nguồn: [Using the Java Message Service with other Amazon SQS clients](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-jms-client-with-sqs-clients.html)

Việc sử dụng Amazon SQS Java Message Service (JMS) Client với AWS SDK giới hạn kích thước message của Amazon SQS ở mức 256 KB. Tuy nhiên, bạn có thể tạo một JMS provider bằng bất kỳ Amazon SQS client nào. Ví dụ, bạn có thể dùng JMS Client với Amazon SQS Extended Client Library for Java để gửi một Amazon SQS message chứa tham chiếu (reference) tới một message payload (tối đa 2 GB) nằm trong Amazon S3. Để biết thêm thông tin, xem [Managing large Amazon SQS messages using Java and Amazon S3](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-s3-messages.html).

> **Ghi chú của người dịch:** con số 256 KB ở trên có thể đã cũ. Các trang khác của guide này (ví dụ phần batch action) dùng giới hạn 1 MiB (1.048.576 byte); hãy đối chiếu với trang [Amazon SQS message quotas](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/quotas-messages.html).

Ví dụ code Java sau tạo JMS provider cho Extended Client Library.

Xem các điều kiện tiên quyết trong [Prerequisites for working with JMS and Amazon SQS](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/prerequisites.html) trước khi chạy thử ví dụ này.

```java
AmazonS3 s3 = new AmazonS3Client(credentials);
Region s3Region = Region.getRegion(Regions.US_WEST_2);
s3.setRegion(s3Region);
 
// Đặt tên Amazon S3 bucket, và đặt một lifecycle rule trên bucket để
// xóa vĩnh viễn các object sau một số ngày nhất định kể từ ngày tạo của mỗi object.
// Tiếp theo, tạo bucket, và cho phép lưu các message object trong bucket.
BucketLifecycleConfiguration.Rule expirationRule = new BucketLifecycleConfiguration.Rule();
expirationRule.withExpirationInDays(14).withStatus("Enabled");
BucketLifecycleConfiguration lifecycleConfig = new BucketLifecycleConfiguration().withRules(expirationRule);
 
s3.createBucket(s3BucketName);
s3.setBucketLifecycleConfiguration(s3BucketName, lifecycleConfig);
System.out.println("Bucket created and configured.");

// Đặt cấu hình SQS extended client với hỗ trợ payload lớn được bật.
ExtendedClientConfiguration extendedClientConfig = new ExtendedClientConfiguration()
    .withLargePayloadSupportEnabled(s3, s3BucketName);
 
AmazonSQS sqsExtended = new AmazonSQSExtendedClient(new AmazonSQSClient(credentials), extendedClientConfig);
Region sqsRegion = Region.getRegion(Regions.US_WEST_2);
sqsExtended.setRegion(sqsRegion);
```

Ví dụ code Java sau tạo connection factory:

```java
// Tạo connection factory dùng credential provider từ biến môi trường.
// Truyền Amazon SQS Extended Client đã cấu hình vào JMS connection factory.
SQSConnectionFactory connectionFactory = new SQSConnectionFactory(
        new ProviderConfiguration(),
        sqsExtended
        );
 
// Tạo connection.
SQSConnection connection = connectionFactory.createConnection();
```

> **Ghi chú của người dịch:** code dùng các API đã cũ (deprecated) của AWS SDK for Java 1.x như `new AmazonS3Client(...)`, `new AmazonSQSClient(...)` và `setRegion(...)`. Biến `credentials` và `s3BucketName` không được khai báo trong đoạn code. Ngoài ra, comment "dùng credential provider từ biến môi trường" không khớp với code — credential thực tế là biến `credentials` được truyền vào lúc tạo client.

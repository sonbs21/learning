# Cấu hình tag cho một Amazon SQS queue (Configuring tags for an Amazon SQS queue)

> Nguồn: [Configuring tags for an Amazon SQS queue](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-java-add-update-remove-tag-queue.html)

Sử dụng cost-allocation tag để giúp tổ chức và nhận diện các Amazon SQS queue của bạn. Các ví dụ sau cho thấy cách cấu hình tag bằng AWS SDK for Java. Để biết thêm thông tin, xem [Amazon SQS cost allocation tags](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-queue-tags.html).

Trước khi chạy code ví dụ, hãy đảm bảo bạn đã thiết lập AWS credentials. Để biết thêm thông tin, xem [Set up AWS Credentials and Region for Development](https://docs.aws.amazon.com/sdk-for-java/latest/developer-guide/setup.html#setup-credentials) trong *AWS SDK for Java 2.x Developer Guide*.

## Liệt kê tag (Listing tags)

Để liệt kê các tag của một queue, hãy dùng method `ListQueueTags`.

```java
// Tạo một SqsClient cho region được chỉ định.
SqsClient sqsClient = SqsClient.builder().region(Region.US_WEST_1).build();

// Lấy queue URL.
String queueName = "MyStandardQ1";
GetQueueUrlResponse getQueueUrlResponse =
        sqsClient.getQueueUrl(GetQueueUrlRequest.builder().queueName(queueName).build());
String queueUrl = getQueueUrlResponse.queueUrl();

// Tạo ListQueueTagsRequest.
final ListQueueTagsRequest listQueueTagsRequest =
                                  ListQueueTagsRequest.builder().queueUrl(queueUrl).build();

// Lấy danh sách tag của queue và in ra.
final ListQueueTagsResponse listQueueTagsResponse =
                                  sqsClient.listQueueTags(listQueueTagsRequest);
System.out.println(String.format("ListQueueTags: \tTags for queue %s are %s.\n",
                queueName, listQueueTagsResponse.tags() ));
```

## Thêm hoặc cập nhật tag (Adding or updating tags)

Để thêm hoặc cập nhật giá trị tag cho một queue, hãy dùng method `TagQueue`.

```java
 // Tạo một SqsClient cho Region được chỉ định.
SqsClient sqsClient = SqsClient.builder().region(Region.US_WEST_1).build();

// Lấy queue URL.
String queueName = "MyStandardQ1";
GetQueueUrlResponse getQueueUrlResponse =
        sqsClient.getQueueUrl(GetQueueUrlRequest.builder().queueName(queueName).build());
String queueUrl = getQueueUrlResponse.queueUrl();

// Tạo một hashmap chứa các tag.
final HashMap<String, String> addedTags = new HashMap<>();
        addedTags.put("Team", "Development");
        addedTags.put("Priority", "Beta");
        addedTags.put("Accounting ID", "456def");

// Tạo TagQueueRequest và thêm các tag vào queue.
final TagQueueRequest tagQueueRequest = TagQueueRequest.builder()
        .queueUrl(queueUrl)
        .tags(addedTags)
        .build();
sqsClient.tagQueue(tagQueueRequest);
```

## Xóa tag (Removing tags)

Để xóa một hoặc nhiều tag khỏi queue, hãy dùng method `UntagQueue`. Ví dụ sau xóa tag `Accounting ID`.

```java

// Tạo UntagQueueRequest.
final UntagQueueRequest untagQueueRequest = UntagQueueRequest.builder()
        .queueUrl(queueUrl)
        .tagKeys("Accounting ID")
        .build();

// Xóa tag khỏi queue này.
sqsClient.untagQueue(untagQueueRequest);
```

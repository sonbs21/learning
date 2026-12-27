# Bật buffer phía client và gom batch request với Amazon SQS (Enabling client-side buffering and request batching with Amazon SQS)

> Nguồn: [Enabling client-side buffering and request batching with Amazon SQS](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-client-side-buffering-request-batching.html)

[AWS SDK for Java](https://aws.amazon.com/sdkforjava/) có sẵn `AmazonSQSBufferedAsyncClient` để truy cập Amazon SQS. Client này cho phép gom batch request (request batching) một cách đơn giản bằng buffer phía client (client-side buffering). Các lời gọi từ client trước tiên được đưa vào buffer, rồi được gửi đi dưới dạng một batch request tới Amazon SQS.

Buffer phía client cho phép tối đa 10 request được đưa vào buffer và gửi đi dưới dạng một batch request, giúp giảm chi phí sử dụng Amazon SQS và giảm số lượng request được gửi. `AmazonSQSBufferedAsyncClient` buffer cả các lời gọi đồng bộ (synchronous) lẫn bất đồng bộ (asynchronous). Các request được gom batch cùng với việc hỗ trợ [long polling](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-short-and-long-polling.html) cũng có thể giúp tăng thông lượng (throughput). Để biết thêm thông tin, xem [Increasing throughput using horizontal scaling and action batching with Amazon SQS](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-throughput-horizontal-scaling-and-batching.html).

Vì `AmazonSQSBufferedAsyncClient` implement cùng interface với `AmazonSQSAsyncClient`, việc chuyển từ `AmazonSQSAsyncClient` sang `AmazonSQSBufferedAsyncClient` thường chỉ cần thay đổi tối thiểu trong code hiện có.

> **Lưu ý (Note)**
>
> Amazon SQS Buffered Asynchronous Client hiện chưa hỗ trợ FIFO queue.

## Sử dụng AmazonSQSBufferedAsyncClient (Using AmazonSQSBufferedAsyncClient)

Trước khi bắt đầu, hãy hoàn thành các bước trong [Setting up Amazon SQS](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-setting-up.html).

### AWS SDK for Java 1.x

Với AWS SDK for Java 1.x, bạn có thể tạo một `AmazonSQSBufferedAsyncClient` mới theo ví dụ sau:

```java
// Tạo Amazon SQS async client cơ bản
final AmazonSQSAsync sqsAsync = new AmazonSQSAsyncClient();
 
// Tạo buffered client
final AmazonSQSAsync bufferedSqs = new AmazonSQSBufferedAsyncClient(sqsAsync);
```

Sau khi tạo `AmazonSQSBufferedAsyncClient` mới, bạn có thể dùng nó để gửi nhiều request tới Amazon SQS (giống như với `AmazonSQSAsyncClient`), ví dụ:

```java
final CreateQueueRequest createRequest = new CreateQueueRequest().withQueueName("MyQueue");
 
final CreateQueueResult res = bufferedSqs.createQueue(createRequest);
 
final SendMessageRequest request = new SendMessageRequest();
final String body = "Your message text" + System.currentTimeMillis();
request.setMessageBody( body );
request.setQueueUrl(res.getQueueUrl());
 
final Future<SendMessageResult> sendResult = bufferedSqs.sendMessageAsync(request);
 
final ReceiveMessageRequest receiveRq = new ReceiveMessageRequest()
    .withMaxNumberOfMessages(1)
    .withQueueUrl(queueUrl);
final ReceiveMessageResult rx = bufferedSqs.receiveMessage(receiveRq);
```

### Cấu hình AmazonSQSBufferedAsyncClient (Configuring AmazonSQSBufferedAsyncClient)

`AmazonSQSBufferedAsyncClient` được cấu hình sẵn với các thiết lập phù hợp cho hầu hết các trường hợp sử dụng. Bạn có thể cấu hình thêm `AmazonSQSBufferedAsyncClient`, ví dụ:

1. Tạo một instance của class `QueueBufferConfig` với các tham số cấu hình cần thiết.
2. Truyền instance đó vào constructor của `AmazonSQSBufferedAsyncClient`.

```java
// Tạo Amazon SQS async client cơ bản
final AmazonSQSAsync sqsAsync = new AmazonSQSAsyncClient();
 
final QueueBufferConfig config = new QueueBufferConfig()
    .withMaxInflightReceiveBatches(5)
    .withMaxDoneReceiveBatches(15);
 
// Tạo buffered client
final AmazonSQSAsync bufferedSqs = new AmazonSQSBufferedAsyncClient(sqsAsync, config);
```

**Các tham số cấu hình của QueueBufferConfig (QueueBufferConfig configuration parameters)**

| Tham số (Parameter) | Giá trị mặc định (Default value) | Mô tả (Description) |
| --- | --- | --- |
| longPoll | true | Khi `longPoll` được đặt là `true`, `AmazonSQSBufferedAsyncClient` cố gắng dùng long polling khi tiêu thụ (consume) message. |
| longPollWaitTimeoutSeconds | 20 s | Khoảng thời gian tối đa (tính bằng giây) mà một lời gọi `ReceiveMessage` bị giữ (block) trên server, chờ message xuất hiện trong queue trước khi trả về một kết quả nhận rỗng. Khi long polling bị tắt, thiết lập này không có tác dụng. |
| maxBatchOpenMs | 200 ms | Khoảng thời gian tối đa (tính bằng mili giây) mà một lời gọi gửi đi (outgoing call) chờ các lời gọi khác để gom batch các message cùng loại.<br />Giá trị càng cao, càng cần ít batch hơn để thực hiện cùng một lượng công việc (tuy nhiên, lời gọi đầu tiên trong batch phải chờ lâu hơn).<br />Khi bạn đặt tham số này là `0`, các request được gửi sẽ không chờ các request khác, tức là thực chất tắt việc gom batch. |
| maxBatchSize | 10 request mỗi batch | Số lượng message tối đa được gom batch cùng nhau trong một request. Giá trị càng cao, càng cần ít batch hơn để thực hiện cùng số lượng request. 10 request mỗi batch là giá trị tối đa cho phép của Amazon SQS. |
| maxBatchSizeBytes | 1 MiB | Kích thước tối đa của một batch message, tính bằng byte, mà client cố gắng gửi tới Amazon SQS. 1 MiB là giá trị tối đa cho phép của Amazon SQS. |
| maxDoneReceiveBatches | 10 batch | Số lượng receive batch tối đa mà `AmazonSQSBufferedAsyncClient` lấy trước (prefetch) và lưu ở phía client.<br />Giá trị càng cao, càng nhiều receive request được đáp ứng mà không cần gọi tới Amazon SQS (tuy nhiên, càng nhiều message được prefetch thì chúng càng nằm lâu trong buffer, khiến visibility timeout của chính chúng hết hạn). `0` nghĩa là tắt hoàn toàn việc prefetch message và message chỉ được tiêu thụ khi có yêu cầu (on demand). |
| maxInflightOutboundBatches | 5 batch | Số lượng outbound batch đang hoạt động tối đa có thể được xử lý cùng lúc.<br />Giá trị càng cao, outbound batch được gửi càng nhanh (tùy thuộc vào các giới hạn như CPU hoặc băng thông) và `AmazonSQSBufferedAsyncClient` tiêu tốn càng nhiều thread. |
| maxInflightReceiveBatches | 10 batch | Số lượng receive batch đang hoạt động tối đa có thể được xử lý cùng lúc.<br />Giá trị càng cao, càng nhận được nhiều message (tùy thuộc vào các giới hạn như CPU hoặc băng thông), và `AmazonSQSBufferedAsyncClient` tiêu tốn càng nhiều thread. `0` nghĩa là tắt hoàn toàn việc prefetch message và message chỉ được tiêu thụ khi có yêu cầu. |
| visibilityTimeoutSeconds | -1 | Khi tham số này được đặt là một giá trị dương khác 0, visibility timeout đặt ở đây sẽ ghi đè (override) visibility timeout được đặt trên queue mà message được tiêu thụ. `-1` nghĩa là dùng thiết lập mặc định của queue.<br />Bạn không thể đặt visibility timeout là `0`. |

### AWS SDK for Java 2.x

Với AWS SDK for Java 2.x, bạn có thể tạo một `SqsAsyncBatchManager` mới theo ví dụ sau:

```java
// Tạo Sqs Async Client cơ bản
SqsAsyncClient sqs = SqsAsyncClient.builder() 
    .region(Region.US_EAST_1) 
    .build();

// Tạo batch manager
SqsAsyncBatchManager sqsAsyncBatchManager = sqs.batchManager();
```

Sau khi tạo `SqsAsyncBatchManager` mới, bạn có thể dùng nó để gửi nhiều request tới Amazon SQS (giống như với `SqsAsyncClient`), ví dụ:

```java
final String queueName = "MyAsyncBufferedQueue" + UUID.randomUUID();
final CreateQueueRequest request = CreateQueueRequest.builder().queueName(queueName).build();
final String queueUrl = sqs.createQueue(request).join().queueUrl();
System.out.println("Queue created: " + queueUrl);


// Gửi message
CompletableFuture<SendMessageResponse> sendMessageFuture;
for (int i = 0; i < 10; i++) {
    final int index = i;
    sendMessageFuture = sqsAsyncBatchManager.sendMessage(
            r -> r.messageBody("Message " + index).queueUrl(queueUrl));
    SendMessageResponse response= sendMessageFuture.join();
    System.out.println("Message " + response.messageId() + " sent!");
}

// Nhận message với cấu hình tùy chỉnh
CompletableFuture<ReceiveMessageResponse> receiveResponseFuture = customizedBatchManager.receiveMessage(
        r -> r.queueUrl(queueUrl)
                .waitTimeSeconds(10)
                .visibilityTimeout(20)
                .maxNumberOfMessages(10)
);
System.out.println("You have received " + receiveResponseFuture.join().messages().size() + " messages in total.");

// Xóa message
DeleteQueueRequest deleteQueueRequest =  DeleteQueueRequest.builder().queueUrl(queueUrl).build();
int code = sqs.deleteQueue(deleteQueueRequest).join().sdkHttpResponse().statusCode();
System.out.println("Queue is deleted, with statusCode " + code);
```

> **Ghi chú của người dịch:** trong code gốc, biến `customizedBatchManager` được dùng trước khi khai báo (nó được tạo ở mục *Configuring SqsAsyncBatchManager* bên dưới). Ngoài ra, comment "Delete messages" ở cuối thực tế là **xóa cả queue** (`deleteQueue`), không phải xóa message.

### Cấu hình SqsAsyncBatchManager (Configuring SqsAsyncBatchManager)

`SqsAsyncBatchManager` được cấu hình sẵn với các thiết lập phù hợp cho hầu hết các trường hợp sử dụng. Bạn có thể cấu hình thêm `SqsAsyncBatchManager`, ví dụ:

Tạo cấu hình tùy chỉnh qua `SqsAsyncBatchManager.Builder`:

```java
SqsAsyncBatchManager customizedBatchManager = SqsAsyncBatchManager.builder() 
    .client(sqs)
    .scheduledExecutor(Executors.newScheduledThreadPool(5))
    .overrideConfiguration(b -> b 
        .maxBatchSize(10)
        .sendRequestFrequency(Duration.ofMillis(200))
        .receiveMessageMinWaitDuration(Duration.ofSeconds(10))
        .receiveMessageVisibilityTimeout(Duration.ofSeconds(20)) 
        .receiveMessageAttributeNames(Collections.singletonList("*"))
        .receiveMessageSystemAttributeNames(Collections.singletonList(MessageSystemAttributeName.ALL)))
    .build();
```

**Các tham số của `BatchOverrideConfiguration` (`BatchOverrideConfiguration` parameters)**

| Tham số (Parameter) | Giá trị mặc định (Default value) | Mô tả (Description) |
| --- | --- | --- |
| maxBatchSize | 10 request mỗi batch | Số lượng message tối đa được gom batch cùng nhau trong một request. Giá trị càng cao, càng cần ít batch hơn để thực hiện cùng số lượng request. Giá trị tối đa cho phép của Amazon SQS là 10 request mỗi batch. |
| sendRequestFrequency | 200 ms | Khoảng thời gian tối đa (tính bằng mili giây) mà một lời gọi gửi đi chờ các lời gọi khác để gom batch các message cùng loại.<br />Giá trị càng cao, càng cần ít batch hơn để thực hiện cùng một lượng công việc (tuy nhiên, lời gọi đầu tiên trong batch phải chờ lâu hơn).<br />Khi bạn đặt tham số này là `0`, các request được gửi sẽ không chờ các request khác, tức là thực chất tắt việc gom batch. |
| receiveMessageVisibilityTimeout | -1 | Khi tham số này được đặt là một giá trị dương khác 0, visibility timeout đặt ở đây sẽ ghi đè visibility timeout được đặt trên queue mà message được tiêu thụ. `1` nghĩa là dùng thiết lập mặc định của queue. Bạn không thể đặt visibility timeout là `0`. |
| receiveMessageMinWaitDuration | 50 ms | Khoảng thời gian tối thiểu (tính bằng mili giây) mà một lời gọi `receiveMessage` chờ để lấy các message khả dụng. Giá trị càng cao, càng cần ít batch hơn để thực hiện cùng số lượng request. |

> **Ghi chú của người dịch:** ở dòng `receiveMessageVisibilityTimeout`, bản gốc ghi "`1` nghĩa là dùng thiết lập mặc định" — nhiều khả năng là lỗi đánh máy của `-1` (giống giá trị mặc định và bảng `QueueBufferConfig` phía trên).

# Tăng thông lượng bằng mở rộng theo chiều ngang và gom batch action với Amazon SQS (Increasing throughput using horizontal scaling and action batching with Amazon SQS)

> Nguồn: [Increasing throughput using horizontal scaling and action batching with Amazon SQS](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-throughput-horizontal-scaling-and-batching.html)

Amazon SQS hỗ trợ nhắn tin (messaging) với thông lượng cao (high-throughput). Để biết chi tiết về giới hạn thông lượng, tham khảo [Amazon SQS message quotas](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/quotas-messages.html).

Để tối đa hóa thông lượng:

- [Mở rộng (scale)](#mở-rộng-theo-chiều-ngang-horizontal-scaling) producer và consumer theo chiều ngang bằng cách thêm nhiều instance của mỗi loại.
- Dùng [gom batch action (action batching)](#gom-batch-action-action-batching) để gửi hoặc nhận nhiều message trong một request, giảm chi phí overhead của lời gọi API.

## Mở rộng theo chiều ngang (Horizontal scaling)

Vì bạn truy cập Amazon SQS qua một giao thức request-response HTTP, *độ trễ request (request latency)* (khoảng thời gian từ lúc khởi tạo request đến lúc nhận được response) giới hạn thông lượng mà bạn có thể đạt được từ một thread duy nhất dùng một kết nối duy nhất. Ví dụ, nếu độ trễ từ một client chạy trên Amazon EC2 tới Amazon SQS trong cùng region trung bình là 20 ms, thông lượng tối đa từ một thread duy nhất qua một kết nối duy nhất trung bình là 50 TPS.

*Mở rộng theo chiều ngang (horizontal scaling)* là việc tăng số lượng message producer (thực hiện các request [SendMessage](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_SendMessage.html)) và consumer (thực hiện các request [ReceiveMessage](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_ReceiveMessage.html) và [DeleteMessage](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_DeleteMessage.html)) nhằm tăng thông lượng tổng thể của queue. Bạn có thể mở rộng theo chiều ngang theo ba cách:

- Tăng số lượng thread trên mỗi client
- Thêm nhiều client
- Tăng số lượng thread trên mỗi client và thêm nhiều client

Khi thêm nhiều client, về cơ bản bạn đạt được mức tăng thông lượng queue tuyến tính (linear). Ví dụ, nếu bạn tăng gấp đôi số client, thông lượng cũng tăng gấp đôi.

## Gom batch action (Action batching)

*Gom batch (batching)* thực hiện nhiều công việc hơn trong mỗi lượt khứ hồi (round trip) tới service (ví dụ, khi bạn gửi nhiều message bằng một request `SendMessageBatch` duy nhất). Các batch action của Amazon SQS là [SendMessageBatch](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_SendMessageBatch.html), [DeleteMessageBatch](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_DeleteMessageBatch.html), và [ChangeMessageVisibilityBatch](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_ChangeMessageVisibilityBatch.html). Để tận dụng batching mà không phải thay đổi producer hay consumer, bạn có thể dùng [Amazon SQS Buffered Asynchronous Client](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-client-side-buffering-request-batching.html).

> **Lưu ý (Note)**
>
> Vì [ReceiveMessage](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_ReceiveMessage.html) có thể xử lý 10 message một lúc, nên không có action `ReceiveMessageBatch`.

Batching phân bổ độ trễ của batch action cho nhiều message trong một batch request, thay vì chịu toàn bộ độ trễ cho một message duy nhất (ví dụ, một request [SendMessage](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_SendMessage.html)). Vì mỗi lượt khứ hồi mang theo nhiều công việc hơn, batch request sử dụng thread và kết nối hiệu quả hơn, giúp cải thiện thông lượng.

Bạn có thể kết hợp batching với mở rộng theo chiều ngang để đạt thông lượng với ít thread, kết nối và request hơn so với các request từng message riêng lẻ. Bạn có thể dùng các batch action của Amazon SQS để gửi, nhận hoặc xóa tối đa 10 message một lúc. Vì Amazon SQS tính phí theo request, batching có thể giảm đáng kể chi phí của bạn.

Batching có thể làm ứng dụng của bạn phức tạp hơn một chút (ví dụ, ứng dụng phải tích lũy message trước khi gửi, hoặc đôi khi phải chờ response lâu hơn). Tuy nhiên, batching vẫn có thể hiệu quả trong các trường hợp sau:

- Ứng dụng của bạn sinh ra nhiều message trong thời gian ngắn, nên độ trễ không bao giờ quá dài.
- Một message consumer lấy message từ queue theo ý mình (at its discretion), khác với các message producer điển hình vốn phải gửi message để phản hồi các sự kiện mà chúng không kiểm soát được.

> **Quan trọng (Important)**
>
> Một batch request có thể thành công ngay cả khi từng message riêng lẻ trong batch thất bại. Sau mỗi batch request, hãy luôn kiểm tra lỗi của từng message riêng lẻ và retry action nếu cần.

## Ví dụ Java hoạt động được cho request đơn lẻ và batch request (Working Java example for single-operation and batch requests)

### Điều kiện tiên quyết (Prerequisites)

Thêm các package `aws-java-sdk-sqs.jar`, `aws-java-sdk-ec2.jar`, và `commons-logging.jar` vào build class path Java của bạn. Ví dụ sau cho thấy các dependency này trong file `pom.xml` của một Maven project.

```xml
<dependencies>
    <dependency>
        <groupId>com.amazonaws</groupId>
        <artifactId>aws-java-sdk-sqs</artifactId>
        <version>LATEST</version>
    </dependency>
    <dependency>
        <groupId>com.amazonaws</groupId>
        <artifactId>aws-java-sdk-ec2</artifactId>
        <version>LATEST</version>
    </dependency>
    <dependency>
        <groupId>commons-logging</groupId>
        <artifactId>commons-logging</artifactId>
        <version>LATEST</version>
    </dependency>
</dependencies>
```

### SimpleProducerConsumer.java

Ví dụ code Java sau triển khai một pattern producer-consumer đơn giản. Main thread tạo ra một số producer thread và consumer thread để xử lý các message 1 KB trong một khoảng thời gian được chỉ định. Ví dụ này gồm các producer và consumer thực hiện request đơn lẻ (single-operation) và các producer, consumer thực hiện batch request.

> **Ghi chú của người dịch:** đây là code dùng AWS SDK for Java **1.x** (`com.amazonaws.*`). Comment trong code đã được dịch; phần license header và các chuỗi log/in ra màn hình giữ nguyên.

```java
/*
 * Copyright 2010-2024 Amazon.com, Inc. or its affiliates. All Rights Reserved.
 *
 * Licensed under the Apache License, Version 2.0 (the "License").
 * You may not use this file except in compliance with the License.
 * A copy of the License is located at
 *
 *  https://aws.amazon.com/apache2.0
 *
 * or in the "license" file accompanying this file. This file is distributed
 * on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either
 * express or implied. See the License for the specific language governing
 * permissions and limitations under the License.
 *
 */

import com.amazonaws.AmazonClientException;
import com.amazonaws.ClientConfiguration;
import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.AmazonSQSClientBuilder;
import com.amazonaws.services.sqs.model.*;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Khởi chạy một số lượng producer thread và consumer thread được chỉ định, và
 * produce-consume trong khoảng thời gian nhỏ hơn giữa thời lượng được chỉ định và 1 giờ.
 * Một số message có thể còn sót lại trong queue vì producer và consumer
 * có thể không cân bằng chính xác.
 */
public class SimpleProducerConsumer {

    // Thời gian chạy tối đa của chương trình.
    private final static int MAX_RUNTIME_MINUTES = 60;
    private final static Log log = LogFactory.getLog(SimpleProducerConsumer.class);

    public static void main(String[] args) throws InterruptedException {

        final Scanner input = new Scanner(System.in);

        System.out.print("Enter the queue name: ");
        final String queueName = input.nextLine();

        System.out.print("Enter the number of producers: ");
        final int producerCount = input.nextInt();

        System.out.print("Enter the number of consumers: ");
        final int consumerCount = input.nextInt();

        System.out.print("Enter the number of messages per batch: ");
        final int batchSize = input.nextInt();

        System.out.print("Enter the message size in bytes: ");
        final int messageSizeByte = input.nextInt();

        System.out.print("Enter the run time in minutes: ");
        final int runTimeMinutes = input.nextInt();

        /*
         * Tạo một instance mới của builder với mọi giá trị mặc định (credentials
         * và region) được đặt tự động. Để biết thêm thông tin, xem Creating
         * Service Clients trong AWS SDK for Java Developer Guide.
         */
        final ClientConfiguration clientConfiguration = new ClientConfiguration()
                .withMaxConnections(producerCount + consumerCount);

        final AmazonSQS sqsClient = AmazonSQSClientBuilder.standard()
                .withClientConfiguration(clientConfiguration)
                .build();

        final String queueUrl = sqsClient
                .getQueueUrl(new GetQueueUrlRequest(queueName)).getQueueUrl();

        // Cờ (flag) dùng để dừng các thread producer, consumer và monitor.
        final AtomicBoolean stop = new AtomicBoolean(false);

        // Khởi chạy các producer.
        final AtomicInteger producedCount = new AtomicInteger();
        final Thread[] producers = new Thread[producerCount];
        for (int i = 0; i < producerCount; i++) {
            if (batchSize == 1) {
                producers[i] = new Producer(sqsClient, queueUrl, messageSizeByte,
                        producedCount, stop);
            } else {
                producers[i] = new BatchProducer(sqsClient, queueUrl, batchSize,
                        messageSizeByte, producedCount,
                        stop);
            }
            producers[i].start();
        }

        // Khởi chạy các consumer.
        final AtomicInteger consumedCount = new AtomicInteger();
        final Thread[] consumers = new Thread[consumerCount];
        for (int i = 0; i < consumerCount; i++) {
            if (batchSize == 1) {
                consumers[i] = new Consumer(sqsClient, queueUrl, consumedCount,
                        stop);
            } else {
                consumers[i] = new BatchConsumer(sqsClient, queueUrl, batchSize,
                        consumedCount, stop);
            }
            consumers[i].start();
        }

        // Khởi chạy monitor thread.
        final Thread monitor = new Monitor(producedCount, consumedCount, stop);
        monitor.start();

        // Chờ trong khoảng thời gian được chỉ định rồi dừng.
        Thread.sleep(TimeUnit.MINUTES.toMillis(Math.min(runTimeMinutes,
                MAX_RUNTIME_MINUTES)));
        stop.set(true);

        // Join tất cả các thread.
        for (int i = 0; i < producerCount; i++) {
            producers[i].join();
        }

        for (int i = 0; i < consumerCount; i++) {
            consumers[i].join();
        }

        monitor.interrupt();
        monitor.join();
    }

    private static String makeRandomString(int sizeByte) {
        final byte[] bs = new byte[(int) Math.ceil(sizeByte * 5 / 8)];
        new Random().nextBytes(bs);
        bs[0] = (byte) ((bs[0] | 64) & 127);
        return new BigInteger(bs).toString(32);
    }

    /**
     * Producer thread dùng {@code SendMessage}
     * để gửi message cho đến khi bị dừng.
     */
    private static class Producer extends Thread {
        final AmazonSQS sqsClient;
        final String queueUrl;
        final AtomicInteger producedCount;
        final AtomicBoolean stop;
        final String theMessage;

        Producer(AmazonSQS sqsQueueBuffer, String queueUrl, int messageSizeByte,
                 AtomicInteger producedCount, AtomicBoolean stop) {
            this.sqsClient = sqsQueueBuffer;
            this.queueUrl = queueUrl;
            this.producedCount = producedCount;
            this.stop = stop;
            this.theMessage = makeRandomString(messageSizeByte);
        }

        /*
         * Object producedCount theo dõi số lượng message được tạo ra bởi
         * tất cả producer thread. Nếu có lỗi, chương trình thoát khỏi
         * method run().
         */
        public void run() {
            try {
                while (!stop.get()) {
                    sqsClient.sendMessage(new SendMessageRequest(queueUrl,
                            theMessage));
                    producedCount.incrementAndGet();
                }
            } catch (AmazonClientException e) {
                /*
                 * Theo mặc định, AmazonSQSClient retry lời gọi 3 lần trước khi
                 * thất bại. Nếu tình huống hiếm gặp này xảy ra, hãy dừng.
                 */
                log.error("Producer: " + e.getMessage());
                System.exit(1);
            }
        }
    }

    /**
     * Producer thread dùng {@code SendMessageBatch}
     * để gửi message cho đến khi bị dừng.
     */
    private static class BatchProducer extends Thread {
        final AmazonSQS sqsClient;
        final String queueUrl;
        final int batchSize;
        final AtomicInteger producedCount;
        final AtomicBoolean stop;
        final String theMessage;

        BatchProducer(AmazonSQS sqsQueueBuffer, String queueUrl, int batchSize,
                      int messageSizeByte, AtomicInteger producedCount,
                      AtomicBoolean stop) {
            this.sqsClient = sqsQueueBuffer;
            this.queueUrl = queueUrl;
            this.batchSize = batchSize;
            this.producedCount = producedCount;
            this.stop = stop;
            this.theMessage = makeRandomString(messageSizeByte);
        }

        public void run() {
            try {
                while (!stop.get()) {
                    final SendMessageBatchRequest batchRequest =
                            new SendMessageBatchRequest().withQueueUrl(queueUrl);

                    final List<SendMessageBatchRequestEntry> entries =
                            new ArrayList<SendMessageBatchRequestEntry>();
                    for (int i = 0; i < batchSize; i++)
                        entries.add(new SendMessageBatchRequestEntry()
                                .withId(Integer.toString(i))
                                .withMessageBody(theMessage));
                    batchRequest.setEntries(entries);

                    final SendMessageBatchResult batchResult =
                            sqsClient.sendMessageBatch(batchRequest);
                    producedCount.addAndGet(batchResult.getSuccessful().size());

                    /*
                     * Vì SendMessageBatch có thể trả về thành công nhưng
                     * từng item trong batch lại thất bại, hãy retry các item thất bại.
                     */
                    if (!batchResult.getFailed().isEmpty()) {
                        log.warn("Producer: retrying sending "
                                + batchResult.getFailed().size() + " messages");
                        for (int i = 0, n = batchResult.getFailed().size();
                             i < n; i++) {
                            sqsClient.sendMessage(new
                                    SendMessageRequest(queueUrl, theMessage));
                            producedCount.incrementAndGet();
                        }
                    }
                }
            } catch (AmazonClientException e) {
                /*
                 * Theo mặc định, AmazonSQSClient retry lời gọi 3 lần trước khi
                 * thất bại. Nếu tình huống hiếm gặp này xảy ra, hãy dừng.
                 */
                log.error("BatchProducer: " + e.getMessage());
                System.exit(1);
            }
        }
    }

    /**
     * Consumer thread dùng {@code ReceiveMessage} và {@code DeleteMessage}
     * để tiêu thụ message cho đến khi bị dừng.
     */
    private static class Consumer extends Thread {
        final AmazonSQS sqsClient;
        final String queueUrl;
        final AtomicInteger consumedCount;
        final AtomicBoolean stop;

        Consumer(AmazonSQS sqsClient, String queueUrl, AtomicInteger consumedCount,
                 AtomicBoolean stop) {
            this.sqsClient = sqsClient;
            this.queueUrl = queueUrl;
            this.consumedCount = consumedCount;
            this.stop = stop;
        }

        /*
         * Mỗi consumer thread nhận và xóa message cho đến khi main
         * thread dừng consumer thread. Object consumedCount theo dõi
         * số lượng message được tiêu thụ bởi tất cả consumer thread, và
         * số đếm này được ghi log định kỳ.
         */
        public void run() {
            try {
                while (!stop.get()) {
                    try {
                        final ReceiveMessageResult result = sqsClient
                                .receiveMessage(new
                                        ReceiveMessageRequest(queueUrl));

                        if (!result.getMessages().isEmpty()) {
                            final Message m = result.getMessages().get(0);
                            sqsClient.deleteMessage(new
                                    DeleteMessageRequest(queueUrl,
                                    m.getReceiptHandle()));
                            consumedCount.incrementAndGet();
                        }
                    } catch (AmazonClientException e) {
                        log.error(e.getMessage());
                    }
                }
            } catch (AmazonClientException e) {
                /*
                 * Theo mặc định, AmazonSQSClient retry lời gọi 3 lần trước khi
                 * thất bại. Nếu tình huống hiếm gặp này xảy ra, hãy dừng.
                 */
                log.error("Consumer: " + e.getMessage());
                System.exit(1);
            }
        }
    }

    /**
     * Consumer thread dùng {@code ReceiveMessage} và {@code
     * DeleteMessageBatch} để tiêu thụ message cho đến khi bị dừng.
     */
    private static class BatchConsumer extends Thread {
        final AmazonSQS sqsClient;
        final String queueUrl;
        final int batchSize;
        final AtomicInteger consumedCount;
        final AtomicBoolean stop;

        BatchConsumer(AmazonSQS sqsClient, String queueUrl, int batchSize,
                      AtomicInteger consumedCount, AtomicBoolean stop) {
            this.sqsClient = sqsClient;
            this.queueUrl = queueUrl;
            this.batchSize = batchSize;
            this.consumedCount = consumedCount;
            this.stop = stop;
        }

        public void run() {
            try {
                while (!stop.get()) {
                    final ReceiveMessageResult result = sqsClient
                            .receiveMessage(new ReceiveMessageRequest(queueUrl)
                                    .withMaxNumberOfMessages(batchSize));

                    if (!result.getMessages().isEmpty()) {
                        final List<Message> messages = result.getMessages();
                        final DeleteMessageBatchRequest batchRequest =
                                new DeleteMessageBatchRequest()
                                        .withQueueUrl(queueUrl);

                        final List<DeleteMessageBatchRequestEntry> entries =
                                new ArrayList<DeleteMessageBatchRequestEntry>();
                        for (int i = 0, n = messages.size(); i < n; i++)
                            entries.add(new DeleteMessageBatchRequestEntry()
                                    .withId(Integer.toString(i))
                                    .withReceiptHandle(messages.get(i)
                                            .getReceiptHandle()));
                        batchRequest.setEntries(entries);

                        final DeleteMessageBatchResult batchResult = sqsClient
                                .deleteMessageBatch(batchRequest);
                        consumedCount.addAndGet(batchResult.getSuccessful().size());

                        /*
                         * Vì DeleteMessageBatch có thể trả về thành công
                         * nhưng từng item trong batch lại thất bại, hãy retry
                         * các item thất bại.
                         */
                        if (!batchResult.getFailed().isEmpty()) {
                            final int n = batchResult.getFailed().size();
                            log.warn("Producer: retrying deleting " + n
                                    + " messages");
                            for (BatchResultErrorEntry e : batchResult
                                    .getFailed()) {

                                sqsClient.deleteMessage(
                                        new DeleteMessageRequest(queueUrl,
                                                messages.get(Integer
                                                        .parseInt(e.getId()))
                                                        .getReceiptHandle()));

                                consumedCount.incrementAndGet();
                            }
                        }
                    }
                }
            } catch (AmazonClientException e) {
                /*
                 * Theo mặc định, AmazonSQSClient retry lời gọi 3 lần trước khi
                 * thất bại. Nếu tình huống hiếm gặp này xảy ra, hãy dừng.
                 */
                log.error("BatchConsumer: " + e.getMessage());
                System.exit(1);
            }
        }
    }

    /**
     * Thread này in ra mỗi giây số lượng message đã được tạo ra và
     * đã được tiêu thụ tính đến thời điểm đó.
     */
    private static class Monitor extends Thread {
        private final AtomicInteger producedCount;
        private final AtomicInteger consumedCount;
        private final AtomicBoolean stop;

        Monitor(AtomicInteger producedCount, AtomicInteger consumedCount,
                AtomicBoolean stop) {
            this.producedCount = producedCount;
            this.consumedCount = consumedCount;
            this.stop = stop;
        }

        public void run() {
            try {
                while (!stop.get()) {
                    Thread.sleep(1000);
                    log.info("produced messages = " + producedCount.get()
                            + ", consumed messages = " + consumedCount.get());
                }
            } catch (InterruptedException e) {
                // Cho phép thread thoát.
            }
        }
    }
}
```

### Theo dõi các metric về khối lượng từ lần chạy ví dụ (Monitoring volume metrics from the example run)

Amazon SQS tự động sinh ra các metric về khối lượng (volume metric) cho các message được gửi, nhận và xóa. Bạn có thể truy cập các metric đó và các metric khác qua tab **Monitoring** của queue hoặc trên [CloudWatch console](https://console.aws.amazon.com/cloudwatch/home).

> **Lưu ý (Note)**
>
> Các metric có thể mất tới 15 phút sau khi queue bắt đầu chạy mới trở nên khả dụng.

# Sử dụng Amazon SQS Java Messaging Library (Using the Amazon SQS Java Messaging Library)

> Nguồn: [Using the Amazon SQS Java Messaging Library](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/getting-started.html)

Để bắt đầu sử dụng Java Message Service (JMS) với Amazon SQS, hãy dùng các code ví dụ trong phần này. Các mục sau cho thấy cách tạo một JMS connection và một session, cũng như cách gửi và nhận message.

Object wrapped Amazon SQS client có sẵn trong Amazon SQS Java Messaging Library sẽ kiểm tra xem một Amazon SQS queue có tồn tại hay không. Nếu queue chưa tồn tại, client sẽ tạo nó.

## Tạo một JMS connection (Creating a JMS connection)

Trước khi bắt đầu, xem các điều kiện tiên quyết trong [Prerequisites for working with JMS and Amazon SQS](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/prerequisites.html).

1. Tạo một connection factory và gọi method `createConnection` trên factory đó.

   ```java
   // Tạo một connection factory mới với mọi giá trị mặc định (credentials và region) được đặt tự động
   SQSConnectionFactory connectionFactory = new SQSConnectionFactory(
           new ProviderConfiguration(),
           AmazonSQSClientBuilder.defaultClient()
           );
    
   // Tạo connection.
   SQSConnection connection = connectionFactory.createConnection();
   ```

   Class `SQSConnection` kế thừa (extends) `javax.jms.Connection`. Cùng với các method connection chuẩn của JMS, `SQSConnection` cung cấp thêm các method khác như `getAmazonSQSClient` và `getWrappedAmazonSQSClient`. Cả hai method đều cho phép bạn thực hiện các thao tác quản trị (administrative operation) không có trong đặc tả JMS, chẳng hạn như tạo queue mới. Tuy nhiên, method `getWrappedAmazonSQSClient` còn cung cấp một phiên bản được bọc (wrapped) của Amazon SQS client mà connection hiện tại đang dùng. Wrapper này chuyển đổi mọi exception từ client thành `JMSException`, giúp nó dễ được sử dụng hơn bởi code hiện có vốn chờ đợi các `JMSException`.

2. Bạn có thể dùng các object client được trả về từ `getAmazonSQSClient` và `getWrappedAmazonSQSClient` để thực hiện các thao tác quản trị không có trong đặc tả JMS (ví dụ, bạn có thể tạo một Amazon SQS queue).

   Nếu bạn có code hiện có chờ đợi các JMS exception, bạn nên dùng `getWrappedAmazonSQSClient`:
   - Nếu dùng `getWrappedAmazonSQSClient`, object client được trả về sẽ chuyển mọi exception thành JMS exception.
   - Nếu dùng `getAmazonSQSClient`, mọi exception đều là Amazon SQS exception.

## Tạo một Amazon SQS queue (Creating an Amazon SQS queue)

Object wrapped client kiểm tra xem một Amazon SQS queue có tồn tại hay không.

Nếu queue chưa tồn tại, client sẽ tạo nó. Nếu queue đã tồn tại, hàm không trả về gì cả. Để biết thêm thông tin, xem mục "Create the queue if needed" trong ví dụ [TextMessageSender.java](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-jms-code-examples.html#example-sender).

### Để tạo một standard queue (To create a standard queue)

```java
// Lấy wrapped client
AmazonSQSMessagingClientWrapper client = connection.getWrappedAmazonSQSClient();
 
// Tạo một SQS queue tên MyQueue, nếu nó chưa tồn tại
if (!client.queueExists("MyQueue")) {
    client.createQueue("MyQueue");
}
```

### Để tạo một FIFO queue (To create a FIFO queue)

```java
// Lấy wrapped client
AmazonSQSMessagingClientWrapper client = connection.getWrappedAmazonSQSClient();

// Tạo một Amazon SQS FIFO queue tên MyQueue.fifo, nếu nó chưa tồn tại
if (!client.queueExists("MyQueue.fifo")) {
    Map<String, String> attributes = new HashMap<String, String>();
    attributes.put("FifoQueue", "true");
    attributes.put("ContentBasedDeduplication", "true");
    client.createQueue(new CreateQueueRequest().withQueueName("MyQueue.fifo").withAttributes(attributes));
}
```

> **Lưu ý (Note)**
>
> Tên của một FIFO queue phải kết thúc bằng hậu tố `.fifo`.
>
> Để biết thêm thông tin về attribute `ContentBasedDeduplication`, xem [Exactly-once processing in Amazon SQS](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/FIFO-queues-exactly-once-processing.html).

## Gửi message đồng bộ (Sending messages synchronously)

1. Khi connection và Amazon SQS queue bên dưới đã sẵn sàng, hãy tạo một JMS session không dùng transaction (nontransacted) với chế độ `AUTO_ACKNOWLEDGE`.

   ```java
   // Tạo session không dùng transaction với chế độ AUTO_ACKNOWLEDGE
   Session session = connection.createSession(false, Session.AUTO_ACKNOWLEDGE);
   ```

2. Để gửi một text message tới queue, hãy tạo một JMS queue identity và một message producer.

   ```java
   // Tạo một queue identity và chỉ định tên queue cho session
   Queue queue = session.createQueue("MyQueue");
    
   // Tạo một producer cho 'MyQueue'
   MessageProducer producer = session.createProducer(queue);
   ```

3. Tạo một text message và gửi nó tới queue.
   - Để gửi message tới một standard queue, bạn không cần đặt thêm tham số nào.

     ```java
     // Tạo text message
     TextMessage message = session.createTextMessage("Hello World!");
      
     // Gửi message
     producer.send(message);
     System.out.println("JMS Message " + message.getJMSMessageID());
     ```

   - Để gửi message tới một FIFO queue, bạn phải đặt message group ID. Bạn cũng có thể đặt message deduplication ID. Để biết thêm thông tin, xem [Amazon SQS FIFO queue key terms](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/FIFO-key-terms.html).

     ```java
     // Tạo text message
     TextMessage message = session.createTextMessage("Hello World!");

     // Đặt message group ID
     message.setStringProperty("JMSXGroupID", "Default");

     // Bạn cũng có thể đặt một message deduplication ID tùy chỉnh
     // message.setStringProperty("JMS_SQS_DeduplicationId", "hello");
     // Ở đây không cần vì content-based deduplication đã được bật cho queue

     // Gửi message
     producer.send(message);
     System.out.println("JMS Message " + message.getJMSMessageID());
     System.out.println("JMS Message Sequence Number " + message.getStringProperty("JMS_SQS_SequenceNumber"));
     ```

## Nhận message đồng bộ (Receiving messages synchronously)

1. Để nhận message, hãy tạo một consumer cho cùng queue đó và gọi method `start`.

   Bạn có thể gọi method `start` trên connection bất cứ lúc nào. Tuy nhiên, consumer sẽ không bắt đầu nhận message cho đến khi bạn gọi nó.

   ```java
   // Tạo một consumer cho 'MyQueue'
   MessageConsumer consumer = session.createConsumer(queue);
   // Bắt đầu nhận các message đến
   connection.start();
   ```

2. Gọi method `receive` trên consumer với timeout là 1 giây, rồi in nội dung của message nhận được.
   - Sau khi nhận một message từ standard queue, bạn có thể truy cập nội dung của message.

     ```java
     // Nhận một message từ 'MyQueue' và chờ tối đa 1 giây
     Message receivedMessage = consumer.receive(1000);
      
     // Ép kiểu (cast) message nhận được thành TextMessage và hiển thị text
     if (receivedMessage != null) {
         System.out.println("Received: " + ((TextMessage) receivedMessage).getText());
     }
     ```

   - Sau khi nhận một message từ FIFO queue, bạn có thể truy cập nội dung của message và các attribute dành riêng cho FIFO, chẳng hạn như message group ID, message deduplication ID và sequence number. Để biết thêm thông tin, xem [Amazon SQS FIFO queue key terms](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/FIFO-key-terms.html).

     ```java
     // Nhận một message từ 'MyQueue' và chờ tối đa 1 giây
     Message receivedMessage = consumer.receive(1000);

     // Ép kiểu message nhận được thành TextMessage và hiển thị text
     if (receivedMessage != null) {
         System.out.println("Received: " + ((TextMessage) receivedMessage).getText());
         System.out.println("Group id: " + receivedMessage.getStringProperty("JMSXGroupID"));
         System.out.println("Message deduplication id: " + receivedMessage.getStringProperty("JMS_SQS_DeduplicationId"));
         System.out.println("Message sequence number: " + receivedMessage.getStringProperty("JMS_SQS_SequenceNumber"));
     }
     ```

3. Đóng connection và session.

   ```java
   // Đóng connection (và session).
   connection.close();
   ```

Output trông tương tự như sau:

```
JMS Message ID:8example-588b-44e5-bbcf-d816example2
Received: Hello World!
```

> **Lưu ý (Note)**
>
> Bạn có thể dùng Spring Framework để khởi tạo các object này.
>
> Để biết thêm thông tin, xem `SpringExampleConfiguration.xml`, `SpringExample.java`, và các class hỗ trợ khác trong `ExampleConfiguration.java` và `ExampleCommon.java` ở mục [Working Java examples for using JMS with Amazon SQS standard queues](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-jms-code-examples.html).

Để xem ví dụ đầy đủ về gửi và nhận object, xem [TextMessageSender.java](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-jms-code-examples.html#example-sender) và [SyncMessageReceiver.java](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-jms-code-examples.html#example-synchronous-message-receiver).

## Nhận message bất đồng bộ (Receiving messages asynchronously)

Trong ví dụ ở [Using the Amazon SQS Java Messaging Library](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/getting-started.html), một message được gửi tới `MyQueue` và được nhận đồng bộ.

Ví dụ sau cho thấy cách nhận message bất đồng bộ thông qua một listener.

1. Implement interface `MessageListener`.

   ```java
   class MyListener implements MessageListener {
    
       @Override
       public void onMessage(Message message) {
           try {
               // Ép kiểu message nhận được thành TextMessage và in text ra màn hình.
               System.out.println("Received: " + ((TextMessage) message).getText());
           } catch (JMSException e) {
               e.printStackTrace();
           }
       }
   }
   ```

   Method `onMessage` của interface `MessageListener` được gọi khi bạn nhận được một message. Trong bản implement listener này, text chứa trong message được in ra.

2. Thay vì gọi tường minh method `receive` trên consumer, hãy đặt message listener của consumer là một instance của `MyListener`. Main thread chờ một giây.

   ```java
   // Tạo một consumer cho 'MyQueue'.
   MessageConsumer consumer = session.createConsumer(queue);
    
   // Khởi tạo và đặt message listener cho consumer.
   consumer.setMessageListener(new MyListener());
    
   // Bắt đầu nhận các message đến.
   connection.start();
    
   // Chờ 1 giây. Method onMessage() của listener được gọi khi nhận được message.
   Thread.sleep(1000);
   ```

Các bước còn lại giống hệt các bước trong ví dụ [Using the Amazon SQS Java Messaging Library](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/getting-started.html). Để xem ví dụ đầy đủ về một asynchronous consumer, xem `AsyncMessageReceiver.java` trong [Working Java examples for using JMS with Amazon SQS standard queues](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-jms-code-examples.html).

Output của ví dụ này trông tương tự như sau:

```
JMS Message ID:8example-588b-44e5-bbcf-d816example2
Received: Hello World!
```

## Sử dụng chế độ client acknowledge (Using client acknowledge mode)

Ví dụ trong [Using the Amazon SQS Java Messaging Library](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/getting-started.html) dùng chế độ `AUTO_ACKNOWLEDGE`, trong đó mọi message nhận được đều được xác nhận (acknowledge) tự động (và do đó bị xóa khỏi Amazon SQS queue bên dưới).

1. Để xác nhận tường minh các message sau khi chúng đã được xử lý, bạn phải tạo session với chế độ `CLIENT_ACKNOWLEDGE`.

   ```java
   // Tạo session không dùng transaction với chế độ CLIENT_ACKNOWLEDGE.
   Session session = connection.createSession(false, Session.CLIENT_ACKNOWLEDGE);
   ```

2. Khi nhận được message, hãy hiển thị nó rồi xác nhận tường minh.

   ```java
   // Ép kiểu message nhận được thành TextMessage và in text ra màn hình. Đồng thời acknowledge message.
   if (receivedMessage != null) {
       System.out.println("Received: " + ((TextMessage) receivedMessage).getText());
       receivedMessage.acknowledge();
       System.out.println("Acknowledged: " + message.getJMSMessageID());
   }
   ```

   > **Ghi chú của người dịch:** dòng cuối trong code gốc dùng `message.getJMSMessageID()`, nhưng biến đang xử lý là `receivedMessage` — nhiều khả năng nên là `receivedMessage.getJMSMessageID()`.

> **Lưu ý (Note)**
>
> Ở chế độ này, khi một message được xác nhận, tất cả các message nhận được trước message này cũng được xác nhận ngầm (implicitly). Ví dụ, nếu nhận được 10 message và chỉ message thứ 10 được xác nhận (theo thứ tự nhận message), thì tất cả 9 message trước đó cũng được xác nhận.

Các bước còn lại giống hệt các bước trong ví dụ [Using the Amazon SQS Java Messaging Library](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/getting-started.html). Để xem ví dụ đầy đủ về một synchronous consumer với chế độ client acknowledge, xem `SyncMessageReceiverClientAcknowledge.java` trong [Working Java examples for using JMS with Amazon SQS standard queues](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-jms-code-examples.html).

Output của ví dụ này trông tương tự như sau:

```
JMS Message ID:4example-aa0e-403f-b6df-5e02example5
Received: Hello World!
Acknowledged: ID:4example-aa0e-403f-b6df-5e02example5
```

## Sử dụng chế độ unordered acknowledge (Using unordered acknowledge mode)

Khi dùng chế độ `CLIENT_ACKNOWLEDGE`, tất cả các message nhận được trước một message được xác nhận tường minh sẽ tự động được xác nhận. Để biết thêm thông tin, xem [Using client acknowledge mode](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/getting-started.html#using-client-acknowledge-mode).

Amazon SQS Java Messaging Library cung cấp thêm một chế độ xác nhận khác. Khi dùng chế độ `UNORDERED_ACKNOWLEDGE`, tất cả các message nhận được phải được client xác nhận riêng lẻ và tường minh, bất kể thứ tự nhận. Để làm điều này, hãy tạo session với chế độ `UNORDERED_ACKNOWLEDGE`.

```java
// Tạo session không dùng transaction với chế độ UNORDERED_ACKNOWLEDGE.
Session session = connection.createSession(false, SQSSession.UNORDERED_ACKNOWLEDGE);
```

Các bước còn lại giống hệt các bước trong ví dụ [Using client acknowledge mode](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/getting-started.html#using-client-acknowledge-mode). Để xem ví dụ đầy đủ về một synchronous consumer với chế độ `UNORDERED_ACKNOWLEDGE`, xem `SyncMessageReceiverUnorderedAcknowledge.java`.

Trong ví dụ này, output trông tương tự như sau:

```
JMS Message ID:dexample-73ad-4adb-bc6c-4357example7
Received: Hello World!
Acknowledged: ID:dexample-73ad-4adb-bc6c-4357example7
```

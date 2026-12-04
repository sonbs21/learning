# Gửi message attribute tới một Amazon SQS queue (Sending message attributes to an Amazon SQS queue)

> Nguồn: [Sending message attributes to an Amazon SQS queue](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-java-send-message-with-attributes.html)

Bạn có thể đính kèm metadata có cấu trúc (structured metadata — như timestamp, dữ liệu không gian địa lý (geospatial data), chữ ký (signature) và định danh (identifier)) cùng với message bằng cách sử dụng *message attribute*. Để biết thêm thông tin, xem [Amazon SQS message attributes](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-message-metadata.html#sqs-message-attributes).

Trước khi chạy code ví dụ, hãy đảm bảo bạn đã thiết lập AWS credentials. Để biết thêm thông tin, xem [Set up AWS Credentials and Region for Development](https://docs.aws.amazon.com/sdk-for-java/latest/developer-guide/setup.html#setup-credentials) trong *AWS SDK for Java 2.x Developer Guide*.

## Định nghĩa attribute (Defining attributes)

Để định nghĩa một attribute cho message, hãy thêm đoạn code sau, sử dụng kiểu dữ liệu [`MessageAttributeValue`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_MessageAttributeValue.html). Để biết thêm thông tin, xem [Message attribute components](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-message-metadata.html#message-attribute-components) và [Message attribute data types](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-message-metadata.html#message-attribute-data-types).

AWS SDK for Java tự động tính checksum của message body và message attribute, rồi so sánh chúng với dữ liệu mà Amazon SQS trả về. Để biết thêm thông tin, xem *[AWS SDK for Java 2.x Developer Guide](https://docs.aws.amazon.com/sdk-for-java/latest/developer-guide/)*, và xem [Calculating the MD5 message digest for message attributes](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-message-metadata.html#sqs-attributes-md5-message-digest-calculation) cho các ngôn ngữ lập trình khác.

> **Ghi chú của người dịch:** các đoạn code trong trang này dùng cú pháp của AWS SDK for Java **1.x** (`new MessageAttributeValue().withDataType(...)`, `new SendMessageRequest()`), dù phần giới thiệu nhắc tới SDK 2.x. Với SDK 2.x, cú pháp tương đương là `MessageAttributeValue.builder().dataType("String").stringValue("Jane").build()`.

### String

Ví dụ này định nghĩa một attribute kiểu `String` tên `Name` với giá trị `Jane`.

```java
final Map<String, MessageAttributeValue> messageAttributes = new HashMap<>();
messageAttributes.put("Name", new MessageAttributeValue()
.withDataType("String")
.withStringValue("Jane"));
```

### Number

Ví dụ này định nghĩa một attribute kiểu `Number` tên `AccurateWeight` với giá trị `230.000000000000000001`.

```java
final Map<String, MessageAttributeValue> messageAttributes = new HashMap<>();
messageAttributes.put("AccurateWeight", new MessageAttributeValue()
.withDataType("Number")
.withStringValue("230.000000000000000001"));
```

### Binary

Ví dụ này định nghĩa một attribute kiểu `Binary` tên `ByteArray` với giá trị là một mảng 10 byte chưa được khởi tạo.

```java
final Map<String, MessageAttributeValue> messageAttributes = new HashMap<>();
messageAttributes.put("ByteArray", new MessageAttributeValue()
.withDataType("Binary")
.withBinaryValue(ByteBuffer.wrap(new byte[10])));
```

### String (custom)

Ví dụ này định nghĩa custom attribute `String.EmployeeId` tên `EmployeeId` với giá trị `ABC123456`.

```java
final Map<String, MessageAttributeValue> messageAttributes = new HashMap<>();
messageAttributes.put("EmployeeId", new MessageAttributeValue()
.withDataType("String.EmployeeId")
.withStringValue("ABC123456"));
```

### Number (custom)

Ví dụ này định nghĩa custom attribute `Number.AccountId` tên `AccountId` với giá trị `000123456`.

```java
final Map<String, MessageAttributeValue> messageAttributes = new HashMap<>();
messageAttributes.put("AccountId", new MessageAttributeValue()
.withDataType("Number.AccountId")
.withStringValue("000123456"));
```

> **Lưu ý (Note)**
>
> Vì kiểu dữ liệu cơ sở (base data type) là `Number`, method [`ReceiveMessage`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_ReceiveMessage.html) trả về `123456`.

### Binary (custom)

Ví dụ này định nghĩa custom attribute `Binary.JPEG` tên `ApplicationIcon` với giá trị là một mảng 10 byte chưa được khởi tạo.

```java
final Map<String, MessageAttributeValue> messageAttributes = new HashMap<>();
messageAttributes.put("ApplicationIcon", new MessageAttributeValue()
.withDataType("Binary.JPEG")
.withBinaryValue(ByteBuffer.wrap(new byte[10])));
```

## Gửi message có attribute (Sending a message with attributes)

Ví dụ này thêm các attribute vào `SendMessageRequest` trước khi gửi message.

```java
// Gửi một message có attribute.
final SendMessageRequest sendMessageRequest = new SendMessageRequest();
sendMessageRequest.withMessageBody("This is my message text.");
sendMessageRequest.withQueueUrl(myQueueUrl);
sendMessageRequest.withMessageAttributes(messageAttributes);
sqs.sendMessage(sendMessageRequest);
```

> **Quan trọng (Important)**
>
> Nếu bạn gửi message tới một First-In-First-Out (FIFO) queue, hãy đảm bảo method `sendMessage` được thực thi *sau khi* bạn đã cung cấp message group ID.
>
> Nếu bạn dùng method [`SendMessageBatch`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_SendMessageBatch.html) thay vì [`SendMessage`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_SendMessage.html), bạn phải chỉ định message attribute cho từng message trong batch.

# Các implementation JMS 1.1 được Amazon SQS hỗ trợ (Amazon SQS supported JMS 1.1 implementations)

> Nguồn: [Amazon SQS supported JMS 1.1 implementations](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/supported-implementations.html)

Amazon SQS Java Messaging Library hỗ trợ các [JMS 1.1 implementation](http://docs.oracle.com/javaee/6/api/javax/jms/package-summary.html) sau. Để biết thêm thông tin về các tính năng và khả năng được hỗ trợ của Amazon SQS Java Messaging Library, xem [Amazon SQS FAQ](https://aws.amazon.com/sqs/faqs/).

## Các interface chung được hỗ trợ (Supported common interfaces)

- `Connection`
- `ConnectionFactory`
- `Destination`
- `Session`
- `MessageConsumer`
- `MessageProducer`

## Các kiểu message được hỗ trợ (Supported message types)

- `ByteMessage`
- `ObjectMessage`
- `TextMessage`

## Các chế độ xác nhận message được hỗ trợ (Supported message acknowledgment modes)

- `AUTO_ACKNOWLEDGE`
- `CLIENT_ACKNOWLEDGE`
- `DUPS_OK_ACKNOWLEDGE`
- `UNORDERED_ACKNOWLEDGE`

> **Lưu ý (Note)**
>
> Chế độ `UNORDERED_ACKNOWLEDGE` không thuộc đặc tả JMS 1.1. Chế độ này giúp Amazon SQS cho phép một JMS client xác nhận (acknowledge) tường minh một message.

## Các header do JMS định nghĩa và các property dành riêng (JMS-defined headers and reserved properties)

### Khi gửi message (For sending messages)

Khi gửi message, bạn có thể đặt các header và property sau cho mỗi message:

- `JMSXGroupID` (bắt buộc với FIFO queue, không được phép với standard queue)
- `JMS_SQS_DeduplicationId` (tùy chọn với FIFO queue, không được phép với standard queue)

Sau khi bạn gửi message, Amazon SQS đặt các header và property sau cho mỗi message:

- `JMSMessageID`
- `JMS_SQS_SequenceNumber` (chỉ với FIFO queue)

### Khi nhận message (For receiving messages)

Khi bạn nhận message, Amazon SQS đặt các header và property sau cho mỗi message:

- `JMSDestination`
- `JMSMessageID`
- `JMSRedelivered`
- `JMSXDeliveryCount`
- `JMSXGroupID` (chỉ với FIFO queue)
- `JMS_SQS_DeduplicationId` (chỉ với FIFO queue)
- `JMS_SQS_SequenceNumber` (chỉ với FIFO queue)

> **Ghi chú của người dịch:** bản gốc ghi `ByteMessage`, nhưng tên interface thật trong JMS là `BytesMessage` (code ví dụ ở file 04 cũng dùng `BytesMessage`).

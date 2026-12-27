# Sử dụng JMS với Amazon SQS (Using JMS with Amazon SQS)

> Nguồn: [Using JMS with Amazon SQS](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-java-message-service-jms-client.html)

Amazon SQS Java Messaging Library là một interface Java Message Service (JMS) dành cho Amazon SQS, cho phép bạn tận dụng Amazon SQS trong những ứng dụng vốn đã dùng JMS. Interface này cho phép bạn dùng Amazon SQS làm JMS provider với rất ít thay đổi code. Cùng với AWS SDK for Java, Amazon SQS Java Messaging Library cho phép bạn tạo các JMS connection và session, cũng như các producer và consumer để gửi và nhận message tới/từ các Amazon SQS queue.

Thư viện hỗ trợ gửi và nhận message với một queue (mô hình point-to-point của JMS) theo [đặc tả JMS 1.1 (JMS 1.1 specification)](http://docs.oracle.com/javaee/6/api/javax/jms/package-summary.html). Thư viện hỗ trợ gửi đồng bộ (synchronously) các message dạng text, byte hoặc object tới Amazon SQS queue. Thư viện cũng hỗ trợ nhận object theo cách đồng bộ hoặc bất đồng bộ (asynchronously).

Để biết thông tin về các tính năng của Amazon SQS Java Messaging Library hỗ trợ đặc tả JMS 1.1, xem [Amazon SQS supported JMS 1.1 implementations](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/supported-implementations.html) và [Amazon SQS FAQs](https://aws.amazon.com/sqs/faqs/).

**Các chủ đề (Topics)**

- [Prerequisites for working with JMS and Amazon SQS](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/prerequisites.html)
- [Using the Amazon SQS Java Messaging Library](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/getting-started.html)
- [Using the Java Message Service with other Amazon SQS clients](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-jms-client-with-sqs-clients.html)
- [Working Java examples for using JMS with Amazon SQS standard queues](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-jms-code-examples.html)
- [Amazon SQS supported JMS 1.1 implementations](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/supported-implementations.html)

# Điều kiện tiên quyết để làm việc với JMS và Amazon SQS (Prerequisites for working with JMS and Amazon SQS)

> Nguồn: [Prerequisites for working with JMS and Amazon SQS](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/prerequisites.html)

Trước khi bắt đầu, bạn phải có các điều kiện tiên quyết sau:

- **SDK for Java**

  Có hai cách để đưa SDK for Java vào project của bạn:
  - Tải về và cài đặt SDK for Java.
  - Dùng Maven để lấy Amazon SQS Java Messaging Library.

  > **Lưu ý (Note)**
  >
  > SDK for Java được kèm theo dưới dạng một dependency.
  >
  > [SDK for Java](https://aws.amazon.com/sdkforjava/) và Amazon SQS Extended Client Library for Java yêu cầu J2SE Development Kit 8.0 trở lên.

  Để biết thông tin về việc tải SDK for Java, xem [SDK for Java](https://aws.amazon.com/sdkforjava/).

- **Amazon SQS Java Messaging Library**

  Nếu không dùng Maven, bạn phải thêm package `amazon-sqs-java-messaging-lib.jar` vào Java class path. Để biết thông tin về việc tải thư viện, xem [Amazon SQS Java Messaging Library](https://github.com/awslabs/amazon-sqs-java-messaging-lib).

  > **Lưu ý (Note)**
  >
  > Amazon SQS Java Messaging Library có hỗ trợ [Maven](http://maven.apache.org/) và [Spring Framework](http://projects.spring.io/spring-framework/).
  >
  > Để xem các code mẫu dùng Maven, Spring Framework và Amazon SQS Java Messaging Library, xem [Working Java examples for using JMS with Amazon SQS standard queues](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-jms-code-examples.html).

  ```xml
  <dependency>
    <groupId>com.amazonaws</groupId>
    <artifactId>amazon-sqs-java-messaging-lib</artifactId>
    <version>1.0.4</version>
    <type>jar</type>
  </dependency>
  ```

- **Amazon SQS Queue**

  Tạo một queue bằng AWS Management Console cho Amazon SQS, API `CreateQueue`, hoặc wrapped Amazon SQS client có sẵn trong Amazon SQS Java Messaging Library.
  - Để biết thông tin về việc tạo queue với Amazon SQS bằng AWS Management Console hoặc API `CreateQueue`, xem [Creating a Queue](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/creating-sqs-standard-queues.html#step-create-standard-queue).
  - Để biết thông tin về việc sử dụng Amazon SQS Java Messaging Library, xem [Using the Amazon SQS Java Messaging Library](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/getting-started.html).

> **Ghi chú của người dịch:** phiên bản `1.0.4` trong đoạn Maven trên là bản cũ dựa trên JMS 1.1 (`javax.jms`) và AWS SDK for Java 1.x. Hãy xem trang GitHub [amazon-sqs-java-messaging-lib](https://github.com/awslabs/amazon-sqs-java-messaging-lib) để biết phiên bản mới nhất trước khi dùng.

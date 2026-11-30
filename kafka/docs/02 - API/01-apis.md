# API

> Tổng quan các API cốt lõi của Kafka dành cho ứng dụng client, xử lý luồng, tích hợp Connect và quản trị cluster.
>
> Nguồn: <https://kafka.apache.org/44/apis/> (Apache Kafka 4.4, Apache License 2.0)

Kafka có sáu API cốt lõi:

1. **Producer API** cho phép ứng dụng gửi các luồng dữ liệu tới topic trong Kafka cluster.
2. **Consumer API** cho phép ứng dụng đọc các luồng dữ liệu từ topic trong Kafka cluster.
3. **Share Consumer API** cho phép các ứng dụng trong cùng một share group cùng phối hợp tiêu thụ và xử lý dữ liệu từ Kafka topic.
4. **Streams API** cho phép biến đổi luồng dữ liệu từ các topic đầu vào sang các topic đầu ra.
5. **Connect API** cho phép hiện thực các connector liên tục kéo (pull) dữ liệu từ một hệ thống hoặc ứng dụng nguồn (source) vào Kafka, hoặc đẩy (push) dữ liệu từ Kafka vào một hệ thống hoặc ứng dụng đích (sink).
6. **Admin API** cho phép quản lý và kiểm tra topic, broker và các đối tượng Kafka khác.

Kafka cung cấp toàn bộ chức năng của mình qua một giao thức độc lập với ngôn ngữ, và có client cho nhiều ngôn ngữ lập trình. Tuy nhiên, chỉ các client Java được duy trì như một phần của dự án Kafka chính; các client khác là những dự án mã nguồn mở độc lập. Danh sách các client không phải Java có ở [đây](https://cwiki.apache.org/confluence/x/3gDVAQ).

## Producer API

Producer API cho phép ứng dụng gửi các luồng dữ liệu tới topic trong Kafka cluster.

Ví dụ về cách dùng producer có trong [javadocs](https://kafka.apache.org/44/javadoc/index.html?org/apache/kafka/clients/producer/KafkaProducer.html "Kafka 4.4 Javadoc").

Để dùng producer, thêm Maven dependency sau vào dự án:

```xml
<dependency>
	<groupId>org.apache.kafka</groupId>
	<artifactId>kafka-clients</artifactId>
	<version>4.4.0</version>
</dependency>
```

## Consumer API

Consumer API cho phép ứng dụng đọc các luồng dữ liệu từ topic trong Kafka cluster.

Ví dụ về cách dùng consumer có trong [javadocs](https://kafka.apache.org/44/javadoc/index.html?org/apache/kafka/clients/consumer/KafkaConsumer.html "Kafka 4.4 Javadoc").

Để dùng consumer, thêm Maven dependency sau vào dự án:

```xml
<dependency>
	<groupId>org.apache.kafka</groupId>
	<artifactId>kafka-clients</artifactId>
	<version>4.4.0</version>
</dependency>
```

## Share Consumer API

Share Consumer API cho phép các ứng dụng trong cùng một share group cùng phối hợp tiêu thụ và xử lý dữ liệu từ Kafka topic.

Ví dụ về cách dùng share consumer có trong [javadocs](https://kafka.apache.org/44/javadoc/index.html?org/apache/kafka/clients/consumer/KafkaShareConsumer.html "Kafka 4.4 Javadoc").

Để dùng share consumer, thêm Maven dependency sau vào dự án:

```xml
<dependency>
	<groupId>org.apache.kafka</groupId>
	<artifactId>kafka-clients</artifactId>
	<version>4.4.0</version>
</dependency>
```

## Streams API

[Streams](https://kafka.apache.org/44/streams/) API cho phép biến đổi luồng dữ liệu từ các topic đầu vào sang các topic đầu ra.

Ví dụ về cách dùng thư viện này có trong [javadocs](https://kafka.apache.org/44/javadoc/index.html?org/apache/kafka/streams/KafkaStreams.html "Kafka 4.4 Javadoc").

Tài liệu bổ sung về cách dùng Streams API có ở [đây](https://kafka.apache.org/44/streams/).

Để dùng Kafka Streams, thêm Maven dependency sau vào dự án:

```xml
<dependency>
	<groupId>org.apache.kafka</groupId>
	<artifactId>kafka-streams</artifactId>
	<version>4.4.0</version>
</dependency>
```

Khi dùng Scala, bạn có thể tuỳ chọn thêm thư viện `kafka-streams-scala`. Tài liệu bổ sung về cách dùng Kafka Streams DSL cho Scala có [trong developer guide](https://kafka.apache.org/44/streams/developer-guide/dsl-api/#kafka-streams-dsl-for-scala).

Để dùng Kafka Streams DSL cho Scala 2.13, thêm Maven dependency sau vào dự án:

> **⚠️ THÔNG BÁO NGỪNG HỖ TRỢ (DEPRECATION)**: Thư viện `kafka-streams-scala` đã bị deprecated kể từ Kafka 4.3
> và sẽ bị loại bỏ trong Kafka 5.0. Hãy chuyển sang dùng trực tiếp Java Streams API từ Scala.
> Xem [hướng dẫn chuyển đổi (migration guide)](https://kafka.apache.org/44/streams/developer-guide/scala-migration) để biết chi tiết.

```xml
<dependency>
	<groupId>org.apache.kafka</groupId>
	<artifactId>kafka-streams-scala_2.13</artifactId>
	<version>4.4.0</version>
</dependency>
```

## Connect API

Connect API cho phép hiện thực các connector liên tục kéo dữ liệu từ một hệ thống dữ liệu nguồn vào Kafka, hoặc đẩy dữ liệu từ Kafka vào một hệ thống dữ liệu đích (sink).

Tuy vậy, nhiều người dùng Connect sẽ không cần dùng trực tiếp API này: họ có thể dùng các connector dựng sẵn mà không cần viết dòng code nào. Thông tin bổ sung về cách dùng Connect có ở [đây](https://kafka.apache.org/documentation.html#connect).

Ai muốn tự hiện thực connector riêng có thể xem [javadoc](https://kafka.apache.org/44/javadoc/index.html?org/apache/kafka/connect "Kafka 4.4 Javadoc").

## Admin API

Admin API hỗ trợ quản lý và kiểm tra topic, broker, ACL và các đối tượng Kafka khác.

Để dùng Admin API, thêm Maven dependency sau vào dự án:

```xml
<dependency>
	<groupId>org.apache.kafka</groupId>
	<artifactId>kafka-clients</artifactId>
	<version>4.4.0</version>
</dependency>
```

Để biết thêm thông tin về Admin API, xem [javadoc](https://kafka.apache.org/44/javadoc/index.html?org/apache/kafka/clients/admin/Admin.html "Kafka 4.4 Javadoc").

---

Trang trước: [Hệ sinh thái](<../01 - Getting Started/04-ecosystem.md>) · Trang tiếp theo: [Internal API Checker](02-internal-api-checker.md)

# Bắt đầu nhanh (Quick Start)

> Chạy Kafka trên máy local, tạo topic, ghi và đọc event, rồi khám phá Kafka Connect và Kafka Streams.
>
> Nguồn: <https://kafka.apache.org/44/getting-started/quickstart/> (Apache Kafka 4.4, Apache License 2.0)

## Bước 1: Tải Kafka

[Tải về](https://www.apache.org/dyn/closer.cgi?path=/kafka/4.4.0/kafka_2.13-4.4.0.tgz) bản phát hành Kafka mới nhất và giải nén:

```bash
tar -xzf kafka_2.13-4.4.0.tgz
cd kafka_2.13-4.4.0
```

## Bước 2: Khởi động môi trường Kafka

LƯU Ý: Môi trường local của bạn phải cài Java 17 trở lên.

Có thể chạy Kafka bằng các script local cùng file đã tải về, hoặc bằng Docker image.

### Dùng file đã tải về

Sinh một Cluster UUID:

```bash
KAFKA_CLUSTER_ID="$(bin/kafka-storage.sh random-uuid)"
```

Format các thư mục log:

```bash
bin/kafka-storage.sh format --standalone -t $KAFKA_CLUSTER_ID -c config/server.properties
```

Khởi động Kafka server:

```bash
bin/kafka-server-start.sh config/server.properties
```

Khi Kafka server khởi động thành công, bạn sẽ có một môi trường Kafka cơ bản đang chạy và sẵn sàng sử dụng.

### Dùng Docker image Apache Kafka chạy trên JVM

Lấy Docker image:

```bash
docker pull apache/kafka:4.4.0
```

Khởi động Kafka Docker container:

```bash
docker run -p 9092:9092 apache/kafka:4.4.0
```

### Dùng Docker image Apache Kafka native dựa trên GraalVM

Lấy Docker image:

```bash
docker pull apache/kafka-native:4.4.0
```

Khởi động Kafka Docker container:

```bash
docker run -p 9092:9092 apache/kafka-native:4.4.0
```

## Bước 3: Tạo topic để lưu event

Kafka là một _nền tảng event streaming_ phân tán, cho phép bạn đọc, ghi, lưu trữ và xử lý [_event_](https://kafka.apache.org/documentation/#messages) (trong tài liệu còn gọi là _record_ hoặc _message_) trên nhiều máy.

Ví dụ về event: giao dịch thanh toán, cập nhật vị trí địa lý từ điện thoại di động, đơn giao hàng, số đo cảm biến từ thiết bị IoT hoặc thiết bị y tế, và nhiều thứ khác. Các event này được tổ chức và lưu trữ trong các [_topic_](01-introduction.md#các-khái-niệm-và-thuật-ngữ-chính). Nói rất đơn giản, topic giống một thư mục trong hệ thống file, còn event là các file trong thư mục đó.

Vì vậy, trước khi ghi những event đầu tiên, bạn phải tạo một topic. Mở một phiên terminal khác và chạy:

```bash
bin/kafka-topics.sh --create --topic quickstart-events --bootstrap-server localhost:9092
```

Mọi công cụ dòng lệnh của Kafka đều có thêm các tuỳ chọn khác: chạy lệnh `kafka-topics.sh` không kèm tham số nào để xem hướng dẫn sử dụng. Ví dụ, lệnh này cũng có thể cho bạn xem [các chi tiết như số partition](01-introduction.md#các-khái-niệm-và-thuật-ngữ-chính) của topic mới:

```bash
bin/kafka-topics.sh --describe --topic quickstart-events --bootstrap-server localhost:9092
```

Kết quả sẽ trông tương tự:

```text
Topic: quickstart-events        TopicId: NPmZHyhbR9y00wMglMH2sg PartitionCount: 1       ReplicationFactor: 1	Configs:
Topic: quickstart-events Partition: 0    Leader: 0   Replicas: 0 Isr: 0
```

## Bước 4: Ghi vài event vào topic

Kafka client giao tiếp với các Kafka broker qua mạng để ghi (hoặc đọc) event. Sau khi nhận được, broker sẽ lưu event một cách bền vững và chịu lỗi, trong bao lâu tuỳ bạn cần — thậm chí là mãi mãi.

Chạy console producer client để ghi vài event vào topic. Mặc định, mỗi dòng bạn nhập sẽ được ghi thành một event riêng vào topic.

```bash
bin/kafka-console-producer.sh --topic quickstart-events --bootstrap-server localhost:9092
```

Khi dấu nhắc `>` xuất hiện, nhập vài event, mỗi event một dòng:

```text
This is my first event
This is my second event
```

Bạn có thể dừng producer client bằng `Ctrl-C` bất cứ lúc nào.

## Bước 5: Đọc event

Mở một phiên terminal khác và chạy console consumer client để đọc các event bạn vừa tạo:

```bash
bin/kafka-console-consumer.sh --topic quickstart-events --from-beginning --bootstrap-server localhost:9092
```

Kết quả ví dụ:

```text
This is my first event
This is my second event
```

Bạn có thể dừng consumer client bằng `Ctrl-C` bất cứ lúc nào.

Cứ thoải mái thử nghiệm: ví dụ, quay lại terminal producer (bước trước) để ghi thêm event, và xem các event đó xuất hiện ngay lập tức trong terminal consumer.

Vì event được lưu bền vững trong Kafka, chúng có thể được đọc bao nhiêu lần và bởi bao nhiêu consumer tuỳ ý. Bạn có thể dễ dàng kiểm chứng điều này bằng cách mở thêm một phiên terminal nữa và chạy lại lệnh trên.

## Bước 6: Import/export dữ liệu dưới dạng luồng event với Kafka Connect

Có lẽ bạn đang có rất nhiều dữ liệu trong các hệ thống sẵn có như cơ sở dữ liệu quan hệ hay hệ thống messaging truyền thống, cùng với nhiều ứng dụng đang dùng các hệ thống đó. [Kafka Connect](https://kafka.apache.org/documentation/#connect) cho phép bạn liên tục nạp dữ liệu từ hệ thống bên ngoài vào Kafka, và ngược lại. Đây là một công cụ có thể mở rộng, chạy các _connector_ — nơi hiện thực logic riêng để tương tác với một hệ thống bên ngoài. Nhờ vậy, việc tích hợp các hệ thống sẵn có với Kafka trở nên rất dễ dàng. Để quá trình này còn dễ hơn nữa, đã có sẵn hàng trăm connector như vậy.

Trong phần quickstart này, ta sẽ xem cách chạy Kafka Connect với các connector đơn giản: import dữ liệu từ một file vào Kafka topic, và export dữ liệu từ Kafka topic ra một file.

Trước tiên, hãy đảm bảo thêm `connect-file-4.4.0.jar` vào thuộc tính `plugin.path` trong cấu hình của Connect worker. Trong phạm vi quickstart này, ta sẽ dùng đường dẫn tương đối và coi gói connector là một uber jar; cách này hoạt động khi các lệnh quickstart được chạy từ thư mục cài đặt. Tuy nhiên, cần lưu ý rằng với triển khai production, dùng đường dẫn tuyệt đối luôn là lựa chọn tốt hơn. Xem [plugin.path](https://kafka.apache.org/44/configuration/kafka-connect-configs/#connectconfigs_plugin.path) để biết mô tả chi tiết về cách thiết lập cấu hình này.

Sửa file `config/connect-standalone.properties`, thêm hoặc đổi thuộc tính cấu hình `plugin.path` cho khớp như sau, rồi lưu file:

```bash
echo "plugin.path=libs/connect-file-4.4.0.jar" >> config/connect-standalone.properties
```

Sau đó, bắt đầu bằng việc tạo một ít dữ liệu mẫu để thử:

```bash
echo foo > test.txt
echo bar >> test.txt
```

Tiếp theo, ta sẽ khởi động hai connector chạy ở chế độ _standalone_, nghĩa là chúng chạy trong một process local duy nhất, dành riêng. Trong ví dụ này, ta truyền vào ba file cấu hình làm tham số: một file cấu hình worker, tiếp theo là hai file cấu hình connector. Cấu hình worker chứa các thiết lập chung cho process Kafka Connect, như các Kafka broker cần kết nối tới và định dạng serialization của dữ liệu. Mỗi cấu hình connector chỉ định một connector cần tạo, bao gồm tên connector duy nhất, class connector cần khởi tạo, và các cấu hình khác mà connector cần.

```bash
bin/connect-standalone.sh config/connect-standalone.properties config/connect-file-source.properties config/connect-file-sink.properties
```

Các file cấu hình mẫu này đi kèm Kafka, dùng cấu hình cluster local mặc định mà bạn đã khởi động trước đó, và tạo hai connector: connector thứ nhất là **source connector**, đọc từng dòng từ một file đầu vào và ghi mỗi dòng vào một Kafka topic; connector thứ hai là **sink connector**, đọc message từ một Kafka topic và ghi mỗi message thành một dòng trong file đầu ra.

Trong lúc khởi động, bạn sẽ thấy nhiều log message, trong đó có một số cho biết các connector đang được khởi tạo. Khi process Kafka Connect đã khởi động, source connector sẽ bắt đầu đọc các dòng từ `test.txt` và ghi chúng vào topic `connect-test`, còn sink connector sẽ bắt đầu đọc message từ topic `connect-test` và ghi chúng vào file `test.sink.txt`. Ta có thể kiểm tra dữ liệu đã đi qua toàn bộ pipeline bằng cách xem nội dung file đầu ra:

```bash
more test.sink.txt
```

Kết quả ví dụ:

```text
foo
bar
```

Lưu ý rằng dữ liệu đang được lưu trong Kafka topic `connect-test`, nên ta cũng có thể chạy một console consumer để xem dữ liệu trong topic (hoặc dùng code consumer tự viết để xử lý nó):

```bash
bin/kafka-console-consumer.sh --bootstrap-server localhost:9092 --topic connect-test --from-beginning
```

Kết quả ví dụ:

```text
{"schema":{"type":"string","optional":false},"payload":"foo"}
{"schema":{"type":"string","optional":false},"payload":"bar"}
…
```

Các connector vẫn tiếp tục xử lý dữ liệu, nên ta có thể thêm dữ liệu vào file và xem nó đi qua pipeline:

```bash
echo "Another line" >> test.txt
```

Bạn sẽ thấy dòng đó xuất hiện trong output của console consumer và trong file sink.

## Bước 7: Xử lý event với Kafka Streams

Khi dữ liệu đã được lưu trong Kafka dưới dạng event, bạn có thể xử lý nó bằng thư viện client [Kafka Streams](https://kafka.apache.org/documentation/streams) cho Java/Scala. Thư viện này cho phép bạn hiện thực các ứng dụng thời gian thực và microservices trọng yếu (mission-critical), trong đó dữ liệu đầu vào và/hoặc đầu ra được lưu trong Kafka topic. Kafka Streams kết hợp sự đơn giản của việc viết và triển khai ứng dụng Java/Scala thông thường ở phía client với lợi ích từ công nghệ cluster phía server của Kafka, giúp các ứng dụng này có khả năng mở rộng cao, co giãn, chịu lỗi và phân tán. Thư viện hỗ trợ xử lý exactly-once, các thao tác có trạng thái (stateful) và aggregation, windowing, join, xử lý dựa trên event-time, và nhiều thứ khác.

Để bạn nếm thử lần đầu, đây là cách hiện thực thuật toán `WordCount` quen thuộc:

```java
KStream<String, String> textLines = builder.stream("quickstart-events");

KTable<String, Long> wordCounts = textLines
            .flatMapValues(line -> Arrays.asList(line.toLowerCase().split(" ")))
            .groupBy((keyIgnored, word) -> word)
            .count();

wordCounts.toStream().to("output-topic", Produced.with(Serdes.String(), Serdes.Long()));
```

[Demo Kafka Streams](https://kafka.apache.org/44/streams/quickstart) và [hướng dẫn phát triển ứng dụng](https://kafka.apache.org/44/streams/tutorial) trình bày cách viết code và chạy một ứng dụng streaming như vậy từ đầu đến cuối.

## Bước 8: Tắt môi trường Kafka

Giờ bạn đã đến cuối phần quickstart, cứ thoải mái dỡ bỏ môi trường Kafka hoặc tiếp tục vọc thử.

1. Dừng producer client và consumer client bằng `Ctrl-C`, nếu bạn chưa làm.
2. Dừng Kafka broker bằng `Ctrl-C`.

Nếu bạn cũng muốn xoá toàn bộ dữ liệu của môi trường Kafka local, bao gồm mọi event bạn đã tạo trong quá trình làm, hãy chạy lệnh:

```bash
rm -rf /tmp/kafka-logs /tmp/kraft-combined-logs
```

## Chúc mừng!

Bạn đã hoàn thành phần quickstart của Apache Kafka.

Để tìm hiểu thêm, chúng tôi gợi ý các bước tiếp theo:

- Đọc qua phần [Giới thiệu](01-introduction.md) ngắn gọn để biết Kafka hoạt động thế nào ở mức tổng quan, các khái niệm chính, và Kafka so sánh ra sao với các công nghệ khác. Để hiểu Kafka chi tiết hơn, hãy xem [Documentation](https://kafka.apache.org/documentation/).
- Duyệt qua các [Use Case](https://kafka.apache.org/powered-by) để xem người dùng trong cộng đồng toàn cầu đang khai thác giá trị từ Kafka như thế nào.
- Tham gia một [nhóm meetup Kafka tại địa phương](https://kafka.apache.org/events) và [xem các bài nói tại Kafka Summit](https://kafka-summit.org/past-events/), hội nghị chính của cộng đồng Kafka.

---

Trang trước: [Các trường hợp sử dụng](02-uses.md) · Trang tiếp theo: [Hệ sinh thái](04-ecosystem.md)

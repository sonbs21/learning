# Các trường hợp sử dụng (Use Cases)

> Tìm hiểu các trường hợp sử dụng Kafka phổ biến: messaging, theo dõi hoạt động, xử lý luồng và lưu trữ dữ liệu sự kiện.
>
> Nguồn: <https://kafka.apache.org/44/getting-started/uses/> (Apache Kafka 4.4, Apache License 2.0)

Dưới đây là mô tả một vài trường hợp sử dụng phổ biến của Apache Kafka®. Để xem tổng quan nhiều lĩnh vực trong số này khi áp dụng thực tế, hãy đọc [bài blog này](https://www.linkedin.com/blog/engineering/distributed-systems/log-what-every-software-engineer-should-know-about-real-time-datas-unifying).

## Messaging (truyền thông điệp)

Kafka hoạt động tốt khi thay thế cho một message broker truyền thống. Message broker được dùng vì nhiều lý do (tách rời việc xử lý khỏi phía sinh dữ liệu, làm bộ đệm cho các message chưa được xử lý, v.v.). So với phần lớn các hệ thống messaging, Kafka có throughput tốt hơn, cùng với partitioning, replication và khả năng chịu lỗi được tích hợp sẵn, nên là giải pháp tốt cho các ứng dụng xử lý message quy mô lớn.

Theo kinh nghiệm của chúng tôi, các trường hợp dùng cho messaging thường có throughput tương đối thấp, nhưng có thể yêu cầu độ trễ end-to-end thấp và thường phụ thuộc vào các đảm bảo bền vững (durability) mạnh mà Kafka cung cấp.

Trong lĩnh vực này, Kafka tương đương với các hệ thống messaging truyền thống như [ActiveMQ](https://activemq.apache.org) hay [RabbitMQ](https://www.rabbitmq.com).

## Theo dõi hoạt động website (Website Activity Tracking)

Trường hợp sử dụng ban đầu của Kafka là xây dựng lại pipeline theo dõi hoạt động người dùng dưới dạng một tập các feed publish-subscribe theo thời gian thực. Nghĩa là hoạt động trên site (lượt xem trang, tìm kiếm, hay các thao tác khác của người dùng) được publish vào các topic trung tâm, mỗi loại hoạt động một topic. Các feed này có thể được subscribe cho nhiều mục đích, bao gồm xử lý thời gian thực, giám sát thời gian thực, và nạp vào Hadoop hoặc các hệ thống data warehouse offline để xử lý và làm báo cáo offline.

Dữ liệu theo dõi hoạt động thường có khối lượng rất lớn, vì mỗi lượt xem trang của người dùng sinh ra nhiều message hoạt động.

## Metrics (số liệu vận hành)

Kafka thường được dùng cho dữ liệu giám sát vận hành. Việc này bao gồm tổng hợp số liệu thống kê từ các ứng dụng phân tán để tạo ra các feed dữ liệu vận hành tập trung.

## Tổng hợp log (Log Aggregation)

Nhiều người dùng Kafka thay thế cho giải pháp tổng hợp log. Tổng hợp log thường thu thập các file log vật lý từ các server và đưa vào một nơi tập trung (có thể là file server hoặc HDFS) để xử lý. Kafka trừu tượng hoá chi tiết về file và đưa ra một abstraction gọn gàng hơn cho dữ liệu log hay sự kiện dưới dạng một luồng message. Điều này cho phép xử lý với độ trễ thấp hơn, đồng thời hỗ trợ dễ dàng hơn nhiều nguồn dữ liệu và việc tiêu thụ dữ liệu phân tán. So với các hệ thống xoay quanh log như Scribe hay Flume, Kafka có hiệu năng tốt tương đương, đảm bảo bền vững mạnh hơn nhờ replication, và độ trễ end-to-end thấp hơn nhiều.

## Xử lý luồng (Stream Processing)

Nhiều người dùng Kafka xử lý dữ liệu trong các pipeline gồm nhiều giai đoạn: dữ liệu đầu vào thô được tiêu thụ từ các Kafka topic, rồi được tổng hợp (aggregate), làm giàu (enrich) hoặc biến đổi theo cách khác thành các topic mới để tiêu thụ tiếp hoặc xử lý tiếp theo. Ví dụ, một pipeline xử lý để gợi ý bài báo có thể crawl nội dung bài viết từ các RSS feed và publish vào topic "articles"; bước xử lý tiếp theo có thể chuẩn hoá hoặc loại bỏ trùng lặp nội dung này rồi publish nội dung đã làm sạch vào một topic mới; bước xử lý cuối cùng có thể cố gắng gợi ý nội dung đó cho người dùng. Những pipeline xử lý như vậy tạo thành các đồ thị luồng dữ liệu thời gian thực dựa trên từng topic riêng lẻ. Từ phiên bản 0.10.0.0, Apache Kafka có sẵn một thư viện xử lý luồng nhẹ nhưng mạnh mẽ tên là [Kafka Streams](https://kafka.apache.org/documentation/streams) để thực hiện việc xử lý dữ liệu như mô tả ở trên. Ngoài Kafka Streams, các công cụ xử lý luồng mã nguồn mở thay thế gồm [Apache Storm](https://storm.apache.org/) và [Apache Samza](https://samza.apache.org/).

## Event Sourcing

[Event sourcing](https://martinfowler.com/eaaDev/EventSourcing.html) là một phong cách thiết kế ứng dụng, trong đó các thay đổi trạng thái được ghi lại thành một chuỗi record sắp xếp theo thời gian. Kafka hỗ trợ lưu trữ dữ liệu log rất lớn, nên là một backend tuyệt vời cho ứng dụng được xây dựng theo phong cách này.

## Commit Log

Kafka có thể đóng vai trò như một dạng commit-log bên ngoài cho một hệ thống phân tán. Log giúp replicate dữ liệu giữa các node và đóng vai trò cơ chế đồng bộ lại để các node bị lỗi khôi phục dữ liệu của mình. Tính năng [log compaction](https://kafka.apache.org/documentation.html#compaction) trong Kafka giúp hỗ trợ cách dùng này. Trong cách dùng này, Kafka tương tự dự án [Apache BookKeeper](https://bookkeeper.apache.org/).

---

Trang trước: [Giới thiệu](01-introduction.md) · Trang tiếp theo: [Bắt đầu nhanh](03-quickstart.md)

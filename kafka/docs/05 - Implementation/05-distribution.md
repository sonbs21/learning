# Phân tán (Distribution)

> Cách Kafka theo dõi offset của consumer thông qua group coordinator.
>
> Nguồn: <https://kafka.apache.org/44/implementation/distribution/> (Apache Kafka 4.4, Apache License 2.0)

## Theo dõi offset của consumer (Consumer Offset Tracking)

Kafka consumer theo dõi offset lớn nhất mà nó đã tiêu thụ trong mỗi partition, và có khả năng commit offset để có thể tiếp tục từ các offset đó khi khởi động lại. Kafka cung cấp tuỳ chọn lưu toàn bộ offset của một consumer group trên một broker được chỉ định (cho group đó), gọi là group coordinator. Tức là, mọi instance consumer trong consumer group đó nên gửi các lần commit và fetch offset tới group coordinator (broker) đó. Consumer group được phân cho các coordinator dựa trên tên group. Consumer có thể tìm coordinator của mình bằng cách gửi một FindCoordinatorRequest tới bất kỳ Kafka broker nào và đọc FindCoordinatorResponse, trong đó có thông tin chi tiết về coordinator. Sau đó consumer có thể commit hoặc fetch offset từ broker coordinator. Nếu coordinator di chuyển, consumer sẽ cần tìm lại coordinator. Việc commit offset có thể được instance consumer thực hiện tự động hoặc thủ công.

Khi group coordinator nhận một OffsetCommitRequest, nó append request vào một Kafka topic compacted đặc biệt tên `__consumer_offsets`. Broker chỉ gửi response commit offset thành công cho consumer sau khi mọi replica của topic offset đã nhận được các offset. Nếu các offset không được replicate xong trong một khoảng timeout có thể cấu hình, việc commit offset sẽ thất bại và consumer có thể thử commit lại sau một khoảng backoff. Các broker định kỳ compact topic offset, vì nó chỉ cần duy trì lần commit offset gần nhất cho mỗi partition. Coordinator cũng cache các offset trong một bảng trong bộ nhớ để phục vụ việc fetch offset nhanh chóng.

Khi coordinator nhận một request fetch offset, nó chỉ đơn giản trả về vector offset đã commit gần nhất từ cache offset. Trong trường hợp coordinator vừa được khởi động, hoặc vừa trở thành coordinator của một tập consumer group mới (bằng cách trở thành leader của một partition thuộc topic offset), nó có thể cần nạp partition của topic offset vào cache. Khi đó, việc fetch offset sẽ thất bại với CoordinatorLoadInProgressException, và consumer có thể thử lại OffsetFetchRequest sau một khoảng backoff.

---

Trang trước: [Log](04-log.md) · Trang tiếp theo: [Các thao tác Kafka cơ bản](<../06 - Operations/01-basic-kafka-operations.md>)

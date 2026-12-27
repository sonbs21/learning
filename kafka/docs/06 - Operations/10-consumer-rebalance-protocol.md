# Giao thức rebalance của consumer (Consumer Rebalance Protocol)

> Giao thức rebalance consumer thế hệ mới (KIP-848): cấu hình phía server và consumer, cách nâng cấp/hạ cấp, lộ trình phát triển và các giới hạn.
>
> Nguồn: <https://kafka.apache.org/44/operations/consumer-rebalance-protocol/> (Apache Kafka 4.4, Apache License 2.0)

## Tổng quan (Overview)

Kể từ Apache Kafka 4.0, Giao thức Rebalance Consumer Thế hệ Mới ([KIP-848](https://cwiki.apache.org/confluence/x/HhD1D)) đã ở trạng thái Generally Available (GA — phát hành chính thức), sẵn sàng cho các workload production. Rebalance là quá trình phân chia lại partition giữa các consumer trong một consumer group.
Giao thức này cải thiện khả năng mở rộng (scalability) của consumer group đồng thời đơn giản hóa consumer. Nó cũng giảm thời gian rebalance, nhờ thiết kế hoàn toàn tăng dần (incremental), không còn dựa vào một rào đồng bộ hóa toàn cục (global synchronization barrier).

Giờ đây có hai loại consumer group, được đặt tên theo việc các consumer đang dùng group protocol "consumer" mới hay group protocol "classic" trước đây.

## Server

Giao thức consumer mới được bật tự động trên server kể từ Apache Kafka 4.0. Việc bật và tắt giao thức ở phía server được điều khiển bởi feature flag `group.version`.

Khoảng thời gian heartbeat (nhịp tim — tín hiệu consumer gửi định kỳ để báo còn sống) và session timeout của consumer giờ do server điều khiển, với các cấu hình sau:

  * `group.consumer.heartbeat.interval.ms`
  * `group.consumer.session.timeout.ms`

Chiến lược phân công (assignment strategy) cũng do server điều khiển. Cấu hình `group.consumer.assignors` có thể dùng để chỉ định danh sách các assignor (bộ phân công partition) khả dụng cho các group `Consumer`.
* Các assignor `uniform` và `range` được cung cấp sẵn
* `uniform` là assignor mặc định (assignor đầu tiên trong danh sách `group.consumer.assignors`) trừ khi Consumer chọn một assignor khác (qua cấu hình client `group.remote.assignor`)
* có thể hiện thực các chiến lược phân công tùy chỉnh ở phía server, bằng cách hiện thực interface `ConsumerGroupPartitionAssignor` và chỉ định tên lớp đầy đủ trong cấu hình `group.consumer.assignors`.

### Chuyển đổi từ assignor phía client (Migrating from Client-side Assignors)

Bảng sau cho thấy ánh xạ từ các assignor phía client sang các assignor mới phía server:

| Assignor phía client      | Assignor phía server |
|---------------------------|----------------------|
| RangeAssignor             | range                |
| CooperativeStickyAssignor | uniform              |
| StickyAssignor            | uniform              |
| RoundRobinAssignor        | uniform              |

## Consumer

Kể từ Apache Kafka 4.0, Consumer hỗ trợ đầy đủ giao thức rebalance Consumer mới. Tuy nhiên, giao thức này không được bật mặc định. Cấu hình `group.protocol` phải được đặt thành `consumer` để bật nó. Khi được bật, giao thức consumer mới được dùng cùng với một mô hình luồng (threading model) được cải tiến.

Các phương thức `subscribe(SubscriptionPattern)` và `subscribe(SubscriptionPattern, ConsumerRebalanceListener)` đã được thêm vào để subscribe theo biểu thức chính quy (regular expression) với giao thức rebalance Consumer mới. Với các phương thức này, biểu thức chính quy dùng định dạng RE2J và giờ được đánh giá ở phía server.

Các metric mới đã được thêm vào Consumer khi dùng giao thức rebalance mới, chủ yếu giúp quan sát mô hình luồng cải tiến. Xem [New Consumer Metrics](https://cwiki.apache.org/confluence/x/lQ_TEg).

Khi giao thức rebalance mới được bật, các cấu hình và API sau không còn dùng được:

  * `heartbeat.interval.ms`
  * `session.timeout.ms`
  * `partition.assignment.strategy`
  * `enforceRebalance(String)` và `enforceRebalance()`

## Nâng cấp & hạ cấp (Upgrade & Downgrade)

### Ngoại tuyến (Offline)

Consumer group được tự động chuyển từ `Classic` sang `Consumer` và ngược lại khi chúng rỗng (không còn thành viên). Do đó, có thể đổi giao thức mà group sử dụng bằng cách tắt tất cả consumer rồi khởi động lại chúng với cấu hình `group.protocol=consumer`. Nhược điểm là phải dừng consumer group.

### Trực tuyến (Online)

Consumer group có thể được nâng cấp mà không có downtime (thời gian ngừng hoạt động) bằng cách triển khai lần lượt (roll out) consumer với cấu hình `group.protocol=consumer`. Khi consumer đầu tiên dùng giao thức rebalance Consumer mới tham gia group, group được chuyển từ `Classic` sang `Consumer`, và giao thức rebalance Classic được cho tương tác (interoperate) để hoạt động cùng giao thức rebalance Consumer mới. Điều này chỉ khả thi khi classic group dùng một assignor không nhúng metadata tùy chỉnh.

Consumer group có thể được hạ cấp bằng quy trình ngược lại. Trong trường hợp này, group được chuyển từ `Consumer` sang `Classic` khi consumer cuối cùng dùng giao thức rebalance Consumer mới rời khỏi group.

## Lộ trình phát triển (Evolution Timeline)

Lộ trình phát triển của giao thức rebalance Consumer được mô tả trong [KIP-1274](https://cwiki.apache.org/confluence/display/KAFKA/KIP-1274%3A+Deprecate+and+remove+support+for+Classic+rebalance+protocol+in+KafkaConsumer), và dự kiến như sau:

  * **Apache Kafka 3.7**: Early Access (truy cập sớm)
  * **Apache Kafka 4.0**: GA (sẵn sàng cho production).
  * **Apache Kafka 5.0**: `KafkaConsumer` mặc định dùng giao thức `Consumer`, trong khi vẫn hỗ trợ `Classic`
  * **Apache Kafka 6.0**: `KafkaConsumer` chỉ hỗ trợ `Consumer` làm giao thức rebalance, trong khi broker vẫn hỗ trợ `Classic` để tương thích ngược (backward compatibility).

## Giới hạn (Limitations)

  * Các assignor phía client hiện không được hỗ trợ và không nằm trong phạm vi. Hãy dùng [KAFKA-18327](https://issues.apache.org/jira/browse/KAFKA-18327) để góp ý nếu bạn có các chiến lược phân công tùy chỉnh có thể chưa được đáp ứng.
  * Các chiến lược phân công nhận biết rack (rack-aware) chưa được hỗ trợ đầy đủ (đang được phát triển, xem [KAFKA-19387](https://issues.apache.org/jira/browse/KAFKA-19387)).

---

Trang trước: [Tiered Storage](09-tiered-storage.md) · Trang tiếp theo: [Giao thức transaction](11-transaction-protocol.md)

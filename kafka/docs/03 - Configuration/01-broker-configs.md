# Cấu hình Broker (Broker Configs)

> Tài liệu tham khảo cấu hình Kafka broker.
>
> Nguồn: <https://kafka.apache.org/44/configuration/broker-configs/> (Apache Kafka 4.4, Apache License 2.0)

Các cấu hình thiết yếu gồm:

- `node.id`
- `log.dirs`
- `process.roles`
- `controller.quorum.bootstrap.servers`
- `controller.listener.names`

Các cấu hình broker và giá trị mặc định được trình bày chi tiết hơn trong bảng tham khảo đầy đủ.

> **Ghi chú của người dịch:** Trang gốc nhúng bảng sinh tự động gồm 353 cấu hình broker. Bảng này chưa được dịch; xem bản gốc tại <https://kafka.apache.org/44/generated/kafka_config.html> (hoặc ngay trên trang nguồn).

Chi tiết hơn về cấu hình broker có thể xem trong class Scala `kafka.server.KafkaConfig`.

## Cập nhật cấu hình Broker

Từ Kafka phiên bản 1.1 trở đi, một số cấu hình broker có thể được cập nhật mà không cần khởi động lại broker. Xem cột `Dynamic Update Mode` trong bảng Broker Configs để biết chế độ cập nhật của từng cấu hình broker.

- `read-only`: Cần khởi động lại broker để cập nhật.
- `per-broker`: Có thể cập nhật động cho từng broker.
- `cluster-wide`: Có thể cập nhật động như một giá trị mặc định cho toàn cluster. Cũng có thể cập nhật như giá trị riêng cho từng broker để thử nghiệm.

Để thay đổi cấu hình broker hiện tại cho broker id 0 (ví dụ, số thread của log cleaner):

```bash
$ bin/kafka-configs.sh --bootstrap-server localhost:9092 --entity-type brokers --entity-name 0 --alter --add-config log.cleaner.threads=2
```

Để xem các cấu hình broker động hiện tại của broker id 0:

```bash
$ bin/kafka-configs.sh --bootstrap-server localhost:9092 --entity-type brokers --entity-name 0 --describe
```

Để xoá một cấu hình ghi đè (override) và quay về giá trị cấu hình tĩnh hoặc giá trị mặc định cho broker id 0 (ví dụ, số thread của log cleaner):

```bash
$ bin/kafka-configs.sh --bootstrap-server localhost:9092 --entity-type brokers --entity-name 0 --alter --delete-config log.cleaner.threads
```

Để cập nhật log level cho một logger trên broker id 0:

```bash
$ bin/kafka-configs.sh --bootstrap-server localhost:9092 --broker-logger 0 --add-config org.apache.kafka.server.quota.ClientQuotaManager\$ThrottledChannelReaper=DEBUG --alter
```

Một số cấu hình có thể được đặt làm giá trị mặc định cho toàn cluster để giữ giá trị nhất quán trên cả cluster. Mọi broker trong cluster sẽ xử lý việc cập nhật giá trị mặc định của cluster. Ví dụ, để cập nhật số thread log cleaner trên tất cả broker:

```bash
$ bin/kafka-configs.sh --bootstrap-server localhost:9092 --entity-type brokers --entity-default --alter --add-config log.cleaner.threads=2
```

Để xem các cấu hình mặc định động cấp cluster đang được đặt:

```bash
$ bin/kafka-configs.sh --bootstrap-server localhost:9092 --entity-type brokers --entity-default --describe
```

Mọi cấu hình có thể đặt ở cấp cluster cũng có thể đặt ở cấp từng broker (ví dụ để thử nghiệm). Nếu một giá trị cấu hình được định nghĩa ở nhiều cấp khác nhau, thứ tự ưu tiên sau sẽ được áp dụng:

1. Cấu hình động theo từng broker, lưu trong metadata log
2. Cấu hình mặc định động cấp cluster, lưu trong metadata log
3. Cấu hình broker tĩnh trong `server.properties`
4. Giá trị mặc định của Kafka, xem bảng broker configs

### Cập nhật SSL Keystore của một listener đang có

Broker có thể được cấu hình với SSL keystore có thời hạn hiệu lực ngắn để giảm rủi ro chứng chỉ bị lộ. Keystore có thể được cập nhật động mà không cần khởi động lại broker. Tên cấu hình phải có tiền tố listener `listener.name.{listenerName}.` để chỉ cấu hình keystore của một listener cụ thể được cập nhật. Các cấu hình sau có thể được cập nhật trong một request alter duy nhất ở cấp từng broker:

- `ssl.keystore.type`
- `ssl.keystore.location`
- `ssl.keystore.password`
- `ssl.key.password`

Nếu listener đó là inter-broker listener, việc cập nhật chỉ được cho phép khi keystore mới được tin cậy bởi truststore đã cấu hình cho listener đó. Với các listener khác, broker không kiểm tra độ tin cậy (trust validation) của keystore. Chứng chỉ phải được ký bởi cùng certificate authority (CA) đã ký chứng chỉ cũ để tránh lỗi xác thực client.

### Cập nhật SSL Truststore của một listener đang có

Truststore của broker có thể được cập nhật động mà không cần khởi động lại broker, để thêm hoặc bớt chứng chỉ. Truststore mới sẽ được dùng để xác thực các kết nối client mới. Tên cấu hình phải có tiền tố listener `listener.name.{listenerName}.` để chỉ cấu hình truststore của một listener cụ thể được cập nhật. Các cấu hình sau có thể được cập nhật trong một request alter duy nhất ở cấp từng broker:

- `ssl.truststore.type`
- `ssl.truststore.location`
- `ssl.truststore.password`

Nếu listener đó là inter-broker listener, việc cập nhật chỉ được cho phép khi keystore hiện có của listener đó được tin cậy bởi truststore mới. Với các listener khác, broker không kiểm tra độ tin cậy trước khi cập nhật. Việc xoá khỏi truststore mới các chứng chỉ CA dùng để ký chứng chỉ client có thể gây lỗi xác thực client.

### Cập nhật cấu hình topic mặc định

Các tuỳ chọn cấu hình topic mặc định mà broker sử dụng có thể được cập nhật mà không cần khởi động lại broker. Các cấu hình này được áp dụng cho những topic không có cấu hình ghi đè ở cấp topic cho cấu hình tương ứng. Một hoặc nhiều cấu hình sau có thể được ghi đè ở cấp mặc định của cluster, dùng chung cho mọi broker.

- `log.segment.bytes`
- `log.roll.ms`
- `log.roll.hours`
- `log.roll.jitter.ms`
- `log.roll.jitter.hours`
- `log.index.size.max.bytes`
- `log.flush.interval.messages`
- `log.flush.interval.ms`
- `log.retention.bytes`
- `log.retention.ms`
- `log.retention.minutes`
- `log.retention.hours`
- `log.index.interval.bytes`
- `log.cleaner.delete.retention.ms`
- `log.cleaner.min.compaction.lag.ms`
- `log.cleaner.max.compaction.lag.ms`
- `log.cleaner.min.cleanable.ratio`
- `log.cleanup.policy`
- `log.segment.delete.delay.ms`
- `unclean.leader.election.enable`
- `min.insync.replicas`
- `max.message.bytes`
- `compression.type`
- `log.preallocate`
- `log.message.timestamp.type`

### Cập nhật cấu hình Log Cleaner

Các cấu hình log cleaner có thể được cập nhật động ở cấp mặc định của cluster, dùng chung cho mọi broker. Thay đổi có hiệu lực ở lượt dọn log (log cleaning) tiếp theo. Có thể cập nhật một hoặc nhiều cấu hình sau:

- `log.cleaner.threads`
- `log.cleaner.io.max.bytes.per.second`
- `log.cleaner.dedupe.buffer.size`
- `log.cleaner.io.buffer.size`
- `log.cleaner.io.buffer.load.factor`
- `log.cleaner.backoff.ms`

### Cập nhật cấu hình Thread

Kích thước của các thread pool mà broker sử dụng có thể được cập nhật động ở cấp mặc định của cluster, dùng chung cho mọi broker. Việc cập nhật bị giới hạn trong khoảng từ `currentSize / 2` đến `currentSize * 2` để đảm bảo thay đổi cấu hình được xử lý êm (gracefully).

- `num.network.threads`
- `num.io.threads`
- `num.replica.fetchers`
- `num.recovery.threads.per.data.dir`
- `log.cleaner.threads`
- `background.threads`
- `remote.log.reader.threads`
- `remote.log.manager.copier.thread.pool.size`
- `remote.log.manager.expiration.thread.pool.size`
- `remote.log.manager.follower.thread.pool.size`

### Cập nhật cấu hình ConnectionQuota

Số kết nối tối đa mà broker cho phép từ một IP/host có thể được cập nhật động ở cấp mặc định của cluster, dùng chung cho mọi broker. Thay đổi sẽ áp dụng cho các kết nối mới được tạo, và số kết nối hiện có sẽ được tính vào giới hạn mới.

- `max.connections.per.ip`
- `max.connections.per.ip.overrides`

### Thêm và bớt Listener

Listener có thể được thêm hoặc bớt động. Khi thêm một listener mới, các cấu hình bảo mật của listener phải được cung cấp dưới dạng cấu hình listener với tiền tố `listener.name.{listenerName}.`. Nếu listener mới dùng SASL, cấu hình JAAS của listener phải được cung cấp qua thuộc tính cấu hình JAAS `sasl.jaas.config`, kèm tiền tố listener và mechanism. Xem phần cấu hình JAAS cho Kafka broker để biết chi tiết.

Ở Kafka phiên bản 1.1.x, listener dùng làm inter-broker listener không thể được cập nhật động. Để chuyển inter-broker listener sang một listener mới, có thể thêm listener mới trên tất cả broker mà không cần khởi động lại broker. Sau đó cần một lần rolling restart để cập nhật `inter.broker.listener.name`.

Ngoài toàn bộ cấu hình bảo mật của listener mới, các cấu hình sau có thể được cập nhật động ở cấp từng broker:

- `listeners`
- `advertised.listeners`
- `listener.security.protocol.map`

Inter-broker listener phải được cấu hình bằng cấu hình broker tĩnh `inter.broker.listener.name` hoặc `security.inter.broker.protocol`.

---

Trang trước: [Internal API Checker](<../02 - API/02-internal-api-checker.md>) · Trang tiếp theo: [Cấu hình Topic](02-topic-configs.md)

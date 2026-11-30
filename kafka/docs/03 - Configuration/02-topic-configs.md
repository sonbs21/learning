# Cấu hình Topic (Topic Configs)

> Tài liệu tham khảo cấu hình Kafka topic.
>
> Nguồn: <https://kafka.apache.org/44/configuration/topic-configs/> (Apache Kafka 4.4, Apache License 2.0)

Các cấu hình liên quan đến topic có cả giá trị mặc định ở server lẫn giá trị ghi đè (override) tuỳ chọn cho từng topic. Nếu không có cấu hình riêng cho topic, giá trị mặc định của server sẽ được dùng. Giá trị ghi đè có thể được đặt lúc tạo topic bằng cách truyền một hoặc nhiều tuỳ chọn `--config`. Ví dụ sau tạo một topic tên _my-topic_ với kích thước message tối đa và tần suất flush tuỳ chỉnh:

```bash
$ bin/kafka-topics.sh --bootstrap-server localhost:9092 --create --topic my-topic --partitions 1 \
  --replication-factor 1 --config max.message.bytes=64000 --config flush.messages=1
```

Giá trị ghi đè cũng có thể được thay đổi hoặc đặt sau này bằng lệnh alter configs. Ví dụ sau cập nhật kích thước message tối đa cho _my-topic_:

```bash
$ bin/kafka-configs.sh --bootstrap-server localhost:9092 --entity-type topics --entity-name my-topic \
  --alter --add-config max.message.bytes=128000
```

Để kiểm tra các giá trị ghi đè đã đặt trên topic:

```bash
$ bin/kafka-configs.sh --bootstrap-server localhost:9092 --entity-type topics --entity-name my-topic --describe
```

Để xoá một giá trị ghi đè:

```bash
$ bin/kafka-configs.sh --bootstrap-server localhost:9092 --entity-type topics --entity-name my-topic \
  --alter --delete-config max.message.bytes
```

Dưới đây là các cấu hình topic. Cấu hình mặc định của server cho mỗi thuộc tính được ghi ở dòng **Thuộc tính mặc định của server** (Server Default Property). Một giá trị mặc định của server chỉ áp dụng cho topic nếu topic đó không có giá trị ghi đè tường minh.

> **Ghi chú của người dịch:** Bảng dưới được chuyển từ bảng sinh tự động <https://kafka.apache.org/44/generated/topic_config.html>. Tên cấu hình và giá trị giữ nguyên; giá trị `null` ở dòng "Thuộc tính mặc định của server" nghĩa là không có cấu hình tương ứng ở cấp server. Mọi cấu hình topic đều có mức quan trọng (Importance) là `medium`.

## Danh sách cấu hình topic

### `cleanup.policy`

Cấu hình này chỉ định chính sách lưu giữ (retention policy) dùng cho các log segment. Chính sách "delete" (mặc định) sẽ loại bỏ các segment cũ khi chúng đạt giới hạn thời gian hoặc kích thước lưu giữ. Chính sách "compact" sẽ bật [log compaction](https://kafka.apache.org/documentation/#compaction), giữ lại giá trị mới nhất cho mỗi key. Cũng có thể chỉ định cả hai chính sách trong một danh sách phân tách bằng dấu phẩy (ví dụ "delete,compact"). Khi đó, segment cũ sẽ bị loại bỏ theo cấu hình thời gian và kích thước lưu giữ, còn các segment được giữ lại sẽ được compact. Danh sách rỗng nghĩa là lưu giữ vô hạn — không chính sách dọn dẹp nào được áp dụng và các log segment được giữ mãi mãi. Lưu ý rằng khi bật remote storage, các giới hạn lưu giữ local (log.local.retention.ms và log.local.retention.bytes) vẫn được áp dụng cho các segment local.

| | |
|---|---|
| Kiểu | `list` |
| Mặc định | `delete` |
| Giá trị hợp lệ | `[compact, delete]` |
| Thuộc tính mặc định của server | `log.cleanup.policy` |
| Mức quan trọng | `medium` |

### `compression.gzip.level`

Mức nén dùng khi compression.type được đặt là `gzip`.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `-1` |
| Giá trị hợp lệ | `[1,...,9] or -1` |
| Thuộc tính mặc định của server | `compression.gzip.level` |
| Mức quan trọng | `medium` |

### `compression.lz4.level`

Mức nén dùng khi compression.type được đặt là `lz4`.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `9` |
| Giá trị hợp lệ | `[1,...,17]` |
| Thuộc tính mặc định của server | `compression.lz4.level` |
| Mức quan trọng | `medium` |

### `compression.type`

Chỉ định kiểu nén cuối cùng cho một topic. Cấu hình này chấp nhận các codec nén chuẩn ('gzip', 'snappy', 'lz4', 'zstd'). Ngoài ra nó còn chấp nhận 'uncompressed', tương đương với không nén; và 'producer', nghĩa là giữ nguyên codec nén gốc do producer đặt.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `producer` |
| Giá trị hợp lệ | `[uncompressed, zstd, lz4, snappy, gzip, producer]` |
| Thuộc tính mặc định của server | `compression.type` |
| Mức quan trọng | `medium` |

### `compression.zstd.level`

Mức nén dùng khi compression.type được đặt là `zstd`.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `3` |
| Giá trị hợp lệ | `[-131072,...,22]` |
| Thuộc tính mặc định của server | `compression.zstd.level` |
| Mức quan trọng | `medium` |

### `delete.retention.ms`

Khoảng thời gian giữ lại các dấu xoá (delete tombstone marker) đối với các topic [được log compaction](https://kafka.apache.org/documentation/#compaction). Thiết lập này cũng giới hạn thời gian mà một consumer bắt đầu đọc từ offset 0 phải hoàn tất việc đọc, để đảm bảo nhận được một snapshot hợp lệ của trạng thái cuối cùng (nếu không, các delete tombstone có thể bị dọn trước khi consumer quét xong).

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `86400000 (1 day)` |
| Giá trị hợp lệ | `[0,...]` |
| Thuộc tính mặc định của server | `log.cleaner.delete.retention.ms` |
| Mức quan trọng | `medium` |

### `errors.deadletterqueue.group.enable`

Cho phép topic này được dùng làm dead-letter queue (DLQ) cho các share group. Khi đặt là `true`, share group có thể ghi các record không giao được vào topic này. Khi đặt là `false` (mặc định), mọi nỗ lực dùng topic này làm DLQ sẽ bị từ chối.

| | |
|---|---|
| Kiểu | `boolean` |
| Mặc định | `false` |
| Giá trị hợp lệ | |
| Thuộc tính mặc định của server | `null` |
| Mức quan trọng | `medium` |

### `file.delete.delay.ms`

Thời gian chờ trước khi xoá một file khỏi hệ thống file.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `60000 (1 minute)` |
| Giá trị hợp lệ | `[0,...]` |
| Thuộc tính mặc định của server | `log.segment.delete.delay.ms` |
| Mức quan trọng | `medium` |

### `flush.messages`

Thiết lập này cho phép chỉ định khoảng (tính theo số message) mà tại đó Kafka sẽ ép fsync dữ liệu đã ghi vào log. Ví dụ, nếu đặt là 1, Kafka sẽ fsync sau mỗi message; nếu là 5, Kafka sẽ fsync sau mỗi năm message. Nói chung, chúng tôi khuyên bạn không nên đặt cấu hình này, mà hãy dùng replication để đảm bảo độ bền và để khả năng flush nền của hệ điều hành làm việc, vì cách đó hiệu quả hơn. Thiết lập này có thể được ghi đè theo từng topic (xem [phần cấu hình theo topic](https://kafka.apache.org/documentation/#topicconfigs)).

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `9223372036854775807` |
| Giá trị hợp lệ | `[1,...]` |
| Thuộc tính mặc định của server | `log.flush.interval.messages` |
| Mức quan trọng | `medium` |

### `flush.ms`

Thiết lập này cho phép chỉ định khoảng thời gian mà tại đó Kafka sẽ ép fsync dữ liệu đã ghi vào log. Ví dụ, nếu đặt là 1000, Kafka sẽ fsync sau khi 1000 ms trôi qua. Lưu ý rằng thiết lập này phụ thuộc vào cấu hình cấp broker `log.flush.scheduler.interval.ms`, cấu hình điều khiển tần suất kiểm tra flush. Nói chung, chúng tôi khuyên bạn không nên đặt cấu hình này, mà hãy dùng replication để đảm bảo độ bền và để khả năng flush nền của hệ điều hành làm việc, vì cách đó hiệu quả hơn.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `9223372036854775807` |
| Giá trị hợp lệ | `[0,...]` |
| Thuộc tính mặc định của server | `log.flush.interval.ms` |
| Mức quan trọng | `medium` |

### `follower.replication.throttled.replicas`

Danh sách các replica mà việc replication log cần bị giới hạn tốc độ (throttle) ở phía follower. Danh sách mô tả một tập replica theo dạng [PartitionId]:[BrokerId],[PartitionId]:[BrokerId]:..., hoặc có thể dùng ký tự đại diện '*' để throttle mọi replica của topic này.

| | |
|---|---|
| Kiểu | `list` |
| Mặc định | `""` |
| Giá trị hợp lệ | `[partitionId]:[brokerId],[partitionId]:[brokerId],...` |
| Thuộc tính mặc định của server | `null` |
| Mức quan trọng | `medium` |

### `index.interval.bytes`

Thiết lập này điều khiển tần suất Kafka thêm mục vào offset index và, có điều kiện, vào time index. Giá trị mặc định đảm bảo cứ khoảng mỗi 4096 byte thì một message được đánh index. Đánh index dày hơn cho phép việc đọc nhảy tới gần vị trí chính xác trong log hơn, nhưng làm file index lớn hơn. Có lẽ bạn không cần thay đổi giá trị này. Lưu ý: time index chỉ được thêm khi timestamp lớn hơn timestamp đã đánh index gần nhất.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `4096 (4 kibibytes)` |
| Giá trị hợp lệ | `[0,...]` |
| Thuộc tính mặc định của server | `log.index.interval.bytes` |
| Mức quan trọng | `medium` |

### `leader.replication.throttled.replicas`

Danh sách các replica mà việc replication log cần bị giới hạn tốc độ (throttle) ở phía leader. Danh sách mô tả một tập replica theo dạng [PartitionId]:[BrokerId],[PartitionId]:[BrokerId]:..., hoặc có thể dùng ký tự đại diện '*' để throttle mọi replica của topic này.

| | |
|---|---|
| Kiểu | `list` |
| Mặc định | `""` |
| Giá trị hợp lệ | `[partitionId]:[brokerId],[partitionId]:[brokerId],...` |
| Thuộc tính mặc định của server | `null` |
| Mức quan trọng | `medium` |

### `local.retention.bytes`

Kích thước tối đa mà các log segment local của một partition được phép tăng tới trước khi các segment cũ bị xoá. Giá trị mặc định là -2, nghĩa là dùng giá trị của `retention.bytes`. Giá trị hiệu lực luôn phải nhỏ hơn hoặc bằng giá trị `retention.bytes`.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `-2` |
| Giá trị hợp lệ | `[-2,...]` |
| Thuộc tính mặc định của server | `log.local.retention.bytes` |
| Mức quan trọng | `medium` |

### `local.retention.ms`

Số mili giây giữ log segment local trước khi nó bị xoá. Giá trị mặc định là -2, nghĩa là dùng giá trị của `retention.ms`. Giá trị hiệu lực luôn phải nhỏ hơn hoặc bằng giá trị `retention.ms`.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `-2` |
| Giá trị hợp lệ | `[-2,...]` |
| Thuộc tính mặc định của server | `log.local.retention.ms` |
| Mức quan trọng | `medium` |

### `max.compaction.lag.ms`

Thời gian tối đa mà một message vẫn chưa đủ điều kiện để compaction trong log. Chỉ áp dụng cho các log đang được compact. Vì segment đang hoạt động (active segment) không bao giờ được compact, nên với topic compacted, giá trị này cũng chi phối việc roll active segment: ngưỡng roll theo thời gian thực tế là giá trị nhỏ hơn giữa `segment.ms` và `max.compaction.lag.ms`. Việc roll active segment đưa các record ra khỏi active segment; sau đó `max.compaction.lag.ms` làm chúng đủ điều kiện compaction ngay cả khi chưa đạt `min.cleanable.dirty.ratio`. Xem [log compaction](https://kafka.apache.org/documentation/#compaction).

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `9223372036854775807` |
| Giá trị hợp lệ | `[1,...]` |
| Thuộc tính mặc định của server | `log.cleaner.max.compaction.lag.ms` |
| Mức quan trọng | `medium` |

### `max.decompressed.message.bytes`

Kích thước tối đa (tính bằng byte) sau khi giải nén của một record mà broker chấp nhận; record lớn hơn sẽ bị từ chối với `InvalidRecordException`. Giới hạn này được áp dụng ở những nơi broker giải nén record: kiểm tra (validation) khi produce các batch nén, log compaction, và tra cứu offset theo timestamp hoặc max timestamp trên log local hoặc remote storage. Khác với `max.message.bytes` (giới hạn batch nén khi truyền qua mạng), cấu hình này giới hạn kích thước sau giải nén của từng record. Hạ giá trị này xuống thấp hơn kích thước các record đã lưu sẽ khiến compaction và việc tra cứu offset theo timestamp của các partition bị ảnh hưởng thất bại cho đến khi nâng giá trị lên lại. Giá trị mặc định không đặt giới hạn nào ngoài record lớn nhất mà broker vốn có thể cấp phát; hãy đặt giá trị nhỏ hơn để áp giới hạn cho từng record.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `2147483639` |
| Giá trị hợp lệ | `[1,...,2147483639]` |
| Thuộc tính mặc định của server | `max.decompressed.message.bytes` |
| Mức quan trọng | `medium` |

### `max.message.bytes`

Kích thước record batch lớn nhất mà Kafka cho phép (tính sau khi nén, nếu có bật nén).

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `1048588` |
| Giá trị hợp lệ | `[0,...]` |
| Thuộc tính mặc định của server | `message.max.bytes` |
| Mức quan trọng | `medium` |

### `message.timestamp.after.max.ms`

Cấu hình này đặt độ chênh lệch cho phép giữa timestamp của message và timestamp của broker. Timestamp của message có thể muộn hơn hoặc bằng timestamp của broker, với độ chênh lệch tối đa do giá trị cấu hình này quyết định. Nếu message.timestamp.type=CreateTime, message sẽ bị từ chối khi độ chênh lệch timestamp vượt quá ngưỡng này. Cấu hình này bị bỏ qua nếu message.timestamp.type=LogAppendTime.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `3600000 (1 hour)` |
| Giá trị hợp lệ | `[0,...]` |
| Thuộc tính mặc định của server | `log.message.timestamp.after.max.ms` |
| Mức quan trọng | `medium` |

### `message.timestamp.before.max.ms`

Cấu hình này đặt độ chênh lệch cho phép giữa timestamp của broker và timestamp của message. Timestamp của message có thể sớm hơn hoặc bằng timestamp của broker, với độ chênh lệch tối đa do giá trị cấu hình này quyết định. Nếu message.timestamp.type=CreateTime, message sẽ bị từ chối khi độ chênh lệch timestamp vượt quá ngưỡng này. Cấu hình này bị bỏ qua nếu message.timestamp.type=LogAppendTime.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `9223372036854775807` |
| Giá trị hợp lệ | `[0,...]` |
| Thuộc tính mặc định của server | `log.message.timestamp.before.max.ms` |
| Mức quan trọng | `medium` |

### `message.timestamp.type`

Xác định timestamp trong message là thời điểm tạo message (create time) hay thời điểm ghi vào log (log append time).

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `CreateTime` |
| Giá trị hợp lệ | `[CreateTime, LogAppendTime]` |
| Thuộc tính mặc định của server | `log.message.timestamp.type` |
| Mức quan trọng | `medium` |

### `min.cleanable.dirty.ratio`

Cấu hình này điều khiển tần suất log compactor cố gắng dọn log (giả sử [log compaction](https://kafka.apache.org/documentation/#compaction) đang bật). Mặc định, Kafka sẽ tránh dọn một log mà hơn 50% log đó đã được compact. Tỷ lệ này giới hạn không gian tối đa bị lãng phí trong log do bản trùng lặp (ở mức 50%, tối đa 50% log có thể là bản trùng). Tỷ lệ cao hơn nghĩa là ít lần dọn hơn và mỗi lần hiệu quả hơn, nhưng lãng phí nhiều không gian hơn trong log. Nếu cấu hình max.compaction.lag.ms hoặc min.compaction.lag.ms cũng được chỉ định, log compactor sẽ coi log là đủ điều kiện compaction ngay khi một trong hai điều sau xảy ra: (i) đã đạt ngưỡng dirty ratio và log đã có record "bẩn" (chưa compact) trong ít nhất khoảng thời gian min.compaction.lag.ms, hoặc (ii) log đã có record bẩn (chưa compact) trong tối đa khoảng thời gian max.compaction.lag.ms.

| | |
|---|---|
| Kiểu | `double` |
| Mặc định | `0.5` |
| Giá trị hợp lệ | `[0,...,1]` |
| Thuộc tính mặc định của server | `log.cleaner.min.cleanable.ratio` |
| Mức quan trọng | `medium` |

### `min.compaction.lag.ms`

Thời gian tối thiểu mà một message được giữ nguyên chưa compact trong log. Chỉ áp dụng cho các log đang được compact.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `0` |
| Giá trị hợp lệ | `[0,...]` |
| Thuộc tính mặc định của server | `log.cleaner.min.compaction.lag.ms` |
| Mức quan trọng | `medium` |

### `min.insync.replicas`

Chỉ định số lượng tối thiểu các replica đồng bộ (in-sync replica, tính cả leader) cần có để một lần ghi thành công khi producer đặt `acks` là "all" (hoặc "-1"). Trong trường hợp `acks=all`, mọi in-sync replica đều phải xác nhận (acknowledge) lần ghi thì nó mới được coi là thành công. Ví dụ, nếu một topic có `replication.factor` là 3 và tập ISR gồm cả ba replica, thì cả ba replica phải xác nhận một lần ghi `acks=all` để nó thành công, kể cả khi `min.insync.replicas` nhỏ hơn 3. Nếu `acks=all` và tập ISR hiện tại có ít thành viên hơn `min.insync.replicas`, producer sẽ ném exception (`NotEnoughReplicas` hoặc `NotEnoughReplicasAfterAppend`). Bất kể thiết lập `acks` là gì, message sẽ không hiển thị với consumer cho đến khi được replicate tới mọi in-sync replica và điều kiện `min.insync.replicas` được thoả mãn. Khi dùng kết hợp, `min.insync.replicas` và `acks` cho phép bạn áp đặt các đảm bảo độ bền mạnh hơn. Một kịch bản điển hình là tạo topic với replication factor bằng 3, đặt `min.insync.replicas` là 2, và produce với `acks` là "all". Điều này đảm bảo đa số replica phải lưu một lần ghi trước khi producer coi nó là thành công và trước khi consumer nhìn thấy nó. Lưu ý rằng khi tính năng Eligible Leader Replicas (ELR) được bật, ngữ nghĩa của cấu hình này thay đổi. Vui lòng xem [phần ELR](https://kafka.apache.org/documentation/#eligible_leader_replicas) để biết thêm.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `1` |
| Giá trị hợp lệ | `[1,...]` |
| Thuộc tính mặc định của server | `min.insync.replicas` |
| Mức quan trọng | `medium` |

### `preallocate`

Đặt là true nếu muốn cấp phát trước (preallocate) file trên đĩa khi tạo log segment mới.

| | |
|---|---|
| Kiểu | `boolean` |
| Mặc định | `false` |
| Giá trị hợp lệ | |
| Thuộc tính mặc định của server | `log.preallocate` |
| Mức quan trọng | `medium` |

### `remote.copy.lag.bytes`

Điều khiển một trong hai điều kiện kiểm tra (thời gian và kích thước) để xác định segment có đủ điều kiện upload lên remote storage hay không. Một segment không còn active sẽ đủ điều kiện upload khi điều kiện theo kích thước này hoặc điều kiện `remote.copy.lag.ms` được thoả mãn. Khi đặt là 0, việc upload đủ điều kiện ngay lập tức bất kể các điều kiện về độ trễ. Khi đặt là giá trị dương (byte), segment đủ điều kiện theo kích thước khi lượng dữ liệu log local mới hơn nằm sau segment đó đạt giá trị này. Khi đặt là -1, giá trị được suy ra từ kích thước lưu giữ local hiệu lực (`local.retention.bytes`). Nếu kích thước lưu giữ local hiệu lực là không giới hạn (-1), điều kiện theo kích thước này không được áp dụng. Giá trị dương không nên vượt quá kích thước lưu giữ local hiệu lực, trừ khi lưu giữ local là không giới hạn (-1).

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `-1` |
| Giá trị hợp lệ | `[-1,...]` |
| Thuộc tính mặc định của server | `log.remote.copy.lag.bytes` |
| Mức quan trọng | `medium` |

### `remote.copy.lag.ms`

Điều khiển một trong hai điều kiện kiểm tra (thời gian và kích thước) để xác định segment có đủ điều kiện upload lên remote storage hay không. Một segment không còn active sẽ đủ điều kiện upload khi điều kiện theo thời gian này hoặc điều kiện `remote.copy.lag.bytes` được thoả mãn. Khi đặt là 0, việc upload đủ điều kiện ngay lập tức bất kể các điều kiện về độ trễ. Khi đặt là giá trị dương (ms), segment đủ điều kiện theo thời gian khi thời gian trôi qua kể từ record mới nhất của nó đạt giá trị này. Khi đặt là -1, giá trị được suy ra từ thời gian lưu giữ local hiệu lực (`local.retention.ms`). Nếu thời gian lưu giữ local hiệu lực là không giới hạn (-1), điều kiện theo thời gian này không được áp dụng. Giá trị dương không nên vượt quá thời gian lưu giữ local hiệu lực, trừ khi lưu giữ local là không giới hạn (-1).

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `0` |
| Giá trị hợp lệ | `[-1,...]` |
| Thuộc tính mặc định của server | `log.remote.copy.lag.ms` |
| Mức quan trọng | `medium` |

### `remote.log.copy.disable`

Xác định dữ liệu đã tier (tiered data) của một topic có trở thành chỉ đọc hay không, và không upload thêm dữ liệu nào cho topic nữa. Khi cấu hình này được đặt là true, cấu hình lưu giữ local (tức local.retention.ms/bytes) không còn ý nghĩa, và mọi việc hết hạn dữ liệu sẽ theo cấu hình lưu giữ cấp topic (tức retention.ms/bytes).

| | |
|---|---|
| Kiểu | `boolean` |
| Mặc định | `false` |
| Giá trị hợp lệ | |
| Thuộc tính mặc định của server | `null` |
| Mức quan trọng | `medium` |

### `remote.log.delete.on.disable`

Xác định dữ liệu đã tier của một topic có bị xoá sau khi tiered storage bị tắt trên topic đó hay không. Nên bật cấu hình này khi chuyển `remote.storage.enable` từ true sang false.

| | |
|---|---|
| Kiểu | `boolean` |
| Mặc định | `false` |
| Giá trị hợp lệ | |
| Thuộc tính mặc định của server | `null` |
| Mức quan trọng | `medium` |

### `remote.storage.enable`

Để bật tiered storage cho một topic, đặt cấu hình này là true. Để tắt tiered storage cho một topic đang bật, đặt cấu hình này là false. Khi tắt, bạn cũng phải đặt `remote.log.delete.on.disable` là true.

| | |
|---|---|
| Kiểu | `boolean` |
| Mặc định | `false` |
| Giá trị hợp lệ | |
| Thuộc tính mặc định của server | `null` |
| Mức quan trọng | `medium` |

### `retention.bytes`

Cấu hình này điều khiển kích thước tối đa mà một partition (gồm các log segment) có thể tăng tới trước khi Kafka loại bỏ các log segment cũ để giải phóng không gian, nếu đang dùng chính sách lưu giữ "delete". Mặc định không có giới hạn kích thước, chỉ có giới hạn thời gian. Vì giới hạn này áp dụng ở cấp partition, hãy nhân nó với số partition để tính lượng lưu giữ theo byte của cả topic. Ngoài ra, cấu hình retention.bytes hoạt động độc lập với các cấu hình "segment.ms" và "segment.bytes". Hơn nữa, nó sẽ kích hoạt việc roll segment mới nếu retention.bytes được đặt là 0.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `-1` |
| Giá trị hợp lệ | |
| Thuộc tính mặc định của server | `log.retention.bytes` |
| Mức quan trọng | `medium` |

### `retention.ms`

Cấu hình này điều khiển thời gian tối đa Kafka giữ một log trước khi loại bỏ các log segment cũ để giải phóng không gian, nếu đang dùng chính sách lưu giữ "delete". Giá trị này thể hiện một SLA về việc consumer phải đọc dữ liệu của mình sớm đến mức nào. Nếu đặt là -1, không áp dụng giới hạn thời gian. Ngoài ra, cấu hình retention.ms hoạt động độc lập với các cấu hình "segment.ms" và "segment.bytes". Hơn nữa, nó sẽ kích hoạt việc roll segment mới nếu điều kiện retention.ms được thoả mãn.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `604800000 (7 days)` |
| Giá trị hợp lệ | `[-1,...]` |
| Thuộc tính mặc định của server | `log.retention.ms` |
| Mức quan trọng | `medium` |

### `segment.bytes`

Cấu hình này điều khiển kích thước file segment của log. Việc lưu giữ và dọn dẹp luôn được thực hiện theo từng file, nên kích thước segment lớn hơn nghĩa là ít file hơn nhưng kiểm soát việc lưu giữ kém chi tiết hơn. Active segment sẽ được roll khi đạt kích thước này.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `1073741824 (1 gibibyte)` |
| Giá trị hợp lệ | `[1048576,...]` |
| Thuộc tính mặc định của server | `log.segment.bytes` |
| Mức quan trọng | `medium` |

### `segment.index.bytes`

Cấu hình này điều khiển kích thước của index ánh xạ offset sang vị trí trong file. Kafka cấp phát trước file index này và chỉ thu nhỏ nó sau khi log được roll. Thông thường bạn không cần thay đổi thiết lập này.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `10485760 (10 mebibytes)` |
| Giá trị hợp lệ | `[4,...]` |
| Thuộc tính mặc định của server | `log.index.size.max.bytes` |
| Mức quan trọng | `medium` |

### `segment.jitter.ms`

Độ lệch ngẫu nhiên (jitter) tối đa được trừ vào thời điểm roll segment đã lên lịch, để tránh hiện tượng nhiều segment cùng roll một lúc (thundering herd).

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `0` |
| Giá trị hợp lệ | `[0,...]` |
| Thuộc tính mặc định của server | `log.roll.jitter.ms` |
| Mức quan trọng | `medium` |

### `segment.ms`

Cấu hình này điều khiển khoảng thời gian mà sau đó Kafka sẽ ép roll log ngay cả khi file segment chưa đầy, để đảm bảo cơ chế lưu giữ có thể xoá hoặc compact dữ liệu cũ. Nó ép roll active segment theo thời gian, ngay cả khi active segment chưa đạt `segment.bytes`. Với topic compacted, `max.compaction.lag.ms` có thể kích hoạt roll active segment sớm hơn: ngưỡng roll theo thời gian thực tế là giá trị nhỏ hơn giữa `segment.ms` và `max.compaction.lag.ms`.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `604800000 (7 days)` |
| Giá trị hợp lệ | `[1,...]` |
| Thuộc tính mặc định của server | `log.roll.ms` |
| Mức quan trọng | `medium` |

### `unclean.leader.election.enable`

Cho biết có cho phép các replica không nằm trong tập ISR được bầu làm leader như phương án cuối cùng hay không, dù làm vậy có thể gây mất dữ liệu. Lưu ý: Ở chế độ KRaft, khi bật cấu hình này một cách động, cần chờ thread unclean leader election định kỳ kích hoạt việc bầu chọn (mặc định là 5 phút). Hãy chạy `kafka-leader-election.sh` với tuỳ chọn `unclean` để kích hoạt unclean leader election ngay lập tức nếu cần.

| | |
|---|---|
| Kiểu | `boolean` |
| Mặc định | `false` |
| Giá trị hợp lệ | |
| Thuộc tính mặc định của server | `unclean.leader.election.enable` |
| Mức quan trọng | `medium` |

---

Trang trước: [Cấu hình Broker](01-broker-configs.md) · Trang tiếp theo: [Cấu hình Group](03-group-configs.md)

# Cấu hình Group (Group Configs)

> Tài liệu tham khảo cấu hình group của Kafka cho consumer group, share group và streams group.
>
> Nguồn: <https://kafka.apache.org/44/configuration/group-configs/> (Apache Kafka 4.4, Apache License 2.0)

Dưới đây là các cấu hình group.

> **Ghi chú của người dịch:** Bảng dưới được chuyển từ bảng sinh tự động <https://kafka.apache.org/44/generated/group_config.html>. Tên cấu hình và giá trị giữ nguyên. Tiền tố của tên cấu hình cho biết loại group áp dụng: `consumer.*` cho consumer group, `share.*` và `errors.deadletterqueue.*` cho share group, `streams.*` cho streams group.

## Danh sách cấu hình group

### `consumer.assignment.interval.ms`

Khoảng thời gian giữa các lần cập nhật phân công (assignment) của một consumer group.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `1000 (1 second)` |
| Giá trị hợp lệ | `[0,...]` |
| Mức quan trọng | `medium` |

### `consumer.heartbeat.interval.ms`

Khoảng thời gian heartbeat được cấp cho các thành viên của một consumer group.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `5000 (5 seconds)` |
| Giá trị hợp lệ | `[1,...]` |
| Mức quan trọng | `medium` |

### `consumer.session.timeout.ms`

Thời gian timeout để phát hiện client bị lỗi khi dùng giao thức consumer group.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `45000 (45 seconds)` |
| Giá trị hợp lệ | `[1,...]` |
| Mức quan trọng | `medium` |

### `errors.deadletterqueue.copy.record.enable`

Khi ghi vào topic dead-letter queue, quyết định có sao chép record gốc vào topic DLQ hay chỉ ghi một record chứa các header thông tin ngữ cảnh.

| | |
|---|---|
| Kiểu | `boolean` |
| Mặc định | `false` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `errors.deadletterqueue.topic.name`

Tên topic dùng làm topic dead-letter queue (DLQ) cho share group này. Nếu để trống (mặc định), group không có topic DLQ.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `""` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `share.assignment.interval.ms`

Khoảng thời gian giữa các lần cập nhật phân công (assignment) của một share group.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `1000 (1 second)` |
| Giá trị hợp lệ | `[0,...]` |
| Mức quan trọng | `medium` |

### `share.auto.offset.reset`

Chiến lược khởi tạo offset bắt đầu của share-partition.

- earliest: tự động đặt lại offset về offset sớm nhất
- latest: tự động đặt lại offset về offset mới nhất
- by_duration:&lt;duration&gt;: tự động đặt lại offset về thời điểm cách timestamp hiện tại một khoảng duration đã cấu hình. &lt;duration&gt; phải được chỉ định theo định dạng ISO8601 (PnDTnHnMn.nS). Không cho phép duration âm.
- giá trị khác: ném exception cho share consumer.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `latest` |
| Giá trị hợp lệ | `[latest, earliest, by_duration:PnDTnHnMn.nS]` |
| Mức quan trọng | `medium` |

### `share.delivery.count.limit`

Số lần giao (delivery attempt) tối đa đối với một record được giao cho share group.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `5` |
| Giá trị hợp lệ | `[2,...]` |
| Mức quan trọng | `medium` |

### `share.heartbeat.interval.ms`

Khoảng thời gian heartbeat được cấp cho các thành viên của một share group.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `5000 (5 seconds)` |
| Giá trị hợp lệ | `[1,...]` |
| Mức quan trọng | `medium` |

### `share.isolation.level`

Điều khiển cách đọc các record được ghi theo transaction. Nếu đặt là "read_committed", share group chỉ giao các record transaction đã được commit. Nếu đặt là "read_uncommitted", share group sẽ trả về mọi message, kể cả message transaction đã bị huỷ (abort). Record không thuộc transaction luôn được trả về ở cả hai chế độ.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `read_uncommitted` |
| Giá trị hợp lệ | `[read_committed, read_uncommitted]` |
| Mức quan trọng | `medium` |

### `share.partition.max.record.locks`

Giới hạn số khoá record (record lock) của share group trên mỗi share-partition.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `2000` |
| Giá trị hợp lệ | `[100,...]` |
| Mức quan trọng | `medium` |

### `share.record.lock.duration.ms`

Thời gian khoá khi nhận (acquire) record, tính bằng mili giây, đối với share group.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `30000 (30 seconds)` |
| Giá trị hợp lệ | `[1000,...]` |
| Mức quan trọng | `medium` |

### `share.renew.acknowledge.enable`

Có bật kiểu xác nhận renew (gia hạn) cho share group hay không.

| | |
|---|---|
| Kiểu | `boolean` |
| Mặc định | `true` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `share.session.timeout.ms`

Thời gian timeout để phát hiện client bị lỗi khi dùng giao thức share group.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `45000 (45 seconds)` |
| Giá trị hợp lệ | `[1,...]` |
| Mức quan trọng | `medium` |

### `streams.assignment.interval.ms`

Khoảng thời gian giữa các lần cập nhật phân công (assignment) của một streams group.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `1000 (1 second)` |
| Giá trị hợp lệ | `[0,...]` |
| Mức quan trọng | `medium` |

### `streams.assignor.name`

Task assignor dùng cho streams group này, được chọn theo tên ngắn trong số các assignor đã đăng ký qua cấu hình broker group.streams.assignors. Khi không đặt, group mặc định dùng assignor đầu tiên được cấu hình trong thiết lập group.streams.assignors của broker. Việc đổi assignor không kích hoạt rebalance cho group; assignor mới có hiệu lực ở lần rebalance tiếp theo.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `streams.heartbeat.interval.ms`

Khoảng thời gian heartbeat được cấp cho các thành viên.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `5000 (5 seconds)` |
| Giá trị hợp lệ | `[1,...]` |
| Mức quan trọng | `medium` |

### `streams.initial.rebalance.delay.ms`

Khoảng thời gian group coordinator sẽ chờ thêm các streams client tham gia một group mới trước khi thực hiện lần rebalance đầu tiên. Độ trễ dài hơn có thể giúp giảm số lần rebalance.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `3000 (3 seconds)` |
| Giá trị hợp lệ | `[0,...]` |
| Mức quan trọng | `medium` |

### `streams.num.standby.replicas`

Số standby replica cho mỗi task.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `0` |
| Giá trị hợp lệ | `[0,...]` |
| Mức quan trọng | `medium` |

### `streams.session.timeout.ms`

Thời gian timeout để phát hiện client bị lỗi khi dùng giao thức streams group.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `45000 (45 seconds)` |
| Giá trị hợp lệ | `[1,...]` |
| Mức quan trọng | `medium` |

### `streams.rack.aware.assignment.tags`

Danh sách các key của client tag dùng để phân bổ standby replica giữa các instance Kafka Streams. Khi được cấu hình, và assignor phía broker đang dùng có hỗ trợ, hệ thống sẽ cố gắng hết mức (best-effort) phân bổ các standby task theo từng chiều client tag.

| | |
|---|---|
| Kiểu | `list` |
| Mặc định | `""` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

---

Trang trước: [Cấu hình Topic](02-topic-configs.md) · Trang tiếp theo: [Cấu hình Producer](04-producer-configs.md)

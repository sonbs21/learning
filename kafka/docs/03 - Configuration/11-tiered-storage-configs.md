# Cấu hình Tiered Storage (Tiered Storage Configs)

> Tài liệu tham khảo cấu hình tiered storage của Kafka.
>
> Nguồn: <https://kafka.apache.org/44/configuration/tiered-storage-configs/> (Apache Kafka 4.4, Apache License 2.0)

> **Ghi chú của người dịch:** Hai bảng dưới được chuyển từ các bảng sinh tự động [remote_log_manager_config.html](https://kafka.apache.org/44/generated/remote_log_manager_config.html) và [remote_log_metadata_manager_config.html](https://kafka.apache.org/44/generated/remote_log_metadata_manager_config.html), giữ nguyên thứ tự gốc. Tên cấu hình, giá trị và tên class giữ nguyên.

## Cấu hình Tiered Storage

Dưới đây là các cấu hình Tiered Storage.

### `log.local.retention.bytes`

Kích thước tối đa mà các log segment local của một partition được phép tăng tới trước khi chúng đủ điều kiện bị xoá. Giá trị mặc định là -2, nghĩa là dùng giá trị của `log.retention.bytes`. Giá trị hiệu lực luôn phải nhỏ hơn hoặc bằng giá trị `log.retention.bytes`.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `-2` |
| Giá trị hợp lệ | `[-2,...]` |
| Mức quan trọng | `medium` |

### `log.local.retention.ms`

Số mili giây giữ các log segment local trước khi chúng đủ điều kiện bị xoá. Giá trị mặc định là -2, nghĩa là dùng giá trị của `log.retention.ms`. Giá trị hiệu lực luôn phải nhỏ hơn hoặc bằng giá trị `log.retention.ms`.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `-2` |
| Giá trị hợp lệ | `[-2,...]` |
| Mức quan trọng | `medium` |

### `log.remote.copy.lag.bytes`

Điều khiển một trong hai điều kiện kiểm tra (thời gian và kích thước) để xác định segment có đủ điều kiện upload lên remote storage hay không. Một segment không còn active sẽ đủ điều kiện upload khi điều kiện theo kích thước này hoặc điều kiện `log.remote.copy.lag.ms` được thoả mãn. Khi đặt là 0, việc upload đủ điều kiện ngay lập tức bất kể các điều kiện về độ trễ. Khi đặt là giá trị dương (byte), segment đủ điều kiện theo kích thước khi lượng dữ liệu log local mới hơn nằm sau segment đó đạt giá trị này. Khi đặt là -1, giá trị được suy ra từ kích thước lưu giữ local hiệu lực (`log.local.retention.bytes`). Nếu kích thước lưu giữ local hiệu lực là không giới hạn (-1), điều kiện theo kích thước này không được áp dụng. Giá trị dương không nên vượt quá kích thước lưu giữ local hiệu lực, trừ khi lưu giữ local là không giới hạn (-1).

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `-1` |
| Giá trị hợp lệ | `[-1,...]` |
| Mức quan trọng | `medium` |

### `log.remote.copy.lag.ms`

Điều khiển một trong hai điều kiện kiểm tra (thời gian và kích thước) để xác định segment có đủ điều kiện upload lên remote storage hay không. Một segment không còn active sẽ đủ điều kiện upload khi điều kiện theo thời gian này hoặc điều kiện `log.remote.copy.lag.bytes` được thoả mãn. Khi đặt là 0, việc upload đủ điều kiện ngay lập tức bất kể các điều kiện về độ trễ. Khi đặt là giá trị dương (ms), segment đủ điều kiện theo thời gian khi thời gian trôi qua kể từ record mới nhất của nó đạt giá trị này. Khi đặt là -1, giá trị được suy ra từ thời gian lưu giữ local hiệu lực (`log.local.retention.ms`). Nếu thời gian lưu giữ local hiệu lực là không giới hạn (-1), điều kiện theo thời gian này không được áp dụng. Giá trị dương không nên vượt quá thời gian lưu giữ local hiệu lực, trừ khi lưu giữ local là không giới hạn (-1).

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `0` |
| Giá trị hợp lệ | `[-1,...]` |
| Mức quan trọng | `medium` |

### `remote.fetch.max.wait.ms`

Thời gian tối đa server sẽ chờ trước khi trả lời fetch request có chứa các partition cần fetch từ remote. Cần lưu ý rằng request chỉ được trả lời sau khi mọi partition remote đã được fetch thành công, đã thất bại, hoặc timeout này bị vượt quá.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `500` |
| Giá trị hợp lệ | `[1,...]` |
| Mức quan trọng | `medium` |

### `remote.list.offsets.request.timeout.ms`

Thời gian tối đa server sẽ chờ request list offsets từ remote hoàn tất.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `30000 (30 seconds)` |
| Giá trị hợp lệ | `[1,...]` |
| Mức quan trọng | `medium` |

### `remote.log.manager.copier.thread.pool.size`

Kích thước thread pool dùng để lên lịch các task sao chép segment.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `10` |
| Giá trị hợp lệ | `[1,...]` |
| Mức quan trọng | `medium` |

### `remote.log.manager.copy.max.bytes.per.second`

Số byte tối đa có thể sao chép từ local storage lên remote storage mỗi giây. Đây là giới hạn toàn cục cho mọi partition đang được sao chép từ local storage lên remote storage. Giá trị mặc định là Long.MAX_VALUE, nghĩa là không giới hạn số byte có thể sao chép mỗi giây.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `9223372036854775807` |
| Giá trị hợp lệ | `[1,...]` |
| Mức quan trọng | `medium` |

### `remote.log.manager.copy.quota.window.num`

Số mẫu (sample) giữ trong bộ nhớ để quản lý quota sao chép lên remote. Giá trị mặc định là 11, nghĩa là có 10 cửa sổ trọn vẹn + 1 cửa sổ hiện tại.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `11` |
| Giá trị hợp lệ | `[1,...]` |
| Mức quan trọng | `medium` |

### `remote.log.manager.copy.quota.window.size.seconds`

Khoảng thời gian của mỗi mẫu dùng để quản lý quota sao chép lên remote. Giá trị mặc định là 1 giây.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `1` |
| Giá trị hợp lệ | `[1,...]` |
| Mức quan trọng | `medium` |

### `remote.log.manager.expiration.thread.pool.size`

Kích thước thread pool dùng để lên lịch các task dọn dẹp các remote log segment đã hết hạn.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `10` |
| Giá trị hợp lệ | `[1,...]` |
| Mức quan trọng | `medium` |

### `remote.log.manager.fetch.max.bytes.per.second`

Số byte tối đa có thể fetch từ remote storage về local storage mỗi giây. Đây là giới hạn toàn cục cho mọi partition đang được fetch từ remote storage về local storage. Giá trị mặc định là Long.MAX_VALUE, nghĩa là không giới hạn số byte có thể fetch mỗi giây.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `9223372036854775807` |
| Giá trị hợp lệ | `[1,...]` |
| Mức quan trọng | `medium` |

### `remote.log.manager.fetch.quota.window.num`

Số mẫu giữ trong bộ nhớ để quản lý quota fetch từ remote. Giá trị mặc định là 11, nghĩa là có 10 cửa sổ trọn vẹn + 1 cửa sổ hiện tại.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `11` |
| Giá trị hợp lệ | `[1,...]` |
| Mức quan trọng | `medium` |

### `remote.log.manager.fetch.quota.window.size.seconds`

Khoảng thời gian của mỗi mẫu dùng để quản lý quota fetch từ remote. Giá trị mặc định là 1 giây.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `1` |
| Giá trị hợp lệ | `[1,...]` |
| Mức quan trọng | `medium` |

### `remote.log.manager.follower.thread.pool.size`

Kích thước thread pool dùng để lên lịch các task của follower nhằm đọc remote-offset cao nhất đã được upload cho các partition follower.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `2` |
| Giá trị hợp lệ | `[1,...]` |
| Mức quan trọng | `medium` |

### `remote.log.manager.thread.pool.size`

Kích thước thread pool dùng để lên lịch các task của follower nhằm đọc remote-offset cao nhất đã được upload cho các partition follower. Cấu hình này đã bị deprecated từ 4.2, hãy dùng `remote.log.manager.follower.thread.pool.size` thay thế.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `2` |
| Giá trị hợp lệ | `[1,...]` |
| Mức quan trọng | `medium` |

### `remote.log.metadata.manager.class.name`

Tên class đầy đủ (fully qualified) của hiện thực `RemoteLogMetadataManager`.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `org.apache.kafka.server.log.remote.metadata.storage.TopicBasedRemoteLogMetadataManager` |
| Giá trị hợp lệ | `non-empty string` |
| Mức quan trọng | `medium` |

### `remote.log.metadata.manager.class.path`

Class path của hiện thực `RemoteLogMetadataManager`. Nếu được chỉ định, hiện thực RemoteLogMetadataManager và các thư viện phụ thuộc của nó sẽ được nạp bởi một classloader riêng, classloader này tìm trong class path này trước class path của Kafka broker. Cú pháp của tham số này giống chuỗi class path chuẩn của Java.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `remote.log.metadata.manager.impl.prefix`

Tiền tố dùng cho các thuộc tính sẽ được truyền vào hiện thực RemoteLogMetadataManager. Ví dụ, giá trị này có thể là `rlmm.config.`.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `rlmm.config.` |
| Giá trị hợp lệ | `non-empty string` |
| Mức quan trọng | `medium` |

### `remote.log.metadata.manager.listener.name`

Tên listener của broker local mà hiện thực RemoteLogMetadataManager sẽ kết nối tới nếu cần.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `null` |
| Giá trị hợp lệ | `non-empty string` |
| Mức quan trọng | `medium` |

### `remote.log.reader.max.pending.tasks`

Kích thước tối đa của hàng đợi task trong thread pool đọc remote log. Nếu hàng đợi task đầy, các fetch request sẽ được trả lời bằng lỗi.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `100` |
| Giá trị hợp lệ | `[1,...]` |
| Mức quan trọng | `medium` |

### `remote.log.reader.threads`

Kích thước thread pool được cấp phát để xử lý việc đọc remote log.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `10` |
| Giá trị hợp lệ | `[1,...]` |
| Mức quan trọng | `medium` |

### `remote.log.storage.manager.class.name`

Tên class đầy đủ (fully qualified) của hiện thực `RemoteStorageManager`.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `null` |
| Giá trị hợp lệ | `non-empty string` |
| Mức quan trọng | `medium` |

### `remote.log.storage.manager.class.path`

Class path của hiện thực `RemoteStorageManager`. Nếu được chỉ định, hiện thực RemoteStorageManager và các thư viện phụ thuộc của nó sẽ được nạp bởi một classloader riêng, classloader này tìm trong class path này trước class path của Kafka broker. Cú pháp của tham số này giống chuỗi class path chuẩn của Java.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `remote.log.storage.manager.impl.prefix`

Tiền tố dùng cho các thuộc tính sẽ được truyền vào hiện thực RemoteStorageManager. Ví dụ, giá trị này có thể là `rsm.config.`.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `rsm.config.` |
| Giá trị hợp lệ | `non-empty string` |
| Mức quan trọng | `medium` |

### `remote.log.storage.system.enable`

Có bật chức năng tiered storage trên broker hay không. Khi là true, broker sẽ khởi động mọi dịch vụ cần thiết cho chức năng tiered storage.

| | |
|---|---|
| Kiểu | `boolean` |
| Mặc định | `false` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `remote.log.index.file.cache.total.size.bytes`

Tổng dung lượng được cấp phát trong local storage để lưu các file index được fetch từ remote storage.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `1073741824 (1 gibibyte)` |
| Giá trị hợp lệ | `[1,...]` |
| Mức quan trọng | `low` |

### `remote.log.manager.task.interval.ms`

Khoảng thời gian giữa các lần remote log manager chạy các task đã lên lịch, như sao chép segment và dọn dẹp remote log segment.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `30000 (30 seconds)` |
| Giá trị hợp lệ | `[1,...]` |
| Mức quan trọng | `low` |

### `remote.log.metadata.custom.metadata.max.bytes`

Kích thước tối đa, tính bằng byte, của custom metadata mà broker chấp nhận từ một plugin remote storage. Nếu custom metadata vượt quá giới hạn này, metadata segment đã cập nhật sẽ không được lưu, broker sẽ cố xoá dữ liệu đã sao chép, và task sao chép lên remote cho topic-partition này sẽ dừng lại với một lỗi.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `128` |
| Giá trị hợp lệ | `[0,...]` |
| Mức quan trọng | `low` |

## Cấu hình RLMM (RLMM Configs)

Dưới đây là cấu hình cho `TopicBasedRemoteLogMetadataManager`, hiện thực mặc định của `RemoteLogMetadataManager`.

Mọi cấu hình ở đây phải bắt đầu bằng tiền tố được định nghĩa bởi `remote.log.metadata.manager.impl.prefix`, ví dụ `rlmm.config.remote.log.metadata.consume.wait.ms`.

### `remote.log.metadata.consume.wait.ms`

Thời gian, tính bằng mili giây, chờ consumer local nhận được event đã publish.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `120000 (2 minutes)` |
| Giá trị hợp lệ | `[0,...]` |
| Mức quan trọng | `low` |

### `remote.log.metadata.initialization.retry.interval.ms`

Khoảng thời gian, tính bằng mili giây, giữa các lần thử lại việc khởi tạo tài nguyên của RemoteLogMetadataManager.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `100` |
| Giá trị hợp lệ | `[0,...]` |
| Mức quan trọng | `low` |

### `remote.log.metadata.initialization.retry.max.timeout.ms`

Thời gian tối đa, tính bằng mili giây, để thử lại việc khởi tạo tài nguyên của RemoteLogMetadataManager. Với việc khởi tạo TopicBasedRemoteLogMetadataManager, bộ đếm thời gian bắt đầu sau khi broker local này sẵn sàng xử lý request (chủ yếu để đảm bảo cluster local đã sẵn sàng khi metadata được lưu local dưới dạng một topic nội bộ). Nếu việc khởi tạo thất bại trong khoảng timeout này, process broker sẽ bị dừng.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `120000 (2 minutes)` |
| Giá trị hợp lệ | `[0,...]` |
| Mức quan trọng | `low` |

### `remote.log.metadata.topic.min.isr`

Số replica tối thiểu phải xác nhận một lần ghi vào topic remote log metadata.

| | |
|---|---|
| Kiểu | `short` |
| Mặc định | `2` |
| Giá trị hợp lệ | `[1,...]` |
| Mức quan trọng | `low` |

### `remote.log.metadata.topic.num.partitions`

Số partition của topic remote log metadata.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `50` |
| Giá trị hợp lệ | `[1,...]` |
| Mức quan trọng | `low` |

### `remote.log.metadata.topic.replication.factor`

Replication factor của topic remote log metadata.

| | |
|---|---|
| Kiểu | `short` |
| Mặc định | `3` |
| Giá trị hợp lệ | `[1,...]` |
| Mức quan trọng | `low` |

### `remote.log.metadata.topic.retention.ms`

Thời gian lưu giữ (retention) của topic remote log metadata, tính bằng mili giây. Mặc định: -1, nghĩa là không giới hạn. Người dùng có thể cấu hình giá trị này tuỳ theo trường hợp sử dụng. Để tránh mất dữ liệu, giá trị này nên lớn hơn thời gian lưu giữ tối đa của bất kỳ topic nào có bật tiered storage trong cluster.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `-1` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### Cấu hình bổ sung cho các client của RLMM

Hiện thực `TopicBasedRemoteLogMetadataManager` cần tạo các client admin, producer và consumer cho topic nội bộ `__remote_log_metadata`.

Có thể cung cấp cấu hình bổ sung cho từng loại client bằng các thuộc tính cấu hình sau:

```properties
# Configs for admin, producer, and consumer clients
<rlmm.prefix>.remote.log.metadata.common.client.<kafka.property> = <value>

# Configs only for admin client
<rlmm.prefix>.remote.log.metadata.admin.<kafka.property> = <value>

# Configs only for producer client
<rlmm.prefix>.remote.log.metadata.producer.<kafka.property> = <value>

# Configs only for consumer client
<rlmm.prefix>.remote.log.metadata.consumer.<kafka.property> = <value>
```

Trong đó:

- `common.client.*`: cấu hình áp dụng cho cả admin, producer và consumer client.
- `admin.*`: cấu hình chỉ áp dụng cho admin client.
- `producer.*`: cấu hình chỉ áp dụng cho producer client.
- `consumer.*`: cấu hình chỉ áp dụng cho consumer client.

---

Trang trước: [Thuộc tính hệ thống](10-system-properties.md) · Trang tiếp theo: [Configuration Provider](12-configuration-providers.md)

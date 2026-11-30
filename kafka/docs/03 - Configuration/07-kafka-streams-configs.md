# Cấu hình Kafka Streams (Kafka Streams Configs)

> Tài liệu tham khảo cấu hình Kafka Streams.
>
> Nguồn: <https://kafka.apache.org/44/configuration/kafka-streams-configs/> (Apache Kafka 4.4, Apache License 2.0)

Dưới đây là các cấu hình của thư viện client Kafka Streams.

> **Ghi chú của người dịch:** Bảng dưới được chuyển từ bảng sinh tự động <https://kafka.apache.org/44/generated/streams_config.html>, giữ nguyên thứ tự gốc (sắp theo mức quan trọng `high` → `medium` → `low`, rồi theo tên). Tên cấu hình, giá trị và tên class giữ nguyên. Ô "Mặc định" để trống nghĩa là cấu hình này không có giá trị mặc định và bắt buộc phải đặt. Các cấu hình có mô tả giống hệt bên producer/consumer/Connect dùng chung bản dịch với các trang [Cấu hình Producer](04-producer-configs.md), [Cấu hình Consumer](05-consumer-configs.md) và [Cấu hình Kafka Connect](06-kafka-connect-configs.md).

## Danh sách cấu hình Kafka Streams

### `application.id`

Định danh của ứng dụng xử lý luồng. Phải là duy nhất trong Kafka cluster. Nó được dùng làm 1) tiền tố client-id mặc định, 2) group-id cho việc quản lý thành viên, 3) tiền tố của các changelog topic.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | |
| Giá trị hợp lệ | |
| Mức quan trọng | `high` |

### `bootstrap.servers`

Danh sách các cặp host/port dùng để thiết lập kết nối ban đầu tới Kafka cluster. Client dùng danh sách này để khởi động (bootstrap) và khám phá toàn bộ tập Kafka broker. Thứ tự các server trong danh sách không quan trọng, nhưng chúng tôi khuyên nên đưa vào nhiều hơn một server để đảm bảo khả năng chống chịu khi có server bị down. Danh sách này không cần chứa toàn bộ các broker, vì Kafka client tự động quản lý và cập nhật kết nối tới cluster một cách hiệu quả. Danh sách phải có dạng `host1:port1,host2:port2,...`.

| | |
|---|---|
| Kiểu | `list` |
| Mặc định | |
| Giá trị hợp lệ | |
| Mức quan trọng | `high` |

### `ensure.explicit.internal.resource.naming`

Có bắt buộc đặt tên tường minh cho mọi tài nguyên nội bộ của topology hay không, bao gồm các topic nội bộ (ví dụ changelog topic và repartition topic) cùng các state store liên quan. Khi bật, ứng dụng sẽ từ chối khởi động nếu có bất kỳ tài nguyên nội bộ nào mang tên được sinh tự động.

| | |
|---|---|
| Kiểu | `boolean` |
| Mặc định | `false` |
| Giá trị hợp lệ | |
| Mức quan trọng | `high` |

### `num.standby.replicas`

Số standby replica cho mỗi task.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `0` |
| Giá trị hợp lệ | |
| Mức quan trọng | `high` |

### `processing.exception.handler.global.enabled`

Có dùng `processing.exception.handler` đã cấu hình trong lúc xử lý global store/KTable hay không. Mặc định tắt. Cấu hình này sẽ bị loại bỏ trong Kafka Streams 5.0, khi đó việc xử lý exception toàn cục sẽ được bật mặc định.

| | |
|---|---|
| Kiểu | `boolean` |
| Mặc định | `false` |
| Giá trị hợp lệ | |
| Mức quan trọng | `high` |

### `state.dir`

Vị trí thư mục cho state store. Đường dẫn này phải là duy nhất cho mỗi instance Streams dùng chung cùng một hệ thống file bên dưới. Lưu ý rằng nếu không cấu hình, vị trí mặc định sẽ khác nhau ở mỗi môi trường, vì nó được tính bằng System.getProperty("java.io.tmpdir").

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `${java.io.tmpdir}` |
| Giá trị hợp lệ | |
| Mức quan trọng | `high` |

### `acceptable.recovery.lag`

Độ trễ tối đa chấp nhận được (số offset cần bắt kịp) để một client được coi là đã bắt kịp đủ để nhận phân công một active task. Sau khi được phân công, nó vẫn sẽ khôi phục phần còn lại của changelog trước khi xử lý. Để tránh việc xử lý bị tạm dừng trong lúc rebalance, cấu hình này nên tương ứng với thời gian khôi phục dưới một phút với khối lượng công việc cụ thể. Phải ít nhất là 0.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `10000` |
| Giá trị hợp lệ | `[0,...]` |
| Mức quan trọng | `medium` |

### `cache.max.bytes.buffering`

Số byte bộ nhớ tối đa dùng để đệm (buffering) trên tất cả các thread.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `10485760` |
| Giá trị hợp lệ | `[0,...]` |
| Mức quan trọng | `medium` |

### `client.id`

Chuỗi tiền tố ID dùng cho client ID của các consumer nội bộ (main, restore và global), producer và admin client, theo mẫu `<client.id>-[Global]StreamThread[-<threadSequenceNumber>]-<consumer|producer|restore-consumer|global-consumer>`.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `<application.id>-<random-UUID>` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `default.deserialization.exception.handler`

Class xử lý exception hiện thực interface `org.apache.kafka.streams.errors.DeserializationExceptionHandler`.

| | |
|---|---|
| Kiểu | `class` |
| Mặc định | `org.apache.kafka.streams.errors.LogAndFailExceptionHandler` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `default.key.serde`

Class serializer / deserializer mặc định cho key, hiện thực interface `org.apache.kafka.common.serialization.Serde`.

| | |
|---|---|
| Kiểu | `class` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `default.list.key.serde.inner`

Class bên trong (inner class) mặc định của list serde cho key, hiện thực interface `org.apache.kafka.common.serialization.Serde`. Cấu hình này được đọc khi và chỉ khi cấu hình `default.key.serde` được đặt là `org.apache.kafka.common.serialization.Serdes.ListSerde`.

| | |
|---|---|
| Kiểu | `class` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `default.list.key.serde.type`

Class mặc định cho key, hiện thực interface `java.util.List`. Cấu hình này được đọc khi và chỉ khi cấu hình `default.key.serde` được đặt là `org.apache.kafka.common.serialization.Serdes.ListSerde`. Lưu ý khi dùng class list serde, cần đặt class serde bên trong (hiện thực interface `org.apache.kafka.common.serialization.Serde`) qua 'default.list.key.serde.inner'.

| | |
|---|---|
| Kiểu | `class` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `default.list.value.serde.inner`

Class bên trong (inner class) mặc định của list serde cho value, hiện thực interface `org.apache.kafka.common.serialization.Serde`. Cấu hình này được đọc khi và chỉ khi cấu hình `default.value.serde` được đặt là `org.apache.kafka.common.serialization.Serdes.ListSerde`.

| | |
|---|---|
| Kiểu | `class` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `default.list.value.serde.type`

Class mặc định cho value, hiện thực interface `java.util.List`. Cấu hình này được đọc khi và chỉ khi cấu hình `default.value.serde` được đặt là `org.apache.kafka.common.serialization.Serdes.ListSerde`. Lưu ý khi dùng class list serde, cần đặt class serde bên trong (hiện thực interface `org.apache.kafka.common.serialization.Serde`) qua 'default.list.value.serde.inner'.

| | |
|---|---|
| Kiểu | `class` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `default.production.exception.handler`

Class xử lý exception hiện thực interface `org.apache.kafka.streams.errors.ProductionExceptionHandler`.

| | |
|---|---|
| Kiểu | `class` |
| Mặc định | `org.apache.kafka.streams.errors.DefaultProductionExceptionHandler` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `default.timestamp.extractor`

Class trích xuất timestamp (timestamp extractor) mặc định, hiện thực interface `org.apache.kafka.streams.processor.TimestampExtractor`.

| | |
|---|---|
| Kiểu | `class` |
| Mặc định | `org.apache.kafka.streams.processor.FailOnInvalidTimestamp` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `default.value.serde`

Class serializer / deserializer mặc định cho value, hiện thực interface `org.apache.kafka.common.serialization.Serde`.

| | |
|---|---|
| Kiểu | `class` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `deserialization.exception.handler`

Class xử lý exception hiện thực interface `org.apache.kafka.streams.errors.DeserializationExceptionHandler`.

| | |
|---|---|
| Kiểu | `class` |
| Mặc định | `org.apache.kafka.streams.errors.LogAndFailExceptionHandler` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `errors.dead.letter.queue.topic.name`

Nếu khác null, exception handler mặc định sẽ tạo và gửi một record Dead Letter Queue tới topic có tên đã cung cấp khi xảy ra lỗi.

Nếu đặt một exception handler tuỳ chỉnh cho deserialization/production hoặc processing, tham số này bị bỏ qua đối với handler đó.

Lưu ý: Cấu hình này chỉ áp dụng cho các task xử lý luồng thông thường. Nó không áp dụng cho việc cập nhật global state store (các global thread).

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `group.protocol`

Giao thức group mà Streams nên dùng. Hiện hỗ trợ "classic" hoặc "streams". Nếu chỉ định "streams", giao thức rebalance của Streams sẽ được dùng. Ngược lại, giao thức group classic sẽ được dùng.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `classic` |
| Giá trị hợp lệ | `(case insensitive) [STREAMS, CLASSIC]` |
| Mức quan trọng | `medium` |

### `max.task.idle.ms`

Cấu hình này điều khiển việc các phép join và merge có thể cho ra kết quả sai thứ tự (out-of-order) hay không. Giá trị cấu hình là thời gian tối đa, tính bằng mili giây, mà một stream task sẽ ở trạng thái nhàn rỗi khi nó đã bắt kịp hoàn toàn trên một số (nhưng không phải tất cả) partition đầu vào, để chờ producer gửi thêm record và tránh khả năng xử lý record sai thứ tự giữa nhiều luồng đầu vào. Giá trị mặc định (0) không chờ producer gửi thêm record, nhưng có chờ fetch dữ liệu đã có sẵn trên broker. Mặc định này nghĩa là với các record đã có trên broker, Streams sẽ xử lý chúng theo thứ tự timestamp. Đặt là -1 để tắt hoàn toàn việc chờ và xử lý mọi dữ liệu có sẵn ở local, dù làm vậy có thể gây xử lý sai thứ tự.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `0` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `max.warmup.replicas`

Số warmup replica tối đa (các standby bổ sung ngoài num.standbys đã cấu hình) có thể được phân công cùng lúc, nhằm giữ task khả dụng trên một instance trong khi nó đang được làm nóng (warm up) trên instance khác mà nó vừa được phân công lại. Dùng để giới hạn lượng traffic broker bổ sung và trạng thái cluster có thể dùng cho tính sẵn sàng cao. Phải ít nhất là 1.

Lưu ý rằng một warmup replica tương ứng với một Stream Task. Hơn nữa, lưu ý rằng mỗi warmup replica chỉ có thể được nâng lên thành active task trong một lần rebalance (thường là trong lần gọi là probing rebalance, diễn ra với tần suất chỉ định bởi cấu hình `probing.rebalance.interval.ms`). Điều này nghĩa là tốc độ tối đa mà active task có thể được di chuyển từ một instance Kafka Streams sang instance khác có thể xác định bằng (`max.warmup.replicas` / `probing.rebalance.interval.ms`).

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `2` |
| Giá trị hợp lệ | `[1,...]` |
| Mức quan trọng | `medium` |

### `num.stream.threads`

Số thread dùng để thực thi việc xử lý luồng.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `1` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `processing.exception.handler`

Class xử lý exception hiện thực interface `org.apache.kafka.streams.errors.ProcessingExceptionHandler`. Lưu ý: Handler này chỉ áp dụng cho các task xử lý luồng thông thường. Nó không áp dụng cho việc cập nhật global state store (các global thread). Exception xảy ra trong global thread sẽ được đẩy lên uncaught exception handler đã cấu hình.

| | |
|---|---|
| Kiểu | `class` |
| Mặc định | `org.apache.kafka.streams.errors.LogAndFailProcessingExceptionHandler` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `processing.guarantee`

Đảm bảo xử lý (processing guarantee) cần dùng. Các giá trị có thể là `at_least_once` (mặc định) và `exactly_once_v2` (yêu cầu broker phiên bản 2.5 trở lên). Lưu ý rằng xử lý exactly-once mặc định yêu cầu cluster có ít nhất ba broker — đây là thiết lập khuyến nghị cho production; khi phát triển, bạn có thể thay đổi điều này bằng cách điều chỉnh các thiết lập broker `transaction.state.log.replication.factor` và `transaction.state.log.min.isr`.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `at_least_once` |
| Giá trị hợp lệ | `[at_least_once, exactly_once_v2]` |
| Mức quan trọng | `medium` |

### `production.exception.handler`

Class xử lý exception hiện thực interface `org.apache.kafka.streams.errors.ProductionExceptionHandler`.

| | |
|---|---|
| Kiểu | `class` |
| Mặc định | `org.apache.kafka.streams.errors.DefaultProductionExceptionHandler` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `replication.factor`

Replication factor cho các changelog topic và repartition topic do ứng dụng xử lý luồng tạo ra. Giá trị mặc định `-1` (nghĩa là: dùng replication factor mặc định của broker) yêu cầu broker phiên bản 2.4 trở lên.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `-1` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `security.protocol`

Giao thức dùng để giao tiếp với broker.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `PLAINTEXT` |
| Giá trị hợp lệ | `(case insensitive) [SASL_SSL, PLAINTEXT, SSL, SASL_PLAINTEXT]` |
| Mức quan trọng | `medium` |

### `statestore.cache.max.bytes`

Số byte bộ nhớ tối đa dùng cho cache của state store trên tất cả các thread.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `10485760 (10 mebibytes)` |
| Giá trị hợp lệ | `[0,...]` |
| Mức quan trọng | `medium` |

### `task.assignor.class`

Một class task assignor hoặc tên class hiện thực interface `org.apache.kafka.streams.processor.assignment.TaskAssignor`. Mặc định là class `HighAvailabilityTaskAssignor`.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `task.timeout.ms`

Thời gian tối đa, tính bằng mili giây, mà một task có thể bị đình trệ do lỗi nội bộ và việc thử lại, trước khi một lỗi được ném ra. Với timeout 0ms, task sẽ ném lỗi ngay ở lỗi nội bộ đầu tiên. Với mọi timeout lớn hơn 0ms, task sẽ thử lại ít nhất một lần trước khi ném lỗi.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `300000 (5 minutes)` |
| Giá trị hợp lệ | `[0,...]` |
| Mức quan trọng | `medium` |

### `topology.description.push.enabled`

Điều khiển việc client Kafka Streams có gửi mô tả topology (topology description) lên broker khi được yêu cầu hay không. Khi đặt là false, client sẽ không chuẩn bị cũng không đẩy mô tả topology. Mặc định bật.

| | |
|---|---|
| Kiểu | `boolean` |
| Mặc định | `true` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `topology.optimization`

Cấu hình cho Kafka Streams biết có nên tối ưu topology hay không và áp dụng những tối ưu nào. Các giá trị chấp nhận: "+NO_OPTIMIZATION+", "+OPTIMIZE+", hoặc một danh sách các tối ưu cụ thể phân tách bằng dấu phẩy: ("+REUSE_KTABLE_SOURCE_TOPICS+", "+MERGE_REPARTITION_TOPICS+" + "SINGLE_STORE_SELF_JOIN+"). Mặc định là "NO_OPTIMIZATION". Lưu ý: cấu hình này cũng phải được truyền vào StreamsBuilder#build(Properties) thì các tối ưu mới có hiệu lực.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `none` |
| Giá trị hợp lệ | `[all, none, reuse.ktable.source.topics, merge.repartition.topics, single.store.self.join]` |
| Mức quan trọng | `medium` |

### `allow.os.group.write.access`

Cho phép các thư mục state store do Kafka Streams tạo ra có quyền ghi cho group của hệ điều hành. Mặc định là false.

| | |
|---|---|
| Kiểu | `boolean` |
| Mặc định | `false` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `application.server`

Một cặp host:port trỏ tới một endpoint do người dùng định nghĩa, có thể dùng để khám phá state store và thực hiện interactive query trên instance KafkaStreams này.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `""` |
| Giá trị hợp lệ | `A host:port pair, protocol://host:port, or an empty string` |
| Mức quan trọng | `low` |

### `buffered.records.per.partition`

Số record tối đa được đệm cho mỗi partition.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `1000` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `built.in.metrics.version`

Phiên bản của bộ metrics tích hợp sẵn cần dùng.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `latest` |
| Giá trị hợp lệ | `[latest]` |
| Mức quan trọng | `low` |

### `commit.interval.ms`

Tần suất, tính bằng mili giây, commit tiến độ xử lý. Với xử lý at-least-once, commit nghĩa là lưu vị trí (tức offset) của processor. Với xử lý exactly-once, nó nghĩa là commit transaction, bao gồm lưu vị trí và làm cho dữ liệu đã commit trong output topic hiển thị với consumer có isolation level read_committed. (Lưu ý, nếu `processing.guarantee` được đặt là `exactly_once_v2`, giá trị mặc định là `100`, ngược lại giá trị mặc định là `30000`.)

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `30000 (30 seconds)` |
| Giá trị hợp lệ | `[0,...]` |
| Mức quan trọng | `low` |

### `config.providers`

Các tên bí danh (alias), phân tách bằng dấu phẩy, cho các class hiện thực interface `ConfigProvider`. Điều này cho phép nạp dữ liệu cấu hình (như mật khẩu, API key và các thông tin xác thực khác) từ nguồn bên ngoài. Ví dụ, xem [Configuration Providers](https://kafka.apache.org/documentation/#config_providers).

| | |
|---|---|
| Kiểu | `list` |
| Mặc định | `""` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `connections.max.idle.ms`

Đóng các kết nối nhàn rỗi (idle) sau số mili giây được chỉ định bởi cấu hình này.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `540000 (9 minutes)` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `default.client.supplier`

Class client supplier hiện thực interface `org.apache.kafka.streams.KafkaClientSupplier`.

| | |
|---|---|
| Kiểu | `class` |
| Mặc định | `org.apache.kafka.streams.processor.internals.DefaultKafkaClientSupplier` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `default.dsl.store`

Kiểu state store mặc định dùng bởi các toán tử DSL.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `rocksDB` |
| Giá trị hợp lệ | `[rocksDB, in_memory]` |
| Mức quan trọng | `low` |

### `default.interactive.query.isolation.level`

`IsolationLevel` mặc định dùng cho interactive query. Chỉ có ý nghĩa khi `enable.transactional.statestores` là `true`: đọc ở mức `READ_UNCOMMITTED` bao gồm cả các ghi đang nằm trong transaction buffer kể từ lần commit gần nhất; đọc ở mức `READ_COMMITTED` bỏ qua transaction buffer và chỉ trả về dữ liệu đã commit. Query IQv1 luôn dùng giá trị này. Query IQv2 dùng giá trị này làm mặc định, nhưng có thể ghi đè cho từng query.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `READ_UNCOMMITTED` |
| Giá trị hợp lệ | `(case insensitive) [READ_UNCOMMITTED, READ_COMMITTED]` |
| Mức quan trọng | `low` |

### `dsl.store.format`

Chỉ định định dạng state store cho các toán tử DSL. 'DEFAULT' tạo state store có timestamp hoặc state store thường, tuỳ ngữ cảnh. 'HEADERS' tạo các store nhận biết header (headers-aware), giữ lại header của record.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `DEFAULT` |
| Giá trị hợp lệ | `(case insensitive) [HEADERS, DEFAULT]` |
| Mức quan trọng | `low` |

### `dsl.store.suppliers.class`

Định nghĩa các hiện thực store nào sẽ được cắm vào các toán tử DSL. Phải hiện thực interface `org.apache.kafka.streams.state.DslStoreSuppliers`.

| | |
|---|---|
| Kiểu | `class` |
| Mặc định | `org.apache.kafka.streams.state.BuiltInDslStoreSuppliers$RocksDBDslStoreSuppliers` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `enable.metrics.push`

Có bật việc đẩy metrics nội bộ của client cho các consumer (main, restore và global), producer và admin client hay không. Cluster phải có một client metrics subscription tương ứng với client.

| | |
|---|---|
| Kiểu | `boolean` |
| Mặc định | `true` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `enable.transactional.statestores`

Có bật transactional state store hay không. Khi bật, state store sẽ đệm các lần ghi trong một transaction buffer (nếu hiện thực state store hỗ trợ), trước khi commit chúng khi transaction changelog tương ứng trên Kafka đã commit.

Với EOS, state store sẽ không còn bị xoá sạch khi có lỗi và dựng lại từ đầu. Khi xảy ra lỗi (dù dưới EOS hay ALOS), chỉ những lần ghi kể từ lần commit thành công gần nhất bị mất và được phát lại (replay) qua topology.

| | |
|---|---|
| Kiểu | `boolean` |
| Mặc định | `false` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `log.summary.interval.ms`

Khoảng thời gian xuất log thông tin tóm tắt, tính bằng mili giây.

Nếu lớn hơn hoặc bằng 0, log tóm tắt sẽ được xuất theo khoảng thời gian đã đặt;

Nếu nhỏ hơn 0, việc xuất tóm tắt bị tắt.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `120000 (2 minutes)` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `metadata.cluster.check.enable`

Client có gửi thông tin cluster và node khi kết nối tới broker hay không, để broker có thể kiểm tra kết nối bị định tuyến sai (misrouted). Cấu hình này bị bỏ qua nếu việc rebootstrap bị tắt bằng cấu hình `metadata.recovery.strategy=none`. Nếu client kết nối tới broker cũ hơn Apache Kafka 4.4, không có kiểm tra nào được thực hiện và cấu hình này không có tác dụng.

| | |
|---|---|
| Kiểu | `boolean` |
| Mặc định | `true` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `metadata.max.age.ms`

Khoảng thời gian tính bằng mili giây mà sau đó Kafka ép làm mới metadata, ngay cả khi chưa thấy thay đổi leader của partition nào, để chủ động phát hiện broker hoặc partition mới.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `300000 (5 minutes)` |
| Giá trị hợp lệ | `[0,...]` |
| Mức quan trọng | `low` |

### `metadata.recovery.rebootstrap.trigger.ms`

Nếu một client được cấu hình rebootstrap bằng `metadata.recovery.strategy=rebootstrap` không thể lấy metadata từ bất kỳ broker nào trong metadata đã biết gần nhất trong khoảng thời gian này, client sẽ lặp lại quá trình bootstrap bằng cấu hình `bootstrap.servers`.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `300000 (5 minutes)` |
| Giá trị hợp lệ | `[0,...]` |
| Mức quan trọng | `low` |

### `metadata.recovery.strategy`

Điều khiển cách client phục hồi khi không broker nào mà nó biết còn khả dụng. Nếu đặt là `none`, client sẽ thất bại. Nếu đặt là `rebootstrap`, client lặp lại quá trình bootstrap bằng `bootstrap.servers`. Rebootstrap hữu ích khi client giao tiếp với broker thưa thớt đến mức tập broker có thể thay đổi hoàn toàn trước khi client làm mới metadata. Việc phục hồi metadata được kích hoạt khi mọi broker đã biết gần nhất đồng thời có vẻ không khả dụng. Broker được coi là không khả dụng khi bị ngắt kết nối và không có lần thử lại nào đang diễn ra. Hãy cân nhắc tăng `reconnect.backoff.ms` và `reconnect.backoff.max.ms`, đồng thời giảm `socket.connection.setup.timeout.ms` và `socket.connection.setup.timeout.max.ms` cho client. Rebootstrap cũng được kích hoạt nếu không thể thiết lập kết nối tới bất kỳ broker nào trong `metadata.recovery.rebootstrap.trigger.ms` mili giây, hoặc nếu server yêu cầu rebootstrap.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `rebootstrap` |
| Giá trị hợp lệ | `(case insensitive) [REBOOTSTRAP, NONE]` |
| Mức quan trọng | `low` |

### `metric.reporters`

Danh sách các class dùng làm metrics reporter. Hiện thực interface `org.apache.kafka.common.metrics.MetricsReporter` cho phép cắm các class sẽ được thông báo khi có metric mới được tạo. Khi đặt reporter tuỳ chỉnh mà vẫn cần `org.apache.kafka.common.metrics.JmxReporter`, phải thêm nó vào danh sách một cách tường minh.

| | |
|---|---|
| Kiểu | `list` |
| Mặc định | `org.apache.kafka.common.metrics.JmxReporter` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `metrics.num.samples`

Số mẫu (sample) được duy trì để tính metrics.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `2` |
| Giá trị hợp lệ | `[1,...]` |
| Mức quan trọng | `low` |

### `metrics.recording.level`

Mức ghi nhận cao nhất cho metrics. Có ba mức ghi nhận metrics — info, debug và trace. Mức INFO chỉ ghi các metric thiết yếu cần cho việc giám sát hiệu năng và sức khoẻ hệ thống. Nó thu thập dữ liệu quan trọng mà không thu quá nhiều chi tiết, phù hợp cho môi trường production nơi muốn overhead tối thiểu. Mức DEBUG ghi hầu hết các metric, cung cấp thông tin chi tiết hơn về hoạt động của hệ thống. Nó hữu ích cho môi trường phát triển và kiểm thử, nơi bạn cần hiểu sâu hơn để debug và tinh chỉnh ứng dụng. Mức TRACE ghi mọi metric có thể, nắm bắt mọi chi tiết về hiệu năng và hoạt động của hệ thống. Nó phù hợp nhất cho môi trường được kiểm soát cần phân tích chuyên sâu, dù có thể gây overhead đáng kể.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `INFO` |
| Giá trị hợp lệ | `[INFO, DEBUG, TRACE]` |
| Mức quan trọng | `low` |

### `metrics.sample.window.ms`

Cửa sổ thời gian dùng để tính một mẫu metrics.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `30000 (30 seconds)` |
| Giá trị hợp lệ | `[0,...]` |
| Mức quan trọng | `low` |

### `poll.ms`

Thời gian, tính bằng mili giây, bị chặn (block) để chờ dữ liệu đầu vào.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `100` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `probing.rebalance.interval.ms`

Thời gian tối đa, tính bằng mili giây, chờ trước khi kích hoạt một lần rebalance để thăm dò (probe) các warmup replica đã làm nóng xong và sẵn sàng trở thành active. Các probing rebalance sẽ tiếp tục được kích hoạt cho đến khi phân công cân bằng. Phải ít nhất là 1 phút.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `600000 (10 minutes)` |
| Giá trị hợp lệ | `[60000,...]` |
| Mức quan trọng | `low` |

### `processor.wrapper.class`

Một class processor wrapper hoặc tên class hiện thực interface `org.apache.kafka.streams.state.ProcessorWrapper`. Phải được truyền vào constructor của StreamsBuilder hoặc Topology thì mới có hiệu lực.

| | |
|---|---|
| Kiểu | `class` |
| Mặc định | `org.apache.kafka.streams.processor.internals.NoOpProcessorWrapper` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `rack.aware.assignment.non_overlap_cost`

Chi phí gắn với việc di chuyển task khỏi phân công hiện có. Cấu hình này và `rack.aware.assignment.traffic_cost` điều khiển việc thuật toán tối ưu ưu tiên giảm thiểu traffic giữa các rack, hay giảm thiểu việc di chuyển task trong phân công hiện có. Nếu đặt giá trị lớn hơn, `org.apache.kafka.streams.processor.internals.assignment.RackAwareTaskAssignor` sẽ tối ưu theo hướng giữ nguyên phân công hiện có. Giá trị mặc định là null, nghĩa là dùng giá trị chi phí non_overlap mặc định của từng assignor.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `rack.aware.assignment.strategy`

Chiến lược dùng cho phân công có nhận biết rack (rack aware assignment). Phân công rack aware sẽ tính đến `client.rack` và `racks` của `TopicPartition` khi phân công task để giảm thiểu traffic giữa các rack. Các thiết lập hợp lệ: `none` (mặc định), tắt phân công rack aware; `min_traffic`, tính phân công có traffic giữa các rack nhỏ nhất; `balance_subtopology`, tính phân công có traffic giữa các rack nhỏ nhất và cố gắng cân bằng các task của cùng subtopology giữa các client khác nhau.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `none` |
| Giá trị hợp lệ | `[none, min_traffic, balance_subtopology]` |
| Mức quan trọng | `low` |

### `rack.aware.assignment.tags`

Danh sách các key của client tag dùng để phân bổ standby replica giữa các instance Kafka Streams. Khi được cấu hình, Kafka Streams sẽ cố gắng hết mức (best-effort) phân bổ các standby task theo từng chiều client tag.

| | |
|---|---|
| Kiểu | `list` |
| Mặc định | `""` |
| Giá trị hợp lệ | `List containing maximum of 5 elements` |
| Mức quan trọng | `low` |

### `rack.aware.assignment.traffic_cost`

Chi phí gắn với traffic giữa các rack. Cấu hình này và `rack.aware.assignment.non_overlap_cost` điều khiển việc thuật toán tối ưu ưu tiên giảm thiểu traffic giữa các rack, hay giảm thiểu việc di chuyển task trong phân công hiện có. Nếu đặt giá trị lớn hơn, `org.apache.kafka.streams.processor.internals.assignment.RackAwareTaskAssignor` sẽ tối ưu theo hướng giảm thiểu traffic giữa các rack. Giá trị mặc định là null, nghĩa là dùng giá trị chi phí traffic mặc định của từng assignor.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `receive.buffer.bytes`

Kích thước buffer nhận TCP (SO_RCVBUF) dùng khi đọc dữ liệu. Nếu giá trị là -1, giá trị mặc định của hệ điều hành sẽ được dùng.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `32768 (32 kibibytes)` |
| Giá trị hợp lệ | `[-1,...]` |
| Mức quan trọng | `low` |

### `reconnect.backoff.max.ms`

Thời gian tối đa tính bằng mili giây phải chờ khi kết nối lại tới một broker đã liên tục kết nối thất bại. Nếu được cung cấp, backoff cho mỗi host sẽ tăng theo cấp số nhân sau mỗi lần kết nối thất bại liên tiếp, cho đến giá trị tối đa này. Sau khi tính mức tăng backoff, 20% jitter ngẫu nhiên được thêm vào để tránh bão kết nối.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `1000 (1 second)` |
| Giá trị hợp lệ | `[0,...]` |
| Mức quan trọng | `low` |

### `reconnect.backoff.ms`

Thời gian cơ sở phải chờ trước khi thử kết nối lại tới một host. Điều này tránh việc kết nối lặp đi lặp lại tới một host trong một vòng lặp dày đặc. Backoff này áp dụng cho mọi lần client thử kết nối tới broker. Đây là giá trị backoff ban đầu và sẽ tăng theo cấp số nhân sau mỗi lần kết nối thất bại liên tiếp, tối đa tới giá trị `reconnect.backoff.max.ms`.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `50` |
| Giá trị hợp lệ | `[0,...]` |
| Mức quan trọng | `low` |

### `repartition.purge.interval.ms`

Tần suất, tính bằng mili giây, xoá các record đã được tiêu thụ hết khỏi repartition topic. Việc dọn (purge) sẽ diễn ra sau ít nhất khoảng thời gian này kể từ lần dọn trước, nhưng có thể bị trì hoãn muộn hơn. (Lưu ý, khác với `commit.interval.ms`, giá trị mặc định của cấu hình này không đổi khi `processing.guarantee` được đặt là `exactly_once_v2`.)

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `30000 (30 seconds)` |
| Giá trị hợp lệ | `[0,...]` |
| Mức quan trọng | `low` |

### `request.timeout.ms`

Cấu hình này điều khiển thời gian tối đa client chờ phản hồi của một request. Nếu không nhận được phản hồi trước khi hết timeout, client sẽ gửi lại request nếu cần, hoặc đánh dấu request thất bại nếu đã hết số lần thử lại.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `40000 (40 seconds)` |
| Giá trị hợp lệ | `[0,...]` |
| Mức quan trọng | `low` |

### `retry.backoff.ms`

Thời gian chờ trước khi thử lại một request thất bại tới một topic partition. Điều này tránh việc gửi request lặp đi lặp lại trong một vòng lặp dày đặc ở một số kịch bản lỗi. Đây là giá trị backoff ban đầu và sẽ tăng theo cấp số nhân sau mỗi request thất bại, tối đa tới giá trị `retry.backoff.max.ms`.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `100` |
| Giá trị hợp lệ | `[0,...]` |
| Mức quan trọng | `low` |

### `rocksdb.config.setter`

Một class RocksDB config setter hoặc tên class hiện thực interface `org.apache.kafka.streams.state.RocksDBConfigSetter`.

| | |
|---|---|
| Kiểu | `class` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `send.buffer.bytes`

Kích thước buffer gửi TCP (SO_SNDBUF) dùng khi gửi dữ liệu. Nếu giá trị là -1, giá trị mặc định của hệ điều hành sẽ được dùng.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `131072 (128 kibibytes)` |
| Giá trị hợp lệ | `[-1,...]` |
| Mức quan trọng | `low` |

### `state.cleanup.delay.ms`

Thời gian, tính bằng mili giây, chờ trước khi xoá state khi một partition đã di chuyển đi. Chỉ những thư mục state không bị sửa đổi trong ít nhất `state.cleanup.delay.ms` mới bị xoá.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `600000 (10 minutes)` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `state.cleanup.dir.max.age.ms`

Ngưỡng theo thời gian để dọn các thư mục state local và file checkpoint trong lúc ứng dụng khởi động. Các thư mục state không bị sửa đổi trong ít nhất `state.cleanup.dir.max.age.ms` sẽ bị xoá.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `-1` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `statestore.uncommitted.max.bytes`

Số byte chưa commit tối đa trên tất cả các transactional state store của instance ứng dụng này, trước khi kích hoạt commit sớm, bất kể commit.interval.ms. Giới hạn được chia đều cho số stream thread đã cấu hình, cộng thêm global state thread nếu topology có global store. Đặt là -1 để tắt. Mặc định là 67108864 (64 MB).

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `67108864 (64 mebibytes)` |
| Giá trị hợp lệ | `[-1,...]` |
| Mức quan trọng | `low` |

### `upgrade.from`

Cho phép nâng cấp trực tiếp (live upgrade) — và hạ cấp trong một số trường hợp, xem hướng dẫn nâng cấp — theo cách tương thích ngược. Mặc định là `null`. Hãy tham khảo hướng dẫn nâng cấp Kafka Streams để biết cách và thời điểm dùng cấu hình này. Lưu ý rằng khi nâng cấp từ 3.5 lên phiên bản mới hơn thì không bao giờ cần chỉ định cấu hình này, còn việc nâng cấp trực tiếp lên 4.0+ từ 2.3 trở xuống không còn được hỗ trợ, kể cả khi có cấu hình này.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `null` |
| Giá trị hợp lệ | `[null, 2.4, 2.5, 2.6, 2.7, 2.8, 3.0, 3.1, 3.2, 3.3, 3.4, 3.5, 3.6, 3.7, 3.8, 3.9, 4.0, 4.1, 4.2, 4.3]` |
| Mức quan trọng | `low` |

### `window.size.ms`

Đặt kích thước cửa sổ (window size) cho deserializer để tính thời điểm kết thúc cửa sổ.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `windowed.inner.class.serde`

Serializer / deserializer mặc định cho class bên trong (inner class) của một windowed record. Phải hiện thực interface `org.apache.kafka.common.serialization.Serde`. Lưu ý rằng đặt cấu hình này trong ứng dụng KafkaStreams sẽ gây lỗi, vì nó chỉ dành cho client consumer thuần (Plain consumer).

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `windowstore.changelog.additional.retention.ms`

Được cộng thêm vào maintainMs của window để đảm bảo dữ liệu không bị xoá khỏi log quá sớm. Cho phép bù độ lệch đồng hồ (clock drift). Mặc định là 1 ngày.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `86400000 (1 day)` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

---

Trang trước: [Cấu hình Kafka Connect](06-kafka-connect-configs.md) · Trang tiếp theo: [Cấu hình Admin](08-admin-configs.md)

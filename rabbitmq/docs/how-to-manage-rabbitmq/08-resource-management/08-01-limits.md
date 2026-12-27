# Giới hạn và timeout (Limits and Timeouts)

> Nguồn: <https://www.rabbitmq.com/docs/limits>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="introduction"></a>
## Giới thiệu (Introduction)

Hướng dẫn này cho cái nhìn tổng quan về các giới hạn và timeout cấu hình được mà RabbitMQ cung cấp, tiếp theo là các [giới hạn cố định](#hardcoded) không thể thay đổi.

Hướng dẫn này cố ý bỏ qua một số giới hạn cấu hình được thuộc loại nâng cao.

> **Lưu ý (note)**
>
> Trong hướng dẫn này, giới hạn cấu hình được là một thiết lập, đặt qua `rabbitmq.conf`, [metadata](../02-configuration/02-03-vhosts.md#limits) của virtual host, [policy](../04-policies-and-parameters/04-01-policies.md), [operator policy](../04-policies-and-parameters/04-01-policies.md#operator-policies) hoặc bất kỳ cách nào khác, điều khiển số connection, channel, queue, stream hoặc tài nguyên khác do ứng dụng kiểm soát được phép có trong cluster hoặc trên một node cụ thể.
>
> Nhiều giới hạn trong số này được trình bày chi tiết hơn ở các hướng dẫn riêng.

<a id="why"></a>
## Vì sao dùng giới hạn cấu hình được (Why Use Configurable Limits)

Các giao thức nhắn tin và streaming hiện đại, như các giao thức RabbitMQ hỗ trợ, cho nhà phát triển ứng dụng tự do định nghĩa các tài nguyên topology của mình (như queue và stream, exchange, binding, v.v.).

Ứng dụng có thể vô tình làm rò rỉ một số tài nguyên này. Ví dụ, ứng dụng có thể để mở một connection (hoặc channel, session), không dọn các queue hoặc stream không còn cần, v.v.

Giới hạn cấu hình được là cơ chế bảo vệ cho phép người vận hành cluster ngăn các ứng dụng như vậy dùng nhiều tài nguyên đến mức ảnh hưởng tới ứng dụng khác hoặc tới sự ổn định của cluster.

Các rào chắn như vậy đặc biệt quan trọng khi cluster RabbitMQ được cung cấp dưới dạng dịch vụ.

<a id="available-limits"></a>
## Các giới hạn có sẵn (Available Limits)

<a id="per-virtual-host"></a>
### Giới hạn theo virtual host (Per Virtual Host Limits)

[Giới hạn theo virtual host](../02-configuration/02-03-vhosts.md#limits), đúng như tên gọi, áp dụng cho một virtual host cụ thể:

 * Số connection client đồng thời tối đa trong virtual host
 * Số queue và stream tối đa có thể khai báo trong một virtual host

<a id="per-user"></a>
### Giới hạn theo user (Per User Limits)

[Giới hạn theo user](../03-authentication-and-authorization/03-17-user-limits.md) áp dụng cho tài khoản user (username):

 * Số connection client đồng thời tối đa xác thực bằng user đó
 * Số channel đồng thời tối đa được mở trên mọi connection của user

<a id="per-connection"></a>
### Giới hạn theo connection (Per Connection Limits)

Giới hạn theo connection áp dụng cho từng connection của client.

| [Thiết lập `rabbitmq.conf`](../02-configuration/02-00-configure.md) | Kiểu | Mô tả | Mặc định |
|---------|------|-------------|---------|
| `max_channels_per_connection` | số nguyên | Số channel AMQP 0-9-1 tối đa mà client mở được trên một connection. Bảo vệ trước các ứng dụng [rò rỉ channel](../../how-to-use-rabbitmq/05-channels-and-reliability/05-00-channels.md#monitoring). Channel số 0 được dành cho mục đích nội bộ. Dù mặc định là 2047, nên dùng giá trị từ 16 đến 128 cho phần lớn trường hợp. | 2047 |
| `session_max_per_connection` | số nguyên | Số session AMQP 1.0 tối đa trên mỗi connection | 64 |
| `link_max_per_session` | số nguyên | Số link AMQP 1.0 tối đa trên mỗi session | 256 |
| `handshake_timeout` | số nguyên (mili giây) | Thời gian tối đa để hoàn tất handshake AMQP 0-9-1 và AMQP 1.0 | 10000 (10 giây) |
| `ssl_handshake_timeout` | số nguyên (mili giây) | Thời gian tối đa để hoàn tất TLS handshake | 5000 (5 giây) |
| `heartbeat` | số nguyên (giây) | Giá trị [heartbeat timeout](../../how-to-use-rabbitmq/07-protocols/07-04-heartbeats.md) mà server đề xuất khi thương lượng connection | 60 |
| `frame_max` | số nguyên (byte) | Kích thước frame tối đa của AMQP 1.0, AMQP 0-9-1 và [RabbitMQ Stream Protocol](../../how-to-use-rabbitmq/04-streams/04-01-stream.md). **Không nên thay đổi**; hãy dùng mặc định của server và client library. | 131072 (128 KiB) |
| `initial_frame_max` | số nguyên (byte) | Kích thước frame tối đa trước khi thương lượng thông số connection. **Không nên thay đổi**; hãy dùng mặc định của server và client library. | 8192 |

Một số giao thức RabbitMQ hỗ trợ có giới hạn riêng.

<a id="mqtt"></a>
#### MQTT (MQTT)

Connection [MQTT](../../how-to-use-rabbitmq/06-plugins/06-11-mqtt.md) có giới hạn về session expiry interval:

| [Thiết lập `rabbitmq.conf`](../02-configuration/02-00-configure.md) | Kiểu | Mô tả | Mặc định |
|---------|------|-------------|---------|
| `mqtt.max_session_expiry_interval_seconds` | số nguyên (giây) | [Session expiry interval](../../how-to-use-rabbitmq/06-plugins/06-11-mqtt.md#queue-properties-and-arguments) tối đa mà client MQTT yêu cầu được | 86400 (1 ngày) |

<a id="per-channel"></a>
### Giới hạn theo channel (Per Channel Limits)

`consumer_max_per_channel` điều khiển số consumer tối đa có thể đăng ký trên một channel. Thiết lập này bảo vệ trước các ứng dụng rò rỉ consumer.

Mặc định là không giới hạn. Để đặt giới hạn, cấu hình nó trong `rabbitmq.conf`:

```ini
consumer_max_per_channel = 10
```

<a id="per-cluster"></a>
### Giới hạn theo cluster (Per Cluster Limits)

Các thiết lập sau được định nghĩa trong `rabbitmq.conf` nhưng thực tế áp dụng cho cả cluster, vì các thực thể chúng giới hạn được nhân bản trên mọi node.

| [Thiết lập `rabbitmq.conf`](../02-configuration/02-00-configure.md) | Kiểu | Mô tả | Mặc định |
|---------|------|-------------|---------|
| `vhost_max` | số nguyên | Số virtual host tối đa có thể tạo trong cluster | không giới hạn |
| `cluster_exchange_limit` | số nguyên | Số exchange tối đa có thể khai báo trong cluster | không giới hạn |
| `cluster_queue_limit` | số nguyên | Số queue tối đa có thể khai báo trong cluster | không giới hạn |

> **Cảnh báo (warning)**
>
> Vì các thiết lập này có phạm vi toàn cluster nhưng được cấu hình riêng trên từng node bằng file `rabbitmq.conf` của nó, phải đặt cùng một giá trị trên mọi node của cluster.

<a id="per-node"></a>
### Giới hạn theo node (Per Node Limits)

Giới hạn theo node áp dụng cho từng node của cluster. Chúng ảnh hưởng tới mọi virtual host và user.

Do tính chất thô, các giới hạn này thường được dùng làm rào chắn trong môi trường mà cluster RabbitMQ được cung cấp dưới dạng dịch vụ, và người vận hành cluster không biết hoặc không kiểm soát được các ứng dụng đã triển khai làm gì.

Xem thêm: [giới hạn file handle mở](../06-networking/06-01-networking.md#open-file-handle-limit).

| [Thiết lập `rabbitmq.conf`](../02-configuration/02-00-configure.md) | Kiểu | Mô tả | Mặc định |
|---------|------|-------------|---------|
| `consumer_timeout` | số nguyên dương (mili giây) | Quy định [RabbitMQ chờ xác nhận delivery bao lâu](../../how-to-use-rabbitmq/02-consuming-messages/02-00-consumers.md#acknowledgement-timeout) từ consumer | 1800000 (30 phút) |
| `max_connections` | số nguyên | Số connection AMQP 1.0 và AMQP 0-9-1 đồng thời tối đa mà node nhận | không giới hạn |
| `mqtt.max_connections` | số nguyên | Số connection MQTT đồng thời tối đa mà node nhận | không giới hạn |
| `stomp.max_connections` | số nguyên | Số connection STOMP đồng thời tối đa mà node nhận | không giới hạn |
| `channel_max_per_node` | số nguyên | Số channel tối đa trên mọi connection của một node | không giới hạn |
| `ranch_connection_max` | số nguyên | Số connection TCP đồng thời tối đa mà node nhận; gồm cả connection [HTTP API](https://www.rabbitmq.com/docs/http-api-reference) | không giới hạn |
| `stream.max_connections` | số nguyên | Số connection client [RabbitMQ Stream Protocol](../../how-to-use-rabbitmq/04-streams/04-01-stream.md) đồng thời tối đa mà node nhận | không giới hạn |
| `max_message_size` | số nguyên (byte) | Kích thước message tối đa mà client nhắn tin và streaming publish được. Message lớn hơn sẽ bị từ chối. Giá trị tối đa cho phép là 512 MiB. | 16777216 (16 MiB) |
| `management.http.max_body_size` | số nguyên (byte) | Kích thước body request HTTP API tối đa | 20971520 (20 MiB) |

`connection_max` và `channel_max` vẫn được hỗ trợ, lần lượt là bí danh của `max_connections` và `max_channels_per_connection`. Nên dùng tên mới.

<a id="per-queue"></a>
### Giới hạn theo queue (Per Queue Limits)

Có thể cấu hình giới hạn cho từng queue qua [policy](../04-policies-and-parameters/04-01-policies.md):

 * [Giới hạn độ dài queue](../../how-to-use-rabbitmq/03-queues/03-04-maxlength.md): giới hạn số message sẵn sàng hoặc tổng kích thước của chúng. Quorum queue còn tính cả message bị trì hoãn và message đang chờ dead letter at-least-once. Khi chạm giới hạn, message bị bỏ từ đầu queue hoặc các lần publish mới bị từ chối.
 * [TTL của message](../../how-to-use-rabbitmq/03-queues/03-03-ttl.md#per-queue-message-ttl): message trong queue hết hạn sau khoảng thời gian chỉ định.
 * [TTL của queue](../../how-to-use-rabbitmq/03-queues/03-03-ttl.md#queue-ttl): queue tự động bị xóa sau một khoảng thời gian không hoạt động.
 * **Giới hạn số lần giao** ([quorum queue](../../how-to-use-rabbitmq/03-queues/03-01-quorum-queues.md#poison-message-handling)): số lần thử giao tối đa trước khi message bị bỏ hoặc được dead letter. Mặc định là 20 từ RabbitMQ 4.0, còn ở 3.x là không giới hạn. Cấu hình qua khóa policy `delivery-limit` hoặc đối số queue.
 * **Mức ưu tiên** ([priority queue](../../how-to-use-rabbitmq/03-queues/03-07-priority.md)): đối số queue `x-max-priority` định nghĩa mức ưu tiên tối đa (1-255). Nên dùng giá trị từ 1 đến 5 để có hiệu năng tối ưu.

<a id="per-stream"></a>
### Giới hạn theo stream (Per Stream Limits)

Stream có [thiết lập lưu giữ](../../how-to-use-rabbitmq/04-streams/04-00-streams.md#retention) điều khiển việc dữ liệu hết hạn:

 * `max-age`: tuổi tối đa của message trong stream (vd. `7D` là 7 ngày)
 * `max-length-bytes`: tổng kích thước tối đa của stream tính bằng byte

Khi chạm giới hạn lưu giữ, các segment cũ nhất bị loại bỏ. Có thể cấu hình chúng qua [policy](../04-policies-and-parameters/04-01-policies.md) hoặc bằng [đối số stream tùy chọn](../../how-to-use-rabbitmq/04-streams/04-00-streams.md#declaring) lúc khai báo stream.

Xem [hướng dẫn về stream](../../how-to-use-rabbitmq/04-streams/04-00-streams.md) để biết thêm.

<a id="hardcoded"></a>
## Giới hạn cố định (Hardcoded Limits)

Không thể thay đổi các giới hạn dưới đây. Phần lớn chúng giới hạn tài nguyên mà đầu vào do client cung cấp có thể dùng. Trừ khi ghi khác, thao tác vượt giới hạn sẽ thất bại với một lỗi.

Phần lớn giới hạn xuất phát từ đặc tả giao thức không được liệt kê.

<a id="hardcoded-core"></a>
### Message, queue, stream và binding (Messages, Queues, Streams and Bindings)

| Giới hạn | Giá trị |
|-------|-------|
| Giá trị tối đa của `max_message_size` | 512 MiB |
| Kích thước đối số binding, mã hóa dưới dạng table AMQP 0-9-1 | 16 KiB |
| Số wildcard `#` trong một binding key của [topic exchange](../../how-to-use-rabbitmq/01-publishing-messages/01-01-exchanges.md#topic) | 2 |
| Số mục trong mỗi header [`CC` và `BCC`](../../how-to-use-rabbitmq/01-publishing-messages/01-08-sender-selected.md) của AMQP 0-9-1 và trong message annotation `x-cc` của AMQP 1.0 | 64 |
| Đối số queue `x-message-ttl` và `x-expires`, và thuộc tính message `expiration` của AMQP 0-9-1 | 10 năm (315.360.000.000 ms) |
| `x-max-priority` của [classic queue](../../how-to-use-rabbitmq/03-queues/03-07-priority.md#classic-queues) | 255 |
| Mức ưu tiên message của [quorum queue](../../how-to-use-rabbitmq/03-queues/03-07-priority.md#quorum-queues). Giá trị cao hơn được coi là 31 | 0 đến 31 |
| `x-name-prefix` của queue do server đặt tên | 64 byte |
| Số đích [direct reply-to](../../how-to-use-rabbitmq/01-publishing-messages/01-02-direct-reply-to.md) cho mỗi message được publish. Các đích thừa bị bỏ qua | 2 |
| Kích thước segment của [stream](../../how-to-use-rabbitmq/04-streams/04-00-streams.md) (`x-stream-max-segment-size-bytes`) | 4096 byte đến 3.000.000.000 byte |
| Kích thước [Bloom filter của stream](../../how-to-use-rabbitmq/04-streams/04-04-stream-filtering.md) (`x-stream-filter-size-bytes`) | 16 đến 255 byte |

<a id="hardcoded-access-control"></a>
### User, quyền và policy (Users, Permissions and Policies)

| Giới hạn | Giá trị |
|-------|-------|
| Số tag trên mỗi user | 32 |
| Độ dài biểu thức chính quy trong pattern của policy, [quyền](../03-authentication-and-authorization/03-00-access-control.md) hoặc quyền topic | 4096 byte |
| Số bước so khớp mỗi lần đánh giá biểu thức chính quy. Lần so khớp vượt giới hạn được tính là không khớp: kiểm tra quyền thất bại và policy không được áp dụng | 50.000 |

Giới hạn số bước so khớp cũng áp dụng cho truy vấn `match` của [LDAP](../03-authentication-and-authorization/03-14-ldap.md), pattern của federation upstream, JMS topic exchange và bộ lọc `name` của HTTP API.

<a id="hardcoded-amqp091"></a>
### AMQP 0-9-1 (AMQP 0-9-1)

| Giới hạn | Giá trị |
|-------|-------|
| Tên queue, tên exchange, routing key và consumer tag (short string của AMQP 0-9-1) | 255 byte |
| `frame_max` tối thiểu mà client thương lượng được | 8192 byte |
| Số phản hồi mà channel xếp hàng cho client không đọc từ socket của nó. Connection bị đóng khi chạm giới hạn | 4000 phản hồi, hoặc giá trị lớn hơn giữa 32 MiB và hai lần `max_message_size` |

<a id="hardcoded-amqp10"></a>
### AMQP 1.0 (AMQP 1.0)

| Giới hạn | Giá trị |
|-------|-------|
| Số section trên mỗi message | 10.000 |
| Kích thước mã hóa của mỗi section trước phần body của message (header, delivery annotations, message annotations, properties, application properties) | 128 KiB |
| Kích thước mã hóa của array descriptor | 64 byte |
| Kích thước frame trước khi frame `open` được xử lý, gồm cả frame SASL | 8192 byte |
| `idle-time-out` tối thiểu mà client yêu cầu được | 1 giây |
| Số trường trong một [biểu thức lọc theo property](../../how-to-use-rabbitmq/04-streams/04-04-stream-filtering.md#property-filter-expressions) | 16 |
| Độ dài của [biểu thức lọc SQL](../../how-to-use-rabbitmq/04-streams/04-04-stream-filtering.md#sql-filter-expressions) | 4096 ký tự |
| Số token trong một biểu thức lọc SQL | 200 |
| Độ dài giá trị được so khớp bởi pattern `LIKE` chứa `_` hoặc nhiều hơn một `%`. Giá trị dài hơn sẽ không khớp | 4096 byte |
| Số [token trì hoãn](../../how-to-use-rabbitmq/03-queues/03-01-quorum-queues.md#deferred-messages) trên mỗi frame `flow` | 256 |
| Kích thước một token trì hoãn | 256 byte |
| Số message annotation mà [outcome `modified`](../../how-to-use-rabbitmq/07-protocols/07-01-amqp.md#modified-outcome) thêm được vào một message của quorum queue. Các annotation thừa bị bỏ qua | 32 |
| Số request đang xử lý trên mỗi cặp link [quản lý AMQP 1.0](https://www.rabbitmq.com/client-libraries/amqp-client-libraries#topology-management) | 8 |

Biểu thức lọc vượt giới hạn sẽ không được áp dụng, và bị bỏ khỏi frame `attach` mà RabbitMQ gửi để phản hồi.

<a id="hardcoded-mqtt"></a>
### MQTT (MQTT)

| Giới hạn | Giá trị |
|-------|-------|
| Message Expiry Interval. Giá trị lớn hơn bị hạ xuống bằng giới hạn | 10 năm (315.360.000 giây) |
| [QoS](../../how-to-use-rabbitmq/06-plugins/06-11-mqtt.md#qos-2) tối đa | 1 |

<a id="hardcoded-stomp"></a>
### STOMP (STOMP)

| Giới hạn | Giá trị |
|-------|-------|
| Độ dài lệnh của frame | 32 byte |
| Số transaction đang mở trên mỗi connection | 16 |
| Số frame `SEND`, `ACK` và `NACK` trên mỗi transaction | 1024 |
| Số byte body message trên mọi transaction đang mở của một connection. Connection bị đóng khi vượt giới hạn | 128 MiB |
| Header `priority`. Giá trị ngoài khoảng được kéo về biên | 0 đến 255 |

<a id="hardcoded-stream-protocol"></a>
### RabbitMQ Stream Protocol (RabbitMQ Stream Protocol)

| Giới hạn | Giá trị |
|-------|-------|
| Số publisher trên mỗi connection | 256 |
| Số subscription trên mỗi connection | 256 |
| Độ dài publisher reference, tên consumer và offset tracking reference | 255 byte |

<a id="hardcoded-http-api"></a>
### HTTP API (HTTP API)

| Giới hạn | Giá trị |
|-------|-------|
| Kích thước trang (`page_size`) | 500 |
| Số mẫu trên mỗi chuỗi (tham số `*_age` chia cho tham số `*_incr`) với endpoint trả về một đối tượng | 500 |
| Số mẫu trên mỗi chuỗi với endpoint trả về danh sách đối tượng | 60 |
| Độ dài biểu thức chính quy trong bộ lọc `name` (`use_regex=true`) | 1024 byte |
| Kích thước body request khi tạo binding | 5000 byte |
| Memory dùng để giải mã body JSON của request, trừ việc import definition | khoảng 64 MB |

<a id="hardcoded-prometheus"></a>
### Prometheus (Prometheus)

| Giới hạn | Giá trị |
|-------|-------|
| Độ dài tham số truy vấn `queue` | 2000 byte |
| Số bước so khớp biểu thức chính quy `queue` trên mỗi queue. Queue vượt giới hạn bị bỏ khỏi phản hồi | 2000 |

<a id="hardcoded-oauth2"></a>
### OAuth 2 (OAuth 2)

| Giới hạn | Giá trị |
|-------|-------|
| Số scope trên mỗi token | 2048 |
| Độ dài pattern scope dạng biểu thức chính quy | 2048 byte |
| Số bước so khớp trên mỗi pattern scope dạng biểu thức chính quy. Lần so khớp vượt giới hạn được tính là không khớp | 10.000 |

<a id="hardcoded-shovels-federation"></a>
### Shovel và federation (Shovels and Federation)

| Giới hạn | Giá trị |
|-------|-------|
| Độ dài URI | 64 KiB |
| Tham số truy vấn URI [`connection_timeout`](https://www.rabbitmq.com/docs/uri-query-parameters) | 180 giây |
| Kích thước file chứng chỉ và khóa TLS được tham chiếu trong URI | 4 MiB |
| [`max-hops`](../../how-to-use-rabbitmq/06-plugins/06-05-federation-reference.md) của federation upstream | 32767 |
| Giá trị tối thiểu của thiết lập shovel [`src-delete-after-duration`](../../how-to-use-rabbitmq/06-plugins/06-07-shovel-dynamic.md) | 15 giây |

<a id="hardcoded-exchange-plugins"></a>
### Plugin loại exchange (Exchange Type Plugins)

| Giới hạn | Giá trị |
|-------|-------|
| Độ sâu lồng nhau của selector trong [JMS topic exchange](../../how-to-use-rabbitmq/01-publishing-messages/01-01-exchanges.md#jms-topic-exchange) | 16 |
| Số chữ số trong một hằng số của selector JMS topic exchange | 100 |
| Độ dài pattern `LIKE` của JMS topic exchange sau khi chuyển thành biểu thức chính quy | 4096 byte |
| Trọng số binding của consistent hashing exchange | 10.000 |
| Khóa policy `shards-per-node` của plugin sharding | 4096 |

# Publisher (Publishers)

> Nguồn: <https://www.rabbitmq.com/docs/publishers>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="overview"></a>
## Tổng quan (Overview)

Hướng dẫn này trình bày nhiều chủ đề liên quan đến publisher:

- [Những điều cơ bản](#basics)
- [Vòng đời của publisher](#lifecycle)
- [Khác biệt giữa các giao thức](#protocols)
- [Thuộc tính của message](#message-properties) và metadata khi giao message
- Các chủ đề về [an toàn dữ liệu phía publisher](#data-safety) (khôi phục connection, publisher confirm)
- [Xử lý exception](#exception-handling)
- [Ảnh hưởng của cảnh báo tài nguyên](#alarms)
- [Xử lý message không định tuyến được](#unroutable)
- Các [metric](#metrics) liên quan đến publisher
- [Lưu ý về xử lý đồng thời](#concurrency)
- Cách [tạm thời chặn mọi publisher](#disable-publishing)
- Cách [khắc phục các sự cố thường gặp](#troubleshooting) với publisher

và nhiều nội dung khác.

Hướng dẫn tập trung vào AMQP 0-9-1 và nêu những khác biệt chính so với các giao thức khác mà RabbitMQ hỗ trợ: AMQP 1.0, MQTT và STOMP.

<a id="terminology"></a>
## Thuật ngữ (Terminology)

Thuật ngữ "publisher" mang nghĩa khác nhau tùy ngữ cảnh. Nói chung, trong lĩnh vực messaging, publisher (còn gọi là "producer") là một ứng dụng (hoặc một instance của ứng dụng) publish (tạo ra) message. Cùng ứng dụng đó cũng có thể tiêu thụ message, tức là đồng thời đóng vai trò [consumer](../02-consuming-messages/02-00-consumers.md).

Các giao thức messaging còn có khái niệm đăng ký nhận message lâu dài. Một thuật ngữ thường dùng để chỉ thực thể này là subscription, một thuật ngữ khác là consumer. Các giao thức mà RabbitMQ hỗ trợ dùng cả hai, nhưng tài liệu RabbitMQ thường ưu tiên từ consumer.

<a id="basics"></a>
## Những điều cơ bản (The Basics)

RabbitMQ là một message broker. Nó nhận message từ publisher, định tuyến chúng và, nếu có queue để định tuyến tới, lưu message lại chờ tiêu thụ hoặc giao ngay cho consumer nếu có.

Publisher publish tới một đích, và loại đích này khác nhau tùy giao thức:

- Trong AMQP 0-9-1, publisher publish tới [exchange](./01-01-exchanges.md).
- Trong AMQP 1.0, việc publish diễn ra trên một link.
- Trong [MQTT](../06-plugins/06-11-mqtt.md), publisher publish tới topic.
- [STOMP](../06-plugins/06-09-stomp.md) hỗ trợ nhiều loại đích: topic, queue và exchange của AMQP 0-9-1.

Phần [khác biệt giữa các giao thức](#protocols) trình bày chi tiết hơn.

Message được publish phải được định tuyến tới một queue (topic, v.v.). Queue (topic) đó có thể đang có [consumer](../02-consuming-messages/02-00-consumers.md) trực tuyến. Khi message được định tuyến thành công tới queue và có consumer trực tuyến [có thể nhận thêm message](../05-channels-and-reliability/05-02-confirms.md), message sẽ được gửi tới consumer đó.

Nếu cố publish tới một queue (topic) không tồn tại, sẽ có exception ở cấp channel với mã `404 Not Found`, và channel đang dùng sẽ bị đóng.

<a id="lifecycle"></a>
### Vòng đời của publisher (Publisher Lifecycle)

Publisher thường sống lâu: trong suốt vòng đời, một publisher publish nhiều message. Mở một connection hoặc channel (session) chỉ để publish một message là không tối ưu.

Publisher thường mở connection khi ứng dụng khởi động, và thường tồn tại lâu bằng connection, thậm chí bằng cả thời gian chạy của ứng dụng.

Publisher cũng có thể linh động hơn: bắt đầu publish để phản ứng với một sự kiện hệ thống rồi dừng khi không còn cần nữa. Điều này phổ biến với các WebSocket client dùng qua plugin [Web STOMP](../06-plugins/06-10-web-stomp.md) và [Web MQTT](../06-plugins/06-12-web-mqtt.md), các client di động, v.v.

<a id="protocols"></a>
## Khác biệt giữa các giao thức (Protocol Differences)

Quá trình publish message khá giống nhau ở mọi giao thức mà RabbitMQ hỗ trợ. Cả bốn giao thức đều cho phép publish một message có payload (body) cùng một hoặc nhiều thuộc tính (header).

Cả bốn cũng hỗ trợ [cơ chế xác nhận](../05-channels-and-reliability/05-02-confirms.md) cho publisher. Nhờ đó ứng dụng theo dõi được message nào đã hoặc chưa được broker chấp nhận, rồi publish tiếp lô sau hoặc thử lại lô hiện tại.

Khác biệt thường nằm ở thuật ngữ nhiều hơn là ngữ nghĩa. [Thuộc tính của message](#message-properties) cũng khác nhau giữa các giao thức.

### AMQP 0-9-1

Trong AMQP 0-9-1, việc publish diễn ra trên một [channel](../05-channels-and-reliability/05-00-channels.md) tới một exchange. Exchange dùng topology định tuyến được thiết lập bằng cách khai báo binding giữa một hoặc nhiều queue với exchange, hoặc giữa [exchange nguồn và exchange đích](./01-06-e2e.md). Message được định tuyến thành công sẽ được lưu trong [queue](../03-queues/03-00-queues.md).

Vai trò của từng thực thể được trình bày trong [hướng dẫn khái niệm AMQP 0-9-1](https://www.rabbitmq.com/tutorials/amqp-concepts).

[Publisher confirm](../05-channels-and-reliability/05-02-confirms.md) là cơ chế xác nhận dành cho publisher.

Một số loại lỗi publisher thường gặp được xử lý bằng các tính năng khác nhau của giao thức:

- Publish tới một exchange không tồn tại gây ra [lỗi channel](../05-channels-and-reliability/05-00-channels.md). Channel bị đóng, không thể publish (hay thực hiện thao tác nào khác) trên đó nữa.
- Khi message không thể định tuyến tới queue nào (ví dụ vì exchange đích không có binding) và publisher đặt thuộc tính `mandatory` là `false` (mặc định), message bị loại bỏ hoặc được publish lại tới [alternate exchange](./01-07-ae.md) nếu có.
- Khi message không thể định tuyến tới queue nào và publisher đặt `mandatory` là `true`, message được trả lại cho publisher. Publisher phải thiết lập handler cho message bị trả lại để xử lý (ví dụ ghi log lỗi hoặc thử lại với exchange khác).

### AMQP 1.0

Trong AMQP 1.0, việc publish diễn ra trong ngữ cảnh của một link.

### MQTT

Trong MQTT, message được publish trên một connection tới một topic. Tiến trình connection MQTT phía server định tuyến message qua [topic exchange](https://www.rabbitmq.com/tutorials/amqp-concepts#exchange-topic) tới các [queue](../03-queues/03-00-queues.md).

Khi publisher chọn QoS 1, RabbitMQ xác nhận message đã publish bằng một [gói PUBACK](https://docs.oasis-open.org/mqtt/mqtt/v5.0/os/mqtt-v5.0-os.html#_Toc3901121).

Publisher có thể gợi ý cho server rằng message publish lên topic phải được [giữ lại (retained)](https://docs.oasis-open.org/mqtt/mqtt/v5.0/os/mqtt-v5.0-os.html#_Toc3901104), tức là lưu để giao cho các subscriber mới sau này. Mỗi topic chỉ giữ lại được message publish gần nhất.

Gói PUBACK của MQTT 5.0 có [mã lý do (reason code)](https://docs.oasis-open.org/mqtt/mqtt/v5.0/os/mqtt-v5.0-os.html#_Toc3901124) cho publisher biết việc publish có thành công hay không. Các mã mà RabbitMQ trả về gồm:

- `0 - Success`: **tất cả** queue mà message được định tuyến tới đều đã chấp nhận message.
- `16 - No matching subscribers`: RabbitMQ không thể định tuyến message tới queue nào (vì topic exchange không có binding).
- `131 - Implementation specific error`: RabbitMQ từ chối message (ví dụ khi classic queue đích không khả dụng).

Trong MQTT 3.1 và 3.1.1, ngoài việc đóng connection, server không có cơ chế nào để báo lỗi publish cho client.

Xem thêm hướng dẫn [MQTT](../06-plugins/06-11-mqtt.md) và [MQTT-over-WebSockets](../06-plugins/06-12-web-mqtt.md).

### STOMP

STOMP client publish trên một connection tới một hoặc nhiều đích. Với RabbitMQ, các đích này có thể có ngữ nghĩa khác nhau.

STOMP có cách để server [báo lỗi xử lý message](http://stomp.github.io/stomp-specification-1.2.html#SEND) về cho publisher. Biến thể của [xác nhận cho publisher](../05-channels-and-reliability/05-02-confirms.md) trong STOMP gọi là [receipt](http://stomp.github.io/stomp-specification-1.2.html#RECEIPT), một tính năng mà [client bật khi publish](http://stomp.github.io/stomp-specification-1.2.html#Standard_Headers).

Xem thêm [hướng dẫn STOMP](../06-plugins/06-09-stomp.md), [STOMP-over-WebSockets](../06-plugins/06-10-web-stomp.md) và [đặc tả STOMP 1.2](http://stomp.github.io/stomp-specification-1.2.html).

<a id="routing"></a>
## Định tuyến (Routing)

### AMQP 0-9-1

Trong AMQP 0-9-1, exchange thực hiện việc định tuyến. Exchange là các bảng định tuyến có tên, và mỗi mục trong bảng gọi là một binding. Xem chi tiết trong [hướng dẫn khái niệm AMQP 0-9-1](https://www.rabbitmq.com/tutorials/amqp-concepts).

Có một số loại exchange dựng sẵn:

- Topic
- Fanout
- Direct (bao gồm cả default exchange)
- Headers

Ba loại đầu được trình bày kèm ví dụ trong [các bài tutorial](https://www.rabbitmq.com/tutorials).

[Plugin](../06-plugins/06-00-plugins.md) có thể cung cấp thêm các loại exchange khác. [Consistent hashing exchange](https://github.com/rabbitmq/rabbitmq-consistent-hash-exchange/), [random routing exchange](https://github.com/rabbitmq/rabbitmq-random-exchange/) và [internal event exchange](https://github.com/rabbitmq/rabbitmq-event-exchange/) là các plugin exchange đi kèm RabbitMQ. Như mọi plugin, chúng phải được bật trước khi dùng.

<a id="unroutable"></a>
## Xử lý message không định tuyến được (Unroutable Message Handling)

Client có thể cố publish message tới những đích (exchange, topic, queue) không tồn tại. Phần này trình bày cách từng giao thức xử lý các trường hợp đó.

RabbitMQ thu thập và cung cấp các [metric](#metrics) giúp phát hiện publisher đang publish message không định tuyến được.

### AMQP 0-9-1

Khi message không thể định tuyến tới queue nào (ví dụ vì exchange đích không có binding) và publisher đặt thuộc tính `mandatory` là `false` (mặc định), message bị loại bỏ hoặc được publish lại tới [alternate exchange](./01-07-ae.md) nếu có.

Khi message không thể định tuyến tới queue nào và publisher đặt `mandatory` là `true`, message được trả lại cho publisher. Publisher phải thiết lập handler cho message bị trả lại để xử lý (ví dụ ghi log lỗi hoặc thử lại với exchange khác).

[Alternate Exchange](./01-07-ae.md) là tính năng của exchange AMQP 0-9-1 cho phép client xử lý những message mà exchange không định tuyến được (do không có queue nào được bind hoặc không có binding khớp). Ví dụ điển hình là phát hiện client vô tình hay cố ý publish message không định tuyến được, hoặc ngữ nghĩa định tuyến kiểu "nếu không thì" (or else): một số message được xử lý riêng, phần còn lại do một handler chung xử lý.

### MQTT

Publish tới một topic mới sẽ thiết lập một queue cho topic đó. Các tổ hợp topic/mức QoS khác nhau dùng các queue khác nhau với thuộc tính khác nhau. Vì vậy publisher và consumer phải dùng cùng mức QoS.

### STOMP

STOMP hỗ trợ nhiều loại đích, trong đó có loại giả định topology đã tồn tại sẵn.

- `/topic`: publish tới topic chưa từng có consumer thì message bị loại bỏ. Subscriber đầu tiên của topic sẽ khai báo queue cho nó.
- `/exchange`: exchange đích phải tồn tại, nếu không server báo lỗi.
- `/amq/queue`: queue đích phải tồn tại, nếu không server báo lỗi.
- `/queue`: publish tới queue không tồn tại sẽ tạo queue đó.
- `/temp-queue`: publish tới queue tạm không tồn tại sẽ tạo queue đó.

### Metric (Metrics)

Có một metric dành cho message bị loại bỏ vì không định tuyến được:

![Metric của message không định tuyến được](https://raw.githubusercontent.com/rabbitmq/rabbitmq-website/main/docs/publishers/mgmt-ui-unroutable-message-metrics.png)

Trong ví dụ trên, mọi message được publish đều bị loại bỏ vì không định tuyến được (và không phải mandatory).

<a id="message-properties"></a>
## Thuộc tính của message (Message Properties)

### AMQP 0-9-1

Mỗi lần giao message kết hợp metadata của message với thông tin giao. Các client library có cách truy cập những thuộc tính này hơi khác nhau. Thông thường, handler nhận message truy cập được một cấu trúc dữ liệu delivery.

Các thuộc tính sau là thông tin về việc giao và định tuyến. Chúng không hẳn là thuộc tính của message, và do RabbitMQ đặt lúc định tuyến và giao:

| Thuộc tính | Kiểu | Mô tả |
|---|---|---|
| Delivery tag | Số nguyên dương | Định danh của lần giao, xem [Confirms](../05-channels-and-reliability/05-02-confirms.md). |
| Redelivered | Boolean | Là `true` nếu message này trước đó đã được [giao và đưa lại vào queue](../05-channels-and-reliability/05-02-confirms.md#consumer-nacks-requeue) |
| Exchange | String | Exchange đã định tuyến message này |
| Routing key | String | Routing key mà publisher đã dùng |
| Consumer tag | String | Định danh của consumer (subscription) |

Dưới đây là các thuộc tính của message. Hầu hết là tùy chọn và do publisher đặt lúc publish:

| Thuộc tính | Kiểu | Mô tả | Bắt buộc? |
|---|---|---|---|
| Delivery mode | Enum (1 hoặc 2) | 2 là "persistent", 1 là "transient". Một số client library thể hiện thuộc tính này dưới dạng boolean hoặc enum. | Có |
| Type | String | Loại message do ứng dụng quy định, ví dụ "orders.created" | Không |
| Headers | Map (string => any) | Map header tùy ý, tên header là chuỗi | Không |
| Content type | String | Kiểu nội dung, ví dụ "application/json". Ứng dụng dùng, phần lõi RabbitMQ không dùng | Không |
| Content encoding | String | Kiểu mã hóa nội dung, ví dụ "gzip". Ứng dụng dùng, phần lõi RabbitMQ không dùng | Không |
| Message ID | String | ID tùy ý của message | Không |
| Correlation ID | String | Giúp ghép request với response, xem [tutorial 6](https://www.rabbitmq.com/tutorials) | Không |
| Reply To | String | Chứa tên queue nhận response, xem [tutorial 6](https://www.rabbitmq.com/tutorials) | Không |
| Expiration | String | [TTL của từng message](../03-queues/03-03-ttl.md) | Không |
| Timestamp | Timestamp | Mốc thời gian do ứng dụng cung cấp | Không |
| User ID | String | ID người dùng, [được xác thực](./01-09-validated-user-id.md) nếu có đặt | Không |
| App ID | String | Tên ứng dụng | Không |

#### Loại message (Message Types)

Thuộc tính type là một chuỗi tùy ý giúp các ứng dụng cho nhau biết đây là loại message gì. Publisher đặt nó lúc publish. Giá trị có thể là bất kỳ chuỗi nào thuộc nghiệp vụ mà publisher và consumer đã thống nhất.

RabbitMQ không kiểm tra cũng không dùng trường này. Nó tồn tại để ứng dụng và plugin sử dụng và diễn giải.

Trong thực tế, các loại message thường tự nhiên chia thành nhóm. Quy ước đặt tên phân tách bằng dấu chấm khá phổ biến (dù RabbitMQ hay client không yêu cầu), ví dụ `orders.created`, `logs.line` hoặc `profiles.image.changed`.

Nếu consumer nhận được message thuộc loại không biết, rất nên ghi log các sự kiện đó để dễ khắc phục sự cố.

#### Kiểu nội dung và mã hóa (Content Type and Encoding)

Các trường content type (kiểu MIME) và content encoding cho phép publisher thông báo consumer nên deserialize và giải mã payload như thế nào.

RabbitMQ không kiểm tra cũng không dùng các trường này. Chúng tồn tại để ứng dụng và plugin sử dụng và diễn giải.

Ví dụ, message có payload JSON [nên dùng `application/json`](http://www.ietf.org/rfc/rfc4627.txt). Nếu payload được nén bằng thuật toán LZ77 (GZip), content encoding nên là `gzip`.

Có thể chỉ định nhiều kiểu mã hóa, phân tách bằng dấu phẩy.

<a id="data-safety"></a>
## Xác nhận cho publisher (Confirms) và an toàn dữ liệu (Publisher Acknowledgements (Confirms) and Data Safety)

Bảo đảm an toàn dữ liệu là trách nhiệm chung của ứng dụng, client library và các node trong cluster RabbitMQ. Phần này trình bày một số chủ đề liên quan.

Mạng có thể hỏng theo những cách không dễ thấy, và việc phát hiện một số lỗi [cần thời gian](../07-protocols/07-04-heartbeats.md). Vì vậy, client đã ghi một hoặc nhiều frame giao thức (ví dụ một message được publish) vào socket không thể cho rằng message đã tới server và được xử lý thành công. Message có thể đã mất trên đường đi hoặc tới rất trễ.

Để khắc phục, [cơ chế xác nhận phía publisher](../05-channels-and-reliability/05-02-confirms.md#publisher-confirms) đã được phát triển. Nó mô phỏng [cơ chế acknowledgement của consumer](../05-channels-and-reliability/05-02-confirms.md#consumer-acknowledgements) vốn đã có trong giao thức.

<a id="publisher-confirm-strategies"></a>
### Các chiến lược dùng publisher confirm (Strategies for Using Publisher Confirms)

[Publisher confirm](../05-channels-and-reliability/05-02-confirms.md#publisher-confirms) giúp lập trình viên theo dõi message nào đã được RabbitMQ chấp nhận thành công. Có một số chiến lược thường dùng:

- Publish từng message và dùng streaming confirm (các thành phần API bất đồng bộ: handler cho sự kiện confirm, future/promise, v.v.)
- Publish một lô message rồi chờ mọi confirm còn lại
- Publish từng message và chờ nó được confirm rồi mới publish tiếp. Cách này rất không được khuyến khích vì ảnh hưởng xấu tới thông lượng của publisher

Các chiến lược khác nhau ở ảnh hưởng tới thông lượng và độ dễ dùng.

#### Streaming confirm (Streaming Confirms)

Hầu hết client library có cách để lập trình viên xử lý từng confirm khi nó từ server về. Các confirm đến bất đồng bộ. Vì publish trong AMQP 0-9-1 vốn cũng bất đồng bộ, cách này cho phép publish an toàn với chi phí phụ rất nhỏ. Thuật toán thường như sau:

- Bật publisher confirm trên channel
- Với mỗi message được publish, thêm một mục vào map, ánh xạ số thứ tự hiện tại tới message
- Khi nhận ack dương, xóa mục đó
- Khi nhận ack âm (nack), xóa mục đó và lên lịch publish lại message (hoặc cách xử lý phù hợp khác)

Trong RabbitMQ Java client, handler confirm được cung cấp qua interface [ConfirmCallback](https://rabbitmq.github.io/rabbitmq-java-client/api/current/com/rabbitmq/client/ConfirmCallback.html) và [ConfirmListener](https://rabbitmq.github.io/rabbitmq-java-client/api/current/com/rabbitmq/client/ConfirmListener.html). Phải [thêm vào channel](https://rabbitmq.github.io/rabbitmq-java-client/api/current/com/rabbitmq/client/Channel.html#addConfirmListener(com.rabbitmq.client.ConfirmCallback,com.rabbitmq.client.ConfirmCallback)) một hoặc nhiều listener.

#### Publish theo lô (Batch Publishing)

Chiến lược này publish từng lô message và chờ cả lô được confirm. Việc thử lại cũng thực hiện theo lô.

- Bật publisher confirm trên channel
- Với mỗi lô được publish, chờ mọi confirm còn lại
- Khi mọi confirm đều dương, publish lô tiếp theo
- Nếu có confirm âm hoặc hết thời gian chờ, publish lại cả lô hoặc chỉ các message liên quan

Một số client có sẵn API tiện lợi để chờ mọi confirm còn lại. Ví dụ, Java client có [Channel#waitForConfirms(timeout)](https://rabbitmq.github.io/rabbitmq-java-client/api/current/com/rabbitmq/client/Channel.html#waitForConfirms(long)).

Vì phải chờ confirm, cách này ảnh hưởng xấu tới thông lượng của publisher. Lô càng lớn thì ảnh hưởng càng nhỏ.

#### Publish rồi chờ (Publish-and-Wait)

Có thể coi chiến lược này là một anti-pattern, được ghi lại chủ yếu cho đầy đủ. Nó publish một message rồi chờ ngay xác nhận tương ứng. Có thể xem đây là publish theo lô với kích thước lô bằng một.

Cách này **ảnh hưởng xấu rất đáng kể tới thông lượng** và không được khuyến nghị.

<a id="connection-recovery"></a>
### Khôi phục sau lỗi connection (Recovery from Connection Failures)

Kết nối mạng giữa client và các node RabbitMQ có thể hỏng. Cách ứng dụng xử lý những lỗi này ảnh hưởng trực tiếp tới an toàn dữ liệu của toàn hệ thống.

Một số client RabbitMQ hỗ trợ tự động khôi phục connection và topology (queue, exchange, binding và consumer), ví dụ Java, .NET và Bunny.

Các client khác không có sẵn tính năng này nhưng có ví dụ hướng dẫn lập trình viên tự triển khai việc khôi phục.

Với nhiều ứng dụng, quá trình tự động khôi phục gồm các bước:

1. Kết nối lại tới một node có thể truy cập
2. Khôi phục các listener của connection
3. Mở lại các channel
4. Khôi phục các listener của channel
5. Khôi phục thiết lập `basic.qos`, publisher confirm và transaction của channel

Sau khi connection và channel được khôi phục, việc khôi phục topology có thể bắt đầu. Nó gồm các thao tác sau, thực hiện cho từng channel:

1. Khai báo lại exchange (trừ các exchange định nghĩa sẵn)
2. Khai báo lại queue
3. Khôi phục mọi binding
4. Khôi phục mọi consumer

<a id="exception-handling"></a>
### Xử lý exception (Exception Handling)

Nói chung publisher có thể gặp hai loại exception:

- Exception I/O mạng do ghi thất bại hoặc hết thời gian chờ
- Hết thời gian chờ nhận [xác nhận](#data-safety)

Lưu ý rằng "exception" ở đây nghĩa là lỗi nói chung. Một số ngôn ngữ không có exception, nên client ở đó báo lỗi theo cách khác. Phần thảo luận và khuyến nghị này áp dụng như nhau cho hầu hết client library và ngôn ngữ lập trình.

Loại thứ nhất có thể xảy ra ngay khi ghi hoặc sau một độ trễ nhất định, vì một số lỗi I/O (ví dụ do nghẽn mạng hoặc tỉ lệ mất gói cao) [cần thời gian để phát hiện](../07-protocols/07-04-heartbeats.md). Có thể publish tiếp sau khi [connection được khôi phục](#connection-recovery), nhưng nếu connection bị chặn do cảnh báo, mọi lần thử sau đó đều thất bại cho tới khi cảnh báo được gỡ. Xem chi tiết ở phần [Ảnh hưởng của cảnh báo tài nguyên](#alarms).

Loại thứ hai chỉ xảy ra khi lập trình viên có đặt timeout. Giá trị timeout hợp lý cho ứng dụng do lập trình viên quyết định. Nó không nên thấp hơn [heartbeat timeout](../07-protocols/07-04-heartbeats.md) đang có hiệu lực.

<a id="alarms"></a>
## Ảnh hưởng của cảnh báo tài nguyên (Effects of Resource Alarms)

Khi một node trong cluster đang có [cảnh báo tài nguyên](../../how-to-manage-rabbitmq/08-resource-management/08-03-alarms.md), mọi connection trong cluster cố publish message đều bị chặn cho tới khi tất cả cảnh báo trên toàn cluster được gỡ.

Khi một connection bị chặn, dữ liệu nó gửi thêm sẽ không được đọc, phân tích hay xử lý. Khi connection được bỏ chặn, việc xử lý toàn bộ lưu lượng của client tiếp tục trở lại.

Các client AMQP 0-9-1 tương thích sẽ được [thông báo](../../how-to-manage-rabbitmq/08-resource-management/08-03-alarms.md#client-notifications) khi bị chặn và bỏ chặn.

Thao tác ghi trên connection bị chặn sẽ hết thời gian chờ hoặc thất bại với exception I/O khi ghi.

<a id="metrics"></a>
## Metric (Metrics)

[Thu thập metric và giám sát](../../how-to-monitor-rabbitmq/monitoring.md) quan trọng với publisher như với mọi ứng dụng hay thành phần khác. Một số metric do RabbitMQ thu thập đặc biệt đáng quan tâm với publisher:

- Tốc độ message gửi đi
- Tốc độ [publisher confirm](#data-safety)
- Tốc độ [connection churn](../07-protocols/07-02-connections.md#monitoring) (connection đóng/mở liên tục)
- Tốc độ [channel churn](../05-channels-and-reliability/05-00-channels.md#monitoring)
- Tốc độ message bị loại bỏ vì không định tuyến được
- Tốc độ message bị trả lại vì không định tuyến được

Tốc độ publish và confirm thì khá dễ hiểu. Các tốc độ churn quan trọng vì chúng giúp phát hiện ứng dụng dùng connection hoặc channel không tối ưu, dẫn tới tốc độ publish kém và lãng phí tài nguyên.

Tốc độ message không định tuyến được giúp phát hiện ứng dụng publish message không thể tới queue nào. Đây có thể là dấu hiệu cấu hình sai.

Client library cũng có thể thu thập metric, ví dụ [RabbitMQ Java client](https://www.rabbitmq.com/client-libraries/java-api-guide#metrics). Những metric này cho thấy chi tiết về kiến trúc riêng của ứng dụng (ví dụ thành phần nào publish message không định tuyến được) mà node RabbitMQ không thể tự suy ra.

<a id="concurrency"></a>
## Lưu ý về xử lý đồng thời (Concurrency Considerations)

Các vấn đề đồng thời phụ thuộc vào cách cài đặt của từng client library, nhưng có thể đưa ra vài khuyến nghị chung. Nói chung, nên tránh publish trên một "ngữ cảnh publish" dùng chung (channel trong AMQP 0-9-1, connection trong STOMP, session trong AMQP 1.0, v.v.) và coi đó là không an toàn.

Làm vậy có thể khiến các frame dữ liệu bị đóng khung sai trên đường truyền, dẫn tới connection bị đóng.

Khi một ứng dụng có ít publisher đồng thời, giải pháp tối ưu là dùng một thread (hoặc tương đương) cho mỗi publisher. Khi có nhiều (chẳng hạn hàng trăm hoặc hàng nghìn), hãy dùng thread pool.

<a id="disable-publishing"></a>
## Tạm thời chặn việc publish (Temporarily Blocking Publishing)

Có thể chặn mọi hoạt động publish trong cluster bằng cách đặt [memory high watermark](../../how-to-manage-rabbitmq/08-resource-management/08-04-memory.md) về `0`, khiến [cảnh báo tài nguyên](../../how-to-manage-rabbitmq/08-resource-management/08-03-alarms.md) kích hoạt ngay:

```bash
rabbitmqctl set_vm_memory_high_watermark 0
```

<a id="troubleshooting"></a>
## Khắc phục sự cố với publisher (Troubleshooting Publishers)

Phần này trình bày một số sự cố thường gặp với publisher, cách nhận biết và xử lý. Lỗi trong hệ thống phân tán có [muôn hình vạn trạng](../05-channels-and-reliability/05-01-reliability.md), nên danh sách này không đầy đủ.

### Lỗi kết nối (Connectivity Failures)

Như mọi client, publisher trước hết phải [kết nối](../07-protocols/07-02-connections.md) và xác thực thành công.

Các sự cố kết nối có thể xảy ra khá đa dạng và có [hướng dẫn riêng](../../how-to-manage-rabbitmq/06-networking/06-03-troubleshooting-networking.md).

### Xác thực và phân quyền (Authentication and Authorisation)

Như mọi client, publisher có thể xác thực thất bại, hoặc không có quyền truy cập virtual host đích hay publish tới exchange đích.

RabbitMQ [ghi log](../../how-to-manage-rabbitmq/02-configuration/02-02-logging.md) những lỗi này ở mức error.

Xem các phần khắc phục sự cố [xác thực](../../how-to-manage-rabbitmq/03-authentication-and-authorization/03-00-access-control.md#troubleshooting-authn) và [phân quyền](../../how-to-manage-rabbitmq/03-authentication-and-authorization/03-00-access-control.md#troubleshooting-authz) trong [hướng dẫn Access Control](../../how-to-manage-rabbitmq/03-authentication-and-authorization/03-00-access-control.md).

### Connection đóng/mở liên tục (Connection Churn)

Một số ứng dụng mở connection mới cho mỗi message được publish. Cách này rất kém hiệu quả và không đúng với thiết kế của các giao thức messaging. Có thể [phát hiện tình trạng này bằng metric của connection](../07-protocols/07-02-connections.md#monitoring).

Hãy ưu tiên connection sống lâu khi có thể.

### Gián đoạn connection (Connection Interruption)

Kết nối mạng có thể hỏng. Một số client library hỗ trợ tự động khôi phục connection và topology, số khác giúp dễ dàng triển khai việc khôi phục trong code ứng dụng.

Khi connection bị ngắt, không message nào được publish đi, và client cũng không xếp chúng vào hàng đợi nội bộ (trì hoãn). Ngoài ra, những message đã được serialize và ghi vào socket trước đó không chắc tới được node đích. Vì vậy, với publisher cần publish tin cậy và an toàn dữ liệu, việc [dùng Publisher Confirm](../05-channels-and-reliability/05-02-confirms.md) để theo dõi message nào đã được RabbitMQ xác nhận là **cực kỳ quan trọng**. Message chưa được confirm nên được coi là chưa giao sau một khoảng thời gian. Có thể publish lại chúng nếu điều đó an toàn với ứng dụng. Nội dung này có trong [tutorial 7](https://www.rabbitmq.com/tutorials) và phần [An toàn dữ liệu](#data-safety) của hướng dẫn này.

Xem chi tiết tại [Recovery from Network Connection Failures](../07-protocols/07-02-connections.md#automatic-recovery).

### Sự cố định tuyến (Routing Issues)

Publisher có thể đã kết nối, xác thực và được cấp quyền publish tới exchange (topic, đích), nhưng message vẫn không được định tuyến tới queue hay consumer nào. Nguyên nhân có thể là:

- Cấu hình không khớp giữa các ứng dụng, ví dụ topic của publisher và consumer không trùng nhau
- Publisher cấu hình sai (exchange, topic, routing key không đúng như mong muốn)
- Với AMQP 0-9-1, exchange đích thiếu [binding](https://www.rabbitmq.com/tutorials/amqp-concepts)
- Đang có cảnh báo tài nguyên: xem phần bên dưới
- Kết nối mạng đã hỏng và client không khôi phục: xem phần bên trên

Kiểm tra topology và metric thường giúp nhanh chóng khoanh vùng vấn đề. Ví dụ, trang của từng exchange trong [management UI](../06-plugins/06-01-management.md) cho biết có message đi vào hay không (tốc độ vào lớn hơn 0) và exchange có những binding nào.

Trong ví dụ sau, exchange không có binding nên message không được định tuyến đi đâu cả:

![Một exchange không có binding](https://raw.githubusercontent.com/rabbitmq/rabbitmq-website/main/docs/publishers/mgmt-ui-exchange-without-bindings.png)

Cũng có thể liệt kê binding bằng [rabbitmq-diagnostics](../../how-to-manage-rabbitmq/01-cli/01-00-cli.md):

```ini
# note that the implicit default exchange bindings won't
# be listed as of RabbitMQ 3.8
rabbitmq-diagnostics list_bindings --vhost "/"
=> Listing bindings for vhost /...
```

Trong ví dụ trên, lệnh không trả về kết quả nào.

Từ RabbitMQ 3.8, có metric mới cho message bị loại bỏ vì không định tuyến được:

![Metric của message không định tuyến được](https://raw.githubusercontent.com/rabbitmq/rabbitmq-website/main/docs/publishers/mgmt-ui-unroutable-message-metrics.png)

Trong ví dụ trên, mọi message được publish đều bị loại bỏ vì không định tuyến được (và không phải mandatory). Xem phần [Xử lý message không định tuyến được](#unroutable).

[Metric của toàn cluster và của connection](../../how-to-monitor-rabbitmq/monitoring.md) cùng log của server giúp nhận ra cảnh báo tài nguyên đang có hiệu lực.

### Cảnh báo tài nguyên (Resource Alarms)

Khi có cảnh báo tài nguyên, mọi connection đang publish đều bị chặn cho tới khi cảnh báo được gỡ. Client có thể chọn [nhận thông báo](./01-05-connection-blocked.md) khi bị chặn. Xem thêm [hướng dẫn Resource Alarms](../../how-to-manage-rabbitmq/08-resource-management/08-03-alarms.md).

### Exception của giao thức (Protocol Exceptions)

Với một số giao thức như AMQP 0-9-1 và STOMP, publisher có thể gặp lỗi giao thức (protocol exception). Ví dụ, publish tới exchange không tồn tại, hoặc bind một exchange với exchange không tồn tại, sẽ gây ra [exception của channel](../05-channels-and-reliability/05-00-channels.md#error-handling) và làm channel bị đóng. Không thể publish trên channel đã đóng. Node RabbitMQ mà publisher kết nối tới sẽ ghi log những sự kiện này. Các lần publish thất bại cũng gây ra exception hoặc trả về lỗi ở phía client, tùy client library.

### Publish đồng thời trên channel dùng chung (Concurrent Publishing on a Shared Channel)

Các client library không hỗ trợ publish đồng thời trên một channel dùng chung. Xem phần [Lưu ý về xử lý đồng thời](#concurrency).

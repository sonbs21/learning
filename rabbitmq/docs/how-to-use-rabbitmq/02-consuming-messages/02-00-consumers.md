# Consumer (Consumers)

> Nguồn: <https://www.rabbitmq.com/docs/consumers>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="overview"></a>
## Tổng quan (Overview)

Hướng dẫn này trình bày nhiều chủ đề liên quan đến consumer:

- [Những điều cơ bản](#basics)
- [Vòng đời của consumer](#consumer-lifecycle)
- [Cách đăng ký consumer](#subscribing) (subscribe, "push API")
- [Các chế độ acknowledgement](#acknowledgement-modes)
- [Thuộc tính của message](#message-properties) và metadata khi giao message
- [Cách giới hạn số message chưa được ack bằng prefetch](#prefetch)
- [Thời gian chờ acknowledgement](#acknowledgement-timeout)
- Metric [consumer capacity](#metrics-capacity)
- [Cách hủy consumer](#unsubscribing)
- [Tính độc quyền của consumer](#exclusivity)
- [Single active consumer](#single-active-consumer)
- [Trạng thái hoạt động của consumer](#active-consumer)
- [Độ ưu tiên của consumer](#priority)
- [Khôi phục sau lỗi connection](#connection-recovery)
- [Xử lý exception](#exceptions)
- [Lưu ý về xử lý đồng thời](#concurrency)

và nhiều nội dung khác.

<a id="terminology"></a>
## Thuật ngữ (Terminology)

Thuật ngữ "consumer" mang nghĩa khác nhau tùy ngữ cảnh. Nói chung, trong messaging và streaming, consumer là một ứng dụng (hoặc một instance của ứng dụng) tiêu thụ và [acknowledge](../05-channels-and-reliability/05-02-confirms.md) message. Cùng ứng dụng đó cũng có thể publish message, tức là đồng thời đóng vai trò publisher.

Các giao thức messaging còn có khái niệm đăng ký nhận message lâu dài. Một thuật ngữ thường dùng để chỉ thực thể này là subscription, một thuật ngữ khác là consumer. Các giao thức mà RabbitMQ hỗ trợ dùng cả hai, nhưng tài liệu RabbitMQ thường ưu tiên từ consumer.

Theo nghĩa này, consumer là một đăng ký nhận message, phải được đăng ký trước khi việc giao bắt đầu và có thể bị ứng dụng hủy.

<a id="basics"></a>
## Những điều cơ bản (The Basics)

RabbitMQ là một message broker. Nó nhận message từ publisher, định tuyến chúng và, nếu có queue để định tuyến tới, lưu message lại chờ tiêu thụ hoặc giao ngay cho consumer nếu có.

Consumer tiêu thụ từ queue. Muốn tiêu thụ message thì phải có queue. Khi thêm consumer mới, nếu trong queue đã có message sẵn sàng, việc giao bắt đầu ngay.

Queue đích có thể đang trống lúc đăng ký consumer. Khi đó, lần giao đầu tiên xảy ra khi có message mới vào queue.

Nếu cố tiêu thụ từ một queue không tồn tại, sẽ có exception ở cấp channel với mã `404 Not Found`, và channel đang dùng sẽ bị đóng.

<a id="consumer-tags"></a>
### Consumer tag (Consumer Tags)

Mỗi consumer có một định danh mà client library dùng để xác định handler cần gọi cho một lần giao. Tên gọi của nó khác nhau tùy giao thức. Hai thuật ngữ phổ biến nhất là consumer tag và subscription ID. Tài liệu RabbitMQ thường dùng consumer tag.

Consumer tag cũng được dùng để hủy consumer.

<a id="consumer-lifecycle"></a>
### Vòng đời của consumer (Consumer Lifecycle)

Consumer được thiết kế để sống lâu: trong suốt vòng đời, một consumer nhận nhiều message. Đăng ký consumer chỉ để tiêu thụ một message là không tối ưu.

Consumer thường được đăng ký khi ứng dụng khởi động, và thường tồn tại lâu bằng connection, thậm chí bằng cả thời gian chạy của ứng dụng.

Consumer cũng có thể linh động hơn: đăng ký để phản ứng với một sự kiện hệ thống rồi hủy đăng ký khi không còn cần nữa. Điều này phổ biến với các WebSocket client dùng qua plugin [Web STOMP](../06-plugins/06-10-web-stomp.md) và [Web MQTT](../06-plugins/06-12-web-mqtt.md), các client di động, v.v.

<a id="connection-recovery"></a>
### Khôi phục connection (Connection Recovery)

Client có thể mất kết nối tới RabbitMQ. Khi việc mất kết nối được [phát hiện](../07-protocols/07-04-heartbeats.md), việc giao message dừng lại.

Một số client library có tính năng tự động khôi phục connection, bao gồm cả khôi phục consumer, ví dụ [Java](https://www.rabbitmq.com/client-libraries/java-api-guide#recovery), [.NET](https://www.rabbitmq.com/client-libraries/dotnet-api-guide#recovery) và [Bunny](http://rubybunny.info/articles/error_handling.html). Dù việc khôi phục connection không thể bao quát 100% tình huống, nó thường hoạt động rất tốt với ứng dụng tiêu thụ message và được khuyến nghị dùng.

Với các client library khác, lập trình viên phải tự thực hiện việc khôi phục. Trình tự sau thường hoạt động tốt:

- Khôi phục connection
- Khôi phục channel
- Khôi phục queue
- Khôi phục exchange
- Khôi phục binding
- Khôi phục consumer

Nói cách khác, consumer thường được khôi phục cuối cùng, sau khi queue đích và binding của các queue đó đã sẵn sàng.

> **Quan trọng (important)**
>
> Khi tự động khôi phục connection có dùng queue auto-delete và exclusive, cần [bảo đảm các queue này do server đặt tên](../03-queues/03-00-queues.md#shared-temporary-queues).

<a id="subscribing"></a>
## Đăng ký consumer (Registering a Consumer (Subscribing, "Push API"))

Ứng dụng có thể đăng ký để RabbitMQ đẩy (push) các message trong queue tới mình. Việc này được thực hiện bằng cách đăng ký một consumer (subscription) trên queue. Khi đã có subscription, RabbitMQ bắt đầu giao message. Với mỗi lần giao, một handler do người dùng cung cấp sẽ được gọi. Tùy client library, đó có thể là một hàm hoặc một đối tượng tuân theo interface nhất định.

Thao tác đăng ký thành công trả về định danh của subscription (consumer tag). Sau này có thể dùng nó để hủy consumer.

### Java client (Java Client)

Xem ví dụ trong [hướng dẫn Java client](https://www.rabbitmq.com/client-libraries/java-api-guide#consuming).

### .NET client (.NET Client)

Xem ví dụ trong [hướng dẫn .NET client](https://www.rabbitmq.com/client-libraries/dotnet-api-guide#consuming).

<a id="message-properties"></a>
## Thuộc tính của message và metadata khi giao (Message Properties and Delivery Metadata)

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
| User ID | String | ID người dùng, [được xác thực](../01-publishing-messages/01-09-validated-user-id.md) nếu có đặt | Không |
| App ID | String | Tên ứng dụng | Không |

### Loại message (Message Types)

Thuộc tính type là một chuỗi tùy ý giúp các ứng dụng cho nhau biết đây là loại message gì. Publisher đặt nó lúc publish. Giá trị có thể là bất kỳ chuỗi nào thuộc nghiệp vụ mà publisher và consumer đã thống nhất.

RabbitMQ không kiểm tra cũng không dùng trường này. Nó tồn tại để ứng dụng và plugin sử dụng và diễn giải.

Trong thực tế, các loại message thường tự nhiên chia thành nhóm. Quy ước đặt tên phân tách bằng dấu chấm khá phổ biến (dù RabbitMQ hay client không yêu cầu), ví dụ `orders.created`, `logs.line` hoặc `profiles.image.changed`.

Nếu consumer nhận được message thuộc loại nó không xử lý được, rất nên ghi log các sự kiện đó để dễ khắc phục sự cố.

### Kiểu nội dung và mã hóa (Content Type and Encoding)

Các trường content type (kiểu MIME) và content encoding cho phép publisher thông báo consumer nên deserialize và giải mã payload như thế nào.

RabbitMQ không kiểm tra cũng không dùng các trường này. Chúng tồn tại để ứng dụng và plugin sử dụng và diễn giải.

Ví dụ, message có payload JSON [nên dùng `application/json`](http://www.ietf.org/rfc/rfc4627.txt). Nếu payload được nén bằng thuật toán LZ77 (GZip), content encoding nên là `gzip`.

Có thể chỉ định nhiều kiểu mã hóa, phân tách bằng dấu phẩy.

<a id="acknowledgement-modes"></a>
## Các chế độ acknowledgement (Acknowledgement Modes)

Khi đăng ký consumer, ứng dụng có thể chọn một trong hai chế độ giao:

- Tự động (không cần acknowledgement, còn gọi là "fire and forget")
- Thủ công (cần client acknowledge)

Acknowledgement của consumer được trình bày trong một [hướng dẫn riêng](../05-channels-and-reliability/05-02-confirms.md), cùng với publisher confirm, một khái niệm liên quan chặt chẽ dành cho publisher.

<a id="prefetch"></a>
## Giới hạn số message giao đồng thời bằng prefetch (Limiting Simultaneous Deliveries with Prefetch)

Ở chế độ acknowledgement thủ công, consumer có cách giới hạn số message có thể "đang trên đường" (đang truyền qua mạng, hoặc đã giao nhưng chưa được ack). Điều này giúp consumer không bị quá tải.

Tính năng này, cùng với acknowledgement của consumer, được trình bày trong một [hướng dẫn riêng](../05-channels-and-reliability/05-02-confirms.md).

<a id="metrics-capacity"></a>
## Metric consumer capacity (The Consumer Capacity Metric)

[Management UI](../06-plugins/06-01-management.md) của RabbitMQ cũng như các endpoint [dữ liệu giám sát](../../how-to-monitor-rabbitmq/monitoring.md), chẳng hạn endpoint cho [Prometheus](../../how-to-monitor-rabbitmq/01-prometheus.md), hiển thị metric consumer capacity (trước đây là consumer utilisation) cho từng queue.

Metric này là tỉ lệ thời gian mà queue có thể giao message ngay cho consumer. Nó giúp người vận hành nhận ra khi nào **có thể** nên thêm consumer (instance ứng dụng) cho queue.

Nếu con số này dưới 100%, replica leader của queue có thể giao message nhanh hơn nếu:

- Có nhiều consumer hơn, hoặc
- Consumer xử lý message nhanh hơn, hoặc
- Channel của consumer dùng [giá trị prefetch](#prefetch) cao hơn

Consumer capacity là 0% với queue không có consumer. Với queue có consumer trực tuyến nhưng không có message chảy qua, giá trị là 100%: ý là bao nhiêu consumer cũng đáp ứng được tốc độ giao như vậy.

Lưu ý rằng consumer capacity chỉ là một gợi ý. Ứng dụng consumer có thể và nên thu thập các metric cụ thể hơn về hoạt động của mình để giúp định cỡ và thay đổi năng lực xử lý.

<a id="unsubscribing"></a>
## Hủy consumer (Cancelling a Consumer (Unsubscribing))

Để hủy một consumer, phải biết định danh của nó (consumer tag).

Sau khi consumer bị hủy, sẽ không có message nào được gửi tới nó nữa. Lưu ý rằng vẫn có thể còn message "đang trên đường" đã gửi trước đó. Việc hủy consumer không loại bỏ cũng không đưa chúng lại vào queue.

Consumer đã hủy sẽ không thấy message mới nào ngoài những message đang trên đường vào lúc RabbitMQ xử lý phương thức `basic.cancel`. Mọi message đã giao trước đó mà chưa được xác nhận đều không bị ảnh hưởng. Để đưa các message đang trên đường lại vào queue, ứng dụng phải đóng channel.

### Java client (Java Client)

Xem ví dụ trong [hướng dẫn Java client](https://www.rabbitmq.com/client-libraries/java-api-guide#consuming).

### .NET client (.NET Client)

Xem ví dụ trong [hướng dẫn .NET client](https://www.rabbitmq.com/client-libraries/dotnet-api-guide#consuming).

<a id="polling"></a>
## Lấy từng message bằng polling (Polling for Individual Messages ("Pull API"))

> **Nguy hiểm (danger)**
>
> Cơ chế trong phần này là một dạng polling. Như mọi cách tiếp cận dựa trên polling trong hệ thống phân tán, nó rất kém hiệu quả, đặc biệt khi queue có thể trống trong một thời gian.
>
> Ngoài integration test, cơ chế tiêu thụ này của AMQP 0-9-1 rất không được khuyến nghị.
>
> Plugin [management](../06-plugins/06-01-management.md) và [Prometheus](../../how-to-monitor-rabbitmq/01-prometheus.md) của RabbitMQ cung cấp một số metric giúp phát hiện ứng dụng dùng polling (`basic.get`).

> **Mẹo (tip)**
>
> Hãy dùng [consumer sống lâu](#consumer-lifecycle) thay cho polling.

Với AMQP 0-9-1, có thể lấy từng message một bằng phương thức giao thức `basic.get`. Message được lấy theo thứ tự FIFO. Có thể dùng acknowledgement tự động hoặc thủ công, giống như với consumer (subscription).

Lấy từng message một **rất không được khuyến khích** vì **rất kém hiệu quả** so với [consumer sống lâu thông thường](#subscribing). Như mọi thuật toán dựa trên polling, nó sẽ **cực kỳ lãng phí** trong những hệ thống mà message chỉ được publish lác đác và queue có thể trống trong thời gian dài.

Khi phân vân, hãy ưu tiên dùng consumer sống lâu thông thường.

### Java client (Java Client)

Xem ví dụ trong [hướng dẫn Java client](https://www.rabbitmq.com/client-libraries/java-api-guide#getting).

### .NET client (.NET Client)

Xem ví dụ trong [hướng dẫn .NET client](https://www.rabbitmq.com/client-libraries/dotnet-api-guide#basic-get).

<a id="acknowledgement-timeout"></a>
## Thời gian chờ acknowledgement (Delivery Acknowledgement Timeout)

> **Quan trọng (important)**
>
> Từ RabbitMQ 4.3, chỉ [quorum queue](../03-queues/03-01-quorum-queues.md) mới hỗ trợ thời gian chờ acknowledgement.

RabbitMQ giới hạn thời gian mà consumer của quorum queue có thể giữ một message chưa được ack. Khi hết thời gian chờ, message được trả lại queue để giao lại:

- **AMQP 1.0:** các message hết thời gian chờ nhận kết quả `released`; link vẫn được gắn
- **AMQP 0-9-1:** consumer bị hủy nếu client hỗ trợ thông báo hủy consumer; nếu không, channel của nó bị đóng với `PRECONDITION_FAILED`
- **MQTT:** subscription của consumer bị kết thúc

Thời gian chờ mặc định là 30 phút. Hãy tăng giá trị này cho những consumer thực sự cần nhiều thời gian hơn để xử lý một message.

### Cấu hình theo node (Per-node Configuration)

Có thể cấu hình thời gian chờ trong [rabbitmq.conf](../../how-to-manage-rabbitmq/02-configuration/02-00-configure.md#config-file) (tính bằng mili giây):

```ini
# 30 minutes in milliseconds
consumer_timeout = 1800000
```

```ini
# one hour in milliseconds
consumer_timeout = 3600000
```

### Cấu hình theo queue (Per-queue Configuration)

Từ RabbitMQ 3.12, cũng có thể cấu hình thời gian chờ cho từng queue.

#### Đặt thời gian chờ cho queue bằng policy (Per-queue Delivery Timeouts Using a Policy)

Đặt khóa policy `consumer-timeout`.

Giá trị phải tính bằng mili giây.

```bash
# override consumer timeout for a group of queues using a policy
rabbitmqctl set_policy queue_consumer_timeout "with_delivery_timeout\.*" '{"consumer-timeout":3600000}' --apply-to quorum_queues
```

#### Đặt thời gian chờ cho queue bằng đối số tùy chọn (Per-queue Delivery Timeouts Using an Optional Queue Argument)

Đặt [đối số tùy chọn của queue](../03-queues/03-00-queues.md#optional-arguments) `x-consumer-timeout` khi khai báo queue. Thời gian chờ tính bằng mili giây.

Cũng có thể đặt thời gian chờ cho từng consumer. Xem [thiết lập thời gian chờ consumer của quorum queue](../03-queues/03-01-quorum-queues.md#consumer-timeout).

## Giới hạn số consumer trên mỗi channel (Limiting the number of Consumers per channel)

Trong một số tình huống có thể xảy ra rò rỉ consumer, nên giới hạn số consumer có thể hoạt động trên mỗi channel. Có thể cấu hình trong [rabbitmq.conf](../../how-to-manage-rabbitmq/02-configuration/02-00-configure.md#config-file) bằng thiết lập `consumer_max_per_channel`:

```ini
consumer_max_per_channel = 100
```

<a id="exclusivity"></a>
## Tính độc quyền (Exclusivity)

Chỉ với [classic queue](../03-queues/03-01-quorum-queues.md#feature-matrix), khi đăng ký consumer bằng client AMQP 0-9-1, có thể đặt cờ `exclusive` của phương thức `basic.consume` là true để yêu cầu consumer này là consumer duy nhất trên queue đích. Lời gọi chỉ thành công nếu lúc đó queue chưa có consumer nào đăng ký. Nhờ vậy bảo đảm mỗi lúc chỉ có một consumer tiêu thụ từ queue.

Nếu consumer độc quyền bị hủy hoặc chết, ứng dụng có trách nhiệm đăng ký consumer mới để tiếp tục tiêu thụ từ queue.

Nếu cần cả tiêu thụ độc quyền **lẫn** tính liên tục, hãy dùng [single active consumer](#single-active-consumer).

> **Quan trọng (important)**
>
> [Quorum queue](../03-queues/03-01-quorum-queues.md) bỏ qua cờ `exclusive` trong frame `basic.consume`. Với quorum queue, hãy dùng [single active consumer](#single-active-consumer).

<a id="single-active-consumer"></a>
## Single Active Consumer

Single Active Consumer (SAC) cho phép mỗi lúc chỉ có một consumer tiêu thụ từ queue. Nếu consumer đang hoạt động bị hủy hoặc ngắt kết nối, một consumer đã đăng ký khác sẽ thay thế. Tiêu thụ bằng một consumer duy nhất hữu ích khi message phải được tiêu thụ và xử lý đúng theo thứ tự vào queue (xem [Giữ thứ tự message](../03-queues/03-00-queues.md#preserving-message-order)).

Chuỗi sự kiện điển hình như sau:

- Một queue được khai báo và một số consumer đăng ký với nó gần như cùng lúc.
- Consumer đăng ký đầu tiên trở thành *single active consumer*: message được gửi tới nó, các consumer khác bị bỏ qua.
- Nếu queue là quorum queue và một consumer mới đăng ký với độ ưu tiên cao hơn, queue ngừng giao message cho consumer đang hoạt động. Khi mọi message đã được ack, consumer mới trở thành consumer hoạt động.
- Khi single active consumer bị hủy vì lý do nào đó hoặc chết, một consumer khác được chọn làm consumer hoạt động. Nói cách khác, queue tự động chuyển sang consumer khác. Xem [hành vi của SAC](#initial-sac-selection) để biết thêm về cách chọn consumer mới.

Lưu ý rằng nếu không bật single active consumer, message sẽ được gửi tới mọi consumer theo kiểu round-robin.

> **Thông tin (info)**
>
> Phần này nói về tính năng Single Active Consumer dành cho client AMQP 1.0 và AMQP 0-9-1 trên classic queue và quorum queue. Nó khác đáng kể so với [tính năng Single Active Consumer cho stream](../04-streams/04-00-streams.md#single-active-consumer).
>
> Cố bật SAC bằng client AMQP 0-9-1 trên stream **sẽ không hoạt động**. Để dùng SAC trên stream, phải dùng [client giao thức stream gốc của RabbitMQ](https://rabbitmq.github.io/rabbitmq-stream-java-client/snapshot/htmlsingle/#single-active-consumer).

### Bật Single Active Consumer trên quorum queue và classic queue (Enabling Single Active Consumer on Quorum and Classic Queues)

Có thể bật SAC khi khai báo queue, bằng cách đặt đối số `x-single-active-consumer` là `true`.

**AMQP 1.0 (Java)**

Dùng [RabbitMQ AMQP 1.0 Java client](https://github.com/rabbitmq/rabbitmq-amqp-java-client):

```java
connection.management().queue()
    .name("my-queue")
    .quorum()
    .queue()
    .singleActiveConsumer(true)
    .declare();
```

**AMQP 0-9-1 (Java)**

```java
Channel ch = ...;
Map<String, Object> arguments = new HashMap<String, Object>();
arguments.put("x-single-active-consumer", true);
ch.queueDeclare("my-queue", false, false, false, arguments);
```

### Khác biệt so với consumer độc quyền (Difference from Exclusive Consumers)

So với [consumer độc quyền của AMQP 0-9-1](#exclusivity), single active consumer giảm gánh nặng duy trì tính liên tục cho ứng dụng. Consumer chỉ cần được đăng ký, việc chuyển đổi khi lỗi được xử lý tự động, không cần phát hiện consumer đang hoạt động bị lỗi rồi đăng ký consumer mới.

### Xác định consumer nào đang hoạt động (Determining Which Consumer is Currently Active)

[Management UI](../06-plugins/06-01-management.md) và [CLI](https://www.rabbitmq.com/docs/man/rabbitmqctl.8) có thể [cho biết](#active-consumer) consumer nào đang hoạt động trên queue có bật tính năng này.

<a id="sac-activity-notification"></a>
### Thông báo trạng thái hoạt động cho client AMQP 1.0 (Consumer Activity Notification for AMQP 1.0 Clients)

Client AMQP 1.0 tiêu thụ từ quorum queue nhận một [thuộc tính trạng thái link](../07-protocols/07-01-amqp.md#link-state-properties) tên `rabbitmq:active` trong frame [flow](https://docs.oasis-open.org/amqp/core/v1.0/os/amqp-core-transport-v1.0-os.html#type-flow) của AMQP 1.0. Khi bật SAC, thuộc tính này cho biết consumer đang hoạt động (`true`) hay không hoạt động và đang chờ (`false`). Khi không bật SAC, giá trị luôn là `true`.

Mỗi consumer nhận thuộc tính này:

- Sau khi cấp credit lần đầu (trạng thái ban đầu)
- Mỗi khi trạng thái hoạt động của nó thay đổi (chỉ có ý nghĩa khi bật SAC)

Tính năng này dành riêng cho AMQP 1.0, không có cho client AMQP 0-9-1.

Ví dụ Erlang sau dùng thư viện [amqp10_client](https://github.com/rabbitmq/rabbitmq-server/tree/main/deps/amqp10_client) để minh họa việc nhận thông báo trạng thái hoạt động:

```erlang
%% Attach a receiver opting in to receive notifications on link state property changes.
{ok, Receiver} = amqp10_client:attach_link(
                   Session,
                   #{name => <<"my-receiver">>,
                     role => {receiver, #{address => <<"/queues/my-queue">>}, self()},
                     snd_settle_mode => unsettled,
                     notify_when_state_properties_changed => true}),
receive {amqp10_event, {link, Receiver, attached}} -> ok
end,
ok = amqp10_client:flow_link_credit(Receiver, 10, never),

%% Wait for the initial activity status notification.
receive {amqp10_event,
            {link, Receiver,
                {state_properties, #{<<"rabbitmq:active">> := Active}}}} ->
        io:format("Consumer active: ~p~n", [Active])
end.
```

<a id="initial-sac-selection"></a>
### Chọn SAC ban đầu (Initial SAC Selection)

Với classic queue, consumer hoạt động ban đầu được chọn ngẫu nhiên, ngay cả khi có dùng [độ ưu tiên của consumer](#priority).

Nếu queue là quorum queue và một consumer mới đăng ký với độ ưu tiên cao hơn, queue ngừng giao message cho consumer đang hoạt động. Khi mọi message đã được ack, consumer mới trở thành consumer hoạt động.

Tìm hiểu thêm về hành vi này [trong bài blog công bố tính năng](https://www.rabbitmq.com/blog/2024/08/28/quorum-queues-in-4.0#consumer-priorities-combined-with-single-active-consumer).

### SAC và consumer độc quyền loại trừ lẫn nhau (SAC and Exclusive Consumers are Mutually Exclusive)

Cố đăng ký consumer độc quyền cùng với SAC sẽ gây ra lỗi. Theo định nghĩa, SAC giả định rằng có nhiều consumer trực tuyến.

### Không thể bật SAC bằng policy (SAC Cannot Be Enabled with a Policy)

Không thể bật tính năng Single Active Consumer bằng [policy](../../how-to-manage-rabbitmq/04-policies-and-parameters/04-01-policies.md). Vì policy trong RabbitMQ có bản chất động, chúng có thể xuất hiện rồi biến mất, bật và tắt các tính năng mà chúng khai báo. Hãy hình dung single active consumer đột ngột bị tắt trên một queue: broker sẽ bắt đầu gửi message cho các consumer không hoạt động và message được xử lý song song, trái ngược hoàn toàn với mục đích của single active consumer. Vì ngữ nghĩa của single active consumer không hợp với tính động của policy, chỉ có thể bật tính năng này lúc khai báo queue, bằng đối số của queue.

<a id="active-consumer"></a>
## Trạng thái hoạt động của consumer (Consumer Activity)

[Management UI](../06-plugins/06-01-management.md) và lệnh [CLI](https://www.rabbitmq.com/docs/man/rabbitmqctl.8#list_consumers) `list_consumers` cho biết cờ `active` của consumer. Giá trị của cờ này phụ thuộc vào một số tham số:

- Với classic queue, cờ luôn là `true` khi không bật [single active consumer](#single-active-consumer).
- Với quorum queue và khi không bật [single active consumer](#single-active-consumer), cờ mặc định là `true`, và được đặt thành `false` nếu node mà consumer kết nối tới bị nghi là đã ngừng hoạt động.
- Nếu bật [single active consumer](#single-active-consumer), cờ chỉ là `true` với single active consumer hiện tại. Các consumer khác trên queue đang chờ được đưa lên thay nếu consumer hoạt động biến mất, nên cờ của chúng là `false`.

<a id="priority"></a>
## Độ ưu tiên (Priority)

Bình thường, các consumer hoạt động kết nối tới một queue nhận message từ queue đó theo kiểu round-robin.

Độ ưu tiên của consumer giúp bảo đảm consumer ưu tiên cao nhận message khi chúng đang hoạt động. Message chỉ tới consumer ưu tiên thấp hơn khi các consumer ưu tiên cao bị chặn, ví dụ do thiết lập [prefetch](#prefetch) đang có hiệu lực.

Khi dùng độ ưu tiên, nếu có nhiều consumer hoạt động cùng mức ưu tiên cao, message được giao theo kiểu round-robin giữa chúng.

Độ ưu tiên của consumer được trình bày trong một [hướng dẫn riêng](./02-03-consumer-priority.md).

<a id="exceptions"></a>
## Xử lý exception (Exception Handling)

Consumer cần xử lý mọi exception phát sinh khi xử lý message hoặc trong các thao tác khác của consumer. Những exception này nên được ghi log, thu thập và bỏ qua.

Nếu consumer không xử lý được message do một thành phần phụ thuộc không khả dụng hoặc lý do tương tự, nó nên ghi log rõ ràng và tự hủy cho tới khi có thể xử lý trở lại. Nhờ đó RabbitMQ và [hệ thống giám sát](../../how-to-monitor-rabbitmq/monitoring.md) thấy được consumer đang không khả dụng.

<a id="concurrency"></a>
## Lưu ý về xử lý đồng thời (Concurrency Considerations)

Tính đồng thời của consumer chủ yếu phụ thuộc vào cách cài đặt của client library và cấu hình của ứng dụng. Với hầu hết client library (ví dụ Java, .NET, Go, Erlang), message được gửi tới một thread pool (hoặc tương đương) xử lý mọi thao tác bất đồng bộ của consumer. Pool này thường cho phép điều chỉnh mức đồng thời.

Java client và .NET client bảo đảm message trên cùng một channel được gửi đi xử lý theo đúng thứ tự nhận được, bất kể mức đồng thời. Lưu ý rằng sau khi được gửi đi, việc xử lý đồng thời sẽ tự nhiên dẫn tới race condition giữa các thread xử lý.

Một số client (ví dụ Bunny) và framework có thể chọn giới hạn pool của consumer ở một thread (hoặc tương đương) để tránh race condition khi xử lý message đồng thời. Một số ứng dụng phụ thuộc vào việc xử lý message tuần tự nghiêm ngặt, nên phải dùng mức đồng thời bằng một hoặc tự đồng bộ hóa trong code. Ứng dụng có thể xử lý message đồng thời thì có thể dùng mức đồng thời lên tới số core có sẵn.

### Lưu ý về tính song song của queue (Queue Parallelism Considerations)

Một queue RabbitMQ [bị giới hạn ở một core](../03-queues/03-00-queues.md#runtime-characteristics). Hãy dùng nhiều queue để tận dụng CPU của các node tốt hơn. Các plugin như [sharding](https://github.com/rabbitmq/rabbitmq-sharding) và [consistent hash exchange](https://github.com/rabbitmq/rabbitmq-consistent-hash-exchange) có thể giúp tăng tính song song.

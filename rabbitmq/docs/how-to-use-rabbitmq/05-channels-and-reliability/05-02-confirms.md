# Acknowledgement của consumer và publisher confirm (Consumer Acknowledgements and Publisher Confirms)

> Nguồn: <https://www.rabbitmq.com/docs/confirms>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="overview"></a>
## Tổng quan (Overview)

Hướng dẫn này trình bày hai tính năng liên quan tới [an toàn dữ liệu](./05-01-reliability.md): acknowledgement của consumer và publisher confirm:

 * [Vì sao có acknowledgement](#basics)
 * Các chế độ acknowledgement [thủ công và tự động](#acknowledgement-modes)
 * [API acknowledgement](#consumer-acks-api-elements), gồm cả [ack nhiều message cùng lúc](#consumer-acks-multiple-parameter) và [đưa lại vào queue](#consumer-nacks-requeue)
 * [Tự động đưa lại vào queue](#automatic-requeueing) khi mất connection hoặc channel bị đóng
 * [Prefetch của channel](#channel-qos-prefetch) và [ảnh hưởng của nó tới thông lượng](#channel-qos-prefetch-throughput)
 * Các [lỗi phía client](#consumer-acks-double-acking) thường gặp nhất
 * [Publisher confirm](#publisher-confirms) và các chủ đề liên quan tới an toàn dữ liệu phía publisher

và nhiều nội dung khác. Acknowledgement ở cả phía consumer và publisher đều quan trọng với an toàn dữ liệu trong ứng dụng dùng nhắn tin.

Các hướng dẫn [Publisher](../01-publishing-messages/01-00-publishers.md) và [Consumer](../02-consuming-messages/02-00-consumers.md) trình bày thêm những chủ đề liên quan.

<a id="basics"></a>
## Những điều cơ bản (The Basics)

Hệ thống dùng message broker như RabbitMQ, theo định nghĩa, là hệ thống phân tán. Vì không có gì bảo đảm các method (message) của giao thức gửi đi sẽ tới được phía bên kia hoặc được xử lý thành công, cả publisher và consumer đều cần cơ chế xác nhận việc giao và xử lý. Một số giao thức nhắn tin mà RabbitMQ hỗ trợ có tính năng này. Hướng dẫn này trình bày các tính năng trong AMQP 0-9-1, nhưng ý tưởng phần lớn giống nhau ở các giao thức khác.

Trong các giao thức nhắn tin, xác nhận từ [consumer](../02-consuming-messages/02-00-consumers.md) tới RabbitMQ rằng đã xử lý message được gọi là acknowledgement; xác nhận từ broker tới [publisher](../01-publishing-messages/01-00-publishers.md) là phần mở rộng của giao thức, gọi là [publisher confirm](#publisher-confirms). Cả hai dựa trên cùng một ý tưởng và lấy cảm hứng từ TCP.

Chúng thiết yếu cho việc giao message tin cậy, cả từ publisher tới node RabbitMQ lẫn từ node RabbitMQ tới consumer. Nói cách khác, chúng **thiết yếu cho an toàn dữ liệu**, điều mà ứng dụng cũng chịu trách nhiệm ngang với node RabbitMQ.

<a id="relation"></a>
### Publisher confirm có liên quan tới acknowledgement của consumer không? (Are Publisher Confirms Related to Consumer Delivery Acknowledgements?)

[Publisher confirm](#publisher-confirms) và [acknowledgement của consumer](#consumer-acknowledgements) là hai tính năng rất giống nhau, giải quyết những vấn đề tương tự trong bối cảnh khác nhau:

1. Acknowledgement của consumer, đúng như tên gọi, áp dụng cho giao tiếp giữa RabbitMQ và consumer
2. Publisher confirm áp dụng cho giao tiếp giữa publisher và RabbitMQ

Tuy nhiên, hai tính năng này hoàn toàn độc lập và không biết gì về nhau.

**Publisher confirm không biết về consumer**: nó chỉ áp dụng cho tương tác của publisher với node mà nó kết nối tới, và với replica leader của queue (hoặc [stream](../04-streams/04-00-streams.md)).

**Acknowledgement của consumer không biết về publisher**: mục đích của nó là xác nhận với node RabbitMQ rằng một lần giao đã được nhận và xử lý thành công, để message đã giao có thể được đánh dấu xóa về sau.

Đôi khi ứng dụng publish và ứng dụng tiêu thụ cần giao tiếp qua yêu cầu và phản hồi, trong đó cần xác nhận tường minh từ phía bên kia. [Tutorial RabbitMQ số 6](https://www.rabbitmq.com/tutorials) minh họa những điều cơ bản về cách làm đó, và [Direct Reply-to](../01-publishing-messages/01-02-direct-reply-to.md) cho phép làm vậy mà không cần tạo queue phản hồi.

Tuy nhiên, kiểu giao tiếp này không được trình bày ở đây, và chỉ được nhắc tới để phân biệt với các tính năng của giao thức nhắn tin có phạm vi hẹp hơn nhiều mà hướng dẫn này mô tả.

<a id="consumer-acknowledgements"></a>
## Acknowledgement cho việc giao message (phía consumer) ((Consumer) Delivery Acknowledgements)

Khi giao message cho consumer, RabbitMQ cần biết khi nào thì coi message là đã gửi thành công. Logic nào tối ưu là tùy hệ thống. Vì vậy đây chủ yếu là quyết định của ứng dụng. Trong AMQP 0-9-1, quyết định này được đưa ra khi đăng ký consumer bằng method `basic.consume`, hoặc khi lấy message theo yêu cầu bằng method `basic.get`.

Nếu bạn thích tài liệu thiên về ví dụ và từng bước, acknowledgement của consumer cũng được trình bày trong [tutorial RabbitMQ số 2](https://www.rabbitmq.com/tutorials).

<a id="consumer-acks-delivery-tags"></a>
### Định danh của lần giao: delivery tag (Delivery Identifiers: Delivery Tags)

Trước khi nói sang chủ đề khác, cần giải thích cách các lần giao được định danh (và cách acknowledgement chỉ ra lần giao tương ứng). Khi một consumer (subscription) được đăng ký, RabbitMQ giao (đẩy) message bằng method `basic.deliver`. Method này mang theo một `delivery tag`, định danh duy nhất cho lần giao đó trên một channel. Vì vậy delivery tag có phạm vi theo từng channel.

Delivery tag là số nguyên dương tăng đơn điệu, và client library cũng thể hiện nó như vậy. Các phương thức ack của client library nhận delivery tag làm đối số.

Vì delivery tag có phạm vi theo channel, phải ack lần giao trên chính channel đã nhận nó. Ack trên channel khác sẽ gây ra protocol exception "unknown delivery tag" và đóng channel.

<a id="acknowledgement-modes"></a>
### Các chế độ acknowledgement của consumer và an toàn dữ liệu (Consumer Acknowledgement Modes and Data Safety Considerations)

Khi giao message cho consumer, node phải quyết định có coi message là đã được consumer xử lý (hoặc ít nhất đã nhận) hay chưa. Vì nhiều thứ có thể hỏng (connection của client, ứng dụng consumer, v.v.), quyết định này liên quan tới an toàn dữ liệu. Các giao thức nhắn tin thường có cơ chế xác nhận, cho phép consumer ack các lần giao với node mà nó kết nối tới. Việc có dùng cơ chế này hay không được quyết định lúc consumer đăng ký.

Tùy chế độ acknowledgement, RabbitMQ có thể coi message là giao thành công ngay sau khi gửi đi (ghi vào socket TCP), hoặc khi nhận được acknowledgement tường minh ("thủ công") từ client. Acknowledgement gửi thủ công có thể là dương hoặc âm, và dùng một trong các method sau của giao thức:

 * `basic.ack` dùng cho acknowledgement dương
 * `basic.nack` dùng cho acknowledgement âm (lưu ý: đây là [phần mở rộng của RabbitMQ cho AMQP 0-9-1](../02-consuming-messages/02-04-nack.md))
 * `basic.reject` dùng cho acknowledgement âm. Khác với `basic.nack`, nó không thể từ chối nhiều lần giao cùng lúc, nhưng với [quorum queue](../03-queues/03-01-quorum-queues.md), nó là method duy nhất trong hai method này được tính vào giới hạn số lần giao (xem [`basic.reject` và `basic.nack`](../02-consuming-messages/02-04-nack.md#reject-vs-nack))

Cách các method này thể hiện trong API của client library sẽ được trình bày bên dưới.

Acknowledgement dương chỉ đơn giản bảo RabbitMQ ghi nhận message là đã giao và có thể loại bỏ. Acknowledgement âm bằng `basic.reject` có cùng tác dụng. Khác biệt chủ yếu nằm ở ngữ nghĩa: acknowledgement dương ngụ ý message đã được xử lý thành công, còn acknowledgement âm cho biết message chưa được xử lý nhưng vẫn nên bị xóa.

Ở chế độ ack tự động, message được coi là giao thành công ngay sau khi gửi đi. Chế độ này đổi sự an toàn khi giao và xử lý lấy thông lượng cao hơn (chừng nào consumer theo kịp). Nó thường được gọi là "gửi rồi quên" (fire-and-forget). Khác với mô hình ack thủ công, nếu connection TCP hoặc channel của consumer bị đóng trước khi giao thành công, message mà server đã gửi sẽ bị mất. Vì vậy, ack tự động **nên được coi là không an toàn**, và không phù hợp với mọi khối lượng công việc.

Một điều quan trọng khác cần cân nhắc khi dùng chế độ ack tự động là consumer bị quá tải. Chế độ ack thủ công thường được dùng cùng prefetch có giới hạn của channel, giúp giới hạn số lần giao chưa hoàn tất ("đang xử lý") trên channel. Với ack tự động, theo định nghĩa không có giới hạn đó. Do vậy consumer có thể bị quá tải bởi tốc độ giao, có khả năng để message dồn lại trong bộ nhớ rồi hết heap hoặc bị hệ điều hành kết thúc tiến trình. Một số client library sẽ tạo back pressure ở tầng TCP (ngừng đọc từ socket cho tới khi lượng message chưa xử lý giảm xuống dưới một mức nhất định). Vì vậy, chỉ nên dùng chế độ ack tự động cho consumer xử lý message hiệu quả và với tốc độ ổn định.

<a id="consumer-acks-api-elements"></a>
### Ack dương cho lần giao (Positively Acknowledging Deliveries)

Trong client library, các phương thức API để ack thường là thao tác trên channel. Người dùng Java client dùng `Channel#basicAck` và `Channel#basicNack` để thực hiện `basic.ack` và `basic.nack` tương ứng. Đây là ví dụ Java client minh họa một ack dương:

```java
// this example assumes an existing channel instance

boolean autoAck = false;
channel.basicConsume(queueName, autoAck, "a-consumer-tag",
     new DefaultConsumer(channel) {
         @Override
         public void handleDelivery(String consumerTag,
                                    Envelope envelope,
                                    AMQP.BasicProperties properties,
                                    byte[] body)
             throws IOException
         {
             long deliveryTag = envelope.getDeliveryTag();
             // positively acknowledge a single delivery, the message will
             // be discarded
             channel.basicAck(deliveryTag, false);
         }
     });
```

Trong .NET client, các phương thức tương ứng là `IModel#BasicAck` và `IModel#BasicNack`. Đây là ví dụ minh họa một ack dương với client đó:

```csharp
// this example assumes an existing channel (IModel) instance

var consumer = new EventingBasicConsumer(channel);
consumer.Received += (ch, ea) =>
                {
                    var body = ea.Body.ToArray();
                    // positively acknowledge a single delivery, the message will
                    // be discarded
                    channel.BasicAck(ea.DeliveryTag, false);
                };
String consumerTag = channel.BasicConsume(queueName, false, consumer);
```

<a id="consumer-acks-multiple-parameter"></a>
### Ack nhiều lần giao cùng lúc (Acknowledging Multiple Deliveries at Once)

Có thể gộp các ack thủ công thành lô để giảm lưu lượng mạng. Cách làm là đặt trường `multiple` của các method ack (xem ở trên) thành `true`. Lưu ý rằng xưa nay `basic.reject` không có trường này, và đó là lý do RabbitMQ thêm `basic.nack` làm phần mở rộng của giao thức.

Khi trường `multiple` là `true`, RabbitMQ ack mọi delivery tag chưa hoàn tất cho tới và gồm cả tag chỉ định trong ack. Như mọi thứ khác liên quan tới ack, điều này có phạm vi theo channel. Ví dụ, giả sử các delivery tag 5, 6, 7 và 8 chưa được ack trên channel `Ch`. Khi một frame ack tới trên channel đó với `delivery_tag` là `8` và `multiple` là `true`, mọi tag từ 5 đến 8 đều được ack. Nếu `multiple` là `false`, các lần giao 5, 6 và 7 vẫn chưa được ack.

Để ack nhiều lần giao với RabbitMQ Java client, truyền `true` cho tham số `multiple` của `Channel#basicAck`:

```java
// this example assumes an existing channel instance

boolean autoAck = false;
channel.basicConsume(queueName, autoAck, "a-consumer-tag",
     new DefaultConsumer(channel) {
         @Override
         public void handleDelivery(String consumerTag,
                                    Envelope envelope,
                                    AMQP.BasicProperties properties,
                                    byte[] body)
             throws IOException
         {
             long deliveryTag = envelope.getDeliveryTag();
             // positively acknowledge all deliveries up to
             // this delivery tag
             channel.basicAck(deliveryTag, true);
         }
     });
```

Ý tưởng hoàn toàn tương tự với .NET client:

```csharp
// this example assumes an existing channel (IModel) instance

var consumer = new EventingBasicConsumer(channel);
consumer.Received += (ch, ea) =>
                {
                    var body = ea.Body.ToArray();
                    // positively acknowledge all deliveries up to
                    // this delivery tag
                    channel.BasicAck(ea.DeliveryTag, true);
                };
String consumerTag = channel.BasicConsume(queueName, false, consumer);
```

<a id="consumer-nacks-requeue"></a>
### Ack âm và đưa lại vào queue (Negative Acknowledgement and Requeuing of Deliveries)

Đôi khi một consumer không xử lý được message ngay nhưng các instance khác có thể làm được. Khi đó có thể muốn đưa message lại vào queue để consumer khác nhận và xử lý. `basic.reject` và `basic.nack` là hai method của giao thức dùng cho việc này.

Các method này thường dùng để ack âm một lần giao. Broker có thể loại bỏ, dead-letter hoặc đưa message đó lại vào queue. Hành vi này do trường `requeue` điều khiển. Khi trường này là `true`, broker đưa lại vào queue lần giao có delivery tag đã chỉ định (hoặc nhiều lần giao, như sẽ giải thích ngay sau đây). Ngược lại, khi trường này là `false`, message được định tuyến tới [Dead Letter Exchange](../03-queues/03-06-dlx.md) nếu có cấu hình, nếu không thì bị loại bỏ.

Trong client library, cả hai method thường là thao tác trên channel. Người dùng Java client dùng `Channel#basicReject` và `Channel#basicNack` để thực hiện `basic.reject` và `basic.nack` tương ứng:

```java
// this example assumes an existing channel instance

boolean autoAck = false;
channel.basicConsume(queueName, autoAck, "a-consumer-tag",
     new DefaultConsumer(channel) {
         @Override
         public void handleDelivery(String consumerTag,
                                    Envelope envelope,
                                    AMQP.BasicProperties properties,
                                    byte[] body)
             throws IOException
         {
             long deliveryTag = envelope.getDeliveryTag();
             // negatively acknowledge, the message will
             // be discarded
             channel.basicReject(deliveryTag, false);
         }
     });
```

```java
// this example assumes an existing channel instance

boolean autoAck = false;
channel.basicConsume(queueName, autoAck, "a-consumer-tag",
     new DefaultConsumer(channel) {
         @Override
         public void handleDelivery(String consumerTag,
                                    Envelope envelope,
                                    AMQP.BasicProperties properties,
                                    byte[] body)
             throws IOException
         {
             long deliveryTag = envelope.getDeliveryTag();
             // requeue the delivery
             channel.basicReject(deliveryTag, true);
         }
     });
```

Trong .NET client, các phương thức tương ứng là `IModel#BasicReject` và `IModel#BasicNack`:

```csharp
// this example assumes an existing channel (IModel) instance

var consumer = new EventingBasicConsumer(channel);
consumer.Received += (ch, ea) =>
                {
                    var body = ea.Body.ToArray();
                    // negatively acknowledge, the message will
                    // be discarded
                    channel.BasicReject(ea.DeliveryTag, false);
                };
String consumerTag = channel.BasicConsume(queueName, false, consumer);
```

```csharp
// this example assumes an existing channel (IModel) instance

var consumer = new EventingBasicConsumer(channel);
consumer.Received += (ch, ea) =>
                {
                    var body = ea.Body.ToArray();
                    // requeue the delivery
                    channel.BasicReject(ea.DeliveryTag, true);
                };
String consumerTag = channel.BasicConsume(queueName, false, consumer);
```

Khi message được đưa lại vào queue, nó được đặt về vị trí ban đầu trong queue nếu có thể. Nếu không (do có các lần giao và ack đồng thời từ consumer khác khi nhiều consumer dùng chung queue), message được đặt vào vị trí gần đầu queue hơn.

Message được đưa lại vào queue có thể sẵn sàng giao lại ngay, tùy vị trí của nó trong queue và giá trị prefetch của các channel có consumer đang hoạt động. Nghĩa là nếu mọi consumer đều đưa message lại vào queue vì không xử lý được do một tình trạng tạm thời, chúng sẽ tạo ra vòng lặp đưa lại/giao lại. Vòng lặp như vậy có thể tốn nhiều băng thông mạng và CPU. Consumer có thể theo dõi số lần giao lại rồi từ chối hẳn message (loại bỏ), hoặc lên lịch đưa lại vào queue sau một khoảng trễ.

Với [quorum queue](../03-queues/03-01-quorum-queues.md), những lần đưa lại bằng `basic.reject` được tính vào [giới hạn số lần giao](../03-queues/03-01-quorum-queues.md#poison-message-handling) của queue; vượt giới hạn đó, message bị dead-letter hoặc bị bỏ. Những lần đưa lại bằng `basic.nack` không tính vào giới hạn.

Có thể từ chối hoặc đưa lại vào queue nhiều message cùng lúc bằng method `basic.nack`. Đây là điểm khác biệt giữa nó và `basic.reject`. Nó nhận thêm một tham số là `multiple`. Đây là ví dụ Java client:

```java
// this example assumes an existing channel instance

boolean autoAck = false;
channel.basicConsume(queueName, autoAck, "a-consumer-tag",
     new DefaultConsumer(channel) {
         @Override
         public void handleDelivery(String consumerTag,
                                    Envelope envelope,
                                    AMQP.BasicProperties properties,
                                    byte[] body)
             throws IOException
         {
             long deliveryTag = envelope.getDeliveryTag();
             // requeue all unacknowledged deliveries up to
             // this delivery tag
             channel.basicNack(deliveryTag, true, true);
         }
     });
```

Với .NET client, mọi thứ hoạt động rất giống:

```csharp
// this example assumes an existing channel (IModel) instance

var consumer = new EventingBasicConsumer(channel);
consumer.Received += (ch, ea) =>
                {
                    var body = ea.Body.ToArray();
                    // requeue all unacknowledged deliveries up to
                    // this delivery tag
                    channel.BasicNack(ea.DeliveryTag, true, true);
                };
String consumerTag = channel.BasicConsume(queueName, false, consumer);
```

<a id="channel-qos-prefetch"></a>
### Thiết lập prefetch của channel (QoS) (Channel Prefetch Setting (QoS))

Message được giao (gửi) tới client một cách bất đồng bộ, và tại bất kỳ thời điểm nào cũng có thể có nhiều message "đang trên đường" trên một channel. Ack thủ công từ client về bản chất cũng bất đồng bộ, nhưng đi theo chiều ngược lại.

Điều này tạo thành một cửa sổ trượt gồm các lần giao chưa được ack.

Với hầu hết consumer, nên giới hạn kích thước cửa sổ này để tránh bộ đệm (heap) ở phía consumer phình ra không giới hạn. Cách làm là đặt giá trị "prefetch count" bằng method `basic.qos`. Giá trị này quy định số lần giao chưa được ack tối đa được phép có trên một channel. Khi chạm tới con số đã cấu hình, RabbitMQ ngừng giao thêm message trên channel cho tới khi ít nhất một message chưa hoàn tất được ack.

Giá trị `0` nghĩa là "không giới hạn", cho phép số message chưa được ack là bao nhiêu cũng được.

Ví dụ, giả sử có bốn lần giao với delivery tag 5, 6, 7 và 8 chưa được ack trên channel `Ch`, và prefetch count của `Ch` là 4. RabbitMQ sẽ không đẩy thêm message nào trên `Ch` cho tới khi ít nhất một lần giao chưa hoàn tất được ack.

Khi một frame ack tới trên channel đó với `delivery_tag` là `5` (hoặc `6`, `7`, `8`), RabbitMQ nhận ra và giao thêm một message. Ack [nhiều message cùng lúc](#consumer-acks-multiple-parameter) sẽ khiến nhiều hơn một message có thể được giao.

Cần nhắc lại rằng luồng giao message và ack thủ công của client hoàn toàn bất đồng bộ. Vì vậy, nếu giá trị prefetch thay đổi khi đã có message đang trên đường, sẽ có race condition một cách tự nhiên, và số message chưa được ack trên channel có thể tạm thời vượt prefetch count.

#### Prefetch "không giới hạn" ("Unlimited" Prefetch)

Trong giao thức AMQP 0-9-1, giá trị `0` nghĩa là "không giới hạn", cho phép số message chưa được ack trên channel là bao nhiêu cũng được.

> **Quan trọng (important)**
>
> Nguồn message, như [queue](../03-queues/03-00-queues.md) và [stream](../04-streams/04-00-streams.md), vẫn có thể đặt ra giới hạn hữu hạn, khiến "prefetch không giới hạn" trên channel phải tuân theo một giới hạn nào đó khi consumer chưa xác nhận các lần giao.
>
> Ví dụ, [quorum queue](../03-queues/03-01-quorum-queues.md) giới hạn prefetch tối đa của consumer ở mức 2.000, để hạn chế khả năng log Raft tăng mất kiểm soát, tương tự cách quorum queue [thực thi thời gian chờ ack](../02-consuming-messages/02-00-consumers.md#acknowledgement-timeout) với consumer.
>
> Như phần [Chế độ ack, prefetch và thông lượng](#channel-qos-prefetch-throughput) bên dưới giải thích, xét về thông lượng của consumer, prefetch 2.000 không khác biệt đáng kể so với 300.
>
> Khi thông lượng tối đa là ưu tiên cao nhất, hãy dùng [stream và stream phân vùng](../04-streams/04-00-streams.md) với client giao thức RabbitMQ Stream thay vì tăng prefetch của channel.

#### Prefetch theo channel, theo consumer và toàn cục (Per-channel, Per-consumer and Global Prefetch)

Có thể cấu hình QoS cho một channel hoặc một consumer cụ thể. Hướng dẫn [Consumer Prefetch](../02-consuming-messages/02-02-consumer-prefetch.md) giải thích ảnh hưởng của phạm vi này.

#### Prefetch và consumer kiểu polling (Prefetch and Polling Consumers)

Thiết lập QoS prefetch không ảnh hưởng tới message lấy bằng `basic.get` ("pull API"), ngay cả ở chế độ xác nhận thủ công.

<a id="channel-qos-prefetch-throughput"></a>
### Chế độ ack của consumer, prefetch và thông lượng (Consumer Acknowledgement Modes, Prefetch and Throughput)

Chế độ ack và giá trị QoS prefetch ảnh hưởng đáng kể tới thông lượng của consumer. Nói chung, tăng prefetch sẽ cải thiện tốc độ giao message cho consumer. Chế độ ack tự động cho tốc độ giao tốt nhất có thể. Tuy nhiên, trong cả hai trường hợp, số message đã giao nhưng chưa xử lý cũng tăng, kéo theo consumer tốn RAM hơn.

Cần thận trọng khi dùng chế độ ack tự động, hoặc ack thủ công với prefetch không giới hạn. Consumer tiêu thụ nhiều message mà không ack sẽ làm tăng mức dùng bộ nhớ trên node mà nó kết nối tới. Tìm giá trị prefetch phù hợp là việc thử và điều chỉnh, và khác nhau tùy khối lượng công việc. Giá trị trong khoảng 100 đến 300 thường cho thông lượng tối ưu mà không có nhiều nguy cơ làm consumer quá tải. Giá trị cao hơn thường [gặp quy luật lợi ích giảm dần](https://www.rabbitmq.com/blog/2014/04/14/finding-bottlenecks-with-rabbitmq-3-3).

Giá trị prefetch 1 là thận trọng nhất. Nó làm giảm thông lượng đáng kể, nhất là trong môi trường mà connection của consumer có độ trễ cao. Với nhiều ứng dụng, giá trị cao hơn sẽ phù hợp và tối ưu.

<a id="automatic-requeueing"></a>
### Khi consumer lỗi hoặc mất connection: tự động đưa lại vào queue (When Consumers Fail or Lose Connection: Automatic Requeueing)

Khi dùng ack thủ công, mọi lần giao (message) chưa được ack sẽ tự động được đưa lại vào queue khi channel (hoặc connection) đã nhận nó bị đóng. Điều này bao gồm client mất connection TCP, ứng dụng (tiến trình) consumer bị lỗi, và protocol exception ở cấp channel (trình bày bên dưới).

Lưu ý rằng cần một khoảng thời gian để [phát hiện client không khả dụng](../07-protocols/07-04-heartbeats.md).

Do hành vi này, consumer phải sẵn sàng xử lý việc giao lại, và nên được hiện thực với [tính idempotent](https://en.wikipedia.org/wiki/Idempotence). Message được giao lại có một thuộc tính boolean đặc biệt là `redeliver`, được RabbitMQ đặt là `true`. Với lần giao đầu tiên, nó là `false`. Lưu ý rằng consumer có thể nhận message đã từng được giao cho consumer khác.

<a id="consumer-acks-double-acking"></a>
### Lỗi phía client: ack hai lần và tag không xác định (Client Errors: Double Acking and Unknown Tags)

Nếu client ack cùng một delivery tag nhiều hơn một lần, RabbitMQ sẽ trả về lỗi channel như `PRECONDITION_FAILED - unknown delivery tag 100`. Channel exception tương tự cũng xảy ra nếu dùng delivery tag không xác định.

Một tình huống khác khiến broker báo "unknown delivery tag" là khi ack, dù dương hay âm, được gửi trên channel khác với channel đã nhận message. Phải ack trên cùng channel.

<a id="publisher-confirms"></a>
## Publisher confirm (Publisher Confirms)

Mạng có thể hỏng theo những cách không hiển nhiên, và phát hiện một số lỗi [cần thời gian](../07-protocols/07-04-heartbeats.md). Vì vậy, client đã ghi một hoặc một tập frame của giao thức (ví dụ một message được publish) vào socket của mình không thể mặc định rằng message đã tới server và được xử lý thành công. Nó có thể bị mất trên đường, hoặc bị chậm trễ đáng kể.

Với AMQP 0-9-1 tiêu chuẩn, cách duy nhất để bảo đảm message không bị mất là dùng transaction: chuyển channel sang chế độ transaction, rồi với mỗi message hoặc tập message thì publish và commit. Khi đó, transaction nặng nề một cách không cần thiết và làm thông lượng giảm 250 lần. Để khắc phục, một cơ chế xác nhận đã được đưa vào. Nó mô phỏng cơ chế acknowledgement của consumer vốn có trong giao thức.

Để bật confirm, client gửi method `confirm.select`. Tùy `no-wait` có được đặt hay không, broker có thể phản hồi bằng `confirm.select-ok`. Khi method `confirm.select` đã được dùng trên một channel, channel đó được gọi là ở chế độ confirm. Channel transaction không thể chuyển sang chế độ confirm, và khi channel đã ở chế độ confirm thì không thể chuyển thành transaction.

Khi channel ở chế độ confirm, cả broker và client đều đếm message (bắt đầu từ 1 ở lần `confirm.select` đầu tiên). Broker xác nhận message khi xử lý chúng, bằng cách gửi `basic.ack` trên cùng channel. Trường `delivery-tag` chứa số thứ tự của message được xác nhận. Broker cũng có thể đặt trường `multiple` trong `basic.ack` để cho biết mọi message cho tới và gồm cả message có số thứ tự đó đã được xử lý.

<a id="server-sent-nacks"></a>
### Acknowledgement âm cho việc publish (Negative Acknowledgments for Publishes)

Trong trường hợp ngoại lệ, khi broker không xử lý được message, thay vì `basic.ack`, broker gửi `basic.nack`. Ở đây, các trường của `basic.nack` có cùng ý nghĩa như các trường tương ứng trong `basic.ack`, và nên bỏ qua trường `requeue`. Khi nack một hoặc nhiều message, broker cho biết nó không xử lý được các message đó và từ chối nhận trách nhiệm về chúng; lúc này client có thể chọn publish lại.

Sau khi channel chuyển sang chế độ confirm, mọi message publish sau đó sẽ được confirm hoặc nack một lần. Không có bảo đảm nào về việc message được confirm nhanh tới đâu. Không message nào vừa được confirm vừa bị nack.

`basic.nack` chỉ được gửi khi có lỗi nội bộ xảy ra trong tiến trình Erlang phụ trách một queue.

<a id="when-publishes-are-confirmed"></a>
### Khi nào broker xác nhận message đã publish? (When Will Published Messages Be Confirmed by the Broker?)

Với message không định tuyến được, broker gửi confirm khi exchange xác minh rằng message sẽ không được định tuyến tới queue nào (trả về danh sách queue rỗng). Nếu message còn được publish với cờ mandatory, `basic.return` được gửi tới client trước `basic.ack`. Điều này cũng đúng với acknowledgement âm (`basic.nack`).

Với message định tuyến được, `basic.ack` được gửi khi message đã được mọi queue chấp nhận. Với message persistent được định tuyến tới queue durable, điều này **nghĩa là đã lưu xuống đĩa**. Với [quorum queue](../03-queues/03-01-quorum-queues.md), điều này nghĩa là một quorum replica đã chấp nhận và xác nhận message với leader được bầu.

<a id="publisher-confirms-latency"></a>
### Độ trễ ack cho message persistent (Ack Latency for Persistent Messages)

`basic.ack` cho message persistent được định tuyến tới queue durable được gửi sau khi message đã lưu xuống đĩa. Message store của RabbitMQ lưu message xuống đĩa theo lô sau mỗi khoảng thời gian (vài trăm mili giây) để giảm số lần gọi fsync(2), hoặc khi queue nhàn rỗi.

Nghĩa là dưới tải ổn định, độ trễ của `basic.ack` có thể lên tới vài trăm mili giây. Để cải thiện thông lượng, rất nên xử lý ack một cách bất đồng bộ (như một luồng), hoặc publish message theo lô rồi chờ các confirm chưa về. API chính xác cho việc này khác nhau giữa các client library.

<a id="publisher-confirms-ordering"></a>
### Thứ tự của publisher confirm (Ordering Considerations for Publisher Confirms)

Trong hầu hết trường hợp, RabbitMQ ack message cho publisher theo đúng thứ tự publish (điều này áp dụng cho message publish trên cùng một channel). Tuy nhiên, ack cho publisher được gửi bất đồng bộ, và có thể xác nhận một message hoặc một nhóm message. Thời điểm chính xác gửi confirm tùy vào delivery mode của message (persistent hay transient) và thuộc tính của (các) queue mà message được định tuyến tới (xem ở trên). Nói cách khác, các message khác nhau có thể sẵn sàng được ack ở những thời điểm khác nhau. Vì vậy, ack có thể tới theo thứ tự khác với thứ tự message. Nếu có thể, ứng dụng không nên phụ thuộc vào thứ tự ack.

<a id="publisher-confirms-and-guaranteed-delivery"></a>
### Publisher confirm và bảo đảm giao message (Publisher Confirms and Guaranteed Delivery)

Node RabbitMQ có thể mất message persistent nếu nó gặp lỗi trước khi các message đó được ghi xuống đĩa. Ví dụ, hãy xét kịch bản sau:

1. client publish một message persistent tới queue durable
2. client tiêu thụ message từ queue (lưu ý message là persistent và queue là durable), nhưng không bật confirm,
3. node broker gặp lỗi và được khởi động lại, rồi
4. client kết nối lại và bắt đầu tiêu thụ message

Lúc này, client có thể suy luận hợp lý rằng message sẽ được giao lại. Nhưng không phải vậy: việc khởi động lại đã khiến broker mất message. Để bảo đảm message được lưu bền, client nên dùng confirm. Nếu channel của publisher ở chế độ confirm, publisher sẽ **không** nhận được ack cho message bị mất (vì message chưa được ghi xuống đĩa).

<a id="limitations"></a>
## Hạn chế (Limitations)

<a id="maximum-delivery-tag"></a>
### Delivery tag tối đa (Maximum Delivery Tag)

Delivery tag là giá trị long 64 bit, nên giá trị tối đa của nó là `9223372036854775807`. Vì delivery tag có phạm vi theo từng channel, trên thực tế rất khó có chuyện publisher hoặc consumer vượt quá giá trị này.

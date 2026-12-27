# Stream và super stream (stream phân vùng) (Streams and Superstreams (Partitioned Streams))

> Nguồn: <https://www.rabbitmq.com/docs/streams>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="overview"></a>
## Stream là gì (What is a Stream)

RabbitMQ Streams là một cấu trúc dữ liệu bền, có nhân bản, làm được những việc giống queue: đệm message từ producer để consumer đọc. Tuy nhiên, stream khác queue ở hai điểm quan trọng: cách lưu trữ và cách tiêu thụ message.

Stream mô hình hóa một log message chỉ cho ghi thêm (append-only), có thể đọc đi đọc lại cho tới khi message hết hạn. Stream luôn bền và được nhân bản. Cách gọi kỹ thuật hơn cho hành vi này là "ngữ nghĩa consumer không phá hủy" (non-destructive consumer semantics).

Để đọc message từ một stream trong RabbitMQ, một hoặc nhiều consumer đăng ký vào stream và đọc cùng các message đó bao nhiêu lần tùy ý.

Có thể dùng dữ liệu trong stream qua client library RabbitMQ, hoặc qua plugin [giao thức nhị phân riêng](https://github.com/rabbitmq/rabbitmq-server/blob/main/deps/rabbitmq_stream/docs/PROTOCOL.adoc) cùng (các) client tương ứng. Cách thứ hai **rất được khuyến nghị**, vì nó cho dùng mọi tính năng riêng của stream và có thông lượng (hiệu năng) tốt nhất.

Hướng dẫn đi kèm, [Stream Client Connections](./04-02-stream-connections.md), giải thích client giao thức stream nên kết nối tới node nào của cluster để dữ liệu gần nhất và hiệu quả nhất (thông lượng, độ trễ).

> **Thông tin (info)**
>
> Ngoài stream, RabbitMQ còn hỗ trợ stream phân vùng, gọi là [super stream](#super-streams). Phần sau của hướng dẫn này trình bày chi tiết hơn về chúng.

Lúc này có thể bạn đang tự hỏi:

 * Vậy stream có thay thế queue không?
 * Tôi có nên bỏ queue không?

Câu trả lời là stream ra đời không phải để thay thế queue mà để bổ sung cho queue. Stream mở ra nhiều cơ hội cho những trường hợp sử dụng mới của RabbitMQ, được mô tả trong [Trường hợp nên dùng stream](#use-cases).

Nội dung dưới đây trình bày cách dùng stream, cùng các thao tác quản trị và bảo trì stream.

Bạn cũng nên xem thông tin về [stream plugin](./04-01-stream.md) để biết thêm về cách dùng stream với giao thức nhị phân RabbitMQ Stream, và [trang so sánh RabbitMQ core với stream plugin](./04-03-stream-core-plugin-comparison.md) để xem bảng tính năng.

<a id="use-cases"></a>
### Trường hợp nên dùng stream (Use Cases for Using Streams)

Ban đầu stream được phát triển cho 4 trường hợp nhắn tin mà các loại queue hiện có không đáp ứng được, hoặc đáp ứng nhưng có nhược điểm:

1. Fan-out lớn

    Khi muốn giao cùng một message cho nhiều subscriber, hiện người dùng phải bind một queue riêng cho mỗi consumer. Nếu số consumer lớn, cách này có thể kém hiệu quả, nhất là khi cần lưu bền và/hoặc nhân bản. Stream cho phép bao nhiêu consumer cũng được tiêu thụ cùng các message từ cùng một queue mà không xóa chúng, nên không cần bind nhiều queue. Consumer của stream còn có thể đọc từ replica, nhờ đó tải đọc được trải ra trong cluster.

2. Đọc lại (du hành thời gian)

    Mọi loại queue hiện tại của RabbitMQ đều có hành vi tiêu thụ kiểu phá hủy, tức message bị xóa khỏi queue khi consumer xử lý xong, nên không thể đọc lại message đã tiêu thụ. Stream cho phép consumer gắn vào bất kỳ điểm nào trong log và đọc từ đó.

3. Thông lượng cao

    Không loại queue bền nào có thông lượng cạnh tranh được với các hệ thống nhắn tin dựa trên log hiện có. Hiệu năng là một mục tiêu chính khi thiết kế stream.

4. Lượng tồn đọng lớn

    Hầu hết queue RabbitMQ được thiết kế để tiến dần về trạng thái rỗng và được tối ưu theo hướng đó, nên có thể chạy kém hơn khi có hàng triệu message trong một queue. Stream được thiết kế để lưu lượng dữ liệu lớn một cách hiệu quả, với chi phí bộ nhớ rất thấp.

<a id="usage"></a>
## Cách dùng RabbitMQ Streams (How to Use RabbitMQ Streams)

Client library AMQP 0.9.1 nào chỉ định được [đối số tùy chọn của queue và consumer](../03-queues/03-00-queues.md#optional-arguments) đều dùng được stream như queue AMQP 0.9.1 thông thường.

Giống như queue, trước hết phải khai báo stream.

<a id="declaring"></a>
### Khai báo stream (Declaring a RabbitMQ Stream)

Để khai báo stream, đặt đối số `x-queue-type` của queue là `stream` (mặc định là `classic`). Client phải cung cấp đối số này lúc khai báo; không thể đặt hay thay đổi nó bằng [policy](../../how-to-manage-rabbitmq/04-policies-and-parameters/04-01-policies.md). Lý do là định nghĩa policy hoặc policy đang áp dụng có thể thay đổi động, còn loại queue thì không. Phải chỉ định nó lúc khai báo.

Đoạn mã sau cho thấy cách tạo stream bằng [AMQP 0.9.1 Java client](https://www.rabbitmq.com/client-libraries/java-api-guide):

```java
ConnectionFactory factory = new ConnectionFactory();
Connection connection = factory.newConnection();
Channel channel = connection.createChannel();
channel.queueDeclare(
  "my-stream",
  true,         // durable
  false, false, // not exclusive, not auto-delete
  Collections.singletonMap("x-queue-type", "stream")
);
```

Khai báo queue với đối số `x-queue-type` là `stream` sẽ tạo một stream có replica trên mỗi node RabbitMQ đã cấu hình. Stream là hệ thống dựa trên quorum, nên rất nên dùng cluster có số node lẻ.

Stream vẫn là một queue AMQP 0.9.1, nên sau khi tạo có thể bind với bất kỳ exchange nào như mọi queue RabbitMQ khác.

Nếu khai báo bằng [management UI](../06-plugins/06-01-management.md), phải chọn loại `stream` ở danh sách queue type.

Stream hỗ trợ thêm các [đối số của queue](../03-queues/03-00-queues.md#optional-arguments) sau, cũng có thể cấu hình bằng [policy](../../how-to-manage-rabbitmq/04-policies-and-parameters/04-01-policies.md)

* `x-max-length-bytes`

Đặt kích thước tối đa của stream, tính bằng byte. Xem [lưu giữ dữ liệu](#retention). Mặc định: không đặt.

* `x-max-age`

Đặt tuổi tối đa của stream. Xem [lưu giữ dữ liệu](#retention). Mặc định: không đặt.

* `x-stream-max-segment-size-bytes`

Trên đĩa, stream được chia thành các file segment có kích thước cố định. Thiết lập này điều khiển kích thước của chúng, tính bằng byte. Mặc định: 500000000 byte.

* `x-stream-filter-size-bytes`

Kích thước tính bằng byte của Bloom filter dùng cho [việc lọc](./04-04-stream-filtering.md). Giá trị phải nằm trong khoảng 16 đến 255. Mặc định: 16 byte.

Dù có thể cấu hình `x-stream-max-segment-size-bytes` và `x-stream-filter-size-bytes` qua policy, chúng *chỉ* được áp dụng cho stream nếu policy đã được đặt (đã tồn tại) lúc khai báo stream. Nếu thay đổi các đối số này cho một stream khớp policy nhưng đã tồn tại từ trước, chúng **sẽ không thay đổi**, ngay cả khi policy có hiệu lực trong bản ghi queue cho thấy là có.

Vì vậy, tốt nhất chỉ nên cấu hình chúng bằng đối số của queue.

Ví dụ Java sau minh họa cách đặt đối số lúc khai báo stream trong mã ứng dụng:

```java
Map<String, Object> arguments = new HashMap<>();
arguments.put("x-queue-type", "stream");
// maximum stream size: 20 GB
arguments.put("x-max-length-bytes", 20_000_000_000);
// size of segment files: 100 MB
arguments.put("x-stream-max-segment-size-bytes", 100_000_000);
// size of stream bloom filter: 32
arguments.put("x-stream-filter-size-bytes", 32);

channel.queueDeclare(
  "my-stream",
  true,         // durable
  false, false, // not exclusive, not auto-delete
  arguments
);
```

### Thao tác của client (Client Operations)

<a id="consuming"></a>
#### Tiêu thụ (Consuming)

Vì stream không bao giờ xóa message, consumer nào cũng có thể bắt đầu đọc/tiêu thụ từ bất kỳ điểm nào trong log. Điều này do đối số `x-stream-offset` của consumer điều khiển. Nếu không chỉ định, consumer bắt đầu đọc từ offset tiếp theo được ghi vào log sau khi nó khởi động. Các giá trị sau được hỗ trợ:

 * `first` - bắt đầu từ message khả dụng đầu tiên trong log
 * `last` - bắt đầu đọc từ "chunk" message được ghi gần nhất *(chunk là đơn vị lưu trữ và truyền tải dùng trong stream; nói đơn giản, nó là một lô gồm từ vài tới vài nghìn message, tùy tốc độ message đi vào)*
 * `next` - giống như không chỉ định offset
 * Offset - giá trị số chỉ chính xác offset trong log để gắn vào. Nếu offset này không tồn tại, nó được kéo về đầu hoặc cuối log tương ứng.
 * Timestamp: giá trị timestamp chỉ điểm trong stream để gắn vào, dựa trên thời điểm message tới (không phải timestamp do ứng dụng cung cấp). Nó được kéo về offset gần nhất; nếu timestamp nằm ngoài khoảng của stream, nó được kéo về đầu hoặc cuối log tương ứng. Với AMQP 0.9.1, timestamp dùng thời gian POSIX với độ chính xác một giây, tức số giây kể từ 00:00:00 UTC ngày 1970-01-01. Vì stream được chia thành các chunk dùng chung một timestamp, consumer gắn vào ở ranh giới chunk và có thể nhận cả những message được publish ngay trước timestamp đã chỉ định.
 * Khoảng thời gian (interval) - giá trị chuỗi chỉ khoảng thời gian tính ngược từ hiện tại để gắn vào log. Cách viết giống `x-max-age` (xem [lưu giữ dữ liệu](#retention))

Đoạn mã sau cho thấy cách dùng offset `first`:

```java
channel.basicQos(100); // QoS must be specified
channel.basicConsume(
  "my-stream",
  false,
  Collections.singletonMap("x-stream-offset", "first"), // "first" offset specification
  (consumerTag, message) -> {
    // message processing
    // ...
   channel.basicAck(message.getEnvelope().getDeliveryTag(), false); // ack is required
  },
  consumerTag -> { });
```

Đoạn mã sau cho thấy cách chỉ định một offset cụ thể để tiêu thụ từ đó:

```java
channel.basicQos(100); // QoS must be specified
channel.basicConsume(
  "my-stream",
  false,
  Collections.singletonMap("x-stream-offset", 5000), // offset value
  (consumerTag, message) -> {
    // message processing
    // ...
   channel.basicAck(message.getEnvelope().getDeliveryTag(), false); // ack is required
  },
  consumerTag -> { });
```

Đoạn mã sau cho thấy cách chỉ định một timestamp cụ thể để tiêu thụ từ đó:

```java
// an hour ago
Date timestamp = new Date(System.currentTimeMillis() - 60 * 60 * 1_000)
channel.basicQos(100); // QoS must be specified
channel.basicConsume(
  "my-stream",
  false,
  Collections.singletonMap("x-stream-offset", timestamp), // timestamp offset
  (consumerTag, message) -> {
    // message processing
    // ...
   channel.basicAck(message.getEnvelope().getDeliveryTag(), false); // ack is required
  },
  consumerTag -> { });
```

#### Các thao tác khác trên stream (Other Stream Operations)

Các thao tác sau dùng tương tự như với classic queue và quorum queue, nhưng một số có hành vi riêng của loại queue này.

 * [Khai báo](#declaring)
 * Xóa queue
 * [Publisher confirm](../05-channels-and-reliability/05-02-confirms.md#publisher-confirms)
 * [Tiêu thụ](../02-consuming-messages/02-00-consumers.md) (subscription): để tiêu thụ phải đặt QoS prefetch. Ack hoạt động như cơ chế credit, giúp đẩy offset hiện tại của consumer tiến lên.
 * Đặt [QoS prefetch](#global-qos) cho consumer
 * [Acknowledgement của consumer](../05-channels-and-reliability/05-02-confirms.md) (lưu ý [các hạn chế về QoS prefetch](#global-qos))
 * Hủy consumer

<a id="single-active-consumer"></a>
### Tính năng Single Active Consumer cho stream (Single Active Consumer Feature for Streams)

Single active consumer cho stream có từ RabbitMQ 3.11 trở lên. Nó mang lại *tiêu thụ độc quyền* và *tính liên tục khi tiêu thụ* trên một stream. Khi nhiều instance consumer dùng chung stream và tên bật single active consumer, mỗi lúc chỉ một instance hoạt động và nhận message. Các instance khác ở trạng thái chờ.

Tính năng này có 2 lợi ích:

* Message được xử lý theo thứ tự: mỗi lúc chỉ có một consumer.
* Việc tiêu thụ được duy trì liên tục: một consumer trong nhóm sẽ tiếp quản nếu consumer đang hoạt động dừng hoặc crash.

[Bài blog](https://www.rabbitmq.com/blog/2022/07/05/rabbitmq-3-11-feature-preview-single-active-consumer-for-streams) này có thêm chi tiết về single active consumer cho stream.

<a id="super-streams"></a>
### Super stream (Super Streams)

Super stream là cách mở rộng quy mô bằng việc chia một stream lớn thành các stream nhỏ hơn. Chúng kết hợp với [single active consumer](#single-active-consumer) để giữ thứ tự message trong một partition. Super stream có từ RabbitMQ 3.11.

Super stream là một stream logic, gồm nhiều stream thông thường riêng lẻ. Đây là cách mở rộng việc publish và tiêu thụ với RabbitMQ Streams: một stream logic lớn được chia thành các stream partition, nhờ đó chia cả phần lưu trữ lẫn lưu lượng ra nhiều node của cluster.

Super stream vẫn là một thực thể logic: ứng dụng coi nó như một stream "lớn", nhờ sự thông minh của client library. Topology của super stream dựa trên [mô hình AMQP 0.9.1](https://www.rabbitmq.com/tutorials/amqp-concepts), tức là exchange, queue và các binding giữa chúng.

Có thể tạo topology của super stream bằng bất kỳ thư viện AMQP 0.9.1 nào, hoặc bằng [management plugin](../06-plugins/06-01-management.md): cần tạo một direct exchange, các stream "partition", rồi bind chúng với nhau. Tuy vậy, dùng lệnh `rabbitmq-streams add_super_stream` có thể dễ hơn. Sau đây là cách dùng lệnh này để tạo super stream `invoices` có 3 partition:

```bash
rabbitmq-streams add_super_stream invoices --partitions 3
```

Dùng `rabbitmq-streams add_super_stream --help` để biết thêm về lệnh.

Super stream phức tạp hơn stream riêng lẻ, nên không nên coi là giải pháp mặc định cho mọi trường hợp dùng stream. Chỉ cân nhắc super stream khi bạn chắc chắn đã chạm giới hạn của stream riêng lẻ.

[Bài blog](https://www.rabbitmq.com/blog/2022/07/13/rabbitmq-3-11-feature-preview-super-streams) này giới thiệu tổng quan về super stream.

<a id="feature-comparison"></a>
## So sánh tính năng: queue thông thường và stream (Feature Comparison: Regular Queues versus Streams)

Stream không hẳn là queue theo nghĩa truyền thống, nên không khớp hoàn toàn với ngữ nghĩa queue của AMQP 0.9.1. Nhiều tính năng mà các loại queue khác hỗ trợ không có ở stream, và sẽ không bao giờ có, do bản chất của loại queue này.

Client library AMQP 0.9.1 nào dùng được [queue thông thường](../03-queues/03-00-queues.md) đều dùng được stream, miễn là nó dùng acknowledgement của consumer.

Nhiều tính năng sẽ không bao giờ được stream hỗ trợ, do ngữ nghĩa đọc không phá hủy.

<a id="feature-matrix"></a>
### Bảng tính năng (Feature Matrix)

| Tính năng | Classic | Stream |
| :-------- | :------- | ------ |
| [Queue không bền](../03-queues/03-00-queues.md) | có | không |
| [Tính exclusive](../03-queues/03-00-queues.md) | có | không |
| Lưu bền theo từng message | theo từng message | luôn luôn |
| Thay đổi thành viên | không | thủ công |
| [TTL](../03-queues/03-03-ttl.md) | có | không (nhưng xem [Lưu giữ dữ liệu](#retention)) |
| [Giới hạn độ dài queue](../03-queues/03-04-maxlength.md) | có | không (nhưng xem [Lưu giữ dữ liệu](#retention)) |
| Giữ message trong bộ nhớ | xem [Classic Queues](../03-queues/03-02-classic-queues.md#memory) | không bao giờ |
| [Độ ưu tiên của message](../03-queues/03-07-priority.md) | có | không |
| [Độ ưu tiên của consumer](../02-consuming-messages/02-03-consumer-priority.md) | có | không |
| [Dead letter exchange](../03-queues/03-06-dlx.md) | có | không |
| Tuân theo [policy](../../how-to-manage-rabbitmq/04-policies-and-parameters/04-01-policies.md) | có | có (xem [Lưu giữ dữ liệu](#retention)) |
| Phản ứng với [cảnh báo bộ nhớ](../../how-to-manage-rabbitmq/08-resource-management/08-03-alarms.md) | có | không (dùng rất ít RAM) |
| Xử lý poison message | không | không |

#### Queue không bền (Non-durable Queues)

Stream luôn bền, đúng với [trường hợp sử dụng](#use-cases) mà chúng hướng tới; chúng không thể [không bền](../03-queues/03-00-queues.md#properties) như queue thông thường.

#### Tính exclusive (Exclusivity)

Stream luôn bền, đúng với [trường hợp sử dụng](#use-cases) mà chúng hướng tới; chúng không thể [exclusive](../03-queues/03-00-queues.md#exclusive-queues) như queue thông thường. Chúng không dành để dùng làm [queue tạm thời](../03-queues/03-00-queues.md#temporary-queues).

<a id="global-qos"></a>
#### QoS toàn cục (Global QoS)

Stream không hỗ trợ [QoS prefetch](../05-channels-and-reliability/05-02-confirms.md#channel-qos-prefetch) toàn cục, trong đó channel đặt một giới hạn prefetch duy nhất cho mọi consumer dùng channel đó. Nếu cố tiêu thụ từ stream trên channel có bật QoS toàn cục, sẽ nhận lỗi channel.

Hãy dùng [QoS prefetch theo từng consumer](../02-consuming-messages/02-02-consumer-prefetch.md), vốn là mặc định ở một số client phổ biến.

<a id="retention"></a>
## Lưu giữ dữ liệu (Data Retention)

Stream được hiện thực dưới dạng log trên đĩa, bất biến và chỉ cho ghi thêm. Nghĩa là log sẽ dài ra mãi cho tới khi hết đĩa. Để tránh tình huống này, có thể đặt cấu hình lưu giữ cho từng stream, để loại bỏ dữ liệu cũ nhất trong log theo tổng kích thước và/hoặc tuổi của dữ liệu log.

Có hai tham số điều khiển việc lưu giữ của stream, và có thể kết hợp chúng. Đặt chúng lúc khai báo bằng đối số của queue, hoặc bằng policy, vốn có thể cập nhật động. Policy được ưu tiên hơn đối số của queue.

 * `max-age`:

    đơn vị hợp lệ: Y, M, D, h, m, s

    ví dụ `7D` là một tuần

 * `max-length-bytes`:

    tổng kích thước tối đa, tính bằng byte

Lưu ý: việc lưu giữ được xét theo từng segment, nên còn một tham số nữa có ảnh hưởng là kích thước segment của stream. Stream luôn giữ lại ít nhất một segment, chừng nào segment đó chứa ít nhất một message. Khi dùng [theo dõi offset](#offset-tracking) do broker cung cấp, offset của mỗi consumer được lưu bền ngay trong stream dưới dạng dữ liệu không phải message.

<a id="performance"></a>
## Đặc tính hiệu năng (Performance Characteristics)

Vì stream lưu bền mọi dữ liệu xuống đĩa trước khi làm bất cứ điều gì, nên dùng đĩa nhanh nhất có thể.

Do stream thực hiện nhiều I/O đĩa, thông lượng của chúng giảm khi kích thước message tăng.

Giống như quorum queue, stream cũng chịu ảnh hưởng của kích thước cluster. Stream càng nhiều replica, thông lượng nói chung càng thấp, vì phải làm nhiều việc hơn để nhân bản dữ liệu và đạt đồng thuận.

<a id="replication-factor"></a>
### Điều khiển hệ số nhân bản ban đầu (Controlling the Initial Replication Factor)

Đối số `x-initial-cluster-size` của queue điều khiển số node RabbitMQ mà cluster stream ban đầu trải trên đó.

<a id="member-management"></a>
### Quản lý replica của stream (Managing Stream Replicas)

Người vận hành quản lý tường minh các replica của stream. Khi thêm node mới vào cluster, node đó không chứa replica stream nào, trừ khi người vận hành chủ động thêm nó vào tập replica của một stream.

Khi cần ngừng dùng một node (loại vĩnh viễn khỏi cluster), phải chủ động gỡ nó khỏi danh sách replica của mọi stream mà nó đang chứa replica.

Có hai [lệnh CLI](../../how-to-manage-rabbitmq/01-cli/01-00-cli.md) để thực hiện các thao tác trên, `rabbitmq-streams add_replica` và `rabbitmq-streams delete_replica`:

```bash
rabbitmq-streams add_replica [-p <vhost>] <stream-name> <node>
```

```bash
rabbitmq-streams delete_replica [-p <vhost>] <stream-name> <node>
```

Để thêm và gỡ replica thành công, stream coordinator phải khả dụng trong cluster.

Cần cẩn thận để không vô tình làm stream mất khả dụng do mất quorum trong lúc bảo trì có thay đổi thành viên.

Vì thông tin thành viên của stream không nằm trong chính stream, hiện chưa thể làm cho việc thêm replica hoàn toàn an toàn. Do đó, nếu đang có một replica chưa đồng bộ, không thể thêm replica khác và sẽ nhận lỗi.

Khi thay một node của cluster, cách an toàn hơn là thêm node mới trước, chờ nó đồng bộ xong, rồi mới ngừng dùng node cũ.

Có thể truy vấn trạng thái nhân bản của stream bằng lệnh sau:

```bash
rabbitmq-streams stream_status [-p <vhost>] <stream-name>
```

Ngoài ra, có thể khởi động lại stream bằng:

```bash
rabbitmq-streams restart_stream [-p <vhost>] <stream-name>
```

<a id="behaviour"></a>
## Hành vi của stream (Stream Behaviour)

Mỗi stream có một thành viên ghi chính (leader) và không hoặc nhiều replica.

<a id="leader-election"></a>
### Bầu leader và xử lý lỗi (Leader Election and Failure Handling)

Khi khai báo stream mới, tập node chứa replica được chọn ngẫu nhiên, nhưng luôn có node mà client khai báo stream đang kết nối tới.

Có ba cách điều khiển replica nào làm leader ban đầu: dùng [đối số tùy chọn của queue](../03-queues/03-00-queues.md#optional-arguments) `x-queue-leader-locator`, đặt khóa policy `queue-leader-locator`, hoặc định nghĩa khóa `queue_leader_locator` trong [file cấu hình](../../how-to-manage-rabbitmq/02-configuration/02-00-configure.md#configuration-files). Các giá trị có thể dùng:

 * `client-local`: chọn node mà client khai báo stream đang kết nối tới. Đây là giá trị mặc định.
 * `balanced`: nếu tổng số queue dưới 1000 (classic queue, quorum queue và stream), chọn node chứa ít leader stream nhất. Nếu tổng số queue trên 1000, chọn một node ngẫu nhiên.

Stream cần một quorum các node đã khai báo khả dụng thì mới hoạt động. Khi node RabbitMQ chứa *leader* của stream bị lỗi hoặc bị dừng, một node khác chứa *replica* của stream đó sẽ được bầu làm leader và tiếp tục nhận thao tác.

Replica bị lỗi rồi tham gia lại sẽ đồng bộ lại ("bắt kịp") với leader. Tương tự quorum queue, lỗi tạm thời của một replica không đòi hỏi đồng bộ lại toàn bộ từ leader hiện tại. Nếu replica tham gia lại bị chậm hơn leader, chỉ phần chênh lệch được truyền. Quá trình "bắt kịp" này không ảnh hưởng tới tính sẵn sàng của leader.

Phải chủ động thêm replica. Khi [thêm](#member-management) một replica mới, nó đồng bộ toàn bộ trạng thái stream từ leader, tương tự replica quorum queue mới thêm.

<a id="quorum-requirements"></a>
### Khả năng chịu lỗi và số replica trực tuyến tối thiểu (Fault Tolerance and Minimum Number of Replicas Online)

Hệ thống đồng thuận có thể đưa ra một số bảo đảm về an toàn dữ liệu. Các bảo đảm này đòi hỏi một số điều kiện, như cần tối thiểu ba node trong cluster để có khả năng chịu lỗi, và cần hơn một nửa số thành viên khả dụng thì mới hoạt động được.

Bảng sau mô tả khả năng chịu lỗi của cluster theo kích thước:

| Số node trong cluster | Số node lỗi chịu được | Chịu được phân vùng mạng |
| :------------------: | :-----------------------------: | :-----------------------------: |
| 1                    | 0                               | không áp dụng |
| 2                    | 0                               | không |
| 3                    | 1                               | có |
| 4                    | 1                               | có, nếu một phía có đa số |
| 5                    | 2                               | có |
| 6                    | 2                               | có, nếu một phía có đa số |
| 7                    | 3                               | có |
| 8                    | 3                               | có, nếu một phía có đa số |
| 9                    | 4                               | có |

<a id="data-safety"></a>
### An toàn dữ liệu khi dùng stream (Data Safety when using Streams)

Stream nhân bản dữ liệu qua nhiều node, và publisher confirm chỉ được gửi khi dữ liệu đã được nhân bản tới một quorum replica của stream.

Stream luôn lưu dữ liệu trên đĩa. Tuy nhiên, chúng không chủ động flush (fsync) dữ liệu từ page cache của hệ điều hành xuống thiết bị lưu trữ bên dưới, mà để hệ điều hành làm việc đó khi cần. Nghĩa là server bị tắt đột ngột có thể gây mất dữ liệu cho các replica nằm trên node đó. Về lý thuyết, điều này mở ra khả năng mất dữ liệu đã được confirm, nhưng xác suất xảy ra khi vận hành bình thường là rất nhỏ, và dữ liệu mất trên một node thường sẽ được nhân bản lại từ các node khác trong hệ thống.

Nếu cần an toàn dữ liệu hơn, hãy cân nhắc dùng quorum queue, vì publisher confirm của nó chỉ được gửi khi ít nhất một quorum node đã ghi *và* flush dữ liệu xuống đĩa.

***Không có bảo đảm nào cho message chưa được xác nhận bằng cơ chế publisher confirm***. Những message đó có thể mất "giữa đường", trong bộ đệm của hệ điều hành, hoặc không tới được leader của stream.

<a id="availability"></a>
### Tính sẵn sàng của stream (Stream Availability)

Stream chịu được việc một thiểu số replica không khả dụng mà ít hoặc không ảnh hưởng tới tính sẵn sàng.

Lưu ý rằng tùy [chiến lược xử lý phân vùng](../../how-to-manage-rabbitmq/07-clustering/07-03-partitions.md) đang dùng, RabbitMQ có thể tự khởi động lại trong lúc khôi phục và reset node, nhưng chừng nào điều đó không xảy ra, bảo đảm này vẫn đúng.

Ví dụ, stream có ba replica chịu được một node lỗi mà không mất tính sẵn sàng. Stream có năm replica chịu được hai, v.v.

Nếu không thể khôi phục một quorum node (chẳng hạn 2 trong 3 node RabbitMQ bị mất vĩnh viễn), queue sẽ vĩnh viễn không khả dụng, và nhiều khả năng cần người vận hành can thiệp để khôi phục.

<a id="configuration"></a>
## Cấu hình stream (Configuring Streams)

Về cổng, TLS và các cấu hình khác của giao thức stream, xem [hướng dẫn Stream plugin](./04-01-stream.md). Về các cổng cần cho việc nhân bản stream, xem [hướng dẫn Networking](../../how-to-manage-rabbitmq/06-networking/06-01-networking.md#ports).

<a id="resource-use"></a>
## Stream dùng tài nguyên thế nào (How Streams Use Resources)

Stream thường tốn ít CPU và bộ nhớ hơn quorum queue.

Mọi dữ liệu được lưu trên đĩa, chỉ dữ liệu chưa ghi mới nằm trong bộ nhớ.

Vì stream thực hiện nhiều I/O đĩa, chúng dùng nhiều [page cache của kernel](../../how-to-manage-rabbitmq/08-resource-management/08-02-memory-use.md#page-cache), điều này có ảnh hưởng quan trọng tới [việc giám sát bộ nhớ khi triển khai bằng container](../../how-to-manage-rabbitmq/08-resource-management/08-02-memory-use.md#containers).

<a id="offset-tracking"></a>
## Theo dõi offset khi dùng stream (Offset Tracking when using Streams)

Khi dùng tính năng theo dõi offset do broker cung cấp (hiện chỉ có khi dùng [Stream plugin](./04-01-stream.md)), offset được lưu bền ngay trong stream dưới dạng dữ liệu không phải message. Nghĩa là mỗi lần yêu cầu lưu offset, stream sẽ lớn thêm một chút trên đĩa.

<a id="deduplication-published-messages"></a>
## Loại trùng message đã publish (Deduplication of Published Messages)

RabbitMQ Stream có thể phát hiện và lọc bỏ message publish trùng lặp, dựa trên 2 yếu tố phía client: *tên producer* và *publishing ID của message*.

Ứng dụng client chủ động chọn bật loại trùng cho một producer nhất định. Cách dùng tùy vào client library; phần này trình bày những điều cơ bản. Xem tài liệu của client library bạn đang dùng để biết chi tiết API. Loại trùng không được bật mặc định trong các client library cho stream do đội ngũ RabbitMQ duy trì.

### Tên producer (Producer Name)

Tên producer phải là duy nhất với một stream. Mỗi lúc chỉ nên có một producer mang một tên nhất định trên một stream, vì loại trùng không hỗ trợ publish đồng thời (publishing ID có thể xen kẽ nhau khi có nhiều instance producer chạy đồng thời). Tên producer nên ổn định qua các lần khởi động lại ứng dụng và dễ hiểu với người đọc. Những tên như `online-shop-order` hay `online-shop-invoice` tốt hơn một chuỗi ngẫu nhiên như `3d235e79-047a-46a6-8c80-9d159d3e1b05`.

<a id="publishing-id"></a>
### Publishing ID

Publishing ID là một dãy tăng nghiêm ngặt. Ứng dụng publish phải tăng nó với mỗi message gửi đi. Các quy tắc cho dãy publishing ID: phải tăng nghiêm ngặt, có thể có khoảng trống trong dãy (ví dụ 0, 1, 2, 3, 6, 7, 9, 10, v.v.), và không nhất thiết bắt đầu từ 0.

### Cách loại trùng hoạt động (How Deduplication Works)

Broker theo dõi publishing ID cao nhất mà một producer có tên đã gửi trên một stream ("giới hạn"). Broker lọc bỏ mọi message gửi tới có publishing ID nhỏ hơn hoặc bằng giới hạn này. Tuy vậy nó vẫn gửi confirm, báo cho producer biết message đã được ghi nhận và không cần gửi lại.

Message có giá trị lớn hơn giới hạn hiện tại sẽ được lưu, được confirm và đặt ra giới hạn mới.

Khi tạo producer có tên, ứng dụng client có thể hỏi broker publishing ID cuối cùng của nó. Sau đó ứng dụng có thể tiếp tục publish từ chỗ đã dừng.

Một cách hình dung tốt về producer có tên và bật loại trùng là coi producer như đang đi qua từng dòng của một file. Mỗi dòng là một message, và publishing ID là số thứ tự dòng.

### Ví dụ (Examples)

Hãy xem vài ví dụ để hiểu cách loại trùng hoạt động. Trong các ví dụ, "publish message 2" nghĩa là publish một message có nội dung bất kỳ và dùng 2 làm publishing ID.

#### Publish rồi khởi động lại (Publishing and Restarting)

Ứng dụng client làm như sau:
 * khai báo producer có tên để bật loại trùng
 * publish message 1, message 2, message 3
 * nhận confirm bất đồng bộ từ broker cho từng message
 * publish message 4
 * bị crash

Giả sử broker đã nhận message 4 và gửi confirm, nhưng ứng dụng crash trước khi nhận được confirm.

Ứng dụng khởi động lại:
 * khai báo publisher với cùng tên
 * hỏi broker publishing ID cuối cùng
 * nhận publishing ID 4 từ broker
 * "cuộn" tới message 4 (xem phép so sánh với file ở trên)
 * publish lại message 4
 * nhận confirm cho message 4 (broker lọc bỏ message nhưng vẫn gửi confirm)
 * publish message 5, v.v.

Ứng dụng có thể publish ngay message 5, vì broker đã trả về 4 là publishing ID cuối cùng nó nhận được. Nhưng ứng dụng chọn publish lại message 4, vì nó chưa từng nhận confirm cho message này. Dù sao broker cũng lọc bỏ message 4 và gửi confirm, cho ứng dụng biết message 4 đã được lưu an toàn và có thể chuyển sang message tiếp theo.

#### Dùng sai tính năng loại trùng (Misusing Deduplication)

Ứng dụng client làm như sau:
 * khai báo producer có tên để bật loại trùng
 * publish message 1, message 2, message 3
 * nhận confirm bất đồng bộ từ broker cho từng message
 * publish message 10
 * nhận confirm bất đồng bộ cho message 10
 * publish message 4
 * nhận confirm bất đồng bộ cho message 4

Ứng dụng nhận được confirm cho message 4, nhưng broker đã lọc bỏ message này, vì lúc đó giới hạn là 10. Broker chỉ theo dõi publishing ID cao nhất, không theo dõi từng publishing ID. Message 4 có publishing ID nhỏ hơn giới hạn hiện tại là 10 (do message 10 đặt), nên bị lọc bỏ, dù trước đó nó chưa từng được publish hay lưu.

Có thể nghĩ rằng broker đang đánh lừa ứng dụng, nhưng thật ra ứng dụng dùng sai tính năng loại trùng. Nó dùng 10 rồi đến 4 làm publishing ID, vi phạm yêu cầu dãy tăng nghiêm ngặt. Theo phép so sánh với file ở trên, ứng dụng đã cuộn xuống dòng 10 rồi quay lại dòng 4. Loại trùng không xử lý trường hợp này.

### Tìm hiểu thêm (Going Further)

Xem tài liệu của [client library cho stream](./04-01-stream.md) bạn dùng để biết thêm về loại trùng.

Xem thêm [bài blog về loại trùng](https://www.rabbitmq.com/blog/2021/07/28/rabbitmq-streams-message-deduplication) để có ví dụ từng bước.

[Effectively-Once Stream Processing](./04-05-stream-effectively-once-processing.md) cho thấy cách dùng offset của message trong stream nguồn làm publishing ID, nhờ đó vòng lặp đọc-xử lý-ghi có tính effectively-once (điều mà các hệ thống khác gọi là exactly-once).

<a id="limitations"></a>
## Hạn chế (Limitations)

<a id="limitations-message-encoding"></a>
### Mã hóa message (Message Encoding)

Bên trong, stream lưu message dưới dạng dữ liệu mã hóa theo AMQP 1.0. Nghĩa là khi publish bằng AMQP 0.9.1, sẽ có một bước chuyển đổi. Dù mô hình dữ liệu của AMQP 1.0 hầu như chứa được toàn bộ mô hình dữ liệu của AMQP 0.9.1, vẫn có một số hạn chế. Nếu message AMQP 0.9.1 có header với giá trị phức tạp như mảng hoặc bảng, các header này sẽ không được chuyển đổi. Lý do là header được lưu thành application properties trong message AMQP 1.0, vốn chỉ chứa được giá trị kiểu đơn giản như chuỗi và số.

<a id="limitations-ui-metrics"></a>
### Độ chính xác của số liệu trên UI (UI Metric Accuracy)

Management UI có thể hiển thị số message hơi lớn hơn số thực có trong stream. Do cách hiện thực phần lưu trữ của stream, thông tin theo dõi offset cũng được đếm là message, khiến số message lớn hơn thực tế. Với hầu hết hệ thống, điều này không tạo ra khác biệt thực tế nào.

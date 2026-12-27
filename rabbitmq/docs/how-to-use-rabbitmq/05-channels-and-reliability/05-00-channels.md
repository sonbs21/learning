# Channel (Channels)

> Nguồn: <https://www.rabbitmq.com/docs/channels>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="overview"></a>
## Tổng quan (Overview)

Hướng dẫn này trình bày các chủ đề liên quan tới channel, một khái niệm riêng của [AMQP 0-9-1](https://www.rabbitmq.com/tutorials/amqp-concepts). Channel không thể tồn tại nếu không có connection, nên rất nên đọc [hướng dẫn về Connection](../07-protocols/07-02-connections.md) trước.

Hướng dẫn này gồm:

 * [Những điều cơ bản](#basics) về channel
 * [Vòng đời của channel](#lifecycle)
 * [Channel exception](#error-handling) (lỗi) và ý nghĩa của chúng
 * [Mức dùng tài nguyên](#resource-usage) của channel
 * [Giám sát](#monitoring), các số liệu liên quan tới channel và cách nhận ra sự cố thường gặp
 * [Flow control](#flow-control)

và các chủ đề khác liên quan tới connection.

<a id="basics"></a>
## Những điều cơ bản (The Basics)

Một số ứng dụng cần nhiều kết nối logic tới broker. Tuy nhiên, không nên mở nhiều connection TCP cùng lúc, vì như vậy tốn tài nguyên hệ thống và khó cấu hình firewall hơn. Connection AMQP 0-9-1 được ghép kênh bằng các `channel`, có thể hình dung là "những connection nhẹ dùng chung một connection TCP".

Mọi thao tác giao thức mà client thực hiện đều diễn ra trên một channel. Giao tiếp trên một channel tách biệt hoàn toàn với giao tiếp trên channel khác, vì vậy mỗi method của giao thức cũng mang theo một channel ID (còn gọi là số channel). Đây là số nguyên mà cả broker và client dùng để biết method đó thuộc channel nào.

Channel chỉ tồn tại trong phạm vi một connection, không bao giờ tồn tại độc lập. Khi connection bị đóng, mọi channel trên đó cũng bị đóng.

Với ứng dụng dùng nhiều thread/process để xử lý, cách rất phổ biến là mở một channel mới cho mỗi thread/process và không dùng chung channel giữa chúng.

<a id="lifecycle"></a>
## Vòng đời của channel (Channel Lifecycle)

### Mở channel (Opening Channels)

Ứng dụng mở channel ngay sau khi mở [connection](../07-protocols/07-02-connections.md) thành công.

Đây là ví dụ với Java client, mở một channel mới có channel ID được cấp tự động, sau khi mở một connection mới:

```java
ConnectionFactory cf = new ConnectionFactory();
Connection conn = cf.createConnection();

Channel ch = conn.createChannel();

// ... use the channel to declare topology, publish, consume
```

Trong .NET client, channel được biểu diễn bằng interface `IModel`, nên các tên trong API khác đi:

```csharp
var cf = new ConnectionFactory();
var conn = cf.newConnection();

// the .NET client calls channels "models"
var ch = conn.CreateModel();

// ... use the channel to declare topology, publish, consume
```

Giống như connection, channel được thiết kế để sống lâu. Nghĩa là không cần mở một channel cho mỗi thao tác, và làm vậy rất kém hiệu quả, vì mở channel tốn một lượt đi về trên mạng.

### Đóng channel (Closing Channels)

Khi không còn cần channel, nên đóng nó. Channel đã đóng sẽ không dùng được nữa, và tài nguyên của nó được lên lịch thu hồi:

```java
Channel ch = conn.createChannel();

// do some work

// close the channel when it is no longer needed

ch.close();
```

Cùng ví dụ đó với .NET client:

```csharp
var ch = await conn.CreateChannelAsync();

// do some work

// close the channel when it is no longer needed

ch.Close();
```

Như đã nói ở trên, không thể dùng channel đã đóng. Cố thực hiện thao tác trên channel đã đóng sẽ gây ra exception, cho biết channel đã bị đóng.

Khi connection của channel bị đóng, channel cũng bị đóng.

Nếu channel bị đóng ngay sau khi consumer [ack một số lần giao](./05-02-confirms.md) trên đó, các ack có thể tới hoặc không tới được queue đích trước khi channel kết thúc. Khi đó, những message có ack còn đang chờ trên channel sẽ tự động được đưa lại vào queue sau khi channel đóng.

Tình huống này thường xảy ra với khối lượng công việc dùng channel sống ngắn. Dùng channel sống lâu và thiết kế consumer xử lý được việc giao lại sẽ giảm nhẹ hành vi trên. Channel sống lâu thường cũng cho hiệu năng tốt hơn. Lưu ý rằng message được giao lại sẽ được [đánh dấu rõ ràng](../02-consuming-messages/02-00-consumers.md#message-properties).

<a id="error-handling"></a>
### Channel và xử lý lỗi (Channels and Error Handling)

Ở phần trên, channel do ứng dụng đóng. Còn một cách khác khiến channel bị đóng: do protocol exception.

Giao thức coi một số tình huống là lỗi khôi phục được (lỗi "mềm"). Chúng làm channel bị đóng, nhưng ứng dụng có thể mở channel khác và thử khôi phục hoặc thử lại một số lần. Các ví dụ thường gặp nhất:

 * [Khai báo lại queue đã có](../03-queues/03-00-queues.md#property-equivalence) hoặc exchange đã có với thuộc tính không khớp sẽ thất bại với lỗi `406 PRECONDITION_FAILED`
 * [Truy cập tài nguyên](../../how-to-manage-rabbitmq/03-authentication-and-authorization/03-00-access-control.md) mà người dùng không được phép truy cập sẽ thất bại với lỗi `403 ACCESS_REFUSED`
 * Bind một queue không tồn tại hoặc một exchange không tồn tại sẽ thất bại với lỗi `404 NOT_FOUND`
 * Tiêu thụ từ queue không tồn tại sẽ thất bại với lỗi `404 NOT_FOUND`
 * Publish tới exchange không tồn tại sẽ thất bại với lỗi `404 NOT_FOUND`
 * Truy cập [queue exclusive](../03-queues/03-00-queues.md#exclusive-queues) từ connection khác với connection đã khai báo nó sẽ thất bại với lỗi `405 RESOURCE_LOCKED`

Client library có cách để theo dõi và phản ứng với channel exception. Ví dụ, Java client có [cách đăng ký error handler](https://www.rabbitmq.com/client-libraries/java-api-guide#shutdown) và truy cập lý do channel bị tắt (đóng).

Mọi thao tác trên channel đã đóng đều thất bại với exception. Lưu ý rằng khi RabbitMQ đóng channel, nó thông báo cho client bằng một method bất đồng bộ của giao thức. Nói cách khác, thao tác gây ra channel exception không thất bại ngay, mà handler cho sự kiện đóng channel sẽ được gọi ngay sau đó.

Một số client library có thể dùng thao tác chặn (blocking), chờ phản hồi. Khi đó chúng có thể báo channel exception theo cách khác, ví dụ bằng runtime exception, một kiểu lỗi, hoặc cách khác phù hợp với ngôn ngữ.

Xem [tài liệu tham chiếu AMQP 0-9-1](https://github.com/rabbitmq/amqp-0.9.1-spec/) để có danh sách mã lỗi đầy đủ hơn.

<a id="resource-usage"></a>
## Mức dùng tài nguyên (Resource Usage)

Mỗi channel tốn một lượng bộ nhớ tương đối nhỏ ở client. Tùy cách hiện thực của client library, nó còn có thể dùng một thread pool riêng (hoặc tương tự) để điều phối các thao tác của consumer, tức là một hoặc nhiều thread (hoặc tương tự).

Mỗi channel cũng tốn một lượng bộ nhớ tương đối nhỏ trên node mà client kết nối tới, cộng vài tiến trình Erlang. Vì một node thường phục vụ nhiều connection và channel, ảnh hưởng của việc dùng quá nhiều channel hoặc rò rỉ channel sẽ thể hiện chủ yếu ở [số liệu](#monitoring) của node RabbitMQ chứ không phải của client.

Do cả hai yếu tố này, rất nên giới hạn số channel dùng trên mỗi connection. Hướng dẫn chung là hầu hết ứng dụng chỉ cần dưới 10 channel mỗi connection. Những ứng dụng có mức đồng thời đặc biệt cao (thường là [consumer](../02-consuming-messages/02-00-consumers.md)) có thể bắt đầu với một channel cho mỗi thread/process/coroutine, rồi chuyển sang dùng pool channel khi số liệu cho thấy mô hình ban đầu không còn trụ được, ví dụ vì tốn quá nhiều bộ nhớ.

Xem phần [Giám sát, số liệu và chẩn đoán](#monitoring) để biết cách xem channel, số channel trên một connection, tốc độ đóng/mở channel, v.v.

<a id="channel-max"></a>
### Số channel tối đa trên mỗi connection (Maximum Number of Channels per Connection)

Số channel tối đa có thể mở đồng thời trên một connection được client và server thương lượng lúc kết nối. Có thể cấu hình giá trị này ở cả RabbitMQ và client library.

Phía server, giới hạn do `max_channels_per_connection` điều khiển (`channel_max` vẫn là tên thay thế được hỗ trợ):

```ini
# no more 100 channels can be opened on a connection at the same time
max_channels_per_connection = 100
```

Nếu vượt giới hạn đã cấu hình, connection sẽ bị đóng với lỗi nghiêm trọng (fatal):

```ini
2019-02-11 16:04:06.296 [error] <0.887.0> Error on AMQP connection <0.887.0> (127.0.0.1:49956 -> 127.0.0.1:5672, vhost: '/', user: 'guest', state: running), channel 23:
 operation none caused a connection exception not_allowed: "number of channels opened (22) has reached the negotiated channel_max (22)"
```

Có thể cấu hình client để cho phép ít channel hơn trên mỗi connection. Với [RabbitMQ Java client](https://www.rabbitmq.com/client-libraries/java-api-guide), phương thức điều khiển giới hạn là `ConnectionFactory#setRequestedChannelMax`:

```java
ConnectionFactory cf = new ConnectionFactory();
// Ask for up to 32 channels per connection. Will have an effect as long as the server is configured
// to use a higher limit, otherwise the server's limit will be used.
cf.setRequestedChannelMax(32);
```

Với [RabbitMQ .NET client](https://www.rabbitmq.com/client-libraries/dotnet-api-guide), dùng thuộc tính `ConnectionFactory#RequestedChannelMax`:

```csharp
var cf = new ConnectionFactory();
// Ask for up to 32 channels per connection. Will have an effect as long as the server is configured
// to use a higher limit, otherwise the server's limit will be used.
cf.RequestedChannelMax = 32;
```

Giá trị thấp hơn trong hai giá trị sẽ được dùng: không thể cấu hình client để cho phép nhiều channel hơn mức tối đa của server. Client cố làm vậy sẽ gặp lỗi có dạng như sau trong log:

```ini
2019-02-11 16:03:16.543 [error] <0.882.0> closing AMQP connection <0.882.0> (127.0.0.1:49911 -> 127.0.0.1:5672):
failed to negotiate connection parameters: negotiated channel_max = 2047 is higher than the maximum allowed value (32)
```

### Số channel tối đa trên mỗi node (Maximum number of Channels per Node)

Có thể cấu hình số channel tối đa được mở trên mỗi node trong cluster bằng tham số cấu hình `channel_max_per_node`:

```ini
# no more than 500 channels can be opened on each node at the same time
channel_max_per_node = 500
```

<a id="monitoring"></a>
## Giám sát, số liệu và chẩn đoán (Monitoring, Metrics and Diagnostics)

Vì ảnh hưởng tới mức dùng tài nguyên của node, số channel đang mở và tốc độ mở/đóng channel là những số liệu quan trọng của hệ thống, nên được [giám sát](../../how-to-monitor-rabbitmq/monitoring.md). Giám sát chúng giúp phát hiện một số sự cố thường gặp:

 * Rò rỉ channel
 * Channel đóng/mở liên tục

Cả hai cuối cùng đều làm node cạn [tài nguyên](#resource-usage).

Số liệu của từng channel, như số [message chưa được ack](./05-02-confirms.md#acknowledgement-modes) hoặc tần suất thao tác `basic.get`, có thể giúp nhận ra điểm bất thường và kém hiệu quả trong hành vi của ứng dụng.

<a id="memory-use"></a>
### Mức dùng bộ nhớ (Memory Use)

Cả [hệ thống giám sát](../../how-to-monitor-rabbitmq/monitoring.md) lẫn người vận hành có thể cần xem channel tốn bao nhiêu bộ nhớ trên node, tổng số channel trên node, rồi xác định mỗi connection có bao nhiêu channel.

Số channel được hiển thị trong [management UI](../06-plugins/06-01-management.md) ở tab Overview, cùng với [số connection](../07-protocols/07-02-connections.md#monitoring). Lấy số channel chia cho số connection, người vận hành biết được số channel trung bình trên mỗi connection.

Để biết channel dùng bao nhiêu bộ nhớ trên node, dùng [`rabbitmq-diagnostics memory_breakdown`](https://www.rabbitmq.com/docs/man/rabbitmq-diagnostics.8):

```bash
rabbitmq-diagnostics memory_breakdown -q --unit mb
# => [elided for brevity]
# ...
# => connection_channels: 3.596 mb (2.27%)
# ...
# => [elided for brevity]
```

Xem chi tiết ở [hướng dẫn phân tích mức dùng bộ nhớ của RabbitMQ](../../how-to-manage-rabbitmq/08-resource-management/08-02-memory-use.md).

<a id="channel-leaks"></a>
### Rò rỉ channel (Channel Leaks)

Rò rỉ channel là tình trạng ứng dụng liên tục mở channel mà không đóng, hoặc chỉ đóng một phần trong số đó.

Rò rỉ channel cuối cùng sẽ làm cạn RAM và CPU của node (hoặc của nhiều node đích).

#### Số liệu liên quan (Relevant Metrics)

Tab Overview của Management UI cho biết tổng số channel trong mọi virtual host mà người dùng hiện tại có quyền truy cập:

![Tổng số channel trong management UI](https://raw.githubusercontent.com/rabbitmq/rabbitmq-website/main/docs/channels/mgmt-ui-global-channel-count.png)

Để xem số channel hiện có trên một connection cùng giới hạn channel của connection, vào tab Connections và bật các cột tương ứng nếu chúng chưa hiển thị:

![Số channel trên mỗi connection trong management UI](https://raw.githubusercontent.com/rabbitmq/rabbitmq-website/main/docs/channels/mgmt-ui-per-connection-channel-max-and-count.png)

Từ [RabbitMQ 3.7.9](https://www.rabbitmq.com/release-information), trang Overview và trang của từng node có biểu đồ tốc độ đóng/mở channel. Nếu tốc độ mở channel luôn cao hơn tốc độ đóng, đó là bằng chứng có ứng dụng đang rò rỉ channel:

![Số channel tăng dần trong management UI](https://raw.githubusercontent.com/rabbitmq/rabbitmq-website/main/docs/channels/mgmt-ui-channel-count-growth.png)

Để tìm connection nào làm rò rỉ channel, xem số channel trên mỗi connection như đã minh họa trong hướng dẫn này.

<a id="high-channel-churn"></a>
### Channel đóng/mở liên tục (High Channel Churn)

Hệ thống được coi là có tình trạng channel đóng/mở liên tục (high channel churn) khi cả tốc độ mở channel mới lẫn tốc độ đóng channel đều cao đều đặn. Điều này thường có nghĩa là ứng dụng dùng channel sống ngắn, hoặc channel hay bị đóng do exception ở cấp channel.

Dù với một số khối lượng công việc, đây là trạng thái tự nhiên của hệ thống, nên dùng channel sống lâu khi có thể.

[Management UI](../06-plugins/06-01-management.md) có biểu đồ tốc độ đóng/mở channel. Dưới đây là biểu đồ cho thấy mức đóng/mở khá thấp, với số channel mở và đóng gần như bằng nhau trong khoảng thời gian đó:

![Mức đóng/mở channel của node trong management UI](https://raw.githubusercontent.com/rabbitmq/rabbitmq-website/main/docs/channels/mgmt-ui-node-channel-churn.png)

Tuy tốc độ kết nối và ngắt kết nối tùy từng hệ thống, tốc độ luôn trên 100/giây thường cho thấy một hoặc nhiều ứng dụng quản lý connection chưa tối ưu, và thường đáng để điều tra.

![Mức đóng/mở channel cao trong management UI](https://raw.githubusercontent.com/rabbitmq/rabbitmq-website/main/docs/channels/mgmt-ui-high-channel-churn.png)

Lưu ý rằng một số client và runtime (đáng chú ý là PHP) không dùng connection sống lâu, nên việc chúng có tốc độ đóng/mở connection cao là điều dễ hiểu, trừ khi [dùng một proxy chuyên dụng](https://github.com/cloudamqp/amqproxy).

<a id="inspect-in-management-ui"></a>
### Xem channel và trạng thái của chúng trong Management UI (Inspecting Channels and Their State in Management UI)

Để xem channel trong management UI, vào tab Channels và thêm hoặc bớt cột khi cần:

![Danh sách channel trong management UI](https://raw.githubusercontent.com/rabbitmq/rabbitmq-website/main/docs/channels/mgmt-ui-channel-list.png)

<a id="inspect-using-cli-tools"></a>
### Xem channel và trạng thái của chúng bằng công cụ CLI (Inspecting Channels and Their State Using CLI Tools)

[`rabbitmqctl list_connections`](https://www.rabbitmq.com/docs/man/rabbitmqctl.8) và [`rabbitmqctl list_channels`](https://www.rabbitmq.com/docs/man/rabbitmqctl.8) là các lệnh chính để xem số channel trên mỗi connection và chi tiết của channel, như số consumer, [message chưa được ack](./05-02-confirms.md#acknowledgement-modes), [prefetch](./05-02-confirms.md#channel-qos-prefetch), v.v.

```bash
rabbitmqctl list_connections name channels -q
# => name	channels
# => 127.0.0.1:52956 -> 127.0.0.1:5672	10
# => 127.0.0.1:52964 -> 127.0.0.1:5672	33
```

Cột ngoài cùng bên phải là số channel trên connection.

Có thể ẩn tiêu đề bảng:

```bash
rabbitmqctl list_connections name channels -q --no-table-headers
# => 127.0.0.1:52956 -> 127.0.0.1:5672	10
# => 127.0.0.1:52964 -> 127.0.0.1:5672	33
```

Để xem từng channel, dùng [`rabbitmqctl list_channels`](https://www.rabbitmq.com/docs/man/rabbitmqctl.8):

```bash
rabbitmqctl list_channels -q
# => pid	user	consumer_count	messages_unacknowledged
# => <rabbit@mercurio.3.815.0>	guest	0	0
# => <rabbit@mercurio.3.820.0>	guest	0	0
# => <rabbit@mercurio.3.824.0>	guest	0	0
# => <rabbit@mercurio.3.828.0>	guest	0	0
# => <rabbit@mercurio.3.832.0>	guest	0	0
# => <rabbit@mercurio.3.839.0>	guest	0	0
# => <rabbit@mercurio.3.840.0>	guest	0	0
```

Có thể ẩn tiêu đề bảng:

```bash
rabbitmqctl list_channels -q --no-table-headers
# => <rabbit@mercurio.3.815.0>	guest	0	0
# => <rabbit@mercurio.3.820.0>	guest	0	0
# => <rabbit@mercurio.3.824.0>	guest	0	0
# => <rabbit@mercurio.3.828.0>	guest	0	0
# => <rabbit@mercurio.3.832.0>	guest	0	0
# => <rabbit@mercurio.3.839.0>	guest	0	0
# => <rabbit@mercurio.3.840.0>	guest	0	0
```

Có thể hiển thị một tập cột khác:

```bash
rabbitmqctl list_channels -q --no-table-headers vhost connection number  prefetch_count messages_unconfirmed
# => /	<rabbit@mercurio.3.799.0>	1	0	0
# => /	<rabbit@mercurio.3.802.0>	1	0	0
# => /	<rabbit@mercurio.3.799.0>	2	0	0
# => /	<rabbit@mercurio.3.799.0>	3	0	0
# => /	<rabbit@mercurio.3.802.0>	2	0	0
# => /	<rabbit@mercurio.3.802.0>	3	0	0
# => /	<rabbit@mercurio.3.799.0>	4	0	0
# => /	<rabbit@mercurio.3.802.0>	4	0	0
# => /	<rabbit@mercurio.3.799.0>	5	0	0
# => /	<rabbit@mercurio.3.799.0>	6	0	0
```

```bash
rabbitmqctl list_channels -s vhost connection number confirm
# => /	<rabbit@mercurio.3.799.0>	1	false
# => /	<rabbit@mercurio.3.802.0>	1	false
# => /	<rabbit@mercurio.3.799.0>	2	false
# => /	<rabbit@mercurio.3.799.0>	3	false
# => /	<rabbit@mercurio.3.802.0>	2	false
# => /	<rabbit@mercurio.3.802.0>	3	false
# => /	<rabbit@mercurio.3.799.0>	4	false
# => /	<rabbit@mercurio.3.802.0>	4	false
# => /	<rabbit@mercurio.3.799.0>	5	false
```

<a id="flow-control"></a>
## Flow control với publisher (Publisher Flow Control)

Channel publish message có thể chạy nhanh hơn các phần khác của hệ thống, thường là những queue bận rộn và queue có nhân bản. Khi đó, [flow control](../../how-to-manage-rabbitmq/08-resource-management/08-06-flow-control.md) được áp dụng cho channel đang publish, và theo đó là cả connection. Channel và connection chỉ tiêu thụ message thì không bị ảnh hưởng.

Với consumer chậm dùng [chế độ ack tự động](./05-02-confirms.md#acknowledgement-modes), rất có thể connection và channel sẽ gặp flow control khi ghi vào socket TCP.

Hệ thống [giám sát](../../how-to-monitor-rabbitmq/monitoring.md) có thể thu thập số liệu về số connection đang ở trạng thái flow. Ứng dụng thường xuyên gặp flow control có thể cân nhắc dùng connection riêng để publish và để tiêu thụ, tránh cho flow control ảnh hưởng tới các thao tác không phải publish (ví dụ quản lý queue).

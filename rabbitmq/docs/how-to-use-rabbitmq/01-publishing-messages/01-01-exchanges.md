# Exchange (Exchanges)

> Nguồn: <https://www.rabbitmq.com/docs/exchanges>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

## Exchange là gì? (What is an Exchange?)

Trong AMQP 0-9-1, exchange là thực thể mà [publisher](./01-00-publishers.md) publish message tới. Message sau đó được định tuyến tới một tập queue hoặc [stream](../04-streams/04-00-streams.md).

Giống các thành phần topology khác trong AMQP 0-9-1, exchange được ứng dụng khai báo thông qua client library.

Mục đích của exchange là định tuyến mọi message đi qua nó tới một hoặc nhiều [queue](../03-queues/03-00-queues.md), [stream](../04-streams/04-00-streams.md) hoặc exchange khác.

Loại exchange và các thuộc tính của binding được dùng để hiện thực logic định tuyến.

### Exchange thuộc về virtual host (Exchanges Belong to Virtual Hosts)

Như mọi thành phần topology khác, mỗi exchange thuộc về một [virtual host](../../how-to-manage-rabbitmq/02-configuration/02-03-vhosts.md). Điều này đúng cả với các exchange hệ thống, vốn chỉ tồn tại trong virtual host mặc định.

Khi một virtual host được tạo, một số exchange khai báo sẵn sẽ tự động được tạo trong đó.

## Tên exchange (Exchange Names)

Mọi exchange đều phải có tên.

Có một exchange đặc biệt gọi là default exchange (xem bên dưới). Nó dùng chuỗi rỗng làm tên khi được chỉ định làm đích [publish](./01-00-publishers.md).

Trong ngữ cảnh khác, chẳng hạn [quản lý quyền](../../how-to-manage-rabbitmq/03-authentication-and-authorization/03-00-access-control.md), exchange này có thể được gọi là `"amq.default"`, nhưng không thể dùng tên đó khi publish message.

<a id="types"></a>
## Các loại exchange (Exchange Types)

Exchange có nhiều loại. Loại exchange quyết định cách nó định tuyến message được publish tới. Ví dụ, một loại có thể định tuyến theo topic (mẫu), còn loại khác định tuyến mọi message tới tất cả queue đã bind một cách vô điều kiện.

RabbitMQ đi kèm nhiều loại exchange:

- Fanout: trình bày trong [tutorial 3](https://www.rabbitmq.com/tutorials)
- Topic: trình bày trong [tutorial 5](https://www.rabbitmq.com/tutorials)
- Direct: trình bày trong [tutorial 4](https://www.rabbitmq.com/tutorials)
- Default direct exchange: direct exchange dựng sẵn với các đặc điểm riêng
- [Local Random](./01-03-local-random-exchange.md)
- [Modulus Hash](./01-04-modulus-hash-exchange.md)
- [JMS Topic](https://github.com/rabbitmq/rabbitmq-server/blob/main/deps/rabbitmq_jms_topic_exchange/README.md)
- [Consistent Hashing exchange](https://github.com/rabbitmq/rabbitmq-server/tree/main/deps/rabbitmq_consistent_hash_exchange)
- [Random exchange](https://github.com/rabbitmq/rabbitmq-server/tree/main/deps/rabbitmq_random_exchange)
- [Recent history exchange](https://github.com/rabbitmq/rabbitmq-server/tree/main/deps/rabbitmq_recent_history_exchange)
- Headers

[Plugin](../06-plugins/06-00-plugins.md) cũng có thể cung cấp các loại exchange.

<a id="fanout"></a>
### Fanout

Fanout exchange định tuyến một bản sao của mỗi message tới mọi queue, stream hoặc exchange được bind với nó. Routing key của message bị bỏ qua hoàn toàn.

Xem [tutorial 3](https://www.rabbitmq.com/tutorials) để biết cách dùng loại exchange này.

<a id="topic"></a>
### Topic

Topic exchange so khớp [routing key của message](./01-00-publishers.md#message-properties) với mẫu routing key (binding key) được dùng khi bind.

Khi định tuyến, key được chia thành các đoạn bằng dấu `.`. Một số đoạn là giá trị cụ thể, số khác là ký tự đại diện: `*` ứng với đúng một đoạn, `#` ứng với không hoặc nhiều đoạn.

Ví dụ:

- Mẫu binding `"regions.na.cities.*"` khớp với routing key `"regions.na.cities.toronto"` và `"regions.na.cities.newyork"`, nhưng **không** khớp với `"regions.na.cities"`, vì `*` ứng với đúng một đoạn
- Mẫu binding `"audit.events.#"` khớp với `"audit.events"`, `"audit.events.users.signup"` và `"audit.events.orders.placed"`, nhưng không khớp với `"audit.users"` vì đoạn thứ hai không khớp
- Mẫu binding `"#"` khớp với mọi routing key, khiến topic exchange hoạt động như fanout đối với các binding dùng mẫu này

Xem [tutorial 5](https://www.rabbitmq.com/tutorials) để biết cách dùng loại exchange này.

<a id="direct"></a>
### Direct

Direct exchange định tuyến tới một hoặc nhiều queue, stream hoặc exchange đã bind khi routing key trùng chính xác với routing key của binding.

Ví dụ, binding key `"abc"` chỉ khớp với `"abc"`.

Xem [tutorial 4](https://www.rabbitmq.com/tutorials) để biết cách dùng loại exchange này.

### Default exchange (Default Exchange)

Default exchange là một direct exchange có vài đặc tính riêng:

- Luôn tồn tại (được khai báo sẵn)
- Với client AMQP 0-9-1, tên của nó là chuỗi rỗng (`""`)
- Khi một queue được khai báo, RabbitMQ tự động bind queue đó với default exchange, dùng tên queue làm routing key

Nhờ vậy ứng dụng AMQP 0-9-1 có thể tiện lợi publish "trực tiếp" tới một queue chỉ bằng tên queue, dù bên dưới vẫn có một direct exchange tham gia.

> **Mẹo (tip)**
>
> Default exchange được dùng vì các đặc tính riêng của nó. Nó không nhằm để dùng như exchange "thông thường" mà ứng dụng tự tạo binding.
>
> Khi cần direct exchange và topology tùy chỉnh, hãy khai báo và dùng một direct exchange riêng.

### Local Random Exchange

[Local Random](./01-03-local-random-exchange.md) là loại exchange chuyên biệt, được trình bày trong một hướng dẫn riêng.

<a id="jms-topic-exchange"></a>
### JMS Topic Exchange

[JMS Topic](https://github.com/rabbitmq/rabbitmq-server/blob/main/deps/rabbitmq_jms_topic_exchange/README.md) exchange được đưa vào để hiện thực một số tính năng JMS cho [RabbitMQ JMS client](https://www.rabbitmq.com/client-libraries/jms-client).

<a id="what-are-bindings"></a>
## Binding là gì? (What are Bindings?)

Khi mới khai báo, exchange không biết về queue hay stream nào. Lúc đó nó là một bảng định tuyến có tên nhưng còn trống.

Để đưa quy tắc định tuyến vào bảng, một queue, stream hoặc exchange khác (xem bên dưới) phải được **bind** với exchange. Nói cách khác, ứng dụng phải tạo một binding giữa exchange và queue hoặc stream.

Binding có các thuộc tính sau:

- Tên nguồn: tên exchange mà binding này được thêm vào
- Tên đích: tên của queue, stream hoặc exchange đích
- Loại đích (`queue` cho queue và stream, `exchange` cho binding giữa exchange với exchange)
- Một map đối số tùy chọn mà một số loại exchange có thể dùng (ví dụ headers exchange)

### Độ bền của binding (Binding Durability)

Binding kế thừa độ bền từ nguồn và đích. Do đó binding có thể là:

- Bền hoàn toàn (fully durable): cả exchange và đích/queue/stream đều durable
- Bán bền (semi-durable): trên thực tế nghĩa là exchange durable còn đích/queue/stream là transient
- Tạm thời hoàn toàn (fully transient): cả exchange và đích/queue/stream đều transient

Hỗ trợ cho binding bán bền và tạm thời hoàn toàn sẽ bị loại bỏ trong tương lai.

Độ bền của binding có thể quan trọng khi dùng binding với classic queue tạm thời.

> **Cảnh báo (warning)**
>
> Khi dừng một node chứa queue không nhân bản (classic), mọi queue tạm thời và binding bán bền trên node đó đều bị xóa.
>
> Với topology lớn, việc này có thể mất thời gian. Khi node hoạt động trở lại và ứng dụng kết nối lại, các binding bán bền và tạm thời có thể bị xóa và thêm lại đồng thời, khiến trạng thái binding không nhất quán và hành vi định tuyến khó hiểu.

Để tránh vấn đề trên, chỉ nên dùng queue durable ([có nhân bản](../03-queues/03-01-quorum-queues.md) hoặc không), có thể kèm [TTL](../03-queues/03-03-ttl.md) ngắn hợp lý, và stream. Hãy hạn chế dùng queue tạm thời, ví dụ chỉ dùng khi publish qua default exchange.

## Các exchange khai báo sẵn (Pre-Declared Exchanges)

### Theo đặc tả AMQP 0-9-1 (Per AMQP 0-9-1 Spec)

Theo đặc tả AMQP 0-9-1, mỗi virtual host có một số exchange khai báo sẵn:

- Default exchange
- Một số exchange `amq.*`, mỗi loại một exchange, ví dụ `amq.fanout` hoặc `amq.topic`

### Exchange hệ thống (System Exchanges)

- `amq.rabbitmq.log` là topic exchange hệ thống dùng cho [tính năng ghi log tùy chọn bật](../../how-to-manage-rabbitmq/02-configuration/02-02-logging.md#log-exchange)
- `amq.rabbitmq.event` là topic exchange hệ thống dùng cho [cơ chế sự kiện nội bộ](../../how-to-manage-rabbitmq/02-configuration/02-02-logging.md#internal-events)

<a id="properties"></a>
## Thuộc tính của exchange (Exchange Properties)

Exchange có một số thuộc tính chính có thể chỉ định lúc khai báo.

<a id="durability"></a>
### Độ bền (Durability)

Giống queue, exchange có thể là durable hoặc transient. Tuy nhiên, exchange tạm thời rất hiếm khi được dùng trong thực tế.

Theo kinh nghiệm chung, nên dùng exchange durable vì những lý do sau:

- Ứng dụng có trạng thái tạm thời hoặc riêng cho từng client hiếm khi cần (hay dùng) exchange tùy chỉnh, mà dựa vào các exchange khai báo sẵn (như `amq.topic`)
- Trong các bản 4.x sau này, hỗ trợ cho thực thể tạm thời (không durable) sẽ bị loại bỏ khi [Khepri](../../how-to-manage-rabbitmq/05-metadata-store/05-00-metadata-store.md) trở thành metadata store duy nhất được hỗ trợ

### Tự động xóa (Auto-Deletion)

Exchange auto-delete bị xóa khi binding cuối cùng của nó bị gỡ.

Điều này đòi hỏi phải từng có ít nhất một binding. Exchange chưa bao giờ được bind sẽ không bị cơ chế này xóa.

<a id="optional-arguments"></a>
### Đối số tùy chọn (Optional Arguments)

Đối số tùy chọn của exchange, còn gọi là "x-arguments" theo tên trường trong giao thức AMQP 0-9-1, là một map (dictionary) các cặp khóa/giá trị tùy ý mà client có thể cung cấp khi khai báo exchange.

Một số tính năng và loại exchange dùng map này, chẳng hạn [alternate exchange](#ae) và headers exchange.

Các đối số này cũng có thể đặt qua [policy](../../how-to-manage-rabbitmq/04-policies-and-parameters/04-01-policies.md).

> **Mẹo (tip)**
>
> Nếu một đối số tùy chọn có thể đặt qua [policy](../../how-to-manage-rabbitmq/04-policies-and-parameters/04-01-policies.md), hãy luôn cân nhắc dùng policy trước thay vì viết cứng giá trị trong code ứng dụng.

Có các cách đặt đối số tùy chọn khác nhau:

- Cho nhóm exchange, dùng [policy](../../how-to-manage-rabbitmq/04-policies-and-parameters/04-01-policies.md) (khuyến nghị)
- Cho từng exchange, lúc khai báo

Cách thứ nhất linh hoạt hơn, không xâm lấn, không cần sửa hay triển khai lại ứng dụng. Vì vậy nó được khuyến nghị mạnh cho hầu hết người dùng. Lưu ý rằng một số đối số chỉ client mới cung cấp được, vì chúng không thể thay đổi động và phải biết trước lúc khai báo. Tuy nhiên, các hạn chế này chủ yếu áp dụng cho queue và stream, không phải exchange.

Cách client cung cấp đối số tùy chọn khác nhau giữa các client library, nhưng thường là một tham số nằm cạnh `durable`, `auto_delete` và các tham số khác của hàm (phương thức) khai báo exchange.

<a id="optional-arguments-precedence"></a>
### Thứ tự ưu tiên giữa đối số tùy chọn và khóa trong policy (Optional Arguments and Policy-Defined Key Precedence)

Khi cùng một khóa được cung cấp bởi cả `x-arguments` của client và [policy](../../how-to-manage-rabbitmq/04-policies-and-parameters/04-01-policies.md), giá trị của client được ưu tiên.

Tuy nhiên, nếu có dùng [operator policy](../../how-to-manage-rabbitmq/04-policies-and-parameters/04-01-policies.md#operator-policies), nó được ưu tiên hơn cả đối số của client. Operator policy là cơ chế bảo vệ, ghi đè giá trị do client cung cấp và giá trị trong policy của người dùng.

Với giá trị số, giá trị nhỏ hơn trong hai giá trị được dùng. Nếu ứng dụng cần hoặc chọn dùng giá trị thấp hơn, operator policy cho phép. Nhưng không thể dùng giá trị cao hơn giá trị trong operator policy.

Hãy dùng operator policy để đặt rào chắn cho các tham số do ứng dụng kiểm soát có liên quan tới việc dùng tài nguyên (ví dụ dung lượng đĩa tối đa).

<a id="e2e"></a>
## Binding giữa exchange với exchange (Exchange-to-Exchange Bindings)

Ngoài queue và stream, một exchange còn có thể được bind với exchange khác nhờ phần mở rộng giao thức AMQP 0-9-1 của RabbitMQ, gọi là [binding exchange-to-exchange](./01-06-e2e.md), viết tắt là E2E.

Khi đó ứng dụng publish tới exchange nguồn, và exchange nguồn định tuyến message tới exchange đích.

> **Lưu ý (note)**
>
> Để đạt hiệu quả, message publish tới exchange nguồn có binding E2E chỉ được định tuyến một lần, dùng toàn bộ binding có trên exchange nguồn và mọi exchange đích được bind với nó.
>
> Nói cách khác, binding E2E không publish lại message. Chúng là phần mở rộng định tuyến, tôn trọng loại của cả exchange nguồn và exchange đích.
>
> Điều này nghĩa là metric tốc độ message đi vào của exchange đích sẽ không được cập nhật. Metric của queue và stream đích thì có, dù chúng được bind với exchange nguồn hay exchange đích.

<a id="ae"></a>
## Alternate exchange (Alternate Exchanges)

[Alternate Exchange](./01-07-ae.md) là tính năng cho phép một exchange không định tuyến được message (vì không có binding phù hợp) ủy thác việc định tuyến cho exchange khác.

Alternate exchange hữu ích khi di chuyển topology hoặc khi cần thu gom [message không định tuyến được](./01-00-publishers.md#unroutable).

<a id="system"></a>
## Các exchange hệ thống (System Exchanges)

RabbitMQ cung cấp một số exchange dựng sẵn cho mục đích ghi log và kiểm toán (audit):

- `amq.rabbitmq.log` là topic exchange hệ thống dùng cho [tính năng ghi log tùy chọn bật](../../how-to-manage-rabbitmq/02-configuration/02-02-logging.md#log-exchange)
- `amq.rabbitmq.event` là topic exchange hệ thống do một plugin dựng sẵn cung cấp, dùng cho [cơ chế sự kiện nội bộ](../../how-to-manage-rabbitmq/02-configuration/02-02-logging.md#internal-events)
- `amq.rabbitmq.trace` dùng cho [cơ chế theo vết message](../../how-to-monitor-rabbitmq/03-firehose.md)

Các exchange này cho phép xây dựng ứng dụng thu thập log và kiểm toán tùy chỉnh mà chỉ cần một client library AMQP 0-9-1.

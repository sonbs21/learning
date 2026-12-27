# Queue (Queues)

> Nguồn: <https://www.rabbitmq.com/docs/queues>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

## Queue là gì? (What is a Queue?)

Queue trong RabbitMQ là một tập hợp message có thứ tự. Message được đưa vào (enqueue) và lấy ra (dequeue, tức giao cho consumer) theo kiểu [FIFO ("vào trước, ra trước")](https://en.wikipedia.org/wiki/FIFO_(computing_and_electronics)).

Định nghĩa một cách tổng quát, [queue](https://en.wikipedia.org/wiki/Queue_(abstract_data_type)) là cấu trúc dữ liệu tuần tự có hai thao tác chính: phần tử được **enqueue** (thêm) vào đuôi và **dequeue** (tiêu thụ) từ đầu.

Queue đóng vai trò lớn trong công nghệ messaging. Nhiều giao thức và công cụ messaging giả định rằng [publisher](../01-publishing-messages/01-00-publishers.md) và [consumer](../02-consuming-messages/02-00-consumers.md) giao tiếp qua một cơ chế lưu trữ kiểu queue.

Nhiều tính năng của hệ thống messaging liên quan tới queue. Một số tính năng queue của RabbitMQ, như độ ưu tiên và việc consumer [đưa message lại vào queue](../05-channels-and-reliability/05-02-confirms.md), có thể ảnh hưởng tới thứ tự mà consumer thấy.

Trang này giới thiệu tổng quan về queue trong RabbitMQ và dẫn link tới các chủ đề khác để bạn tìm hiểu thêm.

> **Thông tin (info)**
>
> Ngoài queue, các phiên bản RabbitMQ hiện đại còn hỗ trợ hai cấu trúc dữ liệu thay thế, gọi là [stream và super stream](../04-streams/04-00-streams.md).

Hướng dẫn này chủ yếu nói về queue trong ngữ cảnh giao thức [AMQP 0-9-1](https://www.rabbitmq.com/tutorials/amqp-concepts), nhưng phần lớn nội dung cũng áp dụng cho các giao thức khác được hỗ trợ.

Một số giao thức (ví dụ STOMP và MQTT) dựa trên khái niệm topic. Với chúng, queue đóng vai trò bộ đệm tích lũy dữ liệu cho consumer. Dù vậy, vẫn cần hiểu vai trò của queue, vì nhiều tính năng vẫn hoạt động ở cấp queue, kể cả với các giao thức đó.

[Stream](../04-streams/04-00-streams.md) là một cấu trúc dữ liệu messaging thay thế có trong RabbitMQ. Stream có các tính năng khác với queue.

Trang này trình bày các nội dung sau về queue:

- [Tên queue](#names)
- [Thuộc tính của queue](#properties)
- [Thứ tự message](#message-ordering) trong queue
- [Độ bền của queue](#durability) và mối liên hệ với việc lưu bền message
- [Các loại queue có nhân bản](#distributed)
- [Định tuyến thao tác trong suốt](#transparent-operation-routing) đối với client
- Queue [tạm thời](#temporary-queues) và queue [exclusive](#exclusive-queues)
- [Tài nguyên runtime](#runtime-characteristics) mà các replica của queue sử dụng
- [Đối số tùy chọn của queue](#optional-arguments) ("x-arguments")
- Khai báo và [tính tương đương của thuộc tính](#property-equivalence)
- [Metric của queue](#metrics)
- [TTL](#ttl-and-limits) và giới hạn độ dài
- [Priority queue](#priorities)

Với các chủ đề liên quan tới consumer, xem [hướng dẫn Consumers](../02-consuming-messages/02-00-consumers.md). [Classic queue](./03-02-classic-queues.md), [quorum queue](./03-01-quorum-queues.md) và [stream](../04-streams/04-00-streams.md) cũng có hướng dẫn riêng.

<a id="names"></a>
## Tên queue (Queue Names)

Queue có tên để ứng dụng có thể tham chiếu tới.

Ứng dụng có thể tự chọn tên queue hoặc yêu cầu broker [sinh tên](#server-named-queues). Tên queue dài tối đa 255 byte ký tự UTF-8.

Tên queue bắt đầu bằng "amq." được dành cho broker dùng nội bộ. Cố khai báo queue có tên vi phạm quy tắc này sẽ gây ra [exception ở cấp channel](../05-channels-and-reliability/05-00-channels.md) với mã trả lời 403 (`ACCESS_REFUSED`).

<a id="server-named-queues"></a>
### Queue do server đặt tên (Server-named Queues)

Trong AMQP 0-9-1, broker có thể thay ứng dụng sinh một tên queue duy nhất. Để dùng tính năng này, hãy truyền chuỗi rỗng làm tên queue. Các phương thức sau đó trên cùng channel có thể dùng lại tên đã sinh bằng cách truyền chuỗi rỗng ở chỗ cần tên queue. Cách này hoạt động vì channel nhớ tên queue gần nhất do server sinh ra.

Queue do server đặt tên dành cho trạng thái có bản chất tạm thời và riêng cho một consumer (instance ứng dụng) cụ thể. Ứng dụng có thể chia sẻ tên này trong metadata của message để ứng dụng khác trả lời (như minh họa trong [tutorial 6](https://www.rabbitmq.com/tutorials)). Ngoài trường hợp đó, chỉ instance đã khai báo queue mới nên biết và dùng tên của nó. Instance đó cũng nên thiết lập binding (định tuyến) phù hợp cho queue, để publisher dùng các [exchange](../01-publishing-messages/01-01-exchanges.md) đã biết thay vì dùng trực tiếp tên queue do server sinh.

<a id="properties"></a>
## Thuộc tính của queue (Queue Properties)

Queue có các thuộc tính quy định cách nó hoạt động. Có một tập thuộc tính bắt buộc và một map thuộc tính tùy chọn:

- Name (tên)
- Durable (queue còn tồn tại sau khi broker khởi động lại)
- Exclusive (chỉ một connection dùng, và queue bị xóa khi connection đó đóng)
- Auto-delete (queue đã từng có ít nhất một consumer sẽ bị xóa khi consumer cuối cùng hủy đăng ký)
- Arguments (tùy chọn; dùng cho plugin và các tính năng riêng của broker như TTL của message, giới hạn độ dài queue, v.v.)

> **Quan trọng (important)**
>
> Lưu ý rằng **không phải mọi tổ hợp thuộc tính đều hợp lý**. Ví dụ, queue exclusive gần như luôn nên [do server đặt tên](#server-named-queues).
>
> Những queue như vậy dành cho dữ liệu riêng của client hoặc của connection (session).

Khi queue exclusive dùng tên cố định đã biết trước, nếu client ngắt kết nối rồi kết nối lại ngay, sẽ có race condition tự nhiên giữa các node RabbitMQ đang xóa queue đó và client đang khôi phục cố khai báo lại nó. Điều này có thể khiến việc khôi phục connection phía client thất bại hoặc phát sinh exception, gây khó hiểu không đáng có hoặc ảnh hưởng tới tính khả dụng của ứng dụng.

<a id="property-equivalence"></a>
### Khai báo và tính tương đương của thuộc tính (Declaration and Property Equivalence)

> **Mẹo (tip)**
>
> Riêng với thuộc tính loại queue, có thể nới lỏng việc kiểm tra tính tương đương. Hoặc có thể cấu hình loại queue mặc định (default queue type, DQT).

Queue phải được khai báo trước khi dùng. Khai báo một queue sẽ tạo nó nếu chưa tồn tại. Nếu queue đã tồn tại và thuộc tính giống với khai báo, việc khai báo không có tác dụng gì. Nếu thuộc tính của queue hiện có khác với khai báo, sẽ có exception ở cấp channel với mã 406 (`PRECONDITION_FAILED`).

Riêng với thuộc tính loại queue, việc kiểm tra tính tương đương có thể được nới lỏng hoặc cấu hình để dùng giá trị mặc định.

Xem thêm [hướng dẫn Virtual Hosts](../../how-to-manage-rabbitmq/02-configuration/02-03-vhosts.md#default-queue-type).

<a id="optional-arguments"></a>
### Đối số tùy chọn (Optional Arguments)

Đối số tùy chọn của queue, còn gọi là "x-arguments" theo tên trường trong giao thức AMQP 0-9-1, là một map (dictionary) các cặp khóa/giá trị tùy ý mà client có thể cung cấp khi khai báo queue.

Nhiều tính năng và plugin dùng map này, chẳng hạn:

- Loại queue (ví dụ [quorum](./03-01-quorum-queues.md) hoặc [classic](./03-02-classic-queues.md))
- [TTL của message và queue](./03-03-ttl.md)
- [Giới hạn độ dài queue](./03-04-maxlength.md)
- [Giới hạn số lần giao lại](./03-01-quorum-queues.md#poison-message-handling) của quorum queue
- Số [mức ưu tiên](./03-07-priority.md) tối đa của classic queue

v.v.

Ý tưởng này cũng được dùng với các thao tác khác của giao thức, ví dụ khi đăng ký consumer:

- [Độ ưu tiên của consumer](../02-consuming-messages/02-03-consumer-priority.md)

Một số đối số tùy chọn được đặt lúc khai báo queue và không đổi trong suốt vòng đời của queue. Số khác có thể thay đổi động sau khi khai báo, thông qua [policy](../../how-to-manage-rabbitmq/04-policies-and-parameters/04-01-policies.md).

> **Mẹo (tip)**
>
> Với các khóa có thể đặt qua [policy](../../how-to-manage-rabbitmq/04-policies-and-parameters/04-01-policies.md), hãy luôn cân nhắc dùng policy trước thay vì đặt giá trị trong code ứng dụng.

Ví dụ, [loại queue](./03-01-quorum-queues.md) (`x-queue-type`) và số [mức ưu tiên](./03-07-priority.md) tối đa (`x-max-priority`) phải được đặt lúc khai báo và không thể thay đổi sau đó.

Có các cách đặt đối số tùy chọn khác nhau:

- Cho nhóm queue, dùng [policy](../../how-to-manage-rabbitmq/04-policies-and-parameters/04-01-policies.md) (khuyến nghị)
- Cho từng queue, khi client khai báo queue
- Với đối số `x-queue-type`, [dùng loại queue mặc định](../../how-to-manage-rabbitmq/02-configuration/02-03-vhosts.md#default-queue-type)

Cách thứ nhất linh hoạt hơn, không xâm lấn, không cần sửa hay triển khai lại ứng dụng. Vì vậy nó được khuyến nghị mạnh cho hầu hết người dùng. Lưu ý rằng một số đối số như loại queue hay số mức ưu tiên tối đa chỉ client mới cung cấp được, vì chúng không thể thay đổi động và phải biết trước lúc khai báo.

Cách client cung cấp đối số tùy chọn khác nhau giữa các client library, nhưng thường là một tham số nằm cạnh `durable`, `auto_delete` và các tham số khác của hàm (phương thức) khai báo queue.

<a id="optional-arguments-precedence"></a>
### Thứ tự ưu tiên giữa đối số tùy chọn và khóa trong policy (Optional Arguments and Policy-Defined Key Precedence)

Khi cùng một khóa được cung cấp bởi cả `x-arguments` của client và [policy](../../how-to-manage-rabbitmq/04-policies-and-parameters/04-01-policies.md), giá trị của client được ưu tiên.

Tuy nhiên, nếu có dùng [operator policy](../../how-to-manage-rabbitmq/04-policies-and-parameters/04-01-policies.md#operator-policies), nó được ưu tiên hơn cả đối số của client. Operator policy là cơ chế bảo vệ, ghi đè giá trị do client cung cấp và giá trị trong policy của người dùng.

Với giá trị số như [độ dài tối đa của queue](./03-04-maxlength.md) hoặc [TTL](./03-03-ttl.md), giá trị nhỏ hơn trong hai giá trị được dùng. Nếu ứng dụng cần hoặc chọn dùng giá trị thấp hơn, operator policy cho phép. Nhưng không thể dùng giá trị cao hơn giá trị trong operator policy.

Hãy dùng operator policy để đặt rào chắn cho các tham số do ứng dụng kiểm soát có liên quan tới việc dùng tài nguyên (ví dụ dung lượng đĩa tối đa).

<a id="message-ordering"></a>
## Thứ tự message (Message ordering)

Thứ tự message quan trọng khi giữa các message có quan hệ nhân quả. RabbitMQ cố gắng giữ thứ tự message.

Queue là một tập hợp message có thứ tự, với ngữ nghĩa [FIFO](https://en.wikipedia.org/wiki/FIFO_(computing_and_electronics)). Khi publish trên một [channel](../05-channels-and-reliability/05-00-channels.md), message được đưa vào mọi queue mà chúng được định tuyến tới theo đúng thứ tự publish. Khi publish trên nhiều connection hoặc channel, các chuỗi message của chúng được định tuyến đồng thời và xen kẽ nhau. Việc giao từ queue tới consumer diễn ra theo thứ tự vào queue (trừ khi có các sự kiện dưới đây).

### Khi nào message có thể bị đổi thứ tự (When messages can be reordered)

Dù RabbitMQ hướng tới việc giữ thứ tự, những điều sau sẽ làm thay đổi thứ tự giao thực tế:

1. **[Độ ưu tiên](./03-07-priority.md) của message**: message ưu tiên cao có thể được giao trước message ưu tiên thấp.
2. **Nhiều consumer hoạt động trên cùng queue**: broker vẫn lấy ra theo FIFO, nhưng bất kỳ lần giao lại nào cũng có thể thay đổi thứ tự. Việc giao lại xảy ra khi consumer [nack](../05-channels-and-reliability/05-02-confirms.md#consumer-nacks-requeue) kèm yêu cầu đưa lại vào queue, hoặc khi channel/session đóng mà còn message chưa được ack. Message giao lại được đánh dấu (AMQP 1.0: `first-acquirer=false`, AMQP 0-9-1: `redelivered=true`).

<a id="preserving-message-order"></a>
### Giữ thứ tự message (Preserving message order)

Để giữ thứ tự message trong RabbitMQ, bạn có hai lựa chọn.

#### **1.) Dùng [stream](../04-streams/04-00-streams.md)** (Use a stream)

Stream là một log bất biến, chỉ ghi nối thêm. Mỗi message được gán offset lúc publish, và offset này không bao giờ thay đổi.

Nhiều consumer có thể xử lý đồng thời message từ cùng một stream mà không ảnh hưởng tới thứ tự. Với [lọc stream](../04-streams/04-04-stream-filtering.md), bạn có thể chia việc để các consumer khác nhau xử lý những tập con rời nhau của stream, mà vẫn giữ thứ tự trong từng tập con.

#### **2.) Dùng queue với single active consumer** (Use a queue with a single active consumer)

Để giữ thứ tự với queue:

- Bật [Single Active Consumer](../02-consuming-messages/02-00-consumers.md#single-active-consumer) để mỗi lúc chỉ một consumer nhận message. (Hoặc chạy đúng một consumer cho mỗi queue.)
- Nếu consumer trả message lại queue, hãy bảo đảm trả theo đúng thứ tự đã nhận.
- Với quorum queue, đặt [giới hạn số lần giao](./03-01-quorum-queues.md#poison-message-handling). Điều này bảo đảm message được đưa lại vào đầu queue.
- AMQP 0-9-1: không dùng `basic.get`. Khi dừng consumer, ưu tiên đóng [channel](../05-channels-and-reliability/05-00-channels.md) thay vì gọi `basic.cancel`.
- Nếu cần xử lý message đồng thời mà vẫn giữ thứ tự cho từng thực thể nghiệp vụ (ví dụ theo ID đơn hàng), bạn có thể dùng [exchange `x-modulus-hash`](../01-publishing-messages/01-04-modulus-hash-exchange.md) để phân vùng message ra nhiều queue, mỗi queue có một single active consumer.

<a id="durability"></a>
## Độ bền (Durability)

Queue có thể là durable (bền) hoặc transient (tạm thời, không bền). Metadata của queue durable được lưu trên đĩa, còn metadata của queue transient được lưu trong bộ nhớ khi có thể. Một số giao thức, ví dụ AMQP 0-9-1 và MQTT, cũng phân biệt như vậy với [message lúc publish](../01-publishing-messages/01-00-publishers.md#message-properties).

Trong các môi trường và trường hợp mà độ bền là quan trọng, ứng dụng phải dùng queue durable *và* bảo đảm [publisher](../01-publishing-messages/01-00-publishers.md) đánh dấu message là persistent.

Queue durable được khôi phục khi node khởi động, cùng với các message persistent trong đó. Message được publish là transient sẽ bị **loại bỏ** trong quá trình khôi phục, ngay cả khi chúng nằm trong queue durable.

Queue transient bị xóa khi node khởi động. Vì vậy, theo thiết kế, chúng không tồn tại qua lần khởi động lại node. Message trong queue transient cũng bị loại bỏ.

> **Cảnh báo (warning)**
>
> Classic queue transient (không bền) và không exclusive đã [bị deprecated](https://www.rabbitmq.com/release-information/deprecated-features-list/), và mặc định không thể khai báo từ RabbitMQ `4.3.0`.
>
> Hãy dùng một trong các lựa chọn sau:
>
> - [queue durable](#durability)
> - [queue exclusive không bền](#exclusive-queues)
> - queue durable [có TTL của queue](./03-03-ttl.md#queue-ttl) (khá gần tương đương với queue transient không exclusive)
>
> Để cho phép tường minh queue transient không exclusive, thêm dòng sau vào `rabbitmq.conf`:

```ini
# Enables deprecated non-durable (transient) non-exclusive queues
# (disabled by default as of RabbitMQ `4.3.0`, will be removed in a later version)
deprecated_features.permit.transient_nonexcl_queues = true
```

### Cách chọn (How to Choose)

Trong hầu hết trường hợp còn lại, queue durable là lựa chọn được khuyến nghị. Với [queue có nhân bản](#distributed), lựa chọn hợp lý duy nhất là dùng queue durable.

Trong đa số trường hợp, thông lượng và độ trễ của queue **không bị ảnh hưởng** bởi việc nó có durable hay không. Chỉ những môi trường có queue hoặc binding thay đổi liên tục với tần suất rất cao, tức queue bị xóa và khai báo lại hàng trăm lần mỗi giây trở lên, mới thấy độ trễ cải thiện ở một số thao tác, cụ thể là với binding. Vì vậy, việc chọn queue durable hay transient phụ thuộc vào ngữ nghĩa của trường hợp sử dụng.

Queue tạm thời có thể là lựa chọn hợp lý cho khối lượng công việc có client tạm thời, ví dụ connection WebSocket tạm thời trong giao diện người dùng, ứng dụng di động và thiết bị được dự kiến sẽ offline hoặc đổi định danh. Những client này thường có trạng thái vốn tạm thời, nên được thay mới khi client kết nối lại.

Một số loại queue không hỗ trợ queue transient. Ví dụ, [quorum queue](./03-01-quorum-queues.md) phải durable do các giả định và yêu cầu của giao thức nhân bản bên dưới.

<a id="temporary-queues"></a>
## Queue tạm thời (Temporary Queues)

Với một số khối lượng công việc, queue chỉ cần tồn tại trong thời gian ngắn. Client có thể xóa queue đã khai báo trước khi ngắt kết nối, nhưng điều này không phải lúc nào cũng tiện. Hơn nữa, connection của client có thể hỏng, để lại tài nguyên (queue) không dùng tới.

RabbitMQ hỗ trợ một số thuộc tính queue phù hợp với dữ liệu có bản chất tạm thời hoặc riêng cho từng client. Một số thiết lập này áp dụng được cho queue durable, nhưng không phải tổ hợp nào cũng hợp lý.

> **Mẹo (tip)**
>
> Hãy cân nhắc dùng [tên do server sinh](#names) cho queue tạm thời exclusive. Vì các queue này không nhằm chia sẻ giữa N consumer, dùng tên duy nhất là hợp lý.

Có ba cách để queue tự động bị xóa:

- Queue exclusive (trình bày bên dưới)
- TTL (cũng trình bày bên dưới)
- Queue auto-delete

Queue auto-delete bị xóa khi consumer cuối cùng của nó bị hủy (ví dụ bằng `basic.cancel` trong AMQP 0-9-1) hoặc biến mất (channel hay connection bị đóng, hoặc mất kết nối TCP với server).

Nếu queue chưa từng có consumer nào, chẳng hạn khi mọi việc tiêu thụ đều [dùng polling](../02-consuming-messages/02-00-consumers.md#polling), nó sẽ không tự động bị xóa. Trong trường hợp đó, hãy dùng queue exclusive hoặc TTL của queue.

> **Cảnh báo (warning)**
>
> Classic queue transient (không bền) và không exclusive đã [bị deprecated](https://www.rabbitmq.com/release-information/deprecated-features-list/), và mặc định không thể khai báo từ RabbitMQ `4.3.0`.
>
> Hãy dùng một trong các lựa chọn sau:
>
> - [queue durable](#durability)
> - [queue exclusive không bền](#exclusive-queues)
> - queue durable [có TTL của queue](./03-03-ttl.md#queue-ttl) (khá gần tương đương với queue transient không exclusive)
>
> Để cho phép tường minh queue transient không exclusive, thêm dòng sau vào `rabbitmq.conf`:

```ini
# Enables deprecated non-durable (transient) non-exclusive queues
# (disabled by default as of RabbitMQ `4.3.0`, will be removed in a later version)
deprecated_features.permit.transient_nonexcl_queues = true
```

> Có thể dùng [TTL của queue](./03-03-ttl.md#queue-ttl) để dọn các queue durable không còn dùng.
>
> Khi RabbitMQ phát hiện một queue không bền và không exclusive, nó hiển thị cảnh báo deprecated trong management UI.

<a id="exclusive-queues"></a>
## Queue exclusive (riêng cho connection của client) (Exclusive (Client Connection-Specific) Queues)

Queue exclusive chỉ có thể được dùng (tiêu thụ, purge, xóa, v.v.) bởi connection đã khai báo nó. Theo định nghĩa, các queue này có bản chất [tạm thời](#temporary-queues). Đặt thuộc tính `exclusive` cho queue durable là không hợp logic, vì queue đó không thể sống lâu hơn connection đã khai báo nó, nên không thể đáp ứng tính bền khi node khởi động lại.

Queue khai báo là exclusive luôn là classic queue: [quorum queue](./03-01-quorum-queues.md) và [stream](../04-streams/04-00-streams.md) exclusive không hợp logic, vì vòng đời của chúng sẽ gắn với vòng đời của một connection client cụ thể, và do đó với một node (hoặc instance ứng dụng) duy nhất.

> **Mẹo (tip)**
>
> Hãy cân nhắc dùng [tên do server sinh](#names) cho queue exclusive. Vì các queue này không thể chia sẻ giữa N consumer, dùng tên do server sinh là hợp lý nhất.

Cố dùng queue exclusive từ một connection khác sẽ gây ra exception ở cấp channel `RESOURCE_LOCKED`, với thông báo lỗi `cannot obtain exclusive access to locked queue`.

Queue exclusive bị xóa khi connection đã khai báo nó đóng hoặc biến mất (ví dụ do mất kết nối TCP bên dưới). Vì vậy chúng chỉ phù hợp với trạng thái tạm thời riêng của client.

Queue exclusive thường được để cho server đặt tên.

Queue exclusive được khai báo trên node "cục bộ của client" (node mà client khai báo queue đang kết nối tới), bất kể giá trị `queue_leader_locator`.

<a id="distributed"></a>
## Queue nhân bản và phân tán (Replicated and Distributed Queues)

[Quorum queue](./03-01-quorum-queues.md) là loại queue có nhân bản, hướng tới an toàn dữ liệu và tính nhất quán. Trước đây classic queue từng hỗ trợ nhân bản, nhưng tính năng này **đã bị gỡ bỏ** trong RabbitMQ 4.x.

Mọi [connection](../07-protocols/07-02-connections.md) của client đều có thể dùng bất kỳ queue nào, dù có nhân bản hay không, bất kể replica của queue nằm trên node nào hay client kết nối tới node nào. RabbitMQ định tuyến các thao tác tới node phù hợp một cách trong suốt với client.

Ví dụ, trong cluster có các node A, B và C, client kết nối tới A có thể tiêu thụ từ queue Q nằm trên B, còn client kết nối tới C có thể publish để message được định tuyến tới queue Q.

Client library hoặc ứng dụng **có thể** chọn kết nối tới node đang chứa replica leader của một queue cụ thể để dữ liệu gần hơn.

Quy tắc chung này áp dụng cho mọi kiểu dữ liệu messaging mà RabbitMQ hỗ trợ, trừ một. [Stream](../04-streams/04-00-streams.md) là ngoại lệ: client, dù dùng giao thức nào, phải kết nối tới node chứa một replica (leader hoặc follower) của stream đích. Vì vậy, client giao thức RabbitMQ Stream sẽ [kết nối tới nhiều node song song](../04-streams/04-02-stream-connections.md).

Queue cũng có thể được [federate](../06-plugins/06-03-federated-queues.md) giữa các node hoặc cluster liên kết lỏng với nhau.

Lưu ý rằng nhân bản trong cluster và federation là hai tính năng độc lập, không nên coi là thay thế trực tiếp cho nhau.

[Stream](../04-streams/04-00-streams.md) là một cấu trúc dữ liệu có nhân bản khác được RabbitMQ hỗ trợ, với tập thao tác và tính năng khác.

<a id="transparent-operation-routing"></a>
## Queue không nhân bản và thao tác của client (Non-Replicated Queues and Client Operations)

Mọi [connection](../07-protocols/07-02-connections.md) của client đều có thể dùng bất kỳ queue nào, kể cả queue không nhân bản (một replica), bất kể replica của queue nằm trên node nào hay client kết nối tới node nào. RabbitMQ định tuyến các thao tác tới node phù hợp một cách trong suốt với client.

Ví dụ, trong cluster có các node A, B và C, client kết nối tới A có thể tiêu thụ từ queue Q nằm trên B, còn client kết nối tới C có thể publish để message được định tuyến tới queue Q.

Client library hoặc ứng dụng **có thể** chọn kết nối tới node đang chứa replica leader của một queue cụ thể để dữ liệu gần hơn.

Quy tắc chung này áp dụng cho mọi kiểu dữ liệu messaging mà RabbitMQ hỗ trợ, trừ một. [Stream](../04-streams/04-00-streams.md) là ngoại lệ: client, dù dùng giao thức nào, phải kết nối tới node chứa một replica (leader hoặc follower) của stream đích. Vì vậy, client giao thức RabbitMQ Stream sẽ [kết nối tới nhiều node song song](../04-streams/04-02-stream-connections.md).

<a id="ttl-and-limits"></a>
## TTL và giới hạn độ dài (Time-to-Live and Length Limit)

Có thể [giới hạn](./03-04-maxlength.md) độ dài của queue. Queue và message có thể có [TTL](./03-03-ttl.md).

Cả hai tính năng đều có thể dùng để cho dữ liệu hết hạn và để giới hạn lượng tài nguyên (RAM, dung lượng đĩa) tối đa mà queue có thể dùng, ví dụ khi consumer offline hoặc xử lý chậm hơn publisher.

<a id="storage"></a>
## Lưu trữ bền và trong bộ nhớ (In Durable and In-Memory Storage)

Trong các phiên bản RabbitMQ hiện đại, cả quorum queue và classic queue v2 đều chủ động chuyển dữ liệu xuống đĩa, chỉ giữ một tập làm việc tương đối nhỏ trong bộ nhớ.

Ở một số giao thức (ví dụ AMQP 0-9-1), client có thể publish message là persistent hoặc transient. Message transient vẫn được lưu trên đĩa, nhưng sẽ bị loại bỏ ở lần khởi động lại node tiếp theo.

Trong AMQP 0-9-1, việc này thực hiện qua một thuộc tính của message (`delivery_mode`, hoặc `persistent` ở một số client).

Các hướng dẫn liên quan khác: [Quorum Queues](./03-01-quorum-queues.md#resource-use), [Streams](../04-streams/04-00-streams.md#feature-comparison), [Reasoning About Memory Usage](../../how-to-manage-rabbitmq/08-resource-management/08-02-memory-use.md), [Alarms](../../how-to-manage-rabbitmq/08-resource-management/08-03-alarms.md), [Memory Alarms](../../how-to-manage-rabbitmq/08-resource-management/08-04-memory.md), [Free Disk Space Alarms](../../how-to-manage-rabbitmq/08-resource-management/08-05-disk-alarms.md), [Deployment Guidelines](../../how-to-manage-rabbitmq/09-operations/09-04-production-checklist.md) và [Message Store Configuration](../../how-to-manage-rabbitmq/09-operations/09-03-persistence-conf.md).

<a id="priorities"></a>
## Độ ưu tiên (Priorities)

Queue có thể có 0 hoặc nhiều [mức ưu tiên](./03-07-priority.md). Tính năng này phải chủ động bật: chỉ những queue có cấu hình số mức ưu tiên tối đa qua đối số tùy chọn (xem ở trên) mới xét độ ưu tiên.

Publisher chỉ định độ ưu tiên của message qua trường `priority` trong thuộc tính của message.

Nếu cần priority queue, nên dùng từ 1 đến 10 mức. Hiện tại, dùng nhiều mức ưu tiên hơn sẽ tốn nhiều tài nguyên hơn (tiến trình Erlang).

<a id="runtime-characteristics"></a>
## Lưu ý về mức dùng CPU và tính song song (CPU Utilisation and Parallelism Considerations)

Hiện tại, mỗi replica của queue (leader hay follower) chỉ dùng được một core CPU trên đường code chính (hot path). Vì vậy, thiết kế này giả định rằng trong thực tế hầu hết hệ thống dùng nhiều queue.

> **Nguy hiểm (danger)**
>
> Chỉ dùng một queue duy nhất thường được coi là anti-pattern, và không chỉ vì lý do sử dụng tài nguyên.

Với khối lượng công việc đẩy thông lượng của queue tới giới hạn, hãy cân nhắc dùng [stream hoặc stream phân vùng](../04-streams/04-00-streams.md) với [client giao thức RabbitMQ Stream](https://www.rabbitmq.com/client-libraries/devtools).

<a id="metrics"></a>
## Metric và giám sát (Metrics and Monitoring)

RabbitMQ thu thập nhiều metric về queue. Hầu hết có thể xem qua [RabbitMQ HTTP API và management UI](../06-plugins/06-01-management.md), vốn được thiết kế cho việc giám sát. Chúng gồm độ dài queue, tốc độ vào và ra, số consumer, số message ở các trạng thái (ví dụ sẵn sàng giao hoặc [chưa được ack](../05-channels-and-reliability/05-02-confirms.md)), số message trong RAM so với trên đĩa, v.v.

[rabbitmqctl](https://www.rabbitmq.com/docs/man/rabbitmqctl.8) có thể liệt kê queue và một số metric cơ bản.

Các metric runtime như mức dùng scheduler của VM, hoạt động GC của tiến trình queue (Erlang), lượng RAM tiến trình queue dùng và độ dài mailbox của nó có thể xem bằng plugin [rabbitmq-top](https://github.com/rabbitmq/rabbitmq-server/tree/main/deps/rabbitmq_top) và trang riêng của từng queue trong management UI.

<a id="consumer-acknowledgement"></a>
## Consumer và acknowledgement (Consumers and Acknowledgements)

Có thể tiêu thụ message bằng cách đăng ký consumer (subscription), khi đó RabbitMQ đẩy message tới client, hoặc lấy từng message với giao thức có hỗ trợ (ví dụ phương thức `basic.get` của AMQP 0-9-1), tương tự HTTP GET.

Message đã giao có thể được [consumer ack](../05-channels-and-reliability/05-02-confirms.md) tường minh, hoặc tự động ngay khi message được ghi vào socket của connection.

Chế độ acknowledgement tự động thường cho thông lượng cao hơn và tốn ít băng thông mạng hơn. Tuy nhiên, nó đưa ra ít bảo đảm nhất khi có [lỗi](../05-channels-and-reliability/05-01-reliability.md). Theo kinh nghiệm chung, hãy cân nhắc chế độ thủ công trước.

<a id="prefetch-consumer-overload"></a>
### Prefetch và consumer quá tải (Prefetch and Consumer Overload)

Chế độ acknowledgement tự động cũng có thể làm quá tải những consumer không xử lý message kịp tốc độ giao. Hậu quả có thể là bộ nhớ của tiến trình consumer tăng mãi và/hoặc hệ điều hành phải swap.

Chế độ thủ công có cách [giới hạn số message đã giao mà chưa được xác nhận](../05-channels-and-reliability/05-02-confirms.md): QoS của channel (prefetch).

Consumer dùng prefetch cao (từ vài nghìn trở lên) có thể gặp vấn đề quá tải giống consumer dùng acknowledgement tự động.

Số message chưa được ack cao sẽ khiến broker dùng nhiều bộ nhớ hơn.

<a id="message-states"></a>
### Các trạng thái của message (Message States)

Như vậy, message trong queue có thể ở một trong hai trạng thái:

- Sẵn sàng giao (ready)
- Đã giao nhưng chưa được [consumer ack](../05-channels-and-reliability/05-02-confirms.md)

Có thể xem số message theo từng trạng thái trong management UI.

<a id="queue-length"></a>
## Xác định độ dài queue (Determining Queue Length)

Có một số cách xác định độ dài queue:

- Với AMQP 0-9-1, dùng một thuộc tính trong phản hồi của phương thức `queue.declare` (`queue.declare-ok`). Tên trường là `message_count`. Cách truy cập khác nhau giữa các client library.
- Dùng [RabbitMQ HTTP API](../06-plugins/06-01-management.md).
- Dùng lệnh `list_queues` của [rabbitmqctl](https://www.rabbitmq.com/docs/man/rabbitmqctl.8).

Độ dài queue được định nghĩa là số message sẵn sàng giao.

<a id="shared-temporary-queues"></a>
## Tránh queue tạm thời có tên biết trước (Avoid Temporary Queues with Well-Known Names)

[Queue tạm thời](#temporary-queues) không exclusive có thể do client đặt tên và chia sẻ giữa nhiều consumer. Tuy nhiên, cách này không được khuyến nghị, và có thể dẫn tới race condition giữa thao tác của node RabbitMQ và quá trình khôi phục của client.

Xét tình huống sau:

- Một consumer dùng queue auto-delete có tên biết trước
- Connection của client bị hỏng
- Client phát hiện và bắt đầu khôi phục connection

Vì connection bị hỏng giữ consumer duy nhất của queue auto-delete, RabbitMQ phải xóa queue đó. Thao tác này mất một khoảng thời gian, trong lúc đó consumer có thể đã khôi phục.

Khi đó, tùy thời điểm của các thao tác, queue có thể:

1. Được client đang khôi phục khai báo rồi bị xóa
2. Bị xóa rồi được khai báo lại

Trong trường hợp thứ nhất, client sẽ cố đăng ký lại consumer trên một queue đang bị xóa đồng thời, dẫn tới exception của channel.

Có hai giải pháp cho race condition căn bản này:

1. Thêm độ trễ khi khôi phục connection. Ví dụ, một số client library của RabbitMQ mặc định chờ 5 giây trước khi khôi phục connection
2. Dùng queue do server đặt tên. Cách này tránh hẳn vấn đề, vì connection mới của client sẽ dùng tên queue khác với connection trước

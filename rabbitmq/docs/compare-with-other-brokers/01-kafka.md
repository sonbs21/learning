# RabbitMQ và Apache Kafka® (RabbitMQ vs. Apache Kafka®)

> Nguồn: <https://www.rabbitmq.com/docs/compare/kafka>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

Phần lớn bài so sánh hai hệ thống này được viết từ nhiều năm trước, bởi người bán một trong hai. Bài này do đội ngũ xây dựng RabbitMQ viết, nên hãy lưu ý điều đó. Nhưng chúng tôi đã rất cố gắng mô tả Kafka theo cách tài liệu của chính nó mô tả, và nói rõ những điều Kafka làm được mà RabbitMQ không làm được. Nếu bạn thấy chỗ nào ở đây không công bằng, chúng tôi thực sự muốn biết: [hãy cho chúng tôi biết](https://github.com/rabbitmq/rabbitmq-website/discussions).

Tóm tắt ngắn: hai hệ thống xuất phát từ hai đầu đối diện của bài toán và đã tiến lại gần nhau trong nhiều năm. RabbitMQ tạo dựng danh tiếng là lựa chọn mặc định cho nhắn tin và hàng đợi tác vụ; Kafka tạo dựng danh tiếng là lựa chọn mặc định cho event streaming. Sau đó RabbitMQ có thêm log bền vững, nhân bản vào năm 2021, và Kafka có thêm ngữ nghĩa queue vào năm 2026. Năng lực ở mức cao của chúng giờ chồng lấn nhau đáng kể.

Nếu bạn cần bản tóm tắt mức cao và muốn bỏ qua chi tiết kỹ thuật, bạn có thể [nhảy thẳng tới các trường hợp sử dụng](#use-cases).

<a id="the-old-line"></a>
## Ranh giới từng chia tách chúng (The line that used to divide them)

Trong một thời gian dài, lời khuyên rất dễ đưa ra:

> RabbitMQ cho nhắn tin và hàng đợi, Kafka cho streaming.

Đó từng là lời khuyên tốt. Giờ nó đã lỗi thời ở cả hai phía.

**RabbitMQ có log thực thụ từ bản 3.9 (2021).** [Stream](../how-to-use-rabbitmq/04-streams/04-00-streams.md) là log chỉ ghi nối thêm, nhân bản, nằm trên đĩa, với thao tác đọc không phá hủy, định vị theo offset, chính sách lưu giữ và một [giao thức riêng](https://github.com/rabbitmq/rabbitmq-server/blob/main/deps/rabbitmq_stream/docs/PROTOCOL.adoc) được xây cho throughput. RabbitMQ 3.11 (2022) thêm [super stream](../how-to-use-rabbitmq/04-streams/04-00-streams.md#super-streams), tức stream được phân vùng, cùng với [single active consumer](../how-to-use-rabbitmq/04-streams/04-00-streams.md#single-active-consumer), cho phép tiêu thụ có thứ tự và song song theo partition. Stream đã là tính năng trưởng thành, được triển khai rộng rãi qua vài dòng phát hành, không phải thứ mới gắn thêm. Đây không phải queue khoác áo log; nó là log, được thiết kế là log, với cùng sự hiểu biết về phần cứng đã giúp Kafka nhanh.

**Kafka có ngữ nghĩa queue từ bản 4.2 (2026).** [KIP-932 "Queues for Kafka"](https://cwiki.apache.org/confluence/x/4hA0Dw) giới thiệu *share group*, sẵn sàng cho production từ Kafka 4.2. Share consumer nhận từng message dưới một khóa có giới hạn thời gian, acknowledge từng cái một, và có thể nhiều hơn số partition mà chúng đọc. Tài liệu của chính Kafka nói thẳng một cách đáng khen về lý do cần điều này: *"một số workload nhắn tin truyền thống không hợp với consumer group."*

Ý tưởng này đã lưu truyền nhiều năm. Tháng 4 năm 2020, đội ngũ RabbitMQ phác thảo thiết kế riêng cho [các reader cạnh tranh trên một stream](https://github.com/rabbitmq/osiris/issues/2), giống share group của Kafka một cách đáng ngạc nhiên, bốn năm trước khi KIP-932 được nộp. Chúng tôi không nhận là mình có ảnh hưởng; log áp đặt các ràng buộc tương tự lên bất kỳ ai xây thứ này.

Vì vậy cách nhìn trung thực không phải là "log so với queue". Đó là hai hệ thống trưởng thành, mỗi hệ thống giờ đều làm được cả hai việc, và mỗi hệ thống vẫn mang các giả định từ nơi nó xuất phát. Ngữ nghĩa queue của Kafka là một chế độ tiêu thụ đặt trên log. Queue của RabbitMQ là queue, và log của RabbitMQ là log.

<a id="two-models"></a>
## Hai mô hình, đặt cạnh nhau (Two models, side by side)

<a id="rabbitmq-model"></a>
### RabbitMQ tổ chức dữ liệu thế nào (How RabbitMQ organises data)

RabbitMQ chia bài toán làm hai. Publisher gửi tới một [exchange](../how-to-use-rabbitmq/01-publishing-messages/01-01-exchanges.md). Các [binding](../how-to-use-rabbitmq/01-publishing-messages/01-01-exchanges.md#what-are-bindings), tức các quy tắc gắn với exchange, quyết định queue hoặc stream nào nhận một bản sao. Exchange và binding chỉ là metadata nằm trong RabbitMQ; chúng quyết định thuật toán định tuyến và do đó định nghĩa topology định tuyến và nhắn tin.

```mermaid
graph LR
    P1["Publisher"]
    P2["Publisher"]
    X{{"Exchange<br/>direct · topic · fanout ·<br/>headers · JMS selector"}}
    QQ[["Quorum queue<br/>replicated + fsynced<br/>destructive reads"]]
    CQ[["Classic queue<br/>local, destructive reads"]]
    S[("Stream<br/>replicated append-only log<br/>non-destructive reads")]
    C1["Consumer"]
    C2["Consumer"]
    C3["Consumer at offset 0"]
    C4["Consumer at tail"]
    P1 --> X
    P2 --> X
    X -->|binding| QQ
    X -->|binding| CQ
    X -->|binding| S
    QQ --> C1
    QQ --> C2
    S --> C3
    S --> C4
```

Phía sau exchange, bạn chọn một [loại queue](../how-to-use-rabbitmq/03-queues/03-00-queues.md). Các loại queue thực sự là những cấu trúc dữ liệu khác nhau để lưu message của bạn:

| Loại | Lưu trữ | Đọc | Phù hợp nhất cho |
| :-- | :-- | :-- | :-- |
| [Quorum queue](../how-to-use-rabbitmq/03-queues/03-01-quorum-queues.md) | Log nhân bản bằng Raft, được [fsync](https://man7.org/linux/man-pages/man2/fsync.2.html) trước khi confirm | Phá hủy | Phân phối công việc khi an toàn dữ liệu và tính sẵn sàng cao là quan trọng |
| [Classic queue](../how-to-use-rabbitmq/03-queues/03-02-classic-queues.md) | Lưu bền vững cục bộ, theo từng message | Phá hủy | Queue tạm thời, luân chuyển nhiều, trên một node |
| [Stream](../how-to-use-rabbitmq/04-streams/04-00-streams.md) | Log nhân bản chỉ ghi nối thêm | Không phá hủy | Fan-out, phát lại, tồn đọng lớn, throughput cao |
| [JMS queue](https://www.rabbitmq.com/blog/2026/04/23/rabbitmq-4.3-release#jms-queue-type) *(VMware Tanzu RabbitMQ)* | Log nhân bản bằng Raft, được fsync trước khi confirm | Phá hủy hoặc không phá hủy | Ứng dụng [JMS](https://jakarta.ee/specifications/messaging/3.1/apidocs/jakarta.messaging/jakarta/jms/package-summary) cần [selector](https://www.rabbitmq.com/blog/2026/04/23/rabbitmq-4.3-release#jms-message-selectors) hoặc [queue browser](https://www.rabbitmq.com/blog/2026/04/23/rabbitmq-4.3-release#queue-browser) |
| [Queue MQTT QoS 0](../how-to-use-rabbitmq/06-plugins/06-11-mqtt.md#qos0-queue-type) | Không có | Phá hủy | Fanout gửi-rồi-quên độ trễ thấp tới subscriber [MQTT QoS 0](https://docs.oasis-open.org/mqtt/mqtt/v5.0/os/mqtt-v5.0-os.html#_Toc3901103) |

Một cluster RabbitMQ duy nhất chạy được tất cả các loại này cùng lúc.

<a id="rabbitmq-stream-model"></a>
### RabbitMQ stream tổ chức dữ liệu thế nào (How RabbitMQ streams organise data)

Stream xứng đáng có hình riêng, vì đây là chỗ giống Kafka nhất, và là chỗ người đọc tới từ Kafka thường muốn có bảng đối chiếu.

**[Super stream](../how-to-use-rabbitmq/04-streams/04-00-streams.md#super-streams)** là một stream logic được phân vùng thành các **stream** riêng lẻ. Đại khái, super stream tương ứng với topic của Kafka, và stream tương ứng với một partition của topic đó. Phép đối chiếu này không chính xác tuyệt đối, và nên hiểu khác biệt: stream của RabbitMQ là đối tượng hạng nhất, có tên riêng, tự tồn tại được, còn partition của Kafka phụ thuộc vào topic và không có danh tính độc lập. Bạn có thể tạo, bind và tiêu thụ một stream RabbitMQ mà không cần super stream nào.

```mermaid
graph LR
    SP["Stream protocol<br/>publisher"]
    AP["AMQP / MQTT / STOMP<br/>publisher"]
    X{{"Exchange"}}
    subgraph SS["Super stream: invoices"]
        direction TB
        S0[("Stream invoices-0<br/>chunks · offsets")]
        S1[("Stream invoices-1<br/>chunks · offsets")]
        S2[("Stream invoices-2<br/>chunks · offsets")]
    end
    C0["Single active consumer"]
    C1["Single active consumer"]
    C2["Single active consumer"]
    RP["Replay consumer<br/>reading from offset 0<br/>or a timestamp"]
    SP -->|direct to the stream leader| S0
    SP -->|direct to the stream leader| S1
    AP --> X
    X -->|binding| S0
    X -->|binding| S1
    X -->|binding| S2
    S0 --> C0
    S1 --> C1
    S2 --> C2
    S0 --> RP
```

Có hai điều trong sơ đồ đó đáng nêu ra.

**Publisher dùng Stream protocol ghi thẳng vào stream.** Client dùng [RabbitMQ Stream protocol](https://github.com/rabbitmq/rabbitmq-server/blob/main/deps/rabbitmq_stream/docs/PROTOCOL.adoc) tìm ra node nào chứa stream leader và publish trực tiếp tới đó, không có exchange và không có bước định tuyến trên đường đi. Đây là cùng hình dạng với producer Kafka ghi vào partition leader, và vì cùng lý do hiệu năng.

**Mọi thứ khác vẫn dùng được exchange.** Stream cũng được tích hợp như một loại "queue" bình thường, nên một thiết bị publish qua MQTT, một microservice publish qua AMQP 1.0 và một ứng dụng cũ publish qua AMQP 0-9-1 đều có thể đưa message vào cùng một stream bằng binding. Bạn có được throughput của log mà không buộc mọi producer trong hệ thống dùng chung một giao thức. Kafka không có gì tương đương: để ghi vào topic Kafka, bạn phải nói giao thức Kafka.

| Kafka | RabbitMQ | Khác biệt đáng kể |
| :-- | :-- | :-- |
| Topic | Super stream | Super stream là nhóm logic gồm các stream thật, dùng độc lập được |
| Partition | Stream | Stream là đối tượng hạng nhất có tên; partition thì không |
| Offset | Offset | Cả hai đều có [theo dõi offset](../how-to-use-rabbitmq/04-streams/04-00-streams.md#offset-tracking) phía broker |
| Record batch | [Chunk](../how-to-use-rabbitmq/04-streams/04-04-stream-filtering.md#on-disk-stream-layout) | Cùng ý tưởng, cùng mục đích: chia đều chi phí cho mọi thứ |
| Consumer group | [Single active consumer](../how-to-use-rabbitmq/04-streams/04-00-streams.md#single-active-consumer) cho mỗi partition | Cùng cách tiêu thụ có thứ tự, song song theo partition |
| Producer tới partition leader | Client Stream protocol tới stream leader | Giống nhau; RabbitMQ *còn* nhận ghi qua exchange từ các giao thức khác |

<a id="kafka-model"></a>
### Kafka tổ chức dữ liệu thế nào (How Kafka organises data)

Một **topic** Kafka được chia thành các **partition**. Partition là một chuỗi message có thứ tự, bất biến, nằm trên đĩa. Producer ghi nối vào cuối; mỗi message nhận một **offset** tăng dần. Các message cùng key rơi vào cùng partition, đó là cách Kafka bảo đảm thứ tự cho các sự kiện liên quan. Consumer theo dõi vị trí của mình bằng offset và có thể tua lại hoặc phát lại tùy ý.

```mermaid
graph LR
    P1["Producer"]
    P2["Producer"]
    subgraph T["Topic: orders"]
        direction TB
        PA["Partition 0 · offsets 0,1,2,3…"]
        PB["Partition 1 · offsets 0,1,2,3…"]
        PC["Partition 2 · offsets 0,1,2,3…"]
    end
    CG["Consumer group<br/>one consumer per partition"]
    SG["Share group<br/>many consumers per partition,<br/>per-message acknowledgement"]
    P1 --> PA
    P1 --> PB
    P2 --> PB
    P2 --> PC
    PA --> CG
    PB --> CG
    PC --> CG
    PA --> SG
    PB --> SG
    PC --> SG
```

Việc định tuyến diễn ra ở producer: client chọn partition, thường bằng cách hash một key. Broker không xem xét message. Mức song song khi tiêu thụ trong một **consumer group** bị giới hạn bởi số partition, vì mỗi partition chỉ tới tối đa một consumer trong group. **Share group** gỡ giới hạn đó, và đó phần lớn là lý do chúng tồn tại.

Đây là một thiết kế xuất sắc cho log, và là lý do Kafka rất khó bị vượt qua khi phát lại hàng terabyte lịch sử.

<a id="where-they-agree"></a>
## Nơi hai thiết kế giống nhau: streaming (Where the two designs agree: streaming)

Phần này tồn tại vì các bài so sánh thường bỏ qua nó, và bỏ qua nó tạo ra mô hình tư duy sai. RabbitMQ stream và partition của Kafka giải cùng một bài toán theo những cách giống nhau đáng kinh ngạc.

**Gom lô là đơn vị công việc.** [Tài liệu thiết kế](https://kafka.apache.org/43/design/design/) của Kafka giải thích rằng giao thức của nó được xây quanh khái niệm trừu tượng *"message set"* để các request mạng gom được nhiều message: *"Server sau đó ghi nối các khối message vào log của nó trong một lần, và consumer lấy từng khối lớn tuyến tính mỗi lần."* RabbitMQ stream dùng đúng cách tiếp cận này: một [segment của stream](../how-to-use-rabbitmq/04-streams/04-04-stream-filtering.md#on-disk-stream-layout) gồm các **chunk**, và một chunk gồm các message. Cả hai hệ thống cũng hỗ trợ [nén](../how-to-use-rabbitmq/04-streams/04-03-stream-core-plugin-comparison.md#stream-clients-sub-entry-batching-compression-options) cả lô một lần thay vì nén từng message; RabbitMQ gọi chúng là sub-entry batch.

**Một định dạng nhị phân từ producer tới đĩa tới consumer.** Kafka chuẩn hóa định dạng message giữa producer, broker và consumer để dữ liệu di chuyển giữa chúng mà không phải mã hóa lại. RabbitMQ stream làm điều tương tự, dùng [định dạng message AMQP 1.0](https://docs.oasis-open.org/amqp/core/v1.0/os/amqp-core-messaging-v1.0-os.html#section-message-format) làm biểu diễn cả trên đĩa lẫn trên đường truyền.

**Đọc zero-copy.** Vì định dạng trên đĩa chính là định dạng trên đường truyền, cả hai broker chuyển thẳng một vùng của file log tới socket bằng system call [sendfile](https://man7.org/linux/man-pages/man2/sendfile.2.html), bỏ qua vài lần sao chép qua user space. Cả hai đều mất tối ưu này khi dùng TLS.

**Page cache thay vì heap.** Không broker nào giữ log trong memory của tiến trình mình. Cả hai ghi vào hệ thống file và để page cache của hệ điều hành làm việc nó giỏi. Consumer đã bắt kịp được phục vụ từ RAM mà không cần đọc đĩa.

**Khử trùng lặp phía publisher.** Idempotent producer của Kafka gán cho mỗi producer một ID và khử trùng lặp bằng số thứ tự, nên lần thử lại sau một sự cố không rõ kết quả không tạo mục trùng trong log. RabbitMQ stream cung cấp [cùng bảo đảm này](../how-to-use-rabbitmq/04-streams/04-00-streams.md#deduplication-published-messages) qua producer có tên và publishing ID.

**Raft cho metadata của cluster.** Kafka thay ZooKeeper bằng [KRaft](https://kafka.apache.org/43/operations/kraft/). RabbitMQ thay Mnesia bằng [Khepri](../how-to-manage-rabbitmq/05-metadata-store/05-00-metadata-store.md#khepri), cũng được xây trên Raft. Cả hai dự án độc lập đi tới kết luận rằng metadata của cluster xứng đáng có một giao thức đồng thuận thực thụ.

Nếu bạn đã thấm cách Kafka đạt throughput của nó, bạn đã hiểu cách RabbitMQ stream đạt throughput của mình.

<a id="where-they-differ"></a>
## Nơi hai thiết kế khác nhau: hàng đợi (Where the two designs differ: queueing)

Sau khi đã biết triết lý thiết kế chung về streaming, hãy xem RabbitMQ và Kafka rẽ hướng thế nào quanh hàng đợi.

### Message RabbitMQ là các đơn vị công việc độc lập (RabbitMQ messages are independent items of work)

> **Mẹo (tip)**
>
> Trong Kafka, message là một vị trí trong log dùng chung. Trong RabbitMQ, message là một đơn vị công việc độc lập.

Điều đó không có nghĩa Kafka chỉ theo dõi offset: share group theo dõi bền vững trạng thái giao và số lần giao của mọi message.

Nó cũng không có nghĩa RabbitMQ đọc payload của bạn. Vì lý do hiệu năng, body của message là chuỗi byte không được diễn giải với RabbitMQ, đúng như với Kafka. Thứ RabbitMQ phân tích là phần vỏ của message: [header](https://docs.oasis-open.org/amqp/core/v1.0/os/amqp-core-messaging-v1.0-os.html#type-header), [annotation](https://docs.oasis-open.org/amqp/core/v1.0/os/amqp-core-messaging-v1.0-os.html#type-message-annotations) và [property](https://docs.oasis-open.org/amqp/core/v1.0/os/amqp-core-messaging-v1.0-os.html#type-properties). Nhờ đó mới có [định tuyến](https://www.rabbitmq.com/tutorials/tutorial-four-java), [lọc](../how-to-use-rabbitmq/04-streams/04-04-stream-filtering.md), [TTL](../how-to-use-rabbitmq/03-queues/03-03-ttl.md), [độ ưu tiên](../how-to-use-rabbitmq/03-queues/03-01-quorum-queues.md#priorities) và giao theo lịch ở phía broker.

Điều nó thực sự nói tới là **sự ràng buộc**. Số phận của một message Kafka gắn với các message bên cạnh. Vị trí của nó trong log là cố định, tiến độ của share group neo ở một start offset chỉ tiến lên khi mọi message trước đó đã đạt trạng thái kết thúc, và các byte nằm trên đĩa tới khi chính sách lưu giữ của topic xóa chúng. Message RabbitMQ không có ràng buộc nào như vậy: nó có thể được giữ lại, lên lịch lại, định tuyến lại hoặc xóa riêng, không liên quan tới các message xung quanh.

<a id="raft-per-message"></a>
### Quorum queue dùng Raft xuống tới từng message (Quorum Queues use Raft all the way down to the individual message)

[Quorum queue](../how-to-use-rabbitmq/03-queues/03-01-quorum-queues.md) là một máy trạng thái nhân bản xây trên [Raft](https://raft.github.io/). Đồng thuận phân tán là việc khiến các node khác nhau đồng ý về một giá trị, và trong Raft giá trị đó là một log các thao tác có thứ tự. Kafka dùng Raft cho metadata của cluster. RabbitMQ dùng nó cho metadata *và* cho chính queue.

Các thao tác trong log Raft của quorum queue là những sự kiện riêng cho từng message:

* *đưa message này vào queue*
* *consumer này đã cấp credit: hãy gán message*
* *message kia đã được acknowledge: hãy xóa nó*
* *message kia đã bị từ chối: hãy dead-letter nó*
* *xử lý message thất bại: hãy tăng số lần giao và đưa lại vào queue*
* *giữ message kia tới 14:32:10*

Mỗi thao tác được nhân bản tới đa số thành viên và flush xuống đĩa trước khi có hiệu lực, nghĩa là **trạng thái giao trong RabbitMQ bền vững như chính message**.

Điều đó có lợi ích cụ thể khi gặp sự cố. Nếu node chứa leader của quorum queue chết, leader mới tiếp tục với góc nhìn y hệt: message nào đã được consumer nào nhận, mỗi message đã thử bao nhiêu lần, và message nào đã được cất riêng hoặc lên lịch để giao sau. Consumer tiếp tục từ chỗ đã dừng. Trong Kafka, trạng thái giao và bộ đếm là bền vững, nhưng *việc nhận giữ*, tức consumer nào hiện đang giữ message, là trạng thái trong memory của share-partition leader. Vì vậy khi đổi leader, các message đang xử lý dở trở về `Available` để được giao lại. Đó là hành vi at-least-once đúng đắn, và với phần lớn workload thì ổn; tuy nhiên nó có nghĩa là khi một broker Kafka chuyển đổi do sự cố, sẽ có một đợt giao lại, điều đáng kể nếu việc lặp lại công việc tốn kém.

<a id="per-message-toolkit"></a>
### Bộ công cụ theo từng message của RabbitMQ (The RabbitMQ per-message toolkit)

Đây là chỗ Kafka thiếu các tính năng mà RabbitMQ có. Không tính năng nào trong số này là hiếm dùng; chúng là cơ chế hằng ngày để chạy công việc qua queue một cách đáng tin cậy. Mỗi tính năng cần broker quyết định về một message độc lập với phần còn lại.

**Trì hoãn message.** Publisher có thể gửi một message mà queue nhận, nhân bản và confirm ngay nhưng giấu khỏi consumer tới một thời điểm đã chọn.

**[Thử lại có trì hoãn](../how-to-use-rabbitmq/03-queues/03-01-quorum-queues.md#delayed-retry).** Quorum queue cất riêng message thất bại và cho nó sẵn sàng lại sau một khoảng chờ tính từ [số lần giao](../how-to-use-rabbitmq/03-queues/03-01-quorum-queues.md#when-is-delivery-count-incremented) của nó. Consumer có thể ghi đè điều đó cho từng message bằng một [timestamp](../how-to-use-rabbitmq/03-queues/03-01-quorum-queues.md#explicit-delivery-time) chính xác. Vậy khi một API phía sau giới hạn tốc độ của *một* tenant bằng header `Retry-After`, riêng message đó được lên lịch lại đúng lúc API sẵn sàng, còn công việc của mọi người khác tiếp tục ở tốc độ tối đa.

**Hoãn message.** Consumer có thể *cất* một message dưới một token tự chọn và yêu cầu lấy lại đúng message đó sau này, khi cần, lúc một điều kiện bên ngoài xảy ra: nhà cung cấp xác nhận, một file tới nơi, một phê duyệt. Message được queue giữ bền vững thay vì nằm trong memory của consumer.

**[Message TTL](../how-to-use-rabbitmq/03-queues/03-03-ttl.md).** Mỗi message có thể có TTL riêng, hết hạn theo lịch của riêng nó.

**[32 mức ưu tiên nghiêm ngặt](../how-to-use-rabbitmq/03-queues/03-01-quorum-queues.md#priorities).** Message khẩn cấp vượt lên trước lượng tồn đọng.

**[Định tuyến dead-letter](../how-to-use-rabbitmq/03-queues/03-06-dlx.md).** Message bị từ chối được định tuyến lại *qua một exchange*, nên đường đi khi thất bại có cùng năng lực định tuyến như đường đi khi thành công: các loại thất bại khác nhau tới các queue khác nhau, do các đội khác nhau phụ trách.

**[Outcome modified](https://www.rabbitmq.com/blog/2024/10/11/modified-outcome).** Consumer có thể thêm hoặc đổi [message annotation](https://docs.oasis-open.org/amqp/core/v1.0/os/amqp-core-messaging-v1.0-os.html#type-message-annotations) *trên đường trả về*, ghi lại vì sao thất bại, khi nào và trên consumer nào. Consumer tiếp theo nhận message sẽ thấy chúng. Hay hơn nữa, khi dead-letter tới một [headers exchange](https://www.rabbitmq.com/tutorials/amqp-concepts#exchange-headers), các annotation đó điều khiển việc định tuyến, nên trên thực tế consumer chọn được message thất bại của nó rơi vào dead-letter queue nào: một queue cho lỗi tạm thời đáng thử lại, một queue cho lỗi nghiệp vụ mà con người phải xem, một queue cho schema không biết.

**[Xử lý poison message](../how-to-use-rabbitmq/03-queues/03-01-quorum-queues.md#poison-message-handling).** Message liên tục thất bại được dead-letter thay vì lặp mãi.

**[Timeout của consumer](../how-to-use-rabbitmq/03-queues/03-01-quorum-queues.md#consumer-timeout).** Message của consumer bị kẹt được trả lại và giao cho consumer khỏe mạnh.

**[Single active consumer](../how-to-use-rabbitmq/02-consuming-messages/02-00-consumers.md#single-active-consumer) và [độ ưu tiên của consumer](../how-to-use-rabbitmq/02-consuming-messages/02-03-consumer-priority.md).** Kiểm soát consumer *nào* nhận message tiếp theo, gồm cả mẫu dự phòng nóng.

**[Message interceptor](../how-to-use-rabbitmq/07-protocols/07-06-message-interceptors.md).** RabbitMQ chạy được logic tùy chỉnh của bạn trên mọi message: đóng dấu, kiểm tra hợp lệ, thêm annotation.

**Đĩa bám theo lượng tồn đọng.** Message đã acknowledge được xóa và dung lượng của nó cuối cùng được thu hồi, nên queue hội tụ về rỗng. Mức dùng đĩa của partition Kafka thì bám theo khoảng thời gian lưu giữ: công việc đã hoàn tất vẫn được lưu, và vẫn tốn tiền, tới khi hết thời hạn lưu giữ.

<a id="share-groups"></a>
### Share group của Kafka thay đổi gì và không thay đổi gì (What Kafka share groups do and do not change)

Share group lấp một khoảng trống có thật. Nên nói chính xác chúng làm gì, vì phần quảng bá quanh chúng thì không chính xác.

Chúng **có** cho bạn: nhiều consumer trên mỗi partition, acknowledge theo từng message, đếm bền vững số lần giao của từng message với giới hạn cấu hình được, khóa nhận giữ mặc định 30 giây tự nhả nếu consumer chết, và các trạng thái giao tường minh `release` / `reject` / `renew`. Nếu yêu cầu của bạn là *"trải công việc ra một nhóm consumer có số lượng thay đổi và thử lại các lần thất bại"*, thì giờ Kafka làm được.

Điều share group của Kafka không thay đổi là tầng lưu trữ bên dưới:

* **Acknowledge không xóa.** Message nằm lại trong partition tới khi chính sách lưu giữ xóa nó, nên bạn định cỡ đĩa theo khoảng thời gian lưu giữ thay vì theo lượng tồn đọng.
* **Không có TTL theo từng message, độ ưu tiên, trì hoãn, hoãn lại, hay trả về kèm annotation của consumer.**
* **Không có định tuyến dead-letter.** Từ chối sẽ lưu trữ (archive) message đối với share group đó; nó nên đi đâu và được xử lý lại thế nào là việc bạn phải tự xây.
* **Nghẽn đầu hàng (head-of-line blocking) được giảm, không được loại bỏ.** Cửa sổ message đang xử lý của share group trải từ start offset của share-partition tới offset cuối cùng đã lấy, và cả khoảng đó bị giới hạn, mặc định 2000 offset (`share.partition.max.record.locks`). Start offset chỉ tiến lên khi *mọi* message trước đó đã đạt trạng thái kết thúc, và các message nằm sau một message chưa xong không thể rời cửa sổ kể cả khi đã được acknowledge. Vì vậy một message duy nhất còn đang xử lý, dù nó liên tục thất bại hay chỉ đơn giản là chậm, ghim chặt start offset trong khi công việc đã xong dồn lại phía sau, và khi khoảng này chạm giới hạn thì không lấy thêm message nào từ partition đó nữa. Tình trạng đứng kéo dài chừng nào message đó còn chưa xong. Trong RabbitMQ, message chưa acknowledge không bao giờ chặn việc giao message khác: các consumer khác vẫn nhận công việc, và message có vấn đề có thể được dead-letter, trì hoãn hoặc cất hẳn khỏi đường giao.
* **Mọi lần đọc do partition leader phục vụ.** Consumer thường có thể được hướng tới một follower ở gần ([KIP-392](https://cwiki.apache.org/confluence/display/KAFKA/KIP-392%3A+Allow+consumers+to+fetch+from+closest+replica)), nếu người vận hành cấu hình `replica.selector.class` và consumer đặt `client.rack`. KIP đó tồn tại vì đọc từ một leader ở xa rất tốn kém:
  > consumer bị giới hạn chỉ lấy dữ liệu từ leader, nên không có cách dễ dàng nào để tận dụng tính cục bộ nhằm giảm lưu lượng tốn kém giữa các trung tâm dữ liệu.

  Share group không có lối thoát đó: request `ShareFetch` không mang rack, phản hồi của nó không mang replica đọc ưu tiên, và broker luôn đọc từ leader. Trái lại, trong RabbitMQ, quorum queue [giao từ bất kỳ thành viên nào cục bộ với consumer](https://www.rabbitmq.com/blog/2020/06/23/quorum-queues-local-delivery), leader hay follower, không cần cấu hình gì. Vì vậy consumer của quorum queue đọc từ node mà chúng kết nối tới, nhờ đó giảm tải đọc cho leader và, với cluster [trải qua nhiều trung tâm dữ liệu](../how-to-manage-rabbitmq/07-clustering/07-01-clustering.md#wan), giữ đường giao nằm trong site cục bộ.
* **Không có lọc phía server.** Cả consumer group lẫn share group đều không diễn đạt được "chỉ đưa tôi những message tôi quan tâm"; mọi consumer nhận mọi thứ trong các partition được gán và bỏ đi những gì nó không cần, trả toàn bộ chi phí mạng và deserialize cho việc đó.
* **Record vẫn không được broker diễn giải.** Không có interceptor, không có selector phía broker, không có định tuyến theo nội dung.

<a id="durability"></a>
## Độ bền vững: "đã acknowledge" thực sự nghĩa là gì (Durability: what "acknowledged" actually means)

Martin Kleppmann viết trong *Designing Data-Intensive Applications*:

> Không tồn tại độ bền vững hoàn hảo: nếu mọi ổ đĩa và mọi bản sao lưu của bạn bị phá hủy cùng lúc, hiển nhiên cơ sở dữ liệu của bạn không thể làm gì để cứu bạn. [...] Trên thực tế, không có kỹ thuật đơn lẻ nào bảo đảm được tuyệt đối. Chỉ có các kỹ thuật giảm rủi ro khác nhau, gồm ghi xuống đĩa, nhân bản tới máy ở xa và sao lưu, và có thể cũng như nên dùng chúng cùng nhau.

Vì vậy, bảo đảm về độ bền vững của một hệ thống phụ thuộc vào việc những kỹ thuật giảm rủi ro nào được bật. Cả hai dự án ghi rõ mặc định của mình, nên dễ so sánh công bằng, và khác biệt là đáng kể.

**Mặc định Kafka chỉ dựa vào nhân bản.** [Tài liệu](https://kafka.apache.org/43/operations/hardware-and-os/#application-vs-os-flush-management) của nó không mơ hồ:

> Lưu ý độ bền vững trong Kafka không đòi hỏi đồng bộ dữ liệu xuống đĩa, vì node gặp sự cố sẽ luôn phục hồi từ các replica của nó. Chúng tôi khuyến nghị dùng các thiết lập flush mặc định, vốn tắt hoàn toàn fsync của ứng dụng.

Thiết lập `flush.messages` theo từng topic có thể buộc fsync cho mỗi message, nhưng [tài liệu](https://kafka.apache.org/43/configuration/topic-configs/#topicconfigs_flush.messages) khuyên không nên:

> Nói chung chúng tôi khuyên bạn không đặt giá trị này và dùng nhân bản để có độ bền vững

Cần rõ điều này nghĩa là gì trên thực tế. Khi producer Kafka nhận acknowledgement với `acks=all`, message nằm trong page cache của mọi in-sync replica. Nó không nhất thiết nằm trên đĩa vật lý nào. Cấu hình mặc định của Kafka không tự flush log. Thay vào đó, nó dựa vào hệ điều hành để ghi các trang đó xuống đĩa, nghĩa là mặc định có thể mất vài giây trước khi dữ liệu được lưu vật lý.

Do đó bảo đảm về độ bền vững đúng chừng nào các sự cố còn độc lập với nhau. Một máy chết là chịu được, vì các máy khác vẫn có dữ liệu và cuối cùng sẽ flush nó.

> **Cảnh báo (warning)**
>
> Nếu mọi in-sync replica trong trung tâm dữ liệu tại chỗ của bạn mất điện cùng lúc, thì các message Kafka đã acknowledge với publisher nhưng chưa fsync sẽ bị mất.

Thiết kế của Kafka giả định sự cố phần cứng là độc lập, và một sự cố điện có tương quan chính là thứ phá vỡ giả định đó. Trải replica qua nhiều rack hoặc availability zone khiến nó khó xảy ra, và với phần lớn bản triển khai trên đám mây, đó là đánh đổi hoàn toàn hợp lý, nên nó là mặc định.

Cách giảm thiểu đó giả định các zone riêng biệt có nguồn điện độc lập. Nhiều bản triển khai tại chỗ và đám mây riêng chạy từ một cơ sở duy nhất trên một đường điện duy nhất, nơi mà tách biệt ở mức rack hay phần mềm bao nhiêu cũng không mang lại điều đó. Vì vậy nên xác nhận với đội hạ tầng rằng các "zone" của bạn có thực sự dùng nguồn điện riêng không, trước khi dựa vào nó.

Với thanh toán, đơn hàng, hoặc bất cứ thứ gì có hệ quả pháp lý hay tài chính, đây nên là quyết định có ý thức thay vì thứ được thừa hưởng.

**Quorum queue của RabbitMQ mặc định làm cả hai.** Quorum queue chỉ phát publisher confirm khi đa số thành viên Raft của nó đã *ghi và flush* message xuống đĩa. Cắt điện cả trung tâm dữ liệu thì các message đã confirm vẫn còn đó khi có điện lại. Đây là mức bền vững cao nhất mà một hệ thống thực tế đạt được.

**RabbitMQ stream đánh đổi giống Kafka, và chúng tôi nên nói điều đó.** [Stream không fsync tường minh](../how-to-use-rabbitmq/04-streams/04-00-streams.md#data-safety); giống Kafka, chúng dựa vào nhân bản cộng với việc hệ điều hành ghi xuống đĩa, và chịu cùng rủi ro trước sự cố có tương quan.

Điều khác biệt là có được lựa chọn hay không. **Trong Kafka, dùng ngữ nghĩa queue không thay đổi câu chuyện về độ bền vững**: share group tiêu thụ từ các topic bình thường, nên một work queue được lưu y hệt một event stream và thừa hưởng cùng rủi ro page cache, với các thiết lập `flush.messages`/`flush.ms` không được khuyến khích là công cụ duy nhất. Điều đó quan trọng vì các workload hàng đợi, như đơn hàng, thanh toán và job không được phép làm rơi, thường là nơi độ bền vững quan trọng nhất. Trong RabbitMQ, bạn chọn theo từng đích: stream ở nơi đánh đổi của Kafka là đúng, quorum queue ở nơi không đúng, trong cùng một cluster.

<a id="fsync-cost"></a>
### Vì sao fsync theo từng message rẻ trong RabbitMQ và đắt trong Kafka (Why fsync per message is cheap in RabbitMQ and expensive in Kafka)

[Tài liệu](https://kafka.apache.org/43/operations/hardware-and-os/#application-vs-os-flush-management) của Kafka đưa ra hai lý do để không khuyến khích `flush.messages`:

> Nhược điểm của việc dùng thiết lập flush ở mức ứng dụng là nó kém hiệu quả hơn về cách dùng đĩa (hệ điều hành có ít khả năng sắp xếp lại các lần ghi hơn) và có thể gây thêm độ trễ, vì fsync trong phần lớn hệ thống file Linux chặn việc ghi vào file, trong khi việc flush nền khóa chi tiết hơn nhiều, ở mức trang.

Cả hai điểm đều đúng, và kiến trúc giải thích vì sao chúng gây khó khi mở rộng quy mô.

Trong Kafka, log là **theo từng partition**. Bước kiểm tra flush nằm trong đường ghi nối, bên trong khóa ghi nối của chính partition đó, và mỗi lần flush đồng bộ segment cùng các index offset, thời gian và transaction của nó. Không có gì phối hợp việc flush giữa các partition, vì không có gì dùng chung để phối hợp: mỗi partition là một thư mục file segment riêng. Vì vậy bật fsync theo từng message tốn một lần flush riêng cho mỗi partition. Đây không phải sơ suất: thiết kế của Kafka coi nhân bản là *cơ chế* bền vững, nên đường flush chưa bao giờ được định làm đường chạy nóng.

RabbitMQ xuất phát từ giả định ngược lại, và thư viện Raft của nó, [Ra](https://github.com/rabbitmq/ra), là bản triển khai **multi-Raft** một cách tường minh: một node chạy hàng nghìn cluster Raft độc lập, mỗi quorum queue một cluster, và chúng **dùng chung một write-ahead log** (WAL). WAL là một server gom lô: nó thu các thao tác tới từ nhiều quorum queue khác nhau, ghi chúng vào file WAL dùng chung trong một lần ghi, gọi fsync **một lần**, và chỉ sau đó mới báo cho từng queue rằng các entry của nó đã bền vững. Vì mọi quorum queue ghi nối vào cùng một file, một lần fsync khiến các lần ghi của tất cả chúng bền vững cùng lúc, nên số lần gọi fsync bám theo nhịp gom lô thay vì theo số queue. Trong Kafka, nơi mỗi partition có file riêng, một lần fsync không thể phủ nhiều partition dù các lần gọi được lập lịch thế nào.

> **Mẹo (tip)**
>
> RabbitMQ được thiết kế cho cả ba: nhiều queue, an toàn dữ liệu và throughput cùng lúc. Với hàng nghìn quorum queue, mọi message được nhân bản và ghi xuống lưu trữ vật lý trước khi được acknowledge.
>
> Kiến trúc của Kafka không cho bạn cả ba: chọn tối đa hai, và thứ bạn bỏ thường là an toàn dữ liệu.

<a id="disaster-recovery"></a>
### Phục hồi thảm họa (Disaster recovery)

[VMware Tanzu RabbitMQ](https://techdocs.broadcom.com/us/en/vmware-tanzu/data-solutions/tanzu-rabbitmq-on-kubernetes/4-3/tanzu-rabbitmq-kubernetes/standby-replication.html) bổ sung nhân bản liên tục schema và dữ liệu tới các cluster dự phòng ở trung tâm dữ liệu khác, để có thể nâng một site lên làm chính sau thảm họa. Thứ tương đương của Kafka, MirrorMaker 2, đi kèm Apache Kafka và được xây trên Kafka Connect; các năng lực đa vùng phong phú hơn tới từ các nhà cung cấp Kafka thương mại.

| | Nhân bản | fsync trước khi confirm | Chịu được mất điện toàn site | Dự phòng xuyên site |
| :-- | :-- | :-- | :-- | :-- |
| Topic Kafka, ngữ nghĩa streaming và queue | Có | Không, mặc định không khuyến khích | Không, message đã acknowledge có thể mất | MirrorMaker 2 |
| RabbitMQ stream | Có | Không, đánh đổi giống Kafka | Không, rủi ro giống Kafka | [Warm Standby Replication](https://techdocs.broadcom.com/us/en/vmware-tanzu/data-solutions/tanzu-rabbitmq-on-kubernetes/4-3/tanzu-rabbitmq-kubernetes/standby-replication.html) |
| RabbitMQ quorum queue | Có | Có | Có | [Warm Standby Replication](https://techdocs.broadcom.com/us/en/vmware-tanzu/data-solutions/tanzu-rabbitmq-on-kubernetes/4-3/tanzu-rabbitmq-kubernetes/standby-replication.html) |

<a id="routing"></a>
## Định tuyến và lọc phía broker (Broker-side routing and filtering)

Trong Kafka, định tuyến là việc của producer: client hash một key để chọn partition, và consumer đăng ký cả topic. Mọi thứ chọn lọc hơn diễn ra trong ứng dụng tiêu thụ. Consumer group và share group không có bộ lọc; vì vậy trên Kafka, "fan-out có chọn lọc tới các bên quan tâm" thường biến thành tình trạng topic sinh sôi tràn lan.

> **Mẹo (tip)**
>
> Một trong những thế mạnh chính của RabbitMQ là mô hình mạnh mẽ gồm [exchange](../how-to-use-rabbitmq/01-publishing-messages/01-01-exchanges.md), [binding](../how-to-use-rabbitmq/01-publishing-messages/01-01-exchanges.md#what-are-bindings) và [queue](../how-to-use-rabbitmq/03-queues/03-00-queues.md), cho phép định tuyến linh hoạt phía broker.

RabbitMQ đặt việc định tuyến ở broker, nơi client thay đổi được nó một cách động lúc chạy mà không phải triển khai lại client hay broker.

[Exchange](../how-to-use-rabbitmq/01-publishing-messages/01-01-exchanges.md) định nghĩa thuật toán định tuyến. RabbitMQ đi kèm vài loại exchange tích hợp sẵn gồm [direct](../how-to-use-rabbitmq/01-publishing-messages/01-01-exchanges.md#direct), [topic](../how-to-use-rabbitmq/01-publishing-messages/01-01-exchanges.md#topic) (hỗ trợ mẫu ký tự đại diện như `orders.eu.*.priority`), [fanout](../how-to-use-rabbitmq/01-publishing-messages/01-01-exchanges.md#fanout), [headers](https://www.rabbitmq.com/tutorials/amqp-concepts#exchange-headers), [local random](../how-to-use-rabbitmq/01-publishing-messages/01-03-local-random-exchange.md), [consistent-hash](https://github.com/rabbitmq/rabbitmq-server/tree/main/deps/rabbitmq_consistent_hash_exchange) và nhiều loại khác. [Binding giữa exchange với exchange](../how-to-use-rabbitmq/01-publishing-messages/01-06-e2e.md) cho phép ghép chúng thành topology phức tạp hơn. Ví dụ, một client JMS đăng ký một [JMS topic](https://jakarta.ee/specifications/messaging/3.1/jakarta-messaging-spec-3.1#topic-semantics) với một [JMS message selector](https://jakarta.ee/specifications/messaging/3.1/jakarta-messaging-spec-3.1#using-message-selection) sẽ tạo một binding giữa exchange với exchange, dùng topic exchange làm giai đoạn lọc đầu tiên và exchange JMS message selector làm giai đoạn lọc thứ hai.

Loại exchange là một điểm mở rộng: bạn có thể phát triển và triển khai loại exchange tùy chỉnh của riêng mình.

Với stream, nơi consumer đọc một log dùng chung thay vì một queue riêng, RabbitMQ cũng hỗ trợ lọc phía broker ([chi tiết đầy đủ](../how-to-use-rabbitmq/04-streams/04-04-stream-filtering.md)):

1. **[Bloom filter](../how-to-use-rabbitmq/04-streams/04-04-stream-filtering.md#stage-1-bloom-filter)** cho phép broker bỏ qua cả chunk trên đĩa mà không giải mã chúng; rất rẻ, và rất hiệu quả khi một stream chứa nhiều chủ đề con logic.
2. **[AMQP filter expression](../how-to-use-rabbitmq/04-streams/04-04-stream-filtering.md#stage-2-amqp-filter-expressions)** khớp theo các property cụ thể của message, và viết được dưới dạng [biểu thức SQL](https://www.rabbitmq.com/blog/2025/09/23/sql-filter-expressions).

Hệ quả thực tế: khi bạn có hàng nghìn loại sự kiện khác nhau, Kafka đẩy bạn về phía nhiều topic hoặc nhiều partition hơn, mỗi thứ có metadata, file handle và chi phí nhân bản riêng. RabbitMQ cho phép bạn giữ một stream và lọc phía server, nên consumer chỉ trả chi phí mạng cho những message chúng thực sự cần.

VMware Tanzu RabbitMQ mở rộng cùng ý tưởng sang [JMS queue](https://www.rabbitmq.com/blog/2026/04/23/rabbitmq-4.3-release#jms-queue-type) với [JMS message selector](https://www.rabbitmq.com/blog/2026/04/23/rabbitmq-4.3-release#jms-message-selectors), được đánh giá trên broker.

<a id="routing-example"></a>
### Một ví dụ cụ thể: `orders.#` (A worked example: `orders.#`)

Giả sử một consumer muốn mọi message về đơn hàng, bất kể vùng, bất kể độ ưu tiên. Trong RabbitMQ, đó là một binding với một [topic exchange](https://www.rabbitmq.com/tutorials/tutorial-five-java) có mẫu `orders.#`, do consumer declare lúc chạy. Publisher không biết và cũng không quan tâm, và không consumer hiện có nào bị ảnh hưởng.

Kafka không có thứ tương đương trực tiếp, vì không có gì để mẫu đó khớp vào: broker không nhìn key hay header của message khi quyết định giao gì. Có ba cách xử lý vòng, và mỗi cách đều có giá.

1. **Chia dữ liệu ra nhiều topic** như `orders.eu.priority`, `orders.us.standard`, v.v., rồi đăng ký bằng regex theo *tên* topic: `consumer.subscribe(Pattern.compile("orders\\..*"))`. Cách này thực sự hoạt động và là thứ gần nhất. Nhưng *producer* phải cam kết theo cách phân loại ngay lúc ghi, mỗi tổ hợp trở thành một topic mang partition, file, metadata và chi phí nhân bản riêng, và thêm một chiều nghĩa là tạo một thế hệ tên topic mới. Cũng lưu ý đăng ký theo mẫu thuộc về consumer thường: `KafkaShareConsumer` chỉ nhận danh sách tên topic tường minh, nên chế độ hàng đợi của Kafka hoàn toàn không đăng ký theo mẫu được.
2. **Một topic, lọc ở consumer**: đơn giản, nhưng mọi consumer lấy và deserialize mọi message để rồi bỏ đi phần lớn, trả toàn bộ chi phí mạng và CPU cho những message nó không cần.
3. **Một job xử lý stream**: đọc topic, lọc, ghi ra một topic dẫn xuất. Đúng đắn và đúng kiểu Kafka, nhưng đó là thêm một ứng dụng phải triển khai và giám sát, thêm một bản sao dữ liệu trên đĩa và thêm độ trễ đầu cuối.

Khác biệt cốt lõi là *ai quyết định*. Trong Kafka, việc chọn lọc diễn ra ở mức topic và chỉ ở đó: lựa chọn tên topic của producer ấn định ngay lúc ghi những gì consumer đăng ký được. Trong RabbitMQ, consumer khai báo điều nó quan tâm bất cứ lúc nào nó muốn, và broker làm việc so khớp.

<a id="protocols"></a>
## Giao thức và client (Protocols and clients)

Kafka có một giao thức đường truyền. Nó được ghi tài liệu tốt và được triển khai rộng rãi. Nó không phải một tiêu chuẩn độc lập hay chính thức. Tuy nhiên, nó đã trở thành chuẩn "de facto" vì các nền tảng streaming "tương thích Kafka" khác đã xuất hiện trong những năm gần đây. Client được duy trì chính thức là client Java. Một số nhà cung cấp thương mại hỗ trợ thêm các client Kafka khác.

> **Mẹo (tip)**
>
> RabbitMQ coi hỗ trợ đa giao thức là một tính năng: một broker cho mọi trường hợp nhắn tin của bạn. Nhiều client ở nhiều ngôn ngữ được [hỗ trợ chính thức](https://www.rabbitmq.com/client-libraries/devtools).

| Giao thức | RabbitMQ | Apache Kafka |
| :-- | :-- | :-- |
| [AMQP 1.0](https://docs.oasis-open.org/amqp/core/v1.0/os/amqp-core-overview-v1.0-os.html) (chuẩn ISO/IEC và OASIS) | [Có](https://www.rabbitmq.com/blog/2024/08/05/native-amqp) | Không |
| [AMQP 0-9-1](https://github.com/rabbitmq/amqp-0.9.1-spec/blob/main/docs/amqp-0-9-1-reference.md) | Có | Không |
| MQTT 3.1, [3.1.1](https://docs.oasis-open.org/mqtt/mqtt/v3.1.1/os/mqtt-v3.1.1-os.html), [5.0](https://docs.oasis-open.org/mqtt/mqtt/v5.0/mqtt-v5.0.html) (chuẩn ISO/IEC và OASIS) | [Có](https://www.rabbitmq.com/blog/2023/03/21/native-mqtt) | Không |
| [STOMP](../how-to-use-rabbitmq/06-plugins/06-09-stomp.md) | Có | Không |
| [RabbitMQ Stream protocol](../how-to-use-rabbitmq/04-streams/04-01-stream.md) | Có | Không |
| Giao thức Kafka | Không | Có |
| [WebSocket](https://datatracker.ietf.org/doc/html/rfc6455) (chuẩn IETF) | Có: [AMQP 1.0 qua WebSocket](https://www.rabbitmq.com/blog/2025/04/16/amqp-websocket), [MQTT qua WebSocket](../how-to-use-rabbitmq/06-plugins/06-12-web-mqtt.md) và [STOMP qua WebSocket](../how-to-use-rabbitmq/06-plugins/06-10-web-stomp.md) | Chỉ có proxy bên ngoài của cộng đồng |
| [JMS](https://jakarta.ee/specifications/messaging/3.1/jakarta-messaging-spec-3.1) (Java Message Service API) | Có: được hỗ trợ trong [VMware Tanzu RabbitMQ](https://techdocs.broadcom.com/us/en/vmware-tanzu/data-solutions/tanzu-rabbitmq-oci/4-3/tanzu-rabbitmq-oci-image/site-jms.html) qua AMQP 1.0 | Không |
| HTTP | [Management HTTP API](../how-to-use-rabbitmq/06-plugins/06-01-management.md#http-api) | Admin API; REST proxy là sản phẩm của nhà cung cấp |

Trong RabbitMQ, một message publish qua MQTT từ thiết bị IoT có thể được một dịch vụ backend tiêu thụ qua AMQP 1.0 và được một job phân tích đọc lại từ stream qua RabbitMQ Stream Protocol. RabbitMQ xử lý việc [chuyển đổi](../how-to-use-rabbitmq/07-protocols/07-03-conversions.md) giao thức một cách trong suốt phía broker và ghi tài liệu chính xác về chúng.

Điều này quan trọng nhất ở phần rìa của kiến trúc. Nếu bạn tiếp nhận lưu lượng IoT, phục vụ trình duyệt, hoặc tích hợp một hệ thống Java dùng JMS, RabbitMQ làm việc đó trong chính broker bạn đang chạy. Với Kafka, mỗi thứ là một thành phần riêng (một MQTT broker, một WebSocket proxy, một cầu nối JMS) phải triển khai, bảo mật và giám sát.

<a id="security"></a>
## Bảo mật (Security)

Ở đây cả hai hệ thống đều đạt cấp doanh nghiệp, và không hệ thống nào nên là lý do để loại hệ thống kia. Khác biệt nằm ở độ chi tiết và ở những gì có sẵn.

| | RabbitMQ | Apache Kafka |
| :-- | :-- | :-- |
| Mã hóa đường truyền | TLS trên mọi giao thức, gồm cả giữa các node | TLS trên listener của client và giữa các broker |
| Xác thực | [SASL](https://datatracker.ietf.org/doc/html/rfc4422): tên người dùng/mật khẩu, mTLS, [chứng chỉ x.509](../how-to-manage-rabbitmq/03-authentication-and-authorization/03-00-access-control.md#certificate-authentication), [LDAP](../how-to-manage-rabbitmq/03-authentication-and-authorization/03-14-ldap.md), [OAuth 2.0 / OIDC](../how-to-manage-rabbitmq/03-authentication-and-authorization/03-02-oauth2.md), backend cắm thêm được | SASL: GSSAPI (Kerberos), PLAIN, SCRAM-SHA-256/512, OAUTHBEARER; mTLS |
| Phân quyền | [Quyền](../how-to-manage-rabbitmq/03-authentication-and-authorization/03-00-access-control.md#authorisation) theo [vhost](../how-to-manage-rabbitmq/02-configuration/02-03-vhosts.md) và theo user, hỗ trợ biểu thức chính quy, [phân quyền theo topic](../how-to-manage-rabbitmq/03-authentication-and-authorization/03-00-access-control.md#topic-authorisation), [ACL](../how-to-manage-rabbitmq/03-authentication-and-authorization/03-00-access-control.md#authorisation) | ACL theo tài nguyên, ACL theo tiền tố |
| Cô lập tenant | [Virtual host](../how-to-manage-rabbitmq/02-configuration/02-03-vhosts.md): namespace có exchange, queue, quyền và [giới hạn](../how-to-manage-rabbitmq/02-configuration/02-03-vhosts.md#limits) riêng | Quy ước đặt tên topic cộng ACL theo tiền tố cộng quota |
| Bảo vệ tài nguyên | [Giới hạn](../how-to-manage-rabbitmq/08-resource-management/08-01-limits.md) connection và queue theo vhost và theo user | Quota của client và broker, hãm tốc độ request |
| Quản lý thông tin đăng nhập | Management UI, HTTP API, CLI, import/export definition | CLI, Admin API |

Có hai điều đáng nêu ra. Thứ nhất, **virtual host là ranh giới thật**, không phải quy ước: user có quyền truy cập vhost `payments` không thể thấy, gọi tên hay va chạm với bất cứ thứ gì trong `analytics`, và bạn export rồi import lại được toàn bộ topology của một vhost dưới dạng file definition. Cách tiếp cận đa tenant được ghi trong tài liệu Kafka là cấu trúc đặt tên topic phân cấp, được áp đặt bằng ACL theo tiền tố: dùng được, phổ biến, và giống quy ước hơn là ranh giới. Thứ hai, **phân quyền theo topic cho phép RabbitMQ phân quyền theo routing key**, nên quyền có thể đi theo cách phân loại sự kiện của bạn bên cạnh tên queue.

[VMware Tanzu RabbitMQ](https://www.rabbitmq.com/commercial-features) bổ sung tuân thủ FIPS 140-2, [ghi log kiểm toán](https://techdocs.broadcom.com/us/en/vmware-tanzu/data-solutions/tanzu-rabbitmq-on-kubernetes/4-3/tanzu-rabbitmq-kubernetes/audit-logger.html) các sự kiện nội bộ như ai đã xóa một queue, và quét [CVE](https://www.rabbitmq.com/security#security-advisories) liên tục cho cả RabbitMQ lẫn các phụ thuộc của nó.

<a id="performance"></a>
## Hiệu năng (Performance)

> **Mẹo (tip)**
>
> Cả hai hệ thống chuyển được nhiều message mỗi giây hơn mức mà tuyệt đại đa số ứng dụng từng tạo ra.

*"RabbitMQ chậm"* là hiểu lầm phổ biến nhất trên thị trường. Hãy xem khách quan vài con số để biết đó là sự thật hay hư cấu.

* Một **quorum queue** xử lý cỡ [**80.000 message mỗi giây**](https://www.rabbitmq.com/blog/2024/08/21/amqp-benchmarks#summary-quorum-queues), trong khi nhân bản và fsync từng message.
* Một **classic queue** xử lý cỡ [**100.000 message mỗi giây**](https://www.rabbitmq.com/blog/2024/08/21/amqp-benchmarks#summary-classic-queues).
* Một **stream** đọc ở mức [**vài triệu message mỗi giây**](https://www.rabbitmq.com/blog/2025/09/26/stream-delivery-optimization) khi các chunk được lấp đầy tốt. Với sub-entry batching, throughput đầu cuối của một stream đã đo được trên [**4 triệu message mỗi giây**](https://youtu.be/GxdyQSUEj5U?si=I5e2F5KzIdhOR1lR&t=1689) và của năm stream trên **17 triệu message mỗi giây**

Ở cả hai hệ thống, throughput trên log do mức độ đầy của các chunk quyết định. Một stream được nạp từng message một sẽ chậm vì cùng lý do khiến một partition Kafka được nạp từng message một chậm. [Bài blog về tối ưu việc giao](https://www.rabbitmq.com/blog/2025/09/26/stream-delivery-optimization) cho thấy khác biệt 20 lần giữa stream được gom lô tốt (lượng vào cao) và stream gom lô kém (lượng vào thấp).

Các [thí nghiệm RabbitMQ so với Kafka](https://github.com/ggreen/rabbit-vs-kafka-experiments) cho cùng kết luận: với streaming, RabbitMQ Streams và Kafka ngang ngửa nhau về cả throughput lẫn độ trễ. Không bên nào có lợi thế tốc độ về mặt cấu trúc ở đây, điều dễ hiểu vì [hai bên có chung phần lớn thiết kế nền tảng](#where-they-agree).

Hãy nhớ điều đó khi đọc bất kỳ benchmark đối đầu nào ở nơi khác. Hai hệ thống có các nút chỉnh rất khác nhau (kích thước lô và chunk, thiết lập ack/confirm, hệ số nhân bản, nén, cách thiết lập đĩa và mạng), và một benchmark tinh chỉnh kỹ một bên trong khi để bên kia ở mặc định là so sánh công sức tinh chỉnh, không phải so sánh năng lực của hệ thống. Luôn đọc và hiểu cấu hình trước khi đọc kết quả.

<a id="operations"></a>
## Các điểm cân nhắc về vận hành (Operational considerations)

**Management UI có sẵn.** RabbitMQ đi kèm một [management plugin](../how-to-use-rabbitmq/06-plugins/06-01-management.md) có giao diện Web, một [HTTP API](../how-to-use-rabbitmq/06-plugins/06-01-management.md#http-api) và CLI [`rabbitmqadmin`](../how-to-manage-rabbitmq/01-cli/01-01-management-cli.md): xem queue, [trace](../how-to-monitor-rabbitmq/03-firehose.md) message, đổi [policy](../how-to-manage-rabbitmq/04-policies-and-parameters/04-01-policies.md), [export và import lại](../how-to-manage-rabbitmq/04-policies-and-parameters/04-03-definitions.md) toàn bộ topology. Apache Kafka đi kèm công cụ CLI; giao diện Web là của bên thứ ba hoặc thương mại. VMware Tanzu RabbitMQ bổ sung [Stream Browser](https://www.rabbitmq.com/blog/2026/04/23/rabbitmq-4.3-release#stream-browser) để xem nội dung stream theo offset hoặc timestamp từ UI.

**Windows.** [Tài liệu của Kafka viết](https://kafka.apache.org/43/operations/hardware-and-os/#os):

> Chúng tôi đã thấy vài vấn đề khi chạy trên Windows, và Windows hiện không phải nền tảng được hỗ trợ tốt.

> **Mẹo (tip)**
>
> RabbitMQ [hỗ trợ Windows](https://www.rabbitmq.com/docs/install-windows) như một nền tảng hạng nhất.

Một số tổ chức, thường trong tài chính, sản xuất, y tế và khu vực công, chạy hạ tầng tại chỗ theo chuẩn Windows Server như một chính sách. Ở nơi áp dụng chính sách đó, nó quyết định câu hỏi trước khi xét tới bất kỳ tiêu chí nào khác.

**Kubernetes.** RabbitMQ [chạy trên Kubernetes](https://www.youtube.com/watch?v=GxdyQSUEj5U) và có các [Kubernetes Operator](https://www.rabbitmq.com/kubernetes/operator/operator-overview) chính thức do đội ngũ RabbitMQ duy trì. Operator phổ biến nhất của Kafka, Strimzi, là một dự án CNCF xuất sắc, nhưng không thuộc Apache Kafka.

**Nơi triển khai.** Cả hai chạy trên máy vật lý, VM, container, tại chỗ và trên mọi đám mây lớn, và cả hai được nhiều nhà cung cấp đưa ra dưới dạng dịch vụ được quản lý.

<a id="runtime"></a>
### Runtime (The runtime)

Kafka được viết bằng Java và chạy trên Java Virtual Machine (JVM). RabbitMQ được viết bằng Erlang và chạy trên BEAM.

JVM là một trong những công trình kỹ thuật hệ thống vĩ đại: một trình biên dịch JIT tuyệt vời, nhiều thập kỷ tối ưu, công cụ profiling và gỡ lỗi đẳng cấp thế giới, một hệ sinh thái thư viện khổng lồ, và nguồn nhân lực lớn nhất trong mọi managed runtime. Với phần mềm server nói chung, nó là lựa chọn mặc định xuất sắc, và đội ngũ Kafka đã dùng nó rất điêu luyện.

Nhưng message broker không phải phần mềm server nói chung. Nó là **hạ tầng trọng yếu**: khi broker của bạn dừng, mọi ứng dụng phụ thuộc vào nó dừng theo. Với hạ tầng ở vị trí đó, tính chất quan trọng hơn mọi thứ khác là **nó luôn hoạt động**: dưới tải, khi hỏng một phần, khi client hành xử sai, liên tục nhiều năm. Và với điều đó, bạn không cần một runtime đa dụng xuất sắc. Bạn cần một runtime được xây riêng để luôn hoạt động.

BEAM chính xác là như vậy. Máy ảo [Erlang/OTP](https://www.erlang.org/), cũng là nền tảng của [Elixir](https://elixir-lang.org/), được xây ở Ericsson để chạy các tổng đài điện thoại không được phép dừng. Ngày nay nó cũng có trình biên dịch JIT rất hiệu quả, nhưng quan trọng hơn, nó cho RabbitMQ những tính chất cực kỳ quan trọng với một broker:

* **Cô lập lỗi.** Mỗi connection, session và queue là một [tiến trình Erlang](https://www.erlang.org/doc/system/ref_man_processes.html) nhẹ riêng với heap riêng, không chia sẻ memory và chỉ giao tiếp bằng truyền message. Đó là mô hình actor, có gốc rễ từ [communicating sequential processes (CSP)](https://en.wikipedia.org/wiki/Communicating_sequential_processes) của Hoare. Khi một tiến trình crash, supervisor của nó khởi động lại nó trong vài micro giây trong khi mọi thứ khác tiếp tục không bị xáo trộn. Một frame sai định dạng từ một client hành xử tệ là chuyện không đáng kể, không phải sự cố.
* **Khả năng mở rộng.** Tiến trình Erlang rẻ để tạo và hủy, nên một node chứa được [hàng triệu](https://www.rabbitmq.com/blog/2023/03/21/native-mqtt) tiến trình. Một tiến trình cho mỗi connection và mỗi queue không phải là thỏa hiệp thiết kế; đó là đơn vị tự nhiên.
* **Song song không cần khóa.** Cho node RabbitMQ thêm core CPU thì công việc trải ra trên chúng: tiến trình connection phân tích frame, tiến trình session định tuyến, tiến trình queue phân phối tới consumer, tiến trình writer serialize frame ra socket, tất cả song song, không có khóa ở mức ứng dụng.
* **Dọn rác nằm cục bộ.** Scheduler có tính chiếm quyền (pre-emptive), nên một queue bận không thể làm các queue khác chết đói. Quan trọng hơn, không có heap dùng chung nào để dọn: việc dọn rác chạy theo từng tiến trình trên heap nhỏ của riêng nó, và điều đó đúng với cả lần dọn minor lẫn major (fullsweep). Một lần GC major tạm dừng đúng tiến trình sở hữu nó, không phải cả broker. Vì vậy độ trễ ở phần đuôi của node không xấu đi đột ngột khi tổng memory tăng, và tinh chỉnh GC không phải điều kiện tiên quyết để lên production.

> **Mẹo (tip)**
>
> Khả năng chịu lỗi, mở rộng và song song là những tính chất RabbitMQ thừa hưởng từ runtime, không phải tính năng nó phải tự xây. Lựa chọn dùng Erlang và BEAM là có chủ ý. Nếu bắt đầu RabbitMQ từ đầu hôm nay, chúng tôi sẽ lại chọn nó.

[Tài liệu](https://kafka.apache.org/25/design/design/#persistence) của chính Kafka thừa nhận mặt còn lại của đánh đổi này. Đó chính là lý do Kafka giữ dữ liệu ngoài heap và trong page cache, với ghi chú rằng

> 1. Chi phí memory của đối tượng rất cao, thường làm kích thước dữ liệu lưu trữ tăng gấp đôi (hoặc tệ hơn).
> 2. Dọn rác của Java trở nên ngày càng rắc rối và chậm khi dữ liệu trong heap tăng.

Đó là một cách xử lý vòng hợp lý và được thực hiện tốt. Nó vẫn là cách xử lý vòng cho một vấn đề mà BEAM ngay từ đầu đã không có.

<a id="monitoring"></a>
### Giám sát (Monitoring)

RabbitMQ cung cấp [metric Prometheus một cách tự nhiên](../how-to-monitor-rabbitmq/01-prometheus.md). Broker trực tiếp phục vụ endpoint `/metrics`, và dự án duy trì một bộ [dashboard Grafana](../how-to-monitor-rabbitmq/01-prometheus.md#overview-grafana) đi kèm. Trỏ Prometheus tới các node của bạn là có khả năng quan sát mà không cần thêm phần mềm nào ở giữa.

Kafka báo cáo metric qua JMX. Đưa chúng vào Prometheus nghĩa là hoặc chạy một agent JMX exporter bên trong JVM của mỗi broker, hoặc bật JMX từ xa rồi scrape. Cách nào cũng có chi phí vận hành thật:

* **Thêm một bộ phận chuyển động trên mỗi broker**, có phiên bản và kiểu hỏng riêng, nằm trong chính tiến trình bạn đang cố giữ khỏe mạnh.
* **Một file ánh xạ phải bảo trì**: tên metric JMX không ánh xạ gọn gàng sang tên Prometheus, nên bạn giữ một bộ quy tắc viết lại bằng regex. Kafka 4.2 đổi tên metric để chuẩn hóa theo quy ước `kafka.COMPONENT`, nên các quy tắc đó, cùng mọi dashboard và cảnh báo xây trên chúng, phải được xem lại.
* **Bảo mật bạn phải tự thêm**: tài liệu của Kafka ghi rằng JMX từ xa và xác thực JMX mặc định đều bị tắt.

Cả hai cách đều kết thúc ở một dashboard Grafana. Chỉ Kafka cần một agent và một file ánh xạ ở giữa.

<a id="rabbitmq-advantages"></a>
## RabbitMQ làm được gì mà Kafka không làm được (What RabbitMQ does that Kafka does not)

* **Ngữ nghĩa queue được thiết kế là ngữ nghĩa queue**, không phải chế độ tiêu thụ trên log: [định tuyến dead-letter](../how-to-use-rabbitmq/03-queues/03-06-dlx.md) qua [exchange](../how-to-use-rabbitmq/01-publishing-messages/01-01-exchanges.md), [TTL theo từng message](../how-to-use-rabbitmq/03-queues/03-03-ttl.md), [32 mức ưu tiên nghiêm ngặt](../how-to-use-rabbitmq/03-queues/03-01-quorum-queues.md#priorities), [thử lại có trì hoãn](../how-to-use-rabbitmq/03-queues/03-01-quorum-queues.md#delayed-retry) có thể ghi đè cho từng message, hoãn message bằng token, trì hoãn giao do publisher đặt, trả về kèm annotation của consumer bằng [outcome modified](https://www.rabbitmq.com/blog/2024/10/11/modified-outcome), [độ ưu tiên của consumer](../how-to-use-rabbitmq/02-consuming-messages/02-03-consumer-priority.md), [single active consumer](../how-to-use-rabbitmq/02-consuming-messages/02-00-consumers.md#single-active-consumer), và lượng tồn đọng hội tụ về rỗng, trả lại dung lượng đĩa.
* **Mặc định nhân bản *và* [fsync](https://man7.org/linux/man-pages/man2/fsync.2.html)** trên [quorum queue](../how-to-use-rabbitmq/03-queues/03-01-quorum-queues.md), nên mất điện toàn site không làm mất message đã confirm.
* **Hàng nghìn queue độc lập** trên một cluster, hiệu quả, với chi phí fsync được chia đều.
* **Trạng thái giao theo từng message được nhân bản qua Raft**, nên những gì broker biết về mỗi message sống sót qua sự cố leader đúng như chính message.
* **Định tuyến phía broker** qua [exchange](../how-to-use-rabbitmq/01-publishing-messages/01-01-exchanges.md), [binding](../how-to-use-rabbitmq/01-publishing-messages/01-01-exchanges.md#what-are-bindings) và việc ghép [exchange với exchange](../how-to-use-rabbitmq/01-publishing-messages/01-06-e2e.md), thay đổi được lúc chạy mà không đụng tới producer.
* **Lọc phía broker**: [Bloom filter](../how-to-use-rabbitmq/04-streams/04-04-stream-filtering.md#stage-1-bloom-filter) và [biểu thức SQL](https://www.rabbitmq.com/blog/2025/09/23/sql-filter-expressions) trên stream, [JMS selector](https://www.rabbitmq.com/blog/2026/04/23/rabbitmq-4.3-release#jms-message-selectors) trên queue.
* **Năm giao thức trong một broker**: [AMQP 1.0](https://www.rabbitmq.com/blog/2024/08/05/native-amqp), [AMQP 0-9-1](https://github.com/rabbitmq/amqp-0.9.1-spec/blob/main/docs/amqp-0-9-1-reference.md), [MQTT](../how-to-use-rabbitmq/06-plugins/06-11-mqtt.md), [STOMP](../how-to-use-rabbitmq/06-plugins/06-09-stomp.md) và [stream protocol](../how-to-use-rabbitmq/04-streams/04-01-stream.md), với việc [chuyển đổi](../how-to-use-rabbitmq/07-protocols/07-03-conversions.md) phía broker được ghi tài liệu, cộng với truyền tải WebSocket cho ứng dụng trình duyệt.
* **Kết nối được qua load balancer**, thay vì đòi hỏi mọi node broker phải được mọi client truy cập riêng theo địa chỉ.
* **[Giao cục bộ từ bất kỳ replica nào của queue](https://www.rabbitmq.com/blog/2020/06/23/quorum-queues-local-delivery)**: consumer kết nối tới node RabbitMQ chứa một thành viên của quorum queue được chính thành viên đó phục vụ, leader hay follower, không cần cấu hình. Vì vậy consumer tận dụng được tính cục bộ kể cả khi cluster [trải qua nhiều availability zone hoặc trung tâm dữ liệu](../how-to-manage-rabbitmq/07-clustering/07-01-clustering.md#wan). Ngữ nghĩa queue của Kafka luôn đọc từ partition leader, dẫn tới lưu lượng tốn kém giữa các trung tâm dữ liệu.
* **[Virtual host](../how-to-manage-rabbitmq/02-configuration/02-03-vhosts.md)** làm ranh giới tenant, và [phân quyền theo topic](../how-to-manage-rabbitmq/03-authentication-and-authorization/03-00-access-control.md#topic-authorisation).
* **[Metric Prometheus tự nhiên](../how-to-monitor-rabbitmq/01-prometheus.md) và [management UI tích hợp sẵn](../how-to-use-rabbitmq/06-plugins/06-01-management.md)**, không phải cài agent nào.
* **[Hỗ trợ Windows hạng nhất](https://www.rabbitmq.com/docs/install-windows)**: nền tảng hạng nhất, không phải một lời rào đón trong tài liệu.
* **Một runtime được xây cho hệ thống luôn chạy**, nơi lỗi được giữ trong một tiến trình và dọn rác theo từng tiến trình thay vì trên một heap dùng chung.
* **MQTT ở quy mô lớn**: [hàng triệu connection thiết bị đồng thời](https://www.rabbitmq.com/blog/2023/03/21/native-mqtt) trên cùng cluster phục vụ các queue backend của bạn.
* **[JMS hạng nhất](https://www.rabbitmq.com/blog/2026/04/23/rabbitmq-4.3-release#jms-queue-type)** trong VMware Tanzu RabbitMQ, với [selector](https://www.rabbitmq.com/blog/2026/04/23/rabbitmq-4.3-release#jms-message-selectors) được broker đánh giá và [queue browser](https://www.rabbitmq.com/blog/2026/04/23/rabbitmq-4.3-release#queue-browser): con đường di chuyển khỏi các broker doanh nghiệp cũ.

<a id="kafka-advantages"></a>
## Kafka làm được gì mà RabbitMQ không làm được (What Kafka does that RabbitMQ does not)

Những điều này là thật, không nhỏ, và nếu bạn cần một trong số chúng thì bạn cần Kafka. Chúng tôi biết từng điều và vài điều nằm trong lộ trình dài hạn của chúng tôi; chúng tôi sẽ không gắn ngày tháng cho việc đó ở đây.

* **Tiered storage.** Kafka chuyển được các segment log cũ sang lưu trữ đối tượng ([KIP-405](https://cwiki.apache.org/confluence/spaces/KAFKA/pages/97554472/KIP-405+Kafka+Tiered+Storage)), tách thời hạn lưu giữ khỏi đĩa của broker. Một sắc thái nên biết: Apache Kafka cung cấp framework nhưng, theo [lời của chính nó](https://kafka.apache.org/43/operations/tiered-storage/#quick-start-example), *"không cung cấp bản triển khai RemoteStorageManager dùng ngay được"*; backend thực tế tới từ một nhà cung cấp hoặc dự án bên thứ ba. RabbitMQ stream bị giới hạn bởi đĩa cục bộ.
* **Log compaction.** Kafka giữ được giá trị cuối cùng của mỗi key vô thời hạn, biến topic thành một changelog bền vững mà bạn dựng lại trạng thái từ đó, xương sống của change data capture. RabbitMQ stream chỉ lưu giữ theo kích thước và tuổi.
* **Hệ sinh thái xử lý stream.** Apache Flink, Apache Spark, các tích hợp Iceberg, ksqlDB và rất nhiều connector coi Kafka là nguồn và đích mặc định. Bản thân Kafka Connect thuộc Apache Kafka, dù nhiều connector cấp production và Schema Registry là sản phẩm của nhà cung cấp chứ không phải thành phần Apache Kafka. RabbitMQ có một [connector Spark](https://www.rabbitmq.com/blog/2026/04/23/rabbitmq-4.3-release#apache-spark-connector) trong VMware Tanzu RabbitMQ, cùng [Shovel](../how-to-use-rabbitmq/06-plugins/06-06-shovel.md) và [Federation](../how-to-use-rabbitmq/06-plugins/06-02-federation.md) để chuyển dữ liệu giữa các broker; ngoài ra, các thành phần như [connector ứng dụng đóng gói sẵn của VMware Tanzu Data Flow](https://techdocs.broadcom.com/us/en/vmware-tanzu/data-solutions/tanzu-data-flow/2-1/tdf-tanzu/application-pre-packaged-applications.html#stream-applications), [VMware Tanzu Greenplum Streaming Server](https://techdocs.broadcom.com/us/en/vmware-tanzu/data-solutions/tanzu-greenplum-streaming-server/2-3/gp-streaming-server/overview.html) và [Spring Cloud Stream Schema Registry Server](https://docs.spring.io/spring-cloud-stream/docs/current/reference/html/spring-cloud-stream-schema-registry.html#_schema_registry_server) thuộc hệ sinh thái VMware Tanzu, dùng RabbitMQ làm động cơ event streaming.
* **Kafka Streams.** Một thư viện Java xử lý stream (join, window, phép tổng hợp, state store, exactly-once) chạy ngay trong ứng dụng Java của bạn mà không cần cluster riêng.

<a id="use-cases"></a>
## Broker nào tốt nhất cho trường hợp của tôi? (What's the best broker for my use case?)

Khi đã trình bày các cơ chế, đây là kết quả của chúng theo từng workload. Phần lớn người đọc tới trang này với một trường hợp sử dụng trong đầu, nên đây là câu trả lời ngắn, và mỗi mục đều truy về điều đã giải thích ở trên.

| Trường hợp sử dụng | Khuyến nghị | Vì sao |
| :-- | :-- | :-- |
| Hàng đợi tác vụ và job, worker chạy nền | **RabbitMQ** | Gán độc quyền từng message, [thử lại có khoảng chờ](../how-to-use-rabbitmq/03-queues/03-01-quorum-queues.md#delayed-retry), [dead-letter](../how-to-use-rabbitmq/03-queues/03-06-dlx.md), [độ ưu tiên](../how-to-use-rabbitmq/03-queues/03-01-quorum-queues.md#priorities). Kafka không có câu trả lời sẵn cho "thử lại riêng job này sau 90 giây". |
| Xử lý ưu tiên, SLA, hết hạn, giao theo lịch | **RabbitMQ** | [32 mức ưu tiên nghiêm ngặt](../how-to-use-rabbitmq/03-queues/03-01-quorum-queues.md#priorities), [TTL theo từng message](../how-to-use-rabbitmq/03-queues/03-03-ttl.md), giao trì hoãn, hoãn lại. Kafka không có thứ nào trong số này. |
| Request/reply giữa các dịch vụ (RPC) | **RabbitMQ** | [Direct reply-to](../how-to-use-rabbitmq/01-publishing-messages/01-02-direct-reply-to.md) hiệu quả, queue [exclusive](../how-to-use-rabbitmq/03-queues/03-00-queues.md#exclusive-queues), correlation theo từng message. Kafka cần các topic phản hồi và logic correlation bạn phải tự viết. |
| Thông báo sự kiện giữa các microservice | **RabbitMQ** | [Topic exchange](../how-to-use-rabbitmq/01-publishing-messages/01-01-exchanges.md#topic) định tuyến theo mẫu; một subscriber mới là một [binding](../how-to-use-rabbitmq/01-publishing-messages/01-01-exchanges.md#what-are-bindings). Trong Kafka, fan-out có chọn lọc nghĩa là topic mới hoặc lọc phía client. |
| Xử lý đơn hàng, thanh toán, bất cứ thứ gì không được mất | **RabbitMQ** | [Quorum queue](../how-to-use-rabbitmq/03-queues/03-01-quorum-queues.md) nhân bản *và* fsync trước khi confirm. Mặc định của Kafka chỉ là nhân bản. |
| Tiếp nhận dữ liệu IoT / đo từ xa của thiết bị | **RabbitMQ** | [MQTT tự nhiên](https://www.rabbitmq.com/blog/2023/03/21/native-mqtt) cho hàng triệu connection thiết bị, vào cùng cluster phục vụ backend của bạn. Kafka cần một MQTT broker riêng và một cầu nối. |
| Cô lập theo tenant / thiết bị / workflow | **RabbitMQ** | Hàng nghìn queue độc lập, rẻ. Mọi thứ tương đương trong Kafka đều tốn một partition. |
| Di chuyển khỏi các broker JMS cũ | **RabbitMQ** | [Hỗ trợ JMS](https://www.rabbitmq.com/blog/2026/04/23/rabbitmq-4.3-release#jms-queue-type), với [selector](https://www.rabbitmq.com/blog/2026/04/23/rabbitmq-4.3-release#jms-message-selectors) phía broker và [queue browser](https://www.rabbitmq.com/blog/2026/04/23/rabbitmq-4.3-release#queue-browser) trong VMware Tanzu RabbitMQ. |
| Triển khai trên Windows Server | **RabbitMQ** | [Nền tảng hạng nhất](https://www.rabbitmq.com/docs/install-windows) trên các phiên bản desktop và server. Tài liệu của chính Kafka nói [Windows "hiện không phải nền tảng được hỗ trợ tốt"](https://kafka.apache.org/43/operations/hardware-and-os/#os). |
| Streaming với hàng chục nghìn chủ thể logic (loại sự kiện, khách hàng, SKU) | **RabbitMQ** | [Bloom filter phía broker](../how-to-use-rabbitmq/04-streams/04-04-stream-filtering.md#stage-1-bloom-filter) cho phép một stream phục vụ nhiều đăng ký hẹp. Một topic Kafka riêng cho mỗi chủ thể logic không mở rộng tốt, và lọc phía client lãng phí băng thông mạng vì đọc mọi thứ để giữ lại rất ít. |
| Event streaming có phát lại và nhiều reader độc lập | **Cả hai** | [Stream](../how-to-use-rabbitmq/04-streams/04-00-streams.md) và topic Kafka làm cùng việc với cùng kỹ thuật. |
| Pipeline đọc-xử lý-ghi exactly-once | **Cả hai** | Transactional producer của Kafka commit kết quả và offset của consumer cùng nhau. RabbitMQ stream [đạt cùng kết quả](../how-to-use-rabbitmq/04-streams/04-05-stream-effectively-once-processing.md). Không bên nào bao quát tác dụng phụ trên hệ thống bên ngoài. |
| Theo dõi hoạt động trên website, dòng metric lớn, tổng hợp log | **Cả hai** | Cả hai xử lý hàng triệu message mỗi giây. Hãy chọn theo hệ sinh thái và vận hành, không theo throughput. |
| Xử lý stream có trạng thái: join, window, phép tổng hợp | **Cả hai** | RabbitMQ có một [connector Apache Spark](https://www.rabbitmq.com/blog/2026/04/23/rabbitmq-4.3-release#apache-spark-connector). Tuy nhiên Kafka có hệ sinh thái tích hợp rộng hơn, gồm Flink và Kafka Streams. |
| Lưu giữ rẻ nhiều tháng hoặc nhiều năm lịch sử | **Kafka** | Tiered storage sang lưu trữ đối tượng. RabbitMQ stream bị giới hạn bởi đĩa cục bộ. |
| Event sourcing với changelog theo key để dựng lại trạng thái | **Kafka** | Log compaction. RabbitMQ stream chỉ lưu giữ theo kích thước và tuổi. |

Nếu mọi mục bạn đánh dấu nằm ở cột *RabbitMQ* hoặc *Cả hai*, bạn không cần Kafka, và vẫn chạy nó nghĩa là có thêm một hệ thống phân tán thứ hai phải bố trí người, bảo mật và nâng cấp mà không được gì.

<a id="myths"></a>
## Phá bỏ hiểu lầm: vài nhận định cũ nên cho nghỉ hưu (Mythbusters: A few old claims worth retiring)

<a id="claim-streaming-queueing"></a>
#### "Dùng Kafka cho streaming và RabbitMQ cho hàng đợi." ("Use Kafka for streaming and RabbitMQ for queueing.")

Đúng vào năm 2019. Từ khi có stream trong RabbitMQ 3.9 và share group trong Kafka 4.2, cả hai hệ thống làm được cả hai việc. Điều còn lại là [broker biết bao nhiêu về mỗi message](#where-they-differ), và ở đó RabbitMQ vượt xa.

<a id="claim-throughput"></a>
#### "RabbitMQ không xử lý được throughput cao." ("RabbitMQ can't handle high throughput.")

Một stream duy nhất cho throughput [vài triệu message mỗi giây](#performance). Lời truyền miệng này hình thành từ lâu trước khi có stream và từ đó tới nay đã không còn đúng.

<a id="claim-replay"></a>
#### "RabbitMQ xóa message ngay khi được tiêu thụ, nên không phát lại được." ("RabbitMQ deletes messages as soon as they are consumed, so you cannot replay them.")

Đúng với queue, sai với stream. [Stream](../how-to-use-rabbitmq/04-streams/04-00-streams.md) của RabbitMQ là log chỉ ghi nối thêm, lưu giữ message theo giới hạn kích thước hoặc thời gian, cho phép consumer tua lại và phát lại lịch sử đúng như với topic Kafka.

<a id="claim-ram"></a>
#### "RabbitMQ cần rất nhiều RAM vì nó giữ message trong memory." ("RabbitMQ needs a lot of RAM because it keeps messages in memory.")

Không đúng với RabbitMQ hiện đại. Cả [classic queue](../how-to-use-rabbitmq/03-queues/03-02-classic-queues.md) lẫn [quorum queue](../how-to-use-rabbitmq/03-queues/03-01-quorum-queues.md#resource-use) đều không giữ body của message trong memory, còn stream dựa vào page cache đúng như Kafka. Bài blog sau giải thích chi tiết: [How Are The Messages Stored? Not in Memory!](https://www.rabbitmq.com/blog/2025/01/17/how-are-the-messages-stored).

<a id="claim-queues-for-kafka"></a>
#### "Có Queues for Kafka thì không cần RabbitMQ nữa." ("Queues for Kafka means you don't need RabbitMQ any more.")

Share group bổ sung việc tiêu thụ hợp tác, acknowledge theo từng message và đếm bền vững số lần giao lên trên log: thực sự hữu ích, và đủ cho một số work queue. Điều chúng không bổ sung là [bộ công cụ theo từng message](#per-message-toolkit): TTL theo từng message, độ ưu tiên, trì hoãn giao, thử lại có trì hoãn, hoãn lại, đường đi khi thất bại định tuyến được, định tuyến và lọc phía broker, message interceptor tùy chỉnh, sửa header của message, hay thu hồi đĩa khi công việc đã xong; và chúng vẫn không tránh được hoàn toàn nghẽn đầu hàng. Điều cốt yếu là Kafka có bảo đảm về [độ bền vững](#durability) yếu hơn. Nếu không điều nào trong số đó quan trọng với workload của bạn, ngữ nghĩa queue của Kafka sẽ phục vụ bạn tốt. Nếu có, khoảng cách không hề nhỏ.

<a id="claim-exactly-once"></a>
#### "Chỉ Kafka làm được xử lý exactly-once." ("Only Kafka can do exactly-once processing.")

Cả hai hệ thống đều khiến được một vòng lặp đọc-xử lý-ghi tạo ra mỗi kết quả phía sau đúng một lần, và không bên nào làm điều đó bằng cách chỉ chạy bước xử lý một lần. Kafka commit kết quả và offset của consumer trong một transaction của producer; RabbitMQ stream biến điểm tiếp tục thành *một phần* của kết quả, dùng offset nguồn làm [publishing ID](../how-to-use-rabbitmq/04-streams/04-00-streams.md#publishing-id) để việc khử trùng lặp bỏ đi kết quả được phát lại. Thiết kế khác nhau, cùng bảo đảm, thứ mà RabbitMQ gọi là [effectively-once](../how-to-use-rabbitmq/04-streams/04-05-stream-effectively-once-processing.md), cái tên trung thực hơn.

<a id="claim-erlang"></a>
#### "Erlang là gánh nặng, khó xử lý sự cố." ("Erlang is a liability — it's hard to troubleshoot.")

Ngôn ngữ dùng để viết broker không phải thứ người dùng tương tác. Ứng dụng dùng [client library](https://www.rabbitmq.com/client-libraries/devtools) bằng Java, .NET, Python, Go và nhiều ngôn ngữ khác; người vận hành dùng [management UI](../how-to-use-rabbitmq/06-plugins/06-01-management.md), [công cụ CLI](../how-to-manage-rabbitmq/01-cli/01-00-cli.md) và [metric Prometheus](../how-to-monitor-rabbitmq/01-prometheus.md). Chẩn đoán vấn đề production nghĩa là đọc log, metric và trạng thái queue, không phải mã nguồn của broker. Chuyên môn Erlang là việc của chúng tôi, không phải của bạn, và [Erlang runtime là một trong những lợi thế lớn nhất của RabbitMQ](#runtime).

<a id="claim-replication"></a>
#### "Tính năng nhân bản của RabbitMQ là gắn thêm vào." ("RabbitMQ's replication is bolted on.")

[Tài liệu thiết kế](https://kafka.apache.org/43/design/design/#replication) của Kafka viết:

> Các hệ thống nhắn tin khác có một số tính năng liên quan tới nhân bản, nhưng theo ý kiến (hoàn toàn thiên vị) của chúng tôi, đây có vẻ là thứ gắn thêm vào, không được dùng nhiều và có nhược điểm lớn: replica không hoạt động, throughput bị ảnh hưởng nặng, cần cấu hình thủ công rắc rối, v.v.

Đó là mô tả công bằng về [classic mirrored queue](https://www.rabbitmq.com/docs/3.13/ha) cũ của RabbitMQ, và vì vậy chúng tôi đã gỡ hẳn chúng trong RabbitMQ 4.0. Quorum queue, sẵn sàng cho production từ 2019, là cấu trúc dữ liệu [dựa trên Raft](#raft-per-message), [hoạt động](https://www.rabbitmq.com/blog/2020/06/23/quorum-queues-local-delivery), nhân bản mặc định, và các bài kiểm thử [Jepsen](https://jepsen.io/) chạy liên tục trên quorum queue. Quorum queue cung cấp cả ba: khả năng mở rộng (hàng nghìn queue), bảo đảm bền vững mạnh (nhân bản và fsync) và throughput cao, điều Kafka không làm được, [do thiết kế](#fsync-cost).

<a id="conclusion"></a>
## Kết luận (Conclusion)

Apache Kafka là một nền tảng event streaming được thiết kế tốt, và có những việc nó làm tốt hơn mọi giải pháp nhắn tin khác trên thị trường. Nếu bạn cần log compaction, tiered storage hoặc thư viện Java Kafka Streams, hãy dùng Kafka.

Với mọi thứ khác, đánh giá trung thực của chúng tôi là **RabbitMQ là lựa chọn mặc định tốt hơn**, và ngày càng như vậy.

Nó làm được cả hai nửa công việc. Stream của nó [sánh ngang thiết kế log của Kafka](#where-they-agree) theo từng kỹ thuật (chunk, đọc zero-copy, page cache, publish thẳng tới leader, khử trùng lặp) ở mức vài triệu message mỗi giây, và đã là công nghệ production từ 2021. Queue của nó làm được những điều Kafka không làm được: nhân bản trạng thái giao theo từng message qua Raft, định tuyến message qua exchange, TTL và độ ưu tiên theo từng message, giữ message tới thời điểm giao đã chọn, thử lại một message sau 3 phút mà không tạm dừng các message khác, cất một message tới khi một điều kiện bên ngoài xảy ra, và trả lại dung lượng đĩa khi công việc đã xong.

RabbitMQ [bền vững hơn](#durability) ở nơi độ bền vững có ý nghĩa: quorum queue nhân bản *và* fsync trước khi confirm, nên mất điện trung tâm dữ liệu không âm thầm phá hủy những message mà publisher của bạn đã được báo là an toàn.

RabbitMQ [dễ vận hành hơn](#operations). Metric Prometheus và management UI có sẵn, thay vì một agent JMX trên mỗi broker và một console của bên thứ ba. Virtual host thật thay vì quy ước đặt tên. [Năm giao thức thay vì một](#protocols), nên thiết bị IoT, trình duyệt và ứng dụng JMS kết nối tới broker bạn đang chạy thay vì tới ba thành phần nữa. Hỗ trợ Windows hạng nhất, điều mà với nhiều doanh nghiệp không phải sở thích mà là yêu cầu.

Và RabbitMQ chạy trên một [máy ảo](#runtime) được xây cho các hệ thống không được phép dừng.

Khuyến nghị của chúng tôi: **hãy bắt đầu với RabbitMQ, và thêm Kafka khi bạn gặp điều chỉ Kafka làm được**. Suy cho cùng, vận hành một giải pháp rẻ hơn hai giải pháp khác nhau.

<a id="learn-more-streams"></a>
## Tìm hiểu thêm về RabbitMQ Streams (Learn more about RabbitMQ Streams)

* [Tài liệu](../how-to-use-rabbitmq/04-streams/04-00-streams.md) RabbitMQ Streams
* [Các bài blog](https://www.rabbitmq.com/blog/tags/streams) về RabbitMQ Streams
* [Streams: past, present, and future](https://www.youtube.com/watch?v=i3zB5VDMMV8&list=PLvL2NEhYV4ZsALsESTtvpUSSnB-ut0SRJ&index=5), RabbitMQ Summit 2023
* [RabbitMQ Streams — extreme performance with unrivalled flexibility](https://www.youtube.com/watch?v=gbf1_aqVKL0), VMware Tanzu Webinar 2023
* [Spring for RabbitMQ Super Streams and SQL filters](https://www.youtube.com/watch?v=lbhGFw1GKQ0), Spring I/O 2026
* [RabbitMQ vs Kafka: How to Choose an Event-Streaming Broker](https://blogs.vmware.com/tanzu/rabbitmq-event-streaming-broker/)

> **Thông tin (info)**
>
> Bạn thấy điều gì trên trang này đã lỗi thời hoặc không công bằng với Kafka? Kafka thay đổi nhanh và chúng tôi cũng vậy. Hãy [mở một cuộc thảo luận](https://github.com/rabbitmq/rabbitmq-website/discussions); chúng tôi thà sửa nó còn hơn bảo vệ nó.

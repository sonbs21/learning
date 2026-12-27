# Lọc message trong stream (Stream Filtering)

> Nguồn: <https://www.rabbitmq.com/docs/stream-filtering>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

RabbitMQ có thể giao cùng các message trong một stream cho nhiều consumer. Vì một số consumer chỉ cần một phần message nhất định, RabbitMQ có các tính năng lọc, cho phép consumer chỉ nhận những message mình quan tâm.

<a id="on-disk-stream-layout"></a>
## Cách bố trí stream trên đĩa (On Disk Stream Layout)

Khi message được thêm vào stream, RabbitMQ gán cho mỗi message một offset tăng dần đơn điệu.

Stream được bố trí trên đĩa như sau:

![Bố trí trên đĩa của stream: segment, chunk và message](https://raw.githubusercontent.com/rabbitmq/rabbitmq-website/main/static/img/stream-segments-chunks-messages.svg)

Một stream gồm nhiều file segment. Mỗi file segment có một file index. File index chứa ánh xạ từ offset và timestamp tới vị trí trong file segment. Khi ứng dụng client cung cấp một offset của stream, file index giúp RabbitMQ nhanh chóng tìm được message tương ứng trong file segment.

Mỗi file segment gồm nhiều chunk và mỗi chunk gồm nhiều message. Số message trong một chunk tùy vào tốc độ đi vào, tức message được publish vào stream nhanh tới đâu. Nếu tốc độ cao, mỗi chunk có nhiều message. Nếu tốc độ thấp, có thể mỗi chunk chỉ chứa một message.

## Tổng quan các giai đoạn lọc (Filter Stages Overview)

Message trong stream có thể được lọc ở ba giai đoạn riêng biệt, được tô màu xanh lá bên dưới. Mỗi giai đoạn lọc đều là tùy chọn. Nếu không cấu hình bộ lọc nào, client tiêu thụ mọi message của stream mà nó gắn vào.

```mermaid
graph TB
    subgraph "RabbitMQ Server"
        Disk[(RabbitMQ Stream<br/>On Disk)]
        BloomFilter{{"🔍 Stage 1<br/>Bloom Filter<br/>Does Chunk Match?"}}
        StreamProtocol["RabbitMQ Stream Protocol<br/>sends chunk"]
        AMQP1[AMQP 1.0]
        AMQPOther[AMQP 0.9.1 / STOMP]
        Memory["RabbitMQ parses<br/>all messages in chunk"]
        AMQPFilter{{"🔍 Stage 2<br/>AMQP Filter Expressions<br/>(Property or SQL)<br/>Does Message Match?"}}
        Skip[Chunk Skipped]
        Discard[Message Skipped]
    end

    Network(("📡 Network<br/>Transmission"))

    subgraph "Client"
        ClientFilter{{"🔍 Stage 3<br/>Client-side Filtering<br/>Does Message Match?"}}
        ProcessedMessages[Client App<br/>processes message]
        MessageSkipped[Message Skipped]
    end

    Disk --> BloomFilter
    BloomFilter -->|Yes| StreamProtocol
    BloomFilter -->|Yes| Memory
    BloomFilter -->|No| Skip
    StreamProtocol --> Network
    Memory --> AMQP1
    Memory --> AMQPOther
    AMQP1 --> AMQPFilter
    AMQPOther --> Network
    AMQPFilter -->|Yes| Network
    AMQPFilter -->|No| Discard
    Network --> ClientFilter
    ClientFilter -->|Yes| ProcessedMessages
    ClientFilter -->|No| MessageSkipped

    classDef filterStage fill:#e1f5e1,stroke:#4caf50,stroke-width:3px
    classDef protocol fill:#fff3e0,stroke:#ff9800,stroke-width:2px
    classDef skip fill:#ffebee,stroke:#f44336,stroke-width:2px

    class BloomFilter,AMQPFilter,ClientFilter filterStage
    class Disk,StreamProtocol,AMQP1,AMQPOther,Memory,Network,ProcessedMessages protocol
    class Skip,Discard,MessageSkipped skip
```

<a id="stage-1-bloom-filter"></a>
## Giai đoạn 1: Bloom filter (Stage 1: Bloom Filter)

[Bloom filter](https://en.wikipedia.org/wiki/Bloom_filter) là cấu trúc dữ liệu xác suất tiết kiệm không gian, dùng để kiểm tra một phần tử có thuộc một tập hợp hay không. Có thể có dương tính giả (false positive), nhưng không thể có âm tính giả (false negative).

Việc lọc bằng Bloom filter diễn ra như sau: publisher có thể gán cho mỗi message một giá trị lọc (chuỗi), không bắt buộc. Trước khi ghi một chunk message xuống đĩa, RabbitMQ gom mọi giá trị lọc này vào một cấu trúc Bloom filter và lưu nó trong header của chunk.

Consumer có thể cung cấp một hoặc nhiều giá trị lọc khi gắn vào stream, không bắt buộc. Khi đọc header của chunk (gồm cả Bloom filter) từ đĩa, RabbitMQ đánh giá hiệu quả xem có giá trị lọc **nào** của consumer khớp với message nào trong chunk không. Nếu có ít nhất một kết quả khớp, RabbitMQ đọc mọi message trong chunk đó từ đĩa.

> **Mẹo (tip)**
>
> **Bloom filter rất hiệu quả.**
>
> Khi Bloom filter cho kết quả false, RabbitMQ bỏ qua cả chunk: không đọc message từ đĩa, không phân tích chúng vào bộ nhớ, cũng không gửi cho client. Điều này tiết kiệm tài nguyên trên toàn hệ thống: CPU, bộ nhớ và I/O đĩa của server; băng thông mạng; CPU và bộ nhớ của client.

Bloom filter là cách lọc hiệu quả nhất. Tuy nhiên, vì nó hoạt động ở cấp chunk (chứ không phải cấp message) và có thể có dương tính giả, nó thường được dùng cùng [Giai đoạn 2: AMQP Filter Expression](#stage-2-amqp-filter-expressions) hoặc [Giai đoạn 3: lọc phía client](#stage-3-client-side-filtering).

Mặc định, khi consumer đặt Bloom filter, RabbitMQ không giao những message không có giá trị lọc. Để thay đổi hành vi này và nhận cả message không có giá trị lọc, đặt bộ lọc AMQP 1.0 `rabbitmq:stream-match-unfiltered` hoặc đối số consumer AMQP 0.9.1 `x-stream-match-unfiltered` là `true`.

Như đã mô tả trong [Khai báo stream](./04-00-streams.md#declaring), có thể cấu hình đối số `x-stream-filter-size-bytes` để đặt kích thước Bloom filter. Mặc định 16 byte là đủ cho hầu hết trường hợp. Giá trị cao hơn có thể giảm tỉ lệ dương tính giả của Bloom filter, nhưng tốn thêm dung lượng lưu trữ. Tăng kích thước Bloom filter có thể hợp lý nếu khối lượng công việc của bạn cần nhiều giá trị lọc khác nhau (cardinality cao), ví dụ giá trị lọc là ID khách hàng và mỗi message có một ID khách hàng khác nhau.

Có thể dùng Bloom filter với AMQP 1.0, AMQP 0.9.1, giao thức RabbitMQ Stream và STOMP.

Để có mô tả chi tiết về Bloom filter và giao thức RabbitMQ Stream, đọc các bài blog sau:
1. [Stream Filtering](https://www.rabbitmq.com/blog/2023/10/16/stream-filtering)
2. [Stream Filtering Internals](https://www.rabbitmq.com/blog/2023/10/24/stream-filtering-internals)

<a id="example-bloom-amqp-10"></a>
#### Ví dụ: Bloom filter với AMQP 1.0 (Example: Bloom Filter AMQP 1.0)

Để tính năng lọc bằng Bloom filter hoạt động, message phải được publish kèm giá trị Bloom filter, chỉ định bằng message annotation `x-stream-filter-value`:

**Java**

```java
Message message = publisher.message(body)
    .annotation("x-stream-filter-value", "invoices"); // set Bloom filter value
publisher.publish(message, context -> {
    // confirm callback
});
```

**C#**

```csharp
var message = new AmqpMessage(body);
message.Annotation("x-stream-filter-value", "invoices"); // set Bloom filter value
PublishResult pr = await publisher.PublishAsync(message);
```

**Python**

```python
publisher.publish(
    Message(
        Converter.string_to_bytes(body="myBody"),
        annotations={"x-stream-filter-value": "invoices"}, # set Bloom filter value
    )
```

**Go**

```go
message := amqp.NewMessage(body)
message.Annotations = amqp.Annotations{
    "x-stream-filter-value": "invoices", // set Bloom filter value
}
publishResult, err := publisher.Publish(context.Background(), message)
```

**Erlang**

```erlang
Msg = amqp10_msg:set_message_annotations(
        %% set Bloom filter value
        #{<<"x-stream-filter-value">> => <<"invoices>>},
        amqp10_msg:set_application_properties(
          #{<<"category">> => <<"invoices">>},
          amqp10_msg:new(<<"my-tag">>, <<"my-payload">>))),
amqp10_client:send_msg(Sender, Msg),
```

**JavaScript**

```javascript
const message = createAmqpMessage({
        body: "Hello World!",
        annotations: { "x-stream-filter-value": "invoices" }, // set Bloom filter value
      })
await publisher.publish(message)
```

Bên nhận phải dùng bộ lọc có descriptor `rabbitmq:stream-filter`. Bộ lọc này nhận một chuỗi hoặc một danh sách chuỗi. Nếu là danh sách chuỗi, chúng được nối logic bằng toán tử `OR`, tức chỉ cần một hoặc vài chuỗi khớp là đủ.

Hầu hết ví dụ theo ngôn ngữ dưới đây kết hợp Bloom filter (Giai đoạn 1) với lọc phía client (Giai đoạn 3). Ví dụ Erlang cho thấy cách kết hợp Bloom filter (Giai đoạn 1) với AMQP Filter Expression (Giai đoạn 2), nên không cần lọc phía client (Giai đoạn 3).

**Java**

```java
Consumer consumer = connection.consumerBuilder()
    .queue("some-stream")
    .stream()
         // This Bloom filter will be evaluated server-side per chunk (Stage 1).
        .filterValues("invoices", "orders")
        .filterMatchUnfiltered(true)
    .builder()
    .messageHandler((ctx, msg) -> {
        String filterValue = (String) msg.annotation("x-stream-filter-value");
        // This filter will be evaluted client-side per message (Stage 3).
        if ("invoices".equals(filterValue) || "orders".equals(filterValue)) {
            // message processing
        }
        ctx.accept();
    })
    .build();
```

**C#**

```csharp
IConsumer consumer = await connection.ConsumerBuilder()
    .Queue("some-stream")
    .Stream()
    // This Bloom filter will be evaluated server-side per chunk (Stage 1).
    .FilterValues(["invoices", "orders"])
    .FilterMatchUnfiltered(true)
    .Builder()
    .MessageHandler(async (context, message) => {
        string filterValue = (string)message.Annotation("x-stream-filter-value");
        // This filter will be evaluted client-side per message (Stage 3).
        if (filterValue.Equals("invoices")|| filterValue.Equals("orders"))
        {
            // message processing
        }
        context.Accept();
    }
).BuildAndStartAsync();
```

**Python**

```python
class MyMessageHandler(AMQPMessagingHandler):

    def __init__(self):
        super().__init__()

    def on_message(self, event: Event):
        filterValue = event.message.annotations["x-stream-filter-value"]
        ### This filter will be evaluted client-side per message (Stage 3).
        if filterValue == "invoices" or filterValue == "orders":
            ### message processing

        self.delivery_context.accept(event)

stream_address = AddressHelper.queue_address("some-stream")
consumer = connection.consumer(
    stream_address,
    message_handler=MyMessageHandler(),
    ### This Bloom filter will be evaluated server-side per chunk (Stage 1).
    stream_filter_options=StreamOptions(stream_filters=["invoices", "orders"], match_unfiltered=True),
)
```

**Go**

```Go
consumer, err := connection.NewConsumer(context.Background(), qName, &
        StreamConsumerOptions{
            Offset:           &OffsetFirst{},
            // This Bloom filter will be evaluated server-side per chunk (Stage 1).
            Filters:          []string{"invoices", "orders"},
        })

deliveryContext, err := consumer.Receive(context.Background())
var filterValue string
filterValue = deliveryContext.Message().Annotations["x-stream-filter-value"].(string)
// This filter will be evaluted client-side per message (Stage 3).
if filterValue == "orders" || filterValue == "invoices"  {
    // process message ...
}
err = deliveryContext.Accept(context.Background())
```

**Erlang**

```erlang
Address = rabbitmq_amqp_address:queue(<<"some-stream">>),
Filter = #{%% This Bloom filter will be evaluated server-side per chunk (Stage 1).
           <<"my Bloom filter">> =>
           #filter{descriptor = <<"rabbitmq:stream-filter">>,
                   value = {utf8, <<"invoices">>}},

           %% This filter will be evaluted server-side per message (Stage 2).
           <<"my AMQP Property filter">> =>
           #filter{descriptor = <<"amqp:application-properties-filter">>,
                   value = {map, [{{utf8, <<"category">>},
                                   {utf8, <<"invoices">>}}]}}},
{ok, Receiver} = amqp10_client:attach_receiver_link(
                   Session, <<"my receiver">>, Address,
                   unsettled, none, Filter),
receive {amqp10_event, {link, Receiver, attached}} -> ok
after 5000 -> exit(missing_attached)
end,

%% No need for client-side filtering (Stage 3) because the server will
%% deliver only messages with category=invoices
ok = amqp10_client:flow_link_credit(Receiver, 100, 50),
receive {amqp10_msg, Receiver, Message} ->
            %% Process message...
            ok = amqp10_client:accept_msg(Receiver, Message)
after 5000 -> exit(missing_msg)
end,
```

**JavaScript**

```javascript
const consumer = await connection.createConsumer({
      stream: {
        name: "some-stream",
        offset: Offset.first(),
        matchUnfiltered: true,
        filterValues: ["invoices", "orders"], // This Bloom filter will be evaluated server-side per chunk (Stage 1).
      },
      messageHandler: (context, message) => {
        // This filter will be evaluated client-side per message (Stage 3).
        if (
          message.message_annotations &&
          ["invoices", "orders"].includes(message.message_annotations["x-stream-filter-value"])
        ) {
          // message processing
        }
        context.accept()
      },
    })
consumer.start()
```

<a id="example-bloom-amqp-091"></a>
#### Ví dụ: Bloom filter với AMQP 0.9.1 (Example: Bloom Filter AMQP 0.9.1)

Để tính năng lọc bằng Bloom filter hoạt động, message phải được publish kèm giá trị Bloom filter, chỉ định bằng header `x-stream-filter-value`:

**Java**

```java
channel.basicPublish(
  "", // default exchange
  "invoices",
  new AMQP.BasicProperties.Builder()
    .headers(Collections.singletonMap(
      // set Bloom filter value
      "x-stream-filter-value", "emea"
    ))
    .build(),
  body
);
```

Consumer phải dùng đối số `x-stream-filter` nếu chỉ muốn nhận message ứng với (các) giá trị lọc đã cho. Đối số này nhận một chuỗi hoặc một mảng chuỗi. Nếu là mảng chuỗi, chúng được nối logic bằng toán tử `OR`, tức chỉ cần một hoặc vài chuỗi khớp là đủ.

**Java**

```java
// Consumer prefetch must be specified when consuming from a stream.
channel.basicQos(100);

channel.basicConsume(
  "invoices",
  false,
  // This Bloom filter will be evaluated server-side per chunk (Stage 1).
  Collections.singletonMap("x-stream-filter", "emea"),
  (consumerTag, message) -> {
    Map<String, Object> headers = message.getProperties().getHeaders();
    // This filter will be evaluted client-side per message (Stage 3).
    if ("emea".equals(headers.get("x-stream-filter-value"))) {
      // message processing ...
    }
    // Ack is required to receive more messages from the stream.
    channel.basicAck(message.getEnvelope().getDeliveryTag(), false);
  },
  consumerTag -> { });
```

Như đoạn mã trên cho thấy, cũng cần có logic lọc phía client, vì Bloom filter phía server có thể có dương tính giả và chỉ được thực hiện ở cấp cả chunk.

<a id="example-bloom-stream"></a>
#### Ví dụ: Bloom filter với giao thức Stream (Example: Bloom Filter Stream Protocol)

**Java**

```java
Producer producer = environment.producerBuilder()
  .stream("invoices")
  // The Java library will set the Bloom filter value by extracting
  // the value from key "region" in the message's application properties.
  .filterValue(msg -> msg.getApplicationProperties().get("region").toString())  
  .build();
```

**Java**

```java
Consumer consumer = environment.consumerBuilder()
  .stream("invoices")
  .filter()
    // This Bloom filter will be evaluated server-side per chunk (Stage 1).
    .values("emea")  
    // This filter will be evaluted client-side per message (Stage 3).
    .postFilter(msg -> "emea".equals(msg.getApplicationProperties().get("region")))  
  .builder()
  .messageHandler((ctx, msg) -> {
    // message processing ...
  })
  .build();
```

<a id="stage-2-amqp-filter-expressions"></a>
## Giai đoạn 2: AMQP Filter Expression (Stage 2: AMQP Filter Expressions)

AMQP filter expression là các mệnh đề logic mà consumer cung cấp khi gắn vào stream. Node RabbitMQ đánh giá các biểu thức này trên metadata của message. Nếu message khớp, RabbitMQ giao message cho client.

Cú pháp bộ lọc được định nghĩa trong đặc tả mở rộng của AMQP 1.0 là [AMQP Filter Expressions Version 1.0 Committee Specification Draft 01](https://docs.oasis-open.org/amqp/filtex/v1.0/csd01/filtex-v1.0-csd01.html). RabbitMQ hỗ trợ một phần đặc tả này, như mô tả bên dưới.

AMQP filter expression gồm hai loại: [**Property** Filter Expression](https://docs.oasis-open.org/amqp/filtex/v1.0/csd01/filtex-v1.0-csd01.html#_Toc67929259) hoặc [**SQL** Filter Expression](https://docs.oasis-open.org/amqp/filtex/v1.0/csd01/filtex-v1.0-csd01.html#_Toc67929276).

> **Lưu ý (note)**
>
> Property Filter Expression và SQL Filter Expression loại trừ lẫn nhau. Consumer có thể định nghĩa Property Filter hoặc SQL Filter, nhưng không được cả hai.

AMQP filter expression cho phép nhiều client cùng lúc tiêu thụ những phần message cụ thể từ cùng một stream mà vẫn giữ thứ tự message.

<a id="property-filter-expressions"></a>
### Property Filter Expression (Property Filter Expressions)

Property filter expression cho phép RabbitMQ so khớp metadata của mỗi message với các mẫu tham chiếu mà consumer cung cấp khi gắn vào stream.

RabbitMQ hiện thực:
* [§ 4.2.4 properties filter](https://docs.oasis-open.org/amqp/filtex/v1.0/csd01/filtex-v1.0-csd01.html#_Toc67929270): áp dụng cho section properties bất biến của message.
* [§ 4.2.5 application-properties filter](https://docs.oasis-open.org/amqp/filtex/v1.0/csd01/filtex-v1.0-csd01.html#_Toc67929271): áp dụng cho section application-properties bất biến của message.

Như mô tả trong đặc tả, có hỗ trợ so khớp tiền tố và hậu tố bằng các bổ từ `&p:<prefix>` và `&s:<suffix>`.

#### Ví dụ: Property Filter Expression (Example: Property Filter Expressions)

Ví dụ sau khiến RabbitMQ chỉ giao những message thỏa **tất cả** điều kiện sau:
* trường `user-id` là `John`
* trường `subject` bắt đầu bằng tiền tố `Order`
* khóa application property `region` là `emea`

**Java**

```java
Consumer consumer = connection.consumerBuilder()
    .stream().filter()
        .userId("John".getBytes(UTF_8))
        .subject("&p:Order")
        .property("region", "emea")
    .stream().builder()
    .queue("my-queue")
    .messageHandler((ctx, msg ) -> {
        // message processing
    })
    .build();
```

**C#**

```csharp
IConsumer consumer = await connection.ConsumerBuilder().Queue("my-queue").
    MessageHandler((context, message) =>
        {
            // process the messages
        }
    ).Stream().Offset(StreamOffsetSpecification.First).Filter()
    .UserId("John"u8.ToArray())
    .Subject("&p:Order")
    .Property("region", "emea")
    .Stream().Builder()
    .BuildAndStartAsync();
```

**Go**

```go
    var subjectPrt = "&p:Order"
    consumer, err := amqpConnection.NewConsumer(context.Background(), "my-queue",
    &rmq.StreamConsumerOptions{
        Offset: &rmq.OffsetFirst{},
        StreamFilterOptions: &rmq.StreamFilterOptions{
            Properties: &amqp.MessageProperties{Subject: &subjectPrt, UserID: []byte("John")},
            ApplicationProperties: map[string]interface{}{"region": "emea"},
            },
    })
```

**Python**

```python
   consumer = connection.consumer(
        "my-queue",
        message_handler=MyMessageHandler(),
        consumer_options=StreamConsumerOptions(
            offset_specification=OffsetSpecification.first,
            filter_options=StreamFilterOptions(
                message_properties=MessageProperties(
                    subject="&p:Order",
                    user_id= "John".encode("utf-8"),

                ),
                application_properties={"region": "emea"},
            ),
        ),
    )
```

**Erlang**

```erlang
Filter = #{<<"filter-name-1">> =>
           #filter{
              descriptor = <<"amqp:properties-filter">>,
              value = {map, [{{symbol, <<"user-id">>}, {binary, <<"John">>}},
                             {{symbol, <<"subject">>}, {utf8, <<"&p:Order">>}}]}},

           <<"filter-name-2">> =>
           #filter{
              descriptor = <<"amqp:application-properties-filter">>,
              value = {map, [{{utf8, <<"region">>}, {utf8, <<"emea">>}}]}}},

{ok, Receiver} = amqp10_client:attach_receiver_link(
                   Session, <<"my receiver">>, Address,
                   unsettled, none, Filter),
```

**JavaScript**

```javascript
const consumer = await connection.createConsumer({
      stream: {
        name: "my-queue",
        offset: Offset.first(),
        messagePropertiesFilter: { 
          subject: "&p:Order",
          user_id: "John"
        },
        applicationPropertiesFilter: {
          region: "emea",
        },
      },
      messageHandler: (context, message) => {
        // process the messages
      },
    })
consumer.start()
```

<a id="sql-filter-expressions"></a>
### SQL Filter Expression (SQL Filter Expressions)

RabbitMQ hỗ trợ lọc message bằng các biểu thức phức tạp dựa trên cú pháp mệnh đề WHERE của SQL. Consumer cung cấp các câu SQL này khi gắn vào stream.

SQL Filter Expression có mọi chức năng của Property Filter Expression và nhiều hơn thế.

RabbitMQ hỗ trợ một phần [cú pháp SQL Filter Expression](https://docs.oasis-open.org/amqp/filtex/v1.0/csd01/filtex-v1.0-csd01.html#_Toc67929276). Dưới đây là những gì hiện được hỗ trợ và chưa được hỗ trợ.

Từ khóa dành riêng và tên toán tử phải viết hoa:
* `AND` `OR`, `NOT`
* `IN`, `IS`, `NULL`, `LIKE`, `ESCAPE`
* `TRUE`, `FALSE`
* `UTC`

#### Các section của message AMQP 1.0 (AMQP 1.0 Message Sections)

##### ✅ Section được hỗ trợ (Supported Sections)

- **Header** - `header` hoặc `h` (chỉ trường `priority`)
  - Ví dụ: `header.priority = 4`
  - Ví dụ: `h.priority = 4`

- **Properties** - `properties` hoặc `p`
  - Ví dụ: `properties.message_id = 12345`
  - Ví dụ: `p.user_id = 0x426F62`
  - Ví dụ: `p.to = 'orders'`
  - Ví dụ: `p.subject LIKE 'Order%'`
  - Ví dụ: `p.reply_to = '/queues/q1'`
  - Ví dụ: `p.correlation_id IS NOT NULL`
  - Ví dụ: `p.content_type = 'application/json'`
  - Ví dụ: `p.content_encoding IN ('gzip', 'zstd', 'deflate')`
  - Ví dụ: `p.absolute_expiry_time > UTC()`
  - Ví dụ: `p.creation_time < 1753365622460`
  - Ví dụ: `p.group_id = 'Group A'`
  - Ví dụ: `p.group_sequence % 3 = 0`
  - Ví dụ: `p.reply_to_group_id = 'Group B'`

- **Application Properties** - `application_properties` hoặc `a`
  - Ví dụ: `application_properties.color = 'blue'` (tên đầy đủ)
  - Ví dụ: `a.color = 'blue'` (viết tắt)
  - Ví dụ: `color = 'blue'` (trường không có tiền tố mặc định thuộc application properties)

##### ❌ Section không được hỗ trợ (Unsupported Sections)

- **Header** - các trường khác ngoài `priority`
- **Delivery Annotations** - `delivery_annotations` hoặc `d`
- **Message Annotations** - `message_annotations` hoặc `m`
- **Footer** - `footer` hoặc `f`

#### Hằng (Constants)

##### ✅ Được hỗ trợ (Supported)

- **Hằng số nguyên**
  - Ví dụ: `age = 25`

- **Hằng số thập phân và số gần đúng**
  - Ví dụ: `temperature = -5.5`
  - Ví dụ: `value = 1.23E6` (ký hiệu khoa học)

- **Hằng boolean**
  - Ví dụ: `active = TRUE`
  - Ví dụ: `deleted = FALSE`

- **Hằng chuỗi** (nháy đơn hoặc nháy kép)
  - Ví dụ: `name = 'Alice'`
  - Ví dụ: `city = "New York"`
  - Ví dụ: `quote = 'It''s great'` (escape dấu nháy)
  - Ví dụ: `emojis = '😎☀️'` (ký tự UTF-8)

- **Hằng nhị phân**
  - Ví dụ: `properties.message_id = 0x0123456789ABCDEF`

##### ❌ Không được hỗ trợ (Not Supported)

- **Hằng số đặc biệt**
  - Giá trị vô cực theo IEEE 754: `INF`
  - Giá trị không phải số theo IEEE 754: `NAN`

#### Định danh (Identifiers)

Định danh dùng để chỉ, chẳng hạn, các trường của section properties hoặc các khóa của section application properties.

##### ✅ Được hỗ trợ (Supported)

- **Định danh thông thường**
  - Ví dụ: `properties.subject = 'EMEA'`
  - Ví dụ: `order_status = 'pending'`

- **Định danh có dấu bao** (cho ký tự đặc biệt hoặc từ khóa dành riêng)
  - Ví dụ: `[order-status] = 'pending'`
  - Ví dụ: `[order status] = 'pending'`
  - Ví dụ: `[注文状況] = 'pending'`

##### ❌ Không được hỗ trợ (Not Supported)

- **Tham chiếu kiểu phức hợp** (truy cập mảng/map)

#### Toán tử logic một ngôi và hai ngôi (Unary and Binary Logical Operators)

##### ✅ Hỗ trợ tất cả (All Supported)

- **AND**
  - Ví dụ: `header.priority > 4 AND properties.subject = 'orders'`

- **OR**
  - Ví dụ: `status = 'new' OR status = 'pending'`

- **NOT**
  - Ví dụ: `NOT cancelled`

- **Dấu ngoặc để nhóm**
  - Ví dụ: `(category = 'books' OR category = 'music') AND price < 20`

#### Toán tử so sánh (Comparison Operators)

##### ✅ Hỗ trợ tất cả (All Supported)

- **Bằng**: `=`
  - Ví dụ: `customer_id = 12345`

- **Khác**: `<>` hoặc `!=`
  - Ví dụ: `status <> 'cancelled'`
  - Ví dụ: `region != 'EU'`

- **Lớn hơn**: `>`
  - Ví dụ: `age > 18`

- **Lớn hơn hoặc bằng**: `>=`
  - Ví dụ: `p.creation_time >= 1753690918262`

- **Nhỏ hơn**: `<`
  - Ví dụ: `quantity < 10`

- **Nhỏ hơn hoặc bằng**: `<=`
  - Ví dụ: `discount <= 0.25`

#### Toán tử số học (Arithmetic Operators)

##### ✅ Được hỗ trợ (chỉ cho kiểu số) (Supported (for numeric types only))

- **Cộng**: `+`
  - Ví dụ: `quantity + 5 > stock_level`

- **Trừ**: `-`
  - Ví dụ: `price - discount > 10`

- **Nhân**: `*`
  - Ví dụ: `quantity * price > 100`

- **Chia**: `/`
  - Ví dụ: `total / quantity < 50`

- **Chia lấy dư**: `%`
  - Ví dụ: `p.group_sequence % 2 = 0` (group sequence chẵn)

- **Dấu cộng/trừ một ngôi**: `+`, `-`
  - Ví dụ: `balance < +100`
  - Ví dụ: `balance < -100`

##### ❌ Không được hỗ trợ (Not Supported)

- **Nối chuỗi hoặc symbol bằng `+`**
  - Ví dụ: `firstname + lastname = 'JohnDoe'`

#### Các vị từ logic khác (Other Logical Predicates)

##### ✅ Được hỗ trợ (Supported)

- **IS NULL**
  - Ví dụ: `p.reply_to IS NULL`
  - Ví dụ: `category IS NOT NULL`

- **LIKE** (với ký tự đại diện `%` và `_`)
  - Ví dụ: `name LIKE 'John%'` (bắt đầu bằng John)
  - Ví dụ: `name NOT LIKE 'John%'` (không bắt đầu bằng John)
  - Ví dụ: `product LIKE 'John % Doe'` (John Doe với tên đệm bất kỳ)
  - Ví dụ: `email LIKE '%@example.com'` (kết thúc bằng @example.com)
  - Ví dụ: `code LIKE '___ABC'` (3 ký tự rồi đến ABC)

- **LIKE với ESCAPE**
  - Ví dụ: `underscored LIKE '\_%' ESCAPE '\'` đúng với `'_foo'` và sai với `'bar'`

- **IN**
  - Ví dụ: `status IN ('new', 'pending', 'processing')`
  - Ví dụ: `environment NOT IN ('DEV', 'STAGING')`

##### ❌ Không được hỗ trợ (Not Supported)

- Vị từ **EXISTS**

#### Hàm (Functions)

##### ✅ Được hỗ trợ (Supported)

- **UTC()** - trả về thời gian UTC hiện tại, tính bằng mili giây
  - Ví dụ: `p.absolute_expiry_time IS NULL OR p.absolute_expiry_time > UTC()` chọn những message chưa hết hạn

##### ❌ Không được hỗ trợ (Not Supported)

- **LOWER** - chuyển sang chữ thường
- **UPPER** - chuyển sang chữ hoa
- **LEFT** - chuỗi con bên trái
- **RIGHT** - chuỗi con bên phải
- **SUBSTRING** - trích chuỗi con
- **DATE** - phân tích ngày theo ISO 8601

#### Ví dụ: SQL Filter Expression (Example: SQL Filter Expressions)

Ví dụ sau khiến RabbitMQ chỉ giao những message thỏa **tất cả** điều kiện sau:
* trường `user-id` là `John`
* trường `subject` bắt đầu bằng tiền tố `Order`
* khóa `region` do ứng dụng cung cấp là `emea`

**Java**

```java
Consumer consumer = connection.consumerBuilder()
    .stream().filter()
        .sql("properties.user_id = 'John' AND " +
             "properties.subject LIKE 'Order%' AND " +
             "region = 'emea'")
    .stream().builder()
    .queue("my-queue")
    .messageHandler((ctx, msg ) -> {
        // message processing
    })
    .build();
```

**C#**

```csharp
IConsumer consumer = await connection.ConsumerBuilder().Queue("my-queue").
    MessageHandler((context, message) =>
        {
            // process the messages
        }
    ).Stream().Offset(StreamOffsetSpecification.First).Filter()
      .Sql("properties.user_id = 'John' AND" 
         + "properties.subject LIKE 'Order%' AND region = 'emea'")
      .Stream().Builder()
    .Stream().Builder()
    .BuildAndStartAsync();
```

**Go**

```go
consumer, err := amqpConnection.NewConsumer(context.Background(), "my-queue",
        &rmq.StreamConsumerOptions{
            Offset: &rmq.OffsetFirst{},
            StreamFilterOptions: &rmq.StreamFilterOptions{
                SQL: "properties.user_id = 'John' AND " 
                + "properties.subject LIKE 'Order%' AND region = 'emea'",
            },
        })
```

**Python**

```python
consumer = connection.consumer(
        "my-queue",
        message_handler=MyMessageHandler(),
        consumer_options=StreamConsumerOptions(
            offset_specification=OffsetSpecification.first,
            filter_options=StreamFilterOptions(
                sql="properties.user_id = 'John' AND "
                    + "properties.subject LIKE 'Order%' AND region = 'emea'",
            ),
        ),
    )
```

**Erlang**

```erlang
Expression = <<"properties.user_id = 'John' AND "
               "properties.subject LIKE 'Order%' AND "
               "region = 'emea'">>,
Filter = #{<<"sql-filter">> => #filter{descriptor = <<"amqp:sql-filter">>,
                                       value = {utf8, Expression}}},

{ok, Receiver} = amqp10_client:attach_receiver_link(
                   Session, <<"my receiver">>, Address,
                   unsettled, none, Filter),
```

**JavaScript**

```javascript
const consumer = await connection.createConsumer({
      stream: {
        name: "my-queue",
        offset: Offset.first(),
        sqlFilter: "properties.user_id = 'John' AND"
          + "properties.subject LIKE 'Order%' AND region = 'emea'"
      },
      messageHandler: (context, message) => {
        // process the messages
      },
    })
consumer.start()
```

### Xử lý lỗi (Error Handling)

#### Lỗi định nghĩa (Definitional Errors)

Lúc consumer gắn vào stream, RabbitMQ kiểm tra cú pháp của bộ lọc, ví dụ biểu thức SQL có hợp lệ không. Nếu bộ lọc không hợp lệ, RabbitMQ loại bộ lọc đó khỏi frame [attach](https://docs.oasis-open.org/amqp/core/v1.0/os/amqp-core-transport-v1.0-os.html#type-attach) gửi về client. Ngoài ra, RabbitMQ có thể ghi log cảnh báo kèm lý do bộ lọc không hợp lệ. Khi đó client library nên detach link và trả lỗi về cho ứng dụng client.

#### Lỗi khi đánh giá (Evaluation Errors)

Lỗi khi đánh giá xảy ra lúc RabbitMQ đánh giá bộ lọc trên message trong khi chạy mà không hoàn tất được.

Ví dụ về các lỗi này:
* so sánh các kiểu không tương thích: ví dụ số 3 có lớn hơn chuỗi "London" không?
* chia số học cho 0: ví dụ `3 / 0`
* chia lấy dư số nguyên với số thực: ví dụ `3 % 1.2`

Bộ lọc gặp lỗi khi đánh giá được coi như trả về `false` hoặc `unknown`, tùy lỗi. RabbitMQ chỉ giao cho client những message mà biểu thức điều kiện SQL cho kết quả `true`.

### So sánh Bloom filter và AMQP Filter Expression (Bloom Filter vs. AMQP Filter Expressions)

Bảng này so sánh đặc điểm của Bloom filter (Giai đoạn 1) và AMQP Filter Expression (Giai đoạn 2).

| Đặc điểm | Bloom Filter | AMQP Filter Expression |
| --- | --- | --- |
| Lọc phía server? | Có | Có |
| Giai đoạn | Giai đoạn 1: sau khi đọc header của chunk từ đĩa, nhưng trước khi đọc message nào từ đĩa | Giai đoạn 2: sau khi RabbitMQ đọc message từ đĩa vào bộ nhớ và trước khi giao cho client |
| Mức chi tiết | Publisher đặt giá trị lọc cho từng message, nhưng RabbitMQ đánh giá bộ lọc theo chunk | Theo từng message |
| Dương tính giả | Có thể có: cần lọc thêm theo từng message ở giai đoạn 2 hoặc 3. | Không có |
| Giao thức hỗ trợ | AMQP 1.0, AMQP 0.9.1, giao thức RabbitMQ Stream, STOMP | AMQP 1.0 |
| Hỗ trợ nhiều giá trị để lọc (publisher) | Không: publisher chỉ gán được một giá trị lọc cho mỗi message. | Có: publisher có thể định nghĩa nhiều giá trị trong section properties hoặc application-properties. |
| Hỗ trợ nhiều biểu thức lọc (consumer) | Có: consumer có thể chỉ định nhiều giá trị lọc, và message được giao nếu *bất kỳ* giá trị nào khớp. | Có: consumer có thể cung cấp nhiều biểu thức lọc. |
| Độ phức tạp của bộ lọc | Thấp: chỉ so khớp chuỗi bằng nhau | Cao: có thể dùng truy vấn SQL phức tạp |
| Tốc độ đánh giá, tính bằng message mỗi giây | tới hàng triệu | tới hàng trăm nghìn |
| Chi phí ở broker | Rất thấp: kiểm tra thuộc Bloom filter tốn thời gian hằng số. Nếu chunk khớp và dùng giao thức RabbitMQ Streams, system call [sendfile](https://man7.org/linux/man-pages/man2/sendfile.2.html) tối ưu việc giao chunk mà message không đi vào user space. Nếu chunk không khớp, RabbitMQ thậm chí không đọc message từ đĩa. | Phần lớn được hiện thực bằng pattern matching hiệu quả của Erlang. Tuy nhiên, mọi message được đọc vào bộ nhớ cho từng consumer (trừ khi kết hợp với Bloom filter). |
| Chi phí mạng và phía client | Cao hơn: cả chunk được truyền dù chỉ một message có giá trị lọc khớp. | Thấp hơn: chỉ truyền những message khớp bộ lọc. |

### Kết hợp Bloom filter và AMQP Filter Expression (Combining Bloom Filter and AMQP Filter Expressions)

> **Mẹo (tip)**
>
> Khi kết hợp Bloom filter với AMQP filter expression (nhất là SQL), RabbitMQ mang lại ưu điểm của cả hai: lọc hiệu quả ở cấp chunk ở giai đoạn 1 để tránh I/O đĩa, CPU và bộ nhớ không cần thiết, rồi lọc chính xác ở cấp message ở giai đoạn 2 cho logic nghiệp vụ phức tạp, tất cả đều ở phía server.

<a id="example-bloom-sql"></a>
#### Ví dụ: kết hợp Bloom filter và SQL Filter Expression (Example: Combining Bloom Filter and SQL Filter Expressions)

Xét một stream chứa nhiều sự kiện liên quan tới khách hàng, như:
* `user.login`
* `product.view`
* `cart.add`
* `cart.remove`
* `order.created`
* `review.submitted`
* v.v.

Ví dụ sau dùng một SQL filter expression phức tạp để lấy những sự kiện thỏa mọi điều kiện sau:
* đơn hàng được tạo trong vòng một giờ qua
* thuộc một trong các khu vực `AMER`, `EMEA` hoặc `AJP`
* đơn hàng phải có độ ưu tiên cao, hoặc giá trị cao, hoặc do khách hàng premium gửi

**Java**

```java
Consumer consumer = connection.consumerBuilder()
    .stream()
        // This Bloom filter will be evaluated server-side per chunk (Stage 1).
        .filterValues("order.created")
        .filter()
            // This complex SQL filter expression will be evaluted server-side
            // per message at stage 2.
            .sql("p.subject = 'order.created' AND " +
                 "p.creation_time > UTC() - 3600000 AND " +
                 "region IN ('AMER', 'EMEA', 'APJ') AND " +
                 "(h.priority > 4 OR price >= 99.99 OR premium_customer = TRUE)")
    .stream().builder()
    .queue("my-queue")
    .messageHandler((ctx, msg ) -> {
        // message processing
    })
    .build();
```

**C#**

```csharp
IConsumer consumer = await connection.ConsumerBuilder().Queue("my-queue").
    MessageHandler((context, message) =>
    // message processing
    }).Stream().Offset(StreamOffsetSpecification.First)
    // This Bloom filter will be evaluated server-side per chunk (Stage 1). 
    .FilterValues("order.created")
    .Filter()
     // This complex SQL filter expression will be evaluted server-side
     // per message at stage 2.     
    .Sql("p.subject = 'order.created' AND " +
         "p.creation_time > UTC() - 3600000 AND " +
         "region IN ('AMER', 'EMEA', 'APJ') AND " +
         "(h.priority > 4 OR price >= 99.99 OR premium_customer = TRUE)").Stream().Builder()
    .BuildAndStartAsync().ConfigureAwait(false);
```

**Go**

```csharp
consumer, err := amqpConnection.NewConsumer(context.Background(), "my-queue",
    &rmq.StreamConsumerOptions{
        Offset: &rmq.OffsetFirst{},
        StreamFilterOptions: &rmq.StreamFilterOptions{
            // This Bloom filter will be evaluated server-side per chunk (Stage 1).
            Values: []string{"order.created"},
            // This complex SQL filter expression will be evaluted server-side
            // per message at stage 2.
            SQL:"p.subject = 'order.created' AND " +
                "p.creation_time > UTC() - 3600000 AND " +
                "region IN ('AMER', 'EMEA', 'APJ') AND " +
                "(h.priority > 4 OR price >= 99.99 OR premium_customer = TRUE)",
            },
        })
```

**Python**

```python
    consumer = consumer_connection.consumer(
        "my-queue",
        message_handler=MyMessageHandler(),
        # the consumer will only receive messages with filter value banana and subject yellow
        # and application property from = italy
        consumer_options=StreamConsumerOptions(
            offset_specification=OffsetSpecification.first,
            filter_options=StreamFilterOptions(
                # This Bloom filter will be evaluated server-side per chunk (Stage 1).
                values=["order.created"],
                # This complex SQL filter expression will be evaluted server-side
                # per message at stage 2.
                sql="p.subject = 'order.created' AND " +
                "p.creation_time > UTC() - 3600000 AND " +
                "region IN ('AMER', 'EMEA', 'APJ') AND " +
                "(h.priority > 4 OR price >= 99.99 OR premium_customer = TRUE)",
            ),
        ),
    )
```

**Erlang**

```erlang
Expression = <<"p.subject = 'order.created' AND "
               "p.creation_time > UTC() - 3600000 AND "
               "region IN ('AMER', 'EMEA', 'APJ') AND "
               "(h.priority > 4 OR price >= 99.99 OR premium_customer = TRUE)">>,

Filter = #{%% This Bloom filter will be evaluated server-side per chunk at stage 1.
           <<"my Bloom filter">> =>
           #filter{descriptor = <<"rabbitmq:stream-filter">>,
                   value = {utf8, <<"order.created">>}},

           %% This complex SQL filter expression will be evaluted server-side
           %% per message at stage 2.
           <<"sql-filter">> => #filter{descriptor = <<"amqp:sql-filter">>,
                                       value = {utf8, Expression}}},

{ok, Receiver} = amqp10_client:attach_receiver_link(
                   Session, <<"my receiver">>, Address,
                   unsettled, none, Filter),
```

**JavaScript**

```javascript
const consumer = await connection.createConsumer({
      stream: {
        name: "my-queue",
        offset: Offset.first(),
        filterValues: ["order.created"], // This Bloom filter will be evaluated server-side per chunk (Stage 1).
        sqlFilter: "p.subject = 'order.created' AND " +
         "p.creation_time > UTC() - 3600000 AND " +
         "region IN ('AMER', 'EMEA', 'APJ') AND " +
         "(h.priority > 4 OR price >= 99.99 OR premium_customer = TRUE)",  // This complex SQL filter expression will be evaluted server-side
                                                                           // per message at stage 2.     
      },
      messageHandler: (context, message) => {
          // message processing
      },
    })
consumer.start()
```

Nếu sự kiện `order.created` chỉ chiếm tỉ lệ nhỏ trong mọi sự kiện, RabbitMQ lọc stream rất hiệu quả, vì chỉ cần phân tích và đánh giá trong bộ nhớ một phần nhỏ message.

<a id="stage-3-client-side-filtering"></a>
## Giai đoạn 3: lọc phía client (Stage 3: Client-Side Filtering)

Sau khi RabbitMQ gửi message cho client, có thể lọc thêm trong client library hoặc ngay trong ứng dụng client.

Lọc phía client linh hoạt nhất, vì client không bị giới hạn bởi các phép lọc của server. Ví dụ, client có thể lọc bằng cách xem body của message.

Ví dụ về cách kết hợp lọc phía client (Giai đoạn 3) với Bloom filter phía server (Giai đoạn 1) có trong [ví dụ Bloom filter với AMQP 1.0](#example-bloom-amqp-10) và [ví dụ Bloom filter với AMQP 0.9.1](#example-bloom-amqp-091).

# Direct Reply-To

> Nguồn: <https://www.rabbitmq.com/docs/direct-reply-to>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

## Tổng quan (Overview)

Direct Reply-To cho phép bạn hiện thực các mẫu RPC (request/reply) như trong [tutorial 6](https://www.rabbitmq.com/tutorials#6-rpc) mà không cần tạo [queue](../03-queues/03-00-queues.md) riêng để nhận reply.

## Động lực (Motivation)

RPC (request/reply) là mẫu phổ biến với các broker như RabbitMQ. [Tutorial 6](https://www.rabbitmq.com/tutorials#6-rpc) trình bày một số cách hiện thực ở client. Thông thường, bên yêu cầu (requester, tức RPC client) gửi request được định tuyến tới một request queue sống lâu và đã biết trước. Bên phản hồi (responder, tức RPC server) tiêu thụ từ queue đó và gửi reply bằng tên queue có trong thuộc tính `reply-to` của request.

Vậy reply queue của requester đến từ đâu? Requester có thể khai báo một queue dùng một lần cho mỗi cặp request–reply, nhưng cách này kém hiệu quả: ngay cả queue không nhân bản cũng tốn kém để tạo và xóa so với chi phí nhận một reply. Trong cluster, chi phí còn cao hơn vì mọi node phải thống nhất về việc tạo queue, loại queue, tham số nhân bản và metadata khác.

Cách tốt hơn là tạo một reply queue cho mỗi requester và dùng lại nó cho nhiều request. [Thuộc tính](../03-queues/03-00-queues.md#properties) của queue đó tùy trường hợp sử dụng:

- Queue [exclusive](../03-queues/03-00-queues.md#exclusive-queues) thường dùng khi chỉ một client tiêu thụ reply và queue bị xóa khi client ngắt kết nối.
- Queue không exclusive, sống lâu phù hợp với tác vụ chạy dài, khi reply cần còn lại sau những lần client ngắt kết nối ngắn.

**Direct Reply-To** là giải pháp thay thế riêng của RabbitMQ, **loại bỏ hoàn toàn reply queue**. Điều đó nghĩa là:

- Không có metadata của queue nào được ghi vào [metadata store](../../how-to-manage-rabbitmq/05-metadata-store/05-00-metadata-store.md) (Khepri).
- Không có queue nào đệm hay lưu bền các reply.
- Không có tiến trình Erlang riêng cho reply queue.

Lợi ích chính:

- Giảm tải cho [metadata store](../../how-to-manage-rabbitmq/05-metadata-store/05-00-metadata-store.md) (không phải thêm/xóa metadata của queue).
- Giảm tải cho [Management HTTP API](../06-plugins/06-01-management.md#http-api): ít queue phải liệt kê hơn trong [Management UI](../06-plugins/06-01-management.md#external-monitoring) và ít metric phải phát ra hơn.
- Ít tiến trình Erlang hơn trên broker.

Với Direct Reply-To, ở phía broker, tiến trình [session](https://docs.oasis-open.org/amqp/core/v1.0/os/amqp-core-transport-v1.0-os.html#section-sessions) AMQP 1.0 hoặc [channel](../05-channels-and-reliability/05-00-channels.md) AMQP 0.9.1 của responder giao reply trực tiếp cho tiến trình session/channel của requester mà không đi qua queue thật nào.

"Trực tiếp" ở đây vẫn là qua broker. Không có kết nối mạng điểm-điểm giữa hai ứng dụng client.

<a id="when-to-use"></a>
## Khi nào nên dùng Direct Reply-To (When to Use Direct Reply-To)

Trường hợp sử dụng chính là quy mô lớn: rất nhiều client (hàng chục nghìn) thực hiện request/reply.

Dù client nên ưu tiên connection sống lâu, Direct Reply-To cũng hoạt động tốt khi [connection đóng/mở liên tục với tần suất cao](../07-protocols/07-02-connections.md#high-connection-churn), tức client kết nối cho đúng một RPC rồi ngắt ngay. Việc tránh tạo/xóa queue giúp giảm chi phí phụ và độ trễ.

Vì Direct Reply-To giao reply theo ngữ nghĩa **at-most-once** (nhiều nhất một lần), chỉ dùng nó khi chấp nhận được việc mất reply. Ví dụ, nếu không nhận được reply trong thời gian chờ, requester được kỳ vọng sẽ gửi lại request.

<a id="when-to-avoid"></a>
## Khi nào nên tránh Direct Reply-To (When to Avoid Direct Reply-To)

Tránh dùng Direct Reply-To nếu có bất kỳ điều nào sau đây:

- Bạn cần bảo đảm **at-least-once** (ít nhất một lần) cho reply, tức không chấp nhận mất reply.
- Reply phải được broker đệm bền vững.
- Bạn cần thông lượng cao tới cùng một requester (ví dụ từ hàng trăm message mỗi giây). Queue tồn tại chính là để đệm khi consumer không theo kịp.

Với khối lượng công việc có connection sống lâu và nhiều RPC, lợi ích của Direct Reply-To so với [classic queue](../03-queues/03-02-classic-queues.md) nhỏ hơn. Các phiên bản RabbitMQ hiện đại tối ưu classic queue cho độ trễ thấp và ít tốn tài nguyên, nên hiệu quả có thể tương đương. Request-reply kiểu thông thường với classic queue khai báo tường minh cũng hợp lệ không kém, và có thể phù hợp hơn cho tác vụ chạy dài.

## Chi tiết cài đặt phía broker (Broker Implementation Details)

Bên trong, RabbitMQ hiện thực Direct Reply-To bằng loại queue `rabbit_volatile_queue`. Từ "volatile" mô tả ngữ nghĩa: không bền, không có bộ đệm, at-most-once, có thể làm rơi message và không được lưu trong metadata store.

Bạn chỉ thấy `rabbit_volatile_queue` ở vài nơi. Các instance của nó không xuất hiện trong Management UI hay trong `rabbitmqctl list_queues`.

Một trong những nơi đó là metric [Prometheus](../../how-to-monitor-rabbitmq/01-prometheus.md), ví dụ:

- `rabbitmq_global_messages_delivered_total{protocol="amqp10",queue_type="rabbit_volatile_queue"}`: số message ("direct reply") đã giao cho requester AMQP 1.0.
- `rabbitmq_global_messages_delivered_total{protocol="amqp091",queue_type="rabbit_volatile_queue"}`: số message ("direct reply") đã giao cho requester AMQP 0.9.1.
- `rabbitmq_global_messages_dead_lettered_maxlen_total{queue_type="rabbit_volatile_queue",dead_letter_strategy="disabled"}`: số message ("direct reply") bị RabbitMQ loại bỏ.

## Cách dùng (Usage)

Direct Reply-To được hỗ trợ cho AMQP 1.0 và AMQP 0.9.1. Nó cũng hoạt động chéo giao thức (ví dụ requester AMQP 1.0 với responder AMQP 0.9.1, hoặc ngược lại).

<a id="usage-amqp"></a>
### Cách dùng trong AMQP 1.0 (Usage in AMQP 1.0)

Trước hết requester gắn (attach) một link để nhận reply. Frame [attach](https://docs.oasis-open.org/amqp/core/v1.0/os/amqp-core-transport-v1.0-os.html#type-attach) (có [source](https://docs.oasis-open.org/amqp/core/v1.0/os/amqp-core-messaging-v1.0-os.html#type-source)) phải đặt một số trường cụ thể. Nếu [client library AMQP 1.0](https://www.rabbitmq.com/client-libraries/amqp-client-libraries) của bạn hỗ trợ Direct Reply-To, nó sẽ đặt giúp bạn (xem [ví dụ](#examples-amqp)). Nếu không:

- Đặt `snd-settle-mode` là `settled`, vì RabbitMQ gửi mọi reply ở trạng thái settled. Không có queue nào để trả reply về nếu requester ngắt kết nối hoặc từ chối nó.
- Không đặt `address`; RabbitMQ sẽ tự sinh địa chỉ.
- Không đặt `durable` hoặc đặt là `none`; không có trạng thái nào được giữ trong metadata store của RabbitMQ.
- Đặt `expiry-policy` là `link-detach`.
- Không đặt `timeout` hoặc đặt là `0`.
- Thêm `rabbitmq:volatile-queue` vào `capabilities`.

RabbitMQ trả về địa chỉ của một queue giả (pseudo-queue) do broker sinh ra, trong trường `address` của phản hồi `attach`. Nó có dạng `/queues/amq.rabbitmq.reply-to.<opaque-suffix>`, trong đó `<opaque-suffix>` không có ý nghĩa với client.

Trước khi gửi request đầu tiên, requester phải cấp link credit cho queue giả này.

Với mỗi request, đặt các [thuộc tính](https://docs.oasis-open.org/amqp/core/v1.0/os/amqp-core-messaging-v1.0-os.html#type-properties) sau của message:

1. `message-id`: một giá trị duy nhất toàn cục. (Responder sẽ đặt `correlation-id` của reply bằng giá trị này.)
2. `reply-to`: địa chỉ nhận được trong phản hồi `attach`.

Responder đọc `reply-to` của request và gửi reply tới địa chỉ đó bằng một trong hai cách:

1. Gắn một link gửi tới anonymous terminus (địa chỉ đích null) như mô tả trong [Target Address v2](../07-protocols/07-01-amqp.md#target-address-v2), rồi đặt địa chỉ reply vào thuộc tính `to` của message. Cách này hữu ích khi trả lời nhiều requester khác nhau (không cần link riêng cho từng requester).
2. Tạo link gửi trực tiếp tới địa chỉ được cung cấp. Khi đó RabbitMQ kiểm tra requester còn kết nối hay không; nếu không, RabbitMQ từ chối link.

Nếu responder sắp làm một việc tốn kém, nó có thể chủ động kiểm tra requester còn hiện diện không bằng cách gửi HTTP GET over AMQP. Trạng thái `200` cho biết requester vẫn đang kết nối (xem [ví dụ](#examples-amqp)).

<a id="caveats-amqp"></a>
#### Lưu ý và hạn chế với AMQP 1.0 (AMQP 1.0 Caveats and Limitations)

- Requester phải nhận reply ở trạng thái settled. Không có queue nào để trả reply về nếu requester ngắt kết nối hoặc từ chối nó.
- Requester chỉ nhận được reply trên cùng connection và session mà nó đã gắn link nhận. Không hỗ trợ tiêu thụ từ queue giả này trên session khác.
- Responder nên gửi reply ở trạng thái settled. Nếu gửi unsettled, RabbitMQ lập tức settle với kết quả [accepted](https://docs.oasis-open.org/amqp/core/v1.0/os/amqp-core-messaging-v1.0-os.html#type-accepted), ngay cả khi reply sau đó có thể bị loại bỏ.
- Reply gửi qua Direct Reply-To không có khả năng chịu lỗi. Vì queue giả này không đệm, RabbitMQ loại bỏ reply khi:
  - Requester AMQP 1.0 hết link credit. Cấp đủ link credit là trách nhiệm của requester.
  - [Session flow control](https://docs.oasis-open.org/amqp/core/v1.0/os/amqp-core-transport-v1.0-os.html#doc-session-flow-control) của AMQP 1.0 không cho phép giao. Requester phải giữ `incoming-window` đủ lớn.
  - Tiến trình writer AMQP 1.0 của broker không gửi reply đủ nhanh tới requester.

Nếu không chấp nhận mất message, hãy dùng [classic queue](../03-queues/03-02-classic-queues.md) thay cho Direct Reply-To.

<a id="examples-amqp"></a>
#### Ví dụ: AMQP 1.0 (Examples: AMQP 1.0)

**Java**

```java
String requestQueue = "request-queue";

// create the responder
Responder responder = connection.responderBuilder()
    .requestQueue(requestQueue)
    .handler((ctx, req) -> {
        // check whether the requester is still connected (optional)
        if (ctx.isRequesterAlive(req)) {
            String in = new String(req.body(), UTF_8);
            String out = "*** " + in + " ***";
            return ctx.message(out.getBytes(UTF_8));
        } else {
            return null;
        }
    }).build();

// create the requester, it uses direct reply-to by default
Requester requester = connection.requesterBuilder()
    .requestAddress().queue(requestQueue)
    .requester()
    .build();

// create the request message
Message request = requester.message("hello".getBytes(UTF_8));
// send the request
CompletableFuture<Message> responseFuture = requester.publish(request);
// wait for the response
Message response = responseFuture.get(10, TimeUnit.SECONDS);
```

**C#**

Ví dụ đầy đủ có trong [repo RabbitMQ Amqp1.0 .NET Client](https://github.com/rabbitmq/rabbitmq-amqp-dotnet-client/tree/main/docs/Examples/Rpc).

```csharp
const string requestQueue = "amqp10.net-request-queue";

// create the responder
IResponder responder = await connection.ResponderBuilder().
    RequestQueue(requestQueue).Handler(
    (context, message) =>
    {
        // "message" parameter is the incoming message
        Trace.WriteLine(TraceLevel.Information, $"[Responder] Message received: {message.BodyAsString()} ");
    
        // create a reply message
        IMessage reply = context.Message("reply message");
        return Task.FromResult(reply);
     
    }
).BuildAsync();

// create the requester, it uses direct reply-to by default
IRequester requester = await connection.RequesterBuilder().RequestAddress().
        Queue(requestQueue).Requester().BuildAsync();

IMessage response = await requester.PublishAsync(
            new AmqpMessage("Hello"));
Trace.WriteLine(TraceLevel.Information, $"[Requester] Response received: {response.BodyAsString()}");
       
```

**Erlang**

```erlang
%% 1. Requester attaches its receiving link.
OpnConfRequester = OpnConfRequester0#{notify_with_performative => true},
{ok, ConnRequester} = amqp10_client:open_connection(OpnConfRequester),
{ok, SessionRequester} = amqp10_client:begin_session_sync(ConnRequester),
Source = #{address => undefined,
           durable => none,
           expiry_policy => <<"link-detach">>,
           dynamic => true,
           capabilities => [<<"rabbitmq:volatile-queue">>]},
AttachArgs = #{name => <<"receiver requester">>,
               role => {receiver, Source, self()},
               snd_settle_mode => settled,
               rcv_settle_mode => first},
{ok, ReceiverRequester} = amqp10_client:attach_link(SessionRequester, AttachArgs),

%% Requester learns the broker-generated reply address.
Addr = receive {amqp10_event, {link, ReceiverRequester, {attached, Attach}}} ->
                   #'v1_0.attach'{
                      source = #'v1_0.source'{
                                  address = {utf8, Addr0}}} = Attach,
                   Addr0
       end,

%% Requester must grant link credit before sending the first request.
ok = amqp10_client:flow_link_credit(ReceiverRequester, 1000, 500),

%% 2. Requester sends the request.
ok = amqp10_client:send_msg(
       SenderRequester,
       amqp10_msg:set_properties(
         #{message_id => RpcId,
           reply_to => Addr},
         amqp10_msg:new(DeliveryTag, RequestPayload, true))),

%% 3. Responder receives the request and reads relevant properties.
...
#{message_id := RpcId,
  reply_to := ReplyToAddr} = amqp10_msg:properties(RequestMsg),

%% Optionally, the responder checks whether the requester is still connected.
{ok, #{queue := ReplyQueue}} = rabbitmq_amqp_address:to_map(ReplyToAddr),
case rabbitmq_amqp_client:get_queue(LinkPairResponder, ReplyQueue) of
    {ok, #{}} ->
        %% requester is still there
        ok;
    _ ->
        throw(requester_absent)
end,

%% 4. Responder replies (attached to the anonymous terminus).
ok = amqp10_client:send_msg(
       SenderResponder,
       amqp10_msg:set_properties(
         #{to => ReplyToAddr,
           correlation_id => RpcId},
         amqp10_msg:new(Tag, ReplyPayload, true))),

%% 5. Requester receives the reply.
receive {amqp10_msg, ReceiverRequester, ReplyMsg} ->
            %% process reply here...
            ok
end.
```

**Go**

Ví dụ đầy đủ có trong [repo của client](https://github.com/rabbitmq/rabbitmq-amqp-go-client/blob/main/docs/examples/rpc_echo_server/main.go).

Ví dụ đầy đủ với [Azure amqp client](https://github.com/Azure/go-amqp/) có trong [repo tutorials](https://github.com/rabbitmq/rabbitmq-tutorials/blob/main/go/rpc_amqp10.go).

```go
const requestQueue = "go-amqp1.0-request-queue"

// RPC client creates a responder
responder, err := conn.NewResponder(context.TODO(), rabbitmqamqp.ResponderOptions{
        RequestQueue: requestQueue,
        Handler: func(ctx context.Context, request *amqp.Message) (*amqp.Message, error) {
            return request, nil
        },
    })


requester, err := clientConn.NewRequester(context.TODO(), &rabbitmqamqp.RequesterOptions{
        RequestQueueName: requestQueue,
        // the option to enable the DirectReplyTo feature
        DirectReplyTo: true,
    })


resp, err := requester.Publish(context.TODO(), amqp.NewMessage([]byte("hello")))
m, ok := <-resp
if !ok {
    fmt.Println("timed out waiting for response")
    continue
}
fmt.Printf("response: %s\n", m.GetData())
```

<a id="usage-amqp091"></a>
### Cách dùng trong AMQP 0.9.1 (Usage in AMQP 0.9.1)

Để dùng Direct Reply-To, requester phải:

1. Tiêu thụ từ queue giả `amq.rabbitmq.reply-to` ở chế độ no-ack. Không cần khai báo "queue" này trước (dù client có thể làm vậy).
2. Đặt `reply-to` của request là `amq.rabbitmq.reply-to`.

Khi chuyển tiếp request, RabbitMQ tự động viết lại `reply-to` thành `amq.rabbitmq.reply-to.<opaque-suffix>`, trong đó `<opaque-suffix>` không có ý nghĩa với client. Sau đó responder publish reply tới default exchange (`""`), dùng giá trị đó làm routing key.

Nếu responder sắp làm một việc tốn kém, nó có thể kiểm tra client đã rời đi chưa bằng cách khai báo passive tên reply queue được sinh ra, trên một channel dùng xong bỏ. Ngay cả với `passive=false` cũng không thể tạo queue này; lệnh khai báo hoặc thành công (0 message sẵn sàng, 1 consumer) hoặc thất bại.

<a id="caveats-amqp091"></a>
#### Lưu ý và hạn chế với AMQP 0.9.1 (AMQP 0.9.1 Caveats and Limitations)

- Requester phải tiêu thụ ở [chế độ acknowledgement tự động](../05-channels-and-reliability/05-02-confirms.md#acknowledgement-modes). Không có queue nào để trả reply về nếu requester ngắt kết nối hoặc từ chối nó.
- Requester phải dùng cùng connection và [channel](../05-channels-and-reliability/05-00-channels.md) để vừa tiêu thụ từ `amq.rabbitmq.reply-to` vừa publish request.
- Reply gửi qua Direct Reply-To không có khả năng chịu lỗi; chúng bị loại bỏ nếu client đã publish request ngắt kết nối. Requester được kỳ vọng sẽ kết nối lại và gửi lại request.
- Tên `amq.rabbitmq.reply-to` được dùng trong `basic.consume` và thuộc tính `reply-to` như thể nó là queue, nhưng thực ra không phải. Không thể xóa nó, và nó không xuất hiện trong management plugin hay `rabbitmqctl list_queues`.
- Nếu responder publish với cờ `mandatory`, `amq.rabbitmq.reply-to.*` được coi là queue khi định tuyến. Lúc định tuyến, RabbitMQ không kiểm tra requester còn hiện diện hay không. Nói cách khác, message chỉ được định tuyến tới tên này được coi là "đã định tuyến", và RabbitMQ sẽ không gửi `basic.return`.
- Mỗi channel, requester chỉ có thể tạo nhiều nhất một consumer Direct Reply-To (`basic.consume`).

<a id="examples-amqp091"></a>
#### Ví dụ: AMQP 0.9.1 (Examples: AMQP 0.9.1)

**Erlang**

```erlang
%% 1. Requester consumes from pseudo-queue in no-ack mode.
amqp_channel:subscribe(RequesterChan,
                       #'basic.consume'{queue = <<"amq.rabbitmq.reply-to">>,
                                        no_ack = true},
                       self()),
CTagRequester = receive #'basic.consume_ok'{consumer_tag = CTag} -> CTag
                end,

%% 2. Requester sends the request.
amqp_channel:cast(
  RequesterChan,
  #'basic.publish'{routing_key = RequestQueue},
  #amqp_msg{props = #'P_basic'{reply_to = <<"amq.rabbitmq.reply-to">>,
                               message_id = RpcId},
            payload = RequestPayload}),

%% 3. Responder receives the request.
{ReplyTo, RpcId} =
    receive {#'basic.deliver'{consumer_tag = CTagResponder},
             #amqp_msg{payload = RequestPayload,
                       props = #'P_basic'{reply_to = ReplyTo0,
                                          message_id = RpcId0}}} ->
                {ReplyTo0, RpcId0}
    end,

%% 4. Responder replies.
amqp_channel:cast(
  ResponderChan,
  #'basic.publish'{routing_key = ReplyTo},
  #amqp_msg{props = #'P_basic'{correlation_id = RpcId},
            payload = ReplyPayload}),

%% 5. Requester receives the reply
receive {#'basic.deliver'{consumer_tag = CTagRequester},
         #amqp_msg{payload = ReplyPayload,
                   props = #'P_basic'{correlation_id = RpcId}}} ->
            %% process reply here...
            ok
end.
```

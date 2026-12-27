# Consumer prefetch (Consumer Prefetch)

> Nguồn: <https://www.rabbitmq.com/docs/consumer-prefetch>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="overview"></a>
## Tổng quan (Overview)

Consumer prefetch là phần mở rộng của [cơ chế prefetch trên channel](../05-channels-and-reliability/05-02-confirms.md).

AMQP 0-9-1 quy định phương thức `basic.qos` để có thể [giới hạn số message chưa được ack](../05-channels-and-reliability/05-02-confirms.md) trên một channel (hoặc connection) khi tiêu thụ, còn gọi là "prefetch count". Tiếc là channel không phải phạm vi lý tưởng cho việc này. Vì một channel có thể tiêu thụ từ nhiều queue, channel và các queue phải phối hợp với nhau cho mỗi message được gửi để bảo đảm không vượt giới hạn. Việc này chậm trên một máy, và rất chậm khi tiêu thụ trên cả cluster.

Hơn nữa, với nhiều trường hợp, chỉ định prefetch count cho từng consumer đơn giản là tự nhiên hơn.

Vì vậy RabbitMQ hơi khác đặc tả AMQP 0-9-1 ở cách áp dụng prefetch cho nhiều consumer trên một channel:

| Ý nghĩa của `prefetch_count` trong AMQP 0-9-1 | Ý nghĩa của `prefetch_count` trong RabbitMQ |
|---|---|
| dùng chung cho mọi consumer trên channel | áp dụng riêng cho từng consumer mới trên channel |

<a id="single-consumer"></a>
## Một consumer (Single Consumer)

Ví dụ Java cơ bản sau sẽ nhận tối đa 10 message chưa được ack cùng lúc:

```java
Channel channel = ...;
Consumer consumer = ...;
channel.basicQos(10); // Per consumer limit
channel.basicConsume("my-queue", false, consumer);
```

Giá trị `0` được coi là vô hạn, cho phép số message chưa được ack tùy ý.

```java
Channel channel = ...;
Consumer consumer = ...;
channel.basicQos(0); // No limit for this consumer
channel.basicConsume("my-queue", false, consumer);
```

<a id="independent-consumers"></a>
## Các consumer độc lập (Independent Consumers)

Ví dụ này khởi động hai consumer trên cùng một channel. Mỗi consumer nhận độc lập tối đa 10 message chưa được ack cùng lúc:

```java
Channel channel = ...;
Consumer consumer1 = ...;
Consumer consumer2 = ...;
channel.basicQos(10); // Per consumer limit
channel.basicConsume("my-queue1", false, consumer1);
channel.basicConsume("my-queue2", false, consumer2);
```

<a id="sharing-the-limit"></a>
## Nhiều consumer dùng chung giới hạn (Multiple Consumers Sharing the Limit)

Prefetch QoS toàn cục (theo channel) đã [bị deprecated](https://www.rabbitmq.com/docs/deprecated-features) và mặc định bị tắt từ RabbitMQ 4.3. Hãy dùng prefetch theo từng consumer. Ví dụ sau chỉ áp dụng khi tính năng deprecated này được cho phép một cách tường minh.

Đặc tả AMQP 0-9-1 không giải thích điều gì xảy ra nếu bạn gọi `basic.qos` nhiều lần với giá trị `global` khác nhau. RabbitMQ hiểu rằng hai giới hạn prefetch cần được áp dụng độc lập với nhau; consumer chỉ nhận message mới khi chưa chạm tới giới hạn nào về số message chưa được ack.

Ví dụ:

```java
Channel channel = ...;
Consumer consumer1 = ...;
Consumer consumer2 = ...;
channel.basicQos(10, false); // Per consumer limit
channel.basicQos(15, true);  // Per channel limit
channel.basicConsume("my-queue1", false, consumer1);
channel.basicConsume("my-queue2", false, consumer2);
```

Hai consumer này cộng lại chỉ có tối đa 15 message chưa được ack, và mỗi consumer tối đa 10 message. Cách này chậm hơn các ví dụ trên, do tốn thêm chi phí phối hợp giữa channel và các queue để áp dụng giới hạn toàn cục.

<a id="default-limit"></a>
## Prefetch mặc định có thể cấu hình (Configurable Default Prefetch)

RabbitMQ có thể dùng một giá trị prefetch mặc định, áp dụng khi consumer không chỉ định. Giá trị này được cấu hình qua `rabbit.default_consumer_prefetch` trong [file cấu hình nâng cao](../../how-to-manage-rabbitmq/02-configuration/02-00-configure.md#advanced-config-file):

```erlang
%% advanced.config file
[
 {rabbit, [
       {default_consumer_prefetch, {false,250}}
     ]
 }
].
```

# Chặn message bằng interceptor (Intercepting Messages)

> Nguồn: <https://www.rabbitmq.com/docs/message-interceptors>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="overview"></a>
## Tổng quan (Overview)

RabbitMQ có một cơ chế chung để chặn (intercept) message trên broker, tức là xen vào xử lý message trên đường đi. Việc chặn có thể diễn ra ở hai giai đoạn:
1. **Message đi vào** – bị chặn khi message vào RabbitMQ, ngay trước khi được định tuyến tới [queue](../03-queues/03-00-queues.md).
2. **Message đi ra** – bị chặn khi RabbitMQ giao message tới client, ngay trước khi được [chuyển đổi](./07-03-conversions.md) sang giao thức đích.

Interceptor được thực thi bởi một trong các [Erlang process](https://www.erlang.org/doc/system/ref_man_processes.html) sau:
* Session AMQP 1.0
* [Channel](../05-channels-and-reliability/05-00-channels.md) AMQP 0.9.1
* Connection MQTT

Message gửi qua [giao thức RabbitMQ Streams](https://github.com/rabbitmq/rabbitmq-server/blob/main/deps/rabbitmq_stream/docs/PROTOCOL.adoc) không bị chặn.

Message interceptor là một [Erlang module](https://www.erlang.org/doc/system/modules.html) hiện thực behaviour [rabbit_msg_interceptor](https://github.com/rabbitmq/rabbitmq-server/blob/main/deps/rabbit/src/rabbit_msg_interceptor.erl). Interceptor làm gì hoàn toàn tùy vào phần hiện thực của nó: có thể kiểm tra metadata của message, thêm annotation, hoặc thực hiện tác vụ phụ bất kỳ.

Có thể phát triển interceptor tùy chỉnh và tích hợp qua [plugin](../06-plugins/06-00-plugins.md).

RabbitMQ có sẵn một số message interceptor. Dưới đây là ví dụ cấu hình chúng bằng file [rabbitmq.conf](../../how-to-manage-rabbitmq/02-configuration/02-00-configure.md#config-file).

<a id="incoming-message-interceptors"></a>
## Interceptor cho message đi vào (Incoming Message Interceptors)

### Timestamp (Timestamp)

Interceptor này thêm timestamp vào mỗi message đi vào:

```ini
message_interceptors.incoming.set_header_timestamp.overwrite = true
```

* Client AMQP 1.0 và Streams nhận được message annotation `x-opt-rabbitmq-received-time` (timestamp tính bằng mili giây kể từ 1/1/1970 UTC).
* Client AMQP 0.9.1 nhận được:
    * header `timestamp_in_ms` (mili giây), để tương thích với [Message Timestamp Plugin](https://github.com/rabbitmq/rabbitmq-message-timestamp) trước đây
    * thuộc tính `timestamp` (giây)

Để giữ nguyên header `timestamp_in_ms` đã có, đặt `overwrite` là `false`:

```ini
message_interceptors.incoming.set_header_timestamp.overwrite = false
```

### Node định tuyến (Routing Node)

Interceptor này thêm message annotation `x-routed-by`, cho biết [node](../../how-to-manage-rabbitmq/07-clustering/07-01-clustering.md#node-names) RabbitMQ nào đã nhận và định tuyến message:

```ini
message_interceptors.incoming.set_header_routing_node.overwrite = true
```

Đặt `overwrite` là `false` để giữ nguyên giá trị đã có:

```ini
message_interceptors.incoming.set_header_routing_node.overwrite = false
```

### Client ID của MQTT (MQTT client ID)

Nếu bật [MQTT plugin](../06-plugins/06-11-mqtt.md), RabbitMQ có thể gắn [client ID](https://docs.oasis-open.org/mqtt/mqtt/v5.0/os/mqtt-v5.0-os.html#_Toc3901059) của client MQTT đã publish vào message đi vào. Việc này được thực hiện bằng cách thêm message annotation với khóa `x-opt-mqtt-client-id`.

```init
mqtt.message_interceptors.incoming.set_client_id_annotation.enabled = true
```

Consumer AMQP 1.0, AMQP 0.9.1 và Streams thấy được annotation này. Tuy nhiên, client MQTT sẽ không nhận được, vì đặc tả MQTT không cho phép broker tùy ý thêm annotation.

<a id="outgoing-message-interceptors"></a>
## Interceptor cho message đi ra (Outgoing Message Interceptors)

### Timestamp (Timestamp)

Interceptor này gắn timestamp vào message khi message được gửi tới client:

```ini
message_interceptors.outgoing.timestamp.enabled = true
```

Khóa của annotation là `x-opt-rabbitmq-sent-time`, giá trị là timestamp tính bằng mili giây kể từ 1/1/1970 UTC.

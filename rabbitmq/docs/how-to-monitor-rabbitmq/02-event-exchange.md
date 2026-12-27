# Event Exchange Plugin (Event Exchange Plugin)

> Nguồn: <https://www.rabbitmq.com/docs/event-exchange>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="overview"></a>
## Tổng quan (Overview)

Connection của client, queue, consumer và các phần khác của hệ thống tạo ra [sự kiện](../how-to-manage-rabbitmq/02-configuration/02-02-logging.md#internal-events). Ví dụ, khi một connection được tạo, sự kiện `connection.created` được phát. Khi connection đóng hoặc gặp sự cố, sự kiện `connection.closed` được phát.

Các dịch vụ [giám sát](./monitoring.md) và kiểm toán có thể muốn quan sát các sự kiện này. RabbitMQ có một cơ chế tối giản để thông báo sự kiện, có thể cung cấp cho client RabbitMQ bằng plugin `rabbitmq_event_exchange`.

Plugin không cần cấu hình, chỉ cần bật nó:

```bash
rabbitmq-plugins enable rabbitmq_event_exchange
```

<a id="consuming-internal-events"></a>
## Tiêu thụ sự kiện nội bộ (Consuming Internal Events)

[rabbitmq_event_exchange](https://github.com/rabbitmq/rabbitmq-server/tree/main/deps/rabbitmq_event_exchange) là plugin tiêu thụ các sự kiện nội bộ của RabbitMQ và publish lại chúng tới một [topic exchange](../how-to-use-rabbitmq/01-publishing-messages/01-01-exchanges.md) tên `amq.rabbitmq.event`, nhờ đó cung cấp các sự kiện này cho ứng dụng client. Để tiêu thụ sự kiện, ứng dụng cần declare một queue và bind nó với exchange `amq.rabbitmq.event`.

Theo mặc định, plugin declare topic exchange `amq.rabbitmq.event` trong virtual host mặc định (`/`). Mọi sự kiện được publish tới exchange này với routing key (topic) như `exchange.created`, `binding.deleted`, v.v. Vì vậy ứng dụng có thể chỉ tiêu thụ các sự kiện liên quan. Ví dụ, để đăng ký mọi sự kiện về user (như `user.created`, `user.authentication.failure`, v.v.), tạo một binding có routing (binding) key `user.#`.

Exchange này hoạt động tương tự `amq.rabbitmq.log`: mọi thứ đều được publish vào đó. Nếu không thể tin cậy giao các sự kiện được publish cho user của ứng dụng, đừng [cấp](../how-to-manage-rabbitmq/03-authentication-and-authorization/03-00-access-control.md) cho nó quyền `read` trên exchange `amq.rabbitmq.event`.

> **Quan trọng (important)**
>
> Mọi message do cơ chế sự kiện nội bộ publish luôn có body rỗng. Các thuộc tính liên quan của sự kiện được truyền trong metadata của message.

Mỗi sự kiện có nhiều property đi kèm. Theo mặc định, plugin publish nội bộ message AMQP 0.9.1 với property của sự kiện được chuyển thành header của message AMQP 0.9.1. Có thể tùy chọn cấu hình plugin publish nội bộ message AMQP 1.0 với property của sự kiện được chuyển thành [message-annotations](https://docs.oasis-open.org/amqp/core/v1.0/os/amqp-core-messaging-v1.0-os.html#type-message-annotations) của AMQP 1.0, bằng cách đặt như sau trong [rabbitmq.conf](../how-to-manage-rabbitmq/02-configuration/02-00-configure.md#config-file):

``` ini
event_exchange.protocol = amqp_1_0
```

Mọi message do cơ chế sự kiện nội bộ publish luôn có body rỗng. Các thuộc tính liên quan của sự kiện được truyền trong metadata của message.

Vì plugin đặt property của sự kiện thành header AMQP 0.9.1 hoặc message-annotations AMQP 1.0, ứng dụng client có thể tùy chọn chỉ đăng ký các property cụ thể của sự kiện (ví dụ mọi sự kiện phát ra cho một user cụ thể). Làm được điều này bằng cách bind một queue với một [headers exchange](https://www.rabbitmq.com/tutorials/amqp-concepts#exchange-headers), và bind headers exchange đó với topic exchange `amq.rabbitmq.event`.

<a id="plugin-configuration"></a>
## Cấu hình plugin (Plugin Configuration)

Theo mặc định, plugin `rabbitmq_event_exchange` dùng cấu hình sau:

``` ini
event_exchange.vhost = /
event_exchange.protocol = amqp_0_9_1
```

Để chuyển plugin sang publish sự kiện ở định dạng AMQP 1.0, dùng

``` ini
event_exchange.vhost = /
event_exchange.protocol = amqp_1_0
```

<a id="usage-guidelines"></a>
## Hướng dẫn sử dụng (Usage Guidelines)

> **Quan trọng (important)**
>
> Trong phần lớn trường hợp, đặt [giới hạn độ dài tối đa](../how-to-use-rabbitmq/03-queues/03-04-maxlength.md) vài nghìn cho các queue dùng để tiêu thụ những sự kiện này sẽ ngăn việc dùng tài nguyên không cần thiết.

Event exchange plugin thường được dùng để kiểm toán các sự kiện nội bộ. Ứng dụng có thể bind một queue, một stream, hoặc một tập queue (hay stream) với exchange này và lưu lịch sử các sự kiện đã tạo. Vì vậy có thể xem exchange đặc biệt này là một dạng log có cấu trúc.

Một đợt tăng vọt số connection vào, connection churn, channel churn hoặc queue churn sẽ tạo ra rất nhiều sự kiện. Trong môi trường mà consumer trên queue sự kiện nội bộ có thể vắng mặt lâu, queue có thể tích lũy lượng tồn đọng đáng kể.

Trong phần lớn trường hợp, đặt [giới hạn độ dài tối đa](../how-to-use-rabbitmq/03-queues/03-04-maxlength.md) vài nghìn cho các queue dùng để tiêu thụ những sự kiện này sẽ ngăn việc dùng tài nguyên không cần thiết.

<a id="events"></a>
## Các sự kiện (Events)

Các sự kiện mà plugin này publish, gồm cả routing key (topic) của chúng, được mô tả [ở đây](../how-to-manage-rabbitmq/02-configuration/02-02-logging.md#internal-events).

<a id="example"></a>
## Ví dụ (Example)

Có một [consumer ví dụ bằng Java tiêu thụ sự kiện nội bộ](https://github.com/rabbitmq/rabbitmq-server/tree/main/deps/rabbitmq_event_exchange/examples/java).

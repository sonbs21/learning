# Thông báo hủy consumer (Consumer Cancel Notification)

> Nguồn: <https://www.rabbitmq.com/docs/consumer-cancel>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="overview"></a>
## Tổng quan (Overview)

Khi một channel đang tiêu thụ từ queue, có nhiều lý do khiến việc tiêu thụ dừng lại. Một lý do hiển nhiên là client gọi `basic.cancel` trên cùng channel: consumer bị hủy và server trả lời bằng `basic.cancel-ok`. Những sự kiện khác, như queue bị xóa hoặc, trong cluster, node chứa queue bị lỗi, cũng khiến việc tiêu thụ bị hủy, nhưng channel của client không được thông báo. Điều này thường gây bất tiện.

Để giải quyết, RabbitMQ đưa vào một phần mở rộng: broker gửi `basic.cancel` cho client khi consumer bị hủy ngoài dự kiến như vậy. Nó không được gửi khi broker nhận `basic.cancel` từ client. Mặc định, client AMQP 0-9-1 không chờ đợi việc nhận `basic.cancel` bất đồng bộ từ broker. Vì vậy, để bật hành vi này, client phải đưa ra bảng `capabilities` trong `client-properties`, trong đó có khóa `consumer_cancel_notify` với giá trị boolean `true`. Xem chi tiết ở [phần capabilities](../07-protocols/07-02-connections.md#capabilities).

Các client được hỗ trợ mặc định khai báo khả năng này với broker, nên sẽ được broker gửi phương thức `basic.cancel` bất đồng bộ và chuyển nó tới callback của consumer. Ví dụ, trong Java client, interface `Consumer` có callback `handleCancel`, có thể ghi đè bằng cách kế thừa lớp `DefaultConsumer`:

```java
channel.queueDeclare(queue, false, true, false, null);
Consumer consumer = new DefaultConsumer(channel) {
    @Override
    public void handleCancel(String consumerTag) throws IOException {
        // consumer has been cancelled unexpectedly
    }
};
channel.basicConsume(queue, consumer);
```

Việc client gọi `basic.cancel` cho một consumer đã bị hủy ngoài dự kiến (ví dụ do queue bị xóa) không phải là lỗi. Theo định nghĩa, có thể xảy ra race giữa lúc client gọi `basic.cancel` và lúc broker gửi thông báo bất đồng bộ. Trong trường hợp đó, broker không báo lỗi khi nhận `basic.cancel` mà vẫn trả lời `basic.cancel-ok` như bình thường.

<a id="replication"></a>
### Hủy consumer và queue có nhân bản (Consumer Cancellation and Replicated Queues)

Client hỗ trợ thông báo hủy consumer luôn được báo khi queue bị xóa hoặc trở nên không khả dụng. Consumer có thể yêu cầu được hủy khi leader của một queue có nhân bản thay đổi.

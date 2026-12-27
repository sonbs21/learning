# Độ ưu tiên của consumer (Consumer Priorities)

> Nguồn: <https://www.rabbitmq.com/docs/consumer-priority>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="overview"></a>
## Tổng quan (Overview)

Độ ưu tiên của consumer giúp bảo đảm consumer ưu tiên cao nhận message khi chúng đang hoạt động. Message chỉ tới consumer ưu tiên thấp hơn khi các consumer ưu tiên cao bị chặn.

Bình thường, các consumer hoạt động kết nối tới một queue nhận message theo kiểu round-robin. Khi dùng độ ưu tiên, nếu có nhiều consumer hoạt động cùng mức ưu tiên cao, message được giao theo kiểu round-robin giữa chúng.

<a id="definitions"></a>
## Định nghĩa consumer hoạt động (Definition of Active Consumers)

Các đoạn trên nói consumer đang *hoạt động* (active) hoặc *bị chặn* (blocked). Tại bất kỳ thời điểm nào, một consumer ở một trong hai trạng thái đó. Consumer hoạt động là consumer có thể nhận message mà không phải chờ. Consumer bị chặn khi không thể nhận message, vì channel của nó đã đạt số message chưa được ack tối đa sau khi gọi `basic.qos`, hoặc đơn giản là do nghẽn mạng.

Do đó, với mỗi queue, ít nhất một trong ba điều sau phải đúng:

1. Không có consumer hoạt động nào
2. Queue trống
3. Queue đang bận giao message cho consumer

Lưu ý rằng consumer có thể chuyển qua lại giữa hoạt động và bị chặn nhiều lần mỗi giây. Vì vậy RabbitMQ không hiển thị consumer đang hoạt động hay bị chặn qua management plugin hoặc [rabbitmqctl](../../how-to-manage-rabbitmq/01-cli/01-00-cli.md).

Khi dùng độ ưu tiên, bạn có thể kỳ vọng các consumer ưu tiên cao nhất nhận mọi message cho tới khi bị chặn, lúc đó consumer ưu tiên thấp hơn bắt đầu nhận một phần. Điều quan trọng cần hiểu là RabbitMQ vẫn ưu tiên việc giao message: nó không chờ một consumer ưu tiên cao đang bị chặn được bỏ chặn nếu có sẵn consumer hoạt động với ưu tiên thấp hơn.

<a id="how-to-use"></a>
## Cách dùng độ ưu tiên của consumer (Using Consumer Priorities)

Đặt đối số `x-priority` trong phương thức `basic.consume` là một số nguyên. Consumer không chỉ định giá trị có độ ưu tiên 0. Số lớn hơn nghĩa là ưu tiên cao hơn, và có thể dùng cả số dương lẫn số âm.

Ví dụ (bằng Java):

```java
Channel channel = ...;
Consumer consumer = ...;
Map<String, Object> args = new HashMap<String, Object>();
args.put("x-priority", 10);
channel.basicConsume("my-queue", false, args, consumer);
```

Đoạn code này tạo một consumer mới với độ ưu tiên 10.

# Phân phối do bên gửi chọn (Sender-selected Distribution)

> Nguồn: <https://www.rabbitmq.com/docs/sender-selected>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

Publisher AMQP có thể tùy chọn gửi một message với **nhiều** routing key. Khi định tuyến, RabbitMQ xét tất cả routing key có trong header của message.

Ví dụ, nếu publisher AMQP gửi message có nhiều routing key tới [default exchange](https://www.rabbitmq.com/tutorials/amqp-concepts#exchange-default), mỗi routing key đại diện cho một tên queue, và RabbitMQ định tuyến message tới mọi queue được chỉ định.

Một ví dụ khác: nếu publisher AMQP gửi message có nhiều routing key tới [topic exchange](https://www.rabbitmq.com/tutorials/amqp-concepts#exchange-topic), mỗi routing key đại diện cho một topic.

Đưa nhiều routing key vào message giúp nó được định tuyến tới nhiều queue hơn, tùy cách các queue được bind với exchange. RabbitMQ kết thúc message với kết quả [accepted](../07-protocols/07-01-amqp.md#outcomes) nếu message được định tuyến tới ít nhất một queue và mọi queue đó đều xác nhận đã nhận. Nói cách khác, RabbitMQ chấp nhận message ngay cả khi chỉ một phần routing key được định tuyến thành công.

## AMQP 1.0

Để dùng nhiều routing key trong AMQP 1.0, publisher đặt một [message annotation](https://docs.oasis-open.org/amqp/core/v1.0/os/amqp-core-messaging-v1.0-os.html#type-message-annotations) với khóa `x-cc` và giá trị là một [list](https://docs.oasis-open.org/amqp/core/v1.0/os/amqp-core-types-v1.0-os.html#type-list) các [string](https://docs.oasis-open.org/amqp/core/v1.0/os/amqp-core-types-v1.0-os.html#type-string). Mỗi chuỗi trong list là một routing key bổ sung.

Các routing key "CC" này được dùng thêm bên cạnh routing key có trong chuỗi [địa chỉ AMQP](../07-protocols/07-01-amqp.md#target-address-v2).

## AMQP 0.9.1

Để dùng nhiều routing key trong AMQP 0.9.1, publisher đặt các khóa header "CC" và "BCC". Cách này giống việc ghi nhiều người nhận ở trường "CC" hoặc "BCC" của email. Giá trị của "CC" và "BCC" phải là mảng chuỗi (giá trị `longstr`).

Message được định tuyến bằng cả routing key truyền làm tham số cho phương thức `basic.publish` lẫn các routing key trong header "CC" và "BCC". Khóa "BCC" cùng giá trị của nó bị xóa khỏi message trước khi giao, nhờ đó giữ được một mức bảo mật nhất định giữa các consumer.

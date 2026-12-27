# Thông báo xác thực thất bại (Authentication Failure Notifications)

> Nguồn: <https://www.rabbitmq.com/docs/auth-notification>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="overview"></a>
## Tổng quan (Overview)

AMQP 0-9-1 yêu cầu broker đóng connection TCP nếu xác thực thất bại khi thiết lập connection. Điều này khiến client khó phân biệt xác thực thất bại với gián đoạn mạng thật sự ở giai đoạn đầu của việc thiết lập connection.

RabbitMQ cung cấp thông báo xác thực thất bại tường minh cho các client quảng bá rằng chúng có khả năng nhận thông báo như vậy.

<a id="usage"></a>
## Cách hoạt động (How it Works)

Broker báo lỗi khác nhau tùy theo có [capability](../../how-to-use-rabbitmq/07-protocols/07-02-connections.md#capabilities) `authentication_failure_close` hay không. Nếu không có, xác thực thất bại được báo theo cách cũ: đóng đột ngột connection mạng. Nếu có, broker gửi cho client lệnh `connection.close` với lý do `ACCESS_REFUSED`. Trong cả hai trường hợp, broker đều [tạo mục log](../02-configuration/02-02-logging.md#connection-lifecycle-events) cho lần xác thực thất bại.

# Các phần mở rộng của giao thức AMQP 0-9-1 (AMQP 0-9-1 Protocol Extensions)

> Nguồn: <https://www.rabbitmq.com/docs/extensions>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="overview"></a>
## Tổng quan (Overview)

RabbitMQ hiện thực một số phần mở rộng của [đặc tả AMQP 0-9-1](https://github.com/rabbitmq/amqp-0.9.1-spec/), được liệt kê trên trang này.

Một số phần mở rộng thêm các method (thao tác) giao thức mới; số khác dựa vào các điểm mở rộng có sẵn như [đối số tùy chọn của queue](../03-queues/03-00-queues.md#optional-arguments).

<a id="publishing"></a>
## Publish (Publishing)

 * [Publisher confirm](../05-channels-and-reliability/05-02-confirms.md) (còn gọi là publisher acknowledgement) là cách gọn nhẹ để biết khi nào RabbitMQ đã nhận trách nhiệm về message.
 * [Thông báo connection bị chặn](../01-publishing-messages/01-05-connection-blocked.md) cho phép client được báo khi connection bị chặn và được bỏ chặn.

<a id="consuming"></a>
## Tiêu thụ (Consuming)

 * [Thông báo hủy consumer](../02-consuming-messages/02-01-consumer-cancel.md) cho consumer biết nó đã bị server hủy.
 * [`basic.nack`](../02-consuming-messages/02-04-nack.md) mở rộng `basic.reject` để hỗ trợ từ chối nhiều message cùng lúc.
 * [Độ ưu tiên của consumer](../02-consuming-messages/02-03-consumer-priority.md) cho phép gửi message tới consumer có độ ưu tiên cao hơn trước.
 * [Direct Reply-To](../01-publishing-messages/01-02-direct-reply-to.md) cho phép client RPC nhận câu trả lời mà không cần khai báo queue.

<a id="message-routing"></a>
## Định tuyến message (Message Routing)

 * [Binding giữa các exchange](../01-publishing-messages/01-06-e2e.md) cho phép message đi qua nhiều exchange để định tuyến linh hoạt hơn.
 * [Alternate exchange](../01-publishing-messages/01-07-ae.md) định tuyến những message mà nếu không có nó thì không định tuyến được.
 * [Phân phối do bên gửi chọn](../01-publishing-messages/01-08-sender-selected.md) cho phép publisher trực tiếp quyết định message được định tuyến tới đâu.

<a id="message-lifecycle"></a>
## Vòng đời của message (Message Lifecycle)

 * [TTL message theo queue](../03-queues/03-03-ttl.md#per-queue-message-ttl) quyết định message chưa được tiêu thụ có thể nằm trong queue bao lâu trước khi bị tự động xóa.
 * [TTL theo từng message](../03-queues/03-03-ttl.md#per-message-ttl-in-publishers) quyết định TTL cho từng message.
 * [TTL của queue](../03-queues/03-03-ttl.md#queue-ttl) quyết định queue không được dùng có thể tồn tại bao lâu trước khi bị tự động xóa.
 * [Dead letter exchange](../03-queues/03-06-dlx.md) bảo đảm message được định tuyến lại khi bị từ chối hoặc hết hạn.
 * [Giới hạn độ dài queue](../03-queues/03-04-maxlength.md) cho phép đặt độ dài tối đa của queue.
 * [Priority queue](../03-queues/03-07-priority.md) hỗ trợ trường priority của message (theo cách hơi khác).

<a id="authentication-and-identity"></a>
## Xác thực và danh tính (Authentication and Identity)

 * Thuộc tính message [User-ID](../01-publishing-messages/01-09-validated-user-id.md) được server kiểm tra.
 * Client công bố capability phù hợp có thể nhận [thông báo xác thực thất bại](../../how-to-manage-rabbitmq/03-authentication-and-authorization/03-16-auth-notification.md) tường minh từ broker.
 * `update-secret` để gia hạn thông tin đăng nhập cho connection đang hoạt động, khi thông tin đăng nhập đó có thể hết hạn.

<a id="amqp-0-9-1-spec-differences"></a>
## Khác biệt so với đặc tả AMQP 0-9-1 (AMQP 0-9-1 Spec Differences)

Một số tính năng có trong AMQP 0-8 đã bị phản đối trong AMQP 0-9-1. Chúng tôi đã bỏ việc phản đối với một vài tính năng trong số đó và đưa vào một vài thay đổi hành vi nhỏ giúp sản phẩm dễ dùng hơn. Xem trang [khác biệt so với đặc tả](https://www.rabbitmq.com/docs/spec-differences).

Ngoài ra còn có [trang đính chính AMQP 0-9-1](https://www.rabbitmq.com/amqp-0-9-1-errata).

> *Ghi chú của người dịch:* ở trang gốc, câu cuối bị cắt dở ("…which explains how various"), nên ở đây chỉ dịch phần có nội dung.

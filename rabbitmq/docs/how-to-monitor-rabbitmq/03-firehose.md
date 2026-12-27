# Firehose Tracer (Firehose Tracer)

> Nguồn: <https://www.rabbitmq.com/docs/firehose>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="overview"></a>
## Tổng quan (Overview)

Đôi khi, trong lúc phát triển hoặc gỡ lỗi, sẽ hữu ích nếu thấy được mọi message được publish và mọi message được giao. RabbitMQ có tính năng "firehose", trong đó quản trị viên có thể bật (theo từng node, từng vhost) một exchange để nhận bản sao các thông báo publish và thông báo giao.

Các thông báo này gần với điều đang diễn ra trên đường truyền, ví dụ bạn sẽ thấy các message chưa được ack.

Khi tính năng bị tắt, nó không ảnh hưởng gì tới hiệu năng; khi bật, hiệu năng sẽ giảm đôi chút do có thêm message được tạo ra và định tuyến.

<a id="enabling"></a>
## Bật firehose (Turning on firehose)

Trước khi bật tính năng, hãy quyết định bật cho node nào và vhost nào. Các ví dụ sau giả định vhost mặc định, "`/`", và node mặc định "`rabbit@(hostname)`". Dùng đối số `-n` để chỉ định node khác, và đối số `-p` để chỉ định vhost khác.

Tiếp theo, trong vhost đã chọn, declare các queue, bind chúng với topic exchange `amq.rabbitmq.trace`, và bắt đầu tiêu thụ.

Cuối cùng, bật firehose tracing bằng

```bash
rabbitmqctl trace_on -p [virtual host]
```

<a id="disabling"></a>
## Tắt firehose (Turn off firehose)

Để tắt Firehose, chạy

```bash
rabbitmqctl trace_off -p [virtual host]
```

Đừng quên dọn các queue đã dùng để tiêu thụ sự kiện từ Firehose.

Lưu ý trạng thái firehose không được lưu bền vững; nó mặc định là tắt khi server khởi động.

<a id="format"></a>
## Định dạng message sự kiện của Firehose (Firehose Event Message Format)

Firehose publish message tới topic exchange `amq.rabbitmq.trace`. Trong phần này, chúng tôi gọi các message được tiêu thụ và xem xét qua cơ chế Firehose là "message được trace".

Routing key của message được trace sẽ là "`publish.{exchangename}`" (với message đi vào node) hoặc "`deliver.{queuename}`" (với message được giao cho consumer).

Header của message được trace chứa metadata về message gốc:

| Header | Kiểu | Mô tả |
|---|---|---|
| exchange_name | longstr | tên exchange mà message được publish tới |
| routing_keys | array | routing key cộng nội dung của [header `CC` và `BCC`](../how-to-use-rabbitmq/01-publishing-messages/01-08-sender-selected.md) |
| properties | table | content property (metadata của message) |
| node | longstr | node Erlang nơi message trace được tạo |
| redelivered | signedint | message có được đặt cờ redelivered không (chỉ với message rời broker) |

Body của message được trace tương ứng với body của message gốc.

<a id="tracing-plugin"></a>
## Tracing plugin (Tracing plugin)

[Plugin](../how-to-use-rabbitmq/06-plugins/06-00-plugins.md) `rabbitmq_tracing` xây trên tracer và cung cấp giao diện đồ họa để bắt các message được trace và ghi chúng vào file log ở định dạng văn bản hoặc JSON.

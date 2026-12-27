# Giới hạn độ dài queue (Queue Length Limit)

> Nguồn: <https://www.rabbitmq.com/docs/maxlength>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="overview"></a>
## Tổng quan (Overview)

Bạn có thể đặt độ dài tối đa cho [queue](./03-00-queues.md). Giới hạn này có thể là số message, số byte (tổng độ dài body của mọi message, không tính thuộc tính và chi phí phụ), hoặc cả hai.

Để đặt độ dài tối đa (loại nào cũng được), bạn có thể dùng [policy](../../how-to-manage-rabbitmq/04-policies-and-parameters/04-01-policies.md) (rất khuyến nghị), hoặc để client dùng [đối số tùy chọn của queue](./03-00-queues.md#optional-arguments). Nếu độ dài tối đa được định nghĩa bằng cả hai cách, tức cả policy và đối số, giá trị nhỏ hơn được dùng.

Cũng có thể cấu hình độ dài queue bằng [operator policy](../../how-to-manage-rabbitmq/04-policies-and-parameters/04-01-policies.md#operator-policies).

Với classic queue, chỉ message ở trạng thái **ready** được tính vào giới hạn. Quorum queue còn tính cả message bị trì hoãn (gồm cả thử lại có trì hoãn) và message đang chờ dead-letter kiểu at-least-once. [Message chưa được consumer ack](../05-channels-and-reliability/05-02-confirms.md) không được tính vào giới hạn.

Có thể xem số message **ready** và dung lượng của chúng tính bằng byte qua `messages_ready` và `message_bytes_ready` trong kết quả của `rabbitmqctl list_queues`, cũng như qua các trường có tên tương tự trong management UI và phản hồi của HTTP API.

<a id="default-behaviour"></a>
## Hành vi mặc định khi chạm giới hạn (Default Max Queue Length Limit Behaviour)

Khi có đặt độ dài hoặc kích thước tối đa và giới hạn bị chạm tới, hành vi mặc định của RabbitMQ là loại bỏ hoặc [dead-letter](./03-06-dlx.md) message từ đầu queue (tức những message cũ nhất). Để thay đổi hành vi này, dùng thiết lập `overflow` mô tả bên dưới.

<a id="overflow-behaviour"></a>
## Hành vi khi queue tràn (Queue Overflow Behaviour)

Dùng thiết lập `overflow` để cấu hình hành vi khi queue tràn. Nếu `overflow` là `reject-publish` hoặc `reject-publish-dlx`, những message mới publish gần nhất sẽ bị loại bỏ. Ngoài ra, nếu bật [publisher confirm](../05-channels-and-reliability/05-02-confirms.md#publisher-confirms), publisher được thông báo việc từ chối qua `basic.nack`. Nếu message được định tuyến tới nhiều queue và bị ít nhất một queue từ chối, channel báo cho publisher bằng `basic.nack`. Message vẫn được publish tới mọi queue khác có thể nhận nó. Khác biệt giữa `reject-publish` và `reject-publish-dlx` là `reject-publish-dlx` còn [dead-letter](./03-06-dlx.md) các message bị từ chối.

<a id="definition"></a>
## Đặt độ dài tối đa bằng policy (Define Max Queue Length Using a Policy)

Để chỉ định độ dài tối đa bằng policy, thêm khóa `max-length` và/hoặc `max-length-bytes` vào định nghĩa policy. Ví dụ:

**rabbitmqctl với bash**

```bash
rabbitmqctl set_policy my-pol "^one-meg$" \
  '{"max-length-bytes":1048576}' \
  --apply-to queues
```

**rabbitmqadmin với bash**

```bash
rabbitmqadmin policies declare \
    --name "my-pol" \
    --pattern "^one-meg$" \
    --definition '{"max-length-bytes":1048576}' \
    --apply-to "queues"
```

**rabbitmqctl với PowerShell**

```PowerShell
rabbitmqctl.bat set_policy my-pol "^one-meg$" ^
  "{""max-length-bytes"":1048576}" ^
  --apply-to queues
```

**rabbitmqadmin với PowerShell**

```PowerShell
rabbitmqadmin.exe policies declare ^
    --name "my-pol" ^
    --pattern "^one-meg$" ^
    --definition "{""max-length-bytes"":1048576}" ^
    --apply-to "queues"
```

Policy `my-pol` bảo đảm queue `one-meg` chứa không quá 1MiB dữ liệu message. Khi chạm giới hạn 1MiB, những message cũ nhất bị loại bỏ từ đầu queue.

Để định nghĩa hành vi khi tràn (loại message từ đầu queue hay từ chối message mới publish), thêm khóa `overflow` vào định nghĩa policy. Ví dụ:

**rabbitmqctl với bash**

```bash
rabbitmqctl set_policy my-pol "^two-messages$" \
  '{"max-length":2,"overflow":"reject-publish"}' \
  --apply-to queues
```

**rabbitmqadmin với bash**

```bash
rabbitmqadmin policies declare \
    --name "my-pol" \
    --pattern "^two-messages$" \
    --definition '{"max-length":2,"overflow":"reject-publish"}' \
    --apply-to "queues"
```

**rabbitmqctl với PowerShell**

```PowerShell
rabbitmqctl.bat set_policy my-pol "^two-messages$" ^
  "{""max-length"":2,""overflow"":""reject-publish""}" ^
  --apply-to queues
```

**rabbitmqadmin với PowerShell**

```PowerShell
rabbitmqadmin.exe policies declare ^
    --name "my-pol" ^
    --pattern "^two-messages$" ^
    --definition "{""max-length"":2,""overflow"":""reject-publish""}" ^
    --apply-to "queues"
```

Policy `my-pol` bảo đảm queue `two-messages` chứa không quá 2 message. Mọi message publish thêm sẽ nhận phản hồi `basic.nack`, chừng nào queue còn chứa 2 message và publisher confirm được bật.

Cũng có thể định nghĩa policy bằng management plugin, xem [tài liệu về policy](../../how-to-manage-rabbitmq/04-policies-and-parameters/04-01-policies.md) để biết thêm.

<a id="definition-using-x-args"></a>
## Đặt độ dài tối đa bằng x-arguments lúc khai báo (Define Max Queue Length Using x-arguments During Declaration)

Có thể đặt số message tối đa bằng đối số khai báo queue `x-max-length` với giá trị là số nguyên không âm.

Có thể đặt độ dài tối đa tính bằng byte bằng đối số khai báo queue `x-max-length-bytes` với giá trị là số nguyên không âm.

Nếu đặt cả hai, cả hai đều áp dụng; giới hạn nào chạm trước sẽ được thực thi.

Có thể đặt hành vi khi tràn bằng đối số khai báo queue `x-overflow` với giá trị chuỗi. Các giá trị có thể dùng là `drop-head` (mặc định), `reject-publish` hoặc `reject-publish-dlx`.

Ví dụ Java sau khai báo một queue có độ dài tối đa 10 message:

```java
Map<String, Object> args = new HashMap<String, Object>();
args.put("x-max-length", 10);
channel.queueDeclare("myqueue", false, false, false, args);
```

<a id="inspecting"></a>
## Kiểm tra giới hạn độ dài queue (Inspecting Queue Length Limits)

Để kiểm tra giới hạn đang có hiệu lực của queue, hãy xem [đối số tùy chọn](./03-00-queues.md#optional-arguments) và [policy đang có hiệu lực](../../how-to-manage-rabbitmq/04-policies-and-parameters/04-01-policies.md) của nó.

Có thể làm việc này bằng công cụ CLI hoặc management UI.

### Dùng công cụ CLI (Using CLI Tools)

**rabbitmqctl**

Có thể dùng `rabbitmqctl list_queues` để hiển thị đối số tùy chọn của queue và policy áp dụng cho nó, nếu có:

```bash
rabbitmqctl list_queues name durable arguments policy --formatter=pretty_table --silent
# => ┌──────────────┬─────────┬──────────────────────────────────────────────────────────────────────┬─────────┐
# => │ name         │ durable │ arguments                                                            │ policy  │
# => ├──────────────┼─────────┼──────────────────────────────────────────────────────────────────────┼─────────┤
# => │ qq.1         │ true    │ {<<"x-queue-type">>,longstr,<<"quorum">>}{<<"x-max-length">>,long,7} │         │
# => ├──────────────┼─────────┼──────────────────────────────────────────────────────────────────────┼─────────┤
# => │ limited.qq.3 │ true    │ {<<"x-queue-type">>,longstr,<<"quorum">>}                            │ limited │
# => ├──────────────┼─────────┼──────────────────────────────────────────────────────────────────────┼─────────┤
# => │ limited.cq.1 │ true    │ {<<"x-queue-type">>,longstr,<<"classic">>}                           │ limited │
# => ├──────────────┼─────────┼──────────────────────────────────────────────────────────────────────┼─────────┤
# => │ qq.2         │ true    │ {<<"x-queue-type">>,longstr,<<"quorum">>}                            │         │
# => └──────────────┴─────────┴──────────────────────────────────────────────────────────────────────┴─────────┘
```

Để biết policy định nghĩa những đối số nào, dùng `rabbitmqctl list_policies`:

```bash
rabbitmqctl list_policies --formatter=pretty_table --silent
# => ┌───────┬─────────┬────────────┬──────────┬───────────────────┬──────────┐
# => │ vhost │ name    │ pattern    │ apply-to │ definition        │ priority │
# => ├───────┼─────────┼────────────┼──────────┼───────────────────┼──────────┤
# => │ /     │ limited │ ^limited\. │ queues   │ {"max-length":11} │ 0        │
# => └───────┴─────────┴────────────┴──────────┴───────────────────┴──────────┘
```

**rabbitmqadmin**

Có thể dùng `rabbitmqadmin queues list` để hiển thị thông tin queue:

```bash
rabbitmqadmin queues list
# => ┌──────────────┬───────┬────────────┬─────────┬─────────┬─────────────────────────┐
# => │ name         │ vhost │ queue_type │ durable │ policy  │ arguments               │
# => ├──────────────┼───────┼────────────┼─────────┼─────────┼─────────────────────────┤
# => │ limited.cq.1 │ /     │ classic    │ true    │ limited │ x-queue-type: "classic" │
# => ├──────────────┼───────┼────────────┼─────────┼─────────┼─────────────────────────┤
# => │ limited.qq.3 │ /     │ quorum     │ true    │ limited │ x-queue-type: "quorum"  │
# => ├──────────────┼───────┼────────────┼─────────┼─────────┼─────────────────────────┤
# => │ qq.1         │ /     │ quorum     │ true    │         │ x-max-length: 7         │
# => │              │       │            │         │         │ x-queue-type: "quorum"  │
# => ├──────────────┼───────┼────────────┼─────────┼─────────┼─────────────────────────┤
# => │ qq.2         │ /     │ quorum     │ true    │         │ x-queue-type: "quorum"  │
# => └──────────────┴───────┴────────────┴─────────┴─────────┴─────────────────────────┘
```

Để biết policy định nghĩa những đối số nào, dùng `rabbitmqadmin policies list`:

```bash
rabbitmqadmin policies list
# => ┌─────────┬───────┬────────────┬──────────┬──────────┬────────────────┐
# => │ name    │ vhost │ pattern    │ apply_to │ priority │ definition     │
# => ├─────────┼───────┼────────────┼──────────┼──────────┼────────────────┤
# => │ limited │ /     │ ^limited\. │ queues   │ 0        │ max-length: 11 │
# => │         │       │            │          │          │                │
# => └─────────┴───────┴────────────┴──────────┴──────────┴────────────────┘
```

### Dùng management UI (Using the Management UI)

Cả đối số tùy chọn và policy đang có hiệu lực của queue đều xem được ở tab Queues hoặc trang riêng của từng queue:

![Policy có hiệu lực và đối số tùy chọn của queue trong management UI](https://raw.githubusercontent.com/rabbitmq/rabbitmq-website/main/docs/maxlength/max_length_queues_page.png)

Tên policy là một link dẫn tới trang định nghĩa policy, nơi bạn xem được các giới hạn:

![Policy có hiệu lực và đối số tùy chọn của queue trong management UI](https://raw.githubusercontent.com/rabbitmq/rabbitmq-website/main/docs/maxlength/max_length_policy_definition.png)

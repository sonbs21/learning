# Chuyển đổi thuộc tính giữa các giao thức (Inter-Protocol Property Conversions)

> Nguồn: <https://www.rabbitmq.com/docs/conversions>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="overview"></a>
## Tổng quan (Overview)

RabbitMQ là broker đa giao thức, hỗ trợ:
* [AMQP 1.0](https://docs.oasis-open.org/amqp/core/v1.0/os/amqp-core-overview-v1.0-os.html) (từ đây gọi là AMQP)
* [AMQP 0.9.1](https://www.rabbitmq.com/resources/specs/amqp0-9-1.pdf)
* [MQTT](https://docs.oasis-open.org/mqtt/mqtt/v5.0/mqtt-v5.0.html)
* [STOMP](https://stomp.github.io/)
* [RabbitMQ Streams](https://github.com/rabbitmq/rabbitmq-server/blob/main/deps/rabbitmq_stream/docs/PROTOCOL.adoc)

Message có thể dễ dàng được publish bằng giao thức này và tiêu thụ bằng giao thức khác. Điều đó đòi hỏi chuyển đổi định dạng dữ liệu giữa các giao thức. Trước RabbitMQ 3.13, mọi message publish tới RabbitMQ đều được chuyển sang một định dạng nội bộ dựa trên giao thức AMQP 0.9.1. Cách này thường gây ra những lần chuyển đổi không cần thiết và/hoặc làm dữ liệu kém trung thực.

Trong các phiên bản RabbitMQ hiện tại, cách làm đã thay đổi với các giao thức AMQP, AMQP 0.9.1 và MQTT: message luôn được lưu ở định dạng gốc và chỉ được chuyển đổi _nếu_ được tiêu thụ bằng giao thức khác với giao thức gốc. Ưu điểm là không mất thông tin riêng của giao thức khi giao thức gốc và giao thức tiêu thụ giống nhau.

Ngoại lệ duy nhất là [stream](../04-streams/04-00-streams.md): bất kể publish bằng giao thức nào, bên trong stream luôn lưu message dưới dạng dữ liệu mã hóa AMQP. Vì vậy, ví dụ khi publish bằng AMQP 0.9.1, sẽ có một lần chuyển đổi sang AMQP.

Mọi phép chuyển đổi đã được viết lại và chuẩn hóa. Tài liệu này ghi lại các quy tắc chuyển đổi được hiện thực, để lập trình viên có thể tra cứu và hiểu message của mình sẽ được biến đổi thế nào trong ứng dụng nhắn tin đa giao thức.

<a id="conventions"></a>
## Quy ước (Conventions)

`shortstr`: (điều kiện) một chuỗi nhỏ hơn 256 byte, chỉ chứa dữ liệu mã hóa UTF-8 hợp lệ và không có ký tự `NUL` (byte nhị phân bằng không).

`*`: đọc là "bất kỳ" (trường/kiểu, v.v.).

Các điều kiện được xét theo thứ tự viết. Ví dụ, `message_id` của AMQP có kiểu `utf8` và dài hơn 255 byte sẽ không thỏa điều kiện `shortstr` đầu tiên, rồi rơi xuống dòng kế tiếp. Nếu không có dòng nào khớp, dữ liệu sẽ không được chuyển đổi (nên ứng dụng tiêu thụ sẽ không có dữ liệu đó).

> *Ghi chú của người dịch:* trong các bảng dưới đây, ô trống ở các cột đích nghĩa là trường đó không được chuyển đổi. Tên phần, trường và kiểu được giữ nguyên tiếng Anh.

<a id="amqp-amqpl"></a>
## AMQP 1.0 -> AMQP 0.9.1 (AMQP 1.0 -> AMQP 0.9.1)

Chuyển đổi từ AMQP sang AMQP 0.9.1 diễn ra nếu message được tiêu thụ bằng AMQP 0.9.1 và message đó hoặc
* được publish bằng AMQP 1.0, hoặc
* được tiêu thụ từ stream.

| AMQP section | AMQP field | AMQP type | Điều kiện | AMQP 0.9.1 section | AMQP 0.9.1 Field | AMQP 0.9.1 Type | Ghi chú |
| --- | --- | --- | --- | --- | --- | --- | --- |
| header | durable | boolean |  | properties | delivery_mode | ubyte | 2 = bền vững, 1 = tạm thời |
| header | priority | ubyte |  | properties | priority | ubyte |  |
| header | ttl | milliseconds (uint) |  | properties | expiration | shortstr | mili giây được chuyển thành chuỗi |
| properties | message_id | utf8 | `shortstr` | properties | message_id | shortstr |  |
| properties | message_id | utf8 | > 256 byte | properties | headers, Key: x-message-id | longstr |  |
| properties | message_id | uuid (16 byte binary) |  | properties | message_id | shortstr | chuyển thành văn bản, ví dụ "_urn:uuid:550e8400-e29b-41d4-a716-446655440000_" |
| properties | message_id | ulong |  | properties | message_id | shortstr | chuyển thành văn bản |
| properties | message_id | binary |  | properties | headers, Key: x-message-id | binary |  |
| properties | user_id | binary | `shortstr` | properties | user_id | shortstr |  |
| properties | to | address |  |  |  |  |  |
| properties | subject | utf8 |  |  |  |  |  |
| properties | reply_to | address | `shortstr` | properties | reply_to | shortstr | Ví dụ: [địa chỉ AMQP 1.0 của RabbitMQ](./07-01-amqp.md#address-v2) `/queues/my-queue` được chuyển thành `my-queue` |
| properties | correlation_id | utf8 | `shortstr` | properties | correlation_id | shortstr |  |
| properties | correlation_id | utf8 | > 256 byte | properties | headers, Key: x-correlation-id | longstr |  |
| properties | correlation_id | uuid (16 byte binary) |  | properties | correlation_id | shortstr | chuyển thành dạng văn bản, ví dụ "urn:uuid:550e8400-e29b-41d4-a716-446655440000" |
| properties | correlation_id | ulong |  | properties | correlation_id | shortstr | chuyển thành dạng văn bản của số |
| properties | correlation_id | binary |  | properties | headers, Key: x-correlation-id | binary |  |
| properties | content_type | symbol |  | properties | content_type | shortstr |  |
| properties | content_encoding | symbol |  | properties | content_encoding | shortstr |  |
| properties | absolute_expiry_time | timestamp |  |  |  |  |  |
| properties | creation_time | timestamp |  | properties | timestamp | timestamp | chuyển sang giây |
| properties | group_id | utf8 | `shortstr` | properties | app_id | shortstr |  |
| properties | group_sequence | sequence-no |  |  |  |  |  |
| properties | reply_to_group_id | utf8 |  |  |  |  |  |
| application properties | \* | \* (xem phần chuyển đổi kiểu) | Key: `shortstr` | properties | headers | \* |  |
| message annotations | \* (symbol - x-cc\*) |  | Key: x-cc | properties | headers, Key: "CC" | longstr |  |
| message annotations | \* (symbol - x-\*) | \* (xem phần chuyển đổi kiểu) | Key: `shortstr` & x-* | properties | headers | \* | Thường là các header x- |
| data |  | data | một phần data duy nhất | payload |  | binary | dữ liệu nhị phân thuần lấy từ phần data |
| data (multiple) | \* | \* | nhiều phần data | payload |  | AMQP 1.0 encoded binary | properties.type sẽ được đặt là "amqp-1.0" |
| amqp.value | \* | \* |  | payload |  | AMQP 1.0 encoded binary | properties.type sẽ được đặt là "amqp-1.0" |
| amqp.sequence | \* | \* |  | payload |  | AMQP 1.0 encoded binary | properties.type sẽ được đặt là "amqp-1.0" |

<a id="amqp-amqpl-types"></a>
### Chuyển đổi kiểu (Type Conversions)

| AMQP 1.0 type | Điều kiện | AMQP 0.9.1 type | Ghi chú |
| --- | --- | --- | --- |
| utf8 (string) |  | longstr | RabbitMQ không hỗ trợ giá trị header kiểu shortstr, nên mọi đầu vào utf8 được chuyển thành longstr, trừ khi đó là một trường trong basic properties |
| binary |  | binary |  |
| long |  | long |  |
| ulong |  | long | có nguy cơ tràn số |
| ubyte |  | unsignedbyte |  |
| short |  | short |  |
| ushort |  | usignedshort |  |
| uint |  | unsignedint |  |
| int |  | signedint |  |
| double | không phải NaN hay Inf | double |  |
| float | không phải NaN hay Inf | float |  |
| decimal |  |  | Message annotation hoặc application property có giá trị kiểu decimal32, decimal64 hoặc decimal128 không được chuyển đổi |
| boolean |  | bool |  |
| timestamp |  | timestamp (seconds) | giá trị chia cho 1000 |
| byte |  | byte |  |
| null |  | void |  |
| list |  | array |  |
| map |  | table |  |
| symbol |  | longstr |  |

<a id="amqpl-amqp"></a>
## AMQP 0.9.1 -> AMQP 1.0 (AMQP 0.9.1 -> AMQP 1.0)

| AMQP 0.9.1 section | AMQP 0.9.1 field | AMQP 0.9.1 type | Điều kiện | AMQP 1.0 section | AMQP 1.0 Field | AMQP 1.0 Type | Ghi chú |
| --- | --- | --- | --- | --- | --- | --- | --- |
| basic properties | message_id | shortstr | urn uuid hợp lệ | properties | message_id | uuid |  |
| basic properties | message_id | shortstr |  | properties | message_id | utf8 |  |
| basic properties | correlation_id | shortstr | urn uuid hợp lệ | properties | correlation_id | uuid |  |
| basic properties | correlation_id | shortstr |  | properties | correlation_id | utf8 |  |
| basic properties | user_id | shortstr |  | properties | user_id | binary |  |
| basic properties | expiration | shortstr | nếu chuyển được sang kiểu số | header | ttl | uint |  |
| basic properties | type | shortstr |  | message annotations | x-basic-type | utf8 |  |
| basic properties | reply_to | shortstr |  | properties | reply_to | utf8 | Ví dụ: `my-queue` được chuyển thành [địa chỉ AMQP 1.0 của RabbitMQ](./07-01-amqp.md#address-v2) `/queues/my-queue` |
| basic properties | app_id | shortstr |  | properties | group-id | utf8 |  |
| basic properties | timestamp | timestamp (seconds) |  | properties | creation_time | timestamp | chuyển sang mili giây |
| basic properties | content-type | shortstr |  | properties | content-type | symbol |  |
| basic properties | content-encoding | shortstr |  | properties | content-encoding | symbol |  |
| basic properties | delivery-mode | octet |  | header | durable | boolean |  |
| basic properties | priority | octet |  | header | priority | ubyte |  |
| basic properties | headers | \* | Khóa bắt đầu bằng "x-" | message annotations | Key | \* | xem quy tắc chuyển đổi kiểu |
| basic properties | headers | table | Giá trị không phải array hay table | application properties | Key | \* | xem quy tắc chuyển đổi kiểu |
| basic properties | headers | table | Giá trị là array hoặc table | \- | \- | \- | không được chuyển đổi |
| payload | \- | binary |  | data | \- | data |  |

<a id="amqpl-amqp-types"></a>
### Chuyển đổi kiểu (Type Conversions)

| AMQP 0.9.1 type | Điều kiện | AMQP 1.0 type | Ghi chú |
| --- | --- | --- | --- |
| longstr | `shortstr` | utf8 | Đánh đổi giữa hiệu năng và độ chính xác |
| longstr |  | binary |  |
| long |  | long |  |
| ubyte |  | ubyte |  |
| short |  | short |  |
| ushort |  | ushort |  |
| uint |  | uint |  |
| int |  | int |  |
| double |  | double |  |
| float |  | float |  |
| bool |  | boolean |  |
| binary |  | binary |  |
| timestamp |  | timestamp | chuyển từ giây sang mili giây |
| byte |  | byte |  |
| void |  | null |  |
| array |  | list |  |
| table |  | map |  |
| table.key | header x-* | symbol |  |
| table.key |  | utf8 |  |
| table.value |  | \* | chuyển đổi theo chính bảng này |

<a id="mqtt-amqp"></a>
## MQTT 5.0 -> AMQP 1.0 (MQTT 5.0 -> AMQP 1.0)

| MQTT 5.0 Section | MQTT Field | MQTT 5.0 Type | Điều kiện | AMQP 1.0 Section | AMQP 1.0 Field | AMQP 1.0 Type | Ghi chú |
| --- | --- | --- | --- | --- | --- | --- | --- |
| Fixed Header | Dup | Bits |  |  |  |  | Không có ý nghĩa khi đặt vào header first-acquirer, vì cờ DUP chỉ áp dụng từ client tới server (việc tiêu thụ từ server tới client do cờ Redelivered gửi từ queue quyết định) |
| Fixed Header | QoS | Bits |  | header | durable | boolean | durable là true nếu QoS > 0 |
| Fixed Header | Retain | Bits |  |  |  |  |  |
| Variable Header | Payload Format Indicator | Bits |  |  |  |  | xem dòng "Payload" có điều kiện "Payload Format Indicator được đặt" |
| Variable Header | Message Expiry Interval | uint |  | header | ttl | milliseconds | giây sang mili giây |
| Variable Header | Topic Alias | ushort |  |  |  |  |  |
| Variable Header | Response Topic | utf8 |  | properties | reply_to | utf8 | Chuyển topic MQTT thành routing key AMQP (RK). Đặt địa chỉ reply-to là "/exchanges/" X "/" RK. |
| Variable Header | Correlation Data | binary | `urn:uuid` | properties | correlation_id | uuid |  |
| Variable Header | Correlation Data | binary |  | properties | correlation_id | binary |  |
| Variable Header | User Property | utf8 | Khóa bắt đầu bằng "x-" và là ASCII | message annotation |  | value: utf8 | Khóa có kiểu symbol |
|  |  |  | Khóa không bắt đầu bằng "x-" | application properties |  | value: utf8 | Khóa có kiểu utf8 |
| Variable Header | Subscription Identifier | uint |  |  |  |  |  |
| Variable Header | Content Type | utf8 | ASCII hợp lệ | properties | content_type | symbol | content type của MQTT là UTF-8, còn content type của AMQP 1.0 chỉ là ASCII |
| Payload |  |  | Payload Format Indicator không được đặt | data |  | data |  |
| Payload |  |  | Payload Format Indicator được đặt | amqp.value |  | utf8 | Nếu Payload Format Indicator được đặt, chuyển payload MQTT thành chuỗi (tức một phần AMQP value duy nhất), vì chuỗi AMQP được mã hóa UTF-8 |

<a id="mqtt-amqp-types"></a>
### Chuyển đổi kiểu (Type Conversions)

| MQTT 5.0 Type | Điều kiện | AMQP 1.0 Type | Ghi chú |
| --- | --- | --- | --- |
| Bits |  | boolean | chỉ một số cờ được chuyển đổi |
| ushort |  | ushort |  |
| uint |  | uint |  |
| utf8 |  | utf8 |  |
| binary data | utf8 | utf8 |  |
| binary data |  | binary |  |
| utf8 string pairs |  | map | loại khóa trùng nhưng giữ thứ tự |

<a id="mqtt-amqpl"></a>
## MQTT 5.0 -> AMQP 0.9.1 (MQTT 5.0 -> AMQP 0.9.1)

| MQTT 5.0 Section | MQTT 5.0 Field | MQTT 5.0 Type | Điều kiện | AMQP 0.9.1 Section | AMQP 0.9.1 Field | AMQP 0.9.1 Type | Ghi chú |
| --- | --- | --- | --- | --- | --- | --- | --- |
| Fixed Header | Dup | Bits |  |  |  |  | Không có ý nghĩa khi đặt vào trường redelivered của basic.deliver, vì cờ DUP chỉ áp dụng từ client tới server (việc tiêu thụ từ server tới client do cờ Redelivered gửi từ queue quyết định) |
| Fixed Header | QoS | Bits |  | properties | delivery_mode |  | QoS 0 ứng với delivery_mode 1; QoS 1 ứng với delivery_mode 2 |
| Fixed Header | Retain | Bits |  |  |  |  |  |
| Variable Header | Payload Format Indicator | Bits |  |  |  |  | content_encoding của AMQP 0.9.1 chỉ một kiểu mã hóa nội dung MIME, các giá trị hợp lệ được liệt kê ở `https://www.iana.org/assignments/http-parameters/http-parameters.xml`. Vì vậy content_encoding của AMQP 0.9.1 là thứ khác. Cách ánh xạ hợp nhất là `text/<subtype>; charset="utf-8` của content_type, nhưng `<subtype>` không được định nghĩa. Hơn nữa, property Content Type của MQTT 5.0 đã được định nghĩa. |
| Variable Header | Message Expiry Interval | uint |  | properties | expiration | shortstr | giây sang mili giây |
| Variable Header | Topic Alias | ushort |  |  |  |  |  |
| Variable Header | Response Topic | utf8 |  | properties | headers, Key: x-reply-to-topic | longstr | property reply_to của AMQP 0.9.1 chỉ tên queue, không phải tên topic |
| Variable Header | Correlation Data | binary | `shortstr` | properties | correlation_id | shortstr |  |
|  |  |  |  | properties | headers, Key: x-correlation-id | longstr |  |
| Variable Header | User Property | utf8 string pair | tên là `shortstr` | properties | headers | longstr | RabbitMQ không cho phép shortstr ở những chỗ như giá trị header. |
| Variable Header | Subscription Identifier | variable byte integer |  |  |  |  |  |
| Variable Header | Content Type | utf8 | `shortstr` | properties | content_type | shortstr |  |
| Payload |  |  |  | payload |  |  |  |

<a id="mqtt-amqpl-types"></a>
### Chuyển đổi kiểu (Type Conversions)

| MQTT 5.0 Type | Điều kiện | AMQP 0.9.1 Type | Ghi chú |
| --- | --- | --- | --- |
| Bits |  | Bits |  |
| ushort |  | ushort |  |
| uint |  | uint |  |
| utf8 | < 256 byte VÀ đích không phải header | shortstr | RabbitMQ không cho phép shortstr ở những chỗ như giá trị header. |
| utf8 | \>= 256 byte | longstr |  |
| binary | < 256 byte dữ liệu mã hóa UTF-8 | shortstr |  |
| binary | không phải UTF-8 hợp lệ hoặc >= 256 byte | longstr |  |
| utf8 pairs |  | table | Trong Field Table của AMQP 0.9.1, "trường trùng lặp là không hợp lệ". RabbitMQ sắp xếp các trường theo khóa. |

<a id="amqp-mqtt"></a>
## AMQP 1.0 -> MQTT 5.0 (AMQP 1.0 -> MQTT 5.0)

| AMQP 1.0 section | AMQP 1.0 field | AMQP 1.0 type | Điều kiện | MQTT 5.0 Section | MQTT 5.0 Field | MQTT 5.0 Type | Ghi chú |
| --- | --- | --- | --- | --- | --- | --- | --- |
| header | durable | boolean |  | Fixed Header | QoS | Bits | durable=true ứng với QoS 1; durable=false ứng với QoS 0 |
| properties | message_id | \* |  |  |  |  |  |
| properties | user_id | binary |  |  |  |  |  |
| properties | to | address |  |  |  |  |  |
| properties | subject | utf8 |  |  |  |  |  |
| properties | reply_to | address | "/exchanges/" X "/" RK, trong đó X khớp với mqtt.exchange | Variable Header | Response Topic | utf8 | Chuyển topic AMQP thành topic MQTT |
| properties | correlation_id | \* |  | Variable Header | Correlation Data | binary | chuyển sang nhị phân |
| properties | content_type | symbol |  | Variable Header | Content Type | utf8 |  |
| properties | content_encoding | symbol |  |  |  |  |  |
| properties | absolute_expiry_time | timestamp |  |  |  |  |  |
| properties | creation_time | timestamp |  |  |  |  |  |
| properties | group_id | utf8 |  |  |  |  |  |
| properties | group_sequence | sequence-no |  |  |  |  |  |
| properties | reply_to_group_id | utf8 |  |  |  |  |  |
| application properties | \* | \* | không phải array, list, map hay binary | User Properties |  | utf8 | Giá trị được chuyển thành dạng chuỗi |
| message annotations | \* | \* | chỉ các header x-, trừ header có giá trị array, list, map hoặc binary | User Properties |  | utf8 |  |
| data |  | data | một hoặc nhiều phần data | Payload |  | binary |  |
| data | \* | \* | một phần AMQP value kiểu binary | Payload |  | binary |  |
| data |  | amqp.value(utf8) | một phần AMQP value chuyển được sang UTF-8 | Payload |  | binary | Payload-Format-Indicator được đặt là 1 để client MQTT 5.0 phân tích được dạng văn bản của message và nhờ đó hiểu message. |
| data |  | \* | một phần AMQP value khác hoặc các phần amqp-sequence | Payload |  | binary | Mã hóa bằng hệ thống kiểu của AMQP và kèm Content Type `message/vnd.rabbitmq.amqp`. Content Type này chưa được đăng ký. |

<a id="amqpl-mqtt"></a>
## AMQP 0.9.1 -> MQTT 5.0 (AMQP 0.9.1 -> MQTT 5.0)

| AMQP 0.9.1 section | AMQP 0.9.1 field | AMQP 0.9.1 type | Điều kiện | MQTT 5.0 Section | MQTT 5.0 Field | MQTT 5.0 Type | Ghi chú |
| --- | --- | --- | --- | --- | --- | --- | --- |
| basic properties | message_id | shortstr |  |  |  |  |  |
| basic properties | correlation_id | shortstr |  | Variable Header | Correlation Data | binary |  |
| basic properties | user_id | shortstr |  |  |  |  |  |
| basic properties | expiration | shortstr |  | Variable Header | Message Expiry Interval | uint | chuyển từ mili giây sang giây |
| basic properties | type | shortstr |  |  |  |  |  |
| basic properties | reply_to | shortstr |  |  |  |  |  |
| basic properties | app_id | shortstr |  |  |  |  |  |
| basic properties | timestamp | timestamp (seconds) |  |  |  |  |  |
| basic properties | content_type | shortstr |  | Variable Header | Content Type | utf8 |  |
| basic properties | content_encoding | shortstr |  |  |  |  |  |
| basic properties | delivery_mode | octet |  | Fixed Header | QoS | Bits | delivery-mode 2 ứng với QoS 1; delivery-mode 1 ứng với QoS 0 |
| basic properties | priority | octet |  |  |  |  |  |
| basic.properties | headers | longstr | Key=x-reply-to-topic | Variable Header | Response Topic | utf8 | Chuyển topic AMQP thành topic MQTT |
| basic.properties | headers | longstr | Key=x-correlation-id | Variable Header | Correlation Data | binary |  |
| basic.properties | headers | \* | không phải array, table | User properties |  | utf8 | Giá trị đơn giản được chuyển thành dạng chuỗi |
| basic properties | headers | table |  |  |  |  |  |
| payload |  | binary |  | Payload |  |  |  |

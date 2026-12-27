# RabbitMQ hỗ trợ những giao thức nào? (Which protocols does RabbitMQ support?)

> Nguồn: <https://www.rabbitmq.com/docs/protocols>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

RabbitMQ hỗ trợ một số giao thức nhắn tin, trực tiếp hoặc qua plugin. Trang này mô tả các giao thức được hỗ trợ và giúp phân biệt chúng.

<a id="amqp-091"></a>
## AMQP 0-9-1 (AMQP 0-9-1)

Ban đầu RabbitMQ được phát triển để [hỗ trợ AMQP 0-9-1](https://www.rabbitmq.com/amqp-0-9-1-protocol). Vì vậy đây là giao thức "lõi" đầu tiên mà broker hỗ trợ. Chúng tôi đã [mở rộng](./07-05-extensions.md) AMQP 0-9-1 theo nhiều cách.

AMQP 0-9-1 vẫn được hỗ trợ, tuy nhiên với ứng dụng **mới**, đội ngũ RabbitMQ khuyến nghị dùng [AMQP 1.0](#amqp-10) thay thế.

AMQP 0-9-1 là giao thức nhị phân, định nghĩa ngữ nghĩa nhắn tin khá chặt chẽ. Với client, đây là giao thức tương đối dễ hiện thực, nên có [rất nhiều thư viện client](https://www.rabbitmq.com/client-libraries/devtools) cho nhiều ngôn ngữ lập trình và môi trường khác nhau.

Có [các bài hướng dẫn RabbitMQ](https://www.rabbitmq.com/tutorials) cho AMQP 0-9-1.

<a id="amqp-10"></a>
## AMQP 1.0 (AMQP 1.0)

[AMQP 1.0](./07-01-amqp.md) là giao thức hiện đại hơn và là giao thức được khuyến nghị cho ứng dụng **mới**. Xem [AMQP 1.0 so với AMQP 0.9.1](./07-01-amqp.md#amqp-10-vs-amqp-091) để so sánh với AMQP 0-9-1. Đây là tiêu chuẩn [ISO/IEC 19464](https://www.iso.org/standard/64955.html) và [OASIS](https://www.amqp.org/node/102).

Dù tên giống nhau, AMQP 1.0 là giao thức rất khác AMQP 0-9-1 / 0-9 / 0-8, không có gì chung ở mức dữ liệu trên đường truyền. AMQP 1.0 áp đặt ít yêu cầu về ngữ nghĩa hơn, nên được nhiều message broker hỗ trợ hơn. Giao thức này phức tạp hơn AMQP 0-9-1 và có ít phần hiện thực client hơn.

[AMQP 1.0 đã trở thành giao thức "lõi" trong RabbitMQ 4.0](https://www.rabbitmq.com/blog/2024/08/05/native-amqp).

<a id="rabbitmq-streams"></a>
## RabbitMQ Streams (RabbitMQ Streams)

[Giao thức RabbitMQ Streams](https://github.com/rabbitmq/rabbitmq-server/blob/v3.13.x/deps/rabbitmq_stream/docs/PROTOCOL.adoc) cho phép giao tiếp với [stream](../04-streams/04-00-streams.md) ở thông lượng rất cao. RabbitMQ hỗ trợ giao thức này một cách native qua một [plugin](../04-streams/04-01-stream.md).

Có [các bài hướng dẫn RabbitMQ](https://www.rabbitmq.com/tutorials) cho giao thức RabbitMQ Streams.

<a id="mqtt"></a>
## MQTT (MQTT)

[MQTT](http://mqtt.org/) là giao thức nhị phân, chú trọng nhắn tin publish / subscribe gọn nhẹ, hướng tới client trên các thiết bị hạn chế tài nguyên. Nó có ngữ nghĩa nhắn tin được định nghĩa rõ cho publish / subscribe, nhưng không có cho các kiểu nhắn tin khác.

RabbitMQ hỗ trợ [native](https://www.rabbitmq.com/blog/2023/03/21/native-mqtt) các phiên bản MQTT 3.1, 3.1.1 và 5.0 qua một [plugin](../06-plugins/06-11-mqtt.md).

<a id="stomp"></a>
## STOMP (STOMP)

[STOMP](http://stomp.github.io/) là giao thức nhắn tin dạng văn bản, chú trọng sự đơn giản (của giao thức). Nó định nghĩa rất ít về ngữ nghĩa nhắn tin, nhưng dễ hiện thực và rất dễ hiện thực một phần (đây là giao thức duy nhất có thể gõ tay qua telnet).

RabbitMQ hỗ trợ STOMP (mọi phiên bản hiện hành) qua một [plugin](../06-plugins/06-09-stomp.md), bằng cách chuyển tiếp nội bộ qua AMQP 0-9-1.

<a id="websocket"></a>
## WebSocket (WebSocket)

Ứng dụng trong trình duyệt có thể dùng bất kỳ giao thức nào trong ba giao thức tầng ứng dụng sau để giao tiếp với RabbitMQ qua [giao thức WebSocket](https://datatracker.ietf.org/doc/html/rfc6455):
1. [AMQP 1.0 qua WebSocket](https://www.rabbitmq.com/blog/2025/04/16/amqp-websocket)
2. [MQTT qua WebSocket](../06-plugins/06-12-web-mqtt.md)
3. [STOMP qua WebSocket](../06-plugins/06-10-web-stomp.md)

<a id="http"></a>
## HTTP (HTTP)

Tuy HTTP không thực sự là giao thức nhắn tin, [management plugin](../06-plugins/06-01-management.md) có hỗ trợ một HTTP API đơn giản để gửi và nhận message. API này chủ yếu dành cho mục đích chẩn đoán, nhưng có thể dùng để nhắn tin khối lượng nhỏ mà không cần [giao hàng tin cậy](../05-channels-and-reliability/05-01-reliability.md).

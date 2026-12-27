# Connection (Connections)

> Nguồn: <https://www.rabbitmq.com/docs/connections>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="overview"></a>
## Tổng quan (Overview)

Hướng dẫn này trình bày nhiều chủ đề liên quan tới connection, trừ việc tinh chỉnh mạng và phần lớn chủ đề về mạng. Những nội dung đó có trong hướng dẫn [Mạng](../../how-to-manage-rabbitmq/06-networking/06-01-networking.md) và [Xử lý sự cố mạng](../../how-to-manage-rabbitmq/06-networking/06-03-troubleshooting-networking.md).

RabbitMQ hỗ trợ một số giao thức:

 * [AMQP 0-9-1](https://www.rabbitmq.com/docs/specification) cùng [các phần mở rộng](./07-05-extensions.md)
 * [AMQP 1.0](./07-01-amqp.md)
 * [Giao thức RabbitMQ Stream](../04-streams/04-01-stream.md)
 * [MQTT](../06-plugins/06-11-mqtt.md) 3.1, 3.1.1 và 5.0
 * [STOMP](../06-plugins/06-09-stomp.md) từ 1.0 tới 1.2

Nhiều chủ đề trong hướng dẫn này áp dụng như nhau cho mọi giao thức. Khi không phải vậy, hướng dẫn cố gắng nêu rõ các tính năng và cách làm riêng của từng giao thức.

[Channel](../05-channels-and-reliability/05-00-channels.md) là khái niệm liên quan chặt chẽ trong AMQP 0-9-1, cũng được trình bày trong một hướng dẫn riêng.

Hướng dẫn này trình bày:

 * [Những điều cơ bản](#basics) về cách client dùng RabbitMQ
 * [Vòng đời của connection](#lifecycle)
 * Cách [mã hóa lưu lượng trên connection của client](#tls)
 * Cách [client cung cấp tên connection](#client-provided-names) để dễ xử lý sự cố
 * [Ghi log sự kiện](#logging) của connection
 * [Giám sát](#monitoring) connection và cách phát hiện tình trạng [connection mở/đóng liên tục](#high-connection-churn)
 * Duy trì [số lượng lớn connection đồng thời](#large-number-of-connections)
 * [TLS](#tls)
 * [Điều khiển luồng](#flow-control)
 * [Exception của connection](#error-handling) (lỗi giao thức)
 * [Thuộc tính và capability của client](#capabilities)
 * [Khôi phục sau lỗi mạng](#automatic-recovery)

và các chủ đề khác liên quan tới connection.

<a id="basics"></a>
## Những điều cơ bản (The Basics)

Ứng dụng tương tác với RabbitMQ bằng thư viện client. Có [thư viện client](https://www.rabbitmq.com/client-libraries/devtools) cho nhiều ngôn ngữ lập trình và nền tảng. Mỗi giao thức có bộ thư viện client riêng. Phần lớn thư viện client là mã nguồn mở.

Trong hướng dẫn này, cả thư viện client lẫn ứng dụng dùng nó đều được gọi là "client". Ở chỗ cần phân biệt, một thuật ngữ cụ thể hơn được dùng (ví dụ "ứng dụng").

Mọi giao thức RabbitMQ hỗ trợ đều dựa trên TCP và giả định connection sống lâu (không mở connection mới cho mỗi thao tác giao thức) để có hiệu quả. Mỗi connection của thư viện client dùng một connection TCP. Để client kết nối thành công, node RabbitMQ đích phải cho phép connection ở [một cổng nhất định, riêng theo giao thức](../../how-to-manage-rabbitmq/06-networking/06-01-networking.md).

Sau khi [kết nối](#lifecycle) và xác thực thành công với node RabbitMQ, client có thể publish và tiêu thụ message, định nghĩa topology và thực hiện các thao tác khác có trong giao thức và được cả thư viện client lẫn node RabbitMQ đích hỗ trợ.

Vì connection được thiết kế để sống lâu, client thường [tiêu thụ message](../02-consuming-messages/02-00-consumers.md) bằng cách đăng ký subscription và để message được giao (đẩy) tới, thay vì polling. Client không giữ được connection sống lâu có thể dùng [một proxy đặc biệt](https://github.com/cloudamqp/amqproxy) để giảm [tình trạng connection mở/đóng liên tục](#high-connection-churn).

Khi không còn cần connection, ứng dụng phải đóng nó để tiết kiệm tài nguyên. Ứng dụng không làm vậy có nguy cơ cuối cùng làm cạn tài nguyên của node đích.

Hệ điều hành có [giới hạn về số connection TCP (socket) mà một process được mở](../../how-to-manage-rabbitmq/06-networking/06-01-networking.md#open-file-handle-limit) đồng thời. Giới hạn này thường đủ cho môi trường phát triển và một số môi trường QA. [Môi trường production](../../how-to-manage-rabbitmq/09-operations/09-04-production-checklist.md) phải được cấu hình giới hạn cao hơn để hỗ trợ nhiều connection client đồng thời hơn.

### Khác biệt giữa các giao thức (Protocol Differences)

Các giao thức nhắn tin khác nhau dùng cổng khác nhau. Cổng cũng khác nhau giữa connection TCP thường và connection có TLS. [Hướng dẫn về mạng](../../how-to-manage-rabbitmq/06-networking/06-01-networking.md#ports) trình bày mọi cổng RabbitMQ dùng, tùy những giao thức nào được bật, có dùng TLS hay không, v.v.

#### AMQP 0-9-1 (AMQP 0-9-1)

AMQP 0-9-1 cho phép ghép nhiều luồng trên một connection TCP duy nhất. Nghĩa là ứng dụng có thể mở nhiều "connection nhẹ" gọi là channel trên một connection. Client AMQP 0-9-1 mở một hoặc nhiều channel sau khi [kết nối](#lifecycle) và thực hiện các thao tác giao thức (quản lý topology, publish, tiêu thụ) trên channel.

#### AMQP 1.0 (AMQP 1.0)

AMQP 1.0 cho phép ghép nhiều luồng trên một connection TCP duy nhất. Nghĩa là ứng dụng có thể mở nhiều "connection nhẹ" gọi là session trên một connection. Sau đó ứng dụng thiết lập một hoặc nhiều link để publish và tiêu thụ message.

<a id="lifecycle"></a>
## Vòng đời của connection (Connection Lifecycle)

Để tương tác với RabbitMQ, client trước hết phải mở connection. Quá trình này gồm một số bước:

 * Ứng dụng cấu hình thư viện client dùng một endpoint kết nối nhất định (ví dụ hostname và cổng)
 * Thư viện phân giải hostname thành một hoặc nhiều địa chỉ IP
 * Thư viện mở connection TCP tới địa chỉ IP và cổng đích
 * Sau khi server chấp nhận connection TCP, quy trình thương lượng riêng của giao thức được thực hiện
 * Server [xác thực](../../how-to-manage-rabbitmq/03-authentication-and-authorization/03-00-access-control.md) client
 * Giờ client có thể thực hiện các thao tác, mỗi thao tác đều được server [kiểm tra phân quyền](../../how-to-manage-rabbitmq/03-authentication-and-authorization/03-00-access-control.md)
 * Client giữ connection chừng nào còn cần giao tiếp với RabbitMQ

Luồng này không thay đổi nhiều giữa các giao thức, nhưng có những khác biệt nhỏ.

### Khác biệt giữa các giao thức (Protocol Differences)

#### AMQP 0-9-1 (AMQP 0-9-1)

AMQP 0-9-1 có một [mô hình](https://www.rabbitmq.com/tutorials/amqp-concepts) gồm connection và channel. Channel cho phép ghép nhiều luồng trên connection (có nhiều connection logic trên một connection "vật lý", tức connection TCP).

Số [channel](../05-channels-and-reliability/05-00-channels.md) tối đa có thể mở đồng thời trên một connection được client và server thương lượng lúc kết nối. Không thể cấu hình client cho phép nhiều channel hơn mức tối đa đã cấu hình ở server.

Sau khi mở connection và xác thực thành công, ứng dụng mở một hoặc nhiều channel và dùng chúng để thực hiện các thao tác giao thức, ví dụ định nghĩa topology, tiêu thụ và publish message.

AMQP 0-9-1 hỗ trợ nhiều cơ chế xác thực. Tuy ứng dụng thường cung cấp cặp thông tin đăng nhập, [có thể dùng](https://github.com/rabbitmq/rabbitmq-server/tree/main/deps/rabbitmq_auth_mechanism_ssl) chứng chỉ x509 và PKI thay thế.

#### AMQP 1.0 (AMQP 1.0)

AMQP 1.0 có mô hình gồm connection, session và link.

Sau khi mở connection và xác thực thành công, ứng dụng mở một hoặc nhiều session. Sau đó nó attach link vào session để publish và tiêu thụ message.

#### MQTT (MQTT)

Connection MQTT đi theo luồng mô tả ở trên. MQTT hỗ trợ xác thực tùy chọn. Khi dùng tới nó, RabbitMQ dùng một bộ thông tin đăng nhập được cấu hình sẵn.

#### STOMP (STOMP)

Connection STOMP đi theo luồng mô tả ở trên.

<a id="tls"></a>
## Mã hóa lưu lượng connection bằng TLS (Connection Traffic Encryption with TLS)

Mọi giao thức RabbitMQ hỗ trợ đều cho phép lưu lượng "cleartext" (không mã hóa), nói cách khác, TLS không bắt buộc. Tuy nhiên, rất nên dùng TLS cho hệ thống production để ngăn cả việc nghe lén lưu lượng lẫn tấn công man-in-the-middle.

Ứng dụng dùng connection không mã hóa cũng gửi thông tin đăng nhập ở dạng "cleartext". Một số công cụ quét bảo mật sẽ báo điều này là "AMQP Cleartext Authentication". Cách giải quyết là dùng TLS cho các connection client đó.

Để tìm hiểu thêm, xem các hướng dẫn riêng về TLS: [TLS cho connection client](../../how-to-manage-rabbitmq/06-networking/06-02-ssl.md), [bảo mật giao tiếp trong cluster bằng TLS](../../how-to-manage-rabbitmq/07-clustering/07-04-clustering-ssl.md) và [xử lý sự cố TLS](../../how-to-manage-rabbitmq/06-networking/06-04-troubleshooting-ssl.md).

<a id="logging"></a>
## Ghi log (Logging)

RabbitMQ ghi log mọi connection client đi vào có gửi ít nhất 1 byte dữ liệu. Connection được mở mà không có hoạt động nào sẽ không được ghi log. Việc này tránh để health check của load balancer TCP làm ngập log.

Xác thực thành công, đóng connection bình thường và đóng bất ngờ cũng được ghi log.

Chủ đề này được trình bày chi tiết hơn trong [hướng dẫn về log](../../how-to-manage-rabbitmq/02-configuration/02-02-logging.md#logged-events).

<a id="monitoring"></a>
## Giám sát (Monitoring)

Số connection client đang mở và tốc độ mở/đóng connection là những metric quan trọng của hệ thống, nên được [giám sát](../../how-to-monitor-rabbitmq/monitoring.md). Giám sát chúng giúp phát hiện một số vấn đề thường gặp trong hệ thống dựa trên nhắn tin:

 * Rò rỉ connection
 * [Connection mở/đóng liên tục](#high-connection-churn)

Cả hai vấn đề cuối cùng đều dẫn tới cạn [tài nguyên](#resource-usage) của node.

### Rò rỉ connection (Connection Leaks)

Rò rỉ connection là tình trạng ứng dụng liên tục mở connection mà không đóng, hoặc chỉ đóng một số.

Rò rỉ connection cuối cùng làm node (hoặc nhiều node đích) cạn [file handle](../../how-to-manage-rabbitmq/06-networking/06-01-networking.md#open-file-handle-limit), nghĩa là mọi connection mới đi vào từ client, node khác hoặc công cụ CLI đều bị từ chối. Số connection đồng thời tích lũy cũng làm tăng mức dùng bộ nhớ của node.

#### Các metric liên quan (Relevant Metrics)

[Management UI](../06-plugins/06-01-management.md) có biểu đồ tổng số connection được mở trên toàn cluster:

![Tổng số connection toàn cluster trong management UI](https://raw.githubusercontent.com/rabbitmq/rabbitmq-website/main/docs/connections/mgmt-ui-global-connection-count.png)

Trên biểu đồ giám sát, có thể nhận ra rò rỉ connection khi số connection client chỉ tăng chứ không giảm.

Cũng có thể xem một node cụ thể có bao nhiêu file handle và socket, điều này cũng hữu ích khi xác định rò rỉ connection. Biểu đồ sau cho thấy số socket mở trên một node rất ổn định:

![Số file handle và socket của node trong management UI](https://raw.githubusercontent.com/rabbitmq/rabbitmq-website/main/docs/connections/mgmt-ui-node-socket-count.png)

Biểu đồ này cho thấy số connection tăng liên tục sau một lần giảm:

![Số file handle và socket của node tăng dần trong management UI](https://raw.githubusercontent.com/rabbitmq/rabbitmq-website/main/docs/connections/mgmt-ui-node-socket-count-growth.png)

Nếu số socket mà một node dùng cứ tăng mãi, nhiều khả năng một trong các ứng dụng đang rò rỉ connection.

Một số thư viện client, [như Java client](https://www.rabbitmq.com/client-libraries/java-api-guide#metrics), cung cấp metric, gồm cả số connection đang mở. Vẽ biểu đồ và giám sát metric của ứng dụng về connection là cách tốt nhất để xác định ứng dụng nào rò rỉ connection hoặc dùng connection chưa tối ưu.

Ở nhiều ứng dụng dùng connection sống lâu và không rò rỉ, số connection tăng khi ứng dụng khởi động rồi ổn định (gần như không đổi, ít dao động).

Từ [RabbitMQ 3.7.9](https://www.rabbitmq.com/release-information), [management UI](../06-plugins/06-01-management.md) có biểu đồ tốc độ mở connection mới. Dưới đây là biểu đồ cho thấy tốc độ mở connection mới khá thấp:

![Tốc độ mở/đóng connection của node trong management UI](https://raw.githubusercontent.com/rabbitmq/rabbitmq-website/main/docs/connections/mgmt-ui-node-connection-churn.png)

<a id="high-connection-churn"></a>
### Connection mở/đóng liên tục (High Connection Churn)

Một hệ thống được coi là có tình trạng connection mở/đóng liên tục (high connection churn) khi tốc độ mở connection mới luôn cao và tốc độ đóng connection cũng luôn cao. Điều này thường nghĩa là ứng dụng dùng connection sống ngắn. Tuy với một số loại tải khó tránh được tình huống này, nên dùng connection sống lâu thay thế khi có thể.

RabbitMQ thu thập metric về việc mở/đóng connection và cung cấp chúng qua [Prometheus và Grafana](../../how-to-monitor-rabbitmq/01-prometheus.md), cũng như biểu đồ tốc độ mở/đóng trong [management UI](../06-plugins/06-01-management.md). Dưới đây là biểu đồ cho thấy tốc độ mở/đóng connection khá thấp, với số connection mở và đóng tương đương nhau trong khoảng thời gian đó:

![Tốc độ mở/đóng connection của node trong management UI](https://raw.githubusercontent.com/rabbitmq/rabbitmq-website/main/docs/connections/mgmt-ui-node-connection-churn.png)

Tuy tốc độ kết nối và ngắt kết nối khác nhau theo từng hệ thống, tốc độ luôn trên 100/giây nhiều khả năng cho thấy một hoặc nhiều ứng dụng quản lý connection chưa tối ưu, và thường đáng để điều tra.

![Connection mở/đóng liên tục trong management UI](https://raw.githubusercontent.com/rabbitmq/rabbitmq-website/main/docs/connections/mgmt-ui-high-connection-churn.png)

Một số client và runtime (đáng chú ý là PHP) không dùng connection sống lâu, nên tốc độ mở/đóng connection cao là điều dễ hiểu với chúng. Nên dùng [proxy chuyên dụng](https://github.com/cloudamqp/amqproxy) với các client đó để giảm bớt tình trạng mà chúng tự nhiên tạo ra.

Môi trường có tình trạng connection mở/đóng liên tục cần [tinh chỉnh TCP stack để tránh cạn tài nguyên](../../how-to-manage-rabbitmq/06-networking/06-01-networking.md#dealing-with-high-connection-churn).

<a id="resource-usage"></a>
## Mức dùng tài nguyên (Resource Usage)

Mỗi connection dùng bộ nhớ và một file handle trên node RabbitMQ đích.

Phần lớn bộ nhớ dành cho bộ đệm TCP của connection. Có thể [giảm](../../how-to-manage-rabbitmq/06-networking/06-01-networking.md#tuning-for-large-number-of-connections-tcp-buffer-size) đáng kể kích thước của chúng, nhờ đó tiết kiệm đáng kể bộ nhớ trên mỗi connection, đổi lại thông lượng của connection cũng giảm tương ứng.

Số file handle tối đa mà một node RabbitMQ có thể mở [bị kernel giới hạn](../../how-to-manage-rabbitmq/06-networking/06-01-networking.md#open-file-handle-limit) và phải được nâng lên để hỗ trợ nhiều connection.

<a id="large-number-of-connections"></a>
## Hỗ trợ số lượng lớn connection (Supporting a Large Number of Connections)

Ở một số môi trường, có nhiều client kết nối đồng thời là chuyện tự nhiên. Ví dụ, hệ thống có nhiều client là thiết bị phần cứng (Internet vạn vật, hay tải IoT) có thể có hàng nghìn client ngay từ ngày đầu.

Vì connection [tiêu tốn tài nguyên](#resource-usage), để duy trì nhiều connection đồng thời cần giảm mức dùng tài nguyên, hoặc cấp thêm tài nguyên hay node. Trong thực tế hai cách này được dùng kết hợp.

Nhiều connection đồng thời sẽ sinh ra nhiều sự kiện phát metric (thống kê). Điều này làm tăng mức dùng CPU ngay cả khi các connection gần như không hoạt động. Để giảm bớt, hãy tăng khoảng thời gian thu thập thống kê bằng khóa `collect_statistics_interval`:

```ini
# sets the interval to 60 seconds
collect_statistics_interval = 60000
```

Mặc định là 5 giây (5000 mili giây).

Tăng khoảng thời gian này lên 30-60 giây sẽ giảm mức dùng CPU và mức dùng bộ nhớ đỉnh. Đổi lại, với giá trị ở ví dụ trên, metric của các thực thể đó chỉ được làm mới mỗi 60 giây.

Điều này hoàn toàn hợp lý trong hệ thống production được [giám sát từ bên ngoài](../../how-to-monitor-rabbitmq/monitoring.md#monitoring-frequency), nhưng sẽ khiến management UI kém tiện hơn cho người vận hành.

[Hướng dẫn về mạng](../../how-to-manage-rabbitmq/06-networking/06-01-networking.md) có một phần riêng về [tinh chỉnh cho số lượng lớn connection đồng thời](../../how-to-manage-rabbitmq/06-networking/06-01-networking.md#tuning-for-large-number-of-connections). Phần đó giải thích cách giảm bộ nhớ dùng cho mỗi connection.

<a id="flow-control"></a>
## Điều khiển luồng (Flow Control)

Connection publish message có thể nhanh hơn các phần khác của hệ thống, thường là các queue bận và các queue có nhân bản. Khi đó, [điều khiển luồng](../../how-to-manage-rabbitmq/08-resource-management/08-06-flow-control.md) được áp dụng cho connection publish. Connection chỉ tiêu thụ message **không bị ảnh hưởng** bởi điều khiển luồng áp dụng cho publisher.

Vì vậy, khi có thể, nên cho publisher và consumer dùng connection riêng, để consumer được cách ly khỏi việc điều khiển luồng có thể áp dụng cho connection publish, vốn ảnh hưởng tới [ack thủ công của consumer](../05-channels-and-reliability/05-02-confirms.md).

Với consumer chậm dùng [chế độ ack tự động](../05-channels-and-reliability/05-02-confirms.md#acknowledgement-modes), rất có thể connection và channel sẽ bị điều khiển luồng khi ghi vào socket TCP.

Hệ thống [giám sát](../../how-to-monitor-rabbitmq/monitoring.md) có thể thu thập metric về số connection đang ở trạng thái flow. Ứng dụng thường xuyên bị điều khiển luồng có thể cân nhắc dùng connection riêng để publish và tiêu thụ, tránh ảnh hưởng của điều khiển luồng tới các thao tác không phải publish (ví dụ quản lý queue).

<a id="error-handling"></a>
## Xử lý lỗi và exception giao thức (Error Handling and Protocol Exceptions)

Connection có thể lỗi hoặc không thực hiện được thao tác của client. Những tình huống này gọi là lỗi hoặc exception giao thức. Chúng có thể cho thấy tình trạng tạm thời (ví dụ tài nguyên bị khóa), vấn đề ngữ nghĩa, hoặc vấn đề trong phần hiện thực giao thức (ví dụ frame sai).

Phần lớn lỗi trong các giao thức nhắn tin được coi là không khôi phục được. Lưu ý rằng lỗi giao thức khác với [lỗi kết nối mạng](#automatic-recovery).

### Khác biệt giữa các giao thức (Protocol Differences)

#### AMQP 0-9-1 (AMQP 0-9-1)

Trong AMQP 0-9-1, lỗi connection dùng để báo các lỗi không khôi phục được ("cứng"), như frame sai hoặc vi phạm trạng thái connection. Ví dụ, nếu channel với cùng ID (số) được mở nhiều hơn một lần. Sau khi gửi lỗi tới client, connection bị đóng.

Các lỗi có thể sửa và thử lại được báo bằng [exception của channel](../05-channels-and-reliability/05-00-channels.md#error-handling) ("lỗi mềm").

#### AMQP 1.0 (AMQP 1.0)

Trong AMQP 1.0, phần lớn lỗi thuộc về [lỗi session](https://docs.oasis-open.org/amqp/core/v1.0/os/amqp-core-transport-v1.0-os.html#type-session-error) hoặc [lỗi link](https://docs.oasis-open.org/amqp/core/v1.0/os/amqp-core-transport-v1.0-os.html#type-link-error). Lỗi session không khôi phục được, và khiến mọi thao tác mà bên phát hiện lỗi nhận được đều bị bỏ cho tới khi session kết thúc.

Lỗi link chỉ giới hạn ở một link cụ thể. Vì có thể attach và attach lại link mà không ảnh hưởng tới session, trong thực tế ứng dụng có thể thử lại thao tác đã lỗi sau khi sửa nguyên nhân gốc (nếu được).

#### STOMP (STOMP)

Trong STOMP, server báo lỗi bằng cách gửi [frame ERROR](https://stomp.github.io/stomp-specification-1.2.html#ERROR) và đóng connection TCP. Frame chứa thông báo lỗi trong trường `message`.

#### MQTT 3.1 (MQTT 3.1)

Trong MQTT 3.1, server có ít cách để báo lỗi cho client. Cách chính là đóng connection TCP của client. Cách này cung cấp ít ngữ cảnh và khiến lập trình viên khó thấy chuyện gì xảy ra. Đây là hạn chế cơ bản trong thiết kế của MQTT 3.1.

Rất thường gặp client MQTT được cấu hình tự động kết nối lại và thử lại thao tác, có thể tạo ra vòng lặp gây lỗi, bão connection và các biến thể của [vấn đề thundering herd](https://en.wikipedia.org/wiki/Thundering_herd_problem).

Vì vậy với MQTT, việc xem [log của server](../../how-to-manage-rabbitmq/02-configuration/02-02-logging.md) và [giám sát connection](#monitoring) đặc biệt quan trọng.

<a id="client-provided-names"></a>
## Tên connection do client cung cấp (Client-Provided Connection Name)

Node RabbitMQ có ít thông tin về client của nó:

 * endpoint TCP (địa chỉ IP và cổng nguồn)
 * thông tin đăng nhập được dùng

Chỉ riêng thông tin này có thể khiến việc nhận diện ứng dụng và instance khó khăn, nhất là khi thông tin đăng nhập có thể dùng chung và client kết nối qua load balancer mà không bật được [Proxy protocol](../../how-to-manage-rabbitmq/06-networking/06-01-networking.md#proxy-protocol).

Để dễ nhận diện client trong [log của server](../../how-to-manage-rabbitmq/02-configuration/02-02-logging.md) và [management UI](../06-plugins/06-01-management.md), connection client AMQP 0-9-1, gồm cả RabbitMQ Java client, có thể cung cấp một định danh tùy chỉnh. Nếu được đặt, định danh sẽ xuất hiện trong các mục log và management UI. Định danh này gọi là **tên connection do client cung cấp** (client-provided connection name). Có thể dùng tên này để nhận diện một ứng dụng hoặc một thành phần cụ thể trong ứng dụng. Tên là tùy chọn, tuy nhiên rất nên cung cấp, vì nó giúp một số công việc vận hành đơn giản hơn nhiều.

Phải chỉ định tên connection bằng trường `"connection_name"` trong [bảng capability của client](#capabilities). Một số thư viện client, ví dụ [Java](https://www.rabbitmq.com/client-libraries/java-api-guide#client-provided-names) và [.NET](https://www.rabbitmq.com/client-libraries/dotnet-api-guide#client-provided-names), cung cấp cách tiện hơn để đặt tên tùy chỉnh cho connection.

<a id="capabilities"></a>
## Capability của client và server (Client and Server Capabilities)

Một số giao thức, cụ thể là AMQP 0-9-1, cho phép client và server thể hiện capability (khả năng) của mình khi mở connection. Có thể coi đây là bảng các tính năng tùy chọn mà các phiên bản RabbitMQ và thư viện client cụ thể có thể hỗ trợ hoặc không. Cơ chế này tương tự [feature flag](https://www.rabbitmq.com/docs/feature-flags) mà các node RabbitMQ dùng để xác định tập tính năng nào được mọi thành viên cluster hỗ trợ, và liệu thành viên mới có tham gia cluster được không.

Giá trị của các khóa capability này thường là boolean, cho biết capability có được hỗ trợ hay không, nhưng có thể khác tùy bản chất của capability.

Ví dụ, bảng capability mà node RabbitMQ gửi tới client có thể trông như sau (có thể coi định dạng ở đây là mã giả, vì bảng thật được mã hóa nhị phân và không dễ đọc với người):

```haskell
{ "product"      = (longstr) "RabbitMQ",
  "platform"     = (longstr) "Erlang/OTP",
  "information"  = (longstr) "Licensed under the MPL 2.0. Website: https://www.rabbitmq.com",
  "capabilities" = (table)   { "exchange_exchange_bindings" = (bool) true,
                               "consumer_cancel_notify"     = (bool) true,
                               "basic.nack"                 = (bool) true,
                               "publisher_confirms"         = (bool) true },
  "version"      = (longstr) "3.12.10" }
```

Bảng capability của client là tùy chọn: không gửi bảng này không ngăn client dùng các phần mở rộng như [binding giữa các exchange](../01-publishing-messages/01-06-e2e.md). Tuy nhiên, trong một số trường hợp như [thông báo hủy consumer](../02-consuming-messages/02-01-consumer-cancel.md), client phải đưa ra capability tương ứng, nếu không node RabbitMQ sẽ không có cách nào biết client có thể nhận các thông báo bổ sung đó.

<a id="automatic-recovery"></a>
## Khôi phục sau lỗi kết nối mạng (Recovery from Network Connection Failures)

Connection TCP của client có thể lỗi hoặc bị mất gói nghiêm trọng, khiến node RabbitMQ coi client là [không sẵn sàng](./07-04-heartbeats.md).

Một số thư viện client có cơ chế tự động khôi phục sau lỗi kết nối mạng. Ví dụ, [RabbitMQ Java client](https://www.rabbitmq.com/client-libraries/java-api-guide#recovery) và [RabbitMQ .NET client](https://www.rabbitmq.com/client-libraries/dotnet-api-guide#recovery) hỗ trợ tính năng này. Tính năng này phần lớn phụ thuộc vào giao thức và thư viện client.

Các client khác có thể coi việc khôi phục sau lỗi mạng là trách nhiệm của ứng dụng. Khi đó chúng thường cung cấp ví dụ có phần khôi phục connection và topology.

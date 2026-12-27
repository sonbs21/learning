# Phát hiện connection TCP đã chết bằng heartbeat và TCP keepalive (Detecting Dead TCP Connections with Heartbeats and TCP Keepalives)

> Nguồn: <https://www.rabbitmq.com/docs/heartbeats>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="overview"></a>
## Tổng quan (Overview)

Mạng có thể lỗi theo nhiều cách, đôi khi khá khó nhận ra (ví dụ tỷ lệ mất gói cao). Hệ điều hành mất tương đối lâu (ví dụ khoảng 11 phút với cấu hình mặc định trên Linux) để phát hiện connection TCP bị gián đoạn. AMQP 0-9-1 có tính năng *heartbeat* để bảo đảm tầng ứng dụng sớm biết về connection bị gián đoạn (và cả bên kia hoàn toàn không phản hồi). Heartbeat cũng bảo vệ khỏi một số thiết bị mạng có thể ngắt connection TCP "nhàn rỗi" khi không có hoạt động nào trong một khoảng thời gian.

[TCP keepalive](#tcp-keepalives) là tính năng của TCP stack, có mục đích tương tự và có thể rất hữu ích (có thể kết hợp với heartbeat), nhưng cần tinh chỉnh kernel mới dùng được trong thực tế với phần lớn hệ điều hành và bản phân phối.

<a id="heartbeats-timeout"></a>
## Giá trị heartbeat timeout (Heartbeat Timeout Value)

Giá trị `heartbeat timeout` định nghĩa sau bao lâu thì RabbitMQ và thư viện client coi connection TCP tới bên kia là không liên lạc được (đã chết). Giá trị này được client và server RabbitMQ thương lượng lúc kết nối. Phải cấu hình client để yêu cầu heartbeat.

Quá trình thương lượng như sau: server đề xuất giá trị cấu hình được của nó, client đối chiếu với giá trị đã cấu hình của mình, rồi gửi lại giá trị kết quả. Giá trị tính **bằng giây**, và giá trị mặc định RabbitMQ đề xuất là `60`.

> **Cảnh báo (warning)**
>
> Đặt heartbeat timeout quá thấp có thể gây báo nhầm: bên kia bị coi là không sẵn sàng trong khi thực tế không phải vậy.

Các client Java, .NET và Erlang do đội ngũ RabbitMQ bảo trì dùng thuật toán thương lượng sau:

 * Nếu một trong hai giá trị là `0` (xem bên dưới), dùng giá trị lớn hơn
 * Nếu không, dùng giá trị nhỏ hơn

Giá trị bằng không cho biết một bên đề nghị tắt hẳn heartbeat. Để tắt heartbeat, cả hai bên phải cùng đồng ý và dùng giá trị `0`. **Rất không khuyến khích** làm vậy, trừ khi biết chắc môi trường dùng [TCP keepalive](#tcp-keepalives) trên mọi máy.

[Giá trị rất thấp](#false-positives) cũng rất không được khuyến khích.

<a id="false-positives"></a>
## Timeout thấp và báo nhầm (Low Timeout Values and False Positives)

> **Thông tin (info)**
>
> Giá trị trong khoảng từ 5 tới 20 giây là tối ưu cho phần lớn môi trường

Đặt heartbeat timeout quá thấp có thể gây báo nhầm (bên kia bị coi là không sẵn sàng trong khi thực tế không phải vậy) do mạng nghẽn tạm thời, server điều khiển luồng trong chốc lát, v.v.

Cần tính tới điều này khi chọn giá trị timeout.

Phản hồi trong nhiều năm từ người dùng và người bảo trì thư viện client cho thấy giá trị dưới 5 giây khá dễ gây báo nhầm, và giá trị từ 1 giây trở xuống rất dễ gây báo nhầm. Giá trị trong khoảng từ 5 tới 20 giây là tối ưu cho phần lớn môi trường.

<a id="heartbeats-interval"></a>
## Frame heartbeat (Heartbeat Frames)

Frame heartbeat được gửi khoảng mỗi `heartbeat timeout / 2` giây. Giá trị này đôi khi được gọi là `heartbeat interval`. Sau hai heartbeat bị lỡ, bên kia được coi là không liên lạc được. Các client khác nhau thể hiện điều này khác nhau, nhưng connection TCP sẽ bị đóng. Khi client phát hiện node RabbitMQ không liên lạc được do heartbeat, nó cần kết nối lại.

Điều quan trọng là không nhầm giá trị timeout với giá trị interval. [Cấu hình](../../how-to-manage-rabbitmq/02-configuration/02-00-configure.md) RabbitMQ dùng giá trị timeout, và các thư viện client được hỗ trợ chính thức cũng vậy. Tuy nhiên, một số client có thể dùng interval, dễ gây nhầm lẫn.

Mọi lưu lượng (ví dụ thao tác giao thức, message được publish, [ack](../05-channels-and-reliability/05-02-confirms.md)) đều được tính là một heartbeat hợp lệ. Client có thể chọn gửi frame heartbeat bất kể trên connection có lưu lượng khác hay không, nhưng một số chỉ gửi khi cần.

<a id="disabling"></a>
## Cách tắt heartbeat (How to Deactivate Heartbeats)

Có thể tắt heartbeat bằng cách đặt khoảng timeout là `0` ở phía client lúc kết nối, với điều kiện heartbeat ở server cũng được đặt là không.

> **Cảnh báo (warning)**
>
> **Không nên** tắt heartbeat, trừ khi biết chắc môi trường dùng [TCP keepalive](#tcp-keepalives) trên mọi máy (cả node RabbitMQ lẫn ứng dụng)

Cách khác là dùng giá trị rất cao (ví dụ 1800 giây) ở cả hai đầu để gần như tắt heartbeat, vì frame được gửi quá thưa nên không tạo ra khác biệt thực tế.

Trừ khi dùng [TCP keepalive](#tcp-keepalives) thay thế với khoảng phát hiện không hoạt động đủ thấp, *rất không khuyến khích tắt heartbeat*. Nếu tắt heartbeat, khả năng phát hiện kịp thời bên kia không sẵn sàng sẽ giảm nhiều, điều này *gây rủi ro đáng kể cho an toàn dữ liệu*, nhất là với [publisher](../01-publishing-messages/01-00-publishers.md).

<a id="using-heartbeats-in-java"></a>
## Bật heartbeat với Java client (Enabling Heartbeats with Java Client)

Để cấu hình heartbeat timeout trong Java client, đặt nó bằng `ConnectionFactory#setRequestedHeartbeat` trước khi tạo connection:

```java
ConnectionFactory cf = new ConnectionFactory();

// set the heartbeat timeout to 60 seconds
cf.setRequestedHeartbeat(60);
```

Lưu ý rằng nếu server RabbitMQ được cấu hình heartbeat timeout khác không (đây là mặc định), client chỉ có thể giảm giá trị chứ không thể tăng.

<a id="using-heartbeats-in-dotnet"></a>
## Bật heartbeat với .NET client (Enabling Heartbeats with .NET Client)

Để cấu hình heartbeat timeout trong .NET client, đặt nó bằng `ConnectionFactory.RequestedHeartbeat` trước khi tạo connection:

```csharp
var cf = new ConnectionFactory();

// set the heartbeat timeout to 60 seconds
cf.RequestedHeartbeat = TimeSpan.FromSeconds(60);
```

<a id="stomp"></a>
## Heartbeat trong STOMP (Heartbeats in STOMP)

[STOMP 1.2 có heartbeat](https://stomp.github.io/stomp-specification-1.2.html#Heart-beating). Trong STOMP, heartbeat timeout có thể bất đối xứng: tức client và server có thể dùng giá trị khác nhau. STOMP plugin của RabbitMQ hỗ trợ đầy đủ tính năng này.

Heartbeat trong STOMP phải được chủ động bật. Để bật, dùng header `heart-beat` khi kết nối. Xem ví dụ trong [đặc tả STOMP](https://stomp.github.io/stomp-specification-1.2.html#Heart-beating).

<a id="mqtt"></a>
## Heartbeat trong MQTT (Heartbeats in MQTT)

[MQTT có heartbeat](https://docs.oasis-open.org/mqtt/mqtt/v5.0/os/mqtt-v5.0-os.html#_Toc3901045) dưới tên khác ("keepalive"). MQTT plugin của RabbitMQ hỗ trợ đầy đủ tính năng này.

Keepalive trong MQTT phải được chủ động bật. Để bật, đặt khoảng `keepalive` khi kết nối. Xem ví dụ trong tài liệu của client MQTT bạn dùng.

<a id="shovel-and-federation"></a>
## Heartbeat trong Shovel và Federation plugin (Heartbeats in Shovel and Federation Plugins)

Bên dưới, [Shovel](../06-plugins/06-06-shovel.md) và [Federation](../06-plugins/06-02-federation.md) plugin mở connection tới node RabbitMQ bằng Erlang client. Vì vậy có thể cấu hình chúng dùng giá trị heartbeat mong muốn.

Xem chi tiết ở [tài liệu tham khảo tham số truy vấn của URI AMQP 0-9-1](https://www.rabbitmq.com/docs/uri-query-parameters).

<a id="tcp-keepalives"></a>
## TCP keepalive (TCP Keepalives)

TCP có một cơ chế với mục đích tương tự cơ chế heartbeat (hay keepalive) trong các giao thức nhắn tin và net tick timeout nói ở trên: TCP keepalive. Do giá trị mặc định không phù hợp, không thể coi TCP keepalive là thích hợp sẵn cho giao thức nhắn tin. Tuy nhiên, nếu tinh chỉnh đúng, chúng có thể là cơ chế phòng vệ bổ sung hữu ích trong môi trường không thể trông đợi ứng dụng bật heartbeat hoặc dùng giá trị hợp lý.

Trong một số trường hợp hiếm khi chỉ heartbeat là chưa đủ (ví dụ khi connection dùng giao thức không có cơ chế heartbeat nào), phải cấu hình TCP keepalive dùng giá trị timeout đủ thấp.

TCP keepalive áp dụng cho mọi connection TCP trên một máy, cả đi vào và đi ra. Điều này khiến chúng hữu ích trong tình huống connection đi ra mở/đóng liên tục, ví dụ các link của [Shovel](../06-plugins/06-06-shovel.md) hoặc [Federation](../06-plugins/06-02-federation.md) plugin thường bị tắt rồi bật lại hoặc bị gián đoạn.

Cũng có thể dùng TCP keepalive thay cho heartbeat bằng cách cấu hình chúng với giá trị thấp hơn, tùy hệ thống. Khi đó [có thể tắt heartbeat](#disabling). Lợi ích chính của cách này là mọi connection TCP trên một máy dùng giá trị giống nhau, bất kể giao thức và thư viện client.

Xem chi tiết ở [hướng dẫn về mạng](../../how-to-manage-rabbitmq/06-networking/06-01-networking.md).

<a id="tcp-proxies"></a>
## Heartbeat và TCP proxy (Heartbeats and TCP Proxies)

Một số công cụ mạng (HAproxy, AWS ELB) và thiết bị (load balancer phần cứng) có thể ngắt connection TCP "nhàn rỗi" khi không có hoạt động nào trong một khoảng thời gian. Phần lớn trường hợp, đây là điều không mong muốn.

Khi heartbeat được bật trên connection, nó tạo ra lưu lượng mạng nhẹ theo chu kỳ. Vì vậy heartbeat có tác dụng phụ là bảo vệ các connection client có lúc nhàn rỗi khỏi bị proxy và load balancer đóng sớm.

Với heartbeat timeout 30 giây, connection tạo ra lưu lượng mạng theo chu kỳ khoảng mỗi 15 giây. Hoạt động trong khoảng 5 tới 15 giây là đủ để thỏa giá trị mặc định của phần lớn proxy và load balancer phổ biến. Xem thêm phần về timeout thấp và báo nhầm ở trên.

<a id="troubleshooting"></a>
## Xử lý sự cố với connection còn sống và đã chết (Troubleshooting Active and Defunct Connections)

Node RabbitMQ sẽ [ghi log các connection](../../how-to-manage-rabbitmq/02-configuration/02-02-logging.md#connection-lifecycle-events) bị đóng do lỡ heartbeat. Mọi thư viện client được hỗ trợ chính thức cũng vậy. Xem log của server và client sẽ cho thông tin giá trị và nên là bước xử lý sự cố đầu tiên.

Có thể cần xem các connection mở tới hoặc từ một node, trạng thái, nguồn gốc, tên user và giá trị heartbeat timeout có hiệu lực của chúng. Hướng dẫn [Xử lý sự cố mạng](../../how-to-manage-rabbitmq/06-networking/06-03-troubleshooting-networking.md) giới thiệu tổng quan các công cụ giúp làm việc đó.

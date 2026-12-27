# Xử lý sự cố kết nối mạng (Troubleshooting Network Connectivity)

> Nguồn: <https://www.rabbitmq.com/docs/troubleshooting-networking>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="overview"></a>
## Tổng quan (Overview)

Hướng dẫn này đi kèm hướng dẫn [về mạng](./06-01-networking.md) và tập trung vào xử lý sự cố connection mạng.

Với connection dùng TLS, có thêm một [hướng dẫn xử lý sự cố TLS](./06-04-troubleshooting-ssl.md).

<a id="methodology"></a>
## Phương pháp xử lý sự cố (Troubleshooting Methodology)

Xử lý sự cố kết nối mạng là chủ đề rộng. Có cả những cuốn sách viết về nó. Hướng dẫn này giải thích một phương pháp và các công cụ mạng phổ biến giúp khoanh vùng hiệu quả phần lớn vấn đề thường gặp.

Các giao thức mạng được [phân tầng](https://en.wikipedia.org/wiki/OSI_model#Comparison_with_TCP.2FIP_model). Các vấn đề của chúng cũng vậy. Một chiến lược xử lý sự cố hiệu quả thường dùng phép loại trừ để xác định vấn đề (hoặc nhiều vấn đề), bắt đầu từ các tầng cao. Riêng với công nghệ nhắn tin, các bước sau thường hiệu quả và đủ:

 * [Kiểm tra cấu hình client](#verify-client)
 * [Kiểm tra cấu hình server](#verify-server) bằng [`rabbitmq-diagnostics listeners`](https://www.rabbitmq.com/docs/man/rabbitmq-diagnostics.8), [`rabbitmq-diagnostics status`](https://www.rabbitmq.com/docs/man/rabbitmq-diagnostics.8), [`rabbitmq-diagnostics environment`](https://www.rabbitmq.com/docs/man/rabbitmq-diagnostics.8)
 * Xem [log của server](#server-logs)
 * Kiểm tra việc [phân giải hostname](#hostname-resolution)
 * Kiểm tra [các cổng TCP được dùng và khả năng truy cập chúng](#ports)
 * Kiểm tra [định tuyến IP](#ip-routing)
 * Nếu cần, [bắt và phân tích lưu lượng](#traffic-capture) (traffic capture)
 * Kiểm tra client có [xác thực thành công](../03-authentication-and-authorization/03-00-access-control.md#troubleshooting-authn) không

Khi thực hiện theo thứ tự, các bước này thường giúp xác định nguyên nhân gốc của đại đa số vấn đề mạng. Công cụ và kỹ thuật xử lý sự cố cho các tầng thấp hơn [tầng Internet (mạng)](https://en.wikipedia.org/wiki/Internet_protocol_suite#Internet_layer) nằm ngoài phạm vi hướng dẫn này.

Một số vấn đề chỉ xảy ra trong môi trường có [mức connection churn cao](#detecting-high-connection-churn). Có thể xem các connection của client bằng [management UI](../../how-to-use-rabbitmq/06-plugins/06-01-management.md). Cũng có thể [xem mọi connection TCP của một node và trạng thái của chúng](#inspecting-connections). Thông tin đó được thu thập theo thời gian, kết hợp với log của server, giúp phát hiện connection churn, cạn file descriptor và các vấn đề liên quan.

<a id="verify-client"></a>
## Kiểm tra cấu hình client (Verify Client Configuration)

Mọi lập trình viên và người vận hành đều từng gặp: lỗi gõ, giá trị lỗi thời, vấn đề trong công cụ provisioning, nhầm đường dẫn khóa công khai và khóa riêng, v.v. Bước một là kiểm tra lại cấu hình ứng dụng và client library.

<a id="verify-server"></a>
## Kiểm tra cấu hình server (Verify Server Configuration)

Kiểm tra cấu hình server giúp chứng minh RabbitMQ đang chạy với đúng bộ thiết lập mạng mong đợi. Nó cũng xác nhận node thực sự đang chạy. Các bước khuyến nghị:

 * Bảo đảm node đang chạy bằng [`rabbitmq-diagnostics status`](https://www.rabbitmq.com/docs/man/rabbitmq-diagnostics.8)
 * Kiểm tra [file cấu hình được đặt đúng chỗ và có cú pháp/cấu trúc đúng](../02-configuration/02-00-configure.md#configuration-files)
 * Xem các listener bằng [`rabbitmq-diagnostics listeners`](https://www.rabbitmq.com/docs/man/rabbitmq-diagnostics.8) hoặc mục `listeners` trong [`rabbitmq-diagnostics status`](https://www.rabbitmq.com/docs/man/rabbitmq-diagnostics.8)
 * Xem cấu hình có hiệu lực bằng [`rabbitmq-diagnostics environment`](https://www.rabbitmq.com/docs/man/rabbitmq-diagnostics.8)

Lưu ý ở các phiên bản RabbitMQ cũ, các lệnh `status` và `environment` chỉ có trong [rabbitmqctl](https://www.rabbitmq.com/docs/man/rabbitmqctl.8): [`rabbitmqctl status`](https://www.rabbitmq.com/docs/man/rabbitmqctl.8), v.v. Ở các phiên bản hiện đại, dùng công cụ nào để chạy các lệnh đó cũng được, nhưng [rabbitmq-diagnostics](https://www.rabbitmq.com/docs/man/rabbitmq-diagnostics.8) là công cụ mà phần lớn tài liệu hướng dẫn khuyến nghị.

Mục listeners trông như sau:

```ini
Interface: [::], port: 25672, protocol: clustering, purpose: inter-node and CLI tool communication
Interface: [::], port: 5672, protocol: amqp, purpose: AMQP 0-9-1 and AMQP 1.0
Interface: [::], port: 5671, protocol: amqp/ssl, purpose: AMQP 0-9-1 and AMQP 1.0 over TLS
Interface: [::], port: 15672, protocol: http, purpose: HTTP API
Interface: [::], port: 15671, protocol: https, purpose: HTTP API over TLS (HTTPS)
Interface: [::], port: 1883, protocol: mqtt, purpose: MQTT
```

Trong ví dụ trên, node có 6 listener TCP:

 * Giao tiếp [giữa các node](../07-clustering/07-01-clustering.md) và với [công cụ CLI](../01-cli/01-00-cli.md) trên cổng `25672`
 * Listener AMQP 0-9-1 (và 1.0, nếu bật) cho connection không dùng TLS trên cổng `5672`
 * Listener AMQP 0-9-1 (và 1.0, nếu bật) cho connection có TLS trên cổng `5671`
 * Các listener [HTTP API](../../how-to-use-rabbitmq/06-plugins/06-01-management.md) trên cổng 15672 (HTTP) và 15671 (HTTPS)
 * Listener [MQTT](../../how-to-use-rabbitmq/06-plugins/06-11-mqtt.md) cho connection không dùng TLS, cổng 1883

Trong ví dụ thứ hai, node có 4 listener TCP:

 * Giao tiếp [giữa các node](../07-clustering/07-01-clustering.md) và với [công cụ CLI](../01-cli/01-00-cli.md) trên cổng `25672`
 * Listener AMQP 0-9-1 (và 1.0, nếu bật) cho connection không dùng TLS, `5672`
 * Listener AMQP 0-9-1 (và 1.0, nếu bật) cho connection có TLS, `5671`
 * Listener [HTTP API](../../how-to-use-rabbitmq/06-plugins/06-01-management.md) trên cổng 15672 (chỉ HTTP)

Mọi listener đều bind vào tất cả interface có sẵn.

Xem các listener TCP node dùng giúp phát hiện cấu hình cổng không chuẩn, các plugin giao thức (vd. [MQTT](../../how-to-use-rabbitmq/06-plugins/06-11-mqtt.md)) đáng lẽ phải được cấu hình nhưng chưa, trường hợp node bị giới hạn ở chỉ vài interface mạng, v.v. Nếu một cổng không có trong danh sách listener, nghĩa là node không thể nhận connection nào trên cổng đó.

<a id="server-logs"></a>
## Xem log của server (Inspect Server Logs)

Node RabbitMQ [ghi log](../02-configuration/02-02-logging.md) các [sự kiện vòng đời connection](../02-configuration/02-02-logging.md#connection-lifecycle-events) chính của client. Connection TCP phải được thiết lập thành công và phía bên kia phải gửi ít nhất 1 byte dữ liệu thì connection mới được coi là (và ghi log là) đã nhận.

Từ điểm này, việc bắt tay và thương lượng connection diễn ra theo đặc tả của giao thức nhắn tin được dùng, vd. AMQP 0-9-1, AMQP 1.0 hoặc MQTT.

Nếu không có sự kiện nào được ghi log, nghĩa là hoặc không có connection TCP đi vào nào thành công, hoặc chúng không gửi dữ liệu nào.

<a id="hostname-resolution"></a>
## Phân giải hostname (Hostname Resolution)

Ứng dụng rất thường dùng hostname hoặc URI chứa hostname khi kết nối tới RabbitMQ. [dig](https://en.wikipedia.org/wiki/Dig_(command)) và [nslookup](https://en.wikipedia.org/wiki/Nslookup) là các công cụ thường dùng để xử lý sự cố phân giải hostname.

<a id="ports"></a>
## Truy cập cổng (Port Access)

Ngoài vấn đề phân giải hostname và định tuyến IP, việc connection từ bên ngoài không truy cập được cổng TCP là lý do phổ biến khiến connection của client thất bại. [telnet](https://en.wikipedia.org/wiki/Telnet) là công cụ rất tối giản thường dùng để kiểm tra connection TCP tới một hostname và cổng cụ thể.

Ví dụ sau dùng `telnet` để kết nối tới host `localhost` trên cổng `5672`. Có một node đang chạy với cấu hình mặc định trên `localhost` và không có gì chặn truy cập cổng, nên connection thành công. Sau đó nhập `12345` rồi nhấn Enter. Dữ liệu này được gửi tới node trên connection đã mở.

Vì `12345` không phải header giao thức AMQP 0-9-1 hay AMQP 1.0 đúng, server đóng connection TCP:

```bash
telnet localhost 5672
# => Trying ::1...
# => Connected to localhost.
# => Escape character is '^]'.
12345 # enter this and hit Enter to send
# => AMQP	Connection closed by foreign host.
```

Sau khi connection `telnet` thành công, dùng `Control + ]` rồi `Control + D` để thoát.

Ví dụ sau kết nối tới `localhost` trên cổng `5673`. Connection thất bại (bị hệ điều hành từ chối) vì không có tiến trình nào lắng nghe trên cổng đó.

```bash
telnet localhost 5673
# => Trying ::1...
# => telnet: connect to address ::1: Connection refused
# => Trying 127.0.0.1...
# => telnet: connect to address 127.0.0.1: Connection refused
# => telnet: Unable to connect to remote host
```

Connection `telnet` thất bại hoặc timeout gợi ý mạnh rằng có proxy, load balancer hoặc tường lửa chặn connection đi vào trên cổng đích. Cũng có thể do tiến trình RabbitMQ không chạy trên node đích hoặc dùng cổng không chuẩn. Nên loại trừ các khả năng đó ở bước kiểm tra lại cấu hình listener của server.

Có rất nhiều công cụ và sản phẩm tường lửa, proxy, load balancer. [iptables](https://en.wikipedia.org/wiki/Iptables) là tường lửa thường dùng trên Linux và các hệ thống kiểu UNIX khác. Trên Web không thiếu hướng dẫn về `iptables`.

Có thể xem các cổng đang mở, connection TCP và UDP của một node bằng [netstat](https://en.wikipedia.org/wiki/Netstat), [ss](https://linux.die.net/man/8/ss), [lsof](https://en.wikipedia.org/wiki/Lsof).

Ví dụ sau dùng `lsof` để hiển thị các tiến trình hệ điều hành lắng nghe trên cổng 5672 và dùng IPv4:

```ini
sudo lsof -n -i4TCP:5672 | grep LISTEN
```

Tương tự, với các chương trình dùng IPv6:

```ini
sudo lsof -n -i6TCP:5672 | grep LISTEN
```

Trên cổng 1883:

```ini
sudo lsof -n -i4TCP:1883 | grep LISTEN
```

```ini
sudo lsof -n -i6TCP:1883 | grep LISTEN
```

Nếu các lệnh trên không cho kết quả nào, nghĩa là không có tiến trình cục bộ nào lắng nghe trên cổng đó.

Ví dụ sau dùng `ss` để hiển thị các socket TCP đang lắng nghe dùng IPv4 và tiến trình tương ứng:

```ini
sudo ss --tcp -f inet --listening --numeric --processes
```

Tương tự, với các socket TCP dùng IPv6:

```ini
sudo ss --tcp -f inet6 --listening --numeric --processes
```

Danh sách cổng mà RabbitMQ và các plugin dùng xem ở [hướng dẫn về mạng](./06-01-networking.md#ports). Nói chung, tường lửa và proxy phải cho phép mọi cổng dùng cho connection từ bên ngoài.

Có thể dùng `rabbitmq-diagnostics listeners` và `rabbitmq-diagnostics status` để liệt kê các listener đang bật và cổng của chúng trên node RabbitMQ.

<a id="ip-routing"></a>
## Định tuyến IP (IP Routing)

Các giao thức nhắn tin RabbitMQ hỗ trợ dùng TCP và cần định tuyến IP giữa client và host RabbitMQ hoạt động được. Có một số công cụ và kỹ thuật để kiểm tra định tuyến IP giữa hai host. [traceroute](https://en.wikipedia.org/wiki/Traceroute) và [ping](https://en.wikipedia.org/wiki/Ping_(networking_utility)) là hai lựa chọn phổ biến có trên nhiều hệ điều hành. Phần lớn công cụ xem bảng định tuyến là riêng cho từng hệ điều hành.

Lưu ý cả `traceroute` và `ping` dùng [ICMP](https://en.wikipedia.org/wiki/Internet_Control_Message_Protocol) trong khi client library của RabbitMQ và connection giữa các node dùng TCP. Vì vậy chỉ riêng việc `ping` thành công không bảo đảm client kết nối được.

Cả `traceroute` và `ping` đều có các công cụ Web và GUI xây trên chúng.

<a id="traffic-capture"></a>
## Bắt lưu lượng (Capturing Traffic)

Có thể xem, lọc và phân tích mọi hoạt động mạng bằng cách bắt lưu lượng (traffic capture).

[tcpdump](https://en.wikipedia.org/wiki/Tcpdump) và công cụ GUI cùng loại [Wireshark](https://www.wireshark.org) là chuẩn của ngành để bắt, lọc và phân tích lưu lượng. Cả hai hỗ trợ mọi giao thức RabbitMQ hỗ trợ. Xem tổng quan ở hướng dẫn [Dùng Wireshark với RabbitMQ](https://www.rabbitmq.com/amqp-wireshark).

<a id="tls"></a>
## Connection TLS (TLS Connections)

Với connection dùng TLS, có một [hướng dẫn xử lý sự cố TLS](./06-04-troubleshooting-ssl.md) riêng.

Khi áp dụng TLS, điều quan trọng là bảo đảm client dùng đúng cổng để kết nối (xem [danh sách cổng](./06-01-networking.md#ports)) và được chỉ định dùng TLS (thực hiện nâng cấp TLS). Client không được cấu hình dùng TLS vẫn kết nối thành công tới cổng server có bật TLS, nhưng connection của nó sau đó sẽ timeout vì nó không bao giờ thực hiện nâng cấp TLS mà server chờ đợi.

Client bật TLS kết nối tới cổng không bật TLS sẽ kết nối thành công và thử nâng cấp TLS, điều mà server không chờ đợi, gây ra exception ở bộ phân tích giao thức. Các exception như vậy được server ghi log.

<a id="inspecting-connections"></a>
## Xem các connection (Inspecting Connections)

Có thể xem các cổng đang mở, connection TCP và UDP của một node bằng [netstat](https://en.wikipedia.org/wiki/Netstat), [ss](https://linux.die.net/man/8/ss), [lsof](https://en.wikipedia.org/wiki/Lsof).

Ví dụ sau dùng `netstat` để liệt kê mọi socket connection TCP bất kể trạng thái và interface. Địa chỉ IP được hiển thị dạng số thay vì phân giải thành tên miền. Tên chương trình được in cạnh giá trị cổng dạng số (thay vì tên giao thức).

```bash
sudo netstat --all --numeric --tcp --programs
```

Có thể xem cả connection đi vào (client, các node khác, công cụ CLI) và đi ra (các node khác, link Federation và Shovel) theo cách này.

Có thể dùng [`rabbitmqctl list_connections`](https://www.rabbitmq.com/docs/man/rabbitmqctl.8), [management UI](../../how-to-use-rabbitmq/06-plugins/06-01-management.md) để xem thêm các thuộc tính của connection, một số riêng cho RabbitMQ hoặc giao thức nhắn tin:

 * Lưu lượng mạng, cả đi vào và đi ra
 * Giao thức nhắn tin (tầng ứng dụng) được dùng
 * Virtual host của connection
 * Thời điểm kết nối
 * Username
 * Số channel
 * Chi tiết client library (tên, phiên bản, capability)
 * Timeout heartbeat có hiệu lực
 * Chi tiết TLS

Kết hợp thông tin connection từ management UI hoặc công cụ CLI với thông tin của `netstat` hoặc `ss` có thể giúp xử lý sự cố các ứng dụng, instance ứng dụng và client library hoạt động sai.

Phần lớn metric connection quan trọng có thể được thu thập, tổng hợp và [giám sát](../../how-to-monitor-rabbitmq/monitoring.md) bằng [Prometheus và Grafana](../../how-to-monitor-rabbitmq/01-prometheus.md).

<a id="detecting-high-connection-churn"></a>
## Phát hiện connection churn cao (Detecting High Connection Churn)

Connection churn cao (nhiều connection được mở rồi đóng sau một thời gian ngắn) [có thể dẫn tới cạn tài nguyên](./06-01-networking.md#dealing-with-high-connection-churn). Vì vậy điều quan trọng là nhận diện được các tình huống như vậy. `netstat` và `ss` là các lựa chọn phổ biến nhất để [xem connection TCP](#inspecting-connections). Nhiều connection ở trạng thái `TIME_WAIT` có khả năng là triệu chứng của connection churn cao. Nhiều connection ở các trạng thái khác `ESTABLISHED` cũng có thể là triệu chứng đáng điều tra.

Có thể tìm thấy bằng chứng về các connection tồn tại ngắn trong file log của RabbitMQ. Đây là ví dụ một connection như vậy chỉ kéo dài vài mili giây:

```ini
2018-06-17 16:23:29.851 [info] <0.634.0> accepting AMQP connection <0.634.0> (127.0.0.1:58588 -> 127.0.0.1:5672)
2018-06-17 16:23:29.853 [info] <0.634.0> connection <0.634.0> (127.0.0.1:58588 -> 127.0.0.1:5672): user 'guest' authenticated and granted access to vhost '/'
2018-06-17 16:23:29.855 [info] <0.634.0> closing AMQP connection <0.634.0> (127.0.0.1:58588 -> 127.0.0.1:5672, vhost: '/', user: 'guest')
```

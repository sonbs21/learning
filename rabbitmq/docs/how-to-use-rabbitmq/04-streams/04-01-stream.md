# Stream Plugin

> Nguồn: <https://www.rabbitmq.com/docs/stream>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="overview"></a>
## Tổng quan (Overview)

Stream là cấu trúc dữ liệu bền và có nhân bản, mô hình hóa một log chỉ cho ghi thêm (append-only) với ngữ nghĩa consumer không phá hủy.

Tính năng này có trong mọi [dòng phiên bản đang được duy trì](https://www.rabbitmq.com/release-information).

Có thể dùng stream như một queue AMQP 0.9.1 thông thường, hoặc qua plugin [giao thức nhị phân riêng](https://github.com/rabbitmq/rabbitmq-server/blob/v4.2.x/deps/rabbitmq_stream/docs/PROTOCOL.adoc) cùng (các) client tương ứng. Xem [trang so sánh RabbitMQ core với stream plugin](./04-03-stream-core-plugin-comparison.md) để có bảng tính năng.

Trang này trình bày Stream plugin, cho phép tương tác với stream bằng [giao thức nhị phân mới](https://github.com/rabbitmq/rabbitmq-server/blob/v4.2.x/deps/rabbitmq_stream/docs/PROTOCOL.adoc). Để có cái nhìn tổng quan về các khái niệm và cách vận hành stream, xem [hướng dẫn về RabbitMQ streams](./04-00-streams.md).

Một hướng dẫn đi kèm khác, [Stream Client Connections](./04-02-stream-connections.md), giải thích client giao thức stream nên kết nối tới node nào của cluster để dữ liệu gần nhất và hiệu quả nhất (thông lượng, độ trễ).

> **Thông tin (info)**
>
> Client library cho giao thức RabbitMQ stream có trên nhiều nền tảng phổ biến. Dưới đây là một số trong đó. Những thư viện có dấu tích (&#x2713;) được RabbitMQ Core Team hỗ trợ chính thức

* [&#x2713; RabbitMQ Java Stream Client](https://github.com/rabbitmq/rabbitmq-stream-java-client)
* [&#x2713; RabbitMQ Golang Stream Client](https://github.com/rabbitmq/rabbitmq-stream-go-client)
* [&#x2713; RabbitMQ .NET Stream Client](https://github.com/rabbitmq/rabbitmq-stream-dotnet-client)
* [&#x2713; RabbitMQ Rust Stream Client](https://github.com/rabbitmq/rabbitmq-stream-rust-client)
* [&#x2713; RabbitMQ Python Stream Client (rstream)](https://pypi.org/project/rstream/)
* [RabbitMQ Python Stream Client (rbfly)](https://gitlab.com/wrobell/rbfly)
* [RabbitMQ NodeJS Stream Client](https://github.com/coders51/rabbitmq-stream-js-client)
* [RabbitMQ C++ Stream Client](https://github.com/coveooss/hareflow)
* [RabbitMQ C Stream Client](https://github.com/GianfrancoGGL/rabbitmq-stream-c-client)
* [RabbitMQ Elixir Stream Client](https://github.com/VictorGaiva/rabbitmq-stream)
* [RabbitMQ Erlang Stream Client (lake)](https://gitlab.com/evnu/lake)

Dùng [Stream PerfTest](https://github.com/rabbitmq/rabbitmq-stream-perf-test) để mô phỏng khối lượng công việc và đo hiệu năng hệ thống RabbitMQ stream của bạn.

<a id="enabling-plugin"></a>
## Bật plugin (Enabling the Plugin)

Stream plugin có sẵn trong bản phân phối RabbitMQ. Trước khi client kết nối được, phải bật plugin bằng [rabbitmq-plugins](../../how-to-manage-rabbitmq/01-cli/01-00-cli.md):

```bash
rabbitmq-plugins enable rabbitmq_stream
```

<a id="configuration"></a>
## Cấu hình plugin (Plugin Configuration)

<a id="tcp-listeners"></a>
### TCP listener (TCP Listeners)

Khi không có cấu hình nào, Stream Adapter lắng nghe trên mọi network interface ở cổng 5552, với tài khoản đăng nhập mặc định là `guest`/`guest`.

Có thể đổi cổng mà stream listener lắng nghe bằng [`rabbitmq.conf`](../../how-to-manage-rabbitmq/02-configuration/02-00-configure.md#configuration-files).

Dưới đây là file cấu hình tối giản, đổi cổng của listener thành 12345:

```ini
stream.listeners.tcp.1 = 12345
```

còn cấu hình đổi listener để chỉ lắng nghe trên localhost (cho cả IPv4 và IPv6) sẽ như sau:

```ini
stream.listeners.tcp.1 = 127.0.0.1:5552
stream.listeners.tcp.2 = ::1:5552
```

<a id="tcp-listeners-options"></a>
### Tùy chọn của TCP listener (TCP Listener Options)

Plugin hỗ trợ cấu hình các tùy chọn của TCP listener.

Các thiết lập dùng chung tiền tố `stream.tcp_listen_options`, và điều khiển những thứ như kích thước bộ đệm TCP, độ dài hàng đợi connection TCP đến, có bật [TCP keepalive](../07-protocols/07-04-heartbeats.md#tcp-keepalives) hay không, v.v. Xem chi tiết ở [hướng dẫn Networking](../../how-to-manage-rabbitmq/06-networking/06-01-networking.md).

```ini
stream.listeners.tcp.1 = 127.0.0.1:5552
stream.listeners.tcp.2 = ::1:5552

stream.tcp_listen_options.backlog = 4096
stream.tcp_listen_options.recbuf  = 131072
stream.tcp_listen_options.sndbuf  = 131072

stream.tcp_listen_options.keepalive = true
stream.tcp_listen_options.nodelay   = true

stream.tcp_listen_options.exit_on_close = true
stream.tcp_listen_options.send_timeout  = 120
```

<a id="heartbeats"></a>
### Thời gian chờ heartbeat (Heartbeat Timeout)

Giá trị `heartbeat timeout` quy định sau bao lâu thì RabbitMQ và client library coi connection TCP phía bên kia là không truy cập được (đã ngừng hoạt động).

Các giao thức nhắn tin mà RabbitMQ hỗ trợ cũng dùng một [cơ chế tương tự](../07-protocols/07-04-heartbeats.md).

Giá trị mặc định cho connection giao thức stream là 60 giây.

```ini
# use a lower heartbeat timeout value
stream.heartbeat = 20
```

Đặt thời gian chờ heartbeat quá thấp có thể dẫn tới báo động giả (bên kia bị coi là không khả dụng dù thực tế không phải vậy) do nghẽn mạng tạm thời, flow control ngắn hạn của server, v.v.

Cần tính tới điều này khi chọn giá trị.

Phản hồi trong nhiều năm từ người dùng và người duy trì client library cho thấy giá trị dưới 5 giây khá dễ gây báo động giả, còn giá trị từ 1 giây trở xuống thì rất dễ. Với hầu hết môi trường, khoảng 5 đến 20 giây là tối ưu.

<a id="flow-control"></a>
### Flow control (Flow Control)

Publisher nhanh có thể làm broker quá tải nếu broker không ghi và nhân bản kịp các message đi vào. Vì vậy mỗi connection có số message chưa được confirm tối đa trước khi bị chặn (`initial_credits`, mặc định 50.000). Connection được bỏ chặn khi một số message nhất định đã được confirm (`credits_required_for_unblocking`, mặc định 12.500). Bạn có thể đổi các giá trị này theo khối lượng công việc của mình:

```ini
stream.initial_credits = 100000
stream.credits_required_for_unblocking = 25000
```

Giá trị cao có thể cải thiện thông lượng publish, đổi lại tốn bộ nhớ hơn (có thể khiến broker crash). Giá trị thấp có thể giúp xử lý trường hợp có nhiều connection publish với tốc độ vừa phải.

Thiết lập này chỉ áp dụng cho **publisher**, không áp dụng cho consumer.

<a id="consumer-credit-flow"></a>
### Luồng credit của consumer (Consumer Credit Flow)

Phần này trình bày cơ chế luồng credit của giao thức stream, cho phép consumer điều khiển cách broker gửi message.

Consumer cung cấp số credit ban đầu khi tạo [subscription](https://github.com/rabbitmq/rabbitmq-server/blob/v3.12.x/deps/rabbitmq_stream/docs/PROTOCOL.adoc#subscribe). Một credit ứng với một *chunk* message mà broker được phép gửi cho consumer.

*Chunk* là một lô message. Đây là đơn vị lưu trữ và truyền tải dùng trong RabbitMQ Stream, tức message được lưu liền nhau trong chunk và được [giao](https://github.com/rabbitmq/rabbitmq-server/blob/v3.12.x/deps/rabbitmq_stream/docs/PROTOCOL.adoc#deliver) theo chunk. Một chunk có thể gồm từ một tới vài nghìn message, tùy tốc độ message đi vào.

Vậy nếu consumer tạo subscription với 5 credit ban đầu, broker sẽ gửi 5 chunk message. Broker trừ một credit mỗi lần giao một chunk. Khi subscription không còn credit, broker ngừng gửi message. Nên trong ví dụ này, broker sẽ ngừng gửi message cho subscription sau khi giao 5 chunk. Đó thường không phải điều ta muốn, nên consumer có thể cung cấp thêm [credit](https://github.com/rabbitmq/rabbitmq-server/blob/v3.12.x/deps/rabbitmq_stream/docs/PROTOCOL.adoc#credit) cho subscription để nhận thêm message.

Việc cung cấp credit là do consumer (tức client library và/hoặc ứng dụng) quyết định, tùy nó xử lý message nhanh tới đâu. Ta muốn message chảy liên tục, nên một quy tắc dễ nhớ là tạo subscription với ít nhất 2 credit và cấp một credit mỗi khi có chunk mới. Nhờ vậy luôn có message đang đi trên mạng và consumer luôn bận, không phải ngồi chờ.

Với cơ chế luồng credit này, consumer được chọn cách broker giao message cho mình. Điều đó giúp consumer không bị quá tải hoặc nhàn rỗi. Luồng credit được thể hiện cho ứng dụng thế nào là tùy client library; không có thiết lập nào phía server để thay đổi hành vi này.

<a id="advertised-host-port"></a>
### Host và port được công bố (Advertised Host and Port)

Giao thức stream cho phép khám phá topology của stream, tức leader và các replica của một tập stream nằm ở đâu trong cluster. Nhờ đó client có thể chọn kết nối tới node phù hợp để làm việc với stream: node leader để publish, một replica để tiêu thụ. Mặc định, node trả về hostname và cổng listener của nó. Điều này ổn với hầu hết trường hợp, nhưng không phải luôn luôn (có proxy nằm giữa các node của cluster và client, node của cluster và/hoặc client chạy trong container, v.v.).

Các khóa `advertised_host` và `advertised_port` cho phép chỉ định thông tin mà node broker trả về khi được hỏi topology của stream. Có thể đặt chúng theo hạ tầng của mình, để client kết nối được tới các node của cluster:

```ini
stream.advertised_host = rabbitmq-1
stream.advertised_port = 12345
```

[Hướng dẫn kết nối của stream client](./04-02-stream-connections.md) giải thích vì sao một số kiểu triển khai cần các thiết lập `advertised_host` và `advertised_port`.

Các mục cấu hình này có [phiên bản tương ứng cho TLS](#tls) (`advertised_tls_host` và `advertised_tls_port`).

<a id="frame-size"></a>
### Kích thước frame tối đa (Maximum Frame Size)

Giao thức RabbitMQ Stream có giới hạn kích thước frame tối đa. Mặc định là 1 MiB và có thể tăng nếu cần:

```ini
# in bytes
stream.frame_max = 2097152
```

<a id="tls"></a>
## Hỗ trợ TLS (TLS Support)

Để dùng TLS cho connection stream, [phải cấu hình TLS](../../how-to-manage-rabbitmq/06-networking/06-02-ssl.md) trong broker. Để bật connection stream có TLS, thêm TLS listener cho stream bằng các khóa cấu hình `stream.listeners.ssl.*`.

Plugin dùng chứng chỉ và khóa của server RabbitMQ core (giống các listener AMQP 0-9-1 và AMQP 1.0):

```ini
ssl_options.cacertfile = /path/to/tls/ca_certificate.pem
ssl_options.certfile   = /path/to/tls/server_certificate.pem
ssl_options.keyfile    = /path/to/tls/server_key.pem
ssl_options.verify     =  verify_peer
ssl_options.fail_if_no_peer_cert = true

stream.listeners.tcp.1 = 5552
# default TLS-enabled port for stream connections
stream.listeners.ssl.1 = 5551
```

Cấu hình này tạo một TCP listener thông thường ở cổng 5552 và một TLS listener ở cổng 5551.

Khi đã thiết lập TLS listener, có thể bạn muốn tắt mọi listener không TLS. Cấu hình như sau:

```ini
stream.listeners.tcp   = none
stream.listeners.ssl.1 = 5551
```

Giống như với [connection thường](#advertised-host-port), có thể cấu hình host và port TLS được công bố. Khi dùng TLS, plugin trả về metadata sau:

* hostname: `advertised_host` nếu có đặt, hoặc hostname nếu `advertised_host` không được đặt
* port: cổng TLS hiện tại

Có thể ghi đè hành vi này bằng cách đặt cùng lúc hoặc riêng lẻ các mục cấu hình `advertised_tls_host` và `advertised_tls_port`:

```ini
stream.advertised_host = private-rabbitmq-1
stream.advertised_port = 12345
stream.advertised_tls_host = public-rabbitmq-1
stream.advertised_tls_port = 12344
```

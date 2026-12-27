# Mạng và RabbitMQ (Networking and RabbitMQ)

> Nguồn: <https://www.rabbitmq.com/docs/networking>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="overview"></a>
## Tổng quan (Overview)

Client giao tiếp với RabbitMQ qua mạng. Mọi giao thức broker hỗ trợ đều dựa trên TCP. Cả RabbitMQ và hệ điều hành đều có nhiều thông số điều chỉnh được. Một số liên quan trực tiếp tới hoạt động TCP và IP, số khác liên quan tới các giao thức tầng ứng dụng như TLS. Hướng dẫn này trình bày nhiều chủ đề liên quan tới mạng trong ngữ cảnh RabbitMQ.

Một số tham số được bàn tới là riêng cho từng hệ điều hành. Khi nói về các chủ đề riêng của hệ điều hành, hướng dẫn này tập trung vào Linux, vì đó là nền tảng phổ biến nhất để triển khai RabbitMQ.

Mạng là chủ đề rất rộng. Vì vậy hướng dẫn này trình bày nhiều chủ đề, như

 * [Các interface](#interfaces) mà node lắng nghe connection của client
 * Ưu tiên phiên bản IP: [dual stack](#dual-stack), [chỉ IPv6](#single-stack-ipv6) và [chỉ IPv4](#single-stack-ipv4)
 * [Các cổng](#ports) dùng bởi client, [lưu lượng giữa các node](#distribution-port-range) trong cluster và [công cụ CLI](../01-cli/01-00-cli.md)
 * [Hỗ trợ IPv6](#distribution-ipv6) cho lưu lượng giữa các node
 * [TLS](#tls-support) cho connection của client
 * Tinh chỉnh cho [số lượng lớn connection đồng thời](#tuning-for-large-number-of-connections)
 * Các tình huống [connection churn cao ở client](#dealing-with-high-connection-churn) và cạn tài nguyên
 * Kích thước buffer TCP (ảnh hưởng tới [throughput](#tuning-for-throughput-tcp-buffers) và [lượng memory dùng cho mỗi connection](#tuning-for-large-number-of-connections-tcp-buffer-size))
 * Các chủ đề liên quan tới [phân giải hostname](#dns), như [tra cứu DNS ngược](#dns-reverse-dns-lookups)
 * Interface và cổng cho [giao tiếp giữa các node](#distribution)
 * [epmd](#epmd) và vai trò của nó trong giao tiếp giữa các node
 * Cách [tạm ngưng và khôi phục listener](#listener-suspension) để tạm dừng rồi nhận lại connection mới của client
 * Các thiết lập socket TCP khác
 * Hỗ trợ [Proxy protocol](#proxy-protocol) cho connection của client
 * Các thiết lập và giới hạn TCP của kernel (vd. [TCP keepalive](#tcp-keepalives) và [giới hạn file handle mở](#open-file-handle-limit))
 * Cách cho phép Erlang runtime nhận connection đi vào khi bật [MacOS Application Firewall](#firewalls-mac-os)
 * [Tinh chỉnh ở mức hệ điều hành](#os-tuning) liên quan tới mạng

Ngoại trừ các tham số kernel của hệ điều hành và DNS, mọi thiết lập của RabbitMQ đều được [cấu hình qua file cấu hình RabbitMQ](../02-configuration/02-00-configure.md).

Mạng là chủ đề rộng. Có nhiều tùy chọn cấu hình có thể ảnh hưởng tốt hoặc xấu tới một số workload nhất định. Vì vậy hướng dẫn này không cố làm tài liệu tham chiếu đầy đủ mà chỉ liệt kê các tham số chính điều chỉnh được và làm điểm khởi đầu.

Ngoài ra, hướng dẫn này chạm tới một số chủ đề liên quan chặt chẽ với mạng, như

 * Hostname, [phân giải hostname và DNS](#dns)
 * [ghi log vòng đời connection](#logging)
 * [Heartbeat](#heartbeats) (còn gọi là keepalive)
 * [proxy và load balancer](#intermediaries)

Các sản phẩm thương mại [VMware Tanzu RabbitMQ](https://docs.vmware.com/en/VMware-RabbitMQ-for-Kubernetes/index.html) có tính năng [nén trong cluster](https://docs.vmware.com/en/VMware-Tanzu-RabbitMQ-for-Kubernetes/3.13/tanzu-rabbitmq-kubernetes/clustering-compression-rabbitmq.html). Link tài liệu trên dẫn tới sản phẩm thương mại Tanzu RabbitMQ for Kubernetes.

Phương pháp [xử lý sự cố liên quan tới mạng](./06-03-troubleshooting-networking.md) được trình bày trong một hướng dẫn riêng.

<a id="interfaces"></a>
## Interface mạng cho connection của client (Network Interfaces for Client Connections)

Để RabbitMQ nhận connection của client, nó cần bind vào một hoặc nhiều interface và lắng nghe trên các cổng (theo từng giao thức). Một cặp interface/cổng như vậy gọi là listener trong cách gọi của RabbitMQ. Listener được cấu hình bằng các tùy chọn cấu hình `listeners.tcp.*`.

Listener TCP cấu hình cả interface lẫn cổng. Ví dụ sau minh họa cách cấu hình listener AMQP 0-9-1 và AMQP 1.0 dùng một IP cụ thể và cổng tiêu chuẩn:

```ini
listeners.tcp.1 = 192.168.1.99:5672
```

Theo mặc định, RabbitMQ lắng nghe trên cổng 5672 ở **mọi interface có sẵn**. Có thể giới hạn connection của client vào một tập interface hoặc thậm chí chỉ một, ví dụ chỉ các interface IPv6. Các phần tiếp theo minh họa cách làm.

<a id="dual-stack"></a>
### Lắng nghe trên interface dual stack (cả IPv4 và IPv6) (Listening on Dual Stack (Both IPv4 and IPv6) Interfaces)

Ví dụ sau minh họa cách cấu hình RabbitMQ chỉ lắng nghe trên localhost cho cả IPv4 và IPv6:

```ini
listeners.tcp.1 = 127.0.0.1:5672
listeners.tcp.2 = ::1:5672
```

Với kernel Linux và bản Windows hiện đại, khi chỉ định một cổng và RabbitMQ được cấu hình lắng nghe trên mọi địa chỉ IPv6 nhưng IPv4 không bị tắt tường minh, địa chỉ IPv4 cũng được bao gồm, nên

```ini
listeners.tcp.1 = :::5672
```

tương đương với

```ini
listeners.tcp.1 = 0.0.0.0:5672
listeners.tcp.2 = :::5672
```

<a id="single-stack-ipv6"></a>
### Chỉ lắng nghe trên interface IPv6 (Listening on IPv6 Interfaces Only)

Trong ví dụ này RabbitMQ chỉ lắng nghe trên một interface IPv6:

```ini
listeners.tcp.1 = fe80::2acf:e9ff:fe17:f97b:5672
```

Trong môi trường chỉ có IPv6, node cũng phải được cấu hình [dùng IPv6 cho giao tiếp giữa các node và connection của công cụ CLI](#distribution-ipv6).

<a id="single-stack-ipv4"></a>
### Chỉ lắng nghe trên interface IPv4 (Listening on IPv4 Interfaces Only)

Trong ví dụ này RabbitMQ chỉ lắng nghe trên một interface IPv4 có địa chỉ IP chỉ định:

```ini
listeners.tcp.1 = 192.168.1.99:5672 # Plain AMQP
listeners.ssl.1 = 192.168.1.99:5671 # TLS (AMQPS)
```

Có thể tắt connection không dùng TLS bằng cách tắt mọi listener TCP thông thường. Khi đó chỉ client [bật TLS](./06-02-ssl.md) mới kết nối được:

```ini
# deactivates non-TLS listeners, only TLS-enabled (activated) clients will be able to connect
listeners.tcp = none

listeners.ssl.default = 5671

ssl_options.cacertfile = /path/to/ca_certificate.pem
ssl_options.certfile   = /path/to/server_certificate.pem
ssl_options.keyfile    = /path/to/server_key.pem
ssl_options.verify     = verify_peer
ssl_options.fail_if_no_peer_cert = false
```

<a id="unix-domain-socket"></a>
### Lắng nghe trên Unix domain socket (Listening on a Unix Domain Socket)

Listener có thể bind vào một Unix domain socket thay vì một interface TCP. Điều này hữu ích khi client kết nối từ cùng host và không muốn chịu chi phí phụ trội cũng như bề mặt tấn công của một cổng TCP.

Listener Unix domain socket được cấu hình bằng cùng các tùy chọn `listeners.tcp.*` (hoặc `listeners.ssl.*`) như listener TCP. Giá trị là đường dẫn socket có tiền tố `unix:` (hoặc `local:` tương đương), theo sau bởi `:0` ở vị trí số cổng:

```ini
listeners.tcp.1 = unix:/var/run/rabbitmq/rabbitmq.sock:0
```

Tiền tố `unix:` và `local:` dùng thay cho nhau được. Phần đuôi `:0` là bắt buộc: Unix domain socket không có cổng, nên thành phần cổng phải là `0`.

Một node có thể phục vụ đồng thời cả listener TCP và Unix domain socket:

```ini
listeners.tcp.1 = 192.168.1.99:5672
listeners.tcp.2 = unix:/var/run/rabbitmq/rabbitmq.sock:0
```

> **Thông tin (info)**
>
> Client phải hỗ trợ kết nối qua Unix domain socket thì mới dùng được loại listener này. Xem tài liệu của client library bạn dùng để biết chi tiết.

<a id="ports"></a>
## Truy cập cổng (Port Access)

Node RabbitMQ bind vào các cổng (mở socket TCP server) để nhận connection của client và công cụ CLI. Các tiến trình và công cụ khác như SELinux có thể ngăn RabbitMQ bind vào một cổng. Khi đó, node sẽ không khởi động được.

Công cụ CLI, client library và node RabbitMQ cũng mở connection (socket TCP client). Tường lửa có thể ngăn node và công cụ CLI giao tiếp với nhau. Hãy bảo đảm truy cập được các cổng sau:

 * 4369: [epmd](http://erlang.org/doc/man/epmd.html), dịch vụ peer discovery dùng bởi node RabbitMQ và công cụ CLI
 * 5672, 5671: dùng bởi client AMQP 0-9-1 và AMQP 1.0, lần lượt không có và có TLS
 * 5552, 5551: dùng bởi client của [giao thức RabbitMQ Stream](../../how-to-use-rabbitmq/04-streams/04-00-streams.md), lần lượt không có và có TLS
 * 6000 đến 6500: dùng để nhân bản [stream](../../how-to-use-rabbitmq/04-streams/04-00-streams.md)
 * 25672: dùng cho giao tiếp giữa các node và với công cụ CLI (cổng server phân tán của Erlang), được cấp từ một dải động (mặc định giới hạn ở một cổng duy nhất, tính bằng cổng AMQP + 20000). Trừ khi thực sự cần connection từ bên ngoài trên các cổng này (vd. cluster dùng [federation](../../how-to-use-rabbitmq/06-plugins/06-02-federation.md) hoặc công cụ CLI được dùng trên máy ngoài subnet), không nên để lộ công khai các cổng này
 * 35672-35682: dải cổng TCP client này dùng bởi công cụ CLI để [giao tiếp với node](#distribution). Theo mặc định, dải được tính từ `(cổng phân tán của server + 10000)` đến `(cổng phân tán của server + 10010)`
 * 15672, 15671: client của [HTTP API](../../how-to-use-rabbitmq/06-plugins/06-01-management.md), [management UI](../../how-to-use-rabbitmq/06-plugins/06-01-management.md) và [rabbitmqadmin](../01-cli/01-01-management-cli.md), lần lượt không có và có TLS (chỉ khi bật [management plugin](../../how-to-use-rabbitmq/06-plugins/06-01-management.md))
 * 61613, 61614: [client STOMP](https://stomp.github.io/stomp-specification-1.2.html) không có và có TLS (chỉ khi bật [STOMP plugin](../../how-to-use-rabbitmq/06-plugins/06-09-stomp.md))
 * 1883, 8883: [client MQTT](http://mqtt.org/) không có và có TLS, nếu bật [MQTT plugin](../../how-to-use-rabbitmq/06-plugins/06-11-mqtt.md)
 * 15674: client STOMP-over-WebSockets (chỉ khi bật [Web STOMP plugin](../../how-to-use-rabbitmq/06-plugins/06-10-web-stomp.md))
 * 15675: client MQTT-over-WebSockets (chỉ khi bật [Web MQTT plugin](../../how-to-use-rabbitmq/06-plugins/06-12-web-mqtt.md))
 * 15692, 15691: metric Prometheus, không có và có TLS (chỉ khi bật [Prometheus plugin](../../how-to-monitor-rabbitmq/01-prometheus.md))

Có thể [cấu hình RabbitMQ](../02-configuration/02-00-configure.md) dùng [các cổng khác và các interface mạng cụ thể](./06-01-networking.md).

<a id="listener-suspension"></a>
## Cách tạm dừng nhận connection mới của client (How to Temporarily Stop New Client Connections)

Có thể *tạm ngưng* các listener connection của client để không nhận connection mới của client. Các connection hiện có không bị ảnh hưởng gì.

Điều này hữu ích khi thao tác trên node, và là một trong các bước được thực hiện khi một node được [đưa vào chế độ bảo trì](https://www.rabbitmq.com/docs/upgrade#maintenance-mode).

Để tạm ngưng mọi listener trên một node và ngăn connection mới của client tới nó, dùng `rabbitmqctl suspend_listeners`:

```bash
rabbitmqctl suspend_listeners
```

Như mọi lệnh CLI khác, có thể gọi lệnh này cho một node bất kỳ (gồm cả node ở xa) bằng cờ `-n`:

```bash
# suspends listeners on node rabbit@node2.cluster.rabbitmq.svc: it won't accept any new client connections
rabbitmqctl suspend_listeners -n rabbit@node2.cluster.rabbitmq.svc
```

Để khôi phục mọi listener trên một node và cho nó nhận lại connection mới của client, dùng `rabbitmqctl resume_listeners`:

```bash
rabbitmqctl resume_listeners
```

```bash
# resumes listeners on node rabbit@node2.cluster.rabbitmq.svc: it will accept new client connections again
rabbitmqctl resume_listeners -n rabbit@node2.cluster.rabbitmq.svc
```

Cả hai thao tác đều để lại [mục log](../02-configuration/02-02-logging.md) trong log của node.

<a id="epmd"></a>
## EPMD và giao tiếp giữa các node (EPMD and Inter-node Communication)

### EPMD là gì và được dùng thế nào? (What is EPMD and How is It Used?)

[epmd](http://www.erlang.org/doc/man/epmd.html) (viết tắt của Erlang Port Mapping Daemon) là một daemon nhỏ chạy kèm mỗi node RabbitMQ, được [runtime](../09-operations/09-02-runtime.md) dùng để tìm ra một node cụ thể lắng nghe trên cổng nào cho giao tiếp giữa các node. Cổng đó sau đó được các node khác và [công cụ CLI](../01-cli/01-00-cli.md) dùng.

Khi một node hoặc công cụ CLI cần liên lạc với node `rabbit@hostname2`, nó làm như sau:

 * Phân giải `hostname2` thành địa chỉ IPv4 hoặc IPv6 bằng resolver chuẩn của hệ điều hành hoặc một resolver tùy chỉnh chỉ định trong [file inetrc](http://erlang.org/doc/apps/erts/inet_cfg.html)
 * Liên lạc với `epmd` chạy trên `hostname2` bằng địa chỉ trên
 * Hỏi `epmd` cổng mà node `rabbit` dùng trên host đó
 * Kết nối tới node bằng địa chỉ IP đã phân giải và cổng tìm được
 * Tiến hành giao tiếp

<a id="epmd-interface"></a>
### Interface của EPMD (EPMD Interface)

Theo mặc định, `epmd` lắng nghe trên mọi interface. Có thể giới hạn nó vào một số interface bằng biến môi trường `ERL_EPMD_ADDRESS`:

```bash
# makes epmd listen on loopback IPv6 and IPv4 interfaces
export ERL_EPMD_ADDRESS="::1"
```

Khi thay đổi `ERL_EPMD_ADDRESS`, phải dừng cả node RabbitMQ và `epmd` trên host. Với `epmd`, dùng

```bash
# Stops local epmd process.
# Use after shutting down RabbitMQ.
epmd -kill
```

để dừng nó. Dịch vụ này được node RabbitMQ cục bộ tự động khởi động khi node khởi động.

Interface loopback được ngầm thêm vào danh sách đó (nói cách khác, `epmd` luôn bind vào interface loopback).

<a id="epmd-port"></a>
### Cổng của EPMD (EPMD Port)

Cổng epmd mặc định là 4369, nhưng có thể đổi bằng biến môi trường `ERL_EPMD_PORT`:

```bash
# makes epmd bind to port 4369
export ERL_EPMD_PORT="4369"
```

Mọi host trong một [cluster](../07-clustering/07-01-clustering.md) phải dùng cùng một cổng.

Khi thay đổi `ERL_EPMD_PORT`, phải dừng cả node RabbitMQ và `epmd` trên host. Với `epmd`, dùng

```bash
# Stops local epmd process.
# Use after shutting down RabbitMQ.
epmd -kill
```

để dừng nó. Dịch vụ này được node RabbitMQ cục bộ tự động khởi động khi node khởi động.

<a id="distribution"></a>
## Giao tiếp giữa các node (Inter-node Communication)

Node RabbitMQ lắng nghe connection đi vào từ các node khác và công cụ CLI. Điều quan trọng là chỉ mở các cổng này cho các host và subnet chạy các node khác của cluster hoặc nơi dùng công cụ CLI, và [không để lộ ra Internet công cộng](https://erlef.org/blog/eef/epmd-public-exposure).

<a id="distribution-interface"></a>
### Interface cho giao tiếp giữa các node (Inter-node Communication Interface)

Để cấu hình listener giao tiếp giữa các node của RabbitMQ chỉ lắng nghe trên một địa chỉ cụ thể, dùng `distribution.listener.interface` trong [`rabbitmq.conf`](../02-configuration/02-00-configure.md).

```ini
# Instructs the node to only listen for inter-node communication connections on a local interface.
# This affects both connections from cluster peers and CLI tools.
distribution.listener.interface = 192.168.10.84
```

```ini
# Limit inter-node communication listener to a local interface (using an IPv4 address).
#
# This particular configuration only makes sense for single-node clusters.
# For multi-node clusters, nodes must listen on an "internal network-local" interface
# that would allow cluster peers to connect but not be exposed to the public Internet
distribution.listener.interface = 127.0.0.1
```

```
# Limit inter-node communication listener to a local interface (using an IPv6 address).
#
# This particular configuration only makes sense for single-node clusters.
# For multi-node clusters, nodes must listen on an "internal network-local" interface
# that would allow cluster peers to connect but not be exposed to the public Internet
distribution.listener.interface = ::1
```

<a id="distribution-port-range"></a>
### Dải cổng cho giao tiếp giữa các node (Inter-node Communication Port Range)

Node RabbitMQ dùng một cổng thuộc một dải nhất định, gọi là dải cổng giao tiếp giữa các node. Công cụ CLI cũng dùng chính cổng đó khi cần liên lạc với node. Có thể thay đổi dải này.

Node RabbitMQ giao tiếp với công cụ CLI và các node khác bằng một cổng gọi là *cổng phân tán* (distribution port). Nó được cấp động từ một dải giá trị. Với RabbitMQ, dải mặc định bị giới hạn ở một giá trị duy nhất, tính bằng `RABBITMQ_NODE_PORT` (cổng AMQP 0-9-1 và AMQP 1.0) + 20000, tức dùng cổng 25672. Có thể [cấu hình](../02-configuration/02-00-configure.md) cổng duy nhất này bằng biến môi trường `RABBITMQ_DIST_PORT`.

> **Thông tin (info)**
>
> Khi cấu hình luật tường lửa, phải cho phép connection từ xa trên cổng giao tiếp giữa các node từ địa chỉ IP của mọi node trong cluster và mọi host có thể dùng công cụ CLI

[Công cụ dòng lệnh](../01-cli/01-00-cli.md) của RabbitMQ cũng dùng một dải cổng. Dải mặc định được tính bằng cách lấy giá trị cổng phân tán của RabbitMQ cộng 10000. 10 cổng tiếp theo cũng thuộc dải này. Vì vậy theo mặc định, dải này là 35672 đến 35682. Có thể cấu hình dải bằng biến môi trường `RABBITMQ_CTL_DIST_PORT_MIN` và `RABBITMQ_CTL_DIST_PORT_MAX`. Lưu ý giới hạn dải ở một cổng sẽ khiến không chạy đồng thời được hơn một công cụ CLI trên cùng host, và có thể ảnh hưởng tới các lệnh CLI cần connection song song tới nhiều node trong cluster. Vì vậy dải 10 cổng là giá trị khuyến nghị.

Khi cấu hình luật tường lửa, phải cho phép connection từ xa trên cổng giao tiếp giữa các node từ địa chỉ IP của mọi node trong cluster và mọi host có thể dùng công cụ CLI. Cổng epmd phải mở thì công cụ CLI và clustering mới hoạt động.

Trên Windows, các thiết lập sau không có tác dụng khi RabbitMQ chạy dưới dạng dịch vụ. Xem chi tiết ở [Cấu hình trên Windows](https://www.rabbitmq.com/docs/windows-configuration).

Cũng có thể điều khiển dải RabbitMQ dùng qua hai khóa cấu hình trong `rabbitmq.conf`:

 * `distribution.listener.port_range.min`
 * `distribution.listener.port_range.max`

Chúng xác định cận dưới và cận trên của dải, tính cả hai đầu.

Ví dụ dưới đây dùng dải chỉ có một cổng nhưng giá trị khác mặc định:

``` ini
distribution.listener.port_range.min = 33672
distribution.listener.port_range.max = 33672
```

Để kiểm tra node dùng cổng nào cho giao tiếp giữa các node và với công cụ CLI, chạy

```bash
epmd -names
```

trên host của node đó. Lệnh cho kết quả như sau:

```ini
epmd: up and running on port 4369 with data:
name rabbit at port 25672
```

<a id="distribution-buffer-limit"></a>
### Giới hạn kích thước buffer cho giao tiếp giữa các node (Inter-node Communication Buffer Size Limit)

Connection giữa các node dùng một buffer cho dữ liệu đang chờ gửi. Khi buffer đạt dung lượng tối đa cho phép, lưu lượng giữa các node bị hãm tạm thời. Giới hạn được điều khiển qua [biến môi trường](../02-configuration/02-00-configure.md#supported-environment-variables) `RABBITMQ_DISTRIBUTION_BUFFER_SIZE`, tính bằng kilobyte. Giá trị mặc định là 128 MB (`128000` kB).

Trong cluster có lưu lượng giữa các node lớn, tăng giá trị này có thể ảnh hưởng tốt tới throughput. Không nên dùng giá trị dưới 64 MB.

<a id="distribution-ipv6"></a>
## Dùng IPv6 cho giao tiếp giữa các node (và công cụ CLI) (Using IPv6 for Inter-node Communication (and CLI Tools))

Ngoài việc [chỉ dùng IPv6 cho connection của client](#single-stack-ipv6), cũng có thể cấu hình node chỉ dùng IPv6 cho kết nối giữa các node và với công cụ CLI.

Việc này cần cấu hình ở một số chỗ:

 * Thiết lập giao thức giao tiếp giữa các node trong [runtime](../09-operations/09-02-runtime.md)
 * Cấu hình công cụ CLI dùng IPv6
 * [epmd](#epmd), dịch vụ tham gia giao tiếp giữa các node (discovery)

Có thể dùng IPv6 cho giao tiếp giữa các node và với công cụ CLI nhưng dùng IPv4 cho connection của client, hoặc ngược lại. Các cấu hình như vậy có thể khó xử lý sự cố và khó suy luận, nên khuyến nghị dùng cùng một phiên bản IP (vd. IPv6) ở mọi nơi hoặc thiết lập dual stack.

### Giao thức giao tiếp giữa các node (Inter-node Communication Protocol)

Để runtime dùng IPv6 cho giao tiếp giữa các node và các việc liên quan, dùng biến môi trường `RABBITMQ_SERVER_ADDITIONAL_ERL_ARGS` để truyền một vài cờ:

```bash
# these flags will be used by RabbitMQ nodes
RABBITMQ_SERVER_ADDITIONAL_ERL_ARGS="-kernel inetrc '/etc/rabbitmq/erl_inetrc' -proto_dist inet6_tcp"
# these flags will be used by CLI tools
RABBITMQ_CTL_ERL_ARGS="-proto_dist inet6_tcp"
```

`RABBITMQ_SERVER_ADDITIONAL_ERL_ARGS` ở trên dùng hai cờ liên quan chặt chẽ:

 * `-kernel inetrc` để cấu hình đường dẫn tới [file inetrc](http://erlang.org/doc/apps/erts/inet_cfg.html) điều khiển việc phân giải hostname
 * `-proto_dist inet6_tcp` để bảo node dùng IPv6 khi kết nối tới các node khác và khi lắng nghe connection của công cụ CLI

File `erl_inetrc` ở `/etc/rabbitmq/erl_inetrc` điều khiển các thiết lập phân giải hostname. Với môi trường chỉ có IPv6, nó phải chứa dòng sau:

```bash
%% Tells DNS client on RabbitMQ nodes and CLI tools to resolve hostnames to IPv6 addresses.
%% The trailing dot is not optional.
{inet6,true}.
```

### Công cụ CLI (CLI Tools)

Với công cụ CLI, dùng cùng cờ runtime như của node RabbitMQ ở trên nhưng truyền bằng một biến môi trường khác, `RABBITMQ_CTL_ERL_ARGS`:

```bash
RABBITMQ_CTL_ERL_ARGS="-proto_dist inet6_tcp"
```

Lưu ý khi đã được chỉ định dùng IPv6, công cụ CLI không kết nối được tới các node không dùng IPv6 cho giao tiếp giữa các node. Điều này bao gồm cả dịch vụ `epmd` chạy trên cùng host với node RabbitMQ đích.

### epmd và giao tiếp giữa các node (epmd and Inter-node Communication)

`epmd` là một daemon phụ trợ nhỏ chạy cạnh node RabbitMQ, cho phép các node khác và công cụ CLI tìm ra cổng cần dùng để giao tiếp với node đó. Có thể cấu hình nó bind vào một interface cụ thể, giống như listener của RabbitMQ. Việc này làm bằng biến môi trường `ERL_EPMD_ADDRESS`:

```bash
# instructs epmd to only listen on a local interface
export ERL_EPMD_ADDRESS="::1"
```

Theo mặc định, node RabbitMQ dùng interface IPv4 khi kết nối tới `epmd`. Các node được [cấu hình dùng IPv6](#distribution-ipv6) cho giao tiếp giữa các node cũng dùng IPv6 để kết nối tới `epmd`.

Khi `epmd` được cấu hình chỉ dùng IPv6 nhưng node RabbitMQ thì không, RabbitMQ ghi thông báo lỗi tương tự như sau:

```bash
Protocol 'inet_tcp': register/listen error: econnrefused
```

Để cấu hình listener giao tiếp giữa các node của RabbitMQ chỉ lắng nghe trên một địa chỉ cụ thể, dùng `distribution.listener.interface` trong [`rabbitmq.conf`](../02-configuration/02-00-configure.md).

```ini
# Instructs the node to only listen for inter-node communication connections on a local interface.
# This affects both connections from cluster peers and CLI tools.
#
# This particular configuration only makes sense for single-node clusters.
# For multi-node clusters, nodes must listen on an "internal network-local" interface
# that would allow cluster peers to connect but not be exposed to the public Internet
distribution.listener.interface = ::1
```

#### Unit file của systemd (systemd Unit File)

Trên các bản phân phối dùng systemd, dịch vụ `epmd.socket` điều khiển các thiết lập mạng của `epmd`. Có thể cấu hình `epmd` chỉ lắng nghe trên interface IPv6:

```ini
ListenStream=[::1]:4369
```

Cần nạp lại dịch vụ sau khi cập nhật unit file:

```bash
systemctl daemon-reload
systemctl restart epmd.socket epmd.service
```

<a id="intermediaries"></a>
## Thành phần trung gian: proxy và load balancer (Intermediaries: Proxies and Load Balancers)

Proxy và load balancer khá thường được dùng để phân phối connection của client giữa [các node trong cluster](../07-clustering/07-01-clustering.md). Proxy cũng hữu ích để client truy cập node RabbitMQ mà không phải để lộ node ra công khai. Thành phần trung gian cũng có thể có tác dụng phụ lên connection.

<a id="proxy-effects"></a>
### Tác động của proxy (Proxy Effects)

Proxy và load balancer thêm một chặng mạng (hoặc thậm chí nhiều chặng) giữa client và node đích. Thành phần trung gian cũng có thể trở thành điểm nghẽn mạng: khi đó throughput của nó là yếu tố giới hạn cho toàn hệ thống. Vì vậy việc dự trữ dư băng thông mạng và giám sát throughput cho proxy và load balancer rất quan trọng.

Thành phần trung gian cũng có thể ngắt các connection TCP "nhàn rỗi" khi không có hoạt động trên đó trong một khoảng thời gian. Phần lớn trường hợp, điều này không mong muốn. Các sự kiện như vậy dẫn tới [thông báo log về connection đóng đột ngột](../02-configuration/02-02-logging.md#connection-lifecycle-events) ở phía server và exception I/O ở phía client.

Khi [heartbeat](../../how-to-use-rabbitmq/07-protocols/07-04-heartbeats.md) được bật trên một connection, nó tạo lưu lượng mạng nhẹ theo chu kỳ. Vì vậy heartbeat có tác dụng phụ là bảo vệ các connection của client có lúc nhàn rỗi khỏi bị proxy và load balancer đóng sớm.

Timeout heartbeat từ 10 đến 30 giây tạo lưu lượng mạng định kỳ đủ thường xuyên (khoảng mỗi 5 đến 15 giây) để thỏa mãn giá trị mặc định của phần lớn công cụ proxy và load balancer. Giá trị quá thấp sẽ gây báo động giả.

<a id="proxy-protocol"></a>
### Proxy protocol (Proxy Protocol)

RabbitMQ hỗ trợ [Proxy protocol](http://www.haproxy.org/download/3.1/doc/proxy-protocol.txt) phiên bản 1 (định dạng header dạng văn bản) và 2 (định dạng header nhị phân).

Giao thức này cho các server như RabbitMQ biết địa chỉ IP thực của client khi connection đi qua proxy (vd. [HAproxy](http://cbonte.github.io/haproxy-dconv/1.8/configuration.html#send-proxy) hoặc [AWS ELB](https://docs.aws.amazon.com/elasticloadbalancing/latest/network/load-balancer-target-groups.html#proxy-protocol)). Điều này giúp người vận hành dễ xem nguồn gốc connection trong management UI hoặc công cụ CLI hơn.

Đặc tả giao thức quy định rằng vì lý do bảo mật, nó phải được áp dụng cho mọi connection hoặc không connection nào. Tính năng này mặc định tắt và cần được bật cho từng giao thức RabbitMQ hỗ trợ. Để bật cho client AMQP 0-9-1 và AMQP 1.0:

```ini
proxy_protocol = true
```

Khi bật Proxy protocol, client không thể kết nối trực tiếp tới RabbitMQ trừ khi chính chúng hỗ trợ giao thức này. Vì vậy khi bật tùy chọn này, mọi connection của client phải đi qua một proxy cũng hỗ trợ giao thức và được cấu hình gửi header Proxy protocol. Tài liệu của [HAproxy](http://www.haproxy.org/download/3.1/doc/proxy-protocol.txt) và [AWS ELB](https://docs.aws.amazon.com/elasticloadbalancing/latest/network/load-balancer-target-groups.html#proxy-protocol) giải thích cách làm.

Khi bật Proxy protocol và connection đi qua proxy tương thích, client library không cần làm gì hay sửa đổi gì. Việc giao tiếp hoàn toàn trong suốt với chúng.

[STOMP](../../how-to-use-rabbitmq/06-plugins/06-09-stomp.md#proxy-protocol) và [MQTT](../../how-to-use-rabbitmq/06-plugins/06-11-mqtt.md#proxy-protocol), cũng như [Web STOMP](../../how-to-use-rabbitmq/06-plugins/06-10-web-stomp.md#proxy-protocol) và [Web MQTT](../../how-to-use-rabbitmq/06-plugins/06-12-web-mqtt.md#proxy-protocol), có thiết lập riêng để bật hỗ trợ Proxy protocol.

<a id="tls-support"></a>
## Hỗ trợ TLS (SSL) (TLS (SSL) Support)

Có thể mã hóa connection bằng TLS với RabbitMQ. Cũng có thể xác thực bằng chứng chỉ của phía đối diện. Xem [hướng dẫn TLS/SSL](./06-02-ssl.md) để biết thêm.

<a id="tuning-for-throughput"></a>
## Tinh chỉnh cho throughput và đường truyền nhiều gigabit (Tuning for Throughput and Multi-Gigabit Links)

<a id="tuning-for-throughput-intro"></a>

Tinh chỉnh cho throughput là mục tiêu phổ biến. Có thể cải thiện bằng cách

* Bảo đảm thuật toán Nagle được tắt
* Bật các tính năng và phần mở rộng TCP tùy chọn
* Tăng kích thước buffer TCP (ban đầu) của connection

> **Quan trọng (important)**
>
> Từ RabbitMQ 4.1, [connection tự động điều chỉnh kích thước buffer TCP](https://www.rabbitmq.com/blog/2025/04/08/4.1-performance-improvements) dựa trên tốc độ và kích thước message.

Với hai cách sau, xem phần tinh chỉnh ở mức hệ điều hành dưới đây.

> **Mẹo (tip)**
>
> [Tinh chỉnh network stack](https://fasterdata.es.net/host-tuning/linux/) có thể hữu ích cho môi trường có đường truyền nhiều gigabit và workload dùng nhiều [stream](../../how-to-use-rabbitmq/04-streams/04-00-streams.md).
>
> Tuy nhiên, giá trị cao hơn không nhất thiết cho kết quả tốt hơn, và tinh chỉnh mạng của kernel là [khoa học, không phải nghệ thuật](https://fasterdata.es.net/host-tuning/background/#t2).

Tinh chỉnh thiết lập TCP cho throughput luôn có đánh đổi. Ví dụ, tăng kích thước buffer TCP làm tăng lượng RAM mỗi connection dùng, có thể khiến tổng lượng RAM của server tăng đáng kể.

<a id="tuning-for-throughput-tcp-buffers"></a>
### Kích thước buffer TCP (TCP Buffer Size)

> **Quan trọng (important)**
>
> Từ RabbitMQ 4.1, [connection tự động điều chỉnh kích thước buffer TCP](https://www.rabbitmq.com/blog/2025/04/08/4.1-performance-improvements) dựa trên tốc độ và kích thước message.
>
> Vì vậy kích thước buffer TCP chỉnh thủ công chỉ có tác dụng ở giai đoạn rất sớm trong vòng đời connection, và kém quan trọng hơn nhiều so với các dòng phiên bản trước.

Đây là một trong các tham số điều chỉnh chính. Mỗi connection TCP được cấp các buffer. Nói chung, buffer càng lớn thì mỗi connection dùng càng nhiều RAM và throughput càng tốt. Trên Linux, theo mặc định hệ điều hành tự động điều chỉnh kích thước buffer TCP, thường ổn định ở giá trị từ 80 đến 120 KB.

Để có throughput tối đa, có thể tăng kích thước buffer bằng một nhóm tùy chọn cấu hình:

 * `tcp_listen_options` cho AMQP 0-9-1 và AMQP 1.0
 * `mqtt.tcp_listen_options` cho MQTT
 * `stomp.tcp_listen_options` cho STOMP

Lưu ý tăng kích thước buffer TCP sẽ tăng [lượng RAM node dùng](../08-resource-management/08-02-memory-use.md) cho mỗi connection của client.

Ví dụ sau đặt buffer TCP cho connection AMQP 0-9-1 là 192 KiB:

```ini
tcp_listen_options.backlog = 128
tcp_listen_options.nodelay = true
tcp_listen_options.linger.on      = true
tcp_listen_options.linger.timeout = 0

# Starting with RabbitMQ 4.1, connections automatically adjust their TCP buffer size
# based on message rates and sizes.
#
# Manually adjusted TCP buffer size is therefore
# only has an effect very early on in the connection's lifetime,
# and has become significantly less relevant than in earlier series.
tcp_listen_options.sndbuf = 196608
tcp_listen_options.recbuf = 196608
```

Cùng ví dụ đó cho MQTT:

```ini
mqtt.tcp_listen_options.backlog = 128
mqtt.tcp_listen_options.nodelay = true
mqtt.tcp_listen_options.linger.on      = true
mqtt.tcp_listen_options.linger.timeout = 0

# Starting with RabbitMQ 4.1, connections automatically adjust their TCP buffer size
# based on message rates and sizes.
#
# Manually adjusted TCP buffer size is therefore
# only has an effect very early on in the connection's lifetime,
# and has become significantly less relevant than in earlier series.
mqtt.tcp_listen_options.sndbuf = 196608
mqtt.tcp_listen_options.recbuf = 196608
```

và STOMP:

```ini
stomp.tcp_listen_options.backlog = 128
stomp.tcp_listen_options.nodelay = true
stomp.tcp_listen_options.linger.on      = true
stomp.tcp_listen_options.linger.timeout = 0

# Starting with RabbitMQ 4.1, connections automatically adjust their TCP buffer size
# based on message rates and sizes.
#
# Manually adjusted TCP buffer size is therefore
# only has an effect very early on in the connection's lifetime,
# and has become significantly less relevant than in earlier series.
stomp.tcp_listen_options.sndbuf = 196608
stomp.tcp_listen_options.recbuf = 196608
```

Lưu ý đặt kích thước buffer gửi và nhận ở các giá trị khác nhau có thể nguy hiểm và **không được khuyến nghị**.

<a id="tuning-for-large-number-of-connections"></a>
## Tinh chỉnh cho số lượng lớn connection (Tuning for a Large Number of Connections)

<a id="tuning-for-large-number-of-connections-intro"></a>

> **Quan trọng (important)**
>
> Từ RabbitMQ 4.1, [connection tự động điều chỉnh kích thước buffer TCP](https://www.rabbitmq.com/blog/2025/04/08/4.1-performance-improvements) dựa trên tốc độ và kích thước message.
>
> Vì vậy kích thước buffer TCP chỉnh thủ công chỉ có tác dụng ở giai đoạn rất sớm trong vòng đời connection, và kém quan trọng hơn nhiều so với các dòng phiên bản trước.

Một số workload, thường gọi là "Internet of Things", giả định có số lượng lớn connection của client trên mỗi node, và lưu lượng tương đối thấp từ mỗi thiết bị. Một workload như vậy là mạng cảm biến: có thể có hàng trăm nghìn hoặc hàng triệu cảm biến được triển khai, mỗi cảm biến phát dữ liệu vài phút một lần. Khi đó tối ưu cho số client đồng thời tối đa có thể quan trọng hơn tổng throughput.

<a id="tuning-for-large-number-of-connections-limitations"></a>

Một số yếu tố có thể giới hạn số connection đồng thời mà một node hỗ trợ được:

 * Số [file handle mở](#open-file-handle-limit) tối đa (gồm cả socket) cũng như các giới hạn tài nguyên khác do kernel áp đặt
 * Lượng [RAM mỗi connection dùng](../08-resource-management/08-02-memory-use.md)
 * Lượng CPU mỗi connection dùng
 * Số tiến trình Erlang tối đa mà VM được cấu hình cho phép.

<a id="open-file-handle-limit"></a>
### Giới hạn file handle mở (Open File Handle Limit)

> **Quan trọng (important)**
>
> Khi ghi đè giới hạn file handle mở tối đa lên giá trị cao hơn, phải [ghi đè](../02-configuration/02-00-configure.md) biến môi trường `ERL_MAX_PORTS` tương ứng.

Phần lớn hệ điều hành giới hạn số file handle mở đồng thời. Khi một tiến trình hệ điều hành (như Erlang VM của RabbitMQ) chạm giới hạn, nó không mở được file mới nào hay nhận thêm connection TCP nào. Giới hạn này cũng ảnh hưởng tới lượng memory mà [Erlang runtime](../09-operations/09-02-runtime.md) cấp phát trước. Nghĩa là giới hạn trên một số bản phân phối hiện đại [có thể quá cao](https://www.rabbitmq.com/blog/2022/08/30/high-initial-memory-consumption-of-rabbitmq-nodes-on-centos-stream-9) và cần hạ xuống.

#### Cách ghi đè giới hạn (How to Override the Limit)

Cách cấu hình giới hạn [khác nhau giữa các hệ điều hành](https://github.com/basho/basho_docs/blob/master/content/riak/kv/2.2.3/using/performance/open-files-limit.md) và bản phân phối, vd. tùy có dùng systemd hay không. Với Linux, xem phần điều khiển giới hạn hệ thống trong hướng dẫn cài đặt cho [Debian](https://www.rabbitmq.com/docs/install-debian#kernel-resource-limits) và [RPM](https://www.rabbitmq.com/docs/install-rpm#kernel-resource-limits). Nhiều tài liệu trên Web trình bày về quản lý giới hạn của kernel Linux, gồm [giới hạn file handle mở](https://ro-che.info/articles/2017-03-26-increase-open-files-limit).

Với Docker, [file cấu hình Docker daemon](https://docs.docker.com/engine/reference/commandline/dockerd/#daemon-configuration-file) trên host điều khiển các giới hạn.

MacOS dùng [một hệ thống tương tự](https://superuser.com/questions/433746/is-there-a-fix-for-the-too-many-open-files-in-system-error-on-os-x-10-7-1).

Trên Windows, giới hạn của Erlang runtime chỉ được điều khiển bằng biến môi trường `ERL_MAX_PORTS`.

<a id="erl-max-ports"></a>
#### Biến môi trường ERL_MAX_PORTS (The ERL_MAX_PORTS Environment Variable)

[Runtime](../09-operations/09-02-runtime.md) có một giới hạn liên quan, điều khiển qua biến môi trường `ERL_MAX_PORTS`.

Theo mặc định, giới hạn thường được đặt là 65536. Khi ghi đè giới hạn file handle mở tối đa lên giá trị cao hơn, phải [ghi đè](../02-configuration/02-00-configure.md) `ERL_MAX_PORTS` tương ứng.

Để biết giá trị `ERL_MAX_PORTS` có hiệu lực của một node RabbitMQ, dùng lệnh sau:

```bash
rabbitmqctl eval 'erlang:system_info(port_limit).'
```

#### Ước lượng cơ bản giới hạn cần thiết (Basic Estimates of the Necessary Limit)

Khi tối ưu cho số connection đồng thời, bảo đảm hệ thống có đủ file descriptor để hỗ trợ không chỉ connection của client mà cả các file node có thể dùng. Để ước lượng giới hạn, lấy số connection mỗi node nhân 1,5. Ví dụ, để hỗ trợ 100.000 connection, đặt giới hạn là 150.000.

Tăng giới hạn làm tăng nhẹ lượng RAM máy dùng khi nhàn rỗi, nhưng đó là đánh đổi hợp lý.

<a id="tuning-for-large-number-of-connections-tcp-buffer-size"></a>
### Memory mỗi connection dùng: kích thước buffer TCP (Per Connection Memory Consumption: TCP Buffer Size)

Xem tổng quan ở phần trên.

Để có số connection đồng thời tối đa của client, có thể giảm kích thước buffer TCP bằng một nhóm tùy chọn cấu hình:

 * `tcp_listen_options` cho AMQP 0-9-1 và AMQP 1.0
 * `mqtt.tcp_listen_options` cho MQTT
 * `stomp.tcp_listen_options` cho STOMP

Giảm kích thước buffer TCP sẽ giảm [lượng RAM node dùng](../08-resource-management/08-02-memory-use.md) cho mỗi connection của client.

Điều này thường cần trong môi trường mà số connection đồng thời mỗi node duy trì được quan trọng hơn throughput.

Ví dụ sau đặt buffer TCP cho connection AMQP 0-9-1 là 32 KiB:

```ini
tcp_listen_options.backlog = 128
tcp_listen_options.nodelay = true
tcp_listen_options.linger.on      = true
tcp_listen_options.linger.timeout = 0
tcp_listen_options.sndbuf  = 32768
tcp_listen_options.recbuf  = 32768
```

Cùng ví dụ đó cho MQTT:

```ini
mqtt.tcp_listen_options.backlog = 128
mqtt.tcp_listen_options.nodelay = true
mqtt.tcp_listen_options.linger.on      = true
mqtt.tcp_listen_options.linger.timeout = 0
mqtt.tcp_listen_options.sndbuf  = 32768
mqtt.tcp_listen_options.recbuf  = 32768
```

và cho STOMP:

```ini
stomp.tcp_listen_options.backlog = 128
stomp.tcp_listen_options.nodelay = true
stomp.tcp_listen_options.linger.on      = true
stomp.tcp_listen_options.linger.timeout = 0
stomp.tcp_listen_options.sndbuf  = 32768
stomp.tcp_listen_options.recbuf  = 32768
```

Lưu ý giảm kích thước buffer TCP làm throughput giảm theo tỷ lệ, nên cần tìm giá trị tối ưu giữa throughput và lượng RAM mỗi connection cho từng workload.

Đặt kích thước buffer gửi và nhận ở các giá trị khác nhau là nguy hiểm và không được khuyến nghị. Không nên dùng giá trị dưới 8 KiB.

<a id="tuning-for-large-number-of-connections-cpu-footprint"></a>
### Giảm CPU dùng cho việc phát thống kê (Reducing CPU Footprint of Stats Emission)

Số lượng lớn connection đồng thời sẽ tạo ra rất nhiều sự kiện phát metric (thống kê). Điều này làm tăng mức dùng CPU kể cả khi phần lớn connection nhàn rỗi. Để giảm, tăng khoảng thời gian thu thập thống kê bằng khóa `collect_statistics_interval`:

```ini
# sets the interval to 60 seconds
collect_statistics_interval = 60000
```

Mặc định là 5 giây (5000 mili giây).

Tăng giá trị này lên 30-60 giây sẽ giảm mức dùng CPU và mức dùng memory cao nhất. Nhược điểm là: với giá trị trong ví dụ trên, metric của các thực thể đó chỉ làm mới mỗi 60 giây.

Điều này có thể hoàn toàn hợp lý trong hệ thống production được [giám sát từ bên ngoài](../../how-to-monitor-rabbitmq/monitoring.md#monitoring-frequency), nhưng khiến management UI kém tiện hơn với người vận hành.

<a id="tuning-for-large-number-of-connections-channel-max"></a>
### Giới hạn số channel trên một connection (Limiting Number of Channels on a Connection)

Channel cũng tiêu tốn RAM. Có thể giảm lượng này bằng cách tối ưu số channel mà ứng dụng dùng. Có thể giới hạn số channel tối đa trên một connection bằng thiết lập cấu hình `max_channels_per_connection`:

```ini
max_channels_per_connection = 16
```

Lưu ý một số thư viện và công cụ xây trên client RabbitMQ có thể ngầm cần một số channel nhất định. Hiếm khi cần giá trị trên 200. Tìm giá trị tối ưu thường là chuyện thử và sai.

<a id="tuning-for-large-number-of-connections-nodelay"></a>
### Thuật toán Nagle ("nodelay") (Nagle's Algorithm ("nodelay"))

Tắt [thuật toán Nagle](http://en.wikipedia.org/wiki/Nagle's_algorithm) chủ yếu hữu ích để giảm độ trễ nhưng cũng có thể cải thiện throughput.

`kernel.inet_default_connect_options` và `kernel.inet_default_listen_options` phải chứa `{nodelay, true}` để tắt thuật toán Nagle cho connection giữa các node.

Khi cấu hình socket phục vụ connection của client, `tcp_listen_options` phải chứa cùng tùy chọn đó. Đây là mặc định.

Ví dụ sau minh họa điều đó. Trước hết là `rabbitmq.conf`:

```ini
tcp_listen_options.backlog = 4096
tcp_listen_options.nodelay = true
```

dùng cùng với đoạn sau trong [file cấu hình nâng cao](../02-configuration/02-00-configure.md#advanced-config-file):

```erlang
[
  {kernel, [
    {inet_default_connect_options, [{nodelay, true}]},
    {inet_default_listen_options,  [{nodelay, true}]}
  ]}].
```

Khi dùng [định dạng cấu hình cổ điển](../02-configuration/02-00-configure.md#erlang-term-config-file), mọi thứ được cấu hình trong một file:

```erlang
[
  {kernel, [
    {inet_default_connect_options, [{nodelay, true}]},
    {inet_default_listen_options,  [{nodelay, true}]}
  ]},
  {rabbit, [
    {tcp_listen_options, [
                          {backlog,       4096},
                          {nodelay,       true},
                          {linger,        {true,0}},
                          {exit_on_close, false}
                         ]}
  ]}
].
```

<a id="tuning-for-large-number-of-connections-async-thread-pool"></a>
### Tinh chỉnh thread pool I/O của Erlang VM (Erlang VM I/O Thread Pool Tuning)

Kích thước phù hợp của thread pool I/O trong Erlang VM cũng quan trọng khi tinh chỉnh cho số lượng lớn connection đồng thời. Xem phần trên.

<a id="tuning-for-large-number-of-connections-connection-backlog"></a>
### Backlog connection (Connection Backlog)

Với số client ít, tốc độ connection mới phân bố rất không đều nhưng cũng đủ nhỏ để không tạo khác biệt lớn. Khi số lượng đạt hàng chục nghìn trở lên, điều quan trọng là bảo đảm server nhận được connection đi vào. Các connection TCP chưa được nhận được đưa vào một hàng đợi có độ dài giới hạn. Độ dài này phải đủ để đáp ứng giờ cao điểm và các đợt tăng vọt có thể có, chẳng hạn khi nhiều client mất kết nối do gián đoạn mạng hoặc chọn kết nối lại. Cấu hình bằng tùy chọn `tcp_listen_options.backlog`:

```ini
tcp_listen_options.backlog = 4096
tcp_listen_options.nodelay = true
```

Ở [định dạng cấu hình cổ điển](../02-configuration/02-00-configure.md#erlang-term-config-file):

```erlang
[
  {rabbit, [
    {tcp_listen_options, [
                          {backlog,       4096},
                          {nodelay,       true},
                          {linger,        {true, 0}},
                          {exit_on_close, false}
                         ]}
  ]}
].
```

Giá trị mặc định là 128. Khi độ dài hàng đợi connection đang chờ vượt giá trị này, hệ điều hành sẽ từ chối connection. Xem thêm `net.core.somaxconn` ở phần tinh chỉnh kernel.

<a id="dealing-with-high-connection-churn"></a>
## Đối phó với connection churn cao (Dealing with High Connection Churn)

<a id="dealing-with-high-connection-churn-overview"></a>
### Vì sao connection churn cao là vấn đề? (Why is High Connection Churn Problematic?)

Workload có connection churn cao (tốc độ mở và đóng connection cao) cần tinh chỉnh thiết lập TCP để tránh cạn một số tài nguyên: số file handle tối đa, tiến trình Erlang trên node RabbitMQ, dải cổng tạm thời (ephemeral) của kernel (với host *mở* nhiều connection, gồm cả link [Federation](../../how-to-use-rabbitmq/06-plugins/06-02-federation.md) và connection của [Shovel](../../how-to-use-rabbitmq/06-plugins/06-06-shovel.md)), v.v. Node cạn các tài nguyên đó **sẽ không nhận được connection mới**, ảnh hưởng xấu tới tính sẵn sàng chung của hệ thống.

Do kết hợp một số tính năng TCP và giá trị mặc định của phần lớn bản phân phối Linux hiện đại, connection đã đóng có thể chỉ được phát hiện sau một thời gian dài. Điều này được trình bày trong [hướng dẫn về heartbeat](../../how-to-use-rabbitmq/07-protocols/07-04-heartbeats.md). Đây có thể là một yếu tố góp phần khiến connection tích tụ. Yếu tố khác là trạng thái connection TCP `TIME_WAIT`. Trạng thái này chủ yếu tồn tại để bảo đảm các segment truyền lại từ connection đã đóng không "tái xuất hiện" trên một connection khác (mới hơn) có cùng host và cổng của client. Tùy hệ điều hành và cấu hình TCP stack, connection có thể ở trạng thái này nhiều phút, và trên hệ thống bận điều này chắc chắn dẫn tới tích tụ connection.

Xem chi tiết ở [Đối phó với các connection TCP TIME_WAIT trên server bận](http://vincent.bernat.im/en/blog/2014-tcp-time-wait-state-linux.html).

Cấu hình TCP stack có thể giảm số connection cao nhất đang ở các trạng thái đóng và tránh cạn tài nguyên, nhờ đó node luôn nhận được connection mới.

Connection churn cao cũng có thể là dấu hiệu lập trình viên mắc lỗi hoặc hiểu sai cách dùng các giao thức nhắn tin mà RabbitMQ hỗ trợ. Mọi giao thức được hỗ trợ đều giả định connection tồn tại lâu dài. Ứng dụng mở rồi gần như đóng ngay connection sẽ lãng phí tài nguyên không cần thiết (băng thông mạng, CPU, RAM) và góp phần gây ra vấn đề mô tả ở phần này.

<a id="dealing-with-high-connection-churn-troubleshooting"></a>
### Xem xét connection và thu thập bằng chứng (Inspecting Connections and Gathering Evidence)

Nếu một node không nhận được connection, điều quan trọng trước hết là thu thập dữ liệu (metric, bằng chứng) để xác định trạng thái hệ thống và yếu tố giới hạn (tài nguyên đã cạn). Có thể dùng các công cụ như [netstat](https://en.wikipedia.org/wiki/Netstat), [ss](https://linux.die.net/man/8/ss), [lsof](https://en.wikipedia.org/wiki/Lsof) để xem các connection TCP của node. Xem ví dụ ở [Xử lý sự cố mạng](./06-03-troubleshooting-networking.md).

<a id="dealing-with-high-connection-churn-tcp-keepalives"></a>
### Vai trò của TCP keepalive (The Role of TCP Keepalives)

Dù [heartbeat](../../how-to-use-rabbitmq/07-protocols/07-04-heartbeats.md) đủ để phát hiện connection đã hỏng, chúng không đủ trong các tình huống connection churn cao. Khi đó nên kết hợp heartbeat với [TCP keepalive](#tcp-keepalives) để phát hiện client mất kết nối nhanh hơn.

<a id="dealing-with-high-connection-churn-time-wait"></a>
### Giảm thời gian ở trạng thái TIME_WAIT (Reducing Amount of Time Spent in TIME_WAIT)

Tinh chỉnh TCP stack cũng có thể giảm thời gian connection ở trạng thái `TIME_WAIT`. Cụ thể, thiết lập `net.ipv4.tcp_fin_timeout` giúp được ở đây:

```ini
net.ipv4.tcp_fin_timeout = 30
```

Lưu ý như các thiết lập khác có tiền tố `net.ipv4.`, thiết lập này áp dụng cho cả connection IPv4 và IPv6 bất kể tên gọi.

Nếu connection đi vào (từ client, plugin, công cụ CLI, v.v.) không dựa vào NAT, có thể đặt `net.ipv4.tcp_tw_reuse` là `1` (bật) để kernel dùng lại các socket ở trạng thái `TIME_WAIT` cho connection đi ra. Có thể áp dụng thiết lập này trên host của client hoặc thành phần trung gian như proxy và load balancer. Lưu ý nếu có dùng NAT, thiết lập này không an toàn và có thể dẫn tới các vấn đề khó truy vết.

Nhìn chung nên kết hợp các thiết lập trên với giá trị [TCP keepalive](#tcp-keepalives) giảm bớt, ví dụ:

```ini
net.ipv4.tcp_fin_timeout = 30

net.ipv4.tcp_keepalive_time=30
net.ipv4.tcp_keepalive_intvl=10
net.ipv4.tcp_keepalive_probes=4

net.ipv4.tcp_tw_reuse = 1
```

<a id="os-tuning"></a>
## Tinh chỉnh ở mức hệ điều hành (OS Level Tuning)

> **Mẹo (tip)**
>
> [Tinh chỉnh network stack](https://fasterdata.es.net/host-tuning/linux/) có thể hữu ích cho môi trường có đường truyền nhiều gigabit và workload dùng nhiều [stream](../../how-to-use-rabbitmq/04-streams/04-00-streams.md).
>
> Tuy nhiên, giá trị cao hơn không nhất thiết cho kết quả tốt hơn, và tinh chỉnh mạng của kernel là [khoa học, không phải nghệ thuật](https://fasterdata.es.net/host-tuning/background/#t2).

Thiết lập của hệ điều hành có thể ảnh hưởng tới hoạt động của RabbitMQ. Một số liên quan trực tiếp tới mạng (vd. thiết lập TCP), số khác ảnh hưởng tới socket TCP lẫn các thứ khác (vd. giới hạn file handle mở).

Hiểu các giới hạn này là quan trọng, vì chúng có thể thay đổi tùy workload.

### Các tùy chọn kernel chính liên quan (Key Relevant Kernel Options)

Một số tùy chọn kernel cấu hình được quan trọng gồm (lưu ý dù tên như vậy, chúng có hiệu lực với cả connection IPv4 và IPv6):

| Thiết lập kernel | Mô tả |
|---|---|
| `fs.file-max` | Số file tối đa kernel cấp phát. Có thể xem giới hạn và giá trị hiện tại bằng `/proc/sys/fs/file-nr`. |
| `net.ipv4.ip_local_port_range` | Dải cổng IP cục bộ, định nghĩa bằng một cặp giá trị. Dải phải có đủ chỗ cho số connection đồng thời cao nhất. |
| `net.ipv4.tcp_tw_reuse` | Khi bật, cho phép kernel dùng lại các socket ở trạng thái `TIME_WAIT` khi an toàn. Xem [Đối phó với connection churn cao](#dealing-with-high-connection-churn). Tùy chọn này nguy hiểm khi client và các bên kết nối qua NAT. |
| `net.ipv4.tcp_fin_timeout` | Giảm timeout này xuống khoảng 15-30 giây sẽ giảm thời gian các connection đã đóng ở trạng thái TIME_WAIT. Xem [Đối phó với connection churn cao](#dealing-with-high-connection-churn). |
| `net.core.somaxconn` | Kích thước hàng đợi lắng nghe (số connection đang được thiết lập cùng lúc). Mặc định là 128. Tăng lên 4096 trở lên để hỗ trợ các đợt connection đi vào dồn dập, vd. khi client kết nối lại hàng loạt. |
| `net.ipv4.tcp_max_syn_backlog` | Số request kết nối tối đa được ghi nhớ mà chưa nhận được xác nhận từ client đang kết nối. Mặc định là 128, giá trị tối đa là 65535. 4096 và 8192 là giá trị khởi đầu khuyến nghị khi tối ưu cho throughput. |
| `net.ipv4.tcp_keepalive_*` | `net.ipv4.tcp_keepalive_time`, `net.ipv4.tcp_keepalive_intvl` và `net.ipv4.tcp_keepalive_probes` cấu hình TCP keepalive.<br/><br/>AMQP 0-9-1 và STOMP có [heartbeat](../../how-to-use-rabbitmq/07-protocols/07-04-heartbeats.md), phần nào khắc phục tác động của nó, cụ thể là có thể mất nhiều phút để phát hiện một bên không phản hồi, ví dụ khi hỏng phần cứng hoặc mất điện. MQTT cũng có cơ chế keepalive riêng, cùng ý tưởng nhưng khác tên.<br/><br/>Khi bật TCP keepalive với thiết lập mặc định, nên đặt timeout heartbeat là 8-20 giây. Xem thêm ghi chú về TCP keepalive ở phần sau của hướng dẫn này. |
| `net.ipv4.conf.default.rp_filter` | Bật lọc đường đi ngược (reverse path filtering). Nếu [giả mạo địa chỉ IP](http://en.wikipedia.org/wiki/IP_address_spoofing) không phải mối lo với hệ thống của bạn, hãy tắt nó. |

Lưu ý giá trị mặc định của chúng khác nhau giữa các bản phát hành kernel Linux và bản phân phối. Nên dùng phiên bản kernel gần đây (như 6.x trở lên).

### Cấu hình bằng sysctl (sysctl-based Configuration)

Việc tinh chỉnh tham số kernel khác nhau giữa các hệ điều hành. Hướng dẫn này tập trung vào Linux. Để cấu hình một tham số kernel tương tác, dùng `sysctl -w` (cần quyền superuser), ví dụ:

```bash
sysctl -w fs.file-max 200000
```

Để thay đổi là vĩnh viễn (giữ qua các lần khởi động lại), cần thêm chúng vào `/etc/sysctl.conf`. Xem chi tiết ở [sysctl(8)](http://man7.org/linux/man-pages/man8/sysctl.8.html) và [sysctl.conf(5)](http://man7.org/linux/man-pages/man5/sysctl.conf.5.html).

Tinh chỉnh TCP stack là chủ đề rộng, được trình bày rất chi tiết ở nơi khác:

 * [Enabling High Performance Data Transfers](https://www.psc.edu/research/networking/tcp-tune/)
 * [Network Tuning Guide](https://fasterdata.es.net/network-tuning/)

<a id="socket-gen-tcp-options"></a>
## Tùy chọn socket TCP (TCP Socket Options)

<a id="socket-gen-tcp-options-common"></a>
### Các tùy chọn phổ biến (Common Options)

| Thiết lập | Mô tả |
|---|---|
| `tcp_listen_options.nodelay` | Khi đặt là `true`, tắt [thuật toán Nagle](http://en.wikipedia.org/wiki/Nagle's_algorithm). Mặc định là true. Rất nên dùng cho phần lớn người dùng. |
| `tcp_listen_options.sndbuf` | Xem phần bàn về buffer TCP ở trên. Giá trị mặc định do hệ điều hành tự động điều chỉnh, thường trong khoảng 88 KiB đến 128 KiB trên các phiên bản Linux hiện đại. Tăng kích thước buffer cải thiện throughput của consumer và tăng lượng RAM của mỗi connection. Giảm thì có tác dụng ngược lại. |
| `tcp_listen_options.recbuf` | Xem phần bàn về buffer TCP ở trên. Tác dụng của giá trị mặc định tương tự `tcp_listen_options.sndbuf` nhưng cho publisher và các thao tác giao thức nói chung. |
| `tcp_listen_options.backlog` | Kích thước tối đa của hàng đợi connection TCP chưa được nhận. Khi đạt kích thước này, connection mới bị từ chối. Đặt là 4096 trở lên cho môi trường có hàng nghìn connection đồng thời và client có thể kết nối lại hàng loạt. |
| `tcp_listen_options.keepalive` | Khi đặt là `true`, bật TCP keepalive (xem ở trên). Mặc định là `false`. Hợp lý cho môi trường mà connection có thể nhàn rỗi lâu (ít nhất 10 phút), dù vẫn nên dùng [heartbeat](../../how-to-use-rabbitmq/07-protocols/07-04-heartbeats.md) hơn tùy chọn này. |

<a id="socket-gen-tcp-options-defaults"></a>
### Giá trị mặc định (Defaults)

Dưới đây là cấu hình tùy chọn socket TCP mặc định mà RabbitMQ dùng:

 * Backlog connection TCP giới hạn ở 128 connection
 * Thuật toán Nagle bị tắt
 * Bật lingering cho socket của server với timeout 0

<a id="heartbeats"></a>
## Heartbeat (Heartbeats)

Một số giao thức RabbitMQ hỗ trợ, gồm AMQP 0-9-1, có *heartbeat*, một cách để phát hiện bên TCP đã chết nhanh hơn. Xem [hướng dẫn về heartbeat](../../how-to-use-rabbitmq/07-protocols/07-04-heartbeats.md) để biết thêm.

<a id="nettick"></a>
## Net Tick Time (Net Tick Time)

[Heartbeat](../../how-to-use-rabbitmq/07-protocols/07-04-heartbeats.md) được dùng để phát hiện sự cố của một bên hoặc của connection giữa client và node RabbitMQ. [net_ticktime](./06-05-nettick.md) có cùng mục đích nhưng cho giao tiếp giữa các node trong cluster. Giá trị dưới 5 (giây) có thể gây báo động giả và không được khuyến nghị.

<a id="tcp-keepalives"></a>
## TCP keepalive (TCP Keepalives)

TCP có một cơ chế cùng mục đích với heartbeat (còn gọi là keepalive) của các giao thức nhắn tin và net tick timeout nói ở trên: TCP keepalive. Do giá trị mặc định không phù hợp, TCP keepalive thường không hoạt động như mong đợi: mất rất lâu (chẳng hạn một giờ trở lên) để phát hiện một bên đã chết. Tuy nhiên khi được tinh chỉnh, chúng có thể phục vụ cùng mục đích như heartbeat và dọn các connection TCP cũ, vd. với client chọn không dùng heartbeat, dù cố ý hay không.

Dưới đây là ví dụ cấu hình sysctl cho TCP keepalive, coi connection TCP là đã chết hoặc không tới được sau 70 giây (4 lần thử, mỗi lần cách 10 giây, sau khi connection nhàn rỗi 30 giây):

```ini
net.ipv4.tcp_keepalive_time=30
net.ipv4.tcp_keepalive_intvl=10
net.ipv4.tcp_keepalive_probes=4
```

TCP keepalive có thể là cơ chế phòng vệ bổ sung hữu ích trong môi trường mà người vận hành RabbitMQ không kiểm soát được thiết lập của ứng dụng hoặc client library được dùng.

<a id="handshake-timeout"></a>
## Timeout bắt tay connection (Connection Handshake Timeout)

RabbitMQ có timeout cho việc bắt tay connection, mặc định 10 giây. Khi client chạy trong môi trường rất hạn chế, có thể cần tăng timeout. Làm việc này qua `rabbit.handshake_timeout` (tính bằng mili giây):

```ini
handshake_timeout = 20000
```

Cần chỉ ra rằng điều này chỉ cần với client và mạng rất hạn chế. Timeout bắt tay trong các hoàn cảnh khác cho thấy vấn đề nằm ở chỗ khác.

<a id="tls-handshake"></a>
### Bắt tay TLS (TLS Handshake)

Nếu [bật TLS](./06-02-ssl.md), có thể cần tăng cả timeout bắt tay TLS. Làm việc này qua `rabbit.ssl_handshake_timeout` (tính bằng mili giây):

```ini
ssl_handshake_timeout = 10000
```

<a id="dns"></a>
## Phân giải hostname và DNS (Hostname Resolution and DNS)

Trong nhiều trường hợp, RabbitMQ dựa vào Erlang runtime cho giao tiếp giữa các node (gồm cả các công cụ như `rabbitmqctl`, `rabbitmq-plugins`, v.v.). Client library cũng phân giải hostname khi kết nối tới node RabbitMQ. Phần này trình bày ngắn gọn các vấn đề thường gặp nhất liên quan tới việc đó.

<a id="dns-resolution-by-clients"></a>
### Do client library thực hiện (Performed by Client Libraries)

Nếu client library được cấu hình kết nối tới một hostname, nó phân giải hostname. Tùy cấu hình DNS và resolver cục bộ (`/etc/hosts` và tương tự), việc này có thể mất một thời gian. Cấu hình sai có thể dẫn tới timeout khi phân giải, vd. khi thử phân giải một hostname cục bộ như `my-dev-machine` qua DNS. Hệ quả là connection của client có thể mất rất lâu (từ hàng chục giây tới vài phút).

<a id="dns-resolution-by-nodes"></a>
### Tên node RabbitMQ ngắn và đầy đủ (Short and Fully-qualified RabbitMQ Node Names)

RabbitMQ dựa vào Erlang runtime cho giao tiếp giữa các node. Tên node Erlang chứa một hostname, hoặc ngắn (`rmq1`) hoặc đầy đủ (`rmq1.dev.megacorp.local`). Runtime không cho phép trộn hostname ngắn và đầy đủ. Mỗi node trong cluster phải phân giải được hostname của mọi node khác, dù ngắn hay đầy đủ.

Theo mặc định RabbitMQ dùng hostname ngắn. Đặt biến môi trường `RABBITMQ_USE_LONGNAME` để node RabbitMQ dùng tên đầy đủ, vd. `rmq1.dev.megacorp.local`.

<a id="dns-reverse-dns-lookups"></a>
### Tra cứu DNS ngược (Reverse DNS Lookups)

Nếu tùy chọn cấu hình `reverse_dns_lookups` được đặt là `true`, RabbitMQ thực hiện tra cứu DNS ngược cho địa chỉ IP của client và liệt kê hostname trong thông tin connection (vd. trong [Management UI](../../how-to-use-rabbitmq/06-plugins/06-01-management.md)).

Tra cứu DNS ngược có thể mất rất lâu nếu việc phân giải hostname của node không được cấu hình tối ưu. Điều này có thể làm tăng độ trễ khi nhận connection của client.

Để bật tường minh tra cứu DNS ngược:

```ini
reverse_dns_lookups = true
```

Để tắt tra cứu DNS ngược:

```ini
reverse_dns_lookups = false
```

<a id="the-inetrc-file"></a>
### File inetrc (The inetrc File)

[Erlang runtime](../09-operations/09-02-runtime.md) cho phép tinh chỉnh một số thiết lập liên quan tới phân giải hostname bằng một file gọi là [file inetrc](http://erlang.org/doc/apps/erts/inet_cfg.html).

Có thể chỉ định đường dẫn tới file bằng cách thêm một đối số runtime qua [biến môi trường `RABBITMQ_SERVER_ADDITIONAL_ERL_ARGS`](../02-configuration/02-00-configure.md):

**bash**

```bash
export RABBITMQ_SERVER_ADDITIONAL_ERL_ARGS="-kernel inetrc '/path/to/inetrc.file'"
```

**PowerShell**

```PowerShell
$env:ERL_INETRC = "-kernel inetrc 'c:\path\to\inetrc.file'"
```

Có thể dùng file này để cấu hình một số thiết lập liên quan tới phân giải hostname trên node (không phải toàn hệ thống):

 * Hostname và địa chỉ host (tương tự [file hosts cục bộ](https://en.wikipedia.org/wiki/Hosts_(file)))
 * Tên miền cục bộ
 * Nameserver
 * Cách tra cứu hostname ưu tiên (vd. file hosts cục bộ hay DNS)
 * Thời gian cache hostname
 * Các search domain

Xem [tài liệu file inetrc](http://erlang.org/doc/apps/erts/inet_cfg.html) để biết thêm.

<a id="dns-verify-resolution"></a>
### Kiểm tra việc phân giải hostname (Verify Hostname Resolution)

Vì phân giải hostname là [điều kiện tiên quyết để các node giao tiếp thành công](../07-clustering/07-01-clustering.md#hostname-resolution-requirement), công cụ CLI có hai lệnh giúp kiểm tra việc phân giải hostname trên node hoạt động như mong đợi. Các lệnh này không nhằm thay thế [`dig`](https://en.wikipedia.org/wiki/Dig_(command)) và các công cụ DNS chuyên biệt khác, mà cho cách thực hiện các kiểm tra cơ bản nhất, có tính tới [các tính năng phân giải hostname của Erlang runtime](https://erlang.org/doc/apps/erts/inet_cfg.html).

Lệnh đầu tiên là `rabbitmq-diagnostics resolve_hostname`:

```bash
# resolves node2.cluster.local.svc to IPv6 addresses on node rabbit@node1.cluster.local.svc
rabbitmq-diagnostics resolve_hostname node2.cluster.local.svc --address-family IPv6 -n rabbit@node1.cluster.local.svc

# makes local CLI tool resolve node2.cluster.local.svc to IPv4 addresses
rabbitmq-diagnostics resolve_hostname node2.cluster.local.svc --address-family IPv4 --offline
```

Lệnh thứ hai là `rabbitmq-diagnostics resolver_info`:

```bash
rabbitmq-diagnostics resolver_info
```

Nó báo các thiết lập resolver chính như thứ tự tra cứu (công cụ CLI nên ưu tiên resolver của hệ điều hành, file inetrc, v.v.) cùng các mục hostname trong inetrc nếu có:

```
Runtime Hostname Resolver (inetrc) Settings

Lookup order: native
Hosts file: /etc/hosts
Resolver conf file: /etc/resolv.conf
Cache size:

inetrc File Host Entries

(none)
```

<a id="logging"></a>
## Ghi log sự kiện connection (Connection Event Logging)

Xem [Các sự kiện vòng đời connection](../02-configuration/02-02-logging.md#connection-lifecycle-events) trong hướng dẫn về log.

<a id="troubleshooting-where-to-start"></a>
## Xử lý sự cố kết nối mạng (Troubleshooting Network Connectivity)

Phương pháp [xử lý sự cố liên quan tới mạng](./06-03-troubleshooting-networking.md) được trình bày trong một hướng dẫn riêng.

<a id="firewalls-mac-os"></a>
## MacOS Application Firewall (MacOS Application Firewall)

Trên hệ thống MacOS có bật [Application Firewall](https://support.apple.com/en-us/HT201642), phải cho phép các tiến trình Erlang runtime bind vào cổng và nhận connection. Nếu không, node RabbitMQ không bind được vào [các cổng](#ports) của nó và không khởi động được.

Có thể xem danh sách ứng dụng bị chặn ở `Security and Privacy` => `Firewall` trong cài đặt hệ thống.

Để "bỏ chặn" một công cụ dòng lệnh, dùng `sudo /usr/libexec/ApplicationFirewall/socketfilterfw`. Các ví dụ dưới đây giả định Erlang được cài ở `/usr/local/Cellar/erlang/{version}`, đường dẫn mà formula Erlang của Homebrew dùng:

```bash
# allow CLI tools and shell to bind to ports and accept inbound connections
sudo /usr/libexec/ApplicationFirewall/socketfilterfw --add /usr/local/Cellar/erlang/{version}/lib/erlang/bin/erl
sudo /usr/libexec/ApplicationFirewall/socketfilterfw --unblockapp /usr/local/Cellar/erlang/{version}/lib/erlang/bin/erl
```

```bash
# allow server nodes (Erlang VM) to bind to ports and accept inbound connections
sudo /usr/libexec/ApplicationFirewall/socketfilterfw --add /usr/local/Cellar/erlang/{version}/lib/erlang/erts-{erts version}/bin/beam.smp
sudo /usr/libexec/ApplicationFirewall/socketfilterfw --unblockapp /usr/local/Cellar/erlang/{version}/lib/erlang/erts-{erts version}/bin/beam.smp
```

Lưu ý đối số dòng lệnh của `socketfilterfw` có thể khác nhau giữa các bản phát hành MacOS. Để xem các đối số dòng lệnh được hỗ trợ, dùng

```bash
sudo /usr/libexec/ApplicationFirewall/socketfilterfw --help
```

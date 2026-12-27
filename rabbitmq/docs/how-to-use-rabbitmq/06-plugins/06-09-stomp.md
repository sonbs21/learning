# STOMP plugin (STOMP Plugin)

> Nguồn: <https://www.rabbitmq.com/docs/stomp>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="overview"></a>
## Tổng quan (Overview)

RabbitMQ hỗ trợ [STOMP](http://stomp.github.io) qua một plugin có sẵn trong bản phân phối lõi. Plugin hỗ trợ STOMP từ phiên bản 1.0 tới [1.2](https://stomp.github.io/stomp-specification-1.2.html), với một số [phần mở rộng và hạn chế](#extensions-and-restrictions).

Client STOMP có thể tương tác với các giao thức khác. Mọi chức năng trong [management UI](./06-01-management.md) và một số plugin khác đều dùng được với STOMP, dù có thể có vài hạn chế hoặc cần chỉnh các giá trị mặc định.

<a id="enabling-plugin"></a>
## Bật plugin (Enabling the Plugin)

STOMP plugin có sẵn trong bản phân phối RabbitMQ. Trước khi client kết nối được, phải bật plugin bằng [rabbitmq-plugins](../../how-to-manage-rabbitmq/01-cli/01-00-cli.md):

```bash
rabbitmq-plugins enable rabbitmq_stomp
```

<a id="configuration"></a>
## Cấu hình plugin (Plugin Configuration)

<a id="connection-limit"></a>
### Giới hạn connection (Connection Limit)

Từ RabbitMQ 4.4, đặt `stomp.max_connections` để giới hạn số connection STOMP đồng thời trên mỗi node. Mặc định là `infinity` (không giới hạn).

<a id="tcp-listeners"></a>
### Listener TCP (TCP Listeners)

Khi không có cấu hình nào, STOMP Adapter lắng nghe trên mọi giao diện mạng ở cổng 61613, với login/passcode mặc định là `guest`/`guest`.

Để đổi cổng của listener, sửa [file cấu hình](../../how-to-manage-rabbitmq/02-configuration/02-00-configure.md#configuration-files) để có biến `tcp_listeners` cho ứng dụng `rabbitmq_stomp`.

Ví dụ, một file cấu hình tối giản đổi cổng của listener thành 12345 sẽ trông như sau:

```ini
stomp.listeners.tcp.1 = 12345
```

còn file đổi listener để chỉ lắng nghe trên localhost (cả IPv4 và IPv6) sẽ trông như sau:

```ini
stomp.listeners.tcp.1 = 127.0.0.1:61613
stomp.listeners.tcp.2 = ::1:61613
```

#### Tùy chọn của listener TCP (TCP Listener Options)

Plugin hỗ trợ cấu hình các tùy chọn của listener TCP.

Các thiết lập dùng chung tiền tố `stomp.tcp_listen_options`, và điều khiển những thứ như kích thước bộ đệm TCP, độ dài hàng đợi connection TCP tới, có bật [TCP keepalive](../07-protocols/07-04-heartbeats.md#tcp-keepalives) hay không, v.v. Xem chi tiết ở [hướng dẫn về mạng](../../how-to-manage-rabbitmq/06-networking/06-01-networking.md).

```ini
stomp.listeners.tcp.1 = 127.0.0.1:61613
stomp.listeners.tcp.2 = ::1:61613

stomp.tcp_listen_options.backlog = 4096
stomp.tcp_listen_options.recbuf  = 131072
stomp.tcp_listen_options.sndbuf  = 131072

stomp.tcp_listen_options.keepalive = true
stomp.tcp_listen_options.nodelay   = true

stomp.tcp_listen_options.exit_on_close = true
stomp.tcp_listen_options.send_timeout  = 120
```

<a id="tls"></a>
### Hỗ trợ TLS (TLS Support)

Để dùng TLS cho connection STOMP, [phải cấu hình TLS](../../how-to-manage-rabbitmq/06-networking/06-02-ssl.md) trong broker. Để bật connection STOMP có TLS, thêm listener TLS cho STOMP bằng các khóa cấu hình `stomp.listeners.ssl.*`.

Plugin sẽ dùng chứng chỉ và khóa của server RabbitMQ core (giống như listener AMQP 0-9-1 và AMQP 1.0):

```ini
ssl_options.cacertfile = /path/to/tls/ca_certificate.pem
ssl_options.certfile   = /path/to/tls/server_certificate.pem
ssl_options.keyfile    = /path/to/tls/server_key.pem
ssl_options.verify     =  verify_peer
ssl_options.fail_if_no_peer_cert = true

stomp.listeners.tcp.1 = 61613
# default TLS-enabled port for STOMP connections
stomp.listeners.ssl.1 = 61614
```

Cấu hình này tạo một listener TCP thông thường ở cổng 61613 và một listener TLS ở cổng 61614.

Khi đã thiết lập listener TLS, có thể bạn muốn tắt mọi listener không có TLS. Có thể cấu hình như sau:

```ini
stomp.listeners.tcp   = none
stomp.listeners.ssl.1 = 61614
```

<a id="default-credentials"></a>
### User mặc định (Default User)

STOMP adapter của RabbitMQ cho phép frame `CONNECT` bỏ qua header `login` và `passcode` nếu đã cấu hình giá trị mặc định.

Để cấu hình login và passcode mặc định, thêm phần `default_user` vào cấu hình ứng dụng `rabbitmq_stomp`. Ví dụ:

```ini
stomp.default_user = guest
stomp.default_pass = guest
```

Cấu hình ví dụ trên đặt `guest`/`guest` làm cặp login/passcode mặc định.

<a id="tls-certificate-authentication"></a>
### Xác thực bằng chứng chỉ client TLS/x509 (Authentication with TLS/x509 client certificates)

Plugin có thể xác thực connection có TLS bằng cách lấy tên từ chứng chỉ TLS (x509) của client, không cần mật khẩu.

Để an toàn, server phải được [cấu hình các tùy chọn TLS](#tls) với `fail_if_no_peer_cert` là `true` và `verify` là `verify_peer`, để buộc mọi client TLS phải có chứng chỉ client xác minh được.

Để bật tính năng này, đặt `ssl_cert_login` là `true` cho ứng dụng `rabbitmq_stomp`. Ví dụ:

```ini
stomp.ssl_cert_login = true
```

Theo mặc định, tên user sẽ là dạng chuỗi gần giống RFC4514 của Distinguished Name trong phần subject của chứng chỉ, tương tự kết quả của tùy chọn "-nameopt RFC2253" trong OpenSSL.

Để dùng Common Name thay thế, thêm:

```ini
ssl_cert_login_from = common_name
```

vào cấu hình.

Lưu ý:

* User được xác thực phải tồn tại trong (các) backend xác thực / phân quyền đã cấu hình.
* Client **không được** gửi header `login` và `passcode`.

<a id="cta.ic"></a>
### Kết nối ngầm (Implicit Connect)

Nếu cấu hình user mặc định hoặc dùng xác thực bằng chứng chỉ client SSL, bạn còn có thể cho phép client bỏ hẳn frame `CONNECT`. Ở chế độ này, nếu frame đầu tiên gửi trong phiên không phải `CONNECT`, client sẽ tự động được kết nối với tư cách user mặc định hoặc user lấy từ chứng chỉ SSL.

Để bật kết nối ngầm, đặt `implicit_connect` là `true` cho ứng dụng `rabbit_stomp`. Ví dụ:

```ini
stomp.default_user = guest
stomp.default_pass = guest
stomp.implicit_connect = true
```

Kết nối ngầm *không* được bật mặc định.

**Lưu ý:** client kết nối ngầm sẽ *không* nhận được frame `CONNECTED` từ server.

<a id="proxy-protocol"></a>
### Proxy protocol (Proxy Protocol)

STOMP plugin hỗ trợ [proxy protocol](http://www.haproxy.org/download/3.1/doc/proxy-protocol.txt). Tính năng này bị tắt mặc định. Để bật cho client STOMP:

```ini
stomp.proxy_protocol = true
```

Xem [hướng dẫn về mạng](../../how-to-manage-rabbitmq/06-networking/06-01-networking.md#proxy-protocol) để biết thêm về proxy protocol.

<a id="frame-size-limit"></a>
### Giới hạn kích thước frame (Frame Size Limit)

Giới hạn kích thước frame mặc định là 4Mb. Khi frame vượt giới hạn, đó là lỗi và connection bị đóng.

```ini
stomp.max_frame_size = 4 * 1024 * 1024
```

<a id="d"></a>
## Destination (Destinations)

Đặc tả STOMP không quy định broker phải hỗ trợ những loại destination nào; giá trị của header `destination` trong frame `SEND` và `MESSAGE` là tùy từng broker. STOMP adapter của RabbitMQ hỗ trợ một số loại destination khác nhau:

* `/exchange` -- `SEND` tới routing key bất kỳ và `SUBSCRIBE` với mẫu binding bất kỳ;
* `/queue` -- `SEND` và `SUBSCRIBE` với queue do STOMP gateway quản lý;
* `/amq/queue` -- `SEND` và `SUBSCRIBE` với queue được tạo bên ngoài STOMP gateway;
* `/topic` -- `SEND` và `SUBSCRIBE` với topic tạm thời (transient) và bền vững (durable);
* `/temp-queue/` -- tạo queue tạm (chỉ trong header `reply-to`).

### Ngữ nghĩa AMQP 0-9-1 (AMQP 0-9-1 Semantics)

Header `destination` trên frame `MESSAGE` được đặt như thể message xuất phát từ một frame `SEND`:

* message publish tới default exchange có destination là `/queue/`*queuename*;
* message publish tới `amq.topic` có destination là `/topic/`*routing_key*;
* mọi message khác có destination là `/exchange/`*exchange_name*[`/`*routing_key*].

Nếu *queuename*, *exchange_name* hoặc *routing_key* có `/`, `%` hoặc byte không thuộc ASCII, mỗi ký tự đó được thay bằng chuỗi `%`*dd*, trong đó *dd* là mã thập lục phân của byte.

Do các quy tắc này, destination trên frame `MESSAGE` có thể không khớp chính xác với destination trên frame `SEND` đã publish nó.

Các destination khác nhau có giá trị mặc định khác nhau cho tham số queue. Có thể điều khiển chúng tường minh bằng header, như giải thích ở phần sau của hướng dẫn này.

<a id="d.ed"></a>
### Destination dạng exchange (Exchange Destinations)

Có thể truy cập mọi tổ hợp exchange/queue hoặc exchange/routing key bằng destination có tiền tố `/exchange`.

Với frame `SUBSCRIBE`, dùng được destination dạng `/exchange/<name>[/<pattern>]`. Destination này:

* tạo một queue độc quyền (exclusive), tự xóa (auto-delete) trên exchange `<name>`;
* nếu có `<pattern>`, bind queue với exchange `<name>` bằng `<pattern>`; và
* đăng ký một subscription với queue cho phiên STOMP hiện tại.

Với frame `SEND`, dùng được destination dạng `/exchange/<name>[/<routing-key>]`. Destination này:

* gửi tới exchange `<name>` với routing key `<routing-key>`.

**Lưu ý:** destination dạng exchange *không* phù hợp để tiêu thụ message từ queue đã có. Một queue mới được tạo cho mỗi subscriber và được bind với exchange đã chỉ định bằng routing key đã cung cấp. Để làm việc với queue đã có, dùng destination [`/amq/queue`](#d.aqd).

<a id="d.qd"></a>
### Destination dạng queue (Queue Destinations)

Với queue đơn giản, có thể dùng destination dạng `/queue/<name>`.

Destination dạng queue giao mỗi message cho tối đa một subscriber. Message gửi khi chưa có subscriber nào sẽ nằm trong queue cho tới khi có subscriber kết nối tới queue.

#### Ngữ nghĩa AMQP 0-9-1 (AMQP 0-9-1 Semantics)

Với frame `SUBSCRIBE`, các destination này tạo một queue dùng chung `<name>`. Một subscription với queue `<name>` được tạo cho phiên STOMP hiện tại.

Với frame `SEND`, một queue dùng chung `<name>` được tạo ở lần `SEND` *đầu tiên* tới destination này trong phiên, các lần sau thì không. Message được gửi tới default exchange với routing key `<name>`.

Nếu không chỉ định tham số queue nào, queue được giả định là bền vững (durable), không độc quyền, không tự xóa.

<a id="d.aqd"></a>
### Destination dạng AMQ queue (AMQ Queue Destinations)

Để trỏ tới queue đã có, được tạo bên ngoài STOMP adapter, dùng destination dạng `/amq/queue/<name>`.

#### Ngữ nghĩa AMQP 0-9-1 (AMQP 0-9-1 Semantics)

Với cả frame `SEND` và `SUBSCRIBE`, không có queue nào được tạo. Với frame `SUBSCRIBE`, nếu queue không tồn tại thì đó là lỗi.

Với frame `SEND`, message được gửi thẳng tới queue đã có tên `<name>` qua default exchange.

Với frame `SUBSCRIBE`, một subscription với queue đã có `<name>` được tạo cho phiên STOMP hiện tại.

Nếu không chỉ định tham số queue nào, queue được giả định là bền vững, không độc quyền, không tự xóa.

<a id="d.td"></a>
### Destination dạng topic (Topic Destinations)

Có lẽ loại destination phổ biến nhất mà client STOMP dùng là `/topic/<name>`. Chúng so khớp topic của message được publish với mẫu của subscriber, và có thể định tuyến một message tới nhiều subscriber (mỗi subscriber nhận bản sao riêng). Destination dạng topic hỗ trợ mọi mẫu định tuyến của [topic exchange trong AMQP 0-9-1](https://www.rabbitmq.com/tutorials/amqp-concepts).

Message gửi tới destination dạng topic không có subscriber nào đang hoạt động sẽ bị loại bỏ.

#### Ngữ nghĩa AMQP 0-9-1 (AMQP 0-9-1 Semantics)

Với frame `SEND`, message được gửi tới exchange `amq.topic` với routing key `<name>`.

Với frame `SUBSCRIBE`, một queue tự xóa, không bền vững được tạo và bind với exchange `amq.topic` bằng routing key `<name>`. Một subscription với queue được tạo.

Có thể chỉ định exchange mặc định khác `amq.topic` bằng thiết lập `stomp.default_topic_exchange`:

```ini
stomp.default_topic_exchange = some.exchange
```

<a id="d.dts"></a>
### Subscription bền vững với topic (Durable Topic Subscriptions)

STOMP adapter hỗ trợ subscription bền vững với topic. Subscription bền vững cho phép client ngắt kết nối rồi kết nối lại tới STOMP broker khi cần, mà không bỏ lỡ message gửi tới topic.

Bản thân topic không phải bền vững hay tạm thời; chính ***subscription*** mới là bền vững hoặc tạm thời. Có thể dùng lẫn cả hai loại với cùng một topic.

#### Tạo subscription bền vững (Creating a Durable Subscription)

Để tạo subscription bền vững, đặt header `durable` là `true` trong frame `SUBSCRIBE`. `persistent` cũng được hỗ trợ như tên gọi khác của `durable`, để tương thích ngược với các phiên bản plugin cũ.

Khi tạo subscription bền vững với destination dạng topic, đặt `auto-delete` là `false` để bảo đảm queue đứng sau subscription không bị xóa khi subscriber cuối cùng ngắt kết nối.

Khi tạo subscription bền vững, phải chỉ định header `id`. Ví dụ:

```
SUBSCRIBE
destination:/topic/my-durable
id:1234
durable:true
auto-delete:false
```

#### Ngữ nghĩa AMQP 0-9-1 (AMQP 0-9-1 Semantics)

Với frame `SEND`, message được gửi tới exchange `amq.topic` với routing key `<name>`.

Với frame `SUBSCRIBE`, một queue *dùng chung* được tạo cho mỗi cặp ID subscription và destination riêng biệt, và được bind với exchange `amq.topic` bằng routing key `<name>`. Một subscription với queue được tạo.

*Lưu ý:* có thể chỉ định exchange mặc định khác `amq.topic` bằng thiết lập `stomp.default_topic_exchange`.

#### Xóa subscription bền vững (Deleting a Durable Subscription)

Để xóa vĩnh viễn một subscription bền vững, gửi frame `UNSUBSCRIBE` cho ID subscription đó, với giá trị header `durable` và `auto-delete` giống như khi subscribe.

Ví dụ:

```
UNSUBSCRIBE
id:1234
durable:true
auto-delete:false
```

<a id="d.tqd"></a>
### Destination dạng queue tạm (Temp Queue Destinations)

Destination dạng queue tạm cho phép định nghĩa destination tạm thời trong header `reply-to` của frame `SEND`.

Queue tạm do broker quản lý, và danh tính của chúng là riêng tư với từng phiên, nên không cần chọn tên khác nhau cho queue tạm ở các phiên khác nhau.

Để dùng queue tạm, đặt header `reply-to` trên frame `SEND` với giá trị bắt đầu bằng `/temp-queue/`. Ví dụ:

```
SEND
destination:/queue/reply-test
reply-to:/temp-queue/foo

Hello World!
```

Frame này tạo một queue tạm (có tên được sinh ra), riêng tư với phiên, và tự động subscribe queue đó.

Queue tạm là queue [do server đặt tên](../03-queues/03-00-queues.md#server-named-queues), dùng tiền tố `amq.gen-*`.

Một phiên khác dùng `reply-to:/temp-queue/foo` sẽ có một queue mới, riêng biệt được tạo.

ID subscription nội bộ là chuỗi `/temp-queue/` ghép với tên queue tạm (trong ví dụ này là `/temp-queue/foo`). Có thể dùng ID subscription để nhận diện message trả lời. Không thể nhận diện message trả lời bằng header `destination`, vì header này khác với giá trị trong header `reply-to`. Subscription nội bộ dùng chế độ tự động ack và không thể hủy.

Destination `/temp-queue/` ***không*** phải là tên destination mà client nhận dùng khi gửi câu trả lời. Thay vào đó, client nhận lấy tên queue (thật) để trả lời từ header `reply-to` của frame `MESSAGE`. Sau đó dùng tên này làm giá trị header `destination` trong frame `SEND` gửi đi để trả lời `MESSAGE` đã nhận.

Tên queue dùng để trả lời là giá trị không cần diễn giải, và không thể suy ra từ tên `/temp-queue/`.

Frame `SEND` và `SUBSCRIBE` ***không được*** chứa destination `/temp-queue` trong header `destination`. Không thể gửi message tới destination `/temp-queue`, và subscription với queue trả lời được tạo tự động.

#### Ngữ nghĩa AMQP 0-9-1 (AMQP 0-9-1 Semantics)

Mỗi `/temp-queue/` ứng với một queue ẩn danh, độc quyền, tự xóa riêng biệt. Vì vậy không cần dọn dẹp queue trả lời một cách tường minh.

<a id="d.ugqn"></a>
### Tên queue do người dùng đặt cho destination dạng topic và exchange (User generated queue names for Topic and Exchange destinations)

Khi subscribe một destination dạng `exchange` hoặc `topic`, RabbitMQ mặc định sinh tên queue. Có thể cung cấp tên tùy chỉnh bằng header `x-queue-name`:

```
SUBSCRIBE
destination:/topic/alarms
x-queue-name:my-alarms-queue
```

<a id="queue-parameters"></a>
## Điều khiển tham số queue của RabbitMQ bằng STOMP (Controlling RabbitMQ Queue Parameters with STOMP)

Có thể điều khiển [thuộc tính của queue](../03-queues/03-00-queues.md) qua header STOMP:

 * `durable` (tên gọi khác: `persistent`)
 * `auto-delete`
 * `exclusive`

cộng với các đối số tùy chọn ("x-arguments") để điều khiển dead lettering, TTL của queue và message, giới hạn queue, v.v.:

 * `x-dead-letter-exchange`
 * `x-dead-letter-routing-key`
 * `x-expires`
 * `x-message-ttl`
 * `x-max-length`
 * `x-max-length-bytes`
 * `x-max-age` (chỉ có cho [stream](../04-streams/04-00-streams.md))
 * `x-stream-max-segment-size-bytes` (chỉ có cho [stream](../04-streams/04-00-streams.md))
 * `x-overflow`
 * `x-max-priority`
 * `x-queue-type` (để [khai báo](../03-queues/03-01-quorum-queues.md#declaring) được [quorum queue](../03-queues/03-01-quorum-queues.md) và [stream](../04-streams/04-00-streams.md))

Ý nghĩa của mỗi header giống như khi khai báo queue qua AMQP 0-9-1. Xem chi tiết ở phần còn lại của tài liệu.

<a id="policies"></a>
## Dùng policy với STOMP (Using Policies with STOMP)

[Policy](../../how-to-manage-rabbitmq/04-policies-and-parameters/04-01-policies.md) của RabbitMQ cho phép cấu hình thuộc tính của queue và exchange một cách linh hoạt, tập trung. Có thể dùng policy với các queue mà STOMP plugin dùng.

Nhờ policy, có thể dùng thêm nhiều tính năng của RabbitMQ với STOMP:

 * [Dead lettering](../03-queues/03-06-dlx.md)
 * [Thời hạn của queue và TTL message theo queue](../03-queues/03-03-ttl.md)
 * [Giới hạn độ dài queue](../03-queues/03-04-maxlength.md)

Queue được tạo cho subscription dạng topic và exchange mà không có header `x-queue-name` được đặt tên theo dạng `stomp-subscription-*`, nhờ đó dễ khớp chúng trong [policy](../../how-to-manage-rabbitmq/04-policies-and-parameters/04-01-policies.md).

Ví dụ, để giới hạn độ dài các queue của subscription ở 1000 message, tạo policy sau:

```bash
rabbitmqctl set_policy stomp-queues "^stomp-" '{"max-length":1000}' --apply-to queues
```

với `rabbitmqctl.bat` trên Windows:

```PowerShell
rabbitmqctl.bat set_policy stomp-queues "^stomp-" "{""max-length"":1000}" --apply-to queues
```

Lưu ý rằng mỗi lúc chỉ có một policy áp dụng cho một queue, nên để chỉ định nhiều đối số (ví dụ giới hạn độ dài queue và dead lettering), cần đặt chúng trong cùng một policy.

<a id="extensions-and-restrictions"></a>
## Phần mở rộng và hạn chế của giao thức (Protocol Extensions and Restrictions)

STOMP adapter của RabbitMQ nới lỏng giao thức ở `CONNECT` và hỗ trợ một số header không chuẩn trên một số frame. Các header bổ sung này cho phép dùng những tính năng không được mô tả trong đặc tả STOMP. Ngoài ra, một số header dành riêng cho server bị cấm. Chi tiết ở dưới đây.

<a id="pear.c"></a>
### Kết nối và virtual host (Connection and Virtual Hosts)

Frame `CONNECT` (hoặc `STOMP`) trong [STOMP 1.1](http://stomp.github.io/stomp-specification-1.1.html) có header bắt buộc `host` (để chọn virtual host dùng cho connection). RabbitMQ adapter cho phép bỏ qua header này.

Khi bỏ qua, virtual host mặc định (`/`) được dùng. Để cấu hình virtual host mặc định khác, thêm phần `default_vhost` vào cấu hình ứng dụng `rabbitmq_stomp`, ví dụ

```ini
stomp.default_vhost = /
```

Nếu chỉ định header `host`, giá trị phải là một trong các virtual host mà server RabbitMQ biết, nếu không connection bị từ chối. Header `host` vẫn được tôn trọng ngay cả khi phiên bản STOMP 1.0 được thương lượng lúc kết nối.

<a id="pear.mp"></a>
### Tính bền của message (Message Persistence)

Trên frame `SEND`, STOMP adapter hỗ trợ header `persistent`.

Đặt header `persistent` là `true` khiến message trở thành persistent.

Receipt cho frame `SEND` có `persistent:true` chỉ được gửi khi đã nhận confirm từ broker. Ngữ nghĩa chính xác của confirm với message persistent có ở [đây](../05-channels-and-reliability/05-02-confirms.md).

Frame `MESSAGE` của message persistent sẽ có header `persistent:true`.

<a id="ack-nack"></a>
### ACK và NACK (ACK and NACK)

STOMP plugin của RabbitMQ hỗ trợ các giá trị header subscription `auto`, `client` và `client-individual`, chúng ảnh hưởng tới cách thao tác `ACK` và `NACK` hoạt động.

Chế độ `auto` dùng ack tự động. Chế độ `client` là ack thủ công (do client điều khiển) cho nhiều message cùng lúc. `client-individual` là ack thủ công từng message một.

Frame `NACK` có thể kèm header tùy chọn `requeue`, điều khiển việc message được đưa lại vào queue hay bị loại bỏ/dead letter. Giá trị mặc định là `true`.

<a id="pear.p"></a>
### Prefetch (Prefetch)

Theo mặc định, prefetch count của mọi subscription là không giới hạn. Có thể điều khiển bằng cách đặt header `prefetch-count` trên frame `SUBSCRIBE` thành số nguyên mong muốn.

<a id="stream-support"></a>
### Hỗ trợ stream (Stream Support)

Frame `SUBSCRIBE` hỗ trợ header `x-stream-offset` để chỉ định offset bắt đầu tiêu thụ trong [stream](../04-streams/04-00-streams.md). Một frame subscription điển hình cho stream trông như sau:

```
SUBSCRIBE
destination:/amq/queue/my-stream
ack:client
prefetch-count:10
x-stream-offset:next
```

Lưu ý rằng các header `ack` và `prefetch-count` cũng cần thiết. Header `x-stream-offset` có ngữ nghĩa giống như trong [AMQP 0.9.1](../04-streams/04-00-streams.md#consuming), các giá trị có thể là:

 * `first` để bắt đầu tiêu thụ từ message đầu tiên có trong stream
 * `last` để bắt đầu tiêu thụ từ chunk message được ghi cuối cùng
 * `next` để bắt đầu tiêu thụ từ cuối stream (lưu ý consumer sẽ không nhận message cho tới khi có ai đó publish vào stream)
 * `offset=<offset-value>` để bắt đầu từ một offset cụ thể, ví dụ `offset=40000`
 * `timestamp=<unix-time>` để bắt đầu từ một thời điểm, ví dụ `timestamp=1619432061` ứng với `2021-04-26T10:14:21+00:00`

Giá trị mặc định là `next`.

Khi giao message từ stream, offset của message (tức vị trí của message trong stream) nằm trong header `x-stream-offset` của frame `MESSAGE`.

[Lọc stream](https://www.rabbitmq.com/blog/2023/10/16/stream-filtering) cũng được hỗ trợ. [Giao thức stream](../04-streams/04-01-stream.md) là cách nên ưu tiên khi làm việc với stream, nhưng phần lớn tính năng cũng có với các giao thức khác. Lọc stream không phải ngoại lệ; nó hoạt động với STOMP giống như với [AMQP](https://www.rabbitmq.com/blog/2023/10/24/stream-filtering-internals#bonus-stream-filtering-on-amqp):

* Khai báo: có thể tạo stream khi subscribe. Đặt header `x-queue-type` là `stream` và dùng header `x-stream-filter-size-bytes` để đặt kích thước bộ lọc (tùy chọn).
* Publish: dùng header `x-stream-filter-value` để đặt giá trị lọc cho message gửi đi.
* Tiêu thụ: dùng header `x-stream-filter` để đặt (các) giá trị lọc mong đợi (phân cách bằng dấu phẩy), và tùy chọn dùng header `x-stream-match-unfiltered` (`true` hoặc `false`) để nhận cả message không có giá trị lọc (mặc định là `false`). Ứng dụng cũng phải hiện thực việc lọc ở phía client, vì vẫn có thể nhận được message không thỏa tiêu chí lọc.

<a id="pear.hpos"></a>
### Header bị cấm trên `SEND` (Header prohibited on `SEND`)

Không được đặt header `message-id` trên frame `SEND`. Header này và giá trị của nó do server đặt trên frame `MESSAGE` gửi tới client.

<a id="pear.ap"></a>
### Thuộc tính của queue (Queue Properties)

Frame `SEND` còn cho phép các header ứng với *thuộc tính AMQP* có khi publish message. Các header này cũng được đặt trên frame `MESSAGE` gửi tới client.

Mọi thuộc tính AMQP 0-9-1 chưa bị phản đối (`content-type`, `content-encoding`, `headers`, `delivery-mode`, `priority`, `correlation-id`, `reply-to`, `expiration`, `message-id`, `timestamp`, `type`, `user-id` và `app-id`) đều được hỗ trợ. Các quy tắc đặc biệt sau được áp dụng:

* `amqp-message-id` trong STOMP được chuyển thành `message-id` trong AMQP, và ngược lại.
* Header `reply-to` khiến queue tạm được tạo (xem [Destination dạng queue tạm](#d.tqd) ở trên).
* Một số header STOMP có tiền tố x- được chuyển thành đối số tùy chọn của queue (xem bên dưới).

### Thuộc tính tùy chọn của queue (Optional Queue Properties)

Với RabbitMQ, frame `SEND` và `SUBSCRIBE` có thể chứa một tập header để cấu hình hành vi của queue, ví dụ dùng [TTL](../03-queues/03-03-ttl.md) hoặc các phần mở rộng tương tự.

Danh sách header được hỗ trợ là

 * [x-message-ttl](../03-queues/03-03-ttl.md#per-message-ttl-in-publishers)
 * [x-expires](../03-queues/03-03-ttl.md#queue-ttl)
 * [x-max-length](../03-queues/03-04-maxlength.md)
 * [x-max-length-bytes](../03-queues/03-04-maxlength.md)
 * [x-dead-letter-exchange](../03-queues/03-06-dlx.md)
 * [x-dead-letter-routing-key](../03-queues/03-06-dlx.md)
 * [x-max-priority](../03-queues/03-07-priority.md)

Ví dụ, nếu muốn dùng priority queue với STOMP, có thể SUBSCRIBE (hoặc SEND) với header sau:

```
SUBSCRIBE
destination:/queue/my-priority-queue
x-max-priority:5
```

### Queue là bất biến (Queue Immutability)

Khi queue đã được khai báo, không thể thay đổi thuộc tính của nó. Có thể sửa các đối số tùy chọn bằng [policy](../../how-to-manage-rabbitmq/04-policies-and-parameters/04-02-parameters.md). Nếu không, phải xóa queue rồi khai báo lại. Điều này đúng với client STOMP cũng như AMQP 0-9-1.

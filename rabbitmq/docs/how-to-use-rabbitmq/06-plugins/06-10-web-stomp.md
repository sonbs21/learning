# Web STOMP plugin của RabbitMQ (RabbitMQ Web STOMP Plugin)

> Nguồn: <https://www.rabbitmq.com/docs/web-stomp>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="overview"></a>
## Tổng quan (Overview)

Web STOMP plugin cho phép dùng [STOMP](./06-09-stomp.md) qua connection WebSocket.

Mục tiêu của plugin là cho phép nhắn tin bằng STOMP trong ứng dụng web.

Một plugin tương tự, [Web MQTT plugin](./06-12-web-mqtt.md), cho phép dùng [MQTT](./06-11-mqtt.md) qua WebSocket.

<a id="how-it-works"></a>
## Cách hoạt động (How It Works)

Web STOMP plugin của RabbitMQ là một "cầu nối" tối giản giữa phần hiện thực giao thức STOMP do [STOMP plugin của RabbitMQ](./06-09-stomp.md) cung cấp và các client WebSocket.

RabbitMQ Web STOMP tương thích hoàn toàn với plugin [RabbitMQ STOMP](./06-09-stomp.md).

<a id="enabling"></a>
## Bật plugin (Enabling the Plugin)

Plugin `rabbitmq_web_stomp` có sẵn trong RabbitMQ.

Để bật plugin, chạy [rabbitmq-plugins](https://www.rabbitmq.com/docs/man/rabbitmq-plugins.8):

```bash
rabbitmq-plugins enable rabbitmq_web_stomp
```

<a id="usage"></a>
## Cách dùng (Usage)

Để dùng STOMP trong trình duyệt web, cần một thư viện STOMP cho JavaScript. Đội ngũ RabbitMQ đã thử nghiệm với thư viện [stomp-websocket](https://github.com/jmesnil/stomp-websocket/) của [Jeff Mesnil](https://github.com/jmesnil) và [Jeff Lindsay](https://github.com/progrium). [Thư viện này](https://github.com/rabbitmq/rabbitmq-server/blob/main/deps/rabbitmq_web_stomp_examples/priv/stomp.js) có sẵn trong [các ví dụ RabbitMQ Web STOMP](https://github.com/rabbitmq/rabbitmq-server/tree/main/deps/rabbitmq_web_stomp_examples).

Endpoint WebSocket nằm ở đường dẫn `/ws`:

```
ws://127.0.0.1:15674/ws
```

Endpoint này chỉ hoạt động với client hỗ trợ WebSocket. Lưu ý rằng cần cấu hình thêm để nhận message nhị phân.

Để thiết lập connection từ trình duyệt bằng WebSocket, có thể dùng đoạn mã như sau:

```html
<!-- include the client library -->
<script src="stomp.js"></script>
```

```javascript
<script>
var ws = new WebSocket('ws://127.0.0.1:15674/ws');
var client = Stomp.over(ws);
// ...
```

Khi đã có đối tượng `client`, có thể dùng các API mà thư viện stomp.js cung cấp. Bước tiếp theo thường là thiết lập connection STOMP với broker:

```javascript
// ...
var on_connect = function() {
    console.log('connected');
};
var on_error =  function() {
    console.log('error');
};
client.connect('guest', 'guest', on_connect, on_error, '/');
// ...
```

<a id="examples"></a>
## Ví dụ Web STOMP (Web STOMP Examples)

Có vài ví dụ Web STOMP đơn giản trong plugin [RabbitMQ Web STOMP examples](https://github.com/rabbitmq/rabbitmq-server/tree/main/deps/rabbitmq_web_stomp_examples). Để chạy, làm theo hướng dẫn cài đặt của plugin đó rồi bật nó:

```bash
rabbitmq-plugins enable rabbitmq_web_stomp_examples
```

Các ví dụ có ở địa chỉ [http://127.0.0.1:15670/](http://127.0.0.1:15670/). Bạn sẽ thấy hai ví dụ:

 * "echo" - cho thấy cách dùng STOMP để phát message tới nhiều nơi một cách đơn giản
 * "bunny" - ví dụ về ứng dụng vẽ cộng tác đơn giản trên canvas

Bạn nên xem qua [mã nguồn](https://github.com/rabbitmq/rabbitmq-server/tree/main/deps/rabbitmq_web_stomp_examples/priv).

<a id="configuration"></a>
## Cấu hình (Configuration)

Khi không có cấu hình nào, Web STOMP plugin lắng nghe trên mọi giao diện mạng ở cổng 15674, với login/passcode mặc định là `guest`/`guest`. Lưu ý rằng theo mặc định user này [chỉ được kết nối từ localhost](../../how-to-manage-rabbitmq/03-authentication-and-authorization/03-00-access-control.md#loopback-users). Rất nên tạo user riêng cho hệ thống production.

Để đổi cổng của listener, sửa [file cấu hình nâng cao](../../how-to-manage-rabbitmq/02-configuration/02-00-configure.md#configuration-files) để có phần `tcp_config` với biến `port` cho ứng dụng `rabbitmq_web_stomp`.

Ví dụ, một file cấu hình đầy đủ đổi cổng của listener thành 12345 sẽ trông như sau:

```ini
web_stomp.tcp.port = 12345
```

> *Ghi chú của người dịch:* phần chữ nói tới file cấu hình nâng cao và phần `tcp_config`, nhưng ví dụ dùng định dạng `rabbitmq.conf` (khóa `web_stomp.tcp.*`).

Có thể dùng phần `tcp_config` để chỉ định bất kỳ tùy chọn TCP nào cần. Xem [hướng dẫn về mạng của RabbitMQ](../../how-to-manage-rabbitmq/06-networking/06-01-networking.md) và [tài liệu Ranch](https://ninenines.eu/docs/en/ranch/2.1/guide/) để biết các tham số được chấp nhận.

<a id="tls"></a>
### TLS (TLS (WSS))

Plugin hỗ trợ connection WebSocket có TLS (WSS). Xem [hướng dẫn TLS](../../how-to-manage-rabbitmq/06-networking/06-02-ssl.md) để biết thêm về hỗ trợ TLS trong RabbitMQ.

Các tham số cấu hình TLS nằm trong phần `web_stomp.ssl`:

```ini
web_stomp.ssl.port       = 15673
web_stomp.ssl.backlog    = 1024
web_stomp.ssl.cacertfile = /path/to/ca_certificate.pem
web_stomp.ssl.certfile   = /path/to/server_certificate.pem
web_stomp.ssl.keyfile    = /path/to/server_key.pem
web_stomp.ssl.password   = changeme
```

Cổng của listener TLS, file chứng chỉ server, khóa riêng và gói chứng chỉ CA là các tùy chọn bắt buộc. Mật khẩu cũng bắt buộc nếu khóa riêng có dùng mật khẩu. Danh sách mở rộng các thiết lập TLS phần lớn giống với [của server lõi](../../how-to-manage-rabbitmq/06-networking/06-02-ssl.md). Danh sách đầy đủ các tùy chọn plugin này chấp nhận có trong [tài liệu Ranch](https://ninenines.eu/docs/en/ranch/1.7/manual/ranch_ssl/).

<a id="tls-versions"></a>
#### Các phiên bản TLS và bộ mã hóa được bật (Enabled TLS Versions and Cipher Suites)

Có thể cấu hình RabbitMQ dùng những phiên bản TLS và bộ mã hóa (cipher suite) nào. Lưu ý rằng không phải hệ thống nào cũng có mọi bộ mã hóa.

Hướng dẫn TLS của RabbitMQ có [một phần về các phiên bản TLS](../../how-to-manage-rabbitmq/06-networking/06-02-ssl.md#tls-versions) và một phần khác [về các bộ mã hóa](../../how-to-manage-rabbitmq/06-networking/06-02-ssl.md#cipher-suites). Dưới đây là ví dụ theo [định dạng cấu hình nâng cao](../../how-to-manage-rabbitmq/02-configuration/02-00-configure.md#advanced-config-file), cấu hình các bộ mã hóa và một số [tùy chọn TLS](../../how-to-manage-rabbitmq/06-networking/06-02-ssl.md) khác cho plugin:

```ini
web_stomp.ssl.port       = 15673
web_stomp.ssl.backlog    = 1024
web_stomp.ssl.certfile   = /path/to/server_certificate.pem
web_stomp.ssl.keyfile    = /path/to/server_key.pem
web_stomp.ssl.cacertfile = /path/to/ca_certificate_bundle.pem
web_stomp.ssl.password   = changeme

web_stomp.ssl.honor_cipher_order   = true
web_stomp.ssl.honor_ecc_order      = true
web_stomp.ssl.client_renegotiation = false
web_stomp.ssl.secure_renegotiate   = true

web_stomp.ssl.versions.1 = tlsv1.2
web_stomp.ssl.versions.2 = tlsv1.1
web_stomp.ssl.ciphers.1 = ECDHE-ECDSA-AES256-GCM-SHA384
web_stomp.ssl.ciphers.2 = ECDHE-RSA-AES256-GCM-SHA384
web_stomp.ssl.ciphers.3 = ECDHE-ECDSA-AES256-SHA384
web_stomp.ssl.ciphers.4 = ECDHE-RSA-AES256-SHA384
web_stomp.ssl.ciphers.5 = ECDH-ECDSA-AES256-GCM-SHA384
web_stomp.ssl.ciphers.6 = ECDH-RSA-AES256-GCM-SHA384
web_stomp.ssl.ciphers.7 = ECDH-ECDSA-AES256-SHA384
web_stomp.ssl.ciphers.8 = ECDH-RSA-AES256-SHA384
web_stomp.ssl.ciphers.9 = DHE-RSA-AES256-GCM-SHA384
```

#### Xử lý sự cố TLS (Troubleshooting TLS (WSS))

Xem [RabbitMQ TLS](../../how-to-manage-rabbitmq/06-networking/06-02-ssl.md) và [Xử lý sự cố TLS](../../how-to-manage-rabbitmq/06-networking/06-04-troubleshooting-ssl.md) để biết thêm.

<a id="http-auth"></a>
### Xác thực HTTP Basic (Basic HTTP Authentication)

Tùy chọn `use_http_auth` mở rộng việc xác thực bằng cách cho phép client gửi login và passcode trong header ủy quyền HTTP (dùng HTTP Basic Auth). Nếu có, các thông tin đăng nhập này được dùng. Nếu không, thông tin đăng nhập STOMP mặc định được dùng. Thông tin đăng nhập trong frame CONNECT, nếu có, bị bỏ qua.

Đây là tính năng nâng cao, chỉ dùng được qua [file cấu hình nâng cao](../../how-to-manage-rabbitmq/02-configuration/02-00-configure.md#configuration-files) hoặc [định dạng cấu hình cổ điển](../../how-to-manage-rabbitmq/02-configuration/02-00-configure.md#erlang-term-config-file):

```erlang
[
  {rabbitmq_web_stomp,
      [{use_http_auth, true}]}
].
```

<a id="proxy-protocol"></a>
### Proxy protocol (Proxy Protocol)

Web STOMP plugin hỗ trợ [proxy protocol](http://www.haproxy.org/download/3.1/doc/proxy-protocol.txt). Tính năng này bị tắt mặc định. Để bật cho client:

```ini
web_stomp.proxy_protocol = true
```

Xem [hướng dẫn về mạng](../../how-to-manage-rabbitmq/06-networking/06-01-networking.md#proxy-protocol) để biết thêm về proxy protocol.

<a id="advanced-options"></a>
## Tùy chọn nâng cao (Advanced Options)

Bên dưới, Web STOMP plugin dùng Cowboy, một server HTTP và WebSocket. Cowboy có [một số tùy chọn](https://ninenines.eu/docs/en/cowboy/2.10/manual/cowboy_http/) để tùy chỉnh cách server xử lý connection WebSocket.

Một số thiết lập là thiết lập HTTP chung, số khác dành riêng cho WebSocket.

<a id="content-encoding"></a>
### Mã hóa nội dung (Content Encoding)

Theo mặc định, Web STOMP plugin chờ xử lý message mã hóa UTF-8. Nếu cần, có thể chuyển endpoint WebSocket của plugin sang chế độ nhị phân bằng tùy chọn `ws_frame`:

```ini
web_stomp.ws_frame = binary
```

<a id="http-options"></a>
### Tùy chọn HTTP (HTTP Options)

Có thể chỉ định các thiết lập chung của HTTP server bằng các khóa `web_stomp.cowboy_opts.*`, ví dụ:

```ini
# connection inactivity timeout
web_stomp.cowboy_opts.idle_timeout = 60000
# max number of pending requests allowed on a connection
web_stomp.cowboy_opts.max_keepalive = 200
# max number of headers in a request
web_stomp.cowboy_opts.max_headers   = 100
# max number of empty lines before request body
web_stomp.cowboy_opts.max_empty_lines = 5
# max request line length allowed in requests
web_stomp.cowboy_opts.max_request_line_length
```

<a id="websocket-options"></a>
### Tùy chọn WebSocket (WebSocket Options)

```ini
# WebSocket traffic compression is enabled by default
web_stomp.ws_opts.compress = true

# WebSocket connection inactivity timeout
web_stomp.ws_opts.idle_timeout = 60000

web_stomp.ws_opts.max_frame_size = 50000
```

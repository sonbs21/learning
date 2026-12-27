# Web MQTT plugin của RabbitMQ (RabbitMQ Web MQTT Plugin)

> Nguồn: <https://www.rabbitmq.com/docs/web-mqtt>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="overview"></a>
## Tổng quan (Overview)

Web MQTT plugin cho phép dùng [MQTT](./06-11-mqtt.md) qua connection WebSocket.

Mục tiêu của plugin là cho phép nhắn tin bằng MQTT trong ứng dụng web.

Một plugin tương tự, [Web STOMP plugin](./06-10-web-stomp.md), cho phép dùng [STOMP](./06-09-stomp.md) qua WebSocket.

<a id="how-it-works"></a>
## Cách hoạt động (How It Works)

Web MQTT plugin của RabbitMQ khá đơn giản. Nó lấy giao thức MQTT, do [MQTT plugin của RabbitMQ](./06-11-mqtt.md) cung cấp, và đưa ra ngoài qua WebSocket.

<a id="enabling"></a>
## Cài đặt và bật plugin (Installation and Enabling the Plugin)

Plugin `rabbitmq_web_mqtt` có sẵn trong RabbitMQ.

Để bật plugin, chạy [rabbitmq-plugins](https://www.rabbitmq.com/docs/man/rabbitmq-plugins.8):

```bash
rabbitmq-plugins enable rabbitmq_web_mqtt
```

<a id="usage"></a>
## Cách dùng (Usage)

Để dùng MQTT trong trình duyệt web, cần một thư viện MQTT cho JavaScript. Đội ngũ RabbitMQ đã thử nghiệm với [Paho JavaScript client](https://eclipse.org/paho/clients/js/). Nó có sẵn trong [plugin ví dụ RabbitMQ Web MQTT](https://github.com/rabbitmq/rabbitmq-server/tree/main/deps/rabbitmq_web_mqtt_examples).

Theo mặc định, Web MQTT plugin mở endpoint WebSocket ở cổng 15675. Endpoint WebSocket nằm ở đường dẫn `/ws`:

```
ws://127.0.0.1:15675/ws
```

Để thiết lập connection từ trình duyệt bằng WebSocket, có thể dùng đoạn mã như sau:

```html
<!-- include the client library -->
<script src="mqttws31.js"></script>
```

```javascript
<script>
var wsbroker = location.hostname;  // mqtt websocket enabled broker
var wsport = 15675; // port for above
var client = new Paho.MQTT.Client(wsbroker, wsport, "/ws",
    "myclientid_" + parseInt(Math.random() * 100, 10));
client.onConnectionLost = function (responseObject) {
    debug("CONNECTION LOST - " + responseObject.errorMessage);
};
client.onMessageArrived = function (message) {
    debug("RECEIVE ON " + message.destinationName + " PAYLOAD " + message.payloadString);
    print_first(message.payloadString);
};
// ...
```

Khi đã có đối tượng `client`, có thể dùng các API mà [thư viện Paho JavaScript](https://eclipse.org/paho/clients/js/) cung cấp. Bước tiếp theo thường là thiết lập connection MQTT với broker:

```javascript
// ...

var options = {
    timeout: 3,
    keepAliveInterval: 30,
    onSuccess: function () {
        debug("CONNECTION SUCCESS");
        client.subscribe('/topic/test', {qos: 1});
    },
    onFailure: function (message) {
        debug("CONNECTION FAILURE - " + message.errorMessage);
    }
};
if (location.protocol == "https:") {
    options.useSSL = true;
}
debug("CONNECT TO " + wsbroker + ":" + wsport);
client.connect(options);
// ...
```

<a id="examples"></a>
## Ví dụ Web MQTT (Web MQTT Examples)

Có vài ví dụ Web MQTT đơn giản trong plugin [RabbitMQ Web MQTT examples](https://github.com/rabbitmq/rabbitmq-web-mqtt-examples). Để chạy, làm theo hướng dẫn cài đặt của plugin đó rồi bật nó:

```bash
rabbitmq-plugins enable rabbitmq_web_mqtt_examples
```

Các ví dụ có ở địa chỉ [http://127.0.0.1:15670/](http://127.0.0.1:15670/). Bạn sẽ thấy hai ví dụ:

 * "echo" - cho thấy cách dùng MQTT để phát message tới nhiều nơi một cách đơn giản
 * "bunny" - ví dụ về ứng dụng vẽ cộng tác đơn giản trên canvas

Bạn nên xem qua [mã nguồn](https://github.com/rabbitmq/rabbitmq-web-mqtt-examples/tree/master/priv).

<a id="configuration"></a>
## Cấu hình (Configuration)

Khi không có cấu hình nào, Web MQTT plugin lắng nghe trên mọi giao diện mạng ở cổng 15675, với tên đăng nhập và mật khẩu mặc định là `guest`/`guest`. Lưu ý rằng theo mặc định user này [chỉ được kết nối từ localhost](../../how-to-manage-rabbitmq/03-authentication-and-authorization/03-00-access-control.md). Rất nên tạo user riêng cho hệ thống production.

Để đổi cổng của listener, sửa [file cấu hình](../../how-to-manage-rabbitmq/02-configuration/02-00-configure.md#configuration-files) để có biến `port` cho ứng dụng `rabbitmq_web_mqtt`.

Ví dụ, một file cấu hình đầy đủ đổi cổng của listener thành `9001` sẽ trông như sau:

```ini
web_mqtt.tcp.port = 9001
```

Xem [hướng dẫn về mạng của RabbitMQ](../../how-to-manage-rabbitmq/06-networking/06-01-networking.md) để biết thêm.

<a id="tls"></a>
### TLS (TLS (WSS))

Plugin hỗ trợ connection WebSocket có TLS (WSS). Xem [hướng dẫn TLS](../../how-to-manage-rabbitmq/06-networking/06-02-ssl.md) để biết thêm về hỗ trợ TLS trong RabbitMQ.

Các tham số cấu hình TLS nằm trong phần `web_mqtt.ssl`:

```ini
web_mqtt.ssl.port       = 15676
web_mqtt.ssl.backlog    = 1024
web_mqtt.ssl.cacertfile = /path/to/ca_certificate.pem
web_mqtt.ssl.certfile   = /path/to/server_certificate.pem
web_mqtt.ssl.keyfile    = /path/to/server_key.pem
# needed when private key has a passphrase
# web_mqtt.ssl.password   = changeme
```

Cổng của listener TLS, file chứng chỉ server, khóa riêng và gói chứng chỉ CA là các tùy chọn bắt buộc. Mật khẩu cũng bắt buộc nếu khóa riêng có dùng mật khẩu. Danh sách mở rộng các thiết lập TLS phần lớn giống với [của server lõi](../../how-to-manage-rabbitmq/06-networking/06-02-ssl.md). Danh sách đầy đủ các tùy chọn plugin này chấp nhận có trong [tài liệu Ranch](https://ninenines.eu/docs/en/ranch/1.7/manual/ranch_ssl/).

Còn có hướng dẫn riêng về [xử lý sự cố TLS](../../how-to-manage-rabbitmq/06-networking/06-04-troubleshooting-ssl.md).

<a id="tls-versions"></a>
#### Các phiên bản TLS và bộ mã hóa được bật (Enabled TLS Versions and Cipher Suites)

Có thể cấu hình RabbitMQ dùng những phiên bản TLS và bộ mã hóa (cipher suite) nào. Lưu ý rằng không phải hệ thống nào cũng có mọi bộ mã hóa.

Hướng dẫn TLS của RabbitMQ có [một phần về các phiên bản TLS](../../how-to-manage-rabbitmq/06-networking/06-02-ssl.md#tls-versions) và một phần khác [về các bộ mã hóa](../../how-to-manage-rabbitmq/06-networking/06-02-ssl.md#cipher-suites). Dưới đây là ví dụ theo [định dạng cấu hình nâng cao](../../how-to-manage-rabbitmq/02-configuration/02-00-configure.md#advanced-config-file), cấu hình các bộ mã hóa và một số [tùy chọn TLS](../../how-to-manage-rabbitmq/06-networking/06-02-ssl.md) khác cho plugin:

```ini
web_mqtt.ssl.port       = 15676
web_mqtt.ssl.backlog    = 1024
web_mqtt.ssl.certfile   = /path/to/server_certificate.pem
web_mqtt.ssl.keyfile    = /path/to/server_key.pem
web_mqtt.ssl.cacertfile = /path/to/ca_certificate_bundle.pem
web_mqtt.ssl.password   = changeme

web_mqtt.ssl.honor_cipher_order   = true
web_mqtt.ssl.honor_ecc_order      = true
web_mqtt.ssl.client_renegotiation = false
web_mqtt.ssl.secure_renegotiate   = true

web_mqtt.ssl.versions.1 = tlsv1.2
web_mqtt.ssl.versions.2 = tlsv1.1
web_mqtt.ssl.ciphers.1 = ECDHE-ECDSA-AES256-GCM-SHA384
web_mqtt.ssl.ciphers.2 = ECDHE-RSA-AES256-GCM-SHA384
web_mqtt.ssl.ciphers.3 = ECDHE-ECDSA-AES256-SHA384
web_mqtt.ssl.ciphers.4 = ECDHE-RSA-AES256-SHA384
web_mqtt.ssl.ciphers.5 = ECDH-ECDSA-AES256-GCM-SHA384
web_mqtt.ssl.ciphers.6 = ECDH-RSA-AES256-GCM-SHA384
web_mqtt.ssl.ciphers.7 = ECDH-ECDSA-AES256-SHA384
web_mqtt.ssl.ciphers.8 = ECDH-RSA-AES256-SHA384
web_mqtt.ssl.ciphers.9 = DHE-RSA-AES256-GCM-SHA384
```

#### Xử lý sự cố TLS (Troubleshooting TLS (WSS))

Xem [RabbitMQ TLS](../../how-to-manage-rabbitmq/06-networking/06-02-ssl.md) và [Xử lý sự cố TLS](../../how-to-manage-rabbitmq/06-networking/06-04-troubleshooting-ssl.md) để biết thêm.

<a id="proxy-protocol"></a>
## Proxy protocol (Proxy Protocol)

Web MQTT plugin hỗ trợ [proxy protocol](http://www.haproxy.org/download/3.1/doc/proxy-protocol.txt). Tính năng này bị tắt mặc định. Để bật cho client MQTT:

```ini
web_mqtt.proxy_protocol = true
```

Xem [hướng dẫn về mạng](../../how-to-manage-rabbitmq/06-networking/06-01-networking.md#proxy-protocol) để biết thêm về proxy protocol.

<a id="advanced-options"></a>
## Tùy chọn nâng cao (Advanced Options)

Bên dưới, Web MQTT plugin dùng Cowboy, một server HTTP và WebSocket. Cowboy có [một số tùy chọn](https://ninenines.eu/docs/en/cowboy/2.10/manual/cowboy_http/) để tùy chỉnh cách server xử lý connection WebSocket.

Một số thiết lập là thiết lập HTTP chung, số khác dành riêng cho WebSocket.

<a id="http-options"></a>
### Tùy chọn HTTP (HTTP Options)

Có thể chỉ định các thiết lập chung của HTTP server bằng các khóa `web_mqtt.cowboy_opts.*`, ví dụ:

```ini
# connection inactivity timeout
web_mqtt.cowboy_opts.idle_timeout = 60000
# max number of pending requests allowed on a connection
web_mqtt.cowboy_opts.max_keepalive = 200
# max number of headers in a request
web_mqtt.cowboy_opts.max_headers   = 100
# max number of empty lines before request body
web_mqtt.cowboy_opts.max_empty_lines = 5
# max request line length allowed in requests
web_mqtt.cowboy_opts.max_request_line_length
```

<a id="websocket-options"></a>
### Tùy chọn WebSocket (WebSocket Options)

```ini
# WebSocket traffic compression is enabled by default
web_mqtt.ws_opts.compress = true

# WebSocket connection inactivity timeout
web_mqtt.ws_opts.idle_timeout = 60000

web_mqtt.ws_opts.max_frame_size = 50000
```

# Xử lý sự cố connection dùng TLS (Troubleshooting TLS-enabled Connections)

> Nguồn: <https://www.rabbitmq.com/docs/troubleshooting-ssl>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="overview"></a>
## Tổng quan (Overview)

Hướng dẫn này trình bày một phương pháp và một số công cụ giúp chẩn đoán vấn đề kết nối TLS và lỗi TLS (TLS alert). Nó đi kèm hướng dẫn chính về [TLS trong RabbitMQ](./06-02-ssl.md). Chiến lược là kiểm thử các thành phần cần thiết với một bản cài đặt TLS khác, theo phép loại trừ, để xác định phía có vấn đề (client hay server).

Lưu ý quá trình này không bảo đảm xác định được vấn đề nếu nguyên nhân là tương tác giữa hai thành phần cụ thể.

Các bước khuyến nghị trong hướng dẫn này:

 * Kiểm tra [cấu hình có hiệu lực](#verify-config)
 * Kiểm tra node có [lắng nghe connection TLS](#verify-listeners) không
 * Kiểm tra [quyền của file](#verify-file-permissions)
 * Kiểm tra [định dạng file](#verify-file-format) của chứng chỉ và khóa riêng
 * Kiểm tra [hỗ trợ TLS trong Erlang/OTP](#verify-tls-support-in-erlang)
 * Kiểm tra các cặp chứng chỉ/khóa và kiểm thử với client hoặc server TLS khác [bằng công cụ dòng lệnh OpenSSL](#openssl-tools)
 * Kiểm tra các [cipher suite](#verify-cipher-suites) có sẵn và đã cấu hình cùng các tùy chọn key usage của chứng chỉ
 * Kiểm tra connection của client [với một proxy kết thúc TLS](#stunnel)
 * Và cuối cùng, kiểm thử lại connection client thật với server thật

Khi kiểm thử với node RabbitMQ và/hoặc client RabbitMQ thật, điều quan trọng là xem [log](../02-configuration/02-02-logging.md) ở cả server và client.

<a id="verify-config"></a>
## Kiểm tra cấu hình có hiệu lực của node (Check Effective Node Configuration)

Thiết lập TLS cho node RabbitMQ đòi hỏi sửa cấu hình. Trước khi thực hiện bất kỳ bước xử lý sự cố TLS nào khác, điều quan trọng là kiểm tra vị trí file cấu hình và cấu hình có hiệu lực (node đã nạp nó thành công chưa). Xem chi tiết ở [Hướng dẫn cấu hình](../02-configuration/02-00-configure.md).

<a id="verify-listeners"></a>
## Kiểm tra các listener (cổng) TLS (Check TLS Listeners (Ports))

Bước này kiểm tra broker có lắng nghe trên [cổng mong đợi](./06-01-networking.md) không, như 5671 cho AMQP 0-9-1 và 1.0, 8883 cho MQTT, v.v.

Để xác nhận TLS đã được bật trên node, dùng [`rabbitmq-diagnostics listeners`](https://www.rabbitmq.com/docs/man/rabbitmq-diagnostics.8) hoặc mục `listeners` trong [`rabbitmq-diagnostics status`](https://www.rabbitmq.com/docs/man/rabbitmq-diagnostics.8).

Mục listeners trông như sau:

```ini
Interface: [::], port: 25672, protocol: clustering, purpose: inter-node and CLI tool communication
Interface: [::], port: 5672, protocol: amqp, purpose: AMQP 0-9-1 and AMQP 1.0
Interface: [::], port: 5671, protocol: amqp/ssl, purpose: AMQP 0-9-1 and AMQP 1.0 over TLS
Interface: [::], port: 15672, protocol: http, purpose: HTTP API
Interface: [::], port: 15671, protocol: https, purpose: HTTP API over TLS (HTTPS)
Interface: [::], port: 1883, protocol: mqtt, purpose: MQTT
```

Trong ví dụ trên, node có 6 listener TCP. Hai trong số đó nhận connection có TLS:

 * Giao tiếp giữa các node và với công cụ CLI trên cổng `25672`
 * Listener AMQP 0-9-1 (và 1.0, nếu bật) cho connection không dùng TLS trên cổng `5672`
 * Listener AMQP 0-9-1 (và 1.0, nếu bật) cho connection có TLS trên cổng `5671`
 * Các listener [HTTP API](../../how-to-use-rabbitmq/06-plugins/06-01-management.md) trên cổng 15672 (HTTP) và 15671 (HTTPS)
 * Listener [MQTT](../../how-to-use-rabbitmq/06-plugins/06-11-mqtt.md) cho connection không dùng TLS, cổng 1883

Nếu không thực hiện được các bước trên, có thể xem [file log](../02-configuration/02-02-logging.md) của node. Nó phải có một mục cho biết listener TLS đã được bật, trông như sau:

```
2018-09-02 14:24:58.611 [info] <0.664.0> started TCP listener on [::]:5672
2018-09-02 14:24:58.614 [info] <0.680.0> started SSL listener on [::]:5671
```

Nếu node được cấu hình dùng TLS nhưng không có thông báo log tương tự ở trên, có thể file cấu hình đã được đặt sai vị trí và không được broker đọc, hoặc node chưa được khởi động lại sau khi đổi file cấu hình. Xem chi tiết về kiểm tra file cấu hình ở [trang cấu hình](../02-configuration/02-00-configure.md).

Có thể dùng các công cụ như `lsof` và `netstat` để kiểm tra node lắng nghe trên cổng nào, như trình bày ở hướng dẫn [Xử lý sự cố mạng](./06-03-troubleshooting-networking.md).

<a id="verify-file-permissions"></a>
## Kiểm tra quyền của file chứng chỉ, khóa riêng và CA bundle (Check Certificate, Private Key and CA Bundle File Permissions)

RabbitMQ phải đọc được CA certificate bundle, chứng chỉ server và khóa riêng đã cấu hình. Các file phải tồn tại và có quyền phù hợp. Quyền sai (vd. file thuộc sở hữu của `root` hoặc một tài khoản superuser khác đã cài chúng) là vấn đề rất phổ biến khi thiết lập TLS.

Trên Linux, BSD và MacOS, quyền của thư mục cũng có thể ảnh hưởng tới khả năng đọc file của node.

Khi file chứng chỉ hoặc khóa riêng không đọc được hoặc không tồn tại, node sẽ không nhận được connection có TLS, hoặc connection TLS sẽ cứ treo (hành vi khác nhau giữa các phiên bản Erlang/OTP).

Khi dùng [định dạng cấu hình kiểu mới](../02-configuration/02-00-configure.md#config-file-formats) để cấu hình đường dẫn chứng chỉ và khóa riêng, node kiểm tra các file có tồn tại không lúc khởi động và từ chối khởi động nếu không.

<a id="verify-file-format"></a>
## Kiểm tra định dạng file chứng chỉ, khóa riêng và CA bundle (Check Certificate, Private Key and CA Bundle File Format)

Node RabbitMQ yêu cầu mọi file chứng chỉ, khóa riêng và CA certificate bundle ở [định dạng PEM](https://en.wikipedia.org/wiki/Privacy-Enhanced_Mail). Các định dạng khác không được chấp nhận.

File ở định dạng khác có thể [chuyển sang PEM](https://aboutssl.org/convert-certificate-to-pem-crt-to-pem-crt-to-pem-der-to-pem/) bằng công cụ CLI của OpenSSL.

<a id="verify-tls-support-in-erlang"></a>
## Kiểm tra hỗ trợ TLS trong Erlang (Check TLS Support in Erlang)

Một yêu cầu chính khác để thiết lập connection TLS tới broker là broker có hỗ trợ TLS. Xác nhận Erlang VM có hỗ trợ TLS bằng cách chạy

```bash
rabbitmq-diagnostics --silent tls_versions
```

Hoặc trên Windows

```bash
rabbitmq-diagnostics.bat --silent tls_versions
```

Kết quả trông như sau:

```ini
tlsv1.2
tlsv1.1
tlsv1
sslv3
```

Với các phiên bản không có `rabbitmq-diagnostics tls_versions`, dùng

```bash
rabbitmqctl eval 'ssl:versions().'
```

Hoặc trên Windows

```PowerShell
rabbitmqctl.bat eval 'ssl:versions().'
```

Kết quả trong trường hợp này trông như sau:

```erlang
[{ssl_app,"9.1"},
 {supported,['tlsv1.2','tlsv1.1',tlsv1]},
 {supported_dtls,['dtlsv1.2',dtlsv1]},
 {available,['tlsv1.2','tlsv1.1',tlsv1,sslv3]},
 {available_dtls,['dtlsv1.2',dtlsv1]}]
```

Nếu lệnh báo lỗi, hãy xác nhận bản cài Erlang/OTP [có hỗ trợ TLS](./06-02-ssl.md#erlang-otp-requirements).

Cũng có thể liệt kê các cipher suite có sẵn trên node:

```bash
rabbitmq-diagnostics cipher_suites --format openssl --silent
```

Hoặc trên Windows:

```PowerShell
rabbitmq-diagnostics.bat cipher_suites --format openssl --silent
```

Cũng có thể xem Erlang runtime cục bộ hỗ trợ các phiên bản TLS nào. Để làm vậy, chạy `erl` (hoặc `werl.exe` trên Windows) trên dòng lệnh để mở Erlang shell rồi nhập

```erlang
%% the trailing dot is significant!
ssl:versions().
```

Lưu ý lệnh này báo các phiên bản được hỗ trợ trên node cục bộ (với runtime tìm thấy trong `PATH`), có thể khác với runtime mà node RabbitMQ đang xem xét dùng.

<a id="openssl-tools"></a>
## Dùng công cụ OpenSSL để kiểm thử connection TLS (Use OpenSSL Tools to Test TLS Connections)

[s_client](http://www.openssl.org/docs/apps/s_client.html) và [s_server](http://www.openssl.org/docs/apps/s_server.html) của OpenSSL là các công cụ dòng lệnh thường dùng để kiểm thử connection TLS và các cặp chứng chỉ/khóa. Chúng giúp khoanh vùng vấn đề bằng cách kiểm thử với các bản cài đặt client và server TLS khác. Ví dụ, nếu một client TLS hoạt động tốt với `s_server` nhưng không với node RabbitMQ, nguyên nhân gốc nhiều khả năng ở phía server. Tương tự, nếu client `s_client` kết nối được tới node RabbitMQ nhưng một client khác thì không, nên xem kỹ thiết lập của client đó trước.

Ví dụ dưới đây nhằm xác nhận các chứng chỉ và khóa dùng được để thiết lập connection TLS, bằng cách kết nối một client `s_client` tới một server `s_server` trong hai shell riêng (cửa sổ terminal).

Ví dụ giả định bạn có các [file chứng chỉ và khóa](./06-02-ssl.md#certificates-and-keys) sau (đây là tên file mà [tls-gen](https://github.com/rabbitmq/tls-gen) dùng):

| Mục | Vị trí |
|---|---|
| Chứng chỉ CA (khóa công khai) | `ca_certificate.pem` |
| Chứng chỉ server (khóa công khai) | `server_certificate.pem` |
| Khóa riêng của server | `server_key.pem` |
| Chứng chỉ client (khóa công khai) | `client_certificate.pem` |
| Khóa riêng của client | `client_key.pem` |

Trong một cửa sổ hoặc tab terminal, chạy lệnh sau:

```bash
openssl s_server -accept 8443 \
  -cert server_certificate.pem -key server_key.pem -CAfile ca_certificate.pem
```

Lệnh này khởi động một `s_server` của OpenSSL dùng CA certificate bundle, chứng chỉ server và khóa riêng đã cho. Nó được dùng để kiểm tra nhanh các chứng chỉ bằng connection TLS thử tới server ví dụ này.

Trong một cửa sổ terminal khác, chạy lệnh sau, thay `CN_NAME` bằng hostname mong đợi hoặc tên `CN` trong chứng chỉ:

```bash
openssl s_client -connect localhost:8443 \
  -cert client_certificate.pem -key client_key.pem -CAfile ca_certificate.pem \
  -verify 8 -verify_hostname CN_NAME
```

Lệnh này mở một connection TLS mới tới server TLS ví dụ đã khởi động ở trên. Có thể bỏ đối số `-verify_hostname` nhưng khi đó OpenSSL không thực hiện việc kiểm tra này nữa.

Nếu các chứng chỉ và khóa được tạo đúng, kết quả về connection TLS sẽ xuất hiện ở cả hai tab. Giờ đã có connection giữa client ví dụ và server ví dụ, tương tự `telnet`.

Nếu thiết lập được [chuỗi tin cậy](./06-02-ssl.md#peer-verification), terminal thứ hai hiển thị xác nhận kiểm tra với mã `0`:

```ini
Verify return code: 0 (ok)
```

Giống như với các công cụ dòng lệnh, mã khác 0 cho biết có lỗi nào đó.

Nếu có lỗi, hãy xác nhận các chứng chỉ và khóa được tạo đúng và dùng cặp chứng chỉ/khóa riêng khớp nhau. Ngoài ra, chứng chỉ có thể bị [giới hạn tình huống sử dụng](https://tools.ietf.org/html/rfc5280#section-4.2.1.3) lúc tạo. Nghĩa là chứng chỉ dành cho client tự xác thực sẽ bị từ chối bởi server, như node RabbitMQ.

Với môi trường phù hợp dùng chứng chỉ tự ký, nên dùng [tls-gen](https://github.com/rabbitmq/tls-gen) để tạo.

<a id="verify-cipher-suites"></a>
## Kiểm tra các cipher suite có sẵn (Validate Available Cipher Suites)

Node và client RabbitMQ có thể bị giới hạn những [cipher suite](./06-02-ssl.md#cipher-suites) được phép dùng khi bắt tay TLS. Điều quan trọng là bảo đảm hai phía có cipher suite chung, nếu không việc bắt tay sẽ thất bại.

Các thuộc tính key usage của chứng chỉ cũng có thể giới hạn các cipher suite dùng được.

Xem [Cấu hình cipher suite](./06-02-ssl.md#cipher-suites) và [Public Key Usage Extensions](./06-02-ssl.md#key-usage) trong hướng dẫn TLS chính để biết thêm.

```bash
openssl ciphers -v
```

hiển thị mọi cipher suite mà bản OpenSSL cục bộ hỗ trợ.

<a id="sclient-connection"></a>
## Thử kết nối TLS tới node RabbitMQ (Attempt TLS Connection to a RabbitMQ Node)

Khi node RabbitMQ đã được cấu hình lắng nghe trên cổng TLS, có thể dùng `s_client` của OpenSSL để kiểm thử việc thiết lập connection TLS, lần này với node. Kiểm tra này cho biết broker có khả năng được cấu hình đúng hay không, mà không cần cấu hình client RabbitMQ. Công cụ này cũng hữu ích để so sánh hành vi của các client khác nhau. Ví dụ giả định có node chạy trên `localhost`, ở [cổng TLS mặc định cho AMQP 0-9-1 và AMQP 1.0](./06-01-networking.md#ports), 5671:

```bash
openssl s_client -connect localhost:5671 -cert client_certificate.pem -key client_key.pem -CAfile ca_certificate.pem
```

Kết quả phải trông tương tự trường hợp dùng cổng 8443. File log của node phải [có một mục mới khi connection được thiết lập](../02-configuration/02-02-logging.md#logged-events):

```ini
2018-09-27 15:46:20 [info] <0.1082.0> accepting AMQP connection <0.1082.0> (127.0.0.1:50915 -> 127.0.0.1:5671)
2018-09-27 15:46:20 [info] <0.1082.0> connection <0.1082.0> (127.0.0.1:50915 -> 127.0.0.1:5671): user 'user' authenticated and granted access to vhost 'virtual_host'
```

Node chờ client thực hiện bắt tay giao thức (AMQP 0-9-1, AMQP 1.0, v.v.). Nếu việc đó không diễn ra trong một khoảng thời gian ngắn (mặc định 10 giây với phần lớn giao thức), node sẽ đóng connection.

<a id="stunnel"></a>
## Kiểm tra connection của client bằng stunnel (Validate Client Connections with Stunnel)

[stunnel](http://www.stunnel.org/) là công cụ dùng được để kiểm tra các client bật TLS. Trong cấu hình này, client mở connection bảo mật tới stunnel, và stunnel chuyển dữ liệu đã giải mã tới một cổng "thông thường" của broker (chẳng hạn 5672 cho AMQP 0-9-1 và AMQP 1.0). Điều này giúp tin rằng cấu hình TLS của client là đúng, độc lập với cấu hình TLS của broker.

`stunnel` là một proxy chuyên dụng. Trong ví dụ này nó chạy ở chế độ daemon trên cùng host với broker. Phần dưới đây giả định stunnel chỉ được dùng tạm thời. Cũng có thể dùng stunnel để kết thúc TLS nhưng điều đó nằm ngoài phạm vi hướng dẫn này.

Trong ví dụ này `stunnel` kết nối tới cổng không mã hóa của broker (5672) và nhận connection TLS từ các client hỗ trợ TLS trên cổng 5679.

Tham số được truyền qua file cấu hình tên `stunnel.conf`. Nội dung của nó như sau:

```ini
foreground = yes

[rabbit-amqp]
connect = localhost:5672
accept = 5679
cert = client/key-cert.pem
debug = 7
```

Khởi động `stunnel` như sau:

```bash
cat client_key.pem client_certificate.pem > client/key-cert.pem
stunnel stunnel.conf
```

`stunnel` cần một chứng chỉ và khóa riêng tương ứng. Phải nối file chứng chỉ và file khóa riêng như trên bằng lệnh `cat`. `stunnel` yêu cầu khóa không được bảo vệ bằng mật khẩu. Các client hỗ trợ TLS giờ có thể kết nối tới cổng 5679 và mọi lỗi TLS sẽ xuất hiện trên console nơi `stunnel` được khởi động.

<a id="client-connection"></a>
## Kiểm tra connection của client RabbitMQ tới node RabbitMQ (Validate RabbitMQ Client Connection to RabbitMQ Node)

Giả sử không bước nào ở trên gây lỗi, bạn có thể tự tin kết nối client bật TLS đã kiểm thử tới cổng có TLS của broker, nhớ dừng mọi instance `s_server` của OpenSSL hoặc `stunnel` đang chạy trước.

<a id="verify-verification-depth"></a>
## Chuỗi chứng chỉ và độ sâu kiểm tra (Certificate Chains and Verification Depth)

Khi dùng chứng chỉ client [ký bởi một CA trung gian](./06-02-ssl.md#peer-verification), có thể cần cấu hình server RabbitMQ dùng [độ sâu kiểm tra](./06-02-ssl.md#peer-verification-depth) cao hơn.

Độ sâu kiểm tra không đủ sẽ khiến việc kiểm tra peer của TLS thất bại.

<a id="logs"></a>
## Hiểu các lỗi connection TLS trong log (Understanding TLS Connection Log Errors)

Trong nhiều bước ở trên, broker sẽ ghi các mục log mới. Các mục này cùng kết quả chẩn đoán của lệnh trên console giúp xác định nguyên nhân lỗi liên quan tới TLS. Sau đây là danh sách các mục lỗi thường gặp nhất:

| Lỗi trong log | Giải thích |
|---|---|
| Mục chứa `{undef, [{crypto,hash,...` | Module `crypto` bị thiếu trong bản cài Erlang/OTP đang dùng hoặc đã lỗi thời. Trên Debian, Ubuntu và các bản phân phối dựa trên Debian khác, điều này thường có nghĩa là gói [erlang-ssl](http://packages.ubuntu.com/search?keywords=erlang-ssl) chưa được cài. |
| Mục chứa `{ssl_upgrade_error, ekeyfile}` hoặc `{ssl_upgrade_error, ecertfile}` | Nghĩa là file khóa hoặc file chứng chỉ của broker không hợp lệ. Xác nhận file khóa khớp với chứng chỉ và cả hai ở định dạng PEM. PEM là định dạng mã hóa in được, có các dấu phân cách dễ nhận ra. Chứng chỉ bắt đầu và kết thúc lần lượt bằng `-----BEGIN CERTIFICATE-----` và `-----END CERTIFICATE-----`. File khóa tương tự bắt đầu và kết thúc lần lượt bằng `-----BEGIN RSA PRIVATE KEY-----` và `-----END RSA PRIVATE KEY-----`. |
| Mục chứa `{ssl_upgrade_failure, ... certify ...}` | Lỗi này liên quan tới việc kiểm tra client. Client đưa ra chứng chỉ không hợp lệ hoặc không có chứng chỉ. Nếu ssl_options có tùy chọn `verify` đặt là `verify_peer` thì thử tạm dùng giá trị `verify_none`. Bảo đảm chứng chỉ client được tạo đúng và client đưa ra đúng chứng chỉ. |
| Mục chứa `{ssl_upgrade_error, ...}` | Đây là lỗi chung có thể có nhiều nguyên nhân. Bảo đảm bạn đang dùng phiên bản Erlang được khuyến nghị. |
| Mục chứa `{tls_alert,"bad record mac"}` | Server đã thử kiểm tra tính toàn vẹn của một phần dữ liệu nhận được và kiểm tra thất bại. Nguyên nhân có thể là thiết bị mạng có vấn đề, client vô tình dùng chung socket (vd. do dùng `fork(2)`) hoặc lỗi trong bản cài đặt TLS của client. |

# Ghi log (Logging)

> Nguồn: <https://www.rabbitmq.com/docs/logging>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="overview"></a>
## Tổng quan (Overview)

File log là một khía cạnh rất quan trọng của khả năng quan sát hệ thống, cũng như [giám sát](../../how-to-monitor-rabbitmq/monitoring.md).

RabbitMQ bắt đầu ghi log từ rất sớm khi node khởi động. Nhiều thông tin quan trọng về trạng thái và cấu hình của node được ghi log trong hoặc sau khi node khởi động.

Nhà phát triển và người vận hành nên xem log khi xử lý sự cố hoặc đánh giá trạng thái hệ thống.

RabbitMQ hỗ trợ một số tính năng về ghi log.

Hướng dẫn này trình bày các chủ đề như:

 * Những gì node RabbitMQ [sẽ và sẽ không ghi log](#scope)
 * Các [đầu ra log](#log-outputs) được hỗ trợ: [file](#logging-to-a-file) và [luồng chuẩn (console)](#logging-to-console)
 * [Vị trí file log](#log-file-location)
 * Các [mức log](#log-levels) được hỗ trợ
 * Cách [bật log debug](#debug-logging)
 * Cách [theo dõi log của node đang chạy](#log-tail) mà không cần truy cập file log
 * Theo dõi [sự kiện nội bộ](#internal-events)
 * Các [sự kiện vòng đời connection](#logged-events) được ghi log
 * [Ghi log dạng JSON](#json)
 * [Nhóm log](#log-message-categories)
 * [Định dạng log nâng cao](#advanced-formatting)
 * Cách [xem log service](#service-logs) trên hệ thống Linux dùng systemd
 * [Xoay vòng log](#log-rotation)
 * [Ghi log vào Syslog](#logging-to-syslog)
 * [Ghi log vào một topic exchange hệ thống](#log-exchange), `amq.rabbitmq.log`

và nhiều nội dung khác.

<a id="scope"></a>
## Những gì sẽ và sẽ không được ghi log? (What Will and Will Not Be Logged?)

Node RabbitMQ ghi log nhiều loại sự kiện khác nhau, nhiều tới mức không thể kể hết. Tuy nhiên, có vài nhóm sự kiện được chủ ý không ghi log. Phần lớn là sự kiện liên quan tới từng message riêng lẻ, vì tốc độ của chúng rất cao: hàng chục hoặc hàng trăm nghìn mỗi giây, hoặc thậm chí hàng triệu với [stream](../../how-to-use-rabbitmq/04-streams/04-00-streams.md) và super stream:

 * Định tuyến message
 * Phân phối message tới consumer
 * Consumer xác nhận message
 * Message không định tuyến được, cả loại bị trả lại lẫn bị bỏ
 * Đăng ký và hủy consumer

Phần lớn lỗi liên quan tới các sự kiện này, như [xác nhận một lượt phân phối hai lần](../../how-to-use-rabbitmq/05-channels-and-reliability/05-02-confirms.md#consumer-acks-double-acking), vẫn được ghi log.

Để hiểu về định tuyến message, tốc độ vào (publish) và ra (phân phối tới consumer), sự kiện của consumer và message không định tuyến được, hãy dùng [metric](../../how-to-monitor-rabbitmq/monitoring.md), [theo dõi sự kiện nội bộ](#internal-events), dùng [các tính năng phù hợp của thư viện client](../../how-to-use-rabbitmq/01-publishing-messages/01-00-publishers.md#unroutable), và [bắt rồi phân tích lưu lượng mạng](https://www.rabbitmq.com/amqp-wireshark).

<a id="log-outputs"></a>
## Đầu ra log (Log Outputs)

Node RabbitMQ có thể ghi log ra nhiều đầu ra. [Ghi log vào file](#logging-to-a-file) là một trong các lựa chọn phổ biến nhất.

[Ghi log ra luồng output và error chuẩn](#logging-to-console) là một lựa chọn phổ biến khác. [Syslog](#logging-to-syslog) cũng được hỗ trợ sẵn.

Các đầu ra khác nhau có thể có mức log khác nhau. Ví dụ, đầu ra console có thể ghi mọi thông điệp kể cả thông tin debug, trong khi đầu ra file chỉ ghi thông điệp từ mức error trở lên.

<a id="default-output"></a>
## Đầu ra log và hành vi mặc định (Default Log Output and Behavior)

Theo mặc định, nếu không cấu hình tường minh đầu ra nào, node [ghi log vào file](#logging-to-a-file). Nếu có cấu hình đầu ra, chúng sẽ được dùng.

Nếu cần ghi log vào file và thêm một đầu ra khác, phải liệt kê tường minh đầu ra file cùng các đầu ra mong muốn khác, ví dụ luồng chuẩn.

<a id="log-file-location"></a>
## Vị trí file log (Log File Location)

Có hai cách cấu hình vị trí file log. Một là [file cấu hình](./02-00-configure.md), cách được khuyến nghị. Hai là biến môi trường `RABBITMQ_LOGS`, có thể hữu ích ở môi trường phát triển.

> **Cảnh báo (warning)**
>
> Không thể kết hợp `RABBITMQ_LOGS` với các thiết lập trong file cấu hình. Khi `RABBITMQ_LOGS` được đặt, các thiết lập liên quan tới log trong `rabbitmq.conf` thực tế bị bỏ qua.

Xem hướng dẫn [Vị trí file và thư mục](./02-01-relocate.md) để biết vị trí file log mặc định trên các nền tảng.

Có thể tìm vị trí file log trong [management UI của RabbitMQ](../../how-to-use-rabbitmq/06-plugins/06-01-management.md) ở trang của node, cũng như bằng [`rabbitmq-diagnostics`](../01-cli/01-00-cli.md):

**bash**

```bash
rabbitmq-diagnostics -q log_location
```

**PowerShell**

```PowerShell
rabbitmq-diagnostics.bat -q log_location
```

**cmd**

```batch
rabbitmq-diagnostics.bat -q log_location
```

Giá trị biến `RABBITMQ_LOGS` có thể là đường dẫn file hoặc dấu gạch ngang (`-`). Khi đặt giá trị là dấu gạch ngang như sau

``` bash
# Instructs the node to log to standard streams.
# IMPORTANT: the environment variable takes precedence over the configuration file.
# When it is set, all logging-related rabbitmq.conf settings will be
# effectively ignored.
RABBITMQ_LOGS=-
```

node sẽ gửi mọi thông điệp log ra [luồng I/O chuẩn](#logging-to-console), cụ thể là output chuẩn.

> **Quan trọng (important)**
>
> Biến môi trường được ưu tiên hơn file cấu hình. Khi nó được đặt, mọi thiết lập liên quan tới log trong `rabbitmq.conf` thực tế bị bỏ qua.
>
> Cách được khuyến nghị để ghi đè vị trí file log là [qua `rabbitmq.conf`](#logging-to-a-file).

<a id="configuration"></a>
## Cách cấu hình ghi log (How Logging is Configured)

Một số phần bên dưới trình bày các thiết lập liên quan tới ghi log. Tất cả dùng `rabbitmq.conf`, định dạng cấu hình hiện đại.

Xem [hướng dẫn Cấu hình](./02-00-configure.md) để có cái nhìn tổng quan về cách cấu hình RabbitMQ.

<a id="logging-to-a-file"></a>
## Ghi log vào file (Logging to a File)

Ghi log vào file là một trong các lựa chọn phổ biến nhất. Ở các bản phát hành hiện đại, node RabbitMQ chỉ ghi log vào file nếu được cấu hình tường minh bằng các khóa dưới đây:

 * `log.file`: đường dẫn file log, hoặc `false` để tắt đầu ra file. Giá trị mặc định lấy từ [biến môi trường hoặc file cấu hình](./02-00-configure.md) `RABBITMQ_LOGS`
 * `log.file.level`: mức log của đầu ra file. Mức mặc định là `info`
 * `log.file.formatter`: điều khiển định dạng mục log, dòng văn bản hoặc JSON
 * `log.file.rotation.date`, `log.file.rotation.size`, `log.file.rotation.count`: thiết lập xoay vòng file log
 * `log.file.formatter.time_format`: điều khiển định dạng dấu thời gian

> *Ghi chú của người dịch:* câu trên mâu thuẫn với phần [Đầu ra log và hành vi mặc định](#default-output), nơi trang gốc nói node ghi log vào file theo mặc định khi không cấu hình đầu ra nào.

Ví dụ sau ghi đè tên file log:

```ini
log.file = rabbit.log
```

Ví dụ sau ghi đè vị trí file log:

```ini
log.file = /opt/custom/var/log/rabbit.log
```

Ví dụ sau yêu cầu RabbitMQ ghi log vào file ở mức `debug`:

```ini
log.file.level = debug
```

Xem danh sách mức log được hỗ trợ ở [Mức log](#log-levels).

Có thể tắt ghi log vào file bằng

```ini
log.file = false
```

Ghi log dạng JSON vào file:

```ini
log.file.formatter = json
```

Theo mặc định, RabbitMQ dùng định dạng dấu thời gian RFC 3339. Có thể chuyển sang định dạng dựa trên UNIX epoch:

```ini
log.file = true
log.file.level = info

# use microseconds since UNIX epoch for timestamp format
log.file.formatter.time_format = epoch_usecs
```

Phần còn lại của hướng dẫn mô tả thêm các tùy chọn, kể cả tùy chọn nâng cao hơn.

<a id="log-rotation"></a>
## Xoay vòng log (Log Rotation)

> **Thông tin (info)**
>
> Khi ghi log vào file, cách xoay vòng được khuyến nghị là `logrotate`

Node RabbitMQ luôn ghi nối vào file log, nên giữ được toàn bộ lịch sử log. Theo mặc định, file log không được xoay vòng. Các gói [Debian](https://www.rabbitmq.com/docs/install-debian) và [RPM](https://www.rabbitmq.com/docs/install-rpm) thiết lập [xoay vòng log qua `logrotate`](#logrotate) sau khi cài.

Các thiết lập `log.file.rotation.date`, `log.file.rotation.size`, `log.file.rotation.count` điều khiển việc xoay vòng của đầu ra file.

<a id="logrotate"></a>
### Xoay vòng bằng logrotate (Rotation Using Logrotate)

Trên Linux, BSD và các hệ thống kiểu UNIX khác, [logrotate](https://linux.die.net/man/8/logrotate) là công cụ xoay vòng file log được dùng rộng rãi. Nó rất trưởng thành và hỗ trợ nhiều tùy chọn.

Các gói [Debian](https://www.rabbitmq.com/docs/install-debian) và [RPM](https://www.rabbitmq.com/docs/install-rpm) của RabbitMQ thiết lập `logrotate` chạy hàng tuần trên các file trong thư mục mặc định `/var/log/rabbitmq`. Có thể tìm cấu hình xoay vòng trong `/etc/logrotate.d/rabbitmq-server`.

### Xoay vòng định kỳ có sẵn (Built-in Periodic Rotation)

> **Cảnh báo (warning)**
>
> Không thể kết hợp `log.file.rotation.date` với `log.file.rotation.size`, hai tùy chọn này loại trừ lẫn nhau

Dùng `log.file.rotation.date` để thiết lập xoay vòng định kỳ tối giản:

```ini
# rotate every night at midnight
log.file.rotation.date = $D0

# keep up to 5 archived log files in addition to the current one
log.file.rotation.count = 5

# archived log files will be compressed
log.file.rotation.compress = true
```

```ini
# rotate every day at 23:00 (11:00 p.m.)
log.file.rotation.date = $D23
```

### Xoay vòng theo kích thước file có sẵn (Built-in File Size-based Rotation)

> **Cảnh báo (warning)**
>
> Không thể kết hợp `log.file.rotation.size` với `log.file.rotation.date`, hai tùy chọn này loại trừ lẫn nhau

`log.file.rotation.size` điều khiển việc xoay vòng theo kích thước file log hiện tại:

```ini
# rotate when the file reaches 10 MiB
log.file.rotation.size = 10485760

# keep up to 5 archived log files in addition to the current one
log.file.rotation.count = 5

# archived log files will be compressed
log.file.rotation.compress = true
```

<a id="logging-to-console"></a>
## Ghi log ra console (output chuẩn) (Logging to Console (Standard Output))

Ghi log ra luồng chuẩn (console) là một lựa chọn phổ biến khác, đặc biệt khi node RabbitMQ được triển khai trong container. Node RabbitMQ chỉ ghi log ra luồng chuẩn nếu được cấu hình tường minh.

Đây là các thiết lập chính điều khiển ghi log ra console (output chuẩn):

 * `log.console` (boolean): đặt là `true` để bật đầu ra console. Mặc định là `false`
 * `log.console.level`: mức log của đầu ra console. Mức mặc định là `info`
 * `log.console.formatter`: điều khiển định dạng mục log, dòng văn bản hoặc JSON
 * `log.console.formatter.time_format`: điều khiển định dạng dấu thời gian

Để bật ghi log ra console, dùng đoạn cấu hình sau:

```ini
log.console = true
```

Ví dụ sau tắt ghi log ra console

```ini
log.console = false
```

Ví dụ sau yêu cầu RabbitMQ dùng mức log `debug` khi ghi ra console:

```ini
log.console.level = debug
```

Xem danh sách mức log được hỗ trợ ở [Mức log](#log-levels).

Ghi log ra console dạng JSON:

```ini
log.console.formatter = json
```

Khi bật đầu ra console, đầu ra file theo mặc định cũng được bật. Để tắt đầu ra file, đặt `log.file` là `false`:

```ini
log.console = true
log.console.level = info

log.file = false
```

Theo mặc định, RabbitMQ dùng định dạng dấu thời gian RFC 3339. Có thể chuyển sang định dạng dựa trên UNIX epoch:

```ini
log.console = true
log.console.level = info

log.file = false

# use microseconds since UNIX epoch for timestamp format
log.console.formatter.time_format = epoch_usecs
```

Lưu ý rằng `RABBITMQ_LOGS=-` sẽ tắt đầu ra file ngay cả khi `log.file` được cấu hình.

<a id="logging-to-syslog"></a>
## Ghi log vào Syslog (Logging to Syslog)

Có thể chuyển tiếp log của RabbitMQ tới server Syslog qua TCP hoặc UDP. UDP được dùng theo mặc định và **đòi hỏi cấu hình dịch vụ Syslog**. TLS cũng được hỗ trợ.

Phải cấu hình tường minh đầu ra Syslog:

```ini
log.syslog = true
```

### Cấu hình endpoint Syslog (Syslog Endpoint Configuration)

Theo mặc định, bộ ghi log Syslog gửi thông điệp tới cổng UDP 514 theo giao thức [RFC 3164](https://www.ietf.org/rfc/rfc3164.txt). Cũng có thể dùng giao thức [RFC 5424](https://tools.ietf.org/html/rfc5424).

Để dùng UDP, **dịch vụ Syslog phải được cấu hình đầu vào UDP**.

Có thể dùng tầng vận chuyển UDP và TCP với cả hai giao thức RFC 3164 và RFC 5424. Hỗ trợ TLS đòi hỏi giao thức RFC 5424.

Ví dụ sau dùng TCP và giao thức RFC 5424:

```ini
log.syslog = true
log.syslog.transport = tcp
log.syslog.protocol = rfc5424
```

Để dùng TLS, phải cung cấp bộ [tùy chọn TLS](../06-networking/06-02-ssl.md) tiêu chuẩn:

```ini
log.syslog = true
log.syslog.transport = tls
log.syslog.protocol = rfc5424

log.syslog.ssl_options.cacertfile = /path/to/ca_certificate.pem
log.syslog.ssl_options.certfile = /path/to/client_certificate.pem
log.syslog.ssl_options.keyfile = /path/to/client_key.pem
```

Có thể tùy chỉnh địa chỉ IP và cổng của dịch vụ Syslog:

```ini
log.syslog = true
log.syslog.ip = 10.10.10.10
log.syslog.port = 1514
```

Nếu muốn dùng hostname thay vì địa chỉ IP:

```ini
log.syslog = true
log.syslog.host = my.syslog-server.local
log.syslog.port = 1514
```

Cũng có thể cấu hình giá trị identity và facility trong metadata của Syslog. Theo mặc định, identity là phần tên trong tên node (ví dụ `rabbitmq` trong `rabbitmq@hostname`) và facility là `daemon`.

Để đặt identity và facility của thông điệp log:

```ini
log.syslog = true
log.syslog.identity = my_rabbitmq
log.syslog.facility = user
```

Ghi log vào Syslog dạng JSON:

```ini
log.syslog = true

log.syslog.formatter = json
```

Các tùy chọn ít dùng hơn của [client Syslog](https://github.com/schlagert/syslog) có thể được cấu hình bằng [file cấu hình nâng cao](./02-00-configure.md#configuration-files).

<a id="json"></a>
## Ghi log dạng JSON (JSON Logging)

Node RabbitMQ có thể định dạng thông điệp log thành JSON, tiện cho phần mềm khác phân tích.

Ghi log dạng JSON vào file:

```ini
log.file.level = info
log.file.formatter = json
```

Ghi log dạng JSON ra console:

```ini
log.console = true
log.console.level = info
log.console.formatter = json

log.file = false
```

Ghi log dạng JSON vào Syslog:

```ini
log.syslog = true

log.syslog.formatter = json
```

Lưu ý rằng [có thể tùy chỉnh ánh xạ trường của đối tượng JSON](#json-field-mapping) để khớp với định dạng log JSON cụ thể mà công cụ thu thập log mong đợi.

<a id="log-message-categories"></a>
## Nhóm thông điệp log (Log Message Categories)

RabbitMQ có một số nhóm thông điệp, có thể được ghi log ở mức khác nhau hoặc vào file khác nhau. Các nhóm là:

 * `connection`: [sự kiện vòng đời connection](#connection-lifecycle-events) của AMQP 0-9-1, AMQP 1.0, MQTT và STOMP.
 * `channel`: log channel. Chủ yếu là lỗi và cảnh báo trên channel AMQP 0-9-1.
 * `queue`: log queue. Chủ yếu là thông điệp debug.
 * `federation`: log của federation plugin.
 * `upgrade`: log nâng cấp chi tiết. Có thể rất nhiều.
 * `user`: sự kiện xác thực. Đăng nhập thành công được ghi ở mức `info`, đăng nhập thất bại ở mức `warning`.
 * `default`: mọi mục log khác. Không thể ghi đè vị trí file cho nhóm này.

Có thể cấu hình mức log hoặc vị trí file khác nhau cho từng nhóm bằng các biến cấu hình `log.<category>.level` và `log.<category>.file`.

Theo mặc định, mỗi nhóm không lọc theo mức. Nếu một đầu ra được cấu hình để ghi thông điệp `debug`, thông điệp debug của mọi nhóm sẽ được in ra. Hãy cấu hình mức log cho một nhóm để ghi đè.

Ví dụ, khi đầu ra file ở mức debug, cấu hình sau tắt log debug cho sự kiện connection:

```ini
log.file.level = debug
log.connection.level = info
```

Để chuyển mọi log federation vào file `rabbit_federation.log`, dùng:

```ini
log.federation.file = rabbit_federation.log
```

Để tắt một loại log, có thể dùng mức log `none`. Ví dụ, để tắt log nâng cấp:

```ini
log.upgrade.level = none
```

<a id="log-levels"></a>
### Mức log (Log Levels)

Mức log là một cách khác để lọc và tinh chỉnh log. Các mức log có thứ tự chặt chẽ. Mỗi thông điệp log có mức nghiêm trọng, từ `debug` là thấp nhất tới `critical` là cao nhất.

Có thể điều khiển độ chi tiết của log ở nhiều tầng bằng cách đặt mức log cho nhóm và đầu ra. Mức càng chi tiết càng gồm nhiều thông điệp log, từ `debug` là chi tiết nhất tới `none` là ít nhất.

RabbitMQ dùng các mức log sau:

| Mức log    | Độ chi tiết    | Mức nghiêm trọng |
|------------|----------------|------------------|
| `debug`    | chi tiết nhất  | thấp nhất        |
| `info`     |                |                  |
| `warning`  |                |                  |
| `error`    |                |                  |
| `critical` |                | cao nhất         |
| `none`     | ít nhất        | không áp dụng    |

Mức log mặc định là `info`.

Nếu thông điệp log có mức nghiêm trọng thấp hơn mức của nhóm, nó bị bỏ và không được gửi tới đầu ra nào.

Nếu không cấu hình mức cho một nhóm, thông điệp của nhóm luôn được gửi tới mọi đầu ra.

Để nhóm `default` chỉ ghi log từ mức error trở lên, dùng

```ini
log.default.level = error
```

Mức `none` nghĩa là không ghi log.

Mỗi đầu ra có thể dùng mức log riêng. Nếu thông điệp có mức nghiêm trọng thấp hơn mức của đầu ra, nó không được ghi.

Ví dụ, nếu không đầu ra nào được cấu hình để ghi thông điệp `debug`, thì dù mức của nhóm là `debug`, thông điệp debug vẫn không được ghi.

Ngược lại, nếu một đầu ra được cấu hình để ghi thông điệp `debug`, nó sẽ nhận chúng từ mọi nhóm, trừ nhóm được cấu hình mức ít chi tiết hơn.

<a id="changing-log-level"></a>
#### Thay đổi mức log (Changing Log Level)

Có hai cách thay đổi mức log có hiệu lực:

 * Qua [(các) file cấu hình](./02-00-configure.md): linh hoạt hơn nhưng cần khởi động lại node giữa các lần thay đổi
 * Dùng [công cụ CLI](../01-cli/01-00-cli.md), `rabbitmqctl set_log_level <level>`: thay đổi chỉ là tạm thời (không còn sau khi node khởi động lại) nhưng có thể dùng để bật và tắt, ví dụ, [log debug](#debug-logging) lúc đang chạy trong một khoảng thời gian.

Để đặt mức log là `debug` trên node đang chạy:

```bash
rabbitmqctl -n rabbit@target-host set_log_level debug
```

Để đặt mức là `info`:

```bash
rabbitmqctl -n rabbit@target-host set_log_level info
```

<a id="log-tail"></a>
## Theo dõi log bằng công cụ CLI (Tailing Logs Using CLI Tools)

Các bản phát hành hiện đại hỗ trợ theo dõi phần cuối log của node bằng [công cụ CLI](../01-cli/01-00-cli.md). Điều này tiện khi không biết vị trí file log hoặc khó truy cập file, nhưng công cụ CLI kết nối được.

Để xem ba trăm dòng cuối trên node `rabbitmq@target-host`, dùng `rabbitmq-diagnostics log_tail`:

```bash
# This is semantically equivalent to using `tail -n 300 /path/to/rabbit@hostname.log`.
# Use -n to specify target node, -N is to specify the number of lines.
rabbitmq-diagnostics -n rabbit@target-host log_tail -N 300
```

Lệnh này nạp và in các dòng cuối của file log. Nếu chỉ bật ghi log ra console, lệnh sẽ thất bại với lỗi "không tìm thấy file" (`enoent`).

Để liên tục xem luồng thông điệp log khi chúng được ghi nối vào file, tương tự `tail -f` hoặc ghi log ra console, dùng `rabbitmq-diagnostics log_tail_stream`:

```bash
# This is semantically equivalent to using `tail -f /path/to/rabbit@hostname.log`.
# Use Control-C to stop the stream.
rabbitmq-diagnostics -n rabbit@target-host log_tail_stream
```

Lệnh này liên tục theo dõi và truyền các dòng được thêm vào file log. Nếu chỉ bật ghi log ra console, lệnh sẽ thất bại với lỗi "không tìm thấy file" (`enoent`).

Chỉ có thể dùng lệnh `rabbitmq-diagnostics log_tail_stream` với node RabbitMQ đang chạy; lệnh sẽ thất bại nếu node không chạy hoặc ứng dụng RabbitMQ trên đó đã bị dừng bằng `rabbitmqctl stop_app`.

<a id="debug-logging"></a>
## Bật log debug (Activating Debug Logging)

Khi bật log debug, node ghi **rất nhiều** thông tin có thể hữu ích khi xử lý sự cố. Mức log này dành cho việc xử lý sự cố, chẳng hạn với [hoạt động phát hiện node](../07-clustering/07-02-cluster-formation.md).

Ví dụ, để ghi thông điệp debug vào file:

```ini
log.file.level = debug
```

Để in thông điệp log ra luồng I/O chuẩn:

```ini
log.console = true
log.console.level = debug
```

Để chuyển sang log debug lúc đang chạy:

```bash
rabbitmqctl -n rabbit@target-host set_log_level debug
```

Để đặt mức trở lại `info`:

```bash
rabbitmqctl -n rabbit@target-host set_log_level info
```

Có thể tắt log debug cho một số nhóm:

```ini
log.file.level = debug

log.connection.level = info
log.channel.level = info
```

<a id="advanced-formatting"></a>
## Định dạng log nâng cao (Advanced Log Format)

Phần này trình bày các tính năng định dạng log nâng cao. Các thiết lập này không cần thiết ở phần lớn môi trường, nhưng có thể dùng để điều chỉnh log của RabbitMQ theo một định dạng cụ thể.

Phần lớn ví dụ ở đây dùng dạng sau:

``` ini
log.file.formatter.level_format = lc4
```

Tuy nhiên, khóa cũng có thể là một trong

1. `log.file.formatter.level_format`
2. `log.console.formatter.level_format`
3. `log.exchange.formatter.level_format`

Nói cách khác, phần lớn thiết lập trong phần này không riêng cho một đầu ra log cụ thể nào, dù là `file`, `console` hay `exchange`.

### Định dạng thời gian (Time Format)

Có thể đặt định dạng dấu thời gian là một trong các giá trị sau:

1. `rfc3339_space`: định dạng RFC 3339 có dấu cách, là định dạng mặc định
2. `rfc3339_T`: giống trên nhưng dùng ký tự tab
3. `epoch_usecs`: dấu thời gian (tính từ UNIX epoch) theo micro giây
4. `epoch_secs`: dấu thời gian (tính từ UNIX epoch) theo giây

> *Ghi chú của người dịch:* trang gốc viết `rfc3339_T` dùng "tab"; theo tên gọi và theo RFC 3339, nhiều khả năng ý là chữ `T` ngăn cách ngày và giờ.

``` ini
# this is the default format
log.file.formatter.time_format = rfc3339_space
```

Ví dụ, định dạng sau

``` ini
log.file.formatter.time_format = epoch_usecs
```

cho ra thông điệp log trông như sau:

```
1728025620684139 [info] <0.872.0> started TCP listener on [::]:5672
1728025620687050 [info] <0.892.0> started TLS (SSL) listener on [::]:5671
```

### Định dạng mức log (Log Level Format)

Có thể định dạng [mức log](#log-levels) theo nhiều cách:

``` ini
# full value, lower case is the default format
log.file.formatter.level_format = lc
```

``` ini
# use the four character, upper case format
log.file.formatter.level_format = uc4
```

Các giá trị sau là hợp lệ:

* `lc`: đầy đủ, chữ thường (mặc định), ví dụ `warning` hoặc `info`
* `uc`: đầy đủ, chữ hoa, ví dụ `WARNING` hoặc `INFO`
* `lc3`: ba ký tự, chữ thường, ví dụ `inf` hoặc `dbg`
* `uc3`: ba ký tự, chữ hoa, ví dụ `INF` hoặc `WRN`
* `lc4`: bốn ký tự, chữ thường, ví dụ `dbug` hoặc `warn`
* `uc4`: bốn ký tự, chữ hoa, ví dụ `DBUG` hoặc `WARN`

### Định dạng thông điệp log (Log Message Format)

> **Cảnh báo (warning)**
>
> Chỉ nên dùng thiết lập này như biện pháp cuối cùng, khi công cụ thu thập log bắt buộc phải ghi đè định dạng log

Ngoài việc định dạng từng thành phần của thông điệp log (thời gian, mức log, nội dung, v.v.), có thể thay đổi toàn bộ định dạng dòng log bằng thiết lập cấu hình `log.console.formatter.plaintext.format`.

> *Ghi chú của người dịch:* trang gốc để trống tên thiết lập ở câu trên; tên này lấy từ các ví dụ bên dưới.

Phải đặt thiết lập này là một mẫu thông điệp dùng các `$variables` sau:

* `$time`
* `$level`
* `$pid` của Erlang process
* `$msg` của log

Định dạng mặc định trông như sau:

``` ini
# '$time [$level] $pid $msg' is the default format
log.console.formatter.plaintext.format = $time [$level] $pid $msg
```

Định dạng tùy chỉnh sau

``` ini
# '$time [$level] $pid $msg' is the default format
log.console.formatter.plaintext.format = $level $time $msg
```

cho ra thông điệp log trông như sau:

```
info 2024-10-04 03:23:52.968389-04:00 connection 127.0.0.1:57181 -> 127.0.0.1:5672: user 'guest' authenticated and granted access to vhost '/'
debug 2024-10-04 03:24:03.338466-04:00 Will reconcile virtual host processes on all cluster members...
debug 2024-10-04 03:24:03.338587-04:00 Will make sure that processes of 9 virtual hosts are running on all reachable cluster nodes
```

Chú ý rằng pid của Erlang process bị bỏ đi. Thông tin này có thể rất cần thiết khi phân tích nguyên nhân gốc (RCA), vì vậy rất khuyến nghị dùng định dạng mặc định.

<a id="json-field-mapping"></a>
### Ánh xạ trường JSON (JSON Field Mapping)

Có thể tùy chỉnh [log dạng JSON](#json) theo các cách sau:

 * Đổi tên từng khóa bằng biểu thức `{standard key}:{renamed key}`
 * Bỏ từng khóa bằng biểu thức `{standard key:-}`
 * Bỏ mọi khóa trừ các khóa được liệt kê tường minh bằng biểu thức `*:-`

Sau đó phải đặt khóa `log.file.formatter.json.field_map` là một chuỗi chứa một số biểu thức như trên.

Trước khi xem ví dụ, đây là thông điệp với ánh xạ mặc định:

```json
{
  "time":"2024-10-04 03:38:29.709578-04:00",
  "level":"info",
  "msg":"Time to start RabbitMQ: 2294 ms",
  "line":427,
  "pid":"<0.9.0>",
  "file":"rabbit.erl",
  "mfa":["rabbit","start_it",1]
}

{
  "time":"2024-10-04 03:38:35.600956-04:00",
  "level":"info",
  "msg":"accepting AMQP connection 127.0.0.1:57604 -> 127.0.0.1:5672",
  "pid":"<0.899.0>",
  "domain":"rabbitmq.connection"
}
```

Và đây là ví dụ ghi log JSON với ánh xạ trường tùy chỉnh:

```ini
# log as JSON
log.file.formatter = json

# Rename the 'time' field to 'ts', 'level' to 'lvl' and 'msg' to 'message',
# drop all other fields.
# Use an 'escaped string' just to make the value stand out
log.file.formatter.json.field_map = 'time:ts level:lvl msg:message *:-'
```

Ví dụ trên cho ra các thông điệp sau. Chú ý một số thông tin bị lược bỏ so với ví dụ mặc định ở trên:

```json
{
  "ts":"2024-10-04 03:34:43.600462-04:00",
  "lvl":"info",
  "message":"Time to start RabbitMQ: 2577 ms"
}
{
  "ts":"2024-10-04 03:34:49.142396-04:00",
  "lvl":"info",
  "message":"accepting AMQP connection 127.0.0.1:57507 -> 127.0.0.1:5672"
}
```

### Ép ghi log trên một dòng (Forced Single Line Logging)

> **Cảnh báo (warning)**
>
> Thiết lập này có thể làm thông điệp log không đầy đủ, và chỉ nên dùng như biện pháp cuối cùng, khi công cụ thu thập log bắt buộc phải ghi đè định dạng log

Có thể cắt thông điệp nhiều dòng thành một dòng:

``` ini
# Accepted values are 'on' and 'off'.
# The default is 'off'.
log.console.formatter.single_line = on
```

Thiết lập này có thể làm thông điệp log không đầy đủ, và chỉ nên dùng như biện pháp cuối cùng.

<a id="service-logs"></a>
## Log service (Service Logs)

Trên các bản phân phối Linux dùng `systemd`, có thể xem log service hệ thống bằng `journalctl --system`

```bash
journalctl --system
```

Lệnh này đòi hỏi quyền superuser. Có thể lọc output của nó để chỉ còn các mục của RabbitMQ:

```bash
sudo journalctl --system | grep rabbitmq
```

Log service gồm luồng output và error chuẩn của node. Output của `journalctl --system` trông tương tự như sau:

```
Aug 26 11:03:04 localhost rabbitmq-server[968]: ##  ##
Aug 26 11:03:04 localhost rabbitmq-server[968]: ##  ##      RabbitMQ 4.0.4. Copyright (c) 2005-2026 Broadcom. All Rights Reserved. The term "Broadcom" refers to Broadcom Inc. and/or its subsidiaries.
Aug 26 11:03:04 localhost rabbitmq-server[968]: ##########  Licensed under the MPL.  See https://www.rabbitmq.com/
Aug 26 11:03:04 localhost rabbitmq-server[968]: ######  ##
Aug 26 11:03:04 localhost rabbitmq-server[968]: ##########  Logs: /var/log/rabbitmq/rabbit@localhost.log
Aug 26 11:03:04 localhost rabbitmq-server[968]: /var/log/rabbitmq/rabbit@localhost_upgrade.log
Aug 26 11:03:04 localhost rabbitmq-server[968]: Starting broker...
Aug 26 11:03:05 localhost rabbitmq-server[968]: systemd unit for activation check: "rabbitmq-server.service"
Aug 26 11:03:06 localhost rabbitmq-server[968]: completed with 6 plugins.
```

<a id="logged-events"></a>
## Các sự kiện được ghi log (Logged Events)

<a id="connection-lifecycle-events"></a>
### Sự kiện vòng đời connection (Connection Lifecycle Events)

Các connection TCP thành công có gửi ít nhất 1 byte dữ liệu được ghi log. Connection không gửi dữ liệu nào, như health check của một số sản phẩm load balancer, không được ghi log.

Ví dụ:

```
2018-11-22 10:44:33.654 [info] <0.620.0> accepting AMQP connection <0.620.0> (127.0.0.1:52771 -> 127.0.0.1:5672)
```

Mục này gồm địa chỉ IP và cổng của client (`127.0.0.1:52771`) cũng như địa chỉ IP và cổng đích của server (`127.0.0.1:5672`). Thông tin này có thể hữu ích khi xử lý sự cố connection của client.

Khi một connection xác thực thành công và được cấp quyền truy cập [virtual host](./02-03-vhosts.md), điều đó cũng được ghi log:

```
2018-11-22 10:44:33.663 [info] <0.620.0> connection <0.620.0> (127.0.0.1:52771 -> 127.0.0.1:5672): user 'guest' authenticated and granted access to vhost '/'
```

Các ví dụ trên có hai giá trị dùng được làm định danh connection trong nhiều tình huống: tên connection (`127.0.0.1:57919 -> 127.0.0.1:5672`) và Erlang process ID của connection (`<0.620.0>`). [rabbitmqctl](../01-cli/01-00-cli.md) dùng giá trị sau, còn [HTTP API](../../how-to-use-rabbitmq/06-plugins/06-01-management.md) dùng giá trị trước.

[Connection của client](../../how-to-use-rabbitmq/07-protocols/07-02-connections.md) có thể được đóng êm hoặc đóng bất thường. Ở trường hợp đầu, client đóng connection AMQP 0-9-1 (hoặc 1.0, STOMP, MQTT) một cách êm bằng hàm (method) chuyên dụng của thư viện. Ở trường hợp sau, client đóng connection TCP hoặc connection TCP bị lỗi. RabbitMQ ghi log cả hai.

Dưới đây là ví dụ mục log của connection được đóng thành công:

```
2018-06-17 06:23:29.855 [info] <0.634.0> closing AMQP connection <0.634.0> (127.0.0.1:58588 -> 127.0.0.1:5672, vhost: '/', user: 'guest')
```

Connection bị đóng đột ngột được ghi log là cảnh báo:

```
2018-06-17 06:28:40.868 [warning] <0.646.0> closing AMQP connection <0.646.0> (127.0.0.1:58667 -> 127.0.0.1:5672, vhost: '/', user: 'guest'):
client unexpectedly closed TCP connection
```

Connection bị đóng đột ngột có thể vô hại. Ví dụ, một chương trình sống ngắn có thể dừng tự nhiên mà không kịp đóng connection. Chúng cũng có thể gợi ý một vấn đề thật, như process ứng dụng bị lỗi hoặc proxy đóng các connection TCP mà nó coi là nhàn rỗi.

<a id="internal-events"></a>
## Theo dõi sự kiện nội bộ (Watching Internal Events)

Node RabbitMQ có một cơ chế sự kiện nội bộ. Một số sự kiện có thể đáng quan tâm cho giám sát, kiểm toán và xử lý sự cố. Có thể nhận chúng dưới dạng đối tượng JSON bằng một lệnh `rabbitmq-diagnostics`:

```bash
# will emit JSON objects
rabbitmq-diagnostics consume_event_stream
```

Khi dùng tương tác, có thể nối kết quả vào một bộ xử lý JSON dòng lệnh như [jq](https://stedolan.github.io/jq/):

```bash
rabbitmq-diagnostics consume_event_stream | jq
```

Cũng có thể đưa các sự kiện ra cho ứng dụng [tiêu thụ](../../how-to-use-rabbitmq/02-consuming-messages/02-00-consumers.md) bằng [một plugin](../../how-to-monitor-rabbitmq/02-event-exchange.md).

Sự kiện được publish thành message có body rỗng. Mọi metadata của sự kiện được lưu trong annotation của message (thuộc tính, header).

Dưới đây là danh sách các sự kiện được publish.

### Broker lõi (Core Broker)

Sự kiện của [queue](../../how-to-use-rabbitmq/03-queues/03-00-queues.md), exchange và binding:

 * `queue.deleted`
 * `queue.created`
 * `exchange.created`
 * `exchange.deleted`
 * `binding.created`
 * `binding.deleted`

Sự kiện của [connection](../../how-to-use-rabbitmq/07-protocols/07-02-connections.md) và [channel](../../how-to-use-rabbitmq/05-channels-and-reliability/05-00-channels.md):

 * `connection.created`
 * `connection.closed`
 * `channel.created`
 * `channel.closed`

Sự kiện của [consumer](../../how-to-use-rabbitmq/02-consuming-messages/02-00-consumers.md):

 * `consumer.created`
 * `consumer.deleted`

Sự kiện của [policy và parameter](../04-policies-and-parameters/04-02-parameters.md):

 * `policy.set`
 * `policy.cleared`
 * `queue.policy.updated`
 * `queue.policy.cleared`
 * `parameter.set`
 * `parameter.cleared`

Sự kiện của [virtual host](./02-03-vhosts.md):

 * `vhost.created`
 * `vhost.deleted`
 * `vhost.limits.set`
 * `vhost.limits.cleared`

Sự kiện quản lý user:

 * `user.authentication.success`
 * `user.authentication.failure`
 * `user.created`
 * `user.deleted`
 * `user.password.changed`
 * `user.password.cleared`
 * `user.tags.set`

Sự kiện của [quyền](../03-authentication-and-authorization/03-00-access-control.md):

 * `permission.created`
 * `permission.deleted`
 * `topic.permission.created`
 * `topic.permission.deleted`

Sự kiện của [cảnh báo tài nguyên](../08-resource-management/08-03-alarms.md):

 * `alarm.set`
 * `alarm.cleared`

### [Shovel plugin](../../how-to-use-rabbitmq/06-plugins/06-06-shovel.md) (Shovel Plugin)

Sự kiện của worker:

 * `shovel.worker.status`
 * `shovel.worker.removed`

### [Federation plugin](../../how-to-use-rabbitmq/06-plugins/06-02-federation.md) (Federation Plugin)

Sự kiện của link:

 * `federation.link.status`
 * `federation.link.removed`

<a id="log-exchange"></a>
## Tiêu thụ mục log qua một log exchange hệ thống (Consuming Log Entries Using a System Log Exchange)

RabbitMQ có thể chuyển tiếp mục log tới một exchange hệ thống, `amq.rabbitmq.log`, được khai báo trong [virtual host](./02-03-vhosts.md) mặc định.

Tính năng này bị tắt theo mặc định. Để bật, đặt khóa cấu hình `log.exchange` là `true`:

```ini
# activate log forwarding to amq.rabbitmq.log, a topic exchange
log.exchange = true
```

Có thể dùng `log.exchange.level` để điều khiển [mức log](#log-levels) của đích ghi log này:

```ini
log.exchange = true
log.exchange.level = warning
```

`amq.rabbitmq.log` là một topic exchange bình thường và có thể dùng như vậy. Mục log được publish thành message. Body của message chứa thông điệp log và routing key là mức log.

Ứng dụng muốn tiêu thụ mục log cần khai báo một queue và bind nó với exchange, dùng routing key để lọc một mức log cụ thể, hoặc `#` để tiêu thụ mọi mục log mà mức log đã cấu hình cho phép.

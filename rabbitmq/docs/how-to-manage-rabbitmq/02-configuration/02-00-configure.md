# Cấu hình (Configuration)

> Nguồn: <https://www.rabbitmq.com/docs/configure>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="overview"></a>
## Tổng quan (Overview)

RabbitMQ có sẵn các thiết lập mặc định. Chúng có thể hoàn toàn đủ dùng ở một số môi trường (ví dụ phát triển và QA). Với mọi trường hợp khác, cũng như khi [tinh chỉnh cho triển khai production](../09-operations/09-04-production-checklist.md), có cách để cấu hình nhiều thứ trong broker cũng như [plugin](../../how-to-use-rabbitmq/06-plugins/06-00-plugins.md).

Hướng dẫn này trình bày một số chủ đề liên quan tới cấu hình:

 * [Các cách](#means-of-configuration) cấu hình các thiết lập của server và plugin
 * [(Các) file cấu hình](#configuration-files): file chính [rabbitmq.conf](#config-file) hoặc [một thư mục gồm các file .conf](#config-confd-directory), và file tùy chọn [advanced.config](#advanced-config-file)
 * [(Các) vị trí file cấu hình](#config-location) mặc định trên các nền tảng khác nhau
 * Xử lý sự cố cấu hình: cách [tìm vị trí file cấu hình](#verify-configuration-config-file-location) và [xem, xác minh cấu hình có hiệu lực](#verify-configuration-effective-configuration)
 * [Thay thế biến môi trường](#env-variable-interpolation) trong `rabbitmq.conf`
 * [Biến môi trường](#customise-environment) mà node RabbitMQ dùng
 * [Giới hạn của hệ điều hành (kernel)](#kernel-limits)
 * [Các thiết lập của server lõi](#config-items)
 * [Các biến môi trường](#supported-environment-variables) được hỗ trợ
 * Cách [mã hóa giá trị cấu hình nhạy cảm](#configuration-encryption) trong `rabbitmq.conf` và `advanced.config`

và nhiều nội dung khác.

Vì cấu hình ảnh hưởng tới nhiều phần của hệ thống, gồm cả plugin, từng [hướng dẫn](https://www.rabbitmq.com/docs) riêng đi sâu hơn vào những gì có thể cấu hình. [Tinh chỉnh runtime](../09-operations/09-02-runtime.md) bổ sung cho hướng dẫn này, tập trung vào các tham số cấu hình được của runtime. [Hướng dẫn triển khai](../09-operations/09-04-production-checklist.md) là hướng dẫn liên quan, nêu những thiết lập nhiều khả năng cần tinh chỉnh ở phần lớn môi trường production.

<a id="means-of-configuration"></a>
## Các cách cấu hình (Means of Configuration)

Có thể cấu hình node RabbitMQ bằng một số cơ chế, mỗi cơ chế phụ trách một mảng:

| Cơ chế | Mô tả |
|---|---|
| [(Các) file cấu hình](#configuration-files) | Chứa thiết lập của server và plugin cho listener TCP và các [thiết lập liên quan tới mạng](../06-networking/06-01-networking.md) khác, [TLS](../06-networking/06-02-ssl.md), [ràng buộc tài nguyên (cảnh báo)](../08-resource-management/08-03-alarms.md), [backend xác thực và phân quyền](../03-authentication-and-authorization/03-00-access-control.md), [thiết lập message store](../09-operations/09-03-persistence-conf.md), v.v. |
| [Biến môi trường](#customise-environment) | Dùng để định nghĩa [tên node](../01-cli/01-00-cli.md#node-names), vị trí file và thư mục, cờ runtime lấy từ shell, hoặc được đặt trong file cấu hình môi trường `rabbitmq-env.conf` (Linux, MacOS, BSD) và `rabbitmq-env-conf.bat` (Windows) |
| [rabbitmqctl](../01-cli/01-00-cli.md) | Khi dùng [backend xác thực/phân quyền nội bộ](../03-authentication-and-authorization/03-00-access-control.md), `rabbitmqctl` là công cụ quản lý virtual host, user và quyền. Nó cũng dùng để quản lý [runtime parameter và policy](../04-policies-and-parameters/04-02-parameters.md). |
| [rabbitmq-queues](../01-cli/01-00-cli.md) | `rabbitmq-queues` là công cụ quản lý các thiết lập riêng của [quorum queue](../../how-to-use-rabbitmq/03-queues/03-01-quorum-queues.md). |
| [rabbitmq-plugins](../01-cli/01-00-cli.md) | `rabbitmq-plugins` là công cụ quản lý [plugin](../../how-to-use-rabbitmq/06-plugins/06-00-plugins.md). |
| [rabbitmq-diagnostics](../01-cli/01-00-cli.md) | `rabbitmq-diagnostics` cho phép xem trạng thái node, gồm cấu hình có hiệu lực, cùng nhiều metric và [health check](../../how-to-monitor-rabbitmq/monitoring.md) khác. |
| [Parameter và policy](../04-policies-and-parameters/04-02-parameters.md) | Định nghĩa các thiết lập toàn cluster có thể thay đổi lúc đang chạy, cũng như các thiết lập tiện cấu hình cho nhóm queue (exchange, v.v.), như các đối số tùy chọn của queue. |
| [Cờ của runtime (Erlang VM)](../09-operations/09-02-runtime.md) | Điều khiển các khía cạnh cấp thấp hơn của hệ thống: thiết lập cấp phát bộ nhớ, kích thước bộ đệm giao tiếp giữa các node, thiết lập scheduler của runtime, v.v. |
| [Giới hạn của kernel hệ điều hành](#kernel-limits) | Điều khiển các giới hạn process do kernel áp đặt: [số file handle mở tối đa](../06-networking/06-01-networking.md#open-file-handle-limit), số process và kernel thread tối đa, resident set size tối đa, v.v. |

Phần lớn thiết lập được cấu hình bằng hai cách đầu, nên hướng dẫn này tập trung vào chúng.

<a id="configuration-files"></a>
## (Các) file cấu hình (Configuration File(s))

<a id="config-file-intro"></a>
### Giới thiệu (Introduction)

Tuy có thể tinh chỉnh một số thiết lập của RabbitMQ bằng biến môi trường, phần lớn được cấu hình bằng [file cấu hình chính](#config-file) tên `rabbitmq.conf`.

File này gồm cấu hình của cả server lõi lẫn plugin. Có thể dùng thêm một file cấu hình nữa cho các thiết lập không thể hiện được bằng định dạng của file chính. Điều này được trình bày chi tiết hơn bên dưới.

Các phần bên dưới trình bày cú pháp và [vị trí](#config-file-location) của cả hai file, nơi tìm ví dụ, v.v.

<a id="config-file-location"></a>
### Vị trí file cấu hình (Config File Locations)

[Vị trí file cấu hình mặc định](#config-location) khác nhau giữa các hệ điều hành và [loại gói cài đặt](https://www.rabbitmq.com/docs/download).

Chủ đề này được trình bày chi tiết hơn ở phần còn lại của hướng dẫn.

Khi không chắc về vị trí file cấu hình RabbitMQ, hãy xem file log và/hoặc management UI như giải thích ở phần sau.

<a id="verify-configuration-config-file-location"></a>
### Cách tìm vị trí file cấu hình (How to Find Config File Location)

Có thể xác minh file cấu hình đang dùng bằng cách xem file log của RabbitMQ. Nó xuất hiện ở đầu [file log](./02-02-logging.md), cùng các mục log khởi động khác của broker. Ví dụ:

```ini
node           : rabbit@example
home dir       : /var/lib/rabbitmq
config file(s) : /etc/rabbitmq/advanced.config
               : /etc/rabbitmq/rabbitmq.conf
```

Nếu RabbitMQ không tìm thấy hoặc không đọc được file cấu hình, mục log sẽ cho biết điều đó:

```ini
node           : rabbit@example
home dir       : /var/lib/rabbitmq
config file(s) : /var/lib/rabbitmq/hare.conf (not found)
```

Ngoài ra, để biết vị trí các file cấu hình mà node cục bộ dùng, chạy lệnh [rabbitmq-diagnostics status](https://www.rabbitmq.com/docs/man/rabbitmq-diagnostics.8):

```bash
# displays key
rabbitmq-diagnostics status
```

và tìm phần `Config files`, trông như sau:

```
Config files

 * /etc/rabbitmq/advanced.config
 * /etc/rabbitmq/rabbitmq.conf
```

Để xem vị trí của một node cụ thể, kể cả node chạy ở xa, dùng tùy chọn `-n` (viết tắt của `--node`):

```bash
rabbitmq-diagnostics status -n [node name]
```

Cuối cùng, có thể tìm vị trí file cấu hình trong [management UI](../../how-to-use-rabbitmq/06-plugins/06-01-management.md), cùng các chi tiết khác về node.

Khi xử lý sự cố cấu hình, rất nên xác minh rằng đường dẫn file cấu hình đúng, file tồn tại và nạp được (ví dụ file đọc được) trước khi [xác minh cấu hình có hiệu lực của node](#verify-configuration-effective-configuration). Hai bước này kết hợp giúp nhanh chóng khoanh vùng phần lớn lỗi cấu hình thường gặp.

<a id="config-file-formats"></a>
### Định dạng file cấu hình mới và cũ (The Modern and Old Config File Formats)

Mọi [phiên bản RabbitMQ được hỗ trợ](https://www.rabbitmq.com/release-information) dùng [định dạng file cấu hình sysctl, kiểu ini](#config-file) cho file cấu hình chính. File này thường tên là `rabbitmq.conf`.

Định dạng mới đơn giản hơn nhiều, con người dễ đọc và máy dễ sinh ra hơn. Nó cũng tương đối hạn chế so với định dạng cổ điển dùng trước RabbitMQ 3.7.0. Ví dụ, khi cấu hình [hỗ trợ LDAP](../03-authentication-and-authorization/03-14-ldap.md), có thể cần dùng cấu trúc dữ liệu lồng sâu để thể hiện cấu hình mong muốn.

Để đáp ứng nhu cầu này, các phiên bản RabbitMQ hiện đại cho phép dùng đồng thời cả hai định dạng trong các file riêng: `rabbitmq.conf` dùng định dạng mới và được khuyến nghị cho phần lớn thiết lập, còn `advanced.config` dành cho các thiết lập nâng cao hơn mà cấu hình kiểu ini không thể hiện được. Điều này được trình bày chi tiết hơn ở các phần sau.

| File cấu hình | Định dạng | Mục đích |
|---|---|---|
| `rabbitmq.conf` | Định dạng mới (sysctl hoặc kiểu ini) | [File cấu hình chính](#config-file) có đuôi `.conf`. Nên dùng cho phần lớn thiết lập. Con người dễ đọc và máy (công cụ triển khai) dễ sinh ra hơn. Không phải thiết lập nào cũng thể hiện được bằng định dạng này. |
| `advanced.config` | Cổ điển (Erlang term) | Một số ít thiết lập không thể hiện được bằng định dạng mới, như [truy vấn LDAP](../03-authentication-and-authorization/03-14-ldap.md). Chỉ nên dùng khi cần. |
| `rabbitmq-env.conf` (`rabbitmq-env.conf.bat` trên Windows) | Các cặp biến môi trường | Dùng để đặt các [biến môi trường](#customise-environment) liên quan tới RabbitMQ ở một nơi. |

> *Ghi chú của người dịch:* bảng ở trang gốc ghi tên file trên Windows là `rabbitmq-env.conf.bat`, nhưng các phần khác của trang đều dùng `rabbitmq-env-conf.bat`.

So sánh file `rabbitmq.conf` mẫu này

```ini
# A new style format snippet. This format is used by rabbitmq.conf files.
ssl_options.cacertfile           = /path/to/ca_certificate.pem
ssl_options.certfile             = /path/to/server_certificate.pem
ssl_options.keyfile              = /path/to/server_key.pem
ssl_options.verify               = verify_peer
ssl_options.fail_if_no_peer_cert = true
```

với

```erlang
%% A classic format snippet, now used by advanced.config files.
[
  {rabbit, [{ssl_options, [{cacertfile,           "/path/to/ca_certificate.pem"},
                           {certfile,             "/path/to/server_certificate.pem"},
                           {keyfile,              "/path/to/server_key.pem"},
                           {verify,               verify_peer},
                           {fail_if_no_peer_cert, true}]}]}
].
```

<a id="config-file"></a>
### File cấu hình chính, rabbitmq.conf (The Main Configuration File, rabbitmq.conf)

File cấu hình `rabbitmq.conf` cho phép cấu hình server RabbitMQ và plugin. File dùng [định dạng sysctl](https://github.com/basho/cuttlefish/wiki/Cuttlefish-for-Application-Users), khác với `advanced.config` và `rabbitmq.config` ban đầu (cả hai dùng định dạng Erlang term).

Có thể giải thích ngắn gọn cú pháp như sau:

 * Mỗi thiết lập nằm trên một dòng
 * Dòng có cấu trúc `Key = Value`
 * Mọi nội dung bắt đầu bằng ký tự `#` là chú thích
 * Giá trị có chứa ký tự `#`, như chuỗi được sinh ra, mật khẩu được sinh ra, giá trị đã mã hóa, v.v., có thể được đặt trong dấu nháy đơn như sau: `'efd3!53a9@92#a08_d_6d'`
 * Giá trị có tiền tố `encrypted:` được coi là [giá trị đã mã hóa](#configuration-encryption)

Đây là một file cấu hình mẫu tối giản:

```ini
# this is a comment
listeners.tcp.default = 5673
```

Ví dụ trên tương đương với [định dạng cấu hình cổ điển](#config-file-formats) sau:

```erlang
%% this is a comment
[
  {rabbit, [
      {tcp_listeners, [5673]}
    ]
  }
].
```

Ví dụ này đổi [cổng RabbitMQ lắng nghe](../06-networking/06-01-networking.md#ports) cho connection client AMQP 0-9-1 và AMQP 1.0 từ 5672 sang 5673.

Ví dụ tối giản có đặt giá trị trong dấu nháy đơn:

```ini
# this is a comment
default_user = '40696e180b610ed9'
default_pass = 'efd3!53a9@_2#a08'
```

tương đương với [định dạng cấu hình cổ điển](#config-file-formats) sau:

```erlang
%% this is a comment
[
  {rabbit, [
      {default_user, <<"40696e180b610ed9">>},
      {default_pass, <<"efd3!53a9@_2#a08">>}
    ]
  }
].
```

Repository mã nguồn của server RabbitMQ có [một file rabbitmq.conf mẫu](https://github.com/rabbitmq/rabbitmq-server/blob/main/deps/rabbit/docs/rabbitmq.conf.example) tên `rabbitmq.conf.example`. Nó có ví dụ cho phần lớn mục cấu hình bạn có thể muốn đặt (bỏ qua vài mục rất ít gặp), kèm tài liệu cho các thiết lập đó.

Các hướng dẫn như [Mạng](../06-networking/06-01-networking.md), [TLS](../06-networking/06-02-ssl.md) hay [Kiểm soát truy cập](../03-authentication-and-authorization/03-00-access-control.md) có nhiều ví dụ theo các định dạng liên quan.

Lưu ý không nhầm file cấu hình này với các file cấu hình biến môi trường, [rabbitmq-env.conf](#environment-env-file-unix) và [rabbitmq-env-conf.bat](#rabbitmq-env-file-windows).

Để ghi đè vị trí file cấu hình chính của RabbitMQ, dùng [biến môi trường](#customise-environment) `RABBITMQ_CONFIG_FILE` (hoặc `RABBITMQ_CONFIG_FILES` để dùng một thư mục kiểu `conf.d` gồm các file được sắp xếp). Dùng đuôi file `.conf` cho định dạng mới, ví dụ `/etc/rabbitmq/rabbitmq.conf` hoặc `/data/configuration/rabbitmq/rabbitmq.conf`

### Đặt giá trị trong dấu nháy (Value Escaping)

> **Quan trọng (important)**
>
> Dòng dùng giá trị đặt trong dấu nháy không được chứa chú thích nào (đặc biệt là ở cuối dòng). Hãy đặt chú thích cần thiết ở phía trên dòng đó.

Giá trị có ký tự `#`, thường do máy sinh ra, có thể được đặt trong dấu nháy đơn:

``` ini
# escaping is not necessary here but may be a good idea for generated
# values
default_user = '7f11ddc4f1900a233964'
# escaping is important here as without it,
# the # character and everything that follows it would be
# considered a comment
default_pass = 'efd3!53a9@92#a08_d_6d'
```

<a id="config-confd-directory"></a>
### Dùng một thư mục gồm các file .conf (Using a Directory of .conf Files)

Cũng có thể dùng một thư mục file kiểu `conf.d`. Dùng `RABBITMQ_CONFIG_FILES` (chú ý dạng số nhiều "_FILES") để trỏ node tới thư mục như vậy:

```ini
# uses a directory of .conf files loaded in alphabetical order
RABBITMQ_CONFIG_FILES=/path/to/a/custom/location/rabbitmq/conf.d
```

Thư mục đích phải chứa một số file `.conf` có cùng cú pháp với `rabbitmq.conf`.

Chúng được **nạp theo thứ tự bảng chữ cái**. Cách đặt tên phổ biến là dùng tiền tố số trong tên file để dễ suy luận về thứ tự, hoặc để bảo đảm một "file mặc định" luôn được nạp trước, bất kể có bao nhiêu file khác được sinh ra lúc triển khai:

```bash
ls -lh /path/to/a/custom/location/rabbitmq/conf.d
# => -r--r--r--  1 rabbitmq  rabbitmq    87B Mar 21 19:50 00-defaults.conf
# => -r--r--r--  1 rabbitmq  rabbitmq   4.6K Mar 21 19:52 10-main.conf
# => -r--r--r--  1 rabbitmq  rabbitmq   1.6K Mar 21 19:52 20-tls.conf
# => -r--r--r--  1 rabbitmq  rabbitmq   1.6K Mar 21 19:52 30-federation.conf
```

<a id="env-variable-interpolation"></a>
### Thay thế biến môi trường trong `rabbitmq.conf` (Environment Variable Interpolation in `rabbitmq.conf`)

[Các phiên bản RabbitMQ hiện đại](https://www.rabbitmq.com/release-information) hỗ trợ thay thế biến môi trường trong `rabbitmq.conf`. Ví dụ, để ghi đè thông tin đăng nhập của user mặc định, có thể [import một file definition](../04-policies-and-parameters/04-03-definitions.md) hoặc dùng file cấu hình sau kết hợp với hai biến môi trường:

```ini
# environment variable interpolation
default_user = $(SEED_USERNAME)
default_pass = $(SEED_USER_PASSWORD)
```

Có thể dùng biến môi trường để cấu hình một phần của giá trị, ví dụ tên cluster:

```ini
cluster_name = deployment-$(DEPLOYMENT_ID)
```

Giá trị biến môi trường được thay thế dưới dạng chuỗi trước khi file cấu hình được phân tích và kiểm tra hợp lệ. Nghĩa là có thể dùng chúng để ghi đè thiết lập dạng số (như cổng) hoặc đường dẫn (như đường dẫn chứng chỉ TLS và khóa riêng).

Ngoài ra, RabbitMQ tôn trọng [một số biến môi trường](#customise-environment) cho những giá trị phải biết trước khi nạp file cấu hình.

<a id="advanced-config-file"></a>
### File advanced.config (The advanced.config File)

> **Thông tin (info)**
>
> Phần này mô tả định dạng cấu hình ban đầu, đã được thay bằng [định dạng hiện đại](#config-file).
>
> Chỉ một số ít tính năng và thiết lập nâng cao (hoặc hiếm dùng) cần tới định dạng này. Khi có thể, hãy dùng `rabbitmq.conf`.

Một số thiết lập không thể hoặc khó cấu hình bằng định dạng sysctl. Vì vậy có thể dùng thêm một file cấu hình theo định dạng Erlang term (giống `rabbitmq.config`). File đó thường tên là `advanced.config`. Nó được gộp với cấu hình trong `rabbitmq.conf`.

Repository mã nguồn của server RabbitMQ có [một file advanced.config mẫu](https://github.com/rabbitmq/rabbitmq-server/blob/v3.13.x/deps/rabbit/docs/advanced.config.example) tên `advanced.config.example`. File này tập trung vào các tùy chọn thường được đặt bằng cấu hình nâng cao.

Để ghi đè vị trí file cấu hình nâng cao, dùng biến môi trường `RABBITMQ_ADVANCED_CONFIG_FILE`.

<a id="config-location"></a>
### Vị trí của rabbitmq.conf, advanced.config và rabbitmq-env.conf (Location of rabbitmq.conf, advanced.config and rabbitmq-env.conf)

Vị trí file cấu hình mặc định tùy bản phân phối. Gói cài đặt và node RabbitMQ không tạo file cấu hình nào. Người dùng và công cụ triển khai nên dùng các vị trí sau khi tạo file:

| Nền tảng | Thư mục file cấu hình mặc định | Ví dụ đường dẫn file cấu hình |
|---|---|---|
| [Gói generic binary](https://www.rabbitmq.com/docs/install-generic-unix) | `$RABBITMQ_HOME/etc/rabbitmq/` | `$RABBITMQ_HOME/etc/rabbitmq/rabbitmq.conf`, `$RABBITMQ_HOME/etc/rabbitmq/advanced.config` |
| [Debian và Ubuntu](https://www.rabbitmq.com/docs/install-debian) | `/etc/rabbitmq/` | `/etc/rabbitmq/rabbitmq.conf`, `/etc/rabbitmq/advanced.config` |
| [Linux dùng RPM](https://www.rabbitmq.com/docs/install-rpm) | `/etc/rabbitmq/` | `/etc/rabbitmq/rabbitmq.conf`, `/etc/rabbitmq/advanced.config` |
| [Windows](https://www.rabbitmq.com/docs/install-windows) | `%APPDATA%\RabbitMQ\` | `%APPDATA%\RabbitMQ\rabbitmq.conf`, `%APPDATA%\RabbitMQ\advanced.config` |
| [MacOS Homebrew Formula](https://www.rabbitmq.com/docs/install-homebrew) | `${install_prefix}/etc/rabbitmq/`, và tiền tố Homebrew cellar thường là `/usr/local` | `${install_prefix}/etc/rabbitmq/rabbitmq.conf`, `${install_prefix}/etc/rabbitmq/advanced.config` |

Có thể dùng biến môi trường để ghi đè vị trí file cấu hình:

```ini
# overrides primary config file location
RABBITMQ_CONFIG_FILE=/path/to/a/custom/location/rabbitmq.conf

# overrides advanced config file location
RABBITMQ_ADVANCED_CONFIG_FILE=/path/to/a/custom/location/advanced.config

# overrides environment variable file location
RABBITMQ_CONF_ENV_FILE=/path/to/a/custom/location/rabbitmq-env.conf
```

<a id="config-changes-effects"></a>
### Khi nào thay đổi trong file cấu hình có hiệu lực (When Will Configuration File Changes Be Applied)

Thay đổi trong `rabbitmq.conf` và `advanced.config` có hiệu lực sau khi khởi động lại node.

Nếu `rabbitmq-env.conf` chưa tồn tại, có thể tự tạo ở vị trí chỉ định bởi biến `RABBITMQ_CONF_ENV_FILE`. Trên Windows, file này tên là `rabbitmq-env-conf.bat`.

> **Quan trọng (important)**
>
> Người dùng Windows service cần **[cài lại service](#rabbitmq-env-file-windows)** nếu vị trí file cấu hình hoặc bất kỳ giá trị nào trong `rabbitmq-env-conf.bat` thay đổi.
>
> Nếu `rabbitmq-env-conf.bat` hoặc giá trị biến môi trường liên quan nào thay đổi, phải **[cài lại](#rabbitmq-env-file-windows)** service thì thay đổi mới có hiệu lực.

Để các biến môi trường khác dùng được với Windows service, hãy định nghĩa chúng là biến môi trường toàn hệ thống.

Nếu `rabbitmq-env-conf.bat` hoặc giá trị biến môi trường liên quan nào thay đổi, phải **[cài lại](#rabbitmq-env-file-windows)** service thì thay đổi mới có hiệu lực.

Với việc tự động hóa triển khai, điều này nghĩa là các biến môi trường như `RABBITMQ_BASE` và `RABBITMQ_CONFIG_FILE` lý tưởng nên được đặt trước khi cài RabbitMQ. Cách này giúp tránh nhầm lẫn không cần thiết và tránh phải cài lại Windows service.

<a id="verify-configuration-effective-configuration"></a>
### Cách xem và xác minh cấu hình có hiệu lực của node đang chạy (How to Inspect and Verify Effective Configuration of a Running Node)

Có thể in cấu hình có hiệu lực (giá trị người dùng cung cấp từ mọi file cấu hình, gộp vào giá trị mặc định) bằng lệnh [rabbitmq-diagnostics environment](https://www.rabbitmq.com/docs/man/rabbitmq-diagnostics.8):

```bash
# inspect effective configuration on a node
rabbitmq-diagnostics environment
```

Để kiểm tra cấu hình có hiệu lực của một node cụ thể, kể cả node chạy ở xa, dùng tùy chọn `-n` (viết tắt của `--node`):

```bash
rabbitmq-diagnostics environment -n [node name]
```

Lệnh trên in cấu hình được áp dụng của mọi ứng dụng (RabbitMQ, plugin, thư viện) chạy trên node. Cấu hình có hiệu lực được tính qua các bước sau:

 * `rabbitmq.conf` được chuyển sang định dạng cấu hình (nâng cao) dùng nội bộ. Cấu hình này được gộp vào giá trị mặc định
 * `advanced.config` được nạp nếu có, và gộp vào kết quả của bước trên

Nên xác minh cấu hình có hiệu lực cùng với [vị trí file cấu hình](#verify-configuration-config-file-location). Hai bước này kết hợp giúp nhanh chóng khoanh vùng phần lớn lỗi cấu hình thường gặp.

<a id="erlang-term-config-file"></a>
### File rabbitmq.config (định dạng cổ điển) (The rabbitmq.config (Classic Format) File)

Trước RabbitMQ 3.7.0, file cấu hình RabbitMQ tên là `rabbitmq.config` và dùng [cùng định dạng Erlang term](http://www.erlang.org/doc/man/config.html) mà `advanced.config` dùng ngày nay. Định dạng đó [vẫn được hỗ trợ](#config-file-formats) để tương thích ngược.

Định dạng cổ điển **bị phản đối (deprecated)**. Hãy ưu tiên [định dạng cấu hình mới](#config-file) trong `rabbitmq.conf`, kèm file `advanced.config` khi cần.

Để dùng file cấu hình theo định dạng cổ điển, export `RABBITMQ_CONFIG_FILE` trỏ tới file có đuôi `.config`. Đuôi file này báo cho RabbitMQ biết cần xử lý file theo định dạng cổ điển.

[Một file cấu hình mẫu](https://github.com/rabbitmq/rabbitmq-server/blob/v3.7.x/deps/rabbit/docs/rabbitmq.config.example) tên `rabbitmq.config.example` có ví dụ cho phần lớn mục cấu hình theo định dạng cổ điển.

Để ghi đè vị trí file cấu hình chính của RabbitMQ, dùng [biến môi trường](#customise-environment) `RABBITMQ_CONFIG_FILE`. Dùng đuôi file `.config` cho định dạng cổ điển.

Chỉ nên dùng định dạng cổ điển cho [file advanced.config](#advanced-config-file) và các thiết lập không thể cấu hình bằng [file cấu hình kiểu ini](#config-file).

<a id="example-config"></a>
### Các file cấu hình mẫu (Example Configuration Files)

Repository mã nguồn của server RabbitMQ có ví dụ cho các file cấu hình:

 * [rabbitmq.conf.example](https://github.com/rabbitmq/rabbitmq-server/blob/main/deps/rabbit/docs/rabbitmq.conf.example)
 * [advanced.config.example](https://github.com/rabbitmq/rabbitmq-server/blob/main/deps/rabbit/docs/advanced.config.example)

Các file này có ví dụ cho phần lớn khóa cấu hình, kèm giải thích ngắn cho các thiết lập đó. Mọi mục cấu hình trong file mẫu đều được chú thích lại, nên bạn có thể bỏ chú thích những gì cần. Lưu ý rằng file mẫu chỉ để làm ví dụ, không nên coi là khuyến nghị chung.

Ở phần lớn bản phân phối, file mẫu được đặt cùng vị trí với nơi đặt file thật (xem ở trên). Trên các bản phân phối Debian và RPM, chính sách cấm làm vậy; thay vào đó, tìm file lần lượt ở `/usr/share/doc/rabbitmq-server/` hoặc `/usr/share/doc/rabbitmq-server-{phiên bản}/`.

<a id="config-items"></a>
### Các biến của server lõi cấu hình được trong rabbitmq.conf (Core Server Variables Configurable in rabbitmq.conf)

Đây là các biến thường gặp nhất. Danh sách chưa đầy đủ, vì một số thiết lập khá hiếm gặp.

**`listeners.tcp`**: cổng hoặc cặp hostname/cổng để lắng nghe connection AMQP 0-9-1 và AMQP 1.0 "thường" (không có [TLS](../06-networking/06-02-ssl.md)). Listener cũng có thể bind với một [Unix domain socket](../06-networking/06-01-networking.md#unix-domain-socket). Xem chi tiết và ví dụ ở [hướng dẫn về mạng](../06-networking/06-01-networking.md). Mặc định:

```ini
listeners.tcp.default = 5672
```

**`listeners.ssl`**: cổng hoặc cặp hostname/cổng để lắng nghe connection AMQP 0-9-1 và AMQP 1.0 có TLS. Xem chi tiết và ví dụ ở [hướng dẫn TLS](../06-networking/06-02-ssl.md). Mặc định: `none` (không đặt).

**`ssl_options`**: cấu hình TLS. Xem [hướng dẫn TLS](../06-networking/06-02-ssl.md#enabling-tls). Mặc định:

```ini
ssl_options = none
```

**`num_acceptors.tcp`**: số Erlang process sẽ nhận connection cho các listener TCP. Mặc định:

```ini
num_acceptors.tcp = 10
```

**`num_acceptors.ssl`**: số Erlang process sẽ nhận connection TLS từ client. Mặc định:

```ini
num_acceptors.ssl = 10
```

**`distribution.listener.interface`**: điều khiển giao diện mạng dùng để giao tiếp với các thành viên khác của cluster và công cụ CLI. Mặc định:

```ini
distribution.listener.interface = 0.0.0.0
```

**`distribution.listener.port_range.min`**: cận dưới của dải cổng server dùng để giao tiếp với các thành viên khác của cluster và công cụ CLI. Mặc định:

```ini
distribution.listener.port_range.min = 25672
```

**`distribution.listener.port_range.max`**: cận trên của dải cổng server dùng để giao tiếp với các thành viên khác của cluster và công cụ CLI. Mặc định:

```ini
distribution.listener.port_range.max = 25672
```

**`handshake_timeout`**: thời gian tối đa cho handshake AMQP 0-9-1 (sau khi kết nối socket và handshake TLS), tính bằng mili giây. Mặc định:

```ini
handshake_timeout = 10000
```

**`ssl_handshake_timeout`**: timeout của handshake TLS, tính bằng mili giây. Mặc định:

```ini
ssl_handshake_timeout = 5000
```

**`vm_memory_high_watermark`**: ngưỡng bộ nhớ mà tại đó điều khiển luồng được kích hoạt. Có thể là giá trị tuyệt đối hoặc tương đối so với lượng RAM mà hệ điều hành có:

```ini
vm_memory_high_watermark.relative = 0.7
```

```ini
vm_memory_high_watermark.absolute = 2GB
```

Xem tài liệu về [điều khiển luồng theo bộ nhớ](../08-resource-management/08-04-memory.md) và [cảnh báo](../08-resource-management/08-03-alarms.md). Mặc định:

```ini
vm_memory_high_watermark.relative = 0.6
```

**`vm_memory_calculation_strategy`**: chiến lược báo cáo mức dùng bộ nhớ. Có thể là một trong các giá trị sau:

 * `allocated`: dùng thống kê của bộ cấp phát bộ nhớ Erlang
 * `rss`: dùng báo cáo bộ nhớ RSS của hệ điều hành. Cách này dùng phương tiện riêng của từng hệ điều hành và có thể khởi động các process con sống ngắn.
 * `legacy`: dùng cách báo cáo bộ nhớ cũ (lượng bộ nhớ được coi là runtime đang dùng). Chiến lược này khá thiếu chính xác.
 * `erlang`: giống `legacy`, giữ lại để tương thích ngược

Mặc định:

```ini
vm_memory_calculation_strategy = rss
```

**`total_memory_available_override_value`**: cho phép ghi đè tổng lượng bộ nhớ có sẵn, thay vì suy ra từ môi trường bằng phương tiện riêng của hệ điều hành. Chỉ nên dùng khi lượng RAM tối đa thực sự mà node có không khớp với giá trị node suy ra, ví dụ do container hoặc ràng buộc tương tự mà node không thể biết. Giá trị có thể là số nguyên byte hoặc theo đơn vị thông tin (ví dụ `8GB`). Ví dụ, khi đặt là 4 GB, node sẽ tin rằng nó đang chạy trên máy có 4 GB RAM. Mặc định: `undefined` (không đặt hoặc không dùng).

**`disk_free_limit`**: giới hạn dung lượng trống của phân vùng đĩa mà RabbitMQ lưu dữ liệu. Khi dung lượng đĩa còn trống xuống dưới giới hạn này, điều khiển luồng được kích hoạt. Có thể đặt giá trị tương đối so với tổng lượng RAM, hoặc giá trị tuyệt đối theo byte hay theo đơn vị thông tin (ví dụ `50MB` hoặc `5GB`):

```ini
disk_free_limit.absolute = 2GB
```

Theo mặc định, dung lượng đĩa trống phải lớn hơn 50MB. Phải xem lại giá trị này cho [môi trường production](../09-operations/09-04-production-checklist.md). Xem tài liệu về [cảnh báo đĩa](../08-resource-management/08-05-disk-alarms.md). Mặc định:

```ini
disk_free_limit.absolute = 50MB
```

**`queue_leader_locator`**: điều khiển [chiến lược chọn node](../07-clustering/07-01-clustering.md#replica-placement) chứa replica leader của queue hoặc stream mới khai báo.

**`log.file.level`**: điều khiển độ chi tiết của log. Giá trị là danh sách các cặp nhóm sự kiện log và mức log. Mức có thể là `error` (chỉ ghi log lỗi), `warning` (chỉ ghi lỗi và cảnh báo), `info` (ghi lỗi, cảnh báo và thông tin) hoặc `debug` (ghi lỗi, cảnh báo, thông tin và thông điệp gỡ lỗi). Mặc định:

```ini
log.file.level = info
```

**`session_max_per_connection`**: số session AMQP 1.0 tối đa có thể hoạt động đồng thời trên một connection AMQP 1.0. Mặc định: `64`. Nhỏ nhất: `1`. Lớn nhất: `65535`.

**`link_max_per_session`**: số link AMQP 1.0 tối đa có thể hoạt động đồng thời trên một session AMQP 1.0. Mặc định: `256`. Nhỏ nhất: `1`. Lớn nhất: `4294967295`.

**`max_channels_per_connection`**: số channel tối đa được phép thương lượng với client (`channel_max` là tên gọi khác được hỗ trợ), không tính channel đặc biệt số 0 dùng trong giao thức. Đặt là 0 nghĩa là "không giới hạn", một giá trị nguy hiểm vì ứng dụng đôi khi bị rò rỉ channel. Dùng nhiều channel hơn làm tăng mức dùng bộ nhớ của broker. Mặc định:

```ini
max_channels_per_connection = 2047
```

**`channel_operation_timeout`**: timeout của thao tác channel, tính bằng mili giây (dùng nội bộ, không đưa trực tiếp ra cho client do khác biệt và hạn chế của giao thức nhắn tin). Mặc định:

```ini
channel_operation_timeout = 15000
```

**`max_message_size`**: kích thước payload lớn nhất được phép của message, tính bằng byte. Message lớn hơn bị từ chối bằng một exception channel phù hợp. Mặc định: `16777216`. Lớn nhất: `536870912`.

**`heartbeat`**: giá trị heartbeat timeout mà server đề xuất khi thương lượng tham số connection. Nếu cả hai đầu đặt là 0, heartbeat bị tắt (không khuyến nghị). Xem chi tiết ở [hướng dẫn về heartbeat](../../how-to-use-rabbitmq/07-protocols/07-04-heartbeats.md). Mặc định:

```ini
heartbeat = 60
```

**`default_vhost`**: virtual host được tạo khi RabbitMQ tạo cơ sở dữ liệu mới từ đầu. Exchange `amq.rabbitmq.log` sẽ nằm trong virtual host này. Mặc định:

```ini
default_vhost = /
```

**`default_user`**: tên user được tạo khi RabbitMQ tạo cơ sở dữ liệu mới từ đầu. Mặc định:

```ini
default_user = guest
```

**`default_pass`**: mật khẩu của user mặc định. Mặc định:

```ini
default_pass = guest
```

**`default_user_tags`**: tag của user mặc định. Mặc định:

```ini
default_user_tags.administrator = true
```

**`default_permissions`**: [quyền](../03-authentication-and-authorization/03-00-access-control.md) gán cho user mặc định khi tạo. Mặc định:

```ini
default_permissions.configure = .*
default_permissions.read = .*
default_permissions.write = .*
```

**`loopback_users`**: danh sách user chỉ được phép kết nối tới broker qua giao diện loopback (tức `localhost`). Để cho phép user mặc định `guest` kết nối từ xa (một cách làm [không phù hợp cho production](../09-operations/09-04-production-checklist.md) về mặt bảo mật), đặt là `none`:

```ini
# awful security practice,
# consider creating a new
# user with secure generated credentials!
loopback_users = none
```

Để giới hạn một user khác chỉ kết nối từ localhost, làm như sau (`monitoring` là tên user):

```ini
loopback_users.monitoring = true
```

Mặc định:

```ini
# guest uses well known
# credentials and can only
# log in from localhost
# by default
loopback_users.guest = true
```

**`cluster_formation.classic_config.nodes`**: danh sách node cần liên lạc của backend [phát hiện node](../07-clustering/07-02-cluster-formation.md) cổ điển. Ví dụ, để lập cluster với các node `rabbit@hostname1` và `rabbit@hostname2` khi khởi động lần đầu:

```ini
cluster_formation.classic_config.nodes.1 = rabbit@hostname1
cluster_formation.classic_config.nodes.2 = rabbit@hostname2
```

Mặc định: `none` (không đặt).

**`collect_statistics`**: chế độ thu thập thống kê. Chủ yếu liên quan tới management plugin. Các lựa chọn là:

 * `none` (không phát sự kiện thống kê)
 * `coarse` (phát thống kê theo từng queue / channel / connection)
 * `fine` (phát thêm thống kê theo từng message)

Mặc định:

```ini
collect_statistics = none
```

**`collect_statistics_interval`**: khoảng thời gian thu thập thống kê, tính bằng mili giây. Chủ yếu liên quan tới [management plugin](../../how-to-use-rabbitmq/06-plugins/06-01-management.md#statistics-interval). Mặc định:

```ini
collect_statistics_interval = 5000
```

**`management.db_cache_multiplier`**: ảnh hưởng tới thời gian [management plugin](../../how-to-use-rabbitmq/06-plugins/06-01-management.md#statistics-interval) lưu cache các truy vấn quản trị tốn kém, như liệt kê queue. Cache nhân thời gian chạy của truy vấn gần nhất với giá trị này và lưu kết quả trong khoảng thời gian tính được. Mặc định:

```ini
management.db_cache_multiplier = 5
```

**`auth_mechanisms`**: [các cơ chế xác thực SASL](../03-authentication-and-authorization/03-18-authentication.md) đưa ra cho client. Mặc định:

```ini
# see the Access Control guide to learn more
auth_mechanisms.1 = PLAIN
auth_mechanisms.2 = AMQPLAIN
# see the Access Control and Deployment Guidelines guides to learn more
auth_mechanisms.3 = ANONYMOUS
```

**`auth_backends`**: danh sách [backend xác thực và phân quyền](../03-authentication-and-authorization/03-00-access-control.md) cần dùng. Xem chi tiết và ví dụ ở [hướng dẫn kiểm soát truy cập](../03-authentication-and-authorization/03-00-access-control.md). Các cơ sở dữ liệu khác ngoài `rabbit_auth_backend_internal` có qua [plugin](../../how-to-use-rabbitmq/06-plugins/06-00-plugins.md). Mặc định: `auth_backends.1 = internal`.

**`reverse_dns_lookups`**: đặt là `true` để RabbitMQ tra cứu DNS ngược cho connection client, và hiển thị thông tin đó qua `rabbitmqctl` và management plugin. Mặc định: `reverse_dns_lookups = false`.

**`delegate_count`**: số delegate process dùng cho giao tiếp trong cluster. Trên máy có rất nhiều nhân CPU và thuộc một cluster, bạn có thể muốn tăng giá trị này. Mặc định: `delegate_count = 16`.

**`tcp_listen_options`**: các tùy chọn socket mặc định. Bạn có thể muốn thay đổi chúng khi xử lý sự cố mạng. Mặc định:

```ini
tcp_listen_options.backlog = 128
tcp_listen_options.nodelay = true
tcp_listen_options.linger.on = true
tcp_listen_options.linger.timeout = 0
```

```ini
tcp_listen_options.exit_on_close = false
```

Đặt `tcp_listen_options.exit_on_close` là `true` để RabbitMQ cố đóng ngay socket TCP khi client ngắt kết nối. Lưu ý rằng điều này không bảo đảm kernel giải phóng ngay tài nguyên socket TCP.

```ini
tcp_listen_options.keepalive = false
```

Đặt `tcp_listen_options.keepalive` là `true` để bật [TCP keepalive](../06-networking/06-01-networking.md#tcp-keepalives).

**`cluster_partition_handling`**: không còn tác dụng. Xem [hướng dẫn về phân vùng mạng](../07-clustering/07-03-partitions.md) để biết thêm.

**`cluster_keepalive_interval`**: bao lâu các node gửi thông điệp keepalive tới các node khác một lần (tính bằng mili giây). Lưu ý rằng thiết lập này không giống [`net_ticktime`](../06-networking/06-05-nettick.md); lỡ thông điệp keepalive không khiến node bị coi là đã chết. Mặc định:

```ini
cluster_keepalive_interval = 10000
```

**`queue_index_embed_msgs_below`**: kích thước message tính bằng byte, dưới mức đó message được nhúng thẳng vào queue index. Nên đọc tài liệu về [tinh chỉnh phần lưu trữ](../09-operations/09-03-persistence-conf.md) trước khi thay đổi. Mặc định:

```ini
queue_index_embed_msgs_below = 4096
```

**`queue_leader_locator`**: chiến lược chọn vị trí leader của queue. Các chiến lược có sẵn là `balanced` và `client-local`. Mặc định:

```ini
queue_leader_locator = client-local
```

**`proxy_protocol`**: nếu đặt là `true`, RabbitMQ chờ nhận header [proxy protocol](http://www.haproxy.org/download/3.1/doc/proxy-protocol.txt) trước tiên khi một connection AMQP được mở. Điều này đòi hỏi thiết lập một reverse proxy tuân theo proxy protocol (ví dụ [HAproxy](http://www.haproxy.org/download/3.1/doc/proxy-protocol.txt) hoặc [AWS ELB](http://docs.aws.amazon.com/elasticloadbalancing/latest/classic/enable-proxy-protocol.html)) đứng trước RabbitMQ. Client không thể kết nối trực tiếp tới RabbitMQ khi proxy protocol được bật, nên mọi connection phải đi qua reverse proxy. Xem [hướng dẫn về mạng](../06-networking/06-01-networking.md#proxy-protocol) để biết thêm. Mặc định:

```ini
proxy_protocol = false
```

**`cluster_name`**: tên cluster do người vận hành đặt. Tên này dùng để nhận diện cluster, và được Federation và Shovel plugin dùng để ghi lại nguồn gốc hoặc đường đi của message được chuyển. Có thể đặt là chuỗi bất kỳ giúp nhận diện cluster (ví dụ `london`). Client AMQP 0-9-1 xem được tên này trong map thuộc tính của server. Mặc định: tên được suy ra từ node đầu tiên (seed) trong cluster.

**`node_tags`**: map các tag tùy chọn của node (cặp khóa-giá trị).

Các thiết lập sau chỉ đặt được trong [file cấu hình nâng cao](#advanced-config-file), dưới phần `rabbit`.

**`backing_queue_module`**: module hiện thực phần nội dung của queue. Mặc định:

```erlang
{rabbit, [
{backing_queue_module, rabbit_variable_queue}
]}
```

**`msg_store_file_size_limit`**: kích thước file segment của message store. Thay đổi giá trị này cho node đã có cơ sở dữ liệu (đã khởi tạo) là nguy hiểm và có thể gây mất dữ liệu! Mặc định: `16777216`

```erlang
{rabbit, [
%% Changing this for a node
%% with an existing (initialised) database is dangerous and can
%% lead to data loss!
{msg_store_file_size_limit, 16777216}
]}
```

**`trace_vhosts`**: được [tracer](../../how-to-monitor-rabbitmq/03-firehose.md) dùng nội bộ. Không nên thay đổi. Mặc định:

```erlang
{rabbit, [
{trace_vhosts, []}
]}
```

**`queue_index_max_journal_entries`**: sau bao nhiêu mục nhật ký của queue index thì chúng được đẩy xuống đĩa. Mặc định:

```erlang
{rabbit, [
{queue_index_max_journal_entries, 32768}
]}
```

Một số [plugin](../../how-to-use-rabbitmq/06-plugins/06-00-plugins.md) có sẵn trong RabbitMQ có hướng dẫn riêng trình bày cấu hình plugin:

 * [rabbitmq_management](../../how-to-use-rabbitmq/06-plugins/06-01-management.md#configuration)
 * [rabbitmq_management_agent](../../how-to-use-rabbitmq/06-plugins/06-01-management.md#configuration)
 * [rabbitmq_stomp](../../how-to-use-rabbitmq/06-plugins/06-09-stomp.md)
 * [rabbitmq_mqtt](../../how-to-use-rabbitmq/06-plugins/06-11-mqtt.md)
 * [rabbitmq_shovel](../../how-to-use-rabbitmq/06-plugins/06-06-shovel.md)
 * [rabbitmq_federation](../../how-to-use-rabbitmq/06-plugins/06-02-federation.md)
 * [rabbitmq_auth_backend_ldap](../03-authentication-and-authorization/03-14-ldap.md)
 * [rabbitmq_auth_backend_oauth](../03-authentication-and-authorization/03-02-oauth2.md#variables-configurable)

<a id="cluster-and-node-metadata"></a>
## Metadata của cluster và node (Cluster and Node Metadata)

### Tên cluster (Cluster Name)

Theo mặc định, tên cluster là tên của node đầu tiên trong cluster.

Có thể ghi đè trong `rabbitmq.conf`:

```ini
cluster_name = americas.ca.1
```

RabbitMQ hiển thị giá trị này trong [management UI](../../how-to-use-rabbitmq/06-plugins/06-01-management.md).

Cũng có thể xem bằng cách [liệt kê global runtime parameter](../04-policies-and-parameters/04-02-parameters.md) và [endpoint HTTP API](https://www.rabbitmq.com/docs/http-api-reference) `GET /api/global-parameters/cluster_name`.

### Tag của cluster (Cluster Tags)

Tag của cluster là các cặp khóa-giá trị tùy ý mô tả cluster. Người vận hành có thể dùng chúng để gắn thông tin riêng của từng lần triển khai.

Có thể cấu hình tag của cluster bằng `rabbitmq.conf`:

```ini
cluster_tags.series = 4.1.x

cluster_tags.purpose = iot_ingress
cluster_tags.region = ca-central-1
cluster_tags.environment = production
```

Để lấy danh sách tag, hãy liệt kê [global runtime parameter](../04-policies-and-parameters/04-02-parameters.md), lấy global runtime parameter tên `cluster_tags`, hoặc dùng lệnh `show overview` của [`rabbitmqadmin` v2](../01-cli/01-01-management-cli.md).

> *Ghi chú của người dịch:* trang gốc viết nhầm lệnh thành `snow overview`.

**rabbitmqadmin v2**

```bash
rabbitmqadmin show overview
```

**bash**

```bash
# lists global (virtual-host-independent) runtime parameters
rabbitmqctl list_global_parameters
```

**PowerShell**

```PowerShell
# lists global (virtual-host-independent) runtime parameters
rabbitmqctl.bat list_global_parameters
```

**HTTP API**

```ini
GET /api/global-parameters

GET /api/global-parameters/cluster_tags
```

<a id="node-tags"></a>
### Tag của node (Node Tags)

Tương tự tag của cluster, có thể cấu hình trước tag của node qua `rabbitmq.conf`:

```ini
node_tags.series = 4.1.x

node_tags.purpose = iot_ingress
node_tags.region = ca-central-1
node_tags.environment = production
```

Có thể xem tag của node bằng công cụ CLI và [HTTP API](https://www.rabbitmq.com/docs/http-api-reference).

**rabbitmqadmin v2**

```bash
rabbitmqadmin show overview
```

**bash**

```bash
rabbitmq-diagnostics status
```

**PowerShell**

```PowerShell
rabbitmq-diagnostics.bat status
```

**HTTP API**

```ini
GET /api/overview
```

<a id="configuration-encryption"></a>
## Mã hóa giá trị cấu hình (Configuration Value Encryption)

Có thể mã hóa các mục nhạy cảm trong `advanced.config` và một số mục trong `rabbitmq.conf` (ví dụ mật khẩu, URL chứa thông tin đăng nhập). Node RabbitMQ sẽ giải mã các mục này khi khởi động.

> **Mẹo (tip)**
>
> Mục cấu hình được mã hóa không làm cho hệ thống an toàn tuyệt đối.
>
> Dù vậy, chúng giúp các bản triển khai RabbitMQ tuân thủ quy định ở nhiều quốc gia, yêu cầu dữ liệu nhạy cảm không được xuất hiện dưới dạng văn bản thuần trong file cấu hình.

Để dùng giá trị mã hóa, cần làm vài bước:

1. Tạo một passphrase duy nhất
2. Mã hóa giá trị bằng `rabbitmqctl encrypt_conf_value` (cho `rabbitmq.conf`) hoặc `rabbitmqctl encode` (cho `advanced.config`)
3. Đưa giá trị do CLI tạo ra vào `rabbitmq.conf` hoặc `advanced.config`
4. Chỉ định passphrase giải mã mục cấu hình trong `advanced.config`

<a id="configuration-encryption-encode-value"></a>
### Mã hóa giá trị bằng công cụ CLI (Encrypting Values Using CLI Tools)

#### Dùng `rabbitmqctl encrypt_conf_value` cho `rabbitmq.conf` (With `rabbitmqctl encrypt_conf_value` for `rabbitmq.conf`)

Dùng [rabbitmqctl](../01-cli/01-00-cli.md) và lệnh `encrypt_conf_value` để mã hóa các giá trị sẽ dùng trong `rabbitmq.conf`:

**bash**

```bash
# <<"guest">> here is a value to encode, as an Erlang binary,
# to which many rabbitmq.conf string values are translated
rabbitmqctl -s encrypt_conf_value '<<"guest">>' mypassphrase
# => encrypted:3sPKxdusdbENvruAtF+Qtr71cEnZwE7nG/uqiakPyzEJsycJlyAKOKq4TSq2kDrl

# "amqp://fred:secret@host1.domain/my_vhost" here is a value to encode, provided as an Erlang string,
# to which some rabbitmq.conf string values are translated
rabbitmqctl -s encrypt_conf_value '"amqp://fred:secret@host1.domain/my_vhost"' "mypassphrase"
#  => encrypted:3sPKxdusdbENvruAtF+Qtr71cEnZwE7nG/uqiakPyzEJsycJlyAKOKq4TSq2kDrl
```

**PowerShell**

```PowerShell
# <<"guest">> here is a value to encode, as an Erlang binary,
# to which many rabbitmq.conf string values are translated
rabbitmqctl.bat -s encrypt "<<""guest"">>" mypassphrase
# => encrypted:3sPKxdusdbENvruAtF+Qtr71cEnZwE7nG/uqiakPyzEJsycJlyAKOKq4TSq2kDrl

# "amqp://fred:secret@host1.domain/my_vhost" here is a value to encode, provided as an Erlang string,
# to which some rabbitmq.conf string values are translated
rabbitmqctl.bat -s encrypt '"amqp://fred:secret@host1.domain/my_vhost"' "mypassphrase"
#  => encrypted:3sPKxdusdbENvruAtF+Qtr71cEnZwE7nG/uqiakPyzEJsycJlyAKOKq4TSq2kDrl
```

#### Dùng `rabbitmqctl encode` cho `advanced.config` (With `rabbitmqctl encode` for `advanced.config`)

Dùng [rabbitmqctl](../01-cli/01-00-cli.md) và lệnh `encode` để mã hóa các giá trị sẽ dùng trong `advanced.config`:

**bash**

```bash
# <<"guest">> here is a value to encode, as an Erlang binary,
# as it would have appeared in advanced.config
rabbitmqctl encode '<<"guest">>' mypassphrase
# => {encrypted,<<"... long encrypted value...">>}

# "amqp://fred:secret@host1.domain/my_vhost" here is a value to encode, provided as an Erlang string,
# as it would have appeared in advanced.config
rabbitmqctl encode '"amqp://fred:secret@host1.domain/my_vhost"' "mypassphrase"
# => {encrypted,<<"... long encrypted value...">>}
```

**PowerShell**

```PowerShell
# <<"guest">> here is a value to encode, as an Erlang binary,
# as it would have appeared in advanced.config
rabbitmqctl.bat encode "<<""guest"">>" mypassphrase
# => {encrypted,<<"... long encrypted value...">>}

# "amqp://fred:secret@host1.domain/my_vhost" here is a value to encode, provided as an Erlang string,
# as it would have appeared in advanced.config
rabbitmqctl.bat encode '"amqp://fred:secret@host1.domain/my_vhost"' "mypassphrase"
# => {encrypted,<<"... long encrypted value...">>}
```

### Giá trị mã hóa trong `rabbitmq.conf` (Encrypted Values in `rabbitmq.conf`)

Trong `rabbitmq.conf`, giá trị của một số khóa có thể có tiền tố `encrypted`, ví dụ: `encrypted:3sPKxdusd`.

Các khóa đó là:

 * `anonymous_login_pass`
 * `auth_ldap.ssl_options.password`
 * `cluster_formation.aws.secret_key`
 * `cluster_formation.consul.acl_token`
 * `cluster_formation.consul.ssl_options.password`
 * `cluster_formation.etcd.password`
 * `cluster_formation.etcd.ssl_options.password`
 * `default_pass`
 * `default_user.$username.password`
 * `definitions.https.url`
 * `definitions.tls.password`
 * `management.oauth_client_secret`
 * `management.oauth_resource_servers.$name.oauth_client_secret`
 * `prometheus.ssl.password`
 * `ssl_options.password`
 * `stomp.default_pass`
 * `tracing.password`

Các khóa khác không hỗ trợ giá trị dạng `encrypted:{value}`.

Để mã hóa một giá trị dùng trong `rabbitmq.conf`, dùng `rabbitmqctl -s encrypt_conf_value`:

**bash**

```bash
# <<"guest">> here is a value to encode, as an Erlang binary,
# to which many rabbitmq.conf string values are translated
rabbitmqctl -s encrypt_conf_value '<<"guest">>' mypassphrase
# => encrypted:3sPKxdusdbENvruAtF+Qtr71cEnZwE7nG/uqiakPyzEJsycJlyAKOKq4TSq2kDrl

# "amqp://fred:secret@host1.domain/my_vhost" here is a value to encode, provided as an Erlang string,
# to which some rabbitmq.conf string values are translated
rabbitmqctl -s encrypt_conf_value '"amqp://fred:secret@host1.domain/my_vhost"' "mypassphrase"
#  => encrypted:3sPKxdusdbENvruAtF+Qtr71cEnZwE7nG/uqiakPyzEJsycJlyAKOKq4TSq2kDrl
```

**PowerShell**

```PowerShell
# <<"guest">> here is a value to encode, as an Erlang binary,
# as it would have appeared in advanced.config
rabbitmqctl.bat encode "<<""guest"">>" mypassphrase
# => {encrypted,<<"... long encrypted value...">>}

# "amqp://fred:secret@host1.domain/my_vhost" here is a value to encode, provided as an Erlang string,
# as it would have appeared in advanced.config
rabbitmqctl.bat encode '"amqp://fred:secret@host1.domain/my_vhost"' "mypassphrase"
# => {encrypted,<<"... long encrypted value...">>}
```

#### Chỉ định passphrase cho bộ giải mã (Specifying a Passphrase for the Decoder)

Khi các giá trị trong `rabbitmq.conf` được mã hóa, passphrase vẫn được cấu hình trong `advanced.config`:

```erlang
[
  {rabbit, [
      {config_entry_decoder, [
             {passphrase, <<"mypassphrase">>}
         ]}
    ]}
].
```

### Chuyển từ `advanced.config` sang `rabbitmq.conf` (Migrating From `advanced.config` to `rabbitmq.conf`)

Có thể chuyển các giá trị ban đầu được mã hóa để dùng trong `advanced.config` sang `rabbitmq.conf`.

`rabbitmqctl encode` tạo ra các cặp `{encrypted, Value}` cho `advanced.config`. Phải chuyển chúng sang định dạng đơn giản hơn để dùng trong `rabbitmq.conf`.

Ví dụ, nếu `rabbitmqctl encode` cho ra kết quả sau:

```erl
{encrypted, <<"P1Vbf81vsU3QogIxSDlllHcsj+23Wy9vp9/Eyl14NRROqHjJRKdwsShyWqMSESMF">>}
```

thì phải khai báo giá trị này trong `rabbitmq.conf` như sau:

```ini
default_user     = guest
# An equivalent of {encrypted, <<"P1Vbf81vsU3QogIxSDlllHcsj+23Wy9vp9/Eyl14NRROqHjJRKdwsShyWqMSESMF">>}
# in advanced.config
default_pass     = encrypted:P1Vbf81vsU3QogIxSDlllHcsj+23Wy9vp9/Eyl14NRROqHjJRKdwsShyWqMSESMF
```

### Giá trị mã hóa trong `advanced.config` (Encrypted Values in `advanced.config`)

Đây là ví dụ file cấu hình có mật khẩu đã mã hóa cho user mặc định:

```erlang
[
  {rabbit, [
      {default_user, <<"guest">>},
      {default_pass,
        {encrypted,
         <<"cPAymwqmMnbPXXRVqVzpxJdrS8mHEKuo2V+3vt1u/fymexD9oztQ2G/oJ4PAaSb2c5N/hRJ2aqP/X0VAfx8xOQ==">>
        }
      },
      {config_entry_decoder, [
             {passphrase, <<"mypassphrase">>}
         ]}
    ]}
].
```

Khóa `config_entry_decoder.passphrase` điều khiển passphrase mà RabbitMQ dùng để giải mã các giá trị đã mã hóa.

Không nhất thiết phải ghi cứng passphrase trong file cấu hình, có thể để nó trong một file riêng:

```erlang
[
  {rabbit, [
      %% ...
      {config_entry_decoder, [
             {passphrase, {file, "/path/to/passphrase/file"}}
         ]}
    ]}
].
```

RabbitMQ cũng có thể yêu cầu người vận hành nhập passphrase khi khởi động, bằng cách dùng `{passphrase, prompt}`.

<a id="configuration-encryption-decode-value"></a>
### Giải mã giá trị bằng công cụ CLI (Decrypting Values Using CLI Tools)

Dùng lệnh `decode` để giải mã giá trị:

**bash**

```bash
rabbitmqctl decode '{encrypted, <<"...">>}' mypassphrase
# => <<"guest">>
rabbitmqctl decode '{encrypted, <<"...">>}' mypassphrase
# => "amqp://fred:secret@host1.domain/my_vhost"
```

**PowerShell**

```PowerShell
rabbitmqctl.bat decode "{encrypted, <<""..."">>}" "mypassphrase"
# => <<"guest">>
rabbitmqctl.bat decode "{encrypted, <<""..."">>}" "mypassphrase"
# => "amqp://fred:secret@host1.domain/my_vhost"
```

Có thể mã hóa các giá trị thuộc nhiều kiểu khác nhau.

Ví dụ trên mã hóa cả binary (`<<"guest">>`) lẫn chuỗi (`"amqp://fred:secret@host1.domain/my_vhost"`).

<a id="configuration-encryption-settings"></a>
### Thiết lập mã hóa: cipher, hàm băm, số vòng lặp (Encryption Settings: Cipher, Hashing Function, Number of Iterations)

Cơ chế mã hóa dùng PBKDF2 để tạo khóa dẫn xuất từ passphrase. Hàm băm mặc định là SHA512 và số vòng lặp mặc định là 1000. Cipher mặc định là AES 256 CBC.

Có thể thay đổi các giá trị mặc định này trong file cấu hình:

```erlang
[
  {rabbit, [
      ...
      {config_entry_decoder, [
             {passphrase, "mypassphrase"},
             {cipher, blowfish_cfb64},
             {hash, sha256},
             {iterations, 10000}
         ]}
    ]}
].
```

Nếu ghi đè giá trị nào, phải dùng giá trị tương ứng khi mã hóa bằng [công cụ CLI](../01-cli/01-00-cli.md):

**bash**

```bash
# --cipher, --hash and --iterations must match their counterparts un `config_entry_decoder`
# in `advanced.config`
rabbitmqctl encode --cipher blowfish_cfb64 --hash sha256 --iterations 10000 \
                     '<<"guest">>' mypassphrase
```

**PowerShell**

```PowerShell
# --cipher, --hash and --iterations must match their counterparts un `config_entry_decoder`
# in `advanced.config`
rabbitmqctl.bat encode --cipher blowfish_cfb64 --hash sha256 --iterations 10000 \
                       "<<""guest"">>" mypassphrase
```

<a id="customise-environment"></a>
## Cấu hình bằng biến môi trường (Configuration Using Environment Variables)

Có thể cấu hình một số tham số của server bằng biến môi trường: [tên node](../01-cli/01-00-cli.md#node-names), [vị trí file cấu hình](#configuration-files) RabbitMQ, [cổng giao tiếp giữa các node](../06-networking/06-01-networking.md#ports), cờ của Erlang VM, v.v.

<a id="directory-and-path-restrictions"></a>
### Hạn chế với tên đường dẫn và thư mục (Path and Directory Name Restrictions)

Một số biến môi trường cấu hình đường dẫn và vị trí (thư mục gốc hoặc thư mục dữ liệu của node, [thư mục nguồn và thư mục giải nén của plugin](../../how-to-use-rabbitmq/06-plugins/06-00-plugins.md), v.v.). Các đường dẫn đó không được chứa một số ký tự:

 * `*` và `?` (trên Linux, macOS, BSD và các hệ thống kiểu UNIX khác)
 * `^` và `!` (trên Windows)
 * `[` và `]`
 * `{` và `}`

Các ký tự trên khiến node không khởi động được hoặc không hoạt động như mong đợi (ví dụ khi giải nén plugin và nạp metadata của chúng).

<a id="environment-env-file-unix"></a>
### Linux, MacOS, BSD (Linux, MacOS, BSD)

Trên các hệ thống dựa trên UNIX (Linux, MacOS và các biến thể BSD), có thể dùng file tên `rabbitmq-env.conf` để định nghĩa các biến môi trường mà broker dùng. Có thể cấu hình [vị trí](#config-location) của nó bằng biến môi trường `RABBITMQ_CONF_ENV_FILE`.

`rabbitmq-env.conf` dùng tên biến môi trường chuẩn nhưng bỏ tiền tố `RABBITMQ_`. Ví dụ, biến `RABBITMQ_CONFIG_FILE` xuất hiện bên dưới là `CONFIG_FILE`, và `RABBITMQ_NODENAME` thành `NODENAME`:

```bash
# Example rabbitmq-env.conf file entries. Note that the variables
# do not have the RABBITMQ_ prefix.
#
# Overrides node name
NODENAME=bunny@myhost

# Specifies new style config file location
CONFIG_FILE=/etc/rabbitmq/rabbitmq.conf

# Specifies advanced config file location
ADVANCED_CONFIG_FILE=/etc/rabbitmq/advanced.config
```

Xem chi tiết ở [trang man của rabbitmq-env.conf](https://www.rabbitmq.com/docs/man/rabbitmq-env.conf.5).

<a id="rabbitmq-env-file-windows"></a>
### Windows (Windows)

Cách dễ nhất để tùy chỉnh tên, cổng hoặc vị trí là cấu hình biến môi trường trong hộp thoại của Windows: Start > Settings > Control Panel > System > Advanced > Environment Variables. Sau đó tạo hoặc sửa tên và giá trị biến hệ thống.

Ngoài ra, có thể dùng file tên `rabbitmq-env-conf.bat` để định nghĩa các biến môi trường mà broker dùng. Có thể cấu hình [vị trí](#config-location) của nó bằng biến môi trường `RABBITMQ_CONF_ENV_FILE`.

> **Quan trọng (important)**
>
> Người dùng Windows service cần **cài lại service** nếu vị trí file cấu hình hoặc bất kỳ giá trị nào trong `rabbitmq-env-conf.bat` thay đổi.
>
> Lúc cài service, các biến sau được xác định giá trị và nhúng vào cấu hình service qua [`erlsrv set -env`](https://www.erlang.org/doc/system/erlsrv_cmd.html):
>
>  * `APPDATA`
>  * `ERL_LIBS`
>  * `ERL_MAX_ETS_TABLES`
>  * `ERL_MAX_PORTS`
>  * `RABBITMQ_BASE`
>  * `RABBITMQ_CONFIG_FILE`
>  * `RABBITMQ_LOG_BASE`
>  * `RABBITMQ_MNESIA_BASE`
>  * `RABBITMQ_NODENAME`

Để các biến môi trường khác dùng được với Windows service, hãy định nghĩa chúng là biến môi trường toàn hệ thống.

Người dùng Windows service cần **cài lại service** nếu vị trí file cấu hình hoặc bất kỳ giá trị nào trong `rabbitmq-env-conf.bat` đã thay đổi. Nếu không, các biến môi trường mà service dùng sẽ không được cập nhật.

Có thể làm việc này bằng bộ cài hoặc trên dòng lệnh với quyền quản trị:

 * Mở một [command prompt có quyền quản trị](https://technet.microsoft.com/en-us/library/cc947813%28v=ws.10%29.aspx)
 * cd vào thư mục sbin trong thư mục cài đặt server RabbitMQ (như `C:\Program Files (x86)\RabbitMQ Server\rabbitmq_server-{version}\sbin`)
 * Chạy `rabbitmq-service.bat stop` để dừng service
 * Chạy `rabbitmq-service.bat remove` để gỡ Windows service (việc này *không* gỡ RabbitMQ hay thư mục dữ liệu của nó)
 * Đặt biến môi trường qua dòng lệnh, tức chạy các lệnh như sau:
   ```PowerShell
   set RABBITMQ_BASE=C:\Data\RabbitMQ
   ```
 * Chạy `rabbitmq-service.bat install`
 * Chạy `rabbitmq-service.bat start`

Cách này khởi động lại node sao cho nó thấy được các thay đổi về biến môi trường và `rabbitmq-env-conf.bat`.

<a id="supported-environment-variables"></a>
## Các biến môi trường RabbitMQ dùng (Environment Variables Used by RabbitMQ)

Mọi biến môi trường RabbitMQ dùng đều có tiền tố `RABBITMQ_` (trừ khi được định nghĩa trong [rabbitmq-env.conf](#environment-env-file-unix) hoặc [rabbitmq-env-conf.bat](#rabbitmq-env-file-windows)).

Biến môi trường đặt trong môi trường shell được ưu tiên hơn biến đặt trong [rabbitmq-env.conf](#environment-env-file-unix) hoặc [rabbitmq-env-conf.bat](#rabbitmq-env-file-windows), và những biến này lại ghi đè giá trị mặc định có sẵn của RabbitMQ.

Bảng dưới đây mô tả các biến môi trường chính có thể dùng để cấu hình RabbitMQ. Các biến khác được trình bày ở [hướng dẫn Vị trí file và thư mục](./02-01-relocate.md).

Với các dòng macOS (Homebrew) bên dưới, tiền tố Homebrew `${install_prefix}` thường là `/usr/local` hoặc `/opt/homebrew`.

| Tên | Mô tả | Mặc định |
|---|---|---|
| RABBITMQ_NODE_IP_ADDRESS | Thay đổi biến này nếu bạn chỉ muốn bind với một giao diện mạng. Có thể thiết lập bind với hai giao diện trở lên trong file cấu hình. | chuỗi rỗng, nghĩa là "bind với mọi giao diện mạng" |
| RABBITMQ_NODE_PORT | Xem [hướng dẫn về mạng](../06-networking/06-01-networking.md) để biết thêm về các cổng mà các phần của RabbitMQ dùng. | 5672 |
| RABBITMQ_DIST_PORT | Cổng dùng cho giao tiếp giữa các node và với công cụ CLI. Bị bỏ qua nếu `rabbitmq.conf` đặt `distribution.listener.port_range.min` hoặc `distribution.listener.port_range.max`. Xem chi tiết ở [Mạng](../06-networking/06-01-networking.md), và [Cấu hình trên Windows](https://www.rabbitmq.com/docs/windows-configuration) cho chi tiết riêng của Windows. | `RABBITMQ_NODE_PORT + 20000` |
| ERL_MAX_PORTS | Giới hạn này tương ứng với [số file handle mở tối đa](../06-networking/06-01-networking.md#open-file-handle-limit) trong kernel. Khi giới hạn của kernel được đặt cao hơn 65536, phải chỉnh `ERL_MAX_PORTS` theo tương ứng. | 65536 |
| ERL_EPMD_ADDRESS | (Các) giao diện mà [epmd](../06-networking/06-01-networking.md#epmd) dùng, một thành phần trong giao tiếp giữa các node và với công cụ CLI. | mọi giao diện có sẵn, cả IPv6 lẫn IPv4 |
| ERL_EPMD_PORT | Cổng mà [epmd](../06-networking/06-01-networking.md#epmd) dùng, một thành phần trong giao tiếp giữa các node và với công cụ CLI. | `4369` |
| RABBITMQ_DISTRIBUTION_BUFFER_SIZE | [Giới hạn kích thước bộ đệm dữ liệu gửi đi](https://erlang.org/doc/man/erl.html#+zdbbl) cho connection giao tiếp giữa các node, tính bằng kilobyte. Không khuyến nghị giá trị thấp hơn 64 MB. | 128000 |
| RABBITMQ_NODENAME | Tên node phải là duy nhất cho mỗi tổ hợp node Erlang và máy. Để chạy nhiều node, xem [hướng dẫn về cluster](../07-clustering/07-01-clustering.md). | **Unix\*:** `rabbit@$HOSTNAME`<br/>**Windows:** `rabbit@%COMPUTERNAME%` |
| RABBITMQ_CONFIG_FILE | Đường dẫn file cấu hình chính của RabbitMQ, ví dụ `/etc/rabbitmq/rabbitmq.conf` hoặc `/data/configuration/rabbitmq.conf` cho định dạng cấu hình mới. Nếu dùng định dạng cổ điển, đuôi file phải là `.config` | **Generic UNIX**: `$RABBITMQ_HOME/etc/rabbitmq/rabbitmq.conf`<br/>**Debian**: `/etc/rabbitmq/rabbitmq.conf`<br/>**RPM**: `/etc/rabbitmq/rabbitmq.conf`<br/>**MacOS (Homebrew)**: `${install_prefix}/etc/rabbitmq/rabbitmq.conf`<br/>**Windows**: `%APPDATA%\RabbitMQ\rabbitmq.conf` |
| RABBITMQ_CONFIG_FILES | Đường dẫn tới thư mục chứa các file cấu hình RabbitMQ theo định dạng mới (.conf). Các file được nạp theo thứ tự bảng chữ cái. Thêm số vào đầu tên mỗi file là cách làm phổ biến. | **Generic UNIX**: `$RABBITMQ_HOME/etc/rabbitmq/conf.d`<br/>**Debian**: `/etc/rabbitmq/conf.d`<br/>**RPM**: `/etc/rabbitmq/conf.d`<br/>**MacOS (Homebrew)**: `${install_prefix}/etc/rabbitmq/conf.d`<br/>**Windows**: `%APPDATA%\RabbitMQ\conf.d` |
| RABBITMQ_ADVANCED_CONFIG_FILE | Đường dẫn file cấu hình RabbitMQ "nâng cao" (dựa trên Erlang term) có đuôi `.config`. Ví dụ `/data/rabbitmq/advanced.config`. | **Generic UNIX**: `$RABBITMQ_HOME/etc/rabbitmq/advanced.config`<br/>**Debian**: `/etc/rabbitmq/advanced.config`<br/>**RPM**: `/etc/rabbitmq/advanced.config`<br/>**MacOS (Homebrew)**: `${install_prefix}/etc/rabbitmq/advanced.config`<br/>**Windows**: `%APPDATA%\RabbitMQ\advanced.config` |
| RABBITMQ_CONF_ENV_FILE | Vị trí file chứa định nghĩa biến môi trường (không có tiền tố `RABBITMQ_`). Lưu ý rằng tên file trên Windows khác với các hệ điều hành khác. | **Gói generic UNIX**: `$RABBITMQ_HOME/etc/rabbitmq/rabbitmq-env.conf`<br/>**Ubuntu và Debian**: `/etc/rabbitmq/rabbitmq-env.conf`<br/>**RPM**: `/etc/rabbitmq/rabbitmq-env.conf`<br/>**MacOS (Homebrew)**: `${install_prefix}/etc/rabbitmq/rabbitmq-env.conf`<br/>**Windows**: `%APPDATA%\RabbitMQ\rabbitmq-env-conf.bat` |
| RABBITMQ_LOG_BASE | Có thể dùng để ghi đè vị trí thư mục file log. | **Gói generic UNIX**: `$RABBITMQ_HOME/var/log/rabbitmq`<br/>Gói **Ubuntu và Debian**: `/var/log/rabbitmq`<br/>**RPM**: `/var/log/rabbitmq`<br/>**MacOS (Homebrew)**: `${install_prefix}/var/log/rabbitmq`<br/>**Windows**: `%APPDATA%\RabbitMQ\log` |
| RABBITMQ_MNESIA_BASE | Thư mục gốc này chứa các thư mục con cho cơ sở dữ liệu node, message store và file trạng thái cluster của server RabbitMQ, mỗi node một thư mục, trừ khi **RABBITMQ_MNESIA_DIR** được đặt tường minh. Điều quan trọng là user có hiệu lực của RabbitMQ luôn có đủ quyền đọc, ghi, tạo file và thư mục con trong thư mục này. Biến này thường không được ghi đè; thường người ta ghi đè `RABBITMQ_MNESIA_DIR` thay thế. | **Gói generic UNIX**: `$RABBITMQ_HOME/var/lib/rabbitmq/mnesia`<br/>Gói **Ubuntu và Debian**: `/var/lib/rabbitmq/mnesia/`<br/>**RPM**: `/var/lib/rabbitmq/plugins`<br/>**MacOS (Homebrew)**: `${install_prefix}/var/lib/rabbitmq/mnesia`<br/>**Windows**: `%APPDATA%\RabbitMQ` |
| RABBITMQ_MNESIA_DIR | Thư mục lưu dữ liệu của node RabbitMQ này, gồm cơ sở dữ liệu schema, message store, thông tin thành viên cluster và các trạng thái bền vững khác của node. | **Gói generic UNIX**: `$RABBITMQ_MNESIA_BASE/$RABBITMQ_NODENAME`<br/>Gói **Ubuntu và Debian**: `$RABBITMQ_MNESIA_BASE/$RABBITMQ_NODENAME`<br/>**RPM**: `$RABBITMQ_MNESIA_BASE/$RABBITMQ_NODENAME`<br/>**MacOS (Homebrew)**: `${install_prefix}/var/lib/rabbitmq/mnesia/$RABBITMQ_NODENAME`<br/>**Windows**: `%APPDATA%\RabbitMQ\$RABBITMQ_NODENAME` |
| RABBITMQ_PLUGINS_DIR | Danh sách thư mục chứa các file nén của [plugin](../../how-to-use-rabbitmq/06-plugins/06-00-plugins.md), từ đó chúng được giải nén. Đây là biến kiểu `PATH`, các đường dẫn khác nhau được phân cách bằng ký tự tùy hệ điều hành (`:` cho Unix, `;` cho Windows). Có thể [cài](../../how-to-use-rabbitmq/06-plugins/06-00-plugins.md) plugin vào bất kỳ thư mục nào được liệt kê ở đây. Không được chứa ký tự nào nêu ở [phần hạn chế đường dẫn](#directory-and-path-restrictions). Xem [hướng dẫn công cụ CLI](../01-cli/01-00-cli.md#rabbitmq-plugins) để biết ảnh hưởng của việc thay đổi biến này tới `rabbitmq-plugins`. | **Gói generic UNIX**: `$RABBITMQ_HOME/plugins`<br/>Gói **Ubuntu và Debian**: `/var/lib/rabbitmq/plugins`<br/>**RPM**: `/var/lib/rabbitmq/plugins`<br/>**MacOS (Homebrew)**: `${install_prefix}/Cellar/rabbitmq/${version}/plugins`<br/>**Windows**: `%RABBITMQ_HOME%\plugins` |
| RABBITMQ_PLUGINS_EXPAND_DIR | Thư mục mà node giải nén [plugin](../../how-to-use-rabbitmq/06-plugins/06-00-plugins.md) vào và dùng làm vị trí code path. Không được chứa ký tự nào nêu ở [phần hạn chế đường dẫn](#directory-and-path-restrictions). | **Gói generic UNIX**: `$RABBITMQ_MNESIA_BASE/$RABBITMQ_NODENAME-plugins-expand`<br/>Gói **Ubuntu và Debian**: `$RABBITMQ_MNESIA_BASE/$RABBITMQ_NODENAME-plugins-expand`<br/>**RPM**: `$RABBITMQ_MNESIA_BASE/$RABBITMQ_NODENAME-plugins-expand`<br/>**MacOS (Homebrew)**: `${install_prefix}/var/lib/rabbitmq/mnesia/$RABBITMQ_NODENAME-plugins-expand`<br/>**Windows**: `%APPDATA%\RabbitMQ\$RABBITMQ_NODENAME-plugins-expand` |
| RABBITMQ_USE_LONGNAME | Khi đặt là `true`, RabbitMQ dùng tên đầy đủ (fully qualified) để nhận diện node. Điều này hữu ích ở môi trường dùng tên miền đầy đủ, hoặc dùng địa chỉ IP làm hostname hay một phần của tên node. Lưu ý rằng không thể chuyển node từ tên ngắn sang tên dài mà không reset nó. | `false` |
| RABBITMQ_SERVICENAME | Tên của Windows service được cài. Tên này xuất hiện trong `services.msc`. | RabbitMQ |
| RABBITMQ_CONSOLE_LOG | Đặt biến này là `new` hoặc `reuse` để chuyển hướng output console của server vào file tên `%RABBITMQ_SERVICENAME%` trong thư mục `RABBITMQ_BASE` mặc định. Nếu không đặt, output console của server bị bỏ đi (mặc định). `new`: tạo file mới mỗi lần service khởi động. `reuse`: file bị ghi đè mỗi lần service khởi động. | (không có) |
| RABBITMQ_SERVER_CODE_PATH | Code path bổ sung (một thư mục) được chỉ định khi khởi động runtime. Được truyền cho lệnh `erl` khi node khởi động. | (không có) |
| RABBITMQ_CTL_ERL_ARGS | Tham số cho lệnh `erl` dùng khi gọi `rabbitmqctl`. Có thể dùng để chỉ định dải cổng cho Erlang distribution:<br/>`-kernel inet_dist_listen_min 35672`<br/>`-kernel inet_dist_listen_max 35680` | (không có) |
| RABBITMQ_SERVER_ERL_ARGS | Tham số chuẩn cho lệnh `erl` dùng khi gọi server RabbitMQ. Chỉ nên ghi đè để gỡ lỗi.<br/>**Nguy hiểm (danger):** đặt biến này sẽ thay thế các giá trị mặc định do RabbitMQ cung cấp.<br/>**Mẹo (tip):** hãy cân nhắc dùng `RABBITMQ_SERVER_ADDITIONAL_ERL_ARGS` để thêm hoặc ghi đè từng thiết lập. | **UNIX**: `+P 1048576 +t 5000000 +stbt db +zdbbl 128000`<br/>**Windows**: (không có) |
| RABBITMQ_SERVER_ADDITIONAL_ERL_ARGS | Tham số bổ sung cho lệnh `erl` dùng khi gọi server RabbitMQ. Giá trị của biến này được nối vào danh sách đối số mặc định (`RABBITMQ_SERVER_ERL_ARGS`). | **Unix**: (không có)<br/>**Windows**: (không có) |
| RABBITMQ_SERVER_START_ARGS | Tham số thêm cho lệnh `erl` dùng khi gọi server RabbitMQ. Biến này không ghi đè `RABBITMQ_SERVER_ERL_ARGS`. | (không có) |
| RABBITMQ_DEFAULT_USER | Biến môi trường này **chỉ dành cho môi trường phát triển và CI**. Nó có cùng ý nghĩa với `default_user` trong `rabbitmq.conf` nhưng được ưu tiên hơn. Tùy chọn này có thể tiện hơn khi không thể cung cấp file cấu hình và biến môi trường là cách duy nhất để [tạo sẵn user](../03-authentication-and-authorization/03-00-access-control.md#seeding). | (không có) |
| RABBITMQ_DEFAULT_PASS | Biến môi trường này **chỉ dành cho môi trường phát triển và CI**. Nó có cùng ý nghĩa với `default_pass` trong `rabbitmq.conf` nhưng được ưu tiên hơn. Tùy chọn này có thể tiện hơn khi không thể cung cấp file cấu hình và biến môi trường là cách duy nhất để [tạo sẵn user](../03-authentication-and-authorization/03-00-access-control.md#seeding). | (không có) |
| RABBITMQ_DEFAULT_VHOST | Biến môi trường này **chỉ dành cho môi trường phát triển và CI**. Nó có cùng ý nghĩa với `default_vhost` trong `rabbitmq.conf` nhưng được ưu tiên hơn. Tùy chọn này có thể tiện hơn khi không thể cung cấp file cấu hình và biến môi trường là cách duy nhất để [tạo sẵn user](../03-authentication-and-authorization/03-00-access-control.md#seeding) và virtual host. | (không có) |
| RABBITMQ_MAX_OPEN_FILES | **Quan trọng (important):** biến này **không phải** cách chính để cấu hình [số file handle mở tối đa](../06-networking/06-01-networking.md#open-file-handle-limit).<br/>Nếu được đặt, script khởi động sẽ đặt giới hạn số file descriptor mà RabbitMQ dùng được (chúng chạy `ulimit -n` với giá trị đã cho). Điều này hữu ích nếu soft limit quá thấp nhưng hard limit cao hơn.<br/>Nếu `ulimit` thất bại (nhiều khả năng vì giá trị vượt hard limit), RabbitMQ sẽ không khởi động. | (không có) |

> *Ghi chú của người dịch:* trang gốc ghi mặc định của `RABBITMQ_MNESIA_BASE` trên RPM là `/var/lib/rabbitmq/plugins`, nhiều khả năng là nhầm; trang [Vị trí file và thư mục](./02-01-relocate.md#unix) ghi `${install_prefix}/var/lib/rabbitmq/mnesia`, với tiền tố rỗng cho gói RPM.

Ngoài các biến trên, có một số biến môi trường cho RabbitMQ biết [nơi tìm cơ sở dữ liệu, file log, plugin, cấu hình, v.v.](./02-01-relocate.md).

Cuối cùng, một số biến môi trường là riêng của từng hệ điều hành.

| Tên | Mô tả | Mặc định |
|---|---|---|
| HOSTNAME | Tên của máy hiện tại. | Unix, Linux: `env hostname`<br/>MacOS: `env hostname -s` |
| COMPUTERNAME | Tên của máy hiện tại. | Windows: `localhost` |
| ERLANG_SERVICE_MANAGER_PATH | Đường dẫn này là vị trí của `erlsrv.exe`, script bọc service của Erlang. | Windows Service: `%ERLANG_HOME%\erts-x.x.x\bin` |

<a id="kernel-limits"></a>
## Giới hạn của kernel hệ điều hành (Operating System Kernel Limits)

Phần lớn hệ điều hành áp đặt giới hạn lên tài nguyên kernel: bộ nhớ ảo, kích thước stack, số file handle mở, v.v. Người dùng Linux có thể biết các giới hạn này dưới tên "giới hạn ulimit".

Node RabbitMQ thường bị ảnh hưởng nhiều nhất bởi [số file handle mở tối đa](../06-networking/06-01-networking.md#open-file-handle-limit). Giá trị mặc định trên phần lớn bản phân phối Linux thường là 1024, rất thấp với một messaging broker (hay nói chung là mọi dịch vụ dữ liệu). Xem các giá trị khuyến nghị ở [Hướng dẫn triển khai](../09-operations/09-04-production-checklist.md).

### Sửa giới hạn (Modifying Limits)

#### Với systemd (các bản phân phối Linux hiện đại) (With systemd (Modern Linux Distributions))

Trên các bản phân phối dùng systemd, giới hạn của hệ điều hành được điều khiển qua file cấu hình `/etc/systemd/system/rabbitmq-server.service.d/limits.conf`. Ví dụ, để đặt số file handle mở tối đa (`nofile`) là `64000`:

```
[Service]
LimitNOFILE=64000
```

Xem [tài liệu systemd](https://www.freedesktop.org/software/systemd/man/systemd.exec.html) để biết các giới hạn và chỉ thị khác được hỗ trợ.

#### Với Docker (With Docker)

Để cấu hình giới hạn kernel cho container Docker, dùng khóa `"default-ulimits"` trong [file cấu hình Docker daemon](https://docs.docker.com/engine/reference/commandline/dockerd/#daemon-configuration-file). File này phải được đặt trên các máy chủ Docker ở `/etc/docker/daemon.json`:

```json
{
  "default-ulimits": {
    "nofile": {
      "Name": "nofile",
      "Hard": 64000,
      "Soft": 64000
    }
  }
}
```

#### Không có systemd (các bản phân phối Linux cũ) (Without systemd (Older Linux Distributions))

Cách đơn giản nhất để chỉnh giới hạn theo user cho RabbitMQ trên các bản phân phối không dùng systemd là sửa `/etc/default/rabbitmq-server` (do gói Debian của RabbitMQ cung cấp) hoặc [rabbitmq-env.conf](#config-file) để gọi `ulimit` trước khi service khởi động.

```
ulimit -S -n 4096
```

_Soft_ limit này không thể cao hơn _hard_ limit (mặc định là 4096 ở nhiều bản phân phối). [Có thể tăng hard limit](https://github.com/basho/basho_docs/blob/master/content/riak/kv/2.2.3/using/performance/open-files-limit.md) qua `/etc/security/limits.conf`. Việc này cũng đòi hỏi bật module [pam_limits.so](http://askubuntu.com/a/34559) và đăng nhập lại hoặc khởi động lại máy.

Lưu ý rằng không thể thay đổi giới hạn cho process hệ điều hành đang chạy.

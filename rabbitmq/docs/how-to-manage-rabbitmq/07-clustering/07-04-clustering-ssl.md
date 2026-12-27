# Bảo mật giao tiếp trong cluster (giữa các node) và của công cụ CLI bằng TLS (Securing Cluster (Inter-node) and CLI Tool Communication with TLS)

> Nguồn: <https://www.rabbitmq.com/docs/clustering-ssl>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="overview"></a>
## Tổng quan (Overview)

Node RabbitMQ nhận [connection từ client](../../how-to-use-rabbitmq/07-protocols/07-02-connections.md) cũng như từ [các node khác trong cluster](./07-01-clustering.md) và [công cụ CLI](../01-cli/01-00-cli.md).

Các hướng dẫn chính về [TLS](../06-networking/06-02-ssl.md) và [Xử lý sự cố TLS](../06-networking/06-04-troubleshooting-ssl.md) giải thích cách bảo mật connection của client bằng TLS. Có thể bạn muốn thêm một lớp mã hóa và một lớp xác thực cho hai loại connection còn lại. Hướng dẫn này giải thích cách làm.

Chuyển giao tiếp giữa các node và của công cụ CLI sang TLS đòi hỏi cấu hình một số cờ của [runtime](../09-operations/09-02-runtime.md). Chúng cung cấp cho node một [CA certificate bundle và một cặp chứng chỉ/khóa](../06-networking/06-02-ssl.md#certificates-and-keys). Công cụ CLI cũng phải được cấu hình dùng cặp chứng chỉ/khóa, vì node bật TLS không nhận connection không mã hóa từ công cụ CLI và các node khác.

Hướng dẫn này giả định người đọc đã quen với [kiến thức cơ bản về TLS](../06-networking/06-02-ssl.md#certificates-and-keys) và [kiểm tra peer](../06-networking/06-02-ssl.md#peer-verification) (xác thực) trình bày ở hướng dẫn TLS chính.

Nó cũng giả định bạn đã có CA certificate bundle và cặp chứng chỉ/khóa được tạo cho mỗi node của cluster và mỗi host sẽ dùng công cụ CLI. Trong môi trường production, các chứng chỉ đó thường do người vận hành hoặc công cụ triển khai tạo. Với phát triển và thử nghiệm, có [cách nhanh để tạo chúng](../06-networking/06-02-ssl.md#automated-certificate-generation) bằng OpenSSL và Python.

Hướng dẫn này nhắc tới ba file:

 * `ca_certificate.pem`: một certificate authority bundle
 * `server_certificate.pem`: chứng chỉ (khóa công khai) mà node được cấu hình (và/hoặc công cụ CLI) dùng
 * `server_key.pem`: khóa riêng mà node được cấu hình (và/hoặc công cụ CLI) dùng

Hãy chuẩn bị sẵn chúng trước khi bắt đầu.

<a id="basics"></a>
## Những điều cơ bản (The Basics)

Cấu hình node giao tiếp qua connection có TLS gồm một số bước. Với [các phiên bản Erlang được hỗ trợ](https://www.rabbitmq.com/docs/which-erlang), có hai cách làm.

Các bước rất giống nhau trên mọi hệ điều hành được hỗ trợ. Các ví dụ dưới đây có cả biến thể bash (Linux, macOS) và PowerShell/batch (Windows).

[Chiến lược một](#linux-strategy-one) gồm các bước sau:

 * Bảo node dùng connection mã hóa giữa các node bằng cờ runtime `-proto_dist inet_tls`
 * Gộp khóa công khai và khóa riêng mà node dùng vào một file
 * Cho node biết nơi tìm chứng chỉ và khóa riêng của nó bằng một cờ runtime khác, `-ssl_dist_opt server_certfile`
 * Cho node biết các thiết lập TLS bổ sung mong muốn, bằng các tùy chọn `-ssl_dist_opt` khác, ví dụ: `-ssl_dist_opt server_secure_renegotiate true client_secure_renegotiate true` để bật [secure renegotiation](https://devcentral.f5.com/s/articles/ssl-profiles-part-6-ssl-renegotiation)

[Chiến lược hai](#linux-strategy-two) rất giống, nhưng thay vì chỉ định một tập cờ runtime, có thể đặt các tùy chọn đó trong một file tương tự [file advanced.config](../02-configuration/02-00-configure.md#advanced-config-file) của RabbitMQ và trỏ runtime tới file đó. Vì vậy các bước là:

 * Bảo node dùng connection mã hóa giữa các node bằng cờ runtime `-proto_dist inet_tls`
 * Triển khai một file thiết lập TLS giữa các node chứa thông tin về vị trí cặp chứng chỉ/khóa, vị trí CA bundle, các thiết lập TLS được dùng, v.v.
 * Cho node biết nơi tìm file thiết lập TLS giữa các node bằng một cờ runtime khác, `-ssl_dist_optfile`

Người vận hành nên chọn chiến lược phù hợp nhất với công cụ triển khai của mình.

Với cả hai lựa chọn, biến môi trường được dùng để truyền các tùy chọn đó cho runtime. Cách tốt nhất là dùng `rabbitmq-env.conf` như giải thích ở [Hướng dẫn cấu hình](../02-configuration/02-00-configure.md#customise-environment).

Khi node đã được cấu hình connection giữa các node bằng TLS, các công cụ CLI như `rabbitmqctl` và `rabbitmq-diagnostics` cũng phải dùng TLS để nói chuyện với node. Connection TCP thường sẽ thất bại.

### Triển khai TLS giữa các node (Deploying Inter-node TLS)

Khi các file cặp chứng chỉ/khóa và cấu hình đã sẵn sàng, có thể khởi động node mới. Lưu ý có thể cần dừng node trước, rồi triển khai các file và cấu hình, và cuối cùng khởi động node. Lý do là công cụ CLI được cấu hình dùng TLS sẽ không kết nối được tới node chưa mong đợi connection CLI có TLS.

Để node và công cụ CLI bắt tay TLS và [kiểm tra peer](../06-networking/06-02-ssl.md#peer-verification) thành công, các cặp chứng chỉ/khóa mà các node khác và công cụ CLI dùng phải được ký bởi cùng certificate authority với node ban đầu, hoặc bởi một CA khác được mọi node trong cluster tin cậy.

Điều này không khác cách [kiểm tra peer hoạt động với connection TLS của client và plugin](../06-networking/06-02-ssl.md#peer-verification).

Có thể dùng lại một cặp chứng chỉ/khóa duy nhất cho mọi node và công cụ CLI. Chứng chỉ cũng có thể dùng Subject Alternative Name (SAN) hoặc Common Name (CN) wildcard như `*.rabbitmq.example.local` để khớp mọi hostname trong cluster.

<a id="linux-strategy-one"></a>
## Chiến lược một (dùng từng cờ riêng) (Strategy One (Using Individual Flags))

<a id="combined-key-file"></a>
### Gộp chứng chỉ và khóa riêng (Combining Certificate and Private Key)

Chiến lược đầu tiên trong hướng dẫn này yêu cầu gộp khóa công khai và khóa riêng của node vào một file. Ta gọi nó là file khóa gộp. Để gộp, chỉ cần nối file khóa riêng, `server_key.pem` trong ví dụ dưới đây, vào cuối file khóa công khai, `server_certificate.pem`, bắt đầu từ dòng mới:

**bash**

```bash
cat server_certificate.pem server_key.pem > combined_keys.pem
```

**PowerShell**

```PowerShell
Get-Content server_certificate.pem, server_key.pem | Set-Content combined_keys.pem
```

Có thể làm việc này bằng trình soạn thảo văn bản chứ không chỉ công cụ dòng lệnh.

<a id="strategy-one-flags"></a>
### Cấu hình từng cờ runtime cho TLS giữa các node (Configuring Individual Runtime Flags for Inter-node TLS)

Giả sử file khóa gộp ở phần trên đã sẵn sàng, tiếp theo ta suy ra đường dẫn thư viện TLS của Erlang và export `ERL_SSL_PATH` trong file cấu hình môi trường để trỏ tới nó:

**bash**

```bash
# These commands ensure that `ERL_SSL_PATH` is the first line in
# /etc/rabbitmq/rabbitmq-env.conf and will preserve the existing
# contents of that file if it already exists

erl -noinput -eval 'io:format("ERL_SSL_PATH=~s~n", [filename:dirname(code:which(inet_tls_dist))])' -s init stop > /tmp/ssl-path.txt
cat /tmp/ssl-path.txt /etc/rabbitmq/rabbitmq-env.conf > /tmp/new-rabbitmq-env.conf
mv -f /tmp/new-rabbitmq-env.conf /etc/rabbitmq/rabbitmq-env.conf
```

**PowerShell**

```PowerShell
erl -noinput -eval 'io:format("ERL_SSL_PATH=~s~n", [filename:dirname(code:which(inet_tls_dist))])' -s init stop > ssl-path.txt
```

Trên Windows với `cmd.exe`, dùng dấu nháy kép với dấu nháy bên trong được escape:

```batch
erl -noinput -eval "io:format(""ERL_SSL_PATH=~s~n"", [filename:dirname(code:which(inet_tls_dist))])" -s init stop > ssl-path.txt
```

Việc này cho phép node nạp module `inet_tls_dist`, dùng cho giao tiếp mã hóa giữa các node, từ đường dẫn đó.

Bước hai là bảo runtime dùng module đó bằng cờ runtime `-proto_dist inet_tls`. Như các cờ runtime khác, `SERVER_ADDITIONAL_ERL_ARGS` là cách truyền thuận tiện và tương thích nhất.

**bash**

Lưu ý ở đây **phải** dùng dấu nháy kép vì giá trị biến môi trường trải trên nhiều dòng:

```bash
# -pa $ERL_SSL_PATH prepends the directory ERL_SSL_PATH points at to the code path
# -proto_dist inet_tls tells the runtime to encrypt inter-node communication
# -ssl_dist_opt server_certfile /path/to/combined_keys.pem tells the runtime
#                               where to find the combined certificate/key file
# -ssl_dist_opt server_password password   required if the private key is encrypted
#
SERVER_ADDITIONAL_ERL_ARGS="-pa $ERL_SSL_PATH \
  -proto_dist inet_tls \
  -ssl_dist_opt server_certfile /path/to/combined_keys.pem \
  -ssl_dist_opt server_password password
```

**PowerShell**

```PowerShell
set SERVER_ADDITIONAL_ERL_ARGS=-pa %SSL_PATH% ^
    -proto_dist inet_tls ^
    -ssl_dist_opt server_certfile C:/Path/To/combined_keys.pem ^
    -ssl_dist_opt server_password password
```

Bước tiếp theo là mở rộng ví dụ trước và bật secure renegotiation cho connection TLS giữa các node. Dù không bắt buộc, điều này rất được khuyến nghị. Có thể dùng cùng `-ssl_dist_opt` để bật thêm các thiết lập liên quan tới TLS. Ví dụ này không trình bày chúng:

**bash**

```bash
# -pa $ERL_SSL_PATH prepends the directory ERL_SSL_PATH points at to the code path
# -proto_dist inet_tls tells the runtime to encrypt inter-node communication
# -ssl_dist_opt server_certfile /path/to/combined_keys.pem tells the runtime
#                               where to find the combined certificate/key file
# -ssl_dist_opt server_password password   required if the private key is encrypted
# -ssl_dist_opt server_secure_renegotiate true client_secure_renegotiate true enables an additional TLS setting: secure renegotiation
SERVER_ADDITIONAL_ERL_ARGS="-pa $ERL_SSL_PATH \
  -proto_dist inet_tls \
  -ssl_dist_opt server_certfile /path/to/combined_keys.pem \
  -ssl_dist_opt server_password password \
  -ssl_dist_opt server_secure_renegotiate true client_secure_renegotiate true"
```

**PowerShell**

```PowerShell
set SERVER_ADDITIONAL_ERL_ARGS=-pa %SSL_PATH% ^
    -proto_dist inet_tls ^
    -ssl_dist_opt server_certfile C:/Path/To/combined_keys.pem ^
    -ssl_dist_opt server_password password ^
    -ssl_dist_opt server_secure_renegotiate true client_secure_renegotiate true
```

Khi node đã được cấu hình connection giữa các node bằng TLS, các công cụ CLI như `rabbitmqctl` và `rabbitmq-diagnostics` cũng phải dùng TLS để nói chuyện với node. Connection TCP thường sẽ thất bại.

Cách làm rất giống ví dụ trên dùng `SERVER_ADDITIONAL_ERL_ARGS`, nhưng lần này biến môi trường là `RABBITMQ_CTL_ERL_ARGS`. Nó điều khiển các cờ runtime mà công cụ CLI dùng.

Đây là file cấu hình môi trường hoàn chỉnh:

**bash**

File là `/etc/rabbitmq/rabbitmq-env.conf`:

```bash
# IMPORTANT:
# the following path is system dependent (will
# change depending on the Erlang version, distribution,
# and installation method used). Please double check it before proceeding!
ERL_SSL_PATH="/usr/lib64/erlang/lib/ssl-9.4/ebin"

# -pa $ERL_SSL_PATH prepends the directory ERL_SSL_PATH points at to the code path
# -proto_dist inet_tls tells the runtime to encrypt inter-node communication
# -ssl_dist_opt server_certfile /path/to/combined_keys.pem tells the runtime
#                               where to find the combined certificate/key file
# -ssl_dist_opt server_password password   required if the private key is encrypted
# -ssl_dist_opt server_secure_renegotiate true client_secure_renegotiate true enables an additional TLS setting: secure renegotiation
SERVER_ADDITIONAL_ERL_ARGS="-pa $ERL_SSL_PATH \
  -proto_dist inet_tls \
  -ssl_dist_opt server_certfile /path/to/combined_keys.pem \
  -ssl_dist_opt server_password password \
  -ssl_dist_opt server_secure_renegotiate true client_secure_renegotiate true"

# Same settings as above but for CLI tools
RABBITMQ_CTL_ERL_ARGS="-pa $ERL_SSL_PATH \
  -proto_dist inet_tls \
  -ssl_dist_opt server_certfile /path/to/combined_keys.pem \
  -ssl_dist_opt server_password password \
  -ssl_dist_opt server_secure_renegotiate true client_secure_renegotiate true"
```

**PowerShell**

File là `rabbitmq-env-conf.bat`, lưu ở `%AppData%\RabbitMQ`:

```PowerShell
@echo off
rem IMPORTANT:
rem the following path is system dependent and will vary between Erlang versions
rem and installation paths
set SSL_PATH="C:/Program Files/erl10.0.1/lib/ssl-9.0/ebin"

set SERVER_ADDITIONAL_ERL_ARGS=-pa %SSL_PATH% ^
    -proto_dist inet_tls ^
    -ssl_dist_opt server_certfile C:/Path/To/combined_keys.pem ^
    -ssl_dist_opt server_password password ^
    -ssl_dist_opt server_secure_renegotiate true client_secure_renegotiate true

rem Same as above but for CLI tools.
rem In environment config files, the RABBITMQ_ prefix is dropped
set CTL_ERL_ARGS=-pa %SSL_PATH% ^
    -proto_dist inet_tls ^
    -ssl_dist_opt server_certfile C:/Path/To/combined_keys.pem ^
    -ssl_dist_opt server_password password ^
    -ssl_dist_opt server_secure_renegotiate true client_secure_renegotiate true
```

<a id="linux-strategy-two"></a>
## Chiến lược hai (dùng một file tùy chọn TLS) (Strategy Two (Using a Single TLS Option File))

<a id="strategy-two-flags"></a>
### Dùng file thiết lập riêng cho TLS giữa các node (Using a Separate Setting File for Inter-node TLS)

Các phiên bản Erlang hiện đại hỗ trợ cờ runtime `-ssl_dist_optfile`, dùng để cấu hình TLS cho giao tiếp giữa các node bằng một file duy nhất. Điều này làm đơn giản các đối số truyền trên dòng lệnh.

Đây là file cấu hình môi trường hoàn chỉnh dùng thiết lập này. Lưu ý tên của file `-ssl_dist_optfile` không quan trọng, nhưng nó phải được lưu ở vị trí mà user `rabbitmq` thực tế đọc được:

**bash**

File là `/etc/rabbitmq/rabbitmq-env.conf`:

```bash
# NOTE: the following path is system dependent and will change between Erlang
#       versions
ERL_SSL_PATH="/usr/lib64/erlang/lib/ssl-9.4/ebin"

# -pa $ERL_SSL_PATH prepends the directory ERL_SSL_PATH points at to the code path
# -proto_dist inet_tls tells the runtime to encrypt inter-node communication
# -ssl_dist_optfile tells the runtime where to find its inter-node TLS configuration file
SERVER_ADDITIONAL_ERL_ARGS="-pa $ERL_SSL_PATH
  -proto_dist inet_tls
  -ssl_dist_optfile /etc/rabbitmq/inter_node_tls.config"

RABBITMQ_CTL_ERL_ARGS="-pa $ERL_SSL_PATH
  -proto_dist inet_tls
  -ssl_dist_optfile /etc/rabbitmq/inter_node_tls.config"
```

**PowerShell**

File là `rabbitmq-env-conf.bat`, lưu ở `%AppData%\RabbitMQ`:

```PowerShell
@echo off
rem NOTE: the following path is system dependent and will vary between Erlang versions
set SSL_PATH="C:/Program Files/erl10.0.1/lib/ssl-9.0/ebin"

set SERVER_ADDITIONAL_ERL_ARGS=-pa %SSL_PATH% ^
    -proto_dist inet_tls ^
    -ssl_dist_optfile C:/Users/rmq_user/AppData/Roaming/RabbitMQ/inter_node_tls.config

rem In environment config files, the RABBITMQ_ prefix is dropped
set CTL_ERL_ARGS=-pa %SSL_PATH% ^
    -proto_dist inet_tls ^
    -ssl_dist_optfile C:/Users/rmq_user/AppData/Roaming/RabbitMQ/inter_node_tls.config
```

Đây là ví dụ file `inter_node_tls.config` dùng file chứng chỉ server và khóa riêng tách biệt, bật [kiểm tra peer](../06-networking/06-02-ssl.md#peer-verification) và yêu cầu các bên đưa ra chứng chỉ. Trên Windows, dùng dấu gạch chéo xuôi (`/`) để phân cách thư mục:

```erlang
%% coding: utf-8
%% This directive tells the Erlang preprocessor to interpret this file
%% as UTF-8, which is required if any values contain non-ASCII characters
%% (for example, in the password field).
[
  {server, [
    {cacertfile, "/full/path/to/ca_certificate.pem"},
    {certfile,   "/full/path/to/server_certificate.pem"},
    {keyfile,    "/full/path/to/server_key.pem"},
    {password,   "password-if-keyfile-is-encrypted"},
    {secure_renegotiate, true},
    {verify, verify_peer},
    {fail_if_no_peer_cert, true}
  ]},
  {client, [
    {cacertfile, "/full/path/to/ca_certificate.pem"},
    {certfile,   "/full/path/to/client_certificate.pem"},
    {keyfile,    "/full/path/to/client_key.pem"},
    {password,   "password-if-keyfile-is-encrypted"},
    {secure_renegotiate, true},
    {verify, verify_peer}
  ]}
].
```

Các tùy chọn này được mô tả thêm trong [tài liệu Erlang/OTP](http://erlang.org/doc/apps/ssl/ssl_distribution.html).

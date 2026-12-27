# Plugin (Plugins)

> Nguồn: <https://www.rabbitmq.com/docs/plugins>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="overview"></a>
## Tổng quan (Overview)

Hướng dẫn này trình bày

 * [Việc hỗ trợ plugin](#overview) trong RabbitMQ
 * Cách [bật plugin](#ways-to-enable-plugins) bằng [công cụ CLI](../../how-to-manage-rabbitmq/01-cli/01-00-cli.md)
 * [Thư mục plugin](#plugin-directories)
 * Cách [cấu hình trước plugin](#enabled-plugins-file) trên node lúc triển khai
 * [Xử lý sự cố](#troubleshooting) cho một số vấn đề thường gặp
 * [Các bậc hỗ trợ plugin](#plugin-tiers)

và nhiều nội dung khác.

[Phát triển plugin](https://www.rabbitmq.com/plugin-development) được trình bày trong hướng dẫn riêng.

<a id="basics"></a>
## Những điều cơ bản (The Basics)

RabbitMQ hỗ trợ plugin. Plugin mở rộng chức năng lõi của broker theo nhiều cách: hỗ trợ thêm giao thức, [giám sát](../../how-to-monitor-rabbitmq/monitoring.md) trạng thái hệ thống, thêm loại exchange AMQP 0-9-1, [federation](./06-02-federation.md) giữa các node, và nhiều thứ khác. Một số tính năng được hiện thực dưới dạng plugin đi kèm bản phân phối lõi.

Hướng dẫn này trình bày cơ chế plugin và các plugin đi kèm [bản phát hành mới nhất](https://www.rabbitmq.com/release-information) của RabbitMQ. Có thể cài riêng plugin của bên thứ ba. Ngoài ra còn có một tập [plugin được tuyển chọn](#plugin-tiers).

Plugin được kích hoạt khi node khởi động, hoặc trong lúc chạy khi dùng [công cụ CLI](../../how-to-manage-rabbitmq/01-cli/01-00-cli.md). Muốn plugin được kích hoạt lúc khởi động thì phải bật nó. Để bật plugin, dùng [rabbitmq-plugins](../../how-to-manage-rabbitmq/01-cli/01-00-cli.md):

```bash
rabbitmq-plugins enable <plugin-name>
```

Ví dụ, để bật plugin [peer discovery](../../how-to-manage-rabbitmq/07-clustering/07-02-cluster-formation.md) cho Kubernetes:

```bash
rabbitmq-plugins enable rabbitmq_peer_discovery_k8s
```

Và để tắt plugin, dùng:

```bash
rabbitmq-plugins disable <plugin-name>
```

Ví dụ, để tắt plugin [`rabbitmq-top`](../../how-to-manage-rabbitmq/08-resource-management/08-02-memory-use.md#breakdown-top):

```bash
rabbitmq-plugins disable rabbitmq_top
```

Có thể xem danh sách plugin có sẵn trên máy (trong [thư mục plugin](../../how-to-manage-rabbitmq/02-configuration/02-01-relocate.md) của node) cùng trạng thái của chúng (bật hoặc tắt) bằng `rabbitmq-plugins list`:

```bash
rabbitmq-plugins list
```

Để liệt kê plugin mà không có phần chú giải ở đầu (giải thích các ký hiệu):

```bash
rabbitmq-plugins list -s
```

Để liệt kê plugin dưới dạng JSON:

```bash
rabbitmq-plugins list --formatter=json
```

<a id="ways-to-enable-plugins"></a>
## Các cách bật plugin (Different Ways to Enable Plugins)

Lệnh `rabbitmq-plugins` bật hoặc tắt plugin bằng cách liên hệ với node đang chạy để bảo nó khởi động hoặc dừng plugin khi cần. Có thể liên hệ với một node bất kỳ bằng tùy chọn `-n`.

Không phải lúc nào việc có node đang chạy trước khi bật plugin cũng thực tế hoặc thuận tiện cho người vận hành. Với những trường hợp đó, `rabbitmq-plugins` có một cách khác. Nếu chỉ định cờ `--offline`, công cụ sẽ không liên hệ node nào mà sửa trực tiếp file chứa danh sách plugin được bật (có tên là `enabled_plugins`). Tùy chọn này thường là tối ưu cho việc tự động hóa cấp phát node.

File `enabled_plugins` thường [nằm](../../how-to-manage-rabbitmq/02-configuration/02-01-relocate.md) trong thư mục dữ liệu của node hoặc dưới `/etc`, cùng với các file cấu hình. File chứa danh sách tên plugin, kết thúc bằng dấu chấm. Ví dụ, khi bật plugin [rabbitmq_management](./06-01-management.md) và [rabbitmq_shovel](./06-06-shovel.md), nội dung file sẽ như sau:

```erlang
[rabbitmq_management,rabbitmq_management_agent,rabbitmq_shovel].
```

Lưu ý rằng các phụ thuộc của plugin không được liệt kê. Plugin có metadata phụ thuộc đúng sẽ chỉ ra các phụ thuộc ở đó, và chúng được bật trước khi plugin được kích hoạt. Khác với lệnh `rabbitmq-plugins disable` trên node đang chạy, thay đổi trong file cần khởi động lại node.

Công cụ triển khai có thể tạo ra file này. Đây là một cách khác thuận tiện cho tự động hóa. Khi phải tắt một plugin, cần xóa nó khỏi danh sách rồi khởi động lại node.

Để biết thêm về `rabbitmq-plugins`, xem [trang hướng dẫn của lệnh](https://www.rabbitmq.com/docs/man/rabbitmq-plugins.8).

<a id="plugin-directories"></a>
## Thư mục plugin (Plugin Directories)

RabbitMQ nạp plugin từ hệ thống file cục bộ. Plugin được phân phối dưới dạng file nén (file `.ez`) chứa các module đã biên dịch và metadata. Vì một số plugin [đi kèm RabbitMQ](#plugin-tiers), mỗi node có ít nhất một thư mục plugin mặc định. Đường dẫn khác nhau tùy loại gói cài đặt, và có thể [ghi đè](../../how-to-manage-rabbitmq/02-configuration/02-01-relocate.md) bằng [biến môi trường](../../how-to-manage-rabbitmq/02-configuration/02-00-configure.md#customise-environment) `RABBITMQ_PLUGINS_DIR`. Xem [hướng dẫn về vị trí file và thư mục](../../how-to-manage-rabbitmq/02-configuration/02-01-relocate.md) để biết giá trị mặc định trên từng nền tảng.

> **Mẹo (tip)**
>
> Thư mục plugin có thể là danh sách đường dẫn phân cách bằng dấu hai chấm (trên Linux, MacOS, BSD) hoặc dấu chấm phẩy (Windows với PowerShell)

Theo định nghĩa, thư mục plugin dựng sẵn không độc lập với phiên bản: nội dung của nó thay đổi theo từng bản phát hành. Đường dẫn chính xác của nó (theo mặc định) cũng vậy, vì có chứa số phiên bản, ví dụ `/usr/lib/rabbitmq/lib/rabbitmq_server-3.11.6/plugins`. Vì thế, tự động cài plugin bên thứ ba vào thư mục này khó hơn và dễ lỗi hơn, nên không được khuyến nghị.

> *Ghi chú của người dịch:* trang gốc viết thư mục này "version-independent" (độc lập với phiên bản), nhưng phần giải thích ngay sau đó nói điều ngược lại, nên ở đây dịch theo phần giải thích.

Để giải quyết vấn đề này, thư mục plugin có thể là danh sách đường dẫn phân cách bằng dấu hai chấm (trên Linux, MacOS, BSD) hoặc dấu chấm phẩy (Windows với PowerShell):

**bash**

```bash
# Example rabbitmq-env.conf file that features a colon-separated list of plugin directories
PLUGINS_DIR="/usr/lib/rabbitmq/plugins:/usr/lib/rabbitmq/lib/rabbitmq_server-3.11.6/plugins"
```

**PowerShell**

```PowerShell
# Example rabbitmq-env-conf.bat file that features a colon-separated list of plugin directories
PLUGINS_DIR="C:\Example\RabbitMQ\plugins;C:\Example\RabbitMQ\rabbitmq_server-3.11.6\plugins"
```

Những đường dẫn không chứa thành phần riêng theo phiên bản, và không bị trình cài đặt gói RabbitMQ cập nhật khi nâng cấp, là tối ưu để cài plugin bên thứ ba. Công cụ tự động cấp phát có thể tin rằng các thư mục đó ổn định và chỉ do chúng quản lý.

Thư mục plugin bên thứ ba khác nhau tùy nền tảng và cách cài đặt. Ví dụ, `/usr/lib/rabbitmq/plugins` là đường dẫn thư mục plugin bên thứ ba mà [gói Debian](https://www.rabbitmq.com/docs/install-debian) của RabbitMQ dùng.

Có thể tìm thư mục plugin bằng cách chạy lệnh `rabbitmq-plugins directories` trên máy có node RabbitMQ đang chạy:

```bash
rabbitmq-plugins directories -s
# => Plugin archives directory: /path/to/rabbitmq/plugins
# => Plugin expansion directory: /path/to/node/node-plugins-expand
# => Enabled plugins file: /path/to/enabled_plugins
```

Thư mục đầu tiên trong ví dụ trên là thư mục plugin bên thứ ba. Thư mục thứ hai chứa các plugin đi kèm RabbitMQ, và sẽ thay đổi khi phiên bản RabbitMQ đã cài thay đổi qua các lần nâng cấp.

<a id="offline-mode"></a>
### rabbitmq-plugins

Khi ghi đè thư mục plugin bằng biến môi trường, cũng phải đặt biến đó giống hệt cho người dùng hệ điều hành chạy công cụ CLI.

Nếu không, [`rabbitmq-plugins` ở chế độ offline](../../how-to-manage-rabbitmq/01-cli/01-00-cli.md#offline-mode) sẽ không tìm được đúng thư mục.

<a id="enabled-plugins-file"></a>
### File danh sách plugin được bật (The Enabled Plugins File)

Danh sách plugin đang được bật trên node được lưu trong một file, thường gọi là file enabled plugins. Tùy loại gói, nó thường nằm trong thư mục `etc` hoặc trong thư mục dữ liệu của node. Có thể [ghi đè](../../how-to-manage-rabbitmq/02-configuration/02-00-configure.md) đường dẫn bằng biến môi trường `RABBITMQ_ENABLED_PLUGINS_FILE`. Là người dùng, bạn thường không phải bận tâm về file này, vì nó do node và `rabbitmq-plugins` (khi dùng ở chế độ `--offline`) quản lý.

Công cụ tự động triển khai phải bảo đảm node RabbitMQ cục bộ đọc và ghi được file này. Trong môi trường cần cấu hình trước plugin, có thể cho máy tạo file này lúc triển khai. Tên plugin trong danh sách giống hệt tên mà `rabbitmq-plugins list` liệt kê.

Nội dung file là một Erlang term file chứa một danh sách duy nhất:

```erlang
[rabbitmq_management,rabbitmq_management_agent,rabbitmq_mqtt,rabbitmq_stomp].
```

Lưu ý rằng dấu chấm ở cuối có ý nghĩa và không thể bỏ.

<a id="plugin-expansion"></a>
### Giải nén plugin (Plugin Expansion (Extraction))

Không phải plugin nào cũng nạp được từ file nén `.ez`. Vì vậy, lúc khởi động, RabbitMQ giải nén các file plugin vào một thư mục riêng, rồi thêm thư mục đó vào code path. Thư mục này gọi là thư mục plugin đã giải nén. Nó thường hoàn toàn do RabbitMQ quản lý, nhưng nếu đổi các thư mục của node sang vị trí không chuẩn, có thể cũng cần ghi đè thư mục này. Dùng [biến môi trường](../../how-to-manage-rabbitmq/02-configuration/02-00-configure.md#customise-environment) `RABBITMQ_PLUGINS_EXPAND_DIR` để làm việc đó. Người dùng hệ điều hành chạy node RabbitMQ phải đọc và ghi được thư mục này.

<a id="troubleshooting"></a>
## Xử lý sự cố (Troubleshooting)

> **Mẹo (tip)**
>
> Phần lớn vấn đề khi kích hoạt plugin bên thứ ba là do không đủ quyền trên hệ thống file

Nếu đã cài plugin bên thứ ba nhưng không tìm thấy, các lý do dễ xảy ra nhất là

 * Sai thư mục plugin
 * `rabbitmq-plugins` và server dùng thư mục plugin khác nhau
 * `rabbitmq-plugins` và server dùng file enabled plugins khác nhau
 * Plugin không khai báo phụ thuộc vào RabbitMQ core
 * Phiên bản plugin không tương thích với RabbitMQ core

<a id="troubleshooting-plugin-not-found"></a>
### Không tìm thấy plugin bên thứ ba (3rd Party Plugin Not Found)

Khi bật plugin mà server không tìm được nó, server sẽ báo lỗi. Vì có thể đưa bất kỳ tên nào cho `rabbitmq-plugins`, hãy kiểm tra lại tên:

```bash
# note the typo
rabbitmq-plugins enable rabbitmq_managemenr
# => Error:
# => {:plugins_not_found, [:rabbitmq_managemenr]}
```

Một lý do phổ biến khác là thư mục chứa file plugin đã tải về (file `.ez`) không trùng với thư mục plugin của server.

Có thể tìm thư mục plugin bằng cách chạy lệnh `rabbitmq-plugins directories` trên máy có node RabbitMQ đang chạy:

```bash
rabbitmq-plugins directories -s
# => Plugin archives directory: /path/to/rabbitmq/plugins
# => Plugin expansion directory: /path/to/node/node-plugins-expand
# => Enabled plugins file: /path/to/enabled_plugins
```

Thư mục đầu tiên trong ví dụ trên là thư mục plugin bên thứ ba. Thư mục thứ hai chứa các plugin đi kèm RabbitMQ, và sẽ thay đổi khi phiên bản RabbitMQ đã cài thay đổi qua các lần nâng cấp.

Có thể dùng `which` và các công cụ tương tự để tìm vị trí `rabbitmq-plugins` và xác định nó có thuộc bản cài đặt mong đợi hay không:

```bash
which rabbitmq-plugins
# => /path/to/rabbitmq/installation/sbin/rabbitmq-plugins
```

<a id="troubleshooting-enabled-plugins-file-mismatch"></a>
### Không bật được plugin (Plugin Cannot be Enabled)

Trong một số môi trường, nhất là môi trường phát triển, `rabbitmq-plugins` thuộc một bản cài đặt khác với node server đang chạy. Điều này có thể xảy ra khi node được cài bằng [gói nhị phân](https://www.rabbitmq.com/docs/install-generic-unix), còn công cụ CLI đến từ trình quản lý gói của máy như `apt` hoặc Homebrew.

Khi đó, công cụ CLI có [file enabled plugins](#enabled-plugins-file) khác với server, và thao tác sẽ thất bại với lỗi:

```bash
rabbitmq-plugins enable rabbitmq_top
Enabling plugins on node rabbit@warp10:
# =>  rabbitmq_top
# =>  The following plugins have been configured:
# =>    rabbitmq_management
# =>    rabbitmq_management_agent
# =>    rabbitmq_shovel
# =>    rabbitmq_shovel_management
# =>    rabbitmq_top
# =>    rabbitmq_web_dispatch
# =>  Applying plugin configuration to rabbit@warp10...
# =>  Error:
# =>  {:enabled_plugins_mismatch, '/path/to/installation1/etc/rabbitmq/enabled_plugins', '/path/to/installation2/etc/rabbitmq/enabled_plugins'}
```

Đường dẫn đầu tiên trong lỗi trên ứng với file enabled plugins mà `rabbitmq-plugins` dùng, đường dẫn thứ hai là file mà node RabbitMQ đích dùng.

Có thể dùng `rabbitmqctl environment` để xem đường dẫn file enabled plugins mà server thực sự dùng:

```bash
rabbitmq-plugins directories -s
# => Plugin archives directory: /path/to/rabbitmq/plugins
# => Plugin expansion directory: /path/to/node/node-plugins-expand
# => Enabled plugins file: /path/to/enabled_plugins
```

> *Ghi chú của người dịch:* ở trang gốc, câu chữ nhắc tới `rabbitmqctl environment` nhưng ví dụ lại dùng `rabbitmq-plugins directories -s`.

Các lý do phổ biến khác khiến không bật được plugin có thể là thư mục chứa [file plugin](#plugin-directories) và/hoặc thư mục [giải nén plugin](#plugin-expansion) không cấp đủ quyền cho người dùng chạy node server. Nói cách khác, node không dùng được các thư mục đó để hoàn tất việc kích hoạt và nạp plugin.

<a id="troubleshooting-cli-command-discovery"></a>
### Không tìm thấy lệnh CLI của plugin (CLI Commands From a Plugin are Not Discovered)

Khi tìm lệnh, công cụ CLI xem [file enabled plugins](#enabled-plugins-file) để xác định cần quét những plugin nào. Nếu plugin không có trong file đó, ví dụ vì nó được bật ngầm do là phụ thuộc của plugin khác, thì các lệnh CLI của nó **sẽ không được tìm thấy**.

<a id="plugin-tiers"></a>
## Các bậc plugin (Plugin Tiers)

Plugin đi kèm bản phân phối RabbitMQ thường được gọi là plugin bậc 1 (tier 1). Nếu dùng gói phân phối chuẩn, không cần [cài đặt](./06-13-installing-plugins.md) chúng, nhưng phải bật trước khi dùng.

Ngoài các plugin đi kèm server, đội ngũ RabbitMQ còn cung cấp bản tải nhị phân của một số plugin được tuyển chọn, do các tác giả trong cộng đồng đóng góp. Xem chi tiết ở [trang plugin cộng đồng](https://www.rabbitmq.com/community-plugins).

Còn có thể tìm thấy nhiều plugin khác trên GitHub, GitLab, Bitbucket và các dịch vụ tương tự.

<a id="tier1-plugins"></a>
## Plugin bậc 1 (lõi) trong RabbitMQ mã nguồn mở (Tier 1 (Core) Plugins in Open Source RabbitMQ)

Bảng dưới liệt kê các plugin bậc 1 (lõi) đi kèm RabbitMQ.

| Tên plugin | Mô tả |
| --- | --- |
| `rabbitmq_auth_backend_ldap` | Plugin xác thực và phân quyền dùng LDAP server bên ngoài. [Tài liệu của LDAP plugin](../../how-to-manage-rabbitmq/03-authentication-and-authorization/03-14-ldap.md) |
| `rabbitmq_auth_backend_oauth2` | Plugin xác thực và phân quyền dùng giao thức OAuth 2.0. [Tài liệu của OAuth 2.0 plugin](../../how-to-manage-rabbitmq/03-authentication-and-authorization/03-02-oauth2.md) |
| `rabbitmq_auth_backend_http` | Plugin xác thực và phân quyền dùng HTTP API bên ngoài. [README](https://github.com/rabbitmq/rabbitmq-server/blob/main/deps/rabbitmq_auth_backend_http/README.md) |
| `rabbitmq_auth_mechanism_ssl` | Plugin cơ chế xác thực, dùng SASL EXTERNAL để xác thực bằng chứng chỉ client TLS (x509). [README](https://github.com/rabbitmq/rabbitmq-server/blob/main/deps/rabbitmq_auth_mechanism_ssl/README.md) |
| `rabbitmq_consistent_hash_exchange` | Exchange kiểu consistent hashing. [README](https://github.com/rabbitmq/rabbitmq-server/blob/main/deps/rabbitmq_consistent_hash_exchange/README.md) |
| `rabbitmq_federation` | Nhắn tin mở rộng được qua mạng WAN và giữa các miền quản trị. [Tài liệu của federation plugin](./06-02-federation.md) |
| `rabbitmq_federation_management` | Hiển thị trạng thái federation trong management API và UI. Chỉ có ích khi dùng rabbitmq_federation cùng `rabbitmq_management`. Trong cluster không đồng nhất, nên cài nó trên cùng các node với rabbitmq_management. |
| `rabbitmq_jms_topic_exchange` | Loại exchange đặc biệt, dùng với [RabbitMQ JMS client](https://github.com/rabbitmq/rabbitmq-jms-client). |
| `rabbitmq_management` | API quản lý / giám sát qua HTTP, cùng giao diện trên trình duyệt. [Tài liệu của management plugin](./06-01-management.md) |
| `rabbitmq_management_agent` | Khi cài management plugin trên *một số* node trong cluster, phải bật `rabbitmq_management_agent` trên *mọi* node của cluster, nếu không sẽ không thu thập được thống kê của một số node. |
| `rabbitmq_mqtt` | Hỗ trợ MQTT 5 và 3.1.1. [Tài liệu của MQTT plugin](./06-11-mqtt.md) |
| `rabbitmq_prometheus` | Hỗ trợ giám sát bằng Prometheus. [Tài liệu giám sát bằng Prometheus plugin](../../how-to-monitor-rabbitmq/01-prometheus.md) |
| `rabbitmq_sharding` | Plugin cung cấp queue phân mảnh (sharded). Việc phân mảnh do exchange thực hiện, tức message được chia ra các queue "shard" bởi một exchange được định nghĩa là sharded. [README](https://github.com/rabbitmq/rabbitmq-server/blob/main/deps/rabbitmq_sharding/README.md). **Mẹo (tip):** nên cân nhắc dùng [stream và stream phân vùng](../04-streams/04-00-streams.md) thay cho plugin này. Chúng hướng tới cùng những trường hợp sử dụng, nhưng hiệu quả hơn nhiều khi dùng với client library giao thức RabbitMQ Stream. |
| `rabbitmq_shovel` | Plugin chuyển message từ queue trên một broker sang exchange trên broker khác. [Tài liệu của Shovel plugin](./06-06-shovel.md) |
| `rabbitmq_shovel_management` | Hiển thị trạng thái [Shovel](./06-06-shovel.md) trong management API và UI. Chỉ có ích khi dùng `rabbitmq_shovel` cùng `rabbitmq_management`. Trong cluster không đồng nhất, nên cài nó trên cùng các node với [management plugin](./06-00-plugins.md). |
| `rabbitmq_stomp` | Hỗ trợ [giao thức STOMP](http://stomp.github.io/stomp-specification-1.2.html) trong RabbitMQ. [Tài liệu của STOMP plugin](./06-09-stomp.md) |
| `rabbitmq_tracing` | Thêm tính năng theo vết message vào management plugin. Ghi log message từ [firehose](../../how-to-monitor-rabbitmq/03-firehose.md) theo vài định dạng. |
| `rabbitmq_trust_store` | Cung cấp kho tin cậy cho chứng chỉ x509 của client. [README](https://github.com/rabbitmq/rabbitmq-server/blob/main/deps/rabbitmq_trust_store/README.md) |
| `rabbitmq_web_stomp` | STOMP qua WebSocket: cầu nối đưa `rabbitmq_stomp` tới trình duyệt web bằng WebSocket. [Tài liệu của web-stomp plugin](./06-10-web-stomp.md) |
| `rabbitmq_web_mqtt` | MQTT qua WebSocket: cầu nối đưa [rabbitmq_mqtt](./06-11-mqtt.md) tới trình duyệt web bằng WebSocket. [Tài liệu của web-mqtt plugin](./06-12-web-mqtt.md) |
| `rabbitmq_web_stomp_examples` | Thêm vài ví dụ cơ bản cho `rabbitmq_web_stomp`: một dịch vụ "echo" đơn giản và một công cụ cộng tác cơ bản dựa trên canvas. [README](https://github.com/rabbitmq/rabbitmq-server/blob/main/deps/rabbitmq_web_stomp_examples/README.md) |
| `rabbitmq_web_mqtt_examples` | Thêm vài ví dụ cơ bản cho `rabbitmq_web_mqtt`: một dịch vụ "echo" đơn giản và một công cụ cộng tác cơ bản dựa trên canvas. [README](https://github.com/rabbitmq/rabbitmq-server/blob/main/deps/rabbitmq_web_mqtt_examples/README.md) |

<a id="commercial-plugins"></a>
## Plugin bổ sung trong VMware Tanzu RabbitMQ® (Additional Plugins in VMware Tanzu RabbitMQ®)

Bảng dưới liệt kê các plugin (hoặc ứng dụng Erlang) chỉ có trong [Tanzu RabbitMQ®](https://tanzu.vmware.com/rabbitmq). Xem chi tiết ở [Exclusive features in Tanzu RabbitMQ](https://techdocs.broadcom.com/us/en/vmware-tanzu/data-solutions/tanzu-rabbitmq-oci/4-2/tanzu-rabbitmq-oci-image/site-tanzu-rabbitmq-features.html).

| Plugin / ứng dụng Erlang | Mô tả |
| --- | --- |
| `inet_tcp_compress_dist` | Nén dữ liệu trong nội bộ cluster, giảm đáng kể lưu lượng giữa các node RabbitMQ. [Tài liệu](https://techdocs.broadcom.com/us/en/vmware-tanzu/data-solutions/tanzu-rabbitmq-oci/4-2/tanzu-rabbitmq-oci-image/site-clustering-compression-rabbitmq.html) |
| `rabbitmq_distributed_shovel` | Giải pháp thay cho `rabbitmq_shovel`, phân bố shovel trên mọi node của cluster, giúp mở rộng và chịu lỗi tốt hơn trong môi trường có nhiều shovel. [Tài liệu](https://techdocs.broadcom.com/us/en/vmware-tanzu/data-solutions/tanzu-rabbitmq-oci/4-2/tanzu-rabbitmq-oci-image/site-distributed-shovels.html) |
| `rabbitmq_schema_definition_sync` | Một phần của [Warm Standby Replication](https://techdocs.broadcom.com/us/en/vmware-tanzu/data-solutions/tanzu-rabbitmq-oci/4-2/tanzu-rabbitmq-oci-image/site-standby-replication-without-k8s.html). Liên tục nhân bản định nghĩa schema từ cluster upstream (chính) sang một hoặc nhiều cluster downstream (dự phòng) bằng AMQP 1.0. |
| `rabbitmq_warm_standby` | Cung cấp API thống nhất để bật và quản lý [Warm Standby Replication](https://techdocs.broadcom.com/us/en/vmware-tanzu/data-solutions/tanzu-rabbitmq-oci/4-2/tanzu-rabbitmq-oci-image/site-standby-replication-without-k8s.html) khi triển khai qua nhiều trung tâm dữ liệu. |
| `rabbitmq_web_amqp` | AMQP 1.0 qua WebSocket, cho phép ứng dụng chạy trên trình duyệt giao tiếp với RabbitMQ bằng AMQP 1.0. [Tài liệu](https://techdocs.broadcom.com/us/en/vmware-tanzu/data-solutions/tanzu-rabbitmq-oci/4-2/tanzu-rabbitmq-oci-image/site-web-amqp.html) |
| `rabbitmq_web_amqp_examples` | Ví dụ cơ bản về ứng dụng trình duyệt giao tiếp với RabbitMQ bằng AMQP 1.0 qua WebSocket. |

<a id="discontinued"></a>
## Đã ngừng phát triển (Discontinued)

Mọi plugin dưới đây **đã ngừng phát triển**. Chúng không còn đi kèm bản phân phối RabbitMQ và không còn được đội ngũ lõi RabbitMQ duy trì.

 * `rabbitmq_auth_backend_amqp`
 * `rabbitmq_management_visualiser`

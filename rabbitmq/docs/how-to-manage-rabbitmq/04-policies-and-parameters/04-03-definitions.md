# Export và import định nghĩa schema (Schema Definition Export and Import)

> Nguồn: <https://www.rabbitmq.com/docs/definitions>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="overview"></a>
## Tổng quan (Overview)

Node và cluster lưu các thông tin có thể coi là schema, metadata hoặc topology. User, vhost, queue, exchange, binding, tham số runtime đều thuộc nhóm này. Trong cách gọi của RabbitMQ, metadata này là **definitions** (định nghĩa).

Có thể [export](#export) definitions ra file rồi [import](#import) vào một cluster khác, hoặc dùng để [sao lưu](../09-operations/09-01-backup.md) schema hay tạo dữ liệu ban đầu.

Definitions được lưu trong cơ sở dữ liệu nội bộ và được nhân bản trên mọi node của cluster. Mỗi node trong cluster có bản sao riêng của toàn bộ definitions. Khi một phần definitions thay đổi, việc cập nhật được thực hiện trên mọi node trong một transaction duy nhất. Nghĩa là trong thực tế, có thể export definitions từ node bất kỳ với cùng kết quả.

[VMware Tanzu RabbitMQ](https://docs.vmware.com/en/VMware-Tanzu-RabbitMQ-for-Kubernetes/index.html) hỗ trợ [Warm Standby Replication](https://docs.vmware.com/en/VMware-Tanzu-RabbitMQ-for-Kubernetes/3.13/tanzu-rabbitmq-kubernetes/standby-replication.html) tới một cluster ở xa, giúp dễ dàng chạy một cluster dự phòng ấm (warm standby) để phục hồi sau thảm họa.

Import definitions lúc node khởi động là cách được khuyến nghị để [cấu hình sẵn node lúc triển khai](#import-on-boot).

<a id="export"></a>
## Export definitions (Definition Export)

Definitions được export thành file JSON theo một số cách.

 * [`rabbitmqctl export_definitions`](../01-cli/01-00-cli.md) là lựa chọn duy nhất không đòi hỏi bật [management plugin](../../how-to-use-rabbitmq/06-plugins/06-01-management.md)
 * [`rabbitmqadmin definitions export`](../01-cli/01-01-management-cli.md) dùng [HTTP API](../../how-to-use-rabbitmq/06-plugins/06-01-management.md#http-api)
 * Endpoint API `GET /api/definitions`
 * Có khung definitions ở trang Overview

Có thể export definitions cho một [virtual host](../02-configuration/02-03-vhosts.md) cụ thể hoặc cho toàn bộ cluster (mọi virtual host). Khi chỉ export definitions cho một virtual host, một số thông tin (nội dung của các virtual host khác, hoặc các user không có quyền nào trên virtual host đích) bị loại khỏi file export.

Dữ liệu user được export chứa hash mật khẩu cùng thông tin [hàm băm mật khẩu](../03-authentication-and-authorization/03-01-passwords.md). Dù dò mật khẩu bằng vét cạn với hàm băm như SHA-256 hoặc SHA-512 không phải việc hoàn toàn đơn giản, bản ghi user nên được **coi là thông tin nhạy cảm**.

Để export definitions bằng [`rabbitmqctl`](../01-cli/01-00-cli.md), dùng `rabbitmqctl export_definitions`:

**rabbitmqctl với bash**

```bash
# Does not require management plugin to be enabled
rabbitmqctl export_definitions /path/to/definitions.file.json
```

**rabbitmqctl với PowerShell**

```PowerShell
# Does not require management plugin to be enabled
rabbitmqctl.bat export_definitions /path/to/definitions.file.json
```

`rabbitmqadmin export` rất giống nhưng dùng HTTP API và tương thích với các phiên bản cũ hơn:

**rabbitmqadmin với bash**

```bash
# Requires management plugin to be enabled
rabbitmqadmin definitions export /path/to/definitions.file.json
```

**rabbitmqadmin với PowerShell**

```bash
# Requires management plugin to be enabled
rabbitmqadmin.exe definitions export /path/to/definitions.file.json
```

Trong ví dụ này, endpoint `GET /api/definitions` được dùng trực tiếp để export definitions của mọi virtual host trong cluster:

```bash
# Requires management plugin to be enabled,
# placeholders are used for credentials and hostname.
# Use HTTPS when possible.
curl -u {username}:{password} -X GET http://{hostname}:15672/api/definitions
```

Có thể pipe phản hồi của endpoint API trên vào [`jq`](https://stedolan.github.io/jq/) và các công cụ tương tự để có định dạng dễ đọc hơn:

```bash
# Requires management plugin to be enabled,
# placeholders are used for credentials and hostname.
# Use HTTPS when possible.
#
# jq is a 3rd party tool that must be available in PATH
curl -u {username}:{password} -X GET http://{hostname}:15672/api/definitions | jq
```

<a id="export-and-transform-definitions"></a>
## Export và biến đổi definitions (Export and Transform Definitions)

[`rabbitmqadmin` v2](../01-cli/01-01-management-cli.md) có cách export definitions rồi áp dụng một hoặc nhiều hàm biến đổi tiêu chuẩn lên kết quả.

Điều này hữu ích để loại các khóa liên quan tới classic queue mirroring (như `ha-mode`) khỏi một tập definitions lấy từ node 3.13.x, để che username và mật khẩu, hoặc để loại hẳn một số phần của file definitions.

Để chỉ định các phép biến đổi cần áp dụng, dùng tùy chọn `--transformations`, nhận danh sách tên thao tác được hỗ trợ, phân cách bằng dấu phẩy.

Bảng sau giải thích có những phép biến đổi nào và chúng làm gì:

| Tên phép biến đổi | Mô tả |
|--------------------------------|--------------------------------------------------------------|
| `strip_cmq_keys_from_policies` | Xóa mọi khóa liên quan tới classic queue mirroring (như `ha-mode`) khỏi mọi policy được export.<br/><br/>Phải theo sau bởi `drop_empty_policies` để bỏ các policy có định nghĩa trở nên rỗng (do đó không hợp lệ khi import) sau khi xóa mọi khóa liên quan tới classic queue mirroring |
| `drop_empty_policies`          | Nên dùng sau `strip_cmq_keys_from_policies` để bỏ các policy có định nghĩa trở nên rỗng (do đó không hợp lệ khi import) sau khi xóa mọi khóa liên quan tới classic queue mirroring |
| `obfuscate_usernames`          | Thay username và mật khẩu bằng giá trị giả.<br/><br/>Với username, các giá trị được dùng là: `obfuscated-username-1`, `obfuscated-username-2`, v.v.<br/><br/>Với mật khẩu, các giá trị được tạo là: `password-1`, `password-2`, v.v.<br/><br/>Phép biến đổi này cập nhật nhất quán cả phần users và phần permissions |
| `exclude_users`                | Bỏ mọi user khỏi kết quả. Thường dùng cùng `exclude_permissions` |
| `exclude_permissions`          | Bỏ mọi quyền khỏi kết quả. Thường dùng cùng `exclude_users` |
| `exclude_runtime_parameters`   | Bỏ mọi tham số runtime (gồm federation upstream, shovel, các thiết lập WSR và SDS trong Tanzu RabbitMQ) khỏi kết quả |
| `exclude_policies`             | Bỏ mọi policy khỏi kết quả |
| `no_op`                        | Không làm gì. Có thể dùng làm mặc định trong danh sách phép biến đổi được tính động, vd. trong script |

### Ví dụ (Examples)

Lệnh sau áp dụng hai phép biến đổi tên `strip_cmq_keys_from_policies` và `drop_empty_policies`, bỏ mọi khóa policy liên quan tới classic queue mirroring mà node RabbitMQ 3.13 hỗ trợ, rồi loại các policy không còn khóa nào (có định nghĩa rỗng):

```shell
# strips classic mirrored queue-related policy keys from the exported definitions, then prints them
# to the standard output stream
rabbitmqadmin definitions export --stdout --transformations strip_cmq_keys_from_policies,drop_empty_policies
```

Ví dụ sau export definitions không có user và quyền:

```shell
# removes users and user permissions from the exported definitions, then prints them
# to the standard output stream
rabbitmqadmin definitions export --stdout --transformations exclude_users,exclude_permissions
```

Để export definitions với username được thay bằng giá trị giả (username: `obfuscated-username-1`, `obfuscated-username-2`, v.v.; mật khẩu: `password-1`, `password-2`, v.v.), dùng phép biến đổi `obfuscate_usernames`:

```shell
rabbitmqadmin definitions export --file /path/to/definitions.file.json --transformations obfuscate_usernames
```

<a id="import"></a>
## Import definitions (Definition Import)

Để import definitions bằng [`rabbitmqctl`](../01-cli/01-00-cli.md), dùng `rabbitmqctl import_definitions`:

**rabbitmqctl với bash**

```bash
# Does not require management plugin to be enabled
rabbitmqctl import_definitions /path/to/definitions.file.json
```

**rabbitmqctl với PowerShell**

```PowerShell
# Does not require management plugin to be enabled
rabbitmqctl.bat import_definitions /path/to/definitions.file.json
```

`rabbitmqadmin definitions import` là lệnh tương đương qua HTTP API:

**rabbitmqadmin với bash**

```bash
# Requires management plugin to be enabled
rabbitmqadmin definitions import /path/to/definitions.file.json
```

**rabbitmqadmin với PowerShell**

```bash
# Requires management plugin to be enabled
rabbitmqadmin.exe definitions import /path/to/definitions.file.json
```

Cũng có thể dùng trực tiếp endpoint API `POST /api/definitions`:

```bash
# Requires management plugin to be enabled,
# placeholders are used for credentials and hostname.
# Use HTTPS when possible.
curl -u {username}:{password} -H "Content-Type: application/json" -X POST -T /path/to/definitions.file.json http://{hostname}:15672/api/definitions
```

<a id="import-on-boot"></a>
## Import definitions lúc node khởi động (Definition Import at Node Boot Time)

Có thể import file definitions trong hoặc sau lúc node khởi động. Trong cluster nhiều node, import lúc khởi động có thể, và trong thực tế sẽ, khiến các node làm công việc lặp lại khi khởi động. Điều này không đáng lo với file definitions nhỏ, nhưng với file lớn hơn, nên [import definitions sau khi node khởi động](#import-after-boot), khi cluster đã được triển khai (hình thành).

Các bản phát hành hiện đại hỗ trợ import definitions trực tiếp trong phần lõi, không cần [cấu hình sẵn](../../how-to-use-rabbitmq/06-plugins/06-00-plugins.md#enabled-plugins-file) [management plugin](../../how-to-use-rabbitmq/06-plugins/06-01-management.md).

Để import definitions từ file cục bộ lúc node khởi động, trỏ khóa cấu hình `definitions.local.path` tới đường dẫn của một file JSON definitions đã export trước đó:

```ini
# Does not require management plugin to be enabled.
definitions.import_backend = local_filesystem
definitions.local.path = /path/to/definitions/defs.json
```

Có thể import definitions từ một URL truy cập được qua HTTPS lúc node khởi động. Đặt khóa cấu hình `definitions.import_backend` là https và `definitions.https.url` là một URL hợp lệ nơi có file JSON definitions.

```ini
# Does not require management plugin to be enabled.
definitions.import_backend = https
definitions.https.url = https://raw.githubusercontent.com/rabbitmq/sample-configs/main/queues/5k-queues.json
# client-side TLS options for definition import
definitions.tls.versions.1 = tlsv1.2
```

<a id="import-on-boot-nuances"></a>
### Các điểm tinh tế khi import definitions lúc khởi động (Nuances of Boot-time Definition Import)

Việc import definitions diễn ra sau khi kích hoạt plugin. Nghĩa là các definitions liên quan tới plugin (vd. Shovel động, exchange kiểu tùy chỉnh, v.v.) có thể được import lúc khởi động.

Các definitions trong file không ghi đè bất cứ thứ gì đã có trong broker.

Nếu một node trống (chưa khởi tạo) import file definitions, nó sẽ không tạo virtual host và user mặc định. Trong môi trường **test hoặc QA**, có thể tạo user mặc định tương đương qua chính file definitions đó.

Với hệ thống **production**, phải tạo và dùng một user mới với thông tin xác thực riêng.

Đoạn dưới đây minh họa cách sửa file definitions để "tạo lại" user mặc định, theo mặc định chỉ kết nối được từ `localhost`:

```javascript
    "users": [
        {
            "name": "guest",
            "password_hash": "9/1i+jKFRpbTRV1PtRnzFFYibT3cEpP92JeZ8YKGtflf4e/u",
            "tags": ["administrator"]
        }
    ],
    "permissions":[
        {
            "user":"guest",
            "vhost":"/",
            "configure":".*",
            "read":".*",
            "write":".*"}
    ],
```

<a id="import-on-boot-skip-if-unchanged"></a>
### Tránh import lúc khởi động nếu nội dung definitions không đổi (Avoid Boot Time Import if Definition Contents Have Not Changed)

Theo mặc định, mọi node trong cluster đều import definitions vô điều kiện. Trong nhiều môi trường, file definitions hiếm khi thay đổi. Khi đó, chỉ nên import khi nội dung file definitions thực sự thay đổi.

Có thể làm vậy bằng cách đặt khóa cấu hình `definitions.skip_if_unchanged` là `true`:

```ini
# when set to true, definition import will only happen
# if definition file contents change
definitions.skip_if_unchanged = true

definitions.import_backend = local_filesystem
definitions.local.path = /path/to/definitions/defs.json
```

Tính năng này hoạt động với cả file riêng lẻ và thư mục:

```ini
# when set to true, definition import will only happen
# if definition file contents change
definitions.skip_if_unchanged = true

definitions.import_backend = local_filesystem
definitions.local.path = /path/to/definitions/conf.d/
```

Cơ chế import từ endpoint HTTPS cũng hỗ trợ nó:

```ini
# when set to true, definition import will only happen
# if definition file contents change
definitions.skip_if_unchanged = true

definitions.import_backend = https
definitions.https.url = https://some.endpoint/path/to/rabbitmq.definitions.json

definitions.tls.verify     = verify_peer
definitions.tls.fail_if_no_peer_cert = true

definitions.tls.cacertfile = /path/to/ca_certificate.pem
definitions.tls.certfile   = /path/to/client_certificate.pem
definitions.tls.keyfile    = /path/to/client_key.pem
```

<a id="import-after-boot"></a>
## Import definitions sau khi node khởi động (Definition Import After Node Boot)

Các bản cài dùng phiên bản cũ hơn, không có tính năng import definitions tích hợp sẵn, có thể import definitions ngay sau khi node khởi động bằng cách kết hợp hai lệnh CLI:

```bash
# await startup for up to 5 minutes
rabbitmqctl await_startup --timeout 300

# import definitions using rabbitmqctl
rabbitmqctl import_definitions /path/to/definitions.file.json

# OR, import using rabbitmqadmin
# Requires management plugin to be enabled
rabbitmqadmin definitions import /path/to/definitions.file.json
```

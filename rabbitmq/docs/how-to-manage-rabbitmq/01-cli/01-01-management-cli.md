# rabbitmqadmin v2, công cụ dòng lệnh cho HTTP API (rabbitmqadmin v2, a Command Line Tool for the HTTP API)

> Nguồn: <https://www.rabbitmq.com/docs/management-cli>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

[`rabbitmqadmin` v2](https://github.com/rabbitmq/rabbitmqadmin-ng) là công cụ dòng lệnh dùng HTTP API.

Nó hỗ trợ nhiều thao tác có trong management UI:

 * Liệt kê đối tượng (virtual host, user, queue, stream, quyền, policy, v.v.)
 * Tạo đối tượng
 * Xóa đối tượng
 * Xem metric của cluster và node
 * Chạy [health check](../../how-to-monitor-rabbitmq/monitoring.md#health-checks)
 * Liệt kê trạng thái [feature flag](https://www.rabbitmq.com/docs/feature-flags)
 * Liệt kê [tính năng bị phản đối](https://www.rabbitmq.com/docs/deprecated-features) đang được dùng trong cluster
 * Export, biến đổi và import [definition](../04-policies-and-parameters/04-03-definitions.md)
 * Thao tác với [shovel](../../how-to-use-rabbitmq/06-plugins/06-06-shovel.md)
 * Thao tác với [federation upstream](../../how-to-use-rabbitmq/06-plugins/06-02-federation.md) và link
 * Đóng connection
 * Cân bằng lại leader của queue giữa các node trong cluster

Lưu ý rằng `rabbitmqadmin` không thay thế [rabbitmqctl](https://www.rabbitmq.com/docs/man/rabbitmqctl.8) hay [rabbitmq-plugins](https://www.rabbitmq.com/docs/man/rabbitmq-plugins.8), vì HTTP API cố ý không cung cấp một số thao tác.

<a id="rabbitmqadmin-v2"></a>
## `rabbitmqadmin` v2 (`rabbitmqadmin` v2)

[Thế hệ này của `rabbitmqadmin`](https://github.com/rabbitmq/rabbitmqadmin-ng) là một dự án độc lập, có chu kỳ phát triển riêng, không phụ thuộc vào chu kỳ của RabbitMQ.

Nó được phân phối dưới dạng file thực thi native.

### Tải về (Downloads)

File thực thi cho Linux x86-64, Linux aarch64, macOS aarch64 và Windows x86-64 được phân phối qua [GitHub releases](https://github.com/rabbitmq/rabbitmqadmin-ng/releases).

`rabbitmqadmin` cũng có trong [Homebrew tap của đội ngũ RabbitMQ](https://github.com/rabbitmq/homebrew-tap):

```bash
brew tap rabbitmq/tap
brew install rabbitmqadmin
```

### Tương thích với các dòng RabbitMQ (RabbitMQ Series Compatibility)

Từ `rabbitmqadmin` 2.26.0, công cụ dùng được với các dòng phát hành RabbitMQ sau:

 * 4.x
 * 3.13.x
 * 3.12.x

Không phải dòng nào cũng hỗ trợ mọi lệnh và đối số, vì các dòng cũ không có những endpoint HTTP API mới hơn (hoặc không hỗ trợ một số tham số của endpoint đã có).

<a id="usage"></a>
## Cách dùng (Usage)

### Tìm hiểu các nhóm lệnh và lệnh con (Explore Available Command Groups and Sub-Commands)

Để xem có những nhóm lệnh nào, dùng

```shell
rabbitmqadmin help
```

lệnh này in ra danh sách nhóm lệnh:

```
Usage: rabbitmqadmin [OPTIONS] <COMMAND>

Commands:
  auth_attempts        Authentication attempt statistics
  bindings             Operations on bindings
  channels             Operations on channels
  close                Closes connections
  config_file          Operations on the local configuration file
  connections          Operations on connections
  declare              Creates or declares objects
  definitions          Operations on definitions (everything except for messages: virtual hosts, queues, streams, exchanges, bindings, users, etc)
  delete               Deletes objects
  deprecated_features  Operations on deprecated features
  exchanges            Operations on exchanges
  export               See 'definitions export'
  feature_flags        Operations on feature flags
  federation           Operations on federation upstreams and links
  global_parameters    Operations on global runtime parameters
  health_check         Runs health checks
  import               See 'definitions import'
  list                 Lists objects
  nodes                Node operations
  operator_policies    Operations on operator policies
  parameters           Operations on runtime parameters
  passwords            Operations on passwords
  permissions          Operations on user permissions
  plugins              List enabled plugins
  policies             Operations on policies
  purge                Purges queues
  queues               Operations on queues
  rebalance            Rebalancing of leader replicas
  show                 Overview, memory footprint breakdown, and more
  shovels              Operations on shovels
  streams              Operations on streams
  tanzu                Tanzu RabbitMQ-specific commands
  users                Operations on users
  user_limits          Operations on per-user (resource) limits
  vhosts               Virtual host operations
  vhost_limits         Operations on virtual host (resource) limits
  help                 Print this message or the help of the given subcommand(s)
```

Để xem các lệnh trong một nhóm cụ thể, dùng

```shell
rabbitmqadmin {group name} help
```

### Tìm hiểu CLI bằng `help`, `--help` (Explore the CLI with `help`, `--help`)

Để biết có những nhóm lệnh và lệnh cụ thể nào, chạy

``` shell
rabbitmqadmin help
```

Có thể thêm cờ `--help` vào sau một lệnh hoặc lệnh con để xem tài liệu của riêng lệnh đó:

```shell
rabbitmqadmin queues declare --help
# => creates or declares things
# =>
# => Usage: rabbitmqadmin declare [object]
# => ...
```

Ngoài ra, có thể đưa tên lệnh cho lệnh con `help`. Cách này tương đương với việc thêm `--help` vào cuối tên lệnh:

```shell
rabbitmqadmin queues help declare
# => creates or declares things
# =>
# => Usage: rabbitmqadmin declare [object]
# => ...
```

Các ví dụ cụ thể hơn có ở các phần bên dưới.

### Dùng tương tác và dùng trong script (Interactive vs. Use in Scripts)

Giống phiên bản gốc, `rabbitmqadmin` v2 trước hết được làm cho con người dùng tương tác. Nhiều lệnh in ra bảng có định dạng, ví dụ:

```shell
rabbitmqadmin show overview
```

sẽ in ra một bảng trông như sau:

```
┌───────────────────────────────────────────────────────────────────┬─────────────────────────────────────────────────────────────────────────────────────────────────┐
│ Overview                                                                                                                                                            │
├───────────────────────────────────────────────────────────────────┼─────────────────────────────────────────────────────────────────────────────────────────────────┤
│ key                                                               │ value                                                                                           │
├───────────────────────────────────────────────────────────────────┼─────────────────────────────────────────────────────────────────────────────────────────────────┤
│ Product name                                                      │ RabbitMQ                                                                                        │
├───────────────────────────────────────────────────────────────────┼─────────────────────────────────────────────────────────────────────────────────────────────────┤
│ Product version                                                   │ 4.4.2                                                                                           │
├───────────────────────────────────────────────────────────────────┼─────────────────────────────────────────────────────────────────────────────────────────────────┤
│ RabbitMQ version                                                  │ 4.4.2                                                                                           │
├───────────────────────────────────────────────────────────────────┼─────────────────────────────────────────────────────────────────────────────────────────────────┤
│ Erlang version                                                    │ 27.3.4                                                                                          │
├───────────────────────────────────────────────────────────────────┼─────────────────────────────────────────────────────────────────────────────────────────────────┤
│ Erlang details                                                    │ Erlang/OTP 27 [erts-15.2.7] [source] [64-bit] [smp:10:10] [ds:10:10:10] [async-threads:1] [jit] │
├───────────────────────────────────────────────────────────────────┼─────────────────────────────────────────────────────────────────────────────────────────────────┤
│ Connections (total)                                               │ 0                                                                                               │
├───────────────────────────────────────────────────────────────────┼─────────────────────────────────────────────────────────────────────────────────────────────────┤
│ AMQP 0-9-1 channels (total)                                       │ 0                                                                                               │
├───────────────────────────────────────────────────────────────────┼─────────────────────────────────────────────────────────────────────────────────────────────────┤
│ Queues and streams (total)                                        │ 1                                                                                               │
├───────────────────────────────────────────────────────────────────┼─────────────────────────────────────────────────────────────────────────────────────────────────┤
│ Consumers (total)                                                 │ 0                                                                                               │
├───────────────────────────────────────────────────────────────────┼─────────────────────────────────────────────────────────────────────────────────────────────────┤
│ Messages (total)                                                  │ 0                                                                                               │
├───────────────────────────────────────────────────────────────────┼─────────────────────────────────────────────────────────────────────────────────────────────────┤
│ Messages ready for delivery (total)                               │ 0                                                                                               │
├───────────────────────────────────────────────────────────────────┼─────────────────────────────────────────────────────────────────────────────────────────────────┤
│ Messages delivered but unacknowledged by consumers (total)        │ 0                                                                                               │
├───────────────────────────────────────────────────────────────────┼─────────────────────────────────────────────────────────────────────────────────────────────────┤
│ Publishing (ingress) rate (global)                                │                                                                                                 │
├───────────────────────────────────────────────────────────────────┼─────────────────────────────────────────────────────────────────────────────────────────────────┤
│ Publishing confirm rate (global)                                  │                                                                                                 │
├───────────────────────────────────────────────────────────────────┼─────────────────────────────────────────────────────────────────────────────────────────────────┤
│ Consumer delivery (egress) rate (global)                          │                                                                                                 │
├───────────────────────────────────────────────────────────────────┼─────────────────────────────────────────────────────────────────────────────────────────────────┤
│ Consumer delivery in automatic acknowledgement mode rate (global) │                                                                                                 │
├───────────────────────────────────────────────────────────────────┼─────────────────────────────────────────────────────────────────────────────────────────────────┤
│ Consumer acknowledgement rate (global)                            │                                                                                                 │
├───────────────────────────────────────────────────────────────────┼─────────────────────────────────────────────────────────────────────────────────────────────────┤
│ Unroutable messages: returned-to-publisher rate (global)          │                                                                                                 │
├───────────────────────────────────────────────────────────────────┼─────────────────────────────────────────────────────────────────────────────────────────────────┤
│ Unroutable messages: dropped rate (global)                        │                                                                                                 │
├───────────────────────────────────────────────────────────────────┼─────────────────────────────────────────────────────────────────────────────────────────────────┤
│ Cluster tags                                                      │ "core": "8"                                                                                     │
│                                                                   │ "env": "development"                                                                            │
│                                                                   │ "machine": "X8Y33L97DQ"                                                                         │
│                                                                   │                                                                                                 │
├───────────────────────────────────────────────────────────────────┼─────────────────────────────────────────────────────────────────────────────────────────────────┤
│ Node tags                                                         │ "environment": "production"                                                                     │
│                                                                   │ "purpose": "iot_ingress"                                                                        │
│                                                                   │ "region": "ca-central-1"                                                                        │
│                                                                   │ "series": "4.1.x"                                                                               │
│                                                                   │                                                                                                 │
└───────────────────────────────────────────────────────────────────┴─────────────────────────────────────────────────────────────────────────────────────────────────┘
```

Dễ thấy rằng phân tích đầu ra như vậy trong script sẽ khó.

Vì lý do này, `rabbitmqadmin` v2 có thể in kết quả theo cách thân thiện hơn nhiều với script nếu truyền cờ `--non-interactive`. Đây là cờ toàn cục nên phải đặt trước tên lệnh và lệnh con:

```shell
rabbitmqadmin --non-interactive show overview
```

Đầu ra của lệnh trên không có đường viền bảng, nhờ đó dễ phân tích hơn nhiều:

```
key
Product name                                                      RabbitMQ
Product version                                                   4.4.2
RabbitMQ version                                                  4.4.2
Erlang version                                                    27.3.4
Erlang details                                                    Erlang/OTP 27 [erts-15.2.7] [source] [64-bit] [smp:10:10] [ds:10:10:10] [async-threads:1] [jit]
```

### Lấy thông tin cơ bản của node (Retrieve Basic Node Information)

``` shell
rabbitmqadmin show overview
```

sẽ hiển thị thông tin thiết yếu của node dưới dạng bảng.

### Lấy thông tin mở/đóng connection, queue/stream, channel (Retrieve Connection, Queue/Stream, Channel Churn Information)

Giúp đánh giá [metric mở/đóng (churn)](../../how-to-use-rabbitmq/07-protocols/07-02-connections.md#high-connection-churn) của connection, queue/stream và channel trong cluster.

``` shell
rabbitmqadmin show churn
```

### Liệt kê node của cluster (List Cluster Nodes)

``` shell
rabbitmqadmin nodes list
```

### Liệt kê virtual host (List Virtual Hosts)

``` shell
rabbitmqadmin vhosts list
```

### Liệt kê user (List Users)

``` shell
rabbitmqadmin users list
```

### Tạo user (Create a User)

```shell
rabbitmqadmin users declare --name "a-user" --password "secure-password" --tags "monitoring,policymaker"
```

Tạo user bằng hash của mật khẩu (khuyến nghị):

```shell
# Create user with password hash (recommended)
# Use 'rabbitmqadmin passwords salt_and_hash "my-password"' to generate the hash
rabbitmqadmin users declare --name "a-user" --password-hash "$2b$12$abcdefghijklmnopqrstuvwxyz" --tags "administrator"
```

> *Ghi chú của người dịch:* trong bash, các đoạn như `$2` và `$12` nằm trong dấu ngoặc kép sẽ bị shell thay thế. Khi tự chạy, hãy đặt hash trong dấu nháy đơn. Giá trị ở ví dụ chỉ để minh họa; hãy dùng hash do lệnh `passwords salt_and_hash` sinh ra (xem [Băm mật khẩu](#password-hashing)).

### Xóa user (Delete a User)

```shell
rabbitmqadmin users delete --name "a-user"
```

Xóa kiểu idempotent (không báo lỗi nếu user không tồn tại):

```shell
# Idempotent deletion (does not fail if the user doesn't exist)
rabbitmqadmin users delete --name "a-user" --idempotently
```

### Liệt kê quyền của user (List User Permissions)

Xem [hướng dẫn kiểm soát truy cập](../03-authentication-and-authorization/03-00-access-control.md#authorisation) để biết thêm về quyền.

```shell
# List permissions for all users
rabbitmqadmin permissions list
```

```shell
# Alternative: list all permissions using the 'users permissions' command
rabbitmqadmin users permissions
```

### Cấp quyền cho user (Grant User Permissions)

Xem [hướng dẫn kiểm soát truy cập](../03-authentication-and-authorization/03-00-access-control.md#grant-permissions) để biết thêm về việc cấp quyền.

```shell
# Grant permissions to a user for a virtual host
rabbitmqadmin --vhost "events" permissions declare --username "a-user" --configure ".*" --read ".*" --write ".*"
```

Cấp quyền hạn chế (chỉ đọc với một số queue nhất định):

```shell
# Grant limited permissions (read-only for specific queues)
rabbitmqadmin --vhost "events" permissions declare --username "monitoring" --configure "" --read "^metrics\\..*" --write ""
```

### Thu hồi quyền của user (Revoke User Permissions)

Xem [hướng dẫn kiểm soát truy cập](../03-authentication-and-authorization/03-00-access-control.md#authorisation) để biết thêm về quyền.

```shell
# Revoke all permissions for a user in a virtual host
rabbitmqadmin --vhost "events" permissions delete --username "a-user"
```

```shell
# Idempotent revocation (does not fail if permissions don't exist)
rabbitmqadmin --vhost "events" permissions delete --username "a-user" --idempotently
```

### Liệt kê connection của user (List User Connections)

```shell
# List connections for a specific user
rabbitmqadmin users connections --username "a-user"
```

### Liệt kê queue (List Queues)

``` shell
rabbitmqadmin queues list
```

``` shell
rabbitmqadmin --vhost "monitoring" queues list
```

### Liệt kê exchange (List Exchanges)

``` shell
rabbitmqadmin exchanges list
```

``` shell
rabbitmqadmin --vhost "events" exchanges list
```

### Liệt kê binding (List Bindings)

``` shell
rabbitmqadmin bindings list
```

``` shell
rabbitmqadmin --vhost "events" bindings list
```

### Bind queue với exchange (Bind a Queue to an Exchange)

```shell
rabbitmqadmin --vhost "events" bindings declare --source "events.topic" --destination-type "queue" --destination "target.queue" --routing-key "events.order.created"
```

### Bind exchange nguồn với exchange đích (Bind a Source Exchange to a Destination Exchange)

```shell
rabbitmqadmin --vhost "events" bindings declare --source "events.topic" --destination-type "exchange" --destination "events.fanout" --routing-key "events.*"
```

### Xóa binding (Delete a Binding)

```shell
rabbitmqadmin --vhost "events" bindings delete --source "events.topic" --destination-type "queue" --destination "target.queue" --routing-key "events.order.created"
```

### Bind exchange với queue hoặc exchange khác (Bind an Exchange to a Queue or Another Exchange)

Lệnh `exchanges bind` là cách khác của `bindings declare`:

```shell
rabbitmqadmin --vhost "events" exchanges bind --source "events.topic" --destination-type "queue" --destination "events.processing" --routing-key "user.created"
```

```shell
rabbitmqadmin --vhost "events" exchanges bind --source "events.fanout" --destination-type "exchange" --destination "events.archived" --routing-key ""
```

### Gỡ bind exchange khỏi queue hoặc exchange khác (Unbind an Exchange from a Queue or Another Exchange)

Lệnh `exchanges unbind` là cách khác của `bindings delete`:

```shell
rabbitmqadmin --vhost "events" exchanges unbind --source "events.topic" --destination-type "queue" --destination "events.processing" --routing-key "user.created"
```

```shell
rabbitmqadmin --vhost "events" exchanges unbind --source "events.fanout" --destination-type "exchange" --destination "events.archived" --routing-key ""
```

### Tạo virtual host (Create a Virtual Host)

```shell
rabbitmqadmin vhosts declare --name "vh-789" --default-queue-type "quorum" --description "Used to reproduce issue #789"
```

### Xóa virtual host (Delete a Virtual Host)

```shell
rabbitmqadmin vhosts delete --name "vh-789"
```

Với `--idempotently`, phản hồi 404 Not Found không bị coi là lỗi:

```shell
# --idempotently means that 404 Not Found responses will not be  considered errors
rabbitmqadmin vhosts delete --name "vh-789" --idempotently
```

### Xóa nhiều virtual host (Delete Multiple Virtual Hosts)

> **Nguy hiểm (danger)**
>
> **ĐÂY LÀ THAO TÁC PHÁ HỦY CỰC KỲ NGUY HIỂM VÀ PHẢI DÙNG HẾT SỨC CẨN THẬN.**
>
> Lệnh này xóa MỌI virtual host khớp với mẫu biểu thức chính quy được cung cấp. TOÀN BỘ dữ liệu trong các virtual host đó sẽ mất vĩnh viễn, gồm:
>
> * Queue, stream và partitioned stream
> * Exchange và binding
> * Message
> * Quyền của user
> * Federation upstream và link
> * Shovel
> * Policy và operator policy
> * Runtime parameter
>
> **LUÔN dùng `--dry-run` trước để xác minh những gì sẽ bị xóa, rồi mới xóa thật.**

LUÔN chạy với `--dry-run` trước để xem những gì sẽ bị xóa:

```shell
# ALWAYS run with --dry-run first to see what would be deleted
rabbitmqadmin vhosts delete_multiple --name-pattern "^test-.*" --dry-run
```

Sau khi xác minh bằng `--dry-run`, dùng `--approve` để xóa thật. Ví dụ này xóa MỌI virtual host có tên bắt đầu bằng "test-":

```shell
# After verifying with --dry-run, use --approve to perform the actual deletion
# This will delete ALL virtual hosts whose names start with "test-"
rabbitmqadmin vhosts delete_multiple --name-pattern "^test-.*" --approve
```

> **Lưu ý (note)**
>
> Virtual host mặc định (`/`) luôn được giữ lại và không bao giờ bị lệnh này xóa, kể cả khi nó khớp với mẫu.

### Bật bảo vệ chống xóa virtual host (Enable Virtual Host Deletion Protection)

Bảo vệ chống xóa ngăn virtual host bị xóa nhầm. Tính năng này hữu ích để bảo vệ các virtual host production quan trọng.

Xem [hướng dẫn về virtual host](../02-configuration/02-03-vhosts.md#deletion-protection) để biết thêm về bảo vệ chống xóa.

```shell
rabbitmqadmin vhosts enable_deletion_protection --name "production"
```

```shell
# Enable deletion protection for multiple critical virtual hosts
rabbitmqadmin vhosts enable_deletion_protection --name "production"
rabbitmqadmin vhosts enable_deletion_protection --name "staging"
```

### Tắt bảo vệ chống xóa virtual host (Disable Virtual Host Deletion Protection)

Xem [hướng dẫn về virtual host](../02-configuration/02-03-vhosts.md#deletion-protection) để biết thêm về bảo vệ chống xóa.

```shell
rabbitmqadmin vhosts disable_deletion_protection --name "production"
```

### Liệt kê giới hạn của virtual host (List Virtual Host Limits)

```shell
# List limits for all virtual hosts
rabbitmqadmin vhost_limits list
```

```shell
# List limits for a specific virtual host
rabbitmqadmin --vhost "events" vhost_limits list
```

### Đặt giới hạn cho virtual host (Set a Virtual Host Limit)

Giới hạn số connection tối đa:

```shell
# Set a limit on maximum number of connections
rabbitmqadmin --vhost "events" vhost_limits declare --name "max-connections" --value 100
```

Giới hạn số queue tối đa:

```shell
# Set a limit on maximum number of queues
rabbitmqadmin --vhost "events" vhost_limits declare --name "max-queues" --value 500
```

### Xóa giới hạn của virtual host (Delete a Virtual Host Limit)

```shell
rabbitmqadmin --vhost "events" vhost_limits delete --name "max-connections"
```

### Liệt kê giới hạn của user (List User Limits)

```shell
# List limits for all users
rabbitmqadmin user_limits list
```

```shell
# List limits for a specific user
rabbitmqadmin user_limits list --username "a-user"
```

```shell
# Alternative using the 'users' command group
rabbitmqadmin users limits --username "a-user"
```

### Đặt giới hạn cho user (Set a User Limit)

Giới hạn số connection tối đa của một user:

```shell
# Set a limit on maximum number of connections for a user
rabbitmqadmin user_limits declare --username "a-user" --name "max-connections" --value 10
```

Giới hạn số channel tối đa của một user:

```shell
# Set a limit on maximum number of channels for a user
rabbitmqadmin user_limits declare --username "a-user" --name "max-channels" --value 50
```

### Xóa giới hạn của user (Delete a User Limit)

```shell
rabbitmqadmin user_limits delete --username "a-user" --name "max-connections"
```

### Khai báo queue (Declare a Queue)

```shell
rabbitmqadmin --vhost "events" queues declare --name "target.quorum.queue.name" --type "quorum" --durable true
```

```shell
rabbitmqadmin --vhost "events" queues declare --name "target.stream.name" --type "stream" --durable true
```

```shell
rabbitmqadmin --vhost "events" queues declare --name "target.classic.queue.name" --type "classic" --durable true --auto-delete false
```

### Liệt kê stream (List Streams)

``` shell
rabbitmqadmin streams list
```

``` shell
# List streams in a specific virtual host
rabbitmqadmin --vhost "events" streams list
```

### Khai báo stream (Declare a Stream)

```shell
rabbitmqadmin --vhost "events" streams declare --name "events.stream" --expiration "3D"
```

### Xóa stream (Delete a Stream)

```shell
rabbitmqadmin --vhost "events" streams delete --name "events.stream"
```

### Xem chi tiết stream (Show Stream Details)

```shell
rabbitmqadmin --vhost "events" streams show --name "events.stream"
```

Chỉ hiển thị một số cột:

```shell
# Show only specific columns
rabbitmqadmin --vhost "events" streams show --name "events.stream" --columns "name,messages,consumers"
```

### Xóa sạch message trong queue (Purge a Queue)

```shell
rabbitmqadmin --vhost "events" queues purge --name "target.queue.name"
```

### Xóa queue (Delete a Queue)

``` shell
rabbitmqadmin --vhost "events" queues delete --name "target.queue.name"
```

``` shell
# --idempotently means that 404 Not Found responses will not be considered errors
rabbitmqadmin --vhost "events" queues delete --name "target.queue.name" --idempotently
```

### Xem chi tiết queue (Show Queue Details)

```shell
rabbitmqadmin --vhost "events" queues show --name "target.queue.name"
```

Chỉ hiển thị một số cột:

```shell
# Show only specific columns
rabbitmqadmin --vhost "events" queues show --name "target.queue.name" --columns "name,type,messages,consumers"
```

### Khai báo exchange (Declare an Exchange)

```shell
rabbitmqadmin --vhost "events" exchanges declare --name "events.all_types.topic" --type "topic" --durable true
```

```shell
rabbitmqadmin --vhost "events" exchanges declare --name "events.all_type.uncategorized" --type "fanout" --durable true --auto-delete false
```

```shell
rabbitmqadmin --vhost "events" exchanges declare --name "local.random.c60bda92" --type "x-local-random" --durable true
```

### Xóa exchange (Delete an Exchange)

``` shell
rabbitmqadmin --vhost "events" exchanges delete --name "target.exchange.name"
```

``` shell
# --idempotently means that 404 Not Found responses will not be  considered errors
rabbitmqadmin --vhost "events" exchanges delete --name "target.exchange.name" --idempotently
```

### Liệt kê connection (List Connections)

``` shell
rabbitmqadmin connections list
```

``` shell
# List connections for a specific virtual host
rabbitmqadmin --vhost "events" connections list
```

```shell
# List connections for a specific user
rabbitmqadmin connections list_of_user --username "a-user"
```

### Đóng một connection (Close a Connection)

``` shell
rabbitmqadmin connections close --name "127.0.0.1:5672 -> 127.0.0.1:59876"
```

Cách khác, dùng nhóm lệnh `close`:

```shell
# Alternative using the 'close' command group
rabbitmqadmin close connection --name "127.0.0.1:5672 -> 127.0.0.1:59876"
```

### Đóng mọi connection của một user (Close All Connections for a User)

``` shell
rabbitmqadmin connections close_of_user --username "a-user"
```

Cách khác, dùng nhóm lệnh `close`:

```shell
# Alternative using the 'close' command group
rabbitmqadmin close user_connections --username "a-user"
```

### Liệt kê channel (List Channels)

``` shell
rabbitmqadmin channels list
```

``` shell
# List channels in a specific virtual host
rabbitmqadmin --vhost "events" channels list
```

### Liệt kê consumer (List Consumers)

```shell
rabbitmqadmin consumers list
```

```shell
# List consumers in a specific virtual host
rabbitmqadmin --vhost "events" consumers list
```

### Xem chi tiết mức dùng bộ nhớ của node (Inspect Node Memory Breakdown)

Có hai lệnh để tìm hiểu [mức dùng bộ nhớ của node](../08-resource-management/08-02-memory-use.md) đích:

```shell
# displays a breakdown in bytes
rabbitmqadmin show memory_breakdown_in_bytes --node 'rabbit@hostname'
```

```shell
# displays a breakdown in percent
rabbitmqadmin show memory_breakdown_in_percent --node 'rabbit@hostname'
```

Ví dụ đầu ra của `show memory_breakdown_in_percent`:

```
┌────────────────────────────────────────┬────────────┐
│ key                                    │ percentage │
├────────────────────────────────────────┼────────────┤
│ total                                  │ 100%       │
├────────────────────────────────────────┼────────────┤
│ Binary heap                            │ 45.10%     │
├────────────────────────────────────────┼────────────┤
│ Allocated but unused                   │ 23.45%     │
├────────────────────────────────────────┼────────────┤
│ Quorum queue ETS tables                │ 23.05%     │
├────────────────────────────────────────┼────────────┤
│ Other processes                        │ 5.32%      │
├────────────────────────────────────────┼────────────┤
│ Other (used by the runtime)            │ 4.98%      │
├────────────────────────────────────────┼────────────┤
│ Code                                   │ 4.54%      │
├────────────────────────────────────────┼────────────┤
│ Client connections: others processes   │ 3.64%      │
├────────────────────────────────────────┼────────────┤
│ Management stats database              │ 3.48%      │
├────────────────────────────────────────┼────────────┤
│ Client connections: reader processes   │ 3.22%      │
├────────────────────────────────────────┼────────────┤
│ Plugins and their data                 │ 3.12%      │
├────────────────────────────────────────┼────────────┤
│ Other (ETS tables)                     │ 1.55%      │
├────────────────────────────────────────┼────────────┤
│ Metrics data                           │ 0.66%      │
├────────────────────────────────────────┼────────────┤
│ AMQP 0-9-1 channels                    │ 0.40%      │
├────────────────────────────────────────┼────────────┤
│ Message store indices                  │ 0.27%      │
├────────────────────────────────────────┼────────────┤
│ Atom table                             │ 0.24%      │
├────────────────────────────────────────┼────────────┤
│ Client connections: writer processes   │ 0.19%      │
├────────────────────────────────────────┼────────────┤
│ Quorum queue replica processes         │ 0.10%      │
├────────────────────────────────────────┼────────────┤
│ Stream replica processes               │ 0.07%      │
├────────────────────────────────────────┼────────────┤
│ Mnesia                                 │ 0.02%      │
├────────────────────────────────────────┼────────────┤
│ Metadata store                         │ 0.02%      │
├────────────────────────────────────────┼────────────┤
│ Stream coordinator processes           │ 0.02%      │
├────────────────────────────────────────┼────────────┤
│ Classic queue processes                │ 0.00%      │
├────────────────────────────────────────┼────────────┤
│ Metadata store ETS tables              │ 0.00%      │
├────────────────────────────────────────┼────────────┤
│ Stream replica reader processes        │ 0.00%      │
├────────────────────────────────────────┼────────────┤
│ Reserved by the kernel but unallocated │ 0.00%      │
└────────────────────────────────────────┴────────────┘
```

Lưu ý rằng có [hai chiến lược được hỗ trợ](../08-resource-management/08-02-memory-use.md#strategies) để tính mức dùng bộ nhớ của node. `rabbitmqadmin` dùng giá trị lớn hơn làm 100% khi tính tỷ lệ phần trăm của từng mục.

Các yếu tố khác có thể ảnh hưởng tới độ chính xác của giá trị phần trăm là đặc điểm hoạt động của [bộ cấp phát của runtime](../08-resource-management/08-02-memory-use.md#preallocated-memory) và [page cache của kernel](../08-resource-management/08-02-memory-use.md#page-cache).

Một cách khác để xem chi tiết bộ nhớ là qua nhóm lệnh `nodes`:

```shell
rabbitmqadmin nodes memory_breakdown_in_bytes --node 'rabbit@hostname'
```

```shell
rabbitmqadmin nodes memory_breakdown_in_percent --node 'rabbit@hostname'
```

### Liệt kê feature flag và trạng thái (List Feature Flags and Their State)

```shell
rabbitmqadmin feature_flags list
```

### Bật một feature flag (Enable a Feature Flag)

```shell
rabbitmqadmin feature_flags enable --name rabbitmq_4.0.0
```

### Bật mọi feature flag ổn định (Enable All Stable Feature Flags)

```shell
rabbitmqadmin feature_flags enable_all
```

### Liệt kê tính năng bị phản đối đang được dùng trong cluster (List Deprecated Features in Use in the Cluster)

```shell
rabbitmqadmin deprecated_features list_used
```

### Liệt kê mọi tính năng bị phản đối (List All Deprecated Features)

```shell
rabbitmqadmin deprecated_features list
```

### Export definition (Export Definitions)

Để export [definition](../04-policies-and-parameters/04-03-definitions.md) ra đầu ra chuẩn, dùng `definitions export --stdout`:

```shell
rabbitmqadmin definitions export --stdout
```

Để export definition ra file, dùng `definitions export --file /path/to/definitions.file.json`:

```shell
rabbitmqadmin definitions export --file /path/to/definitions.file.json
```

### Export và biến đổi definition (Export and Transform Definitions)

`definitions export` có thể biến đổi file JSON definition lấy từ node đích, bằng cách áp dụng một hoặc nhiều phép biến đổi (transformation) lên file JSON đã export.

Việc này hữu ích để bỏ các khóa liên quan tới classic queue mirroring (như `ha-mode`) khỏi tập definition lấy từ node 3.13.x, để che tên user và mật khẩu, hoặc để loại hẳn một số phần của file definition.

Để chỉ định các phép biến đổi cần áp dụng, dùng tùy chọn `--transformations`, nhận danh sách tên thao tác được hỗ trợ, phân cách bằng dấu phẩy.

Bảng sau giải thích có những phép biến đổi nào và chúng làm gì:

| Tên phép biến đổi | Mô tả |
|---|---|
| `strip_cmq_keys_from_policies` | Xóa mọi khóa liên quan tới classic queue mirroring (như `ha-mode`) khỏi mọi policy được export.<br/><br/>Phải theo sau bằng `drop_empty_policies` để bỏ các policy có definition trở thành rỗng (nên không hợp lệ khi import) sau khi xóa mọi khóa liên quan tới classic queue mirroring |
| `drop_empty_policies` | Nên dùng sau `strip_cmq_keys_from_policies` để bỏ các policy có definition trở thành rỗng (nên không hợp lệ khi import) sau khi xóa mọi khóa liên quan tới classic queue mirroring |
| `obfuscate_usernames` | Thay tên user và mật khẩu bằng giá trị giả.<br/><br/>Với tên user, các giá trị được dùng là `obfuscated-username-1`, `obfuscated-username-2`, v.v.<br/><br/>Với mật khẩu, các giá trị được sinh là `password-1`, `password-2`, v.v.<br/><br/>Phép biến đổi này cập nhật nhất quán cả phần user lẫn phần quyền |
| `exclude_users` | Bỏ mọi user khỏi kết quả. Thường dùng cùng `exclude_permissions` |
| `exclude_permissions` | Bỏ mọi quyền khỏi kết quả. Thường dùng cùng `exclude_users` |
| `exclude_runtime_parameters` | Bỏ mọi runtime parameter khỏi kết quả (gồm federation upstream, shovel, thiết lập WSR và SDS trong Tanzu RabbitMQ) |
| `exclude_policies` | Bỏ mọi policy khỏi kết quả |
| `no_op` | Không làm gì. Có thể dùng làm mặc định trong danh sách phép biến đổi được tính động, ví dụ trong script |

Lệnh sau áp dụng hai phép biến đổi `strip_cmq_keys_from_policies` và `drop_empty_policies`: bỏ mọi khóa policy liên quan tới classic queue mirroring mà node RabbitMQ 3.13 hỗ trợ, rồi bỏ các policy không còn khóa nào (có definition rỗng):

```shell
# strips classic mirrored queue-related policy keys from the exported definitions, then prints them
# to the standard output stream
rabbitmqadmin definitions export --stdout --transformations strip_cmq_keys_from_policies,drop_empty_policies
```

Ví dụ sau export definition không kèm user và quyền:

```shell
# removes users and user permissions from the exported definitions, then prints them
# to the standard output stream
rabbitmqadmin definitions export --stdout --transformations exclude_users,exclude_permissions
```

Để export definition với tên user được thay bằng giá trị giả (tên user: `obfuscated-username-1`, `obfuscated-username-2`, v.v.; mật khẩu: `password-1`, `password-2`, v.v.), dùng phép biến đổi `obfuscate_usernames`:

```shell
rabbitmqadmin definitions export --file /path/to/definitions.file.json --transformations obfuscate_usernames
```

### Import definition (Import Definition)

Để import definition từ đầu vào chuẩn, dùng `definitions import --stdin`:

```shell
cat /path/to/definitions.file.json | rabbitmqadmin definitions import --stdin
```

Để import definition từ file, dùng `definitions import --file /path/to/definitions.file.json`:

```shell
rabbitmqadmin definitions import --file /path/to/definitions.file.json
```

### Export definition của một virtual host cụ thể (Export Definitions from a Specific Virtual Host)

Để chỉ export definition của một virtual host cụ thể:

```shell
rabbitmqadmin --vhost "events" definitions export_from_vhost --stdout
```

```shell
rabbitmqadmin --vhost "events" definitions export_from_vhost --file /path/to/vhost-definitions.json
```

### Import definition cho riêng một virtual host (Import Virtual Host-specific Definitions)

Để import definition vào một virtual host cụ thể:

```shell
rabbitmqadmin --vhost "events" definitions import_into_vhost --file /path/to/vhost-definitions.json
```

### Khai báo shovel AMQP 0-9-1 (Declare an AMQP 0-9-1 Shovel)

Để khai báo [dynamic shovel](../../how-to-use-rabbitmq/06-plugins/06-07-shovel-dynamic.md) dùng AMQP 0-9-1 cho cả nguồn và đích, dùng `shovels declare_amqp091`:

```shell
rabbitmqadmin shovels declare_amqp091 --name my-amqp091-shovel \
    --source-uri amqp://username:s3KrE7@source.hostname:5672 \
    --destination-uri amqp://username:s3KrE7@source.hostname:5672 \
    --ack-mode "on-confirm" \
    --source-queue "src.queue" \
    --destination-queue "dest.queue"
```

Khi queue nguồn và đích đã tồn tại (topology khai báo sẵn):

```shell
# When source and destination queues already exist (predeclared topology)
rabbitmqadmin shovels declare_amqp091 --name my-amqp091-shovel \
    --source-uri amqp://username:s3KrE7@source.hostname:5672 \
    --destination-uri amqp://username:s3KrE7@source.hostname:5672 \
    --ack-mode "on-confirm" \
    --source-queue "src.queue" \
    --destination-queue "dest.queue" \
    --predeclared-source \
    --predeclared-destination
```

### Khai báo shovel AMQP 1.0 (Declare an AMQP 1.0 Shovel)

Để khai báo [dynamic shovel](../../how-to-use-rabbitmq/06-plugins/06-07-shovel-dynamic.md) dùng AMQP 1.0 cho cả nguồn và đích, dùng `shovels declare_amqp10`.

Lưu ý rằng

1. Với shovel AMQP 1.0, bắt buộc có thông tin đăng nhập trong URI (không có giá trị mặc định)
2. Với shovel AMQP 1.0, topology phải được khai báo sẵn (tương đương cờ `--predeclared-source` và `--predeclared-destination` của shovel AMQP 0-9-1)
3. Shovel AMQP 1.0 nên dùng [địa chỉ AMQP 1.0 v2](../../how-to-use-rabbitmq/07-protocols/07-01-amqp.md#addresses)

```shell
rabbitmqadmin shovels declare_amqp10 --name my-amqp1.0-shovel \
    --source-uri "amqp://username:s3KrE7@source.hostname:5672?hostname=vhost:src-vhost" \
    --destination-uri "amqp://username:s3KrE7@source.hostname:5672?hostname=vhost:dest-vhost" \
    --ack-mode "on-confirm" \
    --source-address "/queues/src.queue" \
    --destination-address "/queues/dest.queue"
```

### Liệt kê shovel (List Shovels)

Để liệt kê shovel trên mọi virtual host, dùng `shovels list_all`:

```shell
rabbitmqadmin shovels list_all
```

Để liệt kê shovel trong một virtual host cụ thể:

```shell
rabbitmqadmin --vhost "events" shovels list
```

### Xóa shovel (Delete a Shovel)

Để xóa shovel, dùng `shovels delete --name`:

```shell
rabbitmqadmin shovels delete --name my-amqp091-shovel
```

### Quản lý việc xác minh TLS peer cho shovel (Manage TLS Peer Verification for Shovels)

> **Cảnh báo (warning)**
>
> Chỉ nên dùng các lệnh này trong tình huống khẩn cấp. Tắt xác minh TLS peer làm giảm bảo mật. Luôn ưu tiên bật xác minh với chứng chỉ phù hợp.

Tắt xác minh với mọi URI nguồn của shovel (chỉ dùng khi khẩn cấp):

```shell
# Disable TLS peer verification for all shovel source URIs (emergency use only)
rabbitmqadmin --vhost "events" shovels disable_tls_peer_verification_for_all_source_uris
```

Tắt xác minh với mọi URI đích của shovel (chỉ dùng khi khẩn cấp):

```shell
# Disable TLS peer verification for all shovel destination URIs (emergency use only)
rabbitmqadmin --vhost "events" shovels disable_tls_peer_verification_for_all_destination_uris
```

Bật xác minh với mọi URI nguồn của shovel, kèm đường dẫn chứng chỉ:

```shell
# Enable TLS peer verification for all shovel source URIs with certificate paths
# Note: paths must be accessible on the RabbitMQ node(s), not the local machine
rabbitmqadmin --vhost "events" shovels enable_tls_peer_verification_for_all_source_uris \
  --node-local-ca-certificate-bundle-path /etc/rabbitmq/certs/ca-bundle.pem \
  --node-local-client-certificate-file-path /etc/rabbitmq/certs/client-cert.pem \
  --node-local-client-private-key-file-path /etc/rabbitmq/certs/client-key.pem
```

Bật xác minh với mọi URI đích của shovel, kèm đường dẫn chứng chỉ:

```shell
# Enable TLS peer verification for all shovel destination URIs with certificate paths
rabbitmqadmin --vhost "events" shovels enable_tls_peer_verification_for_all_destination_uris \
  --node-local-ca-certificate-bundle-path /etc/rabbitmq/certs/ca-bundle.pem \
  --node-local-client-certificate-file-path /etc/rabbitmq/certs/client-cert.pem \
  --node-local-client-private-key-file-path /etc/rabbitmq/certs/client-key.pem
```

### Liệt kê federation upstream (List Federation Upstreams)

Để liệt kê [federation upstream](../../how-to-use-rabbitmq/06-plugins/06-02-federation.md) trên mọi virtual host, dùng `federation list_all_upstreams`:

```shell
rabbitmqadmin federation list_all_upstreams
```

### Tạo federation upstream cho exchange federation (Create a Federation Upstream for Exchange Federation)

Để tạo [federation upstream](../../how-to-use-rabbitmq/06-plugins/06-04-federated-exchanges.md), dùng `federation declare_upstream_for_exchanges`. Lệnh này có tập tùy chọn rút gọn, chỉ gồm những tùy chọn liên quan riêng tới exchange federation.

```shell
rabbitmqadmin --vhost "local-vhost" federation declare_upstream_for_exchanges --name "pollux" \
                --uri "amqp://pollux.eng.megacorp.local:5672/remote-vhost" \
                --ack-mode 'on-publish' \
                --prefetch-count 2000 \
                --exchange-name "overridden.name" \
                --queue-type quorum \
                --bind-using-nowait true
```

### Tạo federation upstream cho queue federation (Create a Federation Upstream for Queue Federation)

Để tạo [federation upstream](../../how-to-use-rabbitmq/06-plugins/06-03-federated-queues.md), dùng `federation declare_upstream_for_queues`. Lệnh này có tập tùy chọn rút gọn, chỉ gồm những tùy chọn liên quan riêng tới queue federation.

```shell
rabbitmqadmin --vhost "local-vhost" federation declare_upstream_for_queues --name "clusters.sirius" \
                --uri "amqp://sirius.eng.megacorp.local:5672/remote-vhost" \
                --ack-mode 'on-publish' \
                --prefetch-count 2000 \
                --queue-name "overridden.name" \
                --consumer-tag "overriden.ctag"
```

### Tạo federation upstream dùng chung (Create a Universal Federation Upstream)

Để tạo [federation upstream](../../how-to-use-rabbitmq/06-plugins/06-02-federation.md) sẽ (hoặc có thể) dùng để federate cả queue lẫn exchange, dùng `federation declare_upstream`. Lệnh này gộp [mọi tùy chọn federation](../../how-to-use-rabbitmq/06-plugins/06-05-federation-reference.md), tức tùy chọn của cả `declare_upstream_for_queues` và `declare_upstream_for_exchanges`.

```shell
rabbitmqadmin --vhost "local-vhost" federation declare_upstream --name "pollux" \
                --uri "amqp://pollux.eng.megacorp.local:5672/remote-vhost" \
                --ack-mode 'on-publish' \
                --prefetch-count 2000 \
                --queue-name "overridden.name" \
                --consumer-tag "overriden.ctag" \
                --exchange-name "overridden.name" \
                --queue-type quorum \
                --bind-using-nowait true
```

### Xóa federation upstream (Delete a Federation Upstream)

Để xóa [federation upstream](../../how-to-use-rabbitmq/06-plugins/06-02-federation.md), dùng `federation delete_upstream`, nhận virtual host và tên upstream:

```shell
rabbitmqadmin --vhost "local-vhost" federation delete_upstream --name "upstream.to.delete"
```

### Liệt kê federation link (List Federation Links)

Để liệt kê mọi [federation link](../../how-to-use-rabbitmq/06-plugins/06-02-federation.md) trên mọi virtual host, dùng `federation list_all_links`:

```shell
rabbitmqadmin federation list_all_links
```

### Quản lý việc xác minh TLS peer cho federation upstream (Manage TLS Peer Verification for Federation Upstreams)

> **Cảnh báo (warning)**
>
> Chỉ nên dùng các lệnh này trong tình huống khẩn cấp. Tắt xác minh TLS peer làm giảm bảo mật. Luôn ưu tiên bật xác minh với chứng chỉ phù hợp.

Tắt xác minh với mọi federation upstream (chỉ dùng khi khẩn cấp):

```shell
# Disable TLS peer verification for all federation upstreams (emergency use only)
rabbitmqadmin --vhost "events" federation disable_tls_peer_verification_for_all_upstreams
```

Bật xác minh với mọi federation upstream, kèm đường dẫn chứng chỉ:

```shell
# Enable TLS peer verification for all federation upstreams with certificate paths
# Note: paths must be accessible on the RabbitMQ node(s), not the local machine
rabbitmqadmin --vhost "events" federation enable_tls_peer_verification_for_all_upstreams \
  --node-local-ca-certificate-bundle-path /etc/rabbitmq/certs/ca-bundle.pem \
  --node-local-client-certificate-file-path /etc/rabbitmq/certs/client-cert.pem \
  --node-local-client-private-key-file-path /etc/rabbitmq/certs/client-key.pem
```

### Cân bằng lại leader của queue (Rebalance Queue Leaders)

Để [cân bằng lại leader của quorum queue](../../how-to-use-rabbitmq/03-queues/03-01-quorum-queues.md#member-rebalancing) giữa các node trong cluster, dùng `rebalance queues`. Thao tác này giúp phân bổ leader của queue đều hơn giữa các node, nhờ đó có thể phân bổ tải đều hơn và tận dụng tài nguyên tốt hơn, tùy loại tải.

```shell
# Rebalance queue leaders in the default virtual host (/)
rabbitmqadmin rebalance queues
```

```shell
# Rebalance queue leaders in a specific virtual host
rabbitmqadmin --vhost "production" rebalance queues
```

Thao tác này là bất đồng bộ và có thể mất thời gian để hoàn tất, tùy số queue trong cluster. Theo dõi log của RabbitMQ để biết khi nào hoàn tất.

### Xem endpoint đích (để xử lý sự cố) (Inspect Target Endpoint (for Troubleshooting))

Dùng `show endpoint` để hiển thị URI của endpoint HTTP API đã được tính ra.

```shell
rabbitmqadmin show endpoint
```

Lệnh này giúp xác minh `rabbitmqadmin` đang nhắm tới đúng endpoint HTTP API của RabbitMQ, ví dụ khi có file `rabbitmqadmin.conf` hoặc khi có thể có biến môi trường đã được đặt.

### Health check (Health Checks)

`rabbitmqadmin` có nhiều lệnh [health check](../../how-to-monitor-rabbitmq/monitoring.md#health-checks):

Kiểm tra cảnh báo tài nguyên cục bộ trên node đích:

```shell
# Check for local resource alarms on the target node
rabbitmqadmin health_check local_alarms
```

Kiểm tra cảnh báo tài nguyên trên toàn cluster:

```shell
# Check for resource alarms across the entire cluster
rabbitmqadmin health_check cluster_wide_alarms
```

Kiểm tra node có ở trạng thái tới hạn về quorum không (queue/stream sẽ mất quorum nếu node tắt):

```shell
# Check if node is quorum critical (queues/streams would lose quorum if node shuts down)
rabbitmqadmin health_check node_is_quorum_critical
```

Kiểm tra tính năng bị phản đối đang được dùng trong cluster:

```shell
# Check for deprecated features in use across the cluster
rabbitmqadmin health_check deprecated_features_in_use
```

Xác minh liên lạc được với listener TCP ở một cổng cụ thể:

```shell
# Verify TCP listener is reachable on specific port
rabbitmqadmin health_check port_listener --port 5672
```

Xác minh liên lạc được với listener TCP của một giao thức cụ thể:

```shell
# Verify TCP listener is reachable for specific protocol
rabbitmqadmin health_check protocol_listener --protocol amqp091
```

Các health check này hữu ích cho script giám sát và việc kiểm tra tự động tình trạng cluster.

### Thống kê số lần thử xác thực (Authentication Attempt Statistics)

Để hiển thị thống kê số lần thử xác thực của một node cụ thể trong cluster:

```shell
rabbitmqadmin auth_attempts stats --node "rabbit@hostname"
```

### Liệt kê plugin được bật (List Enabled Plugins)

```shell
# List plugins across all cluster nodes
rabbitmqadmin plugins list_all
```

```shell
# List plugins enabled on a specific node
rabbitmqadmin plugins list_on_node --node "rabbit@hostname"
```

### Cấu hình TLS (TLS Configuration)

`rabbitmqadmin` hỗ trợ kết nối tới cluster RabbitMQ dùng [TLS](../06-networking/06-02-ssl.md) cho HTTP API:

Kết nối bằng TLS với thiết lập mặc định:

```shell
# Connect using TLS with default settings
rabbitmqadmin --use-tls show overview
```

Kết nối bằng TLS với gói chứng chỉ CA tùy chỉnh:

```shell
# Connect using TLS with custom CA certificate bundle
rabbitmqadmin --use-tls --tls-ca-cert-file /path/to/ca-bundle.pem show overview
```

Kết nối bằng TLS với xác thực bằng chứng chỉ client:

```shell
# Connect using TLS with client certificate authentication
rabbitmqadmin --use-tls \
  --tls-ca-cert-file /path/to/ca-bundle.pem \
  --tls-cert-file /path/to/client-cert.pem \
  --tls-key-file /path/to/client-key.pem \
  show overview
```

Tắt xác minh TLS peer (không khuyến nghị cho production):

```shell
# Disable TLS peer verification (not recommended for production)
rabbitmqadmin --use-tls --disable-tls-peer-verification show overview
```

<a id="password-hashing"></a>
### Băm mật khẩu (Password Hashing)

`rabbitmqadmin` có thể sinh hash của mật khẩu tương thích với hệ thống [băm mật khẩu](../03-authentication-and-authorization/03-01-passwords.md) của RabbitMQ:

```shell
# Hash a password using SHA256 (default)
rabbitmqadmin passwords salt_and_hash "my-secret-password"
```

```shell
# Override --hashing-algorithm if RabbitMQ nodes are configured to use SHA512
rabbitmqadmin passwords salt_and_hash "my-secret-password" --hashing-algorithm SHA512
```

Cách này hữu ích để tính sẵn hash của mật khẩu cho script quản lý user, hoặc khi làm việc với file definition của RabbitMQ.

### Liệt kê policy (List Policies)

```shell
rabbitmqadmin policies list
```

```shell
# List policies in a specific virtual host
rabbitmqadmin --vhost "events" policies list_in
```

### Tạo policy (Create a Policy)

Policy đặt max-length cho mọi queue:

```shell
# Create a policy that sets max-length for all queues
rabbitmqadmin --vhost "events" policies declare --name "queue-limits" --pattern ".*" --definition '{"max-length":10000}' --priority 1 --apply-to "queues"
```

Policy TTL cho queue tạm:

```shell
# Create a TTL policy for temporary queues
rabbitmqadmin --vhost "events" policies declare --name "temp-queues" --pattern "temp\\..*" --definition '{"message-ttl":300000,"expires":600000}' --priority 2 --apply-to "queues"
```

### Tạo blanket policy (Create a Blanket Policy)

Blanket policy là policy có độ ưu tiên thấp, khớp với mọi đối tượng không khớp với policy nào khác:

```shell
rabbitmqadmin --vhost "events" policies declare_blanket --name "default-limits" \
  --apply-to "queues" --definition '{"max-length":100000}'
```

### Tạo override policy (Create an Override Policy)

Override policy được tạo từ một policy đã có, với độ ưu tiên cao hơn và được gộp thêm các khóa definition:

```shell
rabbitmqadmin --vhost "events" policies declare_override --name "queue-limits" \
  --definition '{"max-length-bytes":500000000}'
```

Chỉ định tên tùy chỉnh cho override policy:

```shell
# Specify a custom name for the override policy
rabbitmqadmin --vhost "events" policies declare_override --name "queue-limits" \
  --override-name "queue-limits-extended" --definition '{"max-length-bytes":500000000}'
```

### Liệt kê các policy xung đột (List Conflicting Policies)

Các policy có cùng độ ưu tiên và có thể khớp với cùng đối tượng được coi là xung đột:

```shell
# List conflicting policies across all virtual hosts
rabbitmqadmin policies list_conflicting
```

```shell
# List conflicting policies in a specific virtual host
rabbitmqadmin --vhost "events" policies list_conflicting_in
```

### Xóa policy (Delete a Policy)

```shell
rabbitmqadmin --vhost "events" policies delete --name "queue-limits"
```

### Liệt kê policy khớp với một đối tượng (List Policies Matching an Object)

```shell
# Show which policies apply to a specific queue
rabbitmqadmin --vhost "events" policies list_matching_object --name "my.queue" --type "queue"
```

### Cập nhật một phần policy (Patch (Perform a Partial Update on) a Policy)

Gộp khóa vào definition của policy đã có (thêm hoặc cập nhật khóa):

```shell
# Merge keys into an existing policy's definition (add or update keys)
rabbitmqadmin --vhost "events" policies patch \
  --name "queue-limits" \
  --definition '{"max-length": 7777777, "max-length-bytes": 3333333333}'
```

### Cập nhật một khóa definition của policy (Update a Policy Definition Key)

```shell
rabbitmqadmin --vhost "events" policies update_definition \
  --name "queue-limits" \
  --definition-key "max-length" \
  --new-value "5000000"
```

### Cập nhật một khóa definition trong mọi policy của một virtual host (Update a Definition Key in All Policies in a Virtual Host)

Ví dụ: bật lại federation bằng cách đưa khóa `federation-upstream-set` trở lại:

```shell
# Re-enable federation by re-introducing the federation-upstream-set key
rabbitmqadmin --vhost "events" policies update_definitions_of_all_in \
  --definition-key "federation-upstream-set" \
  --new-value "all"
```

### Cập nhật một khóa definition trong mọi policy trên toàn cluster (Update a Definition Key in All Policies Cluster-Wide)

```shell
# Re-enable federation across all virtual hosts
rabbitmqadmin policies update_definitions_of_all \
  --definition-key "federation-upstream-set" \
  --new-value "all"
```

### Xóa khóa definition khỏi một policy (Delete Definition Keys from a Policy)

```shell
rabbitmqadmin --vhost "events" policies delete_definition_keys \
  --name "queue-limits" \
  --definition-keys max-length-bytes,max-length
```

### Xóa khóa definition khỏi mọi policy của một virtual host (Delete Definition Keys from All Policies in a Virtual Host)

Ví dụ: tạm tắt federation bằng cách bỏ khóa `federation-upstream-set`:

```shell
# Temporarily disable federation by removing the federation-upstream-set key
rabbitmqadmin --vhost "events" policies delete_definition_keys_from_all_in \
  --definition-keys federation-upstream-set
```

### Xóa khóa definition khỏi mọi policy trên toàn cluster (Delete Definition Keys from All Policies Cluster-Wide)

```shell
# Temporarily disable federation across all virtual hosts
rabbitmqadmin policies delete_definition_keys_from_all \
  --definition-keys federation-upstream-set
```

### Liệt kê operator policy (List Operator Policies)

```shell
rabbitmqadmin operator_policies list
```

```shell
# List operator policies in a specific virtual host
rabbitmqadmin --vhost "events" operator_policies list_in
```

### Tạo operator policy (Create an Operator Policy)

```shell
# Create an operator policy to set max queue length
rabbitmqadmin --vhost "events" operator_policies declare --name "queue.max-length" --pattern ".*" --apply-to "queues" --definition '{"max-length":10000}' --priority 1
```

### Xóa operator policy (Delete an Operator Policy)

```shell
rabbitmqadmin --vhost "events" operator_policies delete --name "queue.max-length"
```

### Cập nhật một phần definition của operator policy (Patch an Operator Policy's Definition)

```shell
# Merge keys into an existing operator policy's definition (add or update keys)
rabbitmqadmin --vhost "events" operator_policies patch --name "queue.max-length" --definition '{"max-length-bytes":1000000}'
```

### Cập nhật một khóa trong definition của operator policy (Update a Key in an Operator Policy Definition)

```shell
# Update a specific key in an operator policy definition
rabbitmqadmin --vhost "events" operator_policies update_definition --name "queue.max-length" --definition-key "max-length" --new-value 20000
```

### Cập nhật một khóa trong nhiều operator policy (Update a Key in Multiple Operator Policies)

```shell
# Update a specific key in all operator policies in a virtual host
rabbitmqadmin --vhost "events" operator_policies update_definitions_of_all_in --definition-key "max-length" --new-value 20000
```

### Xóa khóa khỏi definition của operator policy (Delete Keys from an Operator Policy Definition)

```shell
# Delete specific keys from an operator policy definition
rabbitmqadmin --vhost "events" operator_policies delete_definition_keys --name "queue.max-length" --definition-keys "max-length-bytes"
```

### Xóa khóa khỏi nhiều operator policy (Delete Keys from Multiple Operator Policies)

```shell
# Delete specific keys from all operator policies in a virtual host
rabbitmqadmin --vhost "events" operator_policies delete_definition_keys_from_all_in --definition-keys "max-length-bytes"
```

### Liệt kê operator policy khớp với một đối tượng (List Operator Policies Matching an Object)

```shell
# List operator policies that match a specific queue
rabbitmqadmin --vhost "events" operator_policies list_matching_object --name "my.queue" --type "queue"
```

### Liệt kê runtime parameter (List Runtime Parameters)

```shell
rabbitmqadmin parameters list_all
```

```shell
# List parameters in a specific virtual host
rabbitmqadmin --vhost "events" parameters list
```

### Đặt runtime parameter (Set a Runtime Parameter)

Với federation upstream và shovel, hãy dùng nhóm lệnh riêng `federation` và `shovels` thay thế.

```shell
# Set a runtime parameter.
# Note: for federation upstreams and shovels, use the dedicated 'federation' and 'shovels' command groups instead
rabbitmqadmin --vhost "events" parameters set --name "my-param" --component "my-component" --value '{"key":"value"}'
```

### Xóa runtime parameter (Clear a Runtime Parameter)

```shell
# Set a runtime parameter.
# Note: for federation upstreams and shovels, use the dedicated 'federation' and 'shovels' command groups instead
rabbitmqadmin --vhost "events" parameters clear --name "my-param" --component "my-component"
```

> *Ghi chú của người dịch:* chú thích "Set a runtime parameter" trong ví dụ trên là lỗi sao chép ở trang gốc. Lệnh `parameters clear` xóa parameter.

```shell
# Idempotent deletion (does not fail if the parameter doesn't exist)
rabbitmqadmin --vhost "events" parameters clear --name "my-param" --component "my-component" --idempotently
```

### Liệt kê global parameter (List Global Parameters)

```shell
rabbitmqadmin global_parameters list
```

### Đặt global runtime parameter (Set a Global Runtime Parameter)

```shell
rabbitmqadmin global_parameters set --name "cluster_name" --value '"production-cluster"'
```

### Xóa global runtime parameter (Clear a Global Runtime Parameter)

```shell
rabbitmqadmin global_parameters clear --name "cluster_name"
```

```shell
# Idempotent deletion (does not fail if the parameter doesn't exist)
rabbitmqadmin global_parameters clear --name "cluster_name" --idempotently
```

### Các lệnh của Tanzu RabbitMQ (Tanzu RabbitMQ Commands)

> **Lưu ý (note)**
>
> Các lệnh này dành riêng cho Tanzu RabbitMQ và không có trong RabbitMQ mã nguồn mở.

#### Schema Definition Sync (SDS) (Schema Definition Sync (SDS))

Schema Definition Sync nhân bản các định nghĩa schema (queue, exchange, binding, v.v.) giữa các cluster.

Kiểm tra trạng thái SDS trên một node cụ thể:

```shell
# Check SDS status on a specific node
rabbitmqadmin tanzu sds status_on_node --node "rabbit@hostname"
```

Tắt SDS trên một node cụ thể:

```shell
# Disable SDS on a specific node
rabbitmqadmin tanzu sds disable_on_node --node "rabbit@hostname"
```

Tắt SDS trên toàn cluster:

```shell
# Disable SDS cluster-wide
rabbitmqadmin tanzu sds disable_cluster_wide
```

Bật SDS trên một node cụ thể:

```shell
# Enable SDS on a specific node
rabbitmqadmin tanzu sds enable_on_node --node "rabbit@hostname"
```

Bật SDS trên toàn cluster:

```shell
# Enable SDS cluster-wide
rabbitmqadmin tanzu sds enable_cluster_wide
```

#### Warm Standby Replication (WSR) (Warm Standby Replication (WSR))

Warm Standby Replication cung cấp khả năng khôi phục sau thảm họa bằng cách nhân bản dữ liệu sang một cluster dự phòng.

```shell
# Check WSR status on the target node
rabbitmqadmin tanzu wsr status
```

<a id="subcommand-and-long-option-inference"></a>
## Suy luận lệnh con và tùy chọn dài (Subcommand and Long Option Inference)

Hiện tính năng này chỉ có ở nhánh `main`.

Nếu `RABBITMQADMIN_NON_INTERACTIVE_MODE` không được đặt là `true`, công cụ này có thể suy luận tên lệnh con và tên tùy chọn dài dạng `--long-option`.

Nghĩa là có thể gọi lệnh con bằng tiền tố duy nhất của nó, tức là

* `queues del` được suy luận thành `queues delete`
* `q del --nam "a.queue"` được suy luận thành `queues delete --name "a.queue"`

Để bật từng tính năng, đặt các biến môi trường sau là `true`:

* `RABBITMQADMIN_INFER_SUBCOMMANDS`
* `RABBITMQADMIN_INFER_LONG_OPTIONS`

Tính năng này chỉ dành cho việc dùng tương tác. Khi dùng không tương tác, cho phép nó có thể quá nguy hiểm.

<a id="configuration-files"></a>
## File cấu hình (Configuration Files)

`rabbitmqadmin` v2 hỗ trợ file cấu hình dựa trên [TOML](https://toml.io/en/), lưu các nhóm thiết lập kết nối HTTP API dưới các bí danh (cách gọi của `rabbitmqadmin` gốc là "tên node").

Đây là ví dụ file cấu hình của `rabbitmqadmin` v2:

```toml
[local]
hostname = "localhost"
port = 15672
username = "lolz"
password = "lolz"
virtual_host = '/'

[staging]
hostname = "192.168.20.31"
port = 15672
username = "staging-2387a72329"
password = "staging-1d20cfbd9d"

[production]
hostname = "(redacted)"
port = 15671

username = "user-efe1f4d763f6"
password = "(redacted)"

tls = true
ca_certificate_bundle_path = "/path/to/ca_certificate.pem"
client_certificate_file_path = "/path/to/client_certificate.pem"
client_private_key_file_path = "/path/to/client_key.pem"
```

Thay vì chỉ định `--hostname` hay `--username` trên dòng lệnh để kết nối tới một cluster (hoặc node cụ thể) tên `staging`, có thể chỉ định bí danh `--node`:

```shell
# will use the settings from the section called [staging]
rabbitmqadmin --node staging show churn
```

Đường dẫn file cấu hình mặc định là `$HOME/.rabbitmqadmin.conf`, giống phiên bản gốc của `rabbitmqadmin`. Có thể ghi đè trên dòng lệnh:

```shell
# will use the settings from the section called [staging]
rabbitmqadmin --config $HOME/.configuration/rabbitmqadmin.conf --node staging show churn
```

### Xem đường dẫn file cấu hình (Show Configuration File Path)

```shell
rabbitmqadmin config_file show_path
```

### Xem nội dung file cấu hình (Show Configuration File Contents)

```shell
rabbitmqadmin config_file show
```

### Thêm mục node vào file cấu hình (Add a Node Entry to the Configuration File)

```shell
# Add a new node entry for a staging cluster
rabbitmqadmin config_file add_node --node staging --host 192.168.20.31 --port 15672 \
  --username "staging-user" --password "staging-password"
```

```shell
# Add a node entry with TLS settings
rabbitmqadmin config_file add_node --node production --host prod.example.com --port 15671 \
  --username "prod-user" --password "prod-password" --use-tls \
  --tls-ca-cert-file /path/to/ca-bundle.pem
```

```shell
# Create the configuration file if it does not exist
rabbitmqadmin config_file add_node --node local --host localhost --port 15672 \
  --username "guest" --password "guest" --create-file-if-missing
```

### Cập nhật mục node trong file cấu hình (Update a Node Entry in the Configuration File)

```shell
# Update an existing node entry (or create one if it does not exist)
rabbitmqadmin config_file update_node --node staging --port 15673 --password "new-password"
```

### Xóa mục node khỏi file cấu hình (Delete a Node Entry from the Configuration File)

```shell
rabbitmqadmin config_file delete_node --node staging
```

<a id="breaking-or-potentially-breaking-changes-compared-to-v1"></a>
## Thay đổi gây hoặc có thể gây không tương thích so với v1 (Breaking or Potentially Breaking Changes Compared to v1)

### Một số tính năng không thiết yếu đã bị bỏ (Some Non-Essential Features Were Dropped)

`rabbitmqadmin` v2 không hỗ trợ

 * Sắp xếp kết quả. Thay vào đó, dùng `--non-interactive` và phân tích đầu ra phân cách bằng dấu cách. Nhiều công cụ hiện đại làm việc với dữ liệu phân tích nó thành bảng, sắp xếp, lọc kết quả, v.v. Thực tế, các tính năng xử lý dữ liệu này có sẵn [trong một số shell](https://www.nushell.sh/)
 * Chọn cột. Tính năng này có thể được đưa trở lại
 * Đầu ra JSON cho lệnh bất kỳ (trừ các lệnh `definitions`). Dùng [trực tiếp HTTP API](../../how-to-use-rabbitmq/06-plugins/06-01-management.md#http-api) nếu cần làm việc với JSON
 * Đầu ra CSV cho lệnh bất kỳ. Định dạng này có thể được đưa trở lại

### --snake-case cho tùy chọn của lệnh (--snake-case for Command Options)

`rabbitmqadmin` v1 dùng `lower_case` cho đối số có tên, ví dụ:

```shell
# Note: auto_delete
rabbitmqadmin-v1 --vhost "vh-2" queues declare name="qq.1" type="quorum" durable=true auto_delete=false
```

`rabbitmqadmin` v2 dùng định dạng `--snake-case` quen thuộc hơn cho cùng các đối số đó:

```shell
# Note: --auto-delete
rabbitmqadmin --vhost "vh-2" queues declare --name "qq.1" --type "quorum" --durable true --auto-delete false
```

> *Ghi chú của người dịch:* trang gốc gọi kiểu này là "snake-case", nhưng cách viết dùng dấu gạch ngang (`--auto-delete`) thường được gọi là kebab-case; snake_case là kiểu dùng dấu gạch dưới của v1.

### Đối số toàn cục đứng trước (Global Arguments Come First)

Cờ toàn cục trong `rabbitmqadmin` v2 phải đứng trước nhóm lệnh (ví dụ `list`) và bản thân lệnh, cụ thể là các tùy chọn endpoint HTTP API và `--vhost`:

```shell
rabbitmqadmin --vhost "events" queues declare --name "target.quorum.queue.name" --type "quorum" --durable true
```

### --prefix ghi đè tiền tố đường dẫn API (--prefix Overrides API Path Prefix)

Trong `rabbitmqadmin` v1, `--path-prefix` được nối vào [tiền tố đường dẫn API](../../how-to-use-rabbitmq/06-plugins/06-01-management.md#path-prefix) mặc định. Ở phiên bản này, giá trị truyền cho `--path-prefix` được dùng nguyên như đã đưa, nói cách khác, nó thay thế tiền tố mặc định `/api`.

> *Ghi chú của người dịch:* tiêu đề ở trang gốc viết `--prefix`, nhưng tùy chọn được nói tới trong phần này là `--path-prefix`.

### Định dạng file cấu hình chuyển sang TOML (Configuration File Format Moved to TOML)

`rabbitmqadmin` v1 hỗ trợ file cấu hình ini, cho phép nhóm một số giá trị dòng lệnh dưới một tên, ví dụ biệt danh của cluster hoặc node.

Do mục tiêu thiết kế "không có phụ thuộc nào ngoài Python" của `rabbitmqadmin` v1, tính năng này không thực sự được kiểm thử, và cũng không có sẵn công cụ kiểm tra, phân tích hay sinh file cho cú pháp cụ thể đó (cú pháp file ini mà [`ConfigParser`](https://docs.python.org/3/library/configparser.html) của Python hỗ trợ).

`rabbitmqadmin` v2 thay định dạng này bằng [TOML](https://toml.io/en/), một chuẩn cấu hình phổ biến, có [công cụ xác minh và kiểm tra](https://www.toml-lint.com/), cùng bộ phân tích rất hoàn thiện và không hề dành riêng cho `rabbitmqadmin` v2.

Đây là ví dụ file cấu hình của `rabbitmqadmin` v2:

```toml
[local]
hostname = "localhost"
port = 15672
username = "lolz"
password = "lolz"
virtual_host = '/'

[staging]
hostname = "192.168.20.31"
port = 15672
username = "staging-2387a72329"
password = "staging-1d20cfbd9d"

[production]
hostname = "(redacted)"
port = 15671

username = "user-efe1f4d763f6"
password = "(redacted)"

tls = true
ca_certificate_bundle_path = "/path/to/ca_certificate.pem"
client_certificate_file_path = "/path/to/client_certificate.pem"
client_private_key_file_path = "/path/to/client_key.pem"
```

<a id="rabbitmqadmin-v1"></a>
## `rabbitmqadmin` v1 (`rabbitmqadmin` v1)

`rabbitmqadmin` v1 là công cụ CLI gốc cho HTTP API, trước đây được phát triển như một phần của [management plugin](../../how-to-use-rabbitmq/06-plugins/06-01-management.md) và phân phối cùng nó.

Nó không còn được phát triển tích cực.

### Lấy `rabbitmqadmin` v1 (Obtain `rabbitmqadmin` v1)

> **Quan trọng (important)**
>
> Hãy cân nhắc chuyển sang `rabbitmqadmin` v2. `rabbitmqadmin` gốc không còn được phát triển tích cực.

Có thể tải `rabbitmqadmin` v1 từ bất kỳ node RabbitMQ nào đã bật management plugin. Truy cập `http://{hostname}:15672/cli/rabbitmqadmin` để tải. Công cụ này cần cài phiên bản Python được hỗ trợ.

Ngoài ra, có thể tải `rabbitmqadmin` v1 [từ GitHub](https://raw.githubusercontent.com/rabbitmq/rabbitmq-server/v4.1.x/deps/rabbitmq_management/bin/rabbitmqadmin).

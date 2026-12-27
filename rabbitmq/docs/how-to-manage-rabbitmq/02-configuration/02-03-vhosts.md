# Virtual host (Virtual Hosts)

> Nguồn: <https://www.rabbitmq.com/docs/vhosts>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="introduction"></a>
## Giới thiệu (Introduction)

RabbitMQ là hệ thống nhiều tenant: connection, exchange, queue, binding, quyền của user, policy và một số thứ khác thuộc về **virtual host**, tức nhóm logic của các thực thể. Nếu bạn quen với [virtual host của Apache](https://httpd.apache.org/docs/2.4/vhosts/) hoặc [server block của Nginx](https://www.nginx.com/resources/wiki/start/topics/examples/server_blocks/), ý tưởng là tương tự.

Tuy nhiên có một khác biệt quan trọng: virtual host của Apache được định nghĩa trong file cấu hình, còn với RabbitMQ thì không: virtual host được [tạo](#creating) và [xóa](#deleting) bằng `rabbitmqctl` hoặc HTTP API.

<a id="logical-separation"></a>
## Tách biệt logic và vật lý (Logical and Physical Separation)

Virtual host cung cấp cách gom nhóm và tách biệt tài nguyên về mặt logic. Tách biệt tài nguyên vật lý không phải mục tiêu của virtual host, dù [có thể giới hạn một số tài nguyên](#limits) cho từng virtual host.

Ví dụ, [quyền trên tài nguyên](../03-authentication-and-authorization/03-00-access-control.md) trong RabbitMQ có phạm vi theo từng virtual host. User không có quyền toàn cục, chỉ có quyền trong một hoặc nhiều virtual host. Có thể coi tag của user là quyền toàn cục, nhưng chúng là ngoại lệ.

Vì vậy khi nói về quyền của user, rất cần làm rõ chúng áp dụng cho (các) virtual host nào.

<a id="multi-tenancy"></a>
## Nhiều tenant và cách ly (Multi-Tenancy and Isolation)

Virtual host, [quyền](../03-authentication-and-authorization/03-00-access-control.md) và [giới hạn](../08-resource-management/08-01-limits.md) cung cấp cách ly mềm: giả định các tenant không có ý đồ xấu, và cách ly bảo vệ họ khỏi sai sót của nhau chứ không phải khỏi tấn công.

User không thể truy cập virtual host, tài nguyên hay message ngoài quyền của mình. Tuy nhiên, mọi virtual host trong cluster dùng chung bộ nhớ, CPU và đĩa của các node, cũng như [metadata store](../05-metadata-store/05-00-metadata-store.md). [Giới hạn](../08-resource-management/08-01-limits.md), [cảnh báo tài nguyên](../08-resource-management/08-03-alarms.md) và [điều khiển luồng](../08-resource-management/08-06-flow-control.md) giúp bảo vệ các tenant khỏi ứng dụng, chẳng hạn, publish nhanh hơn consumer theo kịp, không bao giờ xác nhận lượt phân phối hoặc rò rỉ connection. Chúng không được thiết kế để chống lại tenant cố tình tạo đầu vào độc hại nhằm làm cạn tài nguyên dùng chung.

Với các tenant không tin tưởng nhau, khuyến nghị cách ly cứng bằng một cluster riêng cho mỗi tenant. Cluster riêng cũng ngăn khối lượng công việc của tenant này ảnh hưởng tới độ trễ và thông lượng của tenant khác.

<a id="client-connections"></a>
## Virtual host và connection của client (Virtual Hosts and Client Connections)

Virtual host có tên. Khi một client AMQP 0-9-1 kết nối tới RabbitMQ, nó chỉ định tên vhost cần kết nối. Nếu xác thực thành công và user đã cung cấp [được cấp quyền](../03-authentication-and-authorization/03-00-access-control.md) với vhost, connection được thiết lập.

Connection tới một vhost chỉ có thể thao tác trên exchange, queue, binding, v.v. trong vhost đó. Chỉ có thể "nối" ví dụ một queue và một exchange ở hai vhost khác nhau khi ứng dụng kết nối tới cả hai vhost cùng lúc. Ví dụ, ứng dụng có thể tiêu thụ từ một vhost rồi publish lại vào vhost kia. Tình huống này có thể gồm các vhost ở các cluster khác nhau hoặc cùng một cluster (hay một node). [Shovel plugin của RabbitMQ](../../how-to-use-rabbitmq/06-plugins/06-06-shovel.md) là một ví dụ của ứng dụng như vậy.

<a id="creating"></a>
## Tạo virtual host (Creating a Virtual Host)

Có thể tạo virtual host bằng công cụ CLI hoặc một endpoint [HTTP API](../../how-to-use-rabbitmq/06-plugins/06-01-management.md).

Vhost mới tạo có sẵn một bộ [exchange](https://www.rabbitmq.com/tutorials/amqp-concepts) mặc định nhưng không có thực thể nào khác và không có [quyền của user](../03-authentication-and-authorization/03-00-access-control.md). Để user kết nối và dùng được virtual host, phải [cấp](../03-authentication-and-authorization/03-00-access-control.md) quyền cho từng user sẽ dùng vhost, ví dụ bằng [rabbitmqctl set_permissions](https://www.rabbitmq.com/docs/man/rabbitmqctl.8#set_permissions).

### Dùng công cụ CLI (Using CLI Tools)

Có thể tạo virtual host bằng lệnh `add_vhost` của [rabbitmqctl](../01-cli/01-00-cli.md), nhận tên virtual host là đối số bắt buộc duy nhất.

**rabbitmqctl với bash**

```bash
rabbitmqctl add_vhost qa1
```

**rabbitmqadmin với bash**

```bash
rabbitmqadmin vhosts declare --name qa1
```

**rabbitmqctl với PowerShell**

```PowerShell
rabbitmqctl.bat add_vhost qa1
```

**rabbitmqadmin với PowerShell**

```PowerShell
rabbitmqadmin.exe vhosts declare --name qa1
```

### Dùng HTTP API (Using HTTP API)

Có thể tạo virtual host bằng endpoint [HTTP API](../../how-to-use-rabbitmq/06-plugins/06-01-management.md) `PUT /api/vhosts/{name}`, trong đó `{name}` là tên virtual host

Đây là ví dụ dùng [curl](https://curl.haxx.se/) để tạo virtual host `vh1` bằng cách liên lạc với node ở `rabbitmq.local:15672`:

```bash
curl -u userename:pa$sw0rD -X PUT http://rabbitmq.local:15672/api/vhosts/vh1
```

> *Ghi chú của người dịch:* trong bash, `$sw0rD` trong `-u userename:pa$sw0rD` sẽ bị thay bằng giá trị biến (thường là rỗng). Khi mật khẩu có ký tự `$`, hãy đặt cả cụm trong dấu nháy đơn: `-u 'user:pa$sw0rD'`. Điều này áp dụng cho mọi ví dụ curl bên dưới.

<a id="preprovisioning"></a>
### Tạo hàng loạt và tạo sẵn (Bulk Creation and Pre-provisioning)

Việc tạo virtual host gồm một giao dịch chặn trên toàn cluster. Mỗi node phải thực hiện một số bước thiết lập khá tốn kém. Trên thực tế, có thể mất tới vài giây để tạo một virtual host.

Khi tạo nhiều virtual host trong vòng lặp, client CLI và HTTP API có thể chạy nhanh hơn tốc độ tạo thực tế và gặp timeout. Nếu vậy, nên tăng timeout của thao tác và thêm độ trễ giữa các thao tác.

[Export và import definition](../04-policies-and-parameters/04-03-definitions.md) là cách được khuyến nghị để cấu hình sẵn nhiều virtual host lúc triển khai.

<a id="metadata"></a>
## Metadata của virtual host (Virtual Host Metadata)

Virtual host có thể có metadata đi kèm:

- Mô tả
- Tập các tag
- Loại queue mặc định được cấu hình cho virtual host

Tất cả thiết lập này là tùy chọn. Có thể cung cấp lúc tạo virtual host hoặc cập nhật sau.

### Dùng công cụ CLI (Using CLI Tools)

Có thể đặt metadata của virtual host lúc tạo hoặc cập nhật sau:

**rabbitmqctl với bash**

```bash
# Create a virtual host with metadata
rabbitmqctl add_vhost qa1 --description "QA env 1" --default-queue-type quorum --tags qa,project-a

# Update virtual host metadata

rabbitmqctl update_vhost_metadata qa1 --description "QA environment for issue 1662" --default-queue-type quorum --tags qa,project-a,qa-1662

# List virtual hosts with metadata

rabbitmqctl -q --formatter=pretty_table list_vhosts name description tags default_queue_type

```

**rabbitmqadmin với bash**

```bash
# Create a virtual host with metadata
rabbitmqadmin vhosts declare --name qa1 \
    --description "QA environment 1" \
    --default-queue-type quorum

# Create a virtual host with tracing enabled
rabbitmqadmin vhosts declare --name qa-tracing \
    --description "QA environment with tracing" \
    --default-queue-type quorum \
    --tracing

rabbitmqadmin vhosts list
```

**rabbitmqctl với PowerShell**

```PowerShell
# Create a virtual host with metadata
rabbitmqctl.bat add_vhost qa1 --description "QA env 1" --default-queue-type quorum

# Update virtual host metadata

rabbitmqctl.bat update_vhost_metadata qa1 --description "QA environment for issue 1662" --default-queue-type quorum --tags qa,project-a,qa-1662

# List virtual hosts with metadata

rabbitmqctl.bat -q --formatter=pretty_table list_vhosts name description tags default_queue_type

```

**rabbitmqadmin với PowerShell**

```PowerShell
# Create a virtual host with metadata
rabbitmqadmin.exe vhosts declare --name qa1 ^
    --description "QA environment 1" ^
    --default-queue-type quorum

# Create a virtual host with tracing enabled
rabbitmqadmin.exe vhosts declare --name qa-tracing ^
    --description "QA environment with tracing" ^
    --default-queue-type quorum ^
    --tracing

rabbitmqadmin.exe vhosts list
```

### Dùng HTTP API (Using HTTP API)

Endpoint [HTTP API](../../how-to-use-rabbitmq/06-plugins/06-01-management.md) `PUT /api/vhosts/{name}` nhận một số khóa tùy chọn.

Đây là ví dụ dùng [curl](https://curl.haxx.se/) để tạo virtual host `qa1` bằng cách liên lạc với node ở `rabbitmq.local:15672`. Loại queue mặc định là [quorum queue](../../how-to-use-rabbitmq/03-queues/03-01-quorum-queues.md), kèm một mô tả và hai tag:

```bash
curl -u userename:pa$sw0rD -X PUT http://rabbitmq.local:15672/api/vhosts/qa1 \
                           -H "content-type: application/json" \
                           --data-raw '{"description": "QA environment 1", "tags": "qa,project-a", "default_queue_type": "quorum"}'
```

Có thể dùng cùng endpoint để cập nhật toàn bộ hoặc một số giá trị metadata ở trên:

```bash
curl -u userename:pa$sw0rD -X PUT http://rabbitmq.local:15672/api/vhosts/qa1 \
                           -H "content-type: application/json" \
                           --data-raw '{"description": "QA environment for issue 1662", "tags": "qa,project-a,qa-1662", "default_queue_type": "quorum"}'
```

Endpoint `GET /api/vhosts/{name}` trả về metadata của virtual host:

```bash
curl -u userename:pa$sw0rD -X GET http://rabbitmq.local:15672/api/vhosts/qa1
```

<a id="default-queue-type"></a>
## Loại queue mặc định (DQT) (Default Queue Type (DQT))

Khi client khai báo queue mà không chỉ định tường minh loại bằng header `x-queue-type`, một loại mặc định cấu hình được sẽ được dùng. Có thể ghi đè giá trị mặc định bằng cách chỉ định trong metadata của virtual host (xem ở trên):

```bash
rabbitmqctl add_vhost qa1 --description "QA environment 1" --default-queue-type quorum --tags qa,project-a
```

Các loại queue được hỗ trợ là:

- "quorum"
- "stream"
- "classic"

Giá trị mặc định chỉ có hiệu lực với khai báo queue mới; cập nhật nó không ảnh hưởng tới loại của queue hay stream đã có, vì loại queue là bất biến và không thể thay đổi sau khi khai báo.

Với queue được khai báo mà không đặt tường minh loại, giá trị mặc định có hiệu lực của virtual host được chèn vào thuộc tính queue [lúc export definition](../04-policies-and-parameters/04-03-definitions.md).

### Loại queue mặc định của toàn node (Node-wide Default Queue Type (Node-wide DQT))

Thay vì cấu hình cùng loại queue mặc định cho mọi virtual host trong cluster, có thể đặt giá trị mặc định cho toàn node bằng `rabbitmq.conf`:

```ini
# supported values are: quorum, stream, classic, or a custom queue type module name
default_queue_type = quorum
```

Khi cả DQT của virtual host lẫn DQT của toàn node được đặt, giá trị của virtual host được ưu tiên.

### Chuyển sang quorum queue: cách nới lỏng kiểm tra tương đương thuộc tính queue (Migration to Quorum Queues: a Way to Relax Queue Property Equivalence Checks)

Có thể nới lỏng [kiểm tra tương đương thuộc tính queue](../../how-to-use-rabbitmq/03-queues/03-00-queues.md#property-equivalence) đối với loại queue bằng thiết lập boolean `quorum_queue.property_equivalence.relaxed_checks_on_redeclaration`, áp dụng cho quorum queue.

Cụ thể, khi một quorum queue được khai báo lại và loại do client cung cấp là "classic", thiết lập này giúp tránh exception channel, nhờ đó dễ chuyển sang quorum queue từng bước hơn mà không phải nâng cấp mọi ứng dụng trong thời gian ngắn.

```ini
# this setting is meant to be used during transitionary periods when
# RabbitMQ default queue type is changed but not all applications have been
# updated yet
quorum_queue.property_equivalence.relaxed_checks_on_redeclaration = true
```

<a id="deleting"></a>
## Xóa virtual host (Deleting a Virtual Host)

Có thể xóa virtual host bằng công cụ CLI hoặc một endpoint [HTTP API](../../how-to-use-rabbitmq/06-plugins/06-01-management.md).

Xóa một virtual host sẽ xóa vĩnh viễn mọi thực thể (queue, exchange, binding, policy, quyền, v.v.) trong đó.

### Dùng công cụ CLI (Using CLI Tools)

Có thể xóa virtual host bằng lệnh `delete_vhost` của [rabbitmqctl](../01-cli/01-00-cli.md), nhận tên virtual host là đối số bắt buộc duy nhất.

**rabbitmqctl với bash**

```bash
rabbitmqctl delete_vhost qa1
```

**rabbitmqadmin với bash**

```bash
rabbitmqadmin vhosts delete --name qa1
```

**rabbitmqctl với PowerShell**

```PowerShell
rabbitmqctl.bat delete_vhost qa1
```

**rabbitmqadmin với PowerShell**

```PowerShell
rabbitmqadmin.exe vhosts delete --name qa1
```

### Dùng HTTP API (Using HTTP API)

Có thể xóa virtual host bằng endpoint [HTTP API](../../how-to-use-rabbitmq/06-plugins/06-01-management.md) `DELETE /api/vhosts/{name}`, trong đó `{name}` là tên virtual host.

Đây là ví dụ dùng [curl](https://curl.haxx.se/) để xóa virtual host `vh1` bằng cách liên lạc với node ở `rabbitmq.local:15672`:

```bash
curl -u userename:pa$sw0rD -X DELETE http://rabbitmq.local:15672/api/vhosts/vh1
```

### Xóa nhiều virtual host (Deleting Multiple Virtual Hosts)

`rabbitmqadmin` hỗ trợ xóa nhiều virtual host cùng lúc bằng mẫu khớp tên.

> **Nguy hiểm (danger)**
>
> **Đây là thao tác phá hủy cực mạnh và phải dùng hết sức cẩn thận.**
>
> Lệnh này xóa mọi virtual host khớp với mẫu biểu thức chính quy đã cho. Toàn bộ dữ liệu trong các virtual host đó sẽ mất vĩnh viễn, gồm:
>
> - Queue, stream và partitioned stream
> - Exchange và binding
> - Message
> - Quyền của user
> - Upstream và link federation
> - Shovel
> - Policy và operator policy
> - Runtime parameter
>
> **Luôn dùng `--dry-run` trước để xác minh những gì sẽ bị xóa rồi mới chạy lệnh xóa thật.**

**rabbitmqadmin với bash**

```bash
# ALWAYS run with --dry-run first to see what would be deleted
rabbitmqadmin vhosts delete_multiple --name-pattern "^test-.*" --dry-run

# After verifying with --dry-run, use --approve to perform the actual deletion

# This will delete ALL virtual hosts whose names start with "test-"

rabbitmqadmin vhosts delete_multiple --name-pattern "^test-.\*" --approve

```

**rabbitmqadmin với PowerShell**

```PowerShell
# ALWAYS run with --dry-run first to see what would be deleted
rabbitmqadmin.exe vhosts delete_multiple --name-pattern "^test-.*" --dry-run

# After verifying with --dry-run, use --approve to perform the actual deletion
# This will delete ALL virtual hosts whose names start with "test-"
rabbitmqadmin.exe vhosts delete_multiple --name-pattern "^test-.*" --approve
```

> **Lưu ý (note)**
>
> Virtual host mặc định (`/`) luôn được giữ lại và không bao giờ bị lệnh này xóa, ngay cả khi nó khớp mẫu.

<a id="deletion-protection"></a>
## Bảo vệ khỏi bị xóa (Deletion Protection)

Có thể bảo vệ virtual host khỏi bị xóa. Không thể xóa virtual host được bảo vệ cho tới khi gỡ bảo vệ.

### Dùng công cụ CLI (Using CLI Tools)

Có thể bảo vệ virtual host khỏi bị xóa bằng `rabbitmqctl` hoặc `rabbitmqadmin`.

**rabbitmqctl với bash**

```bash
rabbitmqctl enable_vhost_protection_from_deletion "vhost-name"
```

**rabbitmqadmin với bash**

```bash
rabbitmqadmin vhosts enable_deletion_protection --name "vhost-name"
```

**rabbitmqctl với PowerShell**

```PowerShell
rabbitmqctl.bat enable_vhost_protection_from_deletion "vhost-name"
```

**rabbitmqadmin với PowerShell**

```PowerShell
rabbitmqadmin.exe vhosts enable_deletion_protection --name "vhost-name"
```

Sau đó, nỗ lực xóa virtual host sẽ thất bại với một thông báo cụ thể:

**rabbitmqctl với bash**

```bash
rabbitmqctl delete_vhost "vhost-name"
# ...
# => Error:
# => Cannot delete this virtual host: it is protected from deletion. To lift the protection, inspect and update its metadata
```

**rabbitmqadmin với bash**

```bash
rabbitmqadmin vhosts delete --name "vhost-name"
# => Error: HTTP request failed with status 412: Precondition Failed
# => Refusing to delete virtual host 'vhost-name' because it is protected from deletion
```

**rabbitmqctl với PowerShell**

```PowerShell
rabbitmqctl.bat delete_vhost "vhost-name"
# ...
# => Error:
# => Cannot delete this virtual host: it is protected from deletion. To lift the protection, inspect and update its metadata
```

**rabbitmqadmin với PowerShell**

```PowerShell
rabbitmqadmin.exe vhosts delete --name "vhost-name"
# => Error: HTTP request failed with status 412: Precondition Failed
# => Refusing to delete virtual host 'vhost-name' because it is protected from deletion
```

Để gỡ bảo vệ:

**rabbitmqctl với bash**

```bash
rabbitmqctl disable_vhost_protection_from_deletion "vhost-name"
```

**rabbitmqadmin với bash**

```bash
rabbitmqadmin vhosts disable_deletion_protection --name "vhost-name"
```

**rabbitmqctl với PowerShell**

```PowerShell
rabbitmqctl.bat disable_vhost_protection_from_deletion "vhost-name"
```

**rabbitmqadmin với PowerShell**

```PowerShell
rabbitmqadmin.exe vhosts disable_deletion_protection --name "vhost-name"
```

Khi đã gỡ bảo vệ, có thể xóa virtual host trở lại:

**rabbitmqctl với bash**

```bash
rabbitmqctl delete_vhost "vhost-name"
# => Deleting vhost "vhost-name" ...
```

**rabbitmqadmin với bash**

```bash
rabbitmqadmin vhosts delete --name "vhost-name"
# => (No output on success)
```

**rabbitmqctl với PowerShell**

```PowerShell
rabbitmqctl.bat delete_vhost "vhost-name"
# => Deleting vhost "vhost-name" ...
```

**rabbitmqadmin với PowerShell**

```PowerShell
rabbitmqadmin.exe vhosts delete --name "vhost-name"
# => (No output on success)
```

Để xem một virtual host có được bảo vệ khỏi bị xóa không, dùng lệnh `list_vhosts` với cột bổ sung `protected_from_deletion`:

**rabbitmqctl với bash**

```bash
rabbitmqctl list_vhosts name tags default_queue_type metadata protected_from_deletion --formatter=pretty_table
# => Listing vhosts ...
# => ┌───────────────────────────┬─────────────────────────┐
# => │ name                      │ protected_from_deletion │
# => ├───────────────────────────┼─────────────────────────┤
# => │ /                         │ false                   │
# => ├───────────────────────────┼─────────────────────────┤
# => │ vh1                       │ true                    │
# => ├───────────────────────────┼─────────────────────────┤
# => │ vh2                       │ false                   │
# => └───────────────────────────┴─────────────────────────┘
```

**rabbitmqadmin với bash**

```bash
rabbitmqadmin vhosts list
# Shows all virtual hosts (protection status not displayed in list view)
```

**rabbitmqctl với PowerShell**

```PowerShell
rabbitmqctl.bat list_vhosts name tags default_queue_type metadata protected_from_deletion --formatter=pretty_table
# => Listing vhosts ...
# => ┌───────────────────────────┬─────────────────────────┐
# => │ name                      │ protected_from_deletion │
# => ├───────────────────────────┼─────────────────────────┤
# => │ /                         │ false                   │
# => ├───────────────────────────┼─────────────────────────┤
# => │ vh1                       │ true                    │
# => ├───────────────────────────┼─────────────────────────┤
# => │ vh2                       │ false                   │
# => └───────────────────────────┴─────────────────────────┘
```

**rabbitmqadmin với PowerShell**

```PowerShell
rabbitmqadmin.exe vhosts list
# Shows all virtual hosts (protection status not displayed in list view)
```

### Dùng HTTP API (Using HTTP API)

Có thể bảo vệ virtual host khỏi bị xóa bằng endpoint [HTTP API](../../how-to-use-rabbitmq/06-plugins/06-01-management.md) `POST /api/vhosts/{name}/deletion/protection`, trong đó `{name}` là tên virtual host.

Đây là ví dụ dùng [curl](https://curl.haxx.se/) để bảo vệ virtual host `vh1` khỏi bị xóa bằng cách liên lạc với node ở `rabbitmq.local:15672`:

```bash
curl -u userename:pa$sw0rD -X POST http://rabbitmq.local:15672/api/vhosts/vh1/deletion/protection
```

Sau đó, nỗ lực xóa virtual host sẽ thất bại với trạng thái `412 Precondition Failed`:

```bash
curl -sL -u guest:guest -X DELETE http://localhost:15672/api/vhosts/vh1/
# => < HTTP/1.1 412 Precondition Failed
```

Body gồm một lỗi cụ thể, tương tự những gì công cụ CLI in ra:

```json
{
  "error": "precondition_failed",
  "reason": "Refusing to delete virtual host 'vh1' because it is protected from deletion"
}
```

Để gỡ bảo vệ, dùng `DELETE /api/vhosts/{name}/deletion/protection`:

```bash
curl -u userename:pa$sw0rD -X DELETE http://rabbitmq.local:15672/api/vhosts/vh1/deletion/protection
```

Khi đã gỡ bảo vệ, có thể xóa virtual host trở lại:

```bash
curl -vv -sL -u guest:guest -X DELETE http://localhost:15672/api/vhosts/
# ...
# => < HTTP/1.1 204 No Content
```

Để xem một virtual host có được bảo vệ khỏi bị xóa không, dùng endpoint `GET /api/vhosts` hoặc `GET /api/vhosts/{vhost}` rồi xem trường `metadata.protected_from_deletion` trong body phản hồi:

```bash
curl -sL -u guest:guest -X GET http://localhost:15672/api/vhosts/vh1
# => {
# =>   "name": "vh1",
# =>   "description": "",
# =>   "tags": [],
# =>   "default_queue_type": "classic",
# =>   "protected_from_deletion": true,
# =>   "metadata": {
# =>     "description": "",
# =>     "tags": [],
# =>     "default_queue_type": "classic",
# =>     "protected_from_deletion": true
# =>   },
# =>   "tracing": false,
# =>   "cluster_state": {
# =>     "rabbit@sunnyside": "running"
# =>   }
# => }
```

### Import definition (Definition Imports)

Nếu virtual host được tạo qua [file definition](../04-policies-and-parameters/04-03-definitions.md), thêm khóa metadata mới `"protected_from_deletion"` đặt là `true` sẽ đánh dấu virtual host là được bảo vệ ngay khi tạo:

```json
{
  "name": "protected",
  "description": "",
  "metadata": {
    "description": "This virtual host is protected from deletion with a special metadata key",
    "tags": [],
    "default_queue_type": "classic",
    "protected_from_deletion": true
  },
  "tags": [],
  "default_queue_type": "classic"
}
```

<a id="limits"></a>
## Giới hạn (Limits)

Đôi khi cần giới hạn số queue hoặc số connection client đồng thời tối đa trong một vhost. Giới hạn theo virtual host tồn tại chính cho các trường hợp đó.

Có thể cấu hình các giới hạn này bằng `rabbitmqctl` hoặc [HTTP API](https://www.rabbitmq.com/docs/http-api-reference).

### Cấu hình giới hạn (Configuring Limits)

Có thể cấu hình giới hạn của virtual host bằng `rabbitmqctl` hoặc `rabbitmqadmin`.

#### Cấu hình giới hạn số connection tối đa (Configuring Max Connection Limit)

Để giới hạn tổng số connection client đồng thời trong virtual host `vhost_name`, dùng định nghĩa giới hạn sau:

**rabbitmqctl với bash**

```bash
rabbitmqctl set_vhost_limits -p vhost_name '{"max-connections": 256}'
```

**rabbitmqadmin với bash**

```bash
rabbitmqadmin --vhost vhost_name vhost_limits declare --name max-connections --value 256
```

**rabbitmqctl với PowerShell**

```PowerShell
rabbitmqctl.bat set_vhost_limits -p vhost_name "{""max-connections"": 256}"
```

**rabbitmqadmin với PowerShell**

```PowerShell
rabbitmqadmin.exe --vhost vhost_name vhost_limits declare --name max-connections --value 256
```

Để chặn connection client tới một vhost, đặt giới hạn là 0:

**rabbitmqctl với bash**

```bash
rabbitmqctl set_vhost_limits -p vhost_name '{"max-connections": 0}'
```

**rabbitmqadmin với bash**

```bash
rabbitmqadmin --vhost vhost_name vhost_limits declare --name max-connections --value 0
```

**rabbitmqctl với PowerShell**

```PowerShell
rabbitmqctl.bat set_vhost_limits -p vhost_name "{""max-connections"": 0}"
```

**rabbitmqadmin với PowerShell**

```PowerShell
rabbitmqadmin.exe --vhost vhost_name vhost_limits declare --name max-connections --value 0
```

#### Cấu hình số queue tối đa (Configuring Max Number of Queues)

Để giới hạn tổng số queue trong vhost `vhost_name`, dùng định nghĩa giới hạn sau:

**rabbitmqctl với bash**

```bash
rabbitmqctl set_vhost_limits -p vhost_name '{"max-queues": 1024}'
```

**rabbitmqadmin với bash**

```bash
rabbitmqadmin --vhost vhost_name vhost_limits declare --name max-queues --value 1024
```

**rabbitmqctl với PowerShell**

```PowerShell
rabbitmqctl.bat set_vhost_limits -p vhost_name "{""max-queues"": 1024}"
```

**rabbitmqadmin với PowerShell**

```PowerShell
rabbitmqadmin.exe --vhost vhost_name vhost_limits declare --name max-queues --value 1024
```

### Liệt kê giới hạn của virtual host (Listing Virtual Host Limits)

Để liệt kê giới hạn của một virtual host:

**rabbitmqctl với bash**

```bash
# uses the default virtual host (/)
rabbitmqctl list_vhost_limits

# or for a specific virtual host

rabbitmqctl list_vhost_limits -p vhost_name

```

**rabbitmqadmin với bash**

```bash
# uses the default virtual host (/)
rabbitmqadmin vhost_limits list

# or for a specific virtual host
rabbitmqadmin --vhost vhost_name vhost_limits list
```

**rabbitmqctl với PowerShell**

```PowerShell
# uses the default virtual host (/)
rabbitmqctl.bat list_vhost_limits

# or for a specific virtual host

rabbitmqctl.bat list_vhost_limits -p vhost_name

```

**rabbitmqadmin với PowerShell**

```PowerShell
# uses the default virtual host (/)
rabbitmqadmin.exe vhost_limits list

# or for a specific virtual host
rabbitmqadmin.exe --vhost vhost_name vhost_limits list
```

### Xóa giới hạn của virtual host (Clearing Virtual Host Limits)

Để xóa một giới hạn của virtual host:

**rabbitmqctl với bash**

```bash
rabbitmqctl clear_vhost_limits -p vhost_name '{"max-connections": 256}'
```

**rabbitmqadmin với bash**

```bash
rabbitmqadmin --vhost vhost_name vhost_limits delete --name max-connections
```

**rabbitmqctl với PowerShell**

```PowerShell
rabbitmqctl.bat clear_vhost_limits -p vhost_name "{""max-connections"": 256}"
```

**rabbitmqadmin với PowerShell**

```PowerShell
rabbitmqadmin.exe --vhost vhost_name vhost_limits delete --name max-connections
```

<a id="pre-configuring-virtual-host-limits"></a>
## Cấu hình sẵn giới hạn của virtual host (Pre-configuring Virtual Host Limits)

Có thể cấu hình sẵn giới hạn của virtual host trong `rabbitmq.conf` cho từng nhóm virtual host. Điều này hữu ích khi người dùng cluster tạo virtual host động (ví dụ cluster RabbitMQ được cung cấp như một dịch vụ) nhưng mọi virtual host mới tạo phải dùng một bộ giới hạn nhất quán.

Có thể định nghĩa nhiều bộ giới hạn, mỗi bộ có một mẫu khớp tên virtual host và các giới hạn cần đặt:

```ini
# Default limits for virtual hosts starting with "pipelines"
default_limits.vhosts.1.pattern = ^pipelines
default_limits.vhosts.1.max_connections = 10
default_limits.vhosts.1.max_queues = 1000

# Default limits for virtual hosts starting with "telemetry"
default_limits.vhosts.2.pattern = ^telemetry
default_limits.vhosts.2.max_connections = 10000
default_limits.vhosts.2.max_queues = 10000

# Default limits for all other virtual hosts
default_limits.vhosts.3.pattern = .*
default_limits.vhosts.3.max_connections = 20
default_limits.vhosts.3.max_queues = 20
```

Dùng `-1` để chỉ không giới hạn cho một giới hạn cụ thể.

<a id="virtual-hosts-and-stomp"></a>
## Virtual host và STOMP (Virtual Hosts and STOMP)

Giống AMQP 0-9-1, STOMP có [khái niệm virtual host](https://stomp.github.io/stomp-specification-1.2.html#CONNECT_or_STOMP_Frame). Xem chi tiết ở [hướng dẫn STOMP](../../how-to-use-rabbitmq/06-plugins/06-09-stomp.md).

<a id="virtual-hosts-and-mqtt"></a>
## Virtual host và MQTT (Virtual Hosts and MQTT)

Khác với AMQP 0-9-1 và STOMP, MQTT không có khái niệm virtual host. Theo mặc định, connection MQTT dùng một virtual host RabbitMQ duy nhất. Có các quy ước và tính năng riêng của MQTT cho phép client kết nối tới một vhost cụ thể mà không phải sửa thư viện client. Xem chi tiết ở [hướng dẫn MQTT](../../how-to-use-rabbitmq/06-plugins/06-11-mqtt.md).

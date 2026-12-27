# Tham số runtime (Runtime Parameters)

> Nguồn: <https://www.rabbitmq.com/docs/parameters>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="overview"></a>
## Tổng quan (Overview)

Phần lớn cấu hình của RabbitMQ nằm trong [file cấu hình](../02-configuration/02-00-configure.md), nhưng một số thứ không hợp với việc dùng file cấu hình:

 * Nếu chúng cần giống nhau trên mọi node trong cluster
 * Nếu chúng dễ thay đổi lúc chạy

RabbitMQ gọi các mục này là *tham số* (parameter). Có thể đặt tham số bằng cách gọi [`rabbitmqctl`](https://www.rabbitmq.com/docs/man/rabbitmqctl.8) hoặc qua [HTTP API](../../how-to-use-rabbitmq/06-plugins/06-01-management.md).

Có hai loại tham số: tham số phạm vi virtual host và tham số toàn cục. Loại đầu, như tên gọi, gắn với một virtual host và gồm tên component, tên và giá trị.

Ví dụ, [shovel](../../how-to-use-rabbitmq/06-plugins/06-06-shovel.md) động được định nghĩa bằng tham số runtime. Nó thuộc về một virtual host, có tên, và loại component là `"shovel"`.

Tham số toàn cục không gắn với virtual host cụ thể nào và gồm tên và giá trị.

> **Quan trọng (important)**
>
> Một ví dụ quan trọng về việc dùng tham số là [policy](./04-01-policies.md)

<a id="per-vhost"></a>
## Tham số theo virtual host (Per-virtual host Parameters)

Như nói ở trên, có tham số phạm vi vhost và tham số toàn cục. Một ví dụ về tham số phạm vi vhost là federation upstream: nó nhắm tới một component (`federation-upstream`), có tên để xác định, gắn với một virtual host (các federation link nhắm tới một số tài nguyên của virtual host này), và giá trị của nó định nghĩa các tham số kết nối tới một broker upstream.

Có thể đặt, xóa và liệt kê tham số phạm vi virtual host:

**rabbitmqctl với bash**

```bash
# sets a runtime parameter in a virtual host
rabbitmqctl set_parameter [-p vhost] <component_name> <name> <value>

# lists runtime parameters in a virtual host
rabbitmqctl list_parameters [-p vhost]

# clears (unsets) a runtime parameter in a virtual host
rabbitmqctl clear_parameter [-p vhost] <component_name> <name>
```

**rabbitmqadmin với bash**

```bash
# Note: for federation upstreams and shovels, use the dedicated 'federation' and 'shovels' command groups instead

# sets a runtime parameter in a virtual host
rabbitmqadmin --vhost "vhost-1" parameters set \
        --name "upstream-1" \
        --component "federation-upstream" \
        --value '{"uri": "amqp://target.hostname/vhost"}'

# lists runtime parameters in a virtual host
rabbitmqadmin --vhost "vhost-1" parameters list

# clears (unsets) a runtime parameter in a virtual host
rabbitmqadmin --vhost "vhost-1" parameters clear \
    --name "upstream-1" \
    --component "federation-upstream"
```

**rabbitmqctl với PowerShell**

```PowerShell
# sets a runtime parameter in a virtual host
rabbitmqctl.bat set_parameter [-p vhost] <component_name> <name> <value>

# lists runtime parameters in a virtual host
rabbitmqctl.bat list_parameters [-p vhost]

# clears (unsets) a runtime parameter in a virtual host
rabbitmqctl.bat clear_parameter [-p vhost] <component_name> <name>
```

**rabbitmqadmin với PowerShell**

```PowerShell
# Note: for federation upstreams and shovels, use the dedicated 'federation' and 'shovels' command groups instead

# sets a runtime parameter in a virtual host
rabbitmqadmin.exe --vhost "vhost-1" parameters set ^
        --name "upstream-1" ^
        --component "federation-upstream" ^
        --value "{""uri"": ""amqp://target.hostname/vhost""}"

# lists runtime parameters in a virtual host
rabbitmqadmin.exe --vhost "vhost-1" parameters list

# clears (unsets) a runtime parameter in a virtual host
rabbitmqadmin.exe --vhost "vhost-1" parameters clear ^
    --name "upstream-1" ^
    --component "federation-upstream"
```

**HTTP API**

```ini
PUT /api/parameters/{component_name}/{vhost}/{name}
GET /api/parameters
DELETE /api/parameters/{component_name}/{vhost}/{name}
```

<a id="global"></a>
## Tham số toàn cục (Global Parameters)

Tham số toàn cục là loại tham số còn lại. Một ví dụ về tham số toàn cục là tên cluster. Có thể đặt, xóa và liệt kê tham số toàn cục:

**rabbitmqctl với bash**

```bash
# sets a global (virtual-host-independent) runtime parameter
rabbitmqctl set_global_parameter <name> <value>

# lists global (virtual-host-independent) runtime parameters
rabbitmqctl list_global_parameters

# clears (unsets) a global (virtual-host-independent) runtime parameter
rabbitmqctl clear_global_parameter <name>
```

**rabbitmqadmin với bash**

```bash
# sets a global (virtual-host-independent) runtime parameter
rabbitmqadmin global_parameters set --name "cluster_tags" --value '{"region": "ca-central-1"}'

# lists global (virtual-host-independent) runtime parameters
rabbitmqadmin global_parameters list

# clears (unsets) a global (virtual-host-independent) runtime parameter
rabbitmqadmin global_parameters clear --name "cluster_tags"
```

**rabbitmqctl với PowerShell**

```PowerShell
# sets a global (virtual-host-independent) runtime parameter
rabbitmqctl.bat set_global_parameter <name> <value>

# lists global (virtual-host-independent) runtime parameters
rabbitmqctl.bat list_global_parameters

# clears (unsets) a global (virtual-host-independent) runtime parameter
rabbitmqctl.bat clear_global_parameter <name>
```

**rabbitmqadmin với PowerShell**

```PowerShell
# sets a global (virtual-host-independent) runtime parameter
rabbitmqadmin.exe global_parameters set --name "cluster_tags" --value "{""region"": ""ca-central-1""}"

# lists global (virtual-host-independent) runtime parameters
rabbitmqadmin.exe global_parameters list

# clears (unsets) a global (virtual-host-independent) runtime parameter
rabbitmqadmin.exe global_parameters clear --name "cluster_tags"
```

**HTTP API**

```ini
PUT /api/global-parameters/name
GET /api/global-parameters
DELETE /api/global-parameters/name
```

Vì giá trị tham số là tài liệu JSON, bạn thường cần đặt nó trong nháy khi tạo từ dòng lệnh bằng `rabbitmqctl`. Trên Unix, thường dễ nhất là đặt cả tài liệu trong nháy đơn và dùng nháy kép bên trong. Trên Windows, bạn phải escape từng dấu nháy kép. Vì lý do này, chúng tôi đưa ví dụ cho cả Unix và Windows.

Tham số nằm trong cơ sở dữ liệu mà RabbitMQ dùng cho định nghĩa virtual host, exchange, queue, binding, user và quyền. Tham số được xuất cùng các định nghĩa đối tượng khác bởi tính năng export của management plugin.

Tham số phạm vi virtual host được dùng bởi federation plugin và shovel plugin.

Tham số toàn cục được dùng để lưu nhiều metadata cấp cluster, ví dụ tên cluster, tag của cluster, cũng như metadata nội bộ của node như hash của [definitions](./04-03-definitions.md) đã import.

### Tên cluster (Cluster Name)

Tên cluster được lưu bằng tham số runtime toàn cục. Có thể cập nhật nó bằng một lệnh CLI riêng.

**rabbitmqctl với bash**

```bash
rabbitmqctl set_cluster_name rabbit@id-3942837
```

**rabbitmqctl với PowerShell**

```PowerShell
rabbitmqctl.bat set_cluster_name rabbit@id-3942837
```

### Tag của cluster (Cluster Tags)

Tag của cluster là các cặp khóa-giá trị tùy ý mô tả một cluster. Người vận hành có thể dùng chúng để gắn thông tin riêng của bản triển khai.

Tag của cluster được lưu trong một tham số toàn cục tên `cluster_tags`. Cũng có thể cấu hình sẵn chúng bằng `rabbitmq.conf`:

```ini
cluster_tags.series = 4.1.x

cluster_tags.purpose = iot_ingress
cluster_tags.region = ca-central-1
cluster_tags.environment = production
```

Để lấy danh sách tag, liệt kê các tham số runtime toàn cục, hoặc lấy tham số runtime toàn cục tên `cluster_tags`, hoặc dùng lệnh `show overview` của [`rabbitmqadmin` v2](../01-cli/01-01-management-cli.md).

> *Ghi chú của người dịch:* trang gốc viết nhầm lệnh là `snow overview`.

**rabbitmqctl với bash**

```bash
# lists global (virtual-host-independent) runtime parameters
rabbitmqctl list_global_parameters
```

**rabbitmqadmin với bash**

```bash
# lists global (virtual-host-independent) runtime parameters
rabbitmqadmin global_parameters list

# another command that includes certain global parameters in its
# output, namely node and cluster tags
rabbitmqadmin show overview
```

**PowerShell**

```PowerShell
# lists global (virtual-host-independent) runtime parameters
rabbitmqctl.bat list_global_parameters
```

**rabbitmqadmin với PowerShell**

```bash
# lists global (virtual-host-independent) runtime parameters
rabbitmqadmin.exe global_parameters list

# another command that includes certain global parameters in its
# output, namely node and cluster tags
rabbitmqadmin.exe show overview
```

**HTTP API**

```ini
GET /api/global-parameters

GET /api/global-parameters/cluster_tags
```

<a id="policies"></a>
## Policy (Policies)

[Policy](./04-01-policies.md) giờ được trình bày trong một hướng dẫn riêng.

<a id="operator-policies"></a>
## Operator policy (Operator Policies)

[Operator policy](./04-01-policies.md#operator-policies) giờ được trình bày trong hướng dẫn về policy.

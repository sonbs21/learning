# Cấu hình Shovel động (Configuring Dynamic Shovels)

> Nguồn: <https://www.rabbitmq.com/docs/shovel-dynamic>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="overview"></a>
## Tổng quan (Overview)

Hướng dẫn này tập trung vào shovel được cấu hình động. Nó giả định bạn đã quen với các khái niệm chính của [Shovel plugin](./06-06-shovel.md).

> **Mẹo (tip)**
>
> Shovel động là loại shovel hiện đại. Khi phân vân, hãy ưu tiên shovel động.
>
> Để bảo đảm một số shovel khởi động sau khi cluster hình thành, hãy kết hợp shovel động với [nhập định nghĩa lúc khởi động](../../how-to-manage-rabbitmq/04-policies-and-parameters/04-03-definitions.md#import-on-boot).

Khác với shovel tĩnh, shovel động được cấu hình bằng [runtime parameter](../../how-to-manage-rabbitmq/04-policies-and-parameters/04-02-parameters.md). Có thể khởi động và dừng chúng bất cứ lúc nào, kể cả bằng chương trình. Shovel động dùng được cho cả công việc tạm thời (một lần) lẫn công việc chạy thường trực.

Thông tin về shovel động được lưu trong cơ sở dữ liệu schema của RabbitMQ, cùng với user, quyền, queue, v.v. Vì vậy có thể xuất chúng cùng các [định nghĩa schema](../../how-to-manage-rabbitmq/04-policies-and-parameters/04-03-definitions.md) khác, kết hợp với [chế độ topology khai báo sẵn](#predeclared-topology).

<a id="configuration"></a>
## Cấu hình (Configuration)

Có thể định nghĩa shovel động bằng [`rabbitmqadmin`](../../how-to-manage-rabbitmq/01-cli/01-01-management-cli.md), [`rabbitmqctl`](../../how-to-manage-rabbitmq/01-cli/01-00-cli.md), qua [HTTP API của management](./06-01-management.md), hoặc (khi đã [bật](./06-00-plugins.md) plugin `rabbitmq_shovel_management`) qua phần quản trị của management UI.

Shovel được khai báo bằng một phần thân định nghĩa, là một đối tượng JSON. Một số khóa là bắt buộc, số khác là tùy chọn. Chúng điều khiển tham số kết nối, giao thức sử dụng, nguồn và đích chuyển message, các tính năng [an toàn dữ liệu](../05-channels-and-reliability/05-02-confirms.md) của giao thức, và nhiều thứ khác.

Mỗi shovel thuộc về một virtual host. Lưu ý rằng Shovel có thể tiêu thụ từ và publish tới không chỉ virtual host khác mà cả một cluster hoàn toàn khác, nên việc chọn virtual host chủ yếu là cách tổ chức các shovel và quyền truy cập tới chúng, giống như phần còn lại của [cơ chế quyền trong RabbitMQ](../../how-to-manage-rabbitmq/03-authentication-and-authorization/03-00-access-control.md).

Mỗi shovel cũng có tên. Tên dùng để nhận diện shovel khi [xem trạng thái](#status), [xóa](#deleting) hoặc [khởi động lại](#restarting).

<a id="declaring"></a>
## Khai báo Shovel động (Declaring a Dynamic Shovel)

Trong ví dụ này, ta sẽ thiết lập một shovel động chuyển message từ queue `"source-queue"` trong cluster RabbitMQ cục bộ sang queue `"target-queue"` trên một node RabbitMQ ở xa, dùng AMQP 0-9-1.

### Dùng công cụ CLI (Using CLI Tools)

Có thể khai báo shovel bằng công cụ CLI hoặc [HTTP API](https://www.rabbitmq.com/docs/http-api-reference).

Với [`rabbitmqctl`](../../how-to-manage-rabbitmq/01-cli/01-00-cli.md), shovel được khai báo bằng lệnh `set_parameter`, lệnh này khai báo một [runtime parameter](../../how-to-manage-rabbitmq/04-policies-and-parameters/04-02-parameters.md). [`rabbitmqadmin`](../../how-to-manage-rabbitmq/01-cli/01-01-management-cli.md) có các lệnh riêng để khai báo shovel trong nhóm `shovels`, cụ thể là `shovels declare_amqp091` và `shovels declare_amqp10`.

Dưới đây là các ví dụ khai báo shovel động bằng công cụ CLI:

**rabbitmqctl với bash**

```bash
# my-shovel here is the name of the shovel
rabbitmqctl set_parameter shovel my-shovel \
  '{"src-protocol": "amqp091", "src-uri": "amqp://", "src-queue": "source-queue", "dest-protocol": "amqp091", "dest-uri": "amqp://remote-server", "dest-queue": "target-queue", "dest-queue-args": {"x-queue-type": "quorum"}}'
```

**rabbitmqadmin với bash**

```bash
# Declare an AMQP 0-9-1 shovel using rabbitmqadmin
rabbitmqadmin shovels declare_amqp091 --name my-shovel \
    --source-uri "amqp://" \
    --destination-uri "amqp://remote-server" \
    --source-queue "source-queue" \
    --destination-queue "target-queue"
```

**rabbitmqctl với PowerShell**

```PowerShell
rabbitmqctl.bat set_parameter shovel my-shovel ^
  "{""src-protocol"": ""amqp091"", ""src-uri"":""amqp://localhost"", ""src-queue"": ""source-queue"", ^
   ""dest-protocol"": ""amqp091"", ""dest-uri"": ""amqp://remote.rabbitmq.local"", ^
   ""dest-queue"": ""target-queue"", ""dest-queue-args"": {""x-queue-type"": ""quorum""}}"
```

**rabbitmqadmin.exe với PowerShell**

```PowerShell
# Declare an AMQP 0-9-1 shovel using rabbitmqadmin
rabbitmqadmin.exe shovels declare_amqp091 --name my-shovel ^
    --source-uri "amqp://" ^
    --destination-uri "amqp://remote-server" ^
    --source-queue "source-queue" ^
    --destination-queue "target-queue"
```

Dưới đây là vài ví dụ khai báo shovel AMQP 1.0:

**rabbitmqctl với bash**

```bash
# AMQP 1.0 shovel using rabbitmqctl set_parameter
rabbitmqctl set_parameter shovel my-amqp10-shovel \
  '{"src-protocol": "amqp10", "src-uri": "amqp://username:password@source-server", "src-address": "/queues/source-queue", "dest-protocol": "amqp10", "dest-uri": "amqp://username:password@dest-server", "dest-address": "/queues/target-queue"}'
```

**rabbitmqadmin với bash**

```bash
# Declare an AMQP 1.0 shovel using rabbitmqadmin
rabbitmqadmin shovels declare_amqp10 --name my-amqp10-shovel \
    --source-uri "amqp://username:password@source-server" \
    --destination-uri "amqp://username:password@dest-server" \
    --source-address "/queues/source-queue" \
    --destination-address "/queues/target-queue"
```

**rabbitmqctl với PowerShell**

```PowerShell
# AMQP 1.0 shovel using rabbitmqctl set_parameter
rabbitmqctl.bat set_parameter shovel my-amqp10-shovel ^
  "{""src-protocol"": ""amqp10"", ""src-uri"": ""amqp://username:password@source-server"", ""src-address"": ""/queues/source-queue"", ""dest-protocol"": ""amqp10"", ""dest-uri"": ""amqp://username:password@dest-server"", ""dest-address"": ""/queues/target-queue""}"
```

**rabbitmqadmin.exe với PowerShell**

```PowerShell
# Declare an AMQP 1.0 shovel using rabbitmqadmin
rabbitmqadmin.exe shovels declare_amqp10 --name my-amqp10-shovel ^
    --source-uri "amqp://username:password@source-server" ^
    --destination-uri "amqp://username:password@dest-server" ^
    --source-address "/queues/source-queue" ^
    --destination-address "/queues/target-queue"
```

Định nghĩa [runtime parameter](../../how-to-manage-rabbitmq/04-policies-and-parameters/04-02-parameters.md) (phần thân) trong các ví dụ này gồm một số khóa:

**Các thiết lập thiết yếu khi định nghĩa Shovel động (Essential Dynamic Shovel Definition Settings)**

| Khóa | Mô tả |
| --- | --- |
| `src-uri` | URI kết nối tới nguồn. Bắt buộc. Xem [tham chiếu AMQP URI](https://www.rabbitmq.com/docs/uri-spec) để biết RabbitMQ xử lý AMQP URI nói chung như thế nào. Các tham số truy vấn:<br><br>• `cacertfile`, `certfile`, `keyfile`: đường dẫn chứng chỉ TLS và khóa riêng của client. Xem chi tiết ở [hướng dẫn TLS](../../how-to-manage-rabbitmq/06-networking/06-02-ssl.md). Chỉ có tác dụng khi scheme của URI là `amqps`.<br><br>• `verify`, `fail_if_no_peer_cert`: dùng để bật hoặc tắt việc xác minh chứng chỉ TLS của server. Xem [Bảo mật connection Shovel bằng TLS](./06-06-shovel.md#tls) và [hướng dẫn TLS](../../how-to-manage-rabbitmq/06-networking/06-02-ssl.md#peer-verification) chung để biết thêm. Chỉ có tác dụng khi scheme của URI là `amqps`. **Quan trọng (important):** từ Erlang 26, peer verification cho client TLS (như shovel) được bật mặc định.<br><br>Giá trị của tham số này có thể là một chuỗi hoặc một danh sách chuỗi. Nếu có nhiều hơn một chuỗi, shovel sẽ chọn ngẫu nhiên **một** URI trong danh sách cho tới khi kết nối được với một endpoint. |
| `src-protocol` | Giao thức dùng khi kết nối tới nguồn: `amqp091`, `amqp10` hoặc `local`. Nếu bỏ qua, mặc định là `amqp091`. Xem các thuộc tính riêng theo giao thức bên dưới. |
| `src-queue` | Queue nguồn mà shovel sẽ tiêu thụ. Phải đặt khóa này hoặc `src-exchange` (nhưng không đặt cả hai).<br><br>Nếu queue nguồn không tồn tại trên virtual host đích và không có tham số `src-queue-args`, shovel sẽ khai báo một classic queue bền vững (durable) không có đối số tùy chọn.<br><br>Shovel có thể dùng topology khai báo sẵn thay vì tự khai báo nguồn. Xem phần [Topology khai báo sẵn](#predeclared-topology) bên dưới. |
| `src-queue-args` | Đối số tùy chọn khi khai báo `src-queue`, ví dụ loại queue. |
| `src-consumer-name` | Tên consumer, tùy chọn. Giá trị này được dùng làm [consumer tag](../02-consuming-messages/02-00-consumers.md#consumer-tags) khi `src-protocol` là `amqp091` hoặc `local`, và làm tên link khi `src-protocol` là `amqp10`.<br><br>Nếu không chỉ định, một giá trị ngẫu nhiên được dùng. |
| `dest-uri` | Giống `src-uri` ở trên nhưng cho connection tới đích. |
| `dest-protocol` | Giao thức dùng khi kết nối tới đích: `amqp091` hoặc `amqp10`. Nếu bỏ qua, mặc định là `amqp091`. Xem các thuộc tính riêng theo giao thức bên dưới. |
| `dest-queue` | Queue mà message sẽ được publish tới. Có thể đặt khóa này hoặc `dest-exchange` (nhưng không đặt cả hai). Nếu không đặt khóa nào, message được publish lại với exchange và routing key ban đầu.<br><br>Nếu queue đích không tồn tại trong virtual host đích và không có tham số `dest-queue-args`, shovel sẽ khai báo một classic queue bền vững không có đối số tùy chọn.<br><br>Shovel có thể dùng topology khai báo sẵn thay vì tự khai báo đích. Xem phần [Topology khai báo sẵn](#predeclared-topology) bên dưới. |
| `dest-queue-args` | Đối số tùy chọn khi khai báo `dest-queue`, ví dụ loại queue. |

> *Ghi chú của người dịch:* ở dòng `dest-protocol`, trang gốc chỉ nêu `amqp091` và `amqp10`, dù bên dưới có hẳn phần tham chiếu cho shovel local với các khóa `dest-*`. Trang [shovel tĩnh](./06-08-shovel-static.md) liệt kê `local` cho cả nguồn và đích.

Còn có các khóa định nghĩa Shovel khác, được trình bày ở phần sau của hướng dẫn này.

### Về URI không có thông tin đăng nhập (On URIs without Credentials)

URI không kèm thông tin đăng nhập sẽ kết nối bằng user mặc định (`guest`), vốn [chỉ được kết nối từ `localhost`](../../how-to-manage-rabbitmq/03-authentication-and-authorization/03-00-access-control.md#loopback-users).

Trong môi trường production, user mặc định [nên dùng tên và mật khẩu được sinh ra](../../how-to-manage-rabbitmq/09-operations/09-04-production-checklist.md#users), hoặc nên bị xóa hẳn và thay bằng user tạo thủ công.

<a id="predeclared-topology"></a>
### Topology khai báo sẵn (Pre-declared Topology)

Shovel có thể dùng topology khai báo sẵn thay vì tự khai báo nguồn và đích.

Ví dụ, điều này có thể cần thiết khi topology được [nhập từ file định nghĩa lúc khởi động](../../how-to-manage-rabbitmq/04-policies-and-parameters/04-03-definitions.md#import-on-boot). Dùng topology khai báo sẵn tránh được vấn đề "con gà và quả trứng" giữa việc nhập định nghĩa và việc khởi động Shovel plugin: plugin phải được bật thì các định nghĩa (phần runtime parameter) mới qua được bước kiểm tra hợp lệ.

Đây là cách cấu hình plugin chờ tới khi nguồn sẵn sàng, [bằng `rabbitmq.conf`](../../how-to-manage-rabbitmq/02-configuration/02-00-configure.md):

```ini
# all shovels started on this node will use pre-declared topology
shovel.topology.predeclared = true
```

Nếu chỉ một số shovel cần dùng topology khai báo sẵn, có thể cấu hình hành vi này cho từng shovel bằng các thuộc tính sau:

**Các thiết lập bổ sung khi định nghĩa Shovel động (Additional Dynamic Shovel Definition Settings)**

| Khóa | Mô tả |
| --- | --- |
| `src-predeclared` | Khi là `true`, plugin chờ tới khi có `src-queue` thay vì tự khai báo topology bằng `src-queue-args`. |
| `dest-predeclared` | Khi là `true`, plugin chờ tới khi có `dest-queue` thay vì tự khai báo topology bằng `dest-queue-args`. |

### Dùng HTTP API (Using HTTP API)

Để khai báo shovel bằng HTTP API, hãy bảo đảm đã bật plugin [management](./06-01-management.md), rồi dùng endpoint sau:

```ini
PUT /api/parameters/shovel/{vhost}/{name}
```

trong đó `{vhost}` là virtual host nơi Shovel sẽ khởi động và `{name}` là tên của shovel mới. User gọi endpoint này phải có đặc quyền (tag) `policymaker`.

Phần thân của yêu cầu là một tài liệu JSON có cấu trúc tương tự phần đã mô tả ở trên:

```ini
{
  "value": {
    "src-protocol": "amqp091",
    "src-uri":  "amqp://localhost",
    "src-queue":  "source-queue",
    "dest-protocol": "amqp091",
    "dest-uri": "amqp://remote.rabbitmq.local",
    "dest-queue": "destination-queue"
  }
}
```

Dưới đây là ví dụ dùng `curl` để khai báo shovel trên node cục bộ bằng [thông tin đăng nhập của user mặc định](../../how-to-manage-rabbitmq/03-authentication-and-authorization/03-00-access-control.md#default-state). Shovel sẽ chuyển message giữa hai queue, `"source-queue"` và `"destination-queue"`, trong virtual host mặc định.

Lưu ý rằng chính lệnh này sẽ thất bại nếu gọi tới một node ở xa. Hãy [thêm user mới](../../how-to-manage-rabbitmq/03-authentication-and-authorization/03-00-access-control.md) có tag `policymaker` để tự thử nghiệm.

```bash
# Note: this user's access is limited to localhost!
curl -v -u guest:guest -X PUT http://localhost:15672/api/parameters/shovel/%2f/my-shovel \
                       -H "content-type: application/json" \
                       -d @- <<EOF
{
  "value": {
    "src-protocol": "amqp091",
    "src-uri": "amqp://localhost",
    "src-queue": "source-queue",
    "dest-protocol": "amqp091",
    "dest-uri": "amqp://localhost",
    "dest-queue": "destination-queue"
  }
}
EOF
```

### Dùng Management UI (Using Management UI)

Để khai báo shovel bằng management UI, trước hết hãy bảo đảm đã bật plugin [management](./06-01-management.md).

Sau đó

 * Vào `Admin` > `Shovel Management` > `Add a new shovel`
 * Điền biểu mẫu với các tham số shovel đã trình bày ở trên
 * Bấm Add shovel

<a id="status"></a>
## Xem trạng thái của Shovel động (Inspecting Status of Dynamic Shovels)

### Dùng công cụ CLI (Using CLI Tools)

Dùng `rabbitmqctl shovel_status` để xem các shovel động trong cluster. Phải bật plugin `rabbitmq_shovel` trên máy chạy lệnh này.

```bash
rabbitmqctl shovel_status --formatter=pretty_table
```

Có thể định dạng kết quả thành JSON và chuyển sang một công cụ như [`jq`](https://stedolan.github.io/jq/):

```bash
rabbitmqctl shovel_status --formatter=json | jq
```

### Dùng HTTP API (Using HTTP API)

`GET /api/shovels` là endpoint dùng để liệt kê các shovel động trong cluster. Endpoint này do plugin `rabbitmq_shovel_management` cung cấp, và plugin phải được bật trên node đích.

```ini
# Note: this user's access is limited to localhost!
 curl -v -u guest:guest -X GET http://localhost:15672/api/shovels/
```

Để xem các shovel trong một virtual host cụ thể, dùng `GET /api/shovels/{vhost}`, trong đó `{vhost}` là tên virtual host. Giá trị phải được mã hóa phần trăm (percent-encoded).

```ini
# Note: this user's access is limited to localhost!
 curl -v -u guest:guest -X GET http://localhost:15672/api/shovels/%2f
```

Để xem trạng thái của một shovel cụ thể, dùng `GET /api/shovels/vhost/{vhost}/{name}`, trong đó `{vhost}` là virtual host mà Shovel đang chạy và `{name}` là tên của shovel. Cả hai giá trị phải được mã hóa phần trăm.

```ini
# Note: this user's access is limited to localhost!
 curl -v -u guest:guest -X GET http://localhost:15672/api/shovels/vhost/%2f/my-shovel
```

### Dùng Management UI (Using Management UI)

 * Vào `Admin` > `Shovel Status`
 * Tìm shovel cần xem trong bảng

<a id="restarting"></a>
## Khởi động lại Shovel (Restarting a Shovel)

Có thể khởi động lại một Shovel động. Việc này làm gián đoạn hoạt động của shovel trong chốc lát và khiến nó kết nối lại tới cả nguồn và đích. Khi shovel dùng [chế độ ack](../05-channels-and-reliability/05-02-confirms.md) phù hợp, sự gián đoạn này là an toàn: mọi message chưa được ack hoặc chưa được confirm ("đang trên đường") đã tiêu thụ từ nguồn hoặc đã publish tới đích sẽ tự động được đưa lại vào queue khi shovel dừng, và được tiêu thụ lại sau khi khởi động lại.

### Dùng công cụ CLI (Using CLI Tools)

Dùng `rabbitmqctl restart_shovel` để khởi động lại một shovel theo tên. Phải bật plugin `rabbitmq_shovel` trên máy chạy lệnh này.

```bash
rabbitmqctl restart_shovel "my-shovel"
```

### Dùng HTTP API (Using HTTP API)

`DELETE /api/shovels/vhost/{vhost}/{name}/restart` là endpoint khởi động lại một shovel động. Endpoint này do plugin `rabbitmq_shovel_management` cung cấp, và plugin phải được bật trên node đích.

`{vhost}` là virtual host mà Shovel đang chạy và `{name}` là tên của shovel cần khởi động lại. Cả hai giá trị phải được mã hóa phần trăm.

```ini
# Note: this user's access is limited to localhost!
 curl -v -u guest:guest -X DELETE http://localhost:15672/api/shovels/vhost/%2f/my-shovel/restart
```

### Dùng Management UI (Using Management UI)

 * Vào `Admin` > `Shovel Status`
 * Tìm shovel cần khởi động lại trong bảng
 * Bấm Restart và chờ lần làm mới giao diện tiếp theo

<a id="deleting"></a>
## Xóa Shovel (Deleting a Shovel)

### Dùng công cụ CLI (Using CLI Tools)

Để xóa Shovel bằng công cụ CLI, dùng `rabbitmqctl clear_parameter` và truyền `shovel` làm tên thành phần, cùng tên của shovel cần xóa:

```bash
rabbitmqctl clear_parameter shovel "my-shovel"
```

### Dùng HTTP API (Using HTTP API)

`DELETE /api/parameters/shovel/{vhost}/{name}` là endpoint dùng để xóa shovel.

`{vhost}` là virtual host mà Shovel đang chạy và `{name}` là tên của shovel cần xóa. Cả hai giá trị phải được mã hóa phần trăm.

```bash
# Note: this user's access is limited to localhost!
curl -v -u guest:guest -X DELETE http://localhost:15672/api/parameters/shovel/%2f/my-shovel
```

<a id="time-based-deletion"></a>
### Xóa theo thời gian (TTL của Shovel) (Time-Based Deletion (Shovel TTL))

Có thể đặt thời gian sống cho shovel động bằng thiết lập nguồn tùy chọn `src-delete-after-duration`, là một số nguyên dương tính bằng giây. Khi hết thời gian, shovel dừng, bất kể lúc đó nó đã chuyển được bao nhiêu message. Shovel AMQP 0-9-1, AMQP 1.0 và local đều hỗ trợ thiết lập này.

Việc đếm ngược bắt đầu khi shovel kết nối tới nguồn, và bắt đầu lại nếu shovel kết nối lại, ví dụ sau khi node khởi động lại hoặc mạng bị lỗi.

`src-delete-after-duration` độc lập với [`src-delete-after`](#amqp091-reference), thiết lập xóa shovel sau khi đã chuyển một số lượng message nhất định. Khi đặt cả hai, điều kiện nào đạt trước sẽ xóa shovel.

Giá trị này có mức tối thiểu cấu hình được, mặc định là 60 giây. Giá trị thấp hơn mức tối thiểu tự động được nâng lên bằng mức đó, và có cảnh báo được ghi log. Có thể điều chỉnh mức tối thiểu bằng khóa `shovel.delete_after_duration_floor` trong `rabbitmq.conf`:

```ini
# lowers the src-delete-after-duration minimum to 30 seconds
shovel.delete_after_duration_floor = 30
```

Không thể đặt mức tối thiểu dưới 15 giây, để tránh những shovel sống quá ngắn và việc tạo/xóa shovel liên tục rất tốn kém.

<a id="amqp091-reference"></a>
## Tham chiếu định nghĩa Shovel AMQP 0-9-1 (AMQP 0-9-1 Shovel Definition Reference)

Có một số thuộc tính Shovel chưa được nhắc tới trong ví dụ trên. Chúng không thay đổi căn bản cách shovel động hoạt động, và không thay đổi quá trình khai báo.

**Các thiết lập tùy chọn khi định nghĩa Shovel động (AMQP 0-9-1)**

| Khóa | Mô tả |
| --- | --- |
| `reconnect-delay` | Thời gian (giây) chờ trước khi kết nối lại tới broker sau khi bị ngắt ở một trong hai đầu. Mặc định là 1. |
| `ack-mode` | Quy định cách shovel [ack](../05-channels-and-reliability/05-02-confirms.md) message đã tiêu thụ. Giá trị hợp lệ là `on-confirm`, `on-publish` và `no-ack`. Mặc định là `on-confirm`.<br><br>Nếu là `on-confirm` (mặc định), message được [ack](../05-channels-and-reliability/05-02-confirms.md) với broker nguồn sau khi đích đã confirm. Cách này xử lý được lỗi mạng và lỗi broker mà không mất message, và là lựa chọn chậm nhất.<br><br>Nếu là `on-publish`, message được [ack](../05-channels-and-reliability/05-02-confirms.md) với broker nguồn sau khi đã publish tới đích (nhưng chưa được confirm). Có thể mất message khi mạng hoặc broker lỗi.<br><br>Nếu là `no-ack`, [ack tự động](../05-channels-and-reliability/05-02-confirms.md) sẽ được dùng. Lựa chọn này cho thông lượng cao nhất nhưng không an toàn (sẽ mất message khi mạng hoặc broker lỗi). |
| `src-delete-after` | Quy định khi nào (nếu có) shovel tự xóa. Điều này có ích khi dùng shovel như một thao tác di chuyển, tức để chuyển message từ queue này sang queue khác theo nhu cầu phát sinh.<br><br>Mặc định là `never`, nghĩa là shovel không bao giờ tự xóa.<br><br>Nếu là `queue-length`, shovel sẽ đo độ dài queue nguồn lúc khởi động, và tự xóa sau khi đã chuyển đúng số message đó.<br><br>Nếu là một số nguyên, shovel sẽ chuyển số message đó rồi tự xóa. Không thể dùng lựa chọn này cùng với `ack-mode` là `no-ack`. |
| `src-delete-after-duration` | Thời gian sống của shovel, tính bằng giây. Khi hết thời gian, shovel sẽ tự xóa. Xem [Xóa theo thời gian](#time-based-deletion).<br><br>Giá trị thấp hơn mức tối thiểu cấu hình được (mặc định 60 giây) tự động được nâng lên bằng mức đó. |
| `src-prefetch-count` | Số message chưa được ack tối đa được sao chép qua shovel tại bất kỳ thời điểm nào. Mặc định là `1000`. |
| `src-exchange` | Exchange để tiêu thụ. Phải đặt khóa này hoặc `src-queue` (nhưng không đặt cả hai).<br><br>Shovel sẽ khai báo một queue độc quyền (exclusive) và bind nó với exchange này bằng `src-exchange-key` trước khi tiêu thụ từ queue.<br><br>Nếu exchange nguồn không tồn tại trên broker nguồn, nó sẽ không được khai báo; shovel sẽ không khởi động được. |
| `src-exchange-key` | Routing key khi dùng `src-exchange`. |
| `src-consumer-args` | Đối số của consumer, như `x-single-active-consumer` hoặc `x-stream-offset`. |
| `dest-exchange` | Exchange mà message sẽ được publish tới. Có thể đặt khóa này hoặc `dest-queue` (nhưng không đặt cả hai).<br><br>Nếu exchange đích không tồn tại trên broker đích, nó sẽ không được khai báo; shovel sẽ không khởi động được. |
| `dest-exchange-key` | Routing key khi dùng `dest-exchange`. Nếu không đặt, routing key ban đầu của message sẽ được dùng. |
| `dest-publish-properties` | Một map (đối tượng JSON) gồm các thuộc tính cần ghi đè khi chuyển message. Hiện chưa hỗ trợ đặt header theo cách này. Mặc định là `{}`. |
| `dest-add-forward-headers` | Có thêm các header `x-shovelled` vào message được chuyển, cho biết nó được chuyển từ đâu tới đâu, hay không. Mặc định là false. |
| `dest-add-timestamp-header` | Có thêm header `x-shovelled-timestamp` vào message được chuyển, chứa thời điểm (giây tính từ epoch) message được chuyển, hay không. Mặc định là false. |

<a id="amqp10-reference"></a>
## Tham chiếu định nghĩa Shovel AMQP 1.0 (AMQP 1.0 Shovel Definition Reference)

Các thuộc tính nguồn và đích của AMQP 1.0 có một số khác biệt so với AMQP 0-9-1.

**Các thiết lập tùy chọn khi định nghĩa Shovel động (AMQP 1.0)**

| Khóa | Mô tả |
| --- | --- |
| `src-uri` | AMQP URI của nguồn. Bắt buộc. URI của AMQP 1.0 hiện thực một phần những gì mô tả trong [tham chiếu AMQP URI](https://www.rabbitmq.com/docs/uri-spec). AMQP 1.0 không có khái niệm [virtual host](../../how-to-manage-rabbitmq/02-configuration/02-03-vhosts.md), nên không hỗ trợ phần đường dẫn của URI. Tập tham số truy vấn nó hỗ trợ khác với URI của AMQP 0.9.1:<br><br>• `idle_time_out`: khoảng thời gian heartbeat.<br><br>• `hostname`: cho biết đích của connection. Ý nghĩa chính xác tùy broker AMQP 1.0 đích. Ví dụ, Azure ServiceBus đòi hỏi đặt trường này ngay cả khi nó giống phần host trong URI. Với RabbitMQ, có thể dùng trường này để chỉ định [virtual host](../../how-to-manage-rabbitmq/02-configuration/02-03-vhosts.md) đích nếu nó khác mặc định; khi đó đặt tham số truy vấn này là `vhost:{name}`, ví dụ `vhost:example-vhost`.<br><br>• `sasl`: `anon`, `none` hoặc `plain`. Mặc định là `none`. Khi dùng `plain`, cần đặt phần user và mật khẩu của URI.<br><br>• `cacertfile`, `certfile`, `keyfile`: đường dẫn chứng chỉ TLS và khóa riêng của client. Xem chi tiết ở [hướng dẫn TLS](../../how-to-manage-rabbitmq/06-networking/06-02-ssl.md). Chỉ có tác dụng khi scheme của URI là `amqps`.<br><br>• `verify`, `fail_if_no_peer_cert`: dùng để bật hoặc tắt việc xác minh chứng chỉ TLS của server. Xem chi tiết ở [hướng dẫn TLS](../../how-to-manage-rabbitmq/06-networking/06-02-ssl.md#peer-verification). Chỉ có tác dụng khi scheme của URI là `amqps`. **Quan trọng (important):** từ Erlang 26, peer verification cho client TLS (như shovel) được bật mặc định. |
| `src-address` | Địa chỉ link AMQP 1.0. Bắt buộc. |
| `dest-address` | Địa chỉ link AMQP 1.0. Bắt buộc. |
| `src-prefetch-count` | Số message chưa được ack tối đa được sao chép qua shovel tại bất kỳ thời điểm nào. Mặc định là `1000`. |
| `dest-properties` | Các thuộc tính cần ghi đè khi chuyển message. Xem chi tiết mọi thuộc tính có thể dùng ở đặc tả AMQP 1.0 §3.2.4. |
| `dest-application-properties` | Các application property cần đặt khi chuyển message. |
| `dest-add-forward-headers` | Có thêm các application property `x-shovelled` vào message được chuyển, cho biết nó được chuyển từ đâu tới đâu, hay không. Mặc định là false. |
| `dest-add-timestamp-header` | Có đặt header `creation_time` thành thời điểm (mili giây tính từ epoch) message được publish lại hay không. Mặc định là false. |
| `reconnect-delay` | Thời gian (giây) chờ trước khi kết nối lại tới broker sau khi bị ngắt ở một trong hai đầu. Mặc định là 1. |
| `ack-mode` | Quy định cách shovel [ack](../05-channels-and-reliability/05-02-confirms.md) message đã tiêu thụ. Giá trị hợp lệ là `on-confirm`, `on-publish` và `no-ack`. Mặc định là `on-confirm`.<br><br>Nếu là `on-confirm` (mặc định), message được [ack](../05-channels-and-reliability/05-02-confirms.md) với broker nguồn sau khi đích đã confirm. Cách này xử lý được lỗi mạng và lỗi broker mà không mất message, và là lựa chọn chậm nhất.<br><br>Nếu là `on-publish`, message được [ack](../05-channels-and-reliability/05-02-confirms.md) với broker nguồn sau khi đã publish tới đích (nhưng chưa được confirm). Có thể mất message khi mạng hoặc broker lỗi.<br><br>Nếu là `no-ack`, [ack tự động](../05-channels-and-reliability/05-02-confirms.md) sẽ được dùng. Lựa chọn này cho thông lượng cao nhất nhưng không an toàn (sẽ mất message khi mạng hoặc broker lỗi). |
| `src-delete-after` | Quy định khi nào (nếu có) shovel tự xóa. Điều này có ích khi dùng shovel như một thao tác di chuyển, tức để chuyển message từ queue này sang queue khác theo nhu cầu phát sinh.<br><br>Mặc định là `never`, nghĩa là shovel không bao giờ tự xóa.<br><br>Nếu là một số nguyên, shovel sẽ chuyển số message đó rồi tự xóa. Không thể dùng lựa chọn này cùng với `ack-mode`: `no-ack`. |
| `src-delete-after-duration` | Thời gian sống của shovel, tính bằng giây. Khi hết khoảng thời gian này, shovel sẽ tự xóa. Xem [Xóa theo thời gian](#time-based-deletion).<br><br>Giá trị thấp hơn mức tối thiểu cấu hình được (mặc định 60 giây) tự động được nâng lên bằng mức đó. |

<a id="local-reference"></a>
## Tham chiếu định nghĩa Shovel local (Local Shovel Definition Reference)

Có một số thuộc tính Shovel chưa được nhắc tới trong ví dụ trên. Chúng không thay đổi căn bản cách shovel động hoạt động, và không thay đổi quá trình khai báo.

**Các thiết lập tùy chọn khi định nghĩa Shovel động (local)**

| Khóa | Mô tả |
| --- | --- |
| `reconnect-delay` | Thời gian (giây) chờ trước khi kết nối lại tới broker sau khi bị ngắt ở một trong hai đầu. Mặc định là 1. |
| `ack-mode` | Quy định cách shovel [ack](../05-channels-and-reliability/05-02-confirms.md) message đã tiêu thụ. Giá trị hợp lệ là `on-confirm`, `on-publish` và `no-ack`. Mặc định là `on-confirm`.<br><br>Nếu là `on-confirm` (mặc định), message được [ack](../05-channels-and-reliability/05-02-confirms.md) với broker nguồn sau khi đích đã confirm. Cách này xử lý được lỗi mạng và lỗi broker mà không mất message, và là lựa chọn chậm nhất.<br><br>Nếu là `on-publish`, message được [ack](../05-channels-and-reliability/05-02-confirms.md) với broker nguồn sau khi đã publish tới đích (nhưng chưa được confirm). Có thể mất message khi mạng hoặc broker lỗi.<br><br>Nếu là `no-ack`, [ack tự động](../05-channels-and-reliability/05-02-confirms.md) sẽ được dùng. Lựa chọn này cho thông lượng cao nhất nhưng không an toàn (sẽ mất message khi mạng hoặc broker lỗi). |
| `src-delete-after` | Quy định khi nào (nếu có) shovel tự xóa. Điều này có ích khi dùng shovel như một thao tác di chuyển, tức để chuyển message từ queue này sang queue khác theo nhu cầu phát sinh.<br><br>Mặc định là `never`, nghĩa là shovel không bao giờ tự xóa.<br><br>Nếu là `queue-length`, shovel sẽ đo độ dài queue nguồn lúc khởi động, và tự xóa sau khi đã chuyển đúng số message đó.<br><br>Nếu là một số nguyên, shovel sẽ chuyển số message đó rồi tự xóa. Không thể dùng lựa chọn này cùng với `ack-mode : no-ack`. |
| `src-delete-after-duration` | Thời gian sống của shovel, tính bằng giây. Khi hết thời gian, shovel sẽ tự xóa. Xem [Xóa theo thời gian](#time-based-deletion).<br><br>Giá trị thấp hơn mức tối thiểu cấu hình được (mặc định 60 giây) tự động được nâng lên bằng mức đó. |
| `src-prefetch-count` | Số message chưa được ack tối đa được sao chép qua shovel tại bất kỳ thời điểm nào. Mặc định là `1000`. |
| `src-exchange` | Exchange để tiêu thụ. Phải đặt khóa này hoặc `src-queue` (nhưng không đặt cả hai).<br><br>Shovel sẽ khai báo một queue độc quyền (exclusive) và bind nó với exchange này bằng `src-exchange-key` trước khi tiêu thụ từ queue.<br><br>Nếu exchange nguồn không tồn tại trên broker nguồn, nó sẽ không được khai báo; shovel sẽ không khởi động được. |
| `src-exchange-key` | Routing key khi dùng `src-exchange`. |
| `src-consumer-args` | Đối số của consumer, như `x-single-active-consumer` hoặc `x-stream-offset`. |
| `dest-exchange` | Exchange mà message sẽ được publish tới. Có thể đặt khóa này hoặc `dest-queue` (nhưng không đặt cả hai).<br><br>Nếu exchange đích không tồn tại trên broker đích, nó sẽ không được khai báo; shovel sẽ không khởi động được. |
| `dest-exchange-key` | Routing key khi dùng `dest-exchange`. Nếu không đặt, routing key ban đầu của message sẽ được dùng. |
| `dest-add-forward-headers` | Có thêm các header `x-opt-shovelled` vào message được chuyển, cho biết nó được chuyển từ đâu tới đâu, hay không. Mặc định là false. |
| `dest-add-timestamp-header` | Có thêm header `x-opt-shovelled-timestamp` vào message được chuyển, chứa thời điểm (giây tính từ epoch) message được chuyển, hay không. Mặc định là false. |

## Giám sát Shovel (Monitoring Shovels)

Xem [Giám sát Shovel](./06-06-shovel.md#status) trong hướng dẫn tổng quan về Shovel plugin.

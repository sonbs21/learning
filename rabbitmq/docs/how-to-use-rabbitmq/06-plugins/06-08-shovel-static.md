# Cấu hình Shovel tĩnh (Configuring Static Shovels)

> Nguồn: <https://www.rabbitmq.com/docs/shovel-static>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="overview"></a>
## Tổng quan (Overview)

Hướng dẫn này tập trung vào shovel được cấu hình tĩnh. Nó giả định bạn đã quen với các khái niệm chính của [Shovel plugin](./06-06-shovel.md).

> **Mẹo (tip)**
>
> [Shovel động](./06-07-shovel-dynamic.md) là loại shovel hiện đại. Khi phân vân, hãy ưu tiên shovel động.
>
> Để bảo đảm một số shovel khởi động sau khi cluster hình thành, hãy kết hợp shovel động với [nhập định nghĩa lúc khởi động](../../how-to-manage-rabbitmq/04-policies-and-parameters/04-03-definitions.md#import-on-boot).

Khác với [shovel động](./06-07-shovel-dynamic.md), shovel tĩnh được cấu hình bằng [file cấu hình nâng cao](../../how-to-manage-rabbitmq/02-configuration/02-00-configure.md). Chúng khởi động khi node khởi động, và chủ yếu hữu ích cho công việc chạy thường trực. Mọi thay đổi trong cấu hình shovel tĩnh đều cần khởi động lại node, nên chúng rất kém linh hoạt.

Đa số người dùng **nên ưu tiên shovel động** hơn shovel tĩnh, vì chúng linh hoạt và dễ tự động hóa. Sinh ra định nghĩa shovel động (một tài liệu JSON) thường dễ hơn so với định nghĩa shovel tĩnh (dùng Erlang term).

<a id="configuration"></a>
## Cấu hình (Configuration)

Cấu hình của Shovel plugin phải được định nghĩa trong [file cấu hình nâng cao](../../how-to-manage-rabbitmq/02-configuration/02-00-configure.md#advanced-config-file).

Nó gồm một mệnh đề `shovels` duy nhất, liệt kê các shovel cần khởi động khi node khởi động:

```erlang
{rabbit, [
  %% ...
]},

{rabbitmq_shovel, [
  {shovels, [
    {shovel_one, [
      %% shovel_one properties ...
    ]},
    %% ...
  ]}
]}
```

Bên dưới có một [cấu hình ví dụ](#example-config) (cố ý viết dài dòng).

Mỗi phần tử của mệnh đề `shovels` là một shovel tĩnh có tên. Các tên trong danh sách phải khác nhau.

Ở cấp cao nhất, định nghĩa shovel trông như sau:

```erlang
{shovel_name, [
  {source, [
    %% protocol-specific source configuration goes here
  ]},
  {destination, [
    %% protocol-specific destination configuration goes here
  ]},
  %% 'confirm' is the default acknowledgement mode
  {ack_mode, confirm},
  %% reconnect with a 5 second delay
  {reconnect_delay, 5}
]}
```

trong đó `shovel_name` là tên của shovel (một Erlang atom). Cần đặt tên trong dấu nháy đơn (`'`) nếu nó không bắt đầu bằng chữ thường, hoặc nếu nó chứa ký tự khác ngoài chữ, số, dấu gạch dưới (`_`) và `@`.

> *Ghi chú của người dịch:* ví dụ trên dùng `{ack_mode, confirm}` và gọi đó là giá trị mặc định. Nhưng bảng bên dưới liệt kê giá trị hợp lệ là `on-confirm`, `on-publish`, `no-ack`, và các cấu hình đầy đủ ở cuối trang dùng `{ack_mode, on_confirm}`. Nên theo các cấu hình ở cuối trang.

### Nguồn và đích (The Source and The Destination)

Shovel chuyển message từ nguồn tới đích.

Hai khóa `source` và `destination` là **bắt buộc**, và chứa các khóa con riêng theo giao thức. Hiện hỗ trợ hai giao thức là AMQP 0.9.1 và AMQP 1.0. Nguồn và đích không bắt buộc dùng cùng giao thức. Mọi thuộc tính khác là tùy chọn.

`source` là khóa bắt buộc, và có các thuộc tính khác nhau tùy giao thức. Có hai thuộc tính chung cho mọi giao thức: `protocol` và `uris`. `protocol` hỗ trợ ba giá trị `amqp091`, `amqp10` và `local`, lần lượt cho shovel AMQP 0-9-1, AMQP 1.0 và local:

```erlang
%% for AMQP 0-9-1
{protocol, amqp091}
```

`uris` là danh sách [URI kết nối AMQP](https://www.rabbitmq.com/docs/uri-spec):

```erlang
{uris, [
        "amqp://fred:secret@host1.domain/my_vhost",
        "amqp://john:secret@host2.domain/my_vhost"
       ]}
```

Cú pháp URI được mở rộng với phần truy vấn để có thể cấu hình thêm tham số kết nối. Xem [tham chiếu tham số truy vấn](https://www.rabbitmq.com/docs/uri-query-parameters) để biết những tham số dùng được cho shovel tĩnh, như chứng chỉ TLS và khóa riêng.

### Khóa nguồn dùng chung (General Source Keys)

Một số khóa được hỗ trợ cho cả nguồn AMQP 0-9-1, AMQP 1.0 và local. Chúng được mô tả dưới đây.

> *Ghi chú của người dịch:* trang gốc trình bày các khóa trong bảng HTML có chứa đoạn mã. Ở đây mỗi khóa được viết thành một mục riêng vì bảng markdown không chứa được khối mã. Một số khóa được trang gốc viết bằng dấu gạch nối (như `reconnect-delay`), nhưng các cấu hình ví dụ dùng dấu gạch dưới (`reconnect_delay`); khi viết cấu hình, hãy theo dạng trong ví dụ.

**Các khóa (thuộc tính) chung của Shovel tĩnh, không phụ thuộc giao thức (Common (Protocol-Independent) Static Shovel Keys (Properties))**

**`reconnect-delay`**

Thời gian (giây) chờ trước khi kết nối lại tới broker sau khi bị ngắt ở một trong hai đầu. Mặc định là 1.

```erlang
{reconnect_delay, 5}
```

sẽ chờ năm giây trước khi kết nối lại sau lỗi. Giá trị `0` nghĩa là không kết nối lại: shovel sẽ dừng sau lỗi đầu tiên hoặc sau lần kết nối không thành công đầu tiên.

**`ack-mode`**

Quy định cách shovel [ack](../05-channels-and-reliability/05-02-confirms.md) message đã tiêu thụ. Giá trị hợp lệ là `on-confirm`, `on-publish` và `no-ack`. Mặc định là `on-confirm`.

Nếu là `on-confirm` (mặc định), message được [ack](../05-channels-and-reliability/05-02-confirms.md) với broker nguồn sau khi đích đã confirm. Cách này xử lý được lỗi mạng và lỗi broker mà không mất message, và là lựa chọn chậm nhất.

Nếu là `on-publish`, message được [ack](../05-channels-and-reliability/05-02-confirms.md) với broker nguồn sau khi đã publish tới đích (nhưng chưa được confirm). Có thể mất message khi mạng hoặc broker lỗi.

Nếu là `no-ack`, [ack tự động](../05-channels-and-reliability/05-02-confirms.md) sẽ được dùng. Lựa chọn này cho thông lượng cao nhất nhưng không an toàn (sẽ mất message khi mạng hoặc broker lỗi).

**`delete-after-duration`**

Thời gian sống của shovel, tính bằng giây. Khi hết thời gian, shovel dừng, bất kể lúc đó nó đã chuyển được bao nhiêu message. Shovel AMQP 0-9-1, AMQP 1.0 và local đều hỗ trợ thiết lập này. Việc đếm ngược bắt đầu khi shovel kết nối tới nguồn, và bắt đầu lại nếu shovel kết nối lại.

```erlang
{delete_after_duration, 3600}
```

Giá trị thấp hơn mức tối thiểu cấu hình được (mặc định 60 giây) tự động được nâng lên bằng mức đó. Mức tối thiểu do khóa `shovel.delete_after_duration_floor` trong `rabbitmq.conf` điều khiển, và không thể đặt dưới 15 giây. Xem [Xóa theo thời gian](./06-07-shovel-dynamic.md#time-based-deletion).

### Khóa nguồn AMQP 0-9-1 (AMQP 0-9-1 Source Keys)

Các khóa nguồn riêng của AMQP 0-9-1 được trình bày riêng:

**Các khóa (thuộc tính) nguồn AMQP 0-9-1**

**`declarations`**

Danh sách tùy chọn các thao tác AMQP 0-9-1 mà Shovel thực hiện trước khi bắt đầu chuyển message. Chúng thường được dùng để thiết lập topology.

```erlang
  {declarations, [
    %% declaration list
  ]}
```

Các khai báo theo tên method và thuộc tính mà [RabbitMQ Erlang Client](https://www.rabbitmq.com/client-libraries/erlang-client-user-guide) dùng.

Một ví dụ khai báo tối giản:

```erlang
  {declarations, [
                   'queue.declare',
                   {'queue.bind', [
                                    {exchange, <<"my_exchange">>},
                                    {queue,    <<>>}
                                  ]}
                 ]}
```

trước hết sẽ khai báo một queue ẩn danh, rồi bind nó với exchange tên `"my_exchange"`. Tên queue `<<>>` ở method `queue.bind` nghĩa là "dùng queue được khai báo gần nhất trên channel này".

Mỗi phần tử của danh sách khai báo là một method AMQP 0-9-1 viết dưới dạng atom trong dấu nháy đơn như `'queue.declare'`, hoặc một tuple có phần tử đầu là atom của method và phần tử thứ hai là property list gồm các tham số.

Nếu chỉ dùng tên method, mọi tham số nhận giá trị mặc định (như minh họa với `'queue.declare'` ở trên).

Nếu dùng tuple và property list, các thuộc tính trong danh sách chỉ định tường minh một phần hoặc toàn bộ tham số.

Đây là một ví dụ khác:

```erlang
{'exchange.declare', [
                      {exchange, <<"my_exchange">>},
                      {type, <<"direct">>},
                      durable
                     ]}
```

sẽ khai báo một direct exchange bền vững tên "`my_exchange`".

**`queue`**

Tên của queue nguồn, là một giá trị binary của Erlang. Thuộc tính này là bắt buộc:

```erlang
{queue, <<"queue.1">>}
```

`queue.1` là tên của queue cần chuyển message đi, dưới dạng chuỗi binary.

Queue này phải tồn tại. Dùng `declarations` đã trình bày ở trên để khai báo queue hoặc bảo đảm nó tồn tại. Nếu giá trị là `<<>>` (chuỗi binary rỗng) thì *queue được khai báo gần nhất* trong `declarations` được dùng. Nhờ vậy có thể khai báo và dùng queue ẩn danh.

Xem thêm phần [Topology khai báo sẵn](#predeclared-topology) bên dưới.

**`prefetch-count`**

Số message chưa được ack tối đa được sao chép qua shovel tại bất kỳ thời điểm nào. Mặc định là `1000`:

```erlang
{prefetch_count, 1000}
```

<a id="predeclared-topology"></a>
#### Topology khai báo sẵn (Predeclared topology)

Thuộc tính `declarations` thường được dùng để thiết lập topology. Ít nhất, nó phải thiết lập queue nguồn.

Có những kịch bản triển khai mà topology được tự động [nhập từ file định nghĩa lúc khởi động](../../how-to-manage-rabbitmq/04-policies-and-parameters/04-03-definitions.md#import-on-boot). Khi đó, có thể cấu hình plugin chờ tới khi có queue bằng cách thêm dòng sau vào file `rabbitmq.conf`:

```ini
shovel.topology.predeclared = true
```

Với cấu hình trên, nếu shovel tĩnh không có thuộc tính `declarations` hoặc thuộc tính này rỗng, plugin sẽ chờ tới khi `queue` của nguồn được khai báo.

### Khóa nguồn AMQP 1.0 (AMQP 1.0 Source Keys)

Các thiết lập nguồn của AMQP 1.0 khác với nguồn AMQP 0-9-1.

**Các khóa (thuộc tính) nguồn AMQP 1.0**

**`source_address`**

Địa chỉ nguồn của link AMQP 1.0. Khóa này là bắt buộc:

```erlang
{source_address, <<"my-address">>}
```

**`prefetch-count`**

Khóa tùy chọn này đặt lượng link credit sẽ cấp cho link nhận. Credit tự động được cấp lại khi nó xuống dưới một phần mười giá trị này. Mặc định là 1000. Nó có dạng

```erlang
  {prefetch_count, 10}
```

### Khóa nguồn của Shovel local (Local Shovel Source Keys)

Các khóa nguồn riêng của shovel local được trình bày riêng:

**Các khóa (thuộc tính) nguồn của Shovel local**

**`declarations`**

Danh sách tùy chọn các thao tác AMQP 0-9-1 mà Shovel thực hiện trước khi bắt đầu chuyển message. Chúng thường được dùng để thiết lập topology.

```erlang
  {declarations, [
    %% declaration list
  ]}
```

Các khai báo theo tên method và thuộc tính mà [RabbitMQ Erlang Client](https://www.rabbitmq.com/client-libraries/erlang-client-user-guide) dùng.

Một ví dụ khai báo tối giản:

```erlang
  {declarations, [
                   'queue.declare',
                   {'queue.bind', [
                                    {exchange, <<"my_exchange">>},
                                    {queue,    <<>>}
                                  ]}
                 ]}
```

trước hết sẽ khai báo một queue ẩn danh, rồi bind nó với exchange tên `"my_exchange"`. Tên queue `<<>>` ở method `queue.bind` nghĩa là "dùng queue được khai báo gần nhất trên channel này".

Mỗi phần tử của danh sách khai báo là một method AMQP 0-9-1 viết dưới dạng atom trong dấu nháy đơn như `'queue.declare'`, hoặc một tuple có phần tử đầu là atom của method và phần tử thứ hai là property list gồm các tham số.

Nếu chỉ dùng tên method, mọi tham số nhận giá trị mặc định (như minh họa với `'queue.declare'` ở trên).

Nếu dùng tuple và property list, các thuộc tính trong danh sách chỉ định tường minh một phần hoặc toàn bộ tham số.

Đây là một ví dụ khác:

```erlang
{'exchange.declare', [
                      {exchange, <<"my_exchange">>},
                      {type, <<"direct">>},
                      durable
                     ]}
```

sẽ khai báo một direct exchange bền vững tên "`my_exchange`".

**`queue`**

Tên của queue nguồn, là một giá trị binary của Erlang. Thuộc tính này là bắt buộc:

```erlang
{queue, <<"queue.1">>}
```

`queue.1` là tên của queue cần chuyển message đi, dưới dạng chuỗi binary.

Queue này phải tồn tại. Dùng `declarations` đã trình bày ở trên để khai báo queue hoặc bảo đảm nó tồn tại. Nếu giá trị là `<<>>` (chuỗi binary rỗng) thì *queue được khai báo gần nhất* trong `declarations` được dùng. Nhờ vậy có thể khai báo và dùng queue ẩn danh.

Xem thêm phần [Topology khai báo sẵn](#predeclared-topology-local) bên dưới.

**`prefetch-count`**

Số message chưa được ack tối đa được sao chép qua shovel tại bất kỳ thời điểm nào. Mặc định là `1000`:

```erlang
{prefetch_count, 1000}
```

<a id="predeclared-topology-local"></a>
#### Topology khai báo sẵn (Predeclared Topology)

Thuộc tính `declarations` thường được dùng để thiết lập topology. Ít nhất, nó phải thiết lập queue nguồn.

Có những kịch bản triển khai mà topology được tự động [nhập từ file định nghĩa lúc khởi động](../../how-to-manage-rabbitmq/04-policies-and-parameters/04-03-definitions.md#import-on-boot). Khi đó, có thể cấu hình plugin chờ tới khi có queue bằng cách thêm dòng sau vào file `rabbitmq.conf`:

```ini
shovel.topology.predeclared = true
```

Với cấu hình trên, nếu shovel tĩnh không có thuộc tính `declarations` hoặc thuộc tính này rỗng, plugin sẽ chờ tới khi `queue` của nguồn được khai báo.

## Đích (Destination)

`destination` là khóa bắt buộc, và có các thuộc tính khác nhau tùy giao thức. Có hai thuộc tính chung cho mọi giao thức: `protocol` và `uris`. `protocol` hỗ trợ ba giá trị `amqp091`, `amqp10` và `local`, lần lượt cho shovel AMQP 0-9-1, AMQP 1.0 và local:

```erlang
%% for AMQP 0-9-1
{protocol, amqp091}
```

`uris` là danh sách [URI kết nối AMQP](https://www.rabbitmq.com/docs/uri-spec):

```erlang
{uris, [
        "amqp://fred:secret@host1.domain/my_vhost",
        "amqp://john:secret@host2.domain/my_vhost"
       ]}
```

Cú pháp URI được mở rộng với phần truy vấn để có thể cấu hình thêm tham số kết nối. Xem [tham chiếu tham số truy vấn](https://www.rabbitmq.com/docs/uri-query-parameters) để biết những tham số dùng được cho shovel tĩnh, như chứng chỉ TLS và khóa riêng.

### Khóa đích dùng chung (General Destination Keys)

**Các khóa (thuộc tính) đích dùng chung**

**`reconnect-delay`**

Thời gian (giây) chờ trước khi kết nối lại tới broker sau khi bị ngắt ở một trong hai đầu. Mặc định là 1.

```erlang
{reconnect_delay, 5}
```

sẽ chờ năm giây trước khi kết nối lại sau lỗi. Giá trị `0` nghĩa là không kết nối lại: shovel sẽ dừng sau lỗi đầu tiên hoặc sau lần kết nối không thành công đầu tiên.

### Khóa đích AMQP 0-9-1 (AMQP 0-9-1 Destination Keys)

**Các khóa (thuộc tính) đích AMQP 0-9-1**

**`publish_properties`**

Khóa tùy chọn này điều khiển [các thuộc tính message](../01-publishing-messages/01-00-publishers.md#message-properties) mà shovel đặt hoặc ghi đè. Nó có dạng sau

```erlang
{publish_properties, [
  {delivery_mode, 2}
]}
```

trong đó các thuộc tính trong danh sách được đặt vào basic properties của mỗi message trước khi publish lại.

Ví dụ cụ thể này sẽ đánh dấu mọi message được publish lại là persistent:

```erlang
{publish_properties, [
  {delivery_mode, 2}
]}
```

Theo mặc định, các thuộc tính ban đầu của message được giữ nguyên, nhưng có thể dùng mệnh đề này để thay đổi hoặc đặt bất kỳ thuộc tính nào đã biết:

 * `content_type`
 * `content_encoding`
 * `headers`
 * `delivery_mode`
 * `priority`
 * `correlation_id`
 * `reply_to`
 * `expiration`
 * `message_id`
 * `timestamp`
 * `type`
 * `user_id`
 * `app_id`
 * `cluster_id`

**`publish_fields`**

Khóa tùy chọn này tương tự `publish_properties`, nhưng điều khiển các thiết lập publish thay vì các thuộc tính message mà consumer đọc được. Nó có dạng

```erlang
{publish_fields, [
                    {exchange, <<"my_exchange">>},
                    {routing_key, <<"from_shovel">>}
                  ]}
```

trong đó các thuộc tính trong danh sách được dùng để đặt các *trường* của method `basic.publish` dùng để publish lại message.

Theo mặc định, message được publish lại với tên exchange và routing key ban đầu. Khi chỉ định

```erlang
{publish_fields, [
                    {exchange, <<"my_exchange">>},
                    {routing_key, <<"from_shovel">>}
                  ]}
```

message sẽ được publish lại tới một exchange chỉ định tường minh với một routing key cố định, tường minh.

**`add_timestamp_header`**

Khóa boolean này điều khiển việc có thêm header tùy chỉnh `x-shovelled-timestamp` vào message trước khi publish lại hay không:

```erlang
{add_timestamp_header, true}
```

Giá trị của header này là thời điểm (giây tính từ epoch) message được chuyển. Theo mặc định, header không được thêm.

**`add_forward_headers`**

Khi là true, shovel sẽ thêm một số header tùy chỉnh vào message: `shovelled-by`, `shovel-type`, `shovel-name`, để cung cấp thêm metadata về việc chuyển.

```erlang
{add_forward_headers, true}
```

### Khóa đích AMQP 1.0 (AMQP 1.0 Destination Keys)

**Các khóa (thuộc tính) đích AMQP 1.0**

**`target_address`**

Địa chỉ đích của link AMQP 1.0 gửi:

```erlang
{target_address, <<"some-address">>}
```

**`properties`**

Khóa tùy chọn này điều khiển những thuộc tính bổ sung nào được thêm khi publish lại message. Nó có dạng

```erlang
{properties, [
  {content_typle, <<"application/json">>}
]}
```

Các khóa dùng được gồm `message_id`, `user_id`, `to`, `subject`, `reply_to`, `correlation_id`, `content_type`, `content_encoding`, `absolute_expiry_time`, `creation_time`. Xem đặc tả AMQP 1.0 (§3.2.4) để biết mọi khóa và giá trị dùng được.

> *Ghi chú của người dịch:* đoạn mã trên giữ nguyên theo trang gốc, trong đó `content_typle` là lỗi gõ; tên đúng là `content_type`.

**`application_properties`**

Khóa tùy chọn này khai báo các application property bổ sung cần thêm khi publish lại message. Nó có dạng

```erlang
{application_properties, [
  {<<"application-key-1">>, <<"value-1">>},
  {<<"application-key-2">>, <<"value-2">>}
]}
```

Khóa và giá trị nên là chuỗi binary như trong ví dụ trên.

**`add_timestamp_header`**

Khóa boolean này điều khiển việc có đặt thuộc tính `creation_time` trên message trước khi publish lại hay không:

```erlang
{add_timestamp_header, true}
```

Giá trị này là thời điểm (giây tính từ epoch) message được chuyển. Theo mặc định, thuộc tính không được đặt.

> *Ghi chú của người dịch:* ở đây trang gốc ghi đơn vị là giây, nhưng trang [shovel động](./06-07-shovel-dynamic.md#amqp10-reference) ghi cùng giá trị `creation_time` này là mili giây.

**`add_forward_headers`**

Khi là true, shovel sẽ thêm application property cho các khóa sau: `shovelled-by`, `shovel-type`, `shovel-name`, để cung cấp thêm metadata về việc chuyển.

```erlang
{add_forward_headers, true}
```

### Khóa đích của Shovel local (Local Shovel Destination Keys)

**Các khóa (thuộc tính) đích của Shovel local**

**`add_timestamp_header`**

Khóa boolean này điều khiển việc có thêm header tùy chỉnh `x-opt-shovelled-timestamp` vào message trước khi publish lại hay không:

```erlang
{add_timestamp_header, true}
```

Giá trị của header này là thời điểm (giây tính từ epoch) message được chuyển. Theo mặc định, header không được thêm.

**`add_forward_headers`**

Khi là true, shovel sẽ thêm một số header tùy chỉnh vào message: `x-opt-shovelled-by`, `x-opt-shovel-type`, `x-opt-shovel-name`, để cung cấp thêm metadata về việc chuyển.

```erlang
{add_forward_headers, true}
```

<a id="example-config"></a>
## Cấu hình ví dụ (Example Configuration)

Một cấu hình shovel tĩnh tương đối đầy đủ giữa các endpoint AMQP 0.9.1 có thể trông như sau:

```erlang
{rabbitmq_shovel,
  [ {shovels, [ {my_first_shovel,
                  [ {source,
                      [ {protocol, amqp091},
                        {uris, [ "amqp://fred:secret@host1.domain/my_vhost",
                                  "amqp://john:secret@host2.domain/my_vhost" ]},
                        {declarations, [ {'exchange.declare',
                                            [ {exchange, <<"my_fanout">>},
                                              {type, <<"fanout">>},
                                              durable
                                            ]},
                                          {'queue.declare',
                                            [{arguments,
                                                [{<<"x-message-ttl">>, long, 60000}]}]},
                                          {'queue.bind',
                                            [ {exchange, <<"my_fanout">>},
                                              {queue,    <<>>}
                                            ]}
                                          ]},
                        {queue, <<>>},
                        {prefetch_count, 10}
                      ]},
                    {destination,
                      [ {protocol, amqp091},
                        {uris, ["amqp://"]},
                        {declarations, [ {'exchange.declare',
                                            [ {exchange, <<"my_direct">>},
                                              {type, <<"direct">>},
                                              durable
                                            ]}
                                        ]},
                        {publish_properties, [ {delivery_mode, 2} ]},
                        {add_forward_headers, true},
                        {publish_fields, [ {exchange, <<"my_direct">>},
                                          {routing_key, <<"from_shovel">>}
                                          ]}
                          ]},
                    {ack_mode, on_confirm},
                    {reconnect_delay, 5}
                  ]}
              ]}
  ]}
```

Cấu hình trên định nghĩa một shovel duy nhất tên `'my_first_shovel'`.

`'my_first_shovel'` sẽ kết nối tới broker trên `host1` hoặc `host2` (làm nguồn), và kết nối trực tiếp tới broker cục bộ làm đích. Khi có lỗi, nó sẽ kết nối lại tới broker nguồn còn lại sau 5 giây.

Khi kết nối tới nguồn, nó sẽ khai báo một fanout exchange tên `"my_fanout"`, một queue ẩn danh có [TTL message theo queue](../03-queues/03-03-ttl.md#per-queue-message-ttl), rồi bind queue với exchange.

> *Ghi chú của người dịch:* trang gốc viết "a direct, fanout exchange", nhưng một exchange chỉ có một loại; cấu hình đặt `{type, <<"fanout">>}` và `durable`, nên có lẽ ý là "durable, fanout".

Khi kết nối tới đích (broker cục bộ), nó sẽ khai báo một direct exchange bền vững tên `"my_direct"`.

Shovel này sẽ publish lại những message được gửi tới queue ẩn danh ở nguồn sang exchange cục bộ với routing key cố định `"from_shovel"`. Các message sẽ là persistent, và chỉ được ack sau khi nhận publish confirm từ broker cục bộ.

Consumer của shovel sẽ không nhận thêm message nếu tại thời điểm đó có ít nhất mười message chưa được ack.

<a id="example-config-amqp10-amqp091"></a>
## Cấu hình ví dụ (nguồn 1.0, đích 0.9.1) (Example Configuration (1.0 Source - 0.9.1 Destination))

Một cấu hình shovel tương đối đầy đủ giữa nguồn AMQP 1.0 và đích AMQP 0.9.1 có thể trông như sau:

```erlang
{rabbitmq_shovel,
 [ {shovels, [ {my_first_shovel,
                [ {source,
                   [ {protocol, amqp10},
                     {uris, [ "amqp://fred:secret@host1.domain/my_vhost",
                            ]},
                     {source_address, <<"my-source">>},
                     {prefetch_count, 10}
                   ]},
                  {destination,
                     [ {protocol, amqp091},
                       {uris, ["amqp://"]},
                       {declarations, [ {'exchange.declare',
                                         [ {exchange, <<"my_direct">>},
                                           {type, <<"direct">>},
                                           durable
                                         ]}
                                      ]},
                       {publish_properties, [ {delivery_mode, 2} ]},
                       {add_forward_headers, true},
                       {publish_fields, [ {exchange, <<"my_direct">>},
                                          {routing_key, <<"from_shovel">>}
                                        ]}
                     ]},
                  {ack_mode, on_confirm},
                  {reconnect_delay, 5}
                ]}
             ]}
 ]}
```

<a id="example-config-amqp091-amqp10"></a>
## Cấu hình ví dụ (nguồn 0.9.1, đích 1.0) (Example Configuration (0.9.1 Source — 1.0 Destination))

Một cấu hình shovel phong phú hơn giữa nguồn AMQP 0.9.1 và đích AMQP 1.0 có thể trông như sau:

```erlang
{rabbitmq_shovel,
 [{shovels, [{my_first_shovel,
              {source,
               [{protocol, amqp091},
                {uris, ["amqp://fred:secret@host1.domain/my_vhost",
                        "amqp://john:secret@host2.domain/my_vhost"]},
                {declarations, [{'exchange.declare',
                                   [{exchange, <<"my_fanout">>},
                                    {type, <<"fanout">>},
                                    durable]},
                                {'queue.declare',
                                   [{arguments,
                                      [{<<"x-message-ttl">>, long, 60000}]}]},
                                {'queue.bind',
                                   [{exchange, <<"my_fanout">>},
                                    {queue,    <<>>}
                                    ]}
                               ]},
                {queue, <<>>},
                {prefetch_count, 10}
               ]},
              {destination,
               [{protocol, amqp10},
                %% Note: for plain text SASL authentication, use
                % {uris, ["amqp://user:pass@host:5672?sasl=plain"]},
                %% Note: this relies on default user credentials
                %%       which has remote access restrictions, see
                %%       ./access-control to learn more
                {uris, ["amqp://host:5672"]},
                {properties, [{user_id, <<"my-user">>}]},
                {application_properties, [{<<"my-prop">>, <<"my-prop-value">>}]},
                {add_forward_headers, true},
                {target_address, <<"destination-queue">>}
               ]},
              {ack_mode, on_confirm},
              {reconnect_delay, 5}
             }]}
 ]}
}
```

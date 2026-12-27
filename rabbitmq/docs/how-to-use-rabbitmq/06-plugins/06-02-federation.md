# Federation cho exchange và queue (Exchange and Queue Federation)

> Nguồn: <https://www.rabbitmq.com/docs/federation>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

Hướng dẫn này trình bày các chủ đề liên quan tới việc federate các cluster, gồm cả exchange và queue:

 * [Tổng quan về federation](#overview)
 * [Federation làm gì?](#what-does-it-do)
 * [Bắt đầu](#getting-started)
 * [Một ví dụ cơ bản](#tutorial)
 * [Connection của federation](#link-failures)
 * [Federate các cluster](#clustering)
 * [Hỗ trợ TLS](#tls-connections) cho federation
 * Giám sát [trạng thái link](#status) của federation
 * [Xử lý sự cố](#troubleshooting)

<a id="overview"></a>
## Tổng quan (Overview)

Mục tiêu chung của Federation plugin là nhân bản hoặc di chuyển message giữa các broker có bật plugin nhưng không thuộc cùng một cluster. Điều này hữu ích vì nhiều lý do.

### Ghép nối lỏng giữa các node hoặc cluster (Loose Coupling of Nodes or Clusters)

Federation plugin có thể truyền message giữa các broker (hoặc cluster) thuộc những miền quản trị khác nhau:

 * chúng có thể nằm ở các trung tâm dữ liệu khác nhau, thậm chí ở các châu lục khác nhau
 * chúng có thể có user, virtual host, quyền và mục đích khác nhau
 * chúng có thể chạy các phiên bản RabbitMQ và Erlang khác nhau
 * chúng có thể có kích thước khác nhau

### Phù hợp với mạng WAN (WAN friendliness)

Giao tiếp của federation plugin hoàn toàn bất đồng bộ, và giả định rằng connection giữa các cluster thỉnh thoảng sẽ lỗi. Vì vậy nó chịu được kết nối chập chờn tốt, và không tạo ra sự phụ thuộc giữa các cluster ở xa nhau (xét về tính sẵn sàng).

### Tính chọn lọc (Specificity)

Một broker có thể chứa cả thành phần được federate *và* thành phần chỉ dùng cục bộ, để phù hợp nhất với kiến trúc mong muốn của hệ thống.

### Mở rộng được khi số node kết nối tăng (Scalability with Growing Connected Node Count)

Federation không đòi hỏi O(n<sup>2</sup>) connection giữa *N* broker (dù đó là cách thiết lập dễ nhất).

<a id="what-does-it-do"></a>
## Federation làm gì? (What Does It Do?)

Federation plugin cho phép *federate* exchange và queue. Exchange hoặc queue được federate có thể nhận message từ một hoặc nhiều cluster ở xa, gọi là *upstream* (chính xác hơn: từ các exchange và queue nằm trong cluster ở xa).

Exchange được federate sẽ "phát lại" luồng message đã publish tới exchange tương ứng ở upstream, và publish chúng vào một queue hoặc stream cục bộ.

Queue được federate cho phép consumer cục bộ nhận message từ queue upstream khi bản thân queue ở xa không có consumer cục bộ nào đang hoạt động.

Link federation kết nối tới upstream phần lớn giống như cách một ứng dụng kết nối. Vì vậy chúng có thể kết nối tới một vhost cụ thể, dùng TLS, và dùng nhiều [cơ chế xác thực](../../how-to-manage-rabbitmq/03-authentication-and-authorization/03-18-authentication.md).

Thông thường, federation được dùng để nối các cluster ở xa nhau. Tuy nhiên, cũng có thể dùng nó để chuyển dữ liệu giữa các [virtual host](../../how-to-manage-rabbitmq/02-configuration/02-03-vhosts.md) trong cùng một cluster.

Tài liệu về federation được chia thành các hướng dẫn tập trung hơn:

 * [Federation cho exchange](./06-04-federated-exchanges.md): để nhân bản luồng message đi qua một exchange sang cluster ở xa
 * [Federation cho queue](./06-03-federated-queues.md): để tạo một "queue logic" trải trên N cluster, di chuyển message tới nơi có consumer (nếu tại chỗ không có consumer)
 * [Tham chiếu các thiết lập federation](./06-05-federation-reference.md)

<a id="how-is-it-configured"></a>
## Thiết lập federation thế nào? (How is Federation Set Up?)

Thiết lập federation gồm hai bước:

* Trước hết, phải định nghĩa một hoặc nhiều upstream. Chúng cho federation biết cách kết nối tới các node khác. Có thể làm việc này bằng [runtime parameter](../../how-to-manage-rabbitmq/04-policies-and-parameters/04-02-parameters.md) hoặc bằng [federation management plugin](https://github.com/rabbitmq/rabbitmq-federation-management), plugin này thêm tab quản lý federation vào [management UI](./06-01-management.md).
* Để bật federation, phải khai báo một hoặc nhiều [policy](../../how-to-manage-rabbitmq/04-policies-and-parameters/04-01-policies.md) khớp với exchange hoặc queue. Policy làm cho các đối tượng khớp (ví dụ exchange) được federate, và một link federation (connection tới node khác) sẽ được khởi động cho mỗi đối tượng khớp

<a id="getting-started"></a>
## Bắt đầu (Getting Started)

Federation plugin có sẵn trong bản phân phối RabbitMQ. Để bật nó, dùng [rabbitmq-plugins](../../how-to-manage-rabbitmq/01-cli/01-00-cli.md):

```bash
rabbitmq-plugins enable rabbitmq_federation
```

Nếu dùng [management UI](./06-01-management.md), nên bật cả `rabbitmq_federation_management`:

```bash
rabbitmq-plugins enable rabbitmq_federation_management
```

Khi dùng federation trong cluster, mọi node của cluster đều nên bật federation plugin.

Thông tin về các upstream của federation được lưu trong cơ sở dữ liệu của RabbitMQ, cùng với user, quyền, queue, v.v. Có ba cấp cấu hình trong federation:

* **Upstream**: mỗi [upstream](./06-05-federation-reference.md#upstreams) định nghĩa một endpoint kết nối ở xa.
* **Tập upstream (upstream set)**: mỗi [tập upstream](./06-05-federation-reference.md#upstream-sets) gom một nhóm upstream để dùng cho federation.
* **Policy**: mỗi [policy](../../how-to-manage-rabbitmq/04-policies-and-parameters/04-01-policies.md) chọn một tập exchange, queue hoặc cả hai, rồi áp dụng một upstream hoặc một tập upstream cho những đối tượng đó.

Trên thực tế, với trường hợp đơn giản, bạn gần như có thể bỏ qua sự tồn tại của tập upstream, vì có một tập upstream được định nghĩa ngầm tên là `all`, chứa mọi upstream.

Cả upstream và tập upstream đều được định nghĩa bằng [runtime parameter](../../how-to-manage-rabbitmq/04-policies-and-parameters/04-02-parameters.md). Giống như exchange và queue, mỗi virtual host có tập parameter và policy riêng. Để biết thông tin chung về parameter và policy, xem hướng dẫn về [parameter và policy](../../how-to-manage-rabbitmq/04-policies-and-parameters/04-02-parameters.md). Để biết đầy đủ chi tiết về các parameter mà federation dùng, xem [tham chiếu federation](./06-05-federation-reference.md).

Có thể đặt parameter và policy bằng ba cách:

 * Dùng [công cụ CLI](../../how-to-manage-rabbitmq/01-cli/01-00-cli.md)
 * Trong management UI nếu đã bật plugin mở rộng (`rabbitmq_federation_management`)
 * Dùng HTTP API

HTTP API có một hạn chế: nó không hỗ trợ quản lý tập upstream.

<a id="tutorial"></a>
## Một ví dụ cơ bản (A Basic Example)

Ở đây ta sẽ federate mọi exchange dựng sẵn, trừ default exchange, với một upstream duy nhất. Upstream được định nghĩa để đệm message khi mất kết nối, tối đa một giờ (3600000ms).

Để định nghĩa upstream, dùng một trong các ví dụ sau:

**rabbitmqctl với bash**

```bash
# target.hostname is just an example, replace it with a URI
# of the target node (usually a member of a remote node/cluster,
# or a URI that connects to a different virtual host within the same cluster)
rabbitmqctl set_parameter federation-upstream my-upstream \
    '{"uri":"amqp://target.hostname","expires":3600000}'
```

**rabbitmqadmin với bash**

```bash
# target.hostname is just an example, replace it with a URI
# of the target node (usually a member of a remote node/cluster,
# or a URI that connects to a different virtual host within the same cluster)
rabbitmqadmin federation declare_upstream --name my-upstream \
    --uri "amqp://target.hostname" \
    --ttl 3600000
```

**rabbitmqctl với PowerShell**

```PowerShell
# target.hostname is just an example, replace it with a URI
# of the target node (usually a member of a remote node/cluster,
# or a URI that connects to a different virtual host within the same cluster)
rabbitmqctl.bat set_parameter federation-upstream my-upstream `
    '"{""uri"":""amqp://target.hostname"",""expires"":3600000}"'
```

**rabbitmqadmin.exe với PowerShell**

```PowerShell
# target.hostname is just an example, replace it with a URI
# of the target node (usually a member of a remote node/cluster,
# or a URI that connects to a different virtual host within the same cluster)
rabbitmqadmin.exe federation declare_upstream --name my-upstream ^
    --uri "amqp://target.hostname" ^
    --ttl 3600000
```

**Management UI**

Vào `Admin` > `Federation Upstreams` > `Add a new upstream`. Nhập "my-upstream" cạnh Name, "amqp://target.hostname" cạnh URI, và 36000000 cạnh Expiry. Bấm Add upstream.

> *Ghi chú của người dịch:* trang gốc ghi 36000000 (10 giờ) ở bước này, nhưng phần mô tả và mọi đoạn mã đều dùng 3600000 (một giờ). Nhiều khả năng trang gốc gõ thừa một số 0.

**HTTP API**

```bash
PUT /api/parameters/federation-upstream/%2f/my-upstream
{"value":{"uri":"amqp://target.hostname","expires":3600000}}
```

Sau đó định nghĩa một policy khớp với các exchange dựng sẵn và dùng upstream này:

**rabbitmqctl với bash**

```bash
rabbitmqctl set_policy --apply-to exchanges federate-me "^amq\." \
    '{"federation-upstream-set":"all"}'
```

**rabbitmqadmin với bash**

```bash
rabbitmqadmin policies declare \
    --name "federate-me" \
    --pattern "^amq\." \
    --definition '{"federation-upstream-set":"all"}' \
    --apply-to "exchanges"
```

**rabbitmqctl với PowerShell**

```PowerShell
rabbitmqctl.bat set_policy --apply-to exchanges federate-me "^amq\." `
    '"{""federation-upstream-set"":""all""}"'
```

**rabbitmqadmin.exe với PowerShell**

```PowerShell
rabbitmqadmin.exe policies declare ^
    --name "federate-me" ^
    --pattern "^amq\." ^
    --definition "{""federation-upstream-set"":""all""}" ^
    --apply-to "exchanges"
```

**Management UI**

Vào `Admin` > `Policies` > `Add / update a policy`. Nhập "federate-me" cạnh "Name", "^amq\." cạnh "Pattern", chọn "Exchanges" trong danh sách "Apply to", rồi nhập "federation-upstream-set" = "all" ở dòng đầu tiên cạnh "Policy". Bấm "Add policy".

**HTTP API**

```ini
PUT /api/policies/%2f/federate-me
{"pattern":"^amq\.", "definition":{"federation-upstream-set":"all"}, "apply-to":"exchanges"}
```

Policy này khớp với những exchange có tên bắt đầu bằng "amq." (mọi exchange dựng sẵn, trừ default exchange) với độ ưu tiên thấp (ngầm định), và federate chúng bằng tập upstream "all" được tạo ngầm, trong đó có upstream ta vừa tạo.

Mọi [policy khớp](../../how-to-manage-rabbitmq/04-policies-and-parameters/04-01-policies.md) khác có độ ưu tiên lớn hơn 0 sẽ được ưu tiên hơn policy này. Nhớ rằng `federate-me` chỉ là cái tên dùng trong ví dụ, bạn có thể dùng bất kỳ chuỗi nào.

Lúc này các exchange dựng sẵn đã được federate, vì chúng khớp với policy. Có thể kiểm tra policy đã áp dụng cho các exchange chưa bằng cách xem danh sách exchange trong management, hoặc bằng:

```bash
rabbitmqctl list_exchanges name policy | grep federate-me
```

Và có thể kiểm tra link federation của từng exchange đã chạy chưa ở `Admin` > `Federation Status` > `Running Links`, hoặc bằng:

```bash
# This command will be available only if federation plugin is enabled
rabbitmqctl federation_status
```

Nói chung, sẽ có một link federation cho mỗi upstream áp dụng cho một exchange. Ví dụ, với ba exchange và mỗi exchange hai upstream, sẽ có sáu link.

Với cách dùng đơn giản, đây là tất cả những gì bạn cần. Có lẽ bạn sẽ muốn xem [tham chiếu AMQP URI](https://www.rabbitmq.com/docs/uri-spec).

[Tham chiếu federation](./06-05-federation-reference.md) có thêm chi tiết về các parameter của upstream và tập upstream.

<a id="link-failures"></a>
## Lỗi connection (link) của federation (Federation Connection (Link) Failures)

Connection giữa các node mà Federation dùng dựa trên connection AMQP 0-9-1. Người vận hành có thể coi link federation là một loại client đặc biệt.

Nếu link bị lỗi, ví dụ do gián đoạn mạng, nó sẽ cố kết nối lại. Khoảng thời gian giữa các lần kết nối lại là giá trị cấu hình được, đặt trong định nghĩa upstream. Xem [tham chiếu federation](./06-05-federation-reference.md) để biết chi tiết về cách thiết lập upstream và tập upstream.

Link thường cố khôi phục mãi mãi, nhưng có những tình huống nó bỏ cuộc:

 * Tần suất lỗi quá cao (tần suất tối đa chịu được tùy vào `reconnect-delay` của upstream, nhưng theo mặc định thường là vài giây một lỗi).
 * Link không còn tìm thấy queue hoặc exchange "nguồn" của nó.
 * Policy thay đổi theo cách khiến link coi mình không còn cần thiết.

Có thể chịu được tần suất lỗi link cao hơn bằng cách tăng `reconnect-delay` của upstream. Điều này chủ yếu liên quan tới những hệ thống RabbitMQ có số link hoạt động ở mức vừa hoặc lớn.

<a id="clustering"></a>
## Federate các cluster (Federating Clusters)

Có thể liên kết các cluster với nhau bằng federation giống như với các broker đơn lẻ. Tóm tắt cách clustering và federation tương tác:

 * Có thể định nghĩa policy và parameter trên bất kỳ node nào của cluster downstream; khi đã định nghĩa trên một node, chúng áp dụng trên mọi node.
 * Link federation cho exchange khởi động trên một node bất kỳ của cluster downstream. Chúng sẽ chuyển sang node khác nếu node đang chạy chúng bị crash hoặc dừng.
 * Link federation cho queue khởi động trên cùng node với queue downstream. Nếu queue downstream là [loại có nhân bản](../03-queues/03-01-quorum-queues.md), chúng khởi động trên cùng node với leader, và sẽ được tạo lại trên cùng node với leader mới sau mỗi lần bầu leader về sau.
 * Để kết nối tới cluster upstream, có thể chỉ định nhiều URI trong một upstream. Tiến trình link federation chọn ngẫu nhiên một trong các URI này mỗi lần cố kết nối.

<a id="tls-connections"></a>
## Bảo mật connection federation bằng TLS (Securing Federation Connections with TLS)

> **Quan trọng (important)**
>
> Từ Erlang 26, phần hiện thực TLS mặc định bật [xác minh phía bên kia (peer verification) cho client TLS](../../how-to-manage-rabbitmq/06-networking/06-02-ssl.md#peer-verification).
>
> Nếu không cấu hình cặp chứng chỉ và khóa TLS của client, các link Federation có TLS sẽ không kết nối được. Phải cấu hình cặp chứng chỉ (khóa công khai) và khóa riêng cho những link Federation có TLS cần dùng peer verification.
>
> Nếu không cần peer verification, có thể tắt nó.

Có thể bảo mật connection (link) federation bằng TLS. Vì Federation dùng RabbitMQ client bên dưới, cần cấu hình cả broker đích để [lắng nghe connection TLS](../../how-to-manage-rabbitmq/06-networking/06-02-ssl.md) lẫn Federation để dùng TLS.

Để cấu hình Federation dùng TLS, cần

 * Trong URI của upstream, dùng scheme `amqps` thay cho `amqp` và cổng `5671` thay cho `5672` (giả sử dùng cổng mặc định nhưng ghi rõ cổng)
 * Cũng trong URI đó, chỉ định chứng chỉ CA và cặp chứng chỉ/khóa của client, cùng các tham số khác (cụ thể là [bật hoặc tắt peer verification](../../how-to-manage-rabbitmq/06-networking/06-02-ssl.md#peer-verification), [độ sâu peer verification](../../how-to-manage-rabbitmq/06-networking/06-02-ssl.md#peer-verification-depth)) qua [tham số truy vấn của URI](https://www.rabbitmq.com/docs/uri-query-parameters)
 * Tùy chọn: cấu hình các thiết lập [liên quan tới TLS](../../how-to-manage-rabbitmq/06-networking/06-02-ssl.md) hoặc giá trị mặc định chung cho mọi link (và cả [Shovel](./06-06-shovel.md) nếu muốn) qua thiết lập của Erlang client

Trong ví dụ sau, URI của upstream được sửa để dùng TLS với cặp chứng chỉ (khóa công khai) và khóa riêng của client, nhưng tắt peer verification (cho đơn giản; khi dùng trong production nên bật nó):

**rabbitmqctl với bash**

```bash
# Note the TLS-related settings in the upstream URI field
rabbitmqctl set_parameter federation-upstream my-upstream \
    '{"uri":"amqps://target.hostname:5671?cacertfile=/path/to/ca_bundle.pem&certfile=/path/to/client_certificate.pem&keyfile=/path/to/client_key.pem&verify=verify_none","expires":3600000}'
```

**rabbitmqadmin với bash**

```bash
# Note the TLS-related settings in the upstream URI field
rabbitmqadmin federation declare_upstream --name my-upstream \
    --uri "amqps://target.hostname:5671?cacertfile=/path/to/ca_bundle.pem&certfile=/path/to/client_certificate.pem&keyfile=/path/to/client_key.pem&verify=verify_none" \
    --ttl 3600000
```

**rabbitmqctl với PowerShell**

```PowerShell
#
rabbitmqctl.bat set_parameter federation-upstream my-upstream `
    '"{""uri"":""amqps://target.hostname:5671?cacertfile=drive:\path\to\ca_bundle.pem&certfile=drive:\path\to\client_certificate.pem&keyfile=drive:\path\to\client_key.pem&verify=verify_none"",""expires"":3600000}"'
```

**rabbitmqadmin.exe với PowerShell**

```PowerShell
# Note the TLS-related settings in the upstream URI field
rabbitmqadmin.exe federation declare_upstream --name my-upstream ^
    --uri "amqps://target.hostname:5671?cacertfile=drive:\path\to\ca_bundle.pem&certfile=drive:\path\to\client_certificate.pem&keyfile=drive:\path\to\client_key.pem&verify=verify_none" ^
    --ttl 3600000
```

**Management UI**

Vào `Admin` > `Federation Upstreams` > `Add a new upstream`. Nhập "my-upstream" cạnh Name, dán `"amqps://target.hostname:5671?cacertfile=/path/to/ca_bundle.pem&certfile=/path/to/client_certificate.pem&keyfile=/path/to/client_key.pem&verify=verify_none"` vào URI, rồi nhập 36000000 cạnh Expiry.

Bấm Add upstream.

**HTTP API**

```bash
PUT /api/parameters/federation-upstream/%2f/my-upstream
{"value":{"uri":"amqps://target.hostname:5671?cacertfile=/path/to/ca_bundle.pem&certfile=/path/to/client_certificate.pem&keyfile=/path/to/client_key.pem&verify=verify_none","expires":3600000}}
```

Các ví dụ này dùng URI có thêm bốn [tham số truy vấn](https://www.rabbitmq.com/docs/uri-query-parameters):

 * `cacertfile`: file gói chứng chỉ CA, gồm một hoặc nhiều chứng chỉ CA đã dùng để ký cặp chứng chỉ và khóa riêng của client
 * `certfile`: chứng chỉ của client (khóa công khai)
 * `keyfile`: khóa riêng của client
 * `verify`: [điều khiển peer verification](../../how-to-manage-rabbitmq/06-networking/06-02-ssl.md#peer-verification) (trong ví dụ này là tắt)

Cũng như connection client "thông thường", nếu link federation có TLS cần thực hiện peer verification, node chạy link phải tin cậy CA của server, và ngược lại.

<a id="status"></a>
## Giám sát link federation (Federation Link Monitoring)

Mỗi tổ hợp giữa một exchange hoặc queue được federate và một upstream cần một link để chạy. Đây là tiến trình lấy message từ upstream và publish lại ở downstream. Có thể giám sát trạng thái của link federation bằng `rabbitmqctl` và management plugin.

### Dùng công cụ CLI (Using CLI Tools)

Có thể xem trạng thái link federation bằng [công cụ CLI của RabbitMQ](../../how-to-manage-rabbitmq/01-cli/01-00-cli.md).

Chạy:

```bash
# This command will be available only if federation plugin is enabled
rabbitmqctl federation_status
```

Lệnh này in ra danh sách link federation đang chạy trên node đích (không phải toàn cluster). Nó chứa các khóa sau:

| Tên tham số | Mô tả |
| --- | --- |
| `type` | `exchange` hoặc `queue`, tùy loại tài nguyên được federate mà link này liên quan tới |
| `name` | tên của exchange hoặc queue được federate |
| `vhost` | virtual host chứa exchange hoặc queue được federate |
| `upstream_name` | tên của upstream mà link này kết nối tới |
| `status` | trạng thái của link: `starting`, `{running, LocalConnectionName}` hoặc `{shutdown, Error}` |
| `connection` | tên connection của link này (lấy từ cấu hình) |
| `timestamp` | thời điểm cập nhật trạng thái gần nhất |

Đây là một ví dụ:

```bash
# This command will be available only if federation plugin is enabled
rabbitmqctl federation_status
# => [[{type,<<"exchange">>},
# =>   {name,<<"my-exchange">>},
# =>   {vhost,<<"/">>},
# =>   {connection,<<"upstream-server">>},
# =>   {upstream_name,<<"my-upstream-x">>},
# =>   {status,{running,<<"<rabbit@my-server.1.281.0>">>}},
# =>   {timestamp,{{2020,3,1},{12,3,28}}}]]
# => ...done.
```

### Dùng Management UI (Using the Management UI)

Bật [plugin](./06-00-plugins.md) `rabbitmq_federation_management`, plugin này thêm vào [management UI](./06-01-management.md) một trang mới hiển thị các link federation trong cluster. Trang này nằm ở `Admin` > `Federation Status`, hoặc dùng endpoint `GET /api/federation-links` của HTTP API.

<a id="troubleshooting"></a>
## Xử lý sự cố (Troubleshooting)

### Link federation không khởi động (Federation Links Do Not Start)

Link federation được khởi động khi

* Có một upstream (hoặc một tập upstream) đã cấu hình
* Có một policy khớp với exchange hoặc queue nào đó
* Federation kết nối được tới upstream đích

Vì vậy, để khoanh vùng vấn đề, nên làm các bước sau:

 * Xem các upstream của federation
 * Xem các [policy](../../how-to-manage-rabbitmq/04-policies-and-parameters/04-01-policies.md), chú ý tìm policy có [độ ưu tiên](../../how-to-manage-rabbitmq/04-policies-and-parameters/04-01-policies.md#priorities) xung đột
 * Xem [log của node](../../how-to-manage-rabbitmq/02-configuration/02-02-logging.md)

#### Xem các upstream của federation (Inspect Federation Upstreams)

**rabbitmq-diagnostics với bash**

```bash
rabbitmq-diagnostics list_parameters --formatter=pretty_table
```

**rabbitmqadmin với bash**

```bash
rabbitmqadmin federation list_all_upstreams
```

**rabbitmq-diagnostics với PowerShell**

```PowerShell
rabbitmq-diagnostics.bat list_parameters --formatter=pretty_table
```

**rabbitmqadmin.exe với PowerShell**

```PowerShell
rabbitmqadmin.exe federation list_all_upstreams
```

**Management UI**

Bảo đảm đã bật [plugin](./06-00-plugins.md) `rabbitmq_federation_management`.

Vào `Admin` > `Federation Upstreams`.

**HTTP API**

```ini
GET /api/parameters
```

#### Xem các policy (Inspect Policies)

Trong RabbitMQ, mỗi lúc chỉ áp dụng được một policy, và nếu có N policy cùng độ ưu tiên thì một policy ngẫu nhiên được chọn.

Nói cách khác, khi có các policy xung đột cùng khớp với exchange hoặc queue cần federate, không có gì bảo đảm policy bật federation sẽ là policy có hiệu lực.

Dùng các độ ưu tiên khác nhau một cách tường minh và tránh policy có `--apply-to all` sẽ giảm nguy cơ gặp vấn đề này.

> *Ghi chú của người dịch:* trang gốc viết "explicit different policies" (các policy khác nhau tường minh); theo ngữ cảnh, ở đây hiểu là các độ ưu tiên khác nhau.

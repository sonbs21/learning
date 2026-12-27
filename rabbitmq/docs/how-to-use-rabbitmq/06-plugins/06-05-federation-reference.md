# Tham chiếu federation (Federation Reference)

> Nguồn: <https://www.rabbitmq.com/docs/federation-reference>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="overview"></a>
## Tổng quan (Overview)

Hướng dẫn này là tài liệu tham chiếu cho mọi trường có thể đặt khi định nghĩa các parameter liên quan tới [federation](./06-02-federation.md).

Xem [các hướng dẫn khác về federation](./06-02-federation.md) để tìm hiểu khái niệm và cách bắt đầu.

<a id="configuration"></a>
## Tham chiếu cấu hình (Configuration Reference)

<a id="policies"></a>
### Policy (Policies)

Policy có thể áp dụng một tập upstream (gồm cả tập upstream được định nghĩa ngầm tên là "all") hoặc một upstream duy nhất cho một tập exchange và/hoặc queue.

Để áp dụng mọi upstream:

```bash
rabbitmqctl set_policy federate-me '^federated\.' '{"federation-upstream-set":"all"}'
```

Để áp dụng một tập upstream có tên:

```bash
rabbitmqctl set_parameter federation-upstream-set location-1 '[{"upstream": "up-1"}, {"upstream": "up-2"}]'

rabbitmqctl set_policy federate-me '^federated\.' '{"federation-upstream-set":"location-1"}'
```

Để áp dụng một upstream duy nhất:

```bash
rabbitmqctl set_policy federate-me '^federated\.' '{"federation-upstream":"up-1"}'
```

Lưu ý rằng không thể dùng cùng lúc hai khóa `federation-upstream` và `federation-upstream-set` trong một policy. Để biết chi tiết về policy, xem tài liệu về [policy](../../how-to-manage-rabbitmq/04-policies-and-parameters/04-01-policies.md).

<a id="upstreams"></a>
### Upstream (Upstreams)

Parameter `federation-upstream` quy định cách kết nối tới node hoặc cluster ở xa, cùng một số thuộc tính của link (connection). Upstream được định nghĩa bằng lệnh `rabbitmqctl set_parameter federation-upstream`, nhận tên upstream và một đối tượng JSON định nghĩa upstream:

```bash
rabbitmqctl set_parameter federation-upstream 'name' 'json-object'
```

Đối tượng định nghĩa upstream có thể chứa các khóa sau:

#### Áp dụng cho cả exchange và queue được federate (Applicable to Both Federated Exchanges and Queues)

| Tên tham số | Mô tả |
| --- | --- |
| `uri` | (Các) [AMQP URI](https://www.rabbitmq.com/docs/uri-spec) của upstream. Xem [tham chiếu tham số truy vấn](https://www.rabbitmq.com/docs/uri-query-parameters) để biết các phần mở rộng của client library bên dưới (gồm cả phần cho [TLS](../../how-to-manage-rabbitmq/06-networking/06-02-ssl.md)) mà federation dùng được.<br><br>URI không kèm thông tin đăng nhập sẽ kết nối bằng user mặc định (`guest`), vốn [chỉ được kết nối từ `localhost`](../../how-to-manage-rabbitmq/03-authentication-and-authorization/03-00-access-control.md#loopback-users).<br><br>Trong môi trường production, user mặc định [nên dùng tên và mật khẩu được sinh ra](../../how-to-manage-rabbitmq/09-operations/09-04-production-checklist.md#users), hoặc nên bị xóa hẳn và thay bằng user tạo thủ công.<br><br>Giá trị có thể là một chuỗi hoặc một danh sách chuỗi. Nếu có nhiều hơn một chuỗi, federation plugin chọn ngẫu nhiên **một** URI trong danh sách khi cố kết nối. Có thể dùng cách này để kết nối tới cluster upstream và bảo đảm link cuối cùng sẽ tìm được node khác nếu một node lỗi. Mọi URI được giả định là trỏ tới các node trong cùng một cluster. Để kết nối đồng thời tới nhiều endpoint ở các cluster riêng, hãy dùng nhiều upstream. |
| `prefetch-count` | [Số lần giao đang chờ ack tối đa](../05-channels-and-reliability/05-02-confirms.md) trên link tại bất kỳ thời điểm nào. Mặc định là `1000`. Tăng giá trị này có thể cải thiện thông lượng của link tới một mức nào đó, nhưng cũng khiến link tốn bộ nhớ hơn. |
| `reconnect-delay` | Thời gian (giây) chờ trước khi kết nối lại tới broker sau khi bị ngắt. Mặc định là 1. |
| `ack-mode` | Quy định cách link ack message.<br><br>Nếu là `on-confirm` (mặc định), message được ack với broker upstream sau khi đã được confirm ở downstream. Cách này xử lý được lỗi mạng và lỗi broker mà không mất message, và là lựa chọn chậm nhất.<br><br>Nếu là `on-publish`, message được ack với broker upstream sau khi đã được publish ở downstream. Cách này có thể mất message khi mạng hoặc broker lỗi.<br><br>Nếu là `no-ack`, không dùng ack. Đây là lựa chọn nhanh nhất, nhưng có thể mất message khi mạng hoặc broker lỗi. |
| `trust-user-id` | Quy định cách federation tương tác với tính năng [user-id được xác thực](../01-publishing-messages/01-09-validated-user-id.md). Nếu là `true`, federation chuyển tiếp mọi user-id đã xác thực từ upstream, dù bản thân nó không xác thực được. Nếu là `false` hoặc không đặt, nó xóa mọi user-id đã xác thực mà nó gặp. Chỉ nên đặt là `true` nếu bạn tin server upstream (và theo đó, mọi upstream của nó) không giả mạo user-id. |

#### Chỉ áp dụng cho exchange được federate (Applying to Federated Exchanges Only)

Các tham số upstream sau chỉ áp dụng cho [exchange được federate](./06-04-federated-exchanges.md).

| Tên tham số | Mô tả |
| --- | --- |
| `exchange` | Tên của exchange upstream. Mặc định dùng cùng tên với exchange được federate. |
| `max-hops` | Số link federation tối đa mà message publish tới exchange được federate có thể đi qua trước khi bị loại bỏ. Mặc định là 1. Lưu ý rằng ngay cả khi `max-hops` lớn hơn 1, message không bao giờ ghé cùng một node hai lần do đi vòng. Tuy nhiên, message vẫn có thể bị trùng nếu có thể đi từ nguồn tới đích bằng nhiều đường. |
| `queue-type` | Loại queue của [upstream queue nội bộ](./06-04-federated-exchanges.md#details) mà federation cho exchange dùng.<br><br>Mặc định là `classic` (loại queue có một replica). Đặt là `quorum` để dùng [loại queue có nhân bản](../03-queues/03-01-quorum-queues.md).<br><br>Theo mặc định, đổi loại queue sẽ xóa và tạo lại upstream queue. Điều này có thể khiến message bị mất hoặc không được định tuyến tới đâu trong lúc khai báo lại. Để tránh, đặt khóa `resource-cleanup-mode` là `never`. Khi đó phải tự xóa upstream queue cũ để nó được tạo lại với loại mới.<br><br>Có từ phiên bản: `3.13.1` |
| `resource-cleanup-mode` | Có xóa [upstream queue nội bộ](./06-04-federated-exchanges.md#details) khi link federation dừng hay không.<br><br>Mặc định, upstream queue nội bộ bị xóa ngay khi link federation dừng. Đặt là `never` để giữ upstream queue lại và tiếp tục gom message ngay cả khi thay đổi cấu hình federation. |
| `expires` | Thời gian hết hạn (mili giây), sau đó [upstream queue](./06-04-federated-exchanges.md#details) của exchange được federate có thể bị xóa nếu mất connection tới upstream. Mặc định là `'none'`, nghĩa là queue không có thời gian hết hạn.<br><br>Thiết lập này điều khiển upstream queue tồn tại bao lâu trước khi đủ điều kiện bị xóa nếu mất connection.<br><br>Giá trị này điều khiển [thiết lập TTL](../03-queues/03-03-ttl.md) của upstream queue. |
| `message-ttl` | Thời gian hết hạn của message trong [upstream queue](./06-04-federated-exchanges.md#details) của exchange được federate (xem `expires`), tính bằng mili giây. Mặc định là `'none'`, nghĩa là message không bao giờ hết hạn. Không áp dụng cho queue được federate.<br><br>Giá trị này điều khiển [thiết lập TTL](../03-queues/03-03-ttl.md) của message trong upstream queue. |

#### Chỉ áp dụng cho queue được federate (Applicable to Federated Queues Only)

| Tên tham số | Mô tả |
| --- | --- |
| `queue` | Tên của queue upstream. Mặc định dùng cùng tên với queue được federate. |
| `consumer-tag` | Consumer tag dùng khi tiêu thụ từ upstream. Tùy chọn. |

<a id="upstream-sets"></a>
## Tập upstream (Upstream Sets)

Mỗi `upstream-set` là một tập các upstream. Dùng một tập và tham chiếu tới nó trong định nghĩa policy federation có thể tiện hơn là liệt kê upstream lặp đi lặp lại.

```bash
# up-1 and up-2 are previously declared upstreams
rabbitmqctl set_parameter federation-upstream-set location-1 '[{"upstream": "up-1"}, {"upstream": "up-2"}]'
```

Các khóa được hỗ trợ của đối tượng JSON là

| Tên tham số | Mô tả |
| --- | --- |
| `upstream` | Tên của một upstream. Bắt buộc. |

Ngoài ra, có thể ghi đè bất kỳ thuộc tính nào của upstream trong tập upstream.

Có một tập upstream được định nghĩa ngầm là `all`, chứa mọi upstream được tạo trong virtual host đích.

<a id="cluster-name"></a>
## Tên cluster (cluster name)

Federation plugin dùng tên cluster được định nghĩa trong server để tự nhận diện với các node khác trong đồ thị federation. Giá trị mặc định được ghép từ tên node RabbitMQ và tên miền đầy đủ của node đầu tiên tạo thành cluster.

Có thể thay đổi bằng lệnh

`rabbitmqctl set_cluster_name`

hoặc qua management UI.

Cần chỉ định tường minh tên này nếu DNS của bạn không cấp tên riêng biệt cho các máy.

Đây là một ví dụ:

```bash
rabbitmqctl set_cluster_name "east1-production"
```

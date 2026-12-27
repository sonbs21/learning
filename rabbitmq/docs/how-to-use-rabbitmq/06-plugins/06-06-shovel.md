# Shovel plugin (Shovel Plugin)

> Nguồn: <https://www.rabbitmq.com/docs/shovel>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="overview"></a>
## Tổng quan (Overview)

Hướng dẫn này giới thiệu tổng quan về RabbitMQ Shovel, một plugin lõi của RabbitMQ chuyển message một chiều từ nguồn tới đích. Hai hướng dẫn khác trình bày hai loại shovel: [shovel động](./06-07-shovel-dynamic.md) và [shovel tĩnh](./06-08-shovel-static.md). Trang này tập trung giải thích khái niệm, cách shovel hoạt động và những gì nó làm được.

> **Mẹo (tip)**
>
> [Shovel động](./06-07-shovel-dynamic.md) là loại shovel hiện đại. Khi phân vân, hãy ưu tiên shovel động.

Đôi khi cần chuyển message một cách tin cậy và liên tục từ một nguồn (thường là queue) trong cluster này tới một đích (exchange, topic, v.v.) trong cluster khác.

[Plugin](./06-00-plugins.md) `rabbitmq_shovel` cho phép cấu hình một số shovel (worker chuyển dữ liệu) làm đúng việc đó, và chúng chạy như một phần của cluster RabbitMQ.

Nguồn và đích có thể nằm trong cùng một cluster (thường ở các vhost khác nhau) hoặc ở các cluster riêng biệt. Shovel hỗ trợ nguồn và đích dùng AMQP 0.9.1 và AMQP 1.0. Nguồn và đích không bắt buộc dùng cùng giao thức, nên có thể chuyển message từ một broker AMQP 1.0 sang RabbitMQ hoặc ngược lại.

Shovel hoạt động như một ứng dụng client được viết tốt: nó kết nối tới nguồn và đích, tiêu thụ rồi publish lại message, và dùng [ack](../05-channels-and-reliability/05-02-confirms.md) ở cả hai đầu để đối phó với lỗi.

Bên dưới, Shovel dùng client [Erlang AMQP 0-9-1](https://www.rabbitmq.com/client-libraries/erlang-client-user-guide) và [Erlang AMQP 1.0](https://github.com/rabbitmq/rabbitmq-server/tree/main/deps/rabbitmq_amqp_client).

RabbitMQ 4.2 đưa vào một loại giao thức mới là shovel `local`. Shovel local không dùng giao thức có sẵn nào để kết nối tới nguồn hoặc đích, mà dùng API nội bộ để tiêu thụ và/hoặc publish trực tiếp với các queue trong cluster cục bộ. Chỉ dùng được chúng trên chính cluster nơi khai báo shovel. Shovel local có chung phần lớn tính năng và cấu hình với shovel AMQP 0-9-1.

<a id="benefits"></a>
## Vì sao dùng Shovel (Why Use Shovel)

Shovel là một công cụ tối giản nhưng linh hoạt trong bộ công cụ nhắn tin phân tán, đáp ứng được nhiều trường hợp sử dụng. Dưới đây là một số tính năng chính và mục tiêu thiết kế của nó.

### Ghép nối lỏng (Loose Coupling)

Shovel có thể chuyển message giữa các broker (hoặc cluster) thuộc những miền địa lý hoặc miền quản trị khác nhau. Các broker đó

 * có thể có mục đích khác nhau, chỉ liên quan lỏng lẻo
 * có thể chạy các phiên bản RabbitMQ khác nhau
 * có thể dùng sản phẩm hoặc giao thức nhắn tin khác nhau
 * có thể có user và virtual host khác nhau

### Phù hợp với mạng WAN (WAN-friendly)

Bên dưới, Shovel plugin dùng [connection client](../07-protocols/07-02-connections.md). Nó dùng [ack và publisher confirm](../05-channels-and-reliability/05-02-confirms.md) để bảo đảm an toàn dữ liệu khi connection hoặc node bị lỗi.

### Chuyển message giữa các giao thức và sản phẩm (Cross-protocol and Product Message Transfers)

Các phiên bản Shovel hiện đại hỗ trợ nhiều giao thức: AMQP 0.9.1 và AMQP 1.0.

Nghĩa là có thể dùng shovel để chuyển, chẳng hạn, từ nguồn là broker AMQP 1.0 sang đích là RabbitMQ và ngược lại. Trong tương lai có thể hỗ trợ thêm giao thức khác.

### Linh hoạt (Flexibility)

Khi shovel kết nối (tới nguồn hoặc đích), có thể cấu hình để nó khai báo trước một topology mà nó cần.

Không bắt buộc chạy shovel trên cùng broker (hoặc cluster) với nguồn hay đích của nó, dù đó là cách làm điển hình nhất; shovel có thể chạy trên một node hoặc cluster hoàn toàn riêng.

Hướng dẫn [Nhắn tin phân tán](../05-channels-and-reliability/05-03-distributed.md) có phần so sánh với [clustering](../../how-to-manage-rabbitmq/07-clustering/07-01-clustering.md) và [federation](./06-02-federation.md).

<a id="what-it-does"></a>
## Shovel làm gì? (What Does a Shovel Do?)

Về bản chất, shovel là một máy bơm message tối giản. Mỗi shovel:

 * [Kết nối](../07-protocols/07-02-connections.md) tới cluster nguồn và cluster đích
 * [Tiêu thụ](../02-consuming-messages/02-00-consumers.md) message từ một queue
 * [Publish lại](../01-publishing-messages/01-00-publishers.md) tới đích
 * Dùng [các tính năng an toàn dữ liệu](../05-channels-and-reliability/05-02-confirms.md) ở cả hai đầu và xử lý lỗi

Cấu hình shovel cho phép tùy chỉnh từng quá trình này.

### Kết nối (Connection)

Sau khi kết nối tới broker nguồn hoặc đích, có thể thực hiện một loạt thao tác khai báo topology đã cấu hình. Ví dụ, trên endpoint AMQP 0-9-1 có thể khai báo queue, exchange và binding.

Shovel sẽ cố kết nối lại nếu xảy ra lỗi, và [có thể chỉ định nhiều broker](#clustering) cho nguồn và đích để khi kết nối lại có thể chọn (ngẫu nhiên) broker khác. Có thể chỉ định độ trễ kết nối lại để tránh làm ngập mạng bằng các lần thử kết nối, hoặc để không kết nối lại khi gặp lỗi.

Mọi thao tác khai báo topology đã cấu hình cho nguồn hoặc đích đó được thực hiện lại khi kết nối lại.

### Tiêu thụ (Consumption)

Consumer của Shovel sẽ [ack](../05-channels-and-reliability/05-02-confirms.md) message một cách tự động ngay khi nhận, sau khi publish (lại), hoặc sau khi server đích [xác nhận việc publish](../05-channels-and-reliability/05-02-confirms.md).

Message bị đích từ chối sẽ được đưa lại vào queue với shovel AMQP 0-9-1 và shovel local. Với AMQP 1.0, message bị đích từ chối sẽ bị loại bỏ.

### Publish lại (Re-publishing)

Phần lớn thuộc tính của việc publish và của message do người vận hành điều khiển.

## Shovel khác gì federation cho queue? (How are Shovels Different from Queue Federation?)

[Federation cho queue](./06-03-federated-queues.md) chuyển message từ queue nguồn trong cluster upstream sang queue đích trong cluster cục bộ (downstream). Điều này quả thật rất giống việc shovel làm, nhưng có một số khác biệt chính:

| Đặc điểm | Shovel | Federation cho queue |
|---|---|---|
| Di chuyển message | Chuyển message vô điều kiện | Chỉ chuyển message nếu upstream không có consumer cục bộ |
| Chiều | Luôn một chiều | Có thể hai chiều, hoặc N chiều với nhiều cluster |

<a id="getting-started"></a>
## Bắt đầu (Getting started)

Shovel plugin có sẵn trong bản phân phối RabbitMQ. Để bật nó, dùng [rabbitmq-plugins](../../how-to-manage-rabbitmq/01-cli/01-00-cli.md):

```bash
rabbitmq-plugins enable rabbitmq_shovel
```

Người dùng [Management UI](./06-01-management.md) có thể cũng muốn bật plugin `rabbitmq_shovel_management` để [theo dõi trạng thái shovel](#status).

Có hai cách riêng biệt để định nghĩa shovel: [shovel động](./06-07-shovel-dynamic.md) được định nghĩa bằng [runtime parameter](../../how-to-manage-rabbitmq/04-policies-and-parameters/04-02-parameters.md), còn [shovel tĩnh](./06-08-shovel-static.md) được định nghĩa trong [file `advanced.config`](../../how-to-manage-rabbitmq/02-configuration/02-00-configure.md).

Ưu và nhược điểm của từng cách được trình bày dưới đây. Đa số người dùng nên cân nhắc shovel động trước, vì chúng dễ cấu hình lại và dễ quản lý.

| [Shovel tĩnh](./06-08-shovel-static.md) | [Shovel động](./06-07-shovel-dynamic.md) |
| --- | --- |
| Định nghĩa trong [file cấu hình nâng cao](../../how-to-manage-rabbitmq/02-configuration/02-00-configure.md) của broker. | Định nghĩa bằng [runtime parameter](../../how-to-manage-rabbitmq/04-policies-and-parameters/04-02-parameters.md). |
| Tạo và xóa cần khởi động lại node. | Tạo và xóa không cần khởi động lại node. Có thể tạo và xóa bất cứ lúc nào. |
| Ít áp đặt hơn, kém thuận tiện cho tự động hóa hơn: có thể tự khai báo bất kỳ queue, exchange hay binding nào lúc khởi động. | Áp đặt hơn, thuận tiện cho tự động hóa hơn: queue, exchange và binding mà shovel dùng sẽ được khai báo tự động. |

Lưu ý rằng khi dùng AMQP 1.0, có thể vẫn cần tạo các "node" bên ngoài shovel, vì giao thức này không có phần tạo topology.

## Endpoint kết nối của Shovel (Shovel Connection Endpoints)

Shovel dùng URI để kết nối tới cả nguồn và đích.

Với AMQP 0-9-1, định dạng URI theo [đặc tả URI của RabbitMQ](https://www.rabbitmq.com/docs/uri-spec).

Với AMQP 1.0, định dạng hơi khác, cụ thể là phần chỉ định virtual host cần kết nối (giả sử broker AMQP 1.0 đích là RabbitMQ, nên có khái niệm này).

Xem [tham chiếu shovel động dùng AMQP 1.0](./06-07-shovel-dynamic.md#amqp10-reference) để biết thêm.

<a id="authn-authz-for-shovels"></a>
## Xác thực và phân quyền cho Shovel (Authentication and authorisation for Shovels)

Bên dưới, plugin dùng client [Erlang AMQP 0-9-1](https://www.rabbitmq.com/client-libraries/erlang-client-user-guide) và [Erlang AMQP 1.0](https://github.com/rabbitmq/rabbitmq-server/tree/main/deps/rabbitmq_amqp_client) để mở connection tới nguồn và/hoặc đích. Giống như mọi [connection của client library](../07-protocols/07-02-connections.md) khác, connection của Shovel phải [xác thực thành công](../../how-to-manage-rabbitmq/03-authentication-and-authorization/03-00-access-control.md) và được [phân quyền truy cập](../../how-to-manage-rabbitmq/03-authentication-and-authorization/03-00-access-control.md) virtual host cùng các tài nguyên mà nó muốn dùng. Điều này đúng với cả nguồn và đích.

Lỗi xác thực và phân quyền của connection shovel sẽ được node chạy shovel [ghi log](../../how-to-manage-rabbitmq/02-configuration/02-02-logging.md).

Shovel local cũng phải qua các bước kiểm tra xác thực đó.

<a id="clustering"></a>
## Xử lý lỗi Shovel trong cluster (Shovel Failure Handling in Clusters)

Thông thường, ta muốn shovel chịu được lỗi của bất kỳ node nào trong cluster nguồn, cluster đích, hoặc cluster chạy shovel.

Có thể cung cấp cho shovel một danh sách endpoint nguồn và một danh sách endpoint đích. Khi đó shovel sẽ kết nối tới endpoint đầu tiên liên hệ được.

Shovel động được tự động định nghĩa trên mọi node của cluster chạy nó có bật shovel plugin. Mỗi shovel chỉ khởi động trên một node được chọn tùy ý, nhưng sẽ được khởi động lại trên node khác nếu node đó lỗi.

Shovel tĩnh nên được định nghĩa trong file cấu hình của mọi node thuộc cluster chạy nó có bật shovel plugin. Mỗi shovel cũng chỉ khởi động trên một node, và được khởi động lại trên node khác của cluster khi phát hiện node lỗi.

<a id="tls"></a>
## Bảo mật connection Shovel bằng TLS (Securing Shovel Connections with TLS)

> **Quan trọng (important)**
>
> Từ Erlang 26, phần hiện thực TLS mặc định bật [xác minh phía bên kia (peer verification) cho client TLS](../../how-to-manage-rabbitmq/06-networking/06-02-ssl.md#peer-verification).
>
> Nếu không cấu hình cặp chứng chỉ và khóa TLS của client, các Shovel có TLS sẽ không kết nối được. Phải cấu hình cặp chứng chỉ (khóa công khai) và khóa riêng cho những Shovel có TLS cần dùng peer verification.
>
> Nếu không cần peer verification, có thể tắt nó.

Để cấu hình Shovel dùng TLS, cần

 * Trong URI của nguồn và đích, dùng scheme `amqps` thay cho `amqp` và cổng `5671` thay cho `5672` (giả sử dùng cổng mặc định nhưng ghi rõ cổng)
 * Cũng trong các URI đó, chỉ định chứng chỉ CA và cặp chứng chỉ/khóa của client, cùng các tham số khác (cụ thể là [bật hoặc tắt peer verification](../../how-to-manage-rabbitmq/06-networking/06-02-ssl.md#peer-verification), [độ sâu peer verification](../../how-to-manage-rabbitmq/06-networking/06-02-ssl.md#peer-verification-depth)) qua [tham số truy vấn của URI](https://www.rabbitmq.com/docs/uri-query-parameters)
 * Tùy chọn: cấu hình các thiết lập [liên quan tới TLS](../../how-to-manage-rabbitmq/06-networking/06-02-ssl.md) hoặc giá trị mặc định chung cho mọi shovel (và cả [link Federation](./06-02-federation.md) nếu muốn) qua thiết lập của Erlang client

Trong ví dụ sau, URI nguồn không dùng TLS (nó kết nối tới `localhost`, nên đây có thể là quyết định hợp lý), còn URI đích được sửa để dùng TLS với cặp chứng chỉ (khóa công khai) và khóa riêng của client, nhưng tắt peer verification (cho đơn giản; khi dùng trong production nên bật nó):

```bash
# Note: this user's access is limited to localhost.
#
# In the following example, the source URI connects to `localhost` and does not use TLS
# while the destination URI is modified to use TLS with peer verification disabled
# for simplicity
curl -v -u guest:guest -X PUT http://localhost:15672/api/parameters/shovel/%2f/my-shovel \
                       -H "content-type: application/json" \
                       -d @- <<EOF
{
  "value": {
    "src-protocol": "amqp091",
    "src-uri": "amqp://localhost",
    "src-queue": "source-queue",
    "dest-protocol": "amqp091",
    "dest-uri": "amqps://target.hostname:5671?cacertfile=/path/to/ca_bundle.pem&certfile=/path/to/client_certificate.pem&keyfile=/path/to/client_key.pem&verify=verify_none",
    "dest-queue": "destination-queue"
  }
}
EOF
```

Ví dụ này dùng URI có thêm bốn [tham số truy vấn](https://www.rabbitmq.com/docs/uri-query-parameters):

 * `cacertfile`: file gói chứng chỉ CA, gồm một hoặc nhiều chứng chỉ CA đã dùng để ký cặp chứng chỉ và khóa riêng của client
 * `certfile`: chứng chỉ của client (khóa công khai)
 * `keyfile`: khóa riêng của client
 * `verify`: [điều khiển peer verification](../../how-to-manage-rabbitmq/06-networking/06-02-ssl.md#peer-verification) (trong ví dụ này là tắt)

Cũng như connection client "thông thường", nếu shovel có TLS cần thực hiện peer verification, node chạy shovel phải tin cậy CA của server, và ngược lại.

Shovel local không dùng connection nào, nên không dùng TLS.

<a id="status"></a>
## Giám sát Shovel (Monitoring Shovels)

Có hai cách xem trạng thái của shovel.

<a id="status-management"></a>
### Dùng Management UI (Using Management UI)

Trạng thái shovel có thể hiển thị trên giao diện của [Management plugin](./06-01-management.md), trong phần quản trị. Điều này đòi hỏi plugin `rabbitmq_shovel_management` được [bật](./06-00-plugins.md) trên node dùng để truy cập management UI.

<a id="status-cli"></a>
### Dùng công cụ CLI (Using CLI Tools)

Có thể lấy trạng thái shovel bằng cách truy vấn trực tiếp ứng dụng Shovel plugin với [`rabbitmqctl`](../../how-to-manage-rabbitmq/01-cli/01-00-cli.md):

```bash
# use the -n switch to target a remote node
rabbitmqctl shovel_status
```

Kết quả trả về là danh sách trạng thái, mỗi Shovel đang chạy một mục.

Mỗi phần tử của danh sách là một map có các thuộc tính:

 * Tên
 * Loại
 * Trạng thái
 * Thời điểm đổi trạng thái gần nhất

| Thuộc tính | Mô tả |
| --- | --- |
| Name | Tên của shovel |
| Type | `static` với shovel tĩnh, `dynamic` với shovel động |
| Status | Trạng thái hiện tại của shovel |
| Timestamp | Thời điểm shovel vào trạng thái này gần nhất (ví dụ kết nối thành công, mất kết nối, gặp ngoại lệ) |

Timestamp trả về thời gian theo lịch địa phương có dạng `{{YYYY, MM, DD}, {HH, MM, SS}}`.

Các trạng thái chính của shovel là

| Trạng thái | Mô tả |
| --- | --- |
| starting | Shovel đang khởi động hoặc đang cố kết nối tới các endpoint đã cấu hình |
| running | Shovel đã kết nối thành công và đang chạy (tiêu thụ từ nguồn và publish lại tới đích). Trạng thái này kèm một số thông tin cơ bản về endpoint và giao thức. |
| terminated | Shovel đã dừng hoặc gặp ngoại lệ. Sẽ có kèm lý do. |

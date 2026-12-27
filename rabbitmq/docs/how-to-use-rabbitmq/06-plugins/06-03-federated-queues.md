# Queue được federate (Federated Queues)

> Nguồn: <https://www.rabbitmq.com/docs/federated-queues>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="overview"></a>
## Tổng quan (Overview)

Hướng dẫn này trình bày queue được federate, một phần chức năng của [Federation plugin](./06-02-federation.md).

Các chủ đề gồm:

* Tổng quan về federation cho queue
* Các [trường hợp sử dụng](#use-cases) phổ biến
* [Cách dùng và cấu hình](#usage)
* [Hạn chế](#limitations) và [cạm bẫy](#pitfalls) của federation cho queue
* [Chi tiết hiện thực](#details)

Có [tham chiếu Federation plugin](./06-05-federation-reference.md) riêng.

Ngoài [exchange được federate](./06-04-federated-exchanges.md), RabbitMQ còn hỗ trợ queue được federate. Tính năng này giúp cân bằng tải của một queue logic duy nhất giữa các node hoặc cluster. Nó làm vậy bằng cách chuyển message tới các thành viên federation khác (node hoặc cluster) khi queue cục bộ không có consumer.

Trong khi exchange được federate nhân bản luồng message từ upstream sang một hoặc nhiều downstream, queue được federate chuyển dữ liệu tới nơi có consumer, và luôn ưu tiên consumer cục bộ hơn consumer ở xa. Các queue được federate được coi là ngang hàng; giữa chúng không có quan hệ "leader/follower" như với exchange được federate.

Queue được federate liên kết với các queue ngang hàng khác (gọi là queue *upstream*). Nó lấy message từ các queue upstream để đáp ứng nhu cầu message của consumer cục bộ. Không cần cấu hình lại queue upstream. Chúng được giả định nằm trên một node riêng hoặc một cluster riêng.

Định nghĩa upstream là một URI với một số tham số truy vấn được công nhận, điều khiển các tham số kết nối của link. Có thể quản lý upstream bằng [công cụ CLI](../../how-to-manage-rabbitmq/01-cli/01-00-cli.md) hoặc HTTP API với [một plugin bổ sung](https://github.com/rabbitmq/rabbitmq-federation-management).

Sơ đồ sau minh họa vài queue được federate và không được federate trong hai node RabbitMQ nối với nhau bằng federation cho queue:

![Tổng quan về queue được federate](https://raw.githubusercontent.com/rabbitmq/rabbitmq-website/main/docs/federated-queues/federated_queues00.png)

Khi dùng federation cho queue, thường chỉ một phần queue trong cluster được federate. Một số queue có thể vốn chỉ dùng cục bộ cho "địa điểm" (cluster) đó.

<a id="use-cases"></a>
## Trường hợp sử dụng (Use Cases)

Cách dùng điển hình là có cùng một queue "logic" phân bố trên nhiều broker. Mỗi broker khai báo một queue được federate, với mọi queue được federate khác làm upstream. Các link tạo thành một đồ thị đầy đủ hai chiều giữa các thành viên federation (node hoặc cluster).

Một queue logic phân tán như vậy có thể có sức chứa cao hơn hẳn một queue đơn. Nó hoạt động tốt nhất khi có tính cục bộ nhất định, tức càng nhiều message được tiêu thụ từ chính queue mà chúng được publish vào càng tốt, và cơ chế federation chỉ cần di chuyển message để cân bằng tải.

Có thể dùng federation để nối các broker chạy những phiên bản RabbitMQ khác nhau.

Federation cho queue còn là thành phần quan trọng của [triển khai Blue-Green](https://www.rabbitmq.com/docs/blue-green-upgrade), chẳng hạn khi [chuyển từ RabbitMQ 3.x sang 4.x](https://www.rabbitmq.com/blog/2025/07/29/latest-benefits-of-rmq-and-migrating-to-qq-along-the-way).

## Federation cho queue khác gì Shovel? (How is Queue Federation Different from Shovels?)

Federation cho queue chuyển message từ queue nguồn trong cluster upstream sang queue đích trong cluster cục bộ (downstream). Điều này quả thật rất giống việc [shovel](./06-06-shovel.md) làm, nhưng có một số khác biệt chính:

| Đặc điểm | Shovel | Federation cho queue |
|---|---|---|
| Di chuyển message | Chuyển message vô điều kiện | Chỉ chuyển message nếu upstream không có consumer cục bộ |
| Chiều | Thường một chiều | Có thể hai chiều, hoặc N chiều với nhiều cluster |

<a id="limitations"></a>
## Hạn chế (Limitations)

Queue được federate có một số hạn chế hoặc khác biệt so với queue không được federate cũng như so với exchange được federate.

Federation cho queue không truyền [binding](https://www.rabbitmq.com/tutorials/amqp-concepts) từ downstream lên upstream.

Ứng dụng dùng `basic.get` (tiêu thụ kiểu polling, một cách làm rất không được khuyến khích) không thể lấy message qua federation nếu queue cục bộ (trên node mà client kết nối tới) không có message. Vì `basic.get` là method đồng bộ, node phục vụ yêu cầu sẽ phải chặn lại trong lúc liên hệ mọi node khác để lấy thêm message. Điều này không hợp với thiết kế và trường hợp sử dụng của federation, vốn hướng tới tính sẵn sàng và khả năng chịu phân vùng.

<a id="usage"></a>
## Cách dùng và cấu hình (Usage and Configuration)

Ứng dụng khai báo queue được federate giống như mọi queue khác. Để RabbitMQ biết một queue cần được federate, và cần tiêu thụ message từ những node nào khác, phải cấu hình các node *downstream* (bên tiêu thụ).

![Policy cho queue được federate](https://raw.githubusercontent.com/rabbitmq/rabbitmq-website/main/docs/federated-queues/federated_queues01.png)

Cấu hình federation dùng [runtime parameter và policy](../../how-to-manage-rabbitmq/04-policies-and-parameters/04-02-parameters.md), nên có thể cấu hình và cấu hình lại ngay trong lúc chạy khi topology của hệ thống thay đổi. Có hai phần cấu hình chính:

* Upstream: các endpoint ở xa trong hệ thống được federate
* Policy federation: điều khiển queue nào được federate và chúng kết nối tới upstream (thành viên) nào

Cả hai đều được cấu hình trên node hoặc cluster downstream.

Để thêm upstream, dùng lệnh `rabbitmqctl set_parameter`. Nó nhận ba tham số:

  * Loại parameter, `federation-upstream`
  * Tên upstream mà policy federation sẽ tham chiếu
  * Tài liệu JSON định nghĩa upstream, với ít nhất một khóa bắt buộc là `uri`

Ví dụ sau cấu hình một upstream tên "origin", có thể liên hệ ở `remote-host.local:5672`:

**rabbitmqctl với bash**

```bash
# Adds a federation upstream named "origin"
rabbitmqctl set_parameter federation-upstream origin '{"uri":"amqp://remote-host.local:5672"}'
```

**rabbitmqadmin với bash**

```bash
# Adds a federation upstream named "origin"
rabbitmqadmin federation declare_upstream_for_queues --name origin \
    --uri "amqp://remote-host.local:5672"
```

**rabbitmqctl với PowerShell**

```PowerShell
# Adds a federation upstream named "origin"
rabbitmqctl.bat set_parameter federation-upstream origin '"{""uri"":""amqp://remote-host.local:5672""}"'
```

**rabbitmqadmin.exe với PowerShell**

```PowerShell
# Adds a federation upstream named "origin"
rabbitmqadmin.exe federation declare_upstream_for_queues --name origin ^
    --uri "amqp://remote-host.local:5672"
```

Khi đã chỉ định upstream, có thể thêm policy điều khiển federation. Thêm nó giống như mọi [policy](../../how-to-manage-rabbitmq/04-policies-and-parameters/04-01-policies.md) khác, bằng `rabbitmqctl set_policy`:

**rabbitmqctl với bash**

```bash
# Adds a policy named "queue-federation"
rabbitmqctl set_policy queue-federation "^federated\." \
    '{"federation-upstream-set":"all"}' \
    --priority 10 \
    --apply-to queues
```

**rabbitmqadmin với bash**

```bash
# Adds a policy named "queue-federation"
rabbitmqadmin policies declare \
    --name "queue-federation" \
    --pattern "^federated\." \
    --definition '{"federation-upstream-set":"all"}' \
    --priority 10 \
    --apply-to "queues"
```

**rabbitmqctl với PowerShell**

```PowerShell
# Adds a policy named "queue-federation"
rabbitmqctl.bat set_policy queue-federation '^federated\.' `
    '"{""federation-upstream-set"":""all""}"' `
    --priority 10 `
    --apply-to queues
```

**rabbitmqadmin.exe với PowerShell**

```PowerShell
# Adds a policy named "queue-federation"
rabbitmqadmin.exe policies declare ^
    --name "queue-federation" ^
    --pattern "^federated\." ^
    --definition "{""federation-upstream-set"":""all""}" ^
    --priority 10 ^
    --apply-to "queues"
```

Trong ví dụ trên, policy khớp với những queue có tên bắt đầu bằng tiền tố `federated.` trong virtual host mặc định. Các queue đó sẽ thiết lập link federation cho mọi upstream đã khai báo. Tên của policy là `queue-federation`. Như với mọi policy, nếu nhiều policy khớp với một queue, policy có độ ưu tiên cao nhất được dùng. Các định nghĩa policy không được gộp lại, ngay cả khi độ ưu tiên bằng nhau.

Khi đã cấu hình, một link federation (connection) sẽ được mở cho mỗi cặp queue khớp và upstream. "Queue khớp" ở đây nghĩa là queue khớp với [mẫu của policy federation](../../how-to-manage-rabbitmq/04-policies-and-parameters/04-01-policies.md). Nếu không queue nào khớp, sẽ không có link nào được khởi động.

Để tắt federation cho các queue khớp, xóa policy theo tên của nó:

```bash
rabbitmqctl clear_policy queue-federation
```

<a id="loops"></a>
## Topology phức tạp và xử lý vòng lặp (Complex Topologies and Loop Handling)

Queue được federate có thể là "upstream" của một queue được federate khác. Thậm chí có thể tạo "vòng lặp", ví dụ queue A khai báo queue B là upstream của nó, và queue B khai báo queue A là upstream của nó. Các cách sắp đặt nhiều kết nối phức tạp hơn cũng được phép. Tuy nhiên, topology phức tạp như vậy sẽ ngày càng khó suy luận và khó xử lý sự cố.

Khác với exchange được federate, federation cho queue không nhân bản dữ liệu và không xử lý vòng lặp một cách tường minh. Không có giới hạn về số lần message có thể được chuyển tiếp giữa các queue được federate.

Trong một tập queue federate lẫn nhau, message sẽ di chuyển tới nơi còn dư năng lực tiêu thụ, nên nếu năng lực dư đó cứ dịch chuyển thì message cũng dịch chuyển theo. Vì message chỉ được chuyển tới node ở xa khi không có consumer cục bộ, hiếm khi một message đi qua mọi node rồi "quay vòng" lại.

<a id="details"></a>
## Hiện thực (Implementation)

Queue được federate kết nối tới mọi queue upstream của nó bằng AMQP 0-9-1 (có thể [bảo mật bằng TLS](../../how-to-manage-rabbitmq/06-networking/06-02-ssl.md)).

Queue được federate chỉ lấy message khi nó đã hết message cục bộ, có consumer cần message, và queue upstream có message "dư" không được tiêu thụ. Mục đích là bảo đảm message chỉ được chuyển giữa các queue được federate khi cần. Điều này được hiện thực bằng [độ ưu tiên của consumer](../02-consuming-messages/02-03-consumer-priority.md).

Nếu message được chuyển tiếp từ queue này sang queue khác, thứ tự message chỉ được giữ với những message đi đúng cùng một hành trình giữa các node. Trong một số trường hợp, những message liền kề khi publish có thể đi các tuyến khác nhau tới cùng một node để được tiêu thụ; vì vậy message có thể bị đảo thứ tự khi có federation cho queue.

Mỗi queue áp dụng các đối số của riêng nó. Ví dụ, nếu đặt `x-max-length` cho một queue được federate, độ dài của queue đó bị giới hạn (có thể loại bỏ message khi đầy), nhưng các queue khác federate với nó không bị ảnh hưởng. Đặc biệt lưu ý rằng khi dùng [TTL theo queue hoặc theo message](../03-queues/03-03-ttl.md), bộ đếm thời gian của message sẽ được đặt lại khi nó được chuyển sang queue khác.

<a id="pitfalls"></a>
## Cạm bẫy (Pitfalls)

Hiện tại, queue được federate không thể khiến message đi qua nhiều chặng giữa các broker chỉ vì có nơi cần message. Ví dụ, nếu federate queue trên các node A, B và C, trong đó A nối với B và B nối với C, nhưng A không nối với C, thì khi A có message và C có consumer đang chờ, message sẽ không được chuyển từ A sang C qua B, trừ khi ở B cũng có consumer.

Có thể bind một queue được federate với một exchange được federate. Tuy nhiên, kết quả có thể gây bất ngờ. Vì exchange được federate lấy từ upstream những message khớp với binding của nó, mọi message publish tới exchange được federate sẽ được sao chép tới mọi node có binding khớp. Sau đó queue được federate lại di chuyển các message này giữa các node, nên cuối cùng có thể có nhiều bản sao của cùng một message trên cùng một node.

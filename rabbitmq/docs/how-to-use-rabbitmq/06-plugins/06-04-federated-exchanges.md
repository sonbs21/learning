# Exchange được federate (Federated Exchanges)

> Nguồn: <https://www.rabbitmq.com/docs/federated-exchanges>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="overview"></a>
## Tổng quan (Overview)

Hướng dẫn này trình bày exchange được federate, một phần chức năng của [Federation plugin](./06-02-federation.md).

Các chủ đề gồm:

* Tổng quan về federation cho exchange
* Các [trường hợp sử dụng](#use-cases) phổ biến
* [Cách dùng và cấu hình](#usage)
* [Hạn chế](#limitations) của federation cho exchange
* [Các topology ví dụ](#topology-diagrams)
* [Chi tiết hiện thực](#details)

Có [tham chiếu Federation plugin](./06-05-federation-reference.md) riêng.

Federation cho exchange là cơ chế cho phép luồng message đi qua một exchange ở một nơi (gọi là *upstream* hay nguồn) được nhân bản tới các exchange ở nơi khác (*downstream*). Các downstream là những node hoặc cluster độc lập, có thể trải qua mạng diện rộng (nhiều khu vực địa lý). Quá trình nhân bản là bất đồng bộ và chịu được lỗi kết nối.

Exchange được federate liên kết với các exchange khác. Về mặt khái niệm, message publish tới exchange upstream được sao chép sang exchange được federate, như thể chúng được publish trực tiếp tới đó. Không cần cấu hình lại exchange upstream. Chúng được giả định nằm trên một node riêng hoặc một cluster riêng.

Định nghĩa upstream là một URI với một số tham số truy vấn được công nhận, điều khiển các tham số kết nối của link. Có thể quản lý upstream bằng [công cụ CLI](../../how-to-manage-rabbitmq/01-cli/01-00-cli.md) hoặc HTTP API với [một plugin bổ sung](https://github.com/rabbitmq/rabbitmq-federation-management).

Sơ đồ sau cho thấy một exchange upstream (exchange nguồn) trên một node liên kết với một exchange downstream (exchange được federate) trên node khác:

![Exchange được federate ở dạng cơ bản](https://raw.githubusercontent.com/rabbitmq/rabbitmq-website/main/docs/federated-exchanges/federated-exchange.svg)

Khi dùng federation cho exchange, thường chỉ một phần exchange trong cluster được federate. Một số exchange có thể vốn chỉ dùng cục bộ cho "địa điểm" (cluster) đó.

Federation cho exchange truyền [binding](https://www.rabbitmq.com/tutorials/amqp-concepts) từ downstream lên upstream khi có thể. Nó cũng áp dụng các tối ưu và truyền message có chọn lọc nếu cần. Điều này được trình bày ở [các phần sau](#details).

<a id="use-cases"></a>
## Trường hợp sử dụng (Use Cases)

Có thể dùng exchange được federate để nhân bản luồng của một số loại message tới những nơi ở xa. Kết hợp với [đồng bộ schema](../../how-to-manage-rabbitmq/09-operations/09-01-backup.md#definitions-backup) liên tục và [TTL của queue và message](../03-queues/03-03-ttl.md), có thể dùng nó để duy trì hệ thống dự phòng ấm (warm standby) có dữ liệu tương đối mới trong một khoảng thời gian được kiểm soát.

Một cách dùng khác là hiện thực fanout quy mô lớn: một exchange "nguồn" trong một cluster (đóng vai trò nguồn và không cần được federate) có thể được nhiều exchange được federate ở các broker khác khai báo làm upstream. Đến lượt mình, mỗi exchange này có thể là upstream của nhiều exchange khác nữa, và cứ thế.

Xem [các sơ đồ ví dụ bên dưới](#topology-diagrams) để biết vài cách sắp đặt.

<a id="limitations"></a>
## Hạn chế (Limitations)

Federation cho exchange hỗ trợ mọi loại exchange dựng sẵn. Loại exchange của bên thứ ba có thể hoạt động, tùy ngữ nghĩa của chúng.

Không thể federate default exchange (exchange có tên rỗng), vì nó không phải exchange điển hình và dựa vào những tối ưu cục bộ trên node mà các loại exchange khác không dùng.

Exchange có thuộc tính internal là `true` do RabbitMQ khai báo và dùng nội bộ, nên không thể federate.

<a id="usage"></a>
## Cách dùng và cấu hình (Usage and Configuration)

Cấu hình federation dùng [runtime parameter và policy](../../how-to-manage-rabbitmq/04-policies-and-parameters/04-02-parameters.md), nên có thể cấu hình và cấu hình lại ngay trong lúc chạy khi topology của hệ thống thay đổi. Có hai phần cấu hình chính:

* Upstream: các endpoint ở xa trong hệ thống được federate
* Policy federation: điều khiển exchange nào được federate và chúng kết nối tới upstream (nguồn) nào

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
rabbitmqadmin federation declare_upstream_for_exchanges --name origin \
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
rabbitmqadmin.exe federation declare_upstream_for_exchanges --name origin ^
    --uri "amqp://remote-host.local:5672"
```

[Tham chiếu federation](./06-05-federation-reference.md) trình bày thêm các tham số định nghĩa upstream.

Khi đã chỉ định upstream, có thể thêm policy điều khiển federation. Thêm nó giống như mọi [policy](../../how-to-manage-rabbitmq/04-policies-and-parameters/04-01-policies.md) khác, bằng:

**rabbitmqctl với bash**

```bash
# Adds a policy named "exchange-federation"
rabbitmqctl set_policy exchange-federation \
    "^federated\." \
    '{"federation-upstream-set":"all"}' \
    --priority 10 \
    --apply-to exchanges
```

**rabbitmqadmin với bash**

```bash
# Adds a policy named "exchange-federation"
rabbitmqadmin policies declare \
    --name "exchange-federation" \
    --pattern "^federated\." \
    --definition '{"federation-upstream-set":"all"}' \
    --priority 10 \
    --apply-to "exchanges"
```

**rabbitmqctl với PowerShell**

```PowerShell
# Adds a policy named "exchange-federation"
rabbitmqctl.bat set_policy exchange-federation `
    "^federated\." `
    '"{""federation-upstream-set"":""all""}"' `
    --priority 10 `
    --apply-to exchanges
```

**rabbitmqadmin.exe với PowerShell**

```PowerShell
# Adds a policy named "exchange-federation"
rabbitmqadmin.exe policies declare ^
    --name "exchange-federation" ^
    --pattern "^federated\." ^
    --definition "{""federation-upstream-set"":""all""}" ^
    --priority 10 ^
    --apply-to "exchanges"
```

Trong ví dụ trên, policy khớp với những exchange có tên bắt đầu bằng tiền tố `federated.` trong virtual host mặc định. Các exchange đó sẽ thiết lập link federation cho mọi upstream đã khai báo. Tên của policy là `exchange-federation`. Như với mọi policy, nếu nhiều policy khớp với một exchange, policy có độ ưu tiên cao nhất được dùng. Các định nghĩa policy không được gộp lại, ngay cả khi độ ưu tiên bằng nhau.

Khi đã cấu hình, một link federation (connection) sẽ được mở cho mỗi cặp exchange khớp và upstream. "Exchange khớp" ở đây nghĩa là exchange khớp với [mẫu của policy federation](../../how-to-manage-rabbitmq/04-policies-and-parameters/04-01-policies.md). Nếu không exchange nào khớp, sẽ không có link nào được khởi động.

Để tắt federation cho các exchange khớp, xóa policy theo tên của nó:

```bash
rabbitmqctl clear_policy exchange-federation
```

<a id="loops"></a>
## Topology phức tạp và xử lý vòng lặp (Complex Topologies and Loop Handling)

Exchange được federate có thể là "upstream" của một exchange được federate khác. Thậm chí có thể tạo "vòng lặp", ví dụ exchange A khai báo exchange B là upstream của nó, và exchange B khai báo exchange A là upstream của nó. Các cách sắp đặt nhiều kết nối phức tạp hơn cũng được phép.

Tuy nhiên, topology phức tạp như vậy sẽ ngày càng khó suy luận và khó xử lý sự cố.

Để tránh message bị sao chép và định tuyến lại liên tục (thành chu trình vô tận), có giới hạn về số lần một message được sao chép qua link ([`max-hops`](./06-05-federation-reference.md#upstream-sets)).

Nên để mọi exchange liên kết bằng federation cùng một loại. Trộn các loại có thể, và nhiều khả năng sẽ, dẫn tới hành vi định tuyến khó hiểu.

<a id="details"></a>
## Hiện thực (Implementation)

Giao tiếp giữa các broker được hiện thực bằng AMQP 0-9-1 (có thể [bảo mật bằng TLS](../../how-to-manage-rabbitmq/06-networking/06-02-ssl.md)). Các binding được gom lại với nhau, và các thao tác binding như lệnh `queue.bind` và `queue.unbind` được gửi tới phía upstream của link khi binding ở downstream thay đổi.

Vì vậy exchange chỉ nhận những message mà nó có binding. Binding được nhân bản lên upstream một cách bất đồng bộ, nên chỉ bảo đảm rằng tác động của việc thêm hoặc xóa binding cuối cùng sẽ có hiệu lực.

Message được đệm trong một queue khai báo nội bộ, tạo trong cluster của exchange upstream. Queue này gọi là *upstream queue*. Chính upstream queue được bind với exchange upstream bằng các binding đã gom. Có thể điều chỉnh một số thuộc tính của queue này trong [cấu hình upstream](./06-05-federation-reference.md#upstreams).

Sơ đồ chi tiết sau cho thấy một exchange được federate liên kết với một exchange upstream, gồm cả upstream queue và các binding do federation plugin tạo ra (màu xám). Mũi tên đậm trên link upstream chỉ các message được exchange được federate publish lại. Sơ đồ cũng có vài client publisher có thể publish tới cả hai exchange.

![Federation đơn giản](https://raw.githubusercontent.com/rabbitmq/rabbitmq-website/main/docs/federated-exchanges/federation01.png)

Message publish tới exchange nào trong hai exchange cũng có thể được nhận bởi queue bind với exchange được federate, nhưng message publish trực tiếp tới exchange được federate thì queue bind với exchange upstream không nhận được.

<a id="topology-diagrams"></a>
## Các topology ví dụ (Example Topologies)

Dưới đây là vài topology federation ví dụ. Chỗ nào trong sơ đồ có broker RabbitMQ (biểu tượng logo RabbitMQ), đó có thể là một cluster nhiều node hoặc một node độc lập.

**Cặp exchange được federate (Pair of federated exchanges)**

Trong cách sắp đặt đối xứng này, mỗi exchange liên kết với exchange kia. Sơ đồ minh họa một publisher và một consumer nối với mỗi broker. Cả hai consumer đều nhận được message do publisher nào trong hai publisher publish.

![Cặp đối xứng](https://raw.githubusercontent.com/rabbitmq/rabbitmq-website/main/docs/federated-exchanges/federation02.png)

Cả hai link được khai báo với `max-hops=1` để message chỉ được sao chép một lần, nếu không consumer sẽ thấy nhiều bản sao của cùng một message (tới giới hạn `max-hops`).

**Đồ thị đầy đủ (Complete Graph)**

Cách sắp đặt này tương tự cặp exchange được federate, nhưng với ba exchange. Mỗi exchange liên kết với cả hai exchange còn lại.

![Federation ba chiều](https://raw.githubusercontent.com/rabbitmq/rabbitmq-website/main/docs/federated-exchanges/federation03.png)

Vẫn dùng `max-hops=1`, vì "khoảng cách chặng" tới bất kỳ exchange nào khác đúng bằng một. Điều này đúng với mọi đồ thị đầy đủ gồm các exchange được federate.

**Fan-out**

Một exchange nguồn (không cần federate) được liên kết bởi một cây exchange, có thể sâu tùy ý. Khi đó, message publish tới exchange nguồn có thể được nhận bởi bất kỳ consumer nào nối với bất kỳ broker nào trong cây.

![Fan-out](https://raw.githubusercontent.com/rabbitmq/rabbitmq-website/main/docs/federated-exchanges/federation04.png)

Vì không có vòng lặp, việc đặt đúng giá trị `max-hops` không quan trọng bằng, nhưng nó phải ít nhất bằng đường nối dài nhất. Với cây, đó là số tầng trừ một.

**Vòng (Ring)**

Trong vòng gồm sáu broker này, mỗi exchange được federate chỉ liên kết với một exchange khác trong vòng. Thuộc tính `"max-hops"` được đặt là 5 để mọi exchange trong vòng thấy message đúng một lần.

![Vòng](https://raw.githubusercontent.com/rabbitmq/rabbitmq-website/main/docs/federated-exchanges/federation05.png)

Topology này tuy tốn tương đối ít queue và connection, nhưng khá mong manh so với đồ thị nối đầy đủ. Chỉ cần một broker (hoặc connection) lỗi là vòng bị đứt.

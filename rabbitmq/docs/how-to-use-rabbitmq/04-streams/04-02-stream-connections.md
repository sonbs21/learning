# Kết nối của stream client (Stream Client Connections)

> Nguồn: <https://www.rabbitmq.com/docs/stream-connections>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="overview"></a>
## Tổng quan (Overview)

Hướng dẫn này đi kèm [hướng dẫn chính về stream](./04-00-streams.md), trình bày cách client dùng [giao thức RabbitMQ Stream](https://github.com/rabbitmq/rabbitmq-server/blob/v4.2.x/deps/rabbitmq_stream/docs/PROTOCOL.adoc) kết nối tới cluster để tiêu thụ từ stream và publish vào stream.

Giao thức Stream có những khác biệt quan trọng so với các giao thức khác mà RabbitMQ hỗ trợ, như AMQP 1.0, AMQP 0-9-1, MQTT và STOMP.

> **Quan trọng (important)**
>
> Với stream, việc hiểu những điều cơ bản về giao thức và khả năng của client library là thiết yếu khi triển khai cluster có thêm các lớp như container và load balancer.
>
> Stream được tối ưu cho thông lượng tối đa, nên việc dữ liệu nằm gần (data locality) và cách client kết nối trở nên quan trọng hơn nhiều và cần được trình bày chi tiết.

<a id="topology"></a>
## Topology của stream và ý nghĩa với publisher, consumer (Stream Topology and What it Means for Publishers and Consumers)

> **Mẹo (tip)**
>
> Hướng dẫn Clustering trình bày [cách client của các giao thức nhắn tin kết nối tới node của cluster](../../how-to-manage-rabbitmq/07-clustering/07-01-clustering.md#clustering-and-clients).

Stream được nhân bản và lưu bền, gồm một **leader** (thành viên/replica chính) và các **follower** (thành viên/replica phụ). Các replica này phân bố trên nhiều node của cluster RabbitMQ, như sơ đồ sau:

![Stream là cấu trúc dữ liệu có nhân bản và bền. Nó có một tiến trình leader nhận thao tác ghi, và các replica có thể gửi message cho ứng dụng.](https://raw.githubusercontent.com/rabbitmq/rabbitmq-website/main/static/img/streams-connections/stream-topology.svg)

Chỉ leader xử lý thao tác ghi, như thêm message đi vào vào stream. **Thành viên** nào của stream, cả leader lẫn follower, cũng dùng được cho thao tác đọc, tức giao (gửi) message cho ứng dụng client.

Ứng dụng publish vào stream bằng [giao thức stream](https://github.com/rabbitmq/rabbitmq-server/blob/v4.2.x/deps/rabbitmq_stream/docs/PROTOCOL.adoc) có thể kết nối tới bất kỳ node nào trong cluster: message tự động được chuyển từ node đang giữ connection của client tới node chứa tiến trình leader.

Tuy nhiên, khi đó việc định tuyến lưu lượng không tối ưu nếu connection và leader của stream không nằm cùng node. Để dữ liệu gần nhất và hiệu quả nhất, ứng dụng publish vào stream nên kết nối tới node chứa leader của stream, tránh thêm một chặng mạng.

### Consumer (Consumers)

Với ứng dụng tiêu thụ thì khác. Với giao thức RabbitMQ Stream, message được giao (gửi) tới ứng dụng bằng system call [`sendfile`](https://man7.org/linux/man-pages/man2/sendfile.2.html): các khối file chứa message được gửi thẳng từ hệ thống file của node tới socket mạng, không đi qua user space.

Tối ưu này rất quan trọng với hiệu quả của stream. Tuy nhiên, nó cũng đòi hỏi node mà ứng dụng tiêu thụ kết nối tới phải chứa một thành viên của stream. Thành viên đó là leader hay replica không quan trọng, miễn là dữ liệu có trên hệ thống file, sẵn sàng để kernel chuyển tới socket bằng system call `sendfile`.

Ràng buộc này xử lý được trong hầu hết trường hợp. Trong sơ đồ trên, node nào cũng có một thành viên của stream, nên ứng dụng có thể kết nối tới bất kỳ node nào để tiêu thụ. Nhưng hãy xét cluster 5 node với các stream có hệ số nhân bản là 2: mỗi stream chỉ có thành viên trên 3 trong 5 node.

> *Ghi chú của người dịch:* ở đây trang gốc tính "hệ số nhân bản 2" là 2 follower, cộng thêm leader thành 3 thành viên.

Khi đó, ứng dụng tiêu thụ phải chọn node kết nối cho phù hợp.

<a id="best-practices"></a>
## Cách làm tốt cho publisher và consumer (Best Practices for Publishers and Consumers)

Ứng dụng publish có thể kết nối tới bất kỳ node nào của cluster và luôn tới được tiến trình leader. Ứng dụng tiêu thụ phải kết nối tới node chứa một thành viên của stream đích, có thể là leader hoặc follower. Nên áp dụng các cách làm tốt sau mỗi khi có thể:

* Ứng dụng publish nên luôn kết nối tới node chứa tiến trình leader của stream đích
* Ứng dụng tiêu thụ nên luôn kết nối tới node chứa một replica của stream đích

Sơ đồ sau minh họa các cách làm tốt này:

![Ứng dụng client publish vào stream nên kết nối tới node chứa leader của stream; ứng dụng client tiêu thụ từ stream nên kết nối tới node chứa một replica của stream đó.](https://raw.githubusercontent.com/rabbitmq/rabbitmq-website/main/static/img/streams-connections/well-behaved-clients.svg)

Kết nối thẳng tới node của leader giúp tránh một chặng mạng, vì cuối cùng message publish cũng phải tới leader. Dùng replica để tiêu thụ giúp giảm tải cho leader, để nó dành nhiều tài nguyên hơn cho việc xử lý mọi thao tác ghi.

Các cách làm tốt này được tích hợp sẵn trong [client library](https://www.rabbitmq.com/client-libraries/devtools) chính thức cho giao thức RabbitMQ Stream, nên các chi tiết đó không làm mã ứng dụng phức tạp thêm.

> **Mẹo (tip)**
>
> * Ứng dụng publish nên luôn kết nối tới node chứa tiến trình leader của stream đích
> * Ứng dụng tiêu thụ nên luôn kết nối tới node chứa một replica của stream đích

Giao thức stream cho phép client library (và ứng dụng) khám phá topology của một stream qua lệnh metadata.

<a id="stream-distribution"></a>
## Phân bố stream giữa các node của cluster (Stream Distribution Across Cluster Nodes)

Trước khi xem lệnh `metadata` của giao thức stream, cần hiểu stream phân bố thế nào giữa các node của cluster RabbitMQ. Stream có một tiến trình Erlang leader nằm trên một node, và các tiến trình Erlang replica nằm trên những node khác. Khi có nhiều stream, các tiến trình leader và follower trải ra khắp các node của cluster.

Trừ cluster một node, không nên để một node RabbitMQ chứa toàn bộ leader của các stream.

Có thể coi tập thành viên (replica) của một stream như một cluster nhỏ bên trong cluster RabbitMQ, như sơ đồ sau minh họa với vài stream:

![Leader của các stream trải ra trên các node của cluster. Nghĩa là một node không nhất thiết phải chứa mọi leader.](https://raw.githubusercontent.com/rabbitmq/rabbitmq-website/main/static/img/streams-connections/stream-spread.svg)

Việc leader phân bố thế nào trong cluster tùy vào [chiến lược chọn vị trí leader](./04-00-streams.md#leader-election) có hiệu lực lúc khai báo stream.

<a id="metadata-command"></a>
## Khám phá topology của stream bằng lệnh `metadata` (Stream Topology Discovery Using the `metadata` Command)

Giao thức stream có [lệnh `metadata`](https://github.com/rabbitmq/rabbitmq-server/blob/v4.2.x/deps/rabbitmq_stream/docs/PROTOCOL.adoc#metadata), cho phép client truy vấn topology của một hoặc nhiều stream. Với mỗi stream được hỏi, phản hồi chứa hostname và cổng của các node chứa leader và replica.

Sơ đồ sau minh họa cách một ứng dụng client đã kết nối tới một trong các node khám phá topology của một stream:

![Client có thể biết topology của stream bằng lệnh `metadata`.](https://raw.githubusercontent.com/rabbitmq/rabbitmq-website/main/static/img/streams-connections/metadata-command.svg)

Cách làm phổ biến là cung cấp một hoặc vài endpoint của node cho client library, sau khi kết nối thì dùng lệnh `metadata` để khám phá topology của stream đích, rồi kết nối tới các node phù hợp tùy thao tác (publish hay tiêu thụ).

![Khi đã biết topology của stream, ứng dụng client có thể kết nối tới đúng node để làm việc với stream: node chứa leader để publish và các node chứa replica để tiêu thụ.](https://raw.githubusercontent.com/rabbitmq/rabbitmq-website/main/static/img/streams-connections/use-connection-hints.svg)

Lệnh `metadata` là thiết yếu để client library áp dụng được các cách làm tốt nêu trên.

Đáng tiếc là metadata trả về khi để mặc định mọi thứ không phải lúc nào cũng chính xác, hoặc ít nhất không đủ chính xác để ứng dụng client kết nối thành công.

<a id="metadata-limitations"></a>
## Hạn chế của lệnh metadata (Limitations of the Metadata Command)

RabbitMQ streams trả về hostname của mỗi node làm metadata về host (cụ thể hơn là phần host trong tên node, tức phần `{hostname}` trong `rabbit@{hostname}`). Cách này hoạt động chừng nào client phân giải được hostname của node đích.

Tuy nhiên, khi các node RabbitMQ được triển khai trong container, hostname có thể mơ hồ và không phân giải được trên những máy chạy ứng dụng.

Sơ đồ sau minh họa cluster RabbitMQ 3 node, trong đó các node là container chạy trên những máy ảo khác nhau. Ứng dụng client kết nối được tới các node nếu cổng được ánh xạ đúng, nhưng không thể kết nối bằng hostname của container.

![Dùng hostname trong metadata sẽ không hoạt động khi các node chạy trong container, vì rất khó có chuyện client và các node nhìn thấy nhau trực tiếp.](https://raw.githubusercontent.com/rabbitmq/rabbitmq-website/main/static/img/streams-connections/use-connection-hints-with-docker.svg)

Node RabbitMQ có bật stream plugin cố hết sức, nhưng nó không thể biết client phân giải được hostname nào, không phân giải được hostname nào, và vì sao. May là có thể cấu hình những gì node trả về khi được lệnh `metadata` hỏi "tọa độ".

<a id="advertised-host-port"></a>
## Tinh chỉnh lệnh metadata: host và port được công bố (Tuning the Metadata Command: Advertised Host and Port)

Nên dùng [các mục cấu hình `advertised_host` và `advertised_port`](./04-01-stream.md#advertised-host-port) của stream plugin để chỉ định những gì node trả về khi được hỏi cách liên hệ với nó. Plugin trả về các giá trị này đúng như đã cho, không kiểm tra gì. Hệ thống DNS phải cho phép ứng dụng client kết nối tới node bằng các giá trị đã cấu hình. Trên thực tế, điều này nghĩa là các hostname công bố thay thế phải ổn định và phân giải được từ máy chạy ứng dụng.

![Có thể cấu hình host và port được công bố nếu giá trị mặc định không phù hợp.](https://raw.githubusercontent.com/rabbitmq/rabbitmq-website/main/static/img/streams-connections/metadata-hints.svg)

Các thiết lập `advertised_host` và `advertised_port` sẽ giải quyết những sự cố mà ứng dụng client không kết nối được tới node do dùng hostname công bố mặc định. Cần cân nhắc chúng khi triển khai cluster RabbitMQ có node chạy trong container và có dùng stream.

> **Quan trọng (important)**
>
> Khi các node RabbitMQ dùng hostname mà ứng dụng không phân giải được, việc dùng `advertised_host` và `advertised_port` trở nên thiết yếu.

Vẫn còn một trường hợp phổ biến mà cơ chế khám phá này có thể gây rắc rối: khi có load balancer nằm giữa ứng dụng client và các node của cluster.

<a id="load-balancer"></a>
## Kết nối tới node nằm sau load balancer (Connecting to Nodes Behind a Load Balancer)

Đặt load balancer trước cluster RabbitMQ là tình huống phổ biến. Load balancer có thể làm vấn đề về vị trí dữ liệu nêu trên tệ hơn nhiều. May là có giải pháp.

Khi dùng lệnh metadata cùng load balancer, sẽ nảy sinh vấn đề: client nhận thông tin các node và dùng nó để kết nối **trực tiếp** tới node, bỏ qua load balancer. Sơ đồ sau minh họa tình huống này:

![Gợi ý từ metadata kém hữu ích hơn khi có load balancer nằm giữa client và các node. Ứng dụng client sẽ bỏ qua load balancer và cố kết nối trực tiếp tới các node. Điều này có thể bất khả thi hoặc gây lo ngại về bảo mật.](https://raw.githubusercontent.com/rabbitmq/rabbitmq-website/main/static/img/streams-connections/load-balancer.svg)

Hành vi này thường không mong muốn.

> **Cảnh báo (warning)**
>
> Không nên đặt các mục cấu hình `advertised_host` và `advertised_port` thành thông tin của load balancer để ứng dụng client luôn kết nối tới load balancer.
>
> Cách này khiến không áp dụng được các cách làm tốt (publish vào leader, tiêu thụ từ replica), và trong những hệ thống mà stream không có trên mọi node, việc tiêu thụ sẽ thất bại nếu ứng dụng kết nối tới node không có thành viên của stream.

Client library có thể hiện thực một cách đi vòng để giải quyết vấn đề này.

<a id="load-balancer-workaround"></a>
## Cách đi vòng phía client khi có load balancer (Client Workaround With a Load Balancer)

Ứng dụng client có thể luôn kết nối tới load balancer mà cuối cùng vẫn nối được với đúng node, bằng cách sau:

 * Dùng lệnh `metadata` nhưng **chủ động bỏ qua** địa chỉ nhận được và luôn kết nối tới load balancer
 * Thử kết nối lại cho tới khi nối được với node phù hợp

"Tọa độ" của node (hostname và cổng, hoặc `advertised_host` và `advertised_port` nếu có cấu hình) có sẵn trong một connection giao thức stream. Nhờ đó ứng dụng client xác định được mình đang nối với node nào.

Nghĩa là không nên cấu hình `advertised_host` và `advertised_port` khi có dùng load balancer. Trong trường hợp này, "tọa độ" của node mà lệnh `metadata` trả về không được dùng để kết nối, vì client luôn kết nối tới load balancer. Chúng được dùng để **đối chiếu** connection mà load balancer cấp với node mà client mong đợi, và hostname là đủ cho việc này.

> **Mẹo (tip)**
>
> **Điều này nghĩa là không nên cấu hình `advertised_host` và `advertised_port` khi có dùng load balancer.**

Hãy xét kịch bản sau:

* Ứng dụng publish biết leader của stream đích nằm trên `node-1` nhờ phản hồi của yêu cầu `metadata`
* Nó tạo connection mới bằng địa chỉ của load balancer
* Load balancer chọn kết nối tới `node-3`
* Connection được thiết lập đúng cách, nhưng ứng dụng client phát hiện mình đang nối với `node-3`, nên đóng connection ngay và thử lại
* Ở lần thử tiếp theo, load balancer chọn `node-1`
* Ứng dụng đã nối với đúng node và bắt đầu publish bằng connection này

Sơ đồ sau minh họa quá trình này:

![Client có thể chọn bỏ qua gợi ý từ metadata và luôn dùng load balancer. Vì connection stream mang theo hostname của node mà nó xuất phát, client biết mình có nối đúng node hay không, rồi giữ connection hoặc đóng nó và thử lại.](https://raw.githubusercontent.com/rabbitmq/rabbitmq-website/main/static/img/streams-connections/load-balancer-ignore-metadata.svg)

Vì connection stream vốn sống lâu và ứng dụng stream thường không đóng/mở connection nhiều, việc thử kết nối lại sẽ không dẫn tới tình trạng [connection đóng/mở liên tục](../07-protocols/07-02-connections.md#high-connection-churn) và không đáng lo.

Giải pháp này giả định load balancer không luôn kết nối tới cùng một server phía sau. Round robin là chiến lược cân bằng phù hợp cho trường hợp này.

Không cần đặt `advertised_host` và `advertised_port` khi dùng kỹ thuật này, và đặt chúng thành tọa độ của load balancer cho mọi node có thể bất khả thi hoặc khó làm. Ở đây, để mỗi node trả về hostname của nó là phù hợp, vì hostname nên là duy nhất trong một mạng.

Trách nhiệm này thuộc về client library. Phần sau mô tả cách hiện thực với stream Java client.

<a id="java-client-load-balancer"></a>
## Dùng stream Java client với load balancer (Using the Stream Java Client With a Load Balancer)

[Stream Java client](https://github.com/rabbitmq/rabbitmq-stream-java-client) có [điểm mở rộng `AddressResolver`](https://github.com/rabbitmq/rabbitmq-stream-java-client/blob/main/src/main/java/com/rabbitmq/stream/AddressResolver.java). Nó được dùng mỗi khi tạo connection mới: từ `Address` được truyền vào (node cần kết nối theo truy vấn `metadata`), address resolver có thể chứa logic để tính ra địa chỉ thực sự sẽ dùng. Hiện thực mặc định trả về chính địa chỉ được cho. Để hiện thực cách đi vòng nêu trên khi có load balancer, hãy luôn trả về địa chỉ của load balancer, như đoạn mã sau:

```java
Address entryPoint = new Address("my-load-balancer", 5552);
Environment environment = Environment.builder()
    .host(entryPoint.host())
    .port(entryPoint.port())
    .addressResolver(address -> entryPoint)
    .build();
```

[Công cụ stream PerfTest](https://rabbitmq.github.io/rabbitmq-stream-java-client/stable/htmlsingle/#the-performance-tool) cũng hỗ trợ chế độ này khi bật tùy chọn `--load-balancer`. Các lệnh sau cấu hình công cụ để luôn dùng cùng một điểm vào cho connection của publisher và consumer:

```shell
# with the Java binary
java -jar stream-perf-test.jar --uris rabbitmq-stream://my-load-balancer:5552 --load-balancer

# with Docker
docker run -it --rm pivotalrabbitmq/stream-perf-test --uris rabbitmq-stream://my-load-balancer:5552 --load-balancer
```

<a id="summary"></a>
## Tóm tắt các cách làm tốt (Best Practices, Summarized)

Ứng dụng client kết nối bằng giao thức stream nên theo các hướng dẫn sau:

 * Ứng dụng publish nên kết nối tới node chứa leader của stream đích
 * Ứng dụng tiêu thụ nên kết nối tới node chứa một replica của stream đích
 * Ứng dụng client phải dùng [lệnh `metadata` của giao thức stream](https://github.com/rabbitmq/rabbitmq-server/blob/v4.2.x/deps/rabbitmq_stream/docs/PROTOCOL.adoc#metadata) để biết topology của các stream mà nó muốn làm việc cùng
 * Stream client cho [Java](https://github.com/rabbitmq/rabbitmq-stream-java-client) và [Go](https://github.com/rabbitmq/rabbitmq-stream-go-client) áp dụng sẵn các cách làm tốt này
 * Mặc định, lệnh `metadata` trả về hostname và cổng listener của node, điều này có thể gây rắc rối trong môi trường container
 * [Các mục cấu hình `advertised_host` và `advertised_port`](./04-01-stream.md#advertised-host-port) cho phép chỉ định những giá trị mà node trả về cho lệnh `metadata`
 * Load balancer có thể làm client library nhầm lẫn, cố bỏ qua nó để kết nối thẳng tới các node
 * Client library có thể cung cấp một cách đi vòng để hoạt động đúng với load balancer
 * Stream client cho [Java](https://github.com/rabbitmq/rabbitmq-stream-java-client) và [Go](https://github.com/rabbitmq/rabbitmq-stream-go-client) hiện thực cách đi vòng đó

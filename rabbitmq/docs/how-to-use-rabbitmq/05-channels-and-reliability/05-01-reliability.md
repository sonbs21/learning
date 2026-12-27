# Hướng dẫn về độ tin cậy (Reliability Guide)

> Nguồn: <https://www.rabbitmq.com/docs/reliability>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="overview"></a>
## Tổng quan (Overview)

Hướng dẫn này điểm qua các tính năng của RabbitMQ và của (một số) giao thức mà nó hỗ trợ, liên quan tới an toàn dữ liệu và xử lý lỗi.

Chúng giúp người phát triển và người vận hành đạt được **giao message tin cậy**, tức bảo đảm message luôn được giao, ngay cả khi gặp nhiều loại lỗi khác nhau.

An toàn dữ liệu là trách nhiệm chung của node RabbitMQ, [publisher](../01-publishing-messages/01-00-publishers.md) và [consumer](../02-consuming-messages/02-00-consumers.md). Vì vậy, hướng dẫn này điểm qua những chủ đề quan trọng với từng phần của hệ thống dựa trên nhắn tin.

Hướng dẫn này chủ yếu mang tính tổng quan. Mỗi chủ đề được trình bày chi tiết hơn trong hướng dẫn riêng.

Các hướng dẫn sau trình bày chi tiết hơn về an toàn dữ liệu và khả năng chống chịu:

 * [Acknowledgement và confirm](./05-02-confirms.md)
 * [Clustering](../../how-to-manage-rabbitmq/07-clustering/07-01-clustering.md)
 * [Queue có nhân bản](../03-queues/03-01-quorum-queues.md) và [stream](../04-streams/04-00-streams.md)
 * [Publisher](../01-publishing-messages/01-00-publishers.md)
 * [Consumer](../02-consuming-messages/02-00-consumers.md)
 * [Cảnh báo tài nguyên](../../how-to-manage-rabbitmq/08-resource-management/08-03-alarms.md)
 * [Giám sát, số liệu và kiểm tra sức khỏe](../../how-to-monitor-rabbitmq/monitoring.md)

<a id="what-can-fail"></a>
## Những gì có thể hỏng? (What Can Fail?)

Theo định nghĩa, hệ thống dựa trên nhắn tin là hệ thống phân tán, và có thể hỏng theo nhiều cách khác nhau, đôi khi khó nhận ra.

Sự cố kết nối mạng và nghẽn mạng có lẽ là loại lỗi phổ biến nhất. Không chỉ mạng có thể hỏng, mà [firewall còn có thể ngắt connection](../07-protocols/07-04-heartbeats.md#tcp-proxies) mà chúng cho là nhàn rỗi, và lỗi mạng [cần thời gian mới phát hiện được](../07-protocols/07-04-heartbeats.md).

Ngoài lỗi kết nối, server và ứng dụng client có thể gặp lỗi phần cứng (hoặc phần mềm bị crash) bất cứ lúc nào. Hơn nữa, ngay cả khi ứng dụng client vẫn chạy, lỗi logic có thể gây ra [lỗi channel](./05-00-channels.md#error-handling) hoặc [lỗi connection](../07-protocols/07-02-connections.md#error-handling), buộc client phải mở channel hoặc connection mới và khôi phục sau sự cố.

Danh sách này dĩ nhiên chưa đầy đủ. Nó không bao gồm các lỗi khó nhận ra hơn, như lỗi không phản hồi (không trả lời trong khoảng thời gian dự đoán được), hiệu năng suy giảm, ứng dụng độc hại hoặc có lỗi làm hệ thống cạn tài nguyên, v.v. Có thể phát hiện những lỗi đó bằng [giám sát, số liệu và kiểm tra sức khỏe](#monitoring).

<a id="connection-failures"></a>
## Lỗi connection (Connection Failures)

Khi kết nối mạng giữa client và node RabbitMQ bị lỗi, client cần thiết lập connection mới tới broker. Mọi channel đã mở trên connection cũ đã tự động bị đóng, và cũng cần mở lại.

Nói chung, khi connection lỗi, client được thông báo qua exception do connection ném ra (hoặc cấu trúc tương tự của ngôn ngữ).

Hầu hết client library có tính năng tự động khôi phục sau lỗi connection. Khi cách khôi phục dựng sẵn này không phù hợp, người phát triển ứng dụng có thể tự hiện thực cách khôi phục bằng cách định nghĩa handler cho sự kiện lỗi connection. Xem tài liệu của client, như [hướng dẫn Java client](https://www.rabbitmq.com/client-libraries/java-api-guide) và [.NET client](https://www.rabbitmq.com/client-libraries/dotnet-api-guide), để biết thêm.

<a id="confirms"></a>
### Acknowledgement và confirm (Acknowledgements and Confirms)

Khi connection lỗi, message có thể đang trên đường giữa client và server: đang được giải mã hoặc mã hóa dở ở một trong hai phía, nằm trong bộ đệm của TCP stack, hoặc đang truyền trên dây. Khi đó những message đang trên đường sẽ không được giao và cần truyền lại. [Acknowledgement](./05-02-confirms.md) cho server và client biết khi nào cần làm việc này.

Có thể dùng acknowledgement theo cả hai chiều: để consumer báo cho server biết nó đã nhận và/hoặc xử lý một lần giao, và để server báo điều tương tự cho publisher. Chúng được gọi là acknowledgement của consumer và publisher confirm.

TCP bảo đảm các gói tin đã được chuyển tới phía bên kia của connection, và truyền lại cho tới khi chúng tới nơi, nhưng điều đó chỉ xử lý được lỗi ở tầng mạng. Acknowledgement và confirm cho biết message đã được ứng dụng phía bên kia nhận **và xử lý**. Một acknowledgement báo hiệu cả việc đã nhận message lẫn việc chuyển quyền sở hữu: bên nhận chịu hoàn toàn trách nhiệm về nó.

Vì vậy acknowledgement có ngữ nghĩa riêng. Ứng dụng tiêu thụ không nên ack message cho tới khi đã làm xong mọi việc cần làm với nó: ghi vào kho dữ liệu, chuyển tiếp, hoặc thực hiện bất kỳ thao tác nào khác. Khi nó ack, broker được tự do đánh dấu lần giao đó để xóa.

Tương tự, broker xác nhận message khi đã nhận trách nhiệm về chúng. Chi tiết có trong [hướng dẫn Acknowledgement và confirm](./05-02-confirms.md).

Dùng acknowledgement bảo đảm giao message **ít nhất một lần** (at least once). Nếu không có acknowledgement, message có thể bị mất khi publish và khi tiêu thụ, và chỉ bảo đảm được giao **nhiều nhất một lần** (at most once).

<a id="heartbeats"></a>
## Phát hiện connection TCP đã chết bằng heartbeat (Detecting Dead TCP Connections with Heartbeats)

Với một số loại lỗi mạng, việc mất gói tin có thể khiến hệ điều hành mất khá lâu mới phát hiện connection TCP bị gián đoạn (ví dụ khoảng 11 phút với cấu hình mặc định trên Linux). AMQP 0-9-1 có [tính năng heartbeat](../07-protocols/07-04-heartbeats.md) để bảo đảm tầng ứng dụng nhanh chóng biết về connection bị gián đoạn (và cả khi phía bên kia hoàn toàn không phản hồi). Heartbeat cũng giúp tránh việc một số thiết bị mạng ngắt những connection TCP "nhàn rỗi". Xem chi tiết ở [hướng dẫn về heartbeat](../07-protocols/07-04-heartbeats.md).

<a id="broker-side"></a>
## An toàn dữ liệu phía RabbitMQ (Data Safety on the RabbitMQ Side)

Để không mất message ở phía RabbitMQ (khác với phía ứng dụng), queue và message phải chịu được việc node RabbitMQ khởi động lại, lỗi node và lỗi phần cứng.

Với một số giao thức nhắn tin mà RabbitMQ hỗ trợ, ứng dụng điều khiển [độ bền của queue và message](../03-queues/03-00-queues.md#durability). Vì vậy, điều cực kỳ quan trọng là dùng queue durable (hoặc các loại queue có nhân bản trình bày bên dưới) cho dữ liệu quan trọng, và message được [publisher publish dưới dạng persistent](../01-publishing-messages/01-00-publishers.md#message-properties).

<a id="clustering"></a>
## Clustering và nhân bản nội dung queue (Clustering and Queue Content Replication)

[Cluster gồm nhiều node](../../how-to-manage-rabbitmq/07-clustering/07-01-clustering.md) tạo ra sự dự phòng và chịu được một node lỗi. Trong cluster RabbitMQ, mọi định nghĩa (exchange, binding, user, v.v.) được nhân bản trên toàn cluster.

[Quorum queue](../03-queues/03-01-quorum-queues.md), [stream](../04-streams/04-00-streams.md) và superstream (stream phân vùng) là các cấu trúc dữ liệu có nhân bản. Một trong các node chứa replica leader, các replica khác là follower. Khi leader lỗi, một follower được bầu làm leader mới. Thay đổi trạng thái của queue (đưa vào queue, theo dõi các lần giao và acknowledgement) diễn ra trên replica leader, dù một số thao tác cũng có thể thực hiện trên follower.

Queue và stream vẫn nhìn thấy và truy cập được từ mọi node, bất kể replica leader nằm ở node nào. Trong lúc bầu lại leader, việc giao message đang diễn ra sẽ tạm dừng với quorum queue cho tới khi có leader mới. Nếu bầu leader thành công, quá trình này trong suốt với client.

[Queue exclusive](../03-queues/03-00-queues.md#exclusive-queues) gắn với vòng đời connection của chúng, nên không bao giờ được nhân bản, và theo định nghĩa sẽ không tồn tại qua lần node khởi động lại.

Consumer nối với node bị lỗi sẽ phải khôi phục như thường lệ. Consumer nối với node khác sẽ được RabbitMQ tự động đăng ký lại khi replica leader mới của queue được bầu. Những consumer đó không cần khôi phục (ví dụ kết nối lại hoặc đăng ký lại).

<a id="publisher-side"></a>
## An toàn dữ liệu phía publisher (Data Safety on the Publisher Side)

Khi dùng confirm, producer khôi phục sau lỗi channel hoặc connection nên truyền lại mọi message chưa nhận được acknowledgement từ broker. Ở đây có thể xảy ra trùng message, vì broker có thể đã gửi confirm nhưng nó không tới được producer (do lỗi mạng, v.v.). Vì vậy ứng dụng consumer cần loại trùng, hoặc xử lý message đến theo cách idempotent.

<a id="routing"></a>
### Bảo đảm message được định tuyến (Ensuring that Messages are Routed)

Trong một số trường hợp, producer cần bảo đảm message của mình được định tuyến tới queue (dù không phải lúc nào cũng vậy: với hệ thống pub-sub, producer chỉ việc publish, và nếu không có consumer nào quan tâm thì bỏ message là đúng).

Để bảo đảm message được định tuyến tới một queue đã biết, producer chỉ cần khai báo queue đích và publish thẳng vào đó. Nếu message có thể được định tuyến theo cách phức tạp hơn nhưng producer vẫn cần biết chúng có tới được ít nhất một queue hay không, nó có thể đặt cờ `mandatory` trên `basic.publish`. Cờ này bảo đảm `basic.return` (chứa mã phản hồi và đoạn văn bản giải thích) được gửi lại cho client nếu không có queue nào được bind phù hợp. Xem chi tiết ở [hướng dẫn Publisher](../01-publishing-messages/01-00-publishers.md).

Producer cũng nên biết rằng khi publish tới node trong cluster, nếu một hoặc nhiều queue đích bind với exchange có replica trong cluster, có thể xảy ra chậm trễ khi mạng giữa các node bị lỗi, do flow control giữa các replica và replica leader của queue. Xem chi tiết ở [hướng dẫn về heartbeat giữa các node](../../how-to-manage-rabbitmq/06-networking/06-05-nettick.md).

<a id="consumer-side"></a>
## An toàn dữ liệu phía consumer (Data Safety on the Consumer Side)

Khi mạng lỗi (hoặc node lỗi), message có thể được [giao lại](../02-consuming-messages/02-00-consumers.md#message-properties), và consumer phải sẵn sàng xử lý những lần giao nó đã từng thấy. Nên thiết kế consumer theo hướng idempotent thay vì tự loại trùng một cách tường minh.

Nếu message được giao cho consumer rồi bị đưa lại vào queue, dù [tự động](./05-02-confirms.md#automatic-requeueing) bởi RabbitMQ hay bởi chính consumer đó hoặc consumer khác, RabbitMQ sẽ đặt cờ `redelivered` khi giao lại nó. Đây là gợi ý rằng một consumer **có thể** đã thấy message này. Điều đó không được bảo đảm, vì lần giao ban đầu có thể chưa tới được consumer nào do lỗi mạng hoặc lỗi ứng dụng consumer.

Nếu cờ `redelivered` không được đặt thì bảo đảm message chưa từng được thấy. Vì vậy, nếu việc loại trùng hoặc xử lý idempotent tốn kém với consumer, nó có thể chỉ làm việc đó với những message có cờ `redelivered`.

<a id="unprocessable-deliveries"></a>
### Message không xử lý được (Unprocessable Deliveries)

Nếu consumer xác định nó không xử lý được message, nó có thể từ chối bằng method `basic.reject` hoặc `basic.nack`, yêu cầu server đưa message lại vào queue hoặc không (khi đó server có thể được cấu hình để [dead-letter](../03-queues/03-06-dlx.md) nó).

<a id="cancel-notification"></a>
### Thông báo hủy consumer (Consumer Cancel Notification)

Khi queue mà consumer đang tiêu thụ bị xóa, RabbitMQ sẽ [thông báo cho consumer](../02-consuming-messages/02-01-consumer-cancel.md). Consumer đó phải có hành động để khôi phục: tiêu thụ từ queue khác, hoặc khai báo lại queue ban đầu khi việc đó an toàn và phù hợp.

<a id="federation-and-shovel"></a>
## Federation và Shovel (Federation and Shovel)

RabbitMQ có hai plugin hỗ trợ phân tán các node qua mạng không tin cậy (như mạng diện rộng): [Federation](../06-plugins/06-02-federation.md) và [Shovel](../06-plugins/06-06-shovel.md). Cả hai đều khôi phục sau lỗi mạng và truyền lại message khi cần. Cả hai mặc định dùng confirm và acknowledgement.

Khi nối các cluster bằng Federation hoặc Shovel, nên bảo đảm các link federation và Shovel khôi phục được sau lỗi node, kể cả các kịch bản lỗi vĩnh viễn (**fail-stop**).

Federation tự động phân bố link trong cluster downstream và di chuyển chúng khi một node downstream lỗi. Để nối được tới upstream mới khi một node upstream lỗi, phải chỉ định **nhiều URI upstream** cho một upstream, hoặc kết nối qua load balancer có đủ tính sẵn sàng.

Shovel có thể dùng nhiều endpoint nguồn và đích; endpoint truy cập được đầu tiên sẽ được dùng. Shovel bị lỗi sẽ được khởi động lại và thử lại sau một khoảng trễ cấu hình được.

<a id="monitoring"></a>
## Giám sát và kiểm tra sức khỏe (Monitoring and Health Checks)

Một số kịch bản lỗi khó quan sát hoặc phát hiện. Ví dụ, [rò rỉ connection](../07-protocols/07-02-connections.md) diễn ra chậm có thể tích tụ theo thời gian và, giống như bệnh mạn tính, không bị phát hiện trong một thời gian. [Giám sát và số liệu](../../how-to-monitor-rabbitmq/monitoring.md) là cách phát hiện nhiều loại lỗi. Dữ liệu số liệu dài hạn thu thập bằng công cụ như [Prometheus](../../how-to-monitor-rabbitmq/01-prometheus.md) có thể giúp nhận ra điểm bất thường và các dạng có vấn đề trong hành vi hệ thống.

Ngoài giám sát, [kiểm tra sức khỏe](../../how-to-monitor-rabbitmq/monitoring.md#health-checks) là một công cụ khác dùng để phát hiện sự cố **tại một thời điểm**, tức sự cố quan sát được ngay lúc đó. Kiểm tra quá nhiều có thể gây báo động giả, nên nhiều kiểm tra hơn không phải lúc nào cũng tốt hơn.

Cả giám sát và kiểm tra sức khỏe đều được trình bày trong [hướng dẫn riêng](../../how-to-monitor-rabbitmq/monitoring.md).

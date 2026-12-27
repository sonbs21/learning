# Clustering và phân mảnh mạng (Clustering and Network Partitions)

> Nguồn: <https://www.rabbitmq.com/docs/partitions>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

> **Lưu ý (note)**
>
> Hướng dẫn này đã được viết lại đáng kể cho RabbitMQ `4.3.0` và các phiên bản sau.

<a id="introduction"></a>
## Giới thiệu (Introduction)

Trước RabbitMQ `4.3.0`, hướng dẫn này trình bày một khía cạnh cụ thể của [clustering](./07-01-clustering.md): sự cố mạng giữa các node, ảnh hưởng của chúng tới đa số của cluster Raft, và quá trình phục hồi.

Từ RabbitMQ `4.3.0`, một số chi tiết quan trọng đã thay đổi, và hướng dẫn này giờ ngắn hơn nhiều:

 * RabbitMQ giờ chỉ hỗ trợ một kho [metadata](../05-metadata-store/05-00-metadata-store.md): Khepri dựa trên Raft
 * Mnesia đã bị gỡ bỏ
 * Các chiến lược xử lý phân mảnh, cần thiết ở thời Mnesia, cũng đã bị gỡ bỏ

Nghĩa là từ `4.3.0`, mọi tính năng (thành phần) nhân bản chính trong RabbitMQ đều dựa trên Raft:

 * Kho metadata (Khepri)
 * [Quorum queue](../../how-to-use-rabbitmq/03-queues/03-01-quorum-queues.md)
 * Bộ điều phối [stream](../../how-to-use-rabbitmq/04-streams/04-00-streams.md)

Trong [Tanzu RabbitMQ](https://www.rabbitmq.com/commercial-features), JMS queue cũng dựa trên Raft.

Xem tài liệu của từng tính năng để biết mô tả chi tiết hơn về đặc tính phục hồi sau sự cố của nó.

<a id="how-to-spot-network-partitions"></a>
## Cách nhận ra phân mảnh mạng (How to Spot Network Partitions)

Việc mất kết nối và các lần bầu leader Raft được [ghi log](../02-configuration/02-02-logging.md) trên các node bị ảnh hưởng.

`rabbitmq-diagnostics cluster_status` liệt kê các node tới được ở mục các node đang chạy; node không tới được sẽ không có trong danh sách đó.

Để xem trạng thái thành viên (replica) của quorum queue và stream, dùng các [lệnh CLI](../01-cli/01-00-cli.md) sau:

 * `rabbitmq-queues quorum_status <queue>`: leader và các follower của một quorum queue
 * `rabbitmq-streams stream_status <stream>`: leader và các replica của một stream
 * `rabbitmq-diagnostics check_if_node_is_quorum_critical`: cảnh báo nếu tắt node đích khiến quorum queue hoặc stream nào đó không còn đa số online

<a id="effects"></a>
## Ảnh hưởng của phân mảnh tới các tính năng nhân bản (Partition Effects on Replicated Features)

Ngoài [heartbeat ở mức node](../06-networking/06-05-nettick.md), các tính năng dựa trên Raft dùng một [bộ phát hiện sự cố thích ứng](https://github.com/rabbitmq/aten), có thể phát hiện một bên không sẵn sàng sớm hơn nhiều so với cơ chế dựa trên heartbeat, đồng thời ít nhạy hơn với các đợt tăng độ trễ.

Phân mảnh mạng khiến hai node không giao tiếp được với nhau như bình thường. Với các cluster Raft như quorum queue, stream hoặc kho metadata, có ba tình huống chính:

1. Node giữ leader hiện tại của cluster Raft không còn sẵn sàng
2. Node giữ một follower không còn sẵn sàng
3. Node không giữ leader lẫn follower không còn sẵn sàng

### Tình huống 1: leader mất kết nối (Scenario 1: the Leader Disconnects)

Nếu leader hiện tại không còn sẵn sàng, các thành viên còn lại sẽ nhận ra sự cố và kích hoạt bầu leader mới ở phía đa số của phân mảnh: tức nhóm thành viên cluster vẫn liên lạc được với nhau và tạo thành [đa số](../../how-to-use-rabbitmq/03-queues/03-01-quorum-queues.md#quorum-requirements).

Trong khoảng thời gian cluster Raft không có leader, thao tác ghi bị từ chối cho tới khi bầu được leader mới. Với các message đã publish đang chờ [publisher confirm](../../how-to-use-rabbitmq/05-channels-and-reliability/05-02-confirms.md), điều này có thể dẫn tới xác nhận âm (negative acknowledgement).

Thao tác của client trên queue và stream nhân bản bị trì hoãn cho tới khi leader mới được bầu và được biết tới bởi node mà client đang (đã) kết nối. Từ đầu đến cuối, việc này thường mất vài giây, tùy tải của node và mạng.

Leader mới tiếp tục nhận ghi và phục vụ đọc, nhân bản trạng thái của nó (log Raft) tới các follower, gửi publisher confirm như trước sự kiện mất kết nối.

Các message đã giao cho consumer nhưng chưa được [acknowledge](../../how-to-use-rabbitmq/05-channels-and-reliability/05-02-confirms.md#acknowledgement-modes) được đưa lại vào queue và sau đó được leader mới giao lại, nên consumer có thể nhận cùng một message nhiều hơn một lần.

Tính sẵn sàng của việc đọc khác nhau giữa ba thành phần nhân bản.

Một số thao tác đọc của Khepri được phục vụ từ cache cục bộ (đường đi mặc định, nhất quán sau cùng); chúng tiếp tục trên mọi node tới được. Một tập con thao tác Khepri dùng linearizable read, đi qua leader của cluster Raft, bị tạm dừng cho tới khi bầu được leader mới.

Việc giao message của quorum queue luôn đi qua leader, nên consumer của chúng không nhận được message mới trong khoảng thời gian không có leader.

Consumer của stream có thể tiếp tục đọc dữ liệu đã được nhân bản từ bất kỳ replica nào chúng tới được, và không bị ảnh hưởng bởi việc đổi leader.

#### Ảnh hưởng tới quorum queue: publisher (Effects on Quorum Queues: Publishers)

Phần lớn message đã publish không thất bại ngay; chúng được giữ lại và chuyển tiếp tới leader mới khi bầu được.

[Publisher confirm](../../how-to-use-rabbitmq/05-channels-and-reliability/05-02-confirms.md) của các message đó sẽ tới trễ, hoặc bị từ chối bằng `basic.nack` trong một số tình huống. Ứng dụng publish có thể chọn publish lại chúng sau.

#### Ảnh hưởng tới quorum queue: consumer (Effects on Quorum Queues: Consumers)

Các [thao tác acknowledge của consumer](../../how-to-use-rabbitmq/05-channels-and-reliability/05-02-confirms.md) đang chờ (`basic.ack`, `basic.nack`, `basic.reject`) tương tự cũng được đệm và phát lại với leader mới. Điều này cũng áp dụng cho cập nhật link credit của AMQP 1.0.

Việc đăng ký consumer (`basic.consume`, thao tác gắn link của AMQP 1.0) và `basic.get` (consumer kiểu polling) cần một leader tới được và sẽ bị chặn cho tới khi bầu được leader mới, hoặc thất bại do timeout ở phía client nếu việc bầu không hoàn tất kịp.

### Tình huống 2: một follower mất kết nối (Scenario 2: a Follower Disconnects)

Thành viên Raft (replica) kết nối lại sẽ tìm ra leader hiện tại và nhận các mục log còn thiếu từ leader. Trên thực tế, điều này nghĩa là thành viên kết nối lại sẽ cập nhật trạng thái cục bộ của nó theo leader của cluster, với các bảo đảm về nhất quán và an toàn dữ liệu của Raft.

Ở phía đa số, việc đọc tiếp tục bình thường. Ở phía bị mất kết nối, Khepri phục vụ đọc từ cache cục bộ, việc giao message của quorum queue tạm dừng, và consumer của stream vẫn đọc được dữ liệu có sẵn cục bộ.

Khi đã bắt kịp, replica follower tiếp tục hoạt động như trước sự kiện phân mảnh.

### Tình huống 3: một node không phải thành viên mất kết nối (Scenario 3: a Non-Member Disconnects)

Nếu một node không giữ thành viên (replica) nào của quorum queue hoặc stream trở nên không sẵn sàng, việc mất kết nối của nó chỉ ảnh hưởng tới năng lực của cluster, không ảnh hưởng tới an toàn dữ liệu hay tính sẵn sàng nói chung.

Việc đọc từ các quorum queue hoặc stream đó không bị ảnh hưởng. Client gắn với node bị mất kết nối phải kết nối lại tới một node tới được trong cluster.

Khepri luôn có một replica trên mọi node kết nối của cluster, nên tình huống này không áp dụng cho nó.

<a id="recovery"></a>
## Phục hồi sau phân mảnh (Partition Recovery)

Các node bị mất kết nối sẽ thử kết nối lại với các node khác. Việc này có thể mất một thời gian.

Thành viên Raft (replica) kết nối lại sẽ tìm ra leader hiện tại và nhận các mục log còn thiếu từ leader. Trên thực tế, điều này nghĩa là thành viên kết nối lại sẽ cập nhật trạng thái cục bộ của nó bằng dữ liệu mới hơn từ leader của cluster, với các bảo đảm về nhất quán và an toàn dữ liệu của Raft.

Nếu gián đoạn kết nối ngắn, điều này thường có nghĩa là lượng dữ liệu cần chuyển tương đối nhỏ ("nhỏ" tùy theo khối lượng và tốc độ dữ liệu trong cluster).

Với gián đoạn dài hơn, khối lượng dữ liệu có thể đáng kể; trong lúc thành viên quay lại đang bắt kịp, nên coi nó là tạm thời không sẵn sàng. Các node đang bắt kịp như vậy cũng không thể được bầu làm leader của cluster Raft cho tới khi bắt kịp hoàn toàn.

<a id="quorum"></a>
## Raft và yêu cầu đa số cluster online (Raft and the Online Cluster Majority Requirement)

An toàn dữ liệu và khả năng phục hồi dự đoán được của Raft có cái giá về vận hành: đa số thành viên (replica) phải online và tới được ở mọi thời điểm.

Nếu không, các thao tác cần đồng thuận Raft (publish, acknowledge của consumer, cập nhật kho metadata) không tiến triển được, và sẽ hoặc bị giữ lại cho tới khi khôi phục đa số, hoặc thất bại do timeout.

Có thể mô tả khả năng chịu lỗi của các cluster Raft với kích thước khác nhau trong một bảng. Lưu ý bảng này nói về số node của cluster với Khepri, nhưng với quorum queue và stream thì là số replica của chúng (có thể là tập con của mọi node trong cluster).

| Số node của cluster | Số node gặp sự cố chịu được | Chịu được phân mảnh mạng |
| :---: | :---: | :---: |
| 1 | 0 | không áp dụng |
| 2 | 0 | không |
| 3 | 1 | có |
| 4 | 1 | có, nếu một phía có đa số |
| 5 | 2 | có |
| 6 | 2 | có, nếu một phía có đa số |
| 7 | 3 | có |
| 8 | 3 | có, nếu một phía có đa số |
| 9 | 4 | có |

<a id="suspend"></a>
## Phân mảnh do tạm ngưng và tiếp tục (Partitions Caused by Suspend and Resume)

Dù hướng dẫn này nói về phân mảnh "mạng", nói tổng quát hơn, phân mảnh là bất kỳ tình huống nào mà giao tiếp giữa các node khác nhau của cluster bị gián đoạn mà không node nào gặp sự cố.

Ngoài sự cố mạng, việc tạm ngưng và tiếp tục cả một hệ điều hành cũng có thể gây phân mảnh khi thực hiện với các node cluster đang chạy, vì node bị tạm ngưng không coi mình đã gặp sự cố hay thậm chí đã dừng, nhưng các node khác trong cluster thì coi là như vậy.

Lý do phổ biến nhất là máy ảo bị hypervisor tạm ngưng. Một số tính năng ảo hóa như di chuyển VM từ host này sang host khác thường kéo theo việc VM bị tạm ngưng.

Nên xử lý phân mảnh do tạm ngưng và tiếp tục như bất kỳ loại phân mảnh nào khác ảnh hưởng tới một node. Tuy nhiên, nhờ bộ phát hiện sự cố thích ứng, các lần tạm ngưng ngắn có thể được xử lý êm đẹp.

Mọi tính năng dựa trên Raft đều xử lý được các thành viên bị tạm ngưng rồi tiếp tục như vậy, với các bảo đảm an toàn dữ liệu tiêu chuẩn và yêu cầu đa số online để sẵn sàng.

Nhờ việc phục hồi log tăng dần của Raft, các node bị tạm ngưng rồi tiếp tục chỉ phải lấy một phần log, giảm đáng kể khoảng thời gian phục hồi (không sẵn sàng).

<a id="deprecated-rabbitmqconf-keys"></a>
## Các khóa `rabbitmq.conf` đã ngừng khuyến nghị (Deprecated `rabbitmq.conf` Keys)

Để tương thích ngược, các khóa [`rabbitmq.conf`](../02-configuration/02-00-configure.md) sau, liên quan tới cấu hình chiến lược xử lý phân mảnh từ các phiên bản cũ, được chấp nhận nhưng **không có tác dụng**:

* `cluster_partition_handling`
* `cluster_partition_handling.pause_if_all_down.recover`
* `cluster_partition_handling.pause_if_all_down.nodes.$name`

Nên gỡ các khóa này khỏi file cấu hình sớm nhất có thể.

# Quorum queue (Quorum Queues)

> Nguồn: <https://www.rabbitmq.com/docs/quorum-queues>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="overview"></a>
## Tổng quan (Overview)

Quorum queue của RabbitMQ là loại queue hiện đại, hiện thực một queue bền, có nhân bản dựa trên [thuật toán đồng thuận Raft](https://raft.github.io/). Nên coi nó là lựa chọn mặc định khi cần queue có nhân bản và tính sẵn sàng cao.

Quorum queue được thiết kế cho an toàn dữ liệu, cùng khả năng bầu leader nhanh và tin cậy, giúp bảo đảm tính sẵn sàng cao ngay cả khi nâng cấp hoặc có biến động khác.

Một số [trường hợp sử dụng](#use-cases) hợp với quorum queue hơn những trường hợp khác, và cần biết điều này khi thiết kế hệ thống.

Có một số [khác biệt về hành vi](#behaviour) so với classic queue, cùng một số [hạn chế](#feature-comparison) cần cân nhắc khi chuyển đổi ứng dụng đang dùng classic queue.

Một số tính năng mới chỉ có ở quorum queue, như [xử lý poison message](#poison-message-handling), [dead-letter kiểu at-least-once](#activating-at-least-once-dead-lettering), [thử lại có trì hoãn](#delayed-retry), [consumer timeout](#consumer-timeout), và khả năng thêm annotation cho message bằng kết quả `modified` khi dùng [AMQP](../07-protocols/07-01-amqp.md).

Quorum queue và [stream](../04-streams/04-00-streams.md) là hai cấu trúc dữ liệu có nhân bản hiện có. Tính năng mirror cho classic queue đã bị gỡ bỏ từ RabbitMQ 4.0.

<a id="toc"></a>
## Các chủ đề được trình bày (Topics Covered)

Tài liệu này trình bày:

- Các [trường hợp sử dụng](#use-cases) chính của quorum queue và khi nào không nên dùng
- [Quorum queue khác gì](#feature-comparison) classic queue
- Cách [khai báo quorum queue](#usage)
- Các chủ đề về [nhân bản](#replication): [quản lý thành viên](#member-management), [cân bằng lại leader](#member-rebalancing), số thành viên tối ưu, v.v.
- Những bảo đảm của quorum queue về [xử lý lỗi leader](#leader-election), [an toàn dữ liệu](#data-safety) và [tính sẵn sàng](#availability)
- Đặt thành viên [theo availability zone](#az-aware-placement)
- [Điều hòa thành viên](#member-reconciliation) liên tục
- Các tính năng [dead-letter](#dead-lettering) bổ sung mà quorum queue hỗ trợ
- [Độ ưu tiên message nghiêm ngặt](#priorities) cho thứ tự và việc giao message
- [Consumer timeout](#consumer-timeout) để xử lý consumer chậm hoặc bị treo
- [Message trì hoãn](#delayed-messages) và [message hoãn xử lý](#deferred-messages)
- Cơ chế [thử lại có trì hoãn](#delayed-retry) để giao lại message với thời gian chờ tăng dần
- [Mức dùng bộ nhớ và đĩa](#resource-use) của quorum queue
- Đặc tính [hiệu năng](#performance) của quorum queue
- [Tinh chỉnh hiệu năng](#performance-tuning) để quorum queue hoạt động tối ưu
- [Xử lý poison message](#poison-message-handling) (bảo vệ khỏi vòng lặp lỗi rồi giao lại)
- [Chuyển đổi từ mirrored classic queue](#migrate-from-cmqs)
- Các tùy chọn nới lỏng [tính tương đương của thuộc tính](#relaxed-property-equivalence)
- [Các thiết lập cấu hình được](#configuration) của quorum queue

và nhiều nội dung khác.

Hiểu biết chung về [clustering của RabbitMQ](../../how-to-manage-rabbitmq/07-clustering/07-01-clustering.md) sẽ có ích khi tìm hiểu về quorum queue.

<a id="what-is-quorum"></a>
## Quorum là gì? (What is a Quorum?)

[Quorum](https://en.wikipedia.org/wiki/Quorum_(distributed_computing)) trong hệ thống phân tán có thể định nghĩa là sự đồng thuận giữa đa số thành viên (`(N/2)+1`, trong đó `N` là tổng số thành viên tham gia hệ thống).

Áp dụng vào việc nhân bản queue trong [cluster](../../how-to-manage-rabbitmq/07-clustering/07-01-clustering.md) RabbitMQ, nó nghĩa là đa số thành viên của queue (leader và follower) đồng ý về trạng thái chính xác của queue và nội dung của nó.

<a id="use-cases"></a>
## Trường hợp sử dụng (Use Cases)

Quorum queue *không* được thiết kế cho mọi trường hợp cần queue.

Quorum queue dành cho những topology mà queue thường tồn tại lâu dài, cần tính sẵn sàng cao và đóng vai trò thiết yếu với một số phần trong kiến trúc ứng dụng.

Ví dụ phù hợp là đơn hàng đến trong hệ thống bán hàng, hoặc phiếu bầu trong hệ thống bầu cử, nơi việc mất message có thể ảnh hưởng đáng kể tới tính đúng đắn và hoạt động của cả hệ thống.

Bảng giá chứng khoán, hệ thống nhắn tin tức thời và reply queue cho RPC ít hưởng lợi, hoặc không hưởng lợi gì, từ quorum queue.

Với trường hợp cần nhân bản và đọc lặp lại được (ví dụ thông báo kiểu fan-out), [stream](../04-streams/04-00-streams.md) có thể là lựa chọn tốt hơn quorum queue.

Không có giới hạn cứng về số quorum queue mà một hệ thống chịu được. Tuy nhiên, nếu cần hơn khoảng 5000 quorum queue, nên xem lại topology và xem có thể thay một số quorum queue bằng classic queue hoặc stream hay không.

Luôn nên kiểm thử việc nâng cấp và kiểm thử lỗi, bất kể hệ thống có bao nhiêu quorum queue.

Publisher nên [dùng publisher confirm](../01-publishing-messages/01-00-publishers.md#data-safety), vì đó là cách client tương tác với hệ thống đồng thuận của quorum queue. Publisher confirm [chỉ được gửi](../05-channels-and-reliability/05-02-confirms.md#when-publishes-are-confirmed) khi message đã được nhân bản thành công tới một quorum thành viên và được coi là "an toàn" trong phạm vi queue.

Consumer nên dùng [acknowledgement thủ công](../05-channels-and-reliability/05-02-confirms.md) để bảo đảm message không được xử lý thành công sẽ trở lại queue cho consumer khác thử lại.

#### Khi nào không nên dùng quorum queue (When Not to Use Quorum Queues)

Trong một số trường hợp không nên dùng quorum queue, thường là:

- Queue tạm thời: queue transient hoặc exclusive, queue có tần suất khai báo và xóa cao
- Cần độ trễ thấp nhất có thể: thuật toán đồng thuận bên dưới vốn có độ trễ cao hơn do các tính năng an toàn dữ liệu
- Khi an toàn dữ liệu không phải ưu tiên (ví dụ ứng dụng không dùng [acknowledgement thủ công và publisher confirm](../05-channels-and-reliability/05-02-confirms.md))
- Queue tồn đọng rất dài (từ 5 triệu message trở lên) ([stream](../04-streams/04-00-streams.md) có lẽ phù hợp hơn)
- Fanout lớn ([stream](../04-streams/04-00-streams.md) có lẽ phù hợp hơn)

## Tính năng (Features)

Quorum queue có phần lớn nền tảng giống các loại [queue](./03-00-queues.md) khác.

<a id="feature-comparison"></a>
### So sánh với classic queue (Comparison with Classic Queues)

Các thao tác sau hoạt động giống nhau ở quorum queue và classic queue:

- Tiêu thụ, đăng ký consumer
- [Acknowledgement của consumer](../05-channels-and-reliability/05-02-confirms.md) (trừ [QoS và prefetch](#global-qos) toàn cục)
- Hủy consumer
- Purge
- Xóa

Một số thao tác có khác biệt nhỏ:

- [Khai báo](#declaring)
- Đặt prefetch cho consumer

<a id="feature-matrix"></a>
### Bảng tính năng (Feature Matrix)

| Tính năng | Classic queue | Quorum queue |
| :-------- | :------- | ------ |
| [Queue không bền](./03-00-queues.md) | có | không |
| Nhân bản message | không | có |
| [Tính exclusive](./03-00-queues.md) | có | không |
| Lưu bền theo từng message | theo từng message | luôn luôn |
| Thay đổi thành viên | không | [bán tự động](#member-reconciliation) |
| [TTL của message](./03-03-ttl.md) | có | có |
| [TTL của queue](./03-03-ttl.md#queue-ttl) | có | một phần (không gia hạn khi khai báo lại queue) |
| [Giới hạn độ dài queue](./03-04-maxlength.md) | có | có (trừ `x-overflow`: `reject-publish-dlx`) |
| Giữ message trong bộ nhớ | xem [Classic Queues](./03-02-classic-queues.md#memory) | không bao giờ (xem [Mức dùng tài nguyên](#resource-use)) |
| [Độ ưu tiên của message](./03-07-priority.md) | có | [có, nghiêm ngặt](#priorities) |
| [Single Active Consumer](../02-consuming-messages/02-00-consumers.md#single-active-consumer) | có | có |
| [Consumer độc quyền](../02-consuming-messages/02-00-consumers.md#exclusivity) | có | không (dùng [Single Active Consumer](../02-consuming-messages/02-00-consumers.md#single-active-consumer)) |
| [Độ ưu tiên của consumer](../02-consuming-messages/02-03-consumer-priority.md) | có | có |
| [Dead letter exchange](./03-06-dlx.md) | có | có |
| Tuân theo [policy](../../how-to-manage-rabbitmq/04-policies-and-parameters/04-01-policies.md) | có | có (xem [Hỗ trợ policy](#policy-support)) |
| Xử lý poison message | không | có |
| [Consumer timeout](#consumer-timeout) | không | có |
| [Thử lại có trì hoãn](#delayed-retry) | không | có |
| [Queue do server đặt tên](./03-00-queues.md#server-named-queues) | có | không |

Với nhiều khối lượng công việc, quorum queue hiện đại còn cho [thông lượng cao hơn và độ trễ ít dao động hơn](https://www.rabbitmq.com/blog/2022/05/16/rabbitmq-3.10-performance-improvements).

### TTL của queue và của message (Queue and Per-Message TTL)

Quorum queue hỗ trợ cả [TTL của queue](./03-03-ttl.md#queue-ttl) và TTL của message (gồm [TTL của message theo từng queue](./03-03-ttl.md#per-queue-message-ttl) và [TTL của từng message do publisher đặt](./03-03-ttl.md#per-message-ttl-in-publishers)). Khi dùng bất kỳ dạng TTL nào của message, mỗi message tốn thêm 16 byte bộ nhớ.

### Giới hạn độ dài (Length Limit)

Quorum queue hỗ trợ [giới hạn độ dài queue](./03-04-maxlength.md).

Hành vi khi tràn `drop-head` và `reject-publish` được hỗ trợ, nhưng `reject-publish-dlx` thì không, vì quorum queue được hiện thực theo cách khác classic queue.

Cách hiện thực hiện tại của `reject-publish` không thực thi giới hạn một cách nghiêm ngặt, và cho phép quorum queue vượt giới hạn ít nhất một message. Vì vậy cần thận trọng khi cần giới hạn chính xác.

Khi quorum queue chạm giới hạn max-length và có cấu hình `reject-publish`, nó thông báo cho từng channel đang publish; từ lúc đó channel từ chối mọi message và trả về cho client. Nghĩa là quorum queue có thể vượt giới hạn một số ít message, vì có thể có message đang trên đường trong lúc các channel được thông báo. Số message nhận thêm tùy thuộc vào số message đang trên đường lúc đó.

<a id="dead-lettering"></a>
#### Dead-letter (Dead Lettering)

Quorum queue hỗ trợ [dead-letter qua dead letter exchange](./03-06-dlx.md) (DLX).

Trước đây, dùng DLX trong môi trường cluster không [an toàn](./03-06-dlx.md#safety).

Quorum queue hỗ trợ một dạng dead-letter an toàn hơn, dùng bảo đảm `at-least-once` khi chuyển message giữa các queue (với các hạn chế và lưu ý nêu bên dưới).

Điều này được thực hiện nhờ một tiến trình consumer dead-letter đặc biệt bên trong. Nó hoạt động tương tự consumer thông thường dùng acknowledgement thủ công, chỉ khác là nó chỉ tiêu thụ những message đã bị dead-letter.

Nghĩa là quorum queue nguồn giữ các message bị dead-letter cho tới khi chúng được ack. Consumer bên trong tiêu thụ các message này và publish chúng tới (các) queue đích bằng publisher confirm. Nó chỉ ack khi đã nhận publisher confirm, nhờ đó có bảo đảm `at-least-once`.

`at-most-once` vẫn là chiến lược dead-letter mặc định của quorum queue. Nó hữu ích khi message bị dead-letter chủ yếu mang tính thông tin và việc mất chúng khi chuyển giữa các queue không quá quan trọng, hoặc khi ràng buộc về cấu hình overflow nêu bên dưới không phù hợp.

<a id="activating-at-least-once-dead-lettering"></a>
##### Bật dead-letter kiểu at-least-once (Activating at-least-once Dead-Lettering)

Để bật dead-letter kiểu `at-least-once` cho một quorum queue nguồn, điều chỉnh [policy bật dead-letter](./03-06-dlx.md) như sau:

- Đặt `dead-letter-strategy` là `at-least-once` (mặc định là `at-most-once`).
- Đặt `overflow` là `reject-publish` (mặc định là `drop-head`).
- Cấu hình `dead-letter-exchange`
- Bật [feature flag](https://www.rabbitmq.com/docs/feature-flags) `stream_queue` nếu chưa bật

Nên cấu hình thêm `max-length` hoặc `max-length-bytes` để tránh message dồn lại quá nhiều trong quorum queue nguồn (xem các lưu ý bên dưới).

Có thể cấu hình thêm `dead-letter-routing-key`.

#### Hạn chế (Limitations)

Dead-letter kiểu `at-least-once` không hoạt động với chiến lược overflow mặc định `drop-head`, ngay cả khi không đặt giới hạn độ dài queue. Vì vậy, nếu cấu hình `drop-head`, dead-letter sẽ quay về `at-most-once`. Hãy dùng chiến lược overflow `reject-publish`.

#### Lưu ý (Caveats)

Dead-letter kiểu `at-least-once` cần nhiều tài nguyên hệ thống hơn, như bộ nhớ và CPU. Vì vậy, chỉ bật nó khi không được phép mất message bị dead-letter.

Bảo đảm `at-least-once` kéo theo một số trường hợp lỗi riêng cần xử lý. Vì message bị dead-letter nay được quorum queue nguồn giữ lại cho tới khi (các) queue đích nhận an toàn, chúng phải được tính vào giới hạn tài nguyên của queue, như giới hạn độ dài tối đa, để queue có thể từ chối nhận thêm message cho tới khi một số message được xóa. Về lý thuyết, khi đó queue có thể *chỉ* chứa message bị dead-letter, chẳng hạn khi queue đích không nhận được message trong thời gian dài và các consumer thông thường đã tiêu thụ hầu hết message.

Message bị dead-letter được coi là còn "sống" cho tới khi được (các) queue đích xác nhận.

Có một số trường hợp message bị dead-letter không được xóa khỏi queue nguồn kịp thời:

- Dead letter exchange đã cấu hình không tồn tại.
- Message không định tuyến được tới queue nào (tương đương thuộc tính `mandatory` của message).
- Một trong các queue đích không xác nhận đã nhận message. Điều này có thể xảy ra khi queue đích không khả dụng hoặc từ chối message (ví dụ do vượt giới hạn độ dài queue).

Tiến trình consumer dead-letter sẽ thử lại định kỳ nếu xảy ra một trong các tình huống trên, nên có khả năng xuất hiện message trùng lặp ở (các) queue đích của DLX.

Mỗi quorum queue có bật dead-letter `at-least-once` sẽ có một tiến trình consumer dead-letter bên trong, nằm trên node leader của quorum queue. Nó giữ body của mọi message bị dead-letter trong bộ nhớ. Nó dùng prefetch 32 message để giới hạn số body giữ trong bộ nhớ khi chưa nhận được confirm từ các queue đích.

Nếu cần thông lượng dead-letter cao (hàng nghìn message mỗi giây), có thể tăng prefetch này bằng thiết lập `dead_letter_worker_consumer_prefetch` trong phần `rabbit` của [file cấu hình nâng cao](../../how-to-manage-rabbitmq/02-configuration/02-00-configure.md#advanced-config-file).

Với một quorum queue nguồn, có thể chuyển đổi động chiến lược dead-letter từ `at-most-once` sang `at-least-once` và ngược lại. Nếu chiến lược được đổi trực tiếp từ `at-least-once` sang `at-most-once`, hoặc gián tiếp, ví dụ bằng cách đổi overflow từ `reject-publish` sang `drop-head`, mọi message bị dead-letter chưa được tất cả queue đích xác nhận sẽ bị xóa.

Message publish tới quorum queue nguồn được lưu bền trên đĩa bất kể delivery mode (transient hay persistent). Tuy nhiên, message bị quorum queue nguồn dead-letter sẽ giữ delivery mode ban đầu. Nghĩa là nếu muốn message bị dead-letter trong queue đích tồn tại qua lần khởi động lại broker, queue đích phải durable và delivery mode của message phải là persistent khi publish tới quorum queue nguồn.

### Độ ưu tiên của consumer (Consumer Priorities)

Quorum queue hỗ trợ [độ ưu tiên của consumer](../02-consuming-messages/02-03-consumer-priority.md).

<a id="priorities"></a>
### Độ ưu tiên của message (Message Priorities)

> **Quan trọng (important)**
>
> Hỗ trợ độ ưu tiên message nghiêm ngặt cho quorum queue có từ RabbitMQ 4.3.

Từ RabbitMQ 4.3, quorum queue hỗ trợ độ ưu tiên nghiêm ngặt với 32 mức (0-31): message ưu tiên cao được gửi trước message ưu tiên thấp, tùy theo [prefetch](../05-channels-and-reliability/05-02-confirms.md#channel-qos-prefetch) của consumer và ngoại lệ về [message bị trả lại](#returned-messages) mô tả bên dưới. Các phiên bản trước ánh xạ độ ưu tiên vào hai nhóm nội bộ (thường và cao) với tỉ lệ gửi 2:1.

Độ ưu tiên bị giới hạn trong khoảng 0-31. Message không có thuộc tính `priority` được coi là có độ ưu tiên 4 (classic queue mặc định là 0).

#### Độ ưu tiên luôn được bật (Priorities Are Always Enabled)

Quorum queue luôn có đủ khoảng ưu tiên 0-31. Không có đối số nào để bật: `x-max-priority` chỉ áp dụng cho classic queue và bị quorum queue bỏ qua.

Với Java client:

```java
Channel ch = ...;
Map<String, Object> args = new HashMap<String, Object>();
// quorum queues always support priorities; no extra argument needed
args.put("x-queue-type", "quorum");
ch.queueDeclare("my-quorum-queue", true, false, false, args);
```

Publisher đặt độ ưu tiên của message giống như với classic queue: qua trường `priority` của `basic.properties`, số lớn hơn nghĩa là ưu tiên cao hơn.

#### Số message theo từng mức ưu tiên (Per-Priority Message Counts)

Mỗi mức ưu tiên có số đếm message riêng, hiển thị trong Management UI. Nhờ đó người vận hành theo dõi được độ sâu của queue theo từng mức ưu tiên và bảo đảm message ưu tiên cao không bị kẹt sau message ưu tiên thấp.

<a id="returned-messages"></a>
#### Giao lại message bị trả lại (Redelivery of Returned Messages)

Khi message bị trả lại queue (qua `reject`, `nack` hoặc `modify`), nó không giữ độ ưu tiên ban đầu. Thay vào đó, nó được thêm vào hàng đợi các message bị trả lại và được đưa lại vào queue theo đúng thứ tự trả lại, bất kể độ ưu tiên.

#### Hết hạn message có xét độ ưu tiên (Priority-Aware Message Expiration)

Việc quét message hết hạn (TTL) chạy trên mọi mức ưu tiên, bảo đảm message hết hạn theo đúng thứ tự bất kể mức ưu tiên. Với mỗi mức, việc quét chỉ xử lý message cho tới khi gặp message đầu tiên chưa hết hạn. Nhờ vậy message ưu tiên thấp không cản trở việc hết hạn của message ưu tiên cao đã vượt TTL.

<a id="consumer-timeout"></a>
### Consumer timeout (Consumer Timeout)

> **Quan trọng (important)**
>
> Hỗ trợ consumer timeout cho quorum queue có từ RabbitMQ 4.3.

Quorum queue hỗ trợ consumer timeout cấu hình được để xử lý consumer chậm hoặc bị treo. Khi consumer giữ message chưa được ack lâu hơn thời gian chờ đã cấu hình, message tự động được trả lại queue và có thể giao lại cho consumer khác.

#### Cách hoạt động (How It Works)

Khi consumer timeout xảy ra:

1. **Với client AMQP 1.0**: broker báo kết quả `released` cho các message hết thời gian chờ bằng performative `disposition`. Link vẫn được gắn. Consumer phải settle các message đó trước khi nhận thêm message.

2. **Với client AMQP 0.9.1**: consumer bị hủy (nếu client hỗ trợ capability `consumer_cancel_notify`); nếu không, channel bị đóng với lỗi `precondition_failed`. Trong cả hai trường hợp, message được trả lại queue để giao lại.

3. **Với client MQTT**: subscription của consumer bị kết thúc và message được trả lại queue.

Cách xử lý nhẹ nhàng này (đặc biệt với AMQP 1.0) tin cậy hơn và giảm việc connection đóng/mở liên tục so với việc cưỡng ép đóng link.

#### Các tùy chọn cấu hình (Configuration Options)

Có thể cấu hình consumer timeout ở cấp consumer, cấp queue hoặc toàn cục:

##### Thuộc tính attach của consumer (AMQP 1.0) (Consumer Attach Property (AMQP 1.0))

```
rabbitmq:consumer-timeout
```

##### Đối số của consumer (AMQP 0.9.1) (Consumer Argument (AMQP 0.9.1))

```
x-consumer-timeout
```

Đặt khi tạo consumer để thời gian chờ chỉ áp dụng cho consumer đó.

##### Đối số của queue (Queue Argument)

```
x-consumer-timeout
```

Đặt khi khai báo queue để áp dụng cho mọi consumer của queue đó.

##### Khóa policy (Policy Key)

```
consumer-timeout
```

Áp dụng consumer timeout cho mọi queue khớp với mẫu.

##### Thiết lập toàn cục (Global Setting)

Trong `rabbitmq.conf`:

```ini
consumer_timeout = 1800000
```

Giá trị thời gian chờ tính bằng mili giây.

#### Thời gian chờ khi node của consumer mất kết nối (Disconnected Consumer Node Timeout)

Khi node của consumer không truy cập được do phân vùng mạng, quorum queue chờ một khoảng thời gian cấu hình được rồi mới trả lại các message mà consumer đó đang giữ. Điều này do thiết lập `consumer_disconnected_timeout` điều khiển:

##### Khóa policy (Policy Key)

```
consumer-disconnected-timeout
```

##### Thiết lập toàn cục (Global Setting)

Trong `rabbitmq.conf`:

```ini
consumer_disconnected_timeout = 60000
```

Mặc định là 60 giây (60000 mili giây).

##### Đối số của queue (Queue Argument)

```
x-consumer-disconnected-timeout
```

#### Management UI và giám sát (Management UI and Monitoring)

Management UI hiển thị:

- Trạng thái consumer timeout của từng link gửi đi (tô vàng khi đang có hiệu lực)
- Trạng thái consumer mất kết nối
- Các tooltip giải thích tính năng consumer timeout

Cảnh báo được ghi log khi xảy ra consumer timeout, gồm:

- Tên connection
- Tên và handle của link
- Container ID của AMQP
- Tên queue

<a id="delayed-messages"></a>
### Message trì hoãn (Delayed Messages)

Từ RabbitMQ 4.4, publisher có thể trì hoãn việc giao một message bằng cách đặt `x-opt-delivery-time` là một Unix timestamp trong tương lai, tính bằng mili giây:

Với AMQP 1.0, đặt một message annotation kiểu `timestamp` hoặc một giá trị số nguyên tương đương, như `long`.

Ví dụ, với [RabbitMQ AMQP 1.0 Java client](https://rabbitmq.github.io/rabbitmq-amqp-java-client/stable/htmlsingle/):

```java
long deliveryTime = Instant.now().plus(Duration.ofMinutes(15)).toEpochMilli();
Message message = publisher.message(body).annotation("x-opt-delivery-time", deliveryTime);
publisher.publish(message, context -> { /* handle confirmation */ });
```

Với AMQP 0-9-1, đặt header `x-opt-delivery-time` là một `long` (`Long` trong Java).

Việc định tuyến và nhân bản diễn ra ngay lập tức. Queue xác nhận message khi nó đã được nhân bản an toàn, nhưng chỉ cho consumer nhận vào thời điểm đã định. Không cần plugin hay đối số queue nào. Message trì hoãn được tính vào giới hạn độ dài queue.

<a id="deferred-messages"></a>
### Message hoãn xử lý (Deferred Messages)

Từ RabbitMQ 4.4, consumer AMQP 1.0 có thể hoãn xử lý một message cho tới khi một điều kiện tiên quyết sẵn sàng, rồi chủ động lấy lại nó bằng token. Để hoãn một message, settle lần giao của nó với kết quả `modified`, đặt cả hai mục sau trong trường `message-annotations`:

- `x-opt-deferral-token`: chuỗi dài tối đa 256 byte UTF-8, do ứng dụng chọn
- `x-opt-delivery-time`: hạn chót giao trong tương lai, tính bằng mili giây kể từ Unix epoch

Bất kỳ consumer nào của queue cũng có thể lấy message trước hạn chót bằng cách gửi performative [`flow`](https://docs.oasis-open.org/amqp/core/v1.0/os/amqp-core-transport-v1.0-os.html#type-flow) với [thuộc tính trạng thái link](../07-protocols/07-01-amqp.md#link-state-properties) `rabbitmq:deferral-tokens` là một mảng chuỗi. Message được lấy lại sẽ được giao trước các message đang tồn đọng, tùy theo link credit còn lại. Nếu một token khớp nhiều message, chúng được giao từ cũ nhất trước. Khi tới hạn chót, message chưa ai lấy sẽ lại có sẵn cho mọi consumer.

Với [RabbitMQ AMQP 1.0 Java client](https://rabbitmq.github.io/rabbitmq-amqp-java-client/stable/htmlsingle/) từ 1.7.0 trở lên, handler message có thể hoãn một lần giao:

```java
// In the message handler, when a prerequisite for order-42 is missing:
context.defer("order-42", Duration.ofHours(1));
```

Khi điều kiện tiên quyết đã sẵn sàng, yêu cầu message trên một consumer đang mở:

```java
consumer.claimDeferred("order-42");
```

Xử lý message lấy lại được và settle nó với kết quả `accepted` (`context.accept()`). Message hoãn xử lý được nhân bản và tính vào giới hạn độ dài queue. Sau khi khôi phục connection, hãy gửi lại các yêu cầu lấy message còn dang dở.

<a id="delayed-retry"></a>
### Thử lại có trì hoãn (Delayed Retry)

> **Quan trọng (important)**
>
> Hỗ trợ thử lại có trì hoãn cho quorum queue có từ RabbitMQ 4.3.

Quorum queue hỗ trợ thử lại có trì hoãn cấu hình được, với thời gian chờ tăng tuyến tính, cho các message bị trả lại queue. Khi message bị consumer reject, nack hoặc modify, nó có thể được giữ ở trạng thái trì hoãn trước khi có thể giao lại. Điều này giúp tránh các vòng lặp thử lại quá nhanh và hiện thực chiến lược tăng thời gian chờ tuyến tính.

#### Cách hoạt động (How It Works)

Khi message bị trả lại và có bật thử lại có trì hoãn, message được giữ trong một hàng đợi trì hoãn, sắp theo thời điểm nó sẵn sàng. Thời gian trì hoãn được tính theo số lần giao (delivery count) của message:

```
delay = min(min_delay * delivery_count, max_delay)
```

Ví dụ, với `min_delay=1000ms` và `max_delay=30000ms`:

- Lần trả lại thứ nhất: trì hoãn 1000ms
- Lần trả lại thứ hai: trì hoãn 2000ms
- Lần trả lại thứ ba: trì hoãn 3000ms
- Từ lần trả lại thứ tư trở đi: trì hoãn 30000ms (giới hạn ở max_delay)

> *Ghi chú của người dịch:* dòng cuối giữ theo trang gốc, nhưng không khớp với công thức ở trên. Theo công thức, lần thứ tư là 4000ms, và phải tới lần thứ 30 mới chạm mức 30000ms.

Lưu ý: `delivery-count` của message *chỉ* tăng khi có lỗi (session/channel bị crash, và khi dùng kết quả `modified` với delivery_failed=true). Nghĩa là không phải kiểu trả lại nào cũng khiến message bị trì hoãn lâu hơn mức tối thiểu.

#### Các tùy chọn cấu hình (Configuration Options)

Có thể cấu hình thử lại có trì hoãn bằng đối số của queue (lúc khai báo), policy của queue, hoặc cả hai.

##### Đối số của queue (Queue Arguments)

Có thể đặt đối số khi khai báo queue bằng AMQP 0.9.1:

- `x-delayed-retry-type` - Kiểu thử lại: `disabled`, `all`, `failed` hoặc `returned` (mặc định: `disabled`)
- `x-delayed-retry-min` - Thời gian trì hoãn tối thiểu, tính bằng mili giây (bắt buộc nếu bật)
- `x-delayed-retry-max` - Thời gian trì hoãn tối đa, tính bằng mili giây (tùy chọn)

##### Khóa policy (Policy Keys)

Policy giúp cấu hình thử lại có trì hoãn cho nhiều queue:

- `delayed-retry-type` - Kiểu thử lại: `disabled`, `all`, `failed` hoặc `returned`
- `delayed-retry-min` - Thời gian trì hoãn tối thiểu, tính bằng mili giây
- `delayed-retry-max` - Thời gian trì hoãn tối đa, tính bằng mili giây

##### Các kiểu thử lại (Retry Types)

- `disabled` - Không áp dụng thử lại có trì hoãn (mặc định)
- `all` - Mọi message bị trả lại đều bị trì hoãn, bất kể delivery count có tăng hay không
- `failed` - Chỉ trì hoãn message có `delivery-count` tăng (ví dụ qua `reject`, AMQP 1.0 `modify` với `delivery_failed=true`, hoặc channel kết thúc khi còn message chưa xử lý)
- `returned` - Chỉ trì hoãn message có `delivery-count` không tăng (ví dụ qua `nack` hoặc AMQP 1.0 `modify` với `delivery_failed=false`)

#### Ví dụ cấu hình (Example Configuration)

**bash**

```bash
rabbitmqctl set_policy qq-delayed-retry \
    "^critical\." \
    '{"delayed-retry-type": "all", "delayed-retry-min": 1000, "delayed-retry-max": 30000}' \
    --priority 10 \
    --apply-to "quorum_queues"
```

**HTTP API**

```ini
PUT /api/policies/%2f/qq-delayed-retry
{"pattern": "^critical\.",
 "definition": {
   "delayed-retry-type": "all",
   "delayed-retry-min": 1000,
   "delayed-retry-max": 30000
 },
 "priority": 10,
 "apply-to": "quorum_queues"}
```

**Management UI**

1. Vào `Admin` > `Policies` > `Add / update a policy`
2. Nhập tên policy, mẫu, và chọn `quorum_queues` làm loại áp dụng (apply-to)
3. Thêm các đối số của policy:
   - `delayed-retry-type` = `all`
   - `delayed-retry-min` = `1000`
   - `delayed-retry-max` = `30000`
4. Bấm `Add policy`

#### Tính năng nâng cao (Advanced Features)

<a id="explicit-delivery-time"></a>
##### Thời điểm giao tường minh (Explicit Delivery Time)

Consumer AMQP 1.0 có thể đặt `x-opt-delivery-time` trong trường `message-annotations` của kết quả `modified` để yêu cầu giao lại vào một Unix timestamp trong tương lai, tính bằng mili giây. Giá trị này được ưu tiên hơn thời gian trì hoãn tuyến tính đã tính. Publisher cũng có thể đặt message annotation này để [trì hoãn lần giao đầu tiên](#delayed-messages).

#### Management UI và giám sát (Management UI and Monitoring)

Cấu hình thử lại có trì hoãn, số message hoãn xử lý và trạng thái thử lại được hiển thị trong Management UI, cho phép người vận hành:

- Xem cấu hình thử lại có trì hoãn của từng queue
- Theo dõi số message bị trì hoãn của mỗi queue
- Nhận ra queue có message bị trì hoãn quá nhiều

<a id="poison-message-handling"></a>
## Xử lý poison message (Poison Message Handling)

Quorum queue hỗ trợ xử lý [poison message](https://en.wikipedia.org/wiki/Poison_message), tức những message khiến consumer liên tục đưa chúng lại vào queue (có thể do consumer bị lỗi), nên không bao giờ được tiêu thụ trọn vẹn và [ack dương](../05-channels-and-reliability/05-02-confirms.md) để RabbitMQ đánh dấu xóa.

Quorum queue theo dõi số lần giao (lại) không thành công và thể hiện nó trong header "x-delivery-count" đi kèm mọi message được giao lại.

Từ RabbitMQ 4.3, giới hạn số lần giao dựa trên `delivery-count` thay vì `acquired-count`. Nghĩa là nay có thể chủ động trả lại message không giới hạn số lần (qua `nack` hoặc AMQP 1.0 `modify` với `delivery_failed=false`) mà không tính vào giới hạn số lần giao. Header `x-acquired-count` được thêm vào để theo dõi số lần message được consumer nhận, bên cạnh `x-delivery-count` theo dõi số lần giao thực sự thất bại.

> **Quan trọng (important)**
>
> Ứng dụng nâng cấp từ RabbitMQ 4.2 trở về trước nên xem lại cách dùng `basic.nack`. Trước 4.3, message đưa lại vào queue bằng `basic.nack` được tính vào giới hạn số lần giao. Từ 4.3 thì không.
>
> Consumer dùng `basic.nack` với cờ `requeue` là `true` và dựa vào giới hạn số lần giao để dead-letter poison message nên chuyển sang `basic.reject`. Nếu không, những message đó có thể bị giao lại vô hạn. Xem [`basic.reject` và `basic.nack`](../02-consuming-messages/02-04-nack.md#reject-vs-nack).

> **Mẹo (tip)**
>
> `x-acquired-count` là header được khuyến nghị để theo dõi số lần message được gán cho consumer. Nó cho thông tin chính xác hơn về số lần message có thể đã được consumer nhìn thấy. Lưu ý rằng bộ đếm này tăng khi message được *gán* cho consumer. Điều đó không có nghĩa là consumer đã thực sự thấy message.

> **Quan trọng (important)**
>
> Khi message bị giao lại nhiều lần hơn giới hạn, nó sẽ bị loại bỏ (xóa) hoặc [dead-letter](./03-06-dlx.md) (nếu có cấu hình DLX).
>
> Với consumer có [prefetch](../05-channels-and-reliability/05-02-confirms.md#channel-qos-prefetch) lớn hơn 1, cơ chế này có thể loại bỏ mọi message đang chờ ack, nếu tất cả chúng bị đưa lại vào queue cùng nhau nhiều lần, chẳng hạn do instance ứng dụng consumer bị lỗi.

Nên cấu hình dead-letter dưới dạng nào đó cho mọi quorum queue, để bảo đảm message không vô tình bị loại bỏ và mất. Dùng một [stream](../04-streams/04-00-streams.md) duy nhất cho một policy dead-letter có độ ưu tiên thấp là cách tốt, ít tốn tài nguyên, để giữ lại message bị loại trong một thời gian.

> **Quan trọng (important)**
>
> Từ RabbitMQ 4.0, giới hạn số lần giao của quorum queue mặc định là 20.
>
> Có thể khôi phục hành vi không giới hạn của thời 3.13.x bằng cách đặt [đối số tùy chọn của queue](./03-00-queues.md#optional-arguments) `x-delivery-limit=-1` khi khai báo queue.
>
> Việc này *không* được khuyến nghị.

<a id="when-is-delivery-count-incremented"></a>
### Khi nào delivery count tăng? (When is delivery count incremented?)

| Nguyên nhân | `acquired-count` tăng | `delivery-count` tăng (lần giao *thất bại*) |
| :--- | :---: | :---: |
| Disposition **AMQP 1.0 `released`** | ✅ | ❌ |
| Disposition **AMQP 1.0 `rejected`** | ✅ | ✅ |
| Disposition **AMQP 1.0 `modified`** với `delivery-failed=false` | ✅ | ❌ |
| Disposition **AMQP 1.0 `modified`** với `delivery-failed=true` | ✅ | ✅ |
| **AMQP 0.9.1 `basic.nack`** | ✅ | ❌ |
| **AMQP 0.9.1 `basic.reject`** | ✅ | ✅ |
| **Client crash / mất connection** | ✅ | ✅ |
| **Phân vùng mạng trong cluster** (node của consumer bị nghi đã ngừng hoạt động) | ✅ | ❌ |
| **Consumer timeout** (consumer không ack kịp) | ✅ | ❌ |

<a id="poison-message-handling-configuring-limit"></a>
### Cấu hình giới hạn (Configuring the Limit)

Có thể đặt giới hạn số lần giao cho queue bằng đối số `delivery-limit` của [policy](../../how-to-manage-rabbitmq/04-policies-and-parameters/04-01-policies.md).

Giá trị `-1` tắt hẳn giới hạn. *Không* nên tắt giới hạn này, vì việc liên tục đưa message lại vào queue có thể đe dọa sự ổn định của queue hoặc của cluster RabbitMQ.

Lưu ý rằng từ 4.3, delivery count (dùng để so với giới hạn số lần giao) *chỉ* tăng khi có lỗi thực sự, như session/channel bị crash, hoặc khi dùng kết quả modified với `delivery-failed=true`, hoặc basic.reject trong AMQP 0.9.1.

#### Ghi đè giới hạn (Overriding the Limit)

Ví dụ sau đặt giới hạn là 50 cho các queue có tên bắt đầu bằng `qq`.

**bash**

```bash
rabbitmqctl set_policy qq-overrides \
    "^qq\." '{"delivery-limit": 50}' \
    --priority 123 \
    --apply-to "quorum_queues"
```

**PowerShell**

```PowerShell
rabbitmqctl.bat set_policy qq-overrides ^
    "^qq\." "{""delivery-limit"": 50}" ^
    --priority 123 ^
    --apply-to "quorum_queues"
```

**HTTP API**

```ini
PUT /api/policies/%2f/qq-overrides
    {"pattern": "^qq\.",
     "definition": {"delivery-limit": 50},
     "priority": 1,
    "apply-to": "quorum_queues"}
```

**Management UI**

1. Vào `Admin` > `Policies` > `Add / update a policy`.
2. Nhập tên policy (chẳng hạn "qq-overrides") cạnh Name, mẫu (chẳng hạn "^qq\.") cạnh Pattern, và chọn loại thực thể mà policy áp dụng (trong ví dụ này là quorum queue) ở danh sách `Apply to`.
3. Nhập "delivery-limit" làm đối số của policy và 50 làm giá trị ở dòng đầu tiên cạnh `Policy`.
4. Bấm `Add policy`.

#### Tắt giới hạn (Disabling the Limit)

Ví dụ sau tắt giới hạn cho các queue có tên bắt đầu bằng `qq.unlimited`.

**bash**

```bash
rabbitmqctl set_policy qq-overrides \
    "^qq\.unlimited" '{"delivery-limit": -1}' \
    --priority 123 \
    --apply-to "quorum_queues"
```

**PowerShell**

```PowerShell
rabbitmqctl.bat set_policy qq-overrides ^
    "^qq\.unlimited" "{""delivery-limit"": -1}" ^
    --priority 123 ^
    --apply-to "quorum_queues"
```

**HTTP API**

```ini
PUT /api/policies/%2f/qq-overrides
    {"pattern": "^qq\.unlimited",
     "definition": {"delivery-limit": -1},
     "priority": 1,
    "apply-to": "quorum_queues"}
```

**Management UI**

1. Vào `Admin` > `Policies` > `Add / update a policy`.
2. Nhập tên policy (chẳng hạn "qq-overrides") cạnh Name, mẫu (chẳng hạn "^qq\.unlimited") cạnh Pattern, và chọn loại thực thể mà policy áp dụng (trong ví dụ này là quorum queue) ở danh sách `Apply to`.
3. Nhập "delivery-limit" làm đối số của policy và -1 làm giá trị ở dòng đầu tiên cạnh `Policy`.
4. Bấm `Add policy`.

<a id="position-message-handling-configuring-dlx"></a>
### Cấu hình giới hạn và thiết lập dead-letter (Configuring the Limit and Setting Up Dead-Lettering)

Message bị giao lại nhiều lần hơn giới hạn cho phép sẽ bị loại bỏ (xóa) hoặc [dead-letter](./03-06-dlx.md).

Ví dụ sau cấu hình cả giới hạn và một exchange để dead-letter (publish lại) những message đó. Exchange đích trong ví dụ tên là "redeliveries.limit.dlx". Ví dụ này không trình bày việc khai báo nó và thiết lập topology (bind queue và/hoặc stream với nó).

**bash**

```bash
rabbitmqctl set_policy qq-overrides \
    "^qq\." '{"delivery-limit": 50, "dead-letter-exchange": "redeliveries.limit.dlx"}' \
    --priority 123 \
    --apply-to "quorum_queues"
```

**PowerShell**

```PowerShell
rabbitmqctl.bat set_policy qq-overrides ^
    "^qq\." "{""delivery-limit"": 50, ""dead-letter-exchange"": ""redeliveries.limit.dlx""}" ^
    --priority 123 ^
    --apply-to "quorum_queues"
```

**HTTP API**

```ini
PUT /api/policies/%2f/qq-overrides
    {"pattern": "^qq\.",
     "definition": {"delivery-limit": 50, "dead-letter-exchange": "redeliveries.limit.dlx"},
     "priority": 1,
    "apply-to": "quorum_queues"}
```

**Management UI**

1. Vào `Admin` > `Policies` > `Add / update a policy`.
2. Nhập tên policy (chẳng hạn "qq-overrides") cạnh Name, mẫu (chẳng hạn "^qq\.") cạnh Pattern, và chọn loại thực thể mà policy áp dụng (trong ví dụ này là quorum queue) ở danh sách `Apply to`.
3. Nhập "delivery-limit" làm đối số của policy và 50 làm giá trị ở dòng đầu tiên cạnh `Policy`, rồi "dead-letter-exchange" làm khóa thứ hai và "redeliveries.limit.dlx" làm giá trị.
4. Bấm `Add policy`.

Để tìm hiểu thêm về dead-letter, xem [hướng dẫn riêng](./03-06-dlx.md).

<a id="policy-support"></a>
### Hỗ trợ policy (Policy Support)

Có thể cấu hình quorum queue bằng policy của RabbitMQ. Bảng dưới tóm tắt các khóa policy mà chúng tuân theo.

| Khóa định nghĩa | Kiểu |
| :-------- | :------- |
| `max-length` | Số |
| `max-length-bytes` | Số |
| `overflow` | "drop-head" hoặc "reject-publish" |
| `expires` | Số (mili giây) |
| `dead-letter-exchange` | Chuỗi |
| `dead-letter-routing-key` | Chuỗi |
| `delivery-limit` | Số |
| `delayed-retry-type` | "disabled", "all", "failed" hoặc "returned" |
| `delayed-retry-min` | Số (mili giây) |
| `delayed-retry-max` | Số (mili giây) |
| `consumer-timeout` | Số (mili giây) |
| `consumer-disconnected-timeout` | Số (mili giây) |

## Các tính năng không được hỗ trợ (Features that are not Supported)

### Queue transient (không bền) (Transient (non-Durable) Queues)

Classic queue có thể [không bền](./03-00-queues.md). Quorum queue luôn bền, đúng với [trường hợp sử dụng](#use-cases) mà chúng hướng tới.

### Tính exclusive (Exclusivity)

[Queue exclusive](./03-00-queues.md#exclusive-queues) gắn với vòng đời của connection đã khai báo chúng. Theo thiết kế, quorum queue có nhân bản và bền, nên thuộc tính exclusive không có ý nghĩa với chúng. Vì vậy quorum queue không thể exclusive.

Quorum queue không dành để dùng làm [queue tạm thời](./03-00-queues.md#temporary-queues).

<a id="global-qos"></a>
### QoS toàn cục (Global QoS)

Quorum queue không hỗ trợ [QoS prefetch](../05-channels-and-reliability/05-02-confirms.md#channel-qos-prefetch) toàn cục, trong đó channel đặt một giới hạn prefetch duy nhất cho mọi consumer dùng channel đó. Nếu cố tiêu thụ từ quorum queue trên channel có bật QoS toàn cục, sẽ nhận lỗi channel.

Hãy dùng [QoS prefetch theo từng consumer](../02-consuming-messages/02-02-consumer-prefetch.md), vốn là mặc định ở một số client phổ biến.

<a id="usage"></a>
## Cách dùng (Usage)

Quorum queue có phần lớn nền tảng giống các loại [queue](./03-00-queues.md) khác. Mọi client library AMQP 0.9.1 có thể chỉ định [đối số tùy chọn của queue](./03-00-queues.md#optional-arguments) khi khai báo đều dùng được quorum queue.

Trước hết ta xem cách khai báo quorum queue bằng AMQP 0.9.1.

<a id="declaring"></a>
### Khai báo (Declaring)

Để khai báo quorum queue, đặt đối số `x-queue-type` của queue là `quorum` (mặc định là `classic`). Client phải cung cấp đối số này lúc khai báo queue; không thể đặt hay thay đổi nó bằng [policy](../../how-to-manage-rabbitmq/04-policies-and-parameters/04-01-policies.md). Lý do là định nghĩa policy hoặc policy đang áp dụng có thể thay đổi động, còn loại queue thì không. Phải chỉ định nó lúc khai báo.

Khai báo queue với `x-queue-type` là `quorum` sẽ tạo một quorum queue có tối đa ba thành viên ([kích thước nhóm](#group-size) mặc định), mỗi thành viên trên một [node của cluster](../../how-to-manage-rabbitmq/07-clustering/07-01-clustering.md).

Ví dụ, trong cluster ba node sẽ có ba thành viên, mỗi node một thành viên. Trong cluster năm node, ba node có một thành viên mỗi node, còn hai node không chứa thành viên nào.

Sau khi khai báo, có thể bind quorum queue với bất kỳ exchange nào như mọi queue RabbitMQ khác.

Nếu khai báo bằng [management UI](../06-plugins/06-01-management.md), phải chọn loại queue ở danh sách queue type.

### Thao tác của client (Client Operations)

Các thao tác sau hoạt động giống nhau ở quorum queue và classic queue:

- [Tiêu thụ](../02-consuming-messages/02-00-consumers.md) (subscription)
- [Acknowledgement của consumer](../05-channels-and-reliability/05-02-confirms.md) (lưu ý [các hạn chế về QoS prefetch](#global-qos))
- Hủy consumer
- Purge message trong queue
- Xóa queue

Một số thao tác có khác biệt nhỏ:

- [Khai báo](#declaring) (trình bày ở trên)
- Đặt [QoS prefetch](#global-qos) cho consumer

<a id="replication"></a>
## Kích thước nhóm và quản lý thành viên (Group Size and Membership Management)

Khi khai báo quorum queue, phải cấu hình số thành viên ban đầu ("kích thước nhóm"). RabbitMQ mặc định là 3, số thành viên tối thiểu trên thực tế để có tính sẵn sàng cao.

Các thành viên của một quorum queue không bao giờ nằm chung một node RabbitMQ. Vì vậy, để khai báo quorum queue mới có 3 thành viên, cần ít nhất 2 node RabbitMQ trực tuyến lúc khai báo.

<a id="group-size"></a>
### Điều khiển kích thước nhóm ban đầu (Controlling the Initial Group Size)

Ví dụ, trong cluster ba node sẽ có ba thành viên, mỗi node một thành viên. Trong cluster bảy node, ba node có một thành viên mỗi node, còn bốn node kia không chứa thành viên nào của queue mới khai báo.

Có thể cấu hình kích thước nhóm (số thành viên ban đầu) của quorum queue bằng đối số `x-quorum-initial-group-size`. Giá trị phải là số nguyên lớn hơn 0 và nhỏ hơn hoặc bằng kích thước hiện tại của cluster RabbitMQ.

Giá trị `x-quorum-initial-group-size` nhỏ nhất có ý nghĩa thực tế là ba, chịu được lỗi của 1 node RabbitMQ.

Cũng như kích thước cluster RabbitMQ, rất nên để kích thước nhóm của quorum queue là số lẻ.

Xem phần [Khả năng chịu lỗi và số thành viên trực tuyến tối thiểu](#quorum-requirements) để biết thêm về ngữ nghĩa quorum.

Lưu ý: nếu một node RabbitMQ không khả dụng lúc khai báo mà lại được chọn để chứa một thành viên của quorum queue, thành viên này sẽ được khởi động vào lần node đó khởi động tiếp theo.

<a id="member-management"></a>
### Quản lý thành viên (Managing Members)

Người vận hành quản lý tường minh các replica của quorum queue. Khi thêm node mới vào cluster, node đó không chứa thành viên quorum queue nào, trừ khi người vận hành chủ động thêm thành viên cho một hoặc một nhóm quorum queue.

Khi cần ngừng dùng một node (loại vĩnh viễn khỏi cluster), lệnh [`forget_cluster_node`](../../how-to-manage-rabbitmq/01-cli/01-00-cli.md) sẽ tự động cố gỡ mọi thành viên quorum queue trên node đó. Hoặc có thể dùng lệnh `shrink` bên dưới trước khi gỡ node, để chuyển các thành viên sang node mới.

Xem thêm [Điều hòa thành viên liên tục](#member-reconciliation) để có cách mở rộng quorum queue tự động hơn.

Có một số [lệnh CLI](../../how-to-manage-rabbitmq/01-cli/01-00-cli.md) để thực hiện các thao tác trên:

```bash
rabbitmq-queues add_member [-p <vhost>] <queue-name> <node>
```

```bash
rabbitmq-queues delete_member [-p <vhost>] <queue-name> <node>
```

```bash
rabbitmq-queues grow <node> <all | even> [--vhost-pattern <pattern>] [--queue-pattern <pattern>]
```

```bash
rabbitmq-queues shrink <node> [--errors-only]
```

Để thêm và gỡ thành viên thành công, phải có một quorum thành viên của queue khả dụng, vì thay đổi thành viên được xử lý như thay đổi trạng thái của queue.

Cần cẩn thận để không vô tình làm queue mất khả dụng do mất quorum trong lúc bảo trì có thay đổi thành viên.

Khi thay một node của cluster, cách an toàn hơn là thêm node mới trước, mở rộng các quorum queue cần thành viên trên node mới, rồi mới ngừng dùng node cũ.

<a id="leader-placement"></a>
### Vị trí leader của queue (Queue Leader Location)

Mọi thao tác (thay đổi trạng thái) trên quorum queue đều được gửi tới một thành viên chính gọi là *leader*. Leader nhân bản các thao tác tới những thành viên còn lại, gọi là *follower*.

Để tránh việc một số node trong cluster chứa phần lớn leader và vì thế gánh phần lớn tải, nên phân bố leader tương đối đều giữa các node.

Khi khai báo quorum queue mới, tập node chứa thành viên được chọn ngẫu nhiên, nhưng luôn có node mà client khai báo queue đang kết nối tới.

Có thể điều khiển thành viên nào làm leader ban đầu bằng ba cách:

1. Đặt khóa [policy](../../how-to-manage-rabbitmq/04-policies-and-parameters/04-01-policies.md) `queue-leader-locator` (khuyến nghị)
2. Định nghĩa khóa `queue_leader_locator` trong [file cấu hình](../../how-to-manage-rabbitmq/02-configuration/02-00-configure.md#configuration-files) (khuyến nghị)
3. Dùng [đối số tùy chọn của queue](./03-00-queues.md#optional-arguments) `x-queue-leader-locator`

Các giá trị được hỗ trợ:

- `client-local`: chọn node mà client khai báo queue đang kết nối tới. Đây là giá trị mặc định.
- `balanced`: nếu tổng số queue dưới 1000 (classic queue, quorum queue và stream), chọn node chứa ít leader quorum queue nhất. Nếu tổng số queue trên 1000, chọn một node ngẫu nhiên.

<a id="az-aware-placement"></a>
### Đặt thành viên theo availability zone (Availability Zone-Aware Member Placement)

Mặc định, khi cluster có nhiều node hơn số thành viên quorum queue được yêu cầu, một thành viên được đặt trên node mà client khai báo đang kết nối tới, các thành viên khác được chọn từ những node còn lại, ưu tiên node đang chạy lúc khai báo. Cách đặt này không biết về topology hạ tầng, nên mọi thành viên của queue có thể rơi vào cùng một availability zone (AZ).

Từ RabbitMQ 4.4, có thể trải đều thành viên qua các availability zone. Zone của node được thể hiện bằng [node tag](../../how-to-manage-rabbitmq/02-configuration/02-00-configure.md#node-tags). Ví dụ, đoạn `rabbitmq.conf` sau gắn tag cho biết node thuộc zone `az1`:

```ini
node_tags.az = az1
```

Sau đó bật việc đặt theo AZ bằng cách chỉ ra khóa tag chứa thông tin zone, theo một trong các cách sau:

1. Đặt khóa `member-placement-tag` của [policy](../../how-to-manage-rabbitmq/04-policies-and-parameters/04-01-policies.md) hoặc operator policy
2. Dùng [đối số tùy chọn của queue](./03-00-queues.md#optional-arguments) `x-member-placement-tag`
3. Định nghĩa khóa `quorum_queue.member_placement_tag` trong [file cấu hình](../../how-to-manage-rabbitmq/02-configuration/02-00-configure.md#configuration-files)

Giá trị của cả ba là một chuỗi không rỗng: khóa của node tag (`az` trong ví dụ trên). Nếu đặt nhiều hơn một cách, policy được ưu tiên hơn đối số của queue, và đối số của queue được ưu tiên hơn file cấu hình. Giá trị trong operator policy ghi đè giá trị trong policy của người dùng.

```ini
# rabbitmq.conf
quorum_queue.member_placement_tag = az
```

```bash
rabbitmqctl set_policy qq-az-aware "^orders\." '{"member-placement-tag": "az"}' --apply-to queues
```

Khi việc đặt theo AZ có hiệu lực, thành viên được trải đều trên các node có giá trị tag khác nhau. Ví dụ, trong cluster bảy node, trong đó ba node có tag `az = az1`, hai node có `az = az2` và hai node có `az = az3`, mỗi quorum queue 3 thành viên sẽ có một thành viên ở mỗi zone.

Trong một zone, thành viên được phân bố giống như khi không xét AZ: khi tổng số queue còn dưới giới hạn (mặc định 1000), các node chứa ít thành viên nhất được chọn để phân bố luôn đều; vượt giới hạn đó thì node được chọn ngẫu nhiên. Node đang chạy được ưu tiên hơn node không chạy.

Những điều cần lưu ý:

- Khác với cách đặt mặc định, node mà client khai báo kết nối tới không nhất thiết là thành viên của queue
- Nếu không node nào trong cluster có tag đã cấu hình, một cảnh báo được ghi log và cách đặt mặc định được dùng
- Các node không có tag được coi là một nhóm riêng
- Thiết lập `queue-leader-locator` vẫn quyết định thành viên nào trong số đã chọn làm leader (với `client-local`, nếu node không phải thành viên thì thay bằng lựa chọn kiểu balanced)

Khi có placement tag cho một queue, cột `AZ` được thêm vào bảng thành viên mà `rabbitmq-queues quorum_status` hiển thị.

<a id="member-rebalancing"></a>
### Cân bằng lại thành viên (Rebalancing Members)

Sau khi khai báo hoặc sau khi cluster khởi động lại, các leader của quorum queue có thể phân bố không đều trong cluster RabbitMQ.

Để cân bằng lại, dùng lệnh `rabbitmq-queues rebalance`.

Cần biết rằng lệnh này không thay đổi các node mà quorum queue trải trên đó. Để thay đổi thành viên, xem [quản lý thành viên](#member-management).

```bash
# rebalances all quorum queues
rabbitmq-queues rebalance quorum
```

Có thể cân bằng lại một nhóm queue chọn theo tên:

```bash
# rebalances a subset of quorum queues
rabbitmq-queues rebalance quorum --queue-pattern "orders.*"
```

hoặc các quorum queue trong một nhóm virtual host nhất định:

```bash
# rebalances a subset of quorum queues
rabbitmq-queues rebalance quorum --vhost-pattern "production.*"
```

<a id="member-reconciliation"></a>
### Điều hòa thành viên liên tục (Continuous Membership Reconciliation (CMR))

> **Quan trọng (important)**
>
> Tính năng điều hòa thành viên liên tục (CMR) tồn tại song song, chứ không thay thế, [quản lý thành viên tường minh](#member-management). Trong một số trường hợp node bị loại vĩnh viễn khỏi cluster, vẫn có thể cần gỡ tường minh các thành viên của quorum queue.

Ngoài việc điều khiển thành viên bằng kích thước ban đầu và [quản lý thành viên tường minh](#member-management), có thể cấu hình node tự động cố mở rộng số thành viên quorum queue tới kích thước nhóm mục tiêu, bằng cách bật tính năng điều hòa thành viên liên tục.

Khi bật, mỗi leader của quorum queue định kỳ kiểm tra kích thước nhóm hiện tại (số thành viên đã cấu hình) và so với giá trị mục tiêu.

Nếu queue thấp hơn mục tiêu, RabbitMQ cố mở rộng queue sang những node khả dụng chưa chứa thành viên của queue đó, nếu có, cho tới khi đạt mục tiêu.

#### Khi nào việc điều hòa được kích hoạt? (When is Continuous Membership Reconciliation Triggered?)

Chu kỳ điều hòa mặc định là 60 phút. Ngoài ra, việc điều hòa tự động còn được kích hoạt bởi một số sự kiện trong cluster, như thêm node mới, gỡ node vĩnh viễn, hoặc thay đổi policy liên quan tới quorum queue.

> **Cảnh báo (warning)**
>
> Lưu ý rằng lỗi của node hoặc của thành viên quorum queue không kích hoạt việc điều hòa tự động.
>
> Nếu node bị lỗi không thể khôi phục, phải gỡ nó tường minh khỏi cluster, hoặc người vận hành phải chủ động bật thiết lập `quorum_queue.continuous_membership_reconciliation.auto_remove`.
>
> Điều này cũng có nghĩa là việc [nâng cấp](https://www.rabbitmq.com/docs/upgrade) không kích hoạt điều hòa tự động, vì các node được kỳ vọng sẽ trở lại và mỗi lúc chỉ một thiểu số node (thường chỉ một) bị dừng để nâng cấp.

#### Cấu hình CMR (CMR Configuration)

##### Qua `rabbitmq.conf` (Via `rabbitmq.conf`)

*Các thiết lập điều hòa thành viên liên tục (CMR)*

| [Khóa cấu hình](../../how-to-manage-rabbitmq/02-configuration/02-00-configure.md) `rabbitmq.conf` | Mô tả | Kiểu dữ liệu | Mặc định |
|---|---|---|---|
| `quorum_queue.continuous_membership_reconciliation.enabled` | Bật hoặc tắt điều hòa thành viên liên tục. | boolean | `false` |
| `quorum_queue.continuous_membership_reconciliation.target_group_size` | Số thành viên mục tiêu (kích thước nhóm) của queue. | số nguyên dương | không có |
| `quorum_queue.continuous_membership_reconciliation.auto_remove` | Bật hoặc tắt việc tự động gỡ các node thành viên không còn thuộc cluster nhưng vẫn là thành viên của quorum queue. | boolean | `false` |
| `quorum_queue.continuous_membership_reconciliation.interval` | Chu kỳ đánh giá mặc định, tính bằng mili giây. | số nguyên dương | `3600000` (60 phút) |
| `quorum_queue.continuous_membership_reconciliation.trigger_interval` | Độ trễ điều hòa tính bằng mili giây, dùng khi có sự kiện kích hoạt, ví dụ thêm hoặc gỡ node khỏi cluster, hoặc policy áp dụng thay đổi. Độ trễ này chỉ áp dụng một lần, sau đó chu kỳ thông thường được dùng lại. | số nguyên dương | `10000` (10 giây) |

##### Khóa policy (Policy Keys)

*Các thiết lập CMR qua policy*

| [Khóa policy](../../how-to-manage-rabbitmq/04-policies-and-parameters/04-01-policies.md) | Mô tả | Kiểu dữ liệu | Mặc định |
|---|---|---|---|
| `target-group-size` | Định nghĩa số thành viên mục tiêu (kích thước nhóm) cho các queue khớp. Người dùng và người vận hành đều có thể đặt policy này. | số nguyên dương | không có |

*Các thiết lập CMR qua đối số tùy chọn*

| [Khóa đối số tùy chọn](./03-00-queues.md#optional-arguments) | Mô tả | Kiểu dữ liệu | Mặc định |
|---|---|---|---|
| `x-quorum-target-group-size` | Định nghĩa số thành viên mục tiêu (kích thước nhóm) cho các queue khớp. Operator policy có thể ghi đè khóa này. | số nguyên dương | không có |

<a id="behaviour"></a>
## Hành vi của quorum queue (Quorum Queue Behaviour)

Quorum queue dựa vào giao thức đồng thuận Raft để bảo đảm tính nhất quán và an toàn dữ liệu.

Mỗi quorum queue có một thành viên chính (*leader* theo thuật ngữ Raft) và không hoặc nhiều thành viên phụ (gọi là *follower*).

Leader được bầu khi cluster mới hình thành, và về sau nếu leader trở nên không khả dụng.

<a id="leader-election"></a>
### Bầu leader và xử lý lỗi (Leader Election and Failure Handling)

Quorum queue cần một quorum các node đã khai báo khả dụng thì mới hoạt động. Khi node RabbitMQ chứa *leader* của quorum queue bị lỗi hoặc bị dừng, một node khác chứa *follower* của queue đó sẽ được bầu làm leader và tiếp tục nhận thao tác.

Follower bị lỗi rồi tham gia lại sẽ tự động tiếp tục nhân bản log từ chỗ đã dừng. Nghĩa là không cần quá trình "bắt kịp" đặc biệt nào, và không ảnh hưởng tới tính sẵn sàng của leader như với classic mirrored queue.

Khi [thêm](#member-management) thành viên mới, quá trình nhân bản log tương tự được thực hiện, và cũng ít ảnh hưởng tới phần còn lại của nhóm quorum queue.

<a id="quorum-requirements"></a>
### Khả năng chịu lỗi và số thành viên trực tuyến tối thiểu (Fault Tolerance and Minimum Number of Members Online)

Hệ thống đồng thuận có thể đưa ra một số bảo đảm về an toàn dữ liệu. Các bảo đảm này đòi hỏi một số điều kiện, như cần tối thiểu ba node trong cluster để có khả năng chịu lỗi, và cần hơn một nửa số thành viên khả dụng thì mới hoạt động được.

Bảng sau mô tả khả năng chịu lỗi của cluster theo kích thước:

| Số node trong cluster | Số node lỗi chịu được | Chịu được phân vùng mạng |
| :------------------: | :-----------------------------: | :-----------------------------: |
| 1                    | 0                               | không áp dụng |
| 2                    | 0                               | không |
| 3                    | 1                               | có |
| 4                    | 1                               | có, nếu một phía có đa số |
| 5                    | 2                               | có |
| 6                    | 2                               | có, nếu một phía có đa số |
| 7                    | 3                               | có |
| 8                    | 3                               | có, nếu một phía có đa số |
| 9                    | 4                               | có |

Như bảng trên cho thấy, cluster RabbitMQ có ít hơn ba node không hưởng trọn các bảo đảm của quorum queue. Cluster có số node chẵn không được lợi gì khi trải thành viên quorum queue trên mọi node. Với những hệ thống này, nên giới hạn kích thước quorum queue ở một số lẻ nhỏ hơn.

Hiệu năng giảm khá nhiều khi số node của quorum queue lớn hơn 5. Không nên chạy quorum queue trên nhiều hơn 7 node RabbitMQ. Kích thước mặc định của quorum queue là 3 và có thể điều khiển bằng [đối số của queue](./03-00-queues.md#optional-arguments) `x-quorum-initial-group-size`.

<a id="data-safety"></a>
### An toàn dữ liệu (Data Safety)

Quorum queue được thiết kế để bảo đảm an toàn dữ liệu khi có phân vùng mạng và lỗi. Message đã được xác nhận thành công với publisher qua [publisher confirm](../05-channels-and-reliability/05-02-confirms.md) sẽ không bị mất, chừng nào ít nhất đa số node RabbitMQ chứa quorum queue chưa bị mất vĩnh viễn.

Nói chung, quorum queue ưu tiên tính nhất quán dữ liệu hơn tính sẵn sàng.

> **Quan trọng (important)**
>
> Quorum queue không thể đưa ra bảo đảm an toàn nào cho message chưa được [xác nhận với publisher](../05-channels-and-reliability/05-02-confirms.md). Những message đó có thể mất "trên đường đi", trong bộ đệm của hệ điều hành, hoặc không tới được node đích hay leader của queue.

Quorum queue vượt qua [phiên bản được viết lại và khắt khe hơn](https://github.com/rabbitmq/jepsen#jepsen-tests-for-rabbitmq) của [bài kiểm thử Jepsen ban đầu](https://aphyr.com/posts/315-jepsen-rabbitmq#rabbit-as-a-queue). Điều này bảo đảm chúng hoạt động đúng như mong đợi khi có phân vùng mạng và lỗi. Bài kiểm thử mới chạy liên tục để phát hiện lỗi hồi quy, và thường xuyên được mở rộng để kiểm thử tính năng mới (ví dụ [dead-letter](#dead-lettering)).

<a id="availability"></a>
### Tính sẵn sàng (Availability)

Quorum queue chịu được việc một thiểu số thành viên không khả dụng mà ít hoặc không ảnh hưởng tới tính sẵn sàng.

Lưu ý rằng tùy [chiến lược xử lý phân vùng](../../how-to-manage-rabbitmq/07-clustering/07-03-partitions.md) đang dùng, RabbitMQ có thể tự khởi động lại trong lúc khôi phục và reset node, nhưng chừng nào điều đó không xảy ra, bảo đảm này vẫn đúng.

Ví dụ, queue có ba thành viên chịu được một node lỗi mà không mất tính sẵn sàng. Queue có năm thành viên chịu được hai, v.v.

Nếu không thể khôi phục một quorum node (chẳng hạn 2 trong 3 node RabbitMQ bị mất vĩnh viễn), queue sẽ vĩnh viễn không khả dụng, và phải bị buộc xóa rồi tạo lại.

<a id="performance"></a>
### Đặc tính hiệu năng (Performance Characteristics)

> **Quan trọng (important)**
>
> Quorum queue được tối ưu thêm trong RabbitMQ 4.1.x, và nay [tốn ít bộ nhớ hơn, giao cho consumer nhanh hơn](https://www.rabbitmq.com/blog/2025/04/08/4.1-performance-improvements) và song song tốt hơn khi tải cao điểm.

Quorum queue được thiết kế để đánh đổi độ trễ lấy thông lượng, và đã được kiểm thử ở cấu hình 3, 5 và 7 node với nhiều kích thước message khác nhau.

Khi dùng cả ack của consumer và publisher confirm, quorum queue được ghi nhận có thông lượng vượt trội so với classic mirrored queue (bị deprecated năm 2021, bị gỡ năm 2024 cho RabbitMQ 4.0). Ví dụ, xem [các benchmark với 3.10](https://www.rabbitmq.com/blog/2022/05/16/rabbitmq-3.10-performance-improvements) và [với 3.12](https://www.rabbitmq.com/blog/2023/05/17/rabbitmq-3.12-performance-improvements#significant-improvements-to-quorum-queues).

Vì quorum queue lưu bền mọi dữ liệu xuống đĩa trước khi làm bất cứ điều gì, nên dùng đĩa nhanh nhất có thể cùng một số thiết lập [tinh chỉnh hiệu năng](#performance-tuning).

Quorum queue cũng hưởng lợi khi consumer dùng prefetch cao hơn, để consumer không bị thiếu message trong lúc các ack đang đi qua hệ thống, và message được giao kịp thời.

Do quorum queue thực hiện nhiều I/O đĩa, thông lượng của chúng giảm khi kích thước message tăng.

Thông lượng của quorum queue còn chịu ảnh hưởng của số thành viên. Càng nhiều thành viên, thông lượng nói chung càng thấp, vì phải làm nhiều việc hơn để nhân bản dữ liệu và đạt đồng thuận.

<a id="migrate-from-cmqs"></a>
## Chuyển từ RabbitMQ 3.13.x dùng mirrored classic queue sang quorum queue bằng triển khai blue-green (Migrating from RabbitMQ 3.13.x with Mirrored Classic Queues to Quorum Queues Using Blue-Green Deployment)

[`rabbitmqadmin` v2](../../how-to-manage-rabbitmq/01-cli/01-01-management-cli.md) có các lệnh tự động hóa việc chuyển từ cluster 3.13.x dùng classic mirrored queue sang quorum queue theo [chiến lược triển khai blue-green](https://www.rabbitmq.com/docs/blue-green-upgrade).

Xem [Using Blue-Green Upgrade Strategy to Migrate from Classic Mirrored Queues to Quorum Queues](https://www.rabbitmq.com/blog/2025/07/29/latest-benefits-of-rmq-and-migrating-to-qq-along-the-way).

<a id="configuration"></a>
## Các thiết lập cấu hình được (Configurable Settings)

Có một số tham số cấu hình mới có thể điều chỉnh bằng file cấu hình [nâng cao](../../how-to-manage-rabbitmq/02-configuration/02-00-configure.md#advanced-config-file).

Lưu ý rằng mọi thiết lập liên quan tới [mức dùng tài nguyên](#resource-use) được trình bày ở phần riêng.

Ứng dụng `ra` (thư viện Raft mà quorum queue dùng) có [bộ tham số điều chỉnh riêng](https://github.com/rabbitmq/ra#configuration).

Ứng dụng `rabbit` có một số mục cấu hình liên quan tới quorum queue.

| [Khóa cấu hình](../../how-to-manage-rabbitmq/02-configuration/02-00-configure.md) `advanced.config` | Mô tả | Giá trị mặc định |
|---|---|---|
| rabbit.quorum_cluster_size | Đặt kích thước nhóm quorum queue mặc định (có thể ghi đè bằng đối số `x-quorum-initial-group-size` lúc khai báo queue). | 3 |
| rabbit.quorum_commands_soft_limit | Tham số liên quan tới flow control, quy định số message chưa được confirm tối đa mà channel chấp nhận trước khi vào trạng thái flow. Giá trị mặc định hiện tại được chọn để có hiệu năng và độ ổn định tốt khi nhiều publisher cùng gửi tới một quorum queue. Nếu ứng dụng thường chỉ có một publisher cho mỗi queue, có thể tăng giới hạn này để tốc độ vào tốt hơn đôi chút. | 32 |
| rabbit.consumer_timeout | Consumer timeout mặc định toàn cục cho mọi quorum queue, tính bằng mili giây. Có thể ghi đè bằng policy hoặc đối số của queue. Đặt là `undefined` để tắt. | undefined |
| rabbit.consumer_disconnected_timeout | Thời gian chờ tính bằng mili giây trước khi trả lại message khi node của consumer không truy cập được do phân vùng mạng. Hết thời gian này, message được trả lại queue. | 60000 |

Trong `rabbitmq.conf`, có thể cấu hình như sau:

```ini
consumer_timeout = 1800000
consumer_disconnected_timeout = 60000
```

### Ví dụ cấu hình quorum queue (Example of a Quorum Queue Configuration)

Ví dụ `rabbitmq.conf` sau cho thấy cả tùy chọn cấu hình cũ và mới:

```ini
quorum_queue.initial_cluster_size = 3

quorum_queue.commands_soft_limit = 32

consumer_timeout = 1800000

consumer_disconnected_timeout = 60000
```

### Cấu hình quorum queue nâng cao (Advanced Quorum Queue Configuration)

Từ RabbitMQ 4.3, mọi tham số hệ thống Ra của quorum queue đều cấu hình được tường minh trong `rabbitmq.conf` qua không gian tên `quorum_queue.*`. Nhờ đó người vận hành tinh chỉnh được hành vi của log Raft và WAL riêng cho quorum queue, mà không ảnh hưởng tới các tính năng khác dựa trên Raft (như stream hay Khepri).

> **Cảnh báo (warning)**
>
> Các tùy chọn này dành cho trường hợp nâng cao. Người dùng thường **không** nên thay đổi, trừ khi được thành viên đội ngũ phát triển lõi RabbitMQ hoặc bộ phận hỗ trợ khuyên.

| Khóa `rabbitmq.conf` | Mô tả | Giá trị mặc định |
| --- | --- | --- |
| `quorum_queue.segment_max_size_bytes` | Kích thước tối đa của file segment log Raft | 64000000 (64 MB) |
| `quorum_queue.segment_max_entries` | Số mục tối đa trong một file segment log Raft | 4096 |
| `quorum_queue.wal_max_size_bytes` | Kích thước tối đa của Write-Ahead Log | 536870912 (512 MB) |
| `quorum_queue.wal_max_entries` | Số mục tối đa trong Write-Ahead Log | 500000 |
| `quorum_queue.wal_max_batch_size` | Kích thước lô tối đa khi ghi WAL | 4096 |
| `quorum_queue.wal_compute_checksums` | Có tính checksum cho các mục WAL hay không | true |
| `quorum_queue.segment_compute_checksums` | Có tính checksum cho các mục segment hay không | true |
| `quorum_queue.max_append_entries_rpc_batch_size` | Kích thước lô tối đa cho RPC append entries | 16 |
| `quorum_queue.compress_mem_tables` | Có nén bảng trong bộ nhớ hay không | true |
| `quorum_queue.snapshot_chunk_size` | Kích thước khối khi truyền snapshot | 1000000 (1 MB) |

<a id="relaxed-property-equivalence"></a>
## Các tùy chọn nới lỏng kiểm tra tính tương đương (Options to Relax Property Equivalence Checks)

Khi client khai báo lại queue, node RabbitMQ [kiểm tra tính tương đương của thuộc tính](./03-00-queues.md#property-equivalence). Nếu có thuộc tính không tương đương, việc khai báo thất bại với [lỗi channel](../05-channels-and-reliability/05-00-channels.md#error-handling).

Trong môi trường mà ứng dụng đặt tường minh loại queue qua đối số `x-queue-type` và không thể nhanh chóng cập nhật và/hoặc triển khai lại, có thể bỏ qua việc kiểm tra `x-queue-type` bằng một thiết lập phải chủ động bật:

```
quorum_queue.property_equivalence.relaxed_checks_on_redeclaration = true
```

Nếu `quorum_queue.property_equivalence.relaxed_checks_on_redeclaration` là `true`, header 'x-queue-type' sẽ bị bỏ qua (không so sánh tính tương đương) khi khai báo lại queue.

Điều này giúp việc nâng cấp đơn giản hơn với những ứng dụng đặt tường minh 'x-queue-type' là 'classic' vì lý do lịch sử, nhưng không đặt thuộc tính nào khác có thể gây xung đột hoặc thay đổi đáng kể hành vi và ngữ nghĩa của queue, như [trường 'exclusive'](./03-00-queues.md#exclusive-queues).

<a id="resource-use"></a>
## Mức dùng tài nguyên (Resource Use)

> **Quan trọng (important)**
>
> Quorum queue được tối ưu thêm trong RabbitMQ 4.1.x, và nay [tốn ít bộ nhớ hơn, giao cho consumer nhanh hơn](https://www.rabbitmq.com/blog/2025/04/08/4.1-performance-improvements) và song song tốt hơn khi tải cao điểm.

Quorum queue được tối ưu cho an toàn dữ liệu và hiệu năng. Mỗi tiến trình quorum queue duy trì trong bộ nhớ một index của các message trong queue, cần ít nhất 32 byte metadata cho mỗi message (nhiều hơn nếu message từng bị trả lại hoặc có đặt TTL). Vì vậy, một tiến trình quorum queue dùng ít nhất 1MB cho mỗi 30000 message trong queue (không phụ thuộc kích thước message). Bạn có thể ước tính nhanh dựa trên số queue và số message dự kiến hoặc tối đa trong chúng. Giữ queue ngắn là cách tốt nhất để ít tốn bộ nhớ. [Đặt độ dài tối đa](./03-04-maxlength.md) cho mọi queue là cách tốt để giới hạn tổng mức dùng bộ nhớ nếu queue dài ra vì bất kỳ lý do gì.

### Bộ nhớ, WAL và file segment phối hợp thế nào (How Memory, WAL and Segments Files Interact)

Các quorum queue trên cùng một node dùng chung một write-ahead log (WAL) cho mọi thao tác. WAL chứa một số lượng giới hạn các thao tác gần đây trên queue. Các mục WAL vừa được giữ trong bộ nhớ vừa được ghi xuống đĩa. Khi file WAL hiện tại đạt giới hạn định trước, nó được ghi sang các file segment trên đĩa cho từng thành viên quorum queue trên node, và hệ thống bắt đầu giải phóng bộ nhớ của lô mục log đó.

Sau đó các file segment được nén gọn (compact) dần theo thời gian khi consumer [ack message](../05-channels-and-reliability/05-02-confirms.md). Compaction là quá trình thu hồi dung lượng đĩa.

Có thể điều khiển giới hạn kích thước file WAL mà tại đó nó được ghi xuống đĩa:

```ini
# Flush current WAL file to a segment file on disk once it reaches 64 MiB in size
raft.wal_max_size_bytes = 64000000
```

Giá trị mặc định là 512 MiB. Nghĩa là khi tải ổn định, bảng WAL có thể dùng tới 512 MiB bộ nhớ.

> **Quan trọng (important)**
>
> Vì [runtime](../../how-to-manage-rabbitmq/09-operations/09-02-runtime.md) không bảo đảm giải phóng bộ nhớ ngay lập tức, nên cấp cho node RabbitMQ lượng bộ nhớ ít nhất gấp 3 lần giới hạn kích thước file WAL đang có hiệu lực. Hệ thống có thông lượng cao cần nhiều hơn. Với những hệ thống đó, gấp 4 lần là điểm khởi đầu tốt.

Mức dùng bộ nhớ của quorum queue thường có dạng như sau:

![Mẫu dùng bộ nhớ của quorum queue](https://raw.githubusercontent.com/rabbitmq/rabbitmq-website/main/docs/quorum-queues/quorum-queue-memory-usage-pattern.png)

### Nén gọn log (Log Compaction)

Quorum queue duy trì log của mọi thao tác (đưa vào queue, ack, v.v.). Theo thời gian, khi consumer ack message, phần lớn dữ liệu log trở nên lỗi thời và có thể thu hồi.

Từ RabbitMQ 4.3, quorum queue có thể thu hồi dung lượng đĩa ngay cả khi:

- Message được ack không theo thứ tự
- Một số message bị giữ trong queue lâu (ví dụ do consumer chậm, hoặc đang chờ thử lại có trì hoãn)
- Các ack tới với tốc độ khác nhau

Trước đây, chỉ một message chưa được ack cũng có thể khiến log không cắt ngắn được, làm dung lượng đĩa tăng không giới hạn. Với cơ chế nén gọn log mới trong Ra v3, máy trạng thái theo dõi danh sách **các raft index còn sống** (những message chưa được ack hoặc vẫn còn cần). Khi tạo snapshot, log được nén gọn:

1. **Nén gọn nhỏ (minor compaction)**: chạy sau mỗi snapshot. Nó tìm và xóa những file segment không còn mục nào sống.
2. **Nén gọn lớn (major compaction)**: chạy định kỳ ở nền. Nó gộp nhiều segment thưa bằng cách chỉ chép những mục còn sống sang segment mới nhỏ hơn, rồi xóa segment cũ.

Nhờ vậy dữ liệu của message đã ack không nằm trong snapshot và được xóa khỏi đĩa, giảm cả kích thước snapshot lẫn số lần ghi lại dữ liệu, và thu hồi dung lượng đĩa một cách an toàn.

Để biết thêm chi tiết kỹ thuật về kiến trúc nén gọn, xem [tài liệu Ra Log Compaction](https://github.com/rabbitmq/ra/blob/main/docs/internals/COMPACTION.md).

#### Điều tiết snapshot (Snapshot Throttling)

Để tránh I/O đĩa quá mức, tần suất snapshot được điều tiết thông minh theo tỉ lệ lấp đầy của write-ahead log (WAL). Điều này bảo đảm mỗi queue có khoảng một snapshot cho mỗi chu kỳ WAL, tối ưu hiệu năng cho cả queue ngắn chảy nhanh lẫn queue dài.

### Dung lượng đĩa (Disk Space)

> **Quan trọng (important)**
>
> Trong môi trường dùng nhiều quorum queue và/hoặc có message lớn chảy qua, việc cấp dư dung lượng đĩa, tức có thêm dung lượng dự phòng, là rất quan trọng. Điều này theo đúng [khuyến nghị chung về lưu trữ](../../how-to-manage-rabbitmq/09-operations/09-04-production-checklist.md#storage) cho các dòng phiên bản hiện đại.

Với message lớn (chẳng hạn từ 1 MiB trở lên), quorum queue có thể tốn nhiều dung lượng đĩa. Dù RabbitMQ 4.3 cải thiện đáng kể việc nén gọn log, việc xóa dữ liệu lỗi thời khỏi file segment vẫn cần xử lý ở nền.

Từ đó có một số khuyến nghị:

1. Trong môi trường dùng nhiều quorum queue và/hoặc có message lớn chảy qua, việc cấp dư dung lượng đĩa, tức có thêm dung lượng dự phòng, là rất quan trọng
2. Dù quorum queue không còn bắt buộc consumer phải ack kịp thời để tránh dung lượng đĩa tăng không giới hạn, vẫn nên đặt [thời gian chờ acknowledgement tương đối thấp](../02-consuming-messages/02-00-consumers.md#acknowledgement-timeout) để giảm chi phí ghi lại khi chép các message chưa ack trong lần nén gọn lớn
3. Cân nhắc dùng [thử lại có trì hoãn](#delayed-retry) để quản lý việc xử lý message với thời gian chờ tăng dần, giảm các vòng lặp giao lại quá nhanh
4. Có thể lưu message lớn trong một blob store thay thế, còn metadata liên quan được truyền trong message đi qua quorum queue

<a id="repeated-requeues"></a>
### Message liên tục được đưa lại vào queue (vòng lặp giao rồi đưa lại) (Repeatedly Requeued Deliveries (Deliver-Requeue Loops))

Cùng một message có thể liên tục bị đưa lại vào queue (consumer liên tục reject hoặc nack với cờ `requeue` là true) khi consumer gặp lỗi tạm thời hoặc không xử lý được message. RabbitMQ có các biện pháp bảo vệ để tình trạng này không gây sự cố.

#### Các biện pháp bảo vệ có sẵn (Built-in Protections)

Từ RabbitMQ 4.0, quorum queue áp dụng `delivery-limit` mặc định là 20, dựa trên `delivery-count`. Khi delivery count của message vượt giới hạn này, message bị loại bỏ hoặc [dead-letter](./03-06-dlx.md) (nếu có cấu hình DLX).

Tuy nhiên, cần lưu ý rằng **thao tác đưa lại vào queue có thể không làm tăng delivery count**. Những lần đưa lại không tăng bộ đếm (như trả lại qua `nack` hoặc AMQP 1.0 `modify` với `delivery_failed=false`) không tính vào giới hạn số lần giao, cho phép lặp không giới hạn để phục vụ logic định tuyến ở cấp ứng dụng. Chỉ những lần giao lại thực sự thất bại (như qua `reject`, AMQP 1.0 `modify` với `delivery_failed=true`, hoặc khi channel/session kết thúc mà còn message chưa được ack) mới làm tăng delivery count.

#### Cách được khuyến nghị: thử lại có trì hoãn (Recommended Approach: Delayed Retry)

Thay vì dựa vào giới hạn số lần giao để bắt message có vấn đề, hãy dùng [thử lại có trì hoãn](#delayed-retry) để chờ một cách thông minh:

- **Tự động tăng thời gian chờ**: thời gian trì hoãn tăng tuyến tính theo delivery count, giảm tải cho server khi có lỗi tạm thời
- **Hành vi cấu hình được**: chọn trì hoãn mọi lần trả lại, chỉ lần giao thất bại, hoặc chỉ lần trả lại chủ động
- **Quan sát tốt hơn**: theo dõi số message bị trì hoãn trong Management UI để nhận ra consumer có vấn đề
- **Khôi phục linh hoạt**: dùng cơ chế timeout hoặc chiến lược thử lại để khôi phục nhẹ nhàng

Cách này ngăn các vòng lặp đưa lại quá nhanh làm quá tải queue, và giúp log được nén gọn hiệu quả.

#### Hành vi khi trả lại message (RabbitMQ 4.3+) (Message Return Behavior (RabbitMQ 4.3+))

Từ RabbitMQ 4.3, giới hạn số lần giao dựa tường minh trên `delivery-count` thay vì `acquired-count`. Nghĩa là:

- Được phép chủ động trả lại không giới hạn (qua `nack` hoặc AMQP 1.0 `modify` với `delivery_failed=false`) mà không tính vào giới hạn số lần giao
- Chỉ những lần giao lại thực sự (qua `reject`, AMQP 1.0 `modify` với `delivery_failed=true`, hoặc channel/session kết thúc khi còn message chưa xử lý) mới tăng bộ đếm
- Điều này tạo sự linh hoạt cho logic định tuyến và xử lý message ở cấp ứng dụng

#### Tắt giới hạn số lần giao (Disabling the Delivery Limit)

Có thể tắt giới hạn mặc định bằng cách đặt đối số của queue `x-delivery-limit=-1`:

```
x-delivery-limit = -1
```

Chỉ nên làm vậy để tương thích với hành vi của RabbitMQ 3.13.x trong những trường hợp hiếm. Hệ thống hiện đại nên dùng [thử lại có trì hoãn](#delayed-retry).

<a id="atom-use"></a>
### Mức dùng atom tăng (Increased Atom Use)

Cách hiện thực bên trong của quorum queue chuyển tên queue thành atom của Erlang. Nếu liên tục tạo và xóa queue với tên tùy ý, điều đó *có thể* đe dọa sự ổn định lâu dài của hệ thống RabbitMQ khi bảng atom đạt giới hạn mặc định là 5 triệu.

Quorum queue không được thiết kế cho môi trường queue thay đổi liên tục (classic queue không mirror là lựa chọn tối ưu cho trường hợp đó), nhưng có thể tăng giới hạn này nếu thực sự cần.

Xem thêm [hướng dẫn Runtime](../../how-to-manage-rabbitmq/09-operations/09-02-runtime.md#atom-usage).

<a id="performance-tuning"></a>
## Tinh chỉnh hiệu năng (Performance Tuning)

> **Quan trọng (important)**
>
> Quorum queue được tối ưu thêm trong RabbitMQ 4.1.x, và nay [tốn ít bộ nhớ hơn, giao cho consumer nhanh hơn](https://www.rabbitmq.com/blog/2025/04/08/4.1-performance-improvements) và song song tốt hơn khi tải cao điểm.

Phần này trình bày vài tham số điều chỉnh được, có thể tăng thông lượng của quorum queue cho **một số khối lượng công việc**. Với khối lượng công việc khác, các thiết lập này có thể không giúp tăng, hoặc làm giảm thông lượng.

Hãy dùng các giá trị và khuyến nghị ở đây làm **điểm khởi đầu**, rồi tự đo hiệu năng (ví dụ [bằng PerfTest](https://rabbitmq.github.io/rabbitmq-perf-test/stable/htmlsingle/)) để kết luận tổ hợp giá trị nào phù hợp nhất với khối lượng công việc cụ thể.

<a id="segment-entry-count"></a>
### Tinh chỉnh: số mục trong file segment Raft (Tuning: Raft Segment File Entry Count)

> **Lưu ý (note)**
>
> Tham số này **không còn được khuyến nghị**. Segment nay có giới hạn kích thước (điều khiển bằng `quorum_queue.segment_max_size_bytes`, mặc định 64000000 byte, tức 64 MB), là yếu tố chính trong việc quản lý segment. Tăng số mục trong mỗi segment có thể làm giảm hiệu quả nén gọn log.

Trong các phiên bản RabbitMQ hiện đại, kích thước file segment là yếu tố giới hạn chính đối với hiệu năng và việc nén gọn. Tự chỉnh số mục có thể khiến segment trở nên rất lớn trước khi đủ điều kiện nén gọn, và có thể làm chậm việc xóa dữ liệu lỗi thời.

Nếu cần kiểm soát kích thước tối đa của file segment log Raft cho quorum queue, hãy chỉnh cấu hình `quorum_queue.segment_max_size_bytes`.

Nếu bạn đang dùng giá trị `raft.segment_max_entries` tùy chỉnh trong production, hãy cân nhắc bỏ nó và dựa vào giá trị mặc định cùng giới hạn theo kích thước.

<a id="performance-tuning-linux-readahead"></a>
### Tinh chỉnh: readahead trên Linux (Tuning: Linux Readahead)

Ngoài ra, các khối lượng công việc nói trên có nhiều message nhỏ với tốc độ cao có thể hưởng lợi từ `readahead` lớn hơn. Đây là một tham số cấu hình được của thiết bị khối (block device) lưu trữ trên Linux.

Để xem giá trị `readahead` đang có hiệu lực, dùng [`blockdev --getra`](https://man7.org/linux/man-pages/man8/blockdev.8.html) và chỉ định thiết bị khối chứa thư mục dữ liệu của node RabbitMQ:

```bash
# This is JUST AN EXAMPLE.
# The name of the block device in your environment will be different.
#
# Displays effective readahead value device /dev/sda.
sudo blockdev --getra /dev/sda
```

Để cấu hình `readahead`, dùng [`blockdev --setra`](https://man7.org/linux/man-pages/man8/blockdev.8.html) cho thiết bị khối chứa thư mục dữ liệu của node RabbitMQ:

```bash
# This is JUST AN EXAMPLE.
# The name of the block device in your environment will be different.
# Values between 256 and 4096 in steps of 256 are most commonly used.
#
# Sets readahead for device /dev/sda to 4096.
sudo blockdev --setra 4096 /dev/sda
```

# Classic queue (Classic Queues)

> Nguồn: <https://www.rabbitmq.com/docs/classic-queues>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="overview"></a>
## Classic queue là gì (What is a Classic Queue)

Classic queue của RabbitMQ (loại queue ban đầu) là loại queue đa dụng, phù hợp khi an toàn dữ liệu không phải ưu tiên, vì dữ liệu trong classic queue không được nhân bản. Classic queue dùng cách hiện thực queue FIFO **không nhân bản**.

Nếu an toàn dữ liệu là ưu tiên, nên dùng [quorum queue](./03-01-quorum-queues.md) và [stream](../04-streams/04-00-streams.md) thay cho classic queue.

Classic queue là loại queue mặc định, chừng nào loại mặc định của virtual host chưa bị ghi đè.

<a id="features"></a>
## Tính năng của classic queue (Classic Queue Features)

Classic queue hỗ trợ đầy đủ [tính exclusive](./03-00-queues.md), [TTL của queue và message](./03-03-ttl.md), [giới hạn độ dài queue](./03-04-maxlength.md), [độ ưu tiên của message](./03-07-priority.md), [độ ưu tiên của consumer](../02-consuming-messages/02-03-consumer-priority.md), và tuân theo các thiết lập [điều khiển bằng policy](../../how-to-manage-rabbitmq/04-policies-and-parameters/04-01-policies.md).

Classic queue hỗ trợ [dead letter exchange](./03-06-dlx.md), ngoại trừ [dead-letter kiểu at-least-once](./03-01-quorum-queues.md#dead-lettering).

Khác với [quorum queue](./03-01-quorum-queues.md), classic queue không hỗ trợ [xử lý poison message](https://en.wikipedia.org/wiki/Poison_message). Classic queue cũng không hỗ trợ dead-letter kiểu at-least-once như quorum queue.

Hãy dùng [prefetch QoS theo từng consumer](../02-consuming-messages/02-02-consumer-prefetch.md). Prefetch QoS toàn cục đã [bị deprecated](https://www.rabbitmq.com/docs/deprecated-features) và mặc định bị tắt từ RabbitMQ 4.3.

Classic queue không bền và không exclusive cũng bị deprecated và mặc định bị tắt từ RabbitMQ 4.3. Hãy dùng queue durable hoặc [queue exclusive](./03-00-queues.md#exclusive-queues).

Từ RabbitMQ 4.0, classic queue là loại queue không nhân bản. Khi cần tính sẵn sàng cao và an toàn dữ liệu, [quorum queue](./03-01-quorum-queues.md) và [stream](../04-streams/04-00-streams.md) là lựa chọn tốt hơn.

<a id="persistence"></a>
## Lưu trữ bền trong classic queue (Persistence (Durable Storage) in Classic Queues)

Classic queue dùng một index trên đĩa để lưu vị trí của message, cùng một message store để lưu bền message.

Cả [message persistent và transient](../01-publishing-messages/01-00-publishers.md#message-properties) luôn được ghi xuống đĩa, trừ khi:

- queue được khai báo là transient hoặc message là transient
- message nhỏ hơn ngưỡng nhúng (mặc định 4096 byte)
- queue ngắn (queue có thể giữ nhiều nhất 2048 message trong bộ nhớ, tùy tốc độ giao cho consumer)

Nói chung, message không được giữ trong bộ nhớ, trừ khi tốc độ tiêu thụ đủ cao để các message trong bộ nhớ dự kiến được tiêu thụ trong vòng một giây tới. Classic queue giữ tối đa 2048 message trong bộ nhớ, tùy tốc độ giao cho consumer. Message lớn hơn chỉ được đọc vào bộ nhớ khi phải gửi tới consumer.

Message được lưu bền có thể được **nhúng** trong queue hoặc gửi tới **message store dùng chung**. Việc chọn nơi lưu dựa trên kích thước message, tính cả header. Message store dùng chung xử lý message lớn hiệu quả hơn, đặc biệt khi message được gửi tới nhiều queue.

Vị trí của message được ghi vào index của queue. Mỗi queue có một index. Queue chịu trách nhiệm theo dõi vị trí lưu và vị trí trong queue của message, rồi lưu bền thông tin này trong index.

Message nhỏ được ghi vào **message store riêng của queue**.

Message lớn hơn được ghi vào message store dùng chung. Mỗi vhost có hai store như vậy: một cho message persistent và một cho message transient, nhưng chúng thường được xem chung là message store dùng chung. Mọi queue trong vhost dùng cùng message store.

Từ RabbitMQ 4.4, các file mới của store dùng chung có định dạng `.sqs`. Các file `.rdq` hiện có vẫn đọc được và không tự động được ghi lại. Node có file `.sqs` không thể hạ cấp xuống RabbitMQ 4.3 hoặc cũ hơn.

<a id="versions"></a>
## Các phiên bản cài đặt lưu trữ của classic queue (Classic Queue Storage Implementation Versions)

Classic queue dùng cài đặt lưu trữ phiên bản 2. Phiên bản 1 không còn được hỗ trợ.

### Cài đặt classic queue phiên bản 2 (Classic Queue Implementation Version 2)

Index trong phiên bản 2 chỉ dùng file segment và chỉ nạp message từ đĩa khi cần. Nó nạp thêm message dựa trên tốc độ tiêu thụ hiện tại. Phiên bản 2 không nhúng message vào index mà dùng một message store riêng cho từng queue.

Phiên bản 2 được thêm vào trong **RabbitMQ 3.10.0** và cải thiện đáng kể trong **RabbitMQ 3.12.0**. Queue phiên bản 1 không còn được hỗ trợ từ **RabbitMQ 4.0**.

<a id="resource-use"></a>
## Mức dùng tài nguyên của classic queue (Resource Use with Classic Queues)

Classic queue hướng tới thông lượng khá tốt trong đa số tình huống mà không cần cấu hình. Tuy nhiên, đôi khi một chút cấu hình sẽ hữu ích. Phần này trình bày một số giá trị có thể cấu hình, ảnh hưởng tới độ ổn định, thông lượng, độ trễ và đặc tính I/O của node. Bạn cũng nên làm quen với việc [đo hiệu năng bằng PerfTest](https://rabbitmq.github.io/rabbitmq-perf-test/stable/htmlsingle/) để khai thác queue tốt nhất.

Thông tin liên quan:

- [Hướng dẫn cấu hình chính](../../how-to-manage-rabbitmq/02-configuration/02-00-configure.md)
- [Vị trí file và thư mục](../../how-to-manage-rabbitmq/02-configuration/02-01-relocate.md)
- [Tinh chỉnh runtime](../../how-to-manage-rabbitmq/09-operations/09-02-runtime.md)
- [Queue](./03-00-queues.md#runtime-characteristics) và đặc tính runtime của chúng

<a id="file-handles"></a>
### Mức dùng file handle của classic queue (File Handle Usage with Classic Queues)

RabbitMQ server bị giới hạn về [số file handle](../../how-to-manage-rabbitmq/06-networking/06-01-networking.md#open-file-handle-limit) có thể mở. Mỗi kết nối mạng đang chạy cần một file handle, phần còn lại dành cho queue.

Classic queue phiên bản 2 không còn cố thích nghi với số file descriptor thấp như v1. Chúng giả định server được cấu hình giới hạn file descriptor lớn và luôn mở được file handle mới khi cần. Index giữ tối đa 4 file handle mở cùng lúc, còn store riêng của queue giữ 1 file handle mở nhưng có thể mở thêm một cái khi ghi dữ liệu xuống đĩa. Nghĩa là về lý thuyết, mỗi queue cần tới 6 file descriptor để hoạt động đúng. Trong thực tế, chỉ queue bận mới cần nhiều như vậy; các queue khác hoạt động tốt với 3 hoặc 4 file handle.

Vì không dùng hệ thống con quản lý file handle, phiên bản 2 không theo dõi nhiều thống kê I/O như trước, chỉ có số lần đọc và ghi. Có thể lấy các metric khác ở cấp hệ điều hành.

<a id="memory"></a>
### Mức dùng bộ nhớ của classic queue (Memory Footprint with Classic Queues)

Classic queue có thể giữ tối đa 2048 message trong bộ nhớ, tùy tốc độ tiêu thụ. Tuy nhiên, chúng tránh đọc message lớn từ đĩa quá sớm. Trong **RabbitMQ 3.12**, đó là message lớn hơn ngưỡng nhúng (mặc định 4096 byte).

Index và store riêng của queue trong phiên bản 2 có đệm các mục. Với index, điều này thường không đáng lo vì nó chỉ theo dõi metadata. Nhưng store riêng của queue mặc định dùng tới 1MB bộ nhớ (512KB cho bộ đệm ghi và 512KB cho cache). Khi ghi xuống đĩa, store xóa cache trước rồi chuyển các message trong bộ đệm ghi sang cache, tức là thay dữ liệu trong cache bằng dữ liệu của bộ đệm ghi. Vì vậy kích thước của bộ đệm ghi và cache gắn liền với nhau. Có thể cấu hình bằng tham số `classic_queue_store_v2_max_cache_size` của rabbit trong cấu hình nâng cao.

Queue nhàn rỗi sẽ giảm mức dùng bộ nhớ. Đôi khi điều này gây ra những đợt tăng vọt bất ngờ khi thực hiện thao tác ảnh hưởng tới nhiều queue, chẳng hạn định nghĩa policy mới. Khi đó các queue phải cấp phát lại thêm bộ nhớ. Càng nhiều queue thì đợt tăng càng lớn.

Message store dùng chung cần một index. Index mặc định của message store dùng một lượng nhỏ bộ nhớ cho mỗi message trong store.

<a id="msg-store-index-implementations"></a>
## Các cách hiện thực khác cho index của message store (Alternate Message Store Index Implementations)

Như đã nói ở trên, mỗi message ghi vào message store dùng một lượng nhỏ bộ nhớ cho mục index của nó. Index của message store trong RabbitMQ có thể thay thế được, và có những cách hiện thực khác dưới dạng plugin giúp loại bỏ hạn chế này.

Chúng không đi kèm bản phân phối RabbitMQ vì đều dùng native code. Lưu ý rằng các plugin như vậy thường khiến message store chạy chậm hơn.

# Cấu hình lưu bền vững (Persistence Configuration)

> Nguồn: <https://www.rabbitmq.com/docs/persistence-conf>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="overview"></a>
## Tổng quan (Overview)

Hướng dẫn này trình bày vài giá trị cấu hình được ảnh hưởng tới throughput, độ trễ và đặc tính I/O của node. Nên đọc hết hướng dẫn và làm quen với [đo hiệu năng bằng PerfTest](https://rabbitmq.github.io/rabbitmq-perf-test/stable/htmlsingle/) trước khi rút ra kết luận.

Một số hướng dẫn liên quan gồm:

 * [Hướng dẫn cấu hình chính](../02-configuration/02-00-configure.md)
 * [Vị trí file và thư mục](../02-configuration/02-01-relocate.md)
 * [Tinh chỉnh runtime](./09-02-runtime.md)
 * [Queue](../../how-to-use-rabbitmq/03-queues/03-00-queues.md#runtime-characteristics) và đặc tính runtime của chúng
 * [Quorum Queue](../../how-to-use-rabbitmq/03-queues/03-01-quorum-queues.md)
 * [Stream](../../how-to-use-rabbitmq/04-streams/04-00-streams.md)

## Tổng quan về lưu bền vững trong RabbitMQ (Overview of Persistence in RabbitMQ)

Các phiên bản RabbitMQ hiện đại cung cấp vài loại queue cùng với stream:

 * [Quorum queue](../../how-to-use-rabbitmq/03-queues/03-01-quorum-queues.md): nhân bản, durable, hướng tới an toàn dữ liệu
 * [Stream](../../how-to-use-rabbitmq/04-streams/04-00-streams.md): cấu trúc dữ liệu nhân bản, durable, hỗ trợ các thao tác khác (so với queue)
 * Classic queue: loại queue ban đầu, chỉ có một replica từ RabbitMQ 4.0

Các loại queue này có bản triển khai lưu trữ khác nhau, và các thiết lập cấu hình tinh chỉnh được áp dụng cho chúng cũng khác nhau.

<a id="streams"></a>
## Stream (Streams)

Stream dùng cơ chế lưu trữ dựa trên log và giữ rất ít dữ liệu trong memory (chủ yếu là dữ liệu vận hành chưa được ghi xuống đĩa). Dù vậy chúng cho throughput xuất sắc khi client dùng [RabbitMQ Stream Protocol](../../how-to-use-rabbitmq/04-streams/04-01-stream.md).

Vì stream rất nặng về I/O đĩa, throughput của chúng giảm khi message lớn hơn. Chúng hưởng lợi nhiều từ lưu trữ SSD và NVMe hiện đại.

Stream không có tham số lưu trữ nào tinh chỉnh được.

<a id="quorum-queues"></a>
## Quorum queue (Quorum Queues)

Quorum queue dùng cơ chế lưu trữ dựa trên log do bản triển khai Raft của RabbitMQ cung cấp. Chúng giữ rất ít dữ liệu trong memory (chủ yếu là dữ liệu vận hành chưa được ghi xuống đĩa).

Vì quorum queue lưu bền vững mọi dữ liệu xuống đĩa trước khi làm bất cứ điều gì, nên dùng đĩa nhanh nhất có thể.

Do bản chất nặng về I/O đĩa của quorum queue, throughput của chúng giảm khi kích thước message tăng.

Thiết lập chính liên quan tới lưu trữ có thể ảnh hưởng tới mức dùng tài nguyên của quorum queue là giới hạn kích thước segment của write-ahead log (WAL), tức giới hạn mà tại đó bảng WAL trong memory được chuyển xuống đĩa. Nói cách khác, mỗi quorum queue có thể giữ tối đa chừng đó dữ liệu message trong memory khi tải ổn định.

Có thể điều khiển giới hạn này:

```ini
# Flush current WAL file to a segment file on disk once it reaches 32 MiB in size
raft.wal_max_size_bytes = 32000000
```

> **Quan trọng (important)**
>
> Vì không có gì bảo đảm memory được [runtime](./09-02-runtime.md) giải phóng ngay, nên cấp cho node RabbitMQ lượng memory ít nhất gấp 3 lần giới hạn kích thước file WAL đang có hiệu lực. Hệ thống throughput cao cần nhiều hơn. 4 lần là điểm khởi đầu tốt cho các hệ thống đó.

<a id="classic-queues"></a>
## Classic queue (Classic Queues)

<a id="queue-version"></a>
### Phiên bản queue (Queue Version)

Classic queue dùng bản triển khai lưu trữ phiên bản 2. Message nhỏ được ghi vào kho message riêng của từng queue; message lớn hơn dùng kho chung trong mỗi virtual host. Ngưỡng được điều khiển bởi `queue_index_embed_msgs_below` (mặc định: 4096 byte, gồm cả property và header).

Xem chi tiết ở [lưu bền vững của classic queue](../../how-to-use-rabbitmq/03-queues/03-02-classic-queues.md#persistence).

<a id="limits"></a>
## Các giới hạn của hệ điều hành và runtime có ảnh hưởng (OS and Runtime Limits Affecting)

Việc lưu bền vững có thể kém hiệu năng vì bộ lưu bị giới hạn số file handle hoặc async thread nó dùng được. Trong cả hai trường hợp, điều này có thể xảy ra khi bạn có nhiều queue cần truy cập đĩa cùng lúc.

<a id="file-handles"></a>
### Quá ít file handle (Too Few File Handles)

Server RabbitMQ bị giới hạn [số file handle](../06-networking/06-01-networking.md#open-file-handle-limit) nó mở được. Mỗi connection mạng đang chạy cần một file handle, phần còn lại dành cho queue dùng. Nếu số queue truy cập đĩa nhiều hơn số file handle còn lại sau khi đã tính các connection mạng, các queue đó sẽ chia sẻ file handle với nhau; mỗi queue được dùng một file handle trong một lúc trước khi nó bị lấy lại và giao cho queue khác.

Điều này ngăn server bị crash do có quá nhiều queue truy cập đĩa, nhưng có thể trở nên tốn kém. Management plugin có thể hiển thị thống kê I/O của từng node trong cluster; ngoài tốc độ đọc, ghi, seek, v.v., nó còn hiển thị tốc độ luân chuyển file handle, tức tốc độ file handle được tái sử dụng theo cách này. Một server bận có quá ít file handle có thể thực hiện hàng trăm lần mở lại mỗi giây, khi đó hiệu năng của nó có khả năng tăng rõ rệt nếu được cấp thêm file handle.

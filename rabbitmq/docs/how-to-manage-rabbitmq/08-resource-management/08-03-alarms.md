# Memory alarm và disk alarm (Memory and Disk Alarms)

> Nguồn: <https://www.rabbitmq.com/docs/alarms>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="overview"></a>
## Tổng quan (Overview)

Trong lúc hoạt động, node RabbitMQ tiêu thụ lượng [memory](./08-02-memory-use.md) và dung lượng đĩa thay đổi theo workload. Khi mức dùng tăng vọt, cả memory lẫn dung lượng đĩa trống đều có thể đạt mức nguy hiểm. Với memory, node có thể bị kết thúc bởi cơ chế dừng tiến trình khi thiếu memory của hệ điều hành (ví dụ "OOM killer" trên Linux). Với dung lượng đĩa trống, node có thể hết dung lượng đĩa, nghĩa là nó không thực hiện được nhiều thao tác nội bộ.

> *Ghi chú của người dịch:* ở câu cuối, nguồn viết "run out of memory" dù đang nói về đĩa; bản dịch sửa thành hết dung lượng đĩa.

Để giảm khả năng xảy ra các tình huống này, RabbitMQ có hai ngưỡng (watermark) tài nguyên cấu hình được. Khi chạm ngưỡng, RabbitMQ chặn các connection publish message.

Cụ thể hơn, RabbitMQ chặn các connection publish message để tránh bị hệ điều hành kết thúc (out-of-memory killer) hoặc dùng hết dung lượng đĩa trống:

 * Khi [mức dùng memory](./08-02-memory-use.md) vượt trên ngưỡng (giới hạn) được cấu hình
 * Khi [dung lượng đĩa trống](./08-05-disk-alarms.md) xuống dưới ngưỡng (giới hạn) được cấu hình

Node tạm thời _chặn_ các connection publish bằng cách ngừng đọc từ [connection của client](../../how-to-use-rabbitmq/07-protocols/07-02-connections.md). Các connection chỉ dùng để *tiêu thụ* message sẽ không bị chặn.

Việc [giám sát heartbeat](../../how-to-use-rabbitmq/07-protocols/07-04-heartbeats.md) của connection cũng bị tắt. Mọi connection mạng sẽ hiện trong `rabbitmqctl` và management UI là `blocking`, nghĩa là chúng chưa thử publish nên có thể tiếp tục, hoặc `blocked`, nghĩa là chúng đã publish và giờ bị tạm dừng. Các client tương thích sẽ được [thông báo](#client-notifications) khi bị chặn.

Các connection chỉ tiêu thụ không bị resource alarm chặn; việc giao message tới chúng tiếp tục như thường.

<a id="client-notifications"></a>
## Thông báo cho client (Client Notifications)

Các client library hiện đại hỗ trợ [thông báo connection.blocked](../../how-to-use-rabbitmq/01-publishing-messages/01-05-connection-blocked.md) (một phần mở rộng giao thức), nên ứng dụng có thể theo dõi khi nào mình bị chặn.

<a id="effects-on-clusters"></a>
## Alarm trong cluster (Alarms in Clusters)

Khi chạy RabbitMQ trong cluster, memory alarm và disk alarm có phạm vi toàn cluster; nếu một node vượt giới hạn thì mọi node đều chặn connection.

Mục đích là dừng producer nhưng để consumer tiếp tục không bị ảnh hưởng. Tuy nhiên, vì giao thức cho phép producer và consumer hoạt động trên cùng một channel, và trên các channel khác nhau của một connection, logic này không thể hoàn hảo. Trên thực tế, điều đó không gây vấn đề gì cho phần lớn ứng dụng, vì việc hãm chỉ thể hiện ra như một độ trễ. Dù vậy, nếu các yếu tố thiết kế khác cho phép, nên dùng mỗi connection chỉ để publish hoặc chỉ để tiêu thụ.

<a id="data-safety"></a>
## Ảnh hưởng tới an toàn dữ liệu (Effects on Data Safety)

Khi alarm có hiệu lực, các connection publish bị chặn bởi TCP back pressure. Trên thực tế, điều này nghĩa là thao tác publish cuối cùng sẽ timeout hoặc thất bại hẳn. Nhà phát triển ứng dụng phải chuẩn bị xử lý các thất bại như vậy và dùng [publisher confirm](../../how-to-use-rabbitmq/05-channels-and-reliability/05-02-confirms.md) để theo dõi message nào đã được RabbitMQ tiếp nhận và xử lý thành công.

<a id="file-descriptors"></a>
## Hết file descriptor (Running Out of File Descriptors)

Khi server sắp dùng hết số file descriptor mà hệ điều hành cấp cho nó, nó sẽ từ chối connection của client. Xem [hướng dẫn về mạng](../06-networking/06-01-networking.md) để biết thêm.

<a id="transient-flow-control"></a>
## Flow control tạm thời (Transient Flow Control)

Khi client cố publish nhanh hơn mức server nhận được message, chúng rơi vào [flow control](./08-06-flow-control.md) tạm thời.

<a id="related-topics"></a>
## Các chủ đề liên quan (Relevant Topics)

 * [Xác định cái gì dùng memory](./08-02-memory-use.md) trên một node đang chạy
 * [Memory alarm](./08-04-memory.md)
 * [Alarm dung lượng đĩa trống](./08-05-disk-alarms.md)
 * [Cách client xác định mình có bị chặn không](../../how-to-use-rabbitmq/01-publishing-messages/01-05-connection-blocked.md)

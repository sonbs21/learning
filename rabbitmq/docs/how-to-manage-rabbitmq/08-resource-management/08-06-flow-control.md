# Flow control (Flow Control)

> Nguồn: <https://www.rabbitmq.com/docs/flow-control>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="overview"></a>
## Tổng quan (Overview)

Hướng dẫn này trình bày cơ chế back pressure mà node RabbitMQ áp dụng cho các connection publish để tránh [mức dùng memory](./08-02-memory-use.md) tăng không kiểm soát. Cơ chế này cần thiết vì một số thành phần trong node có thể không theo kịp các publisher đặc biệt nhanh, do chúng phải làm nhiều việc hơn đáng kể so với client publish (vd. nhân bản dữ liệu tới N node khác hoặc lưu xuống đĩa).

<a id="flow-control"></a>
## Flow control hoạt động thế nào (How Does Flow Control Work)

RabbitMQ giảm tốc độ các connection publish quá nhanh khiến queue không theo kịp. Không cần cấu hình gì.

Connection đang bị flow control sẽ hiện trạng thái `flow` trong `rabbitmqctl`, management UI và phản hồi HTTP API. Nghĩa là connection đang bị chặn và bỏ chặn nhiều lần mỗi giây, để giữ tốc độ message vào ở mức mà phần còn lại của server (vd. các queue mà message được định tuyến tới) xử lý được.

Nói chung, connection đang bị flow control không nên thấy khác biệt gì so với khi chạy bình thường; trạng thái `flow` là để báo cho quản trị viên biết tốc độ publish đang bị hạn chế, còn từ góc nhìn của client thì nó chỉ giống như băng thông mạng tới server thấp hơn thực tế.

Các thành phần khác ngoài connection cũng có thể ở trạng thái `flow`. Channel, queue và các phần khác của hệ thống có thể áp dụng flow control, và nó cuối cùng lan ngược về các connection publish.

Để tìm hiểu xem consumer và [thiết lập prefetch](../../how-to-use-rabbitmq/05-channels-and-reliability/05-02-confirms.md) có phải là yếu tố hạn chế chính không, [hãy xem các metric liên quan](https://www.rabbitmq.com/blog/2014/04/14/finding-bottlenecks-with-rabbitmq-3-3). Xem hướng dẫn [Giám sát và health check](../../how-to-monitor-rabbitmq/monitoring.md) để biết thêm.

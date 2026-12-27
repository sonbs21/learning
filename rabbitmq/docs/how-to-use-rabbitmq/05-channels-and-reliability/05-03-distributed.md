# RabbitMQ phân tán (Distributed RabbitMQ)

> Nguồn: <https://www.rabbitmq.com/docs/distributed>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="overview"></a>
## Tổng quan (Overview)

AMQP 0-9-1, AMQP 1.0 và các giao thức nhắn tin khác mà RabbitMQ hỗ trợ qua plugin (ví dụ STOMP) dĩ nhiên vốn mang tính phân tán: ứng dụng hầu như luôn kết nối tới RabbitMQ trên một máy ở xa.

Thường thì cần hoặc nên làm cho chính broker RabbitMQ cũng phân tán. Có ba cách để làm việc đó: clustering, Federation và Shovel plugin. Trang này điểm qua từng cách.

Lưu ý rằng ba cách này không loại trừ nhau và có thể kết hợp: có thể nối các cluster với nhau bằng Federation hoặc Shovel, hoặc cả hai.

<a id="clustering"></a>
## Clustering

[Clustering](../../how-to-manage-rabbitmq/07-clustering/07-01-clustering.md) nối nhiều máy với nhau để [tạo thành một cluster](../../how-to-manage-rabbitmq/07-clustering/07-02-cluster-formation.md). Giao tiếp giữa các node diễn ra trong suốt với client. Thiết kế của clustering giả định rằng kết nối mạng tương đối tin cậy và có độ trễ ở mức mạng LAN.

Mọi node trong cluster phải chạy phiên bản RabbitMQ và [Erlang](https://www.rabbitmq.com/docs/which-erlang) tương thích với nhau.

Các node xác thực với nhau bằng [một khóa bí mật chia sẻ trước](../../how-to-manage-rabbitmq/07-clustering/07-01-clustering.md#erlang-cookie), thường do công cụ tự động triển khai cài đặt.

Virtual host, exchange, user và quyền được [tự động nhân bản](../../how-to-manage-rabbitmq/07-clustering/07-01-clustering.md#cluster-membership) trên mọi node trong cluster. Queue có thể nằm trên một node duy nhất, hoặc nhân bản nội dung để có tính sẵn sàng cao hơn. [Quorum queue](../03-queues/03-01-quorum-queues.md) là loại queue hiện đại có nhân bản, chú trọng an toàn dữ liệu. [Stream](../04-streams/04-00-streams.md) là một kiểu dữ liệu nhắn tin khác có nhân bản, cho phép tiêu thụ (đọc) lặp lại.

Client kết nối tới bất kỳ node nào trong cluster đều có thể [dùng mọi queue không exclusive trong cluster](../../how-to-manage-rabbitmq/07-clustering/07-01-clustering.md#clustering-and-clients), ngay cả khi queue không nằm trên node đó.

Gộp node thành cluster có thể giúp cải thiện tính sẵn sàng, an toàn dữ liệu của nội dung queue, và phục vụ được nhiều connection đồng thời hơn. Các hướng dẫn [Clustering](../../how-to-manage-rabbitmq/07-clustering/07-01-clustering.md), [Quorum Queues](../03-queues/03-01-quorum-queues.md) và [Streams](../04-streams/04-00-streams.md) trình bày chi tiết hơn về những chủ đề này.

<a id="federation"></a>
## Federation

[Federation](../06-plugins/06-02-federation.md) cho phép exchange hoặc queue trên một broker nhận message được publish tới exchange hoặc queue trên broker khác (các broker có thể là máy riêng lẻ hoặc cluster). Giao tiếp diễn ra qua AMQP (có thể dùng SSL), nên để hai exchange hoặc queue federate với nhau, chúng phải được cấp user và quyền phù hợp.

Các exchange federate được nối bằng các link điểm-điểm một chiều. Mặc định, message chỉ được chuyển tiếp qua link federation một lần, nhưng có thể tăng số này để có topology định tuyến phức tạp hơn. Một số message có thể không được chuyển tiếp qua link: nếu message sẽ không được định tuyến tới queue nào sau khi tới exchange federate, nó sẽ không được chuyển tiếp ngay từ đầu.

Các queue federate cũng được nối bằng các link điểm-điểm một chiều. Message được di chuyển giữa các queue federate với số lần tùy ý để đi theo consumer.

Thông thường, dùng federation để liên kết các broker qua internet cho nhắn tin pub/sub và work queue.

<a id="shovel"></a>
## Shovel (Shovels)

Về mặt khái niệm, nối các broker bằng [Shovel plugin](../06-plugins/06-06-shovel.md) tương tự nối bằng Federation. Tuy nhiên, plugin này hoạt động ở mức thấp hơn.

Trong khi federation hướng tới việc phân tán exchange và queue theo một cách đã định sẵn, shovel chỉ đơn giản tiêu thụ message từ một queue trên broker này và chuyển tiếp chúng tới một exchange trên broker khác.

Thông thường, dùng shovel để liên kết các broker qua internet khi cần nhiều quyền kiểm soát hơn so với federation.

[Dynamic shovel](../06-plugins/06-07-shovel-dynamic.md) cũng hữu ích để di chuyển message theo nhu cầu phát sinh trên một broker.

<a id="summary"></a>
## Tóm tắt (Summary)

| Federation và/hoặc Shovel | Clustering |
| --- | --- |
| Các broker tách biệt về logic và có thể có chủ sở hữu khác nhau. | Cluster tạo thành một broker logic duy nhất. |
| Các broker có thể chạy phiên bản RabbitMQ và Erlang khác nhau (và không tương thích ở một số điểm). | Các node phải chạy phiên bản RabbitMQ và Erlang tương thích. |
| Có thể nối các broker qua link WAN không tin cậy. Giao tiếp qua AMQP 0-9-1 (có thể bảo mật bằng [TLS](../../how-to-manage-rabbitmq/06-networking/06-02-ssl.md)), cần thiết lập user và quyền phù hợp. | Các broker phải được nối qua link LAN tương đối tin cậy. Các node xác thực với nhau bằng khóa bí mật chung và có thể [dùng link có TLS](../../how-to-manage-rabbitmq/07-clustering/07-04-clustering-ssl.md). |
| Có thể nối các broker theo bất kỳ topology nào bạn sắp đặt. Link có thể một chiều hoặc hai chiều. | Mọi node nối với mọi node khác theo cả hai chiều. |
| Ưu tiên tính sẵn sàng và khả năng chịu phân vùng (AP) theo [định lý CAP](http://en.wikipedia.org/wiki/CAP_theorem). | Ưu tiên tính nhất quán và khả năng chịu phân vùng (CP) theo [định lý CAP](http://en.wikipedia.org/wiki/CAP_theorem). |
| Một số exchange trong broker có thể được federate, số khác có thể là cục bộ. | Clustering là tất cả hoặc không gì cả. |
| Client kết nối tới một broker chỉ dùng được các queue không exclusive trong broker đó. | Client kết nối tới bất kỳ node nào đều dùng được queue không exclusive trên mọi node. |

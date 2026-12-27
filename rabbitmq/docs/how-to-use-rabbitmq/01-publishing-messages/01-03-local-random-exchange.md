# Local Random Exchange

> Nguồn: <https://www.rabbitmq.com/docs/local-random-exchange>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="overview"></a>
## Tổng quan (Overview)

Local random exchange là loại exchange mới trong RabbitMQ 4.0, được thiết kế chủ yếu cho trường hợp request-reply ("RPC"). Với loại exchange này, message luôn được giao tới một queue cục bộ (local), nhờ đó bảo đảm độ trễ tối thiểu cho publisher. Nếu có nhiều queue cục bộ được bind với exchange, một trong số đó được chọn ngẫu nhiên để nhận message.

<a id="motivation"></a>
### Động lực (Motivation)

> **Mẹo (tip)**
>
> Loại Local Random Exchange được thiết kế để dùng cùng queue exclusive, tạo thành tổ hợp có độ trễ thấp hơn cho các khối lượng công việc request-reply ("RPC").

> **Quan trọng (important)**
>
> Thiết kế của loại exchange này giả định rằng số consumer request-reply ít nhất bằng số node trong cluster. Nếu không, một số message được publish **sẽ bị loại bỏ**.

Request/reply, thường gọi là RPC, là mẫu phổ biến khi dùng message broker như RabbitMQ. Một trường hợp thường gặp là kiến trúc microservice, trong đó một service yêu cầu dữ liệu từ service khác. Mẫu này được trình bày trong [tutorial 6](https://www.rabbitmq.com/tutorials).

Các yêu cầu chính để hỗ trợ tình huống này gồm:

1. Độ trễ thấp: publisher có thể phải chờ có response mới làm tiếp được, nên message cần tới consumer càng nhanh càng tốt. Với các loại exchange khác, queue có thể nằm trên node khác, tức là thêm một chặng mạng để giao message. Local random exchange giải quyết vấn đề này bằng cách luôn giao message tới queue cục bộ. Nếu không có queue cục bộ nào được bind với exchange, message sẽ không được giao.

2. Khả năng mở rộng: có thể thêm instance ứng dụng để xử lý nhiều request hơn. Bind thêm queue với local random exchange sẽ tự động trải request ra nhiều queue hơn. Consumer có thể dùng queue exclusive để bảo đảm queue nằm trên cùng node.

Tổ hợp local random exchange và [queue exclusive](../03-queues/03-00-queues.md#exclusive-queues) bảo đảm quá trình publish và tiêu thụ diễn ra mà message không phải chuyển giữa các node trong cluster. Điều này bảo đảm độ trễ tối thiểu, nhưng đòi hỏi mỗi node trong cluster có ít nhất một queue cục bộ được bind với exchange loại này. Vì vậy, số instance ứng dụng, cụ thể là số consumer request/reply ("RPC"), được kỳ vọng (và cần phải) lớn hơn số node trong cluster.

<a id="usage"></a>
## Cách dùng local random exchange (How to Use Local Random Exchange)

Phần này minh họa hành vi của loại exchange này bằng một bài thử tải dựa trên [PerfTest](https://perftest.rabbitmq.com/).

PerfTest sẽ mô phỏng các ứng dụng client. Bài thử này **cần** một cluster nhiều node. Trong ví dụ dưới đây, ta giả định mọi node chạy trên `localhost`, lắng nghe ở ba cổng liên tiếp từ 5672 đến 5674.

Cần chỉnh lại các URI bên dưới nếu cluster không chạy cục bộ hoặc dùng cổng khác.

Giả sử cluster có 3 node, các lệnh sau khởi động 5 consumer: 2 trên node thứ nhất, 2 trên node thứ hai và chỉ 1 trên node thứ ba:

```shell
perf-test -H amqp://localhost:5672 --producers 0 --exchange rpc -t x-local-random --exclusive --routing-key ''
perf-test -H amqp://localhost:5672 --producers 0 --exchange rpc -t x-local-random --exclusive --routing-key ''
perf-test -H amqp://localhost:5673 --producers 0 --exchange rpc -t x-local-random --exclusive --routing-key ''
perf-test -H amqp://localhost:5673 --producers 0 --exchange rpc -t x-local-random --exclusive --routing-key ''
perf-test -H amqp://localhost:5674 --producers 0 --exchange rpc -t x-local-random --exclusive --routing-key ''
```

PerfTest sẽ khai báo các queue exclusive và bind chúng với exchange `rpc` loại `x-local-random` (exchange này cũng được khai báo luôn). Local random exchange không cho phép dùng routing key khi bind queue, nên ở trên phải dùng tùy chọn `--routing-key ''` để ghi đè giá trị mặc định của PerfTest.

Routing key đằng nào cũng bị bỏ qua khi định tuyến message, và việc không có nó cho phép thực hiện một số tối ưu hiệu năng.

Tiếp theo, cần khởi động một số producer. Ví dụ này dùng hai producer với tốc độ publish khác nhau:

```shell
perf-test -H amqp://localhost:5672 --consumers 0 --exchange rpc -t x-local-random --rate 100
perf-test -H amqp://localhost:5673 --consumers 0 --exchange rpc -t x-local-random --rate 20
```

Lúc này tab Queues trong Management UI sẽ hiển thị tương tự như sau:

![Hiệu ứng của Local Random Exchange](https://raw.githubusercontent.com/rabbitmq/rabbitmq-website/main/static/img/local-random-exchange.png)

Đúng như mong đợi, mỗi queue trên node `rabbit-1` (cổng 5672) nhận khoảng 50 message mỗi giây, mỗi queue trên `rabbit-2` (cổng 5673) nhận khoảng 10 message mỗi giây, còn consumer trên `rabbit-3` (cổng 5674) không nhận message nào vì không có publisher cục bộ.

<a id="limitations"></a>
## Lưu ý và hạn chế (Caveats and Limitations)

> **Cảnh báo (warning)**
>
> Đặt load balancer phía trước RabbitMQ sẽ khiến việc dùng loại exchange này một cách hiệu quả gần như không thể.

- Thiết kế của loại exchange này giả định rằng mỗi node trong cluster đều có consumer trực tuyến. Nếu không, message publish trên node không có consumer sẽ bị loại bỏ.

  Cách tốt nhất để bảo đảm điều đó là cấu hình mỗi consumer kết nối tới một node cụ thể. Nếu node đó không khả dụng, các consumer này cũng sẽ (và được kỳ vọng là) không khả dụng.

- Phía publisher linh hoạt hơn: nếu publisher kết nối lại tới node khác, tải trên node đó sẽ tăng, nhưng luồng message và định tuyến vẫn hoạt động. Tuy vậy, vẫn đáng cân nhắc cấu hình publisher chỉ kết nối tới một node cụ thể. Giống khuyến nghị cho consumer ở trên, nếu node không khả dụng thì publisher loại này cũng vậy.

  Có thể dùng [cờ `mandatory`](./01-00-publishers.md#unroutable) khi publish. Message như vậy sẽ được trả lại publisher nếu không định tuyến được. Nhờ đó phát hiện được tình huống node mà publisher kết nối tới không có consumer nào. Publisher confirm là không cần thiết với RPC.

- Đặt load balancer phía trước RabbitMQ sẽ khiến việc dùng hiệu quả loại exchange này gần như không thể, vì khó bảo đảm consumer có mặt trên mọi node và trải đều giữa chúng (điều này không bắt buộc, nhưng tối ưu để dùng tài nguyên đồng đều hơn). Vì vậy, rất nên kết nối trực tiếp tới các node RabbitMQ.

- Trong kiến trúc này queue không nhất thiết phải exclusive, nhưng dùng exclusive có thể giúp một số thao tác đơn giản hơn.

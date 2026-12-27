# Hỗ trợ độ ưu tiên trong queue (Priority Support in Queues)

> Nguồn: <https://www.rabbitmq.com/docs/priority>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

## Kiến thức cần có (Pre-requisites)

Hướng dẫn này giả định bạn đã quen với những điều cốt lõi của RabbitMQ:

- [Các bài tutorial](https://www.rabbitmq.com/tutorials/)
- Hướng dẫn chính về [Queue](./03-00-queues.md)
- [Hướng dẫn Consumers](../02-consuming-messages/02-00-consumers.md)

Hãy tham khảo các hướng dẫn trên.

<a id="overview"></a>
## Priority queue là gì (What is a Priority Queue)

Classic queue và [quorum queue](./03-01-quorum-queues.md#priorities) trong RabbitMQ hỗ trợ độ ưu tiên. Chế độ hoạt động chuẩn của queue là FIFO (vào trước, ra trước). Nghĩa là, tạm bỏ qua prefetch, [consumer cạnh tranh](https://www.rabbitmq.com/tutorials/tutorial-two-python) và [việc đưa lại vào queue và giao lại](../05-channels-and-reliability/05-02-confirms.md#consumer-nacks-requeue), RabbitMQ giao message cho consumer theo đúng thứ tự chúng vào queue.

Hành vi chuẩn này thay đổi với những queue được cấu hình dùng độ ưu tiên. Để ngắn gọn, các queue như vậy, cả classic lẫn quorum, được gọi là "priority queue" trong hướng dẫn này và phần còn lại của tài liệu RabbitMQ.

Priority queue giao message theo thứ tự độ ưu tiên. Độ ưu tiên của message là một số nguyên dương do [publisher](../01-publishing-messages/01-00-publishers.md) đặt lúc publish.

Xét một queue có ba message A, B và C, được publish với độ ưu tiên bằng nhau và vào một classic queue "thông thường" theo thứ tự đó:

| Message | Thứ tự vào queue | Độ ưu tiên |
|---------|------------------|----------|
| A       | 1                | 1        |
| B       | 2                | 1        |
| C       | 3                | 1        |

Các message này được gửi tới một (hoặc nhiều) consumer theo thứ tự: A, B, C.

Giờ xét một priority queue có cùng các message đó nhưng độ ưu tiên khác nhau:

| Message | Thứ tự vào queue | Độ ưu tiên |
|---------|------------------|----------|
| A       | 1                | 1        |
| B       | 2                | 3        |
| C       | 3                | 2        |

Khác với hành vi giao FIFO chuẩn, các message này được gửi tới một (hoặc nhiều) consumer theo thứ tự khác: B, C, A, đúng theo độ ưu tiên.

Trong thực tế, thứ tự giao có thể thay đổi đôi chút khi priority queue có consumer cạnh tranh, có message được đưa lại vào queue, hoặc có [tự động đưa lại vào queue](../05-channels-and-reliability/05-02-confirms.md#automatic-requeueing) khi consumer mất kết nối hay ứng dụng consumer bị lỗi.

<a id="alternatives"></a>
## Trước khi dùng priority queue: cân nhắc giải pháp thay thế (Before Adopting Priority Queues: Consider the Alternatives)

Hành vi giao message của priority queue khó suy luận hơn nhiều so với hành vi FIFO chuẩn, đặc biệt khi consumer thường xuyên [đưa message lại vào queue](../05-channels-and-reliability/05-02-confirms.md#consumer-nacks-requeue). Vì vậy, cần cân nhắc xem một giải pháp đơn giản hơn có phù hợp hơn không.

Priority queue thường được dùng để tránh một vấn đề kinh điển của hệ thống queue: [head-of-line blocking](https://en.wikipedia.org/wiki/Head-of-line_blocking) (phần tử đầu hàng chặn các phần tử sau). Tuy nhiên, có một số giải pháp thay thế nên xem xét trước:

1. Dùng nhiều queue thay vì một. "Một queue khổng lồ duy nhất" (Single Giant Queue™) là một trong những anti-pattern phổ biến nhất khi dùng queue
2. Với các consumer cạnh tranh trên một queue, dùng channel riêng với [giá trị prefetch](../05-channels-and-reliability/05-02-confirms.md#channel-qos-prefetch) riêng lớn hơn 1, để prefetch cạn không chặn luồng giao message
3. Dùng [stream](../04-streams/04-00-streams.md) thay cho queue. Stream có kiểu tiêu thụ khác và hỗ trợ tiêu thụ lặp lại
4. Trong một số ít tình huống, [độ ưu tiên của consumer](../05-channels-and-reliability/05-02-confirms.md#channel-qos-prefetch) có thể dễ suy luận hơn priority queue

Ví dụ, bộ ba queue `priority.low`, `priority.medium` và `priority.high` có thể tránh head-of-line blocking mà vẫn giữ hành vi giao chuẩn, đồng thời có thêm lợi ích là [song song hóa tốt hơn lúc chạy](./03-00-queues.md#runtime-characteristics).

<a id="declaration"></a>
## Khai báo và khoảng độ ưu tiên được hỗ trợ (Declaration and Supported Priority Ranges)

<a id="classic-queues"></a>
### Classic queue (Classic Queues)

Classic queue hỗ trợ độ ưu tiên trong khoảng [0, 255].

Riêng với classic queue, giá trị ưu tiên cao hơn sẽ tốn nhiều CPU và bộ nhớ hơn: RabbitMQ phải duy trì bên trong một queue con cho mỗi mức ưu tiên, từ 1 tới giá trị tối đa đã cấu hình cho queue.

> **Mẹo (tip)**
>
> Với classic queue, rất nên dùng số mức ưu tiên có một chữ số. Như vậy là đủ cho gần như mọi trường hợp và có chi phí hợp lý cho mỗi queue.

### Cấu hình số mức ưu tiên tối đa (Configuring the Maximum Number of Priorities)

Có thể cấu hình số mức ưu tiên tối đa của classic queue bằng [đối số tùy chọn](./03-00-queues.md#optional-arguments) do client cung cấp.

Khai báo queue là priority queue [bằng policy](#using-policies) [không được hỗ trợ theo thiết kế](#using-policies). Lý do có ở phần [Vì sao không hỗ trợ định nghĩa priority queue bằng policy](#using-policies).

### Dùng đối số tùy chọn do client cung cấp (Using Client-provided Optional Arguments)

Để khai báo priority queue, dùng đối số tùy chọn `x-max-priority`. Đối số này phải là số nguyên dương trong khoảng [1, 255]. Tuy nhiên, như đã giải thích ở trên, rất nên dùng từ 2 đến 4 mức ưu tiên.

Ví dụ, với Java client:

```java
Channel ch = ...;
Map<String, Object> args = new HashMap<String, Object>();
// Recommendation: use values from 2 to 4 for the maximum number of priorities
args.put("x-max-priority", 4);
ch.queueDeclare("my-priority-queue", true, false, false, args);
```

Sau đó publisher có thể publish message có độ ưu tiên bằng trường `priority` của `basic.properties`. Số lớn hơn nghĩa là ưu tiên cao hơn.

<a id="quorum-queues"></a>
### Quorum queue (Quorum Queues)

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

<a id="behaviour"></a>
## Hành vi của priority queue (Priority Queue Behaviour)

Đặc tả AMQP 0-9-1 hơi mơ hồ về cách độ ưu tiên nên hoạt động. Nó nói rằng mọi queue PHẢI hỗ trợ ít nhất 2 mức ưu tiên, và CÓ THỂ hỗ trợ tới 10. Nó không định nghĩa cách xử lý message không có thuộc tính priority.

Mặc định, classic queue của RabbitMQ không hỗ trợ độ ưu tiên. Khi tạo priority queue, bạn có thể chọn mức ưu tiên tối đa tùy ý. Khi chọn, cần cân nhắc các yếu tố sau:

- Mỗi mức ưu tiên của mỗi queue tốn một ít bộ nhớ và đĩa. Ngoài ra còn tốn thêm CPU, đặc biệt khi tiêu thụ, nên bạn có lẽ không muốn tạo quá nhiều mức.

- Trường `priority` của message được định nghĩa là byte không dấu, nghĩa là giá trị không thể nằm ngoài khoảng [0, 255].

- Message không có thuộc tính `priority` được coi như có độ ưu tiên 0. Message có độ ưu tiên cao hơn mức tối đa của queue được coi như publish với mức tối đa.

### Đặc điểm riêng của quorum queue (Quorum Queue Specifics)

#### Số message theo từng mức ưu tiên (Per-Priority Message Counts)

Mỗi mức ưu tiên có số đếm message riêng, hiển thị trong Management UI. Nhờ đó người vận hành theo dõi được độ sâu của queue theo từng mức ưu tiên và bảo đảm message ưu tiên cao không bị kẹt sau message ưu tiên thấp.

<a id="returned-messages"></a>
#### Giao lại message bị trả lại (Redelivery of Returned Messages)

Khi message bị trả lại queue (qua `reject`, `nack` hoặc `modify`), nó không giữ độ ưu tiên ban đầu. Thay vào đó, nó được thêm vào hàng đợi các message bị trả lại và được đưa lại vào queue theo đúng thứ tự trả lại, bất kể độ ưu tiên.

<a id="priority-aware-message-expiration"></a>
#### Hết hạn message có xét độ ưu tiên (Priority-Aware Message Expiration)

Việc quét message hết hạn (TTL) chạy trên mọi mức ưu tiên, bảo đảm message hết hạn theo đúng thứ tự bất kể mức ưu tiên. Với mỗi mức, việc quét chỉ xử lý message cho tới khi gặp message đầu tiên chưa hết hạn. Nhờ vậy message ưu tiên thấp không cản trở việc hết hạn của message ưu tiên cao đã vượt TTL.

<a id="resource-starvation"></a>
## Message ưu tiên thấp và vấn đề đói tài nguyên (Low Message Priority and the Resource Starvation Problem)

Một vấn đề thường gặp khi giao message theo độ ưu tiên là [đói tài nguyên (starvation)](https://en.wikipedia.org/wiki/Starvation_(computer_science)). Trong ngữ cảnh priority queue, điều này nghĩa là chỉ message ưu tiên cao được giao, còn message ưu tiên thấp không bao giờ được giao.

Classic queue ngăn tình trạng này bằng cách quay vòng qua các queue con: mỗi chu kỳ giao rút hết queue con ưu tiên cao nhất trước, rồi tới mức kế tiếp, cho đến mức thấp nhất. Message ưu tiên cao vào queue giữa chu kỳ được giữ lại tới chu kỳ sau, nên các mức thấp không bao giờ bị đói.

Từ RabbitMQ 4.3, quorum queue dùng độ ưu tiên nghiêm ngặt, không xen kẽ như vậy: một luồng liên tục message ưu tiên cao sẽ trì hoãn message ưu tiên thấp vô thời hạn. Với khối lượng công việc cần bảo đảm một phần xử lý cho message ưu tiên thấp, nên dùng queue riêng cho từng nhóm ưu tiên (xem [Trước khi dùng priority queue](#alternatives)).

Các phiên bản trước giao một tỉ lệ cố định message ưu tiên thường cho mỗi lô message ưu tiên cao.

<a id="resource-usage"></a>
## Số mức ưu tiên tối đa và mức dùng tài nguyên (Maximum Number of Priorities and Resource Usage)

Với môi trường publish có độ ưu tiên và dùng priority queue, rất nên dùng **số mức ưu tiên nhỏ, chỉ một chữ số**.

Với classic queue, dùng nhiều mức ưu tiên hơn sẽ tốn nhiều CPU hơn do dùng nhiều tiến trình Erlang hơn. [Việc lập lịch của runtime](../../how-to-manage-rabbitmq/09-operations/09-02-runtime.md) cũng bị ảnh hưởng.

<a id="interaction-with-consumers"></a>
## Priority queue hoạt động với consumer thế nào (How Priority Queues Work with Consumers)

Nếu consumer kết nối tới một priority queue trống rồi sau đó mới có message được publish vào, các message có thể không phải chờ chút nào trong queue trước khi consumer nhận (mọi message được nhận ngay). Trong tình huống này, priority queue không có cơ hội sắp xếp ưu tiên, và độ ưu tiên là không cần thiết.

Tuy nhiên, đa số trường hợp không như vậy. Vì vậy, bạn nên dùng phương thức `basic.qos` ([prefetch](../05-channels-and-reliability/05-02-confirms.md#channel-qos-prefetch)) ở chế độ acknowledgement thủ công trên consumer, để giới hạn số message có thể đang được giao tại một thời điểm và cho phép sắp xếp ưu tiên. `basic.qos` là giá trị consumer đặt khi kết nối tới queue. Nó cho biết consumer xử lý được bao nhiêu message cùng lúc.

Ví dụ sau giải thích chi tiết hơn cách consumer hoạt động với priority queue, đồng thời cho thấy rằng đôi khi message ưu tiên cao trong thực tế vẫn phải chờ message ưu tiên thấp được xử lý trước.

### Ví dụ (Example)

- Một consumer mới kết nối tới một classic queue trống (không có độ ưu tiên) với prefetch (`basic.qos`) là 10.

- Một message được publish và gửi ngay tới consumer để xử lý.

- Sau đó 5 message nữa được publish nhanh và gửi ngay tới consumer, vì consumer mới chỉ có 1 message đang xử lý (chưa ack) trong số 10 đã khai báo làm qos (prefetch).

- Tiếp theo, 10 message nữa được publish nhanh, nhưng chỉ 4 trong 10 message được gửi tới consumer (vì giá trị `basic.qos` (prefetch) ban đầu là 10 nay đã đầy). 6 message còn lại phải chờ trong queue (message ready).

- Giờ consumer ack 5 message, nên 5 trong 6 message đang chờ ở trên được gửi tới consumer.

#### Giờ thêm độ ưu tiên (Now Add Priorities)

- Như ví dụ trên, một consumer kết nối với giá trị `basic.qos` (prefetch) là 10.

- 10 message ưu tiên thấp được publish và gửi ngay tới consumer (`basic.qos` (prefetch) giờ đã chạm giới hạn)

- Một message ưu tiên cao nhất được publish, nhưng prefetch đã đầy nên nó phải chờ các message ưu tiên thấp hơn được xử lý trước.

<a id="interaction-with-other-features"></a>
## Tương tác với các tính năng khác (Interaction with Other Features)

Nói chung, priority queue có mọi tính năng của queue RabbitMQ chuẩn. Có vài tương tác mà lập trình viên nên biết.

Với classic priority queue, [message chỉ hết hạn khi tới đầu queue](./03-03-ttl.md). Vì vậy message ưu tiên thấp có thể vượt quá TTL trong khi message ưu tiên cao vẫn nằm phía trước. Những message hết hạn như vậy không được giao cho consumer, nhưng vẫn xuất hiện trong thống kê của queue cho tới khi tới đầu queue và bị xóa.

Quorum queue không có hạn chế này: việc quét TTL chạy trên mọi mức ưu tiên (xem [Hết hạn message có xét độ ưu tiên](#priority-aware-message-expiration)).

[Queue có đặt max-length](./03-04-maxlength.md) loại bỏ message từ đầu queue như thường lệ để giữ giới hạn. Nghĩa là message ưu tiên cao có thể bị loại để nhường chỗ cho message ưu tiên thấp, điều có thể không như bạn mong đợi.

<a id="using-policies"></a>
## Vì sao không hỗ trợ định nghĩa priority queue bằng policy (Why Policy Definition is not Supported for Priority Queues)

Cách tiện nhất để định nghĩa đối số tùy chọn cho queue là dùng [policy](../../how-to-manage-rabbitmq/04-policies-and-parameters/04-02-parameters.md). Policy là cách được khuyến nghị để cấu hình [TTL](./03-03-ttl.md), [giới hạn độ dài queue](./03-04-maxlength.md) và các [đối số tùy chọn khác của queue](./03-00-queues.md).

Tuy nhiên, không thể dùng policy để cấu hình độ ưu tiên, vì policy có tính động và có thể thay đổi sau khi queue đã khai báo. Priority queue không bao giờ thay đổi được số mức ưu tiên mà nó hỗ trợ sau khi khai báo, nên policy không phải là lựa chọn an toàn.

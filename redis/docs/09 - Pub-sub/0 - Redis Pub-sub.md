# Redis Pub/sub

> Nguồn: <https://redis.io/docs/latest/develop/pubsub/>
> Cách sử dụng pub/sub channels trong Redis

[`SUBSCRIBE`](https://redis.io/docs/latest/commands/subscribe), [`UNSUBSCRIBE`](https://redis.io/docs/latest/commands/unsubscribe) và [`PUBLISH`](https://redis.io/docs/latest/commands/publish) hiện thực [mô hình nhắn tin Publish/Subscribe](http://en.wikipedia.org/wiki/Publish/subscribe), trong đó (trích Wikipedia) bên gửi (publishers) không được lập trình để gửi message tới những bên nhận (subscribers) cụ thể.
Thay vào đó, các message được publish sẽ được phân loại vào các channel (kênh), mà không cần biết có subscriber nào (nếu có) đang lắng nghe.
Subscriber đăng ký quan tâm tới một hoặc nhiều channel và chỉ nhận những message mà nó quan tâm, mà không cần biết có publisher nào (nếu có).
Việc tách rời (decoupling) publisher và subscriber như vậy cho phép khả năng mở rộng (scalability) tốt hơn và một topology mạng linh hoạt hơn.

Ví dụ, để subscribe vào các channel "channel11" và "ch:00", client gửi lệnh [`SUBSCRIBE`](https://redis.io/docs/latest/commands/subscribe) kèm tên các channel:

```bash
SUBSCRIBE channel11 ch:00
```

Các message mà client khác gửi tới những channel này sẽ được Redis đẩy (push) tới tất cả các client đã subscribe.
Subscriber nhận message theo đúng thứ tự mà các message được publish.

Một client đã subscribe vào một hoặc nhiều channel thì không nên gửi lệnh khác, mặc dù nó vẫn có thể [`SUBSCRIBE`](https://redis.io/docs/latest/commands/subscribe) và [`UNSUBSCRIBE`](https://redis.io/docs/latest/commands/unsubscribe) vào/khỏi các channel khác.
Phản hồi của các thao tác subscribe và unsubscribe được gửi dưới dạng message, để client chỉ cần đọc một luồng message nhất quán, trong đó phần tử đầu tiên cho biết loại message.
Các lệnh được phép dùng khi một client RESP2 đang ở trạng thái subscribed là:

* [`PING`](https://redis.io/docs/latest/commands/ping)
* [`PSUBSCRIBE`](https://redis.io/docs/latest/commands/psubscribe)
* [`PUNSUBSCRIBE`](https://redis.io/docs/latest/commands/punsubscribe)
* [`QUIT`](https://redis.io/docs/latest/commands/quit)
* [`RESET`](https://redis.io/docs/latest/commands/reset)
* [`SSUBSCRIBE`](https://redis.io/docs/latest/commands/ssubscribe)
* [`SUBSCRIBE`](https://redis.io/docs/latest/commands/subscribe)
* [`SUNSUBSCRIBE`](https://redis.io/docs/latest/commands/sunsubscribe)
* [`UNSUBSCRIBE`](https://redis.io/docs/latest/commands/unsubscribe)

Tuy nhiên, nếu dùng RESP3 (xem [`HELLO`](https://redis.io/docs/latest/commands/hello)), client có thể gửi bất kỳ lệnh nào khi đang ở trạng thái subscribed.

Lưu ý rằng khi dùng `redis-cli`, ở chế độ subscribed thì các lệnh như [`UNSUBSCRIBE`](https://redis.io/docs/latest/commands/unsubscribe) và [`PUNSUBSCRIBE`](https://redis.io/docs/latest/commands/punsubscribe) không dùng được, vì `redis-cli` sẽ không nhận bất kỳ lệnh nào và chỉ có thể thoát chế độ này bằng `Ctrl-C`.

## Ngữ nghĩa phân phối (Delivery semantics)

Pub/Sub của Redis có ngữ nghĩa phân phối message _at-most-once_ (tối đa một lần).
Đúng như tên gọi, điều này có nghĩa là một message sẽ được gửi một lần, nếu có.
Khi Redis server đã gửi message đi, sẽ không có cơ hội nào để nó được gửi lại.
Nếu subscriber không xử lý được message (ví dụ do lỗi hoặc mất kết nối mạng) thì message đó sẽ bị mất vĩnh viễn.

Nếu ứng dụng của bạn cần đảm bảo phân phối mạnh hơn, bạn nên tìm hiểu về [Redis Streams](https://redis.io/docs/latest/develop/data-types/streams).
Message trong streams được lưu trữ bền vững (persisted), và hỗ trợ cả ngữ nghĩa phân phối _at-most-once_ lẫn _at-least-once_ (ít nhất một lần).

## Định dạng của message được đẩy (Format of pushed messages)

Một message là một [array-reply](https://redis.io/docs/latest/develop/reference/protocol-spec#array-reply) gồm ba phần tử.

Phần tử đầu tiên là loại message:

* `subscribe`: nghĩa là ta đã subscribe thành công vào channel được cho ở phần tử thứ hai của reply.
  Tham số thứ ba là số lượng channel mà ta hiện đang subscribe.

* `unsubscribe`: nghĩa là ta đã unsubscribe thành công khỏi channel được cho ở phần tử thứ hai của reply.
  Tham số thứ ba là số lượng channel mà ta hiện đang subscribe.
  Khi tham số cuối bằng 0, ta không còn subscribe channel nào nữa, và client có thể gửi bất kỳ loại lệnh Redis nào vì đã ra khỏi trạng thái Pub/Sub.

* `message`: là một message nhận được do một client khác gửi lệnh [`PUBLISH`](https://redis.io/docs/latest/commands/publish).
  Phần tử thứ hai là tên của channel gốc, và tham số thứ ba là nội dung (payload) thực sự của message.

## Database & phạm vi (Database & Scoping)

Pub/Sub không liên quan gì tới key space.
Nó được thiết kế để không can thiệp vào key space ở bất kỳ mức nào, kể cả số hiệu database.

Publish trên db 10 thì subscriber trên db 1 vẫn nghe được.

Nếu bạn cần phân tách phạm vi (scoping) theo cách nào đó, hãy thêm tiền tố là tên môi trường (test, staging, production...) vào tên channel.

## Ví dụ về wire protocol (Wire protocol example)

Trong ví dụ này, client A subscribe vào hai channel, client B publish tới một trong hai channel đó, sau đó client A unsubscribe khỏi cả hai:

![Client A subscribe vào channel first và second, client B publish Hello tới second, rồi client A unsubscribe khỏi cả hai](https://redis.io/docs/latest/images/dev/pubsub/pubsub-wire-sequence.svg)

Cùng cuộc trao đổi đó ở mức wire (dữ liệu truyền trên đường mạng), bắt đầu bằng việc client A subscribe:

```
SUBSCRIBE first second
*3
$9
subscribe
$5
first
:1
*3
$9
subscribe
$6
second
:2
```

Tại thời điểm này, từ một client khác ta thực hiện thao tác [`PUBLISH`](https://redis.io/docs/latest/commands/publish) vào channel tên `second`:

```
> PUBLISH second Hello
```

Đây là những gì client đầu tiên nhận được:

```
*3
$7
message
$6
second
$5
Hello
```

Giờ client tự unsubscribe khỏi tất cả channel bằng lệnh [`UNSUBSCRIBE`](https://redis.io/docs/latest/commands/unsubscribe) không kèm tham số:

```
UNSUBSCRIBE
*3
$11
unsubscribe
$6
second
:1
*3
$11
unsubscribe
$5
first
:0
```

## Subscribe theo pattern (Pattern-matching subscriptions)

Pub/Sub của Redis hỗ trợ so khớp mẫu (pattern matching).
Client có thể subscribe vào các pattern kiểu glob để nhận tất cả message gửi tới những channel có tên khớp với pattern đó.

Ví dụ:

```
PSUBSCRIBE news.*
```

Sẽ nhận tất cả message gửi tới channel `news.art.figurative`, `news.music.jazz`, v.v.
Mọi pattern kiểu glob đều hợp lệ, nên hỗ trợ nhiều wildcard.

```
PUNSUBSCRIBE news.*
```

Sẽ unsubscribe client khỏi pattern đó.
Lệnh này không ảnh hưởng tới bất kỳ subscription nào khác.

Message nhận được nhờ pattern matching được gửi theo một định dạng khác:

* Loại message là `pmessage`: đây là message nhận được do một client khác gửi lệnh [`PUBLISH`](https://redis.io/docs/latest/commands/publish), khớp với một subscription theo pattern.
  Phần tử thứ hai là pattern gốc đã khớp, phần tử thứ ba là tên channel gốc, và phần tử cuối là nội dung thực sự của message.

Tương tự [`SUBSCRIBE`](https://redis.io/docs/latest/commands/subscribe) và [`UNSUBSCRIBE`](https://redis.io/docs/latest/commands/unsubscribe), các lệnh [`PSUBSCRIBE`](https://redis.io/docs/latest/commands/psubscribe) và [`PUNSUBSCRIBE`](https://redis.io/docs/latest/commands/punsubscribe) được hệ thống xác nhận bằng cách gửi message loại `psubscribe` và `punsubscribe`, dùng cùng định dạng với message `subscribe` và `unsubscribe`.

## Message khớp cả pattern lẫn channel subscription

Một client có thể nhận cùng một message nhiều lần nếu nó subscribe vào nhiều pattern cùng khớp với message được publish, hoặc nếu nó subscribe cả pattern lẫn channel cùng khớp với message đó.
Ví dụ sau minh hoạ điều này:

```
SUBSCRIBE foo
PSUBSCRIBE f*
```

Trong ví dụ trên, nếu một message được gửi tới channel `foo`, client sẽ nhận hai message: một message loại `message` và một message loại `pmessage`.

![Một lệnh PUBLISH tới foo đến được client đã subscribe cả foo và f* dưới dạng một message và một pmessage](https://redis.io/docs/latest/images/dev/pubsub/pubsub-pattern-and-channel.svg)

## Ý nghĩa của số lượng subscription khi dùng pattern matching

Trong các loại message `subscribe`, `unsubscribe`, `psubscribe` và `punsubscribe`, tham số cuối là số subscription vẫn đang hoạt động.
Con số này là tổng số channel và pattern mà client vẫn đang subscribe.
Vì vậy client chỉ thoát khỏi trạng thái Pub/Sub khi con số này giảm về 0, tức là sau khi đã unsubscribe khỏi tất cả channel và pattern.

## Sharded Pub/Sub

Từ Redis 7.0, sharded Pub/Sub được giới thiệu, trong đó các shard channel được gán vào slot bằng cùng thuật toán dùng để gán key vào slot.
Một shard message phải được gửi tới node sở hữu slot mà shard channel được hash vào.
Cluster đảm bảo các shard message đã publish được chuyển tiếp tới tất cả node trong shard, nên client có thể subscribe vào một shard channel bằng cách kết nối tới master chịu trách nhiệm cho slot đó, hoặc tới bất kỳ replica nào của nó.
[`SSUBSCRIBE`](https://redis.io/docs/latest/commands/ssubscribe), [`SUNSUBSCRIBE`](https://redis.io/docs/latest/commands/sunsubscribe) và [`SPUBLISH`](https://redis.io/docs/latest/commands/spublish) được dùng để hiện thực sharded Pub/Sub.

Sharded Pub/Sub giúp mở rộng việc sử dụng Pub/Sub ở chế độ cluster.
Nó giới hạn việc lan truyền message chỉ trong phạm vi một shard của cluster.
Do đó, lượng dữ liệu đi qua cluster bus được giới hạn so với Pub/Sub toàn cục (global), nơi mỗi message được lan truyền tới mọi node trong cluster.
Điều này cho phép người dùng mở rộng theo chiều ngang (horizontally scale) việc sử dụng Pub/Sub bằng cách thêm shard.

## Ví dụ lập trình (Programming example)

Pieter Noordhuis đã cung cấp một ví dụ rất hay dùng EventMachine và Redis để tạo [một ứng dụng web chat nhiều người dùng hiệu năng cao](https://gist.github.com/pietern/348262).

## Gợi ý khi hiện thực client library (Client library implementation hints)

Vì mọi message nhận được đều chứa subscription gốc đã gây ra việc phân phối message (channel trong trường hợp loại `message`, và pattern gốc trong trường hợp loại `pmessage`), các client library có thể gắn subscription gốc với callback (có thể là hàm ẩn danh, block, con trỏ hàm) bằng một hash table.

Khi nhận được message, có thể tra cứu O(1) để chuyển message tới callback đã đăng ký.

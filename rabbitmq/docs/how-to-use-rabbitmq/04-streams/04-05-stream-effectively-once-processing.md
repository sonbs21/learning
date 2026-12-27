# Xử lý stream kiểu effectively-once (Effectively-Once Stream Processing)

> Nguồn: <https://www.rabbitmq.com/docs/stream-effectively-once-processing>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="overview"></a>
## Tổng quan (Overview)

Nhiều ứng dụng stream là một vòng lặp *đọc-xử lý-ghi*: tiêu thụ message từ một stream, tính toán gì đó từ chúng, rồi publish kết quả sang một stream khác.

Hướng dẫn này giải thích cách làm cho vòng lặp như vậy có tính **effectively-once**: dù crash ở bất kỳ thời điểm nào, kết quả không bao giờ bị trùng và không bao giờ bị mất. Effectively-once chính là điều mà các hệ thống xử lý stream khác, gồm cả Apache Kafka®, gọi là *exactly-once*; phần dưới giải thích vì sao hướng dẫn này dùng tên gọi chính xác hơn. Nó chỉ dùng [giao thức RabbitMQ Stream](./04-01-stream.md) và hai tính năng đã có sẵn: offset của stream và [loại trùng message đã publish](./04-00-streams.md#deduplication-published-messages).

<a id="problem"></a>
## Vấn đề (The Problem)

Ứng dụng đọc-xử lý-ghi phải nhớ mình đã đi tới đâu trong stream nguồn, tức *điểm tiếp tục* (resume point), để có thể chạy tiếp từ đó sau khi khởi động lại. Cách thường dùng là [theo dõi offset phía server](./04-00-streams.md#offset-tracking): ứng dụng báo cho broker offset của message cuối cùng nó đã xử lý, broker lưu offset đó trong stream nguồn, và ứng dụng hỏi lại khi khởi động. Dùng một kho lưu trữ ngoài, như cơ sở dữ liệu, về bản chất cũng vậy.

Dù cách nào, việc lưu offset là **lần ghi thứ hai**, tách biệt với việc publish kết quả, và crash có thể rơi vào giữa hai lần ghi:

* **Publish kết quả, rồi lưu offset.** Nếu ứng dụng crash ở giữa, nó khởi động lại từ offset đã lưu trước đó, xử lý lại cùng các message nguồn và publish kết quả lần thứ hai. Đây là *at-least-once*: có trùng lặp.
* **Lưu offset, rồi publish kết quả.** Nếu ứng dụng crash ở giữa, nó khởi động lại ở vị trí đã qua những message nguồn mà kết quả chưa từng được publish. Đây là *at-most-once*: mất kết quả.

Thử lại cẩn thận hơn cũng không giúp gì, vì sau khi khởi động lại, ứng dụng không thể biết lần ghi nào trong hai lần đã thành công.

<a id="idea"></a>
## Ý tưởng (The Idea)

Biến điểm tiếp tục thành một phần của kết quả.

Khi publish kết quả vào stream đích, dùng **offset của message nguồn cuối cùng đã xử lý** làm **[publishing ID](./04-00-streams.md#publishing-id)** của kết quả đó.

Cách này hoạt động vì hai phía khớp với nhau một cách tự nhiên:

* Theo định nghĩa, offset của stream tăng đơn điệu.
* Publishing ID phải là dãy tăng nghiêm ngặt, và [được phép có khoảng trống](./04-00-streams.md#deduplication-published-messages). Điều này quan trọng ở đây: một bước xử lý thường đẩy offset tiến hơn một đơn vị, và các message liên tiếp trong stream không nhất thiết có offset liên tiếp.

Từ đó suy ra ba điều:

1. Mỗi bước xử lý chỉ có **một** lần ghi, nên không có gì có thể lệch nhau.
2. Cơ chế loại trùng của broker **loại bỏ mọi kết quả được publish lại** sau khi khởi động lại, vì publishing ID của nó không lớn hơn ID mà broker đã lưu.
3. Publishing ID mà broker đã lưu **chính là** điểm tiếp tục. Khi khởi động, hỏi broker publishing ID cuối cùng của tên producer và tiếp tục tiêu thụ stream nguồn từ offset kế tiếp.

> **Lưu ý (note): effectively-once, không phải thực thi exactly-once**
>
> "Effectively-once" mô tả **tác động** lên stream đích: kết quả xuất hiện ở đó đúng một lần, không bao giờ trùng, không bao giờ mất. Nó không có nghĩa là bước xử lý chạy đúng một lần: sau khi crash, ứng dụng có thể chạy lại bước đó cho những message nguồn mà nó đã tạo ra kết quả.
>
> Các hệ thống xử lý stream khác cũng có đặc điểm này dưới tên gọi khác. Ví dụ, ngữ nghĩa exactly-once dựa trên transaction của Kafka cũng có thể chạy lại một bước xử lý sau khi crash; điều được bảo đảm là tác động nó commit xuống phía sau, không phải số lần nó chạy. Effectively-once là tên gọi chính xác hơn cho bảo đảm đó.

```mermaid
sequenceDiagram
    participant S as Source stream
    participant A as Application<br/>producer name "invoicer"
    participant T as Target stream

    A->>S: consume from offset 0
    S-->>A: messages at offsets 0, 1, 2
    Note over A: process
    A->>T: publish 1 message<br/>publishing ID = 2
    Note over T: message and publishing ID 2<br/>stored together
    T-->>A: confirm
    S-->>A: messages at offsets 3, 4
    Note over A: process
    A->>T: publish 1 message<br/>publishing ID = 4
    Note over T: message and publishing ID 4<br/>stored together
    Note over A: 💥 crashes before the confirm arrives
    Note over A: restarts
    A->>T: query last publishing ID of "invoicer"
    T-->>A: 4
    A->>S: consume from offset 5
    Note over A,T: no duplicate, nothing lost
```

<a id="atomicity"></a>
## Vì sao kết quả và điểm tiếp tục được lưu cùng nhau (Why the Result and the Resume Point Are Stored Together)

Bảo đảm này dựa trên việc broker lưu message và publishing ID của nó một cách nguyên tử (atomic). Broker làm đúng như vậy.

Stream là một dãy *chunk* được ghi vào [các file segment](./04-04-stream-filtering.md#on-disk-stream-layout). Một chunk chứa một lô message cộng một phần trailer nhỏ, và publishing ID cao nhất của mỗi producer góp message vào chunk đó được ghi trong trailer. Cả chunk, gồm header, message và trailer, được ghi trong một lần ghi duy nhất, và chunk chỉ trở thành một phần của stream khi mục index của nó đã có. Vì vậy, khi crash, stream hoặc có cả message lẫn publishing ID của nó, hoặc không có cái nào.

Sau khi khởi động lại, broker dựng lại các publishing ID bằng cách đọc chúng từ chính stream. Không có kho lưu trữ riêng nào có thể lệch với message.

<a id="recovery"></a>
## Khôi phục sau khi crash (Recovery After a Crash)

Khi khởi động, ứng dụng:

1. Tạo producer trên stream đích với cùng tên producer như trước.
2. Hỏi broker publishing ID cuối cùng của tên producer đó.
3. Tiếp tục tiêu thụ stream nguồn từ offset đó cộng một. Xem lưu ý bên dưới về trường hợp đặc biệt `0`.

Nếu đích là super stream, phải lấy publishing ID cuối cùng từ mọi partition; xem [Publish vào super stream](#super-stream).

Trường hợp đáng chú ý là crash giữa lúc publish kết quả và lúc nhận confirm, vì ứng dụng không thể biết kết quả đã được lưu hay chưa. Nó không cần biết. Cả hai khả năng đều cho kết quả đúng:

* Kết quả **đã** được lưu. Broker trả về publishing ID của nó, ứng dụng tiếp tục ở vị trí sau các message nguồn đó, và kết quả tồn tại đúng một lần.
* Kết quả **chưa** được lưu. Broker trả về publishing ID trước đó, ứng dụng xử lý lại cùng các message nguồn và publish lại kết quả, lần này là thật.

Nếu ứng dụng xử lý lại những message nguồn mà nó đã publish kết quả, kết quả đó được publish lại với publishing ID đã dùng và broker loại bỏ nó, nhưng vẫn gửi confirm.

> **Lưu ý (note)**
>
> Broker trả về `0` cho publishing ID cuối cùng nghĩa là tên producer này chưa từng publish, hoặc publishing ID cuối cùng của nó đúng là `0` (offset `0` của stream nguồn). Không phân biệt được hai trường hợp này, nên hãy coi `0` là "bắt đầu từ đầu stream nguồn". Xử lý lại offset `0` là vô hại: kết quả được publish với publishing ID `0`, và broker sẽ loại bỏ nó.

<a id="batching"></a>
## Xử lý nhiều message nguồn cùng lúc (Processing Several Source Messages at a Time)

Vòng lặp **không** bắt buộc phải xử lý từng message nguồn một. Nó có thể tiêu thụ và xử lý bao nhiêu message nguồn cũng được, miễn là publish một kết quả duy nhất cho chúng, mang một publishing ID duy nhất: offset của message nguồn cuối cùng mà kết quả đó bao gồm.

<a id="result"></a>
## Publish một kết quả cho mỗi bước xử lý (Publishing One Result per Processing Step)

Dù một bước xử lý bao gồm một message nguồn hay một nghìn, hãy publish **một message** vào stream đích làm kết quả của nó. Đó là điều mà đại đa số ứng dụng cần, và là tất cả những gì hướng dẫn này đòi hỏi: một message, một publishing ID, một lần ghi nguyên tử.

Hiếm khi một bước phải làm cho nhiều message độc lập về logic xuất hiện trong stream đích một cách nguyên tử. Publish chúng thành các message riêng với publishing ID riêng là không được, vì crash có thể khiến chỉ một số được lưu. Có hai cách để giữ chúng đi cùng nhau:

* **Gói chúng vào một message duy nhất.** Stream lưu message theo [định dạng message AMQP 1.0](https://docs.oasis-open.org/amqp/core/v1.0/os/amqp-core-messaging-v1.0-os.html#section-message-format), cho phép nhiều [data section](https://docs.oasis-open.org/amqp/core/v1.0/os/amqp-core-messaging-v1.0-os.html#type-data) trong một message, mỗi section ứng với một message logic. Consumer đọc lại các section từ message duy nhất mà nó nhận được.
* **Dùng [sub-entry batching](https://rabbitmq.github.io/rabbitmq-stream-java-client/snapshot/htmlsingle/#sub-entry-batching-and-compression).** Cách này nhóm nhiều message vào một mục của chunk dưới một publishing ID, nên cả nhóm được ghi và loại trùng cùng nhau, trong khi consumer vẫn thấy từng message riêng ở offset của chúng.

<a id="super-stream"></a>
### Publish vào super stream (Publishing to a Super Stream)

Đích có thể là [super stream](./04-00-streams.md#super-streams). Super stream không phải một stream đơn lẻ mà là một tập partition, mỗi partition là một stream thông thường, tự giữ publishing ID cuối cùng của từng tên producer. Vì vậy vòng lặp có một điểm tiếp tục cho mỗi partition thay vì chỉ một.

Hai quy tắc sau đưa chúng trở lại thành một:

* **Publish từng kết quả một.** Chờ confirm của một kết quả rồi mới publish kết quả tiếp theo, để trên toàn bộ super stream không bao giờ có hơn một kết quả chưa được confirm.
* **Tiếp tục từ publishing ID cao nhất.** Khi khởi động, truy vấn publishing ID cuối cùng của tên producer trên mọi partition, rồi tiếp tục tiêu thụ stream nguồn từ giá trị cao nhất trong số đó cộng một.

<a id="requirements"></a>
## Yêu cầu (Requirements)

Effectively-once chỉ đúng khi thỏa mọi điều kiện sau.

* **Mỗi bước xử lý, stream đích nhận một lần ghi, mang một publishing ID.** Một message duy nhất là trường hợp thường gặp; một lô sub-entry cũng được, vì nó được ghi và loại trùng như một đơn vị. Xem [ở trên](#result).
* **Publish vào stream đích là tác dụng phụ duy nhất.** Loại trùng chỉ bảo vệ stream đích, không bảo vệ thứ gì khác. Bước xử lý còn ghi vào cơ sở dữ liệu hoặc gọi HTTP API có thể lặp lại tác dụng phụ đó sau khi crash.
* **Mỗi lúc chỉ một instance publish dưới một tên producer.** Loại trùng không hỗ trợ publish đồng thời dưới cùng một tên. Dùng tính năng [single active consumer](./04-00-streams.md#single-active-consumer) trên stream nguồn để bảo đảm chỉ một instance đang xử lý.
* **Tên producer ổn định qua các lần khởi động lại và duy nhất với mỗi stream đích.** Publishing ID được theo dõi theo stream và tên producer. Dùng tên mang tính mô tả như `invoicer`, không dùng giá trị thay đổi mỗi lần khởi động.
* **Kết quả được publish theo thứ tự và không bỏ sót kết quả nào.** Publish kết quả tiếp theo sẽ đẩy điểm tiếp tục qua kết quả trước, nên không được âm thầm bỏ qua một kết quả publish thất bại. Cấu hình producer để tiếp tục thử lại thay vì hết thời gian chờ, và dừng vòng lặp khi gặp lỗi publish vĩnh viễn. Điều này không có nghĩa là phải chờ từng confirm rồi mới publish kết quả tiếp theo: gửi liên tiếp nhiều kết quả cùng lúc từ cùng một producer là ổn, vì broker vẫn xử lý chúng theo thứ tự được gửi.

> **Lưu ý (note)**
>
> Với hầu hết client library, kết hợp cách làm này với tính năng single active consumer cần thêm một bước. Single active consumer có tên, và tên thường bật [theo dõi offset](./04-00-streams.md#offset-tracking) tự động phía server, khiến instance tiếp tục từ offset được theo dõi thay vì offset suy ra từ publishing ID cuối cùng. Hãy tắt theo dõi offset tự động, và tính offset bắt đầu từ publishing ID cuối cùng mỗi khi instance trở thành instance hoạt động. Với stream Java client, điều này nghĩa là dùng `noTrackingStrategy()` cùng một `consumerUpdateListener` trả về offset đó.

<a id="use-cases"></a>
## Trường hợp sử dụng (Use Cases)

Cách làm này phù hợp mỗi khi một bước xử lý tự nhiên tạo ra một kết quả duy nhất.

* **Tổng hợp theo cửa sổ.** Đọc mọi sự kiện trong một cửa sổ thời gian hoặc một số lượng cố định rồi publish một kết quả tổng hợp: số liệu gộp mỗi phút, tóm tắt hằng giờ, tổng lũy kế. Nhiều message vào, một message ra.
* **Gom lô cho giai đoạn sau chậm hơn.** Đọc nhiều sự kiện nhỏ và publish một message bao gói, để giai đoạn sau làm ít đơn vị công việc hơn nhưng mỗi đơn vị lớn hơn.
* **Thu gọn luồng thay đổi.** Đọc một loạt cập nhật của cùng một thực thể và chỉ publish trạng thái cuối, thay vì từng bước trung gian.
* **Biến đổi mà trùng lặp gây tốn kém.** Chuẩn hóa, mã hóa lại hoặc che bớt thông tin của từng message nguồn rồi publish một kết quả. Mọi consumer phía sau đều thấy message trùng trong stream đích, và trong pipeline tài chính hoặc tính cước, nó bị tính hai lần.
* **Pipeline nhiều giai đoạn.** Mỗi giai đoạn là một vòng lặp đọc-xử lý-ghi riêng với tên producer riêng. Nếu mọi giai đoạn đều effectively-once thì cả pipeline cũng vậy.

<a id="java-example"></a>
## Ví dụ Java (Java Example)

Ví dụ sau dùng [stream Java client](https://github.com/rabbitmq/rabbitmq-stream-java-client). Nó tổng hợp message nguồn theo lô mười message và publish một kết quả cho mỗi lô.

```java
Environment environment = Environment.builder().build();

Producer producer = environment.producerBuilder()
    .stream("target-stream")
    .name("invoicer")                  // a name activates deduplication
    .confirmTimeout(Duration.ZERO)     // never stop retrying
    .build();

// The last publishing ID is the offset of the last source message whose
// result is stored in the target stream.
long lastPublishingId = producer.getLastPublishingId();
OffsetSpecification start = lastPublishingId == 0
    ? OffsetSpecification.first()      // nothing processed yet, or offset 0 was:
                                       // re-processing it is safe
    : OffsetSpecification.offset(lastPublishingId + 1);

final Object windowLock = new Object();
List<Message> window = new ArrayList<>(10);

environment.consumerBuilder()
    .stream("source-stream")
    .offset(start)
    .messageHandler((context, message) -> {
        synchronized (windowLock) {
            window.add(message);
            if (window.size() == 10) {
                // The aggregate should be stable across re-runs: a crash can replay this window.
                byte[] result = aggregate(window);
                Message out = producer.messageBuilder()
                    // the offset of the last source message in this window
                    .publishingId(context.offset())
                    .addData(result)
                    .build();
                producer.send(out, confirmationStatus -> { });
                window.clear();
            }
        }
    })
    .build();
```

Lưu ý rằng ứng dụng không tự lưu offset nào, và không dùng [theo dõi offset phía server](./04-00-streams.md#offset-tracking) cho stream nguồn. Publishing ID trong stream đích là điểm tiếp tục duy nhất, và chính điều đó làm cho vòng lặp có tính effectively-once.

Một cửa sổ mới đầy một phần tại thời điểm crash đơn giản là được tiêu thụ lại sau khi khởi động lại, vì các message nguồn của nó nằm sau publishing ID cuối cùng.

<a id="limitations"></a>
## Hạn chế (Limitations)

* **Giữ số tên producer trên mỗi stream ở mức nhỏ.** Một stream theo dõi publishing ID của tối đa 255 tên producer.

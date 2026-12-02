# Xử lý message lũy đẳng (Idempotent message processing)

> Nguồn: <https://redis.io/docs/latest/develop/data-types/streams/idempotency/>
> Xử lý message lũy đẳng (idempotent) trong Redis Streams

Trong Redis 8.6, stream hỗ trợ xử lý message lũy đẳng (sản xuất at-most-once — tối đa một lần) để ngăn entry trùng lặp khi dùng các pattern giao hàng at-least-once (ít nhất một lần). Tính năng này cho phép gửi message một cách tin cậy với cơ chế tự động khử trùng lặp (deduplication).

Xử lý message lũy đẳng đảm bảo rằng việc xử lý cùng một message nhiều lần tạo ra cùng trạng thái hệ thống như khi xử lý nó một lần.

Kể từ Redis 8.6, stream hỗ trợ xử lý message lũy đẳng (sản xuất at-most-once) để ngăn entry trùng lặp khi producer gửi lại message.

Producer có thể cần gửi lại message trong hai tình huống:

1. Sự cố mạng giữa producer và Redis (mất kết nối rồi kết nối lại).

    Nếu mất kết nối xảy ra sau khi producer thực thi `XADD` nhưng trước khi nhận được phản hồi, producer không có cách nào biết message đó đã được giao hay chưa.

1. Producer bị crash và khởi động lại.

    Nếu producer bị crash sau khi gọi `XADD` nhưng trước khi nhận phản hồi và đánh dấu message là đã giao, thì sau khi khởi động lại, producer không có cách nào biết message đó đã được giao hay chưa.

Trong cả hai trường hợp, để đảm bảo message được thêm vào stream, producer phải gọi lại `XADD` với cùng message đó. Nếu không có xử lý message lũy đẳng, một lần thử lại có thể khiến message bị giao hai lần. Với xử lý message lũy đẳng, producer có thể đảm bảo sản xuất at-most-once ngay cả trong các tình huống như vậy.

Một ID duy nhất, gọi là ID lũy đẳng (idempotent ID) hay *iid*, được gắn với mỗi message được thêm vào stream.
Có hai cách gán iid:

1. Producer cung cấp một iid duy nhất cho mỗi message. iid có thể là một định danh đã gắn sẵn với message này: một transaction ID, một bộ đếm, hoặc một UUID.
1. Redis sinh iid dựa trên nội dung của mỗi message.

Nếu cùng một message được thêm vào stream nhiều lần, producer sẽ cần cung cấp cùng một iid.
Với cách (1), đây là trách nhiệm của producer, còn với cách (2), Redis sẽ tính ra cùng một iid, miễn là nội dung message không thay đổi.

## Các chế độ lũy đẳng (Idempotency modes)

Dùng lệnh [`XADD`](https://redis.io/docs/latest/commands/xadd) với các tham số lũy đẳng, `IDMP` hoặc `IDMPAUTO`:

```
XADD mystream IDMP producer-1 iid-1 * field value      # producer-1 (pid) and iid-1 (iid) are provided manually
XADD mystream IDMPAUTO producer-2 * field value        # producer-2 (pid) is provided manually, Redis provides the iid
```

(Lần lượt: producer-1 (pid) và iid-1 (iid) được cung cấp thủ công; producer-2 (pid) được cung cấp thủ công, còn Redis cung cấp iid.)

### Chế độ thủ công (Manual mode (`IDMP`))

Chỉ định tường minh cả producer ID (pid) lẫn iid:

```
XADD mystream IDMP producer1 msg1 * field value
```

- `pid`: Định danh duy nhất của producer gửi message.
- `iid`: Định danh duy nhất của một message cụ thể.
- Hiệu năng (Performance): Xử lý nhanh hơn (không phải tính hash).
- Kiểm soát (Control): Toàn quyền kiểm soát việc sinh ID và tính duy nhất.

### Chế độ tự động (Automatic mode (`IDMPAUTO`))

Chỉ chỉ định pid; Redis sinh iid từ nội dung message:

```
XADD mystream IDMPAUTO producer1 * field value
```

- `pid`: Định danh duy nhất của producer gửi message.
- Tự động khử trùng lặp (Automatic deduplication): Redis tính iid từ các cặp field-value.
- Dựa trên nội dung (Content-based): Cùng nội dung sẽ tạo ra cùng iid.
- Hiệu năng (Performance): Chậm hơn một chút do phải tính hash.

Với cả IDMP và IDMPAUTO, mỗi ứng dụng producer bắt buộc phải dùng lại cùng pid sau khi khởi động lại.

Với IDMP, mỗi ứng dụng producer chịu trách nhiệm:

- Cung cấp một iid duy nhất cho mỗi entry (duy nhất toàn cục, hoặc chỉ duy nhất trong mỗi pid).
- Dùng lại cùng cặp (pid, iid) khi gửi lại một message (kể cả sau khi khởi động lại).

Đây là hình minh hoạ cách xử lý message trong Redis Streams hoạt động khi có và khi không có sản xuất lũy đẳng:

![Xử lý message lũy đẳng trong Redis Streams (Idempotent message processing in Redis Streams)](https://redis.io/docs/latest/images/dev/stream/stream-idempotency.png)

## Cấu hình stream (Stream configuration)

Cấu hình các thiết lập lũy đẳng cho một stream bằng [`XCFGSET`](https://redis.io/docs/latest/commands/xcfgset):

```
XCFGSET mystream IDMP-DURATION 300 IDMP-MAXSIZE 1000
```

### Tham số (Parameters)

- `IDMP-DURATION`: Thời gian (tính bằng giây) giữ lại các iid (1-86400 giây, mặc định là 100).
- `IDMP-MAXSIZE`: Số iid tối đa được theo dõi cho mỗi producer (1-10,000 entry, mặc định là 100).

### Hành vi hết hạn (Expiration behavior)

ID lũy đẳng bị xoá khi thoả một trong hai điều kiện:

- Theo thời gian (Time-based): iid hết hạn sau khoảng `IDMP-DURATION` đã cấu hình.
- Theo sức chứa (Capacity-based): Các iid cũ nhất bị loại bỏ khi đạt `IDMP-MAXSIZE`. Redis không bao giờ giữ nhiều hơn `IDMP-MAXSIZE` iid cho mỗi pid. Nói cách khác, `IDMP-MAXSIZE` *mạnh hơn* (được ưu tiên hơn) `IDMP-DURATION`.

### Xác định giá trị cấu hình tối ưu (Determine optimal configuration values)

`IDMP-DURATION` là một đảm bảo vận hành: Redis sẽ không loại bỏ một iid đã gửi trước đó trong khoảng thời gian được chỉ định (trừ khi đạt tới `IDMP-MAXSIZE` iid cho producer đó).
Nếu một ứng dụng producer bị crash và ngừng gửi message tới Redis, Redis sẽ giữ mỗi iid trong `IDMP-DURATION` giây, sau đó chúng sẽ bị loại bỏ.
Bạn nên biết ứng dụng producer của mình có thể mất bao lâu để phục hồi sau crash và bắt đầu gửi lại message, để đặt `IDMP-DURATION` cho phù hợp.
Nếu `IDMP-DURATION` được đặt quá cao, Redis sẽ lãng phí bộ nhớ do giữ iid lâu hơn mức cần thiết.

**Ví dụ (Example)**: nếu một producer bị crash, có thể mất tới 1,000 giây để nó phục hồi và bắt đầu gửi lại message. Bạn nên đặt `IDMP-DURATION` là 1000.

Khi một ứng dụng producer nhận được phản hồi `XADD` từ Redis, nó thường đánh dấu message là *đã giao (delivered)* trong một database giao dịch hoặc file log.
Nếu ứng dụng bị crash, nó cần gửi lại các message chưa được giao sau khi phục hồi.
Vì một vài message có thể chưa được đánh dấu là đã giao do crash, ứng dụng nhiều khả năng sẽ gửi lại các message này.
Dùng iid sẽ cho phép Redis phát hiện các message trùng lặp như vậy và lọc chúng.
Đặt `IDMP-MAXSIZE` đúng đảm bảo Redis giữ đủ số lượng iid gần đây.
Nếu `IDMP-MAXSIZE` được đặt quá cao, Redis sẽ lãng phí bộ nhớ do giữ quá nhiều iid.
Thường thì con số này có thể rất nhỏ, và nhiều khi chỉ *một* là đủ.
Nếu ứng dụng của bạn đánh dấu message là đã giao một cách bất đồng bộ, bạn nên biết mất bao lâu từ lúc nhận được phản hồi `XADD` từ Redis cho tới khi message được đánh dấu là đã giao; khoảng thời gian này gọi là *mark-delay*. `IDMP-MAXSIZE` nên được đặt bằng

`mark-delay [in msec] * (messages / msec) + some margin.`

(Tức là: mark-delay [tính bằng mili giây] * (số message / mili giây) + một khoảng dư.)

**Ví dụ (Example)**: một producer gửi 1K message/giây (1 message/mili giây), và mất tới 80 mili giây để đánh dấu mỗi message là đã giao, thì `IDMP-MAXSIZE` nên được đặt là `1 * 80 + margin = 100` iid.

## Cô lập producer (Producer isolation)

Mỗi producer duy trì việc theo dõi lũy đẳng một cách độc lập:

```
XADD mystream IDMP producer-1 iid-1 * field value    # producer-1 is tracking
XADD mystream IDMP producer-2 iid-1 * field value    # producer-2 is tracking (independent)
```

(Lần lượt: producer-1 đang theo dõi; producer-2 đang theo dõi (độc lập).)

Các producer có thể dùng cùng một iid mà không xung đột, miễn là các pid khác nhau.

## Giám sát (Monitoring)

Dùng [`XINFO STREAM`](https://redis.io/docs/latest/commands/xinfo-stream) để giám sát các chỉ số lũy đẳng:

```
XINFO STREAM mystream
```

Trả về thêm các field khi tính năng lũy đẳng đang được dùng:

- `idmp-duration`: Thiết lập duration hiện tại.
- `idmp-maxsize`: Thiết lập maxsize hiện tại.
- `pids-tracked`: Số pid hiện đang được theo dõi trong stream
- `iids-tracked`: Tổng số iid hiện đang được theo dõi.
- `iids-added`: Tổng số message có ID lũy đẳng tính từ khi tạo (lifetime count).
- `iids-duplicates`: Tổng số bản trùng lặp đã được ngăn chặn tính từ khi tạo.

## Thực hành tốt (Best practices)

### Chọn producer ID (Producer ID selection)

Dùng producer ID duy nhất toàn cục và bền vững:

- Khuyến nghị (Recommended): Dùng producer ID ngắn để tiết kiệm bộ nhớ và tăng hiệu năng.
- Bền vững (Persistence): Dùng cùng producer ID sau khi khởi động lại để duy trì việc theo dõi lũy đẳng.

### Tinh chỉnh cấu hình (Configuration tuning)

- Duration: Đặt dựa trên các pattern timeout thử lại của bạn.
- Maxsize: Cân bằng giữa mức sử dụng bộ nhớ và nhu cầu về cửa sổ khử trùng lặp.
- Giám sát (Monitoring): Theo dõi `iids-duplicates` để xác minh hiệu quả khử trùng lặp.

### Xử lý lỗi (Error handling)

Xử lý các điều kiện lỗi sau:

- `WRONGTYPE`: Key tồn tại nhưng không phải là stream.
- `ERR no such key`: Stream không tồn tại (khi dùng NOMKSTREAM).
- `ERR syntax error`: Cú pháp lệnh không hợp lệ.

## Đặc tính hiệu năng (Performance characteristics)

Tính năng lũy đẳng chỉ thêm chi phí tối thiểu:

- Thông lượng (Throughput): Giảm 2-5% so với XADD thông thường.
- Bộ nhớ (Memory): Dùng thêm <1.5% bộ nhớ.
- Độ trễ (Latency): Ảnh hưởng không đáng kể tới độ trễ của mỗi thao tác.

Chế độ thủ công (IDMP) nhanh hơn một chút so với chế độ tự động (IDMPAUTO) vì nó tránh được việc tính hash.

## Lưu bền (Persistence)

Việc theo dõi lũy đẳng được lưu bền qua các lần khởi động lại Redis:

- RDB/AOF: Mọi cặp producer-ID lũy đẳng đều được lưu.
- Phục hồi (Recovery): Việc theo dõi vẫn hoạt động sau khi khởi động lại.
- Cấu hình (Configuration): Các thiết lập `IDMP-DURATION` và `IDMP-MAXSIZE` được lưu bền.
- Quan trọng (Important): Thực thi `XCFGSET` với giá trị `IDMP-DURATION` hoặc `IDMP-MAXSIZE` khác với giá trị hiện tại của một key cụ thể sẽ xoá IDMP map của key đó.

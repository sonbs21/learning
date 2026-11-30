# Định dạng message (Message Format)

> Định dạng nhị phân trên đĩa của record batch và record trong Kafka.
>
> Nguồn: <https://kafka.apache.org/44/implementation/message-format/> (Apache Kafka 4.4, Apache License 2.0)

Message (còn gọi là Record) luôn được ghi theo batch. Thuật ngữ kỹ thuật cho một batch message là record batch, và một record batch chứa một hoặc nhiều record. Trong trường hợp suy biến, ta có thể có một record batch chỉ chứa một record duy nhất. Record batch và record đều có header riêng. Định dạng của từng loại được mô tả bên dưới.

## Record Batch

Dưới đây là định dạng trên đĩa của một RecordBatch.

```text
baseOffset: int64
batchLength: int32
partitionLeaderEpoch: int32
magic: int8 (current magic value is 2)
crc: uint32
attributes: int16
    bit 0~2:
        0: no compression
        1: gzip
        2: snappy
        3: lz4
        4: zstd
    bit 3: timestampType
    bit 4: isTransactional (0 means not transactional)
    bit 5: isControlBatch (0 means not a control batch)
    bit 6: hasDeleteHorizonMs (0 means baseTimestamp is not set as the delete horizon for compaction)
    bit 7~15: unused
lastOffsetDelta: int32
baseTimestamp: int64
maxTimestamp: int64
producerId: int64
producerEpoch: int16
baseSequence: int32
recordsCount: int32
records: [Record]
```

Ý nghĩa các bit của `attributes`:

- bit 0~2: kiểu nén — 0: không nén, 1: gzip, 2: snappy, 3: lz4, 4: zstd
- bit 3: `timestampType` (kiểu timestamp)
- bit 4: `isTransactional` (0 nghĩa là không thuộc transaction)
- bit 5: `isControlBatch` (0 nghĩa là không phải control batch)
- bit 6: `hasDeleteHorizonMs` (0 nghĩa là baseTimestamp không được đặt làm delete horizon cho compaction)
- bit 7~15: không dùng

Lưu ý rằng khi bật nén, dữ liệu record đã nén được serialize ngay sau trường đếm số record.

batchLength biểu thị số byte từ vị trí hiện tại (ngay sau trường batchLength) tới cuối batch. Nói cách khác, tổng kích thước của một record batch trên đĩa là batchLength + 12 byte, bao gồm 8 byte của baseOffset và 4 byte của chính trường batchLength.

CRC bao phủ dữ liệu từ attributes tới cuối batch (tức mọi byte theo sau CRC). Nó nằm sau byte magic, nghĩa là client phải phân tích byte magic trước khi quyết định cách diễn giải các byte nằm giữa batch length và byte magic. Trường partition leader epoch không được đưa vào phép tính CRC, để tránh phải tính lại CRC khi trường này được gán cho mỗi batch mà broker nhận được. Phép tính dùng đa thức CRC-32C (Castagnoli).

Khi compaction, chúng tôi giữ lại offset/sequence number đầu tiên và cuối cùng của batch gốc khi log được dọn. Điều này cần thiết để có thể khôi phục trạng thái của producer khi log được nạp lại. Ví dụ, nếu không giữ lại sequence number cuối cùng, thì sau khi leader của partition bị lỗi, producer có thể gặp lỗi OutOfSequence. Base sequence number phải được giữ lại để kiểm tra trùng lặp (broker kiểm tra trùng lặp cho các Produce request đến bằng cách xác minh rằng sequence number đầu tiên và cuối cùng của batch đến khớp với sequence number cuối cùng của producer đó). Kết quả là trong log có thể có các batch rỗng, khi mọi record trong batch đã bị dọn nhưng batch vẫn được giữ lại để bảo toàn sequence number cuối cùng của producer. Một điểm kỳ lạ ở đây là trường baseTimestamp không được giữ nguyên khi compaction, nên nó sẽ thay đổi nếu record đầu tiên trong batch bị compact mất.

Compaction cũng có thể sửa đổi baseTimestamp nếu record batch chứa các record có payload null hoặc các dấu hiệu transaction bị huỷ (aborted transaction marker). Khi đó baseTimestamp sẽ được đặt thành thời điểm các record đó nên bị xoá, đồng thời bit thuộc tính delete horizon cũng được bật.

### Control Batch

Một control batch chứa một record duy nhất gọi là control record. Control record không nên được trả về cho ứng dụng. Thay vào đó, chúng được consumer dùng để lọc bỏ các message transaction đã bị huỷ, và được hiện thực KRaft dùng cho metadata giao thức của nó.

Key của một control record tuân theo schema sau:

```text
version: int16 (current version is 0)
type: int16 (the control record types are in the table below)
```

(Tức là: `version` hiện là 0; `type` là loại control record, xem bảng dưới.)

Các loại control record hiện được định nghĩa cho topic thông thường:

| Type | Tên (Name) | Mô tả |
|---|---|---|
| 0 | ABORT | Đánh dấu một transaction đã bị huỷ. |
| 1 | COMMIT | Đánh dấu một transaction đã được commit. |

Loại 0 và 1 được dùng làm dấu kết thúc transaction cho giao thức messaging có transaction. Các loại từ 2 đến 6 được giao thức đồng thuận KRaft dùng nội bộ. Schema của value trong control record phụ thuộc vào loại. Value này là mờ (opaque) đối với client.

## Record

Định dạng trên đĩa của mỗi record được mô tả dưới đây.

```text
length: varint
attributes: int8
    bit 0~7: unused
timestampDelta: varlong
offsetDelta: varint
keyLength: varint
key: byte[]
valueLength: varint
value: byte[]
headersCount: varint
Headers => [Header]
```

(`attributes` của record hiện chưa dùng bit nào.)

### Record Header

```text
headerKeyLength: varint
headerKey: String
headerValueLength: varint
Value: byte[]
```

Key của một record header được đảm bảo khác null, còn value của record header có thể là null. Thứ tự các header trong một record được giữ nguyên khi produce và tiêu thụ.

Chúng tôi dùng cùng kiểu mã hoá varint như Protobuf. Thông tin thêm về kiểu mã hoá này có [tại đây](https://developers.google.com/protocol-buffers/docs/encoding#varints). Số lượng header trong một record cũng được mã hoá dưới dạng varint.

## Định dạng message cũ (Old Message Format)

Trước Kafka 0.11, message được truyền và lưu trong các _message set_. Xem [Old Message Format](https://kafka.apache.org/39/documentation/#messageset) để biết thêm chi tiết.

---

Trang trước: [Message](02-messages.md) · Trang tiếp theo: [Log](04-log.md)

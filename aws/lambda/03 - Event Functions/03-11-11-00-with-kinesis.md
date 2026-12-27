# Using Lambda to process records from Amazon Kinesis Data Streams

> Nguồn: **AWS Lambda Developer Guide — Using Lambda to process records from Amazon Kinesis Data Streams**
> <https://docs.aws.amazon.com/lambda/latest/dg/with-kinesis.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Polling và batching stream](#1-polling-và-batching-stream)
2. [Event ví dụ](#2-event-ví-dụ)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể dùng Lambda Event Function để xử lý record trong một [Amazon Kinesis data stream](https://docs.aws.amazon.com/streams/latest/dev/introduction.html). Bạn có thể ánh xạ một Lambda Event Function với một shared-throughput consumer (standard iterator) của Kinesis Data Streams, hoặc với một dedicated-throughput consumer có [enhanced fan-out](https://docs.aws.amazon.com/kinesis/latest/dev/enhanced-consumers.html). Với standard iterator, Lambda poll từng shard trong Kinesis stream để lấy record bằng giao thức HTTP. Event source mapping chia sẻ read throughput với các consumer khác của shard.

Để biết chi tiết về Kinesis data stream, xem [Reading Data from Amazon Kinesis Data Streams](https://docs.aws.amazon.com/kinesis/latest/dev/building-consumers.html).

Để bắt đầu, xem [Process Amazon Kinesis Data Streams records with Lambda](03-11-11-01-services-kinesis-create.md). Bạn có thể cấu hình các [tham số của event source mapping](03-11-11-05-services-kinesis-parameters.md), dùng [tumbling window](03-11-11-04-services-kinesis-windows.md) để tổng hợp, và xem [function code ví dụ](03-11-11-07-with-kinesis-example.md).

> **Lưu ý**
>
> Kinesis tính phí cho mỗi shard và, với enhanced fan-out, cho dữ liệu đọc từ stream. Để biết chi tiết về giá, xem [Amazon Kinesis pricing](https://aws.amazon.com/kinesis/data-streams/pricing).

**Các trang con**

- [Process Amazon Kinesis Data Streams records with Lambda](03-11-11-01-services-kinesis-create.md)
- [Configuring partial batch response with Kinesis Data Streams and Lambda](03-11-11-02-services-kinesis-batchfailurereporting.md)
- [Retain discarded batch records for a Kinesis Data Streams event source in Lambda](03-11-11-03-kinesis-on-failure-destination.md)
- [Implementing stateful Kinesis Data Streams processing in Lambda](03-11-11-04-services-kinesis-windows.md)
- [Lambda parameters for Amazon Kinesis Data Streams event source mappings](03-11-11-05-services-kinesis-parameters.md)
- [Using event filtering with a Kinesis event source](03-11-11-06-with-kinesis-filtering.md)
- [Tutorial: Using Lambda with Kinesis Data Streams](03-11-11-07-with-kinesis-example.md)

## 1. Polling và batching stream

**📘 Theo docs AWS**

Lambda đọc record từ data stream và gọi function của bạn theo kiểu [đồng bộ](03-08-01-invocation-sync.md), với một event chứa các stream record. Lambda đọc record theo batch và gọi function để xử lý các record trong batch. Mỗi batch chứa record từ một shard/data stream duy nhất.

Lambda Event Function của bạn là một consumer application cho data stream. Nó xử lý mỗi lần một batch record từ mỗi shard. Bạn có thể ánh xạ một Lambda Event Function với một shared-throughput consumer (standard iterator), hoặc với một dedicated-throughput consumer có enhanced fan-out.

- **Standard iterator:** Lambda poll từng shard trong Kinesis stream để lấy record với tần suất cơ bản một lần mỗi giây. Khi có thêm record, Lambda tiếp tục xử lý các batch cho tới khi function đuổi kịp stream. Event source mapping chia sẻ read throughput với các consumer khác của shard.
- **Enhanced fan-out:** Để giảm tối đa độ trễ và tăng tối đa read throughput, tạo một data stream consumer có [enhanced fan-out](https://docs.aws.amazon.com/streams/latest/dev/enhanced-consumers.html). Enhanced fan-out consumer có một kết nối riêng tới mỗi shard, không ảnh hưởng tới các ứng dụng khác đang đọc từ stream. Stream consumer dùng HTTP/2 để giảm độ trễ bằng cách đẩy record tới Lambda qua một kết nối tồn tại lâu và bằng cách nén request header. Bạn có thể tạo stream consumer bằng Kinesis API [RegisterStreamConsumer](https://docs.aws.amazon.com/kinesis/latest/APIReference/API_RegisterStreamConsumer.html).

```
aws kinesis register-stream-consumer \
--consumer-name con1 \
--stream-arn arn:aws:kinesis:us-east-2:123456789012:stream/lambda-stream
```

Bạn sẽ thấy output sau:

```
{
    "Consumer": {
        "ConsumerName": "con1",
        "ConsumerARN": "arn:aws:kinesis:us-east-2:123456789012:stream/lambda-stream/consumer/con1:1540591608",
        "ConsumerStatus": "CREATING",
        "ConsumerCreationTimestamp": 1540591608.0
    }
}
```

Để tăng tốc độ function xử lý record, [thêm shard vào data stream](https://repost.aws/knowledge-center/kinesis-data-streams-open-shards). Lambda xử lý record trong mỗi shard theo thứ tự. Nó ngừng xử lý thêm record trong một shard nếu function trả về lỗi. Với nhiều shard hơn, có nhiều batch được xử lý cùng lúc hơn, làm giảm tác động của lỗi lên concurrency.

Nếu function không scale lên đủ để xử lý tổng số batch đồng thời, [yêu cầu tăng quota](https://docs.aws.amazon.com/servicequotas/latest/userguide/request-quota-increase.html) hoặc [dành riêng concurrency](03-09-01-configuration-concurrency.md) cho function.

Mặc định, Lambda gọi function ngay khi có record. Nếu batch mà Lambda đọc từ event source chỉ có một record, Lambda chỉ gửi một record tới function. Để tránh gọi function với số lượng record nhỏ, bạn có thể bảo event source đệm record tối đa 5 phút bằng cách cấu hình *batching window*. Trước khi gọi function, Lambda tiếp tục đọc record từ event source cho tới khi gom đủ một batch, batching window hết hạn, hoặc batch đạt giới hạn payload 6 MB. Để biết thêm thông tin, xem [Batching behavior](03-08-03-00-invocation-eventsourcemapping.md).

> **Cảnh báo**
>
> Lambda event source mapping xử lý mỗi event ít nhất một lần, và có thể xảy ra việc xử lý trùng record. Để tránh các vấn đề tiềm ẩn do event trùng, chúng tôi đặc biệt khuyến nghị bạn làm cho function code có tính idempotent. Để tìm hiểu thêm, xem [How do I make my Lambda function idempotent](https://repost.aws/knowledge-center/lambda-function-idempotent) trong AWS Knowledge Center.

Lambda không chờ các [extension](03-17-00-lambda-extensions.md) đã cấu hình chạy xong rồi mới gửi batch tiếp theo để xử lý. Nói cách khác, extension của bạn có thể vẫn chạy trong khi Lambda xử lý batch record tiếp theo. Điều này có thể gây throttling nếu bạn vượt các thiết lập hoặc giới hạn [concurrency](03-09-00-lambda-concurrency.md) của account. Để phát hiện đây có phải vấn đề tiềm ẩn không, theo dõi function và kiểm tra xem [concurrency metric](03-09-04-monitoring-concurrency.md) có cao hơn mức bạn dự kiến cho event source mapping không. Vì khoảng thời gian giữa các lần gọi ngắn, Lambda có thể tạm thời báo mức dùng concurrency cao hơn số shard. Điều này có thể xảy ra cả với Lambda Event Function không có extension.

Cấu hình thiết lập [ParallelizationFactor](https://docs.aws.amazon.com/lambda/latest/api/API_CreateEventSourceMapping.html#lambda-CreateEventSourceMapping-request-ParallelizationFactor) để xử lý một shard của Kinesis data stream bằng nhiều Lambda invocation cùng lúc. Bạn có thể chỉ định số batch đồng thời mà Lambda poll từ một shard bằng parallelization factor từ 1 (mặc định) tới 10. Ví dụ, khi đặt `ParallelizationFactor` là 2, bạn có thể có tối đa 200 Lambda invocation đồng thời để xử lý 100 Kinesis data shard (dù trên thực tế, bạn có thể thấy giá trị khác ở metric `ConcurrentExecutions`). Điều này giúp tăng throughput xử lý khi khối lượng dữ liệu biến động và `IteratorAge` cao. Khi bạn tăng số batch đồng thời trên mỗi shard, Lambda vẫn đảm bảo xử lý theo thứ tự ở mức partition key.

Bạn cũng có thể dùng `ParallelizationFactor` với Kinesis aggregation. Hành vi của event source mapping phụ thuộc vào việc bạn có dùng [enhanced fan-out](https://docs.aws.amazon.com/streams/latest/dev/enhanced-consumers.html) hay không:

- **Không có enhanced fan-out**: Mọi event bên trong một aggregated event phải có cùng partition key. Partition key đó cũng phải khớp với partition key của aggregated event. Nếu các event bên trong aggregated event có partition key khác nhau, Lambda không thể đảm bảo xử lý các event theo thứ tự theo partition key.
- **Có enhanced fan-out**: Trước tiên, Lambda giải mã aggregated event thành các event riêng lẻ. Aggregated event có thể có partition key khác với các event mà nó chứa. Tuy nhiên, các event không tương ứng với partition key sẽ [bị bỏ và mất](https://github.com/awslabs/kinesis-aggregation/blob/master/potential_data_loss.md). Lambda không xử lý các event này, và không gửi chúng tới failure destination đã cấu hình.

**💡 Giải thích thêm**

| | Standard iterator | Enhanced fan-out |
| --- | --- | --- |
| Cách lấy record | Lambda poll, cơ bản 1 lần/giây mỗi shard | Kinesis đẩy record qua kết nối HTTP/2 |
| Read throughput | Chia sẻ với consumer khác | Riêng cho consumer này |
| Phí | Theo shard | Theo shard, cộng dữ liệu đọc từ stream |

Có hai cách tăng xử lý song song: thêm shard, hoặc tăng `ParallelizationFactor`. Cả hai đều giữ thứ tự của các record cùng partition key, với ngoại lệ về aggregation nêu ở trên.

## 2. Event ví dụ

**📘 Theo docs AWS**

**Ví dụ**

```
{
    "Records": [
        {
            "kinesis": {
                "kinesisSchemaVersion": "1.0",
                "partitionKey": "1",
                "sequenceNumber": "49590338271490256608559692538361571095921575989136588898",
                "data": "SGVsbG8sIHRoaXMgaXMgYSB0ZXN0Lg==",
                "approximateArrivalTimestamp": 1545084650.987
            },
            "eventSource": "aws:kinesis",
            "eventVersion": "1.0",
            "eventID": "shardId-000000000006:49590338271490256608559692538361571095921575989136588898",
            "eventName": "aws:kinesis:record",
            "invokeIdentityArn": "arn:aws:iam::123456789012:role/lambda-role",
            "awsRegion": "us-east-2",
            "eventSourceARN": "arn:aws:kinesis:us-east-2:123456789012:stream/lambda-stream"
        },
        {
            "kinesis": {
                "kinesisSchemaVersion": "1.0",
                "partitionKey": "1",
                "sequenceNumber": "49590338271490256608559692540925702759324208523137515618",
                "data": "VGhpcyBpcyBvbmx5IGEgdGVzdC4=",
                "approximateArrivalTimestamp": 1545084711.166
            },
            "eventSource": "aws:kinesis",
            "eventVersion": "1.0",
            "eventID": "shardId-000000000006:49590338271490256608559692540925702759324208523137515618",
            "eventName": "aws:kinesis:record",
            "invokeIdentityArn": "arn:aws:iam::123456789012:role/lambda-role",
            "awsRegion": "us-east-2",
            "eventSourceARN": "arn:aws:kinesis:us-east-2:123456789012:stream/lambda-stream"
        }
    ]
}
```

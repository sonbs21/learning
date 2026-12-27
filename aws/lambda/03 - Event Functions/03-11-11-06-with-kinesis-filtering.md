# Using event filtering with a Kinesis event source

> Nguồn: **AWS Lambda Developer Guide — Using event filtering with a Kinesis event source**
> <https://docs.aws.amazon.com/lambda/latest/dg/with-kinesis-filtering.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Cơ bản về lọc Kinesis event](#1-cơ-bản-về-lọc-kinesis-event)
2. [Lọc Kinesis aggregated record](#2-lọc-kinesis-aggregated-record)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể dùng event filtering để kiểm soát record nào từ một stream hoặc queue được Lambda gửi tới Event Function. Để biết thông tin chung về cách event filtering hoạt động, xem [Control which events Lambda sends to your Event Function](03-08-04-invocation-eventfiltering.md).

Phần này tập trung vào event filtering cho Kinesis event source.

> **Lưu ý**
>
> Kinesis event source mapping chỉ hỗ trợ lọc trên key `data`.

## 1. Cơ bản về lọc Kinesis event

**📘 Theo docs AWS**

Giả sử một producer đang đưa dữ liệu định dạng JSON vào Kinesis data stream của bạn. Một record ví dụ trông như sau, với dữ liệu JSON được chuyển thành chuỗi mã hóa Base64 trong field `data`.

```
{
    "kinesis": {
        "kinesisSchemaVersion": "1.0",
        "partitionKey": "1",
        "sequenceNumber": "49590338271490256608559692538361571095921575989136588898",
        "data": "eyJSZWNvcmROdW1iZXIiOiAiMDAwMSIsICJUaW1lU3RhbXAiOiAieXl5eS1tbS1kZFRoaDptbTpzcyIsICJSZXF1ZXN0Q29kZSI6ICJBQUFBIn0=",
        "approximateArrivalTimestamp": 1545084650.987
        },
    "eventSource": "aws:kinesis",
    "eventVersion": "1.0",
    "eventID": "shardId-000000000006:49590338271490256608559692538361571095921575989136588898",
    "eventName": "aws:kinesis:record",
    "invokeIdentityArn": "arn:aws:iam::123456789012:role/lambda-role",
    "awsRegion": "us-east-2",
    "eventSourceARN": "arn:aws:kinesis:us-east-2:123456789012:stream/lambda-stream"
}
```

Miễn là dữ liệu producer đưa vào stream là JSON hợp lệ, bạn có thể dùng event filtering để lọc record bằng key `data`. Giả sử một producer đang đưa record vào Kinesis stream theo định dạng JSON sau.

```
{
    "record": 12345,
    "order": {
        "type": "buy",
        "stock": "ANYCO",
        "quantity": 1000
        }
}
```

Để chỉ lọc lấy các record có order type là "buy", object `FilterCriteria` sẽ như sau.

```
{
    "Filters": [
        {
            "Pattern": "{ \"data\" : { \"order\" : { \"type\" : [ \"buy\" ] } } }"
        }
    ]
}
```

Để dễ nhìn hơn, đây là giá trị `Pattern` của filter viết dưới dạng JSON thường.

```
{
    "data": {
        "order": {
            "type": [ "buy" ]
            }
      }
}
```

Bạn có thể thêm filter bằng console, AWS CLI hoặc một AWS SAM template.

**Console**

Để thêm filter này bằng console, làm theo hướng dẫn trong [Attaching filter criteria to an event source mapping (console)](03-08-04-invocation-eventfiltering.md) và nhập chuỗi sau vào **Filter criteria**.

```
{ "data" : { "order" : { "type" : [ "buy" ] } } }
```

**AWS CLI**

Để tạo một event source mapping mới với filter criteria này bằng AWS Command Line Interface (AWS CLI), chạy lệnh sau.

```
aws lambda create-event-source-mapping \
    --function-name my-function \
    --event-source-arn arn:aws:kinesis:us-east-2:123456789012:stream/my-stream \
    --filter-criteria '{"Filters": [{"Pattern": "{ \"data\" : { \"order\" : { \"type\" : [ \"buy\" ] } } }"}]}'
```

Để thêm filter criteria này vào một event source mapping có sẵn, chạy lệnh sau.

```
aws lambda update-event-source-mapping \
    --uuid "a1b2c3d4-5678-90ab-cdef-11111EXAMPLE" \
    --filter-criteria '{"Filters": [{"Pattern": "{ \"data\" : { \"order\" : { \"type\" : [ \"buy\" ] } } }"}]}'
```

**AWS SAM**

Để thêm filter này bằng AWS SAM, thêm đoạn sau vào YAML template cho event source của bạn.

```YAML
FilterCriteria:
  Filters:
    - Pattern: '{ "data" : { "order" : { "type" : [ "buy" ] } } }'
```

Để lọc đúng event từ Kinesis source, cả field dữ liệu và filter criteria cho field dữ liệu đều phải ở định dạng JSON hợp lệ. Nếu một trong hai không phải JSON hợp lệ, Lambda bỏ message hoặc ném exception. Bảng sau tóm tắt hành vi cụ thể:

| Định dạng dữ liệu đến | Định dạng filter pattern cho data property | Hành động |
| --- | --- | --- |
| JSON hợp lệ | JSON hợp lệ | Lambda lọc theo filter criteria của bạn. |
| JSON hợp lệ | Không có filter pattern cho data property | Lambda lọc (chỉ trên các metadata property khác) theo filter criteria của bạn. |
| JSON hợp lệ | Không phải JSON | Lambda ném exception tại thời điểm tạo hoặc cập nhật event source mapping. Filter pattern cho data property phải ở định dạng JSON hợp lệ. |
| Không phải JSON | JSON hợp lệ | Lambda bỏ record. |
| Không phải JSON | Không có filter pattern cho data property | Lambda lọc (chỉ trên các metadata property khác) theo filter criteria của bạn. |
| Không phải JSON | Không phải JSON | Lambda ném exception tại thời điểm tạo hoặc cập nhật event source mapping. Filter pattern cho data property phải ở định dạng JSON hợp lệ. |

**💡 Giải thích thêm**

- Trong record, `data` là chuỗi Base64. Nhưng khi viết filter, bạn viết theo nội dung JSON **đã giải mã** (`data` → `order` → `type`).
- Lệnh `create-event-source-mapping` mẫu thiếu `--starting-position`, tham số bắt buộc với Kinesis. Xem [Lambda parameters for Amazon Kinesis Data Streams event source mappings](03-11-11-05-services-kinesis-parameters.md).

## 2. Lọc Kinesis aggregated record

**📘 Theo docs AWS**

Với Kinesis, bạn có thể gộp nhiều record vào một Kinesis Data Streams record duy nhất để tăng data throughput. Lambda chỉ có thể áp dụng filter criteria cho aggregated record khi bạn dùng Kinesis [enhanced fan-out](https://docs.aws.amazon.com/streams/latest/dev/enhanced-consumers.html). Lọc aggregated record với Kinesis tiêu chuẩn không được hỗ trợ. Khi dùng enhanced fan-out, bạn cấu hình một Kinesis dedicated-throughput consumer làm trigger cho Lambda Event Function. Khi đó Lambda lọc các aggregated record và chỉ truyền các record đáp ứng filter criteria của bạn.

Để tìm hiểu thêm về Kinesis record aggregation, xem phần [Aggregation](https://docs.aws.amazon.com/streams/latest/dev/kinesis-kpl-concepts.html#kinesis-kpl-concepts-aggretation) trong trang Kinesis Producer Library (KPL) Key Concepts. Để tìm hiểu thêm về cách dùng Lambda với Kinesis enhanced fan-out, xem [Increasing real-time stream processing performance with Amazon Kinesis Data Streams enhanced fan-out and AWS Lambda](https://aws.amazon.com/blogs/compute/increasing-real-time-stream-processing-performance-with-amazon-kinesis-data-streams-enhanced-fan-out-and-aws-lambda/) trên AWS compute blog.

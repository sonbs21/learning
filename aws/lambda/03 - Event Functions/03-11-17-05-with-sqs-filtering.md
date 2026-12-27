# Using event filtering with an Amazon SQS event source

> Nguồn: **AWS Lambda Developer Guide — Using event filtering with an Amazon SQS event source**
> <https://docs.aws.amazon.com/lambda/latest/dg/with-sqs-filtering.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Cơ bản về lọc Amazon SQS event](#1-cơ-bản-về-lọc-amazon-sqs-event)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể dùng event filtering để kiểm soát record nào từ một stream hoặc queue được Lambda gửi tới Event Function. Để biết thông tin chung về cách event filtering hoạt động, xem [Control which events Lambda sends to your Event Function](03-08-04-invocation-eventfiltering.md).

Phần này tập trung vào event filtering cho Amazon SQS event source.

> **Lưu ý**
>
> Amazon SQS event source mapping chỉ hỗ trợ lọc trên key `body`.

## 1. Cơ bản về lọc Amazon SQS event

**📘 Theo docs AWS**

Giả sử Amazon SQS queue của bạn chứa các message theo định dạng JSON sau.

```
{
    "RecordNumber": 1234,
    "TimeStamp": "yyyy-mm-ddThh:mm:ss",
    "RequestCode": "AAAA"
}
```

Một record ví dụ của queue này trông như sau.

```
{
    "messageId": "059f36b4-87a3-44ab-83d2-661975830a7d",
    "receiptHandle": "AQEBwJnKyrHigUMZj6rYigCgxlaS3SLy0a...",
    "body": "{\n "RecordNumber": 1234,\n "TimeStamp": "yyyy-mm-ddThh:mm:ss",\n "RequestCode": "AAAA"\n}",
    "attributes": {
        "ApproximateReceiveCount": "1",
        "SentTimestamp": "1545082649183",
        "SenderId": "AIDAIENQZJOLO23YVJ4VO",
        "ApproximateFirstReceiveTimestamp": "1545082649185"
        },
    "messageAttributes": {},
    "md5OfBody": "e4e68fb7bd0e697a0ae8f1bb342846b3",
    "eventSource": "aws:sqs",
    "eventSourceARN": "arn:aws:sqs:us-west-2:123456789012:my-queue",
    "awsRegion": "us-west-2"
}
```

Để lọc dựa trên nội dung Amazon SQS message, dùng key `body` trong Amazon SQS message record. Giả sử bạn chỉ muốn xử lý các record có `RequestCode` trong Amazon SQS message là "BBBB". Object `FilterCriteria` sẽ như sau.

```
{
    "Filters": [
        {
            "Pattern": "{ \"body\" : { \"RequestCode\" : [ \"BBBB\" ] } }"
        }
    ]
}
```

Để dễ nhìn hơn, đây là giá trị `Pattern` của filter viết dưới dạng JSON thường.

```
{
    "body": {
        "RequestCode": [ "BBBB" ]
        }
}
```

Bạn có thể thêm filter bằng console, AWS CLI hoặc một AWS SAM template.

**Console**

Để thêm filter này bằng console, làm theo hướng dẫn trong [Attaching filter criteria to an event source mapping (console)](03-08-04-invocation-eventfiltering.md) và nhập chuỗi sau vào **Filter criteria**.

```
{ "body" : { "RequestCode" : [ "BBBB" ] } }
```

**AWS CLI**

Để tạo một event source mapping mới với filter criteria này bằng AWS Command Line Interface (AWS CLI), chạy lệnh sau.

```
aws lambda create-event-source-mapping \
    --function-name my-function \
    --event-source-arn arn:aws:sqs:us-east-2:123456789012:my-queue \
    --filter-criteria '{"Filters": [{"Pattern": "{ \"body\" : { \"RequestCode\" : [ \"BBBB\" ] } }"}]}'
```

Để thêm filter criteria này vào một event source mapping có sẵn, chạy lệnh sau.

```
aws lambda update-event-source-mapping \
    --uuid "a1b2c3d4-5678-90ab-cdef-11111EXAMPLE" \
    --filter-criteria '{"Filters": [{"Pattern": "{ \"body\" : { \"RequestCode\" : [ \"BBBB\" ] } }"}]}'
```

**AWS SAM**

Để thêm filter này bằng AWS SAM, thêm đoạn sau vào YAML template cho event source của bạn.

```YAML
FilterCriteria:
  Filters:
    - Pattern: '{ "body" : { "RequestCode" : [ "BBBB" ] } }'
```

Giả sử bạn muốn Event Function chỉ xử lý các record có `RecordNumber` lớn hơn 9999. Object `FilterCriteria` sẽ như sau.

```
{
    "Filters": [
        {
            "Pattern": "{ \"body\" : { \"RecordNumber\" : [ { \"numeric\": [ \">\", 9999 ] } ] } }"
        }
    ]
}
```

Để dễ nhìn hơn, đây là giá trị `Pattern` của filter viết dưới dạng JSON thường.

```
{
    "body": {
        "RecordNumber": [
            {
                "numeric": [ ">", 9999 ]
            }
        ]
    }
}
```

Bạn có thể thêm filter bằng console, AWS CLI hoặc một AWS SAM template.

**Console**

Để thêm filter này bằng console, làm theo hướng dẫn trong [Attaching filter criteria to an event source mapping (console)](03-08-04-invocation-eventfiltering.md) và nhập chuỗi sau vào **Filter criteria**.

```
{ "body" : { "RecordNumber" : [ { "numeric": [ ">", 9999 ] } ] } }
```

**AWS CLI**

Để tạo một event source mapping mới với filter criteria này bằng AWS Command Line Interface (AWS CLI), chạy lệnh sau.

```
aws lambda create-event-source-mapping \
    --function-name my-function \
    --event-source-arn arn:aws:sqs:us-east-2:123456789012:my-queue \
    --filter-criteria '{"Filters": [{"Pattern": "{ \"body\" : { \"RecordNumber\" : [ { \"numeric\": [ \">\", 9999 ] } ] } }"}]}'
```

Để thêm filter criteria này vào một event source mapping có sẵn, chạy lệnh sau.

```
aws lambda update-event-source-mapping \
    --uuid "a1b2c3d4-5678-90ab-cdef-11111EXAMPLE" \
    --filter-criteria '{"Filters": [{"Pattern": "{ \"body\" : { \"RecordNumber\" : [ { \"numeric\": [ \">\", 9999 ] } ] } }"}]}'
```

**AWS SAM**

Để thêm filter này bằng AWS SAM, thêm đoạn sau vào YAML template cho event source của bạn.

```YAML
FilterCriteria:
  Filters:
    - Pattern: '{ "body" : { "RecordNumber" : [ { "numeric": [ ">", 9999 ] } ] } }'
```

Với Amazon SQS, message body có thể là bất kỳ chuỗi nào. Tuy nhiên, điều này có thể gây vấn đề nếu `FilterCriteria` của bạn kỳ vọng `body` ở định dạng JSON hợp lệ. Trường hợp ngược lại cũng đúng: nếu message body đến ở định dạng JSON nhưng filter criteria kỳ vọng `body` là chuỗi thường, điều này có thể dẫn tới hành vi ngoài ý muốn.

Để tránh vấn đề này, đảm bảo định dạng của body trong `FilterCriteria` khớp với định dạng dự kiến của `body` trong các message bạn nhận từ queue. Trước khi lọc message, Lambda tự động đánh giá định dạng của message body đến và của filter pattern cho `body`. Nếu không khớp, Lambda bỏ message đó. Bảng sau tóm tắt việc đánh giá này:

| Định dạng `body` của message đến | Định dạng `body` của filter pattern | Hành động |
| --- | --- | --- |
| Chuỗi thường | Chuỗi thường | Lambda lọc theo filter criteria của bạn. |
| Chuỗi thường | Không có filter pattern cho data property | Lambda lọc (chỉ trên các metadata property khác) theo filter criteria của bạn. |
| Chuỗi thường | JSON hợp lệ | Lambda bỏ message. |
| JSON hợp lệ | Chuỗi thường | Lambda bỏ message. |
| JSON hợp lệ | Không có filter pattern cho data property | Lambda lọc (chỉ trên các metadata property khác) theo filter criteria của bạn. |
| JSON hợp lệ | JSON hợp lệ | Lambda lọc theo filter criteria của bạn. |

**💡 Giải thích thêm**

Hai hàng "Lambda bỏ message" là chỗ dễ mất dữ liệu nhất: message không khớp định dạng sẽ không tới function. Nếu queue có cả message JSON và message chuỗi thường, một filter JSON sẽ bỏ hết message chuỗi thường.

Record ví dụ trên trang gốc không phải JSON hợp lệ: các dấu `"` bên trong `body` chưa được escape. Dòng đó viết đúng sẽ là:

```
"body": "{\n \"RecordNumber\": 1234,\n \"TimeStamp\": \"yyyy-mm-ddThh:mm:ss\",\n \"RequestCode\": \"AAAA\"\n}",
```

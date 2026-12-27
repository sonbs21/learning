# Filter events from an Amazon MQ event source

> Nguồn: **AWS Lambda Developer Guide — Filter events from an Amazon MQ event source**
> <https://docs.aws.amazon.com/lambda/latest/dg/with-mq-filtering.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Cơ bản về lọc Amazon MQ event](#1-cơ-bản-về-lọc-amazon-mq-event)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể dùng event filtering để kiểm soát record nào từ một stream hoặc queue được Lambda gửi tới Event Function. Để biết thông tin chung về cách event filtering hoạt động, xem [Control which events Lambda sends to your Event Function](03-08-04-invocation-eventfiltering.md).

Phần này tập trung vào event filtering cho Amazon MQ event source.

> **Lưu ý**
>
> Amazon MQ event source mapping chỉ hỗ trợ lọc trên key `data`.

## 1. Cơ bản về lọc Amazon MQ event

**📘 Theo docs AWS**

Giả sử Amazon MQ message queue của bạn chứa các message ở định dạng JSON hợp lệ hoặc dạng chuỗi thường. Một record ví dụ trông như sau, với dữ liệu được chuyển thành chuỗi mã hóa Base64 trong field `data`.

**ActiveMQ**

```json
{ 
    "messageID": "ID:b-9bcfa592-423a-4942-879d-eb284b418fc8-1.mq.us-east-2.amazonaws.com-37557-1234520418293-4:1:1:1:1", 
    "messageType": "jms/text-message",
    "deliveryMode": 1,
    "replyTo": null,
    "type": null,
    "expiration": "60000",
    "priority": 1,
    "correlationId": "myJMSCoID",
    "redelivered": false,
    "destination": { 
      "physicalName": "testQueue" 
    },
    "data":"QUJDOkFBQUE=",
    "timestamp": 1598827811958,
    "brokerInTime": 1598827811958, 
    "brokerOutTime": 1598827811959, 
    "properties": {
      "index": "1",
      "doAlarm": "false",
      "myCustomProperty": "value"
    }
}
```

**RabbitMQ**

```json
{
    "basicProperties": {
        "contentType": "text/plain",
        "contentEncoding": null,
        "headers": {
            "header1": {
                "bytes": [
                  118,
                  97,
                  108,
                  117,
                  101,
                  49
                ]
            },
            "header2": {
                "bytes": [
                  118,
                  97,
                  108,
                  117,
                  101,
                  50
                ]
            },
            "numberInHeader": 10
        },
        "deliveryMode": 1,
        "priority": 34,
        "correlationId": null,
        "replyTo": null,
        "expiration": "60000",
        "messageId": null,
        "timestamp": "Jan 1, 1970, 12:33:41 AM",
        "type": null,
        "userId": "AIDACKCEVSQ6C2EXAMPLE",
        "appId": null,
        "clusterId": null,
        "bodySize": 80
        },
    "redelivered": false,
    "data": "eyJ0aW1lb3V0IjowLCJkYXRhIjoiQ1pybWYwR3c4T3Y0YnFMUXhENEUifQ=="
}
```

Với cả Active MQ broker và Rabbit MQ broker, bạn có thể dùng event filtering để lọc record bằng key `data`. Giả sử Amazon MQ queue của bạn chứa các message theo định dạng JSON sau.

```
{
    "timeout": 0,
    "IPAddress": "203.0.113.254"
}
```

Để chỉ lọc lấy các record có field `timeout` lớn hơn 0, object `FilterCriteria` sẽ như sau.

```
{
    "Filters": [
        {
            "Pattern": "{ \"data\" : { \"timeout\" : [ { \"numeric\": [ \">\", 0] } } ] } }"
        }
    ]
}
```

Để dễ nhìn hơn, đây là giá trị `Pattern` của filter viết dưới dạng JSON thường.

```
{
    "data": {
        "timeout": [ { "numeric": [ ">", 0 ] } ]
        }
}
```

Bạn có thể thêm filter bằng console, AWS CLI hoặc một AWS SAM template.

**Console**

Để thêm filter này bằng console, làm theo hướng dẫn trong [Attaching filter criteria to an event source mapping (console)](03-08-04-invocation-eventfiltering.md) và nhập chuỗi sau vào **Filter criteria**.

```
{ "data" : { "timeout" : [ { "numeric": [ ">", 0 ] } ] } }
```

**AWS CLI**

Để tạo một event source mapping mới với filter criteria này bằng AWS Command Line Interface (AWS CLI), chạy lệnh sau.

```
aws lambda create-event-source-mapping \
    --function-name my-function \
    --event-source-arn arn:aws:mq:us-east-2:123456789012:broker:my-broker:b-8ac7cc01-5898-482d-be2f-a6b596050ea8 \
    --filter-criteria '{"Filters": [{"Pattern": "{ \"data\" : { \"timeout\" : [ { \"numeric\": [ \">\", 0 ] } ] } }"}]}'
```

Để thêm filter criteria này vào một event source mapping có sẵn, chạy lệnh sau.

```
aws lambda update-event-source-mapping \
    --uuid "a1b2c3d4-5678-90ab-cdef-11111EXAMPLE" \
    --filter-criteria '{"Filters": [{"Pattern": "{ \"data\" : { \"timeout\" : [ { \"numeric\": [ \">\", 0 ] } ] } }"}]}'
```

Để thêm filter criteria này vào một event source mapping có sẵn, chạy lệnh sau.

```
aws lambda update-event-source-mapping \
    --uuid "a1b2c3d4-5678-90ab-cdef-11111EXAMPLE" \
    --filter-criteria '{"Filters": [{"Pattern": "{ \"data\" : { \"timeout\" : [ { \"numeric\": [ \">\", 0 ] } ] } }"}]}'
```

**AWS SAM**

Để thêm filter này bằng AWS SAM, thêm đoạn sau vào YAML template cho event source của bạn.

```YAML
FilterCriteria:
  Filters:
    - Pattern: '{ "data" : { "timeout" : [ { "numeric": [ ">", 0 ] } ] } }'
```

Với Amazon MQ, bạn cũng có thể lọc các record có message là chuỗi thường. Giả sử bạn chỉ muốn xử lý các record có message bắt đầu bằng "Result: ". Object `FilterCriteria` sẽ như sau.

```
{
    "Filters": [
        {
            "Pattern": "{ \"data\" : [ { \"prefix\": \"Result: \" } ] }"
        }
    ]
}
```

Để dễ nhìn hơn, đây là giá trị `Pattern` của filter viết dưới dạng JSON thường.

```
{
    "data": [
        {
        "prefix": "Result: "
        }
    ]
}
```

Bạn có thể thêm filter bằng console, AWS CLI hoặc một AWS SAM template.

**Console**

Để thêm filter này bằng console, làm theo hướng dẫn trong [Attaching filter criteria to an event source mapping (console)](03-08-04-invocation-eventfiltering.md) và nhập chuỗi sau vào **Filter criteria**.

```
{ "data" : [ { "prefix": "Result: " } ] }
```

**AWS CLI**

Để tạo một event source mapping mới với filter criteria này bằng AWS Command Line Interface (AWS CLI), chạy lệnh sau.

```
aws lambda create-event-source-mapping \
    --function-name my-function \
    --event-source-arn arn:aws:mq:us-east-2:123456789012:broker:my-broker:b-8ac7cc01-5898-482d-be2f-a6b596050ea8 \
    --filter-criteria '{"Filters": [{"Pattern": "{ \"data\" : [ { \"prefix\": \"Result: \" } ] }"}]}'
```

Để thêm filter criteria này vào một event source mapping có sẵn, chạy lệnh sau.

```
aws lambda update-event-source-mapping \
    --uuid "a1b2c3d4-5678-90ab-cdef-11111EXAMPLE" \
    --filter-criteria '{"Filters": [{"Pattern": "{ \"data\" : [ { \"prefix\": \"Result: \" } ] }"}]}'
```

**AWS SAM**

Để thêm filter này bằng AWS SAM, thêm đoạn sau vào YAML template cho event source của bạn.

```YAML
FilterCriteria:
  Filters:
    - Pattern: '{ "data" : [ { "prefix": "Result " } ] }'
```

Message của Amazon MQ phải là chuỗi mã hóa UTF-8, ở dạng chuỗi thường hoặc định dạng JSON. Đó là vì Lambda giải mã mảng byte của Amazon MQ thành UTF-8 trước khi áp dụng filter criteria. Nếu message dùng một encoding khác, như UTF-16 hoặc ASCII, hoặc nếu định dạng message không khớp định dạng `FilterCriteria`, Lambda chỉ xử lý các metadata filter. Bảng sau tóm tắt hành vi cụ thể:

| Định dạng message đến | Định dạng filter pattern cho message property | Hành động |
| --- | --- | --- |
| Chuỗi thường | Chuỗi thường | Lambda lọc theo filter criteria của bạn. |
| Chuỗi thường | Không có filter pattern cho data property | Lambda lọc (chỉ trên các metadata property khác) theo filter criteria của bạn. |
| Chuỗi thường | JSON hợp lệ | Lambda lọc (chỉ trên các metadata property khác) theo filter criteria của bạn. |
| JSON hợp lệ | Chuỗi thường | Lambda lọc (chỉ trên các metadata property khác) theo filter criteria của bạn. |
| JSON hợp lệ | Không có filter pattern cho data property | Lambda lọc (chỉ trên các metadata property khác) theo filter criteria của bạn. |
| JSON hợp lệ | JSON hợp lệ | Lambda lọc theo filter criteria của bạn. |
| Chuỗi không mã hóa UTF-8 | JSON, chuỗi thường, hoặc không có pattern | Lambda lọc (chỉ trên các metadata property khác) theo filter criteria của bạn. |

**💡 Giải thích thêm**

Khi định dạng message và filter **không khớp nhau**, record không bị bỏ mà filter trên `data` bị bỏ qua. Vì vậy function vẫn có thể nhận những message bạn không muốn.

Một số mẫu trên trang gốc có lỗi:

- Object `FilterCriteria` đầu tiên (lọc `timeout`) thừa một dấu `}` trước `]`, nên `Pattern` không phải JSON hợp lệ. Giá trị đúng là:

```json
{
    "Filters": [
        {
            "Pattern": "{ \"data\" : { \"timeout\" : [ { \"numeric\": [ \">\", 0 ] } ] } }"
        }
    ]
}
```

- Lệnh `update-event-source-mapping` cho filter `timeout` bị lặp lại hai lần giống hệt nhau.
- Mẫu AWS SAM cho chuỗi thường viết `"Result "`, thiếu dấu `:` so với `"Result: "` ở các mẫu khác.
- Hai lệnh `create-event-source-mapping` chưa chỉ định queue và credential của broker. Xem `Queues` và `SourceAccessConfigurations` trong [Event source mapping parameters](03-11-13-02-services-mq-params.md).

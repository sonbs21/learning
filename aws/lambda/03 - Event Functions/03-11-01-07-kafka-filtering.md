# Filtering events from Amazon MSK and self-managed Apache Kafka event sources

> Nguồn: **AWS Lambda Developer Guide — Filtering events from Amazon MSK and self-managed Apache Kafka event sources**
> <https://docs.aws.amazon.com/lambda/latest/dg/kafka-filtering.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Cơ bản về lọc Kafka event](#1-cơ-bản-về-lọc-kafka-event)
   - [1.1. Lọc message dạng JSON](#11-lọc-message-dạng-json)
   - [1.2. Lọc message dạng chuỗi thường](#12-lọc-message-dạng-chuỗi-thường)
   - [1.3. Encoding và định dạng của message](#13-encoding-và-định-dạng-của-message)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể dùng event filtering để kiểm soát record nào từ một stream hoặc queue được Lambda gửi tới Event Function. Để biết thông tin chung về cách event filtering hoạt động, xem [Control which events Lambda sends to your Event Function](03-08-04-invocation-eventfiltering.md).

> **Lưu ý**
>
> Amazon MSK và self-managed Apache Kafka event source mapping chỉ hỗ trợ lọc trên key `value`.

## 1. Cơ bản về lọc Kafka event

**📘 Theo docs AWS**

Giả sử một producer đang ghi message vào một topic trong Kafka cluster của bạn, ở định dạng JSON hợp lệ hoặc dưới dạng chuỗi thường. Một record ví dụ trông như sau, với message được chuyển thành chuỗi mã hóa Base64 trong field `value`.

```
{
    "mytopic-0":[
        {
            "topic":"mytopic",
            "partition":0,
            "offset":15,
            "timestamp":1545084650987,
            "timestampType":"CREATE_TIME",
            "value":"SGVsbG8sIHRoaXMgaXMgYSB0ZXN0Lg==",
            "headers":[]
        }
    ]
}
```

### 1.1. Lọc message dạng JSON

**📘 Theo docs AWS**

Giả sử Apache Kafka producer của bạn đang ghi message vào topic theo định dạng JSON sau.

```JSON
{
    "device_ID": "AB1234",
    "session":{
        "start_time": "yyyy-mm-ddThh:mm:ss",
        "duration": 162
    }
}
```

Bạn có thể dùng key `value` để lọc record. Giả sử bạn muốn chỉ lọc lấy các record có `device_ID` bắt đầu bằng các chữ AB. Object `FilterCriteria` sẽ như sau.

```
{
    "Filters": [
        {
            "Pattern": "{ \"value\" : { \"device_ID\" : [ { \"prefix\": \"AB\" } ] } }"
        }
    ]
}
```

Để rõ hơn, đây là giá trị `Pattern` của filter được viết ra ở dạng JSON thường.

```
{
    "value": {
        "device_ID": [ { "prefix": "AB" } ]
      }
}
```

Bạn có thể thêm filter bằng console, AWS CLI hoặc một AWS SAM template.

**Console**

Để thêm filter này bằng console, làm theo hướng dẫn trong [Attaching filter criteria to an event source mapping (console)](03-08-04-invocation-eventfiltering.md) và nhập chuỗi sau cho **Filter criteria**.

```
{ "value" : { "device_ID" : [ { "prefix":  "AB" } ] } }
```

**AWS CLI**

Để tạo một event source mapping mới với filter criteria này bằng AWS Command Line Interface (AWS CLI), chạy lệnh sau.

```
aws lambda create-event-source-mapping \
    --function-name my-function \
    --event-source-arn arn:aws:kafka:us-east-2:123456789012:cluster/my-cluster/b-8ac7cc01-5898-482d-be2f-a6b596050ea8 \
    --filter-criteria '{"Filters": [{"Pattern": "{ \"value\" : { \"device_ID\" : [ { \"prefix\":  \"AB\" } ] } }"}]}'
```

Để thêm filter criteria này vào một event source mapping đã có, chạy lệnh sau.

```
aws lambda update-event-source-mapping \
    --uuid "a1b2c3d4-5678-90ab-cdef-11111EXAMPLE" \
    --filter-criteria '{"Filters": [{"Pattern": "{ \"value\" : { \"device_ID\" : [ { \"prefix\":  \"AB\" } ] } }"}]}'
```

**AWS SAM**

Để thêm filter này bằng AWS SAM, thêm đoạn sau vào YAML template cho event source của bạn.

```YAML
FilterCriteria:
  Filters:
    - Pattern: '{ "value" : { "device_ID" : [ { "prefix":  "AB" } ] } }'
```

### 1.2. Lọc message dạng chuỗi thường

**📘 Theo docs AWS**

Với Kafka, bạn cũng có thể lọc các record có message là chuỗi thường. Giả sử bạn muốn bỏ qua các message có chuỗi là "error". Object `FilterCriteria` sẽ như sau.

```
{
    "Filters": [
        {
            "Pattern": "{ \"value\" : [ { \"anything-but\": [ \"error\" ] } ] }"
        }
    ]
}
```

Để rõ hơn, đây là giá trị `Pattern` của filter được viết ra ở dạng JSON thường.

```
{
    "value": [
        {
        "anything-but": [ "error" ]
        }
    ]
}
```

Bạn có thể thêm filter bằng console, AWS CLI hoặc một AWS SAM template.

**Console**

Để thêm filter này bằng console, làm theo hướng dẫn trong [Attaching filter criteria to an event source mapping (console)](03-08-04-invocation-eventfiltering.md) và nhập chuỗi sau cho **Filter criteria**.

```
{ "value" : [ { "anything-but": [ "error" ] } ] }
```

**AWS CLI**

Để tạo một event source mapping mới với filter criteria này bằng AWS Command Line Interface (AWS CLI), chạy lệnh sau.

```
aws lambda create-event-source-mapping \
    --function-name my-function \
    --event-source-arn arn:aws:kafka:us-east-2:123456789012:cluster/my-cluster/b-8ac7cc01-5898-482d-be2f-a6b596050ea8 \
    --filter-criteria '{"Filters": [{"Pattern": "{ \"value\" : [ { \"anything-but\": [ \"error\" ] } ] }"}]}'
```

Để thêm filter criteria này vào một event source mapping đã có, chạy lệnh sau.

```
aws lambda update-event-source-mapping \
    --uuid "a1b2c3d4-5678-90ab-cdef-11111EXAMPLE" \
    --filter-criteria '{"Filters": [{"Pattern": "{ \"value\" : [ { \"anything-but\": [ \"error\" ] } ] }"}]}'
```

**AWS SAM**

Để thêm filter này bằng AWS SAM, thêm đoạn sau vào YAML template cho event source của bạn.

```YAML
FilterCriteria:
  Filters:
    - Pattern: '{ "value" : [ { "anything-but": [ "error" ] } ] }'
```

### 1.3. Encoding và định dạng của message

**📘 Theo docs AWS**

Kafka message phải là chuỗi mã hóa UTF-8, dạng chuỗi thường hoặc JSON. Lý do là Lambda decode mảng byte của Kafka thành UTF-8 trước khi áp dụng filter criteria. Nếu message dùng encoding khác, như UTF-16 hoặc ASCII, hoặc nếu định dạng message không khớp định dạng của `FilterCriteria`, Lambda chỉ xử lý các metadata filter. Bảng sau tóm tắt hành vi cụ thể:

| Định dạng message đến | Định dạng filter pattern cho thuộc tính message | Hành động |
| --- | --- | --- |
| Chuỗi thường | Chuỗi thường | Lambda lọc theo filter criteria của bạn. |
| Chuỗi thường | Không có filter pattern cho thuộc tính dữ liệu | Lambda lọc (chỉ trên các thuộc tính metadata khác) theo filter criteria của bạn. |
| Chuỗi thường | JSON hợp lệ | Lambda lọc (chỉ trên các thuộc tính metadata khác) theo filter criteria của bạn. |
| JSON hợp lệ | Chuỗi thường | Lambda lọc (chỉ trên các thuộc tính metadata khác) theo filter criteria của bạn. |
| JSON hợp lệ | Không có filter pattern cho thuộc tính dữ liệu | Lambda lọc (chỉ trên các thuộc tính metadata khác) theo filter criteria của bạn. |
| JSON hợp lệ | JSON hợp lệ | Lambda lọc theo filter criteria của bạn. |
| Chuỗi không mã hóa UTF-8 | JSON, chuỗi thường hoặc không có pattern | Lambda lọc (chỉ trên các thuộc tính metadata khác) theo filter criteria của bạn. |

**💡 Giải thích thêm**

- Bạn viết pattern theo nội dung đã decode, không phải theo chuỗi Base64, vì Lambda decode trước rồi mới lọc.
- Chỉ hai trường hợp nội dung message thực sự được lọc: chuỗi thường với pattern chuỗi thường, và JSON với pattern JSON.

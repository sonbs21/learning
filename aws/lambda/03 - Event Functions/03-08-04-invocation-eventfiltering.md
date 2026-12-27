# Control which events Lambda sends to your Event Function

> Nguồn: **AWS Lambda Developer Guide — Control which events Lambda sends to your Event Function**
> <https://docs.aws.amazon.com/lambda/latest/dg/invocation-eventfiltering.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Hiểu cơ bản về event filtering](#1-hiểu-cơ-bản-về-event-filtering)
2. [Xử lý record không khớp filter criteria](#2-xử-lý-record-không-khớp-filter-criteria)
3. [Cú pháp filter rule](#3-cú-pháp-filter-rule)
4. [Gắn filter criteria vào event source mapping (console)](#4-gắn-filter-criteria-vào-event-source-mapping-console)
5. [Gắn filter criteria vào event source mapping (AWS CLI)](#5-gắn-filter-criteria-vào-event-source-mapping-aws-cli)
6. [Gắn filter criteria vào event source mapping (AWS SAM)](#6-gắn-filter-criteria-vào-event-source-mapping-aws-sam)
7. [Mã hóa filter criteria](#7-mã-hóa-filter-criteria)
8. [Dùng filter với các dịch vụ AWS khác nhau](#8-dùng-filter-với-các-dịch-vụ-aws-khác-nhau)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể dùng event filtering để điều khiển record nào từ stream hoặc queue được Lambda gửi tới function. Ví dụ, bạn có thể thêm một filter để function chỉ xử lý các Amazon SQS message chứa những tham số dữ liệu nhất định. Event filtering chỉ hoạt động với một số event source mapping. Bạn có thể thêm filter vào event source mapping của các dịch vụ AWS sau:

- Amazon DynamoDB
- Amazon Kinesis Data Streams
- Amazon MQ
- Amazon Managed Streaming for Apache Kafka (Amazon MSK)
- Self-managed Apache Kafka
- Amazon Simple Queue Service (Amazon SQS)

Để biết thông tin riêng về filtering với từng event source, xem [Dùng filter với các dịch vụ AWS khác nhau](#8-dùng-filter-với-các-dịch-vụ-aws-khác-nhau). Lambda không hỗ trợ event filtering cho Amazon DocumentDB.

Mặc định, bạn có thể định nghĩa tối đa năm filter khác nhau cho một event source mapping. Các filter được kết hợp với nhau bằng phép OR logic. Nếu một record từ event source thỏa một hoặc nhiều filter, Lambda đưa record đó vào event tiếp theo gửi tới function. Nếu không filter nào được thỏa, Lambda loại bỏ record.

> **Lưu ý**
>
> Nếu cần định nghĩa hơn năm filter cho một event source, bạn có thể yêu cầu tăng quota lên tối đa 10 filter cho mỗi event source. Nếu bạn cố thêm nhiều filter hơn quota hiện tại cho phép, Lambda trả về lỗi khi bạn cố tạo event source.

## 1. Hiểu cơ bản về event filtering

**📘 Theo docs AWS**

Một object filter criteria (`FilterCriteria`) là một cấu trúc gồm danh sách các filter (`Filters`). Mỗi filter là một cấu trúc định nghĩa một event filtering pattern (`Pattern`). Pattern là dạng chuỗi của một JSON filter rule. Cấu trúc của object `FilterCriteria` như sau.

```
{
   "Filters": [
        {
            "Pattern": "{ \"Metadata1\": [ rule1 ], \"data\": { \"Data1\": [ rule2 ] }}"
        }
    ]
}
```

Để dễ nhìn hơn, đây là giá trị `Pattern` của filter được mở ra ở dạng JSON thuần.

```
{
    "Metadata1": [ rule1 ],
    "data": {
        "Data1": [ rule2 ]
    }
}
```

Filter pattern có thể gồm metadata property, data property, hoặc cả hai. Các tham số metadata có sẵn và định dạng của tham số dữ liệu khác nhau tùy dịch vụ AWS đóng vai trò event source. Ví dụ, giả sử event source mapping nhận record sau từ một Amazon SQS queue:

```JSON
{
    "messageId": "059f36b4-87a3-44ab-83d2-661975830a7d",
    "receiptHandle": "AQEBwJnKyrHigUMZj6rYigCgxlaS3SLy0a...",
    "body": "{\\n \"City\": \"Seattle\",\\n \"State\": \"WA\",\\n \"Temperature\": \"46\"\\n}",
    "attributes": {
        "ApproximateReceiveCount": "1",
        "SentTimestamp": "1545082649183",
        "SenderId": "AIDAIENQZJOLO23YVJ4VO",
        "ApproximateFirstReceiveTimestamp": "1545082649185"
    },
    "messageAttributes": {},
    "md5OfBody": "e4e68fb7bd0e697a0ae8f1bb342846b3",
    "eventSource": "aws:sqs",
    "eventSourceARN": "arn:aws:sqs:us-east-2:123456789012:my-queue",
    "awsRegion": "us-east-2"
}
```

- **Metadata property** là các field chứa thông tin về event đã tạo ra record. Trong record Amazon SQS ví dụ, các metadata property gồm những field như `messageID`, `eventSourceArn` và `awsRegion`.
- **Data property** là các field của record chứa dữ liệu từ stream hoặc queue. Trong event Amazon SQS ví dụ, key của field dữ liệu là `body`, và các data property là các field `City`, `State` và `Temperature`.

Các loại event source khác nhau dùng key khác nhau cho field dữ liệu. Để lọc theo data property, hãy bảo đảm bạn dùng đúng key trong pattern của filter. Để xem danh sách key lọc dữ liệu và ví dụ filter pattern cho từng dịch vụ AWS được hỗ trợ, xem [Dùng filter với các dịch vụ AWS khác nhau](#8-dùng-filter-với-các-dịch-vụ-aws-khác-nhau).

Event filtering xử lý được JSON nhiều cấp. Ví dụ, xét đoạn record sau từ một DynamoDB stream:

```
"dynamodb": {
    "Keys": {
        "ID": {
            "S": "ABCD"
        }
        "Number": {
            "N": "1234"
    },
    ...
}
```

Giả sử bạn chỉ muốn xử lý các record có giá trị sort key `Number` là 4567. Khi đó, object `FilterCriteria` sẽ như sau:

```
{
    "Filters": [
        {
            "Pattern": "{ \"dynamodb\": { \"Keys\": { \"Number\": { \"N\": [ "4567" ] } } } }"
        }
    ]
}
```

Để dễ nhìn hơn, đây là giá trị `Pattern` của filter được mở ra ở dạng JSON thuần.

```
{
    "dynamodb": {
        "Keys": {
            "Number": {
                "N": [ "4567" ]
                }
            }
        }
}
```

**💡 Giải thích thêm**

- `Pattern` là một *chuỗi*, không phải object JSON. Vì vậy mọi dấu `"` bên trong nó phải viết thành `\"`.
- Ví dụ `FilterCriteria` ở trên chép nguyên từ docs gốc và quên escape ở `"4567"`. Khi dùng, viết `[ \"4567\" ]`. Đoạn record DynamoDB phía trên cũng thiếu dấu `,` và `}`, nên chỉ để minh họa cấu trúc.

## 2. Xử lý record không khớp filter criteria

**📘 Theo docs AWS**

Cách Lambda xử lý record không khớp filter criteria phụ thuộc vào event source.

- Với **Amazon SQS**, nếu một message không thỏa filter criteria, Lambda tự động xóa message khỏi queue. Bạn không phải xóa thủ công các message này trong Amazon SQS.
- Với **Kinesis** và **DynamoDB**, sau khi filter criteria đánh giá một record, stream iterator đi tiếp qua record này. Nếu record không thỏa filter criteria, bạn không phải xóa thủ công record khỏi event source. Sau retention period, Kinesis và DynamoDB tự động xóa các record cũ này. Nếu muốn record bị xóa sớm hơn, xem [Changing the Data Retention Period](https://docs.aws.amazon.com/streams/latest/dev/kinesis-extended-retention.html).
- Với message **Amazon MSK**, **self-managed Apache Kafka** và **Amazon MQ**, Lambda bỏ các message không khớp mọi field có trong filter. Với Amazon MSK và self-managed Apache Kafka, Lambda commit offset cho cả message khớp và không khớp sau khi gọi Event Function thành công. Với Amazon MQ, Lambda acknowledge các message khớp sau khi gọi function thành công, và acknowledge các message không khớp ngay lúc lọc chúng.

**💡 Giải thích thêm**

Với SQS, message không khớp filter bị xóa khỏi queue. Bạn không thể để nó lại cho consumer khác đọc sau.

## 3. Cú pháp filter rule

**📘 Theo docs AWS**

Với filter rule, Lambda hỗ trợ các Amazon EventBridge rule và dùng cùng cú pháp với EventBridge. Xem thêm [Amazon EventBridge event patterns](https://docs.aws.amazon.com/eventbridge/latest/userguide/eb-event-patterns.html) trong *Amazon EventBridge User Guide*.

Sau đây là tóm tắt mọi toán tử so sánh có sẵn cho Lambda event filtering.

| Toán tử so sánh | Ví dụ | Cú pháp rule |
| --- | --- | --- |
| Null | UserID là null | `"UserID": [ null ]` |
| Empty | LastName rỗng | `"LastName": [""]` |
| Equals | Name là "Alice" | `"Name": [ "Alice" ]` |
| Equals (bỏ qua hoa thường) | Name là "Alice" | `"Name": [ { "equals-ignore-case": "alice" } ]` |
| And | Location là "New York" và Day là "Monday" | `"Location": [ "New York" ], "Day": ["Monday"]` |
| Or | PaymentType là "Credit" hoặc "Debit" | `"PaymentType": [ "Credit", "Debit"]` |
| Or (nhiều field) | Location là "New York", hoặc Day là "Monday". | `"$or": [ { "Location": [ "New York" ] }, { "Day": [ "Monday" ] } ]` |
| Not | Weather là bất kỳ giá trị nào trừ "Raining" | `"Weather": [ { "anything-but": [ "Raining" ] } ]` |
| Numeric (bằng) | Price là 100 | `"Price": [ { "numeric": [ "=", 100 ] } ]` |
| Numeric (khoảng) | Price lớn hơn 10, và nhỏ hơn hoặc bằng 20 | `"Price": [ { "numeric": [ ">", 10, "<=", 20 ] } ]` |
| Exists | ProductName tồn tại | `"ProductName": [ { "exists": true } ]` |
| Does not exist | ProductName không tồn tại | `"ProductName": [ { "exists": false } ]` |
| Begins with | Region ở US | `"Region": [ {"prefix": "us-" } ]` |
| Ends with | FileName kết thúc bằng phần mở rộng .png. | `"FileName": [ { "suffix": ".png" } ]` |

> **Lưu ý**
>
> Giống EventBridge, với chuỗi, Lambda so khớp chính xác từng ký tự, không gộp hoa thường hay chuẩn hóa chuỗi theo cách nào khác. Với số, Lambda cũng dùng dạng chuỗi. Ví dụ, 300, 300.0 và 3.0e2 không được coi là bằng nhau.

Lưu ý rằng toán tử Exists chỉ hoạt động trên node lá trong JSON của event source. Nó không khớp với node trung gian. Ví dụ, với JSON sau, filter pattern `{ "person": { "address": [ { "exists": true } ] } }"` sẽ không tìm thấy kết quả khớp vì `"address"` là một node trung gian.

```JSON
{
  "person": {
    "name": "John Doe",
    "age": 30,
    "address": {
      "street": "123 Main St",
      "city": "Anytown",
      "country": "USA"
    }
  }
}
```

## 4. Gắn filter criteria vào event source mapping (console)

**📘 Theo docs AWS**

Làm theo các bước sau để tạo một event source mapping mới có filter criteria bằng Lambda console.

**Để tạo event source mapping mới có filter criteria (console)**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn tên Event Function mà bạn muốn tạo event source mapping.
3. Trong **Function overview**, chọn **Add trigger**.
4. Với **Trigger configuration**, chọn một loại trigger hỗ trợ event filtering. Để xem danh sách dịch vụ được hỗ trợ, xem danh sách ở đầu trang này.
5. Mở rộng **Additional settings**.
6. Trong **Filter criteria**, chọn **Add**, rồi định nghĩa và nhập các filter. Ví dụ, bạn có thể nhập như sau.

```
{ "Metadata" : [ 1, 2 ] }
```

   Filter này yêu cầu Lambda chỉ xử lý các record có field `Metadata` bằng 1 hoặc 2. Bạn có thể tiếp tục chọn **Add** để thêm filter cho tới số lượng tối đa cho phép.

7. Khi đã thêm xong các filter, chọn **Save**.

Khi nhập filter criteria bằng console, bạn chỉ nhập filter pattern, không cần cung cấp key `Pattern` hay escape dấu nháy. Ở bước 6 của hướng dẫn trên, `{ "Metadata" : [ 1, 2 ] }` ứng với `FilterCriteria` sau.

```
{
   "Filters": [
      {
          "Pattern": "{ \"Metadata\" : [ 1, 2 ] }"
      }
   ]
}
```

Sau khi tạo event source mapping trong console, bạn có thể xem `FilterCriteria` đã định dạng trong phần chi tiết trigger. Để xem thêm ví dụ tạo event filter bằng console, xem [Dùng filter với các dịch vụ AWS khác nhau](#8-dùng-filter-với-các-dịch-vụ-aws-khác-nhau).

## 5. Gắn filter criteria vào event source mapping (AWS CLI)

**📘 Theo docs AWS**

Giả sử bạn muốn một event source mapping có `FilterCriteria` sau:

```
{
   "Filters": [
      {
          "Pattern": "{ \"Metadata\" : [ 1, 2 ] }"
      }
   ]
}
```

Để tạo một event source mapping mới với filter criteria này bằng AWS Command Line Interface (AWS CLI), chạy lệnh sau.

```
aws lambda create-event-source-mapping \
    --function-name my-function \
    --event-source-arn arn:aws:sqs:us-east-2:123456789012:my-queue \
    --filter-criteria '{"Filters": [{"Pattern": "{ \"Metadata\" : [ 1, 2 ]}"}]}'
```

Lệnh [create-event-source-mapping](https://docs.aws.amazon.com/cli/latest/reference/lambda/create-event-source-mapping.html) này tạo một Amazon SQS event source mapping mới cho function `my-function` với `FilterCriteria` đã chỉ định.

Để thêm filter criteria này vào một event source mapping hiện có, chạy lệnh sau.

```
aws lambda update-event-source-mapping \
    --uuid "a1b2c3d4-5678-90ab-cdef-11111EXAMPLE" \
    --filter-criteria '{"Filters": [{"Pattern": "{ \"Metadata\" : [ 1, 2 ]}"}]}'
```

Lưu ý rằng để cập nhật một event source mapping, bạn cần UUID của nó. Bạn có thể lấy UUID bằng lệnh [list-event-source-mappings](https://docs.aws.amazon.com/cli/latest/reference/lambda/list-event-source-mappings.html). Lambda cũng trả về UUID trong response của lệnh CLI [create-event-source-mapping](https://docs.aws.amazon.com/cli/latest/reference/lambda/create-event-source-mapping.html).

Để gỡ filter criteria khỏi event source, bạn có thể chạy lệnh [update-event-source-mapping](https://docs.aws.amazon.com/cli/latest/reference/lambda/update-event-source-mapping.html) sau với object `FilterCriteria` rỗng.

```
aws lambda update-event-source-mapping \
    --uuid "a1b2c3d4-5678-90ab-cdef-11111EXAMPLE" \
    --filter-criteria "{}"
```

Để xem thêm ví dụ tạo event filter bằng AWS CLI, xem [Dùng filter với các dịch vụ AWS khác nhau](#8-dùng-filter-với-các-dịch-vụ-aws-khác-nhau).

## 6. Gắn filter criteria vào event source mapping (AWS SAM)

**📘 Theo docs AWS**

Giả sử bạn muốn cấu hình một event source trong AWS SAM dùng filter criteria sau:

```
{
   "Filters": [
      {
          "Pattern": "{ \"Metadata\" : [ 1, 2 ] }"
      }
   ]
}
```

Để thêm filter criteria này vào event source mapping, chèn đoạn sau vào YAML template cho event source.

```YAML
FilterCriteria: 
  Filters: 
    - Pattern: '{"Metadata": [1, 2]}'
```

Để biết thêm về cách tạo và cấu hình AWS SAM template cho event source mapping, xem mục [EventSource](https://docs.aws.amazon.com/serverless-application-model/latest/developerguide/sam-property-function-eventsource.html) trong AWS SAM Developer Guide. Để xem thêm ví dụ tạo event filter bằng AWS SAM template, xem [Dùng filter với các dịch vụ AWS khác nhau](#8-dùng-filter-với-các-dịch-vụ-aws-khác-nhau).

**💡 Giải thích thêm**

Cùng một filter, mỗi cách nhập một kiểu:

| Cách tạo | Bạn viết gì |
| --- | --- |
| Console | Chỉ pattern, không escape: `{ "Metadata" : [ 1, 2 ] }` |
| AWS CLI | Cả object `Filters` và `Pattern`, dấu nháy trong pattern phải escape |
| AWS SAM | YAML `FilterCriteria`, pattern là chuỗi trong nháy đơn, không cần escape |

## 7. Mã hóa filter criteria

**📘 Theo docs AWS**

Mặc định, Lambda không mã hóa object filter criteria. Với các use case mà bạn có thể đưa thông tin nhạy cảm vào object filter criteria, bạn có thể dùng [KMS key](https://docs.aws.amazon.com/kms/latest/developerguide/concepts.html#kms_keys) của riêng mình để mã hóa nó.

Sau khi mã hóa object filter criteria, bạn có thể xem bản plaintext của nó bằng lệnh gọi API [GetEventSourceMapping](https://docs.aws.amazon.com/lambda/latest/api/API_GetEventSourceMapping.html). Bạn phải có permission `kms:Decrypt` thì mới xem được filter criteria ở dạng plaintext.

> **Lưu ý**
>
> Nếu object filter criteria đã được mã hóa, Lambda che giá trị của field `FilterCriteria` trong response của lệnh gọi [ListEventSourceMappings](https://docs.aws.amazon.com/lambda/latest/api/API_ListEventSourceMappings.html). Thay vào đó, field này hiển thị là `null`. Để xem giá trị thật của `FilterCriteria`, dùng API [GetEventSourceMapping](https://docs.aws.amazon.com/lambda/latest/api/API_GetEventSourceMapping.html).
>
> Để xem giá trị đã giải mã của `FilterCriteria` trong console, hãy bảo đảm IAM role của bạn có permission cho [GetEventSourceMapping](https://docs.aws.amazon.com/lambda/latest/api/API_GetEventSourceMapping.html).

Bạn có thể chỉ định KMS key của riêng mình qua console, API/CLI hoặc CloudFormation.

**Để mã hóa filter criteria bằng KMS key do khách hàng sở hữu (console)**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn **Add trigger**. Nếu bạn đã có trigger, chọn tab **Configuration**, rồi chọn **Triggers**. Chọn trigger hiện có, rồi chọn **Edit**.
3. Chọn checkbox cạnh **Encrypt with customer managed KMS key**.
4. Với **Choose a customer managed KMS encryption key**, chọn một key hiện có đang được bật hoặc tạo key mới. Tùy thao tác, bạn cần một số hoặc tất cả permission sau: `kms:DescribeKey`, `kms:GenerateDataKey` và `kms:Decrypt`. Dùng KMS key policy để cấp các permission này.

Nếu bạn dùng KMS key của riêng mình, các thao tác API sau phải được cho phép trong [key policy](https://docs.aws.amazon.com/kms/latest/developerguide/key-policies.html):

- `kms:Decrypt` – Phải được cấp cho regional Lambda service principal (`lambda.AWS_region.amazonaws.com`). Permission này cho phép Lambda giải mã dữ liệu bằng KMS key này.
  - Để ngăn [cross-service confused deputy problem](https://docs.aws.amazon.com/IAM/latest/UserGuide/confused-deputy.html), key policy dùng global condition key [`aws:SourceArn`](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_condition-keys.html#condition-keys-sourcearn). Giá trị đúng của key `aws:SourceArn` là ARN của tài nguyên event source mapping, nên bạn chỉ có thể thêm điều này vào policy sau khi biết ARN đó. Lambda cũng chuyển tiếp các key `aws:lambda:FunctionArn` và `aws:lambda:EventSourceArn` cùng giá trị tương ứng trong [encryption context](https://docs.aws.amazon.com/kms/latest/developerguide/concepts.html#encrypt_context) khi gửi request giải mã tới KMS. Các giá trị này phải khớp với condition đã chỉ định trong key policy thì request giải mã mới thành công. Bạn không cần đưa EventSourceArn vào với event source Self-managed Kafka vì chúng không có EventSourceArn.
- `kms:Decrypt` – Cũng phải được cấp cho principal định dùng key để xem filter criteria dạng plaintext trong lệnh gọi API [GetEventSourceMapping](https://docs.aws.amazon.com/lambda/latest/api/API_GetEventSourceMapping.html) hoặc [DeleteEventSourceMapping](https://docs.aws.amazon.com/lambda/latest/api/API_DeleteEventSourceMapping.html).
- `kms:DescribeKey` – Cung cấp chi tiết customer managed key để principal đã chỉ định dùng được key.
- `kms:GenerateDataKey` – Cấp permission cho Lambda tạo một data key để mã hóa filter criteria, thay mặt cho principal đã chỉ định ([envelope encryption](https://docs.aws.amazon.com/kms/latest/developerguide/concepts.html#enveloping)).

Bạn có thể dùng AWS CloudTrail để theo dõi các AWS KMS request mà Lambda thực hiện thay mặt bạn. Để xem CloudTrail event mẫu, xem [Monitoring your encryption keys for Lambda](../06%20-%20Security/06-01-01-security-encryption-at-rest.md).

Chúng tôi cũng khuyến nghị dùng condition key [`kms:ViaService`](https://docs.aws.amazon.com/kms/latest/developerguide/conditions-kms.html#conditions-kms-via-service) để giới hạn việc dùng KMS key chỉ cho các request từ Lambda. Giá trị của key này là regional Lambda service principal (`lambda.AWS_region.amazonaws.com`). Sau đây là key policy mẫu cấp mọi permission liên quan:

**Ví dụ AWS KMS key policy**

```json
{
    "Version":"2012-10-17",		 	 	 
    "Id": "example-key-policy-1",
    "Statement": [
        {
            "Sid": "Allow Lambda to decrypt using the key",
            "Effect": "Allow",
            "Principal": {
                "Service": "lambda.us-east-1.amazonaws.com"
            },
            "Action": [
                "kms:Decrypt"
            ],
            "Resource": "*",
            "Condition": {
                "ArnEquals" : {
                    "aws:SourceArn": [
                        "arn:aws:lambda:us-east-1:123456789012:event-source-mapping:<esm_uuid>"
                    ]
                },
                "StringEquals": {
                    "kms:EncryptionContext:aws:lambda:FunctionArn": "arn:aws:lambda:us-east-1:123456789012:function:test-function",
                    "kms:EncryptionContext:aws:lambda:EventSourceArn": "arn:aws:sqs:us-east-1:123456789012:test-queue"
                }
            }
        },
        {
            "Sid": "Allow actions by an AWS account on the key",
            "Effect": "Allow",
            "Principal": {
                "AWS": "arn:aws:iam::123456789012:root"
            },
            "Action": "kms:*",
            "Resource": "*"
        },
        {
            "Sid": "Allow use of the key to specific roles",
            "Effect": "Allow",
            "Principal": {
                "AWS": "arn:aws:iam::123456789012:role/ExampleRole"
            },
            "Action": [
                "kms:Decrypt",
                "kms:DescribeKey",
                "kms:GenerateDataKey"
            ],
            "Resource": "*",
            "Condition": {
                "StringEquals" : {
                    "kms:ViaService": "lambda.us-east-1.amazonaws.com"
                }
            }
        }
    ]
}
```

Để dùng KMS key của riêng mình mã hóa filter criteria, bạn cũng có thể dùng lệnh AWS CLI [CreateEventSourceMapping](https://docs.aws.amazon.com/lambda/latest/api/API_CreateEventSourceMapping.html) sau. Chỉ định KMS key ARN bằng flag `--kms-key-arn`.

```
aws lambda create-event-source-mapping --function-name my-function \
    --maximum-batching-window-in-seconds 60 \
    --event-source-arn arn:aws:sqs:us-east-1:123456789012:my-queue \
    --filter-criteria "{\"filters\": [{\"pattern\": \"{\"a\": [\"1\", \"2\"]}\" }]}" \
    --kms-key-arn arn:aws:kms:us-east-1:123456789012:key/055efbb4-xmpl-4336-ba9c-538c7d31f599
```

Nếu bạn đã có event source mapping, thay vào đó hãy dùng lệnh AWS CLI [UpdateEventSourceMapping](https://docs.aws.amazon.com/lambda/latest/api/API_UpdateEventSourceMapping.html). Chỉ định KMS key ARN bằng flag `--kms-key-arn`.

```
aws lambda update-event-source-mapping --function-name my-function \
    --maximum-batching-window-in-seconds 60 \
    --event-source-arn arn:aws:sqs:us-east-1:123456789012:my-queue \
    --filter-criteria "{\"filters\": [{\"pattern\": \"{\"a\": [\"1\", \"2\"]}\" }]}" \
    --kms-key-arn arn:aws:kms:us-east-1:123456789012:key/055efbb4-xmpl-4336-ba9c-538c7d31f599
```

Thao tác này ghi đè mọi KMS key đã chỉ định trước đó. Nếu bạn chỉ định flag `--kms-key-arn` kèm một đối số rỗng, Lambda ngừng dùng KMS key của bạn để mã hóa filter criteria. Thay vào đó, Lambda quay về mặc định là dùng một key do Amazon sở hữu.

Để chỉ định KMS key của riêng mình trong CloudFormation template, dùng property `KMSKeyArn` của loại tài nguyên `AWS::Lambda::EventSourceMapping`. Ví dụ, bạn có thể chèn đoạn sau vào YAML template cho event source.

```
MyEventSourceMapping:
  Type: AWS::Lambda::EventSourceMapping
  Properties:
    ...
    FilterCriteria:
      Filters:
        - Pattern: '{"a": [1, 2]}'
    KMSKeyArn: "arn:aws:kms:us-east-1:123456789012:key/055efbb4-xmpl-4336-ba9c-538c7d31f599"
    ...
```

Để xem được filter criteria đã mã hóa ở dạng plaintext trong lệnh gọi API [GetEventSourceMapping](https://docs.aws.amazon.com/lambda/latest/api/API_GetEventSourceMapping.html) hoặc [DeleteEventSourceMapping](https://docs.aws.amazon.com/lambda/latest/api/API_DeleteEventSourceMapping.html), bạn phải có permission `kms:Decrypt`.

Từ ngày 06/08/2024, field `FilterCriteria` không còn xuất hiện trong AWS CloudTrail log của các lệnh gọi API [CreateEventSourceMapping](https://docs.aws.amazon.com/lambda/latest/api/API_CreateEventSourceMapping.html), [UpdateEventSourceMapping](https://docs.aws.amazon.com/lambda/latest/api/API_UpdateEventSourceMapping.html) và [DeleteEventSourceMapping](https://docs.aws.amazon.com/lambda/latest/api/API_DeleteEventSourceMapping.html) nếu function không dùng event filtering. Nếu function có dùng event filtering, field `FilterCriteria` xuất hiện ở dạng rỗng (`{}`). Bạn vẫn có thể xem filter criteria dạng plaintext trong response của lệnh gọi API [GetEventSourceMapping](https://docs.aws.amazon.com/lambda/latest/api/API_GetEventSourceMapping.html) nếu bạn có permission `kms:Decrypt` cho đúng KMS key.

**💡 Giải thích thêm**

Hai lệnh CLI có `--kms-key-arn` ở trên chép nguyên từ docs gốc và có lỗi:

- Giá trị `--filter-criteria` đặt trong nháy kép, nhưng dấu nháy bên trong pattern không được escape đủ, nên JSON tạo ra không hợp lệ. Viết theo kiểu nháy đơn như lệnh ở mục 5: `'{"Filters": [{"Pattern": "{ \"a\" : [ \"1\", \"2\" ] }"}]}'`.
- Lệnh update dùng `--event-source-arn`, trong khi mục 5 nói để cập nhật bạn cần UUID. Dùng `--uuid` như lệnh update ở mục 5.

### 7.1 CloudTrail log entry mẫu cho lệnh gọi Create/Update/DeleteEventSourceMapping

**📘 Theo docs AWS**

Trong AWS CloudTrail log entry mẫu sau của một lệnh gọi CreateEventSourceMapping, `FilterCriteria` xuất hiện ở dạng rỗng (`{}`) vì function có dùng event filtering. Điều này đúng cả khi object `FilterCriteria` chứa filter criteria hợp lệ mà function đang thực sự dùng. Nếu function không dùng event filtering, CloudTrail sẽ không hiển thị field `FilterCriteria` trong log entry.

```
{
    "eventVersion": "1.08",
    "userIdentity": {
        "type": "AssumedRole",
        "principalId": "AROA123456789EXAMPLE:userid1",
        "arn": "arn:aws:sts::123456789012:assumed-role/Example/example-role",
        "accountId": "123456789012",
        "accessKeyId": "ASIAIOSFODNN7EXAMPLE",
        "sessionContext": {
            "sessionIssuer": {
                "type": "Role",
                "principalId": "AROA987654321EXAMPLE",
                "arn": "arn:aws:iam::123456789012:role/User1",
                "accountId": "123456789012",
                "userName": "User1"
            },
            "webIdFederationData": {},
            "attributes": {
                "creationDate": "2024-05-09T20:35:01Z",
                "mfaAuthenticated": "false"
            }
        },
        "invokedBy": "AWS Internal"
    },
    "eventTime": "2024-05-09T21:05:41Z",
    "eventSource": "lambda.amazonaws.com",
    "eventName": "CreateEventSourceMapping20150331",
    "awsRegion": "us-east-2",
    "sourceIPAddress": "AWS Internal",
    "userAgent": "AWS Internal",
    "requestParameters": {
        "eventSourceArn": "arn:aws:sqs:us-east-2:123456789012:example-queue",
        "functionName": "example-function",
        "enabled": true,
        "batchSize": 10,
        "filterCriteria": {},
        "kMSKeyArn": "arn:aws:kms:us-east-2:123456789012:key/a1b2c3d4-5678-90ab-cdef-EXAMPLE11111",
        "scalingConfig": {},
        "maximumBatchingWindowInSeconds": 0,
        "sourceAccessConfigurations": []
    },
    "responseElements": {
        "uUID": "a1b2c3d4-5678-90ab-cdef-EXAMPLEaaaaa",
        "batchSize": 10,
        "maximumBatchingWindowInSeconds": 0,
        "eventSourceArn": "arn:aws:sqs:us-east-2:123456789012:example-queue",
        "filterCriteria": {},
        "kMSKeyArn": "arn:aws:kms:us-east-2:123456789012:key/a1b2c3d4-5678-90ab-cdef-EXAMPLE11111",
        "functionArn": "arn:aws:lambda:us-east-2:123456789012:function:example-function",
        "lastModified": "May 9, 2024, 9:05:41 PM",
        "state": "Creating",
        "stateTransitionReason": "USER_INITIATED",
        "functionResponseTypes": [],
        "eventSourceMappingArn": "arn:aws:lambda:us-east-2:123456789012:event-source-mapping:a1b2c3d4-5678-90ab-cdef-EXAMPLEbbbbb"
    },
    "requestID": "a1b2c3d4-5678-90ab-cdef-EXAMPLE33333",
    "eventID": "a1b2c3d4-5678-90ab-cdef-EXAMPLE22222",
    "readOnly": false,
    "eventType": "AwsApiCall",
    "managementEvent": true,
    "recipientAccountId": "123456789012",
    "eventCategory": "Management",
    "sessionCredentialFromConsole": "true"
}
```

## 8. Dùng filter với các dịch vụ AWS khác nhau

**📘 Theo docs AWS**

Các loại event source khác nhau dùng key khác nhau cho field dữ liệu. Để lọc theo data property, hãy bảo đảm bạn dùng đúng key trong pattern của filter. Bảng sau cho biết filtering key của từng dịch vụ AWS được hỗ trợ.

| Dịch vụ AWS | Filtering key |
| --- | --- |
| DynamoDB | `dynamodb` |
| Kinesis | `data` |
| Amazon MQ | `data` |
| Amazon MSK | `value` |
| Self-managed Apache Kafka | `value` |
| Amazon SQS | `body` |

Các mục sau đưa ra ví dụ filter pattern cho các loại event source khác nhau. Chúng cũng định nghĩa các định dạng dữ liệu đến được hỗ trợ và định dạng body của filter pattern cho từng dịch vụ được hỗ trợ.

- [Using event filtering with a DynamoDB event source](03-11-06-06-with-ddb-filtering.md)
- [Using event filtering with a Kinesis event source](03-11-11-06-with-kinesis-filtering.md)
- [Filter events from an Amazon MQ event source](03-11-13-03-with-mq-filtering.md)
- [Filtering events from Amazon MSK and self-managed Apache Kafka event sources](03-11-01-07-kafka-filtering.md)
- [Using event filtering with an Amazon SQS event source](03-11-17-05-with-sqs-filtering.md)

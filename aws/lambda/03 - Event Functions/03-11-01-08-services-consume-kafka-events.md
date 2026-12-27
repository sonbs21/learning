# Using schema registries with Kafka event sources in Lambda

> Nguồn: **AWS Lambda Developer Guide — Using schema registries with Kafka event sources in Lambda**
> <https://docs.aws.amazon.com/lambda/latest/dg/services-consume-kafka-events.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

> **Phần đã lược:** ở phần deserialize bằng Powertools, trang gốc có ví dụ cho Java, Python, TypeScript và .NET. File này chỉ giữ ví dụ **Java**.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Các lựa chọn schema registry](#1-các-lựa-chọn-schema-registry)
2. [Cách Lambda thực hiện schema validation cho Kafka message](#2-cách-lambda-thực-hiện-schema-validation-cho-kafka-message)
3. [Cấu hình Kafka schema registry](#3-cấu-hình-kafka-schema-registry)
4. [Lọc với Avro và Protobuf](#4-lọc-với-avro-và-protobuf)
5. [Định dạng payload và hành vi deserialize](#5-định-dạng-payload-và-hành-vi-deserialize)
   - [5.1. Định dạng JSON](#51-định-dạng-json)
   - [5.2. Định dạng SOURCE](#52-định-dạng-source)
6. [Làm việc với dữ liệu đã deserialize trong Lambda Event Function](#6-làm-việc-với-dữ-liệu-đã-deserialize-trong-lambda-event-function)
7. [Phương thức xác thực cho schema registry](#7-phương-thức-xác-thực-cho-schema-registry)
8. [Xử lý lỗi và khắc phục sự cố schema registry](#8-xử-lý-lỗi-và-khắc-phục-sự-cố-schema-registry)
   - [8.1. Lỗi cấu hình](#81-lỗi-cấu-hình)
   - [8.2. Lỗi truy cập và permission](#82-lỗi-truy-cập-và-permission)
   - [8.3. Lỗi kết nối](#83-lỗi-kết-nối)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Schema registry giúp bạn định nghĩa và quản lý schema của data stream. Schema định nghĩa cấu trúc và định dạng của một data record. Trong ngữ cảnh Kafka event source mapping, bạn có thể cấu hình schema registry để kiểm tra cấu trúc và định dạng của Kafka message so với các schema định nghĩa sẵn, trước khi chúng tới Lambda Event Function. Việc này thêm một lớp quản trị dữ liệu (data governance) cho ứng dụng, và bạn có thể quản lý định dạng dữ liệu hiệu quả, đảm bảo tuân thủ schema, và tối ưu chi phí qua event filtering.

Tính năng này hoạt động với mọi ngôn ngữ lập trình, nhưng hãy lưu ý các điểm quan trọng sau:

- Powertools for Lambda có hỗ trợ riêng cho Java, Python và TypeScript, giữ sự nhất quán với các mẫu phát triển Kafka có sẵn và cho phép truy cập trực tiếp business object mà không cần viết code deserialize riêng
- Tính năng này chỉ có cho event source mapping dùng provisioned mode. Schema registry không hỗ trợ event source mapping ở on-demand mode. Nếu bạn đang dùng provisioned mode và đã cấu hình schema registry, bạn không thể đổi sang on-demand mode trừ khi gỡ cấu hình schema registry trước. Để biết thêm thông tin, xem [Provisioned mode](03-08-03-00-invocation-eventsourcemapping.md)
- Bạn chỉ có thể cấu hình một schema registry cho mỗi event source mapping (ESM). Dùng schema registry với Kafka event source có thể làm tăng mức sử dụng Lambda Event Poller Unit (EPU), là một yếu tố tính giá của Provisioned mode.

## 1. Các lựa chọn schema registry

**📘 Theo docs AWS**

Lambda hỗ trợ các lựa chọn schema registry sau:

- [AWS Glue Schema Registry](https://docs.aws.amazon.com/glue/latest/dg/schema-registry.html)
- [Confluent Cloud Schema Registry](https://docs.confluent.io/platform/current/schema-registry/index.html)
- [Self-managed Confluent Schema Registry](https://docs.confluent.io/platform/current/schema-registry/index.html)

Schema registry hỗ trợ kiểm tra message ở các định dạng dữ liệu sau:

- Apache Avro
- Protocol Buffers (Protobuf)
- JSON Schema (JSON-SE)

Để dùng schema registry, trước tiên hãy đảm bảo event source mapping của bạn đang ở provisioned mode. Khi bạn dùng schema registry, Lambda thêm metadata về schema vào payload. Để biết thêm thông tin, xem [Định dạng payload và hành vi deserialize](#5-định-dạng-payload-và-hành-vi-deserialize).

## 2. Cách Lambda thực hiện schema validation cho Kafka message

**📘 Theo docs AWS**

Khi bạn cấu hình schema registry, Lambda thực hiện các bước sau cho mỗi Kafka message:

1. Lambda poll Kafka record từ cluster của bạn.
2. Lambda kiểm tra các thuộc tính message đã chọn trong record so với một schema cụ thể trong schema registry.
   - Nếu không tìm thấy schema gắn với message trong registry, Lambda gửi message tới một DLQ với reason code `SCHEMA_NOT_FOUND`.
3. Lambda deserialize message theo cấu hình schema registry để kiểm tra message. Nếu có cấu hình event filtering, Lambda thực hiện lọc theo filter criteria đã cấu hình.
   - Nếu deserialize thất bại, Lambda gửi message tới một DLQ với reason code `DESERIALIZATION_ERROR`. Nếu không cấu hình DLQ, Lambda bỏ message.
4. Nếu message được schema registry xác nhận hợp lệ và không bị filter criteria loại, Lambda gọi function của bạn với message đó.

Tính năng này nhằm kiểm tra các message đã được tạo bằng Kafka client có tích hợp schema registry. Chúng tôi khuyến nghị cấu hình các Kafka producer làm việc với schema registry để tạo message đúng định dạng.

**💡 Giải thích thêm**

Ở bước 3, nếu không có DLQ thì message deserialize lỗi bị **bỏ luôn**. Vì vậy, nếu không được mất message, hãy cấu hình nơi nhận message lỗi trước khi bật schema registry.

## 3. Cấu hình Kafka schema registry

**📘 Theo docs AWS**

Các bước console sau thêm cấu hình Kafka schema registry vào event source mapping.

**Để thêm cấu hình Kafka schema registry vào event source mapping (console)**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn **Configuration**.
3. Chọn **Triggers**.
4. Chọn Kafka event source mapping bạn muốn cấu hình schema registry, rồi chọn **Edit**.
5. Trong **Event poller configuration**, chọn **Configure schema registry**. Event source mapping phải ở provisioned mode thì mới thấy tùy chọn này.
6. Với **Schema registry URI**, nhập ARN của AWS Glue schema registry, hoặc HTTPS URL của Confluent Cloud schema registry hay Self-Managed Confluent Schema Registry.
7. Các bước cấu hình sau cho Lambda biết cách truy cập schema registry. Để biết thêm thông tin, xem [Phương thức xác thực cho schema registry](#7-phương-thức-xác-thực-cho-schema-registry).
   - Với **Access configuration type**, chọn loại authentication Lambda dùng để truy cập schema registry.
   - Với **Access configuration URI**, nhập ARN của Secrets Manager secret để xác thực với schema registry, nếu có. Đảm bảo [execution role](03-11-01-01-02-with-msk-permissions.md) của function có đúng permission.
8. Field **Encryption** chỉ áp dụng nếu schema registry được ký bởi một private Certificate Authority (CA) hoặc một certificate authority (CA) không có trong Lambda trust store. Nếu áp dụng, cung cấp secret key chứa private CA certificate mà schema registry dùng cho mã hóa TLS.
9. Với **Event record format**, chọn cách bạn muốn Lambda giao record tới function sau khi schema validation. Để biết thêm thông tin, xem [ví dụ về định dạng payload](#5-định-dạng-payload-và-hành-vi-deserialize).
   - Nếu chọn **JSON**, Lambda giao các thuộc tính bạn chọn trong Schema validation attribute bên dưới ở định dạng JSON tiêu chuẩn. Với các thuộc tính bạn không chọn, Lambda giao nguyên trạng.
   - Nếu chọn **SOURCE**, Lambda giao các thuộc tính bạn chọn trong Schema validation attribute bên dưới ở định dạng gốc của chúng.
10. Với **Schema validation attribute**, chọn các thuộc tính message bạn muốn Lambda kiểm tra và deserialize bằng schema registry. Bạn phải chọn ít nhất một trong hai: **KEY** hoặc **VALUE**. Nếu chọn JSON cho event record format, Lambda cũng deserialize các thuộc tính message đã chọn trước khi gửi tới function. Để biết thêm thông tin, xem [Định dạng payload và hành vi deserialize](#5-định-dạng-payload-và-hành-vi-deserialize).
11. Chọn **Save**.

Bạn cũng có thể dùng Lambda API để tạo hoặc cập nhật event source mapping với cấu hình schema registry. Các ví dụ sau minh họa cách cấu hình AWS Glue hoặc Confluent schema registry bằng AWS CLI, tương ứng với các API operation [UpdateEventSourceMapping](https://docs.aws.amazon.com/lambda/latest/api/API_UpdateEventSourceMapping.html) và [CreateEventSourceMapping](https://docs.aws.amazon.com/lambda/latest/api/API_CreateEventSourceMapping.html) trong *AWS Lambda API Reference*:

> **Quan trọng**
>
> Nếu bạn cập nhật bất kỳ field nào của cấu hình schema registry bằng AWS CLI hoặc API `update-event-source-mapping`, bạn phải cập nhật mọi field của cấu hình schema registry.

**Tạo event source mapping**

```
aws lambda create-event-source-mapping \
  --function-name my-schema-validator-function \
  --event-source-arn arn:aws:kafka:us-east-1:123456789012:cluster/my-cluster/a1b2c3d4-5678-90ab-cdef-11111EXAMPLE \
  --topics my-kafka-topic \
  --provisioned-poller-config MinimumPollers=1,MaximumPollers=1 \
  --amazon-managed-kafka-event-source-mapping '{
      "SchemaRegistryConfig" : {
          "SchemaRegistryURI": "https://abcd-ef123.us-west-2.aws.confluent.cloud",
          "AccessConfigs": [{
              "Type": "BASIC_AUTH", 
              "URI": "arn:aws:secretsmanager:us-east-1:123456789012:secret:secretName"
          }],
          "EventRecordFormat": "JSON",
          "SchemaValidationConfigs": [
          { 
              "Attribute": "KEY" 
          },
          { 
              "Attribute": "VALUE" 
          }]
      }
  }'
```

**Cập nhật AWS Glue Schema Registry**

```
aws lambda update-event-source-mapping \
    --uuid a1b2c3d4-5678-90ab-cdef-EXAMPLE11111 \
    --amazon-managed-kafka-event-source-mapping '{
        "SchemaRegistryConfig" : {
            "SchemaRegistryURI": "arn:aws:glue:us-east-1:123456789012:registry/registryName",
            "EventRecordFormat": "JSON",
            "SchemaValidationConfigs": [
            { 
                "Attribute": "KEY" 
            },
            { 
                "Attribute": "VALUE" 
            }]
        }
    }'
```

**Cập nhật Confluent Schema Registry có authentication**

```
aws lambda update-event-source-mapping \
    --uuid a1b2c3d4-5678-90ab-cdef-EXAMPLE11111 \
    --amazon-managed-kafka-event-source-mapping '{
        "SchemaRegistryConfig" : {
            "SchemaRegistryURI": "https://abcd-ef123.us-west-2.aws.confluent.cloud",
            "AccessConfigs": [{
                "Type": "BASIC_AUTH", 
                "URI": "arn:aws:secretsmanager:us-east-1:123456789012:secret:secretName"
            }],
            "EventRecordFormat": "JSON",
            "SchemaValidationConfigs": [
            { 
                "Attribute": "KEY" 
            },
            { 
                "Attribute": "VALUE" 
            }]
        }
    }'
```

**Cập nhật Confluent Schema Registry không có authentication**

```
aws lambda update-event-source-mapping \
    --uuid a1b2c3d4-5678-90ab-cdef-EXAMPLE11111 \
    --amazon-managed-kafka-event-source-mapping '{
        "SchemaRegistryConfig" : {
            "SchemaRegistryURI": "https://abcd-ef123.us-west-2.aws.confluent.cloud",
            "EventRecordFormat": "JSON",
            "SchemaValidationConfigs": [
            { 
                "Attribute": "KEY" 
            },
            { 
                "Attribute": "VALUE" 
            }]
        }
    }'
```

**Gỡ cấu hình schema registry**

Để gỡ cấu hình schema registry khỏi event source mapping, bạn có thể dùng lệnh CLI [UpdateEventSourceMapping](https://docs.aws.amazon.com/lambda/latest/api/API_UpdateEventSourceMapping.html) trong *AWS Lambda API Reference*.

```
aws lambda update-event-source-mapping \
    --uuid a1b2c3d4-5678-90ab-cdef-EXAMPLE11111 \
    --amazon-managed-kafka-event-source-mapping '{
        "SchemaRegistryConfig" : {}
    }'
```

**💡 Giải thích thêm**

Cả năm lệnh trên dùng option `--amazon-managed-kafka-event-source-mapping`, nhưng AWS CLI (thử với bản 2.32.21) báo đây là option không tồn tại. Tên đúng là `--amazon-managed-kafka-event-source-config`, khớp với tham số API `AmazonManagedKafkaEventSourceConfig`. Lệnh tạo đầu tiên còn thiếu `--starting-position`, vốn là tham số bắt buộc với Amazon MSK.

## 4. Lọc với Avro và Protobuf

**📘 Theo docs AWS**

Khi dùng định dạng Avro hoặc Protobuf với schema registry, bạn có thể áp dụng event filtering cho Lambda Event Function. Các filter pattern được áp dụng lên biểu diễn JSON cổ điển đã deserialize của dữ liệu, sau khi schema validation. Ví dụ, với một Avro schema định nghĩa chi tiết sản phẩm gồm cả giá, bạn có thể lọc message theo giá trị giá:

> **Lưu ý**
>
> Khi được deserialize, Avro được chuyển thành JSON tiêu chuẩn, nghĩa là không thể chuyển trực tiếp ngược lại thành Avro object. Nếu bạn cần chuyển thành Avro object, hãy dùng định dạng SOURCE.
>
> Với việc deserialize Protobuf, tên field trong JSON kết quả khớp với tên định nghĩa trong schema của bạn, thay vì được đổi sang camel case như Protobuf thường làm. Hãy nhớ điều này khi tạo filtering pattern.

```
aws lambda create-event-source-mapping \
    --function-name myAvroFunction \
    --topics myAvroTopic \
    --starting-position TRIM_HORIZON \
    --kafka-bootstrap-servers '["broker1:9092", "broker2:9092"]' \
    --schema-registry-config '{
        "SchemaRegistryURI": "arn:aws:glue:us-east-1:123456789012:registry/myAvroRegistry",
        "EventRecordFormat": "JSON",
        "SchemaValidationConfigs": [
            { 
                "Attribute": "VALUE" 
            }
        ]
    }' \
    --filter-criteria '{
        "Filters": [
            {
                "Pattern": "{ \"value\" : { \"field_1\" : [\"value1\"], \"field_2\" : [\"value2\"] } }"
            }
        ]
    }'
```

Trong ví dụ này, filter pattern phân tích object `value`, khớp các message có `field_1` là `"value1"` và `field_2` là `"value2"`. Filter criteria được đánh giá trên dữ liệu đã deserialize, sau khi Lambda chuyển message từ định dạng Avro sang JSON.

Để biết thông tin chi tiết hơn về event filtering, xem [Lambda event filtering](03-08-04-invocation-eventfiltering.md).

**💡 Giải thích thêm**

Lệnh mẫu này cũng dùng hai option không tồn tại trong AWS CLI (thử với bản 2.32.21): `--kafka-bootstrap-servers` và `--schema-registry-config`. Với self-managed Kafka, danh sách broker nằm trong `--self-managed-event-source`, còn `SchemaRegistryConfig` nằm bên trong `--self-managed-kafka-event-source-config`. Lệnh cũng chưa bật provisioned mode, trong khi phần mở đầu nói schema registry bắt buộc có mode này.

## 5. Định dạng payload và hành vi deserialize

**📘 Theo docs AWS**

Khi dùng schema registry, Lambda giao payload cuối cùng tới function ở định dạng tương tự [event payload thông thường](03-11-01-01-00-with-msk.md), kèm một số field bổ sung. Các field bổ sung phụ thuộc vào tham số `SchemaValidationConfigs`. Với mỗi thuộc tính bạn chọn để kiểm tra (key hoặc value), Lambda thêm schema metadata tương ứng vào payload.

> **Lưu ý**
>
> Bạn phải cập nhật [aws-lambda-java-events](https://github.com/aws/aws-lambda-java-libs/tree/main/aws-lambda-java-events) lên phiên bản 3.16.0 trở lên để dùng các field schema metadata.

Ví dụ, nếu bạn kiểm tra field `value`, Lambda thêm một field tên `valueSchemaMetadata` vào payload. Tương tự, với field `key`, Lambda thêm một field tên `keySchemaMetadata`. Metadata này chứa thông tin về định dạng dữ liệu và schema ID dùng để kiểm tra:

```
"valueSchemaMetadata": {
    "dataFormat": "AVRO",
    "schemaId": "a1b2c3d4-5678-90ab-cdef-EXAMPLE11111"
}
```

Tham số `EventRecordFormat` có thể đặt là `JSON` hoặc `SOURCE`, quyết định cách Lambda xử lý dữ liệu đã qua schema validation trước khi giao tới function. Mỗi lựa chọn có khả năng xử lý khác nhau:

- `JSON` - Lambda deserialize các thuộc tính đã kiểm tra thành định dạng JSON tiêu chuẩn, để dữ liệu sẵn sàng dùng trực tiếp trong các ngôn ngữ hỗ trợ JSON sẵn. Định dạng này lý tưởng khi bạn không cần giữ định dạng nhị phân gốc hoặc làm việc với các class được sinh ra.
- `SOURCE` - Lambda giữ định dạng nhị phân gốc của dữ liệu dưới dạng chuỗi mã hóa Base64, cho phép chuyển trực tiếp thành Avro hoặc Protobuf object. Định dạng này là thiết yếu khi làm việc với các ngôn ngữ strongly-typed hoặc khi bạn cần giữ đầy đủ khả năng của Avro hoặc Protobuf schema.

Dựa trên đặc điểm của các định dạng và đặc thù từng ngôn ngữ, chúng tôi khuyến nghị các định dạng sau:

**Định dạng khuyến nghị theo ngôn ngữ lập trình**

| Ngôn ngữ | Avro | Protobuf | JSON |
| --- | --- | --- | --- |
| Java | SOURCE | SOURCE | SOURCE |
| Python | JSON | JSON | JSON |
| NodeJS | JSON | JSON | JSON |
| .NET | SOURCE | SOURCE | SOURCE |
| Khác | JSON | JSON | JSON |

Các phần sau mô tả chi tiết các định dạng này và đưa ra payload ví dụ cho từng định dạng.

### 5.1. Định dạng JSON

**📘 Theo docs AWS**

Nếu bạn chọn `JSON` làm `EventRecordFormat`, Lambda kiểm tra và deserialize các thuộc tính message bạn đã chọn trong field `SchemaValidationConfigs` (thuộc tính `key` và/hoặc `value`). Lambda giao các thuộc tính đã chọn này tới function dưới dạng chuỗi mã hóa base64 của biểu diễn JSON tiêu chuẩn của chúng.

> **Lưu ý**
>
> Khi được deserialize, Avro được chuyển thành JSON tiêu chuẩn, nghĩa là không thể chuyển trực tiếp ngược lại thành Avro object. Nếu bạn cần chuyển thành Avro object, hãy dùng định dạng SOURCE.
>
> Với việc deserialize Protobuf, tên field trong JSON kết quả khớp với tên định nghĩa trong schema của bạn, thay vì được đổi sang camel case như Protobuf thường làm. Hãy nhớ điều này khi tạo filtering pattern.

Sau đây là một payload ví dụ, giả sử bạn chọn `JSON` làm `EventRecordFormat`, và cả hai thuộc tính `key` và `value` trong `SchemaValidationConfigs`:

```
{
   "eventSource":"aws:kafka",
   "eventSourceArn":"arn:aws:kafka:us-east-1:123456789012:cluster/vpc-2priv-2pub/a1b2c3d4-5678-90ab-cdef-EXAMPLE11111-1",
   "bootstrapServers":"b-2.demo-cluster-1.a1bcde.c1.kafka.us-east-1.amazonaws.com:9092,b-1.demo-cluster-1.a1bcde.c1.kafka.us-east-1.amazonaws.com:9092",
   "records":{
      "mytopic-0":[
         {
            "topic":"mytopic",
            "partition":0,
            "offset":15,
            "timestamp":1545084650987,
            "timestampType":"CREATE_TIME",
            "key":"abcDEFghiJKLmnoPQRstuVWXyz1234==", //Base64 encoded string of JSON
            "keySchemaMetadata": {
                "dataFormat": "AVRO",
                "schemaId": "a1b2c3d4-5678-90ab-cdef-EXAMPLE11111"
            },
            "value":"abcDEFghiJKLmnoPQRstuVWXyz1234", //Base64 encoded string of JSON
            "valueSchemaMetadata": {
                "dataFormat": "AVRO",
                "schemaId": "a1b2c3d4-5678-90ab-cdef-EXAMPLE11111"
            },
            "headers":[
               {
                  "headerKey":[
                     104,
                     101,
                     97,
                     100,
                     101,
                     114,
                     86,
                     97,
                     108,
                     117,
                     101
                  ]
               }
            ]
         }
      ]
   }
}
```

Trong ví dụ này:

- Cả `key` và `value` là chuỗi mã hóa base64 của biểu diễn JSON sau khi deserialize.
- Lambda kèm schema metadata cho cả hai thuộc tính trong `keySchemaMetadata` và `valueSchemaMetadata`.
- Function của bạn có thể decode chuỗi `key` và `value` để truy cập dữ liệu JSON đã deserialize.

Định dạng JSON được khuyến nghị cho các ngôn ngữ không strongly typed, như Python hoặc Node.js. Các ngôn ngữ này hỗ trợ sẵn việc chuyển JSON thành object.

### 5.2. Định dạng SOURCE

**📘 Theo docs AWS**

Nếu bạn chọn `SOURCE` làm `EventRecordFormat`, Lambda vẫn kiểm tra record so với schema registry, nhưng giao dữ liệu nhị phân gốc tới function mà không deserialize. Dữ liệu nhị phân này được giao dưới dạng chuỗi mã hóa Base64 của dữ liệu byte gốc, đã bỏ metadata do producer gắn thêm. Nhờ đó, bạn có thể chuyển trực tiếp dữ liệu nhị phân thô thành Avro và Protobuf object trong function code. Chúng tôi khuyến nghị dùng Powertools for AWS Lambda, thư viện này deserialize dữ liệu nhị phân thô và cho bạn trực tiếp Avro và Protobuf object.

Ví dụ, nếu bạn cấu hình Lambda kiểm tra cả thuộc tính `key` và `value` nhưng dùng định dạng `SOURCE`, function nhận một payload như sau:

```
{
    "eventSource": "aws:kafka",
    "eventSourceArn": "arn:aws:kafka:us-east-1:123456789012:cluster/vpc-2priv-2pub/a1b2c3d4-5678-90ab-cdef-EXAMPLE11111-1",
    "bootstrapServers": "b-2.demo-cluster-1.a1bcde.c1.kafka.us-east-1.amazonaws.com:9092,b-1.demo-cluster-1.a1bcde.c1.kafka.us-east-1.amazonaws.com:9092",
    "records": {
        "mytopic-0": [
            {
                "topic": "mytopic",
                "partition": 0,
                "offset": 15,
                "timestamp": 1545084650987,
                "timestampType": "CREATE_TIME",
                "key": "abcDEFghiJKLmnoPQRstuVWXyz1234==", // Base64 encoded string of Original byte data, producer-appended metadata removed
                "keySchemaMetadata": {
                    "dataFormat": "AVRO",
                    "schemaId": "a1b2c3d4-5678-90ab-cdef-EXAMPLE11111"
                },
                "value": "abcDEFghiJKLmnoPQRstuVWXyz1234==", // Base64 encoded string of Original byte data, producer-appended metadata removed
                "valueSchemaMetadata": {
                    "dataFormat": "AVRO",
                    "schemaId": "a1b2c3d4-5678-90ab-cdef-EXAMPLE11111"
                },
                "headers": [
                    {
                        "headerKey": [
                            104,
                            101,
                            97,
                            100,
                            101,
                            114,
                            86,
                            97,
                            108,
                            117,
                            101
                        ]
                    }
                ]
            }
        ]
    }
}
```

Trong ví dụ này:

- Cả `key` và `value` chứa dữ liệu nhị phân gốc dưới dạng chuỗi mã hóa Base64.
- Function của bạn cần tự deserialize bằng các thư viện phù hợp.

Nên chọn `SOURCE` cho `EventRecordFormat` nếu bạn dùng các object do Avro hoặc Protobuf sinh ra, đặc biệt với Java function. Lý do là Java strongly typed, và cần các deserializer riêng cho định dạng Avro và Protobuf. Trong function code, bạn có thể dùng thư viện Avro hoặc Protobuf bạn thích để deserialize dữ liệu.

**💡 Giải thích thêm**

| | `JSON` | `SOURCE` |
| --- | --- | --- |
| Lambda có kiểm tra schema không | Có | Có |
| Base64 decode ra | Chuỗi JSON | Byte Avro/Protobuf gốc |
| Ai deserialize | Lambda | Function của bạn, hoặc Powertools |
| Với Java | | Được khuyến nghị |

## 6. Làm việc với dữ liệu đã deserialize trong Lambda Event Function

**📘 Theo docs AWS**

Powertools for AWS Lambda giúp bạn deserialize Kafka record trong function code theo định dạng bạn dùng. Tiện ích này đơn giản hóa việc làm việc với Kafka record bằng cách lo phần chuyển đổi dữ liệu và cung cấp các object dùng được ngay.

Để dùng Powertools for AWS Lambda trong function, bạn cần thêm nó dưới dạng layer hoặc đưa vào làm dependency khi build Lambda Event Function. Để xem hướng dẫn thiết lập và thông tin thêm, xem tài liệu Powertools for AWS Lambda cho ngôn ngữ của bạn:

- [Powertools for AWS Lambda (Java)](https://docs.aws.amazon.com/powertools/java/latest/utilities/kafka/)
- [Powertools for AWS Lambda (Python)](https://docs.aws.amazon.com/powertools/python/latest/utilities/kafka/)
- [Powertools for AWS Lambda (TypeScript)](https://docs.aws.amazon.com/powertools/typescript/latest/features/kafka/)
- [Powertools for AWS Lambda (.NET)](https://docs.aws.amazon.com/powertools/dotnet/utilities/kafka/)

> **Lưu ý**
>
> Khi làm việc với tích hợp schema registry, bạn có thể chọn định dạng `SOURCE` hoặc `JSON`. Mỗi lựa chọn hỗ trợ các định dạng serialization khác nhau như sau:

| Định dạng | Hỗ trợ |
| --- | --- |
| SOURCE | Avro và Protobuf (dùng tích hợp Lambda Schema Registry) |
| JSON | Dữ liệu JSON |

Khi dùng định dạng `SOURCE` hoặc `JSON`, bạn có thể dùng Powertools for AWS để giúp deserialize dữ liệu trong function code. Sau đây là các ví dụ về cách xử lý các định dạng dữ liệu khác nhau:

**AVRO** – ví dụ Java:

```
package org.demo.kafka;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.demo.kafka.avro.AvroProduct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;

import software.amazon.lambda.powertools.kafka.Deserialization;
import software.amazon.lambda.powertools.kafka.DeserializationType;
import software.amazon.lambda.powertools.logging.Logging;

public class AvroDeserializationFunction implements RequestHandler<ConsumerRecords<String, AvroProduct>, String> {

    private static final Logger LOGGER = LoggerFactory.getLogger(AvroDeserializationFunction.class);

    @Override
    @Logging
    @Deserialization(type = DeserializationType.KAFKA_AVRO)
    public String handleRequest(ConsumerRecords<String, AvroProduct> records, Context context) {
        for (ConsumerRecord<String, AvroProduct> consumerRecord : records) {
            LOGGER.info("ConsumerRecord: {}", consumerRecord);

            AvroProduct product = consumerRecord.value();
            LOGGER.info("AvroProduct: {}", product);

            String key = consumerRecord.key();
            LOGGER.info("Key: {}", key);
        }

        return "OK";
    }

}
```

**PROTOBUF** – ví dụ Java:

```
package org.demo.kafka;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.demo.kafka.protobuf.ProtobufProduct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;

import software.amazon.lambda.powertools.kafka.Deserialization;
import software.amazon.lambda.powertools.kafka.DeserializationType;
import software.amazon.lambda.powertools.logging.Logging;

public class ProtobufDeserializationFunction
        implements RequestHandler<ConsumerRecords<String, ProtobufProduct>, String> {

    private static final Logger LOGGER = LoggerFactory.getLogger(ProtobufDeserializationFunction.class);

    @Override
    @Logging
    @Deserialization(type = DeserializationType.KAFKA_PROTOBUF)
    public String handleRequest(ConsumerRecords<String, ProtobufProduct> records, Context context) {
        for (ConsumerRecord<String, ProtobufProduct> consumerRecord : records) {
            LOGGER.info("ConsumerRecord: {}", consumerRecord);

            ProtobufProduct product = consumerRecord.value();
            LOGGER.info("ProtobufProduct: {}", product);

            String key = consumerRecord.key();
            LOGGER.info("Key: {}", key);
        }

        return "OK";
    }

}
```

**JSON** – ví dụ Java:

```
package org.demo.kafka;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;

import software.amazon.lambda.powertools.kafka.Deserialization;
import software.amazon.lambda.powertools.kafka.DeserializationType;
import software.amazon.lambda.powertools.logging.Logging;

public class JsonDeserializationFunction implements RequestHandler<ConsumerRecords<String, Product>, String> {

    private static final Logger LOGGER = LoggerFactory.getLogger(JsonDeserializationFunction.class);

    @Override
    @Logging
    @Deserialization(type = DeserializationType.KAFKA_JSON)
    public String handleRequest(ConsumerRecords<String, Product> consumerRecords, Context context) {
        for (ConsumerRecord<String, Product> consumerRecord : consumerRecords) {
            LOGGER.info("ConsumerRecord: {}", consumerRecord);

            Product product = consumerRecord.value();
            LOGGER.info("Product: {}", product);

            String key = consumerRecord.key();
            LOGGER.info("Key: {}", key);
        }

        return "OK";
    }
}
```

**💡 Giải thích thêm**

Ba ví dụ có cùng khuôn, chỉ khác kiểu dữ liệu và annotation:

| Dữ liệu | `DeserializationType` | Kiểu của value |
| --- | --- | --- |
| Avro | `KAFKA_AVRO` | `AvroProduct` |
| Protobuf | `KAFKA_PROTOBUF` | `ProtobufProduct` |
| JSON | `KAFKA_JSON` | `Product` |

Handler nhận thẳng `ConsumerRecords<String, …>`, nên trong code không còn bước decode Base64.

## 7. Phương thức xác thực cho schema registry

**📘 Theo docs AWS**

Để dùng schema registry, Lambda cần truy cập nó một cách an toàn. Nếu bạn làm việc với AWS Glue schema registry, Lambda dựa vào IAM authentication. Nghĩa là [execution role](03-23-01-00-lambda-intro-execution-role.md) của function phải có các permission sau để truy cập AWS Glue registry:

- [GetRegistry](https://docs.aws.amazon.com/glue/latest/webapi/API_GetRegistry.html) trong *AWS Glue Web API Reference*
- [GetSchemaVersion](https://docs.aws.amazon.com/glue/latest/webapi/API_GetSchemaVersion.html) trong *AWS Glue Web API Reference*

Ví dụ IAM policy cần có:

```json
{
    "Version":"2012-10-17",		 	 	 
    "Statement": [
        {
            "Effect": "Allow",
            "Action": [
                "glue:GetRegistry",
                "glue:GetSchemaVersion"
            ],
            "Resource": [
                "*"
            ]
        }
    ]
}
```

> **Lưu ý**
>
> Với AWS Glue schema registry, nếu bạn cung cấp `AccessConfigs` cho một AWS Glue registry, Lambda trả về validation exception.

Nếu bạn làm việc với Confluent schema registry, bạn có thể chọn một trong bốn phương thức xác thực được hỗ trợ cho tham số `Type` của object [KafkaSchemaRegistryAccessConfig](https://docs.aws.amazon.com/lambda/latest/api/API_KafkaSchemaRegistryAccessConfig):

- **BASIC\_AUTH** — Lambda dùng username và password, hoặc API Key và API Secret, để xác thực khi truy cập registry. Nếu chọn cách này, cung cấp Secrets Manager ARN chứa credential trong field URI.
- **CLIENT\_CERTIFICATE\_TLS\_AUTH** — Lambda dùng mutual TLS authentication với client certificate. Để dùng cách này, Lambda cần truy cập cả certificate và private key. Cung cấp Secrets Manager ARN chứa các credential này trong field URI.
- **OAUTHBEARER\_AUTH** — Lambda yêu cầu một access token từ OAuth 2.0 identity provider của bạn và gửi nó tới registry dưới dạng bearer token. Lambda làm mới token trước khi nó hết hạn. Nếu chọn cách này, cung cấp Secrets Manager ARN chứa OAuth secret trong field URI. Secret này dùng cùng các field với secret cho broker authentication, và hỗ trợ cùng hai grant type. Để biết nội dung của secret, xem [Configuring the OAuth secret](03-11-01-02-03-01-kafka-cluster-auth.md).
- **NO\_AUTH** — Public CA certificate phải được ký bởi một certificate authority (CA) có trong Lambda trust store. Với private CA/self-signed certificate, bạn cấu hình server root CA certificate. Để dùng cách này, bỏ qua tham số `AccessConfigs`.

Ngoài ra, nếu Lambda cần truy cập một private CA certificate để xác minh TLS certificate của schema registry, chọn `SERVER_ROOT_CA_CERT` làm `Type` và cung cấp Secrets Manager ARN của certificate trong field URI.

> **Lưu ý**
>
> Để cấu hình tùy chọn `SERVER_ROOT_CA_CERT` trong console, cung cấp secret ARN chứa certificate trong field **Encryption**.

Cấu hình authentication cho schema registry tách biệt với mọi authentication bạn đã cấu hình cho Kafka cluster. Bạn phải cấu hình cả hai riêng, kể cả khi chúng dùng phương thức xác thực giống nhau.

## 8. Xử lý lỗi và khắc phục sự cố schema registry

**📘 Theo docs AWS**

Khi dùng schema registry với Amazon MSK event source, bạn có thể gặp nhiều lỗi khác nhau. Phần này hướng dẫn các vấn đề thường gặp và cách giải quyết.

### 8.1. Lỗi cấu hình

**📘 Theo docs AWS**

Các lỗi này xảy ra khi thiết lập cấu hình schema registry.

**Bắt buộc provisioned mode**

- **Thông báo lỗi:** `SchemaRegistryConfig is only available for Provisioned Mode. To configure Schema Registry, please enable Provisioned Mode by specifying MinimumPollers in ProvisionedPollerConfig.`
- **Cách giải quyết:** Bật provisioned mode cho event source mapping bằng cách cấu hình tham số `MinimumPollers` trong `ProvisionedPollerConfig`.

**Schema registry URL không hợp lệ**

- **Thông báo lỗi:** `Malformed SchemaRegistryURI provided. Please provide a valid URI or ARN. For example, https://schema-registry.example.com:8081 or arn:aws:glue:us-east-1:123456789012:registry/ExampleRegistry.`
- **Cách giải quyết:** Cung cấp một HTTPS URL hợp lệ cho Confluent Schema Registry hoặc một ARN hợp lệ cho AWS Glue Schema Registry.

**Event record format không hợp lệ hoặc bị thiếu**

- **Thông báo lỗi:** `EventRecordFormat is a required field for SchemaRegistryConfig. Please provide one of supported format types: SOURCE, JSON.`
- **Cách giải quyết:** Chỉ định SOURCE hoặc JSON làm EventRecordFormat trong cấu hình schema registry.

**Trùng validation attribute**

- **Thông báo lỗi:** `Duplicate KEY/VALUE Attribute in SchemaValidationConfigs. SchemaValidationConfigs must contain at most one KEY/VALUE Attribute.`
- **Cách giải quyết:** Bỏ các thuộc tính KEY hoặc VALUE bị trùng khỏi SchemaValidationConfigs. Mỗi loại thuộc tính chỉ được xuất hiện một lần.

**Thiếu cấu hình validation**

- **Thông báo lỗi:** `SchemaValidationConfigs is a required field for SchemaRegistryConfig.`
- **Cách giải quyết:** Thêm SchemaValidationConfigs vào cấu hình, chỉ định ít nhất một validation attribute (KEY hoặc VALUE).

### 8.2. Lỗi truy cập và permission

**📘 Theo docs AWS**

Các lỗi này xảy ra khi Lambda không truy cập được schema registry do vấn đề permission hoặc authentication.

**AWS Glue Schema Registry từ chối truy cập**

- **Thông báo lỗi:** `Cannot access Glue Schema with provided role. Please ensure the provided role can perform the GetRegistry and GetSchemaVersion Actions on your schema.`
- **Cách giải quyết:** Thêm các permission cần thiết (`glue:GetRegistry` và `glue:GetSchemaVersion`) vào execution role của function.

**Confluent Schema Registry từ chối truy cập**

- **Thông báo lỗi:** `Cannot access Confluent Schema with the provided access configuration.`
- **Cách giải quyết:** Xác minh rằng authentication credential (lưu trong Secrets Manager) là đúng và có các permission cần thiết để truy cập schema registry.

**AWS Glue Schema Registry ở account khác**

- **Thông báo lỗi:** `Cross-account Glue Schema Registry ARN not supported.`
- **Cách giải quyết:** Dùng một AWS Glue Schema Registry nằm trong cùng AWS account với Lambda Event Function.

**AWS Glue Schema Registry ở Region khác**

- **Thông báo lỗi:** `Cross-region Glue Schema Registry ARN not supported.`
- **Cách giải quyết:** Dùng một AWS Glue Schema Registry nằm trong cùng Region với Lambda Event Function.

**Vấn đề truy cập secret**

- **Thông báo lỗi:** `Lambda received InvalidRequestException from Secrets Manager.`
- **Cách giải quyết:** Xác minh rằng execution role của function có permission truy cập secret, và secret không được mã hóa bằng AWS KMS key mặc định nếu truy cập từ account khác.

### 8.3. Lỗi kết nối

**📘 Theo docs AWS**

Các lỗi này xảy ra khi Lambda không thiết lập được kết nối tới schema registry.

**Vấn đề kết nối VPC**

- **Thông báo lỗi:** `Cannot connect to your Schema Registry. Your Kafka cluster's VPC must be able to connect to the schema registry. You can provide access by configuring AWS PrivateLink or a NAT Gateway or VPC Peering between Kafka Cluster VPC and the schema registry VPC.`
- **Cách giải quyết:** Cấu hình mạng VPC để cho phép kết nối tới schema registry bằng AWS PrivateLink, NAT Gateway hoặc VPC peering.

**TLS handshake thất bại**

- **Thông báo lỗi:** `Unable to establish TLS handshake with the schema registry. Please provide correct CA-certificate or client certificate using Secrets Manager to access your schema registry.`
- **Cách giải quyết:** Xác minh rằng CA certificate và client certificate (với mTLS) là đúng và được cấu hình đúng trong Secrets Manager.

**Throttling**

- **Thông báo lỗi:** `Receiving throttling errors when accessing the schema registry. Please increase API TPS limits for your schema registry.`
- **Cách giải quyết:** Tăng giới hạn tốc độ API của schema registry hoặc giảm tốc độ request từ ứng dụng của bạn.

**Lỗi self-managed schema registry**

- **Thông báo lỗi:** `Lambda received an internal server an unexpected error from the provided self-managed schema registry.`
- **Cách giải quyết:** Kiểm tra tình trạng và cấu hình của self-managed schema registry server.

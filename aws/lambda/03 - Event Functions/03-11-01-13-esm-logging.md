# Kafka event source mapping logging

> Nguồn: **AWS Lambda Developer Guide — Kafka event source mapping logging**
> <https://docs.aws.amazon.com/lambda/latest/dg/esm-logging.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Cách ghi log hoạt động](#1-cách-ghi-log-hoạt-động)
2. [Cấu hình ghi log](#2-cấu-hình-ghi-log)
   - [2.1. Cấu hình ghi log (console)](#21-cấu-hình-ghi-log-console)
   - [2.2. Cấu hình ghi log (AWS CLI)](#22-cấu-hình-ghi-log-aws-cli)
3. [Định dạng record của system log cho Kafka event source mapping](#3-định-dạng-record-của-system-log-cho-kafka-event-source-mapping)
   - [3.1. Log record WARN](#31-log-record-warn)
   - [3.2. Log record INFO](#32-log-record-info)
   - [3.3. Log record DEBUG](#33-log-record-debug)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể cấu hình việc ghi log ở cấp hệ thống cho Kafka event source mapping để bật và lọc các system log mà Lambda event poller gửi tới CloudWatch.

Tính năng này chỉ có cho Kafka event source mapping, và với [Provisioned mode](03-11-01-03-kafka-scaling-modes.md).

Với event source mapping có logging config, giờ bạn cũng có thể xem system log từ các log query dựng sẵn trong tab **Monitor** ở trang Console **Lambda** > **Additional resources** > **event source mappings**.

## 1. Cách ghi log hoạt động

**📘 Theo docs AWS**

Khi bạn đặt logging config với log level trong event source mapping, Lambda event poller gửi ra các log tương ứng (event source mapping system log).

Event source mapping dùng lại cùng [log destination](03-10-02-00-monitoring-logs.md) với Lambda Event Function. Đảm bảo execution role của Lambda Event Function có các permission ghi log cần thiết.

Event source mapping có log stream riêng, với tên log stream gồm ngày và UUID của event source mapping, như `2020/01/01/12345678-1234-1234-1234-12345678901`.

Với event source mapping system log, bạn có thể chọn giữa các log level sau.

| Log level | Cách dùng |
| --- | --- |
| DEBUG (chi tiết nhất) | Thông tin chi tiết về tiến độ xử lý event source |
| INFO | Message về hoạt động bình thường của event source mapping |
| WARN (ít chi tiết nhất) | Message về các cảnh báo và lỗi tiềm ẩn có thể dẫn tới hành vi không mong muốn |

Khi bạn chọn một log level, Lambda event poller gửi log ở level đó và thấp hơn. Ví dụ, nếu bạn đặt log level của event source mapping system log là INFO, event poller không gửi log ở level DEBUG.

**💡 Giải thích thêm**

"Thấp hơn" ở đây nghĩa là **ít chi tiết hơn**:

| Bạn chọn | Nhận được |
| --- | --- |
| DEBUG | DEBUG, INFO, WARN |
| INFO | INFO, WARN |
| WARN | WARN |

## 2. Cấu hình ghi log

**📘 Theo docs AWS**

Bạn có thể đặt cấu hình ghi log khi tạo hoặc cập nhật một Kafka event source mapping.

### 2.1. Cấu hình ghi log (console)

**📘 Theo docs AWS**

**Để cấu hình ghi log (console)**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn tên function của bạn.
3. Làm một trong hai cách sau:
   - Để thêm Kafka trigger mới, trong **Function overview**, chọn **Add trigger**.
   - Để sửa một Kafka trigger đã có, chọn trigger rồi chọn **Edit**.
4. Trong **Event poller configuration**, với **Provisioned mode**, bật checkbox **Configure**. Khi đó cài đặt **Log level** sẽ hiện ra.
5. Mở danh sách thả xuống **Log level** và chọn một level cho event source mapping.
6. Chọn **Add** hoặc **Save** ở cuối trang để tạo hoặc cập nhật event source mapping.

### 2.2. Cấu hình ghi log (AWS CLI)

**📘 Theo docs AWS**

**Tạo event source mapping có ghi log**

Ví dụ sau tạo một Amazon MSK event source mapping với logging config:

```
aws lambda create-event-source-mapping \
  --function-name my-kafka-function \
  --topics AWSKafkaTopic \
  --event-source-arn arn:aws:kafka:us-east-1:123456789012:cluster/my-cluster/abc123 \
  --starting-position LATEST \
  --provisioned-poller-config MinimumPollers=1,MaximumPollers=3 \
  --logging-config '{"SystemLogLevel":"DEBUG"}'
```

Với self-managed Kafka, dùng cùng cú pháp:

```
aws lambda create-event-source-mapping \
  --function-name my-kafka-function \
  --topics AWSKafkaTopic \
  --self-managed-event-source '{"Endpoints":{"KAFKA_BOOTSTRAP_SERVERS":["abc.xyz.com:9092"]}}' \
  --starting-position LATEST \
  --provisioned-poller-config MinimumPollers=1,MaximumPollers=3 \
  --logging-config '{"SystemLogLevel":"DEBUG"}'
```

**Cập nhật logging config**

Dùng lệnh `update-event-source-mapping` để thêm hoặc sửa logging config:

```
aws lambda update-event-source-mapping \
  --uuid 12345678-1234-1234-1234-123456789012 \
  --logging-config '{"SystemLogLevel":"WARN"}'
```

**💡 Giải thích thêm**

AWS CLI bản 2.32.21 chưa nhận option `--logging-config` ở `create-event-source-mapping`. Nếu gặp lỗi `Unknown options: --logging-config`, hãy thử cập nhật AWS CLI trước.

## 3. Định dạng record của system log cho Kafka event source mapping

**📘 Theo docs AWS**

Khi Lambda event poller gửi log, mỗi log entry chứa metadata chung của event source mapping và nội dung riêng của event.

### 3.1. Log record WARN

**📘 Theo docs AWS**

Record WARN chứa các lỗi hoặc cảnh báo từ event poller, và được phát khi sự kiện xảy ra. Ví dụ:

```json
{
    "eventType": "ESM_PROCESSING_EVENT",
    "timestamp": 1546347650000,
    "resourceArn": "arn:aws:lambda:us-east-1:123456789012:event-source-mapping:12345678-1234-1234-1234-123456789012",
    "eventSourceArn": "arn:aws:kafka:us-east-1:123456789012:cluster/tests-cluster/87654321-4321-4321-4321-876543221-s1",
    "eventProcessorId": "12345678-1234-1234-1234-123456789012/0",
    "logLevel": "WARN",
    "error": {
        "errorMessage": "Timeout expired while fetching topic metadata",
        "errorCode": "org.apache.kafka.common.errors.TimeoutException"
    }
}
```

### 3.2. Log record INFO

**📘 Theo docs AWS**

Record INFO chứa cấu hình Kafka consumer client trong mỗi event poller, và được phát khi một consumer được tạo hoặc thay đổi. Ví dụ:

```json
{
    "eventType": "POLLER_STATUS_EVENT",
    "timestamp": 1546347660000,
    "resourceArn": "arn:aws:lambda:us-east-1:123456789012:event-source-mapping:12345678-1234-1234-1234-123456789012",
    "eventSourceArn": "arn:aws:kafka:us-east-1:123456789012:cluster/tests-cluster/87654321-4321-4321-4321-876543221-s1",
    "eventProcessorId": "12345678-1234-1234-1234-123456789012/0",
    "logLevel": "INFO",
    "kafkaEventSourceConnection": {
        "brokerEndpoints": "boot-abcd1234.c2.kafka-serverless.us-east-1.amazonaws.com:9098",
        "consumerId": "12345678-1234-1234-1234-123456789012-0",
        "topics": [
            "test"
        ],
        "consumerGroupId": "12345678-1234-1234-1234-123456789012",
        "securityProtocol": "SASL_SSL",
        "saslMechanism": "AWS_MSK_IAM",
        "totalPartitionCount": 2,
        "assignedPartitionCount": 2,
        "partitionsAssignmentGeneration": 5,
        "assignedPartitions": [
            "test-0",
            "test-1"
        ],
        "networkConfig": {
            "ipAddresses": [
                "10.100.141.1"
            ],
            "subnetCidrBlock": "10.100.128.0/20",
            "securityGroups": [
                "sg-abcdefabcdefabcdef"
            ]
        }
    }
}
```

### 3.3. Log record DEBUG

**📘 Theo docs AWS**

Log DEBUG chứa thông tin liên quan tới Kafka offset trong quá trình xử lý của event source mapping, và thông tin offset được phát mỗi phút. Ví dụ:

```json
{
    "eventType": "KAFKA_STATUS_EVENT",
    "timestamp": 1546347670000,
    "resourceArn": "arn:aws:lambda:us-east-1:123456789012:event-source-mapping:12345678-1234-1234-1234-123456789012",
    "eventSourceArn": "arn:aws:kafka:us-east-1:123456789012:cluster/tests-cluster/87654321-4321-4321-4321-876543221-s1",
    "eventProcessorId": "12345678-1234-1234-1234-123456789012/0",
    "logLevel": "DEBUG",
    "kafkaPartitionOffsets": {
        "partition": "test-1",
        "endOffset": 5004,
        "consumedOffset": 5003,
        "processedOffset": 5003,
        "committedOffset": 5004
    }
}
```

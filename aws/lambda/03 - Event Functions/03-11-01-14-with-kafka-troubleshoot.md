# Troubleshooting Kafka event source mapping errors

> Nguồn: **AWS Lambda Developer Guide — Troubleshooting Kafka event source mapping errors**
> <https://docs.aws.amazon.com/lambda/latest/dg/with-kafka-troubleshoot.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Lỗi authentication và authorization](#1-lỗi-authentication-và-authorization)
   - [1.1. Cluster failed to authorize Lambda](#11-cluster-failed-to-authorize-lambda)
   - [1.2. SASL authentication failed](#12-sasl-authentication-failed)
   - [1.3. Server failed to authenticate Lambda](#13-server-failed-to-authenticate-lambda)
   - [1.4. Lambda failed to authenticate server](#14-lambda-failed-to-authenticate-server)
   - [1.5. Provided certificate or private key is invalid](#15-provided-certificate-or-private-key-is-invalid)
2. [Lỗi mạng và kết nối](#2-lỗi-mạng-và-kết-nối)
   - [2.1. Connection timeout do cấu hình security group](#21-connection-timeout-do-cấu-hình-security-group)
   - [2.2. Không phân giải được Kafka broker endpoint](#22-không-phân-giải-được-kafka-broker-endpoint)
3. [Lỗi event source mapping](#3-lỗi-event-source-mapping)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Các chủ đề sau đưa ra lời khuyên khắc phục các lỗi và vấn đề bạn có thể gặp khi dùng Amazon MSK hoặc self-managed Apache Kafka với Lambda.

Để được trợ giúp thêm, truy cập [AWS Knowledge Center](https://repost.aws/knowledge-center#AWS_Lambda).

## 1. Lỗi authentication và authorization

**📘 Theo docs AWS**

Nếu thiếu bất kỳ permission nào cần để đọc dữ liệu từ Kafka cluster, Lambda hiển thị một trong các thông báo lỗi sau trong event source mapping, ở mục **LastProcessingResult**.

### 1.1. Cluster failed to authorize Lambda

**📘 Theo docs AWS**

Với SASL/SCRAM hoặc mTLS, lỗi này cho biết user được cung cấp không có đủ các permission sau trong Kafka access control list (ACL):

- DescribeConfigs Cluster
- Describe Group
- Read Group
- Describe Topic
- Read Topic

Khi bạn tạo Kafka ACL với các permission `kafka-cluster` cần thiết, chỉ định topic và group làm resource. Tên topic phải khớp với topic trong event source mapping. Tên group phải khớp với UUID của event source mapping.

Sau khi bạn thêm các permission cần thiết vào execution role, có thể mất vài phút để thay đổi có hiệu lực.

Sau đây là một ESM system-level log ví dụ sau khi bật [Logging Config](03-11-01-13-esm-logging.md) cho vấn đề này:

```JSON
{
    "eventType": "ESM_PROCESSING_EVENT",
    "timestamp": 1734567890123,
    "resourceArn": "arn:aws:lambda:us-east-1:123456789012:event-source-mapping:a1b2c3d4-5678-90ab-cdef-EXAMPLE11111",
    "eventSourceArn": "arn:aws:kafka:us-east-1:123456789012:cluster/my-kafka-cluster/12345678-abcd-1234-efgh-EXAMPLE11111-1",
    "eventProcessorId": "a1b2c3d4-5678-90ab-cdef-EXAMPLE11111/0",
    "logLevel": "WARN",
    "error": {
        "errorMessage": "Not authorized to access topics: [my-topic]",
        "errorCode": "org.apache.kafka.common.errors.TopicAuthorizationException"
    }
}
```

### 1.2. SASL authentication failed

**📘 Theo docs AWS**

Với SASL/SCRAM hoặc SASL/PLAIN, lỗi này cho biết credential đăng nhập được cung cấp không hợp lệ.

Với IAM access control, execution role thiếu permission `kafka-cluster:Connect` cho cluster. Thêm permission này vào role và chỉ định Amazon Resource Name (ARN) của cluster làm resource.

Bạn có thể thấy lỗi này xảy ra không liên tục. Cluster từ chối kết nối sau khi số TCP connection vượt quá service quota. Lambda giãn thời gian (back off) và retry cho tới khi kết nối thành công. Sau khi Lambda kết nối tới cluster và poll record, last processing result đổi thành `OK`.

Sau đây là một ESM system-level log ví dụ sau khi bật [Logging Config](03-11-01-13-esm-logging.md) cho vấn đề này khi dùng IAM authentication:

```JSON
{
    "eventType": "ESM_PROCESSING_EVENT",
    "timestamp": 1734567890456,
    "resourceArn": "arn:aws:lambda:us-east-1:123456789012:event-source-mapping:a1b2c3d4-5678-90ab-cdef-EXAMPLE22222",
    "eventSourceArn": "arn:aws:kafka:us-east-1:123456789012:cluster/my-kafka-cluster/12345678-abcd-1234-efgh-EXAMPLE22222-1",
    "eventProcessorId": "a1b2c3d4-5678-90ab-cdef-EXAMPLE22222/0",
    "logLevel": "WARN",
    "error": {
        "errorMessage": "[a1b2c3d4-5678-90ab-cdef-EXAMPLE22222]: Access denied",
        "errorCode": "org.apache.kafka.common.errors.SaslAuthenticationException"
    }
}
```

### 1.3. Server failed to authenticate Lambda

**📘 Theo docs AWS**

Lỗi này cho biết Kafka broker không xác thực được Lambda. Nó có thể xảy ra vì bất kỳ lý do nào sau đây:

- Bạn không cung cấp client certificate cho mTLS authentication.
- Bạn có cung cấp client certificate, nhưng các Kafka broker không được cấu hình để dùng mTLS authentication.
- Client certificate không được các Kafka broker tin cậy.

### 1.4. Lambda failed to authenticate server

**📘 Theo docs AWS**

Lỗi này cho biết Lambda không xác thực được Kafka broker. Nó có thể xảy ra vì bất kỳ lý do nào sau đây:

- Với self-managed Apache Kafka: Các Kafka broker dùng self-signed certificate hoặc private CA, nhưng không cung cấp server root CA certificate.
- Với self-managed Apache Kafka: Server root CA certificate không khớp với root CA đã ký certificate của broker.
- Hostname validation thất bại vì certificate của broker không chứa DNS name hoặc địa chỉ IP của broker làm subject alternative name.

### 1.5. Provided certificate or private key is invalid

**📘 Theo docs AWS**

Lỗi này cho biết Kafka consumer không dùng được certificate hoặc private key được cung cấp. Đảm bảo certificate và key dùng định dạng PEM, và private key được mã hóa bằng một thuật toán PBES1.

Sau đây là một ESM system-level log ví dụ sau khi bật [Logging Config](03-11-01-13-esm-logging.md) cho vấn đề này:

```JSON
{
    "eventType": "ESM_PROCESSING_EVENT",
    "timestamp": 1734567891234,
    "resourceArn": "arn:aws:lambda:us-east-1:123456789012:event-source-mapping:a1b2c3d4-5678-90ab-cdef-EXAMPLE44444",
    "eventSourceArn": "arn:aws:kafka:us-east-1:123456789012:cluster/my-kafka-cluster/12345678-abcd-1234-efgh-EXAMPLE44444-1",
    "eventProcessorId": "a1b2c3d4-5678-90ab-cdef-EXAMPLE44444/0",
    "logLevel": "WARN",
    "error": {
        "errorMessage": "Invalid PEM keystore configs",
        "errorCode": "org.apache.kafka.common.errors.InvalidConfigurationException"
    }
}
```

**💡 Giải thích thêm**

Hai tên lỗi 1.3 và 1.4 dễ nhầm; "server" ở đây là Kafka broker:

| Lỗi | Ai không tin ai | Kiểm tra |
| --- | --- | --- |
| Server failed to authenticate Lambda | Broker không tin Lambda | Client certificate |
| Lambda failed to authenticate server | Lambda không tin broker | Server root CA certificate, hostname trong certificate của broker |

## 2. Lỗi mạng và kết nối

**📘 Theo docs AWS**

Vấn đề cấu hình mạng có thể khiến Lambda không kết nối được tới Kafka cluster. Các chủ đề sau mô tả các lỗi liên quan tới mạng thường gặp.

### 2.1. Connection timeout do cấu hình security group

**📘 Theo docs AWS**

Nếu security group gắn với Kafka cluster không cho phép inbound traffic từ chính nó, Lambda không kết nối được tới cluster. Đảm bảo inbound rule của security group cho phép traffic từ chính security group đó trên các port của Kafka broker.

Sau đây là một ESM system-level log ví dụ sau khi bật [Logging Config](03-11-01-13-esm-logging.md) cho vấn đề này:

```JSON
{
    "eventType": "ESM_PROCESSING_EVENT",
    "timestamp": 1734567892345,
    "resourceArn": "arn:aws:lambda:us-east-1:123456789012:event-source-mapping:a1b2c3d4-5678-90ab-cdef-EXAMPLE55555",
    "eventSourceArn": "arn:aws:kafka:us-east-1:123456789012:cluster/my-kafka-cluster/12345678-abcd-1234-efgh-EXAMPLE55555-1",
    "eventProcessorId": "a1b2c3d4-5678-90ab-cdef-EXAMPLE55555/0",
    "logLevel": "WARN",
    "error": {
        "errorMessage": "Timeout expired while fetching topic metadata",
        "errorCode": "org.apache.kafka.common.errors.TimeoutException"
    }
}
```

Bạn cũng có thể xem log INFO của Kafka consumer để xác minh cấu hình kết nối và mạng. Field `brokerEndpoints` cho thấy địa chỉ các Kafka broker, `securityProtocol` và `saslMechanism` (nếu có) cho thấy phương thức xác thực, và field `networkConfig` cho thấy các địa chỉ IP, subnet CIDR block và security group mà event source mapping dùng. Xác minh rằng các security group được liệt kê cho phép inbound traffic cần thiết:

```JSON
{
    "eventType": "POLLER_STATUS_EVENT",
    "timestamp": 1734567892456,
    "resourceArn": "arn:aws:lambda:us-east-1:123456789012:event-source-mapping:a1b2c3d4-5678-90ab-cdef-11111EXAMPLE",
    "eventSourceArn": "arn:aws:kafka:us-east-1:123456789012:cluster/my-kafka-cluster/a1b2c3d4-5678-90ab-cdef-11111EXAMPLE-1",
    "eventProcessorId": "a1b2c3d4-5678-90ab-cdef-11111EXAMPLE/0",
    "logLevel": "INFO",
    "kafkaEventSourceConnection": {
        "brokerEndpoints": "boot-abcd1234.c2.kafka-serverless.us-east-1.amazonaws.com:9098",
        "consumerId": "a1b2c3d4-5678-90ab-cdef-11111EXAMPLE-0",
        "topics": [
            "my-topic"
        ],
        "consumerGroupId": "a1b2c3d4-5678-90ab-cdef-11111EXAMPLE",
        "securityProtocol": "SASL_SSL",
        "saslMechanism": "AWS_MSK_IAM",
        "totalPartitionCount": 2,
        "assignedPartitionCount": 2,
        "partitionsAssignmentGeneration": 1,
        "assignedPartitions": [
            "my-topic-0",
            "my-topic-1"
        ],
        "networkConfig": {
            "ipAddresses": [
                "10.0.0.37"
            ],
            "subnetCidrBlock": "10.0.0.32/28",
            "securityGroups": [
                "sg-0123456789abcdef0"
            ]
        }
    }
}
```

### 2.2. Không phân giải được Kafka broker endpoint

**📘 Theo docs AWS**

Lỗi này cho biết Kafka cluster không tồn tại hoặc đã bị xóa. Xác minh rằng cluster được chỉ định trong event source mapping có tồn tại và đang ở trạng thái active.

Sau đây là một ESM system-level log ví dụ sau khi bật [Logging Config](03-11-01-13-esm-logging.md) cho vấn đề này:

```JSON
{
    "eventType": "ESM_PROCESSING_EVENT",
    "timestamp": 1734567893456,
    "resourceArn": "arn:aws:lambda:us-east-1:123456789012:event-source-mapping:a1b2c3d4-5678-90ab-cdef-EXAMPLE66666",
    "eventSourceArn": "arn:aws:kafka:us-east-1:123456789012:cluster/my-kafka-cluster/12345678-abcd-1234-efgh-EXAMPLE66666-1",
    "eventProcessorId": "a1b2c3d4-5678-90ab-cdef-EXAMPLE66666/0",
    "logLevel": "WARN",
    "error": {
        "errorMessage": "No resolvable bootstrap urls given in bootstrap.servers",
        "errorCode": "org.apache.kafka.common.config.ConfigException"
    }
}
```

## 3. Lỗi event source mapping

**📘 Theo docs AWS**

Khi bạn thêm Apache Kafka cluster làm [event source](03-08-03-00-invocation-eventsourcemapping.md) cho Lambda Event Function, nếu function gặp lỗi, Kafka consumer của bạn ngừng xử lý record. Consumer của một topic partition là những bên subscribe, đọc và xử lý record của bạn. Các Kafka consumer khác của bạn có thể tiếp tục xử lý record, miễn là chúng không gặp cùng lỗi đó.

Để xác định nguyên nhân consumer bị dừng, kiểm tra field `StateTransitionReason` trong response của `EventSourceMapping`. Danh sách sau mô tả các lỗi event source bạn có thể nhận:

**`ESM_CONFIG_NOT_VALID`**  
Cấu hình event source mapping không hợp lệ.

**`EVENT_SOURCE_AUTHN_ERROR`**  
Lambda không xác thực được event source.

**`EVENT_SOURCE_AUTHZ_ERROR`**  
Lambda không có các permission cần thiết để truy cập event source.

**`FUNCTION_CONFIG_NOT_VALID`**  
Cấu hình function không hợp lệ.

> **Lưu ý**
>
> Nếu các Lambda event record vượt quá giới hạn kích thước cho phép là 6 MB, chúng có thể không được xử lý.

**💡 Giải thích thêm**

Bảng tra nhanh theo `errorCode` trong log WARN của trang này:

| `errorCode` (phần cuối) | Xem mục |
| --- | --- |
| `TopicAuthorizationException` | 1.1 |
| `SaslAuthenticationException` | 1.2 |
| `InvalidConfigurationException` | 1.5 |
| `TimeoutException` | 2.1 |
| `ConfigException` | 2.2 |

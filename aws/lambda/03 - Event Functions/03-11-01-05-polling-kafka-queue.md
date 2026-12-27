# Polling Kafka topics in Queue mode

> Nguồn: **AWS Lambda Developer Guide — Polling Kafka topics in Queue mode**
> <https://docs.aws.amazon.com/lambda/latest/dg/polling-kafka-queue.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Yêu cầu tối thiểu](#1-yêu-cầu-tối-thiểu)
2. [So sánh Stream và Queue](#2-so-sánh-stream-và-queue)
3. [Tạo queue mapping](#3-tạo-queue-mapping)
   - [3.1. AWS CLI](#31-aws-cli)
   - [3.2. AWS CloudFormation](#32-aws-cloudformation)
4. [Tham số cấu hình](#4-tham-số-cấu-hình)
5. [Các tính năng event source mapping được hỗ trợ](#5-các-tính-năng-event-source-mapping-được-hỗ-trợ)
6. [Scaling mode](#6-scaling-mode)
   - [6.1. On-demand mode (mặc định)](#61-on-demand-mode-mặc-định)
   - [6.2. Provisioned mode](#62-provisioned-mode)
   - [6.3. Chọn scaling mode](#63-chọn-scaling-mode)
7. [Cách ly khi chia sẻ EPU](#7-cách-ly-khi-chia-sẻ-epu)
8. [Event ví dụ](#8-event-ví-dụ)
9. [Giới hạn](#9-giới-hạn)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Queue mode là một consumption mode dùng share group, có từ Apache Kafka 4.0 (Kafka Queue Poller yêu cầu phiên bản 4.2 trở lên). Với Queue mode, bạn có thể xử lý message của Kafka topic theo cách không cần thứ tự, throughput cao, bằng share group. Khác với consumer group truyền thống của Kafka, vốn gán partition độc quyền cho consumer, share group cho phép nhiều consumer đọc đồng thời từ cùng các partition. Cách này tương tự cách Amazon SQS xử lý message từ một queue.

Khi tạo event source mapping cho một self-managed Apache Kafka cluster, bạn có thể chọn giữa hai consumption mode:

- **Stream** (mặc định). Dùng Kafka consumer group với thứ tự trong từng partition. Lambda gán mỗi partition cho một consumer.
- **Queue**. Dùng share group, có từ Apache Kafka 4.0, để xử lý không cần thứ tự với throughput cao (Kafka Queue Poller yêu cầu phiên bản 4.2 trở lên). Với share group, nhiều consumer có thể đọc đồng thời từ cùng các partition, tương tự cách Amazon SQS xử lý message từ một queue.

Nếu bạn không chỉ định consumption mode, event source mapping dùng Stream. Trang này nói về Queue consumption mode. Để biết thông tin chung về cách dùng Lambda với self-managed Apache Kafka, xem [Using Lambda with self-managed Apache Kafka](03-11-01-02-00-with-kafka.md).

Ở Queue mode, Lambda dùng Kafka Share Consumer để poll message từ topic. Mỗi event poller xử lý message trên mọi partition mà không giữ thứ tự ở cấp partition. Điều này làm tăng concurrency cho mỗi poller.

## 1. Yêu cầu tối thiểu

**📘 Theo docs AWS**

Để dùng Queue consumption mode, Kafka cluster của bạn phải đáp ứng các yêu cầu sau:

- Apache Kafka phiên bản 4.2 trở lên có bật share group. Kafka bật `share.version` theo mặc định, và bạn có thể quản lý nó qua `kafka-features.sh`.
- Chỉ hỗ trợ self-managed Apache Kafka (SMK) cluster. Amazon Managed Streaming for Apache Kafka (Amazon MSK) hiện không hỗ trợ Queue mode. AWS sẽ thêm hỗ trợ MSK khi MSK cung cấp Kafka 4.2 trở lên có bật share group.

## 2. So sánh Stream và Queue

**📘 Theo docs AWS**

| Đặc điểm | Stream (mặc định) | Queue |
| --- | --- | --- |
| Thứ tự | Đảm bảo thứ tự trong từng partition | Không đảm bảo thứ tự |
| Mô hình consumer | Consumer group (gán partition độc quyền) | Share group (truy cập partition đồng thời) |
| Throughput mỗi event poller | Tối đa 5 MB/s | Tối đa 5 MB/s |
| Invocation đồng thời mỗi event poller | Tối đa 5 | Tối đa 10 |
| Scaling mode | On-demand và provisioned | On-demand và provisioned |
| Chia sẻ EPU | Có thể chia sẻ EPU với các Kafka Streams event source mapping khác | Cách ly. Queue event source mapping chỉ chia sẻ với các Queue event source mapping khác |
| Trường hợp dùng | Xử lý event có thứ tự | Workload throughput cao, không cần thứ tự |

## 3. Tạo queue mapping

**📘 Theo docs AWS**

Để tạo event source mapping ở Queue mode, đặt field `ConsumptionMode` của `SelfManagedKafkaEventSourceConfig` thành `Queue`. Trong các ví dụ sau, thay `my-function`, các broker endpoint và `my-queue-topic` bằng giá trị của bạn.

### 3.1. AWS CLI

**📘 Theo docs AWS**

Lệnh AWS CLI sau tạo một event source mapping ở Queue mode. Thay *my-function* bằng tên function của bạn, các broker endpoint bằng broker của bạn, và *my-queue-topic* bằng topic của bạn.

```
PROMPT> aws lambda create-event-source-mapping \
  --function-name my-function \
  --self-managed-event-source '{"Endpoints":{"KAFKA_BOOTSTRAP_SERVERS":["broker1.us-west-2.example.com:9092","broker2.us-west-2.example.com:9092"]}}' \
  --topics my-queue-topic \
  --batch-size 100 \
  --self-managed-kafka-event-source-config '{"ConsumptionMode": "Queue"}' \
  --provisioned-poller-config '{"MinimumPollers": 1, "MaximumPollers": 10}'
```

**💡 Giải thích thêm**

`PROMPT>` ở đầu lệnh là dấu nhắc của shell, không phải một phần của lệnh. Bỏ nó đi khi chép. Các lệnh khác trên trang này cũng vậy.

### 3.2. AWS CloudFormation

**📘 Theo docs AWS**

AWS CloudFormation template sau tạo một event source mapping ở Queue mode. Thay các broker endpoint và *my-queue-topic* bằng giá trị của bạn.

```
MyKafkaQueueESM:
  Type: AWS::Lambda::EventSourceMapping
  Properties:
    FunctionName: !Ref MyFunction
    SelfManagedEventSource:
      Endpoints:
        KafkaBootstrapServers:
          - broker1.us-west-2.example.com:9092
          - broker2.us-west-2.example.com:9092
    Topics:
      - my-queue-topic
    BatchSize: 100
    SelfManagedKafkaEventSourceConfig:
      ConsumptionMode: Queue
    ProvisionedPollerConfig:
      MinimumPollers: 1
      MaximumPollers: 10
```

## 4. Tham số cấu hình

**📘 Theo docs AWS**

Bảng sau liệt kê các tham số áp dụng cho event source mapping ở Queue mode.

| Tham số | Mô tả | Khoảng giá trị / Mặc định |
| --- | --- | --- |
| BatchSize | Số record tối đa mỗi batch gửi tới function | 1–10.000. Mặc định: 100 |
| Enabled | Event source mapping có đang hoạt động hay không | true hoặc false. Mặc định: true |
| FilterCriteria | Các event filtering pattern để chỉ xử lý record khớp | Tối đa 5 filter pattern |
| MaximumRetryAttempts | Số lần retry tối đa cho record thất bại | -1–10.000. Mặc định: 0 (ở Queue mode, Kafka broker thực hiện retry khi không cấu hình on-failure destination) |
| BisectBatchOnFunctionError | Tách đôi batch khi function lỗi | true hoặc false. Mặc định: false |
| ProvisionedPollerConfig.MinimumPollers | Số event poller tối thiểu (provisioned mode) | 1–200. Mặc định: 1 |
| ProvisionedPollerConfig.MaximumPollers | Số event poller tối đa (provisioned mode) | 1–2.000. Mặc định: 200 |
| ProvisionedPollerConfig.PollerGroupName | Tên group để chia sẻ EPU (provisioned mode, chỉ với Queue event source mapping) | String. Tối đa 100 event source mapping mỗi group |
| SelfManagedKafkaEventSourceConfig.ConsumptionMode | Consumption mode của event source | Phải là Queue để dùng Queue mode |
| SchemaRegistryConfig | Schema registry để kiểm tra event | Xem [Using schema registries with Kafka event sources in Lambda](03-11-01-08-services-consume-kafka-events.md) |

> **Quan trọng**
>
> Tham số `MaximumBatchingWindowInSeconds` **không được hỗ trợ** cho event source mapping ở Queue mode. Kafka Share Consumer dùng cơ chế xác nhận tường minh (explicit acknowledgement). Mọi record trong một batch phải được xác nhận tường minh trước khi consumer lấy được record mới. Điều này không tương thích với batching window dựa trên thời gian. Nếu bạn chỉ định `MaximumBatchingWindowInSeconds` khi tạo event source mapping ở Queue mode, API trả về lỗi validation.

## 5. Các tính năng event source mapping được hỗ trợ

**📘 Theo docs AWS**

Bảng sau liệt kê các tính năng Lambda event source mapping có thể dùng với Queue mode.

| Tính năng | Hỗ trợ | Ghi chú |
| --- | --- | --- |
| Provisioned mode | Có | Cấu hình MinimumPollers và MaximumPollers |
| On-demand mode | Có | Scaling mode mặc định. Lambda tự động scale poller tới tối đa 5 MB/s hoặc 50 invocation đồng thời, tùy giới hạn nào chạm trước. Không cần cấu hình thêm. |
| Event filtering | Có | Tối đa 5 filter pattern mỗi event source mapping |
| Schema registry | Có | Avro và Protobuf với Glue Schema Registry hoặc Confluent Schema Registry. Lọc theo schema registry chỉ có ở provisioned mode. |
| Xử lý độ trễ thấp | Có | Có ở provisioned mode |
| Cấu hình retry | Có | MaximumRetryAttempts, BisectBatchOnFunctionError |
| On-failure destination (Kafka topic) | Có | Gửi record thất bại tới một Kafka topic |
| On-failure destination (SNS/SQS) | Có | Gửi record thất bại tới SNS hoặc SQS |
| Ghi log event source mapping | Có | CloudWatch Logs để chẩn đoán event source mapping |
| Gom nhóm event source mapping (PollerGroupName) | Có | Event source mapping ở Queue mode chỉ chia sẻ EPU được với các event source mapping Queue mode khác (provisioned mode) |
| Batching window | Không | Không hỗ trợ do hành vi blocking-mode của Share Consumer |
| Starting position | Không | StartingPosition và StartingPositionTimestamp không được hỗ trợ. Queue mode luôn đọc từ vị trí đã commit của share group. |

## 6. Scaling mode

**📘 Theo docs AWS**

Event source mapping ở Queue mode hỗ trợ cả on-demand (mặc định) và provisioned scaling mode.

### 6.1. On-demand mode (mặc định)

**📘 Theo docs AWS**

Ở on-demand mode, Lambda tự động quản lý event poller cho event source mapping Queue mode của bạn.

On-demand mode scale tới tối đa 5 event poller mỗi event source mapping. Nó chạm trần ở 5 MB/s throughput tổng hoặc 50 invocation đồng thời (5 poller nhân 10), tùy giới hạn nào chạm trước. Để scale vượt các giới hạn này, dùng provisioned mode. On-demand mode không cần cấu hình thêm ngoài các tham số event source mapping tiêu chuẩn.

Bảng sau liệt kê các giới hạn của on-demand mode.

| Giới hạn | Giá trị |
| --- | --- |
| Throughput mỗi event poller | Tối đa 1 MB/s |
| Invocation đồng thời mỗi event poller | Tối đa 10 |
| Số event poller tối đa | 5 |
| Throughput tổng tối đa | Tối đa 5 MB/s (5 poller nhân 1 MB/s) |
| Concurrency tổng tối đa | Tối đa 50 invocation đồng thời (5 poller nhân 10) |

**Ví dụ – Event source mapping Queue mode ở on-demand mode (AWS CLI)**

Lệnh AWS CLI sau tạo một event source mapping Queue mode ở on-demand mode. Thay *my-function*, các broker endpoint, *my-queue-topic*, các subnet ID và security group ID bằng giá trị của bạn.

```
PROMPT> aws lambda create-event-source-mapping \
  --function-name my-function \
  --self-managed-event-source '{"Endpoints":{"KAFKA_BOOTSTRAP_SERVERS":["broker1.us-west-2.example.com:9092","broker2.us-west-2.example.com:9092"]}}' \
  --topics my-queue-topic \
  --batch-size 100 \
  --self-managed-kafka-event-source-config '{"ConsumptionMode": "Queue"}' \
  --source-access-configurations '[{"Type":"VPC_SUBNET","URI":"subnet-0123456789abcdef0"},{"Type":"VPC_SUBNET","URI":"subnet-0123456789abcdef1"},{"Type":"VPC_SECURITY_GROUP","URI":"sg-0123456789abcdef0"}]'
```

### 6.2. Provisioned mode

**📘 Theo docs AWS**

Với các workload có yêu cầu hiệu năng nghiêm ngặt hoặc traffic tăng đột biến, dùng provisioned mode. Provisioned mode cho bạn quyền kiểm soát trực tiếp số event poller tối thiểu và tối đa dành riêng cho event source mapping Queue mode.

Mỗi event poller Queue mode ở provisioned mode hỗ trợ tối đa 5 MB/s throughput và tối đa 10 Lambda invocation đồng thời.

Bảng sau liệt kê các giới hạn của provisioned mode.

| Giới hạn | Giá trị |
| --- | --- |
| Throughput mỗi event poller | Tối đa 5 MB/s |
| Invocation đồng thời mỗi event poller | Tối đa 10 |
| Số event poller tối thiểu (MinimumPollers) | 1–200. Mặc định: 1 |
| Số event poller tối đa (MaximumPollers) | 1–2.000. Mặc định: 200 |
| Số event source mapping mỗi poller group | Tối đa 100 |
| Tổng số poller tối đa mỗi poller group | 2.000 |
| Throughput mỗi EPU (tổng) | Tối đa 5 MB/s mỗi poller; tổng phụ thuộc mật độ xếp poller |

Provisioned mode được tính phí theo mức sử dụng Event Poller Unit (EPU). Để biết chi tiết giá, xem [AWS Lambda Pricing](https://aws.amazon.com/lambda/pricing/).

**Ví dụ – Event source mapping Queue mode với provisioned mode (AWS CLI)**

Lệnh AWS CLI sau tạo một event source mapping Queue mode ở provisioned mode.

```
PROMPT> aws lambda create-event-source-mapping \
  --function-name my-function \
  --self-managed-event-source '{"Endpoints":{"KAFKA_BOOTSTRAP_SERVERS":["broker1.us-west-2.example.com:9092","broker2.us-west-2.example.com:9092"]}}' \
  --topics my-queue-topic \
  --batch-size 100 \
  --self-managed-kafka-event-source-config '{"ConsumptionMode": "Queue"}' \
  --provisioned-poller-config '{"MinimumPollers": 5, "MaximumPollers": 100}' \
  --source-access-configurations '[{"Type":"VPC_SUBNET","URI":"subnet-0123456789abcdef0"},{"Type":"VPC_SUBNET","URI":"subnet-0123456789abcdef1"},{"Type":"VPC_SECURITY_GROUP","URI":"sg-0123456789abcdef0"}]'
```

Thay các placeholder sau bằng giá trị của bạn:

- *subnet-0123456789abcdef0* và *subnet-0123456789abcdef1*: các subnet ID của bạn.
- *sg-0123456789abcdef0*: security group ID của bạn.
- `MinimumPollers` và `MaximumPollers`: đặt theo nhu cầu throughput của bạn.

> **Lưu ý**
>
> Để chuyển từ provisioned mode về on-demand mode, truyền một `ProvisionedPollerConfig` rỗng:

```
PROMPT> aws lambda update-event-source-mapping \
  --uuid a1b2c3d4-5678-90ab-cdef-EXAMPLE11111 \
  --provisioned-poller-config '{}'
```

### 6.3. Chọn scaling mode

**📘 Theo docs AWS**

| Điểm cân nhắc | On-demand | Provisioned |
| --- | --- | --- |
| Thiết lập | Không cần cấu hình thêm | Cấu hình MinimumPollers và MaximumPollers |
| Chi phí | Không có phí EPU thêm | Phí EPU theo mức sử dụng mỗi giờ |
| Phù hợp nhất cho | Workload concurrency thấp | Yêu cầu độ trễ nghiêm ngặt, traffic tăng đột biến |
| Gom nhóm event source mapping (PollerGroupName) | Không hỗ trợ | Hỗ trợ. Chia sẻ EPU giữa các Queue event source mapping |
| Xử lý độ trễ thấp | Không có | Có |
| Lọc theo schema registry (Avro/Protobuf) | Không có | Có |

**💡 Giải thích thêm**

Bảng so sánh ở mục 2 ghi mỗi Queue poller đạt tối đa 5 MB/s. Con số đó chỉ đúng ở provisioned mode; ở on-demand mode mỗi poller chỉ 1 MB/s, và cả mapping gộp lại mới được 5 MB/s.

## 7. Cách ly khi chia sẻ EPU

**📘 Theo docs AWS**

Ở provisioned mode, bạn có thể gom nhiều event source mapping trong cùng VPC để chia sẻ công suất Event Poller Unit (EPU) bằng cách gán cho chúng cùng `PollerGroupName`. Việc gom nhóm cho phép các event source mapping throughput thấp xếp chung lên các EPU dùng chung thay vì mỗi cái cần công suất riêng, giảm chi phí provisioned mode. Để biết chi tiết, xem [Cost Optimization for Provisioned mode](03-11-01-03-kafka-scaling-modes.md).

**Event source mapping ở Queue mode chỉ chia sẻ EPU với các event source mapping Queue mode khác.** Một `PollerGroupName` đang được event source mapping Queue mode dùng thì không thể chia sẻ với Kafka Streams event source mapping, và ngược lại. Nếu bạn cấu hình một `PollerGroupName` đã được consumption mode kia dùng, `CreateEventSourceMapping` trả về lỗi validation. Để dùng gom nhóm event source mapping với Queue mode, hãy tạo một `PollerGroupName` dành riêng cho các Queue event source mapping.

## 8. Event ví dụ

**📘 Theo docs AWS**

Khi Lambda gọi function của bạn với event source ở Queue mode, event payload giống hệt một Kafka event tiêu chuẩn. Mỗi record gồm topic, partition, offset, timestamp, cùng key và value được mã hóa base64:

```json
{
  "eventSource": "SelfManagedKafka",
  "bootstrapServers": "broker1.example.com:9092,broker2.example.com:9092",
  "records": {
    "my-queue-topic-0": [
      {
        "topic": "my-queue-topic",
        "partition": 0,
        "offset": 15,
        "timestamp": 1545084650987,
        "timestampType": "CREATE_TIME",
        "key": "abcDEFghiJKLmnoPQRstuVWXyz1234==",
        "value": "SGVsbG8sIHRoaXMgaXMgYSB0ZXN0Lg==",
        "headers": [
          {
            "headerKey": [104, 101, 97, 100, 101, 114, 86, 97, 108, 117, 101]
          }
        ]
      }
    ],
    "my-queue-topic-3": [
      {
        "topic": "my-queue-topic",
        "partition": 3,
        "offset": 42,
        "timestamp": 1545084651000,
        "timestampType": "CREATE_TIME",
        "key": "YW5vdGhlcktleQ==",
        "value": "VGhpcyBpcyBhbm90aGVyIG1lc3NhZ2U=",
        "headers": []
      }
    ]
  }
}
```

**Bắt buộc idempotent**

Lambda event source mapping xử lý mỗi event ít nhất một lần, nên có thể xảy ra xử lý trùng record. Vì Queue mode không đảm bảo thứ tự, việc xử lý trùng hoặc sai thứ tự có thể tạo ra kết quả sai, như đếm hai lần hoặc trạng thái không nhất quán, nếu function code không idempotent. Hãy viết function code có tính idempotent.

## 9. Giới hạn

**📘 Theo docs AWS**

- **Chỉ hỗ trợ self-managed Kafka cluster.** Amazon MSK chưa được hỗ trợ khi ra mắt.
- **Yêu cầu Apache Kafka 4.2 trở lên.** Cluster phải hỗ trợ giao thức Share Consumer có bật share group.
- **Không hỗ trợ batching window.** Tham số `MaximumBatchingWindowInSeconds` không dùng được với Kafka Queue event source mapping.
- **Không hỗ trợ starting position.** `StartingPosition` và `StartingPositionTimestamp` không dùng được với event source mapping Queue mode. Share group đọc từ vị trí offset đã commit của nó.
- **Cách ly EPU.** Event source mapping Queue mode không thể chia sẻ EPU với Kafka Streams event source mapping. Dùng các giá trị `PollerGroupName` riêng.

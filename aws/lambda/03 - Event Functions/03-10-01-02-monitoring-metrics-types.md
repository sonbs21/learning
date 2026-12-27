# Types of metrics for Lambda Event Functions

> Nguồn: **AWS Lambda Developer Guide — Types of metrics for Lambda Event Functions**
> <https://docs.aws.amazon.com/lambda/latest/dg/monitoring-metrics-types.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Invocation metric](#1-invocation-metric)
2. [Deployment metric](#2-deployment-metric)
3. [Performance metric](#3-performance-metric)
4. [Concurrency metric](#4-concurrency-metric)
5. [Asynchronous invocation metric](#5-asynchronous-invocation-metric)
6. [Event source mapping metric](#6-event-source-mapping-metric)
7. [Customer-managed runtime metric](#7-customer-managed-runtime-metric)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Phần này mô tả các loại Lambda metric có trong CloudWatch console.

## 1. Invocation metric

**📘 Theo docs AWS**

Invocation metric là các chỉ báo nhị phân về kết quả của một Lambda Event Function invocation. Xem các metric này bằng statistic `Sum`. Ví dụ, nếu Event Function trả về lỗi, Lambda gửi metric `Errors` với giá trị 1. Để có số lỗi Event Function xảy ra mỗi phút, xem `Sum` của metric `Errors` với period 1 phút.

- `Invocations` – Số lần code Event Function được gọi, gồm cả invocation thành công và invocation dẫn tới function error. Invocation không được ghi nhận nếu invocation request bị throttle hoặc dẫn tới invocation error. Giá trị `Invocations` bằng số request bị tính phí.
- `Errors` – Số invocation dẫn tới function error. Function error gồm exception do code của bạn throw và exception do Lambda runtime throw. Runtime trả về lỗi cho các vấn đề như timeout và lỗi cấu hình. Để tính tỷ lệ lỗi, chia giá trị `Errors` cho giá trị `Invocations`. Lưu ý timestamp trên metric lỗi cho biết lúc Event Function được gọi, không phải lúc lỗi xảy ra.
- `DeadLetterErrors` – Với [asynchronous invocation](03-08-02-00-invocation-async.md), số lần Lambda cố gửi một event tới dead-letter queue (DLQ) nhưng thất bại. Lỗi dead-letter có thể xảy ra do tài nguyên đặt sai hoặc giới hạn kích thước.
- `DestinationDeliveryFailures` – Với asynchronous invocation và các [event source mapping](03-08-03-00-invocation-eventsourcemapping.md) được hỗ trợ, số lần Lambda cố gửi một event tới một [destination](03-08-02-03-invocation-async-retain-records.md) nhưng thất bại. Với event source mapping, Lambda hỗ trợ destination cho các nguồn stream (DynamoDB và Kinesis). Lỗi gửi có thể xảy ra do lỗi permission, tài nguyên cấu hình sai, hoặc giới hạn kích thước. Lỗi cũng có thể xảy ra nếu destination bạn cấu hình thuộc loại không được hỗ trợ, như Amazon SQS FIFO queue hoặc Amazon SNS FIFO topic.
- `Throttles` – Số invocation request bị throttle. Khi mọi function instance đang xử lý request và không còn concurrency để scale lên, Lambda từ chối các request thêm vào với lỗi `TooManyRequestsException`. Request bị throttle và các invocation error khác không được tính vào `Invocations` hay `Errors`.

  > **Lưu ý**
  >
  > Với [Lambda Managed Instances](03-15-00-lambda-managed-instances.md), Lambda cung cấp các throttle metric chi tiết, cho biết ràng buộc cụ thể nào gây throttle. Khi throttle xảy ra trên execution environment, đúng một trong các sub-metric sau được phát ra với giá trị 1, còn ba sub-metric kia được phát ra với giá trị 0. Metric `Throttles` luôn được phát ra cùng các sub-metric này.
  >
  > - `CPUThrottles` – Invocation bị throttle do cạn CPU trên execution environment.
  > - `MemoryThrottles` – Invocation bị throttle do cạn memory trên execution environment.
  > - `DiskThrottles` – Invocation bị throttle do cạn disk trên execution environment.
  > - `ConcurrencyThrottles` – Invocation bị throttle khi đạt giới hạn concurrency của execution environment.
- `OversizedRecordCount` – Với event source Amazon DocumentDB, số event Event Function nhận từ change stream có kích thước trên 6 MB. Lambda bỏ message và phát ra metric này.
- `ProvisionedConcurrencyInvocations` – Số lần code Event Function được gọi bằng [provisioned concurrency](03-09-02-provisioned-concurrency.md).
- `ProvisionedConcurrencySpilloverInvocations` – Số lần code Event Function được gọi bằng standard concurrency khi toàn bộ provisioned concurrency đang được dùng.
- `RecursiveInvocationsDropped` – Số lần Lambda dừng gọi Event Function vì phát hiện Event Function nằm trong một vòng lặp đệ quy vô hạn. Tính năng phát hiện vòng lặp đệ quy theo dõi số lần Event Function được gọi trong một chuỗi request, bằng cách theo dõi metadata do các AWS SDK được hỗ trợ thêm vào. Mặc định, nếu Event Function được gọi khoảng 16 lần trong một chuỗi request, Lambda bỏ invocation tiếp theo. Nếu bạn tắt phát hiện vòng lặp đệ quy, metric này không được phát ra. Để biết thêm về tính năng này, xem [Use Lambda recursive loop detection to prevent infinite loops](03-08-08-invocation-recursion.md).

## 2. Deployment metric

**📘 Theo docs AWS**

Deployment metric cung cấp thông tin về các sự kiện deploy Lambda Event Function và các quy trình kiểm tra liên quan.

- `SignatureValidationErrors` – Số lần deploy một code package mà kiểm tra chữ ký thất bại khi policy của code signing configuration đặt là `Warn`. Metric này được phát ra khi kiểm tra hết hạn, không khớp hoặc thu hồi thất bại nhưng việc deploy vẫn được phép do thiết lập policy `Warn`. Để biết thêm về code signing, xem [Using code signing to verify code integrity with Lambda](../06%20-%20Security/06-09-00-configuration-codesigning.md).

## 3. Performance metric

**📘 Theo docs AWS**

Performance metric cung cấp chi tiết hiệu năng của một Event Function invocation. Ví dụ, metric `Duration` cho biết thời gian tính bằng mili giây mà Event Function dành để xử lý một event. Để biết Event Function xử lý event nhanh tới đâu, xem các metric này bằng statistic `Average` hoặc `Maximum`.

- `Duration` – Thời gian code Event Function dành để xử lý một event. Billed duration của một invocation là giá trị `Duration` làm tròn lên tới mili giây gần nhất. `Duration` không gồm thời gian cold start.
- `PostRuntimeExtensionsDuration` – Tổng thời gian tích lũy mà runtime dành để chạy code của extension sau khi code Event Function đã chạy xong.
- `IteratorAge` – Với event source DynamoDB, Kinesis và Amazon DocumentDB, tuổi của record cuối cùng trong event, tính bằng mili giây. Metric này đo thời gian từ lúc stream nhận record tới lúc event source mapping gửi event tới Event Function.
- `OffsetLag` – Với event source self-managed Apache Kafka và Amazon Managed Streaming for Apache Kafka (Amazon MSK), độ chênh offset giữa record cuối cùng được ghi vào topic và record cuối cùng mà consumer group của Event Function đã xử lý. Một Kafka topic có thể có nhiều partition, nhưng metric này đo offset lag ở cấp topic.

`Duration` cũng hỗ trợ statistic percentile (`p`). Dùng percentile để loại các giá trị ngoại lệ làm lệch statistic `Average` và `Maximum`. Ví dụ, statistic `p95` cho biết thời gian chạy tối đa của 95 phần trăm invocation, không tính 5 phần trăm chậm nhất. Xem thêm [Percentiles](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/cloudwatch_concepts.html#Percentiles) trong *Amazon CloudWatch User Guide*.

## 4. Concurrency metric

**📘 Theo docs AWS**

Lambda báo cáo concurrency metric dưới dạng tổng số instance đang xử lý event trên một Event Function, version, alias hoặc AWS Region. Để xem bạn gần chạm [giới hạn concurrency](03-09-00-lambda-concurrency.md) tới đâu, xem các metric này bằng statistic `Maximum`.

- `ConcurrentExecutions` – Số Event Function instance đang xử lý event. Nếu con số này đạt [concurrent executions quota](../09%20-%20Lambda%20quotas/09-gettingstarted-limits.md) của Region, hoặc giới hạn [reserved concurrency](03-09-01-configuration-concurrency.md) của Event Function, Lambda throttle các invocation request thêm vào.
- `ProvisionedConcurrentExecutions` – Số Event Function instance đang xử lý event bằng [provisioned concurrency](03-09-02-provisioned-concurrency.md). Với mỗi lần gọi một alias hoặc version có provisioned concurrency, Lambda phát ra số đếm hiện tại. Nếu Event Function không hoạt động hoặc không nhận request, Lambda không phát ra metric này.
- `ProvisionedConcurrencyUtilization` – Với một version hoặc alias, giá trị `ProvisionedConcurrentExecutions` chia cho tổng provisioned concurrency đã cấu hình. Ví dụ, nếu bạn cấu hình provisioned concurrency là 10 cho Event Function, và `ProvisionedConcurrentExecutions` là 7, thì `ProvisionedConcurrencyUtilization` là 0,7.

  Nếu Event Function không hoạt động hoặc không nhận request, Lambda không phát ra metric này vì nó dựa trên `ProvisionedConcurrentExecutions`. Hãy nhớ điều này nếu bạn dùng `ProvisionedConcurrencyUtilization` làm cơ sở cho CloudWatch alarm.
- `UnreservedConcurrentExecutions` – Với một Region, số event mà các Event Function không có reserved concurrency đang xử lý.
- `ClaimedAccountConcurrency` – Với một Region, lượng concurrency không còn dùng được cho on-demand invocation. `ClaimedAccountConcurrency` bằng `UnreservedConcurrentExecutions` cộng lượng concurrency đã cấp phát (tức tổng reserved concurrency cộng tổng provisioned concurrency). Xem thêm [Working with the `ClaimedAccountConcurrency` metric](03-09-04-monitoring-concurrency.md).

## 5. Asynchronous invocation metric

**📘 Theo docs AWS**

Asynchronous invocation metric cung cấp chi tiết về các asynchronous invocation từ event source và từ lời gọi trực tiếp. Bạn có thể đặt ngưỡng và alarm để được báo khi có những thay đổi nhất định. Ví dụ, khi số event xếp hàng chờ xử lý tăng ngoài ý muốn (`AsyncEventsReceived`). Hoặc khi một event đã chờ xử lý quá lâu (`AsyncEventAge`).

- `AsyncEventsReceived` – Số event mà Lambda đưa vào hàng đợi thành công để xử lý. Metric này cho biết số event mà một Event Function nhận. Giám sát metric này và đặt alarm theo ngưỡng để phát hiện vấn đề. Ví dụ, để phát hiện số event gửi tới Lambda nhiều bất thường, và để chẩn đoán nhanh các vấn đề do cấu hình sai trigger hoặc function. Chênh lệch giữa `AsyncEventsReceived` và `Invocations` có thể cho biết có sai khác trong xử lý, event bị bỏ, hoặc hàng đợi có thể đang tồn đọng.
- `AsyncEventAge` – Thời gian từ lúc Lambda đưa event vào hàng đợi thành công tới lúc Event Function được gọi. Giá trị của metric này tăng khi event được retry do invocation thất bại hoặc bị throttle. Giám sát metric này và đặt alarm theo ngưỡng trên các statistic khác nhau để biết khi nào hàng đợi bị dồn. Để xử lý sự cố khi metric này tăng, xem metric `Errors` để xác định function error và metric `Throttles` để xác định vấn đề concurrency.
- `AsyncEventsDropped` – Số event bị bỏ mà không chạy thành công Event Function. Nếu bạn cấu hình dead-letter queue (DLQ) hoặc destination `OnFailure`, event được gửi tới đó trước khi bị bỏ. Event bị bỏ vì nhiều lý do. Ví dụ, event có thể vượt tuổi tối đa hoặc hết số lần retry tối đa, hoặc reserved concurrency có thể được đặt là 0. Để tìm lý do event bị bỏ, xem metric `Errors` để xác định function error và metric `Throttles` để xác định vấn đề concurrency.

## 6. Event source mapping metric

**📘 Theo docs AWS**

Event source mapping metric cho biết hành vi xử lý của event source mapping.

Hiện tại, event source mapping metric có cho các event source Amazon SQS, Kinesis, DynamoDB, Amazon MSK và self-managed Apache Kafka.

Với event source mapping có metrics config, giờ bạn cũng có thể xem mọi metric liên quan tới ESM trong tab **Monitor** từ trang Console **Lambda** > **Additional resources** > **event source mappings**.

**Để bật metric cho một event source mapping (console)**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn Event Function mà bạn muốn bật metric.
3. Chọn **Configuration**, rồi chọn **Triggers**.
4. Chọn event source mapping mà bạn muốn bật metric, rồi chọn **Edit**.
5. Trong **Event source mapping configuration**, chọn **Enable metrics** hoặc chọn từ danh sách thả xuống **Metrics**.
6. Chọn **Save**.

Ngoài ra, bạn có thể bật metric cho event source mapping bằng code qua object [EventSourceMappingMetricsConfig](https://docs.aws.amazon.com/lambda/latest/api/API_EventSourceMappingMetricsConfig.html) trong [EventSourceMappingConfiguration](https://docs.aws.amazon.com/lambda/latest/api/API_EventSourceMappingConfiguration.html). Ví dụ, lệnh CLI [UpdateEventSourceMapping](https://docs.aws.amazon.com/lambda/latest/api/API_UpdateEventSourceMapping.html) sau bật metric cho một event source mapping:

```
aws lambda update-event-source-mapping \
    --uuid a1b2c3d4-5678-90ab-cdef-EXAMPLE11111 \
    --metrics-config Metrics=EventCount
```

Có 3 nhóm metric: `EventCount`, `ErrorCount` và `KafkaMetrics`, mỗi nhóm có nhiều metric. Không phải metric nào cũng có cho mọi event source. Bảng sau tóm tắt các metric được hỗ trợ cho từng loại event source.

Bạn phải chọn tham gia (opt-in) nhóm metric để nhận các metric của nhóm đó. Ví dụ, đặt EventCount trong metrics config để có: (`PolledEventCount`, `FilteredOutEventCount`, `InvokedEventCount`, `FailedInvokeEventCount`, `DroppedEventCount`, `OnFailureDestinationDeliveredEventCount` và `DeletedEventCount`).

| Event source mapping metric | Nhóm metric | Amazon SQS | Kinesis và DynamoDB streams | Amazon MSK và self-managed Apache Kafka |
| --- | --- | --- | --- | --- |
| `PolledEventCount` | `EventCount` | Có | Có | Có |
| `FilteredOutEventCount` | `EventCount` | Có | Có | Có |
| `InvokedEventCount` | `EventCount` | Có | Có | Có |
| `FailedInvokeEventCount` | `EventCount` | Có | Có | Có |
| `DroppedEventCount` | `EventCount` | Không | Có | Có |
| `OnFailureDestinationDeliveredEventCount` | `EventCount` | Không | Có | Có |
| `DeletedEventCount` | `EventCount` | Có | Không | Không |
| `CommittedEventCount` | `EventCount` | Không | Không | Có |
| `PollingErrorCount` | `ErrorCount` | Không | Không | Có |
| `InvokeErrorCount` | `ErrorCount` | Không | Không | Có |
| `OnFailureDestinationDeliveryErrorCount` | `ErrorCount` | Không | Không | Có |
| `SchemaRegistryErrorCount` | `ErrorCount` | Không | Không | Có |
| `CommitErrorCount` | `ErrorCount` | Không | Không | Có |
| `MaxOffsetLag` | `KafkaMetrics` | Không | Không | Có |
| `SumOffsetLag` | `KafkaMetrics` | Không | Không | Có |

Ngoài ra, nếu event source mapping ở [provisioned mode](03-08-03-00-invocation-eventsourcemapping.md), Lambda cung cấp metric sau:

- `ProvisionedPollers` – Với event source mapping ở provisioned mode, số event poller đang thực sự chạy. Xem metric này bằng phép `MAX`.
- (Chỉ với event source Amazon MSK và self-managed Apache Kafka) `EventPollerUnit` – Với event source mapping ở provisioned mode, số event poller unit đang thực sự chạy. Xem metric này bằng phép `SUM`.
- (Event source Amazon MSK và self-managed Apache Kafka) `EventPollerThroughputInBytes` – Với event source mapping ở provisioned mode, tổng kích thước record mà các event poller đã poll từ event source. Nó cho bạn biết throughput poll hiện tại. Xem metric này bằng phép `SUM`.

Chi tiết hơn về từng metric:

- `PolledEventCount` – Số event Lambda đọc thành công từ event source. Nếu Lambda poll event nhưng nhận về kết quả rỗng (không có record mới), Lambda phát ra giá trị 0 cho metric này. Dùng metric này để phát hiện event source mapping có đang poll event mới đúng cách hay không.
- `FilteredOutEventCount` – Với event source mapping có [filter criteria](03-08-04-invocation-eventfiltering.md), số event bị filter criteria đó lọc bỏ. Dùng metric này để phát hiện event source mapping có đang lọc event đúng cách hay không. Với event khớp filter criteria, Lambda phát ra metric 0.
- `InvokedEventCount` – Số event đã gọi Lambda Event Function. Dùng metric này để xác minh event đang gọi Event Function đúng cách. Nếu một event dẫn tới function error hoặc throttling, `InvokedEventCount` có thể đếm nhiều lần cho cùng một event đã poll, do retry tự động.

  > **Cảnh báo**
  >
  > Lambda event source mapping xử lý mỗi event ít nhất một lần, và record có thể bị xử lý trùng. Vì vậy, event có thể được đếm nhiều lần trong các metric có đếm event.
- `FailedInvokeEventCount` – Số event mà Lambda đã cố gọi Event Function với chúng nhưng thất bại. Invocation có thể thất bại do các lý do như cấu hình network, permission sai, hoặc Lambda Event Function, version hay alias đã bị xóa. Nếu event source mapping bật [partial batch response](03-11-17-03-services-sqs-errorhandling.md), `FailedInvokeEventCount` gồm mọi event có `BatchItemFailures` không rỗng trong response.

  > **Lưu ý**
  >
  > Timestamp của metric `FailedInvokeEventCount` cho biết thời điểm kết thúc Event Function invocation. Hành vi này khác với các metric lỗi Lambda invocation khác, vốn có timestamp lúc bắt đầu Event Function invocation.
- `DroppedEventCount` – Số event Lambda bỏ do hết hạn hoặc hết số lần retry. Cụ thể, đây là số record vượt giá trị bạn cấu hình cho `MaximumRecordAgeInSeconds` hoặc `MaximumRetryAttempts`. Điều quan trọng là con số này không gồm số record hết hạn do vượt thiết lập retention của event source. Event bị bỏ cũng không gồm event bạn gửi tới một [on-failure destination](03-08-02-03-invocation-async-retain-records.md). Dùng metric này để phát hiện lượng event tồn đọng đang tăng.
- `OnFailureDestinationDeliveredEventCount` – Với event source mapping có cấu hình [on-failure destination](03-08-02-03-invocation-async-retain-records.md), số event đã gửi tới destination đó. Dùng metric này để giám sát function error liên quan tới invocation từ event source này. Nếu gửi tới destination thất bại, Lambda xử lý metric như sau:
  - Lambda không phát ra metric `OnFailureDestinationDeliveredEventCount`.
  - Với metric `DestinationDeliveryFailures`, Lambda phát ra 1.
  - Với metric `DroppedEventCount`, Lambda phát ra một số bằng số event gửi thất bại.
- `DeletedEventCount` – Số event Lambda xóa thành công sau khi xử lý. Nếu Lambda cố xóa một event nhưng thất bại, Lambda phát ra metric 0. Dùng metric này để bảo đảm các event xử lý thành công được xóa khỏi event source.
- `CommittedEventCount` – Số event Lambda commit thành công sau khi xử lý. Đây là tổng độ chênh giữa offset đã commit lần trước và lần hiện tại của từng partition trong Kafka event source mapping.
- `PollingErrorCount` – Số lỗi khi Lambda không poll được request từ event source. Lambda chỉ phát ra dữ liệu metric này khi có lỗi xảy ra.
- `InvokeErrorCount` – Số lỗi khi Lambda không gọi được Event Function. Lưu ý invocation gọi theo batch record. Con số này ở cấp batch, không phải cấp số record. Lambda chỉ phát ra dữ liệu metric này khi có lỗi xảy ra.
- `SchemaRegistryErrorCount` – Số lỗi khi Lambda không lấy được schema hoặc không deserialize được bằng schema. Lambda chỉ phát ra dữ liệu metric này khi có lỗi xảy ra.
- `CommitErrorCount` – Số lỗi khi Lambda không commit được tới Kafka cluster. Lambda chỉ phát ra dữ liệu metric này khi có lỗi xảy ra.
- `MaxOffsetLag` – Giá trị lớn nhất của offset lag (chênh lệch giữa offset mới nhất và offset đã commit) trên mọi partition trong event source mapping.
- `SumOffsetLag` – Tổng offset lag trên mọi partition trong event source mapping.

Nếu event source mapping bị tắt, bạn sẽ không nhận được event source mapping metric. Bạn cũng có thể thấy thiếu metric nếu CloudWatch hoặc Lambda đang bị giảm độ khả dụng.

**💡 Giải thích thêm**

Đi theo đường đi của một event để biết nó mất ở đâu:

| Bước | Metric |
| --- | --- |
| Đọc được từ event source | `PolledEventCount` |
| Bị filter loại | `FilteredOutEventCount` |
| Đã gọi function | `InvokedEventCount` |
| Gọi nhưng thất bại | `FailedInvokeEventCount` |
| Bị bỏ hẳn | `DroppedEventCount` |
| Chuyển sang destination | `OnFailureDestinationDeliveredEventCount` |
| Xong, xóa khỏi queue (SQS) hoặc commit (Kafka) | `DeletedEventCount`, `CommittedEventCount` |

## 7. Customer-managed runtime metric

**📘 Theo docs AWS**

Nếu bạn publish một [customer-managed runtime](03-06-00-runtimes-customer-managed.md), Lambda phát các metric sau vào namespace `AWS/Lambda` trong account của chủ sở hữu runtime. Các metric này đếm invocation của mọi function dùng runtime đó, kể cả function ở account khác.

- `RuntimeInvocations` – Số invocation của các function dùng runtime, gồm cả invocation dẫn tới lỗi.
- `RuntimeInvocationErrors` – Số invocation của các function dùng runtime dẫn tới lỗi.

Lambda phát các metric này với các tổ hợp dimension sau:

- `Runtime`
- `Runtime` và `RuntimeAlias`
- `Runtime` và `RuntimeVersion`
- `Runtime`, `RuntimeAlias` và `RuntimeVersion`

Để biết thêm về các metric này và cách dùng chúng, xem [Monitoring customer-managed runtimes](03-06-05-cmr-monitoring.md).

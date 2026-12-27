# All self-managed Apache Kafka event source configuration parameters in Lambda

> Nguồn: **AWS Lambda Developer Guide — All self-managed Apache Kafka event source configuration parameters in Lambda**
> <https://docs.aws.amazon.com/lambda/latest/dg/kafka-esm-parameters.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Nội dung](#0-nội-dung)

---

## 0. Nội dung

**📘 Theo docs AWS**

Mọi loại event source của Lambda dùng chung các API operation [CreateEventSourceMapping](https://docs.aws.amazon.com/lambda/latest/api/API_CreateEventSourceMapping.html) và [UpdateEventSourceMapping](https://docs.aws.amazon.com/lambda/latest/api/API_UpdateEventSourceMapping.html). Tuy nhiên, chỉ một số tham số áp dụng cho self-managed Apache Kafka, như trong bảng sau.

| Tham số | Bắt buộc | Mặc định | Ghi chú |
| --- | --- | --- | --- |
| BatchSize | N | 100 | Tối đa: 10.000 |
| SelfManagedKafkaEventSourceConfig.ConsumptionMode | N | Stream | `Stream` hoặc `Queue`. Quyết định cách Lambda đọc record từ topic. Chỉ đặt được khi Create. Khi là `Queue`, `StartingPosition`, `StartingPositionTimestamp` và `MaximumBatchingWindowInSeconds` không áp dụng. Để biết chi tiết, xem [Polling Kafka topics in Queue mode](03-11-01-05-polling-kafka-queue.md). |
| DestinationConfig | N | N/A | [Capturing discarded batches for Amazon MSK and self-managed Apache Kafka event sources](03-11-01-11-kafka-on-failure.md) |
| Enabled | N | True |  |
| FilterCriteria | N | N/A | [Control which events Lambda sends to your Event Function](03-08-04-invocation-eventfiltering.md) |
| FunctionName | Y | N/A |  |
| KMSKeyArn | N | N/A | [Encryption of filter criteria](03-08-04-invocation-eventfiltering.md) |
| MaximumBatchingWindowInSeconds | N | 500 ms | [Batching behavior](03-08-03-00-invocation-eventsourcemapping.md)<br />Không áp dụng khi `ConsumptionMode` là `Queue`. |
| ProvisionedPollersConfig | N | `MinimumPollers`: giá trị mặc định là 1 nếu không chỉ định<br />`MaximumPollers`: giá trị mặc định là 200 nếu không chỉ định<br />`PollerGroupName`: N/A | [Provisioned mode](03-11-01-03-kafka-scaling-modes.md) |
| SelfManagedEventSource | Y | N/A | Danh sách Kafka broker. Chỉ đặt được khi Create |
| SelfManagedKafkaEventSourceConfig | N | Chứa field ConsumerGroupId, mặc định là một giá trị duy nhất. | Chỉ đặt được khi Create |
| SourceAccessConfigurations | N | Không có credential | Thông tin VPC hoặc authentication credential cho cluster <br /> Với SASL\_PLAIN, đặt là BASIC\_AUTH |
| StartingPosition | Y (chỉ Stream mode) | N/A | AT\_TIMESTAMP, TRIM\_HORIZON hoặc LATEST<br />Chỉ đặt được khi Create<br />Không áp dụng khi `ConsumptionMode` là `Queue`. |
| StartingPositionTimestamp | N | N/A | Bắt buộc nếu StartingPosition được đặt là AT\_TIMESTAMP<br />Không áp dụng khi `ConsumptionMode` là `Queue`. |
| Tags | N | N/A | [Using tags on event source mappings](03-08-03-01-tags-esm.md) |
| Topics | Y | N/A | Tên topic<br />Chỉ đặt được khi Create |

> **Lưu ý**
>
> Khi bạn chỉ định `PollerGroupName`, nhiều ESM trong cùng Amazon VPC có thể chia sẻ công suất Event Poller Unit (EPU). Bạn có thể dùng tùy chọn này để tối ưu chi phí Provisioned mode cho các ESM. Yêu cầu khi gom nhóm ESM:
>
> - Các ESM phải nằm trong cùng Amazon VPC
> - Tối đa 100 ESM cho mỗi poller group
> - Tổng maximum poller của mọi ESM trong một group không được vượt quá 2.000
>
> Bạn có thể cập nhật `PollerGroupName` để chuyển một ESM sang group khác, hoặc đưa một ESM ra khỏi group bằng cách đặt `PollerGroupName` thành chuỗi rỗng ("").

**💡 Giải thích thêm**

Bảng gốc ghi `ProvisionedPollersConfig`, còn tên thật trong API là `ProvisionedPollerConfig` (option CLI `--provisioned-poller-config`).

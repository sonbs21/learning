# All Amazon MSK event source configuration parameters in Lambda

> Nguồn: **AWS Lambda Developer Guide — All Amazon MSK event source configuration parameters in Lambda**
> <https://docs.aws.amazon.com/lambda/latest/dg/msk-esm-parameters.html>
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

Mọi loại event source của Lambda dùng chung các API operation [CreateEventSourceMapping](https://docs.aws.amazon.com/lambda/latest/api/API_CreateEventSourceMapping.html) và [UpdateEventSourceMapping](https://docs.aws.amazon.com/lambda/latest/api/API_UpdateEventSourceMapping.html). Tuy nhiên, chỉ một số tham số áp dụng cho Amazon MSK, như trong bảng sau.

| Tham số | Bắt buộc | Mặc định | Ghi chú |
| --- | --- | --- | --- |
| AmazonManagedKafkaEventSourceConfig | N | Chứa field ConsumerGroupId, mặc định là một giá trị duy nhất. | Chỉ đặt được khi Create |
| BatchSize | N | 100 | Tối đa: 10.000 |
| DestinationConfig | N | N/A | [Capturing discarded batches for Amazon MSK and self-managed Apache Kafka event sources](03-11-01-11-kafka-on-failure.md) |
| Enabled | N | True |  |
| BisectBatchOnFunctionError | N | False | [Configuring error handling controls for Kafka event sources](03-11-01-10-kafka-retry-configurations.md) |
| FunctionResponseTypes | N | N/A | [Configuring error handling controls for Kafka event sources](03-11-01-10-kafka-retry-configurations.md) |
| MaximumRecordAgeInSeconds | N | -1 (vô hạn) | [Configuring error handling controls for Kafka event sources](03-11-01-10-kafka-retry-configurations.md) |
| MaximumRetryAttempts | N | -1 (vô hạn) | [Configuring error handling controls for Kafka event sources](03-11-01-10-kafka-retry-configurations.md) |
| EventSourceArn | Y | N/A | Chỉ đặt được khi Create |
| FilterCriteria | N | N/A | [Control which events Lambda sends to your Event Function](03-08-04-invocation-eventfiltering.md) |
| FunctionName | Y | N/A |  |
| KMSKeyArn | N | N/A | [Encryption of filter criteria](03-08-04-invocation-eventfiltering.md) |
| MaximumBatchingWindowInSeconds | N | 500 ms | [Batching behavior](03-08-03-00-invocation-eventsourcemapping.md) |
| ProvisionedPollersConfig | N | `MinimumPollers`: giá trị mặc định là 1 nếu không chỉ định<br />`MaximumPollers`: giá trị mặc định là 200 nếu không chỉ định<br />`PollerGroupName`: N/A | [Provisioned mode](03-11-01-03-kafka-scaling-modes.md) |
| SourceAccessConfigurations | N | Không có credential | Authentication credential SASL/SCRAM hoặc CLIENT\_CERTIFICATE\_TLS\_AUTH (MutualTLS) cho event source |
| StartingPosition | Y | N/A | AT\_TIMESTAMP, TRIM\_HORIZON hoặc LATEST<br />Chỉ đặt được khi Create |
| StartingPositionTimestamp | N | N/A | Bắt buộc nếu StartingPosition được đặt là AT\_TIMESTAMP |
| Tags | N | N/A | [Using tags on event source mappings](03-08-03-01-tags-esm.md) |
| Topics | Y | N/A | Tên Kafka topic<br />Chỉ đặt được khi Create |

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

- Tham số bắt buộc chỉ có bốn: `EventSourceArn`, `FunctionName`, `StartingPosition`, `Topics`.
- Những tham số "chỉ đặt được khi Create" (consumer group, cluster, starting position, topic) không sửa được sau đó, nên hãy kiểm tra kỹ trước khi tạo mapping.
- Bảng gốc ghi `ProvisionedPollersConfig`, còn tên thật trong API là `ProvisionedPollerConfig` (option CLI `--provisioned-poller-config`).

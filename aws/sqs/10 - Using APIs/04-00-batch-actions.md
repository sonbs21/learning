# Các batch action của Amazon SQS (Amazon SQS batch actions)

> Nguồn: [Amazon SQS batch actions](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-batch-api-actions.html)

Amazon SQS cung cấp các batch action giúp bạn giảm chi phí và thao tác tối đa 10 message chỉ với một action. Các batch action này gồm:

- [SendMessageBatch](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_SendMessageBatch.html)
- [DeleteMessageBatch](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_DeleteMessageBatch.html)
- [ChangeMessageVisibilityBatch](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_ChangeMessageVisibilityBatch.html)

Với batch action, bạn có thể thực hiện nhiều thao tác trong một lời gọi API duy nhất, giúp tối ưu hiệu năng và giảm chi phí. Bạn có thể tận dụng chức năng batch bằng query API hoặc bất kỳ AWS SDK nào hỗ trợ các batch action của Amazon SQS.

**Các chi tiết quan trọng (Important Details)**

- **Giới hạn kích thước message (Message Size Limit):** Tổng kích thước của tất cả message gửi trong một lời gọi `SendMessageBatch` không được vượt quá 1.048.576 byte (1 MiB).
- **Quyền (Permissions):** Bạn không thể đặt permission một cách tường minh (explicitly) cho `SendMessageBatch`, `DeleteMessageBatch` hoặc `ChangeMessageVisibilityBatch`. Thay vào đó, việc đặt permission cho `SendMessage`, `DeleteMessage` hoặc `ChangeMessageVisibility` sẽ đặt permission cho phiên bản batch tương ứng của các action đó.
- **Hỗ trợ trên console (Console Support):** Amazon SQS console không hỗ trợ batch action. Bạn phải dùng query API hoặc một AWS SDK để thực hiện các thao tác batch.

## Gom batch các thao tác message (Batching message actions)

Để tối ưu thêm chi phí và hiệu quả, hãy cân nhắc các best practice sau khi gom batch các thao tác message:

- **Batch API Actions:** Dùng các [batch API action của Amazon SQS](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-batch-api-actions.html) để gửi, nhận và xóa message, cũng như thay đổi visibility timeout của nhiều message chỉ với một action. Điều này giảm số lượng lời gọi API và chi phí liên quan.
- **Buffer phía client và long polling (Client-Side Buffering and Long Polling):** Kết hợp buffer phía client với việc gom batch request bằng cách dùng long polling cùng với [buffered asynchronous client](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-client-side-buffering-request-batching.html) có sẵn trong AWS SDK for Java. Cách tiếp cận này giúp giảm thiểu số lượng request và tối ưu việc xử lý lượng lớn message.

> **Lưu ý (Note)**
>
> Amazon SQS Buffered Asynchronous Client hiện chưa hỗ trợ FIFO queue.

**Các chủ đề (Topics)**

- [Enabling client-side buffering and request batching with Amazon SQS](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-client-side-buffering-request-batching.html)
- [Increasing throughput using horizontal scaling and action batching with Amazon SQS](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-throughput-horizontal-scaling-and-batching.html)

# Xử lý sự cố dead-letter queue và DLQ redrive trong Amazon SQS (Troubleshoot Amazon SQS dead-letter queue and DLQ redrive issues)

> Nguồn: [Troubleshoot Amazon SQS dead-letter queue and DLQ redrive issues](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/troubleshooting-dlq-redrive.html)

Các chủ đề sau đề cập đến những nguyên nhân phổ biến nhất gây ra sự cố với DLQ và DLQ redrive của Amazon SQS, và cách xử lý chúng. Để biết thêm thông tin, xem [How do I troubleshoot Amazon SQS DLQ redrive issues?](https://repost.aws/knowledge-center/sqs-dead-letter-queue-redrive) trong *AWS Knowledge Center Guide*.

## Các sự cố DLQ (DLQ issues)

Tìm hiểu về các sự cố DLQ thường gặp và cách giải quyết.

### Xem message bằng console có thể khiến message bị chuyển vào dead-letter queue (Viewing messages using the console might cause messages to be moved to a dead-letter queue)

Amazon SQS tính việc xem một message trên console vào redrive policy của queue tương ứng. Do đó, nếu bạn xem một message trên console đủ số lần được chỉ định trong redrive policy của queue tương ứng, message sẽ bị chuyển vào dead-letter queue của queue đó.

Để điều chỉnh hành vi này, bạn có thể làm một trong các cách sau:

- Tăng thiết lập **Maximum Receives** trong redrive policy của queue tương ứng.
- Tránh xem message của queue tương ứng trên console.

### `NumberOfMessagesSent` và `NumberOfMessagesReceived` của dead-letter queue không khớp nhau (The `NumberOfMessagesSent` and `NumberOfMessagesReceived` for a dead-letter queue don't match)

Nếu bạn gửi thủ công một message tới dead-letter queue, nó sẽ được ghi nhận bởi metric [`NumberOfMessagesSent`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-available-cloudwatch-metrics.html). Tuy nhiên, nếu một message bị gửi vào dead-letter queue do một lần xử lý thất bại, nó không được metric này ghi nhận. Vì vậy, giá trị của `NumberOfMessagesSent` và [`NumberOfMessagesReceived`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-available-cloudwatch-metrics.html) có thể khác nhau.

### Tạo và cấu hình dead-letter queue redrive (Creating and configuring a dead-letter queue redrive)

Dead-letter queue redrive yêu cầu bạn đặt các [permission](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-configure-dead-letter-queue-redrive.html#sqs-configure-dead-letter-queue-redrive-permissions) phù hợp để Amazon SQS có thể nhận message từ dead-letter queue và gửi message tới destination queue. Nếu bạn không có đúng permission, task dead-letter queue redrive có thể thất bại. Bạn có thể xem trạng thái của task message redrive để khắc phục sự cố, rồi thử lại.

### Xử lý message thất bại ở standard queue và FIFO queue (Standard and FIFO queue message failure handling)

[**Standard queue**](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/standard-queues.html) tiếp tục xử lý message cho đến khi hết [thời gian lưu giữ (retention period)](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-dead-letter-queues.html#understanding-message-retention-periods). Việc xử lý liên tục này giảm thiểu khả năng queue bị chặn (blocked) bởi các message chưa được tiêu thụ. Việc có một số lượng lớn message mà consumer liên tục không xóa được có thể làm tăng chi phí và gây thêm tải lên phần cứng. Để giữ chi phí thấp, hãy chuyển các message thất bại vào dead-letter queue.

Standard queue cũng cho phép số lượng message in-flight lớn. Nếu phần lớn message của bạn không thể được tiêu thụ và không được gửi vào dead-letter queue, tốc độ xử lý message của bạn có thể bị chậm lại. Để duy trì hiệu quả của queue, hãy đảm bảo ứng dụng của bạn xử lý message đúng cách.

[**FIFO queue**](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-fifo-queues.html) cung cấp xử lý exactly-once bằng cách tiêu thụ message theo thứ tự trong một message group. Do đó, mặc dù consumer có thể tiếp tục lấy các message có thứ tự từ một message group khác, message group đầu tiên vẫn không khả dụng cho đến khi message đang chặn queue được xử lý thành công hoặc được chuyển vào dead-letter queue.

Ngoài ra, FIFO queue cho phép số lượng message in-flight thấp hơn. Để FIFO queue không bị chặn bởi một message, hãy đảm bảo ứng dụng của bạn xử lý message đúng cách.

Để biết thêm thông tin, xem [Amazon SQS message quotas](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/quotas-messages.html) và [Amazon SQS best practices](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-best-practices.html).

## Các sự cố DLQ-redrive (DLQ-redrive issues)

Tìm hiểu về các sự cố DLQ-redrive thường gặp và cách giải quyết.

### Vấn đề permission AccessDenied (AccessDenied permission issue)

Lỗi `AccessDenied` xảy ra khi DLQ redrive thất bại vì AWS Identity and Access Management (IAM) entity không có các permission cần thiết.

**Ví dụ thông báo lỗi (Example error message):**

```
Failed to create redrive task. Error code: AccessDenied - Queue Permissions to Redrive.
```

Các API permission sau là bắt buộc để thực hiện các request DLQ redrive:

**Để bắt đầu một message redrive (To start a message redrive):**

- Permission trên dead-letter queue:
  - `sqs:StartMessageMoveTask`
  - `sqs:ReceiveMessage`
  - `sqs:DeleteMessage`
  - `sqs:GetQueueAttributes`
  - `kms:Decrypt` – Khi dead-letter queue hoặc source queue gốc được mã hóa.
- Permission trên destination queue:
  - `sqs:SendMessage`
  - `kms:GenerateDataKey` – Khi destination queue được mã hóa.
  - `kms:Decrypt` – Khi destination queue được mã hóa.

**Để hủy một message redrive đang chạy (To cancel an in-progress message redrive):**

- Permission trên dead-letter queue:
  - `sqs:CancelMessageMoveTask`
  - `sqs:ReceiveMessage`
  - `sqs:DeleteMessage`
  - `sqs:GetQueueAttributes`
  - `kms:Decrypt` – Khi dead-letter queue hoặc source queue gốc được mã hóa.

**Để xem trạng thái message move (To show a message move status):**

- Permission trên dead-letter queue:
  - `sqs:ListMessageMoveTasks`
  - `sqs:GetQueueAttributes`

### Lỗi `NonExistentQueue` (`NonExistentQueue` error)

Lỗi `NonExistentQueue` xảy ra khi Amazon SQS source queue không tồn tại hoặc đã bị xóa. Hãy kiểm tra và redrive tới một Amazon SQS queue đang tồn tại.

**Ví dụ thông báo lỗi (Example error message):**

```
Failed: AWS.SimpleQueueService.NonExistentQueue
```

### Lỗi CouldNotDetermineMessageSource (CouldNotDetermineMessageSource error)

Lỗi `CouldNotDetermineMessageSource` xảy ra khi bạn cố bắt đầu một DLQ redrive trong các tình huống sau:

- Một Amazon SQS message được gửi trực tiếp vào DLQ bằng API [`SendMessage`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_SendMessage.html).
- Một message từ Amazon Simple Notification Service (Amazon SNS) topic hoặc AWS Lambda function có cấu hình DLQ.

Để giải quyết lỗi này, hãy chọn **Redrive to a custom destination** khi bắt đầu redrive. Sau đó, nhập ARN của Amazon SQS queue để chuyển tất cả message từ DLQ sang destination queue.

**Ví dụ thông báo lỗi (Example error message):**

```
Failed: CouldNotDetermineMessageSource
```

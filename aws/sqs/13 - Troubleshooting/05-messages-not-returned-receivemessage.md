# Xử lý việc message không được trả về khi gọi Amazon SQS ReceiveMessage API (Troubleshoot messages not returned for an Amazon SQS ReceiveMessage API call)

> Nguồn: [Troubleshoot messages not returned for an Amazon SQS ReceiveMessage API call](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/troubleshooting-messages-not-returned-ReceiveMessage.html)

Các chủ đề sau đề cập đến những nguyên nhân phổ biến nhất khiến một Amazon SQS message có thể không được trả về cho consumer, và cách xử lý. Để biết thêm thông tin, xem [Why can't I receive messages from my Amazon SQS queue?](https://repost.aws/knowledge-center/sqs-queue-message) trong *AWS Knowledge Center Guide*.

## Queue rỗng (Empty queue)

Để xác định một queue có rỗng hay không, hãy dùng long polling để gọi API [`ReceiveMessage`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_ReceiveMessage.html). Bạn cũng có thể dùng các CloudWatch metric `ApproximateNumberOfMessagesVisible`, `ApproximateNumberOfMessagesNotVisible`, và `ApproximateNumberOfMessagesDelayed`. Nếu tất cả giá trị metric đều bằng 0 trong vài phút, queue được coi là rỗng.

## Đã đạt giới hạn in-flight (In flight limit reached)

Nếu bạn dùng [long polling](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-short-and-long-polling.html#sqs-long-polling) và giới hạn in-flight của queue (mặc định là 120000) bị vượt quá, Amazon SQS sẽ không trả về các thông báo lỗi về việc [vượt quá giới hạn quota (exceed quota limits)](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-quotas.html).

> **Ghi chú của người dịch:** câu gốc khá tối nghĩa. Ý chính là: khi số message in-flight đạt giới hạn (120.000), lời gọi `ReceiveMessage` dùng long polling sẽ **không báo lỗi**, mà chỉ không trả về message nào — nên bạn dễ nhầm là queue rỗng.

## Message bị trì hoãn (Message delay)

Nếu Amazon SQS queue được cấu hình là một [delay queue](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-delay-queues.html), hoặc các message được gửi kèm [message timer](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-message-timers.html), thì message sẽ không hiển thị cho đến khi hết thời gian trì hoãn. Để kiểm tra queue có được cấu hình là delay queue hay không, hãy dùng attribute `DelaySeconds` của API [`GetQueueAttributes`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_GetQueueAttributes.html), hoặc xem trong queue console ở mục **Delivery delay**. Kiểm tra CloudWatch metric [`ApproximateNumberOfMessagesDelayed`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-available-cloudwatch-metrics.html) để biết có message nào đang bị trì hoãn không.

## Message đang in-flight (Message is in flight)

Nếu một consumer khác đã poll message, message sẽ ở trạng thái in-flight hay vô hình (invisible) trong khoảng thời gian [visibility timeout](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-visibility-timeout.html). Các lần poll tiếp theo có thể trả về một lần nhận rỗng (empty receive). Kiểm tra CloudWatch metric [ApproximateNumberOfMessagesVisible](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-available-cloudwatch-metrics.html) để biết số lượng message đang sẵn sàng để nhận. Với FIFO queue, nếu một message có message group ID đang in-flight, sẽ không có thêm message nào (của group đó) được trả về trừ khi bạn xóa message đó, hoặc nó trở nên hiển thị trở lại. Điều này là vì [thứ tự message (message ordering)](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-fifo-queues.html) được duy trì ở cấp message group trong FIFO queue.

## Phương thức polling (Polling method)

Nếu bạn dùng [short polling](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-short-and-long-polling.html#sqs-short-polling) ([WaitTimeSeconds](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_ReceiveMessage.html#API_ReceiveMessage_RequestSyntax) bằng 0), Amazon SQS lấy mẫu (sample) một tập con các server của nó, và chỉ trả về message từ những server đó. Do đó, bạn có thể không nhận được message ngay cả khi chúng đang sẵn sàng để nhận. Các request poll tiếp theo sẽ trả về các message đó.

Nếu bạn dùng [long polling](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-short-and-long-polling.html#sqs-long-polling), Amazon SQS poll tất cả các server và gửi response sau khi thu thập được ít nhất một message khả dụng, và tối đa bằng số lượng được chỉ định. Nếu giá trị [WaitTimeSeconds](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_ReceiveMessage.html#API_ReceiveMessage_RequestSyntax) của ReceiveMessage quá thấp, bạn có thể không nhận được tất cả các message khả dụng.

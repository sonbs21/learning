# Creating and configuring an Amazon SQS event source mapping

> Nguồn: **AWS Lambda Developer Guide — Creating and configuring an Amazon SQS event source mapping**
> <https://docs.aws.amazon.com/lambda/latest/dg/services-sqs-configure.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Cấu hình queue để dùng với Lambda](#1-cấu-hình-queue-để-dùng-với-lambda)
2. [Thiết lập permission cho Lambda execution role](#2-thiết-lập-permission-cho-lambda-execution-role)
3. [Tạo SQS event source mapping](#3-tạo-sqs-event-source-mapping)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Để xử lý Amazon SQS message bằng Lambda, cấu hình queue với các thiết lập phù hợp, rồi tạo một Lambda event source mapping.

## 1. Cấu hình queue để dùng với Lambda

**📘 Theo docs AWS**

Nếu bạn chưa có Amazon SQS queue, hãy [tạo một queue](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-configure-create-queue.html) để làm event source cho Lambda Event Function. Lambda Event Function và Amazon SQS queue phải ở cùng AWS Region, dù chúng có thể ở [các AWS account khác nhau](03-11-17-07-with-sqs-cross-account-example.md).

Để function có đủ thời gian xử lý mỗi batch record, đặt [visibility timeout](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-visibility-timeout.html) của source queue ít nhất gấp sáu lần [timeout đã cấu hình](03-07-07-configuration-timeout.md) trên function. Thời gian dư ra cho phép Lambda retry nếu function bị throttle khi đang xử lý một batch trước đó.

> **Lưu ý**
>
> Timeout của function phải nhỏ hơn hoặc bằng visibility timeout của queue. Lambda kiểm tra yêu cầu này khi bạn tạo hoặc cập nhật event source mapping, và trả về lỗi nếu timeout của function vượt quá visibility timeout của queue. Lambda không kiểm tra yêu cầu này khi bạn đổi timeout của function. Nếu bạn tăng timeout của function lên cao hơn visibility timeout của queue, message có thể hiện trở lại trong khi function vẫn đang xử lý chúng, và function có thể xử lý chúng nhiều hơn một lần. Hãy tăng visibility timeout của queue trước khi tăng timeout của function.

Mặc định, nếu Lambda gặp lỗi ở bất kỳ thời điểm nào khi xử lý một batch, mọi message trong batch đó quay lại queue. Sau [visibility timeout](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-visibility-timeout.html), Lambda lại nhìn thấy các message đó. Bạn có thể cấu hình event source mapping dùng [partial batch response](03-11-17-03-services-sqs-errorhandling.md) để chỉ trả các message thất bại về queue.

Ngoài ra, nếu function nhiều lần không xử lý được một message, Amazon SQS có thể gửi message đó tới một [dead-letter queue](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-dead-letter-queues.html). Chúng tôi khuyến nghị đặt `maxReceiveCount` trong [redrive policy](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-dead-letter-queues.html#policies-for-dead-letter-queues) của source queue ít nhất là 5. Điều này cho Lambda vài cơ hội retry trước khi gửi thẳng các message thất bại tới dead-letter queue.

**💡 Giải thích thêm**

Ví dụ function có timeout 30 giây:

| Thiết lập | Giá trị theo trang này |
| --- | --- |
| Visibility timeout, mức bắt buộc | Ít nhất 30 giây |
| Visibility timeout, mức khuyến nghị | Ít nhất 6 × 30 = 180 giây |
| `maxReceiveCount` của redrive policy | Ít nhất 5 |

## 2. Thiết lập permission cho Lambda execution role

**📘 Theo docs AWS**

AWS managed policy [AWSLambdaSQSQueueExecutionRole](https://docs.aws.amazon.com/aws-managed-policy/latest/reference/AWSLambdaSQSQueueExecutionRole.html) chứa các permission mà Lambda cần để đọc từ Amazon SQS queue của bạn. Bạn có thể thêm managed policy này vào [execution role](03-23-01-00-lambda-intro-execution-role.md) của function.

Ngoài ra, nếu bạn dùng queue được mã hóa, bạn cũng cần thêm permission sau vào execution role:

- [kms:Decrypt](https://docs.aws.amazon.com/kms/latest/APIReference/API_Decrypt.html)

## 3. Tạo SQS event source mapping

**📘 Theo docs AWS**

Tạo một event source mapping để yêu cầu Lambda gửi các item từ queue tới một Lambda Event Function. Bạn có thể tạo nhiều event source mapping để xử lý item từ nhiều queue bằng một function duy nhất. Khi Lambda gọi function đích, event có thể chứa nhiều item, tối đa bằng *batch size* tối đa cấu hình được.

Để cấu hình function đọc từ Amazon SQS, gắn AWS managed policy [AWSLambdaSQSQueueExecutionRole](https://docs.aws.amazon.com/aws-managed-policy/latest/reference/AWSLambdaSQSQueueExecutionRole.html) vào execution role. Sau đó tạo một **SQS** event source mapping từ console theo các bước sau.

**Để thêm permission và tạo trigger**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn tên một function.
3. Chọn tab **Configuration**, rồi chọn **Permissions**.
4. Dưới **Role name**, chọn link tới execution role. Link này mở role trong IAM console.

   ![Link tới execution role](https://docs.aws.amazon.com/lambda/latest/dg/images/execution-role.png)

5. Chọn **Add permissions**, rồi chọn **Attach policies**.

   ![Gắn policy trong IAM console](https://docs.aws.amazon.com/lambda/latest/dg/images/attach-policies.png)

6. Trong ô tìm kiếm, nhập `AWSLambdaSQSQueueExecutionRole`. Thêm policy này vào execution role. Đây là một AWS managed policy chứa các permission mà function cần để đọc từ một Amazon SQS queue. Để biết thêm về policy này, xem [AWSLambdaSQSQueueExecutionRole](https://docs.aws.amazon.com/aws-managed-policy/latest/reference/AWSLambdaSQSQueueExecutionRole.html) trong *AWS Managed Policy Reference*.
7. Quay lại function trong Lambda console. Dưới **Function overview**, chọn **Add trigger**.

   ![Phần Function overview của Lambda console](https://docs.aws.amazon.com/lambda/latest/dg/images/add-trigger.png)

8. Chọn một loại trigger.
9. Cấu hình các tùy chọn bắt buộc, rồi chọn **Add**.

Lambda hỗ trợ các tùy chọn cấu hình sau cho Amazon SQS event source:

**SQS queue**

Amazon SQS queue để đọc record. Lambda Event Function và Amazon SQS queue phải ở cùng AWS Region, dù chúng có thể ở [các AWS account khác nhau](03-11-17-07-with-sqs-cross-account-example.md).

**Enable trigger**

Trạng thái của event source mapping. **Enable trigger** được chọn mặc định.

**Batch size**

Số record tối đa gửi tới function trong mỗi batch. Với standard queue, giá trị này có thể lên tới 10.000 record. Với FIFO queue, tối đa là 10, hoặc 10.000 nếu event source mapping dùng [provisioned mode](03-11-17-00-with-sqs.md). Với batch size trên 10, bạn cũng phải đặt batch window (`MaximumBatchingWindowInSeconds`) ít nhất 1 giây.

Cấu hình [function timeout](https://serverlessland.com/content/service/lambda/guides/aws-lambda-operator-guide/configurations#timeouts) đủ dài để xử lý cả một batch item. Nếu các item mất nhiều thời gian để xử lý, chọn batch size nhỏ hơn. Batch size lớn có thể cải thiện hiệu quả cho các workload chạy rất nhanh hoặc có nhiều overhead. Nếu bạn cấu hình [reserved concurrency](03-09-01-configuration-concurrency.md) trên function, đặt tối thiểu năm concurrent execution để giảm khả năng gặp lỗi throttling khi Lambda gọi function.

Lambda truyền mọi record trong batch tới function trong một lần gọi duy nhất, miễn là tổng kích thước các event không vượt quá [quota kích thước payload của invocation](../09%20-%20Lambda%20quotas/09-gettingstarted-limits.md) cho invocation đồng bộ (6 MB). Cả Lambda và Amazon SQS đều tạo metadata cho mỗi record. Phần metadata thêm này được tính vào tổng kích thước payload và có thể khiến tổng số record gửi trong một batch thấp hơn batch size bạn cấu hình. Các field metadata mà Amazon SQS gửi có thể có độ dài thay đổi. Để biết thêm về các field metadata của Amazon SQS, xem tài liệu API operation [ReceiveMessage](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_ReceiveMessage.html) trong *Amazon Simple Queue Service API Reference*.

**Batch window**

Khoảng thời gian tối đa để gom record trước khi gọi function, tính bằng giây. Bạn có thể đặt batch window từ 0 tới 300 giây. Với FIFO queue, bạn chỉ có thể đặt batch window nếu event source mapping dùng provisioned mode.

Nếu dùng batch window lớn hơn 0 giây, bạn phải tính tới phần thời gian xử lý tăng thêm trong [visibility timeout](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-visibility-timeout.html) của queue. Chúng tôi khuyến nghị đặt visibility timeout của queue bằng sáu lần [timeout của Event Function](03-07-07-configuration-timeout.md), cộng với giá trị `MaximumBatchingWindowInSeconds`. Điều này cho Lambda Event Function thời gian để xử lý mỗi batch event và để retry khi gặp lỗi throttling.

Khi có message, Lambda bắt đầu xử lý message theo batch. Lambda bắt đầu xử lý năm batch cùng lúc với năm concurrent invocation của function. Nếu vẫn còn message, Lambda thêm tối đa 300 concurrent invoke của function mỗi phút, cho tới mức tối đa 1.250 concurrent invoke.

Khi dùng provisioned mode, mỗi event poller có thể xử lý tối đa 1 MB/s throughput, tối đa 10 concurrent invoke, hoặc tối đa 10 Amazon SQS polling API call mỗi giây. Lambda scale số event poller giữa mức tối thiểu và tối đa bạn cấu hình, nhanh chóng thêm tối đa 1.000 concurrent invoke mỗi phút để xử lý Amazon SQS event với độ trễ thấp. Bạn kiểm soát việc scale và concurrency qua các thiết lập event poller tối thiểu và tối đa này. Để tìm hiểu thêm về scale và concurrency của Event Function, xem [Understanding Lambda Event Function scaling](03-09-00-lambda-concurrency.md).

Để xử lý nhiều message hơn, bạn có thể tối ưu Lambda Event Function để có throughput cao hơn. Để biết thêm thông tin, xem [Understanding how AWS Lambda scales with Amazon SQS standard queues](<https://aws.amazon.com/blogs/compute/understanding-how-aws-lambda-scales-when-subscribed-to-amazon-sqs-queues/#:~:text=If there are more messages,messages from the SQS queue.>).

**Filter criteria**

Thêm filter criteria để kiểm soát event nào được Lambda gửi tới function để xử lý. Để biết thêm thông tin, xem [Control which events Lambda sends to your Event Function](03-08-04-invocation-eventfiltering.md).

**Maximum concurrency**

Số function chạy đồng thời tối đa mà event source có thể gọi. Không thể dùng khi Provisioned Mode được bật. Để biết thêm thông tin, xem [Configuring maximum concurrency for Amazon SQS event sources](03-11-17-02-services-sqs-scaling.md).

**Provisioned Mode**

Khi được bật, cấp phát tài nguyên polling riêng cho event source mapping của bạn. Bạn có thể cấu hình số event poller tối thiểu (2-200) và tối đa (2-2000). Mỗi event poller có thể xử lý tối đa 1 MB/giây throughput, tối đa 10 concurrent invoke, hoặc tối đa 10 Amazon SQS polling API call mỗi giây.

Lưu ý: Bạn không thể dùng Provisioned Mode và Maximum concurrency cùng nhau. Khi Provisioned Mode được bật, dùng thiết lập số poller tối đa để kiểm soát concurrency.

**💡 Giải thích thêm**

Khi có batch window, công thức visibility timeout khuyến nghị là `6 × timeout của function + batch window`. Ví dụ timeout 30 giây và batch window 20 giây: 6 × 30 + 20 = 200 giây.

Giới hạn batch theo loại queue:

| | Standard queue | FIFO queue | FIFO queue + provisioned mode |
| --- | --- | --- | --- |
| Batch size tối đa | 10.000 | 10 | 10.000 |
| Batch window | 0–300 giây | Không đặt được | 0–300 giây |

Số event poller tối đa ở mục **Provisioned Mode** (2-2000) mâu thuẫn với trang [Using Lambda with Amazon SQS](03-11-17-00-with-sqs.md), nơi ghi 2 tới 10.000. Hãy xem giá trị console hoặc API thực sự chấp nhận.

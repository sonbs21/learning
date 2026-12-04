# Mã hóa khi lưu trữ trong Amazon SQS (Encryption at rest in Amazon SQS)

> Nguồn: [Encryption at rest in Amazon SQS](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-server-side-encryption.html)

Mã hóa phía server (server-side encryption – SSE) cho phép bạn truyền dữ liệu nhạy cảm trong các queue được mã hóa. SSE bảo vệ nội dung của message trong queue bằng các encryption key do SQS quản lý (SSE-SQS) hoặc các key được quản lý trong AWS Key Management Service (SSE-KMS). Để biết thông tin về việc quản lý SSE bằng AWS Management Console, xem:

- [Configuring SSE-SQS for a queue (console)](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-configure-sqs-sse-queue.html)
- [Configuring SSE-KMS for a queue (console)](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-configure-sse-existing-queue.html)

Để biết thông tin về việc quản lý SSE bằng AWS SDK for Java (và các action [`CreateQueue`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_CreateQueue.html), [`SetQueueAttributes`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_SetQueueAttributes.html), và [`GetQueueAttributes`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_GetQueueAttributes.html)), xem các ví dụ sau:

- [Using server-side encryption with Amazon SQS queues](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-java-configure-sse.html)
- [Configuring KMS permissions for AWS services](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-key-management.html#compatibility-with-aws-services)

[![AWS Videos](https://img.youtube.com/vi/Mw1NVpJsOZc/0.jpg)](https://www.youtube.com/watch?v=Mw1NVpJsOZc)

SSE mã hóa message ngay khi Amazon SQS nhận được chúng. Message được lưu ở dạng đã mã hóa, và Amazon SQS chỉ giải mã message khi chúng được gửi tới một consumer có quyền (authorized).

> **Quan trọng (Important)**
>
> Mọi request tới queue có bật SSE đều phải dùng HTTPS và [Signature Version 4](https://docs.aws.amazon.com/general/latest/gr/signature-version-4.html).
>
> Một [queue được mã hóa (encrypted queue)](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-server-side-encryption.html) dùng key mặc định (AWS managed KMS key cho Amazon SQS) không thể invoke một Lambda function ở AWS account khác.
>
> Một số tính năng của các AWS service có thể gửi notification tới Amazon SQS bằng action [`AssumeRole`](https://docs.aws.amazon.com/STS/latest/APIReference/API_AssumeRole.html) của AWS Security Token Service tương thích với SSE nhưng *chỉ hoạt động với standard queue*:
>
> - [Auto Scaling Lifecycle Hooks](https://docs.aws.amazon.com/autoscaling/ec2/userguide/lifecycle-hooks.html)
> - [AWS Lambda Dead-Letter Queues](https://docs.aws.amazon.com/lambda/latest/dg/dlq.html)
>
> Để biết thông tin về khả năng tương thích của các service khác với queue được mã hóa, xem [Configure KMS permissions for AWS services](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-key-management.html#compatibility-with-aws-services) và tài liệu của service đó.

AWS KMS kết hợp phần cứng và phần mềm bảo mật, có tính sẵn sàng cao (highly available) để cung cấp một hệ thống quản lý key có thể mở rộng cho cloud. Khi bạn dùng Amazon SQS với AWS KMS, các [data key](#các-thuật-ngữ-chính-key-terms) dùng để mã hóa dữ liệu message cũng được mã hóa và lưu cùng với dữ liệu mà chúng bảo vệ.

Các lợi ích khi dùng AWS KMS:

- Bạn có thể tự tạo và quản lý [AWS KMS key](#các-thuật-ngữ-chính-key-terms).
- Bạn cũng có thể dùng AWS managed KMS key cho Amazon SQS, là key duy nhất cho mỗi account và region.
- Các tiêu chuẩn bảo mật của AWS KMS có thể giúp bạn đáp ứng các yêu cầu tuân thủ (compliance) liên quan đến mã hóa.

Để biết thêm thông tin, xem [What is AWS Key Management Service?](https://docs.aws.amazon.com/kms/latest/developerguide/overview.html) trong *AWS Key Management Service Developer Guide*.

## Phạm vi mã hóa (Encryption scope)

SSE mã hóa phần body của một message trong Amazon SQS queue.

SSE **không** mã hóa những thứ sau:

- Metadata của queue (tên queue và các attribute)
- Metadata của message (message ID, timestamp, và các attribute)
- Các metric theo từng queue (per-queue metrics)

Việc mã hóa một message khiến nội dung của nó không truy cập được đối với user không có quyền hoặc user ẩn danh (anonymous). Khi bật SSE, các request `SendMessage` và `ReceiveMessage` ẩn danh tới queue được mã hóa sẽ bị từ chối. Các best practice bảo mật của Amazon SQS khuyến nghị không dùng request ẩn danh. Nếu bạn muốn gửi request ẩn danh tới một Amazon SQS queue, hãy đảm bảo bạn tắt SSE. Điều này không ảnh hưởng tới hoạt động bình thường của Amazon SQS:

- Một message chỉ được mã hóa nếu nó được gửi sau khi bật mã hóa cho queue. Amazon SQS không mã hóa các message tồn đọng (backlogged) từ trước.
- Mọi message đã được mã hóa vẫn được giữ ở dạng mã hóa ngay cả khi tắt mã hóa của queue.

Việc chuyển một message sang [dead-letter queue](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-dead-letter-queues.html) không ảnh hưởng tới việc mã hóa của nó:

- Khi Amazon SQS chuyển một message từ source queue có mã hóa sang dead-letter queue không mã hóa, message vẫn được giữ ở dạng mã hóa.
- Khi Amazon SQS chuyển một message từ source queue không mã hóa sang dead-letter queue có mã hóa, message vẫn không được mã hóa.

## Các thuật ngữ chính (Key terms)

Các thuật ngữ chính sau có thể giúp bạn hiểu rõ hơn chức năng của SSE. Để xem mô tả chi tiết, xem *[Amazon Simple Queue Service API Reference](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/)*.

**Data key**

Key (DEK – data encryption key) chịu trách nhiệm mã hóa nội dung của các Amazon SQS message. Để biết thêm thông tin, xem [Data Keys](https://docs.aws.amazon.com/kms/latest/developerguide/concepts.html#data-keys) trong *AWS Key Management Service Developer Guide* và *AWS Encryption SDK Developer Guide*.

**Data key reuse period (Thời gian tái sử dụng data key)**

Khoảng thời gian, tính bằng giây, mà Amazon SQS có thể tái sử dụng một data key để mã hóa hoặc giải mã message trước khi gọi lại AWS KMS. Là một số nguyên biểu thị số giây, từ 60 giây (1 phút) đến 86.400 giây (24 giờ). Mặc định là 300 (5 phút). Để biết thêm thông tin, xem [Understanding the data key reuse period](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-key-management.html#sqs-how-does-the-data-key-reuse-period-work).

Trong trường hợp hiếm hoi không thể kết nối tới AWS KMS, Amazon SQS tiếp tục dùng data key đã cache cho đến khi kết nối được thiết lập lại.

**KMS key ID**

Alias, alias ARN, key ID, hoặc key ARN của một AWS managed KMS key hoặc một KMS key tùy chỉnh (custom) — trong account của bạn hoặc ở account khác. Trong khi alias của AWS managed KMS key cho Amazon SQS luôn là `alias/aws/sqs`, alias của một KMS key tùy chỉnh có thể là, ví dụ, `alias/MyAlias`. Bạn có thể dùng các KMS key này để bảo vệ message trong Amazon SQS queue.

Lưu ý những điểm sau:

- Nếu bạn không chỉ định KMS key tùy chỉnh, Amazon SQS dùng AWS managed KMS key cho Amazon SQS.
- Lần đầu tiên bạn dùng AWS Management Console để chỉ định AWS managed KMS key cho Amazon SQS cho một queue, AWS KMS sẽ tạo AWS managed KMS key cho Amazon SQS.
- Hoặc, lần đầu tiên bạn dùng action `SendMessage` hay `SendMessageBatch` trên một queue có bật SSE, AWS KMS sẽ tạo AWS managed KMS key cho Amazon SQS.

Bạn có thể tạo KMS key, định nghĩa các policy kiểm soát cách dùng KMS key, và kiểm tra (audit) việc sử dụng KMS key bằng mục **Customer managed keys** trong AWS KMS console hoặc action [`CreateKey`](https://docs.aws.amazon.com/kms/latest/APIReference/API_CreateKey.html) của AWS KMS. Để biết thêm thông tin, xem [KMS keys](https://docs.aws.amazon.com/kms/latest/developerguide/concepts.html#master_keys) và [Creating Keys](https://docs.aws.amazon.com/kms/latest/developerguide/create-keys.html) trong *AWS Key Management Service Developer Guide*. Để xem thêm ví dụ về định danh KMS key, xem [KeyId](https://docs.aws.amazon.com/kms/latest/APIReference/API_DescribeKey.html#API_DescribeKey_RequestParameters) trong *AWS Key Management Service API Reference*. Để biết cách tìm định danh KMS key, xem [Find the Key ID and ARN](https://docs.aws.amazon.com/kms/latest/developerguide/viewing-keys.html#find-cmk-id-arn) trong *AWS Key Management Service Developer Guide*.

Việc dùng AWS KMS có phát sinh thêm chi phí. Để biết thêm thông tin, xem [Estimating AWS KMS costs](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-key-management.html#sqs-estimate-kms-usage-costs) và [AWS Key Management Service Pricing](https://aws.amazon.com/kms/pricing).

**Envelope Encryption (Mã hóa phong bì)**

Mức độ an toàn của dữ liệu đã mã hóa phụ thuộc một phần vào việc bảo vệ data key có thể giải mã nó. Amazon SQS dùng KMS key để mã hóa data key, rồi data key đã mã hóa được lưu cùng với message đã mã hóa. Cách dùng KMS key để mã hóa data key này được gọi là envelope encryption.

Để biết thêm thông tin, xem [Envelope Encryption](https://docs.aws.amazon.com/encryption-sdk/latest/developer-guide/how-it-works.html#envelope-encryption) trong *AWS Encryption SDK Developer Guide*.

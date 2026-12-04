# Các cập nhật của Amazon SQS đối với AWS managed policy (Amazon SQS updates to AWS managed policies)

> Nguồn: [Amazon SQS updates to AWS managed policies](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-access-policy-aws-managed-policies.html)

Để thêm permission cho user, group và role, dùng AWS managed policy sẽ dễ hơn tự viết policy. Cần thời gian và chuyên môn để [tạo IAM customer managed policy](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies_create-console.html) chỉ cấp cho team của bạn đúng những permission họ cần. Để bắt đầu nhanh, bạn có thể dùng các AWS managed policy của chúng tôi. Các policy này bao quát các trường hợp sử dụng phổ biến và có sẵn trong AWS account của bạn. Để biết thêm thông tin về AWS managed policy, xem [AWS managed policies](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies_managed-vs-inline.html#aws-managed-policies) trong *IAM User Guide*.

Các AWS service duy trì và cập nhật AWS managed policy. Bạn không thể thay đổi permission trong AWS managed policy. Thỉnh thoảng các service thêm permission vào một AWS managed policy để hỗ trợ tính năng mới. Loại cập nhật này ảnh hưởng tới mọi danh tính (user, group và role) có gắn policy đó. Các service thường cập nhật AWS managed policy nhất khi ra mắt tính năng mới hoặc khi có thao tác mới. Các service không xóa permission khỏi AWS managed policy, nên việc cập nhật policy sẽ không làm hỏng các permission hiện có của bạn.

Ngoài ra, AWS hỗ trợ managed policy cho các chức năng công việc (job function) trải rộng trên nhiều service. Ví dụ, AWS managed policy **ReadOnlyAccess** cung cấp quyền chỉ đọc (read-only) tới tất cả AWS service và resource. Khi một service ra mắt tính năng mới, AWS thêm permission chỉ đọc cho các thao tác và resource mới. Để xem danh sách và mô tả các job function policy, xem [AWS managed policies for job functions](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies_job-functions.html) trong *IAM User Guide*.

## AWS managed policy: AmazonSQSFullAccess

Bạn có thể gắn policy `AmazonSQSFullAccess` vào các danh tính Amazon SQS của bạn. Policy này cấp các permission cho phép toàn quyền truy cập (full access) tới Amazon SQS.

Để xem các permission của policy này, xem [AmazonSQSFullAccess](https://docs.aws.amazon.com/aws-managed-policy/latest/reference/AmazonSQSFullAccess.html) trong *AWS Managed Policy Reference*.

## AWS managed policy: AmazonSQSReadOnlyAccess

Bạn có thể gắn policy `AmazonSQSReadOnlyAccess` vào các danh tính Amazon SQS của bạn. Policy này cấp các permission cho phép truy cập chỉ đọc tới Amazon SQS.

Để xem các permission của policy này, xem [AmazonSQSReadOnlyAccess](https://docs.aws.amazon.com/aws-managed-policy/latest/reference/AmazonSQSReadOnlyAccess.html) trong *AWS Managed Policy Reference*.

## AWS managed policy: SQSUnlockQueuePolicy

Nếu bạn cấu hình sai queue policy của một member account khiến mọi user bị từ chối truy cập Amazon SQS queue, bạn có thể dùng AWS managed policy `SQSUnlockQueuePolicy` để mở khóa (unlock) queue.

Để biết thêm thông tin về cách xóa một queue policy cấu hình sai đang từ chối mọi principal truy cập một Amazon SQS queue, xem [Perform a privileged task on an AWS Organizations member account](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_root-user-privileged-task.html) trong *IAM User Guide*.

## Các cập nhật của Amazon SQS đối với AWS managed policy (Amazon SQS updates to AWS managed policies)

Xem chi tiết về các cập nhật đối với AWS managed policy của Amazon SQS kể từ khi service này bắt đầu theo dõi các thay đổi. Để nhận cảnh báo tự động về các thay đổi của trang này, hãy đăng ký RSS feed trên trang [Document history](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-release-notes.html) của Amazon SQS.

| Thay đổi (Change) | Mô tả (Description) | Ngày (Date) |
| --- | --- | --- |
| [SQSUnlockQueuePolicy](https://docs.aws.amazon.com/IAM/latest/UserGuide/security-iam-awsmanpol.html#security-iam-awsmanpol-SQSUnlockQueuePolicy) | Amazon SQS thêm một AWS managed policy mới tên `SQSUnlockQueuePolicy` để mở khóa queue và xóa một queue policy cấu hình sai đang từ chối mọi principal truy cập một Amazon SQS queue. | 15/11/2024 |
| [AmazonSQSReadOnlyAccess](https://console.aws.amazon.com/iam/home#policies/arn:aws:iam::aws:policy/AmazonSQSReadOnlyAccess) | Amazon SQS thêm action [`ListQueueTags`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_ListQueueTags.html), lấy tất cả tag gắn với một Amazon SQS queue được chỉ định. Action này cho phép bạn xem các cặp key-value đã được gán cho queue nhằm mục đích tổ chức hoặc metadata. Action này gắn với thao tác API `ListQueueTags`. | 20/06/2024 |
| [AmazonSQSReadOnlyAccess](https://console.aws.amazon.com/iam/home#policies/arn:aws:iam::aws:policy/AmazonSQSReadOnlyAccess) | Amazon SQS thêm một action mới cho phép bạn liệt kê các message movement task gần nhất (tối đa 10) dưới một source queue cụ thể. Action này gắn với thao tác API [`ListMessageMoveTasks`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_ListMessageMoveTasks.html). | 09/06/2023 |

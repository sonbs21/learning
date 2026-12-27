# Tổng quan về quản lý truy cập trong Amazon SQS (Overview of managing access in Amazon SQS)

> Nguồn: [Overview of managing access in Amazon SQS](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-overview-of-managing-access.html)

Mọi AWS resource đều thuộc sở hữu của một AWS account, và permission để tạo hoặc truy cập một resource được quy định bởi các permissions policy. Quản trị viên account có thể gắn permissions policy vào các IAM identity (user, group, và role), và một số service (như Amazon SQS) cũng hỗ trợ gắn permissions policy vào resource.

> **Lưu ý (Note)**
>
> Một *account administrator* (hay administrator user) là user có quyền quản trị. Để biết thêm thông tin, xem [IAM Best Practices](https://docs.aws.amazon.com/IAM/latest/UserGuide/best-practices.html) trong *IAM User Guide*.

Khi cấp permission, bạn chỉ định user nào nhận permission, resource mà họ được cấp permission, và các action cụ thể mà bạn muốn cho phép trên resource đó.

## Resource và thao tác của Amazon Simple Queue Service (Amazon Simple Queue Service resource and operations)

Trong Amazon SQS, resource duy nhất là *queue*. Trong một policy, hãy dùng Amazon Resource Name (ARN) để xác định resource mà policy áp dụng. Resource sau có một ARN duy nhất gắn với nó:

| Loại resource (Resource type) | Định dạng ARN (ARN format) |
| --- | --- |
| Queue | `arn:aws:sqs:region:account_id:queue_name` |

Sau đây là các ví dụ về định dạng ARN của queue:

- ARN của một queue tên `my_queue` ở region US East (Ohio), thuộc AWS Account 123456789012:

  ```
  arn:aws:sqs:us-east-2:123456789012:my_queue
  ```

- ARN của một queue tên `my_queue` ở mỗi region khác nhau mà Amazon SQS hỗ trợ:

  ```
  arn:aws:sqs:*:123456789012:my_queue
  ```

- ARN dùng `*` hoặc `?` làm ký tự đại diện (wildcard) cho tên queue. Trong ví dụ sau, ARN khớp với tất cả các queue có tiền tố `my_prefix_`:

  ```
  arn:aws:sqs:*:123456789012:my_prefix_*
  ```

Bạn có thể lấy giá trị ARN của một queue hiện có bằng cách gọi action [`GetQueueAttributes`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_GetQueueAttributes.html). Giá trị của attribute `QueueArn` chính là ARN của queue. Để biết thêm thông tin về ARN, xem [IAM ARNs](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_identifiers.html#identifiers-arns) trong *IAM User Guide*.

Amazon SQS cung cấp một tập các action làm việc với resource queue. Để biết thêm thông tin, xem [Amazon SQS API permissions: Actions and resource reference](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-api-permissions-reference.html).

## Hiểu về quyền sở hữu resource (Understanding resource ownership)

AWS account sở hữu các resource được tạo trong account đó, bất kể ai đã tạo ra resource. Cụ thể, chủ sở hữu resource là AWS account của *principal entity* (tức là root account, một user, hoặc một IAM role) đã xác thực request tạo resource. Các ví dụ sau minh họa cách hoạt động:

- Nếu bạn dùng credentials của root account trong AWS account để tạo một Amazon SQS queue, AWS account của bạn là chủ sở hữu của resource (trong Amazon SQS, resource là Amazon SQS queue).
- Nếu bạn tạo một user trong AWS account và cấp cho user đó permission tạo queue, user đó có thể tạo queue. Tuy nhiên, AWS account của bạn (account mà user thuộc về) sở hữu resource queue.
- Nếu bạn tạo một IAM role trong AWS account với permission tạo Amazon SQS queue, bất kỳ ai có thể assume role đó đều có thể tạo queue. AWS account của bạn (account mà role thuộc về) sở hữu resource queue.

## Quản lý truy cập tới resource (Managing access to resources)

Một *permissions policy* mô tả các permission được cấp cho các account. Phần sau giải thích các tùy chọn có sẵn để tạo permissions policy.

> **Lưu ý (Note)**
>
> Phần này thảo luận việc dùng IAM trong bối cảnh Amazon SQS. Nó không cung cấp thông tin chi tiết về service IAM. Để xem tài liệu IAM đầy đủ, xem [What is IAM?](https://docs.aws.amazon.com/IAM/latest/UserGuide/introduction.html) trong *IAM User Guide*. Để biết về cú pháp và mô tả IAM policy, xem [AWS IAM Policy Reference](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies.html) trong *IAM User Guide*.

Policy gắn vào một IAM identity được gọi là *identity-based* policy (IAM policy), và policy gắn vào một resource được gọi là *resource-based* policy.

### Identity-based policy (Identity-based policies)

Có hai cách để cấp cho user permission trên các Amazon SQS queue của bạn: dùng hệ thống policy của Amazon SQS và dùng hệ thống policy của IAM. Bạn có thể dùng một trong hai, hoặc cả hai, để gắn policy vào user hoặc role. Trong hầu hết trường hợp, bạn có thể đạt cùng kết quả với hệ thống nào cũng được. Ví dụ, bạn có thể làm như sau:

- **Gắn permission policy vào một user hoặc group trong account của bạn (Attach a permission policy to a user or a group in your account)** – Để cấp cho user permission tạo Amazon SQS queue, hãy gắn một permissions policy vào user hoặc group mà user thuộc về.
- **Gắn permission policy vào một user ở AWS account khác (Attach a permission policy to a user in another AWS account)** – Bạn có thể gắn permissions policy vào một user ở AWS account khác để cho phép họ tương tác với một Amazon SQS queue. Tuy nhiên, permission cross-account không áp dụng cho các action sau:
  - [`AddPermission`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_AddPermission.html)
  - [`CancelMessageMoveTask`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_CancelMessageMoveTask.html)
  - [`CreateQueue`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_CreateQueue.html)
  - [`DeleteQueue`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_DeleteQueue.html)
  - [`ListMessageMoveTask`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_ListMessageMoveTasks.html)
  - [`ListQueues`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_ListQueues.html)
  - [`ListQueueTags`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_ListQueueTags.html)
  - [`RemovePermission`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_RemovePermission.html)
  - [`SetQueueAttributes`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_SetQueueAttributes.html)
  - [`StartMessageMoveTask`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_StartMessageMoveTask.html)
  - [`TagQueue`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_TagQueue.html)
  - [`UntagQueue`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_UntagQueue.html)

  Để được cấp quyền cho các action này, user phải thuộc cùng AWS account sở hữu Amazon SQS queue.

  > **Ghi chú của người dịch:** tên API đúng là `ListMessageMoveTasks` (có "s"), như URL của link cho thấy.

- **Gắn permission policy vào một role (cấp permission cross-account) (Attach a permission policy to a role (grant cross-account permissions))** – Để cấp permission cross-account cho một SQS queue, bạn phải kết hợp cả IAM policy và resource-based policy:

  1. Trong **Account A** (account sở hữu queue):
     - Gắn một **resource-based policy** vào SQS queue. Policy này phải cấp tường minh các permission cần thiết (ví dụ [`SendMessage`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_SendMessage.html), [`ReceiveMessage`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_ReceiveMessage.html)) cho principal trong **Account B** (như một IAM role).

  2. Trong **Account A**, tạo một IAM role với:
     - Một **trust policy** cho phép **Account B** hoặc một AWS service assume role.

       > **Lưu ý (Note)**
       >
       > Nếu bạn muốn một AWS service (như Lambda hoặc EventBridge) assume role, hãy chỉ định service principal (ví dụ `lambda.amazonaws.com`) trong trust policy.

     - Một **identity-based policy** cấp cho role được assume các permission để tương tác với queue.

  3. Trong **Account B**, cấp permission để assume role trong **Account A**.

Bạn phải cấu hình access policy của queue để cho phép principal cross-account. Chỉ riêng IAM identity-based policy là không đủ cho truy cập cross-account tới SQS queue.

Để biết thêm thông tin về việc dùng IAM để ủy quyền (delegate) permission, xem [Access Management](https://docs.aws.amazon.com/IAM/latest/UserGuide/access.html) trong *IAM User Guide*.

Mặc dù Amazon SQS làm việc với IAM policy, nó có hạ tầng policy riêng. Bạn có thể dùng một Amazon SQS policy với một queue để chỉ định AWS Account nào có quyền truy cập queue. Bạn có thể chỉ định loại truy cập và condition (ví dụ, một condition cấp permission dùng `SendMessage`, `ReceiveMessage` nếu request được thực hiện trước ngày 31 tháng 12 năm 2010). Các action cụ thể mà bạn có thể cấp permission là một tập con của toàn bộ danh sách action của Amazon SQS. Khi bạn viết một Amazon SQS policy và chỉ định `*` để "cho phép tất cả action của Amazon SQS", điều đó có nghĩa là user có thể thực hiện mọi action trong tập con này.

Sơ đồ sau minh họa khái niệm của một Amazon SQS policy cơ bản bao trùm tập con action. Policy dành cho `queue_xyz`, và nó cấp cho AWS Account 1 và AWS Account 2 permission dùng bất kỳ action nào được cho phép với queue được chỉ định.

> **Lưu ý (Note)**
>
> Resource trong policy được chỉ định là `123456789012/queue_xyz`, trong đó `123456789012` là AWS Account ID của account sở hữu queue.

![Một Amazon SQS policy bao trùm tập con action](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/images/SQS_BasicPolicy.png)

Với sự ra đời của IAM và các khái niệm *User* và *Amazon Resource Name (ARN)*, một vài điều đã thay đổi về SQS policy. Sơ đồ và bảng sau mô tả các thay đổi.

![IAM và Amazon Resource Name được thêm vào Amazon SQS policy.](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/images/SQS_PolicyWithNewFeatures.png)

1. Để biết thông tin về việc cấp permission cho user ở các account khác nhau, xem [Tutorial: Delegate Access Across AWS Accounts Using IAM Roles](https://docs.aws.amazon.com/IAM/latest/UserGuide/tutorial_cross-account-with-roles.html) trong *IAM User Guide*.
2. Tập con action được bao gồm trong `*` đã được mở rộng. Để xem danh sách action được cho phép, xem [Amazon SQS API permissions: Actions and resource reference](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-api-permissions-reference.html).
3. Bạn có thể chỉ định resource bằng Amazon Resource Name (ARN), cách tiêu chuẩn để chỉ định resource trong IAM policy. Để biết về định dạng ARN của Amazon SQS queue, xem [Amazon Simple Queue Service resource and operations](#resource-và-thao-tác-của-amazon-simple-queue-service-amazon-simple-queue-service-resource-and-operations).

Ví dụ, theo Amazon SQS policy trong sơ đồ trên, bất kỳ ai sở hữu security credentials của AWS Account 1 hoặc AWS Account 2 đều có thể truy cập `queue_xyz`. Ngoài ra, các User Bob và Susan trong chính AWS Account của bạn (với ID `123456789012`) có thể truy cập queue.

Trước khi có IAM, Amazon SQS tự động cấp cho người tạo queue toàn quyền kiểm soát queue (tức là quyền truy cập tới mọi action Amazon SQS có thể có trên queue đó). Điều này không còn đúng nữa, trừ khi người tạo dùng AWS security credentials. Bất kỳ user nào có permission tạo queue cũng phải có permission dùng các action Amazon SQS khác thì mới làm được gì với các queue đã tạo.

Sau đây là một policy ví dụ cho phép user dùng tất cả action của Amazon SQS, nhưng chỉ với các queue có tên bắt đầu bằng chuỗi ký tự `bob_queue_`.

```json
{
   "Version":"2012-10-17",
   "Statement": [{
      "Effect": "Allow",
      "Action": "sqs:*",
      "Resource": "arn:aws:sqs:*:123456789012:bob_queue_*"
   }]
}
```

Để biết thêm thông tin, xem [Using policies with Amazon SQS](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-using-identity-based-policies.html), và [Identities (Users, Groups, and Roles)](https://docs.aws.amazon.com/IAM/latest/UserGuide/id.html) trong *IAM User Guide*.

## Chỉ định các element của policy: Action, effect, resource và principal (Specifying policy elements: Actions, effects, resources, and principals)

Với mỗi [resource của Amazon Simple Queue Service](#resource-và-thao-tác-của-amazon-simple-queue-service-amazon-simple-queue-service-resource-and-operations), service định nghĩa một tập các [action](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_Operations.html). Để cấp permission cho các action này, Amazon SQS định nghĩa một tập action mà bạn có thể chỉ định trong policy.

> **Lưu ý (Note)**
>
> Việc thực hiện một action có thể cần permission cho nhiều hơn một action. Khi cấp permission cho các action cụ thể, bạn cũng xác định resource mà các action được cho phép hoặc bị từ chối.

Sau đây là các element cơ bản nhất của policy:

- **Resource** – Trong policy, bạn dùng Amazon Resource Name (ARN) để xác định resource mà policy áp dụng.
- **Action** – Bạn dùng các từ khóa action để xác định các action trên resource mà bạn muốn cho phép hoặc từ chối. Ví dụ, permission `sqs:CreateQueue` cho phép user thực hiện action `CreateQueue` của Amazon Simple Queue Service.
- **Effect** – Bạn chỉ định effect (hiệu lực) khi user yêu cầu action cụ thể — có thể là allow (cho phép) hoặc deny (từ chối). Nếu bạn không cấp quyền truy cập tường minh vào một resource, truy cập sẽ bị từ chối ngầm (implicitly denied). Bạn cũng có thể từ chối tường minh truy cập vào một resource, việc mà bạn có thể làm để đảm bảo user không thể truy cập nó, kể cả khi một policy khác cấp quyền truy cập.
- **Principal** – Trong identity-based policy (IAM policy), user mà policy được gắn vào là principal ngầm định (implicit principal). Với resource-based policy, bạn chỉ định user, account, service, hoặc thực thể khác mà bạn muốn nhận permission (chỉ áp dụng cho resource-based policy).

Để tìm hiểu thêm về cú pháp và mô tả của Amazon SQS policy, xem [AWS IAM Policy Reference](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies.html) trong *IAM User Guide*.

Để xem bảng tất cả các action của Amazon Simple Queue Service và các resource mà chúng áp dụng, xem [Amazon SQS API permissions: Actions and resource reference](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-api-permissions-reference.html).

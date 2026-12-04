# Ví dụ identity-based policy cho Amazon SQS (Identity-based policy examples for Amazon SQS)

> Nguồn: [Identity-based policy examples for Amazon SQS](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-basic-examples-of-iam-policies.html)

Theo mặc định, user và role không có permission tạo hoặc sửa các resource Amazon SQS. Để cấp cho user permission thực hiện action trên các resource họ cần, quản trị viên IAM có thể tạo IAM policy.

Để tìm hiểu cách tạo một IAM identity-based policy bằng các tài liệu JSON policy ví dụ này, xem [Create IAM policies (console)](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies_create-console.html) trong *IAM User Guide*.

Để biết chi tiết về các action và loại resource được Amazon SQS định nghĩa, bao gồm định dạng ARN của từng loại resource, xem [Actions, Resources, and Condition Keys for Amazon Simple Queue Service](https://docs.aws.amazon.com/IAM/latest/UserGuide/list_amazonsqs.html) trong *Service Authorization Reference*.

> **Lưu ý (Note)**
>
> Khi bạn cấu hình lifecycle hook cho Amazon EC2 Auto Scaling, bạn không cần viết policy để gửi message tới Amazon SQS queue. Để biết thêm thông tin, xem [Amazon EC2 Auto Scaling Lifecycle Hooks](https://docs.aws.amazon.com/autoscaling/ec2/userguide/lifecycle-hooks.html) trong *Amazon EC2 User Guide*.

## Best practice cho policy (Policy best practices)

Identity-based policy quyết định ai đó có thể tạo, truy cập, hoặc xóa các resource Amazon SQS trong account của bạn hay không. Các action này có thể phát sinh chi phí cho AWS account của bạn. Khi tạo hoặc sửa identity-based policy, hãy làm theo các hướng dẫn và khuyến nghị sau:

- **Bắt đầu với AWS managed policy và tiến dần tới permission tối thiểu (least-privilege)** – Để bắt đầu cấp permission cho user và workload, hãy dùng các *AWS managed policy* cấp permission cho nhiều trường hợp sử dụng phổ biến. Chúng có sẵn trong AWS account của bạn. Chúng tôi khuyến nghị bạn thu hẹp permission hơn nữa bằng cách định nghĩa các AWS customer managed policy riêng cho trường hợp sử dụng của bạn. Để biết thêm thông tin, xem [AWS managed policies](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies_managed-vs-inline.html#aws-managed-policies) hoặc [AWS managed policies for job functions](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies_job-functions.html) trong *IAM User Guide*.
- **Áp dụng permission tối thiểu (Apply least-privilege permissions)** – Khi đặt permission bằng IAM policy, chỉ cấp những permission cần thiết để thực hiện một tác vụ. Bạn làm điều này bằng cách định nghĩa các action có thể thực hiện trên các resource cụ thể dưới các condition cụ thể, còn gọi là *least-privilege permissions*. Để biết thêm thông tin về việc dùng IAM để áp dụng permission, xem [Policies and permissions in IAM](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies.html) trong *IAM User Guide*.
- **Dùng condition trong IAM policy để giới hạn truy cập hơn nữa (Use conditions in IAM policies to further restrict access)** – Bạn có thể thêm condition vào policy để giới hạn truy cập tới action và resource. Ví dụ, bạn có thể viết một policy condition chỉ định rằng mọi request phải được gửi bằng SSL. Bạn cũng có thể dùng condition để cấp quyền truy cập các action của service nếu chúng được dùng thông qua một AWS service cụ thể, như CloudFormation. Để biết thêm thông tin, xem [IAM JSON policy elements: Condition](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_elements_condition.html) trong *IAM User Guide*.
- **Dùng IAM Access Analyzer để kiểm tra IAM policy, đảm bảo permission an toàn và hoạt động đúng (Use IAM Access Analyzer to validate your IAM policies to ensure secure and functional permissions)** – IAM Access Analyzer kiểm tra các policy mới và hiện có để đảm bảo policy tuân theo ngôn ngữ IAM policy (JSON) và các best practice của IAM. IAM Access Analyzer cung cấp hơn 100 bước kiểm tra policy và các khuyến nghị có thể thực hiện để giúp bạn viết policy an toàn và hoạt động đúng. Để biết thêm thông tin, xem [Validate policies with IAM Access Analyzer](https://docs.aws.amazon.com/IAM/latest/UserGuide/access-analyzer-policy-validation.html) trong *IAM User Guide*.
- **Yêu cầu xác thực đa yếu tố (Require multi-factor authentication – MFA)** – Nếu bạn có kịch bản cần IAM user hoặc root user trong AWS account, hãy bật MFA để tăng cường bảo mật. Để yêu cầu MFA khi gọi các thao tác API, hãy thêm MFA condition vào policy. Để biết thêm thông tin, xem [Secure API access with MFA](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_credentials_mfa_configure-api-require.html) trong *IAM User Guide*.

Để biết thêm thông tin về các best practice trong IAM, xem [Security best practices in IAM](https://docs.aws.amazon.com/IAM/latest/UserGuide/best-practices.html) trong *IAM User Guide*.

## Dùng Amazon SQS console (Using the Amazon SQS console)

Để truy cập Amazon Simple Queue Service console, bạn phải có một tập permission tối thiểu. Các permission này phải cho phép bạn liệt kê và xem chi tiết về các resource Amazon SQS trong AWS account. Nếu bạn tạo một identity-based policy hạn chế hơn mức permission tối thiểu cần thiết, console sẽ không hoạt động như mong đợi đối với các entity (user hoặc role) có policy đó.

Bạn không cần cấp permission tối thiểu cho console đối với các user chỉ gọi AWS CLI hoặc AWS API. Thay vào đó, chỉ cho phép truy cập các action khớp với thao tác API mà họ đang cố thực hiện.

Để đảm bảo user và role vẫn dùng được Amazon SQS console, hãy gắn thêm AWS managed policy `AmazonSQSReadOnlyAccess` của Amazon SQS vào các entity. Để biết thêm thông tin, xem [Adding permissions to a user](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_users_change-permissions.html#users_change_permissions-add-console) trong *IAM User Guide*.

## Cho phép user xem permission của chính họ (Allow users to view their own permissions)

Ví dụ này cho thấy cách bạn có thể tạo một policy cho phép IAM user xem các inline policy và managed policy được gắn vào danh tính user của họ. Policy này bao gồm permission để thực hiện action này trên console hoặc bằng chương trình qua AWS CLI hoặc AWS API.

```json
{
    "Version": "2012-10-17",
    "Statement": [
        {
            "Sid": "ViewOwnUserInfo",
            "Effect": "Allow",
            "Action": [
                "iam:GetUserPolicy",
                "iam:ListGroupsForUser",
                "iam:ListAttachedUserPolicies",
                "iam:ListUserPolicies",
                "iam:GetUser"
            ],
            "Resource": ["arn:aws:iam::*:user/${aws:username}"]
        },
        {
            "Sid": "NavigateInConsole",
            "Effect": "Allow",
            "Action": [
                "iam:GetGroupPolicy",
                "iam:GetPolicyVersion",
                "iam:GetPolicy",
                "iam:ListAttachedGroupPolicies",
                "iam:ListGroupPolicies",
                "iam:ListPolicyVersions",
                "iam:ListPolicies",
                "iam:ListUsers"
            ],
            "Resource": "*"
        }
    ]
}
```

## Cho phép một user tạo queue (Allow a user to create queues)

Trong ví dụ sau, chúng ta tạo một policy cho Bob cho phép anh ấy truy cập mọi action của Amazon SQS, nhưng chỉ với các queue có tên bắt đầu bằng chuỗi ký tự `alice_queue_`.

Amazon SQS không tự động cấp cho người tạo queue permission dùng queue đó. Do đó, chúng ta phải cấp tường minh cho Bob permission dùng mọi action của Amazon SQS, ngoài action `CreateQueue`, trong IAM policy.

```json
{
   "Version":"2012-10-17",
   "Statement": [{
      "Effect": "Allow",
      "Action": "sqs:*",
      "Resource": "arn:aws:sqs:*:123456789012:alice_queue_*"
   }]
}
```

> **Ghi chú của người dịch:** policy dành cho Bob nhưng lại dùng tiền tố `alice_queue_` — giữ nguyên như bản gốc; ở trang [Overview of managing access](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-overview-of-managing-access.html) ví dụ tương tự dùng `bob_queue_`. Tiền tố là gì không quan trọng, miễn khớp với tên queue thật.

## Cho phép developer ghi message vào một queue dùng chung (Allow developers to write messages to a shared queue)

Trong ví dụ sau, chúng ta tạo một group cho developer và gắn một policy cho phép group dùng action `SendMessage` của Amazon SQS, nhưng chỉ với queue thuộc AWS account được chỉ định và có tên `MyCompanyQueue`.

```json
{
   "Version":"2012-10-17",
   "Statement": [{
      "Effect": "Allow",
      "Action": "sqs:SendMessage",
      "Resource": "arn:aws:sqs:*:123456789012:MyCompanyQueue"
   }]
}
```

Bạn có thể dùng `*` thay cho `SendMessage` để cấp các action sau cho một principal trên queue dùng chung: `ChangeMessageVisibility`, `DeleteMessage`, `GetQueueAttributes`, `GetQueueUrl`, `ReceiveMessage`, và `SendMessage`.

> **Lưu ý (Note)**
>
> Mặc dù `*` bao gồm quyền truy cập được cung cấp bởi các loại permission khác, Amazon SQS xem xét các permission một cách riêng biệt. Ví dụ, có thể cấp cả permission `*` lẫn `SendMessage` cho một user, mặc dù `*` đã bao gồm quyền truy cập do `SendMessage` cung cấp.
>
> Khái niệm này cũng áp dụng khi bạn xóa một permission. Nếu một principal chỉ có permission `*`, việc yêu cầu xóa permission `SendMessage` *không* khiến principal còn lại permission "*mọi thứ trừ* SendMessage". Thay vào đó, request không có tác dụng, vì principal không sở hữu permission `SendMessage` tường minh. Để principal chỉ còn permission `ReceiveMessage`, trước tiên hãy thêm permission `ReceiveMessage` rồi xóa permission `*`.

## Cho phép manager lấy kích thước tổng quát của queue (Allow managers to get the general size of queues)

Trong ví dụ sau, chúng ta tạo một group cho manager và gắn một policy cho phép group dùng action `GetQueueAttributes` của Amazon SQS với tất cả các queue thuộc AWS account được chỉ định.

```json
{
   "Version":"2012-10-17",
   "Statement": [{
      "Effect": "Allow",
      "Action": "sqs:GetQueueAttributes",
      "Resource": "*"
   }]
}
```

## Cho phép một đối tác gửi message tới một queue cụ thể (Allow a partner to send messages to a specific queue)

Bạn có thể thực hiện tác vụ này bằng Amazon SQS policy hoặc IAM policy. Nếu đối tác của bạn có AWS account, dùng Amazon SQS policy có thể dễ hơn. Tuy nhiên, bất kỳ user nào trong công ty đối tác sở hữu AWS security credentials đều có thể gửi message tới queue. Nếu bạn muốn giới hạn truy cập cho một user hoặc ứng dụng cụ thể, bạn phải coi đối tác như một user trong chính công ty bạn và dùng IAM policy thay vì Amazon SQS policy.

Ví dụ này thực hiện các action sau:

1. Tạo một group tên WidgetCo để đại diện cho công ty đối tác.
2. Tạo một user cho user hoặc ứng dụng cụ thể ở công ty đối tác cần quyền truy cập.
3. Thêm user vào group.
4. Gắn một policy chỉ cấp cho group quyền truy cập action `SendMessage`, và chỉ cho queue tên `WidgetPartnerQueue`.

```json
{
   "Version":"2012-10-17",
   "Statement": [{
         "Effect": "Allow",
         "Action": "sqs:SendMessage",
         "Resource": "arn:aws:sqs:*:123456789012:WidgetPartnerQueue"
   }]
}
```

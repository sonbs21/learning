# Xử lý lỗi access denied trong Amazon SQS (Troubleshoot an access denied error in Amazon SQS)

> Nguồn: [Troubleshoot an access denied error in Amazon SQS](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/troubleshooting-access-denied.html)

Các chủ đề sau đề cập đến những nguyên nhân phổ biến nhất gây ra lỗi `AccessDenied` hoặc `AccessDeniedException` khi gọi Amazon SQS API. Để biết thêm thông tin về cách xử lý các lỗi này, xem [How do I troubleshoot "AccessDenied" or "AccessDeniedException" errors on Amazon SQS API calls?](https://repost.aws/knowledge-center/sqs-accessdenied-errors) trong *AWS Knowledge Center Guide*.

**Ví dụ thông báo lỗi (Error message examples):**

```
An error occurred (AccessDenied) when calling the SendMessage operation: Access to
        the resource https://sqs.us-east-1.amazonaws.com/ is denied.
```

**- hoặc -**

```
An error occurred (KMS.AccessDeniedException) when calling the SendMessage
        operation: User: arn:aws:iam::xxxxx:user/xxxx is not authorized to perform:
        kms:GenerateDataKey on resource: arn:aws:kms:us-east-1:xxxx:key/xxxx with an explicit
        deny.
```

## Amazon SQS queue policy và IAM policy (Amazon SQS queue policy and IAM policy)

Để kiểm tra xem bên gửi request (requester) có đủ permission để thực hiện một thao tác Amazon SQS hay không, hãy làm như sau:

- Xác định IAM principal đang thực hiện lời gọi Amazon SQS API. Nếu IAM principal thuộc cùng account, thì hoặc Amazon SQS queue policy, hoặc AWS Identity and Access Management (IAM) policy phải chứa permission cho phép (allow) tường minh quyền truy cập cho action đó.
- Nếu principal là một IAM entity:
  - Bạn có thể xác định IAM user hoặc role của mình bằng cách xem góc trên bên phải của AWS Management Console, hoặc dùng lệnh [`aws sts get-caller-identity`](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/sts/get-caller-identity.html).
  - Kiểm tra các IAM policy liên quan đến IAM user hoặc role. Bạn có thể dùng một trong các cách sau:
    - Kiểm thử IAM policy bằng [IAM Policy Simulator](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies_testing-policies.html).
    - Xem lại các [loại IAM policy (IAM policy types)](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies.html#access_policy-types) khác nhau.
  - Nếu cần, chỉnh sửa [IAM user policy](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies_manage-edit.html) của bạn.
  - Kiểm tra queue policy và [chỉnh sửa](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-configure-add-permissions.html) nếu cần.
- Nếu principal là một AWS service, thì Amazon SQS queue policy phải cho phép truy cập một cách tường minh.
- Nếu principal là một cross-account principal (principal thuộc account khác), thì cả Amazon SQS queue policy lẫn IAM policy đều phải cho phép truy cập một cách tường minh.
- Nếu policy dùng condition element, hãy kiểm tra xem condition đó có đang giới hạn quyền truy cập hay không.

> **Quan trọng (Important)**
>
> Một explicit deny (từ chối tường minh) trong bất kỳ policy nào cũng sẽ ghi đè (override) một explicit allow. Đây là một số ví dụ cơ bản về [Amazon SQS policy](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-basic-examples-of-sqs-policies.html).

## Permission của AWS Key Management Service (AWS Key Management Service permissions)

Nếu Amazon SQS queue của bạn bật [mã hóa phía server (server-side encryption – SSE)](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-server-side-encryption.html) với một customer managed AWS KMS key, thì phải cấp permission cho cả producer lẫn consumer. Để xác nhận một queue có được mã hóa hay không, bạn có thể dùng attribute `KmsMasterKeyId` của API [`GetQueueAttributes`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_GetQueueAttributes.html), hoặc xem trong queue console ở mục **Encryption**.

- Các [permission cần thiết cho producer](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-key-management.html#send-to-encrypted-queue):

  ```json
  {
  "Effect": "Allow",
  "Action": [
      "kms:Decrypt",
      "kms:GenerateDataKey"
  ],
  "Resource": "<Key ARN>"
  }
  ```

- Các [permission cần thiết cho consumer](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-key-management.html#receive-from-encrypted-queue):

  ```json
  {
  "Effect": "Allow",
  "Action": [
      "kms:Decrypt"
  ],
  "Resource": "<Key ARN>"
  }
  ```

- Các permission cần thiết cho [truy cập cross-account (cross-account access)](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-key-management.html):

  ```json
  {
  "Effect": "Allow",
  "Action": [         
      "kms:DescribeKey",
      "kms:Decrypt",
      "kms:ReEncrypt",
      "kms:GenerateDataKey"
  ],
  "Resource": "<Key ARN>"
  }
  ```

Chọn một trong các tùy chọn sau để bật mã hóa cho một Amazon SQS queue:

- [SSE-Amazon SQS](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-server-side-encryption.html) (Encryption key được tạo và quản lý bởi service Amazon SQS.)
- [AWS managed default key](https://docs.aws.amazon.com/kms/latest/developerguide/concepts.html#aws-managed-cmk) (alias/aws/sqs)
- [Customer managed key](https://docs.aws.amazon.com/kms/latest/developerguide/concepts.html#customer-cmk)

Tuy nhiên, nếu bạn dùng một [KMS key](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-key-management.html) do AWS quản lý (AWS-managed), bạn không thể sửa key policy mặc định. Vì vậy, để cấp quyền truy cập cho các service khác và cho cross-account, hãy dùng customer managed key. Làm như vậy cho phép bạn chỉnh sửa key policy.

## VPC endpoint policy

Nếu bạn truy cập [Amazon SQS thông qua một Amazon Virtual Private Cloud (Amazon VPC) endpoint](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-internetwork-traffic-privacy.html#sqs-vpc-endpoints), thì Amazon SQS VPC endpoint policy phải cho phép truy cập. Bạn có thể tạo một policy cho các Amazon VPC endpoint dành cho Amazon SQS, trong đó bạn chỉ định:

1. Principal có thể thực hiện các action.
2. Các action có thể được thực hiện.
3. Các resource mà action có thể được thực hiện trên đó.

Trong ví dụ sau, VPC endpoint policy chỉ định rằng IAM user *MyUser* được phép gửi message tới Amazon SQS queue *MyQueue*. Các action, IAM user và Amazon SQS resource khác đều bị từ chối truy cập qua VPC endpoint.

```json
{
   "Statement": [{
      "Action": ["sqs:SendMessage"],
      "Effect": "Allow",
      "Resource": "arn:aws:sqs:us-east-2:123456789012:MyQueue",
      "Principal": {
        "AWS": "arn:aws:iam:123456789012:user/MyUser"
      }
   }]
}
```

> **Ghi chú của người dịch:** ARN của IAM user trong ví dụ gốc thiếu một dấu `:`. Định dạng đúng là `arn:aws:iam::123456789012:user/MyUser` (IAM là service toàn cục nên phần region để trống, tạo thành `::`).

## Service control policy của Organization (Organization service control policy)

Nếu AWS account của bạn thuộc một organization, các AWS Organizations policy có thể chặn bạn truy cập các Amazon SQS queue. Theo mặc định, AWS Organizations policy không chặn bất kỳ request nào tới Amazon SQS. Tuy nhiên, hãy đảm bảo các AWS Organizations policy của bạn không bị cấu hình để chặn truy cập tới Amazon SQS queue. Để xem hướng dẫn kiểm tra các AWS Organizations policy, xem [Listing all policies](https://docs.aws.amazon.com/organizations/latest/userguide/orgs_manage_policies_info-operations.html#list-all-pols-in-org) trong *AWS Organizations User Guide*.

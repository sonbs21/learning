# Quản lý truy cập cho Amazon SQS queue được mã hóa bằng các policy least privilege (Access management for encrypted Amazon SQS queues with least privilege policies)

> Nguồn: [Access management for encrypted Amazon SQS queues with least privilege policies](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-least-privilege-policy.html)

Bạn có thể dùng Amazon SQS để trao đổi dữ liệu nhạy cảm giữa các ứng dụng bằng mã hóa phía server (SSE) tích hợp với [AWS Key Management Service (KMS)](https://docs.aws.amazon.com/kms/latest/developerguide/overview.html). Với sự tích hợp giữa Amazon SQS và AWS KMS, bạn có thể quản lý tập trung các key bảo vệ Amazon SQS, cũng như các key bảo vệ các AWS resource khác.

Nhiều AWS service có thể đóng vai trò event source gửi event tới Amazon SQS. Để cho phép một event source truy cập Amazon SQS queue được mã hóa, bạn cần cấu hình queue với một AWS KMS key [do khách hàng quản lý (customer-managed)](https://docs.aws.amazon.com/kms/latest/developerguide/concepts.html#customer-cmk). Sau đó, dùng key policy để cho phép service dùng các AWS KMS API method cần thiết. Service cũng cần permission để xác thực truy cập, nhằm cho phép gửi event vào queue. Bạn có thể đạt được điều này bằng một Amazon SQS policy — một resource-based policy mà bạn có thể dùng để kiểm soát truy cập tới Amazon SQS queue và dữ liệu của nó.

Các phần sau cung cấp thông tin về cách kiểm soát truy cập tới Amazon SQS queue được mã hóa thông qua Amazon SQS policy và AWS KMS key policy. Các policy trong guide này sẽ giúp bạn đạt được [least privilege (quyền tối thiểu)](https://docs.aws.amazon.com/IAM/latest/UserGuide/best-practices.html#grant-least-privilege).

Guide này cũng mô tả cách resource-based policy giải quyết [vấn đề confused-deputy (confused-deputy problem)](https://docs.aws.amazon.com/IAM/latest/UserGuide/confused-deputy.html) bằng cách dùng các global IAM condition context key [`aws:SourceArn`](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_condition-keys.html#condition-keys-sourcearn), [`aws:SourceAccount`](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_condition-keys.html#condition-keys-sourceaccount), và [`aws:PrincipalOrgID`](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_condition-keys.html#condition-keys-principalorgid).

**Các chủ đề (Topics)**

- [Tổng quan (Overview)](#tổng-quan-overview)
- [Key policy least privilege cho Amazon SQS](#key-policy-least-privilege-cho-amazon-sqs-least-privilege-key-policy-for-amazon-sqs)
- [Các policy statement của Amazon SQS cho dead-letter queue](#các-policy-statement-của-amazon-sqs-cho-dead-letter-queue-amazon-sqs-policy-statements-for-the-dead-letter-queue)
- [Ngăn chặn vấn đề confused deputy giữa các service](#ngăn-chặn-vấn-đề-confused-deputy-giữa-các-service-prevent-the-cross-service-confused-deputy-problem)
- [Dùng IAM Access Analyzer để rà soát truy cập cross-account](#dùng-iam-access-analyzer-để-rà-soát-truy-cập-cross-account-use-iam-access-analyzer-to-review-cross-account-access)

> **Ghi chú của người dịch (áp dụng cho cả trang):** bản gốc nhiều lần ghi "thay `<SQS queue ARN>` bằng ARN của IAM role dùng để triển khai Amazon SQS queue". Đó là lỗi diễn đạt: `<SQS queue ARN>` phải được thay bằng **ARN của chính queue** (dạng `arn:aws:sqs:region:account-id:queue-name`), không phải ARN của IAM role. Ngoài ra, tên placeholder cho role của consumer không thống nhất (`<consumer's runtime role ARN>`, `<consumer's execution role ARN>`, `<consumer's IAM runtime role ARN>`…) — tất cả đều chỉ cùng một thứ: ARN của IAM role mà consumer chạy dưới quyền.

## Tổng quan (Overview)

Trong chủ đề này, chúng tôi sẽ hướng dẫn bạn qua một trường hợp sử dụng phổ biến để minh họa cách xây dựng key policy và Amazon SQS queue policy. Trường hợp sử dụng này được thể hiện trong hình sau.

![Publish các Amazon SNS message tới Amazon SQS.](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/images/sqs-least-privilege.png)

Trong ví dụ này, message producer là một [Amazon Simple Notification Service (SNS)](https://docs.aws.amazon.com/sns/latest/dg/welcome.html) topic, được cấu hình để fanout (phát tán) message tới Amazon SQS queue được mã hóa của bạn. Message consumer là một compute service, như một [AWS Lambda](https://docs.aws.amazon.com/lambda/latest/dg/welcome.html) function, một [Amazon Elastic Compute Cloud (EC2)](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/concepts.html) instance, hoặc một [AWS Fargate](https://docs.aws.amazon.com/AmazonECS/latest/developerguide/AWS_Fargate.html) container. Amazon SQS queue của bạn sau đó được cấu hình để gửi các message thất bại tới một [Dead-letter Queue (DLQ)](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-dead-letter-queues.html). Điều này hữu ích để debug ứng dụng hoặc hệ thống messaging, vì DLQ cho phép bạn cô lập các message chưa được tiêu thụ để xác định vì sao chúng xử lý không thành công. Trong giải pháp được định nghĩa ở chủ đề này, một compute service như Lambda function được dùng để xử lý các message lưu trong Amazon SQS queue. Nếu message consumer nằm trong một virtual private cloud (VPC), policy statement [`DenyReceivingIfNotThroughVPCE`](#tùy-chọn-giới-hạn-việc-nhận-message-qua-một-vpc-endpoint-cụ-thể-optional-restrict-message-reception-to-a-specific-vpc-endpoint) có trong guide này cho phép bạn giới hạn việc nhận message chỉ từ VPC cụ thể đó.

> **Lưu ý (Note)**
>
> Guide này chỉ chứa các IAM permission cần thiết dưới dạng policy statement. Để xây dựng policy, bạn cần thêm các statement vào Amazon SQS policy hoặc AWS KMS key policy. Guide này không hướng dẫn cách tạo Amazon SQS queue hay AWS KMS key. Để xem hướng dẫn tạo các resource này, xem [Creating an Amazon SQS queue](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/creating-sqs-standard-queues.html#step-create-standard-queue) và [Creating keys](https://docs.aws.amazon.com/kms/latest/developerguide/create-keys.html).
>
> Amazon SQS policy được định nghĩa trong guide này không hỗ trợ redrive message trực tiếp tới cùng queue hoặc một Amazon SQS queue khác.

## Key policy least privilege cho Amazon SQS (Least privilege key policy for Amazon SQS)

Trong phần này, chúng tôi mô tả các permission least privilege cần thiết trong AWS KMS cho customer-managed key mà bạn dùng để mã hóa Amazon SQS queue. Với các permission này, bạn có thể giới hạn truy cập chỉ cho các entity dự định trong khi vẫn áp dụng least privilege. Key policy phải gồm các policy statement sau, được mô tả chi tiết bên dưới:

- [Cấp quyền quản trị cho AWS KMS key](#cấp-quyền-quản-trị-cho-aws-kms-key-grant-administrator-permissions-to-the-aws-kms-key)
- [Cấp quyền chỉ đọc tới metadata của key](#cấp-quyền-chỉ-đọc-tới-metadata-của-key-grant-read-only-access-to-the-key-metadata)
- [Cấp permission KMS cho Amazon SNS để publish message tới queue](#cấp-permission-kms-cho-amazon-sns-để-publish-message-tới-queue-grant-amazon-sns-kms-permissions-to-amazon-sns-to-publish-messages-to-the-queue)
- [Cho phép consumer giải mã message từ queue](#cho-phép-consumer-giải-mã-message-từ-queue-allow-consumers-to-decrypt-messages-from-the-queue)

### Cấp quyền quản trị cho AWS KMS key (Grant administrator permissions to the AWS KMS key)

Để tạo một AWS KMS key, bạn cần cấp quyền quản trị AWS KMS cho IAM role mà bạn dùng để triển khai (deploy) AWS KMS key. Các quyền quản trị này được định nghĩa trong policy statement `AllowKeyAdminPermissions` sau. Khi thêm statement này vào AWS KMS key policy, hãy nhớ thay `<admin-role ARN>` bằng Amazon Resource Name (ARN) của IAM role dùng để triển khai AWS KMS key, quản lý AWS KMS key, hoặc cả hai. Đây có thể là IAM role của deployment pipeline, hoặc [role quản trị cho organization của bạn](https://docs.aws.amazon.com/organizations/latest/userguide/orgs_manage_accounts_access.html) trong [AWS Organizations](https://aws.amazon.com/organizations/).

```json
{
  "Sid": "AllowKeyAdminPermissions",
  "Effect": "Allow",
  "Principal": {
    "AWS": [
      "<admin-role ARN>"
    ]
  },
  "Action": [
    "kms:Create*",
    "kms:Describe*",
    "kms:Enable*",
    "kms:List*",
    "kms:Put*",
    "kms:Update*",
    "kms:Revoke*",
    "kms:Disable*",
    "kms:Get*",
    "kms:Delete*",
    "kms:TagResource",
    "kms:UntagResource",
    "kms:ScheduleKeyDeletion",
    "kms:CancelKeyDeletion"
  ],
  "Resource": "*"
}
```

> **Lưu ý (Note)**
>
> Trong một AWS KMS key policy, giá trị của element `Resource` cần là `*`, nghĩa là "AWS KMS key này". Dấu sao (`*`) xác định AWS KMS key mà key policy được gắn vào.

### Cấp quyền chỉ đọc tới metadata của key (Grant read-only access to the key metadata)

Để cấp cho các IAM role khác quyền chỉ đọc tới metadata của key, hãy thêm statement `AllowReadAccessToKeyMetaData` vào key policy. Ví dụ, statement sau cho phép bạn liệt kê tất cả AWS KMS key trong account cho mục đích kiểm tra (audit). Statement này cấp cho AWS root user quyền chỉ đọc tới metadata của key. Do đó, bất kỳ IAM principal nào trong account đều có thể truy cập metadata của key khi identity-based policy của họ có các permission được liệt kê trong statement sau: `kms:Describe*`, `kms:Get*`, và `kms:List*`. Hãy nhớ thay `<account-ID>` bằng thông tin của bạn.

```json
{
  "Sid": "AllowReadAcesssToKeyMetaData",
  "Effect": "Allow",
  "Principal": {
    "AWS": [
      "arn:aws:iam::<accountID>:root"
    ]
  },
  "Action": [
    "kms:Describe*",
    "kms:Get*",
    "kms:List*"
  ],
  "Resource": "*"
}
```

> **Ghi chú của người dịch:** `Sid` trong code gốc viết sai chính tả (`Acesss`). `Sid` chỉ là nhãn nên không ảnh hưởng tới hoạt động, nhưng bạn nên sửa thành `AllowReadAccessToKeyMetaData` cho khớp với văn bản.

### Cấp permission KMS cho Amazon SNS để publish message tới queue (Grant Amazon SNS KMS permissions to Amazon SNS to publish messages to the queue)

Để cho phép Amazon SNS topic publish message tới Amazon SQS queue được mã hóa, hãy thêm policy statement `AllowSNSToSendToSQS` vào key policy. Statement này cấp cho Amazon SNS permission dùng AWS KMS key để publish tới Amazon SQS queue. Hãy nhớ thay `<account-ID>` bằng thông tin của bạn.

> **Lưu ý (Note)**
>
> `Condition` trong statement giới hạn truy cập chỉ cho service Amazon SNS trong cùng AWS account.

```json
{
  "Sid": "AllowSNSToSendToSQS",
  "Effect": "Allow",
  "Principal": {
    "Service": [
      "sns.amazonaws.com"
    ]
  },
  "Action": [
    "kms:Decrypt",
    "kms:GenerateDataKey"
  ],
  "Resource": "*",
  "Condition": {
    "StringEquals": {
      "aws:SourceAccount": "<account-id>"
    }
  }
}
```

### Cho phép consumer giải mã message từ queue (Allow consumers to decrypt messages from the queue)

Statement `AllowConsumersToReceiveFromTheQueue` sau cấp cho message consumer của Amazon SQS các permission cần thiết để giải mã message nhận được từ Amazon SQS queue được mã hóa. Khi gắn policy statement, hãy thay `<consumer's runtime role ARN>` bằng ARN của IAM runtime role của message consumer.

```json
{
  "Sid": "AllowConsumersToReceiveFromTheQueue",
  "Effect": "Allow",
  "Principal": {
    "AWS": [
      "<consumer's execution role ARN>"
    ]
  },
  "Action": [
    "kms:Decrypt"
  ],
  "Resource": "*"
}
```

### Amazon SQS policy least privilege (Least privilege Amazon SQS policy)

Phần này hướng dẫn bạn qua các Amazon SQS queue policy least privilege cho trường hợp sử dụng trong guide này (ví dụ, Amazon SNS tới Amazon SQS). Policy được định nghĩa nhằm ngăn chặn truy cập ngoài ý muốn bằng cách kết hợp cả statement `Deny` và `Allow`. Các statement `Allow` cấp quyền truy cập cho entity (hoặc các entity) dự định. Các statement `Deny` ngăn các entity ngoài ý muốn khác truy cập Amazon SQS queue, đồng thời loại trừ entity dự định trong condition của policy.

Amazon SQS policy bao gồm các statement sau, được mô tả chi tiết bên dưới:

- [Giới hạn permission quản lý Amazon SQS](#giới-hạn-permission-quản-lý-amazon-sqs-restrict-amazon-sqs-management-permissions)
- [Giới hạn các action trên Amazon SQS queue từ organization được chỉ định](#giới-hạn-các-action-trên-amazon-sqs-queue-từ-organization-được-chỉ-định-restrict-amazon-sqs-queue-actions-from-the-specified-organization)
- [Cấp permission Amazon SQS cho consumer](#cấp-permission-amazon-sqs-cho-consumer-grant-amazon-sqs-permissions-to-consumers)
- [Bắt buộc mã hóa khi truyền](#bắt-buộc-mã-hóa-khi-truyền-enforce-encryption-in-transit)
- [Giới hạn việc gửi message chỉ từ một Amazon SNS topic cụ thể](#giới-hạn-việc-gửi-message-chỉ-từ-một-amazon-sns-topic-cụ-thể-restrict-message-transmission-to-a-specific-amazon-sns-topic)
- [(Tùy chọn) Giới hạn việc nhận message qua một VPC endpoint cụ thể](#tùy-chọn-giới-hạn-việc-nhận-message-qua-một-vpc-endpoint-cụ-thể-optional-restrict-message-reception-to-a-specific-vpc-endpoint)

### Giới hạn permission quản lý Amazon SQS (Restrict Amazon SQS management permissions)

Policy statement `RestrictAdminQueueActions` sau giới hạn các permission quản lý Amazon SQS chỉ cho IAM role (hoặc các role) mà bạn dùng để triển khai queue, quản lý queue, hoặc cả hai. Hãy nhớ thay các `<placeholder values>` bằng thông tin của bạn. Chỉ định ARN của IAM role dùng để triển khai Amazon SQS queue, cũng như ARN của bất kỳ role quản trị nào cần có permission quản lý Amazon SQS.

```json
{
  "Sid": "RestrictAdminQueueActions",
  "Effect": "Deny",
  "Principal": {
    "AWS": "*"
  },
  "Action": [
    "sqs:AddPermission",
    "sqs:DeleteQueue",
    "sqs:RemovePermission",
    "sqs:SetQueueAttributes"
  ],
  "Resource": "<SQS Queue ARN>",
  "Condition": {
    "StringNotLike": {
      "aws:PrincipalARN": [
        "arn:aws:iam::<account-id>:role/<deployment-role-name>",
        "<admin-role ARN>"
      ]
    }
  }
}
```

### Giới hạn các action trên Amazon SQS queue từ organization được chỉ định (Restrict Amazon SQS queue actions from the specified organization)

Để giúp bảo vệ các resource Amazon SQS khỏi truy cập từ bên ngoài (truy cập bởi một entity nằm ngoài [AWS organization](https://docs.aws.amazon.com/organizations/latest/userguide/orgs_introduction.html) của bạn), hãy dùng statement sau. Statement này giới hạn truy cập Amazon SQS queue cho organization mà bạn chỉ định trong `Condition`. Hãy nhớ thay `<SQS queue ARN>` bằng ARN của IAM role dùng để triển khai Amazon SQS queue; và `<org-id>` bằng organization ID của bạn.

```json
{
  "Sid": "DenyQueueActionsOutsideOrg",
  "Effect": "Deny",
  "Principal": {
    "AWS": "*"
  },
  "Action": [
    "sqs:AddPermission",
    "sqs:ChangeMessageVisibility",
    "sqs:DeleteQueue",
    "sqs:RemovePermission",
    "sqs:SetQueueAttributes",
    "sqs:ReceiveMessage"
  ],
  "Resource": "<SQS queue ARN>",
  "Condition": {
    "StringNotEquals": {
      "aws:PrincipalOrgID": [
        "<org-id>"
      ]
    }
  }
}
```

### Cấp permission Amazon SQS cho consumer (Grant Amazon SQS permissions to consumers)

Để nhận message từ Amazon SQS queue, bạn cần cấp cho message consumer các permission cần thiết. Policy statement sau cấp cho consumer mà bạn chỉ định các permission cần thiết để tiêu thụ message từ Amazon SQS queue. Khi thêm statement vào Amazon SQS policy, hãy nhớ thay `<consumer's IAM runtime role ARN>` bằng ARN của IAM runtime role mà consumer dùng; và `<SQS queue ARN>` bằng ARN của IAM role dùng để triển khai Amazon SQS queue.

```json
{
  "Sid": "AllowConsumersToReceiveFromTheQueue",
  "Effect": "Allow",
  "Principal": {
    "AWS": "<consumer's IAM execution role ARN>"
  },
  "Action": [
    "sqs:ChangeMessageVisibility",
    "sqs:DeleteMessage",
    "sqs:GetQueueAttributes",
    "sqs:ReceiveMessage"
  ],
  "Resource": "<SQS queue ARN>"
}
```

Để ngăn các entity khác nhận message từ Amazon SQS queue, hãy thêm statement `DenyOtherConsumersFromReceiving` vào Amazon SQS queue policy. Statement này giới hạn việc tiêu thụ message chỉ cho consumer mà bạn chỉ định — không cho phép consumer nào khác truy cập, ngay cả khi identity permission của họ cho phép. Hãy nhớ thay `<SQS queue ARN>` và `<consumer's runtime role ARN>` bằng thông tin của bạn.

```json
{
  "Sid": "DenyOtherConsumersFromReceiving",
  "Effect": "Deny",
  "Principal": {
    "AWS": "*"
  },
  "Action": [
    "sqs:ChangeMessageVisibility",
    "sqs:DeleteMessage",
    "sqs:ReceiveMessage"
  ],
  "Resource": "<SQS queue ARN>",
  "Condition": {
    "StringNotLike": {
      "aws:PrincipalARN": "<consumer's execution role ARN>"
    }
  }
}
```

### Bắt buộc mã hóa khi truyền (Enforce encryption in transit)

Policy statement `DenyUnsecureTransport` sau bắt buộc consumer và producer dùng kênh an toàn (kết nối TLS) để gửi và nhận message từ Amazon SQS queue. Hãy nhớ thay `<SQS queue ARN>` bằng ARN của IAM role dùng để triển khai Amazon SQS queue.

```json
{
  "Sid": "DenyUnsecureTransport",
  "Effect": "Deny",
  "Principal": {
    "AWS": "*"
  },
  "Action": [
    "sqs:ReceiveMessage",
    "sqs:SendMessage"
  ],
  "Resource": "<SQS queue ARN>",
  "Condition": {
    "Bool": {
      "aws:SecureTransport": "false"
    }
  }
}
```

### Giới hạn việc gửi message chỉ từ một Amazon SNS topic cụ thể (Restrict message transmission to a specific Amazon SNS topic)

Policy statement `AllowSNSToSendToTheQueue` sau cho phép Amazon SNS topic được chỉ định gửi message tới Amazon SQS queue. Hãy nhớ thay `<SQS queue ARN>` bằng ARN của IAM role dùng để triển khai Amazon SQS queue; và `<SNS topic ARN>` bằng ARN của Amazon SNS topic.

```json
{
  "Sid": "AllowSNSToSendToTheQueue",
  "Effect": "Allow",
  "Principal": {
    "Service": "sns.amazonaws.com"
  },
  "Action": "sqs:SendMessage",
  "Resource": "<SQS queue ARN>",
  "Condition": {
    "ArnLike": {
      "aws:SourceArn": "<SNS topic ARN>"
    }
  }
}
```

Policy statement `DenyAllProducersExceptSNSFromSending` sau ngăn các producer khác gửi message tới queue. Thay `<SQS queue ARN>` và `<SNS topic ARN>` bằng thông tin của bạn.

```json
{
  "Sid": "DenyAllProducersExceptSNSFromSending",
  "Effect": "Deny",
  "Principal": {
    "AWS": "*"
  },
  "Action": "sqs:SendMessage",
  "Resource": "<SQS queue ARN>",
  "Condition": {
    "ArnNotLike": {
      "aws:SourceArn": "<SNS topic ARN>"
    }
  }
}
```

### (Tùy chọn) Giới hạn việc nhận message qua một VPC endpoint cụ thể ((Optional) Restrict message reception to a specific VPC endpoint)

Để giới hạn việc nhận message chỉ qua một [VPC endpoint](https://aws.amazon.com/about-aws/whats-new/2018/12/amazon-sqs-vpc-endpoints-aws-privatelink/) cụ thể, hãy thêm policy statement sau vào Amazon SQS queue policy. Statement này ngăn message consumer nhận message từ queue trừ khi request đến từ VPC endpoint mong muốn. Thay `<SQS queue ARN>` bằng ARN của IAM role dùng để triển khai Amazon SQS queue; và `<vpce_id>` bằng ID của VPC endpoint.

```json
{
  "Sid": "DenyReceivingIfNotThroughVPCE",
  "Effect": "Deny",
  "Principal": "*",
  "Action": [
    "sqs:ReceiveMessage"
  ],
  "Resource": "<SQS queue ARN>",
  "Condition": {
    "StringNotEquals": {
      "aws:sourceVpce": "<vpce id>"
    }
  }
}
```

## Các policy statement của Amazon SQS cho dead-letter queue (Amazon SQS policy statements for the dead-letter queue)

Thêm các policy statement sau, được xác định bằng statement ID, vào access policy của DLQ:

- `RestrictAdminQueueActions`
- `DenyQueueActionsOutsideOrg`
- `AllowConsumersToReceiveFromTheQueue`
- `DenyOtherConsumersFromReceiving`
- `DenyUnsecureTransport`

Ngoài việc thêm các policy statement trên vào access policy của DLQ, bạn cũng nên thêm một statement để giới hạn việc gửi message chỉ từ các Amazon SQS queue, như mô tả ở phần sau.

### Giới hạn việc gửi message chỉ từ các Amazon SQS queue (Restrict message transmission to Amazon SQS queues)

Để giới hạn truy cập chỉ cho các Amazon SQS queue trong cùng account, hãy thêm policy statement `DenyAnyProducersExceptSQS` sau vào queue policy của DLQ. Statement này không giới hạn việc gửi message từ một queue cụ thể, vì bạn cần triển khai DLQ trước khi tạo queue chính, nên bạn sẽ chưa biết ARN của Amazon SQS queue khi tạo DLQ. Nếu bạn cần giới hạn truy cập chỉ cho một Amazon SQS queue, hãy sửa `aws:SourceArn` trong `Condition` thành ARN của Amazon SQS source queue khi bạn đã biết nó.

```json
{
  "Sid": "DenyAnyProducersExceptSQS",
  "Effect": "Deny",
  "Principal": {
    "AWS": "*"
  },
  "Action": "sqs:SendMessage",
  "Resource": "<SQS DLQ ARN>",
  "Condition": {
    "ArnNotLike": {
      "aws:SourceArn": "arn:aws:sqs:<region>:<account-id>:*"
    }
  }
}
```

> **Quan trọng (Important)**
>
> Các Amazon SQS queue policy được định nghĩa trong guide này không giới hạn action `sqs:PurgeQueue` cho một hoặc một số IAM role nhất định. Action `sqs:PurgeQueue` cho phép bạn xóa tất cả message trong Amazon SQS queue. Bạn cũng có thể dùng action này để thay đổi định dạng message mà không cần thay thế Amazon SQS queue. Khi debug ứng dụng, bạn có thể dọn sạch Amazon SQS queue để loại bỏ các message có thể bị lỗi. Khi kiểm thử ứng dụng, bạn có thể đẩy một lượng lớn message qua Amazon SQS queue rồi purge queue để bắt đầu lại từ đầu trước khi lên production. Lý do không giới hạn action này cho một role nhất định là role đó có thể chưa được biết khi triển khai Amazon SQS queue. Bạn sẽ cần thêm permission này vào identity-based policy của role để có thể purge queue.

## Ngăn chặn vấn đề confused deputy giữa các service (Prevent the cross-service confused deputy problem)

[Vấn đề confused deputy (confused deputy problem)](https://docs.aws.amazon.com/IAM/latest/UserGuide/confused-deputy.html) là một vấn đề bảo mật trong đó một entity không có permission thực hiện một action có thể ép một entity có đặc quyền cao hơn thực hiện action đó. Để ngăn chặn điều này, AWS cung cấp các công cụ giúp bạn bảo vệ account nếu bạn cấp cho bên thứ ba (gọi là cross-account) hoặc các AWS service khác (gọi là cross-service) quyền truy cập resource trong account của bạn. Các policy statement trong phần này có thể giúp bạn ngăn chặn vấn đề confused deputy giữa các service.

Việc mạo danh giữa các service (cross-service impersonation) có thể xảy ra khi một service (service gọi) gọi một service khác (service được gọi). Service gọi có thể bị thao túng để dùng permission của nó tác động lên resource của khách hàng khác theo cách mà lẽ ra nó không có permission truy cập. Để giúp bảo vệ khỏi vấn đề này, các resource-based policy được định nghĩa trong bài này dùng các global IAM condition context key [`aws:SourceArn`](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_condition-keys.html#condition-keys-sourcearn), [`aws:SourceAccount`](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_condition-keys.html#condition-keys-sourceaccount), và [`aws:PrincipalOrgID`](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_condition-keys.html#condition-keys-principalorgid). Điều này giới hạn permission của một service vào một resource cụ thể, một account cụ thể, hoặc một organization cụ thể trong AWS Organizations.

## Dùng IAM Access Analyzer để rà soát truy cập cross-account (Use IAM Access Analyzer to review cross-account access)

Bạn có thể dùng [AWS IAM Access Analyzer](https://docs.aws.amazon.com/IAM/latest/UserGuide/what-is-access-analyzer.html) để rà soát các Amazon SQS queue policy và AWS KMS key policy, và cảnh báo bạn khi một Amazon SQS queue hoặc một AWS KMS key cấp quyền truy cập cho một entity bên ngoài. IAM Access Analyzer giúp xác định các [resource](https://docs.aws.amazon.com/IAM/latest/UserGuide/access-analyzer-resources.html) trong organization và account của bạn đang được chia sẻ với một entity nằm ngoài vùng tin cậy (zone of trust). Vùng tin cậy này có thể là một AWS account hoặc organization trong AWS Organizations mà bạn chỉ định khi bật IAM Access Analyzer.

IAM Access Analyzer xác định các resource được chia sẻ với principal bên ngoài bằng cách dùng suy luận dựa trên logic để phân tích các resource-based policy trong môi trường AWS của bạn. Với mỗi trường hợp resource được chia sẻ ra ngoài vùng tin cậy, Access Analyzer tạo một finding (phát hiện). Các [finding](https://docs.aws.amazon.com/IAM/latest/UserGuide/access-analyzer-findings.html) bao gồm thông tin về quyền truy cập và principal bên ngoài được cấp quyền đó. Hãy rà soát các finding để xác định quyền truy cập là có chủ đích và an toàn, hay ngoài ý muốn và là rủi ro bảo mật. Với mọi truy cập ngoài ý muốn, hãy rà soát policy bị ảnh hưởng và sửa nó. Tham khảo [bài blog này](https://aws.amazon.com/blogs/aws/identify-unintended-resource-access-with-aws-identity-and-access-management-iam-access-analyzer/) để biết thêm cách AWS IAM Access Analyzer xác định truy cập ngoài ý muốn tới AWS resource của bạn.

Để biết thêm thông tin về AWS IAM Access Analyzer, xem [tài liệu AWS IAM Access Analyzer](https://docs.aws.amazon.com/IAM/latest/UserGuide/what-is-access-analyzer.html).

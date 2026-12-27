# Các ví dụ cơ bản về Amazon SQS policy (Basic examples of Amazon SQS policies)

> Nguồn: [Basic examples of Amazon SQS policies](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-basic-examples-of-sqs-policies.html)

Phần này đưa ra các policy ví dụ cho các trường hợp sử dụng Amazon SQS phổ biến.

Bạn có thể dùng console để kiểm tra tác dụng của từng policy khi gắn policy vào user. Ban đầu, user không có permission nào và không thể làm gì trên console. Khi bạn gắn policy vào user, bạn có thể kiểm tra rằng user có thể thực hiện các action khác nhau trên console.

> **Lưu ý (Note)**
>
> Chúng tôi khuyến nghị bạn dùng hai cửa sổ trình duyệt: một cửa sổ để cấp permission, và cửa sổ kia để đăng nhập AWS Management Console bằng credentials của user, nhằm kiểm tra permission ngay khi bạn cấp cho user.

## Ví dụ 1: Cấp một permission cho một AWS account (Example 1: Grant one permission to one AWS account)

Policy ví dụ sau cấp cho AWS account số `111122223333` permission `SendMessage` cho queue tên `444455556666/queue1` ở region US East (Ohio).

```json
{
   "Version":"2012-10-17",
   "Id": "Queue1_Policy_UUID",
   "Statement": [{
      "Sid":"Queue1_SendMessage",
      "Effect": "Allow",
      "Principal": {
         "AWS": [ 
            "111122223333"
         ]
      },
      "Action": "sqs:SendMessage",
      "Resource": "arn:aws:sqs:us-east-2:444455556666:queue1"
   }]  
}
```

## Ví dụ 2: Cấp hai permission cho một AWS account (Example 2: Grant two permissions to one AWS account)

Policy ví dụ sau cấp cho AWS account số `111122223333` cả permission `SendMessage` lẫn `ReceiveMessage` cho queue tên `444455556666/queue1`.

```json
{
   "Version":"2012-10-17",
   "Id": "Queue1_Policy_UUID",
   "Statement": [{
      "Sid":"Queue1_Send_Receive",
      "Effect": "Allow",
      "Principal": {
         "AWS": [
            "111122223333"
         ]
      },
      "Action": [
         "sqs:SendMessage",
         "sqs:ReceiveMessage"
      ],
      "Resource": "arn:aws:sqs:*:444455556666:queue1"
   }]
}
```

## Ví dụ 3: Cấp tất cả permission cho hai AWS account (Example 3: Grant all permissions to two AWS accounts)

Policy ví dụ sau cấp cho hai AWS account khác nhau (`111122223333` và `444455556666`) permission dùng tất cả các action mà Amazon SQS cho phép truy cập chia sẻ (shared access) cho queue tên `123456789012/queue1` ở region US East (Ohio).

```json
{
   "Version":"2012-10-17",
   "Id": "Queue1_Policy_UUID",
   "Statement": [{
      "Sid":"Queue1_AllActions",
      "Effect": "Allow",
      "Principal": {
         "AWS": [
            "111122223333",
            "444455556666"
         ]
      },
      "Action": "sqs:*",
      "Resource": "arn:aws:sqs:us-east-2:123456789012:queue1"
   }]
}
```

## Ví dụ 4: Cấp permission cross-account cho một role và một username (Example 4: Grant cross-account permissions to a role and a username)

Policy ví dụ sau cấp cho `role1` và `username1` thuộc AWS account số `111122223333` permission cross-account để dùng tất cả các action mà Amazon SQS cho phép truy cập chia sẻ cho queue tên `123456789012/queue1` ở region US East (Ohio).

Permission cross-account không áp dụng cho các action sau:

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

```json
{
   "Version":"2012-10-17",
   "Id": "Queue1_Policy_UUID",
   "Statement": [{
      "Sid":"Queue1_AllActions",
      "Effect": "Allow",
      "Principal": {
         "AWS": [
            "arn:aws:iam::111122223333:role/role1",
            "arn:aws:iam::111122223333:user/username1"
         ]
      },
      "Action": "sqs:*",
      "Resource": "arn:aws:sqs:us-east-2:123456789012:queue1"
   }]
}
```

## Ví dụ 5: Cấp một permission cho tất cả user (Example 5: Grant a permission to all users)

Policy ví dụ sau cấp cho tất cả user (user ẩn danh) permission `ReceiveMessage` cho queue tên `111122223333/queue1`.

```json
{
   "Version":"2012-10-17",
   "Id": "Queue1_Policy_UUID",
   "Statement": [{
      "Sid":"Queue1_AnonymousAccess_ReceiveMessage",
      "Effect": "Allow",
      "Principal": "*",
      "Action": "sqs:ReceiveMessage",
      "Resource": "arn:aws:sqs:*:111122223333:queue1"
   }]
}
```

> **Ghi chú của người dịch:** `"Principal": "*"` nghĩa là bất kỳ ai trên internet cũng gọi được. Trang [Security best practices](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-security-best-practices.html) khuyến nghị tránh queue truy cập công khai; ngoài ra queue bật SSE sẽ từ chối request ẩn danh. Các ví dụ 5–8 chỉ mang tính minh họa cú pháp.

## Ví dụ 6: Cấp permission có giới hạn thời gian cho tất cả user (Example 6: Grant a time-limited permission to all users)

Policy ví dụ sau cấp cho tất cả user (user ẩn danh) permission `ReceiveMessage` cho queue tên `111122223333/queue1`, nhưng chỉ trong khoảng từ 12:00 trưa đến 3:00 chiều ngày 31 tháng 1 năm 2009.

```json
{
   "Version":"2012-10-17",
   "Id": "Queue1_Policy_UUID",
   "Statement": [{
      "Sid":"Queue1_AnonymousAccess_ReceiveMessage_TimeLimit",
      "Effect": "Allow",
      "Principal": "*",
      "Action": "sqs:ReceiveMessage",
      "Resource": "arn:aws:sqs:*:111122223333:queue1",
      "Condition" : {
         "DateGreaterThan" : {
            "aws:CurrentTime":"2009-01-31T12:00Z"
         },
         "DateLessThan" : {
            "aws:CurrentTime":"2009-01-31T15:00Z"
         }
      }
   }]
}
```

## Ví dụ 7: Cấp tất cả permission cho tất cả user trong một dải CIDR (Example 7: Grant all permissions to all users in a CIDR range)

Policy ví dụ sau cấp cho tất cả user (user ẩn danh) permission dùng tất cả các action Amazon SQS có thể chia sẻ cho queue tên `111122223333/queue1`, nhưng chỉ khi request đến từ dải CIDR `192.0.2.0/24`.

```json
{
   "Version":"2012-10-17",
   "Id": "Queue1_Policy_UUID",
   "Statement": [{
      "Sid":"Queue1_AnonymousAccess_AllActions_AllowlistIP",
      "Effect": "Allow",
      "Principal": "*",
      "Action": "sqs:*",
      "Resource": "arn:aws:sqs:*:111122223333:queue1",
      "Condition" : {
         "IpAddress" : {
            "aws:SourceIp":"192.0.2.0/24"
         }
      }
   }]
}
```

## Ví dụ 8: Permission allowlist và blocklist cho user ở các dải CIDR khác nhau (Example 8: Allowlist and blocklist permissions for users in different CIDR ranges)

Policy ví dụ sau có hai statement:

- Statement thứ nhất cấp cho tất cả user (user ẩn danh) trong dải CIDR `192.0.2.0/24` (ngoại trừ `192.0.2.188`) permission dùng action `SendMessage` cho queue tên `111122223333/queue1`.
- Statement thứ hai chặn tất cả user (user ẩn danh) trong dải CIDR `12.148.72.0/23` dùng queue.

```json
{
   "Version":"2012-10-17",
   "Id": "Queue1_Policy_UUID",
   "Statement": [{
      "Sid":"Queue1_AnonymousAccess_SendMessage_IPLimit",
      "Effect": "Allow",
      "Principal": "*",
      "Action": "sqs:SendMessage",
      "Resource": "arn:aws:sqs:*:111122223333:queue1",
      "Condition" : {
         "IpAddress" : {
            "aws:SourceIp":"192.0.2.0/24"
         },
         "NotIpAddress" : {
            "aws:SourceIp":"192.0.2.188/32"
         }
      }
   }, {
      "Sid":"Queue1_AnonymousAccess_AllActions_IPLimit_Deny",
      "Effect": "Deny",
      "Principal": "*",
      "Action": "sqs:*",
      "Resource": "arn:aws:sqs:*:111122223333:queue1",
      "Condition" : {
         "IpAddress" : {
            "aws:SourceIp":"12.148.72.0/23"
         }
      }
   }]
}
```

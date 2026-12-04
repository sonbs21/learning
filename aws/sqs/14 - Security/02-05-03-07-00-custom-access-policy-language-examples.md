# Các ví dụ custom Amazon SQS Access Policy Language (Custom Amazon SQS Access Policy Language examples)

> Nguồn: [Custom Amazon SQS Access Policy Language examples](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-creating-custom-policies-access-policy-examples.html)

Sau đây là các ví dụ về access policy điển hình của Amazon SQS.

## Ví dụ 1: Cấp permission cho một account (Example 1: Give permission to one account)

Amazon SQS policy ví dụ sau cấp cho AWS account 111122223333 permission gửi tới và nhận từ `queue2` thuộc sở hữu của AWS account 444455556666.

```json
{   
   "Version":"2012-10-17",
   "Id": "UseCase1",
   "Statement" : [{
      "Sid": "1", 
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
      "Resource": "arn:aws:sqs:us-east-2:444455556666:queue2"  
   }]
}
```

## Ví dụ 2: Cấp permission cho một hoặc nhiều account (Example 2: Give permission to one or more accounts)

Amazon SQS policy ví dụ sau cấp cho một hoặc nhiều AWS account quyền truy cập các queue thuộc account của bạn trong một khoảng thời gian cụ thể. Bạn phải viết policy này và upload nó lên Amazon SQS bằng action [`SetQueueAttributes`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_SetQueueAttributes.html), vì action [`AddPermission`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_AddPermission.html) không cho phép chỉ định giới hạn thời gian khi cấp quyền truy cập queue.

```json
{   
   "Version":"2012-10-17",
   "Id": "UseCase2",
   "Statement" : [{
      "Sid": "1", 
      "Effect": "Allow",           
      "Principal": {
         "AWS": [
            "111122223333",
            "444455556666"
         ]
      },
      "Action": [
         "sqs:SendMessage",
         "sqs:ReceiveMessage"
      ], 
      "Resource": "arn:aws:sqs:us-east-2:444455556666:queue2",
      "Condition": {
         "DateLessThan": {
            "AWS:CurrentTime": "2009-06-30T12:00Z"
         }
      }   
   }]
}
```

## Ví dụ 3: Cấp permission cho các request từ Amazon EC2 instance (Example 3: Give permission to requests from Amazon EC2 instances)

Amazon SQS policy ví dụ sau cấp quyền truy cập cho các request đến từ Amazon EC2 instance. Ví dụ này phát triển từ ví dụ "[Ví dụ 2: Cấp permission cho một hoặc nhiều account](#ví-dụ-2-cấp-permission-cho-một-hoặc-nhiều-account-example-2-give-permission-to-one-or-more-accounts)": nó giới hạn truy cập trước 12 giờ trưa (UTC) ngày 30 tháng 6 năm 2009, và giới hạn truy cập trong dải IP `203.0.113.0/24`. Bạn phải viết policy này và upload nó lên Amazon SQS bằng action [`SetQueueAttributes`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_SetQueueAttributes.html), vì action [`AddPermission`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_AddPermission.html) không cho phép chỉ định giới hạn địa chỉ IP khi cấp quyền truy cập queue.

```json
{   
   "Version":"2012-10-17",
   "Id": "UseCase3",
   "Statement" : [{
      "Sid": "1", 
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
      "Resource": "arn:aws:sqs:us-east-2:444455556666:queue2",
      "Condition": {
         "DateLessThan": {
            "AWS:CurrentTime": "2009-06-30T12:00Z"
         },
         "IpAddress": {
            "AWS:SourceIp": "203.0.113.0/24"
         }
      }   
   }]
}
```

## Ví dụ 4: Từ chối truy cập đối với một account cụ thể (Example 4: Deny access to a specific account)

Amazon SQS policy ví dụ sau từ chối một AWS account cụ thể truy cập queue của bạn. Ví dụ này phát triển từ ví dụ "[Ví dụ 1: Cấp permission cho một account](#ví-dụ-1-cấp-permission-cho-một-account-example-1-give-permission-to-one-account)": nó từ chối truy cập đối với AWS account được chỉ định. Bạn phải viết policy này và upload nó lên Amazon SQS bằng action [`SetQueueAttributes`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_SetQueueAttributes.html), vì action [`AddPermission`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_AddPermission.html) không cho phép từ chối truy cập queue (nó chỉ cho phép cấp quyền truy cập queue).

```json
{ 
   "Version":"2012-10-17",
   "Id": "UseCase4",
   "Statement" : [{
      "Sid": "1", 
      "Effect": "Deny",           
      "Principal": {
         "AWS": [
            "111122223333"
         ]
      },
      "Action": [
         "sqs:SendMessage",
         "sqs:ReceiveMessage"
      ], 
      "Resource": "arn:aws:sqs:us-east-2:444455556666:queue2"   
   }]
}
```

## Ví dụ 5: Từ chối truy cập nếu không đến từ một VPC endpoint (Example 5: Deny access if it isn't from a VPC endpoint)

Amazon SQS policy ví dụ sau giới hạn truy cập tới `queue1`: account 111122223333 chỉ có thể thực hiện các action [`SendMessage`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_SendMessage.html) và [`ReceiveMessage`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_ReceiveMessage.html) từ VPC endpoint ID `vpce-1a2b3c4d` (được chỉ định bằng condition `aws:sourceVpce`). Để biết thêm thông tin, xem [Amazon Virtual Private Cloud endpoints for Amazon SQS](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-internetwork-traffic-privacy.html#sqs-vpc-endpoints).

> **Lưu ý (Note)**
>
> Condition `aws:sourceVpce` không cần ARN của resource VPC endpoint, chỉ cần VPC endpoint ID.
>
> Bạn có thể sửa ví dụ sau để giới hạn tất cả action vào một VPC endpoint cụ thể bằng cách từ chối tất cả action của Amazon SQS (`sqs:*`) trong statement thứ hai. Tuy nhiên, một policy statement như vậy sẽ quy định rằng mọi action (bao gồm cả các action quản trị cần để sửa permission của queue) đều phải được thực hiện qua VPC endpoint cụ thể được định nghĩa trong policy, có thể ngăn user sửa permission của queue sau này.

```json
{
   "Version":"2012-10-17",
   "Id": "UseCase5",
   "Statement": [{
      "Sid": "1",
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
         "Resource": "arn:aws:sqs:us-east-2:111122223333:queue1"
      },
      {
         "Sid": "2",
         "Effect": "Deny",
         "Principal": "*",
         "Action": [
            "sqs:SendMessage",
            "sqs:ReceiveMessage"
         ],
         "Resource": "arn:aws:sqs:us-east-2:111122223333:queue1",
         "Condition": {
            "StringNotEquals": {
               "aws:sourceVpce": "vpce-1a2b3c4d"
            }
         }
      }
   ]
}
```

**Các chủ đề (Topics)**

- [Using temporary security credentials](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-using-temporary-security-credentials.html)
- [Access management for encrypted Amazon SQS queues with least privilege policies](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-least-privilege-policy.html)
- [API permissions reference](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-api-permissions-reference.html)

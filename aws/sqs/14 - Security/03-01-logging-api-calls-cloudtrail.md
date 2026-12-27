# Ghi log các Amazon SQS API call bằng AWS CloudTrail (Logging Amazon Simple Queue Service API calls using AWS CloudTrail)

> Nguồn: [Logging Amazon Simple Queue Service API calls using AWS CloudTrail](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/logging-using-cloudtrail.html)

CloudTrail cho phép bạn ghi log và theo dõi các operation của Amazon SQS bằng hai loại event: data event và management event. Điều này giúp dễ dàng theo dõi và kiểm tra (audit) hoạt động Amazon SQS trong account.

## Data event của Amazon SQS trong CloudTrail (Amazon SQS data events in CloudTrail)

[Data event](https://docs.aws.amazon.com/awscloudtrail/latest/userguide/logging-data-events-with-cloudtrail.html#logging-data-events) cung cấp thông tin về các operation được thực hiện trên hoặc bên trong một resource (ví dụ, gửi message tới một Amazon SQS object). Chúng còn được gọi là data plane operation. Data event thường là hoạt động có khối lượng lớn. Theo mặc định, CloudTrail không ghi log data event. **Event history** của CloudTrail không ghi lại data event.

Data event có tính phí thêm. Để biết thêm về giá CloudTrail, xem [AWS CloudTrail Pricing](https://aws.amazon.com/cloudtrail/pricing/).

Bạn có thể ghi log data event cho các loại resource Amazon SQS bằng CloudTrail console, AWS CLI, hoặc các CloudTrail API operation. Để biết thêm cách ghi log data event, xem [Logging data events with the AWS Management Console](https://docs.aws.amazon.com/awscloudtrail/latest/userguide/logging-data-events-with-cloudtrail.html#logging-data-events-console) và [Logging data events with the AWS Command Line Interface](https://docs.aws.amazon.com/awscloudtrail/latest/userguide/logging-data-events-with-cloudtrail.html#creating-data-event-selectors-with-the-AWS-CLI) trong *AWS CloudTrail User Guide*.

Để ghi log data event của Amazon SQS bằng CloudTrail, bạn phải dùng advanced event selector để cấu hình các resource hoặc action Amazon SQS cụ thể muốn ghi log. Thêm resource type [`AWS::SQS::Queue`](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/aws-resource-sqs-queue.html) để ghi lại các action liên quan tới queue. Bạn có thể tinh chỉnh thêm bằng các filter như `eventName` (chẳng hạn event [`SendMessage`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_SendMessage.html)). Để biết thêm thông tin, xem [AdvancedEventSelector](https://docs.aws.amazon.com/awscloudtrail/latest/APIReference/API_AdvancedEventSelector.html) trong *CloudTrail API Reference*.

| Loại data event (console) | Giá trị `resources.type` | Data API được ghi log vào CloudTrail |
| --- | --- | --- |
| Amazon SQS queue | [`AWS::SQS::Queue`](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/aws-resource-sqs-queue.html) | [ChangeMessageVisibility](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_ChangeMessageVisibility.html)<br>[ChangeMessageVisibilityBatch](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_ChangeMessageVisibilityBatch.html)<br>[DeleteMessage](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_DeleteMessage.html)<br>[DeleteMessageBatch](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_DeleteMessageBatch.html)<br>[GetQueueAttributes](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_GetQueueAttributes.html)<br>[GetQueueUrl](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_GetQueueUrl.html)<br>[ListDeadLetterSourceQueues](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_ListDeadLetterSourceQueues.html)<br>[ListQueues](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_ListQueues.html)<br>[ListQueueTags](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_ListQueueTags.html)<br>[ReceiveMessage](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_ReceiveMessage.html)<br>[SendMessage](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_SendMessage.html)<br>[SendMessageBatch](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_SendMessageBatch.html) |

Dùng advanced event selector để lọc các trường và chỉ ghi log các event quan trọng. Để biết thêm về các trường này, xem [AdvancedFieldSelector](https://docs.aws.amazon.com/awscloudtrail/latest/APIReference/API_AdvancedFieldSelector.html) trong *AWS CloudTrail API Reference*.

## Management event của Amazon SQS trong CloudTrail (Amazon SQS management events in CloudTrail)

[Management event](https://docs.aws.amazon.com/awscloudtrail/latest/userguide/logging-management-events-with-cloudtrail.html#logging-management-events) cung cấp thông tin về các operation quản lý được thực hiện trên resource trong AWS account. Chúng còn được gọi là control plane operation. Theo mặc định, CloudTrail ghi log management event.

Amazon SQS ghi log các control plane operation sau vào CloudTrail dưới dạng *management event*:

- [AddPermission](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_AddPermission.html)
- [CancelMessageMoveTask](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_CancelMessageMoveTask.html)
- [CreateQueue](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_CreateQueue.html)
- [DeleteQueue](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_DeleteQueue.html)
- [ListMessageMoveTasks](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_ListMessageMoveTasks.html)
- [PurgeQueue](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_PurgeQueue.html)
- [RemovePermission](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_RemovePermission.html)
- [SetQueueAttributes](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_SetQueueAttributes.html)
- [StartMessageMoveTask](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_StartMessageMoveTask.html)
- [TagQueue](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_TagQueue.html)
- [UntagQueue](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_UntagQueue.html)

> **Ghi chú của người dịch:** link `StartMessageMoveTask` trong bản gốc bị gõ sai (`API_StartlMessageMoveTask.html`); bản dịch đã dùng link đúng.

## Ví dụ event của Amazon SQS (Amazon SQS event example)

Một event đại diện cho một request đơn lẻ từ bất kỳ nguồn nào và bao gồm thông tin về API operation được yêu cầu, ngày giờ thực hiện, các tham số request, v.v. File log của CloudTrail không phải là stack trace có thứ tự của các public API call, nên các event không xuất hiện theo thứ tự cụ thể nào.

Ví dụ sau là một CloudTrail event thể hiện operation `SendMessage`.

```json
{
  "eventVersion": "1.09",
  "userIdentity": {
    "type": "AssumedRole",
    "principalId": "EXAMPLE_PRINCIPAL_ID",
    "arn": "arn:aws:sts::123456789012:assumed-role/RoleToBeAssumed/SessionName",
    "accountId": "123456789012",
    "accessKeyId": "ACCESS_KEY_ID",
    "sessionContext": {
      "sessionIssuer": {
        "type": "Role",
        "principalId": "AKIAI44QH8DHBEXAMPLE",
        "arn": "arn:aws:sts::123456789012:assumed-role/RoleToBeAssumed",
        "accountId": "123456789012",
        "userName": "RoleToBeAssumed"
      },
      "attributes": {
        "creationDate": "2023-11-07T22:13:06Z",
        "mfaAuthenticated": "false"
      }
    }
  },
  "eventTime": "2023-11-07T23:59:11Z",
  "eventSource": "sqs.amazonaws.com",
  "eventName": "SendMessage",
  "awsRegion": "ap-southeast-4",
  "sourceIPAddress": "10.0.118.80",
  "userAgent": "aws-cli/1.29.16 md/Botocore#1.31.16 ua/2.0 os/linux#5.4.250-173.369.amzn2int.x86_64 md/arch#x86_64 lang/python#3.8.17 md/pyimpl#CPython cfg/retry-mode#legacy botocore/1.31.16",
  "requestParameters": {
    "queueUrl": "https://sqs.ap-southeast-4.amazonaws.com/123456789012/MyQueue",
    "messageBody": "HIDDEN_DUE_TO_SECURITY_REASONS",
    "messageDeduplicationId": "MsgDedupIdSdk1ae1958f2-bbe8-4442-83e7-4916e3b035aa",
    "messageGroupId": "MsgGroupIdSdk16"
  },
  "responseElements": {
    "mD5OfMessageBody": "9a4e3f7a614d9dd9f8722092dbda17a2",
    "mD5OfMessageSystemAttributes": "f88f0587f951b7f5551f18ae699c3a9d",
    "messageId": "93bb6e2d-1090-416c-81b0-31eb1faa8cd8",
    "sequenceNumber": "18881790870905840128"
  },
  "requestID": "c4584600-fe8a-5aa3-a5ba-1bc42f055fae",
  "eventID": "98c735d8-70e0-4644-9432-b6ced4d791b1",
  "readOnly": false,
  "resources": [
    {
      "accountId": "123456789012",
      "type": "AWS::SQS::Queue",
      "ARN": "arn:aws:sqs:ap-southeast-4:123456789012:MyQueue"
    }
  ],
  "eventType": "AwsApiCall",
  "managementEvent": false,
  "recipientAccountId": "123456789012",
  "eventCategory": "Data",
  "tlsDetails": {
    "tlsVersion": "TLSv1.2",
    "cipherSuite": "ECDHE-RSA-AES128-GCM-SHA256",
    "clientProvidedHostHeader": "sqs.ap-southeast-4.amazonaws.com"
  }
```

> **Ghi chú của người dịch:** JSON trong bản gốc thiếu dấu `}` đóng ở cuối; giữ nguyên như bản gốc.

> **Lưu ý (Note)**
>
> Operation `ListQueues` là một trường hợp đặc biệt vì nó không tác động lên một resource cụ thể. Do đó, trường ARN không chứa tên queue mà dùng ký tự đại diện (`*`) thay thế.

Để biết thông tin về nội dung bản ghi CloudTrail, xem [CloudTrail record contents](https://docs.aws.amazon.com/awscloudtrail/latest/userguide/cloudtrail-event-reference-record-contents.html) trong *AWS CloudTrail User Guide*.

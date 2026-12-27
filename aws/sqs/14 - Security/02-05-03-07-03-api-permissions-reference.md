# Permission của Amazon SQS API: Tham chiếu action và resource (Amazon SQS API permissions: Actions and resource reference)

> Nguồn: [Amazon SQS API permissions: Actions and resource reference](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-api-permissions-reference.html)

Khi bạn thiết lập [Access control](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/security_iam_service-with-iam.html#access-control) và viết các permissions policy để gắn vào một IAM identity, bạn có thể dùng bảng sau làm tham chiếu. Bảng liệt kê từng action của Amazon Simple Queue Service, các action tương ứng mà bạn có thể cấp permission để thực hiện action đó, và AWS resource mà bạn có thể cấp permission.

Chỉ định các action trong trường `Action` của policy, và giá trị resource trong trường `Resource` của policy. Để chỉ định một action, dùng tiền tố `sqs:` theo sau là tên action (ví dụ, `sqs:CreateQueue`).

Hiện tại, Amazon SQS hỗ trợ các [global condition context key có sẵn trong IAM](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_condition-keys.html).

**API của Amazon Simple Queue Service và các permission cần thiết cho action (Amazon Simple Queue Service API and required permissions for actions)**

- **[`AddPermission`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_AddPermission.html)**
  - **Permission cần thiết:** `sqs:AddPermission`
  - **Resource:** `arn:aws:sqs:region:account_id:queue_name`

- **[`CancelMessageMoveTask`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_CancelMessageMoveTask.html)**
  - **Permission cần thiết:**
    - `sqs:CancelMessageMoveTask`
    - `sqs:ReceiveMessage`
    - `sqs:DeleteMessage`
    - `sqs:GetQueueAttributes`
  - **Resource:** `arn:aws:sqs:region:account_id:dlq_queue_name`

- **[`ChangeMessageVisibility`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_ChangeMessageVisibility.html)**
  - **Permission cần thiết:** `sqs:ChangeMessageVisibility`
  - **Resource:** `arn:aws:sqs:region:account_id:queue_name`

- **[`ChangeMessageVisibilityBatch`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_ChangeMessageVisibilityBatch.html)**

- **[`CreateQueue`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_CreateQueue.html)**
  - **Permission cần thiết:** `sqs:CreateQueue`
  - **Resource:** `arn:aws:sqs:region:account_id:queue_name`

- **[`DeleteMessage`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_DeleteMessage.html)**
  - **Permission cần thiết:** `sqs:DeleteMessage`
  - **Resource:** `arn:aws:sqs:region:account_id:queue_name`

- **[`DeleteMessageBatch`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_DeleteMessageBatch.html)**

- **[`DeleteQueue`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_DeleteQueue.html)**
  - **Permission cần thiết:** `sqs:DeleteQueue`
  - **Resource:** `arn:aws:sqs:region:account_id:queue_name`

- **[`GetQueueAttributes`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_GetQueueAttributes.html)**
  - **Permission cần thiết:** `sqs:GetQueueAttributes`
  - **Resource:** `arn:aws:sqs:region:account_id:queue_name`

- **[`GetQueueUrl`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_GetQueueUrl.html)**
  - **Permission cần thiết:** `sqs:GetQueueUrl`
  - **Resource:** `arn:aws:sqs:region:account_id:queue_name`

- **[`ListDeadLetterSourceQueues`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_ListDeadLetterSourceQueues.html)**
  - **Permission cần thiết:** `sqs:ListDeadLetterSourceQueues`
  - **Resource:** `arn:aws:sqs:region:account_id:queue_name`

- **[`ListMessageMoveTasks`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_ListMessageMoveTasks.html)**
  - **Permission cần thiết:**
    - `sqs:ListMessageMoveTasks`
    - `sqs:GetQueueAttributes`
  - **Resource:** `arn:aws:sqs:region:account_id:dlq_queue_name`

- **[`ListQueues`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_ListQueues.html)**
  - **Permission cần thiết:** `sqs:ListQueues`
  - **Resource:** `arn:aws:sqs:region:account_id:*`

- **[`ListQueueTags`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_ListQueueTags.html)**
  - **Permission cần thiết:** `sqs:ListQueueTags`
  - **Resource:** `arn:aws:sqs:region:account_id:queue_name`

- **[`PurgeQueue`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_PurgeQueue.html)**
  - **Permission cần thiết:** `sqs:PurgeQueue`
  - **Resource:** `arn:aws:sqs:region:account_id:queue_name`

- **[`ReceiveMessage`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_ReceiveMessage.html)**
  - **Permission cần thiết:** `sqs:ReceiveMessage`
  - **Resource:** `arn:aws:sqs:region:account_id:queue_name`

- **[`RemovePermission`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_RemovePermission.html)**
  - **Permission cần thiết:** `sqs:RemovePermission`
  - **Resource:** `arn:aws:sqs:region:account_id:queue_name`

- **[`SendMessage`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_SendMessage.html)**
  - **Permission cần thiết:** `sqs:SendMessage`
  - **Resource:** `arn:aws:sqs:region:account_id:queue_name`

- **[`SendMessageBatch`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_SendMessageBatch.html)**

- **[`SetQueueAttributes`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_SetQueueAttributes.html)**
  - **Permission cần thiết:** `sqs:SetQueueAttributes`
  - **Resource:** `arn:aws:sqs:region:account_id:queue_name`

- **[`StartMessageMoveTask`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_StartMessageMoveTask.html)**
  - **Permission cần thiết:** `sqs:StartMessageMoveTask` / **Resource:** `arn:aws:sqs:region:account_id:source_queue_name`
  - **Permission cần thiết:** `sqs:ReceiveMessage`
  - **Permission cần thiết:** `sqs:DeleteMessage`
  - **Permission cần thiết:** `sqs:GetQueueAttributes`
  - **Permission cần thiết:** `sqs:SendMessage` / **Resource:** `arn:aws:sqs:region:account_id:source_queue_name`

- **[`TagQueue`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_TagQueue.html)**
  - **Permission cần thiết:** `sqs:TagQueue`
  - **Resource:** `arn:aws:sqs:region:account_id:queue_name`

- **[`UntagQueue`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_UntagQueue.html)**
  - **Permission cần thiết:** `sqs:UntagQueue`
  - **Resource:** `arn:aws:sqs:region:account_id:queue_name`

> **Ghi chú của người dịch:**
>
> - Ba action batch (`ChangeMessageVisibilityBatch`, `DeleteMessageBatch`, `SendMessageBatch`) bị để trống trong bản gốc. Không có permission `...Batch` riêng; batch action dùng permission của action đơn tương ứng: `sqs:ChangeMessageVisibility`, `sqs:DeleteMessage`, `sqs:SendMessage`.
> - Ở `StartMessageMoveTask`, "source queue" ở đây là **DLQ** (nơi message được chuyển đi). Permission `sqs:SendMessage` phải được cấp trên **destination queue**, không phải `source_queue_name` như bản gốc ghi — xem danh sách permission redrive ở trang [Troubleshoot DLQ and DLQ redrive issues](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/troubleshooting-dlq-redrive.html).

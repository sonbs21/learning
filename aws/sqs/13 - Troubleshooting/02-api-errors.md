# Xử lý lỗi API của Amazon SQS (Troubleshoot Amazon SQS API errors)

> Nguồn: [Troubleshoot Amazon SQS API errors](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/troubleshooting-api-errors.html)

Các chủ đề sau đề cập đến những lỗi phổ biến nhất được trả về khi gọi Amazon SQS API, và cách xử lý chúng.

## Lỗi QueueDoesNotExist (QueueDoesNotExist error)

Lỗi này được trả về khi service Amazon SQS không tìm thấy queue được nhắc tới trong action của Amazon SQS.

**Nguyên nhân có thể và cách khắc phục (Possible causes and mitigations):**

- **Sai region (Incorrect region):** Xem lại cấu hình Amazon SQS client để xác nhận bạn đã cấu hình đúng Region trên client. Khi bạn không cấu hình Region trên client, SDK hoặc AWS CLI sẽ chọn Region từ [file cấu hình (configuration file)](https://docs.aws.amazon.com/cli/latest/userguide/cli-configure-files.html) hoặc biến môi trường. Nếu SDK không tìm thấy Region trong file cấu hình, SDK sẽ đặt Region mặc định là us-east-1.
- **Queue có thể vừa bị xóa (Queue might be recently deleted):** Nếu queue đã bị xóa trước khi thực hiện lời gọi API, lời gọi API sẽ trả về lỗi này. Hãy kiểm tra CloudTrail xem có thao tác [DeleteQueue](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_DeleteQueue.html) nào trước thời điểm xảy ra lỗi không.
- **Vấn đề về permission (Permission issues):** Nếu AWS Identity and Access Management (IAM) user hoặc role gửi request không có các permission cần thiết, bạn có thể nhận được lỗi sau:

  ```
  The specified queue does not exist or you do not have access to it.
  ```

  Hãy kiểm tra permission, và thực hiện lời gọi API với permission đúng.

Để biết thêm chi tiết về cách xử lý lỗi `QueueDoesNotExist`, xem [How do I troubleshoot the QueueDoesNotExist error when I make API calls to my Amazon SQS queue?](https://repost.aws/knowledge-center/sqs-queuedoesnotexist-errors) trong *AWS Knowledge Center Guide*.

## Lỗi InvalidAttributeValue (InvalidAttributeValue error)

Lỗi này được trả về khi cập nhật resource policy hoặc các property của Amazon SQS queue với một policy hoặc principal không đúng.

**Nguyên nhân có thể và cách khắc phục (Possible causes and mitigations):**

- **Resource policy không hợp lệ (Invalid resource policy):** Kiểm tra xem resource policy có đủ tất cả các trường bắt buộc không. Để biết thêm thông tin, xem [IAM JSON policy elements reference](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_elements.html) và [Validating IAM policies](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies_policy-validator.html). Bạn cũng có thể dùng [IAM policy generator](https://docs.aws.amazon.com/IAM/latest/UserGuide/access-analyzer-policy-generation.html) để tạo và kiểm thử một Amazon SQS resource policy. Hãy đảm bảo policy ở định dạng JSON.
- **Principal không hợp lệ (Invalid principal):** Đảm bảo element `Principal` tồn tại trong resource policy và giá trị của nó hợp lệ. Nếu element `Principal` trong Amazon SQS resource policy chứa một IAM entity, hãy đảm bảo entity đó tồn tại trước khi dùng policy. Amazon SQS sẽ validate resource policy và kiểm tra IAM entity. Nếu IAM entity không tồn tại, bạn sẽ nhận được lỗi. Để xác nhận các IAM entity, hãy dùng các API [`GetRole`](https://docs.aws.amazon.com/IAM/latest/APIReference/API_GetRole.html) và [`GetUser`](https://docs.aws.amazon.com/IAM/latest/APIReference/API_GetUser.html).

Để biết thêm thông tin về cách xử lý lỗi `InvalidAttributeValue`, xem [How do I troubleshoot the QueueDoesNotExist error when I make API calls to my Amazon SQS queue?](https://repost.aws/knowledge-center/sqs-invalid-parameter-policy) trong *AWS Knowledge Center Guide*.

> **Ghi chú của người dịch:** tên link ở trên trong bản gốc bị sai (nói về `QueueDoesNotExist`), nhưng URL thực tế trỏ tới bài về lỗi invalid parameter/policy, đúng với chủ đề `InvalidAttributeValue`.

## Lỗi ReceiptHandle (ReceiptHandle error)

Khi gọi API [`DeleteMessage`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_DeleteMessage.html), lỗi `ReceiptHandleIsInvalid` hoặc `InvalidParameterValue` có thể được trả về nếu receipt handle không đúng hoặc đã hết hạn.

- **Lỗi ReceiptHandleIsInvalid (ReceiptHandleIsInvalid error):** Nếu receipt handle không đúng, bạn sẽ nhận được lỗi tương tự ví dụ sau:

  ```
  An error occurred (ReceiptHandleIsInvalid) when calling the DeleteMessage operation: The input receipt handle <YOUR RECEIPT HANDLE> is not a valid receipt handle.
  ```

- **Lỗi InvalidParameterValue (InvalidParameterValue error):** Nếu receipt handle đã hết hạn, bạn sẽ nhận được lỗi tương tự ví dụ sau:

  ```
  An error occurred (InvalidParameterValue) when calling the DeleteMessage operation: Value <YOUR RECEIPT HANDLE> for parameter ReceiptHandle is invalid. Reason: The receipt handle has expired.
  ```

**Nguyên nhân có thể và cách khắc phục (Possible causes and mitigations):**

Receipt handle được tạo cho mỗi message được nhận, và chỉ có hiệu lực trong khoảng thời gian visibility timeout. Khi visibility timeout hết hạn, message trở nên hiển thị (visible) trở lại trong queue cho các consumer. Khi consumer nhận lại message đó, bạn sẽ nhận được một receipt handle mới. Để tránh lỗi receipt handle không đúng hoặc hết hạn, hãy dùng đúng receipt handle để xóa message trong khoảng thời gian visibility timeout của Amazon SQS queue.

Để biết thêm thông tin về cách xử lý lỗi `ReceiptHandle`, xem [How do I troubleshoot "ReceiptHandleIsInvalid" and "InvalidParameterValue" errors when I use the Amazon SQS DeleteMessage API call?](https://repost.aws/knowledge-center/sqs-receipt-handle-error) trong *AWS Knowledge Center Guide*.

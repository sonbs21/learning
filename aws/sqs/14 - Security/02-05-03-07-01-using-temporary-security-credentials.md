# Dùng credentials bảo mật tạm thời với Amazon SQS (Using temporary security credentials with Amazon SQS)

> Nguồn: [Using temporary security credentials with Amazon SQS](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-using-temporary-security-credentials.html)

Ngoài việc tạo user với security credentials riêng, IAM còn cho phép bạn cấp security credentials tạm thời (temporary security credentials) cho bất kỳ user nào, cho phép user truy cập các AWS service và resource của bạn. Bạn có thể quản lý các user có AWS account. Bạn cũng có thể quản lý các user cho hệ thống của bạn mà không có AWS account (federated user). Ngoài ra, các ứng dụng bạn tạo để truy cập AWS resource cũng có thể được coi là "user".

Bạn có thể dùng các security credentials tạm thời này để gửi request tới Amazon SQS. Các thư viện API tính giá trị chữ ký (signature) cần thiết bằng các credentials đó để xác thực request của bạn. Nếu bạn gửi request bằng credentials đã hết hạn, Amazon SQS sẽ từ chối request.

> **Lưu ý (Note)**
>
> Bạn không thể đặt policy dựa trên credentials tạm thời.

## Điều kiện tiên quyết (Prerequisites)

1. Dùng IAM để tạo security credentials tạm thời:
   - Security token
   - Access Key ID
   - Secret Access Key

2. Chuẩn bị chuỗi cần ký (string to sign) với Access Key ID tạm thời và security token.

3. Dùng Secret Access Key tạm thời thay cho Secret Access Key của bạn để ký Query API request.

> **Lưu ý (Note)**
>
> Khi gửi Query API request đã ký, hãy dùng Access Key ID tạm thời thay cho Access Key ID của bạn và đính kèm security token. Để biết thêm thông tin về việc IAM hỗ trợ security credentials tạm thời, xem [Granting Temporary Access to Your AWS Resources](https://docs.aws.amazon.com/IAM/latest/UserGuide/TokenBasedAuth.html) trong *IAM User Guide*.

## Để gọi một Amazon SQS Query API action bằng security credentials tạm thời (To call an Amazon SQS Query API action using temporary security credentials)

1. Yêu cầu một security token tạm thời bằng AWS Identity and Access Management. Để biết thêm thông tin, xem [Creating Temporary Security Credentials to Enable Access for IAM Users](https://docs.aws.amazon.com/IAM/latest/UserGuide/CreatingSessionTokens.html) trong *IAM User Guide*.

   IAM trả về một security token, một Access Key ID và một Secret Access Key.

2. Chuẩn bị query bằng Access Key ID tạm thời thay cho Access Key ID của bạn và đính kèm security token. Ký request bằng Secret Access Key tạm thời thay cho của bạn.

3. Gửi query string đã ký kèm Access Key ID tạm thời và security token.

   Ví dụ sau minh họa cách dùng security credentials tạm thời để xác thực một Amazon SQS request. Cấu trúc của `AUTHPARAMS` phụ thuộc vào chữ ký của API request. Để biết thêm thông tin, xem [Signing AWS API Requests](https://docs.aws.amazon.com/general/latest/gr/signing_aws_api_requests.html) trong *Amazon Web Services General Reference*.

   ```
   https://sqs.us-east-2.amazonaws.com/
   ?Action=CreateQueue
   &DefaultVisibilityTimeout=40
   &QueueName=MyQueue
   &Attribute.1.Name=VisibilityTimeout
   &Attribute.1.Value=40
   &Expires=2020-12-18T22%3A52%3A43PST
   &SecurityToken=wJalrXUtnFEMI/K7MDENG/bPxRfiCYEXAMPLEKEY
   &AWSAccessKeyId=AKIAIOSFODNN7EXAMPLE
   &Version=2012-11-05
   &AUTHPARAMS
   ```

   Ví dụ sau dùng security credentials tạm thời để gửi hai message bằng action `SendMessageBatch`.

   ```
   https://sqs.us-east-2.amazonaws.com/
   ?Action=SendMessageBatch
   &SendMessageBatchRequestEntry.1.Id=test_msg_001
   &SendMessageBatchRequestEntry.1.MessageBody=test%20message%20body%201
   &SendMessageBatchRequestEntry.2.Id=test_msg_002
   &SendMessageBatchRequestEntry.2.MessageBody=test%20message%20body%202
   &SendMessageBatchRequestEntry.2.DelaySeconds=60
   &Expires=2020-12-18T22%3A52%3A43PST
   &SecurityToken=je7MtGbClwBF/2Zp9Utk/h3yCo8nvbEXAMPLEKEY
   &AWSAccessKeyId=AKIAI44QH8DHBEXAMPLE
   &Version=2012-11-05
   &AUTHPARAMS
   ```

> **Ghi chú của người dịch:** các ví dụ dùng kiểu ký Query API cũ (`AWSAccessKeyId`, `Expires`). Với Signature Version 4 hiện nay, security token được gửi qua tham số `X-Amz-Security-Token` (hoặc header cùng tên), và SDK/CLI tự xử lý việc này khi bạn cấu hình credentials tạm thời. Ngoài ra, tham số `DefaultVisibilityTimeout` trong ví dụ `CreateQueue` là tham số cũ; cách hiện hành là dùng attribute `VisibilityTimeout` (như cặp `Attribute.1.*` ngay bên dưới). Request `SendMessageBatch` thực tế cần gửi tới queue URL (hoặc có tham số `QueueUrl`), không phải endpoint gốc.

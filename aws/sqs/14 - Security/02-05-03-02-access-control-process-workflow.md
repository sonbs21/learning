# Quy trình kiểm soát truy cập của Amazon SQS (Amazon SQS access control process workflow)

> Nguồn: [Amazon SQS access control process workflow](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-creating-custom-policies-process-workflow.html)

Sơ đồ sau mô tả quy trình chung của việc kiểm soát truy cập bằng Amazon SQS access policy language.

![Quy trình chung của việc kiểm soát truy cập bằng Amazon SQS access policy language.](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/images/AccessPolicyLanguage_Basic_Flow.png)

1. Bạn viết một Amazon SQS policy cho queue của mình.
2. Bạn upload policy lên AWS. AWS service cung cấp API để bạn upload policy. Ví dụ, bạn dùng action `SetQueueAttributes` của Amazon SQS để upload policy cho một Amazon SQS queue cụ thể.
3. Ai đó gửi request để dùng Amazon SQS queue của bạn.
4. Amazon SQS xem xét tất cả các Amazon SQS policy hiện có và xác định policy nào áp dụng.
5. Amazon SQS đánh giá các policy và xác định requester có được phép dùng queue của bạn hay không.
6. Dựa trên kết quả đánh giá policy, Amazon SQS hoặc trả về lỗi `Access denied` cho requester, hoặc tiếp tục xử lý request.

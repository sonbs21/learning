# Kiến trúc kiểm soát truy cập của Amazon SQS (Amazon SQS access control architecture)

> Nguồn: [Amazon SQS access control architecture](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-creating-custom-policies-architecture.html)

Sơ đồ sau mô tả cơ chế kiểm soát truy cập cho các resource Amazon SQS của bạn.

![Mô tả cơ chế kiểm soát truy cập cho các resource Amazon SQS.](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/images/AccessPolicyLanguage_Arch_Overview.png)

1. Bạn — chủ sở hữu resource (resource owner).
2. Các resource của bạn nằm trong AWS service (ví dụ, các Amazon SQS queue).
3. Các policy của bạn. Nên có một policy cho mỗi resource. AWS service cung cấp API để bạn upload và quản lý policy.
4. Các requester và các request gửi đến AWS service của họ.
5. Đoạn code đánh giá (evaluation code) của access policy language. Đây là tập code bên trong AWS service, đánh giá các request gửi đến dựa trên các policy áp dụng và xác định requester có được phép truy cập resource hay không.

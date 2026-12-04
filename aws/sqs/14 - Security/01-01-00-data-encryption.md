# Mã hóa dữ liệu trong Amazon SQS (Data encryption in Amazon SQS)

> Nguồn: [Data encryption in Amazon SQS](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-data-encryption.html)

Bảo vệ dữ liệu (data protection) là việc bảo vệ dữ liệu khi đang truyền (in-transit – khi dữ liệu đi tới và đi từ Amazon SQS) và khi đang lưu trữ (at rest – khi dữ liệu được lưu trên đĩa trong các data center của Amazon SQS). Bạn có thể bảo vệ dữ liệu đang truyền bằng Secure Sockets Layer (SSL) hoặc mã hóa phía client (client-side encryption). Theo mặc định, Amazon SQS lưu message và file bằng mã hóa đĩa (disk encryption). Bạn có thể bảo vệ dữ liệu đang lưu trữ bằng cách yêu cầu Amazon SQS mã hóa message trước khi lưu vào hệ thống file đã mã hóa trong các data center của nó. Amazon SQS khuyến nghị dùng SSE để tối ưu việc mã hóa dữ liệu.

**Các chủ đề (Topics)**

- [Encryption at rest](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-server-side-encryption.html)
- [Key management](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-key-management.html)

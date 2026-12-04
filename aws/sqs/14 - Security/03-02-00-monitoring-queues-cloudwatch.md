# Theo dõi Amazon SQS queue bằng CloudWatch (Monitoring Amazon SQS queues using CloudWatch)

> Nguồn: [Monitoring Amazon SQS queues using CloudWatch](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/monitoring-using-cloudwatch.html)

Amazon SQS và Amazon CloudWatch được tích hợp với nhau nên bạn có thể dùng CloudWatch để xem và phân tích metric của các Amazon SQS queue. Bạn có thể xem và phân tích metric của queue từ [Amazon SQS console](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-access-metrics.html#access-cloudwatch-metrics-sqs-console), [CloudWatch console](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-access-metrics.html#access-metrics-cloudwatch-console), bằng [AWS CLI](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-access-metrics.html#access-cloudwatch-metrics-cli), hoặc bằng [CloudWatch API](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-access-metrics.html#access-metrics-cloudwatch-api). Bạn cũng có thể [đặt CloudWatch alarm](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/set-cloudwatch-alarms-for-metrics.html) cho các metric của Amazon SQS.

CloudWatch metric của Amazon SQS queue được tự động thu thập và đẩy lên CloudWatch theo chu kỳ một phút. Các metric này được thu thập trên tất cả queue đáp ứng tiêu chí *active (đang hoạt động)* của CloudWatch. CloudWatch coi một queue là active trong tối đa sáu giờ nếu nó chứa bất kỳ message nào, hoặc nếu có bất kỳ action nào truy cập nó.

Khi một Amazon SQS queue không hoạt động quá sáu giờ, service Amazon SQS được coi là đang "ngủ" (asleep) và ngừng gửi metric tới service CloudWatch. Dữ liệu bị thiếu, hoặc dữ liệu biểu thị giá trị 0, sẽ không thể hiển thị trong CloudWatch metric của Amazon SQS cho khoảng thời gian queue không hoạt động.

> **Lưu ý (Note)**
>
> - Một Amazon SQS queue có thể được kích hoạt (activated) ngay cả khi user gọi API tới queue không có quyền và request thất bại.
> - Amazon SQS console thực hiện một API call [`GetQueueAttributes`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_GetQueueAttributes.html) khi trang của queue được mở. Request `GetQueueAttributes` này kích hoạt queue.
> - Có độ trễ tối đa 15 phút trong CloudWatch metric khi một queue được kích hoạt từ trạng thái không hoạt động.
> - Không tính phí cho các Amazon SQS metric được báo cáo trong CloudWatch. Chúng được cung cấp như một phần của service Amazon SQS.
> - CloudWatch metric được hỗ trợ cho cả standard queue và FIFO queue.

**Các chủ đề (Topics)**

- [Accessing CloudWatch metrics for Amazon SQS](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-access-metrics.html)
- [Creating CloudWatch alarms for Amazon SQS metrics](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/set-cloudwatch-alarms-for-metrics.html)
- [Available CloudWatch metrics for Amazon SQS](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-available-cloudwatch-metrics.html)

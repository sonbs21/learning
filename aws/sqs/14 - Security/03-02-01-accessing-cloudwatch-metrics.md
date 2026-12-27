# Truy cập CloudWatch metric của Amazon SQS (Accessing CloudWatch metrics for Amazon SQS)

> Nguồn: [Accessing CloudWatch metrics for Amazon SQS](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-access-metrics.html)

Amazon SQS và Amazon CloudWatch được tích hợp với nhau nên bạn có thể dùng CloudWatch để xem và phân tích metric của các Amazon SQS queue. Bạn có thể xem và phân tích metric của queue từ [Amazon SQS console](#dùng-amazon-sqs-console-using-the-amazon-sqs-console), [CloudWatch console](#dùng-amazon-cloudwatch-console-using-the-amazon-cloudwatch-console), bằng [AWS CLI](#dùng-aws-command-line-interface-using-the-aws-command-line-interface), hoặc bằng [CloudWatch API](#dùng-cloudwatch-api-using-the-cloudwatch-api). Bạn cũng có thể [đặt CloudWatch alarm](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/set-cloudwatch-alarms-for-metrics.html) cho các metric của Amazon SQS.

## Dùng Amazon SQS console (Using the Amazon SQS console)

Dùng Amazon SQS console để truy cập và phân tích metric của tối đa 10 Amazon SQS queue.

1. Đăng nhập [Amazon SQS console](https://console.aws.amazon.com/sqs/).

2. Trong danh sách queue, chọn (tick) các ô của những queue bạn muốn xem metric. Bạn có thể hiển thị metric cho tối đa 10 queue.

3. Chọn tab **Monitoring**.

   Nhiều biểu đồ được hiển thị trong phần **SQS metrics**.

4. Để hiểu một biểu đồ cụ thể biểu thị gì, di chuột lên biểu tượng thông tin (ⓘ) bên cạnh biểu đồ, hoặc xem [Available CloudWatch metrics for Amazon SQS](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-available-cloudwatch-metrics.html).

5. Để đổi khoảng thời gian (time range) cho tất cả biểu đồ cùng lúc, ở **Time Range**, chọn khoảng thời gian mong muốn (ví dụ, **Last Hour**).

6. Để xem thêm thống kê cho một biểu đồ riêng lẻ, chọn biểu đồ đó.

7. Trong hộp thoại **CloudWatch Monitoring Details**, chọn một **Statistic** (ví dụ, **Sum**). Để xem danh sách statistic được hỗ trợ, xem [Available CloudWatch metrics for Amazon SQS](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-available-cloudwatch-metrics.html).

8. Để đổi khoảng thời gian và chu kỳ mà một biểu đồ riêng lẻ hiển thị (ví dụ, hiển thị 24 giờ qua thay vì 5 phút qua, hoặc hiển thị theo từng giờ thay vì từng 5 phút), khi hộp thoại của biểu đồ vẫn đang mở, ở **Time Range** chọn khoảng thời gian mong muốn (ví dụ, **Last 24 Hours**). Ở **Period**, chọn chu kỳ mong muốn trong khoảng thời gian đã chỉ định (ví dụ, **1 Hour**). Khi xem xong, chọn **Close**.

9. (Tùy chọn) Để dùng thêm các tính năng của CloudWatch, trên tab **Monitoring**, chọn **View all CloudWatch metrics**, rồi làm theo hướng dẫn ở phần [Dùng Amazon CloudWatch console](#dùng-amazon-cloudwatch-console-using-the-amazon-cloudwatch-console).

## Dùng Amazon CloudWatch console (Using the Amazon CloudWatch console)

Dùng CloudWatch console để truy cập và phân tích metric của Amazon SQS.

1. Đăng nhập [CloudWatch console](https://console.aws.amazon.com/cloudwatch/).

2. Trên thanh điều hướng, chọn **Metrics**.

3. Chọn metric namespace **SQS**.

   ![CloudWatch console hiển thị tab All Metrics với Amazon SQS được đánh dấu.](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/images/sqs-cloudwatch-queue-metrics-namespace.png)

4. Chọn metric dimension **Queue Metrics**.

   ![CloudWatch console hiển thị tab All Metrics với Queue Metrics được đánh dấu.](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/images/sqs-cloudwatch-queue-metrics-dimension.png)

5. Bây giờ bạn có thể xem xét các metric Amazon SQS:
   - Để sắp xếp metric, dùng tiêu đề cột.
   - Để vẽ biểu đồ một metric, chọn ô bên cạnh metric đó.
   - Để lọc theo metric, chọn tên metric rồi chọn **Add to search**.

   ![CloudWatch console với Add to search được đánh dấu trong menu tên metric.](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/images/sqs-cloudwatch-queue-metrics-examine.png)

Để biết thêm thông tin và các tùy chọn khác, xem [Graph Metrics](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/graph_metrics.html) và [Using Amazon CloudWatch Dashboards](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/CloudWatch_Dashboards.html) trong *Amazon CloudWatch User Guide*.

## Dùng AWS Command Line Interface (Using the AWS Command Line Interface)

Để truy cập metric Amazon SQS bằng AWS CLI, chạy lệnh [`get-metric-statistics`](https://docs.aws.amazon.com/cli/latest/reference/cloudwatch/get-metric-statistics.html).

Để biết thêm thông tin, xem [Get Statistics for a Metric](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/getting-metric-statistics.html) trong *Amazon CloudWatch User Guide*.

## Dùng CloudWatch API (Using the CloudWatch API)

Để truy cập metric Amazon SQS bằng CloudWatch API, dùng action [`GetMetricStatistics`](https://docs.aws.amazon.com/AmazonCloudWatch/latest/APIReference/API_GetMetricStatistics.html).

Để biết thêm thông tin, xem [Get Statistics for a Metric](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/getting-metric-statistics.html) trong *Amazon CloudWatch User Guide*.

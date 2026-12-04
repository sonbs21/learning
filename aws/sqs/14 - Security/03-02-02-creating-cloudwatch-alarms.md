# Tạo CloudWatch alarm cho metric của Amazon SQS (Creating CloudWatch alarms for Amazon SQS metrics)

> Nguồn: [Creating CloudWatch alarms for Amazon SQS metrics](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/set-cloudwatch-alarms-for-metrics.html)

CloudWatch cho phép bạn kích hoạt alarm khi một metric đạt tới ngưỡng chỉ định. Ví dụ, bạn có thể tạo alarm cho metric `NumberOfMessagesSent`: nếu có hơn 100 message được gửi tới queue `MyQueue` trong 1 giờ, một email thông báo sẽ được gửi đi. Để biết thêm thông tin, xem [Creating Amazon CloudWatch Alarms](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/AlarmThatSendsEmail.html) trong *Amazon CloudWatch User Guide*.

1. Đăng nhập AWS Management Console và mở CloudWatch console tại [https://console.aws.amazon.com/cloudwatch/](https://console.aws.amazon.com/cloudwatch/).

2. Chọn **Alarms**, rồi chọn **Create Alarm**.

3. Trong phần **Select Metric** của hộp thoại **Create Alarm**, chọn **Browse Metrics**, **SQS**.

4. Với **SQS > Queue Metrics**, chọn **QueueName** và **Metric Name** muốn đặt alarm, rồi chọn **Next**. Để xem danh sách metric có sẵn, xem [Available CloudWatch metrics for Amazon SQS](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-available-cloudwatch-metrics.html).

   Trong ví dụ sau, lựa chọn là alarm cho metric `NumberOfMessagesSent` của queue `MyQueue`. Alarm kích hoạt khi số message đã gửi vượt quá 100.

5. Trong phần **Define Alarm** của hộp thoại **Create Alarm**, làm như sau:

   1. Ở **Alarm Threshold**, nhập **Name** và **Description** cho alarm.

   2. Đặt **is** thành **> 100**.

   3. Đặt **for** thành **1 out of 1 datapoints**.

   4. Ở **Alarm preview**, đặt **Period** thành **1 Hour**.

   5. Đặt **Statistic** thành **Standard**, **Sum**.

   6. Ở **Actions**, đặt **Whenever this alarm** thành **State is ALARM**.

      Nếu muốn CloudWatch gửi thông báo khi alarm được kích hoạt, chọn một Amazon SNS topic có sẵn hoặc chọn **New list** và nhập các địa chỉ email cách nhau bằng dấu phẩy.

      > **Lưu ý (Note)**
      >
      > Nếu bạn tạo một Amazon SNS topic mới, các địa chỉ email phải được xác minh (verify) trước khi nhận được thông báo. Nếu trạng thái alarm thay đổi trước khi email được xác minh, thông báo sẽ không được gửi.

6. Chọn **Create Alarm**.

   Alarm được tạo.

> **Ghi chú của người dịch:** các bước trên mô tả giao diện CloudWatch console cũ (hộp thoại **Create Alarm** / **Define Alarm**). Console hiện tại dùng wizard nhiều bước (**Specify metric and conditions** → **Configure actions** → **Add name and description** → **Preview and create**), nhưng các thiết lập (threshold `> 100`, period 1 giờ, statistic Sum, action gửi SNS) vẫn tương ứng.

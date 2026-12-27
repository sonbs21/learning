# Create a target tracking scaling policy using metric math

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Create a target tracking scaling policy using metric math**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/ec2-auto-scaling-target-tracking-metric-math.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *Metric math*, *time series*, *backlog*, tên metric, lệnh CLI và JSON giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [08-06-01-00-as-scaling-target-tracking.md](08-06-01-00-as-scaling-target-tracking.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Ví dụ: Amazon SQS queue backlog trên mỗi instance](#1-ví-dụ-amazon-sqs-queue-backlog-trên-mỗi-instance)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Với metric math, bạn có thể query nhiều CloudWatch metric và dùng math expression để tạo time series mới dựa trên các metric này. Bạn có thể trực quan hóa các time series kết quả trên CloudWatch console và thêm chúng vào dashboard. Để biết thêm về metric math, xem [Using metric math](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/using-metric-math.html) trong *Amazon CloudWatch User Guide*.

Các lưu ý sau áp dụng cho metric math expression:

- Bạn có thể query bất kỳ CloudWatch metric nào có sẵn. Mỗi metric là một tổ hợp duy nhất của metric name, namespace, và không hoặc nhiều dimension.
- Bạn có thể dùng bất kỳ toán tử số học nào (+ - * / ^), hàm thống kê (như AVG hoặc SUM), hoặc hàm khác mà CloudWatch hỗ trợ.
- Bạn có thể dùng cả metric lẫn kết quả của các math expression khác trong công thức của math expression.
- Mọi expression dùng trong metric specification cuối cùng phải trả về **một** time series duy nhất.
- Bạn có thể xác minh một metric math expression hợp lệ bằng CloudWatch console hoặc CloudWatch API [GetMetricData](https://docs.aws.amazon.com/AmazonCloudWatch/latest/APIReference/API_GetMetricData.html).

**💡 Giải thích thêm**

| Được | Ràng buộc |
|---|---|
| Query mọi CloudWatch metric (name + namespace + dimension) | Kết quả cuối cùng: **một** time series |
| Toán tử `+ - * / ^`, hàm như AVG, SUM | Kiểm tra hợp lệ qua console hoặc `GetMetricData` |
| Lồng expression vào expression | |

---

## 1. Ví dụ: Amazon SQS queue backlog trên mỗi instance

**📘 Theo docs AWS**

Để tính Amazon SQS queue backlog trên mỗi instance, lấy số message xấp xỉ có sẵn để nhận từ queue và chia cho running capacity của Auto Scaling group, tức số instance ở trạng thái `InService`. Để biết thêm, xem [Scaling policy based on Amazon SQS](08-06-04-00-as-using-sqs-queue.md).

Logic của expression là:

`sum of (number of messages in the queue)/(number of InService instances)`

Khi đó thông tin CloudWatch metric của bạn như sau.

| ID | CloudWatch metric | Statistic | Period |
|---|---|---|---|
| m1 | ApproximateNumberOfMessagesVisible | Sum | 1 phút |
| m2 | GroupInServiceInstances | Average | 1 phút |

ID và expression metric math của bạn như sau.

| ID | Expression |
|---|---|
| e1 | (m1)/(m2) |

Sơ đồ sau minh họa kiến trúc cho metric này:

![Sơ đồ kiến trúc Amazon EC2 Auto Scaling dùng queue](https://docs.aws.amazon.com/autoscaling/ec2/userguide/images/sqs-as-custom-metric-diagram.png)

**Để dùng metric math này tạo target tracking scaling policy (AWS CLI)**

1. Lưu metric math expression như một phần của customized metric specification trong file JSON tên `config.json`.

   Dùng ví dụ sau để bắt đầu. Thay mỗi giá trị mẫu bằng thông tin của bạn.

   ```json
   {
       "CustomizedMetricSpecification": {
           "Metrics": [
               {
                   "Label": "Get the queue size (the number of messages waiting to be processed)",
                   "Id": "m1",
                   "MetricStat": {
                       "Metric": {
                           "MetricName": "ApproximateNumberOfMessagesVisible",
                           "Namespace": "AWS/SQS",
                           "Dimensions": [
                               {
                                   "Name": "QueueName",
                                   "Value": "my-queue"
                               }
                           ]
                       },
                       "Stat": "Sum"
                   },
                   "ReturnData": false
               },
               {
                   "Label": "Get the group size (the number of InService instances)",
                   "Id": "m2",
                   "MetricStat": {
                       "Metric": {
                           "MetricName": "GroupInServiceInstances",
                           "Namespace": "AWS/AutoScaling",
                           "Dimensions": [
                               {
                                   "Name": "AutoScalingGroupName",
                                   "Value": "my-asg"
                               }
                           ]
                       },
                       "Stat": "Average"
                   },
                   "ReturnData": false
               },
               {
                   "Label": "Calculate the backlog per instance",
                   "Id": "e1",
                   "Expression": "m1 / m2",
                   "ReturnData": true
               }
           ]
       },
       "TargetValue": 100
   }
   ```

   Để biết thêm, xem [TargetTrackingConfiguration](https://docs.aws.amazon.com/autoscaling/ec2/APIReference/API_TargetTrackingConfiguration.html) trong *Amazon EC2 Auto Scaling API Reference*.

   > **Lưu ý**
   > Sau đây là một số tài nguyên bổ sung có thể giúp bạn tìm metric name, namespace, dimension và statistic của CloudWatch metric:
   > - Để biết các metric có sẵn của dịch vụ AWS, xem [AWS services that publish CloudWatch metrics](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/aws-services-cloudwatch-metrics.html) trong *Amazon CloudWatch User Guide*.
   > - Để lấy chính xác metric name, namespace và dimension (nếu có) của một CloudWatch metric bằng AWS CLI, xem [list-metrics](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/cloudwatch/list-metrics.html).
2. Để tạo policy này, chạy lệnh [put-scaling-policy](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/put-scaling-policy.html) với file JSON làm input, như ví dụ sau.

   ```bash
   aws autoscaling put-scaling-policy --policy-name sqs-backlog-target-tracking-scaling-policy \
     --auto-scaling-group-name my-asg --policy-type TargetTrackingScaling \
     --target-tracking-configuration file://config.json
   ```

   Nếu thành công, lệnh này trả về Amazon Resource Name (ARN) của policy và ARN của hai CloudWatch alarm được tạo thay bạn.

   ```json
   {
       "PolicyARN": "arn:aws:autoscaling:us-west-2:123456789012:scalingPolicy:228f02c2-c665-4bfd-aaac-8b04080bea3c:autoScalingGroupName/my-asg:policyName/sqs-backlog-target-tracking-scaling-policy",
       "Alarms": [
           {
               "AlarmARN": "arn:aws:cloudwatch:us-west-2:123456789012:alarm:TargetTracking-my-asg-AlarmHigh-fc0e4183-23ac-497e-9992-691c9980c38e",
               "AlarmName": "TargetTracking-my-asg-AlarmHigh-fc0e4183-23ac-497e-9992-691c9980c38e"
           },
           {
               "AlarmARN": "arn:aws:cloudwatch:us-west-2:123456789012:alarm:TargetTracking-my-asg-AlarmLow-61a39305-ed0c-47af-bd9e-471a352ee1a2",
               "AlarmName": "TargetTracking-my-asg-AlarmLow-61a39305-ed0c-47af-bd9e-471a352ee1a2"
           }
       ]
   }
   ```

   > **Lưu ý**
   > Nếu lệnh này báo lỗi, hãy đảm bảo bạn đã cập nhật AWS CLI cục bộ lên phiên bản mới nhất.

**💡 Giải thích thêm**

```
m1 = ApproximateNumberOfMessagesVisible (Sum)      ← số message đang chờ trong queue
m2 = GroupInServiceInstances (Average)             ← số instance InService
e1 = m1 / m2  (ReturnData: true)                   ← backlog trên mỗi instance, dùng để scale
TargetValue 100 → giữ khoảng 100 message chờ trên mỗi instance
```

Chỉ `e1` có `ReturnData: true`, đúng ràng buộc "cuối cùng trả về một time series" ở phần mở đầu.

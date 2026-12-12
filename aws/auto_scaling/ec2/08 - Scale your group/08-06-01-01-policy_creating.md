# Create a target tracking scaling policy

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Create a target tracking scaling policy**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/policy_creating.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Lệnh CLI, JSON và tên trường trên console giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [08-06-01-00-as-scaling-target-tracking.md](08-06-01-00-as-scaling-target-tracking.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Console](#1-console)
2. [AWS CLI](#2-aws-cli)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Để tạo target tracking scaling policy cho Auto Scaling group, dùng một trong các cách sau.

Trước khi bắt đầu, hãy xác nhận metric bạn muốn dùng có sẵn theo khoảng 1 phút (so với khoảng mặc định 5 phút của Amazon EC2 metric).

---

## 1. Console

**📘 Theo docs AWS**

**Để tạo target tracking scaling policy cho Auto Scaling group mới**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/), và chọn **Auto Scaling Groups** ở navigation pane.
2. Chọn **Create Auto Scaling group**.
3. Ở Bước 1, 2 và 3, chọn các tùy chọn mong muốn và tiếp tục tới **Step 4: Configure group size and scaling policies**.
4. Dưới **Scaling**, chỉ định khoảng bạn muốn scale bằng cách cập nhật **Min desired capacity** và **Max desired capacity**. Hai thiết lập này cho phép Auto Scaling group scale động. Để biết thêm, xem [Set scaling limits for your Auto Scaling group](08-02-asg-capacity-limits.md).
5. Dưới **Automatic scaling**, chọn **Target tracking scaling policy**.
6. Để định nghĩa policy, làm như sau:
   1. Chỉ định tên cho policy.
   2. Ở **Metric type**, chọn một metric.

      Nếu chọn **Application Load Balancer request count per target**, chọn một target group ở **Target group**.
   3. Chỉ định **Target value** cho metric.
   4. (Tùy chọn) Ở **Instance warmup**, cập nhật giá trị instance warmup khi cần.
   5. (Tùy chọn) Chọn **Disable scale in to create only a scale-out policy**. Việc này cho phép bạn tạo một scale-in policy riêng thuộc loại khác nếu muốn.
7. Tiếp tục tạo Auto Scaling group. Scaling policy sẽ được tạo sau khi Auto Scaling group được tạo.

**Để tạo target tracking scaling policy cho Auto Scaling group hiện có**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/), và chọn **Auto Scaling Groups** ở navigation pane.
2. Chọn check box cạnh Auto Scaling group.

   Một split pane mở ra ở cuối trang.
3. Xác minh scaling limit được đặt phù hợp. Ví dụ, nếu desired capacity của group đã ở mức maximum, bạn cần chỉ định maximum mới để scale out. Để biết thêm, xem [Set scaling limits for your Auto Scaling group](08-02-asg-capacity-limits.md).
4. Trên tab **Automatic scaling**, trong **Dynamic scaling policies**, chọn **Create dynamic scaling policy**.
5. Để định nghĩa policy, làm như sau:
   1. Ở **Policy type**, giữ mặc định **Target tracking scaling**.
   2. Chỉ định tên cho policy.
   3. Ở **Metric type**, chọn một metric. Bạn chỉ có thể chọn một metric type. Để dùng nhiều metric, hãy tạo nhiều policy.

      Nếu chọn **Application Load Balancer request count per target**, chọn một target group ở **Target group**.
   4. Chỉ định **Target value** cho metric.
   5. (Tùy chọn) Ở **Instance warmup**, cập nhật giá trị instance warmup khi cần.
   6. (Tùy chọn) Chọn **Disable scale in to create only a scale-out policy**. Việc này cho phép bạn tạo một scale-in policy riêng thuộc loại khác nếu muốn.
6. Chọn **Create**.

**💡 Giải thích thêm**

Các trường của một target tracking policy trên console:

| Trường | Ghi chú của trang |
|---|---|
| Tên policy | |
| **Metric type** | Chỉ một metric mỗi policy; ALB request count → chọn thêm **Target group** |
| **Target value** | |
| **Instance warmup** | Tùy chọn |
| **Disable scale in…** | Tùy chọn; chỉ scale out, để scale in bằng policy loại khác |

Với group hiện có: kiểm tra min/max trước — desired đã bằng max thì phải nâng max mới scale out được.

---

## 2. AWS CLI

**📘 Theo docs AWS**

Để tạo target tracking scaling policy, bạn có thể dùng ví dụ sau để bắt đầu. Thay mỗi giá trị mẫu bằng thông tin của bạn.

> **Lưu ý**
> Để xem thêm ví dụ, xem [Example scaling policies for the AWS CLI](08-06-08-examples-scaling-policies.md).

**Để tạo target tracking scaling policy (AWS CLI)**

1. Dùng lệnh `cat` sau để lưu target value cho scaling policy và một predefined metric specification vào file JSON tên `config.json` trong thư mục home. Sau đây là ví dụ cấu hình target tracking giữ average CPU utilization ở 50%.

   ```
   $ cat ~/config.json
   {
     "TargetValue": 50.0,
     "PredefinedMetricSpecification": 
       {
         "PredefinedMetricType": "ASGAverageCPUUtilization"
       }
   }
   ```

   Để biết thêm, xem [PredefinedMetricSpecification](https://docs.aws.amazon.com/autoscaling/ec2/APIReference/API_PredefinedMetricSpecification.html) trong *Amazon EC2 Auto Scaling API Reference*.
2. Dùng lệnh [put-scaling-policy](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/put-scaling-policy.html), cùng với file `config.json` đã tạo ở bước trước, để tạo scaling policy.

   ```bash
   aws autoscaling put-scaling-policy --policy-name cpu50-target-tracking-scaling-policy \
     --auto-scaling-group-name my-asg --policy-type TargetTrackingScaling \
     --target-tracking-configuration file://config.json
   ```

   Nếu thành công, lệnh này trả về ARN và tên của hai CloudWatch alarm được tạo thay bạn.

   ```json
   {
       "PolicyARN": "arn:aws:autoscaling:us-west-2:123456789012:scalingPolicy:228f02c2-c665-4bfd-aaac-8b04080bea3c:autoScalingGroupName/my-asg:policyName/cpu50-target-tracking-scaling-policy",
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

**💡 Giải thích thêm**

```
config.json: TargetValue 50.0 + PredefinedMetricType ASGAverageCPUUtilization
put-scaling-policy --policy-type TargetTrackingScaling --target-tracking-configuration file://config.json
  → trả về PolicyARN + 2 alarm tự tạo: ...-AlarmHigh-... và ...-AlarmLow-...
```

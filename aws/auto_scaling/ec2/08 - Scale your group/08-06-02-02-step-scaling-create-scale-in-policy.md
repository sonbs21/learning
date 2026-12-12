# Create a step scaling policy for scale in

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Create a step scaling policy for scale in**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/step-scaling-create-scale-in-policy.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Lệnh CLI, tham số và tên trường trên console giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [08-06-02-00-as-scaling-simple-step.md](08-06-02-00-as-scaling-simple-step.md)

---

## Mục lục

1. [Console](#1-console)
2. [AWS CLI](#2-aws-cli)

---

**📘 Theo docs AWS**

Để tạo step scaling policy cho scale in cho Auto Scaling group, dùng một trong các cách sau:

## 1. Console

**📘 Theo docs AWS**

**Bước 1: Tạo CloudWatch alarm cho ngưỡng thấp của metric**

1. Mở CloudWatch console tại [https://console.aws.amazon.com/cloudwatch/](https://console.aws.amazon.com/cloudwatch/).
2. Nếu cần, đổi Region. Từ navigation bar, chọn Region nơi Auto Scaling group của bạn nằm.
3. Ở navigation pane, chọn **Alarms, All alarms** rồi chọn **Create alarm**.
4. Chọn **Select metric**.
5. Trên tab **All metrics**, chọn **EC2**, **By Auto Scaling Group**, và nhập tên Auto Scaling group vào ô tìm kiếm. Sau đó, chọn `CPUUtilization` và chọn **Select metric**. Trang **Specify metric and conditions** xuất hiện, hiển thị biểu đồ và thông tin khác về metric.
6. Ở **Period**, chọn evaluation period cho alarm, ví dụ 1 phút. Khi đánh giá alarm, mỗi period được tổng hợp thành một data point.

   > **Lưu ý**
   > Period ngắn hơn tạo ra alarm nhạy hơn.
7. Dưới **Conditions**, làm như sau:
   - Ở **Threshold type**, chọn **Static**.
   - Ở **Whenever `CPUUtilization` is**, chỉ định bạn muốn giá trị metric nhỏ hơn, hoặc nhỏ hơn hoặc bằng ngưỡng thì alarm bị vượt. Sau đó, dưới **than**, nhập giá trị ngưỡng bạn muốn làm alarm bị vượt.

   > **Quan trọng**
   > Với alarm dùng cho scale in policy (metric thấp), hãy đảm bảo bạn **không** chọn lớn hơn hoặc lớn hơn hoặc bằng ngưỡng.
8. Dưới **Additional configuration**, làm như sau:
   - Ở **Datapoints to alarm**, nhập số data point (evaluation period) mà trong đó giá trị metric phải đáp ứng điều kiện ngưỡng để alarm. Ví dụ, hai period 5 phút liên tiếp sẽ mất 10 phút để kích hoạt trạng thái alarm.
   - Ở **Missing data treatment**, chọn **Treat missing data as bad (breaching threshold)**. Để biết thêm, xem [Configuring how CloudWatch alarms treat missing data](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/AlarmThatSendsEmail.html#alarms-and-missing-data) trong *Amazon CloudWatch User Guide*.
9. Chọn **Next**.

   Trang **Configure actions** xuất hiện.
10. Dưới **Notification**, chọn một Amazon SNS topic để thông báo khi alarm ở trạng thái `ALARM`, `OK` hoặc `INSUFFICIENT_DATA`.

    Để alarm gửi nhiều thông báo cho cùng một trạng thái alarm hoặc cho các trạng thái alarm khác nhau, chọn **Add notification**.

    Để alarm không gửi thông báo, chọn **Remove**.
11. Bạn có thể để trống các phần khác của trang **Configure actions**. Để trống các phần khác sẽ tạo alarm mà không gắn nó với scaling policy. Sau đó bạn có thể gắn alarm với scaling policy từ Amazon EC2 Auto Scaling console.
12. Chọn **Next**.
13. Nhập tên (ví dụ `Step-Scaling-AlarmLow-RemoveCapacity`) và, tùy chọn, mô tả cho alarm, rồi chọn **Next**.
14. Chọn **Create alarm**.

Dùng quy trình sau để tiếp tục từ chỗ bạn dừng sau khi tạo CloudWatch alarm.

**Bước 2: Tạo step scaling policy cho scale in**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/), và chọn **Auto Scaling Groups** ở navigation pane.
2. Chọn check box cạnh Auto Scaling group.

   Một split pane mở ra ở cuối trang.
3. Xác minh scaling limit được đặt phù hợp. Ví dụ, nếu desired capacity của group đã ở mức minimum, bạn cần chỉ định minimum mới để scale in. Để biết thêm, xem [Set scaling limits for your Auto Scaling group](08-02-asg-capacity-limits.md).
4. Trên tab **Automatic scaling**, trong **Dynamic scaling policies**, chọn **Create dynamic scaling policy**.
5. Ở **Policy type**, chọn **Step scaling**, rồi chỉ định tên cho policy.
6. Ở **CloudWatch alarm**, chọn alarm của bạn. Nếu chưa tạo alarm, chọn **Create a CloudWatch alarm** và hoàn thành bước 4 tới bước 14 trong quy trình trước để tạo alarm.
7. Chỉ định thay đổi kích thước group hiện tại mà policy này sẽ thực hiện khi được thực thi, bằng **Take the action**. Bạn có thể gỡ một số instance cụ thể hoặc một phần trăm kích thước group hiện có, hoặc đặt group thành một kích thước chính xác.

   Ví dụ, để tạo scale in policy giảm capacity của group hai instance, chọn `Remove`, nhập `2` vào ô kế tiếp, rồi chọn `capacity units`. Mặc định, upper bound của step adjustment này là ngưỡng alarm và lower bound là âm (-) vô cùng.
8. Để thêm một step khác, chọn **Add step** rồi định nghĩa lượng cần scale cùng lower bound và upper bound của step, tương đối so với ngưỡng alarm.
9. Chọn **Create**.

**💡 Giải thích thêm**

Quy trình giống trang scale out, khác ở các điểm:

| | Scale out | Scale in (trang này) |
|---|---|---|
| Điều kiện alarm | lớn hơn / lớn hơn hoặc bằng | nhỏ hơn / nhỏ hơn hoặc bằng — **không** chọn lớn hơn |
| Tên alarm ví dụ | `Step-Scaling-AlarmHigh-AddCapacity` | `Step-Scaling-AlarmLow-RemoveCapacity` |
| Kiểm tra limit | desired đã = max → nâng max | desired đã = min → hạ min |
| **Take the action** | `Add` | `Remove` (ví dụ 2 `capacity units`) |
| Bound mặc định của step | [ngưỡng, +∞) | (−∞, ngưỡng] |

---

## 2. AWS CLI

**📘 Theo docs AWS**

Để tạo step scaling policy cho scale in (giảm capacity), bạn có thể dùng các lệnh ví dụ sau. Thay mỗi giá trị mẫu bằng thông tin của bạn.

Khi dùng AWS CLI, trước tiên bạn tạo một step scaling policy cung cấp chỉ dẫn cho Amazon EC2 Auto Scaling về cách scale in khi giá trị metric đang giảm. Sau đó, bạn tạo alarm bằng cách xác định metric cần theo dõi, định nghĩa ngưỡng thấp của metric và các chi tiết khác cho alarm, và gắn alarm với scaling policy.

**Bước 1: Tạo policy cho scale in**

Dùng lệnh [put-scaling-policy](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/put-scaling-policy.html) sau để tạo step scaling policy tên `my-step-scale-in-policy`, với adjustment type `ChangeInCapacity`, giảm capacity của group 2 instance khi CloudWatch alarm liên quan vượt giá trị ngưỡng thấp của metric.

```bash
aws autoscaling put-scaling-policy \
  --auto-scaling-group-name my-asg  \
  --policy-name my-step-scale-in-policy \
  --policy-type StepScaling \
  --adjustment-type ChangeInCapacity \
  --step-adjustments MetricIntervalUpperBound=0.0,ScalingAdjustment=-2
```

Ghi lại Amazon Resource Name (ARN) của policy. Bạn cần nó để tạo CloudWatch alarm cho policy.

```json
{
    "PolicyARN": "arn:aws:autoscaling:region:123456789012:scalingPolicy:ac542982-cbeb-4294-891c-a5a941dfa787:autoScalingGroupName/my-asg:policyName/my-step-scale-out-policy
}
```

**Bước 2: Tạo CloudWatch alarm cho ngưỡng thấp của metric**

Dùng lệnh CloudWatch [put-metric-alarm](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/cloudwatch/put-metric-alarm.html) sau để tạo alarm giảm kích thước Auto Scaling group dựa trên giá trị ngưỡng CPU trung bình 40% trong ít nhất hai evaluation period liên tiếp, mỗi period hai phút. Để dùng custom metric của riêng bạn, chỉ định tên của nó ở `--metric-name` và namespace ở `--namespace`.

```bash
aws cloudwatch put-metric-alarm --alarm-name Step-Scaling-AlarmLow-RemoveCapacity \
  --metric-name CPUUtilization --namespace AWS/EC2 --statistic Average \
  --period 120 --evaluation-periods 2 --threshold 40 \
  --comparison-operator LessThanOrEqualToThreshold \
  --dimensions "Name=AutoScalingGroupName,Value=my-asg" \
  --alarm-actions PolicyARN
```

**💡 Giải thích thêm**

- Một step duy nhất: `MetricIntervalUpperBound=0.0` (không có lower bound = −∞), tức mọi giá trị ≤ ngưỡng 40 → `ScalingAdjustment=-2` (gỡ 2 instance).
- Alarm: `CPUUtilization` trung bình ≤ 40 (`LessThanOrEqualToThreshold`) trong 2 period × 120 giây.

Ghi chú về chính trang gốc: output mẫu ghi `policyName/my-step-scale-out-policy` (ngược với tên `my-step-scale-in-policy` vừa tạo) và thiếu dấu `"` đóng chuỗi. Bản dịch giữ nguyên như trang gốc.

# Create a step scaling policy for scale out

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Create a step scaling policy for scale out**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/step-scaling-create-scale-out-policy.html>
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

Để tạo step scaling policy cho scale out cho Auto Scaling group, dùng một trong các cách sau:

## 1. Console

**📘 Theo docs AWS**

**Bước 1: Tạo CloudWatch alarm cho ngưỡng cao của metric**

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
   - Ở **Whenever `CPUUtilization` is**, chỉ định bạn muốn giá trị metric lớn hơn, hoặc lớn hơn hoặc bằng ngưỡng thì alarm bị vượt. Sau đó, dưới **than**, nhập giá trị ngưỡng bạn muốn làm alarm bị vượt.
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
13. Nhập tên (ví dụ `Step-Scaling-AlarmHigh-AddCapacity`) và, tùy chọn, mô tả cho alarm, rồi chọn **Next**.
14. Chọn **Create alarm**.

Dùng quy trình sau để tiếp tục từ chỗ bạn dừng sau khi tạo CloudWatch alarm.

**Bước 2: Tạo step scaling policy cho scale out**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/), và chọn **Auto Scaling Groups** ở navigation pane.
2. Chọn check box cạnh Auto Scaling group.

   Một split pane mở ra ở cuối trang.
3. Xác minh scaling limit được đặt phù hợp. Ví dụ, nếu desired capacity của group đã ở mức maximum, bạn cần chỉ định maximum mới để scale out. Để biết thêm, xem [Set scaling limits for your Auto Scaling group](08-02-asg-capacity-limits.md).
4. Trên tab **Automatic scaling**, trong **Dynamic scaling policies**, chọn **Create dynamic scaling policy**.
5. Ở **Policy type**, chọn **Step scaling**, rồi chỉ định tên cho policy.
6. Ở **CloudWatch alarm**, chọn alarm của bạn. Nếu chưa tạo alarm, chọn **Create a CloudWatch alarm** và hoàn thành bước 4 tới bước 14 trong quy trình trước để tạo alarm.
7. Chỉ định thay đổi kích thước group hiện tại mà policy này sẽ thực hiện khi được thực thi, bằng **Take the action**. Bạn có thể thêm một số instance cụ thể hoặc một phần trăm kích thước group hiện có, hoặc đặt group thành một kích thước chính xác.

   Ví dụ, để tạo scale-out policy tăng capacity của group 30%, chọn `Add`, nhập `30` vào ô kế tiếp, rồi chọn `percent of group`. Mặc định, lower bound của step adjustment này là ngưỡng alarm và upper bound là dương (+) vô cùng.
8. Để thêm một step khác, chọn **Add step** rồi định nghĩa lượng cần scale cùng lower bound và upper bound của step, tương đối so với ngưỡng alarm.
9. Để đặt số instance tối thiểu cần scale, cập nhật ô số trong **Add capacity units in increments of at least** `1` **capacity units**.
10. (Tùy chọn) Ở **Instance warmup**, cập nhật giá trị instance warmup khi cần.
11. Chọn **Create**.

**💡 Giải thích thêm**

```
Bước 1 (CloudWatch console): alarm trên CPUUtilization của group
   Period, Static threshold, Datapoints to alarm,
   Missing data → "bad (breaching threshold)", không gắn action
Bước 2 (EC2 console): Create dynamic scaling policy → Step scaling
   chọn alarm → Take the action (Add … percent of group) → Add step … → Create
```

- Bước 6 nhắc lại "bước 4 tới bước 14" của Bước 1: tức bắt đầu từ **Select metric**, vì nút **Create a CloudWatch alarm** đã mở sẵn trình tạo alarm.
- Ô **Add capacity units in increments of at least** chính là số instance tối thiểu mỗi lần scale.

---

## 2. AWS CLI

**📘 Theo docs AWS**

Để tạo step scaling policy cho scale out (tăng capacity), bạn có thể dùng các lệnh ví dụ sau. Thay mỗi giá trị mẫu bằng thông tin của bạn.

Khi dùng AWS CLI, trước tiên bạn tạo một step scaling policy cung cấp chỉ dẫn cho Amazon EC2 Auto Scaling về cách scale out khi giá trị metric đang tăng. Sau đó, bạn tạo alarm bằng cách xác định metric cần theo dõi, định nghĩa ngưỡng cao của metric và các chi tiết khác cho alarm, và gắn alarm với scaling policy.

**Bước 1: Tạo policy cho scale out**

Dùng lệnh [put-scaling-policy](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/put-scaling-policy.html) sau để tạo step scaling policy tên `my-step-scale-out-policy`, với adjustment type `PercentChangeInCapacity`, tăng capacity của group dựa trên các step adjustment sau (giả định ngưỡng CloudWatch alarm là 60%):

- Tăng số instance 10% khi giá trị metric lớn hơn hoặc bằng 60% nhưng nhỏ hơn 75%
- Tăng số instance 20% khi giá trị metric lớn hơn hoặc bằng 75% nhưng nhỏ hơn 85%
- Tăng số instance 30% khi giá trị metric lớn hơn hoặc bằng 85%

```bash
aws autoscaling put-scaling-policy \
  --auto-scaling-group-name my-asg  \
  --policy-name my-step-scale-out-policy \
  --policy-type StepScaling \
  --adjustment-type PercentChangeInCapacity \
  --metric-aggregation-type Average \
  --step-adjustments MetricIntervalLowerBound=0.0,MetricIntervalUpperBound=15.0,ScalingAdjustment=10 \
                     MetricIntervalLowerBound=15.0,MetricIntervalUpperBound=25.0,ScalingAdjustment=20 \
                     MetricIntervalLowerBound=25.0,ScalingAdjustment=30 \
  --min-adjustment-magnitude 1
```

Ghi lại Amazon Resource Name (ARN) của policy. Bạn cần nó để tạo CloudWatch alarm cho policy.

```json
{
    "PolicyARN": "arn:aws:autoscaling:region:123456789012:scalingPolicy:4ee9e543-86b5-4121-b53b-aa4c23b5bbcc:autoScalingGroupName/my-asg:policyName/my-step-scale-in-policy
}
```

**Bước 2: Tạo CloudWatch alarm cho ngưỡng cao của metric**

Dùng lệnh CloudWatch [put-metric-alarm](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/cloudwatch/put-metric-alarm.html) sau để tạo alarm tăng kích thước Auto Scaling group dựa trên giá trị ngưỡng CPU trung bình 60% trong ít nhất hai evaluation period liên tiếp, mỗi period hai phút. Để dùng custom metric của riêng bạn, chỉ định tên của nó ở `--metric-name` và namespace ở `--namespace`.

```bash
aws cloudwatch put-metric-alarm --alarm-name Step-Scaling-AlarmHigh-AddCapacity \
  --metric-name CPUUtilization --namespace AWS/EC2 --statistic Average \
  --period 120 --evaluation-periods 2 --threshold 60 \
  --comparison-operator GreaterThanOrEqualToThreshold \
  --dimensions "Name=AutoScalingGroupName,Value=my-asg" \
  --alarm-actions PolicyARN
```

**💡 Giải thích thêm**

Thứ tự trên CLI ngược với console: **policy trước** (để lấy ARN), **alarm sau** (`--alarm-actions` trỏ tới ARN đó).

Bound trong `--step-adjustments` là tương đối so với ngưỡng 60:

| `MetricIntervalLowerBound` | `MetricIntervalUpperBound` | Metric tuyệt đối | `ScalingAdjustment` |
|---|---|---|---|
| 0.0 | 15.0 | [60, 75) | +10% |
| 15.0 | 25.0 | [75, 85) | +20% |
| 25.0 | (bỏ trống = +∞) | ≥ 85 | +30% |

Alarm: `CPUUtilization` trung bình ≥ 60 trong 2 period × 120 giây.

Ghi chú về chính trang gốc: output mẫu của Bước 1 ghi `policyName/my-step-scale-in-policy` (không khớp tên `my-step-scale-out-policy` vừa tạo) và thiếu dấu `"` đóng chuỗi. Bản dịch giữ nguyên như trang gốc.

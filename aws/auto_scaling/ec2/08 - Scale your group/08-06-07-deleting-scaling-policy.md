# Delete a scaling policy for an Auto Scaling group

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Delete a scaling policy for an Auto Scaling group**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/deleting-scaling-policy.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Lệnh CLI, tham số `--query`, output JSON và tên nút trên console giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [08-06-00-as-scale-based-on-demand.md](08-06-00-as-scale-based-on-demand.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Console](#1-console)
2. [AWS CLI](#2-aws-cli)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Khi không còn cần một scaling policy, bạn có thể xóa nó. Tùy loại scaling policy, bạn cũng có thể cần xóa CloudWatch alarm. Xóa một target tracking scaling policy cũng xóa mọi CloudWatch alarm liên quan. Xóa một step scaling policy hoặc simple scaling policy sẽ xóa alarm action bên dưới, nhưng **không** xóa CloudWatch alarm, ngay cả khi alarm không còn action liên quan nào.

**💡 Giải thích thêm**

| Loại policy bị xóa | CloudWatch alarm |
|---|---|
| Target tracking | Tự xóa theo |
| Step / simple | Chỉ mất alarm action; **alarm vẫn còn** → tự xóa nếu muốn |

---

## 1. Console

**📘 Theo docs AWS**

**Để xóa scaling policy (console)**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/), và chọn **Auto Scaling Groups** ở navigation pane.
2. Chọn check box cạnh Auto Scaling group.

   Một split pane mở ra ở cuối trang.
3. Trên tab **Automatic scaling**, dưới **Dynamic scaling policies**, chọn check box ở góc trên bên phải của scaling policy mong muốn.
4. Cuộn lên đầu phần **Dynamic scaling policies**, và chọn **Actions**, **Delete**.
5. Khi được hỏi xác nhận, chọn **Yes, Delete**.
6. (Tùy chọn) Nếu bạn đã xóa một step scaling policy hoặc simple scaling policy, làm như sau để xóa CloudWatch alarm đã gắn với policy. Bạn có thể bỏ qua các bước con này để giữ alarm dùng sau.
   1. Mở CloudWatch console tại [https://console.aws.amazon.com/cloudwatch/](https://console.aws.amazon.com/cloudwatch/).
   2. Ở navigation pane, chọn **Alarms**.
   3. Chọn alarm (ví dụ `Step-Scaling-AlarmHigh-AddCapacity`) và chọn **Action**, **Delete**.
   4. Khi được hỏi xác nhận, chọn **Delete**.

---

## 2. AWS CLI

**📘 Theo docs AWS**

**Để lấy các scaling policy của Auto Scaling group (AWS CLI)**

Trước khi xóa một scaling policy, dùng lệnh [describe-policies](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/describe-policies.html) sau để xem các scaling policy đã được tạo cho Auto Scaling group. Bạn có thể dùng output khi xóa policy và CloudWatch alarm.

```bash
aws autoscaling describe-policies --auto-scaling-group-name my-asg
```

Bạn có thể lọc kết quả theo loại scaling policy bằng tham số `--query`. Cú pháp `query` này chạy trên Linux hoặc macOS. Trên Windows, đổi dấu nháy đơn thành nháy kép.

```bash
aws autoscaling describe-policies --auto-scaling-group-name my-asg 
  --query 'ScalingPolicies[?PolicyType==`TargetTrackingScaling`]'
```

Sau đây là output mẫu.

```json
[
    {
        "AutoScalingGroupName": "my-asg",
        "PolicyName": "cpu50-target-tracking-scaling-policy",
        "PolicyARN": "PolicyARN",
        "PolicyType": "TargetTrackingScaling",
        "StepAdjustments": [],
        "Alarms": [
            {
                "AlarmARN": "arn:aws:cloudwatch:us-west-2:123456789012:alarm:TargetTracking-my-asg-AlarmHigh-fc0e4183-23ac-497e-9992-691c9980c38e",
                "AlarmName": "TargetTracking-my-asg-AlarmHigh-fc0e4183-23ac-497e-9992-691c9980c38e"
            },
            {
                "AlarmARN": "arn:aws:cloudwatch:us-west-2:123456789012:alarm:TargetTracking-my-asg-AlarmLow-61a39305-ed0c-47af-bd9e-471a352ee1a2",
                "AlarmName": "TargetTracking-my-asg-AlarmLow-61a39305-ed0c-47af-bd9e-471a352ee1a2"
            }
        ],
        "TargetTrackingConfiguration": {
            "PredefinedMetricSpecification": {
                "PredefinedMetricType": "ASGAverageCPUUtilization"
            },
            "TargetValue": 50.0,
            "DisableScaleIn": false
        },
        "Enabled": true
    }
]
```

**Để xóa scaling policy (AWS CLI)**

Dùng lệnh [delete-policy](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/delete-policy.html) sau.

```bash
aws autoscaling delete-policy --auto-scaling-group-name my-asg \
  --policy-name cpu50-target-tracking-scaling-policy
```

**Để xóa CloudWatch alarm (AWS CLI)**

Với step scaling policy và simple scaling policy, dùng lệnh [delete-alarms](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/cloudwatch/delete-alarms.html) để xóa CloudWatch alarm đã gắn với policy. Bạn có thể bỏ qua bước này để giữ alarm dùng sau. Bạn có thể xóa một hoặc nhiều alarm mỗi lần. Ví dụ, dùng lệnh sau để xóa alarm `Step-Scaling-AlarmHigh-AddCapacity` và `Step-Scaling-AlarmLow-RemoveCapacity`.

```bash
aws cloudwatch delete-alarms --alarm-name Step-Scaling-AlarmHigh-AddCapacity Step-Scaling-AlarmLow-RemoveCapacity
```

**💡 Giải thích thêm**

```
describe-policies [--query 'ScalingPolicies[?PolicyType==`TargetTrackingScaling`]']   ← xem policy + alarm
delete-policy --policy-name ...                                                         ← xóa policy
delete-alarms --alarm-name A B                                                          ← chỉ cần với step/simple
```

Ghi chú về chính trang gốc: lệnh `describe-policies` có `--query` thiếu dấu `\` ở cuối dòng đầu, nên dòng `--query` sẽ bị shell coi là lệnh riêng. Bản dịch giữ nguyên như trang gốc.

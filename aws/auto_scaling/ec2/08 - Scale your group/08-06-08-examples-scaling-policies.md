# Example scaling policies for the AWS CLI

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Example scaling policies for the AWS CLI**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/examples-scaling-policies.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Lệnh CLI, tham số và JSON giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [08-06-00-as-scale-based-on-demand.md](08-06-00-as-scale-based-on-demand.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Ví dụ target tracking (1–3)](#1-ví-dụ-target-tracking-13)
2. [Ví dụ step scaling (4–5)](#2-ví-dụ-step-scaling-45)
3. [Ví dụ simple scaling (6–7)](#3-ví-dụ-simple-scaling-67)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể tạo scaling policy cho Amazon EC2 Auto Scaling qua AWS Management Console, AWS Command Line Interface (AWS CLI), hoặc SDK.

Các ví dụ sau cho thấy cách tạo scaling policy cho Amazon EC2 Auto Scaling bằng lệnh AWS CLI [put-scaling-policy](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/put-scaling-policy.html). Thay mỗi giá trị mẫu bằng thông tin của bạn.

Để bắt đầu viết scaling policy bằng AWS CLI, xem các bài tập nhập môn trong [Target tracking scaling policies](08-06-01-00-as-scaling-target-tracking.md) và [Step and simple scaling policies](08-06-02-00-as-scaling-simple-step.md).

---

## 1. Ví dụ target tracking (1–3)

**📘 Theo docs AWS**

**Ví dụ 1: Áp dụng target tracking scaling policy với predefined metric specification**

```
aws autoscaling put-scaling-policy --policy-name cpu50-target-tracking-scaling-policy \
  --auto-scaling-group-name my-asg --policy-type TargetTrackingScaling \
  --target-tracking-configuration file://config.json
{
  "TargetValue": 50.0,
  "PredefinedMetricSpecification": {
    "PredefinedMetricType": "ASGAverageCPUUtilization"
  }
}
```

Để biết thêm, xem [PredefinedMetricSpecification](https://docs.aws.amazon.com/autoscaling/ec2/APIReference/API_PredefinedMetricSpecification.html) trong *Amazon EC2 Auto Scaling API Reference*.

> **Lưu ý**
> Nếu file không nằm trong thư mục hiện tại, hãy nhập đường dẫn đầy đủ tới file. Để biết thêm về việc đọc giá trị tham số AWS CLI từ file, xem [Loading AWS CLI parameters from a file](https://docs.aws.amazon.com/cli/latest/userguide/cli-usage-parameters-file.html) trong AWS Command Line Interface User Guide.

**Ví dụ 2: Áp dụng target tracking scaling policy với customized metric specification**

```
aws autoscaling put-scaling-policy --policy-name sqs100-target-tracking-scaling-policy \
  --auto-scaling-group-name my-asg --policy-type TargetTrackingScaling \
  --target-tracking-configuration file://config.json
{
  "TargetValue": 100.0,
  "CustomizedMetricSpecification": {
    "MetricName": "MyBacklogPerInstance",
    "Namespace": "MyNamespace",
    "Dimensions": [{
      "Name": "MyOptionalMetricDimensionName",
      "Value": "MyOptionalMetricDimensionValue"
    }],
    "Statistic": "Average",
    "Unit": "None"
  }
}
```

Để biết thêm, xem [CustomizedMetricSpecification](https://docs.aws.amazon.com/autoscaling/ec2/APIReference/API_CustomizedMetricSpecification.html) trong *Amazon EC2 Auto Scaling API Reference*.

**Ví dụ 3: Áp dụng target tracking scaling policy chỉ để scale out**

```
aws autoscaling put-scaling-policy --policy-name alb1000-target-tracking-scaling-policy \
  --auto-scaling-group-name my-asg --policy-type TargetTrackingScaling \
  --target-tracking-configuration file://config.json
{
  "TargetValue": 1000.0,
  "PredefinedMetricSpecification": {
    "PredefinedMetricType": "ALBRequestCountPerTarget",
    "ResourceLabel": "app/my-alb/778d41231b141a0f/targetgroup/my-alb-target-group/943f017f100becff"
  },
  "DisableScaleIn": true
}
```

**💡 Giải thích thêm**

Mỗi ví dụ gồm lệnh, rồi nội dung `config.json` đi kèm ngay bên dưới (khối JSON không phải output).

| Ví dụ | Metric | Target | Điểm đáng chú ý |
|---|---|---|---|
| 1 | `ASGAverageCPUUtilization` (predefined) | 50 | |
| 2 | `MyBacklogPerInstance` (customized) | 100 | Cần `MetricName`, `Namespace`, `Statistic`, `Unit` |
| 3 | `ALBRequestCountPerTarget` (predefined) | 1000 | Cần `ResourceLabel`; `"DisableScaleIn": true` → chỉ scale out |

---

## 2. Ví dụ step scaling (4–5)

**📘 Theo docs AWS**

**Ví dụ 4: Áp dụng step scaling policy cho scale out**

```bash
aws autoscaling put-scaling-policy \
  --auto-scaling-group-name my-asg  \
  --policy-name my-step-scale-out-policy \
  --policy-type StepScaling \
  --adjustment-type PercentChangeInCapacity \
  --metric-aggregation-type Average \
  --step-adjustments MetricIntervalLowerBound=10.0,MetricIntervalUpperBound=20.0,ScalingAdjustment=10 \
                     MetricIntervalLowerBound=20.0,MetricIntervalUpperBound=30.0,ScalingAdjustment=20 \
                     MetricIntervalLowerBound=30.0,ScalingAdjustment=30 \
  --min-adjustment-magnitude 1
```

Ghi lại Amazon Resource Name (ARN) của policy. Bạn cần ARN khi tạo CloudWatch alarm.

**Ví dụ 5: Áp dụng step scaling policy cho scale in**

```bash
aws autoscaling put-scaling-policy \
  --auto-scaling-group-name my-asg  \
  --policy-name my-step-scale-in-policy \
  --policy-type StepScaling \
  --adjustment-type ChangeInCapacity \
  --step-adjustments MetricIntervalUpperBound=0.0,ScalingAdjustment=-2
```

Ghi lại Amazon Resource Name (ARN) của policy. Bạn cần ARN khi tạo CloudWatch alarm.

**💡 Giải thích thêm**

| Ví dụ | Adjustment type | Các step (bound tương đối so với ngưỡng alarm) |
|---|---|---|
| 4 (scale out) | `PercentChangeInCapacity` | [10, 20) → +10%; [20, 30) → +20%; ≥ 30 → +30%; tối thiểu 1 instance |
| 5 (scale in) | `ChangeInCapacity` | ≤ 0 → −2 instance |

---

## 3. Ví dụ simple scaling (6–7)

**📘 Theo docs AWS**

**Ví dụ 6: Áp dụng simple scaling policy cho scale out**

```bash
aws autoscaling put-scaling-policy --policy-name my-simple-scale-out-policy \
  --auto-scaling-group-name my-asg --scaling-adjustment 30 \
  --adjustment-type PercentChangeInCapacity --min-adjustment-magnitude 2
```

Ghi lại Amazon Resource Name (ARN) của policy. Bạn cần ARN khi tạo CloudWatch alarm.

**Ví dụ 7: Áp dụng simple scaling policy cho scale in**

```bash
aws autoscaling put-scaling-policy --policy-name my-simple-scale-in-policy \
  --auto-scaling-group-name my-asg --scaling-adjustment -1 \
  --adjustment-type ChangeInCapacity --cooldown 180
```

Ghi lại Amazon Resource Name (ARN) của policy. Bạn cần ARN khi tạo CloudWatch alarm.

**💡 Giải thích thêm**

| Ví dụ | Điều chỉnh | Tùy chọn thêm |
|---|---|---|
| 6 (scale out) | +30% | `--min-adjustment-magnitude 2` |
| 7 (scale in) | −1 instance | `--cooldown 180` |

Ví dụ 4–7 chỉ tạo policy; alarm phải tạo riêng bằng ARN đã ghi lại.

# Find scaling policies with a previously set instance warmup time

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Find scaling policies with a previously set instance warmup time**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/find-policies-with-a-previously-set-instance-warmup.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Lệnh CLI và output JSON giữ nguyên như trang gốc.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [08-03-00-ec2-auto-scaling-default-instance-warmup.md](08-03-00-ec2-auto-scaling-default-instance-warmup.md)

---

## 1. Tìm scaling policy có thời gian warmup riêng

**📘 Theo docs AWS**

Để xác định bạn có policy nào có thời gian warmup riêng cho `EstimatedInstanceWarmup` hay không, chạy lệnh [describe-policies](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/describe-policies.html) sau bằng AWS CLI. Thay my-asg bằng tên Auto Scaling group của bạn.

```bash
aws autoscaling describe-policies --auto-scaling-group-name my-asg
  --query 'ScalingPolicies[?EstimatedInstanceWarmup!=`null`]'
```

Sau đây là output mẫu.

```json
[
  {
    "AutoScalingGroupName":"my-asg",
    "PolicyName":"cpu50-target-tracking-scaling-policy",
    "PolicyARN":"arn",
    "PolicyType":"TargetTrackingScaling",
    "StepAdjustments":[],
    "EstimatedInstanceWarmup":120,
    "Alarms":[{
        "AlarmARN": "arn:aws:cloudwatch:us-west-2:123456789012:alarm:TargetTracking-my-asg-AlarmHigh-fc0e4183-23ac-497e-9992-691c9980c38e",
        "AlarmName": "TargetTracking-my-asg-AlarmHigh-fc0e4183-23ac-497e-9992-691c9980c38e"
      },
      {
            "AlarmARN": "arn:aws:cloudwatch:us-west-2:123456789012:alarm:TargetTracking-my-asg-AlarmLow-61a39305-ed0c-47af-bd9e-471a352ee1a2",
            "AlarmName": "TargetTracking-my-asg-AlarmLow-61a39305-ed0c-47af-bd9e-471a352ee1a2"
    }],
    "TargetTrackingConfiguration":{
      "PredefinedMetricSpecification":{
        "PredefinedMetricType":"ASGAverageCPUUtilization"
      },
      "TargetValue":50.0,
      "DisableScaleIn":false
    },
    "Enabled":true
  },

    ... additional policies ...

]
```

**💡 Giải thích thêm**

- `` --query 'ScalingPolicies[?EstimatedInstanceWarmup!=`null`]' `` lọc ra các policy **có** đặt `EstimatedInstanceWarmup`.
- Trong output mẫu: policy target tracking `cpu50-target-tracking-scaling-policy` có `EstimatedInstanceWarmup` = 120.
- Ghi chú về cú pháp: lệnh trên trang gốc xuống dòng trước `--query` mà không có ký tự nối dòng `\` ở cuối dòng đầu. Bản dịch giữ nguyên như trang gốc; khi chạy, hãy viết trên một dòng hoặc thêm `\`.

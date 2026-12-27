# Disable a scaling policy for an Auto Scaling group

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Disable a scaling policy for an Auto Scaling group**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/as-enable-disable-scaling-policy.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Lệnh CLI, tùy chọn (`--enabled`, `--no-enabled`), output JSON và tên nút trên console giữ nguyên.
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

Chủ đề này mô tả cách tạm tắt một scaling policy để nó không khởi động thay đổi số instance mà Auto Scaling group chứa. Khi bạn tắt một scaling policy, các chi tiết cấu hình được giữ lại, nên bạn có thể nhanh chóng bật lại policy. Việc này dễ hơn so với tạm xóa policy khi không cần và tạo lại sau.

Khi một scaling policy bị tắt, Auto Scaling group không scale out hay scale in theo các metric alarm bị vượt ngưỡng trong lúc scaling policy bị tắt. Tuy nhiên, các scaling activity vẫn đang diễn ra không bị dừng.

Lưu ý rằng scaling policy bị tắt vẫn được tính vào quota về số scaling policy bạn có thể thêm vào một Auto Scaling group.

**💡 Giải thích thêm**

| Khi policy bị tắt | |
|---|---|
| Cấu hình | Giữ nguyên, bật lại nhanh |
| Alarm vượt ngưỡng trong lúc tắt | Không gây scale out/in |
| Scaling activity đang diễn ra | **Không** bị dừng |
| Quota số policy | **Vẫn** bị tính |

---

## 1. Console

**📘 Theo docs AWS**

**Để tắt scaling policy (console)**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/), và chọn **Auto Scaling Groups** ở navigation pane.
2. Chọn check box cạnh Auto Scaling group.

   Một split pane mở ra ở cuối trang.
3. Trên tab **Automatic scaling**, dưới **Dynamic scaling policies**, chọn check box ở góc trên bên phải của scaling policy mong muốn.
4. Cuộn lên đầu phần **Dynamic scaling policies**, và chọn **Actions**, **Disable**.

Khi bạn sẵn sàng bật lại scaling policy, lặp lại các bước này rồi chọn **Actions**, **Enable**. Sau khi bạn bật lại một scaling policy, Auto Scaling group có thể khởi động hành động scaling ngay lập tức nếu có alarm nào hiện đang ở trạng thái ALARM.

**💡 Giải thích thêm**

Bật lại khi alarm đang ở ALARM → có thể scale **ngay**.

---

## 2. AWS CLI

**📘 Theo docs AWS**

**Để tắt scaling policy (AWS CLI)**

Dùng lệnh [put-scaling-policy](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/put-scaling-policy.html) với tùy chọn `--no-enabled` như sau. Chỉ định mọi tùy chọn trong lệnh như khi bạn chỉ định chúng lúc tạo policy.

```bash
aws autoscaling put-scaling-policy --auto-scaling-group-name my-asg \
   --policy-name my-scaling-policy --policy-type TargetTrackingScaling \
   --estimated-instance-warmup 360 \
   --target-tracking-configuration '{ "TargetValue": 70, "PredefinedMetricSpecification": { "PredefinedMetricType": "ASGAverageCPUUtilization" } }' \ 
   --no-enabled
```

**Để bật lại scaling policy (AWS CLI)**

Dùng lệnh [put-scaling-policy](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/put-scaling-policy.html) với tùy chọn `--enabled` như sau. Chỉ định mọi tùy chọn trong lệnh như khi bạn chỉ định chúng lúc tạo policy.

```bash
aws autoscaling put-scaling-policy --auto-scaling-group-name my-asg \
   --policy-name my-scaling-policy --policy-type TargetTrackingScaling \
   --estimated-instance-warmup 360 \
   --target-tracking-configuration '{ "TargetValue": 70, "PredefinedMetricSpecification": { "PredefinedMetricType": "ASGAverageCPUUtilization" } }' \ 
   --enabled
```

**Để mô tả scaling policy (AWS CLI)**

Dùng lệnh [describe-policies](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/describe-policies.html) để xác minh trạng thái bật của một scaling policy.

```bash
aws autoscaling describe-policies --auto-scaling-group-name my-asg \
   --policy-names my-scaling-policy
```

Sau đây là output mẫu.

```json
{
    "ScalingPolicies": [
        {
            "AutoScalingGroupName": "my-asg",
            "PolicyName": "my-scaling-policy",
            "PolicyARN": "arn:aws:autoscaling:us-west-2:123456789012:scalingPolicy:1d52783a-b03b-4710-bb0e-549fd64378cc:autoScalingGroupName/my-asg:policyName/my-scaling-policy",
            "PolicyType": "TargetTrackingScaling",
            "StepAdjustments": [],
            "Alarms": [
                {
                    "AlarmName": "TargetTracking-my-asg-AlarmHigh-9ca53fdd-7cf5-4223-938a-ae1199204502",
                    "AlarmARN": "arn:aws:cloudwatch:us-west-2:123456789012:alarm:TargetTracking-my-asg-AlarmHigh-9ca53fdd-7cf5-4223-938a-ae1199204502"
                },
                {
                    "AlarmName": "TargetTracking-my-asg-AlarmLow-7010c83d-d55a-4a7a-abe0-1cf8b9de6d6c",
                    "AlarmARN": "arn:aws:cloudwatch:us-west-2:123456789012:alarm:TargetTracking-my-asg-AlarmLow-7010c83d-d55a-4a7a-abe0-1cf8b9de6d6c"
                }
            ],
            "TargetTrackingConfiguration": {
                "PredefinedMetricSpecification": {
                    "PredefinedMetricType": "ASGAverageCPUUtilization"
                },
                "TargetValue": 70.0,
                "DisableScaleIn": false
            },
            "Enabled": true
        }
    ]
}
```

**💡 Giải thích thêm**

- Tắt/bật đều dùng lại `put-scaling-policy` với **toàn bộ** tùy chọn như lúc tạo, chỉ khác cờ cuối: `--no-enabled` hoặc `--enabled`.
- Kiểm tra bằng `describe-policies`: trường `"Enabled": true` / `false`.

Ghi chú về chính trang gốc: trong hai lệnh tắt/bật, dòng `--target-tracking-configuration` kết thúc bằng `\ ` (có khoảng trắng sau dấu `\`). Trong shell, khoảng trắng đó làm dấu `\` không còn nối dòng, nên dòng `--no-enabled`/`--enabled` sẽ bị tách ra. Bản dịch giữ nguyên như trang gốc.

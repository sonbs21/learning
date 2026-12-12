# Verify the default instance warmup time for a group

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Verify the default instance warmup time for a group**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/verify-default-instance-warmup.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Lệnh CLI và output JSON giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [08-03-00-ec2-auto-scaling-default-instance-warmup.md](08-03-00-ec2-auto-scaling-default-instance-warmup.md)

---

## 1. Xác minh thời gian default instance warmup

**📘 Theo docs AWS**

Dùng quy trình sau để xác minh thời gian default instance warmup của một Auto Scaling group bằng AWS CLI.

**Để xác minh thời gian default instance warmup của Auto Scaling group**

Dùng lệnh [describe-auto-scaling-groups](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/describe-auto-scaling-groups.html) sau. Thay my-asg bằng tên Auto Scaling group của bạn.

```bash
aws autoscaling describe-auto-scaling-groups --auto-scaling-group-name my-asg
```

Sau đây là response mẫu.

```json
{
    "AutoScalingGroups": [
        {
            "AutoScalingGroupName": "my-asg",
            "AutoScalingGroupARN": "arn",
            ...
            "DefaultInstanceWarmup": 120
        }
    ]
}
```

**💡 Giải thích thêm**

Trường cần xem trong output: `DefaultInstanceWarmup` (ví dụ `120` giây).

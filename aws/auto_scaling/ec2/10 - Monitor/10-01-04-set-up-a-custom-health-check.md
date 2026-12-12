# Set up a custom health check for your Auto Scaling group

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Set up a custom health check for your Auto Scaling group**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/set-up-a-custom-health-check.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *Custom health check*, *health status*, tên lệnh CLI và trường JSON giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [10-01-00-ec2-auto-scaling-health-checks.md](10-01-00-ec2-auto-scaling-health-checks.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Đặt health status thành Unhealthy](#1-đặt-health-status-thành-unhealthy)
2. [Kiểm tra health status](#2-kiểm-tra-health-status)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể dùng custom health check để bổ sung cho các tùy chọn health check sẵn có mà Amazon EC2 Auto Scaling cung cấp. Bằng cách kết hợp custom health check với các loại health check khác, bạn có thể tạo một hệ thống giám sát health toàn diện, phù hợp với nhu cầu của ứng dụng.

Để bắt đầu, hãy tạo các bài kiểm tra tùy chỉnh để xác minh rằng các instance trong Auto Scaling group của bạn đang hoạt động đúng và có thể xử lý traffic đến. Nếu health check bạn cấu hình phát hiện một instance không phản hồi, hãy đánh dấu instance đó là `Unhealthy`, điều này khiến Amazon EC2 Auto Scaling thay thế nó ngay lập tức.

Bạn có thể gửi health status của một instance trực tiếp tới Amazon EC2 Auto Scaling bằng AWS CLI hoặc SDK. Các ví dụ sau cho thấy cách dùng AWS CLI để cấu hình health status của một instance rồi xác minh health status của instance đó.

**💡 Giải thích thêm**

```
Bài kiểm tra tùy chỉnh của bạn phát hiện instance không phản hồi
   → gọi set-instance-health ... --health-status Unhealthy
   → Amazon EC2 Auto Scaling thay instance ngay lập tức
   → kiểm tra lại bằng describe-auto-scaling-groups
```

---

## 1. Đặt health status thành Unhealthy

**📘 Theo docs AWS**

Dùng lệnh [set-instance-health](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/set-instance-health.html) sau để đặt health status của instance được chỉ định thành `Unhealthy`.

```
aws autoscaling set-instance-health --instance-id i-1234567890abcdef0 --health-status Unhealthy
```

Theo mặc định, lệnh này tuân theo health check grace period. Tuy nhiên, bạn có thể ghi đè hành vi này và không tuân theo grace period bằng cách thêm tùy chọn `--no-should-respect-grace-period`.

**💡 Giải thích thêm**

| Lệnh | Grace period |
|---|---|
| `set-instance-health ... --health-status Unhealthy` | Được tuân theo (mặc định) |
| Thêm `--no-should-respect-grace-period` | Bị bỏ qua |

---

## 2. Kiểm tra health status

**📘 Theo docs AWS**

Dùng lệnh [describe-auto-scaling-groups](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/describe-auto-scaling-groups.html) sau để xác minh health status của instance là `Unhealthy`.

```
aws autoscaling describe-auto-scaling-groups --auto-scaling-group-names my-asg
```

Sau đây là ví dụ response cho thấy health status của instance là `Unhealthy`, và instance đang terminate.

```json
{
    "AutoScalingGroups": [
        {
            ....
            "Instances": [
                {
                    "ProtectedFromScaleIn": false,
                    "AvailabilityZone": "us-west-2a",
                    "LaunchTemplate": {
                        "LaunchTemplateName": "my-launch-template",
                        "Version": "1",
                        "LaunchTemplateId": "lt-1234567890abcdef0"
                    },
                    "InstanceId": "i-1234567890abcdef0",
                    "InstanceType": "t2.micro",
                    "HealthStatus": "Unhealthy",
                    "LifecycleState": "Terminating"
                },
                ...
            ]
        }
    ]
}
```

**💡 Giải thích thêm**

- `"HealthStatus": "Unhealthy"`: giá trị bạn vừa đặt bằng `set-instance-health`.
- `"LifecycleState": "Terminating"`: instance đang bị terminate để thay thế.
- `....` và `...` trong JSON là phần bị lược bớt trong ví dụ gốc.

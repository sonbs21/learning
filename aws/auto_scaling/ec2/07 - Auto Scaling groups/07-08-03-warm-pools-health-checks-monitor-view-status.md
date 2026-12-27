# View health check status and the reason for health check failures

> Nguồn: **Amazon EC2 Auto Scaling User Guide — View health check status and the reason for health check failures**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/warm-pools-health-checks-monitor-view-status.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Lệnh CLI, tên API và output JSON giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [07-08-00-ec2-auto-scaling-warm-pools.md](07-08-00-ec2-auto-scaling-warm-pools.md)

---

## Mục lục

1. [Health check cho instance trong warm pool](#1-health-check-cho-instance-trong-warm-pool)
2. [Xem trạng thái và lý do lỗi (console)](#2-xem-trạng-thái-và-lý-do-lỗi-console)
3. [Xem trạng thái và lý do lỗi (AWS CLI)](#3-xem-trạng-thái-và-lý-do-lỗi-aws-cli)

---

## 1. Health check cho instance trong warm pool

**📘 Theo docs AWS**

Health check cho phép Amazon EC2 Auto Scaling xác định khi nào một instance unhealthy và cần bị terminate. Với instance warm pool giữ ở trạng thái `Stopped`, nó dùng hiểu biết của Amazon EBS về tính khả dụng của instance `Stopped` để xác định instance unhealthy. Nó làm việc này bằng cách gọi API `DescribeVolumeStatus` để xác định trạng thái của EBS volume gắn với instance. Với instance warm pool giữ ở trạng thái `Running`, nó dựa vào EC2 status check để xác định health của instance. Dù không có health check grace period cho instance warm pool, Amazon EC2 Auto Scaling không bắt đầu kiểm tra health của instance cho tới khi lifecycle hook hoàn tất.

Khi phát hiện một instance unhealthy, Amazon EC2 Auto Scaling tự động xóa instance unhealthy và tạo một instance mới để thay. Instance thường bị terminate trong vài phút sau khi trượt health check. Để biết thêm, xem [View the reason for health check failures](../10%20-%20Monitor/10-01-05-replace-unhealthy-instance.md).

Custom health check cũng được hỗ trợ. Điều này hữu ích nếu bạn có hệ thống health check riêng có thể phát hiện health của instance và gửi thông tin này tới Amazon EC2 Auto Scaling. Để biết thêm, xem [Set up a custom health check for your Auto Scaling group](../10%20-%20Monitor/10-01-04-set-up-a-custom-health-check.md).

Trên Amazon EC2 Auto Scaling console, bạn có thể xem trạng thái (healthy hoặc unhealthy) của instance warm pool. Bạn cũng có thể xem health status bằng AWS CLI hoặc một trong các SDK.

**💡 Giải thích thêm**

| Pool state | Auto Scaling xác định health bằng |
|---|---|
| `Stopped` | Trạng thái EBS volume gắn với instance (API `DescribeVolumeStatus`) |
| `Running` | EC2 status check |

- Không có health check grace period cho instance warm pool, nhưng health chỉ được kiểm tra **sau khi lifecycle hook hoàn tất**.
- Unhealthy → bị xóa và thay bằng instance mới, thường trong vài phút.

---

## 2. Xem trạng thái và lý do lỗi (console)

**📘 Theo docs AWS**

**Để xem trạng thái instance warm pool (console)**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/), và chọn **Auto Scaling Groups** ở navigation pane.
2. Chọn check box cạnh Auto Scaling group.

   Một split pane mở ra ở cuối trang **Auto Scaling groups**.
3. Trên tab **Instance management**, dưới **Warm pool instances**, cột **Lifecycle** chứa trạng thái của instance.

   Cột **Health status** cho thấy đánh giá của Amazon EC2 Auto Scaling về health của instance.

   > **Lưu ý**
   > Instance mới bắt đầu ở trạng thái healthy. Cho tới khi lifecycle hook hoàn tất, health của instance không được kiểm tra.

**Để xem lý do health check thất bại (console)**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/), và chọn **Auto Scaling Groups** ở navigation pane.
2. Chọn check box cạnh Auto Scaling group.

   Một split pane mở ra ở cuối trang **Auto Scaling groups**.
3. Trên tab **Activity**, dưới **Activity history**, cột **Status** cho biết Auto Scaling group đã launch hoặc terminate instance thành công hay chưa.

   Nếu nó đã terminate instance unhealthy nào, cột **Cause** hiển thị ngày giờ terminate và lý do health check thất bại. Ví dụ, "At 2021-04-01T21:48:35Z an instance was taken out of service in response to EBS volume health check failure".

**💡 Giải thích thêm**

| Muốn xem | Tab | Cột |
|---|---|---|
| Trạng thái vòng đời | **Instance management** → **Warm pool instances** | **Lifecycle** |
| Healthy/unhealthy | **Instance management** → **Warm pool instances** | **Health status** |
| Lý do bị terminate | **Activity** → **Activity history** | **Cause** |

---

## 3. Xem trạng thái và lý do lỗi (AWS CLI)

**📘 Theo docs AWS**

**Để xem trạng thái instance warm pool (AWS CLI)**

Xem warm pool của một Auto Scaling group bằng lệnh [describe-warm-pool](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/describe-warm-pool.html) sau.

```bash
aws autoscaling describe-warm-pool --auto-scaling-group-name my-asg
```

Output mẫu.

```json
{
    "WarmPoolConfiguration": {
        "MinSize": 0,
        "PoolState": "Stopped"
    },
    "Instances": [
        {
            "InstanceId": "i-0b5e5e7521cfaa46c",
            "InstanceType": "t2.micro",
            "AvailabilityZone": "us-west-2a",
            "LifecycleState": "Warmed:Stopped",
            "HealthStatus": "Healthy",
            "LaunchTemplate": {
                "LaunchTemplateId": "lt-08c4cd42f320d5dcd",
                "LaunchTemplateName": "my-template-for-auto-scaling",
                "Version": "1"
            }
        },
        {
            "InstanceId": "i-0e21af9dcfb7aa6bf",
            "InstanceType": "t2.micro",
            "AvailabilityZone": "us-west-2a",
            "LifecycleState": "Warmed:Stopped",
            "HealthStatus": "Healthy",
            "LaunchTemplate": {
                "LaunchTemplateId": "lt-08c4cd42f320d5dcd",
                "LaunchTemplateName": "my-template-for-auto-scaling",
                "Version": "1"
            }
        }
    ]
}
```

**Để xem lý do health check thất bại (AWS CLI)**

Dùng lệnh [describe-scaling-activities](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/describe-scaling-activities.html) sau.

```bash
aws autoscaling describe-scaling-activities --auto-scaling-group-name my-asg
```

Sau đây là response mẫu, trong đó `Description` cho biết Auto Scaling group đã terminate một instance và `Cause` cho biết lý do health check thất bại.

Scaling activity được sắp theo thời điểm bắt đầu. Activity vẫn đang diễn ra được mô tả trước.

```json
{
  "Activities": [
    {
      "ActivityId": "4c65e23d-a35a-4e7d-b6e4-2eaa8753dc12",
      "AutoScalingGroupName": "my-asg",
      "Description": "Terminating EC2 instance: i-04925c838b6438f14",
      "Cause": "At 2021-04-01T21:48:35Z an instance was taken out of service in response to EBS volume health check failure.",
      "StartTime": "2021-04-01T21:48:35.859Z",
      "EndTime": "2021-04-01T21:49:18Z",
      "StatusCode": "Successful",
      "Progress": 100,
      "Details": "{\"Subnet ID\":\"subnet-5ea0c127\",\"Availability Zone\":\"us-west-2a\"...}",
      "AutoScalingGroupARN": "arn:aws:autoscaling:us-west-2:123456789012:autoScalingGroup:283179a2-f3ce-423d-93f6-66bb518232f7:autoScalingGroupName/my-asg"
    },
...
  ]
}
```

**💡 Giải thích thêm**

| Lệnh | Trường cần xem |
|---|---|
| `describe-warm-pool` | `WarmPoolConfiguration` (`MinSize`, `PoolState`); mỗi instance có `LifecycleState` (ví dụ `Warmed:Stopped`) và `HealthStatus` |
| `describe-scaling-activities` | `Description` (instance nào bị terminate), `Cause` (lý do health check thất bại) |

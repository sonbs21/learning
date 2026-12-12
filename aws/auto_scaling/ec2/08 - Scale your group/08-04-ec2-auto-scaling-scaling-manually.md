# Manual scaling for Amazon EC2 Auto Scaling

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Manual scaling for Amazon EC2 Auto Scaling**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/ec2-auto-scaling-scaling-manually.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Lệnh CLI, tham số, output JSON và tên nút/cột trên console giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [08-00-scale-your-group.md](08-00-scale-your-group.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Đổi desired capacity của Auto Scaling group hiện có](#1-đổi-desired-capacity-của-auto-scaling-group-hiện-có)
2. [Terminate instance trong Auto Scaling group (AWS CLI)](#2-terminate-instance-trong-auto-scaling-group-aws-cli)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể điều chỉnh thủ công số EC2 instance trong Auto Scaling group bất cứ lúc nào. Việc đổi số instance thủ công này gọi là *manual scaling*. Manual scaling là lựa chọn thay thế cho auto scaling, đặc biệt nếu bạn muốn thay đổi capacity một lần.

Sau khi bạn scale group thủ công, Amazon EC2 Auto Scaling tiếp tục các hoạt động auto scaling bình thường dựa trên scaling policy và scheduled action bạn đã định nghĩa. Với group bật default instance warmup, mọi instance mới đều trải qua một khoảng warmup trước khi bắt đầu đóng góp vào các metric dùng cho auto scaling. Khoảng warmup này giúp group ổn định ở capacity mới. Để biết thêm, xem [Set the default instance warmup for an Auto Scaling group](08-03-00-ec2-auto-scaling-default-instance-warmup.md).

Đôi khi, bạn có thể muốn tạm tắt scaling policy và scheduled action trước khi scale group thủ công. Làm vậy ngăn xung đột phát sinh giữa thao tác scale thủ công và các hoạt động scaling tự động. Để biết thêm, xem [Turn off scaling activities](../16%20-%20Troubleshoot/16-00-troubleshooting.md#2-tắt-các-scaling-activity).

**💡 Giải thích thêm**

- Manual scaling = tự đổi số instance, hợp với thay đổi **một lần**.
- Scale tay xong, scaling policy và scheduled action vẫn tiếp tục chạy như cũ → có thể tạm tắt chúng trước để tránh xung đột.
- Có default instance warmup: instance mới phải qua warmup rồi mới tính vào metric.

---

## 1. Đổi desired capacity của Auto Scaling group hiện có

**📘 Theo docs AWS**

Khi bạn đổi desired capacity của Auto Scaling group, Amazon EC2 Auto Scaling quản lý quá trình launch và terminate instance để đạt kích thước desired mới.

### 1.1 Console

**Để đổi kích thước Auto Scaling group**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/), và chọn **Auto Scaling Groups** ở navigation pane.
2. Chọn check box cạnh Auto Scaling group.

   Một split pane hiện ra ở cuối trang.
3. Trên tab **Details**, chọn **Group details**, **Edit**.
4. Ở **Desired capacity**, tăng hoặc giảm desired capacity. Ví dụ, để tăng kích thước group thêm một, nếu giá trị hiện tại là `1`, nhập `2`.

   Nếu giá trị **Desired capacity** mới lớn hơn **Min desired capacity** và **Max desired capacity**, **Max desired capacity** được tự động tăng lên bằng giá trị desired capacity mới.
5. Khi xong, chọn **Update**.

Xác minh rằng kích thước group bạn chỉ định dẫn tới đúng số instance được launch. Ví dụ, nếu bạn tăng kích thước group thêm một, hãy xác minh Auto Scaling group đã launch thêm một instance.

**Để xác minh kích thước Auto Scaling group đã thay đổi**

1. Trên tab **Activity**, trong **Activity history**, bạn có thể xem tiến độ các activity gắn với Auto Scaling group. Cột **Status** cho biết trạng thái hiện tại của instance. Trong khi instance đang launch, cột status hiển thị `Not yet in service`. Trạng thái đổi thành `Successful` sau khi instance được launch. Bạn cũng có thể dùng biểu tượng refresh để xem trạng thái hiện tại của instance. Để biết thêm, xem [Verify a scaling activity for an Auto Scaling group](08-06-05-as-verify-scaling-activity.md).
2. Trên tab **Instance management**, trong **Instances**, bạn có thể xem trạng thái của instance. Instance mất một chút thời gian để launch.
   - Cột **Lifecycle** cho biết trạng thái của instance. Ban đầu, instance ở trạng thái `Pending`. Sau khi instance sẵn sàng nhận traffic, trạng thái của nó là `InService`.
   - Cột **Health status** cho biết kết quả health check của Amazon EC2 Auto Scaling trên instance.

**💡 Giải thích thêm**

| Kiểm tra | Tab | Thấy gì |
|---|---|---|
| Tiến độ scaling activity | **Activity** → **Activity history** → cột **Status** | `Not yet in service` → `Successful` |
| Trạng thái instance | **Instance management** → **Instances** → cột **Lifecycle** | `Pending` → `InService` |
| Health | Cột **Health status** | Kết quả health check |

### 1.2 AWS CLI

**📘 Theo docs AWS**

Ví dụ sau giả định bạn đã tạo một Auto Scaling group với minimum size 1 và maximum size 5. Do đó, group hiện có một instance đang chạy.

**Để đổi kích thước Auto Scaling group**

Dùng lệnh [set-desired-capacity](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/set-desired-capacity.html) để đổi kích thước Auto Scaling group, như trong ví dụ sau.

```bash
aws autoscaling set-desired-capacity --auto-scaling-group-name my-asg \
  --desired-capacity 2
```

Nếu bạn chọn tôn trọng default cooldown period của Auto Scaling group, bạn phải chỉ định tùy chọn `–-honor-cooldown` như trong ví dụ sau. Để biết thêm, xem [Scaling cooldowns for Amazon EC2 Auto Scaling](08-06-03-ec2-auto-scaling-scaling-cooldowns.md).

```bash
aws autoscaling set-desired-capacity --auto-scaling-group-name my-asg \
  --desired-capacity 2 --honor-cooldown
```

**Để xác minh kích thước Auto Scaling group**

Dùng lệnh [describe-auto-scaling-groups](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/describe-auto-scaling-groups.html) để xác nhận kích thước Auto Scaling group đã thay đổi, như trong ví dụ sau.

```bash
aws autoscaling describe-auto-scaling-groups --auto-scaling-group-name my-asg
```

Sau đây là output mẫu, cung cấp chi tiết về group và các instance đã launch.

```json
{
    "AutoScalingGroups": [
        {
            "AutoScalingGroupName": "my-asg",
            "AutoScalingGroupARN": "arn",
            "LaunchTemplate": {
                "LaunchTemplateName": "my-launch-template",
                "Version": "1",
                "LaunchTemplateId": "lt-050555ad16a3f9c7f"
            },
            "MinSize": 1,
            "MaxSize": 5,
            "DesiredCapacity": 2,
            "DefaultCooldown": 300,
            "AvailabilityZones": [
                "us-west-2a"
            ],
            "LoadBalancerNames": [],
            "TargetGroupARNs": [],
            "HealthCheckType": "EC2",
            "HealthCheckGracePeriod": 300,
            "Instances": [
                {
                    "ProtectedFromScaleIn": false,
                    "AvailabilityZone": "us-west-2a",
                    "LaunchTemplate": {
                        "LaunchTemplateName": "my-launch-template",
                        "Version": "1",
                        "LaunchTemplateId": "lt-050555ad16a3f9c7f"
                    },
                    "InstanceId": "i-05b4f7d5be44822a6",
                    "InstanceType": "t3.micro",
                    "HealthStatus": "Healthy",
                    "LifecycleState": "Pending"
                },
                {
                    "ProtectedFromScaleIn": false,
                    "AvailabilityZone": "us-west-2a",
                    "LaunchTemplate": {
                        "LaunchTemplateName": "my-launch-template",
                        "Version": "1",
                        "LaunchTemplateId": "lt-050555ad16a3f9c7f"
                    },
                    "InstanceId": "i-0c20ac468fa3049e8",
                    "InstanceType": "t3.micro",
                    "HealthStatus": "Healthy",
                    "LifecycleState": "InService"
                }
            ],
            "CreatedTime": "2019-03-18T23:30:42.611Z",
            "SuspendedProcesses": [],
            "VPCZoneIdentifier": "subnet-c87f2be0",
            "EnabledMetrics": [],
            "Tags": [],
            "TerminationPolicies": [
                "Default"
            ],
            "NewInstancesProtectedFromScaleIn": false,
            "ServiceLinkedRoleARN": "arn",
            "TrafficSources": []
        }
    ]
}
```

Để ý `DesiredCapacity` hiển thị giá trị mới. Auto Scaling group đã launch thêm một instance.

**💡 Giải thích thêm**

- `set-desired-capacity --desired-capacity 2`: đổi từ 1 lên 2 (trong giới hạn min 1, max 5).
- Thêm `--honor-cooldown` nếu muốn tôn trọng default cooldown. (Trong câu dẫn, trang gốc viết `–-honor-cooldown` với ký tự đầu là dấu gạch dài; lệnh ví dụ viết `--honor-cooldown`. Bản dịch giữ nguyên cả hai.)
- Trong output: `DesiredCapacity: 2`, một instance `Pending` (mới launch) và một instance `InService` (đã có).

---

## 2. Terminate instance trong Auto Scaling group (AWS CLI)

**📘 Theo docs AWS**

Có lúc bạn muốn scale in Auto Scaling group thủ công nhưng muốn terminate những instance cụ thể. Bạn có thể terminate một hoặc nhiều instance bằng lệnh [terminate-instance-in-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/terminate-instance-in-auto-scaling-group.html).

Để terminate một instance, chỉ định instance ID bằng tùy chọn `--instance-id` và tùy chọn `--should-decrement-desired-capacity` như trong ví dụ sau.

```bash
aws autoscaling terminate-instance-in-auto-scaling-group \
  --instance-id i-026e4c9f62c3e448c --should-decrement-desired-capacity
```

Sau đây là output mẫu, cung cấp chi tiết về scaling activity.

```json
{
    "Activities": [
        {
            "ActivityId": "b8d62b03-10d8-9df4-7377-e464ab6bd0cb",
            "AutoScalingGroupName": "my-asg",
            "Description": "Terminating EC2 instance: i-026e4c9f62c3e448c",
            "Cause": "At 2023-09-23T06:39:59Z instance i-026e4c9f62c3e448c was taken out of service in response to a user request, shrinking the capacity from 1 to 0.",
            "StartTime": "2023-09-23T06:39:59.015000+00:00",
            "StatusCode": "InProgress",
            "Progress": 0,
            "Details": "{\"Subnet ID\":\"subnet-6194ea3b\",\"Availability Zone\":\"us-west-2c\"}"
        }
    ]
}
```

Để terminate nhiều instance trong một request, chỉ định các instance ID bằng tùy chọn `--instance-ids` và chỉ định group bằng tùy chọn `--auto-scaling-group-name`. Bạn có thể terminate tối đa 100 instance mỗi request. Ví dụ sau terminate ba instance.

```bash
aws autoscaling terminate-instance-in-auto-scaling-group \
  --instance-ids i-061c63c5eb45f0416 i-0b11f4eb2b3e987df i-09b21afe8ef4dab66 \
  --auto-scaling-group-name my-asg \
  --should-decrement-desired-capacity
```

Sau đây là output mẫu.

```json
{
    "Activities": [
        {
            "ActivityId": "a1b2c3d4-e5f6-7890-abcd-111111111111",
            "AutoScalingGroupName": "my-asg",
            "Description": "Terminating EC2 instance: i-061c63c5eb45f0416",
            "Cause": "At 2024-01-15T10:30:00Z instance i-061c63c5eb45f0416 was taken out of service in response to a user request, shrinking the capacity from 5 to 4.",
            "StartTime": "2024-01-15T10:30:00.000000+00:00",
            "StatusCode": "InProgress",
            "Progress": 0,
            "Details": "{\"Subnet ID\":\"subnet-6194ea3b\",\"Availability Zone\":\"us-west-2a\"}"
        },
        {
            "ActivityId": "a1b2c3d4-e5f6-7890-abcd-222222222222",
            "AutoScalingGroupName": "my-asg",
            "Description": "Terminating EC2 instance: i-0b11f4eb2b3e987df",
            "Cause": "At 2024-01-15T10:30:00Z instance i-0b11f4eb2b3e987df was taken out of service in response to a user request, shrinking the capacity from 4 to 3.",
            "StartTime": "2024-01-15T10:30:00.000000+00:00",
            "StatusCode": "InProgress",
            "Progress": 0,
            "Details": "{\"Subnet ID\":\"subnet-6194ea3b\",\"Availability Zone\":\"us-west-2b\"}"
        },
        {
            "ActivityId": "a1b2c3d4-e5f6-7890-abcd-333333333333",
            "AutoScalingGroupName": "my-asg",
            "Description": "Terminating EC2 instance: i-09b21afe8ef4dab66",
            "Cause": "At 2024-01-15T10:30:00Z instance i-09b21afe8ef4dab66 was taken out of service in response to a user request, shrinking the capacity from 3 to 2.",
            "StartTime": "2024-01-15T10:30:00.000000+00:00",
            "StatusCode": "InProgress",
            "Progress": 0,
            "Details": "{\"Subnet ID\":\"subnet-6194ea3b\",\"Availability Zone\":\"us-west-2c\"}"
        }
    ]
}
```

Khi dùng batch termination, lưu ý các hành vi sau:

- Bạn có thể chỉ định tối đa 100 instance mỗi request.
- Mọi instance phải thuộc Auto Scaling group bạn chỉ định bằng `--auto-scaling-group-name`.
- Nếu bất kỳ instance nào không qua validation, toàn bộ request bị từ chối và không instance nào bị terminate.
- Bạn không thể chỉ định cả `--instance-id` lẫn `--instance-ids` trong cùng một request.
- Lifecycle hook được kích hoạt cho từng instance trong batch.

Tùy chọn này không có trên console. Tuy nhiên, bạn có thể dùng trang **Instances** của Amazon EC2 console để terminate một instance trong Auto Scaling group. Khi làm vậy, Amazon EC2 Auto Scaling phát hiện instance không còn chạy và tự động thay nó như một phần của quá trình health check. Mất một hai phút sau khi bạn terminate instance thì instance mới mới launch. Để biết cách terminate instance, xem [Terminate an instance](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/terminating-instances.html) trong *Amazon EC2 User Guide*.

Nếu bạn terminate instance trong group và việc đó gây phân bố không đều giữa các Availability Zone, Amazon EC2 Auto Scaling rebalance group để thiết lập lại phân bố đều, trừ khi bạn suspend process `AZRebalance`. Để biết thêm, xem [Suspend and resume Amazon EC2 Auto Scaling processes](08-09-00-as-suspend-resume-processes.md).

**💡 Giải thích thêm**

| | Một instance | Nhiều instance (batch) |
|---|---|---|
| Tùy chọn | `--instance-id` | `--instance-ids` + `--auto-scaling-group-name` |
| Giới hạn | 1 | Tối đa 100 / request |
| Ví dụ của trang | Capacity 1 → 0 | Capacity 5 → 4 → 3 → 2 |

Quy tắc batch: mọi instance cùng một group; một instance lỗi validation → cả request bị từ chối; không dùng chung `--instance-id` và `--instance-ids`; lifecycle hook chạy cho từng instance.

| Cách terminate | Kết quả |
|---|---|
| `terminate-instance-in-auto-scaling-group --should-decrement-desired-capacity` | Giảm desired capacity, không thay thế |
| Terminate từ trang **Instances** của EC2 console | Auto Scaling coi là instance không còn chạy → tự launch instance thay (sau 1–2 phút) |

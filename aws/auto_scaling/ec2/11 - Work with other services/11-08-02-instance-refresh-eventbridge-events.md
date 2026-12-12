# Instance refresh example events and patterns

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Instance refresh example events and patterns**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/instance-refresh-eventbridge-events.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên event (`detail-type`), trạng thái (`InProgress`, `RollbackInProgress`…) và trường JSON giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [11-08-00-automating-ec2-auto-scaling-with-eventbridge.md](11-08-00-automating-ec2-auto-scaling-with-eventbridge.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Instance refresh event](#1-instance-refresh-event)
   - [1.1 Checkpoint reached](#11-checkpoint-reached)
   - [1.2 Instance refresh started](#12-instance-refresh-started)
   - [1.3 Instance refresh succeeded](#13-instance-refresh-succeeded)
   - [1.4 Instance refresh failed](#14-instance-refresh-failed)
   - [1.5 Instance refresh cancelled](#15-instance-refresh-cancelled)
   - [1.6 Instance refresh rollback started](#16-instance-refresh-rollback-started)
   - [1.7 Instance refresh rollback succeeded](#17-instance-refresh-rollback-succeeded)
   - [1.8 Instance refresh rollback failed](#18-instance-refresh-rollback-failed)
2. [Lifecycle event của replace root volume trong instance refresh](#2-lifecycle-event-của-replace-root-volume-trong-instance-refresh)
   - [2.1 Bắt đầu replace root volume lifecycle action](#21-bắt-đầu-replace-root-volume-lifecycle-action)
   - [2.2 Kết thúc replace root volume lifecycle action](#22-kết-thúc-replace-root-volume-lifecycle-action)
   - [2.3 Event pattern mẫu](#23-event-pattern-mẫu)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Dùng Amazon EventBridge, bạn có thể tạo các *rule* khớp với các *event* đến và định tuyến chúng tới các *target* để xử lý.

---

## 1. Instance refresh event

**📘 Theo docs AWS**

Các ví dụ sau cho thấy event của tính năng instance refresh. Event được tạo ra theo cơ chế best-effort.

### 1.1 Checkpoint reached

Khi số instance đã được thay thế đạt tới ngưỡng phần trăm được định nghĩa cho checkpoint, Amazon EC2 Auto Scaling gửi event sau.

```json
{
  "version": "0",
  "id": "12345678-1234-1234-1234-123456789012",
  "detail-type": "EC2 Auto Scaling Instance Refresh Checkpoint Reached",
  "source": "aws.autoscaling",
  "account": "123456789012",
  "time": "yyyy-mm-ddThh:mm:ssZ",
  "region": "us-west-2",
  "resources": [
    "auto-scaling-group-arn"
  ],
  "detail": {
    "InstanceRefreshId": "ab00cf8f-9126-4f3c-8010-dbb8cad6fb86",
    "AutoScalingGroupName": "my-asg",
    "CheckpointPercentage": "50",
    "CheckpointDelay": "300"
  }
}
```

### 1.2 Instance refresh started

Khi trạng thái của một instance refresh chuyển sang `InProgress`, Amazon EC2 Auto Scaling gửi event sau.

```json
{
  "version": "0",
  "id": "12345678-1234-1234-1234-123456789012",
  "detail-type": "EC2 Auto Scaling Instance Refresh Started",
  "source": "aws.autoscaling",
  "account": "123456789012",
  "time": "yyyy-mm-ddThh:mm:ssZ",
  "region": "us-west-2",
  "resources": [
    "auto-scaling-group-arn"
  ],
  "detail": {
    "InstanceRefreshId": "c613620e-07e2-4ed2-a9e2-ef8258911ade",
    "AutoScalingGroupName": "my-asg"
  }
}
```

### 1.3 Instance refresh succeeded

Khi trạng thái của một instance refresh chuyển sang `Successful`, Amazon EC2 Auto Scaling gửi event sau.

```json
{
  "version": "0",
  "id": "12345678-1234-1234-1234-123456789012",
  "detail-type": "EC2 Auto Scaling Instance Refresh Succeeded",
  "source": "aws.autoscaling",
  "account": "123456789012",
  "time": "yyyy-mm-ddThh:mm:ssZ",
  "region": "us-west-2",
  "resources": [
    "auto-scaling-group-arn"
  ],
  "detail": {
    "InstanceRefreshId": "c613620e-07e2-4ed2-a9e2-ef8258911ade",
    "AutoScalingGroupName": "my-asg"
  }
}
```

### 1.4 Instance refresh failed

Khi trạng thái của một instance refresh chuyển sang `Failed`, Amazon EC2 Auto Scaling gửi event sau.

```json
{
  "version": "0",
  "id": "12345678-1234-1234-1234-123456789012",
  "detail-type": "EC2 Auto Scaling Instance Refresh Failed",
  "source": "aws.autoscaling",
  "account": "123456789012",
  "time": "yyyy-mm-ddThh:mm:ssZ",
  "region": "us-west-2",
  "resources": [
    "auto-scaling-group-arn"
  ],
  "detail": {
    "InstanceRefreshId": "c613620e-07e2-4ed2-a9e2-ef8258911ade",
    "AutoScalingGroupName": "my-asg"
  }
}
```

### 1.5 Instance refresh cancelled

Khi trạng thái của một instance refresh chuyển sang `Cancelled`, Amazon EC2 Auto Scaling gửi event sau.

```json
{
  "version": "0",
  "id": "12345678-1234-1234-1234-123456789012",
  "detail-type": "EC2 Auto Scaling Instance Refresh Cancelled",
  "source": "aws.autoscaling",
  "account": "123456789012",
  "time": "yyyy-mm-ddThh:mm:ssZ",
  "region": "us-west-2",
  "resources": [
    "auto-scaling-group-arn"
  ],
  "detail": {
    "InstanceRefreshId": "c613620e-07e2-4ed2-a9e2-ef8258911ade",
    "AutoScalingGroupName": "my-asg"
  }
}
```

### 1.6 Instance refresh rollback started

Khi trạng thái của một instance refresh chuyển sang `RollbackInProgress`, Amazon EC2 Auto Scaling gửi event sau.

```json
{
  "version": "0",
  "id": "12345678-1234-1234-1234-123456789012",
  "detail-type": "EC2 Auto Scaling Instance Refresh Rollback Started",
  "source": "aws.autoscaling",
  "account": "123456789012",
  "time": "yyyy-mm-ddThh:mm:ssZ",
  "region": "us-west-2",
  "resources": [
    "auto-scaling-group-arn"
  ],
  "detail": {
    "InstanceRefreshId": "c613620e-07e2-4ed2-a9e2-ef8258911ade",
    "AutoScalingGroupName": "my-asg"
  }
}
```

### 1.7 Instance refresh rollback succeeded

Khi trạng thái của một instance refresh chuyển sang `RollbackSuccessful`, Amazon EC2 Auto Scaling gửi event sau.

```json
{
  "version": "0",
  "id": "12345678-1234-1234-1234-123456789012",
  "detail-type": "EC2 Auto Scaling Instance Refresh Rollback Succeeded",
  "source": "aws.autoscaling",
  "account": "123456789012",
  "time": "yyyy-mm-ddThh:mm:ssZ",
  "region": "us-west-2",
  "resources": [
    "auto-scaling-group-arn"
  ],
  "detail": {
    "InstanceRefreshId": "c613620e-07e2-4ed2-a9e2-ef8258911ade",
    "AutoScalingGroupName": "my-asg"
  }
}
```

### 1.8 Instance refresh rollback failed

Khi trạng thái của một instance refresh chuyển sang `Failed`, Amazon EC2 Auto Scaling gửi event sau.

```json
{
  "version": "0",
  "id": "12345678-1234-1234-1234-123456789012",
  "detail-type": "EC2 Auto Scaling Instance Refresh Rollback Failed",
  "source": "aws.autoscaling",
  "account": "123456789012",
  "time": "yyyy-mm-ddThh:mm:ssZ",
  "region": "us-west-2",
  "resources": [
    "auto-scaling-group-arn"
  ],
  "detail": {
    "InstanceRefreshId": "c613620e-07e2-4ed2-a9e2-ef8258911ade",
    "AutoScalingGroupName": "my-asg"
  }
}
```

**💡 Giải thích thêm**

| Trạng thái instance refresh mới | `detail-type` |
|---|---|
| (đạt ngưỡng % của checkpoint) | `EC2 Auto Scaling Instance Refresh Checkpoint Reached` |
| `InProgress` | `EC2 Auto Scaling Instance Refresh Started` |
| `Successful` | `EC2 Auto Scaling Instance Refresh Succeeded` |
| `Failed` | `EC2 Auto Scaling Instance Refresh Failed` |
| `Cancelled` | `EC2 Auto Scaling Instance Refresh Cancelled` |
| `RollbackInProgress` | `EC2 Auto Scaling Instance Refresh Rollback Started` |
| `RollbackSuccessful` | `EC2 Auto Scaling Instance Refresh Rollback Succeeded` |
| `Failed` (khi đang rollback) | `EC2 Auto Scaling Instance Refresh Rollback Failed` |

- Phần `detail` của các event này gọn: chỉ `InstanceRefreshId` và `AutoScalingGroupName`.
- Riêng *Checkpoint Reached* có thêm `CheckpointPercentage` (ví dụ `50`) và `CheckpointDelay` (ví dụ `300` giây).

---

## 2. Lifecycle event của replace root volume trong instance refresh

**📘 Theo docs AWS**

Khi bạn thêm lifecycle hook vào Auto Scaling group, Amazon EC2 Auto Scaling gửi event tới EventBridge khi một instance chuyển vào wait state. Để biết thêm, xem [Use lifecycle hooks with replace root volume](../09%20-%20Replace%20your%20instances/09-01-05-replace-root-volume.md#5-dùng-lifecycle-hook-với-replace-root-volume).

Các ví dụ sau cho thấy event khi Auto Scaling group của bạn có instance đang được thay root volume trong quá trình instance refresh. Event được phát ra theo cơ chế best-effort.

### 2.1 Bắt đầu replace root volume lifecycle action

Khi một instance được chọn để thay root volume trong Instance Refresh và trạng thái của nó chuyển sang `ReplacingRootVolume:Wait`.

```json
{
  "version": "0",
  "id": "12345678-1234-1234-1234-123456789012",
  "detail-type": "EC2 Instance-terminate Lifecycle Action",
  "source": "aws.autoscaling",
  "account": "123456789012",
  "time": "2021-01-13T00:12:37.214Z",
  "region": "us-west-2",
  "resources": [
    "auto-scaling-group-arn"
  ],
  "detail": {
    "LifecycleActionToken": "71514b9d-6a40-4b26-8523-05e7eEXAMPLE",
    "AutoScalingGroupName": "my-asg",
    "LifecycleHookName": "my-terminate-lifecycle-hook",
    "EC2InstanceId": "i-1234567890abcdef0",
    "LifecycleTransition": "autoscaling:EC2_INSTANCE_TERMINATING",
    "NotificationMetadata": "additional-info",
    "Origin": "AutoScalingGroup",
    "Destination": "AutoScalingGroup",
    "Action": "ReplaceRootVolume"
  }
}
```

### 2.2 Kết thúc replace root volume lifecycle action

Khi một instance đã thay root volume xong và trạng thái của nó chuyển sang `Pending:Wait`.

```json
{
  "version": "0",
  "id": "12345678-1234-1234-1234-123456789012",
  "detail-type": "EC2 Instance-launch Lifecycle Action",
  "source": "aws.autoscaling",
  "account": "123456789012",
  "time": "2021-01-13T00:12:37.214Z",
  "region": "us-west-2",
  "resources": [
    "auto-scaling-group-arn"
  ],
  "detail": {
    "LifecycleActionToken": "71514b9d-6a40-4b26-8523-05e7eEXAMPLE",
    "AutoScalingGroupName": "my-asg",
    "LifecycleHookName": "my-launch-lifecycle-hook",
    "EC2InstanceId": "i-1234567890abcdef0",
    "LifecycleTransition": "autoscaling:EC2_INSTANCE_LAUNCHING",
    "NotificationMetadata": "additional-info",
    "Origin": "AutoScalingGroup",
    "Destination": "AutoScalingGroup",
    "Action": "ReplaceRootVolume"
  }
}
```

### 2.3 Event pattern mẫu

Phần trước cung cấp các event mẫu do Amazon EC2 Auto Scaling phát ra trong một instance refresh dùng chiến lược replace root volume. Event pattern của EventBridge có cùng cấu trúc với các event mà chúng khớp. Pattern trích dẫn các trường bạn muốn khớp và đưa ra giá trị bạn đang tìm. Các trường sau trong event tạo thành event pattern được định nghĩa trong rule để gọi một hành động:

- `"source": "aws.autoscaling"` — Xác định event đến từ Amazon EC2 Auto Scaling.
- `"detail-type": "EC2 Instance-launch Lifecycle Action"` — Xác định loại event.
- `"Action": "ReplaceRootVolume"` — Xác định hành động nào đang được thực hiện trên instance.

Dùng event pattern mẫu sau để bắt mọi event liên quan tới các instance đang chuẩn bị thay root volume:

```json
{
  "source": [ "aws.autoscaling" ],
  "detail-type": [ "EC2 Instance-terminate Lifecycle Action" ],
  "detail": {
      "Action": [ "ReplaceRootVolume" ]
   }
}
```

Dùng event pattern mẫu sau để bắt mọi event liên quan tới các instance quay lại phục vụ sau khi thay root volume xong:

```json
{
  "source": [ "aws.autoscaling" ],
  "detail-type": [ "EC2 Instance-launch Lifecycle Action" ],
  "detail": {
      "Action": [ "ReplaceRootVolume" ]
   }
}
```

**💡 Giải thích thêm**

Replace root volume **dùng lại** hai `detail-type` của lifecycle hook thông thường, nên phải lọc thêm bằng `detail.Action`:

| Giai đoạn | Trạng thái | `detail-type` | `Origin` / `Destination` | `Action` |
|---|---|---|---|---|
| Bắt đầu thay root volume | `ReplacingRootVolume:Wait` | `EC2 Instance-terminate Lifecycle Action` | `AutoScalingGroup` / `AutoScalingGroup` | `ReplaceRootVolume` |
| Thay xong, quay lại phục vụ | `Pending:Wait` | `EC2 Instance-launch Lifecycle Action` | `AutoScalingGroup` / `AutoScalingGroup` | `ReplaceRootVolume` |

Nguyên tắc của event pattern theo trang này: pattern có **cùng cấu trúc** với event, mỗi trường cần khớp được viết kèm **mảng** các giá trị chấp nhận (`"source": [ "aws.autoscaling" ]`).

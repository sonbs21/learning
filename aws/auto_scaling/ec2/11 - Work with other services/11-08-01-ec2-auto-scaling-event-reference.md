# Amazon EC2 Auto Scaling event reference

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Amazon EC2 Auto Scaling event reference**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/ec2-auto-scaling-event-reference.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên event (`detail-type`), tên trạng thái (`Pending:Wait`…) và trường JSON giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [11-08-00-automating-ec2-auto-scaling-with-eventbridge.md](11-08-00-automating-ec2-auto-scaling-with-eventbridge.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Lifecycle action event](#1-lifecycle-action-event)
   - [1.1 Scale-out lifecycle action](#11-scale-out-lifecycle-action)
   - [1.2 Scale-in lifecycle action](#12-scale-in-lifecycle-action)
2. [Event scale thành công](#2-event-scale-thành-công)
   - [2.1 Event scale-out thành công](#21-event-scale-out-thành-công)
   - [2.2 Event scale-in thành công](#22-event-scale-in-thành-công)
3. [Event scale không thành công](#3-event-scale-không-thành-công)
   - [3.1 Event scale-out không thành công](#31-event-scale-out-không-thành-công)
   - [3.2 Event scale-in không thành công](#32-event-scale-in-không-thành-công)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Dùng Amazon EventBridge, bạn có thể tạo các *rule* khớp với các *event* đến và định tuyến chúng tới các *target* để xử lý.

---

## 1. Lifecycle action event

**📘 Theo docs AWS**

Khi bạn thêm lifecycle hook vào Auto Scaling group, Amazon EC2 Auto Scaling gửi event tới EventBridge khi một instance chuyển vào wait state. Event được tạo ra theo cơ chế best-effort (cố gắng hết mức, không đảm bảo).

### 1.1 Scale-out lifecycle action

Event mẫu sau cho thấy Amazon EC2 Auto Scaling đã chuyển một instance sang trạng thái `Pending:Wait` do một launch lifecycle hook.

```json
{
  "version": "0",
  "id": "12345678-1234-1234-1234-123456789012",
  "detail-type": "EC2 Instance-launch Lifecycle Action",
  "source": "aws.autoscaling",
  "account": "123456789012",
  "time": "yyyy-mm-ddThh:mm:ssZ",
  "region": "us-west-2",
  "resources": [
    "auto-scaling-group-arn"
  ],
  "detail": { 
    "LifecycleActionToken": "87654321-4321-4321-4321-210987654321", 
    "AutoScalingGroupName": "my-asg", 
    "LifecycleHookName": "my-lifecycle-hook", 
    "EC2InstanceId": "i-1234567890abcdef0", 
    "LifecycleTransition": "autoscaling:EC2_INSTANCE_LAUNCHING",
    "NotificationMetadata": "additional-info",
    "Origin": "EC2",
    "Destination": "AutoScalingGroup"
  } 
}
```

### 1.2 Scale-in lifecycle action

Event mẫu sau cho thấy Amazon EC2 Auto Scaling đã chuyển một instance sang trạng thái `Terminating:Wait` do một termination lifecycle hook.

> **Important**
> Khi một Auto Scaling group trả instance về warm pool lúc scale in, việc trả instance về warm pool cũng có thể tạo ra event `EC2 Instance-terminate Lifecycle Action`. Các event được gửi khi một instance chuyển sang wait state lúc scale in có giá trị `Destination` là `WarmPool`. Để biết thêm, xem [Instance reuse policy](../07%20-%20Auto%20Scaling%20groups/07-08-00-ec2-auto-scaling-warm-pools.md#1-khái-niệm-cốt-lõi).

```json
{
  "version": "0",
  "id": "12345678-1234-1234-1234-123456789012",
  "detail-type": "EC2 Instance-terminate Lifecycle Action",
  "source": "aws.autoscaling",
  "account": "123456789012",
  "time": "yyyy-mm-ddThh:mm:ssZ",
  "region": "us-west-2",
  "resources": [
    "auto-scaling-group-arn"
  ],
  "detail": { 
    "LifecycleActionToken":"87654321-4321-4321-4321-210987654321", 
    "AutoScalingGroupName":"my-asg", 
    "LifecycleHookName":"my-lifecycle-hook", 
    "EC2InstanceId":"i-1234567890abcdef0", 
    "LifecycleTransition":"autoscaling:EC2_INSTANCE_TERMINATING", 
    "NotificationMetadata":"additional-info",
    "Origin": "AutoScalingGroup",
    "Destination": "EC2"
  } 
}
```

**💡 Giải thích thêm**

| | Scale out | Scale in |
|---|---|---|
| `detail-type` | `EC2 Instance-launch Lifecycle Action` | `EC2 Instance-terminate Lifecycle Action` |
| Trạng thái instance | `Pending:Wait` | `Terminating:Wait` |
| `LifecycleTransition` | `autoscaling:EC2_INSTANCE_LAUNCHING` | `autoscaling:EC2_INSTANCE_TERMINATING` |
| `Origin` → `Destination` | `EC2` → `AutoScalingGroup` | `AutoScalingGroup` → `EC2` (hoặc `WarmPool` nếu trả về warm pool) |

- Chỉ có event loại này khi group **có lifecycle hook**.
- Event mang theo `LifecycleActionToken`, `LifecycleHookName`, `EC2InstanceId` — đủ để biết đúng instance và hook nào đang chờ.

---

## 2. Event scale thành công

**📘 Theo docs AWS**

Các ví dụ sau cho thấy các loại event cho những lần scale thành công. Event được tạo ra theo cơ chế best-effort.

### 2.1 Event scale-out thành công

Event mẫu sau cho thấy Amazon EC2 Auto Scaling đã launch thành công một instance.

```json
{
  "version": "0",
  "id": "12345678-1234-1234-1234-123456789012",
  "detail-type": "EC2 Instance Launch Successful",
  "source": "aws.autoscaling",
  "account": "123456789012",
  "time": "yyyy-mm-ddThh:mm:ssZ",
  "region": "us-west-2",
  "resources": [
    "auto-scaling-group-arn",
    "instance-arn"
  ],
  "detail": {
    "StatusCode": "InProgress",
    "Description": "Launching a new EC2 instance: i-12345678",
    "AutoScalingGroupName": "my-asg",
    "ActivityId": "87654321-4321-4321-4321-210987654321",
    "Details": {
      "Availability Zone": "us-west-2b",
      "Subnet ID": "subnet-12345678"
    },
    "RequestId": "12345678-1234-1234-1234-123456789012",
    "StatusMessage": "",
    "EndTime": "yyyy-mm-ddThh:mm:ssZ",
    "EC2InstanceId": "i-1234567890abcdef0",
    "StartTime": "yyyy-mm-ddThh:mm:ssZ",
    "Cause": "description-text",
    "Origin": "EC2",
    "Destination": "AutoScalingGroup"
  }
}
```

### 2.2 Event scale-in thành công

Event mẫu sau cho thấy Amazon EC2 Auto Scaling đã terminate thành công một instance.

> **Important**
> Khi một Auto Scaling group trả instance về warm pool lúc scale in, việc trả instance về warm pool cũng có thể tạo ra event `EC2 Instance Terminate Successful`. Các event được gửi khi một instance trả về warm pool thành công có giá trị `Destination` là `WarmPool`. Để biết thêm, xem [Instance reuse policy](../07%20-%20Auto%20Scaling%20groups/07-08-00-ec2-auto-scaling-warm-pools.md#1-khái-niệm-cốt-lõi).

```json
{
  "version": "0",
  "id": "12345678-1234-1234-1234-123456789012",
  "detail-type": "EC2 Instance Terminate Successful",
  "source": "aws.autoscaling",
  "account": "123456789012",
  "time": "yyyy-mm-ddThh:mm:ssZ",
  "region": "us-west-2",
  "resources": [
    "auto-scaling-group-arn",
    "instance-arn"
  ],
  "detail": {
    "StatusCode": "InProgress",
    "Description": "Terminating EC2 instance: i-12345678",
    "AutoScalingGroupName": "my-asg",
    "ActivityId": "87654321-4321-4321-4321-210987654321",
    "Details": {
      "Availability Zone": "us-west-2b",
      "Subnet ID": "subnet-12345678"
    },
    "RequestId": "12345678-1234-1234-1234-123456789012",
    "StatusMessage": "",
    "EndTime": "yyyy-mm-ddThh:mm:ssZ",
    "EC2InstanceId": "i-1234567890abcdef0",
    "StartTime": "yyyy-mm-ddThh:mm:ssZ",
    "Cause": "description-text",
    "Origin": "AutoScalingGroup",
    "Destination": "EC2"
  }
}
```

---

## 3. Event scale không thành công

**📘 Theo docs AWS**

Các ví dụ sau cho thấy các loại event cho những lần scale không thành công. Event được tạo ra theo cơ chế best-effort.

### 3.1 Event scale-out không thành công

Event mẫu sau cho thấy Amazon EC2 Auto Scaling đã không launch được một instance.

```json
{
  "version": "0",
  "id": "12345678-1234-1234-1234-123456789012",
  "detail-type": "EC2 Instance Launch Unsuccessful",
  "source": "aws.autoscaling",
  "account": "123456789012",
  "time": "yyyy-mm-ddThh:mm:ssZ",
  "region": "us-west-2",
  "resources": [
    "auto-scaling-group-arn",
    "instance-arn"
  ],
  "detail": {
    "StatusCode": "Failed",
    "AutoScalingGroupName": "my-asg",
    "ActivityId": "87654321-4321-4321-4321-210987654321",
    "Details": {
      "Availability Zone": "us-west-2b",
      "Subnet ID": "subnet-12345678"
    },
    "RequestId": "12345678-1234-1234-1234-123456789012",
    "StatusMessage": "message-text",
    "EndTime": "yyyy-mm-ddThh:mm:ssZ",
    "EC2InstanceId": "i-1234567890abcdef0",
    "StartTime": "yyyy-mm-ddThh:mm:ssZ",
    "Cause": "description-text",
    "Origin": "EC2",
    "Destination": "AutoScalingGroup"
  }
}
```

### 3.2 Event scale-in không thành công

Event mẫu sau cho thấy Amazon EC2 Auto Scaling đã không terminate được một instance.

> **Important**
> Khi một Auto Scaling group trả instance về warm pool lúc scale in, việc trả instance về warm pool thất bại cũng có thể tạo ra event `EC2 Instance Terminate Unsuccessful`. Các event được gửi khi một instance không trả về được warm pool có giá trị `Destination` là `WarmPool`. Để biết thêm, xem [Instance reuse policy](../07%20-%20Auto%20Scaling%20groups/07-08-00-ec2-auto-scaling-warm-pools.md#1-khái-niệm-cốt-lõi).

```json
{
  "version": "0",
  "id": "12345678-1234-1234-1234-123456789012",
  "detail-type": "EC2 Instance Terminate Unsuccessful",
  "source": "aws.autoscaling",
  "account": "123456789012",
  "time": "yyyy-mm-ddThh:mm:ssZ",
  "region": "us-west-2",
  "resources": [
    "auto-scaling-group-arn",
    "instance-arn"
  ],
  "detail": {
    "StatusCode": "Failed",
    "AutoScalingGroupName": "my-asg",
    "ActivityId": "87654321-4321-4321-4321-210987654321",
    "Details": {
      "Availability Zone": "us-west-2b",
      "Subnet ID": "subnet-12345678"
    },
    "RequestId": "12345678-1234-1234-1234-123456789012",
    "StatusMessage": "message-text",
    "EndTime": "yyyy-mm-ddThh:mm:ssZ",
    "EC2InstanceId": "i-1234567890abcdef0",
    "StartTime": "yyyy-mm-ddThh:mm:ssZ",
    "Cause": "description-text",
    "Origin": "AutoScalingGroup",
    "Destination": "EC2"
  }
}
```

**💡 Giải thích thêm (cho mục 1–3)**

Tổng hợp 6 `detail-type` trên trang này:

| `detail-type` | Ý nghĩa | `StatusCode` trong mẫu |
|---|---|---|
| `EC2 Instance-launch Lifecycle Action` | Instance vào `Pending:Wait` (có launch hook) | — |
| `EC2 Instance-terminate Lifecycle Action` | Instance vào `Terminating:Wait` (có termination hook) | — |
| `EC2 Instance Launch Successful` | Launch thành công | `InProgress` |
| `EC2 Instance Terminate Successful` | Terminate thành công | `InProgress` |
| `EC2 Instance Launch Unsuccessful` | Launch thất bại | `Failed` |
| `EC2 Instance Terminate Unsuccessful` | Terminate thất bại | `Failed` |

- Mọi event đều có `"source": "aws.autoscaling"`.
- Event scale thành công/thất bại có thêm `ActivityId`, `Cause`, `StatusMessage`, `Details` (Availability Zone, Subnet ID) và hai ARN trong `resources` (group + instance).
- Với warm pool, cả ba loại event phía terminate đều có thể xuất hiện khi instance **trả về warm pool** chứ không thật sự bị terminate — phân biệt bằng `Destination: WarmPool`.

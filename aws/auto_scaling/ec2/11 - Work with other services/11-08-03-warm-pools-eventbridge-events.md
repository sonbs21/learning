# Warm pool example events and patterns

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Warm pool example events and patterns**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/warm-pools-eventbridge-events.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *Warm pool*, *event pattern*, *predefined pattern*, tên event và trường JSON giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [11-08-00-automating-ec2-auto-scaling-with-eventbridge.md](11-08-00-automating-ec2-auto-scaling-with-eventbridge.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Event mẫu](#1-event-mẫu)
   - [1.1 Scale-out lifecycle action](#11-scale-out-lifecycle-action)
   - [1.2 Scale-in lifecycle action](#12-scale-in-lifecycle-action)
2. [Event pattern mẫu](#2-event-pattern-mẫu)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Amazon EC2 Auto Scaling hỗ trợ một số predefined pattern (pattern định nghĩa sẵn) trong Amazon EventBridge. Điều này đơn giản hóa cách tạo event pattern: bạn chọn giá trị các trường trên một form, và EventBridge tạo pattern cho bạn. Hiện tại, Amazon EC2 Auto Scaling không hỗ trợ predefined pattern cho bất kỳ event nào được phát ra bởi Auto Scaling group có warm pool. Bạn phải nhập pattern dưới dạng một JSON object. Phần này và chủ đề [Create EventBridge rules for warm pool events](11-08-04-02-warm-pool-events-eventbridge-rules.md) cho bạn thấy cách dùng event pattern để chọn event và gửi chúng tới target.

Để tạo EventBridge rule lọc các event liên quan tới warm pool mà Amazon EC2 Auto Scaling gửi tới EventBridge, hãy đưa vào các trường `Origin` và `Destination` từ phần `detail` của event.

Giá trị của `Origin` và `Destination` có thể là:

`EC2` | `AutoScalingGroup` | `WarmPool`

**💡 Giải thích thêm**

- Với event của group **có warm pool**, console **không** có form chọn sẵn → bạn tự viết JSON pattern.
- Chìa khóa để lọc: cặp `Origin` → `Destination` trong `detail`, mỗi trường nhận một trong ba giá trị `EC2`, `AutoScalingGroup`, `WarmPool`.

---

## 1. Event mẫu

**📘 Theo docs AWS**

Khi bạn thêm lifecycle hook vào Auto Scaling group, Amazon EC2 Auto Scaling gửi event tới EventBridge khi một instance chuyển vào wait state. Để biết thêm, xem [Use lifecycle hooks with a warm pool in Auto Scaling group](../07%20-%20Auto%20Scaling%20groups/07-08-01-warm-pool-instance-lifecycle.md).

Phần này gồm các ví dụ về những event này khi Auto Scaling group của bạn có warm pool. Event được phát ra theo cơ chế best-effort.

> **Note**
> Về các event mà Amazon EC2 Auto Scaling gửi tới EventBridge khi scale thành công, xem [Successful scaling events](11-08-01-ec2-auto-scaling-event-reference.md#2-event-scale-thành-công). Về các event khi scale không thành công, xem [Unsuccessful scaling events](11-08-01-ec2-auto-scaling-event-reference.md#3-event-scale-không-thành-công).

### 1.1 Scale-out lifecycle action

Các event được gửi khi một instance chuyển vào wait state trong sự kiện scale out có giá trị `detail-type` là `EC2 Instance-launch Lifecycle Action`. Trong object `detail`, giá trị của các thuộc tính `Origin` và `Destination` cho biết instance đến từ đâu và đang đi đâu.

Trong event scale out mẫu này, một instance mới được launch và trạng thái của nó chuyển sang `Warmed:Pending:Wait` vì nó được thêm vào warm pool. Để biết thêm, xem [Lifecycle state transitions for instances in a warm pool](../07%20-%20Auto%20Scaling%20groups/07-08-01-warm-pool-instance-lifecycle.md#1-chuyển-trạng-thái-vòng-đời-của-instance-trong-warm-pool).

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
    "Origin": "EC2",
    "Destination": "WarmPool"
  } 
}
```

Trong event scale out mẫu này, trạng thái của instance chuyển sang `Pending:Wait` vì nó được thêm vào Auto Scaling group từ warm pool. Để biết thêm, xem [Lifecycle state transitions for instances in a warm pool](../07%20-%20Auto%20Scaling%20groups/07-08-01-warm-pool-instance-lifecycle.md#1-chuyển-trạng-thái-vòng-đời-của-instance-trong-warm-pool).

```json
{
  "version": "0",
  "id": "12345678-1234-1234-1234-123456789012",
  "detail-type": "EC2 Instance-launch Lifecycle Action",
  "source": "aws.autoscaling",
  "account": "123456789012",
  "time": "2021-01-19T00:35:52.359Z",
  "region": "us-west-2",
  "resources": [
    "auto-scaling-group-arn"
  ],
  "detail": { 
    "LifecycleActionToken": "19cc4d4a-e450-4d1c-b448-0de67EXAMPLE", 
    "AutoScalingGroupName": "my-asg",
    "LifecycleHookName": "my-launch-lifecycle-hook", 
    "EC2InstanceId": "i-1234567890abcdef0", 
    "LifecycleTransition": "autoscaling:EC2_INSTANCE_LAUNCHING",
    "NotificationMetadata": "additional-info",
    "Origin": "WarmPool",
    "Destination": "AutoScalingGroup"
  } 
}
```

### 1.2 Scale-in lifecycle action

Các event được gửi khi một instance chuyển vào wait state trong sự kiện scale in có giá trị `detail-type` là `EC2 Instance-terminate Lifecycle Action`. Trong object `detail`, giá trị của các thuộc tính `Origin` và `Destination` cho biết instance đến từ đâu và đang đi đâu.

Trong event scale in mẫu này, trạng thái của một instance chuyển sang `Warmed:Pending:Wait` vì nó được trả về warm pool. Để biết thêm, xem [Lifecycle state transitions for instances in a warm pool](../07%20-%20Auto%20Scaling%20groups/07-08-01-warm-pool-instance-lifecycle.md#1-chuyển-trạng-thái-vòng-đời-của-instance-trong-warm-pool).

```json
{
  "version": "0",
  "id": "12345678-1234-1234-1234-123456789012",
  "detail-type": "EC2 Instance-terminate Lifecycle Action",
  "source": "aws.autoscaling",
  "account": "123456789012",
  "time": "2022-03-28T00:12:37.214Z",
  "region": "us-west-2",
  "resources": [
    "auto-scaling-group-arn"
  ],
  "detail": { 
    "LifecycleActionToken": "42694b3d-4b70-6a62-8523-09a1eEXAMPLE", 
    "AutoScalingGroupName": "my-asg", 
    "LifecycleHookName": "my-termination-lifecycle-hook", 
    "EC2InstanceId": "i-1234567890abcdef0", 
    "LifecycleTransition": "autoscaling:EC2_INSTANCE_TERMINATING",
    "NotificationMetadata": "additional-info",
    "Origin": "AutoScalingGroup",
    "Destination": "WarmPool"
  } 
}
```

**💡 Giải thích thêm**

Ba event mẫu trên trang:

| Tình huống | `detail-type` | `Origin` → `Destination` | Trạng thái |
|---|---|---|---|
| Instance mới launch vào warm pool | `EC2 Instance-launch Lifecycle Action` | `EC2` → `WarmPool` | `Warmed:Pending:Wait` |
| Instance từ warm pool vào group (scale out) | `EC2 Instance-launch Lifecycle Action` | `WarmPool` → `AutoScalingGroup` | `Pending:Wait` |
| Instance trả về warm pool (scale in) | `EC2 Instance-terminate Lifecycle Action` | `AutoScalingGroup` → `WarmPool` | `Warmed:Pending:Wait` |

Cùng một `detail-type` launch nhưng hai ý nghĩa khác nhau — chỉ phân biệt được nhờ `Origin`/`Destination`.

---

## 2. Event pattern mẫu

**📘 Theo docs AWS**

Phần trước cung cấp các event mẫu do Amazon EC2 Auto Scaling phát ra.

Event pattern của EventBridge có cùng cấu trúc với các event mà chúng khớp. Pattern trích dẫn các trường bạn muốn khớp và đưa ra giá trị bạn đang tìm.

Các trường sau trong event tạo thành event pattern được định nghĩa trong rule để gọi một hành động:

- `"source": "aws.autoscaling"` — Xác định event đến từ Amazon EC2 Auto Scaling.
- `"detail-type": "EC2 Instance-launch Lifecycle Action"` — Xác định loại event.
- `"Origin": "EC2"` — Xác định instance đến từ đâu.
- `"Destination": "WarmPool"` — Xác định instance đang đi đâu.

Dùng event pattern mẫu sau để bắt mọi event `EC2 Instance-launch Lifecycle Action` liên quan tới các instance đi vào warm pool.

```
{
  "source": [ "aws.autoscaling" ],
  "detail-type": [ "EC2 Instance-launch Lifecycle Action" ],
  "detail": {
      "Origin": [ "EC2" ],
      "Destination": [ "WarmPool" ]
   }
}
```

Dùng event pattern mẫu sau để bắt mọi event `EC2 Instance-launch Lifecycle Action` liên quan tới các instance rời warm pool do một sự kiện scale out.

```
{
  "source": [ "aws.autoscaling" ],
  "detail-type": [ "EC2 Instance-launch Lifecycle Action" ],
  "detail": {
      "Origin": [ "WarmPool" ],
      "Destination": [ "AutoScalingGroup" ]
   }
}
```

Dùng event pattern mẫu sau để bắt mọi event `EC2 Instance-launch Lifecycle Action` liên quan tới các instance launch trực tiếp vào Auto Scaling group.

```
{
  "source": [ "aws.autoscaling" ],
  "detail-type": [ "EC2 Instance-launch Lifecycle Action" ],
  "detail": {
      "Origin": [ "EC2" ],
      "Destination": [ "AutoScalingGroup" ]
   }
}
```

Dùng event pattern mẫu sau để bắt mọi event `EC2 Instance-terminate Lifecycle Action` liên quan tới các instance trả về warm pool khi scale in.

```
{
  "source": [ "aws.autoscaling" ],
  "detail-type": [ "EC2 Instance-terminate Lifecycle Action" ],
  "detail": {
      "Origin": [ "AutoScalingGroup" ],
      "Destination": [ "WarmPool" ]
   }
}
```

Dùng event pattern mẫu sau để bắt mọi event liên quan tới `EC2 Instance-launch Lifecycle Action`, bất kể origin hay destination.

```
{
  "source": [ "aws.autoscaling" ],
  "detail-type": [ "EC2 Instance-launch Lifecycle Action" ]
}
```

**💡 Giải thích thêm**

| Muốn bắt | `detail-type` | `Origin` | `Destination` |
|---|---|---|---|
| Instance vào warm pool | launch | `EC2` | `WarmPool` |
| Instance rời warm pool khi scale out | launch | `WarmPool` | `AutoScalingGroup` |
| Instance launch thẳng vào group | launch | `EC2` | `AutoScalingGroup` |
| Instance trả về warm pool khi scale in | terminate | `AutoScalingGroup` | `WarmPool` |
| Mọi launch lifecycle action | launch | (bỏ trống) | (bỏ trống) |

Bỏ một trường khỏi pattern = không lọc theo trường đó.

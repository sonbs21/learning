# Manage retained instances

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Manage retained instances**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/manage-retained-instances.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên trạng thái (`Terminating:Retained`…), tên metric và lệnh CLI giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [07-07-03-00-instance-lifecycle-policy.md](07-07-03-00-instance-lifecycle-policy.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Trạng thái vòng đời của instance được giữ lại](#1-trạng-thái-vòng-đời-của-instance-được-giữ-lại)
2. [Giám sát instance được giữ lại](#2-giám-sát-instance-được-giữ-lại)
3. [Terminate instance được giữ lại](#3-terminate-instance-được-giữ-lại)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Giám sát và kiểm soát các Amazon EC2 instance đã được chuyển sang retained state. Dùng CloudWatch metric để theo dõi instance được giữ lại, rồi terminate thủ công instance được giữ lại sau khi hoàn tất các hành động tùy chỉnh.

Instance được giữ lại **không** được tính vào desired capacity của Amazon EC2 Auto Scaling group. Khi một instance vào retained state, Auto Scaling launch một instance thay thế để duy trì desired capacity. Ví dụ, giả sử Auto Scaling group có desired capacity là 10. Khi một instance vào trạng thái `Terminating:Retained`, Auto Scaling launch một instance thay thế để duy trì desired capacity 10. Lúc này bạn có tổng cộng 11 instance đang chạy: 10 trong group đang hoạt động cộng 1 instance được giữ lại. Phí Amazon EC2 tiêu chuẩn áp dụng cho cả 11 instance cho tới khi bạn terminate thủ công instance được giữ lại.

**💡 Giải thích thêm**

```
Desired capacity = 10
1 instance → Terminating:Retained   (không còn tính vào desired capacity)
Auto Scaling launch 1 instance thay thế
→ 10 instance trong group + 1 instance retained = 11 instance, trả tiền cho cả 11
```

---

## 1. Trạng thái vòng đời của instance được giữ lại

**📘 Theo docs AWS**

Hiểu cách instance chuyển qua các trạng thái vòng đời khi dùng instance lifecycle policy. Instance đi theo một đường cụ thể, từ terminate bình thường, qua giữ lại, tới terminate cuối cùng.

*Khi việc giữ lại được kích hoạt, instance chuyển qua các trạng thái sau:*

1. `Terminating` - Bắt đầu terminate bình thường
2. `Terminating:Wait` - Lifecycle hook thực thi
3. `Terminating:Proceed` - Lifecycle action kết thúc (dù thành công hay thất bại)
4. `Terminating:Retained` - Hook thất bại, instance được giữ lại để can thiệp thủ công

Instance trong warm pool đi theo đường trạng thái khác nhau tùy tình huống:

*Instance scale trở lại vào warm pool:*

1. `Warmed:Pending` - Bắt đầu chuyển vào warm pool bình thường
2. `Warmed:Pending:Wait` - Lifecycle hook thực thi
3. `Warmed:Pending:Proceed` - Lifecycle action kết thúc (dù thành công hay thất bại)
4. `Warmed:Pending:Retained` - Hook thất bại, instance được giữ lại để can thiệp thủ công

*Instance bị terminate từ warm pool:*

1. `Warmed:Terminating` - Bắt đầu terminate bình thường
2. `Warmed:Terminating:Wait` - Lifecycle hook thực thi
3. `Warmed:Terminating:Proceed` - Lifecycle action kết thúc (dù thành công hay thất bại)
4. `Warmed:Terminating:Retained` - Hook thất bại, instance được giữ lại để can thiệp thủ công

Một instance ở nguyên retained state cho tới khi bạn terminate nó. Để biết thêm, xem [Terminate retained instances](#3-terminate-instance-được-giữ-lại).

Instance trong warm pool **luôn** vào lại `Warmed:Terminating:Wait`. Điều này xảy ra vì `TerminateInstanceInAutoScalingGroup` terminate instance chứ không đưa nó về warm pool. Vì vậy một instance ở `Warmed:Pending:Retained` không quay lại `Warmed:Pending:Wait`. Nếu lifecycle action lại bị abandon, instance được giữ lại ở `Warmed:Terminating:Retained`, chứ không phải `Warmed:Pending:Retained`.

**💡 Giải thích thêm**

Ba đường trạng thái có cùng một khuôn: `<X>` → `<X>:Wait` → `<X>:Proceed` → `<X>:Retained`.

| Tình huống | `<X>` | Trạng thái giữ lại |
|---|---|---|
| Terminate thường | `Terminating` | `Terminating:Retained` |
| Scale về warm pool | `Warmed:Pending` | `Warmed:Pending:Retained` |
| Terminate từ warm pool | `Warmed:Terminating` | `Warmed:Terminating:Retained` |

Khi bạn terminate một instance warm pool đang được giữ lại (kể cả từ `Warmed:Pending:Retained`), nó vào `Warmed:Terminating:Wait`. Nếu lại bị abandon, nó thành `Warmed:Terminating:Retained`.

---

## 2. Giám sát instance được giữ lại

**📘 Theo docs AWS**

Vì Amazon EC2 instance được giữ lại phát sinh chi phí và cần can thiệp thủ công, việc giám sát chúng là thiết yếu. Amazon EC2 Auto Scaling cung cấp một số CloudWatch metric để theo dõi instance được giữ lại.

Bật group metric để theo dõi instance được giữ lại:

```bash
aws autoscaling enable-metrics-collection \
--auto-scaling-group-name my-asg \
--metrics GroupTerminatingRetainedInstances
```

Các metric có sẵn là:

- `GroupTerminatingRetainedInstances` cho biết số instance ở trạng thái `Terminating:Retained`.
- `GroupTerminatingRetainedCapacity` cho biết số capacity unit tương ứng với các instance ở trạng thái `Terminating:Retained`.
- `WarmPoolTerminatingRetainedCapacity` theo dõi các instance được giữ lại đang terminate từ warm pool.
- `WarmPoolPendingRetainedCapacity` theo dõi các instance được giữ lại đang quay về warm pool.

Bạn cũng có thể xem scaling activity của Amazon EC2 Auto Scaling group để hiểu vì sao instance bị giữ lại. Hãy tìm các termination activity có `StatusCode: Cancelled` và status reason message cho biết lifecycle hook thất bại:

```bash
aws autoscaling describe-scaling-activities \
--auto-scaling-group-name my-asg
```

AWS khuyến nghị tạo CloudWatch alarm trên các metric này để cảnh báo bạn khi instance vào retained state. Điều này giúp bạn theo dõi tác động chi phí và đảm bảo bạn không quên dọn các instance cần can thiệp thủ công.

**💡 Giải thích thêm**

| Metric | Theo dõi |
|---|---|
| `GroupTerminatingRetainedInstances` | Số instance ở `Terminating:Retained` |
| `GroupTerminatingRetainedCapacity` | Số capacity unit của các instance ở `Terminating:Retained` |
| `WarmPoolTerminatingRetainedCapacity` | Instance retained đang terminate từ warm pool |
| `WarmPoolPendingRetainedCapacity` | Instance retained đang quay về warm pool |

- Muốn biết **vì sao** bị giữ lại: `describe-scaling-activities`, tìm `StatusCode: Cancelled`.
- Khuyến nghị: đặt **CloudWatch alarm** trên các metric trên để không quên instance đang tốn tiền.

---

## 3. Terminate instance được giữ lại

**📘 Theo docs AWS**

Sau khi hoàn tất các hành động tùy chỉnh, terminate instance được giữ lại bằng cách gọi API [TerminateInstanceInAutoScalingGroup](https://docs.aws.amazon.com/autoscaling/ec2/APIReference/API_TerminateInstanceInAutoScalingGroup.html):

```bash
aws autoscaling terminate-instance-in-auto-scaling-group \
--instance-id i-1234567890abcdef0 \
--no-should-decrement-desired-capacity
```

> **Lưu ý**
> Lời gọi này gọi lại các termination lifecycle hook, nên instance chỉ terminate sau khi bạn hoàn tất lifecycle action mới với kết quả `CONTINUE`. Gọi [CompleteLifecycleAction](https://docs.aws.amazon.com/autoscaling/ec2/APIReference/API_CompleteLifecycleAction.html) **trước** lời gọi này sẽ thất bại với `ValidationError`, vì instance được giữ lại không có lifecycle action nào đang diễn ra. Bạn không cần đổi instance lifecycle policy trước.

**💡 Giải thích thêm**

Thứ tự đúng để dọn một instance được giữ lại:

1. Làm xong các hành động tùy chỉnh.
2. Gọi `terminate-instance-in-auto-scaling-group`.
3. Termination hook chạy **lại** → hoàn tất lifecycle action mới với `CONTINUE` → instance terminate.

Gọi `CompleteLifecycleAction` trước bước 2 → `ValidationError`. Không cần đổi instance lifecycle policy trước khi làm.

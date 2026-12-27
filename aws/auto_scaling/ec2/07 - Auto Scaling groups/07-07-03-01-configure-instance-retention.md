# Configure instance retention

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Configure instance retention**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/configure-instance-retention.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Lệnh CLI, tham số và nội dung JSON giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [07-07-03-00-instance-lifecycle-policy.md](07-07-03-00-instance-lifecycle-policy.md)

---

## Mục lục

0. [Phần mở đầu và retention trigger](#0-phần-mở-đầu-và-retention-trigger)
1. [Cấu hình bằng console](#1-cấu-hình-bằng-console)
2. [Cấu hình bằng AWS CLI](#2-cấu-hình-bằng-aws-cli)

---

## 0. Phần mở đầu và retention trigger

**📘 Theo docs AWS**

Thiết lập Amazon EC2 Auto Scaling group để giữ lại instance khi termination lifecycle action thất bại.

Để dùng instance lifecycle policy trong Auto Scaling group, bạn **cũng phải** cấu hình một termination lifecycle hook. Nếu bạn cấu hình instance lifecycle policy mà không có termination lifecycle hook nào, policy **không có tác dụng**. Instance lifecycle policy chỉ áp dụng khi termination lifecycle action bị abandon, không áp dụng khi chúng hoàn tất thành công với kết quả `CONTINUE`.

Instance lifecycle policy dùng retention trigger để xác định khi nào giữ lại một instance. Trigger `TerminateHookAbandon` gây ra việc giữ lại trong một số tình huống:

- Khi bạn gọi tường minh API [CompleteLifecycleAction](https://docs.aws.amazon.com/autoscaling/ec2/APIReference/API_CompleteLifecycleAction.html) với kết quả `ABANDON`.
- Khi một termination lifecycle action có default result `ABANDON` bị timeout vì đạt heartbeat timeout mà không nhận được heartbeat.
- Khi một termination lifecycle action có default result `ABANDON` đạt global timeout, tức 48 giờ hoặc 100 lần heartbeat timeout, lấy giá trị nhỏ hơn.

**💡 Giải thích thêm**

- Điều kiện bắt buộc: phải có **termination lifecycle hook**. Policy một mình không làm gì.
- `TerminateHookAbandon` kích hoạt trong 3 trường hợp:

| Trường hợp | Điều kiện |
|---|---|
| Gọi `CompleteLifecycleAction` với `ABANDON` | Chủ động báo thất bại |
| Hết heartbeat timeout mà không có heartbeat | Hook có default result `ABANDON` |
| Hết global timeout (min(48 giờ, 100 × heartbeat timeout)) | Hook có default result `ABANDON` |

Hai trường hợp timeout chỉ dẫn tới giữ lại khi default result của hook là `ABANDON`. Các bước bên dưới cũng đều đặt default result là **Abandon**.

---

## 1. Cấu hình bằng console

**📘 Theo docs AWS**

**Để cấu hình instance retention**

1. Mở Amazon EC2 Auto Scaling console.
2. Tạo Auto Scaling group (instance lifecycle policy mặc định là Terminate).
3. Vào trang chi tiết của Auto Scaling group và chọn tab **Instance Management**.
4. Ở **Instance lifecycle policy for lifecycle hooks**, chọn **Retain**.
5. Tạo termination lifecycle hook với:
   - Lifecycle transition đặt là **Instance terminate**
   - Default result đặt là **Abandon**

---

## 2. Cấu hình bằng AWS CLI

**📘 Theo docs AWS**

**Để cấu hình instance retention**

Dùng lệnh [create-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/create-auto-scaling-group.html) với một instance lifecycle policy:

```bash
aws autoscaling create-auto-scaling-group \
--auto-scaling-group-name my-asg \
--launch-template LaunchTemplateName=my-template,Version='$Latest' \
--min-size 1 \
--max-size 3 \
--desired-capacity 2 \
--vpc-zone-identifier subnet-12345678 \
--instance-lifecycle-policy file://lifecycle-policy.json
```

Nội dung của `lifecycle-policy.json`:

```json
{
    "RetentionTriggers": {
        "TerminateHookAbandon": "retain"
    }
}
```

**Để thêm termination lifecycle hook**

Dùng lệnh [put-lifecycle-hook](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/put-lifecycle-hook.html):

```bash
aws autoscaling put-lifecycle-hook \
--lifecycle-hook-name my-termination-hook \
--auto-scaling-group-name my-asg \
--lifecycle-transition autoscaling:EC2_INSTANCE_TERMINATING \
--default-result ABANDON \
--heartbeat-timeout 300
```

**💡 Giải thích thêm**

Cần đủ cả hai thứ, dù làm bằng console hay CLI:

| Thành phần | Console | CLI |
|---|---|---|
| Instance lifecycle policy | Tab **Instance Management** → **Retain** | `--instance-lifecycle-policy` với `"TerminateHookAbandon": "retain"` |
| Termination lifecycle hook | Transition **Instance terminate**, default result **Abandon** | `put-lifecycle-hook --lifecycle-transition autoscaling:EC2_INSTANCE_TERMINATING --default-result ABANDON` |

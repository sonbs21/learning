# Cancel an instance refresh using the AWS Management Console or AWS CLI

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Cancel an instance refresh using the AWS Management Console or AWS CLI**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/cancel-instance-refresh.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên trạng thái, tùy chọn và lệnh CLI giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [09-01-00-asg-instance-refresh.md](09-01-00-asg-instance-refresh.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Hủy instance refresh (console)](#1-hủy-instance-refresh-console)
2. [Hủy instance refresh (AWS CLI)](#2-hủy-instance-refresh-aws-cli)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể hủy một instance refresh vẫn đang diễn ra. Bạn không thể hủy sau khi nó đã kết thúc.

Hủy instance refresh **không** rollback các instance đã được thay. Để rollback thay đổi trên instance, hãy thực hiện rollback. Để biết thêm, xem [Undo changes with a manual or auto rollback](09-01-07-instance-refresh-rollback.md).

---

## 1. Hủy instance refresh (console)

**📘 Theo docs AWS**

**Để hủy instance refresh**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/), và chọn **Auto Scaling Groups** ở navigation pane.
2. Chọn check box cạnh Auto Scaling group.
3. Trên tab **Instance refresh**, trong **Active instance refresh**, chọn **Actions**, **Cancel**.
4. Khi được hỏi xác nhận, chọn **Confirm**.

Trạng thái của instance refresh được đặt là **Cancelling**. Sau khi hủy xong, trạng thái của instance refresh được đặt là **Cancelled**.

---

## 2. Hủy instance refresh (AWS CLI)

**📘 Theo docs AWS**

**Để hủy instance refresh**

Dùng lệnh [cancel-instance-refresh](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/cancel-instance-refresh.html) từ AWS CLI và cung cấp tên Auto Scaling group.

```bash
aws autoscaling cancel-instance-refresh --auto-scaling-group-name my-asg
```

Output mẫu:

```json
{
    "InstanceRefreshId": "08b91cf7-8fa6-48af-b6a6-d227f40f1b9b"
}
```

**Để hủy instance refresh mà không chờ các instance đang chuyển trạng thái**

Dùng tùy chọn `--no-wait-for-transitioning-instances` với lệnh [cancel-instance-refresh](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/cancel-instance-refresh.html) từ AWS CLI để hủy instance refresh mà không chờ các instance đang chuyển trạng thái.

```bash
aws autoscaling cancel-instance-refresh —auto-scaling-group-name my-asg --no-wait-for-transitioning-instances
```

Mặc định, khi bạn hủy instance refresh, Amazon EC2 Auto Scaling chờ mọi lần launch và terminate đang dở hoàn tất rồi mới đặt trạng thái **Cancelled**. Nếu bạn có instance với draining period dài hoặc cần bắt đầu instance refresh mới ngay, bạn có thể dùng lệnh này để không phải chờ các thao tác chuyển trạng thái đó.

Khi bạn dùng tùy chọn này, trạng thái instance refresh đổi thành **Cancelled**, cho phép bạn bắt đầu instance refresh mới. Mọi lần launch và terminate đang dở tiếp tục chạy ngầm.

**💡 Giải thích thêm**

| | Mặc định | `--no-wait-for-transitioning-instances` |
|---|---|---|
| Trạng thái | **Cancelling** → chờ launch/terminate đang dở xong → **Cancelled** | **Cancelled** ngay |
| Launch/terminate đang dở | Chờ xong | Vẫn chạy ngầm |
| Start refresh mới | Sau khi Cancelled | Được ngay |

- Hủy ≠ rollback: instance đã thay vẫn giữ cấu hình mới.
- Lỗi của trang gốc: lệnh thứ hai viết `—auto-scaling-group-name` (dấu gạch dài em dash) thay vì `--auto-scaling-group-name`; dán nguyên vào terminal sẽ lỗi. Bản dịch giữ nguyên như trang gốc.

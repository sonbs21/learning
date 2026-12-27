# Enable checkpoints using the using the AWS Management Console or AWS CLI

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Enable checkpoints using the using the AWS Management Console or AWS CLI**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/enable-checkpoints-console-cli.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *Checkpoint*, tên trường trên console, tham số `CheckpointPercentages`/`CheckpointDelay` và lệnh CLI giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [09-01-09-00-asg-adding-checkpoints-instance-refresh.md](09-01-09-00-asg-adding-checkpoints-instance-refresh.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Bật checkpoint (console)](#1-bật-checkpoint-console)
2. [Bật checkpoint (AWS CLI)](#2-bật-checkpoint-aws-cli)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể dùng AWS Management Console hoặc AWS CLI để bật checkpoint.

**💡 Giải thích thêm**

Tiêu đề trang gốc lặp chữ "using the using the" — lỗi đánh máy của trang gốc, bản dịch giữ nguyên tiêu đề.

---

## 1. Bật checkpoint (console)

**📘 Theo docs AWS**

Bạn có thể bật checkpoint trước khi bắt đầu instance refresh để thay instance theo cách tăng dần hoặc theo giai đoạn. Việc này cho thêm thời gian để kiểm tra.

**Để bắt đầu instance refresh có dùng checkpoint**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/), và chọn **Auto Scaling Groups** ở navigation pane.
2. Chọn check box cạnh Auto Scaling group.

   Một split pane mở ra ở cuối trang **Auto Scaling groups**.
3. Trên tab **Instance refresh**, trong **Active instance refresh**, chọn **Start instance refresh**.
4. Trên trang **Start instance refresh**, nhập giá trị cho **Minimum healthy percentage** và **Instance warmup**.
5. Chọn check box **Enable checkpoints**.

   Việc này hiển thị một ô để bạn định nghĩa ngưỡng phần trăm cho checkpoint đầu tiên.
6. Ở **Proceed until \_\_\_\_ % of the group is refreshed**, nhập một số (1–100). Số này đặt phần trăm cho checkpoint đầu tiên.
7. Để thêm checkpoint khác, chọn **Add checkpoint** rồi định nghĩa phần trăm cho checkpoint tiếp theo.
8. Để chỉ định Amazon EC2 Auto Scaling chờ bao lâu sau khi đạt một checkpoint, cập nhật các trường trong **Wait for `1` `hour` between checkpoints**. Đơn vị thời gian có thể là giờ, phút, hoặc giây.
9. Nếu đã chọn xong cho instance refresh, chọn **Start instance refresh**.

---

## 2. Bật checkpoint (AWS CLI)

**📘 Theo docs AWS**

Để bắt đầu instance refresh có bật checkpoint bằng AWS CLI, bạn cần một file cấu hình định nghĩa các tham số sau:

- `CheckpointPercentages`: Chỉ định các giá trị ngưỡng cho phần trăm instance được thay. Các giá trị ngưỡng này tạo thành các checkpoint. Khi phần trăm instance đã được thay và warm up xong đạt một trong các ngưỡng chỉ định, thao tác chờ một khoảng thời gian chỉ định. Bạn chỉ định số giây chờ trong `CheckpointDelay`. Khi hết khoảng thời gian chỉ định, instance refresh tiếp tục cho tới khi đạt checkpoint tiếp theo (nếu có).
- `CheckpointDelay`: Chỉ định khoảng thời gian, tính bằng giây, chờ sau khi đạt một checkpoint trước khi tiếp tục. Chọn một khoảng thời gian đủ để thực hiện các bước kiểm tra.

Giá trị cuối cùng trong mảng `CheckpointPercentages` mô tả phần trăm Auto Scaling group cần được thay thành công. Thao tác chuyển sang `Successful` sau khi phần trăm này được thay thành công và mỗi instance được xem là đã khởi tạo xong.

**Để tạo nhiều checkpoint**

Để tạo nhiều checkpoint, dùng lệnh [start-instance-refresh](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/start-instance-refresh.html) mẫu sau. Ví dụ này cấu hình một instance refresh ban đầu refresh một phần trăm Auto Scaling group. Sau khi chờ 10 phút, nó refresh 19 phần trăm tiếp theo và chờ thêm 10 phút. Cuối cùng, nó refresh phần còn lại của group rồi kết thúc thao tác.

```bash
aws autoscaling start-instance-refresh --cli-input-json file://config.json
```

Nội dung `config.json`:

```json
{
    "AutoScalingGroupName": "my-asg",
    "Preferences": {
      "InstanceWarmup": 60,
      "MinHealthyPercentage": 80,
      "CheckpointPercentages": [1,20,100],
      "CheckpointDelay": 600
    }
}
```

**Để tạo một checkpoint**

Để tạo một checkpoint duy nhất, dùng lệnh [start-instance-refresh](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/start-instance-refresh.html) mẫu sau. Ví dụ này cấu hình một instance refresh ban đầu refresh 20 phần trăm Auto Scaling group. Sau khi chờ 10 phút, nó refresh phần còn lại của group rồi kết thúc thao tác.

```bash
aws autoscaling start-instance-refresh --cli-input-json file://config.json
```

Nội dung `config.json`:

```json
{
    "AutoScalingGroupName": "my-asg",
    "Preferences": {
      "InstanceWarmup": 60,
      "MinHealthyPercentage": 80,
      "CheckpointPercentages": [20,100],
      "CheckpointDelay": 600
    }
}
```

**Để refresh một phần Auto Scaling group**

Để chỉ thay một phần Auto Scaling group rồi dừng hẳn, dùng lệnh [start-instance-refresh](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/start-instance-refresh.html) mẫu sau. Ví dụ này cấu hình một instance refresh ban đầu refresh một phần trăm Auto Scaling group. Sau khi chờ 10 phút, nó refresh 19 phần trăm tiếp theo rồi kết thúc thao tác.

```bash
aws autoscaling start-instance-refresh --cli-input-json file://config.json
```

Nội dung `config.json`:

```json
{
    "AutoScalingGroupName": "my-asg",
    "Preferences": {
      "InstanceWarmup": 60,
      "MinHealthyPercentage": 80,
      "CheckpointPercentages": [1,20],
      "CheckpointDelay": 600
    }
}
```

**💡 Giải thích thêm**

Ba ví dụ chỉ khác nhau ở `CheckpointPercentages` (cùng `CheckpointDelay` 600 giây = 10 phút):

| `CheckpointPercentages` | Diễn ra | Kết thúc ở |
|---|---|---|
| `[1,20,100]` | 1% → chờ 10' → tới 20% → chờ 10' → phần còn lại | 100% |
| `[20,100]` | 20% → chờ 10' → phần còn lại | 100% |
| `[1,20]` | 1% → chờ 10' → tới 20% | **20%** (partial refresh) |

Giá trị **cuối** của mảng = phần trăm phải thay xong để trạng thái thành `Successful`.

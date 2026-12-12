# Enable the default instance warmup for a group

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Enable the default instance warmup for a group**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/enable-default-instance-warmup.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Lệnh CLI, tham số và tên nút trên console giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [08-03-00-ec2-auto-scaling-default-instance-warmup.md](08-03-00-ec2-auto-scaling-default-instance-warmup.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Bật cho group mới](#1-bật-cho-group-mới)
2. [Bật cho group hiện có](#2-bật-cho-group-hiện-có)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể bật default instance warmup khi tạo Auto Scaling group. Bạn cũng có thể bật nó cho group hiện có.

Khi bật tính năng default instance warmup, bạn không còn phải chỉ định giá trị cho các tham số warmup của các tính năng sau:

- [Instance refresh](../09%20-%20Replace%20your%20instances/09-01-01-instance-refresh-overview.md#2-khái-niệm-cốt-lõi)
- [Target tracking scaling](08-06-01-00-as-scaling-target-tracking.md#4-định-nghĩa-thời-gian-instance-warmup)
- [Step scaling](08-06-02-00-as-scaling-simple-step.md#4-instance-warmup)

---

## 1. Bật cho group mới

**📘 Theo docs AWS**

**Để bật default instance warmup cho group mới (console)**

Khi tạo Auto Scaling group, trên trang **Configure advanced options**, dưới **Additional settings**, chọn tùy chọn **Enable default instance warmup**. Chọn thời gian warmup ứng dụng cần.

**Để bật default instance warmup cho group mới (AWS CLI)**

Để bật default instance warmup cho Auto Scaling group, thêm tùy chọn `--default-instance-warmup` và chỉ định một giá trị, tính bằng giây, từ 0 tới 3600. Sau khi đã bật, giá trị `-1` sẽ tắt thiết lập này.

Lệnh [create-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/create-auto-scaling-group.html) sau tạo một Auto Scaling group tên my-asg và bật default instance warmup với giá trị 120 giây.

```bash
aws autoscaling create-auto-scaling-group --auto-scaling-group-name my-asg --default-instance-warmup 120 ...
```

> **Mẹo**
> Nếu lệnh này báo lỗi, hãy đảm bảo bạn đã cập nhật AWS CLI cục bộ lên phiên bản mới nhất.

---

## 2. Bật cho group hiện có

**📘 Theo docs AWS**

**Để bật default instance warmup cho group hiện có (console)**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/), và chọn **Auto Scaling Groups** ở navigation pane.
2. Trên thanh điều hướng ở đầu màn hình, chọn AWS Region nơi bạn đã tạo Auto Scaling group.
3. Chọn check box cạnh Auto Scaling group.

   Một split pane mở ra ở cuối trang.
4. Trên tab **Details**, chọn **Advanced configurations**, **Edit**.
5. Ở **Default instance warmup**, chọn thời gian warmup ứng dụng cần.
6. Chọn **Update**.

**Để bật default instance warmup cho group hiện có (AWS CLI)**

Ví dụ sau dùng lệnh [update-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/update-auto-scaling-group.html) để bật default instance warmup với giá trị 120 giây cho Auto Scaling group hiện có tên my-asg.

```bash
aws autoscaling update-auto-scaling-group --auto-scaling-group-name my-asg --default-instance-warmup 120
```

> **Mẹo**
> Nếu lệnh này báo lỗi, hãy đảm bảo bạn đã cập nhật AWS CLI cục bộ lên phiên bản mới nhất.

**💡 Giải thích thêm**

| | Group mới | Group hiện có |
|---|---|---|
| Console | **Configure advanced options** → **Additional settings** → **Enable default instance warmup** | Tab **Details** → **Advanced configurations** → **Edit** → **Default instance warmup** |
| CLI | `create-auto-scaling-group ... --default-instance-warmup 120` | `update-auto-scaling-group ... --default-instance-warmup 120` |

Giá trị `--default-instance-warmup`: 0–3600 giây để bật; `-1` để tắt (sau khi đã bật).

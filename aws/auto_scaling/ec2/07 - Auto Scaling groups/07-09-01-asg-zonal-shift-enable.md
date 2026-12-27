# Enable zonal shift using the AWS Management Console or the AWS CLI

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Enable zonal shift using the AWS Management Console or the AWS CLI**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/asg-zonal-shift-enable.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Lệnh CLI, tên tham số và tên nút trên console giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [07-09-00-ec2-auto-scaling-zonal-shift.md](07-09-00-ec2-auto-scaling-zonal-shift.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Bật zonal shift cho group mới](#1-bật-zonal-shift-cho-group-mới)
2. [Bật zonal shift cho group hiện có](#2-bật-zonal-shift-cho-group-hiện-có)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Để bật zonal shift, dùng một trong các cách sau.

---

## 1. Bật zonal shift cho group mới

**📘 Theo docs AWS**

**Để bật zonal shift cho group mới (console)**

1. Làm theo hướng dẫn ở [Create an Auto Scaling group using a launch template](07-01-01-create-asg-launch-template.md) và hoàn tất từng bước trong quy trình, tới bước 10.
2. Trên trang **Integrate with other services**, ở **Application Recovery Controller (ARC) zonal shift**, chọn checkbox để bật zonal shift.
3. Ở **Health check behavior**, chọn Ignore unhealthy hoặc Replace unhealthy. Để biết thêm, xem [How zonal shift works for Auto Scaling groups](07-09-00-ec2-auto-scaling-zonal-shift.md#2-zonal-shift-hoạt-động-thế-nào-với-auto-scaling-group).
4. Tiếp tục các bước trong [Create an Auto Scaling group using a launch template](07-01-01-create-asg-launch-template.md).

**Để bật zonal shift cho group mới (AWS CLI)**

Thêm tham số `--availability-zone-impairment-policy` vào lệnh [create-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/create-auto-scaling-group.html).

Tham số `--availability-zone-impairment-policy` có hai tùy chọn:

- **ZonalShiftEnabled** – Nếu đặt là `true`, Auto Scaling đăng ký Auto Scaling group với ARC zonal shift và bạn có thể [start, update, or cancel a zonal shift](https://docs.aws.amazon.com/r53recovery/latest/dg/arc-zonal-shift.start-cancel.html) trên ARC console. Nếu đặt là `false`, Auto Scaling hủy đăng ký Auto Scaling group khỏi ARC zonal shift. Bạn phải đã bật zonal shift thì mới đặt được `false`.
- **ImpairedZoneHealthCheckBehavior** – Nếu đặt là `replace-unhealthy`, instance unhealthy sẽ được thay ở Availability Zone có zonal shift đang hoạt động. Nếu đặt là `ignore-unhealthy`, instance unhealthy sẽ không được thay ở Availability Zone có zonal shift đang hoạt động. Để biết thêm, xem [How zonal shift works for Auto Scaling groups](07-09-00-ec2-auto-scaling-zonal-shift.md#2-zonal-shift-hoạt-động-thế-nào-với-auto-scaling-group).

Ví dụ sau bật zonal shift cho một Auto Scaling group mới tên `my-asg`.

```bash
aws autoscaling create-auto-scaling-group \
  --launch-template LaunchTemplateName=my-launch-template,Version='1' \
  --auto-scaling-group-name my-asg \
  --min-size 1 \
  --max-size 10 \
  --desired-capacity 5 \
  --availability-zones us-east-1a us-east-1b us-east-1c \
  --availability-zone-impairment-policy '{
      "ZonalShiftEnabled": true,
      "ImpairedZoneHealthCheckBehavior": IgnoreUnhealthy
    }'
```

---

## 2. Bật zonal shift cho group hiện có

**📘 Theo docs AWS**

**Để bật zonal shift cho group hiện có (console)**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/), và chọn **Auto Scaling Groups** ở navigation pane.
2. Trên thanh điều hướng ở đầu màn hình, chọn AWS Region nơi bạn đã tạo Auto Scaling group.
3. Chọn check box cạnh Auto Scaling group.

   Một split pane mở ra ở cuối trang.
4. Trên tab **Integrations**, dưới **Application Recovery Controller (ARC) zonal shift**, chọn **Edit**.
5. Chọn checkbox để bật zonal shift.
6. Ở **Health check behavior**, chọn Ignore unhealthy hoặc Replace unhealthy. Để biết thêm, xem [How zonal shift works for Auto Scaling groups](07-09-00-ec2-auto-scaling-zonal-shift.md#2-zonal-shift-hoạt-động-thế-nào-với-auto-scaling-group).
7. Chọn **Update**.

**Để bật zonal shift cho group hiện có (AWS CLI)**

Thêm tham số `--availability-zone-impairment-policy` vào lệnh [update-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/update-auto-scaling-group.html).

Tham số `--availability-zone-impairment-policy` có hai tùy chọn:

- **ZonalShiftEnabled** – Nếu đặt là `true`, Auto Scaling đăng ký Auto Scaling group với ARC zonal shift và bạn có thể [start, update, or cancel a zonal shift](https://docs.aws.amazon.com/r53recovery/latest/dg/arc-zonal-shift.start-cancel.html) trên ARC console. Nếu đặt là `false`, Auto Scaling hủy đăng ký Auto Scaling group khỏi ARC zonal shift. Bạn phải đã bật zonal shift thì mới đặt được `false`.
- **ImpairedZoneHealthCheckBehavior** – Nếu đặt là `replace-unhealthy`, instance unhealthy sẽ được thay ở Availability Zone có zonal shift đang hoạt động. Nếu đặt là `ignore-unhealthy`, instance unhealthy sẽ không được thay ở Availability Zone có zonal shift đang hoạt động. Để biết thêm, xem [How zonal shift works for Auto Scaling groups](07-09-00-ec2-auto-scaling-zonal-shift.md#2-zonal-shift-hoạt-động-thế-nào-với-auto-scaling-group).

Ví dụ sau bật zonal shift cho Auto Scaling group được chỉ định.

```bash
aws autoscaling update-auto-scaling-group --auto-scaling-group-name my-asg \
  --availability-zone-impairment-policy '{
      "ZonalShiftEnabled": true,
      "ImpairedZoneHealthCheckBehavior": IgnoreUnhealthy
    }'
```

**💡 Giải thích thêm**

| | Group mới | Group hiện có |
|---|---|---|
| Console | Trang **Integrate with other services** khi tạo group | Tab **Integrations** → **Edit** |
| CLI | `create-auto-scaling-group --availability-zone-impairment-policy ...` | `update-auto-scaling-group --availability-zone-impairment-policy ...` |

Hai trường của `--availability-zone-impairment-policy`:

| Trường | Giá trị | Kết quả |
|---|---|---|
| `ZonalShiftEnabled` | `true` | Đăng ký group với ARC zonal shift |
| | `false` | Hủy đăng ký (chỉ khi đã bật trước đó) |
| `ImpairedZoneHealthCheckBehavior` | replace-unhealthy | Vẫn thay instance unhealthy ở AZ đang zonal shift |
| | ignore-unhealthy | Không thay instance unhealthy ở AZ đang zonal shift |

Lưu ý về chính trang gốc: phần mô tả viết giá trị là `replace-unhealthy` / `ignore-unhealthy`, còn lệnh ví dụ viết `IgnoreUnhealthy` (không có ngoặc kép). Bản dịch giữ nguyên cả hai như trang gốc.

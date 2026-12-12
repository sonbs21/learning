# Use Capacity Reservations in your Auto Scaling group

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Use Capacity Reservations in your Auto Scaling group**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/use-ec2-capacity-reservations.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *Capacity Reservation*, *Capacity Block*, *Capacity Reservation Resource Group*, *distribution segment*, *market type* giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [11-00-ec2-auto-scaling-integrations.md](11-00-ec2-auto-scaling-integrations.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Capacity Reservation là gì?](#1-capacity-reservation-là-gì)
2. [Các loại Capacity Reservation được hỗ trợ](#2-các-loại-capacity-reservation-được-hỗ-trợ)
3. [Cách dùng Capacity Reservation với Auto Scaling group](#3-cách-dùng-capacity-reservation-với-auto-scaling-group)
4. [Điều kiện tiên quyết](#4-điều-kiện-tiên-quyết)
5. [Các trang con](#5-các-trang-con)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Với Amazon EC2 Auto Scaling và Amazon EC2 Capacity Reservations, bạn có thể launch instance từ Auto Scaling group vào compute capacity đã được đặt trước (reserved). Trang này mô tả các loại Capacity Reservation mà Auto Scaling hỗ trợ và giúp bạn chọn cách tiếp cận phù hợp với workload.

---

## 1. Capacity Reservation là gì?

**📘 Theo docs AWS**

Một Capacity Reservation đặt trước compute capacity của Amazon EC2 trong một Availability Zone cụ thể, để capacity đó sẵn có khi Auto Scaling group cần launch instance. Amazon EC2 cung cấp một số loại Capacity Reservation phù hợp với các kiểu workload khác nhau. Để biết thêm thông tin, xem [Capacity Reservations](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/ec2-capacity-reservations.html) trong *Amazon EC2 User Guide*.

---

## 2. Các loại Capacity Reservation được hỗ trợ

**📘 Theo docs AWS**

Auto Scaling hỗ trợ các loại Amazon EC2 Capacity Reservation sau.
- **On-Demand Capacity Reservations** – Đặt trước compute capacity trong một Availability Zone cụ thể mà không cần cam kết kỳ hạn. Để biết thêm thông tin, xem [Capacity Reservations](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/ec2-capacity-reservations.html) trong *Amazon EC2 User Guide*.
- **Capacity Blocks** – Đặt trước compute capacity dựa trên GPU cho một khung thời gian cố định, thường dùng cho huấn luyện, fine-tuning và inference machine learning. Khi Capacity Block hết hạn, Amazon EC2 terminate các instance đang chạy trong đó. Để biết thêm thông tin, xem [Capacity Blocks for ML](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/ec2-capacity-blocks.html) trong *Amazon EC2 User Guide*.
- **Interruptible Capacity Reservations** – Capacity đặt trước chưa dùng từ On-Demand Capacity Reservation của bạn, hoặc các interruptible reservation được chia sẻ với bạn qua AWS Resource Access Manager, đổi lại bạn chấp nhận thông báo thu hồi (reclamation notice) trước 2 phút. Để biết thêm thông tin, xem [Interruptible Capacity Reservations](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/interruptible-capacity-reservations.html) trong *Amazon EC2 User Guide*.

**💡 Giải thích thêm**

| Loại | Đặc điểm | Khi kết thúc / bị thu hồi |
|---|---|---|
| On-Demand Capacity Reservations | Một AZ cụ thể, không cam kết kỳ hạn | — |
| Capacity Blocks | GPU, khung thời gian cố định, cho ML | Hết hạn → EC2 terminate instance |
| Interruptible Capacity Reservations | Capacity chưa dùng của ODCR, hoặc được chia sẻ qua RAM | Có thể bị thu hồi, báo trước 2 phút |

---

## 3. Cách dùng Capacity Reservation với Auto Scaling group

**📘 Theo docs AWS**

Auto Scaling hỗ trợ các cách sau để dùng Capacity Reservation. Hãy chọn dựa trên workload và loại reservation bạn dùng.

| Nếu bạn muốn... | Dùng | Tìm hiểu thêm |
| --- | --- | --- |
| Dùng On-Demand Capacity Reservation từ Auto Scaling group | Một Capacity Reservation preference và target trên Auto Scaling group | [Target Capacity Reservations from your Auto Scaling group](11-02-01-target-capacity-reservations.md) |
| Kết hợp On-Demand Capacity Reservation, Capacity Blocks for ML, interruptible Capacity Reservation và capacity On-Demand trong một group với thứ tự ưu tiên | Một Capacity Reservation Resource Group chứa nhiều Capacity Reservation hoặc Capacity Blocks for ML, được target từ Auto Scaling group | [Use Distribution Segments to target multiple Capacity Reservation types](11-02-03-use-distribution-segments.md) |
| Dùng bất kỳ tổ hợp nào của Capacity Blocks for ML hoặc interruptible Capacity Reservation thông qua launch template | Một market type trên launch template, và một Capacity Reservation target trên Auto Scaling group | [Target Capacity Blocks or interruptible Capacity Reservations from a launch template](11-02-02-capacity-reservation-create-asg-procedure.md#2-target-capacity-block-hoặc-interruptible-capacity-reservation-từ-launch-template) |

Nếu bạn muốn launch instance vào các loại Capacity Reservation khác nhau trên nhiều instance, chúng tôi khuyến nghị tạo một Capacity Reservation Resource Group chứa các loại Capacity Reservation khác nhau. Sau đó bạn có thể target Capacity Reservation Resource Group từ Auto Scaling group bằng Distribution Segments, cho phép cấu hình thứ tự theo ưu tiên với tùy chọn fallback sang capacity On-Demand, tất cả mà không cần sửa launch template.

Nếu Auto Scaling group của bạn chỉ dùng một instance type duy nhất và bạn không muốn chuyển sang mixed instances policy, cách target dựa trên launch template vẫn tiếp tục được hỗ trợ cho Capacity Blocks và interruptible Capacity Reservation.

**💡 Giải thích thêm**

```
Chỉ dùng On-Demand Capacity Reservation?
  → preference + target trên group (11-02-01)
Trộn nhiều loại (ODCR + Capacity Block + interruptible + On-Demand), có ưu tiên?
  → Capacity Reservation Resource Group + Distribution Segments  (khuyến nghị, không sửa LT)
Group chỉ 1 instance type, không muốn mixed instances policy, cần Capacity Block / interruptible?
  → market type trên launch template + target trên group (11-02-02 mục 2)
```

---

## 4. Điều kiện tiên quyết

**📘 Theo docs AWS**

Trước khi dùng Capacity Reservation trong Auto Scaling group, bạn phải tạo các reservation mà bạn muốn dùng. Tùy loại reservation, xem một trong các mục sau trong *Amazon EC2 User Guide*:
- [Create a Capacity Reservation](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/capacity-reservations-create.html) – cho On-Demand Capacity Reservation
- [Find and purchase Capacity Blocks](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/capacity-blocks-purchase.html) – cho Capacity Blocks for ML
- [Interruptible Capacity Reservations for capacity owners](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/interruptible-capacity-reservations.html#capacity-owner-considerations) – cho interruptible Capacity Reservation

Nếu bạn định dùng nhiều Capacity Reservation với một Auto Scaling group, bạn cũng có thể tạo một Capacity Reservation Resource Group. Để biết thêm thông tin, xem [Capacity Reservation Resource Groups](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/create-cr-group.html) trong *Amazon EC2 User Guide*.

---

## 5. Các trang con

- [11-02-01 — Target Capacity Reservations from your Auto Scaling group](11-02-01-target-capacity-reservations.md)
- [11-02-02 — Configure your Auto Scaling group to launch instances with Capacity Reservations](11-02-02-capacity-reservation-create-asg-procedure.md)
- [11-02-03 — Use Distribution Segments to target multiple Capacity Reservation types](11-02-03-use-distribution-segments.md)

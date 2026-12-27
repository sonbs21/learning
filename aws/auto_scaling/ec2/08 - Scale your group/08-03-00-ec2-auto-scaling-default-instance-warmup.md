# Set the default instance warmup for an Auto Scaling group

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Set the default instance warmup for an Auto Scaling group**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/ec2-auto-scaling-default-instance-warmup.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Thuật ngữ *default instance warmup*, *health check grace period*, *default cooldown*, tên tham số (`EstimatedInstanceWarmup`) giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [08-00-scale-your-group.md](08-00-scale-your-group.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Cân nhắc về hiệu năng scaling](#1-cân-nhắc-về-hiệu-năng-scaling)
2. [Chọn thời gian default instance warmup](#2-chọn-thời-gian-default-instance-warmup)
3. [Các trang con](#3-các-trang-con)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

CloudWatch thu thập và tổng hợp dữ liệu sử dụng, như CPU và network I/O, trên các instance Auto Scaling. Bạn dùng các metric này để tạo scaling policy điều chỉnh số instance trong Auto Scaling group khi giá trị của metric được chọn tăng và giảm.

Bạn có thể chỉ định khoảng thời gian, sau khi instance tới trạng thái `InService`, mà instance chờ trước khi đóng góp dữ liệu sử dụng vào các metric tổng hợp. Khoảng thời gian chỉ định này gọi là *default instance warmup*. Việc này giữ cho dynamic scaling không bị ảnh hưởng bởi metric của từng instance chưa xử lý traffic ứng dụng và có thể đang dùng tài nguyên tính toán cao tạm thời.

Để tối ưu hiệu năng của target tracking và step scaling policy, AWS **rất khuyến nghị** bạn bật và cấu hình default instance warmup. Nó **không** được bật hay cấu hình mặc định.

Khi bật default instance warmup, hãy nhớ rằng nếu Auto Scaling group được đặt dùng instance maintenance policy, hoặc bạn dùng instance refresh để thay instance, bạn có thể ngăn instance được tính vào minimum healthy percentage trước khi chúng khởi tạo xong.

**💡 Giải thích thêm**

```
instance tới InService
   └─ chờ hết default instance warmup
         └─ mới bắt đầu đóng góp dữ liệu vào metric tổng hợp (dùng cho dynamic scaling)
```

- Mục đích: instance mới (chưa nhận traffic, có thể đang dùng tài nguyên cao tạm thời) không làm lệch metric.
- Mặc định **tắt**; AWS rất khuyến nghị bật cho target tracking và step scaling.
- Với instance maintenance policy / instance refresh: instance chưa khởi tạo xong không bị tính vào minimum healthy percentage.

---

## 1. Cân nhắc về hiệu năng scaling

**📘 Theo docs AWS**

Với hầu hết ứng dụng, có một thời gian default instance warmup áp dụng cho mọi tính năng sẽ hữu ích hơn là mỗi tính năng một thời gian warmup khác nhau. Ví dụ, nếu bạn không đặt default instance warmup, tính năng instance refresh dùng health check grace period làm thời gian warmup mặc định. Nếu bạn có target tracking và step scaling policy, chúng dùng giá trị đặt cho default cooldown làm thời gian warmup mặc định. Nếu bạn có predictive scaling policy, chúng không có thời gian warmup mặc định.

Trong khi instance đang warm up, dynamic scaling policy chỉ scale out nếu giá trị metric từ các instance **không** đang warm up lớn hơn ngưỡng alarm high của policy (hoặc target utilization của target tracking scaling policy). Nếu nhu cầu giảm, dynamic scaling trở nên thận trọng hơn để bảo vệ tính khả dụng của ứng dụng. Việc này chặn các scale in activity của dynamic scaling cho tới khi instance mới warm up xong.

Khi scale out, Amazon EC2 Auto Scaling coi các instance đang warm up là một phần capacity của group khi quyết định thêm bao nhiêu instance vào group. Do đó, nhiều lần vượt ngưỡng alarm đòi thêm lượng capacity tương tự nhau chỉ dẫn tới một scaling activity. Mục đích là scale out liên tục nhưng không quá mức.

Nếu default instance warmup không được bật, thời gian một instance chờ trước khi gửi metric tới CloudWatch và được tính vào capacity hiện tại sẽ khác nhau giữa các instance. Vì vậy, có khả năng scaling policy hoạt động khó đoán so với workload thực tế đang diễn ra.

Ví dụ, xét một ứng dụng có workload lặp lại kiểu bật–tắt. Một predictive scaling policy được dùng để ra quyết định định kỳ về việc có tăng số instance hay không. Vì predictive scaling policy không có thời gian warmup mặc định, instance bắt đầu đóng góp vào metric tổng hợp ngay lập tức. Nếu các instance này dùng tài nguyên cao hơn lúc khởi động, việc thêm instance có thể làm metric tổng hợp tăng vọt. Tùy vào thời gian để mức sử dụng ổn định, điều này có thể ảnh hưởng tới các dynamic scaling policy dùng các metric này. Nếu ngưỡng alarm high của một dynamic scaling policy bị vượt, group lại tăng kích thước. Trong khi các instance mới đang warm up, scale in activity sẽ bị chặn.

**💡 Giải thích thêm**

Khi **không** đặt default instance warmup, mỗi tính năng dùng một giá trị khác nhau:

| Tính năng | Thời gian warmup dùng thay |
|---|---|
| Instance refresh | Health check grace period |
| Target tracking, step scaling | Default cooldown |
| Predictive scaling | Không có warmup |

Trong lúc instance đang warm up:

| Hướng | Hành vi |
|---|---|
| Scale out | Chỉ khi metric của instance **không** warm up vượt ngưỡng; instance đang warm up được tính vào capacity → nhiều alarm tương tự gộp thành một activity |
| Scale in | Bị chặn cho tới khi instance mới warm up xong |

Ví dụ của trang (predictive, không warmup):

```
predictive thêm instance → instance đóng góp metric ngay → metric tăng vọt lúc khởi động
  → dynamic policy vượt alarm high → group lại tăng thêm
  → trong lúc instance mới warm up, scale in bị chặn
```

---

## 2. Chọn thời gian default instance warmup

**📘 Theo docs AWS**

Điểm mấu chốt khi đặt default instance warmup là xác định instance cần bao lâu để khởi tạo xong và để mức tiêu thụ tài nguyên ổn định sau khi tới trạng thái `InService`. Khi chọn thời gian instance warmup, hãy cố giữ cân bằng tối ưu giữa việc thu thập dữ liệu sử dụng cho traffic thật, và giảm thiểu việc thu thập dữ liệu gắn với các đợt tăng đột biến tạm thời lúc khởi động.

Giả sử bạn có một Auto Scaling group gắn với một Elastic Load Balancing load balancer. Khi instance mới launch xong, chúng được register vào load balancer trước khi vào trạng thái `InService`. Sau khi instance vào trạng thái `InService`, mức tiêu thụ tài nguyên vẫn có thể tăng đột biến tạm thời và cần thời gian để ổn định. Ví dụ, mức tiêu thụ tài nguyên của một application server phải tải và cache các asset lớn mất nhiều thời gian ổn định hơn một web server nhẹ không có asset lớn nào phải tải. Instance warmup cung cấp độ trễ cần thiết để mức tiêu thụ tài nguyên ổn định.

> **Quan trọng**
> Nếu bạn không chắc cần bao nhiêu thời gian warmup, bạn có thể bắt đầu với 300 giây. Sau đó giảm hoặc tăng dần cho tới khi đạt hiệu năng scaling tốt nhất cho ứng dụng. Bạn có thể phải làm vài lần mới đúng. Ngoài ra, nếu bạn có scaling policy có thời gian warmup riêng (`EstimatedInstanceWarmup`), bạn có thể dùng giá trị này để bắt đầu. Để biết thêm, xem [Find scaling policies with a previously set instance warmup time](08-03-03-find-policies-with-a-previously-set-instance-warmup.md).

Hãy cân nhắc dùng lifecycle hook cho các use case có tác vụ cấu hình hoặc script cần chạy lúc khởi động. Lifecycle hook có thể trì hoãn việc đưa instance mới vào phục vụ cho tới khi chúng khởi tạo xong. Chúng đặc biệt hữu ích nếu bạn có bootstrapping script mất một lúc mới xong. Nếu bạn thêm lifecycle hook, bạn có thể giảm giá trị default instance warmup. Để biết thêm về cách dùng lifecycle hook, xem [Amazon EC2 Auto Scaling lifecycle hooks](../07%20-%20Auto%20Scaling%20groups/07-07-00-lifecycle-hooks.md).

**💡 Giải thích thêm**

| Câu hỏi | Gợi ý của trang |
|---|---|
| Đặt bao nhiêu? | Đủ để instance khởi tạo xong và mức dùng tài nguyên ổn định **sau** `InService` |
| Chưa biết? | Bắt đầu 300 giây, tăng/giảm dần; hoặc lấy `EstimatedInstanceWarmup` của policy hiện có làm điểm khởi đầu |
| Có script khởi động lâu? | Dùng lifecycle hook → có thể giảm default instance warmup |

Ví dụ so sánh của trang: application server phải tải và cache asset lớn cần warmup lâu hơn web server nhẹ.

---

## 3. Các trang con

- [08-03-01 — Enable the default instance warmup for a group](08-03-01-enable-default-instance-warmup.md)
- [08-03-02 — Verify the default instance warmup time for a group](08-03-02-verify-default-instance-warmup.md)
- [08-03-03 — Find scaling policies with a previously set instance warmup time](08-03-03-find-policies-with-a-previously-set-instance-warmup.md)
- [08-03-04 — Clear the previously set instance warmup for a scaling policy](08-03-04-clearing-the-previously-set-instance-warmup.md)

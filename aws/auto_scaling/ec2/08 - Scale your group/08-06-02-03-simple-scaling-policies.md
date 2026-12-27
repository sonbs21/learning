# Simple scaling policies

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Simple scaling policies**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/simple-scaling-policies.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Lệnh CLI, tham số và adjustment type giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [08-06-02-00-as-scaling-simple-step.md](08-06-02-00-as-scaling-simple-step.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Tạo simple scaling policy cho scale out](#1-tạo-simple-scaling-policy-cho-scale-out)
2. [Tạo simple scaling policy cho scale in](#2-tạo-simple-scaling-policy-cho-scale-in)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Các ví dụ sau cho thấy cách bạn có thể dùng lệnh CLI để tạo simple scaling policy. Chúng được giữ lại trong tài liệu này để tham khảo cho khách hàng nào muốn dùng, nhưng AWS khuyến nghị bạn dùng target tracking hoặc step scaling policy thay thế.

Tương tự step scaling policy, simple scaling policy yêu cầu bạn tạo CloudWatch alarm cho scaling policy. Trong policy bạn tạo, bạn cũng phải định nghĩa thêm hay gỡ instance, và bao nhiêu, hoặc đặt group thành một kích thước chính xác.

Một trong những khác biệt chính giữa step scaling policy và simple scaling policy là các step adjustment bạn có với step scaling policy. Với step scaling, bạn có thể thay đổi kích thước group nhiều hơn hoặc ít hơn dựa trên các step adjustment bạn chỉ định.

Một simple scaling policy cũng phải chờ một scaling activity đang diễn ra hoặc việc thay thế do health check hoàn tất, và một [cooldown period](08-06-03-ec2-auto-scaling-scaling-cooldowns.md) kết thúc, trước khi phản ứng với các alarm tiếp theo. Ngược lại, với step scaling, policy tiếp tục phản ứng với các alarm tiếp theo, ngay cả khi một scaling activity hoặc việc thay thế do health check đang diễn ra. Nghĩa là Amazon EC2 Auto Scaling đánh giá mọi lần vượt ngưỡng alarm khi nó nhận được alarm message. Vì vậy, AWS khuyến nghị bạn dùng step scaling policy thay thế, ngay cả khi bạn chỉ có một scaling adjustment duy nhất.

Ban đầu Amazon EC2 Auto Scaling chỉ hỗ trợ simple scaling policy. Nếu bạn tạo scaling policy trước khi target tracking và step scaling policy được giới thiệu, policy của bạn được xem là simple scaling policy.

**💡 Giải thích thêm**

| | Simple scaling | Step scaling |
|---|---|---|
| Adjustment | Một | Nhiều step |
| Khi đang có scaling activity / health check replacement | Chờ xong **và** chờ hết cooldown mới phản ứng alarm tiếp | Vẫn phản ứng với alarm tiếp theo |
| Khuyến nghị | Chỉ để tham khảo | Dùng thay simple, kể cả khi chỉ một adjustment |

Policy tạo trước khi có target tracking và step scaling → được xem là simple scaling.

---

## 1. Tạo simple scaling policy cho scale out

**📘 Theo docs AWS**

Dùng lệnh [put-scaling-policy](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/put-scaling-policy.html) sau để tạo simple scaling policy tên `my-simple-scale-out-policy`, với adjustment type `PercentChangeInCapacity`, tăng capacity của group 30% khi CloudWatch alarm liên quan vượt giá trị ngưỡng cao của metric.

```bash
aws autoscaling put-scaling-policy --policy-name my-simple-scale-out-policy \
  --auto-scaling-group-name my-asg --scaling-adjustment 30 \
  --adjustment-type PercentChangeInCapacity
```

Ghi lại Amazon Resource Name (ARN) của policy. Bạn cần nó để tạo CloudWatch alarm cho policy.

---

## 2. Tạo simple scaling policy cho scale in

**📘 Theo docs AWS**

Dùng lệnh [put-scaling-policy](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/put-scaling-policy.html) sau để tạo simple scaling policy tên `my-simple-scale-in-policy`, với adjustment type `ChangeInCapacity`, giảm capacity của group một instance khi CloudWatch alarm liên quan vượt giá trị ngưỡng thấp của metric.

```bash
aws autoscaling put-scaling-policy --policy-name my-simple-scale-in-policy \
  --auto-scaling-group-name my-asg --scaling-adjustment -1 \
  --adjustment-type ChangeInCapacity --cooldown 180
```

Ghi lại Amazon Resource Name (ARN) của policy. Bạn cần nó để tạo CloudWatch alarm cho policy.

**💡 Giải thích thêm**

| Policy | `--scaling-adjustment` | `--adjustment-type` | `--cooldown` |
|---|---|---|---|
| Scale out | `30` | `PercentChangeInCapacity` (+30%) | không chỉ định |
| Scale in | `-1` | `ChangeInCapacity` (−1 instance) | `180` |

Khác lệnh step scaling: không có `--policy-type StepScaling` và `--step-adjustments`, chỉ một `--scaling-adjustment`.

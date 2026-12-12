# Step and simple scaling policies for Amazon EC2 Auto Scaling

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Step and simple scaling policies for Amazon EC2 Auto Scaling**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/as-scaling-simple-step.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *Step adjustment*, *lower/upper bound*, *breach threshold*, *flapping*, tên adjustment type (`ChangeInCapacity`…) và tham số (`MinAdjustmentMagnitude`) giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [08-06-00-as-scale-based-on-demand.md](08-06-00-as-scale-based-on-demand.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Step scaling policy hoạt động thế nào](#1-step-scaling-policy-hoạt-động-thế-nào)
2. [Step adjustment cho step scaling](#2-step-adjustment-cho-step-scaling)
3. [Các loại scaling adjustment](#3-các-loại-scaling-adjustment)
4. [Instance warmup](#4-instance-warmup)
5. [Lưu ý](#5-lưu-ý)
6. [Các trang con](#6-các-trang-con)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Step scaling policy và simple scaling policy scale capacity của Auto Scaling group theo các mức tăng định trước, dựa trên CloudWatch alarm. Bạn có thể định nghĩa các scaling policy riêng để xử lý scale out (tăng capacity) và scale in (giảm capacity) khi ngưỡng alarm bị vượt.

Capacity của Auto Scaling group được đo bằng số instance, hoặc bằng capacity unit nếu bạn dùng [instance weight](../07%20-%20Auto%20Scaling%20groups/07-01-03-05-00-instance-weighting.md). Ngoài ra, desired capacity và current capacity là khác nhau.

- Desired capacity – Số instance (hoặc capacity unit) bạn muốn có trong group. Desired capacity có thể được điều chỉnh thủ công hoặc tự động bằng scaling policy.
- Current capacity – Số instance (hoặc capacity unit) trong group đã qua warmup period và cooldown period, đang chạy và sẵn sàng sử dụng.

Với step scaling và simple scaling, **bạn** tạo và quản lý các CloudWatch alarm kích hoạt quá trình scaling. Khi một alarm bị vượt ngưỡng, Amazon EC2 Auto Scaling khởi động scaling policy gắn với alarm đó.

AWS **rất khuyến nghị** bạn dùng target tracking scaling policy để scale theo các metric như average CPU utilization hoặc average request count per target. Các metric giảm khi capacity tăng và tăng khi capacity giảm có thể được dùng để scale out hoặc scale in số instance theo tỉ lệ bằng target tracking. Điều này giúp Amazon EC2 Auto Scaling bám sát đường cong nhu cầu của ứng dụng. Để biết thêm, xem [Target tracking scaling policies](08-06-01-00-as-scaling-target-tracking.md).

**💡 Giải thích thêm**

| | Desired capacity | Current capacity |
|---|---|---|
| Nghĩa | Số bạn **muốn** có | Số **đang chạy và sẵn sàng** (đã qua warmup, cooldown) |
| Thay đổi bởi | Thủ công hoặc scaling policy | Hệ quả của việc launch/terminate |

Khác target tracking: với step/simple scaling, **bạn tự tạo alarm**.

---

## 1. Step scaling policy hoạt động thế nào

**📘 Theo docs AWS**

Để dùng step scaling, trước tiên bạn tạo một CloudWatch alarm theo dõi một metric của Auto Scaling group. Định nghĩa metric, giá trị ngưỡng, và số evaluation period quyết định việc alarm bị vượt ngưỡng. Sau đó, tạo một step scaling policy định nghĩa cách scale group khi ngưỡng alarm bị vượt. Bạn có thể dùng phần trăm current capacity của Auto Scaling group hoặc capacity unit làm scaling adjustment type. Để biết thêm, xem [Các loại scaling adjustment](#3-các-loại-scaling-adjustment).

Thêm các step adjustment vào policy. Bạn có thể định nghĩa các step adjustment khác nhau dựa trên mức độ vượt ngưỡng của alarm. Ví dụ:

- Scale out thêm 10 instance nếu alarm metric đạt 60%
- Scale out thêm 30 instance nếu alarm metric đạt 75%
- Scale out thêm 40 instance nếu alarm metric đạt 85%

Khi ngưỡng alarm bị vượt trong số evaluation period chỉ định, Amazon EC2 Auto Scaling sẽ áp dụng các step adjustment định nghĩa trong policy. Việc điều chỉnh có thể tiếp tục với các lần vượt ngưỡng tiếp theo cho tới khi trạng thái alarm trở về `OK`.

Mỗi instance có một warmup period để ngăn scaling activity phản ứng quá nhạy với các thay đổi xảy ra trong thời gian ngắn. Bạn có thể tùy chọn cấu hình warmup period cho scaling policy. Tuy nhiên, AWS khuyến nghị dùng default instance warmup để dễ cập nhật mọi scaling policy khi thời gian warmup thay đổi. Để biết thêm, xem [Set the default instance warmup for an Auto Scaling group](08-03-00-ec2-auto-scaling-default-instance-warmup.md).

Simple scaling policy tương tự step scaling policy, ngoại trừ việc chúng dựa trên một scaling adjustment duy nhất, với một cooldown period giữa mỗi scaling activity. Để biết thêm, xem [Simple scaling policies](08-06-02-03-simple-scaling-policies.md).

**💡 Giải thích thêm**

```
1. Tạo CloudWatch alarm: metric + ngưỡng + số evaluation period
2. Tạo step scaling policy: adjustment type + các step adjustment theo mức vượt ngưỡng
3. Alarm vượt ngưỡng đủ số period → áp step adjustment; lặp lại tới khi alarm về OK
```

| | Step scaling | Simple scaling |
|---|---|---|
| Số adjustment | Nhiều step theo mức vượt ngưỡng | Một |
| Giữa các activity | Instance warmup | Cooldown period |

---

## 2. Step adjustment cho step scaling

**📘 Theo docs AWS**

Khi tạo step scaling policy, bạn chỉ định một hoặc nhiều step adjustment tự động scale số instance một cách động dựa trên mức độ vượt ngưỡng của alarm. Mỗi step adjustment chỉ định:

- Một lower bound cho giá trị metric
- Một upper bound cho giá trị metric
- Lượng cần scale, dựa trên scaling adjustment type

CloudWatch tổng hợp các metric data point dựa trên statistic của metric gắn với CloudWatch alarm. Khi alarm bị vượt ngưỡng, scaling policy phù hợp được kích hoạt. Amazon EC2 Auto Scaling áp kiểu tổng hợp lên các metric data point gần nhất từ CloudWatch (chứ không phải dữ liệu metric thô). Nó so sánh giá trị metric tổng hợp này với upper bound và lower bound do các step adjustment định nghĩa để xác định step adjustment nào cần thực hiện.

Bạn chỉ định upper bound và lower bound **tương đối so với breach threshold**. Ví dụ, giả sử bạn tạo một CloudWatch alarm và một scale-out policy cho khi metric trên 50%. Sau đó bạn tạo alarm thứ hai và một scale-in policy cho khi metric dưới 50%. Bạn tạo một tập step adjustment với adjustment type `PercentChangeInCapacity` (hoặc **Percent of group** trên console) cho mỗi policy:

**Ví dụ: Step adjustment cho scale-out policy**

| **Lower bound** | **Upper bound** | **Adjustment** |
|---|---|---|
| 0 | 10 | 0 |
| 10 | 20 | 10 |
| 20 | null | 30 |

**Ví dụ: Step adjustment cho scale-in policy**

| **Lower bound** | **Upper bound** | **Adjustment** |
|---|---|---|
| -10 | 0 | 0 |
| -20 | -10 | -10 |
| null | -20 | -30 |

Điều này tạo ra cấu hình scaling sau.

```
Metric value

-infinity          30%    40%          60%     70%             infinity
-----------------------------------------------------------------------
          -30%      | -10% | Unchanged  | +10%  |       +30%        
-----------------------------------------------------------------------
```

Giờ giả sử bạn dùng cấu hình scaling này trên một Auto Scaling group có cả current capacity và desired capacity là 10. Các điểm sau tóm tắt hành vi của cấu hình scaling liên quan tới desired và current capacity của group:

- Desired và current capacity được giữ nguyên khi giá trị metric tổng hợp lớn hơn 40 và nhỏ hơn 60.
- Nếu giá trị metric đạt 60, desired capacity của group tăng 1 instance, lên 11 instance, dựa trên step adjustment thứ hai của scale-out policy (thêm 10% của 10 instance). Sau khi instance mới chạy và hết thời gian warmup chỉ định, current capacity của group tăng lên 11 instance. Nếu giá trị metric tăng lên 70 ngay cả sau khi tăng capacity này, desired capacity của group tăng thêm 3 instance, lên 14 instance. Việc này dựa trên step adjustment thứ ba của scale-out policy (thêm 30% của 11 instance, 3,3 instance, làm tròn xuống 3 instance).
- Nếu giá trị metric xuống 40, desired capacity của group giảm 1 instance, còn 13 instance, dựa trên step adjustment thứ hai của scale-in policy (gỡ 10% của 14 instance, 1,4 instance, làm tròn xuống 1 instance). Nếu giá trị metric giảm xuống 30 ngay cả sau khi giảm capacity này, desired capacity của group giảm thêm 3 instance, còn 10 instance. Việc này dựa trên step adjustment thứ ba của scale-in policy (gỡ 30% của 13 instance, 3,9 instance, làm tròn xuống 3 instance).

Khi chỉ định step adjustment cho scaling policy, hãy lưu ý:

- Nếu dùng AWS Management Console, bạn chỉ định upper bound và lower bound dưới dạng **giá trị tuyệt đối**. Nếu dùng AWS CLI hoặc SDK, bạn chỉ định upper bound và lower bound **tương đối so với breach threshold**.
- Các khoảng của step adjustment không được chồng lên nhau hoặc có khoảng trống.
- Chỉ một step adjustment được có lower bound null (âm vô cùng). Nếu một step adjustment có lower bound âm, thì phải có một step adjustment với lower bound null.
- Chỉ một step adjustment được có upper bound null (dương vô cùng). Nếu một step adjustment có upper bound dương, thì phải có một step adjustment với upper bound null.
- Upper bound và lower bound không được cùng null trong một step adjustment.
- Nếu giá trị metric trên breach threshold, lower bound được bao gồm và upper bound không được bao gồm. Nếu giá trị metric dưới breach threshold, lower bound không được bao gồm và upper bound được bao gồm.

**💡 Giải thích thêm**

Ví dụ của trang, ngưỡng 50%, đổi bound tương đối sang giá trị tuyệt đối:

| Policy | Bound tương đối | Giá trị metric tuyệt đối | Adjustment |
|---|---|---|---|
| Scale out | [0, 10) | [50, 60) | 0 (không đổi) |
| Scale out | [10, 20) | [60, 70) | +10% |
| Scale out | [20, ∞) | ≥ 70 | +30% |
| Scale in | (−10, 0] | (40, 50] | 0 |
| Scale in | (−20, −10] | (30, 40] | −10% |
| Scale in | (−∞, −20] | ≤ 30 | −30% |

Diễn biến của ví dụ (bắt đầu 10 instance):

```
metric 60 → +10% × 10 = 1   → desired 11
metric 70 → +30% × 11 = 3,3 → 3 → desired 14
metric 40 → −10% × 14 = 1,4 → 1 → desired 13
metric 30 → −30% × 13 = 3,9 → 3 → desired 10
```

Quy tắc bound: không chồng, không hở; tối đa một bound null mỗi phía; không step nào null cả hai; console dùng giá trị tuyệt đối, CLI/SDK dùng giá trị tương đối.

---

## 3. Các loại scaling adjustment

**📘 Theo docs AWS**

Bạn có thể định nghĩa một scaling policy thực hiện hành động scaling tối ưu, dựa trên scaling adjustment type bạn chọn. Bạn có thể chỉ định adjustment type dưới dạng phần trăm current capacity của Auto Scaling group, hoặc theo capacity unit. Thông thường một capacity unit nghĩa là một instance, trừ khi bạn dùng tính năng instance weight.

Amazon EC2 Auto Scaling hỗ trợ các adjustment type sau cho step scaling và simple scaling:

- `ChangeInCapacity` — Tăng hoặc giảm current capacity của group theo giá trị chỉ định. Giá trị dương tăng capacity và giá trị adjustment âm giảm capacity. Ví dụ: Nếu current capacity của group là 3 và adjustment là 5, khi policy này được thực hiện, AWS thêm 5 capacity unit vào capacity, tổng cộng 8 capacity unit.
- `ExactCapacity` — Đổi current capacity của group thành giá trị chỉ định. Chỉ định một giá trị không âm với adjustment type này. Ví dụ: Nếu current capacity của group là 3 và adjustment là 5, khi policy này được thực hiện, AWS đổi capacity thành 5 capacity unit.
- `PercentChangeInCapacity` — Tăng hoặc giảm current capacity của group theo phần trăm chỉ định. Giá trị dương tăng capacity và giá trị âm giảm capacity. Ví dụ: Nếu current capacity là 10 và adjustment là 10%, khi policy này được thực hiện, AWS thêm 1 capacity unit vào capacity, tổng cộng 11 capacity unit.

> **Lưu ý**
> Nếu giá trị kết quả không phải số nguyên, nó được làm tròn như sau:
> - Giá trị lớn hơn 1 được làm tròn xuống. Ví dụ, `12.7` được làm tròn thành `12`.
> - Giá trị giữa 0 và 1 được làm tròn thành 1. Ví dụ, `.67` được làm tròn thành `1`.
> - Giá trị giữa 0 và -1 được làm tròn thành -1. Ví dụ, `-.58` được làm tròn thành `-1`.
> - Giá trị nhỏ hơn -1 được làm tròn lên. Ví dụ, `-6.67` được làm tròn thành `-6`.

Với `PercentChangeInCapacity`, bạn cũng có thể chỉ định số instance tối thiểu cần scale bằng tham số `MinAdjustmentMagnitude`. Ví dụ, giả sử bạn tạo một policy thêm 25% và chỉ định mức tăng tối thiểu 2 instance. Nếu bạn có một Auto Scaling group với 4 instance và scaling policy được thực thi, 25% của 4 là 1 instance. Tuy nhiên, vì bạn đã chỉ định mức tăng tối thiểu 2, 2 instance được thêm.

Khi bạn dùng [instance weight](../07%20-%20Auto%20Scaling%20groups/07-01-03-05-00-instance-weighting.md), tác dụng của việc đặt tham số `MinAdjustmentMagnitude` thành giá trị khác 0 thay đổi. Giá trị khi đó tính bằng capacity unit. Để đặt số instance tối thiểu cần scale, hãy đặt tham số này thành giá trị ít nhất bằng instance weight lớn nhất của bạn.

Nếu bạn dùng instance weight, hãy nhớ rằng current capacity của Auto Scaling group có thể vượt desired capacity khi cần. Nếu số tuyệt đối cần giảm, hoặc lượng mà phần trăm yêu cầu giảm, nhỏ hơn chênh lệch giữa current và desired capacity, không có hành động scaling nào được thực hiện. Bạn phải tính đến các hành vi này khi xem kết quả của một scaling policy lúc threshold alarm bị vượt. Ví dụ, giả sử desired capacity là 30 và current capacity là 32. Khi alarm bị vượt ngưỡng, nếu scaling policy giảm desired capacity 1, thì không có hành động scaling nào được thực hiện.

**💡 Giải thích thêm**

Ví dụ của trang, cùng current capacity 3 và adjustment 5 (riêng `PercentChangeInCapacity` dùng 10 và 10%):

| Adjustment type | Ý nghĩa | Kết quả trong ví dụ |
|---|---|---|
| `ChangeInCapacity` | Cộng/trừ một lượng | 3 + 5 = 8 |
| `ExactCapacity` | Đặt bằng đúng giá trị (không âm) | 5 |
| `PercentChangeInCapacity` | Cộng/trừ theo % | 10 + 10% = 11 |

Làm tròn kết quả phần trăm: luôn **về phía 0**, trừ khoảng (−1, 1) thì đẩy ra ±1 → `12.7`→12, `.67`→1, `-.58`→−1, `-6.67`→−6.

`MinAdjustmentMagnitude`: 25% của 4 = 1, nhưng tối thiểu 2 → thêm 2. Có instance weight thì giá trị tính bằng capacity unit, nên đặt ≥ weight lớn nhất.

---

## 4. Instance warmup

**📘 Theo docs AWS**

Với step scaling, bạn có thể tùy chọn chỉ định số giây một instance mới launch cần để warm up. Cho tới khi hết thời gian warmup chỉ định, instance không được tính vào các EC2 instance metric tổng hợp của Auto Scaling group.

Trong khi instance đang trong warmup period, scaling policy chỉ scale out nếu giá trị metric từ các instance không đang warm up lớn hơn alarm high threshold của policy.

Nếu group scale out lại, các instance vẫn đang warm up được tính là một phần desired capacity cho scale-out activity kế tiếp. Do đó, nhiều lần vượt ngưỡng alarm rơi vào khoảng của cùng một step adjustment chỉ dẫn tới một scaling activity. Mục đích là scale out liên tục (nhưng không quá mức).

Ví dụ, giả sử bạn tạo một policy với hai step. Step đầu thêm 10% khi metric đạt 60, và step thứ hai thêm 30% khi metric đạt 70%. Auto Scaling group của bạn có desired và current capacity là 10. Desired và current capacity không đổi khi giá trị metric tổng hợp nhỏ hơn 60. Giả sử metric đạt 60, nên 1 instance được thêm (10% của 10 instance). Sau đó, metric đạt 62 trong khi instance mới vẫn đang warm up. Scaling policy tính desired capacity mới dựa trên current capacity, vẫn là 10. Tuy nhiên, desired capacity của group đã tăng lên 11 instance, nên scaling policy không tăng desired capacity thêm. Nếu metric đạt 70 trong khi instance mới vẫn đang warm up, lẽ ra cần thêm 3 instance (30% của 10 instance). Tuy nhiên, desired capacity của group đã là 11, nên AWS chỉ thêm 2 instance, cho desired capacity mới là 13 instance.

Trong khi scale-out activity đang diễn ra, mọi scale-in activity do scaling policy khởi động bị chặn cho tới khi instance warm up xong. Khi instance warm up xong, nếu một sự kiện scale-in xảy ra, mọi instance đang trong quá trình terminate sẽ được tính vào current capacity của group khi tính desired capacity mới. Do đó, AWS không gỡ khỏi Auto Scaling group nhiều instance hơn mức cần thiết. Ví dụ, trong khi một instance đang terminate, nếu một alarm bị vượt ngưỡng trong khoảng của cùng step adjustment đã giảm desired capacity 1, thì không có hành động scaling nào được thực hiện.

**Giá trị mặc định**

Nếu không đặt giá trị, scaling policy sẽ dùng giá trị mặc định, là giá trị [default instance warmup](08-03-00-ec2-auto-scaling-default-instance-warmup.md) định nghĩa cho group. Nếu default instance warmup là null, nó fallback về giá trị [default cooldown](08-06-03-ec2-auto-scaling-scaling-cooldowns.md#3-đổi-default-cooldown-period).

**💡 Giải thích thêm**

Ví dụ của trang (bắt đầu 10, instance mới đang warmup):

```
metric 60 → +10% × 10 = 1                → desired 11
metric 62 → tính lại từ current 10 → 11  → desired đã 11 → không thêm
metric 70 → +30% × 10 = 3 → mục tiêu 13  → desired đã 11 → chỉ thêm 2 → desired 13
```

Tức là: tính theo current capacity (chưa gồm instance đang warmup) nhưng trừ đi phần desired đã tăng, nên không thêm trùng.

---

## 5. Lưu ý

**📘 Theo docs AWS**

Các lưu ý sau áp dụng khi làm việc với step scaling policy và simple scaling policy:

- Hãy cân nhắc xem bạn có thể dự đoán các step adjustment của ứng dụng đủ chính xác để dùng step scaling hay không. Nếu scaling metric tăng hoặc giảm tỉ lệ với capacity của scalable target, AWS khuyến nghị dùng target tracking scaling policy thay thế. Bạn vẫn có lựa chọn dùng step scaling như một policy bổ sung cho cấu hình nâng cao hơn. Ví dụ, bạn có thể cấu hình phản ứng mạnh hơn khi mức sử dụng đạt một mức nhất định.
- Hãy đảm bảo chọn khoảng cách đủ giữa ngưỡng scale-out và scale-in để tránh flapping. Flapping là vòng lặp vô hạn của scale in và scale out. Tức là, nếu một hành động scaling được thực hiện, giá trị metric sẽ thay đổi và khởi động một hành động scaling khác theo hướng ngược lại.

**💡 Giải thích thêm**

- Metric tỉ lệ với capacity → dùng target tracking; step scaling dùng thêm cho phản ứng mạnh ở mức cao.
- Ngưỡng scale out và scale in quá sát nhau → flapping (scale out làm metric giảm qua ngưỡng scale in → scale in → metric tăng lại → ...).

---

## 6. Các trang con

- [08-06-02-01 — Create a step scaling policy for scale out](08-06-02-01-step-scaling-create-scale-out-policy.md)
- [08-06-02-02 — Create a step scaling policy for scale in](08-06-02-02-step-scaling-create-scale-in-policy.md)
- [08-06-02-03 — Simple scaling policies](08-06-02-03-simple-scaling-policies.md)

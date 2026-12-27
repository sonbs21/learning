# Target tracking scaling policies for Amazon EC2 Auto Scaling

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Target tracking scaling policies for Amazon EC2 Auto Scaling**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/as-scaling-target-tracking.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên metric (`ASGAverageCPUUtilization`…), tham số (`ResourceLabel`), trạng thái alarm và hàm metric math giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [08-06-00-as-scale-based-on-demand.md](08-06-00-as-scale-based-on-demand.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Nhiều target tracking scaling policy](#1-nhiều-target-tracking-scaling-policy)
2. [Chọn metric](#2-chọn-metric)
3. [Định nghĩa target value](#3-định-nghĩa-target-value)
4. [Định nghĩa thời gian instance warmup](#4-định-nghĩa-thời-gian-instance-warmup)
5. [Lưu ý](#5-lưu-ý)
6. [Các trang con](#6-các-trang-con)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Một target tracking scaling policy tự động scale capacity của Auto Scaling group dựa trên một giá trị metric mục tiêu. Nó tự động thích nghi với mẫu sử dụng riêng của từng ứng dụng. Điều này cho phép ứng dụng duy trì hiệu năng tối ưu và mức sử dụng EC2 instance cao để tiết kiệm chi phí hơn, mà không cần can thiệp thủ công.

Với target tracking, bạn chọn một metric và một target value đại diện cho mức sử dụng hoặc throughput trung bình lý tưởng của ứng dụng. Amazon EC2 Auto Scaling tạo và quản lý các CloudWatch alarm kích hoạt sự kiện scaling khi metric lệch khỏi target. Ví dụ, việc này tương tự cách thermostat duy trì nhiệt độ mục tiêu.

Ví dụ, giả sử hiện bạn có một ứng dụng chạy trên hai instance, và bạn muốn CPU utilization của Auto Scaling group ở quanh 50% khi tải ứng dụng thay đổi. Điều này cho bạn capacity dư để xử lý các đợt traffic tăng đột biến mà không phải duy trì quá nhiều tài nguyên nhàn rỗi.

Bạn có thể đáp ứng nhu cầu này bằng cách tạo một target tracking scaling policy nhắm average CPU utilization 50%. Khi đó, Auto Scaling group sẽ scale out, tức tăng capacity, khi CPU vượt 50% để xử lý tải tăng. Nó sẽ scale in, tức giảm capacity, khi CPU xuống dưới 50% để tối ưu chi phí trong các khoảng thời gian sử dụng thấp.

**💡 Giải thích thêm**

```
target: average CPU = 50%
  CPU > 50% → scale out (thêm capacity)
  CPU < 50% → scale in  (bớt capacity)
Alarm do Amazon EC2 Auto Scaling tự tạo và quản lý
```

---

## 1. Nhiều target tracking scaling policy

**📘 Theo docs AWS**

Để giúp tối ưu hiệu năng scaling, bạn có thể dùng nhiều target tracking scaling policy cùng nhau, với điều kiện mỗi policy dùng một metric khác nhau. Ví dụ, utilization và throughput có thể ảnh hưởng lẫn nhau. Bất cứ khi nào một trong các metric này thay đổi, thường nghĩa là các metric khác cũng bị ảnh hưởng. Vì vậy việc dùng nhiều metric cung cấp thêm thông tin về tải mà Auto Scaling group đang chịu. Điều này có thể giúp Amazon EC2 Auto Scaling ra quyết định sáng suốt hơn khi xác định cần thêm bao nhiêu capacity vào group.

Ý định của Amazon EC2 Auto Scaling là luôn ưu tiên tính khả dụng. Nó sẽ scale out Auto Scaling group nếu **bất kỳ** target tracking policy nào sẵn sàng scale out. Nó chỉ scale in nếu **tất cả** target tracking policy (có bật phần scale in) đều sẵn sàng scale in.

**💡 Giải thích thêm**

| Hướng | Điều kiện khi có nhiều target tracking policy |
|---|---|
| Scale out | **Một** policy bất kỳ sẵn sàng |
| Scale in | **Mọi** policy (đang bật scale in) đều sẵn sàng |

Mỗi policy phải dùng một metric khác nhau.

---

## 2. Chọn metric

**📘 Theo docs AWS**

Bạn có thể tạo target tracking scaling policy với predefined metric hoặc custom metric. Predefined metric giúp bạn dễ dàng dùng các metric phổ biến nhất cho scaling. Custom metric cho phép bạn scale theo các CloudWatch metric có sẵn khác, kể cả [high-resolution metric](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/cloudwatch_concepts.html#Resolution_definition) được publish ở khoảng thời gian mịn hơn, cỡ vài giây. Bạn có thể publish high-resolution metric của riêng mình hoặc metric do các dịch vụ AWS khác publish.

Để biết thêm về việc tạo target tracking policy dùng high resolution metric, xem [Create a target tracking policy using high-resolution metrics for faster response](08-06-01-02-policy-creating-high-resolution-metrics.md).

Target tracking hỗ trợ các predefined metric sau:

- `ASGAverageCPUUtilization` — CPU utilization trung bình của Auto Scaling group.
- `ASGAverageCPUUtilizationHighResolution` — CPU utilization trung bình của Auto Scaling group dùng high-resolution metric.
- `ASGAverageNetworkIn` — Số byte trung bình nhận được trên mọi network interface của Auto Scaling group.
- `ASGAverageNetworkOut` — Số byte trung bình gửi ra trên mọi network interface của Auto Scaling group.
- `ALBRequestCountPerTarget` — Số request trung bình của Application Load Balancer trên mỗi target của Auto Scaling group.

> **Quan trọng**
> Để đảm bảo target tracking có dữ liệu metric để dùng cho loại metric `ASGAverageCPUUtilizationHighResolution`, hãy cấu hình launch template và các instance hiện có của Auto Scaling group để publish high-resolution CPU utilization metric.

> **Quan trọng**
> Thông tin hữu ích khác về metric CPU utilization, network I/O và Application Load Balancer request count per target có thể tìm thấy lần lượt ở chủ đề [List the available CloudWatch metrics for your instances](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/viewing_metrics_with_cloudwatch.html) trong *Amazon EC2 User Guide* và chủ đề [CloudWatch metrics for your Application Load Balancer](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/load-balancer-cloudwatch-metrics.html) trong *User Guide for Application Load Balancers*.

Bạn có thể chọn các CloudWatch metric có sẵn khác hoặc metric của riêng bạn trong CloudWatch bằng cách chỉ định một custom metric. Để xem ví dụ chỉ định customized metric specification cho target tracking scaling policy bằng AWS CLI, xem [Example scaling policies for the AWS CLI](08-06-08-examples-scaling-policies.md).

Hãy lưu ý những điều sau khi chọn metric:

- AWS khuyến nghị chỉ dùng metric có sẵn ở khoảng thời gian một phút hoặc ngắn hơn để giúp scale nhanh hơn khi mức sử dụng thay đổi. Metric được publish ở khoảng thời gian ngắn hơn cho phép target tracking policy phát hiện và phản ứng nhanh hơn với thay đổi mức sử dụng của Auto Scaling group.
- Nếu bạn chọn predefined metric do Amazon EC2 publish, như CPU utilization, AWS khuyến nghị bật detailed monitoring. Mặc định, mọi Amazon EC2 metric được publish theo khoảng 5 phút, nhưng có thể cấu hình xuống khoảng 1 phút bằng cách bật detailed monitoring. Để biết cách bật detailed monitoring, xem [Configure monitoring for Auto Scaling instances](../10%20-%20Monitor/10-03-03-enable-as-instance-metrics.md).
- Không phải mọi custom metric đều dùng được cho target tracking. Metric phải là một utilization metric hợp lệ và mô tả mức độ bận của một instance. Giá trị metric phải tăng hoặc giảm tỉ lệ với số instance trong Auto Scaling group, để dữ liệu metric có thể dùng để scale out hoặc scale in số instance theo tỉ lệ. Ví dụ, CPU utilization của một Auto Scaling group dùng được (tức Amazon EC2 metric `CPUUtilization` với metric dimension `AutoScalingGroupName`), nếu tải trên Auto Scaling group được phân bố giữa các instance.
- Các metric sau **không** dùng được cho target tracking:
  - Số request mà load balancer đứng trước Auto Scaling group nhận được (tức Elastic Load Balancing metric `RequestCount`). Số request load balancer nhận được không thay đổi theo mức sử dụng của Auto Scaling group.
  - Độ trễ request của load balancer (tức Elastic Load Balancing metric `Latency`). Độ trễ request có thể tăng khi mức sử dụng tăng, nhưng không nhất thiết thay đổi theo tỉ lệ.
  - CloudWatch metric của Amazon SQS queue `ApproximateNumberOfMessagesVisible`. Số message trong queue có thể không thay đổi tỉ lệ với kích thước Auto Scaling group xử lý message từ queue. Tuy nhiên, một custom metric đo số message trong queue trên mỗi EC2 instance trong Auto Scaling group có thể dùng được. Để biết thêm, xem [Scaling policy based on Amazon SQS](08-06-04-00-as-using-sqs-queue.md).
- Để dùng metric `ALBRequestCountPerTarget`, bạn phải chỉ định tham số `ResourceLabel` để xác định load balancer target group gắn với metric. Để xem ví dụ chỉ định tham số `ResourceLabel` cho target tracking scaling policy bằng AWS CLI, xem [Example scaling policies for the AWS CLI](08-06-08-examples-scaling-policies.md).
- Khi một metric phát giá trị 0 thật tới CloudWatch (ví dụ `ALBRequestCountPerTarget`), Auto Scaling group có thể scale in về 0 khi ứng dụng không có traffic trong một khoảng thời gian kéo dài. Để Auto Scaling group scale in về 0 khi không có request nào được định tuyến tới, minimum capacity của group phải đặt là 0.
- Thay vì publish metric mới để dùng trong scaling policy, bạn có thể dùng metric math để kết hợp các metric hiện có. Để biết thêm, xem [Create a target tracking scaling policy using metric math](08-06-01-03-ec2-auto-scaling-target-tracking-metric-math.md).

**💡 Giải thích thêm**

Năm predefined metric:

| Metric | Đo gì |
|---|---|
| `ASGAverageCPUUtilization` | CPU trung bình của group |
| `ASGAverageCPUUtilizationHighResolution` | CPU trung bình, high-resolution (instance phải publish metric này) |
| `ASGAverageNetworkIn` / `ASGAverageNetworkOut` | Byte vào / ra trung bình |
| `ALBRequestCountPerTarget` | Request ALB trung bình mỗi target (cần `ResourceLabel`) |

Metric dùng được và không dùng được, theo đúng ví dụ của trang:

| Dùng được | Không dùng được | Lý do không dùng được |
|---|---|---|
| `CPUUtilization` + dimension `AutoScalingGroupName` (tải chia đều) | `RequestCount` của load balancer | Không đổi theo mức sử dụng của group |
| Số message SQS **trên mỗi instance** (custom metric) | `Latency` của load balancer | Có tăng nhưng không tỉ lệ |
| | `ApproximateNumberOfMessagesVisible` | Không tỉ lệ với kích thước group |

Các khuyến nghị khác: metric ≤ 1 phút; metric EC2 thì bật detailed monitoring (mặc định 5 phút → 1 phút); muốn scale về 0 thì min capacity = 0.

---

## 3. Định nghĩa target value

**📘 Theo docs AWS**

Khi tạo target tracking scaling policy, bạn phải chỉ định một target value. Target value đại diện cho mức sử dụng hoặc throughput trung bình tối ưu của Auto Scaling group. Để dùng tài nguyên tiết kiệm, hãy đặt target value cao nhất có thể, với một khoảng đệm hợp lý cho các đợt traffic tăng bất ngờ. Khi ứng dụng được scale out tối ưu cho luồng traffic bình thường, giá trị metric thực tế nên bằng hoặc ngay dưới target value.

Khi scaling policy dựa trên throughput, như request count per target của Application Load Balancer, network I/O, hoặc các count metric khác, target value đại diện cho throughput trung bình tối ưu từ **một** instance, trong khoảng một phút.

**💡 Giải thích thêm**

- Target value: càng cao càng tiết kiệm, nhưng chừa khoảng đệm cho traffic tăng bất ngờ.
- Với metric throughput/count: target là throughput tối ưu của **một instance trong một phút**.

---

## 4. Định nghĩa thời gian instance warmup

**📘 Theo docs AWS**

Bạn có thể tùy chọn chỉ định số giây một instance mới launch cần để warm up. Cho tới khi hết thời gian warmup chỉ định, instance không được tính vào các EC2 instance metric tổng hợp của Auto Scaling group.

Trong khi instance đang trong thời gian warmup, scaling policy chỉ scale out nếu giá trị metric từ các instance không đang warm up lớn hơn target utilization của policy.

Nếu group scale out lại, các instance vẫn đang warm up được tính là một phần desired capacity cho scale out activity kế tiếp. Mục đích là scale out liên tục (nhưng không quá mức).

Trong khi scale out activity đang diễn ra, mọi scale in activity do scaling policy khởi động bị chặn cho tới khi instance warm up xong. Khi instance warm up xong, nếu một sự kiện scale in xảy ra, mọi instance đang trong quá trình terminate sẽ được tính vào current capacity của group khi tính desired capacity mới. Do đó, AWS không gỡ khỏi Auto Scaling group nhiều instance hơn mức cần thiết.

**Giá trị mặc định**

Nếu không đặt giá trị, scaling policy sẽ dùng giá trị mặc định, là giá trị [default instance warmup](08-03-00-ec2-auto-scaling-default-instance-warmup.md) định nghĩa cho group. Nếu default instance warmup là null, nó fallback về giá trị [default cooldown](08-06-03-ec2-auto-scaling-scaling-cooldowns.md#3-đổi-default-cooldown-period). AWS khuyến nghị dùng default instance warmup để dễ cập nhật mọi scaling policy khi thời gian warmup thay đổi.

**💡 Giải thích thêm**

Thứ tự lấy giá trị warmup của policy:

```
warmup đặt riêng trên policy
  → không có: default instance warmup của group
       → null: default cooldown
```

| Trong lúc warmup | Hành vi |
|---|---|
| Metric của instance đang warmup | Không tính vào metric tổng hợp |
| Scale out | Chỉ khi metric của instance **không** warmup > target; instance đang warmup tính vào desired capacity |
| Scale in | Bị chặn tới khi warmup xong; instance đang terminate được tính vào current capacity |

---

## 5. Lưu ý

**📘 Theo docs AWS**

Các lưu ý sau áp dụng khi làm việc với target tracking scaling policy:

- Không tạo, sửa hoặc xóa các CloudWatch alarm dùng với target tracking scaling policy. Amazon EC2 Auto Scaling tạo và quản lý các CloudWatch alarm gắn với target tracking scaling policy và có thể sửa, thay hoặc xóa chúng khi cần để tùy chỉnh trải nghiệm scaling cho ứng dụng và mẫu sử dụng thay đổi của chúng.
- Target tracking scaling policy ưu tiên tính khả dụng trong các giai đoạn traffic dao động bằng cách scale in từ từ hơn khi traffic giảm. Nếu bạn muốn kiểm soát nhiều hơn, step scaling policy có thể là lựa chọn tốt hơn. Bạn có thể tạm tắt phần scale in của target tracking policy. Việc này giúp duy trì số instance tối thiểu để deploy thành công.
- Nếu metric thiếu data point, trạng thái CloudWatch alarm chuyển thành `INSUFFICIENT_DATA`. Khi điều này xảy ra, Amazon EC2 Auto Scaling không thể scale group cho tới khi có data point mới.
- Nếu metric được báo cáo thưa theo thiết kế, metric math có thể hữu ích. Ví dụ, để dùng giá trị gần nhất, dùng hàm `FILL(m1,REPEAT)` trong đó `m1` là metric.
- Bạn có thể thấy khoảng chênh giữa target value và data point thực tế của metric. Đó là vì AWS hành động thận trọng bằng cách làm tròn lên hoặc xuống khi xác định cần thêm hoặc gỡ bao nhiêu instance. Việc này ngăn thêm không đủ instance hoặc gỡ quá nhiều instance. Tuy nhiên, với Auto Scaling group nhỏ có ít instance, mức sử dụng của group có thể trông cách xa target value.

  Ví dụ, giả sử bạn đặt target value 50% cho CPU utilization và Auto Scaling group sau đó vượt target. AWS có thể xác định rằng thêm 1,5 instance sẽ giảm CPU utilization xuống gần 50%. Vì không thể thêm 1,5 instance, AWS làm tròn lên và thêm hai instance. Việc này có thể giảm CPU utilization xuống dưới 50%, nhưng đảm bảo ứng dụng có đủ tài nguyên. Tương tự, nếu AWS xác định gỡ 0,5 instance làm CPU utilization tăng trên 50%, AWS sẽ chọn không scale in cho tới khi metric giảm đủ để AWS cho rằng scale in sẽ không gây dao động.

  Với Auto Scaling group lớn có nhiều instance, mức sử dụng được trải trên số instance lớn hơn, khi đó việc thêm hoặc gỡ instance gây khoảng chênh nhỏ hơn giữa target value và data point thực tế của metric.
- Target tracking scaling policy giả định rằng nó nên scale out Auto Scaling group khi metric chỉ định **cao hơn** target value. Bạn không thể dùng target tracking scaling policy để scale out Auto Scaling group khi metric chỉ định thấp hơn target value.

**💡 Giải thích thêm**

| Lưu ý | Ý chính |
|---|---|
| CloudWatch alarm | Do Auto Scaling quản lý — **không** tự sửa/xóa |
| Scale in | Từ từ hơn khi traffic giảm; có thể tạm tắt phần scale in |
| Thiếu data point | Alarm `INSUFFICIENT_DATA` → không scale được |
| Metric thưa | Metric math, ví dụ `FILL(m1,REPEAT)` |
| Làm tròn | Cần +1,5 → thêm 2; gỡ 0,5 làm vượt target → không scale in. Group nhỏ thấy chênh nhiều hơn |
| Chiều scale | Chỉ scale out khi metric **trên** target |

---

## 6. Các trang con

- [08-06-01-01 — Create a target tracking scaling policy](08-06-01-01-policy_creating.md)
- [08-06-01-02 — Create a target tracking policy using high-resolution metrics for faster response](08-06-01-02-policy-creating-high-resolution-metrics.md)
- [08-06-01-03 — Create a target tracking scaling policy using metric math](08-06-01-03-ec2-auto-scaling-target-tracking-metric-math.md)

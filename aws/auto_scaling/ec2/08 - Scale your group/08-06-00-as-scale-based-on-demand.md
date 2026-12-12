# Dynamic scaling for Amazon EC2 Auto Scaling

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Dynamic scaling for Amazon EC2 Auto Scaling**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/as-scale-based-on-demand.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên loại policy (*target tracking*, *step*, *simple scaling*), *step adjustment*, *alarm breach*, tên metric giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [08-00-scale-your-group.md](08-00-scale-your-group.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Dynamic scaling policy hoạt động thế nào](#1-dynamic-scaling-policy-hoạt-động-thế-nào)
2. [Nhiều dynamic scaling policy](#2-nhiều-dynamic-scaling-policy)
3. [Các trang con](#3-các-trang-con)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Dynamic scaling scale capacity của Auto Scaling group khi traffic thay đổi.

Amazon EC2 Auto Scaling hỗ trợ các loại dynamic scaling policy sau:

- **Target tracking scaling** — Tăng và giảm capacity hiện tại của group dựa trên một Amazon CloudWatch metric và một target value. Nó hoạt động tương tự cách bộ điều nhiệt (thermostat) giữ nhiệt độ trong nhà — bạn chọn một nhiệt độ và bộ điều nhiệt lo phần còn lại.
- **Step scaling** — Tăng và giảm capacity hiện tại của group dựa trên một tập các mức điều chỉnh scaling, gọi là *step adjustment*, thay đổi tùy theo mức độ vượt ngưỡng alarm.
- **Simple scaling** — Tăng và giảm capacity hiện tại của group dựa trên một mức điều chỉnh scaling duy nhất, với một cooldown period giữa mỗi scaling activity.

AWS **rất khuyến nghị** bạn dùng target tracking scaling policy và chọn một metric thay đổi **tỉ lệ nghịch** với thay đổi capacity của Auto Scaling group. Như vậy nếu bạn tăng gấp đôi kích thước Auto Scaling group, metric giảm 50%. Điều này cho phép dữ liệu metric kích hoạt chính xác các sự kiện scaling theo tỉ lệ. Ví dụ các metric như vậy là average CPU utilization hoặc average request count per target.

Với target tracking, Auto Scaling group scale tỉ lệ thuận trực tiếp với tải thực tế của ứng dụng. Nghĩa là ngoài việc đáp ứng nhu cầu capacity tức thời khi tải thay đổi, target tracking policy còn có thể thích nghi với các thay đổi tải diễn ra theo thời gian, ví dụ do biến động theo mùa.

Target tracking policy cũng loại bỏ việc phải tự định nghĩa CloudWatch alarm và scaling adjustment. Amazon EC2 Auto Scaling tự động xử lý việc này dựa trên target bạn đặt.

**💡 Giải thích thêm**

| Loại policy | Điều chỉnh dựa trên | Ghi chú của trang |
|---|---|---|
| Target tracking | Metric + target value (như thermostat) | **Khuyến nghị**; tự tạo alarm và adjustment |
| Step scaling | Nhiều step adjustment theo mức vượt ngưỡng alarm | |
| Simple scaling | Một adjustment duy nhất + cooldown giữa các activity | |

Metric tốt cho target tracking: **tỉ lệ nghịch** với capacity. Ví dụ của trang: gấp đôi số instance → metric giảm 50% (average CPU utilization, average request count per target).

---

## 1. Dynamic scaling policy hoạt động thế nào

**📘 Theo docs AWS**

Một dynamic scaling policy ra lệnh cho Amazon EC2 Auto Scaling theo dõi một CloudWatch metric cụ thể, và định nghĩa hành động cần làm khi CloudWatch alarm liên quan ở trạng thái ALARM. Các metric dùng để kích hoạt trạng thái alarm là tổng hợp metric từ mọi instance trong Auto Scaling group. (Ví dụ, giả sử bạn có một Auto Scaling group với hai instance, một instance ở 60% CPU và instance kia ở 40% CPU. Trung bình, chúng ở 50% CPU.) Khi policy có hiệu lực, Amazon EC2 Auto Scaling điều chỉnh desired capacity của group lên hoặc xuống khi ngưỡng của alarm bị vượt.

Khi một dynamic scaling policy được kích hoạt, nếu phép tính capacity cho ra một số nằm ngoài khoảng minimum và maximum size của group, Amazon EC2 Auto Scaling đảm bảo capacity mới không bao giờ vượt ra ngoài giới hạn minimum và maximum size. Capacity được đo theo một trong hai cách: dùng cùng đơn vị bạn đã chọn khi đặt desired capacity theo số instance, hoặc dùng capacity unit (nếu áp dụng [instance weight](../07%20-%20Auto%20Scaling%20groups/07-01-03-05-00-instance-weighting.md)).

- Ví dụ 1: Một Auto Scaling group có maximum capacity 3, current capacity 2, và một dynamic scaling policy thêm 3 instance. Khi kích hoạt policy này, Amazon EC2 Auto Scaling chỉ thêm 1 instance vào group để group không vượt quá maximum size.
- Ví dụ 2: Một Auto Scaling group có minimum capacity 2, current capacity 3, và một dynamic scaling policy gỡ 2 instance. Khi kích hoạt policy này, Amazon EC2 Auto Scaling chỉ gỡ 1 instance khỏi group để group không nhỏ hơn minimum size.

Khi desired capacity chạm giới hạn maximum size, việc scale out dừng lại. Nếu nhu cầu giảm và capacity giảm, Amazon EC2 Auto Scaling có thể scale out lại.

Ngoại lệ là khi bạn dùng instance weight. Trong trường hợp này, Amazon EC2 Auto Scaling có thể scale out vượt giới hạn maximum size, nhưng chỉ tối đa bằng instance weight lớn nhất của bạn. Mục đích của nó là tiến gần nhất có thể tới desired capacity mới nhưng vẫn tuân theo các allocation strategy chỉ định cho group. Allocation strategy quyết định instance type nào được launch. Weight quyết định mỗi instance đóng góp bao nhiêu capacity unit vào desired capacity của group dựa trên instance type của nó.

- Ví dụ 3: Một Auto Scaling group có maximum capacity 12, current capacity 10, và một dynamic scaling policy thêm 5 capacity unit. Các instance type được gán một trong ba weight: 1, 4 hoặc 6. Khi kích hoạt policy, Amazon EC2 Auto Scaling chọn launch một instance type có weight 6 dựa trên allocation strategy. Kết quả của sự kiện scale out này là một group có desired capacity 12 và current capacity 16.

**💡 Giải thích thêm**

```
metric của mọi instance → tổng hợp (ví dụ 60% + 40% → trung bình 50%)
   → vượt ngưỡng alarm → policy điều chỉnh desired capacity (luôn kẹp trong [min, max])
```

Ba ví dụ của trang:

| Ví dụ | Min / Max | Hiện tại | Policy muốn | Thực tế | Lý do |
|---|---|---|---|---|---|
| 1 | max 3 | 2 | +3 instance | +1 | Không vượt max |
| 2 | min 2 | 3 | −2 instance | −1 | Không dưới min |
| 3 (có weight 1/4/6) | max 12 | 10 | +5 unit | launch 1 instance weight 6 → current 16, desired 12 | Có weight: được vượt max, tối đa bằng weight lớn nhất |

---

## 2. Nhiều dynamic scaling policy

**📘 Theo docs AWS**

Trong hầu hết trường hợp, một target tracking scaling policy là đủ để cấu hình Auto Scaling group tự động scale out và scale in. Target tracking scaling policy cho phép bạn chọn một kết quả mong muốn và để Auto Scaling group thêm, gỡ instance khi cần để đạt kết quả đó.

Với cấu hình scaling nâng cao, Auto Scaling group có thể có nhiều hơn một scaling policy. Ví dụ, bạn có thể định nghĩa một hoặc nhiều target tracking scaling policy, một hoặc nhiều step scaling policy, hoặc cả hai. Điều này cho sự linh hoạt lớn hơn để bao quát nhiều kịch bản.

Để minh họa cách nhiều dynamic scaling policy hoạt động cùng nhau, hãy xét một ứng dụng dùng Auto Scaling group và một Amazon SQS queue để gửi request tới một EC2 instance. Để giúp ứng dụng hoạt động ở mức tối ưu, có hai policy kiểm soát khi nào Auto Scaling group nên scale out. Một là target tracking policy dùng custom metric để thêm và gỡ capacity dựa trên số SQS message trong queue. Policy kia là step scaling policy dùng Amazon CloudWatch metric `CPUUtilization` để thêm capacity khi instance vượt 90% utilization trong một khoảng thời gian chỉ định.

Khi nhiều policy cùng có hiệu lực một lúc, có khả năng mỗi policy cùng lúc ra lệnh cho Auto Scaling group scale out (hoặc scale in). Ví dụ, có thể metric `CPUUtilization` tăng vọt và vượt ngưỡng CloudWatch alarm cùng lúc với custom metric SQS tăng vọt và vượt ngưỡng của custom metric alarm.

Khi các tình huống này xảy ra, Amazon EC2 Auto Scaling chọn policy cho capacity **lớn nhất** cho cả scale out lẫn scale in. Ví dụ, giả sử policy cho `CPUUtilization` launch một instance, trong khi policy cho SQS queue launch hai instance. Nếu tiêu chí scale out của cả hai policy cùng được đáp ứng một lúc, Amazon EC2 Auto Scaling ưu tiên policy SQS queue. Kết quả là Auto Scaling group launch hai instance.

Cách ưu tiên policy cho capacity lớn nhất áp dụng ngay cả khi các policy dùng tiêu chí scale in khác nhau. Ví dụ, nếu một policy terminate ba instance, một policy khác giảm số instance 25%, và group có tám instance lúc scale in, Amazon EC2 Auto Scaling ưu tiên policy cho group số instance lớn nhất. Kết quả là Auto Scaling group terminate hai instance (25% của 8 = 2). Mục đích là ngăn Amazon EC2 Auto Scaling gỡ quá nhiều instance.

Tuy nhiên, AWS khuyến nghị thận trọng khi dùng target tracking scaling policy cùng step scaling policy, vì xung đột giữa các policy này có thể gây hành vi không mong muốn. Ví dụ, nếu step scaling policy khởi động một scale in activity trước khi target tracking policy sẵn sàng scale in, scale in activity đó sẽ không bị chặn. Sau khi scale in activity hoàn tất, target tracking policy có thể ra lệnh cho group scale out lại.

**💡 Giải thích thêm**

Quy tắc khi nhiều policy cùng kích hoạt: chọn policy để lại **capacity lớn nhất** cho group.

| Hướng | Ví dụ của trang | Policy được chọn | Kết quả |
|---|---|---|---|
| Scale out | CPU: +1; SQS: +2 | SQS | +2 instance |
| Scale in (group 8 instance) | Policy A: −3; Policy B: −25% (= −2) | B (còn 6 > 5) | −2 instance |

Cảnh báo của trang khi trộn target tracking + step scaling:

```
step scaling scale in (target tracking chưa sẵn sàng scale in) → không bị chặn
   → scale in xong → target tracking lại ra lệnh scale out
```

---

## 3. Các trang con

- [08-06-01 — Target tracking scaling policies](08-06-01-00-as-scaling-target-tracking.md)
- [08-06-02 — Step and simple scaling policies](08-06-02-00-as-scaling-simple-step.md)
- [08-06-03 — Scaling cooldowns](08-06-03-ec2-auto-scaling-scaling-cooldowns.md)
- [08-06-04 — Scaling policy based on Amazon SQS](08-06-04-00-as-using-sqs-queue.md)
- [08-06-05 — Verify a scaling activity](08-06-05-as-verify-scaling-activity.md)
- [08-06-06 — Disable a scaling policy](08-06-06-as-enable-disable-scaling-policy.md)
- [08-06-07 — Delete a scaling policy](08-06-07-deleting-scaling-policy.md)
- [08-06-08 — Example scaling policies for the AWS CLI](08-06-08-examples-scaling-policies.md)

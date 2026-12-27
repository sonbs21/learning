# Scaling cooldowns for Amazon EC2 Auto Scaling

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Scaling cooldowns for Amazon EC2 Auto Scaling**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/ec2-auto-scaling-scaling-cooldowns.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *Cooldown period*, *default cooldown*, *connection draining*, *deregistration delay*, lệnh CLI và tên trường trên console giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [08-06-00-as-scale-based-on-demand.md](08-06-00-as-scale-based-on-demand.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Lưu ý](#1-lưu-ý)
2. [Lifecycle hook có thể gây thêm độ trễ](#2-lifecycle-hook-có-thể-gây-thêm-độ-trễ)
3. [Đổi default cooldown period](#3-đổi-default-cooldown-period)
4. [Đặt cooldown period cho từng simple scaling policy](#4-đặt-cooldown-period-cho-từng-simple-scaling-policy)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

> **Quan trọng**
> Theo best practice, AWS khuyến nghị bạn **không** dùng simple scaling policy và scaling cooldown. Target tracking scaling policy hoặc step scaling policy tốt hơn cho hiệu năng scaling. Với một scaling policy thay đổi kích thước Auto Scaling group theo tỉ lệ khi giá trị scaling metric giảm hoặc tăng, AWS khuyến nghị [target tracking](08-06-01-00-as-scaling-target-tracking.md) hơn cả simple scaling lẫn step scaling.

Khi tạo simple scaling policy cho Auto Scaling group, AWS khuyến nghị bạn cấu hình scaling cooldown cùng lúc.

Sau khi Auto Scaling group launch hoặc terminate instance, nó chờ một cooldown period kết thúc trước khi bất kỳ scaling activity nào khác do simple scaling policy khởi động có thể bắt đầu. Mục đích của cooldown period là để Auto Scaling group ổn định và ngăn nó launch hoặc terminate thêm instance trước khi tác động của scaling activity trước đó hiện ra.

Ví dụ, giả sử một simple scaling policy cho CPU utilization đề xuất launch hai instance. Amazon EC2 Auto Scaling launch hai instance rồi tạm dừng các scaling activity cho tới khi cooldown period kết thúc. Sau khi cooldown period kết thúc, mọi scaling activity do simple scaling policy khởi động có thể tiếp tục. Nếu CPU utilization lại vượt ngưỡng cao của alarm, Auto Scaling group scale out lần nữa, và cooldown period lại có hiệu lực. Tuy nhiên, nếu hai instance đã đủ để kéo giá trị metric xuống lại, group giữ nguyên kích thước hiện tại.

**💡 Giải thích thêm**

```
simple policy: launch 2 instance → cooldown (tạm dừng simple scaling)
  → hết cooldown → CPU vẫn vượt ngưỡng? → scale out lại → cooldown lại
                 → CPU đã giảm?        → giữ nguyên kích thước
```

Cooldown chỉ chặn **simple scaling policy**; AWS khuyên không dùng cả hai.

---

## 1. Lưu ý

**📘 Theo docs AWS**

Các lưu ý sau áp dụng khi làm việc với simple scaling policy và scaling cooldown:

- Target tracking và step scaling policy có thể khởi động scale-out activity ngay lập tức mà không chờ cooldown period kết thúc. Thay vào đó, bất cứ khi nào Auto Scaling group launch instance, từng instance có một warmup period. Để biết thêm, xem [Set the default instance warmup for an Auto Scaling group](08-03-00-ec2-auto-scaling-default-instance-warmup.md).
- Trong khi một scale-out activity đang diễn ra, mọi scale-in activity của target tracking và step scaling bị chặn cho tới khi instance warm up xong. Scale-in activity cũng có thể bị trễ khi Auto Scaling group đang trong cooldown period.
- Khi một scheduled action bắt đầu vào thời điểm đã lên lịch, nó cũng có thể khởi động scaling activity ngay lập tức mà không chờ cooldown period kết thúc.
- Nếu một instance trở nên unhealthy, Amazon EC2 Auto Scaling không chờ cooldown period kết thúc trước khi thay thế instance unhealthy đó.
- Khi nhiều instance launch hoặc terminate, cooldown period (default cooldown hoặc cooldown riêng của scaling policy) có hiệu lực bắt đầu từ khi instance **cuối cùng** launch hoặc terminate xong.
- Khi bạn scale Auto Scaling group thủ công, mặc định là không chờ cooldown kết thúc. Tuy nhiên, bạn có thể ghi đè hành vi này và tôn trọng default cooldown khi dùng AWS CLI hoặc SDK để scale thủ công.
- Mặc định, Elastic Load Balancing chờ 300 giây để hoàn tất quá trình deregistration (connection draining). Nếu group nằm sau một Elastic Load Balancing load balancer, nó sẽ chờ các instance đang terminate deregister xong rồi mới bắt đầu cooldown period.

**💡 Giải thích thêm**

| Ai / cái gì | Có chờ cooldown? |
|---|---|
| Simple scaling policy | **Có** |
| Target tracking, step scaling (scale out) | Không — dùng instance warmup |
| Target tracking, step scaling (scale in) | Bị chặn khi đang scale out; có thể bị trễ bởi cooldown |
| Scheduled action | Không |
| Thay instance unhealthy | Không |
| Scale thủ công | Mặc định không; CLI/SDK có thể chọn tôn trọng default cooldown |

Cooldown bắt đầu từ khi instance **cuối cùng** xong; nếu có load balancer thì sau khi instance terminate deregister xong (mặc định 300 giây).

---

## 2. Lifecycle hook có thể gây thêm độ trễ

**📘 Theo docs AWS**

Nếu một [lifecycle hook](../07%20-%20Auto%20Scaling%20groups/07-07-00-lifecycle-hooks.md) được kích hoạt, cooldown period bắt đầu sau khi bạn hoàn tất lifecycle action hoặc sau khi hết timeout period. Ví dụ, xét một Auto Scaling group có lifecycle hook cho việc launch instance. Khi ứng dụng gặp nhu cầu tăng, group launch một instance để thêm capacity. Vì có lifecycle hook, instance được đưa vào wait state và các scaling activity do simple scaling policy bị tạm dừng. Khi instance vào trạng thái `InService`, cooldown period bắt đầu. Khi cooldown period kết thúc, các activity của simple scaling policy được tiếp tục.

Khi Elastic Load Balancing được bật, với mục đích scale in, cooldown period bắt đầu khi instance được chọn để terminate bắt đầu connection draining (deregistration delay). Cooldown period không chờ connection draining xong hay lifecycle hook hoàn tất action. Nghĩa là mọi scaling activity do simple scaling policy có thể tiếp tục ngay khi kết quả của sự kiện scale in được phản ánh vào capacity của group. Nếu không, việc chờ hoàn tất cả ba activity — connection draining, lifecycle hook và cooldown period — sẽ làm tăng đáng kể thời gian Auto Scaling group cần tạm dừng scaling.

**💡 Giải thích thêm**

| Sự kiện | Cooldown bắt đầu khi |
|---|---|
| Launch, có lifecycle hook | Instance vào `InService` (sau khi hoàn tất lifecycle action hoặc hết timeout) |
| Scale in, có Elastic Load Balancing | Instance bị chọn **bắt đầu** connection draining — không chờ draining hay lifecycle hook xong |

Lưu ý: gạch đầu dòng cuối ở [mục 1](#1-lưu-ý) nói group chờ instance terminate deregister xong rồi mới bắt đầu cooldown, còn mục này nói cooldown bắt đầu khi connection draining **bắt đầu**. Trang gốc nêu cả hai câu như vậy; bản dịch giữ nguyên.

---

## 3. Đổi default cooldown period

**📘 Theo docs AWS**

Bạn không thể đặt default cooldown khi tạo Auto Scaling group lần đầu trên Amazon EC2 Auto Scaling console. Mặc định, cooldown period này được đặt là 300 giây (5 phút). Nếu cần, bạn có thể cập nhật nó sau khi group được tạo.

**Để đổi default cooldown period (console)**

Sau khi tạo Auto Scaling group, trên tab **Details**, chọn **Advanced configurations**, **Edit**. Ở **Default cooldown**, chọn khoảng thời gian bạn muốn dựa trên thời gian khởi động instance hoặc nhu cầu khác của ứng dụng.

**Để đổi default cooldown period (AWS CLI)**

Dùng các lệnh sau để đổi default cooldown cho Auto Scaling group mới hoặc hiện có. Nếu default cooldown không được định nghĩa, giá trị mặc định 300 giây được dùng.

- [create-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/create-auto-scaling-group.html)
- [update-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/update-auto-scaling-group.html)

Để xác nhận giá trị default cooldown, dùng lệnh [describe-auto-scaling-groups](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/describe-auto-scaling-groups.html).

**💡 Giải thích thêm**

| Cách | Đặt lúc tạo group? | Đổi sau? |
|---|---|---|
| Console | Không | Có: **Details** → **Advanced configurations** → **Edit** → **Default cooldown** |
| CLI | Có (`create-auto-scaling-group`) | Có (`update-auto-scaling-group`) |

Mặc định: 300 giây. Kiểm tra bằng `describe-auto-scaling-groups`.

---

## 4. Đặt cooldown period cho từng simple scaling policy

**📘 Theo docs AWS**

Mặc định, mọi simple scaling policy dùng default cooldown period định nghĩa cho Auto Scaling group. Để đặt cooldown period cho từng simple scaling policy cụ thể, dùng tham số cooldown tùy chọn khi bạn tạo hoặc cập nhật policy. Khi một cooldown period được chỉ định cho policy, nó ghi đè default cooldown.

Một cách dùng phổ biến của cooldown period riêng cho scaling policy là với scale in policy. Vì policy này terminate instance, Amazon EC2 Auto Scaling cần ít thời gian hơn để xác định có terminate thêm instance hay không. Terminate instance nên là thao tác nhanh hơn nhiều so với launch instance. Do đó default cooldown period 300 giây là quá dài. Trong trường hợp này, một cooldown period riêng với giá trị thấp hơn cho scale in policy có thể giúp bạn giảm chi phí bằng cách cho group scale in nhanh hơn.

Để tạo hoặc cập nhật simple scaling policy trên console, chọn tab **Automatic scaling** sau khi tạo group. Để tạo hoặc cập nhật simple scaling policy bằng AWS CLI, dùng lệnh [put-scaling-policy](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/put-scaling-policy.html). Để biết thêm, xem [Step and simple scaling policies](08-06-02-00-as-scaling-simple-step.md).

**💡 Giải thích thêm**

```
cooldown riêng của policy (nếu có)  →  ghi đè  →  default cooldown của group (300 giây)
```

Dùng phổ biến cho scale in policy: terminate nhanh hơn launch, nên cooldown ngắn hơn 300 giây giúp scale in nhanh hơn và giảm chi phí.

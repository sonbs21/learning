# Capacity Rebalancing in Auto Scaling to replace at-risk Spot Instances

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Capacity Rebalancing in Auto Scaling to replace at-risk Spot Instances**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/ec2-auto-scaling-capacity-rebalancing.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *Capacity Rebalancing*, *rebalance recommendation*, *interruption notice*, tên allocation strategy giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [11-00-ec2-auto-scaling-integrations.md](11-00-ec2-auto-scaling-integrations.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Tổng quan](#1-tổng-quan)
2. [Hành vi của Capacity Rebalancing](#2-hành-vi-của-capacity-rebalancing)
3. [Lưu ý](#3-lưu-ý)
4. [Các trang con](#4-các-trang-con)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Capacity Rebalancing trong Auto Scaling giúp bạn duy trì tính sẵn sàng của workload bằng cách chủ động thay thế các Spot Instance có nguy cơ bị interrupt.

Khi các Spot Instance có nguy cơ bị interrupt cao hơn, dịch vụ Amazon EC2 Spot gửi một EC2 instance rebalance recommendation tới Amazon EC2 Auto Scaling. Nếu bạn bật Capacity Rebalancing, Auto Scaling cố gắng chủ động thay thế những Spot Instance trong group đã nhận EC2 instance rebalance recommendation. Việc này tạo cơ hội để cân bằng lại workload sang các Spot Instance mới không có nguy cơ bị interrupt cao.

Khi bạn không dùng Capacity Rebalancing, Auto Scaling không thay thế Spot Instance cho tới khi dịch vụ Amazon EC2 Spot interrupt các instance đó và health check của chúng fail. Trước khi interrupt một instance, Amazon EC2 luôn gửi cả EC2 instance rebalance recommendation lẫn Spot two-minute instance interruption notice (thông báo interrupt trước hai phút).

**💡 Giải thích thêm**

| | Không bật Capacity Rebalancing | Bật Capacity Rebalancing |
|---|---|---|
| Thay Spot Instance khi | Sau khi bị interrupt và health check fail | Ngay khi nhận rebalance recommendation |
| Kiểu phản ứng | Bị động | Chủ động |

---

## 1. Tổng quan

**📘 Theo docs AWS**

Để dùng Capacity Rebalancing với Auto Scaling group, các bước cơ bản là:

1. Cấu hình Auto Scaling group dùng nhiều instance type và nhiều Availability Zone. Bằng cách này, Amazon EC2 Auto Scaling có thể xem xét capacity khả dụng cho Spot Instance ở mỗi Availability Zone. Để biết thêm thông tin, xem [Auto Scaling groups with multiple instance types and purchase options](../07%20-%20Auto%20Scaling%20groups/07-01-03-00-ec2-auto-scaling-mixed-instances-groups.md).
2. Thêm lifecycle hook khi cần để thực hiện graceful shutdown cho ứng dụng bên trong các instance nhận được rebalance notification. Để biết thêm thông tin, xem [Amazon EC2 Auto Scaling lifecycle hooks](../07%20-%20Auto%20Scaling%20groups/07-07-00-lifecycle-hooks.md).

   Sau đây là một số lý do bạn có thể dùng lifecycle hook:
   - Để graceful shutdown các Amazon SQS worker
   - Để hoàn tất việc deregister khỏi Domain Name System (DNS)
   - Để lấy log hệ thống hoặc log ứng dụng và upload lên Amazon Simple Storage Service (Amazon S3)
3. Phát triển một custom action cho lifecycle hook. Để gọi custom action sớm nhất có thể, bạn cần biết khi nào một instance sẵn sàng để bị terminate. Hãy biết điều này bằng cách phát hiện lifecycle state của instance.
   - Để gọi một action bên ngoài instance, viết một EventBridge rule và tự động hóa action cần làm khi một event pattern khớp với rule.
   - Để gọi một action bên trong instance, cấu hình instance chạy một shutdown script và lấy lifecycle state qua instance metadata.

   Điều cực kỳ quan trọng là thiết kế custom action hoàn tất trong dưới hai phút. Việc này đảm bảo có đủ thời gian hoàn thành tác vụ trước khi instance bị terminate.

Sau khi hoàn thành các bước này, bạn có thể bắt đầu dùng Capacity Rebalancing.

**💡 Giải thích thêm**

```
1. Mixed instances group: nhiều instance type × nhiều AZ
2. (tùy chọn) lifecycle hook để graceful shutdown
3. Custom action cho hook (< 2 phút):
     ngoài instance → EventBridge rule
     trong instance → shutdown script + instance metadata
```

---

## 2. Hành vi của Capacity Rebalancing

**📘 Theo docs AWS**

Với Capacity Rebalancing, Amazon EC2 Auto Scaling hành xử như sau khi một instance nhận rebalance recommendation:
- Khi Spot Instance mới launch, Amazon EC2 Auto Scaling chờ tới khi instance mới vượt qua health check rồi mới terminate instance cũ. Khi thay nhiều hơn một instance, việc terminate mỗi instance cũ bắt đầu sau khi instance mới đã launch và vượt qua health check.
- Vì Amazon EC2 Auto Scaling cố launch instance mới trước khi terminate instance cũ, việc group đang ở mức hoặc gần mức maximum capacity đã chỉ định có thể cản trở hoặc dừng hoàn toàn các hoạt động rebalancing. Để tránh vấn đề này, Amazon EC2 Auto Scaling có thể tạm thời vượt maximum size của group tối đa 10 phần trăm desired capacity.
- Nếu bạn không thêm lifecycle hook vào Auto Scaling group, Amazon EC2 Auto Scaling bắt đầu terminate các instance cũ ngay khi các instance mới vượt qua health check.
- Nếu bạn đã thêm lifecycle hook, thời gian trước khi chúng tôi bắt đầu terminate các instance cũ sẽ được kéo dài thêm bằng giá trị timeout bạn đã chỉ định cho lifecycle hook.
- Nếu bạn dùng scaling policy hoặc scheduled scaling, các scaling activity chạy song song. Nếu một scaling activity đang diễn ra và Auto Scaling group đang dưới desired capacity mới, Amazon EC2 Auto Scaling scale out trước rồi mới terminate các instance cũ.

Nếu không có capacity cho các instance type của bạn ở một Availability Zone, Amazon EC2 Auto Scaling tiếp tục cố launch Spot Instance ở các Availability Zone đã bật khác cho tới khi thành công.

Trong trường hợp xấu nhất, nếu instance mới launch thất bại hoặc health check của chúng fail, Amazon EC2 Auto Scaling tiếp tục cố launch lại. Trong lúc nó đang cố launch instance mới, các instance cũ cuối cùng sẽ bị interrupt và bị terminate cưỡng bức với interruption notice hai phút.

**💡 Giải thích thêm**

```
Instance A nhận rebalance recommendation
  → launch instance B (có thể vượt max size tối đa 10% desired capacity)
  → B vượt qua health check
  → (nếu có lifecycle hook: chờ thêm tối đa timeout của hook)
  → terminate A
Nếu B không launch được: thử AZ khác / thử lại; A có thể bị interrupt trước (notice 2 phút)
```

---

## 3. Lưu ý

**📘 Theo docs AWS**

Hãy cân nhắc những điều sau khi dùng Capacity Rebalancing:

**Thiết kế ứng dụng chịu được Spot interruption**
Ứng dụng của bạn nên xử lý được các thay đổi động về số lượng instance và khả năng một Spot Instance bị interrupt sớm. Ví dụ, nếu Auto Scaling group đứng sau một load balancer Elastic Load Balancing, Amazon EC2 Auto Scaling chờ instance deregister khỏi load balancer trước khi gọi lifecycle hook. Nếu thời gian deregister instance và hoàn tất lifecycle action quá lâu, instance có thể bị interrupt trong lúc Amazon EC2 Auto Scaling đang chờ lifecycle action hoàn tất để terminate instance.
Không phải lúc nào Amazon EC2 cũng gửi được tín hiệu rebalance recommendation trước Spot Instance interruption notice hai phút. Đôi khi, tín hiệu rebalance recommendation tới cùng lúc với interruption notice hai phút. Khi điều này xảy ra, Amazon EC2 Auto Scaling gọi lifecycle hook và cố launch một Spot Instance mới ngay lập tức.

**Tránh nguy cơ interrupt cao cho các Spot Instance thay thế**
Các Spot Instance thay thế có thể có nguy cơ bị interrupt cao nếu bạn dùng allocation strategy `lowest-price`. Lý do là chúng tôi launch instance trong pool có giá thấp nhất còn capacity khả dụng tại thời điểm đó, ngay cả khi các Spot Instance thay thế có khả năng bị interrupt ngay sau khi launch. Để tránh nguy cơ interrupt cao, chúng tôi đặc biệt khuyến nghị không dùng allocation strategy `lowest-price`. Thay vào đó, chúng tôi khuyến nghị allocation strategy `price-capacity-optimized`. Strategy này launch Spot Instance thay thế trong các Spot pool ít có khả năng bị interrupt nhất và có giá thấp nhất có thể. Vì vậy, chúng ít có khả năng bị interrupt trong tương lai gần.

**Amazon EC2 Auto Scaling chỉ launch instance mới nếu availability bằng hoặc tốt hơn**
Một trong các mục tiêu của Capacity Rebalancing là cải thiện availability của Spot Instance. Nếu một Spot Instance hiện có nhận rebalance recommendation, Amazon EC2 Auto Scaling chỉ launch instance mới nếu instance mới có availability bằng hoặc tốt hơn instance hiện có. Nếu nguy cơ bị interrupt của instance mới sẽ tệ hơn instance hiện có, Amazon EC2 Auto Scaling sẽ không launch instance mới. Tuy nhiên, Amazon EC2 Auto Scaling sẽ tiếp tục đánh giá các Spot capacity pool dựa trên thông tin do dịch vụ Amazon EC2 Spot cung cấp, và sẽ launch instance mới nếu availability được cải thiện.
Có khả năng instance hiện có của bạn bị interrupt mà Amazon EC2 Auto Scaling chưa chủ động launch instance mới. Khi điều này xảy ra, Amazon EC2 Auto Scaling cố launch instance mới ngay khi nhận Spot Instance interruption notice. Việc này xảy ra bất kể instance mới có nguy cơ bị interrupt cao hay không.

**Capacity Rebalancing không làm tăng tỷ lệ interrupt Spot Instance**
Khi bạn bật Capacity Rebalancing, nó không làm tăng [Spot Instance interruption rate](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/spot-interruptions.html) (số Spot Instance bị thu hồi khi Amazon EC2 cần lấy lại capacity). Tuy nhiên, nếu Capacity Rebalancing phát hiện một instance có nguy cơ bị interrupt, Amazon EC2 Auto Scaling sẽ ngay lập tức cố launch instance mới. Vì vậy, có thể có nhiều instance bị thay hơn so với khi bạn chờ Amazon EC2 Auto Scaling launch instance mới sau khi instance có nguy cơ đã bị interrupt.
Dù có thể thay nhiều instance hơn khi bật Capacity Rebalancing, bạn được lợi từ việc chủ động thay vì bị động. Việc này cho bạn nhiều thời gian hơn để hành động trước khi instance bị interrupt. Với [Spot Instance interruption notice](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/spot-instance-termination-notices.html), thông thường bạn chỉ có tối đa hai phút để graceful shutdown instance. Khi Capacity Rebalancing launch instance mới trước, bạn cho các tiến trình hiện có cơ hội tốt hơn để hoàn tất trên instance có nguy cơ. Bạn cũng có thể bắt đầu quy trình shutdown instance, ngăn công việc mới được lên lịch trên instance có nguy cơ, và chuẩn bị instance mới launch để tiếp quản ứng dụng. Với việc thay thế chủ động trong Capacity Rebalancing, bạn được lợi từ sự liên tục mượt mà (graceful continuity).
Ví dụ lý thuyết sau minh họa rủi ro và lợi ích của việc dùng Capacity Rebalancing:
- 2:00 PM – Instance A nhận rebalance recommendation. Amazon EC2 Auto Scaling ngay lập tức cố launch instance thay thế B, cho bạn thời gian bắt đầu quy trình shutdown.
- 2:30 PM – Instance B nhận rebalance recommendation, và được thay bằng instance C. Việc này cho bạn thời gian bắt đầu quy trình shutdown.
- 2:32 PM – Nếu Capacity Rebalancing không được bật, và nếu instance A nhận Spot Instance interruption notice lúc 2:32 PM, bạn sẽ chỉ có hai phút để hành động. Tuy nhiên, instance A sẽ tiếp tục chạy tới thời điểm này.

**💡 Giải thích thêm**

| Lưu ý | Ý chính |
|---|---|
| Chịu được interruption | Deregister khỏi ELB + lifecycle action quá lâu → có thể bị interrupt giữa chừng; recommendation có thể tới cùng lúc notice 2 phút |
| Allocation strategy | Tránh `lowest-price`; dùng `price-capacity-optimized` |
| Availability | Chỉ launch instance mới nếu availability bằng/tốt hơn; nếu không, đợi tới interruption notice mới launch |
| Interruption rate | Không tăng; nhưng có thể thay nhiều instance hơn (rủi ro), đổi lại có nhiều thời gian hơn 2 phút (lợi ích) |

Trong ví dụ thời gian: bật Capacity Rebalancing → A được thay lúc 2:00, B được thay lúc 2:30 (2 lần thay). Không bật → A chạy tới 2:32 nhưng chỉ còn 2 phút để xử lý.

---

## 4. Các trang con

- [11-01-01 — Enable Capacity Rebalancing to proactively replace at-risk Spot Instances](11-01-01-enable-capacity-rebalancing-console-cli.md)

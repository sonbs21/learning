# How lifecycle hooks work in Auto Scaling groups

> Nguồn: **Amazon EC2 Auto Scaling User Guide — How lifecycle hooks work in Auto Scaling groups**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/lifecycle-hooks-overview.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên trạng thái (`Pending:Wait`, `Terminating:Proceed`…) giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [07-07-00-lifecycle-hooks.md](07-07-00-lifecycle-hooks.md)

---

## Mục lục

1. [Lifecycle hook khi scale out và scale in](#1-lifecycle-hook-khi-scale-out-và-scale-in)
2. [Chuyển trạng thái khi thay root volume](#2-chuyển-trạng-thái-khi-thay-root-volume)

---

## 1. Lifecycle hook khi scale out và scale in

**📘 Theo docs AWS**

Một Amazon EC2 instance chuyển qua nhiều trạng thái khác nhau từ lúc launch cho tới khi bị terminate. Bạn có thể tạo các hành động tùy chỉnh cho Auto Scaling group để thực hiện khi instance chuyển vào wait state do lifecycle hook.

Hình minh họa sau cho thấy các bước chuyển giữa các trạng thái instance của Auto Scaling khi bạn dùng lifecycle hook cho scale out và scale in.

![Các bước chuyển giữa trạng thái instance của Auto Scaling khi dùng lifecycle hook cho scale out và scale in.](https://docs.aws.amazon.com/autoscaling/ec2/userguide/images/how-lifecycle-hooks-work.png)

Như trong sơ đồ trên:

1. Auto Scaling group phản ứng với một sự kiện scale out và bắt đầu launch một instance.
2. Lifecycle hook đưa instance vào wait state (`Pending:Wait`) rồi thực hiện một hành động tùy chỉnh.

   Instance ở wait state cho tới khi bạn hoàn tất lifecycle action, hoặc tới khi hết timeout. Mặc định, instance ở wait state một giờ, rồi Auto Scaling group tiếp tục quá trình launch (`Pending:Proceed`). Nếu cần thêm thời gian, bạn có thể khởi động lại khoảng timeout bằng cách ghi nhận một heartbeat. Nếu bạn hoàn tất lifecycle action khi hành động tùy chỉnh đã xong và timeout chưa hết, khoảng thời gian chờ kết thúc và Auto Scaling group tiếp tục quá trình launch.
3. Instance vào trạng thái `InService` và health check grace period bắt đầu. Tuy nhiên, trước khi instance đạt trạng thái `InService`, nếu Auto Scaling group được gắn với một Elastic Load Balancing load balancer, instance được đăng ký với load balancer, và load balancer bắt đầu kiểm tra health của nó. Sau khi health check grace period kết thúc, Amazon EC2 Auto Scaling bắt đầu kiểm tra trạng thái health của instance.
4. Auto Scaling group phản ứng với một sự kiện scale in và bắt đầu terminate một instance. Nếu Auto Scaling group được dùng với Elastic Load Balancing, instance đang terminate trước tiên được hủy đăng ký (deregister) khỏi load balancer. Nếu connection draining được bật cho load balancer, instance ngừng nhận kết nối mới và chờ các kết nối hiện có được drain xong rồi mới hoàn tất quá trình deregister.
5. Lifecycle hook đưa instance vào wait state (`Terminating:Wait`) rồi thực hiện một hành động tùy chỉnh.

   Instance ở wait state cho tới khi bạn hoàn tất lifecycle action, hoặc tới khi hết timeout (mặc định một giờ). Sau khi bạn hoàn tất lifecycle hook hoặc timeout hết hạn, instance chuyển sang trạng thái tiếp theo (`Terminating:Proceed`).
6. Instance bị terminate.

> **Quan trọng**
> Instance trong warm pool cũng có vòng đời riêng với các wait state tương ứng, như mô tả trong [Lifecycle state transitions for instances in a warm pool](07-08-01-warm-pool-instance-lifecycle.md#1-chuyển-trạng-thái-vòng-đời-của-instance-trong-warm-pool).

**💡 Giải thích thêm**

Hai luồng trong sơ đồ, viết dạng chữ:

```
Scale out:  launch → Pending:Wait ──(complete hoặc hết timeout)──→ Pending:Proceed → InService
                     (custom action;                                (đăng ký ELB trước khi InService;
                      heartbeat để kéo dài)                          grace period bắt đầu khi InService)

Scale in:   bắt đầu terminate → Terminating:Wait ──(complete hoặc hết timeout)──→ Terminating:Proceed → terminated
            (deregister khỏi ELB trước, chờ connection draining nếu có bật)
```

- **Heartbeat**: khởi động lại đồng hồ timeout khi hành động tùy chỉnh cần thêm thời gian.
- Thứ tự với load balancer:
  - Launch: đăng ký vào ELB **trước** khi instance đạt `InService`.
  - Terminate: deregister khỏi ELB **trước** khi vào `Terminating:Wait`.

---

## 2. Chuyển trạng thái khi thay root volume

**📘 Theo docs AWS**

Sơ đồ sau cho thấy bước chuyển giữa các trạng thái instance của Auto Scaling khi bạn dùng lifecycle hook cho việc thay root volume (replace root volume):

![Các bước chuyển giữa trạng thái instance của Auto Scaling khi dùng lifecycle hook cho replace root volume.](https://docs.aws.amazon.com/autoscaling/ec2/userguide/images/root-volume-replacement-lifecycle-states.png)

Như trong sơ đồ trên:

1. Auto Scaling group phản ứng với một instance refresh và chọn một instance để thay root volume. Instance vào trạng thái `ReplacingRootVolume`. Nếu instance đã được đăng ký với load balancer, nó được deregister khỏi load balancer.
2. Lifecycle hook đưa instance vào wait state (`ReplacingRootVolume:Wait`) rồi thực hiện một hành động tùy chỉnh. Instance ở wait state cho tới khi bạn hoàn tất lifecycle action, hoặc tới khi hết timeout. Nếu bạn hoàn tất lifecycle action khi hành động tùy chỉnh đã xong và timeout chưa hết, khoảng thời gian chờ kết thúc và Auto Scaling group tiếp tục quá trình thay root volume.
3. Instance hoàn tất việc thay root volume và vào trạng thái `RootVolumeReplaced`.
4. Instance vào trạng thái `Pending`.
5. Lifecycle hook đưa instance vào wait state (`Pending:Wait`) rồi thực hiện một hành động tùy chỉnh. Instance ở wait state cho tới khi bạn hoàn tất lifecycle action, hoặc tới khi hết timeout. Sau khi bạn hoàn tất lifecycle hook hoặc timeout hết hạn, instance chuyển sang trạng thái tiếp theo (`Pending:Proceed`).
6. Instance vào trạng thái `InService`. Tuy nhiên, trước khi instance đạt trạng thái `InService`, nếu Auto Scaling group được gắn với một Elastic Load Balancing load balancer, instance được đăng ký với load balancer.

**💡 Giải thích thêm**

```
(instance refresh chọn instance)
  → ReplacingRootVolume → ReplacingRootVolume:Wait → RootVolumeReplaced
    (deregister khỏi ELB)  (custom action)
  → Pending → Pending:Wait → Pending:Proceed → InService
              (custom action)                 (đăng ký ELB trước khi InService)
```

Với replace root volume, instance đi qua **hai** điểm chờ: một trước khi thay root volume (`ReplacingRootVolume:Wait`) và một khi vào lại `Pending` (`Pending:Wait`).

# Amazon EC2 Auto Scaling instance lifecycle

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Amazon EC2 Auto Scaling instance lifecycle**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/ec2-auto-scaling-lifecycle.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên trạng thái (`Pending`, `InService`…), tên lifecycle hook và khái niệm giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [01-00-what-is-amazon-ec2-auto-scaling.md](01-00-what-is-amazon-ec2-auto-scaling.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Scale out](#1-scale-out)
2. [Instance đang in service](#2-instance-đang-in-service)
3. [Scale in](#3-scale-in)
4. [Detach một instance](#4-detach-một-instance)
5. [Attach một instance](#5-attach-một-instance)
6. [Lifecycle hook](#6-lifecycle-hook)
7. [Vào và ra khỏi standby](#7-vào-và-ra-khỏi-standby)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Các EC2 instance trong một Auto Scaling group có một lộ trình, hay **vòng đời (lifecycle)**, khác với các EC2 instance khác. Vòng đời bắt đầu khi Auto Scaling group launch một instance và đưa nó vào phục vụ (in service). Vòng đời kết thúc khi bạn terminate instance, hoặc khi Auto Scaling group đưa instance ra khỏi phục vụ và terminate nó.

> **Lưu ý**
> Bạn bị tính tiền cho instance ngay khi nó được launch, kể cả khoảng thời gian nó chưa in service.

Hình minh họa sau cho thấy các chuyển đổi giữa những trạng thái của instance trong vòng đời Amazon EC2 Auto Scaling.

![Vòng đời của instance bên trong một Auto Scaling group.](https://docs.aws.amazon.com/autoscaling/ec2/userguide/images/auto-scaling-instance-lifecycle.png)

---

## 1. Scale out

**📘 Theo docs AWS**

Các sự kiện scale-out sau đây khiến Auto Scaling group launch EC2 instance và attach chúng vào group:

- Bạn tăng kích thước group thủ công. Để biết thêm, xem [Change the desired capacity of an existing Auto Scaling group](../08%20-%20Scale%20your%20group/08-04-ec2-auto-scaling-scaling-manually.md#1-đổi-desired-capacity-của-auto-scaling-group-hiện-có).
- Bạn tạo một scaling policy để tự động tăng kích thước group dựa trên một mức tăng nhu cầu đã chỉ định. Để biết thêm, xem [Dynamic scaling for Amazon EC2 Auto Scaling](../08%20-%20Scale%20your%20group/08-06-00-as-scale-based-on-demand.md).
- Bạn thiết lập scaling theo lịch để tăng kích thước group vào một thời điểm cụ thể. Để biết thêm, xem [Scheduled scaling for Amazon EC2 Auto Scaling](../08%20-%20Scale%20your%20group/08-05-00-ec2-auto-scaling-scheduled-scaling.md).

Khi một sự kiện scale-out xảy ra, Auto Scaling group launch số EC2 instance cần thiết, dùng launch template được gán cho nó. Các instance này bắt đầu ở trạng thái `Pending`. Nếu bạn thêm lifecycle hook vào Auto Scaling group, bạn có thể thực hiện một hành động tùy chỉnh tại đây. Để biết thêm, xem [Lifecycle hooks](#6-lifecycle-hook).

Khi mỗi instance đã được cấu hình đầy đủ và vượt qua Amazon EC2 health check, nó được attach vào Auto Scaling group và chuyển sang trạng thái `InService`. Instance được tính vào desired capacity của Auto Scaling group.

Nếu Auto Scaling group được cấu hình để nhận traffic từ một load balancer của Elastic Load Balancing, Amazon EC2 Auto Scaling tự động register instance với load balancer **trước khi** đánh dấu instance là `InService`.

Hình sau tóm tắt các bước register một instance với load balancer trong một sự kiện scale-out.

![Sơ đồ tổng quan của một sự kiện scale-out.](https://docs.aws.amazon.com/autoscaling/ec2/userguide/images/scale-out-diagram.png)

**💡 Giải thích thêm**

Dòng chảy scale-out theo đoạn trên:

```
Sự kiện scale-out (thủ công / scaling policy / theo lịch)
  → launch từ launch template → Pending
  → (lifecycle hook nếu có: hành động tùy chỉnh)
  → cấu hình xong + qua EC2 health check
  → (nếu có load balancer: register với load balancer)
  → InService  (được tính vào desired capacity)
```

---

## 2. Instance đang in service

**📘 Theo docs AWS**

Instance ở lại trạng thái `InService` cho đến khi một trong các điều sau xảy ra:

- Một sự kiện scale-in xảy ra, và Amazon EC2 Auto Scaling chọn terminate instance này để giảm kích thước Auto Scaling group. Để biết thêm, xem [Control which Auto Scaling instances terminate during scale in](../08%20-%20Scale%20your%20group/08-08-00-as-instance-termination.md).
- Bạn đưa instance vào trạng thái `Standby`. Để biết thêm, xem [Enter and exit standby](#7-vào-và-ra-khỏi-standby).
- Bạn detach instance khỏi Auto Scaling group. Để biết thêm, xem [Detach or attach instances from your Auto Scaling group](../07%20-%20Auto%20Scaling%20groups/07-11-ec2-auto-scaling-detach-attach-instances.md).
- Instance không vượt qua một số lượng health check bắt buộc, nên nó bị gỡ khỏi Auto Scaling group, bị terminate và được thay thế. Để biết thêm, xem [Health checks for instances in an Auto Scaling group](../10%20-%20Monitor/10-01-00-ec2-auto-scaling-health-checks.md).

---

## 3. Scale in

**📘 Theo docs AWS**

Các sự kiện scale-in sau đây khiến Auto Scaling group detach EC2 instance khỏi group và terminate chúng:

- Bạn giảm kích thước group thủ công. Để biết thêm, xem [Change the desired capacity of an existing Auto Scaling group](../08%20-%20Scale%20your%20group/08-04-ec2-auto-scaling-scaling-manually.md#1-đổi-desired-capacity-của-auto-scaling-group-hiện-có).
- Bạn tạo một scaling policy để tự động giảm kích thước group dựa trên một mức giảm nhu cầu đã chỉ định. Để biết thêm, xem [Dynamic scaling for Amazon EC2 Auto Scaling](../08%20-%20Scale%20your%20group/08-06-00-as-scale-based-on-demand.md).
- Bạn thiết lập scaling theo lịch để giảm kích thước group vào một thời điểm cụ thể. Để biết thêm, xem [Scheduled scaling for Amazon EC2 Auto Scaling](../08%20-%20Scale%20your%20group/08-05-00-ec2-auto-scaling-scheduled-scaling.md).

Điều quan trọng là bạn phải tạo một sự kiện scale-in **tương ứng** cho mỗi sự kiện scale-out bạn tạo. Điều này giúp đảm bảo tài nguyên được cấp cho ứng dụng khớp sát nhất có thể với nhu cầu về các tài nguyên đó.

Khi một sự kiện scale-in xảy ra, Auto Scaling group terminate một hoặc nhiều instance. Auto Scaling group dùng **termination policy** của nó để quyết định terminate những instance nào. Các instance đang trong quá trình bị terminate khỏi Auto Scaling group chuyển sang trạng thái `Terminating`, và **không thể** được đưa trở lại phục vụ.

Nếu Auto Scaling group được cấu hình để nhận traffic từ một load balancer của Elastic Load Balancing, Amazon EC2 Auto Scaling tự động deregister instance đang bị terminate khỏi load balancer. Việc deregister đảm bảo mọi request mới được chuyển hướng đến các instance khác trong target group của load balancer, trong khi các kết nối hiện có tới instance được phép tiếp tục cho đến khi **deregistration delay** hết hạn.

Nếu bạn thêm lifecycle hook vào Auto Scaling group, bạn có thể thực hiện một hành động tùy chỉnh trên instance đang bị terminate. Để biết thêm, xem [Lifecycle hooks](#6-lifecycle-hook). Cuối cùng, instance bị terminate hoàn toàn và chuyển sang trạng thái `Terminated`.

Hình sau tóm tắt các bước deregister một instance khỏi load balancer trong một sự kiện scale-in.

![Sơ đồ tổng quan của một sự kiện scale-in.](https://docs.aws.amazon.com/autoscaling/ec2/userguide/images/scale-in-diagram.png)

**💡 Giải thích thêm**

```
Sự kiện scale-in (thủ công / scaling policy / theo lịch)
  → termination policy chọn instance
  → Terminating  (không quay lại được)
  → (nếu có load balancer: deregister; request mới đi chỗ khác,
     kết nối cũ chạy tiếp đến hết deregistration delay)
  → (lifecycle hook nếu có: hành động tùy chỉnh)
  → Terminated
```

---

## 4. Detach một instance

**📘 Theo docs AWS**

Bạn có thể detach một instance khỏi Auto Scaling group. Sau khi detach, bạn có thể quản lý instance đó tách biệt khỏi Auto Scaling group, hoặc attach nó vào một Auto Scaling group khác.

Để biết thêm, xem [Detach or attach instances from your Auto Scaling group](../07%20-%20Auto%20Scaling%20groups/07-11-ec2-auto-scaling-detach-attach-instances.md).

---

## 5. Attach một instance

**📘 Theo docs AWS**

Bạn có thể attach một EC2 instance đang chạy, đáp ứng một số tiêu chí nhất định, vào Auto Scaling group. Sau khi attach, instance được quản lý như một phần của Auto Scaling group.

Để biết thêm, xem [Detach or attach instances from your Auto Scaling group](../07%20-%20Auto%20Scaling%20groups/07-11-ec2-auto-scaling-detach-attach-instances.md).

---

## 6. Lifecycle hook

**📘 Theo docs AWS**

Bạn có thể thêm lifecycle hook vào Auto Scaling group để thực hiện các hành động tùy chỉnh khi instance được launch hoặc terminate.

Khi Amazon EC2 Auto Scaling phản hồi một sự kiện scale-out, nó launch một hoặc nhiều instance. Các instance này bắt đầu ở trạng thái `Pending`. Nếu bạn đã thêm lifecycle hook `autoscaling:EC2_INSTANCE_LAUNCHING` vào Auto Scaling group, các instance chuyển từ `Pending` sang `Pending:Wait`. Sau khi bạn hoàn tất lifecycle action, các instance chuyển sang `Pending:Proceed`. Khi các instance được cấu hình đầy đủ, chúng được attach vào Auto Scaling group và chuyển sang `InService`.

Khi Amazon EC2 Auto Scaling phản hồi một sự kiện scale-in, nó terminate một hoặc nhiều instance. Các instance này được detach khỏi Auto Scaling group và chuyển sang trạng thái `Terminating`. Nếu bạn đã thêm lifecycle hook `autoscaling:EC2_INSTANCE_TERMINATING` vào Auto Scaling group, các instance chuyển từ `Terminating` sang `Terminating:Wait`. Sau khi bạn hoàn tất lifecycle action, các instance chuyển sang `Terminating:Proceed`. Khi các instance bị terminate hoàn toàn, chúng chuyển sang `Terminated`.

Để biết thêm, xem [Amazon EC2 Auto Scaling lifecycle hooks](../07%20-%20Auto%20Scaling%20groups/07-07-00-lifecycle-hooks.md).

**💡 Giải thích thêm**

| Hook | Chuỗi trạng thái |
|---|---|
| `autoscaling:EC2_INSTANCE_LAUNCHING` | `Pending` → `Pending:Wait` → (bạn hoàn tất lifecycle action) → `Pending:Proceed` → `InService` |
| `autoscaling:EC2_INSTANCE_TERMINATING` | `Terminating` → `Terminating:Wait` → (bạn hoàn tất lifecycle action) → `Terminating:Proceed` → `Terminated` |

Trạng thái `:Wait` là chỗ hành động tùy chỉnh của bạn chạy.

---

## 7. Vào và ra khỏi standby

**📘 Theo docs AWS**

Bạn có thể đưa bất kỳ instance nào đang ở trạng thái `InService` vào trạng thái `Standby`. Điều này cho phép bạn đưa instance ra khỏi phục vụ, troubleshoot hoặc thay đổi nó, rồi đưa nó trở lại phục vụ.

Instance ở trạng thái `Standby` vẫn tiếp tục được Auto Scaling group quản lý. Tuy nhiên, chúng không phải là phần hoạt động của ứng dụng cho đến khi bạn đưa chúng trở lại phục vụ.

Để biết thêm, xem [Temporarily remove instances from your Auto Scaling group](../07%20-%20Auto%20Scaling%20groups/07-12-as-enter-exit-standby.md).

**💡 Giải thích thêm**

| | Detach | Standby |
|---|---|---|
| Còn được group quản lý? | Không (quản lý riêng hoặc attach vào group khác) | Có |
| Có phục vụ ứng dụng? | — | Không, cho đến khi đưa lại vào service |
| Dùng để | Tách instance ra khỏi group | Tạm gỡ ra để troubleshoot/thay đổi rồi đưa lại |

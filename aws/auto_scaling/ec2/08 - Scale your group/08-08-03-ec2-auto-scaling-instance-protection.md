# Use instance scale-in protection to control instance termination

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Use instance scale-in protection to control instance termination**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/ec2-auto-scaling-instance-protection.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *Instance scale-in protection*, *termination protection*, *Capacity Block*, tên thiết lập trên console và lệnh CLI giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [08-08-00-as-instance-termination.md](08-08-00-as-instance-termination.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Lưu ý](#1-lưu-ý)
2. [Đổi scale-in protection cho Auto Scaling group](#2-đổi-scale-in-protection-cho-auto-scaling-group)
3. [Đổi scale-in protection cho một instance](#3-đổi-scale-in-protection-cho-một-instance)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Instance scale-in protection cho bạn kiểm soát instance nào Amazon EC2 Auto Scaling có thể terminate. Một trường hợp dùng phổ biến của tính năng này là scale các workload dựa trên container. Để biết thêm, xem [Design your applications to gracefully handle instance termination](08-08-04-gracefully-handle-instance-termination.md).

Mặc định, instance scale-in protection bị tắt khi bạn tạo Auto Scaling group. Nghĩa là Amazon EC2 Auto Scaling có thể terminate bất kỳ instance nào trong group.

Bạn có thể bảo vệ instance ngay khi chúng launch bằng cách bật thiết lập instance scale-in protection trên Auto Scaling group. Instance scale-in protection bắt đầu khi trạng thái instance là `InService`. Sau đó, để kiểm soát instance nào có thể terminate, hãy tắt thiết lập scale-in protection trên từng instance trong Auto Scaling group. Bằng cách đó, bạn có thể tiếp tục bảo vệ một số instance khỏi việc bị terminate ngoài ý muốn.

**💡 Giải thích thêm**

| Cấp | Mặc định | Tác dụng |
|---|---|---|
| Group | Tắt | Bật → instance **mới** launch được bảo vệ (từ khi `InService`) |
| Instance | Kế thừa từ group | Bật/tắt riêng từng instance sau khi launch |

---

## 1. Lưu ý

**📘 Theo docs AWS**

Sau đây là những lưu ý khi dùng instance scale-in protection:

- Nếu mọi instance trong Auto Scaling group đều được bảo vệ khỏi scale in, và một scale in event xảy ra, desired capacity của nó bị giảm. Tuy nhiên, Auto Scaling group không thể terminate số instance cần thiết cho tới khi thiết lập instance scale in protection của chúng bị tắt. Trên AWS Management Console, **Activity history** của Auto Scaling group có thông báo sau nếu mọi instance trong Auto Scaling group đều được bảo vệ khỏi scale in khi scale in event xảy ra: `Could not scale to desired capacity because all remaining instances are protected from scale in.`
- Nếu bạn detach một instance được bảo vệ khỏi scale in, thiết lập instance scale in protection của nó bị mất. Khi bạn attach instance vào group lần nữa, nó kế thừa thiết lập instance scale in protection hiện tại của group. Khi Amazon EC2 Auto Scaling launch một instance mới hoặc chuyển một instance từ warm pool vào Auto Scaling group, instance kế thừa thiết lập instance scale in protection của Auto Scaling group.
- Instance scale-in protection **không** bảo vệ Auto Scaling instance khỏi những điều sau:
  - Thay thế do health check nếu instance không qua health check. Để biết thêm, xem [Health checks for instances in an Auto Scaling group](../10%20-%20Monitor/10-01-00-ec2-auto-scaling-health-checks.md).
  - Spot Instance interruption. Một Spot Instance bị terminate khi capacity không còn khả dụng hoặc giá Spot vượt giá tối đa của bạn.
  - Một Capacity Block reservation kết thúc. Amazon EC2 thu hồi các Capacity Block instance ngay cả khi chúng được bảo vệ khỏi scale in.
  - Terminate thủ công qua lệnh `terminate-instance-in-auto-scaling-group`. Để biết thêm, xem [Terminate instances in your Auto Scaling group (AWS CLI)](08-04-ec2-auto-scaling-scaling-manually.md#2-terminate-instance-trong-auto-scaling-group-aws-cli).
  - Terminate thủ công qua Amazon EC2 console, lệnh CLI và API operation. Để bảo vệ Auto Scaling instance khỏi bị terminate thủ công, hãy bật Amazon EC2 termination protection. (Việc này không ngăn Amazon EC2 Auto Scaling terminate instance hoặc terminate thủ công qua lệnh `terminate-instance-in-auto-scaling-group`.) Để biết cách bật Amazon EC2 termination protection trong launch template, xem [Create a launch template using advanced settings](../05%20-%20Launch%20templates/05-02-00-advanced-settings-for-launch-template.md).

**💡 Giải thích thêm**

| Tình huống | Scale-in protection có chặn? |
|---|---|
| Scale in (dynamic, scheduled, thủ công đổi desired) | **Có** — desired vẫn giảm nhưng không terminate được instance được bảo vệ |
| Thay instance do health check | Không |
| Spot interruption | Không |
| Capacity Block hết hạn | Không |
| `terminate-instance-in-auto-scaling-group` | Không |
| Terminate qua EC2 console/CLI/API | Không — cần EC2 termination protection |

Detach rồi attach lại → mất thiết lập riêng, nhận lại thiết lập của group.

---

## 2. Đổi scale-in protection cho Auto Scaling group

**📘 Theo docs AWS**

Bạn có thể bật hoặc tắt thiết lập instance scale-in protection cho Auto Scaling group. Khi bạn bật nó, mọi instance mới được group launch sẽ có instance scale-in protection được bật.

Bật hoặc tắt thiết lập này cho Auto Scaling group **không** ảnh hưởng tới instance hiện có.

**Console**

**Để bật scale-in protection cho Auto Scaling group mới**

Khi bạn tạo Auto Scaling group, trên trang **Configure group size and scaling policies**, dưới **Instance scale-in protection**, chọn check box **Enable instance scale-in protection**.

**Để bật hoặc tắt scale-in protection cho group hiện có**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/), và chọn **Auto Scaling Groups** ở navigation pane.
2. Chọn check box cạnh Auto Scaling group.

   Một split pane mở ra ở cuối trang.
3. Trên tab **Details**, chọn **Advanced configurations**, **Edit**.
4. Ở **Instance scale-in protection**, chọn hoặc bỏ chọn check box **Enable instance-scale protection** để bật hoặc tắt tùy chọn này khi cần.
5. Chọn **Update**.

**AWS CLI**

**Để bật scale-in protection cho Auto Scaling group mới**

Dùng lệnh [create-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/create-auto-scaling-group.html) sau để bật instance scale-in protection.

```bash
aws autoscaling create-auto-scaling-group --auto-scaling-group-name my-asg --new-instances-protected-from-scale-in ...
```

**Để bật scale-in protection cho group hiện có**

Dùng lệnh [update-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/update-auto-scaling-group.html) sau để bật instance scale-in protection cho Auto Scaling group chỉ định.

```bash
aws autoscaling update-auto-scaling-group --auto-scaling-group-name my-asg --new-instances-protected-from-scale-in
```

**Để tắt scale-in protection cho group hiện có**

Dùng lệnh sau để tắt instance scale-in protection cho group chỉ định.

```bash
aws autoscaling update-auto-scaling-group --auto-scaling-group-name my-asg --no-new-instances-protected-from-scale-in
```

**💡 Giải thích thêm**

Cờ CLI: `--new-instances-protected-from-scale-in` / `--no-new-instances-protected-from-scale-in` — đúng như tên, chỉ áp cho instance **mới**.

---

## 3. Đổi scale-in protection cho một instance

**📘 Theo docs AWS**

Mặc định, một instance nhận thiết lập instance scale-in protection từ Auto Scaling group của nó. Tuy nhiên, bạn có thể bật hoặc tắt instance scale-in protection cho từng instance sau khi chúng launch.

**Console**

**Để bật hoặc tắt scale-in protection cho một instance**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/), và chọn **Auto Scaling Groups** ở navigation pane.
2. Chọn check box cạnh Auto Scaling group.

   Một split pane mở ra ở cuối trang.
3. Trên tab **Instance management**, trong **Instances**, chọn một instance.
4. Để bật instance scale-in protection, chọn **Actions**, **Set scale-in protection**. Khi được hỏi, chọn **Set scale-in protection**.
5. Để tắt instance scale-in protection, chọn **Actions**, **Remove scale-in protection**. Khi được hỏi, chọn **Remove scale-in protection**.

**AWS CLI**

**Để bật scale-in protection cho một instance**

Dùng lệnh [set-instance-protection](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/set-instance-protection.html) sau để bật instance scale-in protection cho instance chỉ định.

```bash
aws autoscaling set-instance-protection --instance-ids i-5f2e8a0d --auto-scaling-group-name my-asg --protected-from-scale-in
```

**Để tắt scale-in protection cho một instance**

Dùng lệnh sau để tắt instance scale-in protection cho instance chỉ định.

```bash
aws autoscaling set-instance-protection --instance-ids i-5f2e8a0d --auto-scaling-group-name my-asg --no-protected-from-scale-in
```

> **Lưu ý**
> Hãy nhớ, instance scale-in protection không đảm bảo instance sẽ không bị terminate khi có lỗi do con người — ví dụ, nếu ai đó terminate thủ công một instance bằng Amazon EC2 console hoặc AWS CLI. Để bảo vệ instance khỏi bị terminate vô tình, bạn có thể dùng Amazon EC2 termination protection. Tuy nhiên, ngay cả khi bật termination protection và instance scale-in protection, dữ liệu lưu trên instance storage vẫn có thể mất nếu health check xác định instance unhealthy hoặc nếu chính group bị xóa vô tình. Như với mọi môi trường, best practice là sao lưu dữ liệu thường xuyên, hoặc bất cứ khi nào phù hợp với yêu cầu business continuity của bạn.

**💡 Giải thích thêm**

| Cấp | Console | CLI |
|---|---|---|
| Group | **Details** → **Advanced configurations** | `update-auto-scaling-group --[no-]new-instances-protected-from-scale-in` |
| Instance | **Instance management** → **Actions** → **Set/Remove scale-in protection** | `set-instance-protection --[no-]protected-from-scale-in` |

Dù bật cả hai lớp bảo vệ, dữ liệu trên instance storage vẫn có thể mất (health check, xóa group) → sao lưu.

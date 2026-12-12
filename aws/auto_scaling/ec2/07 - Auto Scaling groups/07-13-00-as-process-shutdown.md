# Delete your Auto Scaling infrastructure

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Delete your Auto Scaling infrastructure**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/as-process-shutdown.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Lệnh CLI, tên nút trên console giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [07-00-auto-scaling-groups.md](07-00-auto-scaling-groups.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Xóa Auto Scaling group](#1-xóa-auto-scaling-group)
2. [(Tùy chọn) Xóa launch configuration](#2-tùy-chọn-xóa-launch-configuration)
3. [(Tùy chọn) Xóa launch template](#3-tùy-chọn-xóa-launch-template)
4. [(Tùy chọn) Xóa load balancer và target group](#4-tùy-chọn-xóa-load-balancer-và-target-group)
5. [(Tùy chọn) Xóa CloudWatch alarm](#5-tùy-chọn-xóa-cloudwatch-alarm)
6. [Các trang con](#6-các-trang-con)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Để xóa hoàn toàn hạ tầng scaling, hãy hoàn tất các việc sau.

**💡 Giải thích thêm**

| Bước | Bắt buộc? |
|---|---|
| Xóa Auto Scaling group | Có |
| Xóa launch configuration | Tùy chọn |
| Xóa launch template | Tùy chọn |
| Xóa load balancer và target group | Tùy chọn |
| Xóa CloudWatch alarm | Tùy chọn |

---

## 1. Xóa Auto Scaling group

**📘 Theo docs AWS**

Khi bạn xóa một Auto Scaling group, các giá trị desired, minimum và maximum của nó được đặt về 0. Kết quả là các instance bị terminate. Xóa instance cũng xóa mọi log hoặc dữ liệu liên quan, và mọi volume trên instance. Nếu không muốn terminate một hoặc nhiều instance, bạn có thể detach chúng trước khi xóa Auto Scaling group. Nếu group có scaling policy, xóa group sẽ xóa các policy, các alarm action bên dưới, và mọi alarm không còn action liên kết nào.

**Để xóa Auto Scaling group (console)**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/), và chọn **Auto Scaling Groups** ở navigation pane.
2. Chọn check box cạnh Auto Scaling group và chọn **Actions**, **Delete**.
3. Khi được hỏi xác nhận, gõ **delete** để xác nhận xóa Auto Scaling group rồi chọn **Delete**.

   Biểu tượng loading ở cột **Name** cho biết Auto Scaling group đang được xóa. Các cột **Desired**, **Min** và **Max** hiển thị `0` instance cho Auto Scaling group. Mất vài phút để terminate instance và xóa group. Làm mới danh sách để xem trạng thái hiện tại.

**Để xóa Auto Scaling group (AWS CLI)**

Dùng lệnh [delete-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/delete-auto-scaling-group.html) sau để xóa Auto Scaling group. Thao tác này không chạy nếu group còn EC2 instance nào; nó chỉ dành cho group có 0 instance.

```bash
aws autoscaling delete-auto-scaling-group --auto-scaling-group-name my-asg
```

Nếu group còn instance hoặc có scaling activity đang diễn ra, dùng lệnh [delete-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/delete-auto-scaling-group.html) với tùy chọn `--force-delete`. Việc này cũng terminate các EC2 instance. Khi bạn xóa Auto Scaling group từ Amazon EC2 Auto Scaling console, console dùng thao tác này để terminate mọi EC2 instance và xóa group cùng lúc.

```bash
aws autoscaling delete-auto-scaling-group --auto-scaling-group-name my-asg --force-delete
```

**💡 Giải thích thêm**

| Cách xóa | Group còn instance? | Kết quả |
|---|---|---|
| CLI không `--force-delete` | Phải là 0 instance | Xóa group |
| CLI `--force-delete` | Có cũng được (hoặc đang có scaling activity) | Terminate instance + xóa group |
| Console | Có cũng được | Console dùng force delete |

- Instance bị terminate → log, dữ liệu, volume trên instance cũng mất. Muốn giữ instance → **detach** trước.
- Scaling policy của group, alarm action bên dưới, và alarm không còn action nào bị xóa cùng.

---

## 2. (Tùy chọn) Xóa launch configuration

**📘 Theo docs AWS**

Bạn có thể bỏ qua bước này để giữ launch configuration dùng sau.

**Để xóa launch configuration (console)**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
2. Ở navigation pane bên trái, dưới **Auto Scaling**, chọn **Auto Scaling Groups**.
3. Chọn **Launch configurations** gần đầu trang. Khi được hỏi xác nhận, chọn **View launch configurations** để xác nhận bạn muốn xem trang **Launch configurations**.
4. Chọn launch configuration và chọn **Actions**, **Delete launch configuration**.
5. Khi được hỏi xác nhận, chọn **Delete**.

**Để xóa launch configuration (AWS CLI)**

Dùng lệnh [delete-launch-configuration](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/delete-launch-configuration.html) sau.

```bash
aws autoscaling delete-launch-configuration --launch-configuration-name my-launch-config
```

---

## 3. (Tùy chọn) Xóa launch template

**📘 Theo docs AWS**

Bạn có thể xóa launch template hoặc chỉ một version của launch template. Khi xóa một launch template, mọi version của nó đều bị xóa.

Bạn có thể bỏ qua bước này để giữ launch template dùng sau.

**Để xóa launch template (console)**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
2. Ở navigation pane, dưới **Instances**, chọn **Launch Templates**.
3. Chọn launch template rồi làm một trong hai việc sau:
   - Chọn **Actions**, **Delete template**. Khi được hỏi xác nhận, gõ **Delete** để xác nhận xóa launch template rồi chọn **Delete**.
   - Chọn **Actions**, **Delete template version**. Chọn version cần xóa và chọn **Delete**.

**Để xóa launch template (AWS CLI)**

Dùng lệnh [delete-launch-template](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/ec2/delete-launch-template.html) sau để xóa template và mọi version của nó.

```bash
aws ec2 delete-launch-template --launch-template-id lt-068f72b72934aff71
```

Ngoài ra, bạn có thể dùng lệnh [delete-launch-template-versions](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/ec2/delete-launch-template-versions.html) để xóa một version cụ thể của launch template.

```bash
aws ec2 delete-launch-template-versions --launch-template-id lt-068f72b72934aff71 --versions 1
```

**💡 Giải thích thêm**

| Muốn xóa | Console | CLI |
|---|---|---|
| Cả template (mọi version) | **Delete template** | `aws ec2 delete-launch-template` |
| Một version | **Delete template version** | `aws ec2 delete-launch-template-versions --versions ...` |

Lệnh launch template thuộc `aws ec2`, không phải `aws autoscaling`.

---

## 4. (Tùy chọn) Xóa load balancer và target group

**📘 Theo docs AWS**

Bỏ qua bước này nếu Auto Scaling group không gắn với Elastic Load Balancing load balancer, hoặc nếu bạn muốn giữ load balancer dùng sau.

**Để xóa load balancer (console)**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
2. Ở navigation pane, dưới **Load Balancing**, chọn **Load Balancers**.
3. Chọn load balancer và chọn **Actions**, **Delete**.
4. Khi được hỏi xác nhận, chọn **Yes, Delete**.

**Để xóa target group (console)**

1. Ở navigation pane, dưới **Load Balancing**, chọn **Target Groups**.
2. Chọn target group và chọn **Actions**, **Delete**.
3. Khi được hỏi xác nhận, chọn **Yes, Delete**.

**Để xóa load balancer gắn với Auto Scaling group (AWS CLI)**

Với Application Load Balancer và Network Load Balancer, dùng các lệnh [delete-load-balancer](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/elbv2/delete-load-balancer.html) và [delete-target-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/elbv2/delete-target-group.html) sau.

```bash
aws elbv2 delete-load-balancer --load-balancer-arn my-load-balancer-arn
aws elbv2 delete-target-group --target-group-arn my-target-group-arn
```

Với Classic Load Balancer, dùng lệnh [delete-load-balancer](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/elb/delete-load-balancer.html) sau.

```bash
aws elb delete-load-balancer --load-balancer-name my-load-balancer
```

**💡 Giải thích thêm**

| Loại load balancer | Lệnh CLI |
|---|---|
| Application / Network Load Balancer | `aws elbv2 delete-load-balancer` + `aws elbv2 delete-target-group` (theo ARN) |
| Classic Load Balancer | `aws elb delete-load-balancer` (theo tên) |

---

## 5. (Tùy chọn) Xóa CloudWatch alarm

**📘 Theo docs AWS**

Để xóa các CloudWatch alarm gắn với Auto Scaling group, hoàn tất các bước sau. Ví dụ, bạn có thể có alarm gắn với step scaling policy hoặc simple scaling policy.

> **Lưu ý**
> Xóa Auto Scaling group tự động xóa các CloudWatch alarm mà Amazon EC2 Auto Scaling quản lý cho target tracking scaling policy.

Bạn có thể bỏ qua bước này nếu Auto Scaling group không gắn với CloudWatch alarm nào, hoặc nếu bạn muốn giữ alarm dùng sau.

**Để xóa CloudWatch alarm (console)**

1. Mở CloudWatch console tại [https://console.aws.amazon.com/cloudwatch/](https://console.aws.amazon.com/cloudwatch/).
2. Ở navigation pane, chọn **Alarms**.
3. Chọn các alarm và chọn **Action**, **Delete**.
4. Khi được hỏi xác nhận, chọn **Delete**.

**Để xóa CloudWatch alarm (AWS CLI)**

Dùng lệnh [delete-alarms](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/cloudwatch/delete-alarms.html). Bạn có thể xóa một hoặc nhiều alarm cùng lúc. Ví dụ, dùng lệnh sau để xóa alarm `Step-Scaling-AlarmHigh-AddCapacity` và `Step-Scaling-AlarmLow-RemoveCapacity`.

```bash
aws cloudwatch delete-alarms --alarm-name Step-Scaling-AlarmHigh-AddCapacity Step-Scaling-AlarmLow-RemoveCapacity
```

**💡 Giải thích thêm**

| Loại scaling policy | Alarm khi xóa group |
|---|---|
| Target tracking | Tự động bị xóa (do Amazon EC2 Auto Scaling quản lý) |
| Step / simple scaling (ví dụ của trang) | Có thể còn lại → xóa bằng tay nếu không cần |

---

## 6. Các trang con

- [07-13-01 — Configure deletion protection for your Amazon EC2 Auto Scaling resources](07-13-01-resource-deletion-protection.md)

# Attach a VPC Lattice target group to your Auto Scaling group

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Attach a VPC Lattice target group to your Auto Scaling group**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/attach-vpc-lattice-target-group-asg.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *VPC Lattice*, *target group*, *health check*, tên thiết lập trên console, lệnh CLI và tham số giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [11-07-00-ec2-auto-scaling-vpc-lattice.md](11-07-00-ec2-auto-scaling-vpc-lattice.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Attach VPC Lattice target group](#1-attach-vpc-lattice-target-group)
2. [Detach VPC Lattice target group](#2-detach-vpc-lattice-target-group)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Chủ đề này mô tả cách attach một VPC Lattice target group vào Auto Scaling group. Nó cũng mô tả cách bật VPC Lattice health check để Amazon EC2 Auto Scaling thay thế các instance mà VPC Lattice báo là unhealthy.

Theo mặc định, Amazon EC2 Auto Scaling chỉ thay thế các instance unhealthy hoặc không truy cập được dựa trên Amazon EC2 health check. Nếu bạn bật VPC Lattice health check, Amazon EC2 Auto Scaling có thể thay thế một instance đang chạy nếu bất kỳ VPC Lattice target group nào bạn attach vào Auto Scaling group báo nó là unhealthy. Để biết thêm thông tin, xem [Health checks for instances in an Auto Scaling group](../10%20-%20Monitor/10-01-00-ec2-auto-scaling-health-checks.md).

> **Important**
> Trước khi tiếp tục, hãy hoàn thành mọi [điều kiện tiên quyết](11-07-01-getting-started-vpc-lattice.md) trong phần trước.

---

## 1. Attach VPC Lattice target group

**📘 Theo docs AWS**

Bạn có thể attach một hoặc nhiều target group vào Auto Scaling group khi tạo hoặc cập nhật group.

**Console**

Làm theo các bước trong phần này để dùng console:
- Attach một VPC Lattice target group vào Auto Scaling group
- Bật health check cho VPC Lattice

**Attach VPC Lattice target group vào Auto Scaling group mới**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/), và chọn **Auto Scaling Groups** trong navigation pane.
2. Trên navigation bar ở đầu màn hình, chọn AWS Region nơi bạn đã tạo target group.
3. Chọn **Create Auto Scaling group**.
4. Ở bước 1 và 2, chọn các tùy chọn bạn muốn và chuyển tới **Step 3: Configure advanced options**.
5. Ở **VPC Lattice integration options**, chọn **Attach to VPC Lattice service**.
6. Dưới **Choose VPC Lattice target group**, chọn target group của bạn.
7. (Tùy chọn) Ở **Health checks**, **Additional health check types**, chọn **Turn on VPC Lattice health checks**.
8. (Tùy chọn) Ở **Health check grace period**, nhập khoảng thời gian, tính bằng giây. Khoảng thời gian này là thời gian Amazon EC2 Auto Scaling cần chờ trước khi kiểm tra health status của một instance sau khi nó vào trạng thái `InService`. Để biết thêm thông tin, xem [Set the health check grace period for an Auto Scaling group](../10%20-%20Monitor/10-01-02-health-check-grace-period.md).
9. Tiếp tục tạo Auto Scaling group. Các instance sẽ được tự động đăng ký vào VPC Lattice target group sau khi Auto Scaling group được tạo.

**Attach VPC Lattice target group vào Auto Scaling group có sẵn**

Dùng quy trình sau để attach target group của một service vào Auto Scaling group có sẵn.

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/), và chọn **Auto Scaling Groups** trong navigation pane.
2. Chọn check box bên cạnh Auto Scaling group của bạn.

   Một split pane mở ra ở cuối trang.
3. Trên tab **Details**, chọn **VPC Lattice integration options**, **Edit**.
4. Dưới **VPC Lattice integration options**, chọn **Attach to VPC Lattice service**.
5. Dưới **Choose VPC Lattice target group**, chọn target group của bạn.
6. Chọn **Update**.

Khi attach xong target group, bạn có thể tùy chọn bật các health check dùng nó.

**Bật VPC Lattice health check**

1. Trên tab **Details**, chọn **Health checks**, **Edit**.
2. Ở **Health checks**, **Additional health check types**, chọn **Turn on VPC Lattice health checks**.
3. Ở **Health check grace period**, nhập khoảng thời gian, tính bằng giây. Khoảng thời gian này là thời gian Amazon EC2 Auto Scaling cần chờ trước khi kiểm tra health status của một instance sau khi nó vào trạng thái `InService`. Để biết thêm thông tin, xem [Set the health check grace period for an Auto Scaling group](../10%20-%20Monitor/10-01-02-health-check-grace-period.md).
4. Chọn **Update**.

**AWS CLI**

Làm theo các bước trong phần này để dùng AWS CLI:
- Attach một VPC Lattice target group vào Auto Scaling group
- Bật health check cho VPC Lattice

**Attach VPC Lattice target group vào Auto Scaling group**

Dùng lệnh [create-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/create-auto-scaling-group.html) sau để tạo Auto Scaling group và đồng thời attach một VPC Lattice target group bằng cách chỉ định Amazon Resource Name (ARN) của nó.

Thay các giá trị mẫu của `--auto-scaling-group-name`, `--vpc-zone-identifier`, `--min-size` và `--max-size`. Với tùy chọn `--launch-template`, thay `my-launch-template` và `1` bằng tên và version của launch template bạn đã tạo cho các instance được đăng ký vào VPC Lattice target group. Với tùy chọn `--traffic-sources`, thay ARN mẫu bằng ARN của VPC Lattice target group.

```
aws autoscaling create-auto-scaling-group --auto-scaling-group-name my-asg \
  --launch-template LaunchTemplateName=my-launch-template,Version='1' \
  --vpc-zone-identifier "subnet-5ea0c127,subnet-6194ea3b,subnet-c934b782" \
  --min-size 1 --max-size 5 \
  --traffic-sources "Identifier=arn:aws:vpc-lattice:region:account-id:targetgroup/tg-0e2f2665eEXAMPLE"
```

Dùng lệnh [attach-traffic-sources](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/attach-traffic-sources.html) sau để attach một VPC Lattice target group vào Auto Scaling group đã được tạo.

```
aws autoscaling attach-traffic-sources --auto-scaling-group-name my-asg \
  --traffic-sources "Identifier=arn:aws:vpc-lattice:region:account-id:targetgroup/tg-0e2f2665eEXAMPLE"
```

**Bật health check cho VPC Lattice**

Nếu bạn đã cấu hình application-based health check cho **VPC Lattice** target group, bạn có thể bật các health check này. Dùng lệnh [create-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/create-auto-scaling-group.html) hoặc [update-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/update-auto-scaling-group.html) với tùy chọn `--health-check-type` và giá trị `VPC_LATTICE`. Để chỉ định grace period cho các health check mà Auto Scaling group thực hiện, thêm tùy chọn `--health-check-grace-period` và cung cấp giá trị bằng giây.

```
--health-check-type "VPC_LATTICE" --health-check-grace-period 60
```

**💡 Giải thích thêm**

| Việc | Console | AWS CLI |
|---|---|---|
| Attach khi tạo group | **Step 3** → **VPC Lattice integration options** → **Attach to VPC Lattice service** | `create-auto-scaling-group --traffic-sources "Identifier=<ARN target group>"` |
| Attach vào group có sẵn | Tab **Details** → **VPC Lattice integration options**, **Edit** | `attach-traffic-sources` |
| Bật VPC Lattice health check | Tab **Details** → **Health checks** → **Turn on VPC Lattice health checks** | `--health-check-type "VPC_LATTICE"` (+ `--health-check-grace-period`) |

---

## 2. Detach VPC Lattice target group

**📘 Theo docs AWS**

Nếu không còn cần dùng VPC Lattice, hãy dùng quy trình sau để detach target group khỏi Auto Scaling group.

**Console**

Làm theo các bước trong phần này để dùng console:
- Detach một VPC Lattice target group khỏi Auto Scaling group
- Tắt health check cho VPC Lattice

**Detach VPC Lattice target group khỏi Auto Scaling group**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/), và chọn **Auto Scaling Groups** trong navigation pane.
2. Chọn check box bên cạnh một group có sẵn.

   Một split pane mở ra ở cuối trang.
3. Trên tab **Details**, chọn **VPC Lattice integration options**, **Edit**.
4. Dưới **VPC Lattice integration options**, chọn biểu tượng xóa (X) bên cạnh target group.
5. Chọn **Update**.

Khi detach xong target group, bạn có thể tắt VPC Lattice health check.

**Tắt VPC Lattice health check**

1. Trên tab **Details**, chọn **Health checks**, **Edit**.
2. Ở **Health checks**, **Additional health check types**, bỏ chọn **Turn on VPC Lattice health checks**.
3. Chọn **Update**.

**AWS CLI**

Làm theo các bước trong phần này để dùng AWS CLI:
- Detach một VPC Lattice target group khỏi Auto Scaling group
- Tắt health check cho VPC Lattice

Dùng lệnh [detach-traffic-sources](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/detach-traffic-sources.html) để detach target group khỏi Auto Scaling group khi bạn không còn cần nó.

```
aws autoscaling detach-traffic-sources --auto-scaling-group-name my-asg \
  --traffic-sources "Identifier=arn:aws:vpc-lattice:region:account-id:targetgroup/tg-0e2f2665eEXAMPLE"
```

Để cập nhật health check trên Auto Scaling group sao cho nó không còn dùng VPC Lattice health check, dùng lệnh [update-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/update-auto-scaling-group.html). Thêm tùy chọn `--health-check-type` với giá trị `EC2`.

```
aws autoscaling update-auto-scaling-group --auto-scaling-group-name my-asg \
  --health-check-type "EC2"
```

**💡 Giải thích thêm**

| Việc | Console | AWS CLI |
|---|---|---|
| Detach | Tab **Details** → **VPC Lattice integration options** → (X) | `detach-traffic-sources` |
| Tắt VPC Lattice health check | Bỏ chọn **Turn on VPC Lattice health checks** | `update-auto-scaling-group --health-check-type "EC2"` |

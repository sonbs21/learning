# Examples for working with Elastic Load Balancing using the AWS CLI

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Examples for working with Elastic Load Balancing using the AWS CLI**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/examples-elastic-load-balancing-aws-cli.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *Traffic source*, *target group*, *load balancer*, lệnh CLI và tham số giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [11-06-00-autoscaling-load-balancer.md](11-06-00-autoscaling-load-balancer.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Attach target group hoặc Classic Load Balancer](#1-attach-target-group-hoặc-classic-load-balancer)
2. [Describe target group hoặc Classic Load Balancer](#2-describe-target-group-hoặc-classic-load-balancer)
3. [Thêm Elastic Load Balancing health check](#3-thêm-elastic-load-balancing-health-check)
4. [Thay đổi Availability Zone](#4-thay-đổi-availability-zone)
5. [Detach target group hoặc Classic Load Balancer](#5-detach-target-group-hoặc-classic-load-balancer)
6. [Gỡ Elastic Load Balancing health check](#6-gỡ-elastic-load-balancing-health-check)
7. [Lệnh legacy](#7-lệnh-legacy)
   - [7.1 Attach target group hoặc Classic Load Balancer (legacy)](#71-attach-target-group-hoặc-classic-load-balancer-legacy)
   - [7.2 Describe target group hoặc Classic Load Balancer (legacy)](#72-describe-target-group-hoặc-classic-load-balancer-legacy)
   - [7.3 Detach target group hoặc Classic Load Balancer (legacy)](#73-detach-target-group-hoặc-classic-load-balancer-legacy)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Dùng AWS Command Line Interface (AWS CLI) để attach, detach và describe load balancer và target group, thêm và gỡ Elastic Load Balancing health check, và thay đổi những Availability Zone được bật.

Chủ đề này đưa ra ví dụ về các lệnh AWS CLI thực hiện các tác vụ thường gặp cho Amazon EC2 Auto Scaling.

> **Important**
> Để xem thêm ví dụ lệnh, xem [`aws elbv2`](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/elbv2/index.html) và [`aws elb`](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/elb/index.html) trong *AWS CLI Command Reference*.

**Chủ đề**
- [Attach your target group or Classic Load Balancer](#1-attach-target-group-hoặc-classic-load-balancer)
- [Describe your target groups or Classic Load Balancers](#2-describe-target-group-hoặc-classic-load-balancer)
- [Add Elastic Load Balancing health checks](#3-thêm-elastic-load-balancing-health-check)
- [Change your Availability Zones](#4-thay-đổi-availability-zone)
- [Detach your target group or Classic Load Balancer](#5-detach-target-group-hoặc-classic-load-balancer)
- [Remove Elastic Load Balancing health checks](#6-gỡ-elastic-load-balancing-health-check)
- [Legacy commands](#7-lệnh-legacy)

---

## 1. Attach target group hoặc Classic Load Balancer

**📘 Theo docs AWS**

Dùng lệnh [create-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/create-auto-scaling-group.html) sau để tạo Auto Scaling group và đồng thời attach một target group bằng cách chỉ định Amazon Resource Name (ARN) của nó. Target group có thể gắn với Application Load Balancer, Network Load Balancer hoặc Gateway Load Balancer.

Thay các giá trị mẫu của `--auto-scaling-group-name`, `--vpc-zone-identifier`, `--min-size` và `--max-size`. Với tùy chọn `--launch-template`, thay `my-launch-template` và `1` bằng tên và version của launch template cho Auto Scaling group. Với tùy chọn `--traffic-sources`, thay ARN mẫu bằng ARN của một target group cho Application Load Balancer, Network Load Balancer hoặc Gateway Load Balancer.

```
aws autoscaling create-auto-scaling-group --auto-scaling-group-name my-asg \
  --launch-template LaunchTemplateName=my-launch-template,Version='1' \
  --vpc-zone-identifier "subnet-5ea0c127,subnet-6194ea3b,subnet-c934b782" \
  --min-size 1 --max-size 5 \
  --traffic-sources "Identifier=arn:aws:elasticloadbalancing:region:account-id:targetgroup/my-targets/12345678EXAMPLE1"
```

Dùng lệnh [attach-traffic-sources](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/attach-traffic-sources.html) để attach thêm target group vào Auto Scaling group sau khi group được tạo.

Lệnh sau thêm một target group khác vào cùng group.

```
aws autoscaling attach-traffic-sources --auto-scaling-group-name my-asg \
  --traffic-sources "Identifier=arn:aws:elasticloadbalancing:region:account-id:targetgroup/my-targets/12345678EXAMPLE2"
```

Ngoài ra, để attach một Classic Load Balancer vào group, hãy chỉ định các tùy chọn `--traffic-sources` và `--type` khi dùng **create-auto-scaling-group** hoặc **attach-traffic-sources**, như ví dụ sau. Thay `my-classic-load-balancer` bằng tên của một Classic Load Balancer. Với tùy chọn `--type`, chỉ định giá trị `elb`.

```
--traffic-sources "Identifier=my-classic-load-balancer" --type elb
```

---

## 2. Describe target group hoặc Classic Load Balancer

**📘 Theo docs AWS**

Để describe các load balancer hoặc target group đang attach vào Auto Scaling group, dùng lệnh [describe-traffic-sources](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/describe-traffic-sources.html) sau. Thay `my-asg` bằng tên group của bạn.

```
aws autoscaling describe-traffic-sources --auto-scaling-group-name my-asg
```

Ví dụ trả về ARN của các Elastic Load Balancing target group bạn đã attach vào Auto Scaling group.

```json
{
    "TrafficSources": [
        {
            "Identifier": "arn:aws:elasticloadbalancing:region:account-id:targetgroup/my-targets/12345678EXAMPLE1",
            "State": "InService",
            "Type": "elbv2"
        },
        {
            "Identifier": "arn:aws:elasticloadbalancing:region:account-id:targetgroup/my-targets/12345678EXAMPLE2",
            "State": "InService",
            "Type": "elbv2"
        }
    ]
}
```

Để biết giải thích về trường `State` trong output, xem [Verify the attachment status of your load balancer](11-06-04-load-balancer-status.md).

---

## 3. Thêm Elastic Load Balancing health check

**📘 Theo docs AWS**

Để thêm Elastic Load Balancing health check vào các health check mà Auto Scaling group thực hiện trên instance, dùng lệnh [update-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/update-auto-scaling-group.html) sau và chỉ định `ELB` làm giá trị cho tùy chọn `--health-check-type`. Thay `my-asg` bằng tên group của bạn.

```
aws autoscaling update-auto-scaling-group --auto-scaling-group-name my-asg \
  --health-check-type "ELB"
```

Instance mới thường cần một khoảng thời gian warmup ngắn trước khi có thể vượt qua health check. Nếu grace period không đủ thời gian warmup, instance có thể chưa tỏ ra sẵn sàng phục vụ traffic. Amazon EC2 Auto Scaling có thể coi các instance đó là unhealthy và thay thế chúng.

Để cập nhật health check grace period, dùng tùy chọn `--health-check-grace-period` khi dùng **update-auto-scaling-group**, như ví dụ sau. Thay 300 bằng số giây giữ instance mới ở trạng thái in service trước khi terminate chúng nếu chúng bị phát hiện là unhealthy.

```
--health-check-grace-period 300
```

Để biết thêm thông tin, xem [Health checks for instances in an Auto Scaling group](../10%20-%20Monitor/10-01-00-ec2-auto-scaling-health-checks.md).

---

## 4. Thay đổi Availability Zone

**📘 Theo docs AWS**

Việc thay đổi Availability Zone có một số giới hạn bạn cần lưu ý. Để biết thêm thông tin, xem [Add an Availability Zone](11-06-05-as-add-az-console.md).

**Thay đổi Availability Zone cho Application Load Balancer hoặc Network Load Balancer**

1. Trước khi thay đổi Availability Zone của load balancer, nên cập nhật Availability Zone của Auto Scaling group trước để xác minh rằng instance type của bạn có capacity khả dụng ở các zone được chỉ định.

   Để cập nhật Availability Zone cho Auto Scaling group, dùng lệnh [update-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/update-auto-scaling-group.html) sau. Thay các subnet ID mẫu bằng ID của các subnet ở những Availability Zone cần bật. Các subnet được chỉ định sẽ thay thế các subnet đã bật trước đó. Thay `my-asg` bằng tên group của bạn.

   ```
   aws autoscaling update-auto-scaling-group --auto-scaling-group-name my-asg \
     --vpc-zone-identifier "subnet-41767929,subnet-cb663da2,subnet-8360a9e7"
   ```

2. Dùng lệnh [describe-auto-scaling-groups](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/describe-auto-scaling-groups.html) sau để xác minh các instance ở subnet mới đã được launch. Nếu instance đã launch, bạn sẽ thấy danh sách các instance và trạng thái của chúng. Thay `my-asg` bằng tên group của bạn.

   ```
   aws autoscaling describe-auto-scaling-groups --auto-scaling-group-name my-asg
   ```

3. Dùng lệnh [set-subnets](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/elbv2/set-subnets.html) sau để chỉ định subnet cho load balancer. Thay các subnet ID mẫu bằng ID của các subnet ở những Availability Zone cần bật. Bạn chỉ có thể chỉ định một subnet cho mỗi Availability Zone. Các subnet được chỉ định sẽ thay thế các subnet đã bật trước đó. Thay `my-lb-arn` bằng ARN của load balancer.

   ```
   aws elbv2 set-subnets --load-balancer-arn my-lb-arn \
     --subnets subnet-41767929 subnet-cb663da2 subnet-8360a9e7
   ```

**Thay đổi Availability Zone cho Classic Load Balancer**

1. Trước khi thay đổi Availability Zone của load balancer, nên cập nhật Availability Zone của Auto Scaling group trước để xác minh rằng instance type của bạn có capacity khả dụng ở các zone được chỉ định.

   Để cập nhật Availability Zone cho Auto Scaling group, dùng lệnh [update-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/update-auto-scaling-group.html) sau. Thay các subnet ID mẫu bằng ID của các subnet ở những Availability Zone cần bật. Các subnet được chỉ định sẽ thay thế các subnet đã bật trước đó. Thay `my-asg` bằng tên group của bạn.

   ```
   aws autoscaling update-auto-scaling-group --auto-scaling-group-name my-asg \
     --vpc-zone-identifier "subnet-41767929,subnet-cb663da2"
   ```

2. Dùng lệnh [describe-auto-scaling-groups](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/describe-auto-scaling-groups.html) sau để xác minh các instance ở subnet mới đã được launch. Nếu instance đã launch, bạn sẽ thấy danh sách các instance và trạng thái của chúng. Thay `my-asg` bằng tên group của bạn.

   ```
   aws autoscaling describe-auto-scaling-groups --auto-scaling-group-name my-asg
   ```

3. Dùng lệnh [attach-load-balancer-to-subnets](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/elb/attach-load-balancer-to-subnets.html) sau để bật một Availability Zone mới cho Classic Load Balancer. Thay subnet ID mẫu bằng ID của subnet thuộc Availability Zone cần bật. Thay `my-lb` bằng tên load balancer của bạn.

   ```
   aws elb attach-load-balancer-to-subnets --load-balancer-name my-lb \
     --subnets subnet-cb663da2
   ```

   Để tắt một Availability Zone, dùng lệnh [detach-load-balancer-from-subnets](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/elb/detach-load-balancer-from-subnets.html) sau. Thay subnet ID mẫu bằng ID của subnet thuộc Availability Zone cần tắt. Thay `my-lb` bằng tên load balancer của bạn.

   ```
   aws elb detach-load-balancer-from-subnets --load-balancer-name my-lb \
     --subnets subnet-8360a9e7
   ```

**💡 Giải thích thêm**

| Bước | ALB / NLB | Classic Load Balancer |
|---|---|---|
| 1. Đổi AZ của group (thay toàn bộ danh sách subnet) | `update-auto-scaling-group --vpc-zone-identifier` | `update-auto-scaling-group --vpc-zone-identifier` |
| 2. Xác minh instance đã launch | `describe-auto-scaling-groups` | `describe-auto-scaling-groups` |
| 3. Đổi AZ của load balancer | `aws elbv2 set-subnets` (thay toàn bộ, 1 subnet/AZ) | `aws elb attach-load-balancer-to-subnets` / `detach-load-balancer-from-subnets` (thêm / bớt từng subnet) |

---

## 5. Detach target group hoặc Classic Load Balancer

**📘 Theo docs AWS**

Lệnh [detach-traffic-sources](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/detach-traffic-sources.html) sau detach một target group khỏi Auto Scaling group khi bạn không còn cần nó.

Với tùy chọn `--auto-scaling-group-name`, thay `my-asg` bằng tên group của bạn. Với tùy chọn `--traffic-sources`, thay ARN mẫu bằng ARN của một target group cho Application Load Balancer, Network Load Balancer hoặc Gateway Load Balancer.

```
aws autoscaling detach-traffic-sources --auto-scaling-group-name my-asg \
  --traffic-sources "Identifier=arn:aws:elasticloadbalancing:region:account-id:targetgroup/my-targets/1234567890123456"
```

Để detach một Classic Load Balancer khỏi group, chỉ định các tùy chọn `--traffic-sources` và `--type`, như ví dụ sau. Thay `my-classic-load-balancer` bằng tên của một Classic Load Balancer. Với tùy chọn `--type`, chỉ định giá trị `elb`.

```
--traffic-sources "Identifier=my-classic-load-balancer" --type elb
```

---

## 6. Gỡ Elastic Load Balancing health check

**📘 Theo docs AWS**

Để gỡ Elastic Load Balancing health check khỏi Auto Scaling group, dùng lệnh [update-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/update-auto-scaling-group.html) sau và chỉ định `EC2` làm giá trị cho tùy chọn `--health-check-type`. Thay `my-asg` bằng tên group của bạn.

```
aws autoscaling update-auto-scaling-group --auto-scaling-group-name my-asg \
  --health-check-type "EC2"
```

Để biết thêm thông tin, xem [Health checks for instances in an Auto Scaling group](../10%20-%20Monitor/10-01-00-ec2-auto-scaling-health-checks.md).

---

## 7. Lệnh legacy

**📘 Theo docs AWS**

Các ví dụ sau cho thấy cách dùng các lệnh CLI legacy để attach, detach và describe load balancer và target group. Chúng được giữ lại trong tài liệu này làm tham khảo cho khách hàng muốn dùng. Chúng tôi tiếp tục hỗ trợ các lệnh CLI legacy, nhưng khuyến nghị bạn dùng các lệnh CLI "traffic sources" mới, vốn có thể attach và detach nhiều loại traffic source. Bạn có thể dùng cả lệnh CLI legacy lẫn lệnh CLI "traffic sources" trên cùng một Auto Scaling group.

### 7.1 Attach target group hoặc Classic Load Balancer (legacy)

**📘 Theo docs AWS**

**Attach target group**
Lệnh [create-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/create-auto-scaling-group.html) sau tạo một Auto Scaling group có attach một target group. Chỉ định Amazon Resource Name (ARN) của một target group cho Application Load Balancer, Network Load Balancer hoặc Gateway Load Balancer.

```
aws autoscaling create-auto-scaling-group --auto-scaling-group-name my-asg \
  --launch-template LaunchTemplateName=my-launch-template,Version='1' \
  --vpc-zone-identifier "subnet-5ea0c127,subnet-6194ea3b,subnet-c934b782" \
  --target-group-arns "arn:aws:elasticloadbalancing:region:account-id:targetgroup/my-targets/1234567890123456" \
  --min-size 1 --max-size 5
```

Lệnh [attach-load-balancer-target-groups](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/attach-load-balancer-target-groups.html) sau attach một target group vào Auto Scaling group có sẵn.

```
aws autoscaling attach-load-balancer-target-groups --auto-scaling-group-name my-asg \
  --target-group-arns "arn:aws:elasticloadbalancing:region:account-id:targetgroup/my-targets/1234567890123456"
```

**Attach Classic Load Balancer**
Lệnh [create-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/create-auto-scaling-group.html) sau tạo một Auto Scaling group có attach một Classic Load Balancer.

```
aws autoscaling create-auto-scaling-group --auto-scaling-group-name my-asg \
  --launch-configuration-name my-launch-config \
  --vpc-zone-identifier "subnet-5ea0c127,subnet-6194ea3b,subnet-c934b782" \
  --load-balancer-names "my-load-balancer" \
  --min-size 1 --max-size 5
```

Lệnh [attach-load-balancers](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/attach-load-balancers.html) sau attach Classic Load Balancer được chỉ định vào Auto Scaling group có sẵn.

```
aws autoscaling attach-load-balancers --auto-scaling-group-name my-asg \
  --load-balancer-names my-lb
```

### 7.2 Describe target group hoặc Classic Load Balancer (legacy)

**📘 Theo docs AWS**

**Describe target group**
Để describe các target group gắn với một Auto Scaling group, dùng lệnh [describe-load-balancer-target-groups](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/describe-load-balancer-target-groups.html). Ví dụ sau liệt kê các target group của my-asg.

```
aws autoscaling describe-load-balancer-target-groups --auto-scaling-group-name my-asg
```

**Describe Classic Load Balancer**
Để describe các Classic Load Balancer gắn với một Auto Scaling group, dùng lệnh [describe-load-balancers](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/describe-load-balancers.html). Ví dụ sau liệt kê các Classic Load Balancer của my-asg.

```
aws autoscaling describe-load-balancers --auto-scaling-group-name my-asg
```

### 7.3 Detach target group hoặc Classic Load Balancer (legacy)

**📘 Theo docs AWS**

**Detach target group**
Lệnh [detach-load-balancer-target-groups](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/detach-load-balancer-target-groups.html) sau detach một target group khỏi Auto Scaling group khi bạn không còn cần nó.

```
aws autoscaling detach-load-balancer-target-groups --auto-scaling-group-name my-asg \
  --target-group-arns "arn:aws:elasticloadbalancing:region:account-id:targetgroup/my-targets/1234567890123456"
```

**Detach Classic Load Balancer**
Lệnh [detach-load-balancers](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/detach-load-balancers.html) sau detach một Classic Load Balancer khỏi Auto Scaling group khi bạn không còn cần nó.

```
aws autoscaling detach-load-balancers --auto-scaling-group-name my-asg \
  --load-balancer-names my-lb
```

**💡 Giải thích thêm**

Bảng đối chiếu lệnh "traffic sources" (khuyến nghị) và lệnh legacy trên trang này:

| Việc | Traffic sources | Legacy – target group | Legacy – Classic Load Balancer |
|---|---|---|---|
| Attach khi tạo group | `create-auto-scaling-group --traffic-sources` (CLB thêm `--type elb`) | `create-auto-scaling-group --target-group-arns` | `create-auto-scaling-group --load-balancer-names` |
| Attach vào group có sẵn | `attach-traffic-sources` | `attach-load-balancer-target-groups` | `attach-load-balancers` |
| Describe | `describe-traffic-sources` | `describe-load-balancer-target-groups` | `describe-load-balancers` |
| Detach | `detach-traffic-sources` | `detach-load-balancer-target-groups` | `detach-load-balancers` |

| Health check | `--health-check-type` |
|---|---|
| Thêm ELB health check | `ELB` |
| Gỡ ELB health check (chỉ còn EC2) | `EC2` |

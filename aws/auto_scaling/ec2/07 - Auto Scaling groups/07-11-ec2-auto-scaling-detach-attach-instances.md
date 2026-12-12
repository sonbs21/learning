# Detach or attach instances from your Auto Scaling group

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Detach or attach instances from your Auto Scaling group**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/ec2-auto-scaling-detach-attach-instances.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *Detach* (tách ra), *attach* (gắn vào), lệnh CLI, tham số và output JSON giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [07-00-auto-scaling-groups.md](07-00-auto-scaling-groups.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Lưu ý khi detach instance](#1-lưu-ý-khi-detach-instance)
2. [Lưu ý khi attach instance](#2-lưu-ý-khi-attach-instance)
3. [Chuyển instance sang group khác bằng detach và attach](#3-chuyển-instance-sang-group-khác-bằng-detach-và-attach)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể detach instance khỏi Auto Scaling group. Sau khi bị detach, instance đó trở nên độc lập và có thể được quản lý riêng hoặc được attach vào một Auto Scaling group khác, tách biệt khỏi group ban đầu mà nó thuộc về. Điều này có thể hữu ích, ví dụ, khi bạn muốn kiểm thử bằng các instance hiện có đang chạy ứng dụng của bạn.

Chủ đề này hướng dẫn cách detach và attach instance. Khi attach instance, bạn cũng có thể dùng một instance hiện có thay vì instance đã detach.

Thay vì detach rồi attach lại một instance vào **cùng** group, AWS khuyến nghị dùng quy trình standby để tạm thời gỡ instance khỏi group. Để biết thêm, xem [Temporarily remove instances from your Auto Scaling group](07-12-as-enter-exit-standby.md).

**💡 Giải thích thêm**

| Muốn làm gì | Dùng |
|---|---|
| Đưa instance ra khỏi group, quản lý riêng hoặc chuyển sang group **khác** | Detach (+ attach vào group khác) |
| Tạm gỡ instance rồi đưa lại **cùng** group | Standby (khuyến nghị) |
| Đưa một instance có sẵn (không từ group nào) vào group | Attach |

---

## 1. Lưu ý khi detach instance

**📘 Theo docs AWS**

Khi detach instance, hãy nhớ các điểm sau:

- Bạn có thể detach instance khi nó ở trạng thái `InService` hoặc `Standby`, hoặc ở một trạng thái retained. Instance ở trạng thái retained chỉ có thể bị detach nếu bạn không giảm desired capacity (đặt `ShouldDecrementDesiredCapacity` là `false`).
- Nếu bạn detach instance đang ở trạng thái `Standby`, hãy cẩn trọng. Việc đưa flag `ShouldDecrementDesiredCapacity` vào lời gọi API khi cố detach instance sau khi đã đưa chúng vào trạng thái `Standby` có thể khiến các instance khác bị terminate ngoài dự kiến.
- Sau khi bạn detach một instance, nó vẫn tiếp tục chạy và phát sinh chi phí. Để tránh chi phí không cần thiết, hãy đảm bảo attach lại hoặc terminate các instance đã detach khi không còn cần.
- Bạn có thể chọn giảm desired capacity đúng bằng số instance đang detach. Nếu bạn chọn không giảm capacity, Amazon EC2 Auto Scaling launch instance mới để thay các instance đã detach nhằm duy trì desired capacity.
- Nếu số instance bạn đang detach làm Auto Scaling group xuống dưới minimum capacity, bạn phải giảm minimum capacity.
- Nếu bạn detach nhiều instance từ cùng một Availability Zone mà không giảm desired capacity, group sẽ tự rebalance trừ khi bạn tạm dừng (suspend) process `AZRebalance`. Để biết thêm, xem [Suspend and resume Amazon EC2 Auto Scaling processes](../08%20-%20Scale%20your%20group/08-09-00-as-suspend-resume-processes.md).
- Nếu bạn detach một instance khỏi Auto Scaling group có gắn load balancer target group hoặc Classic Load Balancer, instance bị deregister khỏi load balancer. Nếu connection draining (deregistration delay) được bật cho load balancer, Amazon EC2 Auto Scaling chờ các request đang xử lý hoàn tất.

**💡 Giải thích thêm**

| Điểm | Ý chính |
|---|---|
| Trạng thái được detach | `InService`, `Standby`, retained (retained: chỉ khi `ShouldDecrementDesiredCapacity=false`) |
| Detach từ `Standby` | Cẩn thận với `ShouldDecrementDesiredCapacity`: có thể khiến instance khác bị terminate |
| Chi phí | Instance detach **vẫn chạy và tính tiền** |
| Giảm desired capacity? | Có → không thay thế. Không → launch instance mới thay |
| Min capacity | Detach làm group dưới min → phải giảm min |
| Nhiều instance cùng AZ, không giảm desired | Group tự rebalance (trừ khi suspend `AZRebalance`) |
| Load balancer | Instance bị deregister; có deregistration delay thì chờ request đang xử lý |

---

## 2. Lưu ý khi attach instance

**📘 Theo docs AWS**

Lưu ý những điều sau khi attach instance:

- Amazon EC2 Auto Scaling đối xử với instance được attach giống như instance do chính group launch. Điều này nghĩa là instance được attach có thể bị terminate trong sự kiện scale in nếu chúng được chọn. Các quyền mà service-linked role AWSServiceRoleForAutoScaling cấp cho phép Amazon EC2 Auto Scaling làm việc này.
- Khi bạn attach instance, desired capacity của group tăng thêm đúng bằng số instance được attach. Nếu desired capacity sau khi thêm instance mới vượt quá maximum size của group, yêu cầu attach thêm instance thất bại.
- Nếu bạn thêm instance vào group khiến phân bố giữa các Availability Zone không đều, Amazon EC2 Auto Scaling rebalance group để thiết lập lại phân bố đều, trừ khi bạn suspend process `AZRebalance`. Để biết thêm, xem [Suspend and resume Amazon EC2 Auto Scaling processes](../08%20-%20Scale%20your%20group/08-09-00-as-suspend-resume-processes.md).
- Nếu bạn attach một instance vào Auto Scaling group có gắn load balancer target group hoặc Classic Load Balancer, instance được register với load balancer.

Để được attach, instance phải đáp ứng các tiêu chí sau:

- Instance ở trạng thái `running` trong Amazon EC2.
- AMI dùng để launch instance phải vẫn còn tồn tại.
- Instance không là thành viên của Auto Scaling group khác.
- Instance được launch vào một trong các Availability Zone định nghĩa trong Auto Scaling group.
- Nếu Auto Scaling group có gắn load balancer target group hoặc Classic Load Balancer, instance và load balancer phải cùng một VPC.

**💡 Giải thích thêm**

- Instance được attach = instance của group: có thể bị chọn để terminate khi scale in.
- Desired capacity **tự tăng** theo số instance attach; vượt max → attach thất bại.

Checklist điều kiện attach:

```
[ ] EC2 state = running
[ ] AMI gốc vẫn còn
[ ] chưa thuộc Auto Scaling group nào khác
[ ] nằm trong một AZ của group
[ ] (nếu group có load balancer) cùng VPC với load balancer
```

---

## 3. Chuyển instance sang group khác bằng detach và attach

**📘 Theo docs AWS**

Dùng một trong các quy trình sau để detach instance khỏi Auto Scaling group và attach nó vào một Auto Scaling group khác.

Để tạo Auto Scaling group mới từ một instance đã detach, xem [Create an Auto Scaling group from existing instance using the AWS CLI](07-02-02-create-asg-from-instance.md) (không khuyến nghị, cách này tạo launch configuration).

### 3.1 Console

**📘 Theo docs AWS**

**Để detach instance khỏi Auto Scaling group**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/), và chọn **Auto Scaling Groups** ở navigation pane.
2. Chọn check box cạnh Auto Scaling group.

   Một split pane mở ra ở cuối trang.
3. Trên tab **Instance management**, ở **Instances**, chọn một instance và chọn **Actions**, **Detach**.
4. Trong hộp thoại **Detach instance**, giữ check box **Replace instance** được chọn để launch instance thay thế. Bỏ chọn check box để giảm desired capacity.
5. Khi được hỏi xác nhận, gõ **detach** để xác nhận gỡ instance khỏi Auto Scaling group, rồi chọn **Detach instance**.

Giờ bạn có thể attach instance vào một Auto Scaling group khác.

**Để attach instance vào Auto Scaling group**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
2. (Tùy chọn) Ở navigation pane, dưới **Auto Scaling**, chọn **Auto Scaling Groups**. Chọn Auto Scaling group và xác minh maximum size của group đủ lớn để thêm một instance nữa. Nếu không, trên tab **Details**, tăng maximum capacity.
3. Ở navigation pane, dưới **Instances**, chọn **Instances**, rồi chọn một instance.
4. Chọn **Actions**, **Instance settings**, **Attach to Auto Scaling Group**.
5. Trên trang **Attach to Auto Scaling group**, ở **Auto Scaling Group**, chọn Auto Scaling group, rồi chọn **Attach**.
6. Nếu instance không đáp ứng tiêu chí, bạn nhận thông báo lỗi kèm chi tiết. Ví dụ, instance có thể không cùng Availability Zone với Auto Scaling group. Chọn **Close** và thử lại với một Auto Scaling group đáp ứng tiêu chí.

**💡 Giải thích thêm**

Check box **Replace instance** trong hộp thoại detach:

| Check box | Kết quả |
|---|---|
| Giữ chọn | Launch instance thay thế (desired capacity giữ nguyên) |
| Bỏ chọn | Giảm desired capacity |

Attach làm từ trang **Instances** của EC2 (không phải từ trang Auto Scaling group): **Actions** → **Instance settings** → **Attach to Auto Scaling Group**.

### 3.2 AWS CLI

**📘 Theo docs AWS**

Để detach và attach instance, dùng các lệnh mẫu sau. Thay mỗi giá trị mẫu bằng thông tin của bạn.

**Để detach instance khỏi Auto Scaling group**

1. Để mô tả các instance hiện tại, dùng lệnh [describe-auto-scaling-instances](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/describe-auto-scaling-instances.html) sau.

   ```bash
   aws autoscaling describe-auto-scaling-instances \
     --query 'AutoScalingInstances[?AutoScalingGroupName==`my-asg`]'
   ```

   Ví dụ sau cho thấy output khi bạn chạy lệnh này.

   Ghi lại ID của instance bạn định gỡ khỏi group. Bạn cần ID này ở bước kế tiếp.

   ```json
   {
       "AutoScalingInstances": [
           {
               "ProtectedFromScaleIn": false,
               "AvailabilityZone": "us-west-2a",
               "LaunchTemplate": {
                   "LaunchTemplateName": "my-launch-template",
                   "Version": "1",
                   "LaunchTemplateId": "lt-050555ad16a3f9c7f"
               },
               "InstanceId": "i-05b4f7d5be44822a6",
               "InstanceType": "t3.micro",
               "AutoScalingGroupName": "my-asg",
               "HealthStatus": "HEALTHY",
               "LifecycleState": "InService"
           },
           {
               "ProtectedFromScaleIn": false,
               "AvailabilityZone": "us-west-2a",
               "LaunchTemplate": {
                   "LaunchTemplateName": "my-launch-template",
                   "Version": "1",
                   "LaunchTemplateId": "lt-050555ad16a3f9c7f"
               },
               "InstanceId": "i-0c20ac468fa3049e8",
               "InstanceType": "t3.micro",
               "AutoScalingGroupName": "my-asg",
               "HealthStatus": "HEALTHY",
               "LifecycleState": "InService"
           },
           {
               "ProtectedFromScaleIn": false,
               "AvailabilityZone": "us-west-2a",
               "LaunchTemplate": {
                   "LaunchTemplateName": "my-launch-template",
                   "Version": "1",
                   "LaunchTemplateId": "lt-050555ad16a3f9c7f"
               },
               "InstanceId": "i-0787762faf1c28619",
               "InstanceType": "t3.micro",
               "AutoScalingGroupName": "my-asg",
               "HealthStatus": "HEALTHY",
               "LifecycleState": "InService"
           },
           {
               "ProtectedFromScaleIn": false,
               "AvailabilityZone": "us-west-2a",
               "LaunchTemplate": {
                   "LaunchTemplateName": "my-launch-template",
                   "Version": "1",
                   "LaunchTemplateId": "lt-050555ad16a3f9c7f"
               },
               "InstanceId": "i-0f280a4c58d319a8a",
               "InstanceType": "t3.micro",
               "AutoScalingGroupName": "my-asg",
               "HealthStatus": "HEALTHY",
               "LifecycleState": "InService"
           }
       ]
   }
   ```
2. Để detach instance mà không giảm desired capacity, dùng lệnh [detach-instances](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/detach-instances.html) sau.

   ```bash
   aws autoscaling detach-instances --instance-ids i-05b4f7d5be44822a6 \
     --auto-scaling-group-name my-asg
   ```

   Để detach instance và giảm desired capacity, thêm tùy chọn `--should-decrement-desired-capacity`.

   ```bash
   aws autoscaling detach-instances --instance-ids i-05b4f7d5be44822a6 \
     --auto-scaling-group-name my-asg --should-decrement-desired-capacity
   ```

Giờ bạn có thể attach instance vào một Auto Scaling group khác.

**Để attach instance vào Auto Scaling group**

1. Để attach instance vào một Auto Scaling group khác, dùng lệnh [attach-instances](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/attach-instances.html) sau.

   ```bash
   aws autoscaling attach-instances --instance-ids i-05b4f7d5be44822a6 --auto-scaling-group-name my-asg-for-testing
   ```
2. Để xác minh kích thước Auto Scaling group sau khi attach instance, dùng lệnh [describe-auto-scaling-groups](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/describe-auto-scaling-groups.html) sau.

   ```bash
   aws autoscaling describe-auto-scaling-groups --auto-scaling-group-names my-asg-for-testing
   ```

   Response mẫu sau cho thấy group có hai instance đang chạy, một trong số đó là instance bạn đã attach.

   ```json
   {
       "AutoScalingGroups": [
           {
               "AutoScalingGroupName": "my-asg-for-testing",
               "AutoScalingGroupARN": "arn",
               "LaunchTemplate": {
                   "LaunchTemplateName": "my-launch-template",
                   "Version": "2",
                   "LaunchTemplateId": "lt-050555ad16a3f9c7f"
               },
               "MinSize": 1,
               "MaxSize": 5,
               "DesiredCapacity": 2,
               ...
               "Instances": [
                   {
                       "ProtectedFromScaleIn": false,
                       "AvailabilityZone": "us-west-2a",
                       "LaunchTemplate": {
                           "LaunchTemplateName": "my-launch-template",
                           "Version": "1",
                           "LaunchTemplateId": "lt-050555ad16a3f9c7f"
                       },
                       "InstanceId": "i-05b4f7d5be44822a6",
                       "InstanceType": "t3.micro",
                       "HealthStatus": "Healthy",
                       "LifecycleState": "InService"
                   },
                   {
                       "ProtectedFromScaleIn": false,
                       "AvailabilityZone": "us-west-2a",
                       "LaunchTemplate": {
                           "LaunchTemplateName": "my-launch-template",
                           "Version": "2",
                           "LaunchTemplateId": "lt-050555ad16a3f9c7f"
                       },
                       "InstanceId": "i-00dcdfffdf5175890",
                       "InstanceType": "t3.micro",
                       "HealthStatus": "Healthy",
                       "LifecycleState": "InService"
                   }
               ],
               ...
           }
       ]
   }
   ```

**💡 Giải thích thêm**

Luồng CLI của trang:

```
describe-auto-scaling-instances      → lấy instance ID (ví dụ i-05b4f7d5be44822a6)
detach-instances [--should-decrement-desired-capacity]   → khỏi my-asg
attach-instances                     → vào my-asg-for-testing
describe-auto-scaling-groups         → kiểm tra: DesiredCapacity 2, instance vừa attach có trong "Instances"
```

Trong output ví dụ, instance attach vào (`i-05b4f7d5be44822a6`) vẫn mang launch template `Version` `1`, còn instance kia của group mang `Version` `2`.

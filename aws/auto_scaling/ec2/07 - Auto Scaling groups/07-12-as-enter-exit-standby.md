# Temporarily remove instances from your Auto Scaling group

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Temporarily remove instances from your Auto Scaling group**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/as-enter-exit-standby.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Trạng thái `Standby`, `InService`, lệnh CLI và output JSON giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [07-00-auto-scaling-groups.md](07-00-auto-scaling-groups.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Trạng thái standby hoạt động thế nào](#1-trạng-thái-standby-hoạt-động-thế-nào)
2. [Lưu ý](#2-lưu-ý)
3. [Health status của instance ở trạng thái standby](#3-health-status-của-instance-ở-trạng-thái-standby)
4. [Tạm gỡ instance bằng cách đặt sang standby](#4-tạm-gỡ-instance-bằng-cách-đặt-sang-standby)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể đưa một instance đang ở trạng thái `InService` sang trạng thái `Standby`, cập nhật hoặc xử lý sự cố instance, rồi đưa instance trở lại phục vụ. Instance ở standby vẫn là một phần của Auto Scaling group, nhưng không chủ động xử lý traffic từ load balancer.

Tính năng này giúp bạn stop và start instance hoặc reboot chúng mà không phải lo Amazon EC2 Auto Scaling terminate instance trong quá trình health check hoặc trong sự kiện scale in.

Ví dụ, bạn có thể đổi Amazon Machine Image (AMI) của Auto Scaling group bất cứ lúc nào bằng cách đổi launch template hoặc launch configuration. Mọi instance mà Auto Scaling group launch sau đó dùng AMI này. Tuy nhiên, Auto Scaling group không cập nhật các instance đang phục vụ. Bạn có thể terminate các instance này và để Amazon EC2 Auto Scaling thay chúng, hoặc dùng tính năng instance refresh để terminate và thay instance. Hoặc, bạn có thể đưa instance sang standby, cập nhật phần mềm, rồi đưa instance trở lại phục vụ.

Detach instance khỏi Auto Scaling group tương tự như đưa instance sang standby. Detach instance có thể hữu ích nếu bạn muốn attach chúng vào group khác, hoặc quản lý instance như EC2 instance độc lập và có thể terminate chúng. Để biết thêm, xem [Detach or attach instances from your Auto Scaling group](07-11-ec2-auto-scaling-detach-attach-instances.md).

**💡 Giải thích thêm**

| | Standby | Detach |
|---|---|---|
| Còn thuộc group? | **Có** | Không |
| Nhận traffic load balancer? | Không | Không |
| Dùng khi | Tạm sửa/cập nhật/reboot rồi đưa lại cùng group | Chuyển sang group khác hoặc quản lý riêng / terminate |

Ba cách cập nhật instance đang phục vụ sau khi đổi AMI, theo ví dụ của trang: terminate để Auto Scaling thay, instance refresh, hoặc standby → cập nhật → đưa lại phục vụ.

---

## 1. Trạng thái standby hoạt động thế nào

**📘 Theo docs AWS**

Trạng thái standby hoạt động như sau để giúp bạn tạm gỡ instance khỏi Auto Scaling group:

1. Bạn đưa instance vào trạng thái standby. Instance ở trạng thái này cho tới khi bạn thoát trạng thái standby.
2. Nếu Auto Scaling group có gắn load balancer target group hoặc Classic Load Balancer, instance bị deregister khỏi load balancer. Nếu connection draining được bật cho load balancer, Elastic Load Balancing mặc định chờ 300 giây trước khi hoàn tất việc deregister, giúp các request đang xử lý hoàn tất.
3. Bạn có thể cập nhật hoặc xử lý sự cố instance.
4. Bạn đưa instance trở lại phục vụ bằng cách thoát trạng thái standby.
5. Nếu Auto Scaling group có gắn load balancer target group hoặc Classic Load Balancer, instance được register với load balancer.

Để biết thêm về vòng đời của instance trong Auto Scaling group, xem [Amazon EC2 Auto Scaling instance lifecycle](../01%20-%20What%20is%20Amazon%20EC2%20Auto%20Scaling/01-02-instance-lifecycle.md).

**💡 Giải thích thêm**

```
InService ──enter standby──► Standby ──exit standby──► InService
             (deregister khỏi LB,      (sửa/cập nhật)     (register lại với LB)
              draining mặc định 300s)
```

---

## 2. Lưu ý

**📘 Theo docs AWS**

Sau đây là các lưu ý khi đưa instance vào và ra khỏi trạng thái standby:

- Khi đưa instance sang standby, bạn có thể giảm desired capacity qua thao tác này, hoặc giữ nguyên giá trị.
  - Nếu bạn chọn không giảm desired capacity của Auto Scaling group, Amazon EC2 Auto Scaling launch một instance để thay cho instance ở standby. Mục đích là giúp bạn duy trì capacity cho ứng dụng trong khi một hoặc nhiều instance ở standby.
  - Nếu bạn chọn giảm desired capacity của Auto Scaling group, việc này ngăn launch instance thay cho instance ở standby.
- Sau khi bạn đưa instance trở lại phục vụ, desired capacity được tăng lên để phản ánh số instance trong Auto Scaling group.
- Để tăng (và giảm), desired capacity mới phải nằm giữa minimum và maximum size của group. Nếu không, thao tác thất bại.
- Nếu bất cứ lúc nào sau khi đưa instance sang standby, hoặc đưa instance trở lại phục vụ bằng cách thoát standby, Auto Scaling group được phát hiện không cân bằng giữa các Availability Zone, Amazon EC2 Auto Scaling bù lại bằng cách rebalance các Availability Zone, trừ khi bạn suspend process `AZRebalance`. Để biết thêm, xem [Suspend and resume Amazon EC2 Auto Scaling processes](../08%20-%20Scale%20your%20group/08-09-00-as-suspend-resume-processes.md).
- Bạn bị tính tiền cho instance ở trạng thái standby.

**💡 Giải thích thêm**

| Khi vào standby | Kết quả |
|---|---|
| Không giảm desired capacity | Launch instance thay thế (giữ capacity cho ứng dụng) |
| Giảm desired capacity | Không launch instance thay thế |

- Khi ra khỏi standby: desired capacity **tăng** lại.
- Desired capacity mới (cả lúc giảm lẫn lúc tăng) phải nằm trong [min, max], nếu không thao tác thất bại.
- Instance standby **vẫn tính tiền**.

---

## 3. Health status của instance ở trạng thái standby

**📘 Theo docs AWS**

Amazon EC2 Auto Scaling không thực hiện health check trên instance ở trạng thái standby. Trong khi instance ở trạng thái standby, health status của nó phản ánh trạng thái nó có trước khi bạn đưa nó sang standby. Amazon EC2 Auto Scaling không health check instance cho tới khi bạn đưa nó trở lại phục vụ.

Ví dụ, nếu bạn đưa một instance healthy sang standby rồi terminate nó, Amazon EC2 Auto Scaling tiếp tục báo instance là healthy. Nếu bạn cố đưa một instance đã bị terminate khi đang ở standby trở lại phục vụ, Amazon EC2 Auto Scaling thực hiện health check trên instance, xác định nó đang terminate và unhealthy, và launch một instance thay thế. Để biết thêm, xem [Health checks for instances in an Auto Scaling group](../10%20-%20Monitor/10-01-00-ec2-auto-scaling-health-checks.md).

**💡 Giải thích thêm**

Ví dụ của trang theo từng bước:

```
instance healthy → vào standby → bạn terminate nó
   → Auto Scaling VẪN báo healthy (không health check khi standby)
bạn exit standby
   → health check chạy → phát hiện terminating/unhealthy → launch instance thay thế
```

---

## 4. Tạm gỡ instance bằng cách đặt sang standby

**📘 Theo docs AWS**

Dùng một trong các quy trình sau để tạm đưa instance ra khỏi phục vụ bằng cách đặt nó vào trạng thái standby.

### 4.1 Console

**📘 Theo docs AWS**

**Để tạm gỡ một instance**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/), và chọn **Auto Scaling Groups** ở navigation pane.
2. Chọn check box cạnh Auto Scaling group.

   Một split pane mở ra ở cuối trang.
3. Trên tab **Instance management**, ở **Instances**, chọn một instance.
4. Chọn **Actions**, **Set to Standby**.
5. Trong hộp thoại **Set to Standby**, giữ check box **Replace instance** được chọn để launch instance thay thế. Bỏ chọn check box để giảm desired capacity.
6. Khi được hỏi xác nhận, gõ **standby** để xác nhận đưa instance vào trạng thái `Standby`, rồi chọn **Set to Standby**.
7. Bạn có thể cập nhật hoặc xử lý sự cố instance khi cần. Khi xong, tiếp tục bước kế tiếp để đưa instance trở lại phục vụ.
8. Chọn instance, chọn **Actions**, **Set to InService**. Trong hộp thoại **Set to InService**, chọn **Set to InService**.

### 4.2 AWS CLI

**📘 Theo docs AWS**

Để tạm gỡ instance khỏi Auto Scaling group, dùng các lệnh mẫu sau. Thay mỗi giá trị mẫu bằng thông tin của bạn.

**Để tạm gỡ một instance**

1. Dùng lệnh [describe-auto-scaling-instances](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/describe-auto-scaling-instances.html) sau để xác định instance cần cập nhật.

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
               "InstanceId": "t3.micro",
               "AutoScalingGroupName": "my-asg",
               "HealthStatus": "HEALTHY",
               "LifecycleState": "InService"
           },
          ...
       ]
   }
   ```
2. Đưa instance sang trạng thái `Standby` bằng lệnh [enter-standby](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/enter-standby.html) sau. Tùy chọn `--should-decrement-desired-capacity` giảm desired capacity để Auto Scaling group không launch instance thay thế.

   ```bash
   aws autoscaling enter-standby --instance-ids i-05b4f7d5be44822a6 \
     --auto-scaling-group-name my-asg --should-decrement-desired-capacity
   ```

   Sau đây là response mẫu.

   ```json
   {
       "Activities": [
           {
               "ActivityId": "3b1839fe-24b0-40d9-80ae-bcd883c2be32",
               "AutoScalingGroupName": "my-asg",
               "Description": "Moving EC2 instance to Standby: i-05b4f7d5be44822a6",
               "Cause": "At 2023-12-15T21:31:26Z instance i-05b4f7d5be44822a6 was moved to standby 
                 in response to a user request, shrinking the capacity from 4 to 3.",
               "StartTime": "2023-12-15T21:31:26.150Z",
               "StatusCode": "InProgress",
               "Progress": 50,
               "Details": "{\"Subnet ID\":\"subnet-c934b782\",\"Availability Zone\":\"us-west-2a\"}"
           }
       ]
   }
   ```
3. (Tùy chọn) Xác minh instance ở `Standby` bằng lệnh [describe-auto-scaling-instances](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/describe-auto-scaling-instances.html) sau.

   ```bash
   aws autoscaling describe-auto-scaling-instances --instance-ids i-05b4f7d5be44822a6
   ```

   Sau đây là response mẫu. Để ý trạng thái của instance giờ là `Standby`.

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
               "LifecycleState": "Standby"
           },
          ...
       ]
   }
   ```
4. Bạn có thể cập nhật hoặc xử lý sự cố instance khi cần. Khi xong, tiếp tục bước kế tiếp để đưa instance trở lại phục vụ.
5. Đưa instance trở lại phục vụ bằng lệnh [exit-standby](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/exit-standby.html) sau.

   ```bash
   aws autoscaling exit-standby --instance-ids i-05b4f7d5be44822a6 --auto-scaling-group-name my-asg
   ```

   Sau đây là response mẫu.

   ```json
   {
       "Activities": [
           {
               "ActivityId": "db12b166-cdcc-4c54-8aac-08c5935f8389",
               "AutoScalingGroupName": "my-asg",
               "Description": "Moving EC2 instance out of Standby: i-05b4f7d5be44822a6",
               "Cause": "At 2023-12-15T21:46:14Z instance i-05b4f7d5be44822a6 was moved out of standby in
                  response to a user request, increasing the capacity from 3 to 4.",
               "StartTime": "2023-12-15T21:46:14.678Z",
               "StatusCode": "PreInService",
               "Progress": 30,
               "Details": "{\"Subnet ID\":\"subnet-c934b782\",\"Availability Zone\":\"us-west-2a\"}"
           }
       ]
   }
   ```
6. (Tùy chọn) Xác minh instance đã trở lại phục vụ bằng lệnh `describe-auto-scaling-instances` sau.

   ```bash
   aws autoscaling describe-auto-scaling-instances --instance-ids i-05b4f7d5be44822a6
   ```

   Sau đây là response mẫu. Để ý trạng thái của instance là `InService`.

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
          ...
       ]
   }
   ```

**💡 Giải thích thêm**

Luồng CLI và cách desired capacity thay đổi trong ví dụ của trang:

| Bước | Lệnh | `LifecycleState` / kết quả | Capacity (theo `Cause`) |
|---|---|---|---|
| 1 | `describe-auto-scaling-instances --query ...` | `InService` | |
| 2 | `enter-standby ... --should-decrement-desired-capacity` | Activity `InProgress` | 4 → 3 |
| 3 | `describe-auto-scaling-instances --instance-ids ...` | `Standby` | |
| 5 | `exit-standby` | Activity `PreInService` | 3 → 4 |
| 6 | `describe-auto-scaling-instances --instance-ids ...` | `InService` | |

Trong output mẫu ở bước 1, trang gốc ghi hai lần khóa `"InstanceId"` (lần thứ hai mang giá trị `"t3.micro"`, đúng ra là kiểu instance). Bản dịch giữ nguyên như trang gốc.

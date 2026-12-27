# Tutorial: Use data script and instance metadata to retrieve lifecycle state

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Tutorial: Use data script and instance metadata to retrieve lifecycle state**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/tutorial-lifecycle-hook-instance-metadata.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tài nguyên mẫu (`TestAutoScalingEvent-…`), tên nút trên console, script và JSON giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [07-07-00-lifecycle-hooks.md](07-07-00-lifecycle-hooks.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Bước 1: Tạo IAM role có quyền hoàn tất lifecycle action](#1-bước-1-tạo-iam-role-có-quyền-hoàn-tất-lifecycle-action)
2. [Bước 2: Tạo launch template kèm IAM role và user data script](#2-bước-2-tạo-launch-template-kèm-iam-role-và-user-data-script)
3. [Bước 3: Tạo Auto Scaling group](#3-bước-3-tạo-auto-scaling-group)
4. [Bước 4: Thêm lifecycle hook](#4-bước-4-thêm-lifecycle-hook)
5. [Bước 5: Kiểm thử và xác minh](#5-bước-5-kiểm-thử-và-xác-minh)
6. [Bước 6: Dọn dẹp](#6-bước-6-dọn-dẹp)
7. [Tài nguyên liên quan](#7-tài-nguyên-liên-quan)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Một cách phổ biến để tạo hành động tùy chỉnh cho lifecycle hook là dùng thông báo mà Amazon EC2 Auto Scaling gửi tới các dịch vụ khác, như Amazon EventBridge. Tuy nhiên, bạn có thể tránh phải tạo thêm hạ tầng bằng cách dùng user data script, đưa code cấu hình instance và hoàn tất lifecycle action vào **chính** instance.

Tutorial sau hướng dẫn bạn bắt đầu dùng user data script và instance metadata. Bạn tạo một cấu hình Auto Scaling group cơ bản với user data script đọc [target lifecycle state](07-07-04-retrieving-target-lifecycle-state-through-imds.md) của các instance trong group và thực hiện một hành động callback ở một giai đoạn cụ thể trong vòng đời instance để tiếp tục quá trình launch.

Hình minh họa sau tóm tắt luồng của một sự kiện scale out khi bạn dùng user data script để thực hiện hành động tùy chỉnh. Sau khi instance launch, vòng đời của instance tạm dừng cho tới khi lifecycle hook hoàn tất, do hết timeout hoặc do Amazon EC2 Auto Scaling nhận được tín hiệu để tiếp tục.

![Luồng của một sự kiện scale out khi dùng user data script để thực hiện hành động tùy chỉnh.](https://docs.aws.amazon.com/autoscaling/ec2/userguide/images/lifecycle-hook-user-data-script.png)

**💡 Giải thích thêm**

Tutorial này dựng một vòng khép kín **không cần** hạ tầng thông báo bên ngoài:

| Thành phần | Tên trong tutorial | Vai trò |
|---|---|---|
| IAM policy + role | `TestAutoScalingEvent-policy`, `TestAutoScalingEvent-role` | Cho instance gọi `CompleteLifecycleAction` |
| Launch template | `TestAutoScalingEvent-template` | Gắn role (qua instance profile) + user data script |
| Auto Scaling group | `TestAutoScalingEvent-group` | Group để thử |
| Lifecycle hook | `TestAutoScalingEvent-hook` | Giữ instance mới ở wait state, timeout 300 giây, default `ABANDON` |

---

## 1. Bước 1: Tạo IAM role có quyền hoàn tất lifecycle action

**📘 Theo docs AWS**

Khi dùng AWS CLI hoặc AWS SDK để gửi callback hoàn tất lifecycle action, bạn phải dùng một IAM role có quyền hoàn tất lifecycle action.

**Để tạo policy**

1. Mở [trang Policies](https://console.aws.amazon.com/iam/home?#/policies) của IAM console, rồi chọn **Create policy**.
2. Chọn tab **JSON**.
3. Trong ô **Policy Document**, copy và dán policy document sau vào ô. Thay phần text mẫu bằng số account của bạn và tên Auto Scaling group bạn muốn tạo (**TestAutoScalingEvent-group**).

   ```json
   {
     "Version":"2012-10-17",
     "Statement": [
       {
         "Effect": "Allow",
         "Action": [
           "autoscaling:CompleteLifecycleAction"
         ],
         "Resource": "arn:aws:autoscaling:*:123456789012:autoScalingGroup:*:autoScalingGroupName/TestAutoScalingEvent-group"
       }
     ]
   }
   ```
4. Chọn **Next**.
5. Ở **Policy name**, nhập **TestAutoScalingEvent-policy**. Chọn **Create policy**.

Khi tạo xong policy, bạn có thể tạo một role dùng nó.

**Để tạo role**

1. Ở navigation pane bên trái, chọn **Roles**.
2. Chọn **Create role**.
3. Ở **Select trusted entity**, chọn **AWS service**.
4. Cho use case, chọn **EC2** rồi chọn **Next**.
5. Dưới **Add permissions**, chọn policy bạn đã tạo (**TestAutoScalingEvent-policy**). Rồi chọn **Next**.
6. Trên trang **Name, review, and create**, ở **Role name**, nhập **TestAutoScalingEvent-role** và chọn **Create role**.

**💡 Giải thích thêm**

- Policy chỉ cho **một** action (`autoscaling:CompleteLifecycleAction`) trên **một** group (`TestAutoScalingEvent-group`).
- Role có use case **EC2**, vì role này sẽ được gắn vào instance (bước 2) để code trên instance gửi callback.

---

## 2. Bước 2: Tạo launch template kèm IAM role và user data script

**📘 Theo docs AWS**

Tạo một launch template để dùng với Auto Scaling group. Đưa vào IAM role bạn đã tạo và user data script mẫu được cung cấp.

**Để tạo launch template**

1. Mở [trang Launch templates](https://console.aws.amazon.com/ec2/v2/#LaunchTemplates) của Amazon EC2 console.
2. Chọn **Create launch template**.
3. Ở **Launch template name**, nhập **TestAutoScalingEvent-template**.
4. Dưới **Auto Scaling guidance**, chọn check box.
5. Ở **Application and OS Images (Amazon Machine Image)**, chọn Amazon Linux 2 (HVM), SSD Volume Type, 64-bit (x86) từ danh sách **Quick Start**.
6. Ở **Instance type**, chọn một loại Amazon EC2 instance (ví dụ "t2.micro").
7. Ở **Advanced details**, mở rộng phần này để xem các trường.
8. Ở **IAM instance profile**, chọn tên IAM instance profile của IAM role (**TestAutoScalingEvent-role**). Instance profile là một vật chứa cho IAM role, cho phép Amazon EC2 truyền IAM role cho instance khi instance được launch.

   Khi bạn dùng IAM console để tạo IAM role, console tự động tạo một instance profile cùng tên với role tương ứng.
9. Ở **User data**, copy và dán user data script mẫu sau vào trường. Thay text mẫu của `group_name` bằng tên Auto Scaling group bạn muốn tạo và `region` bằng AWS Region bạn muốn Auto Scaling group dùng.

   ```bash
   #!/bin/bash

   function token {
       echo "X-aws-ec2-metadata-token: $(curl -X PUT 'http://169.254.169.254/latest/api/token' -H 'X-aws-ec2-metadata-token-ttl-seconds: 21600')"
   }

   function get_target_state {
       echo $(curl -H "$(token)" -s http://169.254.169.254/latest/meta-data/autoscaling/target-lifecycle-state)
   }

   function get_instance_id {
       echo $(curl -H "$(token)" -s http://169.254.169.254/latest/meta-data/instance-id)
   }

   function complete_lifecycle_action {
       instance_id=$(get_instance_id)
       group_name='TestAutoScalingEvent-group'
       region='us-west-2'

       echo $instance_id
       echo $region
       echo $(aws autoscaling complete-lifecycle-action \
         --lifecycle-hook-name TestAutoScalingEvent-hook \
         --auto-scaling-group-name $group_name \
         --lifecycle-action-result CONTINUE \
         --instance-id $instance_id \
         --region $region)
   }

   function main {
       while true
       do
           target_state=$(get_target_state)
           if [ \"$target_state\" = \"InService\" ]; then
               # Change hostname
               export new_hostname="${group_name}-$instance_id"
               hostname $new_hostname
               # Send callback
               complete_lifecycle_action
               break
           fi
           echo $target_state
           sleep 5
       done
   }

   main
   ```

   User data script đơn giản này làm những việc sau:
   - Gọi instance metadata để lấy target lifecycle state và instance ID từ instance metadata
   - Lấy target lifecycle state lặp đi lặp lại cho tới khi nó đổi thành `InService`
   - Đổi hostname của instance thành instance ID có tiền tố là tên Auto Scaling group, nếu target lifecycle state là `InService`
   - Gửi callback bằng cách gọi lệnh CLI **complete-lifecycle-action** để báo Amazon EC2 Auto Scaling `CONTINUE` quá trình launch EC2
10. Chọn **Create launch template**.
11. Trên trang xác nhận, chọn **Create Auto Scaling group**.

> **Lưu ý**
> Để xem các ví dụ khác có thể dùng làm tham khảo khi phát triển user data script, xem [GitHub repository](https://github.com/aws-samples/amazon-ec2-auto-scaling-group-examples) của Amazon EC2 Auto Scaling.

**💡 Giải thích thêm**

Luồng của script, theo 4 việc trang mô tả:

```
main: lặp, mỗi vòng sleep 5 giây
  ├─ get_target_state      → đọc autoscaling/target-lifecycle-state (kèm token)
  ├─ chưa phải InService   → in trạng thái, sleep 5, đọc lại
  └─ đã là InService
       ├─ đổi hostname
       └─ complete_lifecycle_action
            ├─ get_instance_id → đọc instance-id từ metadata
            └─ aws autoscaling complete-lifecycle-action ... --lifecycle-action-result CONTINUE
```

- Instance có quyền gọi `complete-lifecycle-action` là nhờ role gắn qua **IAM instance profile** ở bước 8.
- Hai chỗ phải sửa trong script: `group_name` và `region`.

---

## 3. Bước 3: Tạo Auto Scaling group

**📘 Theo docs AWS**

Sau khi tạo launch template, hãy tạo Auto Scaling group.

**Để tạo Auto Scaling group**

1. Trên trang **Choose launch template or configuration**, ở **Auto Scaling group name**, nhập tên cho Auto Scaling group (**TestAutoScalingEvent-group**).
2. Chọn **Next** để tới trang **Choose instance launch options**.
3. Ở **Network**, chọn một VPC.
4. Ở **Availability Zones and subnets**, chọn một hoặc nhiều subnet từ một hoặc nhiều Availability Zone.
5. Ở phần **Instance type requirements**, dùng thiết lập mặc định để bước này đơn giản. (Không override launch template.) Với tutorial này, bạn sẽ chỉ launch một On-Demand Instance dùng instance type chỉ định trong launch template.
6. Chọn **Skip to review** ở cuối màn hình.
7. Trên trang **Review**, xem lại chi tiết Auto Scaling group, rồi chọn **Create Auto Scaling group**.

---

## 4. Bước 4: Thêm lifecycle hook

**📘 Theo docs AWS**

Thêm một lifecycle hook để giữ instance ở wait state cho tới khi lifecycle action hoàn tất.

**Để thêm lifecycle hook**

1. Mở [trang Auto Scaling groups](https://console.aws.amazon.com/ec2/v2/home?#AutoScalingGroups) của Amazon EC2 console.
2. Chọn check box cạnh Auto Scaling group. Một split pane mở ra ở cuối trang.
3. Ở pane dưới, trên tab **Instance management**, trong **Lifecycle hooks**, chọn **Create lifecycle hook**.
4. Để định nghĩa lifecycle hook cho scale out (instance launch), làm như sau:
   1. Ở **Lifecycle hook name**, nhập **TestAutoScalingEvent-hook**.
   2. Ở **Lifecycle transition**, chọn **Instance launch**.
   3. Ở **Heartbeat timeout**, nhập **300** cho số giây chờ callback từ user data script.
   4. Ở **Default result**, chọn **ABANDON**. Nếu hook timeout mà không nhận được callback từ user data script, Auto Scaling group terminate instance mới.
   5. (Tùy chọn) Để trống **Notification metadata**.
5. Chọn **Create**.

**💡 Giải thích thêm**

- Tên hook phải khớp với `--lifecycle-hook-name TestAutoScalingEvent-hook` trong script ở bước 2.
- Default result **ABANDON** + timeout 300 giây: script không gửi callback trong 300 giây → instance mới bị terminate.

---

## 5. Bước 5: Kiểm thử và xác minh

**📘 Theo docs AWS**

Để kiểm thử, hãy cập nhật Auto Scaling group bằng cách tăng desired capacity của group thêm 1. User data script chạy và bắt đầu kiểm tra target lifecycle state của instance ngay sau khi instance launch. Script đổi hostname và gửi hành động callback khi target lifecycle state là `InService`. Việc này thường chỉ mất vài giây.

**Để tăng kích thước Auto Scaling group**

1. Mở [trang Auto Scaling groups](https://console.aws.amazon.com/ec2/v2/home?#AutoScalingGroups) của Amazon EC2 console.
2. Chọn check box cạnh Auto Scaling group. Xem chi tiết ở pane dưới trong khi vẫn thấy các dòng đầu của pane trên.
3. Ở pane dưới, trên tab **Details**, chọn **Group details**, **Edit**.
4. Ở **Desired capacity**, tăng giá trị hiện tại thêm 1.
5. Chọn **Update**. Trong khi instance đang được launch, cột **Status** ở pane trên hiển thị trạng thái *Updating capacity*.

Sau khi tăng desired capacity, bạn có thể xác minh instance đã launch thành công và không bị terminate, dựa trên mô tả của scaling activity.

**Để xem scaling activity**

1. Quay lại trang **Auto Scaling groups** và chọn group của bạn.
2. Ở tab **Activity**, dưới **Activity history**, cột **Status** cho biết Auto Scaling group đã launch instance thành công hay chưa.
3. Nếu user data script thất bại, sau khi hết timeout, bạn thấy một scaling activity có trạng thái `Canceled` và status message là `Instance failed to complete user's Lifecycle Action: Lifecycle Action with token e85eb647-4fe0-4909-b341-a6c42EXAMPLE was abandoned: Lifecycle Action Completed with ABANDON Result`.

**💡 Giải thích thêm**

| Kết quả | Dấu hiệu ở tab **Activity** |
|---|---|
| Script chạy đúng | Instance launch thành công, không bị terminate (thường chỉ vài giây) |
| Script lỗi | Sau timeout: activity `Canceled`, message `... was abandoned: Lifecycle Action Completed with ABANDON Result` |

---

## 6. Bước 6: Dọn dẹp

**📘 Theo docs AWS**

Nếu bạn đã dùng xong các tài nguyên tạo cho tutorial này, làm theo các bước sau để xóa chúng.

**Để xóa lifecycle hook**

1. Mở [trang Auto Scaling groups](https://console.aws.amazon.com/ec2/v2/home?#AutoScalingGroups) của Amazon EC2 console.
2. Chọn check box cạnh Auto Scaling group.
3. Trên tab **Instance management**, trong **Lifecycle hooks**, chọn lifecycle hook (`TestAutoScalingEvent-hook`).
4. Chọn **Actions**, **Delete**.
5. Chọn **Delete** lần nữa để xác nhận.

**Để xóa launch template**

1. Mở [trang Launch templates](https://console.aws.amazon.com/ec2/v2/#LaunchTemplates) của Amazon EC2 console.
2. Chọn launch template (`TestAutoScalingEvent-template`) rồi chọn **Actions**, **Delete template**.
3. Khi được hỏi xác nhận, gõ **Delete** để xác nhận xóa launch template rồi chọn **Delete**.

Nếu bạn đã dùng xong Auto Scaling group mẫu, hãy xóa nó. Bạn cũng có thể xóa IAM role và permissions policy đã tạo.

**Để xóa Auto Scaling group**

1. Mở [trang Auto Scaling groups](https://console.aws.amazon.com/ec2/v2/home?#AutoScalingGroups) của Amazon EC2 console.
2. Chọn check box cạnh Auto Scaling group (`TestAutoScalingEvent-group`) và chọn **Delete**.
3. Khi được hỏi xác nhận, gõ **delete** để xác nhận xóa Auto Scaling group rồi chọn **Delete**.

   Biểu tượng loading ở cột **Name** cho biết Auto Scaling group đang được xóa. Mất vài phút để terminate các instance và xóa group.

**Để xóa IAM role**

1. Mở [trang Roles](https://console.aws.amazon.com/iam/home?#/roles) của IAM console.
2. Chọn role của function (`TestAutoScalingEvent-role`).
3. Chọn **Delete**.
4. Khi được hỏi xác nhận, gõ tên role rồi chọn **Delete**.

**Để xóa IAM policy**

1. Mở [trang Policies](https://console.aws.amazon.com/iam/home?#/policies) của IAM console.
2. Chọn policy bạn đã tạo (`TestAutoScalingEvent-policy`).
3. Chọn **Actions**, **Delete**.
4. Khi được hỏi xác nhận, gõ tên policy rồi chọn **Delete**.

---

## 7. Tài nguyên liên quan

**📘 Theo docs AWS**

Các chủ đề liên quan sau có thể hữu ích khi bạn phát triển code gọi hành động trên instance dựa trên dữ liệu có trong instance metadata.

- [Retrieve the target lifecycle state through instance metadata](07-07-04-retrieving-target-lifecycle-state-through-imds.md). Phần này mô tả lifecycle state cho các use case khác, như instance termination.
- [Add lifecycle hooks (console)](07-07-05-adding-lifecycle-hooks.md#1-thêm-lifecycle-hook-console). Quy trình này hướng dẫn thêm lifecycle hook cho cả scale out (instance launch) lẫn scale in (instance terminate hoặc quay về warm pool).
- [Instance metadata categories](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/ec2-instance-metadata.html#instancedata-data-categories) trong *Amazon EC2 User Guide*. Chủ đề này liệt kê mọi danh mục instance metadata mà bạn có thể dùng để gọi hành động trên EC2 instance.

Để xem tutorial hướng dẫn dùng Amazon EventBridge tạo rule gọi Lambda function dựa trên sự kiện xảy ra với instance trong Auto Scaling group, xem [Tutorial: Configure a lifecycle hook that invokes a Lambda function](07-07-08-tutorial-lifecycle-hook-lambda.md).

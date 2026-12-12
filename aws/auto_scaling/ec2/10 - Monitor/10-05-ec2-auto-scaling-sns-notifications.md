# Amazon SNS notification options for Amazon EC2 Auto Scaling

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Amazon SNS notification options for Amazon EC2 Auto Scaling**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/ec2-auto-scaling-sns-notifications.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *Topic*, *subscription*, *endpoint*, tên event, tên thiết lập trên console, lệnh CLI và key policy giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [10-00-as-monitoring-features.md](10-00-as-monitoring-features.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Amazon SNS và Amazon EC2 Auto Scaling](#1-amazon-sns-và-amazon-ec2-auto-scaling)
   - [1.1 SNS notification](#11-sns-notification)
   - [1.2 Cấu hình Amazon SNS notification cho Amazon EC2 Auto Scaling](#12-cấu-hình-amazon-sns-notification-cho-amazon-ec2-auto-scaling)
     - [1.2.1 Tạo Amazon SNS topic](#121-tạo-amazon-sns-topic)
     - [1.2.2 Subscribe vào Amazon SNS topic](#122-subscribe-vào-amazon-sns-topic)
     - [1.2.3 Xác nhận Amazon SNS subscription](#123-xác-nhận-amazon-sns-subscription)
     - [1.2.4 Cấu hình Auto Scaling group gửi notification](#124-cấu-hình-auto-scaling-group-gửi-notification)
     - [1.2.5 Kiểm tra notification](#125-kiểm-tra-notification)
     - [1.2.6 Xóa notification configuration](#126-xóa-notification-configuration)
   - [1.3 Key policy cho Amazon SNS topic được mã hóa](#13-key-policy-cho-amazon-sns-topic-được-mã-hóa)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể cấu hình Auto Scaling group để thông báo cho bạn về các sự kiện quan trọng ảnh hưởng tới ứng dụng. Với notification, bạn cũng có thể loại bỏ việc polling, và sẽ không gặp lỗi `RequestLimitExceeded` đôi khi xảy ra do polling.

Có hai cách nhận notification về Amazon EC2 Auto Scaling:
- **Amazon Simple Notification Service** – Amazon SNS có thể thông báo cho bạn khi Auto Scaling group launch hoặc terminate instance. Bạn chỉ có thể bật hoặc tắt Amazon SNS notification. Để biết thêm thông tin, xem [Amazon SNS and Amazon EC2 Auto Scaling](#1-amazon-sns-và-amazon-ec2-auto-scaling).
- **Amazon EventBridge** – EventBridge cung cấp notification hướng sự kiện (event-driven) nâng cao hơn, được so khớp theo tiêu chí bạn chỉ định và gửi tới nhiều loại target, bao gồm Amazon SNS. EventBridge cũng có thể giám sát nhiều loại event Auto Scaling hơn để giám sát chính xác hơn. Để biết thêm thông tin, xem [Use EventBridge to handle Auto Scaling events](../11%20-%20Work%20with%20other%20services/11-08-00-automating-ec2-auto-scaling-with-eventbridge.md).

Bạn có thể tùy chọn dùng notification cùng với lifecycle hook để thực hiện các hành động tùy chỉnh trên instance trong lúc launch hoặc terminate. Để biết thêm thông tin về cách cấu hình notification để dùng với lifecycle hook, xem [Amazon EC2 Auto Scaling lifecycle hooks](../07%20-%20Auto%20Scaling%20groups/07-07-00-lifecycle-hooks.md).

**💡 Giải thích thêm**

| | Amazon SNS | Amazon EventBridge |
|---|---|---|
| Thông báo khi | Group launch hoặc terminate instance | Nhiều loại event Auto Scaling hơn |
| Tùy chỉnh | Chỉ bật/tắt | So khớp theo tiêu chí, nhiều loại target (kể cả SNS) |

---

## 1. Amazon SNS và Amazon EC2 Auto Scaling

**📘 Theo docs AWS**

Phần này cho thấy cách dùng Amazon SNS để giám sát khi Auto Scaling group launch hoặc terminate instance.

Ví dụ, nếu bạn cấu hình Auto Scaling group dùng notification type `autoscaling: EC2_INSTANCE_TERMINATE`, và Auto Scaling group terminate một instance, nó sẽ gửi một email notification. Email này chứa chi tiết về instance đã bị terminate, như instance ID và lý do instance bị terminate.

Lưu ý rằng khi Amazon EC2 Auto Scaling thêm hoặc bớt instance khỏi group, notification về các thay đổi này được gửi cho bạn, mỗi instance một notification. Tuy nhiên, việc gửi các notification này theo cơ chế best-effort, và instance của bạn vẫn có thể fail sau notification ban đầu, ví dụ nếu một health check sau đó fail. Để biết thêm thông tin về quy trình health check, xem [Health checks for instances in an Auto Scaling group](10-01-00-ec2-auto-scaling-health-checks.md).

Để biết thêm thông tin chung về Amazon SNS, xem [Amazon Simple Notification Service Developer Guide](https://docs.aws.amazon.com/sns/latest/dg/).

**💡 Giải thích thêm**

- Bản gốc viết `autoscaling: EC2_INSTANCE_TERMINATE` (có dấu cách sau dấu hai chấm); trong bảng ở mục 1.1 và lệnh CLI ở mục 1.2.4 tên event không có dấu cách: `autoscaling:EC2_INSTANCE_TERMINATE`. Bản dịch giữ nguyên như bản gốc.
- Mỗi instance thêm/bớt → một notification; best-effort → nhận được notification launch không có nghĩa instance chắc chắn sẽ healthy.

### 1.1 SNS notification

**📘 Theo docs AWS**

Amazon EC2 Auto Scaling hỗ trợ gửi Amazon SNS notification khi các event sau xảy ra.

| Event | Mô tả |
| --- | --- |
| `autoscaling:EC2_INSTANCE_LAUNCH` | Launch instance thành công |
| `autoscaling:EC2_INSTANCE_LAUNCH_ERROR` | Launch instance thất bại |
| `autoscaling:EC2_INSTANCE_TERMINATE` | Terminate instance thành công |
| `autoscaling:EC2_INSTANCE_TERMINATE_ERROR` | Terminate instance thất bại |

Message bao gồm các thông tin sau:
- `Event` — Event.
- `AccountId` — ID tài khoản Amazon Web Services.
- `AutoScalingGroupName` — Tên Auto Scaling group.
- `AutoScalingGroupARN` — ARN của Auto Scaling group.
- `EC2InstanceId` — ID của EC2 instance.

Ví dụ:

```json
Service: AWS Auto Scaling
Time: 2016-09-30T19:00:36.414Z
RequestId: 4e6156f4-a9e2-4bda-a7fd-33f2ae528958
Event: autoscaling:EC2_INSTANCE_LAUNCH
AccountId: 123456789012
AutoScalingGroupName: my-asg
AutoScalingGroupARN: arn:aws:autoscaling:region:123456789012:autoScalingGroup...
ActivityId: 4e6156f4-a9e2-4bda-a7fd-33f2ae528958
Description: Launching a new EC2 instance: i-0598c7d356eba48d7
Cause: At 2016-09-30T18:59:38Z a user request update of AutoScalingGroup constraints to ...
StartTime: 2016-09-30T19:00:04.445Z
EndTime: 2016-09-30T19:00:36.414Z
StatusCode: InProgress
StatusMessage: 
Progress: 50
EC2InstanceId: i-0598c7d356eba48d7
Details: {"Subnet ID":"subnet-id","Availability Zone":"zone"}
Origin: AutoScalingGroup
Destination: EC2
```

**💡 Giải thích thêm**

- Code block ví dụ được bản gốc đánh dấu là `json`, nhưng nội dung là dạng `Khóa: giá trị` từng dòng, không phải JSON. Bản dịch giữ nguyên.
- Ngoài 5 trường được liệt kê, message mẫu còn có các trường như `Description`, `Cause`, `StatusCode`, `Details`…

### 1.2 Cấu hình Amazon SNS notification cho Amazon EC2 Auto Scaling

**📘 Theo docs AWS**

Để dùng Amazon SNS gửi email notification, trước tiên bạn phải tạo một *topic* rồi subscribe các địa chỉ email của bạn vào topic đó.

**💡 Giải thích thêm**

```
1.2.1 Tạo topic → 1.2.2 Subscribe email → 1.2.3 Xác nhận qua email
   → 1.2.4 Cấu hình group gửi notification → 1.2.5 Kiểm tra → (1.2.6 Xóa khi không dùng)
```

#### 1.2.1 Tạo Amazon SNS topic

**📘 Theo docs AWS**

SNS topic là một điểm truy cập logic, một kênh giao tiếp mà Auto Scaling group của bạn dùng để gửi notification. Bạn tạo topic bằng cách chỉ định tên cho topic.

Khi đặt tên topic, tên phải đáp ứng các yêu cầu sau:
- Dài từ 1 tới 256 ký tự
- Chứa chữ cái ASCII hoa và thường, chữ số, dấu gạch dưới hoặc dấu gạch nối

Để biết thêm thông tin, xem [Creating an Amazon SNS topic](https://docs.aws.amazon.com/sns/latest/dg/sns-create-topic.html) trong *Amazon Simple Notification Service Developer Guide*.

#### 1.2.2 Subscribe vào Amazon SNS topic

**📘 Theo docs AWS**

Để nhận notification mà Auto Scaling group gửi tới topic, bạn phải subscribe một endpoint vào topic. Trong quy trình này, tại **Endpoint**, chỉ định địa chỉ email mà bạn muốn nhận notification từ Amazon EC2 Auto Scaling.

Để biết thêm thông tin, xem [Subscribing to an Amazon SNS topic](https://docs.aws.amazon.com/sns/latest/dg/sns-create-subscribe-endpoint-to-topic.html) trong *Amazon Simple Notification Service Developer Guide*.

#### 1.2.3 Xác nhận Amazon SNS subscription

**📘 Theo docs AWS**

Amazon SNS gửi một email xác nhận tới địa chỉ email bạn đã chỉ định ở bước trước.

Hãy đảm bảo bạn mở email từ AWS Notifications và chọn link để xác nhận subscription trước khi tiếp tục bước tiếp theo.

Bạn sẽ nhận được một thông báo xác nhận từ AWS. Amazon SNS giờ đã được cấu hình để nhận notification và gửi notification dưới dạng email tới địa chỉ email bạn đã chỉ định.

#### 1.2.4 Cấu hình Auto Scaling group gửi notification

**📘 Theo docs AWS**

Bạn có thể cấu hình Auto Scaling group gửi notification tới Amazon SNS khi một scaling event, như launch instance hoặc terminate instance, xảy ra. Amazon SNS gửi một notification kèm thông tin về các instance tới địa chỉ email bạn đã chỉ định.

**Cấu hình Amazon SNS notification cho Auto Scaling group (console)**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/), và chọn **Auto Scaling Groups** trong navigation pane.
2. Đánh dấu ô chọn bên cạnh Auto Scaling group của bạn.

   Một split pane mở ra ở phần dưới của trang, hiển thị thông tin về group đang được chọn.
3. Trên tab **Activity**, chọn **Activity notifications**, **Create notification**.
4. Trên pane **Create notifications**, làm như sau:
   1. Tại **SNS Topic**, chọn SNS topic của bạn.
   2. Tại **Event types**, chọn các event để gửi notification.
   3. Chọn **Create**.

**Cấu hình Amazon SNS notification cho Auto Scaling group (AWS CLI)**
Dùng lệnh [put-notification-configuration](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/put-notification-configuration.html) sau.

```
aws autoscaling put-notification-configuration --auto-scaling-group-name my-asg --topic-arn arn --notification-types "autoscaling:EC2_INSTANCE_LAUNCH" "autoscaling:EC2_INSTANCE_TERMINATE"
```

#### 1.2.5 Kiểm tra notification

**📘 Theo docs AWS**

Để tạo một notification cho launch event, hãy cập nhật Auto Scaling group bằng cách tăng desired capacity của Auto Scaling group thêm 1. Bạn sẽ nhận được notification trong vòng vài phút sau khi instance launch.

**Thay đổi desired capacity (console)**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/), và chọn **Auto Scaling Groups** trong navigation pane.
2. Đánh dấu ô chọn bên cạnh Auto Scaling group của bạn.

   Một split pane mở ra ở phần dưới của trang **Auto Scaling groups**, hiển thị thông tin về group đang được chọn.
3. Trên tab **Details**, chọn **Group details**, **Edit**.
4. Tại **Desired capacity**, tăng giá trị hiện tại thêm 1. Nếu giá trị này vượt quá **Maximum capacity**, bạn cũng phải tăng giá trị **Maximum capacity** thêm 1.
5. Chọn **Update**.
6. Sau vài phút, bạn sẽ nhận được notification cho event. Nếu không cần instance bổ sung đã launch cho bài kiểm tra này, bạn có thể giảm **Desired capacity** đi 1. Sau vài phút, bạn sẽ nhận được notification cho event.

**💡 Giải thích thêm**

```
Desired capacity +1  → launch 1 instance   → notification EC2_INSTANCE_LAUNCH
Desired capacity −1  → terminate 1 instance → notification (event terminate)
(nếu desired vượt Maximum capacity thì tăng cả Maximum capacity thêm 1)
```

#### 1.2.6 Xóa notification configuration

**📘 Theo docs AWS**

Bạn có thể xóa notification configuration của Amazon EC2 Auto Scaling nếu nó không còn được dùng.

**Xóa notification configuration của Amazon EC2 Auto Scaling (console)**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/), và chọn **Auto Scaling Groups** trong navigation pane.
2. Chọn Auto Scaling group của bạn.
3. Trên tab **Activity**, đánh dấu ô chọn bên cạnh notification bạn muốn xóa rồi chọn **Actions**, **Delete**.

**Xóa notification configuration của Amazon EC2 Auto Scaling (AWS CLI)**
Dùng lệnh **delete-notification-configuration** sau.

```
aws autoscaling delete-notification-configuration --auto-scaling-group-name my-asg --topic-arn arn
```

Để biết thông tin về cách xóa Amazon SNS topic và tất cả subscription gắn với Auto Scaling group của bạn, xem [Deleting an Amazon SNS subscription and topic](https://docs.aws.amazon.com/sns/latest/dg/sns-delete-subscription-topic.html) trong *Amazon Simple Notification Service Developer Guide*.

**💡 Giải thích thêm**

`delete-notification-configuration` chỉ xóa cấu hình gửi notification của group; bản thân SNS topic và subscription được xóa riêng (theo link ở trên).

### 1.3 Key policy cho Amazon SNS topic được mã hóa

**📘 Theo docs AWS**

Amazon SNS topic bạn chỉ định có thể được mã hóa bằng một customer managed key tạo bằng AWS Key Management Service. Để cấp cho Amazon EC2 Auto Scaling quyền publish tới các topic được mã hóa, trước tiên bạn phải tạo KMS key rồi thêm statement sau vào policy của KMS key. Thay ARN mẫu bằng ARN của service-linked role phù hợp được phép truy cập key. Để biết thêm thông tin, xem [Configuring AWS KMS permissions](https://docs.aws.amazon.com/sns/latest/dg/sns-key-management.html#sns-what-permissions-for-sse) trong *Amazon Simple Notification Service Developer Guide*.

Trong ví dụ này, policy statement cấp cho service-linked role tên **AWSServiceRoleForAutoScaling** quyền dùng customer managed key. Để tìm hiểu thêm về service-linked role của Amazon EC2 Auto Scaling, xem [Service-linked roles for Amazon EC2 Auto Scaling](../12%20-%20Security/12-04-04-autoscaling-service-linked-role.md).

```json
{
  "Sid": "Allow service-linked role use of the customer managed key",
  "Effect": "Allow",
  "Principal": {
    "AWS": "arn:aws:iam::123456789012:role/aws-service-role/autoscaling.amazonaws.com/AWSServiceRoleForAutoScaling"
  },
  "Action": [
    "kms:GenerateDataKey*",
    "kms:Decrypt"
  ],
  "Resource": "*"
}
```

Các condition key `aws:SourceArn` và `aws:SourceAccount` không được hỗ trợ trong key policy cho phép Amazon EC2 Auto Scaling publish tới các topic được mã hóa.

**💡 Giải thích thêm**

| Phần của statement | Ý nghĩa |
|---|---|
| `Principal.AWS` | Service-linked role `AWSServiceRoleForAutoScaling` (thay bằng ARN của bạn) |
| `Action` | `kms:GenerateDataKey*`, `kms:Decrypt` |
| Không dùng được | Condition key `aws:SourceArn`, `aws:SourceAccount` |

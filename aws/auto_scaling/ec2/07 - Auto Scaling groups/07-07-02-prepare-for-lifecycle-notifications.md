# Prepare to add a lifecycle hook to your Auto Scaling group

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Prepare to add a lifecycle hook to your Auto Scaling group**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/prepare-for-lifecycle-notifications.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên API, lệnh CLI, tên trường trong thông báo (`LifecycleActionToken`…) giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [07-07-00-lifecycle-hooks.md](07-07-00-lifecycle-hooks.md)

---

## Mục lục

0. [Chuẩn bị trước khi thêm lifecycle hook](#0-chuẩn-bị-trước-khi-thêm-lifecycle-hook)
1. [Cấu hình notification target cho lifecycle notification](#1-cấu-hình-notification-target-cho-lifecycle-notification)
2. [Chuyển thông báo tới Lambda qua EventBridge](#2-chuyển-thông-báo-tới-lambda-qua-eventbridge)
3. [Nhận thông báo bằng Amazon SNS](#3-nhận-thông-báo-bằng-amazon-sns)
4. [Nhận thông báo bằng Amazon SQS](#4-nhận-thông-báo-bằng-amazon-sqs)
5. [Chuyển thông báo trực tiếp tới AWS Lambda](#5-chuyển-thông-báo-trực-tiếp-tới-aws-lambda)
6. [Ví dụ message thông báo](#6-ví-dụ-message-thông-báo)

---

## 0. Chuẩn bị trước khi thêm lifecycle hook

**📘 Theo docs AWS**

Trước khi thêm lifecycle hook vào Auto Scaling group, hãy chắc chắn user data script hoặc notification target của bạn đã được thiết lập đúng.

- Để dùng user data script thực hiện hành động tùy chỉnh trên instance khi chúng đang launch, bạn **không cần** cấu hình notification target. Tuy nhiên, bạn phải đã tạo launch template hoặc launch configuration chỉ định user data script và gắn nó vào Auto Scaling group. Để biết thêm về user data script, xem [Run commands on your Linux instance at launch](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/user-data.html) trong *Amazon EC2 User Guide*.
- Để báo cho Amazon EC2 Auto Scaling biết lifecycle action đã hoàn tất, bạn phải thêm lời gọi API [CompleteLifecycleAction](https://docs.aws.amazon.com/autoscaling/ec2/APIReference/API_CompleteLifecycleAction.html) vào script, và phải tự tạo một IAM role với policy cho phép instance của Auto Scaling gọi API này. Launch template hoặc launch configuration phải chỉ định role này bằng một IAM instance profile được gắn vào Amazon EC2 instance lúc launch. Để biết thêm, xem [Complete a lifecycle action in an Auto Scaling group](07-07-06-completing-lifecycle-hooks.md) và [IAM role for applications that run on Amazon EC2 instances](../12%20-%20Security/12-04-08-us-iam-role.md).
- Để cho phép Lambda báo cho Amazon EC2 Auto Scaling biết lifecycle action đã hoàn tất, bạn phải thêm lời gọi API [CompleteLifecycleAction](https://docs.aws.amazon.com/autoscaling/ec2/APIReference/API_CompleteLifecycleAction.html) vào code của function. Bạn cũng phải đã gắn một IAM policy vào execution role của function, cấp quyền cho Lambda hoàn tất lifecycle action. Để biết thêm, xem [Tutorial: Configure a lifecycle hook that invokes a Lambda function](07-07-08-tutorial-lifecycle-hook-lambda.md).
- Để dùng một dịch vụ như Amazon SNS hoặc Amazon SQS thực hiện hành động tùy chỉnh, bạn phải đã tạo SNS topic hoặc SQS queue và chuẩn bị sẵn Amazon Resource Name (ARN) của nó. Bạn cũng phải đã tạo IAM role cho phép Amazon EC2 Auto Scaling truy cập SNS topic hoặc SQS target của bạn và chuẩn bị sẵn ARN của role. Để biết thêm, xem [Cấu hình notification target cho lifecycle notification](#1-cấu-hình-notification-target-cho-lifecycle-notification).

> **Lưu ý**
> Mặc định, khi bạn thêm lifecycle hook trên console, Amazon EC2 Auto Scaling gửi thông báo sự kiện vòng đời tới Amazon EventBridge. Dùng EventBridge hoặc user data script là best practice được khuyến nghị. Để tạo lifecycle hook gửi thông báo trực tiếp tới Amazon SNS, Amazon SQS hoặc AWS Lambda, hãy dùng AWS CLI, AWS CloudFormation hoặc SDK để thêm lifecycle hook.

**💡 Giải thích thêm**

Cần chuẩn bị gì, tùy cách bạn thực hiện hành động tùy chỉnh:

| Cách | Notification target? | Cần chuẩn bị |
|---|---|---|
| User data script | Không cần | Launch template/launch configuration có script, đã gắn vào group. Script gọi `CompleteLifecycleAction` → cần IAM role qua instance profile |
| Lambda | Có | Code gọi `CompleteLifecycleAction` + execution role có quyền hoàn tất lifecycle action |
| SNS / SQS | Có | ARN của topic/queue + ARN của IAM role cho Auto Scaling truy cập |

- Console mặc định gửi qua **EventBridge**. Muốn gửi **thẳng** tới SNS/SQS/Lambda thì phải dùng CLI, CloudFormation hoặc SDK.

---

## 1. Cấu hình notification target cho lifecycle notification

**📘 Theo docs AWS**

Bạn có thể thêm lifecycle hook vào Auto Scaling group để thực hiện hành động tùy chỉnh khi một instance vào wait state. Bạn có thể chọn dịch vụ target để thực hiện các hành động này tùy theo cách phát triển bạn ưa thích.

Có bốn cách khác nhau để triển khai notification target cho lifecycle hook:

- **Amazon EventBridge** — Nhận thông báo và thực hiện hành động bạn muốn.
- **Amazon Simple Notification Service (Amazon SNS)** — Tạo một topic để publish thông báo. Client có thể subscribe vào SNS topic và nhận message đã publish qua một giao thức được hỗ trợ.
- **Amazon Simple Queue Service (Amazon SQS)** — Trao đổi message qua mô hình polling.
- **AWS Lambda** — Gọi một Lambda function thực hiện hành động bạn muốn.

Theo best practice, AWS khuyến nghị dùng EventBridge thay vì Amazon SNS hoặc Amazon SQS làm notification target. Thông báo gửi tới Amazon SNS và Amazon SQS chứa thông tin giống hệt thông báo mà Amazon EC2 Auto Scaling gửi tới EventBridge. Trước khi có EventBridge, cách làm chuẩn là gửi thông báo tới SNS hoặc SQS và tích hợp một dịch vụ khác với SNS hoặc SQS để thực hiện hành động bằng lập trình. Ngày nay, EventBridge cho bạn nhiều lựa chọn hơn về dịch vụ có thể làm target và giúp xử lý sự kiện bằng kiến trúc serverless dễ hơn.

Hãy nhớ, nếu bạn có user data script trong launch template hoặc launch configuration để cấu hình instance khi chúng launch, bạn không cần nhận thông báo để thực hiện hành động tùy chỉnh trên instance.

Các quy trình sau hướng dẫn cách thiết lập notification target.

> **Quan trọng**
> EventBridge rule, Lambda function, Amazon SNS topic và Amazon SQS queue mà bạn dùng với lifecycle hook phải luôn nằm **cùng Region** với nơi bạn tạo Auto Scaling group.

**💡 Giải thích thêm**

| Target | Mô hình | Ghi chú từ trang |
|---|---|---|
| EventBridge | Sự kiện → rule → target | **Khuyến nghị**; nhiều lựa chọn target, hợp serverless |
| SNS | Publish/subscribe | Nội dung giống thông báo gửi EventBridge |
| SQS | Polling | Nội dung giống thông báo gửi EventBridge; FIFO queue không dùng được (mục 4) |
| Lambda | Gọi function trực tiếp | |

Mọi target phải **cùng Region** với Auto Scaling group.

---

## 2. Chuyển thông báo tới Lambda qua EventBridge

**📘 Theo docs AWS**

Bạn có thể cấu hình một EventBridge rule để gọi Lambda function khi instance vào wait state. Amazon EC2 Auto Scaling phát một thông báo sự kiện vòng đời tới EventBridge về instance đang launch hoặc terminate, kèm một token bạn có thể dùng để điều khiển lifecycle action. Để xem ví dụ các sự kiện này, xem [Amazon EC2 Auto Scaling event reference](../11%20-%20Work%20with%20other%20services/11-08-01-ec2-auto-scaling-event-reference.md).

> **Lưu ý**
> Khi bạn dùng AWS Management Console để tạo event rule, console tự động thêm các quyền IAM cần thiết để cho phép EventBridge gọi Lambda function. Nếu bạn tạo event rule bằng AWS CLI, bạn cần cấp quyền này một cách tường minh.
>
> Để biết cách tạo event rule trên EventBridge console, xem [Creating Amazon EventBridge rules that react to events](https://docs.aws.amazon.com/eventbridge/latest/userguide/eb-create-rule.html) trong *Amazon EventBridge User Guide*.
>
> – hoặc –
>
> Để xem tutorial nhập môn dành cho người dùng console, xem [Tutorial: Configure a lifecycle hook that invokes a Lambda function](07-07-08-tutorial-lifecycle-hook-lambda.md). Tutorial này hướng dẫn tạo một Lambda function đơn giản lắng nghe sự kiện launch và ghi chúng ra một CloudWatch Logs log.

**Để tạo EventBridge rule gọi Lambda function**

1. Tạo một Lambda function bằng [Lambda console](https://console.aws.amazon.com/lambda/home#/functions) và ghi lại Amazon Resource Name (ARN) của nó. Ví dụ, `arn:aws:lambda:region:123456789012:function:my-function`. Bạn cần ARN này để tạo EventBridge target. Để biết thêm, xem [Getting started with Lambda](https://docs.aws.amazon.com/lambda/latest/dg/getting-started.html) trong *AWS Lambda Developer Guide*.
2. Để tạo rule khớp với sự kiện instance launch, dùng lệnh [put-rule](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/events/put-rule.html) sau.

   ```bash
   aws events put-rule --name my-rule --event-pattern file://pattern.json --state ENABLED
   ```

   Ví dụ sau cho thấy `pattern.json` cho lifecycle action instance launch. Thay `my-asg` bằng tên Auto Scaling group của bạn.

   ```json
   {
     "source": [ "aws.autoscaling" ],
     "detail-type": [ "EC2 Instance-launch Lifecycle Action" ],
     "detail": {
         "AutoScalingGroupName": [ "my-asg" ]
      }
   }
   ```

   Nếu lệnh chạy thành công, EventBridge phản hồi bằng ARN của rule. Ghi lại ARN này. Bạn sẽ cần nhập nó ở bước 4.

   Để tạo rule khớp với các sự kiện khác, hãy sửa event pattern. Để biết thêm, xem [Use EventBridge to handle Auto Scaling events](../11%20-%20Work%20with%20other%20services/11-08-00-automating-ec2-auto-scaling-with-eventbridge.md).
3. Để chỉ định Lambda function làm target cho rule, dùng lệnh [put-targets](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/events/put-targets.html) sau.

   ```bash
   aws events put-targets --rule my-rule --targets Id=1,Arn=arn:aws:lambda:region:123456789012:function:my-function
   ```

   Trong lệnh trên, `my-rule` là tên bạn đặt cho rule ở bước 2, và giá trị của tham số `Arn` là ARN của function bạn tạo ở bước 1.
4. Để thêm quyền cho phép rule gọi Lambda function, dùng lệnh Lambda [add-permission](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/add-permission.html) sau. Lệnh này tin cậy service principal của EventBridge (`events.amazonaws.com`) và giới hạn quyền trong phạm vi rule được chỉ định.

   ```bash
   aws lambda add-permission --function-name my-function --statement-id my-unique-id \
     --action 'lambda:InvokeFunction' --principal events.amazonaws.com --source-arn arn:aws:events:region:123456789012:rule/my-rule
   ```

   Trong lệnh trên:
   - `my-function` là tên Lambda function bạn muốn rule dùng làm target.
   - `my-unique-id` là một định danh duy nhất bạn tự đặt để mô tả statement trong Lambda function policy.
   - `source-arn` là ARN của EventBridge rule.

   Nếu lệnh chạy thành công, bạn nhận được output tương tự như sau.

   ```json
   {
     "Statement": "{\"Sid\":\"my-unique-id\",
       \"Effect\":\"Allow\",
       \"Principal\":{\"Service\":\"events.amazonaws.com\"},
       \"Action\":\"lambda:InvokeFunction\",
       \"Resource\":\"arn:aws:lambda:us-west-2:123456789012:function:my-function\",
       \"Condition\":
         {\"ArnLike\":
           {\"AWS:SourceArn\":
            \"arn:aws:events:us-west-2:123456789012:rule/my-rule\"}}}"
   }
   ```

   Giá trị `Statement` là phiên bản chuỗi JSON của statement đã được thêm vào Lambda function policy.
5. Sau khi làm theo các hướng dẫn này, bước tiếp theo là chuyển sang [Add lifecycle hooks to your Auto Scaling group](07-07-05-adding-lifecycle-hooks.md).

**💡 Giải thích thêm**

Bốn bước CLI nối với nhau như sau:

```
Lambda function (ARN) ◄── put-targets ── EventBridge rule (put-rule + pattern.json)
        ▲
        └── add-permission: cho events.amazonaws.com gọi function, chỉ từ rule này (--source-arn)
```

- `pattern.json` lọc theo `source = aws.autoscaling`, `detail-type = EC2 Instance-launch Lifecycle Action` và tên group.
- Bước 4 (`add-permission`) chỉ cần làm tay khi dùng **CLI**. Console tự thêm quyền này.

---

## 3. Nhận thông báo bằng Amazon SNS

**📘 Theo docs AWS**

Bạn có thể dùng Amazon SNS để thiết lập một notification target (một SNS topic) nhận thông báo khi một lifecycle action xảy ra. Amazon SNS sau đó gửi thông báo tới những người nhận đã subscribe. Cho tới khi subscription được xác nhận, không có thông báo nào publish lên topic được gửi tới người nhận.

**Để thiết lập thông báo bằng Amazon SNS**

1. Tạo một Amazon SNS topic bằng [Amazon SNS console](https://console.aws.amazon.com/sns/) hoặc lệnh [create-topic](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/sns/create-topic.html) sau. Đảm bảo topic ở cùng Region với Auto Scaling group bạn đang dùng. Để biết thêm, xem [Getting started with Amazon SNS](https://docs.aws.amazon.com/sns/latest/dg/sns-getting-started.html) trong *Amazon Simple Notification Service Developer Guide*.

   ```bash
   aws sns create-topic --name my-sns-topic
   ```
2. Ghi lại ARN của topic, ví dụ `arn:aws:sns:region:123456789012:my-sns-topic`. Bạn cần nó để tạo lifecycle hook.
3. Tạo một IAM service role để cho Amazon EC2 Auto Scaling quyền truy cập notification target Amazon SNS của bạn.

   **Để cho Amazon EC2 Auto Scaling quyền truy cập SNS topic**

   1. Mở IAM console tại <https://console.aws.amazon.com/iam/>.
   2. Ở navigation pane bên trái, chọn **Roles**.
   3. Chọn **Create role**.
   4. Ở **Select trusted entity**, chọn **AWS service**.
   5. Cho use case, dưới **Use cases for other AWS services**, chọn **EC2 Auto Scaling** rồi **EC2 Auto Scaling Notification Access**.
   6. Chọn **Next** hai lần để tới trang **Name, review, and create**.
   7. Ở **Role name**, nhập tên cho role (ví dụ **my-notification-role**) và chọn **Create role**.
   8. Trên trang **Roles**, chọn role vừa tạo để mở trang **Summary**. Ghi lại **ARN** của role. Ví dụ, `arn:aws:iam::123456789012:role/my-notification-role`. Bạn cần nó để tạo lifecycle hook.
4. Sau khi làm theo các hướng dẫn này, bước tiếp theo là chuyển sang [Add lifecycle hooks (AWS CLI)](07-07-05-adding-lifecycle-hooks.md#2-thêm-lifecycle-hook-aws-cli).

---

## 4. Nhận thông báo bằng Amazon SQS

**📘 Theo docs AWS**

Bạn có thể dùng Amazon SQS để thiết lập một notification target nhận message khi một lifecycle action xảy ra. Sau đó, một queue consumer phải poll SQS queue để xử lý các thông báo này.

> **Quan trọng**
> FIFO queue **không** tương thích với lifecycle hook.

**Để thiết lập thông báo bằng Amazon SQS**

1. Tạo một Amazon SQS queue bằng [Amazon SQS console](https://console.aws.amazon.com/sqs/). Đảm bảo queue ở cùng Region với Auto Scaling group bạn đang dùng. Để biết thêm, xem [Getting started with Amazon SQS](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-getting-started.html) trong *Amazon Simple Queue Service Developer Guide*.
2. Ghi lại ARN của queue, ví dụ `arn:aws:sqs:us-west-2:123456789012:my-sqs-queue`. Bạn cần nó để tạo lifecycle hook.
3. Tạo một IAM service role để cho Amazon EC2 Auto Scaling quyền truy cập notification target Amazon SQS của bạn.

   **Để cho Amazon EC2 Auto Scaling quyền truy cập SQS queue**

   1. Mở IAM console tại <https://console.aws.amazon.com/iam/>.
   2. Ở navigation pane bên trái, chọn **Roles**.
   3. Chọn **Create role**.
   4. Ở **Select trusted entity**, chọn **AWS service**.
   5. Cho use case, dưới **Use cases for other AWS services**, chọn **EC2 Auto Scaling** rồi **EC2 Auto Scaling Notification Access**.
   6. Chọn **Next** hai lần để tới trang **Name, review, and create**.
   7. Ở **Role name**, nhập tên cho role (ví dụ **my-notification-role**) và chọn **Create role**.
   8. Trên trang **Roles**, chọn role vừa tạo để mở trang **Summary**. Ghi lại **ARN** của role. Ví dụ, `arn:aws:iam::123456789012:role/my-notification-role`. Bạn cần nó để tạo lifecycle hook.
4. Sau khi làm theo các hướng dẫn này, bước tiếp theo là chuyển sang [Add lifecycle hooks (AWS CLI)](07-07-05-adding-lifecycle-hooks.md#2-thêm-lifecycle-hook-aws-cli).

**💡 Giải thích thêm**

SNS và SQS có quy trình gần như giống hệt nhau:

| Bước | SNS | SQS |
|---|---|---|
| Tạo target cùng Region | `aws sns create-topic` hoặc console | SQS console (**không** dùng FIFO queue) |
| Ghi lại ARN target | `arn:aws:sns:…` | `arn:aws:sqs:…` |
| Tạo IAM role cho Auto Scaling | Use case **EC2 Auto Scaling Notification Access** | Giống SNS |
| Bước sau | Add lifecycle hooks (AWS CLI) | Giống SNS |

Khác nhau ở cách nhận: SNS gửi tới người nhận đã subscribe (subscription phải được xác nhận trước). SQS cần consumer **tự poll**.

---

## 5. Chuyển thông báo trực tiếp tới AWS Lambda

**📘 Theo docs AWS**

Bạn có thể dùng một Lambda function làm notification target khi một lifecycle action xảy ra.

**Để chuyển thông báo trực tiếp tới AWS Lambda**

1. Mở [trang Functions](https://console.aws.amazon.com/lambda/home#/functions) trên Lambda console.
2. Chọn Lambda function bạn muốn.

   Nếu muốn tạo Lambda function mới, xem [Create the Lambda function](../08%20-%20Scale%20your%20group/08-08-02-lambda-custom-termination-policy.md#4-tạo-lambda-function).
3. Chọn tab **Configuration** rồi **Permissions**.
4. Cuộn xuống **Resource-based policy** rồi chọn **Add permissions**. Resource-based policy dùng để cấp quyền gọi function cho principal được chỉ định trong policy. Trong trường hợp này, principal sẽ là [Amazon EC2 Auto Scaling service-linked role](../12%20-%20Security/12-04-04-autoscaling-service-linked-role.md) gắn với Auto Scaling group.
5. Ở phần **Policy statement**, cấu hình quyền:
   1. Chọn **AWS account**.
   2. Ở **Principal**, nhập ARN của service-linked role gọi function, ví dụ **arn:aws:iam::<aws-account-id>:role/aws-service-role/autoscaling.amazonaws.com/AWSServiceRoleForAutoScaling**.
   3. Ở **Action**, chọn **lambda:InvokeFunction**.
   4. Ở **Statement ID**, nhập một statement ID duy nhất, như **AllowInvokeByAutoScaling**.
   5. Chọn **Save**.
6. Sau khi làm theo các hướng dẫn này, bước tiếp theo là chuyển sang [Add lifecycle hooks (AWS CLI)](07-07-05-adding-lifecycle-hooks.md#2-thêm-lifecycle-hook-aws-cli).

**💡 Giải thích thêm**

So sánh hai cách đưa thông báo tới Lambda:

| | Qua EventBridge (mục 2) | Trực tiếp (mục 5) |
|---|---|---|
| Ai gọi Lambda | EventBridge rule | Auto Scaling (qua service-linked role) |
| Principal được cấp quyền gọi function | `events.amazonaws.com` | `AWSServiceRoleForAutoScaling` |
| Thêm lifecycle hook bằng | Console được (mặc định gửi EventBridge) | CLI / CloudFormation / SDK |

---

## 6. Ví dụ message thông báo

**📘 Theo docs AWS**

Phần này cung cấp ví dụ thông báo cho Amazon SNS, Amazon SQS và AWS Lambda.

Trong khi instance ở wait state, một message được publish tới notification target Amazon SNS, Amazon SQS và AWS Lambda.

Message gồm các thông tin sau:

- `Origin` — Nơi EC2 instance đi ra.
- `Destination` — Nơi EC2 instance đi tới.
- `LifecycleActionToken` — Lifecycle action token.
- `AccountId` — AWS account ID.
- `AutoScalingGroupName` — Tên Auto Scaling group.
- `LifecycleHookName` — Tên lifecycle hook.
- `EC2InstanceId` — ID của EC2 instance.
- `LifecycleTransition` — Loại lifecycle hook.
- `NotificationMetadata` — Notification metadata.

Sau đây là một ví dụ message thông báo.

```
Service: AWS Auto Scaling
Time: 2021-01-19T00:36:26.533Z
RequestId: 18b2ec17-3e9b-4c15-8024-ff2e8ce8786a
Origin: EC2
Destination: AutoScalingGroup
LifecycleActionToken: 71514b9d-6a40-4b26-8523-05e7ee35fa40
AccountId: 123456789012
AutoScalingGroupName: my-asg
LifecycleHookName: my-hook
EC2InstanceId: i-0598c7d356eba48d7
LifecycleTransition: autoscaling:EC2_INSTANCE_LAUNCHING
NotificationMetadata: hook message metadata
```

### 6.1 Ví dụ message thông báo test

**📘 Theo docs AWS**

Khi bạn thêm lifecycle hook lần đầu, một message thông báo test được publish tới notification target. Sau đây là một ví dụ message thông báo test.

```
Service: AWS Auto Scaling
Time: 2021-01-19T00:35:52.359Z
RequestId: 18b2ec17-3e9b-4c15-8024-ff2e8ce8786a
Event: autoscaling:TEST_NOTIFICATION
AccountId: 123456789012
AutoScalingGroupName: my-asg
AutoScalingGroupARN: arn:aws:autoscaling:us-west-2:123456789012:autoScalingGroup:042cba90-ad2f-431c-9b4d-6d9055bcc9fb:autoScalingGroupName/my-asg
```

> **Lưu ý**
> Để xem ví dụ các sự kiện được gửi từ Amazon EC2 Auto Scaling tới EventBridge, xem [Amazon EC2 Auto Scaling event reference](../11%20-%20Work%20with%20other%20services/11-08-01-ec2-auto-scaling-event-reference.md).

**💡 Giải thích thêm**

- Trong message ví dụ, `Origin: EC2` → `Destination: AutoScalingGroup` và `LifecycleTransition: autoscaling:EC2_INSTANCE_LAUNCHING` cho thấy đây là instance **đang launch** vào group.
- `LifecycleActionToken` là token dùng để điều khiển lifecycle action của instance này (như mục 2 đã nói).
- Message test có `Event: autoscaling:TEST_NOTIFICATION` thay cho các trường lifecycle, và được publish khi bạn thêm lifecycle hook lần đầu.

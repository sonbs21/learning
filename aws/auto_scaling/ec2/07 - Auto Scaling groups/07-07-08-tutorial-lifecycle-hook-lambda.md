# Tutorial: Configure a lifecycle hook that invokes a Lambda function

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Tutorial: Configure a lifecycle hook that invokes a Lambda function**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/tutorial-lifecycle-hook-lambda.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tài nguyên mẫu (`LogAutoScalingEvent-…`), tên nút trên console, code và JSON giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [07-07-00-lifecycle-hooks.md](07-07-00-lifecycle-hooks.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Điều kiện tiên quyết](#1-điều-kiện-tiên-quyết)
2. [Bước 1: Tạo IAM role có quyền hoàn tất lifecycle action](#2-bước-1-tạo-iam-role-có-quyền-hoàn-tất-lifecycle-action)
3. [Bước 2: Tạo Lambda function](#3-bước-2-tạo-lambda-function)
4. [Bước 3: Tạo EventBridge rule](#4-bước-3-tạo-eventbridge-rule)
5. [Bước 4: Thêm lifecycle hook](#5-bước-4-thêm-lifecycle-hook)
6. [Bước 5: Kiểm thử và xác minh sự kiện](#6-bước-5-kiểm-thử-và-xác-minh-sự-kiện)
7. [Bước 6: Dọn dẹp](#7-bước-6-dọn-dẹp)
8. [Tài nguyên liên quan](#8-tài-nguyên-liên-quan)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Trong bài thực hành này, bạn tạo một Amazon EventBridge rule có filter pattern; khi khớp, rule gọi một AWS Lambda function làm target. AWS cung cấp sẵn filter pattern và code function mẫu để dùng.

Nếu mọi thứ được cấu hình đúng, ở cuối tutorial này, Lambda function thực hiện một hành động tùy chỉnh khi instance launch. Hành động tùy chỉnh chỉ đơn giản là ghi log sự kiện vào CloudWatch Logs log stream gắn với Lambda function.

Lambda function cũng thực hiện một callback để vòng đời của instance tiếp tục nếu hành động này thành công, nhưng để instance abandon việc launch và terminate nếu hành động thất bại.

Hình minh họa sau tóm tắt luồng của một sự kiện scale out khi bạn dùng Lambda function để thực hiện hành động tùy chỉnh. Sau khi instance launch, vòng đời của instance tạm dừng cho tới khi lifecycle hook hoàn tất, do hết timeout hoặc do Amazon EC2 Auto Scaling nhận được tín hiệu để tiếp tục.

![Luồng của một sự kiện scale out khi dùng Lambda function để thực hiện hành động tùy chỉnh.](https://docs.aws.amazon.com/autoscaling/ec2/userguide/images/lifecycle-hook-lambda-function.png)

> **Lưu ý**
> Tùy use case, bạn có thể cấu hình lifecycle hook bằng cách làm theo các bước bên dưới và tạo một EventBridge rule. Hoặc, bạn có thể dùng Lambda function để cấu hình lifecycle hook trực tiếp mà không cần tạo EventBridge rule.

**💡 Giải thích thêm**

Các thành phần tutorial dựng:

| Thành phần | Tên trong tutorial | Vai trò |
|---|---|---|
| IAM policy + execution role | `LogAutoScalingEvent-policy`, `LogAutoScalingEvent-role` | Cho Lambda gọi `CompleteLifecycleAction` và ghi log |
| Lambda function | `LogAutoScalingEvent` | Ghi log sự kiện + gửi callback `CONTINUE` |
| EventBridge rule | `LogAutoScalingEvent-rule` | Khớp sự kiện `EC2 Instance-launch Lifecycle Action` → gọi Lambda |
| Lifecycle hook | `LogAutoScalingEvent-hook` | Giữ instance mới ở wait state, timeout 300 giây, default `ABANDON` |

---

## 1. Điều kiện tiên quyết

**📘 Theo docs AWS**

Trước khi bắt đầu tutorial này, hãy tạo một Auto Scaling group nếu bạn chưa có. Để tạo Auto Scaling group, mở [trang Auto Scaling groups](https://console.aws.amazon.com/ec2/v2/home?#AutoScalingGroups) của Amazon EC2 console và chọn **Create Auto Scaling group**.

---

## 2. Bước 1: Tạo IAM role có quyền hoàn tất lifecycle action

**📘 Theo docs AWS**

Trước khi tạo Lambda function, bạn phải tạo một execution role và một permissions policy để cho phép Lambda hoàn tất lifecycle hook.

**Để tạo policy**

1. Mở [trang Policies](https://console.aws.amazon.com/iam/home?#/policies) của IAM console, rồi chọn **Create policy**.
2. Chọn tab **JSON**.
3. Trong ô **Policy Document**, dán policy document sau vào ô, thay phần text mẫu bằng số account và tên Auto Scaling group của bạn.

   ```json
   {
     "Version":"2012-10-17",
     "Statement": [
       {
         "Effect": "Allow",
         "Action": [
           "autoscaling:CompleteLifecycleAction"
         ],
         "Resource": "arn:aws:autoscaling:*:123456789012:autoScalingGroup:*:autoScalingGroupName/my-asg"
       }
     ]
   }
   ```
4. Chọn **Next**.
5. Ở **Policy name**, nhập **LogAutoScalingEvent-policy**. Chọn **Create policy**.

Khi tạo xong policy, bạn có thể tạo một role dùng nó.

**Để tạo role**

1. Ở navigation pane bên trái, chọn **Roles**.
2. Chọn **Create role**.
3. Ở **Select trusted entity**, chọn **AWS service**.
4. Cho use case, chọn **Lambda** rồi chọn **Next**.
5. Dưới **Add permissions**, chọn policy bạn đã tạo (**LogAutoScalingEvent-policy**) và policy tên **AWSLambdaBasicExecutionRole**. Rồi chọn **Next**.

   > **Lưu ý**
   > Policy **AWSLambdaBasicExecutionRole** có các quyền function cần để ghi log vào CloudWatch Logs.
6. Trên trang **Name, review, and create**, ở **Role name**, nhập **LogAutoScalingEvent-role** và chọn **Create role**.

**💡 Giải thích thêm**

Role này gắn **hai** policy:

| Policy | Cho phép |
|---|---|
| `LogAutoScalingEvent-policy` | `autoscaling:CompleteLifecycleAction` trên group của bạn |
| `AWSLambdaBasicExecutionRole` | Ghi log vào CloudWatch Logs |

---

## 3. Bước 2: Tạo Lambda function

**📘 Theo docs AWS**

Tạo một Lambda function làm target cho các sự kiện. Lambda function mẫu, viết bằng Node.js, được EventBridge gọi khi Amazon EC2 Auto Scaling phát ra một sự kiện khớp.

**Để tạo Lambda function**

1. Mở [trang Functions](https://console.aws.amazon.com/lambda/home#/functions) trên Lambda console.
2. Chọn **Create function**, **Author from scratch**.
3. Dưới **Basic information**, ở **Function name**, nhập **LogAutoScalingEvent**.
4. Ở **Runtime**, chọn **Node.js 18.x**.
5. Cuộn xuống và chọn **Change default execution role**, rồi ở **Execution role**, chọn **Use an existing role**.
6. Ở **Existing role**, chọn **LogAutoScalingEvent-role**.
7. Giữ nguyên các giá trị mặc định khác.
8. Chọn **Create function**. Bạn được đưa trở lại phần code và cấu hình của function.
9. Với function `LogAutoScalingEvent` vẫn đang mở trên console, dưới **Code source**, trong editor, dán code mẫu sau vào file tên index.mjs.

   ```javascript
   import { AutoScalingClient, CompleteLifecycleActionCommand } from "@aws-sdk/client-auto-scaling";
   export const handler = async(event) => {
     console.log('LogAutoScalingEvent');
     console.log('Received event:', JSON.stringify(event, null, 2));
     var autoscaling = new AutoScalingClient({ region: event.region });
     var eventDetail = event.detail;
     var params = {
       AutoScalingGroupName: eventDetail['AutoScalingGroupName'], /* required */
       LifecycleActionResult: 'CONTINUE', /* required */
       LifecycleHookName: eventDetail['LifecycleHookName'], /* required */
       InstanceId: eventDetail['EC2InstanceId'],
       LifecycleActionToken: eventDetail['LifecycleActionToken']
     };
     var response;
     const command = new CompleteLifecycleActionCommand(params);
     try {
       var data = await autoscaling.send(command);
       console.log(data); // successful response
       response = {
         statusCode: 200,
         body: JSON.stringify('SUCCESS'),
       };
     } catch (err) {
       console.log(err, err.stack); // an error occurred
       response = {
         statusCode: 500,
         body: JSON.stringify('ERROR'),
       };
     }
     return response;
   };
   ```

   Code này chỉ đơn giản ghi log sự kiện, để ở cuối tutorial bạn thấy một sự kiện xuất hiện trong CloudWatch Logs log stream gắn với Lambda function này.
10. Chọn **Deploy**.

**💡 Giải thích thêm**

Code làm 3 việc:

1. Ghi log toàn bộ `event` nhận được.
2. Lấy từ `event.detail` các trường `AutoScalingGroupName`, `LifecycleHookName`, `EC2InstanceId`, `LifecycleActionToken`.
3. Gọi `CompleteLifecycleActionCommand` với `LifecycleActionResult: 'CONTINUE'`. Thành công trả `200 SUCCESS`, lỗi trả `500 ERROR`.

Kết hợp với hook ở bước 4 (timeout 300 giây, default `ABANDON`): không có callback `CONTINUE` thì khi hết timeout, instance mới bị terminate.

---

## 4. Bước 3: Tạo EventBridge rule

**📘 Theo docs AWS**

Tạo một EventBridge rule để chạy Lambda function. Để biết thêm về cách dùng EventBridge, xem [Use EventBridge to handle Auto Scaling events](../11%20-%20Work%20with%20other%20services/11-08-00-automating-ec2-auto-scaling-with-eventbridge.md).

**Để tạo rule bằng console**

1. Mở [EventBridge console](https://console.aws.amazon.com/events/).
2. Ở navigation pane, chọn **Rules**.
3. Chọn **Create rule**.
4. Ở **Define rule detail**, làm như sau:
   1. Ở **Name**, nhập **LogAutoScalingEvent-rule**.
   2. Ở **Event bus**, chọn **default**. Khi một dịch vụ AWS trong account tạo ra sự kiện, sự kiện đó luôn đi tới default event bus của account.
   3. Ở **Rule type**, chọn **Rule with an event pattern**.
   4. Chọn **Next**.
5. Ở **Build event pattern**, làm như sau:
   1. Ở **Event source**, chọn **AWS events or EventBridge partner events**.
   2. Cuộn xuống **Event pattern**, và làm như sau:
      1. Ở **Event source**, chọn **AWS services**.
      2. Ở **AWS service**, chọn **Auto Scaling**.
      3. Ở **Event type**, chọn **Instance Launch and Terminate**.
      4. Mặc định, rule khớp với mọi sự kiện scale in hoặc scale out. Để tạo rule thông báo khi có sự kiện scale out và một instance bị đưa vào wait state do lifecycle hook, chọn **Specific instance event(s)** và chọn **EC2 Instance-launch Lifecycle Action**.
      5. Mặc định, rule khớp với mọi Auto Scaling group trong Region. Để rule khớp với một Auto Scaling group cụ thể, chọn **Specific group name(s)** và chọn group.
      6. Chọn **Next**.
6. Ở **Select target(s)**, làm như sau:
   1. Ở **Target types**, chọn **AWS service**.
   2. Ở **Select a target**, chọn **Lambda function**.
   3. Ở **Function**, chọn **LogAutoScalingEvent**.
   4. Chọn **Next** hai lần.
7. Trên trang **Review and create**, chọn **Create rule**.

**💡 Giải thích thêm**

| Thiết lập | Mặc định | Tutorial thu hẹp thành |
|---|---|---|
| Loại sự kiện | Mọi sự kiện scale in/scale out | **EC2 Instance-launch Lifecycle Action** |
| Group | Mọi group trong Region | **Specific group name(s)** → group của bạn |

---

## 5. Bước 4: Thêm lifecycle hook

**📘 Theo docs AWS**

Ở phần này, bạn thêm một lifecycle hook để Lambda chạy function trên instance khi launch.

**Để thêm lifecycle hook**

1. Mở [trang Auto Scaling groups](https://console.aws.amazon.com/ec2/v2/home?#AutoScalingGroups) của Amazon EC2 console.
2. Chọn check box cạnh Auto Scaling group. Một split pane mở ra ở cuối trang.
3. Ở pane dưới, trên tab **Instance management**, trong **Lifecycle hooks**, chọn **Create lifecycle hook**.
4. Để định nghĩa lifecycle hook cho scale out (instance launch), làm như sau:
   1. Ở **Lifecycle hook name**, nhập **LogAutoScalingEvent-hook**.
   2. Ở **Lifecycle transition**, chọn **Instance launch**.
   3. Ở **Heartbeat timeout**, nhập **300** cho số giây chờ callback từ Lambda function.
   4. Ở **Default result**, chọn **ABANDON**. Điều này nghĩa là Auto Scaling group sẽ terminate instance mới nếu hook timeout mà không nhận được callback từ Lambda function.
   5. (Tùy chọn) Để trống **Notification metadata**. Dữ liệu sự kiện AWS truyền tới EventBridge chứa mọi thông tin cần thiết để gọi Lambda function.
5. Chọn **Create**.

---

## 6. Bước 5: Kiểm thử và xác minh sự kiện

**📘 Theo docs AWS**

Để kiểm thử sự kiện, cập nhật Auto Scaling group bằng cách tăng desired capacity thêm 1. Lambda function được gọi trong vòng vài giây sau khi tăng desired capacity.

**Để tăng kích thước Auto Scaling group**

1. Mở [trang Auto Scaling groups](https://console.aws.amazon.com/ec2/v2/home?#AutoScalingGroups) của Amazon EC2 console.
2. Chọn check box cạnh Auto Scaling group để xem chi tiết ở pane dưới trong khi vẫn thấy các dòng đầu của pane trên.
3. Ở pane dưới, trên tab **Details**, chọn **Group details**, **Edit**.
4. Ở **Desired capacity**, tăng giá trị hiện tại thêm 1.
5. Chọn **Update**. Trong khi instance đang được launch, cột **Status** ở pane trên hiển thị trạng thái *Updating capacity*.

Sau khi tăng desired capacity, bạn có thể xác minh Lambda function đã được gọi.

**Để xem output của Lambda function**

1. Mở [trang Log groups](https://console.aws.amazon.com/cloudwatch/home#logs:) của CloudWatch console.
2. Chọn tên log group của Lambda function (`/aws/lambda/LogAutoScalingEvent`).
3. Chọn tên log stream để xem dữ liệu function cung cấp cho lifecycle action.

Tiếp theo, bạn có thể xác minh instance đã launch thành công dựa trên mô tả của scaling activity.

**Để xem scaling activity**

1. Quay lại trang **Auto Scaling groups** và chọn group của bạn.
2. Ở tab **Activity**, dưới **Activity history**, cột **Status** cho biết Auto Scaling group đã launch instance thành công hay chưa.
   - Nếu hành động thành công, scaling activity sẽ có trạng thái "Successful".
   - Nếu thất bại, sau khi chờ vài phút, bạn sẽ thấy một scaling activity có trạng thái "Cancelled" và status message "Instance failed to complete user's Lifecycle Action: Lifecycle Action with token e85eb647-4fe0-4909-b341-a6c42EXAMPLE was abandoned: Lifecycle Action Completed with ABANDON Result".

**Để giảm kích thước Auto Scaling group**

Nếu không cần instance thêm mà bạn launch cho bài test này, bạn có thể mở tab **Details** và giảm **Desired capacity** đi 1.

**💡 Giải thích thêm**

Hai chỗ để kiểm tra:

| Kiểm tra | Ở đâu | Thấy gì |
|---|---|---|
| Lambda đã chạy | CloudWatch Logs → `/aws/lambda/LogAutoScalingEvent` | Dữ liệu function ghi cho lifecycle action |
| Instance launch được | Tab **Activity** của group | "Successful" (hoặc "Cancelled" + message `... ABANDON Result` nếu lỗi) |

---

## 7. Bước 6: Dọn dẹp

**📘 Theo docs AWS**

Nếu bạn đã dùng xong các tài nguyên tạo riêng cho tutorial này, làm theo các bước sau để xóa chúng.

**Để xóa lifecycle hook**

1. Mở [trang Auto Scaling groups](https://console.aws.amazon.com/ec2/v2/home?#AutoScalingGroups) của Amazon EC2 console.
2. Chọn check box cạnh Auto Scaling group.
3. Trên tab **Instance management**, trong **Lifecycle hooks**, chọn lifecycle hook (`LogAutoScalingEvent-hook`).
4. Chọn **Actions**, **Delete**.
5. Chọn **Delete** lần nữa để xác nhận.

**Để xóa Amazon EventBridge rule**

1. Mở [trang Rules](https://console.aws.amazon.com/events/home?#/rules) trên Amazon EventBridge console.
2. Dưới **Event bus**, chọn event bus gắn với rule (`Default`).
3. Chọn check box cạnh rule (`LogAutoScalingEvent-rule`).
4. Chọn **Delete**.
5. Khi được hỏi xác nhận, gõ tên rule rồi chọn **Delete**.

Nếu bạn đã dùng xong function mẫu, hãy xóa nó. Bạn cũng có thể xóa log group lưu log của function, cùng execution role và permissions policy đã tạo.

**Để xóa Lambda function**

1. Mở [trang Functions](https://console.aws.amazon.com/lambda/home#/functions) trên Lambda console.
2. Chọn function (`LogAutoScalingEvent`).
3. Chọn **Actions**, **Delete**.
4. Khi được hỏi xác nhận, gõ **delete** để xác nhận xóa function rồi chọn **Delete**.

**Để xóa log group**

1. Mở [trang Log groups](https://console.aws.amazon.com/cloudwatch/home#logs:) của CloudWatch console.
2. Chọn log group của function (`/aws/lambda/LogAutoScalingEvent`).
3. Chọn **Actions**, **Delete log group(s)**.
4. Trong hộp thoại **Delete log group(s)**, chọn **Delete**.

**Để xóa execution role**

1. Mở [trang Roles](https://console.aws.amazon.com/iam/home?#/roles) của IAM console.
2. Chọn role của function (`LogAutoScalingEvent-role`).
3. Chọn **Delete**.
4. Khi được hỏi xác nhận, gõ tên role rồi chọn **Delete**.

**Để xóa IAM policy**

1. Mở [trang Policies](https://console.aws.amazon.com/iam/home?#/policies) của IAM console.
2. Chọn policy bạn đã tạo (`LogAutoScalingEvent-policy`).
3. Chọn **Actions**, **Delete**.
4. Khi được hỏi xác nhận, gõ tên policy rồi chọn **Delete**.

---

## 8. Tài nguyên liên quan

**📘 Theo docs AWS**

Các chủ đề liên quan sau có thể hữu ích khi bạn tạo EventBridge rule dựa trên sự kiện xảy ra với instance trong Auto Scaling group.

- [Use EventBridge to handle Auto Scaling events](../11%20-%20Work%20with%20other%20services/11-08-00-automating-ec2-auto-scaling-with-eventbridge.md). Phần này đưa ví dụ sự kiện cho các use case khác, gồm cả sự kiện scale in.
- [Add lifecycle hooks (console)](07-07-05-adding-lifecycle-hooks.md#1-thêm-lifecycle-hook-console). Quy trình này hướng dẫn thêm lifecycle hook cho cả scale out (instance launch) lẫn scale in (instance terminate hoặc quay về warm pool).

Để xem tutorial hướng dẫn dùng Instance Metadata Service (IMDS) để gọi hành động từ bên trong chính instance, xem [Tutorial: Use data script and instance metadata to retrieve lifecycle state](07-07-07-tutorial-lifecycle-hook-instance-metadata.md).

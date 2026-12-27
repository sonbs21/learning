# Create EventBridge rules for warm pool events

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Create EventBridge rules for warm pool events**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/warm-pool-events-eventbridge-rules.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên nút/mục trên console (**Create rule**, **Custom pattern (JSON editor)**…), *warm pool*, *target* giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [11-08-04-00-create-eventbridge-rules.md](11-08-04-00-create-eventbridge-rules.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Tạo event rule gọi một Lambda function](#1-tạo-event-rule-gọi-một-lambda-function)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Ví dụ sau tạo một EventBridge rule để gọi các hành động lập trình. Nó làm việc này mỗi lần Auto Scaling group của bạn phát ra event khi một instance mới được thêm vào warm pool.

Trước khi tạo rule, hãy tạo AWS Lambda function mà bạn muốn rule dùng làm target. Bạn phải chỉ định function này làm target cho rule. Quy trình sau chỉ đưa ra các bước tạo EventBridge rule hành động khi instance mới đi vào warm pool. Để xem tutorial nhập môn hướng dẫn tạo một Lambda function đơn giản được gọi khi một event đến khớp với rule, xem [Tutorial: Configure a lifecycle hook that invokes a Lambda function](../07%20-%20Auto%20Scaling%20groups/07-07-08-tutorial-lifecycle-hook-lambda.md).

Để biết thêm về việc tạo và làm việc với warm pool, xem [Decrease latency for applications with long boot times using warm pools](../07%20-%20Auto%20Scaling%20groups/07-08-00-ec2-auto-scaling-warm-pools.md).

---

## 1. Tạo event rule gọi một Lambda function

**📘 Theo docs AWS**

**Để tạo một event rule gọi một Lambda function**

1. Mở Amazon EventBridge console tại <https://console.aws.amazon.com/events/>.
2. Trong navigation pane, chọn **Rules**.
3. Chọn **Create rule**.
4. Ở **Define rule detail**, làm như sau:
   1. Nhập **Name** cho rule, và tùy chọn một mô tả.

      Một rule không được trùng tên với rule khác trong cùng Region và trên cùng event bus.
   2. Ở **Event bus**, chọn **default**. Khi một AWS service trong account của bạn tạo ra event, event đó luôn đi tới default event bus của account.
   3. Ở **Rule type**, chọn **Rule with an event pattern**.
   4. Chọn **Next**.
5. Ở **Build event pattern**, làm như sau:
   1. Ở **Event source**, chọn **AWS events or EventBridge partner events**.
   2. Ở **Event pattern**, chọn **Custom pattern (JSON editor)**, và dán pattern sau vào ô **Event pattern**, thay `my-asg` bằng tên Auto Scaling group của bạn.

      ```JSON
      {
        "source": [ "aws.autoscaling" ],
        "detail-type": [ "EC2 Instance-launch Lifecycle Action" ],
        "detail": {
            "AutoScalingGroupName": [ "my-asg" ],
            "Origin": [ "EC2" ],
            "Destination": [ "WarmPool" ]
         }
      }
      ```

      Để tạo rule khớp với các event khác, hãy sửa event pattern. Để biết thêm, xem [Example event patterns](11-08-03-warm-pools-eventbridge-events.md#2-event-pattern-mẫu).
   3. Chọn **Next**.
6. Ở **Select target(s)**, làm như sau:
   1. Ở **Target types**, chọn **AWS service**.
   2. Ở **Select a target**, chọn **Lambda function**.
   3. Ở **Function**, chọn function mà bạn muốn gửi event tới.
   4. (Tùy chọn) Ở **Configure version/alias**, nhập thiết lập version và alias cho Lambda function target.
   5. (Tùy chọn) Ở **Additional settings**, nhập các thiết lập bổ sung phù hợp với ứng dụng của bạn. Để biết thêm, xem [Creating Amazon EventBridge rules that react to events](https://docs.aws.amazon.com/eventbridge/latest/userguide/eb-create-rule.html) trong *Amazon EventBridge User Guide*.
   6. Chọn **Next**.
7. (Tùy chọn) Ở **Tags**, bạn có thể gán một hoặc nhiều tag cho rule, rồi chọn **Next**.
8. Ở **Review and create**, xem lại chi tiết rule và sửa nếu cần. Sau đó chọn **Create rule**.

**💡 Giải thích thêm**

So với rule instance refresh ở trang [11-08-04-01](11-08-04-01-monitor-events-eventbridge-sns.md), khác ở hai chỗ:

| | Instance refresh (11-08-04-01) | Warm pool (trang này) |
|---|---|---|
| Event pattern | Chọn trên form (**AWS services → Auto Scaling → Instance Refresh**) | **Custom pattern (JSON editor)** — vì warm pool không có predefined pattern |
| Target | **SNS topic** | **Lambda function** (phải tạo trước) |

Pattern dán vào lọc đúng 4 điều kiện: nguồn `aws.autoscaling`, loại `EC2 Instance-launch Lifecycle Action`, đúng group `my-asg`, và hướng đi `EC2` → `WarmPool` (instance mới vào warm pool).

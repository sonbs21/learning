# Use Amazon EventBridge rules to automate actions

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Use Amazon EventBridge rules to automate actions**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/create-eventbridge-rules.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *EventBridge rule*, *event pattern*, *target* giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [11-08-00-automating-ec2-auto-scaling-with-eventbridge.md](11-08-00-automating-ec2-auto-scaling-with-eventbridge.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Các trang con](#1-các-trang-con)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Khi Amazon EC2 Auto Scaling phát ra một event, một event notification được gửi tới Amazon EventBridge dưới dạng một file JSON. Bạn có thể viết một EventBridge rule để tự động hóa các hành động cần thực hiện khi một event pattern khớp với rule. Nếu EventBridge phát hiện một event pattern khớp với pattern được định nghĩa trong một rule, EventBridge gọi target (hoặc các target) được chỉ định trong rule.

Bạn có thể dùng các quy trình mẫu trong phần này làm điểm khởi đầu.

Bạn cũng có thể thấy các tài liệu sau hữu ích.

- Để thực hiện hành động tùy chỉnh trên instance khi chúng đang launch hoặc trước khi bị terminate bằng một Lambda function, xem [Tutorial: Configure a lifecycle hook that invokes a Lambda function](../07%20-%20Auto%20Scaling%20groups/07-07-08-tutorial-lifecycle-hook-lambda.md).
- Để gọi một Lambda function khi có API call được ghi log bằng CloudTrail, xem [Tutorial: Log AWS API calls using EventBridge](https://docs.aws.amazon.com/eventbridge/latest/userguide/eb-log-api-call.html) trong *Amazon EventBridge User Guide*.
- Để biết thêm về cách tạo event rule, xem [Creating Amazon EventBridge rules that react to events](https://docs.aws.amazon.com/eventbridge/latest/userguide/eb-create-rule.html) trong *Amazon EventBridge User Guide*.

**💡 Giải thích thêm**

```
Auto Scaling phát event (JSON) → EventBridge so với pattern của từng rule
                                 → khớp → gọi target(s) của rule đó
```

Hai trang con là hai quy trình mẫu: một rule gửi email qua SNS (instance refresh), một rule gọi Lambda (warm pool).

---

## 1. Các trang con

- [11-08-04-01 — Create EventBridge rules for instance refresh events](11-08-04-01-monitor-events-eventbridge-sns.md)
- [11-08-04-02 — Create EventBridge rules for warm pool events](11-08-04-02-warm-pool-events-eventbridge-rules.md)

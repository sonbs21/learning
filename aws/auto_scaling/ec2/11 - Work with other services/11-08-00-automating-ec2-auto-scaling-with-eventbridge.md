# Use EventBridge to handle Auto Scaling events

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Use EventBridge to handle Auto Scaling events**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/automating-ec2-auto-scaling-with-eventbridge.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *EventBridge*, *event*, *rule*, *target*, *event bus*, *topic* giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [11-00-ec2-auto-scaling-integrations.md](11-00-ec2-auto-scaling-integrations.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Các trang con](#1-các-trang-con)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Amazon EventBridge, trước đây gọi là CloudWatch Events, giúp bạn thiết lập các rule hướng sự kiện (event-driven) để giám sát tài nguyên và khởi chạy các hành động target sử dụng những AWS service khác.

Các event từ Amazon EC2 Auto Scaling được gửi tới EventBridge gần như theo thời gian thực. Bạn có thể tạo các EventBridge rule để gọi các hành động lập trình và notification nhằm phản hồi nhiều loại event trong số này. Ví dụ, khi instance đang trong quá trình launch hoặc terminate, bạn có thể gọi một AWS Lambda function để thực hiện một tác vụ đã cấu hình sẵn.

Target của EventBridge rule có thể bao gồm AWS Lambda function, Amazon SNS topic, API destination, event bus ở AWS account khác, và nhiều loại khác nữa. Để biết các target được hỗ trợ, xem [Amazon EventBridge targets](https://docs.aws.amazon.com/eventbridge/latest/userguide/eb-targets.html) trong *Amazon EventBridge User Guide*.

Hãy bắt đầu tạo EventBridge rule với một ví dụ dùng một Amazon SNS topic và một EventBridge rule. Khi đó, mỗi khi một user bắt đầu instance refresh, Amazon SNS sẽ thông báo cho bạn qua email mỗi lần một checkpoint được đạt tới. Để biết thêm, xem [Create EventBridge rules for instance refresh events](11-08-04-01-monitor-events-eventbridge-sns.md).

**💡 Giải thích thêm**

Luồng mà trang này mô tả:

```
Amazon EC2 Auto Scaling ──event (gần real-time)──► EventBridge
                                                      │ rule khớp event?
                                                      ▼
                                   target: Lambda / SNS topic / API destination /
                                           event bus ở account khác / ...
```

- **Rule** = điều kiện lọc event + target cần gọi khi khớp.
- Ví dụ khởi đầu trang gợi ý: rule bắt event "checkpoint reached" của instance refresh → gửi tới SNS topic → bạn nhận email.

---

## 1. Các trang con

- [11-08-01 — Amazon EC2 Auto Scaling event reference](11-08-01-ec2-auto-scaling-event-reference.md)
- [11-08-02 — Instance refresh example events and patterns](11-08-02-instance-refresh-eventbridge-events.md)
- [11-08-03 — Warm pool example events and patterns](11-08-03-warm-pools-eventbridge-events.md)
- [11-08-04 — Use Amazon EventBridge rules to automate actions](11-08-04-00-create-eventbridge-rules.md)

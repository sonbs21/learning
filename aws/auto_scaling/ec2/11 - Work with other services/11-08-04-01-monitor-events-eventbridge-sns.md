# Create EventBridge rules for instance refresh events

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Create EventBridge rules for instance refresh events**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/monitor-events-eventbridge-sns.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên nút/mục trên console (**Create rule**, **Event bus**…), *topic*, *subscription*, *endpoint* giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [11-08-04-00-create-eventbridge-rules.md](11-08-04-00-create-eventbridge-rules.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Tạo Amazon SNS topic](#1-tạo-amazon-sns-topic)
2. [Subscribe vào Amazon SNS topic](#2-subscribe-vào-amazon-sns-topic)
3. [Xác nhận Amazon SNS subscription](#3-xác-nhận-amazon-sns-subscription)
4. [Định tuyến event tới Amazon SNS topic](#4-định-tuyến-event-tới-amazon-sns-topic)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Ví dụ sau tạo một EventBridge rule để gửi email notification. Nó làm việc này mỗi lần Auto Scaling group của bạn phát ra event khi một checkpoint được đạt tới trong quá trình instance refresh. Quy trình thiết lập email notification bằng Amazon SNS cũng được đưa vào. Để dùng Amazon SNS gửi email notification, trước tiên bạn phải tạo một *topic* rồi subscribe các địa chỉ email của mình vào topic đó.

Để biết thêm về tính năng instance refresh, xem [Use an instance refresh to update instances in an Auto Scaling group](../09%20-%20Replace%20your%20instances/09-01-00-asg-instance-refresh.md).

**💡 Giải thích thêm**

```
Instance refresh đạt checkpoint
  → event "EC2 Auto Scaling Instance Refresh Checkpoint Reached"
    → EventBridge rule (mục 4)
      → SNS topic (mục 1)
        → email đã subscribe và xác nhận (mục 2, 3)
```

---

## 1. Tạo Amazon SNS topic

**📘 Theo docs AWS**

SNS topic là một điểm truy cập logic, một kênh giao tiếp mà Auto Scaling group của bạn dùng để gửi notification. Bạn tạo topic bằng cách chỉ định tên cho nó.

Tên topic phải đáp ứng các yêu cầu sau:

- Có 1–256 ký tự
- Chứa chữ cái ASCII hoa và thường, chữ số, dấu gạch dưới hoặc dấu gạch nối

Để biết thêm, xem [Creating an Amazon SNS topic](https://docs.aws.amazon.com/sns/latest/dg/sns-create-topic.html) trong *Amazon Simple Notification Service Developer Guide*.

---

## 2. Subscribe vào Amazon SNS topic

**📘 Theo docs AWS**

Để nhận notification mà Auto Scaling group gửi tới topic, bạn phải subscribe một endpoint vào topic. Trong quy trình này, ở **Endpoint**, hãy chỉ định địa chỉ email nơi bạn muốn nhận notification từ Amazon EC2 Auto Scaling.

Để biết thêm, xem [Subscribing to an Amazon SNS topic](https://docs.aws.amazon.com/sns/latest/dg/sns-create-subscribe-endpoint-to-topic.html) trong *Amazon Simple Notification Service Developer Guide*.

---

## 3. Xác nhận Amazon SNS subscription

**📘 Theo docs AWS**

Amazon SNS gửi một email xác nhận tới địa chỉ email bạn đã chỉ định ở bước trước.

Hãy chắc chắn bạn mở email từ AWS Notifications và chọn link để xác nhận subscription trước khi tiếp tục bước tiếp theo.

Bạn sẽ nhận được một thông điệp xác nhận từ AWS. Amazon SNS giờ đã được cấu hình để nhận notification và gửi notification dưới dạng email tới địa chỉ email bạn đã chỉ định.

**💡 Giải thích thêm**

Chưa bấm link xác nhận thì subscription chưa có hiệu lực — trang yêu cầu xác nhận **trước** khi sang bước tạo rule.

---

## 4. Định tuyến event tới Amazon SNS topic

**📘 Theo docs AWS**

Tạo một rule khớp với các event được chọn và định tuyến chúng tới Amazon SNS topic để thông báo cho các địa chỉ email đã subscribe.

**Để tạo một rule gửi notification tới Amazon SNS topic**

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
   2. Ở **Event pattern**, làm như sau:
      1. Ở **Event source**, chọn **AWS services**.
      2. Ở **AWS service**, chọn **Auto Scaling**.
      3. Ở **Event type**, chọn **Instance Refresh**.
      4. Mặc định, rule khớp với mọi event instance refresh. Để tạo rule thông báo cho bạn khi một checkpoint được đạt tới trong instance refresh, chọn **Specific instance event(s)** và chọn **EC2 Auto Scaling Instance Refresh Checkpoint Reached**.
      5. Mặc định, rule khớp với mọi Auto Scaling group trong Region. Để rule khớp với một Auto Scaling group cụ thể, chọn **Specific group name(s)** và chọn một hoặc nhiều Auto Scaling group.
      6. Chọn **Next**.
6. Ở **Select target(s)**, làm như sau:
   1. Ở **Target types**, chọn **AWS service**.
   2. Ở **Select a target**, chọn **SNS topic**.
   3. Ở **Topic**, chọn Amazon SNS topic của bạn.
   4. (Tùy chọn) Dưới **Additional settings**, bạn có thể cấu hình thêm các thiết lập khác. Để biết thêm, xem [Creating Amazon EventBridge rules that react to events](https://docs.aws.amazon.com/eventbridge/latest/userguide/eb-create-rule.html) trong *Amazon EventBridge User Guide*.
   5. Chọn **Next**.
7. (Tùy chọn) Ở **Tags**, bạn có thể gán một hoặc nhiều tag cho rule, rồi chọn **Next**.
8. Ở **Review and create**, xem lại chi tiết rule và sửa nếu cần. Sau đó chọn **Create rule**.

**💡 Giải thích thêm**

| Bước | Chọn gì | Vì sao |
|---|---|---|
| Event bus | **default** | Event từ AWS service trong account luôn đi vào default bus |
| Rule type | **Rule with an event pattern** | Lọc theo nội dung event |
| AWS service / Event type | **Auto Scaling** / **Instance Refresh** | Instance refresh có form chọn sẵn trên console |
| Specific instance event(s) | **…Checkpoint Reached** | Mặc định rule bắt **mọi** event instance refresh |
| Specific group name(s) | group của bạn | Mặc định rule bắt **mọi** group trong Region |
| Target | **SNS topic** đã tạo ở mục 1 | Để email được gửi đi |

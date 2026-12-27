# Complete a lifecycle action in an Auto Scaling group

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Complete a lifecycle action in an Auto Scaling group**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/completing-lifecycle-hooks.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Lệnh CLI và tham số giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [07-07-00-lifecycle-hooks.md](07-07-00-lifecycle-hooks.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Hoàn tất lifecycle action (thủ công)](#1-hoàn-tất-lifecycle-action-thủ-công)
2. [Hoàn tất lifecycle action (tự động)](#2-hoàn-tất-lifecycle-action-tự-động)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Khi Auto Scaling group phản ứng với một sự kiện vòng đời, nó đưa instance vào wait state và gửi thông báo sự kiện. Bạn có thể thực hiện hành động tùy chỉnh trong khi instance ở wait state.

Hoàn tất lifecycle action với kết quả `CONTINUE` có ích nếu bạn làm xong trước khi hết timeout. Nếu bạn không hoàn tất lifecycle action, sau khi hết timeout, lifecycle hook chuyển sang trạng thái bạn đã chỉ định ở **Default result**.

**💡 Giải thích thêm**

| Bạn làm gì | Kết quả |
|---|---|
| Gọi `complete-lifecycle-action` với `CONTINUE` trước khi hết timeout | Instance đi tiếp ngay, không phải chờ hết timeout |
| Không làm gì | Hết timeout → theo **Default result** của hook |

---

## 1. Hoàn tất lifecycle action (thủ công)

**📘 Theo docs AWS**

Quy trình sau dành cho command line interface và **không** được hỗ trợ trên console. Thông tin cần thay thế, như instance ID hoặc tên Auto Scaling group, được viết nghiêng ở trang gốc.

**Để hoàn tất lifecycle action (AWS CLI)**

1. Nếu cần thêm thời gian để hoàn tất hành động tùy chỉnh, dùng lệnh [record-lifecycle-action-heartbeat](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/record-lifecycle-action-heartbeat.html) để khởi động lại khoảng timeout và giữ instance ở wait state. Ví dụ, nếu khoảng timeout là một giờ, và bạn gọi lệnh này sau 30 phút, instance ở wait state thêm một giờ nữa, tức tổng cộng 90 phút.

   Bạn có thể chỉ định lifecycle action token bạn nhận được trong [thông báo](07-07-02-prepare-for-lifecycle-notifications.md#6-ví-dụ-message-thông-báo), như trong lệnh sau.

   ```bash
   aws autoscaling record-lifecycle-action-heartbeat --lifecycle-hook-name my-launch-hook \
     --auto-scaling-group-name my-asg --lifecycle-action-token bcd2f1b8-9a78-44d3-8a7a-4dd07d7cf635
   ```

   Hoặc, bạn có thể chỉ định ID của instance mà bạn nhận được trong [thông báo](07-07-02-prepare-for-lifecycle-notifications.md#6-ví-dụ-message-thông-báo), như trong lệnh sau.

   ```bash
   aws autoscaling record-lifecycle-action-heartbeat --lifecycle-hook-name my-launch-hook \
     --auto-scaling-group-name my-asg --instance-id i-1a2b3c4d
   ```
2. Nếu bạn hoàn tất hành động tùy chỉnh trước khi hết timeout, dùng lệnh [complete-lifecycle-action](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/complete-lifecycle-action.html) để Auto Scaling group có thể tiếp tục launch hoặc terminate instance. Bạn có thể chỉ định lifecycle action token, như trong lệnh sau.

   ```bash
   aws autoscaling complete-lifecycle-action --lifecycle-action-result CONTINUE \
     --lifecycle-hook-name my-launch-hook --auto-scaling-group-name my-asg \
     --lifecycle-action-token bcd2f1b8-9a78-44d3-8a7a-4dd07d7cf635
   ```

   Hoặc, bạn có thể chỉ định ID của instance, như trong lệnh sau.

   ```bash
   aws autoscaling complete-lifecycle-action --lifecycle-action-result CONTINUE \
     --instance-id i-1a2b3c4d --lifecycle-hook-name my-launch-hook \
     --auto-scaling-group-name my-asg
   ```

**💡 Giải thích thêm**

- Chỉ làm được bằng **CLI**, không có trên console.
- Ví dụ heartbeat của trang: timeout 1 giờ, gọi heartbeat ở phút 30 → đồng hồ chạy lại 1 giờ từ phút 30 → tổng 90 phút ở wait state.
- Cả hai lệnh đều xác định instance bằng **một trong hai** cách: lifecycle action token (`--lifecycle-action-token`) hoặc instance ID (`--instance-id`). Cả hai giá trị đều có trong thông báo bạn nhận được.

---

## 2. Hoàn tất lifecycle action (tự động)

**📘 Theo docs AWS**

Nếu bạn có user data script cấu hình instance sau khi chúng launch, bạn không cần hoàn tất lifecycle action thủ công. Bạn có thể thêm lệnh [complete-lifecycle-action](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/complete-lifecycle-action.html) vào script. Script có thể lấy instance ID từ instance metadata và báo cho Amazon EC2 Auto Scaling khi các bootstrap script đã chạy thành công.

Nếu chưa làm, hãy cập nhật script để lấy instance ID của instance từ instance metadata. Để biết thêm, xem [Retrieve instance metadata](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/instancedata-data-retrieval.html) trong *Amazon EC2 User Guide*.

Nếu dùng Lambda, bạn cũng có thể thiết lập một callback trong code của function để cho vòng đời của instance tiếp tục nếu hành động tùy chỉnh thành công. Để biết thêm, xem [Tutorial: Configure a lifecycle hook that invokes a Lambda function](07-07-08-tutorial-lifecycle-hook-lambda.md).

**💡 Giải thích thêm**

Hai cách tự động hoàn tất lifecycle action mà trang nêu:

| Ở đâu | Cách làm |
|---|---|
| User data script | Lấy instance ID từ instance metadata → gọi `complete-lifecycle-action` khi bootstrap xong |
| Lambda function | Callback trong code function để vòng đời instance tiếp tục khi hành động thành công |

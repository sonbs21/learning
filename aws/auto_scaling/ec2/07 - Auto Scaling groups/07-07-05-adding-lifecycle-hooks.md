# Add lifecycle hooks to your Auto Scaling group

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Add lifecycle hooks to your Auto Scaling group**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/adding-lifecycle-hooks.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên trường trên console (**Heartbeat timeout**, **Default result**…), lệnh CLI và tham số giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [07-07-00-lifecycle-hooks.md](07-07-00-lifecycle-hooks.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Thêm lifecycle hook (console)](#1-thêm-lifecycle-hook-console)
2. [Thêm lifecycle hook (AWS CLI)](#2-thêm-lifecycle-hook-aws-cli)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Để đưa instance của Auto Scaling vào wait state và thực hiện hành động tùy chỉnh trên chúng, bạn có thể thêm lifecycle hook vào Auto Scaling group. Hành động tùy chỉnh được thực hiện khi instance launch hoặc trước khi chúng terminate. Instance ở wait state cho tới khi bạn hoàn tất lifecycle action, hoặc tới khi hết timeout.

Sau khi tạo Auto Scaling group từ AWS Management Console, bạn có thể thêm một hoặc nhiều lifecycle hook vào group, tối đa tổng cộng **50** lifecycle hook. Bạn cũng có thể dùng AWS CLI, CloudFormation hoặc SDK để thêm lifecycle hook vào Auto Scaling group ngay khi đang tạo group.

Mặc định, khi bạn thêm lifecycle hook trên console, Amazon EC2 Auto Scaling gửi thông báo sự kiện vòng đời tới Amazon EventBridge. Dùng EventBridge hoặc user data script là best practice được khuyến nghị. Để tạo lifecycle hook gửi thông báo trực tiếp tới Amazon SNS, Amazon SQS hoặc AWS Lambda, bạn có thể dùng lệnh [put-lifecycle-hook](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/put-lifecycle-hook.html), như trong các ví dụ của chủ đề này.

**💡 Giải thích thêm**

- Tối đa **50** lifecycle hook cho một group.
- Console: thêm hook **sau** khi group đã được tạo, thông báo đi EventBridge.
- CLI/CloudFormation/SDK: thêm được ngay **lúc tạo** group, và có thể gửi thẳng tới SNS/SQS/Lambda.

---

## 1. Thêm lifecycle hook (console)

**📘 Theo docs AWS**

Làm theo các bước sau để thêm lifecycle hook vào Auto Scaling group. Để thêm lifecycle hook cho scale out (instance launch) và scale in (instance terminate hoặc quay về warm pool), bạn phải tạo **hai hook riêng biệt**.

Trước khi bắt đầu, hãy xác nhận bạn đã thiết lập hành động tùy chỉnh khi cần, như mô tả trong [Prepare to add a lifecycle hook to your Auto Scaling group](07-07-02-prepare-for-lifecycle-notifications.md).

**Để thêm lifecycle hook cho scale out**

1. Mở Amazon EC2 console tại <https://console.aws.amazon.com/ec2/>, và chọn **Auto Scaling Groups** ở navigation pane.
2. Chọn check box cạnh Auto Scaling group. Một split pane mở ra ở cuối trang.
3. Ở tab **Instance management**, trong **Lifecycle hooks**, chọn **Create lifecycle hook**.
4. Để định nghĩa lifecycle hook cho scale out (instance launch), làm như sau:
   1. Ở **Lifecycle hook name**, đặt tên cho lifecycle hook.
   2. Ở **Lifecycle transition**, chọn **Instance launch**.
   3. Ở **Heartbeat timeout**, chỉ định khoảng thời gian, tính bằng giây, mà instance ở wait state khi scale out trước khi hook timeout. Khoảng giá trị là từ `30` tới `7200` giây. Đặt timeout dài cho hành động tùy chỉnh nhiều thời gian hơn để hoàn tất. Sau đó, nếu bạn làm xong trước khi hết timeout, hãy gửi lệnh [complete-lifecycle-action](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/complete-lifecycle-action.html) để cho phép instance chuyển sang trạng thái tiếp theo.
   4. Ở **Default result**, chỉ định hành động cần thực hiện khi lifecycle hook hết timeout hoặc khi có lỗi bất ngờ. Bạn có thể chọn **CONTINUE** hoặc **ABANDON**.
      - Nếu chọn **CONTINUE**, Auto Scaling group có thể tiếp tục với các lifecycle hook khác rồi đưa instance vào hoạt động (in service).
      - Nếu chọn **ABANDON**, Auto Scaling group dừng mọi hành động còn lại và terminate instance ngay.
   5. (Tùy chọn) Ở **Notification metadata**, chỉ định thông tin khác bạn muốn đưa vào khi Amazon EC2 Auto Scaling gửi message tới notification target.
5. Chọn **Create**.

**Để thêm lifecycle hook cho scale in**

1. Chọn **Create lifecycle hook** để tiếp tục từ chỗ bạn dừng sau khi tạo lifecycle hook cho scale out.
2. Để định nghĩa lifecycle hook cho scale in (instance terminate hoặc quay về warm pool), làm như sau:
   1. Ở **Lifecycle hook name**, đặt tên cho lifecycle hook.
   2. Ở **Lifecycle transition**, chọn **Instance terminate**.
   3. Ở **Heartbeat timeout**, chỉ định khoảng thời gian, tính bằng giây, mà instance ở wait state khi scale out trước khi hook timeout. AWS khuyến nghị timeout ngắn từ `30` tới `120` giây, tùy theo bạn cần bao nhiêu thời gian để làm các việc cuối cùng, như lấy EC2 log từ CloudWatch.
   4. Ở **Default result**, chỉ định hành động Auto Scaling group thực hiện khi hết timeout hoặc nếu có lỗi bất ngờ. Cả **ABANDON** và **CONTINUE** đều để instance terminate.
      - Nếu chọn **CONTINUE**, Auto Scaling group có thể tiếp tục mọi hành động còn lại, như các lifecycle hook khác, trước khi terminate.
      - Nếu chọn **ABANDON**, Auto Scaling group terminate instance ngay.
   5. (Tùy chọn) Ở **Notification metadata**, chỉ định thông tin khác bạn muốn đưa vào khi Amazon EC2 Auto Scaling gửi message tới notification target.
3. Chọn **Create**.

**💡 Giải thích thêm**

So sánh hai hook trên console:

| Trường | Hook scale out | Hook scale in |
|---|---|---|
| **Lifecycle transition** | **Instance launch** | **Instance terminate** (gồm cả quay về warm pool) |
| **Heartbeat timeout** | 30–7200 giây; đặt dài để có thời gian, xong sớm thì gửi `complete-lifecycle-action` | Khuyến nghị ngắn: 30–120 giây |
| **Default result = CONTINUE** | Chạy các hook khác → đưa vào in service | Chạy các hành động còn lại (như hook khác) → terminate |
| **Default result = ABANDON** | Dừng mọi hành động → terminate ngay | Terminate ngay |

Ở bước Heartbeat timeout của hook scale in, trang gốc ghi "khi scale out". Bản dịch giữ nguyên câu chữ đó.

---

## 2. Thêm lifecycle hook (AWS CLI)

**📘 Theo docs AWS**

Tạo và cập nhật lifecycle hook bằng lệnh [put-lifecycle-hook](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/put-lifecycle-hook.html).

Để thực hiện hành động khi scale out, dùng lệnh sau.

```bash
aws autoscaling put-lifecycle-hook --lifecycle-hook-name my-launch-hook  \
  --auto-scaling-group-name my-asg \
  --lifecycle-transition autoscaling:EC2_INSTANCE_LAUNCHING
```

Để thực hiện hành động khi scale in, dùng lệnh sau thay thế.

```bash
aws autoscaling put-lifecycle-hook --lifecycle-hook-name my-termination-hook  \
  --auto-scaling-group-name my-asg \
  --lifecycle-transition autoscaling:EC2_INSTANCE_TERMINATING
```

Để nhận thông báo bằng Amazon SNS hoặc Amazon SQS, thêm các tùy chọn `--notification-target-arn` và `--role-arn`. Để nhận thông báo bằng AWS Lambda, thêm `--notification-target-arn`.

Ví dụ sau tạo một lifecycle hook chỉ định một SNS topic tên `my-sns-topic` làm notification target.

```bash
aws autoscaling put-lifecycle-hook --lifecycle-hook-name my-termination-hook  \
  --auto-scaling-group-name my-asg \
  --lifecycle-transition autoscaling:EC2_INSTANCE_TERMINATING \
  --notification-target-arn arn:aws:sns:region:123456789012:my-sns-topic \
  --role-arn arn:aws:iam::123456789012:role/my-notification-role
```

Topic nhận được một thông báo test với cặp key-value sau.

```json
"Event": "autoscaling:TEST_NOTIFICATION"
```

Mặc định, lệnh [put-lifecycle-hook](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/put-lifecycle-hook.html) tạo lifecycle hook với heartbeat timeout `3600` giây (một giờ).

Để đổi heartbeat timeout của một lifecycle hook đang có, thêm tùy chọn `--heartbeat-timeout`, như trong ví dụ sau.

```bash
aws autoscaling put-lifecycle-hook --lifecycle-hook-name my-termination-hook \
  --auto-scaling-group-name my-asg --heartbeat-timeout 120
```

Nếu một instance đã ở wait state, bạn có thể ngăn lifecycle hook bị timeout bằng cách ghi nhận một heartbeat, dùng lệnh CLI [record-lifecycle-action-heartbeat](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/record-lifecycle-action-heartbeat.html). Lệnh này kéo dài khoảng timeout thêm đúng giá trị timeout bạn chỉ định khi tạo lifecycle hook. Nếu bạn làm xong trước khi hết timeout, bạn có thể gửi lệnh CLI [complete-lifecycle-action](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/complete-lifecycle-action.html) để cho phép instance chuyển sang trạng thái tiếp theo. Để biết thêm và xem ví dụ, xem [Complete a lifecycle action in an Auto Scaling group](07-07-06-completing-lifecycle-hooks.md).

**💡 Giải thích thêm**

| Notification target | Tùy chọn cần thêm vào `put-lifecycle-hook` |
|---|---|
| SNS hoặc SQS | `--notification-target-arn` + `--role-arn` |
| Lambda | Chỉ `--notification-target-arn` |

- `--lifecycle-transition`: `autoscaling:EC2_INSTANCE_LAUNCHING` (scale out) hoặc `autoscaling:EC2_INSTANCE_TERMINATING` (scale in).
- Heartbeat timeout mặc định trên CLI: `3600` giây. Đổi bằng `--heartbeat-timeout`.
- `put-lifecycle-hook` dùng cho **cả** tạo mới lẫn cập nhật hook.
- Hai lệnh làm việc với một instance đang ở wait state:

| Lệnh | Tác dụng |
|---|---|
| `record-lifecycle-action-heartbeat` | Kéo dài thêm một khoảng heartbeat timeout |
| `complete-lifecycle-action` | Xong sớm, cho instance đi tiếp |

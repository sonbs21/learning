# Scaling policy based on Amazon SQS

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Scaling policy based on Amazon SQS**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/as-using-sqs-queue.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *Backlog per instance*, *acceptable backlog per instance*, *queue attribute*, *instance scale-in protection*, tên attribute và lệnh CLI giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [08-06-00-as-scale-based-on-demand.md](08-06-00-as-scale-based-on-demand.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Dùng target tracking với metric đúng](#1-dùng-target-tracking-với-metric-đúng)
2. [Giới hạn](#2-giới-hạn)
3. [Amazon SQS và instance scale-in protection](#3-amazon-sqs-và-instance-scale-in-protection)
4. [Trang con](#4-trang-con)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

> **Quan trọng**
> Thông tin và các bước sau cho bạn thấy cách tính Amazon SQS queue backlog trên mỗi instance bằng queue attribute `ApproximateNumberOfMessages` trước khi publish nó như một custom metric lên CloudWatch. Tuy nhiên, giờ bạn có thể tiết kiệm chi phí và công sức publish metric của riêng mình bằng cách dùng metric math. Để biết thêm, xem [Create a target tracking scaling policy using metric math](08-06-01-03-ec2-auto-scaling-target-tracking-metric-math.md).

Bạn có thể scale Auto Scaling group để phản ứng với thay đổi tải hệ thống trong một Amazon Simple Queue Service (Amazon SQS) queue. Để tìm hiểu thêm về cách dùng Amazon SQS, xem [Amazon Simple Queue Service Developer Guide](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/).

Có một số kịch bản mà bạn có thể nghĩ tới việc scale theo hoạt động trong một Amazon SQS queue. Ví dụ, giả sử bạn có một web app cho phép người dùng upload ảnh và dùng chúng trực tuyến. Trong kịch bản này, mỗi ảnh cần được resize và encode trước khi có thể publish. App chạy trên các EC2 instance trong một Auto Scaling group, và được cấu hình để xử lý tốc độ upload thông thường của bạn. Các instance unhealthy bị terminate và thay thế để luôn duy trì số instance hiện tại. App đặt dữ liệu bitmap thô của ảnh vào một SQS queue để xử lý. Nó xử lý ảnh rồi publish ảnh đã xử lý ở nơi người dùng có thể xem. Kiến trúc cho kịch bản này hoạt động tốt nếu số lượt upload ảnh không thay đổi theo thời gian. Nhưng nếu số lượt upload thay đổi theo thời gian, bạn có thể cân nhắc dùng dynamic scaling để scale capacity của Auto Scaling group.

**💡 Giải thích thêm**

```
người dùng upload ảnh → app đặt bitmap thô vào SQS queue
   → các EC2 instance trong Auto Scaling group lấy ra, resize + encode → publish
Lượt upload ổn định → số instance cố định là đủ
Lượt upload thay đổi → cân nhắc dynamic scaling theo queue
```

---

## 1. Dùng target tracking với metric đúng

**📘 Theo docs AWS**

Nếu bạn dùng target tracking scaling policy dựa trên một custom Amazon SQS queue metric, dynamic scaling có thể điều chỉnh theo đường cong nhu cầu của ứng dụng hiệu quả hơn. Để biết thêm về việc chọn metric cho target tracking, xem [Choose metrics](08-06-01-00-as-scaling-target-tracking.md#2-chọn-metric).

Để scale Auto Scaling group theo tỉ lệ với khối việc đang chờ trong queue, hãy dùng metric *backlog per instance*. Đặt target value là *acceptable backlog per instance* mà bạn muốn duy trì. Một policy chỉ nhắm vào số message trong queue không tính đến số instance đang có. Kết quả là nó có thể thêm nhiều instance hơn cần thiết trong khi queue đang được xả. Tính cả hai giá trị như sau:

- **Backlog per instance**: Để tính backlog per instance, bắt đầu với queue attribute `ApproximateNumberOfMessages` để xác định độ dài SQS queue (số message có sẵn để lấy ra khỏi queue). Chia số đó cho running capacity của fleet, với Auto Scaling group là số instance ở trạng thái `InService`, để có backlog per instance.
- **Acceptable backlog per instance**: Để tính target value, trước tiên xác định ứng dụng của bạn chấp nhận được độ trễ bao nhiêu. Sau đó, lấy giá trị độ trễ chấp nhận được chia cho thời gian trung bình một EC2 instance cần để xử lý một message.

Ví dụ, giả sử hiện bạn có một Auto Scaling group với 10 instance và số message hiển thị trong queue (`ApproximateNumberOfMessages`) là 1500. Nếu thời gian xử lý trung bình là 0,1 giây cho mỗi message và độ trễ dài nhất chấp nhận được là 10 giây, thì acceptable backlog per instance là 10 / 0,1, bằng 100 message. Nghĩa là 100 là target value cho target tracking policy. Khi backlog per instance đạt target value, một sự kiện scale-out sẽ xảy ra. Vì backlog per instance đã là 150 message (1500 message / 10 instance), group scale out, và scale out thêm năm instance để giữ tỉ lệ với target value.

Các quy trình sau minh họa cách publish custom metric và tạo target tracking scaling policy cấu hình Auto Scaling group scale dựa trên các phép tính này.

> **Quan trọng**
> Hãy nhớ, để giảm chi phí, hãy dùng metric math thay thế. Để biết thêm, xem [Create a target tracking scaling policy using metric math](08-06-01-03-ec2-auto-scaling-target-tracking-metric-math.md).

Cấu hình này có ba phần chính:

- Một Auto Scaling group quản lý các EC2 instance nhằm xử lý message từ một SQS queue.
- Một custom metric gửi tới Amazon CloudWatch đo số message trong queue trên mỗi EC2 instance trong Auto Scaling group.
- Một target tracking policy cấu hình Auto Scaling group scale dựa trên custom metric và một target value đã đặt. CloudWatch alarm kích hoạt scaling policy.

Sơ đồ sau minh họa kiến trúc của cấu hình này.

![Sơ đồ kiến trúc Amazon EC2 Auto Scaling dùng queue](https://docs.aws.amazon.com/autoscaling/ec2/userguide/images/sqs-as-custom-metric-diagram.png)

**💡 Giải thích thêm**

Hai công thức và ví dụ của trang:

| Đại lượng | Công thức | Ví dụ |
|---|---|---|
| Backlog per instance (giá trị metric) | `ApproximateNumberOfMessages` ÷ số instance `InService` | 1500 ÷ 10 = **150** |
| Acceptable backlog per instance (target value) | độ trễ chấp nhận được ÷ thời gian xử lý 1 message | 10 ÷ 0,1 = **100** |

150 > 100 → scale out; thêm 5 instance (lên 15, khi đó 1500 ÷ 15 = 100, đúng target).

Vì sao không nhắm thẳng vào số message: số đó không tính số instance, nên có thể thêm thừa instance trong lúc queue đang được xả.

---

## 2. Giới hạn

**📘 Theo docs AWS**

Bạn phải dùng AWS CLI hoặc SDK để publish custom metric lên CloudWatch. Sau đó bạn có thể theo dõi metric bằng AWS Management Console.

Trong các phần sau, bạn dùng AWS CLI cho các tác vụ cần làm. Ví dụ, để lấy dữ liệu metric phản ánh mức sử dụng hiện tại của queue, bạn dùng lệnh SQS [get-queue-attributes](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/sqs/get-queue-attributes.html).

---

## 3. Amazon SQS và instance scale-in protection

**📘 Theo docs AWS**

Các message chưa được xử lý vào lúc một instance bị terminate được trả lại SQS queue, nơi chúng có thể được xử lý bởi instance khác vẫn đang chạy. Với ứng dụng thực hiện các tác vụ chạy lâu, bạn có thể tùy chọn dùng instance scale-in protection để kiểm soát queue worker nào bị terminate khi Auto Scaling group scale in.

Pseudocode sau cho thấy một cách bảo vệ các worker process chạy lâu, dựa trên queue, khỏi bị terminate khi scale in.

```php
while (true)
{
  SetInstanceProtection(False);
  Work = GetNextWorkUnit();
  SetInstanceProtection(True);
  ProcessWorkUnit(Work);
  SetInstanceProtection(False);
}
```

Để biết thêm, xem [Design your applications to gracefully handle instance termination](08-08-04-gracefully-handle-instance-termination.md).

**💡 Giải thích thêm**

Vòng lặp của pseudocode:

| Bước | Protection | Ý nghĩa |
|---|---|---|
| Chờ lấy việc (`GetNextWorkUnit`) | Tắt | Đang rảnh → có thể bị scale in |
| Xử lý việc (`ProcessWorkUnit`) | **Bật** | Đang bận → không bị scale in chọn terminate |
| Xong việc | Tắt | Rảnh lại |

Nếu instance bị terminate, message chưa xử lý xong được trả lại queue cho instance khác; protection dùng để kiểm soát worker nào bị terminate khi chạy tác vụ lâu.

---

## 4. Trang con

- [08-06-04-01 — Configure scaling based on Amazon SQS](08-06-04-01-scale-sqs-queue-cli.md)

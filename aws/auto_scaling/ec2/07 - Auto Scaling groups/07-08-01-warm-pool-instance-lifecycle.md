# Use lifecycle hooks with a warm pool in Auto Scaling group

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Use lifecycle hooks with a warm pool in Auto Scaling group**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/warm-pool-instance-lifecycle.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên trạng thái (`Warmed:Pending:Wait`…), lifecycle action (`EC2_INSTANCE_LAUNCHING`…) và tên API giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [07-08-00-ec2-auto-scaling-warm-pools.md](07-08-00-ec2-auto-scaling-warm-pools.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Chuyển trạng thái vòng đời của instance trong warm pool](#1-chuyển-trạng-thái-vòng-đời-của-instance-trong-warm-pool)
2. [Các notification target được hỗ trợ](#2-các-notification-target-được-hỗ-trợ)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Instance trong warm pool duy trì vòng đời độc lập riêng, để giúp bạn tạo hành động tùy chỉnh phù hợp cho từng lần chuyển trạng thái. Vòng đời này được thiết kế để giúp bạn gọi hành động ở một dịch vụ target (ví dụ một Lambda function) trong khi instance vẫn đang khởi tạo và trước khi nó được đưa vào phục vụ.

> **Lưu ý**
> Các API operation bạn dùng để thêm, quản lý lifecycle hook và hoàn tất lifecycle action **không thay đổi**. Chỉ vòng đời instance thay đổi.

Để biết thêm về cách thêm lifecycle hook, xem [Add lifecycle hooks to your Auto Scaling group](07-07-05-adding-lifecycle-hooks.md). Để biết thêm về cách hoàn tất lifecycle action, xem [Complete a lifecycle action in an Auto Scaling group](07-07-06-completing-lifecycle-hooks.md).

Với instance **đi vào** warm pool, bạn có thể cần lifecycle hook vì một trong các lý do sau:

- Bạn muốn launch EC2 instance từ một AMI mất nhiều thời gian để khởi tạo xong.
- Bạn muốn chạy user data script để bootstrap EC2 instance.

> **Quan trọng**
> Ngay khi instance launch xong vào warm pool, Amazon EC2 Auto Scaling stop hoặc hibernate instance. Amazon EC2 Auto Scaling không chờ user data chạy xong, nên hành động stop hoặc hibernate có thể làm gián đoạn script vẫn đang chạy.
>
> Mặc định, cloud-init chỉ chạy user data ở lần boot đầu tiên. Script bị gián đoạn **không chạy lại** khi instance rời warm pool và vào phục vụ. Instance có thể tới trạng thái `InService` mà chưa chạy xong bootstrap script, và Amazon EC2 Auto Scaling báo instance là healthy.
>
> Để tránh bootstrap không hoàn chỉnh, dùng một trong các lựa chọn sau:
>
> - Thêm lifecycle hook cho lifecycle action `EC2_INSTANCE_LAUNCHING`. Khi đó instance ở trạng thái `Warmed:Pending:Wait` cho tới khi bootstrap script chạy xong và gọi `CompleteLifecycleAction`.
> - Đưa các bước bootstrap vào AMI để user data còn ít hoặc không còn việc gì phải làm.
> - Cấu hình user data chạy ở mọi lần boot, như mô tả ở [Prerequisites](07-08-00-ec2-auto-scaling-warm-pools.md#2-điều-kiện-tiên-quyết). Khi đó script chạy lại khi instance khởi động lại lúc rời warm pool.

Với instance **rời** warm pool, bạn có thể cần lifecycle hook vì một trong các lý do sau:

- Bạn có thể dùng thêm thời gian để chuẩn bị EC2 instance cho việc sử dụng. Ví dụ, bạn có thể có các service phải khởi động khi instance khởi động lại trước khi ứng dụng hoạt động đúng.
- Bạn muốn nạp sẵn dữ liệu cache để server mới không launch với cache rỗng.
- Bạn muốn đăng ký instance mới làm managed instance với dịch vụ quản lý cấu hình.

**💡 Giải thích thêm**

Rủi ro chính trang cảnh báo:

```
launch vào warm pool → user data bắt đầu chạy
        ↓ (không chờ user data)
stop / hibernate → script bị cắt ngang
        ↓ (cloud-init mặc định chỉ chạy lần boot đầu)
rời warm pool → script KHÔNG chạy lại → InService, báo healthy, nhưng bootstrap chưa xong
```

Ba cách tránh theo trang:

| Cách | Cơ chế |
|---|---|
| Hook `EC2_INSTANCE_LAUNCHING` | Giữ ở `Warmed:Pending:Wait` tới khi script gọi `CompleteLifecycleAction` |
| Đưa bootstrap vào AMI | User data gần như không còn việc |
| User data chạy mọi lần boot | Script chạy lại khi instance khởi động lại lúc rời pool |

Lý do cần hook:

| Chiều | Lý do trang nêu |
|---|---|
| Vào warm pool | AMI khởi tạo lâu; chạy user data để bootstrap |
| Rời warm pool | Cần thêm thời gian khởi động service; nạp sẵn cache; đăng ký với dịch vụ quản lý cấu hình |

---

## 1. Chuyển trạng thái vòng đời của instance trong warm pool

**📘 Theo docs AWS**

Một instance Auto Scaling có thể đi qua nhiều trạng thái trong vòng đời của nó.

Sơ đồ sau cho thấy việc chuyển giữa các trạng thái Auto Scaling khi bạn dùng warm pool:

![Các lần chuyển trạng thái vòng đời của instance trong warm pool.](https://docs.aws.amazon.com/autoscaling/ec2/userguide/images/warm-pools-lifecycle-diagram.png)

¹ Trạng thái này thay đổi theo thiết lập pool state của warm pool. Nếu pool state đặt là `Running`, trạng thái này là `Warmed:Running`. Nếu pool state đặt là `Hibernated`, trạng thái này là `Warmed:Hibernated`.

Khi thêm lifecycle hook, hãy cân nhắc những điều sau:

- Khi lifecycle hook được cấu hình cho lifecycle action `autoscaling:EC2_INSTANCE_LAUNCHING`, instance mới launch tạm dừng để thực hiện hành động tùy chỉnh lần đầu khi tới trạng thái `Warmed:Pending:Wait`, rồi một lần nữa khi instance khởi động lại và tới trạng thái `Pending:Wait`.
- Khi lifecycle hook được cấu hình cho lifecycle action `EC2_INSTANCE_TERMINATING`, instance đang terminate tạm dừng để thực hiện hành động tùy chỉnh khi tới trạng thái `Terminating:Wait`. Tuy nhiên, nếu bạn chỉ định instance reuse policy để trả instance về warm pool khi scale in thay vì terminate, thì instance đang quay về warm pool tạm dừng để thực hiện hành động tùy chỉnh ở trạng thái `Warmed:Pending:Wait` cho lifecycle action `EC2_INSTANCE_TERMINATING`.
- Nếu nhu cầu của ứng dụng làm cạn warm pool, Amazon EC2 Auto Scaling có thể launch instance thẳng vào Auto Scaling group miễn là group chưa đạt maximum capacity. Nếu instance launch thẳng vào group, chúng chỉ tạm dừng để thực hiện hành động tùy chỉnh ở trạng thái `Pending:Wait`.
- Để kiểm soát thời gian instance ở wait state trước khi chuyển sang trạng thái kế tiếp, hãy cấu hình hành động tùy chỉnh dùng lệnh **complete-lifecycle-action**. Với lifecycle hook, instance ở wait state cho tới khi bạn báo Amazon EC2 Auto Scaling rằng lifecycle action đã hoàn tất, hoặc cho tới khi hết timeout (mặc định một giờ).

Phần sau tóm tắt luồng của một sự kiện scale out.

![Sơ đồ luồng của một sự kiện scale out.](https://docs.aws.amazon.com/autoscaling/ec2/userguide/images/warm-pools-scale-out-event-diagram.png)

Khi instance tới wait state, Amazon EC2 Auto Scaling gửi một thông báo. Ví dụ các thông báo này có trong phần EventBridge của tài liệu. Để biết thêm, xem [Warm pool example events and patterns](../11%20-%20Work%20with%20other%20services/11-08-03-warm-pools-eventbridge-events.md).

**💡 Giải thích thêm**

Hook dừng instance ở đâu, theo đúng các điểm trang liệt kê:

| Lifecycle action | Tình huống | Dừng ở |
|---|---|---|
| `EC2_INSTANCE_LAUNCHING` | Instance mới, đi qua warm pool | `Warmed:Pending:Wait` (lần 1), rồi `Pending:Wait` khi khởi động lại (lần 2) |
| `EC2_INSTANCE_LAUNCHING` | Warm pool cạn, launch thẳng vào group | Chỉ `Pending:Wait` |
| `EC2_INSTANCE_TERMINATING` | Terminate bình thường | `Terminating:Wait` |
| `EC2_INSTANCE_TERMINATING` | Có instance reuse policy, quay về warm pool | `Warmed:Pending:Wait` |

Chú thích ¹ của sơ đồ: trạng thái "warmed" của instance trong pool phụ thuộc pool state, có thể là `Warmed:Stopped`, `Warmed:Running` hoặc `Warmed:Hibernated`.

---

## 2. Các notification target được hỗ trợ

**📘 Theo docs AWS**

Amazon EC2 Auto Scaling hỗ trợ định nghĩa bất kỳ mục nào sau đây làm notification target cho lifecycle notification:

- EventBridge rule
- Amazon SNS topic
- Amazon SQS queue
- AWS Lambda function

> **Quan trọng**
> Nếu bạn có user data (cloud-init) script trong launch template hoặc launch configuration để cấu hình instance khi launch, bạn không cần nhận thông báo để thực hiện hành động tùy chỉnh trên instance đang khởi động hoặc khởi động lại.

Các phần sau chứa link tới tài liệu mô tả cách cấu hình notification target:

**EventBridge rule** — Để chạy code khi Amazon EC2 Auto Scaling đưa instance vào wait state, bạn có thể tạo một EventBridge rule và chỉ định một Lambda function làm target. Để gọi các Lambda function khác nhau dựa trên các lifecycle notification khác nhau, bạn có thể tạo nhiều rule và gắn mỗi rule với một event pattern và Lambda function cụ thể. Để biết thêm, xem [Create EventBridge rules for warm pool events](../11%20-%20Work%20with%20other%20services/11-08-04-02-warm-pool-events-eventbridge-rules.md).

**Amazon SNS topic** — Để nhận thông báo khi instance bị đưa vào wait state, bạn tạo một Amazon SNS topic rồi thiết lập Amazon SNS message filtering để gửi lifecycle notification theo cách khác nhau dựa trên một message attribute. Để biết thêm, xem [Receive notifications using Amazon SNS](07-07-02-prepare-for-lifecycle-notifications.md#3-nhận-thông-báo-bằng-amazon-sns).

**Amazon SQS queue** — Để thiết lập một điểm nhận lifecycle notification, nơi consumer phù hợp có thể lấy và xử lý chúng, bạn có thể tạo một Amazon SQS queue và một queue consumer xử lý message từ SQS queue. Nếu bạn muốn queue consumer xử lý lifecycle notification theo cách khác nhau dựa trên một message attribute, bạn cũng phải thiết lập queue consumer phân tích message rồi hành động khi một attribute cụ thể khớp giá trị mong muốn. Để biết thêm, xem [Receive notifications using Amazon SQS](07-07-02-prepare-for-lifecycle-notifications.md#4-nhận-thông-báo-bằng-amazon-sqs).

**AWS Lambda function** — Để chạy code tùy chỉnh khi Amazon EC2 Auto Scaling đưa instance vào wait state, bạn có thể chỉ định một Lambda function làm notification target. Lambda function được gọi với dữ liệu lifecycle notification, cho phép bạn thực hiện hành động tùy chỉnh như cấu hình instance, thiết lập ứng dụng hoặc tích hợp với dịch vụ AWS khác. Bạn phải cấu hình resource-based policy của Lambda function để cho phép service-linked role của Auto Scaling gọi function. Để biết thêm, xem [Route notifications to AWS Lambda directly](07-07-02-prepare-for-lifecycle-notifications.md#5-chuyển-thông-báo-trực-tiếp-tới-aws-lambda).

**💡 Giải thích thêm**

| Target | Phân loại thông báo theo kiểu | Lưu ý của trang |
|---|---|---|
| EventBridge rule | Nhiều rule, mỗi rule một event pattern + Lambda | |
| SNS topic | SNS message filtering theo message attribute | |
| SQS queue | Consumer tự phân tích message và so attribute | |
| Lambda function | Gọi trực tiếp với dữ liệu notification | Resource-based policy phải cho service-linked role của Auto Scaling gọi function |

Đã có user data script cấu hình instance → không cần nhận thông báo cho instance đang khởi động hoặc khởi động lại.

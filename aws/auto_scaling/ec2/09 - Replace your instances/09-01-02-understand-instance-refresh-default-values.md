# Understand the default values for an instance refresh

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Understand the default values for an instance refresh**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/understand-instance-refresh-default-values.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *Instance refresh*, *desired configuration*, *skip matching*, *checkpoint*, *bake time*, *rollback*, *minimum/maximum healthy percentage*, *instance warmup*, tên tham số API và lệnh CLI giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [09-01-00-asg-instance-refresh.md](09-01-00-asg-instance-refresh.md)

---

## Mục lục

0. [Bảng giá trị mặc định](#0-bảng-giá-trị-mặc-định)
1. [Mô tả từng thiết lập](#1-mô-tả-từng-thiết-lập)

---

## 0. Bảng giá trị mặc định

**📘 Theo docs AWS**

Trước khi bắt đầu instance refresh, bạn có thể tùy chỉnh nhiều preference ảnh hưởng tới instance refresh. Một số giá trị mặc định của preference khác nhau tùy bạn dùng console hay command line (AWS CLI hoặc AWS SDK).

Bảng sau liệt kê giá trị mặc định của các thiết lập instance refresh.

| Thiết lập | AWS CLI hoặc AWS SDK | Amazon EC2 Auto Scaling console |
|---|---|---|
| CloudWatch alarm | Tắt (null) | Tắt |
| Auto rollback | Tắt (false) | Tắt |
| Bake time | 0 | 0 |
| Checkpoints | Tắt (false) | Tắt |
| Checkpoint delay | 1 giờ (3600 giây) | 1 giờ |
| Instance warmup | [Default instance warmup](../08%20-%20Scale%20your%20group/08-03-00-ec2-auto-scaling-default-instance-warmup.md) nếu đã định nghĩa, nếu không thì [health check grace period](../10%20-%20Monitor/10-01-02-health-check-grace-period.md). | [Default instance warmup](../08%20-%20Scale%20your%20group/08-03-00-ec2-auto-scaling-default-instance-warmup.md) nếu đã định nghĩa, nếu không thì [health check grace period](../10%20-%20Monitor/10-01-02-health-check-grace-period.md). |
| Maximum healthy percentage | Tùy instance maintenance policy. Nếu không có instance maintenance policy, mặc định là 100 phần trăm (null). | Tùy instance maintenance policy. Nếu không có instance maintenance policy, mặc định là 100 phần trăm (null). |
| Minimum healthy percentage | Tùy instance maintenance policy. Nếu không có instance maintenance policy, mặc định là 90 phần trăm. | Tùy instance maintenance policy. Nếu không có instance maintenance policy, mặc định là 90 phần trăm. |
| Scale-in protected instances | Wait | Ignore |
| Skip matching | Tắt (false) | **Bật** |
| Standby instances | Wait | Ignore |

**💡 Giải thích thêm**

Ba thiết lập có mặc định **khác nhau** giữa CLI/SDK và console:

| Thiết lập | CLI/SDK | Console |
|---|---|---|
| Scale-in protected instances | Wait | Ignore |
| Skip matching | Tắt | Bật |
| Standby instances | Wait | Ignore |

---

## 1. Mô tả từng thiết lập

**📘 Theo docs AWS**

Mô tả từng thiết lập như sau:

**CloudWatch alarm (`AlarmSpecification`)**

Đặc tả CloudWatch alarm. CloudWatch alarm có thể dùng để phát hiện vấn đề và làm thao tác thất bại nếu một alarm chuyển sang trạng thái `ALARM`. Để biết thêm, xem [Start an instance refresh with auto rollback](09-01-07-instance-refresh-rollback.md#3-bắt-đầu-instance-refresh-với-auto-rollback).

**Auto rollback (`AutoRollback`)**

Kiểm soát việc Amazon EC2 Auto Scaling có rollback Auto Scaling group về cấu hình trước đó hay không nếu instance refresh thất bại. Để biết thêm, xem [Undo changes with a manual or auto rollback](09-01-07-instance-refresh-rollback.md).

**Bake time (`BakeTime`)**

Khoảng thời gian chờ ở cuối instance refresh trước khi instance refresh được xem là hoàn tất.

**Checkpoints (`CheckpointPercentages`)**

Kiểm soát việc Amazon EC2 Auto Scaling có thay instance theo giai đoạn hay không. Việc này hữu ích nếu bạn cần kiểm tra instance trước khi thay mọi instance. Để biết thêm, xem [Add checkpoints to an instance refresh](09-01-09-00-asg-adding-checkpoints-instance-refresh.md).

**Checkpoint delay (`CheckpointDelay`)**

Khoảng thời gian, tính bằng giây, chờ sau một checkpoint trước khi tiếp tục. Để biết thêm, xem [Add checkpoints to an instance refresh](09-01-09-00-asg-adding-checkpoints-instance-refresh.md).

**Instance warmup (`InstanceWarmup`)**

Một khoảng thời gian, tính bằng giây, trong đó Amazon EC2 Auto Scaling chờ tới khi một instance mới được xem là đã khởi tạo xong trước khi chuyển sang thay instance tiếp theo. Nếu bạn đã định nghĩa đúng default instance warmup cho Auto Scaling group, bạn không cần đổi instance warmup (trừ khi muốn ghi đè giá trị mặc định). Để biết thêm, xem [Set the default instance warmup for an Auto Scaling group](../08%20-%20Scale%20your%20group/08-03-00-ec2-auto-scaling-default-instance-warmup.md).

**Maximum healthy percentage (`MaxHealthyPercentage`)**

Tỉ lệ phần trăm desired capacity của Auto Scaling group mà group có thể tăng lên khi thay instance.

**Minimum healthy percentage (`MinHealthyPercentage`)**

Tỉ lệ phần trăm desired capacity của Auto Scaling group phải in service, healthy, và sẵn sàng dùng trước khi thao tác có thể tiếp tục.

**Scale-in protected instances (`ScaleInProtectedInstances`)**

Kiểm soát việc Amazon EC2 Auto Scaling làm gì nếu phát hiện instance được bảo vệ khỏi scale in. Để biết thêm về các instance này, xem [Use instance scale-in protection to control instance termination](../08%20-%20Scale%20your%20group/08-08-03-ec2-auto-scaling-instance-protection.md).

Amazon EC2 Auto Scaling cung cấp các tùy chọn sau:

- **Replace** (`Refresh`) – Thay các instance được bảo vệ khỏi scale in.
- **Ignore** (`Ignore`) – Bỏ qua các instance được bảo vệ khỏi scale in và tiếp tục thay các instance không được bảo vệ.
- **Wait** (`Wait`) – Chờ một giờ để bạn gỡ scale-in protection. Nếu bạn không gỡ, instance refresh thất bại.

**Skip matching (`SkipMatching`)**

Kiểm soát việc Amazon EC2 Auto Scaling có bỏ qua việc thay các instance khớp desired configuration hay không. Nếu không chỉ định desired configuration, nó bỏ qua việc thay các instance có cùng launch template và instance type mà Auto Scaling group đang dùng trước khi instance refresh bắt đầu. Để biết thêm, xem [Use an instance refresh with skip matching](09-01-08-asg-instance-refresh-skip-matching.md).

**Standby instances (`StandbyInstances`)**

Kiểm soát việc Amazon EC2 Auto Scaling làm gì nếu phát hiện instance ở trạng thái `Standby`. Để biết thêm về các instance này, xem [Temporarily remove instances from your Auto Scaling group](../07%20-%20Auto%20Scaling%20groups/07-12-as-enter-exit-standby.md).

Amazon EC2 Auto Scaling cung cấp các tùy chọn sau:

- **Terminate** (`Terminate`) – Terminate các instance ở `Standby`.
- **Ignore** (`Ignore`) – Bỏ qua các instance ở `Standby` và tiếp tục thay các instance ở trạng thái `InService`.

**💡 Giải thích thêm**

- Trang gốc chỉ liệt kê hai tùy chọn **Terminate** và **Ignore** cho `StandbyInstances`, dù bảng ở mục 0 ghi mặc định CLI/SDK là **Wait**. Bản dịch giữ đúng như trang gốc.
- Tóm tắt các tùy chọn:

| Thiết lập | Tùy chọn |
|---|---|
| `ScaleInProtectedInstances` | `Refresh` (thay), `Ignore` (bỏ qua), `Wait` (chờ 1 giờ rồi thất bại) |
| `StandbyInstances` | `Terminate`, `Ignore` (+ `Wait` theo bảng mặc định) |

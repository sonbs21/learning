# Instance maintenance policy for Auto Scaling group

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Instance maintenance policy for Auto Scaling group**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/instance-maintenance-policy-overview-and-considerations.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tùy chọn trên console (**Launch before terminating**, **Terminate and launch**, **Custom policy**) giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [07-06-00-ec2-auto-scaling-instance-maintenance-policy.md](07-06-00-ec2-auto-scaling-instance-maintenance-policy.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Tổng quan](#1-tổng-quan)
2. [Khái niệm cốt lõi](#2-khái-niệm-cốt-lõi)
3. [Instance warmup](#3-instance-warmup)
4. [Health check grace period](#4-health-check-grace-period)
5. [Scale Auto Scaling group](#5-scale-auto-scaling-group)
6. [Kịch bản ví dụ](#6-kịch-bản-ví-dụ)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Chủ đề này tổng quan các tùy chọn có sẵn và mô tả những điều cần cân nhắc khi bạn tạo một instance maintenance policy.

---

## 1. Tổng quan

**📘 Theo docs AWS**

Khi bạn tạo instance maintenance policy cho Auto Scaling group, policy này ảnh hưởng tới các sự kiện của Amazon EC2 Auto Scaling khiến instance bị thay thế. Kết quả là hành vi thay thế nhất quán hơn trong cùng một Auto Scaling group. Nó cũng cho phép bạn tối ưu group theo hướng availability hoặc chi phí tùy nhu cầu.

Trên console, có các tùy chọn cấu hình sau:

- **Launch before terminating** – Một instance mới phải được provision trước, rồi instance đang có mới được terminate. Cách này phù hợp với ứng dụng ưu tiên availability hơn tiết kiệm chi phí.
- **Terminate and launch** – Instance mới được provision **cùng lúc** với việc terminate instance đang có. Cách này phù hợp với ứng dụng ưu tiên tiết kiệm chi phí hơn availability. Nó cũng phù hợp với ứng dụng không nên launch nhiều capacity hơn mức hiện có, kể cả khi đang thay instance.
- **Custom policy** – Tùy chọn này cho phép bạn thiết lập policy với khoảng minimum và maximum tùy chỉnh cho lượng capacity bạn muốn có khi thay instance. Cách này giúp bạn đạt sự cân bằng phù hợp giữa chi phí và availability.

Mặc định, Auto Scaling group **không có** instance maintenance policy, nên nó phản ứng với các sự kiện instance maintenance bằng hành vi mặc định. Các hành vi mặc định được mô tả trong bảng sau.

**Hành vi mặc định với các sự kiện instance maintenance**

| Sự kiện | Mô tả | Hành vi mặc định |
|---|---|---|
| Health check failure | Xảy ra tự động khi instance không qua health check. Amazon EC2 Auto Scaling thay thế các instance không qua health check. Để hiểu nguyên nhân health check thất bại, xem [Health checks for instances in an Auto Scaling group](../10%20-%20Monitor/10-01-00-ec2-auto-scaling-health-checks.md). | Terminate and launch. |
| Instance refresh | Xảy ra khi bạn bắt đầu một instance refresh. Tùy cấu hình, instance refresh thay instance từng cái một, vài cái một lúc, hoặc tất cả cùng lúc. Để biết thêm, xem [Use an instance refresh to update instances in an Auto Scaling group](../09%20-%20Replace%20your%20instances/09-01-00-asg-instance-refresh.md). | Terminate and launch. |
| Maximum instance lifetime | Xảy ra tự động khi instance đạt maximum instance lifetime bạn chỉ định cho Auto Scaling group. Amazon EC2 Auto Scaling thay thế các instance đạt maximum instance lifetime. Để biết thêm, xem [Replace Auto Scaling instances based on maximum instance lifetime](../09%20-%20Replace%20your%20instances/09-02-asg-max-instance-lifetime.md). | Terminate and launch. |
| Rebalancing | Xảy ra tự động nếu có thay đổi bên dưới khiến group mất cân bằng. Amazon EC2 Auto Scaling rebalance group trong các tình huống sau:<br>• Một Availability Zone trước đó thiếu capacity nay đã phục hồi, hoặc bạn thêm hay bớt Availability Zone khỏi group. Khi đó, Auto Scaling group cố cân bằng đều giữa các Availability Zone. Để biết thêm, xem [Rebalancing activities](https://docs.aws.amazon.com/autoscaling/ec2/userguide/auto-scaling-benefits.html#AutoScalingBehavior.InstanceUsage).<br>• Bạn bật Capacity Rebalancing trên Auto Scaling group, và nó cố launch Spot Instance mới trước khi Spot Instance hiện có bị interrupt khi availability của Spot Instance thay đổi. Để biết thêm, xem [Capacity Rebalancing in Auto Scaling to replace at-risk Spot Instances](../11%20-%20Work%20with%20other%20services/11-01-00-ec2-auto-scaling-capacity-rebalancing.md).<br>• Bạn cập nhật Auto Scaling group, và nó dần thay instance để khớp với purchasing option mới bạn chọn khi cập nhật mixed instances policy. Để biết thêm, xem [Update an Auto Scaling group](07-04-update-auto-scaling-group.md). | Launch before terminating.<br>Amazon EC2 Auto Scaling có thể vượt giới hạn kích thước của group tối đa 10% *maximum capacity*. Tuy nhiên, nếu bạn dùng Capacity Rebalancing, nó chỉ có thể vượt tối đa 10% *desired capacity*. |

Amazon EC2 Auto Scaling sẽ **vẫn** mặc định terminate and launch trong các tình huống sau. Vì vậy, khi một trong các tình huống này xảy ra, capacity của group có thể thấp hơn ngưỡng dưới của instance maintenance policy.

- Khi một instance bị terminate bất ngờ, ví dụ do hành động của con người. Amazon EC2 Auto Scaling lập tức thay thế các instance không còn chạy. Để biết thêm, xem [Amazon EC2 health checks](../10%20-%20Monitor/10-01-01-health-checks-overview.md#2-amazon-ec2-health-check).
- Khi Amazon EC2 reboot, stop hoặc retire một instance như một phần của scheduled event trước khi Amazon EC2 Auto Scaling kịp launch instance thay thế. Để biết thêm về các sự kiện này, xem [Scheduled events for your instances](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/monitoring-instances-status-check_sched.html) trong *Amazon EC2 User Guide*.
- Khi Amazon EC2 Spot Service khởi tạo một Spot Instance interruption và Spot Instance sau đó bị terminate cưỡng bức.

Với Spot Instance, nếu bạn đã bật Capacity Rebalancing trên Auto Scaling group, thì instance có thể đã có một instance đang pending từ một Spot pool khác mà AWS launch trước khi khởi tạo Spot interruption. Để biết chi tiết cách Capacity Rebalancing hoạt động, xem [Capacity Rebalancing in Auto Scaling to replace at-risk Spot Instances](../11%20-%20Work%20with%20other%20services/11-01-00-ec2-auto-scaling-capacity-rebalancing.md).

Tuy nhiên, vì Spot Instance không được đảm bảo luôn sẵn có và có thể bị terminate với thông báo Spot Instance interruption trước hai phút, ngưỡng dưới của instance maintenance policy có thể bị vượt qua nếu instance bị interrupt trước khi instance mới kịp launch.

**💡 Giải thích thêm**

So sánh ba tùy chọn trên console:

| Tùy chọn | Thứ tự | Ưu tiên |
|---|---|---|
| **Launch before terminating** | Launch mới → rồi terminate cũ | Availability |
| **Terminate and launch** | Terminate cũ và launch mới cùng lúc | Chi phí; không vượt capacity hiện có |
| **Custom policy** | Theo khoảng min/max bạn tự đặt | Cân bằng hai bên |

Khi **chưa có** policy, hành vi mặc định theo bảng trên tóm lại là:

- Health check failure, instance refresh, maximum instance lifetime → **Terminate and launch**.
- Rebalancing → **Launch before terminating**, được vượt tạm tối đa 10% maximum capacity (hoặc 10% desired capacity nếu dùng Capacity Rebalancing).

Ba trường hợp policy **không cứu được** (luôn terminate and launch, capacity có thể tụt dưới ngưỡng min): instance bị terminate bất ngờ (ví dụ do người), EC2 scheduled event, và Spot interruption.

---

## 2. Khái niệm cốt lõi

**📘 Theo docs AWS**

Trước khi bắt đầu, hãy làm quen với các khái niệm và thuật ngữ cốt lõi sau:

**Desired capacity**
*Desired capacity* là capacity của Auto Scaling group tại thời điểm tạo. Nó cũng là capacity mà group cố duy trì khi không có điều kiện scaling nào gắn với group.

**Instance maintenance policy**
*Instance maintenance policy* kiểm soát việc có provision instance trước khi terminate instance đang có trong các sự kiện instance maintenance hay không. Nó cũng xác định Auto Scaling group có thể xuống dưới và lên trên desired capacity bao xa để thay nhiều instance cùng lúc.

**Maximum healthy percentage**
*Maximum healthy percentage* là tỉ lệ phần trăm của desired capacity mà Auto Scaling group có thể tăng tới khi thay instance. Nó thể hiện tỉ lệ tối đa của group có thể ở trạng thái in service và healthy, hoặc pending, để phục vụ workload. Trên console, bạn có thể đặt maximum healthy percentage khi dùng tùy chọn **Launch before terminating** hoặc **Custom policy**. Giá trị hợp lệ là **100–200** phần trăm.

**Minimum healthy percentage**
*Minimum healthy percentage* là tỉ lệ phần trăm của desired capacity cần giữ ở trạng thái in service, healthy và sẵn sàng sử dụng để phục vụ workload khi thay instance. Một instance được coi là healthy và sẵn sàng sử dụng sau khi nó hoàn thành thành công health check đầu tiên và thời gian warmup đã chỉ định trôi qua. Trên console, bạn có thể đặt minimum healthy percentage khi dùng tùy chọn **Terminate and launch** hoặc **Custom policy**. Giá trị hợp lệ là **0–100** phần trăm.

Để thay instance nhanh hơn, bạn có thể chỉ định minimum healthy percentage thấp. Tuy nhiên, nếu không có đủ instance healthy đang chạy, availability có thể bị giảm. AWS khuyến nghị chọn giá trị hợp lý để duy trì availability trong các tình huống nhiều instance bị thay thế.

**💡 Giải thích thêm**

| Tham số | Khoảng hợp lệ | Có trên console ở tùy chọn | Ý nghĩa |
|---|---|---|---|
| Maximum healthy percentage | 100–200% | Launch before terminating, Custom policy | Trần capacity trong lúc thay (tính cả instance pending) |
| Minimum healthy percentage | 0–100% | Terminate and launch, Custom policy | Sàn capacity healthy + đã qua warmup trong lúc thay |

- Cả hai đều tính theo **% của desired capacity**.
- Min thấp → thay nhanh hơn, nhưng đổi lại availability có thể giảm.
- Một instance chỉ được tính là "healthy" sau khi qua **health check đầu tiên** và **hết warmup**.

---

## 3. Instance warmup

**📘 Theo docs AWS**

Nếu instance của bạn cần thời gian khởi tạo sau khi vào trạng thái `InService`, hãy bật default instance warmup cho Auto Scaling group. Với default instance warmup, bạn có thể ngăn instance được tính vào minimum healthy percentage trước khi chúng sẵn sàng. Điều này đảm bảo Amazon EC2 Auto Scaling tính đến thời gian cần để có đủ capacity phục vụ workload trước khi terminate instance đang có.

Thêm một lợi ích nữa: bạn có thể cải thiện các Amazon CloudWatch metric dùng cho dynamic scaling khi bật default instance warmup. Nếu Auto Scaling group có scaling policy, khi group scale out, nó dùng cùng khoảng default warmup để ngăn instance được tính vào CloudWatch metric trước khi chúng khởi tạo xong.

Để biết thêm, xem [Set the default instance warmup for an Auto Scaling group](../08%20-%20Scale%20your%20group/08-03-00-ec2-auto-scaling-default-instance-warmup.md).

**💡 Giải thích thêm**

Default instance warmup giúp hai việc:

1. Instance chưa khởi tạo xong **chưa được tính** vào minimum healthy percentage, nên Auto Scaling không terminate instance cũ quá sớm.
2. Instance chưa khởi tạo xong **chưa được tính** vào CloudWatch metric dùng cho dynamic scaling khi scale out.

---

## 4. Health check grace period

**📘 Theo docs AWS**

Amazon EC2 Auto Scaling xác định instance có healthy hay không dựa trên trạng thái các health check mà Auto Scaling group sử dụng. Để biết thêm, xem [Health checks for instances in an Auto Scaling group](../10%20-%20Monitor/10-01-00-ec2-auto-scaling-health-checks.md).

Để đảm bảo các health check này bắt đầu sớm nhất có thể, đừng đặt health check grace period của group quá cao, nhưng phải đủ cao để Elastic Load Balancing health check xác định được một target có sẵn sàng xử lý request hay không. Để biết thêm, xem [Set the health check grace period for an Auto Scaling group](../10%20-%20Monitor/10-01-02-health-check-grace-period.md).

**💡 Giải thích thêm**

Grace period cần vừa phải: không quá cao để health check bắt đầu sớm, cũng không quá thấp để ELB health check kịp xác định target đã sẵn sàng nhận request.

---

## 5. Scale Auto Scaling group

**📘 Theo docs AWS**

Instance maintenance policy chỉ áp dụng cho các sự kiện instance maintenance và **không** ngăn group được scale thủ công hoặc tự động.

Khi có scaling policy hoặc scheduled action gắn với Auto Scaling group, chúng có thể chạy song song trong lúc các sự kiện instance maintenance đang diễn ra. Khi đó, chúng có thể tăng hoặc giảm desired capacity của group, nhưng chỉ trong các giới hạn scaling mà bạn đã định nghĩa. Để biết thêm về các giới hạn này, xem [Set scaling limits for your Auto Scaling group](../08%20-%20Scale%20your%20group/08-02-asg-capacity-limits.md).

**💡 Giải thích thêm**

Policy này không "khóa" group. Scaling policy và scheduled action vẫn có thể đổi desired capacity ngay giữa lúc đang thay instance, miễn là vẫn nằm trong các giới hạn scaling của group.

---

## 6. Kịch bản ví dụ

**📘 Theo docs AWS**

Trong một kịch bản điển hình, instance maintenance policy và desired capacity có thể trông như sau:

- Minimum healthy percentage = 90 phần trăm
- Maximum healthy percentage = 120 phần trăm
- Desired capacity = 100

Trong bất kỳ sự kiện instance maintenance nào, Auto Scaling group có thể có ít nhất 90 instance và nhiều nhất 120 instance. Sau sự kiện, group quay lại có 100 instance.

Khi bạn dùng instance maintenance policy với Auto Scaling group có warm pool, minimum và maximum healthy percentage được áp dụng **riêng** cho Auto Scaling group và cho warm pool.

Ví dụ, giả sử đây là cấu hình của bạn:

- Minimum healthy percentage = 90 phần trăm
- Maximum healthy percentage = 120 phần trăm
- Desired capacity = 100
- Kích thước warm pool = 10

Nếu bạn bắt đầu một instance refresh để làm mới các instance của group, Amazon EC2 Auto Scaling thay instance trong Auto Scaling group trước, rồi mới tới instance trong warm pool. Trong lúc Amazon EC2 Auto Scaling còn đang thay instance trong Auto Scaling group, group có thể có ít nhất 90 và nhiều nhất 120 instance. Sau khi xong với group, Amazon EC2 Auto Scaling có thể chuyển sang thay instance trong warm pool. Trong lúc đó, warm pool có thể có ít nhất 9 và nhiều nhất 12 instance.

**💡 Giải thích thêm**

Cách tính từ ví dụ của trang:

| Phần | Cơ sở | Min (90%) | Max (120%) | Thứ tự trong instance refresh |
|---|---|---|---|---|
| Auto Scaling group | Desired capacity = 100 | 90 | 120 | Thay trước |
| Warm pool | Kích thước = 10 | 9 | 12 | Thay sau khi xong group |

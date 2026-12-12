# Configure your Auto Scaling group to launch instances with Capacity Reservations

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Configure your Auto Scaling group to launch instances with Capacity Reservations**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/capacity-reservation-create-asg-procedure.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *Capacity Reservation*, *Capacity Block*, *market type*, tên thiết lập trên console, lệnh CLI và tham số JSON giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [11-02-00-use-ec2-capacity-reservations.md](11-02-00-use-ec2-capacity-reservations.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Dùng Capacity Reservation specification](#1-dùng-capacity-reservation-specification)
   - [1.1 Group mới](#11-group-mới)
   - [1.2 Cập nhật Auto Scaling group hiện có](#12-cập-nhật-auto-scaling-group-hiện-có)
2. [Target Capacity Block hoặc interruptible Capacity Reservation từ launch template](#2-target-capacity-block-hoặc-interruptible-capacity-reservation-từ-launch-template)
   - [2.1 Cấu hình launch template](#21-cấu-hình-launch-template)
   - [2.2 Tạo Auto Scaling group](#22-tạo-auto-scaling-group)
   - [2.3 Hướng dẫn vận hành](#23-hướng-dẫn-vận-hành)
   - [2.4 Ghi đè thiết lập Capacity Reservation ở cấp Auto Scaling group](#24-ghi-đè-thiết-lập-capacity-reservation-ở-cấp-auto-scaling-group)
   - [2.5 Lưu ý](#25-lưu-ý)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Để cấu hình Auto Scaling group launch instance với Amazon EC2 Capacity Reservation và Capacity Blocks for ML, hãy chọn quy trình khớp với cách tiếp cận của bạn:
- Với On-Demand Capacity Reservation, xem [Use a Capacity Reservation specification](#1-dùng-capacity-reservation-specification).
- Với Capacity Blocks hoặc interruptible Capacity Reservation, xem [Target Capacity Blocks or interruptible Capacity Reservations from a launch template](#2-target-capacity-block-hoặc-interruptible-capacity-reservation-từ-launch-template).
- Để kết hợp nhiều loại reservation (ví dụ, On-Demand Capacity Reservation và Capacity Blocks) trong cùng một Auto Scaling group, xem [Use Distribution Segments to target multiple Capacity Reservation types](11-02-03-use-distribution-segments.md).
- Để biết bối cảnh về các tùy chọn target Capacity Reservation và hành vi, xem [Target Capacity Reservations from your Auto Scaling group](11-02-01-target-capacity-reservations.md).

---

## 1. Dùng Capacity Reservation specification

### 1.1 Group mới

**📘 Theo docs AWS**

Dùng một trong các phương pháp sau để cấu hình Capacity Reservation specification khi tạo Auto Scaling group mới.

**Console**

**Cấu hình Capacity Reservation specification cho group mới (console)**

1. Làm theo các bước trong [Create an Auto Scaling group using the Amazon EC2 launch wizard](../07%20-%20Auto%20Scaling%20groups/07-01-02-create-asg-ec2-wizard.md), tới bước 2.
2. Trên trang **Choose instance launch options**, dưới **Additional capacity settings**, chọn một Capacity Reservation preference. Tùy chọn, chọn một Capacity Reservation target. Để biết thêm thông tin, xem [Capacity Reservation preference](11-02-01-target-capacity-reservations.md#11-capacity-reservation-preference) và [Capacity Reservation target](11-02-01-target-capacity-reservations.md#12-capacity-reservation-target).
3. Tiếp tục các bước còn lại của wizard.

**AWS CLI**

Thêm tham số `--capacity-reservation-specification` vào lệnh [create-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/create-auto-scaling-group.html). Tham số này nhận một preference và một target tùy chọn. Để biết chi tiết, xem [Capacity Reservation preference](11-02-01-target-capacity-reservations.md#11-capacity-reservation-preference) và [Capacity Reservation target](11-02-01-target-capacity-reservations.md#12-capacity-reservation-target).

Ví dụ sau tạo một Auto Scaling group với preference `capacity-reservations-only` và một Capacity Reservation cụ thể làm target.

```bash
aws autoscaling create-auto-scaling-group \
    --auto-scaling-group-name my-asg \
    --launch-template LaunchTemplateName=my-launch-template \
    --min-size 1 --max-size 10 --desired-capacity 5 \
    --vpc-zone-identifier "subnet-abc1234a,subnet-abc1234b" \
    --capacity-reservation-specification '{
        "CapacityReservationPreference": "capacity-reservations-only",
        "CapacityReservationTarget": {
            "CapacityReservationIds": ["cr-1234567890abcdef1"]
        }
    }'
```

### 1.2 Cập nhật Auto Scaling group hiện có

**📘 Theo docs AWS**

Để thay đổi Capacity Reservation specification trên một Auto Scaling group hiện có, dùng một trong các phương pháp sau.

**Console**

**Thay đổi Capacity Reservation specification trên group hiện có (console)**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/), và chọn **Auto Scaling Groups** trong navigation pane.
2. Từ thanh điều hướng ở trên cùng, chọn AWS Region nơi Auto Scaling group của bạn nằm.
3. Đánh dấu ô chọn bên cạnh Auto Scaling group của bạn. Một split pane mở ra ở cuối trang.
4. Trên tab **Details**, dưới **Capacity Reservation preference**, chọn **Edit**.
5. Chọn một Capacity Reservation preference và, tùy chọn, một Capacity Reservation target.
6. Chọn **Update**.

**AWS CLI**

Thêm tham số `--capacity-reservation-specification` vào lệnh [update-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/update-auto-scaling-group.html).

Ví dụ sau cập nhật một Auto Scaling group để dùng một Capacity Reservation Resource Group làm target với preference `capacity-reservations-first`.

```bash
aws autoscaling update-auto-scaling-group \
    --auto-scaling-group-name my-asg \
    --capacity-reservation-specification '{
        "CapacityReservationPreference": "capacity-reservations-first",
        "CapacityReservationTarget": {
            "CapacityReservationResourceGroupArns": ["arn:aws:resource-groups:us-east-1:123456789012:group/my-cr-group"]
        }
    }'
```

**💡 Giải thích thêm**

| Ví dụ | Preference | Target | Hết reserved capacity thì |
|---|---|---|---|
| `create-auto-scaling-group` | `capacity-reservations-only` | `CapacityReservationIds` (1 reservation) | Launch thất bại |
| `update-auto-scaling-group` | `capacity-reservations-first` | `CapacityReservationResourceGroupArns` (1 resource group) | Launch On-Demand |

---

## 2. Target Capacity Block hoặc interruptible Capacity Reservation từ launch template

**📘 Theo docs AWS**

Bạn có thể dùng Capacity Blocks hoặc interruptible Capacity Reservation từ Auto Scaling group bằng cách target dựa trên launch template. Cách này yêu cầu đặt market type trên launch template và chỉ định Capacity Reservation ID làm target trên Auto Scaling group.

Nếu Auto Scaling group của bạn dùng mixed instances policy, chúng tôi khuyến nghị dùng distribution segments thay thế, cho phép cấu hình Capacity Reservation ở một chỗ trên Auto Scaling group. Target dựa trên launch template là bắt buộc nếu Auto Scaling group của bạn dùng một instance type duy nhất.

### 2.1 Cấu hình launch template

**📘 Theo docs AWS**

Trong launch template, đặt:
- Đặt instance market type (`InstanceMarketOptions.MarketType`) thành `capacity-block` cho Capacity Block, hoặc `interruptible-capacity-reservation` cho interruptible Capacity Reservation.
- Đặt Capacity Reservation target (`CapacityReservationSpecification.CapacityReservationTarget.CapacityReservationId`) thành Capacity Reservation ID.

Ví dụ sau dùng lệnh [create-launch-template](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/ec2/create-launch-template.html) để tạo một launch template target một Capacity Block. Với interruptible Capacity Reservation, thay giá trị `MarketType` bằng `interruptible-capacity-reservation`.

```bash
aws ec2 create-launch-template \
    --launch-template-name my-cr-launch-template \
    --launch-template-data '{
        "ImageId": "ami-0abcdef1234567890",
        "InstanceType": "p5.48xlarge",
        "InstanceMarketOptions": {
            "MarketType": "capacity-block"
        },
        "CapacityReservationSpecification": {
            "CapacityReservationTarget": {
                "CapacityReservationId": "cr-1234567890abcdef1"
            }
        }
    }'
```

Để biết thông tin về việc tạo launch template, xem [Launch templates](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/ec2-launch-templates.html) trong *Amazon EC2 User Guide*.

**💡 Giải thích thêm**

| Loại reservation | `InstanceMarketOptions.MarketType` |
|---|---|
| Capacity Block | `capacity-block` |
| Interruptible Capacity Reservation | `interruptible-capacity-reservation` |

Cả hai đều cần `CapacityReservationSpecification.CapacityReservationTarget.CapacityReservationId` = ID reservation.

- Đoạn mở đầu mục 2 nói Capacity Reservation ID được chỉ định làm target "trên Auto Scaling group", nhưng ví dụ ở 2.1 lại đặt ID trong launch template, còn lệnh ở 2.2 không có target nào trên group. Bản dịch giữ nguyên như bản gốc.

### 2.2 Tạo Auto Scaling group

**📘 Theo docs AWS**

Tạo một Auto Scaling group dùng launch template. Auto Scaling group phải được cấu hình với một subnet ở cùng Availability Zone với Capacity Reservation của bạn.

Ví dụ sau tạo một Auto Scaling group dùng launch template đã tạo ở bước trước.

```bash
aws autoscaling create-auto-scaling-group \
    --auto-scaling-group-name my-cr-asg \
    --launch-template LaunchTemplateName=my-cr-launch-template \
    --min-size 0 --max-size 4 --desired-capacity 4 \
    --vpc-zone-identifier "subnet-abc1234a"
```

Để biết thêm thông tin, xem [Create Auto Scaling groups using launch templates](../07%20-%20Auto%20Scaling%20groups/07-01-00-create-auto-scaling-groups-launch-template.md).

### 2.3 Hướng dẫn vận hành

**📘 Theo docs AWS**

Hãy cân nhắc các hướng dẫn vận hành sau khi dùng target dựa trên launch template.
- **Launch template version** – Trỏ Auto Scaling group tới một launch template version cụ thể thay vì version `$Default` hoặc `$Latest`. Việc này đảm bảo tính nhất quán trong suốt thời gian của reservation.
- **Thay thế instance** – Khi một Capacity Block hết hạn hoặc một interruptible Capacity Reservation bị thu hồi, Amazon EC2 terminate các instance đang chạy trong đó. Bộ health checker của Auto Scaling phát hiện việc terminate và cố launch một instance thay thế giống như với bất kỳ instance nào fail health check. Scaling activity cho các lần terminate này hiển thị *taken out of service in response to an Amazon EC2 health check that indicated it had been terminated or stopped*.
- **Với Capacity Blocks** – Scale in Auto Scaling group về 0 sớm hơn 30 phút trước thời điểm kết thúc reservation Capacity Block. Amazon EC2 bắt đầu terminate mọi instance còn lại 30 phút trước thời điểm kết thúc. Dùng scheduled scaling để scale out khi reservation bắt đầu và scale in trước khi kết thúc. Thêm lifecycle hook khi cần để graceful shutdown ứng dụng trước khung thời gian terminate cưỡng bức.
- **Với interruptible Capacity Reservation** – Instance có thể bị terminate với thông báo trước 2 phút khi chủ sở hữu capacity thu hồi capacity. Hãy thiết kế ứng dụng xử lý graceful shutdown. Amazon EC2 gửi notification 2 phút trước khi terminate, và bạn có thể thiết lập tự động hóa tùy chỉnh để phản hồi các notification này.

**💡 Giải thích thêm**

```
Capacity Block:
  [start] ── scheduled scaling: scale out
     ...
  [end − >30 phút] ── scheduled scaling: scale in về 0 (lifecycle hook nếu cần)
  [end − 30 phút] ── EC2 bắt đầu terminate instance còn lại
Interruptible: có thể bị thu hồi bất kỳ lúc nào, báo trước 2 phút
Khi bị terminate → Auto Scaling coi như fail health check → cố launch thay thế
```

### 2.4 Ghi đè thiết lập Capacity Reservation ở cấp Auto Scaling group

**📘 Theo docs AWS**

Bạn có thể đặt Capacity Reservation preference và target trên Auto Scaling group để ghi đè thiết lập trong launch template. Để biết thêm thông tin về Capacity Reservation specification, xem [Target Capacity Reservations from your Auto Scaling group](11-02-01-target-capacity-reservations.md).

### 2.5 Lưu ý

**📘 Theo docs AWS**

- **Mixed instances policy** – Target Capacity Blocks hoặc interruptible Capacity Reservation dựa trên launch template không được hỗ trợ với mixed instances policy. Để dùng các loại reservation này với mixed instances policy, xem [Use Distribution Segments to target multiple Capacity Reservation types](11-02-03-use-distribution-segments.md).
- **Warm pool** – Warm pool không được hỗ trợ khi launch template của bạn target một Capacity Block hoặc một interruptible Capacity Reservation.
- **Một loại Capacity Reservation mỗi launch template** – Một launch template chỉ có thể target một loại Capacity Reservation. Để target nhiều loại Capacity Reservation trong một Auto Scaling group, dùng distribution segments.

**💡 Giải thích thêm**

Target qua launch template **không** dùng được với mixed instances policy, với warm pool, hoặc để trộn nhiều loại reservation trong cùng một group. Với mixed instances policy và trường hợp nhiều loại, trang hướng dẫn dùng distribution segments; với warm pool, trang không nêu cách thay thế.

# Use Distribution Segments to target multiple Capacity Reservation types

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Use Distribution Segments to target multiple Capacity Reservation types**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/use-distribution-segments.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *Distribution segment*, *Capacity Reservation*, *Capacity Block*, *mixed instances policy*, tên thiết lập trên console, lệnh CLI và tham số JSON giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [11-02-00-use-ec2-capacity-reservations.md](11-02-00-use-ec2-capacity-reservations.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Cách Auto Scaling phân bổ instance giữa các market option](#1-cách-auto-scaling-phân-bổ-instance-giữa-các-market-option)
   - [1.1 Phân bổ On-Demand và Spot](#11-phân-bổ-on-demand-và-spot)
   - [1.2 Phân bổ bằng distribution segment](#12-phân-bổ-bằng-distribution-segment)
2. [Điều kiện tiên quyết](#2-điều-kiện-tiên-quyết)
3. [Cấu hình Auto Scaling group dùng distribution segment](#3-cấu-hình-auto-scaling-group-dùng-distribution-segment)
4. [Chuyển sang và chuyển khỏi distribution segment](#4-chuyển-sang-và-chuyển-khỏi-distribution-segment)
   - [4.1 Chuyển mixed instances group sang dùng distribution segment](#41-chuyển-mixed-instances-group-sang-dùng-distribution-segment)
   - [4.2 Chuyển khỏi distribution segment](#42-chuyển-khỏi-distribution-segment)
5. [Hành vi scale in với distribution segment](#5-hành-vi-scale-in-với-distribution-segment)
6. [Lưu ý](#6-lưu-ý)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Dùng distribution segment để cấu hình Auto Scaling group tiêu thụ nhiều loại Capacity Reservation – On-Demand Capacity Reservation, Capacity Blocks for ML và interruptible Capacity Reservation – theo thứ tự ưu tiên. Bạn target các loại reservation này bằng cách trỏ Auto Scaling group tới một Capacity Reservation Resource Group chứa hỗn hợp nhiều Capacity Reservation khác nhau.

Khi bạn cấu hình distribution segment, Auto Scaling launch instance qua các loại reservation theo thứ tự ưu tiên bạn chỉ định, với tùy chọn fallback sang capacity On-Demand.

---

## 1. Cách Auto Scaling phân bổ instance giữa các market option

**📘 Theo docs AWS**

Auto Scaling phân bổ các instance được launch giữa các market option khác nhau dựa trên cấu hình mixed instances policy của bạn.

### 1.1 Phân bổ On-Demand và Spot

**📘 Theo docs AWS**

Bạn có thể phân bổ instance giữa capacity On-Demand và Spot bằng các trường `OnDemandBaseCapacity` và `OnDemandPercentageAboveBaseCapacity` trên mixed instances policy. Ví dụ sau launch 2 instance đầu tiên là On-Demand, sau đó 25 phần trăm số instance còn lại là On-Demand và phần còn lại là Spot:

```json
{
    "InstancesDistribution": {
        "OnDemandBaseCapacity": 2,
        "OnDemandPercentageAboveBaseCapacity": 25
    }
}
```

### 1.2 Phân bổ bằng distribution segment

**📘 Theo docs AWS**

Distribution segment là một cấu hình trên Auto Scaling group, chứa một danh sách các loại capacity cần ưu tiên theo thứ tự. Distribution segment được đặt trong trường `DistributionSegments` của mixed instances policy.

Hiện tại Auto Scaling chỉ hỗ trợ một distribution segment cho mỗi Auto Scaling group. Toàn bộ capacity của Auto Scaling group được phân bổ qua các loại capacity target (`TargetCapacityTypes`) trong segment đó.

Các giá trị hợp lệ của `TargetCapacityTypes` là:
- `on-demand-capacity-reservation` – On-Demand Capacity Reservation
- `capacity-block` – Capacity Blocks for ML
- `interruptible-capacity-reservation` – interruptible Capacity Reservation
- `on-demand` – capacity On-Demand

Thứ tự trong danh sách quyết định cách Auto Scaling phân bổ các instance được launch. Auto Scaling cố gắng tiêu thụ capacity theo thứ tự các loại được liệt kê. Khi một loại capacity nào đó không có sẵn, Auto Scaling bỏ qua loại đó và chuyển sang loại tiếp theo.

Ví dụ sau launch instance dựa trên On-Demand Capacity Reservation trước, rồi dựa trên Capacity Block, rồi dựa trên interruptible Capacity Reservation, và cuối cùng là On-Demand nếu capacity đã reserve không đủ:

```json
{
    "InstancesDistribution": {
        "DistributionSegments": [
            {
                "TargetCapacityTypes": [
                    "on-demand-capacity-reservation",
                    "capacity-block",
                    "interruptible-capacity-reservation",
                    "on-demand"
                ]
            }
        ]
    }
}
```

Nếu bạn đưa `on-demand` vào danh sách, Auto Scaling fallback sang capacity On-Demand khi capacity đã reserve không có sẵn. Nếu bạn bỏ `on-demand`, instance launch thất bại khi capacity đã reserve không có sẵn. Nếu bạn đưa `on-demand` vào, nó phải là mục cuối cùng trong danh sách.

> **Note**
> Hiện tại Spot capacity không được hỗ trợ làm target capacity type.

**💡 Giải thích thêm**

Hai cách phân bổ trong mục này:

| | `OnDemandBaseCapacity` + `OnDemandPercentageAboveBaseCapacity` | `DistributionSegments` |
|---|---|---|
| Chia giữa | On-Demand và Spot | Các loại Capacity Reservation (+ On-Demand) |
| Cách chia | Theo số base + phần trăm | Theo thứ tự ưu tiên trong `TargetCapacityTypes` |
| Spot | Có | Không hỗ trợ |
| Số segment mỗi group | — | Chỉ 1 |

Luồng launch với ví dụ trên: thử `on-demand-capacity-reservation` → không có sẵn thì `capacity-block` → không có sẵn thì `interruptible-capacity-reservation` → không có sẵn thì `on-demand`. Nếu danh sách không có `on-demand` thì ở bước cuối launch sẽ thất bại.

---

## 2. Điều kiện tiên quyết

**📘 Theo docs AWS**

Trước khi có thể cấu hình distribution segment trên Auto Scaling group, bạn phải tạo các Capacity Reservation muốn tiêu thụ và Capacity Reservation Resource Group chứa chúng.

Để tạo Capacity Reservation, xem một trong các mục sau trong *Amazon EC2 User Guide*:
- [Create a Capacity Reservation](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/capacity-reservations-create.html) – cho On-Demand Capacity Reservation
- [Find and purchase Capacity Blocks](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/capacity-blocks-purchase.html) – cho Capacity Blocks
- [Interruptible Capacity Reservations for capacity owners](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/interruptible-capacity-reservations.html#capacity-owner-considerations) – cho interruptible Capacity Reservation

Để tạo một Capacity Reservation Resource Group chứa hỗn hợp nhiều Capacity Reservation khác nhau, xem [Capacity Reservation Resource Groups](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/create-cr-group.html) trong *Amazon EC2 User Guide*.

---

## 3. Cấu hình Auto Scaling group dùng distribution segment

**📘 Theo docs AWS**

Để cấu hình Auto Scaling group dùng distribution segment, hãy thêm chúng vào mixed instances policy và đặt ARN của Capacity Reservation Resource Group làm target trên Capacity Reservation specification.

Auto Scaling cố gắng launch instance theo thứ tự ưu tiên của các loại capacity, và trong mỗi loại capacity, theo thứ tự các instance type được liệt kê trong `Overrides` của launch template.

**Console**

**Cấu hình distribution segment trên group mới (console)**

1. Làm theo các bước trong [Create an Auto Scaling group using the Amazon EC2 launch wizard](../07%20-%20Auto%20Scaling%20groups/07-01-02-create-asg-ec2-wizard.md), tới bước 2.
2. Trên trang **Choose instance launch options**, dưới **Instance type requirements**, chọn **Override launch template**, rồi chọn **Override launch template for distribution segments**.
3. Dưới **Instance distribution options**, chọn **Distribution segments**.
4. Ở **Select target Capacity Reservation type**, chọn các loại Capacity Reservation đưa vào distribution segment này. Đảm bảo Capacity Reservation Resource Group của bạn chứa các loại reservation bạn chọn.
5. Dưới **Order target Capacity Reservation types**, kéo các loại vào thứ tự ưu tiên bạn muốn. Auto Scaling launch instance vào Capacity Reservation theo thứ tự này. Nếu bạn đã chọn **On-Demand instances**, nó phải nằm cuối.
6. Dưới **Additional capacity settings**, ở **Capacity Reservation target**, chọn **Specify Capacity Reservation Resource Group (Target by ARN)**, rồi chọn ARN của Capacity Reservation Resource Group.
7. Tiếp tục các bước còn lại của wizard.

**AWS CLI**

Dùng lệnh [create-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/create-auto-scaling-group.html) để tạo Auto Scaling group mới có distribution segment.

Ví dụ sau dùng thứ tự ưu tiên: On-Demand Capacity Reservation trước, rồi Capacity Blocks, rồi interruptible Capacity Reservation, rồi On-Demand.

```bash
aws autoscaling create-auto-scaling-group \
    --auto-scaling-group-name my-asg \
    --min-size 0 --max-size 10 --desired-capacity 5 \
    --vpc-zone-identifier "subnet-abc1234a" \
    --mixed-instances-policy '{
        "LaunchTemplate": {
            "LaunchTemplateSpecification": {
                "LaunchTemplateName": "my-launch-template"
            },
            "Overrides": [
                {"InstanceType": "m5.24xlarge"},
                {"InstanceType": "p5.48xlarge"}
            ]
        },
        "InstancesDistribution": {
            "OnDemandAllocationStrategy": "prioritized",
            "DistributionSegments": [
                {
                    "TargetCapacityTypes": [
                        "on-demand-capacity-reservation",
                        "capacity-block",
                        "interruptible-capacity-reservation",
                        "on-demand"
                    ]
                }
            ]
        }
    }' \
    --capacity-reservation-specification '{
        "CapacityReservationTarget": {
            "CapacityReservationResourceGroupArns": [
                "arn:aws:resource-groups:us-east-1:123456789012:group/my-crg"
            ]
        }
    }'
```

**💡 Giải thích thêm**

Cấu hình gồm hai phần, ví dụ CLI có đủ cả hai:

| Phần | Tham số CLI | Nội dung |
|---|---|---|
| Thứ tự ưu tiên | `--mixed-instances-policy` → `InstancesDistribution.DistributionSegments` | Danh sách `TargetCapacityTypes` (kèm `OnDemandAllocationStrategy: prioritized`) |
| Nguồn reservation | `--capacity-reservation-specification` → `CapacityReservationTarget` | ARN của Capacity Reservation Resource Group |

Thứ tự launch có hai cấp: trước hết theo loại capacity, rồi trong mỗi loại theo thứ tự instance type trong `Overrides` (trong ví dụ: `m5.24xlarge` trước, `p5.48xlarge` sau).

---

## 4. Chuyển sang và chuyển khỏi distribution segment

**📘 Theo docs AWS**

Bạn có thể chuyển một Auto Scaling group hiện có sang dùng distribution segment, và chuyển ngược lại về cấu hình chuẩn khi cần. Trong mọi kịch bản chuyển đổi, các instance hiện có vẫn tiếp tục chạy. Các lần launch mới tuân theo cấu hình đã cập nhật.

### 4.1 Chuyển mixed instances group sang dùng distribution segment

**📘 Theo docs AWS**

Để chuyển một mixed instances group hiện có sang dùng distribution segment, dùng một trong các phương pháp sau. Auto Scaling tự động xóa `OnDemandBaseCapacity` và `OnDemandPercentageAboveBaseCapacity` khi bạn thêm distribution segment.

**Console**

**Chuyển group hiện có sang distribution segment (console)**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/), và chọn **Auto Scaling Groups** trong navigation pane.
2. Trên navigation bar ở trên cùng, chọn AWS Region nơi Auto Scaling group của bạn nằm.
3. Chọn tên Auto Scaling group để mở trang chi tiết.
4. Trong phần **Instance type requirements**, chọn **Edit**.
5. Dưới **Instance type requirements**, chọn **Override launch template**, rồi chọn **Override launch template for distribution segments**.
6. Dưới **Instance distribution options**, chọn **Distribution segments**.
7. Ở **Select target Capacity Reservation type**, chọn các loại Capacity Reservation đưa vào distribution segment này. Đảm bảo Capacity Reservation Resource Group của bạn chứa các loại reservation bạn chọn.
8. Dưới **Order target Capacity Reservation types**, kéo các loại vào thứ tự ưu tiên bạn muốn. Nếu bạn đã chọn **On-Demand instances**, nó phải nằm cuối.
9. Chọn **Update**.

Để đặt Capacity Reservation Resource Group làm target cho một group hiện có, xem [Update an existing Auto Scaling group](11-02-02-capacity-reservation-create-asg-procedure.md#12-cập-nhật-auto-scaling-group-hiện-có).

**AWS CLI**

Dùng lệnh [update-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/update-auto-scaling-group.html) để thêm distribution segment vào mixed instances policy và đặt ARN của Capacity Reservation Resource Group làm target.

```bash
aws autoscaling update-auto-scaling-group \
    --auto-scaling-group-name my-asg \
    --mixed-instances-policy '{
        "InstancesDistribution": {
            "DistributionSegments": [
                {
                    "TargetCapacityTypes": [
                        "on-demand-capacity-reservation",
                        "capacity-block",
                        "interruptible-capacity-reservation",
                        "on-demand"
                    ]
                }
            ]
        }
    }' \
    --capacity-reservation-specification '{
        "CapacityReservationPreference": "default",
        "CapacityReservationTarget": {
            "CapacityReservationResourceGroupArns": [
                "arn:aws:resource-groups:us-east-1:123456789012:group/my-crg"
            ]
        }
    }'
```

### 4.2 Chuyển khỏi distribution segment

**📘 Theo docs AWS**

Để chuyển về mixed instances group chuẩn, dùng một trong các phương pháp sau.

**Console**

**Gỡ distribution segment khỏi group (console)**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/), và chọn **Auto Scaling Groups** trong navigation pane.
2. Trên navigation bar ở trên cùng, chọn AWS Region nơi Auto Scaling group của bạn nằm.
3. Chọn tên Auto Scaling group để mở trang chi tiết.
4. Trong phần **Instance type requirements**, chọn **Edit**.
5. Dưới **Instance type requirements**, chọn **Reset to launch template**. Thao tác này gỡ các launch template override, qua đó xóa mixed instances policy và cả distribution segment đi kèm.
6. Chọn **Update**.

**AWS CLI**

Dùng lệnh [update-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/update-auto-scaling-group.html) để đặt `OnDemandBaseCapacity` hoặc `OnDemandPercentageAboveBaseCapacity`. Auto Scaling tự động xóa distribution segment khi bạn đặt các trường legacy này.

```bash
aws autoscaling update-auto-scaling-group \
    --auto-scaling-group-name my-asg \
    --mixed-instances-policy '{
        "InstancesDistribution": {
            "OnDemandBaseCapacity": 2,
            "OnDemandPercentageAboveBaseCapacity": 25
        }
    }' \
    --capacity-reservation-specification '{
        "CapacityReservationPreference": "capacity-reservations-first"
    }'
```

Ngoài ra, bạn có thể xóa distribution segment một cách tường minh bằng cách đặt `DistributionSegments` thành một danh sách rỗng.

Nếu bạn muốn chuyển sang dùng launch template trên Auto Scaling group mà không có mixed instances policy, hãy dùng lệnh `update-auto-scaling-group` với một launch template ở cấp trên cùng (top-level). Auto Scaling xóa mixed instances policy khi bạn cung cấp một top-level launch template.

```bash
aws autoscaling update-auto-scaling-group \
    --auto-scaling-group-name my-asg \
    --launch-template LaunchTemplateName=my-launch-template \
    --capacity-reservation-specification '{
        "CapacityReservationPreference": "capacity-reservations-first"
    }'
```

> **Note**
> Bạn cũng có thể chuyển sang và chuyển khỏi distribution segment bằng instance refresh với tham số `--desired-configuration`.

**💡 Giải thích thêm**

Các thiết lập trong mục này thay thế lẫn nhau, Auto Scaling tự xóa bên còn lại:

| Bạn đặt | Auto Scaling tự xóa |
|---|---|
| `DistributionSegments` | `OnDemandBaseCapacity`, `OnDemandPercentageAboveBaseCapacity` |
| `OnDemandBaseCapacity` hoặc `OnDemandPercentageAboveBaseCapacity` | `DistributionSegments` |
| `DistributionSegments` = `[]` | (xóa distribution segment tường minh) |
| Top-level `--launch-template` | Toàn bộ mixed instances policy |

Ở cả hai chiều, instance đang chạy vẫn chạy tiếp; chỉ các lần launch mới theo cấu hình mới. Ví dụ CLI khi chuyển sang đặt preference `default` (khớp [mục 6](#6-lưu-ý): chỉ `default` được hỗ trợ); các ví dụ khi chuyển khỏi đổi preference sang `capacity-reservations-first`.

---

## 5. Hành vi scale in với distribution segment

**📘 Theo docs AWS**

Khi Auto Scaling group scale in, Auto Scaling terminate instance theo thứ tự ngược với `TargetCapacityTypes` của bạn. Instance On-Demand bị terminate trước, tiếp theo là instance của loại capacity có độ ưu tiên thấp nhất, và cứ thế lên tới loại capacity có độ ưu tiên cao nhất.

Ví dụ, với `TargetCapacityTypes` đặt là `["on-demand-capacity-reservation", "capacity-block", "interruptible-capacity-reservation", "on-demand"]`, Auto Scaling terminate instance theo thứ tự sau khi scale in:

1. On-Demand
2. Dựa trên interruptible Capacity Reservation
3. Dựa trên Capacity Block
4. Dựa trên On-Demand Capacity Reservation

Nếu bạn cập nhật distribution segment để gỡ một loại reservation, các instance hiện có thuộc loại bị gỡ đó sẽ bị terminate trước bất kỳ instance nào có loại vẫn còn trong danh sách.

**💡 Giải thích thêm**

| Thứ tự trong `TargetCapacityTypes` | Launch | Scale in (terminate) |
|---|---|---|
| `on-demand-capacity-reservation` | 1 | 4 (cuối cùng) |
| `capacity-block` | 2 | 3 |
| `interruptible-capacity-reservation` | 3 | 2 |
| `on-demand` | 4 | 1 (đầu tiên) |
| Loại đã bị gỡ khỏi danh sách | — | Trước mọi loại còn trong danh sách |

---

## 6. Lưu ý

**📘 Theo docs AWS**

- **Capacity Reservation preference** – Chỉ `default` được hỗ trợ khi cấu hình distribution segment. Để biết thêm thông tin, xem [Capacity Reservation preference](11-02-01-target-capacity-reservations.md#11-capacity-reservation-preference).
- **On-Demand allocation strategy** – Chỉ `prioritized` được hỗ trợ khi bạn cấu hình distribution segment.
- **Warm pools** – Warm pool không được hỗ trợ cùng distribution segment.
- **Spot capacity** – Spot capacity không được hỗ trợ làm target capacity type trong distribution segment.

**💡 Giải thích thêm**

Tóm tắt ràng buộc của trang này:

| Thiết lập | Giá trị bắt buộc / giới hạn |
|---|---|
| `CapacityReservationPreference` | Chỉ `default` |
| `OnDemandAllocationStrategy` | Chỉ `prioritized` |
| Số distribution segment / group | 1 |
| `on-demand` trong `TargetCapacityTypes` | Tùy chọn, nếu có thì phải đứng cuối |
| Spot | Không hỗ trợ |
| Warm pool | Không hỗ trợ |

Ghi chú bản gốc: ở mục 1.2, câu "distribution segments are set on the `DistributionSegments` field…" bắt đầu bằng chữ thường; bản dịch viết hoa đầu câu, nội dung không đổi.

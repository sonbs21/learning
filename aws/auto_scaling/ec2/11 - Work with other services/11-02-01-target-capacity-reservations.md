# Target Capacity Reservations from your Auto Scaling group

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Target Capacity Reservations from your Auto Scaling group**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/target-capacity-reservations.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *Capacity Reservation specification / preference / target*, tên tham số API (`CapacityReservationPreference`…) và giá trị giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [11-02-00-use-ec2-capacity-reservations.md](11-02-00-use-ec2-capacity-reservations.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Dùng Capacity Reservation specification với Auto Scaling group](#1-dùng-capacity-reservation-specification-với-auto-scaling-group)
   - [1.1 Capacity Reservation preference](#11-capacity-reservation-preference)
   - [1.2 Capacity Reservation target](#12-capacity-reservation-target)
   - [1.3 Cân bằng Availability Zone](#13-cân-bằng-availability-zone)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Để target Amazon EC2 Capacity Reservation và Capacity Blocks for ML từ Auto Scaling group, bạn có thể cấu hình một Capacity Reservation preference và target trên chính group, hoặc đặt market type trên launch template cùng với một Capacity Reservation target trên group. Để chọn giữa các cơ chế này, xem [Use Capacity Reservations in your Auto Scaling group](11-02-00-use-ec2-capacity-reservations.md). Để xem các quy trình từng bước, xem [Configure your Auto Scaling group to launch instances with Capacity Reservations](11-02-02-capacity-reservation-create-asg-procedure.md).

---

## 1. Dùng Capacity Reservation specification với Auto Scaling group

**📘 Theo docs AWS**

Dùng Capacity Reservation specification (`CapacityReservationSpecification`) để cho Auto Scaling group biết cách và nơi dùng Capacity Reservation. Một Capacity Reservation specification có hai phần: một preference cho Auto Scaling biết mức độ ưu tiên reserved capacity so với capacity On-Demand, và một target tùy chọn xác định những reservation nào được dùng.

Riêng một Capacity Reservation specification đã xử lý được việc dùng On-Demand Capacity Reservation từ Auto Scaling group.

Để dùng Capacity Blocks hoặc interruptible Capacity Reservation, hãy kết hợp specification với một trong hai:
- Một market type trên launch template. Để biết thêm thông tin, xem [Target Capacity Blocks or interruptible Capacity Reservations from a launch template](11-02-02-capacity-reservation-create-asg-procedure.md#2-target-capacity-block-hoặc-interruptible-capacity-reservation-từ-launch-template).
- Một Capacity Reservation Resource Group làm target trên Auto Scaling group, cùng với distribution segments (`DistributionSegments`).

**💡 Giải thích thêm**

```
CapacityReservationSpecification
├── CapacityReservationPreference   (dùng reserved capacity mạnh tới mức nào)
└── CapacityReservationTarget       (tùy chọn: dùng reservation nào)

ODCR                           → chỉ cần specification
Capacity Block / interruptible → specification + (market type trên LT  HOẶC  Resource Group + DistributionSegments)
```

### 1.1 Capacity Reservation preference

**📘 Theo docs AWS**

Capacity Reservation preference (`CapacityReservationPreference`) cho Auto Scaling biết cách dùng Capacity Reservation khi launch instance. Chọn một trong các giá trị sau.
- **Default** (`default`) – Auto Scaling dùng Capacity Reservation specification từ launch template của bạn. Nếu Auto Scaling group dùng distribution segments, Auto Scaling thay vào đó dùng reservation theo thứ tự ưu tiên được định nghĩa trong distribution segments.
- **Capacity Reservations only** (`capacity-reservations-only`) – Auto Scaling chỉ launch instance vào một Capacity Reservation hoặc Capacity Reservation Resource Group. Nếu không có reserved capacity khả dụng, instance launch thất bại.
- **Capacity Reservations first** (`capacity-reservations-first`) – Auto Scaling launch instance vào một Capacity Reservation hoặc Capacity Reservation Resource Group khi có sẵn. Nếu không có reserved capacity khả dụng, instance được launch dưới dạng On-Demand.
- **None** (`none`) – Auto Scaling không launch instance vào Capacity Reservation. Instance chạy dưới dạng capacity On-Demand.

> **Quan trọng**
> **Distribution segments** – Chỉ hỗ trợ `default`. Bạn có thể cấu hình hành vi `capacity-reservations-only` hoặc `capacity-reservations-first` bằng cách đặt trực tiếp thứ tự ưu tiên capacity type trong distribution segments.

**💡 Giải thích thêm**

| Preference | Có reserved capacity | Không có reserved capacity |
|---|---|---|
| `default` | Theo specification trong launch template (hoặc theo thứ tự trong distribution segments) | — |
| `capacity-reservations-only` | Launch vào reservation | Launch **thất bại** |
| `capacity-reservations-first` | Launch vào reservation | Launch **On-Demand** |
| `none` | Không dùng reservation — luôn On-Demand | On-Demand |

### 1.2 Capacity Reservation target

**📘 Theo docs AWS**

Capacity Reservation target (`CapacityReservationTarget`) cho Auto Scaling biết những Capacity Reservation nào nó có thể launch instance vào. Chọn một trong các tùy chọn sau.
- **Specific Capacity Reservation** (`CapacityReservationIds`) – Cung cấp một Capacity Reservation ID. Auto Scaling launch instance vào Capacity Reservation này.
- **Capacity Reservation Resource Group** (`CapacityReservationResourceGroupArns`) – Cung cấp một ARN của Capacity Reservation Resource Group. Auto Scaling launch instance vào bất kỳ Capacity Reservation nào trong group này có thuộc tính khớp.
- **Open** – Không chỉ định target trên Auto Scaling group hay launch template. Auto Scaling launch instance vào bất kỳ open Capacity Reservation nào trong tài khoản của bạn có thuộc tính tương thích.
- **From launch template** – Không chỉ định target trên Auto Scaling group. Auto Scaling dùng Capacity Reservation target từ launch template của bạn.

> **Quan trọng**
> Chỉ cho phép một Capacity Reservation ID hoặc một Capacity Reservation Resource Group ARN làm Capacity Reservation target.
> **Thứ tự ưu tiên với distribution segments** – Khi distribution segments được cấu hình, chúng được ưu tiên hơn các thiết lập Capacity Reservation và market type trong launch template.

**💡 Giải thích thêm**

| Target | Chỉ định ở đâu | Launch vào |
|---|---|---|
| Specific (`CapacityReservationIds`) | Group | Đúng 1 reservation đó |
| Resource Group (`CapacityReservationResourceGroupArns`) | Group | Bất kỳ reservation khớp thuộc tính trong resource group |
| Open | Không ở đâu cả | Bất kỳ open reservation tương thích trong tài khoản |
| From launch template | Launch template | Theo target trong LT |

### 1.3 Cân bằng Availability Zone

**📘 Theo docs AWS**

Theo mặc định, Auto Scaling ưu tiên cân bằng Availability Zone khi dùng Capacity Reservation. Hành vi chính xác phụ thuộc vào việc On-Demand fallback có được bật hay không:
- **Có On-Demand fallback** – Auto Scaling phân bổ instance đều giữa các Availability Zone. Nếu không có reserved capacity ở một Availability Zone, instance được launch dưới dạng On-Demand để duy trì cân bằng.
- **Không có On-Demand fallback** – Auto Scaling chỉ launch instance vào Capacity Reservation. Điều này có thể dẫn tới phân bổ không đều giữa các Availability Zone, hoặc Auto Scaling group có thể không đạt desired capacity nếu reserved capacity không đủ.

**Ví dụ**
Nếu bạn có 10 Capacity Reservation ở AZ-a, 3 ở AZ-b, 1 ở AZ-c, và desired capacity là 9 instance:
- Có On-Demand fallback, Auto Scaling launch 3 instance mỗi Availability Zone (duy trì cân bằng), với một số instance có thể được launch dưới dạng On-Demand.
- Không có On-Demand fallback, Auto Scaling launch vào bất kỳ Capacity Reservation nào có sẵn, có thể dẫn tới phân bổ không đều giữa các Availability Zone. Nếu các reservation khớp không đủ cho toàn bộ desired capacity, Auto Scaling group có thể không launch đủ 9 instance.

> **Lưu ý**
> Để ưu tiên mức sử dụng Capacity Reservation hơn cân bằng Availability Zone, hãy dùng Availability Zone distribution strategy `reservations-then-balanced`. Để biết thêm thông tin, xem [Auto Scaling group Availability Zone distribution](../07%20-%20Auto%20Scaling%20groups/07-10-ec2-auto-scaling-availability-zone-balanced.md).

**💡 Giải thích thêm**

Áp vào ví dụ (AZ-a: 10 reservation, AZ-b: 3, AZ-c: 1; desired = 9):
- **Có On-Demand fallback:** 3 / 3 / 3. Ở AZ-c chỉ có 1 reservation nên phần còn lại chạy On-Demand.
- **Không có On-Demand fallback:** launch vào reservation nào có sẵn → có thể lệch giữa các AZ; nếu reservation khớp không đủ thì group có thể không đạt 9 instance.

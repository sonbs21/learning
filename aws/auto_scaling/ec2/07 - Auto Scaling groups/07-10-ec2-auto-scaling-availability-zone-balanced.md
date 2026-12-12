# Auto Scaling group Availability Zone distribution

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Auto Scaling group Availability Zone distribution**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/ec2-auto-scaling-availability-zone-balanced.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên chiến lược (**Balanced best effort**, **Balanced only**, **Reservations then balanced**) giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [07-00-auto-scaling-groups.md](07-00-auto-scaling-groups.md)

---

## 1. Các chiến lược phân bố Availability Zone

**📘 Theo docs AWS**

Thông tin sau mô tả các chiến lược Availability Zone của Auto Scaling group.

**Balanced best effort**

Auto Scaling duy trì số instance bằng nhau giữa các Availability Zone được bật. Nếu việc launch thất bại ở một Availability Zone, Auto Scaling cố launch instance ở một Availability Zone healthy khác. Chiến lược này quan trọng cho các ứng dụng cần dự phòng Availability Zone và không bị ảnh hưởng bởi group mất cân bằng.

**Balanced only**

Auto Scaling duy trì số instance bằng nhau giữa các Availability Zone được bật. Nếu việc launch thất bại ở một Availability Zone, Auto Scaling sẽ tiếp tục cố launch instance **ở chính Availability Zone đó**. Chiến lược này quan trọng để đáp ứng một số yêu cầu như workload dựa trên quorum, hoặc nếu Auto Scaling group chịu được việc mất một Availability Zone vì bạn có đủ capacity ở các Availability Zone còn lại.

**Reservations then balanced**

Auto Scaling trước tiên launch instance vào các Capacity Reservation gắn với group, ưu tiên dùng reservation hơn là phân bố đều giữa các Availability Zone được bật của group. Sau khi mọi reservation có sẵn được lấp đầy, Auto Scaling phân bố phần capacity còn lại đều giữa các Availability Zone được bật. Dùng chiến lược này cho workload nhạy cảm chi phí có dùng Capacity Reservation, như GPU, high performance computing (HPC) hoặc machine learning. Với chiến lược này, tối đa hóa mức sử dụng reservation được ưu tiên hơn phân bố đều theo Availability Zone.

Bạn chỉ định các reservation cần ưu tiên bằng cách cung cấp một Capacity Reservation group hoặc một Capacity Reservation ID riêng lẻ. Bạn có thể chỉ định target trong launch template hoặc trên Auto Scaling group bằng [CapacityReservationTarget](https://docs.aws.amazon.com/autoscaling/ec2/APIReference/API_CapacityReservationTarget.html). Để ưu tiên nhiều hơn một reservation, bạn có thể tạo một Capacity Reservation resource group. Chiến lược này hỗ trợ On-Demand Capacity Reservation, Capacity Block và interruptible Capacity Reservation.

Khi scale in, Auto Scaling gỡ các instance **không** nằm trong reservation trước, để giữ mức sử dụng reservation. Nếu cần scale in thêm, Auto Scaling mới gỡ các instance được reserve, bắt đầu từ Availability Zone có nhiều instance được reserve nhất.

Lựa chọn chiến lược phân bố Availability Zone nằm ở phần **Network** của AWS Management Console, hoặc bạn có thể dùng lệnh [create-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/create-auto-scaling-group.html) hay [update-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/update-auto-scaling-group.html).

Khi chọn chiến lược **Reservations then balanced**, bạn cũng phải chỉ định các Capacity Reservation cần ưu tiên, bằng Capacity Reservation Resource Group hoặc bằng Capacity Reservation ID riêng lẻ.

Để biết thêm, xem [Create Auto Scaling groups using launch templates](07-01-00-create-auto-scaling-groups-launch-template.md).

**💡 Giải thích thêm**

| Chiến lược | Launch lỗi ở một AZ thì | Phù hợp theo trang |
|---|---|---|
| **Balanced best effort** | Thử AZ healthy khác | Cần dự phòng AZ, chấp nhận group mất cân bằng |
| **Balanced only** | Tiếp tục thử ở chính AZ đó | Workload quorum; group đã đủ capacity khi mất 1 AZ |
| **Reservations then balanced** | (Ưu tiên lấp reservation trước, sau đó chia đều) | Workload nhạy chi phí dùng Capacity Reservation (GPU, HPC, ML) |

**Reservations then balanced** theo từng chiều:

```
scale out: lấp Capacity Reservation trước → phần còn lại chia đều giữa các AZ
scale in : gỡ instance KHÔNG thuộc reservation trước
           → cần gỡ thêm: gỡ instance reserved, bắt đầu từ AZ có nhiều instance reserved nhất
```

Chọn chiến lược ở phần **Network** trên console, hoặc qua `create-auto-scaling-group` / `update-auto-scaling-group`.

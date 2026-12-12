# Setup overview for creating a mixed instances group

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Setup overview for creating a mixed instances group**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/mixed-instances-groups-set-up-overview.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tham số API (`WeightedCapacity`, `SpotMaxPrice`, `DesiredCapacityType`…) giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [07-01-03-00-ec2-auto-scaling-mixed-instances-groups.md](07-01-03-00-ec2-auto-scaling-mixed-instances-groups.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Tổng quan](#1-tổng-quan)
2. [Linh hoạt về instance type](#2-linh-hoạt-về-instance-type)
3. [Linh hoạt về Availability Zone](#3-linh-hoạt-về-availability-zone)
4. [Spot max price](#4-spot-max-price)
5. [Capacity rebalancing chủ động](#5-capacity-rebalancing-chủ-động)
6. [Hành vi scale](#6-hành-vi-scale)
7. [Instance type sẵn có theo Region](#7-instance-type-sẵn-có-theo-region)
8. [Tài nguyên liên quan](#8-tài-nguyên-liên-quan)
9. [Giới hạn](#9-giới-hạn)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Chủ đề này đưa ra tổng quan và best practice cho việc tạo một Auto Scaling mixed instances group.

---

## 1. Tổng quan

**📘 Theo docs AWS**

Để tạo mixed instances group, bạn có hai lựa chọn:

- [Attribute-based instance type selection](07-01-03-03-create-mixed-instances-group-attribute-based-instance-type-selection.md): Định nghĩa yêu cầu compute để instance type được chọn tự động dựa trên các thuộc tính instance cụ thể của chúng.
- [Manual instance type selection](07-01-03-04-create-mixed-instances-group-manual-instance-type-selection.md): Tự chọn các instance type phù hợp với workload.

### Chọn thủ công (Manual selection)

Các bước sau mô tả cách tạo mixed instances group bằng cách tự chọn instance type:

1. Chọn một launch template có các tham số để launch EC2 instance. Các tham số trong launch template là tùy chọn, nhưng Amazon EC2 Auto Scaling không thể launch instance nếu launch template thiếu Amazon Machine Image (AMI) ID.
2. Chọn tùy chọn override launch template.
3. Tự chọn các instance type phù hợp với workload.
4. Chỉ định tỉ lệ phần trăm On-Demand Instance và Spot Instance cần launch.
5. Chọn các allocation strategy quyết định cách Amazon EC2 Auto Scaling đáp ứng capacity On-Demand và Spot từ các instance type có thể dùng.
6. Chọn các Availability Zone và VPC subnet để launch instance vào.
7. Chỉ định kích thước ban đầu của group (desired capacity) và kích thước minimum, maximum của group.

Override là cần thiết để ghi đè instance type khai báo trong launch template và dùng nhiều instance type được nhúng trong định nghĩa tài nguyên của chính Auto Scaling group. Để biết thêm về các instance type có sẵn, xem [Instance types](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/instance-types.html) trong *Amazon EC2 User Guide*.

Bạn cũng có thể cấu hình các tham số tùy chọn sau cho mỗi instance type:

- `LaunchTemplateSpecification`: Bạn có thể gán một launch template khác cho một instance type khi cần. Tùy chọn này hiện **không có trên console**. Để biết thêm, xem [Use multiple launch templates](07-01-03-06-use-multiple-launch-templates.md).
- `WeightedCapacity`: Bạn quyết định instance được tính bao nhiêu vào desired capacity so với các instance còn lại trong group. Nếu chỉ định giá trị `WeightedCapacity` cho một instance type, bạn phải chỉ định giá trị `WeightedCapacity` cho **tất cả** instance type. Mặc định, mỗi instance được tính là một vào desired capacity. Để biết thêm, xem [Configure an Auto Scaling group to use instance weights](07-01-03-05-00-instance-weighting.md).

### Chọn theo thuộc tính (Attribute-based selection)

Để Amazon EC2 Auto Scaling tự động chọn instance type dựa trên các thuộc tính instance cụ thể của chúng, dùng các bước sau để tạo mixed instances group bằng cách chỉ định yêu cầu compute:

1. Chọn một launch template có các tham số để launch EC2 instance. Các tham số trong launch template là tùy chọn, nhưng Amazon EC2 Auto Scaling không thể launch instance nếu launch template thiếu Amazon Machine Image (AMI) ID.
2. Chọn tùy chọn override launch template.
3. Chỉ định các thuộc tính instance khớp với yêu cầu compute, như yêu cầu về vCPU và memory.
4. Chỉ định tỉ lệ phần trăm On-Demand Instance và Spot Instance cần launch.
5. Chọn các allocation strategy quyết định cách Amazon EC2 Auto Scaling đáp ứng capacity On-Demand và Spot từ các instance type có thể dùng.
6. Chọn các Availability Zone và VPC subnet để launch instance vào.
7. Chỉ định kích thước ban đầu của group (desired capacity) và kích thước minimum, maximum của group.

Override là cần thiết để ghi đè instance type khai báo trong launch template và dùng một tập thuộc tính instance mô tả yêu cầu compute của bạn. Về các thuộc tính được hỗ trợ, xem [InstanceRequirements](https://docs.aws.amazon.com/autoscaling/ec2/APIReference/API_InstanceRequirements.html) trong *Amazon EC2 Auto Scaling API Reference*. Hoặc, bạn có thể dùng một launch template đã có sẵn định nghĩa thuộc tính instance.

Bạn cũng có thể cấu hình tham số `LaunchTemplateSpecification` bên trong cấu trúc overrides để gán một launch template khác cho một tập yêu cầu instance khi cần. Tùy chọn này hiện không có trên console. Để biết thêm, xem [LaunchTemplateOverrides](https://docs.aws.amazon.com/autoscaling/ec2/APIReference/API_LaunchTemplateOverrides.html) trong *Amazon EC2 Auto Scaling API Reference*.

Mặc định, bạn đặt **số instance** làm desired capacity của Auto Scaling group.

Hoặc, bạn có thể đặt giá trị desired capacity bằng **số vCPU** hoặc **lượng memory**. Để làm vậy, dùng property `DesiredCapacityType` trong API operation `CreateAutoScalingGroup` hoặc trường dropdown **Desired capacity type** trong AWS Management Console. Đây là một lựa chọn thay thế hữu ích cho [instance weights](07-01-03-05-00-instance-weighting.md).

**💡 Giải thích thêm**

Hai cách chỉ khác nhau ở bước 3:

| Bước | Manual selection | Attribute-based selection |
|---|---|---|
| 3 | Tự liệt kê instance type | Khai báo thuộc tính (vCPU, memory…) để Auto Scaling tự chọn |
| Tham số tùy chọn thêm | `LaunchTemplateSpecification`, `WeightedCapacity` (mỗi instance type) | `LaunchTemplateSpecification` (mỗi tập yêu cầu); desired capacity có thể tính theo vCPU/memory qua `DesiredCapacityType` |

---

## 2. Linh hoạt về instance type

**📘 Theo docs AWS**

Để tăng tính sẵn sàng, hãy triển khai ứng dụng trên nhiều instance type. Best practice là dùng nhiều instance type để đáp ứng yêu cầu capacity. Bằng cách này, Amazon EC2 Auto Scaling có thể launch một instance type khác nếu không đủ instance capacity ở các Availability Zone bạn chọn.

Nếu không đủ instance capacity với Spot Instance, Amazon EC2 Auto Scaling tiếp tục thử launch từ các Spot Instance pool khác. (Các pool nó dùng được quyết định bởi lựa chọn instance type và allocation strategy của bạn.) Amazon EC2 Auto Scaling giúp bạn tận dụng mức tiết kiệm của Spot Instance bằng cách launch chúng thay vì On-Demand Instance.

Chúng tôi khuyên nên linh hoạt trên **ít nhất 10 instance type** cho mỗi workload. Khi chọn instance type, đừng giới hạn bản thân ở các instance type mới phổ biến nhất. Chọn instance type thế hệ cũ hơn thường dẫn tới ít Spot interruption hơn, vì chúng ít được khách hàng On-Demand có nhu cầu.

---

## 3. Linh hoạt về Availability Zone

**📘 Theo docs AWS**

Chúng tôi đặc biệt khuyên bạn trải Auto Scaling group qua nhiều Availability Zone. Với nhiều Availability Zone, bạn có thể thiết kế ứng dụng tự động failover giữa các zone để có khả năng phục hồi tốt hơn.

Một lợi ích thêm là bạn có thể truy cập một pool capacity Amazon EC2 sâu hơn so với group chỉ ở một Availability Zone. Vì capacity dao động độc lập cho mỗi instance type ở mỗi Availability Zone, bạn thường có thể có thêm compute capacity khi linh hoạt cả về instance type lẫn Availability Zone.

Để biết thêm về việc dùng nhiều Availability Zone, xem [Example: Distribute instances across Availability Zones](../01%20-%20What%20is%20Amazon%20EC2%20Auto%20Scaling/01-01-auto-scaling-benefits.md).

---

## 4. Spot max price

**📘 Theo docs AWS**

Khi tạo Auto Scaling group bằng AWS CLI hoặc SDK, bạn có thể chỉ định tham số `SpotMaxPrice`. Tham số `SpotMaxPrice` quyết định mức giá tối đa bạn sẵn sàng trả cho một giờ Spot Instance.

Khi bạn chỉ định tham số `WeightedCapacity` trong overrides (hoặc `"DesiredCapacityType": "vcpu"` hay `"DesiredCapacityType": "memory-mib"` ở cấp group), giá tối đa biểu thị **giá tối đa trên mỗi đơn vị**, không phải giá tối đa cho cả một instance.

Chúng tôi đặc biệt khuyên bạn **không** chỉ định giá tối đa. Ứng dụng có thể không chạy nếu bạn không nhận được Spot Instance nào, chẳng hạn khi giá tối đa quá thấp. Nếu bạn không chỉ định giá tối đa, giá tối đa mặc định là giá On-Demand. Bạn chỉ trả giá Spot cho các Spot Instance bạn launch. Bạn vẫn nhận được mức giảm giá sâu mà Spot Instance mang lại. Các mức giảm này có được nhờ giá Spot ổn định với [mô hình giá Spot](https://aws.amazon.com/blogs/compute/new-amazon-ec2-spot-pricing/). Để biết thêm, xem [Pricing and savings](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/using-spot-instances.html#spot-pricing) trong *Amazon EC2 User Guide*.

---

## 5. Capacity rebalancing chủ động

**📘 Theo docs AWS**

Nếu use case cho phép, chúng tôi khuyên dùng Capacity Rebalancing. Capacity Rebalancing giúp bạn duy trì tính sẵn sàng của workload bằng cách chủ động thay thế các Spot Instance có nguy cơ bị gián đoạn.

Khi bật Capacity Rebalancing, Amazon EC2 Auto Scaling cố gắng chủ động thay thế các Spot Instance đã nhận được EC2 instance rebalance recommendation. Điều này cho cơ hội cân bằng lại workload sang các Spot Instance mới không có nguy cơ gián đoạn cao.

Để biết thêm, xem [Capacity Rebalancing in Auto Scaling to replace at-risk Spot Instances](../11%20-%20Work%20with%20other%20services/11-01-00-ec2-auto-scaling-capacity-rebalancing.md).

---

## 6. Hành vi scale

**📘 Theo docs AWS**

Khi tạo mixed instances group, mặc định nó dùng On-Demand Instance. Để dùng Spot Instance, bạn phải sửa tỉ lệ phần trăm của group được launch dưới dạng On-Demand Instance. Bạn có thể chỉ định bất kỳ số nào từ 0 đến 100 cho tỉ lệ On-Demand.

Tùy chọn, bạn cũng có thể chỉ định một số lượng On-Demand Instance cơ sở (base) để bắt đầu. Nếu làm vậy, khi group scale out, Amazon EC2 Auto Scaling chờ tới khi launch xong base capacity On-Demand rồi mới launch Spot Instance. Mọi thứ vượt quá base capacity dùng tỉ lệ On-Demand để quyết định launch bao nhiêu On-Demand Instance và Spot Instance.

Amazon EC2 Auto Scaling chuyển tỉ lệ phần trăm thành số instance tương ứng. Nếu kết quả ra số lẻ, nó **làm tròn lên** số nguyên tiếp theo theo hướng có lợi cho On-Demand Instance.

Bảng sau minh họa hành vi của Auto Scaling group khi kích thước tăng và giảm.

**Ví dụ: Hành vi scale**

| Purchase option | Group size 10 | 20 | 30 | 40 |
|---|---|---|---|---|
| **Ví dụ 1**: base 10, On-Demand/Spot 50/50% | | | | |
| On-Demand Instance (base) | 10 | 10 | 10 | 10 |
| On-Demand Instance | 0 | 5 | 10 | 15 |
| Spot Instance | 0 | 5 | 10 | 15 |
| **Ví dụ 2**: base 0, On-Demand/Spot 0/100% | | | | |
| On-Demand Instance (base) | 0 | 0 | 0 | 0 |
| On-Demand Instance | 0 | 0 | 0 | 0 |
| Spot Instance | 10 | 20 | 30 | 40 |
| **Ví dụ 3**: base 0, On-Demand/Spot 60/40% | | | | |
| On-Demand Instance (base) | 0 | 0 | 0 | 0 |
| On-Demand Instance | 6 | 12 | 18 | 24 |
| Spot Instance | 4 | 8 | 12 | 16 |
| **Ví dụ 4**: base 0, On-Demand/Spot 100/0% | | | | |
| On-Demand Instance (base) | 0 | 0 | 0 | 0 |
| On-Demand Instance | 10 | 20 | 30 | 40 |
| Spot Instance | 0 | 0 | 0 | 0 |
| **Ví dụ 5**: base 12, On-Demand/Spot 0/100% | | | | |
| On-Demand Instance (base) | 10 | 12 | 12 | 12 |
| On-Demand Instance | 0 | 0 | 0 | 0 |
| Spot Instance | 0 | 8 | 18 | 28 |

Khi kích thước group *tăng*, Amazon EC2 Auto Scaling cố gắng cân bằng capacity đều giữa các Availability Zone bạn chỉ định. Sau đó, nó launch instance type theo allocation strategy đã chỉ định.

Khi kích thước group *giảm*, Amazon EC2 Auto Scaling trước tiên xác định loại nào (Spot hay On-Demand) cần bị terminate. Sau đó, nó cố gắng terminate instance một cách cân bằng giữa các Availability Zone bạn chỉ định. Nó cũng ưu tiên terminate instance theo cách sát hơn với allocation strategy của bạn. Để biết về termination policy, xem [Configure termination policies for Amazon EC2 Auto Scaling](../08%20-%20Scale%20your%20group/08-08-01-00-ec2-auto-scaling-termination-policies.md).

**💡 Giải thích thêm**

Cách đọc bảng, theo quy tắc trên trang:

```
instance cần launch = base On-Demand (lấp trước)
                     + phần còn lại chia theo tỉ lệ On-Demand/Spot (số lẻ làm tròn lên về phía On-Demand)
```

- Ví dụ 1, size 20: base 10 → còn 10, chia 50/50 → 5 On-Demand + 5 Spot.
- Ví dụ 5, size 10: base là 12 nhưng group chỉ có 10 → cả 10 đều là On-Demand base, chưa có Spot.

---

## 7. Instance type sẵn có theo Region

**📘 Theo docs AWS**

Mức độ sẵn có của EC2 instance type thay đổi theo AWS Region. Ví dụ, instance type thế hệ mới nhất có thể chưa có ở một Region nào đó. Do sự khác biệt về instance sẵn có giữa các Region, bạn có thể gặp vấn đề khi gửi request bằng code nếu nhiều instance type trong overrides không có ở Region của bạn. Dùng nhiều instance type không có ở Region có thể khiến request **thất bại hoàn toàn**. Để giải quyết, thử lại request với các instance type khác, đảm bảo mỗi instance type đều có ở Region. Để tìm instance type được cung cấp theo vị trí, dùng lệnh [describe-instance-type-offerings](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/ec2/describe-instance-type-offerings.html). Để biết thêm, xem [Finding an Amazon EC2 instance type](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/instance-discovery.html) trong *Amazon EC2 User Guide*.

---

## 8. Tài nguyên liên quan

**📘 Theo docs AWS**

Để xem thêm best practice cho Spot Instance, xem [Best practices for EC2 Spot](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/spot-best-practices.html) trong *Amazon EC2 User Guide*.

---

## 9. Giới hạn

**📘 Theo docs AWS**

Sau khi thêm overrides vào Auto Scaling group bằng một [mixed instances policy](https://docs.aws.amazon.com/autoscaling/ec2/APIReference/API_MixedInstancesPolicy.html), bạn có thể **cập nhật** overrides bằng lời gọi API `UpdateAutoScalingGroup` nhưng **không thể xóa** chúng. Để gỡ hoàn toàn overrides, trước tiên bạn phải chuyển Auto Scaling group sang dùng launch template hoặc launch configuration thay vì mixed instances policy. Sau đó, bạn có thể thêm lại mixed instances policy mà không có overrides nào.

**💡 Giải thích thêm**

```
Muốn xóa overrides:
mixed instances policy (có overrides)
   → chuyển group sang launch template / launch configuration
   → thêm lại mixed instances policy (không overrides)
```

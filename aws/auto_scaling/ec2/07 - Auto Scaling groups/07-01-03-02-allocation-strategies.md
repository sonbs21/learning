# Allocation strategies for multiple instance types

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Allocation strategies for multiple instance types**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/allocation-strategies.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên allocation strategy (`price-capacity-optimized`, `lowest-price`…) và tên tham số giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [07-01-03-00-ec2-auto-scaling-mixed-instances-groups.md](07-01-03-00-ec2-auto-scaling-mixed-instances-groups.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Spot Instance](#1-spot-instance)
2. [On-Demand Instance](#2-on-demand-instance)
3. [Allocation strategy hoạt động thế nào với weight](#3-allocation-strategy-hoạt-động-thế-nào-với-weight)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Khi dùng nhiều instance type, bạn quản lý cách Amazon EC2 Auto Scaling đáp ứng capacity On-Demand và Spot từ các instance type có thể dùng. Để làm vậy, bạn chỉ định các allocation strategy.

Để xem lại best practice cho mixed instances group, xem [Setup overview for creating a mixed instances group](07-01-03-01-mixed-instances-groups-set-up-overview.md).

---

## 1. Spot Instance

**📘 Theo docs AWS**

Amazon EC2 Auto Scaling cung cấp các allocation strategy sau cho Spot Instance:

**`price-capacity-optimized` (khuyến nghị)**
Allocation strategy tối ưu theo giá và capacity xem xét **cả giá lẫn capacity** để chọn các Spot Instance pool ít có khả năng bị gián đoạn nhất và có giá thấp nhất có thể.
Chúng tôi khuyên dùng strategy này khi mới bắt đầu. Để biết thêm, xem [Introducing the price-capacity-optimized allocation strategy for EC2 Spot Instances](https://aws.amazon.com/blogs/compute/introducing-price-capacity-optimized-allocation-strategy-for-ec2-spot-instances/) trên AWS blog.

**`capacity-optimized`**
Amazon EC2 Auto Scaling yêu cầu Spot Instance từ pool có capacity tối ưu cho số instance đang launch.
Với Spot Instance, giá thay đổi chậm theo thời gian dựa trên xu hướng dài hạn của cung và cầu. Tuy nhiên, capacity dao động theo thời gian thực. Strategy `capacity-optimized` tự động launch Spot Instance vào các pool sẵn có nhất bằng cách xem dữ liệu capacity thời gian thực và dự đoán pool nào sẵn có nhất. Điều này giúp giảm thiểu khả năng gián đoạn cho các workload có thể có chi phí gián đoạn cao hơn, liên quan tới việc khởi động lại công việc và checkpoint. Để cho một số instance type có cơ hội được launch trước cao hơn, dùng `capacity-optimized-prioritized`.

**`capacity-optimized-prioritized`**
Bạn đặt thứ tự instance type trong launch template overrides từ ưu tiên cao nhất tới thấp nhất (từ đầu tới cuối danh sách). Amazon EC2 Auto Scaling tôn trọng thứ tự ưu tiên instance type theo cách best-effort nhưng **ưu tiên tối ưu capacity trước**. Đây là lựa chọn tốt cho các workload mà khả năng gián đoạn phải được giảm thiểu, nhưng sự ưu tiên một số instance type cũng quan trọng. Nếu On-Demand allocation strategy được đặt là `prioritized`, cùng thứ tự ưu tiên đó được áp dụng khi đáp ứng capacity On-Demand.

**`lowest-price` (không khuyến nghị)**
Chúng tôi không khuyên dùng strategy `lowest-price` vì nó có rủi ro gián đoạn cao nhất cho Spot Instance.
Amazon EC2 Auto Scaling yêu cầu Spot Instance từ các pool giá thấp nhất trong một Availability Zone, trong số N Spot pool bạn chỉ định ở thiết lập **Lowest priced pools**. Ví dụ, nếu bạn chỉ định bốn instance type và bốn Availability Zone, Auto Scaling group có thể truy cập tối đa 16 Spot pool. (Bốn pool ở mỗi Availability Zone.) Nếu bạn chỉ định hai Spot pool (N=2) cho allocation strategy, Auto Scaling group có thể lấy từ hai pool giá thấp nhất mỗi Availability Zone để đáp ứng capacity Spot.
Strategy `lowest-price` **chỉ có khi dùng AWS CLI**.
Amazon EC2 Auto Scaling cố gắng lấy Spot Instance từ N pool bạn chỉ định. Tuy nhiên, nếu một pool hết Spot capacity trước khi đáp ứng đủ desired capacity, Amazon EC2 Auto Scaling tiếp tục đáp ứng request bằng cách lấy từ pool giá thấp tiếp theo. Để đạt desired capacity, bạn có thể nhận Spot Instance từ nhiều pool hơn số N đã chỉ định. Tương tự, nếu đa số pool không có Spot capacity, bạn có thể nhận đủ desired capacity từ ít pool hơn số N đã chỉ định.

> **Lưu ý**
> Nếu bạn cấu hình Spot Instance launch với [AMD SEV-SNP](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/sev-snp.html) được bật, bạn bị tính thêm một khoản phí sử dụng theo giờ bằng 10% [giá On-Demand theo giờ](https://aws.amazon.com/ec2/pricing/on-demand/) của instance type đã chọn. Nếu allocation strategy dùng giá làm đầu vào, Amazon EC2 Auto Scaling không tính khoản phí thêm này; chỉ giá Spot được dùng.

**💡 Giải thích thêm**

| Spot allocation strategy | Tiêu chí chọn pool | Ghi chú theo trang này |
|---|---|---|
| `price-capacity-optimized` | Cả giá và capacity | Khuyến nghị, nhất là khi mới bắt đầu |
| `capacity-optimized` | Capacity thời gian thực | Cho workload có chi phí gián đoạn cao |
| `capacity-optimized-prioritized` | Capacity trước, rồi thứ tự ưu tiên instance type | Best-effort với thứ tự |
| `lowest-price` | Giá thấp nhất trong N pool mỗi AZ | Không khuyến nghị (rủi ro gián đoạn cao nhất); chỉ qua AWS CLI |

---

## 2. On-Demand Instance

**📘 Theo docs AWS**

Amazon EC2 Auto Scaling cung cấp các allocation strategy sau có thể dùng cho On-Demand Instance:

**`lowest-price`**
Amazon EC2 Auto Scaling tự động triển khai instance type có giá thấp nhất ở mỗi Availability Zone dựa trên giá On-Demand hiện tại.
Để đạt desired capacity, bạn có thể nhận On-Demand Instance thuộc nhiều hơn một instance type ở mỗi Availability Zone. Điều này phụ thuộc vào lượng capacity bạn yêu cầu.

**`prioritized`**
Khi đáp ứng capacity On-Demand, Amazon EC2 Auto Scaling xác định instance type nào dùng trước dựa trên thứ tự instance type trong danh sách launch template overrides. Ví dụ, giả sử bạn chỉ định ba launch template override theo thứ tự: `c5.large`, `c4.large` và `c3.large`. Khi On-Demand Instance được launch, Auto Scaling group đáp ứng capacity On-Demand theo thứ tự: `c5.large`, `c4.large`, rồi `c3.large`.

Cân nhắc những điều sau khi quản lý thứ tự ưu tiên On-Demand Instance:

- Bạn có thể trả trước để được giảm giá đáng kể cho On-Demand Instance bằng Savings Plans hoặc Reserved Instance. Để biết thêm, xem trang [Amazon EC2 pricing](https://aws.amazon.com/ec2/pricing/).
- Với Reserved Instance, mức giá giảm trên giá On-Demand thông thường được áp dụng nếu Amazon EC2 Auto Scaling launch các instance type khớp. Vì vậy, nếu bạn có Reserved Instance chưa dùng cho `c4.large`, bạn có thể đặt thứ tự ưu tiên instance type để ưu tiên cao nhất cho instance type `c4.large` tương ứng với Reserved Instance. Khi một instance `c4.large` được launch, bạn nhận giá Reserved Instance.
- Với Savings Plans, mức giá giảm trên giá On-Demand thông thường được áp dụng khi dùng Amazon EC2 Instance Savings Plans hoặc Compute Savings Plans. Với Savings Plans, bạn linh hoạt hơn khi ưu tiên instance type. Miễn là bạn dùng instance type được Savings Plans bao phủ, bạn có thể đặt chúng theo bất kỳ thứ tự ưu tiên nào. Bạn cũng có thể thỉnh thoảng đổi toàn bộ thứ tự instance type mà vẫn nhận mức giá giảm của Savings Plans. Để biết thêm về Savings Plans, xem [Savings Plans User Guide](https://docs.aws.amazon.com/savingsplans/latest/userguide/).

**💡 Giải thích thêm**

| On-Demand allocation strategy | Cách chọn | Khi nào hợp theo trang này |
|---|---|---|
| `lowest-price` | Instance type rẻ nhất mỗi AZ theo giá On-Demand hiện tại | Muốn rẻ nhất |
| `prioritized` | Theo thứ tự trong danh sách overrides | Muốn dùng hết Reserved Instance chưa dùng (đưa type đó lên đầu), hoặc theo thứ tự tùy ý khi có Savings Plans |

---

## 3. Allocation strategy hoạt động thế nào với weight

**📘 Theo docs AWS**

Khi bạn chỉ định tham số `WeightedCapacity` trong overrides (hoặc `"DesiredCapacityType": "vcpu"` hay `"DesiredCapacityType": "memory-mib"` ở cấp group), các allocation strategy hoạt động **giống hệt** như với các Auto Scaling group khác.

Giả sử bạn có một Auto Scaling group với nhiều instance type có số vCPU khác nhau. Bạn dùng `lowest-price` cho cả allocation strategy Spot và On-Demand. Nếu bạn chọn gán weight dựa trên số vCPU của mỗi instance type, Amazon EC2 Auto Scaling launch bất kỳ instance type nào có **giá thấp nhất trên mỗi đơn vị weight** bạn gán (ví dụ, trên mỗi vCPU) tại thời điểm đáp ứng. Nếu là Spot Instance, nghĩa là giá Spot thấp nhất trên mỗi vCPU. Nếu là On-Demand Instance, nghĩa là giá On-Demand thấp nhất trên mỗi vCPU.

Để biết thêm, xem [Configure an Auto Scaling group to use instance weights](07-01-03-05-00-instance-weighting.md).

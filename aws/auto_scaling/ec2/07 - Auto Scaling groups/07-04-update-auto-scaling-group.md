# Update an Auto Scaling group

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Update an Auto Scaling group**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/update-auto-scaling-group.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tab, nút trên console và tham số API (`OnDemandBaseCapacity`…) giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [07-00-auto-scaling-groups.md](07-00-auto-scaling-groups.md)

---

## Mục lục

0. [Phần mở đầu: cập nhật group](#0-phần-mở-đầu-cập-nhật-group)
1. [Update Auto Scaling instances](#1-update-auto-scaling-instances)
2. [Allocation strategy và thay đổi capacity](#2-allocation-strategy-và-thay-đổi-capacity)

---

## 0. Phần mở đầu: cập nhật group

**📘 Theo docs AWS**

Bạn có thể cập nhật hầu hết các thông tin chi tiết của Auto Scaling group. Bạn **không thể** cập nhật tên của Auto Scaling group hoặc đổi AWS Region của nó.

**Để cập nhật Auto Scaling group (console)**

1. Mở Amazon EC2 console tại <https://console.aws.amazon.com/ec2/>, và chọn **Auto Scaling Groups** ở navigation pane.
2. Chọn Auto Scaling group của bạn để hiển thị thông tin về group, với các tab **Details**, **Activity**, **Automatic scaling**, **Instance management**, **Monitoring** và **Instance refresh**.
3. Chọn các tab ứng với vùng cấu hình bạn quan tâm và cập nhật các thiết lập khi cần. Với mỗi thiết lập bạn sửa, chọn **Update** để lưu thay đổi vào cấu hình của Auto Scaling group.
   - Tab **Details**

     Đây là các thiết lập chung của Auto Scaling group. Bạn có thể sửa và quản lý chúng giống như lúc tạo Auto Scaling group.

     Phần **Advanced configurations** có một số tùy chọn không có khi tạo group, như [termination policies](../08%20-%20Scale%20your%20group/08-08-01-00-ec2-auto-scaling-termination-policies.md), [cooldown](../08%20-%20Scale%20your%20group/08-06-03-ec2-auto-scaling-scaling-cooldowns.md), [suspended processes](../08%20-%20Scale%20your%20group/08-09-00-as-suspend-resume-processes.md) và [maximum instance lifetime](../09%20-%20Replace%20your%20instances/09-02-asg-max-instance-lifetime.md). Bạn cũng có thể xem, nhưng không sửa được, placement group và [service-linked role](../12%20-%20Security/12-04-04-autoscaling-service-linked-role.md) của Auto Scaling group.
   - Tab **Integrations**
     - **Load balancing** – [Elastic Load Balancing](../11%20-%20Work%20with%20other%20services/11-06-00-autoscaling-load-balancer.md)

       Nếu group được gắn với tài nguyên Elastic Load Balancing, xem [Add an Availability Zone](../11%20-%20Work%20with%20other%20services/11-06-05-as-add-az-console.md) trước khi đổi Availability Zone. Một số hạn chế của load balancer có thể ngăn bạn áp dụng thay đổi Availability Zone của group sang Availability Zone của load balancer.
     - **VPC Lattice integration options** – [VPC Lattice](../11%20-%20Work%20with%20other%20services/11-07-00-ec2-auto-scaling-vpc-lattice.md)
     - **ARC zonal shift** – [Auto Scaling group zonal shift](07-09-00-ec2-auto-scaling-zonal-shift.md)
   - Tab **Automatic scaling**
     - **Dynamic scaling policies** – [Dynamic scaling policies](../08%20-%20Scale%20your%20group/08-06-00-as-scale-based-on-demand.md)
     - **Predictive scaling policies** – [Predictive scaling policies](../08%20-%20Scale%20your%20group/08-07-00-ec2-auto-scaling-predictive-scaling.md)
     - **Scheduled actions** – [Scheduled actions](../08%20-%20Scale%20your%20group/08-05-00-ec2-auto-scaling-scheduled-scaling.md)
   - Tab **Instance management**
     - **Lifecycle hooks** – [Lifecycle hooks](07-07-00-lifecycle-hooks.md)
     - **Warm pool** – [Warm pools](07-08-00-ec2-auto-scaling-warm-pools.md)
   - Tab **Activity**
     - **Activity notifications** – [Amazon SNS notifications](../10%20-%20Monitor/10-05-ec2-auto-scaling-sns-notifications.md)
   - Tab **Monitoring**
     - Tab này chỉ có một tùy chọn duy nhất, cho phép bạn bật hoặc tắt [CloudWatch group metrics collection](../10%20-%20Monitor/10-03-02-ec2-auto-scaling-metrics.md).

**Để cập nhật Auto Scaling group bằng command line**

Bạn có thể dùng một trong các lệnh sau:

- [update-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/update-auto-scaling-group.html) (AWS CLI)
- [Update-ASAutoScalingGroup](https://docs.aws.amazon.com/powershell/latest/reference/items/Update-ASAutoScalingGroup.html) (AWS Tools for Windows PowerShell)

**💡 Giải thích thêm**

- Hai thứ **cố định** sau khi tạo group: **tên** và **Region**. Mọi thứ khác trang này liệt kê đều sửa được.
- Bảng tra nhanh "muốn sửa gì thì vào tab nào", đúng theo danh sách ở trên:

| Muốn sửa | Tab |
|---|---|
| Thiết lập chung; termination policies, cooldown, suspended processes, maximum instance lifetime | **Details** (phần **Advanced configurations** cho 4 mục sau) |
| Load balancer, VPC Lattice, ARC zonal shift | **Integrations** |
| Dynamic / predictive scaling policies, scheduled actions | **Automatic scaling** |
| Lifecycle hooks, warm pool | **Instance management** |
| SNS notifications | **Activity** |
| Bật/tắt CloudWatch group metrics | **Monitoring** |

- Placement group và service-linked role: **chỉ xem**, không sửa.

---

## 1. Update Auto Scaling instances

**📘 Theo docs AWS**

Nếu bạn gắn một launch template hoặc launch configuration mới vào Auto Scaling group, mọi instance **mới** sẽ nhận cấu hình đã cập nhật. Các instance **đang có** vẫn tiếp tục chạy với cấu hình mà chúng được launch ban đầu. Để áp dụng thay đổi cho các instance đang có, bạn có các lựa chọn sau:

- Bắt đầu một instance refresh để thay thế các instance cũ. Để biết thêm, xem [Use an instance refresh to update instances in an Auto Scaling group](../09%20-%20Replace%20your%20instances/09-01-00-asg-instance-refresh.md).
- Chờ các scaling activity dần dần thay instance cũ bằng instance mới dựa trên [termination policies](../08%20-%20Scale%20your%20group/08-08-00-as-instance-termination.md) của bạn.
- Terminate chúng thủ công để Auto Scaling group thay thế.

> **Lưu ý**
> Bạn có thể thay đổi các thuộc tính instance sau bằng cách chỉ định chúng trong launch template hoặc launch configuration:
> - Amazon Machine Image (AMI)
> - block devices
> - key pair
> - instance type
> - security groups
> - user data
> - monitoring
> - IAM instance profile
> - placement tenancy
> - kernel
> - ramdisk
> - instance có public IP address hay không
> - chiến lược Availability Zone distribution

**💡 Giải thích thêm**

- Đổi launch template/launch configuration **không** đụng tới instance đang chạy. Chỉ instance launch **sau** thay đổi mới dùng cấu hình mới.
- Ba cách để instance cũ được thay bằng instance mới, theo trang này:

| Cách | Tốc độ | Ai làm |
|---|---|---|
| Instance refresh | Chủ động, thay một lượt | Bạn khởi động, Auto Scaling thay |
| Chờ scaling activity | Dần dần, tùy lúc scale | Theo termination policies |
| Terminate thủ công | Ngay khi bạn terminate | Bạn terminate, group launch instance thay thế |

- Danh sách trong Lưu ý là những thuộc tính instance thay đổi được **thông qua** launch template/launch configuration, không phải sửa trực tiếp trên group.

---

## 2. Allocation strategy và thay đổi capacity

**📘 Theo docs AWS**

Khi bạn đổi allocation strategy của Auto Scaling group, các instance đang có **không** bị thay thế. Mọi instance mới được launch do sự kiện scale out sẽ theo allocation strategy mới. Mọi sự kiện scale in sau này sẽ theo [termination policy](../08%20-%20Scale%20your%20group/08-08-01-00-ec2-auto-scaling-termination-policies.md) và dùng allocation strategy mới nếu termination policy được đặt là `Default` hoặc `AllocationStrategy`. Ví dụ, nếu bạn đổi allocation strategy từ `lowest-price` sang `price-capacity-optimized`, có thể không có instance nào bị terminate, nhưng mọi instance mới sẽ được launch theo allocation strategy mới. Thay đổi instance type không ảnh hưởng đến các instance đang có.

Khi bạn đổi một số tham số như [OnDemandBaseCapacity](https://docs.aws.amazon.com/autoscaling/ec2/APIReference/API_InstancesDistribution.html) hoặc [OnDemandPercentageAboveBaseCapacity](https://docs.aws.amazon.com/autoscaling/ec2/APIReference/API_InstancesDistribution.html), Auto Scaling sẽ **tự động rebalance** nếu tỉ lệ On-Demand Instance và Spot Instance không khớp với đặc tả mới. Ví dụ, giả sử một Auto Scaling group có `OnDemandPercentageAboveBaseCapacity` đặt 50% On-Demand Instance và 50% Spot Instance. Sau đó, `OnDemandPercentageAboveBaseCapacity` được tăng lên 100% On-Demand Instance. Auto Scaling group sẽ chủ động rebalance bằng cách launch On-Demand Instance mới và terminate Spot Instance. [Instance maintenance policy](07-06-01-instance-maintenance-policy-overview-and-considerations.md) bạn đã định nghĩa quyết định thứ tự của các hoạt động launch và terminate.

**💡 Giải thích thêm**

Hai loại thay đổi trong đoạn này cư xử **ngược nhau**:

| Thay đổi | Instance đang có | Khi nào có hiệu lực |
|---|---|---|
| Allocation strategy (vd. `lowest-price` → `price-capacity-optimized`) | Giữ nguyên | Lần scale out sau; scale in sau nếu termination policy là `Default` hoặc `AllocationStrategy` |
| Instance type | Giữ nguyên | Instance launch sau đó |
| `OnDemandBaseCapacity` / `OnDemandPercentageAboveBaseCapacity` | **Bị thay** nếu tỉ lệ On-Demand/Spot lệch với giá trị mới | Ngay: Auto Scaling tự rebalance |

Ví dụ của trang: 50/50 → 100% On-Demand thì group launch On-Demand mới và terminate Spot. Launch trước hay terminate trước do instance maintenance policy quyết định.

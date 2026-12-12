# Create mixed instances group using attribute-based instance type selection

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Create mixed instances group using attribute-based instance type selection**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/create-mixed-instances-group-attribute-based-instance-type-selection.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên nút console, tên tham số API và code block giữ nguyên (các giá trị như `my-asg`, `my-launch-template`, subnet ID là placeholder để bạn thay).
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [07-01-03-00-ec2-auto-scaling-mixed-instances-groups.md](07-01-03-00-ec2-auto-scaling-mixed-instances-groups.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Attribute-based instance type selection hoạt động thế nào](#1-attribute-based-instance-type-selection-hoạt-động-thế-nào)
2. [Price protection](#2-price-protection)
3. [Performance protection](#3-performance-protection)
4. [Điều kiện tiên quyết](#4-điều-kiện-tiên-quyết)
5. [Tạo mixed instances group (console)](#5-tạo-mixed-instances-group-console)
6. [Tạo mixed instances group (AWS CLI)](#6-tạo-mixed-instances-group-aws-cli)
7. [Cấu hình ví dụ](#7-cấu-hình-ví-dụ)
8. [Xem trước instance type](#8-xem-trước-instance-type)
9. [Tài nguyên liên quan](#9-tài-nguyên-liên-quan)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Thay vì tự chọn instance type cho mixed instances group, bạn có thể chỉ định một tập thuộc tính instance mô tả yêu cầu compute của mình. Khi Amazon EC2 Auto Scaling launch instance, mọi instance type mà Auto Scaling group dùng phải khớp với các thuộc tính instance bạn yêu cầu. Cách này gọi là *attribute-based instance type selection*.

Cách tiếp cận này lý tưởng cho các workload và framework linh hoạt được về instance type mà chúng dùng, như container, big data và CI/CD.

Lợi ích của attribute-based instance type selection:

- **Linh hoạt tối ưu cho Spot Instance**: Amazon EC2 Auto Scaling có thể chọn từ rất nhiều instance type để launch Spot Instance. Điều này đáp ứng best practice của Spot là linh hoạt về instance type, giúp dịch vụ Amazon EC2 Spot có cơ hội tốt hơn để tìm và cấp phát lượng compute capacity bạn cần.
- **Dễ dàng dùng đúng instance type**: Với rất nhiều instance type hiện có, việc tìm đúng instance type cho workload có thể mất thời gian. Khi bạn chỉ định thuộc tính instance, các instance type sẽ tự động có các thuộc tính mà workload của bạn cần.
- **Tự động dùng instance type mới**: Auto Scaling group của bạn có thể dùng instance type thế hệ mới hơn khi chúng được ra mắt. Instance type thế hệ mới hơn được tự động dùng khi chúng khớp với yêu cầu của bạn và phù hợp với các allocation strategy bạn chọn cho Auto Scaling group.

---

## 1. Attribute-based instance type selection hoạt động thế nào

**📘 Theo docs AWS**

Với attribute-based instance type selection, thay vì cung cấp danh sách instance type cụ thể, bạn cung cấp danh sách thuộc tính instance mà instance của bạn cần, ví dụ:

- **vCPU count**: Số vCPU tối thiểu và tối đa mỗi instance.
- **Memory**: Số GiB memory tối thiểu và tối đa mỗi instance.
- **Local storage**: Dùng EBS hay instance store volume làm local storage.
- **Burstable performance**: Có dùng instance family T hay không, gồm các loại T4g, T3a, T3 và T2.

Có nhiều tùy chọn để định nghĩa yêu cầu instance. Để xem mô tả từng tùy chọn và giá trị mặc định, xem [InstanceRequirements](https://docs.aws.amazon.com/autoscaling/ec2/APIReference/API_InstanceRequirements.html) trong *Amazon EC2 Auto Scaling API Reference*.

Khi Auto Scaling group cần launch một instance, nó sẽ tìm các instance type khớp với thuộc tính bạn chỉ định và có sẵn ở Availability Zone đó. Sau đó allocation strategy quyết định launch instance type nào trong số các instance type khớp. Mặc định, attribute-based instance type selection bật sẵn tính năng price protection để ngăn Auto Scaling group launch các instance type vượt quá ngưỡng ngân sách của bạn.

Mặc định, bạn dùng số instance làm đơn vị đo khi đặt desired capacity của Auto Scaling group, nghĩa là mỗi instance được tính là một đơn vị.

Hoặc, bạn có thể đặt giá trị desired capacity bằng số vCPU hoặc lượng memory. Để làm vậy, dùng trường dropdown **Desired capacity type** trong AWS Management Console hoặc property `DesiredCapacityType` trong API operation `CreateAutoScalingGroup` hay `UpdateAutoScalingGroup`. Amazon EC2 Auto Scaling khi đó launch số instance cần thiết để đạt desired capacity về vCPU hoặc memory. Ví dụ, nếu bạn dùng vCPU làm desired capacity type và dùng instance có 2 vCPU mỗi cái, desired capacity 10 vCPU sẽ launch 5 instance. Đây là lựa chọn thay thế hữu ích cho [instance weights](07-01-03-05-00-instance-weighting.md).

**💡 Giải thích thêm**

```
Thuộc tính bạn khai báo (vCPU, memory, …)
   → lọc instance type khớp + có sẵn ở AZ
   → loại instance type vượt ngưỡng price protection (bật mặc định)
   → allocation strategy chọn instance type để launch
```

---

## 2. Price protection

**📘 Theo docs AWS**

Với price protection, bạn có thể chỉ định mức giá tối đa sẵn sàng trả cho các EC2 instance do Auto Scaling group launch. Price protection là tính năng ngăn Auto Scaling group dùng các instance type mà bạn cho là quá đắt, kể cả khi chúng tình cờ khớp với các thuộc tính bạn chỉ định.

Price protection được **bật mặc định** và có ngưỡng giá riêng cho On-Demand Instance và Spot Instance. Khi Amazon EC2 Auto Scaling cần launch instance mới, mọi instance type có giá trên ngưỡng tương ứng sẽ không được launch.

### 2.1 On-Demand price protection

**📘 Theo docs AWS**

Với On-Demand Instance, bạn định nghĩa giá On-Demand tối đa sẵn sàng trả dưới dạng một tỉ lệ phần trăm **cao hơn** một giá On-Demand được xác định. Giá On-Demand được xác định là giá của instance type thế hệ hiện tại thuộc C, M hoặc R có giá thấp nhất mang các thuộc tính bạn chỉ định.

Nếu không định nghĩa rõ giá trị On-Demand price protection, giá On-Demand tối đa mặc định **cao hơn 20%** so với giá On-Demand được xác định sẽ được dùng.

### 2.2 Spot price protection

**📘 Theo docs AWS**

Mặc định, Amazon EC2 Auto Scaling sẽ tự động áp dụng Spot Instance price protection tối ưu để luôn chọn từ một dải rộng instance type. Bạn cũng có thể tự đặt price protection. Tuy nhiên, để Amazon EC2 Auto Scaling làm thay bạn có thể tăng khả năng capacity Spot của bạn được đáp ứng.

Bạn có thể tự chỉ định price protection bằng một trong các tùy chọn sau. Nếu tự đặt price protection, chúng tôi khuyên dùng tùy chọn đầu tiên.

- **Một tỉ lệ phần trăm của một *giá On-Demand* được xác định**: Giá On-Demand được xác định là giá của instance type thế hệ hiện tại thuộc C, M hoặc R có giá thấp nhất mang các thuộc tính bạn chỉ định.
- **Một tỉ lệ phần trăm cao hơn một *giá Spot* được xác định**: Giá Spot được xác định là giá của instance type thế hệ hiện tại thuộc C, M hoặc R có giá thấp nhất mang các thuộc tính bạn chỉ định. Chúng tôi không khuyên dùng tùy chọn này vì giá Spot có thể dao động, nên ngưỡng price protection của bạn cũng có thể dao động theo.

### 2.3 Tùy chỉnh price protection

**📘 Theo docs AWS**

Bạn có thể tùy chỉnh ngưỡng price protection trong Amazon EC2 Auto Scaling console hoặc bằng AWS CLI hay SDK.

- Trên console, dùng các thiết lập **On-Demand price protection** và **Spot price protection** trong **Additional instance attributes**.
- Trong cấu trúc [InstanceRequirements](https://docs.aws.amazon.com/autoscaling/ec2/APIReference/API_InstanceRequirements.html), để chỉ định ngưỡng price protection cho On-Demand Instance, dùng property `OnDemandMaxPricePercentageOverLowestPrice`. Để chỉ định ngưỡng price protection cho Spot Instance, dùng property `MaxSpotPriceAsPercentageOfOptimalOnDemandPrice` hoặc `SpotMaxPricePercentageOverLowestPrice`.

Nếu bạn đặt **Desired capacity type** (`DesiredCapacityType`) là **vCPUs** hoặc **Memory GiB**, price protection được áp dụng dựa trên giá mỗi vCPU hoặc mỗi đơn vị memory thay vì giá mỗi instance.

Bạn cũng có thể tắt price protection. Để biểu thị không có ngưỡng price protection, chỉ định một giá trị phần trăm cao, như `999999`.

> **Lưu ý**
> Nếu không có instance type thế hệ hiện tại thuộc C, M hoặc R nào khớp với thuộc tính bạn chỉ định, price protection vẫn được áp dụng. Khi không tìm thấy, giá được xác định lấy từ các instance type thế hệ hiện tại có giá thấp nhất, hoặc nếu không có thì từ các instance type thế hệ trước có giá thấp nhất, khớp với thuộc tính của bạn.

**💡 Giải thích thêm**

| | Mốc giá tham chiếu | Mặc định | Property API |
|---|---|---|---|
| On-Demand | Giá On-Demand của type C/M/R thế hệ hiện tại rẻ nhất khớp thuộc tính | Cao hơn 20% | `OnDemandMaxPricePercentageOverLowestPrice` |
| Spot (khuyến nghị) | % của giá On-Demand được xác định | Auto Scaling tự áp dụng mức tối ưu | `MaxSpotPriceAsPercentageOfOptimalOnDemandPrice` |
| Spot (không khuyến nghị) | % cao hơn giá Spot được xác định (dao động) | — | `SpotMaxPricePercentageOverLowestPrice` |

Tắt price protection: đặt giá trị rất cao, ví dụ `999999`.

---

## 3. Performance protection

**📘 Theo docs AWS**

*Performance protection* là tính năng đảm bảo Auto Scaling group dùng các instance type có hiệu năng tương đương hoặc vượt một mức hiệu năng cơ sở (baseline) đã chỉ định. Để dùng performance protection, bạn chỉ định một instance family làm tham chiếu baseline. Khả năng của instance family đã chỉ định thiết lập mức hiệu năng chấp nhận được thấp nhất. Khi Auto Scaling chọn instance type, nó xem xét các thuộc tính bạn chỉ định và performance baseline. Các instance type dưới mức performance baseline tự động bị loại khỏi lựa chọn, kể cả khi chúng khớp với các thuộc tính khác bạn chỉ định. Điều này đảm bảo mọi instance type được chọn đều có hiệu năng tương đương hoặc tốt hơn baseline do instance family đã chỉ định thiết lập. Auto Scaling dùng baseline này để định hướng việc chọn instance type, nhưng **không có đảm bảo** rằng instance type được chọn sẽ luôn vượt baseline với mọi ứng dụng.

Hiện tại, tính năng này **chỉ hỗ trợ hiệu năng CPU** làm yếu tố hiệu năng cơ sở. Hiệu năng CPU của instance family đã chỉ định đóng vai trò performance baseline, đảm bảo các instance type được chọn tương đương hoặc vượt baseline này. Các instance family có cùng bộ xử lý CPU cho ra cùng kết quả lọc, kể cả khi hiệu năng mạng hay đĩa của chúng khác nhau. Ví dụ, chỉ định `c6in` hay `c6i` làm tham chiếu baseline đều cho kết quả lọc theo hiệu năng giống hệt nhau, vì cả hai instance family dùng cùng bộ xử lý CPU.

**Các instance family không được hỗ trợ**
Các instance family sau không được hỗ trợ cho performance protection:

- `c1`
- `g3` | `g3s`
- `hpc7g`
- `m1` | `m2`
- `mac1` | `mac2` | `mac2-m1ultra` | `mac2-m2` | `mac2-m2pro`
- `p3dn` | `p4d` | `p5`
- `t1`
- `u-12tb1` | `u-18tb1` | `u-24tb1` | `u-3tb1` | `u-6tb1` | `u-9tb1` | `u7i-12tb` | `u7in-16tb` | `u7in-24tb` | `u7in-32tb`

Nếu bạn bật performance protection bằng cách chỉ định một instance family được hỗ trợ, các instance type trả về sẽ loại trừ các instance family không được hỗ trợ ở trên.

**Ví dụ: Đặt CPU performance baseline**
Trong ví dụ sau, yêu cầu instance là launch bằng các instance type có CPU core hiệu năng ngang instance family `c6i`. Điều này sẽ lọc bỏ các instance type có bộ xử lý CPU kém hơn, kể cả khi chúng đáp ứng các yêu cầu instance khác bạn chỉ định như số vCPU. Ví dụ, nếu thuộc tính instance bạn chỉ định gồm 4 vCPU và 16 GB memory, một instance type có các thuộc tính này nhưng hiệu năng CPU thấp hơn `c6i` sẽ bị loại khỏi lựa chọn.

```JSON
"BaselinePerformanceFactors": {
        "Cpu": {
            "References": [
                {
                    "InstanceFamily": "c6i"
                }
            ]
        }
```

**Lưu ý khi dùng**
Cân nhắc những điều sau khi dùng performance protection:

- Bạn có thể chỉ định instance type hoặc thuộc tính instance, nhưng **không cả hai** cùng lúc.
- Bạn có thể chỉ định tối đa **bốn** cấu trúc `InstanceRequirements` trong một request configuration.

---

## 4. Điều kiện tiên quyết

**📘 Theo docs AWS**

- Tạo một launch template. Để biết thêm, xem [Create a launch template for an Auto Scaling group](../05%20-%20Launch%20templates/05-01-create-launch-template.md).
- Kiểm tra launch template **chưa** yêu cầu Spot Instance.

---

## 5. Tạo mixed instances group (console)

**📘 Theo docs AWS**

Dùng quy trình sau để tạo mixed instances group bằng attribute-based instance type selection. Để giúp bạn đi qua các bước hiệu quả, một số phần tùy chọn được bỏ qua.

Với đa số workload đa dụng, chỉ cần chỉ định số vCPU và memory bạn cần là đủ. Với các use case nâng cao, bạn có thể chỉ định các thuộc tính như loại storage, network interface, nhà sản xuất CPU và loại accelerator.

Để xem lại best practice cho mixed instances group, xem [Setup overview for creating a mixed instances group](07-01-03-01-mixed-instances-groups-set-up-overview.md).

**Để tạo mixed instances group**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/), và chọn **Auto Scaling Groups** từ navigation pane.
2. Trên thanh điều hướng phía trên màn hình, chọn cùng AWS Region mà bạn đã dùng khi tạo launch template.
3. Chọn **Create an Auto Scaling group**.
4. Trên trang **Choose launch template or configuration**, ở **Auto Scaling group name**, nhập tên cho Auto Scaling group.
5. Để chọn launch template, làm như sau:
   1. Ở **Launch template**, chọn một launch template có sẵn.
   2. Ở **Launch template version**, chọn Auto Scaling group dùng version default, latest, hay một version cụ thể của launch template khi scale out.
   3. Kiểm tra launch template hỗ trợ mọi tùy chọn bạn định dùng, rồi chọn **Next**.
6. Trên trang **Choose instance launch options**, làm như sau:
   1. Ở **Instance type requirements**, chọn **Override launch template**.

      > **Lưu ý**
      > Nếu bạn chọn một launch template đã chứa sẵn tập thuộc tính instance, như vCPU và memory, thì các thuộc tính instance đó được hiển thị. Các thuộc tính này được thêm vào property của Auto Scaling group, nơi bạn có thể cập nhật chúng từ Amazon EC2 Auto Scaling console bất kỳ lúc nào.

   2. Dưới **Specify instance attributes**, bắt đầu bằng việc nhập yêu cầu vCPU và memory.
      - Ở **vCPUs**, nhập số vCPU tối thiểu và tối đa mong muốn. Để không giới hạn, chọn **No minimum**, **No maximum**, hoặc cả hai.
      - Ở **Memory (GiB)**, nhập lượng memory tối thiểu và tối đa mong muốn. Để không giới hạn, chọn **No minimum**, **No maximum**, hoặc cả hai.
   3. (Tùy chọn) Ở **Additional instance attributes**, bạn có thể chỉ định thêm một hoặc nhiều thuộc tính để mô tả yêu cầu compute chi tiết hơn. Mỗi thuộc tính thêm vào bổ sung ràng buộc cho request của bạn.
   4. Mở rộng **Preview matching instance types** để xem các instance type có thuộc tính bạn đã chỉ định.
   5. Dưới **Instance purchase options**, ở **Instances distribution**, chỉ định tỉ lệ phần trăm của group được launch dưới dạng On-Demand Instance và Spot Instance. Nếu ứng dụng của bạn stateless, chịu lỗi và chịu được việc một instance bị gián đoạn, bạn có thể chỉ định tỉ lệ Spot Instance cao hơn.
   6. (Tùy chọn) Khi chỉ định tỉ lệ cho Spot Instance, chọn **Include On-Demand base capacity** rồi chỉ định lượng tối thiểu trong capacity ban đầu của Auto Scaling group phải được đáp ứng bằng On-Demand Instance. Mọi thứ vượt base capacity dùng thiết lập **Instances distribution** để quyết định launch bao nhiêu On-Demand Instance và Spot Instance.
   7. Dưới **Allocation strategies**, **Lowest price** được tự động chọn cho **On-Demand allocation strategy** và **không thể thay đổi**.
   8. Ở **Spot allocation strategy**, chọn một allocation strategy. **Price capacity optimized** được chọn mặc định.
   9. Ở **Capacity Rebalancing**, chọn bật hay tắt Capacity Rebalancing. Dùng Capacity Rebalancing để tự động phản ứng khi Spot Instance sắp bị terminate do Spot interruption. Để biết thêm, xem [Capacity Rebalancing in Auto Scaling to replace at-risk Spot Instances](../11%20-%20Work%20with%20other%20services/11-01-00-ec2-auto-scaling-capacity-rebalancing.md).
   10. Dưới **Network**, ở **VPC**, chọn một VPC. Auto Scaling group phải được tạo trong cùng VPC với security group bạn đã chỉ định trong launch template.
   11. Ở **Availability Zones and subnets**, chọn một hoặc nhiều subnet trong VPC đã chỉ định. Dùng subnet ở nhiều Availability Zone để có tính sẵn sàng cao. Để biết thêm, xem [Considerations when choosing VPC subnets](../11%20-%20Work%20with%20other%20services/11-09-asg-in-vpc.md#3-lưu-ý-khi-chọn-vpc-subnet).
   12. Chọn **Next**, **Next**.
7. Ở bước **Configure group size and scaling policies**, làm như sau:
   1. Để đo desired capacity bằng đơn vị khác instance, chọn tùy chọn phù hợp ở **Group size**, **Desired capacity type**. Hỗ trợ **Units**, **vCPUs** và **Memory GiB**. Mặc định, Amazon EC2 Auto Scaling chỉ định **Units**, tương ứng với số instance.
   2. Ở **Desired capacity**, nhập kích thước ban đầu của Auto Scaling group.
   3. Trong phần **Scaling**, dưới **Scaling limits**, nếu giá trị **Desired capacity** mới lớn hơn **Min desired capacity** và **Max desired capacity**, thì **Max desired capacity** tự động được tăng lên bằng giá trị desired capacity mới. Bạn có thể đổi các giới hạn này khi cần. Để biết thêm, xem [Set scaling limits for your Auto Scaling group](../08%20-%20Scale%20your%20group/08-02-asg-capacity-limits.md).
8. Chọn **Skip to review**.
9. Trên trang **Review**, chọn **Create Auto Scaling group**.

---

## 6. Tạo mixed instances group (AWS CLI)

**📘 Theo docs AWS**

**Để tạo mixed instances group bằng command line**
Dùng một trong các lệnh sau:

- [create-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/create-auto-scaling-group.html) (AWS CLI)
- [New-ASAutoScalingGroup](https://docs.aws.amazon.com/powershell/latest/reference/items/New-ASAutoScalingGroup.html) (AWS Tools for Windows PowerShell)

---

## 7. Cấu hình ví dụ

**📘 Theo docs AWS**

Để tạo Auto Scaling group với attribute-based instance type selection bằng AWS CLI, dùng lệnh [create-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/create-auto-scaling-group.html) sau.

Các thuộc tính instance sau được chỉ định:

- `VCpuCount`: Instance type phải có tối thiểu bốn vCPU và tối đa tám vCPU.
- `MemoryMiB`: Instance type phải có tối thiểu 16.384 MiB memory.
- `CpuManufacturers`: Instance type phải có CPU do Intel sản xuất.

### 7.1 JSON

```
aws autoscaling create-auto-scaling-group --cli-input-json file://~/config.json
```

Sau đây là file `config.json` ví dụ.

```json
{
    "AutoScalingGroupName": "my-asg",
    "DesiredCapacityType": "units",
    "MixedInstancesPolicy": {
        "LaunchTemplate": {
            "LaunchTemplateSpecification": {
                "LaunchTemplateName": "my-launch-template",
                "Version": "$Default"
            },
            "Overrides": [{
                "InstanceRequirements": {
                    "VCpuCount": {"Min": 4, "Max": 8},
                    "MemoryMiB": {"Min": 16384},
                    "CpuManufacturers": ["intel"]
                }
            }]
        },
        "InstancesDistribution": {
            "OnDemandPercentageAboveBaseCapacity": 50,
            "SpotAllocationStrategy": "price-capacity-optimized"
        }
    },
    "MinSize": 0,
    "MaxSize": 100,
    "DesiredCapacity": 4,
    "DesiredCapacityType": "units",
    "VPCZoneIdentifier": "subnet-5ea0c127,subnet-6194ea3b,subnet-c934b782"
}
```

Để đặt giá trị desired capacity bằng số vCPU hoặc lượng memory, chỉ định `"DesiredCapacityType": "vcpu"` hoặc `"DesiredCapacityType": "memory-mib"` trong file. Desired capacity type mặc định là `units`, tức đặt giá trị desired capacity bằng số instance.

### 7.2 YAML

Hoặc, bạn có thể dùng lệnh [create-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/create-auto-scaling-group.html) sau để tạo Auto Scaling group. Lệnh này tham chiếu tới một file YAML làm tham số duy nhất cho Auto Scaling group.

```
aws autoscaling create-auto-scaling-group --cli-input-yaml file://~/config.yaml
```

Sau đây là file `config.yaml` ví dụ.

```YAML
---
AutoScalingGroupName: my-asg
DesiredCapacityType: units
MixedInstancesPolicy:
  LaunchTemplate:
    LaunchTemplateSpecification:
      LaunchTemplateName: my-launch-template
      Version: $Default
    Overrides:
    - InstanceRequirements:
         VCpuCount:
           Min: 2
           Max: 4
         MemoryMiB:
           Min: 2048
         CpuManufacturers:
         - intel
  InstancesDistribution:
    OnDemandPercentageAboveBaseCapacity: 50
    SpotAllocationStrategy: price-capacity-optimized
MinSize: 0
MaxSize: 100
DesiredCapacity: 4
DesiredCapacityType: units
VPCZoneIdentifier: subnet-5ea0c127,subnet-6194ea3b,subnet-c934b782
```

Để đặt giá trị desired capacity bằng số vCPU hoặc lượng memory, chỉ định `DesiredCapacityType: vcpu` hoặc `DesiredCapacityType: memory-mib` trong file. Desired capacity type mặc định là `units`, tức đặt giá trị desired capacity bằng số instance.

Để xem ví dụ cách dùng nhiều launch template với attribute-based instance type selection, xem [Use multiple launch templates](07-01-03-06-use-multiple-launch-templates.md).

**💡 Giải thích thêm**

- Bản gốc AWS ghi `DesiredCapacityType` **hai lần** trong cả file JSON lẫn YAML; bản dịch giữ nguyên.
- Ví dụ YAML dùng giá trị khác với mô tả phía trên (`VCpuCount` 2–4, `MemoryMiB` tối thiểu 2048), trong khi mô tả và ví dụ JSON là 4–8 vCPU, 16.384 MiB. Bản dịch giữ nguyên như bản gốc.

---

## 8. Xem trước instance type

**📘 Theo docs AWS**

Bạn có thể xem trước các instance type khớp với yêu cầu compute mà không cần launch chúng, và điều chỉnh yêu cầu nếu cần. Khi tạo Auto Scaling group trong Amazon EC2 Auto Scaling console, bản xem trước các instance type hiện ra ở phần **Preview matching instance types** trên trang **Choose instance launch options**.

Hoặc, bạn có thể xem trước instance type bằng cách gọi API Amazon EC2 [GetInstanceTypesFromInstanceRequirements](https://docs.aws.amazon.com/AWSEC2/latest/APIReference/API_GetInstanceTypesFromInstanceRequirements.html) qua AWS CLI hoặc SDK. Truyền các tham số `InstanceRequirements` trong request theo đúng định dạng bạn dùng để tạo hoặc cập nhật Auto Scaling group. Để biết thêm, xem [Preview instance types with specified attributes](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/ec2-fleet-attribute-based-instance-type-selection.html#ec2fleet-get-instance-types-from-instance-requirements) trong *Amazon EC2 User Guide*.

---

## 9. Tài nguyên liên quan

**📘 Theo docs AWS**

Để tìm hiểu thêm về attribute-based instance type selection, xem [Attribute-Based Instance Type Selection for EC2 Auto Scaling and EC2 Fleet](https://aws.amazon.com/blogs/aws/new-attribute-based-instance-type-selection-for-ec2-auto-scaling-and-ec2-fleet/) trên AWS Blog.

Bạn có thể khai báo attribute-based instance type selection khi tạo Auto Scaling group bằng CloudFormation. Để biết thêm, xem snippet ví dụ trong phần [Auto scaling template snippets](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/quickref-autoscaling.html#scenario-mixed-instances-group-template-examples) của *CloudFormation User Guide*.

# Create a mixed instances group by manually choosing instance types

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Create a mixed instances group by manually choosing instance types**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/create-mixed-instances-group-manual-instance-type-selection.html>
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
1. [Điều kiện tiên quyết](#1-điều-kiện-tiên-quyết)
2. [Tạo mixed instances group (console)](#2-tạo-mixed-instances-group-console)
3. [Tạo mixed instances group (AWS CLI)](#3-tạo-mixed-instances-group-aws-cli)
4. [Cấu hình ví dụ](#4-cấu-hình-ví-dụ)
   - [Ví dụ 1: `capacity-optimized`](#ví-dụ-1-launch-spot-instance-dùng-allocation-strategy-capacity-optimized)
   - [Ví dụ 2: `capacity-optimized-prioritized`](#ví-dụ-2-launch-spot-instance-dùng-allocation-strategy-capacity-optimized-prioritized)
   - [Ví dụ 3: `lowest-price` trải trên hai pool](#ví-dụ-3-launch-spot-instance-dùng-allocation-strategy-lowest-price-trải-trên-hai-pool)
   - [Ví dụ 4: `price-capacity-optimized`](#ví-dụ-4-launch-spot-instance-dùng-allocation-strategy-price-capacity-optimized)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Chủ đề này hướng dẫn cách launch nhiều instance type trong một Auto Scaling group bằng cách tự chọn instance type.

Nếu bạn muốn dùng thuộc tính instance làm tiêu chí chọn instance type, xem [Create mixed instances group using attribute-based instance type selection](07-01-03-03-create-mixed-instances-group-attribute-based-instance-type-selection.md).

---

## 1. Điều kiện tiên quyết

**📘 Theo docs AWS**

- Tạo một launch template. Để biết thêm, xem [Create a launch template for an Auto Scaling group](../05%20-%20Launch%20templates/05-01-create-launch-template.md).
- Kiểm tra launch template **chưa** yêu cầu Spot Instance.

---

## 2. Tạo mixed instances group (console)

**📘 Theo docs AWS**

Dùng quy trình sau để tạo mixed instances group bằng cách tự chọn các instance type mà group có thể launch. Để giúp bạn đi qua các bước hiệu quả, một số phần tùy chọn được bỏ qua.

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
   1. Ở **Instance type requirements**, chọn **Override launch template**, rồi chọn **Manually add instance types**.
   2. Chọn instance type. Bạn có thể dùng các đề xuất của chúng tôi làm điểm bắt đầu. **Family and generation flexible** được chọn mặc định.
      - Để đổi thứ tự instance type, dùng các mũi tên. Nếu bạn chọn allocation strategy hỗ trợ ưu tiên, thứ tự instance type quyết định độ ưu tiên launch của chúng.
      - Để gỡ một instance type, chọn **X**.
      - (Tùy chọn) Ở các ô trong cột **Weight**, gán cho mỗi instance type một weight tương đối. Để làm vậy, nhập số đơn vị mà một instance thuộc loại đó được tính vào desired capacity của group. Việc này có thể hữu ích nếu các instance type có khả năng vCPU, memory, storage hay băng thông mạng khác nhau. Để biết thêm, xem [Configure an Auto Scaling group to use instance weights](07-01-03-05-00-instance-weighting.md).

        Lưu ý nếu bạn chọn dùng các đề xuất **Size flexible**, thì mọi instance type thuộc phần này tự động có giá trị weight. Nếu không muốn chỉ định weight nào, xóa các ô trong cột **Weight** của mọi instance type.

   3. Dưới **Instance purchase options**, ở **Instances distribution**, chỉ định tỉ lệ phần trăm của group được launch dưới dạng On-Demand Instance và Spot Instance tương ứng. Nếu ứng dụng của bạn stateless, chịu lỗi và chịu được việc một instance bị gián đoạn, bạn có thể chỉ định tỉ lệ Spot Instance cao hơn.
   4. (Tùy chọn) Khi chỉ định tỉ lệ cho Spot Instance, chọn **Include On-Demand base capacity** rồi chỉ định lượng tối thiểu trong capacity ban đầu của Auto Scaling group phải được đáp ứng bằng On-Demand Instance. Mọi thứ vượt base capacity dùng thiết lập **Instances distribution** để quyết định launch bao nhiêu On-Demand Instance và Spot Instance.
   5. Dưới **Allocation strategies**, ở **On-Demand allocation strategy**, chọn một allocation strategy. Khi bạn tự chọn instance type, **Prioritized** được chọn mặc định.
   6. Ở **Spot allocation strategy**, chọn một allocation strategy. **Price capacity optimized** được chọn mặc định.

      Nếu chọn **Capacity optimized**, bạn có thể tùy chọn tick ô **Prioritize instance types** để Amazon EC2 Auto Scaling chọn instance type nào launch trước dựa trên thứ tự liệt kê instance type của bạn.

   7. Ở **Capacity Rebalancing**, chọn bật hay tắt Capacity Rebalancing. Dùng Capacity Rebalancing để tự động phản ứng khi Spot Instance sắp bị terminate do Spot interruption. Để biết thêm, xem [Capacity Rebalancing in Auto Scaling to replace at-risk Spot Instances](../11%20-%20Work%20with%20other%20services/11-01-00-ec2-auto-scaling-capacity-rebalancing.md).
   8. Dưới **Network**, ở **VPC**, chọn một VPC. Auto Scaling group phải được tạo trong cùng VPC với security group bạn đã chỉ định trong launch template.
   9. Ở **Availability Zones and subnets**, chọn một hoặc nhiều subnet trong VPC đã chỉ định. Dùng subnet ở nhiều Availability Zone để có tính sẵn sàng cao. Để biết thêm, xem [Considerations when choosing VPC subnets](../11%20-%20Work%20with%20other%20services/11-09-asg-in-vpc.md#3-lưu-ý-khi-chọn-vpc-subnet).
   10. Chọn **Next**, **Next**.
7. Ở bước **Configure group size and scaling policies**, làm như sau:
   1. Dưới **Group size**, ở **Desired capacity**, nhập số instance ban đầu cần launch.

      Mặc định, desired capacity được biểu thị bằng số instance. Nếu bạn đã gán weight cho các instance type, bạn phải chuyển giá trị này sang cùng đơn vị đo bạn đã dùng để gán weight, ví dụ số vCPU.

   2. Trong phần **Scaling**, dưới **Scaling limits**, nếu giá trị **Desired capacity** mới lớn hơn **Min desired capacity** và **Max desired capacity**, thì **Max desired capacity** tự động được tăng lên bằng giá trị desired capacity mới. Bạn có thể đổi các giới hạn này khi cần. Để biết thêm, xem [Set scaling limits for your Auto Scaling group](../08%20-%20Scale%20your%20group/08-02-asg-capacity-limits.md).
8. Chọn **Skip to review**.
9. Trên trang **Review**, chọn **Create Auto Scaling group**.

**💡 Giải thích thêm**

So với trang attribute-based ([07-01-03-03](07-01-03-03-create-mixed-instances-group-attribute-based-instance-type-selection.md)), khác biệt trên console theo hai trang:

| | Manual | Attribute-based |
|---|---|---|
| Instance type | Tự thêm, sắp thứ tự, có thể gán **Weight** | Khai báo vCPU/memory/thuộc tính khác |
| On-Demand allocation strategy | Chọn được, mặc định **Prioritized** | Cố định **Lowest price** |
| Spot allocation strategy | Mặc định **Price capacity optimized**; **Capacity optimized** có thêm ô **Prioritize instance types** | Mặc định **Price capacity optimized** |

---

## 3. Tạo mixed instances group (AWS CLI)

**📘 Theo docs AWS**

**Để tạo mixed instances group bằng command line**
Dùng một trong các lệnh sau:

- [create-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/create-auto-scaling-group.html) (AWS CLI)
- [New-ASAutoScalingGroup](https://docs.aws.amazon.com/powershell/latest/reference/items/New-ASAutoScalingGroup.html) (AWS Tools for Windows PowerShell)

---

## 4. Cấu hình ví dụ

**📘 Theo docs AWS**

Các cấu hình ví dụ sau cho thấy cách tạo mixed instances group dùng các Spot allocation strategy khác nhau.

> **Lưu ý**
> Các ví dụ này cho thấy cách dùng file cấu hình định dạng JSON hoặc YAML. Nếu bạn dùng AWS CLI version 1, bạn phải chỉ định file cấu hình định dạng JSON. Nếu dùng AWS CLI version 2, bạn có thể chỉ định file cấu hình định dạng YAML hoặc JSON.

### Ví dụ 1: Launch Spot Instance dùng allocation strategy `capacity-optimized`

**📘 Theo docs AWS**

Lệnh [create-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/create-auto-scaling-group.html) sau tạo một Auto Scaling group chỉ định:

- Tỉ lệ phần trăm của group launch dưới dạng On-Demand Instance (`0`) và số On-Demand Instance cơ sở để bắt đầu (`1`).
- Các instance type cần launch theo thứ tự ưu tiên (`c5.large`, `c5a.large`, `m5.large`, `m5a.large`, `c4.large`, `m4.large`, `c3.large`, `m3.large`).
- Các subnet để launch instance vào (`subnet-5ea0c127`, `subnet-6194ea3b`, `subnet-c934b782`). Mỗi subnet tương ứng một Availability Zone khác nhau.
- Launch template (`my-launch-template`) và version của launch template (`$Default`).

Khi Amazon EC2 Auto Scaling cố đáp ứng capacity On-Demand, nó launch instance type `c5.large` trước. Spot Instance đến từ Spot pool tối ưu ở mỗi Availability Zone dựa trên capacity Spot Instance.

#### JSON

```
aws autoscaling create-auto-scaling-group --cli-input-json file://~/config.json
```

File `config.json` có nội dung sau.

```json
{
    "AutoScalingGroupName": "my-asg",
    "MixedInstancesPolicy": {
        "LaunchTemplate": {
            "LaunchTemplateSpecification": {
                "LaunchTemplateName": "my-launch-template",
                "Version": "$Default"
            },
            "Overrides": [
                {
                    "InstanceType": "c5.large"
                },
                {
                    "InstanceType": "c5a.large"
                },
                {
                    "InstanceType": "m5.large"
                },
                {
                    "InstanceType": "m5a.large"
                },
                {
                    "InstanceType": "c4.large"
                },
                {
                    "InstanceType": "m4.large"
                },
                {
                    "InstanceType": "c3.large"
                },
                {
                    "InstanceType": "m3.large"
                }
            ]
        },
        "InstancesDistribution": {
            "OnDemandBaseCapacity": 1,
            "OnDemandPercentageAboveBaseCapacity": 0,
            "SpotAllocationStrategy": "capacity-optimized"
        }
    },
    "MinSize": 1,
    "MaxSize": 5,
    "DesiredCapacity": 3,
    "VPCZoneIdentifier": "subnet-5ea0c127,subnet-6194ea3b,subnet-c934b782"
}
```

#### YAML

Hoặc, bạn có thể dùng lệnh [create-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/create-auto-scaling-group.html) sau để tạo Auto Scaling group. Lệnh này tham chiếu tới một file YAML làm tham số duy nhất cho Auto Scaling group.

```
aws autoscaling create-auto-scaling-group --cli-input-yaml file://~/config.yaml
```

File `config.yaml` có nội dung sau.

```YAML
---
AutoScalingGroupName: my-asg
MixedInstancesPolicy:
  LaunchTemplate:
    LaunchTemplateSpecification:
      LaunchTemplateName: my-launch-template
      Version: $Default
    Overrides:
    - InstanceType: c5.large
    - InstanceType: c5a.large
    - InstanceType: m5.large
    - InstanceType: m5a.large
    - InstanceType: c4.large
    - InstanceType: m4.large
    - InstanceType: c3.large
    - InstanceType: m3.large
  InstancesDistribution:
    OnDemandBaseCapacity: 1
    OnDemandPercentageAboveBaseCapacity: 0
    SpotAllocationStrategy: capacity-optimized
MinSize: 1
MaxSize: 5
DesiredCapacity: 3
VPCZoneIdentifier: subnet-5ea0c127,subnet-6194ea3b,subnet-c934b782
```

### Ví dụ 2: Launch Spot Instance dùng allocation strategy `capacity-optimized-prioritized`

**📘 Theo docs AWS**

Lệnh [create-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/create-auto-scaling-group.html) sau tạo một Auto Scaling group chỉ định:

- Tỉ lệ phần trăm của group launch dưới dạng On-Demand Instance (`0`) và số On-Demand Instance cơ sở để bắt đầu (`1`).
- Các instance type cần launch theo thứ tự ưu tiên (`c5.large`, `c5a.large`, `m5.large`, `m5a.large`, `c4.large`, `m4.large`, `c3.large`, `m3.large`).
- Các subnet để launch instance vào (`subnet-5ea0c127`, `subnet-6194ea3b`, `subnet-c934b782`). Mỗi subnet tương ứng một Availability Zone khác nhau.
- Launch template (`my-launch-template`) và version của launch template (`$Latest`).

Khi Amazon EC2 Auto Scaling cố đáp ứng capacity On-Demand, nó launch instance type `c5.large` trước. Khi Amazon EC2 Auto Scaling cố đáp ứng capacity Spot, nó tôn trọng thứ tự ưu tiên instance type theo cách best-effort. Tuy nhiên, nó tối ưu capacity trước.

#### JSON

```
aws autoscaling create-auto-scaling-group --cli-input-json file://~/config.json
```

File `config.json` có nội dung sau.

```json
{
    "AutoScalingGroupName": "my-asg",
    "MixedInstancesPolicy": {
        "LaunchTemplate": {
            "LaunchTemplateSpecification": {
                "LaunchTemplateName": "my-launch-template",
                "Version": "$Latest"
            },
            "Overrides": [
                {
                    "InstanceType": "c5.large"
                },
                {
                    "InstanceType": "c5a.large"
                },
                {
                    "InstanceType": "m5.large"
                },
                {
                    "InstanceType": "m5a.large"
                },
                {
                    "InstanceType": "c4.large"
                },
                {
                    "InstanceType": "m4.large"
                },
                {
                    "InstanceType": "c3.large"
                },
                {
                    "InstanceType": "m3.large"
                }
            ]
        },
        "InstancesDistribution": {
            "OnDemandBaseCapacity": 1,
            "OnDemandPercentageAboveBaseCapacity": 0,
            "SpotAllocationStrategy": "capacity-optimized-prioritized"
        }
    },
    "MinSize": 1,
    "MaxSize": 5,
    "DesiredCapacity": 3,
    "VPCZoneIdentifier": "subnet-5ea0c127,subnet-6194ea3b,subnet-c934b782"
}
```

#### YAML

Hoặc, bạn có thể dùng lệnh [create-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/create-auto-scaling-group.html) sau để tạo Auto Scaling group. Lệnh này tham chiếu tới một file YAML làm tham số duy nhất cho Auto Scaling group.

```
aws autoscaling create-auto-scaling-group --cli-input-yaml file://~/config.yaml
```

File `config.yaml` có nội dung sau.

```YAML
---
AutoScalingGroupName: my-asg
MixedInstancesPolicy:
  LaunchTemplate:
    LaunchTemplateSpecification:
      LaunchTemplateName: my-launch-template
      Version: $Default
    Overrides:
    - InstanceType: c5.large
    - InstanceType: c5a.large
    - InstanceType: m5.large
    - InstanceType: m5a.large
    - InstanceType: c4.large
    - InstanceType: m4.large
    - InstanceType: c3.large
    - InstanceType: m3.large
  InstancesDistribution:
    OnDemandBaseCapacity: 1
    OnDemandPercentageAboveBaseCapacity: 0
    SpotAllocationStrategy: capacity-optimized-prioritized
MinSize: 1
MaxSize: 5
DesiredCapacity: 3
VPCZoneIdentifier: subnet-5ea0c127,subnet-6194ea3b,subnet-c934b782
```

### Ví dụ 3: Launch Spot Instance dùng allocation strategy `lowest-price` trải trên hai pool

**📘 Theo docs AWS**

Lệnh [create-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/create-auto-scaling-group.html) sau tạo một Auto Scaling group chỉ định:

- Tỉ lệ phần trăm của group launch dưới dạng On-Demand Instance (`50`). (Không chỉ định số On-Demand Instance cơ sở để bắt đầu.)
- Các instance type cần launch theo thứ tự ưu tiên (`c5.large`, `c5a.large`, `m5.large`, `m5a.large`, `c4.large`, `m4.large`, `c3.large`, `m3.large`).
- Các subnet để launch instance vào (`subnet-5ea0c127`, `subnet-6194ea3b`, `subnet-c934b782`). Mỗi subnet tương ứng một Availability Zone khác nhau.
- Launch template (`my-launch-template`) và version của launch template (`$Latest`).

Khi Amazon EC2 Auto Scaling cố đáp ứng capacity On-Demand, nó launch instance type `c5.large` trước. Với capacity Spot, Amazon EC2 Auto Scaling cố launch Spot Instance đều trên hai pool giá thấp nhất ở mỗi Availability Zone.

#### JSON

```
aws autoscaling create-auto-scaling-group --cli-input-json file://~/config.json
```

File `config.json` có nội dung sau.

```json
{
    "AutoScalingGroupName": "my-asg",
    "MixedInstancesPolicy": {
        "LaunchTemplate": {
            "LaunchTemplateSpecification": {
                "LaunchTemplateName": "my-launch-template",
                "Version": "$Latest"
            },
            "Overrides": [
                {
                    "InstanceType": "c5.large"
                },
                {
                    "InstanceType": "c5a.large"
                },
                {
                    "InstanceType": "m5.large"
                },
                {
                    "InstanceType": "m5a.large"
                },
                {
                    "InstanceType": "c4.large"
                },
                {
                    "InstanceType": "m4.large"
                },
                {
                    "InstanceType": "c3.large"
                },
                {
                    "InstanceType": "m3.large"
                }
            ]
        },
        "InstancesDistribution": {
            "OnDemandPercentageAboveBaseCapacity": 50,
            "SpotAllocationStrategy": "lowest-price",
            "SpotInstancePools": 2
        }
    },
    "MinSize": 1,
    "MaxSize": 5,
    "DesiredCapacity": 3,
    "VPCZoneIdentifier": "subnet-5ea0c127,subnet-6194ea3b,subnet-c934b782"
}
```

#### YAML

Hoặc, bạn có thể dùng lệnh [create-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/create-auto-scaling-group.html) sau để tạo Auto Scaling group. Lệnh này tham chiếu tới một file YAML làm tham số duy nhất cho Auto Scaling group.

```
aws autoscaling create-auto-scaling-group --cli-input-yaml file://~/config.yaml
```

File `config.yaml` có nội dung sau.

```YAML
---
AutoScalingGroupName: my-asg
MixedInstancesPolicy:
  LaunchTemplate:
    LaunchTemplateSpecification:
      LaunchTemplateName: my-launch-template
      Version: $Default
    Overrides:
    - InstanceType: c5.large
    - InstanceType: c5a.large
    - InstanceType: m5.large
    - InstanceType: m5a.large
    - InstanceType: c4.large
    - InstanceType: m4.large
    - InstanceType: c3.large
    - InstanceType: m3.large
  InstancesDistribution:
    OnDemandPercentageAboveBaseCapacity: 50
    SpotAllocationStrategy: lowest-price
    SpotInstancePools: 2
MinSize: 1
MaxSize: 5
DesiredCapacity: 3
VPCZoneIdentifier: subnet-5ea0c127,subnet-6194ea3b,subnet-c934b782
```

### Ví dụ 4: Launch Spot Instance dùng allocation strategy `price-capacity-optimized`

**📘 Theo docs AWS**

Lệnh [create-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/create-auto-scaling-group.html) sau tạo một Auto Scaling group chỉ định:

- Tỉ lệ phần trăm của group launch dưới dạng On-Demand Instance (`30`). (Không chỉ định số On-Demand Instance cơ sở để bắt đầu.)
- Các instance type cần launch theo thứ tự ưu tiên (`c5.large`, `c5a.large`, `m5.large`, `m5a.large`, `c4.large`, `m4.large`, `c3.large`, `m3.large`).
- Các subnet để launch instance vào (`subnet-5ea0c127`, `subnet-6194ea3b`, `subnet-c934b782`). Mỗi subnet tương ứng một Availability Zone khác nhau.
- Launch template (`my-launch-template`) và version của launch template (`$Latest`).

Khi Amazon EC2 Auto Scaling cố đáp ứng capacity On-Demand, nó launch instance type `c5.large` trước. Với capacity Spot, Amazon EC2 Auto Scaling cố launch Spot Instance từ các Spot Instance pool có giá thấp nhất có thể, nhưng đồng thời có capacity tối ưu cho số instance đang launch.

#### JSON

```
aws autoscaling create-auto-scaling-group --cli-input-json file://~/config.json
```

File `config.json` có nội dung sau.

```json
{
    "AutoScalingGroupName": "my-asg",
    "MixedInstancesPolicy": {
        "LaunchTemplate": {
            "LaunchTemplateSpecification": {
                "LaunchTemplateName": "my-launch-template",
                "Version": "$Latest"
            },
            "Overrides": [
                {
                    "InstanceType": "c5.large"
                },
                {
                    "InstanceType": "c5a.large"
                },
                {
                    "InstanceType": "m5.large"
                },
                {
                    "InstanceType": "m5a.large"
                },
                {
                    "InstanceType": "c4.large"
                },
                {
                    "InstanceType": "m4.large"
                },
                {
                    "InstanceType": "c3.large"
                },
                {
                    "InstanceType": "m3.large"
                }
            ]
        },
        "InstancesDistribution": {
            "OnDemandPercentageAboveBaseCapacity": 30,
            "SpotAllocationStrategy": "price-capacity-optimized"
        }
    },
    "MinSize": 1,
    "MaxSize": 5,
    "DesiredCapacity": 3,
    "VPCZoneIdentifier": "subnet-5ea0c127,subnet-6194ea3b,subnet-c934b782"
}
```

#### YAML

Hoặc, bạn có thể dùng lệnh [create-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/create-auto-scaling-group.html) sau để tạo Auto Scaling group. Lệnh này tham chiếu tới một file YAML làm tham số duy nhất cho Auto Scaling group.

```
aws autoscaling create-auto-scaling-group --cli-input-yaml file://~/config.yaml
```

File `config.yaml` có nội dung sau.

```YAML
---
AutoScalingGroupName: my-asg
MixedInstancesPolicy:
  LaunchTemplate:
    LaunchTemplateSpecification:
      LaunchTemplateName: my-launch-template
      Version: $Default
    Overrides:
    - InstanceType: c5.large
    - InstanceType: c5a.large
    - InstanceType: m5.large
    - InstanceType: m5a.large
    - InstanceType: c4.large
    - InstanceType: m4.large
    - InstanceType: c3.large
    - InstanceType: m3.large
  InstancesDistribution:
    OnDemandPercentageAboveBaseCapacity: 30
    SpotAllocationStrategy: price-capacity-optimized
MinSize: 1
MaxSize: 5
DesiredCapacity: 3
VPCZoneIdentifier: subnet-5ea0c127,subnet-6194ea3b,subnet-c934b782
```

**💡 Giải thích thêm**

Bốn ví dụ chỉ khác nhau ở `InstancesDistribution` (danh sách 8 instance type, subnet và min/max/desired giống hệt):

| Ví dụ | `OnDemandBaseCapacity` | `OnDemandPercentageAboveBaseCapacity` | `SpotAllocationStrategy` | Thêm |
|---|---|---|---|---|
| 1 | 1 | 0 | `capacity-optimized` | — |
| 2 | 1 | 0 | `capacity-optimized-prioritized` | — |
| 3 | — | 50 | `lowest-price` | `SpotInstancePools: 2` |
| 4 | — | 30 | `price-capacity-optimized` | — |

Ở ví dụ 2–4, bản gốc AWS dùng `$Latest` trong file JSON nhưng `$Default` trong file YAML tương ứng. Bản dịch giữ nguyên như bản gốc.

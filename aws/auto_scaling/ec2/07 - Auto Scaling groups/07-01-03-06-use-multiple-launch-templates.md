# Use multiple launch templates

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Use multiple launch templates**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/ec2-auto-scaling-mixed-instances-groups-launch-template-overrides.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Lệnh CLI và code block giữ nguyên (các giá trị như `my-asg`, `my-launch-template-for-arm`, subnet ID là placeholder để bạn thay).
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [07-01-03-00-ec2-auto-scaling-mixed-instances-groups.md](07-01-03-00-ec2-auto-scaling-mixed-instances-groups.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Cấu hình Auto Scaling group dùng nhiều launch template](#1-cấu-hình-auto-scaling-group-dùng-nhiều-launch-template)
2. [Tài nguyên liên quan](#2-tài-nguyên-liên-quan)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Ngoài việc dùng nhiều instance type, bạn cũng có thể dùng nhiều launch template.

Ví dụ, giả sử bạn cấu hình một Auto Scaling group cho các ứng dụng nặng về tính toán và muốn gồm một hỗn hợp các instance type C5, C5a và C6g. Tuy nhiên, instance C6g dùng bộ xử lý AWS Graviton dựa trên kiến trúc Arm 64-bit, trong khi instance C5 và C5a chạy trên bộ xử lý Intel x86 64-bit. AMI cho instance C5 và C5a đều chạy được trên cả hai loại đó, nhưng không chạy được trên instance C6g. Để giải quyết vấn đề này, dùng một launch template khác cho instance C6g. Bạn vẫn có thể dùng cùng một launch template cho instance C5 và C5a.

Phần này gồm các quy trình dùng AWS CLI để thực hiện các tác vụ liên quan tới việc dùng nhiều launch template. Hiện tại, tính năng này **chỉ có khi dùng AWS CLI hoặc SDK**, và không có trên console.

**💡 Giải thích thêm**

```
launch template chính (AMI x86)  → c5.large, c5a.large
override cho c6g.large           → launch template riêng (AMI Arm)
```

---

## 1. Cấu hình Auto Scaling group dùng nhiều launch template

**📘 Theo docs AWS**

Bạn có thể cấu hình Auto Scaling group dùng nhiều launch template, như trong các ví dụ sau.

**Để cấu hình Auto Scaling group mới dùng nhiều launch template (AWS CLI)**
Dùng lệnh [create-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/create-auto-scaling-group.html). Ví dụ, lệnh sau tạo một Auto Scaling group mới. Nó chỉ định các instance type `c5.large`, `c5a.large` và `c6g.large`, và định nghĩa một launch template mới cho instance type `c6g.large` để đảm bảo dùng AMI phù hợp khi launch instance Arm. Amazon EC2 Auto Scaling dùng thứ tự instance type để xác định instance type nào dùng trước khi đáp ứng capacity On-Demand.

```
aws autoscaling create-auto-scaling-group --cli-input-json file://~/config.json
```

File `config.json` có nội dung sau.

```json
{
  "AutoScalingGroupName":"my-asg",
  "MixedInstancesPolicy":{
    "LaunchTemplate":{
      "LaunchTemplateSpecification":{
        "LaunchTemplateName":"my-launch-template-for-x86",
        "Version":"$Latest"
      },
      "Overrides":[
        {
          "InstanceType":"c6g.large",
          "LaunchTemplateSpecification": {
            "LaunchTemplateName": "my-launch-template-for-arm",
            "Version": "$Latest"
          }
        },
        {
          "InstanceType":"c5.large"
        },
        {
          "InstanceType":"c5a.large"
        }
      ]
    },
    "InstancesDistribution":{
      "OnDemandBaseCapacity": 1,
      "OnDemandPercentageAboveBaseCapacity": 50,
      "SpotAllocationStrategy": "capacity-optimized"
    }
  },
  "MinSize":1,
  "MaxSize":5,
  "DesiredCapacity":3,
  "VPCZoneIdentifier":"subnet-5ea0c127,subnet-6194ea3b,subnet-c934b782",
  "Tags":[ ]
}
```

**Để cấu hình Auto Scaling group có sẵn dùng nhiều launch template (AWS CLI)**
Dùng lệnh [update-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/update-auto-scaling-group.html). Ví dụ, lệnh sau gán launch template tên `my-launch-template-for-arm` cho instance type `c6g.large` của Auto Scaling group tên `my-asg`.

```
aws autoscaling update-auto-scaling-group --cli-input-json file://~/config.json
```

File `config.json` có nội dung sau.

```json
{
  "AutoScalingGroupName":"my-asg",
  "MixedInstancesPolicy":{
    "LaunchTemplate":{
      "Overrides":[
        {
          "InstanceType":"c6g.large",
          "LaunchTemplateSpecification": {
            "LaunchTemplateName": "my-launch-template-for-arm",
            "Version": "$Latest"
          }
        },
        {
          "InstanceType":"c5.large"
        },
        {
          "InstanceType":"c5a.large"
        }
      ]
    }
  }
}
```

**Để cấu hình Auto Scaling group mới dùng nhiều launch template với attribute-based instance type selection (AWS CLI)**
Dùng lệnh [create-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/create-auto-scaling-group.html). Ví dụ, lệnh sau tạo một Auto Scaling group mới bằng cách chỉ định một launch template cho instance AWS Graviton với AMI ARM, và thêm một launch template cho instance dựa trên AMD hoặc Intel với AMI x86. Sau đó, nó dùng [attribute-based instance selection](07-01-03-03-create-mixed-instances-group-attribute-based-instance-type-selection.md) hai lần để chọn từ một dải rộng instance type cho mỗi kiến trúc CPU. Bạn có thể thêm cấu hình tương tự vào một Auto Scaling group có sẵn bằng lệnh [update-autoscaling-group](https://docs.aws.amazon.com/cli/latest/reference/autoscaling/update-auto-scaling-group.html).

```
aws autoscaling create-auto-scaling-group --cli-input-json file://~/config.json
```

File `config.json` có nội dung sau.

```json
{
  "AutoScalingGroupName":"my-asg",
  "MixedInstancesPolicy":{
    "LaunchTemplate":{
      "LaunchTemplateSpecification":{
        "LaunchTemplateName":"my-launch-template-for-arm",
        "Version":"$Latest"
      },
      "Overrides":[
        {
          "InstanceRequirements": {
            "VCpuCount": {"Min": 2},
            "MemoryMiB": {"Min": 2048},
            "CpuManufacturers": ["amazon-web-services"]
          }
         },
         {
           "InstanceRequirements": {
            "VCpuCount": {"Min": 2},
            "MemoryMiB": {"Min": 2048},
            "CpuManufacturers": ["intel", "amd"]
          },
          "LaunchTemplateSpecification": {
            "LaunchTemplateName": "my-launch-template-for-x86",
            "Version": "$Latest"
          }
         }
      ]
    },
    "InstancesDistribution":{
      "OnDemandPercentageAboveBaseCapacity": 0, 
      "SpotAllocationStrategy": "price-capacity-optimized"
    }
  },
  "MinSize":1,
  "MaxSize":10,
  "DesiredCapacity":6,
  "VPCZoneIdentifier":"subnet-5ea0c127,subnet-6194ea3b,subnet-c934b782",
  "Tags":[ ]
}
```

**Để kiểm tra các launch template của một Auto Scaling group**
Dùng một trong các lệnh sau:

- [describe-auto-scaling-groups](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/describe-auto-scaling-groups.html) (AWS CLI)
- [Get-ASAutoScalingGroup](https://docs.aws.amazon.com/powershell/latest/reference/items/Get-ASAutoScalingGroup.html) (AWS Tools for Windows PowerShell)

**💡 Giải thích thêm**

| Ví dụ | Launch template chính | Override dùng launch template riêng |
|---|---|---|
| Group mới (instance type) | `my-launch-template-for-x86` | `c6g.large` → `my-launch-template-for-arm` |
| Group có sẵn | (giữ nguyên) | `c6g.large` → `my-launch-template-for-arm` |
| Group mới (attribute-based) | `my-launch-template-for-arm` (CPU `amazon-web-services`) | CPU `intel`/`amd` → `my-launch-template-for-x86` |

Override nào không có `LaunchTemplateSpecification` thì dùng launch template chính.

---

## 2. Tài nguyên liên quan

**📘 Theo docs AWS**

Bạn có thể tìm ví dụ chỉ định nhiều launch template dùng attribute-based instance type selection trong một CloudFormation template trên [AWS re:Post](https://repost.aws/articles/ARQeKDQX68TcqipYaaisl6bA/cloudformation-auto-scaling-group-sample-template-for-mixed-x86-intel-amd-and-aws-graviton-instances).

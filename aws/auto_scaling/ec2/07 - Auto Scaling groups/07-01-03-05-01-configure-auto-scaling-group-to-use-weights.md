# Configure an Auto Scaling group to use weights

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Configure an Auto Scaling group to use weights**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/configue-auto-scaling-group-to-use-weights.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Lệnh CLI và code block giữ nguyên (các giá trị như `my-asg`, `my-launch-template`, subnet ID là placeholder để bạn thay).
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [07-01-03-05-00-instance-weighting.md](07-01-03-05-00-instance-weighting.md)

---

## Mục lục

1. [Cấu hình Auto Scaling group mới dùng weight (AWS CLI)](#1-cấu-hình-auto-scaling-group-mới-dùng-weight-aws-cli)
2. [Cấu hình Auto Scaling group có sẵn dùng weight (AWS CLI)](#2-cấu-hình-auto-scaling-group-có-sẵn-dùng-weight-aws-cli)
3. [Kiểm tra weight bằng command line](#3-kiểm-tra-weight-bằng-command-line)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể cấu hình Auto Scaling group dùng weight, như trong các ví dụ AWS CLI sau. Để xem hướng dẫn dùng console, xem [Create a mixed instances group by manually choosing instance types](07-01-03-04-create-mixed-instances-group-manual-instance-type-selection.md).

---

## 1. Cấu hình Auto Scaling group mới dùng weight (AWS CLI)

**📘 Theo docs AWS**

Dùng lệnh [create-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/create-auto-scaling-group.html). Ví dụ, lệnh sau tạo một Auto Scaling group mới và gán weight bằng cách chỉ định:

- Tỉ lệ phần trăm của group launch dưới dạng On-Demand Instance (`0`)
- Allocation strategy cho Spot Instance ở mỗi Availability Zone (`capacity-optimized`)
- Các instance type cần launch theo thứ tự ưu tiên (`m4.16xlarge`, `m5.24xlarge`)
- Các instance weight tương ứng với chênh lệch kích thước tương đối (vCPU) giữa các instance type (`16`, `24`)
- Các subnet để launch instance vào (`subnet-5ea0c127`, `subnet-6194ea3b`, `subnet-c934b782`), mỗi subnet tương ứng một Availability Zone khác nhau
- Launch template (`my-launch-template`) và version của launch template (`$Latest`)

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
                    "InstanceType": "m4.16xlarge",
                    "WeightedCapacity": "16"
                },
                {
                    "InstanceType": "m5.24xlarge",
                    "WeightedCapacity": "24"
                }
            ]
        },
        "InstancesDistribution": {
            "OnDemandPercentageAboveBaseCapacity": 0,
            "SpotAllocationStrategy": "capacity-optimized"
        }
    },
    "MinSize": 160,
    "MaxSize": 720,
    "DesiredCapacity": 480,
    "VPCZoneIdentifier": "subnet-5ea0c127,subnet-6194ea3b,subnet-c934b782",
    "Tags": []
}
```

**💡 Giải thích thêm**

Ở ví dụ này weight = số vCPU, nên `MinSize` 160, `MaxSize` 720, `DesiredCapacity` 480 đều tính bằng **vCPU**, không phải số instance (đúng với khuyến nghị "chỉ định desired capacity bằng đơn vị" ở [trang cha](07-01-03-05-00-instance-weighting.md#1-những-điều-cần-cân-nhắc)).

---

## 2. Cấu hình Auto Scaling group có sẵn dùng weight (AWS CLI)

**📘 Theo docs AWS**

Dùng lệnh [update-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/update-auto-scaling-group.html). Ví dụ, lệnh sau gán weight cho các instance type trong một Auto Scaling group có sẵn bằng cách chỉ định:

- Các instance type cần launch theo thứ tự ưu tiên (`c5.18xlarge`, `c5.24xlarge`, `c5.2xlarge`, `c5.4xlarge`)
- Các instance weight tương ứng với chênh lệch kích thước tương đối (vCPU) giữa các instance type (`18`, `24`, `2`, `4`)
- Desired capacity mới, được tăng lên, lớn hơn weight lớn nhất

```
aws autoscaling update-auto-scaling-group --cli-input-json file://~/config.json
```

File `config.json` có nội dung sau.

```json
{
    "AutoScalingGroupName": "my-existing-asg",
    "MixedInstancesPolicy": {
        "LaunchTemplate": {
            "Overrides": [
                {
                    "InstanceType": "c5.18xlarge",
                    "WeightedCapacity": "18"
                },
                {
                    "InstanceType": "c5.24xlarge",
                    "WeightedCapacity": "24"
                },
                {
                    "InstanceType": "c5.2xlarge",
                    "WeightedCapacity": "2"
                },
                {
                    "InstanceType": "c5.4xlarge",
                    "WeightedCapacity": "4"
                }
            ]
        }
    },
    "MinSize": 0,
    "MaxSize": 100,
    "DesiredCapacity": 100
}
```

---

## 3. Kiểm tra weight bằng command line

**📘 Theo docs AWS**

Dùng một trong các lệnh sau:

- [describe-auto-scaling-groups](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/describe-auto-scaling-groups.html) (AWS CLI)
- [Get-ASAutoScalingGroup](https://docs.aws.amazon.com/powershell/latest/reference/items/Get-ASAutoScalingGroup.html) (AWS Tools for Windows PowerShell)

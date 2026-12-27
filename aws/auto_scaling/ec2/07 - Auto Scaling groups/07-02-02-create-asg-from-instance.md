# Create an Auto Scaling group from existing instance using the AWS CLI

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Create an Auto Scaling group from existing instance using the AWS CLI**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/create-asg-from-instance.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Lệnh CLI và code block giữ nguyên (các giá trị như `my-asg-from-instance`, `i-123456789abcdefg0` là placeholder để bạn thay).
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [07-02-00-create-auto-scaling-groups-launch-configuration.md](07-02-00-create-auto-scaling-groups-launch-configuration.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Điều kiện tiên quyết](#1-điều-kiện-tiên-quyết)
2. [Tạo Auto Scaling group từ một EC2 instance (AWS CLI)](#2-tạo-auto-scaling-group-từ-một-ec2-instance-aws-cli)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

> **Quan trọng**
> Chúng tôi cung cấp thông tin về launch configuration cho những khách hàng chưa migrate từ launch configuration sang launch template. Để biết cách migrate Auto Scaling group sang launch template, xem [Migrate your Auto Scaling groups to launch templates](../05%20-%20Launch%20templates/05-03-migrate-to-launch-templates.md).

Nếu đây là lần đầu bạn tạo Auto Scaling group, chúng tôi khuyên bạn dùng console để tạo launch template từ một EC2 instance có sẵn. Rồi dùng launch template đó để tạo Auto Scaling group mới. Về quy trình này, xem [Create an Auto Scaling group using the Amazon EC2 launch wizard](07-01-02-create-asg-ec2-wizard.md).

Quy trình sau cho thấy cách tạo Auto Scaling group bằng cách chỉ định một instance có sẵn làm cơ sở để launch các instance khác. Cần nhiều tham số để tạo một EC2 instance, như Amazon Machine Image (AMI) ID, instance type, key pair và security group. Tất cả thông tin này cũng được Amazon EC2 Auto Scaling dùng để launch instance thay bạn khi cần scale. Thông tin này được lưu trong launch template hoặc launch configuration.

Khi bạn dùng một instance có sẵn, Amazon EC2 Auto Scaling tạo một Auto Scaling group launch instance dựa trên một launch configuration được **tạo cùng lúc**. Launch configuration mới có **cùng tên** với Auto Scaling group, và chứa một số chi tiết cấu hình từ instance đã chỉ định.

Các chi tiết cấu hình sau được copy từ instance đã chỉ định sang launch configuration:

- AMI ID
- Instance type
- Key pair
- Security group
- Loại địa chỉ IP (public hay private)
- IAM instance profile, nếu có
- Monitoring (true hay false)
- EBS optimized (true hay false)
- Thiết lập tenancy, nếu launch vào VPC (shared hay dedicated)
- Kernel ID và RAM disk ID, nếu có
- User data, nếu có chỉ định
- Spot (maximum) price

VPC subnet và Availability Zone được copy từ instance đã chỉ định sang định nghĩa tài nguyên của chính Auto Scaling group.

Nếu instance đã chỉ định nằm trong một placement group, Auto Scaling group mới launch instance vào cùng placement group với instance đó. Vì thiết lập launch configuration không cho phép chỉ định placement group, placement group được copy sang thuộc tính `PlacementGroup` của Auto Scaling group mới.

Các chi tiết cấu hình sau **không** được copy từ instance đã chỉ định:

- Storage: Các block device (EBS volume và instance store volume) không được copy từ instance đã chỉ định. Thay vào đó, block device mapping được tạo khi tạo AMI quyết định device nào được dùng.
- Số network interface: Các network interface không được copy từ instance đã chỉ định. Thay vào đó, Amazon EC2 Auto Scaling dùng thiết lập mặc định để tạo một network interface, là network interface chính (eth0).
- Instance metadata options: Các thiết lập metadata accessible, metadata version và token response hop limit không được copy từ instance đã chỉ định. Thay vào đó, Amazon EC2 Auto Scaling dùng thiết lập mặc định. Để biết thêm, xem [Configure the instance metadata options](../06%20-%20Launch%20configurations/06-01-create-launch-config.md#2-cấu-hình-instance-metadata-options).
- Load balancer: Nếu instance đã chỉ định được đăng ký với một hoặc nhiều load balancer, thông tin về load balancer không được copy sang thuộc tính load balancer hay target group của Auto Scaling group mới.
- Tag: Nếu instance đã chỉ định có tag, các tag không được copy sang thuộc tính `Tags` của Auto Scaling group mới.

**💡 Giải thích thêm**

| Được copy | Đi đâu |
|---|---|
| AMI, instance type, key pair, security group, IP type, IAM instance profile, monitoring, EBS optimized, tenancy, kernel/RAM disk, user data, Spot price | Launch configuration mới (trùng tên group) |
| VPC subnet, Availability Zone | Auto Scaling group |
| Placement group | Thuộc tính `PlacementGroup` của group |

| Không được copy | Thay bằng |
|---|---|
| Block device | Block device mapping của AMI |
| Network interface | Một interface chính mặc định (eth0) |
| Instance metadata options | Thiết lập mặc định |
| Load balancer, tag | (không có) |

---

## 1. Điều kiện tiên quyết

**📘 Theo docs AWS**

EC2 instance phải thỏa các tiêu chí sau:

- Instance không là thành viên của Auto Scaling group khác.
- Instance đang ở trạng thái `running`.
- AMI dùng để launch instance phải vẫn còn tồn tại.

---

## 2. Tạo Auto Scaling group từ một EC2 instance (AWS CLI)

**📘 Theo docs AWS**

Quy trình sau hướng dẫn cách dùng lệnh CLI để tạo Auto Scaling group từ một EC2 instance.

Quy trình này **không thêm** instance đó vào Auto Scaling group. Để attach instance, bạn phải chạy lệnh [attach-instances](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/attach-instances.html) sau khi Auto Scaling group đã được tạo.

Trước khi bắt đầu, tìm ID của EC2 instance bằng Amazon EC2 console hoặc lệnh [describe-instances](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/ec2/describe-instances.html).

**Để dùng instance hiện tại làm template**

- Dùng lệnh [create-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/create-auto-scaling-group.html) sau để tạo Auto Scaling group `my-asg-from-instance` từ EC2 instance `i-123456789abcdefg0`.

  ```
  aws autoscaling create-auto-scaling-group --auto-scaling-group-name my-asg-from-instance \
    --instance-id i-123456789abcdefg0 --min-size 1 --max-size 2 --desired-capacity 2
  ```

**Để kiểm tra Auto Scaling group đã launch instance**

- Dùng lệnh [describe-auto-scaling-groups](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/describe-auto-scaling-groups.html) sau để kiểm tra Auto Scaling group đã được tạo thành công.

  ```
  aws autoscaling describe-auto-scaling-groups --auto-scaling-group-name my-asg-from-instance
  ```

  Response ví dụ sau cho thấy desired capacity của group là 2, group có 2 instance đang chạy, và launch configuration tên là `my-asg-from-instance`.

  ```json
  {
    "AutoScalingGroups":[
      {
        "AutoScalingGroupName":"my-asg-from-instance",
        "AutoScalingGroupARN":"arn",
        "LaunchConfigurationName":"my-asg-from-instance",
        "MinSize":1,
        "MaxSize":2,
        "DesiredCapacity":2,
        "DefaultCooldown":300,
        "AvailabilityZones":[
          "us-west-2a"
        ],
        "LoadBalancerNames":[],
        "TargetGroupARNs":[],
        "HealthCheckType":"EC2",
        "HealthCheckGracePeriod":0,
        "Instances":[
          {
            "InstanceId":"i-34567890abcdef012",
            "InstanceType":"t2.micro",
            "AvailabilityZone":"us-west-2a",
            "LifecycleState":"InService",
            "HealthStatus":"Healthy",
            "LaunchConfigurationName":"my-asg-from-instance",
            "ProtectedFromScaleIn":false
          },
          {
            "InstanceId":"i-012345abcdefg6789",
            "InstanceType":"t2.micro",
            "AvailabilityZone":"us-west-2a",
            "LifecycleState":"InService",
            "HealthStatus":"Healthy",
            "LaunchConfigurationName":"my-asg-from-instance",
            "ProtectedFromScaleIn":false
          }
        ],
        "CreatedTime":"2020-10-28T02:39:22.152Z",
        "SuspendedProcesses":[ ],
        "VPCZoneIdentifier":"subnet-0abc1234",
        "EnabledMetrics":[ ],
        "Tags":[ ],
        "TerminationPolicies":[
          "Default"
        ],
        "NewInstancesProtectedFromScaleIn":false,
        "ServiceLinkedRoleARN":"arn",
        "TrafficSources":[]
      }
    ]
  }
  ```

**Để xem launch configuration**

- Dùng lệnh [describe-launch-configurations](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/describe-launch-configurations.html) sau để xem chi tiết launch configuration.

  ```
  aws autoscaling describe-launch-configurations --launch-configuration-names my-asg-from-instance
  ```

  Sau đây là output ví dụ:

  ```json
  {
    "LaunchConfigurations":[
      {
        "LaunchConfigurationName":"my-asg-from-instance",
        "LaunchConfigurationARN":"arn",
        "ImageId":"ami-234567890abcdefgh",
        "KeyName":"my-key-pair-uswest2",
        "SecurityGroups":[
          "sg-12abcdefgh3456789"
        ],
        "ClassicLinkVPCSecurityGroups":[ ],
        "UserData":"",
        "InstanceType":"t2.micro",
        "KernelId":"",
        "RamdiskId":"",
        "BlockDeviceMappings":[ ],
        "InstanceMonitoring":{
          "Enabled":true
        },
        "CreatedTime":"2020-10-28T02:39:22.321Z",
        "EbsOptimized":false,
        "AssociatePublicIpAddress":true
      }
    ]
  }
  ```

**Để terminate instance**

- Nếu không còn cần instance, bạn có thể terminate nó. Lệnh [terminate-instances](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/ec2/terminate-instances.html) sau terminate instance `i-123456789abcdefg0`.

  ```
  aws ec2 terminate-instances --instance-ids i-123456789abcdefg0
  ```

  Sau khi terminate một Amazon EC2 instance, bạn không thể khởi động lại instance đó. Sau khi terminate, dữ liệu của nó mất và volume không thể attach vào instance nào. Để tìm hiểu thêm về terminate instance, xem [Terminate an instance](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/terminating-instances.html#terminating-instances-console) trong *Amazon EC2 User Guide*.

**💡 Giải thích thêm**

Trong response ví dụ, hai instance của group (`i-34567890abcdef012`, `i-012345abcdefg6789`) khác với instance gốc `i-123456789abcdefg0`, đúng như trang nói: instance gốc **không** được thêm vào group, nên bước cuối là terminate nó nếu không cần nữa.

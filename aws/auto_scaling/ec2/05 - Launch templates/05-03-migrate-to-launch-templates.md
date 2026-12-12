# Migrate your Auto Scaling groups to launch templates

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Migrate your Auto Scaling groups to launch templates**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/migrate-to-launch-templates.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên nút trên console, lệnh CLI giữ nguyên tiếng Anh; code block giữ nguyên (placeholder như `REGION`, `my-asg` là chỗ bạn thay giá trị của mình).
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [05-00-launch-templates.md](05-00-launch-templates.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Bước 1: Tìm các Auto Scaling group đang dùng launch configuration](#1-bước-1-tìm-các-auto-scaling-group-đang-dùng-launch-configuration)
2. [Bước 2: Copy launch configuration sang launch template](#2-bước-2-copy-launch-configuration-sang-launch-template)
3. [Bước 3: Cập nhật Auto Scaling group để dùng launch template](#3-bước-3-cập-nhật-auto-scaling-group-để-dùng-launch-template)
4. [Bước 4: Thay thế instance](#4-bước-4-thay-thế-instance)
5. [Thông tin thêm](#5-thông-tin-thêm)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Kể từ ngày **1 tháng 1 năm 2023**, launch configuration không còn hỗ trợ các instance type mới. Điều này áp dụng cho mọi instance type được thêm vào một AWS Region sau lần ra mắt ban đầu của Region đó. Ngoài ra, có thể bạn vẫn tạo được launch configuration với một instance type không còn được hỗ trợ ở một Region. Để biết thêm, xem [Auto Scaling launch configurations](../06%20-%20Launch%20configurations/06-00-launch-configurations.md).

Để chuyển (migrate) Auto Scaling group từ launch configuration sang launch template, xem các bước sau.

> **Quan trọng**
> Kiểm tra rằng bạn có các quyền cần thiết để làm việc với launch template. Để biết thêm, xem [Permissions to work with launch templates](05-00-launch-templates.md#1-quyền-để-làm-việc-với-launch-template).
> Đảm bảo các tài nguyên gắn với launch configuration, như security group và IAM instance profile, không bị xóa ngoài ý muốn.
> Kiểm thử thao tác rollback để chắc chắn các thay đổi có thể được hoàn tác an toàn.

**💡 Giải thích thêm**

Quy trình 4 bước của trang này:

```
1. Tìm group còn dùng launch configuration (CLI)
2. Copy launch configuration → launch template (chỉ console)
3. Đổi group sang dùng launch template (console hoặc CLI)
4. Thay instance cũ (instance refresh, để tự scale thay dần, hoặc terminate)
```

---

## 1. Bước 1: Tìm các Auto Scaling group đang dùng launch configuration

**📘 Theo docs AWS**

Để xác định bạn còn Auto Scaling group nào vẫn dùng launch configuration hay không, chạy lệnh [describe-auto-scaling-groups](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/describe-auto-scaling-groups.html) sau bằng AWS CLI. Thay `REGION` bằng AWS Region của bạn.

```
aws autoscaling describe-auto-scaling-groups --region REGION \
  --query 'AutoScalingGroups[?LaunchConfigurationName!=`null`]'
```

Sau đây là output ví dụ.

```json
[
    {
	"AutoScalingGroupName": "group-1",
	"AutoScalingGroupARN": "arn",
	"LaunchConfigurationName": "my-launch-config",
	"MinSize": 1,
	"MaxSize": 5,
	"DesiredCapacity": 2,
	"DefaultCooldown": 300,
	"AvailabilityZones": [
            "us-west-2a",
            "us-west-2b",
            "us-west-2c"
        ],
	"LoadBalancerNames": [],
	"TargetGroupARNs": [],
	"HealthCheckType": "EC2",
	"HealthCheckGracePeriod": 300,
	"Instances": [
            {
                "ProtectedFromScaleIn": false,
                "AvailabilityZone": "us-west-2a",
                "LaunchConfigurationName": "my-launch-config",
                "InstanceId": "i-05b4f7d5be44822a6",
                "InstanceType": "t3.micro",
                "HealthStatus": "Healthy",
                "LifecycleState": "InService"
            },
            {
                "ProtectedFromScaleIn": false,
                "AvailabilityZone": "us-west-2b",
                "LaunchConfigurationName": "my-launch-config",
                "InstanceId": "i-0c20ac468fa3049e8",
                "InstanceType": "t3.micro",
                "HealthStatus": "Healthy",
                "LifecycleState": "InService"
            }
	],
	"CreatedTime": "2023-03-09T22:15:11.611Z",
	"SuspendedProcesses": [],
	"VPCZoneIdentifier": "subnet-5ea0c127,subnet-6194ea3b,subnet-c934b782",
	"EnabledMetrics": [],
	"Tags": [
            {
		"ResourceId": "group-1",
		"ResourceType": "auto-scaling-group",
		"Key": "environment",
		"Value": "production",
		"PropagateAtLaunch": true
            }
        ],
	"TerminationPolicies": [
	    "Default"
	],
	"NewInstancesProtectedFromScaleIn": false,
	"ServiceLinkedRoleARN": "arn",
       "TrafficSources": []
    },

    ... additional groups ...

]
```

Hoặc, để bỏ hết mọi thứ trong output trừ tên Auto Scaling group cùng tên launch configuration tương ứng và tag, chạy lệnh sau:

```
aws autoscaling describe-auto-scaling-groups --region REGION \
  --query 'AutoScalingGroups[?LaunchConfigurationName!=`null`].{AutoScalingGroupName: AutoScalingGroupName, LaunchConfigurationName: LaunchConfigurationName, Tags: Tags}'
```

Sau đây là output ví dụ.

```json
[
    {
        "AutoScalingGroupName": "group-1",
        "LaunchConfigurationName": "my-launch-config",
        "Tags": [
            {
                "ResourceId": "group-1",
                "ResourceType": "auto-scaling-group",
                "Key": "environment",
                "Value": "production",
                "PropagateAtLaunch": true
            }
        ]
    },

    ... additional groups ...

]
```

Để biết thêm về việc lọc (filter), xem [Filtering AWS CLI output](https://docs.aws.amazon.com/cli/latest/userguide/cli-usage-filter.html) trong *AWS Command Line Interface User Guide*.

**💡 Giải thích thêm**

Mấu chốt nằm ở biểu thức `--query`: `AutoScalingGroups[?LaunchConfigurationName!=\`null\`]` chỉ giữ lại các group có field `LaunchConfigurationName` khác null, tức là các group còn dùng launch configuration. Lệnh thứ hai cùng điều kiện lọc, chỉ rút gọn output còn 3 field.

---

## 2. Bước 2: Copy launch configuration sang launch template

**📘 Theo docs AWS**

Bạn có thể copy một launch configuration sang launch template bằng quy trình sau. Sau đó, bạn có thể thêm nó vào Auto Scaling group.

Copy nhiều launch configuration cùng lúc sẽ tạo ra các launch template có tên giống hệt (tên launch configuration). Để đổi tên launch template trong quá trình copy, bạn phải copy từng launch configuration một.

> **Lưu ý**
> Tính năng copy **chỉ có trên console**.

**Để copy một launch configuration sang launch template (console)**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
2. Ở navigation pane bên trái, dưới **Auto Scaling**, chọn **Auto Scaling Groups**.
3. Chọn **Launch configurations** gần đầu trang. Khi được hỏi xác nhận, chọn **View launch configurations** để xác nhận bạn muốn xem trang **Launch configurations**.
4. Chọn launch configuration cần copy và chọn **Copy to launch template, Copy selected**. Thao tác này tạo một launch template mới với cùng tên và tùy chọn như launch configuration bạn đã chọn.
5. Ở **New launch template name**, bạn có thể dùng tên của launch configuration (mặc định) hoặc nhập tên mới. Tên launch template phải là duy nhất.
6. (Tùy chọn) Chọn **Create an Auto Scaling group using the new template**.

   Bạn có thể bỏ qua bước này để hoàn tất việc copy launch configuration. Bạn không cần tạo Auto Scaling group mới.

7. Chọn **Copy**.

**Để copy tất cả launch configuration sang launch template (console)**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
2. Trong navigation pane, dưới **Auto Scaling**, chọn **Launch Configurations**.
3. Chọn **Copy to launch template, Copy all**. Thao tác này copy từng launch configuration trong Region hiện tại sang một launch template mới với cùng tên và tùy chọn.
4. Chọn **Copy**.

**💡 Giải thích thêm**

| Cách copy | Đặt tên launch template |
|---|---|
| **Copy selected** (từng cái) | Giữ tên cũ hoặc nhập tên mới |
| **Copy all** (cả Region) | Luôn trùng tên launch configuration |

---

## 3. Bước 3: Cập nhật Auto Scaling group để dùng launch template

**📘 Theo docs AWS**

Sau khi tạo launch template, bạn có thể thêm nó vào Auto Scaling group.

**Để cập nhật Auto Scaling group dùng launch template (console)**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/), và chọn **Auto Scaling Groups** từ navigation pane.
2. Tick check box bên cạnh Auto Scaling group của bạn.

   Một khung chia mở ra ở phần dưới của trang, hiển thị thông tin về group đã chọn.

3. Trên tab **Details**, chọn **Launch configuration**, **Edit**.
4. Chọn **Switch to launch template**.
5. Ở **Launch template**, chọn launch template của bạn.
6. Ở **Version**, chọn version của launch template khi cần. Sau khi tạo các version của launch template, bạn có thể chọn Auto Scaling group sẽ dùng version default hay latest của launch template khi scale out.
7. Chọn **Update**.

**Để cập nhật Auto Scaling group dùng launch template (AWS CLI)**
Lệnh [update-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/update-auto-scaling-group.html) sau cập nhật Auto Scaling group đã chỉ định để dùng version đầu tiên của launch template đã chỉ định.

```
aws autoscaling update-auto-scaling-group --auto-scaling-group-name my-asg \
  --launch-template LaunchTemplateName=my-template-for-auto-scaling,Version='1'
```

Để xem thêm ví dụ dùng lệnh CLI cập nhật Auto Scaling group sang launch template, xem [Update an Auto Scaling group to use a launch template](05-05-examples-launch-templates-aws-cli.md).

---

## 4. Bước 4: Thay thế instance

**📘 Theo docs AWS**

Sau khi bạn thay launch configuration bằng launch template, mọi instance **mới** sẽ dùng launch template mới. Instance **hiện có không bị ảnh hưởng**.

Để cập nhật instance hiện có, bạn có thể bắt đầu một **instance refresh** để thay instance trong Auto Scaling group, thay vì thay thủ công vài instance một lúc. Để biết thêm, xem [Use an instance refresh to update instances in an Auto Scaling group](../09%20-%20Replace%20your%20instances/09-01-00-asg-instance-refresh.md). Nếu group lớn, instance refresh đặc biệt hữu ích.

Hoặc, bạn có thể để cơ chế scale tự động dần dần thay instance cũ bằng instance mới dựa trên [termination policy](../08%20-%20Scale%20your%20group/08-08-00-as-instance-termination.md) của group, hoặc bạn có thể terminate chúng. Việc terminate thủ công buộc Auto Scaling group launch instance mới để duy trì desired capacity của group. Để biết thêm, xem [Terminate an instance](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/terminating-instances.html#terminating-instances-console) trong *Amazon EC2 User Guide*.

**💡 Giải thích thêm**

| Cách thay instance cũ | Đặc điểm theo trang này |
|---|---|
| Instance refresh | Thay cả group, đặc biệt hữu ích khi group lớn |
| Để scale tự động thay dần | Theo termination policy, diễn ra từ từ |
| Terminate thủ công | Group buộc launch instance mới (dùng launch template mới) để giữ desired capacity |

---

## 5. Thông tin thêm

**📘 Theo docs AWS**

Để biết thêm, xem [Amazon EC2 Auto Scaling will no longer add support for new EC2 features to Launch Configurations](https://aws.amazon.com/blogs/compute/amazon-ec2-auto-scaling-will-no-longer-add-support-for-new-ec2-features-to-launch-configurations/) trên AWS Compute Blog.

Với chủ đề hướng dẫn cách migrate AWS CloudFormation stack từ launch configuration sang launch template, xem [Migrate AWS CloudFormation stacks to launch templates](05-04-migrate-cloudformation-stacks-to-launch-templates.md).

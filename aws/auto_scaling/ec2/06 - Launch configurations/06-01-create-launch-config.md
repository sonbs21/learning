# Create a launch configuration

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Create a launch configuration**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/create-launch-config.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên nút trên console, lệnh CLI giữ nguyên tiếng Anh; code block giữ nguyên (các giá trị như `my-lc-from-instance`, `i-a8e09d9c` là placeholder để bạn thay).
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [06-00-launch-configurations.md](06-00-launch-configurations.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Tạo launch configuration](#1-tạo-launch-configuration)
2. [Cấu hình instance metadata options](#2-cấu-hình-instance-metadata-options)
3. [Tạo launch configuration từ một EC2 instance](#3-tạo-launch-configuration-từ-một-ec2-instance)
   - [3.1 Tạo từ EC2 instance (AWS CLI)](#31-tạo-launch-configuration-từ-ec2-instance-aws-cli)
   - [3.2 Tạo từ instance và override block device (AWS CLI)](#32-tạo-launch-configuration-từ-instance-và-override-block-device-aws-cli)
   - [3.3 Tạo và override instance type (AWS CLI)](#33-tạo-launch-configuration-và-override-instance-type-aws-cli)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

> **Quan trọng**
> Giới hạn:
> - Kể từ ngày **1 tháng 1 năm 2023**, launch configuration không còn hỗ trợ các instance type mới của Amazon EC2. Điều này bao gồm mọi instance type được thêm vào một AWS Region sau lần ra mắt ban đầu của Region đó.
> - Các tài khoản tạo vào hoặc sau ngày **1 tháng 6 năm 2023** không thể tạo launch configuration mới bằng console.
> - Các tài khoản tạo vào hoặc sau ngày **1 tháng 10 năm 2024** không thể tạo launch configuration mới bằng bất kỳ cách nào (console, API, AWS CLI hay CloudFormation).
>
> Hãy migrate sang launch template để chắc chắn bạn không cần tạo launch configuration mới, bây giờ hay trong tương lai. Để biết cách migrate Auto Scaling group sang launch template, xem [Migrate your Auto Scaling groups to launch templates](../05%20-%20Launch%20templates/05-03-migrate-to-launch-templates.md).

> **Lưu ý**
> Có thể bạn vẫn tạo được launch configuration với một instance type không còn được hỗ trợ ở một Region. Chúng tôi khuyên bạn migrate sang launch template.

Chủ đề này mô tả cách tạo launch configuration. Chúng tôi cung cấp thông tin về launch configuration cho những khách hàng chưa migrate từ launch configuration sang launch template.

Sau khi tạo launch configuration, bạn **không thể sửa** nó. Thay vào đó, bạn phải tạo một launch configuration mới.

Để gắn một launch configuration mới cho Auto Scaling group có sẵn, xem [Change the launch configuration for an Auto Scaling group](06-02-change-launch-config.md). Để tạo Auto Scaling group mới, xem [Create an Auto Scaling group using a launch configuration](../07%20-%20Auto%20Scaling%20groups/07-02-01-create-asg-launch-configuration.md).

---

## 1. Tạo launch configuration

**📘 Theo docs AWS**

**Để tạo launch configuration (console)**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
2. Trên thanh điều hướng phía trên, chọn AWS Region của bạn.
3. Ở navigation pane bên trái, dưới **Auto Scaling**, chọn **Auto Scaling Groups**.
4. Chọn **Launch configurations** gần đầu trang. Khi được hỏi xác nhận, chọn **View launch configurations** để xác nhận bạn muốn xem trang **Launch configurations**.
5. Chọn **Create launch configuration**, và nhập tên cho launch configuration.
6. Ở **Amazon machine image (AMI)**, chọn một AMI. Để tìm một AMI cụ thể, bạn có thể [tìm AMI phù hợp](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/finding-an-ami.html), ghi lại ID của nó, và nhập ID làm tiêu chí tìm kiếm.

   Để lấy ID của Amazon Linux 2 AMI:
   1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
   2. Ở navigation pane bên trái, dưới **Instances**, chọn **Instances**, rồi chọn **Launch instances**.
   3. Trên tab **Quick Start** của trang **Choose an Amazon Machine Image**, ghi lại ID của AMI bên cạnh **Amazon Linux 2 AMI (HVM)**.

7. Ở **Instance type**, chọn cấu hình phần cứng cho instance.
8. Dưới **Additional configuration**, chú ý các trường sau:
   1. (Tùy chọn) Ở **Purchasing option**, bạn có thể chọn **Request Spot Instances** để yêu cầu Spot Instance theo giá Spot, giới hạn trần bằng giá On-Demand. Tùy chọn, bạn có thể chỉ định giá tối đa mỗi giờ instance cho Spot Instance.

      > **Lưu ý**
      > Spot Instance là lựa chọn tiết kiệm chi phí so với On-Demand Instance, nếu bạn linh hoạt được về thời điểm ứng dụng chạy và nếu ứng dụng có thể bị gián đoạn. Để biết thêm, xem [Request Spot Instances for fault-tolerant and flexible applications](../05%20-%20Launch%20templates/05-02-01-request-spot-instances.md).

   2. (Tùy chọn) Ở **IAM instance profile**, chọn một role để gắn với instance. Để biết thêm, xem [IAM role for applications that run on Amazon EC2 instances](../12%20-%20Security/12-04-08-us-iam-role.md).
   3. (Tùy chọn) Ở **Monitoring**, chọn có cho phép instance gửi dữ liệu metric mỗi 1 phút lên Amazon CloudWatch hay không, bằng cách bật detailed monitoring. Có tính phí thêm. Để biết thêm, xem [Configure monitoring for Auto Scaling instances](../10%20-%20Monitor/10-03-03-enable-as-instance-metrics.md).
   4. (Tùy chọn) Ở **Advanced details**, **User data**, bạn có thể chỉ định user data để cấu hình instance lúc launch, hoặc để chạy script cấu hình sau khi instance khởi động.
   5. (Tùy chọn) Ở **Advanced details**, **IP address type**, chọn có gán [địa chỉ IP public](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/using-instance-addressing.html#public-ip-addresses) cho các instance của group hay không. Nếu bạn không đặt giá trị, mặc định sẽ dùng thiết lập auto-assign public IP của các subnet mà instance được launch vào.

9. (Tùy chọn) Ở **Storage (volumes)**, nếu bạn không cần thêm storage, có thể bỏ qua phần này. Ngược lại, để chỉ định các volume attach vào instance ngoài các volume do AMI chỉ định, chọn **Add new volume**. Rồi chọn các tùy chọn và giá trị mong muốn cho **Devices**, **Snapshot**, **Size**, **Volume type**, **IOPS**, **Throughput**, **Delete on termination** và **Encrypted**.
10. Ở **Security groups**, tạo hoặc chọn security group để gắn với các instance của group. Nếu bạn để nguyên tùy chọn **Create a new security group**, một rule SSH mặc định được cấu hình cho EC2 instance chạy Linux. Một rule RDP mặc định được cấu hình cho EC2 instance chạy Windows.
11. Ở **Key pair (login)**, chọn một tùy chọn dưới **Key pair options**.

    Nếu bạn đã cấu hình một EC2 instance key pair, có thể chọn nó ở đây.

    Nếu chưa có EC2 instance key pair, chọn **Create a new key pair** và đặt cho nó một tên dễ nhận biết. Chọn **Download key pair** để tải key pair về máy.

    > **Quan trọng**
    > Nếu bạn cần kết nối vào instance, **đừng** chọn **Proceed without a key pair**.

12. Tick check box xác nhận, rồi chọn **Create launch configuration**.

**Để tạo launch configuration từ một launch configuration có sẵn (console)**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
2. Trên thanh điều hướng phía trên, chọn AWS Region của bạn.
3. Ở navigation pane bên trái, dưới **Auto Scaling**, chọn **Auto Scaling Groups**.
4. Chọn **Launch configurations** gần đầu trang. Khi được hỏi xác nhận, chọn **View launch configurations** để xác nhận bạn muốn xem trang **Launch configurations**.
5. Chọn launch configuration và chọn **Actions**, **Copy launch configuration**. Thao tác này dựng một launch configuration mới với cùng tùy chọn như bản gốc, nhưng thêm "Copy" vào tên.
6. Trên trang **Copy Launch Configuration**, sửa các tùy chọn cấu hình khi cần và chọn **Create launch configuration**.

**Để tạo launch configuration bằng command line**

Bạn có thể dùng một trong các lệnh sau:

- [create-launch-configuration](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/create-launch-configuration.html) (AWS CLI)
- [New-ASLaunchConfiguration](https://docs.aws.amazon.com/powershell/latest/reference/items/New-ASLaunchConfiguration.html) (AWS Tools for Windows PowerShell)

**💡 Giải thích thêm**

Vì launch configuration không sửa được, "Copy launch configuration" là cách để tạo bản mới dựa trên bản cũ rồi chỉnh các tùy chọn cần đổi.

---

## 2. Cấu hình instance metadata options

**📘 Theo docs AWS**

Amazon EC2 Auto Scaling hỗ trợ cấu hình Instance Metadata Service (IMDS) trong launch configuration. Điều này cho bạn lựa chọn dùng launch configuration để cấu hình các EC2 instance trong Auto Scaling group **bắt buộc** dùng Instance Metadata Service Version 2 (IMDSv2), là một phương thức dựa trên session để yêu cầu instance metadata. Để biết chi tiết về ưu điểm của IMDSv2, xem bài viết trên AWS Blog về [các cải tiến bổ sung defense in depth cho EC2 instance metadata service](https://aws.amazon.com/blogs/security/defense-in-depth-open-firewalls-reverse-proxies-ssrf-vulnerabilities-ec2-instance-metadata-service/).

Bạn có thể cấu hình IMDS hỗ trợ cả IMDSv2 lẫn IMDSv1 (mặc định), hoặc bắt buộc dùng IMDSv2. Nếu bạn dùng AWS CLI hoặc một SDK để cấu hình IMDS, bạn phải dùng version mới nhất của AWS CLI hoặc SDK để bắt buộc dùng IMDSv2.

Bạn có thể cấu hình launch configuration cho các việc sau:

- Bắt buộc dùng IMDSv2 khi yêu cầu instance metadata
- Chỉ định `PUT` response hop limit
- Tắt quyền truy cập instance metadata

Bạn có thể tìm thêm chi tiết về cấu hình Instance Metadata Service trong chủ đề sau: [Configuring the instance metadata service](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/configuring-instance-metadata-service.html) trong *Amazon EC2 User Guide*.

Dùng quy trình sau để cấu hình các tùy chọn IMDS trong launch configuration. Sau khi tạo launch configuration, bạn có thể gắn nó với Auto Scaling group. Nếu bạn gắn launch configuration với một Auto Scaling group có sẵn, launch configuration hiện tại bị gỡ khỏi Auto Scaling group, và các instance hiện có sẽ cần được **thay thế** để dùng các tùy chọn IMDS bạn đã chỉ định trong launch configuration mới. Để biết thêm, xem [Change the launch configuration for an Auto Scaling group](06-02-change-launch-config.md).

**Để cấu hình IMDS trong launch configuration (console)**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
2. Trên thanh điều hướng phía trên, chọn AWS Region của bạn.
3. Ở navigation pane bên trái, dưới **Auto Scaling**, chọn **Auto Scaling Groups**.
4. Chọn **Launch configurations** gần đầu trang. Khi được hỏi xác nhận, chọn **View launch configurations** để xác nhận bạn muốn xem trang **Launch configurations**.
5. Chọn **Create launch configuration**, và tạo launch configuration theo cách thông thường. Bao gồm ID của Amazon Machine Image (AMI), instance type, và tùy chọn thêm một key pair, một hoặc nhiều security group, và các EBS volume hoặc instance store volume bổ sung cho instance.
6. Để cấu hình instance metadata options cho mọi instance gắn với launch configuration này, trong **Additional configuration**, dưới **Advanced details**, làm như sau:
   1. Ở **Metadata accessible**, chọn bật hay tắt truy cập HTTP endpoint của instance metadata service. Mặc định, HTTP endpoint được bật. Nếu bạn chọn tắt endpoint, quyền truy cập instance metadata bị tắt. Bạn chỉ có thể chỉ định điều kiện bắt buộc IMDSv2 khi HTTP endpoint được bật.
   2. Ở **Metadata version**, bạn có thể chọn bắt buộc dùng Instance Metadata Service Version 2 (IMDSv2) khi yêu cầu instance metadata. Nếu không chỉ định giá trị, mặc định là hỗ trợ cả IMDSv1 lẫn IMDSv2.
   3. Ở **Metadata token response hop limit**, bạn có thể đặt số network hop cho phép đối với metadata token. Nếu không chỉ định giá trị, mặc định là 1.
7. Khi xong, chọn **Create launch configuration**.

**Để bắt buộc dùng IMDSv2 trong launch configuration bằng AWS CLI**
Dùng lệnh [create-launch-configuration](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/create-launch-configuration.html) sau với `--metadata-options` đặt là `HttpTokens=required`. Khi chỉ định giá trị cho `HttpTokens`, bạn cũng phải đặt `HttpEndpoint` là enabled. Vì header secure token được đặt là bắt buộc cho các request lấy metadata, điều này khiến instance bắt buộc dùng IMDSv2 khi yêu cầu instance metadata.

```
aws autoscaling create-launch-configuration \
  --launch-configuration-name my-lc-with-imdsv2 \
  --image-id ami-01e24be29428c15b2 \
  --instance-type t2.micro \
      ...    
  --metadata-options "HttpEndpoint=enabled,HttpTokens=required"
```

**Để tắt quyền truy cập instance metadata**
Dùng lệnh [create-launch-configuration](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/create-launch-configuration.html) sau để tắt quyền truy cập instance metadata. Bạn có thể bật lại sau bằng lệnh [modify-instance-metadata-options](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/ec2/modify-instance-metadata-options.html).

```
aws autoscaling create-launch-configuration \
  --launch-configuration-name my-lc-with-imds-disabled \
  --image-id ami-01e24be29428c15b2 \
  --instance-type t2.micro \
      ...    
  --metadata-options "HttpEndpoint=disabled"
```

**💡 Giải thích thêm**

| Thiết lập (console) | Giá trị CLI trong `--metadata-options` | Mặc định |
|---|---|---|
| Metadata accessible | `HttpEndpoint=enabled` / `disabled` | enabled |
| Metadata version | `HttpTokens=required` (chỉ IMDSv2) | hỗ trợ cả v1 và v2 |
| Metadata token response hop limit | (hop limit) | 1 |

Muốn bắt buộc IMDSv2 thì `HttpEndpoint` phải là `enabled`. Instance đang chạy không tự đổi theo; phải thay instance.

---

## 3. Tạo launch configuration từ một EC2 instance

**📘 Theo docs AWS**

Bạn cũng có lựa chọn tạo launch configuration dùng các thuộc tính từ một EC2 instance đang chạy.

Có khác biệt giữa tạo launch configuration từ đầu và tạo launch configuration từ một EC2 instance có sẵn. Khi tạo từ đầu, bạn chỉ định image ID, instance type, các tài nguyên tùy chọn (như thiết bị lưu trữ) và các thiết lập tùy chọn (như monitoring). Khi tạo từ một instance đang chạy, Amazon EC2 Auto Scaling suy ra thuộc tính cho launch configuration từ instance đã chỉ định. Thuộc tính cũng được suy ra từ block device mapping của AMI mà instance đã launch từ đó, **bỏ qua** mọi block device bổ sung được thêm sau khi launch.

Khi tạo launch configuration bằng một instance đang chạy, bạn có thể override các thuộc tính sau bằng cách chỉ định chúng trong cùng request: AMI, block device, key pair, instance profile, instance type, kernel, instance monitoring, placement tenancy, ramdisk, security group, Spot (max) price, user data, instance có địa chỉ IP public hay không, và instance có EBS-optimized hay không.

> **Lưu ý**
> Nếu instance đã chỉ định có các thuộc tính mà launch configuration hiện chưa hỗ trợ, các instance do Auto Scaling group launch có thể không giống hệt EC2 instance gốc.

> **Quan trọng**
> AMI dùng để launch instance đã chỉ định phải vẫn còn tồn tại.

### 3.1 Tạo launch configuration từ EC2 instance (AWS CLI)

**📘 Theo docs AWS**

Dùng lệnh [create-launch-configuration](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/create-launch-configuration.html) sau để tạo launch configuration từ một instance, dùng cùng thuộc tính với instance. Mọi block device thêm sau khi launch đều bị bỏ qua.

```
aws autoscaling create-launch-configuration --launch-configuration-name my-lc-from-instance --instance-id i-a8e09d9c
```

Bạn có thể dùng lệnh [describe-launch-configurations](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/describe-launch-configurations.html) sau để mô tả launch configuration và kiểm tra thuộc tính của nó khớp với instance.

```
aws autoscaling describe-launch-configurations --launch-configuration-names my-lc-from-instance
```

Sau đây là response ví dụ.

```json
{
    "LaunchConfigurations": [
        {
            "UserData": null,
            "EbsOptimized": false,
            "LaunchConfigurationARN": "arn",
            "InstanceMonitoring": {
                "Enabled": false
            },
            "ImageId": "ami-05355a6c",
            "CreatedTime": "2014-12-29T16:14:50.382Z",
            "BlockDeviceMappings": [],
            "KeyName": "my-key-pair",
            "SecurityGroups": [
                "sg-8422d1eb"
            ],
            "LaunchConfigurationName": "my-lc-from-instance",
            "KernelId": "null",
            "RamdiskId": null,
            "InstanceType": "t1.micro",
            "AssociatePublicIpAddress": true
        }
    ]
}
```

### 3.2 Tạo launch configuration từ instance và override block device (AWS CLI)

**📘 Theo docs AWS**

Mặc định, Amazon EC2 Auto Scaling dùng thuộc tính từ EC2 instance bạn chỉ định để tạo launch configuration. Tuy nhiên, block device đến từ AMI dùng để launch instance, **không phải** từ instance. Để thêm block device vào launch configuration, override block device mapping cho launch configuration.

Dùng lệnh [create-launch-configuration](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/create-launch-configuration.html) sau để tạo launch configuration dùng một EC2 instance nhưng với block device mapping tùy chỉnh.

```
aws autoscaling create-launch-configuration --launch-configuration-name my-lc-from-instance-bdm --instance-id i-a8e09d9c \
  --block-device-mappings "[{\"DeviceName\":\"/dev/sda1\",\"Ebs\":{\"SnapshotId\":\"snap-3decf207\"}},{\"DeviceName\":\"/dev/sdf\",\"Ebs\":{\"SnapshotId\":\"snap-eed6ac86\"}}]"
```

Dùng lệnh [describe-launch-configurations](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/describe-launch-configurations.html) sau để mô tả launch configuration và kiểm tra nó dùng block device mapping tùy chỉnh của bạn.

```
aws autoscaling describe-launch-configurations --launch-configuration-names my-lc-from-instance-bdm
```

Response ví dụ sau mô tả launch configuration.

```json
{
    "LaunchConfigurations": [
        {
            "UserData": null,
            "EbsOptimized": false,
            "LaunchConfigurationARN": "arn",
            "InstanceMonitoring": {
                "Enabled": false
            },
            "ImageId": "ami-c49c0dac",
            "CreatedTime": "2015-01-07T14:51:26.065Z",
            "BlockDeviceMappings": [
                {
                    "DeviceName": "/dev/sda1",
                    "Ebs": {
                        "SnapshotId": "snap-3decf207"
                    }
                },
                {
                    "DeviceName": "/dev/sdf",
                    "Ebs": {
                        "SnapshotId": "snap-eed6ac86"
                    }
                }
            ],
            "KeyName": "my-key-pair",
            "SecurityGroups": [
                "sg-8637d3e3"
            ],
            "LaunchConfigurationName": "my-lc-from-instance-bdm",
            "KernelId": null,
            "RamdiskId": null,
            "InstanceType": "t1.micro",
            "AssociatePublicIpAddress": true
        }
    ]
}
```

### 3.3 Tạo launch configuration và override instance type (AWS CLI)

**📘 Theo docs AWS**

Mặc định, Amazon EC2 Auto Scaling dùng thuộc tính từ EC2 instance bạn chỉ định để tạo launch configuration. Tùy yêu cầu, bạn có thể muốn override thuộc tính từ instance và dùng giá trị bạn cần. Ví dụ, bạn có thể override instance type.

Dùng lệnh [create-launch-configuration](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/create-launch-configuration.html) sau để tạo launch configuration dùng một EC2 instance nhưng với instance type khác (ví dụ `t2.medium`) so với instance (ví dụ `t2.micro`).

```
aws autoscaling create-launch-configuration --launch-configuration-name my-lc-from-instance-changetype \
  --instance-id i-a8e09d9c --instance-type t2.medium
```

Dùng lệnh [describe-launch-configurations](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/describe-launch-configurations.html) sau để mô tả launch configuration và kiểm tra instance type đã được override.

```
aws autoscaling describe-launch-configurations --launch-configuration-names my-lc-from-instance-changetype
```

Response ví dụ sau mô tả launch configuration.

```json
{
    "LaunchConfigurations": [
        {
            "UserData": null,
            "EbsOptimized": false,
            "LaunchConfigurationARN": "arn",
            "InstanceMonitoring": {
                "Enabled": false
            },
            "ImageId": "ami-05355a6c",
            "CreatedTime": "2014-12-29T16:14:50.382Z",
            "BlockDeviceMappings": [],
            "KeyName": "my-key-pair",
            "SecurityGroups": [
                "sg-8422d1eb"
            ],
            "LaunchConfigurationName": "my-lc-from-instance-changetype",
            "KernelId": "null",
            "RamdiskId": null,
            "InstanceType": "t2.medium",
            "AssociatePublicIpAddress": true
        }
    ]
}
```

**💡 Giải thích thêm**

| Ví dụ | Tham số thêm vào `--instance-id` | Kết quả |
|---|---|---|
| 3.1 | (không) | Giống instance; block device lấy từ AMI, bỏ block device thêm sau launch |
| 3.2 | `--block-device-mappings` | Dùng block device mapping tùy chỉnh |
| 3.3 | `--instance-type t2.medium` | `InstanceType` đổi thành `t2.medium` |

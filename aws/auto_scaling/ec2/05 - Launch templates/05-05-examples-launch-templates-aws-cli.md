# Examples for creating and managing launch templates with the AWS CLI

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Examples for creating and managing launch templates with the AWS CLI**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/examples-launch-templates-aws-cli.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Lệnh CLI và tên field JSON giữ nguyên; code block giữ nguyên (các giá trị như `my-template-for-auto-scaling`, `ami-04d5cc9b88example` là placeholder để bạn thay).
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [05-00-launch-templates.md](05-00-launch-templates.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Ví dụ sử dụng](#1-ví-dụ-sử-dụng)
2. [Tạo launch template cơ bản](#2-tạo-launch-template-cơ-bản)
3. [Chỉ định tag để gắn cho instance lúc launch](#3-chỉ-định-tag-để-gắn-cho-instance-lúc-launch)
4. [Chỉ định IAM role truyền cho instance](#4-chỉ-định-iam-role-truyền-cho-instance)
5. [Gán địa chỉ IP public](#5-gán-địa-chỉ-ip-public)
6. [Chỉ định user data script cấu hình instance lúc launch](#6-chỉ-định-user-data-script-cấu-hình-instance-lúc-launch)
7. [Chỉ định block device mapping](#7-chỉ-định-block-device-mapping)
8. [Chỉ định Dedicated Host để mang license phần mềm từ nhà cung cấp bên ngoài](#8-chỉ-định-dedicated-host-để-mang-license-phần-mềm-từ-nhà-cung-cấp-bên-ngoài)
9. [Chỉ định một network interface có sẵn](#9-chỉ-định-một-network-interface-có-sẵn)
10. [Tạo nhiều network interface](#10-tạo-nhiều-network-interface)
11. [Quản lý launch template](#11-quản-lý-launch-template)
12. [Cập nhật Auto Scaling group để dùng launch template](#12-cập-nhật-auto-scaling-group-để-dùng-launch-template)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể tạo và quản lý launch template qua AWS Management Console, AWS Command Line Interface (AWS CLI) hoặc SDK. Phần này đưa ra các ví dụ tạo và quản lý launch template cho Amazon EC2 Auto Scaling từ AWS CLI.

---

## 1. Ví dụ sử dụng

**📘 Theo docs AWS**

```json
{
    "LaunchTemplateName": "my-template-for-auto-scaling",
    "VersionDescription": "test description",
    "LaunchTemplateData": {
        "ImageId": "ami-04d5cc9b88example",
        "InstanceType": "t2.micro",
        "SecurityGroupIds": [
            "sg-903004f88example"
        ], 
        "KeyName": "MyKeyPair",
        "Monitoring": {
            "Enabled": true
        },
        "Placement": {
            "Tenancy": "dedicated"
        },
        "CreditSpecification": {
            "CpuCredits": "unlimited"
        },
        "MetadataOptions": {
            "HttpTokens": "required",
            "HttpPutResponseHopLimit": 1,
            "HttpEndpoint": "enabled"
        }
    }
}
```

---

## 2. Tạo launch template cơ bản

**📘 Theo docs AWS**

Để tạo launch template cơ bản, dùng lệnh [create-launch-template](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/ec2/create-launch-template.html) như sau, với các chỉnh sửa:

- Thay `ami-04d5cc9b88example` bằng ID của AMI dùng để launch instance.
- Thay `t2.micro` bằng một instance type tương thích với AMI bạn đã chỉ định.

Ví dụ này tạo một launch template tên là `my-template-for-auto-scaling`. Nếu instance tạo bởi launch template này được launch vào default VPC, mặc định chúng nhận địa chỉ IP public. Nếu instance được launch vào nondefault VPC, mặc định chúng không nhận địa chỉ IP public.

```
aws ec2 create-launch-template --launch-template-name my-template-for-auto-scaling --version-description version1 \
  --launch-template-data '{"ImageId":"ami-04d5cc9b88example","InstanceType":"t2.micro"}'
```

Để biết thêm về việc đặt dấu nháy cho tham số định dạng JSON, xem [Using quotation marks with strings in the AWS CLI](https://docs.aws.amazon.com/cli/latest/userguide/cli-usage-parameters-quoting-strings.html) trong *AWS Command Line Interface User Guide*.

Hoặc, bạn có thể chỉ định các tham số định dạng JSON trong một file cấu hình.

Ví dụ sau tạo một launch template cơ bản, tham chiếu tới file cấu hình để lấy giá trị tham số cho launch template.

```
aws ec2 create-launch-template --launch-template-name my-template-for-auto-scaling --version-description version1 \
  --launch-template-data file://config.json
```

Nội dung của `config.json`:

```json
{ 
    "ImageId":"ami-04d5cc9b88example",
    "InstanceType":"t2.micro"
}
```

---

## 3. Chỉ định tag để gắn cho instance lúc launch

**📘 Theo docs AWS**

Ví dụ sau thêm một tag (ví dụ `purpose=webserver`) cho instance lúc launch.

```
aws ec2 create-launch-template --launch-template-name my-template-for-auto-scaling --version-description version1 \
  --launch-template-data '{"TagSpecifications":[{"ResourceType":"instance","Tags":[{"Key":"purpose","Value":"webserver"}]}],"ImageId":"ami-04d5cc9b88example","InstanceType":"t2.micro"}'
```

> **Lưu ý**
> Nếu bạn chỉ định tag cho instance trong launch template và sau đó chọn propagate tag của Auto Scaling group xuống instance, tất cả tag sẽ được gộp lại. Nếu cùng một tag key được chỉ định ở cả launch template lẫn Auto Scaling group, thì giá trị tag của group được ưu tiên.

---

## 4. Chỉ định IAM role truyền cho instance

**📘 Theo docs AWS**

Ví dụ sau chỉ định tên của instance profile gắn với IAM role để truyền cho instance lúc launch. Để biết thêm, xem [IAM role for applications that run on Amazon EC2 instances](../12%20-%20Security/12-04-08-us-iam-role.md).

```
aws ec2 create-launch-template --launch-template-name my-template-for-auto-scaling --version-description version1 \
--launch-template-data '{"IamInstanceProfile":{"Name":"my-instance-profile"},"ImageId":"ami-04d5cc9b88example","InstanceType":"t2.micro"}'
```

---

## 5. Gán địa chỉ IP public

**📘 Theo docs AWS**

Ví dụ [create-launch-template](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/ec2/create-launch-template.html) sau cấu hình launch template gán địa chỉ public cho instance được launch vào nondefault VPC.

> **Lưu ý**
> Khi chỉ định network interface, hãy chỉ định giá trị cho `Groups` tương ứng với các security group của VPC mà Auto Scaling group sẽ launch instance vào. Chỉ định các VPC subnet như property của Auto Scaling group.

```
aws ec2 create-launch-template --launch-template-name my-template-for-auto-scaling --version-description version1 \
  --launch-template-data '{"NetworkInterfaces":[{"DeviceIndex":0,"AssociatePublicIpAddress":true,"Groups":["sg-903004f88example"],"DeleteOnTermination":true}],"ImageId":"ami-04d5cc9b88example","InstanceType":"t2.micro"}'
```

---

## 6. Chỉ định user data script cấu hình instance lúc launch

**📘 Theo docs AWS**

Ví dụ sau chỉ định một user data script dưới dạng chuỗi mã hóa base64 để cấu hình instance lúc launch. Lệnh [create-launch-template](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/ec2/create-launch-template.html) yêu cầu user data đã mã hóa base64.

```
aws ec2 create-launch-template --launch-template-name my-template-for-auto-scaling --version-description version1 \
--launch-template-data '{"UserData":"IyEvYmluL2Jhc...","ImageId":"ami-04d5cc9b88example","InstanceType":"t2.micro"}'
```

---

## 7. Chỉ định block device mapping

**📘 Theo docs AWS**

Ví dụ [create-launch-template](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/ec2/create-launch-template.html) sau tạo một launch template có block device mapping: một EBS volume 22 gigabyte ánh xạ tới `/dev/xvdcz`. Volume `/dev/xvdcz` dùng loại volume General Purpose SSD (gp2) và bị xóa khi terminate instance mà nó được attach.

```
aws ec2 create-launch-template --launch-template-name my-template-for-auto-scaling --version-description version1 \
  --launch-template-data '{"BlockDeviceMappings":[{"DeviceName":"/dev/xvdcz","Ebs":{"VolumeSize":22,"VolumeType":"gp2","DeleteOnTermination":true}}],"ImageId":"ami-04d5cc9b88example","InstanceType":"t2.micro"}'
```

---

## 8. Chỉ định Dedicated Host để mang license phần mềm từ nhà cung cấp bên ngoài

**📘 Theo docs AWS**

Nếu bạn chỉ định tenancy *host*, bạn có thể chỉ định một host resource group và một license configuration của License Manager để mang các license phần mềm đủ điều kiện từ nhà cung cấp bên ngoài. Sau đó, bạn có thể dùng license trên EC2 instance bằng lệnh [create-launch-template](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/ec2/create-launch-template.html) sau.

```
aws ec2 create-launch-template --launch-template-name my-template-for-auto-scaling --version-description version1 \
  --launch-template-data '{"Placement":{"Tenancy":"host","HostResourceGroupArn":"arn"},"LicenseSpecifications":[{"LicenseConfigurationArn":"arn"}],"ImageId":"ami-04d5cc9b88example","InstanceType":"t2.micro"}'
```

---

## 9. Chỉ định một network interface có sẵn

**📘 Theo docs AWS**

Ví dụ [create-launch-template](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/ec2/create-launch-template.html) sau cấu hình network interface chính dùng một network interface có sẵn.

```
aws ec2 create-launch-template --launch-template-name my-template-for-auto-scaling --version-description version1 \
  --launch-template-data '{"NetworkInterfaces":[{"DeviceIndex":0,"NetworkInterfaceId":"eni-b9a5ac93","DeleteOnTermination":false}],"ImageId":"ami-04d5cc9b88example","InstanceType":"t2.micro"}'
```

---

## 10. Tạo nhiều network interface

**📘 Theo docs AWS**

Ví dụ [create-launch-template](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/ec2/create-launch-template.html) sau thêm một network interface phụ. Network interface chính có device index là 0, và network interface phụ có device index là 1.

```
aws ec2 create-launch-template --launch-template-name my-template-for-auto-scaling --version-description version1 \
  --launch-template-data '{"NetworkInterfaces":[{"DeviceIndex":0,"Groups":["sg-903004f88example"],"DeleteOnTermination":true},{"DeviceIndex":1,"Groups":["sg-903004f88example"],"DeleteOnTermination":true}],"ImageId":"ami-04d5cc9b88example","InstanceType":"t2.micro"}'
```

Nếu bạn dùng instance type hỗ trợ nhiều network card và Elastic Fabric Adapter (EFA), bạn có thể thêm interface phụ vào network card phụ và bật EFA bằng lệnh [create-launch-template](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/ec2/create-launch-template.html) sau. Để biết thêm, xem [Add an EFA to a launch template](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/create-efa.html#efa-launch-template) trong *Amazon EC2 User Guide*.

```
aws ec2 create-launch-template --launch-template-name my-template-for-auto-scaling --version-description version1 \
  --launch-template-data '{"NetworkInterfaces":[{"NetworkCardIndex":0,"DeviceIndex":0,"Groups":["sg-7c2270198example"],"InterfaceType":"efa","DeleteOnTermination":true},{"NetworkCardIndex":1,"DeviceIndex":1,"Groups":["sg-7c2270198example"],"InterfaceType":"efa","DeleteOnTermination":true}],"ImageId":"ami-09d95fab7fexample","InstanceType":"p4d.24xlarge"}'
```

> **Cảnh báo**
> Instance type p4d.24xlarge tốn chi phí cao hơn các ví dụ khác trong phần này. Để biết thêm về giá của instance P4d, xem [Amazon EC2 P4d Instances pricing](https://aws.amazon.com/ec2/instance-types/p4/).

> **Lưu ý**
> Attach nhiều network interface từ cùng một subnet vào một instance có thể gây ra định tuyến bất đối xứng (asymmetric routing), đặc biệt trên các instance dùng biến thể Linux không phải Amazon Linux. Nếu bạn cần kiểu cấu hình này, bạn phải cấu hình network interface phụ bên trong hệ điều hành. Ví dụ, xem [How can I make my secondary network interface work in my Ubuntu EC2 instance?](https://repost.aws/knowledge-center/ec2-ubuntu-secondary-network-interface) trong AWS Knowledge Center.

**💡 Giải thích thêm**

Các ví dụ 2–10 dùng cùng một lệnh `aws ec2 create-launch-template`; chỉ khác phần `--launch-template-data`:

| Mục | Field thêm vào `LaunchTemplateData` |
|---|---|
| 2. Cơ bản | `ImageId`, `InstanceType` |
| 3. Tag | `TagSpecifications` |
| 4. IAM role | `IamInstanceProfile.Name` |
| 5. IP public | `NetworkInterfaces[].AssociatePublicIpAddress` (+ `Groups`) |
| 6. User data | `UserData` (chuỗi base64) |
| 7. Block device | `BlockDeviceMappings` |
| 8. Dedicated Host | `Placement.Tenancy = host`, `HostResourceGroupArn`, `LicenseSpecifications` |
| 9. ENI có sẵn | `NetworkInterfaces[].NetworkInterfaceId` |
| 10. Nhiều ENI / EFA | Nhiều phần tử `NetworkInterfaces` với `DeviceIndex` 0, 1 (+ `NetworkCardIndex`, `InterfaceType: efa`) |

---

## 11. Quản lý launch template

**📘 Theo docs AWS**

AWS CLI có một số lệnh khác giúp bạn quản lý launch template.

### 11.1 Liệt kê và mô tả launch template

**📘 Theo docs AWS**

Bạn có thể dùng hai lệnh AWS CLI để lấy thông tin về launch template: [describe-launch-templates](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/ec2/describe-launch-templates.html) và [describe-launch-template-versions](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/ec2/describe-launch-template-versions.html).

Lệnh [describe-launch-templates](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/ec2/describe-launch-templates.html) cho phép bạn lấy danh sách mọi launch template bạn đã tạo. Bạn có thể dùng tùy chọn để lọc kết quả theo tên launch template, thời gian tạo, tag key, hoặc tổ hợp tag key-value. Lệnh này trả về thông tin tóm tắt về các launch template, gồm định danh launch template, version mới nhất (latest) và version mặc định (default).

Ví dụ sau đưa ra tóm tắt của launch template đã chỉ định.

```
aws ec2 describe-launch-templates --launch-template-names my-template-for-auto-scaling
```

Sau đây là response ví dụ.

```json
{
    "LaunchTemplates": [
        {
            "LaunchTemplateId": "lt-068f72b729example",
            "LaunchTemplateName": "my-template-for-auto-scaling",
            "CreateTime": "2020-02-28T19:52:27.000Z",
            "CreatedBy": "arn:aws:iam::123456789012:user/Bob",
            "DefaultVersionNumber": 1,
            "LatestVersionNumber": 1
        }
    ]
}
```

Nếu bạn không dùng tùy chọn `--launch-template-names` để giới hạn output về một launch template, thông tin của tất cả launch template sẽ được trả về.

Lệnh [describe-launch-template-versions](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/ec2/describe-launch-template-versions.html) sau cung cấp thông tin mô tả các version của launch template đã chỉ định.

```
aws ec2 describe-launch-template-versions --launch-template-id lt-068f72b729example
```

Sau đây là response ví dụ.

```json
{
    "LaunchTemplateVersions": [
        {
            "VersionDescription": "version1",
            "LaunchTemplateId": "lt-068f72b729example",
            "LaunchTemplateName": "my-template-for-auto-scaling",
            "VersionNumber": 1,
            "CreatedBy": "arn:aws:iam::123456789012:user/Bob",
            "LaunchTemplateData": {
                "TagSpecifications": [
                    {
                        "ResourceType": "instance",
                        "Tags": [
                            {
                                "Key": "purpose",
                                "Value": "webserver"
                            }
                        ]
                    }
                ],
                "ImageId": "ami-04d5cc9b88example",
                "InstanceType": "t2.micro",
                "NetworkInterfaces": [
                    {
                        "DeviceIndex": 0,
                        "DeleteOnTermination": true,
                        "Groups": [
                            "sg-903004f88example"
                        ],
                        "AssociatePublicIpAddress": true
                    }
                ]
            },
            "DefaultVersion": true,
            "CreateTime": "2020-02-28T19:52:27.000Z"
        }
    ]
}
```

### 11.2 Tạo version cho launch template

**📘 Theo docs AWS**

Lệnh [create-launch-template-version](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/ec2/create-launch-template-version.html) sau tạo một version launch template mới dựa trên version 1 của launch template và chỉ định một AMI ID khác.

```
aws ec2 create-launch-template-version --launch-template-id lt-068f72b729example --version-description version2 \
  --source-version 1 --launch-template-data "ImageId=ami-c998b6b2example"
```

Để đặt version mặc định của launch template, dùng lệnh [modify-launch-template](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/ec2/modify-launch-template.html).

### 11.3 Xóa một version của launch template

**📘 Theo docs AWS**

Lệnh [delete-launch-template-versions](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/ec2/delete-launch-template-versions.html) sau xóa version launch template đã chỉ định.

```
aws ec2 delete-launch-template-versions --launch-template-id lt-068f72b729example --versions 1
```

### 11.4 Xóa launch template

**📘 Theo docs AWS**

Nếu không còn cần một launch template, bạn có thể xóa nó bằng lệnh [delete-launch-template](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/ec2/delete-launch-template.html) sau. Xóa launch template sẽ xóa **tất cả version** của nó.

```
aws ec2 delete-launch-template --launch-template-id lt-068f72b729example
```

**💡 Giải thích thêm**

| Việc | Lệnh |
|---|---|
| Tóm tắt launch template (ID, default/latest version) | `describe-launch-templates` |
| Chi tiết từng version | `describe-launch-template-versions` |
| Tạo version mới từ version cũ | `create-launch-template-version --source-version …` |
| Đặt version mặc định | `modify-launch-template` |
| Xóa một version | `delete-launch-template-versions` |
| Xóa cả launch template (mọi version) | `delete-launch-template` |

---

## 12. Cập nhật Auto Scaling group để dùng launch template

**📘 Theo docs AWS**

Bạn có thể dùng lệnh [update-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/update-auto-scaling-group.html) để thêm launch template vào một Auto Scaling group có sẵn.

### 12.1 Cập nhật Auto Scaling group dùng version mới nhất của launch template

**📘 Theo docs AWS**

Lệnh [update-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/update-auto-scaling-group.html) sau cập nhật Auto Scaling group đã chỉ định để dùng version mới nhất của launch template đã chỉ định.

```
aws autoscaling update-auto-scaling-group --auto-scaling-group-name my-asg \
  --launch-template LaunchTemplateId=lt-068f72b729example,Version='$Latest'
```

### 12.2 Cập nhật Auto Scaling group dùng một version cụ thể của launch template

**📘 Theo docs AWS**

Lệnh [update-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/update-auto-scaling-group.html) sau cập nhật Auto Scaling group đã chỉ định để dùng một version cụ thể của launch template đã chỉ định.

```
aws autoscaling update-auto-scaling-group --auto-scaling-group-name my-asg \
  --launch-template LaunchTemplateName=my-template-for-auto-scaling,Version='2'
```

**💡 Giải thích thêm**

| `Version=` | Ý nghĩa |
|---|---|
| `'$Latest'` | Luôn dùng version mới nhất |
| `'2'` | Cố định một version cụ thể |

Launch template có thể được chỉ định bằng `LaunchTemplateId` hoặc `LaunchTemplateName`, như hai ví dụ trên.

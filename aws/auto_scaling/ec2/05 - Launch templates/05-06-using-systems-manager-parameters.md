# Use AWS Systems Manager parameters instead of AMI IDs in launch templates

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Use AWS Systems Manager parameters instead of AMI IDs in launch templates**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/using-systems-manager-parameters.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên nút trên console, lệnh CLI giữ nguyên tiếng Anh; code block giữ nguyên (placeholder như `my-template-for-auto-scaling`, `golden-ami` là chỗ bạn thay giá trị của mình).
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [05-00-launch-templates.md](05-00-launch-templates.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Tạo launch template chỉ định parameter cho AMI](#1-tạo-launch-template-chỉ-định-parameter-cho-ami)
   - [1.1 Console](#11-console)
   - [1.2 AWS CLI](#12-aws-cli)
2. [Kiểm tra launch template lấy đúng AMI ID](#2-kiểm-tra-launch-template-lấy-đúng-ami-id)
3. [Tài nguyên liên quan](#3-tài-nguyên-liên-quan)
4. [Giới hạn](#4-giới-hạn)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Phần này hướng dẫn cách tạo launch template chỉ định một **AWS Systems Manager parameter** tham chiếu tới ID của Amazon Machine Image (AMI). Bạn có thể dùng parameter lưu trong chính tài khoản AWS của bạn, parameter được share từ tài khoản AWS khác, hoặc public parameter cho public AMI do AWS duy trì.

Với Systems Manager parameter, bạn có thể cập nhật Auto Scaling group để dùng AMI ID mới **mà không cần** tạo launch template mới hay version mới của launch template mỗi lần AMI ID thay đổi. Các ID này có thể thay đổi thường xuyên, ví dụ khi AMI được cập nhật hệ điều hành hoặc phần mềm mới nhất.

Bạn có thể tạo, cập nhật hoặc xóa Systems Manager parameter của mình bằng [Parameter Store, một khả năng của AWS Systems Manager](https://docs.aws.amazon.com/systems-manager/latest/userguide/systems-manager-parameter-store.html). Bạn phải tạo Systems Manager parameter trước khi có thể dùng nó trong launch template. Để bắt đầu, tạo một parameter với kiểu dữ liệu `aws:ec2:image`, và nhập ID của một AMI làm giá trị. AMI ID có dạng `ami-<identifier>`, ví dụ `ami-123example456`. AMI ID đúng phụ thuộc vào instance type và AWS Region mà bạn launch Auto Scaling group.

Để biết thêm về việc tạo parameter hợp lệ cho AMI ID, xem [Creating Systems Manager parameters](https://docs.aws.amazon.com/systems-manager/latest/userguide/sysman-paramstore-su-create.html).

**💡 Giải thích thêm**

| Không dùng parameter | Dùng Systems Manager parameter |
|---|---|
| Launch template chứa trực tiếp `ami-…` | Launch template chứa `resolve:ssm:<tên parameter>` |
| AMI đổi → phải tạo launch template / version mới | AMI đổi → chỉ cập nhật giá trị parameter |

Parameter phải tạo trước, kiểu dữ liệu `aws:ec2:image`.

---

## 1. Tạo launch template chỉ định parameter cho AMI

**📘 Theo docs AWS**

Để tạo launch template chỉ định parameter cho AMI, dùng một trong các cách sau:

### 1.1 Console

**📘 Theo docs AWS**

**Để tạo launch template dùng AWS Systems Manager parameter**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
2. Trong navigation pane, chọn **Launch Templates**, rồi chọn **Create launch template**.
3. Ở **Launch template name**, nhập tên mô tả cho launch template.
4. Dưới **Application and OS Images (Amazon Machine Image)**, chọn **Browse more AMIs**.
5. Chọn nút mũi tên bên phải thanh tìm kiếm, rồi chọn **Specify custom value/Systems Manager parameter**.
6. Trong hộp thoại **Specify custom value or Systems Manager parameter**, làm như sau:
   1. Ở **AMI ID or Systems Manager parameter string**, nhập tên Systems Manager parameter theo một trong các định dạng sau:

      Để tham chiếu một public parameter:
      - **resolve:ssm:public-parameter**

      Để tham chiếu một parameter lưu trong cùng tài khoản:
      - **resolve:ssm:parameter-name**
      - **resolve:ssm:parameter-name:version-number**
      - **resolve:ssm:parameter-name:label**

      Để tham chiếu một parameter được share từ tài khoản AWS khác:
      - **resolve:ssm:parameter-ARN**
      - **resolve:ssm:parameter-ARN:version-number**
      - **resolve:ssm:parameter-ARN:label**

   2. Chọn **Save**.
7. Cấu hình các thiết lập launch template khác khi cần, rồi chọn **Create launch template**. Để biết thêm, xem [Create a launch template for an Auto Scaling group](05-01-create-launch-template.md).

### 1.2 AWS CLI

**📘 Theo docs AWS**

Để tạo launch template chỉ định một Systems Manager parameter, bạn có thể dùng một trong các lệnh ví dụ sau. Thay mỗi placeholder bằng thông tin của bạn.

**Ví dụ: Tạo launch template chỉ định một public parameter thuộc sở hữu của AWS**
Dùng cú pháp sau: `resolve:ssm:public-parameter`, trong đó `resolve:ssm` là tiền tố chuẩn và `public-parameter` là đường dẫn và tên của public parameter.

Trong ví dụ này, launch template dùng một public parameter do AWS cung cấp để launch instance dùng AMI Amazon Linux 2 mới nhất ở AWS Region được cấu hình cho profile của bạn.

```
aws ec2 create-launch-template --launch-template-name my-template-for-auto-scaling --version-description version1 \
  --launch-template-data file://config.json
```

Nội dung của `config.json`:

```json
{ 
    "ImageId":"resolve:ssm:/aws/service/ami-amazon-linux-latest/amzn2-ami-hvm-x86_64-gp2",
    "InstanceType":"t2.micro"
}
```

Sau đây là response ví dụ.

```json
{
    "LaunchTemplate": {
        "LaunchTemplateId": "lt-089c023a30example",
        "LaunchTemplateName": "my-template-for-auto-scaling",
        "CreateTime": "2022-12-28T19:52:27.000Z",
        "CreatedBy": "arn:aws:iam::123456789012:user/Bob",
        "DefaultVersionNumber": 1,
        "LatestVersionNumber": 1
    }
}
```

**Ví dụ: Tạo launch template chỉ định một parameter lưu trong cùng tài khoản**
Dùng cú pháp sau: `resolve:ssm:parameter-name`, trong đó `resolve:ssm` là tiền tố chuẩn và `parameter-name` là tên Systems Manager parameter.

Ví dụ sau tạo một launch template lấy AMI ID từ một Systems Manager parameter có sẵn tên là `golden-ami`.

```
aws ec2 create-launch-template --launch-template-name my-template-for-auto-scaling \
  --launch-template-data file://config.json
```

Nội dung của `config.json`:

```json
{ 
    "ImageId":"resolve:ssm:golden-ami",
    "InstanceType":"t2.micro"
}
```

Version mặc định của parameter, nếu không chỉ định, là version **mới nhất**.

Ví dụ sau tham chiếu một version cụ thể của parameter `golden-ami`. Ví dụ dùng version `3` của parameter `golden-ami`, nhưng bạn có thể dùng bất kỳ số version hợp lệ nào.

```json
{ 
    "ImageId":"resolve:ssm:golden-ami:3",
    "InstanceType":"t2.micro"
}
```

Ví dụ tương tự sau tham chiếu label `prod` của parameter, ánh xạ tới một version cụ thể của parameter `golden-ami`.

```json
{ 
    "ImageId":"resolve:ssm:golden-ami:prod",
    "InstanceType":"t2.micro"
}
```

Sau đây là output ví dụ.

```json
{
    "LaunchTemplate": {
        "LaunchTemplateId": "lt-068f72b724example",
        "LaunchTemplateName": "my-template-for-auto-scaling",
        "CreateTime": "2022-12-27T17:11:21.000Z",
        "CreatedBy": "arn:aws:iam::123456789012:user/Bob",
        "DefaultVersionNumber": 1,
        "LatestVersionNumber": 1
    }
}
```

**Ví dụ: Tạo launch template chỉ định một parameter được share từ tài khoản AWS khác**
Dùng cú pháp sau: `resolve:ssm:parameter-ARN`, trong đó `resolve:ssm` là tiền tố chuẩn và `parameter-ARN` là ARN của Systems Manager parameter.

Ví dụ sau tạo một launch template lấy AMI ID từ một Systems Manager parameter có sẵn với ARN là `arn:aws:ssm:us-east-2:123456789012:parameter/MyParameter`.

```
aws ec2 create-launch-template --launch-template-name my-template-for-auto-scaling --version-description version1 \
  --launch-template-data file://config.json
```

Nội dung của `config.json`:

```json
{ 
    "ImageId":"resolve:ssm:arn:aws:ssm:us-east-2:123456789012:parameter/MyParameter",
    "InstanceType":"t2.micro"
}
```

Version mặc định của parameter, nếu không chỉ định, là version mới nhất.

Ví dụ sau tham chiếu một version cụ thể của parameter `MyParameter`. Ví dụ dùng version `3` của parameter `MyParameter`, nhưng bạn có thể dùng bất kỳ số version hợp lệ nào.

```json
{ 
    "ImageId":"resolve:ssm:arn:aws:ssm:us-east-2:123456789012:parameter/MyParameter:3",
    "InstanceType":"t2.micro"
}
```

Ví dụ tương tự sau tham chiếu label `prod` của parameter, ánh xạ tới một version cụ thể của parameter `MyParameter`.

```json
{ 
    "ImageId":"resolve:ssm:arn:aws:ssm:us-east-2:123456789012:parameter/MyParameter:prod",
    "InstanceType":"t2.micro"
}
```

Sau đây là response ví dụ.

```json
{
    "LaunchTemplate": {
        "LaunchTemplateId": "lt-00f93d4588example",
        "LaunchTemplateName": "my-template-for-auto-scaling",
        "CreateTime": "2024-01-08T12:43:21.000Z",
        "CreatedBy": "arn:aws:iam::123456789012:user/Bob",
        "DefaultVersionNumber": 1,
        "LatestVersionNumber": 1
    }
}
```

---

Để chỉ định một parameter từ Parameter Store trong launch template, bạn phải có quyền `ssm:GetParameters` đối với parameter đó. Bất kỳ ai dùng launch template cũng cần quyền `ssm:GetParameters` để giá trị parameter được kiểm tra hợp lệ. Để biết thêm, xem [Restricting access to Systems Manager parameters using IAM policies](https://docs.aws.amazon.com/systems-manager/latest/userguide/sysman-paramstore-access.html) trong *AWS Systems Manager User Guide*.

**💡 Giải thích thêm**

Các dạng giá trị `ImageId` theo trang này:

| Nguồn parameter | Dạng | Chọn version |
|---|---|---|
| Public (AWS) | `resolve:ssm:/aws/service/...` | — |
| Cùng tài khoản | `resolve:ssm:golden-ami` | `:3` (số version) hoặc `:prod` (label); bỏ trống = mới nhất |
| Tài khoản khác (share) | `resolve:ssm:arn:aws:ssm:...:parameter/MyParameter` | như trên |

Cả người tạo lẫn người dùng launch template đều cần quyền `ssm:GetParameters`.

---

## 2. Kiểm tra launch template lấy đúng AMI ID

**📘 Theo docs AWS**

Dùng lệnh [describe-launch-template-versions](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/ec2/describe-launch-template-versions.html) kèm tùy chọn `--resolve-alias` để phân giải parameter thành AMI ID thực tế.

```
aws ec2 describe-launch-template-versions --launch-template-name my-template-for-auto-scaling \
   --versions 1 --resolve-alias
```

Ví dụ trả về AMI ID cho `ImageId`. Khi một instance được launch bằng launch template này, AMI ID được phân giải thành `ami-0ac394d6a3example`.

```json
{
    "LaunchTemplateVersions": [
        {
            "LaunchTemplateId": "lt-089c023a30example",
            "LaunchTemplateName": "my-template-for-auto-scaling",
            "VersionNumber": 1,
            "CreateTime": "2022-12-28T19:52:27.000Z",
            "CreatedBy": "arn:aws:iam::123456789012:user/Bob",
            "DefaultVersion": true,
            "LaunchTemplateData": {
                "ImageId": "ami-0ac394d6a3example",
                "InstanceType": "t2.micro",
            }
        }
    ]
}
```

---

## 3. Tài nguyên liên quan

**📘 Theo docs AWS**

Để biết thêm chi tiết về việc chỉ định Systems Manager parameter trong launch template, xem [Use a Systems Manager parameter instead of an AMI ID](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/create-launch-template.html#use-an-ssm-parameter-instead-of-an-ami-id) trong *Amazon EC2 User Guide*.

Để biết thêm về làm việc với Systems Manager parameter, xem các tài liệu tham khảo sau trong tài liệu Systems Manager.

- Để tạo version và label của parameter, xem [Working with parameter versions](https://docs.aws.amazon.com/systems-manager/latest/userguide/sysman-paramstore-versions.html) và [Working with parameter labels](https://docs.aws.amazon.com/systems-manager/latest/userguide/sysman-paramstore-labels.html).
- Để biết cách tra cứu các AMI public parameter được Amazon EC2 hỗ trợ, xem [Calling AMI public parameters](https://docs.aws.amazon.com/systems-manager/latest/userguide/parameter-store-public-parameters-ami.html).
- Để biết về việc share parameter với tài khoản AWS khác hoặc qua AWS Organizations, xem [Working with shared parameters](https://docs.aws.amazon.com/systems-manager/latest/userguide/parameter-store-shared-parameters.html).
- Để biết cách theo dõi xem parameter có được tạo thành công không, xem [Native parameter support for Amazon Machine Image IDs](https://docs.aws.amazon.com/systems-manager/latest/userguide/parameter-store-ec2-aliases.html).

---

## 4. Giới hạn

**📘 Theo docs AWS**

Khi làm việc với Systems Manager parameter, lưu ý các giới hạn sau:

- Amazon EC2 Auto Scaling **chỉ** hỗ trợ chỉ định AMI ID dưới dạng parameter.
- Không hỗ trợ tạo hoặc cập nhật [mixed instances group](../07%20-%20Auto%20Scaling%20groups/07-01-03-00-ec2-auto-scaling-mixed-instances-groups.md) dùng [attribute-based instance type selection](../07%20-%20Auto%20Scaling%20groups/07-01-03-03-create-mixed-instances-group-attribute-based-instance-type-selection.md) với launch template chỉ định Systems Manager parameter.
- Nếu Auto Scaling group dùng launch template chỉ định Systems Manager parameter, bạn sẽ không thể bắt đầu instance refresh với desired configuration hoặc dùng skip matching.
- Nếu Auto Scaling group dùng launch template chỉ định Systems Manager parameter, **warm pool không được hỗ trợ**.
- Ở mỗi lời gọi tạo hoặc cập nhật Auto Scaling group, Amazon EC2 Auto Scaling sẽ phân giải Systems Manager parameter trong launch template. Nếu bạn dùng advanced parameter hoặc giới hạn throughput cao hơn, các lời gọi thường xuyên tới Parameter Store (tức operation `GetParameters`) có thể làm tăng chi phí Systems Manager, vì phí được tính theo mỗi lần tương tác với API của Parameter Store. Để biết thêm, xem [AWS Systems Manager pricing](https://aws.amazon.com/systems-manager/pricing/).

**💡 Giải thích thêm**

Dùng Systems Manager parameter trong launch template thì **mất** những thứ sau, theo danh sách trên:

| Tính năng | Còn dùng được? |
|---|---|
| Mixed instances group + attribute-based instance type selection | Không |
| Instance refresh với desired configuration / skip matching | Không |
| Warm pool | Không |
| Parameter cho thứ khác ngoài AMI ID | Không |

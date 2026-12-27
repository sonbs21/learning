# Control Amazon EC2 launch template usage in Auto Scaling groups

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Control Amazon EC2 launch template usage in Auto Scaling groups**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/ec2-auto-scaling-launch-template-permissions.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *Launch template*, *launch configuration*, *instance profile*, *resource-level permission*, *dry run*, *service-linked role*, tên action, condition key và trường JSON giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [12-04-00-security-iam.md](12-04-00-security-iam.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Bắt buộc dùng launch template có tag cụ thể](#1-bắt-buộc-dùng-launch-template-có-tag-cụ-thể)
2. [Bắt buộc chỉ định launch template và số version](#2-bắt-buộc-chỉ-định-launch-template-và-số-version)
3. [Bắt buộc dùng instance metadata service version 2 (IMDSv2)](#3-bắt-buộc-dùng-instance-metadata-service-version-2-imdsv2)
4. [Giới hạn quyền truy cập tài nguyên Amazon EC2](#4-giới-hạn-quyền-truy-cập-tài-nguyên-amazon-ec2)
5. [Quyền cần để gắn tag cho instance và volume](#5-quyền-cần-để-gắn-tag-cho-instance-và-volume)
6. [Quyền bổ sung cho launch template](#6-quyền-bổ-sung-cho-launch-template)
7. [Kiểm tra quyền cho ec2:RunInstances và iam:PassRole](#7-kiểm-tra-quyền-cho-ec2runinstances-và-iampassrole)
8. [Tài nguyên liên quan](#8-tài-nguyên-liên-quan)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Amazon EC2 Auto Scaling hỗ trợ dùng Amazon EC2 launch template với Auto Scaling group. Chúng tôi khuyến nghị bạn cho phép user tạo Auto Scaling group từ launch template, vì như vậy họ dùng được các tính năng mới nhất của Amazon EC2 Auto Scaling và Amazon EC2. Ví dụ, user phải chỉ định launch template thì mới dùng được [mixed instances policy](https://docs.aws.amazon.com/autoscaling/ec2/APIReference/API_MixedInstancesPolicy.html).

Bạn có thể dùng policy `AmazonEC2FullAccess` để cho user toàn quyền làm việc với tài nguyên Amazon EC2 Auto Scaling, launch template và các tài nguyên EC2 khác trong account của họ. Hoặc bạn có thể tự tạo IAM policy tùy chỉnh để cấp cho user quyền chi tiết (fine-grained) khi làm việc với launch template, như trình bày trong trang này.

**Một policy mẫu bạn có thể chỉnh lại cho nhu cầu của mình**

Dưới đây là ví dụ một permissions policy cơ bản mà bạn có thể chỉnh lại cho nhu cầu của mình. Policy cấp quyền tạo, cập nhật và xóa mọi Auto Scaling group, nhưng chỉ khi group dùng tag `purpose=testing`. Sau đó nó cấp quyền cho mọi action `Describe`. Vì các action `Describe` không hỗ trợ resource-level permission, bạn phải chỉ định chúng trong một statement riêng, không có điều kiện.

IAM identity (user hoặc role) có policy này được phép tạo hoặc cập nhật Auto Scaling group bằng launch template, vì chúng cũng được cấp quyền dùng action `ec2:RunInstances`.

```json
{
    "Version":"2012-10-17",
    "Statement": [
          {
            "Effect": "Allow",
            "Action": [
                "autoscaling:CreateAutoScalingGroup",
                "autoscaling:UpdateAutoScalingGroup",
                "autoscaling:DeleteAutoScalingGroup"
            ],
            "Resource": "*",
            "Condition": {
                "StringEquals": { "autoscaling:ResourceTag/purpose": "testing" }
            }
         },
         {
            "Effect": "Allow",
            "Action": [
                "autoscaling:Describe*",
                "ec2:RunInstances"
            ],
            "Resource": "*"
        }
    ]
}
```

User tạo hoặc cập nhật Auto Scaling group có thể cần thêm một số quyền liên quan, ví dụ:

- **ec2:CreateTags** – Để gắn tag cho instance và volume khi tạo, user phải có quyền `ec2:CreateTags` trong IAM policy. Để biết thêm, xem [Quyền cần để gắn tag cho instance và volume](#5-quyền-cần-để-gắn-tag-cho-instance-và-volume).
- **iam:PassRole** – Để launch EC2 instance từ một launch template có chứa instance profile (một container chứa IAM role), user cũng phải có quyền `iam:PassRole` trong IAM policy. Để biết thêm và xem IAM policy mẫu, xem [IAM role for applications that run on Amazon EC2 instances](12-04-08-us-iam-role.md).
- **ssm:GetParameters** – Để launch EC2 instance từ một launch template dùng AWS Systems Manager parameter, user cũng phải có quyền `ssm:GetParameters` trong IAM policy. Để biết thêm, xem [Use AWS Systems Manager parameters instead of AMI IDs in launch templates](../05%20-%20Launch%20templates/05-06-using-systems-manager-parameters.md).

Các quyền này (cho những action sẽ được thực hiện khi launch instance) được kiểm tra khi user tương tác với Auto Scaling group. Để biết thêm, xem [Kiểm tra quyền cho `ec2:RunInstances` và `iam:PassRole`](#7-kiểm-tra-quyền-cho-ec2runinstances-và-iampassrole).

Các ví dụ dưới đây là những policy statement bạn có thể dùng để kiểm soát quyền dùng launch template của IAM user.

**💡 Giải thích thêm**

- Policy mẫu gồm hai statement: statement thứ nhất cho phép Create/Update/Delete Auto Scaling group nhưng có điều kiện tag `purpose=testing`; statement thứ hai cho `autoscaling:Describe*` và `ec2:RunInstances` mà không có điều kiện, vì `Describe` không hỗ trợ resource-level permission.
- Chỉ có quyền `autoscaling:*` là chưa đủ: tùy launch template chứa gì, user còn cần `ec2:CreateTags` (nếu template có tag), `iam:PassRole` (nếu template có instance profile) và `ssm:GetParameters` (nếu template dùng Systems Manager parameter).

---

## 1. Bắt buộc dùng launch template có tag cụ thể

**📘 Theo docs AWS**

Khi cấp quyền `ec2:RunInstances`, bạn có thể quy định rằng user chỉ được dùng launch template có tag cụ thể hoặc ID cụ thể, để giới hạn quyền khi launch instance bằng launch template. Bạn cũng có thể kiểm soát AMI và các tài nguyên khác mà bất kỳ ai dùng launch template được phép tham chiếu và sử dụng khi launch instance, bằng cách chỉ định thêm resource-level permission cho lời gọi `RunInstances`.

Ví dụ sau giới hạn quyền cho action `ec2:RunInstances` ở những launch template nằm trong Region được chỉ định và có tag `purpose=testing`. Nó cũng cho user quyền truy cập các tài nguyên được chỉ định trong launch template: AMI, instance type, volume, key pair, network interface và security group.

> **Ghi chú của người dịch:** trang AWS (cả bản HTML lẫn bản markdown) không kèm khối JSON cho ví dụ này, nên ở đây không có policy để dịch.

Để biết thêm về cách dùng policy dựa trên tag với launch template, xem [Control access to launch templates with IAM permissions](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/permissions-for-launch-templates.html) trong *Amazon EC2 User Guide*.

**💡 Giải thích thêm**

- Giới hạn ở đây đặt trên `ec2:RunInstances`, không phải trên action `autoscaling:*`: user chỉ launch được instance nếu launch template thỏa điều kiện tag/ID.
- Ngoài bản thân launch template, các tài nguyên mà template tham chiếu (AMI, volume, security group…) cũng phải được cho phép trong statement `RunInstances`.

---

## 2. Bắt buộc chỉ định launch template và số version

**📘 Theo docs AWS**

Bạn cũng có thể dùng IAM permission để bắt buộc phải chỉ định launch template và số version của launch template khi tạo hoặc cập nhật Auto Scaling group.

Ví dụ sau chỉ cho phép user tạo và cập nhật Auto Scaling group nếu có chỉ định launch template và số version của launch template. Nếu user có policy này bỏ trống số version để dùng version `$Latest` hoặc `$Default` của launch template, hoặc cố dùng launch configuration thay vì launch template, thì action sẽ thất bại.

```json
{
    "Version":"2012-10-17",
    "Statement": [
        {
            "Effect": "Allow",
            "Action": [
                "autoscaling:CreateAutoScalingGroup",
                "autoscaling:UpdateAutoScalingGroup"
            ],
            "Resource": "*",
            "Condition": {
                "Bool": { "autoscaling:LaunchTemplateVersionSpecified": "true" }
            }
        },
        {
            "Effect": "Deny",
            "Action": [
                "autoscaling:CreateAutoScalingGroup",
                "autoscaling:UpdateAutoScalingGroup"
            ],
            "Resource": "*",
            "Condition": {
                "Null": { "autoscaling:LaunchConfigurationName": "false" }
            }
        }
    ]
}
```

**💡 Giải thích thêm**

- Statement `Allow` dùng condition key `autoscaling:LaunchTemplateVersionSpecified` = `true`: chỉ cho phép khi request có số version cụ thể.
- Statement `Deny` dùng `Null` trên `autoscaling:LaunchConfigurationName` = `false`, tức là: nếu request **có** tên launch configuration thì bị từ chối.

---

## 3. Bắt buộc dùng instance metadata service version 2 (IMDSv2)

**📘 Theo docs AWS**

Để tăng bảo mật, bạn có thể đặt quyền cho user sao cho họ bắt buộc phải dùng launch template yêu cầu IMDSv2. Để biết thêm, xem [Configuring the instance metadata service](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/configuring-instance-metadata-service.html) trong *Amazon EC2 User Guide*.

Ví dụ sau quy định rằng user không được gọi action `ec2:RunInstances` trừ khi instance cũng được bật yêu cầu dùng IMDSv2 (thể hiện bằng `"ec2:MetadataHttpTokens":"required"`).

```json
{
    "Version":"2012-10-17",
    "Statement": [
        {
            "Sid": "RequireImdsV2",
            "Effect": "Deny",
            "Action": "ec2:RunInstances",
            "Resource": "arn:aws:ec2:*:*:instance/*",
            "Condition": {
                "StringNotEquals": { "ec2:MetadataHttpTokens": "required" }
            }
        }
    ]
}
```

> **Mẹo**
> Để buộc các Auto Scaling instance thay thế được launch bằng launch template mới hoặc version mới của launch template có cấu hình instance metadata options, bạn có thể bắt đầu một instance refresh. Để biết thêm, xem [Update Auto Scaling instances](../07%20-%20Auto%20Scaling%20groups/07-04-update-auto-scaling-group.md#1-update-auto-scaling-instances).

**💡 Giải thích thêm**

- Đây là statement `Deny`: mọi lời gọi `ec2:RunInstances` tạo instance mà `ec2:MetadataHttpTokens` khác `required` đều bị chặn.
- Policy chỉ áp dụng cho lần launch mới; instance đang chạy muốn đổi sang template mới thì dùng instance refresh như mẹo ở trên.

---

## 4. Giới hạn quyền truy cập tài nguyên Amazon EC2

**📘 Theo docs AWS**

Các ví dụ sau cho thấy cách dùng resource-level permission và tài nguyên có tag để giới hạn quyền truy cập tài nguyên Amazon EC2.

**Ví dụ 1: Giới hạn việc launch Amazon EC2 instance vào tài nguyên và instance type cụ thể**

Ví dụ sau kiểm soát cấu hình của instance mà user có thể launch, bằng cách giới hạn quyền truy cập tài nguyên Amazon EC2. Để chỉ định resource-level permission cho các tài nguyên được chỉ định trong launch template, bạn phải đưa các tài nguyên đó vào statement của action `RunInstances`.

Trong ví dụ này có hai statement:

- Statement thứ nhất yêu cầu user launch instance vào một subnet cụ thể (`subnet-1a2b3c4d`), dùng một security group cụ thể (`sg-903004f88example`) và một AMI cụ thể (`ami-04d5cc9b88example`). Nó cũng cho user quyền truy cập các tài nguyên được chỉ định trong launch template: network interface, key pair và volume.
- Statement thứ hai chỉ cho phép user launch instance bằng instance type `t2.micro` và `t2.small`, điều bạn có thể làm để kiểm soát chi phí.

  Tuy nhiên, lưu ý rằng hiện chưa có cách nào thật sự hiệu quả để ngăn hoàn toàn việc user có quyền launch instance bằng launch template launch các instance type khác. Lý do là instance type được chỉ định trong launch template có thể bị ghi đè để dùng các instance type được định nghĩa bằng attribute-based instance type selection.

> **Ghi chú của người dịch:** trang AWS (cả bản HTML lẫn bản markdown) không kèm khối JSON cho Ví dụ 1, nên ở đây chỉ có phần mô tả.

Để xem danh sách đầy đủ các resource-level permission bạn có thể dùng để kiểm soát cấu hình của instance mà user có thể launch, xem [Actions, resources, and condition keys for Amazon EC2](https://docs.aws.amazon.com/service-authorization/latest/reference/list_amazonec2.html) trong *Service Authorization Reference*.

**Ví dụ 2: Bắt buộc tag và giới hạn quyền truy cập tài nguyên khi launch Amazon EC2 instance**

Policy mẫu sau cho thấy cách dùng điều kiện trong identity-based policy để kiểm soát quyền truy cập tài nguyên Amazon EC2 dựa trên tag.

```json
{
    "Version":"2012-10-17",
    "Statement": [
        {
            "Sid": "InstanceTags",
            "Effect": "Allow",
            "Action": [
                "ec2:RunInstances"
            ],
            "Resource": [
                "arn:aws:ec2:us-east-1:555555555555:instance/*"
            ],
            "Condition": {
                "StringEquals": {
                    "aws:RequestTag/owner": "dev"
                }
            }
        },
        {
            "Sid": "InstanceBoundaries",
            "Effect": "Allow",
            "Action": [
                "ec2:RunInstances"
            ],
            "Resource": [
                "arn:aws:ec2:us-east-1::image/*",
                "arn:aws:ec2:us-east-1:555555555555:subnet/*",
                "arn:aws:ec2:us-east-1:555555555555:network-interface/*"
            ]
        },
        {
            "Sid": "InstanceResourceTags",
            "Effect": "Allow",
            "Action": [
                "ec2:RunInstances"
            ],
            "Resource": [
                "arn:aws:ec2:us-east-1:555555555555:key-pair/*",
                "arn:aws:ec2:us-east-1:555555555555:security-group/*",
                "arn:aws:ec2:us-east-1:555555555555:launch-template/*",
                "arn:aws:ec2:us-east-1:555555555555:volume/*"
            ],
            "Condition": {
                "StringEquals": {
                    "aws:ResourceTag/purpose": "testing"
                }
            }
        }
    ]
}
```

Trong ví dụ này có ba statement:

- Statement thứ nhất cho phép user launch instance trong Region được chỉ định chỉ khi request có dùng tag `owner=dev`.
- Statement thứ hai cho user quyền truy cập AMI, subnet và network interface trong Region được chỉ định.
- Statement thứ ba cho phép user launch instance trong Region được chỉ định với key pair, security group, launch template và volume có sẵn mang tag `purpose=testing`.

Để biết thêm, xem [Controlling access to AWS resources using tags](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_tags.html) trong *IAM User Guide*.

**💡 Giải thích thêm**

- Trong Ví dụ 2, ba statement đều cho cùng action `ec2:RunInstances` nhưng trên các loại tài nguyên khác nhau: `instance/*` cần tag trong **request** (`aws:RequestTag/owner`), còn key pair, security group, launch template, volume cần tag **đã có** trên tài nguyên (`aws:ResourceTag/purpose`).
- Giới hạn instance type (Ví dụ 1) không tuyệt đối, vì instance type trong launch template có thể bị ghi đè bằng attribute-based instance type selection.

---

## 5. Quyền cần để gắn tag cho instance và volume

**📘 Theo docs AWS**

Ví dụ sau cho phép user gắn tag cho instance và volume khi tạo. Policy này cần thiết nếu launch template có chỉ định tag. Để biết thêm, xem [Grant permission to tag resources during creation](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/supported-iam-actions-tagging.html) trong *Amazon EC2 User Guide*.

> **Ghi chú của người dịch:** trang AWS (cả bản HTML lẫn bản markdown) không kèm khối JSON cho ví dụ này.

---

## 6. Quyền bổ sung cho launch template

**📘 Theo docs AWS**

Bạn phải cấp cho user dùng console quyền cho các action `ec2:DescribeLaunchTemplates` và `ec2:DescribeLaunchTemplateVersions`. Không có các quyền này, dữ liệu launch template không tải được trong wizard tạo Auto Scaling group, và user không thể đi qua các bước của wizard để launch instance bằng launch template. Bạn có thể chỉ định các action bổ sung này trong phần tử `Action` của một IAM policy statement.

---

## 7. Kiểm tra quyền cho ec2:RunInstances và iam:PassRole

**📘 Theo docs AWS**

User có thể chỉ định version nào của launch template mà Auto Scaling group của họ dùng. Tùy theo quyền của họ, đó có thể là một version có số cụ thể, hoặc version `$Latest` hay `$Default` của launch template. Nếu là trường hợp sau, hãy đặc biệt cẩn thận. Việc này có thể vượt qua các quyền `ec2:RunInstances` và `iam:PassRole` mà bạn định giới hạn.

Phần này giải thích tình huống dùng version mới nhất hoặc version mặc định của launch template với Auto Scaling group.

Khi user gọi API `CreateAutoScalingGroup`, `UpdateAutoScalingGroup` hoặc `StartInstanceRefresh`, Amazon EC2 Auto Scaling kiểm tra quyền của họ với version của launch template đang là version mới nhất hoặc mặc định **tại thời điểm đó**, trước khi xử lý request. Việc này kiểm tra quyền cho những action sẽ được thực hiện khi launch instance, như action `ec2:RunInstances` và `iam:PassRole`. Để làm điều đó, chúng tôi phát ra một lời gọi dry run tới Amazon EC2 [RunInstances](https://docs.aws.amazon.com/AWSEC2/latest/APIReference/API_RunInstances.html) để kiểm tra xem user có đủ quyền cho action đó không, mà không thực sự gửi request. Khi có response trả về, Amazon EC2 Auto Scaling đọc nó. Nếu quyền của user không cho phép một action nào đó, Amazon EC2 Auto Scaling cho request thất bại và trả về cho user một lỗi chứa thông tin về quyền còn thiếu.

Sau khi bước kiểm tra ban đầu và request hoàn tất, mỗi khi launch instance, Amazon EC2 Auto Scaling launch chúng bằng version mới nhất hoặc mặc định, kể cả khi version đó đã thay đổi, và dùng quyền của [service-linked role](12-04-04-autoscaling-service-linked-role.md#2-quyền-được-cấp-bởi-service-linked-role) của nó. Điều này có nghĩa là một user đang dùng launch template có khả năng cập nhật template để truyền một IAM role cho instance, ngay cả khi họ không có quyền `iam:PassRole`.

Dùng condition key `autoscaling:LaunchTemplateVersionSpecified` nếu bạn muốn giới hạn ai được cấu hình group dùng version `$Latest` hoặc `$Default`. Việc này đảm bảo Auto Scaling group chỉ nhận một version có số cụ thể khi user gọi API `CreateAutoScalingGroup` và `UpdateAutoScalingGroup`. Để xem ví dụ cách thêm condition key này vào IAM policy, xem [Bắt buộc chỉ định launch template và số version](#2-bắt-buộc-chỉ-định-launch-template-và-số-version).

Với Auto Scaling group được cấu hình dùng version `$Latest` hoặc `$Default` của launch template, hãy cân nhắc giới hạn ai được tạo và quản lý version của launch template, bao gồm action `ec2:ModifyLaunchTemplate` cho phép user chỉ định version mặc định của launch template. Để biết thêm, xem [Control versioning permissions](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/permissions-for-launch-templates.html#permissions-for-launch-template-versions) trong *Amazon EC2 User Guide*.

**💡 Giải thích thêm**

- Quyền của user chỉ được kiểm tra **một lần**, lúc gọi `CreateAutoScalingGroup`, `UpdateAutoScalingGroup` hoặc `StartInstanceRefresh`, bằng một dry run `RunInstances` trên version `$Latest`/`$Default` lúc đó.
- Về sau, các lần launch dùng quyền của service-linked role, với nội dung version `$Latest`/`$Default` **hiện tại**. Nếu ai đó sửa template (ví dụ thêm instance profile), instance mới sẽ nhận thay đổi đó mà không cần quyền `iam:PassRole` của người sửa được kiểm tra lại.
- Hai cách chặn mà trang này nêu: bắt buộc số version cụ thể bằng `autoscaling:LaunchTemplateVersionSpecified`, và giới hạn ai được tạo version hoặc đổi version mặc định (`ec2:ModifyLaunchTemplate`).

---

## 8. Tài nguyên liên quan

**📘 Theo docs AWS**

Để tìm hiểu thêm về quyền xem, tạo và xóa launch template và các version của launch template, xem [Control access to launch templates with IAM permissions](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/permissions-for-launch-templates.html) trong *Amazon EC2 User Guide*.

Để biết thêm về các resource-level permission bạn có thể dùng để kiểm soát quyền truy cập lời gọi `RunInstances`, xem [Actions, resources, and condition keys for Amazon EC2](https://docs.aws.amazon.com/service-authorization/latest/reference/list_amazonec2.html) trong *Service Authorization Reference*.

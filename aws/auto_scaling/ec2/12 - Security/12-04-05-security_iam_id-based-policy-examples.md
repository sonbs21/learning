# Amazon EC2 Auto Scaling identity-based policy examples

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Amazon EC2 Auto Scaling identity-based policy examples**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/security_iam_id-based-policy-examples.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *Identity-based policy*, *condition key*, *condition operator*, *modifier*, *service-linked role*, tên action và trường JSON giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [12-04-00-security-iam.md](12-04-00-security-iam.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Kiểm soát kích thước Auto Scaling group có thể tạo](#1-kiểm-soát-kích-thước-auto-scaling-group-có-thể-tạo)
2. [Kiểm soát tag key và tag value được dùng](#2-kiểm-soát-tag-key-và-tag-value-được-dùng)
3. [Kiểm soát Auto Scaling group nào được xóa](#3-kiểm-soát-auto-scaling-group-nào-được-xóa)
4. [Kiểm soát scaling policy nào được xóa](#4-kiểm-soát-scaling-policy-nào-được-xóa)
5. [Kiểm soát quyền truy cập các action instance refresh](#5-kiểm-soát-quyền-truy-cập-các-action-instance-refresh)
6. [Tạo service-linked role](#6-tạo-service-linked-role)
7. [Kiểm soát service-linked role nào được truyền (dùng PassRole)](#7-kiểm-soát-service-linked-role-nào-được-truyền-dùng-passrole)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Mặc định, một user hoàn toàn mới trong AWS account của bạn không có quyền làm bất cứ điều gì. Một IAM administrator phải tạo và gán IAM policy cấp cho một IAM identity (như user hoặc role) quyền thực hiện các API action của Amazon EC2 Auto Scaling.

Để học cách tạo IAM policy bằng các tài liệu JSON policy mẫu này, xem [Creating policies on the JSON tab](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies_create.html#access_policies_create-json-editor) trong *IAM User Guide*.

Sau đây là ví dụ một permission policy.

```json
{
   "Version":"2012-10-17",
   "Statement": [{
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
      "Action": "autoscaling:Describe*",
      "Resource": "*"
   }]
}
```

Policy mẫu này cấp quyền tạo, cập nhật và xóa Auto Scaling group, nhưng chỉ khi group dùng tag `purpose=testing`. Vì các action `Describe` không hỗ trợ resource-level permission, bạn phải chỉ định chúng trong một statement riêng không có điều kiện. Để launch instance bằng launch template, user cũng phải có quyền `ec2:RunInstances`. Để biết thêm, xem [Control Amazon EC2 launch template usage in Auto Scaling groups](12-04-07-ec2-auto-scaling-launch-template-permissions.md).

> **Note**
> Bạn có thể tạo IAM policy tùy chỉnh của riêng mình để cho phép hoặc từ chối quyền cho các IAM identity (user hoặc role) thực hiện action của Amazon EC2 Auto Scaling. Bạn có thể attach các policy tùy chỉnh này vào những IAM identity cần các quyền đã chỉ định. Các ví dụ sau cho thấy quyền cho một số trường hợp sử dụng phổ biến.
>
> Một số API action của Amazon EC2 Auto Scaling cho phép bạn đưa vào policy những Auto Scaling group cụ thể có thể được tạo hoặc sửa bởi action đó. Bạn có thể giới hạn tài nguyên đích của các action này bằng cách chỉ định ARN của từng Auto Scaling group. Tuy nhiên, theo best practice, AWS khuyến nghị bạn dùng policy dựa trên tag, cho phép (hoặc từ chối) action trên các Auto Scaling group có một tag cụ thể.

**💡 Giải thích thêm**

Policy mẫu có **2 statement** vì một lý do đã nêu ở trang này:

| Statement | Action | Có điều kiện tag? | Vì sao |
|---|---|---|---|
| 1 | `Create/Update/DeleteAutoScalingGroup` | Có (`purpose=testing`) | Chỉ cho phép trên group có tag |
| 2 | `autoscaling:Describe*` | Không | `Describe` không hỗ trợ resource-level permission |

---

## 1. Kiểm soát kích thước Auto Scaling group có thể tạo

**📘 Theo docs AWS**

Policy sau cấp quyền tạo và cập nhật mọi Auto Scaling group có tag `environment=development`, miễn là người gửi request không chỉ định minimum size nhỏ hơn **1** hoặc maximum size lớn hơn **10**. Bất cứ khi nào có thể, hãy dùng tag để giúp kiểm soát quyền truy cập các Auto Scaling group trong account của bạn.

```json
{
   "Version":"2012-10-17",
   "Statement": [{
      "Effect": "Allow",
      "Action": [
          "autoscaling:CreateAutoScalingGroup",
          "autoscaling:UpdateAutoScalingGroup"
      ],
      "Resource": "*",
      "Condition": {
          "StringEquals": { "autoscaling:ResourceTag/environment": "development" },
          "NumericGreaterThanEqualsIfExists": { "autoscaling:MinSize": 1 },
          "NumericLessThanEqualsIfExists": { "autoscaling:MaxSize": 10 }
      }
   }]
}
```

Ngoài ra, nếu bạn không dùng tag để kiểm soát quyền truy cập Auto Scaling group, bạn có thể dùng ARN để xác định các Auto Scaling group mà IAM policy áp dụng lên.

Một Auto Scaling group có ARN như sau.

```json
"Resource": "arn:aws:autoscaling:region:account-id:autoScalingGroup:*:autoScalingGroupName/my-asg"
```

Bạn cũng có thể chỉ định nhiều ARN bằng cách đặt chúng trong một danh sách. Để biết thêm về việc chỉ định ARN của tài nguyên Amazon EC2 Auto Scaling trong phần tử `Resource`, xem [Policy resources for Amazon EC2 Auto Scaling](12-04-01-control-access-using-iam.md#4-policy-resource-cho-amazon-ec2-auto-scaling).

**💡 Giải thích thêm**

- `NumericGreaterThanEqualsIfExists` với `autoscaling:MinSize` = 1 → MinSize trong request phải ≥ 1.
- `NumericLessThanEqualsIfExists` với `autoscaling:MaxSize` = 10 → MaxSize phải ≤ 10.
- Hậu tố `IfExists`: chỉ kiểm tra khi request có chứa giá trị đó.

---

## 2. Kiểm soát tag key và tag value được dùng

**📘 Theo docs AWS**

Bạn cũng có thể dùng điều kiện trong IAM policy để kiểm soát những tag key và tag value có thể được gắn cho Auto Scaling group. Để cấp quyền tạo hoặc gắn tag cho Auto Scaling group chỉ khi người gửi request chỉ định một số tag nhất định, dùng condition key `aws:RequestTag`. Để chỉ cho phép một số tag key cụ thể, dùng condition key `aws:TagKeys` với modifier `ForAllValues`.

Policy sau yêu cầu người gửi request phải chỉ định một tag có key `environment` trong request. Giá trị `"?*"` bắt buộc tag key đó phải có giá trị nào đó. Để dùng wildcard, bạn phải dùng condition operator `StringLike`.

```json
{
   "Version":"2012-10-17",
   "Statement": [{
      "Effect": "Allow",
      "Action": [
          "autoscaling:CreateAutoScalingGroup",
          "autoscaling:CreateOrUpdateTags"
      ],
      "Resource": "*",
      "Condition": {
          "StringLike": { "aws:RequestTag/environment": "?*" }
      }
   }]
}
```

Policy sau quy định người gửi request chỉ có thể gắn cho Auto Scaling group các tag `purpose=webserver` và `cost-center=cc123`, và chỉ cho phép tag `purpose` và `cost-center` (không được chỉ định tag nào khác).

```json
{
   "Version":"2012-10-17",
   "Statement": [{
      "Effect": "Allow",
      "Action": [
          "autoscaling:CreateAutoScalingGroup",
          "autoscaling:CreateOrUpdateTags"
      ],
      "Resource": "*",
      "Condition": {
          "StringEquals": {
              "aws:RequestTag/purpose": "webserver",
              "aws:RequestTag/cost-center": "cc123"
          },
          "ForAllValues:StringEquals": { "aws:TagKeys": ["purpose", "cost-center"] }
      }
   }]
}
```

Policy sau yêu cầu người gửi request chỉ định ít nhất một tag trong request, và chỉ cho phép key `cost-center` và `owner`.

```json
{
   "Version":"2012-10-17",
   "Statement": [{
      "Effect": "Allow",
      "Action": [
          "autoscaling:CreateAutoScalingGroup",
          "autoscaling:CreateOrUpdateTags"
      ],
      "Resource": "*",
      "Condition": {
          "ForAnyValue:StringEquals": { "aws:TagKeys": ["cost-center", "owner"] }
      }
   }]
}
```

> **Note**
> Với điều kiện, condition key không phân biệt hoa thường còn condition value thì có phân biệt hoa thường. Vì vậy, để bắt buộc phân biệt hoa thường cho tag key, hãy dùng condition key `aws:TagKeys`, trong đó tag key được chỉ định như một giá trị trong điều kiện.

**💡 Giải thích thêm**

| Muốn | Dùng |
|---|---|
| Bắt buộc có tag `environment` (giá trị gì cũng được) | `StringLike` + `aws:RequestTag/environment` = `"?*"` |
| Bắt buộc giá trị tag cụ thể | `StringEquals` + `aws:RequestTag/<key>` |
| **Chỉ** cho phép các key trong danh sách | `ForAllValues:StringEquals` + `aws:TagKeys` |
| Ít nhất một tag, và key phải trong danh sách | `ForAnyValue:StringEquals` + `aws:TagKeys` |

---

## 3. Kiểm soát Auto Scaling group nào được xóa

**📘 Theo docs AWS**

Policy sau chỉ cho phép xóa Auto Scaling group nếu group có tag `environment=development`.

```json
{
   "Version":"2012-10-17",
   "Statement": [{
      "Effect": "Allow",
      "Action": "autoscaling:DeleteAutoScalingGroup",
      "Resource": "*",
      "Condition": {
          "StringEquals": { "aws:ResourceTag/environment": "development" }
      }
   }]
}
```

Policy sau dùng condition key `autoscaling:ForceDelete` để kiểm soát quyền truy cập API action `DeleteAutoScalingGroup`. Việc này có thể ngăn một số user dùng thao tác force delete, thao tác sẽ terminate mọi instance trong Auto Scaling group khi xóa group.

```json
{
    "Version":"2012-10-17",
    "Statement": [{
        "Effect": "Deny",
        "Action": "autoscaling:DeleteAutoScalingGroup",
        "Resource": "*",
        "Condition": {
            "Bool": {
                "autoscaling:ForceDelete": "true"
            }
        }
    }]
}
```

Ngoài ra, nếu bạn không dùng condition key để kiểm soát quyền truy cập Auto Scaling group, bạn có thể chỉ định ARN của tài nguyên trong phần tử `Resource` để kiểm soát quyền truy cập.

Policy sau cấp cho user quyền dùng API action `DeleteAutoScalingGroup`, nhưng chỉ với các Auto Scaling group có tên bắt đầu bằng `devteam-`.

```json
{
    "Version":"2012-10-17",
    "Statement": [
        {
            "Effect": "Allow",
            "Action": "autoscaling:DeleteAutoScalingGroup",
            "Resource": "arn:aws:autoscaling:us-east-1:111122223333:autoScalingGroup:*:autoScalingGroupName/devteam-*"
        }
    ]
}
```

Bạn cũng có thể chỉ định nhiều ARN bằng cách đặt chúng trong một danh sách. Đưa UUID vào đảm bảo quyền được cấp cho đúng Auto Scaling group cụ thể. UUID của một group mới khác với UUID của một group đã bị xóa có cùng tên.

```json
"Resource": [
    "arn:aws:autoscaling:region:account-id:autoScalingGroup:uuid:autoScalingGroupName/devteam-1",
    "arn:aws:autoscaling:region:account-id:autoScalingGroup:uuid:autoScalingGroupName/devteam-2",
    "arn:aws:autoscaling:region:account-id:autoScalingGroup:uuid:autoScalingGroupName/devteam-3"
]
```

**💡 Giải thích thêm**

| Cách giới hạn xóa | Cơ chế |
|---|---|
| Theo tag | `Allow` + `aws:ResourceTag/environment` = `development` |
| Cấm force delete | `Deny` khi `autoscaling:ForceDelete` = `true` |
| Theo tên | ARN với `autoScalingGroupName/devteam-*` (UUID là `*`) |
| Đúng group cụ thể | ARN có UUID — group tạo lại cùng tên sẽ có UUID khác nên không khớp |

---

## 4. Kiểm soát scaling policy nào được xóa

**📘 Theo docs AWS**

Policy sau cấp quyền dùng action `DeletePolicy` để xóa scaling policy. Tuy nhiên, nó cũng từ chối action nếu Auto Scaling group bị tác động có tag `environment=production`. Bất cứ khi nào có thể, hãy dùng tag để giúp kiểm soát quyền truy cập các Auto Scaling group trong account của bạn.

```json
{
   "Version":"2012-10-17",
   "Statement": [{
      "Effect": "Allow",
      "Action": "autoscaling:DeletePolicy",
      "Resource": "*"
   },
   {
      "Effect": "Deny",
      "Action": "autoscaling:DeletePolicy",
      "Resource": "*",
      "Condition": {
          "StringEquals": { "autoscaling:ResourceTag/environment": "production" }
      }
   }]
}
```

**💡 Giải thích thêm**

Mẫu "Allow tất cả + Deny có điều kiện": `Deny` luôn thắng `Allow`, nên scaling policy của group có tag `environment=production` không xóa được.

---

## 5. Kiểm soát quyền truy cập các action instance refresh

**📘 Theo docs AWS**

Policy sau cấp quyền start, roll back và cancel một instance refresh chỉ khi Auto Scaling group bị tác động có tag `environment=testing`. Vì các action `Describe` không hỗ trợ resource-level permission, bạn phải chỉ định chúng trong một statement riêng không có điều kiện.

```json
{
   "Version":"2012-10-17",
   "Statement": [{
      "Effect": "Allow",
      "Action": [
          "autoscaling:StartInstanceRefresh",
          "autoscaling:CancelInstanceRefresh",
          "autoscaling:RollbackInstanceRefresh"
      ],
      "Resource": "*",
      "Condition": {
          "StringEquals": { "autoscaling:ResourceTag/environment": "testing" }
      }
   },
   {
      "Effect": "Allow",
      "Action": "autoscaling:DescribeInstanceRefreshes",
      "Resource": "*"
   }]
}
```

Để chỉ định desired configuration trong call `StartInstanceRefresh`, user có thể cần một số quyền liên quan, chẳng hạn:

- **ec2:RunInstances** – Để launch EC2 instance bằng launch template, user phải có quyền `ec2:RunInstances` trong IAM policy. Để biết thêm, xem [Control Amazon EC2 launch template usage in Auto Scaling groups](12-04-07-ec2-auto-scaling-launch-template-permissions.md).
- **ec2:CreateTags** – Để launch EC2 instance từ một launch template gắn tag cho instance và volume khi tạo, user phải có quyền `ec2:CreateTags` trong IAM policy. Để biết thêm, xem [Permissions required to tag instances and volumes](12-04-07-ec2-auto-scaling-launch-template-permissions.md#5-quyền-cần-để-gắn-tag-cho-instance-và-volume).
- **iam:PassRole** – Để launch EC2 instance từ một launch template chứa instance profile (một container chứa IAM role), user cũng phải có quyền `iam:PassRole` trong IAM policy. Để biết thêm và xem IAM policy mẫu, xem [IAM role for applications that run on Amazon EC2 instances](12-04-08-us-iam-role.md).
- **ssm:GetParameters** – Để launch EC2 instance từ một launch template dùng AWS Systems Manager parameter, user cũng phải có quyền `ssm:GetParameters` trong IAM policy. Để biết thêm, xem [Use AWS Systems Manager parameters instead of AMI IDs in launch templates](../05%20-%20Launch%20templates/05-06-using-systems-manager-parameters.md).

**💡 Giải thích thêm**

| Launch template trong desired configuration có… | Quyền cần thêm |
|---|---|
| (bất kỳ) | `ec2:RunInstances` |
| Tag specification | `ec2:CreateTags` |
| Instance profile | `iam:PassRole` |
| Systems Manager parameter thay AMI ID | `ssm:GetParameters` |

---

## 6. Tạo service-linked role

**📘 Theo docs AWS**

Amazon EC2 Auto Scaling cần quyền tạo service-linked role vào lần đầu tiên bất kỳ user nào trong AWS account của bạn gọi API action của Amazon EC2 Auto Scaling. Nếu service-linked role chưa tồn tại, Amazon EC2 Auto Scaling tạo nó trong account của bạn. Service-linked role cấp quyền cho Amazon EC2 Auto Scaling để nó có thể gọi các AWS service khác thay mặt bạn.

Để việc tạo role tự động thành công, user phải có quyền cho action `iam:CreateServiceLinkedRole`.

```json
"Action": "iam:CreateServiceLinkedRole"
```

Sau đây là ví dụ một permission policy cho phép user tạo service-linked role của Amazon EC2 Auto Scaling cho Amazon EC2 Auto Scaling.

```json
{
   "Version":"2012-10-17",
   "Statement": [{
      "Effect": "Allow",
      "Action": "iam:CreateServiceLinkedRole",
      "Resource": "arn:aws:iam::*:role/aws-service-role/autoscaling.amazonaws.com/AWSServiceRoleForAutoScaling",
      "Condition": {
          "StringLike": { "iam:AWSServiceName":"autoscaling.amazonaws.com" }
      }
   }]
}
```

**💡 Giải thích thêm**

Policy chỉ cho phép tạo đúng role `AWSServiceRoleForAutoScaling` (qua `Resource`) và chỉ cho service `autoscaling.amazonaws.com` (qua điều kiện `iam:AWSServiceName`).

---

## 7. Kiểm soát service-linked role nào được truyền (dùng PassRole)

**📘 Theo docs AWS**

User tạo hoặc cập nhật Auto Scaling group và chỉ định một service-linked role có custom suffix trong request cần có quyền `iam:PassRole`.

Bạn có thể dùng quyền `iam:PassRole` để bảo vệ customer managed key của AWS KMS nếu bạn cấp cho các service-linked role khác nhau quyền truy cập các key khác nhau. Tùy nhu cầu tổ chức, bạn có thể có một key cho team phát triển, một key cho team QA, và một key khác cho team tài chính. Trước tiên, tạo một service-linked role có quyền truy cập key cần thiết, ví dụ một service-linked role tên **AWSServiceRoleForAutoScaling_devteamkeyaccess**. Sau đó, attach policy vào một IAM identity, như user hoặc role.

Policy sau cấp quyền truyền role **AWSServiceRoleForAutoScaling_devteamkeyaccess** cho bất kỳ Auto Scaling group nào có tên bắt đầu bằng `devteam-`. Nếu IAM identity tạo Auto Scaling group cố chỉ định một service-linked role khác, họ sẽ nhận lỗi. Nếu họ chọn không chỉ định service-linked role, role mặc định **AWSServiceRoleForAutoScaling** sẽ được dùng thay thế.

Để biết thêm về service-linked role có custom suffix, xem [Service-linked roles for Amazon EC2 Auto Scaling](12-04-04-autoscaling-service-linked-role.md).

> ⚠️ Ghi chú của người dịch: trang gốc (cả bản HTML lẫn bản markdown, kiểm tra ngày 12/12/2026) **không hiển thị** khối JSON của policy được nhắc tới ở đoạn trên.

**💡 Giải thích thêm**

```
Key KMS của team dev ◄── chỉ role AWSServiceRoleForAutoScaling_devteamkeyaccess được dùng (key policy)
                                     ▲
User team dev ── iam:PassRole ───────┘  (chỉ cho group tên devteam-*)
```

- Chỉ định role khác → lỗi.
- Không chỉ định role → dùng role mặc định `AWSServiceRoleForAutoScaling`.

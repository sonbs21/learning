# Configure deletion protection for your Amazon EC2 Auto Scaling resources

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Configure deletion protection for your Amazon EC2 Auto Scaling resources**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/resource-deletion-protection.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên mức bảo vệ (**None**, **Prevent force deletion**, **Prevent all deletion**), lệnh CLI và JSON policy giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [07-13-00-as-process-shutdown.md](07-13-00-as-process-shutdown.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Cấu hình deletion protection cho Auto Scaling group](#1-cấu-hình-deletion-protection-cho-auto-scaling-group)
2. [Kiểm soát quyền xóa bằng IAM policy](#2-kiểm-soát-quyền-xóa-bằng-iam-policy)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bảo vệ hạ tầng Amazon EC2 Auto Scaling khỏi bị xóa nhầm bằng cách cấu hình nhiều lớp bảo vệ. Auto Scaling cung cấp một số cách để ngăn việc xóa tài nguyên ngoài ý muốn đối với Auto Scaling group và các Amazon EC2 instance mà nó quản lý.

**💡 Giải thích thêm**

Hai lớp bảo vệ trang trình bày:

| Lớp | Đặt ở đâu |
|---|---|
| Deletion protection | Thiết lập trên **chính** Auto Scaling group (cấp tài nguyên) |
| IAM policy | Quyền của user/role (cấp danh tính) |

---

## 1. Cấu hình deletion protection cho Auto Scaling group

**📘 Theo docs AWS**

Deletion protection là một thiết lập cấp tài nguyên ngăn Amazon EC2 Auto Scaling group bị xóa nhầm. Khi được bật, deletion protection chặn API operation [DeleteAutoScalingGroup](https://docs.aws.amazon.com/autoscaling/ec2/APIReference/API_DeleteAutoScalingGroup.html) thành công, buộc bạn phải cập nhật thiết lập deletion protection xuống một mức ít hạn chế hơn trước khi có thể xóa Auto Scaling group.

Amazon EC2 Auto Scaling có ba mức deletion protection:

**None** (mặc định)

Không bật deletion protection, nghĩa là Auto Scaling group có thể bị xóa dù có hay không dùng tùy chọn `ForceDelete`. Khi dùng `ForceDelete`, mọi Amazon EC2 instance do Auto Scaling group quản lý cũng bị terminate cưỡng bức **mà không chạy** termination lifecycle hook.

**Prevent force deletion**

Auto Scaling group không thể bị xóa khi dùng tùy chọn `ForceDelete`. Cấu hình này cho phép xóa Auto Scaling group rỗng (group không có instance). Tùy chọn này được khuyến nghị cho workload production, nơi bạn muốn ngăn việc terminate hàng loạt instance nhưng vẫn cho phép dọn group rỗng.

**Prevent all deletion**

Auto Scaling group không thể bị xóa dù có dùng tùy chọn `ForceDelete` hay không. Tùy chọn này bảo vệ mạnh nhất khỏi việc xóa nhầm. Nó yêu cầu tắt deletion protection một cách tường minh trước khi Auto Scaling group có thể bị xóa. Khuyến nghị cho các Auto Scaling group quan trọng, hiếm khi hoặc không bao giờ bị xóa.

**💡 Giải thích thêm**

| Mức | Xóa thường (group rỗng) | Xóa với `ForceDelete` | Khuyến nghị theo trang |
|---|---|---|---|
| **None** (mặc định) | Được | Được (terminate instance, **không** chạy termination lifecycle hook) | |
| **Prevent force deletion** | Được | **Bị chặn** | Production: chặn terminate hàng loạt, vẫn dọn được group rỗng |
| **Prevent all deletion** | **Bị chặn** | **Bị chặn** | Group quan trọng, hiếm khi/không bao giờ xóa |

### 1.1 Deletion protection hoạt động thế nào

**📘 Theo docs AWS**

Khi bạn gọi API operation [DeleteAutoScalingGroup](https://docs.aws.amazon.com/autoscaling/ec2/APIReference/API_DeleteAutoScalingGroup.html) trong lúc deletion protection đang bật:

1. Amazon EC2 Auto Scaling xác thực thiết lập deletion protection trước khi xử lý request.
2. Nếu mức deletion protection đã cấu hình chặn việc xóa, Amazon EC2 Auto Scaling trả về `ValidationError`.
3. Auto Scaling group và các Amazon EC2 instance của nó giữ nguyên.
4. Bạn phải cập nhật thiết lập deletion protection xuống mức ít hạn chế hơn trước khi có thể xóa Auto Scaling group.

Deletion protection **không** ngăn các thao tác khác như:

- Cập nhật cấu hình Auto Scaling group.
- Terminate từng instance riêng lẻ.
- Thao tác scaling (thủ công hoặc tự động).
- Suspend hoặc resume process.

Để biết thêm về cách xử lý việc terminate instance một cách êm ái, xem [Design your applications to gracefully handle instance termination](../08%20-%20Scale%20your%20group/08-08-04-gracefully-handle-instance-termination.md).

**💡 Giải thích thêm**

```
DeleteAutoScalingGroup
   → kiểm tra mức deletion protection
   → bị chặn: ValidationError, group + instance giữ nguyên
   → muốn xóa: hạ mức bảo vệ trước, rồi gọi lại
```

Deletion protection **chỉ** chặn việc xóa group; vẫn có thể sửa group, terminate từng instance, scale, suspend/resume process.

### 1.2 Cấu hình deletion protection

**📘 Theo docs AWS**

Bạn có thể đặt deletion protection khi tạo Auto Scaling group hoặc cập nhật thiết lập trên một Auto Scaling group hiện có.

#### Console

**Để tạo Auto Scaling group có deletion protection**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/), và chọn **Auto Scaling Groups** ở navigation pane.
2. Chọn **Create Auto Scaling group**.
3. Hoàn tất các bước cấu hình cho Auto Scaling group.
4. Trên trang **Configure group size and scaling**, mở rộng **Additional settings**.
5. Ở **Auto Scaling group deletion protection**, chọn mức bảo vệ mong muốn:
   - **None** - Không deletion protection (mặc định)
   - **Prevent force deletion** - Chặn thao tác force delete
   - **Prevent all deletion** - Chặn mọi thao tác xóa
6. Hoàn tất các bước còn lại để tạo Auto Scaling group.

**Để cập nhật deletion protection trên Auto Scaling group hiện có**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/), và chọn **Auto Scaling Groups** ở navigation pane.
2. Chọn check box cạnh Auto Scaling group.
3. Chọn **Actions**, **Edit**.
4. Dưới **Additional settings**, cập nhật thiết lập **Auto Scaling group deletion protection**.
5. Chọn **Update**.

#### AWS CLI

**Để tạo Auto Scaling group có deletion protection**

Dùng lệnh [create-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/create-auto-scaling-group.html) với tham số `--deletion-protection`:

```bash
aws autoscaling create-auto-scaling-group \
    --auto-scaling-group-name my-asg \
    --launch-template LaunchTemplateName=my-template,Version='$Latest' \
    --min-size 1 \
    --max-size 5 \
    --desired-capacity 2 \
    --vpc-zone-identifier "subnet-12345678,subnet-87654321" \
    --deletion-protection prevent-force-deletion
```

Giá trị hợp lệ cho `--deletion-protection` là: `none` | `prevent-force-deletion` | `prevent-all-deletion`

**Để cập nhật deletion protection trên Auto Scaling group hiện có**

Dùng lệnh [update-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/update-auto-scaling-group.html):

```bash
aws autoscaling update-auto-scaling-group \
    --auto-scaling-group-name my-asg \
    --deletion-protection prevent-all-deletion
```

**Để tắt deletion protection**

Đặt deletion protection là `none`:

```bash
aws autoscaling update-auto-scaling-group \
    --auto-scaling-group-name my-asg \
    --deletion-protection none
```

**Để xác minh trạng thái deletion protection**

Dùng lệnh [describe-auto-scaling-groups](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/describe-auto-scaling-groups.html):

```bash
aws autoscaling describe-auto-scaling-groups \
    --auto-scaling-group-names my-asg
```

**💡 Giải thích thêm**

| Mức trên console | Giá trị CLI `--deletion-protection` |
|---|---|
| **None** | `none` |
| **Prevent force deletion** | `prevent-force-deletion` |
| **Prevent all deletion** | `prevent-all-deletion` |

Trên console, thiết lập nằm ở **Additional settings** (trang **Configure group size and scaling** khi tạo; **Actions** → **Edit** khi sửa).

---

## 2. Kiểm soát quyền xóa bằng IAM policy

**📘 Theo docs AWS**

Dùng AWS Identity and Access Management (IAM) policy để kiểm soát user và role nào có thể xóa Auto Scaling group. Kiểm soát dựa trên IAM cung cấp thêm một lớp bảo mật bằng cách giới hạn quyền ở cấp danh tính.

IAM policy đặc biệt hữu ích khi bạn muốn:

- Cho các user khác nhau mức truy cập khác nhau vào các thao tác Auto Scaling.
- Ngăn một số user cụ thể dùng tùy chọn `ForceDelete` dù họ có thể làm các thao tác Auto Scaling khác.
- Giới hạn quyền xóa vào các Auto Scaling group cụ thể.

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

Policy sau dùng condition key `autoscaling:ForceDelete` để kiểm soát truy cập vào API action `DeleteAutoScalingGroup`. Việc này có thể ngăn một số user dùng thao tác `ForceDelete`, thao tác terminate mọi Amazon EC2 instance trong Auto Scaling group.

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

Ngoài ra, nếu bạn không dùng condition key để kiểm soát truy cập vào Auto Scaling group, bạn có thể chỉ định ARN của tài nguyên trong phần tử `Resource` để kiểm soát truy cập.

Policy sau cho user quyền dùng API action `DeleteAutoScalingGroup`, nhưng chỉ với các Auto Scaling group có tên bắt đầu bằng `devteam-`.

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

Để xem thêm ví dụ IAM policy cho Amazon EC2 Auto Scaling, gồm cả policy kiểm soát quyền xóa, xem [Identity-based policy examples](../12%20-%20Security/12-04-05-security_iam_id-based-policy-examples.md).

**💡 Giải thích thêm**

Bốn ví dụ policy của trang:

| Policy | Effect | Giới hạn bằng |
|---|---|---|
| Chỉ xóa group môi trường dev | Allow | Condition `aws:ResourceTag/environment` = `development` |
| Cấm force delete | Deny | Condition `autoscaling:ForceDelete` = `true` |
| Chỉ xóa group tên `devteam-*` | Allow | ARN có wildcard trong `Resource` |
| Chỉ xóa đúng các group cụ thể | (đoạn `Resource`) | Danh sách ARN có **UUID** (group mới cùng tên sẽ có UUID khác, nên không được cấp quyền) |

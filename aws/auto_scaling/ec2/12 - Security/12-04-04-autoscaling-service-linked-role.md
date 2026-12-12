# Service-linked roles for Amazon EC2 Auto Scaling

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Service-linked roles for Amazon EC2 Auto Scaling**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/autoscaling-service-linked-role.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *Service-linked role*, *custom suffix*, *customer managed key*, *trusted entity*, tên role/policy, lệnh CLI và trường JSON giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [12-04-00-security-iam.md](12-04-00-security-iam.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Tổng quan](#1-tổng-quan)
2. [Quyền được cấp bởi service-linked role](#2-quyền-được-cấp-bởi-service-linked-role)
3. [Region hỗ trợ service-linked role của Amazon EC2 Auto Scaling](#3-region-hỗ-trợ-service-linked-role-của-amazon-ec2-auto-scaling)
4. [Tạo, sửa và xóa service-linked role](#4-tạo-sửa-và-xóa-service-linked-role)
   - [4.1 Tạo service-linked role (tự động)](#41-tạo-service-linked-role-tự-động)
   - [4.2 Tạo service-linked role (thủ công)](#42-tạo-service-linked-role-thủ-công)
   - [4.3 Sửa service-linked role](#43-sửa-service-linked-role)
   - [4.4 Xóa service-linked role](#44-xóa-service-linked-role)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Amazon EC2 Auto Scaling dùng service-linked role cho các quyền nó cần để gọi các AWS service khác thay mặt bạn. Service-linked role là một loại IAM role đặc biệt được liên kết trực tiếp với một AWS service.

Service-linked role cung cấp một cách an toàn để ủy quyền cho các AWS service khác vì chỉ service được liên kết mới có thể assume service-linked role. Để biết thêm, xem [Create a service-linked role](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_roles_create-service-linked-role.html) trong *IAM User Guide*. Service-linked role cũng giúp mọi API call đều hiển thị được qua AWS CloudTrail. Điều này hỗ trợ yêu cầu giám sát và kiểm toán vì bạn có thể theo dõi mọi action mà Amazon EC2 Auto Scaling thực hiện thay mặt bạn. Để biết thêm, xem [Log Amazon EC2 Auto Scaling API calls with AWS CloudTrail](../10%20-%20Monitor/10-04-logging-using-cloudtrail.md).

Các phần sau mô tả cách tạo và quản lý service-linked role của Amazon EC2 Auto Scaling. Hãy bắt đầu bằng việc cấu hình quyền cho phép một IAM identity (như user hoặc role) tạo, sửa hoặc xóa service-linked role.

---

## 1. Tổng quan

**📘 Theo docs AWS**

Có hai loại service-linked role của Amazon EC2 Auto Scaling:

- Service-linked role mặc định cho account của bạn, tên là AWSServiceRoleForAutoScaling. Role này tự động được gán cho các Auto Scaling group của bạn trừ khi bạn chỉ định một service-linked role khác.
- Một service-linked role có custom suffix (hậu tố tùy chỉnh) mà bạn chỉ định khi tạo role, ví dụ AWSServiceRoleForAutoScaling_mysuffix.

Quyền của service-linked role có custom suffix giống hệt quyền của service-linked role mặc định. Trong cả hai trường hợp, bạn không thể sửa role, và cũng không thể xóa role nếu nó vẫn đang được một Auto Scaling group dùng. Khác biệt duy nhất là hậu tố của tên role.

Bạn có thể chỉ định role nào cũng được khi sửa key policy của AWS Key Management Service để cho phép instance do Amazon EC2 Auto Scaling launch được mã hóa bằng customer managed key của bạn. Tuy nhiên, nếu bạn định cấp quyền chi tiết cho một customer managed key cụ thể, bạn nên dùng service-linked role có custom suffix. Dùng service-linked role có custom suffix mang lại cho bạn:

- Nhiều quyền kiểm soát hơn đối với customer managed key
- Khả năng theo dõi Auto Scaling group nào đã thực hiện một API call trong CloudTrail log

Nếu bạn tạo các customer managed key mà không phải mọi user đều nên có quyền truy cập, hãy làm theo các bước sau để cho phép dùng service-linked role có custom suffix:

1. Tạo một service-linked role có custom suffix. Để biết thêm, xem [Create a service-linked role (manual)](#42-tạo-service-linked-role-thủ-công).
2. Cấp cho service-linked role quyền truy cập customer managed key. Để biết thêm về key policy cho phép key được dùng bởi một service-linked role, xem [Required AWS KMS key policy for use with encrypted volumes](12-03-01-key-policy-requirements-EBS-encryption.md).
3. Cấp cho user quyền truy cập service-linked role bạn đã tạo. Để biết thêm về việc tạo IAM policy, xem [Control which service-linked role can be passed (using PassRole)](12-04-05-security_iam_id-based-policy-examples.md#7-kiểm-soát-service-linked-role-nào-được-truyền-dùng-passrole). Nếu user cố chỉ định một service-linked role mà không có quyền truyền role đó cho service, họ sẽ nhận lỗi.

**💡 Giải thích thêm**

| | Role mặc định | Role có custom suffix |
|---|---|---|
| Tên | `AWSServiceRoleForAutoScaling` | `AWSServiceRoleForAutoScaling_<suffix>` |
| Được gán | Tự động cho mọi group (nếu không chỉ định khác) | Khi bạn chỉ định lúc tạo group |
| Quyền | Giống nhau | Giống nhau |
| Sửa / xóa khi đang dùng | Không | Không |
| Lợi ích riêng | — | Kiểm soát chi tiết customer managed key; biết group nào gọi API trong CloudTrail |

Chuỗi 3 bước để chỉ một số user dùng được key: tạo role có suffix → key policy cho role đó → IAM policy cho phép user `PassRole` role đó.

---

## 2. Quyền được cấp bởi service-linked role

**📘 Theo docs AWS**

Amazon EC2 Auto Scaling dùng service-linked role tên AWSServiceRoleForAutoScaling hoặc service-linked role có custom suffix của bạn.

Service-linked role tin tưởng service sau để assume role:

- `autoscaling.amazonaws.com`

Permission policy của role, [AutoScalingServiceRolePolicy](https://docs.aws.amazon.com/aws-managed-policy/latest/reference/AutoScalingServiceRolePolicy.html), cho phép Amazon EC2 Auto Scaling thực hiện các action sau:

- `ec2` – Tạo, describe, sửa, start/stop và terminate EC2 instance.
- `iam` – [Truyền IAM role](12-04-08-us-iam-role.md) cho EC2 instance để ứng dụng chạy trên instance có thể truy cập temporary credential của role.
- `iam` – Tạo service-linked role **AWSServiceRoleForEC2Spot** để cho phép Amazon EC2 Auto Scaling launch Spot Instance thay mặt bạn.
- `elasticloadbalancing` – Đăng ký và hủy đăng ký instance với Elastic Load Balancing và kiểm tra health của các target đã đăng ký.
- `cloudwatch` – Tạo, describe, sửa và xóa CloudWatch alarm cho scaling policy và lấy metric dùng cho predictive scaling.
- `sns` – Publish notification tới Amazon SNS khi instance launch hoặc terminate.
- `events` – Tạo, describe, cập nhật và xóa EventBridge rule thay mặt bạn.
- `ssm` – Đọc parameter từ Parameter Store khi dùng Systems Manager parameter làm alias cho AMI ID trong launch template.
- `vpc-lattice` – Đăng ký và hủy đăng ký instance với VPC Lattice và kiểm tra health của các target đã đăng ký.
- `resource-groups` – Lấy tên (ARN) của mọi tài nguyên là thành viên của một resource group chỉ định.

---

## 3. Region hỗ trợ service-linked role của Amazon EC2 Auto Scaling

**📘 Theo docs AWS**

Amazon EC2 Auto Scaling hỗ trợ dùng service-linked role ở mọi AWS Region nơi service có mặt.

---

## 4. Tạo, sửa và xóa service-linked role

### 4.1 Tạo service-linked role (tự động)

**📘 Theo docs AWS**

Amazon EC2 Auto Scaling tạo service-linked role AWSServiceRoleForAutoScaling cho bạn vào lần đầu tiên bạn tạo Auto Scaling group, trừ khi bạn tự tạo một service-linked role có custom suffix và chỉ định nó khi tạo group.

Bạn phải có quyền IAM để tạo service-linked role. Nếu không, việc tạo tự động sẽ thất bại. Để biết thêm, xem [Service-linked role permissions](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_roles_create-service-linked-role.html#service-linked-role-permissions) trong *IAM User Guide* và [Create a service-linked role](12-04-05-security_iam_id-based-policy-examples.md#6-tạo-service-linked-role) trong tài liệu này.

### 4.2 Tạo service-linked role (thủ công)

**📘 Theo docs AWS**

**Để tạo service-linked role (console)**

1. Mở IAM console tại <https://console.aws.amazon.com/iam/>.
2. Trong navigation pane, chọn **Roles**, **Create role**.
3. Ở **Select trusted entity**, chọn **AWS service**.
4. Ở **Choose the service that will use this role**, chọn **EC2 Auto Scaling** và use case **EC2 Auto Scaling**.
5. Chọn **Next: Permissions**, **Next: Tags**, rồi **Next: Review**. Lưu ý: Bạn không thể gắn tag cho service-linked role trong lúc tạo.
6. Trên trang **Review**, để trống **Role name** để tạo service-linked role tên **AWSServiceRoleForAutoScaling**, hoặc nhập một suffix để tạo service-linked role tên **AWSServiceRoleForAutoScaling_suffix**.
7. (Tùy chọn) Ở **Role description**, sửa mô tả cho service-linked role.
8. Chọn **Create role**.

**Để tạo service-linked role (AWS CLI)**

Dùng lệnh CLI [create-service-linked-role](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/iam/create-service-linked-role.html) sau để tạo một service-linked role cho Amazon EC2 Auto Scaling với tên **AWSServiceRoleForAutoScaling_suffix**.

```
aws iam create-service-linked-role --aws-service-name autoscaling.amazonaws.com --custom-suffix suffix
```

Output của lệnh này bao gồm ARN của service-linked role, mà bạn có thể dùng để cấp cho service-linked role quyền truy cập customer managed key của mình.

```json
{
    "Role": {
        "RoleId": "ABCDEF0123456789ABCDEF",
        "CreateDate": "2018-08-30T21:59:18Z",
        "RoleName": "AWSServiceRoleForAutoScaling_suffix",
        "Arn": "arn:aws:iam::123456789012:role/aws-service-role/autoscaling.amazonaws.com/AWSServiceRoleForAutoScaling_suffix",
        "Path": "/aws-service-role/autoscaling.amazonaws.com/",
        "AssumeRolePolicyDocument": {
            "Version": "2012-10-17",
            "Statement": [
                {
                    "Action": [
                        "sts:AssumeRole"
                    ],
                    "Principal": {
                        "Service": [
                            "autoscaling.amazonaws.com"
                        ]
                    },
                    "Effect": "Allow"
                }
            ]
        }
    }
}
```

Để biết thêm, xem [Create a service-linked role](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_roles_create-service-linked-role.html) trong *IAM User Guide*.

**💡 Giải thích thêm**

- Trong output, `Arn` chính là giá trị dùng cho `Principal` trong key policy (trang [12-03-01](12-03-01-key-policy-requirements-EBS-encryption.md)).
- `AssumeRolePolicyDocument` cho thấy chỉ `autoscaling.amazonaws.com` được `sts:AssumeRole` role này.

### 4.3 Sửa service-linked role

**📘 Theo docs AWS**

Bạn không thể sửa các service-linked role được tạo cho Amazon EC2 Auto Scaling. Sau khi tạo service-linked role, bạn không thể đổi tên role hay quyền của nó. Tuy nhiên, bạn có thể sửa mô tả của role. Để biết thêm, xem [Edit a service-linked role description](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_roles_update-service-linked-role.html#edit-service-linked-role-iam-console) trong *IAM User Guide*.

### 4.4 Xóa service-linked role

**📘 Theo docs AWS**

Nếu bạn không dùng Auto Scaling group, AWS khuyến nghị bạn xóa service-linked role của nó. Xóa role giúp bạn không có một entity không được dùng hoặc không được chủ động giám sát và bảo trì.

Bạn chỉ có thể xóa service-linked role sau khi đã xóa các tài nguyên phụ thuộc liên quan. Điều này bảo vệ bạn khỏi vô tình thu hồi quyền của Amazon EC2 Auto Scaling trên tài nguyên của bạn. Nếu một service-linked role được dùng với nhiều Auto Scaling group, bạn phải xóa mọi Auto Scaling group dùng service-linked role đó trước khi xóa được nó. Để biết thêm, xem [Delete your Auto Scaling infrastructure](../07%20-%20Auto%20Scaling%20groups/07-13-00-as-process-shutdown.md).

Bạn có thể dùng IAM để xóa service-linked role. Để biết thêm, xem [Delete a service-linked role](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_roles_manage_delete.html#id_roles_manage_delete_slr) trong *IAM User Guide*.

Nếu bạn xóa service-linked role AWSServiceRoleForAutoScaling, Amazon EC2 Auto Scaling sẽ tạo lại role đó khi bạn tạo một Auto Scaling group mà không chỉ định service-linked role khác.

**💡 Giải thích thêm (cho mục 4)**

| Thao tác | Được không | Điều kiện |
|---|---|---|
| Tạo tự động | Có | Lần đầu tạo group, user phải có quyền IAM tạo service-linked role |
| Tạo thủ công | Có | Console (để trống tên → role mặc định; nhập suffix → role có suffix) hoặc `--custom-suffix` |
| Sửa tên / quyền | **Không** | Chỉ sửa được mô tả |
| Xóa | Có | Phải xóa hết các group đang dùng role trước; role mặc định sẽ được tạo lại khi tạo group mới |

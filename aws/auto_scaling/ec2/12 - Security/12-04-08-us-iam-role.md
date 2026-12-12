# IAM role for applications that run on Amazon EC2 instances

> Nguồn: **Amazon EC2 Auto Scaling User Guide — IAM role for applications that run on Amazon EC2 instances**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/us-iam-role.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *IAM role*, *instance profile*, *launch template*, *permissions boundary*, *trusted entity*, tên nút trên console, tên action và trường JSON giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [12-04-00-security-iam.md](12-04-00-security-iam.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Điều kiện tiên quyết](#1-điều-kiện-tiên-quyết)
2. [Tạo launch template](#2-tạo-launch-template)
3. [Xem thêm](#3-xem-thêm)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Ứng dụng chạy trên Amazon EC2 instance cần credential để truy cập các AWS service khác. Để cung cấp các credential này một cách an toàn, hãy dùng IAM role. Role cung cấp quyền tạm thời mà ứng dụng có thể dùng khi truy cập các tài nguyên AWS khác. Quyền của role quyết định ứng dụng được phép làm gì.

Với các instance trong Auto Scaling group, bạn phải tạo launch template hoặc launch configuration và chọn một instance profile để gắn với các instance. Instance profile là một container chứa IAM role, cho phép Amazon EC2 truyền IAM role cho instance khi instance được launch. Đầu tiên, tạo một IAM role có đủ mọi quyền cần thiết để truy cập các tài nguyên AWS. Sau đó, tạo instance profile và gán role cho nó.

> **Lưu ý**
> Theo best practice, chúng tôi đặc biệt khuyến nghị bạn tạo role sao cho nó chỉ có quyền tối thiểu tới các AWS service khác mà ứng dụng của bạn cần.

**💡 Giải thích thêm**

- Thứ tự theo trang này: IAM role (chứa quyền) → instance profile (container chứa role) → launch template/launch configuration chọn instance profile → instance trong group nhận role khi launch.
- Ứng dụng trên instance dùng quyền tạm thời của role, nên không cần nhúng credential vào instance.

---

## 1. Điều kiện tiên quyết

**📘 Theo docs AWS**

Tạo IAM role mà ứng dụng chạy trên Amazon EC2 có thể assume. Chọn quyền phù hợp để ứng dụng sau này được gán role có thể thực hiện các lời gọi API cụ thể mà nó cần.

Nếu bạn dùng IAM console thay vì AWS CLI hoặc một trong các AWS SDK, console sẽ tự động tạo instance profile và đặt cho nó cùng tên với role tương ứng.

**Để tạo IAM role (console)**

1. Mở IAM console tại [https://console.aws.amazon.com/iam/](https://console.aws.amazon.com/iam/).
2. Trong navigation pane bên trái, chọn **Roles**.
3. Chọn **Create role**.
4. Ở **Select trusted entity**, chọn **AWS service**.
5. Ở use case, chọn **EC2** rồi chọn **Next**.
6. Nếu được, chọn policy dùng làm permissions policy, hoặc chọn **Create policy** để mở một tab trình duyệt mới và tạo policy mới từ đầu. Để biết thêm, xem [Creating IAM policies](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies_create-console.html#access_policies_create-start) trong *IAM User Guide*. Sau khi tạo policy, đóng tab đó và quay lại tab ban đầu. Đánh dấu ô bên cạnh các permissions policy mà bạn muốn service có.
7. (Tùy chọn) Đặt permissions boundary. Đây là tính năng nâng cao dành cho service role. Để biết thêm, xem [Permissions boundaries for IAM entities](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies_boundaries.html) trong *IAM User Guide*.
8. Chọn **Next**.
9. Ở trang **Name, review, and create**, tại **Role name**, nhập tên role giúp bạn nhận ra mục đích của role. Tên này phải là duy nhất trong AWS account của bạn. Vì các tài nguyên AWS khác có thể tham chiếu tới role, bạn không thể sửa tên role sau khi đã tạo.
10. Xem lại role, rồi chọn **Create role**.

**IAM permissions**

Dùng IAM identity-based policy để kiểm soát quyền truy cập IAM role mới của bạn. Quyền `iam:PassRole` là cần thiết với IAM identity (user hoặc role) tạo hoặc cập nhật Auto Scaling group bằng một launch template có chỉ định instance profile.

Policy mẫu sau cấp quyền truyền (pass) chỉ những IAM role có tên bắt đầu bằng **`qateam-`**.

```json
{
    "Version":"2012-10-17",
    "Statement": [
        {
            "Effect": "Allow",
            "Action": "iam:PassRole",
            "Resource": "arn:aws:iam::111122223333:role/qateam-*",
            "Condition": {
                "StringEquals": {
                    "iam:PassedToService": [
                        "ec2.amazonaws.com",
                        "ec2.amazonaws.com.cn"
                    ]
                }
            }
        }
    ]
}
```

> **Quan trọng**
> Để biết Amazon EC2 Auto Scaling kiểm tra quyền cho action `iam:PassRole` như thế nào với Auto Scaling group dùng launch template, xem [Kiểm tra quyền cho `ec2:RunInstances` và `iam:PassRole`](12-04-07-ec2-auto-scaling-launch-template-permissions.md#7-kiểm-tra-quyền-cho-ec2runinstances-và-iampassrole).

**💡 Giải thích thêm**

- Nếu tạo role bằng IAM console thì instance profile được tạo tự động, cùng tên với role; dùng AWS CLI hoặc SDK thì không có bước tự động này.
- Policy mẫu giới hạn hai chiều: `Resource` chỉ là các role tên `qateam-*`, và điều kiện `iam:PassedToService` chỉ cho phép truyền role đó cho EC2 (`ec2.amazonaws.com` hoặc `ec2.amazonaws.com.cn`).

---

## 2. Tạo launch template

**📘 Theo docs AWS**

Khi tạo launch template bằng AWS Management Console, trong phần **Advanced details**, chọn role ở **IAM instance profile**. Để biết thêm, xem [Create a launch template using advanced settings](../05%20-%20Launch%20templates/05-02-00-advanced-settings-for-launch-template.md).

Khi tạo launch template bằng lệnh [create-launch-template](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/ec2/create-launch-template.html) của AWS CLI, hãy chỉ định tên instance profile của IAM role như ví dụ sau.

```
aws ec2 create-launch-template --launch-template-name my-lt-with-instance-profile --version-description version1 \
--launch-template-data '{"ImageId":"ami-04d5cc9b88example","InstanceType":"t2.micro","IamInstanceProfile":{"Name":"my-instance-profile"}}'
```

**💡 Giải thích thêm**

- Trong lệnh CLI, instance profile được truyền qua trường `IamInstanceProfile` → `Name` bên trong `--launch-template-data`; giá trị là tên **instance profile**, không phải tên role.

---

## 3. Xem thêm

**📘 Theo docs AWS**

Để có thêm thông tin giúp bạn bắt đầu tìm hiểu và sử dụng IAM role cho Amazon EC2, xem:

- [IAM roles for Amazon EC2](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/iam-roles-for-amazon-ec2.html) trong *Amazon EC2 User Guide*
- [Using instance profiles](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_roles_use_switch-role-ec2_instance-profiles.html) và [Using an IAM role to grant permissions to applications running on Amazon EC2 instances](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_roles_use_switch-role-ec2.html) trong *IAM User Guide*

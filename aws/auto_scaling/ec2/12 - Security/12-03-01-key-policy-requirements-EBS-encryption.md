# Required AWS KMS key policy for use with encrypted volumes

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Required AWS KMS key policy for use with encrypted volumes**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/key-policy-requirements-EBS-encryption.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *Key policy*, *policy statement*, *grant*, *principal*, *service-linked role*, *key user*, tên action KMS và trường JSON giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [12-03-00-ec2-auto-scaling-data-protection.md](12-03-00-ec2-auto-scaling-data-protection.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Tổng quan](#1-tổng-quan)
2. [Cấu hình key policy](#2-cấu-hình-key-policy)
3. [Ví dụ 1: Phần key policy cho phép truy cập customer managed key](#3-ví-dụ-1-phần-key-policy-cho-phép-truy-cập-customer-managed-key)
4. [Ví dụ 2: Phần key policy cho phép truy cập customer managed key từ account khác](#4-ví-dụ-2-phần-key-policy-cho-phép-truy-cập-customer-managed-key-từ-account-khác)
5. [Sửa key policy trong AWS KMS console](#5-sửa-key-policy-trong-aws-kms-console)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Amazon EC2 Auto Scaling dùng [service-linked role](12-04-04-autoscaling-service-linked-role.md) để ủy quyền cho các AWS service khác. Service-linked role của Amazon EC2 Auto Scaling được định nghĩa sẵn và bao gồm các quyền mà Amazon EC2 Auto Scaling cần để gọi các AWS service khác thay mặt bạn. Các quyền định nghĩa sẵn này cũng bao gồm quyền truy cập AWS managed key của bạn. Tuy nhiên, chúng không bao gồm quyền truy cập customer managed key, để bạn giữ toàn quyền kiểm soát các key này.

Chủ đề này mô tả cách thiết lập key policy bạn cần để launch Auto Scaling instance khi bạn chỉ định một customer managed key để mã hóa Amazon EBS.

> **Note**
> Amazon EC2 Auto Scaling không cần thêm quyền để dùng AWS managed key mặc định nhằm bảo vệ các volume được mã hóa trong account của bạn.

**💡 Giải thích thêm**

| Loại key | Service-linked role của Auto Scaling có sẵn quyền? | Cần sửa key policy? |
|---|---|---|
| AWS managed key (mặc định) | Có | Không |
| Customer managed key | **Không** (để bạn giữ toàn quyền kiểm soát) | **Có** — nội dung trang này |

---

## 1. Tổng quan

**📘 Theo docs AWS**

Các AWS KMS key sau có thể được dùng để mã hóa Amazon EBS khi Amazon EC2 Auto Scaling launch instance:

- [AWS managed key](https://docs.aws.amazon.com/kms/latest/developerguide/concepts.html#aws-managed-cmk) – Một encryption key trong account của bạn mà Amazon EBS tạo, sở hữu và quản lý. Đây là encryption key mặc định cho account mới. AWS managed key được dùng để mã hóa trừ khi bạn chỉ định một customer managed key.
- [Customer managed key](https://docs.aws.amazon.com/kms/latest/developerguide/concepts.html#customer-cmk) – Một encryption key tùy chỉnh mà bạn tạo, sở hữu và quản lý. Để biết thêm, xem [Creating keys](https://docs.aws.amazon.com/kms/latest/developerguide/create-keys.html) trong *AWS Key Management Service Developer Guide*.

  Lưu ý: Key phải là key đối xứng (symmetric). Amazon EBS không hỗ trợ customer managed key bất đối xứng (asymmetric).

Bạn cấu hình customer managed key khi tạo encrypted snapshot hoặc một launch template chỉ định volume được mã hóa, hoặc khi bật encryption by default.

---

## 2. Cấu hình key policy

**📘 Theo docs AWS**

KMS key của bạn phải có một key policy cho phép Amazon EC2 Auto Scaling launch instance có Amazon EBS volume được mã hóa bằng customer managed key.

Dùng các ví dụ trên trang này để cấu hình key policy cấp cho Amazon EC2 Auto Scaling quyền truy cập customer managed key của bạn. Bạn có thể sửa key policy của customer managed key ngay khi tạo key hoặc vào thời điểm sau.

Tối thiểu, bạn phải thêm hai policy statement vào key policy để nó hoạt động với Amazon EC2 Auto Scaling.

- Statement thứ nhất cho phép IAM identity được chỉ định trong phần tử `Principal` dùng trực tiếp customer managed key. Nó bao gồm quyền thực hiện các thao tác AWS KMS `Encrypt`, `Decrypt`, `ReEncrypt*`, `GenerateDataKey*` và `DescribeKey` trên key.
- Statement thứ hai cho phép IAM identity được chỉ định trong phần tử `Principal` dùng thao tác `CreateGrant` để tạo các grant ủy quyền một phần quyền của chính nó cho các AWS service tích hợp với AWS KMS hoặc cho một principal khác. Điều này cho phép chúng dùng key để tạo tài nguyên được mã hóa thay mặt bạn.

Khi thêm policy statement mới vào key policy, đừng thay đổi bất kỳ statement nào đã có trong policy.

Trong mỗi ví dụ sau, các tham số phải được thay thế, như key ID hoặc tên của service-linked role, được hiển thị dưới dạng *user placeholder text*. Trong hầu hết trường hợp, bạn có thể thay tên service-linked role bằng tên của một service-linked role của Amazon EC2 Auto Scaling.

Để biết thêm, xem các tài nguyên sau:

- Để tạo key bằng AWS CLI, xem [create-key](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/kms/create-key.html).
- Để cập nhật key policy bằng AWS CLI, xem [put-key-policy](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/kms/put-key-policy.html).
- Để tìm key ID và Amazon Resource Name (ARN), xem [Finding the key ID and ARN](https://docs.aws.amazon.com/kms/latest/developerguide/find-cmk-id-arn.html) trong *AWS Key Management Service Developer Guide*.
- Để biết về service-linked role của Amazon EC2 Auto Scaling, xem [Service-linked roles for Amazon EC2 Auto Scaling](12-04-04-autoscaling-service-linked-role.md).
- Để biết về mã hóa Amazon EBS và KMS nói chung, xem [Amazon EBS encryption](https://docs.aws.amazon.com/ebs/latest/userguide/ebs-encryption.html) trong *Amazon EBS User Guide* và [AWS Key Management Service Developer Guide](https://docs.aws.amazon.com/kms/latest/developerguide/).

**💡 Giải thích thêm**

| Statement | Action | Để làm gì |
|---|---|---|
| 1 | `Encrypt`, `Decrypt`, `ReEncrypt*`, `GenerateDataKey*`, `DescribeKey` | Principal dùng key **trực tiếp** |
| 2 | `CreateGrant` | Principal **ủy quyền lại** (qua grant) cho service tích hợp KMS để tạo tài nguyên mã hóa thay bạn |

Chỉ **thêm** statement, không sửa statement cũ.

---

## 3. Ví dụ 1: Phần key policy cho phép truy cập customer managed key

**📘 Theo docs AWS**

Thêm hai policy statement sau vào key policy của customer managed key, thay ARN mẫu bằng ARN của service-linked role phù hợp được phép truy cập key. Trong ví dụ này, các phần policy cấp cho service-linked role tên **AWSServiceRoleForAutoScaling** quyền dùng customer managed key.

```json
{
   "Sid": "Allow service-linked role use of the customer managed key",
   "Effect": "Allow",
   "Principal": {
       "AWS": [
           "arn:aws:iam::account-id:role/aws-service-role/autoscaling.amazonaws.com/AWSServiceRoleForAutoScaling"
       ]
   },
   "Action": [
       "kms:Encrypt",
       "kms:Decrypt",
       "kms:ReEncrypt*",
       "kms:GenerateDataKey*",
       "kms:DescribeKey"
   ],
   "Resource": "*"
}
```

```json
{
   "Sid": "Allow attachment of persistent resources",
   "Effect": "Allow",
   "Principal": {
       "AWS": [
           "arn:aws:iam::account-id:role/aws-service-role/autoscaling.amazonaws.com/AWSServiceRoleForAutoScaling"
       ]
   },
   "Action": [
       "kms:CreateGrant"
   ],
   "Resource": "*",
   "Condition": {
       "Bool": {
           "kms:GrantIsForAWSResource": true
       }
    }
}
```

**💡 Giải thích thêm**

- `Principal` ở cả hai statement là ARN của service-linked role `AWSServiceRoleForAutoScaling` trong **chính account** của bạn.
- Statement thứ hai có điều kiện `kms:GrantIsForAWSResource: true` — grant chỉ được tạo cho tài nguyên AWS.

---

## 4. Ví dụ 2: Phần key policy cho phép truy cập customer managed key từ account khác

**📘 Theo docs AWS**

Nếu bạn tạo customer managed key ở một account khác với account chứa Auto Scaling group, bạn phải dùng một grant kết hợp với key policy để cho phép truy cập key từ account khác.

Có hai bước phải được hoàn thành theo thứ tự sau:

1. Đầu tiên, thêm hai policy statement sau vào key policy của customer managed key. Thay ARN mẫu bằng ARN của account kia, nhớ thay `111122223333` bằng account ID thực của AWS account nơi bạn muốn tạo Auto Scaling group. Việc này cho phép bạn cấp cho một IAM user hoặc role trong account được chỉ định quyền tạo grant cho key bằng lệnh CLI ở bước sau. Tuy nhiên, bản thân việc này không cấp cho bất kỳ user nào quyền truy cập key.

   ```json
   {
      "Sid": "Allow external account 111122223333 use of the customer managed key",
      "Effect": "Allow",
      "Principal": {
          "AWS": [
              "arn:aws:iam::111122223333:root"
          ]
      },
      "Action": [
          "kms:Encrypt",
          "kms:Decrypt",
          "kms:ReEncrypt*",
          "kms:GenerateDataKey*",
          "kms:DescribeKey"
      ],
      "Resource": "*"
   }
   ```

   ```json
   {
      "Sid": "Allow attachment of persistent resources in external account 111122223333",
      "Effect": "Allow",
      "Principal": {
          "AWS": [
              "arn:aws:iam::111122223333:root"
          ]
      },
      "Action": [
          "kms:CreateGrant"
      ],
      "Resource": "*"
   }
   ```

2. Sau đó, từ account nơi bạn muốn tạo Auto Scaling group, tạo một grant ủy quyền các quyền liên quan cho service-linked role phù hợp. Phần tử `Grantee Principal` của grant là ARN của service-linked role phù hợp. `key-id` là ARN của key.

   Sau đây là ví dụ lệnh CLI [create-grant](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/kms/create-grant.html) cấp cho service-linked role tên **AWSServiceRoleForAutoScaling** trong account `111122223333` quyền dùng customer managed key trong account `444455556666`.

   ```
   aws kms create-grant \
     --region us-west-2 \
     --key-id arn:aws:kms:us-west-2:444455556666:key/1a2b3c4d-5e6f-1a2b-3c4d-5e6f1a2b3c4d \
     --grantee-principal arn:aws:iam::111122223333:role/aws-service-role/autoscaling.amazonaws.com/AWSServiceRoleForAutoScaling \
     --operations "Encrypt" "Decrypt" "ReEncryptFrom" "ReEncryptTo" "GenerateDataKey" "GenerateDataKeyWithoutPlaintext" "DescribeKey" "CreateGrant"
   ```

   Để lệnh này thành công, user thực hiện request phải có quyền cho action `CreateGrant`.

   IAM policy mẫu sau cho phép một IAM identity (user hoặc role) trong account `111122223333` tạo grant cho customer managed key trong account `444455556666`.

   ```json
   {
     "Version":"2012-10-17",
     "Statement": [
       {
         "Sid": "AllowCreationOfGrantForTheKMSKeyinExternalAccount444455556666",
         "Effect": "Allow",
         "Action": "kms:CreateGrant",
         "Resource": "arn:aws:kms:us-west-2:444455556666:key/1a2b3c4d-5e6f-1a2b-3c4d-5e6f1a2b3c4d"
       }
     ]
   }
   ```

   Để biết thêm về việc tạo grant cho KMS key ở AWS account khác, xem [Grants in AWS KMS](https://docs.aws.amazon.com/kms/latest/developerguide/grants.html) trong *AWS Key Management Service Developer Guide*.

> **Important**
> Tên service-linked role được chỉ định làm grantee principal phải là tên của một role đang tồn tại. Sau khi tạo grant, để đảm bảo grant cho phép Amazon EC2 Auto Scaling dùng KMS key đã chỉ định, đừng xóa rồi tạo lại service-linked role.

**💡 Giải thích thêm**

Hai account trong ví dụ:

```
Account 444455556666 (chủ key)                 Account 111122223333 (chứa Auto Scaling group)
──────────────────────────────                 ──────────────────────────────────────────────
Bước 1: key policy cho phép                    Bước 2: IAM identity (có quyền kms:CreateGrant)
  arn:aws:iam::111122223333:root                 chạy `aws kms create-grant`
  dùng key + CreateGrant          ───────►        grantee = AWSServiceRoleForAutoScaling
  (chưa cấp quyền cho user nào)                   của account 111122223333
```

- Bước 1 một mình **không** đủ — phải có grant ở bước 2.
- Grant gắn với role đang tồn tại; xóa rồi tạo lại service-linked role thì không còn đảm bảo grant còn tác dụng.

---

## 5. Sửa key policy trong AWS KMS console

**📘 Theo docs AWS**

Các ví dụ ở các phần trước chỉ cho thấy cách thêm statement vào key policy, đó chỉ là một cách thay đổi key policy. Cách dễ nhất để thay đổi key policy là dùng chế độ xem mặc định (default view) cho key policy của AWS KMS console và đặt một IAM identity (user hoặc role) làm một trong các *key user* của key policy phù hợp. Để biết thêm, xem [Using the AWS Management Console default view](https://docs.aws.amazon.com/kms/latest/developerguide/key-policy-modifying.html#key-policy-modifying-how-to-console-default-view) trong *AWS Key Management Service Developer Guide*.

> **Important**
> Hãy thận trọng. Các policy statement của default view trên console bao gồm quyền thực hiện thao tác AWS KMS `Revoke` trên customer managed key. Nếu bạn cấp cho một AWS account quyền truy cập customer managed key trong account của mình, và bạn vô tình revoke grant đã cấp quyền này cho họ, user bên ngoài sẽ không thể truy cập dữ liệu đã mã hóa của họ hoặc key đã dùng để mã hóa dữ liệu đó nữa.

# Secure your functions by tag

> Nguồn: **AWS Lambda Developer Guide — Secure your functions by tag**
> <https://docs.aws.amazon.com/lambda/latest/dg/attribute-based-access-control-example.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Điều kiện cần](#1-điều-kiện-cần)
2. [Bước 1: Yêu cầu tag trên function mới](#2-bước-1-yêu-cầu-tag-trên-function-mới)
3. [Bước 2: Cho phép action dựa trên tag gắn vào Event Function và IAM principal](#3-bước-2-cho-phép-action-dựa-trên-tag-gắn-vào-event-function-và-iam-principal)
4. [Bước 3: Cấp quyền liệt kê](#4-bước-3-cấp-quyền-liệt-kê)
5. [Bước 4: Cấp quyền IAM](#5-bước-4-cấp-quyền-iam)
6. [Bước 5: Tạo IAM role](#6-bước-5-tạo-iam-role)
7. [Bước 6: Tạo IAM user](#7-bước-6-tạo-iam-user)
8. [Bước 7: Test các quyền](#8-bước-7-test-các-quyền)
9. [Bước 8: Dọn dẹp tài nguyên](#9-bước-8-dọn-dẹp-tài-nguyên)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Các bước sau minh họa một cách thiết lập quyền cho function bằng ABAC. Trong kịch bản ví dụ này, bạn sẽ tạo bốn IAM permissions policy. Sau đó, bạn gắn các policy này vào một IAM role mới. Cuối cùng, bạn tạo một IAM user và cho user đó quyền assume role mới.

**💡 Giải thích thêm**

Kết quả cuối cùng: `abac-test-user` assume `abac-project-role` (có tag `project`), và chỉ tạo hoặc invoke được function cũng có tag `project`.

## 1. Điều kiện cần

**📘 Theo docs AWS**

Đảm bảo bạn có một [Lambda execution role](03-23-01-00-lambda-intro-execution-role.md). Bạn sẽ dùng role này khi cấp quyền IAM và khi tạo một Event Function.

## 2. Bước 1: Yêu cầu tag trên function mới

**📘 Theo docs AWS**

Khi dùng ABAC với Lambda, thực hành tốt nhất là yêu cầu mọi function phải có tag. Việc này giúp đảm bảo các ABAC permissions policy hoạt động như mong đợi.

[Tạo một IAM policy](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies_create-console.html#access_policies_create-json-editor) tương tự ví dụ sau. Policy này dùng các condition key [aws:RequestTag/tag-key](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_condition-keys.html#condition-keys-requesttag), [aws:ResourceTag/tag-key](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_condition-keys.html#condition-keys-resourcetag) và [aws:TagKeys](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_condition-keys.html#condition-keys-tagkeys) để yêu cầu các function mới và IAM principal tạo function đều có tag `project`. Modifier `ForAllValues` đảm bảo `project` là tag duy nhất được phép. Nếu bạn không dùng modifier `ForAllValues`, người dùng có thể thêm các tag khác vào function miễn là họ cũng truyền `project`.

**Ví dụ – Yêu cầu tag trên function mới**

```json
{
    "Version":"2012-10-17",		 	 	 
    "Statement": {
      "Effect": "Allow",
      "Action": [
        "lambda:CreateFunction",
        "lambda:TagResource"
      ],
      "Resource": "arn:aws:lambda:*:*:function:*",
      "Condition": {
        "StringEquals": {
          "aws:RequestTag/project": "${aws:PrincipalTag/project}",
          "aws:ResourceTag/project": "${aws:PrincipalTag/project}"
        },
        "ForAllValues:StringEquals": {
          "aws:TagKeys": "project"
        }
      }
    }
  }
```

**💡 Giải thích thêm**

`${aws:PrincipalTag/project}` là biến của IAM. Lúc kiểm tra, IAM thay nó bằng giá trị tag `project` của người gọi. Nhờ vậy một policy dùng được cho mọi dự án.

## 3. Bước 2: Cho phép action dựa trên tag gắn vào Event Function và IAM principal

**📘 Theo docs AWS**

Tạo một IAM policy thứ hai dùng condition key [aws:ResourceTag/tag-key](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_condition-keys.html#condition-keys-resourcetag) để yêu cầu tag của principal khớp với tag gắn vào function. Policy ví dụ sau cho phép các principal có tag `project` invoke các function có tag `project`. Nếu một function có bất kỳ tag nào khác, action bị từ chối.

**Ví dụ – Yêu cầu tag khớp nhau trên function và IAM principal**

```json
{
    "Version":"2012-10-17",		 	 	 
    "Statement": [
      {
        "Effect": "Allow",
        "Action": [
          "lambda:InvokeFunction",
          "lambda:GetFunction"
        ],
        "Resource": "arn:aws:lambda:*:*:function:*",
        "Condition": {
          "StringEquals": {
            "aws:ResourceTag/project": "${aws:PrincipalTag/project}"
          }
        }
      }
    ]
  }
```

**💡 Giải thích thêm**

Câu cuối của docs không khớp với policy mẫu. Policy chỉ so sánh tag `project`; function có tag `project` đúng **và thêm** tag khác vẫn được phép. Chỉ function thiếu `project` hoặc có giá trị `project` khác mới bị từ chối.

## 4. Bước 3: Cấp quyền liệt kê

**📘 Theo docs AWS**

Tạo một policy cho phép principal liệt kê Lambda function và IAM role. Việc này cho phép principal thấy mọi Lambda function và IAM role trên console và khi gọi các API action.

**Ví dụ – Cấp quyền liệt kê Lambda và IAM**

```json
{
    "Version":"2012-10-17",		 	 	 
    "Statement": [
      {
        "Sid": "AllResourcesLambdaNoTags",
        "Effect": "Allow",
        "Action": [
          "lambda:GetAccountSettings",
          "lambda:ListFunctions",
          "iam:ListRoles"
        ],
        "Resource": "*"
      }
    ]
  }
```

## 5. Bước 4: Cấp quyền IAM

**📘 Theo docs AWS**

Tạo một policy cho phép **iam:PassRole**. Quyền này là bắt buộc khi bạn gán một execution role cho một function. Trong policy ví dụ sau, thay ARN ví dụ bằng ARN của Lambda execution role của bạn.

> **Lưu ý**
>
> Đừng dùng condition key `ResourceTag` trong một policy với action `iam:PassRole`. Bạn không thể dùng tag trên một IAM role để kiểm soát ai có thể pass role đó. Để biết thêm về các quyền cần thiết để pass một role cho một service, xem [Granting a user permissions to pass a role to an AWS service](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_roles_use_passrole.html).

**Ví dụ – Cấp quyền pass execution role**

```json
{
    "Version":"2012-10-17",		 	 	 
    "Statement": [
      {
        "Sid": "VisualEditor0",
        "Effect": "Allow",
        "Action": [
          "iam:PassRole"
        ],
        "Resource": "arn:aws:iam::111122223333:role/lambda-ex"
      }
    ]
  }
```

## 6. Bước 5: Tạo IAM role

**📘 Theo docs AWS**

Thực hành tốt nhất là [dùng role để ủy quyền](https://docs.aws.amazon.com/IAM/latest/UserGuide/best-practices.html#delegate-using-roles). [Tạo một IAM role](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_roles_create_for-user.html#roles-creatingrole-user-console) tên `abac-project-role`:

- Ở **Step 1: Select trusted entity**: Chọn **AWS account** rồi chọn **This account**.
- Ở **Step 2: Add permissions**: Gắn bốn IAM policy bạn đã tạo ở các bước trước.
- Ở **Step 3: Name, review, and create**: Chọn **Add tag**. Với **Key**, nhập `project`. Đừng nhập **Value**.

## 7. Bước 6: Tạo IAM user

**📘 Theo docs AWS**

[Tạo một IAM user](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_users_create.html#id_users_create_console) tên `abac-test-user`. Trong phần **Set permissions**, chọn **Attach existing policies directly** rồi chọn **Create policy**. Nhập định nghĩa policy sau. Thay *111122223333* bằng [AWS account ID](https://docs.aws.amazon.com/general/latest/gr/acct-identifiers.html#FindingYourAccountIdentifiers) của bạn. Policy này cho phép `abac-test-user` assume `abac-project-role`.

**Ví dụ – Cho phép IAM user assume ABAC role**

```json
{
    "Version":"2012-10-17",		 	 	 
    "Statement": {
      "Effect": "Allow",
      "Action": "sts:AssumeRole",
      "Resource": "arn:aws:iam::111122223333:role/abac-project-role"
    }
  }
```

## 8. Bước 7: Test các quyền

**📘 Theo docs AWS**

1. Đăng nhập AWS console bằng `abac-test-user`. Để biết thêm thông tin, xem [Sign in as an IAM user](https://docs.aws.amazon.com/IAM/latest/UserGuide/console.html#user-sign-in-page).
2. Chuyển sang role `abac-project-role`. Để biết thêm thông tin, xem [Switching to a role (console)](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_roles_use_switch-role-console.html).
3. [Tạo một Lambda function](03-07-16-configuration-tags.md):

   - Trong **Permissions**, chọn **Change default execution role**, rồi với **Execution role**, chọn **Use an existing role**. Chọn cùng execution role bạn đã dùng ở [Bước 4: Cấp quyền IAM](#5-bước-4-cấp-quyền-iam).
   - Trong **Advanced settings**, chọn **Enable tags** rồi chọn **Add new tag**. Với **Key**, nhập `project`. Đừng nhập **Value**.
4. [Test function](03-08-05-testing-functions.md).
5. Tạo một Lambda function thứ hai và thêm một tag khác, như `environment`. Thao tác này sẽ thất bại vì ABAC policy bạn đã tạo ở [Bước 1: Yêu cầu tag trên function mới](#2-bước-1-yêu-cầu-tag-trên-function-mới) chỉ cho phép principal tạo function có tag `project`.
6. Tạo một function thứ ba không có tag. Thao tác này sẽ thất bại vì ABAC policy bạn đã tạo ở [Bước 1: Yêu cầu tag trên function mới](#2-bước-1-yêu-cầu-tag-trên-function-mới) không cho phép principal tạo function không có tag.

Với chiến lược phân quyền này, bạn có thể kiểm soát truy cập mà không cần tạo policy mới cho mỗi người dùng mới. Để cấp quyền truy cập cho người dùng mới, chỉ cần cho họ quyền assume role tương ứng với dự án được giao.

## 9. Bước 8: Dọn dẹp tài nguyên

**📘 Theo docs AWS**

**Để xóa IAM role, làm theo:**

1. Mở [trang Roles](https://console.aws.amazon.com/iam/home#/roles) của IAM console.
2. Chọn role bạn đã tạo ở [bước 5](#6-bước-5-tạo-iam-role).
3. Chọn **Delete**.
4. Để xác nhận xóa, nhập tên role vào ô nhập văn bản.
5. Chọn **Delete**.

**Để xóa IAM user, làm theo:**

1. Mở [trang Users](https://console.aws.amazon.com/iam/home#/users) của IAM console.
2. Chọn IAM user bạn đã tạo ở [bước 6](#7-bước-6-tạo-iam-user).
3. Chọn **Delete**.
4. Để xác nhận xóa, nhập tên user vào ô nhập văn bản.
5. Chọn **Delete user**.

**Để xóa Lambda Event Function, làm theo:**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn Event Function bạn đã tạo.
3. Chọn **Actions**, **Delete**.
4. Nhập **confirm** vào ô nhập văn bản và chọn **Delete**.

**💡 Giải thích thêm**

Docs không nhắc xóa các IAM policy đã tạo ở bước 1–4 và bước 6. Policy không tốn phí, nhưng nên xóa trong trang **Policies** của IAM console cho gọn.

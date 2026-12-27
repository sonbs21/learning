# Granting function access to an organization

> Nguồn: **AWS Lambda Developer Guide — Granting function access to an organization**
> <https://docs.aws.amazon.com/lambda/latest/dg/permissions-function-organization.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Dùng một full JSON policy (khuyến nghị)](#1-dùng-một-full-json-policy-khuyến-nghị)
2. [Dùng add-permission](#2-dùng-add-permission)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Để cấp quyền cho mọi account trong một organization của [AWS Organizations](https://docs.aws.amazon.com/organizations/latest/userguide/orgs_introduction.html), chúng tôi khuyến nghị dùng `put-resource-policy` để tạo một full JSON policy với condition key `aws:PrincipalOrgID`.

> **Quan trọng**
>
> Dùng `put-resource-policy` sẽ thay thế mọi resource-based policy có sẵn trên tài nguyên. Nếu tài nguyên đã có quyền được định nghĩa bằng `add-permission`, `put-resource-policy` ghi đè chúng. Dùng `get-resource-policy` để lấy policy hiện có trước khi thay đổi.

## 1. Dùng một full JSON policy (khuyến nghị)

**📘 Theo docs AWS**

Policy ví dụ sau cấp quyền invoke cho mọi AWS account trong organization `o-a1b2c3d4e5f`:

```json
{
    "Version": "2012-10-17",
    "Statement": [
        {
            "Sid": "org-access",
            "Effect": "Allow",
            "Principal": "*",
            "Action": "lambda:InvokeFunction",
            "Resource": "arn:aws:lambda:us-east-2:123456789012:function:my-function",
            "Condition": {
                "StringEquals": {
                    "aws:PrincipalOrgID": "o-a1b2c3d4e5f"
                }
            }
        }
    ]
}
```

Lưu policy vào một file tên `policy.json` và áp dụng nó:

```
aws lambda put-resource-policy \
  --resource-arn arn:aws:lambda:us-east-2:123456789012:function:my-function \
  --policy file://policy.json
```

Với một full JSON policy, bạn cũng có thể từ chối quyền truy cập của các account cụ thể trong một organization:

```json
{
    "Version": "2012-10-17",
    "Statement": [
        {
            "Sid": "allow-org",
            "Effect": "Allow",
            "Principal": "*",
            "Action": "lambda:InvokeFunction",
            "Resource": "arn:aws:lambda:us-east-2:123456789012:function:my-function",
            "Condition": {
                "StringEquals": {
                    "aws:PrincipalOrgID": "o-a1b2c3d4e5f"
                }
            }
        },
        {
            "Sid": "deny-specific-account",
            "Effect": "Deny",
            "Principal": {
                "AWS": "arn:aws:iam::999888777666:root"
            },
            "Action": "lambda:InvokeFunction",
            "Resource": [
                "arn:aws:lambda:us-east-2:123456789012:function:my-function",
                "arn:aws:lambda:us-east-2:123456789012:function:my-function:*"
            ]
        }
    ]
}
```

**💡 Giải thích thêm**

`"Principal": "*"` nghĩa là "bất kỳ ai". Chính `Condition` với `aws:PrincipalOrgID` mới thu hẹp lại trong organization của bạn. Nếu lỡ xóa condition này, function trở thành công khai.

## 2. Dùng add-permission

**📘 Theo docs AWS**

Với các use case đơn giản, bạn có thể dùng `add-permission` với tùy chọn `principal-org-id`. Lệnh sau cấp quyền invoke cho mọi người dùng trong organization `o-a1b2c3d4e5f`:

```
aws lambda add-permission \
  --function-name my-function \
  --statement-id org-access \
  --action lambda:InvokeFunction \
  --principal '*' \
  --principal-org-id o-a1b2c3d4e5f
```

> **Lưu ý**
>
> Trong lệnh này, `Principal` là `*`. Điều này nghĩa là mọi người dùng trong organization `o-a1b2c3d4e5f` có quyền invoke function. Nếu bạn chỉ định một AWS account hoặc role làm `Principal`, thì chỉ principal đó có quyền invoke function, nhưng chỉ khi họ cũng thuộc organization `o-a1b2c3d4e5f`.

Để biết thêm thông tin, xem [aws:PrincipalOrgID](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_condition-keys.html#condition-keys-principalorgid) trong *IAM user guide*.

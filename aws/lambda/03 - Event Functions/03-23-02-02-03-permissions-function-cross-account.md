# Granting Event Function access to other accounts

> Nguồn: **AWS Lambda Developer Guide — Granting Event Function access to other accounts**
> <https://docs.aws.amazon.com/lambda/latest/dg/permissions-function-cross-account.html>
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

Để chia sẻ một function với một AWS account khác, thêm một statement quyền cross-account vào [resource-based policy](03-23-02-02-00-access-control-resource-based.md) của function. Chúng tôi khuyến nghị dùng `put-resource-policy` để tạo một full JSON policy. Với `put-resource-policy`, bạn có thể chỉ định nhiều principal, thêm condition và tạo statement deny. Bạn cũng có thể dùng `add-permission` cho các use case đơn giản.

> **Quan trọng**
>
> Dùng `put-resource-policy` sẽ thay thế mọi resource-based policy có sẵn trên tài nguyên. Nếu tài nguyên đã có quyền được định nghĩa bằng `add-permission`, `put-resource-policy` ghi đè chúng. Dùng `get-resource-policy` để lấy policy hiện có trước khi thay đổi.

## 1. Dùng một full JSON policy (khuyến nghị)

**📘 Theo docs AWS**

Policy ví dụ sau cấp cho hai AWS account quyền invoke một function, trong đó một account bị giới hạn vào một IAM role cụ thể:

```json
{
    "Version": "2012-10-17",
    "Statement": [
        {
            "Sid": "allow-account-invoke",
            "Effect": "Allow",
            "Principal": {
                "AWS": [
                    "arn:aws:iam::111122223333:root",
                    "arn:aws:iam::444455556666:role/cross-account-role"
                ]
            },
            "Action": "lambda:InvokeFunction",
            "Resource": "arn:aws:lambda:us-east-2:123456789012:function:my-function"
        }
    ]
}
```

Lưu policy vào một file tên `policy.json` và áp dụng nó. `resource-arn` có thể chỉ định một function, version hoặc alias:

```
aws lambda put-resource-policy \
  --resource-arn arn:aws:lambda:us-east-2:123456789012:function:my-function \
  --policy file://policy.json
```

Bạn cũng có thể giới hạn quyền truy cập cross-account vào các version cụ thể bằng một alias. Policy sau chỉ cấp quyền invoke qua alias `prod`:

```json
{
    "Version": "2012-10-17",
    "Statement": [
        {
            "Sid": "allow-account-prod-alias",
            "Effect": "Allow",
            "Principal": {
                "AWS": "arn:aws:iam::111122223333:root"
            },
            "Action": "lambda:InvokeFunction",
            "Resource": "arn:aws:lambda:us-east-2:123456789012:function:my-function:prod"
        }
    ]
}
```

Lưu policy này vào một file tên `alias-policy.json` và áp dụng nó cho alias:

```
aws lambda put-resource-policy \
  --resource-arn arn:aws:lambda:us-east-2:123456789012:function:my-function:prod \
  --policy file://alias-policy.json
```

Resource-based policy cấp quyền cho account kia truy cập function, nhưng không cho phép người dùng trong account đó vượt quá quyền của họ. Người dùng trong account kia phải có [quyền người dùng](03-23-02-01-00-access-control-identity-based.md) tương ứng để dùng Lambda API.

Bạn có thể cấp quyền truy cập cross-account cho hầu hết API action hoạt động trên một function có sẵn. Ví dụ, bạn có thể cấp quyền `lambda:ListAliases` để cho một account lấy danh sách alias, hoặc `lambda:GetFunction` để cho họ tải code function của bạn.

Để cấp cho các account khác quyền với nhiều function, hoặc với các action không hoạt động trên một function, chúng tôi khuyến nghị dùng [IAM role](03-23-02-01-00-access-control-identity-based.md).

**💡 Giải thích thêm**

- `arn:aws:iam::111122223333:root` không phải là chỉ riêng root user. Nó đại diện cho **cả account** đó; admin bên đó tự quyết định cấp cho ai.
- Truy cập cross-account cần **cả hai phía** cho phép. Lỗi thường gặp là chỉ làm phía function mà quên cấp `lambda:InvokeFunction` cho role của bên gọi.
- Khi gọi từ account khác, bên gọi phải dùng ARN đầy đủ, không dùng mỗi tên function. Với AWS SDK for Java, truyền ARN vào `functionName(...)`.

## 2. Dùng add-permission

**📘 Theo docs AWS**

Với các use case đơn giản, bạn có thể dùng `add-permission` để thêm từng statement. Ví dụ sau cấp cho account `111122223333` quyền invoke `my-function` với alias `prod`:

```
aws lambda add-permission \
  --function-name my-function:prod \
  --statement-id xaccount \
  --action lambda:InvokeFunction \
  --principal 111122223333 \
  --output text
```

Bạn sẽ thấy output sau:

```
{"Sid":"xaccount","Effect":"Allow","Principal":{"AWS":"arn:aws:iam::111122223333:root"},"Action":"lambda:InvokeFunction","Resource":"arn:aws:lambda:us-east-1:123456789012:function:my-function"}
```

> **Lưu ý**
>
> Nếu bạn gọi `add-permission` sau `put-resource-policy`, statement mới được nối vào JSON policy có sẵn.

Để giới hạn quyền truy cập vào một user hoặc role trong account khác, chỉ định ARN đầy đủ của danh tính làm principal. Ví dụ, `arn:aws:iam::123456789012:user/developer`.

**💡 Giải thích thêm**

Output mẫu của AWS thiếu phần alias. Vì lệnh cấp quyền cho `my-function:prod`, `Resource` phải kết thúc bằng `my-function:prod`. Nếu bạn thấy ARN không có `:prod`, quyền đã được cấp cho function không kèm alias.

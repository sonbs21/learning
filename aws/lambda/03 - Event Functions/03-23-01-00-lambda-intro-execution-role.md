# Defining Lambda Event Function permissions with an execution role

> Nguồn: **AWS Lambda Developer Guide — Defining Lambda Event Function permissions with an execution role**
> <https://docs.aws.amazon.com/lambda/latest/dg/lambda-intro-execution-role.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Tạo một execution role trong IAM console](#1-tạo-một-execution-role-trong-iam-console)
2. [Tạo và quản lý role bằng AWS CLI](#2-tạo-và-quản-lý-role-bằng-aws-cli)
3. [Cấp quyền least privilege cho Lambda execution role](#3-cấp-quyền-least-privilege-cho-lambda-execution-role)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Execution role của một Lambda Event Function là một AWS Identity and Access Management (IAM) role cấp cho function quyền truy cập các AWS service và tài nguyên. Ví dụ, bạn có thể tạo một execution role có quyền gửi log tới Amazon CloudWatch và upload dữ liệu trace lên AWS X-Ray. Trang này cung cấp thông tin về cách tạo, xem và quản lý execution role của một Lambda function.

Lambda tự động assume execution role khi bạn invoke function. Bạn nên tránh tự gọi `sts:AssumeRole` để assume execution role trong code function. Nếu use case của bạn cần role tự assume chính nó, bạn phải đưa chính role đó vào làm trusted principal trong trust policy của role. Để biết thêm về cách sửa trust policy của role, xem [Modifying a role trust policy (console)](https://docs.aws.amazon.com/IAM/latest/UserGuide/roles-managingrole-editing-console.html#roles-managingrole_edit-trust-policy) trong IAM User Guide.

Để Lambda assume execution role đúng cách, [trust policy](#2-tạo-và-quản-lý-role-bằng-aws-cli) của role phải chỉ định Lambda service principal (`lambda.amazonaws.com`) làm trusted service.

**Các trang con**

- [Viewing and updating permissions in the execution role](03-23-01-01-permissions-executionrole-update.md)
- [Working with AWS managed policies in the execution role](03-23-01-02-permissions-managed-policies.md)
- [Using source function ARN to control function access behavior](03-23-01-03-permissions-source-function-arn.md)

**💡 Giải thích thêm**

Một execution role gồm hai phần trả lời hai câu hỏi khác nhau:

| Phần | Câu hỏi | Ví dụ |
| --- | --- | --- |
| **Trust policy** | Ai được dùng role này? | Lambda service |
| **Permissions policy** | Role này được làm gì? | Ghi log, đọc DynamoDB |

*Assume* một role nghĩa là tạm thời nhận quyền của role đó. Nhờ vậy, code Java chỉ cần `S3Client.create()`, không cần khai báo access key.

## 1. Tạo một execution role trong IAM console

**📘 Theo docs AWS**

Theo mặc định, Lambda tạo một execution role với quyền tối thiểu khi bạn [tạo một function trong Lambda console](03-02-getting-started.md). Cụ thể, execution role này có [managed policy `AWSLambdaBasicExecutionRole`](https://docs.aws.amazon.com/aws-managed-policy/latest/reference/AWSLambdaBasicExecutionRole.html), cho function các quyền cơ bản để ghi event vào Amazon CloudWatch Logs. Bạn có thể chọn **Create default role** trong phần **Permissions**.

Bạn có thể chọn một role có sẵn bằng cách chọn **Use another role** trong phần **Permissions**. Nếu Lambda function cần thêm quyền để thực hiện các tác vụ như cập nhật các mục trong một Amazon DynamoDB database để phản hồi event, bạn có thể tạo một execution role tùy chỉnh với các quyền cần thiết. Để làm việc này, chọn **Use another role** trong phần **Permissions**, một ngăn sẽ mở ra để bạn tùy chỉnh quyền.

> **Lưu ý**
>
> Nếu role manager được bật trong account, Lambda console gắn một execution role cho bạn. Để tùy chỉnh quyền, hãy tạo function, rồi sửa quyền của function để chọn một role khác hoặc tùy chỉnh role đã gắn. Để biết thêm thông tin, xem [Create roles automatically with role manager](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_roles_create_role-manager.html) trong IAM User Guide.

**Để cấu hình một execution role từ Console, làm theo:**

1. Nhập một **role name** trong phần Role details.
2. Trong phần **Policy**, chọn **Use existing policy**.
3. Chọn các AWS managed policy bạn muốn gắn vào role. Ví dụ, nếu function cần truy cập DynamoDB, chọn managed policy **AWSLambdaDynamoDBExecutionRole**.
4. Chọn **Create role**.

Ngoài ra, khi bạn [tạo một function trong Lambda console](03-02-getting-started.md), bạn có thể gắn bất kỳ execution role nào đã tạo trước đó vào function. Nếu bạn muốn gắn một execution role mới vào một function có sẵn, làm theo các bước trong [Updating a function's execution role](03-23-01-01-permissions-executionrole-update.md).

**💡 Giải thích thêm**

Tên `AWSLambdaDynamoDBExecutionRole` dễ gây nhầm. Policy này chỉ cho phép đọc **DynamoDB Streams** và ghi log. Nếu code gọi `getItem` hay `putItem` trên table, bạn phải tự thêm quyền `dynamodb:GetItem`, `dynamodb:PutItem`… cho đúng table đó.

## 2. Tạo và quản lý role bằng AWS CLI

**📘 Theo docs AWS**

Để tạo một execution role bằng AWS Command Line Interface (AWS CLI), dùng lệnh **create-role**. Khi dùng lệnh này, bạn có thể chỉ định trust policy ngay trong lệnh. Trust policy của một role cho các principal được chỉ định quyền assume role đó. Trong ví dụ sau, bạn cấp cho Lambda service principal quyền assume role. Lưu ý rằng yêu cầu về escape dấu nháy trong chuỗi JSON có thể khác nhau tùy shell của bạn.

```
aws iam create-role \
  --role-name lambda-ex \
  --assume-role-policy-document '{"Version": "2012-10-17",		 	 	 "Statement": [{ "Effect": "Allow", "Principal": {"Service": "lambda.amazonaws.com"}, "Action": "sts:AssumeRole"}]}'
```

Bạn cũng có thể định nghĩa trust policy cho role bằng một file JSON riêng. Trong ví dụ sau, `trust-policy.json` là một file trong thư mục hiện tại.

**Ví dụ trust-policy.json**

```json
{
  "Version":"2012-10-17",		 	 	 
  "Statement": [
    {
      "Effect": "Allow",
      "Principal": {
        "Service": "lambda.amazonaws.com"
      },
      "Action": "sts:AssumeRole"
    }
  ]
}
```

```
aws iam create-role \
  --role-name lambda-ex \
  --assume-role-policy-document file://trust-policy.json
```

Để thêm quyền vào role, dùng lệnh **attach-policy-to-role**. Lệnh sau thêm managed policy `AWSLambdaBasicExecutionRole` vào execution role `lambda-ex`.

```
aws iam attach-role-policy --role-name lambda-ex --policy-arn arn:aws:iam::aws:policy/service-role/AWSLambdaBasicExecutionRole
```

Sau khi tạo execution role, gắn nó vào function. Khi bạn [tạo một function trong Lambda console](03-02-getting-started.md), bạn có thể gắn bất kỳ execution role nào đã tạo trước đó vào function. Nếu bạn muốn gắn một execution role mới vào một function có sẵn, làm theo các bước trong [Updating a function's execution role](03-23-01-01-permissions-executionrole-update.md).

**💡 Giải thích thêm**

Docs ghi tên lệnh là **attach-policy-to-role**, nhưng tên đúng là `attach-role-policy`, như trong khối lệnh.

## 3. Cấp quyền least privilege cho Lambda execution role

**📘 Theo docs AWS**

Khi mới tạo một IAM role cho Lambda function trong giai đoạn phát triển, đôi khi bạn có thể cấp quyền vượt mức cần thiết. Trước khi publish function vào môi trường production, thực hành tốt nhất là điều chỉnh policy để chỉ gồm các quyền cần thiết. Để biết thêm thông tin, xem [Apply least-privilege permissions](https://docs.aws.amazon.com/IAM/latest/UserGuide/best-practices.html#grant-least-privilege) trong IAM User Guide.

Dùng IAM Access Analyzer để giúp xác định các quyền cần thiết cho policy của IAM execution role. IAM Access Analyzer xem xét log AWS CloudTrail trong khoảng ngày bạn chỉ định và tạo một policy template chỉ có các quyền mà function đã dùng trong thời gian đó. Bạn có thể dùng template để tạo một managed policy với quyền chi tiết, rồi gắn nó vào IAM role. Nhờ vậy, bạn chỉ cấp các quyền mà role cần để tương tác với tài nguyên AWS cho use case cụ thể của bạn.

Để biết thêm thông tin, xem [Generate policies based on access activity](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies_generate-policy.html) trong IAM User Guide.

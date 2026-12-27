# Granting users access to an Event Function

> Nguồn: **AWS Lambda Developer Guide — Granting users access to an Event Function**
> <https://docs.aws.amazon.com/lambda/latest/dg/permissions-user-function.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Nội dung](#0-nội-dung)

---

## 0. Nội dung

**📘 Theo docs AWS**

Dùng [identity-based policy](03-23-02-01-00-access-control-identity-based.md) để cho phép user, user group hoặc role thực hiện thao tác trên Lambda Event Function.

> **Lưu ý**
>
> Với một function được định nghĩa dưới dạng container image, quyền của người dùng để truy cập image phải được cấu hình trong Amazon Elastic Container Registry (Amazon ECR). Để xem ví dụ, xem [Amazon ECR repository policies](03-07-02-images-create.md).

Sau đây là ví dụ về một permissions policy có phạm vi giới hạn. Nó cho phép một người dùng tạo và quản lý các Lambda function có tên bắt đầu bằng một tiền tố được chỉ định (`intern-`), và được cấu hình với một execution role được chỉ định.

**Ví dụ policy phát triển function**

```json
{
    "Version":"2012-10-17",		 	 	 
    "Statement": [
        {
            "Sid": "ReadOnlyPermissions",
            "Effect": "Allow",
            "Action": [
                "lambda:GetAccountSettings",
                "lambda:GetEventSourceMapping",
                "lambda:GetFunction",
                "lambda:GetFunctionConfiguration",
                "lambda:GetFunctionCodeSigningConfig",
                "lambda:GetFunctionConcurrency",
                "lambda:ListEventSourceMappings",
                "lambda:ListFunctions",
                "lambda:ListTags",
                "iam:ListRoles"
            ],
            "Resource": "*"
        },
        {
            "Sid": "DevelopFunctions",
            "Effect": "Allow",
            "NotAction": [
                "lambda:AddPermission",
                "lambda:PutFunctionConcurrency"
            ],
            "Resource": "arn:aws:lambda:*:*:function:intern-*"
        },
        {
            "Sid": "DevelopEventSourceMappings",
            "Effect": "Allow",
            "Action": [
                "lambda:DeleteEventSourceMapping",
                "lambda:UpdateEventSourceMapping",
                "lambda:CreateEventSourceMapping"
            ],
            "Resource": "*",
            "Condition": {
                "ArnLike": {
                    "lambda:FunctionArn": "arn:aws:lambda:*:*:function:intern-*"
                }
            }
        },
        {
            "Sid": "PassExecutionRole",
            "Effect": "Allow",
            "Action": [
                "iam:ListRolePolicies",
                "iam:ListAttachedRolePolicies",
                "iam:GetRole",
                "iam:GetRolePolicy",
                "iam:PassRole",
                "iam:SimulatePrincipalPolicy"
            ],
            "Resource": "arn:aws:iam::*:role/intern-lambda-execution-role"
        },
        {
            "Sid": "ViewLogs",
            "Effect": "Allow",
            "Action": [
                "logs:*"
            ],
            "Resource": "arn:aws:logs:*:*:log-group:/aws/lambda/intern-*"
        }
    ]
}
```

Các quyền trong policy được tổ chức thành các statement dựa trên [tài nguyên và condition](03-23-02-04-lambda-api-permissions-ref.md) mà chúng hỗ trợ.

- `ReadOnlyPermissions` – Lambda console dùng các quyền này khi bạn duyệt và xem function. Chúng không hỗ trợ resource pattern hoặc condition.

```
            "Action": [
                "lambda:GetAccountSettings",
                "lambda:GetEventSourceMapping",
                "lambda:GetFunction",
                "lambda:GetFunctionConfiguration",           
                "lambda:GetFunctionCodeSigningConfig",
                "lambda:GetFunctionConcurrency",                
                "lambda:ListEventSourceMappings",
                "lambda:ListFunctions",      
                "lambda:ListTags",
                "iam:ListRoles"
            ],
            "Resource": "*"
```

- `DevelopFunctions` – Dùng mọi Lambda action hoạt động trên các function có tiền tố `intern-`, ngoại trừ `AddPermission` và `PutFunctionConcurrency`. `AddPermission` sửa [resource-based policy](03-23-02-02-00-access-control-resource-based.md) trên function và có thể có ảnh hưởng về bảo mật. `PutFunctionConcurrency` dành riêng năng lực scale cho một function và có thể lấy năng lực của các function khác.

```
            "NotAction": [
                "lambda:AddPermission",
                "lambda:PutFunctionConcurrency"
            ],
            "Resource": "arn:aws:lambda:*:*:function:intern-*"
```

- `DevelopEventSourceMappings` – Quản lý event source mapping trên các function có tiền tố `intern-`. Các action này hoạt động trên event source mapping, nhưng bạn có thể giới hạn chúng theo function bằng một *condition*.

```
            "Action": [
                "lambda:DeleteEventSourceMapping",
                "lambda:UpdateEventSourceMapping",
                "lambda:CreateEventSourceMapping"
            ],
            "Resource": "*",
            "Condition": {
                "StringLike": {
                    "lambda:FunctionArn": "arn:aws:lambda:*:*:function:intern-*"
                }
            }
```

- `PassExecutionRole` – Chỉ xem và pass một role tên `intern-lambda-execution-role`, vốn phải do một người dùng có quyền IAM tạo và quản lý. `PassRole` được dùng khi bạn gán một execution role cho một function.

```
            "Action": [
                "iam:ListRolePolicies",
                "iam:ListAttachedRolePolicies",
                "iam:GetRole",
                "iam:GetRolePolicy",
                "iam:PassRole",
                "iam:SimulatePrincipalPolicy"
            ],
            "Resource": "arn:aws:iam::*:role/intern-lambda-execution-role"
```

- `ViewLogs` – Dùng CloudWatch Logs để xem log của các function có tiền tố `intern-`.

```
            "Action": [
                "logs:*"
            ],
            "Resource": "arn:aws:logs:*:*:log-group:/aws/lambda/intern-*"
```

Policy này cho phép một người dùng bắt đầu với Lambda mà không gây rủi ro cho tài nguyên của người dùng khác. Nó không cho phép người dùng cấu hình một function để được trigger bởi hoặc gọi các AWS service khác, việc này cần các quyền IAM rộng hơn. Nó cũng không gồm quyền tới các service không hỗ trợ policy có phạm vi giới hạn, như CloudWatch và X-Ray. Dùng các policy chỉ đọc của những service này để cho người dùng quyền truy cập metric và dữ liệu trace.

Khi cấu hình trigger cho function, bạn cần quyền dùng AWS service invoke function đó. Ví dụ, để cấu hình một Amazon S3 trigger, bạn cần quyền dùng các Amazon S3 action quản lý bucket notification. Nhiều quyền trong số này có trong managed policy [AWSLambda_FullAccess](https://docs.aws.amazon.com/aws-managed-policy/latest/reference/AWSLambda_FullAccess.html).

**💡 Giải thích thêm**

- **Vì sao phải giới hạn `iam:PassRole`?** Nếu người dùng được pass mọi role, họ có thể tạo một function dùng role admin rồi chạy code với quyền admin.
- `NotAction` kèm `Allow` nghĩa là cho phép mọi action **trừ** những action được liệt kê. Khi Lambda có thêm action mới, action đó cũng tự động được phép. Nếu cần chặt chẽ, hãy liệt kê bằng `Action`.
- Policy đầy đủ dùng `ArnLike`, còn đoạn trích `DevelopEventSourceMappings` dùng `StringLike`. Với so sánh ARN, nên theo bản đầy đủ và dùng `ArnLike`.

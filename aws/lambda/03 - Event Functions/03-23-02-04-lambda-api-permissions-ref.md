# Fine-tuning the Resources and Conditions sections of policies

> Nguồn: **AWS Lambda Developer Guide — Fine-tuning the Resources and Conditions sections of policies**
> <https://docs.aws.amazon.com/lambda/latest/dg/lambda-api-permissions-ref.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Hiểu phần Condition trong policy](#1-hiểu-phần-condition-trong-policy)
2. [Tham chiếu function trong phần Resource của policy](#2-tham-chiếu-function-trong-phần-resource-của-policy)
3. [Tham chiếu durable execution trong phần Resource của policy](#3-tham-chiếu-durable-execution-trong-phần-resource-của-policy)
4. [Các IAM action và hành vi function được hỗ trợ](#4-các-iam-action-và-hành-vi-function-được-hỗ-trợ)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể giới hạn phạm vi quyền của người dùng bằng cách chỉ định tài nguyên và condition trong một AWS Identity and Access Management (IAM) policy. Mỗi action trong một policy hỗ trợ một tổ hợp loại tài nguyên và condition khác nhau, tùy hành vi của action.

Mọi statement của IAM policy cấp quyền cho một action được thực hiện trên một tài nguyên. Khi action không hoạt động trên một tài nguyên có tên, hoặc khi bạn cấp quyền thực hiện action trên mọi tài nguyên, giá trị tài nguyên trong policy là một wildcard (`*`). Với nhiều action, bạn có thể giới hạn các tài nguyên mà người dùng có thể sửa bằng cách chỉ định Amazon Resource Name (ARN) của một tài nguyên, hoặc một ARN pattern khớp với nhiều tài nguyên.

Theo loại tài nguyên, thiết kế chung về cách giới hạn phạm vi của một action như sau:

- Function – Các action hoạt động trên một function có thể được giới hạn vào một function cụ thể theo ARN của function, version hoặc alias.
- Event source mapping – Các action có thể được giới hạn vào các tài nguyên event source mapping cụ thể theo ARN. Event source mapping luôn gắn với một function. Bạn cũng có thể dùng condition `lambda:FunctionArn` để giới hạn action theo function liên kết.
- Layer – Các action liên quan tới việc sử dụng layer và quyền hoạt động trên một layer version. Các action tạo, xem, cập nhật, xóa hoặc gắn tag cho một layer, và các action publish và liệt kê layer version, hoạt động trên layer. Để biết thêm về các action và định dạng ARN của layer, xem [Permissions reference for layers](03-16-05-layers-permissions.md).
- Code signing configuration – Các action có thể được giới hạn vào các tài nguyên code signing configuration cụ thể theo ARN.
- Tag – Dùng các condition về tag tiêu chuẩn. Để biết thêm thông tin, xem [Using attribute-based access control in Lambda](03-23-02-03-00-attribute-based-access-control.md).

Để giới hạn quyền theo tài nguyên, chỉ định tài nguyên bằng ARN.

**Định dạng ARN của tài nguyên Lambda**

- Function – `arn:aws:lambda:us-west-2:123456789012:function:my-function`
- Function version – `arn:aws:lambda:us-west-2:123456789012:function:my-function:1`
- Function alias – `arn:aws:lambda:us-west-2:123456789012:function:my-function:TEST`
- Durable execution – `arn:aws:lambda:us-west-2:123456789012:function:my-function:1/durable-execution/execution-name/execution-id`
- Event source mapping – `arn:aws:lambda:us-west-2:123456789012:event-source-mapping:fa123456-14a1-4fd2-9fec-83de64ad683de6d47`
- Layer – `arn:aws:lambda:us-west-2:123456789012:layer:my-layer`
- Layer version – `arn:aws:lambda:us-west-2:123456789012:layer:my-layer:1`
- Code signing configuration – `arn:aws:lambda:us-west-2:123456789012:code-signing-config:my-csc`

Ví dụ, policy sau cho phép một người dùng trong AWS account `123456789012` invoke một function tên `my-function` ở AWS Region US West (Oregon).

**Ví dụ policy invoke function**

```json
{
    "Version":"2012-10-17",		 	 	 
    "Statement": [
        {
            "Sid": "Invoke",
            "Effect": "Allow",
            "Action": [
                "lambda:InvokeFunction"
            ],
            "Resource": "arn:aws:lambda:us-west-2:123456789012:function:my-function"
        }
    ]
}
```

Đây là một trường hợp đặc biệt khi định danh action (`lambda:InvokeFunction`) khác với thao tác API ([Invoke](https://docs.aws.amazon.com/lambda/latest/api/API_Invoke.html)). Với các action khác, định danh action là tên thao tác có tiền tố `lambda:`.

## 1. Hiểu phần Condition trong policy

**📘 Theo docs AWS**

Condition là một phần tử policy tùy chọn, áp dụng thêm logic để xác định một action có được phép hay không. Ngoài các [condition](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_elements_condition.html) chung mà mọi action hỗ trợ, Lambda định nghĩa các loại condition mà bạn có thể dùng để giới hạn giá trị của các tham số khác trên một số action.

Ví dụ, condition `lambda:Principal` cho phép bạn giới hạn service hoặc account mà một người dùng có thể cấp quyền invoke trên [resource-based policy](03-23-02-02-00-access-control-resource-based.md) của một function. Policy sau cho phép một người dùng cấp quyền cho các Amazon Simple Notification Service (Amazon SNS) topic invoke một function tên `test`.

**Ví dụ quyền quản lý function policy**

```json
{
    "Version":"2012-10-17",		 	 	 
    "Statement": [
        {
            "Sid": "ManageFunctionPolicy",
            "Effect": "Allow",
            "Action": [
                "lambda:AddPermission",
                "lambda:RemovePermission"
            ],
            "Resource": "arn:aws:lambda:us-west-2:123456789012:function:test:*",
            "Condition": {
                "StringEquals": {
                    "lambda:Principal": "sns.amazonaws.com"
                }
            }
        }
    ]
}
```

Condition yêu cầu principal là Amazon SNS chứ không phải service hoặc account khác. Resource pattern yêu cầu tên function là `test` và có kèm version number hoặc alias. Ví dụ, `test:v1`.

Để biết thêm về tài nguyên và condition của Lambda và các AWS service khác, xem [Actions, resources, and condition keys for AWS services](https://docs.aws.amazon.com/service-authorization/latest/reference/reference_policies_actions-resources-contextkeys.html) trong *Service Authorization Reference*.

## 2. Tham chiếu function trong phần Resource của policy

**📘 Theo docs AWS**

Bạn tham chiếu một Lambda Event Function trong một statement của policy bằng Amazon Resource Name (ARN). Định dạng của function ARN phụ thuộc vào việc bạn tham chiếu toàn bộ function (unqualified) hay một [version](03-07-15-configuration-versions.md) hoặc [alias](03-07-14-00-configuration-aliases.md) của function (qualified).

Khi gọi Lambda API, người dùng có thể chỉ định một version hoặc alias bằng cách truyền version ARN hoặc alias ARN trong tham số `FunctionName` của [GetFunction](https://docs.aws.amazon.com/lambda/latest/api/API_GetFunction.html), hoặc bằng cách đặt một giá trị trong tham số `Qualifier` của [GetFunction](https://docs.aws.amazon.com/lambda/latest/api/API_GetFunction.html). Lambda đưa ra quyết định phân quyền bằng cách so sánh phần tử resource trong IAM policy với cả `FunctionName` và `Qualifier` được truyền trong lời gọi API. Nếu không khớp, Lambda từ chối request.

Dù bạn đang cho phép hay từ chối một action trên function, bạn phải dùng đúng loại function ARN trong statement của policy để đạt kết quả mong đợi. Ví dụ, nếu policy tham chiếu unqualified ARN, Lambda chấp nhận các request tham chiếu unqualified ARN nhưng từ chối các request tham chiếu một qualified ARN.

> **Lưu ý**
>
> Bạn không thể dùng ký tự wildcard (\*) để khớp account ID. Để biết thêm về cú pháp được chấp nhận, xem [IAM JSON policy reference](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies.html) trong *IAM User Guide*.

**Ví dụ cho phép invoke một unqualified ARN**

```json
{
    "Version":"2012-10-17",		 	 	 
    "Statement": [
        {
            "Effect": "Allow",
            "Action": "lambda:InvokeFunction",
            "Resource": "arn:aws:lambda:us-west-2:123456789012:function:myFunction"
        }
    ]
}
```

Nếu policy tham chiếu một qualified ARN cụ thể, Lambda chấp nhận các request tham chiếu ARN đó nhưng từ chối các request tham chiếu unqualified ARN hoặc một qualified ARN khác, ví dụ `myFunction:2`.

**Ví dụ cho phép invoke một qualified ARN cụ thể**

```json
{
    "Version":"2012-10-17",		 	 	 
    "Statement": [
        {
            "Effect": "Allow",
            "Action": "lambda:InvokeFunction",
            "Resource": "arn:aws:lambda:us-west-2:123456789012:function:myFunction:1"
        }
    ]
}
```

Nếu policy tham chiếu mọi qualified ARN bằng `:*`, Lambda chấp nhận mọi qualified ARN nhưng từ chối các request tham chiếu unqualified ARN.

**Ví dụ cho phép invoke mọi qualified ARN**

```json
{
    "Version":"2012-10-17",		 	 	 
    "Statement": [
        {
            "Effect": "Allow",
            "Action": "lambda:InvokeFunction",
            "Resource": "arn:aws:lambda:us-west-2:123456789012:function:myFunction:*"
        }
    ]
}
```

Nếu policy tham chiếu mọi ARN bằng `*`, Lambda chấp nhận mọi qualified hoặc unqualified ARN.

**Ví dụ cho phép invoke mọi qualified hoặc unqualified ARN**

```json
{
    "Version":"2012-10-17",		 	 	 
    "Statement": [
        {
            "Effect": "Allow",
            "Action": "lambda:InvokeFunction",
            "Resource": "arn:aws:lambda:us-west-2:123456789012:function:myFunction*"
        }
    ]
}
```

**💡 Giải thích thêm**

| `Resource` kết thúc bằng | Gọi `myFunction` | Gọi `myFunction:1` | Gọi `myFunction:2` |
| --- | --- | --- | --- |
| `myFunction` | ✅ | ❌ | ❌ |
| `myFunction:1` | ❌ | ✅ | ❌ |
| `myFunction:*` | ❌ | ✅ | ✅ |
| `myFunction*` | ✅ | ✅ | ✅ |

- **Cẩn thận với `myFunction*`:** nó cũng khớp các function khác như `myFunctionAdmin`. An toàn hơn là liệt kê hai ARN: `myFunction` và `myFunction:*`.
- Lưu ý "không thể dùng wildcard cho account ID" mâu thuẫn với các policy mẫu khác của chính AWS, ví dụ `arn:aws:lambda:*:*:function:intern-*` ở trang [Granting users access to an Event Function](03-23-02-01-01-permissions-user-function.md). Cách chắc chắn nhất là ghi rõ account ID.

## 3. Tham chiếu durable execution trong phần Resource của policy

**📘 Theo docs AWS**

Một durable execution là một tài nguyên con của một function version. Để biết cấu trúc ARN của durable execution và hướng dẫn viết policy, xem [IAM permissions for durable functions](03-12-06-durable-security.md).

Bạn chỉ có thể invoke durable function bằng một tên function hoặc ARN dạng qualified, nên các policy cho phép invoke durable function phải khớp với qualified ARN. Để biết thêm thông tin, xem [Qualified ARNs requirement](03-12-09-00-durable-invoking.md).

Nếu policy tham chiếu unqualified function ARN, Lambda từ chối các request tới các action của durable execution. Unqualified ARN không bao giờ khớp với một durable execution ARN.

**Ví dụ policy không cấp quyền truy cập durable execution**

```json
{
    "Version": "2012-10-17",		 	 	 
    "Statement": [
        {
            "Effect": "Allow",
            "Action": "lambda:GetDurableExecution",
            "Resource": "arn:aws:lambda:us-west-2:123456789012:function:myDurableFunction"
        }
    ]
}
```

Nếu policy tham chiếu function ARN với `:*`, Lambda chấp nhận các request tới durable execution của mọi version.

**Ví dụ cho phép truy cập durable execution của bất kỳ version nào**

```json
{
    "Version": "2012-10-17",		 	 	 
    "Statement": [
        {
            "Effect": "Allow",
            "Action": "lambda:GetDurableExecution",
            "Resource": "arn:aws:lambda:us-west-2:123456789012:function:myDurableFunction:*"
        }
    ]
}
```

Nếu policy tham chiếu function ARN với `:1/durable-execution/*`, Lambda chỉ chấp nhận các request tới durable execution của version 1.

**Ví dụ cho phép truy cập durable execution của một version cụ thể**

```json
{
    "Version": "2012-10-17",		 	 	 
    "Statement": [
        {
            "Effect": "Allow",
            "Action": "lambda:GetDurableExecution",
            "Resource": "arn:aws:lambda:us-west-2:123456789012:function:myDurableFunction:1/durable-execution/*"
        }
    ]
}
```

**Alias pattern không bao giờ khớp với durable execution ARN**

Tên alias không bao giờ xuất hiện trong durable execution ARN. Một resource pattern như `my-function:prod/durable-execution/*` không bao giờ khớp với bất kỳ durable execution nào vì Lambda phân giải alias thành một version number khi function thực thi.

Lambda phân quyền các action `lambda:ListDurableExecutionsByFunction`, `lambda:StopDurableExecutionsByFunction`, `lambda:ListDurableExecutionJobs`, `lambda:GetDurableExecutionJob` và `lambda:CancelDurableExecutionJob` theo function ARN trong request, không phải theo durable execution ARN. Các quy tắc sau áp dụng cho việc khớp ARN:

- Một policy cấp quyền cho unqualified function ARN chỉ khớp với các request dùng tên function dạng unqualified.
- Một policy cấp quyền cho một qualified ARN chỉ khớp với các request dùng tên function dạng qualified.

**Ví dụ cho phép liệt kê durable execution với cả hai dạng tên**

```json
{
    "Version": "2012-10-17",		 	 	 
    "Statement": [
        {
            "Effect": "Allow",
            "Action": "lambda:ListDurableExecutionsByFunction",
            "Resource": [
                "arn:aws:lambda:us-west-2:123456789012:function:myDurableFunction",
                "arn:aws:lambda:us-west-2:123456789012:function:myDurableFunction:*"
            ]
        }
    ]
}
```

## 4. Các IAM action và hành vi function được hỗ trợ

**📘 Theo docs AWS**

Action định nghĩa những gì có thể được cho phép qua IAM policy. Để xem danh sách action được hỗ trợ trong Lambda, xem [Actions, resources, and condition keys for AWS Lambda](https://docs.aws.amazon.com/service-authorization/latest/reference/list_awslambda.html) trong Service Authorization Reference. Trong hầu hết trường hợp, khi một IAM action cho phép một Lambda API action, tên của IAM action giống tên của Lambda API action, với các ngoại lệ sau:

| API action | IAM action |
| --- | --- |
| [Invoke](https://docs.aws.amazon.com/lambda/latest/api/API_Invoke.html) | lambda:InvokeFunction |
| [GetLayerVersion](https://docs.aws.amazon.com/lambda/latest/api/API_GetLayerVersion.html)<br />[GetLayerVersionByArn](https://docs.aws.amazon.com/lambda/latest/api/API_GetLayerVersionByArn.html) | lambda:GetLayerVersion |

Ngoài các tài nguyên và condition được định nghĩa trong [Service Authorization Reference](https://docs.aws.amazon.com/service-authorization/latest/reference/list_awslambda.html), Lambda hỗ trợ các tài nguyên và condition sau cho một số action. Nhiều mục trong số này liên quan tới việc tham chiếu function trong phần resource của policy. Các action hoạt động trên một function có thể được giới hạn vào một function cụ thể theo ARN của function, version hoặc alias, như mô tả trong bảng sau.

| Action | Tài nguyên | Condition |
| --- | --- | --- |
| [AddPermission](https://docs.aws.amazon.com/lambda/latest/api/API_AddPermission.html)<br />[RemovePermission](https://docs.aws.amazon.com/lambda/latest/api/API_RemovePermission.html)<br />[Invoke](https://docs.aws.amazon.com/lambda/latest/api/API_Invoke.html) (**Quyền:** `lambda:InvokeFunction`) | Function version<br />Function alias | N/A |
| [ListDurableExecutionsByFunction](https://docs.aws.amazon.com/lambda/latest/api/API_ListDurableExecutionsByFunction.html) | Function version | N/A |
| [StopDurableExecutionsByFunction](https://docs.aws.amazon.com/lambda/latest/api/API_StopDurableExecutionsByFunction.html) | Function version | `lambda:ExecutionStatuses` |
| [ListDurableExecutionJobs](https://docs.aws.amazon.com/lambda/latest/api/API_ListDurableExecutionJobs.html)<br />[GetDurableExecutionJob](https://docs.aws.amazon.com/lambda/latest/api/API_GetDurableExecutionJob.html)<br />[CancelDurableExecutionJob](https://docs.aws.amazon.com/lambda/latest/api/API_CancelDurableExecutionJob.html) | Function version | N/A |
| [UpdateFunctionConfiguration](https://docs.aws.amazon.com/lambda/latest/api/API_UpdateFunctionConfiguration.html) | N/A | `lambda:CodeSigningConfigArn` |
| [CreateFunctionUrlConfig](https://docs.aws.amazon.com/lambda/latest/api/API_CreateFunctionUrlConfig.html)<br />[DeleteFunctionUrlConfig](https://docs.aws.amazon.com/lambda/latest/api/API_DeleteFunctionUrlConfig.html)<br />[GetFunctionUrlConfig](https://docs.aws.amazon.com/lambda/latest/api/API_GetFunctionUrlConfig.html)<br />[UpdateFunctionUrlConfig](https://docs.aws.amazon.com/lambda/latest/api/API_UpdateFunctionUrlConfig.html) | Function alias | N/A |

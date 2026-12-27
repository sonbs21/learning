# Working with resource-based policies in Lambda

> Nguồn: **AWS Lambda Developer Guide — Working with resource-based policies in Lambda**
> <https://docs.aws.amazon.com/lambda/latest/dg/access-control-resource-based.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Thêm quyền resource-based vào một Event Function](#1-thêm-quyền-resource-based-vào-một-event-function)
   - [1.1. Quyền cần thiết](#11-quyền-cần-thiết)
2. [Resource-based policy và asynchronous invocation](#2-resource-based-policy-và-asynchronous-invocation)
3. [Xem resource-based policy của function](#3-xem-resource-based-policy-của-function)
4. [Xóa resource-based policy của function](#4-xóa-resource-based-policy-của-function)
5. [Cập nhật policy có sẵn](#5-cập-nhật-policy-có-sẵn)
6. [Các thực hành tốt nhất về bảo mật](#6-các-thực-hành-tốt-nhất-về-bảo-mật)
7. [Ví dụ resource-based policy](#7-ví-dụ-resource-based-policy)
8. [Các API action được hỗ trợ](#8-các-api-action-được-hỗ-trợ)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Với resource-based permissions policy, bạn có thể cấp cho các AWS account, người dùng, organization và AWS service khác quyền truy cập Lambda Event Function. Một resource-based policy là một tài liệu JSON chứa một hoặc nhiều *statement*. Mỗi statement định nghĩa những thứ sau:

- `Principal`: Thực thể bạn muốn cấp quyền (một AWS service khác, một IAM role hoặc user, hoặc một AWS account khác)
- `Action`: Danh sách các API action bạn muốn cho phép hoặc từ chối với principal được chỉ định
- `Effect`: Bạn muốn cho phép hay từ chối principal khả năng dùng các API action đã chọn
- `Resource`: Lambda function, version hoặc alias bạn muốn statement áp dụng (bạn cũng có thể dùng ký tự wildcard để chỉ định mọi version và alias của function)

Bạn cũng có thể dùng các phần tử tùy chọn như `Sid` (định danh của statement) và `Condition` (điều kiện logic để kiểm soát truy cập chi tiết). Để xem danh sách đầy đủ các phần tử policy được hỗ trợ, tham khảo [IAM JSON policy element reference](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_elements.html) trong *AWS Identity and Access Management User Guide*.

**Các trang con**

- [Granting Event Function access to AWS services](03-23-02-02-01-permissions-function-services.md)
- [Granting function access to an organization](03-23-02-02-02-permissions-function-organization.md)
- [Granting Event Function access to other accounts](03-23-02-02-03-permissions-function-cross-account.md)
- [Granting Lambda layer access to other accounts](03-23-02-02-04-permissions-layer-cross-account.md)

## 1. Thêm quyền resource-based vào một Event Function

**📘 Theo docs AWS**

Bạn có thể thêm quyền resource-based vào Lambda function bằng hai cách:

- **Full JSON policy** – Dùng Lambda console, AWS CLI hoặc API action [PutResourcePolicy](https://docs.aws.amazon.com/lambda/latest/api/API_PutResourcePolicy.html) để thêm một tài liệu JSON policy hoàn chỉnh. Với một full JSON policy, bạn có thể dùng toàn bộ [IAM global condition key](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_condition-keys.html), thêm nhiều statement với nhiều principal, và tạo các statement `Deny` tường minh. Kích thước tối đa của một JSON resource-based policy là 20 KB.
- **Quyền riêng lẻ** – Dùng console hoặc API action [AddPermission](https://docs.aws.amazon.com/lambda/latest/api/API_AddPermission.html) để thêm từng statement `Allow`. Quyền riêng lẻ chỉ hỗ trợ một tập condition key giới hạn (`aws:SourceArn`, `aws:SourceAccount` và `aws:PrincipalOrgID`).

Chúng tôi khuyến nghị định nghĩa JSON policy hoàn chỉnh để thêm quyền resource-based vào function. Tạo một JSON policy hoàn chỉnh cho bạn sự linh hoạt và khả năng kiểm soát quyền chi tiết hơn.

> **Quan trọng**
>
> Dùng `put-resource-policy` sẽ thay thế mọi resource-based policy có sẵn trên tài nguyên. Nếu tài nguyên đã có quyền được định nghĩa bằng `add-permission`, `put-resource-policy` ghi đè chúng. Dùng `get-resource-policy` để lấy policy hiện có trước khi thay đổi.

**💡 Giải thích thêm**

| | `put-resource-policy` | `add-permission` |
| --- | --- | --- |
| Cách ghi | **Thay toàn bộ** policy | Thêm một statement |
| `Deny` | Có | Không |
| Condition | Mọi IAM global condition key | Chỉ ba key |
| Hợp với | Quản lý policy bằng file | Thêm nhanh một quyền |

Nguy hiểm thường gặp: chạy `put-resource-policy` trên function đang có trigger S3 hoặc API Gateway sẽ xóa luôn quyền của các trigger đó. Policy mới phải gồm cả những statement cũ cần giữ.

### 1.1. Quyền cần thiết

**📘 Theo docs AWS**

Để dùng các API action `PutResourcePolicy`, `GetResourcePolicy` và `DeleteResourcePolicy`, bạn cần các quyền IAM sau:

| API action | Quyền cần thiết |
| --- | --- |
| PutResourcePolicy | lambda:PutResourcePolicy, lambda:AddPermission và lambda:RemovePermission |
| GetResourcePolicy | lambda:GetResourcePolicy và lambda:GetPolicy |
| DeleteResourcePolicy | lambda:DeleteResourcePolicy và lambda:RemovePermission |

**Console**

**Để tạo một full JSON resource-based policy, làm theo:**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn function bạn muốn cấp quyền truy cập rồi chọn tab **Configuration**.
3. Chọn **Permissions**.
4. Trong pane **Resource-based policy statements**, chọn **Edit**. Thao tác này mở trình soạn thảo JSON policy.
5. Thêm các statement vào policy của function. Bạn có thể chọn API action, thêm principal thuộc nhiều loại khác nhau (service, account, IAM role), và thêm condition key để kiểm soát truy cập.
6. Chọn **Save**.

Bạn cũng có thể sửa resource-based policy của function trực tiếp trong pane **Policy**.

**AWS CLI**

**Để thêm một full JSON resource-based policy**

Để thêm một full JSON policy vào function, dùng lệnh AWS CLI `put-resource-policy`.

Lệnh ví dụ sau thêm một resource-based policy vào function bằng một policy được định nghĩa trong một file tên `policy.json` trên máy local. Chạy lệnh từ thư mục chứa file. `resource-arn` có thể chỉ định một function version hoặc alias, hoặc bạn có thể dùng unqualified function ARN để áp dụng policy cho toàn bộ function.

```
aws lambda put-resource-policy --resource-arn arn:aws:lambda:us-east-2:123456789012:function:my-function \
--policy file://policy.json
```

**Lambda API**

Để thêm một full JSON permissions policy vào function, dùng API action [PutResourcePolicy](https://docs.aws.amazon.com/lambda/latest/api/API_PutResourcePolicy.html). Bạn cũng có thể xóa policy của một function bằng action [DeleteResourcePolicy](https://docs.aws.amazon.com/lambda/latest/api/API_DeleteResourcePolicy.html), hoặc lấy policy hiện đang gắn vào một function bằng action [GetResourcePolicy](https://docs.aws.amazon.com/lambda/latest/api/API_GetResourcePolicy.html).

Để thêm các quyền riêng lẻ vào policy của một function, dùng API action [AddPermission](https://docs.aws.amazon.com/lambda/latest/api/API_AddPermission.html).

## 2. Resource-based policy và asynchronous invocation

**📘 Theo docs AWS**

Khi một service hoặc bên gọi invoke Event Function bất đồng bộ, trước tiên Lambda kiểm tra bên gọi theo resource-based policy của function. Sau đó nó đưa event vào queue. Khi Lambda chạy event đã nằm trong queue, nó invoke function dưới danh nghĩa service principal `lambda.amazonaws.com` và đánh giá lại resource-based policy. Bạn không cần một statement `Allow` cho `lambda.amazonaws.com`, nhưng một statement `Deny` khớp với `lambda.amazonaws.com` vẫn áp dụng cho invocation đó.

> **Lưu ý**
>
> Nếu bạn dùng một statement `Deny` để chặn mọi principal trừ các service invoke function, hãy thêm cả `lambda.amazonaws.com` vào các giá trị `aws:PrincipalServiceName` mà statement `Deny` miễn trừ. Nếu không, Lambda từ chối các event bất đồng bộ khi cố chạy chúng và không chạy function. Nếu bạn đã cấu hình một [on-failure destination](03-08-02-03-invocation-async-retain-records.md), Lambda gửi các event tới đó. Miễn trừ `lambda.amazonaws.com` không miễn trừ các IAM user hoặc role invoke function trực tiếp. Statement `Deny` vẫn áp dụng cho họ.

**💡 Giải thích thêm**

Một event bất đồng bộ bị kiểm tra **hai lần**:

1. Khi gửi vào: kiểm tra bên gọi, ví dụ S3.
2. Khi chạy: kiểm tra `lambda.amazonaws.com`.

Lỗi ở lần 2 khó thấy: bên gọi đã nhận phản hồi thành công, nhưng function không hề chạy.

## 3. Xem resource-based policy của function

**📘 Theo docs AWS**

**Console**

**Để xem resource-based policy của một function, làm theo:**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn một function.
3. Chọn **Configuration** rồi chọn **Permissions**.
4. Cuộn xuống **Resource-based policy statements** để xem policy.

**AWS CLI**

Để xem resource-based policy của một function, dùng lệnh `get-resource-policy`. Bạn có thể dùng unqualified ARN của function, hoặc chỉ định một version hoặc alias.

```
aws lambda get-resource-policy --resource-arn arn:aws:lambda:us-east-2:123456789012:function:my-function
```

Bạn cũng có thể dùng lệnh `get-policy`:

```
aws lambda get-policy \
  --function-name my-function \
  --output text
```

**Lambda API**

Để lấy resource-based policy của một function, dùng API action [GetResourcePolicy](https://docs.aws.amazon.com/lambda/latest/api/API_GetResourcePolicy.html). Bạn có thể dùng unqualified ARN của function, hoặc chỉ định ARN của một version hoặc alias.

Bạn cũng có thể dùng API action [GetPolicy](https://docs.aws.amazon.com/lambda/latest/api/API_GetPolicy.html).

## 4. Xóa resource-based policy của function

**📘 Theo docs AWS**

**Console**

**Để xóa resource-based policy của một function, làm theo:**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn function có permissions policy bạn muốn xóa.
3. Chọn tab **Configuration**, rồi chọn **Permissions**.
4. Trong pane **Resource-based policy statements**, chọn **Delete**.

**AWS CLI**

Để xóa policy của function, dùng lệnh `delete-resource-policy` và chỉ định ARN của function, version hoặc alias có policy bạn muốn xóa.

```
aws lambda delete-resource-policy --resource-arn arn:aws:lambda:us-east-2:123456789012:function:my-function
```

Để gỡ từng statement riêng lẻ, dùng `remove-permission`.

```
aws lambda remove-permission \
  --function-name example \
  --statement-id sns
```

**Lambda API**

Để xóa resource-based policy gắn vào một function, function version hoặc function alias, dùng API action [DeleteResourcePolicy](https://docs.aws.amazon.com/lambda/latest/api/API_DeleteResourcePolicy.html).

Để gỡ từng statement riêng lẻ khỏi một policy, dùng API action [RemovePermission](https://docs.aws.amazon.com/lambda/latest/api/API_RemovePermission.html).

## 5. Cập nhật policy có sẵn

**📘 Theo docs AWS**

Khi bạn cập nhật quyền resource-based có sẵn của một function, hành vi phụ thuộc vào cách bạn dùng:

- `put-resource-policy` / [PutResourcePolicy](https://docs.aws.amazon.com/lambda/latest/api/API_PutResourcePolicy.html) – Thay thế toàn bộ policy có sẵn. Mọi quyền riêng lẻ đã thêm trước đó bị ghi đè.
- `add-permission` / [AddPermission](https://docs.aws.amazon.com/lambda/latest/api/API_AddPermission.html) – Thêm một statement vào policy có sẵn mà không ghi đè. Nếu bạn gọi `add-permission` sau `put-resource-policy`, statement mới được nối vào JSON policy có sẵn.

Để tránh vô tình ghi đè các quyền có sẵn khi dùng `put-resource-policy`, hãy lấy policy hiện có của function trước. Output của `get-resource-policy` có field `RevisionId`.

```
aws lambda get-resource-policy --resource-arn arn:aws:lambda:us-east-2:123456789012:function:my-function
```

Khi gắn một policy mới, cung cấp giá trị `RevisionId` bằng tham số `--revision-id` để đảm bảo bạn đang cập nhật phiên bản mới nhất. Nếu bạn cung cấp một revision ID cũ hơn, Lambda không cập nhật policy của function.

```
aws lambda put-resource-policy \
  --resource-arn arn:aws:lambda:us-east-2:123456789012:function:my-function \
  --policy file://policy.json \
  --revision-id a1b2c3d4-5678-90ab-cdef-EXAMPLE11111
```

> **Lưu ý**
>
> Các resource-based policy có sẵn được tạo bằng `AddPermission` tiếp tục hoạt động mà không cần sửa. Không cần thay đổi code function để dùng API `PutResourcePolicy` mới.

**💡 Giải thích thêm**

`RevisionId` chống ghi đè lẫn nhau, giống optimistic locking (`@Version`) trong JPA: nếu người khác đã sửa policy sau lần bạn đọc, lệnh của bạn bị từ chối và bạn phải đọc lại.

## 6. Các thực hành tốt nhất về bảo mật

**📘 Theo docs AWS**

Với JSON resource-based policy, bạn có thể theo các mẫu truy cập least-privilege. Bạn cũng có thể đáp ứng các yêu cầu quy định về từ chối tường minh. Với full JSON policy, bạn có thể:

- Tạo các statement `Deny` tường minh để chặn các principal hoặc điều kiện cụ thể.
- Dùng các condition về tổ chức (`aws:PrincipalOrgID`, `aws:PrincipalOrgPaths`) để giới hạn quyền truy cập trong Organizations của bạn mà không cần liệt kê từng account.
- Giới hạn phạm vi quyền vào các account hoặc ARN nguồn cụ thể bằng toàn bộ IAM global condition key.

## 7. Ví dụ resource-based policy

**📘 Theo docs AWS**

**Ví dụ: Cấp quyền cho Amazon S3 kèm một statement deny**

Policy sau cấp cho mọi Amazon S3 bucket trong một account quyền invoke một function, trừ một bucket bị từ chối tường minh.

```json
{
    "Version": "2012-10-17",
    "Statement": [
        {
            "Sid": "allow-s3",
            "Effect": "Allow",
            "Principal": {
                "Service": "s3.amazonaws.com"
            },
            "Action": "lambda:InvokeFunction",
            "Resource": "arn:aws:lambda:us-east-2:111122223333:function:my-function",
            "Condition": {
                "StringEquals": {
                    "aws:SourceAccount": "111122223333"
                }
            }
        },
        {
            "Sid": "deny-s3-bucket",
            "Effect": "Deny",
            "Principal": {
                "Service": "s3.amazonaws.com"
            },
            "Action": "lambda:InvokeFunction",
            "Resource": [
                "arn:aws:lambda:us-east-2:111122223333:function:my-function",
                "arn:aws:lambda:us-east-2:111122223333:function:my-function:*"
            ],
            "Condition": {
                "ArnLike": {
                    "aws:SourceArn": "arn:aws:s3:::amzn-s3-demo-bucket"
                }
            }
        }
    ]
}
```

**Ví dụ: Cấp quyền cho các account trong một organization**

Policy sau cấp quyền invoke cho mọi AWS account trong một organization.

```json
{
    "Version": "2012-10-17",
    "Statement": [
        {
            "Sid": "org-access",
            "Effect": "Allow",
            "Action": "lambda:InvokeFunction",
            "Principal": "*",
            "Resource": "arn:aws:lambda:us-east-2:111122223333:function:my-function",
            "Condition": {
                "StringEquals": {
                    "aws:PrincipalOrgID": "o-a1b2c3d4e5f"
                }
            }
        }
    ]
}
```

**Ví dụ: Cấp quyền cho nhiều IAM role kèm condition**

Policy sau cấp cho hai IAM role quyền dùng action CreateAlias từ một địa chỉ IP được chỉ định.

```json
{
    "Version": "2012-10-17",
    "Statement": [
        {
            "Sid": "allow-roles",
            "Effect": "Allow",
            "Action": "lambda:CreateAlias",
            "Principal": {
                "AWS": [
                    "arn:aws:iam::444455556666:role/role-name",
                    "arn:aws:iam::444455556666:role/role-name2"
                ]
            },
            "Resource": "arn:aws:lambda:us-east-2:111122223333:function:my-function",
            "Condition": {
                "IpAddress": {
                    "aws:SourceIp": "192.0.2.0"
                }
            }
        }
    ]
}
```

**Ví dụ: Từ chối truy cập trừ khi bên gọi thuộc một organization được chỉ định**

```json
{
    "Version": "2012-10-17",
    "Statement": [
        {
            "Sid": "deny-access",
            "Effect": "Deny",
            "Action": "lambda:InvokeFunction",
            "Principal": "*",
            "Resource": "arn:aws:lambda:us-east-2:111122223333:function:my-function",
            "Condition": {
                "ForAllValues:StringNotLike": {
                    "aws:PrincipalOrgPaths": [
                        "o-a1b2c3d4e5/r-ab12/ou-ab12-11111111/*"
                    ]
                }
            }
        },
        {
            "Sid": "allow-access",
            "Effect": "Allow",
            "Action": "lambda:InvokeFunction",
            "Principal": "*",
            "Resource": "arn:aws:lambda:us-east-2:111122223333:function:my-function",
            "Condition": {
                "ForAnyValue:StringLike": {
                    "aws:PrincipalOrgPaths": [
                        "o-a1b2c3d4e5/r-ab12/ou-ab12-11111111/*"
                    ]
                }
            }
        }
    ]
}
```

**💡 Giải thích thêm**

- `Deny` luôn thắng `Allow`, dù thứ tự viết thế nào.
- Vì sao `Deny` liệt kê cả `my-function` lẫn `my-function:*`? Dòng đầu chỉ khớp lời gọi không kèm version hay alias, dòng sau khớp lời gọi có kèm. Thiếu một dòng là để lại một lối vào.
- Ví dụ cuối chặn mọi bên gọi không thuộc organization, trong đó có cả AWS service. Theo mục 2, `lambda.amazonaws.com` cũng bị chặn, nên đừng dùng nguyên mẫu này cho function được invoke bất đồng bộ.

## 8. Các API action được hỗ trợ

**📘 Theo docs AWS**

Các Lambda API action sau hỗ trợ resource-based policy:

- [CreateAlias](https://docs.aws.amazon.com/lambda/latest/api/API_CreateAlias.html)
- [DeleteAlias](https://docs.aws.amazon.com/lambda/latest/api/API_DeleteAlias.html)
- [DeleteFunction](https://docs.aws.amazon.com/lambda/latest/api/API_DeleteFunction.html)
- [DeleteFunctionConcurrency](https://docs.aws.amazon.com/lambda/latest/api/API_DeleteFunctionConcurrency.html)
- [DeleteFunctionEventInvokeConfig](https://docs.aws.amazon.com/lambda/latest/api/API_DeleteFunctionEventInvokeConfig.html)
- [DeleteProvisionedConcurrencyConfig](https://docs.aws.amazon.com/lambda/latest/api/API_DeleteProvisionedConcurrencyConfig.html)
- [GetAlias](https://docs.aws.amazon.com/lambda/latest/api/API_GetAlias.html)
- [GetFunction](https://docs.aws.amazon.com/lambda/latest/api/API_GetFunction.html)
- [GetFunctionConcurrency](https://docs.aws.amazon.com/lambda/latest/api/API_GetFunctionConcurrency.html)
- [GetFunctionConfiguration](https://docs.aws.amazon.com/lambda/latest/api/API_GetFunctionConfiguration.html)
- [GetFunctionEventInvokeConfig](https://docs.aws.amazon.com/lambda/latest/api/API_GetFunctionEventInvokeConfig.html)
- [GetPolicy](https://docs.aws.amazon.com/lambda/latest/api/API_GetPolicy.html)
- [GetProvisionedConcurrencyConfig](https://docs.aws.amazon.com/lambda/latest/api/API_GetProvisionedConcurrencyConfig.html)
- [Invoke](https://docs.aws.amazon.com/lambda/latest/api/API_Invoke.html)
- [InvokeFunctionUrl](03-08-09-01-urls-auth.md) (chỉ là quyền, không phải API)
- [ListAliases](https://docs.aws.amazon.com/lambda/latest/api/API_ListAliases.html)
- [ListFunctionEventInvokeConfigs](https://docs.aws.amazon.com/lambda/latest/api/API_ListFunctionEventInvokeConfigs.html)
- [ListProvisionedConcurrencyConfigs](https://docs.aws.amazon.com/lambda/latest/api/API_ListProvisionedConcurrencyConfigs.html)
- [ListTags](https://docs.aws.amazon.com/lambda/latest/api/API_ListTags.html)
- [ListVersionsByFunction](https://docs.aws.amazon.com/lambda/latest/api/API_ListVersionsByFunction.html)
- [PublishVersion](https://docs.aws.amazon.com/lambda/latest/api/API_PublishVersion.html)
- [PutFunctionConcurrency](https://docs.aws.amazon.com/lambda/latest/api/API_PutFunctionConcurrency.html)
- [PutFunctionEventInvokeConfig](https://docs.aws.amazon.com/lambda/latest/api/API_PutFunctionEventInvokeConfig.html)
- [PutProvisionedConcurrencyConfig](https://docs.aws.amazon.com/lambda/latest/api/API_PutProvisionedConcurrencyConfig.html)
- [TagResource](https://docs.aws.amazon.com/lambda/latest/api/API_TagResource.html)
- [UntagResource](https://docs.aws.amazon.com/lambda/latest/api/API_UntagResource.html)
- [UpdateAlias](https://docs.aws.amazon.com/lambda/latest/api/API_UpdateAlias.html)
- [UpdateFunctionCode](https://docs.aws.amazon.com/lambda/latest/api/API_UpdateFunctionCode.html)
- [UpdateFunctionEventInvokeConfig](https://docs.aws.amazon.com/lambda/latest/api/API_UpdateFunctionEventInvokeConfig.html)

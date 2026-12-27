# Controlling access to Lambda layers

> Nguồn: **AWS Lambda Developer Guide — Controlling access to Lambda layers**
> <https://docs.aws.amazon.com/lambda/latest/dg/layers-permissions.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Quyền truy cập layer hoạt động thế nào](#1-quyền-truy-cập-layer-hoạt-động-thế-nào)
2. [Quyền cho người publish layer](#2-quyền-cho-người-publish-layer)
3. [Chia sẻ layer version với các account khác](#3-chia-sẻ-layer-version-với-các-account-khác)
   - [3.1. Chia sẻ layer version với một account](#31-chia-sẻ-layer-version-với-một-account)
   - [3.2. Chia sẻ layer version với một organization](#32-chia-sẻ-layer-version-với-một-organization)
   - [3.3. Chia sẻ layer version công khai](#33-chia-sẻ-layer-version-công-khai)
   - [3.4. Xem và gỡ quyền chia sẻ](#34-xem-và-gỡ-quyền-chia-sẻ)
4. [Cấp quyền dùng layer version cho người dùng layer](#4-cấp-quyền-dùng-layer-version-cho-người-dùng-layer)
5. [Dùng tag để kiểm soát quyền truy cập layer](#5-dùng-tag-để-kiểm-soát-quyền-truy-cập-layer)
   - [5.1. Truy cập dựa trên tag cho người publish layer](#51-truy-cập-dựa-trên-tag-cho-người-publish-layer)
   - [5.2. Truy cập dựa trên tag cho người dùng layer](#52-truy-cập-dựa-trên-tag-cho-người-dùng-layer)
6. [Quản trị layer trong organization](#6-quản-trị-layer-trong-organization)
   - [6.1. Chỉ cho phép layer từ các account cụ thể](#61-chỉ-cho-phép-layer-từ-các-account-cụ-thể)
   - [6.2. Ngăn principal chia sẻ layer version](#62-ngăn-principal-chia-sẻ-layer-version)
   - [6.3. Yêu cầu có layer kèm tag trước khi publish layer version](#63-yêu-cầu-có-layer-kèm-tag-trước-khi-publish-layer-version)
7. [Tham chiếu quyền cho layer](#7-tham-chiếu-quyền-cho-layer)
   - [7.1. IAM action cho layer](#71-iam-action-cho-layer)
   - [7.2. Định dạng resource ARN cho layer](#72-định-dạng-resource-arn-cho-layer)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Chủ đề này mô tả cách Lambda kiểm soát ai có thể quản lý một layer và ai có thể dùng các layer version.

Người publish layer và người dùng layer đều cần quyền:

- **Publish và chia sẻ layer** – Là người publish layer, bạn dùng identity-based policy để kiểm soát ai có thể tạo, cập nhật, gắn tag và xóa layer của bạn, và ai có thể publish layer version. Để cho các account khác dùng một layer version, bạn thêm statement vào resource-based policy của layer version đó. Để biết thêm về quyền của người publish và việc chia sẻ, xem [Quyền cho người publish layer](#2-quyền-cho-người-publish-layer) và [Chia sẻ layer version với các account khác](#3-chia-sẻ-layer-version-với-các-account-khác).
- **Dùng layer version** – Là quản trị viên trong một account sử dụng, bạn dùng identity-based policy để cho các role thêm layer version vào Event Function. Để biết thêm về quyền của người dùng layer, xem [Cấp quyền dùng layer version cho người dùng layer](#4-cấp-quyền-dùng-layer-version-cho-người-dùng-layer).

Người publish và quản trị viên cũng có thể dùng tag trên layer để kiểm soát quyền truy cập bằng attribute-based access control (ABAC). Quản trị viên bảo mật và quản trị viên organization có thể dùng service control policy (SCP) để giới hạn cách các principal tạo layer và chia sẻ layer version. Để biết thêm về kiểm soát truy cập dựa trên tag và SCP cho layer, xem [Dùng tag để kiểm soát quyền truy cập layer](#5-dùng-tag-để-kiểm-soát-quyền-truy-cập-layer) và [Quản trị layer trong organization](#6-quản-trị-layer-trong-organization).

Để xem danh sách IAM action, định dạng ARN và condition key cho layer, xem [Tham chiếu quyền cho layer](#7-tham-chiếu-quyền-cho-layer).

**💡 Giải thích thêm**

Trang này dài, nhưng đa số người chỉ cần một phần:

| Tình huống | Đọc mục |
| --- | --- |
| Layer và function cùng một account | 1 và 2 |
| Chia sẻ layer cho account khác | 3 và 4 |
| Phân quyền theo tag cho nhiều team | 5 |
| Quản trị cả organization | 6 |

## 1. Quyền truy cập layer hoạt động thế nào

**📘 Theo docs AWS**

Lambda kiểm tra hai loại quyền cho layer:

- **Quyền quản lý layer** – Các action tạo, xem, cập nhật, gắn tag và xóa layer, và các action publish, chia sẻ và xóa layer version. Chỉ account sở hữu layer mới quản lý được layer. Account khác không thể xem, cập nhật hoặc xóa layer của bạn, ngay cả khi bạn chia sẻ một layer version với account đó.
- **Quyền dùng layer version** – Để thêm một layer version vào Event Function, bên gọi cần quyền cho action `lambda:GetLayerVersion` trên ARN của layer version. Lambda kiểm tra action này cho từng layer version khi một principal gọi `CreateFunction` hoặc `UpdateFunctionConfiguration` có layer trong cấu hình Event Function.

Cách Lambda kiểm tra `lambda:GetLayerVersion` phụ thuộc vào việc Event Function và layer có cùng account hay không:

- **Cùng account** – Nếu Event Function và layer ở cùng account, một identity-based policy cho phép action là đủ.
- **Khác account** – Cả hai policy đều phải cho phép action. Identity-based policy của bên dùng phải cho phép, và resource-based policy của layer version phải cho phép với account của bên dùng.

SCP và permissions boundary cũng có thể từ chối các action này, ngay cả khi các policy khác cho phép. Để biết thêm về cách IAM đánh giá các request khác account, xem [Cross-account policy evaluation logic](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_evaluation-logic-cross-account.html) trong *IAM User Guide*.

Policy cho layer được gắn ở hai nơi:

- **Identity-based policy** – Identity-based policy gắn vào IAM user và role. Một statement có thể nêu ARN của layer, ARN của layer version, hoặc cả hai, và một điều kiện tag kiểm tra tag trên layer cho các action trên layer và trên từng layer version của nó. Để kiểm soát action trên mọi layer version của một layer, dùng một mẫu ARN của layer version như `layer:my-layer:*`.
- **Policy của layer version** – Resource-based policy chỉ tồn tại trên layer version. Bạn thêm statement vào nó bằng [AddLayerVersionPermission](https://docs.aws.amazon.com/lambda/latest/api/API_AddLayerVersionPermission.html) để chia sẻ layer version đó với các account khác. Layer không có resource-based policy, và layer cùng layer version không hỗ trợ thao tác `PutResourcePolicy`.

Các ví dụ trong chủ đề này dùng các giá trị sau:

- Account publish layer: `123456789012`
- Layer: `my-layer` ở Region `us-east-1`
- Các account sử dụng: `111122223333` và `444455556666`
- Organization: `o-a1b2c3d4e5`

## 2. Quyền cho người publish layer

**📘 Theo docs AWS**

Là người publish layer, bạn cần quyền để tạo và quản lý layer, publish và xóa layer version, quản lý tag, và chia sẻ layer version. Một số action tác động lên layer và một số tác động lên layer version:

- Các action `lambda:CreateLayer`, `lambda:GetLayer`, `lambda:UpdateLayer`, `lambda:DeleteLayer`, `lambda:PublishLayerVersion`, `lambda:ListLayerVersions` và các action gắn tag tác động lên ARN của layer.
- Các action `lambda:GetLayerVersion`, `lambda:DeleteLayerVersion`, `lambda:AddLayerVersionPermission`, `lambda:RemoveLayerVersionPermission` và `lambda:GetLayerVersionPolicy` tác động lên ARN của layer version.

Để thêm tag khi tạo layer, principal cần quyền cho cả `lambda:CreateLayer` và `lambda:TagResource`. Nếu request tạo layer không có tag, Lambda chỉ kiểm tra `lambda:CreateLayer`.

Identity-based policy sau cho phép một role trong account publish quản lý các layer có tên bắt đầu bằng `my-`, quản lý tag trên các layer đó, và publish cùng chia sẻ layer version của các layer đó.

```json
{
    "Version": "2012-10-17",		 	 	 
    "Statement": [
        {
            "Sid": "ManageLayers",
            "Effect": "Allow",
            "Action": [
                "lambda:CreateLayer",
                "lambda:GetLayer",
                "lambda:UpdateLayer",
                "lambda:DeleteLayer",
                "lambda:PublishLayerVersion",
                "lambda:ListLayerVersions",
                "lambda:TagResource",
                "lambda:UntagResource",
                "lambda:ListTags"
            ],
            "Resource": "arn:aws:lambda:us-east-1:123456789012:layer:my-*"
        },
        {
            "Sid": "ManageLayerVersions",
            "Effect": "Allow",
            "Action": [
                "lambda:GetLayerVersion",
                "lambda:DeleteLayerVersion",
                "lambda:AddLayerVersionPermission",
                "lambda:RemoveLayerVersionPermission",
                "lambda:GetLayerVersionPolicy"
            ],
            "Resource": "arn:aws:lambda:us-east-1:123456789012:layer:my-*:*"
        },
        {
            "Sid": "ListLayers",
            "Effect": "Allow",
            "Action": "lambda:ListLayers",
            "Resource": "*"
        }
    ]
}
```

Để publish một layer version từ một object trong Amazon S3, Lambda đọc object bằng credential của principal. Principal cần quyền cho action `s3:GetObject` trên object. Nếu bạn chỉ định một phiên bản object, principal cũng cần quyền cho action `s3:GetObjectVersion`. Để xem hướng dẫn publish layer version, xem [Publishing a layer version](03-16-03-creating-deleting-layers.md).

Nếu bạn publish một layer version tham chiếu tới object trong bucket của bạn thay vì copy nó, bucket policy cũng phải cấp cho Lambda service principal quyền truy cập object. Để biết thêm về storage mode này, xem [Self-managed S3 code storage](03-07-03-configuration-self-managed-storage.md).

## 3. Chia sẻ layer version với các account khác

**📘 Theo docs AWS**

Để cho các account khác dùng một layer version, thêm một statement vào resource-based policy của layer version đó bằng thao tác API [AddLayerVersionPermission](https://docs.aws.amazon.com/lambda/latest/api/API_AddLayerVersionPermission.html). Mỗi statement cấp action `lambda:GetLayerVersion`, là action duy nhất mà policy của layer version có thể cấp. Bạn không viết policy của layer version dưới dạng tài liệu JSON. Mỗi request [AddLayerVersionPermission](https://docs.aws.amazon.com/lambda/latest/api/API_AddLayerVersionPermission.html) thêm một statement, và Lambda dựng policy từ các statement đó, nên các ví dụ trong mục này dùng lệnh `add-layer-version-permission`. Bạn có thể chia sẻ một layer version theo các cách sau:

- Với một AWS account cụ thể
- Với mọi account trong một organization trong AWS Organizations
- Công khai, với mọi AWS account

Policy của layer version chỉ áp dụng cho layer version đó, nên khi bạn publish một layer version mới, hãy thêm statement vào policy của layer version mới. Layer không có resource-based policy, nên bạn không thể chia sẻ một layer hoặc cho account khác quản lý layer hay tag của layer. Policy dựa trên tag là identity-based policy hoặc SCP, nên chúng kiểm soát các principal trong account hoặc organization của chính bạn và không chia sẻ layer version với các account khác. Để biết thêm thông tin, xem [Quyền truy cập layer hoạt động thế nào](#1-quyền-truy-cập-layer-hoạt-động-thế-nào). Để xem thêm ví dụ về chia sẻ layer version, xem [Granting Lambda layer access to other accounts](03-23-02-02-04-permissions-layer-cross-account.md).

### 3.1. Chia sẻ layer version với một account

**📘 Theo docs AWS**

Lệnh sau cho phép account `111122223333` dùng phiên bản 3 của `my-layer`.

```bash
aws lambda add-layer-version-permission \
  --layer-name my-layer \
  --version-number 3 \
  --statement-id share-with-111122223333 \
  --action lambda:GetLayerVersion \
  --principal 111122223333
```

Bạn sẽ thấy output tương tự như sau:

```json
{
    "Statement": "{\"Sid\":\"share-with-111122223333\",\"Effect\":\"Allow\",\"Principal\":{\"AWS\":\"arn:aws:iam::111122223333:root\"},\"Action\":\"lambda:GetLayerVersion\",\"Resource\":\"arn:aws:lambda:us-east-1:123456789012:layer:my-layer:3\"}",
    "RevisionId": "a1b2c3d4-5678-90ab-cdef-EXAMPLE11111"
}
```

Khi bạn chia sẻ với một account, quản trị viên trong account đó quyết định user và role nào được dùng layer version.

### 3.2. Chia sẻ layer version với một organization

**📘 Theo docs AWS**

Để chia sẻ một layer version với mọi account trong một organization, đặt principal là `*` và chỉ định organization ID. Lệnh sau cho phép mọi account trong organization `o-a1b2c3d4e5` dùng phiên bản 3 của `my-layer`.

```bash
aws lambda add-layer-version-permission \
  --layer-name my-layer \
  --version-number 3 \
  --statement-id share-with-org \
  --action lambda:GetLayerVersion \
  --principal '*' \
  --organization-id o-a1b2c3d4e5
```

Lambda thêm điều kiện `aws:PrincipalOrgID` vào statement, nên chỉ các account trong organization mới dùng được layer version.

### 3.3. Chia sẻ layer version công khai

**📘 Theo docs AWS**

Để chia sẻ một layer version với mọi AWS account, đặt principal là `*` và không chỉ định organization ID.

```bash
aws lambda add-layer-version-permission \
  --layer-name my-layer \
  --version-number 3 \
  --statement-id share-publicly \
  --action lambda:GetLayerVersion \
  --principal '*'
```

> **Quan trọng**
>
> Trước khi chia sẻ một layer version công khai, hãy cân nhắc những điều sau:
>
> - Bất kỳ AWS account nào cũng có thể thêm layer version vào Event Function của họ. Bạn không biết trước ai sẽ dùng nó.
> - Các principal có quyền `lambda:GetLayerVersion` có thể tải nội dung layer về. Hãy đảm bảo layer không chứa secret, credential hoặc dữ liệu khác mà bạn không muốn chia sẻ.
> - Code của layer chạy với quyền của execution role của từng Event Function dùng nó.

**💡 Giải thích thêm**

Lệnh ở mục 3.2 và 3.3 chỉ khác nhau dòng `--organization-id`. Quên dòng này là chia sẻ cho **toàn bộ** AWS account trên thế giới.

### 3.4. Xem và gỡ quyền chia sẻ

**📘 Theo docs AWS**

Để xem resource-based policy của một layer version, chạy lệnh `get-layer-version-policy`.

```bash
aws lambda get-layer-version-policy \
  --layer-name my-layer \
  --version-number 3
```

Để gỡ một statement, chạy lệnh `remove-layer-version-permission` với statement ID.

```bash
aws lambda remove-layer-version-permission \
  --layer-name my-layer \
  --version-number 3 \
  --statement-id share-with-111122223333
```

Sau khi bạn gỡ một statement, các principal mà nó từng cho phép không thể tạo hoặc cập nhật Event Function để dùng layer version đó. Các Event Function đang dùng layer version đó vẫn tiếp tục dùng được.

## 4. Cấp quyền dùng layer version cho người dùng layer

**📘 Theo docs AWS**

Nếu bạn dùng một layer version từ một account khác, resource-based policy của layer version là chưa đủ. Quản trị viên trong account của bạn cũng phải cấp quyền cho bạn trong một identity-based policy. Để biết thêm về cách Lambda kiểm tra quyền của layer, xem [Quyền truy cập layer hoạt động thế nào](#1-quyền-truy-cập-layer-hoạt-động-thế-nào).

Identity-based policy sau dành cho một role trong account sử dụng `111122223333`. Nó cho phép role tạo và cập nhật các Event Function dùng bất kỳ layer version nào của `my-layer` trong account publish `123456789012`. Nó cũng cho phép role truyền một execution role cho Lambda.

```json
{
    "Version": "2012-10-17",		 	 	 
    "Statement": [
        {
            "Sid": "ManageFunctions",
            "Effect": "Allow",
            "Action": [
                "lambda:CreateFunction",
                "lambda:UpdateFunctionConfiguration",
                "lambda:GetFunction"
            ],
            "Resource": "arn:aws:lambda:us-east-1:111122223333:function:*"
        },
        {
            "Sid": "UseSharedLayer",
            "Effect": "Allow",
            "Action": "lambda:GetLayerVersion",
            "Resource": "arn:aws:lambda:us-east-1:123456789012:layer:my-layer:*"
        },
        {
            "Sid": "PassExecutionRole",
            "Effect": "Allow",
            "Action": "iam:PassRole",
            "Resource": "arn:aws:iam::111122223333:role/my-function-execution-role",
            "Condition": {
                "StringEquals": {
                    "iam:PassedToService": "lambda.amazonaws.com"
                }
            }
        }
    ]
}
```

Trong ví dụ này, role có thể dùng bất kỳ layer version nào của `my-layer`. Tuy nhiên, các resource-based policy của bên publish vẫn giới hạn những layer version mà role dùng được. Để giới hạn role ở các layer version cụ thể, liệt kê ARN của các layer version trong phần tử `Resource`.

Statement `PassExecutionRole` cho phép role truyền execution role của Event Function, và điều kiện `iam:PassedToService` giới hạn role chỉ được truyền execution role cho Lambda. Để biết thêm về execution role, xem [Defining Lambda Event Function permissions with an execution role](03-23-01-00-lambda-intro-execution-role.md).

Người dùng layer chỉ cần quyền cho các layer version mà họ dùng, không cần quyền cho layer. Người dùng layer không thể gọi [GetLayer](https://docs.aws.amazon.com/lambda/latest/api/API_GetLayer.html) hoặc [ListTags](https://docs.aws.amazon.com/lambda/latest/api/API_ListTags.html) trên một layer trong account khác.

## 5. Dùng tag để kiểm soát quyền truy cập layer

**📘 Theo docs AWS**

Bạn gắn tag cho layer. Khi một IAM policy có điều kiện tag, Lambda kiểm tra tag trên layer cho các action trên layer và trên từng layer version của nó. Cách này gọi là attribute-based access control (ABAC). Để biết thêm về việc thêm tag vào layer, xem [Layer tags](03-16-01-layers-resource.md). Để biết thêm về ABAC trong Lambda, xem [Using attribute-based access control in Lambda](03-23-02-03-00-attribute-based-access-control.md).

Bạn không thể gắn tag cho layer version. Với các action trên layer version, condition key `aws:ResourceTag` kiểm tra tag trên layer. Điều này gồm cả các layer version bạn đã publish trước khi tạo layer.

Lambda hỗ trợ các condition key về tag sau cho layer:

- `aws:ResourceTag/key` – Cho các action trên layer hoặc layer version.
- `aws:RequestTag/key` – Cho `lambda:CreateLayer` và `lambda:TagResource`.
- `aws:TagKeys` – Cho `lambda:CreateLayer`, `lambda:TagResource` và `lambda:UntagResource`.

> **Quan trọng**
>
> Để policy dựa trên tag hoạt động như ý muốn, hãy tạo layer trước, với các tag mà policy yêu cầu. Điều kiện tag chỉ khớp với tag trên layer. Các layer version không có layer thì không có tag để khớp, nên một statement chỉ cho phép một action khi layer có một tag cụ thể sẽ không cho phép action đó trên các layer version này. Một statement từ chối một action khi thiếu tag, như điều kiện `Null`, sẽ từ chối action đó trên các layer version này. Sau khi bạn tạo layer cho các layer version có sẵn, Lambda đánh giá điều kiện tag cho các layer version đó theo tag trên layer mới. Để biết thêm về việc tạo layer cho các layer version có sẵn, xem [Create a layer for existing layer versions](03-16-01-layers-resource.md).

### 5.1. Truy cập dựa trên tag cho người publish layer

**📘 Theo docs AWS**

Identity-based policy sau chỉ cho phép principal quản lý một layer và các layer version của nó khi layer có tag `project` khớp với tag `project` của principal. Vì `lambda:PublishLayerVersion` tác động lên ARN của layer, statement đầu tiên cũng kiểm soát ai có thể publish layer version.

```json
{
    "Version": "2012-10-17",		 	 	 
    "Statement": [
        {
            "Sid": "ManageLayersWithMatchingProjectTag",
            "Effect": "Allow",
            "Action": [
                "lambda:GetLayer",
                "lambda:UpdateLayer",
                "lambda:DeleteLayer",
                "lambda:PublishLayerVersion",
                "lambda:ListLayerVersions"
            ],
            "Resource": "arn:aws:lambda:us-east-1:123456789012:layer:*",
            "Condition": {
                "StringEquals": {
                    "aws:ResourceTag/project": "${aws:PrincipalTag/project}"
                }
            }
        },
        {
            "Sid": "ManageVersionsWithMatchingProjectTag",
            "Effect": "Allow",
            "Action": [
                "lambda:GetLayerVersion",
                "lambda:DeleteLayerVersion",
                "lambda:AddLayerVersionPermission",
                "lambda:RemoveLayerVersionPermission",
                "lambda:GetLayerVersionPolicy"
            ],
            "Resource": "arn:aws:lambda:us-east-1:123456789012:layer:*:*",
            "Condition": {
                "StringEquals": {
                    "aws:ResourceTag/project": "${aws:PrincipalTag/project}"
                }
            }
        }
    ]
}
```

Identity-based policy sau chỉ cho phép principal tạo layer nếu tên layer bắt đầu bằng giá trị tag `project` của principal và request có tag `project` khớp với tag `project` của principal. Vì request tạo layer kèm tag cũng cần `lambda:TagResource`, policy cho phép cả hai action với cùng các điều kiện.

```json
{
    "Version": "2012-10-17",		 	 	 
    "Statement": [
        {
            "Sid": "CreateLayerWithMatchingProjectTag",
            "Effect": "Allow",
            "Action": [
                "lambda:CreateLayer",
                "lambda:TagResource"
            ],
            "Resource": "arn:aws:lambda:us-east-1:123456789012:layer:${aws:PrincipalTag/project}-*",
            "Condition": {
                "StringEquals": {
                    "aws:RequestTag/project": "${aws:PrincipalTag/project}",
                    "aws:ResourceTag/project": "${aws:PrincipalTag/project}"
                },
                "ForAllValues:StringEquals": {
                    "aws:TagKeys": [
                        "project"
                    ]
                }
            }
        }
    ]
}
```

Policy dùng các điều kiện sau:

- `aws:RequestTag/project` – Request phải đặt tag `project` thành giá trị của principal.
- `aws:ResourceTag/project` – Vì statement cũng cho phép `lambda:TagResource`, điều kiện này ngăn principal gắn lại tag cho một layer có sẵn thuộc project khác. Khi bạn tạo layer, `aws:ResourceTag` dùng các tag trong request, nên điều kiện này không chặn request tạo.
- `aws:TagKeys` – Request chỉ được chứa tag `project`. Nếu bạn tạo layer bằng CloudFormation, request cũng có thể chứa các tag ở mức stack. Hãy thêm các tag key đó vào danh sách. Condition key này không gồm các tag key bắt đầu bằng `aws:`, như các tag `aws:cloudformation:*` mà CloudFormation thêm vào, nên bạn không cần liệt kê chúng.

Phần tử `Resource` giới hạn principal ở các tên layer bắt đầu bằng giá trị tag `project` của principal, như `project-a-my-layer` với principal có tag `project=project-a`. Giới hạn tên quan trọng vì principal có thể tạo layer cho các layer version có sẵn chưa có layer sẽ kiểm soát layer và toàn bộ các layer version đó. Đừng thay giới hạn tên bằng `layer:*` trừ khi bạn tin tưởng principal với mọi tên layer trong account. Giới hạn tên chỉ tách biệt được các project nếu không có giá trị tag `project` nào, kèm theo một dấu gạch nối, là phần đầu tên layer của project khác. Ví dụ, principal có tag `project=project` khớp với `project-a-my-layer`.

### 5.2. Truy cập dựa trên tag cho người dùng layer

**📘 Theo docs AWS**

Trong account sở hữu layer, bạn có thể dùng tag để kiểm soát những layer version nào principal được thêm vào Event Function. Identity-based policy sau chỉ cho phép principal dùng một layer version trong account `123456789012` nếu layer có tag `approved` với giá trị `true`. Để đảm bảo điều kiện có hiệu lực, hãy xác minh rằng không có statement nào khác, kể cả policy của layer version chia sẻ layer version với organization của bạn hoặc công khai, cấp cho principal `lambda:GetLayerVersion` trên các layer version đó. Gắn policy vào các IAM user hoặc role tạo và cập nhật Event Function, như với bất kỳ identity-based policy nào. Đây không phải resource-based policy, và bạn không áp dụng nó lên layer.

```json
{
    "Version": "2012-10-17",		 	 	 
    "Statement": [
        {
            "Sid": "UseApprovedLayers",
            "Effect": "Allow",
            "Action": "lambda:GetLayerVersion",
            "Resource": "arn:aws:lambda:us-east-1:123456789012:layer:*:*",
            "Condition": {
                "StringEquals": {
                    "aws:ResourceTag/approved": "true"
                }
            }
        }
    ]
}
```

Ví dụ này áp dụng cho các layer trong account của chính bạn. Để kiểm soát những layer version từ các account khác mà principal được dùng, dùng condition key `lambda:Layer`, như trong [Chỉ cho phép layer từ các account cụ thể](#61-chỉ-cho-phép-layer-từ-các-account-cụ-thể).

## 6. Quản trị layer trong organization

**📘 Theo docs AWS**

Một layer version bạn chia sẻ có thể chứa code, file và dữ liệu từ organization của bạn. Các Event Function dùng layer version đó có thể đọc nội dung của nó, kể cả Event Function trong các account khác. Các Event Function dùng layer version từ một account khác sẽ chạy code của account đó với quyền của execution role của chúng.

Nếu bạn là quản trị viên bảo mật hoặc quản trị viên organization, bạn có thể dùng SCP để kiểm soát những layer version nào principal trong organization được dùng, cách principal chia sẻ layer version, và cách principal tạo layer.

SCP không cấp quyền. Chúng chỉ giới hạn các quyền mà policy khác cấp. SCP không ảnh hưởng tới các principal trong management account của organization. Để biết thêm về SCP, xem [Service control policies (SCPs)](https://docs.aws.amazon.com/organizations/latest/userguide/orgs_manage_policies_scps.html) trong *AWS Organizations User Guide*.

### 6.1. Chỉ cho phép layer từ các account cụ thể

**📘 Theo docs AWS**

Để kiểm soát những layer version nào principal được thêm vào Event Function, dùng condition key `lambda:Layer` với các action `lambda:CreateFunction` và `lambda:UpdateFunctionConfiguration`. Condition key này chứa ARN của các layer version trong request. SCP sau từ chối các request có layer version từ bất kỳ account nào ngoài `123456789012` hoặc `999988887777`.

```json
{
    "Version": "2012-10-17",		 	 	 
    "Statement": [
        {
            "Sid": "DenyLayersFromOtherAccounts",
            "Effect": "Deny",
            "Action": [
                "lambda:CreateFunction",
                "lambda:UpdateFunctionConfiguration"
            ],
            "Resource": "*",
            "Condition": {
                "ForAnyValue:StringNotLike": {
                    "lambda:Layer": [
                        "arn:aws:lambda:*:123456789012:layer:*:*",
                        "arn:aws:lambda:*:999988887777:layer:*:*"
                    ]
                }
            }
        }
    ]
}
```

SCP này từ chối một request nếu có bất kỳ layer version nào trong request đến từ account không có trong danh sách. Các request không có tham số `Layers` không bị ảnh hưởng. Tham số `Layers` thay toàn bộ danh sách layer version của Event Function. Do đó, SCP từ chối một request có tham số `Layers` nếu bất kỳ layer version nào trong danh sách đến từ account khác, kể cả layer version mà Event Function đang dùng.

Các layer version do AWS hoặc đối tác publish nằm trong các account do AWS hoặc đối tác sở hữu. Để cho phép các layer version đó, thêm các account đó vào danh sách. Các ARN trong ví dụ dùng partition `aws`. Nếu organization của bạn ở partition khác, hãy dùng partition đó trong ARN.

Để miễn trừ một role, thêm condition key `aws:PrincipalArn` với toán tử `ArnNotLike`, như trong mục tiếp theo. Để biết thêm về việc dùng `lambda:Layer` trong identity-based policy, xem [Granting users access to a Lambda layer](03-23-02-01-02-permissions-user-layer.md).

### 6.2. Ngăn principal chia sẻ layer version

**📘 Theo docs AWS**

Để ngăn principal chia sẻ layer version công khai hoặc với các account khác, từ chối action `lambda:AddLayerVersionPermission`. SCP sau từ chối action này với mọi principal trừ role `PlatformLayerAdmin`.

```json
{
    "Version": "2012-10-17",		 	 	 
    "Statement": [
        {
            "Sid": "DenyLayerSharingExceptPlatformRole",
            "Effect": "Deny",
            "Action": "lambda:AddLayerVersionPermission",
            "Resource": "*",
            "Condition": {
                "ArnNotLike": {
                    "aws:PrincipalArn": "arn:aws:iam::*:role/PlatformLayerAdmin"
                }
            }
        }
    ]
}
```

Một principal trong bất kỳ account nào có thể tạo role tên `PlatformLayerAdmin` sẽ vượt qua được SCP này. Hãy kiểm soát chặt chẽ ai có thể tạo và assume một role được miễn trừ. Ví dụ, chỉ định account ID trong ARN của role thay vì `*`. Để biết thêm về condition key này, xem [aws:PrincipalArn](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_condition-keys.html#condition-keys-principalarn) trong *IAM User Guide*.

[AddLayerVersionPermission](https://docs.aws.amazon.com/lambda/latest/api/API_AddLayerVersionPermission.html) là thao tác duy nhất thêm statement vào policy của layer version. Resource type `AWS::Lambda::LayerVersionPermission` trong CloudFormation dùng cùng action này, và layer cùng layer version không hỗ trợ thao tác `PutResourcePolicy`, nên SCP này bao trùm mọi cách chia sẻ layer version. SCP không gỡ các statement đã có. Để dừng việc chia sẻ hiện có, gỡ các statement đó bằng [RemoveLayerVersionPermission](https://docs.aws.amazon.com/lambda/latest/api/API_RemoveLayerVersionPermission.html). Từ chối `lambda:GetLayerVersion` không dừng được việc chia sẻ với các account ngoài organization, vì SCP chỉ giới hạn các principal trong organization của bạn.

### 6.3. Yêu cầu có layer kèm tag trước khi publish layer version

**📘 Theo docs AWS**

SCP sau yêu cầu có tag `team` trên layer, nên principal phải tạo một layer, kèm tag đó, trước khi publish layer version với tên layer đó. SCP này có ba statement, làm những việc sau:

- Từ chối các request tạo layer trừ khi request có tag `team`.
- Từ chối các request publish layer version trừ khi layer có tag `team`. Các layer version không có layer thì không có tag, nên statement này cũng từ chối các request publish layer version với bất kỳ tên layer nào chưa có layer.
- Từ chối các request gỡ tag `team`.

```json
{
    "Version": "2012-10-17",		 	 	 
    "Statement": [
        {
            "Sid": "DenyCreateLayerWithoutTeamTag",
            "Effect": "Deny",
            "Action": "lambda:CreateLayer",
            "Resource": "*",
            "Condition": {
                "Null": {
                    "aws:RequestTag/team": "true"
                }
            }
        },
        {
            "Sid": "DenyPublishToLayersWithoutTeamTag",
            "Effect": "Deny",
            "Action": "lambda:PublishLayerVersion",
            "Resource": "*",
            "Condition": {
                "Null": {
                    "aws:ResourceTag/team": "true"
                }
            }
        },
        {
            "Sid": "DenyRemovingTeamTag",
            "Effect": "Deny",
            "Action": "lambda:UntagResource",
            "Resource": "arn:aws:lambda:*:*:layer:*",
            "Condition": {
                "ForAnyValue:StringEquals": {
                    "aws:TagKeys": [
                        "team"
                    ]
                }
            }
        }
    ]
}
```

> **Quan trọng**
>
> Trước khi áp dụng statement thứ hai, hãy tạo layer kèm tag `team` cho từng tên layer có layer version nhưng không có layer. Nếu không, principal không publish được layer version mới với các tên layer đó.
>
> Sau khi áp dụng statement thứ hai, hãy tạo mỗi layer mới kèm tag `team` trước khi publish layer version đầu tiên. Dùng thao tác `CreateLayer` hoặc resource type `AWS::Lambda::Layer`. Các request publish layer version với một tên layer chưa có layer sẽ bị từ chối.

## 7. Tham chiếu quyền cho layer

**📘 Theo docs AWS**

Mục này liệt kê các IAM action, định dạng resource ARN và condition key cho layer.

### 7.1. IAM action cho layer

**📘 Theo docs AWS**

Bảng sau liệt kê các IAM action cho layer, resource type mà mỗi action tác động lên, các condition key về tag mà mỗi action hỗ trợ, và ai thường dùng mỗi action.

| Action | Resource type | Condition key về tag | Người dùng |
| --- | --- | --- | --- |
| lambda:ListLayers | \* | Không có | Người publish layer |
| lambda:CreateLayer | Layer | aws:RequestTag, aws:TagKeys, aws:ResourceTag | Người publish layer |
| lambda:GetLayer, lambda:UpdateLayer, lambda:DeleteLayer | Layer | aws:ResourceTag | Người publish layer |
| lambda:PublishLayerVersion, lambda:ListLayerVersions | Layer | aws:ResourceTag | Người publish layer |
| lambda:TagResource | Layer | aws:RequestTag, aws:TagKeys, aws:ResourceTag | Người publish layer |
| lambda:UntagResource | Layer | aws:TagKeys, aws:ResourceTag | Người publish layer |
| lambda:ListTags | Layer | aws:ResourceTag | Người publish layer |
| lambda:DeleteLayerVersion, lambda:AddLayerVersionPermission, lambda:RemoveLayerVersionPermission, lambda:GetLayerVersionPolicy | Layer version | aws:ResourceTag (kiểm tra tag trên layer) | Người publish layer |
| lambda:GetLayerVersion | Layer version | aws:ResourceTag (kiểm tra tag trên layer) | Người publish layer, và người dùng layer để thêm layer version vào Event Function |

Action `lambda:GetLayerVersion` cũng kiểm soát quyền truy cập thao tác API [GetLayerVersionByArn](https://docs.aws.amazon.com/lambda/latest/api/API_GetLayerVersionByArn.html). Các action `lambda:PutResourcePolicy`, `lambda:GetResourcePolicy` và `lambda:DeleteResourcePolicy` không áp dụng cho layer hoặc layer version.

### 7.2. Định dạng resource ARN cho layer

**📘 Theo docs AWS**

Bảng sau cho thấy định dạng ARN của từng resource type. Bạn có thể dùng ký tự đại diện `*` để khớp mọi layer hoặc mọi layer version của một layer. Trong IAM policy, ký tự đại diện `*` cũng khớp dấu hai chấm, nên một mẫu layer như `layer:*` cũng khớp với ARN của layer version. Để giữ một statement ở một resource type, chỉ liệt kê các action của resource type đó trong statement.

| Resource type | Định dạng ARN | Ví dụ dùng ký tự đại diện |
| --- | --- | --- |
| Layer | arn:aws:lambda:*region*:*account-id*:layer:*layer-name* | arn:aws:lambda:us-east-1:123456789012:layer:\* |
| Layer version | arn:aws:lambda:*region*:*account-id*:layer:*layer-name*:*version-number* | arn:aws:lambda:us-east-1:123456789012:layer:my-layer:\* |

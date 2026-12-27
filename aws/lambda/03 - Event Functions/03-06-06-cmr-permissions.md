# Sharing and controlling access to customer-managed runtimes

> Nguồn: **AWS Lambda Developer Guide — Sharing and controlling access to customer-managed runtimes**
> <https://docs.aws.amazon.com/lambda/latest/dg/cmr-permissions.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Quyền truy cập customer-managed runtime hoạt động như thế nào](#1-quyền-truy-cập-customer-managed-runtime-hoạt-động-như-thế-nào)
2. [Chia sẻ customer-managed runtime](#2-chia-sẻ-customer-managed-runtime)
3. [Cấp cho consumer permission dùng runtime được chia sẻ](#3-cấp-cho-consumer-permission-dùng-runtime-được-chia-sẻ)
4. [Chặn runtime không đáng tin cậy trong tổ chức](#4-chặn-runtime-không-đáng-tin-cậy-trong-tổ-chức)
5. [Kiểm soát ai được tạo và chia sẻ runtime](#5-kiểm-soát-ai-được-tạo-và-chia-sẻ-runtime)
6. [Tham chiếu permission cho customer-managed runtime](#6-tham-chiếu-permission-cho-customer-managed-runtime)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Chủ đề này mô tả cách Lambda kiểm soát ai được dùng một customer-managed runtime.

Để chia sẻ runtime và cho các tài khoản khác dùng nó, publisher và consumer mỗi bên cấu hình permission:

- **Chia sẻ runtime** – Với vai trò runtime publisher, bạn gắn một resource-based policy vào runtime để kiểm soát tài khoản nào được dùng nó. Để biết thêm, gồm cả cách thu hồi quyền truy cập runtime, xem [Chia sẻ customer-managed runtime](#2-chia-sẻ-customer-managed-runtime).
- **Cấp permission cho consumer** – Với vai trò administrator trong tài khoản consumer, bạn dùng identity-based policy để cho các role cấu hình function dùng runtime được chia sẻ. Xem thêm [mục 3](#3-cấp-cho-consumer-permission-dùng-runtime-được-chia-sẻ).

Để quản trị customer-managed runtime trên toàn tổ chức, security administrator và organization administrator có thể làm các việc sau:

- **Kiểm soát principal trong tổ chức được dùng runtime nào** – Với vai trò security administrator hoặc organization administrator, bạn dùng service control policy (SCP) để chặn những runtime bạn không tin tưởng. Xem thêm [mục 4](#4-chặn-runtime-không-đáng-tin-cậy-trong-tổ-chức).
- **Kiểm soát principal được tạo gì và chia sẻ gì ra ngoài tổ chức** – Với vai trò security administrator hoặc organization administrator, bạn dùng SCP để giới hạn principal nào được tạo hoặc chia sẻ runtime. Chia sẻ runtime ra ngoài tổ chức là một đường mà dữ liệu có thể rời khỏi tổ chức của bạn. Xem thêm [mục 5](#5-kiểm-soát-ai-được-tạo-và-chia-sẻ-runtime).

Để xem danh sách IAM action, các định dạng Amazon Resource Name (ARN) và condition key cho customer-managed runtime, xem [mục 6](#6-tham-chiếu-permission-cho-customer-managed-runtime).

## 1. Quyền truy cập customer-managed runtime hoạt động như thế nào

**📘 Theo docs AWS**

Để cấu hình một Lambda Event Function dùng customer-managed runtime, bên gọi cần permission cho một trong các IAM action sau:

- `lambda:AssociateRuntimeAlias` – Cho bên gọi cấu hình function dùng một runtime alias. Resource là alias ARN.
- `lambda:AssociateRuntimeVersion` – Cho bên gọi đặt function về một runtime version cụ thể bằng [runtime update mode Manual](03-06-03-cmr-using.md). Resource là runtime version ARN.

Các action này không tương ứng với thao tác API nào. Thay vào đó, Lambda kiểm tra chúng khi một principal gửi một trong các request sau:

- `CreateFunction` hoặc `UpdateFunctionConfiguration`, có runtime alias trong runtime configuration của function
- `PutRuntimeManagementConfig`, để đặt function về một runtime version cụ thể

Permission cho `lambda:AssociateRuntimeAlias` ngầm cấp quyền truy cập runtime version mà alias trỏ tới. Để cấu hình function dùng alias, principal không cần `lambda:AssociateRuntimeVersion` cho bất kỳ runtime version nào. Ngoại lệ duy nhất là explicit deny: nếu một policy deny `lambda:AssociateRuntimeVersion` trên version mà alias trỏ tới tại thời điểm gửi request, request thất bại.

Lambda không kiểm tra lại các permission này khi nó gọi function. Lambda cũng không kiểm tra khi publisher trỏ alias tới runtime version mới. Do đó, thay đổi policy chỉ ảnh hưởng tới function mới và những thay đổi trong runtime configuration của function. Chúng không ảnh hưởng tới các function đã dùng runtime. Xem thêm [Thu hồi quyền truy cập runtime](#29-thu-hồi-quyền-truy-cập-runtime).

Cách Lambda kiểm tra các action này phụ thuộc vào việc function và runtime có ở cùng tài khoản không:

- **Cùng tài khoản** – Nếu function và runtime ở cùng tài khoản, một identity-based policy hoặc một resource-based policy phải cho phép các action. Bạn không cần cả hai.
- **Khác tài khoản** – Nếu function và runtime ở hai tài khoản khác nhau, cả hai policy phải cho phép các action. Identity-based policy của consumer phải cho phép chúng. Resource-based policy của runtime cũng phải cho phép chúng với tài khoản của consumer.

Service control policy (SCP) và permissions boundary cũng có thể deny các action này, kể cả khi các policy khác cho phép. Để biết thêm về cách IAM đánh giá request khác tài khoản, xem [Cross-account policy evaluation logic](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_evaluation-logic-cross-account.html) trong *IAM User Guide*.

Runtime consumer không cần quyền truy cập các image Amazon Elastic Container Registry (Amazon ECR) mà publisher dùng để build runtime version. Xem thêm [Runtime versions](03-06-02-01-cmr-versions.md).

**💡 Giải thích thêm**

| Function và runtime | Identity-based policy | Resource-based policy của runtime |
| --- | --- | --- |
| Cùng tài khoản | Một trong hai là đủ | Một trong hai là đủ |
| Khác tài khoản | Bắt buộc | Bắt buộc |

## 2. Chia sẻ customer-managed runtime

**📘 Theo docs AWS**

Để chia sẻ runtime với các tài khoản khác, gắn một resource-based policy vào chính runtime, không phải vào từng alias hay version. Trong mỗi statement, phần tử `Resource` quy định principal được dùng những alias và version nào.

Bạn có thể chia sẻ runtime theo các cách sau:

- Với các tài khoản AWS cụ thể
- Với mọi tài khoản trong một tổ chức ở AWS Organizations
- Với mọi tài khoản trong một organizational unit (OU)
- Công khai, với mọi tài khoản AWS

Trong mỗi statement, cấp action `lambda:AssociateRuntimeAlias` cho các alias mà bạn muốn consumer dùng. Để cho consumer đặt function về các version cụ thể, cấp thêm `lambda:AssociateRuntimeVersion` cho các version đó.

Bạn cũng có thể cấp các action đọc để consumer xem được chi tiết runtime bằng AWS CLI hoặc Lambda API. Các action này gồm `lambda:GetRuntime`, `lambda:GetRuntimeAlias`, `lambda:ListRuntimeAliases`, `lambda:GetRuntimeVersion` và `lambda:ListRuntimeVersions`. Consumer không cần các action đọc này để cấu hình function nếu họ biết runtime ARN và tên alias. Tuy nhiên, chúng tôi khuyến nghị bạn cấp các action đọc để consumer làm được những việc sau:

- Liệt kê các runtime alias và đọc mô tả từng alias để chọn alias cho function.
- Xem vòng đời phát hành của từng runtime alias để lên kế hoạch cho deprecation. Nếu alias không có vòng đời riêng, alias hiển thị vòng đời mà publisher đặt trên runtime. Xem thêm [How runtime consumers see the lifecycle](03-06-08-cmr-lifecycle.md).
- Đọc mô tả và thông tin license của runtime.
- Liệt kê các runtime version và đọc release notes của từng version.

Response của `GetRuntimeVersion` có trường `ResolvedUri`, chứa Amazon ECR image URI của runtime version. Consumer được bạn cấp `lambda:GetRuntimeVersion` có thể thấy image URI, trong đó có account ID và tên repository của bạn. Chỉ riêng image URI không cho consumer quyền truy cập image.

Resource-based policy của runtime chỉ áp dụng trong AWS Region của runtime. Để chia sẻ runtime ở nhiều Region, gắn policy vào runtime ở từng Region. Xem thêm [Deploying runtimes in multiple Regions](03-06-07-cmr-multi-region.md).

Các ví dụ trong mục này dùng các giá trị sau:

- Tài khoản runtime publisher: `123456789012`
- Runtime: `companyphp8` ở Region `us-east-1`, có các alias `dev`, `test` và `prod`
- Các tài khoản consumer: `111122223333` và `444455556666`
- Tổ chức: `o-a1b2c3d4e5`

### 2.1 Chia sẻ runtime với các tài khoản cụ thể

Để chia sẻ runtime với các tài khoản cụ thể, liệt kê các tài khoản trong phần tử `Principal`. Policy sau cho tài khoản `111122223333` và `444455556666` dùng mọi alias và version của runtime `companyphp8`. Statement thứ hai cho các tài khoản này xem chi tiết runtime cùng các alias và version của nó.

```json
{
    "Version": "2012-10-17",
    "Statement": [
        {
            "Sid": "AllowAccountsToUseRuntime",
            "Effect": "Allow",
            "Principal": {
                "AWS": [
                    "arn:aws:iam::111122223333:root",
                    "arn:aws:iam::444455556666:root"
                ]
            },
            "Action": [
                "lambda:AssociateRuntimeAlias",
                "lambda:AssociateRuntimeVersion"
            ],
            "Resource": [
                "arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8/alias/*",
                "arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8/version/*"
            ]
        },
        {
            "Sid": "AllowAccountsToViewRuntimeDetails",
            "Effect": "Allow",
            "Principal": {
                "AWS": [
                    "arn:aws:iam::111122223333:root",
                    "arn:aws:iam::444455556666:root"
                ]
            },
            "Action": [
                "lambda:GetRuntime",
                "lambda:ListRuntimeAliases",
                "lambda:ListRuntimeVersions",
                "lambda:GetRuntimeAlias",
                "lambda:GetRuntimeVersion"
            ],
            "Resource": [
                "arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8",
                "arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8/alias/*",
                "arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8/version/*"
            ]
        }
    ]
}
```

Khi bạn chia sẻ với account root principal, một administrator trong tài khoản đó quyết định user và role nào trong tài khoản được dùng runtime. Administrator cấp quyền bằng identity-based policy. Xem thêm [mục 3](#3-cấp-cho-consumer-permission-dùng-runtime-được-chia-sẻ).

### 2.2 Chia sẻ runtime với một tổ chức

Để chia sẻ runtime với mọi tài khoản trong một tổ chức, đặt `Principal` thành `*` và thêm condition key `aws:PrincipalOrgID`. Policy sau cho mọi tài khoản trong tổ chức `o-a1b2c3d4e5` dùng mọi alias và version của runtime.

```json
{
    "Version": "2012-10-17",
    "Statement": [
        {
            "Sid": "AllowOrganizationToUseRuntime",
            "Effect": "Allow",
            "Principal": "*",
            "Action": [
                "lambda:AssociateRuntimeAlias",
                "lambda:AssociateRuntimeVersion"
            ],
            "Resource": [
                "arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8/alias/*",
                "arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8/version/*"
            ],
            "Condition": {
                "StringEquals": {
                    "aws:PrincipalOrgID": "o-a1b2c3d4e5"
                }
            }
        }
    ]
}
```

Các tài khoản gia nhập tổ chức sau này tự động có quyền truy cập. Các tài khoản rời tổ chức không còn cấu hình được function dùng runtime. Những function họ đã cấu hình vẫn tiếp tục hoạt động. Xem thêm [aws:PrincipalOrgID](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_condition-keys.html#condition-keys-principalorgid) trong *IAM User Guide*.

### 2.3 Chia sẻ runtime với một organizational unit

Để chia sẻ runtime với các tài khoản trong một OU, dùng condition key `aws:PrincipalOrgPaths`. Policy sau cho các tài khoản trong OU `ou-ab12-11111111` và các OU con của nó dùng mọi alias và version của runtime.

```json
{
    "Version": "2012-10-17",
    "Statement": [
        {
            "Sid": "AllowOrganizationalUnitToUseRuntime",
            "Effect": "Allow",
            "Principal": "*",
            "Action": [
                "lambda:AssociateRuntimeAlias",
                "lambda:AssociateRuntimeVersion"
            ],
            "Resource": [
                "arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8/alias/*",
                "arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8/version/*"
            ],
            "Condition": {
                "ForAnyValue:StringLike": {
                    "aws:PrincipalOrgPaths": "o-a1b2c3d4e5/r-ab12/ou-ab12-11111111/*"
                }
            }
        }
    ]
}
```

OU path gồm organization ID, root ID và từng OU ID trên đường dẫn. Ký tự đại diện ở cuối đường dẫn khớp với OU đó và mọi OU con của nó. Xem thêm [aws:PrincipalOrgPaths](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_condition-keys.html#condition-keys-principalorgpaths) trong *IAM User Guide*.

### 2.4 Chia sẻ runtime công khai

Để chia sẻ runtime với mọi tài khoản AWS, đặt `Principal` thành `*` và không thêm condition. Runtime publisher bên thứ ba có thể dùng cách này để publish runtime cho bất kỳ khách hàng Lambda nào. Policy sau cho bất kỳ tài khoản nào dùng alias `prod` của runtime.

```json
{
    "Version": "2012-10-17",
    "Statement": [
        {
            "Sid": "AllowPublicUseOfProdAlias",
            "Effect": "Allow",
            "Principal": "*",
            "Action": "lambda:AssociateRuntimeAlias",
            "Resource": "arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8/alias/prod"
        }
    ]
}
```

> **Quan trọng**
>
> Trước khi chia sẻ runtime công khai, cân nhắc những điều sau:
>
> - Bất kỳ tài khoản AWS nào cũng có thể cấu hình function dùng runtime. Bạn không biết trước consumer của mình là ai.
> - Mỗi bản cập nhật runtime bạn rollout đều tới mọi function của consumer. Code của runtime chạy với permission của execution role của từng function consumer. Bạn chịu trách nhiệm giữ cho runtime an toàn và tương thích ngược.
> - Metric của runtime gồm cả hoạt động từ function trong các tài khoản consumer.
> - Nếu sau đó bạn gỡ quyền truy cập công khai, các function đã dùng runtime vẫn tiếp tục dùng nó. Để các function đó ngừng dùng runtime, bạn phải xóa alias hoặc version mà chúng dùng. Việc này làm hỏng các function đó. Xem thêm [Thu hồi quyền truy cập runtime](#29-thu-hồi-quyền-truy-cập-runtime).

### 2.5 Chỉ chia sẻ một số alias hoặc version

Bạn không bắt buộc phải chia sẻ mọi alias của runtime. Ví dụ, bạn có thể dùng alias `dev` và `test` để test nội bộ và chỉ chia sẻ alias `prod`. Để làm vậy, chỉ liệt kê các alias bạn muốn chia sẻ trong phần tử `Resource`.

Bạn cũng có thể giới hạn consumer được đặt function về những version nào. Để làm vậy, liệt kê các version ARN cho action `lambda:AssociateRuntimeVersion`. Policy sau cho tài khoản `111122223333` và `444455556666` chỉ dùng alias `prod`. Nó cũng cho họ đặt function về version `v8.3.0` và `v8.3.1`.

```json
{
    "Version": "2012-10-17",
    "Statement": [
        {
            "Sid": "AllowProdAliasOnly",
            "Effect": "Allow",
            "Principal": {
                "AWS": [
                    "arn:aws:iam::111122223333:root",
                    "arn:aws:iam::444455556666:root"
                ]
            },
            "Action": "lambda:AssociateRuntimeAlias",
            "Resource": "arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8/alias/prod"
        },
        {
            "Sid": "AllowPinningToReleasedVersions",
            "Effect": "Allow",
            "Principal": {
                "AWS": [
                    "arn:aws:iam::111122223333:root",
                    "arn:aws:iam::444455556666:root"
                ]
            },
            "Action": "lambda:AssociateRuntimeVersion",
            "Resource": [
                "arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8/version/v8.3.0",
                "arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8/version/v8.3.1"
            ]
        }
    ]
}
```

Với policy này, consumer không dùng được alias `dev` hoặc `test`. Họ cũng không đặt được function về các version khác, như những version bạn vẫn đang test. Khi phát hành version mới, bạn có thể thêm ARN của nó vào policy.

### 2.6 Kết hợp các quy tắc chia sẻ

Một policy có thể có nhiều statement. Mỗi statement có thể cấp quyền khác nhau cho các principal khác nhau. Policy sau cấp hai mức truy cập:

- Mọi tài khoản trong tổ chức `o-a1b2c3d4e5` dùng được mọi alias và version.
- Tài khoản đối tác `444455556666`, nằm ngoài tổ chức, chỉ dùng được alias `prod`.

```json
{
    "Version": "2012-10-17",
    "Statement": [
        {
            "Sid": "AllowOrganizationAllAliasesAndVersions",
            "Effect": "Allow",
            "Principal": "*",
            "Action": [
                "lambda:AssociateRuntimeAlias",
                "lambda:AssociateRuntimeVersion"
            ],
            "Resource": [
                "arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8/alias/*",
                "arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8/version/*"
            ],
            "Condition": {
                "StringEquals": {
                    "aws:PrincipalOrgID": "o-a1b2c3d4e5"
                }
            }
        },
        {
            "Sid": "AllowPartnerProdAliasOnly",
            "Effect": "Allow",
            "Principal": {
                "AWS": "arn:aws:iam::444455556666:root"
            },
            "Action": "lambda:AssociateRuntimeAlias",
            "Resource": "arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8/alias/prod"
        }
    ]
}
```

### 2.7 Gắn, xem và gỡ resource-based policy của runtime

Bạn có thể quản lý resource-based policy của runtime bằng Lambda console hoặc AWS CLI. Bạn cần permission cho các action `lambda:PutResourcePolicy`, `lambda:GetResourcePolicy` và `lambda:DeleteResourcePolicy` trên runtime.

Khi bạn gắn policy, policy mới thay thế policy hiện có của runtime. Để thêm hoặc đổi một statement, trước tiên xem policy hiện có. Sau đó sửa policy và gắn policy đầy đủ, để không gỡ mất quyền truy cập mà consumer đang dựa vào. Để tránh ghi đè những thay đổi được thực hiện sau khi bạn xem policy, truyền revision ID từ `get-resource-policy` trong tùy chọn `--revision-id`. Nếu policy đã thay đổi, lệnh thất bại.

**Để xem hoặc sửa resource-based policy của runtime (console)**

1. Mở [trang Runtimes](https://console.aws.amazon.com/lambda/home#/runtimes) của Lambda console.
2. Chọn tên của runtime.
3. Chọn tab **Sharing permissions**.

   Bảng **Resource-based policy** hiển thị policy hiện tại của runtime.

4. Để đổi policy, chọn **Edit**.
5. Trong JSON editor, sửa policy.
6. Chọn **Save**.

**Để gắn resource-based policy vào runtime (AWS CLI)**

1. Lưu policy vào file tên `policy.json`. Để xem các policy ví dụ, xem [Chia sẻ customer-managed runtime](#2-chia-sẻ-customer-managed-runtime).
2. Để gắn policy, chạy lệnh sau. Ở `--resource-arn`, chỉ định runtime ARN. Lệnh này thay thế mọi policy hiện có trên runtime.

```bash
aws lambda put-resource-policy \
  --resource-arn arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8 \
  --policy file://policy.json
```

**Để xem resource-based policy của runtime (AWS CLI)**

- Chạy lệnh sau.

```bash
aws lambda get-resource-policy \
  --resource-arn arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8
```

**Để gỡ resource-based policy của runtime (AWS CLI)**

- Chạy lệnh sau.

```bash
aws lambda delete-resource-policy \
  --resource-arn arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8
```

Sau khi bạn gỡ policy, chỉ tài khoản của bạn cấu hình được function mới dùng runtime. Thay đổi này không ảnh hưởng tới function ở các tài khoản khác đã dùng runtime. Xem thêm [Thu hồi quyền truy cập runtime](#29-thu-hồi-quyền-truy-cập-runtime).

### 2.8 Dùng tag để kiểm soát truy cập runtime

Bạn có thể thêm tag vào runtime. Runtime version và runtime alias không hỗ trợ tag. Bạn có thể dùng tag trong IAM policy để kiểm soát truy cập runtime. Cách này gọi là attribute-based access control (ABAC). Để biết thêm về việc thêm tag vào runtime, xem [Creating a runtime](03-06-02-00-cmr-create.md). Để biết thêm về ABAC trong Lambda, xem [Using attribute-based access control in Lambda](03-23-02-03-00-attribute-based-access-control.md).

Với runtime version và alias, `aws:ResourceTag` dùng tag trên runtime.

Identity-based policy sau cho một principal chỉ dùng runtime alias và runtime version của những runtime có tag `approved` với giá trị `true`.

```json
{
    "Version": "2012-10-17",
    "Statement": [
        {
            "Sid": "UseApprovedRuntimes",
            "Effect": "Allow",
            "Action": [
                "lambda:AssociateRuntimeAlias",
                "lambda:AssociateRuntimeVersion"
            ],
            "Resource": "*",
            "Condition": {
                "StringEquals": {
                    "aws:ResourceTag/approved": "true"
                }
            }
        }
    ]
}
```

### 2.9 Thu hồi quyền truy cập runtime

Để thu hồi quyền truy cập một runtime được chia sẻ, gỡ hoặc thu hẹp các statement trong resource-based policy của runtime. Principal bị mất quyền không thể tạo hoặc cập nhật function để dùng các alias mà policy không còn cho phép. Họ cũng không thể đặt function về các version mà policy không còn cho phép.

Trước khi thu hồi quyền truy cập một runtime alias hoặc version, dùng metric `RuntimeInvocations` để kiểm tra alias hoặc version đó nhận bao nhiêu function invocation. Xem thêm [Check usage before you delete or deprecate](03-06-05-cmr-monitoring.md).

Thu hồi quyền truy cập không ảnh hưởng tới các function đã dùng runtime. Lambda chỉ kiểm tra các action `Associate` khi một principal cấu hình function dùng một runtime alias, hoặc đặt function về một runtime version cụ thể. Lambda không kiểm tra các action `Associate` khi nó gọi function. Các function đó tiếp tục chạy. Function dùng alias cũng tiếp tục dùng version mà alias trỏ tới, kể cả các version mới mà sau này bạn trỏ alias tới.

Để các function hiện có ngừng dùng runtime, bạn phải xóa runtime alias hoặc runtime version mà chúng dùng. Xem thêm [Deleting and restoring runtimes](03-06-09-cmr-delete.md).

> **Cảnh báo**
>
> Nếu bạn xóa một runtime alias hoặc runtime version, các function dùng nó sẽ hỏng ở mọi tài khoản. Các execution environment hiện có tiếp tục xử lý invocation, nhưng những invocation cần cold start sẽ thất bại. Điều này ảnh hưởng tới function ở runtime update mode **Auto** sau khi bạn xóa alias của chúng. Nó ảnh hưởng tới function ở mode **Function update** hoặc **Manual** sau khi bạn xóa version mà chúng dùng. Trước khi xóa runtime alias hoặc version, thông báo cho consumer. Xem thêm [Runtime lifecycle](03-06-08-cmr-lifecycle.md).

Để chặn function mới dùng runtime từ một ngày đã định, bạn cũng có thể đặt các ngày chặn trong vòng đời của runtime hoặc alias. Xem thêm [Runtime lifecycle](03-06-08-cmr-lifecycle.md).

## 3. Cấp cho consumer permission dùng runtime được chia sẻ

**📘 Theo docs AWS**

Nếu runtime ở tài khoản khác, resource-based policy của runtime là chưa đủ. Một administrator trong tài khoản consumer cũng phải cấp quyền bằng identity-based policy. Nếu runtime ở cùng tài khoản, chỉ cần identity-based policy hoặc resource-based policy của runtime là đủ. Xem thêm [mục 1](#1-quyền-truy-cập-customer-managed-runtime-hoạt-động-như-thế-nào).

Identity-based policy sau dành cho một role trong tài khoản consumer `111122223333`. Nó cho role tạo và cập nhật function dùng alias `prod` của runtime `companyphp8` trong tài khoản publisher `123456789012`. Nó cũng cho role đặt function về một runtime version cụ thể và truyền một execution role cho Lambda.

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
                "lambda:UpdateFunctionCode",
                "lambda:PutRuntimeManagementConfig",
                "lambda:GetFunction"
            ],
            "Resource": "arn:aws:lambda:us-east-1:111122223333:function:*"
        },
        {
            "Sid": "UseProdRuntimeAlias",
            "Effect": "Allow",
            "Action": "lambda:AssociateRuntimeAlias",
            "Resource": "arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8/alias/prod"
        },
        {
            "Sid": "PinToRuntimeVersions",
            "Effect": "Allow",
            "Action": "lambda:AssociateRuntimeVersion",
            "Resource": "arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8/version/*"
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

Trong ví dụ này, role có thể đặt function về bất kỳ version nào của runtime. Tuy nhiên, resource-based policy của runtime vẫn giới hạn role được dùng những version nào. Để biết thêm về cách cấu hình function dùng runtime, xem [Using a customer-managed runtime](03-06-03-cmr-using.md).

Statement `PassExecutionRole` cho role truyền execution role của function, và condition `iam:PassedToService` giới hạn role chỉ được truyền execution role đó cho Lambda. Việc tạo bất kỳ Lambda function nào, hoặc đổi execution role của function, đều cần `iam:PassRole`, dù function có dùng customer-managed runtime hay không. Xem thêm [Defining Lambda Event Function permissions with an execution role](03-23-01-00-lambda-intro-execution-role.md).

## 4. Chặn runtime không đáng tin cậy trong tổ chức

**📘 Theo docs AWS**

Runtime publisher có thể đẩy bất kỳ code nào vào các function dùng runtime. Code này chạy với permission của execution role của từng function. Nếu bạn là security administrator hoặc organization administrator, bạn có thể kiểm soát user và role trong tổ chức được dùng những runtime nào.

Để làm vậy, deny các action `lambda:AssociateRuntimeAlias` và `lambda:AssociateRuntimeVersion`. Bạn có thể áp dụng các deny statement theo hai cách:

- **Service control policy (SCP)** – Áp dụng giới hạn cho mọi tài khoản trong một tổ chức hoặc OU. Xem thêm [Service control policies (SCPs)](https://docs.aws.amazon.com/organizations/latest/userguide/orgs_manage_policies_scps.html) trong *AWS Organizations User Guide*.
- **Identity-based policy hoặc permissions boundary** – Áp dụng giới hạn cho các user hoặc role cụ thể. Xem thêm [Permissions boundaries for IAM entities](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies_boundaries.html) trong *IAM User Guide*.

SCP không cấp permission. Chúng chỉ giới hạn các permission mà policy khác cấp. SCP không ảnh hưởng tới principal trong management account của tổ chức.

Lambda chỉ kiểm tra các action `Associate` khi một principal tạo function, đổi runtime configuration của nó, hoặc đặt nó về một runtime version cụ thể. Lambda không kiểm tra khi principal cập nhật code function hoặc thiết lập khác. Deny statement ngăn function mới dùng runtime. Nó không ảnh hưởng tới các function đã dùng runtime. Trước khi áp dụng giới hạn, chúng tôi khuyến nghị rà soát các function hiện có, như mô tả ở mục tiếp theo.

### 4.1 Tìm các function dùng customer-managed runtime

Để tìm các function dùng customer-managed runtime, chạy lệnh sau ở từng tài khoản và Region. Lệnh liệt kê function ARN, runtime ARN và runtime alias của từng version của Event Function, gồm `$LATEST` và các version đã publish. Lệnh `list-functions` không trả về Lambda Web Function, loại function không dùng được customer-managed runtime.

```bash
aws lambda list-functions --function-version ALL \
  --region us-east-1 \
  --query "Functions[?Runtime=='custom'].[FunctionArn,RuntimeConfig.RuntimeArn,RuntimeConfig.RuntimeAlias]" \
  --output table
```

Để xem thêm các truy vấn khác, như tìm các function dùng một runtime hoặc runtime alias cụ thể, xem [Find functions that use a customer-managed runtime](03-06-03-cmr-using.md).

Nếu một function dùng runtime mà bạn không tin tưởng, phối hợp với chủ function để chuyển nó sang runtime đáng tin cậy.

### 4.2 Chặn mọi customer-managed runtime

SCP sau ngăn principal trong các tài khoản chịu ảnh hưởng dùng bất kỳ customer-managed runtime nào trong function của họ.

```json
{
    "Version": "2012-10-17",
    "Statement": [
        {
            "Sid": "DenyAllCustomerManagedRuntimes",
            "Effect": "Deny",
            "Action": [
                "lambda:AssociateRuntimeAlias",
                "lambda:AssociateRuntimeVersion"
            ],
            "Resource": "*"
        }
    ]
}
```

Policy này chỉ áp dụng cho customer-managed runtime. Nó không ảnh hưởng tới các function dùng Lambda-managed runtime.

### 4.3 Chỉ cho phép runtime thuộc tổ chức của bạn

Để chỉ cho phép các runtime mà tài khoản trong tổ chức của bạn sở hữu, dùng condition key `aws:ResourceOrgID`. SCP sau deny các action `Associate` với những runtime do tài khoản ngoài tổ chức `o-a1b2c3d4e5` sở hữu.

```json
{
    "Version": "2012-10-17",
    "Statement": [
        {
            "Sid": "DenyRuntimesOutsideOrganization",
            "Effect": "Deny",
            "Action": [
                "lambda:AssociateRuntimeAlias",
                "lambda:AssociateRuntimeVersion"
            ],
            "Resource": "*",
            "Condition": {
                "StringNotEquals": {
                    "aws:ResourceOrgID": "o-a1b2c3d4e5"
                }
            }
        }
    ]
}
```

Xem thêm [aws:ResourceOrgID](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_condition-keys.html#condition-keys-resourceorgid) trong *IAM User Guide*.

### 4.4 Chỉ cho phép runtime từ các tài khoản cụ thể

Để chỉ cho phép các runtime mà những tài khoản cụ thể sở hữu, dùng condition key `aws:ResourceAccount`. Ví dụ, bạn có thể chỉ cho phép runtime do platform team của bạn publish. SCP sau deny các action `Associate` trừ khi chủ của runtime là tài khoản `123456789012` hoặc `999988887777`.

```json
{
    "Version": "2012-10-17",
    "Statement": [
        {
            "Sid": "DenyRuntimesFromOtherAccounts",
            "Effect": "Deny",
            "Action": [
                "lambda:AssociateRuntimeAlias",
                "lambda:AssociateRuntimeVersion"
            ],
            "Resource": "*",
            "Condition": {
                "StringNotEquals": {
                    "aws:ResourceAccount": [
                        "123456789012",
                        "999988887777"
                    ]
                }
            }
        }
    ]
}
```

Khi bạn chỉ định nhiều giá trị cho `StringNotEquals`, deny chỉ áp dụng nếu chủ của runtime không khớp với giá trị nào. Xem thêm [aws:ResourceAccount](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_condition-keys.html#condition-keys-resourceaccount) trong *IAM User Guide*.

### 4.5 Chỉ cho phép các runtime cụ thể

Để chỉ cho phép các runtime cụ thể, dùng phần tử `NotResource` trong một deny statement. Ví dụ, bạn có thể phê duyệt một runtime từ một publisher bên thứ ba đáng tin cậy. SCP sau deny các action `Associate` với mọi runtime, trừ runtime `thirdpartyruntime` do tài khoản `999988887777` sở hữu.

```json
{
    "Version": "2012-10-17",
    "Statement": [
        {
            "Sid": "DenyAllRuntimesExceptApproved",
            "Effect": "Deny",
            "Action": [
                "lambda:AssociateRuntimeAlias",
                "lambda:AssociateRuntimeVersion"
            ],
            "NotResource": [
                "arn:aws:lambda:*:999988887777:runtime/thirdpartyruntime/alias/*",
                "arn:aws:lambda:*:999988887777:runtime/thirdpartyruntime/version/*"
            ]
        }
    ]
}
```

Ký tự đại diện ở phần Region của mỗi ARN bao gồm runtime đó ở mọi Region. Để chỉ phê duyệt một số alias, liệt kê các alias ARN thay cho `alias/*`.

Bạn cũng có thể kết hợp cách này với giới hạn theo tổ chức. SCP sau cho phép các runtime mà tài khoản trong tổ chức của bạn sở hữu. Nó cũng cho phép runtime bên thứ ba đã phê duyệt `thirdpartyruntime`. IAM chỉ áp dụng deny nếu cả hai điều kiện đều đúng: runtime không nằm trong danh sách `NotResource`, và chủ của runtime ở ngoài tổ chức.

```json
{
    "Version": "2012-10-17",
    "Statement": [
        {
            "Sid": "DenyRuntimesOutsideOrganizationExceptApproved",
            "Effect": "Deny",
            "Action": [
                "lambda:AssociateRuntimeAlias",
                "lambda:AssociateRuntimeVersion"
            ],
            "NotResource": [
                "arn:aws:lambda:*:999988887777:runtime/thirdpartyruntime/alias/*",
                "arn:aws:lambda:*:999988887777:runtime/thirdpartyruntime/version/*"
            ],
            "Condition": {
                "StringNotEquals": {
                    "aws:ResourceOrgID": "o-a1b2c3d4e5"
                }
            }
        }
    ]
}
```

### 4.6 Miễn giới hạn cho các role cụ thể

Bạn có thể cần cho một số role dùng những runtime mà phần còn lại của tổ chức không được dùng. Ví dụ, platform team có thể test runtime mới, hoặc một role truy cập khẩn cấp (break-glass) có thể cần quyền trong lúc xảy ra sự cố. Để làm vậy, thêm condition key `aws:PrincipalArn` với toán tử `ArnNotLike`. SCP sau chặn mọi customer-managed runtime, trừ với role `PlatformRuntimeAdmin` ở bất kỳ tài khoản nào.

```json
{
    "Version": "2012-10-17",
    "Statement": [
        {
            "Sid": "DenyCustomerManagedRuntimesExceptPlatformRole",
            "Effect": "Deny",
            "Action": [
                "lambda:AssociateRuntimeAlias",
                "lambda:AssociateRuntimeVersion"
            ],
            "Resource": "*",
            "Condition": {
                "ArnNotLike": {
                    "aws:PrincipalArn": "arn:aws:iam::*:role/PlatformRuntimeAdmin"
                }
            }
        }
    ]
}
```

Bạn có thể thêm cùng condition này vào bất kỳ ví dụ nào ở trên. Chúng tôi khuyến nghị kiểm soát chặt chẽ ai được assume một role được miễn. Xem thêm [aws:PrincipalArn](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_condition-keys.html#condition-keys-principalarn) trong *IAM User Guide*.

**💡 Giải thích thêm**

| Muốn chặn theo | Dùng |
| --- | --- |
| Tất cả customer-managed runtime | Deny với `Resource` là `*` |
| Tổ chức sở hữu runtime | `aws:ResourceOrgID` |
| Tài khoản sở hữu runtime | `aws:ResourceAccount` |
| Từng runtime hoặc alias | `NotResource` |
| Miễn cho một role | `aws:PrincipalArn` với `ArnNotLike` |

## 5. Kiểm soát ai được tạo và chia sẻ runtime

**📘 Theo docs AWS**

Ngoài việc kiểm soát function được dùng runtime nào, bạn có thể kiểm soát cách principal trong tổ chức tạo và chia sẻ runtime. Runtime image có thể chứa code, file và dữ liệu từ tổ chức của bạn. Các function dùng runtime đọc được toàn bộ nội dung runtime, kể cả function ở tài khoản khác. Vì vậy, chia sẻ runtime với các tài khoản ngoài tổ chức là một đường mà dữ liệu có thể rời khỏi tổ chức của bạn.

### 5.1 Ngăn principal tạo runtime

Để ngăn principal publish runtime của riêng họ, deny action `lambda:CreateRuntime`. SCP sau deny action này với mọi principal, trừ role `PlatformRuntimeAdmin`.

```json
{
    "Version": "2012-10-17",
    "Statement": [
        {
            "Sid": "DenyCreateRuntimeExceptPlatformRole",
            "Effect": "Deny",
            "Action": "lambda:CreateRuntime",
            "Resource": "*",
            "Condition": {
                "ArnNotLike": {
                    "aws:PrincipalArn": "arn:aws:iam::*:role/PlatformRuntimeAdmin"
                }
            }
        }
    ]
}
```

### 5.2 Ngăn principal chia sẻ runtime ra ngoài tổ chức

Để ngăn principal chia sẻ runtime công khai hoặc với tài khoản bên ngoài, deny action `lambda:PutResourcePolicy` trên runtime. SCP sau deny action `lambda:PutResourcePolicy` trên mọi runtime với mọi principal, trừ role `PlatformRuntimeAdmin`.

```json
{
    "Version": "2012-10-17",
    "Statement": [
        {
            "Sid": "DenyRuntimePolicyExceptPlatformRole",
            "Effect": "Deny",
            "Action": "lambda:PutResourcePolicy",
            "Resource": "arn:aws:lambda:*:*:runtime/*",
            "Condition": {
                "ArnNotLike": {
                    "aws:PrincipalArn": "arn:aws:iam::*:role/PlatformRuntimeAdmin"
                }
            }
        }
    ]
}
```

SCP này chặn mọi việc chia sẻ runtime của các principal khác, kể cả chia sẻ trong tổ chức của bạn. Role `PlatformRuntimeAdmin` vẫn chia sẻ được runtime theo những cách tuân thủ quy định của tổ chức, như dùng condition key `aws:PrincipalOrgID`. Xem thêm [Chia sẻ runtime với một tổ chức](#22-chia-sẻ-runtime-với-một-tổ-chức).

## 6. Tham chiếu permission cho customer-managed runtime

**📘 Theo docs AWS**

Mục này liệt kê các IAM action, định dạng resource ARN và condition key mà chủ đề này dùng.

### 6.1 IAM action

Bảng sau liệt kê các IAM action cho customer-managed runtime.

**IAM action cho customer-managed runtime**

| Action | Loại tài nguyên | Ai dùng |
| --- | --- | --- |
| lambda:ListRuntimes | \* | Runtime publisher |
| lambda:CreateRuntime | Runtime | Runtime publisher |
| lambda:GetRuntime | Runtime | Runtime publisher, và tùy chọn cho runtime consumer |
| lambda:UpdateRuntime | Runtime | Runtime publisher |
| lambda:DeleteRuntime | Runtime | Runtime publisher |
| lambda:ListRuntimeVersions | Runtime | Runtime publisher, và tùy chọn cho runtime consumer |
| lambda:ListRuntimeAliases | Runtime | Runtime publisher, và tùy chọn cho runtime consumer |
| lambda:TagResource, lambda:UntagResource, lambda:ListTags | Runtime | Runtime publisher |
| lambda:PutResourcePolicy, lambda:GetResourcePolicy, lambda:DeleteResourcePolicy | Runtime | Runtime publisher |
| lambda:CreateRuntimeVersion | Runtime version | Runtime publisher |
| lambda:GetRuntimeVersion | Runtime version | Runtime publisher, và tùy chọn cho runtime consumer |
| lambda:UpdateRuntimeVersion | Runtime version | Runtime publisher |
| lambda:DeleteRuntimeVersion | Runtime version | Runtime publisher |
| lambda:CreateRuntimeAlias | Runtime alias | Runtime publisher |
| lambda:GetRuntimeAlias | Runtime alias | Runtime publisher, và tùy chọn cho runtime consumer |
| lambda:UpdateRuntimeAlias | Runtime alias | Runtime publisher |
| lambda:DeleteRuntimeAlias | Runtime alias | Runtime publisher |
| lambda:AssociateRuntimeAlias | Runtime alias | Runtime consumer, để cấu hình function dùng một alias |
| lambda:AssociateRuntimeVersion | Runtime version | Runtime consumer, để đặt function về một version cụ thể |
| lambda:RestoreRuntime | Runtime | Runtime publisher, để khôi phục runtime, runtime version hoặc runtime alias đã được lên lịch xóa. Lambda phân quyền việc khôi phục version hoặc alias theo runtime ARN. |

Để tạo runtime version, publisher còn cần `ecr:BatchGetImage` và `ecr:GetDownloadUrlForLayer` trên Amazon ECR repository chứa image. Resource là repository ARN, theo định dạng `arn:aws:ecr:region:account-id:repository/repository-name`. Xem thêm [Required permissions](03-06-02-01-cmr-versions.md).

### 6.2 Định dạng resource ARN

Bảng sau cho thấy định dạng ARN của từng loại tài nguyên. Bạn có thể dùng ký tự đại diện `*` để khớp với mọi alias hoặc mọi version của một runtime.

**Định dạng ARN của các tài nguyên customer-managed runtime**

| Loại tài nguyên | Định dạng ARN | Ví dụ ký tự đại diện |
| --- | --- | --- |
| Runtime | arn:aws:lambda:*region*:*account-id*:runtime/*runtime-name* | arn:aws:lambda:us-east-1:123456789012:runtime/\* |
| Runtime version | arn:aws:lambda:*region*:*account-id*:runtime/*runtime-name*/version/*version-name* | arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8/version/\* |
| Runtime alias | arn:aws:lambda:*region*:*account-id*:runtime/*runtime-name*/alias/*alias-name* | arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8/alias/\* |

Runtime version ARN dùng tên version bạn chỉ định khi tạo version. Nó không dùng image digest.

### 6.3 Condition key

Bảng sau liệt kê các global condition key mà các ví dụ trong chủ đề này dùng.

**Condition key cho policy của customer-managed runtime**

| Condition key | Mô tả | Cách dùng điển hình |
| --- | --- | --- |
| aws:PrincipalOrgID | Organization ID của tài khoản gửi request | Resource-based policy chia sẻ runtime với một tổ chức |
| aws:PrincipalOrgPaths | OU path của tài khoản gửi request | Resource-based policy chia sẻ runtime với một OU |
| aws:PrincipalArn | ARN của principal gửi request | SCP miễn cho các role cụ thể |
| aws:ResourceOrgID | Organization ID của tài khoản sở hữu runtime | SCP chỉ cho phép runtime từ tổ chức của bạn |
| aws:ResourceAccount | ID của tài khoản sở hữu runtime | SCP chỉ cho phép runtime từ các tài khoản cụ thể |
| aws:ResourceTag/*key* | Một tag trên runtime (cũng dùng cho các version và alias của runtime) | Attribute-based access control |

Để biết thêm về các key này, xem [AWS global condition context keys](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_condition-keys.html) trong *IAM User Guide*.

Khi một principal ở tài khoản khác cấu hình function dùng runtime của bạn, AWS CloudTrail ghi request trong cả tài khoản của bên gọi và tài khoản của chủ runtime. Bản copy của chủ runtime chỉ xác định bên gọi bằng account ID. Xem thêm [Logging customer-managed runtime API calls with CloudTrail](03-06-05-cmr-monitoring.md).

# Identity and Access Management for AWS Lambda

> Nguồn: **AWS Lambda Developer Guide — Identity and Access Management for AWS Lambda**
> <https://docs.aws.amazon.com/lambda/latest/dg/security-iam.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Đối tượng](#1-đối-tượng)
2. [Xác thực bằng identity](#2-xác-thực-bằng-identity)
   - [2.1. AWS account root user](#21-aws-account-root-user)
   - [2.2. Federated identity](#22-federated-identity)
   - [2.3. IAM user và group](#23-iam-user-và-group)
   - [2.4. IAM role](#24-iam-role)
3. [Quản lý truy cập bằng policy](#3-quản-lý-truy-cập-bằng-policy)
   - [3.1. Identity-based policy](#31-identity-based-policy)
   - [3.2. Resource-based policy](#32-resource-based-policy)
   - [3.3. Các loại policy khác](#33-các-loại-policy-khác)
   - [3.4. Nhiều loại policy](#34-nhiều-loại-policy)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

> **Lưu ý**
>
> Hướng dẫn về identity-based policy và resource-based policy trong chủ đề này mô tả Lambda Event Functions. Lambda Web Functions dùng một mô hình kiểm soát truy cập khác; xem [Lambda Web Function permissions](https://docs.aws.amazon.com/lambda/latest/dg/web-functions-permissions.html) và [Lambda Web Function endpoint access control](https://docs.aws.amazon.com/lambda/latest/dg/web-functions-endpoint-access-control.html). Với Lambda MicroVMs, xem [Security and permissions](https://docs.aws.amazon.com/lambda/latest/dg/microvms-security.html).

AWS Identity and Access Management (IAM) là một dịch vụ AWS giúp quản trị viên kiểm soát an toàn việc truy cập tài nguyên AWS. Quản trị viên IAM kiểm soát ai có thể được *xác thực* (authenticated, đăng nhập) và *cấp quyền* (authorized, có quyền) để dùng tài nguyên Lambda. IAM là một dịch vụ AWS mà bạn có thể dùng không mất thêm phí.

**Các trang con**

- [How AWS Lambda works with IAM](06-03-01-security_iam_service-with-iam.md)
- [Identity-based policy examples for AWS Lambda](06-03-02-security_iam_id-based-policy-examples.md)
- [AWS managed policies for AWS Lambda](06-03-03-security-iam-awsmanpol.md)
- [Troubleshooting AWS Lambda identity and access](06-03-04-security_iam_troubleshoot.md)

**💡 Giải thích thêm**

- **Xác thực** trả lời câu hỏi "bạn là ai?".
- **Cấp quyền** trả lời câu hỏi "bạn được làm gì?".

AWS kiểm tra lần lượt cả hai với mỗi request.

## 1. Đối tượng

**📘 Theo docs AWS**

Cách bạn dùng AWS Identity and Access Management (IAM) khác nhau tùy vai trò của bạn:

- **Người dùng dịch vụ** - yêu cầu quyền từ quản trị viên nếu bạn không truy cập được các tính năng (xem [Troubleshooting AWS Lambda identity and access](06-03-04-security_iam_troubleshoot.md))
- **Quản trị viên dịch vụ** - xác định quyền truy cập của người dùng và gửi yêu cầu quyền (xem [How AWS Lambda works with IAM](06-03-01-security_iam_service-with-iam.md))
- **Quản trị viên IAM** - viết policy để quản lý truy cập (xem [Identity-based policy examples for AWS Lambda](06-03-02-security_iam_id-based-policy-examples.md))

## 2. Xác thực bằng identity

**📘 Theo docs AWS**

Xác thực là cách bạn đăng nhập vào AWS bằng thông tin xác thực của identity. Bạn phải được xác thực với tư cách AWS account root user, một IAM user, hoặc bằng cách assume một IAM role.

Bạn có thể đăng nhập dưới dạng một federated identity bằng thông tin xác thực từ một nguồn identity như AWS IAM Identity Center (IAM Identity Center), xác thực single sign-on, hoặc thông tin xác thực Google/Facebook. Để biết thêm về đăng nhập, xem [How to sign in to your AWS account](https://docs.aws.amazon.com/signin/latest/userguide/how-to-sign-in.html) trong *AWS Sign-In User Guide*.

Để truy cập bằng code, AWS cung cấp SDK và CLI để ký request bằng mật mã. Để biết thêm thông tin, xem [AWS Signature Version 4 for API requests](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_sigv.html) trong *IAM User Guide*.

### 2.1. AWS account root user

Khi bạn tạo một AWS account, bạn bắt đầu với một identity đăng nhập gọi là AWS account *root user*, có toàn quyền truy cập mọi dịch vụ và tài nguyên AWS. Chúng tôi đặc biệt khuyến nghị bạn không dùng root user cho các tác vụ hằng ngày. Với các tác vụ yêu cầu thông tin xác thực root user, xem [Tasks that require root user credentials](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_root-user.html#root-user-tasks) trong *IAM User Guide*.

### 2.2. Federated identity

Một thực hành tốt nhất là yêu cầu người dùng là con người dùng federation với một identity provider để truy cập các dịch vụ AWS bằng thông tin xác thực tạm thời.

Một *federated identity* là một người dùng từ thư mục doanh nghiệp, web identity provider hoặc Directory Service của bạn, truy cập các dịch vụ AWS bằng thông tin xác thực từ một nguồn identity. Federated identity assume các role cung cấp thông tin xác thực tạm thời.

Để quản lý truy cập tập trung, chúng tôi khuyến nghị AWS IAM Identity Center. Để biết thêm thông tin, xem [What is IAM Identity Center?](https://docs.aws.amazon.com/singlesignon/latest/userguide/what-is.html) trong *AWS IAM Identity Center User Guide*.

### 2.3. IAM user và group

Một *[IAM user](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_users.html)* là một identity có các quyền cụ thể cho một người hoặc một ứng dụng. Chúng tôi khuyến nghị dùng thông tin xác thực tạm thời thay vì IAM user với thông tin xác thực dài hạn. Để biết thêm thông tin, xem [Require human users to use federation with an identity provider to access AWS using temporary credentials](https://docs.aws.amazon.com/IAM/latest/UserGuide/best-practices.html#bp-users-federation-idp) trong *IAM User Guide*.

Một [*IAM group*](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_groups.html) chỉ định một tập hợp IAM user và giúp việc quản lý quyền cho số lượng lớn người dùng dễ hơn. Để biết thêm thông tin, xem [Use cases for IAM users](https://docs.aws.amazon.com/IAM/latest/UserGuide/gs-identities-iam-users.html) trong *IAM User Guide*.

### 2.4. IAM role

Một *[IAM role](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_roles.html)* là một identity có các quyền cụ thể và cung cấp thông tin xác thực tạm thời. Bạn có thể assume một role bằng cách [chuyển từ user sang IAM role (console)](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_roles_use_switch-role-console.html) hoặc bằng cách gọi một thao tác AWS CLI hoặc AWS API. Để biết thêm thông tin, xem [Methods to assume a role](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_roles_manage-assume.html) trong *IAM User Guide*.

IAM role hữu ích cho truy cập của người dùng federated, quyền IAM user tạm thời, truy cập cross-account, truy cập giữa các dịch vụ, và ứng dụng chạy trên Amazon EC2. Để biết thêm thông tin, xem [Cross account resource access in IAM](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies-cross-account-resource-access.html) trong *IAM User Guide*.

**💡 Giải thích thêm**

| Identity | Dùng cho | Thông tin xác thực |
| --- | --- | --- |
| Root user | Vài tác vụ hiếm bắt buộc phải có | Dài hạn, toàn quyền |
| IAM user | Một người hoặc một ứng dụng | Thường là dài hạn |
| Federated identity | Người dùng có tài khoản ở công ty | Tạm thời, qua role |
| IAM role | Dịch vụ, ứng dụng, truy cập cross-account | Tạm thời |

Lambda function luôn chạy bằng một IAM role (execution role). Vì vậy code Java trong function không cần, và không nên, chứa access key: AWS SDK tự lấy thông tin xác thực tạm thời của role.

## 3. Quản lý truy cập bằng policy

**📘 Theo docs AWS**

Bạn kiểm soát truy cập trong AWS bằng cách tạo policy và gắn chúng vào identity hoặc tài nguyên AWS. Một policy định nghĩa các quyền khi được liên kết với một identity hoặc tài nguyên. AWS đánh giá các policy này khi một principal tạo một request. Hầu hết policy được lưu trong AWS dưới dạng tài liệu JSON. Để biết thêm về tài liệu JSON policy, xem [Overview of JSON policies](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies.html#access_policies-json) trong *IAM User Guide*.

Bằng policy, quản trị viên chỉ định ai có quyền truy cập cái gì, bằng cách định nghĩa **principal** nào có thể thực hiện **action** nào trên **resource** nào, và dưới **condition** nào.

Theo mặc định, user và role không có quyền nào. Một quản trị viên IAM tạo các IAM policy và thêm chúng vào role, rồi người dùng có thể assume các role đó. IAM policy định nghĩa quyền bất kể phương thức dùng để thực hiện thao tác.

### 3.1. Identity-based policy

Identity-based policy là các tài liệu JSON permissions policy mà bạn gắn vào một identity (user, group hoặc role). Các policy này kiểm soát identity có thể thực hiện action nào, trên tài nguyên nào, và dưới điều kiện nào. Để tìm hiểu cách tạo một identity-based policy, xem [Define custom IAM permissions with customer managed policies](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies_create.html) trong *IAM User Guide*.

Identity-based policy có thể là *inline policy* (nhúng trực tiếp vào một identity duy nhất) hoặc *managed policy* (policy độc lập được gắn vào nhiều identity). Để tìm hiểu cách chọn giữa managed policy và inline policy, xem [Choose between managed policies and inline policies](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies-choosing-managed-or-inline.html) trong *IAM User Guide*.

### 3.2. Resource-based policy

Resource-based policy là các tài liệu JSON policy mà bạn gắn vào một tài nguyên. Ví dụ gồm IAM *role trust policy* và Amazon S3 *bucket policy*. Trong các dịch vụ hỗ trợ resource-based policy, quản trị viên dịch vụ có thể dùng chúng để kiểm soát truy cập tới một tài nguyên cụ thể. Bạn phải [chỉ định một principal](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_elements_principal.html) trong một resource-based policy.

Resource-based policy là inline policy nằm trong dịch vụ đó. Bạn không thể dùng AWS managed policy từ IAM trong một resource-based policy.

### 3.3. Các loại policy khác

AWS hỗ trợ thêm các loại policy có thể đặt mức quyền tối đa mà các loại policy phổ biến hơn cấp:

- **Permissions boundary** – Đặt mức quyền tối đa mà một identity-based policy có thể cấp cho một IAM entity. Để biết thêm thông tin, xem [Permissions boundaries for IAM entities](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies_boundaries.html) trong *IAM User Guide*.
- **Service control policy (SCP)** – Chỉ định mức quyền tối đa cho một tổ chức hoặc organizational unit trong AWS Organizations. Để biết thêm thông tin, xem [Service control policies](https://docs.aws.amazon.com/organizations/latest/userguide/orgs_manage_policies_scps.html) trong *AWS Organizations User Guide*.
- **Resource control policy (RCP)** – Đặt mức quyền tối đa có sẵn cho các tài nguyên trong account của bạn. Để biết thêm thông tin, xem [Resource control policies (RCPs)](https://docs.aws.amazon.com/organizations/latest/userguide/orgs_manage_policies_rcps.html) trong *AWS Organizations User Guide*.
- **Session policy** – Policy nâng cao được truyền dưới dạng tham số khi tạo một phiên tạm thời cho một role hoặc người dùng federated. Để biết thêm thông tin, xem [Session policies](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies.html#policies_session) trong *IAM User Guide*.

### 3.4. Nhiều loại policy

Khi nhiều loại policy áp dụng cho một request, các quyền kết quả sẽ khó hiểu hơn. Để tìm hiểu cách AWS xác định có cho phép một request hay không khi có nhiều loại policy liên quan, xem [Policy evaluation logic](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_evaluation-logic.html) trong *IAM User Guide*.

**💡 Giải thích thêm**

| Policy | Gắn vào | Vai trò |
| --- | --- | --- |
| Identity-based | User, group, role | Cấp quyền |
| Resource-based | Tài nguyên (function, bucket) | Cấp quyền, phải ghi rõ principal |
| Permissions boundary, SCP, RCP, session policy | Entity, tổ chức, account, phiên | Chỉ **giới hạn trần**, không tự cấp quyền |

Lỗi hay gặp: đã gắn policy cho phép mà vẫn bị từ chối. Khi đó hãy kiểm tra các loại policy ở dòng cuối của bảng.

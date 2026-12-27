# Identity and access management for Amazon VPC

> Nguồn: **Amazon VPC User Guide — Identity and access management for Amazon VPC**
> <https://docs.aws.amazon.com/vpc/latest/userguide/security-iam.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Đối tượng](#1-đối-tượng)
2. [Xác thực bằng identity](#2-xác-thực-bằng-identity)
3. [Quản lý quyền truy cập bằng policy](#3-quản-lý-quyền-truy-cập-bằng-policy)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

AWS Identity and Access Management (IAM) là dịch vụ AWS giúp quản trị viên kiểm soát an toàn quyền truy cập tài nguyên AWS. IAM administrator kiểm soát ai có thể được *xác thực* (authenticated - đăng nhập) và *cấp quyền* (authorized - có permission) để dùng tài nguyên Amazon VPC. IAM là dịch vụ AWS bạn có thể dùng mà không mất thêm phí.

**Các chủ đề**

- [How Amazon VPC works with IAM](09-03-01-security_iam_service-with-iam.md)
- [Amazon VPC policy examples](09-03-02-vpc-policy-examples.md)
- [Troubleshoot Amazon VPC identity and access](09-03-03-security_iam_troubleshoot.md)
- [AWS managed policies for Amazon Virtual Private Cloud](09-03-04-security-iam-awsmanpol.md)
- [Using service-linked roles for VPC](09-03-05-using-service-linked-roles.md)

---

<a id="security_iam_audience"></a>

## 1. Đối tượng

**📘 Theo docs AWS**

Cách bạn dùng AWS Identity and Access Management (IAM) khác nhau tùy công việc bạn làm trong Amazon VPC.

**Service user** – Nếu bạn dùng dịch vụ Amazon VPC để làm việc, quản trị viên cung cấp cho bạn credential và quyền cần thiết. Khi dùng thêm các tính năng Amazon VPC cho công việc, bạn có thể cần thêm quyền. Hiểu cách quản lý quyền truy cập giúp bạn yêu cầu đúng quyền từ quản trị viên. Nếu không truy cập được một tính năng trong Amazon VPC, xem [Troubleshoot Amazon VPC identity and access](09-03-03-security_iam_troubleshoot.md).

**Service administrator** – Nếu bạn phụ trách tài nguyên Amazon VPC ở công ty, có lẽ bạn có toàn quyền truy cập Amazon VPC. Việc của bạn là quyết định nhân viên nên truy cập những tính năng và tài nguyên Amazon VPC nào. Bạn gửi yêu cầu tới IAM administrator để thay đổi quyền của các service user. Xem thông tin trên trang này để hiểu các khái niệm cơ bản của IAM. Để tìm hiểu thêm về cách công ty dùng IAM với Amazon VPC, xem [How Amazon VPC works with IAM](09-03-01-security_iam_service-with-iam.md).

**IAM administrator** – Nếu là IAM administrator, bạn có thể muốn tìm hiểu chi tiết về cách viết policy để quản lý quyền truy cập Amazon VPC. Để xem các policy ví dụ, xem [Amazon VPC policy examples](09-03-02-vpc-policy-examples.md).

---

<a id="security_iam_authentication"></a>

## 2. Xác thực bằng identity

**📘 Theo docs AWS**

Xác thực là cách bạn đăng nhập AWS bằng identity credential của mình. Bạn phải được xác thực với tư cách AWS account root user, một IAM user, hoặc bằng cách assume một IAM role.

Bạn có thể đăng nhập dưới dạng federated identity bằng credential từ một nguồn identity như AWS IAM Identity Center (IAM Identity Center), xác thực single sign-on, hoặc credential Google/Facebook. Để biết thêm về đăng nhập, xem [How to sign in to your AWS account](https://docs.aws.amazon.com/signin/latest/userguide/how-to-sign-in.html) trong *AWS Sign-In User Guide*.

Với truy cập bằng lập trình, AWS cung cấp SDK và CLI để ký request bằng mật mã. Để biết thêm thông tin, xem [AWS Signature Version 4 for API requests](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_sigv.html) trong *IAM User Guide*.

<a id="security_iam_authentication-rootuser"></a>

### 2.1. AWS account root user

Khi tạo tài khoản AWS, bạn bắt đầu với một identity đăng nhập gọi là AWS account *root user*, có toàn quyền truy cập mọi dịch vụ và tài nguyên AWS. AWS đặc biệt khuyến nghị không dùng root user cho công việc hằng ngày. Để biết các tác vụ cần root user credential, xem [Tasks that require root user credentials](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_root-user.html#root-user-tasks) trong *IAM User Guide*.

<a id="security_iam_authentication-iamuser"></a>

### 2.2. IAM user và group

Một *[IAM user](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_users.html)* là một identity có các quyền cụ thể cho một người hoặc ứng dụng. AWS khuyến nghị dùng credential tạm thời thay vì IAM user với credential dài hạn. Để biết thêm thông tin, xem [Require human users to use federation with an identity provider to access AWS using temporary credentials](https://docs.aws.amazon.com/IAM/latest/UserGuide/best-practices.html#bp-users-federation-idp) trong *IAM User Guide*.

Một [*IAM group*](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_groups.html) chỉ định một tập hợp các IAM user và giúp quản lý quyền dễ hơn cho số lượng user lớn. Để biết thêm thông tin, xem [Use cases for IAM users](https://docs.aws.amazon.com/IAM/latest/UserGuide/gs-identities-iam-users.html) trong *IAM User Guide*.

<a id="security_iam_authentication-iamrole"></a>

### 2.3. IAM role

Một *[IAM role](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_roles.html)* là một identity có các quyền cụ thể, cung cấp credential tạm thời. Bạn có thể assume một role bằng cách [chuyển từ user sang IAM role (console)](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_roles_use_switch-role-console.html) hoặc gọi một thao tác AWS CLI hoặc AWS API. Để biết thêm thông tin, xem [Methods to assume a role](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_roles_manage-assume.html) trong *IAM User Guide*.

IAM role hữu ích cho truy cập của federated user, quyền IAM user tạm thời, truy cập xuyên tài khoản, truy cập xuyên dịch vụ và các ứng dụng chạy trên Amazon EC2. Để biết thêm thông tin, xem [Cross account resource access in IAM](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies-cross-account-resource-access.html) trong *IAM User Guide*.

---

<a id="security_iam_access-manage"></a>

## 3. Quản lý quyền truy cập bằng policy

**📘 Theo docs AWS**

Bạn kiểm soát quyền truy cập trong AWS bằng cách tạo policy và gắn chúng vào AWS identity hoặc tài nguyên. Policy định nghĩa các quyền khi được liên kết với một identity hoặc tài nguyên. AWS đánh giá các policy này khi một principal gửi request. Đa số policy được lưu trong AWS dưới dạng JSON document. Để biết thêm về JSON policy document, xem [Overview of JSON policies](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies.html#access_policies-json) trong *IAM User Guide*.

Bằng policy, quản trị viên chỉ định ai được truy cập cái gì, bằng cách định nghĩa **principal** nào được thực hiện **action** nào trên **resource** nào, và trong **condition** nào.

Mặc định, user và role không có quyền nào. IAM administrator tạo các IAM policy và thêm chúng vào role, sau đó user có thể assume role đó. IAM policy định nghĩa quyền bất kể phương thức dùng để thực hiện thao tác.

<a id="security_iam_access-manage-id-based-policies"></a>

### 3.1. Identity-based policy

Identity-based policy là các JSON permissions policy document bạn gắn vào một identity (user, group hoặc role). Các policy này kiểm soát identity được thực hiện action nào, trên tài nguyên nào và trong điều kiện nào. Để biết cách tạo identity-based policy, xem [Define custom IAM permissions with customer managed policies](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies_create.html) trong *IAM User Guide*.

Identity-based policy có thể là *inline policy* (nhúng trực tiếp vào một identity duy nhất) hoặc *managed policy* (policy độc lập gắn vào nhiều identity). Để biết cách chọn giữa managed policy và inline policy, xem [Choose between managed policies and inline policies](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies-choosing-managed-or-inline.html) trong *IAM User Guide*.

<a id="security_iam_access-manage-resource-based-policies"></a>

### 3.2. Resource-based policy

Resource-based policy là các JSON policy document bạn gắn vào một tài nguyên. Ví dụ gồm IAM *role trust policy* và Amazon S3 *bucket policy*. Ở các dịch vụ hỗ trợ resource-based policy, service administrator có thể dùng chúng để kiểm soát quyền truy cập một tài nguyên cụ thể. Bạn phải [chỉ định một principal](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_elements_principal.html) trong resource-based policy.

Resource-based policy là inline policy nằm trong dịch vụ đó. Bạn không thể dùng AWS managed policy từ IAM trong resource-based policy.

<a id="security_iam_access-manage-acl"></a>

### 3.3. Access control list (ACL)

Access control list (ACL) kiểm soát principal nào (thành viên tài khoản, user hoặc role) có quyền truy cập một tài nguyên. ACL tương tự resource-based policy, nhưng không dùng định dạng JSON policy document.

Amazon S3, AWS WAF và Amazon VPC là các ví dụ về dịch vụ hỗ trợ ACL. Để tìm hiểu thêm về ACL, xem [Access control list (ACL) overview](https://docs.aws.amazon.com/AmazonS3/latest/userguide/acl-overview.html) trong *Amazon Simple Storage Service Developer Guide*.

<a id="security_iam_access-manage-other-policies"></a>

### 3.4. Các loại policy khác

AWS hỗ trợ thêm các loại policy có thể đặt mức quyền tối đa mà các loại policy phổ biến hơn được cấp:

- **Permissions boundary** – Đặt mức quyền tối đa mà identity-based policy có thể cấp cho một IAM entity. Để biết thêm thông tin, xem [Permissions boundaries for IAM entities](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies_boundaries.html) trong *IAM User Guide*.
- **Service control policy (SCP)** – Chỉ định mức quyền tối đa cho một organization hoặc organizational unit trong AWS Organizations. Để biết thêm thông tin, xem [Service control policies](https://docs.aws.amazon.com/organizations/latest/userguide/orgs_manage_policies_scps.html) trong *AWS Organizations User Guide*.
- **Resource control policy (RCP)** – Đặt mức quyền tối đa có thể có cho các tài nguyên trong tài khoản. Để biết thêm thông tin, xem [Resource control policies (RCPs)](https://docs.aws.amazon.com/organizations/latest/userguide/orgs_manage_policies_rcps.html) trong *AWS Organizations User Guide*.
- **Session policy** – Các policy nâng cao được truyền làm tham số khi tạo session tạm thời cho một role hoặc federated user. Để biết thêm thông tin, xem [Session policies](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies.html#policies_session) trong *IAM User Guide*.

<a id="security_iam_access-manage-multiple-policies"></a>

### 3.5. Nhiều loại policy

Khi nhiều loại policy áp dụng cho một request, các quyền thu được phức tạp hơn để hiểu. Để biết AWS quyết định cho phép một request thế nào khi có nhiều loại policy, xem [Policy evaluation logic](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_evaluation-logic.html) trong *IAM User Guide*.

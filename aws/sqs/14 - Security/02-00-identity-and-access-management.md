# Quản lý danh tính và truy cập trong Amazon SQS (Identity and access management in Amazon SQS)

> Nguồn: [Identity and access management in Amazon SQS](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/security-iam.html)

AWS Identity and Access Management (IAM) là một AWS service giúp quản trị viên (administrator) kiểm soát an toàn quyền truy cập tới các AWS resource. Quản trị viên IAM kiểm soát ai có thể được *xác thực* (authenticated – đăng nhập) và *được ủy quyền* (authorized – có permission) để dùng các resource của Amazon SQS. IAM là một AWS service bạn có thể dùng mà không mất thêm phí.

## Đối tượng (Audience)

Cách bạn dùng AWS Identity and Access Management (IAM) khác nhau tùy theo vai trò của bạn:

- **Service user (người dùng service)** – yêu cầu permission từ quản trị viên nếu bạn không truy cập được tính năng nào đó (xem [Troubleshooting Amazon Simple Queue Service identity and access](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/security_iam_troubleshoot.html))
- **Service administrator (quản trị viên service)** – quyết định quyền truy cập của user và gửi yêu cầu cấp permission (xem [How Amazon Simple Queue Service works with IAM](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/security_iam_service-with-iam.html))
- **IAM administrator (quản trị viên IAM)** – viết policy để quản lý truy cập (xem [Policy best practices](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-basic-examples-of-iam-policies.html#security_iam_id-based-policy-examples))

## Xác thực bằng danh tính (Authenticating with identities)

Xác thực (authentication) là cách bạn đăng nhập vào AWS bằng thông tin xác thực danh tính (identity credentials) của mình. Bạn phải được xác thực với tư cách AWS account root user, một IAM user, hoặc bằng cách assume (đảm nhận) một IAM role.

Bạn có thể đăng nhập với tư cách một federated identity (danh tính liên kết) bằng credentials từ một nguồn danh tính như AWS IAM Identity Center (IAM Identity Center), xác thực single sign-on, hoặc credentials Google/Facebook. Để biết thêm thông tin về việc đăng nhập, xem [How to sign in to your AWS account](https://docs.aws.amazon.com/signin/latest/userguide/how-to-sign-in.html) trong *AWS Sign-In User Guide*.

Với truy cập bằng chương trình (programmatic access), AWS cung cấp SDK và CLI để ký request bằng mật mã. Để biết thêm thông tin, xem [AWS Signature Version 4 for API requests](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_sigv.html) trong *IAM User Guide*.

### AWS account root user

Khi bạn tạo một AWS account, bạn bắt đầu với một danh tính đăng nhập gọi là *root user* của AWS account, có toàn quyền truy cập tới mọi AWS service và resource. Chúng tôi đặc biệt khuyến nghị bạn không dùng root user cho các công việc hằng ngày. Với các tác vụ cần credentials của root user, xem [Tasks that require root user credentials](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_root-user.html#root-user-tasks) trong *IAM User Guide*.

### Federated identity (Danh tính liên kết)

Theo best practice, hãy yêu cầu user là con người dùng federation (liên kết) với một identity provider để truy cập các AWS service bằng credentials tạm thời (temporary credentials).

Một *federated identity* là một user từ thư mục doanh nghiệp (enterprise directory), web identity provider, hoặc Directory Service, truy cập các AWS service bằng credentials từ một nguồn danh tính. Federated identity assume các role cung cấp credentials tạm thời.

Để quản lý truy cập tập trung, chúng tôi khuyến nghị AWS IAM Identity Center. Để biết thêm thông tin, xem [What is IAM Identity Center?](https://docs.aws.amazon.com/singlesignon/latest/userguide/what-is.html) trong *AWS IAM Identity Center User Guide*.

### IAM user và group (IAM users and groups)

Một *[IAM user](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_users.html)* là một danh tính có các permission cụ thể dành cho một người hoặc một ứng dụng. Chúng tôi khuyến nghị dùng credentials tạm thời thay vì IAM user với credentials dài hạn (long-term credentials). Để biết thêm thông tin, xem [Require human users to use federation with an identity provider to access AWS using temporary credentials](https://docs.aws.amazon.com/IAM/latest/UserGuide/best-practices.html#bp-users-federation-idp) trong *IAM User Guide*.

Một [*IAM group*](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_groups.html) chỉ định một tập hợp các IAM user và giúp quản lý permission dễ dàng hơn cho số lượng lớn user. Để biết thêm thông tin, xem [Use cases for IAM users](https://docs.aws.amazon.com/IAM/latest/UserGuide/gs-identities-iam-users.html) trong *IAM User Guide*.

### IAM role

Một *[IAM role](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_roles.html)* là một danh tính có các permission cụ thể, cung cấp credentials tạm thời. Bạn có thể assume một role bằng cách [chuyển từ một user sang một IAM role (console)](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_roles_use_switch-role-console.html) hoặc bằng cách gọi một thao tác AWS CLI hoặc AWS API. Để biết thêm thông tin, xem [Methods to assume a role](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_roles_manage-assume.html) trong *IAM User Guide*.

IAM role hữu ích cho truy cập của federated user, permission tạm thời cho IAM user, truy cập cross-account, truy cập cross-service, và các ứng dụng chạy trên Amazon EC2. Để biết thêm thông tin, xem [Cross account resource access in IAM](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies-cross-account-resource-access.html) trong *IAM User Guide*.

## Quản lý truy cập bằng policy (Managing access using policies)

Bạn kiểm soát truy cập trong AWS bằng cách tạo policy và gắn chúng vào các danh tính hoặc resource của AWS. Một policy định nghĩa permission khi được gắn với một danh tính hoặc resource. AWS đánh giá (evaluate) các policy này khi một principal gửi request. Hầu hết policy được lưu trong AWS dưới dạng tài liệu JSON. Để biết thêm thông tin về tài liệu JSON policy, xem [Overview of JSON policies](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies.html#access_policies-json) trong *IAM User Guide*.

Bằng policy, quản trị viên chỉ định ai có quyền truy cập vào cái gì, bằng cách định nghĩa **principal** nào có thể thực hiện **action** nào trên **resource** nào, và dưới **condition** (điều kiện) nào.

Theo mặc định, user và role không có permission nào. Một quản trị viên IAM tạo các IAM policy và thêm chúng vào role, sau đó user có thể assume role đó. IAM policy định nghĩa permission bất kể phương thức nào được dùng để thực hiện thao tác.

### Identity-based policy (Policy dựa trên danh tính)

Identity-based policy là các tài liệu JSON permission policy mà bạn gắn vào một danh tính (user, group, hoặc role). Các policy này kiểm soát danh tính có thể thực hiện action nào, trên resource nào, và dưới condition nào. Để tìm hiểu cách tạo một identity-based policy, xem [Define custom IAM permissions with customer managed policies](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies_create.html) trong *IAM User Guide*.

Identity-based policy có thể là *inline policy* (nhúng trực tiếp vào một danh tính duy nhất) hoặc *managed policy* (policy độc lập được gắn vào nhiều danh tính). Để tìm hiểu cách chọn giữa managed policy và inline policy, xem [Choose between managed policies and inline policies](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies-choosing-managed-or-inline.html) trong *IAM User Guide*.

### Resource-based policy (Policy dựa trên resource)

Resource-based policy là các tài liệu JSON policy mà bạn gắn vào một resource. Ví dụ gồm *role trust policy* của IAM và *bucket policy* của Amazon S3. Trong các service hỗ trợ resource-based policy, quản trị viên service có thể dùng chúng để kiểm soát truy cập tới một resource cụ thể. Bạn phải [chỉ định một principal](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_elements_principal.html) trong resource-based policy.

Resource-based policy là các inline policy nằm trong service đó. Bạn không thể dùng AWS managed policy từ IAM trong một resource-based policy.

### Các loại policy khác (Other policy types)

AWS hỗ trợ thêm các loại policy có thể đặt ra mức permission tối đa được cấp bởi các loại policy phổ biến hơn:

- **Permissions boundaries** – Đặt mức permission tối đa mà một identity-based policy có thể cấp cho một IAM entity. Để biết thêm thông tin, xem [Permissions boundaries for IAM entities](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies_boundaries.html) trong *IAM User Guide*.
- **Service control policies (SCPs)** – Chỉ định mức permission tối đa cho một organization hoặc organizational unit trong AWS Organizations. Để biết thêm thông tin, xem [Service control policies](https://docs.aws.amazon.com/organizations/latest/userguide/orgs_manage_policies_scps.html) trong *AWS Organizations User Guide*.
- **Resource control policies (RCPs)** – Đặt mức permission tối đa khả dụng cho các resource trong các account của bạn. Để biết thêm thông tin, xem [Resource control policies (RCPs)](https://docs.aws.amazon.com/organizations/latest/userguide/orgs_manage_policies_rcps.html) trong *AWS Organizations User Guide*.
- **Session policies** – Các policy nâng cao được truyền làm tham số khi tạo một session tạm thời cho role hoặc federated user. Để biết thêm thông tin, xem [Session policies](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies.html#policies_session) trong *IAM User Guide*.

### Nhiều loại policy cùng lúc (Multiple policy types)

Khi nhiều loại policy cùng áp dụng cho một request, permission cuối cùng sẽ phức tạp hơn để hiểu. Để tìm hiểu cách AWS xác định có cho phép một request hay không khi có nhiều loại policy liên quan, xem [Policy evaluation logic](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_evaluation-logic.html) trong *IAM User Guide*.

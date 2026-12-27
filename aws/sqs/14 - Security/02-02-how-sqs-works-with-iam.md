# Amazon Simple Queue Service hoạt động với IAM như thế nào (How Amazon Simple Queue Service works with IAM)

> Nguồn: [How Amazon Simple Queue Service works with IAM](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/security_iam_service-with-iam.html)

Trước khi dùng IAM để quản lý truy cập tới Amazon SQS, hãy tìm hiểu những tính năng IAM nào có thể dùng với Amazon SQS.

**Các tính năng IAM bạn có thể dùng với Amazon Simple Queue Service (IAM features you can use with Amazon Simple Queue Service)**

| Tính năng IAM (IAM feature) | Amazon SQS hỗ trợ (Amazon SQS support) |
| --- | --- |
| [Identity-based policies](#identity-based-policy-cho-amazon-sqs-identity-based-policies-for-amazon-sqs) | Có |
| [Resource-based policies](#resource-based-policy-trong-amazon-sqs-resource-based-policies-within-amazon-sqs) | Có |
| [Policy actions](#policy-action-cho-amazon-sqs-policy-actions-for-amazon-sqs) | Có |
| [Policy resources](#policy-resource-cho-amazon-sqs-policy-resources-for-amazon-sqs) | Có |
| [Policy condition keys (riêng của service)](#policy-condition-key-cho-amazon-sqs-policy-condition-keys-for-amazon-sqs) | Có |
| [ACLs](#acl-trong-amazon-sqs-acls-in-amazon-sqs) | Không |
| [ABAC (tag trong policy)](#abac-với-amazon-sqs-abac-with-amazon-sqs) | Một phần (Partial) |
| [Temporary credentials](#dùng-credentials-tạm-thời-với-amazon-sqs-using-temporary-credentials-with-amazon-sqs) | Có |
| [Forward access sessions (FAS)](#forward-access-session-cho-amazon-sqs-forward-access-sessions-for-amazon-sqs) | Có |
| [Service roles](#service-role-cho-amazon-sqs-service-roles-for-amazon-sqs) | Có |
| [Service-linked roles](#service-linked-role-cho-amazon-sqs-service-linked-roles-for-amazon-sqs) | Không |

Để có cái nhìn tổng quan về cách Amazon SQS và các AWS service khác làm việc với hầu hết các tính năng IAM, xem [AWS services that work with IAM](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_aws-services-that-work-with-iam.html) trong *IAM User Guide*.

## Kiểm soát truy cập (Access control)

Access control list (ACL) kiểm soát principal nào (thành viên account, user, hoặc role) có permission truy cập một resource. ACL tương tự resource-based policy, mặc dù chúng không dùng định dạng tài liệu JSON policy.

Amazon S3, AWS WAF và Amazon VPC là các ví dụ về service hỗ trợ ACL. Để tìm hiểu thêm về ACL, xem [Access control list (ACL) overview](https://docs.aws.amazon.com/AmazonS3/latest/userguide/acl-overview.html) trong *Amazon Simple Storage Service Developer Guide*.

> **Lưu ý (Note)**
>
> Điều quan trọng cần hiểu là mọi AWS account đều có thể ủy quyền (delegate) permission của mình cho các user thuộc account đó. Truy cập cross-account cho phép bạn chia sẻ quyền truy cập tới AWS resource mà không phải quản lý thêm user. Để biết thông tin về việc dùng truy cập cross-account, xem [Enabling Cross-Account Access](https://docs.aws.amazon.com/IAM/latest/UserGuide/Delegation.html) trong *IAM User Guide*.
>
> Xem [Limitations of Amazon SQS custom policies](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-limitations-of-custom-policies.html) để biết thêm chi tiết về permission cross-content và condition key trong các custom policy của Amazon SQS.

## Identity-based policy cho Amazon SQS (Identity-based policies for Amazon SQS)

**Hỗ trợ identity-based policy:** Có

Identity-based policy là các tài liệu JSON permissions policy mà bạn có thể gắn vào một danh tính, như IAM user, group user, hoặc role. Các policy này kiểm soát user và role có thể thực hiện action nào, trên resource nào, và dưới condition nào. Để tìm hiểu cách tạo identity-based policy, xem [Define custom IAM permissions with customer managed policies](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies_create.html) trong *IAM User Guide*.

Với IAM identity-based policy, bạn có thể chỉ định các action và resource được cho phép hoặc bị từ chối, cũng như các condition mà theo đó action được cho phép hoặc bị từ chối. Để tìm hiểu về tất cả element bạn có thể dùng trong một JSON policy, xem [IAM JSON policy elements reference](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_elements.html) trong *IAM User Guide*.

### Ví dụ identity-based policy cho Amazon SQS (Identity-based policy examples for Amazon SQS)

Để xem các ví dụ về identity-based policy của Amazon SQS, xem [Policy best practices](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-basic-examples-of-iam-policies.html#security_iam_id-based-policy-examples).

## Resource-based policy trong Amazon SQS (Resource-based policies within Amazon SQS)

**Hỗ trợ resource-based policy:** Có

Resource-based policy là các tài liệu JSON policy mà bạn gắn vào một resource. Ví dụ về resource-based policy là *role trust policy* của IAM và *bucket policy* của Amazon S3. Trong các service hỗ trợ resource-based policy, quản trị viên service có thể dùng chúng để kiểm soát truy cập tới một resource cụ thể. Với resource mà policy được gắn vào, policy định nghĩa principal được chỉ định có thể thực hiện action nào trên resource đó và dưới condition nào. Bạn phải [chỉ định một principal](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_elements_principal.html) trong resource-based policy. Principal có thể là account, user, role, federated user, hoặc AWS service.

Để bật truy cập cross-account, bạn có thể chỉ định toàn bộ một account hoặc các IAM entity ở account khác làm principal trong resource-based policy. Để biết thêm thông tin, xem [Cross account resource access in IAM](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies-cross-account-resource-access.html) trong *IAM User Guide*.

## Policy action cho Amazon SQS (Policy actions for Amazon SQS)

**Hỗ trợ policy action:** Có

Quản trị viên có thể dùng AWS JSON policy để chỉ định ai có quyền truy cập vào cái gì. Tức là, **principal** nào có thể thực hiện **action** nào trên **resource** nào, và dưới **condition** nào.

Element `Action` của một JSON policy mô tả các action mà bạn có thể dùng để cho phép hoặc từ chối truy cập trong policy. Đưa action vào policy để cấp permission thực hiện thao tác tương ứng.

Để xem danh sách action của Amazon SQS, xem [Resources Defined by Amazon Simple Queue Service](https://docs.aws.amazon.com/IAM/latest/UserGuide/list_amazonsqs.html#amazonsqs-resources-for-iam-policies) trong *Service Authorization Reference*.

Policy action trong Amazon SQS dùng tiền tố sau trước action:

```
sqs
```

Để chỉ định nhiều action trong một statement, hãy phân tách chúng bằng dấu phẩy.

```
"Action": [
      "sqs:action1",
      "sqs:action2"
         ]
```

Để xem các ví dụ về identity-based policy của Amazon SQS, xem [Policy best practices](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-basic-examples-of-iam-policies.html#security_iam_id-based-policy-examples).

## Policy resource cho Amazon SQS (Policy resources for Amazon SQS)

**Hỗ trợ policy resource:** Có

Quản trị viên có thể dùng AWS JSON policy để chỉ định ai có quyền truy cập vào cái gì. Tức là, **principal** nào có thể thực hiện **action** nào trên **resource** nào, và dưới **condition** nào.

Element JSON policy `Resource` chỉ định object hoặc các object mà action áp dụng. Theo best practice, hãy chỉ định resource bằng [Amazon Resource Name (ARN)](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference-arns.html) của nó. Với các action không hỗ trợ permission ở cấp resource (resource-level permission), hãy dùng ký tự đại diện (\*) để chỉ ra rằng statement áp dụng cho tất cả resource.

```
"Resource": "*"
```

Để xem danh sách các loại resource của Amazon SQS và ARN của chúng, xem [Actions Defined by Amazon Simple Queue Service](https://docs.aws.amazon.com/IAM/latest/UserGuide/list_amazonsqs.html#amazonsqs-actions-as-permissions) trong *Service Authorization Reference*. Để tìm hiểu với action nào bạn có thể chỉ định ARN của mỗi resource, xem [Resources Defined by Amazon Simple Queue Service](https://docs.aws.amazon.com/IAM/latest/UserGuide/list_amazonsqs.html#amazonsqs-resources-for-iam-policies).

> **Ghi chú của người dịch:** hai link trong các mục "Policy action" và "Policy resource" của bản gốc có vẻ bị đảo: danh sách **action** nằm ở mục *Actions Defined by…* (`#amazonsqs-actions-as-permissions`), còn danh sách **loại resource và ARN** nằm ở mục *Resources Defined by…* (`#amazonsqs-resources-for-iam-policies`).

Để xem các ví dụ về identity-based policy của Amazon SQS, xem [Policy best practices](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-basic-examples-of-iam-policies.html#security_iam_id-based-policy-examples).

## Policy condition key cho Amazon SQS (Policy condition keys for Amazon SQS)

**Hỗ trợ policy condition key riêng của service:** Có

Quản trị viên có thể dùng AWS JSON policy để chỉ định ai có quyền truy cập vào cái gì. Tức là, **principal** nào có thể thực hiện **action** nào trên **resource** nào, và dưới **condition** nào.

Element `Condition` chỉ định khi nào statement được thực thi dựa trên các tiêu chí đã định nghĩa. Bạn có thể tạo các biểu thức điều kiện dùng [condition operator](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_elements_condition_operators.html), như bằng (equals) hoặc nhỏ hơn (less than), để so khớp condition trong policy với các giá trị trong request. Để xem tất cả global condition key của AWS, xem [AWS global condition context keys](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_condition-keys.html) trong *IAM User Guide*.

Để xem danh sách condition key của Amazon SQS, xem [Condition Keys for Amazon Simple Queue Service](https://docs.aws.amazon.com/IAM/latest/UserGuide/list_amazonsqs.html#amazonsqs-policy-keys) trong *Service Authorization Reference*. Để tìm hiểu bạn có thể dùng condition key với action và resource nào, xem [Resources Defined by Amazon Simple Queue Service](https://docs.aws.amazon.com/IAM/latest/UserGuide/list_amazonsqs.html#amazonsqs-resources-for-iam-policies).

Để xem các ví dụ về identity-based policy của Amazon SQS, xem [Policy best practices](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-basic-examples-of-iam-policies.html#security_iam_id-based-policy-examples).

## ACL trong Amazon SQS (ACLs in Amazon SQS)

**Hỗ trợ ACL:** Không

Access control list (ACL) kiểm soát principal nào (thành viên account, user, hoặc role) có permission truy cập một resource. ACL tương tự resource-based policy, mặc dù chúng không dùng định dạng tài liệu JSON policy.

## ABAC với Amazon SQS (ABAC with Amazon SQS)

**Hỗ trợ ABAC (tag trong policy):** Một phần

Kiểm soát truy cập dựa trên thuộc tính (attribute-based access control – ABAC) là một chiến lược ủy quyền định nghĩa permission dựa trên các thuộc tính gọi là tag. Bạn có thể gắn tag vào IAM entity và AWS resource, rồi thiết kế ABAC policy để cho phép thao tác khi tag của principal khớp với tag trên resource.

Để kiểm soát truy cập dựa trên tag, bạn cung cấp thông tin tag trong [condition element](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_elements_condition.html) của policy bằng các condition key `aws:ResourceTag/key-name`, `aws:RequestTag/key-name`, hoặc `aws:TagKeys`.

Nếu một service hỗ trợ cả ba condition key cho mọi loại resource, giá trị là **Có** cho service đó. Nếu service chỉ hỗ trợ cả ba condition key cho một số loại resource, giá trị là **Một phần**.

Để biết thêm thông tin về ABAC, xem [Define permissions with ABAC authorization](https://docs.aws.amazon.com/IAM/latest/UserGuide/introduction_attribute-based-access-control.html) trong *IAM User Guide*. Để xem tutorial với các bước thiết lập ABAC, xem [Use attribute-based access control (ABAC)](https://docs.aws.amazon.com/IAM/latest/UserGuide/tutorial_attribute-based-access-control.html) trong *IAM User Guide*.

## Dùng credentials tạm thời với Amazon SQS (Using temporary credentials with Amazon SQS)

**Hỗ trợ credentials tạm thời:** Có

Credentials tạm thời (temporary credentials) cung cấp quyền truy cập ngắn hạn tới AWS resource và được tạo tự động khi bạn dùng federation hoặc chuyển role. AWS khuyến nghị bạn tạo động (dynamically) credentials tạm thời thay vì dùng access key dài hạn. Để biết thêm thông tin, xem [Temporary security credentials in IAM](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_credentials_temp.html) và [AWS services that work with IAM](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_aws-services-that-work-with-iam.html) trong *IAM User Guide*.

## Forward access session cho Amazon SQS (Forward access sessions for Amazon SQS)

**Hỗ trợ forward access session (FAS):** Có

Forward access session (FAS) dùng permission của principal gọi một AWS service, kết hợp với AWS service đang gửi request, để gửi request tới các service phía sau (downstream). Để biết chi tiết về policy khi gửi request FAS, xem [Forward access sessions](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_forward_access_sessions.html).

## Service role cho Amazon SQS (Service roles for Amazon SQS)

**Hỗ trợ service role:** Có

Service role là một [IAM role](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_roles.html) mà một service assume để thực hiện các action thay mặt bạn. Quản trị viên IAM có thể tạo, sửa, và xóa service role từ bên trong IAM. Để biết thêm thông tin, xem [Create a role to delegate permissions to an AWS service](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_roles_create_for-service.html) trong *IAM User Guide*.

> **Cảnh báo (Warning)**
>
> Việc thay đổi permission của một service role có thể làm hỏng chức năng của Amazon SQS. Chỉ sửa service role khi Amazon SQS có hướng dẫn làm như vậy.

## Service-linked role cho Amazon SQS (Service-linked roles for Amazon SQS)

**Hỗ trợ service-linked role:** Không

Service-linked role là một loại service role được liên kết với một AWS service. Service có thể assume role để thực hiện action thay mặt bạn. Service-linked role xuất hiện trong AWS account của bạn và thuộc sở hữu của service. Quản trị viên IAM có thể xem, nhưng không thể sửa permission của service-linked role.

Để biết chi tiết về việc tạo hoặc quản lý service-linked role, xem [AWS services that work with IAM](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_aws-services-that-work-with-iam.html). Tìm một service trong bảng có `Yes` ở cột **Service-linked role**. Chọn link **Yes** để xem tài liệu về service-linked role của service đó.

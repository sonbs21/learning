# How AWS Lambda works with IAM

> Nguồn: **AWS Lambda Developer Guide — How AWS Lambda works with IAM**
> <https://docs.aws.amazon.com/lambda/latest/dg/security_iam_service-with-iam.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Identity-based policy cho Lambda](#1-identity-based-policy-cho-lambda)
   - [1.1. Ví dụ identity-based policy cho Lambda](#11-ví-dụ-identity-based-policy-cho-lambda)
2. [Resource-based policy trong Lambda](#2-resource-based-policy-trong-lambda)
3. [Policy action cho Lambda](#3-policy-action-cho-lambda)
4. [Policy resource cho Lambda](#4-policy-resource-cho-lambda)
5. [Policy condition key cho Lambda](#5-policy-condition-key-cho-lambda)
6. [ACL trong Lambda](#6-acl-trong-lambda)
7. [ABAC với Lambda](#7-abac-với-lambda)
8. [Dùng thông tin xác thực tạm thời với Lambda](#8-dùng-thông-tin-xác-thực-tạm-thời-với-lambda)
9. [Forward access session cho Lambda](#9-forward-access-session-cho-lambda)
10. [Service role cho Lambda](#10-service-role-cho-lambda)
11. [Service-linked role cho Lambda](#11-service-linked-role-cho-lambda)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Trước khi dùng IAM để quản lý truy cập Lambda, hãy tìm hiểu các tính năng IAM nào có thể dùng với Lambda.

| Tính năng IAM | Lambda hỗ trợ |
| --- | --- |
| [Identity-based policy](#1-identity-based-policy-cho-lambda) | Có |
| [Resource-based policy](#2-resource-based-policy-trong-lambda) | Có |
| [Policy action](#3-policy-action-cho-lambda) | Có |
| [Policy resource](#4-policy-resource-cho-lambda) | Có |
| [Policy condition key (riêng của dịch vụ)](#5-policy-condition-key-cho-lambda) | Có |
| [ACL](#6-acl-trong-lambda) | Không |
| [ABAC (tag trong policy)](#7-abac-với-lambda) | Một phần |
| [Thông tin xác thực tạm thời](#8-dùng-thông-tin-xác-thực-tạm-thời-với-lambda) | Có |
| [Forward access session (FAS)](#9-forward-access-session-cho-lambda) | Không |
| [Service role](#10-service-role-cho-lambda) | Có |
| [Service-linked role](#11-service-linked-role-cho-lambda) | Một phần |

Để có cái nhìn tổng quan về cách Lambda và các dịch vụ AWS khác hoạt động với hầu hết tính năng IAM, xem [AWS services that work with IAM](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_aws-services-that-work-with-iam.html) trong *IAM User Guide*.

## 1. Identity-based policy cho Lambda

**📘 Theo docs AWS**

**Hỗ trợ identity-based policy:** Có

Identity-based policy là các tài liệu JSON permissions policy mà bạn có thể gắn vào một identity, như một IAM user, nhóm người dùng hoặc role. Các policy này kiểm soát user và role có thể thực hiện action nào, trên tài nguyên nào, và dưới điều kiện nào. Để tìm hiểu cách tạo một identity-based policy, xem [Define custom IAM permissions with customer managed policies](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies_create.html) trong *IAM User Guide*.

Với IAM identity-based policy, bạn có thể chỉ định các action và tài nguyên được cho phép hoặc bị từ chối, cũng như các điều kiện để action được cho phép hoặc bị từ chối. Để tìm hiểu mọi phần tử bạn có thể dùng trong một JSON policy, xem [IAM JSON policy elements reference](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_elements.html) trong *IAM User Guide*.

### 1.1. Ví dụ identity-based policy cho Lambda

Để xem các ví dụ về identity-based policy của Lambda, xem [Identity-based policy examples for AWS Lambda](06-03-02-security_iam_id-based-policy-examples.md).

## 2. Resource-based policy trong Lambda

**📘 Theo docs AWS**

**Hỗ trợ resource-based policy:** Có

Resource-based policy là các tài liệu JSON policy mà bạn gắn vào một tài nguyên. Ví dụ về resource-based policy là IAM *role trust policy* và Amazon S3 *bucket policy*. Trong các dịch vụ hỗ trợ resource-based policy, quản trị viên dịch vụ có thể dùng chúng để kiểm soát truy cập tới một tài nguyên cụ thể. Với tài nguyên được gắn policy, policy định nghĩa một principal cụ thể có thể thực hiện action nào trên tài nguyên đó và dưới điều kiện nào. Bạn phải [chỉ định một principal](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_elements_principal.html) trong một resource-based policy. Principal có thể gồm account, user, role, người dùng federated hoặc dịch vụ AWS.

Để cho phép truy cập cross-account, bạn có thể chỉ định cả một account hoặc các IAM entity trong một account khác làm principal trong một resource-based policy. Để biết thêm thông tin, xem [Cross account resource access in IAM](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies-cross-account-resource-access.html) trong *IAM User Guide*.

Bạn có thể gắn một resource-based policy vào một Lambda function hoặc layer. Policy này định nghĩa principal nào có thể thực hiện action trên function hoặc layer đó.

Để tìm hiểu cách gắn một resource-based policy vào một function hoặc layer, xem [Working with resource-based policies in Lambda](../03%20-%20Event%20Functions/03-23-02-02-00-access-control-resource-based.md).

## 3. Policy action cho Lambda

**📘 Theo docs AWS**

**Hỗ trợ policy action:** Có

Quản trị viên có thể dùng AWS JSON policy để chỉ định ai có quyền truy cập cái gì. Tức là **principal** nào có thể thực hiện **action** nào trên **resource** nào, và dưới **condition** nào.

Phần tử `Action` của một JSON policy mô tả các action mà bạn có thể dùng để cho phép hoặc từ chối truy cập trong một policy. Đưa action vào một policy để cấp quyền thực hiện thao tác tương ứng.

Để xem danh sách action của Lambda, xem [Actions defined by AWS Lambda](https://docs.aws.amazon.com/IAM/latest/UserGuide/list_awslambda.html#awslambda-actions-as-permissions) trong *Service Authorization Reference*.

Policy action trong Lambda dùng tiền tố sau trước action:

```
lambda
```

Để chỉ định nhiều action trong một statement, phân cách chúng bằng dấu phẩy.

```
"Action": [
      "lambda:action1",
      "lambda:action2"
         ]
```

Để xem các ví dụ về identity-based policy của Lambda, xem [Identity-based policy examples for AWS Lambda](06-03-02-security_iam_id-based-policy-examples.md).

## 4. Policy resource cho Lambda

**📘 Theo docs AWS**

**Hỗ trợ policy resource:** Có

Quản trị viên có thể dùng AWS JSON policy để chỉ định ai có quyền truy cập cái gì. Tức là **principal** nào có thể thực hiện **action** nào trên **resource** nào, và dưới **condition** nào.

Phần tử JSON policy `Resource` chỉ định một hoặc nhiều đối tượng mà action áp dụng. Một thực hành tốt nhất là chỉ định tài nguyên bằng [Amazon Resource Name (ARN)](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference-arns.html) của nó. Với các action không hỗ trợ quyền ở mức tài nguyên, dùng ký tự đại diện (\*) để cho biết statement áp dụng cho mọi tài nguyên.

```
"Resource": "*"
```

Để xem danh sách các loại tài nguyên Lambda và ARN của chúng, xem [Resource types defined by AWS Lambda](https://docs.aws.amazon.com/IAM/latest/UserGuide/list_awslambda.html#awslambda-resources-for-iam-policies) trong *Service Authorization Reference*. Để tìm hiểu bạn có thể chỉ định ARN của mỗi tài nguyên với action nào, xem [Actions defined by AWS Lambda](https://docs.aws.amazon.com/IAM/latest/UserGuide/list_awslambda.html#awslambda-actions-as-permissions).

Để xem các ví dụ về identity-based policy của Lambda, xem [Identity-based policy examples for AWS Lambda](06-03-02-security_iam_id-based-policy-examples.md).

## 5. Policy condition key cho Lambda

**📘 Theo docs AWS**

**Hỗ trợ policy condition key riêng của dịch vụ:** Có

Quản trị viên có thể dùng AWS JSON policy để chỉ định ai có quyền truy cập cái gì. Tức là **principal** nào có thể thực hiện **action** nào trên **resource** nào, và dưới **condition** nào.

Phần tử `Condition` chỉ định khi nào statement được thực thi dựa trên tiêu chí đã định nghĩa. Bạn có thể tạo các biểu thức điều kiện dùng [condition operator](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_elements_condition_operators.html), như bằng hoặc nhỏ hơn, để khớp điều kiện trong policy với các giá trị trong request. Để xem mọi AWS global condition key, xem [AWS global condition context keys](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_condition-keys.html) trong *IAM User Guide*.

Để xem danh sách condition key của Lambda, xem [Condition keys for AWS Lambda](https://docs.aws.amazon.com/IAM/latest/UserGuide/list_awslambda.html#awslambda-policy-keys) trong *Service Authorization Reference*. Để tìm hiểu bạn có thể dùng một condition key với action và tài nguyên nào, xem [Actions defined by AWS Lambda](https://docs.aws.amazon.com/IAM/latest/UserGuide/list_awslambda.html#awslambda-actions-as-permissions).

Để xem các ví dụ về identity-based policy của Lambda, xem [Identity-based policy examples for AWS Lambda](06-03-02-security_iam_id-based-policy-examples.md).

## 6. ACL trong Lambda

**📘 Theo docs AWS**

**Hỗ trợ ACL:** Không

Access control list (ACL) kiểm soát principal nào (thành viên account, user hoặc role) có quyền truy cập một tài nguyên. ACL tương tự resource-based policy, dù chúng không dùng định dạng tài liệu JSON policy.

## 7. ABAC với Lambda

**📘 Theo docs AWS**

**Hỗ trợ ABAC (tag trong policy):** Một phần

Attribute-based access control (ABAC) là một chiến lược cấp quyền định nghĩa quyền dựa trên các thuộc tính gọi là tag. Bạn có thể gắn tag vào IAM entity và tài nguyên AWS, rồi thiết kế các ABAC policy để cho phép thao tác khi tag của principal khớp với tag trên tài nguyên.

Để kiểm soát truy cập dựa trên tag, bạn cung cấp thông tin tag trong [phần tử condition](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_elements_condition.html) của một policy bằng các condition key `aws:ResourceTag/key-name`, `aws:RequestTag/key-name` hoặc `aws:TagKeys`.

Nếu một dịch vụ hỗ trợ cả ba condition key cho mọi loại tài nguyên, giá trị là **Yes** cho dịch vụ đó. Nếu một dịch vụ chỉ hỗ trợ cả ba condition key cho một số loại tài nguyên, giá trị là **Partial**.

Để biết thêm về ABAC, xem [Define permissions with ABAC authorization](https://docs.aws.amazon.com/IAM/latest/UserGuide/introduction_attribute-based-access-control.html) trong *IAM User Guide*. Để xem hướng dẫn có các bước thiết lập ABAC, xem [Use attribute-based access control (ABAC)](https://docs.aws.amazon.com/IAM/latest/UserGuide/tutorial_attribute-based-access-control.html) trong *IAM User Guide*.

Để biết thêm về việc gắn tag cho tài nguyên Lambda, xem [Using attribute-based access control in Lambda](../03%20-%20Event%20Functions/03-23-02-03-00-attribute-based-access-control.md).

## 8. Dùng thông tin xác thực tạm thời với Lambda

**📘 Theo docs AWS**

**Hỗ trợ thông tin xác thực tạm thời:** Có

Thông tin xác thực tạm thời cung cấp quyền truy cập ngắn hạn vào tài nguyên AWS và được tạo tự động khi bạn dùng federation hoặc chuyển role. AWS khuyến nghị bạn tạo động thông tin xác thực tạm thời thay vì dùng access key dài hạn. Để biết thêm thông tin, xem [Temporary security credentials in IAM](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_credentials_temp.html) và [AWS services that work with IAM](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_aws-services-that-work-with-iam.html) trong *IAM User Guide*.

## 9. Forward access session cho Lambda

**📘 Theo docs AWS**

**Hỗ trợ forward access session (FAS):** Không

Forward access session (FAS) dùng quyền của principal gọi một dịch vụ AWS, kết hợp với dịch vụ AWS đang yêu cầu, để gửi request tới các dịch vụ phía sau. Để biết chi tiết về policy khi tạo FAS request, xem [Forward access sessions](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_forward_access_sessions.html).

**💡 Giải thích thêm**

Vì không có FAS, function **không** kế thừa quyền của bên gọi. Dù ai invoke, code trong function luôn chạy với quyền của execution role. Muốn giới hạn theo từng người dùng, bạn phải tự kiểm tra trong code.

## 10. Service role cho Lambda

**📘 Theo docs AWS**

**Hỗ trợ service role:** Có

Một service role là một [IAM role](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_roles.html) mà một dịch vụ assume để thực hiện action thay mặt bạn. Một quản trị viên IAM có thể tạo, sửa và xóa service role từ trong IAM. Để biết thêm thông tin, xem [Create a role to delegate permissions to an AWS service](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_roles_create_for-service.html) trong *IAM User Guide*.

Trong Lambda, một service role được gọi là một [execution role](../03%20-%20Event%20Functions/03-23-01-00-lambda-intro-execution-role.md).

> **Cảnh báo**
>
> Việc thay đổi quyền của một execution role có thể làm hỏng chức năng của Lambda.

## 11. Service-linked role cho Lambda

**📘 Theo docs AWS**

**Hỗ trợ service-linked role:** Một phần

Một service-linked role là một loại service role được liên kết với một dịch vụ AWS. Dịch vụ có thể assume role để thực hiện một action thay mặt bạn. Service-linked role xuất hiện trong AWS account của bạn và thuộc sở hữu của dịch vụ. Một quản trị viên IAM có thể xem, nhưng không thể sửa, quyền của service-linked role.

Lambda dùng service-linked role `AWSServiceRoleForLambda` cho Lambda capacity provider. Để biết thêm về role này, xem [Using service-linked roles for Lambda](06-02-using-service-linked-roles.md). Lambda@Edge cũng có các service-linked role. Để biết thêm về các role đó, xem [Service-Linked Roles for Lambda@Edge](https://docs.aws.amazon.com/AmazonCloudFront/latest/DeveloperGuide/lambda-edge-permissions.html#using-service-linked-roles) trong *Amazon CloudFront Developer Guide*.

Để biết chi tiết về việc tạo hoặc quản lý service-linked role, xem [AWS services that work with IAM](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_aws-services-that-work-with-iam.html). Tìm một dịch vụ trong bảng có `Yes` ở cột **Service-linked role**. Chọn link **Yes** để xem tài liệu về service-linked role của dịch vụ đó.

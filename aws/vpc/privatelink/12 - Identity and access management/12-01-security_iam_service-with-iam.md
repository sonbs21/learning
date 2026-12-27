# How AWS PrivateLink works with IAM

> Nguồn: **AWS PrivateLink Guide — How AWS PrivateLink works with IAM**
> <https://docs.aws.amazon.com/vpc/latest/privatelink/security_iam_service-with-iam.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Identity-based policy cho AWS PrivateLink](#1-identity-based-policy-cho-aws-privatelink)
2. [Resource-based policy trong AWS PrivateLink](#2-resource-based-policy-trong-aws-privatelink)
3. [Policy action cho AWS PrivateLink](#3-policy-action-cho-aws-privatelink)
4. [Policy resource cho AWS PrivateLink](#4-policy-resource-cho-aws-privatelink)
5. [Policy condition key cho AWS PrivateLink](#5-policy-condition-key-cho-aws-privatelink)
6. [ACL trong AWS PrivateLink](#6-acl-trong-aws-privatelink)
7. [ABAC với AWS PrivateLink](#7-abac-với-aws-privatelink)
8. [Dùng credential tạm thời với AWS PrivateLink](#8-dùng-credential-tạm-thời-với-aws-privatelink)
9. [Quyền principal xuyên dịch vụ cho AWS PrivateLink](#9-quyền-principal-xuyên-dịch-vụ-cho-aws-privatelink)
10. [Service role cho AWS PrivateLink](#10-service-role-cho-aws-privatelink)
11. [Service-linked role cho AWS PrivateLink](#11-service-linked-role-cho-aws-privatelink)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Trước khi dùng IAM để quản lý quyền truy cập AWS PrivateLink, hãy tìm hiểu những tính năng IAM nào dùng được với AWS PrivateLink.

| Tính năng IAM | AWS PrivateLink hỗ trợ |
| --- | --- |
| [Identity-based policies](#security_iam_service-with-iam-id-based-policies) | Có |
| [Resource-based policies](#security_iam_service-with-iam-resource-based-policies) | Có |
| [Policy actions](#security_iam_service-with-iam-id-based-policies-actions) | Có |
| [Policy resources](#security_iam_service-with-iam-id-based-policies-resources) | Có |
| [Policy condition keys (service-specific)](#security_iam_service-with-iam-id-based-policies-conditionkeys) | Có |
| [ACLs](#security_iam_service-with-iam-acls) | Không |
| [ABAC (tags in policies)](#security_iam_service-with-iam-tags) | Có |
| [Temporary credentials](#security_iam_service-with-iam-roles-tempcreds) | Có |
| [Principal permissions](#security_iam_service-with-iam-principal-permissions) | Có |
| [Service roles](#security_iam_service-with-iam-roles-service) | Không |
| [Service-linked roles](#security_iam_service-with-iam-roles-service-linked) | Không |

Để có cái nhìn tổng quát về cách AWS PrivateLink và các dịch vụ AWS khác hoạt động với đa số tính năng IAM, xem [AWS services that work with IAM](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_aws-services-that-work-with-iam.html) trong *IAM User Guide*.

---

<a id="security_iam_service-with-iam-id-based-policies"></a>

## 1. Identity-based policy cho AWS PrivateLink

**📘 Theo docs AWS**

**Hỗ trợ identity-based policy:** Có

Identity-based policy là các JSON permissions policy document bạn có thể gắn vào một identity, chẳng hạn IAM user, nhóm user hoặc role. Các policy này kiểm soát user và role được thực hiện action nào, trên tài nguyên nào và trong điều kiện nào. Để biết cách tạo identity-based policy, xem [Define custom IAM permissions with customer managed policies](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies_create.html) trong *IAM User Guide*.

Với IAM identity-based policy, bạn có thể chỉ định các action và tài nguyên được cho phép hoặc bị từ chối, cũng như các điều kiện mà action được cho phép hoặc bị từ chối. Để biết về mọi phần tử bạn có thể dùng trong JSON policy, xem [IAM JSON policy elements reference](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_elements.html) trong *IAM User Guide*.

<a id="security_iam_service-with-iam-id-based-policies-examples"></a>

### 1.1. Ví dụ identity-based policy cho AWS PrivateLink

Để xem các ví dụ identity-based policy của AWS PrivateLink, xem [Identity-based policy examples for AWS PrivateLink](12-02-security_iam_id-based-policy-examples.md).

---

<a id="security_iam_service-with-iam-resource-based-policies"></a>

## 2. Resource-based policy trong AWS PrivateLink

**📘 Theo docs AWS**

**Hỗ trợ resource-based policy:** Có

Resource-based policy là các JSON policy document bạn gắn vào một tài nguyên. Ví dụ về resource-based policy là *role trust policy* của IAM và *bucket policy* của Amazon S3. Trong các dịch vụ hỗ trợ resource-based policy, service administrator có thể dùng chúng để kiểm soát quyền truy cập một tài nguyên cụ thể. Với tài nguyên được gắn policy, policy định nghĩa một principal được chỉ định có thể thực hiện action nào trên tài nguyên đó và trong điều kiện nào. Bạn phải [chỉ định một principal](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_elements_principal.html) trong resource-based policy. Principal có thể gồm tài khoản, user, role, federated user hoặc dịch vụ AWS.

Để cho phép truy cập xuyên tài khoản, bạn có thể chỉ định cả một tài khoản hoặc các IAM entity trong tài khoản khác làm principal trong resource-based policy. Để biết thêm thông tin, xem [Cross account resource access in IAM](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies-cross-account-resource-access.html) trong *IAM User Guide*.

Dịch vụ AWS PrivateLink hỗ trợ một loại resource-based policy, gọi là *endpoint policy*. Endpoint policy kiểm soát AWS principal nào được dùng endpoint để truy cập endpoint service. Để biết thêm thông tin, xem [Control access to VPC endpoints using endpoint policies](12-03-vpc-endpoints-access.md).

---

<a id="security_iam_service-with-iam-id-based-policies-actions"></a>

## 3. Policy action cho AWS PrivateLink

**📘 Theo docs AWS**

**Hỗ trợ policy action:** Có

Quản trị viên có thể dùng AWS JSON policy để chỉ định ai được truy cập cái gì. Tức là **principal** nào được thực hiện **action** nào trên **resource** nào, và trong **condition** nào.

Phần tử `Action` của JSON policy mô tả các action bạn có thể dùng để cho phép hoặc từ chối truy cập trong policy. Đưa các action vào policy để cấp quyền thực hiện thao tác tương ứng.

**Action trong namespace ec2**

Một số action của AWS PrivateLink là một phần của Amazon EC2 API. Các policy action này dùng tiền tố `ec2`. Để biết thêm thông tin, xem [AWS PrivateLink actions](https://docs.aws.amazon.com/AWSEC2/latest/APIReference/operation-list-privatelink.html) trong *Amazon EC2 API Reference*.

**Action trong namespace vpce**

AWS PrivateLink cũng cung cấp permissions-only action `AllowMultiRegion`. Policy action này dùng tiền tố `vpce`.

---

<a id="security_iam_service-with-iam-id-based-policies-resources"></a>

## 4. Policy resource cho AWS PrivateLink

**📘 Theo docs AWS**

**Hỗ trợ policy resource:** Có

Quản trị viên có thể dùng AWS JSON policy để chỉ định ai được truy cập cái gì. Tức là **principal** nào được thực hiện **action** nào trên **resource** nào, và trong **condition** nào.

Phần tử `Resource` của JSON policy chỉ định một hoặc nhiều đối tượng mà action áp dụng. Best practice là chỉ định tài nguyên bằng [Amazon Resource Name (ARN)](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference-arns.html) của nó. Với các action không hỗ trợ quyền ở mức tài nguyên, dùng wildcard (\*) để cho biết statement áp dụng cho mọi tài nguyên.

```
"Resource": "*"
```

---

<a id="security_iam_service-with-iam-id-based-policies-conditionkeys"></a>

## 5. Policy condition key cho AWS PrivateLink

**📘 Theo docs AWS**

**Hỗ trợ policy condition key riêng của dịch vụ:** Có

Quản trị viên có thể dùng AWS JSON policy để chỉ định ai được truy cập cái gì. Tức là **principal** nào được thực hiện **action** nào trên **resource** nào, và trong **condition** nào.

Phần tử `Condition` chỉ định khi nào statement được thực thi, dựa trên các tiêu chí đã định nghĩa. Bạn có thể tạo các biểu thức điều kiện dùng [condition operator](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_elements_condition_operators.html), chẳng hạn bằng hoặc nhỏ hơn, để khớp điều kiện trong policy với các giá trị trong request. Để xem mọi AWS global condition key, xem [AWS global condition context keys](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_condition-keys.html) trong *IAM User Guide*.

Các condition key sau là riêng của AWS PrivateLink:

- `ec2:VpceMultiRegion`
- `ec2:VpceServiceName`
- `ec2:VpceServiceOwner`
- `ec2:VpceServicePrivateDnsName`
- `ec2:VpceServiceRegion`
- `ec2:VpceSupportedRegion`

Để biết thêm thông tin, xem [Condition keys for Amazon EC2](https://docs.aws.amazon.com/service-authorization/latest/reference/list_amazonec2.html#amazonec2-policy-keys).

---

<a id="security_iam_service-with-iam-acls"></a>

## 6. ACL trong AWS PrivateLink

**📘 Theo docs AWS**

**Hỗ trợ ACL:** Không

Access control list (ACL) kiểm soát những principal nào (thành viên tài khoản, user hoặc role) có quyền truy cập một tài nguyên. ACL tương tự resource-based policy, dù chúng không dùng định dạng JSON policy document.

---

<a id="security_iam_service-with-iam-tags"></a>

## 7. ABAC với AWS PrivateLink

**📘 Theo docs AWS**

**Hỗ trợ ABAC (tag trong policy):** Có

Attribute-based access control (ABAC) là một chiến lược cấp quyền, định nghĩa quyền dựa trên các thuộc tính gọi là tag. Bạn có thể gắn tag vào IAM entity và tài nguyên AWS, rồi thiết kế các ABAC policy để cho phép thao tác khi tag của principal khớp với tag trên tài nguyên.

Để kiểm soát quyền truy cập dựa trên tag, bạn cung cấp thông tin tag trong [phần tử condition](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_elements_condition.html) của policy bằng các condition key `aws:ResourceTag/key-name`, `aws:RequestTag/key-name` hoặc `aws:TagKeys`.

Nếu một dịch vụ hỗ trợ cả ba condition key cho mọi loại tài nguyên, giá trị của dịch vụ đó là **Yes** (Có). Nếu một dịch vụ chỉ hỗ trợ cả ba condition key cho một số loại tài nguyên, giá trị là **Partial** (Một phần).

Để biết thêm về ABAC, xem [Define permissions with ABAC authorization](https://docs.aws.amazon.com/IAM/latest/UserGuide/introduction_attribute-based-access-control.html) trong *IAM User Guide*. Để xem tutorial có các bước thiết lập ABAC, xem [Use attribute-based access control (ABAC)](https://docs.aws.amazon.com/IAM/latest/UserGuide/tutorial_attribute-based-access-control.html) trong *IAM User Guide*.

---

<a id="security_iam_service-with-iam-roles-tempcreds"></a>

## 8. Dùng credential tạm thời với AWS PrivateLink

**📘 Theo docs AWS**

**Hỗ trợ credential tạm thời:** Có

Credential tạm thời cung cấp quyền truy cập ngắn hạn tới tài nguyên AWS và được tự động tạo khi bạn dùng federation hoặc chuyển role. AWS khuyến nghị sinh credential tạm thời một cách động thay vì dùng access key dài hạn. Để biết thêm thông tin, xem [Temporary security credentials in IAM](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_credentials_temp.html) và [AWS services that work with IAM](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_aws-services-that-work-with-iam.html) trong *IAM User Guide*.

---

<a id="security_iam_service-with-iam-principal-permissions"></a>

## 9. Quyền principal xuyên dịch vụ cho AWS PrivateLink

**📘 Theo docs AWS**

**Hỗ trợ forward access sessions (FAS):** Có

Forward access sessions (FAS) dùng quyền của principal đang gọi một dịch vụ AWS, kết hợp với dịch vụ AWS đang yêu cầu, để gửi request tới các dịch vụ phía sau (downstream). Để biết chi tiết về policy khi gửi FAS request, xem [Forward access sessions](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_forward_access_sessions.html).

---

<a id="security_iam_service-with-iam-roles-service"></a>

## 10. Service role cho AWS PrivateLink

**📘 Theo docs AWS**

**Hỗ trợ service role:** Không

Service role là một [IAM role](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_roles.html) mà một dịch vụ assume để thực hiện action thay bạn. IAM administrator có thể tạo, sửa và xóa service role từ trong IAM. Để biết thêm thông tin, xem [Create a role to delegate permissions to an AWS service](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_roles_create_for-service.html) trong *IAM User Guide*.

---

<a id="security_iam_service-with-iam-roles-service-linked"></a>

## 11. Service-linked role cho AWS PrivateLink

**📘 Theo docs AWS**

**Hỗ trợ service-linked role:** Không

Service-linked role là một loại service role được liên kết với một dịch vụ AWS. Dịch vụ có thể assume role này để thực hiện một action thay bạn. Service-linked role xuất hiện trong tài khoản AWS của bạn và thuộc sở hữu của dịch vụ. IAM administrator có thể xem nhưng không sửa được quyền của service-linked role.

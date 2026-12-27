# How Amazon VPC works with IAM

> Nguồn: **Amazon VPC User Guide — How Amazon VPC works with IAM**
> <https://docs.aws.amazon.com/vpc/latest/userguide/security_iam_service-with-iam.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Action](#1-action)
2. [Resource](#2-resource)
3. [Condition key](#3-condition-key)
4. [Resource-based policy của Amazon VPC](#4-resource-based-policy-của-amazon-vpc)
5. [Cấp quyền dựa trên tag](#5-cấp-quyền-dựa-trên-tag)
6. [IAM role](#6-iam-role)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Trước khi dùng IAM để quản lý quyền truy cập Amazon VPC, bạn nên hiểu những tính năng IAM nào dùng được với Amazon VPC. Để có cái nhìn tổng quát về cách Amazon VPC và các dịch vụ AWS khác hoạt động với IAM, xem [AWS services that work with IAM](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_aws-services-that-work-with-iam.html) trong *IAM User Guide*.

Với IAM identity-based policy, bạn có thể chỉ định các action được cho phép hoặc bị từ chối. Với một số action, bạn có thể chỉ định tài nguyên và điều kiện mà action được cho phép hoặc bị từ chối. Amazon VPC hỗ trợ các action, tài nguyên và condition key cụ thể. Để biết về mọi phần tử bạn dùng trong JSON policy, xem [IAM JSON policy elements reference](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_elements.html) trong *IAM User Guide*.

---

<a id="security_iam_service-with-iam-id-based-policies-actions"></a>

## 1. Action

**📘 Theo docs AWS**

Quản trị viên có thể dùng AWS JSON policy để chỉ định ai được truy cập cái gì. Tức là **principal** nào được thực hiện **action** nào trên **resource** nào, và trong **condition** nào.

Phần tử `Action` của JSON policy mô tả các action bạn có thể dùng để cho phép hoặc từ chối truy cập trong policy. Đưa các action vào policy để cấp quyền thực hiện thao tác tương ứng.

Amazon VPC dùng chung API namespace với Amazon EC2. Các policy action trong Amazon VPC dùng tiền tố sau trước action: `ec2:`. Ví dụ, để cấp cho user quyền tạo VPC bằng thao tác API `CreateVpc`, bạn cấp quyền với action `ec2:CreateVpc`. Policy statement phải có phần tử `Action` hoặc `NotAction`.

Để chỉ định nhiều action trong một statement, phân tách chúng bằng dấu phẩy như trong ví dụ sau.

```json
"Action": [
      "ec2:action1",
      "ec2:action2"
]
```

Bạn có thể chỉ định nhiều action bằng wildcard (\*). Ví dụ, để chỉ định mọi action bắt đầu bằng từ `Describe`, đưa vào action sau.

```json
"Action": "ec2:Describe*"
```

Để xem danh sách các action của Amazon VPC, xem [Actions defined by Amazon EC2](https://docs.aws.amazon.com/service-authorization/latest/reference/list_amazonec2.html#amazonec2-actions-as-permissions) trong *Service Authorization Reference*.

---

<a id="security_iam_service-with-iam-id-based-policies-resources"></a>

## 2. Resource

**📘 Theo docs AWS**

Quản trị viên có thể dùng AWS JSON policy để chỉ định ai được truy cập cái gì. Tức là **principal** nào được thực hiện **action** nào trên **resource** nào, và trong **condition** nào.

Phần tử `Resource` của JSON policy chỉ định một hoặc nhiều đối tượng mà action áp dụng. Best practice là chỉ định tài nguyên bằng [Amazon Resource Name (ARN)](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference-arns.html) của nó. Với các action không hỗ trợ quyền ở mức tài nguyên, dùng wildcard (\*) để cho biết statement áp dụng cho mọi tài nguyên.

```
"Resource": "*"
```

Tài nguyên VPC có ARN như trong ví dụ sau.

```json
arn:${Partition}:ec2:${Region}:${Account}:vpc/${VpcId}
```

Ví dụ, để chỉ định VPC `vpc-1234567890abcdef0` trong statement, dùng ARN trong ví dụ sau.

```json
"Resource": "arn:aws:ec2:us-east-1:123456789012:vpc/vpc-1234567890abcdef0"
```

Để chỉ định mọi VPC trong một Region cụ thể thuộc một tài khoản cụ thể, dùng wildcard (\*).

```json
"Resource": "arn:aws:ec2:us-east-1:123456789012:vpc/*"
```

Một số action của Amazon VPC, chẳng hạn các action tạo tài nguyên, không thể thực hiện trên một tài nguyên cụ thể. Trong các trường hợp đó, bạn phải dùng wildcard (\*).

```json
"Resource": "*"
```

Nhiều Amazon EC2 API action liên quan tới nhiều tài nguyên. Để chỉ định nhiều tài nguyên trong một statement, phân tách các ARN bằng dấu phẩy.

```json
"Resource": [
      "resource1",
      "resource2"
]
```

Để xem danh sách các loại tài nguyên Amazon VPC và ARN của chúng, xem [Resource types defined by Amazon EC2](https://docs.aws.amazon.com/service-authorization/latest/reference/list_amazonec2.html#amazonec2-resources-for-iam-policies) trong *Service Authorization Reference*.

---

<a id="security_iam_service-with-iam-id-based-policies-conditionkeys"></a>

## 3. Condition key

**📘 Theo docs AWS**

Quản trị viên có thể dùng AWS JSON policy để chỉ định ai được truy cập cái gì. Tức là **principal** nào được thực hiện **action** nào trên **resource** nào, và trong **condition** nào.

Phần tử `Condition` chỉ định khi nào statement được thực thi, dựa trên các tiêu chí đã định nghĩa. Bạn có thể tạo các biểu thức điều kiện dùng [condition operator](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_elements_condition_operators.html), chẳng hạn bằng hoặc nhỏ hơn, để khớp điều kiện trong policy với các giá trị trong request. Để xem mọi AWS global condition key, xem [AWS global condition context keys](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_condition-keys.html) trong *IAM User Guide*.

Mọi Amazon EC2 action hỗ trợ các condition key `aws:RequestedRegion` và `ec2:Region`. Để biết thêm thông tin, xem [Example: Restrict access to a specific Region](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/ExamplePolicies_EC2.html#iam-example-region).

Amazon VPC định nghĩa tập condition key riêng và cũng hỗ trợ một số global condition key. Để xem danh sách condition key của Amazon VPC, xem [Condition keys for Amazon EC2](https://docs.aws.amazon.com/service-authorization/latest/reference/list_amazonec2.html#amazonec2-policy-keys) trong *Service Authorization Reference*. Để biết có thể dùng condition key với action và tài nguyên nào, xem [Actions defined by Amazon EC2](https://docs.aws.amazon.com/service-authorization/latest/reference/list_amazonec2.html#amazonec2-actions-as-permissions).

---

<a id="security_iam_service-with-iam-resource-based-policies"></a>

## 4. Resource-based policy của Amazon VPC

**📘 Theo docs AWS**

Resource-based policy là các JSON policy document chỉ định một principal được thực hiện action nào trên tài nguyên Amazon VPC và trong điều kiện nào.

Để cho phép truy cập xuyên tài khoản, bạn có thể chỉ định cả một tài khoản hoặc các IAM entity trong tài khoản khác làm [principal trong resource-based policy](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_elements_principal.html). Thêm một principal xuyên tài khoản vào resource-based policy chỉ là một nửa của việc thiết lập trust relationship. Khi principal và tài nguyên nằm ở các tài khoản AWS khác nhau, bạn cũng phải cấp cho principal entity quyền truy cập tài nguyên. Cấp quyền bằng cách gắn một identity-based policy vào entity đó. Tuy nhiên, nếu resource-based policy cấp quyền cho một principal trong cùng tài khoản, không cần thêm identity-based policy. Để biết thêm thông tin, xem [Cross account resource access in IAM](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies-cross-account-resource-access.html) trong *IAM User Guide*.

---

<a id="security_iam_service-with-iam-tags"></a>

## 5. Cấp quyền dựa trên tag

**📘 Theo docs AWS**

Bạn có thể gắn tag vào tài nguyên Amazon VPC hoặc truyền tag trong request. Để kiểm soát quyền truy cập dựa trên tag, bạn cung cấp thông tin tag trong [phần tử condition](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_elements_condition.html) của policy bằng condition key. Để biết thêm thông tin, xem [Grant permission to tag resources during creation](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/supported-iam-actions-tagging.html) trong *Amazon EC2 User Guide*.

Để xem ví dụ về identity-based policy giới hạn quyền truy cập một tài nguyên dựa trên tag của tài nguyên đó, xem [Launch instances into a specific VPC](09-03-02-vpc-policy-examples.md#subnet-ami-example-iam).

---

<a id="security_iam_service-with-iam-roles"></a>

## 6. IAM role

**📘 Theo docs AWS**

Một [IAM role](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_roles.html#id_roles_terms-and-concepts) là một entity trong tài khoản AWS có các quyền cụ thể.

<a id="security_iam_service-with-iam-roles-tempcreds"></a>

### 6.1. Dùng credential tạm thời

Bạn có thể dùng credential tạm thời để đăng nhập bằng federation, assume một IAM role hoặc assume một cross-account role. Bạn lấy security credential tạm thời bằng cách gọi các thao tác AWS STS API như [AssumeRole](https://docs.aws.amazon.com/STS/latest/APIReference/API_AssumeRole.html) hoặc [GetFederationToken](https://docs.aws.amazon.com/STS/latest/APIReference/API_GetFederationToken.html).

Amazon VPC hỗ trợ dùng credential tạm thời.

<a id="security_iam_service-with-iam-roles-service-linked"></a>

### 6.2. Service-linked role

[Service-linked role](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_roles.html#id_roles_terms-and-concepts) cho phép các dịch vụ AWS truy cập tài nguyên trong các dịch vụ khác để hoàn thành một action thay bạn. Service-linked role xuất hiện trong tài khoản IAM của bạn và thuộc sở hữu của dịch vụ. IAM administrator có thể xem nhưng không sửa được quyền của service-linked role.

[Transit gateway](https://docs.aws.amazon.com/vpc/latest/tgw/service-linked-roles.html) hỗ trợ service-linked role.

<a id="security_iam_service-with-iam-roles-service"></a>

### 6.3. Service role

Tính năng này cho phép một dịch vụ assume một [service role](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_roles.html#id_roles_terms-and-concepts) thay bạn. Role này cho phép dịch vụ truy cập tài nguyên trong các dịch vụ khác để hoàn thành một action thay bạn. Service role xuất hiện trong tài khoản IAM của bạn và thuộc sở hữu của tài khoản. Điều này nghĩa là IAM administrator có thể thay đổi quyền của role này. Tuy nhiên, làm vậy có thể khiến chức năng của dịch vụ bị hỏng.

Amazon VPC hỗ trợ service role cho flow log. Khi tạo flow log, bạn phải chọn một role cho phép dịch vụ flow logs truy cập CloudWatch Logs. Để biết thêm thông tin, xem [IAM role for publishing flow logs to CloudWatch Logs](../08%20-%20Monitoring/08-01-06-01-flow-logs-iam-role.md).

# How Amazon EC2 Auto Scaling works with IAM

> Nguồn: **Amazon EC2 Auto Scaling User Guide — How Amazon EC2 Auto Scaling works with IAM**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/control-access-using-iam.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *Identity-based policy*, *resource-based policy*, *principal*, *condition key*, *ACL*, *ABAC*, *service role*, *service-linked role*, *instance profile*, tên action/condition key giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [12-04-00-security-iam.md](12-04-00-security-iam.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Identity-based policy cho Amazon EC2 Auto Scaling](#1-identity-based-policy-cho-amazon-ec2-auto-scaling)
2. [Resource-based policy trong Amazon EC2 Auto Scaling](#2-resource-based-policy-trong-amazon-ec2-auto-scaling)
3. [Policy action cho Amazon EC2 Auto Scaling](#3-policy-action-cho-amazon-ec2-auto-scaling)
4. [Policy resource cho Amazon EC2 Auto Scaling](#4-policy-resource-cho-amazon-ec2-auto-scaling)
5. [Policy condition key cho Amazon EC2 Auto Scaling](#5-policy-condition-key-cho-amazon-ec2-auto-scaling)
6. [ACL trong Amazon EC2 Auto Scaling](#6-acl-trong-amazon-ec2-auto-scaling)
7. [ABAC với Amazon EC2 Auto Scaling](#7-abac-với-amazon-ec2-auto-scaling)
8. [Dùng temporary credential với Amazon EC2 Auto Scaling](#8-dùng-temporary-credential-với-amazon-ec2-auto-scaling)
9. [Service role cho Amazon EC2 Auto Scaling](#9-service-role-cho-amazon-ec2-auto-scaling)
10. [Service-linked role cho Amazon EC2 Auto Scaling](#10-service-linked-role-cho-amazon-ec2-auto-scaling)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Trước khi dùng IAM để quản lý quyền truy cập Amazon EC2 Auto Scaling, hãy tìm hiểu những tính năng IAM nào có thể dùng với Amazon EC2 Auto Scaling.

**Các tính năng IAM bạn có thể dùng với Amazon EC2 Auto Scaling**

| Tính năng IAM | Amazon EC2 Auto Scaling hỗ trợ |
|---|---|
| [Identity-based policies](#1-identity-based-policy-cho-amazon-ec2-auto-scaling) | Có |
| [Resource-based policies](#2-resource-based-policy-trong-amazon-ec2-auto-scaling) | Không |
| [Policy actions](#3-policy-action-cho-amazon-ec2-auto-scaling) | Có |
| [Policy resources](#4-policy-resource-cho-amazon-ec2-auto-scaling) | Có |
| [Policy condition keys (service-specific)](#5-policy-condition-key-cho-amazon-ec2-auto-scaling) | Có |
| [ACLs](#6-acl-trong-amazon-ec2-auto-scaling) | Không |
| [ABAC (tags in policies)](#7-abac-với-amazon-ec2-auto-scaling) | Một phần |
| [Temporary credentials](#8-dùng-temporary-credential-với-amazon-ec2-auto-scaling) | Có |
| [Service roles](#9-service-role-cho-amazon-ec2-auto-scaling) | Có |
| [Service-linked roles](#10-service-linked-role-cho-amazon-ec2-auto-scaling) | Có |

Để có cái nhìn tổng quan về cách Amazon EC2 Auto Scaling và các AWS service khác làm việc với hầu hết tính năng IAM, xem [AWS services that work with IAM](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_aws-services-that-work-with-iam.html) trong *IAM User Guide*.

---

## 1. Identity-based policy cho Amazon EC2 Auto Scaling

**📘 Theo docs AWS**

**Hỗ trợ identity-based policy:** Có

Identity-based policy là các tài liệu permission policy dạng JSON mà bạn có thể attach vào một identity, như IAM user, group user hoặc role. Các policy này kiểm soát user và role có thể thực hiện action nào, trên tài nguyên nào, và trong điều kiện nào. Để học cách tạo identity-based policy, xem [Define custom IAM permissions with customer managed policies](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies_create.html) trong *IAM User Guide*.

Với IAM identity-based policy, bạn có thể chỉ định action và tài nguyên được cho phép hoặc bị từ chối, cũng như điều kiện mà theo đó action được cho phép hoặc bị từ chối. Để tìm hiểu tất cả các phần tử bạn có thể dùng trong một JSON policy, xem [IAM JSON policy elements reference](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_elements.html) trong *IAM User Guide*.

---

## 2. Resource-based policy trong Amazon EC2 Auto Scaling

**📘 Theo docs AWS**

**Hỗ trợ resource-based policy:** Không

Resource-based policy là các tài liệu JSON policy mà bạn attach vào một tài nguyên. Ví dụ về resource-based policy là IAM *role trust policy* và Amazon S3 *bucket policy*. Trong các service hỗ trợ resource-based policy, administrator của service có thể dùng chúng để kiểm soát quyền truy cập một tài nguyên cụ thể. Với tài nguyên mà policy được attach vào, policy định nghĩa một principal được chỉ định có thể thực hiện action nào trên tài nguyên đó và trong điều kiện nào. Bạn phải [chỉ định một principal](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_elements_principal.html) trong resource-based policy. Principal có thể bao gồm account, user, role, federated user hoặc AWS service.

Để cho phép truy cập từ account khác (cross-account), bạn có thể chỉ định cả một account hoặc các IAM entity trong account khác làm principal trong resource-based policy. Để biết thêm, xem [Cross account resource access in IAM](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies-cross-account-resource-access.html) trong *IAM User Guide*.

---

## 3. Policy action cho Amazon EC2 Auto Scaling

**📘 Theo docs AWS**

**Hỗ trợ policy action:** Có

Administrator có thể dùng AWS JSON policy để chỉ định ai có quyền truy cập vào cái gì. Tức là **principal** nào có thể thực hiện **action** trên **resource** nào, và trong **condition** nào.

Phần tử `Action` của một JSON policy mô tả các action bạn có thể dùng để cho phép hoặc từ chối truy cập trong policy. Đưa action vào policy để cấp quyền thực hiện thao tác tương ứng.

Để xem danh sách action của Amazon EC2 Auto Scaling, xem [Actions defined by Amazon EC2 Auto Scaling](https://docs.aws.amazon.com/service-authorization/latest/reference/list_amazonec2autoscaling.html#amazonec2autoscaling-actions-as-permissions) trong *Service Authorization Reference*.

Policy action trong Amazon EC2 Auto Scaling dùng prefix sau trước action:

```
autoscaling
```

Để chỉ định nhiều action trong một statement, phân tách chúng bằng dấu phẩy.

```
"Action": [
  "autoscaling:action1",
  "autoscaling:action2"
]
```

Bạn có thể chỉ định nhiều action bằng wildcard (`*`). Ví dụ, để chỉ định mọi action bắt đầu bằng từ `Describe`, đưa vào action sau:

```
"Action": "autoscaling:Describe*"
```

---

## 4. Policy resource cho Amazon EC2 Auto Scaling

**📘 Theo docs AWS**

**Hỗ trợ policy resource:** Có

Administrator có thể dùng AWS JSON policy để chỉ định ai có quyền truy cập vào cái gì. Tức là **principal** nào có thể thực hiện **action** trên **resource** nào, và trong **condition** nào.

Phần tử JSON policy `Resource` chỉ định object hoặc các object mà action áp dụng lên. Theo best practice, hãy chỉ định tài nguyên bằng [Amazon Resource Name (ARN)](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference-arns.html) của nó. Với các action không hỗ trợ resource-level permission, dùng wildcard (`*`) để chỉ rằng statement áp dụng cho mọi tài nguyên.

```
"Resource": "*"
```

Bạn có thể dùng ARN để xác định các Auto Scaling group và launch configuration mà IAM policy áp dụng lên.

Một Auto Scaling group có ARN như sau.

```json
"Resource": "arn:aws:autoscaling:region:account-id:autoScalingGroup:uuid:autoScalingGroupName/asg-name"
```

Một launch configuration có ARN như sau.

```json
"Resource": "arn:aws:autoscaling:region:account-id:launchConfiguration:uuid:launchConfigurationName/lc-name"
```

Để chỉ định một Auto Scaling group với action `CreateAutoScalingGroup`, bạn phải thay UUID bằng wildcard (`*`) như ví dụ sau.

```json
"Resource": "arn:aws:autoscaling:region:account-id:autoScalingGroup:*:autoScalingGroupName/asg-name"
```

Để chỉ định một launch configuration với action `CreateLaunchConfiguration`, bạn phải thay UUID bằng wildcard (`*`) như ví dụ sau.

```json
"Resource": "arn:aws:autoscaling:region:account-id:launchConfiguration:*:launchConfigurationName/lc-name"
```

Để biết thêm về các loại tài nguyên của Amazon EC2 Auto Scaling và ARN của chúng, xem [Resources defined by Amazon EC2 Auto Scaling](https://docs.aws.amazon.com/service-authorization/latest/reference/list_amazonec2autoscaling.html#amazonec2autoscaling-resources-for-iam-policies) trong *Service Authorization Reference*. Để biết bạn có thể chỉ định ARN của từng tài nguyên với những action nào, xem [Actions defined by Amazon EC2 Auto Scaling](https://docs.aws.amazon.com/service-authorization/latest/reference/list_amazonec2autoscaling.html#amazonec2autoscaling-actions-as-permissions).

> **Note**
> Để xem ví dụ IAM policy dùng ARN để kiểm soát quyền truy cập Auto Scaling group, xem [Control which Auto Scaling groups can be deleted](12-04-05-security_iam_id-based-policy-examples.md#3-kiểm-soát-auto-scaling-group-nào-được-xóa).

Không phải mọi action của Amazon EC2 Auto Scaling đều hỗ trợ resource-level permission. Với các action không hỗ trợ resource-level permission, bạn phải dùng wildcard (`*`) làm resource.

Các action sau của Amazon EC2 Auto Scaling không hỗ trợ resource-level permission.

- `DescribeAccountLimits`
- `DescribeAdjustmentTypes`
- `DescribeAutoScalingGroups`
- `DescribeAutoScalingInstances`
- `DescribeAutoScalingNotificationTypes`
- `DescribeInstanceRefreshes`
- `DescribeLaunchConfigurations`
- `DescribeLifecycleHooks`
- `DescribeLifecycleHookTypes`
- `DescribeLoadBalancers`
- `DescribeLoadBalancerTargetGroups`
- `DescribeMetricCollectionTypes`
- `DescribeNotificationConfigurations`
- `DescribePolicies`
- `DescribeScalingActivities`
- `DescribeScalingProcessTypes`
- `DescribeScheduledActions`
- `DescribeTags`
- `DescribeTerminationPolicyTypes`
- `DescribeWarmPool`

**💡 Giải thích thêm**

Cấu trúc ARN của Auto Scaling group:

```
arn:aws:autoscaling:<region>:<account-id>:autoScalingGroup:<uuid>:autoScalingGroupName/<asg-name>
```

- Khi **tạo mới** (`CreateAutoScalingGroup`, `CreateLaunchConfiguration`) thì UUID chưa tồn tại → thay bằng `*`.
- Toàn bộ action `Describe*` liệt kê ở trên không hỗ trợ resource-level permission → `Resource` phải là `"*"`.

---

## 5. Policy condition key cho Amazon EC2 Auto Scaling

**📘 Theo docs AWS**

**Hỗ trợ condition key riêng của service:** Có

Administrator có thể dùng AWS JSON policy để chỉ định ai có quyền truy cập vào cái gì. Tức là **principal** nào có thể thực hiện **action** trên **resource** nào, và trong **condition** nào.

Phần tử `Condition` chỉ định khi nào statement được thực thi dựa trên các tiêu chí đã định nghĩa. Bạn có thể tạo các biểu thức điều kiện dùng [condition operator](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_elements_condition_operators.html), như bằng hoặc nhỏ hơn, để khớp điều kiện trong policy với giá trị trong request. Để xem tất cả các AWS global condition key, xem [AWS global condition context keys](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_condition-keys.html) trong *IAM User Guide*.

Amazon EC2 Auto Scaling hỗ trợ các condition key sau, có thể dùng để kiểm soát quyền truy cập các action được hỗ trợ và bắt buộc cấu hình của Auto Scaling group:

- `autoscaling:InstanceTypes`
- `autoscaling:LaunchConfigurationName`
- `autoscaling:LaunchTemplateVersionSpecified`
- `autoscaling:LoadBalancerNames`
- `autoscaling:MaxSize`
- `autoscaling:MinSize`
- `autoscaling:ResourceTag/key-name: tag-value`
- `autoscaling:TargetGroupARNs`
- `autoscaling:VPCZoneIdentifiers`
- `autoscaling:ForceDelete`

Các condition key sau dành riêng cho request tạo launch configuration:

- `autoscaling:ImageId`
- `autoscaling:InstanceType`
- `autoscaling:MetadataHttpEndpoint`
- `autoscaling:MetadataHttpPutResponseHopLimit`
- `autoscaling:MetadataHttpTokens`
- `autoscaling:SpotPrice`

Amazon EC2 Auto Scaling cũng hỗ trợ các global condition key sau, mà bạn có thể dùng để định nghĩa quyền dựa trên tag trong request hoặc tag có trên Auto Scaling group. Để biết thêm, xem [Tag Auto Scaling groups and instances](../07%20-%20Auto%20Scaling%20groups/07-05-00-ec2-auto-scaling-tagging.md).

- `aws:RequestTag/key-name: tag-value`
- `aws:ResourceTag/key-name: tag-value`
- `aws:TagKeys: [tag-key, ...]`

Để biết bạn có thể dùng condition key với những Amazon EC2 Auto Scaling API action nào, xem [Actions defined by Amazon EC2 Auto Scaling](https://docs.aws.amazon.com/service-authorization/latest/reference/list_amazonec2autoscaling.html#amazonec2autoscaling-actions-as-permissions) trong *Service Authorization Reference*. Để biết thêm về condition key của Amazon EC2 Auto Scaling, xem [Condition keys for Amazon EC2 Auto Scaling](https://docs.aws.amazon.com/service-authorization/latest/reference/list_amazonec2autoscaling.html#amazonec2autoscaling-policy-keys).

> **Note**
> Để xem ví dụ IAM policy dùng condition key để kiểm soát quyền truy cập các action được hỗ trợ và bắt buộc cấu hình Auto Scaling group, xem các tài nguyên sau:
>
> - [Require a launch template and a version number](12-04-07-ec2-auto-scaling-launch-template-permissions.md#2-bắt-buộc-chỉ-định-launch-template-và-số-version) – Ví dụ này bắt buộc phải chỉ định launch template và số version của launch template khi tạo hoặc cập nhật Auto Scaling group.
> - [Control the size of the Auto Scaling groups that can be created](12-04-05-security_iam_id-based-policy-examples.md#1-kiểm-soát-kích-thước-auto-scaling-group-có-thể-tạo) – Ví dụ này áp đặt ràng buộc lên các giá trị có thể có của thuộc tính `MinSize` và `MaxSize` khi tạo hoặc cập nhật Auto Scaling group có một tag cụ thể.
> - [Control which scaling policies can be deleted](12-04-05-security_iam_id-based-policy-examples.md#4-kiểm-soát-scaling-policy-nào-được-xóa) – Ví dụ này bắt buộc chỉ cho phép xóa scaling policy với các Auto Scaling group không có một tag cụ thể.

**💡 Giải thích thêm**

| Nhóm condition key | Ví dụ | Dùng để |
|---|---|---|
| Riêng Auto Scaling (chung) | `autoscaling:MinSize`, `autoscaling:MaxSize`, `autoscaling:InstanceTypes`, `autoscaling:LaunchTemplateVersionSpecified` | Bắt buộc cấu hình của Auto Scaling group |
| Riêng cho tạo launch configuration | `autoscaling:ImageId`, `autoscaling:MetadataHttpTokens`, `autoscaling:SpotPrice` | Ràng buộc nội dung launch configuration |
| Global (theo tag) | `aws:RequestTag/…`, `aws:ResourceTag/…`, `aws:TagKeys` | Phân quyền dựa trên tag |

---

## 6. ACL trong Amazon EC2 Auto Scaling

**📘 Theo docs AWS**

**Hỗ trợ ACL:** Không

Access control list (ACL) kiểm soát những principal nào (thành viên account, user hoặc role) có quyền truy cập một tài nguyên. ACL tương tự resource-based policy, dù chúng không dùng định dạng tài liệu JSON policy.

---

## 7. ABAC với Amazon EC2 Auto Scaling

**📘 Theo docs AWS**

**Hỗ trợ ABAC (tag trong policy):** Một phần

Attribute-based access control (ABAC) là một chiến lược phân quyền định nghĩa quyền dựa trên các thuộc tính gọi là tag. Bạn có thể gắn tag cho IAM entity và tài nguyên AWS, rồi thiết kế ABAC policy cho phép thao tác khi tag của principal khớp với tag trên tài nguyên.

Để kiểm soát truy cập dựa trên tag, bạn cung cấp thông tin tag trong [condition element](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_elements_condition.html) của policy bằng các condition key `aws:ResourceTag/key-name`, `aws:RequestTag/key-name` hoặc `aws:TagKeys`.

Nếu một service hỗ trợ cả ba condition key cho mọi loại tài nguyên, giá trị là **Có** cho service đó. Nếu một service hỗ trợ cả ba condition key chỉ cho một số loại tài nguyên, giá trị là **Một phần**.

Để biết thêm về ABAC, xem [Define permissions with ABAC authorization](https://docs.aws.amazon.com/IAM/latest/UserGuide/introduction_attribute-based-access-control.html) trong *IAM User Guide*. Để xem tutorial với các bước thiết lập ABAC, xem [Use attribute-based access control (ABAC)](https://docs.aws.amazon.com/IAM/latest/UserGuide/tutorial_attribute-based-access-control.html) trong *IAM User Guide*.

ABAC khả thi với các tài nguyên hỗ trợ tag, nhưng không phải thứ gì cũng hỗ trợ tag. Launch configuration và scaling policy không hỗ trợ tag, nhưng Auto Scaling group thì có.

Để biết thêm, xem [Tag Auto Scaling groups and instances](../07%20-%20Auto%20Scaling%20groups/07-05-00-ec2-auto-scaling-tagging.md).

**💡 Giải thích thêm**

"Một phần" vì chỉ **Auto Scaling group** có tag; **launch configuration** và **scaling policy** không có tag nên không phân quyền theo tag trực tiếp được.

---

## 8. Dùng temporary credential với Amazon EC2 Auto Scaling

**📘 Theo docs AWS**

**Hỗ trợ temporary credential:** Có

Temporary credential cung cấp quyền truy cập ngắn hạn vào tài nguyên AWS và được tự động tạo khi bạn dùng federation hoặc chuyển role. AWS khuyến nghị bạn tạo temporary credential động thay vì dùng access key dài hạn. Để biết thêm, xem [Temporary security credentials in IAM](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_credentials_temp.html) và [AWS services that work with IAM](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_aws-services-that-work-with-iam.html) trong *IAM User Guide*.

---

## 9. Service role cho Amazon EC2 Auto Scaling

**📘 Theo docs AWS**

**Hỗ trợ service role:** Có

Service role là một [IAM role](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_roles.html) mà một service assume để thực hiện action thay mặt bạn. Một IAM administrator có thể tạo, sửa và xóa service role từ bên trong IAM. Để biết thêm, xem [Create a role to delegate permissions to an AWS service](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_roles_create_for-service.html) trong *IAM User Guide*.

Khi bạn tạo một lifecycle hook thông báo tới Amazon SNS topic hoặc Amazon SQS queue, bạn phải chỉ định một role để cho phép Amazon EC2 Auto Scaling truy cập Amazon SNS hoặc Amazon SQS thay mặt bạn. Dùng IAM console để thiết lập service role cho lifecycle hook. Console giúp bạn tạo role với một bộ quyền đủ dùng bằng một managed policy. Để biết thêm, xem [Receive notifications using Amazon SNS](../07%20-%20Auto%20Scaling%20groups/07-07-02-prepare-for-lifecycle-notifications.md#3-nhận-thông-báo-bằng-amazon-sns) và [Receive notifications using Amazon SQS](../07%20-%20Auto%20Scaling%20groups/07-07-02-prepare-for-lifecycle-notifications.md#4-nhận-thông-báo-bằng-amazon-sqs).

Khi tạo Auto Scaling group, bạn có thể tùy chọn truyền vào một service role để cho phép Amazon EC2 instance truy cập các AWS service khác thay mặt bạn. Service role cho Amazon EC2 instance (còn gọi là Amazon EC2 instance profile cho launch template hoặc launch configuration) là một loại service role đặc biệt được gán cho mọi EC2 instance trong Auto Scaling group khi instance launch. Bạn có thể dùng IAM console và AWS CLI để tạo hoặc sửa service role này. Để biết thêm, xem [IAM role for applications that run on Amazon EC2 instances](12-04-08-us-iam-role.md).

> **Warning**
> Thay đổi quyền của một service role có thể làm hỏng chức năng của Amazon EC2 Auto Scaling. Chỉ sửa service role khi Amazon EC2 Auto Scaling có hướng dẫn làm vậy.

---

## 10. Service-linked role cho Amazon EC2 Auto Scaling

**📘 Theo docs AWS**

**Hỗ trợ service-linked role:** Có

Service-linked role là một loại service role được liên kết với một AWS service. Service có thể assume role để thực hiện action thay mặt bạn. Service-linked role xuất hiện trong AWS account của bạn và thuộc sở hữu của service. Một IAM administrator có thể xem, nhưng không thể sửa quyền của service-linked role.

Để biết chi tiết về việc tạo hoặc quản lý service-linked role của Amazon EC2 Auto Scaling, xem [Service-linked roles for Amazon EC2 Auto Scaling](12-04-04-autoscaling-service-linked-role.md).

**💡 Giải thích thêm (cho mục 9–10)**

| Loại role | Ai assume | Ví dụ trên trang | Sửa quyền được không |
|---|---|---|---|
| Service role cho lifecycle hook | Auto Scaling | Gửi tới SNS topic / SQS queue | Được, nhưng chỉ sửa khi có hướng dẫn |
| Service role cho EC2 instance (instance profile) | EC2 instance trong group | Ứng dụng trên instance gọi AWS service khác | Được, nhưng chỉ sửa khi có hướng dẫn |
| Service-linked role | Auto Scaling | Role do service sở hữu | **Không** — chỉ xem được |

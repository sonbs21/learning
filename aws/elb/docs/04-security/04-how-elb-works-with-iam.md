# Elastic Load Balancing hoạt động với IAM như thế nào

> Nguồn: [How Elastic Load Balancing works with IAM](https://docs.aws.amazon.com/elasticloadbalancing/latest/userguide/security_iam_service-with-iam.html)

Trước khi dùng IAM để quản lý truy cập ELB, hãy tìm hiểu các tính năng IAM mà ELB hỗ trợ.

| Tính năng IAM | ELB hỗ trợ |
|---|---|
| [Identity-based policy](#identity-based-policy) | Có |
| [Resource-based policy](#resource-based-policy) | Không |
| [Policy action](#policy-action) | Có |
| [Policy resource](#policy-resource) | Có |
| [Policy condition key (riêng của dịch vụ)](#policy-condition-key) | Có |
| [ACL](#acl) | Không |
| [ABAC (tag trong policy)](#abac) | Có |
| [Thông tin đăng nhập tạm thời](#thông-tin-đăng-nhập-tạm-thời) | Có |
| [Quyền của principal (FAS)](#quyền-principal-cross-service) | Có |
| [Service role](#service-role) | Không |
| [Service-linked role](#service-linked-role) | Có |

## Identity-based policy

**Hỗ trợ: Có**

- Là tài liệu JSON gắn vào danh tính (IAM user, group, role), quy định user/role được làm **hành động gì**, trên **tài nguyên nào**, với **điều kiện gì**. Xem [Define custom IAM permissions with customer managed policies](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies_create.html).
- Bạn có thể chỉ định action và resource được cho phép hoặc bị từ chối, cùng điều kiện. Xem [IAM JSON policy elements reference](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_elements.html).

## Resource-based policy

**Hỗ trợ: Không**

- Resource-based policy gắn vào tài nguyên (ví dụ trust policy của IAM role, S3 bucket policy), quy định principal nào được làm gì trên tài nguyên đó.
- Bắt buộc [chỉ định principal](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_elements_principal.html): có thể là account, user, role, federated user hoặc dịch vụ AWS.
- Để truy cập cross-account, có thể chỉ định cả một account hoặc IAM entity trong account khác làm principal. Xem [Cross account resource access in IAM](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies-cross-account-resource-access.html).

## Policy action

**Hỗ trợ: Có**

- Phần tử `Action` liệt kê các thao tác mà policy cho phép hoặc từ chối.
- **Prefix action của ELB:** `elasticloadbalancing`
- Nhiều action trong một statement, phân tách bằng dấu phẩy:

```json
"Action": [
    "elasticloadbalancing:action1",
    "elasticloadbalancing:action2"
]
```

- Có thể dùng **wildcard**, ví dụ mọi action bắt đầu bằng `Describe`:

```json
"Action": "elasticloadbalancing:Describe*"
```

- Danh sách action: [Actions defined by Elastic Load Balancing V2](https://docs.aws.amazon.com/service-authorization/latest/reference/list_awselasticloadbalancingv2.html#awselasticloadbalancingv2-actions-as-permissions) và [Actions defined by Elastic Load Balancing V1](https://docs.aws.amazon.com/service-authorization/latest/reference/list_awselasticloadbalancing.html#awselasticloadbalancing-actions-as-permissions).
- API reference đầy đủ:
  - ALB, NLB, GWLB: [API version 2015-12-01](https://docs.aws.amazon.com/elasticloadbalancing/latest/APIReference/)
  - Classic Load Balancer: [API version 2012-06-01](https://docs.aws.amazon.com/elasticloadbalancing/2012-06-01/APIReference/)

## Policy resource

**Hỗ trợ: Có**

- Phần tử `Resource` chỉ định đối tượng mà action áp dụng. Best practice: chỉ định bằng [ARN](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference-arns.html). Với action không hỗ trợ quyền cấp tài nguyên, dùng wildcard:

```json
"Resource": "*"
```

- Nhiều tài nguyên trong một statement:

```json
"Resource": [
    "resource1",
    "resource2"
]
```

- Danh sách loại tài nguyên và ARN: [Resources defined by ELB V2](https://docs.aws.amazon.com/service-authorization/latest/reference/list_awselasticloadbalancingv2.html#awselasticloadbalancingv2-resources-for-iam-policies) và [Resources defined by ELB V1](https://docs.aws.amazon.com/service-authorization/latest/reference/list_awselasticloadbalancing.html#awselasticloadbalancing-resources-for-iam-policies). Để biết action nào dùng ARN nào, xem danh sách action ở trên.

## Policy condition key

**Hỗ trợ condition key riêng của dịch vụ: Có**

- Phần tử `Condition` quy định khi nào statement được áp dụng. Dùng [condition operator](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_elements_condition_operators.html) (equals, less than…) để so khớp giá trị trong policy với giá trị trong request. Xem thêm [AWS global condition context keys](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_condition-keys.html).
- Danh sách condition key: [ELB V2](https://docs.aws.amazon.com/service-authorization/latest/reference/list_awselasticloadbalancingv2.html#awselasticloadbalancingv2-policy-keys) và [ELB V1](https://docs.aws.amazon.com/service-authorization/latest/reference/list_awselasticloadbalancing.html#awselasticloadbalancing-policy-keys).

Các condition key: `ListenerProtocol`, `SecurityPolicy`, `Scheme`, `SecurityGroup`, `Subnet`, `ResourceTag`.

### Condition key `elasticloadbalancing:ListenerProtocol`

Giới hạn **loại listener** được tạo/dùng. Áp dụng cho ALB, NLB, CLB.

| API | Action |
|---|---|
| 2015-12-01 | `CreateListener`, `ModifyListener` |
| 2012-06-01 | `CreateLoadBalancer`, `CreateLoadBalancerListeners` |

Ví dụ — bắt buộc listener ALB dùng **HTTPS** và listener NLB dùng **TLS**:

```json
{
    "Version": "2012-10-17",
    "Statement": {
        "Effect": "Allow",
        "Action": [
            "elasticloadbalancing:CreateListener",
            "elasticloadbalancing:ModifyListener"
        ],
        "Resource": "*",
        "Condition": {
            "ForAnyValue:StringEquals": {
                "elasticloadbalancing:ListenerProtocol": [
                    "HTTPS",
                    "TLS"
                ]
            }
        }
    }
}
```

> **Lưu ý:** Classic Load Balancer có thể nhận **nhiều listener trong một lời gọi**, nên policy phải dùng [multi-value context key](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_condition_examples-multi-valued-context-keys.html).

Ví dụ cho Classic Load Balancer:

```json
{
    "Version": "2012-10-17",
    "Statement": [
        {
            "Effect": "Allow",
            "Action": [
                "elasticloadbalancing:CreateLoadBalancer",
                "elasticloadbalancing:CreateLoadBalancerListeners"
            ],
            "Resource": "*",
            "Condition": {
                "ForAnyValue:StringEquals": {
                    "elasticloadbalancing:ListenerProtocol": [
                        "TCP",
                        "HTTP",
                        "HTTPS"
                    ]
                }
            }
        }
    ]
}
```

### Condition key `elasticloadbalancing:SecurityPolicy`

Bắt buộc dùng **security policy** cụ thể cho load balancer. Áp dụng cho ALB, NLB, CLB.

| API | Action |
|---|---|
| 2015-12-01 | `CreateListener`, `ModifyListener` |
| 2012-06-01 | `CreateLoadBalancerPolicy`, `SetLoadBalancerPoliciesOfListener` |

Ví dụ — bắt buộc ALB và NLB dùng một trong các security policy sau:

```json
{
    "Version": "2012-10-17",
    "Statement": {
        "Effect": "Allow",
        "Action": [
            "elasticloadbalancing:CreateListener",
            "elasticloadbalancing:ModifyListener"
        ],
        "Resource": "*",
        "Condition": {
            "ForAnyValue:StringEquals": {
                "elasticloadbalancing:SecurityPolicy": [
                    "ELBSecurityPolicy-TLS13-1-2-2021-06",
                    "ELBSecurityPolicy-TLS13-1-2-Res-2021-06",
                    "ELBSecurityPolicy-TLS13-1-1-2021-06"
                ]
            }
        }
    }
}
```

> Ghi chú người dịch: trang gốc viết tên thứ ba là `ELBSEcurityPolicy-...` (có vẻ lỗi chính tả); ở đây đã sửa thành `ELBSecurityPolicy-...`.

### Condition key `elasticloadbalancing:Scheme`

Kiểm soát **scheme** được chọn khi tạo load balancer. Áp dụng cho ALB, NLB, CLB.

| API | Action |
|---|---|
| 2015-12-01 | `CreateLoadBalancer` |
| 2012-06-01 | `CreateLoadBalancer` |

Ví dụ — bắt buộc load balancer phải là **internal**:

```json
{
    "Version": "2012-10-17",
    "Statement": {
        "Effect": "Allow",
        "Action": "elasticloadbalancing:CreateLoadBalancer",
        "Resource": "*",
        "Condition": {
            "StringEquals": {
                "elasticloadbalancing:Scheme": "internal"
            }
        }
    }
}
```

### Condition key `elasticloadbalancing:SecurityGroup`

> **Quan trọng:** ELB chấp nhận **mọi cách viết hoa/thường** của security group ID. Hãy dùng condition operator **không phân biệt hoa thường**, ví dụ `StringEqualsIgnoreCase`.

Kiểm soát **security group** được gắn vào load balancer. Áp dụng cho ALB, NLB, CLB.

| API | Action |
|---|---|
| 2015-12-01 | `CreateLoadBalancer`, `SetSecurityGroups` |
| 2012-06-01 | `CreateLoadBalancer`, `ApplySecurityGroupsToLoadBalancer` |

Ví dụ:

```json
{
    "Version": "2012-10-17",
    "Statement": {
        "Effect": "Allow",
        "Action": [
            "elasticloadbalancing:CreateLoadBalancer",
            "elasticloadbalancing:SetSecurityGroups"
        ],
        "Resource": "*",
        "Condition": {
            "ForAnyValue:StringEqualsIgnoreCase": {
                "elasticloadbalancing:SecurityGroup": [
                    "sg-51530134",
                    "sg-51530144",
                    "sg-51530139"
                ]
            }
        }
    }
}
```

> Ghi chú người dịch: ví dụ trên trang gốc thiếu dấu `{` mở đầu, thừa dấu phẩy và viết `SetSecurityGroup` (thiếu "s"); ở đây đã sửa thành JSON hợp lệ.

### Condition key `elasticloadbalancing:Subnet`

> **Quan trọng:** ELB chấp nhận mọi cách viết hoa/thường của subnet ID. Hãy dùng operator không phân biệt hoa thường, ví dụ `StringEqualsIgnoreCase`.

Kiểm soát **subnet** được tạo và gắn vào load balancer. Áp dụng cho ALB, NLB, **GWLB**, CLB.

| API | Action |
|---|---|
| 2015-12-01 | `CreateLoadBalancer`, `SetSubnets` |
| 2012-06-01 | `CreateLoadBalancer`, `AttachLoadBalancerToSubnets` |

Ví dụ:

```json
{
    "Version": "2012-10-17",
    "Statement": {
        "Effect": "Allow",
        "Action": [
            "elasticloadbalancing:CreateLoadBalancer",
            "elasticloadbalancing:SetSubnets"
        ],
        "Resource": "*",
        "Condition": {
            "ForAnyValue:StringEqualsIgnoreCase": {
                "elasticloadbalancing:Subnet": [
                    "subnet-01234567890abcdef",
                    "subnet-01234567890abcdeg"
                ]
            }
        }
    }
}
```

### Condition key `elasticloadbalancing:ResourceTag`

Condition key `elasticloadbalancing:ResourceTag/key` là riêng của ELB. **Mọi action thay đổi dữ liệu (mutating)** đều hỗ trợ condition key này.

## ACL

**Hỗ trợ: Không**

ACL (Access Control List) kiểm soát principal nào (thành viên account, user, role) được truy cập tài nguyên. Giống resource-based policy nhưng **không dùng định dạng JSON policy**.

## ABAC

**Hỗ trợ ABAC (tag trong policy): Có**

- **ABAC (Attribute-Based Access Control)** định nghĩa quyền dựa trên thuộc tính gọi là **tag**. Gắn tag cho IAM entity và tài nguyên AWS, rồi viết policy cho phép thao tác khi **tag của principal khớp với tag của tài nguyên**.
- Dùng các condition key: `aws:ResourceTag/key-name`, `aws:RequestTag/key-name`, `aws:TagKeys`.
- Dịch vụ được đánh "Có" nếu hỗ trợ đủ cả ba key cho mọi loại tài nguyên; "Một phần" nếu chỉ hỗ trợ cho một số loại.
- Xem [Define permissions with ABAC authorization](https://docs.aws.amazon.com/IAM/latest/UserGuide/introduction_attribute-based-access-control.html) và tutorial [Use attribute-based access control (ABAC)](https://docs.aws.amazon.com/IAM/latest/UserGuide/tutorial_attribute-based-access-control.html).

## Thông tin đăng nhập tạm thời

**Hỗ trợ: Có**

- Thông tin đăng nhập tạm thời cấp quyền truy cập ngắn hạn, được tạo tự động khi dùng federation hoặc switch role.
- AWS khuyến nghị **tạo động thông tin đăng nhập tạm thời** thay vì dùng access key dài hạn. Xem [Temporary security credentials in IAM](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_credentials_temp.html) và [AWS services that work with IAM](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_aws-services-that-work-with-iam.html).

## Quyền principal cross-service

**Hỗ trợ Forward Access Sessions (FAS): Có**

FAS dùng quyền của principal gọi dịch vụ, kết hợp với dịch vụ AWS đang được gọi, để gửi request tới **các dịch vụ hạ nguồn (downstream)**. Xem [Forward access sessions](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_forward_access_sessions.html).

## Service role

**Hỗ trợ: Không**

Service role là IAM role mà một dịch vụ assume để thay bạn thực hiện hành động. IAM administrator có thể tạo, sửa, xóa service role trong IAM. Xem [IAM role](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_roles.html) và [Create a role to delegate permissions to an AWS service](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_roles_create_for-service.html).

## Service-linked role

**Hỗ trợ: Có**

Service-linked role là một loại service role **gắn với một dịch vụ AWS**. Nó xuất hiện trong account của bạn và **do dịch vụ sở hữu**; IAM administrator có thể xem nhưng **không sửa được quyền**. Xem [Service-linked role của ELB](06-service-linked-role.md).

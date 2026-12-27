# Amazon VPC policy examples

> Nguồn: **Amazon VPC User Guide — Amazon VPC policy examples**
> <https://docs.aws.amazon.com/vpc/latest/userguide/vpc-policy-examples.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Best practice cho policy](#1-best-practice-cho-policy)
2. [Dùng Amazon VPC console](#2-dùng-amazon-vpc-console)
3. [Tạo VPC có public subnet](#3-tạo-vpc-có-public-subnet)
4. [Sửa và xóa tài nguyên VPC](#4-sửa-và-xóa-tài-nguyên-vpc)
5. [Quản lý security group](#5-quản-lý-security-group)
6. [Quản lý quy tắc security group](#6-quản-lý-quy-tắc-security-group)
7. [Khởi chạy instance vào một subnet cụ thể](#7-khởi-chạy-instance-vào-một-subnet-cụ-thể)
8. [Khởi chạy instance vào một VPC cụ thể](#8-khởi-chạy-instance-vào-một-vpc-cụ-thể)
9. [Chặn truy cập public tới VPC và subnet](#9-chặn-truy-cập-public-tới-vpc-và-subnet)
10. [Các ví dụ policy Amazon VPC khác](#10-các-ví-dụ-policy-amazon-vpc-khác)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Mặc định, IAM role không có quyền tạo hoặc sửa tài nguyên VPC. Chúng cũng không thể thực hiện tác vụ bằng AWS Management Console, AWS CLI hoặc AWS API. IAM administrator phải tạo các IAM policy cấp cho role quyền thực hiện các thao tác API cụ thể trên các tài nguyên cần thiết. Sau đó administrator phải gắn các policy đó vào những IAM role cần các quyền này.

Để biết cách tạo IAM identity-based policy từ các JSON policy document ví dụ này, xem [Creating IAM policies](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies_create.html#access_policies_create-json-editor) trong *IAM User Guide*.

---

<a id="security_iam_service-with-iam-policy-best-practices"></a>

## 1. Best practice cho policy

**📘 Theo docs AWS**

Identity-based policy quyết định ai đó có thể tạo, truy cập hoặc xóa tài nguyên Amazon VPC trong tài khoản của bạn hay không. Các action này có thể làm phát sinh chi phí cho tài khoản AWS. Khi tạo hoặc sửa identity-based policy, làm theo các hướng dẫn và khuyến nghị sau:

- **Bắt đầu với AWS managed policy và tiến tới quyền least-privilege** – Để bắt đầu cấp quyền cho user và workload, dùng các *AWS managed policy* cấp quyền cho nhiều use case phổ biến. Chúng có sẵn trong tài khoản AWS. AWS khuyến nghị bạn giảm quyền hơn nữa bằng cách định nghĩa các AWS customer managed policy riêng cho use case của mình. Để biết thêm thông tin, xem [AWS managed policies](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies_managed-vs-inline.html#aws-managed-policies) hoặc [AWS managed policies for job functions](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies_job-functions.html) trong *IAM User Guide*.
- **Áp dụng quyền least-privilege** – Khi đặt quyền bằng IAM policy, chỉ cấp các quyền cần để thực hiện tác vụ. Bạn làm điều này bằng cách định nghĩa các action được thực hiện trên những tài nguyên cụ thể trong những điều kiện cụ thể, còn gọi là *quyền least-privilege*. Để biết thêm về dùng IAM để áp dụng quyền, xem [Policies and permissions in IAM](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies.html) trong *IAM User Guide*.
- **Dùng condition trong IAM policy để giới hạn truy cập hơn nữa** – Bạn có thể thêm condition vào policy để giới hạn quyền với action và tài nguyên. Ví dụ, bạn có thể viết một policy condition quy định mọi request phải được gửi bằng SSL. Bạn cũng có thể dùng condition để cấp quyền với các service action nếu chúng được dùng qua một dịch vụ AWS cụ thể, chẳng hạn CloudFormation. Để biết thêm thông tin, xem [IAM JSON policy elements: Condition](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_elements_condition.html) trong *IAM User Guide*.
- **Dùng IAM Access Analyzer để xác thực IAM policy, đảm bảo quyền an toàn và hoạt động đúng** – IAM Access Analyzer xác thực các policy mới và đang có để chúng tuân theo ngôn ngữ IAM policy (JSON) và best practice của IAM. IAM Access Analyzer cung cấp hơn 100 phép kiểm tra policy và khuyến nghị có thể hành động, giúp bạn viết các policy an toàn và hoạt động đúng. Để biết thêm thông tin, xem [Validate policies with IAM Access Analyzer](https://docs.aws.amazon.com/IAM/latest/UserGuide/access-analyzer-policy-validation.html) trong *IAM User Guide*.
- **Yêu cầu multi-factor authentication (MFA)** – Nếu có tình huống cần IAM user hoặc root user trong tài khoản AWS, bật MFA để tăng bảo mật. Để yêu cầu MFA khi các thao tác API được gọi, thêm các điều kiện MFA vào policy. Để biết thêm thông tin, xem [Secure API access with MFA](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_credentials_mfa_configure-api-require.html) trong *IAM User Guide*.

Để biết thêm về best practice trong IAM, xem [Security best practices in IAM](https://docs.aws.amazon.com/IAM/latest/UserGuide/best-practices.html) trong *IAM User Guide*.

---

<a id="security_iam_id-based-policy-examples-console"></a>

## 2. Dùng Amazon VPC console

**📘 Theo docs AWS**

Để truy cập Amazon VPC console, bạn phải có một tập quyền tối thiểu. Các quyền này phải cho phép bạn liệt kê và xem chi tiết về tài nguyên Amazon VPC trong tài khoản AWS. Nếu bạn tạo một identity-based policy chặt hơn mức quyền tối thiểu cần thiết, console sẽ không hoạt động như mong đợi với các entity (IAM role) có policy đó.

Policy sau cấp cho role quyền liệt kê tài nguyên trong VPC console, nhưng không có quyền tạo, cập nhật hoặc xóa chúng.

```json
{
    "Version":"2012-10-17",
    "Statement": [
        {
            "Effect": "Allow",
            "Action": [
                "ec2:DescribeAccountAttributes",
                "ec2:DescribeAddresses",
                "ec2:DescribeAvailabilityZones",
                "ec2:DescribeClassicLinkInstances",
                "ec2:DescribeClientVpnEndpoints",
                "ec2:DescribeCustomerGateways",
                "ec2:DescribeDhcpOptions",
                "ec2:DescribeEgressOnlyInternetGateways",
                "ec2:DescribeFlowLogs",
                "ec2:DescribeInternetGateways",
                "ec2:DescribeManagedPrefixLists",
                "ec2:DescribeMovingAddresses",
                "ec2:DescribeNatGateways",
                "ec2:DescribeNetworkAcls",
                "ec2:DescribeNetworkInterfaceAttribute",
                "ec2:DescribeNetworkInterfacePermissions",
                "ec2:DescribeNetworkInterfaces",
                "ec2:DescribePrefixLists",
                "ec2:DescribeRouteTables",
                "ec2:DescribeSecurityGroupReferences",
                "ec2:DescribeSecurityGroups",
                "ec2:DescribeSecurityGroupRules",
                "ec2:DescribeStaleSecurityGroups",
                "ec2:DescribeSubnets",
                "ec2:DescribeTags",
                "ec2:DescribeTrafficMirrorFilters",
                "ec2:DescribeTrafficMirrorSessions",
                "ec2:DescribeTrafficMirrorTargets",
                "ec2:DescribeTransitGateways",
                "ec2:DescribeTransitGatewayVpcAttachments",
                "ec2:DescribeTransitGatewayRouteTables",
                "ec2:DescribeVpcAttribute",
                "ec2:DescribeVpcClassicLink",
                "ec2:DescribeVpcClassicLinkDnsSupport",
                "ec2:DescribeVpcEndpoints",
                "ec2:DescribeVpcEndpointConnectionNotifications",
                "ec2:DescribeVpcEndpointConnections",
                "ec2:DescribeVpcEndpointServiceConfigurations",
                "ec2:DescribeVpcEndpointServicePermissions",
                "ec2:DescribeVpcEndpointServices",
                "ec2:DescribeVpcPeeringConnections",
                "ec2:DescribeVpcs",
                "ec2:DescribeVpnConnections",
                "ec2:DescribeVpnGateways",
                "ec2:GetManagedPrefixListAssociations",
                "ec2:GetManagedPrefixListEntries"
            ],
            "Resource": "*"
        }
    ]
}
```

Bạn không cần cho phép quyền console tối thiểu với các role chỉ gọi AWS CLI hoặc AWS API. Thay vào đó, chỉ cho phép các action khớp với thao tác API mà role cần thực hiện.

---

<a id="vpc-public-subnet-iam"></a>

## 3. Tạo VPC có public subnet

**📘 Theo docs AWS**

Ví dụ sau cho phép role tạo VPC, subnet, route table và internet gateway. Role cũng có thể gắn internet gateway vào VPC và tạo route trong route table. Action `ec2:ModifyVpcAttribute` cho phép role bật DNS hostname cho VPC, để mỗi instance khởi chạy vào VPC nhận được một DNS hostname.

```json
{
   "Version":"2012-10-17",
   "Statement": [{
      "Effect": "Allow",
      "Action": [
        "ec2:CreateVpc",
        "ec2:CreateSubnet",
        "ec2:DescribeAvailabilityZones",
        "ec2:CreateRouteTable",
        "ec2:CreateRoute",
        "ec2:CreateInternetGateway",
        "ec2:AttachInternetGateway",
        "ec2:AssociateRouteTable",
        "ec2:ModifyVpcAttribute"
      ],
      "Resource": "*"
    }
   ]
}
```

Policy trên cũng cho phép role tạo VPC trong Amazon VPC console.

---

<a id="modify-vpc-resources-iam"></a>

## 4. Sửa và xóa tài nguyên VPC

**📘 Theo docs AWS**

Bạn có thể muốn kiểm soát những tài nguyên VPC mà role được sửa hoặc xóa. Ví dụ, policy sau cho phép role làm việc với và xóa các route table có tag `Purpose=Test`. Policy cũng quy định role chỉ được xóa các internet gateway có tag `Purpose=Test`. Role không thể làm việc với route table hoặc internet gateway không có tag này.

```json
{
    "Version":"2012-10-17",
    "Statement": [
        {
            "Effect": "Allow",
            "Action": "ec2:DeleteInternetGateway",
            "Resource": "arn:aws:ec2:*:*:internet-gateway/*",
            "Condition": {
                "StringEquals": {
                    "ec2:ResourceTag/Purpose": "Test"
                }
            }
        },
        {
            "Effect": "Allow",
            "Action": [
                "ec2:DeleteRouteTable",
                "ec2:CreateRoute",
                "ec2:ReplaceRoute",
                "ec2:DeleteRoute"
            ],
            "Resource": "arn:aws:ec2:*:*:route-table/*",
            "Condition": {
                "StringEquals": {
                    "ec2:ResourceTag/Purpose": "Test"
                }
            }
        }
    ]
}
```

---

<a id="vpc-security-groups-iam"></a>

## 5. Quản lý security group

**📘 Theo docs AWS**

Policy sau cho phép role quản lý security group. Statement thứ nhất cho phép role xóa mọi security group có tag `Stack=test` và quản lý các quy tắc inbound và outbound của mọi security group có tag `Stack=test`. Statement thứ hai yêu cầu role gắn tag `Stack=Test` cho mọi security group họ tạo. Statement thứ ba cho phép role tạo tag khi tạo security group. Statement thứ tư cho phép role xem mọi security group và quy tắc security group. Statement thứ năm cho phép role tạo security group trong một VPC.

> **Lưu ý**
>
> Dịch vụ AWS CloudFormation không thể dùng policy này để tạo security group có tag bắt buộc. Nếu bạn bỏ điều kiện yêu cầu tag trên action `ec2:CreateSecurityGroup`, policy sẽ hoạt động.

```json
{
    "Version":"2012-10-17",
    "Statement": [
        {
            "Effect": "Allow",
            "Action": [
                "ec2:RevokeSecurityGroupIngress",
                "ec2:AuthorizeSecurityGroupEgress",
                "ec2:AuthorizeSecurityGroupIngress",
                "ec2:UpdateSecurityGroupRuleDescriptionsEgress",
                "ec2:RevokeSecurityGroupEgress",
                "ec2:DeleteSecurityGroup",
                "ec2:ModifySecurityGroupRules",
                "ec2:UpdateSecurityGroupRuleDescriptionsIngress"
            ],
            "Resource": "arn:aws:ec2:*:*:security-group/*",
            "Condition": {
                "StringEquals": {
                    "ec2:ResourceTag/Stack": "test"
                }
            }
        },
        {
            "Effect": "Allow",
            "Action": "ec2:CreateSecurityGroup",
            "Resource": "arn:aws:ec2:*:*:security-group/*",
            "Condition": {
                "StringEquals": {
                    "aws:RequestTag/Stack": "test"
                },
                "ForAnyValue:StringEquals": {
                    "aws:TagKeys": "Stack"
                }
            }
        },
        {
            "Effect": "Allow",
            "Action": "ec2:CreateTags",
            "Resource": "arn:aws:ec2:*:*:security-group/*",
            "Condition": {
                "StringEquals": {
                    "ec2:CreateAction": "CreateSecurityGroup"
                }
            }
        },
        {
            "Effect": "Allow",
            "Action": [
                "ec2:DescribeSecurityGroupRules",
                "ec2:DescribeVpcs",
                "ec2:DescribeSecurityGroups"
            ],
            "Resource": "*"
        },
        {
            "Effect": "Allow",
            "Action": "ec2:CreateSecurityGroup",
            "Resource": "arn:aws:ec2:*:*:vpc/*"
        }
    ]
}
```

Để cho phép role thay đổi security group liên kết với một instance, thêm action `ec2:ModifyInstanceAttribute` vào policy.

Để cho phép role thay đổi security group của một network interface, thêm action `ec2:ModifyNetworkInterfaceAttribute` vào policy.

Để cho phép role đặt hoặc thay đổi số quy tắc tối đa (MaxRules) của security group, thêm action `ec2:ModifySecurityGroupAttribute` vào policy. Để cho phép role gỡ MaxRules khỏi security group, thêm action `ec2:ResetSecurityGroupAttribute` vào policy.

**💡 Giải thích thêm**

- Phần mô tả của AWS viết `Stack=Test` (chữ T hoa) cho statement thứ hai, nhưng JSON so sánh với `test` (chữ thường) bằng `StringEquals`. Khi dùng, lấy giá trị trong JSON làm chuẩn: `Stack=test`.

---

<a id="vpc-security-group-rules-iam"></a>

## 6. Quản lý quy tắc security group

**📘 Theo docs AWS**

Policy sau cấp cho role quyền xem mọi security group và quy tắc security group, thêm và gỡ các quy tắc inbound và outbound của security group thuộc một VPC cụ thể, và sửa mô tả quy tắc cho VPC đã chỉ định. Statement thứ nhất dùng condition key `ec2:Vpc` để giới hạn quyền ở một VPC cụ thể.

Statement thứ hai cấp cho role quyền mô tả mọi security group, quy tắc security group và tag. Nhờ đó role xem được các quy tắc security group để sửa chúng.

```json
{
    "Version":"2012-10-17",
    "Statement": [
        {
            "Effect": "Allow",
            "Action": [
                "ec2:AuthorizeSecurityGroupIngress",
                "ec2:RevokeSecurityGroupIngress",
                "ec2:UpdateSecurityGroupRuleDescriptionsIngress",
                "ec2:AuthorizeSecurityGroupEgress",
                "ec2:RevokeSecurityGroupEgress",
                "ec2:UpdateSecurityGroupRuleDescriptionsEgress",
                "ec2:ModifySecurityGroupRules"
            ],
            "Resource": "arn:aws:ec2:us-east-1:123456789012:security-group/*",
            "Condition": {
                "ArnEquals": {
                    "ec2:Vpc": "arn:aws:ec2:us-east-1:123456789012:vpc/vpc-1234567890abcdef0"
                }
            }
        },
        {
            "Effect": "Allow",
            "Action": [
                "ec2:DescribeSecurityGroups",
                "ec2:DescribeSecurityGroupRules",
                "ec2:DescribeTags"
            ],
            "Resource": "*"
        },
        {
            "Effect": "Allow",
            "Action": [
                "ec2:ModifySecurityGroupRules"
            ],
            "Resource": "arn:aws:ec2:us-east-1:123456789012:security-group-rule/*"
        }
    ]
}
```

---

<a id="subnet-sg-example-iam"></a>

## 7. Khởi chạy instance vào một subnet cụ thể

**📘 Theo docs AWS**

Policy sau cấp cho role quyền khởi chạy instance vào một subnet cụ thể và dùng một security group cụ thể trong request. Policy làm điều này bằng cách chỉ định ARN của subnet và ARN của security group. Nếu role cố khởi chạy instance vào subnet khác hoặc dùng security group khác, request sẽ thất bại (trừ khi có policy hoặc statement khác cấp quyền đó cho role).

Policy cũng cấp quyền dùng tài nguyên network interface. Khi khởi chạy vào một subnet, request `RunInstances` mặc định tạo một primary network interface, nên role cần quyền tạo tài nguyên này khi khởi chạy instance.

```json
{
    "Version":"2012-10-17",
    "Statement": [
        {
            "Effect": "Allow",
            "Action": "ec2:RunInstances",
            "Resource": [
                "arn:aws:ec2:us-east-1::image/ami-*",
                "arn:aws:ec2:us-east-1:123456789012:instance/*",
                "arn:aws:ec2:us-east-1:123456789012:subnet/subnet-1234567890abcdef0",
                "arn:aws:ec2:us-east-1:123456789012:network-interface/*",
                "arn:aws:ec2:us-east-1:123456789012:volume/*",
                "arn:aws:ec2:us-east-1:123456789012:key-pair/*",
                "arn:aws:ec2:us-east-1:123456789012:security-group/sg-0abcdef1234567890"
            ]
        }
    ]
}
```

---

<a id="subnet-ami-example-iam"></a>

## 8. Khởi chạy instance vào một VPC cụ thể

**📘 Theo docs AWS**

Policy sau cấp cho role quyền khởi chạy instance vào bất kỳ subnet nào trong một VPC cụ thể. Policy làm điều này bằng cách áp dụng một condition key (`ec2:Vpc`) cho tài nguyên subnet.

Policy cũng cấp cho role quyền khởi chạy instance chỉ bằng các AMI có tag "`department=dev`".

```json
{
    "Version":"2012-10-17",
    "Statement": [
        {
            "Effect": "Allow",
            "Action": "ec2:RunInstances",
            "Resource": "arn:aws:ec2:us-east-1:123456789012:subnet/*",
            "Condition": {
                "ArnEquals": {
                    "ec2:Vpc": "arn:aws:ec2:us-east-1:123456789012:vpc/vpc-1234567890abcdef0"
                }
            }
        },
        {
            "Effect": "Allow",
            "Action": "ec2:RunInstances",
            "Resource": "arn:aws:ec2:us-east-1::image/ami-*",
            "Condition": {
                "StringEquals": {
                    "ec2:ResourceTag/department": "dev"
                }
            }
        },
        {
            "Effect": "Allow",
            "Action": "ec2:RunInstances",
            "Resource": [
                "arn:aws:ec2:us-east-1:123456789012:instance/*",
                "arn:aws:ec2:us-east-1:123456789012:volume/*",
                "arn:aws:ec2:us-east-1:123456789012:network-interface/*",
                "arn:aws:ec2:us-east-1:123456789012:key-pair/*",
                "arn:aws:ec2:us-east-1:123456789012:security-group/*"
            ]
        }
    ]
}
```

---

<a id="vpc-bpa-example-iam"></a>

## 9. Chặn truy cập public tới VPC và subnet

**📘 Theo docs AWS**

Các policy ví dụ sau cấp cho role quyền làm việc với [tính năng VPC Block Public Access (BPA)](09-09-00-security-vpc-bpa.md) để chặn truy cập public tới tài nguyên trong VPC và subnet.

Ví dụ 1 - Cho phép quyền chỉ đọc với các thiết lập VPC BPA toàn tài khoản và các VPC BPA exclusion.

```json
{
  "Version":"2012-10-17",
  "Statement": [
    {
      "Sid": "VPCBPAReadOnlyAccess",
      "Action": [
        "ec2:DescribeVpcBlockPublicAccessOptions",
        "ec2:DescribeVpcBlockPublicAccessExclusions"
      ],
      "Effect": "Allow",
      "Resource": "*"
    }
  ]
}
```

Ví dụ 2 - Cho phép toàn quyền đọc và ghi với các thiết lập VPC BPA toàn tài khoản và các VPC BPA exclusion.

```json
{
  "Version":"2012-10-17",
  "Statement": [
    {
      "Sid": "VPCBPAFullAccess",
      "Action": [
        "ec2:DescribeVpcBlockPublicAccessOptions",
        "ec2:DescribeVpcBlockPublicAccessExclusions",
        "ec2:ModifyVpcBlockPublicAccessOptions",
        "ec2:CreateVpcBlockPublicAccessExclusion",
        "ec2:ModifyVpcBlockPublicAccessExclusion",
        "ec2:DeleteVpcBlockPublicAccessExclusion"
      ],
      "Effect": "Allow",
      "Resource": "*"
    }
  ]
}
```

Ví dụ 3 - Cho phép truy cập mọi EC2 API, trừ việc sửa thiết lập VPC BPA và tạo exclusion.

```json
{
    "Version":"2012-10-17",
    "Statement": [
        {
            "Sid": "EC2FullAccess",
            "Action": [
                "ec2:*"
            ],
            "Effect": "Allow",
            "Resource": "*"
        },
        {
            "Sid": "VPCBPAPartialAccess",
            "Action": [
                "ec2:ModifyVpcBlockPublicAccessOptions",
                "ec2:CreateVpcBlockPublicAccessExclusion"
            ],
            "Effect": "Deny",
            "Resource": "*"
        }
    ]
}
```

---

<a id="security-iam-additional-examples"></a>

## 10. Các ví dụ policy Amazon VPC khác

**📘 Theo docs AWS**

Bạn có thể tìm thêm các IAM policy ví dụ liên quan tới Amazon VPC trong các tài liệu sau:

- [Managed prefix lists](../04%20-%20IP%20addressing/04-04-00-managed-prefix-lists.md#managed-prefix-lists-iam)
- [Traffic mirroring](https://docs.aws.amazon.com/vpc/latest/mirroring/traffic-mirroring-security.html)
- [Transit gateways](https://docs.aws.amazon.com/vpc/latest/tgw/transit-gateway-authentication-access-control.html#tgw-example-iam-policies)
- [VPC endpoints and VPC endpoint services (AWS PrivateLink)](https://docs.aws.amazon.com/vpc/latest/privatelink/security_iam_id-based-policy-examples.html)
- [VPC peering](https://docs.aws.amazon.com/vpc/latest/peering/security-iam.html)

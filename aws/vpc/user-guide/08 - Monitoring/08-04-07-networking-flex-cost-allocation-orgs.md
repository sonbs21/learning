# Manage Networking Flexible Cost Allocation within an AWS Organization

> Nguồn: **Amazon VPC User Guide — Manage Networking Flexible Cost Allocation within an AWS Organization**
> <https://docs.aws.amazon.com/vpc/latest/userguide/networking-flex-cost-allocation-orgs.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Declarative policy ảnh hưởng thế nào tới Networking Flexible Cost Allocation của tài khoản thành viên](#1-declarative-policy-ảnh-hưởng-thế-nào-tới-networking-flexible-cost-allocation-của-tài-khoản-thành-viên)
2. [Cập nhật cấu hình flexible cost allocation trong EC2 policy có hiệu lực của thành viên](#2-cập-nhật-cấu-hình-flexible-cost-allocation-trong-ec2-policy-có-hiệu-lực-của-thành-viên)
3. [Gỡ ảnh hưởng của declarative policy khỏi tài khoản thành viên](#3-gỡ-ảnh-hưởng-của-declarative-policy-khỏi-tài-khoản-thành-viên)
4. [Việc gỡ declarative policy ảnh hưởng thế nào tới Networking Flexible Cost Allocation của tài khoản thành viên](#4-việc-gỡ-declarative-policy-ảnh-hưởng-thế-nào-tới-networking-flexible-cost-allocation-của-tài-khoản-thành-viên)
5. [Ghi chú](#5-ghi-chú)
6. [Ví dụ – Quản lý Networking Flexible Cost Allocation trong một AWS Organization](#6-ví-dụ--quản-lý-networking-flexible-cost-allocation-trong-một-aws-organization)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Nếu bạn dùng AWS Organizations để quản lý các tài khoản trong tổ chức, bạn có thể dùng [AWS Organizations declarative policy](https://docs.aws.amazon.com/organizations/latest/userguide/orgs_manage_policies_declarative.html) để cấu hình Networking Flexible Cost Allocation (FCA) cho các tài khoản thành viên trong tổ chức. Để biết thêm về service attribute FCA trong Amazon EC2 policy, xem [Supported attributes for Amazon EC2 policies](https://docs.aws.amazon.com/organizations/latest/userguide/orgs_manage_policies_ec2.html#orgs_manage_policies_ec2-supported-controls) trong *AWS Organizations User Guide*.

---

<a id="networking-flex-cost-allocation-orgs-effects"></a>

## 1. Declarative policy ảnh hưởng thế nào tới Networking Flexible Cost Allocation của tài khoản thành viên

**📘 Theo docs AWS**

- Delegated administrator có thể chỉ định cấu hình FCA cho một hoặc nhiều loại tài nguyên mạng được hỗ trợ, gồm `natgw`, `ec2` và `pcx`.
- Với các thành viên có Amazon EC2 policy có hiệu lực (effective policy) chứa cấu hình FCA, một flexible cost allocation policy được tạo cho mỗi loại tài nguyên mạng được cấu hình, cùng một association phạm vi tài khoản tới flexible cost allocation policy đó. Các policy và association này thuộc sở hữu của tài khoản thành viên nhưng do declarative policy quản lý.
- Các thành viên có Amazon EC2 policy có hiệu lực chứa cấu hình FCA mất quyền tạo, sửa và xóa flexible cost allocation policy, cùng quyền liên kết và hủy liên kết flexible cost allocation policy. Tài khoản thành viên vẫn xem được các flexible cost allocation policy và association trong tài khoản của mình, kể cả những cái do declarative policy quản lý.
- Sau khi các FCA policy và association do declarative policy quản lý có hiệu lực, các quy tắc đo đếm bắt đầu áp dụng cho các tài nguyên mạng khớp, thuộc những loại tài nguyên mạng được quản lý. Nếu tài khoản thành viên đang có flexible cost allocation policy và association do họ tạo trước khi có declarative policy, cho bất kỳ loại tài nguyên mạng nào, thì các policy và association này không có hiệu lực trong khi Amazon EC2 policy có hiệu lực của thành viên chứa cấu hình flexible cost allocation.

---

<a id="networking-flex-cost-allocation-orgs-updates"></a>

## 2. Cập nhật cấu hình flexible cost allocation trong EC2 policy có hiệu lực của thành viên

**📘 Theo docs AWS**

Cả việc sửa Amazon EC2 policy và việc [kế thừa](https://docs.aws.amazon.com/organizations/latest/userguide/orgs_manage_policies_inheritance_mgmt.html) Amazon EC2 policy đều có thể ảnh hưởng tới cấu hình FCA trong policy có hiệu lực của thành viên. Các loại thay đổi khác nhau ở attribute FCA trong Amazon EC2 policy có hiệu lực ảnh hưởng tới các FCA policy và association của thành viên theo những cách khác nhau:

- Khi một network resource block mới được thêm vào Amazon EC2 policy có hiệu lực của thành viên, một FCA policy mới được tạo trong tài khoản thành viên với một association phạm vi tài khoản.
- Khi cấu hình đo đếm của một network resource block đang có trong Amazon EC2 policy có hiệu lực của thành viên thay đổi, một version mới được tạo cho FCA policy loại đó, đang do declarative policy quản lý, của thành viên. Thay đổi phần mô tả không ảnh hưởng tới cấu hình đo đếm và không tạo version mới.
- Khi một network resource block bị gỡ khỏi Amazon EC2 policy có hiệu lực của thành viên, FCA policy loại đó, đang do declarative policy quản lý, của thành viên bị xóa. Không có phân bổ chi phí nào được áp dụng cho các tài nguyên mạng của thành viên thuộc loại đã gỡ.

---

<a id="networking-flex-cost-allocation-orgs-removing"></a>

## 3. Gỡ ảnh hưởng của declarative policy khỏi tài khoản thành viên

**📘 Theo docs AWS**

Delegated administrator có thể đưa một tài khoản thành viên ra khỏi sự kiểm soát của declarative policy bằng một trong các cách sau:

- Gỡ cấu hình flexible cost allocation của mọi loại tài nguyên mạng khỏi từng Amazon EC2 policy góp phần vào policy có hiệu lực của tài khoản thành viên.
- Tách (detach) mọi Amazon EC2 policy chứa cấu hình flexible cost allocation khỏi tài khoản thành viên, và khỏi các organizational unit (OU) và root mà nó kế thừa policy.

---

<a id="networking-flex-cost-allocation-orgs-removal-effects"></a>

## 4. Việc gỡ declarative policy ảnh hưởng thế nào tới Networking Flexible Cost Allocation của tài khoản thành viên

**📘 Theo docs AWS**

Sau khi một tài khoản thành viên được đưa ra khỏi sự kiểm soát của declarative policy cho FCA, các ảnh hưởng sau sẽ xảy ra:

- Tài khoản thành viên không còn flexible cost allocation policy hay association nào do declarative policy quản lý.
- Tài khoản thành viên có lại quyền tạo, sửa và xóa flexible cost allocation policy, cùng quyền liên kết và hủy liên kết flexible cost allocation policy.
- Các flexible cost allocation policy và association đang có của tài khoản thành viên tự động hoạt động trở lại sau khi việc gỡ declarative policy lan truyền tới dịch vụ đo đếm.

---

<a id="networking-flex-cost-allocation-orgs-notes"></a>

## 5. Ghi chú

**📘 Theo docs AWS**

- Flexible cost allocation policy và association không có trong [account status report cho Amazon EC2 policy của AWS Organizations](https://docs.aws.amazon.com/organizations/latest/userguide/orgs_manage_policies_ec2.html#orgs_manage_policies_ec2-account-status-report).
- Các giới hạn của FCA áp dụng cho cả flexible cost allocation policy và association do declarative policy quản lý. Để biết thêm thông tin, xem [Networking Flexible Cost Allocation limitations](08-04-08-networking-flex-cost-allocation-limitations.md).

---

<a id="networking-flex-cost-allocation-orgs-example"></a>

## 6. Ví dụ – Quản lý Networking Flexible Cost Allocation trong một AWS Organization

**📘 Theo docs AWS**

Việc quản lý FCA trong một AWS Organization bắt đầu bằng hai bước. Ví dụ sau cho thấy cách tạo một Amazon EC2 policy có attribute FCA, và cách nó ảnh hưởng tới các thành viên được gắn policy.

<a id="networking-flex-cost-allocation-orgs-example-step1"></a>

### 6.1. Bước 1: Cấu hình service attribute Networking Flexible Cost Allocation

Delegated administrator tạo một Amazon EC2 policy bằng lệnh AWS CLI sau. Policy mới có ID `p-abcd1234a1`.

```
aws organizations create-policy \
  --type DECLARATIVE_POLICY_EC2 \
  --name example-networking-flexible-cost-allocation-ec2-policy \
  --description "Networking Flexible Cost Allocation declarative policy" \
  --content file://example-networking-flexible-cost-allocation-ec2-policy-content.json
```

Sau đây là policy document của `example-networking-flexible-cost-allocation-ec2-policy-content.json`:

```json
{
  "ec2_attributes": {
    "networking_flex_cost_allocation": {
      "natgw": {
        "show_back_status": {
          "@@assign": "enabled"
        },
        "description": {
          "@@assign": "Networking Flexible Cost Allocation for natgateways"
        },
        "reporting_granularity": {
          "@@assign": [
            "vpc"
          ]
        },
        "dimensions": {
          "@@assign": [
            "data-transfer",
            "data-processing"
          ]
        }
      },
      "ec2": {
        "show_back_status": {
          "@@assign": "enabled"
        },
        "description": {
          "@@assign": "Networking Flexible Cost Allocation for EC2 instances"
        },
        "reporting_granularity": {
          "@@assign": [
            "cidr"
          ]
        },
        "dimensions": {
          "@@assign": [
            "data-transfer"
          ]
        },
        "cidr_prefixes_type": {
          "@@assign": "source_prefixes"
        },
        "cidr_source_range_specifications": {
          "10.0.0.0/16": {
            "cidr_label": {
              "@@assign": "infra-team"
            }
          },
          "10.1.0.0/16": {
            "cidr_label": {
              "@@assign": "app-team"
            }
          }
        }
      },
      "pcx": {
        "show_back_status": {
          "@@assign": "enabled"
        },
        "description": {
          "@@assign": "Networking Flexible Cost Allocation for VPC peering connections"
        },
        "reporting_granularity": {
          "@@assign": [
            "eni"
          ]
        },
        "dimensions": {
          "@@assign": [
            "data-transfer"
          ]
        }
      }
    }
  }
}
```

<a id="networking-flex-cost-allocation-orgs-example-step2"></a>

### 6.2. Bước 2: Gắn policy vào một tài khoản thành viên

Delegated administrator gắn tài khoản `123456789012` vào policy `p-abcd1234a1`:

```
aws organizations attach-policy --policy-id p-abcd1234a1 --target-id 123456789012
```

Khi thành viên `123456789012` gọi API `DescribeNetworkingFlexCostAllocationPolicies`, sẽ nhận được danh sách FCA policy sau:

```
{
  "FlexCostAllocationPolicies": [
    {
      "Description": "Networking Flexible Cost Allocation for natgateways",
      "FcaPolicyArn": "arn:aws:ec2:aa-example-1:123456789012:fca-policy/fcap-0123456789abcdef1",
      "FcaPolicyId": "fcap-0123456789abcdef1",
      "LatestVersion": 1,
      "ManagedBy": "declarative-policy",
      "NatFcaPolicyDocument": {
        "Dimensions": ["data-transfer", "data-processing"],
        "ReportingGranularity": ["vpc"]
      },
      "Tags": [],
      "NetworkResourceType": "natgw",
      "OwnerAccount": "123456789012",
      "PolicyCreatedAt": "2026-10-29T20:46:32.000Z",
      "ShowBackEnabled": true,
      "UpdatedAt": "2026-10-29T20:46:32.000Z",
      "VersionExpectedEffectiveAt": "2026-10-29T22:00:00.000Z"
    },
    {
      "Description": "Networking Flexible Cost Allocation for EC2 instances",
      "FcaPolicyArn": "arn:aws:ec2:aa-example-1:123456789012:fca-policy/fcap-0123456789abcdef2",
      "FcaPolicyId": "fcap-0123456789abcdef2",
      "InstanceFcaPolicyDocument": {
        "CidrRangeSpecifications": {
          "Prefixes": [
            {
              "CidrLabel": "infra-team",
              "CidrRange": "10.0.0.0/16"
            },
            {
              "CidrLabel": "app-team",
              "CidrRange": "10.1.0.0/16"
            }
          ],
          "PrefixesType": "source-prefixes"
        },
        "Dimensions": ["data-transfer"],
        "ReportingGranularity": ["cidr"]
      },
      "LatestVersion": 1,
      "ManagedBy": "declarative-policy",
      "Tags": [],
      "NetworkResourceType": "ec2",
      "OwnerAccount": "123456789012",
      "PolicyCreatedAt": "2026-10-29T20:46:32.000Z",
      "ShowBackEnabled": true,
      "UpdatedAt": "2026-10-29T20:46:32.000Z",
      "VersionExpectedEffectiveAt": "2026-10-29T22:00:00.000Z"
    },
    {
      "Description": "Networking Flexible Cost Allocation for VPC peering connections",
      "FcaPolicyArn": "arn:aws:ec2:aa-example-1:123456789012:fca-policy/fcap-0123456789abcdef3",
      "FcaPolicyId": "fcap-0123456789abcdef3",
      "LatestVersion": 1,
      "ManagedBy": "declarative-policy",
      "NetworkResourceType": "pcx",
      "OwnerAccount": "123456789012",
      "PcxFcaPolicyDocument": {
        "Dimensions": ["data-transfer"],
        "ReportingGranularity": ["eni"]
      },
      "Tags": [],
      "PolicyCreatedAt": "2026-10-29T20:46:32.000Z",
      "ShowBackEnabled": true,
      "UpdatedAt": "2026-10-29T20:46:32.000Z",
      "VersionExpectedEffectiveAt": "2026-10-29T22:00:00.000Z"
    }
  ]
}
```

Khi thành viên `123456789012` gọi API `DescribeNetworkingFlexCostAllocationPolicyAssociations`, sẽ nhận được danh sách FCA policy association sau:

```
{
  "FcaPolicyAssociations": [
    {
      "AssociatedAt": "2026-10-29T20:46:32.000Z",
      "AssociationMode": "scope",
      "ExpectedEffectiveAt": "2026-10-29T22:00:00.000Z",
      "FcaPolicyAssociationId": "fcapassoc-0123456789abcdef1",
      "FcaPolicyId": "fcap-0123456789abcdef1",
      "NetworkResourceId": "123456789012",
      "OwnerAccount": "123456789012",
      "ManagedBy": "declarative-policy"
    },
    {
      "AssociatedAt": "2026-10-29T20:46:32.000Z",
      "AssociationMode": "scope",
      "ExpectedEffectiveAt": "2026-10-29T22:00:00.000Z",
      "FcaPolicyAssociationId": "fcapassoc-0123456789abcdef2",
      "FcaPolicyId": "fcap-0123456789abcdef2",
      "NetworkResourceId": "123456789012",
      "OwnerAccount": "123456789012",
      "ManagedBy": "declarative-policy"
    },
    {
      "AssociatedAt": "2026-10-29T20:46:32.000Z",
      "AssociationMode": "scope",
      "ExpectedEffectiveAt": "2026-10-29T22:00:00.000Z",
      "FcaPolicyAssociationId": "fcapassoc-0123456789abcdef3",
      "FcaPolicyId": "fcap-0123456789abcdef3",
      "NetworkResourceId": "123456789012",
      "OwnerAccount": "123456789012",
      "ManagedBy": "declarative-policy"
    }
  ]
}
```

Khi thành viên `123456789012` gọi API `DeleteNetworkingFlexCostAllocationPolicies` để xóa `fcap-0123456789abcdef1`, sẽ nhận được một client exception với error code `DeclarativePolicyViolation`:

```
An error occurred (DeclarativePolicyViolation) when calling the DeleteNetworkingFlexCostAllocationPolicies operation: This functionality has been disabled by a Declarative Policy.
```

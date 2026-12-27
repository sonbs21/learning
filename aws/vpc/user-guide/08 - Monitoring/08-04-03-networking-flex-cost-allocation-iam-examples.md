# Networking Flexible Cost Allocation IAM permission examples

> Nguồn: **Amazon VPC User Guide — Networking Flexible Cost Allocation IAM permission examples**
> <https://docs.aws.amazon.com/vpc/latest/userguide/networking-flex-cost-allocation-iam-examples.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Quyền chỉ đọc](#1-quyền-chỉ-đọc)
2. [Toàn quyền](#2-toàn-quyền)
3. [Quyền liên kết tài nguyên](#3-quyền-liên-kết-tài-nguyên)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Các IAM policy ví dụ sau cấp quyền cho Networking Flexible Cost Allocation (FCA). Để cấp cho user quyền làm việc với FCA, gắn một policy vào IAM role hoặc user. Để biết thêm thông tin, xem [Identity and access management for Amazon VPC](../09%20-%20Security/09-03-00-security-iam.md).

---

<a id="networking-flex-cost-allocation-iam-examples-readonly"></a>

## 1. Quyền chỉ đọc

**📘 Theo docs AWS**

Policy ví dụ sau cấp quyền chỉ đọc cho các FCA policy, version của policy và association.

```json
{
  "Version": "2012-10-17",
  "Statement": [
    {
      "Effect": "Allow",
      "Action": [
        "ec2:DescribeNetworkingFlexCostAllocationPolicies",
        "ec2:GetNetworkingFlexCostAllocationPolicyVersions",
        "ec2:DescribeNetworkingFlexCostAllocationPolicyAssociations"
      ],
      "Resource": "*"
    }
  ]
}
```

---

<a id="networking-flex-cost-allocation-iam-examples-full"></a>

## 2. Toàn quyền

**📘 Theo docs AWS**

Policy ví dụ sau cấp toàn quyền với các FCA policy và association.

```json
{
  "Version": "2012-10-17",
  "Statement": [
    {
      "Effect": "Allow",
      "Action": [
        "ec2:CreateNetworkingFlexCostAllocationPolicy",
        "ec2:ModifyNetworkingFlexCostAllocationPolicy",
        "ec2:DeleteNetworkingFlexCostAllocationPolicies",
        "ec2:AssociateNetworkingFlexCostAllocationPolicy",
        "ec2:DisassociateNetworkingFlexCostAllocationPolicy",
        "ec2:DescribeNetworkingFlexCostAllocationPolicies",
        "ec2:GetNetworkingFlexCostAllocationPolicyVersions",
        "ec2:DescribeNetworkingFlexCostAllocationPolicyAssociations"
      ],
      "Resource": "*"
    },
    {
      "Effect": "Allow",
      "Action": "ec2:CreateTags",
      "Resource": "arn:aws:ec2:*:*:fca-policy/*",
      "Condition": {
        "StringEquals": {
          "ec2:CreateAction": "CreateNetworkingFlexCostAllocationPolicy"
        }
      }
    }
  ]
}
```

Statement `ec2:CreateTags` cho phép gắn tag cho policy lúc tạo bằng `--tag-specifications`. Nếu không có nó, request tạo có kèm tag sẽ thất bại với lỗi `UnauthorizedOperation`.

Các action này hỗ trợ quyền ở mức tài nguyên. Ví dụ trên dùng `"*"` cho phần tử `Resource`. Để giới hạn quyền ở các policy cụ thể, thay `"*"` bằng policy ARN, theo định dạng `arn:aws:ec2:region:account-id:fca-policy/policy-id`.

---

<a id="networking-flex-cost-allocation-iam-examples-associate"></a>

## 3. Quyền liên kết tài nguyên

**📘 Theo docs AWS**

Để liên kết policy với một tài nguyên, IAM principal cũng cần quyền mô tả tài nguyên đó. Policy ví dụ sau cấp các quyền mô tả cho mọi loại tài nguyên được hỗ trợ. Kết hợp các quyền này với các quyền quản lý FCA ở ví dụ trên.

```json
{
  "Version": "2012-10-17",
  "Statement": [
    {
      "Effect": "Allow",
      "Action": [
        "ec2:DescribeNatGateways",
        "ec2:DescribeInstances",
        "ec2:DescribeVpcPeeringConnections",
        "ec2:DescribeVpcs",
        "ec2:DescribeSubnets"
      ],
      "Resource": "*"
    }
  ]
}
```

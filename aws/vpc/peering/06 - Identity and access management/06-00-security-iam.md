# Identity and access management for VPC peering

> Nguồn: **Amazon VPC Peering Guide — Identity and access management for VPC peering**
> <https://docs.aws.amazon.com/vpc/latest/peering/security-iam.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Ví dụ: Tạo VPC peering connection](#1-ví-dụ-tạo-vpc-peering-connection)
2. [Ví dụ: Chấp nhận VPC peering connection](#2-ví-dụ-chấp-nhận-vpc-peering-connection)
3. [Ví dụ: Xóa VPC peering connection](#3-ví-dụ-xóa-vpc-peering-connection)
4. [Ví dụ: Làm việc trong một tài khoản cụ thể](#4-ví-dụ-làm-việc-trong-một-tài-khoản-cụ-thể)
5. [Ví dụ: Quản lý VPC peering connection bằng console](#5-ví-dụ-quản-lý-vpc-peering-connection-bằng-console)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Mặc định, user không thể tạo hoặc sửa VPC peering connection. Để cấp quyền truy cập các tài nguyên VPC peering, gắn một IAM policy vào một IAM identity, chẳng hạn một role.

Để xem danh sách các action của Amazon VPC, cùng các tài nguyên và condition key được hỗ trợ cho từng action, xem [Actions, resources, and condition keys for Amazon EC2](https://docs.aws.amazon.com/service-authorization/latest/reference/list_amazonec2.html) trong *Service Authorization Reference*.

---

<a id="vpc-peering-iam-create"></a>

## 1. Ví dụ: Tạo VPC peering connection

**📘 Theo docs AWS**

Policy sau cấp cho user quyền tạo VPC peering connection request bằng các VPC được gắn tag `Purpose=Peering`. Statement đầu tiên áp dụng một condition key (`ec2:ResourceTag`) cho tài nguyên VPC. Lưu ý rằng tài nguyên VPC của action `CreateVpcPeeringConnection` luôn là requester VPC.

Statement thứ hai cấp cho user quyền tạo các tài nguyên VPC peering connection, và do đó dùng wildcard \* thay cho một resource ID cụ thể.

```json
{
  "Version":"2012-10-17",
  "Statement":[
    {
      "Effect":"Allow",
      "Action": "ec2:CreateVpcPeeringConnection",
      "Resource": "arn:aws:ec2:us-east-1:123456789012:vpc/*",
      "Condition": {
        "StringEquals": {
          "ec2:ResourceTag/Purpose": "Peering"
        }
      }
    },
    {
      "Effect": "Allow",
      "Action": "ec2:CreateVpcPeeringConnection",
      "Resource": "arn:aws:ec2:us-east-1:123456789012:vpc-peering-connection/*"
    }
  ]
}
```

Policy sau cấp cho user trong tài khoản AWS được chỉ định quyền tạo VPC peering connection bằng bất kỳ VPC nào trong Region được chỉ định, nhưng chỉ khi VPC chấp nhận peering connection là một VPC cụ thể trong một tài khoản cụ thể.

```json
{
    "Version":"2012-10-17",
    "Statement": [
        {
            "Effect": "Allow",
            "Action": "ec2:CreateVpcPeeringConnection",
            "Resource": "arn:aws:ec2:us-east-1:123456789012:vpc/*"
        },
        {
            "Effect": "Allow",
            "Action": "ec2:CreateVpcPeeringConnection",
            "Resource": "arn:aws:ec2:us-east-1:123456789012:vpc-peering-connection/*",
            "Condition": {
                "ArnEquals": {
                    "ec2:AccepterVpc": "arn:aws:ec2:us-east-1:111122223333:vpc/vpc-1234567890abcdef0"
                }
            }
        }
    ]
}
```

---

<a id="vpc-peering-iam-accept"></a>

## 2. Ví dụ: Chấp nhận VPC peering connection

**📘 Theo docs AWS**

Policy sau cấp cho user quyền chấp nhận VPC peering connection request từ một tài khoản AWS cụ thể. Việc này giúp ngăn user chấp nhận VPC peering connection request từ các tài khoản lạ. Statement dùng condition key `ec2:RequesterVpc` để thực thi điều này.

```json
{
  "Version":"2012-10-17",
  "Statement":[
    {
      "Effect":"Allow",
      "Action": "ec2:AcceptVpcPeeringConnection",
      "Resource": "arn:aws:ec2:us-east-1:123456789012:vpc-peering-connection/*",
      "Condition": {
        "ArnEquals": {
          "ec2:RequesterVpc": "arn:aws:ec2:us-east-1:111122223333:vpc/*"
        }
      }
    },
    {
      "Effect":"Allow",
      "Action": "ec2:AcceptVpcPeeringConnection",
      "Resource": "arn:aws:ec2:us-east-1:123456789012:vpc/*"
    }
  ]
}
```

Policy sau cấp cho user quyền chấp nhận VPC peering request nếu VPC có tag `Purpose=Peering`.

```json
{
  "Version":"2012-10-17",
  "Statement":[
    {
      "Effect":"Allow",
      "Action": "ec2:AcceptVpcPeeringConnection",
      "Resource": "arn:aws:ec2:us-east-1:123456789012:vpc-peering-connection/*"
    },
    {
      "Effect": "Allow",
      "Action": "ec2:AcceptVpcPeeringConnection",
      "Resource": "arn:aws:ec2:us-east-1:123456789012:vpc/*",
      "Condition": {
        "StringEquals": {
          "ec2:ResourceTag/Purpose": "Peering"
        }
      }
    }
  ]
}
```

---

<a id="vpc-peering-iam-delete"></a>

## 3. Ví dụ: Xóa VPC peering connection

**📘 Theo docs AWS**

Policy sau cấp cho user trong tài khoản được chỉ định quyền xóa bất kỳ VPC peering connection nào, trừ những kết nối dùng VPC được chỉ định, nằm trong cùng tài khoản. Policy chỉ định cả hai condition key `ec2:AccepterVpc` và `ec2:RequesterVpc`, vì VPC đó có thể đã là requester VPC hoặc VPC peer trong VPC peering connection request ban đầu.

```json
{
    "Version":"2012-10-17",
    "Statement": [
        {
            "Effect": "Allow",
            "Action": "ec2:DeleteVpcPeeringConnection",
            "Resource": "arn:aws:ec2:us-east-1:123456789012:vpc-peering-connection/*",
            "Condition": {
                "ArnNotEquals": {
                    "ec2:AccepterVpc": "arn:aws:ec2:us-east-1:123456789012:vpc/vpc-1234567890abcdef0",
                    "ec2:RequesterVpc": "arn:aws:ec2:us-east-1:123456789012:vpc/vpc-0abcdef1234567890"
                }
            }
        }
    ]
}
```

**💡 Giải thích thêm**

- Lời dẫn nói về **một** VPC được chỉ định, nhưng ví dụ của trang gốc ghi **hai** VPC ID khác nhau ở `ec2:AccepterVpc` và `ec2:RequesterVpc`. Theo lời dẫn, hai chỗ này phải là cùng một VPC ID, nên hãy sửa lại khi dùng.

---

<a id="vpc-peering-iam-account"></a>

## 4. Ví dụ: Làm việc trong một tài khoản cụ thể

**📘 Theo docs AWS**

Policy sau cấp cho user quyền làm việc với VPC peering connection trong một tài khoản cụ thể. User có thể xem, tạo, chấp nhận, từ chối và xóa VPC peering connection, miễn là tất cả đều nằm trong cùng một tài khoản AWS.

Statement đầu tiên cấp cho user quyền xem mọi VPC peering connection. Phần tử `Resource` cần wildcard \* trong trường hợp này, vì API action này (`DescribeVpcPeeringConnections`) hiện không hỗ trợ quyền ở mức tài nguyên.

Statement thứ hai cấp cho user quyền tạo VPC peering connection, và quyền truy cập mọi VPC trong tài khoản được chỉ định để làm việc đó.

Statement thứ ba dùng wildcard \* như một phần của phần tử `Action` để cấp quyền cho mọi action của VPC peering connection. Các condition key đảm bảo các action chỉ được thực hiện trên những VPC peering connection với các VPC thuộc tài khoản. Ví dụ, user không thể xóa một VPC peering connection nếu accepter VPC hoặc requester VPC nằm trong tài khoản khác. User không thể tạo VPC peering connection với một VPC trong tài khoản khác.

```json
{
    "Version":"2012-10-17",
    "Statement": [
        {
            "Effect": "Allow",
            "Action": "ec2:DescribeVpcPeeringConnections",
            "Resource": "*"
        },
        {
            "Effect": "Allow",
            "Action": [
                "ec2:CreateVpcPeeringConnection",
                "ec2:AcceptVpcPeeringConnection"
            ],
            "Resource": "arn:aws:ec2:*:111122223333:vpc/*"
        },
        {
            "Effect": "Allow",
            "Action": "ec2:*VpcPeeringConnection",
            "Resource": "arn:aws:ec2:*:111122223333:vpc-peering-connection/*",
            "Condition": {
                "ArnEquals": {
                    "ec2:AccepterVpc": "arn:aws:ec2:*:111122223333:vpc/*",
                    "ec2:RequesterVpc": "arn:aws:ec2:*:111122223333:vpc/*"
                }
            }
        }
    ]
}
```

---

<a id="peering-connection-console-iam"></a>

## 5. Ví dụ: Quản lý VPC peering connection bằng console

**📘 Theo docs AWS**

Để xem VPC peering connection trong Amazon VPC console, user phải có quyền dùng action `ec2:DescribeVpcPeeringConnections`. Để dùng trang **Create Peering Connection**, user phải có quyền dùng action `ec2:DescribeVpcs`. Quyền này cho phép họ xem và chọn VPC. Bạn có thể áp dụng quyền ở mức tài nguyên cho mọi action `ec2:*PeeringConnection`, trừ `ec2:DescribeVpcPeeringConnections`.

Policy sau cấp cho user quyền xem VPC peering connection, và quyền dùng hộp thoại **Create VPC Peering Connection** để tạo VPC peering connection chỉ bằng một requester VPC cụ thể. Nếu user cố tạo VPC peering connection với một requester VPC khác, request thất bại.

```json
{
  "Version":"2012-10-17",
  "Statement": [
    {
      "Effect":"Allow",
      "Action": [
        "ec2:DescribeVpcPeeringConnections", "ec2:DescribeVpcs"
      ],
      "Resource": "*"
    },
    {
      "Effect":"Allow",
      "Action": "ec2:CreateVpcPeeringConnection",
      "Resource": [
        "arn:aws:ec2:*:*:vpc/vpc-1234567890abcdef0",
        "arn:aws:ec2:*:*:vpc-peering-connection/*"
      ]
    }
  ]
}
```

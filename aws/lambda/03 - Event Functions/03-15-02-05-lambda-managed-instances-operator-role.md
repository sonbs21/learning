# Lambda operator role for Lambda Managed Instances

> Nguồn: **AWS Lambda Developer Guide — Lambda operator role for Lambda Managed Instances**
> <https://docs.aws.amazon.com/lambda/latest/dg/lambda-managed-instances-operator-role.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Tạo một operator role](#1-tạo-một-operator-role)
   - [1.1. Permissions policy](#11-permissions-policy)
   - [1.2. Trust policy](#12-trust-policy)
2. [Service-Linked Role cho Lambda Managed Instances](#2-service-linked-role-cho-lambda-managed-instances)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Khi bạn dùng Lambda Managed Instances, Lambda cần quyền để quản lý compute capacity trong account của bạn. Operator role cung cấp các quyền này thông qua các IAM policy cho phép Lambda quản lý EC2 instance trong capacity provider.

Lambda assume operator role khi thực hiện các thao tác quản lý này, tương tự cách Lambda assume một execution role khi Lambda Event Function của bạn chạy.

**💡 Giải thích thêm**

| Role | Ai dùng | Để làm gì |
| --- | --- | --- |
| Execution role | Code function của bạn | Gọi DynamoDB, S3... |
| Operator role | Lambda | Khởi chạy EC2 instance, tạo network interface trong account của bạn |
| Service-linked role | Lambda | Terminate và liệt kê các managed instance |

## 1. Tạo một operator role

**📘 Theo docs AWS**

Bạn có thể tạo một operator role trong IAM console hoặc bằng AWS CLI. Role phải gồm:

- **Permissions policy** – Cấp quyền quản lý capacity provider và các resource liên quan
- **Trust policy** – Cho phép Lambda service (`lambda.amazonaws.com`) assume role

### 1.1. Permissions policy

**📘 Theo docs AWS**

Operator role cần quyền quản lý capacity provider và các tài nguyên compute bên dưới. Ở mức tối thiểu, role cần các quyền trong managed policy [AWSLambdaManagedEC2ResourceOperator](https://us-east-1.console.aws.amazon.com/iam/home?region=us-east-1#/policies/details/arn%3Aaws%3Aiam%3A%3Aaws%3Apolicy%2FAWSLambdaManagedEC2ResourceOperator), hiện gồm:

```json
{
  "Version": "2012-10-17",		 	 	 
  "Statement": [
    {
      "Effect": "Allow",
      "Action": [
        "ec2:RunInstances",
        "ec2:CreateTags",
        "ec2:AttachNetworkInterface"
      ],
      "Resource": [
        "arn:aws:ec2:*:*:instance/*",
        "arn:aws:ec2:*:*:network-interface/*",
        "arn:aws:ec2:*:*:volume/*"
      ],
      "Condition": {
        "StringEquals": {
          "ec2:ManagedResourceOperator": "scaler.lambda.amazonaws.com"
        }
      }
    },
    {
      "Effect": "Allow",
      "Action": [
        "ec2:DescribeAvailabilityZones",
        "ec2:DescribeCapacityReservations",
        "ec2:DescribeInstances",
        "ec2:DescribeInstanceStatus",
        "ec2:DescribeInstanceTypeOfferings",
        "ec2:DescribeInstanceTypes",
        "ec2:DescribeSecurityGroups",
        "ec2:DescribeSubnets",
        "ec2:DescribeVpcEncryptionControls"
      ],
      "Resource": "*"
    },
    {
      "Effect": "Allow",
      "Action": [
        "ec2:RunInstances",
        "ec2:CreateNetworkInterface"
      ],
      "Resource": [
        "arn:aws:ec2:*:*:subnet/*",
        "arn:aws:ec2:*:*:security-group/*"
      ]
    },
    {
      "Effect": "Allow",
      "Action": [
        "ec2:RunInstances"
      ],
      "Resource": [
        "arn:aws:ec2:*:*:image/*"
      ],
      "Condition": {
        "StringEquals": {
          "ec2:Owner": "amazon"
        }
      }
    },
    {
      "Effect": "Allow",
      "Action": [
        "logs:CreateLogGroup"
      ],
      "Resource": "arn:aws:logs:*:*:log-group:*"
    },
    {
      "Effect": "Allow",
      "Action": [
        "logs:CreateLogStream",
        "logs:PutLogEvents"
      ],
      "Resource": "arn:aws:logs:*:*:log-group:*:log-stream:*"
    }
  ]
}
```

### 1.2. Trust policy

**📘 Theo docs AWS**

Trust policy cho phép Lambda assume operator role:

```json
{
  "Version": "2012-10-17",		 	 	 
  "Statement": [
    {
      "Effect": "Allow",
      "Principal": {
        "Service": "lambda.amazonaws.com"
      },
      "Action": "sts:AssumeRole"
    }
  ]
}
```

## 2. Service-Linked Role cho Lambda Managed Instances

**📘 Theo docs AWS**

Để quản lý vòng đời của Lambda Managed Instances một cách có trách nhiệm, Lambda cần quyền truy cập lâu dài để terminate các managed instance trong account của bạn. Lambda dùng một AWS Identity and Access Management (IAM) service-linked role (SLR) để thực hiện các thao tác này.

**Tự động tạo**: Service-linked role được tự động tạo vào lần đầu bạn tạo một capacity provider. Người dùng tạo capacity provider đầu tiên phải có quyền `iam:CreateServiceLinkedRole` cho principal `lambda.amazonaws.com`.

**Quyền**: Service-linked role cấp cho Lambda các quyền sau trên managed instance:

- `ec2:TerminateInstances` – Để terminate các instance khi hết vòng đời
- `ec2:DescribeInstances` – Để liệt kê các managed instance

**Xóa**: Bạn chỉ có thể xóa service-linked role này sau khi đã xóa mọi capacity provider của Lambda Managed Instances trong account.

Để biết thêm về service-linked role, xem [Using service-linked roles for Lambda](../06%20-%20Security/06-02-using-service-linked-roles.md).

**💡 Giải thích thêm**

Nhờ có role riêng này, Lambda vẫn terminate được instance ngay cả khi bạn lỡ xóa hoặc sửa sai operator role, nên không để lại instance chạy và tính tiền mãi.

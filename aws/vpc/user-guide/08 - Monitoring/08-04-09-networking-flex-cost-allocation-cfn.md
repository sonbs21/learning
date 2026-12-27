# Create Networking Flexible Cost Allocation resources with AWS CloudFormation

> Nguồn: **Amazon VPC User Guide — Create Networking Flexible Cost Allocation resources with AWS CloudFormation**
> <https://docs.aws.amazon.com/vpc/latest/userguide/networking-flex-cost-allocation-cfn.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [FCA và CloudFormation template](#1-fca-và-cloudformation-template)
2. [Tìm hiểu thêm về CloudFormation](#2-tìm-hiểu-thêm-về-cloudformation)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Networking Flexible Cost Allocation (FCA) được tích hợp với AWS CloudFormation (CloudFormation), dịch vụ giúp bạn mô hình hóa và thiết lập tài nguyên AWS để tốn ít thời gian hơn cho việc tạo và quản lý tài nguyên và hạ tầng. Bạn tạo một template mô tả các FCA policy và association mong muốn, và CloudFormation cấp phát và cấu hình các tài nguyên đó giúp bạn.

---

<a id="networking-flex-cost-allocation-cfn-templates"></a>

## 1. FCA và CloudFormation template

**📘 Theo docs AWS**

FCA cung cấp các loại tài nguyên CloudFormation sau:

- `AWS::EC2::FcaPolicy` – Tạo một Networking Flexible Cost Allocation policy.
- `AWS::EC2::FcaPolicyAssociation` – Liên kết policy với một tài nguyên, hoặc với phạm vi tài khoản, VPC hoặc subnet.

Để biết thuộc tính, giá trị trả về và cú pháp của từng loại tài nguyên, xem [Amazon EC2 resource type reference](https://docs.aws.amazon.com/AWSCloudFormation/latest/TemplateReference/AWS_EC2.html) trong *AWS CloudFormation User Guide*.

Để tạo association, IAM principal triển khai stack cũng cần quyền mô tả tài nguyên được liên kết, ví dụ `ec2:DescribeNatGateways` cho NAT gateway.

Để xem các ví dụ hoàn chỉnh tạo policy bằng CloudFormation cùng với console và AWS CLI, xem các chủ đề use case sau:

- [Allocate EC2 instance data transfer](08-04-04-networking-flex-cost-allocation-ec2.md)
- [Allocate NAT gateway costs](08-04-05-networking-flex-cost-allocation-natgw.md)
- [Allocate VPC peering data transfer](08-04-06-networking-flex-cost-allocation-pcx.md)

---

<a id="networking-flex-cost-allocation-cfn-learn-more"></a>

## 2. Tìm hiểu thêm về CloudFormation

**📘 Theo docs AWS**

Để tìm hiểu thêm về CloudFormation, xem các tài nguyên sau:

- [AWS CloudFormation](https://aws.amazon.com/cloudformation/)
- [AWS CloudFormation User Guide](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/Welcome.html)
- [AWS CloudFormation command line interface User Guide](https://docs.aws.amazon.com/cloudformation-cli/latest/userguide/what-is-cloudformation-cli.html)

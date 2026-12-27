# Allocate VPC peering data transfer

> Nguồn: **Amazon VPC User Guide — Allocate VPC peering data transfer**
> <https://docs.aws.amazon.com/vpc/latest/userguide/networking-flex-cost-allocation-pcx.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Ví dụ – Phân bổ dữ liệu truyền theo peering connection](#1-ví-dụ--phân-bổ-dữ-liệu-truyền-theo-peering-connection)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Khi bạn liên kết một Networking Flexible Cost Allocation (FCA) policy với một VPC peering connection, phí truyền dữ liệu của traffic qua kết nối được liệt kê ở độ chi tiết bạn chọn trong policy. Nếu không có policy, các khoản phí hiển thị thành một khoản duy nhất.

Loại tài nguyên của các policy này là `pcx`.

Các quy tắc sau áp dụng cho VPC peering policy:

- Bạn có thể phân bổ dimension `data-transfer`. VPC peering connection không có phí xử lý dữ liệu.
- Các độ chi tiết báo cáo được hỗ trợ là `eni`, `ec2`, `subnet`, `vpc`, `account`, `peering-id` và `cidr`. Độ chi tiết `peering-id` gắn nhãn mức sử dụng bằng peering connection, và chỉ có cho VPC peering connection.
- Việc phân bổ áp dụng cho các peering connection giữa các VPC trong cùng Region.
- Bạn chỉ có thể liên kết một VPC peering connection với policy từ tài khoản requester, là tài khoản sở hữu VPC đã yêu cầu peering connection. Nếu bạn chỉ sở hữu accepter VPC, request thất bại với lỗi `UnauthorizedOperation`. Hãy cấu hình FCA cho kết nối từ tài khoản requester.
- Nếu peer VPC nằm trong tài khoản khác, bạn có thể không thấy được các tài nguyên của peer. Khi đó, mức sử dụng bạn chỉ định ở độ chi tiết `subnet`, `ec2` hoặc `eni` được gắn nhãn bằng peering connection.
- Để gắn nhãn mức sử dụng theo dải CIDR, xem [Label usage by CIDR range](08-04-05-networking-flex-cost-allocation-natgw.md#networking-flex-cost-allocation-natgw-cidr). Với peering connection, `PrefixesType` là `source-prefixes` khớp với địa chỉ IP của peer, và `destination-prefixes` khớp với địa chỉ IP của tài nguyên cục bộ.

---

<a id="networking-flex-cost-allocation-pcx-example"></a>

## 1. Ví dụ – Phân bổ dữ liệu truyền theo peering connection

**📘 Theo docs AWS**

Trong ví dụ sau, VPC của bạn có peering connection với hai VPC khác. Bạn muốn biết mỗi peering connection chiếm bao nhiêu dữ liệu truyền.

![VPC A (đã liên kết policy) kết nối tới VPC B qua pcx-00abc và VPC C qua pcx-00def trong cùng Region.](https://docs.aws.amazon.com/vpc/latest/userguide/images/fca-usecase-pcx.png)

Bạn tạo policy sau và liên kết nó với VPC của mình, bằng Amazon VPC console, AWS CLI hoặc AWS CloudFormation. Policy phân bổ dữ liệu truyền theo peering connection, và áp dụng cho mọi peering connection trong VPC.

**AWS Management Console**

**Tạo policy trong console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Networking flexible cost allocation policies**.
1. Chọn **Create policy**.
1. Với **Resource type**, chọn **VPC peering connections**.
1. Với **Dimensions**, chọn **Data transfer**.
1. Với **Reporting granularity**, chọn **Peering connection**.
1. Chọn **Next**, và với **VPC scopes**, chọn VPC của bạn.
1. Chọn **Next**, xem lại policy, rồi chọn **Create policy**.

**AWS CLI**

Tạo policy, rồi liên kết nó với mọi peering connection trong VPC.

```
aws ec2 create-networking-flex-cost-allocation-policy \
    --network-resource-type pcx \
    --pcx-fca-policy-document '{"ReportingGranularity":["peering-id"],"Dimensions":["data-transfer"]}' \
    --show-back-enabled \
    --description "Allocate VPC peering costs by peering connection"
```

```
aws ec2 associate-networking-flex-cost-allocation-policy \
    --fca-policy-id fcap-0123456789abcdef0 \
    --network-resource-scope 'ResourceType=vpc,ResourceIds=[vpc-1a2b3c4d5e6f7a8b9]'
```

**CloudFormation**

Template sau tạo policy và liên kết nó với VPC.

```yaml
AWSTemplateFormatVersion: '2010-09-09'
Description: FCA policy that allocates VPC peering data transfer by peering connection
Parameters:
  VpcId:
    Type: AWS::EC2::VPC::Id
    Description: The VPC whose peering connections to allocate costs for
Resources:
  PcxFcaPolicy:
    Type: AWS::EC2::FcaPolicy
    Properties:
      NetworkResourceType: pcx
      PcxFcaPolicyDocument:
        ReportingGranularity:
          - peering-id
        Dimensions:
          - data-transfer
      ShowBackEnabled: true
      Description: Allocate VPC peering costs by peering connection
  PcxFcaPolicyAssociation:
    Type: AWS::EC2::FcaPolicyAssociation
    Properties:
      FcaPolicyId: !GetAtt PcxFcaPolicy.FcaPolicyId
      NetworkResourceId: !Ref VpcId
      NetworkResourceScopeType: vpc
```

Sau khi policy có hiệu lực và bạn bật dữ liệu trong Cost and Usage Report, dữ liệu truyền từ một instance trong VPC của bạn được liệt kê theo peering connection, và mỗi line item cũng hiển thị tài khoản sở hữu peer VPC, như trong bảng sau. Line item đầu tiên là dòng tổng của instance. Nếu không có policy, báo cáo của bạn chỉ hiển thị dòng này. Để liệt kê theo tài khoản của peer, dùng độ chi tiết `account`. Các giá trị trong bảng là ví dụ.

| Tài nguyên dùng chung | Phân bổ cho | Tài khoản sở hữu | Dữ liệu truyền |
| --- | --- | --- | --- |
| i-0aaa | Không áp dụng | Không áp dụng | 50 GB |
| i-0aaa | pcx-00abc | 222222222222 | 30 GB |
| i-0aaa | pcx-00def | 333333333333 | 20 GB |

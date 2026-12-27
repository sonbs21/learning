# Allocate EC2 instance data transfer

> Nguồn: **Amazon VPC User Guide — Allocate EC2 instance data transfer**
> <https://docs.aws.amazon.com/vpc/latest/userguide/networking-flex-cost-allocation-ec2.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Ví dụ – Phân bổ dữ liệu truyền theo peer instance](#1-ví-dụ--phân-bổ-dữ-liệu-truyền-theo-peer-instance)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Khi bạn liên kết một Networking Flexible Cost Allocation (FCA) policy với một Amazon EC2 instance, phí truyền dữ liệu của traffic giữa instance đó và một peer instance kết nối trực tiếp trong cùng VPC được liệt kê theo peer instance đã tạo ra mức sử dụng, ở độ chi tiết bạn chọn trong policy. Nếu không có policy, các khoản phí chỉ hiển thị cho instance đó.

Loại tài nguyên của các policy này là `ec2`.

Các quy tắc sau áp dụng cho Amazon EC2 instance policy:

- Bạn có thể phân bổ dimension `data-transfer`. Amazon EC2 instance không có phí xử lý dữ liệu.
- Các độ chi tiết báo cáo được hỗ trợ là `eni`, `ec2`, `subnet`, `vpc`, `account` và `cidr`.
- Việc phân bổ áp dụng cho traffic giữa hai instance kết nối trực tiếp trong cùng VPC. Nếu có một thiết bị như transit gateway, load balancer, firewall hoặc NAT gateway nằm giữa hai instance, traffic không được phân bổ. Để phân bổ dữ liệu truyền giữa các instance ở những VPC khác nhau qua VPC peering connection, dùng policy `pcx`. Để biết thêm thông tin, xem [Allocate VPC peering data transfer](08-04-06-networking-flex-cost-allocation-pcx.md).
- Việc phân bổ không áp dụng cho traffic đi ra internet. Để phân bổ chi phí của traffic đi ra internet qua NAT gateway, xem [Allocate NAT gateway costs](08-04-05-networking-flex-cost-allocation-natgw.md).
- Nếu không xác định được tài nguyên tạo ra mức sử dụng của một luồng, mức sử dụng của luồng đó được tính phí như bình thường.

---

<a id="networking-flex-cost-allocation-ec2-example"></a>

## 1. Ví dụ – Phân bổ dữ liệu truyền theo peer instance

**📘 Theo docs AWS**

Trong ví dụ sau, instance A nằm trong một Availability Zone của VPC. Nó trao đổi dữ liệu với instance B và instance C, nằm ở một Availability Zone khác của cùng VPC. Truyền dữ liệu giữa các Availability Zone bị tính phí. Bạn muốn biết mỗi peer instance chiếm bao nhiêu trong phí truyền dữ liệu của instance A.

![Instance A (đã liên kết policy) trao đổi dữ liệu với instance B và C ở Availability Zone khác.](https://docs.aws.amazon.com/vpc/latest/userguide/images/fca-usecase-ec2.png)

Bạn tạo policy sau và liên kết nó với instance A, bằng Amazon VPC console, AWS CLI hoặc AWS CloudFormation. Policy phân bổ dữ liệu truyền ở độ chi tiết Amazon EC2 instance.

**AWS Management Console**

**Tạo policy trong console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Networking flexible cost allocation policies**.
1. Chọn **Create policy**.
1. Với **Resource type**, chọn **EC2 instance**.
1. Với **Dimensions**, chọn **Data transfer**.
1. Với **Reporting granularity**, chọn **EC2 instance**.
1. Chọn **Next**, chọn instance A, rồi chọn **Next**.
1. Xem lại policy, rồi chọn **Create policy**.

**AWS CLI**

Tạo policy, rồi liên kết nó với instance A.

```
aws ec2 create-networking-flex-cost-allocation-policy \
    --network-resource-type ec2 \
    --instance-fca-policy-document '{"ReportingGranularity":["ec2"],"Dimensions":["data-transfer"]}' \
    --show-back-enabled \
    --description "Allocate instance A data transfer by peer instance"
```

```
aws ec2 associate-networking-flex-cost-allocation-policy \
    --fca-policy-id fcap-0123456789abcdef0 \
    --network-resource-ids i-0aaa1111bbbb2222c
```

**CloudFormation**

Template sau tạo policy và liên kết nó với instance A.

```yaml
AWSTemplateFormatVersion: '2010-09-09'
Description: FCA policy that allocates instance data transfer by peer instance
Parameters:
  InstanceId:
    Type: AWS::EC2::Instance::Id
    Description: The ID of the instance to allocate data transfer for
Resources:
  InstanceFcaPolicy:
    Type: AWS::EC2::FcaPolicy
    Properties:
      NetworkResourceType: ec2
      InstanceFcaPolicyDocument:
        ReportingGranularity:
          - ec2
        Dimensions:
          - data-transfer
      ShowBackEnabled: true
      Description: Allocate instance A data transfer by peer instance
  InstanceFcaPolicyAssociation:
    Type: AWS::EC2::FcaPolicyAssociation
    Properties:
      FcaPolicyId: !GetAtt InstanceFcaPolicy.FcaPolicyId
      NetworkResourceId: !Ref InstanceId
```

Sau khi policy có hiệu lực và bạn bật dữ liệu trong Cost and Usage Report, dữ liệu truyền của instance A được liệt kê theo peer instance, như trong bảng sau. Line item đầu tiên là dòng tổng của instance A. Nếu không có policy, báo cáo của bạn chỉ hiển thị dòng này. Các giá trị trong bảng là ví dụ.

| Tài nguyên dùng chung | Phân bổ cho | Tài khoản sở hữu | Dữ liệu truyền |
| --- | --- | --- | --- |
| i-0aaa (instance A) | Không áp dụng | Không áp dụng | 100 GB |
| i-0aaa (instance A) | i-0bbb (instance B) | 111111111111 | 60 GB |
| i-0aaa (instance A) | i-0ccc (instance C) | 111111111111 | 40 GB |

# Allocate NAT gateway costs

> Nguồn: **Amazon VPC User Guide — Allocate NAT gateway costs**
> <https://docs.aws.amazon.com/vpc/latest/userguide/networking-flex-cost-allocation-natgw.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Gắn nhãn mức sử dụng theo dải CIDR](#1-gắn-nhãn-mức-sử-dụng-theo-dải-cidr)
2. [Ví dụ](#2-ví-dụ)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Khi bạn liên kết một Networking Flexible Cost Allocation (FCA) policy với NAT gateway, các khoản phí NAT gateway được liệt kê theo tài nguyên đã tạo ra mức sử dụng, ở độ chi tiết bạn chọn trong policy. Nếu không có policy, mọi khoản phí hiển thị thành một khoản duy nhất cho NAT gateway.

Loại tài nguyên của các policy này là `natgw`. Policy áp dụng cho cả zonal và regional NAT gateway.

Các quy tắc sau áp dụng cho NAT gateway policy:

- Bạn có thể phân bổ dimension `data-transfer`, dimension `data-processing`, hoặc cả hai.
- Các độ chi tiết báo cáo được hỗ trợ là `eni`, `ec2`, `subnet`, `vpc`, `account` và `cidr`.
- Việc phân bổ áp dụng cho traffic mà NAT gateway gửi ra internet qua internet gateway, hoặc qua gateway VPC endpoint tới Amazon S3 hoặc Amazon DynamoDB. Nếu NAT gateway gửi traffic tiếp tới virtual private gateway, transit gateway, VPC khác hoặc peering connection, traffic đó không được phân bổ.
- Nếu các VPC khác tới NAT gateway qua transit gateway để truy cập internet, FCA phân bổ traffic đó và liệt kê theo VPC và tài khoản đã tạo ra nó, kể cả khi policy chỉ định độ chi tiết cụ thể hơn như `subnet`, `ec2` hoặc `eni`. Đây là chủ đích thiết kế, giúp chi tiết ở mức tài nguyên không bị lộ qua transit gateway.
- Nếu không xác định được tài nguyên tạo ra mức sử dụng của một luồng, mức sử dụng của luồng đó được tính phí như bình thường.
- FCA đo NAT gateway traffic trước khi network ACL của subnet có thể từ chối nó. Nếu subnet của NAT gateway không có network ACL nào từ chối outbound traffic của bên gửi, hóa đơn của bạn không đổi, vì FCA chỉ liệt kê lại mức sử dụng hiện có. Nếu có network ACL như vậy từ chối traffic đó, FCA tính cả traffic bị từ chối vào mức sử dụng được phân bổ, và phí truyền dữ liệu và xử lý dữ liệu của NAT gateway có thể cao hơn so với khi không có policy. Để tránh điều này, hãy từ chối traffic ngay tại nguồn bằng quy tắc security group.

**💡 Giải thích thêm**

- Gạch đầu dòng cuối là **ngoại lệ** của câu "FCA không thay đổi hóa đơn": nếu bạn dùng network ACL trên subnet của NAT gateway để chặn outbound traffic, bật FCA **có thể làm tăng phí**. Hãy kiểm tra điểm này trước khi bật.

---

<a id="networking-flex-cost-allocation-natgw-cidr"></a>

## 1. Gắn nhãn mức sử dụng theo dải CIDR

**📘 Theo docs AWS**

Bạn có thể dùng độ chi tiết `cidr` để gắn nhãn mức sử dụng theo một dải địa chỉ IP do bạn định nghĩa, thay vì theo tài nguyên AWS. Trong `CidrRangeSpecifications`, đặt `PrefixesType` thành một trong các giá trị sau, và cung cấp các dải và nhãn trong `Prefixes`.

- `source-prefixes` – Gắn nhãn mức sử dụng theo địa chỉ IP của tài nguyên gửi traffic qua NAT gateway.
- `destination-prefixes` – Gắn nhãn mức sử dụng theo địa chỉ IP đích của traffic.

`Prefixes` chứa từ 1 đến 100 mục. Mỗi mục có một `CidrRange` và một `CidrLabel`. Các quy tắc sau được áp dụng.

- `CidrRange` là một CIDR block, ví dụ `10.0.1.0/24`. Bạn phải chỉ định địa chỉ mạng của dải, với mọi host bit bằng không.
- `CidrLabel` dài 1–64 ký tự. Nó phải bắt đầu bằng chữ cái hoặc chữ số, và có thể chứa chữ cái, chữ số, dấu gạch nối và dấu gạch dưới.
- Nếu các dải chồng lấn, mức sử dụng được gắn nhãn của dải cụ thể nhất chứa địa chỉ đó. Ví dụ, nếu bạn chỉ định `10.0.0.0/8` và `10.0.1.0/24`, địa chỉ `10.0.1.5` được gắn nhãn của `10.0.1.0/24`.
- Nếu nhiều mục chỉ định cùng một dải, mục đầu tiên được dùng.
- Traffic không khớp dải nào được tính phí như bình thường.

---

<a id="networking-flex-cost-allocation-natgw-examples"></a>

## 2. Ví dụ

**📘 Theo docs AWS**

Các ví dụ sau cho thấy những cách phổ biến để phân bổ chi phí NAT gateway.

<a id="networking-flex-cost-allocation-natgw-example-team"></a>

### 2.1. Ví dụ – Gắn nhãn chi phí NAT gateway theo đội

Trong ví dụ sau, một NAT gateway trong networking account được hai đội dùng chung. Mỗi đội dùng dải subnet riêng. Bạn muốn phí NAT gateway được gán cho từng đội.

![Hai private subnet của team-a và team-b dùng chung một NAT gateway trong public subnet.](https://docs.aws.amazon.com/vpc/latest/userguide/images/fca-usecase-natgw.png)

Bạn tạo policy sau và liên kết nó với NAT gateway, bằng Amazon VPC console, AWS CLI hoặc AWS CloudFormation. Policy phân bổ cả hai dimension và gắn nhãn mức sử dụng theo dải nguồn.

**AWS Management Console**

**Tạo policy trong console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Networking flexible cost allocation policies**.
1. Chọn **Create policy**.
1. Với **Resource type**, chọn **NAT gateways**.
1. Với **Dimensions**, chọn **Data transfer** và **Data processing**.
1. Với **Reporting granularity**, chọn **CIDR**. Với **Prefixes type**, chọn **Source prefixes**, rồi thêm `10.0.0.0/24` với nhãn `team-a` và `10.0.1.0/24` với nhãn `team-b`.
1. Chọn **Next**, chọn NAT gateway, rồi chọn **Next**.
1. Xem lại policy, rồi chọn **Create policy**.

**AWS CLI**

Tạo một file tên `nat-policy-document.json` chứa policy document.

```json
{
  "ReportingGranularity": ["cidr"],
  "Dimensions": ["data-transfer", "data-processing"],
  "CidrRangeSpecifications": {
    "PrefixesType": "source-prefixes",
    "Prefixes": [
      { "CidrRange": "10.0.0.0/24", "CidrLabel": "team-a" },
      { "CidrRange": "10.0.1.0/24", "CidrLabel": "team-b" }
    ]
  }
}
```

Tạo policy, rồi liên kết nó với NAT gateway.

```
aws ec2 create-networking-flex-cost-allocation-policy \
    --network-resource-type natgw \
    --nat-fca-policy-document file://nat-policy-document.json \
    --show-back-enabled \
    --description "Allocate shared NAT gateway costs by team"
```

```
aws ec2 associate-networking-flex-cost-allocation-policy \
    --fca-policy-id fcap-0123456789abcdef0 \
    --network-resource-ids nat-0123456789abcdef0
```

**CloudFormation**

Template sau tạo policy và liên kết nó với NAT gateway.

```yaml
AWSTemplateFormatVersion: '2010-09-09'
Description: FCA policy that labels NAT gateway costs by team CIDR range
Parameters:
  NatGatewayId:
    Type: String
    Description: The ID of the NAT gateway to allocate costs for
Resources:
  NatFcaPolicy:
    Type: AWS::EC2::FcaPolicy
    Properties:
      NetworkResourceType: natgw
      NatFcaPolicyDocument:
        ReportingGranularity:
          - cidr
        Dimensions:
          - data-transfer
          - data-processing
        CidrRangeSpecifications:
          PrefixesType: source-prefixes
          Prefixes:
            - CidrRange: 10.0.0.0/24
              CidrLabel: team-a
            - CidrRange: 10.0.1.0/24
              CidrLabel: team-b
      ShowBackEnabled: true
      Description: Allocate shared NAT gateway costs by team
  NatFcaPolicyAssociation:
    Type: AWS::EC2::FcaPolicyAssociation
    Properties:
      FcaPolicyId: !GetAtt NatFcaPolicy.FcaPolicyId
      NetworkResourceId: !Ref NatGatewayId
```

Sau khi policy có hiệu lực và bạn bật dữ liệu trong Cost and Usage Report, việc xử lý dữ liệu của NAT gateway được liệt kê theo đội, như trong bảng sau. Line item đầu tiên là dòng tổng của NAT gateway. Nếu không có policy, báo cáo của bạn chỉ hiển thị dòng này. Các giá trị trong bảng là ví dụ.

| Tài nguyên dùng chung | Phân bổ cho | Tài khoản sở hữu | Dữ liệu xử lý |
| --- | --- | --- | --- |
| arn:aws:ec2:aa-example-1:111111111111:natgateway/nat-0abc | Không áp dụng | Không áp dụng | 500 GB |
| arn:aws:ec2:aa-example-1:111111111111:natgateway/nat-0abc | team-a | 111111111111 | 320 GB |
| arn:aws:ec2:aa-example-1:111111111111:natgateway/nat-0abc | team-b | 111111111111 | 180 GB |

<a id="networking-flex-cost-allocation-natgw-example-spoke"></a>

### 2.2. Ví dụ – Phân bổ một NAT gateway tập trung cho các spoke VPC

Trong ví dụ sau, một networking account chạy một NAT gateway trong một egress VPC trung tâm. Các spoke VPC ở những tài khoản khác gửi internet traffic tới egress VPC qua transit gateway. Nếu không có policy, networking account thấy một khoản phí NAT gateway cho tất cả các spoke VPC. Bạn muốn phí NAT gateway được gán cho từng spoke VPC.

![Hai spoke VPC gửi internet traffic qua transit gateway tới NAT gateway trong egress VPC của networking account.](https://docs.aws.amazon.com/vpc/latest/userguide/images/fca-usecase-natgw-tgw.png)

Trong networking account, bạn tạo policy sau và liên kết nó với NAT gateway, bằng Amazon VPC console, AWS CLI hoặc AWS CloudFormation. Policy phân bổ cả hai dimension ở độ chi tiết VPC.

**AWS Management Console**

**Tạo policy trong console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Networking flexible cost allocation policies**.
1. Chọn **Create policy**.
1. Với **Resource type**, chọn **NAT gateways**.
1. Với **Dimensions**, chọn **Data transfer** và **Data processing**.
1. Với **Reporting granularity**, chọn **VPC**.
1. Chọn **Next**, chọn NAT gateway trong networking account, rồi chọn **Next**.
1. Xem lại policy, rồi chọn **Create policy**.

**AWS CLI**

Tạo policy, rồi liên kết nó với NAT gateway trong networking account.

```
aws ec2 create-networking-flex-cost-allocation-policy \
    --network-resource-type natgw \
    --nat-fca-policy-document '{"ReportingGranularity":["vpc"],"Dimensions":["data-transfer","data-processing"]}' \
    --show-back-enabled \
    --description "Allocate centralized NAT gateway costs by spoke VPC"
```

```
aws ec2 associate-networking-flex-cost-allocation-policy \
    --fca-policy-id fcap-0123456789abcdef0 \
    --network-resource-ids nat-0123456789abcdef0
```

**CloudFormation**

Template sau tạo policy và liên kết nó với NAT gateway.

```yaml
AWSTemplateFormatVersion: '2010-09-09'
Description: FCA policy that allocates a centralized NAT gateway to spoke VPCs
Parameters:
  NatGatewayId:
    Type: String
    Description: The ID of the central NAT gateway to allocate costs for
Resources:
  NatFcaPolicy:
    Type: AWS::EC2::FcaPolicy
    Properties:
      NetworkResourceType: natgw
      NatFcaPolicyDocument:
        ReportingGranularity:
          - vpc
        Dimensions:
          - data-transfer
          - data-processing
      ShowBackEnabled: true
      Description: Allocate centralized NAT gateway costs by spoke VPC
  NatFcaPolicyAssociation:
    Type: AWS::EC2::FcaPolicyAssociation
    Properties:
      FcaPolicyId: !GetAtt NatFcaPolicy.FcaPolicyId
      NetworkResourceId: !Ref NatGatewayId
```

Sau khi policy có hiệu lực, việc xử lý dữ liệu của NAT gateway được liệt kê theo spoke VPC, và mỗi line item cũng hiển thị tài khoản sở hữu VPC, như trong bảng sau. Line item đầu tiên là dòng tổng của NAT gateway. Nếu không có policy, báo cáo của networking account chỉ hiển thị dòng này. Các giá trị trong bảng là ví dụ.

| Tài nguyên dùng chung | Phân bổ cho | Tài khoản sở hữu | Dữ liệu xử lý |
| --- | --- | --- | --- |
| arn:aws:ec2:aa-example-1:333333333333:natgateway/nat-0abc | Không áp dụng | Không áp dụng | 500 GB |
| arn:aws:ec2:aa-example-1:333333333333:natgateway/nat-0abc | vpc-0aaa | 111111111111 | 300 GB |
| arn:aws:ec2:aa-example-1:333333333333:natgateway/nat-0abc | vpc-0bbb | 222222222222 | 200 GB |

Các điểm cần cân nhắc sau áp dụng khi NAT gateway được chia sẻ qua transit gateway.

- Mức sử dụng từ các spoke VPC chỉ được liệt kê theo VPC và tài khoản. Nếu policy chỉ định độ chi tiết `subnet`, `ec2` hoặc `eni`, mức sử dụng từ một spoke VPC được liệt kê theo VPC. Để liệt kê theo tài khoản thay vì theo VPC, dùng độ chi tiết `account`.
- Policy chỉ phân bổ phí NAT gateway. Phí transit gateway, chẳng hạn phí xử lý dữ liệu của transit gateway, không được policy này phân bổ.
- Bạn liên kết policy với NAT gateway trong networking account. Bạn không liên kết nó với các spoke VPC hay transit gateway.

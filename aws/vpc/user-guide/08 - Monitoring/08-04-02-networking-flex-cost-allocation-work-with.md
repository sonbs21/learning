# Working with Networking Flexible Cost Allocation

> Nguồn: **Amazon VPC User Guide — Working with Networking Flexible Cost Allocation**
> <https://docs.aws.amazon.com/vpc/latest/userguide/networking-flex-cost-allocation-work-with.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Kiểm soát việc sử dụng Networking Flexible Cost Allocation bằng IAM](#1-kiểm-soát-việc-sử-dụng-networking-flexible-cost-allocation-bằng-iam)
2. [Tạo policy và liên kết tài nguyên](#2-tạo-policy-và-liên-kết-tài-nguyên)
3. [Bật dữ liệu trong Cost and Usage Report](#3-bật-dữ-liệu-trong-cost-and-usage-report)
4. [Cập nhật policy](#4-cập-nhật-policy)
5. [Dừng phân bổ chi phí](#5-dừng-phân-bổ-chi-phí)
6. [Tổng quan dòng lệnh](#6-tổng-quan-dòng-lệnh)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Hoàn thành các tác vụ sau để thiết lập FCA.

---

<a id="networking-flex-cost-allocation-iam"></a>

## 1. Kiểm soát việc sử dụng Networking Flexible Cost Allocation bằng IAM

**📘 Theo docs AWS**

Mặc định, user không có quyền làm việc với FCA. Bạn có thể tạo một IAM role có gắn policy cấp quyền cho user tạo, mô tả, sửa, liên kết, hủy liên kết và xóa policy. Để biết thêm thông tin, xem [Identity and access management for Amazon VPC](../09%20-%20Security/09-03-00-security-iam.md).

Để liên kết policy với một tài nguyên, bạn cũng cần quyền mô tả tài nguyên đó, chẳng hạn `ec2:DescribeNatGateways` cho NAT gateway, `ec2:DescribeInstances` cho instance, `ec2:DescribeVpcPeeringConnections` cho peering connection, và `ec2:DescribeVpcs` hoặc `ec2:DescribeSubnets` cho phạm vi VPC hoặc subnet.

Để xem các policy ví dụ, xem [Networking Flexible Cost Allocation IAM permission examples](08-04-03-networking-flex-cost-allocation-iam-examples.md).

---

<a id="networking-flex-cost-allocation-create"></a>

## 2. Tạo policy và liên kết tài nguyên

**📘 Theo docs AWS**

Dùng quy trình sau để tạo policy và liên kết nó với các tài nguyên. Để biết giá trị cần chỉ định cho từng loại tài nguyên, xem trang của loại tài nguyên đó.

> **Quan trọng**
>
> Việc tạo và liên kết policy thay đổi cách mức sử dụng được liệt kê chi tiết trong báo cáo. Một policy cấu hình sai có thể hiển thị mức sử dụng với nhãn hoặc tài khoản sai, nhưng không bao giờ chuyển chi phí giữa các tài khoản.

**AWS Management Console**

**Tạo policy và liên kết tài nguyên**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Networking flexible cost allocation policies**.
1. Chọn **Create policy**.
1. Với **Resource type**, chọn loại tài nguyên.
1. (Tùy chọn) Với **Description**, nhập mô tả cho policy.
1. Với **Dimensions**, chọn các khoản phí cần phân bổ.
1. Với **Reporting granularity**, chọn độ chi tiết. Nếu chọn **CIDR**, thêm các dải CIDR và nhãn.
1. **Showback** mặc định được bật. Để tạo policy mà chưa phân bổ mức sử dụng, tắt **Showback**.
1. Chọn **Next**.
1. Để liên kết policy với các tài nguyên cụ thể, chọn các tài nguyên đó. Để liên kết policy với mọi tài nguyên của loại tài nguyên này trong một tài khoản, VPC hoặc subnet, chọn phạm vi.
1. Chọn **Next**, xem lại policy, rồi chọn **Create policy**.

**AWS CLI**

**Tạo policy và liên kết tài nguyên**

1. Tạo một file tên `policy-document.json` chứa policy document. Ví dụ sau phân bổ cả hai dimension của NAT gateway và gắn nhãn mức sử dụng theo dải nguồn.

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

1. Tạo policy bằng lệnh `create-networking-flex-cost-allocation-policy`.

   ```
   aws ec2 create-networking-flex-cost-allocation-policy \
       --network-resource-type natgw \
       --nat-fca-policy-document file://policy-document.json \
       --show-back-enabled \
       --description "Allocate shared NAT gateway costs by team" \
       --tag-specifications 'ResourceType=fca-policy,Tags=[{Key=Name,Value=shared-nat-by-team}]'
   ```

   Lệnh dùng các tham số sau:
   - `--network-resource-type` – Loại tài nguyên cần phân bổ chi phí: `natgw`, `ec2` hoặc `pcx`.
   - `--nat-fca-policy-document` – Đường dẫn tới policy document. Dùng `--instance-fca-policy-document` hoặc `--pcx-fca-policy-document` cho các loại tài nguyên khác.
   - `--show-back-enabled` – Bật việc phân bổ cho policy. Dùng `--show-back-disabled` để tạo policy mà chưa phân bổ mức sử dụng.
   - `--description` – Mô tả tùy chọn cho policy.
   - `--tag-specifications` – Các tag tùy chọn áp dụng cho policy.

   Sau đây là output ví dụ.

   ```
   {
       "FcaPolicyId": "fcap-0123456789abcdef0",
       "FcaPolicyArn": "arn:aws:ec2:aa-example-1:111122223333:fca-policy/fcap-0123456789abcdef0",
       "CreatedAt": "2025-11-20T14:01:00.000Z",
       "ExpectedEffectiveAt": "2025-11-20T16:00:00.000Z"
   }
   ```

1. Liên kết policy với các tài nguyên bằng lệnh `associate-networking-flex-cost-allocation-policy`. Đảm bảo bạn sở hữu và mô tả được mọi tài nguyên trước khi liên kết. Nếu bạn không sở hữu một tài nguyên, hoặc không có quyền mô tả nó, toàn bộ request thất bại với lỗi `UnauthorizedOperation` và không liên kết gì cả. Để liên kết các tài nguyên cụ thể, dùng `--network-resource-ids`.

   ```
   aws ec2 associate-networking-flex-cost-allocation-policy \
       --fca-policy-id fcap-0123456789abcdef0 \
       --network-resource-ids nat-0123456789abcdef0 nat-0fedcba9876543210
   ```

   Để liên kết mọi tài nguyên của loại tài nguyên này trong một tài khoản, VPC hoặc subnet, dùng `--network-resource-scope` thay thế. Bạn có thể chỉ định tổng cộng tối đa 20 ID tài nguyên, tài khoản, VPC và subnet trong một request. Ví dụ sau liên kết mọi NAT gateway trong hai VPC.

   ```
   aws ec2 associate-networking-flex-cost-allocation-policy \
       --fca-policy-id fcap-0123456789abcdef0 \
       --network-resource-scope 'ResourceType=vpc,ResourceIds=[vpc-1a2b3c4d5e6f7a8b9,vpc-9b8a7f6e5d4c3b2a1]'
   ```

   Mỗi association có thời điểm hiệu lực dự kiến riêng. Nếu một tài nguyên đã liên kết với một policy, output liệt kê nó trong `FcaPolicyAssociationFailures`, và các tài nguyên khác vẫn được liên kết.
1. Xem các association của policy bằng lệnh `describe-networking-flex-cost-allocation-policy-associations`.

   ```
   aws ec2 describe-networking-flex-cost-allocation-policy-associations \
       --filters Name=fca-policy-id,Values=fcap-0123456789abcdef0
   ```

   Để xem association của một tài nguyên cụ thể, dùng filter `resource-id`.

   ```
   aws ec2 describe-networking-flex-cost-allocation-policy-associations \
       --filters Name=resource-id,Values=nat-0123456789abcdef0
   ```

**CloudFormation**

Template sau tạo một NAT gateway policy và liên kết nó với NAT gateway bạn chỉ định. Để xem tham chiếu tài nguyên và thêm ví dụ, xem [Create Networking Flexible Cost Allocation resources with AWS CloudFormation](08-04-09-networking-flex-cost-allocation-cfn.md).

```yaml
AWSTemplateFormatVersion: '2010-09-09'
Description: Networking Flexible Cost Allocation policy for a NAT gateway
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
          - vpc
        Dimensions:
          - data-transfer
          - data-processing
      ShowBackEnabled: true
      Description: Allocate shared NAT gateway costs by VPC
  NatFcaPolicyAssociation:
    Type: AWS::EC2::FcaPolicyAssociation
    Properties:
      FcaPolicyId: !GetAtt NatFcaPolicy.FcaPolicyId
      NetworkResourceId: !Ref NatGatewayId
```

---

<a id="networking-flex-cost-allocation-turn-on"></a>

## 3. Bật dữ liệu trong Cost and Usage Report

**📘 Theo docs AWS**

Mức sử dụng chi tiết chỉ xuất hiện trong các Cost and Usage Report có split cost allocation data. Để thấy nó, bạn cần đủ các điều sau:

- Một FCA policy đang hoạt động, được liên kết với tài nguyên.
- Tùy chọn **Networking flexible cost allocation** được management account hoặc một tài khoản độc lập bật trong AWS Billing and Cost Management console.
- Một Cost and Usage Report có split cost allocation data.

Các báo cáo không có split cost allocation data không bị ảnh hưởng. Chúng tiếp tục hiển thị một line item duy nhất cho tài nguyên, kể cả khi có policy đang có hiệu lực. Chỉ management account hoặc tài khoản độc lập mới bật được tùy chọn **Networking flexible cost allocation**, giống như với Amazon ECS và Amazon EKS. Các line item được phân bổ xuất hiện trong báo cáo của tài khoản sở hữu tài nguyên dùng chung và trong báo cáo của management account. Báo cáo dùng một thiết lập split cost allocation data duy nhất, không chọn theo từng dịch vụ, nên bật nó sẽ đưa vào các dòng của mọi dịch vụ hỗ trợ split cost allocation data. Điều này áp dụng cho cả Cost and Usage Report cũ (legacy) và Cost and Usage Report 2.0 với Data Exports.

FCA dùng cùng các cột split cost allocation với Amazon ECS và Amazon EKS, và bạn bật nó ở cùng một chỗ.

Dùng quy trình sau để bật dữ liệu trong Cost and Usage Report.

**Bật Networking Flexible Cost Allocation trong Cost and Usage Report**

1. Mở AWS Billing and Cost Management console tại [https://console.aws.amazon.com/costmanagement/](https://console.aws.amazon.com/costmanagement/).
1. Trong navigation pane, chọn **Cost Management preferences**.
1. Trong phần **Split cost allocation data**, chọn **Networking flexible cost allocation**.
1. Chọn **Save preferences**.

Cost and Usage Report của bạn cũng phải có split cost allocation data. Để biết thêm thông tin, xem [Enabling split cost allocation data](https://docs.aws.amazon.com/cur/latest/userguide/enabling-split-cost-allocation-data.html) trong *AWS Data Exports User Guide*.

Để biết thêm về output, xem [Understand Networking Flexible Cost Allocation in your Cost and Usage Reports](08-04-10-networking-flex-cost-allocation-cur.md).

---

<a id="networking-flex-cost-allocation-update"></a>

## 4. Cập nhật policy

**📘 Theo docs AWS**

Khi bạn sửa một policy, một version mới của policy được tạo. Policy ID giữ nguyên, và một policy có thể có tối đa 100 version. Bạn không cần liên kết lại policy. Các association tự động dùng version mới nhất. Mỗi version có thời điểm hiệu lực dự kiến riêng, tính theo cùng cách như một association mới.

> **Quan trọng**
>
> Các association luôn dùng version mới nhất của policy, nên một version trung gian có thể bị bỏ qua. Ví dụ, nếu bạn tạo version 2 rồi tạo version 3 trước khi version 2 có hiệu lực, version 2 sẽ không bao giờ có hiệu lực. Cho đến khi version mới nhất có hiệu lực, policy được coi là chưa có hiệu lực, và traffic được tính phí như bình thường. Nếu bạn cần mỗi version đều có hiệu lực, hãy chờ version đó có hiệu lực trước khi tạo version tiếp theo.

**AWS Management Console**

**Sửa policy**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Networking flexible cost allocation policies**.
1. Chọn policy, rồi chọn **Actions**, **Modify policy**.
1. Thực hiện các thay đổi, rồi chọn **Save changes**. Để tạm dừng phân bổ mà không gỡ các association, tắt **Showback**.

Để xem các version trước của policy, chọn tab **Policy** trên trang chi tiết policy, rồi chọn một version. Mỗi line item được phân bổ trong Cost and Usage Report hiển thị policy ID và version của policy đã tạo ra nó, nên bạn có thể đối chiếu mức sử dụng trong quá khứ với version của policy có hiệu lực lúc đó.

**AWS CLI**

Cập nhật file policy document, rồi dùng lệnh `modify-networking-flex-cost-allocation-policy`.

```
aws ec2 modify-networking-flex-cost-allocation-policy \
    --fca-policy-id fcap-0123456789abcdef0 \
    --nat-fca-policy-document file://policy-document.json \
    --show-back-enabled \
    --description "Allocate shared NAT gateway costs by team, with team-c"
```

Lệnh dùng các tham số sau:

- `--fca-policy-id` – ID của policy cần cập nhật.
- `--nat-fca-policy-document` – Đường dẫn tới policy document đã cập nhật.
- `--show-back-enabled` – Tiếp tục phân bổ. Dùng `--show-back-disabled` để tạm dừng.
- `--description` – Mô tả tùy chọn cho policy.

Bạn không thể đổi loại tài nguyên của policy. Để tạm dừng phân bổ mà không gỡ các association, dùng `--show-back-disabled`. Để tiếp tục, dùng `--show-back-enabled`. Như mọi thay đổi khác, việc đổi showback tạo ra một version mới của policy, và thay đổi có hiệu lực sau thời điểm hiệu lực dự kiến của version mới.

Sau đây là output ví dụ. Output gồm số version mới và thời điểm hiệu lực dự kiến của nó.

```
{
    "FcaPolicyId": "fcap-0123456789abcdef0",
    "UpdatedAt": "2025-11-21T09:30:00.000Z",
    "Version": 2,
    "VersionExpectedEffectiveAt": "2025-11-21T11:00:00.000Z"
}
```

Để xem các version của policy, dùng lệnh `get-networking-flex-cost-allocation-policy-versions`. Để trả về mọi version, bỏ qua `--versions-to-include`. Ví dụ sau trả về version 2 và 3.

```
aws ec2 get-networking-flex-cost-allocation-policy-versions \
    --fca-policy-id fcap-0123456789abcdef0 \
    --versions-to-include 2 3
```

Để xem các policy của bạn và version hiện tại của chúng, dùng lệnh `describe-networking-flex-cost-allocation-policies`.

```
aws ec2 describe-networking-flex-cost-allocation-policies
```

---

<a id="networking-flex-cost-allocation-stop"></a>

## 5. Dừng phân bổ chi phí

**📘 Theo docs AWS**

Để dừng phân bổ chi phí cho một tài nguyên, hủy liên kết policy khỏi tài nguyên đó. Mức sử dụng trở lại được tính phí như bình thường với traffic được đo sau khi thay đổi có hiệu lực. Bạn không thể xóa policy đang có association. Hãy hủy liên kết policy khỏi mọi tài nguyên, rồi xóa nó.

**AWS Management Console**

**Hủy liên kết policy và xóa nó**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Networking flexible cost allocation policies**.
1. Chọn policy.
1. Ở tab **Associations**, chọn các association, rồi chọn **Disassociate**.
1. Chọn policy, rồi chọn **Actions**, **Delete policy**.
1. Khi được yêu cầu xác nhận, chọn **Delete**.

**AWS CLI**

**Hủy liên kết policy và xóa nó**

1. Tìm các association ID của policy.

   ```
   aws ec2 describe-networking-flex-cost-allocation-policy-associations \
       --filters Name=fca-policy-id,Values=fcap-0123456789abcdef0
   ```

1. Hủy liên kết policy bằng lệnh `disassociate-networking-flex-cost-allocation-policy`.

   ```
   aws ec2 disassociate-networking-flex-cost-allocation-policy \
       --fca-policy-association-ids fcapassoc-0123456789abcdef0 fcapassoc-0fedcba9876543210
   ```

   Output liệt kê các association đã được gỡ trong `FcaPolicyDisassociations`, và các association không gỡ được trong `FcaPolicyDisassociationFailures`.
1. Xóa policy bằng lệnh `delete-networking-flex-cost-allocation-policies`. Bạn có thể chỉ định tối đa 50 policy ID.

   ```
   aws ec2 delete-networking-flex-cost-allocation-policies \
       --fca-policy-ids fcap-0123456789abcdef0
   ```

   Output liệt kê các policy đã xóa trong `Successful`, và các policy không xóa được trong `Failed`. Policy vẫn còn association sẽ không bị xóa, và failure code của nó là `InvalidResourceState`.

---

<a id="networking-flex-cost-allocation-cli-overview"></a>

## 6. Tổng quan dòng lệnh

**📘 Theo docs AWS**

Bạn có thể thực hiện các tác vụ mô tả trên trang này bằng dòng lệnh.

**Tạo policy**

- `create-networking-flex-cost-allocation-policy` (AWS CLI)

**Liên kết và hủy liên kết tài nguyên**

- `associate-networking-flex-cost-allocation-policy` (AWS CLI)
- `disassociate-networking-flex-cost-allocation-policy` (AWS CLI)

**Mô tả policy, version và association**

- `describe-networking-flex-cost-allocation-policies` (AWS CLI)
- `get-networking-flex-cost-allocation-policy-versions` (AWS CLI)
- `describe-networking-flex-cost-allocation-policy-associations` (AWS CLI)

**Sửa policy**

- `modify-networking-flex-cost-allocation-policy` (AWS CLI)

**Xóa policy**

- `delete-networking-flex-cost-allocation-policies` (AWS CLI)

# Control access to VPC endpoints using endpoint policies

> Nguồn: **AWS PrivateLink Guide — Control access to VPC endpoints using endpoint policies**
> <https://docs.aws.amazon.com/vpc/latest/privatelink/vpc-endpoints-access.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Các lưu ý](#1-các-lưu-ý)
2. [Endpoint policy mặc định](#2-endpoint-policy-mặc-định)
3. [Policy cho interface endpoint](#3-policy-cho-interface-endpoint)
4. [Principal cho gateway endpoint](#4-principal-cho-gateway-endpoint)
5. [Cập nhật VPC endpoint policy](#5-cập-nhật-vpc-endpoint-policy)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Endpoint policy là một resource-based policy mà bạn gắn vào VPC endpoint để kiểm soát AWS principal nào được dùng endpoint để truy cập một dịch vụ AWS.

Endpoint policy không ghi đè hoặc thay thế identity-based policy hay resource-based policy. Ví dụ, nếu bạn dùng interface endpoint để kết nối tới Amazon S3, bạn cũng có thể dùng Amazon S3 bucket policy để kiểm soát việc truy cập bucket từ các endpoint cụ thể hoặc các VPC cụ thể.

---

<a id="vpc-endpoint-policy-considerations"></a>

## 1. Các lưu ý

**📘 Theo docs AWS**

- Endpoint policy là một JSON policy document dùng ngôn ngữ IAM policy. Nó phải chứa phần tử [Principal](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_elements_principal.html). Kích thước của endpoint policy không được vượt quá 20.480 ký tự, tính cả khoảng trắng.
- Khi tạo interface endpoint hoặc gateway endpoint cho một dịch vụ AWS, bạn có thể gắn một endpoint policy duy nhất vào endpoint. Bạn có thể [cập nhật endpoint policy](#update-vpc-endpoint-policy) bất cứ lúc nào. Nếu bạn không gắn endpoint policy, AWS gắn [endpoint policy mặc định](#default-endpoint-policy).
- Không phải mọi dịch vụ AWS đều hỗ trợ endpoint policy. Nếu một dịch vụ AWS không hỗ trợ endpoint policy, AWS cho phép toàn quyền truy cập với mọi endpoint của dịch vụ đó. Để biết thêm thông tin, xem [View endpoint policy support](../03%20-%20Access%20AWS%20services/03-01-aws-services-privatelink-support.md#vpce-endpoint-policy-support).
- Khi bạn tạo VPC endpoint cho một endpoint service không phải dịch vụ AWS, AWS cho phép toàn quyền truy cập endpoint.
- Bạn không thể dùng ký tự wildcard (\* hoặc ?) hoặc [numeric condition operator](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_elements_condition_operators.html#Conditions_Numeric) với các global context key tham chiếu định danh do hệ thống sinh ra (ví dụ, `aws:PrincipalAccount` hoặc `aws:SourceVpc`).
- Khi dùng [string condition operator](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_elements_condition_operators.html#Conditions_String), bạn phải dùng ít nhất sáu ký tự liên tiếp trước hoặc sau mỗi ký tự wildcard.
- Khi chỉ định ARN trong phần tử resource hoặc condition, phần account của ARN có thể chứa một account ID hoặc một ký tự wildcard, nhưng không được cả hai.
- Sau khi bạn cập nhật endpoint policy, có thể mất vài phút để thay đổi có hiệu lực.

**💡 Giải thích thêm**

- Endpoint policy là **thêm một lớp lọc**, không thay cho IAM policy hay bucket policy.

---

<a id="default-endpoint-policy"></a>

## 2. Endpoint policy mặc định

**📘 Theo docs AWS**

Endpoint policy mặc định cấp toàn quyền truy cập endpoint.

```json
{
    "Statement": [
        {
            "Effect": "Allow",
            "Principal": "*",
            "Action": "*",
            "Resource": "*"
        }
    ]
}
```

---

<a id="vpc-endpoint-policies-interface"></a>

## 3. Policy cho interface endpoint

**📘 Theo docs AWS**

Để xem các endpoint policy ví dụ cho dịch vụ AWS, xem [AWS services that integrate with AWS PrivateLink](../03%20-%20Access%20AWS%20services/03-01-aws-services-privatelink-support.md). Cột đầu tiên trong bảng chứa link tới tài liệu AWS PrivateLink của từng dịch vụ AWS. Nếu một dịch vụ AWS hỗ trợ endpoint policy, tài liệu của nó có các endpoint policy ví dụ.

---

<a id="vpc-endpoint-policies-gateway"></a>

## 4. Principal cho gateway endpoint

**📘 Theo docs AWS**

Với gateway endpoint, phần tử `Principal` phải được đặt là `*`. Để chỉ định một principal, dùng condition key `aws:PrincipalArn`.

```json
"Condition": {
    "StringEquals": {
        "aws:PrincipalArn": "arn:aws:iam::123456789012:user/endpointuser"
    }
}
```

Nếu bạn chỉ định principal theo định dạng sau, quyền truy cập chỉ được cấp cho AWS account root user, không phải cho mọi user và role của tài khoản.

```json
"AWS": "account_id"
```

Để xem các endpoint policy ví dụ cho gateway endpoint, xem:

- [Endpoints for Amazon S3](../03%20-%20Access%20AWS%20services/03-07-01-vpc-endpoints-s3.md#edit-vpc-endpoint-policy-s3)
- [Endpoints for DynamoDB](../03%20-%20Access%20AWS%20services/03-07-02-vpc-endpoints-ddb.md#iam-policies-ddb)

---

<a id="update-vpc-endpoint-policy"></a>

## 5. Cập nhật VPC endpoint policy

**📘 Theo docs AWS**

Dùng quy trình sau để cập nhật endpoint policy cho một dịch vụ AWS. Sau khi bạn cập nhật endpoint policy, có thể mất vài phút để thay đổi có hiệu lực.

**Để cập nhật endpoint policy bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Endpoints**.
1. Chọn VPC endpoint.
1. Chọn **Actions**, **Manage policy**.
1. Chọn **Full Access** để cho phép toàn quyền truy cập dịch vụ, hoặc chọn **Custom** rồi gắn một policy tùy chỉnh.
1. Chọn **Save**.

**Để cập nhật endpoint policy bằng command line**

- [modify-vpc-endpoint](https://docs.aws.amazon.com/cli/latest/reference/ec2/modify-vpc-endpoint.html) (AWS CLI)
- [Edit-EC2VpcEndpoint](https://docs.aws.amazon.com/powershell/latest/reference/items/Edit-EC2VpcEndpoint.html) (AWS Tools for Windows PowerShell)

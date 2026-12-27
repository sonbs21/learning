# Gateway endpoints for Amazon DynamoDB

> Nguồn: **AWS PrivateLink Guide — Gateway endpoints for Amazon DynamoDB**
> <https://docs.aws.amazon.com/vpc/latest/privatelink/vpc-endpoints-ddb.html>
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
2. [Tạo gateway endpoint](#2-tạo-gateway-endpoint)
3. [Kiểm soát truy cập bằng IAM policy](#3-kiểm-soát-truy-cập-bằng-iam-policy)
4. [Liên kết route table](#4-liên-kết-route-table)
5. [Sửa VPC endpoint policy](#5-sửa-vpc-endpoint-policy)
6. [Xóa gateway endpoint](#6-xóa-gateway-endpoint)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể truy cập Amazon DynamoDB từ VPC bằng gateway VPC endpoint. Sau khi tạo gateway endpoint, bạn có thể thêm nó làm target trong route table cho lưu lượng đi từ VPC tới DynamoDB.

Không mất thêm phí khi dùng gateway endpoint.

DynamoDB hỗ trợ cả gateway endpoint và interface endpoint. Với gateway endpoint, bạn có thể truy cập DynamoDB từ VPC mà không cần internet gateway hay thiết bị NAT cho VPC, và không mất thêm phí. Tuy nhiên, gateway endpoint không cho phép truy cập từ mạng on-premises, từ các VPC peer ở AWS Region khác, hoặc qua transit gateway. Với các kịch bản đó, bạn phải dùng interface endpoint, có tính thêm phí. Để biết thêm thông tin, xem [Types of VPC endpoints for DynamoDB](https://docs.aws.amazon.com/amazondynamodb/latest/developerguide/privatelink-interface-endpoints.html#types-of-vpc-endpoints-for-ddb) trong *Amazon DynamoDB Developer Guide*.

---

<a id="gateway-endpoint-considerations-ddb"></a>

## 1. Các lưu ý

**📘 Theo docs AWS**

- Gateway endpoint chỉ dùng được trong Region nơi bạn đã tạo nó. Hãy đảm bảo tạo gateway endpoint trong cùng Region với các bảng DynamoDB của bạn.
- Nếu dùng Amazon DNS server, bạn phải bật cả [DNS hostnames và DNS resolution](https://docs.aws.amazon.com/vpc/latest/userguide/vpc-dns.html#vpc-dns-updating) cho VPC. Nếu dùng DNS server của riêng bạn, đảm bảo các request tới DynamoDB được phân giải đúng thành các địa chỉ IP do AWS duy trì.
- Quy tắc của các security group gắn với những instance truy cập DynamoDB qua gateway endpoint phải cho phép lưu lượng đi tới và đi từ DynamoDB. Bạn có thể tham chiếu ID của [prefix list](https://docs.aws.amazon.com/vpc/latest/userguide/working-with-aws-managed-prefix-lists.html) của DynamoDB trong quy tắc security group.
- Network ACL của subnet chứa những instance truy cập DynamoDB qua gateway endpoint phải cho phép lưu lượng đi tới và đi từ DynamoDB. Bạn không thể tham chiếu prefix list trong quy tắc network ACL, nhưng có thể lấy dải địa chỉ IP của DynamoDB từ [prefix list](https://docs.aws.amazon.com/vpc/latest/userguide/working-with-aws-managed-prefix-lists.html) của DynamoDB.
- Nếu bạn dùng AWS CloudTrail để ghi log các thao tác DynamoDB, log file chứa địa chỉ IP private của các EC2 instance trong service consumer VPC và ID của gateway endpoint, đối với mọi request được thực hiện qua endpoint.
- Gateway endpoint chỉ hỗ trợ lưu lượng IPv4.
- Địa chỉ IPv4 nguồn từ các instance trong những subnet bị ảnh hưởng đổi từ địa chỉ IPv4 public sang địa chỉ IPv4 private từ VPC của bạn. Endpoint chuyển đổi các network route và ngắt các kết nối TCP đang mở. Các kết nối trước đó dùng địa chỉ IPv4 public không được nối lại. AWS khuyến nghị không để tác vụ quan trọng nào chạy khi bạn tạo hoặc sửa gateway endpoint. Hoặc bạn có thể kiểm thử để đảm bảo phần mềm của mình tự động kết nối lại được tới DynamoDB nếu kết nối bị ngắt.
- Kết nối của endpoint không thể mở rộng ra ngoài VPC. Các tài nguyên ở phía bên kia của kết nối VPN, VPC peering connection, transit gateway hoặc kết nối Direct Connect trong VPC của bạn không thể dùng gateway endpoint để giao tiếp với DynamoDB.
- Tài khoản của bạn có quota mặc định là 20 gateway endpoint cho mỗi Region, và có thể điều chỉnh. Ngoài ra còn có giới hạn 255 gateway endpoint cho mỗi VPC.

---

<a id="create-gateway-endpoint-ddb"></a>

## 2. Tạo gateway endpoint

**📘 Theo docs AWS**

Dùng quy trình sau để tạo một gateway endpoint kết nối tới DynamoDB.

**Để tạo gateway endpoint bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Endpoints**.
1. Chọn **Create endpoint**.
1. Với **Service category**, chọn **AWS services**.
1. Với **Services**, thêm bộ lọc **Type = Gateway** rồi chọn **com.amazonaws.*region*.dynamodb**.
1. Với **VPC**, chọn VPC để tạo endpoint trong đó.
1. Với **Route tables**, chọn các route table mà endpoint sẽ dùng. AWS tự động thêm một route trỏ lưu lượng đi tới dịch vụ vào endpoint network interface.
1. Với **Policy**, chọn **Full access** để cho phép mọi thao tác của mọi principal trên mọi tài nguyên qua VPC endpoint. Nếu không, chọn **Custom** để gắn một VPC endpoint policy kiểm soát các quyền mà principal có để thực hiện action trên tài nguyên qua VPC endpoint.
1. (Tùy chọn) Để thêm tag, chọn **Add new tag** rồi nhập tag key và tag value.
1. Chọn **Create endpoint**.

**Để tạo gateway endpoint bằng command line**

- [create-vpc-endpoint](https://docs.aws.amazon.com/cli/latest/reference/ec2/create-vpc-endpoint.html) (AWS CLI)
- [New-EC2VpcEndpoint](https://docs.aws.amazon.com/powershell/latest/reference/items/New-EC2VpcEndpoint.html) (AWS Tools for Windows PowerShell)

---

<a id="iam-policies-ddb"></a>

## 3. Kiểm soát truy cập bằng IAM policy

**📘 Theo docs AWS**

Bạn có thể tạo IAM policy để kiểm soát IAM principal nào truy cập được các bảng DynamoDB bằng một VPC endpoint cụ thể.

**Ví dụ: Giới hạn truy cập cho một endpoint cụ thể**

Bạn có thể tạo một policy giới hạn truy cập cho một VPC endpoint cụ thể bằng condition key [aws:sourceVpce](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_condition-keys.html#condition-keys-sourcevpce). Policy sau từ chối truy cập các bảng DynamoDB trong tài khoản, trừ khi VPC endpoint được chỉ định được sử dụng. Ví dụ này giả định rằng cũng có một policy statement cho phép quyền truy cập cần thiết cho use case của bạn.

```json
{
   "Version":"2012-10-17",
   "Statement": [
      {
         "Sid": "Allow-access-from-specific-endpoint",
         "Effect": "Deny",
         "Principal": "*",
         "Action": "dynamodb:*",
         "Resource": "arn:aws:dynamodb:us-east-1:111111111111:table/*",
         "Condition": {
            "StringNotEquals" : {
               "aws:sourceVpce": "vpce-11aa22bb"
            }
         }
      }
   ]
}
```

**Ví dụ: Cho phép truy cập từ một IAM role cụ thể**

Bạn có thể tạo một policy cho phép truy cập bằng một IAM role cụ thể. Policy sau cấp quyền truy cập cho IAM role được chỉ định.

```json
{
   "Version":"2012-10-17",
   "Statement": [
      {
         "Sid": "Allow-access-from-specific-IAM-role",
         "Effect": "Allow",
         "Principal": "*",
         "Action": "*",
         "Resource": "*",
         "Condition": {
            "ArnEquals": {
               "aws:PrincipalArn": "arn:aws:iam::111122223333:role/role_name"
            }
         }
      }
   ]
}
```

**Ví dụ: Cho phép truy cập từ một tài khoản cụ thể**

Bạn có thể tạo một policy chỉ cho phép truy cập từ một tài khoản cụ thể. Policy sau cấp quyền truy cập cho các user trong tài khoản được chỉ định.

```json
{
   "Version":"2012-10-17",
   "Statement": [
      {
         "Sid": "Allow-access-from-account",
         "Effect": "Allow",
         "Principal": "*",
         "Action": "*",
         "Resource": "*",
         "Condition": {
            "StringEquals": {
               "aws:PrincipalAccount": "111122223333"
            }
         }
      }
   ]
}
```

---

<a id="associate-route-tables-ddb"></a>

## 4. Liên kết route table

**📘 Theo docs AWS**

Bạn có thể thay đổi các route table liên kết với gateway endpoint. Khi bạn liên kết một route table, AWS tự động thêm một route trỏ lưu lượng đi tới dịch vụ vào endpoint network interface. Khi bạn hủy liên kết một route table, AWS tự động gỡ endpoint route khỏi route table đó.

**Để liên kết route table bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Endpoints**.
1. Chọn gateway endpoint.
1. Chọn **Actions**, **Manage route tables**.
1. Chọn hoặc bỏ chọn các route table khi cần.
1. Chọn **Modify route tables**.

**Để liên kết route table bằng command line**

- [modify-vpc-endpoint](https://docs.aws.amazon.com/cli/latest/reference/ec2/modify-vpc-endpoint.html) (AWS CLI)
- [Edit-EC2VpcEndpoint](https://docs.aws.amazon.com/powershell/latest/reference/items/Edit-EC2VpcEndpoint.html) (AWS Tools for Windows PowerShell)

---

<a id="edit-vpc-endpoint-policy-ddb"></a>

## 5. Sửa VPC endpoint policy

**📘 Theo docs AWS**

Bạn có thể sửa endpoint policy của gateway endpoint, thứ kiểm soát việc truy cập DynamoDB từ VPC qua endpoint. Sau khi bạn cập nhật endpoint policy, có thể mất vài phút để thay đổi có hiệu lực. Policy mặc định cho phép toàn quyền truy cập. Để biết thêm thông tin, xem [Endpoint policies](../12%20-%20Identity%20and%20access%20management/12-03-vpc-endpoints-access.md).

**Để thay đổi endpoint policy bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Endpoints**.
1. Chọn gateway endpoint.
1. Chọn **Actions**, **Manage policy**.
1. Chọn **Full Access** để cho phép toàn quyền truy cập dịch vụ, hoặc chọn **Custom** rồi gắn một policy tùy chỉnh.
1. Chọn **Save**.

**Để sửa gateway endpoint bằng command line**

- [modify-vpc-endpoint](https://docs.aws.amazon.com/cli/latest/reference/ec2/modify-vpc-endpoint.html) (AWS CLI)
- [Edit-EC2VpcEndpoint](https://docs.aws.amazon.com/powershell/latest/reference/items/Edit-EC2VpcEndpoint.html) (AWS Tools for Windows PowerShell)

Dưới đây là các endpoint policy ví dụ để truy cập DynamoDB.

**Ví dụ: Cho phép truy cập chỉ đọc**

Bạn có thể tạo một policy giới hạn ở quyền truy cập chỉ đọc. Policy sau cấp quyền liệt kê và describe các bảng DynamoDB.

```json
{
  "Statement": [
    {
      "Sid": "ReadOnlyAccess",
      "Effect": "Allow",
      "Principal": "*",
      "Action": [
        "dynamodb:DescribeTable",
        "dynamodb:ListTables"
      ],
      "Resource": "*"
    }
  ]
}
```

**Ví dụ: Giới hạn truy cập cho một bảng cụ thể**

Bạn có thể tạo một policy giới hạn truy cập cho một bảng DynamoDB cụ thể. Policy sau cho phép truy cập bảng DynamoDB được chỉ định.

```json
{
  "Statement": [
    {
      "Sid": "Allow-access-to-specific-table",
      "Effect": "Allow",
      "Principal": "*",
      "Action": [
        "dynamodb:Batch*",
        "dynamodb:Delete*",
        "dynamodb:DescribeTable",
        "dynamodb:GetItem",
        "dynamodb:PutItem",
        "dynamodb:Update*"
      ],
      "Resource": "arn:aws:dynamodb:region:123456789012:table/table_name"
    }
  ]
}
```

---

<a id="delete-gateway-endpoint-ddb"></a>

## 6. Xóa gateway endpoint

**📘 Theo docs AWS**

Khi không còn dùng một gateway endpoint, bạn có thể xóa nó. Khi bạn xóa một gateway endpoint, AWS gỡ endpoint route khỏi các route table của subnet.

**Để xóa gateway endpoint bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Endpoints**.
1. Chọn gateway endpoint.
1. Chọn **Actions**, **Delete VPC endpoints**.
1. Khi được yêu cầu xác nhận, nhập **delete**.
1. Chọn **Delete**.

**Để xóa gateway endpoint bằng command line**

- [delete-vpc-endpoints](https://docs.aws.amazon.com/cli/latest/reference/ec2/delete-vpc-endpoints.html) (AWS CLI)
- [Remove-EC2VpcEndpoint](https://docs.aws.amazon.com/powershell/latest/reference/items/Remove-EC2VpcEndpoint.html) (AWS Tools for Windows PowerShell)

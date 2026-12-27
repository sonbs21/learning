# Gateway endpoints for Amazon S3

> Nguồn: **AWS PrivateLink Guide — Gateway endpoints for Amazon S3**
> <https://docs.aws.amazon.com/vpc/latest/privatelink/vpc-endpoints-s3.html>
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
2. [Private DNS](#2-private-dns)
3. [Tạo gateway endpoint](#3-tạo-gateway-endpoint)
4. [Kiểm soát truy cập bằng bucket policy](#4-kiểm-soát-truy-cập-bằng-bucket-policy)
5. [Liên kết route table](#5-liên-kết-route-table)
6. [Sửa VPC endpoint policy](#6-sửa-vpc-endpoint-policy)
7. [Xóa gateway endpoint](#7-xóa-gateway-endpoint)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể truy cập Amazon S3 từ VPC bằng gateway VPC endpoint. Sau khi tạo gateway endpoint, bạn có thể thêm nó làm target trong route table cho lưu lượng đi từ VPC tới Amazon S3.

Không mất thêm phí khi dùng gateway endpoint.

Amazon S3 hỗ trợ cả gateway endpoint và interface endpoint. Với gateway endpoint, bạn có thể truy cập Amazon S3 từ VPC mà không cần internet gateway hay thiết bị NAT cho VPC, và không mất thêm phí. Tuy nhiên, gateway endpoint không cho phép truy cập từ mạng on-premises, từ các VPC peer ở AWS Region khác, hoặc qua transit gateway. Với các kịch bản đó, bạn phải dùng interface endpoint, có tính thêm phí. Để biết thêm thông tin, xem [Types of VPC endpoints for Amazon S3](https://docs.aws.amazon.com/AmazonS3/latest/userguide/privatelink-interface-endpoints.html#types-of-vpc-endpoints-for-s3) trong *Amazon S3 User Guide*.

---

<a id="gateway-endpoint-considerations-s3"></a>

## 1. Các lưu ý

**📘 Theo docs AWS**

- Gateway endpoint chỉ dùng được trong Region nơi bạn đã tạo nó. Hãy đảm bảo tạo gateway endpoint trong cùng Region với các S3 bucket của bạn.
- Nếu dùng Amazon DNS server, bạn phải bật cả [DNS hostnames và DNS resolution](https://docs.aws.amazon.com/vpc/latest/userguide/vpc-dns.html#vpc-dns-updating) cho VPC. Nếu dùng DNS server của riêng bạn, đảm bảo các request tới Amazon S3 được phân giải đúng thành các địa chỉ IP do AWS duy trì.
- Quy tắc của các security group gắn với những instance truy cập Amazon S3 qua gateway endpoint phải cho phép lưu lượng đi tới và đi từ Amazon S3. Bạn có thể tham chiếu ID của [prefix list](https://docs.aws.amazon.com/vpc/latest/userguide/working-with-aws-managed-prefix-lists.html) của Amazon S3 trong quy tắc security group.
- Network ACL của subnet chứa những instance truy cập Amazon S3 qua gateway endpoint phải cho phép lưu lượng đi tới và đi từ Amazon S3. Bạn không thể tham chiếu prefix list trong quy tắc network ACL, nhưng có thể lấy dải địa chỉ IP của Amazon S3 từ [prefix list](https://docs.aws.amazon.com/vpc/latest/userguide/working-with-aws-managed-prefix-lists.html) của Amazon S3.
- Kiểm tra xem bạn có đang dùng một dịch vụ AWS cần truy cập S3 bucket hay không. Ví dụ, một dịch vụ có thể cần truy cập các bucket chứa log file, hoặc có thể yêu cầu bạn tải driver hay agent về EC2 instance. Nếu có, đảm bảo endpoint policy của bạn cho phép dịch vụ hoặc tài nguyên AWS đó truy cập các bucket này bằng action `s3:GetObject`.
- Bạn không thể dùng điều kiện `aws:SourceIp` trong identity policy hoặc bucket policy cho các request tới Amazon S3 đi qua VPC endpoint. Thay vào đó, dùng điều kiện `aws:VpcSourceIp`. Một cách khác là dùng route table để kiểm soát EC2 instance nào truy cập được Amazon S3 qua VPC endpoint.
- Địa chỉ IPv4 hoặc IPv6 nguồn mà Amazon S3 nhận được từ các instance trong những subnet bị ảnh hưởng đổi từ địa chỉ public sang địa chỉ private trong VPC của bạn. Endpoint chuyển đổi các network route và ngắt các kết nối TCP đang mở. Các kết nối trước đó dùng địa chỉ public không được nối lại. AWS khuyến nghị không để tác vụ quan trọng nào chạy khi bạn tạo hoặc sửa endpoint; hoặc kiểm thử để đảm bảo phần mềm của bạn tự động kết nối lại được tới Amazon S3 sau khi kết nối bị ngắt.
- Kết nối của endpoint không thể mở rộng ra ngoài VPC. Các tài nguyên ở phía bên kia của kết nối VPN, VPC peering connection, transit gateway hoặc kết nối Direct Connect trong VPC của bạn không thể dùng gateway endpoint để giao tiếp với Amazon S3.
- Tài khoản của bạn có quota mặc định là 20 gateway endpoint cho mỗi Region, và có thể điều chỉnh. Ngoài ra còn có giới hạn 255 gateway endpoint cho mỗi VPC.

**💡 Giải thích thêm**

- Hai điểm dễ vướng nhất: **kết nối TCP đang mở bị ngắt** lúc tạo hoặc sửa endpoint, và **`aws:SourceIp` không dùng được** nữa (đổi sang `aws:VpcSourceIp`).

---

<a id="private-dns-s3"></a>

## 2. Private DNS

**📘 Theo docs AWS**

Bạn có thể cấu hình private DNS để tối ưu chi phí khi tạo cả gateway endpoint và interface endpoint cho Amazon S3.

**Route 53 Resolver**

Amazon cung cấp cho VPC của bạn một DNS server, gọi là [Route 53 Resolver](https://docs.aws.amazon.com/Route53/latest/DeveloperGuide/resolver.html). Route 53 Resolver tự động phân giải các tên miền cục bộ của VPC và các record trong private hosted zone. Tuy nhiên, bạn không dùng được Route 53 Resolver từ bên ngoài VPC. Route 53 cung cấp Resolver endpoint và Resolver rule để bạn dùng được Route 53 Resolver từ ngoài VPC. *Inbound Resolver endpoint* chuyển tiếp DNS query từ mạng on-premises tới Route 53 Resolver. *Outbound Resolver endpoint* chuyển tiếp DNS query từ Route 53 Resolver tới mạng on-premises.

Khi bạn cấu hình interface endpoint cho Amazon S3 chỉ dùng private DNS cho inbound Resolver endpoint, AWS tạo một inbound Resolver endpoint. Inbound Resolver endpoint phân giải các DNS query tới Amazon S3 từ on-premises thành địa chỉ IP private của interface endpoint. AWS cũng thêm các ALIAS record cho Route 53 Resolver vào public hosted zone của Amazon S3, để DNS query từ VPC của bạn được phân giải thành địa chỉ IP public của Amazon S3, nhờ đó lưu lượng được định tuyến tới gateway endpoint.

**Private DNS**

Nếu bạn cấu hình private DNS cho interface endpoint của Amazon S3 nhưng không cấu hình private DNS chỉ cho inbound Resolver endpoint, request từ cả mạng on-premises lẫn VPC đều dùng interface endpoint để truy cập Amazon S3. Vì vậy, bạn trả tiền dùng interface endpoint cho lưu lượng từ VPC, thay vì dùng gateway endpoint không mất thêm phí.

![Định tuyến request Amazon S3 khi có cả hai loại endpoint.](https://docs.aws.amazon.com/vpc/latest/privatelink/images/s3-private-dns-default.png)

**Private DNS chỉ cho inbound Resolver endpoint**

Nếu bạn cấu hình private DNS chỉ cho inbound Resolver endpoint, request từ mạng on-premises dùng interface endpoint để truy cập Amazon S3, còn request từ VPC dùng gateway endpoint để truy cập Amazon S3. Vì vậy, bạn tối ưu được chi phí, do chỉ trả tiền dùng interface endpoint cho phần lưu lượng không thể dùng gateway endpoint.

Để cấu hình được như vậy, DNS record IP type của gateway endpoint phải khớp với interface endpoint hoặc là `service-defined`. AWS PrivateLink không hỗ trợ tổ hợp nào khác. Để biết thêm thông tin, xem [DNS record IP type](03-07-00-gateway-endpoints.md#gateway-endpoint-dns-record-ip-type).

![Định tuyến request Amazon S3 với private DNS và một inbound Resolver endpoint.](https://docs.aws.amazon.com/vpc/latest/privatelink/images/s3-private-dns-inbound-endpoint.png)

**Cấu hình private DNS**

Bạn có thể cấu hình private DNS cho interface endpoint của Amazon S3 khi tạo hoặc sau khi tạo nó. Để biết thêm thông tin, xem [Create a VPC endpoint](03-03-create-interface-endpoint.md#create-interface-endpoint-aws) (cấu hình khi tạo) hoặc [Enable private DNS names](03-04-interface-endpoints.md#enable-private-dns-names) (cấu hình sau khi tạo).

**💡 Giải thích thêm**

| Cấu hình private DNS | On-premises đi qua | VPC đi qua |
| --- | --- | --- |
| Bật thường | Interface endpoint (trả phí) | Interface endpoint (trả phí) |
| Chỉ cho inbound Resolver endpoint | Interface endpoint (trả phí) | Gateway endpoint (không mất thêm phí) |

---

<a id="create-gateway-endpoint-s3"></a>

## 3. Tạo gateway endpoint

**📘 Theo docs AWS**

Dùng quy trình sau để tạo một gateway endpoint kết nối tới Amazon S3.

**Để tạo gateway endpoint bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Endpoints**.
1. Chọn **Create endpoint**.
1. Với **Service category**, chọn **AWS services**.
1. Với **Services**, thêm bộ lọc **Type = Gateway**.

   Nếu dữ liệu Amazon S3 của bạn lưu trong general purpose bucket, chọn **com.amazonaws.*region*.s3**.

   Nếu dữ liệu Amazon S3 của bạn lưu trong directory bucket, chọn **com.amazonaws.*region*.s3express**.
1. Với **VPC**, chọn VPC để tạo endpoint trong đó.
1. Với **IP address type**, chọn một trong các tùy chọn sau:
   - **IPv4** – Gán địa chỉ IPv4 cho các endpoint network interface. Tùy chọn này chỉ được hỗ trợ nếu mọi subnet được chọn đều có dải địa chỉ IPv4 và dịch vụ chấp nhận request IPv4.
   - **IPv6** – Gán địa chỉ IPv6 cho các endpoint network interface. Tùy chọn này chỉ được hỗ trợ nếu mọi subnet được chọn đều là subnet IPv6-only và dịch vụ chấp nhận request IPv6.
   - **Dualstack** – Gán cả địa chỉ IPv4 và IPv6 cho các endpoint network interface. Tùy chọn này chỉ được hỗ trợ nếu mọi subnet được chọn đều có cả dải địa chỉ IPv4 và IPv6, và dịch vụ chấp nhận cả request IPv4 và IPv6.
1. Với **Route tables**, chọn các route table mà endpoint sẽ dùng. AWS tự động thêm một route trỏ lưu lượng đi tới dịch vụ vào endpoint network interface.
1. Với **Policy**, chọn **Full access** để cho phép mọi thao tác của mọi principal trên mọi tài nguyên qua VPC endpoint. Nếu không, chọn **Custom** để gắn một VPC endpoint policy kiểm soát các quyền mà principal có để thực hiện action trên tài nguyên qua VPC endpoint.
1. (Tùy chọn) Để thêm tag, chọn **Add new tag** rồi nhập tag key và tag value.
1. Chọn **Create endpoint**.

**Để tạo gateway endpoint bằng command line**

- [create-vpc-endpoint](https://docs.aws.amazon.com/cli/latest/reference/ec2/create-vpc-endpoint.html) (AWS CLI)
- [New-EC2VpcEndpoint](https://docs.aws.amazon.com/powershell/latest/reference/items/New-EC2VpcEndpoint.html) (AWS Tools for Windows PowerShell)

**💡 Giải thích thêm**

- Ở bước **Route tables**, trang gốc nói route trỏ tới "endpoint network interface". Trang [Gateway endpoints](03-07-00-gateway-endpoints.md#gateway-endpoint-routing) thì ghi target của route là chính **gateway endpoint**.

---

<a id="bucket-policies-s3"></a>

## 4. Kiểm soát truy cập bằng bucket policy

**📘 Theo docs AWS**

Bạn có thể dùng bucket policy để kiểm soát việc truy cập bucket từ các endpoint, VPC, dải địa chỉ IP và tài khoản AWS cụ thể. Các ví dụ này giả định rằng cũng có các policy statement cho phép quyền truy cập cần thiết cho use case của bạn.

**Ví dụ: Giới hạn truy cập cho một endpoint cụ thể**

Bạn có thể tạo một bucket policy giới hạn truy cập cho một endpoint cụ thể bằng condition key [aws:sourceVpce](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_condition-keys.html#condition-keys-sourcevpce). Policy sau từ chối truy cập bucket được chỉ định bằng các action được chỉ định, trừ khi gateway endpoint được chỉ định được sử dụng. Lưu ý rằng policy này chặn việc truy cập bucket được chỉ định bằng các action được chỉ định qua AWS Management Console.

```json
{
  "Version":"2012-10-17",
  "Statement": [
    {
      "Sid": "Allow-access-to-specific-VPCE",
      "Effect": "Deny",
      "Principal": "*",
      "Action": ["s3:PutObject", "s3:GetObject", "s3:DeleteObject"],
      "Resource": ["arn:aws:s3:::bucket_name",
                   "arn:aws:s3:::bucket_name/*"],
      "Condition": {
        "StringNotEquals": {
          "aws:sourceVpce": "vpce-1a2b3c4d"
        }
      }
    }
  ]
}
```

**Ví dụ: Giới hạn truy cập cho một VPC cụ thể**

Bạn có thể tạo một bucket policy giới hạn truy cập cho các VPC cụ thể bằng condition key [aws:sourceVpc](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_condition-keys.html#condition-keys-sourcevpc). Cách này hữu ích nếu bạn có nhiều endpoint được cấu hình trong cùng một VPC. Policy sau từ chối truy cập bucket được chỉ định bằng các action được chỉ định, trừ khi request đến từ VPC được chỉ định. Lưu ý rằng policy này chặn việc truy cập bucket được chỉ định bằng các action được chỉ định qua AWS Management Console.

```json
{
  "Version":"2012-10-17",
  "Statement": [
    {
      "Sid": "Allow-access-to-specific-VPC",
      "Effect": "Deny",
      "Principal": "*",
      "Action": ["s3:PutObject", "s3:GetObject", "s3:DeleteObject"],
      "Resource": ["arn:aws:s3:::example_bucket",
                   "arn:aws:s3:::example_bucket/*"],
      "Condition": {
        "StringNotEquals": {
          "aws:sourceVpc": "vpc-111bbb22"
        }
      }
    }
  ]
}
```

**Ví dụ: Giới hạn truy cập cho một dải địa chỉ IP cụ thể**

Bạn có thể tạo một policy giới hạn truy cập cho các dải địa chỉ IP cụ thể bằng condition key [aws:VpcSourceIp](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_condition-keys.html#condition-keys-vpcsourceip). Policy sau từ chối truy cập bucket được chỉ định bằng các action được chỉ định, trừ khi request đến từ địa chỉ IP được chỉ định. Lưu ý rằng policy này chặn việc truy cập bucket được chỉ định bằng các action được chỉ định qua AWS Management Console.

```json
{
  "Version":"2012-10-17",
  "Statement": [
    {
      "Sid": "Allow-access-to-specific-VPC-CIDR",
      "Effect": "Deny",
      "Principal": "*",
      "Action": ["s3:PutObject", "s3:GetObject", "s3:DeleteObject"],
      "Resource": ["arn:aws:s3:::bucket_name",
                   "arn:aws:s3:::bucket_name/*"],
      "Condition": {
        "NotIpAddress": {
          "aws:VpcSourceIp": "172.31.0.0/16"
        }
      }
    }
  ]
}
```

**Ví dụ: Giới hạn truy cập cho các bucket trong một tài khoản AWS cụ thể**

Bạn có thể tạo một policy giới hạn truy cập cho các S3 bucket trong một tài khoản AWS cụ thể bằng condition key `s3:ResourceAccount`. Policy sau từ chối truy cập các S3 bucket bằng các action được chỉ định, trừ khi chúng thuộc sở hữu của tài khoản AWS được chỉ định.

```json
{
  "Version":"2012-10-17",
  "Statement": [
    {
      "Sid": "Allow-access-to-bucket-in-specific-account",
      "Effect": "Deny",
      "Principal": "*",
      "Action": ["s3:GetObject", "s3:PutObject", "s3:DeleteObject"],
      "Resource": "arn:aws:s3:::*",
      "Condition": {
        "StringNotEquals": {
          "s3:ResourceAccount": "111122223333"
        }
      }
    }
  ]
}
```

**💡 Giải thích thêm**

- Các `Sid` trong ví dụ bắt đầu bằng "Allow-…" nhưng `Effect` là **`Deny`**. Policy hoạt động theo kiểu "từ chối tất cả, **trừ khi** khớp điều kiện", và **không tự cấp quyền** nào. Vì vậy AWS nhắc cần có statement khác cho phép truy cập.

---

<a id="associate-route-tables-s3"></a>

## 5. Liên kết route table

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

<a id="edit-vpc-endpoint-policy-s3"></a>

## 6. Sửa VPC endpoint policy

**📘 Theo docs AWS**

Bạn có thể sửa endpoint policy của gateway endpoint, thứ kiểm soát việc truy cập Amazon S3 từ VPC qua endpoint. Sau khi bạn cập nhật endpoint policy, có thể mất vài phút để thay đổi có hiệu lực. Policy mặc định cho phép toàn quyền truy cập. Để biết thêm thông tin, xem [Endpoint policies](../12%20-%20Identity%20and%20access%20management/12-03-vpc-endpoints-access.md).

**Để thay đổi endpoint policy bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Endpoints**.
1. Chọn gateway endpoint.
1. Chọn **Actions**, **Manage policy**.
1. Chọn **Full Access** để cho phép toàn quyền truy cập dịch vụ, hoặc chọn **Custom** rồi gắn một policy tùy chỉnh.
1. Chọn **Save**.

Dưới đây là các endpoint policy ví dụ để truy cập Amazon S3.

**Ví dụ: Giới hạn truy cập cho một bucket cụ thể**

Bạn có thể tạo một policy chỉ cho phép truy cập các S3 bucket cụ thể. Cách này hữu ích nếu trong VPC của bạn có các dịch vụ AWS khác dùng S3 bucket.

```json
{
  "Version":"2012-10-17",
  "Statement": [
    {
      "Sid": "Allow-access-to-specific-bucket",
      "Effect": "Allow",
      "Principal": "*",
      "Action": [
         "s3:ListBucket",
         "s3:GetObject",
         "s3:PutObject"
      ],
      "Resource": [
        "arn:aws:s3:::bucket_name",
        "arn:aws:s3:::bucket_name/*"
      ]
    }
  ]
}
```

**Ví dụ: Giới hạn truy cập cho một IAM role cụ thể**

Bạn có thể tạo một policy giới hạn truy cập cho một IAM role cụ thể. Bạn phải dùng `aws:PrincipalArn` để cấp quyền truy cập cho một principal.

```json
{
  "Version":"2012-10-17",
  "Statement": [
    {
      "Sid": "Allow-access-to-specific-IAM-role",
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

**Ví dụ: Giới hạn truy cập cho user trong một tài khoản cụ thể**

Bạn có thể tạo một policy giới hạn truy cập cho một tài khoản cụ thể.

```json
{
  "Version":"2012-10-17",
  "Statement": [
    {
      "Sid": "Allow-callers-from-specific-account",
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

<a id="delete-gateway-endpoint-s3"></a>

## 7. Xóa gateway endpoint

**📘 Theo docs AWS**

Khi không còn dùng một gateway endpoint, bạn có thể xóa nó. Khi bạn xóa một gateway endpoint, AWS gỡ endpoint route khỏi các route table của subnet.

Bạn không thể xóa gateway endpoint nếu private DNS đang bật.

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

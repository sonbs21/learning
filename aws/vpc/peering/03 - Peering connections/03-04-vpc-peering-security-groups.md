# Update your security groups to reference peer security groups

> Nguồn: **Amazon VPC Peering Guide — Update your security groups to reference peer security groups**
> <https://docs.aws.amazon.com/vpc/latest/peering/vpc-peering-security-groups.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Xác định các security group đang được tham chiếu](#1-xác-định-các-security-group-đang-được-tham-chiếu)
2. [Xem và xóa các quy tắc security group stale](#2-xem-và-xóa-các-quy-tắc-security-group-stale)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể cập nhật các quy tắc inbound hoặc outbound của security group trong VPC để tham chiếu các security group của VPC được peer. Làm vậy cho phép lưu lượng đi tới và đi từ các instance gắn với security group được tham chiếu trong VPC được peer.

> **Lưu ý**
>
> Các security group trong VPC peer không hiển thị trên console để bạn chọn.

**Yêu cầu**

- Để tham chiếu một security group trong VPC peer, VPC peering connection phải ở trạng thái `active`.
- VPC peer có thể là một VPC trong tài khoản của bạn, hoặc một VPC trong tài khoản AWS khác. Để tham chiếu một security group ở tài khoản AWS khác nhưng cùng Region, kèm số tài khoản với ID của security group. Ví dụ, `123456789012/sg-1a2b3c4d`.
- Bạn không thể tham chiếu security group của một VPC peer ở Region khác. Thay vào đó, dùng CIDR block của VPC peer.
- Nếu bạn cấu hình route để chuyển tiếp lưu lượng giữa hai instance ở các subnet khác nhau qua một middlebox appliance, bạn phải đảm bảo security group của cả hai instance cho phép lưu lượng đi giữa chúng. Security group của mỗi instance phải tham chiếu địa chỉ IP private của instance kia, hoặc CIDR range của subnet chứa instance kia, làm source. Nếu bạn tham chiếu security group của instance kia làm source, lưu lượng sẽ không được phép đi giữa các instance.

**Để cập nhật quy tắc security group bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Security groups**.
1. Chọn security group rồi làm một trong các việc sau:
   - Để sửa các quy tắc inbound, chọn **Actions**, **Edit inbound rules**.
   - Để sửa các quy tắc outbound, chọn **Actions**, **Edit outbound rules**.
1. Để thêm một quy tắc, chọn **Add rule** rồi chỉ định type, protocol và port range. Với **Source** (quy tắc inbound) hoặc **Destination** (quy tắc outbound), làm một trong các việc sau:
   - Với VPC peer trong cùng tài khoản và cùng Region, nhập ID của security group.
   - Với VPC peer ở tài khoản khác nhưng cùng Region, nhập account ID và security group ID, phân tách bằng dấu gạch chéo xuôi (ví dụ, `123456789012/sg-1a2b3c4d`).
   - Với VPC peer ở Region khác, nhập CIDR block của VPC peer.
1. Để sửa một quy tắc hiện có, thay đổi các giá trị của nó (ví dụ, source hoặc mô tả).
1. Để xóa một quy tắc, chọn **Delete** bên cạnh quy tắc đó.
1. Chọn **Save rules**.

**Để cập nhật quy tắc inbound bằng command line**

- [authorize-security-group-ingress](https://docs.aws.amazon.com/cli/latest/reference/ec2/authorize-security-group-ingress.html) và [revoke-security-group-ingress](https://docs.aws.amazon.com/cli/latest/reference/ec2/revoke-security-group-ingress.html) (AWS CLI)
- [Grant-EC2SecurityGroupIngress](https://docs.aws.amazon.com/powershell/latest/reference/items/Grant-EC2SecurityGroupIngress.html) và [Revoke-EC2SecurityGroupIngress](https://docs.aws.amazon.com/powershell/latest/reference/items/Revoke-EC2SecurityGroupIngress.html) (AWS Tools for Windows PowerShell)

Ví dụ, để cập nhật security group `sg-aaaa1111` cho phép truy cập inbound qua HTTP từ `sg-bbbb2222` của một VPC peer, dùng lệnh sau. Nếu VPC peer ở cùng Region nhưng khác tài khoản, thêm `--group-owner` *aws-account-id*.

```
aws ec2 authorize-security-group-ingress --group-id sg-aaaa1111 --protocol tcp --port 80 --source-group sg-bbbb2222
```

**Để cập nhật quy tắc outbound bằng command line**

- [authorize-security-group-egress](https://docs.aws.amazon.com/cli/latest/reference/ec2/authorize-security-group-egress.html) và [revoke-security-group-egress](https://docs.aws.amazon.com/cli/latest/reference/ec2/revoke-security-group-egress.html) (AWS CLI)
- [Grant-EC2SecurityGroupEgress](https://docs.aws.amazon.com/powershell/latest/reference/items/Grant-EC2SecurityGroupEgress.html) và [Revoke-EC2SecurityGroupEgress](https://docs.aws.amazon.com/powershell/latest/reference/items/Revoke-EC2SecurityGroupEgress.html) (AWS Tools for Windows PowerShell)

Sau khi cập nhật các quy tắc security group, dùng lệnh [describe-security-groups](https://docs.aws.amazon.com/cli/latest/reference/ec2/describe-security-groups.html) để xem security group được tham chiếu trong các quy tắc security group của bạn.

**💡 Giải thích thêm**

| VPC peer nằm ở đâu | Nhập gì vào Source/Destination |
| --- | --- |
| Cùng tài khoản, cùng Region | `sg-…` |
| Khác tài khoản, cùng Region | `account-id/sg-…` |
| Khác Region | CIDR block của VPC peer |

---

<a id="vpc-peering-referenced-groups"></a>

## 1. Xác định các security group đang được tham chiếu

**📘 Theo docs AWS**

Để xác định security group của bạn có đang được tham chiếu trong quy tắc của một security group ở VPC peer hay không, dùng một trong các lệnh sau cho một hoặc nhiều security group trong tài khoản của bạn.

- [describe-security-group-references](https://docs.aws.amazon.com/cli/latest/reference/ec2/describe-security-group-references.html) (AWS CLI)
- [Get-EC2SecurityGroupReference](https://docs.aws.amazon.com/powershell/latest/reference/items/Get-EC2SecurityGroupReference.html) (AWS Tools for Windows PowerShell)

Trong ví dụ sau, response cho biết security group `sg-bbbb2222` đang được tham chiếu bởi một security group trong VPC `vpc-aaaaaaaa`:

```
aws ec2 describe-security-group-references --group-id sg-bbbb2222
```

```json
{
  "SecurityGroupsReferenceSet": [
    {
      "ReferencingVpcId": "vpc-aaaaaaaa",
      "GroupId": "sg-bbbb2222",
      "VpcPeeringConnectionId": "pcx-b04deed9"
    }
  ]
}
```

Nếu VPC peering connection bị xóa, hoặc nếu chủ sở hữu của VPC peer xóa security group được tham chiếu, quy tắc security group đó trở thành stale (cũ, không còn hiệu lực).

---

<a id="vpc-peering-stale-groups"></a>

## 2. Xem và xóa các quy tắc security group stale

**📘 Theo docs AWS**

Quy tắc security group stale là quy tắc tham chiếu một security group đã bị xóa trong cùng VPC hoặc trong VPC peer, hoặc tham chiếu một security group trong VPC peer mà VPC peering connection tương ứng đã bị xóa. Khi một quy tắc security group trở thành stale, nó không tự động bị gỡ khỏi security group của bạn; bạn phải tự gỡ nó. Nếu một quy tắc security group stale vì VPC peering connection đã bị xóa, quy tắc đó sẽ không còn bị đánh dấu là stale nếu bạn tạo một VPC peering connection mới với cùng các VPC đó.

Bạn có thể xem và xóa các quy tắc security group stale của một VPC bằng Amazon VPC console.

**Để xem và xóa các quy tắc security group stale**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Security groups**.
1. Chọn **Actions**, **Manage stale rules**.
1. Với **VPC**, chọn VPC có các quy tắc stale.
1. Chọn **Edit**.
1. Chọn nút **Delete** bên cạnh quy tắc bạn muốn xóa. Chọn **Preview changes**, **Save rules**.

**Để describe các quy tắc security group stale bằng command line**

- [describe-stale-security-groups](https://docs.aws.amazon.com/cli/latest/reference/ec2/describe-stale-security-groups.html) (AWS CLI)
- [Get-EC2StaleSecurityGroup](https://docs.aws.amazon.com/powershell/latest/reference/items/Get-EC2StaleSecurityGroup.html) (AWS Tools for Windows PowerShell)

Trong ví dụ sau, VPC A (`vpc-aaaaaaaa`) và VPC B đã được peer, rồi VPC peering connection bị xóa. Security group `sg-aaaa1111` của bạn trong VPC A tham chiếu `sg-bbbb2222` trong VPC B. Khi bạn chạy lệnh `describe-stale-security-groups` cho VPC của mình, response cho biết security group `sg-aaaa1111` có một quy tắc SSH stale tham chiếu `sg-bbbb2222`.

```
aws ec2 describe-stale-security-groups --vpc-id vpc-aaaaaaaa
```

```json
{
    "StaleSecurityGroupSet": [
        {
            "VpcId": "vpc-aaaaaaaa",
            "StaleIpPermissionsEgress": [],
            "GroupName": "Access1",
            "StaleIpPermissions": [
                {
                    "ToPort": 22,
                    "FromPort": 22,
                    "UserIdGroupPairs": [
                        {
                            "VpcId": "vpc-bbbbbbbb",
                            "PeeringStatus": "deleted",
                            "UserId": "123456789101",
                            "GroupName": "Prod1",
                            "VpcPeeringConnectionId": "pcx-b04deed9",
                            "GroupId": "sg-bbbb2222"
                        }
                    ],
                    "IpProtocol": "tcp"
                }
            ],
            "GroupId": "sg-aaaa1111",
            "Description": "Reference remote SG"
        }
    ]
}
```

Sau khi xác định được các quy tắc security group stale, bạn có thể xóa chúng bằng lệnh [revoke-security-group-ingress](https://docs.aws.amazon.com/cli/latest/reference/ec2/revoke-security-group-ingress.html) hoặc [revoke-security-group-egress](https://docs.aws.amazon.com/cli/latest/reference/ec2/revoke-security-group-egress.html).

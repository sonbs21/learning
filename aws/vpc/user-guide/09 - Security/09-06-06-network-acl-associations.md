# Manage network ACL associations for your VPC

> Nguồn: **Amazon VPC User Guide — Manage network ACL associations for your VPC**
> <https://docs.aws.amazon.com/vpc/latest/userguide/network-acl-associations.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Mô tả các liên kết network ACL](#1-mô-tả-các-liên-kết-network-acl)
2. [Đổi các subnet liên kết với một network ACL](#2-đổi-các-subnet-liên-kết-với-một-network-acl)
3. [Đổi network ACL liên kết với một subnet](#3-đổi-network-acl-liên-kết-với-một-subnet)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Mỗi subnet được liên kết với một network ACL. Khi bạn mới tạo subnet, nó được liên kết với default network ACL của VPC. Bạn có thể tạo custom network ACL và liên kết nó với một hoặc nhiều subnet, thay thế liên kết network ACL trước đó.

---

<a id="describe-network-acl-association"></a>

## 1. Mô tả các liên kết network ACL

**📘 Theo docs AWS**

Bạn có thể mô tả network ACL liên kết với một subnet, và cũng có thể mô tả các subnet liên kết với một network ACL.

**Mô tả network ACL liên kết với một subnet bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Subnets**.
1. Chọn subnet.
1. Chọn tab **Network ACL**.

**Mô tả network ACL liên kết với một subnet bằng AWS CLI**

Dùng lệnh [describe-network-acls](https://docs.aws.amazon.com/cli/latest/reference/ec2/describe-network-acls.html) sau để liệt kê network ACL liên kết với subnet đã chỉ định.

```
aws ec2 describe-network-acls --filters Name=association.subnet-id,Values=subnet-0d2d1b81e0bc9c6d4 --query NetworkAcls[*].NetworkAclId
```

Sau đây là output ví dụ.

```json
[
    "acl-03701d1f82d8c3fd6"
]
```

**Mô tả các subnet liên kết với một network ACL bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Network ACLs**.
1. Chọn network ACL.
1. Chọn tab **Subnet associations**.

**Mô tả các subnet liên kết với một network ACL bằng AWS CLI**

Dùng lệnh [describe-network-acls](https://docs.aws.amazon.com/cli/latest/reference/ec2/describe-network-acls.html) sau để liệt kê các subnet liên kết với network ACL đã chỉ định.

```
aws ec2 describe-network-acls --network-acl-ids acl-060415a18fcc9afde --query NetworkAcls[*].Associations[].SubnetId
```

Sau đây là output ví dụ.

```json
[
    "subnet-0d2d1b81e0bc9c6d4",
    "subnet-0e990c67809773b19",
    "subnet-0eb17d85f5dfd33b1",
    "subnet-0e01d500780bb7468"
]
```

---

<a id="DisassociateNetworkACL"></a>

## 2. Đổi các subnet liên kết với một network ACL

**📘 Theo docs AWS**

Bạn có thể hủy liên kết custom network ACL khỏi một subnet. Sau khi bạn hủy liên kết subnet khỏi custom network ACL, AWS tự động liên kết nó với default network ACL của VPC. Các thay đổi có hiệu lực sau một khoảng thời gian ngắn.

**Đổi các subnet liên kết với một network ACL**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Network ACLs**.
1. Chọn network ACL.
1. Chọn **Actions**, **Edit subnet associations**.
1. Gỡ subnet khỏi **Selected subnets**.
1. Chọn **Save changes**.

---

<a id="ChangeNetworkACL"></a>

## 3. Đổi network ACL liên kết với một subnet

**📘 Theo docs AWS**

Bạn có thể đổi network ACL liên kết với một subnet. Ví dụ, khi bạn tạo subnet, ban đầu nó được liên kết với default network ACL của VPC. Nếu bạn tạo custom network ACL, bạn áp dụng các quy tắc network ACL bằng cách liên kết network ACL với một hoặc nhiều subnet.

Sau khi bạn đổi network ACL của một subnet, các thay đổi có hiệu lực sau một khoảng thời gian ngắn.

**Đổi network ACL liên kết với một subnet**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Subnets**.
1. Chọn subnet.
1. Chọn **Actions**, **Edit network ACL association**.
1. Với **Network ACL ID**, chọn network ACL cần liên kết với subnet, và xem lại các quy tắc inbound và outbound của network ACL đã chọn.
1. Chọn **Save**.

**Thay thế một liên kết network ACL bằng dòng lệnh**

- [replace-network-acl-association](https://docs.aws.amazon.com/cli/latest/reference/ec2/replace-network-acl-association.html) (AWS CLI)
- [Set-EC2NetworkAclAssociation](https://docs.aws.amazon.com/powershell/latest/reference/items/Set-EC2NetworkAclAssociation.html) (AWS Tools for Windows PowerShell)

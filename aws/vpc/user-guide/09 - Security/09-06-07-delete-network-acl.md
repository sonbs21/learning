# Delete a network ACL for your VPC

> Nguồn: **Amazon VPC User Guide — Delete a network ACL for your VPC**
> <https://docs.aws.amazon.com/vpc/latest/userguide/delete-network-acl.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Khi không còn dùng một network ACL, bạn có thể xóa nó. Bạn không thể xóa network ACL nếu có subnet liên kết với nó. Bạn không thể xóa default network ACL.

**Gỡ các liên kết subnet khỏi network ACL bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Network ACLs**. Cột **Associated with** cho biết số subnet liên kết với mỗi network ACL. Cột này là `-` nếu không có subnet liên kết nào.
1. Chọn network ACL.
1. Chọn **Actions**, **Edit subnet associations**.
1. Gỡ các liên kết subnet.
1. Chọn **Save changes**.

**Mô tả các network ACL, gồm cả liên kết, bằng dòng lệnh**

- [describe-network-acls](https://docs.aws.amazon.com/cli/latest/reference/ec2/describe-network-acls.html) (AWS CLI)
- [Get-EC2NetworkAcl](https://docs.aws.amazon.com/powershell/latest/reference/items/Get-EC2NetworkAcl.html) (AWS Tools for Windows PowerShell)

**Thay thế một liên kết network ACL bằng dòng lệnh**

- [replace-network-acl-association](https://docs.aws.amazon.com/cli/latest/reference/ec2/replace-network-acl-association.html) (AWS CLI)
- [Set-EC2NetworkAclAssociation](https://docs.aws.amazon.com/powershell/latest/reference/items/Set-EC2NetworkAclAssociation.html) (AWS Tools for Windows PowerShell)

**Xóa network ACL bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Network ACLs**.
1. Chọn network ACL.
1. Chọn **Actions**, **Delete network ACLs**.
1. Khi được yêu cầu xác nhận, nhập **delete** rồi chọn **Delete**.

**Xóa network ACL bằng dòng lệnh**

- [delete-network-acl](https://docs.aws.amazon.com/cli/latest/reference/ec2/delete-network-acl.html) (AWS CLI)
- [Remove-EC2NetworkAcl](https://docs.aws.amazon.com/powershell/latest/reference/items/Remove-EC2NetworkAcl.html) (AWS Tools for Windows PowerShell)

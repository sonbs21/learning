# Delete a VPC peering connection

> Nguồn: **Amazon VPC Peering Guide — Delete a VPC peering connection**
> <https://docs.aws.amazon.com/vpc/latest/peering/delete-vpc-peering-connection.html>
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

Chủ sở hữu của một trong hai VPC trong peering connection có thể xóa VPC peering connection bất cứ lúc nào. Bạn cũng có thể xóa một VPC peering connection mà bạn đã yêu cầu và vẫn đang ở trạng thái `pending-acceptance`.

Bạn không thể xóa VPC peering connection khi nó đang ở trạng thái `rejected`. AWS tự động xóa kết nối đó cho bạn.

Xóa trong Amazon VPC console một VPC thuộc một VPC peering connection đang hoạt động cũng xóa luôn VPC peering connection đó. Nếu bạn đã yêu cầu một VPC peering connection với VPC trong tài khoản khác, rồi xóa VPC của mình trước khi bên kia chấp nhận request, VPC peering connection cũng bị xóa. Bạn không thể xóa một VPC đang có request `pending-acceptance` từ một VPC trong tài khoản khác. Trước hết bạn phải từ chối VPC peering connection request đó.

Khi bạn xóa một peering connection, trạng thái được đặt thành `Deleting` rồi `Deleted`. Sau khi bạn xóa một kết nối, nó không thể được chấp nhận, từ chối hoặc sửa. Để biết thêm về việc peering connection còn hiển thị trong bao lâu, xem [VPC peering connection lifecycle](../02%20-%20How%20peering%20connections%20work/02-00-vpc-peering-basics.md#vpc-peering-lifecycle).

**Để xóa VPC peering connection**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Peering connections**.
1. Chọn VPC peering connection.
1. Chọn **Actions**, **Delete peering connection**.
1. Khi được yêu cầu xác nhận, nhập **delete** rồi chọn **Delete**.

**Để xóa VPC peering connection bằng command line**

- [delete-vpc-peering-connection](https://docs.aws.amazon.com/cli/latest/reference/ec2/delete-vpc-peering-connection.html) (AWS CLI)
- [Remove-EC2VpcPeeringConnection](https://docs.aws.amazon.com/powershell/latest/reference/items/Remove-EC2VpcPeeringConnection.html) (AWS Tools for Windows PowerShell)

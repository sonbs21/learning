# Accept or reject a VPC peering connection

> Nguồn: **Amazon VPC Peering Guide — Accept or reject a VPC peering connection**
> <https://docs.aws.amazon.com/vpc/latest/peering/accept-vpc-peering-connection.html>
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

VPC peering connection đang ở trạng thái `pending-acceptance` phải được chủ sở hữu accepter VPC chấp nhận thì mới được kích hoạt. Để biết thêm về trạng thái `Deleted` của peering connection, xem [VPC peering connection lifecycle](../02%20-%20How%20peering%20connections%20work/02-00-vpc-peering-basics.md#vpc-peering-lifecycle). Bạn không thể chấp nhận một VPC peering connection request mà chính bạn đã gửi tới tài khoản AWS khác. Để tạo VPC peering connection giữa các VPC trong cùng một tài khoản AWS, bạn có thể tự tạo và tự chấp nhận request.

Bạn có thể từ chối bất kỳ VPC peering connection request nào bạn nhận được đang ở trạng thái `pending-acceptance`. Bạn chỉ nên chấp nhận VPC peering connection từ các tài khoản AWS mà bạn biết và tin cậy; bạn có thể từ chối mọi request không mong muốn. Để biết thêm về trạng thái `Rejected` của peering connection, xem [VPC peering connection lifecycle](../02%20-%20How%20peering%20connections%20work/02-00-vpc-peering-basics.md#vpc-peering-lifecycle).

> **Quan trọng**
>
> Không chấp nhận VPC peering connection từ các tài khoản AWS lạ. Một người dùng có ý đồ xấu có thể đã gửi cho bạn một VPC peering connection request để có được quyền truy cập mạng trái phép vào VPC của bạn. Việc này gọi là peer phishing. Bạn có thể yên tâm từ chối các VPC peering connection request không mong muốn mà không có rủi ro requester truy cập được thông tin nào về tài khoản AWS hoặc VPC của bạn. Để biết thêm thông tin, xem [Accept or reject a VPC peering connection](03-02-accept-vpc-peering-connection.md). Bạn cũng có thể bỏ qua request và để nó hết hạn; mặc định, request hết hạn sau 7 ngày.

**Để chấp nhận hoặc từ chối peering connection bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Dùng Region selector để chọn Region của accepter VPC.
1. Trong navigation pane, chọn **Peering connections**.
1. Để từ chối một peering connection, chọn VPC peering connection rồi chọn **Actions**, **Reject request**. Khi được yêu cầu xác nhận, chọn **Reject request**.
1. Để chấp nhận một peering connection, chọn VPC peering connection đang chờ (trạng thái là `pending-acceptance`) rồi chọn **Actions**, **Accept request**. Để biết thêm về các trạng thái trong vòng đời của peering connection, xem [VPC peering connection lifecycle](../02%20-%20How%20peering%20connections%20work/02-00-vpc-peering-basics.md#vpc-peering-lifecycle).

   Nếu không có VPC peering connection nào đang chờ, kiểm tra xem bạn đã chọn đúng Region của accepter VPC chưa.
1. Khi được yêu cầu xác nhận, chọn **Accept request**.
1. Chọn **Modify my route tables now** để thêm một route vào route table của VPC, nhờ đó bạn gửi và nhận được lưu lượng qua peering connection. Để biết thêm thông tin, xem [Update your route tables for a VPC peering connection](03-03-vpc-peering-routing.md).

**Để chấp nhận peering connection bằng command line**

- [accept-vpc-peering-connection](https://docs.aws.amazon.com/cli/latest/reference/ec2/accept-vpc-peering-connection.html) (AWS CLI)
- [Approve-EC2VpcPeeringConnection](https://docs.aws.amazon.com/powershell/latest/reference/items/Approve-EC2VpcPeeringConnection.html) (AWS Tools for Windows PowerShell)

**Để từ chối peering connection bằng command line**

- [reject-vpc-peering-connection](https://docs.aws.amazon.com/cli/latest/reference/ec2/reject-vpc-peering-connection.html) (AWS CLI)
- [Deny-EC2VpcPeeringConnection](https://docs.aws.amazon.com/powershell/latest/reference/items/Deny-EC2VpcPeeringConnection.html) (AWS Tools for Windows PowerShell)

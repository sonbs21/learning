# Delete an internet gateway

> Nguồn: **Amazon VPC User Guide — Delete an internet gateway**
> <https://docs.aws.amazon.com/vpc/latest/userguide/delete-igw.html>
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

Nếu không còn cần truy cập internet cho một VPC, bạn có thể tháo internet gateway khỏi VPC rồi xóa nó. Bạn không thể xóa internet gateway nếu nó vẫn đang gắn vào một VPC. Bạn không thể tháo internet gateway nếu VPC có các tài nguyên liên kết với địa chỉ public IP hoặc Elastic IP.

**Tháo internet gateway khỏi VPC bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Internet gateways**.
1. Tích checkbox của internet gateway.
1. Để gắn, chọn **Actions**, Attach to VPC, chọn một VPC khả dụng, rồi chọn **Attach internet gateway**.
1. Để tháo, chọn **Actions**, **Detach from VPC** rồi chọn **Detach internet gateway**. Khi được yêu cầu xác nhận, chọn **Detach internet gateway**.

**Mô tả các internet gateway, gồm cả attachment, bằng dòng lệnh**

- [describe-internet-gateways](https://docs.aws.amazon.com/cli/latest/reference/ec2/describe-internet-gateways.html) (AWS CLI)
- [Get-EC2InternetGateway](https://docs.aws.amazon.com/powershell/latest/reference/items/Get-EC2InternetGateway.html) (AWS Tools for Windows PowerShell)

**Tháo internet gateway khỏi VPC bằng dòng lệnh**

- [detach-internet-gateway](https://docs.aws.amazon.com/cli/latest/reference/ec2/detach-internet-gateway.html) (AWS CLI)
- [Dismount-EC2InternetGateway](https://docs.aws.amazon.com/powershell/latest/reference/items/Dismount-EC2InternetGateway.html) (AWS Tools for Windows PowerShell)

**Xóa internet gateway bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Internet gateways**.
1. Tích checkbox của internet gateway.
1. Chọn **Actions**, **Delete internet gateway**.
1. Khi được yêu cầu xác nhận, nhập **delete**, rồi chọn **Delete internet gateway**.

**Xóa internet gateway bằng dòng lệnh**

- [delete-internet-gateway](https://docs.aws.amazon.com/cli/latest/reference/ec2/delete-internet-gateway.html) (AWS CLI)
- [Remove-EC2InternetGateway](https://docs.aws.amazon.com/powershell/latest/reference/items/Remove-EC2InternetGateway.html) (AWS Tools for Windows PowerShell)

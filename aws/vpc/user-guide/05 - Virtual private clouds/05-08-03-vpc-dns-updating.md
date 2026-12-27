# View and update DNS attributes for your VPC

> Nguồn: **Amazon VPC User Guide — View and update DNS attributes for your VPC**
> <https://docs.aws.amazon.com/vpc/latest/userguide/vpc-dns-updating.html>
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

Bạn có thể xem và cập nhật các thuộc tính hỗ trợ DNS của VPC bằng Amazon VPC console. Các thiết lập này kiểm soát việc instance có nhận public DNS hostname hay không và Amazon DNS server có phân giải được tên private DNS của bạn hay không. Cấu hình đúng các thuộc tính này là điều thiết yếu để đảm bảo giao tiếp thông suốt trong VPC.

**Xem và cập nhật hỗ trợ DNS của VPC bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Your VPCs**.
1. Tích checkbox của VPC.
1. Xem thông tin trong **Details**. Trong ví dụ này, cả **DNS hostnames** và **DNS resolution** đều được bật.

![Tab DNS Settings.](https://docs.aws.amazon.com/vpc/latest/userguide/images/dns-settings.png)

5. Để cập nhật các thiết lập này, chọn **Actions** rồi chọn **Edit VPC settings**. Chọn hoặc bỏ chọn **Enable** ở thuộc tính DNS tương ứng rồi chọn **Save changes**.

**Xem hỗ trợ DNS của VPC bằng dòng lệnh**

- [describe-vpc-attribute](https://docs.aws.amazon.com/cli/latest/reference/ec2/describe-vpc-attribute.html) (AWS CLI)
- [Get-EC2VpcAttribute](https://docs.aws.amazon.com/powershell/latest/reference/items/Get-EC2VpcAttribute.html) (AWS Tools for Windows PowerShell)

**Cập nhật hỗ trợ DNS của VPC bằng dòng lệnh**

- [modify-vpc-attribute](https://docs.aws.amazon.com/cli/latest/reference/ec2/modify-vpc-attribute.html) (AWS CLI)
- [Edit-EC2VpcAttribute](https://docs.aws.amazon.com/powershell/latest/reference/items/Edit-EC2VpcAttribute.html) (AWS Tools for Windows PowerShell)

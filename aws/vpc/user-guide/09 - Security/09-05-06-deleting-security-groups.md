# Delete a security group

> Nguồn: **Amazon VPC User Guide — Delete a security group**
> <https://docs.aws.amazon.com/vpc/latest/userguide/deleting-security-groups.html>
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

Khi không còn dùng một security group do bạn tạo, bạn có thể xóa nó.

**Yêu cầu**

- Security group không được liên kết với tài nguyên nào.
- Security group không được bị tham chiếu bởi một quy tắc trong security group khác.
- Security group không được là default security group của VPC.

**Xóa security group bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Security groups**.
1. Chọn security group rồi chọn **Actions**, **Delete security groups**.
1. Nếu bạn chọn nhiều security group, bạn được yêu cầu xác nhận. Nếu một số security group không xóa được, AWS hiển thị trạng thái của từng security group, cho biết nó có bị xóa hay không. Để xác nhận xóa, nhập **Delete**.
1. Chọn **Delete**.

**Xóa security group bằng AWS CLI**

Dùng lệnh [delete-security-group](https://docs.aws.amazon.com/cli/latest/reference/ec2/delete-security-group.html).

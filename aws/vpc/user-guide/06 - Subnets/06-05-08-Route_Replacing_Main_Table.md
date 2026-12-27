# Replace the main route table

> Nguồn: **Amazon VPC User Guide — Replace the main route table**
> <https://docs.aws.amazon.com/vpc/latest/userguide/Route_Replacing_Main_Table.html>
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

Phần này mô tả cách đổi bảng nào là main route table trong VPC.

**Thay main route table bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Route tables**, rồi chọn main route table mới.
1. Chọn **Actions**, **Set main route table**.
1. Khi được yêu cầu xác nhận, nhập **set**, rồi chọn **OK**.

**Thay main route table bằng AWS CLI**

- Dùng lệnh [replace-route-table-association](https://docs.aws.amazon.com/cli/latest/reference/ec2/replace-route-table-association.html).

Quy trình sau mô tả cách gỡ một liên kết tường minh giữa subnet và main route table. Kết quả là một liên kết ngầm định giữa subnet và main route table. Quy trình này giống như khi hủy liên kết bất kỳ subnet nào khỏi bất kỳ route table nào.

**Gỡ một liên kết tường minh với main route table**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Route tables**, rồi chọn route table.
1. Từ tab **Subnet associations**, chọn **Edit subnet associations**.
1. Bỏ tích checkbox của subnet.
1. Chọn **Save associations**.

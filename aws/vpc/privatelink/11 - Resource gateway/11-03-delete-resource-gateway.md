# Delete a resource gateway in VPC Lattice

> Nguồn: **AWS PrivateLink Guide — Delete a resource gateway in VPC Lattice**
> <https://docs.aws.amazon.com/vpc/latest/privatelink/delete-resource-gateway.html>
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

Dùng console để xóa resource gateway.

**Để xóa resource gateway bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, dưới **PrivateLink and Lattice**, chọn **Resource gateways**.
1. Chọn checkbox của resource gateway bạn muốn xóa rồi chọn **Actions**, **Delete**. Khi được yêu cầu xác nhận, nhập **confirm** rồi chọn **Delete**.

**Để xóa resource gateway bằng AWS CLI**

Dùng lệnh [delete-resource-gateway](https://docs.aws.amazon.com/cli/latest/reference/vpc-lattice/delete-resource-gateway.html).

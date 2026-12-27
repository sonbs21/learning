# Delete an interface endpoint

> Nguồn: **AWS PrivateLink Guide — Delete an interface endpoint**
> <https://docs.aws.amazon.com/vpc/latest/privatelink/delete-interface-endpoint.html>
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

Khi không còn dùng một VPC endpoint, bạn có thể xóa nó. Xóa interface endpoint cũng xóa luôn các endpoint network interface của nó.

**Để xóa interface endpoint bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Endpoints**.
1. Chọn interface endpoint.
1. Chọn **Actions**, **Delete VPC endpoints**.
1. Khi được yêu cầu xác nhận, nhập **delete**.
1. Chọn **Delete**.

**Để xóa interface endpoint bằng command line**

- [delete-vpc-endpoints](https://docs.aws.amazon.com/cli/latest/reference/ec2/delete-vpc-endpoints.html) (AWS CLI)
- [Remove-EC2VpcEndpoint](https://docs.aws.amazon.com/powershell/latest/reference/items/Remove-EC2VpcEndpoint.html) (AWS Tools for Windows PowerShell)

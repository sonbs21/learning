# Manage service-network endpoints

> Nguồn: **AWS PrivateLink Guide — Manage service-network endpoints**
> <https://docs.aws.amazon.com/vpc/latest/privatelink/manage-sn-endpoint.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Xóa endpoint](#1-xóa-endpoint)
2. [Cập nhật service-network endpoint](#2-cập-nhật-service-network-endpoint)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Sau khi tạo một service-network endpoint, bạn có thể sửa security group, subnet (chỉ thêm), thiết lập private DNS hoặc tag của nó.

---

<a id="delete-sn-endpoint"></a>

## 1. Xóa endpoint

**📘 Theo docs AWS**

Khi không còn dùng một VPC endpoint, bạn có thể xóa nó.

**Để xóa endpoint bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Endpoints**.
1. Chọn service-network endpoint.
1. Chọn **Actions**, **Delete VPC endpoints**.
1. Khi được yêu cầu xác nhận, nhập **delete**.
1. Chọn **Delete**.

**Để xóa endpoint bằng command line**

- [delete-vpc-endpoints](https://docs.aws.amazon.com/cli/latest/reference/ec2/delete-vpc-endpoints.html) (AWS CLI)
- [Remove-EC2VpcEndpoint](https://docs.aws.amazon.com/powershell/latest/reference/items/Remove-EC2VpcEndpoint.html) (AWS Tools for Windows PowerShell)

---

<a id="update-sn-endpoint"></a>

## 2. Cập nhật service-network endpoint

**📘 Theo docs AWS**

Bạn có thể cập nhật một VPC endpoint.

**Để cập nhật endpoint bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Endpoints**.
1. Chọn endpoint.
1. Chọn **Actions**, rồi chọn tùy chọn phù hợp.
1. Làm theo các bước trên console để gửi cập nhật.

**Để cập nhật endpoint bằng command line**

- [modify-vpc-endpoint](https://docs.aws.amazon.com/cli/latest/reference/ec2/modify-vpc-endpoint.html) (AWS CLI)
- [Edit-EC2VpcEndpoint](https://docs.aws.amazon.com/powershell/latest/reference/items/Edit-EC2VpcEndpoint.html) (AWS Tools for Windows PowerShell)

Ví dụ sau thêm một subnet vào một service-network endpoint hiện có. Hãy thêm subnet trong một request riêng, không kèm thay đổi khác. Bạn không thể gỡ subnet khỏi service-network endpoint.

```
aws ec2 modify-vpc-endpoint \
  --vpc-endpoint-id vpce-0123456789abcdef0 \
  --add-subnet-ids subnet-0abc1234def567890
```

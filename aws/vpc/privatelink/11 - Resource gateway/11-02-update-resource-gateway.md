# Update a resource gateway in VPC Lattice

> Nguồn: **AWS PrivateLink Guide — Update a resource gateway in VPC Lattice**
> <https://docs.aws.amazon.com/vpc/latest/privatelink/update-resource-gateway.html>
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

Sau khi tạo một resource gateway, bạn có thể cập nhật security group và thiết lập Resource Config DNS Resolution của nó.

**Để cập nhật resource gateway bằng AWS CLI**

Dùng lệnh `update-resource-gateway`. Hãy đổi DNS resolution trong một request riêng, không kèm thay đổi khác. Việc cập nhật là bất đồng bộ: trạng thái của resource gateway là `UPDATE_IN_PROGRESS`, rồi `ACTIVE`. Nếu cập nhật thất bại, trạng thái là `UPDATE_FAILED` và thiết lập quay về giá trị trước đó. Ví dụ sau đổi DNS resolution sang `IN_VPC`.

```
aws vpc-lattice update-resource-gateway \
  --resource-gateway-identifier rgw-0123456789abcdef0 \
  --resource-config-dns-resolution IN_VPC
```

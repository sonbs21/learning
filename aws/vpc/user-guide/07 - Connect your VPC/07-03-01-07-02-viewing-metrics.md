# View NAT gateway CloudWatch metrics

> Nguồn: **Amazon VPC User Guide — View NAT gateway CloudWatch metrics**
> <https://docs.aws.amazon.com/vpc/latest/userguide/viewing-metrics.html>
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

NAT gateway metric được gửi tới CloudWatch theo chu kỳ 1 phút. Các metric được nhóm trước hết theo service namespace, rồi theo các tổ hợp dimension có thể có trong mỗi namespace. Bạn có thể xem metric của NAT gateway như sau.

**Xem metric bằng CloudWatch console**

1. Mở CloudWatch console tại [https://console.aws.amazon.com/cloudwatch/](https://console.aws.amazon.com/cloudwatch/).
1. Trong navigation pane, chọn **Metrics**, **All metrics**.
1. Chọn metric namespace **NATGateway**.
1. Chọn một metric dimension.

**Xem metric bằng AWS CLI**

Tại dấu nhắc lệnh, dùng lệnh sau để liệt kê các metric có sẵn cho dịch vụ NAT gateway.

```
aws cloudwatch list-metrics --namespace "AWS/NATGateway"
```

# Modify the IP addressing attributes of your subnet

> Nguồn: **Amazon VPC User Guide — Modify the IP addressing attributes of your subnet**
> <https://docs.aws.amazon.com/vpc/latest/userguide/subnet-public-ip.html>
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

Theo mặc định, các nondefault subnet có thuộc tính đánh địa chỉ public IPv4 là `false`, và các default subnet có thuộc tính này là `true`. Ngoại lệ là nondefault subnet do launch instance wizard của Amazon EC2 tạo — wizard đặt thuộc tính này thành `true`. Bạn có thể sửa thuộc tính này bằng Amazon VPC console.

Theo mặc định, mọi subnet có thuộc tính đánh địa chỉ IPv6 là `false`. Bạn có thể sửa thuộc tính này bằng Amazon VPC console. Nếu bạn bật thuộc tính đánh địa chỉ IPv6 cho subnet, các network interface tạo trong subnet nhận một địa chỉ IPv6 từ dải của subnet. Các instance khởi chạy vào subnet nhận một địa chỉ IPv6 trên network interface chính.

Subnet của bạn phải có IPv6 CIDR block liên kết.

> **Lưu ý**
>
> Nếu bạn bật tính năng đánh địa chỉ IPv6 cho subnet, network interface hoặc instance chỉ nhận được địa chỉ IPv6 nếu nó được tạo bằng phiên bản `2016-11-15` trở lên của Amazon EC2 API. Amazon EC2 console dùng phiên bản API mới nhất.

**Sửa hành vi đánh địa chỉ IP của subnet**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Subnets**.
1. Chọn subnet rồi chọn **Actions**, **Edit subnet settings**.
1. Checkbox **Enable auto-assign public IPv4 address**, nếu được tích, yêu cầu một địa chỉ public IPv4 cho mọi instance khởi chạy vào subnet đã chọn. Tích hoặc bỏ tích checkbox theo nhu cầu, rồi chọn **Save**.
1. Checkbox **Enable auto-assign IPv6 address**, nếu được tích, yêu cầu một địa chỉ IPv6 cho mọi network interface tạo trong subnet đã chọn. Tích hoặc bỏ tích checkbox theo nhu cầu, rồi chọn **Save**.

**Sửa thuộc tính của subnet bằng AWS CLI**

Dùng lệnh [modify-subnet-attribute](https://docs.aws.amazon.com/cli/latest/reference/ec2/modify-subnet-attribute.html).

**💡 Giải thích thêm**

| Subnet | Tự gán public IPv4 | Tự gán IPv6 |
| --- | --- | --- |
| Default subnet | `true` | `false` |
| Nondefault subnet | `false` | `false` |
| Nondefault subnet do launch instance wizard của EC2 tạo | `true` | `false` |

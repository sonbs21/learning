# Redirect VPC traffic to a security appliance

> Nguồn: **Amazon VPC User Guide — Redirect VPC traffic to a security appliance**
> <https://docs.aws.amazon.com/vpc/latest/userguide/working-with-routing-console.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Tạo route bằng middlebox routing wizard](#1-tạo-route-bằng-middlebox-routing-wizard)
2. [Sửa các middlebox route](#2-sửa-các-middlebox-route)
3. [Xóa cấu hình của middlebox routing wizard](#3-xóa-cấu-hình-của-middlebox-routing-wizard)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Middlebox routing wizard có sẵn trong Amazon VPC console.

---

<a id="creating-routing-console"></a>

## 1. Tạo route bằng middlebox routing wizard

**📘 Theo docs AWS**

**Tạo route bằng middlebox routing wizard**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Your VPCs**.
1. Chọn VPC, rồi chọn **Actions**, **Manage middlebox routes**.
1. Chọn **Create routes**.
1. Trên trang **Specify routes**, làm như sau:
   - Với **Source**, chọn nguồn của traffic. Nếu chọn một virtual private gateway, với **Destination IPv4 CIDR**, nhập CIDR cho traffic on-premises đi vào VPC từ virtual private gateway.
   - Với **Middlebox**, chọn network interface ID liên kết với middlebox appliance, hoặc khi dùng Gateway Load Balancer endpoint, chọn VPC endpoint ID.
   - Với **Destination subnet**, chọn subnet đích.
1. (Tùy chọn) Để thêm một subnet đích khác, chọn **Add additional subnet**, rồi làm như sau:
   - Với **Middlebox**, chọn network interface ID liên kết với middlebox appliance, hoặc khi dùng Gateway Load Balancer endpoint, chọn VPC endpoint ID.

     Bạn phải dùng cùng một middlebox appliance cho nhiều subnet.
   - Với **Destination subnet**, chọn subnet đích.
1. (Tùy chọn) Để thêm một source khác, chọn **Add source**, rồi lặp lại các bước trước.
1. Chọn **Next**.
1. Trên trang **Review and create**, kiểm tra các route rồi chọn **Create routes**.

---

<a id="modify-route"></a>

## 2. Sửa các middlebox route

**📘 Theo docs AWS**

Bạn có thể sửa cấu hình route bằng cách đổi gateway, middlebox hoặc subnet đích.

Khi bạn thực hiện bất kỳ thay đổi nào, middlebox routing wizard tự động thực hiện các thao tác sau:

- Tạo route table mới cho gateway, middlebox và subnet đích.
- Thêm các route cần thiết vào các route table mới.
- Hủy liên kết các route table hiện tại mà middlebox routing wizard đã liên kết với các tài nguyên.
- Liên kết các route table mới do middlebox routing wizard tạo với các tài nguyên.

**Sửa middlebox route bằng middlebox routing wizard**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Your VPCs**.
1. Chọn VPC, rồi chọn **Actions**, **Manage middlebox routes**.
1. Chọn **Edit routes**.
1. Để đổi gateway, với **Source**, chọn gateway mà traffic đi vào VPC qua đó. Nếu chọn một virtual private gateway, với **Destination IPv4 CIDR**, nhập CIDR của subnet đích.
1. Để thêm một subnet đích khác, chọn **Add additional subnet**, rồi làm như sau:
   - Với **Middlebox**, chọn network interface ID liên kết với middlebox appliance, hoặc khi dùng Gateway Load Balancer endpoint, chọn VPC endpoint ID.

     Bạn phải dùng cùng một middlebox appliance cho nhiều subnet.
   - Với **Destination subnet**, chọn subnet đích.
1. Chọn **Next**.
1. Trên trang **Review and update**, danh sách các route table và route sẽ được middlebox routing wizard tạo được hiển thị. Kiểm tra các route, rồi trong hộp thoại xác nhận, chọn **Update routes**.

---

<a id="deleting-routing-console"></a>

## 3. Xóa cấu hình của middlebox routing wizard

**📘 Theo docs AWS**

Nếu không muốn dùng cấu hình của middlebox routing wizard nữa, bạn phải tự xóa các route table.

**Xóa cấu hình của middlebox routing wizard**

1. Xem các route table của middlebox routing wizard.

   Sau khi bạn thực hiện thao tác, các route table do middlebox routing wizard tạo được hiển thị trên một trang route table riêng.
1. Xóa từng route table được hiển thị.

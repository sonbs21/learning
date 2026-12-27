# Viewing and updating permissions in the execution role

> Nguồn: **AWS Lambda Developer Guide — Viewing and updating permissions in the execution role**
> <https://docs.aws.amazon.com/lambda/latest/dg/permissions-executionrole-update.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Xem execution role của function](#1-xem-execution-role-của-function)
2. [Cập nhật execution role của function](#2-cập-nhật-execution-role-của-function)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Chủ đề này trình bày cách bạn có thể xem và cập nhật [execution role](03-23-01-00-lambda-intro-execution-role.md) của function.

## 1. Xem execution role của function

**📘 Theo docs AWS**

Để xem execution role của một function, dùng Lambda console.

**Để xem execution role của function (console), làm theo:**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn tên một function.
3. Chọn **Configuration**, rồi chọn **Permissions**.
4. Trong **Execution role**, bạn có thể xem role hiện đang được dùng làm execution role của function. Để tiện lợi, bạn có thể xem mọi tài nguyên và action mà function có thể truy cập trong phần **Resource summary**. Bạn cũng có thể chọn một service từ danh sách dropdown để xem mọi quyền liên quan tới service đó.

## 2. Cập nhật execution role của function

**📘 Theo docs AWS**

Bạn có thể thêm hoặc bớt quyền trong execution role của function bất cứ lúc nào, hoặc cấu hình function dùng một role khác. Nếu function cần truy cập bất kỳ service hoặc tài nguyên nào khác, bạn phải thêm các quyền cần thiết vào execution role.

Khi thêm quyền cho function, hãy thực hiện cả một cập nhật nhỏ cho code hoặc cấu hình của nó. Việc này buộc các instance đang chạy của function, vốn có credential đã cũ, phải dừng và được thay thế.

Để cập nhật execution role của một function, bạn có thể dùng Lambda console.

**Để cập nhật execution role của function (console), làm theo:**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn tên một function.
3. Chọn **Configuration**, rồi chọn **Permissions**.
4. Trong **Execution role**, chọn **Edit**.
5. Nếu bạn muốn cập nhật function để dùng một role khác làm execution role, chọn role mới trong menu dropdown dưới **Existing role**.

> **Lưu ý**
>
> Nếu bạn muốn cập nhật các quyền bên trong một execution role có sẵn, bạn chỉ có thể làm việc đó trong AWS Identity and Access Management (IAM) console.

   Nếu bạn muốn tạo một role mới để dùng làm execution role, chọn **Create a new role from AWS policy templates** trong **Execution role**. Sau đó, nhập một tên cho role mới trong **Role name**, và chỉ định các policy bạn muốn gắn vào role mới trong **Policy templates**.

6. Chọn **Save**.

**💡 Giải thích thêm**

"Cập nhật nhỏ" có thể đơn giản là sửa phần mô tả hoặc thêm một biến môi trường. Hãy thử cách này khi bạn vừa thêm quyền mà function vẫn báo `AccessDenied`.

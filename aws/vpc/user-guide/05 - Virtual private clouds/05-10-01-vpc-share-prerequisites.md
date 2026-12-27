# Shared subnet prerequisites

> Nguồn: **Amazon VPC User Guide — Shared subnet prerequisites**
> <https://docs.aws.amazon.com/vpc/latest/userguide/vpc-share-prerequisites.html>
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

Phần này nêu các điều kiện tiên quyết để làm việc với shared subnet:

- Tài khoản của VPC owner và participant phải do AWS Organizations quản lý.
- Bạn phải bật chia sẻ tài nguyên trong AWS RAM console từ management account của tổ chức. Để biết thêm thông tin, xem [Enable resource sharing within AWS Organizations](https://docs.aws.amazon.com/ram/latest/userguide/getting-started-sharing.html#getting-started-sharing-orgs) trong *AWS RAM User Guide*.
- Bạn phải tạo một resource share. Bạn có thể chỉ định các subnet cần chia sẻ khi tạo resource share, hoặc thêm subnet vào resource share sau bằng quy trình ở phần tiếp theo. Để biết thêm thông tin, xem [Create a resource share](https://docs.aws.amazon.com/ram/latest/userguide/getting-started-sharing.html#getting-started-sharing-create) trong *AWS RAM User Guide*.

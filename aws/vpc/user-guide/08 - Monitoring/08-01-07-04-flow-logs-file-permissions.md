# Amazon S3 log file permissions

> Nguồn: **Amazon VPC User Guide — Amazon S3 log file permissions**
> <https://docs.aws.amazon.com/vpc/latest/userguide/flow-logs-file-permissions.html>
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

Ngoài các bucket policy bắt buộc, Amazon S3 dùng access control list (ACL) để quản lý quyền truy cập các log file do flow log tạo. Mặc định, chủ sở hữu bucket có quyền `FULL_CONTROL` trên mỗi log file. Log delivery owner, nếu khác chủ sở hữu bucket, không có quyền nào. Log delivery account có quyền `READ` và `WRITE`. Để biết thêm thông tin, xem [Access control list (ACL) overview](https://docs.aws.amazon.com/AmazonS3/latest/userguide/acl-overview.html) trong *Amazon S3 User Guide*.

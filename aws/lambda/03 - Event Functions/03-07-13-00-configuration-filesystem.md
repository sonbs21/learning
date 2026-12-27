# Configuring file system access for Lambda Event Functions

> Nguồn: **AWS Lambda Developer Guide — Configuring file system access for Lambda Event Functions**
> <https://docs.aws.amazon.com/lambda/latest/dg/configuration-filesystem.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể cấu hình Lambda function mount một file system vào một thư mục cục bộ. Lambda hỗ trợ các loại file system sau:

- **[Amazon Elastic File System (Amazon EFS)](03-07-13-01-configuration-filesystem-efs.md)** – File system serverless tự động scale theo workload của bạn.
- **[Amazon S3 Files](03-07-13-02-configuration-filesystem-s3files.md)** – File system serverless để mount Amazon S3 bucket của bạn. Amazon S3 Files cho phép truy cập các Amazon S3 object như file, bằng các thao tác file system chuẩn như đọc và ghi trên local mount path.

> **Lưu ý**
>
> Một Lambda function có thể dùng Amazon EFS hoặc Amazon S3 Files, nhưng không dùng được cả hai. Nếu function đã được cấu hình với một loại file system, bạn phải gỡ nó trước khi cấu hình loại kia.

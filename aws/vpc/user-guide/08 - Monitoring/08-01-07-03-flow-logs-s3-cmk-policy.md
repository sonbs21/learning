# Required key policy for use with SSE-KMS

> Nguồn: **Amazon VPC User Guide — Required key policy for use with SSE-KMS**
> <https://docs.aws.amazon.com/vpc/latest/userguide/flow-logs-s3-cmk-policy.html>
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

Bạn có thể bảo vệ dữ liệu trong Amazon S3 bucket bằng cách bật Server-Side Encryption with Amazon S3-Managed Keys (SSE-S3) hoặc Server-Side Encryption with KMS Keys (SSE-KMS) trên S3 bucket. Để biết thêm thông tin, xem [Protecting data using server-side encryption](https://docs.aws.amazon.com/AmazonS3/latest/userguide/serv-side-encryption.html) trong *Amazon S3 User Guide*.

Nếu chọn SSE-S3, không cần cấu hình thêm gì. Amazon S3 lo phần khóa mã hóa.

Nếu chọn SSE-KMS, bạn phải dùng customer managed key ARN. Nếu dùng key ID, bạn có thể gặp lỗi [LogDestination undeliverable](08-01-11-flow-logs-troubleshooting.md#flow-logs-troubleshooting-kms-id) khi tạo flow log. Ngoài ra, bạn phải cập nhật key policy của customer managed key để log delivery account ghi được vào S3 bucket. Để biết thêm về key policy bắt buộc khi dùng với SSE-KMS, xem [Amazon S3 bucket server-side encryption](https://docs.aws.amazon.com/AmazonCloudWatch/latest/logs/AWS-logs-and-resource-policy.html#AWS-logs-SSE-KMS-S3) trong *Amazon CloudWatch Logs User Guide*.

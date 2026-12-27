# Security model for Lambda SnapStart

> Nguồn: **AWS Lambda Developer Guide — Security model for Lambda SnapStart**
> <https://docs.aws.amazon.com/lambda/latest/dg/snapstart-security.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Nội dung](#0-nội-dung)

---

## 0. Nội dung

**📘 Theo docs AWS**

AWS Lambda SnapStart hỗ trợ mã hóa khi lưu trữ. Lambda mã hóa snapshot bằng một AWS KMS key. Mặc định, Lambda dùng một AWS managed key. Nếu hành vi mặc định này phù hợp với workflow của bạn, bạn không cần thiết lập gì thêm.

Nếu không, bạn có thể dùng tùy chọn `--kms-key-arn` trong lệnh [create-function](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/create-function.html) hoặc [update-function-configuration](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/update-function-configuration.html) để cung cấp một AWS KMS customer managed key. Bạn có thể làm vậy để kiểm soát việc xoay vòng KMS key hoặc để đáp ứng yêu cầu quản lý KMS key của tổ chức. Customer managed key phát sinh phí AWS KMS tiêu chuẩn. Để biết thêm thông tin, xem [AWS Key Management Service pricing](https://aws.amazon.com/kms/pricing/).

Nếu Event Function của bạn cũng là một durable function, customer managed key mã hóa snapshot SnapStart độc lập với customer managed key mã hóa dữ liệu durable execution. Để biết thêm thông tin, xem [Encrypting AWS Lambda durable execution data](03-12-07-durable-encryption.md).

Khi bạn xóa một function hoặc phiên bản function dùng SnapStart, mọi request `Invoke` tới function hoặc phiên bản function đó đều thất bại. Lambda gỡ mọi resource gắn với các snapshot đã xóa, tuân thủ General Data Protection Regulation (GDPR).

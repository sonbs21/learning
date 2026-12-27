# Identity-based IAM policies for Lambda

> Nguồn: **AWS Lambda Developer Guide — Identity-based IAM policies for Lambda**
> <https://docs.aws.amazon.com/lambda/latest/dg/access-control-identity-based.html>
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

Bạn có thể dùng identity-based policy trong AWS Identity and Access Management (IAM) để cấp cho người dùng trong account quyền truy cập Lambda. Identity-based policy có thể áp dụng cho user, user group hoặc role. Bạn cũng có thể cấp cho người dùng ở account khác quyền assume một role trong account của bạn và truy cập tài nguyên Lambda của bạn.

Lambda cung cấp các AWS managed policy cấp quyền truy cập các API action của Lambda và, trong một số trường hợp, quyền truy cập các AWS service khác dùng để phát triển và quản lý tài nguyên Lambda. Lambda cập nhật các managed policy này khi cần để đảm bảo người dùng có quyền truy cập các tính năng mới khi chúng được phát hành.

- [AWSLambda_FullAccess](https://docs.aws.amazon.com/aws-managed-policy/latest/reference/AWSLambda_FullAccess.html) – Cấp toàn quyền với các Lambda action và các AWS service khác dùng để phát triển và bảo trì tài nguyên Lambda.
- [AWSLambda_ReadOnlyAccess](https://docs.aws.amazon.com/aws-managed-policy/latest/reference/AWSLambda_ReadOnlyAccess.html) – Cấp quyền chỉ đọc với tài nguyên Lambda.
- [AWSLambdaRole](https://docs.aws.amazon.com/aws-managed-policy/latest/reference/AWSLambdaRole.html) – Cấp quyền invoke Event Function.

AWS managed policy cấp quyền cho các API action mà không giới hạn những Lambda function hoặc layer mà người dùng có thể sửa. Để kiểm soát chi tiết hơn, bạn có thể tạo policy riêng giới hạn phạm vi quyền của người dùng. Để biết cách cấp quyền truy cập layer, xem [Granting users access to a Lambda layer](03-23-02-01-02-permissions-user-layer.md).

**Các trang con**

- [Granting users access to an Event Function](03-23-02-01-01-permissions-user-function.md)
- [Granting users access to a Lambda layer](03-23-02-01-02-permissions-user-layer.md)

**💡 Giải thích thêm**

`AWSLambdaRole` là policy cho **người gọi** (cấp quyền invoke), không phải execution role của function dù tên nghe rất giống. Policy cơ bản cho execution role là `AWSLambdaBasicExecutionRole`.

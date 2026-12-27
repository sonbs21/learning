# Granting other AWS entities access to your Event Functions

> Nguồn: **AWS Lambda Developer Guide — Granting other AWS entities access to your Event Functions**
> <https://docs.aws.amazon.com/lambda/latest/dg/permissions-granting-access.html>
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

Để cho các AWS account, organization và service khác quyền truy cập tài nguyên Lambda của bạn, bạn có một số lựa chọn:

- Bạn có thể dùng [identity-based policy](03-23-02-01-00-access-control-identity-based.md) để cấp cho người dùng khác quyền truy cập tài nguyên Lambda. Identity-based policy có thể áp dụng trực tiếp cho người dùng, hoặc cho các group và role gắn với một người dùng.
- Bạn có thể dùng [resource-based policy](03-23-02-02-00-access-control-resource-based.md) để cho các account và AWS service khác quyền truy cập tài nguyên Lambda. Khi một người dùng cố truy cập một tài nguyên Lambda, Lambda xét cả identity-based policy của người dùng và resource-based policy của tài nguyên. Khi một AWS service như Amazon Simple Storage Service (Amazon S3) gọi Lambda function, Lambda chỉ xét resource-based policy.
- Bạn có thể dùng mô hình [attribute-based access control (ABAC)](03-23-02-03-00-attribute-based-access-control.md) để kiểm soát quyền truy cập Lambda function. Với ABAC, bạn có thể gắn tag vào một Lambda function, truyền tag trong một số API request, hoặc gắn tag vào IAM principal thực hiện request. Chỉ định cùng các tag đó trong phần tử condition của một IAM policy để kiểm soát quyền truy cập function.

Để giúp bạn tinh chỉnh quyền theo hướng least-privilege, Lambda cung cấp thêm một số condition mà bạn có thể đưa vào policy. Để biết thêm thông tin, xem [Fine-tuning the Resources and Conditions sections of policies](03-23-02-04-lambda-api-permissions-ref.md).

**💡 Giải thích thêm**

- **Identity-based**: gắn vào *người gọi*, trả lời "người này được làm gì?".
- **Resource-based**: gắn vào *function*, trả lời "ai được gọi function này?".
- **ABAC**: không phải loại policy thứ ba, mà là cách viết policy dựa trên tag thay vì liệt kê ARN.

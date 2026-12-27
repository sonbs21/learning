# Creating code signing configurations for Lambda

> Nguồn: **AWS Lambda Developer Guide — Creating code signing configurations for Lambda**
> <https://docs.aws.amazon.com/lambda/latest/dg/configuration-codesigning-create.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Điều kiện cần của cấu hình](#1-điều-kiện-cần-của-cấu-hình)
2. [Tạo code signing configuration](#2-tạo-code-signing-configuration)
3. [Bật code signing cho một function](#3-bật-code-signing-cho-một-function)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Để bật code signing cho một function, bạn tạo một *code signing configuration* và gắn nó vào function. Một code signing configuration định nghĩa danh sách các signing profile được cho phép và hành động policy cần thực hiện nếu bất kỳ bước kiểm tra nào thất bại.

> **Lưu ý**
>
> Các function được định nghĩa dưới dạng container image không hỗ trợ code signing.

## 1. Điều kiện cần của cấu hình

**📘 Theo docs AWS**

Trước khi có thể cấu hình code signing cho một Lambda function, dùng AWS Signer để làm các việc sau:

- Tạo một hoặc nhiều [signing profile](https://docs.aws.amazon.com/signer/latest/developerguide/signing-profiles.html).
- Dùng một signing profile để [tạo một code package đã ký cho function](https://docs.aws.amazon.com/signer/latest/developerguide/lambda-workflow.html).

## 2. Tạo code signing configuration

**📘 Theo docs AWS**

Một code signing configuration định nghĩa danh sách các signing profile được cho phép và policy xác thực chữ ký.

Để tạo một code signing configuration (console), làm theo:

1. Mở [trang Code signing configurations](https://console.aws.amazon.com/lambda/home#/code-signing-configurations) của Lambda console.
2. Chọn **Create configuration**.
3. Với **Description**, nhập một tên mô tả cho cấu hình.
4. Dưới **Signing profiles**, thêm tối đa 20 signing profile vào cấu hình.
   1. Với **Signing profile version ARN**, chọn Amazon Resource Name (ARN) của một phiên bản profile, hoặc nhập ARN.
   2. Để thêm một signing profile nữa, chọn **Add signing profiles**.
5. Dưới **Signature validation policy**, chọn **Warn** hoặc **Enforce**.
6. Chọn **Create configuration**.

## 3. Bật code signing cho một function

**📘 Theo docs AWS**

Để bật code signing cho một function, thêm một code signing configuration vào function.

> **Quan trọng**
>
> Code signing configuration chỉ ngăn các lần deploy mới của code chưa ký. Nếu bạn thêm một code signing configuration vào một function có sẵn chứa code chưa ký, code đó tiếp tục chạy cho tới khi bạn deploy một code package mới.

Để liên kết một code signing configuration với một function (console), làm theo:

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn function bạn muốn bật code signing.
3. Mở tab **Configuration**.
4. Cuộn xuống và chọn **Code signing**.
5. Chọn **Edit**.
6. Trong **Edit code signing**, chọn một code signing configuration cho function này.
7. Chọn **Save**.

**💡 Giải thích thêm**

Một code signing configuration dùng chung được cho nhiều function. Sau khi bật cho một function đang chạy, hãy deploy lại bằng gói đã ký, vì code cũ chưa ký vẫn tiếp tục chạy.

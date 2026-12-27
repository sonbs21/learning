# Create an alias for a Lambda Event Function

> Nguồn: **AWS Lambda Developer Guide — Create an alias for a Lambda Event Function**
> <https://docs.aws.amazon.com/lambda/latest/dg/configuration-aliases.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Tạo alias bằng console](#1-tạo-alias-bằng-console)
2. [Quản lý alias bằng AWS CLI](#2-quản-lý-alias-bằng-aws-cli)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể tạo alias cho Lambda function. Lambda alias là một con trỏ tới một function version mà bạn có thể cập nhật. User của function có thể truy cập function version bằng Amazon Resource Name (ARN) của alias. Khi deploy version mới, bạn có thể cập nhật alias để dùng version mới, hoặc chia traffic giữa hai version. Để biết thêm về cách dùng alias trong ứng dụng, xem [Using Lambda aliases in event sources and permissions policies](03-07-14-01-using-aliases.md).

**💡 Giải thích thêm**

```text
Client ──► alias ──► version 1        (trước khi cập nhật alias)
Client ──► alias ──► version 2        (sau khi cập nhật alias, client không đổi gì)
```

## 1. Tạo alias bằng console

**📘 Theo docs AWS**

**Để tạo alias bằng console**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn một function.
3. Chọn **Aliases** rồi chọn **Create alias**.
4. Trên trang **Create alias**, làm như sau:
   1. Nhập **Name** cho alias.
   2. (Tùy chọn) Nhập **Description** cho alias.
   3. Ở **Version**, chọn function version mà bạn muốn alias trỏ tới.
   4. (Tùy chọn) Để cấu hình routing trên alias, mở rộng **Weighted alias**. Xem thêm [Implement Lambda canary deployments using a weighted alias](03-07-14-02-configuring-alias-routing.md).
   5. Chọn **Save**.

## 2. Quản lý alias bằng AWS CLI

**📘 Theo docs AWS**

Để tạo alias bằng AWS Command Line Interface (AWS CLI), dùng lệnh [create-alias](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/create-alias.html).

```bash
aws lambda create-alias \
  --function-name my-function \
  --name alias-name \
  --function-version version-number \
  --description " "
```

Để đổi alias trỏ tới một version mới của function, dùng lệnh [update-alias](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/update-alias.html).

```bash
aws lambda update-alias \
  --function-name my-function \
  --name alias-name \
  --function-version version-number
```

Để xóa alias, dùng lệnh [delete-alias](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/delete-alias.html).

```bash
aws lambda delete-alias \
  --function-name my-function \
  --name alias-name
```

Các lệnh AWS CLI ở các bước trên tương ứng với các thao tác Lambda API sau:

- [CreateAlias](https://docs.aws.amazon.com/lambda/latest/api/API_CreateAlias.html)
- [UpdateAlias](https://docs.aws.amazon.com/lambda/latest/api/API_UpdateAlias.html)
- [DeleteAlias](https://docs.aws.amazon.com/lambda/latest/api/API_DeleteAlias.html)

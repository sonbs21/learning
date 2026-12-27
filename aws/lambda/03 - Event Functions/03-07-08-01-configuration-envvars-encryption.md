# Securing Lambda environment variables

> Nguồn: **AWS Lambda Developer Guide — Securing Lambda environment variables**
> <https://docs.aws.amazon.com/lambda/latest/dg/configuration-envvars-encryption.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Quản lý permission với KMS key mã hóa phía server](#1-quản-lý-permission-với-kms-key-mã-hóa-phía-server)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Để bảo mật biến môi trường, bạn có thể dùng mã hóa phía server để bảo vệ dữ liệu at rest và mã hóa phía client để bảo vệ dữ liệu in transit.

> **Lưu ý**
>
> Để tăng tính bảo mật cho database, chúng tôi khuyến nghị dùng AWS Secrets Manager thay cho biến môi trường để lưu database credential. Xem thêm [Use Secrets Manager secrets in Lambda Event Functions](03-11-16-with-secrets-manager.md).

**Bảo mật at rest**

Lambda luôn cung cấp mã hóa phía server at rest bằng một AWS KMS key. Theo mặc định, Lambda dùng một AWS managed key. Nếu hành vi mặc định này phù hợp với quy trình của bạn, bạn không cần thiết lập gì thêm. Lambda tạo AWS managed key trong tài khoản của bạn và quản lý permission của nó cho bạn. AWS không tính phí khi bạn dùng key này.

Nếu muốn, bạn có thể cung cấp một AWS KMS customer managed key thay thế. Bạn có thể làm vậy để kiểm soát việc xoay vòng KMS key, hoặc để đáp ứng yêu cầu của tổ chức về quản lý KMS key. Khi bạn dùng customer managed key, chỉ những user trong tài khoản của bạn có quyền truy cập KMS key mới xem hoặc quản lý được biến môi trường trên function.

Customer managed key chịu phí AWS KMS tiêu chuẩn. Xem thêm [AWS Key Management Service pricing](https://aws.amazon.com/kms/pricing/).

**Bảo mật in transit**

Để tăng thêm bảo mật, bạn có thể bật các helper mã hóa in transit, đảm bảo biến môi trường được mã hóa ở phía client để bảo vệ khi truyền.

**Để cấu hình mã hóa cho biến môi trường**

1. Dùng AWS Key Management Service (AWS KMS) để tạo các customer managed key cho Lambda dùng khi mã hóa phía server và phía client. Xem thêm [Creating keys](https://docs.aws.amazon.com/kms/latest/developerguide/create-keys.html) trong *AWS Key Management Service Developer Guide*.
2. Trong Lambda console, tới trang **Edit environment variables**.
   1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
   2. Chọn một function.
   3. Chọn **Configuration**, rồi chọn **Environment variables** từ thanh điều hướng bên trái.
   4. Trong mục **Environment variables**, chọn **Edit**.
   5. Mở rộng **Encryption configuration**.
3. (Tùy chọn) Bật encryption helper của console để dùng mã hóa phía client bảo vệ dữ liệu in transit.
   1. Dưới **Encryption in transit**, chọn **Enable helpers for encryption in transit**.
   2. Với mỗi biến môi trường bạn muốn bật encryption helper của console, chọn **Encrypt** cạnh biến môi trường đó.
   3. Dưới AWS KMS key to encrypt in transit, chọn một customer managed key bạn đã tạo ở đầu quy trình này.
   4. Chọn **Execution role policy** và copy policy. Policy này cấp cho execution role của function permission giải mã các biến môi trường.

      Lưu policy này để dùng ở bước cuối của quy trình.

   5. Thêm code vào function để giải mã các biến môi trường. Để xem ví dụ, chọn **Decrypt secrets snippet**.
4. (Tùy chọn) Chỉ định customer managed key cho mã hóa at rest.
   1. Chọn **Use a customer master key**.
   2. Chọn một customer managed key bạn đã tạo ở đầu quy trình này.
5. Chọn **Save**.
6. Thiết lập permission.

   Nếu bạn dùng customer managed key với mã hóa phía server, cấp permission cho các user hoặc role mà bạn muốn cho xem hoặc quản lý biến môi trường trên function. Xem thêm [mục 1](#1-quản-lý-permission-với-kms-key-mã-hóa-phía-server).

   Nếu bạn bật mã hóa phía client để bảo mật in transit, function cần permission gọi thao tác API `kms:Decrypt`. Thêm policy bạn đã lưu trước đó trong quy trình này vào [execution role](03-23-01-00-lambda-intro-execution-role.md) của function.

**💡 Giải thích thêm**

| | At rest (phía server) | In transit (phía client) |
| --- | --- | --- |
| Mặc định | Luôn bật | Tắt, bạn tự bật helper |
| Ai cần permission | User hoặc role xem, quản lý biến (khi dùng customer managed key) | Execution role của function (`kms:Decrypt`) |
| Phải thêm code giải mã | Không | Có |

## 1. Quản lý permission với KMS key mã hóa phía server

**📘 Theo docs AWS**

User của bạn hoặc execution role của function không cần permission AWS KMS nào để dùng encryption key mặc định. Để dùng customer managed key, bạn cần permission dùng key đó. Lambda dùng permission của bạn để tạo một grant trên key. Nhờ đó Lambda dùng được key để mã hóa.

- `kms:ListAliases` – Để xem các key trong Lambda console.
- `kms:CreateGrant`, `kms:Encrypt` – Để cấu hình customer managed key trên function.
- `kms:Decrypt` – Để xem và quản lý biến môi trường được mã hóa bằng customer managed key.

Bạn có thể nhận các permission này từ tài khoản AWS của mình hoặc từ resource-based permissions policy của key. `ListAliases` do [managed policy cho Lambda](03-23-02-01-00-access-control-identity-based.md) cung cấp. Key policy cấp các permission còn lại cho user trong nhóm **Key users**.

User không có permission `Decrypt` vẫn quản lý được function, nhưng không xem được biến môi trường hoặc quản lý chúng trong Lambda console. Để ngăn một user xem biến môi trường, thêm vào permission của user một statement từ chối truy cập key mặc định, một customer managed key, hoặc mọi key.

**Ví dụ IAM policy – Từ chối truy cập theo key ARN**

```json
{
    "Version":"2012-10-17",		 	 	 
    "Statement": [
        {
            "Sid": "VisualEditor0",
            "Effect": "Deny",
            "Action": [
                "kms:Decrypt"
            ],
            "Resource": "arn:aws:kms:us-east-2:111122223333:key/3be10e2d-xmpl-4be4-bc9d-0405a71945cc"
        }
    ]
}
```

Để biết chi tiết về quản lý permission của key, xem [Key policies in AWS KMS](https://docs.aws.amazon.com/kms/latest/developerguide/key-policies.html) trong *AWS Key Management Service Developer Guide*.

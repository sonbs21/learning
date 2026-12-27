# Troubleshooting AWS Lambda identity and access

> Nguồn: **AWS Lambda Developer Guide — Troubleshooting AWS Lambda identity and access**
> <https://docs.aws.amazon.com/lambda/latest/dg/security_iam_troubleshoot.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Tôi không được phép thực hiện một action trong Lambda](#1-tôi-không-được-phép-thực-hiện-một-action-trong-lambda)
2. [Tôi không được phép thực hiện iam:PassRole](#2-tôi-không-được-phép-thực-hiện-iampassrole)
3. [Tôi muốn cho phép người ngoài AWS account của mình truy cập tài nguyên Lambda](#3-tôi-muốn-cho-phép-người-ngoài-aws-account-của-mình-truy-cập-tài-nguyên-lambda)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Dùng thông tin sau để giúp bạn chẩn đoán và khắc phục các vấn đề phổ biến mà bạn có thể gặp khi làm việc với Lambda và IAM.

## 1. Tôi không được phép thực hiện một action trong Lambda

**📘 Theo docs AWS**

Nếu bạn nhận được lỗi rằng bạn không được phép thực hiện một action, policy của bạn phải được cập nhật để cho phép bạn thực hiện action đó.

Lỗi ví dụ sau xảy ra khi IAM user `mateojackson` cố dùng console để xem chi tiết về một tài nguyên hư cấu `my-example-widget` nhưng không có quyền hư cấu `lambda:GetWidget`.

```
User: arn:aws:iam::123456789012:user/mateojackson is not authorized to perform: lambda:GetWidget on resource: my-example-widget
```

Trong trường hợp này, policy của user `mateojackson` phải được cập nhật để cho phép truy cập tài nguyên `my-example-widget` bằng action `lambda:GetWidget`.

Nếu bạn cần trợ giúp, liên hệ quản trị viên AWS của bạn. Quản trị viên là người đã cung cấp cho bạn thông tin đăng nhập.

**💡 Giải thích thêm**

Thông báo lỗi có đủ ba thứ cần để sửa policy:

| Trong thông báo | Ý nghĩa | Sửa ở đâu |
| --- | --- | --- |
| `User: arn:…` | Ai bị từ chối | Policy của identity này |
| `perform: lambda:…` | Thiếu action nào | Phần tử `Action` |
| `on resource: …` | Trên tài nguyên nào | Phần tử `Resource` |

Nếu ARN sau `User:` là `assumed-role/…` của function, tức là thiếu quyền trong **execution role**, không phải trong user của bạn.

## 2. Tôi không được phép thực hiện iam:PassRole

**📘 Theo docs AWS**

Nếu bạn nhận được lỗi rằng bạn không được phép thực hiện action `iam:PassRole`, policy của bạn phải được cập nhật để cho phép bạn truyền một role cho Lambda.

Một số dịch vụ AWS cho phép bạn truyền một role có sẵn cho dịch vụ đó thay vì tạo một service role hoặc service-linked role mới. Để làm vậy, bạn phải có quyền truyền role cho dịch vụ.

Lỗi ví dụ sau xảy ra khi một IAM user tên `marymajor` cố dùng console để thực hiện một action trong Lambda. Tuy nhiên, action đó yêu cầu dịch vụ có các quyền được cấp bởi một service role. Mary không có quyền truyền role cho dịch vụ.

```
User: arn:aws:iam::123456789012:user/marymajor is not authorized to perform: iam:PassRole
```

Trong trường hợp này, policy của Mary phải được cập nhật để cho phép thực hiện action `iam:PassRole`.

Nếu bạn cần trợ giúp, liên hệ quản trị viên AWS của bạn. Quản trị viên là người đã cung cấp cho bạn thông tin đăng nhập.

**💡 Giải thích thêm**

Bạn gặp lỗi này khi tạo function và chọn execution role cho nó. Gán role cho function chính là "truyền" role cho Lambda. IAM kiểm tra riêng quyền này để một người có ít quyền không thể tự nâng quyền bằng cách tạo function với một role mạnh hơn mình.

## 3. Tôi muốn cho phép người ngoài AWS account của mình truy cập tài nguyên Lambda

**📘 Theo docs AWS**

Bạn có thể tạo một role mà người dùng ở các account khác hoặc người ngoài tổ chức có thể dùng để truy cập tài nguyên của bạn. Bạn có thể chỉ định ai được tin cậy để assume role. Với các dịch vụ hỗ trợ resource-based policy hoặc access control list (ACL), bạn có thể dùng các policy đó để cấp cho mọi người quyền truy cập tài nguyên của mình.

Để tìm hiểu thêm, tham khảo:

- Để tìm hiểu Lambda có hỗ trợ các tính năng này không, xem [How AWS Lambda works with IAM](06-03-01-security_iam_service-with-iam.md).
- Để tìm hiểu cách cấp quyền truy cập tài nguyên giữa các AWS account mà bạn sở hữu, xem [Providing access to an IAM user in another AWS account that you own](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_roles_common-scenarios_aws-accounts.html) trong *IAM User Guide*.
- Để tìm hiểu cách cấp quyền truy cập tài nguyên cho AWS account của bên thứ ba, xem [Providing access to AWS accounts owned by third parties](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_roles_common-scenarios_third-party.html) trong *IAM User Guide*.
- Để tìm hiểu cách cấp quyền truy cập thông qua identity federation, xem [Providing access to externally authenticated users (identity federation)](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_roles_common-scenarios_federated-users.html) trong *IAM User Guide*.
- Để tìm hiểu sự khác nhau giữa việc dùng role và resource-based policy cho truy cập cross-account, xem [Cross account resource access in IAM](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies-cross-account-resource-access.html) trong *IAM User Guide*.

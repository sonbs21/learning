# Configuring IAM policies for Lambda code signing configurations

> Nguồn: **AWS Lambda Developer Guide — Configuring IAM policies for Lambda code signing configurations**
> <https://docs.aws.amazon.com/lambda/latest/dg/config-codesigning-policies.html>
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

Để cấp quyền cho một người dùng truy cập các thao tác API code signing của Lambda, gắn một hoặc nhiều policy statement vào user policy. Để biết thêm về user policy, xem [Identity-based IAM policies for Lambda](../03%20-%20Event%20Functions/03-23-02-01-00-access-control-identity-based.md).

Policy statement ví dụ sau cấp quyền tạo, cập nhật và lấy các code signing configuration.

```json
{
  "Version":"2012-10-17",		 	 	 
  "Statement": [
    {
      "Effect": "Allow",
      "Action": [
          "lambda:CreateCodeSigningConfig",
          "lambda:UpdateCodeSigningConfig",
          "lambda:GetCodeSigningConfig"
        ],
      "Resource": "*" 
    }
  ]
}
```

Quản trị viên có thể dùng condition key `CodeSigningConfigArn` để chỉ định các code signing configuration mà lập trình viên phải dùng để tạo hoặc cập nhật function của bạn.

Policy statement ví dụ sau cấp quyền tạo một function. Policy statement này gồm một condition `lambda:CodeSigningConfigArn` để chỉ định code signing configuration được cho phép. Lambda chặn các API request `CreateFunction` nếu tham số [CodeSigningConfigArn](https://docs.aws.amazon.com/lambda/latest/api/API_CreateFunction.html#lambda-CreateFunction-request-CodeSigningConfigArn) bị thiếu hoặc không khớp với giá trị trong condition.

```json
{
  "Version":"2012-10-17",		 	 	 
  "Statement": [
    {
      "Sid": "AllowReferencingCodeSigningConfig",
      "Effect": "Allow",
      "Action": [
        "lambda:CreateFunction"
      ],
      "Resource": "*",
      "Condition": {
        "StringEquals": {
          "lambda:CodeSigningConfigArn": "arn:aws:lambda:us-east-1:111122223333:code-signing-config:csc-0d4518bd353a0a7c6"
        }
      }
    }
  ]
}
```

**💡 Giải thích thêm**

Hai policy này dành cho hai vai trò khác nhau:

- Policy thứ nhất: người **quản lý** quy định ký code.
- Policy thứ hai: lập trình viên **tạo function**, nhưng bắt buộc dùng đúng cấu hình ký đã định.

Đừng cấp cả hai cho cùng một người nếu mục đích là kiểm soát: người đó có thể tự sửa cấu hình ký.

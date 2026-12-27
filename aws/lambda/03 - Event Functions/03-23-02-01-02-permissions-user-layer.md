# Granting users access to a Lambda layer

> Nguồn: **AWS Lambda Developer Guide — Granting users access to a Lambda layer**
> <https://docs.aws.amazon.com/lambda/latest/dg/permissions-user-layer.html>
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

Dùng [identity-based policy](03-23-02-01-00-access-control-identity-based.md) để cho phép user, user group hoặc role thực hiện thao tác trên Lambda layer. Policy sau cấp cho một người dùng quyền tạo, lấy và gắn tag layer, liệt kê layer, publish và xóa layer version, và lấy layer version để thêm vào function. Để thêm một layer vào một function, người dùng cũng cần quyền `lambda:CreateFunction` hoặc `lambda:UpdateFunctionConfiguration`. Các resource pattern cho phép người dùng làm việc trong mọi AWS Region và với mọi layer version, miễn là tên layer bắt đầu bằng `test-`. Ngoại lệ là `lambda:ListLayers`, vốn chỉ hỗ trợ tài nguyên `*`, nên người dùng có thể liệt kê mọi layer trong account.

**Ví dụ policy phát triển layer**

```json
{
    "Version": "2012-10-17",		 	 	 
    "Statement": [
        {
            "Sid": "ManageLayers",
            "Effect": "Allow",
            "Action": [
                "lambda:CreateLayer",
                "lambda:TagResource",
                "lambda:GetLayer",
                "lambda:PublishLayerVersion"
            ],
            "Resource": "arn:aws:lambda:*:*:layer:test-*"
        },
        {
            "Sid": "ManageLayerVersions",
            "Effect": "Allow",
            "Action": [
                "lambda:GetLayerVersion",
                "lambda:DeleteLayerVersion"
            ],
            "Resource": "arn:aws:lambda:*:*:layer:test-*:*"
        },
        {
            "Sid": "ListLayers",
            "Effect": "Allow",
            "Action": "lambda:ListLayers",
            "Resource": "*"
        }
    ]
}
```

Bạn cũng có thể áp đặt việc dùng layer khi tạo và cấu hình function bằng condition `lambda:Layer`. Ví dụ, bạn có thể ngăn người dùng dùng layer do account khác publish. Policy sau thêm một condition vào các action `CreateFunction` và `UpdateFunctionConfiguration` để yêu cầu mọi layer được chỉ định phải đến từ account `123456789012`.

```json
{
    "Version":"2012-10-17",		 	 	 
    "Statement": [
        {
            "Sid": "ConfigureFunctions",
            "Effect": "Allow",
            "Action": [
                "lambda:CreateFunction",
                "lambda:UpdateFunctionConfiguration"
            ],
            "Resource": "*",
            "Condition": {
                "ForAllValues:StringLike": {
                    "lambda:Layer": [
                        "arn:aws:lambda:*:123456789012:layer:*:*"
                    ]
                }
            }
        }
    ]
}
```

Để đảm bảo condition được áp dụng, hãy xác minh không có statement nào khác cấp cho người dùng quyền với các action này.

Để biết thêm về quyền cho layer và layer version, và về kiểm soát truy cập layer dựa trên tag, xem [Controlling access to Lambda layers](03-16-05-layers-permissions.md).

**💡 Giải thích thêm**

- ARN của **layer** kết thúc ở tên (`layer:test-*`), còn ARN của **layer version** có thêm số version (`layer:test-*:*`). Policy phải tách hai statement vì mỗi action làm việc với một loại ARN.
- `ForAllValues` nghĩa là *mọi* layer trong request đều phải khớp. Function không dùng layer nào vẫn được phép, vì không có layer nào vi phạm.

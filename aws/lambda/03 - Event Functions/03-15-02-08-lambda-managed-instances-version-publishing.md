# $LATEST.PUBLISHED version in Lambda Managed Instances

> Nguồn: **AWS Lambda Developer Guide — $LATEST.PUBLISHED version in Lambda Managed Instances**
> <https://docs.aws.amazon.com/lambda/latest/dg/lambda-managed-instances-version-publishing.html>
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

Các function Lambda Managed Instances hỗ trợ cùng workflow đánh số phiên bản như Lambda (default). Nếu bạn không muốn duy trì các phiên bản đánh số, Lambda Managed Instances có một loại phiên bản mới: `$LATEST.PUBLISHED`. Với loại phiên bản này, bạn có thể tạo hoặc publish lại một phiên bản đã publish với code hoặc cấu hình đã cập nhật. Bạn không cần quản lý các phiên bản đánh số.

**Khác biệt chính so với $LATEST:** Khi bạn invoke một function Lambda Managed Instances bằng một unqualified ARN, Lambda ngầm invoke phiên bản `$LATEST.PUBLISHED` thay vì phiên bản $LATEST chưa publish.

Lệnh AWS CLI sau tạo hoặc publish lại phiên bản `$LATEST.PUBLISHED`.

```bash
aws lambda publish-version --function-name my-function --publish-to LATEST_PUBLISHED
```

Bạn sẽ thấy output sau:

```json
{
  "FunctionName": "my-function",
  "FunctionArn": "arn:aws:lambda:us-east-2:123456789012:function:my-function:$LATEST.PUBLISHED",
  "Version": "$LATEST.PUBLISHED",
  "Role": "arn:aws:iam::123456789012:role/lambda-role",
  "Handler": "function.handler",
  "Runtime": "nodejs24.x",
  ...
}
```

> **Lưu ý**
>
> Nếu bạn dùng AWS CloudFormation hoặc Lambda console để tạo một function Lambda Managed Instances, Lambda tự động tạo phiên bản `$LATEST.PUBLISHED`.

**💡 Giải thích thêm**

| Phiên bản | Chạy được trên Managed Instances | Cập nhật tại chỗ được |
| --- | --- | --- |
| `$LATEST` | Không, chỉ là bản nháp | Có |
| `$LATEST.PUBLISHED` | Có | Có, bằng cách publish lại |
| `1`, `2`, `3`... | Có | Không, phải publish số mới |

Hệ quả: sau khi `update-function-code`, gọi function vẫn chạy **code cũ** cho tới khi bạn publish lại. Nếu tạo function bằng CLI mà chỉ publish phiên bản đánh số (như trang Getting started), hãy gọi kèm số phiên bản, ví dụ `my-function:1`.

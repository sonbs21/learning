# Granting Lambda layer access to other accounts

> Nguồn: **AWS Lambda Developer Guide — Granting Lambda layer access to other accounts**
> <https://docs.aws.amazon.com/lambda/latest/dg/permissions-layer-cross-account.html>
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

Để chia sẻ một layer version với một AWS account khác, thêm một statement quyền cross-account vào [resource-based policy](03-23-02-02-00-access-control-resource-based.md) của layer version. Chạy lệnh `add-layer-version-permission` và chỉ định account ID làm `principal`. Để biết cú pháp lệnh, xem [add-layer-version-permission](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/add-layer-version-permission.html) trong *AWS CLI Command Reference*. Trong mỗi statement, bạn có thể cấp quyền cho một account duy nhất, mọi account, hoặc một organization trong [AWS Organizations](https://docs.aws.amazon.com/organizations/latest/userguide/orgs_introduction.html).

Ví dụ sau cấp cho account 111122223333 quyền truy cập version 2 của layer `bash-runtime`.

```
aws lambda add-layer-version-permission \
  --layer-name bash-runtime \
  --version-number 2 \
  --statement-id xaccount \
  --action lambda:GetLayerVersion \
  --principal 111122223333 \
  --output text
```

Bạn sẽ thấy output tương tự như sau:

```
{"Sid":"xaccount","Effect":"Allow","Principal":{"AWS":"arn:aws:iam::111122223333:root"},"Action":"lambda:GetLayerVersion","Resource":"arn:aws:lambda:us-east-1:123456789012:layer:bash-runtime:2"}
```

Quyền chỉ áp dụng cho một layer version duy nhất. Lặp lại quá trình này mỗi lần bạn tạo một layer version mới.

Để cấp quyền cho mọi account trong một organization của [AWS Organizations](https://docs.aws.amazon.com/organizations/latest/userguide/orgs_introduction.html), dùng tùy chọn `organization-id`. Ví dụ sau cấp cho mọi account trong organization `o-t194hfs8cz` quyền dùng version 3 của `my-layer`.

```
aws lambda add-layer-version-permission \
  --layer-name my-layer \
  --version-number 3 \
  --statement-id engineering-org \
  --principal '*' \
  --action lambda:GetLayerVersion \
  --organization-id o-t194hfs8cz \
  --output text
```

Bạn sẽ thấy output sau:

```
{"Sid":"engineering-org","Effect":"Allow","Principal":"*","Action":"lambda:GetLayerVersion","Resource":"arn:aws:lambda:us-east-2:123456789012:layer:my-layer:3","Condition":{"StringEquals":{"aws:PrincipalOrgID":"o-t194hfs8cz"}}}"
```

Để cấp quyền cho nhiều account hoặc organization, bạn phải thêm nhiều statement.

Để biết thêm về quyền của bên publish và bên sử dụng layer, xem [Controlling access to Lambda layers](03-16-05-layers-permissions.md).

**💡 Giải thích thêm**

- Output mẫu cuối cùng thừa một dấu `"` ở cuối dòng; JSON thật không có dấu này.
- `--principal '*'` mà **không** kèm `--organization-id` nghĩa là chia sẻ layer công khai cho mọi AWS account.

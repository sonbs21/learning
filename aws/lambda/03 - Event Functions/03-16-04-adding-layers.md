# Adding layers to Event Functions

> Nguồn: **AWS Lambda Developer Guide — Adding layers to Event Functions**
> <https://docs.aws.amazon.com/lambda/latest/dg/adding-layers.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Thêm layer vào Event Function](#1-thêm-layer-vào-event-function)
2. [Tìm thông tin về layer](#2-tìm-thông-tin-về-layer)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Lambda layer là một file .zip chứa code hoặc dữ liệu bổ sung. Layer thường chứa thư viện dependency, một runtime cho [bring your own language (BYOL)](03-06-01-03-00-runtimes-custom.md), hoặc file cấu hình.

Mục này giải thích cách thêm một layer vào Lambda Event Function. Để biết thêm về khái niệm layer và lý do nên cân nhắc dùng chúng, xem [Managing Lambda Event Function dependencies with layers](03-16-00-chapter-layers.md).

Trước khi cấu hình được một Event Function dùng layer, bạn phải:

- [Tạo một layer](03-16-01-layers-resource.md)
- [Đóng gói nội dung layer](03-16-02-packaging-layers.md)
- [Publish một layer version trong Lambda](03-16-03-creating-deleting-layers.md)
- Đảm bảo bạn có quyền gọi API [GetLayerVersion](https://docs.aws.amazon.com/lambda/latest/api/API_GetLayerVersion.html) trên layer version. Với Event Function trong AWS account của bạn, bạn phải có quyền này trong [user policy](03-23-02-01-00-access-control-identity-based.md). Để dùng layer trong một account khác, chủ của account đó phải cấp quyền cho account của bạn trong một [resource-based policy](03-23-02-02-00-access-control-resource-based.md). Để xem ví dụ, xem [Granting Lambda layer access to other accounts](03-23-02-02-04-permissions-layer-cross-account.md).

Bạn có thể thêm tối đa năm layer vào một Event Function. Tổng kích thước giải nén của deployment package của Event Function và mọi layer không được vượt quá quota kích thước deployment package giải nén là 250 MB. Để biết thêm thông tin, xem [Lambda quotas](../09%20-%20Lambda%20quotas/09-gettingstarted-limits.md).

Các Event Function đang dùng một layer version tiếp tục chạy với nội dung layer đó, ngay cả sau khi layer version bị xóa hoặc quyền dùng layer version của bạn bị thu hồi. Tuy nhiên, bạn không thể tạo Event Function mới dùng một layer version đã bị xóa.

## 1. Thêm layer vào Event Function

**📘 Theo docs AWS**

**Để thêm layer vào một Event Function (console), làm theo:**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn Event Function.
3. Cuộn xuống mục **Layers**, rồi chọn **Add a layer**.
4. Trong **Choose a layer**, chọn một nguồn layer:
   1. **AWS layers**: Chọn từ danh sách [các extension do AWS quản lý](03-17-02-extensions-api-partners.md).
   2. **Custom layers**: Chọn một layer được tạo trong AWS account của bạn.
   3. **Specify an ARN**: Để dùng một layer [từ một AWS account khác](03-23-02-02-04-permissions-layer-cross-account.md), như một [extension của bên thứ ba](03-17-02-extensions-api-partners.md), nhập Amazon Resource Name (ARN).
5. Chọn **Add**.

Thứ tự bạn thêm layer là thứ tự Lambda gộp nội dung layer vào execution environment. Bạn có thể đổi thứ tự gộp layer bằng console.

**Để cập nhật thứ tự gộp layer cho Event Function (console), làm theo:**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn Event Function cần cấu hình.
3. Trong **Layers**, chọn **Edit**
4. Chọn một trong các layer.
5. Chọn **Merge earlier** hoặc **Merge later** để điều chỉnh thứ tự của các layer.
6. Chọn **Save**.

Để thêm, gỡ hoặc sắp xếp lại layer bằng AWS CLI, chạy lệnh [update-function-configuration](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/update-function-configuration.html) với tùy chọn `--layers`. Liệt kê ARN của mọi layer version mà Event Function dùng, theo thứ tự gộp. Tùy chọn `--layers` thay toàn bộ danh sách, nên hãy ghi cả các layer version mà Event Function đang dùng.

```
aws lambda update-function-configuration --function-name my-function \
      --layers arn:aws:lambda:us-east-1:123456789012:layer:my-layer:3 \
      arn:aws:lambda:us-east-1:123456789012:layer:my-other-layer:1
```

Layer có phiên bản. Nội dung của mỗi layer version là bất biến. Chủ của layer có thể phát hành các layer version mới để cung cấp nội dung cập nhật. Bạn có thể dùng console để cập nhật layer version gắn với các Event Function của mình.

**Để cập nhật layer version cho Event Function (console), làm theo:**

1. Mở [trang Layers](https://console.aws.amazon.com/lambda/home#/layers) của Lambda console.
2. Chọn layer bạn muốn cập nhật phiên bản.
3. Chọn tab **Functions using this version**.
4. Chọn các Event Function bạn muốn sửa, rồi chọn **Edit**.
5. Với **Layer version**, chọn layer version muốn chuyển sang.
6. Chọn **Update functions**.

Bạn không thể cập nhật layer version của Event Function giữa các AWS account.

**💡 Giải thích thêm**

Hai điều dễ sai:

- **`--layers` ghi đè, không cộng thêm.** Function đang có layer A, chạy `--layers B` thì chỉ còn B. Muốn giữ cả hai phải ghi `--layers A B`.
- **Thứ tự có ý nghĩa.** Mọi layer cùng giải nén vào `/opt`. Nếu hai layer có file trùng đường dẫn, file của layer gộp sau ghi đè file của layer gộp trước.

## 2. Tìm thông tin về layer

**📘 Theo docs AWS**

Để tìm các layer trong account tương thích với runtime của Event Function, dùng API [ListLayers](https://docs.aws.amazon.com/lambda/latest/api/API_ListLayers.html). Ví dụ, bạn có thể dùng lệnh AWS Command Line Interface (CLI) [list-layers](https://docs.aws.amazon.com/cli/latest/reference/lambda/list-layers.html) sau:

```
aws lambda list-layers --compatible-runtime python3.14
```

Bạn sẽ thấy output tương tự như sau:

```
{
    "Layers": [
        {
            "LayerName": "my-layer",
            "LayerArn": "arn:aws:lambda:us-east-2:123456789012:layer:my-layer",
            "LatestMatchingVersion": {
                "LayerVersionArn": "arn:aws:lambda:us-east-2:123456789012:layer:my-layer:2",
                "Version": 2,
                "Description": "My layer",
                "CreatedDate": "2025-04-15T00:37:46.592+0000",
                "CompatibleRuntimes": [
                    "python3.14"
                ]
            }
        }
    ]
}
```

Để liệt kê mọi layer trong account, bỏ tùy chọn `--compatible-runtime`. Response cho thấy phiên bản mới nhất của từng layer, trừ những layer không có layer version hoặc đang bị xóa.

Bạn cũng có thể lấy phiên bản mới nhất của một layer bằng API [ListLayerVersions](https://docs.aws.amazon.com/lambda/latest/api/API_ListLayerVersions.html). Ví dụ, bạn có thể dùng lệnh CLI `list-layer-versions` sau:

```
aws lambda list-layer-versions --layer-name my-layer
```

Bạn sẽ thấy output tương tự như sau:

```
{
    "LayerVersions": [
        {
            "LayerVersionArn": "arn:aws:lambda:us-east-2:123456789012:layer:my-layer:2",
            "Version": 2,
            "Description": "My layer",
            "CreatedDate": "2023-11-15T00:37:46.592+0000",
            "CompatibleRuntimes": [
                "java11"
            ]
        },
        {
            "LayerVersionArn": "arn:aws:lambda:us-east-2:123456789012:layer:my-layer:1",
            "Version": 1,
            "Description": "My layer",
            "CreatedDate": "2023-11-15T00:27:46.592+0000",
            "CompatibleRuntimes": [
                "java11"
            ]
        }
    ]
}
```

**💡 Giải thích thêm**

Với Java, lọc bằng `--compatible-runtime java21`. Danh sách phiên bản trả về từ mới tới cũ. Để lấy ngay ARN mới nhất, thêm `--query 'LayerVersions[0].LayerVersionArn' --output text`.

# Creating and managing a layer

> Nguồn: **AWS Lambda Developer Guide — Creating and managing a layer**
> <https://docs.aws.amazon.com/lambda/latest/dg/layers-resource.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Layer liên quan thế nào tới các layer version của nó](#1-layer-liên-quan-thế-nào-tới-các-layer-version-của-nó)
2. [Tạo một layer](#2-tạo-một-layer)
3. [Tạo layer cho các layer version có sẵn](#3-tạo-layer-cho-các-layer-version-có-sẵn)
4. [Các thuộc tính của layer](#4-các-thuộc-tính-của-layer)
5. [Các trạng thái của layer](#5-các-trạng-thái-của-layer)
6. [Tag của layer](#6-tag-của-layer)
7. [Cập nhật một layer](#7-cập-nhật-một-layer)
8. [Quản lý tag của layer](#8-quản-lý-tag-của-layer)
9. [Xóa một layer](#9-xóa-một-layer)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Lambda layer là cha của các layer version của nó. Layer có tên, Amazon Resource Name (ARN), mô tả, trạng thái và tag. Mỗi layer version bạn publish với cùng tên layer đều thuộc về layer đó. Bạn gắn tag cho layer. Khi một policy có điều kiện tag, Lambda kiểm tra tag trên layer cho các action trên layer và trên từng layer version của nó. Policy không có điều kiện tag áp dụng cho các ARN của layer hoặc layer version mà policy nêu tên.

Hãy tạo layer trước khi publish layer version. Để thêm tag và dùng policy dựa trên tag, bạn phải tạo layer trước.

> **Lưu ý**
>
> Trước khi Lambda hỗ trợ tạo layer, bạn publish layer version mà không cần có layer. Các layer version đó tiếp tục hoạt động mà không cần thay đổi gì. Chúng không thuộc về layer nào cho tới khi bạn tạo một layer có cùng tên layer. Để biết thêm về việc tạo layer cho các layer version có sẵn, xem [Tạo layer cho các layer version có sẵn](#3-tạo-layer-cho-các-layer-version-có-sẵn).

Chủ đề này giải thích layer liên quan thế nào tới các layer version của nó và mô tả các thuộc tính, trạng thái và tag của layer. Nó cũng hướng dẫn cách tạo layer (kể cả cho các layer version có sẵn), cập nhật, quản lý tag và xóa layer.

**💡 Giải thích thêm**

AWS CLI 2.32.21 chưa có các lệnh `create-layer`, `wait layer-active` và tùy chọn `list-layers --states`. Nếu CLI báo lệnh không hợp lệ, hãy cập nhật AWS CLI.

## 1. Layer liên quan thế nào tới các layer version của nó

**📘 Theo docs AWS**

Layer và các layer version của nó là các resource riêng biệt. Layer version chứa nội dung layer, và Event Function dùng một layer version cụ thể. Layer là resource theo Region.

Layer và các layer version của nó có ARN khác nhau:

- ARN của layer – `arn:aws:lambda:region:account-id:layer:layer-name`. ARN của layer không chứa số phiên bản. Bạn dùng ARN của layer để quản lý layer và tag của layer.
- ARN của layer version – `arn:aws:lambda:region:account-id:layer:layer-name:version-number`. Bạn dùng ARN của layer version để thêm một layer version vào Event Function.

Các thao tác trên layer chấp nhận tên layer hoặc ARN của layer để xác định layer.

## 2. Tạo một layer

**📘 Theo docs AWS**

Để thiết lập một layer, hoàn thành quy trình sau:

1. Tạo layer, có thể kèm mô tả và tag, như mô tả trong mục này.
2. Chờ tới khi trạng thái layer là `Active`. Để biết thêm về các trạng thái, xem [Các trạng thái của layer](#5-các-trạng-thái-của-layer).
3. Publish các layer version với cùng tên layer.
4. Kiểm soát ai có thể quản lý và dùng layer cùng các layer version của nó, nếu cần. Để biết thêm về quyền của layer, xem [Controlling access to Lambda layers](03-16-05-layers-permissions.md).

Lambda tạo layer bất đồng bộ. Request tạo trả về trước khi layer sẵn sàng.

Để tạo và quản lý layer, IAM identity của bạn cần quyền cho các action về layer. Để thêm tag khi tạo layer, bạn cần quyền cho cả `lambda:CreateLayer` và `lambda:TagResource`. Để xem danh sách các IAM action cho layer, xem [IAM actions for layers](03-16-05-layers-permissions.md).

**Để tạo một layer (AWS CLI), làm theo:**

1. Để tạo layer, chạy lệnh `create-layer`. Ví dụ sau tạo một layer tên `my-layer` với một mô tả và một tag.

```bash
aws lambda create-layer \
  --layer-name my-layer \
  --description "Shared utilities for my functions" \
  --tags team=platform
```

   Output có các thuộc tính `LayerArn` và `State`. Output không có tag. Một layer mới bắt đầu ở trạng thái `Pending`.

2. Để chờ tới khi layer sẵn sàng, chạy lệnh `wait layer-active`.

```bash
aws lambda wait layer-active --layer-name my-layer
```

3. Để xác minh layer, chạy lệnh `get-layer`. Bạn có thể chỉ định tên layer hoặc ARN của layer. Kiểm tra rằng giá trị của `State` là `Active`.

```bash
aws lambda get-layer --layer-name my-layer
```

4. Để publish layer version đầu tiên, chạy lệnh `publish-layer-version` với cùng tên layer.

```
aws lambda publish-layer-version --layer-name my-layer --zip-file fileb://layer.zip --compatible-runtimes python3.14
```

Để liệt kê các layer trong account ở Region hiện tại cùng trạng thái của chúng, chạy lệnh `list-layers`.

```bash
aws lambda list-layers
```

Bạn sẽ thấy output tương tự như sau:

```json
{
    "Layers": [
        {
            "LayerName": "my-existing-layer",
            "LayerArn": "arn:aws:lambda:us-east-1:123456789012:layer:my-existing-layer",
            "LatestMatchingVersion": {
                "LayerVersionArn": "arn:aws:lambda:us-east-1:123456789012:layer:my-existing-layer:3",
                "Version": 3,
                "Description": "My layer",
                "CreatedDate": "2025-04-15T00:37:46.592+0000",
                "CompatibleRuntimes": [
                    "python3.14"
                ]
            }
        },
        {
            "LayerName": "my-layer",
            "LayerArn": "arn:aws:lambda:us-east-1:123456789012:layer:my-layer",
            "Description": "Shared utilities for my functions",
            "State": "Active",
            "LatestMatchingVersion": {
                "LayerVersionArn": "arn:aws:lambda:us-east-1:123456789012:layer:my-layer:1",
                "Version": 1,
                "Description": "First release",
                "CreatedDate": "2025-06-02T09:12:45.208+0000",
                "CompatibleRuntimes": [
                    "python3.14"
                ]
            }
        },
        {
            "LayerName": "my-new-layer",
            "LayerArn": "arn:aws:lambda:us-east-1:123456789012:layer:my-new-layer",
            "Description": "Logging helpers",
            "State": "Active"
        }
    ]
}
```

Trong ví dụ này, `my-existing-layer` có layer version nhưng không có layer, nên nó không có `State` hay `Description` của layer. `my-layer` có một layer và các layer version. `LatestMatchingVersion` của nó có `Description` riêng, là giá trị bạn đặt khi publish layer version. `my-new-layer` chưa có layer version nào, nên không có `LatestMatchingVersion`. Một layer mà Lambda đang xóa trông giống `my-new-layer`, với `State` là `Deleting`.

Để chỉ liệt kê các layer ở những trạng thái cụ thể, dùng tùy chọn `--states`. Giá trị `None` khớp với các tên layer có layer version nhưng không có layer. Ví dụ sau liệt kê các tên layer đó.

```bash
aws lambda list-layers --states None
```

**💡 Giải thích thêm**

Với Java, thay `--compatible-runtimes python3.14` bằng runtime của bạn, ví dụ `--compatible-runtimes java21`. Bạn có thể ghi nhiều runtime cách nhau bằng dấu cách.

## 3. Tạo layer cho các layer version có sẵn

**📘 Theo docs AWS**

Nếu bạn đã publish layer version trước khi tạo layer, hãy tạo một layer cho các layer version đó. Chạy lệnh `create-layer` với tên layer của các layer version có sẵn. Lambda tạo layer, và các layer version có sẵn trở thành layer version của layer mới. Số phiên bản và ARN của các layer version không đổi.

```bash
aws lambda create-layer \
  --layer-name my-existing-layer \
  --tags project=my-project
```

> **Quan trọng**
>
> Sau khi bạn tạo layer, Lambda đánh giá các điều kiện tag trong IAM policy và SCP của bạn theo tag trên layer, kể cả với các request trên các layer version có sẵn. Trước khi tạo layer cho các layer version có sẵn, hãy đảm bảo các tag bạn thêm đáp ứng các policy đó. Nếu không, các request trên layer version mà policy trước đây cho phép có thể bị từ chối.

Cho tới khi bạn tạo layer cho các layer version có sẵn, các thao tác `GetLayer`, [UpdateLayer](https://docs.aws.amazon.com/lambda/latest/api/API_UpdateLayer.html), `DeleteLayer`, `TagResource`, `UntagResource` và `ListTags` trả về lỗi `ResourceNotFoundException` cho tên layer của các layer version đó. Trong output của [ListLayers](https://docs.aws.amazon.com/lambda/latest/api/API_ListLayers.html), một mục của các layer version không có layer sẽ không có thuộc tính `State` hoặc `Description`.

Nếu đã có một layer cùng tên, `create-layer` thất bại với lỗi `ResourceConflictException`.

> **Cảnh báo**
>
> Một principal có thể gọi `CreateLayer` trên tên của các layer version có sẵn chưa có layer thì có thể tạo layer cho các layer version đó. Principal đó chọn tag trên layer, điều này có thể cho principal quyền truy cập dựa trên tag vào các layer version có sẵn. Nếu principal cũng gọi được `DeleteLayer`, principal có thể xóa toàn bộ các layer version đó.
>
> Chỉ cấp `lambda:CreateLayer` và `lambda:DeleteLayer` cho những principal bạn tin tưởng với mọi layer khớp với phần tử `Resource`, và giới hạn phần tử `Resource` ở những tên layer mà các principal cần. Để tìm các tên layer có layer version nhưng không có layer, chạy `aws lambda list-layers --states None`.

## 4. Các thuộc tính của layer

**📘 Theo docs AWS**

Layer có các thuộc tính sau:

- `LayerName`: Tên của layer. Tên là bắt buộc, và bạn không thể đổi nó sau khi tạo layer. Lambda dùng tên này làm một phần của ARN của layer. Tên có thể chứa 1–140 chữ cái, chữ số, dấu gạch nối (`-`) và dấu gạch dưới (`_`).
- `Description`: (Tùy chọn) Mô tả của layer, tối đa 256 ký tự. Mỗi layer version có mô tả riêng, là giá trị bạn đặt khi publish layer version.
- `Tags`: (Tùy chọn) Tag cho layer. Để biết thêm về tag của layer, xem [Tag của layer](#6-tag-của-layer).

Lambda cũng trả về các thuộc tính chỉ đọc sau:

- `LayerArn` – ARN của layer.
- `State`, `StateReason` và `StateReasonCode` – Trạng thái của layer và lý do của trạng thái đó.
- `LastUpdateStatus`, `LastUpdateStatusReason` và `LastUpdateStatusReasonCode` – Trạng thái của lần cập nhật layer gần nhất và lý do của trạng thái đó.
- `LastModified` – Thời điểm layer được sửa lần cuối.

## 5. Các trạng thái của layer

**📘 Theo docs AWS**

Thuộc tính `State` cho biết layer đã sẵn sàng chưa. Layer có một trong các trạng thái sau:

- `Pending`: Lambda đang tạo layer. Chờ tới khi layer là `Active` rồi mới publish layer version hoặc thay đổi layer theo cách khác. Trong khi layer là `Pending`, các request publish layer version thất bại với lỗi `ResourceConflictException`.
- `Active`: Layer đã sẵn sàng.
- `Failed`: Lambda không tạo được layer. Thuộc tính `StateReason` mô tả vấn đề. Giá trị `StateReasonCode` là `InternalError`. Để khôi phục, xóa layer bằng thao tác [DeleteLayer](https://docs.aws.amazon.com/lambda/latest/api/API_DeleteLayer.html), rồi tạo lại layer. Khi bạn xóa một layer ở trạng thái `Failed`, Lambda chỉ xóa layer và không xóa layer version nào.
- `Deleting`: Lambda đang xóa layer và mọi layer version của nó. Để biết thêm về việc xóa layer, xem [Xóa một layer](#9-xóa-một-layer).

Thuộc tính `LastUpdateStatus` cho biết tiến độ của lần cập nhật layer gần nhất. Thuộc tính này có một trong các giá trị sau: `InProgress`, `Successful` hoặc `Failed`. Nếu một lần cập nhật thất bại, thuộc tính `LastUpdateStatusReason` mô tả vấn đề, và giá trị `LastUpdateStatusReasonCode` là `InternalError`.

Nếu bạn dùng tự động hóa hoặc gọi trực tiếp Lambda API, hãy kiểm tra trạng thái của layer mới trước khi publish layer version đầu tiên. AWS CLI và các AWS SDK có sẵn waiter để poll thao tác [GetLayer](https://docs.aws.amazon.com/lambda/latest/api/API_GetLayer.html) thay bạn. Để chờ tới khi một layer mới là `Active`, chạy lệnh sau.

```bash
aws lambda wait layer-active --layer-name my-layer
```

Để chờ tới khi một lần cập nhật layer hoàn tất, chạy lệnh sau.

```bash
aws lambda wait layer-updated --layer-name my-layer
```

Cả hai waiter dừng với một lỗi nếu trạng thái layer hoặc trạng thái cập nhật trở thành `Failed`.

## 6. Tag của layer

**📘 Theo docs AWS**

Bạn có thể thêm tag vào layer để tổ chức các layer và kiểm soát quyền truy cập. Bạn có thể thêm tag khi tạo layer. Để thêm, đổi hoặc gỡ tag về sau, dùng các thao tác gắn tag của Lambda [TagResource](https://docs.aws.amazon.com/lambda/latest/api/API_TagResource.html), [UntagResource](https://docs.aws.amazon.com/lambda/latest/api/API_UntagResource.html) và [ListTags](https://docs.aws.amazon.com/lambda/latest/api/API_ListTags.html) với ARN của layer.

Một layer có thể có tối đa 50 tag.

Bạn gắn tag cho layer. Bạn không thể gắn tag cho layer version, và thao tác [PublishLayerVersion](https://docs.aws.amazon.com/lambda/latest/api/API_PublishLayerVersion.html) không nhận tag. Khi một policy có điều kiện tag, Lambda kiểm tra tag trên layer cho các action trên layer và trên từng layer version của nó. Để biết thêm về kiểm soát truy cập dựa trên tag cho layer, xem [Using tags to control access to layers](03-16-05-layers-permissions.md).

> **Quan trọng**
>
> Để policy dựa trên tag hoạt động như ý muốn, hãy tạo layer trước, với các tag mà policy yêu cầu. Các layer version không có layer thì không có tag nào để điều kiện tag khớp. Các statement chỉ cho phép một action khi tag khớp sẽ không cho phép action đó trên các layer version này, và các statement từ chối một action khi thiếu tag sẽ từ chối action đó.

Để biết thông tin chung về tag trong Lambda, xem [Using tags on Lambda Event Functions](03-07-16-configuration-tags.md).

## 7. Cập nhật một layer

**📘 Theo docs AWS**

Sau khi tạo layer, bạn có thể cập nhật mô tả của layer. Bạn không thể đổi tên layer. Để dùng tên khác, hãy tạo một layer mới. Bạn chỉ có thể cập nhật layer khi trạng thái layer là `Active`.

**Để cập nhật một layer (AWS CLI), làm theo:**

1. Để cập nhật mô tả, chạy lệnh `update-layer`. Trong output, giá trị của `LastUpdateStatus` là `InProgress`.

```bash
aws lambda update-layer \
  --layer-name my-layer \
  --description "Shared utilities and logging helpers for my functions"
```

2. Để chờ tới khi việc cập nhật hoàn tất, chạy lệnh `wait layer-updated`.

```bash
aws lambda wait layer-updated --layer-name my-layer
```

**💡 Giải thích thêm**

"Cập nhật layer" ở đây chỉ là sửa mô tả. Muốn đổi **nội dung** (ví dụ nâng phiên bản một thư viện), bạn publish một layer version mới.

## 8. Quản lý tag của layer

**📘 Theo docs AWS**

Để thêm, xem và gỡ tag trên một layer có sẵn, dùng các lệnh gắn tag của Lambda với ARN của layer, không phải ARN của layer version.

**Để quản lý tag của layer (AWS CLI), làm theo:**

1. Để thêm hoặc đổi tag, chạy lệnh `tag-resource`.

```bash
aws lambda tag-resource \
  --resource arn:aws:lambda:us-east-1:123456789012:layer:my-layer \
  --tags project=my-project
```

   Lệnh này không tạo output.

2. Để xem các tag trên layer, chạy lệnh `list-tags`.

```bash
aws lambda list-tags \
  --resource arn:aws:lambda:us-east-1:123456789012:layer:my-layer
```

3. Để gỡ tag, chạy lệnh `untag-resource` với key của các tag cần gỡ.

```bash
aws lambda untag-resource \
  --resource arn:aws:lambda:us-east-1:123456789012:layer:my-layer \
  --tag-keys project
```

   Lệnh này không tạo output.

Trước khi đổi hoặc gỡ một tag, hãy kiểm tra xem IAM policy hoặc service control policy (SCP) của bạn có dùng tag đó không. Đổi một tag có thể làm thay đổi ai được dùng hoặc quản lý layer và các layer version của nó.

## 9. Xóa một layer

**📘 Theo docs AWS**

Để xóa một layer và mọi layer version của nó, dùng thao tác API `DeleteLayer`. Lambda xóa layer, mọi layer version của layer, và resource-based policy của từng layer version. Nếu layer ở trạng thái `Failed`, Lambda chỉ xóa layer và giữ lại các layer version.

> **Cảnh báo**
>
> Bạn không thể hoàn tác `DeleteLayer`. Trước khi xóa một layer, hãy đảm bảo bạn không còn cần layer version nào. Để chỉ xóa một layer version, dùng [DeleteLayerVersion](https://docs.aws.amazon.com/lambda/latest/api/API_DeleteLayerVersion.html) thay thế. Để biết thêm về việc xóa layer version, xem [Deleting a layer version](03-16-03-creating-deleting-layers.md).

Sau khi xóa layer, bạn không thể cấu hình Event Function mới dùng bất kỳ layer version nào đã bị xóa. Các Event Function đang dùng một trong các layer version đó tiếp tục chạy với nội dung layer đó.

**Để xóa một layer (AWS CLI), làm theo:**

1. Chạy lệnh `delete-layer`. Bạn có thể chỉ định tên layer hoặc ARN của layer.

```bash
aws lambda delete-layer --layer-name my-layer
```

   Lambda xóa layer bất đồng bộ. Trong khi Lambda xóa layer, trạng thái layer là `Deleting`. Trong thời gian này, các request publish layer version hoặc gắn tag cho layer thất bại với lỗi `ResourceConflictException`.

2. Để xác minh Lambda đã xóa layer, chạy lệnh `get-layer`. Sau khi việc xóa hoàn tất, lệnh trả về lỗi `ResourceNotFoundException`.

```bash
aws lambda get-layer --layer-name my-layer
```

Nếu một lần xóa đang diễn ra, bạn có thể chạy lại `delete-layer`. Bạn không thể xóa một layer đang ở trạng thái `Pending`.

Sau khi Lambda xóa layer, bạn có thể tạo một layer cùng tên. Trong vài phút sau khi `get-layer` trả về lỗi `ResourceNotFoundException`, request tạo layer với tên đó vẫn có thể thất bại với lỗi `ResourceConflictException`. Nếu điều đó xảy ra, hãy chờ vài phút rồi thử lại. Lambda không dùng lại số phiên bản. Layer version đầu tiên bạn publish sau khi tạo lại layer nhận số phiên bản kế tiếp.

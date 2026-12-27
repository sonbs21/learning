# Creating a runtime

> Nguồn: **AWS Lambda Developer Guide — Creating a runtime**
> <https://docs.aws.amazon.com/lambda/latest/dg/cmr-create.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Về tài nguyên runtime](#1-về-tài-nguyên-runtime)
2. [Các thuộc tính của runtime](#2-các-thuộc-tính-của-runtime)
3. [Tag của runtime](#3-tag-của-runtime)
4. [Quyền truy cập runtime](#4-quyền-truy-cập-runtime)
5. [Điều kiện tiên quyết](#5-điều-kiện-tiên-quyết)
6. [Tạo runtime](#6-tạo-runtime)
7. [Cập nhật runtime](#7-cập-nhật-runtime)
8. [Quản lý tag của runtime](#8-quản-lý-tag-của-runtime)
9. [Bước tiếp theo](#9-bước-tiếp-theo)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Với vai trò runtime publisher, bạn bắt đầu bằng việc tạo một runtime. Runtime là tài nguyên cấp cao nhất của một customer-managed runtime. Nó giữ tên, Amazon Resource Name (ARN), mô tả, thông tin license và thông tin vòng đời cho toàn bộ runtime. Đây cũng là nơi bạn kiểm soát ai được dùng runtime. Để xem tổng quan về customer-managed runtime và mô hình tài nguyên, xem [Customer-managed runtimes](03-06-00-runtimes-customer-managed.md).

Chủ đề này giải thích các thuộc tính, tag và quyền truy cập của runtime, rồi hướng dẫn cách tạo, cập nhật và gắn tag cho runtime.

Các chủ đề con: [Runtime versions](03-06-02-01-cmr-versions.md) và [Runtime aliases](03-06-02-02-cmr-aliases.md).

## 1. Về tài nguyên runtime

**📘 Theo docs AWS**

Runtime là cha của các runtime version và runtime alias của nó. Runtime version định nghĩa nội dung của runtime, còn runtime alias trỏ function tới một runtime version. Runtime là tài nguyên theo Region. Bạn phải tạo runtime ở từng AWS Region mà bạn muốn dùng nó. Xem thêm [Deploying runtimes in multiple Regions](03-06-07-cmr-multi-region.md).

Function chưa dùng được một runtime mới. Runtime mới chưa có runtime version và runtime alias nào. Để function dùng được runtime, hoàn thành quy trình sau:

1. Build một runtime image và push nó lên Amazon ECR. Xem thêm [Building runtime images](03-06-01-00-cmr-building-images.md).
2. Tạo runtime, như mô tả trong chủ đề này.
3. Tạo một runtime version từ image. Xem thêm [Runtime versions](03-06-02-01-cmr-versions.md).
4. Tạo một runtime alias trỏ tới runtime version đó. Xem thêm [Runtime aliases](03-06-02-02-cmr-aliases.md).
5. Cấp cho các tài khoản khác quyền truy cập runtime, nếu cần. Xem thêm [Sharing and controlling access to customer-managed runtimes](03-06-06-cmr-permissions.md).

Bạn có thể tạo runtime trước hoặc sau khi build image. Bạn phải tạo runtime trước khi tạo bất kỳ runtime version hoặc runtime alias nào.

Lambda tạo runtime theo kiểu đồng bộ. Runtime sẵn sàng ngay khi request tạo thành công.

## 2. Các thuộc tính của runtime

**📘 Theo docs AWS**

Runtime có các thuộc tính sau:

- **`Name`** – Tên của runtime. Tên là bắt buộc, và bạn không thể đổi nó sau khi tạo runtime. Lambda dùng tên này làm một phần của runtime ARN. Tên phải đáp ứng các yêu cầu sau:
  - Có 2–128 ký tự
  - Chỉ gồm chữ thường, chữ số, dấu gạch dưới (`_`), dấu chấm (`.`) và dấu gạch ngang (`-`)
  - Bắt đầu và kết thúc bằng chữ thường hoặc chữ số
  - Là duy nhất trong các runtime của tài khoản bạn ở AWS Region đó

  Chúng tôi khuyến nghị đưa ngôn ngữ hoặc framework cùng major version của nó vào tên, ví dụ `companyphp8` hoặc `mynode24`. Điều này giúp runtime consumer nhận ra runtime. Bạn cũng có thể tạo một runtime riêng cho mỗi major version.

- **`Description`** – (Tùy chọn) Mô tả của runtime. Dùng mô tả để cho runtime consumer biết runtime dùng để làm gì và chứa những gì.
- **`LicenseInfo`** – (Tùy chọn) Thông tin license của runtime. Runtime image thường có phần mềm bên thứ ba, như language runtime, thư viện và công cụ. Dùng thuộc tính này để liệt kê license của các phần mềm đó. Ví dụ, bạn có thể liệt kê tên các license, hoặc đưa link tới một trang mô tả chúng.

  Nếu bạn bỏ qua `Description` hoặc `LicenseInfo`, Lambda trả về một chuỗi rỗng cho thuộc tính đó.

- **`ReleaseLifecycle`** – (Tùy chọn) Trạng thái phát hành và các ngày deprecation của runtime. Bạn có thể đặt thuộc tính này khi tạo runtime hoặc sau đó. Bạn cũng có thể đặt thông tin vòng đời trên từng runtime alias. Xem thêm [Runtime lifecycle](03-06-08-cmr-lifecycle.md).

Sau khi bạn tạo runtime, Lambda còn trả về các thuộc tính read-only sau:

- `Arn` – ARN của runtime.
- `Created` – Thời điểm bạn tạo runtime.
- `LastModified` – Thời điểm bạn cập nhật runtime lần cuối.
- `State` – Trạng thái của runtime. Thuộc tính này chỉ xuất hiện trong output khi runtime đã được lên lịch xóa. Khi đó, giá trị của nó là `PENDING_DELETION`.
- `PendingDeletionAt` – Ngày giờ Lambda xóa vĩnh viễn runtime. Xem thêm [Deleting and restoring runtimes](03-06-09-cmr-delete.md).

Runtime ARN có định dạng `arn:aws:lambda:region:account-id:runtime/runtime-name`.

Ví dụ, ARN của runtime tên `companyphp8` trong tài khoản `123456789012` ở Region US East (N. Virginia) là `arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8`. ARN của runtime version và runtime alias nối dài từ runtime ARN. Xem thêm [Runtime versions](03-06-02-01-cmr-versions.md) và [Runtime aliases](03-06-02-02-cmr-aliases.md).

Các thao tác trên runtime version và runtime alias chấp nhận tên runtime hoặc runtime ARN đầy đủ để xác định runtime.

## 3. Tag của runtime

**📘 Theo docs AWS**

Bạn có thể thêm tag vào runtime để sắp xếp tài nguyên, theo dõi chi phí và kiểm soát truy cập. Bạn có thể thêm tag khi tạo runtime. Để thêm, đổi hoặc gỡ tag sau đó, dùng các thao tác tag của Lambda là `TagResource`, `UntagResource` và `ListTags` với runtime ARN.

Response khi tạo runtime không có tag. Để xem tag của runtime, dùng `ListTags`.

Bạn chỉ gắn tag được cho runtime. Bạn không thể gắn tag cho runtime version hoặc runtime alias.

Bạn có thể dùng tag trong IAM policy để kiểm soát truy cập runtime bằng attribute-based access control (ABAC). Xem thêm [Sharing and controlling access to customer-managed runtimes](03-06-06-cmr-permissions.md) và [Using attribute-based access control in Lambda](03-23-02-03-00-attribute-based-access-control.md). Để biết thông tin chung về tag trong Lambda, xem [Using tags on Lambda Event Functions](03-07-16-configuration-tags.md).

Các thao tác trên runtime hỗ trợ các condition key `aws:RequestTag/key`, `aws:TagKeys` và `aws:ResourceTag/key`. Với runtime version và alias, `aws:ResourceTag` dùng tag của runtime.

## 4. Quyền truy cập runtime

**📘 Theo docs AWS**

Theo mặc định, chỉ tài khoản AWS sở hữu runtime mới dùng được nó. Để chia sẻ runtime với tài khoản khác, với một tổ chức, hoặc công khai, bạn gắn một resource-based policy vào runtime. Bạn kiểm soát truy cập ở cấp runtime. Xem thêm [Sharing and controlling access to customer-managed runtimes](03-06-06-cmr-permissions.md).

> **Quan trọng**
>
> Nếu bạn chia sẻ runtime công khai, bất kỳ tài khoản AWS nào cũng có thể dùng runtime đó trong function của họ. Trước khi chia sẻ công khai, hãy rà soát runtime image chứa những gì. Đồng thời rà soát license của các phần mềm có trong image. Xem thêm [Share a runtime publicly](03-06-06-cmr-permissions.md).

## 5. Điều kiện tiên quyết

**📘 Theo docs AWS**

Trước khi tạo runtime, đảm bảo bạn đáp ứng các yêu cầu sau.

### 5.1 Permission cần có

Để tạo và quản lý runtime, runtime version và runtime alias, IAM identity của bạn cần các permission IAM. Để xem danh sách IAM action cho customer-managed runtime, xem [IAM actions](03-06-06-cmr-permissions.md). Để biết thêm về kiểm soát truy cập cho customer-managed runtime, xem [Sharing and controlling access to customer-managed runtimes](03-06-06-cmr-permissions.md).

## 6. Tạo runtime

**📘 Theo docs AWS**

Bạn có thể tạo runtime bằng Lambda console hoặc AWS CLI.

### 6.1 Tạo runtime (console)

**Để tạo runtime (console)**

1. Mở [trang Runtimes](https://console.aws.amazon.com/lambda/home#/runtimes) của Lambda console.
2. Chọn **Create runtime**.
3. Trong khung **Runtime basic information**, ở **Runtime name**, nhập tên cho runtime.
4. Tùy chọn, mở rộng **Additional settings**, rồi nhập **Runtime description** và **License information**.
5. Trong khung **Runtime version configuration**, ở **Runtime version name**, nhập tên cho runtime version đầu tiên.
6. Ở **Image source**, làm một trong các việc sau:
   - Để dùng image trong tài khoản của bạn, đảm bảo **Owned by you** đang được chọn. Chọn **Browse ECR**, rồi chọn Amazon ECR repository và runtime version image.
   - Để dùng image mà tài khoản khác chia sẻ với bạn, chọn **Shared with you**, rồi dán URI của container image.
7. Tùy chọn, nhập **Release notes** cho runtime version.
8. Tùy chọn, để tạo luôn một runtime alias, trong khung **Runtime alias configuration**, nhập **Runtime alias name**. Bạn cũng có thể nhập **Alias description**.

Ngoài runtime, console còn tạo runtime version đầu tiên của bạn. Nếu bạn đã nhập tên alias, console cũng tạo một runtime alias trỏ tới runtime version đó.

### 6.2 Tạo runtime (AWS CLI)

**Để tạo runtime (AWS CLI)**

1. Để tạo runtime, chạy lệnh `create-runtime`. Ví dụ sau tạo runtime tên `companyphp8` có mô tả, thông tin license và hai tag.

```bash
aws lambda-core create-runtime \
  --name companyphp8 \
  --description "PHP 8 runtime with company-approved extensions" \
  --license-info "PHP License v3.01. Includes components under the MIT and Apache-2.0 licenses." \
  --tags Team=platform,Project=runtimes
```

   Bạn sẽ thấy output tương tự như sau:

```json
{
    "Arn": "arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8",
    "Name": "companyphp8",
    "Description": "PHP 8 runtime with company-approved extensions",
    "LicenseInfo": "PHP License v3.01. Includes components under the MIT and Apache-2.0 licenses.",
    "Created": "2026-10-05T17:21:09.112Z",
    "LastModified": "2026-10-05T17:21:09.112Z"
}
```

   Output không có `ReleaseLifecycle` vì bạn chưa đặt nó. Output không có tag.

   Nếu tài khoản và Region của bạn đã có runtime cùng tên, lệnh thất bại.

2. Lưu giá trị `Arn` từ output. Bạn dùng runtime ARN để cấp quyền truy cập runtime và quản lý tag của nó. Runtime consumer dùng nó để cấu hình function của họ.
3. Để kiểm tra runtime, chạy lệnh `get-runtime`. Bạn có thể chỉ định tên runtime hoặc runtime ARN.

```bash
aws lambda-core get-runtime --runtime-name companyphp8
```

   Output có cùng các thuộc tính như output của `create-runtime`.

4. (Tùy chọn) Để liệt kê mọi runtime trong tài khoản của bạn ở Region hiện tại, chạy lệnh `list-runtimes`.

```bash
aws lambda-core list-runtimes
```

   Bạn sẽ thấy output tương tự như sau:

```json
{
    "Items": [
        {
            "Arn": "arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8",
            "Name": "companyphp8",
            "Description": "PHP 8 runtime with company-approved extensions",
            "LicenseInfo": "PHP License v3.01. Includes components under the MIT and Apache-2.0 licenses.",
            "Created": "2026-10-05T17:21:09.112Z",
            "LastModified": "2026-10-05T17:21:09.112Z"
        }
    ]
}
```

   Lệnh trả về mọi runtime. Để giới hạn output, dùng `--max-items`.

Runtime của bạn giờ đã tồn tại, nhưng function chưa dùng được nó. Tiếp theo, tạo một runtime version và một runtime alias. Xem thêm [Bước tiếp theo](#9-bước-tiếp-theo).

**💡 Giải thích thêm**

| | Console | AWS CLI |
| --- | --- | --- |
| Tạo runtime | Có | Có |
| Tạo runtime version đầu tiên | Làm luôn trong cùng trang | Bước riêng |
| Tạo runtime alias | Làm luôn nếu bạn nhập tên alias | Bước riêng |

## 7. Cập nhật runtime

**📘 Theo docs AWS**

Sau khi tạo runtime, bạn có thể cập nhật mô tả, thông tin license và thông tin vòng đời của nó. Bạn không thể đổi tên runtime. Để dùng tên khác, tạo runtime mới.

Khi bạn cập nhật runtime, Lambda chỉ thay đổi các thuộc tính bạn chỉ định. Các thuộc tính bạn bỏ qua giữ giá trị hiện tại, trừ `ReleaseLifecycle`. Vòng đời bạn chỉ định thay thế vòng đời hiện có. Lambda không gộp theo từng trường. Nếu bạn bỏ qua `ReleaseLifecycle`, Lambda xóa trắng vòng đời hiện có. Để đổi một trường của vòng đời, hoặc giữ nguyên vòng đời khi cập nhật thuộc tính khác, hãy chỉ định vòng đời đầy đủ trong request. Để biết thêm về các thiết lập vòng đời, xem [Rules for release states and dates](03-06-08-cmr-lifecycle.md).

**💡 Giải thích thêm**

Đây là chỗ dễ mắc lỗi: chỉ sửa mô tả mà quên truyền lại `--release-lifecycle` là **mất luôn vòng đời đã đặt**.

| Bạn bỏ qua | Kết quả |
| --- | --- |
| `Description` hoặc `LicenseInfo` | Giữ giá trị cũ |
| `ReleaseLifecycle` | Bị xóa trắng |

### 7.1 Cập nhật runtime (console)

**📘 Theo docs AWS**

**Để cập nhật runtime (console)**

1. Mở [trang Runtimes](https://console.aws.amazon.com/lambda/home#/runtimes) của Lambda console.
2. Chọn runtime cần cập nhật.
3. Chọn **Runtime actions**, rồi chọn **Edit basic information**.
4. Cập nhật **Runtime description**, **License information**, hoặc cả hai.
5. Chọn **Save basic information**.

Bảng **Runtime configuration** hiển thị mô tả runtime và thông tin license đã cập nhật.

### 7.2 Cập nhật runtime (AWS CLI)

**Để cập nhật runtime (AWS CLI)**

1. Để cập nhật runtime, chạy lệnh `update-runtime`. Ví dụ sau đổi mô tả của runtime `companyphp8`. Thông tin license không đổi. Ví dụ không có tùy chọn `--release-lifecycle`, nên nó cũng xóa trắng mọi vòng đời trên runtime. Để giữ vòng đời, chạy lệnh `get-runtime` để lấy vòng đời hiện tại. Sau đó truyền vòng đời đầy đủ trong tùy chọn `--release-lifecycle`.

```bash
aws lambda-core update-runtime \
  --runtime-name companyphp8 \
  --description "PHP 8 runtime with company-approved extensions and monitoring agent"
```

   Bạn sẽ thấy output tương tự như sau:

```json
{
    "Arn": "arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8",
    "Name": "companyphp8",
    "Description": "PHP 8 runtime with company-approved extensions and monitoring agent",
    "LicenseInfo": "PHP License v3.01. Includes components under the MIT and Apache-2.0 licenses.",
    "Created": "2026-10-05T17:21:09.112Z",
    "LastModified": "2026-10-05T18:02:44.508Z"
}
```

   Để cập nhật thông tin license, dùng tùy chọn `--license-info`. Để cập nhật thông tin vòng đời, dùng tùy chọn `--release-lifecycle`. Để xem ví dụ cập nhật vòng đời, xem [Runtime lifecycle](03-06-08-cmr-lifecycle.md).

2. Để kiểm tra thay đổi, chạy lệnh `get-runtime` và xem thuộc tính đã cập nhật cùng giá trị `LastModified`.

```bash
aws lambda-core get-runtime --runtime-name companyphp8
```

## 8. Quản lý tag của runtime

**📘 Theo docs AWS**

Để thêm, xem và gỡ tag trên một runtime hiện có, dùng các lệnh tag của Lambda với runtime ARN. Tag bạn thêm bằng `tag-resource` được cộng vào các tag hiện có. Nếu tag key đã tồn tại, giá trị mới thay thế giá trị hiện có.

**Để quản lý tag của runtime (AWS CLI)**

1. Để thêm hoặc đổi tag, chạy lệnh `tag-resource`.

```bash
aws lambda tag-resource \
  --resource arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8 \
  --tags CostCenter=1234
```

   Lệnh này không tạo output.

2. Để xem tag của runtime, chạy lệnh `list-tags`.

```bash
aws lambda list-tags \
  --resource arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8
```

   Bạn sẽ thấy output tương tự như sau:

```json
{
    "Tags": {
        "Team": "platform",
        "Project": "runtimes",
        "CostCenter": "1234"
    }
}
```

3. Để gỡ tag, chạy lệnh `untag-resource` với key của các tag cần gỡ.

```bash
aws lambda untag-resource \
  --resource arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8 \
  --tag-keys CostCenter
```

   Lệnh này không tạo output. Để kiểm tra rằng Lambda đã gỡ tag, chạy lại lệnh `list-tags`.

## 9. Bước tiếp theo

**📘 Theo docs AWS**

Sau khi tạo runtime, hoàn thành các việc sau để function dùng được nó:

- Để build và push runtime image lên Amazon ECR, xem [Building runtime images](03-06-01-00-cmr-building-images.md).
- Để tạo runtime version từ image, xem [Runtime versions](03-06-02-01-cmr-versions.md).
- Để tạo runtime alias mà function tham chiếu được, xem [Runtime aliases](03-06-02-02-cmr-aliases.md).
- Để chia sẻ runtime với tài khoản khác, xem [Sharing and controlling access to customer-managed runtimes](03-06-06-cmr-permissions.md).

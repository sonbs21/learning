# Runtime aliases

> Nguồn: **AWS Lambda Developer Guide — Runtime aliases**
> <https://docs.aws.amazon.com/lambda/latest/dg/cmr-aliases.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Runtime alias hoạt động như thế nào](#1-runtime-alias-hoạt-động-như-thế-nào)
2. [Bản cập nhật alias tới function như thế nào](#2-bản-cập-nhật-alias-tới-function-như-thế-nào)
3. [Các chiến lược alias](#3-các-chiến-lược-alias)
4. [Tính tương thích của alias](#4-tính-tương-thích-của-alias)
5. [Vòng đời của alias](#5-vòng-đời-của-alias)
6. [Các trạng thái của alias](#6-các-trạng-thái-của-alias)
7. [Tên alias](#7-tên-alias)
8. [Permission cho runtime alias](#8-permission-cho-runtime-alias)
9. [Tạo runtime alias](#9-tạo-runtime-alias)
10. [Cập nhật alias để rollout bản cập nhật runtime](#10-cập-nhật-alias-để-rollout-bản-cập-nhật-runtime)
11. [Roll back bản cập nhật runtime](#11-roll-back-bản-cập-nhật-runtime)
12. [Xem runtime alias](#12-xem-runtime-alias)
13. [Ví dụ: Rollout theo giai đoạn qua các alias](#13-ví-dụ-rollout-theo-giai-đoạn-qua-các-alias)
14. [Xóa runtime alias](#14-xóa-runtime-alias)
15. [Bước tiếp theo](#15-bước-tiếp-theo)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Runtime alias là một cái tên trỏ tới một runtime version. Function luôn dùng customer-managed runtime thông qua alias. Với vai trò runtime publisher, bạn rollout bản cập nhật bằng cách trỏ alias sang version mới. Bạn roll back bằng cách trỏ nó về version cũ. Chủ đề này giải thích alias hoạt động thế nào và cách quản lý chúng.

Runtime consumer cũng có thể dùng chủ đề này để biết khi nào bản cập nhật alias tới function của họ, và cách chọn alias.

## 1. Runtime alias hoạt động như thế nào

**📘 Theo docs AWS**

Mỗi alias thuộc về một runtime, và trỏ tới một version của runtime đó. Để dùng customer-managed runtime, runtime consumer đặt runtime của function thành `custom`. Sau đó consumer chỉ định runtime ARN và một tên alias trong runtime configuration của function. Ví dụ:

```bash
aws lambda create-function \
  --function-name my-function \
  --runtime custom \
  --runtime-config RuntimeArn=arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8,RuntimeAlias=prod \
  ...
```

Để biết thêm về cách consumer cấu hình function, xem [Using a customer-managed runtime](03-06-03-cmr-using.md).

Mỗi alias có một Amazon Resource Name (ARN) theo định dạng `arn:aws:lambda:region:account-id:runtime/runtime-name/alias/alias-name`.

Ví dụ, alias `prod` của runtime `companyphp8` có ARN `arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8/alias/prod`.

Khi bạn trỏ alias sang version khác, các function dùng alias ở runtime update mode **Auto** chuyển sang version đó ở lần cold start tiếp theo. Bạn không cần cập nhật hay deploy lại các function này. Function ở các runtime update mode khác không tự động chuyển. Xem thêm [mục 2](#2-bản-cập-nhật-alias-tới-function-như-thế-nào). Để roll back, bạn trỏ alias về runtime version trước đó.

Không function nào dùng runtime version mới cho tới khi có alias trỏ tới nó. Ngoại lệ là function mà consumer đặt về version đó bằng runtime update mode **Manual**.

## 2. Bản cập nhật alias tới function như thế nào

**📘 Theo docs AWS**

Thời điểm function nhận thay đổi của alias phụ thuộc vào runtime update mode của nó. Consumer đặt mode bằng runtime management controls. Xem thêm [Runtime update modes](03-05-01-00-runtimes-update.md) và [Managing Lambda runtime updates](03-05-01-01-runtime-management-configure-settings.md).

Bảng sau cho biết khi nào Lambda phân giải alias thành runtime version ở từng mode.

**Việc phân giải alias theo runtime update mode**

| Runtime update mode | Khi nào Lambda phân giải alias |
| --- | --- |
| Auto (mặc định) | Ở mỗi lần cold start. Function nhận thay đổi của alias vào lần tiếp theo Lambda khởi tạo execution environment mới. |
| Function update | Khi bạn tạo hoặc cập nhật function. Gồm các lời gọi CreateFunction, UpdateFunctionCode và UpdateFunctionConfiguration. |
| Manual | Không bao giờ. Lambda bỏ qua alias, và function dùng runtime version bạn chỉ định. |

Với mode **Auto**, bản cập nhật alias không tới mọi function cùng lúc. Lambda thay thế execution environment theo thời gian, nên bản cập nhật rollout dần khi các environment mới khởi động. Các environment đang chạy giữ version cũ cho tới khi Lambda thay thế chúng.

Customer-managed runtime không dùng [rollout hai giai đoạn](03-05-01-00-runtimes-update.md) mà Lambda dùng cho Lambda-managed runtime. Bạn kiểm soát nhịp độ rollout bằng cách chọn thời điểm cập nhật từng alias. Xem thêm [Deploying runtime updates](03-06-04-cmr-deploy-updates.md).

## 3. Các chiến lược alias

**📘 Theo docs AWS**

Bạn quyết định tạo bao nhiêu alias, và mỗi alias trỏ tới version nào. Các chiến lược sau là phổ biến. Cũng có thể dùng các mẫu khác.

- **Một alias** – Tạo một alias, như `stable`, cho mọi function dùng. Chiến lược này đơn giản và phù hợp khi bạn đang xây dựng runtime.
- **Chia giai đoạn theo môi trường** – Tạo một alias cho mỗi giai đoạn trong quy trình phát hành, như `dev`, `test` và `prod`. Bạn rollout từng runtime version mới lần lượt tới từng alias. Nhờ đó consumer có thể phát hiện vấn đề ở dev và test trước khi bản cập nhật tới prod.
- **Semantic versioning** – Runtime đại diện cho một major version, và mỗi alias đại diện cho một minor version. Bạn tạo một runtime version cho mỗi bản patch, và chỉ trỏ alias của minor version tương ứng tới nó. Consumer chọn một minor version và tự động nhận các bản patch. Consumer quyết định khi nào chuyển function sang minor version mới.

Bảng sau cho thấy một ví dụ về chiến lược chia giai đoạn cho runtime `companyphp8`. Publisher đã rollout version `v8.3.2` tới các alias `dev` và `test`, nhưng chưa tới `prod`.

**Ví dụ alias chia giai đoạn**

| Alias | Runtime version |
| --- | --- |
| dev | v8.3.2 |
| test | v8.3.2 |
| prod | v8.3.1 |

Bảng sau cho thấy một ví dụ về chiến lược semantic versioning cho runtime `companyphp8`. Mỗi bản patch chỉ ánh xạ tới alias minor version của chính nó. Ví dụ, version `v8.3.2` không bao giờ ánh xạ tới alias `php8.4`.

**Ví dụ alias theo semantic versioning**

| Alias | Runtime version |
| --- | --- |
| php8.3 | v8.3.2 |
| php8.4 | v8.4.1 |

## 4. Tính tương thích của alias

**📘 Theo docs AWS**

Mỗi alias có một object `Compatibility` cho consumer biết họ có thể dựa vào điều gì khi dùng alias. Nó gồm các trường sau:

- `Architectures` – Các [instruction set architecture](03-07-06-foundation-arch.md) mà function dùng được với alias: `x86_64`, `arm64`, hoặc cả hai.
- `IntegrationModels` – Cách runtime tích hợp với Lambda. Giá trị là `RuntimeAPI`, nghĩa là runtime dùng được với Lambda Event Function.
- `ManagedInstances` – Function trên [Lambda Managed Instances](03-15-00-lambda-managed-instances.md) có dùng được alias không.

Bạn không đặt trực tiếp tính tương thích của alias. Các thao tác tạo hoặc cập nhật alias không có tùy chọn nào cho việc này. Thay vào đó, alias phản chiếu tính tương thích của runtime version mà nó trỏ tới. Runtime version lấy tính tương thích từ label và platform trong container image của nó. Khi bạn trỏ alias sang version khác, tính tương thích của alias đổi theo version đó. Để biết từng capability nghĩa là gì, và label cùng platform của image đặt nó thế nào, xem [Architectures and feature compatibility](03-06-01-00-cmr-building-images.md). Để biết version có tính tương thích từ đâu, xem [Runtime version compatibility](03-06-02-01-cmr-versions.md).

### 4.1 Lambda kiểm tra tính tương thích của alias như thế nào

Lambda dùng tính tương thích của alias theo các cách sau:

- **Khi bạn trỏ alias tới một version** – Bạn không thể trỏ alias tới một runtime version bỏ đi capability hoặc kiến trúc mà version hiện tại của alias hỗ trợ. Việc cập nhật thất bại trừ khi version mới hỗ trợ ít nhất mọi capability và kiến trúc của version hiện tại. Quy tắc này bảo vệ các function đang dùng alias.
- **Khi consumer tạo hoặc cập nhật function** – Lambda kiểm tra function theo tính tương thích của alias. Kiến trúc của function phải nằm trong `Architectures` của alias. Nếu function chạy trên Lambda Managed Instances, alias phải hỗ trợ Lambda Managed Instances. Nếu không, request thất bại.

Vì bạn không thể trỏ alias tới một version bỏ đi capability, alias không bao giờ lấy mất capability hoặc kiến trúc mà consumer đang dựa vào.

### 4.2 Thêm capability hoặc kiến trúc vào alias

Vì alias phản chiếu version mà nó trỏ tới, bạn thêm capability hoặc kiến trúc vào alias bằng cách trỏ nó tới một version có capability đó. Làm theo các bước sau:

1. Build một image hỗ trợ capability hoặc kiến trúc mới. Với capability, thêm label tương ứng. Với kiến trúc, build image cho platform đó. Xem thêm [Architectures and feature compatibility](03-06-01-00-cmr-building-images.md).
2. Publish một runtime version từ image. Xem thêm [Runtime versions](03-06-02-01-cmr-versions.md).
3. Trỏ alias tới version mới. Khi đó alias có thêm capability hoặc kiến trúc. Xem hướng dẫn ở [mục 10](#10-cập-nhật-alias-để-rollout-bản-cập-nhật-runtime).

Thêm capability hoặc kiến trúc không ảnh hưởng tới các function hiện có.

### 4.3 Ngừng cung cấp một capability

Bạn không thể gỡ capability hoặc kiến trúc khỏi alias bằng cách trỏ alias tới một version bỏ nó. Lambda chặn việc cập nhật đó để bảo vệ các function đang dùng alias. Để ngừng cung cấp một capability, tạo alias mới (hoặc runtime mới) cho các version không có capability đó. Sau đó đề nghị consumer chuyển function sang alias này khi họ sẵn sàng. Xem thêm [Tạo runtime alias](#9-tạo-runtime-alias).

> **Cảnh báo**
>
> Sau khi Lambda xóa vĩnh viễn một alias, bạn có thể tạo lại alias cùng tên. Nếu alias được tạo lại trỏ tới một version không hỗ trợ capability mà function cần, function đó trở nên không tương thích với runtime version của nó. Function chuyển sang trạng thái `Inactive`. Các execution environment hiện có tiếp tục xử lý invocation, nhưng những invocation cần cold start sẽ thất bại. Sau khi bạn khôi phục tính tương thích, function tự động trở lại trạng thái `Active`. Xem thêm [Runtime lifecycle and function states](03-06-03-cmr-using.md).

## 5. Vòng đời của alias

**📘 Theo docs AWS**

Bạn có thể đặt vòng đời phát hành trên runtime và trên từng alias. Vòng đời gồm trạng thái phát hành và ngày deprecation. Nó cũng gồm các ngày Lambda chặn việc tạo và cập nhật function. Vòng đời của alias hữu ích khi các alias đại diện cho các nhánh riêng của runtime, như `al2023` và `al2027`. Khi đó bạn có thể deprecate từng nhánh độc lập.

Vòng đời của alias là tùy chọn. Nếu bạn đặt vòng đời trên alias, vòng đời đó thay thế vòng đời của runtime cho riêng alias này. Các ngày của alias có thể sớm hơn hoặc muộn hơn các ngày của runtime. Xem thêm [Runtime lifecycle](03-06-08-cmr-lifecycle.md).

## 6. Các trạng thái của alias

**📘 Theo docs AWS**

Runtime alias ở một trong các trạng thái sau:

- `CREATING` – Lambda đang tạo alias.
- `ACTIVE` – Alias đã sẵn sàng để dùng.
- `UPDATING` – Lambda đang cập nhật alias.
- `PENDING_DELETION` – Alias đã được lên lịch xóa. Bạn có thể khôi phục nó cho tới khi hết thời gian chờ. Xem thêm [Resources scheduled for deletion](03-06-09-cmr-delete.md).
- `DELETING` – Lambda đang xóa alias.

Bạn chỉ cập nhật được alias khi nó ở trạng thái `ACTIVE`. Bạn không thể đổi thời gian chờ của alias đang ở trạng thái `PENDING_DELETION`. Nếu bạn xóa một alias đã được lên lịch xóa, request thành công nhưng không đổi thời gian chờ của alias. Để đổi lịch xóa, khôi phục alias rồi xóa lại. Xem thêm [Rescheduling a deletion](03-06-09-cmr-delete.md).

Alias đã lên lịch xóa vẫn giữ tên của nó cho tới khi Lambda xóa vĩnh viễn. Trước lúc đó, bạn không thể tạo alias cùng tên trong runtime. Xem thêm [Resources scheduled for deletion](03-06-09-cmr-delete.md).

## 7. Tên alias

**📘 Theo docs AWS**

Tên alias phải đáp ứng các yêu cầu sau:

- Có 1–128 ký tự
- Chỉ gồm chữ hoa, chữ thường, chữ số, dấu gạch dưới (`_`), dấu chấm (`.`) và dấu gạch ngang (`-`)
- Bắt đầu và kết thúc bằng chữ cái, chữ số hoặc dấu gạch dưới

Tên alias phân biệt hoa thường. Tên alias trở thành một phần của alias ARN.

## 8. Permission cho runtime alias

**📘 Theo docs AWS**

Để quản lý runtime alias, runtime publisher cần các permission IAM sau:

- `lambda:CreateRuntimeAlias`
- `lambda:GetRuntimeAlias`
- `lambda:UpdateRuntimeAlias`
- `lambda:DeleteRuntimeAlias`
- `lambda:ListRuntimeAliases`

Để dùng alias trong function, runtime consumer cần permission `lambda:AssociateRuntimeAlias` trên alias ARN. Lambda kiểm tra permission này khi consumer tạo function hoặc đổi runtime configuration của function, không kiểm tra lúc invocation. Xem thêm [Sharing and controlling access to customer-managed runtimes](03-06-06-cmr-permissions.md).

## 9. Tạo runtime alias

**📘 Theo docs AWS**

Tạo alias để function dùng được một runtime version. Sau khi tạo alias, chia sẻ runtime ARN và tên alias với các runtime consumer.

**Điều kiện tiên quyết**

- Một runtime version ở trạng thái `ACTIVE`. Xem thêm [Runtime versions](03-06-02-01-cmr-versions.md).
- Permission `lambda:CreateRuntimeAlias`.

**Để tạo runtime alias (console)**

1. Mở [trang Runtimes](https://console.aws.amazon.com/lambda/home#/runtimes) của Lambda console.
2. Chọn runtime, rồi chọn tab **Aliases**.
3. Chọn **Create alias**.
4. Ở **Runtime alias name**, nhập tên cho alias. Tên alias phải là duy nhất trong runtime này.
5. Tùy chọn, ở **Alias description**, nhập mô tả.
6. Ở **Runtime version**, chọn một runtime version có sẵn từ danh sách thả xuống.
7. Chọn **Create alias**.

**Để tạo runtime alias (AWS CLI)**

1. Để tạo alias, chạy lệnh `create-runtime-alias`.

```bash
aws lambda-core create-runtime-alias \
  --runtime-name companyphp8 \
  --name prod \
  --runtime-version v8.3.1 \
  --description "Production alias for the companyphp8 runtime"
```

   Ở `--runtime-name`, bạn có thể chỉ định tên runtime hoặc runtime ARN. Ở `--runtime-version`, chỉ định tên của runtime version. Alias lấy tính tương thích từ version này. Bạn không thể đặt trực tiếp tính tương thích trên alias. Xem thêm [Tính tương thích của alias](#4-tính-tương-thích-của-alias). Bạn cũng có thể chỉ định `--release-lifecycle` để đặt vòng đời cho alias. Xem thêm [Runtime lifecycle](03-06-08-cmr-lifecycle.md).

   Bạn sẽ thấy output tương tự như sau:

```json
{
    "Name": "prod",
    "Arn": "arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8/alias/prod",
    "RuntimeVersion": "v8.3.1",
    "RuntimeVersionArn": "arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8/version/v8.3.1",
    "State": "CREATING",
    "Description": "Production alias for the companyphp8 runtime",
    "Compatibility": {
        "Architectures": [
            "x86_64",
            "arm64"
        ],
        "IntegrationModels": [
            "RuntimeAPI"
        ],
        "ManagedInstances": "Supported"
    },
    "Created": "2026-10-05T17:00:00.000Z",
    "LastModified": "2026-10-05T17:00:00.000Z"
}
```

2. Để kiểm tra alias đã sẵn sàng để dùng, chạy lệnh `get-runtime-alias`.

```bash
aws lambda-core get-runtime-alias \
  --runtime-name companyphp8 \
  --name prod
```

   Lặp lại lệnh này cho tới khi giá trị của `State` là `ACTIVE`.

   Hoặc, để chờ tới khi alias sẵn sàng, chạy lệnh sau:

```bash
aws lambda-core wait runtime-alias-active \
  --runtime-name companyphp8 \
  --name prod
```

   Lệnh kết thúc khi alias `ACTIVE`.

Khi alias `ACTIVE`, consumer có thể cấu hình function để dùng nó. Xem thêm [Using a customer-managed runtime](03-06-03-cmr-using.md).

## 10. Cập nhật alias để rollout bản cập nhật runtime

**📘 Theo docs AWS**

Để rollout một runtime version mới, cập nhật alias trỏ tới version đó. Các function dùng alias ở mode **Auto** chuyển sang version mới ở lần cold start tiếp theo, không cần cập nhật function. Function ở các mode khác không tự động chuyển. Xem thêm [Controlling runtime updates](03-06-03-cmr-using.md).

**Điều kiện tiên quyết**

- Một runtime version mới ở trạng thái `ACTIVE`.
- Một alias ở trạng thái `ACTIVE`.
- Permission `lambda:UpdateRuntimeAlias`.

### 10.1 Cập nhật runtime alias (console)

**Để cập nhật runtime alias (console)**

1. Mở [trang Runtimes](https://console.aws.amazon.com/lambda/home#/runtimes) của Lambda console.
2. Chọn runtime, rồi chọn tab **Aliases**.
3. Chọn runtime alias cần cập nhật.
4. Chọn **Alias actions**, rồi chọn **Update alias**.
5. Cập nhật **Alias description**, chọn **Runtime version** khác từ danh sách thả xuống, hoặc cả hai.
6. Chọn **Update alias**.

### 10.2 Cập nhật runtime alias (AWS CLI)

**Để cập nhật runtime alias (AWS CLI)**

1. Để trỏ alias tới runtime version mới, chạy lệnh `update-runtime-alias`.

```bash
aws lambda-core update-runtime-alias \
  --runtime-name companyphp8 \
  --name prod \
  --runtime-version v8.3.2
```

   Tham số `--runtime-version` là bắt buộc. Nếu bạn bỏ qua `--description`, mô tả không đổi. Nếu bạn chỉ định `--release-lifecycle`, vòng đời bạn chỉ định thay thế vòng đời hiện có của alias. Nếu bạn bỏ qua `--release-lifecycle`, Lambda xóa trắng mọi vòng đời trên alias, và vòng đời ở cấp runtime được áp dụng. Để giữ vòng đời của alias, đưa vòng đời đầy đủ vào mỗi lần cập nhật. Xem thêm [Rules for release states and dates](03-06-08-cmr-lifecycle.md).

   Nếu version mới bỏ đi một capability hoặc kiến trúc mà version hiện tại của alias hỗ trợ, lệnh thất bại. Xem thêm [Tính tương thích của alias](#4-tính-tương-thích-của-alias).

2. Để kiểm tra việc cập nhật, chạy lệnh `get-runtime-alias`.

```bash
aws lambda-core get-runtime-alias \
  --runtime-name companyphp8 \
  --name prod
```

   Khi cập nhật xong, `State` là `ACTIVE` và `RuntimeVersion` là `v8.3.2`.

> **Quan trọng**
>
> Mọi request `update-runtime-alias` đều phải chỉ định runtime version, kể cả khi bạn chỉ đổi thiết lập khác, như mô tả. Tham số `RuntimeVersion` là bắt buộc. Nếu hai lần cập nhật chạy cùng lúc, một lần có thể ghi đè lần kia và đưa alias về version trước đó. Để tránh việc này, làm theo các cách sau:
>
> - Trước khi cập nhật alias, chạy lệnh `get-runtime-alias` để lấy runtime version hiện tại của nó. Nếu bạn không muốn đổi version, truyền version hiện tại trong request cập nhật.
> - Nếu alias có vòng đời riêng, đưa vòng đời đầy đủ vào tùy chọn `--release-lifecycle` của mọi request cập nhật. Nếu bạn bỏ qua `--release-lifecycle`, Lambda xóa trắng vòng đời của alias.
> - Chạy các lần cập nhật một alias lần lượt từng cái một. Ví dụ, chạy lần lượt từng deployment pipeline.

Function ở mode **Auto** nhận version mới ở lần cold start tiếp theo. Function ở mode **Function update** nhận nó vào lần tiếp theo chủ function cập nhật chúng. Function ở mode **Manual** không đổi. Xem thêm [mục 2](#2-bản-cập-nhật-alias-tới-function-như-thế-nào). Để giám sát rollout, xem [Deploying runtime updates](03-06-04-cmr-deploy-updates.md).

## 11. Roll back bản cập nhật runtime

**📘 Theo docs AWS**

Nếu version mới gây ra vấn đề, trỏ alias về version cũ. Function ở mode **Auto** nhận version trước đó ở lần cold start tiếp theo.

Để roll back runtime alias trong console, làm theo các bước ở [mục 10.1](#101-cập-nhật-runtime-alias-console). Ở **Runtime version**, chọn runtime version trước đó.

**Để roll back runtime alias (AWS CLI)**

1. Để trỏ alias về runtime version trước đó, chạy lệnh `update-runtime-alias`.

```bash
aws lambda-core update-runtime-alias \
  --runtime-name companyphp8 \
  --name prod \
  --runtime-version v8.3.1
```

2. Để kiểm tra việc roll back, chạy lệnh `get-runtime-alias`.

```bash
aws lambda-core get-runtime-alias \
  --runtime-name companyphp8 \
  --name prod
```

   Khi roll back xong, `State` là `ACTIVE` và `RuntimeVersion` là `v8.3.1`.

Runtime consumer cũng có thể roll back một function riêng lẻ. Để làm vậy, consumer đặt function về một runtime version trước đó bằng runtime update mode **Manual**. Xem thêm [Using a customer-managed runtime](03-06-03-cmr-using.md).

## 12. Xem runtime alias

**📘 Theo docs AWS**

Bạn có thể xem chi tiết một alias, hoặc liệt kê mọi alias của runtime.

Trong Lambda console, tab **Aliases** trên trang của runtime liệt kê các alias của runtime đó.

**Để xem runtime alias (AWS CLI)**

1. Để xem chi tiết một alias, chạy lệnh `get-runtime-alias`.

```bash
aws lambda-core get-runtime-alias \
  --runtime-name companyphp8 \
  --name prod
```

   Output gồm runtime version mà alias trỏ tới, trạng thái của alias, tính tương thích của nó, và vòng đời phát hành đang có hiệu lực.

2. Để liệt kê mọi alias của runtime, chạy lệnh `list-runtime-aliases`.

```bash
aws lambda-core list-runtime-aliases \
  --runtime-name companyphp8
```

   Bạn sẽ thấy output tương tự như sau:

```json
{
    "Items": [
        {
            "Name": "prod",
            "Arn": "arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8/alias/prod",
            "RuntimeVersion": "v8.3.1",
            "RuntimeVersionArn": "arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8/version/v8.3.1",
            "State": "ACTIVE",
            "Description": "Production alias for the companyphp8 runtime",
            "Compatibility": {
                "Architectures": [
                    "x86_64",
                    "arm64"
                ],
                "IntegrationModels": [
                    "RuntimeAPI"
                ],
                "ManagedInstances": "Supported"
            },
            "Created": "2026-10-05T17:00:00.000Z",
            "LastModified": "2026-10-05T17:00:00.000Z"
        }
    ]
}
```

   Lệnh trả về mọi alias. Để giới hạn output, dùng `--max-items`.

## 13. Ví dụ: Rollout theo giai đoạn qua các alias

**📘 Theo docs AWS**

Ví dụ sau rollout runtime version `v8.3.2` qua các alias `dev`, `test` và `prod` của runtime `companyphp8`. Giữa mỗi bước, kiểm tra rằng các function dùng alias vừa cập nhật hoạt động như mong đợi. Để được hướng dẫn về giám sát, xem [Deploying runtime updates](03-06-04-cmr-deploy-updates.md).

```bash
# Step 1: Roll out to development
aws lambda-core update-runtime-alias --runtime-name companyphp8 --name dev --runtime-version v8.3.2

# Step 2: After validating dev, roll out to test
aws lambda-core update-runtime-alias --runtime-name companyphp8 --name test --runtime-version v8.3.2

# Step 3: After validating test, roll out to production
aws lambda-core update-runtime-alias --runtime-name companyphp8 --name prod --runtime-version v8.3.2
```

Nếu bạn phát hiện vấn đề ở bất kỳ giai đoạn nào, roll back alias đó về `v8.3.1`, và không cập nhật các alias sau.

## 14. Xóa runtime alias

**📘 Theo docs AWS**

Bạn không thể xóa runtime version khi còn alias trỏ tới nó. Sau khi xóa alias, bạn có thể xóa version. Để biết thêm về việc xóa alias và các tài nguyên runtime khác, xem [Deleting and restoring runtimes](03-06-09-cmr-delete.md).

## 15. Bước tiếp theo

**📘 Theo docs AWS**

Sau khi tạo alias, xem các chủ đề sau:

- Để chia sẻ runtime với consumer và cấp cho họ quyền dùng alias, xem [Sharing and controlling access to customer-managed runtimes](03-06-06-cmr-permissions.md).
- Để biết consumer cấu hình function dùng alias thế nào, xem [Using a customer-managed runtime](03-06-03-cmr-using.md).
- Để lên kế hoạch và giám sát việc rollout bản cập nhật runtime, xem [Deploying runtime updates](03-06-04-cmr-deploy-updates.md).

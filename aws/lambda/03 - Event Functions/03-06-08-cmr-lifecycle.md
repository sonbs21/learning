# Runtime lifecycle

> Nguồn: **AWS Lambda Developer Guide — Runtime lifecycle**
> <https://docs.aws.amazon.com/lambda/latest/dg/cmr-lifecycle.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Báo cho consumer về thay đổi vòng đời](#1-báo-cho-consumer-về-thay-đổi-vòng-đời)
2. [Trạng thái phát hành và các ngày trong vòng đời](#2-trạng-thái-phát-hành-và-các-ngày-trong-vòng-đời)
3. [Lambda áp dụng các ngày chặn như thế nào](#3-lambda-áp-dụng-các-ngày-chặn-như-thế-nào)
4. [Quy tắc cho trạng thái phát hành và các ngày](#4-quy-tắc-cho-trạng-thái-phát-hành-và-các-ngày)
5. [Vòng đời cấp runtime và cấp alias](#5-vòng-đời-cấp-runtime-và-cấp-alias)
6. [Runtime consumer thấy vòng đời như thế nào](#6-runtime-consumer-thấy-vòng-đời-như-thế-nào)
7. [So sánh với deprecation của Lambda-managed runtime](#7-so-sánh-với-deprecation-của-lambda-managed-runtime)
8. [Lên kế hoạch deprecation](#8-lên-kế-hoạch-deprecation)
9. [Đặt vòng đời cho runtime](#9-đặt-vòng-đời-cho-runtime)
10. [Đặt vòng đời cho runtime alias](#10-đặt-vòng-đời-cho-runtime-alias)
11. [Xem thông tin vòng đời](#11-xem-thông-tin-vòng-đời)
12. [Ví dụ: Deprecate một runtime alias](#12-ví-dụ-deprecate-một-runtime-alias)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Với vai trò runtime publisher, bạn có thể dùng vòng đời phát hành (release lifecycle) để cho biết giai đoạn của một customer-managed runtime. Vòng đời cho runtime consumer biết runtime đang ở preview, đã generally available, hay đã deprecated. Nó cũng cho họ biết ngày runtime trở thành deprecated. Bạn còn có thể đặt các ngày mà Lambda bắt đầu chặn consumer tạo hoặc cập nhật Lambda Event Function dùng runtime.

Vòng đời phát hành là tùy chọn. Bạn có thể đặt nó trên runtime, trên runtime alias, hoặc trên cả hai. Chủ đề này dành cho runtime publisher đặt vòng đời và cho runtime consumer cần hiểu nó.

## 1. Báo cho consumer về thay đổi vòng đời

**📘 Theo docs AWS**

Lambda không gửi thông báo về customer-managed runtime. Ví dụ, Lambda không tạo AWS Health event, không gửi email, và không thêm kiểm tra AWS Trusted Advisor khi bạn deprecate một runtime. Với vai trò runtime publisher, bạn phải báo cho consumer về các thay đổi vòng đời.

Lambda hiển thị vòng đời phát hành cho consumer dưới dạng một thuộc tính của từng runtime alias. Consumer có thể xem nó bằng Lambda API. Với runtime trong tài khoản của chính bạn, bạn cũng có thể dùng Lambda console. Xem thêm [mục 6](#6-runtime-consumer-thấy-vòng-đời-như-thế-nào).

Chúng tôi khuyến nghị thông báo thay đổi vòng đời qua các kênh mà consumer của bạn đã dùng. Ví dụ gồm portal nội bộ, danh sách email, release notes, và mô tả của runtime hoặc alias. Cho consumer đủ thời gian chuyển đổi trước bất kỳ ngày chặn nào.

## 2. Trạng thái phát hành và các ngày trong vòng đời

**📘 Theo docs AWS**

Bạn đặt vòng đời trong object `ReleaseLifecycle`. Nó có các thuộc tính sau. Mọi thuộc tính đều là tùy chọn. Bạn chỉ định ngày theo UTC ở định dạng `yyyy-mm-dd`.

**Các thuộc tính của ReleaseLifecycle**

| Thuộc tính | Mô tả |
| --- | --- |
| `ReleaseState` | Trạng thái phát hành của runtime hoặc alias. Các giá trị hợp lệ:<br />• `PREVIEW` – Runtime có sẵn để test sớm và góp ý.<br />• `GA` – Runtime đã sẵn sàng cho production.<br />• `DEPRECATED` – Runtime đã deprecated. Chúng tôi khuyến nghị consumer chuyển sang runtime hoặc alias được hỗ trợ. |
| `DeprecationDate` | Ngày runtime hoặc alias trở thành deprecated. Từ ngày này trở đi, Lambda trả về `ReleaseState` là `DEPRECATED`. |
| `FunctionCreateBlockDate` | Ngày Lambda bắt đầu chặn các request `CreateFunction` dùng runtime hoặc alias. |
| `FunctionUpdateBlockDate` | Ngày Lambda bắt đầu chặn các request `UpdateFunctionCode` và `UpdateFunctionConfiguration` với function dùng runtime hoặc alias. |

Ba ngày này không phụ thuộc vào nhau. Bạn có thể đặt chúng theo bất kỳ thứ tự nào. Ví dụ, bạn có thể chặn việc tạo function trước ngày deprecation, hoặc deprecate runtime trước rồi chặn việc tạo function sau.

## 3. Lambda áp dụng các ngày chặn như thế nào

**📘 Theo docs AWS**

Các ngày chặn có hiệu lực vào đúng ngày bạn chỉ định, không phải ngày hôm sau. Từ ngày đó, Lambda áp dụng việc chặn như sau:

- Từ ngày `FunctionCreateBlockDate` trở đi, các request `CreateFunction` dùng runtime hoặc alias thất bại.
- Từ ngày `FunctionUpdateBlockDate` trở đi, các request `UpdateFunctionCode` và `UpdateFunctionConfiguration` với function dùng runtime hoặc alias thất bại.

Các ngày chặn chỉ ảnh hưởng tới ba thao tác này trên function. Chúng không ảnh hưởng tới invocation.

`DeprecationDate` thay đổi trạng thái phát hành mà Lambda báo. Tự nó không chặn thao tác nào trên function. Để chặn, đặt các ngày chặn.

Deprecation không bao giờ làm function của bạn ngừng chạy. Function dùng runtime hoặc alias tiếp tục chạy sau `DeprecationDate`. Chúng cũng tiếp tục chạy sau `FunctionCreateBlockDate` và `FunctionUpdateBlockDate`.

Bảng sau tóm tắt các ngày chặn và việc xóa ảnh hưởng tới các thao tác trên function thế nào. Mỗi cột cho thấy tác động của riêng một điều kiện. Nếu nhiều điều kiện cùng áp dụng, thao tác thất bại nếu bất kỳ điều kiện nào chặn nó.

**Thao tác trên function theo ngày chặn và trạng thái xóa**

| Thao tác | Từ function create block date trở đi | Từ function update block date trở đi | Runtime alias, hoặc runtime version mà function dùng ở mode **Manual**, đã được lên lịch xóa |
| --- | --- | --- | --- |
| Tạo function dùng alias (CreateFunction) | Thất bại | Được phép | Thất bại |
| Cập nhật code function (UpdateFunctionCode) | Được phép | Thất bại | Thất bại |
| Cập nhật cấu hình function để chỉ định alias (UpdateFunctionConfiguration) | Được phép | Thất bại | Thất bại |
| Cập nhật cấu hình khác của function, như memory hoặc timeout (UpdateFunctionConfiguration) | Được phép | Thất bại | Thất bại |
| Đặt function về một runtime version cụ thể (mode Manual) | Được phép | Được phép. Chuyển function về lại mode Auto thì thất bại. | Thất bại nếu version bạn chỉ định đã được lên lịch xóa. Chỉ định một version còn dùng được thì thành công, và sau đó bạn cập nhật lại được function. |
| Gọi function | Được phép | Được phép | Phụ thuộc vào việc runtime version hay runtime alias được lên lịch xóa, và vào runtime update mode của function. Xem chi tiết tại [How deletion affects functions](03-06-09-cmr-delete.md). |

Từ function update block date trở đi, bạn vẫn có thể cập nhật cấu hình function để chuyển function sang alias hoặc runtime khác.

Các ngày chặn không áp dụng cho function ở mode **Manual**. Để đưa một function như vậy về mode **Auto** hoặc **Function update**, alias của nó phải không bị chặn.

Consumer không thể bỏ qua các ngày chặn của customer-managed runtime. Consumer cần thêm thời gian có thể tạo customer-managed runtime của riêng họ từ runtime image của bạn, nếu bạn cung cấp các image đó. Xem thêm [Creating a runtime](03-06-02-00-cmr-create.md) và [Building runtime images](03-06-01-00-cmr-building-images.md).

Bạn cũng có thể ngăn consumer dùng runtime bằng cách gỡ permission của họ khỏi resource-based policy của runtime. Việc này chặn các request `CreateFunction` và `UpdateFunctionConfiguration` mới có tham chiếu runtime. Nó không ảnh hưởng tới các function đã dùng runtime. Khác với các ngày chặn, thay đổi permission chặn cả hai thao tác cùng lúc. Xem thêm [Sharing and controlling access to customer-managed runtimes](03-06-06-cmr-permissions.md).

## 4. Quy tắc cho trạng thái phát hành và các ngày

**📘 Theo docs AWS**

Lambda đảm bảo `ReleaseState` và `DeprecationDate` khớp nhau. Các quy tắc sau áp dụng khi bạn tạo hoặc cập nhật vòng đời phát hành:

- Nếu bạn đặt `ReleaseState` thành `DEPRECATED`, bạn cũng phải chỉ định `DeprecationDate`. `DeprecationDate` phải là hôm nay hoặc sớm hơn.
- Nếu bạn đặt `ReleaseState` thành `PREVIEW` hoặc `GA`, `DeprecationDate` phải muộn hơn hôm nay.
- Nếu bạn chỉ định `ReleaseLifecycle` mà không có `ReleaseState`, Lambda đặt trạng thái thành `GA`. Nếu `DeprecationDate` là hôm nay hoặc sớm hơn, Lambda đặt trạng thái thành `DEPRECATED` thay thế.

Nếu request không tuân theo các quy tắc này, nó thất bại với lỗi validation.

Khi bạn đọc vòng đời, Lambda tính trạng thái dựa trên ngày UTC hôm nay. Từ `DeprecationDate` trở đi, Lambda luôn trả về `ReleaseState` là `DEPRECATED`. Việc này diễn ra tự động. Bạn không cần tự cập nhật trạng thái.

Khi bạn cập nhật runtime hoặc alias, vòng đời bạn chỉ định thay thế vòng đời đang lưu trên tài nguyên đó. Lambda không gộp các vòng đời theo từng trường, nên các trường bạn bỏ qua sẽ bị gỡ. Nếu request cập nhật không có `ReleaseLifecycle`, Lambda xóa trắng vòng đời hiện có. Điều này áp dụng cho mọi lần cập nhật, kể cả những lần chỉ đổi thiết lập khác, như mô tả. Việc thay thế chỉ áp dụng cho tài nguyên bạn cập nhật. Nó không gộp vòng đời của alias với vòng đời của runtime.

Làm theo các cách sau khi bạn cập nhật runtime hoặc alias:

- Để đổi một trường của vòng đời, chỉ định vòng đời đầy đủ trong request cập nhật. Đưa vào mọi trường bạn muốn giữ.
- Để giữ nguyên vòng đời khi cập nhật các thiết lập khác, như mô tả, đưa vòng đời hiện tại vào request.
- Để lấy vòng đời hiện tại, chạy lệnh `get-runtime` cho runtime, hoặc lệnh `get-runtime-alias` cho alias. Response của `get-runtime-alias` hiển thị vòng đời áp dụng cho alias. Nếu alias không có vòng đời riêng, response hiển thị vòng đời cấp runtime. Trong trường hợp đó, đừng thêm nó vào lần cập nhật alias. Nếu không, alias sẽ có vòng đời riêng và không còn theo các thay đổi của vòng đời cấp runtime.

Nếu bạn xóa trắng vòng đời của alias, vòng đời cấp runtime lại áp dụng cho alias.

Response của `get-runtime-alias` không cho biết vòng đời thuộc về alias hay runtime. Để kiểm tra, so sánh nó với output của `get-runtime`. Nếu hai bên khớp nhau, có thể alias không có vòng đời riêng.

## 5. Vòng đời cấp runtime và cấp alias

**📘 Theo docs AWS**

Bạn có thể đặt vòng đời phát hành trên runtime, trên từng runtime alias, hoặc trên cả hai. Runtime version không có vòng đời.

- **Cấp runtime** – Vòng đời áp dụng cho mọi alias của runtime không có vòng đời riêng. Dùng cách này khi các alias là các giai đoạn phát hành của cùng một runtime, như `dev`, `test` và `prod`. Mọi giai đoạn dùng chung một vòng đời, nên bạn chỉ đặt một lần.
- **Cấp alias** – Vòng đời áp dụng cho một alias. Nó thay thế vòng đời cấp runtime với alias đó. Dùng cách này khi các alias là các nhánh riêng của runtime mà bạn ngừng ở những thời điểm khác nhau. Ví dụ, bạn có thể có các alias cho các phiên bản hệ điều hành hoặc major version ngôn ngữ khác nhau.

Nếu alias có vòng đời riêng, Lambda chỉ dùng vòng đời của alias cho alias đó. Lambda không gộp nó với vòng đời cấp runtime. Alias không kế thừa thuộc tính nào ở cấp runtime, kể cả thuộc tính mà vòng đời của alias không đặt. Nếu bạn muốn alias có ngày chặn, đặt nó trong vòng đời của alias.

Vòng đời của alias là một phần ghi đè tùy chọn cho vòng đời của runtime. Các ngày trong vòng đời của alias có thể sớm hơn hoặc muộn hơn các ngày tương ứng trên runtime.

Ví dụ, một runtime tên `java8` có hai alias, `al2` và `al2023`. Mỗi alias dùng một phiên bản Amazon Linux khác nhau. Với các thiết lập sau, bạn có thể ngừng nhánh `al2` trước phần còn lại của runtime:

**Ví dụ: Ngày deprecation cấp runtime và cấp alias**

| Tài nguyên | Vòng đời đặt trên tài nguyên | Ngày deprecation có hiệu lực |
| --- | --- | --- |
| java8 (runtime) | DeprecationDate: 2030-06-30 | 2030-06-30 |
| al2 (alias) | DeprecationDate: 2027-06-30 | 2027-06-30. Vòng đời của alias thay thế vòng đời của runtime. |
| al2023 (alias) | Không có | 2030-06-30. Alias kế thừa vòng đời của runtime. |

Trong ví dụ này, nếu sau đó bạn thêm `FunctionUpdateBlockDate` vào vòng đời của runtime `java8`, ngày chặn áp dụng cho `al2023` nhưng không áp dụng cho `al2`. Alias `al2` chỉ dùng vòng đời của chính nó.

## 6. Runtime consumer thấy vòng đời như thế nào

**📘 Theo docs AWS**

Consumer thấy vòng đời phát hành dưới dạng một thuộc tính của từng runtime alias. Khi bạn gọi `GetRuntimeAlias` hoặc `ListRuntimeAliases`, `ReleaseLifecycle` trong response là vòng đời áp dụng cho alias. Nếu alias có vòng đời riêng, Lambda trả về vòng đời đó. Nếu không, Lambda trả về vòng đời cấp runtime. Nếu không cái nào được đặt, response không có `ReleaseLifecycle`.

Với runtime trong tài khoản của bạn, Lambda console cũng hiển thị thông tin vòng đời. Nếu runtime ở tài khoản khác, dùng AWS CLI hoặc Lambda API.

Consumer ở tài khoản khác cần publisher cấp `lambda:GetRuntimeAlias` và `lambda:ListRuntimeAliases` trong resource-based policy của runtime. Xem thêm [Sharing a customer-managed runtime](03-06-06-cmr-permissions.md).

Nếu bạn là runtime consumer, chúng tôi khuyến nghị kiểm tra vòng đời của các alias mà function của bạn dùng. Lên kế hoạch chuyển đổi trước các ngày chặn. Xem hướng dẫn ở [mục 11](#11-xem-thông-tin-vòng-đời).

## 7. So sánh với deprecation của Lambda-managed runtime

**📘 Theo docs AWS**

Vòng đời của customer-managed runtime dùng cùng mô hình ngày chặn như Lambda-managed runtime. Tuy nhiên, runtime publisher là bên đặt lịch. Bảng sau tóm tắt các khác biệt. Để biết thêm về Lambda-managed runtime, xem [Runtime deprecation](03-05-02-runtime-support-policy.md).

**Deprecation của Lambda-managed runtime và customer-managed runtime**

| Chủ đề | Lambda-managed runtime | Customer-managed runtime |
| --- | --- | --- |
| Ai đặt lịch | AWS, dựa trên chính sách deprecation | Runtime publisher |
| Ngày chặn | Lambda chặn việc tạo function ít nhất 30 ngày sau deprecation. Lambda chặn việc cập nhật function ít nhất 60 ngày sau deprecation. | Tùy chọn. Bạn chọn các ngày, và chúng có thể theo bất kỳ thứ tự nào. |
| Phạm vi | Từng runtime identifier, như python3.14 | Từng runtime, từng runtime alias, hoặc cả hai |
| Trạng thái phát hành | Được hỗ trợ hoặc deprecated | PREVIEW, GA hoặc DEPRECATED |
| Thông báo | Health Dashboard, email và AWS Trusted Advisor | Lambda không gửi. Publisher thông báo cho consumer. |
| Invocation sau các ngày chặn | Tiếp tục | Tiếp tục |

## 8. Lên kế hoạch deprecation

**📘 Theo docs AWS**

Để ngừng một runtime hoặc alias với ít tác động nhất tới consumer, chúng tôi khuyến nghị các bước sau:

1. Publish runtime hoặc alias kế nhiệm, để consumer có một đích được hỗ trợ. Xem thêm [Creating a runtime](03-06-02-00-cmr-create.md) và [Runtime aliases](03-06-02-02-cmr-aliases.md).
2. Đặt `DeprecationDate` và, nếu bạn định áp dụng lịch này một cách bắt buộc, đặt các ngày chặn. Xem hướng dẫn ở [Đặt vòng đời cho runtime](#9-đặt-vòng-đời-cho-runtime) và [Đặt vòng đời cho runtime alias](#10-đặt-vòng-đời-cho-runtime-alias).
3. Thông báo cho consumer. Nêu các ngày và runtime hoặc alias kế nhiệm.
4. Theo dõi việc chuyển đổi bằng cách giám sát metric `RuntimeInvocations` của từng alias. Xem thêm [Monitoring customer-managed runtimes](03-06-05-cmr-monitoring.md).
5. Sau khi consumer đã chuyển đổi, xóa alias, các runtime version hoặc runtime mà bạn không còn cần. Xem thêm [Deleting and restoring runtimes](03-06-09-cmr-delete.md).

> **Quan trọng**
>
> Xóa runtime alias hoặc runtime version có thể khiến invocation thất bại với các function vẫn dùng nó. Khác với các ngày chặn, việc xóa ảnh hưởng tới function đang chạy. Trước khi xóa một tài nguyên, xác nhận rằng consumer không còn dùng nó.

## 9. Đặt vòng đời cho runtime

**📘 Theo docs AWS**

Bạn có thể đặt vòng đời phát hành khi tạo runtime, hoặc thêm hay đổi nó sau. Vòng đời cấp runtime áp dụng cho mọi alias không có vòng đời riêng.

**Để đặt vòng đời cho runtime (console)**

1. Mở [trang Runtimes](https://console.aws.amazon.com/lambda/home#/runtimes) của Lambda console.
2. Chọn runtime.
3. Chọn **Manage runtime lifecycle**.
4. Ở **Release status**, chọn một release status.
5. Nhập các ngày bạn muốn đặt cho **Deprecation date**, **Block function creation** và **Block function update**.
6. Chọn **Save settings**.

> **Lưu ý**
>
> Các ngày là tùy chọn. Nếu bạn đặt release status thành **Deprecated**, ngày deprecation là bắt buộc và phải là hôm nay hoặc sớm hơn.

**Để đặt vòng đời cho runtime mới (AWS CLI)**

- Để đặt vòng đời khi tạo runtime, chạy lệnh `create-runtime` với tùy chọn `--release-lifecycle`. Ví dụ sau tạo runtime tên `companyphp8` ở trạng thái `PREVIEW`.

```bash
aws lambda-core create-runtime \
  --name companyphp8 \
  --description "PHP 8 runtime for Example Corp" \
  --release-lifecycle ReleaseState=PREVIEW \
  --region us-east-1
```

**Để đặt hoặc đổi vòng đời cho runtime hiện có (AWS CLI)**

- Để đặt hoặc đổi vòng đời của runtime hiện có, chạy lệnh `update-runtime` với tùy chọn `--release-lifecycle`. Bạn có thể dùng cú pháp shorthand hoặc JSON. Ví dụ sau đưa runtime `companyphp8` sang generally available và đặt ngày deprecation cùng các ngày chặn.

```bash
aws lambda-core update-runtime \
  --runtime-name companyphp8 \
  --release-lifecycle '{"ReleaseState":"GA","DeprecationDate":"2027-06-30","FunctionCreateBlockDate":"2027-06-30","FunctionUpdateBlockDate":"2027-09-30"}' \
  --region us-east-1
```

  Bạn sẽ thấy output tương tự như sau:

```json
{
    "Arn": "arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8",
    "Name": "companyphp8",
    "Description": "PHP 8 runtime for Example Corp",
    "ReleaseLifecycle": {
        "ReleaseState": "GA",
        "DeprecationDate": "2027-06-30",
        "FunctionCreateBlockDate": "2027-06-30",
        "FunctionUpdateBlockDate": "2027-09-30"
    },
    "Created": "2026-10-01T10:05:17.443Z",
    "LastModified": "2026-10-05T14:38:52.344Z"
}
```

  Lệnh `update-runtime` thay thế vòng đời đang lưu của runtime bằng vòng đời trong request của bạn. Để chỉ đổi một thuộc tính, chỉ định vòng đời đầy đủ, gồm cả các giá trị bạn muốn giữ. Ví dụ sau dời function update block date và giữ các giá trị khác từ ví dụ trước.

```bash
aws lambda-core update-runtime \
  --runtime-name companyphp8 \
  --release-lifecycle '{"ReleaseState":"GA","DeprecationDate":"2027-06-30","FunctionCreateBlockDate":"2027-06-30","FunctionUpdateBlockDate":"2027-12-31"}' \
  --region us-east-1
```

## 10. Đặt vòng đời cho runtime alias

**📘 Theo docs AWS**

Bạn có thể đặt vòng đời phát hành trên một alias hiện có trong Lambda console. Với AWS CLI, bạn có thể đặt nó khi tạo alias bằng lệnh `create-runtime-alias`, hoặc sau đó bằng lệnh `update-runtime-alias`.

**Để đặt vòng đời cho runtime alias (console)**

1. Mở [trang Runtimes](https://console.aws.amazon.com/lambda/home#/runtimes) của Lambda console.
2. Chọn runtime, rồi chọn tab **Aliases**.
3. Chọn runtime alias cần cập nhật.
4. Chọn **Alias actions**, rồi chọn **Manage alias lifecycle**.
5. Ở **Release status**, chọn một release status. Nếu runtime đã deprecated và bạn muốn function tiếp tục dùng alias này, đặt một ngày deprecation trong tương lai cho alias. Vòng đời của alias ghi đè vòng đời của runtime. Xem thêm [mục 5](#5-vòng-đời-cấp-runtime-và-cấp-alias).
6. Nhập các ngày bạn muốn đặt cho **Deprecation date**, **Block function creation** và **Block function update**.
7. Chọn **Save settings**.

> **Lưu ý**
>
> Các ngày là tùy chọn. Nếu bạn đặt release status thành **Deprecated**, ngày deprecation là bắt buộc và phải là hôm nay hoặc sớm hơn.

**Để đặt vòng đời cho runtime alias (AWS CLI)**

- Lệnh `update-runtime-alias` bắt buộc có tùy chọn `--runtime-version`. Để giữ alias ở runtime version hiện tại, chỉ định version mà alias đang dùng. Để tìm nó, chạy lệnh `get-runtime-alias`. Để xem ví dụ, xem [mục 12](#12-ví-dụ-deprecate-một-runtime-alias).

  Ví dụ sau đặt vòng đời cho alias `al2` của runtime `java8`. Alias giữ runtime version `2026-09-15.1`. Nếu alias đã có vòng đời, vòng đời trong request này thay thế nó.

```bash
aws lambda-core update-runtime-alias \
  --runtime-name java8 \
  --name al2 \
  --runtime-version 2026-09-15.1 \
  --release-lifecycle '{"DeprecationDate":"2027-06-30","FunctionCreateBlockDate":"2027-06-30","FunctionUpdateBlockDate":"2027-09-30"}' \
  --region us-east-1
```

  Để đặt vòng đời khi tạo alias, thêm cùng tùy chọn `--release-lifecycle` vào lệnh `create-runtime-alias`.

## 11. Xem thông tin vòng đời

**📘 Theo docs AWS**

Publisher và consumer có thể xem vòng đời áp dụng cho một alias. Publisher còn có thể xem vòng đời cấp runtime.

Trong Lambda console, vòng đời của từng alias xuất hiện trong danh sách alias trên tab **Aliases** của runtime.

Nếu runtime ở tài khoản khác, bạn không xem được nó trong Lambda console. Dùng AWS CLI thay thế.

**Để xem vòng đời của runtime alias (AWS CLI)**

1. Để xem vòng đời áp dụng cho một alias, chạy lệnh `get-runtime-alias`. Ví dụ sau lấy alias `al2023` của runtime `java8`. Alias này không có vòng đời riêng, nên response hiển thị vòng đời cấp runtime.

```bash
aws lambda-core get-runtime-alias \
  --runtime-name java8 \
  --name al2023 \
  --region us-east-1
```

   Bạn sẽ thấy output tương tự như sau:

```json
{
    "Name": "al2023",
    "Arn": "arn:aws:lambda:us-east-1:123456789012:runtime/java8/alias/al2023",
    "RuntimeVersion": "2026-09-15.2",
    "RuntimeVersionArn": "arn:aws:lambda:us-east-1:123456789012:runtime/java8/version/2026-09-15.2",
    "State": "ACTIVE",
    "Description": "Java 8 on Amazon Linux 2023",
    "Compatibility": {
        "Architectures": ["x86_64", "arm64"],
        "IntegrationModels": ["RuntimeAPI"],
        "ManagedInstances": "Supported"
    },
    "ReleaseLifecycle": {
        "ReleaseState": "GA",
        "DeprecationDate": "2030-06-30"
    },
    "Created": "2026-09-15T09:12:44.102Z",
    "LastModified": "2026-09-20T16:03:21.876Z"
}
```

2. (Tùy chọn) Để xem vòng đời của mọi alias của runtime, chạy lệnh `list-runtime-aliases`. Consumer ở tài khoản khác có thể chỉ định runtime ARN thay cho tên runtime.

```bash
aws lambda-core list-runtime-aliases \
  --runtime-name arn:aws:lambda:us-east-1:123456789012:runtime/java8 \
  --region us-east-1
```

3. (Tùy chọn) Để xem vòng đời cấp runtime, chạy lệnh `get-runtime`.

```bash
aws lambda-core get-runtime \
  --runtime-name java8 \
  --region us-east-1
```

## 12. Ví dụ: Deprecate một runtime alias

**📘 Theo docs AWS**

Trong ví dụ này, bạn là publisher của runtime `java8`. Bạn muốn ngừng alias `al2` và chuyển consumer sang alias `al2023`. Bản thân runtime vẫn được hỗ trợ tới `2030-06-30`. Bạn đặt một vòng đời cấp alias trên `al2` để deprecate nó và chặn việc tạo function vào `2027-06-30`. Nó chặn việc cập nhật function vào `2027-09-30`.

**Để deprecate một runtime alias (AWS CLI)**

1. Để xác nhận alias kế nhiệm đã sẵn sàng, chạy lệnh `get-runtime-alias` cho `al2023`. Kiểm tra rằng `State` của nó là `ACTIVE`.

```bash
aws lambda-core get-runtime-alias \
  --runtime-name java8 \
  --name al2023 \
  --region us-east-1
```

2. Để tìm runtime version mà `al2` dùng, chạy lệnh `get-runtime-alias` cho `al2`. Ghi lại giá trị `RuntimeVersion` trong response, như `2026-09-15.1`.

```bash
aws lambda-core get-runtime-alias \
  --runtime-name java8 \
  --name al2 \
  --region us-east-1
```

3. Để đặt vòng đời cho alias, chạy lệnh `update-runtime-alias`. Chỉ định runtime version hiện tại để alias không chuyển sang version khác.

```bash
aws lambda-core update-runtime-alias \
  --runtime-name java8 \
  --name al2 \
  --runtime-version 2026-09-15.1 \
  --description "Deprecation scheduled for 2027-06-30. Migrate to the al2023 alias." \
  --release-lifecycle '{"DeprecationDate":"2027-06-30","FunctionCreateBlockDate":"2027-06-30","FunctionUpdateBlockDate":"2027-09-30"}' \
  --region us-east-1
```

   Bạn sẽ thấy output tương tự như sau:

```json
{
    "Name": "al2",
    "Arn": "arn:aws:lambda:us-east-1:123456789012:runtime/java8/alias/al2",
    "RuntimeVersion": "2026-09-15.1",
    "RuntimeVersionArn": "arn:aws:lambda:us-east-1:123456789012:runtime/java8/version/2026-09-15.1",
    "State": "ACTIVE",
    "Description": "Deprecation scheduled for 2027-06-30. Migrate to the al2023 alias.",
    "Compatibility": {
        "Architectures": ["x86_64", "arm64"],
        "IntegrationModels": ["RuntimeAPI"],
        "ManagedInstances": "Supported"
    },
    "ReleaseLifecycle": {
        "ReleaseState": "GA",
        "DeprecationDate": "2027-06-30",
        "FunctionCreateBlockDate": "2027-06-30",
        "FunctionUpdateBlockDate": "2027-09-30"
    },
    "Created": "2026-03-02T11:20:05.318Z",
    "LastModified": "2026-10-05T15:47:10.529Z"
}
```

   `ReleaseState` là `GA` cho tới `2027-06-30`. Vào ngày đó, Lambda tự động trả về `DEPRECATED`.

4. Thông báo cho consumer của alias `al2`. Nêu ngày deprecation, các ngày chặn và alias kế nhiệm.
5. Giám sát metric `RuntimeInvocations` của alias `al2` để theo dõi việc chuyển đổi. Xem thêm [Monitoring customer-managed runtimes](03-06-05-cmr-monitoring.md).
6. Sau khi consumer ngừng dùng alias, xóa nó. Xem thêm [Deleting and restoring runtimes](03-06-09-cmr-delete.md).

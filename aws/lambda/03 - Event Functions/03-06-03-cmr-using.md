# Using a customer-managed runtime

> Nguồn: **AWS Lambda Developer Guide — Using a customer-managed runtime**
> <https://docs.aws.amazon.com/lambda/latest/dg/cmr-using.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Trước khi bắt đầu](#1-trước-khi-bắt-đầu)
2. [Function tham chiếu customer-managed runtime như thế nào](#2-function-tham-chiếu-customer-managed-runtime-như-thế-nào)
3. [Bản cập nhật runtime tới function như thế nào](#3-bản-cập-nhật-runtime-tới-function-như-thế-nào)
4. [Kiểm soát việc cập nhật runtime](#4-kiểm-soát-việc-cập-nhật-runtime)
5. [Layer và extension](#5-layer-và-extension)
6. [Vòng đời runtime và trạng thái function](#6-vòng-đời-runtime-và-trạng-thái-function)
7. [Tạo function dùng customer-managed runtime](#7-tạo-function-dùng-customer-managed-runtime)
8. [Đổi runtime của function hiện có](#8-đổi-runtime-của-function-hiện-có)
9. [Kiểm tra function đang dùng runtime version nào](#9-kiểm-tra-function-đang-dùng-runtime-version-nào)
10. [Tìm các function dùng customer-managed runtime](#10-tìm-các-function-dùng-customer-managed-runtime)
11. [Đặt function về một runtime version cụ thể](#11-đặt-function-về-một-runtime-version-cụ-thể)
12. [Dùng mode Function update](#12-dùng-mode-function-update)
13. [Kiểm tra vòng đời của runtime alias](#13-kiểm-tra-vòng-đời-của-runtime-alias)
14. [Infrastructure as code](#14-infrastructure-as-code)
15. [Nhận trợ giúp](#15-nhận-trợ-giúp)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Với vai trò runtime consumer, bạn dùng customer-managed runtime bằng cách tham chiếu nó trong cấu hình của Lambda Event Function. Runtime publisher tạo runtime, publish các version và rollout bản cập nhật. Bạn viết code function, deploy nó dưới dạng file nén .zip, và chọn runtime alias mà function dùng.

Customer-managed runtime chỉ hoạt động với Lambda Event Function. Bạn không thể dùng customer-managed runtime với Lambda Web Function. Để biết về runtime cho Web Function, xem [Lambda Web Function runtimes](../04%20-%20Web%20Functions/04-08-00-web-functions-runtimes.md).

Dùng customer-managed runtime giống như dùng Lambda-managed runtime, chỉ khác cách bạn chỉ định runtime. Thay cho một runtime identifier như `python3.14`, bạn chỉ định Amazon Resource Name (ARN) của runtime và tên của một runtime alias. Cấu hình function, invocation, logging, giám sát, layer và runtime management controls hoạt động như nhau.

> **Quan trọng**
>
> Runtime publisher có thể đẩy bất kỳ code nào vào execution environment của các function dùng runtime. Code này chạy với permission của execution role của function bạn. Chỉ dùng customer-managed runtime từ những publisher bạn tin tưởng.
>
> Với runtime bên thứ ba hoặc ứng dụng quan trọng, publisher có thể cung cấp runtime image của họ. Nếu có, hãy cân nhắc tự build customer-managed runtime của bạn từ container image của publisher. Khi đó bạn kiểm soát thời điểm bản cập nhật tới function. Xem thêm [Building runtime images](03-06-01-00-cmr-building-images.md) và [Creating a runtime](03-06-02-00-cmr-create.md).

## 1. Trước khi bắt đầu

**📘 Theo docs AWS**

Trước khi cấu hình function dùng customer-managed runtime, lấy các thông tin sau từ runtime publisher:

- **Runtime ARN** – Ví dụ `arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8`. Runtime phải ở cùng AWS Region với function của bạn.
- **Tên runtime alias** – Ví dụ `prod`. Publisher quyết định có những alias nào và mỗi alias trỏ tới runtime version nào. Xem thêm [Alias strategies](03-06-02-02-cmr-aliases.md).
- **Tài liệu của runtime** – Publisher định nghĩa định dạng handler, các ngôn ngữ và thư viện được hỗ trợ, và runtime hoạt động thế nào. Hỏi về các kiến trúc và tính năng mà mỗi alias hỗ trợ, như Lambda Managed Instances. Đồng thời hỏi nên dùng alias nào cho function của bạn. Xem thêm [mục 1.1](#11-xem-hướng-dẫn-của-runtime-publisher).

Nếu function chạy trên Lambda Managed Instances, object `Compatibility` của runtime alias phải có `"ManagedInstances": "Supported"`. Để kiểm tra giá trị này, chạy lệnh `get-runtime-alias`. Xem thêm [mục 13](#13-kiểm-tra-vòng-đời-của-runtime-alias).

Bạn cũng cần các permission IAM sau:

- `lambda:AssociateRuntimeAlias` trên runtime alias ARN. Bạn cần permission này để tạo hoặc cập nhật function dùng alias.
- `lambda:AssociateRuntimeVersion` trên runtime version ARN. Bạn chỉ cần permission này để đặt function về một runtime version cụ thể.
- Các permission thông thường để tạo và cập nhật function, như `lambda:CreateFunction`, `lambda:UpdateFunctionConfiguration`, `lambda:PutRuntimeManagementConfig` và `iam:PassRole`.

Nếu runtime ở trong tài khoản của bạn, một identity-based policy cấp các permission này là đủ. Nếu runtime ở tài khoản khác, resource-based policy của runtime cũng phải cho phép tài khoản của bạn dùng nó. Để xem ví dụ cho cả hai loại policy, xem [Grant consumers permission to use a shared runtime](03-06-06-cmr-permissions.md) và [Sharing and controlling access to customer-managed runtimes](03-06-06-cmr-permissions.md).

> **Lưu ý**
>
> Khi bạn dùng runtime từ tài khoản khác, AWS CloudTrail cũng gửi một bản copy của một số event tới tài khoản của runtime publisher. Điều này áp dụng cho các request tham chiếu runtime, như tạo function dùng nó, đổi runtime alias của function, hoặc đặt một runtime version cụ thể. Nó cũng áp dụng khi Lambda từ chối các request này. Bản copy của publisher luôn hiển thị account ID của bạn. Với các request mà Lambda cho phép, nó còn hiển thị function ARN. Nó không hiển thị principal đã gửi request. Xem thêm [Logging customer-managed runtime API calls with CloudTrail](03-06-05-cmr-monitoring.md).
>
> Runtime publisher cũng thấy được runtime metric tổng hợp, như số invocation và số lỗi, của mọi function dùng runtime. Các metric này không có tên function hay account ID. Xem thêm [Monitoring customer-managed runtimes](03-06-05-cmr-monitoring.md).

Bạn không cần quyền truy cập các image của publisher trong Amazon Elastic Container Registry (Amazon ECR). Lambda quản lý nội dung runtime cho bạn.

### 1.1 Xem hướng dẫn của runtime publisher

Trước khi chọn runtime và alias, hãy đọc hướng dẫn mà runtime publisher cung cấp. Publisher có thể cung cấp hướng dẫn ở những nơi sau:

- **Mô tả và thông tin license của runtime** – Thuộc tính `Description` của runtime cho biết runtime dùng để làm gì và chứa những gì. Thuộc tính `LicenseInfo` liệt kê license của các phần mềm trong runtime, như language runtime và thư viện.
- **Mô tả của alias** – Mỗi runtime alias cũng có thể có thuộc tính `Description`. Publisher thường mô tả mỗi alias dùng để làm gì. Ví dụ, một alias có thể dành cho một môi trường như `dev`, `test` hoặc `prod`. Alias cũng có thể bám theo một nhánh major hoặc minor version của ngôn ngữ. Dùng mô tả của alias để chọn alias cho function.
- **Tài liệu của publisher** – Mọi tài liệu publisher cung cấp bên ngoài Lambda. Ví dụ, tài liệu này có thể mô tả định dạng handler, các tính năng được hỗ trợ, và nên dùng alias nào.
- **Vòng đời phát hành** – Nếu publisher đã định nghĩa một vòng đời deprecation, runtime hoặc alias có thuộc tính `ReleaseLifecycle`. Xem thêm [mục 6](#6-vòng-đời-runtime-và-trạng-thái-function).

Bạn không thể duyệt các runtime ở tài khoản khác trong Lambda console, vì bạn không liệt kê được runtime của tài khoản khác. Để xem một runtime được chia sẻ, các version hoặc alias của nó, dùng AWS CLI hoặc Lambda API. Bạn vẫn chọn được runtime được chia sẻ khi tạo hoặc cập nhật function trong console, bằng cách nhập runtime alias ARN.

**Để xem mô tả của runtime và alias (AWS CLI)**

1. Để xem mô tả và thông tin license của runtime, chạy lệnh `get-runtime`. Ở `--runtime-name`, chỉ định runtime ARN.

```bash
aws lambda-core get-runtime \
  --runtime-name arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8
```

   Ví dụ sau cho thấy một đoạn trích của output:

```json
{
    "Arn": "arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8",
    "Name": "companyphp8",
    "Description": "PHP 8 runtime with company-approved extensions",
    "LicenseInfo": "PHP License v3.01. Includes components under the MIT and Apache-2.0 licenses."
}
```

2. Để xem mô tả và vòng đời của từng alias, chạy lệnh `list-runtime-aliases`. Tùy chọn `--query` giới hạn output ở tên alias, mô tả và vòng đời phát hành.

```bash
aws lambda-core list-runtime-aliases \
  --runtime-name arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8 \
  --query "Items[].{Name: Name, Description: Description, ReleaseLifecycle: ReleaseLifecycle}"
```

   Bạn sẽ thấy output tương tự như sau:

```json
[
    {
        "Name": "prod",
        "Description": "Production alias for the companyphp8 runtime",
        "ReleaseLifecycle": {
            "ReleaseState": "GA"
        }
    }
]
```

Với runtime ở tài khoản khác, publisher phải cấp `lambda:GetRuntime` và `lambda:ListRuntimeAliases` trong resource-based policy của runtime. Xem thêm [Sharing a customer-managed runtime](03-06-06-cmr-permissions.md).

Nếu bạn không xem được các thuộc tính này, đề nghị publisher cấp quyền đọc runtime. Xem thêm [Sharing and controlling access to customer-managed runtimes](03-06-06-cmr-permissions.md).

## 2. Function tham chiếu customer-managed runtime như thế nào

**📘 Theo docs AWS**

Để dùng customer-managed runtime, đặt các thuộc tính sau trong cấu hình function:

- `Runtime` – Đặt thành đúng giá trị `custom`.
- `RuntimeConfig` – Một object có các trường bắt buộc sau:
  - `RuntimeArn` – ARN của runtime. Nếu runtime ở trong tài khoản của bạn, bạn có thể chỉ định tên runtime thay thế. Lambda phân giải tên thành một runtime trong tài khoản của bạn. Để dùng runtime từ tài khoản khác, bạn phải chỉ định ARN đầy đủ.
  - `RuntimeAlias` – Tên của runtime alias, như `prod`. Bạn luôn phải chỉ định alias.

Khi function dùng customer-managed runtime, response của `GetFunction`, `GetFunctionConfiguration` và `ListFunctions` có object `RuntimeConfig`.

Bạn deploy code function dưới dạng file nén .zip, giống như với Lambda-managed runtime. Runtime publisher định nghĩa định dạng handler. Xem tài liệu của publisher để biết giá trị cần dùng. Function bạn deploy dưới dạng [container image](03-07-02-images-create.md) không dùng runtime. Bạn không thể dùng customer-managed runtime với chúng.

### 2.1 Lambda kiểm tra gì khi bạn tạo hoặc cập nhật function

Khi bạn tạo function hoặc cập nhật cấu hình của nó, Lambda kiểm tra runtime configuration. Request thất bại trong bất kỳ trường hợp nào sau đây:

- Runtime ARN hoặc tên alias không đúng định dạng.
- Runtime hoặc runtime alias không tồn tại.
- Bạn không có permission dùng runtime alias, hoặc runtime version bạn chỉ định.
- Kiến trúc của function không nằm trong các kiến trúc mà alias khai báo.
- Cấu hình Lambda Managed Instances của function không khớp với những gì alias cho phép.
- Bạn tạo function vào hoặc sau ngày chặn tạo function (function create block date) của alias.
- Bạn cập nhật function vào hoặc sau ngày chặn cập nhật function (function update block date) của alias.

Để biết thêm về tính tương thích của alias, xem [Alias compatibility](03-06-02-02-cmr-aliases.md). Để biết thêm về các ngày chặn, xem [Runtime lifecycle](03-06-08-cmr-lifecycle.md).

Lambda chỉ kiểm tra permission của bạn khi bạn tạo function, đổi runtime configuration của nó, hoặc đặt nó về một runtime version cụ thể. Lambda không kiểm tra khi bạn cập nhật code function hoặc thiết lập khác, hoặc khi nó gọi function. Nếu sau đó publisher gỡ quyền truy cập của bạn, function hiện có vẫn tiếp tục chạy và tiếp tục nhận các bản cập nhật alias.

## 3. Bản cập nhật runtime tới function như thế nào

**📘 Theo docs AWS**

Runtime publisher phát hành bản cập nhật bằng cách trỏ runtime alias tới runtime version mới. Theo mặc định, function của bạn dùng runtime version mới ở lần cold start tiếp theo. Bạn không cần cập nhật hay deploy lại function.

Các execution environment đang chạy giữ runtime version trước đó cho tới khi Lambda thay thế chúng. Lambda thay thế execution environment theo thời gian. Vì vậy, bản cập nhật tới function của bạn dần dần.

Customer-managed runtime không dùng [rollout hai giai đoạn](03-05-01-00-runtimes-update.md) mà Lambda dùng cho Lambda-managed runtime. Publisher kiểm soát khi nào mỗi alias thay đổi. Xem thêm [How alias updates reach functions](03-06-02-02-cmr-aliases.md).

Để chọn khi nào bản cập nhật tới function, dùng runtime management controls. Xem thêm [mục 4](#4-kiểm-soát-việc-cập-nhật-runtime).

## 4. Kiểm soát việc cập nhật runtime

**📘 Theo docs AWS**

Runtime management controls hoạt động với customer-managed runtime giống như với Lambda-managed runtime. Bạn dùng cùng các thao tác API `PutRuntimeManagementConfig` và `GetRuntimeManagementConfig`. Xem thêm [Runtime update modes](03-05-01-00-runtimes-update.md).

Runtime update mode quyết định khi nào Lambda phân giải runtime alias của function thành một runtime version. Bảng sau mô tả từng mode cho customer-managed runtime.

**Runtime update mode cho customer-managed runtime**

| Runtime update mode | Khi nào Lambda phân giải alias | Khi nào nên dùng |
| --- | --- | --- |
| Auto (mặc định) | Ở mỗi lần cold start. | Cho hầu hết function. Function nhận bản cập nhật runtime, gồm bản vá bảo mật, ngay khi publisher phát hành. |
| Function update | Khi bạn tạo hoặc cập nhật function. Gồm các lời gọi CreateFunction, UpdateFunctionCode và UpdateFunctionConfiguration. | Để chỉ nhận bản cập nhật runtime khi bạn deploy function. Khi đó bạn có thể test bản cập nhật runtime cùng với thay đổi code. |
| Manual | Không bao giờ. Lambda bỏ qua alias và dùng runtime version bạn chỉ định. | Để roll back một bản cập nhật runtime làm hỏng function, hoặc giữ cố định runtime version trong thời gian ngắn. |

Với mode **Function update**, runtime version của function chỉ thay đổi khi bạn deploy. Bạn chịu trách nhiệm cập nhật function thường xuyên để nó nhận bản vá bảo mật.

Ở mode **Auto**, các function version đã publish đi theo runtime alias, giống như `$LATEST`. Mọi version của function tự động nhận bản cập nhật runtime, giống như với Lambda-managed runtime.

Ở mode **Function update**, mỗi function version đã publish giữ runtime version mà nó dùng lúc bạn publish. Để roll back đồng thời code, cấu hình và runtime version, chuyển traffic về một version đã publish trước đó. Xem thêm [Roll back a runtime version using published function versions](03-05-01-01-runtime-management-configure-settings.md).

Bạn có thể đặt runtime management configuration riêng cho từng function version đã publish. Ví dụ, nếu một version đã publish dùng mode **Auto** và một bản cập nhật runtime làm hỏng nó, bạn có thể đặt mode **Manual** trên version đó. Ở mode **Manual**, version dùng một runtime version trước đó do bạn chỉ định. Xem hướng dẫn ở [mục 11](#11-đặt-function-về-một-runtime-version-cụ-thể).

Với mode **Manual**, function vẫn chỉ định một runtime alias, nhưng Lambda không dùng nó để chọn runtime version. Function không nhận bất kỳ bản cập nhật runtime nào, kể cả bản vá bảo mật. Chúng tôi khuyến nghị chỉ dùng mode **Manual** tạm thời. Khi publisher sửa xong vấn đề, đưa function về mode **Auto**.

Runtime version bạn chỉ định phải hỗ trợ kiến trúc của function. Để đặt function về một runtime version cụ thể, bạn cần permission `lambda:AssociateRuntimeVersion` trên runtime version ARN. Xem hướng dẫn ở [mục 11](#11-đặt-function-về-một-runtime-version-cụ-thể).

Để biết thêm về trách nhiệm ở từng mode, xem [Managing Lambda runtime updates](03-05-01-01-runtime-management-configure-settings.md).

## 5. Layer và extension

**📘 Theo docs AWS**

[Layer](03-16-00-chapter-layers.md) hoạt động giống như với Lambda-managed runtime. Bạn gắn layer vào function, và Lambda giải nén chúng vào thư mục `/opt` trong execution environment. Hãy đảm bảo nội dung layer tương thích với runtime.

Runtime publisher có thể đưa [extension](03-17-00-lambda-extensions.md) vào runtime. Bạn cũng có thể thêm extension của mình vào function trong thư mục `/opt/extensions`. Extension của bạn chạy cùng với extension của runtime. Nếu một extension của bạn có cùng tên file thực thi với một runtime extension, chỉ extension của bạn chạy, và Lambda ghi một cảnh báo vào log.

## 6. Vòng đời runtime và trạng thái function

**📘 Theo docs AWS**

Runtime publisher có thể đặt vòng đời phát hành trên runtime hoặc runtime alias, trong thuộc tính `ReleaseLifecycle`. Không phải runtime nào cũng có vòng đời. Nếu publisher đã định nghĩa, hãy đảm bảo bạn hiểu các ngày trong đó trước khi xây dựng trên runtime. Vòng đời gồm một trạng thái phát hành, như `DEPRECATED`, và các ngày tùy chọn. Vào hoặc sau function create block date, bạn không thể tạo function dùng alias. Vào hoặc sau function update block date, bạn không thể cập nhật chúng. Các ngày chặn không ảnh hưởng tới invocation. Các function hiện có tiếp tục chạy, và Lambda tiếp tục gọi chúng.

Lambda không thông báo cho bạn về thay đổi vòng đời của customer-managed runtime. Để lên kế hoạch chuyển đổi, kiểm tra vòng đời của alias mà function dùng. Xem hướng dẫn ở [mục 13](#13-kiểm-tra-vòng-đời-của-runtime-alias). Xem thêm [Runtime lifecycle](03-06-08-cmr-lifecycle.md).

Bình thường function ở [trạng thái](03-08-06-functions-states.md) `Active`. Function chuyển sang trạng thái `Inactive` nếu publisher thực hiện một trong các thay đổi sau:

- Xóa runtime alias hoặc runtime version mà function dùng.
- Xóa container image của runtime version mà function dùng, hoặc gỡ quyền truy cập image của Lambda. Thay đổi này có thể mất tới 24 giờ mới có hiệu lực.
- Thực hiện một thay đổi không tương thích, như gỡ một kiến trúc mà function dùng.

Khi function `Inactive` vì lý do này, `StateReasonCode` của nó là `InvalidRuntime`. Các execution environment hiện có tiếp tục xử lý invocation. Tuy nhiên, Lambda không tạo được execution environment mới cho function, nên những invocation cần cold start sẽ thất bại. Khi publisher hoàn tác thay đổi, function tự động trở lại trạng thái `Active`. Bạn không cần cập nhật hay deploy lại function. Xem thêm [Deleting and restoring runtimes](03-06-09-cmr-delete.md).

**💡 Giải thích thêm**

| Publisher làm gì | Function đang chạy | Tạo/cập nhật function |
| --- | --- | --- |
| Tới ngày chặn (block date) | Vẫn chạy bình thường | Bị chặn |
| Gỡ quyền truy cập của bạn | Vẫn chạy, vẫn nhận bản cập nhật alias | Đổi runtime configuration thì thất bại; cập nhật code vẫn được |
| Xóa alias hoặc version | Chuyển sang `Inactive`, cold start thất bại | Alias không tồn tại thì request thất bại |

## 7. Tạo function dùng customer-managed runtime

**📘 Theo docs AWS**

Khi tạo function, chỉ định runtime ARN và tên alias.

Trước khi tạo function, đảm bảo bạn có:

- Runtime ARN và tên alias từ runtime publisher
- Code function trong một file nén .zip
- Một execution role cho function
- Các permission mô tả ở [Trước khi bắt đầu](#1-trước-khi-bắt-đầu)

**Để tạo Event Function dùng customer-managed runtime (console)**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn **Create Event Function**.
3. Ở **Function name**, nhập tên cho function.
4. Dưới **Runtime source**, chọn **Your runtimes**, rồi chọn **Browse your runtimes**.
5. Trong hộp thoại, chọn một runtime, rồi chọn một runtime alias.
6. Hoàn thành phần còn lại của trang như với bất kỳ Event Function nào khác.
7. Chọn **Create Event Function**.

Để dùng runtime mà tài khoản khác chia sẻ với bạn, ở bước 4, chọn **Shared runtimes**. Sau đó dán runtime alias ARN.

**Để tạo Event Function dùng customer-managed runtime (AWS CLI)**

1. Để tạo function, chạy lệnh `create-function`. Đặt `--runtime` thành `custom`, và chỉ định runtime ARN cùng alias trong `--runtime-config`.

```bash
aws lambda create-function \
  --function-name my-function \
  --runtime custom \
  --runtime-config RuntimeArn=arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8,RuntimeAlias=prod \
  --handler index.handler \
  --zip-file fileb://function.zip \
  --role arn:aws:iam::111122223333:role/my-lambda-role \
  --architectures x86_64
```

   Ở `--handler`, dùng định dạng mà runtime publisher ghi trong tài liệu. Ở `--architectures`, chọn một kiến trúc mà alias hỗ trợ.

   Bạn cũng có thể chỉ định `--runtime-config` ở định dạng JSON:

```bash
--runtime-config '{"RuntimeArn":"arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8","RuntimeAlias":"prod"}'
```

   Output có runtime configuration. Ví dụ sau cho thấy một đoạn trích của output:

```json
{
    "FunctionName": "my-function",
    "FunctionArn": "arn:aws:lambda:us-east-1:111122223333:function:my-function",
    "Runtime": "custom",
    "RuntimeConfig": {
        "RuntimeArn": "arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8",
        "RuntimeAlias": "prod"
    },
    "Handler": "index.handler",
    "Architectures": [
        "x86_64"
    ],
    "State": "Pending"
}
```

2. (Tùy chọn) Để chờ tới khi function sẵn sàng được gọi, chạy lệnh `wait function-active-v2`.

```bash
aws lambda wait function-active-v2 \
  --function-name my-function
```

## 8. Đổi runtime của function hiện có

**📘 Theo docs AWS**

Bạn có thể chuyển một function file nén .zip hiện có sang customer-managed runtime. Bạn cũng có thể chuyển function sang runtime alias khác, hoặc quay lại Lambda-managed runtime. Trước khi đổi runtime, đảm bảo code function và handler hoạt động với runtime mới.

**Để đổi runtime của function (console)**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn tên function cần cập nhật.
3. Trên tab **Code**, dưới **Runtime settings**, chọn **Edit**.
4. Dưới **Runtime source**, chọn **Your runtimes**, rồi chọn **Browse your runtimes**.
5. Trong hộp thoại, chọn một runtime, rồi chọn một runtime alias.
6. Chọn **Save settings**.

Để dùng runtime mà tài khoản khác chia sẻ với bạn, ở bước 4, chọn **Shared runtimes**. Sau đó dán runtime alias ARN.

**Để chuyển function sang customer-managed runtime, hoặc đổi alias của nó (AWS CLI)**

- Chạy lệnh `update-function-configuration`. Chỉ định runtime ARN và alias bạn muốn dùng. Nếu định dạng handler của runtime mới khác đi, chỉ định thêm `--handler`.

```bash
aws lambda update-function-configuration \
  --function-name my-function \
  --runtime custom \
  --runtime-config RuntimeArn=arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8,RuntimeAlias=prod \
  --handler index.handler
```

  Để chuyển sang alias khác, như từ `test` sang `prod`, chạy cùng lệnh với tên alias mới.

**Để chuyển function về Lambda-managed runtime (AWS CLI)**

- Chạy lệnh `update-function-configuration`, và chỉ định một Lambda runtime identifier. Bạn không cần xóa runtime configuration. Lambda không dùng `RuntimeConfig` khi `Runtime` là một Lambda runtime identifier.

```bash
aws lambda update-function-configuration \
  --function-name my-function \
  --runtime python3.14 \
  --handler lambda_function.lambda_handler
```

  Nếu code function cũng thay đổi, deploy code mới bằng lệnh `update-function-code`.

## 9. Kiểm tra function đang dùng runtime version nào

**📘 Theo docs AWS**

Bạn có thể kiểm tra runtime version trong cấu hình function và trong log của function.

**Để kiểm tra runtime version của function (AWS CLI)**

- Chạy lệnh `get-function-configuration`.

```bash
aws lambda get-function-configuration \
  --function-name my-function \
  --query RuntimeVersionConfig
```

  Bạn sẽ thấy output tương tự như sau:

```json
{
    "RuntimeVersionArn": "arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8/version/v8.3.2"
}
```

  Tên version là phần cuối của ARN.

  Ở mode **Auto**, giá trị này là runtime version mà alias hiện đang trỏ tới. Các execution environment mới dùng version này. Các execution environment đang chạy có thể vẫn dùng version trước đó.

Lambda cũng ghi runtime version vào dòng log `INIT_START` mỗi lần tạo execution environment. Dòng log hiển thị tên runtime và tên version, theo sau là runtime version ARN. Ví dụ:

```
INIT_START Runtime Version: companyphp8:v8.3.2 Runtime Version ARN: arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8/version/v8.3.2
```

Để tìm dòng log này trong console, mở log group của function trong CloudWatch Logs console. Xem thêm [Identifying Lambda runtime version changes](03-05-01-00-runtimes-update.md).

## 10. Tìm các function dùng customer-managed runtime

**📘 Theo docs AWS**

Function dùng customer-managed runtime có giá trị `Runtime` là `custom`. Với các function này, thao tác API `ListFunctions` còn trả về object `RuntimeConfig` chứa các trường `RuntimeArn` và `RuntimeAlias`. Bạn có thể lọc theo các trường này để tìm function dùng một runtime cụ thể. Ví dụ, bạn có thể làm việc này trước khi đổi hoặc xóa runtime alias, hoặc khi runtime publisher deprecate một runtime.

**Để liệt kê mọi function dùng customer-managed runtime (AWS CLI)**

- Chạy lệnh `list-functions`.

```bash
aws lambda list-functions --function-version ALL \
  --query "Functions[?Runtime=='custom'].{Function:FunctionArn,Runtime:RuntimeConfig.RuntimeArn,Alias:RuntimeConfig.RuntimeAlias}" \
  --output table
```

  Với mỗi function, output hiển thị function ARN, runtime ARN và runtime alias.

**Để liệt kê các function dùng một customer-managed runtime cụ thể (AWS CLI)**

- Chạy lệnh `list-functions`, và lọc theo runtime ARN.

```bash
aws lambda list-functions --function-version ALL \
  --query "Functions[?RuntimeConfig.RuntimeArn=='arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8'].{Function:FunctionArn,Alias:RuntimeConfig.RuntimeAlias}" \
  --output table
```

  Để chỉ tìm các function dùng một runtime alias cụ thể, lọc thêm theo tên alias. Ví dụ:

```bash
aws lambda list-functions --function-version ALL \
  --query "Functions[?RuntimeConfig.RuntimeArn=='arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8' && RuntimeConfig.RuntimeAlias=='prod'].FunctionArn" \
  --output table
```

  Trong response, `RuntimeArn` luôn là runtime ARN đầy đủ, kể cả khi bạn cấu hình function bằng tên runtime. Dùng ARN đầy đủ trong bộ lọc.

Lưu ý những điều sau khi dùng các lệnh này:

- Tùy chọn `--function-version ALL` bao gồm các function version đã publish. Nếu bạn bỏ qua nó, lệnh chỉ trả về version chưa publish (`$LATEST`) của mỗi function.
- Lệnh liệt kê function ở một Region của tài khoản AWS của bạn. Lặp lại lệnh cho từng Region mà bạn có function.
- Lệnh chỉ trả về function trong tài khoản của bạn. Runtime publisher không thể liệt kê function trong tài khoản của runtime consumer. Thay vào đó, publisher có thể dùng runtime metric để xem runtime được dùng nhiều ít thế nào. Xem thêm [Check usage before you delete or deprecate](03-06-05-cmr-monitoring.md).

## 11. Đặt function về một runtime version cụ thể

**📘 Theo docs AWS**

Nếu một bản cập nhật runtime làm hỏng function, roll back bằng cách đặt function về một runtime version trước đó. Để làm vậy, dùng runtime update mode **Manual**. Bạn cũng có thể đề nghị runtime publisher roll back alias. Xem thêm [Roll back a runtime update](03-06-02-02-cmr-aliases.md).

Trước khi đặt function về một runtime version cụ thể, đảm bảo bạn có:

- ARN của runtime version cần dùng. Để tìm version mà function dùng trước bản cập nhật, xem các dòng log `INIT_START` trước đó, hoặc hỏi runtime publisher.
- Permission `lambda:AssociateRuntimeVersion` trên runtime version ARN.
- Permission `lambda:PutRuntimeManagementConfig`.

Các bước đặt function về một runtime version cụ thể giống như với function dùng Lambda-managed runtime. Đặt runtime update mode thành **Manual**, và chỉ định runtime version ARN đầy đủ. Với customer-managed runtime, runtime version ARN có định dạng `arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8/version/v8.3.1`. Version phải thuộc cùng runtime, và phải hỗ trợ kiến trúc của function. Xem hướng dẫn tại [Configuring the runtime update mode](03-05-01-01-runtime-management-configure-settings.md).

Các execution environment mới dùng version bạn đã chỉ định. Để đưa function về cập nhật runtime tự động, đặt runtime update mode thành **Auto**. Khi đó function dùng version mà alias của nó trỏ tới, bắt đầu từ lần cold start tiếp theo.

## 12. Dùng mode Function update

**📘 Theo docs AWS**

Để chỉ nhận bản cập nhật runtime khi bạn deploy function, dùng runtime update mode **Function update**.

Các bước đặt mode này giống như với function dùng Lambda-managed runtime. Xem hướng dẫn tại [Configuring the runtime update mode](03-05-01-01-runtime-management-configure-settings.md).

Sau thay đổi này, Lambda phân giải alias mỗi lần bạn tạo hoặc cập nhật function. Giữa các lần deploy, function giữ cùng runtime version, kể cả khi publisher cập nhật alias.

## 13. Kiểm tra vòng đời của runtime alias

**📘 Theo docs AWS**

Để lên kế hoạch chuyển đổi, kiểm tra trạng thái phát hành và các ngày chặn của alias mà function dùng.

Trong Lambda console, vòng đời của runtime alias xuất hiện trên trang của alias. Nó cũng xuất hiện trong bảng alias trên tab **Aliases** của runtime.

Nếu runtime ở tài khoản khác, bạn không xem được nó trong Lambda console. Dùng AWS CLI thay thế.

**Để kiểm tra vòng đời của runtime alias (AWS CLI)**

- Chạy lệnh `get-runtime-alias`. Ở `--runtime-name`, chỉ định runtime ARN.

```bash
aws lambda-core get-runtime-alias \
  --runtime-name arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8 \
  --name prod
```

  Với runtime ở tài khoản khác, publisher phải cấp cho bạn `lambda:GetRuntimeAlias` trong resource-based policy của runtime.

  Nếu publisher đã đặt vòng đời, output có object `ReleaseLifecycle`. Ví dụ sau cho thấy một đoạn trích của output:

```json
{
    "Name": "prod",
    "Arn": "arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8/alias/prod",
    "RuntimeVersion": "v8.3.2",
    "ReleaseLifecycle": {
        "ReleaseState": "DEPRECATED",
        "DeprecationDate": "2027-06-30",
        "FunctionCreateBlockDate": "2027-06-30",
        "FunctionUpdateBlockDate": "2027-09-30"
    }
}
```

  Nếu response không có `ReleaseLifecycle`, publisher chưa đặt vòng đời cho alias hoặc runtime.

Để biết thêm về trạng thái phát hành và các ngày, xem [Release states and lifecycle dates](03-06-08-cmr-lifecycle.md).

## 14. Infrastructure as code

**📘 Theo docs AWS**

Bạn cũng có thể dùng công cụ infrastructure as code để định nghĩa function dùng customer-managed runtime.

AWS CloudFormation template sau tạo một function dùng customer-managed runtime. Bạn truyền runtime ARN và tên alias làm parameter. Bạn cũng truyền ARN của một execution role có sẵn và Amazon S3 bucket chứa deployment package.

```yaml
AWSTemplateFormatVersion: '2010-09-09'
Parameters:
  RuntimeArn:
    Type: String
    Default: arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8
  RuntimeAlias:
    Type: String
    Default: prod
  ExecutionRoleArn:
    Type: String
  CodeBucket:
    Type: String
Resources:
  Function:
    Type: AWS::Lambda::Function
    Properties:
      Runtime: custom
      RuntimeConfig:
        RuntimeArn: !Ref RuntimeArn
        RuntimeAlias: !Ref RuntimeAlias
      Handler: index.handler
      Architectures:
        - x86_64
      Role: !Ref ExecutionRoleArn
      Code:
        S3Bucket: !Ref CodeBucket
        S3Key: function.zip
```

Lưu ý những điều sau về template:

- Nếu bạn chỉ định `RuntimeConfig`, bạn phải đặt `Runtime` thành `custom`.
- Ở `RuntimeArn`, chỉ định runtime ARN, không phải runtime alias ARN. Ở `RuntimeAlias`, chỉ định tên alias.
- Ở `Handler`, dùng định dạng mà runtime publisher ghi trong tài liệu. Ở `Architectures`, chọn một kiến trúc mà alias hỗ trợ.
- Lưu deployment package trong một Amazon S3 bucket. CloudFormation chỉ hỗ trợ code inline (`ZipFile`) cho runtime Node.js và Python.
- Để chuyển function sang alias khác, đổi giá trị `RuntimeAlias` và cập nhật stack. CloudFormation cập nhật function tại chỗ.

Để biết thêm về các thuộc tính của resource, xem [AWS::Lambda::Function](https://docs.aws.amazon.com/AWSCloudFormation/latest/TemplateReference/aws-resource-lambda-function.html) trong *AWS CloudFormation Template Reference Guide*.

**💡 Giải thích thêm**

Dễ nhầm hai loại ARN:

| Nơi dùng | Cần điền |
| --- | --- |
| AWS CLI và CloudFormation | Runtime ARN **cộng** tên alias riêng |
| Console, mục **Shared runtimes** | Runtime **alias** ARN |

## 15. Nhận trợ giúp

**📘 Theo docs AWS**

Runtime publisher chịu trách nhiệm về nội dung và hành vi của runtime. Nếu bạn gặp vấn đề với runtime, như lỗi trong một thư viện ngôn ngữ, hãy liên hệ runtime publisher.

AWS Support có thể giúp bạn xác định nguyên nhân của vấn đề là runtime hay Lambda.

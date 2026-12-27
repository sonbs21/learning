# Understanding how Lambda manages runtime updates

> Nguồn: **AWS Lambda Developer Guide — Understanding how Lambda manages runtime updates**
> <https://docs.aws.amazon.com/lambda/latest/dg/runtimes-update.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Tương thích ngược](#1-tương-thích-ngược)
2. [Các runtime update mode](#2-các-runtime-update-mode)
3. [Rollout runtime version theo hai giai đoạn](#3-rollout-runtime-version-theo-hai-giai-đoạn)
4. [Nhận biết thay đổi runtime version của Lambda](#4-nhận-biết-thay-đổi-runtime-version-của-lambda)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Lambda giữ cho mỗi managed runtime luôn cập nhật với các bản vá bảo mật, sửa lỗi, tính năng mới, cải thiện hiệu năng và hỗ trợ cho các bản phát hành minor version. Các bản cập nhật runtime này được publish dưới dạng *runtime version*. Lambda áp dụng bản cập nhật runtime cho Lambda Event Function bằng cách chuyển function từ một runtime version cũ sang runtime version mới.

Theo mặc định, với các function dùng Lambda-managed runtime, Lambda tự động áp dụng bản cập nhật runtime. Với cập nhật runtime tự động, Lambda gánh phần việc vận hành là vá các runtime version. Với hầu hết khách hàng, cập nhật tự động là lựa chọn đúng. Bạn có thể đổi hành vi mặc định này bằng cách [cấu hình các thiết lập quản lý runtime](03-05-01-01-runtime-management-configure-settings.md).

Nếu function của bạn dùng [customer-managed runtime](03-06-00-runtimes-customer-managed.md), runtime publisher tạo các runtime version và quyết định khi nào rollout chúng bằng cách cập nhật runtime alias. Các runtime update mode trên trang này cũng áp dụng cho function dùng customer-managed runtime. Xem thêm [Controlling runtime updates](03-06-03-cmr-using.md).

Lambda cũng publish mỗi runtime version mới dưới dạng container image. Để cập nhật runtime version cho các function dựa trên container, bạn phải [tạo một container image mới](03-07-02-images-create.md) từ base image đã cập nhật và deploy lại function.

Mỗi runtime version gắn với một số version và một ARN (Amazon Resource Name). Số runtime version dùng cách đánh số do Lambda định nghĩa, độc lập với số version của ngôn ngữ lập trình. Số runtime version không phải lúc nào cũng liên tiếp. Ví dụ, sau version 42 có thể là version 45. Runtime version ARN là định danh duy nhất cho mỗi runtime version. Bạn có thể xem ARN của runtime version hiện tại của function trong Lambda console, hoặc trong [dòng `INIT_START` của log function](#4-nhận-biết-thay-đổi-runtime-version-của-lambda). Để biết cách quản lý cập nhật runtime trong các ứng dụng quan trọng về y tế, xem [Controlling Lambda runtime update permissions for high-compliance applications](03-05-01-01-runtime-management-configure-settings.md).

Đừng nhầm runtime version với runtime identifier. Mỗi runtime có một **runtime identifier** duy nhất, như `python3.14` hoặc `nodejs24.x`. Chúng tương ứng với từng bản phát hành major của ngôn ngữ lập trình. Còn runtime version mô tả phiên bản vá (patch version) của một runtime cụ thể.

> **Lưu ý**
>
> ARN của cùng một số runtime version có thể khác nhau giữa các AWS Region và kiến trúc CPU.

**💡 Giải thích thêm**

| | Runtime identifier | Runtime version |
| --- | --- | --- |
| Là gì | Tên của runtime theo major version ngôn ngữ | Một bản vá cụ thể của runtime đó |
| Ví dụ trong trang | `nodejs24.x` | `nodejs:24.mainline.v145` |
| Ai đổi | Bạn tự đổi khi nâng major version | Theo mặc định, Lambda tự cập nhật |

## 1. Tương thích ngược

**📘 Theo docs AWS**

Lambda cố gắng cung cấp các bản cập nhật runtime tương thích ngược với function hiện có. Tuy nhiên, cũng như khi vá phần mềm, có những trường hợp hiếm mà bản cập nhật runtime ảnh hưởng xấu tới một function hiện có. Ví dụ, bản vá bảo mật có thể làm lộ ra một vấn đề tiềm ẩn ở function vốn phụ thuộc vào hành vi cũ, không an toàn.

Khi build và deploy function, điều quan trọng là hiểu cách quản lý dependency để tránh khả năng không tương thích với bản cập nhật runtime sau này. Ví dụ, giả sử function của bạn có dependency là package A, và package A lại phụ thuộc vào package B. Cả hai package đều có trong Lambda runtime (ví dụ, chúng có thể là một phần của SDK hoặc dependency của SDK, hoặc một phần của các system library trong runtime).

Hãy xem các tình huống sau:

**Mức tương thích với cập nhật runtime theo cách deploy dependency**

| Cách deploy | Tương thích khi vá | Lý do |
| --- | --- | --- |
| **Package A:** dùng từ runtime<br />**Package B:** dùng từ runtime | Có | Các bản cập nhật runtime sau này cho package A và B đều tương thích ngược. |
| **Package A:** trong deployment package<br />**Package B:** trong deployment package | Có | Bản deploy của bạn được ưu tiên, nên các bản cập nhật runtime sau này cho package A và B không có tác dụng. |
| **Package A:** trong deployment package<br />**Package B:** dùng từ runtime | Có\* | Các bản cập nhật runtime sau này cho package B tương thích ngược.<br />\*Nếu A và B gắn chặt với nhau, có thể xảy ra vấn đề tương thích. Ví dụ, hai package `boto3` và `botocore` trong AWS SDK for Python nên được deploy cùng nhau. |
| **Package A:** dùng từ runtime<br />**Package B:** trong deployment package | Không | Các bản cập nhật runtime sau này cho package A có thể cần phiên bản mới hơn của package B. Nhưng phiên bản package B đã deploy được ưu tiên, và có thể không tương thích xuôi với phiên bản mới của package A. |

Để giữ tương thích với các bản cập nhật runtime sau này, hãy làm theo các best practice sau:

- **Khi có thể, đóng gói mọi dependency:** Đưa mọi thư viện cần thiết, gồm cả AWS SDK và các dependency của nó, vào deployment package. Cách này đảm bảo một tập thành phần ổn định và tương thích.
- **Hạn chế dùng SDK do runtime cung cấp:** Chỉ dựa vào SDK do runtime cung cấp khi bạn không thể đưa thêm package (ví dụ, khi dùng code editor của Lambda console hoặc code inline trong AWS CloudFormation template).
- **Tránh ghi đè system library:** Đừng deploy các thư viện hệ điều hành tùy chỉnh có thể xung đột với bản cập nhật runtime sau này.

Nếu bạn publish một customer-managed runtime, bạn chịu trách nhiệm giữ cho các bản cập nhật runtime của mình tương thích ngược với những function dùng nó. Xem thêm [Compatibility constraints on updates](03-06-04-cmr-deploy-updates.md).

**💡 Giải thích thêm**

Trường hợp duy nhất ghi "Không" là khi A lấy từ runtime còn B do bạn đóng gói: Lambda cập nhật A, nhưng B vẫn đứng yên ở bản cũ. Vì vậy docs khuyên đóng gói **tất cả** dependency, để không bên nào tự thay đổi.

## 2. Các runtime update mode

**📘 Theo docs AWS**

Lambda cố gắng cung cấp các bản cập nhật runtime tương thích ngược với function hiện có. Tuy nhiên, cũng như khi vá phần mềm, có những trường hợp hiếm mà bản cập nhật runtime ảnh hưởng xấu tới một function hiện có. Ví dụ, bản vá bảo mật có thể làm lộ ra một vấn đề tiềm ẩn ở function vốn phụ thuộc vào hành vi cũ, không an toàn. Các runtime management control của Lambda giúp giảm rủi ro ảnh hưởng tới workload trong trường hợp hiếm khi một runtime version không tương thích. Với mỗi [function version](03-07-15-configuration-versions.md) (`$LATEST` hoặc version đã publish), bạn có thể chọn một trong các runtime update mode sau:

- **Auto (mặc định)** – Tự động cập nhật lên runtime version mới nhất và an toàn nhất bằng cách [rollout theo hai giai đoạn](#3-rollout-runtime-version-theo-hai-giai-đoạn). Chúng tôi khuyến nghị mode này cho hầu hết khách hàng, để bạn luôn hưởng lợi từ các bản cập nhật runtime.
- **Function update** – Cập nhật lên runtime version mới nhất và an toàn nhất khi bạn cập nhật function. Khi bạn cập nhật function, Lambda cập nhật runtime của function lên runtime version mới nhất và an toàn nhất. Cách này đồng bộ việc cập nhật runtime với việc deploy function, cho bạn quyền kiểm soát thời điểm Lambda áp dụng bản cập nhật runtime. Với mode này, bạn có thể phát hiện và xử lý sớm các trường hợp hiếm khi bản cập nhật runtime không tương thích. Khi dùng mode này, bạn phải cập nhật function thường xuyên để runtime của chúng luôn mới.
- **Manual** – Cập nhật runtime version thủ công. Bạn chỉ định một runtime version trong cấu hình function. Function dùng runtime version này vô thời hạn. Trong trường hợp hiếm khi runtime version mới không tương thích với một function hiện có, bạn có thể dùng mode này để roll back function về runtime version trước đó. Để đạt được sự nhất quán về runtime giữa các lần deploy, chúng tôi khuyến nghị dùng [container image](03-07-02-images-create.md) thay vì mode **Manual**. Để tìm runtime version ARN cần chỉ định, xem [mục 4.2](#42-xem-lịch-sử-runtime-version). Xem thêm [Rolling back a Lambda runtime version](03-05-01-01-runtime-management-configure-settings.md).

Trách nhiệm áp dụng bản cập nhật runtime cho function thay đổi theo runtime update mode bạn chọn. Xem thêm [Understanding the shared responsibility model for Lambda runtime management](03-05-01-01-runtime-management-configure-settings.md).

> **Lưu ý**
>
> Khi bạn publish một function version có bật SnapStart, version đó dùng runtime update mode và runtime version của `$LATEST` tại thời điểm đó, kể cả mode **Manual** và runtime version đi kèm. Sau khi publish version, bạn không thể đổi runtime update mode hay runtime version của nó, ví dụ để bật mode **Manual** hoặc dùng một runtime version khác. Để đổi runtime update mode hoặc runtime version của một SnapStart function version, hãy đổi `$LATEST`, publish một function version mới từ `$LATEST`, rồi chuyển traffic sang version mới. Để publish một function version mới, bạn phải thay đổi code hoặc cấu hình của function (như một environment variable). Chỉ thay đổi runtime, như đổi runtime update mode hoặc runtime version, là không đủ. `$LATEST` không bị ảnh hưởng bởi SnapStart và hỗ trợ mọi runtime update mode.

**💡 Giải thích thêm**

| Mode | Runtime được cập nhật khi nào | Việc của bạn |
| --- | --- | --- |
| **Auto** | Lambda tự làm | Gần như không có |
| **Function update** | Khi bạn cập nhật function | Phải cập nhật function thường xuyên |
| **Manual** | Khi bạn tự đổi ARN | Chỉ dùng tạm để roll back |

## 3. Rollout runtime version theo hai giai đoạn

**📘 Theo docs AWS**

Với Lambda-managed runtime, Lambda đưa runtime version mới ra theo thứ tự sau:

1. Trong giai đoạn đầu, Lambda áp dụng runtime version mới mỗi khi bạn tạo hoặc cập nhật một function. Function được cập nhật khi bạn gọi API operation [UpdateFunctionCode](https://docs.aws.amazon.com/lambda/latest/api/API_UpdateFunctionCode.html) hoặc [UpdateFunctionConfiguration](https://docs.aws.amazon.com/lambda/latest/api/API_UpdateFunctionConfiguration.html).
2. Trong giai đoạn hai, Lambda cập nhật mọi function dùng runtime update mode **Auto** mà chưa được cập nhật lên runtime version mới.

Tổng thời gian của quá trình rollout thay đổi theo nhiều yếu tố, gồm mức nghiêm trọng của các bản vá bảo mật có trong bản cập nhật runtime.

Nếu bạn đang tích cực phát triển và deploy function, nhiều khả năng bạn nhận runtime version mới trong giai đoạn đầu. Điều này đồng bộ việc cập nhật runtime với việc cập nhật function. Trong trường hợp hiếm khi runtime version mới nhất ảnh hưởng xấu tới ứng dụng, cách này cho bạn cơ hội khắc phục kịp thời. Các function không còn được phát triển tích cực vẫn nhận được lợi ích vận hành của việc cập nhật runtime tự động trong giai đoạn hai.

Cách này không ảnh hưởng tới các function đặt ở mode **Function update** hoặc **Manual**. Function dùng mode **Function update** chỉ nhận bản cập nhật runtime mới nhất khi bạn tạo hoặc cập nhật chúng. Function dùng mode **Manual** không nhận bản cập nhật runtime.

> **Lưu ý**
>
> Với các SnapStart version đã publish ở mode **Auto**, runtime version mới có thể mất thêm thời gian mới tới được function version, thường là tối đa 14 ngày sau khi giai đoạn hai của rollout hoàn tất trong Region của bạn. Để dùng runtime version mới sớm hơn, hãy chờ giai đoạn hai hoàn tất, publish một function version mới từ `$LATEST`, rồi chuyển traffic sang version mới. Để publish một function version mới, bạn phải thay đổi code hoặc cấu hình của function (như một environment variable). Chỉ thay đổi runtime, như đổi runtime update mode hoặc runtime version, là không đủ.

Rollout hai giai đoạn chỉ áp dụng cho Lambda-managed runtime. Với customer-managed runtime, runtime publisher kiểm soát việc rollout bằng cách cập nhật runtime alias. Ví dụ, publisher có thể cập nhật alias `dev` trước và alias `prod` sau, lần lượt từng Region. Function ở mode **Auto** nhận runtime version mới ở lần cold start tiếp theo. Xem thêm [Runtime aliases](03-06-02-02-cmr-aliases.md) và [Deploying runtime updates](03-06-04-cmr-deploy-updates.md).

Lambda publish runtime version mới dần dần, lần lượt qua các AWS Region. Nếu function của bạn đặt ở mode **Auto** hoặc **Function update**, có thể xảy ra việc các function deploy cùng lúc ở những Region khác nhau, hoặc deploy khác thời điểm trong cùng Region, nhận runtime version khác nhau. Nếu bạn cần đảm bảo runtime version nhất quán giữa các môi trường, hãy cân nhắc các lựa chọn sau:

- **Dùng customer-managed runtime** – Với [customer-managed runtime](03-06-00-runtimes-customer-managed.md), bạn hoặc runtime publisher trong tổ chức của bạn kiểm soát runtime version nào tồn tại và khi nào runtime alias được chuyển. Function của bạn nhận runtime version mới theo lịch của bạn.
- **Dùng container image** – [Deploy function dưới dạng container image](03-07-02-images-create.md). Bạn chọn khi nào build lại image từ base image đã cập nhật và deploy lại function.

Mode **Manual** được thiết kế như một biện pháp giảm thiểu tạm thời, cho phép roll back runtime version trong trường hợp hiếm khi một runtime version không tương thích với function của bạn.

## 4. Nhận biết thay đổi runtime version của Lambda

**📘 Theo docs AWS**

Lambda ghi log runtime version mà mỗi execution environment dùng. Hãy dùng các log này để tìm runtime version và ARN của nó. Bạn cũng có thể xem lịch sử các runtime version mà function đã dùng, và vẽ biểu đồ chuyển đổi giữa các version.

### 4.1 Dòng log INIT\_START

Dòng log `INIT_START` chứa [số runtime version](#0-phần-mở-đầu) và ARN. Lambda gửi dòng này tới CloudWatch Logs mỗi khi tạo một [execution environment](03-01-00-concepts-basics.md) mới. Một execution environment dùng cùng một runtime version cho mọi invocation của nó, nên Lambda chỉ phát dòng này trong init phase, không phát cho từng invocation. Bạn có thể thấy dòng này trong CloudWatch Logs, nhưng nó không xuất hiện ở tab **Test** của Lambda console.

> **Lưu ý**
>
> Số runtime version không phải lúc nào cũng liên tiếp. Ví dụ, sau version 42 có thể là version 45.

Lambda phát dòng log `INIT_START` cho cả Lambda-managed runtime và customer-managed runtime. Định dạng dòng log của hai loại giống nhau, nhưng định dạng của runtime version và ARN hơi khác.

- **Lambda-managed runtime** – Runtime version có định dạng như `nodejs:24.mainline.v145`. Runtime version ARN có định dạng `arn:aws:lambda:region::runtime:hash`, không có account ID.
- **Customer-managed runtime** – Runtime version có định dạng `runtime-name:version-name`, như `companyphp8:v8.3.2`. Runtime version ARN có định dạng `arn:aws:lambda:region:account-id:runtime/runtime-name/version/version-name`. Xem thêm [Check which runtime version your function uses](03-06-03-cmr-using.md).

**Ví dụ dòng log INIT\_START (Lambda-managed runtime)**

```
INIT_START Runtime Version: nodejs:24.mainline.v145    Runtime Version ARN: arn:aws:lambda:eu-west-1::runtime:360fff3a41c7a023c94e0e73e5de980e9ac6b911448b77b7651bd148e471998d
```

**Ví dụ dòng log INIT\_START (customer-managed runtime)**

```
INIT_START Runtime Version: companyphp8:v8.3.2    Runtime Version ARN: arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8/version/v8.3.2
```

Nếu function dùng log format JSON, Lambda phát event `platform.initStart` thay cho dòng text `INIT_START`. Các trường `runtimeVersion` và `runtimeVersionArn` của event chứa runtime version và ARN của nó.

**Ví dụ event platform.initStart ở định dạng JSON (Lambda-managed runtime)**

```
{
    "time": "2026-12-15T10:53:54.913Z",
    "type": "platform.initStart",
    "record": {
        "initializationType": "on-demand",
        "phase": "init",
        "runtimeVersion": "python:3.13.mainlinev2.v86",
        "runtimeVersionArn": "arn:aws:lambda:eu-west-1::runtime:41f88f18c15dcc5ab2dff3d50fd78f22bfe112ea0192d989c2dc0088af6a699d",
        "functionName": "my-function",
        "functionVersion": "$LATEST",
        "instanceId": "2026/12/15/[$LATEST]d072637e0a1d47a2ac73f5326eb7c595",
        "instanceMaxMemory": 268435456
    }
}
```

**Ví dụ event platform.initStart ở định dạng JSON (customer-managed runtime)**

```
{
    "time": "2026-12-15T10:53:54.913Z",
    "type": "platform.initStart",
    "record": {
        "initializationType": "on-demand",
        "phase": "init",
        "runtimeVersion": "companyphp8:v8.3.2",
        "runtimeVersionArn": "arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8/version/v8.3.2",
        "functionName": "my-function",
        "functionVersion": "$LATEST",
        "instanceId": "2026/12/15/[$LATEST]5b1e9c2f7a4d4e8b9c3f6a1d2e7b8c90",
        "instanceMaxMemory": 268435456
    }
}
```

### 4.2 Xem lịch sử runtime version

Để xem lịch sử các runtime version mà function đã dùng, chạy truy vấn CloudWatch Logs Insights sau. Với mỗi runtime version, truy vấn liệt kê ARN và ngày giờ function dùng nó lần đầu. Thay `my-function` bằng tên function của bạn.

```text
fields "my-function" as targetFunction
| filter @message like /^INIT_START/ or @message like /"type":"platform.initStart"/
| parse @message /^INIT_START Runtime Version: (?<textVersion>\S+)\s+Runtime Version ARN: (?<textArn>\S+)/
| parse @message /"runtimeVersion":"(?<jsonVersion>[^"]+)"/
| parse @message /"runtimeVersionArn":"(?<jsonArn>[^"]+)"/
| parse @message /"functionName":"(?<jsonFn>[^"]+)"/
| parse @logStream /^\d{4}\/\d{2}\/\d{2}\/(?<streamFn>[^\[]+)\[/
| parse @log /\/aws\/lambda\/(?<groupFn>[^:*\s]+)/
| fields coalesce(jsonFn, streamFn, groupFn) as functionName,
         coalesce(jsonVersion, textVersion) as runtimeVersion,
         coalesce(jsonArn, textArn) as runtimeVersionArn
| filter functionName = targetFunction
| stats min(@timestamp) as firstSeenTs by runtimeVersion, runtimeVersionArn
| sort firstSeenTs asc
| display formatDate(firstSeenTs, "%Y-%m-%d %H:%M:%S %Z", "UTC") as firstSeen, runtimeVersion, runtimeVersionArn
```

Truy vấn này hoạt động cho cả Lambda-managed runtime và customer-managed runtime. Nó hoạt động với log format JSON, log format text, hoặc lịch sử log có cả hai. Nó cũng hoạt động dù function có log group riêng hay dùng chung log group với các function khác.

Dùng truy vấn này để biết runtime version thay đổi khi nào. Bạn cũng có thể dùng nó để lấy ARN cho mode **Manual**. Xem thêm [Roll back a runtime version using Manual runtime update mode](03-05-01-01-runtime-management-configure-settings.md).

> **Quan trọng**
>
> Runtime version ARN khác nhau giữa kiến trúc x86\_64 và arm64. Lịch sử runtime version không hiển thị kiến trúc. Trước khi dùng một ARN từ lịch sử với mode **Manual**, hãy đảm bảo kiến trúc của function không thay đổi kể từ khi nó dùng version đó.

Nếu function có log group riêng, bạn có thể bỏ các dòng lọc theo tên function. Truy vấn đơn giản hơn sau đây trả về cùng kết quả với một log group riêng.

```text
filter @message like /^INIT_START/ or @message like /"type":"platform.initStart"/
| parse @message /^INIT_START Runtime Version: (?<textVersion>\S+)\s+Runtime Version ARN: (?<textArn>\S+)/
| parse @message /"runtimeVersion":"(?<jsonVersion>[^"]+)"/
| parse @message /"runtimeVersionArn":"(?<jsonArn>[^"]+)"/
| fields coalesce(jsonVersion, textVersion) as runtimeVersion,
         coalesce(jsonArn, textArn) as runtimeVersionArn
| stats min(@timestamp) as firstSeenTs by runtimeVersion, runtimeVersionArn
| sort firstSeenTs asc
| display formatDate(firstSeenTs, "%Y-%m-%d %H:%M:%S %Z", "UTC") as firstSeen, runtimeVersion, runtimeVersionArn
```

Để chạy truy vấn, dùng CloudWatch Logs Insights. Chọn khoảng thời gian bao trùm lịch sử bạn muốn xem, ví dụ 90 ngày gần nhất. Xem thêm [Analyzing log data with CloudWatch Logs Insights](https://docs.aws.amazon.com/AmazonCloudWatch/latest/logs/AnalyzingLogData.html) trong *Amazon CloudWatch Logs User Guide*.

Output ví dụ sau cho thấy lịch sử runtime version của một function Node.js 24 dùng kiến trúc x86\_64 ở Region Europe (Ireland).

```
firstSeen                runtimeVersion            runtimeVersionArn
2026-09-16 13:43:55 UTC  nodejs:24.mainline.v62    arn:aws:lambda:eu-west-1::runtime:b4034471676cabadeaaeee03f72c70e7e9a9914ab759044dc004efc746ce9a96
2026-10-29 16:02:38 UTC  nodejs:24.mainline.v114   arn:aws:lambda:eu-west-1::runtime:2810f32b3d68c5c2f8ddf47c28f8a7f2655c51ab3a3dbbce37a7dacd8d9e299c
2026-10-31 00:12:02 UTC  nodejs:24.mainline.v115   arn:aws:lambda:eu-west-1::runtime:7f5762a310d5d036f3e404886dda25ff46a91a996f097d2568d514f304024b3a
2026-11-11 21:28:52 UTC  nodejs:24.mainline.v120   arn:aws:lambda:eu-west-1::runtime:0b838743e273014328936dd3fbc15f7c9978d711cf9655fab1181c5343336a35
2026-11-16 13:16:39 UTC  nodejs:24.mainline.v133   arn:aws:lambda:eu-west-1::runtime:e2a10cf4a19b479b41df57bd581034ae0e89a78d399639a11cf95e6e63c9b669
2026-12-08 13:42:32 UTC  nodejs:24.mainline.v139   arn:aws:lambda:eu-west-1::runtime:9f771a436d05e1a6d41125f3a9951c8b19533b7d8343b1d76663c0cc833c6a7a
2026-12-14 17:47:23 UTC  nodejs:24.mainline.v145   arn:aws:lambda:eu-west-1::runtime:360fff3a41c7a023c94e0e73e5de980e9ac6b911448b77b7651bd148e471998d
```

### 4.3 Vẽ biểu đồ chuyển đổi runtime version

Để biết khi nào các execution environment của function chuyển từ runtime version này sang runtime version khác, hãy vẽ biểu đồ chuyển đổi. Truy vấn CloudWatch Logs Insights sau đếm số execution environment khởi động với mỗi runtime version, theo từng giờ. Nó hoạt động với cả log format JSON và text.

```text
filter @message like /^INIT_START/ or @message like /"type":"platform.initStart"/
| parse @message /^INIT_START Runtime Version: (?<textVersion>\S+)\s+Runtime Version ARN: (?<textArn>\S+)/
| parse @message /"runtimeVersion":"(?<jsonVersion>[^"]+)"/
| fields coalesce(jsonVersion, textVersion) as runtimeVersion
| stats count(*) as inits by bin(1h), runtimeVersion
```

Nếu function dùng chung log group với các function khác, hãy thêm các dòng lọc theo tên function từ truy vấn ở [mục 4.2](#42-xem-lịch-sử-runtime-version).

Để vẽ biểu đồ, chạy truy vấn trong CloudWatch Logs Insights và hiển thị kết quả dưới dạng line chart. Xem thêm [Visualize log data in graphs](https://docs.aws.amazon.com/AmazonCloudWatch/latest/logs/CWL_Insights-Visualizing-Log-Data.html) trong *Amazon CloudWatch Logs User Guide*. Để theo dõi các lần chuyển đổi sau này, bạn có thể thêm biểu đồ vào một CloudWatch dashboard.

Line chart hiển thị một đường cho mỗi runtime version. Biểu đồ sau cho thấy một function Node.js 24 trong hai tuần (6–21/11/2026), với các khoảng 1 giờ. Nó có các đường cho **nodejs:24.mainline.v115**, **nodejs:24.mainline.v120** và **nodejs:24.mainline.v133**, với các lần chuyển đổi vào ngày 11/11 và 16/11. Khi bạn di chuột lên một điểm, biểu đồ hiển thị thời gian và số lần khởi tạo.

![Line chart cho thấy số lần khởi tạo execution environment theo giờ của ba runtime version, với các lần chuyển từ v115 sang v120 và từ v120 sang v133.](https://docs.aws.amazon.com/lambda/latest/dg/images/runtime_version_graph.png)

Để giám sát liên tục và đặt alarm, bạn cũng có thể dùng [Amazon CloudWatch Contributor Insights](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/ContributorInsights-CreateRule.html).

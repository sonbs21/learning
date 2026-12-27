# Using the Lambda Extensions API to create extensions

> Nguồn: **AWS Lambda Developer Guide — Using the Lambda Extensions API to create extensions**
> <https://docs.aws.amazon.com/lambda/latest/dg/runtimes-extensions-api.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Vòng đời Lambda execution environment](#1-vòng-đời-lambda-execution-environment)
   - [1.1. Giai đoạn Init](#11-giai-đoạn-init)
   - [1.2. Giai đoạn Invoke](#12-giai-đoạn-invoke)
   - [1.3. Giai đoạn Shutdown](#13-giai-đoạn-shutdown)
   - [1.4. Quyền và cấu hình](#14-quyền-và-cấu-hình)
   - [1.5. Xử lý lỗi](#15-xử-lý-lỗi)
   - [1.6. Xử lý sự cố extension](#16-xử-lý-sự-cố-extension)
2. [Tham chiếu Extensions API](#2-tham-chiếu-extensions-api)
   - [2.1. Register](#21-register)
   - [2.2. Next](#22-next)
   - [2.3. Init error](#23-init-error)
   - [2.4. Exit error](#24-exit-error)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Người viết Lambda Event Function dùng extension để tích hợp Lambda với các công cụ giám sát, quan sát, bảo mật và quản trị mà họ ưa dùng. Người viết Event Function có thể dùng extension từ AWS, [các AWS Partner](03-17-02-extensions-api-partners.md) và các dự án mã nguồn mở. Để biết thêm về việc dùng extension, xem [Introducing AWS Lambda Extensions](https://aws.amazon.com/blogs/aws/getting-started-with-using-your-favorite-operational-tools-on-aws-lambda-extensions-are-now-generally-available/) trên AWS Compute Blog. Mục này mô tả cách dùng Lambda Extensions API, vòng đời Lambda execution environment, và tham chiếu Lambda Extensions API.

![Extensions API và Telemetry API kết nối Lambda với các external extension.](https://docs.aws.amazon.com/lambda/latest/dg/images/telemetry-api-concept-diagram.png)

Là người viết extension, bạn có thể dùng Lambda Extensions API để tích hợp sâu vào Lambda [execution environment](03-01-01-02-lambda-runtime-environment.md). Extension của bạn có thể đăng ký nhận các sự kiện vòng đời của Event Function và execution environment. Để phản hồi các sự kiện này, bạn có thể khởi động process mới, chạy logic, và kiểm soát cũng như tham gia mọi giai đoạn của vòng đời Lambda: khởi tạo, invocation và tắt. Ngoài ra, bạn có thể dùng [Runtime Logs API](03-17-04-04-runtimes-logs-api.md) để nhận một luồng log.

Extension chạy như một process độc lập trong execution environment và có thể tiếp tục chạy sau khi Event Function invocation được xử lý xong. Vì extension chạy như các process, bạn có thể viết chúng bằng ngôn ngữ khác với Event Function. Chúng tôi khuyến nghị hiện thực extension bằng một ngôn ngữ biên dịch.

Trong trường hợp này, extension là một file binary độc lập tương thích với các runtime được hỗ trợ. Mọi [Lambda Event Function runtime](03-05-00-lambda-runtimes.md) đều hỗ trợ extension. Nếu bạn dùng ngôn ngữ không biên dịch, hãy đảm bảo đưa một runtime tương thích vào extension.

Lambda cũng hỗ trợ *internal extension*. Internal extension chạy như một thread riêng trong runtime process. Runtime khởi động và dừng internal extension. Một cách khác để tích hợp với môi trường Lambda là dùng [các biến môi trường và wrapper script](03-05-03-runtimes-modify.md) riêng theo ngôn ngữ. Bạn có thể dùng chúng để cấu hình môi trường runtime và sửa hành vi khởi động của runtime process.

Bạn có thể thêm extension vào Event Function theo hai cách. Với Event Function được deploy dưới dạng [file .zip](03-07-01-00-configuration-function-zip.md), bạn deploy extension dưới dạng một [layer](03-16-00-chapter-layers.md). Với Event Function được định nghĩa dưới dạng container image, bạn thêm [các extension](03-17-01-extensions-configuration.md) vào container image.

> **Lưu ý**
>
> Để xem các extension và wrapper script mẫu, xem [AWS Lambda Extensions](https://github.com/aws-samples/aws-lambda-extensions) trên GitHub repository AWS Samples.

**💡 Giải thích thêm**

Extension chỉ là một chương trình chạy theo vòng lặp:

1. Gọi `Register` một lần để báo tên và loại sự kiện muốn nhận.
2. Gọi `Next` và chờ. Lời gọi này bị chặn tới khi có sự kiện.
3. Xử lý sự kiện, rồi quay lại bước 2. Gọi `Next` lần nữa cũng là cách báo "tôi đã xong".

Viết bằng Java được, nhưng extension sẽ là một JVM thứ hai, tốn thêm bộ nhớ và thời gian khởi động. Đó là lý do AWS khuyến nghị ngôn ngữ biên dịch thành binary.

## 1. Vòng đời Lambda execution environment

**📘 Theo docs AWS**

Vòng đời của execution environment gồm các giai đoạn sau:

- `Init`: Trong giai đoạn này, Lambda tạo hoặc unfreeze một execution environment với các tài nguyên đã cấu hình, tải code của Event Function và mọi layer, khởi tạo các extension, khởi tạo runtime, rồi chạy code khởi tạo của Event Function (code nằm ngoài handler chính). Giai đoạn `Init` diễn ra trong lần invocation đầu tiên, hoặc trước các Event Function invocation nếu bạn đã bật [provisioned concurrency](03-09-02-provisioned-concurrency.md).

  Giai đoạn `Init` được chia thành ba giai đoạn con: `Extension init`, `Runtime init` và `Function init`. Các giai đoạn con này đảm bảo mọi extension và runtime hoàn tất việc thiết lập trước khi code Event Function chạy.
- `Invoke`: Trong giai đoạn này, Lambda invoke Event Function handler. Sau khi Event Function chạy xong, Lambda chuẩn bị xử lý một Event Function invocation khác.
- `Shutdown`: Giai đoạn này được kích hoạt nếu Lambda Event Function không nhận invocation nào trong một khoảng thời gian. Trong giai đoạn `Shutdown`, Lambda tắt runtime, báo cho các extension để chúng dừng gọn gàng, rồi gỡ bỏ environment. Lambda gửi một sự kiện `Shutdown` tới từng extension, báo cho extension biết environment sắp bị tắt.

Mỗi giai đoạn bắt đầu bằng một sự kiện từ Lambda tới runtime và tới mọi extension đã đăng ký. Runtime và từng extension báo hoàn tất bằng cách gửi một API request `Next`. Lambda freeze execution environment khi mọi process đã hoàn tất và không còn sự kiện nào đang chờ.

![Vòng đời Lambda execution environment với extension.](https://docs.aws.amazon.com/lambda/latest/dg/images/Overview-Full-Sequence.png)

### 1.1. Giai đoạn Init

**📘 Theo docs AWS**

Trong giai đoạn `Extension init`, mỗi extension cần đăng ký với Lambda để nhận sự kiện. Lambda dùng tên file đầy đủ của extension để xác thực rằng extension đã hoàn tất chuỗi bootstrap. Do đó, mỗi lời gọi API `Register` phải có header `Lambda-Extension-Name` với tên file đầy đủ của extension.

Bạn có thể đăng ký tối đa 10 extension cho một Event Function. Giới hạn này được áp dụng qua lời gọi API `Register`.

Sau khi mọi extension đăng ký, Lambda bắt đầu giai đoạn `Runtime init`. Runtime process gọi `functionInit` để bắt đầu giai đoạn `Function init`.

Giai đoạn `Init` hoàn tất sau khi runtime và từng extension đã đăng ký báo hoàn tất bằng cách gửi một API request `Next`.

> **Lưu ý**
>
> Extension có thể hoàn tất việc khởi tạo ở bất kỳ thời điểm nào trong giai đoạn `Init`.

![Chuỗi sự kiện trong giai đoạn Init của Lambda.](https://docs.aws.amazon.com/lambda/latest/dg/images/Init-Phase.png)

### 1.2. Giai đoạn Invoke

**📘 Theo docs AWS**

Khi một Lambda Event Function được invoke để phản hồi một API request `Next`, Lambda gửi một sự kiện `Invoke` tới runtime và tới từng extension đã đăng ký sự kiện `Invoke`.

> **Lưu ý**
>
> **Lambda Managed Instances:** Extension cho các function Lambda Managed Instances không thể đăng ký sự kiện `Invoke`. Vì Lambda Managed Instances hỗ trợ các invocation đồng thời trong một execution environment, sự kiện `Invoke` không được hỗ trợ. Extension chỉ có thể đăng ký sự kiện `Shutdown`. Nếu bạn cần theo dõi khi nào invocation bắt đầu và kết thúc, dùng platform event `platform.report` qua [Telemetry API](03-17-04-00-telemetry-api.md).

Trong lúc invocation, external extension chạy song song với Event Function. Chúng cũng tiếp tục chạy sau khi Event Function hoàn tất. Bạn có thể dùng điều này để thu thập thông tin chẩn đoán hoặc gửi log, metric và trace tới nơi bạn chọn.

Sau khi nhận response của Event Function từ runtime, Lambda trả response về cho client, ngay cả khi extension vẫn đang chạy.

Giai đoạn `Invoke` kết thúc sau khi runtime và mọi extension báo rằng chúng đã xong bằng cách gửi một API request `Next`.

![Chuỗi sự kiện trong giai đoạn Invoke của Lambda.](https://docs.aws.amazon.com/lambda/latest/dg/images/Invoke-Phase.png)

**Payload của sự kiện**: Sự kiện gửi tới runtime (và Lambda Event Function) mang toàn bộ request, header (như `RequestId`) và payload. Sự kiện gửi tới từng extension chứa metadata mô tả nội dung sự kiện. Sự kiện vòng đời này gồm loại sự kiện, thời điểm Event Function timeout (`deadlineMs`), `requestId`, Amazon Resource Name (ARN) của Event Function được invoke, và các tracing header.

Extension muốn truy cập body của event của Event Function có thể dùng một SDK trong runtime để giao tiếp với extension. Người viết Event Function dùng SDK trong runtime để gửi payload tới extension khi Event Function được invoke.

Đây là một payload ví dụ:

```
{
    "eventType": "INVOKE",
    "deadlineMs": 676051,
    "requestId": "3da1f2dc-3222-475e-9205-e2e6c6318895",
    "invokedFunctionArn": "arn:aws:lambda:us-east-1:123456789012:function:ExtensionTest",
    "tracing": {
        "type": "X-Amzn-Trace-Id",
        "value": "Root=1-5f35ae12-0c0fec141ab77a00bc047aa2;Parent=2be948a625588e32;Sampled=1"
    }
 }
```

**Giới hạn thời lượng**: Cài đặt timeout của Event Function giới hạn thời lượng của toàn bộ giai đoạn `Invoke`. Ví dụ, nếu bạn đặt timeout của Event Function là 360 giây, Event Function và mọi extension cần hoàn tất trong 360 giây. Lưu ý rằng không có giai đoạn sau invoke độc lập. Thời lượng là tổng thời gian để runtime và mọi invocation của extension hoàn tất, và không được tính cho tới khi Event Function và mọi extension chạy xong.

**Ảnh hưởng hiệu năng và overhead của extension**: Extension có thể ảnh hưởng tới hiệu năng Event Function. Là người viết extension, bạn kiểm soát ảnh hưởng hiệu năng của extension. Ví dụ, nếu extension thực hiện các thao tác nặng về tính toán, thời lượng của Event Function tăng vì extension và code Event Function dùng chung tài nguyên CPU. Ngoài ra, nếu extension thực hiện nhiều thao tác sau khi Event Function invocation hoàn tất, thời lượng Event Function tăng vì giai đoạn `Invoke` tiếp tục cho tới khi mọi extension báo hoàn tất.

> **Lưu ý**
>
> Lambda cấp CPU theo tỷ lệ với cài đặt bộ nhớ của Event Function. Bạn có thể thấy thời lượng thực thi và khởi tạo tăng ở các mức bộ nhớ thấp vì process của Event Function và extension cạnh tranh cùng tài nguyên CPU. Để giảm thời lượng thực thi và khởi tạo, thử tăng cài đặt bộ nhớ.

Để giúp xác định ảnh hưởng hiệu năng mà extension gây ra trên giai đoạn `Invoke`, Lambda xuất metric `PostRuntimeExtensionsDuration`. Metric này đo tổng thời gian giữa API request `Next` của runtime và API request `Next` cuối cùng của extension. Để đo mức tăng bộ nhớ sử dụng, dùng metric `MaxMemoryUsed`. Để biết thêm về function metric, xem [Using CloudWatch metrics with Lambda](03-10-01-00-monitoring-metrics.md).

Người viết Event Function có thể chạy các phiên bản khác nhau của Event Function song song với nhau để hiểu ảnh hưởng của một extension cụ thể. Chúng tôi khuyến nghị người viết extension công bố mức tiêu thụ tài nguyên dự kiến để người viết Event Function dễ chọn extension phù hợp.

**💡 Giải thích thêm**

Client nhận kết quả sớm, nhưng bạn vẫn trả tiền cho phần extension chạy thêm. Ví dụ: function chạy 100 ms, extension gửi log thêm 50 ms, thì client chờ khoảng 100 ms còn thời lượng là 150 ms. Execution environment đó cũng chưa nhận được request mới trong 50 ms này.

### 1.3. Giai đoạn Shutdown

**📘 Theo docs AWS**

Khi Lambda sắp tắt runtime, nó gửi một `Shutdown` tới từng external extension đã đăng ký. Extension có thể dùng thời gian này cho các tác vụ dọn dẹp cuối cùng. Sự kiện `Shutdown` được gửi để phản hồi một API request `Next`.

**Giới hạn thời lượng**: Thời lượng tối đa của giai đoạn `Shutdown` phụ thuộc vào cấu hình của các extension đã đăng ký:

- 0 ms – Function không có extension nào đăng ký
- 500 ms – Function có một internal extension đã đăng ký
- 2.000 ms – Function có một hoặc nhiều external extension đã đăng ký

Nếu runtime hoặc một extension không phản hồi sự kiện `Shutdown` trong giới hạn, Lambda kết thúc process bằng tín hiệu `SIGKILL`.

![Chuỗi sự kiện trong giai đoạn Shutdown của Lambda.](https://docs.aws.amazon.com/lambda/latest/dg/images/Shutdown-Phase.png)

**Payload của sự kiện**: Sự kiện `Shutdown` chứa lý do tắt và thời gian còn lại tính bằng mili giây.

`shutdownReason` có các giá trị sau:

- `spindown` – Tắt bình thường
- `timeout` – Vượt giới hạn thời lượng
- `failure` – Có lỗi, như sự kiện `out-of-memory`

```
{ 
  "eventType": "SHUTDOWN", 
  "shutdownReason": "reason for shutdown", 
  "deadlineMs": "the time and date that the function times out in Unix time milliseconds" 
}
```

### 1.4. Quyền và cấu hình

**📘 Theo docs AWS**

Extension chạy trong cùng execution environment với Lambda Event Function. Extension cũng dùng chung tài nguyên với Event Function, như CPU, bộ nhớ và đĩa `/tmp`. Ngoài ra, extension dùng cùng AWS Identity and Access Management (IAM) role và security context với Event Function.

**Quyền truy cập file system và mạng**: Extension chạy trong cùng file system và network name namespace với runtime của Event Function. Nghĩa là extension cần tương thích với hệ điều hành tương ứng. Nếu một extension cần thêm quy tắc cho traffic mạng đi ra, bạn phải áp dụng các quy tắc này vào cấu hình Event Function.

> **Lưu ý**
>
> Vì thư mục code của Event Function là chỉ đọc, extension không thể sửa code của Event Function.

**Biến môi trường**: Extension có thể truy cập [các biến môi trường](03-07-08-00-configuration-envvars.md) của Event Function, trừ các biến sau vốn dành riêng cho runtime process:

- `AWS_EXECUTION_ENV`
- `AWS_LAMBDA_LOG_GROUP_NAME`
- `AWS_LAMBDA_LOG_STREAM_NAME`
- `AWS_XRAY_CONTEXT_MISSING`
- `AWS_XRAY_DAEMON_ADDRESS`
- `LAMBDA_RUNTIME_DIR`
- `LAMBDA_TASK_ROOT`
- `_AWS_XRAY_DAEMON_ADDRESS`
- `_AWS_XRAY_DAEMON_PORT`
- `_HANDLER`

> **Lưu ý**
>
> **Phát hiện Lambda Managed Instances:** Extension có thể kiểm tra biến môi trường `AWS_LAMBDA_INITIALIZATION_TYPE` để xác định chúng đang chạy trên Lambda Managed Instances hay function Lambda (default). Đây là cách được khuyến nghị để extension điều chỉnh hành vi theo loại execution environment.

### 1.5. Xử lý lỗi

**📘 Theo docs AWS**

**Lỗi khởi tạo**: Nếu một extension thất bại, Lambda khởi động lại execution environment để đảm bảo hành vi nhất quán và khuyến khích extension thất bại sớm. Ngoài ra, với một số khách hàng, extension phải đáp ứng các nhu cầu trọng yếu như logging, bảo mật, quản trị và thu thập telemetry.

**Lỗi khi invoke** (như hết bộ nhớ, Event Function timeout): Vì extension dùng chung tài nguyên với runtime, việc cạn bộ nhớ ảnh hưởng tới chúng. Khi runtime thất bại, mọi extension và chính runtime tham gia giai đoạn `Shutdown`. Ngoài ra, runtime được khởi động lại, hoặc tự động như một phần của invocation hiện tại, hoặc qua một cơ chế khởi tạo lại trì hoãn.

Nếu có lỗi (như Event Function timeout hoặc lỗi runtime) trong `Invoke`, Lambda service thực hiện một lần reset. Lần reset hoạt động như một sự kiện `Shutdown`. Đầu tiên, Lambda tắt runtime, sau đó gửi một sự kiện `Shutdown` tới từng external extension đã đăng ký. Sự kiện có lý do tắt. Nếu environment này được dùng cho một invocation mới, extension và runtime được khởi tạo lại như một phần của invocation tiếp theo.

![Ví dụ execution environment: Init, Invoke, Invoke có lỗi, Invoke, Shutdown.](https://docs.aws.amazon.com/lambda/latest/dg/images/Overview-Invoke-with-Error.png)

Để có giải thích chi tiết hơn về sơ đồ trên, xem [Failures during the invoke phase](03-01-01-02-lambda-runtime-environment.md).

**Log của extension**: Lambda gửi output log của extension tới CloudWatch Logs. Lambda cũng tạo thêm một log event cho từng extension trong `Init`. Log event ghi tên và tùy chọn đăng ký (event, config) khi thành công, hoặc lý do thất bại khi thất bại.

### 1.6. Xử lý sự cố extension

**📘 Theo docs AWS**

- Nếu một request `Register` thất bại, hãy đảm bảo header `Lambda-Extension-Name` trong lời gọi API `Register` chứa tên file đầy đủ của extension.
- Nếu request `Register` thất bại với một internal extension, hãy đảm bảo request không đăng ký sự kiện `Shutdown`.

## 2. Tham chiếu Extensions API

**📘 Theo docs AWS**

Đặc tả OpenAPI của extensions API phiên bản **2020-01-01** có ở đây: [extensions-api.zip](https://docs.aws.amazon.com/lambda/latest/dg/samples/extensions-api.zip)

Bạn có thể lấy giá trị của API endpoint từ biến môi trường `AWS_LAMBDA_RUNTIME_API`. Để gửi một request `Register`, dùng tiền tố `2020-01-01/` trước mỗi API path. Ví dụ:

```
http://${AWS_LAMBDA_RUNTIME_API}/2020-01-01/extension/register 
```

### 2.1. Register

**📘 Theo docs AWS**

Trong `Extension init`, mọi extension cần đăng ký với Lambda để nhận sự kiện. Lambda dùng tên file đầy đủ của extension để xác thực rằng extension đã hoàn tất chuỗi bootstrap. Do đó, mỗi lời gọi API `Register` phải có header `Lambda-Extension-Name` với tên file đầy đủ của extension.

Internal extension được runtime process khởi động và dừng, nên chúng không được phép đăng ký sự kiện `Shutdown`.

**Path** – `/extension/register`

**Method** – **POST**

**Request header**

- `Lambda-Extension-Name` – Tên file đầy đủ của extension. Bắt buộc: có. Kiểu: string.
- `Lambda-Extension-Accept-Feature` – Dùng để chỉ định các tính năng Extensions tùy chọn khi đăng ký. Bắt buộc: không. Kiểu: string phân cách bằng dấu phẩy. Các tính năng có thể chỉ định bằng cài đặt này:
  - `accountId` – Nếu được chỉ định, response đăng ký Extension chứa account ID gắn với Lambda Event Function mà bạn đang đăng ký Extension cho.

**Tham số request body**

- `events` – Mảng các sự kiện cần đăng ký. Bắt buộc: không. Kiểu: mảng string. Các string hợp lệ: `INVOKE`, `SHUTDOWN`.

> **Lưu ý**
>
> **Lambda Managed Instances:** Extension cho các function Lambda Managed Instances chỉ có thể đăng ký sự kiện `SHUTDOWN`. Cố đăng ký sự kiện `INVOKE` sẽ gây lỗi. Lý do là Lambda Managed Instances hỗ trợ các invocation đồng thời trong một execution environment.

**Response header**

- `Lambda-Extension-Identifier` – Định danh agent duy nhất được tạo ra (chuỗi UUID), bắt buộc cho mọi request sau đó.

**Response code**

- 200 – Response body chứa tên function, phiên bản function và tên handler.
- 400 – Bad Request
- 403 – Forbidden
- 500 – Lỗi container. Trạng thái không thể khôi phục. Extension nên thoát ngay.

**Ví dụ request body**

```
{
    'events': [ 'INVOKE', 'SHUTDOWN']
}
```

**Ví dụ response body**

```
{
    "functionName": "helloWorld",
    "functionVersion": "$LATEST",
    "handler": "lambda_function.lambda_handler"
}
```

**Ví dụ response body với tính năng accountId tùy chọn**

```
{
    "functionName": "helloWorld",
    "functionVersion": "$LATEST",
    "handler": "lambda_function.lambda_handler",
    "accountId": "123456789012"
}
```

**💡 Giải thích thêm**

Ví dụ request body của AWS dùng nháy đơn, không phải JSON hợp lệ. Khi viết code hãy dùng nháy kép: `{"events": ["INVOKE", "SHUTDOWN"]}`.

### 2.2. Next

**📘 Theo docs AWS**

Extension gửi một API request `Next` để nhận sự kiện tiếp theo, có thể là sự kiện `Invoke` hoặc `Shutdown`. Response body chứa payload, là một tài liệu JSON chứa dữ liệu sự kiện.

Extension gửi một API request `Next` để báo rằng nó sẵn sàng nhận sự kiện mới. Đây là lời gọi blocking.

Đừng đặt timeout cho lời gọi GET này, vì extension có thể bị tạm dừng trong một khoảng thời gian cho tới khi có sự kiện để trả về.

**Path** – `/extension/event/next`

**Method** – **GET**

**Request header**

- `Lambda-Extension-Identifier` – Định danh duy nhất của extension (chuỗi UUID). Bắt buộc: có. Kiểu: chuỗi UUID.

**Response header**

- `Lambda-Extension-Event-Identifier` – Định danh duy nhất của sự kiện (chuỗi UUID).

**Response code**

- 200 – Response chứa thông tin về sự kiện tiếp theo (`EventInvoke` hoặc `EventShutdown`).
- 403 – Forbidden
- 500 – Lỗi container. Trạng thái không thể khôi phục. Extension nên thoát ngay.

### 2.3. Init error

**📘 Theo docs AWS**

Extension dùng phương thức này để báo một lỗi khởi tạo cho Lambda. Gọi nó khi extension không khởi tạo được sau khi đã đăng ký. Sau khi Lambda nhận lỗi, không lời gọi API nào sau đó thành công. Extension nên thoát sau khi nhận response từ Lambda.

**Path** – `/extension/init/error`

**Method** – **POST**

**Request header**

- `Lambda-Extension-Identifier` – Định danh duy nhất của extension. Bắt buộc: có. Kiểu: chuỗi UUID.
- `Lambda-Extension-Function-Error-Type` – Loại lỗi mà extension gặp. Bắt buộc: có. Header này gồm một giá trị string. Lambda chấp nhận bất kỳ string nào, nhưng chúng tôi khuyến nghị định dạng \<category.reason>. Ví dụ:
  - Extension.NoSuchHandler
  - Extension.APIKeyNotFound
  - Extension.ConfigInvalid
  - Extension.UnknownReason

**Tham số request body**

- `ErrorRequest` – Thông tin về lỗi. Bắt buộc: không.

Field này là một đối tượng JSON có cấu trúc sau:

```
{
      errorMessage: string (text description of the error),
      errorType: string,
      stackTrace: array of strings
}
```

Lưu ý rằng Lambda chấp nhận bất kỳ giá trị nào cho `errorType`.

Ví dụ sau cho thấy một thông báo lỗi Lambda function trong đó function không parse được dữ liệu event được cung cấp trong invocation.

**Ví dụ lỗi function**

```
{
      "errorMessage" : "Error parsing event data.",
      "errorType" : "InvalidEventDataException",
      "stackTrace": [ ]
}
```

**Response code**

- 202 – Accepted
- 400 – Bad Request
- 403 – Forbidden
- 500 – Lỗi container. Trạng thái không thể khôi phục. Extension nên thoát ngay.

### 2.4. Exit error

**📘 Theo docs AWS**

Extension dùng phương thức này để báo một lỗi cho Lambda trước khi thoát. Gọi nó khi bạn gặp một lỗi ngoài dự kiến. Sau khi Lambda nhận lỗi, không lời gọi API nào sau đó thành công. Extension nên thoát sau khi nhận response từ Lambda.

**Path** – `/extension/exit/error`

**Method** – **POST**

**Request header**

- `Lambda-Extension-Identifier` – Định danh duy nhất của extension. Bắt buộc: có. Kiểu: chuỗi UUID.
- `Lambda-Extension-Function-Error-Type` – Loại lỗi mà extension gặp. Bắt buộc: có. Header này gồm một giá trị string. Lambda chấp nhận bất kỳ string nào, nhưng chúng tôi khuyến nghị định dạng \<category.reason>. Ví dụ:
  - Extension.NoSuchHandler
  - Extension.APIKeyNotFound
  - Extension.ConfigInvalid
  - Extension.UnknownReason

**Tham số request body**

- `ErrorRequest` – Thông tin về lỗi. Bắt buộc: không.

Field này là một đối tượng JSON có cấu trúc sau:

```
{
      errorMessage: string (text description of the error),
      errorType: string,
      stackTrace: array of strings
}
```

Lưu ý rằng Lambda chấp nhận bất kỳ giá trị nào cho `errorType`.

Ví dụ sau cho thấy một thông báo lỗi Lambda function trong đó function không parse được dữ liệu event được cung cấp trong invocation.

**Ví dụ lỗi function**

```
{
      "errorMessage" : "Error parsing event data.",
      "errorType" : "InvalidEventDataException",
      "stackTrace": [ ]
}
```

**Response code**

- 202 – Accepted
- 400 – Bad Request
- 403 – Forbidden
- 500 – Lỗi container. Trạng thái không thể khôi phục. Extension nên thoát ngay.

**💡 Giải thích thêm**

`Init error` và `Exit error` giống nhau về cấu trúc. Khác nhau ở thời điểm: lỗi lúc khởi tạo thì dùng `Init error`, lỗi khi đang chạy thì dùng `Exit error`.

# Supporting a new programming language for AWS Lambda Event Functions

> Nguồn: **AWS Lambda Developer Guide — Supporting a new programming language for AWS Lambda Event Functions**
> <https://docs.aws.amazon.com/lambda/latest/dg/runtimes-custom.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Yêu cầu](#1-yêu-cầu)
2. [Triển khai response streaming trong runtime](#2-triển-khai-response-streaming-trong-runtime)
3. [Hỗ trợ Lambda Managed Instances trong runtime](#3-hỗ-trợ-lambda-managed-instances-trong-runtime)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể hỗ trợ bất kỳ ngôn ngữ lập trình nào trong Lambda bằng cách triển khai một runtime interface client (RIC) và một bootstrap script đi kèm cho ngôn ngữ đó. Sau đó bạn đưa chúng, cùng với language runtime, vào một [customer-managed runtime](03-06-00-runtimes-customer-managed.md).

Runtime image có cấu trúc mô tả trong [Building runtime images](03-06-01-00-cmr-building-images.md). Runtime phải có các thư viện OS, language runtime và RIC. Nó cũng có thể có các thành phần khác, như SDK và certificate.

Bạn viết RIC bằng ngôn ngữ lập trình đã chọn. RIC là điểm vào cho ngôn ngữ đó, và bootstrap script khởi động nó trong lúc cold start. RIC nạp code function và đóng vai trò cầu nối giữa dịch vụ Lambda và function handler. Một số tính năng Lambda cần được triển khai riêng trong RIC. Xem thêm [mục 2](#2-triển-khai-response-streaming-trong-runtime) và [mục 3](#3-hỗ-trợ-lambda-managed-instances-trong-runtime).

Với các ngôn ngữ có file thực thi language runtime riêng, RIC tách biệt với code function. Các ngôn ngữ như Go, Rust, C++ và Swift biên dịch thành executable binary. Những ngôn ngữ này vẫn cần RIC, nhưng bạn build nó vào file thực thi dưới dạng thư viện, cùng với function handler. Điều này cũng áp dụng cho Java GraalVM Native Image và .NET NativeAOT, vốn cũng biên dịch thành executable binary. Chạy file thực thi chỉ cần một môi trường hệ điều hành. Các function này thường dùng OS-only runtime (họ runtime `provided`), dù bạn cũng có thể dùng customer-managed runtime để sửa OS hoặc thêm thành phần khác. Xem thêm [OS-only runtimes](03-05-00-lambda-runtimes.md).

Chúng tôi khuyến nghị triển khai một ngôn ngữ lập trình mới dưới dạng customer-managed runtime. Bạn cũng có thể đưa language runtime, bootstrap script và RIC vào deployment package (file .zip) của function hoặc vào một [Lambda layer](03-16-00-chapter-layers.md). Cách này gọi là bring your own language (BYOL). Với BYOL, bạn chọn một OS-only runtime khi tạo function. Cách triển khai RIC giống nhau cho cả hai cách.

> **Lưu ý**
>
> Tự build RIC là một use case nâng cao. Để build customer-managed runtime cho một ngôn ngữ mà Lambda đã hỗ trợ, xem [Building a runtime image from a Lambda base image](03-06-01-01-cmr-base-images.md). Để dùng một trong các RIC mã nguồn mở mà Lambda cung cấp, xem [Open-source repositories](03-05-04-runtimes-open-source.md).

Phần còn lại của trang mô tả cách build một RIC. Để xem hướng dẫn build một runtime bằng Bash, xem [Tutorial: Creating a Bash runtime](03-06-01-03-02-runtimes-walkthrough.md).

**💡 Giải thích thêm**

| | Customer-managed runtime | BYOL |
| --- | --- | --- |
| Runtime nằm ở đâu | Trong một runtime image dùng chung | Trong file .zip hoặc layer của function |
| RIC phải viết | Giống nhau | Giống nhau |
| AWS khuyến nghị cho ngôn ngữ mới | Có | Không, nhưng vẫn được hỗ trợ |

## 1. Yêu cầu

**📘 Theo docs AWS**

RIC và bootstrap script của bạn phải hoàn thành một số việc khởi tạo và xử lý. RIC chạy setup code của function, đọc tên handler từ một environment variable, và đọc invocation event từ Lambda runtime API. RIC truyền dữ liệu event cho function handler, và post response từ handler trở lại Lambda.

### 1.1 Các việc khởi tạo

Các việc khởi tạo chạy một lần [cho mỗi instance của function](03-01-01-02-lambda-runtime-environment.md) để chuẩn bị môi trường xử lý invocation.

- **Lấy các thiết lập** – Đọc environment variable để biết chi tiết về function và môi trường.
  - `_HANDLER` – Vị trí của handler, từ cấu hình function. Định dạng tiêu chuẩn là `file.method`, trong đó `file` là tên file không có phần mở rộng, và `method` là tên của method hoặc hàm được định nghĩa trong file. Với function dùng OS-only runtime (BYOL), Lambda đặt biến này. Với customer-managed runtime, Lambda không đặt biến này. Thay vào đó, bootstrap script của bạn đặt nó từ tham số handler mà Lambda truyền cho `ENTRYPOINT` của image. Xem thêm [How Lambda starts your runtime](03-06-01-00-cmr-building-images.md).
  - `LAMBDA_TASK_ROOT` – Thư mục chứa code function.
  - `AWS_LAMBDA_RUNTIME_API` – Host và port của runtime API.

  Để xem danh sách đầy đủ các biến, xem [Defined runtime environment variables](03-07-08-00-configuration-envvars.md).

- **Khởi tạo function** – Nạp file handler và chạy mọi code global hoặc static trong đó. Function nên tạo các tài nguyên static như SDK client và kết nối database một lần, và tái sử dụng chúng cho nhiều invocation.
- **Xử lý lỗi** – Nếu có lỗi, gọi API [initialization error](03-06-01-03-01-runtimes-api.md) và thoát ngay.

Thời gian khởi tạo được tính vào thời gian thực thi tính tiền và timeout. Khi một lần thực thi kích hoạt việc khởi tạo instance mới của function, bạn có thể thấy thời gian khởi tạo trong log và [AWS X-Ray trace](03-10-04-services-xray.md).

**Ví dụ log**

```
REPORT RequestId: f8ac1208... Init Duration: 48.26 ms   Duration: 237.17 ms   Billed Duration: 300 ms   Memory Size: 128 MB   Max Memory Used: 26 MB
```

### 1.2 Các việc xử lý

Khi chạy, RIC dùng [Lambda runtime API](03-06-01-03-01-runtimes-api.md) để quản lý event đến và báo lỗi. Sau khi hoàn thành các việc khởi tạo, RIC xử lý event đến trong một vòng lặp. Trong code RIC, thực hiện các bước sau theo thứ tự.

- **Lấy event** – Gọi API [next invocation](03-06-01-03-01-runtimes-api.md) để lấy event tiếp theo. Response body chứa dữ liệu event. Response header chứa request ID và thông tin khác.
- **Lan truyền tracing header** – Lấy X-Ray tracing header từ header `Lambda-Runtime-Trace-Id` trong response của API. Đặt environment variable `_X_AMZN_TRACE_ID` ở local với cùng giá trị. X-Ray SDK dùng giá trị này để nối trace data giữa các dịch vụ.
- **Tạo context object** – Tạo một object có thông tin context từ environment variable và các header trong response của API.
- **Gọi function handler** – Truyền event và context object cho handler.
- **Xử lý response** – Gọi API [invocation response](03-06-01-03-01-runtimes-api.md) để post response từ handler.
- **Xử lý lỗi** – Nếu có lỗi, gọi API [invocation error](03-06-01-03-01-runtimes-api.md).
- **Dọn dẹp** – Giải phóng tài nguyên không dùng, gửi dữ liệu tới dịch vụ khác, hoặc làm việc bổ sung trước khi lấy event tiếp theo.

### 1.3 Entrypoint

Entry point của runtime là một file thực thi tên `bootstrap`. File bootstrap có thể chính là RIC, ví dụ một binary đã biên dịch. Hoặc nó có thể là một script khởi động language runtime và chạy RIC. Với customer-managed runtime, Lambda chạy file thực thi mà `ENTRYPOINT` của image chỉ định, hoặc `/var/runtime/bootstrap` nếu image không đặt. Xem thêm [How Lambda starts your runtime](03-06-01-00-cmr-building-images.md).

Với BYOL, `ENTRYPOINT` của OS-only runtime khởi động một bootstrap script ban đầu có sẵn trong runtime. Script này tìm file `bootstrap` của bạn, trước tiên ở gốc của deployment package, rồi trong các layer của function. Nếu file `bootstrap` không tồn tại hoặc không thực thi được, function trả về lỗi `Runtime.InvalidEntrypoint` khi bạn gọi nó.

Đây là một file `bootstrap` ví dụ, dùng một phiên bản Node.js đóng gói kèm để chạy một RIC viết bằng JavaScript trong file riêng tên `runtime.js`.

**Ví dụ bootstrap**

```
#!/bin/sh
    cd $LAMBDA_TASK_ROOT
    ./node-v11.1.0-linux-x64/bin/node runtime.js
```

**💡 Giải thích thêm**

Vòng đời của RIC gói gọn trong hai phần:

```text
Khởi tạo (1 lần):  đọc thiết lập → nạp handler
Vòng lặp:          lấy event → gọi handler → gửi response (hoặc lỗi) → dọn dẹp → lặp lại
```

## 2. Triển khai response streaming trong runtime

**📘 Theo docs AWS**

Với các [response streaming function](03-07-17-00-configuration-response-streaming.md), endpoint `response` và `error` có hành vi hơi khác, cho phép runtime stream từng phần response tới client và trả payload theo chunk. Để biết hành vi cụ thể, xem các mục sau:

- `/runtime/invocation/AwsRequestId/response` – Lan truyền header `Content-Type` từ runtime để gửi tới client. Lambda trả response payload theo chunk bằng HTTP/1.1 chunked transfer encoding. Để stream response tới Lambda, runtime phải:
  - Đặt HTTP header `Lambda-Runtime-Function-Response-Mode` thành `streaming`.
  - Đặt header `Transfer-Encoding` thành `chunked`.
  - Ghi response đúng theo đặc tả HTTP/1.1 chunked transfer encoding.
  - Đóng kết nối bên dưới sau khi đã ghi response thành công.
- `/runtime/invocation/AwsRequestId/error` – Runtime có thể dùng endpoint này để báo lỗi function hoặc runtime cho Lambda. Endpoint này cũng chấp nhận header `Transfer-Encoding`. Chỉ có thể gọi endpoint này trước khi runtime bắt đầu gửi invocation response.
- Báo lỗi giữa chừng bằng error trailer trong `/runtime/invocation/AwsRequestId/response` – Để báo các lỗi xảy ra sau khi runtime bắt đầu ghi invocation response, runtime có thể gắn thêm các HTTP trailing header tên `Lambda-Runtime-Function-Error-Type` và `Lambda-Runtime-Function-Error-Body`. Lambda coi đây là một response thành công và chuyển tiếp metadata về lỗi do runtime cung cấp tới client.

  > **Lưu ý**
  >
  > Để gắn trailing header, runtime phải đặt giá trị header `Trailer` ở đầu HTTP request. Đây là yêu cầu của đặc tả HTTP/1.1 chunked transfer encoding.

  - `Lambda-Runtime-Function-Error-Type` – Loại lỗi runtime gặp phải. Header này là một giá trị chuỗi. Lambda chấp nhận bất kỳ chuỗi nào, nhưng chúng tôi khuyến nghị định dạng `<category.reason>`. Ví dụ, `Runtime.APIKeyNotFound`.
  - `Lambda-Runtime-Function-Error-Body` – Thông tin về lỗi, mã hóa base64.

## 3. Hỗ trợ Lambda Managed Instances trong runtime

**📘 Theo docs AWS**

Các yêu cầu này áp dụng cho runtime bạn đưa kèm function (BYOL) và cho [customer-managed runtime](03-06-00-runtimes-customer-managed.md).

Lambda Managed Instances dùng cùng runtime API như các function dùng Lambda default capacity provider. Tuy nhiên, có những khác biệt chính trong cách triển khai runtime để hỗ trợ mô hình thực thi đồng thời của Managed Instances.

### 3.1 Xử lý request đồng thời

Khác biệt chính khi build runtime cho Managed Instances là hỗ trợ invocation đồng thời. Khác với function dùng Lambda default capacity provider, nơi runtime xử lý từng invocation một, Managed Instances có thể xử lý nhiều invocation cùng lúc trong một execution environment.

Runtime của bạn phải:

- **Hỗ trợ các request `/next` đồng thời** – Runtime có thể gọi nhiều lần cùng lúc tới API [next invocation](03-06-01-03-01-runtimes-api.md), tới giới hạn do environment variable `AWS_LAMBDA_MAX_CONCURRENCY` chỉ định.
- **Xử lý các request `/response` đồng thời** – Nhiều invocation có thể gọi API [invocation response](03-06-01-03-01-runtimes-api.md) cùng lúc.
- **Xử lý request theo cách thread-safe** – Đảm bảo các invocation đồng thời không can thiệp lẫn nhau, bằng cách quản lý đúng tài nguyên và state dùng chung.
- **Dùng đúng request ID và invocation ID** – Request ID định danh event; dùng nó trong đường dẫn URL. Invocation ID đại diện cho một lần thử invocation duy nhất: một request ID có thể dẫn đến nhiều lần thử, mỗi lần có một invocation ID riêng. Hãy gửi lại invocation ID trong các lời gọi `/response` và `/error`. Header này là tùy chọn: bỏ qua nó vẫn được chấp nhận để tương thích ngược. Lambda chỉ từ chối với `400 InvalidInvocationId` khi có header nhưng giá trị không khớp.

### 3.2 Mẫu triển khai

Một mẫu triển khai điển hình cho runtime của Managed Instances là tạo các worker thread hoặc process để xử lý invocation đồng thời:

1. **Đọc giới hạn concurrency** – Khi khởi tạo, đọc environment variable `AWS_LAMBDA_MAX_CONCURRENCY` để xác định cần hỗ trợ bao nhiêu invocation đồng thời.
2. **Tạo worker pool** – Khởi tạo một pool worker (thread, process hoặc async task) bằng với giới hạn concurrency.
3. **Vòng lặp xử lý của worker** – Mỗi worker độc lập:
   - Gọi `/runtime/invocation/next` để lấy invocation event
   - Gọi function handler với dữ liệu event
   - Post response tới `/runtime/invocation/AwsRequestId/response`
   - Lặp lại vòng lặp

### 3.3 Các lưu ý khác

- **Định dạng log** – Managed Instances chỉ hỗ trợ log format JSON. Hãy đảm bảo runtime tôn trọng environment variable `AWS_LAMBDA_LOG_FORMAT` và chỉ dùng định dạng JSON. Xem thêm [Configuring JSON and plain text log formats](03-10-02-01-monitoring-cloudwatchlogs-logformat.md).
- **Tài nguyên dùng chung** – Cẩn thận khi dùng tài nguyên dùng chung như thư mục `/tmp` với các invocation đồng thời. Hãy triển khai cơ chế khóa phù hợp để tránh race condition.

Để biết thêm về execution environment của Lambda Managed Instances, xem [Understanding the Lambda Managed Instances execution environment](03-15-02-06-lambda-managed-instances-execution-environment.md).

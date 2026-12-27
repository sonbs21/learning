# Using the Lambda Logs API

> Nguồn: **AWS Lambda Developer Guide — Using the Lambda Logs API**
> <https://docs.aws.amazon.com/lambda/latest/dg/runtimes-logs-api.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Subscribe để nhận log](#1-subscribe-để-nhận-log)
2. [Mức dùng bộ nhớ](#2-mức-dùng-bộ-nhớ)
3. [Protocol của đích](#3-protocol-của-đích)
4. [Cấu hình buffering](#4-cấu-hình-buffering)
5. [Ví dụ subscription](#5-ví-dụ-subscription)
6. [Code mẫu cho Logs API](#6-code-mẫu-cho-logs-api)
7. [Tham chiếu Logs API](#7-tham-chiếu-logs-api)
   - [7.1. Subscribe](#71-subscribe)
8. [Các log message](#8-các-log-message)
   - [8.1. Function log](#81-function-log)
   - [8.2. Extension log](#82-extension-log)
   - [8.3. Platform log](#83-platform-log)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

> **Quan trọng**
>
> Lambda Telemetry API thay thế Lambda Logs API. **Dù Logs API vẫn hoạt động đầy đủ, chúng tôi khuyến nghị từ nay chỉ dùng Telemetry API.** Bạn có thể cho extension subscribe một luồng telemetry bằng Telemetry API hoặc Logs API. Sau khi subscribe bằng một trong hai API này, mọi lần subscribe bằng API còn lại sẽ trả về lỗi.

> **Lambda Managed Instances không hỗ trợ Logs API**
>
> Lambda Managed Instances không hỗ trợ Logs API. Nếu bạn dùng các function Managed Instance, hãy dùng [Telemetry API](03-17-04-00-telemetry-api.md) thay thế. Telemetry API cung cấp khả năng nâng cao để thu thập và xử lý dữ liệu telemetry từ Lambda Event Function.

Lambda tự động thu thập runtime log và stream chúng tới Amazon CloudWatch. Luồng log này chứa log do code Event Function và extension tạo ra, và cả log do Lambda tạo ra như một phần của Event Function invocation.

[Lambda extension](03-17-03-runtimes-extensions-api.md) có thể dùng Lambda Runtime Logs API để subscribe các luồng log trực tiếp từ bên trong Lambda [execution environment](03-01-01-02-lambda-runtime-environment.md). Lambda stream log tới extension, và sau đó extension có thể xử lý, lọc và gửi log tới bất kỳ đích ưa dùng nào.

![Extensions API và Logs API kết nối Lambda với các external extension.](https://docs.aws.amazon.com/lambda/latest/dg/images/logs-api-concept-diagram.png)

Logs API cho phép extension subscribe ba luồng log khác nhau:

- Function log do Lambda Event Function tạo ra và ghi vào `stdout` hoặc `stderr`.
- Extension log do code extension tạo ra.
- Lambda platform log, ghi lại các sự kiện và lỗi liên quan tới invocation và extension.

> **Lưu ý**
>
> Lambda gửi mọi log tới CloudWatch, ngay cả khi một extension subscribe một hoặc nhiều luồng log.

**💡 Giải thích thêm**

Đây là API đời cũ. Viết extension mới thì dùng Telemetry API và bỏ qua trang này. Chỉ cần đọc khi bạn phải bảo trì một extension cũ.

| | Logs API (cũ) | Telemetry API (mới) |
| --- | --- | --- |
| Path | `/2020-08-15/logs` | `/2022-07-01/telemetry` |
| Dữ liệu | Log | Log, metric và trace |
| Lambda Managed Instances | Không hỗ trợ | Có hỗ trợ |

Vài JSON mẫu của AWS trên trang này sai cú pháp: response lỗi ở mục 7.1 thiếu dấu nháy mở, `platform.logsSubscription` thừa dấu phẩy, `platform.logsDropped` thiếu dấu hai chấm sau `"droppedBytes"`.

## 1. Subscribe để nhận log

**📘 Theo docs AWS**

Lambda extension có thể subscribe để nhận log bằng cách gửi một request subscribe tới Logs API.

Để subscribe nhận log, bạn cần extension identifier (`Lambda-Extension-Identifier`). Đầu tiên [đăng ký extension](03-17-03-runtimes-extensions-api.md) để nhận extension identifier. Sau đó subscribe Logs API trong lúc [khởi tạo](03-01-01-02-lambda-runtime-environment.md). Sau khi giai đoạn khởi tạo hoàn tất, Lambda không xử lý các request subscribe.

> **Lưu ý**
>
> Việc subscribe Logs API là idempotent. Các request subscribe trùng lặp không tạo ra các subscription trùng lặp.

## 2. Mức dùng bộ nhớ

**📘 Theo docs AWS**

Mức dùng bộ nhớ tăng tuyến tính khi số subscriber tăng. Các subscription tiêu thụ bộ nhớ vì mỗi subscription mở một vùng đệm mới để lưu log. Để giúp tối ưu mức dùng bộ nhớ, bạn có thể điều chỉnh [cấu hình buffering](#4-cấu-hình-buffering). Bộ nhớ vùng đệm được tính vào mức tiêu thụ bộ nhớ chung của execution environment.

## 3. Protocol của đích

**📘 Theo docs AWS**

Bạn có thể chọn một trong các protocol sau để nhận log:

1. **HTTP** (khuyến nghị) – Lambda gửi log tới một HTTP endpoint local (`http://sandbox.localdomain:${PORT}/${PATH}`) dưới dạng một mảng bản ghi ở định dạng JSON. Tham số `$PATH` là tùy chọn. Lưu ý rằng chỉ hỗ trợ HTTP, không hỗ trợ HTTPS. Bạn có thể chọn nhận log qua PUT hoặc POST.
2. **TCP** – Lambda gửi log tới một cổng TCP theo [định dạng Newline delimited JSON (NDJSON)](https://github.com/ndjson/ndjson-spec).

Chúng tôi khuyến nghị dùng HTTP thay vì TCP. Với TCP, nền tảng Lambda không thể xác nhận khi nào nó gửi log tới tầng ứng dụng. Do đó, bạn có thể mất log nếu extension bị crash. HTTP không có hạn chế này.

Chúng tôi cũng khuyến nghị thiết lập HTTP listener local hoặc cổng TCP trước khi subscribe để nhận log. Trong lúc thiết lập, lưu ý những điều sau:

- Lambda chỉ gửi log tới các đích nằm bên trong execution environment.
- Lambda retry việc gửi log (có backoff) nếu không có listener, hoặc nếu request POST hay PUT gặp lỗi. Nếu log subscriber bị crash, nó tiếp tục nhận log sau khi Lambda khởi động lại execution environment.
- Lambda dành riêng cổng 9001. Không có hạn chế hay khuyến nghị nào khác về số cổng.

## 4. Cấu hình buffering

**📘 Theo docs AWS**

Lambda có thể buffer log và gửi chúng tới subscriber. Bạn có thể cấu hình hành vi này trong request subscribe bằng cách chỉ định các field tùy chọn sau. Lưu ý rằng Lambda dùng giá trị mặc định cho mọi field bạn không chỉ định.

- **timeoutMs** – Thời gian tối đa (tính bằng mili giây) để buffer một batch. Mặc định: 1.000. Tối thiểu: 25. Tối đa: 30.000.
- **maxBytes** – Kích thước tối đa (tính bằng byte) của log được buffer trong bộ nhớ. Mặc định: 262.144. Tối thiểu: 262.144. Tối đa: 1.048.576.
- **maxItems** – Số sự kiện tối đa được buffer trong bộ nhớ. Mặc định: 10.000. Tối thiểu: 1.000. Tối đa: 10.000.

Khi cấu hình buffering, lưu ý các điểm sau:

- Lambda flush log nếu bất kỳ luồng đầu vào nào bị đóng, ví dụ, nếu runtime bị crash.
- Mỗi subscriber có thể chỉ định một cấu hình buffering khác nhau trong request subscribe của mình.
- Hãy cân nhắc kích thước vùng đệm bạn cần để đọc dữ liệu. Dự tính nhận các payload lớn tới `2*maxBytes+metadata`, trong đó `maxBytes` được cấu hình trong request subscribe. Ví dụ, Lambda thêm các byte metadata sau vào mỗi bản ghi:

```json
{
"time": "2020-08-20T12:31:32.123Z",
"type": "function",
"record": "Hello World"
}
```

- Nếu subscriber không xử lý đủ nhanh các log đi vào, Lambda có thể bỏ bớt log để giữ mức dùng bộ nhớ trong giới hạn. Để cho biết số bản ghi bị bỏ, Lambda gửi một log `platform.logsDropped`. Để biết thêm thông tin, xem [Lambda: Not all of my function's logs appear](03-18-04-troubleshooting-execution.md).

## 5. Ví dụ subscription

**📘 Theo docs AWS**

Ví dụ sau cho thấy một request subscribe platform log và function log.

```
PUT http://${AWS_LAMBDA_RUNTIME_API}/2020-08-15/logs HTTP/1.1
{ "schemaVersion": "2020-08-15",
  "types": [
      "platform",
      "function"
    ],
  "buffering": {
      "maxItems": 1000,
      "maxBytes": 262144,
      "timeoutMs": 100
    },
  "destination": {
    "protocol": "HTTP",
    "URI": "http://sandbox.localdomain:8080/lambda_logs"
  }
}
```

Nếu request thành công, subscriber nhận một response thành công HTTP 200.

```
HTTP/1.1 200 OK
"OK"
```

## 6. Code mẫu cho Logs API

**📘 Theo docs AWS**

Để xem code mẫu về cách gửi log tới một đích tùy chỉnh, xem [Using AWS Lambda extensions to send logs to custom destinations](https://aws.amazon.com/blogs/compute/using-aws-lambda-extensions-to-send-logs-to-custom-destinations/) trên AWS Compute Blog.

Để xem các ví dụ code Python và Go về cách phát triển một Lambda extension cơ bản và subscribe Logs API, xem [AWS Lambda Extensions](https://github.com/aws-samples/aws-lambda-extensions) trên GitHub repository AWS Samples. Để biết thêm về việc xây dựng Lambda extension, xem [Using the Lambda Extensions API to create extensions](03-17-03-runtimes-extensions-api.md).

## 7. Tham chiếu Logs API

**📘 Theo docs AWS**

Bạn có thể lấy endpoint của Logs API từ biến môi trường `AWS_LAMBDA_RUNTIME_API`. Để gửi một API request, dùng tiền tố `2020-08-15/` trước API path. Ví dụ:

```
http://${AWS_LAMBDA_RUNTIME_API}/2020-08-15/logs
```

Đặc tả OpenAPI của Logs API phiên bản **2020-08-15** có ở đây: [logs-api-request.zip](https://docs.aws.amazon.com/lambda/latest/dg/samples/logs-api-request.zip)

### 7.1. Subscribe

**📘 Theo docs AWS**

Để subscribe một hoặc nhiều luồng log có sẵn trong Lambda execution environment, extension gửi một request Subscribe API.

**Path** – `/logs`

**Method** – **PUT**

**Tham số body**

`destination` – Xem [Protocol của đích](#3-protocol-của-đích). Bắt buộc: có. Kiểu: string.

`buffering` – Xem [Cấu hình buffering](#4-cấu-hình-buffering). Bắt buộc: không. Kiểu: string.

`types` – Mảng các loại log cần nhận. Bắt buộc: có. Kiểu: mảng string. Giá trị hợp lệ: "platform", "function", "extension".

`schemaVersion` – Bắt buộc: không. Giá trị mặc định: "2020-08-15". Đặt là "2021-03-18" để extension nhận các message [`platform.runtimeDone`](#83-platform-log).

**Tham số response**

Các đặc tả OpenAPI của subscription response phiên bản **2020-08-15** có cho protocol HTTP và TCP:

- HTTP: [logs-api-http-response.zip](https://docs.aws.amazon.com/lambda/latest/dg/samples/logs-api-http-response.zip)
- TCP: [logs-api-tcp-response.zip](https://docs.aws.amazon.com/lambda/latest/dg/samples/logs-api-tcp-response.zip)

**Response code**

- 200 – Request hoàn tất thành công
- 202 – Request được chấp nhận. Response cho request subscribe khi test local.
- 4XX – Bad Request
- 500 – Lỗi service

Nếu request thành công, subscriber nhận một response thành công HTTP 200.

```
HTTP/1.1 200 OK
"OK"
```

Nếu request thất bại, subscriber nhận một response lỗi. Ví dụ:

```
HTTP/1.1 400 OK
{
    "errorType": "Logs.ValidationError",
    "errorMessage": URI port is not provided; types should not be empty"
}
```

## 8. Các log message

**📘 Theo docs AWS**

Logs API cho phép extension subscribe ba luồng log khác nhau:

- Function – Log do Lambda Event Function tạo ra và ghi vào `stdout` hoặc `stderr`.
- Extension – Log do code extension tạo ra.
- Platform – Log do nền tảng runtime tạo ra, ghi lại các sự kiện và lỗi liên quan tới invocation và extension.

### 8.1. Function log

**📘 Theo docs AWS**

Lambda Event Function và internal extension tạo function log và ghi chúng vào `stdout` hoặc `stderr`.

Ví dụ sau cho thấy định dạng của một message function log. `{ "time": "2020-08-20T12:31:32.123Z", "type": "function", "record": "ERROR encountered. Stack trace:\n\my-function (line 10)\n" }`

### 8.2. Extension log

**📘 Theo docs AWS**

Extension có thể tạo extension log. Định dạng log giống như function log.

### 8.3. Platform log

**📘 Theo docs AWS**

Lambda tạo log message cho các platform event như `platform.start`, `platform.end` và `platform.fault`.

Tùy chọn, bạn có thể subscribe phiên bản **2021-03-18** của schema Logs API, có thêm log message `platform.runtimeDone`.

#### Ví dụ các message platform log

Ví dụ sau cho thấy log platform start và platform end. Các log này cho biết thời điểm bắt đầu và kết thúc của invocation mà requestId chỉ định.

```
{     
    "time": "2020-08-20T12:31:32.123Z",
    "type": "platform.start",
    "record": {"requestId": "6f7f0961f83442118a7af6fe80b88d56"}   
}
{
    "time": "2020-08-20T12:31:32.123Z",
    "type": "platform.end",
    "record": {"requestId": "6f7f0961f83442118a7af6fe80b88d56"}   
}
```

Log message **platform.initRuntimeDone** cho thấy trạng thái của giai đoạn con `Runtime init`, là một phần của [giai đoạn vòng đời Init](03-01-01-02-lambda-runtime-environment.md). Khi `Runtime init` thành công, runtime gửi một runtime API request `/next` (với loại khởi tạo `on-demand` và `provisioned-concurrency`) hoặc `restore/next` (với loại khởi tạo `snap-start`). Ví dụ sau cho thấy một log message **platform.initRuntimeDone** thành công với loại khởi tạo `snap-start`.

```
{
  "time":"2022-07-17T18:41:57.083Z",
  "type":"platform.initRuntimeDone",
  "record":{
      "initializationType":"snap-start",
      "status":"success"
  }
}
```

Log message **platform.initReport** cho thấy giai đoạn `Init` kéo dài bao lâu và bạn bị tính phí bao nhiêu mili giây trong giai đoạn này. Khi loại khởi tạo là `provisioned-concurrency`, Lambda gửi message này trong lúc invocation. Khi loại khởi tạo là `snap-start`, Lambda gửi message này sau khi khôi phục snapshot. Ví dụ sau cho thấy một log message **platform.initReport** với loại khởi tạo `snap-start`.

```
{
  "time":"2022-07-17T18:41:57.083Z",
  "type":"platform.initReport",
  "record":{
      "initializationType":"snap-start",
      "metrics":{
          "durationMs":731.79,
          "billedDurationMs":732
          }
  }
}
```

Log platform report có các metric về invocation mà requestId chỉ định. Field `initDurationMs` chỉ có trong log nếu invocation có cold start. Nếu AWS X-Ray tracing đang hoạt động, log có thêm metadata X-Ray. Ví dụ sau cho thấy một log platform report của một invocation có cold start.

```
{     
    "time": "2020-08-20T12:31:32.123Z",
    "type": "platform.report",
    "record": {"requestId": "6f7f0961f83442118a7af6fe80b88d56",
        "metrics": {"durationMs": 101.51,
            "billedDurationMs": 300,
            "memorySizeMB": 512,
            "maxMemoryUsedMB": 33,
            "initDurationMs": 116.67
        }
    }
}
```

Log platform fault ghi lại các lỗi của runtime hoặc execution environment. Ví dụ sau cho thấy một message log platform fault.

```
{     
    "time": "2020-08-20T12:31:32.123Z",
    "type": "platform.fault",
    "record": "RequestId: d783b35e-a91d-4251-af17-035953428a2c Process exited before completing request"
}
```

> **Lưu ý**
>
> AWS đang triển khai các thay đổi cho Lambda service. Do các thay đổi này, bạn có thể thấy những khác biệt nhỏ về cấu trúc và nội dung của system log message và trace segment do các Lambda Event Function khác nhau trong AWS account phát ra.
>
> Một trong các output log bị ảnh hưởng bởi thay đổi này là field `"record"` của log platform fault. Các ví dụ sau minh họa field `"record"` ở định dạng cũ và mới. Kiểu fault log mới có message ngắn gọn hơn
>
> Các thay đổi này sẽ được triển khai trong những tuần tới, và mọi function ở mọi AWS Region, trừ các Region Trung Quốc và GovCloud, sẽ chuyển sang dùng log message và trace segment định dạng mới.

**Ví dụ record của log platform fault (kiểu cũ)**

```
"record":"RequestId: ...\tError: Runtime exited with error: exit status 255\nRuntime.ExitError"
```

**Ví dụ record của log platform fault (kiểu mới)**

```
"record":"RequestId: ... Status: error\tErrorType: Runtime.ExitError"
```

Lambda tạo một log platform extension khi một extension đăng ký với extensions API. Ví dụ sau cho thấy một message platform extension.

```
{     
    "time": "2020-08-20T12:31:32.123Z",
    "type": "platform.extension",
    "record": {"name": "Foo.bar",
        "state": "Ready",
        "events": ["INVOKE", "SHUTDOWN"]
     }
}
```

Lambda tạo một log platform logs subscription khi một extension subscribe logs API. Ví dụ sau cho thấy một message logs subscription.

```
{     
    "time": "2020-08-20T12:31:32.123Z",
    "type": "platform.logsSubscription",
    "record": {"name": "Foo.bar",
        "state": "Subscribed",
        "types": ["function", "platform"],
    }
}
```

Lambda tạo một log platform logs dropped khi một extension không xử lý được số log mà nó đang nhận. Ví dụ sau cho thấy một log message `platform.logsDropped`.

```
{     
    "time": "2020-08-20T12:31:32.123Z",
    "type": "platform.logsDropped",
    "record": {"reason": "Consumer seems to have fallen behind as it has not acknowledged receipt of logs.",
        "droppedRecords": 123,
        "droppedBytes" 12345
    }
}
```

Log message **platform.restoreStart** cho thấy thời điểm giai đoạn `Restore` bắt đầu (chỉ với loại khởi tạo `snap-start`). Ví dụ:

```
{ 
  "time":"2022-07-17T18:43:44.782Z", 
  "type":"platform.restoreStart", 
  "record":{} 
}
```

Log message **platform.restoreReport** cho thấy giai đoạn `Restore` kéo dài bao lâu và bạn bị tính phí bao nhiêu mili giây trong giai đoạn này (chỉ với loại khởi tạo `snap-start`). Ví dụ:

```
{
  "time":"2022-07-17T18:43:45.936Z",
  "type":"platform.restoreReport",
  "record":{
      "metrics":{
          "durationMs":70.87,
          "billedDurationMs":13
      }
  }
}
```

#### Các message `runtimeDone` của platform

Nếu bạn đặt schema version là "2021-03-18" trong request subscribe, Lambda gửi một message `platform.runtimeDone` sau khi Event Function invocation hoàn tất, thành công hoặc có lỗi. Extension có thể dùng message này để dừng mọi việc thu thập telemetry cho Event Function invocation này.

Đặc tả OpenAPI cho loại Log event trong schema version **2021-03-18** có ở đây: [schema-2021-03-18.zip](https://docs.aws.amazon.com/lambda/latest/dg/samples/schema-2021-03-18.zip)

Lambda tạo log message `platform.runtimeDone` khi runtime gửi một runtime API request `Next` hoặc `Error`. Log `platform.runtimeDone` báo cho bên dùng Logs API biết function invocation đã hoàn tất. Extension có thể dùng thông tin này để quyết định khi nào gửi toàn bộ telemetry đã thu thập trong invocation đó.

##### Ví dụ

Lambda gửi message `platform.runtimeDone` sau khi runtime gửi request NEXT khi function invocation hoàn tất. Các ví dụ sau cho thấy message cho từng giá trị trạng thái: success, failure và timeout.

**Ví dụ message success**

```
{
    "time": "2021-02-04T20:00:05.123Z",
    "type": "platform.runtimeDone",
    "record": {
       "requestId":"6f7f0961f83442118a7af6fe80b88",
       "status": "success"
    }
}
```

**Ví dụ message failure**

```
{
   "time": "2021-02-04T20:00:05.123Z",
   "type": "platform.runtimeDone",
   "record": {
      "requestId":"6f7f0961f83442118a7af6fe80b88",
      "status": "failure"
   }
}
```

**Ví dụ message timeout**

```
{
   "time": "2021-02-04T20:00:05.123Z",
   "type": "platform.runtimeDone",
   "record": {
      "requestId":"6f7f0961f83442118a7af6fe80b88",
      "status": "timeout"
  }
}
```

**Ví dụ message platform.restoreRuntimeDone (chỉ với loại khởi tạo `snap-start`)**

Log message **platform.restoreRuntimeDone** cho thấy giai đoạn `Restore` có thành công hay không. Lambda gửi message này khi runtime gửi một runtime API request `restore/next`. Có ba trạng thái có thể có: success, failure và timeout. Ví dụ sau cho thấy một log message **platform.restoreRuntimeDone** thành công.

```
{
  "time":"2022-07-17T18:43:45.936Z",
  "type":"platform.restoreRuntimeDone",
  "record":{
      "status":"success"
  }
}
```

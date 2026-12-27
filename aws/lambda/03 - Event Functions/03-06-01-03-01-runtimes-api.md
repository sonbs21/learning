# Using the Lambda runtime API

> Nguồn: **AWS Lambda Developer Guide — Using the Lambda runtime API**
> <https://docs.aws.amazon.com/lambda/latest/dg/runtimes-api.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Next invocation](#1-next-invocation)
2. [Invocation response](#2-invocation-response)
3. [Initialization error](#3-initialization-error)
4. [Invocation error](#4-invocation-error)
5. [After-Restore (chỉ áp dụng cho SnapStart)](#5-after-restore-chỉ-áp-dụng-cho-snapstart)
6. [Restore error (chỉ áp dụng cho SnapStart)](#6-restore-error-chỉ-áp-dụng-cho-snapstart)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

AWS Lambda cung cấp một HTTP API mà runtime của Lambda Event Function dùng để nhận invocation event từ Lambda và gửi dữ liệu response trở lại, bên trong [execution environment](03-05-00-lambda-runtimes.md) của Lambda. Bạn dùng API này khi tự build runtime, dù là [customer-managed runtime](03-06-00-runtimes-customer-managed.md) hay [bring your own language (BYOL)](03-06-01-03-00-runtimes-custom.md). Trang này chứa API reference của Lambda runtime API.

> **Lambda Managed Instances hỗ trợ request đồng thời**
>
> Lambda Managed Instances dùng cùng runtime API như các function dùng Lambda default capacity provider. Khác biệt chính là Managed Instances có thể nhận các request `/next` và `/response` đồng thời, tới giới hạn `AWS_LAMBDA_MAX_CONCURRENCY` đã cấu hình. Điều này cho phép xử lý nhiều invocation cùng lúc trong một execution environment. Để biết thêm về Managed Instances, xem [Understanding the Lambda Managed Instances execution environment](03-15-02-06-lambda-managed-instances-execution-environment.md).

![Sơ đồ kiến trúc của execution environment.](https://docs.aws.amazon.com/lambda/latest/dg/images/telemetry-api-concept-diagram.png)

Đặc tả OpenAPI của runtime API phiên bản **2018-06-01** có trong [runtime-api.zip](https://docs.aws.amazon.com/lambda/latest/dg/samples/runtime-api.zip).

Để tạo URL cho API request, runtime lấy API endpoint từ environment variable `AWS_LAMBDA_RUNTIME_API`, thêm phiên bản API, rồi thêm đường dẫn tài nguyên mong muốn.

**Ví dụ request**

```
curl "http://${AWS_LAMBDA_RUNTIME_API}/2018-06-01/runtime/invocation/next"
```

**💡 Giải thích thêm**

| Method và đường dẫn | Runtime gọi khi nào |
| --- | --- |
| `GET /runtime/invocation/next` | Sẵn sàng nhận event tiếp theo |
| `POST /runtime/invocation/{id}/response` | Handler chạy xong |
| `POST /runtime/invocation/{id}/error` | Handler bị lỗi |
| `POST /runtime/init/error` | Lỗi ngay lúc khởi tạo |
| `GET /runtime/restore/next` | SnapStart: sẵn sàng để chụp snapshot |
| `POST /runtime/restore/error` | SnapStart: lỗi khi khôi phục |

## 1. Next invocation

**📘 Theo docs AWS**

**Path** – `/runtime/invocation/next`

**Method** – **GET**

Runtime gửi message này tới Lambda để yêu cầu một invocation event. Response body chứa payload của invocation, là một JSON document có dữ liệu event từ trigger của function. Response header chứa dữ liệu bổ sung về invocation.

**Response header**

- `Lambda-Runtime-Aws-Request-Id` – Event đã kích hoạt function invocation. Event source cung cấp request ID, hoặc Lambda tự sinh khi tiếp nhận. Một request ID có thể dẫn đến nhiều lần thử invocation. Dùng nó trong đường dẫn URL khi gửi response hoặc lỗi.

  Ví dụ, `8476a536-e9f4-11e8-9739-2dfe598c3fcd`.

- `Lambda-Runtime-Deadline-Ms` – Thời điểm function hết thời gian (timeout), tính bằng mili giây Unix time.

  Ví dụ, `1542409706888`.

- `Lambda-Runtime-Invoked-Function-Arn` – ARN của Lambda function, version hoặc alias được chỉ định trong invocation.

  Ví dụ, `arn:aws:lambda:us-east-2:123456789012:function:custom-runtime`.

- `Lambda-Runtime-Trace-Id` – [AWS X-Ray tracing header](https://docs.aws.amazon.com/xray/latest/devguide/xray-concepts.html#xray-concepts-tracingheader).

  Ví dụ, `Root=1-5bef4de7-ad49b0e87f6ef6c87fc2e700;Parent=9a9197af755a6419;Sampled=1`.

- `Lambda-Runtime-Client-Context` – Với invocation từ AWS Mobile SDK, dữ liệu về ứng dụng client và thiết bị.
- `Lambda-Runtime-Cognito-Identity` – Với invocation từ AWS Mobile SDK, dữ liệu về Amazon Cognito identity provider.
- `Lambda-Runtime-Invocation-Id` – Định danh duy nhất cho lần thử invocation này.

Đừng đặt timeout cho request `GET` vì response có thể bị trễ. Trong khoảng từ khi Lambda bootstrap runtime tới khi runtime có event để trả về, process của runtime có thể bị đóng băng (frozen) trong vài giây.

*Request ID* (`Lambda-Runtime-Aws-Request-Id`) định danh một event duy nhất. Request ID do event source cung cấp hoặc do Lambda tự sinh khi tiếp nhận. Dùng request ID trong đường dẫn URL khi gửi response hoặc lỗi.

*Invocation ID* (`Lambda-Runtime-Invocation-Id`) đại diện cho một lần thử invocation duy nhất của một event. Một request ID có thể dẫn đến nhiều lần thử invocation, mỗi lần có một invocation ID riêng. Lambda dùng mỗi invocation ID đúng một lần và không bao giờ dùng lại. Hãy gửi lại giá trị này trong các lời gọi `/response` và `/error`. Header này là tùy chọn để tương thích ngược với các runtime hiện có: bỏ qua nó không bị từ chối. Lambda chỉ từ chối với `400 InvalidInvocationId` khi có header nhưng giá trị không khớp với invocation đang hoạt động.

Tracing header chứa trace ID, parent ID và quyết định lấy mẫu. Nếu request được lấy mẫu, nghĩa là Lambda hoặc một dịch vụ phía trước đã lấy mẫu request. Runtime nên đặt `_X_AMZN_TRACE_ID` bằng giá trị của header. X-Ray SDK đọc biến này để lấy các ID và xác định có trace request hay không.

**💡 Giải thích thêm**

**Request ID** đi theo event, **invocation ID** đi theo từng lần thử. Một event được thử tổng cộng 3 lần thì có 1 request ID và 3 invocation ID.

## 2. Invocation response

**📘 Theo docs AWS**

**Path** – `/runtime/invocation/AwsRequestId/response`

**Method** – **POST**

Sau khi function chạy xong, runtime gửi invocation response tới Lambda. Với synchronous invocation, Lambda gửi response tới client.

**Request header**

`Lambda-Runtime-Invocation-Id` – Gửi lại giá trị nhận từ `/next`. Lambda từ chối request với `400 InvalidInvocationId` nếu giá trị không khớp với invocation đang hoạt động.

**Ví dụ request thành công**

```
REQUEST_ID=156cb537-e2d4-11e8-9b34-d36013741fb9
INVOCATION_ID=<value from Lambda-Runtime-Invocation-Id response header>
curl "http://${AWS_LAMBDA_RUNTIME_API}/2018-06-01/runtime/invocation/$REQUEST_ID/response"  -d "SUCCESS" --header "Lambda-Runtime-Invocation-Id: $INVOCATION_ID"
```

## 3. Initialization error

**📘 Theo docs AWS**

Nếu function trả về lỗi hoặc runtime gặp lỗi trong lúc khởi tạo, runtime dùng method này để báo lỗi cho Lambda.

**Path** – `/runtime/init/error`

**Method** – **POST**

**Header**

`Lambda-Runtime-Function-Error-Type` – Loại lỗi runtime gặp phải. Header này là tùy chọn. Lambda chấp nhận bất kỳ giá trị chuỗi nào; chúng tôi khuyến nghị dùng định dạng `<Category.Reason>`, trong đó Category là `Runtime` hoặc `Function` và Reason bắt đầu bằng chữ hoa. Ví dụ:

- `Runtime.NoSuchHandler`
- `Runtime.APIKeyNotFound`
- `Runtime.ConfigInvalid`
- `Runtime.BeforeSnapshotError` (cho SnapStart)
- `Runtime.UnknownReason`

Các giá trị không khớp mẫu này được chuẩn hóa thành `Runtime.Unknown` hoặc `Function.Unknown`.

**Tham số body**

`ErrorRequest` – Thông tin về lỗi. Bắt buộc: không.

Trường này là một JSON object có cấu trúc sau:

```
{
      errorMessage: string (text description of the error),
      errorType: string,
      stackTrace: array of strings
}
```

Lưu ý rằng Lambda chấp nhận bất kỳ giá trị nào cho `errorType`.

Ví dụ sau cho thấy một thông báo lỗi của Lambda function, trong đó function không parse được dữ liệu event cung cấp trong invocation.

**Ví dụ lỗi function**

```
{
      "errorMessage" : "Error parsing event data.",
      "errorType" : "InvalidEventDataException",
      "stackTrace": [ ]
}
```

**Tham số response body**

- `StatusResponse` – Chuỗi. Thông tin trạng thái, gửi kèm response code 202.
- `ErrorResponse` – Thông tin lỗi bổ sung, gửi kèm các response code lỗi. ErrorResponse chứa loại lỗi và thông báo lỗi.

**Response code**

- 202 – Accepted
- 403 – Forbidden
- 500 – Lỗi container. Trạng thái không thể phục hồi. Runtime nên thoát ngay.

**Ví dụ request báo lỗi khởi tạo**

```
ERROR="{\"errorMessage\" : \"Failed to load function.\", \"errorType\" : \"InvalidFunctionException\"}"
curl "http://${AWS_LAMBDA_RUNTIME_API}/2018-06-01/runtime/init/error" -d "$ERROR" --header "Lambda-Runtime-Function-Error-Type: Unhandled"
```

## 4. Invocation error

**📘 Theo docs AWS**

Nếu function trả về lỗi hoặc runtime gặp lỗi, runtime dùng method này để báo lỗi cho Lambda.

**Path** – `/runtime/invocation/AwsRequestId/error`

**Method** – **POST**

**Header**

`Lambda-Runtime-Function-Error-Type` – Loại lỗi runtime gặp phải. Bắt buộc: không.

Header này là một giá trị chuỗi. Lambda chấp nhận bất kỳ chuỗi nào, nhưng chúng tôi khuyến nghị định dạng `<category.reason>`. Ví dụ:

- Runtime.NoSuchHandler
- Runtime.APIKeyNotFound
- Runtime.ConfigInvalid
- Runtime.UnknownReason

`Lambda-Runtime-Invocation-Id` – Gửi lại giá trị nhận từ `/next`. Lambda từ chối request với `400 InvalidInvocationId` nếu giá trị không khớp với invocation đang hoạt động.

**Tham số body**

`ErrorRequest` – Thông tin về lỗi. Bắt buộc: không.

Trường này là một JSON object có cấu trúc sau:

```
{
      errorMessage: string (text description of the error),
      errorType: string,
      stackTrace: array of strings
}
```

Lưu ý rằng Lambda chấp nhận bất kỳ giá trị nào cho `errorType`.

Ví dụ sau cho thấy một thông báo lỗi của Lambda function, trong đó function không parse được dữ liệu event cung cấp trong invocation.

**Ví dụ lỗi function**

```
{
      "errorMessage" : "Error parsing event data.",
      "errorType" : "InvalidEventDataException",
      "stackTrace": [ ]
}
```

**Tham số response body**

- `StatusResponse` – Chuỗi. Thông tin trạng thái, gửi kèm response code 202.
- `ErrorResponse` – Thông tin lỗi bổ sung, gửi kèm các response code lỗi. ErrorResponse chứa loại lỗi và thông báo lỗi.

**Response code**

- 202 – Accepted
- 400 – Bad Request
- 403 – Forbidden
- 500 – Lỗi container. Trạng thái không thể phục hồi. Runtime nên thoát ngay.

**Ví dụ request báo lỗi**

```
REQUEST_ID=156cb537-e2d4-11e8-9b34-d36013741fb9
ERROR="{\"errorMessage\" : \"Error parsing event data.\", \"errorType\" : \"InvalidEventDataException\"}"
curl "http://${AWS_LAMBDA_RUNTIME_API}/2018-06-01/runtime/invocation/$REQUEST_ID/error" -d "$ERROR" --header "Lambda-Runtime-Function-Error-Type: Unhandled"
```

## 5. After-Restore (chỉ áp dụng cho SnapStart)

**📘 Theo docs AWS**

**Path** – `/runtime/restore/next`

**Method** – **GET**

Sau khi các before-snapshot hook hoàn thành, runtime gọi `GET /runtime/restore/next`. Đây là một lời gọi chặn (blocking) kiểu iterator, tương tự `/runtime/invocation/next`, báo cho Lambda rằng runtime đã sẵn sàng để chụp snapshot execution environment. Request bị chặn cho tới khi Lambda khôi phục execution environment từ một snapshot, rồi trả về response HTTP 200 với body rỗng.

**Header**

Không cần header nào.

**Response code**

- 200 – Lambda đã khôi phục execution environment. Hãy chạy các after-restore hook. Response body rỗng.
- 403 – Forbidden. Runtime không ở trạng thái cho phép `/restore/next` (ví dụ, runtime đã gọi `/invocation/next` hoặc `/restore/next` rồi).
- 404 – SnapStart không được bật cho function này.
- 500 – Lỗi container. Execution environment ở trạng thái không thể phục hồi. Hãy thoát process của runtime.

**Cú pháp request**

```
GET /2018-06-01/runtime/restore/next HTTP/1.1
Host: ${AWS_LAMBDA_RUNTIME_API}
```

**Cú pháp response**

```
HTTP/1.1 200 OK
Content-Length: 0
```

> **Lưu ý**
>
> Đừng đặt socket timeout hay read timeout ở phía client cho request này (hoặc bất kỳ request Runtime API nào khác). Đây là lời gọi chặn kiểu iterator; Lambda đóng băng execution environment trong khi request đang mở. Request có thể mở trong suốt vòng đời của snapshot (có thể nhiều ngày, nhiều tuần hoặc lâu hơn) mà kết nối không bị dịch vụ Lambda coi là idle.

## 6. Restore error (chỉ áp dụng cho SnapStart)

**📘 Theo docs AWS**

Nếu một after-restore hook thất bại hoặc runtime gặp lỗi trong lúc khôi phục, runtime dùng method này để báo lỗi cho Lambda. Lambda cho invocation đang xử lý thất bại và hủy execution environment.

**Path** – `/runtime/restore/error`

**Method** – **POST**

**Header**

`Lambda-Runtime-Function-Error-Type` – Loại lỗi runtime gặp phải. Header này là tùy chọn. Lambda chấp nhận bất kỳ giá trị chuỗi nào; chúng tôi khuyến nghị dùng định dạng `<Category.Reason>`, trong đó Category là `Runtime` hoặc `Function` và Reason bắt đầu bằng chữ hoa (ví dụ, `Runtime.AfterRestoreError`). Các giá trị không khớp mẫu này được chuẩn hóa thành `Runtime.Unknown` hoặc `Function.Unknown`.

**Response code**

- 202 – Accepted. Response body là `{"status":"OK"}`. Runtime nên thoát process.
- 403 – Forbidden. Runtime không ở trạng thái cho phép `/restore/error` (ví dụ, `/restore/next` chưa được gọi).
- 404 – SnapStart không được bật cho function này.
- 500 – Lỗi container. Execution environment ở trạng thái không thể phục hồi. Hãy thoát process của runtime.

**Cú pháp request**

```
POST /2018-06-01/runtime/restore/error HTTP/1.1
Host: ${AWS_LAMBDA_RUNTIME_API}
Lambda-Runtime-Function-Error-Type: Runtime.AfterRestoreError
```

**Cú pháp response**

```
HTTP/1.1 202 Accepted
Content-Type: application/json

{"status":"OK"}
```

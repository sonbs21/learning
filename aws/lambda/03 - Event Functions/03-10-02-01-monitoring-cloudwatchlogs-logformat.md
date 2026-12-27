# Configuring JSON and plain text log formats

> Nguồn: **AWS Lambda Developer Guide — Configuring JSON and plain text log formats**
> <https://docs.aws.amazon.com/lambda/latest/dg/monitoring-cloudwatchlogs-logformat.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Các runtime và cách ghi log được hỗ trợ](#1-các-runtime-và-cách-ghi-log-được-hỗ-trợ)
2. [Định dạng log mặc định](#2-định-dạng-log-mặc-định)
3. [Định dạng JSON cho system log](#3-định-dạng-json-cho-system-log)
4. [Định dạng JSON cho application log](#4-định-dạng-json-cho-application-log)
5. [Đặt log format cho Event Function](#5-đặt-log-format-cho-event-function)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Thu log dưới dạng các cặp key-value JSON giúp dễ tìm kiếm và lọc hơn khi debug Event Function. Với log định dạng JSON, bạn cũng có thể thêm tag và thông tin ngữ cảnh vào log. Điều này giúp bạn phân tích tự động lượng lớn dữ liệu log. Trừ khi quy trình phát triển của bạn dựa vào công cụ có sẵn đọc Lambda log dạng plain text, chúng tôi khuyến nghị chọn JSON làm log format.

**Lambda Managed Instances**

Lambda Managed Instances chỉ hỗ trợ log format JSON. Khi bạn tạo một Managed Instances function, Lambda tự động cấu hình log format là JSON và bạn không thể đổi sang plain text. Để biết thêm về Managed Instances, xem [Lambda Managed Instances](03-15-00-lambda-managed-instances.md).

Với mọi Lambda managed runtime, bạn có thể chọn system log của Event Function được gửi tới CloudWatch Logs dạng plain text không cấu trúc hay dạng JSON. System log là log do Lambda sinh ra, đôi khi còn gọi là platform event log.

Với các [runtime được hỗ trợ](#1-các-runtime-và-cách-ghi-log-được-hỗ-trợ), khi bạn dùng một trong các cách ghi log tích hợp sẵn được hỗ trợ, Lambda cũng có thể xuất application log của Event Function (log do code Event Function sinh ra) dạng JSON có cấu trúc. Khi bạn cấu hình log format của Event Function cho các runtime này, cấu hình bạn chọn áp dụng cho cả system log lẫn application log.

Với các runtime được hỗ trợ, nếu Event Function dùng thư viện hoặc cách ghi log được hỗ trợ, bạn không cần sửa code hiện có để Lambda thu log dạng JSON có cấu trúc.

> **Lưu ý**
>
> Dùng log format JSON sẽ thêm metadata và mã hóa log message thành object JSON chứa một chuỗi cặp key-value. Vì vậy, kích thước log message của Event Function có thể tăng.

## 1. Các runtime và cách ghi log được hỗ trợ

**📘 Theo docs AWS**

Lambda hiện hỗ trợ tùy chọn xuất application log có cấu trúc JSON cho các runtime sau.

| Ngôn ngữ | Phiên bản được hỗ trợ |
| --- | --- |
| Java | Mọi Java runtime trừ Java 8 trên Amazon Linux 1 |
| .NET | .NET 8 trở lên |
| Node.js | Node.js 16 trở lên |
| Python | Python 3.8 trở lên |
| Ruby | Ruby 4.0 trở lên |
| Rust | n/a |

Để Lambda gửi application log của Event Function tới CloudWatch dạng JSON có cấu trúc, Event Function phải dùng các công cụ logging tích hợp sẵn sau để xuất log:

- **Java**: Logger `LambdaLogger` hoặc Log4j2. Xem thêm [Log and monitor Java Lambda Event Functions](03-04-05-08-java-logging.md).
- **.NET**: Instance `ILambdaLogger` trên context object. Xem thêm [Log and monitor C# Lambda Event Functions](https://docs.aws.amazon.com/lambda/latest/dg/csharp-logging.html).
- **Node.js** - Các method console `console.trace`, `console.debug`, `console.log`, `console.info`, `console.error` và `console.warn`. Xem thêm [Log and monitor Node.js Lambda Event Functions](https://docs.aws.amazon.com/lambda/latest/dg/nodejs-logging.html).
- **Python**: Thư viện chuẩn `logging` của Python. Xem thêm [Log and monitor Python Lambda Event Functions](https://docs.aws.amazon.com/lambda/latest/dg/python-logging.html).
- **Ruby**: Thư viện chuẩn `Logger` của Ruby. Xem thêm [Log and monitor Ruby Lambda Event Functions](https://docs.aws.amazon.com/lambda/latest/dg/ruby-logging.html).
- **Rust**: Crate `tracing`. Xem thêm [Log and monitor Rust Lambda Event Functions](https://docs.aws.amazon.com/lambda/latest/dg/rust-logging.html).

Với các Lambda managed runtime khác, Lambda hiện chỉ hỗ trợ sẵn việc thu system log dạng JSON có cấu trúc. Tuy nhiên, bạn vẫn có thể thu application log dạng JSON có cấu trúc trong bất kỳ runtime nào bằng các công cụ logging như Powertools for AWS Lambda, vốn xuất log dạng JSON.

## 2. Định dạng log mặc định

**📘 Theo docs AWS**

Hiện tại, log format mặc định cho mọi Lambda runtime là plain text. Với Lambda Managed Instances, log format luôn là JSON và không đổi được.

Nếu bạn đã dùng các thư viện logging như Powertools for AWS Lambda để sinh log của Event Function dạng JSON có cấu trúc, bạn không cần sửa code khi chọn log format JSON. Lambda không mã hóa hai lần log đã ở dạng JSON, nên application log của Event Function vẫn được thu như trước.

## 3. Định dạng JSON cho system log

**📘 Theo docs AWS**

Khi bạn cấu hình log format của Event Function là JSON, mỗi mục system log (platform event) được thu thành một object JSON chứa các cặp key-value với các key sau:

- `"time"` - thời điểm log message được sinh ra
- `"type"` - loại event đang được ghi log
- `"record"` - nội dung log

Định dạng của giá trị `"record"` khác nhau tùy loại event đang được ghi log. Xem thêm [Telemetry API `Event` object types](03-17-04-02-telemetry-schema-reference.md). Để biết thêm về log level gán cho các system log event, xem [System log level event mapping](03-10-02-02-monitoring-cloudwatchlogs-log-level.md).

Để so sánh, hai ví dụ sau cho thấy cùng một log ở dạng plain text và dạng JSON có cấu trúc. Lưu ý trong hầu hết trường hợp, system log event chứa nhiều thông tin hơn khi xuất dạng JSON so với khi xuất dạng plain text.

**Ví dụ plain text:**

```
2024-03-13 18:56:24.046000 fbe8c1   INIT_START  Runtime Version: python:3.12.v18  Runtime Version ARN: arn:aws:lambda:eu-west-1::runtime:edb5a058bfa782cb9cedc6d534ac8b8c193bc28e9a9879d9f5ebaaf619cd0fc0
```

**Ví dụ JSON có cấu trúc:**

```JSON
{
  "time": "2024-03-13T18:56:24.046Z",
  "type": "platform.initStart",
  "record": {
    "initializationType": "on-demand",
    "phase": "init",
    "runtimeVersion": "python:3.12.v18",
    "runtimeVersionArn": "arn:aws:lambda:eu-west-1::runtime:edb5a058bfa782cb9cedc6d534ac8b8c193bc28e9a9879d9f5ebaaf619cd0fc0"
  }
}
```

> **Lưu ý**
>
> [Accessing real-time telemetry data for extensions using the Telemetry API](03-17-04-00-telemetry-api.md) luôn phát các platform event như `START` và `REPORT` ở dạng JSON. Cấu hình định dạng system log mà Lambda gửi tới CloudWatch không ảnh hưởng tới hành vi của Lambda Telemetry API.

## 4. Định dạng JSON cho application log

**📘 Theo docs AWS**

Khi bạn cấu hình log format của Event Function là JSON, application log ghi bằng các thư viện và cách ghi log được hỗ trợ được thu thành một object JSON chứa các cặp key-value với các key sau.

- `"timestamp"` - thời điểm log message được sinh ra
- `"level"` - log level gán cho message
- `"message"` - nội dung log message
- `"requestId"` (Python, .NET và Node.js) hoặc `"AWSrequestId"` (Java) - request ID duy nhất của Event Function invocation

Tùy runtime và cách ghi log mà function dùng, object JSON này cũng có thể chứa thêm các cặp key khác. Ví dụ, trong Node.js, nếu function dùng các method `console` để ghi log error object với nhiều argument, object JSON chứa thêm các cặp key-value với key `errorMessage`, `errorType` và `stackTrace`. Để biết thêm về log định dạng JSON trong các Lambda runtime khác nhau, xem [Log and monitor Python Lambda Event Functions](https://docs.aws.amazon.com/lambda/latest/dg/python-logging.html), [Log and monitor Node.js Lambda Event Functions](https://docs.aws.amazon.com/lambda/latest/dg/nodejs-logging.html) và [Log and monitor Java Lambda Event Functions](03-04-05-08-java-logging.md).

> **Lưu ý**
>
> Key mà Lambda dùng cho giá trị timestamp khác nhau giữa system log và application log. Với system log, Lambda dùng key `"time"` để nhất quán với Telemetry API. Với application log, Lambda theo quy ước của các runtime được hỗ trợ và dùng `"timestamp"`.

Để so sánh, hai ví dụ sau cho thấy cùng một log ở dạng plain text và dạng JSON có cấu trúc.

**Ví dụ plain text:**

```
2024-10-27T19:17:45.586Z 79b4f56e-95b1-4643-9700-2807f4e68189 INFO some log message
```

**Ví dụ JSON có cấu trúc:**

```JSON
{
    "timestamp":"2024-10-27T19:17:45.586Z",
    "level":"INFO",
    "message":"some log message",
    "requestId":"79b4f56e-95b1-4643-9700-2807f4e68189"
}
```

**💡 Giải thích thêm**

| | System log | Application log |
| --- | --- | --- |
| Ai sinh ra | Lambda | Code của bạn |
| Key thời gian | `"time"` | `"timestamp"` |
| Key request ID với Java | Không nêu | `"AWSrequestId"`, không phải `"requestId"` |

Ví dụ JSON ở trên dùng key `"requestId"`, tức không phải log của Java.

## 5. Đặt log format cho Event Function

**📘 Theo docs AWS**

Để cấu hình log format cho Event Function, bạn có thể dùng Lambda console hoặc AWS Command Line Interface (AWS CLI). Bạn cũng có thể cấu hình log format của Event Function bằng các lệnh Lambda API [CreateFunction](https://docs.aws.amazon.com/lambda/latest/api/API_CreateFunction.html) và [UpdateFunctionConfiguration](https://docs.aws.amazon.com/lambda/latest/api/API_UpdateFunctionConfiguration.html), tài nguyên [AWS::Serverless::Function](https://docs.aws.amazon.com/serverless-application-model/latest/developerguide/sam-resource-function.html) của AWS Serverless Application Model (AWS SAM), và tài nguyên [AWS::Lambda::Function](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/aws-resource-lambda-function.html) của CloudFormation.

Đổi log format của Event Function không ảnh hưởng tới log đã lưu trong CloudWatch Logs. Chỉ log mới dùng định dạng đã cập nhật.

Nếu bạn đổi log format của Event Function sang JSON mà không đặt log level, Lambda tự động đặt application log level và system log level của Event Function là INFO. Nghĩa là Lambda chỉ gửi log ở mức INFO trở xuống tới CloudWatch Logs. Để biết thêm về việc lọc theo log level của application log và system log, xem [Log-level filtering](03-10-02-02-monitoring-cloudwatchlogs-log-level.md)

> **Lưu ý**
>
> Với Python runtime, khi log format của Event Function là plain text, thiết lập log level mặc định là WARN. Nghĩa là Lambda chỉ gửi log ở mức WARN trở xuống tới CloudWatch Logs. Đổi log format của Event Function sang JSON sẽ thay đổi hành vi mặc định này. Để biết thêm về logging trong Python, xem [Log and monitor Python Lambda Event Functions](https://docs.aws.amazon.com/lambda/latest/dg/python-logging.html).

Với các Node.js function phát log theo embedded metric format (EMF), đổi log format của Event Function sang JSON có thể khiến CloudWatch không nhận ra metric của bạn.

> **Quan trọng**
>
> Nếu Event Function dùng Powertools for AWS Lambda (TypeScript) hoặc các thư viện client EMF mã nguồn mở để phát log EMF, hãy cập nhật thư viện [Powertools](https://github.com/aws-powertools/powertools-lambda-typescript) và [EMF](https://www.npmjs.com/package/aws-embedded-metrics) lên phiên bản mới nhất để bảo đảm CloudWatch tiếp tục phân tích log của bạn đúng cách. Nếu chuyển sang log format JSON, chúng tôi cũng khuyến nghị bạn test để bảo đảm tương thích với các embedded metric của Event Function. Để biết thêm về các node.js function phát log EMF, xem [Using embedded metric format (EMF) client libraries with structured JSON logs](https://docs.aws.amazon.com/lambda/latest/dg/nodejs-logging.html#nodejs-logging-advanced-emf).

**Để cấu hình log format của Event Function (console)**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn một Event Function
3. Trên trang cấu hình Event Function, chọn **Monitoring and operations tools**.
4. Trong khung **Logging configuration**, chọn **Edit**.
5. Trong **Log content**, ở **Log format** chọn **Text** hoặc **JSON**.
6. Chọn **Save**.

**Để đổi log format của function có sẵn (AWS CLI)**

- Để đổi log format của một function có sẵn, dùng lệnh [update-function-configuration](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/update-function-configuration.html). Đặt tùy chọn `LogFormat` trong `LoggingConfig` là `JSON` hoặc `Text`.

```
aws lambda update-function-configuration \
  --function-name myFunction \
  --logging-config LogFormat=JSON
```

**Để đặt log format khi tạo function (AWS CLI)**

- Để cấu hình log format khi tạo function mới, dùng tùy chọn `--logging-config` trong lệnh [create-function](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/create-function.html). Đặt `LogFormat` là `JSON` hoặc `Text`. Lệnh ví dụ sau tạo một Node.js function xuất log dạng JSON có cấu trúc.

  Nếu bạn không chỉ định log format khi tạo function, Lambda dùng log format mặc định của phiên bản runtime bạn chọn. Để biết thông tin về định dạng logging mặc định, xem [Định dạng log mặc định](#2-định-dạng-log-mặc-định).

```
aws lambda create-function \
  --function-name myFunction \
  --runtime nodejs24.x \
  --handler index.handler \
  --zip-file fileb://function.zip \
  --role arn:aws:iam::123456789012:role/LambdaRole \
  --logging-config LogFormat=JSON
```

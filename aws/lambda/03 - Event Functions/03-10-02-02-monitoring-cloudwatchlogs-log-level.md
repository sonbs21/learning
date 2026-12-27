# Log-level filtering

> Nguồn: **AWS Lambda Developer Guide — Log-level filtering**
> <https://docs.aws.amazon.com/lambda/latest/dg/monitoring-cloudwatchlogs-log-level.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Cấu hình lọc theo log level](#1-cấu-hình-lọc-theo-log-level)
2. [Ánh xạ system log event với log level](#2-ánh-xạ-system-log-event-với-log-level)
3. [Lọc application log theo level với custom runtime](#3-lọc-application-log-theo-level-với-custom-runtime)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Lambda có thể lọc log của Event Function để chỉ log ở một mức chi tiết nhất định trở xuống được gửi tới CloudWatch Logs. Bạn có thể cấu hình lọc theo log level riêng cho system log (log do Lambda sinh ra) và application log (log do code Event Function sinh ra) của Event Function.

Với [các runtime và cách ghi log được hỗ trợ](03-10-02-01-monitoring-cloudwatchlogs-logformat.md), bạn không cần sửa code Event Function để Lambda lọc application log của Event Function.

Với mọi runtime và cách ghi log khác, code Event Function phải xuất log event ra `stdout` hoặc `stderr` dưới dạng object JSON chứa một cặp key-value có key `"level"`. Ví dụ, Lambda hiểu output sau ra `stdout` là log mức DEBUG.

```python
print('{"level": "debug", "msg": "my debug log", "timestamp": "2024-11-02T16:51:31.587199Z"}')
```

Nếu field giá trị `"level"` không hợp lệ hoặc bị thiếu, Lambda gán level INFO cho log đó. Để Lambda dùng field timestamp, bạn phải chỉ định thời gian theo định dạng timestamp [RFC 3339](https://www.ietf.org/rfc/rfc3339.txt) hợp lệ. Nếu bạn không cung cấp timestamp hợp lệ, Lambda gán level INFO cho log và thêm timestamp giúp bạn.

Khi đặt tên key timestamp, hãy theo quy ước của runtime bạn đang dùng. Lambda hỗ trợ hầu hết các quy ước đặt tên phổ biến mà các managed runtime dùng.

> **Lưu ý**
>
> Để lọc theo log level, Event Function phải được cấu hình dùng log format JSON. Log format mặc định cho mọi Lambda managed runtime hiện là plain text. Để biết cách cấu hình log format của Event Function là JSON, xem [Setting your Event Function's log format](03-10-02-01-monitoring-cloudwatchlogs-logformat.md).

Với application log (log do code function sinh ra), bạn có thể chọn giữa các log level sau.

| Log level | Cách dùng thông thường |
| --- | --- |
| TRACE (chi tiết nhất) | Thông tin chi tiết nhất, dùng để lần theo đường chạy của code |
| DEBUG | Thông tin chi tiết để debug hệ thống |
| INFO | Message ghi lại hoạt động bình thường của function |
| WARN | Message về lỗi tiềm ẩn, có thể dẫn tới hành vi bất ngờ nếu không xử lý |
| ERROR | Message về các vấn đề khiến code không hoạt động như mong đợi |
| FATAL (ít chi tiết nhất) | Message về lỗi nghiêm trọng khiến ứng dụng ngừng hoạt động |

Khi bạn chọn một log level, Lambda gửi log ở level đó trở xuống tới CloudWatch Logs. Ví dụ, nếu bạn đặt application log level của Event Function là WARN, Lambda không gửi log ở mức INFO và DEBUG. Application log level mặc định cho việc lọc log là INFO.

Khi Lambda lọc application log của Event Function, log message không có level được gán log level INFO.

Với system log (log do dịch vụ Lambda sinh ra), bạn có thể chọn giữa các log level sau.

| Log level | Cách dùng |
| --- | --- |
| DEBUG (chi tiết nhất) | Thông tin chi tiết để debug hệ thống |
| INFO | Message ghi lại hoạt động bình thường của function |
| WARN (ít chi tiết nhất) | Message về lỗi tiềm ẩn, có thể dẫn tới hành vi bất ngờ nếu không xử lý |

Khi bạn chọn một log level, Lambda gửi log ở level đó trở xuống. Ví dụ, nếu bạn đặt system log level của Event Function là INFO, Lambda không gửi log ở mức DEBUG.

Mặc định, Lambda đặt system log level là INFO. Với thiết lập này, Lambda tự động gửi các log message `"start"` và `"report"` tới CloudWatch. Để nhận system log chi tiết hơn hoặc ít chi tiết hơn, đổi log level thành DEBUG hoặc WARN. Để xem danh sách log level mà Lambda ánh xạ cho các system log event khác nhau, xem [Ánh xạ system log event với log level](#2-ánh-xạ-system-log-event-với-log-level).

**💡 Giải thích thêm**

"Trở xuống" ở đây tính theo độ chi tiết, tức đi xuống trong bảng trên, không phải theo độ nghiêm trọng:

| Đặt application log level là | Được gửi | Bị lọc bỏ |
| --- | --- | --- |
| DEBUG | DEBUG, INFO, WARN, ERROR, FATAL | TRACE |
| INFO (mặc định) | INFO, WARN, ERROR, FATAL | TRACE, DEBUG |
| WARN | WARN, ERROR, FATAL | TRACE, DEBUG, INFO |

## 1. Cấu hình lọc theo log level

**📘 Theo docs AWS**

Để cấu hình lọc theo log level cho application log và system log của Event Function, bạn có thể dùng Lambda console hoặc AWS Command Line Interface (AWS CLI). Bạn cũng có thể cấu hình log level của Event Function bằng các lệnh Lambda API [CreateFunction](https://docs.aws.amazon.com/lambda/latest/api/API_CreateFunction.html) và [UpdateFunctionConfiguration](https://docs.aws.amazon.com/lambda/latest/api/API_UpdateFunctionConfiguration.html), tài nguyên [AWS::Serverless::Function](https://docs.aws.amazon.com/serverless-application-model/latest/developerguide/sam-resource-function.html) của AWS Serverless Application Model (AWS SAM), và tài nguyên [AWS::Lambda::Function](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/aws-resource-lambda-function.html) của CloudFormation.

Lưu ý nếu bạn đặt log level của Event Function trong code, thiết lập này được ưu tiên hơn mọi thiết lập log level khác bạn cấu hình. Ví dụ, nếu bạn dùng method `setLevel()` của `logging` trong Python để đặt logging level của Event Function là INFO, thiết lập này được ưu tiên hơn thiết lập WARN mà bạn cấu hình bằng Lambda console.

**Để cấu hình application log level hoặc system log level của Event Function có sẵn (console)**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn một Event Function.
3. Trên trang cấu hình Event Function, chọn **Monitoring and operations tools**.
4. Trong khung **Logging configuration**, chọn **Edit**.
5. Trong **Log content**, ở **Log format** bảo đảm **JSON** được chọn.
6. Dùng các radio button, chọn **Application log level** và **System log level** mong muốn cho Event Function.
7. Chọn **Save**.

**Để cấu hình application log level hoặc system log level của function có sẵn (AWS CLI)**

- Để đổi application log level hoặc system log level của một function có sẵn, dùng lệnh [update-function-configuration](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/update-function-configuration.html). Dùng `--logging-config` để đặt `SystemLogLevel` là một trong `DEBUG`, `INFO` hoặc `WARN`. Đặt `ApplicationLogLevel` là một trong `DEBUG`, `INFO`, `WARN`, `ERROR` hoặc `FATAL`.

```
aws lambda update-function-configuration \
  --function-name myFunction \
  --logging-config LogFormat=JSON,ApplicationLogLevel=ERROR,SystemLogLevel=WARN
```

**Để cấu hình lọc theo log level khi tạo function**

- Để cấu hình lọc theo log level khi tạo function mới, dùng `--logging-config` để đặt key `SystemLogLevel` và `ApplicationLogLevel` trong lệnh [create-function](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/create-function.html). Đặt `SystemLogLevel` là một trong `DEBUG`, `INFO` hoặc `WARN`. Đặt `ApplicationLogLevel` là một trong `DEBUG`, `INFO`, `WARN`, `ERROR` hoặc `FATAL`.

```
aws lambda create-function \
  --function-name myFunction \
  --runtime nodejs24.x \
  --handler index.handler \
  --zip-file fileb://function.zip \
  --role arn:aws:iam::123456789012:role/LambdaRole \
  --logging-config LogFormat=JSON,ApplicationLogLevel=ERROR,SystemLogLevel=WARN
```

## 2. Ánh xạ system log event với log level

**📘 Theo docs AWS**

Với các log event cấp hệ thống do Lambda sinh ra, bảng sau định nghĩa log level gán cho từng event. Để biết thêm về các event liệt kê trong bảng, xem [Lambda Telemetry API `Event` schema reference](03-17-04-02-telemetry-schema-reference.md)

| Tên event | Điều kiện | Log level được gán |
| --- | --- | --- |
| initStart | runtimeVersion có giá trị | INFO |
| initStart | runtimeVersion không có giá trị | DEBUG |
| initRuntimeDone | status=success | DEBUG |
| initRuntimeDone | status!=success | WARN |
| initReport | initializationType!=on-demand | INFO |
| initReport | initializationType=on-demand | DEBUG |
| initReport | status!=success | WARN |
| restoreStart | runtimeVersion có giá trị | INFO |
| restoreStart | runtimeVersion không có giá trị | DEBUG |
| restoreRuntimeDone | status=success | DEBUG |
| restoreRuntimeDone | status!=success | WARN |
| restoreReport | status=success | INFO |
| restoreReport | status!=success | WARN |
| start | - | INFO |
| runtimeDone | status=success | DEBUG |
| runtimeDone | status!=success | WARN |
| report | status=success | INFO |
| report | status!=success | WARN |
| extension | state=success | INFO |
| extension | state!=success | WARN |
| logSubscription | - | INFO |
| telemetrySubscription | - | INFO |
| logsDropped | - | WARN |

> **Lưu ý**
>
> [Accessing real-time telemetry data for extensions using the Telemetry API](03-17-04-00-telemetry-api.md) luôn phát trọn bộ platform event. Cấu hình level của system log mà Lambda gửi tới CloudWatch không ảnh hưởng tới hành vi của Lambda Telemetry API.

## 3. Lọc application log theo level với custom runtime

**📘 Theo docs AWS**

Khi bạn cấu hình lọc application log theo level cho Event Function, ở phía sau Lambda đặt application log level trong runtime bằng biến môi trường `AWS_LAMBDA_LOG_LEVEL`. Lambda cũng đặt log format của Event Function bằng biến môi trường `AWS_LAMBDA_LOG_FORMAT`. Bạn có thể dùng các biến này để tích hợp Lambda advanced logging controls vào một [custom runtime](03-06-01-03-00-runtimes-custom.md).

Để có thể cấu hình thiết lập logging cho một Event Function dùng custom runtime bằng Lambda console, AWS CLI và Lambda API, hãy cấu hình custom runtime kiểm tra giá trị của các biến môi trường này. Sau đó bạn có thể cấu hình các logger của runtime theo log format và log level bạn chọn.

# Viewing CloudWatch logs for Lambda Event Functions

> Nguồn: **AWS Lambda Developer Guide — Viewing CloudWatch logs for Lambda Event Functions**
> <https://docs.aws.amazon.com/lambda/latest/dg/monitoring-cloudwatchlogs-view.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

> **Ghi chú:** Bảng "Useful Insights queries" ở trang gốc đặt query trong ô bảng. Bản dịch tách mỗi query thành một khối code riêng để đọc và copy được; nội dung query giữ nguyên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Stream log của Event Function bằng CloudWatch Logs Live Tail](#1-stream-log-của-event-function-bằng-cloudwatch-logs-live-tail)
2. [Xem log của Event Function bằng console](#2-xem-log-của-event-function-bằng-console)
3. [Xem log bằng AWS CLI](#3-xem-log-bằng-aws-cli)
4. [Phân tích log và structured logging](#4-phân-tích-log-và-structured-logging)
5. [Trực quan hóa log và dashboard](#5-trực-quan-hóa-log-và-dashboard)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể xem Amazon CloudWatch log của Lambda Event Function bằng Lambda console, CloudWatch console hoặc AWS Command Line Interface (AWS CLI). Làm theo hướng dẫn trong các phần sau để xem log của Event Function.

## 1. Stream log của Event Function bằng CloudWatch Logs Live Tail

**📘 Theo docs AWS**

Amazon CloudWatch Logs Live Tail giúp bạn xử lý sự cố Event Function nhanh chóng bằng cách hiển thị danh sách các log event mới dạng stream ngay trong Lambda console. Bạn có thể xem và lọc log thu từ Lambda Event Function theo thời gian thực, giúp phát hiện và giải quyết vấn đề nhanh chóng.

> **Lưu ý**
>
> Phiên Live Tail tính phí theo thời gian dùng phiên, tính theo phút. Để biết thêm về giá, xem [Amazon CloudWatch Pricing](https://aws.amazon.com/cloudwatch/pricing/).

### 1.1 So sánh Live Tail và --log-type Tail

**📘 Theo docs AWS**

Có vài khác biệt giữa CloudWatch Logs Live Tail và tùy chọn [LogType: Tail](https://docs.aws.amazon.com/lambda/latest/api/API_Invoke.html#lambda-Invoke-request-LogType) trong Lambda API (`--log-type Tail` trong AWS CLI):

- `--log-type Tail` chỉ trả về 4 KB đầu tiên của log invocation. Live Tail không có giới hạn này, và có thể nhận tối đa 500 log event mỗi giây.
- `--log-type Tail` thu và gửi log kèm response, có thể ảnh hưởng tới độ trễ phản hồi của Event Function. Live Tail không ảnh hưởng tới độ trễ phản hồi của Event Function.
- `--log-type Tail` chỉ hỗ trợ synchronous invocation. Live Tail dùng được cho cả synchronous invocation lẫn asynchronous invocation.

> **Lưu ý**
>
> [Lambda Managed Instances](03-15-00-lambda-managed-instances.md) không hỗ trợ tùy chọn `--log-type Tail`. Dùng CloudWatch Logs Live Tail hoặc query trực tiếp CloudWatch Logs để xem log của Managed Instances function.

### 1.2 Permission

**📘 Theo docs AWS**

Cần các permission sau để bắt đầu và dừng phiên CloudWatch Logs Live Tail:

- `logs:DescribeLogGroups`
- `logs:StartLiveTail`
- `logs:StopLiveTail`

### 1.3 Bắt đầu một phiên Live Tail trong Lambda console

**📘 Theo docs AWS**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn tên Event Function.
3. Chọn tab **Test**.
4. Trong khung **Test event**, chọn **CloudWatch Logs Live Tail**.
5. Ở **Select log groups**, log group của Event Function được chọn mặc định. Bạn có thể chọn tối đa năm log group cùng lúc.
6. (Tùy chọn) Để chỉ hiển thị log event chứa những từ hoặc chuỗi nhất định, nhập từ hoặc chuỗi đó vào ô **Add filter pattern**. Ô lọc này phân biệt chữ hoa chữ thường. Bạn có thể đưa nhiều từ và toán tử pattern vào ô này, kể cả regular expression (regex). Để biết thêm về cú pháp pattern, xem [Filter pattern syntax](https://docs.aws.amazon.com/AmazonCloudWatch/latest/logs/FilterAndPatternSyntax.html) trong *Amazon CloudWatch Logs User Guide*.
7. Chọn **Start**. Các log event khớp bắt đầu hiện trong cửa sổ.
8. Để dừng phiên Live Tail, chọn **Stop**.

   > **Lưu ý**
   >
   > Phiên Live Tail tự động dừng sau 15 phút không hoạt động hoặc khi phiên Lambda console hết hạn.

## 2. Xem log của Event Function bằng console

**📘 Theo docs AWS**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn một Event Function.
3. Chọn tab **Monitor**.
4. Chọn **View CloudWatch logs** để mở CloudWatch console.
5. Cuộn xuống và chọn **Log stream** của các function invocation bạn muốn xem.

   ![Danh sách log stream của một Lambda function.](https://docs.aws.amazon.com/lambda/latest/dg/images/log-stream.png)

Mỗi instance của Lambda Event Function có một log stream riêng. Nếu Event Function scale lên, mỗi concurrent instance có log stream riêng của nó. Mỗi khi một execution environment mới được tạo để đáp ứng một invocation, một log stream mới được sinh ra. Quy ước đặt tên log stream là:

```
YYYY/MM/DD[Function version][Execution environment GUID]
```

Một execution environment ghi vào cùng một log stream trong suốt vòng đời của nó. Log stream chứa message từ execution environment đó và cả output từ code Lambda Event Function. Mọi message đều có timestamp, kể cả log tùy chỉnh của bạn. Kể cả khi Event Function không ghi log nào từ code, mỗi invocation vẫn sinh ra ba câu log tối thiểu (START, END và REPORT):

![CloudWatch log stream hiển thị các dòng START, END và REPORT của một Lambda Event Function invocation.](https://docs.aws.amazon.com/lambda/latest/dg/images/monitoring-observability-figure-3.png)

Các log này cho biết:

- **RequestId** – ID duy nhất được sinh cho mỗi request. Nếu Lambda Event Function retry một request, ID này không đổi và xuất hiện trong log của mỗi lần retry sau đó.
- **Start/End** – đánh dấu một invocation, nên mọi dòng log nằm giữa hai dòng này thuộc cùng một invocation.
- **Duration** – tổng thời gian invocation của handler function, không gồm code `INIT`.
- **Billed Duration** – áp dụng quy tắc làm tròn để tính phí.
- **Memory Size** – lượng memory cấp cho Event Function.
- **Max Memory Used** – lượng memory tối đa đã dùng trong invocation.
- **Init Duration** – thời gian chạy phần code `INIT`, nằm ngoài main handler.

## 3. Xem log bằng AWS CLI

**📘 Theo docs AWS**

AWS CLI là công cụ mã nguồn mở mà bạn có thể dùng để tương tác với các AWS service bằng lệnh trong command line shell. Để làm các bước trong phần này, bạn phải có [AWS CLI version 2](https://docs.aws.amazon.com/cli/latest/userguide/getting-started-install.html).

Bạn có thể dùng [AWS CLI](https://docs.aws.amazon.com/cli/latest/userguide/cli-chap-welcome.html) để lấy log của một invocation bằng tùy chọn lệnh `--log-type`. Response chứa field `LogResult` với tối đa 4 KB log mã hóa base64 từ invocation đó.

**Ví dụ: lấy log ID**

Ví dụ sau cho thấy cách lấy *log ID* từ field `LogResult` cho một function tên `my-function`.

```
aws lambda invoke --function-name my-function out --log-type Tail
```

Bạn sẽ thấy output sau:

```
{
    "StatusCode": 200,
    "LogResult": "U1RBUlQgUmVxdWVzdElkOiA4N2QwNDRiOC1mMTU0LTExZTgtOGNkYS0yOTc0YzVlNGZiMjEgVmVyc2lvb...",
    "ExecutedVersion": "$LATEST"
}
```

**Ví dụ: giải mã log**

Trong cùng command prompt, dùng tiện ích `base64` để giải mã log. Ví dụ sau cho thấy cách lấy log mã hóa base64 của `my-function`.

```
aws lambda invoke --function-name my-function out --log-type Tail \
--query 'LogResult' --output text --cli-binary-format raw-in-base64-out | base64 --decode
```

Tùy chọn **cli-binary-format** là bắt buộc nếu bạn dùng AWS CLI version 2. Để đặt nó làm mặc định, chạy `aws configure set cli-binary-format raw-in-base64-out`. Xem thêm [AWS CLI supported global command line options](https://docs.aws.amazon.com/cli/latest/userguide/cli-configure-options.html#cli-configure-options-list) trong *AWS Command Line Interface User Guide for Version 2*.

Bạn sẽ thấy output sau:

```
START RequestId: 57f231fb-1730-4395-85cb-4f71bd2b87b8 Version: $LATEST
"AWS_SESSION_TOKEN": "AgoJb3JpZ2luX2VjELj...", "_X_AMZN_TRACE_ID": "Root=1-5d02e5ca-f5792818b6fe8368e5b51d50;Parent=191db58857df8395;Sampled=0"",ask/lib:/opt/lib",
END RequestId: 57f231fb-1730-4395-85cb-4f71bd2b87b8
REPORT RequestId: 57f231fb-1730-4395-85cb-4f71bd2b87b8  Duration: 79.67 ms      Billed Duration: 80 ms         Memory Size: 128 MB     Max Memory Used: 73 MB
```

Tiện ích `base64` có trên Linux, macOS và [Ubuntu on Windows](https://docs.microsoft.com/en-us/windows/wsl/install-win10). User macOS có thể cần dùng `base64 -D`.

**Ví dụ: script get-logs.sh**

Trong cùng command prompt, dùng script sau để tải năm log event cuối. Script dùng `sed` để bỏ dấu ngoặc kép khỏi file output, và sleep 15 giây để log kịp có sẵn. Output gồm response từ Lambda và output của lệnh `get-log-events`.

Copy nội dung code mẫu sau và lưu trong thư mục project Lambda với tên `get-logs.sh`.

Tùy chọn **cli-binary-format** là bắt buộc nếu bạn dùng AWS CLI version 2. Để đặt nó làm mặc định, chạy `aws configure set cli-binary-format raw-in-base64-out`. Xem thêm [AWS CLI supported global command line options](https://docs.aws.amazon.com/cli/latest/userguide/cli-configure-options.html#cli-configure-options-list) trong *AWS Command Line Interface User Guide for Version 2*.

```
#!/bin/bash
aws lambda invoke --function-name my-function --cli-binary-format raw-in-base64-out --payload '{"key": "value"}' out
sed -i'' -e 's/"//g' out
sleep 15
aws logs get-log-events --log-group-name /aws/lambda/my-function --log-stream-name stream1 --limit 5
```

**Ví dụ: macOS và Linux (chỉ hai hệ này)**

Trong cùng command prompt, user macOS và Linux có thể cần chạy lệnh sau để bảo đảm script chạy được.

```
chmod -R 755 get-logs.sh
```

**Ví dụ: lấy năm log event cuối**

Trong cùng command prompt, chạy script sau để lấy năm log event cuối.

```
./get-logs.sh
```

Bạn sẽ thấy output sau:

```
{
    "StatusCode": 200,
    "ExecutedVersion": "$LATEST"
}
{
    "events": [
        {
            "timestamp": 1559763003171,
            "message": "START RequestId: 4ce9340a-b765-490f-ad8a-02ab3415e2bf Version: $LATEST\n",
            "ingestionTime": 1559763003309
        },
        {
            "timestamp": 1559763003173,
            "message": "2019-06-05T19:30:03.173Z\t4ce9340a-b765-490f-ad8a-02ab3415e2bf\tINFO\tENVIRONMENT VARIABLES\r{\r  \"AWS_LAMBDA_FUNCTION_VERSION\": \"$LATEST\",\r ...",
            "ingestionTime": 1559763018353
        },
        {
            "timestamp": 1559763003173,
            "message": "2019-06-05T19:30:03.173Z\t4ce9340a-b765-490f-ad8a-02ab3415e2bf\tINFO\tEVENT\r{\r  \"key\": \"value\"\r}\n",
            "ingestionTime": 1559763018353
        },
        {
            "timestamp": 1559763003218,
            "message": "END RequestId: 4ce9340a-b765-490f-ad8a-02ab3415e2bf\n",
            "ingestionTime": 1559763018353
        },
        {
            "timestamp": 1559763003218,
            "message": "REPORT RequestId: 4ce9340a-b765-490f-ad8a-02ab3415e2bf\tDuration: 26.73 ms\tBilled Duration: 27 ms \tMemory Size: 128 MB\tMax Memory Used: 75 MB\t\n",
            "ingestionTime": 1559763018353
        }
    ],
    "nextForwardToken": "f/34783877304859518393868359594929986069206639495374241795",
    "nextBackwardToken": "b/34783877303811383369537420289090800615709599058929582080"
}
```

## 4. Phân tích log và structured logging

**📘 Theo docs AWS**

Với CloudWatch Logs Insights, bạn có thể tìm kiếm và phân tích dữ liệu log bằng một [cú pháp query](https://docs.aws.amazon.com/AmazonCloudWatch/latest/logs/CWL_QuerySyntax.html) chuyên dụng. Nó chạy query trên nhiều log group và cung cấp khả năng lọc mạnh bằng so khớp pattern kiểu [glob](<https://en.wikipedia.org/wiki/Glob_(programming)>) và [regular expression](https://en.wikipedia.org/wiki/Regular_expression).

Bạn có thể tận dụng các khả năng này bằng cách áp dụng structured logging trong Lambda Event Function. Structured logging tổ chức log theo một định dạng định trước, giúp query dễ hơn. Dùng log level là bước đầu quan trọng để sinh log dễ lọc, tách message thông tin khỏi cảnh báo hoặc lỗi. Ví dụ, xét code Node.js sau:

```javascript
exports.handler = async (event) => {
    console.log("console.log - Application is fine")
    console.info("console.info - This is the same as console.log")
    console.warn("console.warn - Application provides a warning")
    console.error("console.error - An error occurred")
}
```

File CloudWatch log thu được chứa một field riêng chỉ rõ log level:

![CloudWatch log entry có field log level phân biệt message ERROR với message INFO.](https://docs.aws.amazon.com/lambda/latest/dg/images/monitoring-observability-figure-10.png)

Query CloudWatch Logs Insights khi đó có thể lọc theo log level. Ví dụ, để chỉ query lỗi, bạn có thể dùng query sau:

```
fields @timestamp, @message
| filter @message like /ERROR/
| sort @timestamp desc
```

### 4.1 Structured logging dạng JSON

**📘 Theo docs AWS**

JSON thường được dùng để tạo cấu trúc cho application log. Trong ví dụ sau, log đã được chuyển sang JSON để xuất ba giá trị riêng biệt:

![Các CloudWatch log entry có output cấu trúc JSON với field riêng cho kích thước file, thời gian upload và số thứ tự invocation.](https://docs.aws.amazon.com/lambda/latest/dg/images/monitoring-observability-figure-11.png)

Tính năng CloudWatch Logs Insights tự động phát hiện các giá trị trong output JSON và phân tích message thành các field, không cần glob hay regular expression tùy chỉnh. Nhờ log có cấu trúc JSON, query sau tìm các invocation mà file upload lớn hơn 1 MB, thời gian upload hơn 1 giây, và invocation không phải cold start:

```
fields @message
| filter @message like /INFO/
| filter uploadedBytes > 1000000
| filter uploadTimeMS > 1000
| filter invocation != 1
```

Query này có thể cho kết quả sau:

![Kết quả query CloudWatch Logs Insights lọc theo field JSON, hiển thị các log entry khớp.](https://docs.aws.amazon.com/lambda/latest/dg/images/monitoring-observability-figure-12.png)

Các field phát hiện được trong JSON tự động hiện trong menu *Discovered fields* ở bên phải. Các field chuẩn do dịch vụ Lambda phát ra có tiền tố '@', và bạn có thể query trên các field này theo cùng cách. Lambda log luôn có các field @timestamp, @logStream, @message, @requestId, @duration, @billedDuration, @type, @maxMemoryUsed, @memorySize. Nếu X-Ray được bật cho Event Function, log cũng có @xrayTraceId và @xraySegmentId.

Khi một AWS event source như Amazon S3, Amazon SQS hoặc Amazon EventBridge gọi Event Function, toàn bộ event được đưa vào Event Function dưới dạng object JSON. Bằng cách ghi log event này ở dòng đầu tiên của Event Function, sau đó bạn có thể query trên bất kỳ field lồng nào bằng CloudWatch Logs Insights.

### 4.2 Các query Insights hữu ích

**📘 Theo docs AWS**

Danh sách sau gồm các query Insights ví dụ có thể hữu ích để giám sát Lambda Event Function.

**100 lỗi gần nhất**

```
fields Timestamp, LogLevel, Message
| filter LogLevel == "ERR"
| sort @timestamp desc
| limit 100
```

**100 invocation bị tính phí cao nhất**

```
filter @type = "REPORT"
| fields @requestId, @billedDuration
| sort by @billedDuration desc
| limit 100
```

**Tỷ lệ phần trăm cold start trên tổng số invocation**

```
filter @type = "REPORT"
| stats sum(strcontains(@message, "Init Duration"))/count(*) * 100 as
  coldStartPct, avg(@duration)
  by bin(5m)
```

**Báo cáo percentile của Lambda duration**

```
filter @type = "REPORT"
| stats
    avg(@billedDuration) as Average,
    percentile(@billedDuration, 99) as NinetyNinth,
    percentile(@billedDuration, 95) as NinetyFifth,
    percentile(@billedDuration, 90) as Ninetieth
    by bin(30m)
```

**Báo cáo percentile của mức dùng memory Lambda**

```
filter @type="REPORT"
| stats avg(@maxMemoryUsed/1024/1024) as mean_MemoryUsed,
    min(@maxMemoryUsed/1024/1024) as min_MemoryUsed,
    max(@maxMemoryUsed/1024/1024) as max_MemoryUsed,
    percentile(@maxMemoryUsed/1024/1024, 95) as Percentile95
```

**Các invocation dùng 100% memory được cấp**

```
filter @type = "REPORT" and @maxMemoryUsed=@memorySize
| stats
    count_distinct(@requestId)
    by bin(30m)
```

**Memory trung bình đã dùng trên các invocation**

```
avgMemoryUsedPERC,
    avg(@billedDuration) as avgDurationMS
    by bin(5m)
```

**Trực quan hóa thống kê memory**

```
filter @type = "REPORT"
| stats
    max(@maxMemoryUsed / 1024 / 1024) as maxMemMB,
    avg(@maxMemoryUsed / 1024 / 1024) as avgMemMB,
    min(@maxMemoryUsed / 1024 / 1024) as minMemMB,
    (avg(@maxMemoryUsed / 1024 / 1024) / max(@memorySize / 1024 / 1024)) * 100 as avgMemUsedPct,
    avg(@billedDuration) as avgDurationMS
    by bin(30m)
```

**Các invocation mà Lambda đã thoát**

```
filter @message like /Process exited/
| stats count() by bin(30m)
```

**Các invocation bị timeout**

```
filter @message like /Task timed out/
| stats count() by bin(30m)
```

**Báo cáo độ trễ**

```
filter @type = "REPORT"
| stats avg(@duration), max(@duration), min(@duration)
  by bin(5m)
```

**Memory cấp dư**

```
filter @type = "REPORT"
| stats max(@memorySize / 1024 / 1024) as provisonedMemMB,
        min(@maxMemoryUsed / 1024 / 1024) as smallestMemReqMB,
        avg(@maxMemoryUsed / 1024 / 1024) as avgMemUsedMB,
        max(@maxMemoryUsed / 1024 / 1024) as maxMemUsedMB,
        provisonedMemMB - maxMemUsedMB as overProvisionedMB
```

**💡 Giải thích thêm**

Query "Memory trung bình đã dùng trên các invocation" ở trang gốc bị mất phần đầu (không có `filter` và `stats`), nên không chạy được như đang viết. Query "Trực quan hóa thống kê memory" ngay bên dưới đã tính sẵn cả hai giá trị này, ở cột `avgMemUsedPct` và `avgDurationMS`.

## 5. Trực quan hóa log và dashboard

**📘 Theo docs AWS**

Với bất kỳ query CloudWatch Logs Insights nào, bạn có thể xuất kết quả sang định dạng markdown hoặc CSV. Trong một số trường hợp, có thể hữu ích hơn nếu tạo [đồ thị trực quan từ query](https://docs.aws.amazon.com/AmazonCloudWatch/latest/logs/CWL_Insights-Visualizing-Log-Data.html), miễn là có ít nhất một hàm tổng hợp. Với hàm `stats`, bạn có thể định nghĩa phép tổng hợp và cách nhóm.

Ví dụ *logInsightsJSON* ở trên lọc theo kích thước upload và thời gian upload, và loại các invocation đầu tiên. Kết quả là một bảng dữ liệu. Để giám sát hệ thống production, có thể hữu ích hơn nếu trực quan hóa kích thước file nhỏ nhất, lớn nhất và trung bình để tìm giá trị ngoại lệ. Để làm vậy, áp dụng hàm stats với các phép tổng hợp cần thiết, và nhóm theo một giá trị thời gian như mỗi phút:

Ví dụ, xét query sau. Đây là cùng query ví dụ ở phần [Structured logging dạng JSON](#41-structured-logging-dạng-json), nhưng có thêm các hàm tổng hợp:

```
fields @message
| filter @message like /INFO/
| filter uploadedBytes > 1000000
| filter uploadTimeMS > 1000
| filter invocation != 1
| stats min(uploadedBytes), avg(uploadedBytes), max(uploadedBytes) by bin (1m)
```

Chúng tôi thêm các phép tổng hợp này vì có thể hữu ích hơn nếu trực quan hóa kích thước file nhỏ nhất, lớn nhất và trung bình để tìm giá trị ngoại lệ. Bạn có thể xem kết quả trong tab **Visualization**:

![Tab Visualization của CloudWatch Logs Insights hiển thị đồ thị theo thời gian của kích thước file nhỏ nhất, trung bình và lớn nhất.](https://docs.aws.amazon.com/lambda/latest/dg/images/monitoring-observability-figure-14.png)

Sau khi dựng xong đồ thị, bạn có thể tùy ý thêm nó vào một CloudWatch dashboard. Để làm vậy, chọn **Add to dashboard** phía trên đồ thị. Thao tác này thêm query dưới dạng widget và bạn có thể chọn chu kỳ tự động làm mới, giúp giám sát kết quả liên tục dễ hơn:

![CloudWatch dashboard đã thêm widget query Logs Insights, có tùy chọn Add to dashboard.](https://docs.aws.amazon.com/lambda/latest/dg/images/monitoring-observability-figure-15.png)

# Lambda Telemetry API `Event` schema reference

> Nguồn: **AWS Lambda Developer Guide — Lambda Telemetry API `Event` schema reference**
> <https://docs.aws.amazon.com/lambda/latest/dg/telemetry-schema-reference.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Các loại đối tượng `Event` của Telemetry API](#1-các-loại-đối-tượng-event-của-telemetry-api)
   - [1.1. `platform.initStart`](#11-platforminitstart)
   - [1.2. `platform.initRuntimeDone`](#12-platforminitruntimedone)
   - [1.3. `platform.initReport`](#13-platforminitreport)
   - [1.4. `platform.start`](#14-platformstart)
   - [1.5. `platform.runtimeDone`](#15-platformruntimedone)
   - [1.6. `platform.report`](#16-platformreport)
   - [1.7. `platform.restoreStart`](#17-platformrestorestart)
   - [1.8. `platform.restoreRuntimeDone`](#18-platformrestoreruntimedone)
   - [1.9. `platform.restoreReport`](#19-platformrestorereport)
   - [1.10. `platform.extension`](#110-platformextension)
   - [1.11. `platform.telemetrySubscription`](#111-platformtelemetrysubscription)
   - [1.12. `platform.logsDropped`](#112-platformlogsdropped)
   - [1.13. `function`](#113-function)
   - [1.14. `extension`](#114-extension)
2. [Các loại đối tượng dùng chung](#2-các-loại-đối-tượng-dùng-chung)
   - [2.1. `InitPhase`](#21-initphase)
   - [2.2. `InitReportMetrics`](#22-initreportmetrics)
   - [2.3. `InitType`](#23-inittype)
   - [2.4. `ReportMetrics`](#24-reportmetrics)
   - [2.5. `RestoreReportMetrics`](#25-restorereportmetrics)
   - [2.6. `RuntimeDoneMetrics`](#26-runtimedonemetrics)
   - [2.7. `Span`](#27-span)
   - [2.8. `Status`](#28-status)
   - [2.9. `TraceContext`](#29-tracecontext)
   - [2.10. `TracingType`](#210-tracingtype)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Dùng endpoint của Lambda Telemetry API để cho extension subscribe các luồng telemetry. Bạn có thể lấy endpoint của Telemetry API từ biến môi trường `AWS_LAMBDA_RUNTIME_API`. Để gửi một API request, nối thêm phiên bản API (`2022-07-01/`) và `telemetry/`. Ví dụ:

```
http://${AWS_LAMBDA_RUNTIME_API}/2022-07-01/telemetry/
```

Để xem định nghĩa OpenAPI Specification (OAS) của các subscription response phiên bản `2025-01-29`, xem:

- **HTTP** – [telemetry-api-http-schema.zip](https://docs.aws.amazon.com/lambda/latest/dg/samples/events_http_schema_v2025_01_29.zip)
- **TCP** – [telemetry-api-tcp-schema.zip](https://docs.aws.amazon.com/lambda/latest/dg/samples/events_tcp_schema_v2025_01_29.zip)

Bảng sau tóm tắt mọi loại đối tượng `Event` mà Telemetry API hỗ trợ.

| Nhóm | Loại sự kiện | Mô tả | Schema của event record |
| --- | --- | --- | --- |
| Platform event | `platform.initStart` | Việc khởi tạo function bắt đầu. | Schema [`platform.initStart`](#11-platforminitstart) |
| Platform event | `platform.initRuntimeDone` | Việc khởi tạo function hoàn tất. | Schema [`platform.initRuntimeDone`](#12-platforminitruntimedone) |
| Platform event | `platform.initReport` | Báo cáo về việc khởi tạo function. | Schema [`platform.initReport`](#13-platforminitreport) |
| Platform event | `platform.start` | Function invocation bắt đầu. | Schema [`platform.start`](#14-platformstart) |
| Platform event | `platform.runtimeDone` | Runtime xử lý xong một event, thành công hoặc thất bại. | Schema [`platform.runtimeDone`](#15-platformruntimedone) |
| Platform event | `platform.report` | Báo cáo về function invocation. | Schema [`platform.report`](#16-platformreport) |
| Platform event | `platform.restoreStart` | Việc khôi phục runtime bắt đầu. | Schema [`platform.restoreStart`](#17-platformrestorestart) |
| Platform event | `platform.restoreRuntimeDone` | Việc khôi phục runtime hoàn tất. | Schema [`platform.restoreRuntimeDone`](#18-platformrestoreruntimedone) |
| Platform event | `platform.restoreReport` | Báo cáo về việc khôi phục runtime. | Schema [`platform.restoreReport`](#19-platformrestorereport) |
| Platform event | `platform.telemetrySubscription` | Extension đã subscribe Telemetry API. | Schema [`platform.telemetrySubscription`](#111-platformtelemetrysubscription) |
| Platform event | `platform.logsDropped` | Lambda đã bỏ bớt log entry. | Schema [`platform.logsDropped`](#112-platformlogsdropped) |
| Function log | `function` | Một dòng log từ code function. | Schema [`function`](#113-function) |
| Extension log | `extension` | Một dòng log từ code extension. | Schema [`extension`](#114-extension) |

**💡 Giải thích thêm**

Đây là trang tra cứu, chỉ cần khi bạn viết code đọc telemetry. Trình tự sự kiện của một function bình thường:

```text
Cold start:      platform.initStart → platform.initRuntimeDone → platform.initReport
Mỗi invocation:  platform.start → function (0..n dòng log) → platform.runtimeDone → platform.report
```

Một vài JSON mẫu của AWS trên trang này có lỗi cú pháp nhỏ (thiếu hoặc thừa dấu phẩy ở mục 1.2 và 1.6), nên đừng chép thẳng vào test. Ví dụ ở mục 1.2 còn thiếu field `phase`, dù bảng thuộc tính ghi field này luôn có.

## 1. Các loại đối tượng `Event` của Telemetry API

**📘 Theo docs AWS**

Mục này trình bày chi tiết các loại đối tượng `Event` mà Lambda Telemetry API hỗ trợ. Trong mô tả sự kiện, dấu chấm hỏi (`?`) cho biết thuộc tính có thể không có mặt trong đối tượng.

### 1.1. `platform.initStart`

**📘 Theo docs AWS**

Sự kiện `platform.initStart` cho biết giai đoạn khởi tạo Event Function đã bắt đầu. Đối tượng `Event` `platform.initStart` có dạng sau:

```
Event: Object
- time: String
- type: String = platform.initStart
- record: PlatformInitStart
```

Đối tượng `PlatformInitStart` có các thuộc tính sau:

- **functionName** – `String`
- **functionVersion** – `String`
- **initializationType** – đối tượng [`InitType`](#23-inittype)
- **instanceId?** – `String`
- **instanceMaxMemory?** – `Integer`
- **phase** – đối tượng [`InitPhase`](#21-initphase)
- **runtimeVersion?** – `String`
- **runtimeVersionArn?** – `String`

Sau đây là một `Event` ví dụ thuộc loại `platform.initStart`:

```
{
    "time": "2022-10-12T00:00:15.064Z",
    "type": "platform.initStart",
    "record": {
        "initializationType": "on-demand",
        "phase": "init",
        "runtimeVersion": "nodejs-14.v3",
        "runtimeVersionArn": "arn",
        "functionName": "myFunction",
        "functionVersion": "$LATEST",
        "instanceId": "82561ce0-53dd-47d1-90e0-c8f5e063e62e",
        "instanceMaxMemory": 256
    }
}
```

### 1.2. `platform.initRuntimeDone`

**📘 Theo docs AWS**

Sự kiện `platform.initRuntimeDone` cho biết giai đoạn khởi tạo Event Function đã hoàn tất. Đối tượng `Event` `platform.initRuntimeDone` có dạng sau:

```
Event: Object
- time: String
- type: String = platform.initRuntimeDone
- record: PlatformInitRuntimeDone
```

Đối tượng `PlatformInitRuntimeDone` có các thuộc tính sau:

- **initializationType** – đối tượng [`InitType`](#23-inittype)
- **phase** – đối tượng [`InitPhase`](#21-initphase)
- **status** – đối tượng [`Status`](#28-status)
- **spans?** – Danh sách đối tượng [`Span`](#27-span)

Sau đây là một `Event` ví dụ thuộc loại `platform.initRuntimeDone`:

```
{
    "time": "2022-10-12T00:01:15.000Z",
    "type": "platform.initRuntimeDone",
    "record": {
        "initializationType": "on-demand"
        "status": "success",
        "spans": [
            {
                "name": "someTimeSpan",
                "start": "2022-06-02T12:02:33.913Z",
                "durationMs": 70.5
            }
        ]
    }
}
```

### 1.3. `platform.initReport`

**📘 Theo docs AWS**

Sự kiện `platform.initReport` chứa báo cáo tổng thể về giai đoạn khởi tạo Event Function. Đối tượng `Event` `platform.initReport` có dạng sau:

```
Event: Object
- time: String
- type: String = platform.initReport
- record: PlatformInitReport
```

Đối tượng `PlatformInitReport` có các thuộc tính sau:

- **errorType?** – string
- **initializationType** – đối tượng [`InitType`](#23-inittype)
- **phase** – đối tượng [`InitPhase`](#21-initphase)
- **metrics** – đối tượng [`InitReportMetrics`](#22-initreportmetrics)
- **spans?** – Danh sách đối tượng [`Span`](#27-span)
- **status** – đối tượng [`Status`](#28-status)

Sau đây là một `Event` ví dụ thuộc loại `platform.initReport`:

```
{
    "time": "2022-10-12T00:01:15.000Z",
    "type": "platform.initReport",
    "record": {
        "initializationType": "on-demand",
        "status": "success",
        "phase": "init",
        "metrics": {
            "durationMs": 125.33
        },
        "spans": [
            {
                "name": "someTimeSpan",
                "start": "2022-06-02T12:02:33.913Z",
                "durationMs": 90.1
            }
        ]
    }
}
```

### 1.4. `platform.start`

**📘 Theo docs AWS**

Sự kiện `platform.start` cho biết giai đoạn invocation của Event Function đã bắt đầu. Đối tượng `Event` `platform.start` có dạng sau:

```
Event: Object
- time: String
- type: String = platform.start
- record: PlatformStart
```

Đối tượng `PlatformStart` có các thuộc tính sau:

- **requestId** – `String`
- **version?** – `String`
- **tracing?** – [`TraceContext`](#29-tracecontext)

Sau đây là một `Event` ví dụ thuộc loại `platform.start`:

```
{
    "time": "2022-10-12T00:00:15.064Z",
    "type": "platform.start",
    "record": {
        "requestId": "6d68ca91-49c9-448d-89b8-7ca3e6dc66aa",
        "version": "$LATEST",
        "tracing": {
            "spanId": "54565fb41ac79632",
            "type": "X-Amzn-Trace-Id",
            "value": "Root=1-62e900b2-710d76f009d6e7785905449a;Parent=0efbd19962d95b05;Sampled=1"
        }
    }
}
```

### 1.5. `platform.runtimeDone`

**📘 Theo docs AWS**

Sự kiện `platform.runtimeDone` cho biết giai đoạn invocation của Event Function đã hoàn tất. Đối tượng `Event` `platform.runtimeDone` có dạng sau:

> **Lambda Managed Instances**
>
> Sự kiện `platform.runtimeDone` không được hỗ trợ với Lambda Managed Instances. Extension chạy trên Managed Instances không nhận sự kiện này vì extension không thể subscribe sự kiện `INVOKE` trên Managed Instances. Do mô hình thực thi đồng thời, trong đó nhiều invocation có thể được xử lý cùng lúc, extension không thể xử lý sau invoke cho từng invocation như vẫn làm trên function Lambda (default).
>
> Với Managed Instances, các span `responseLatency` và `responseDuration` thường có trong `platform.runtimeDone` thì thay vào đó có trong sự kiện `platform.report`. Xem [`platform.report`](#16-platformreport) để biết chi tiết.

```
Event: Object
- time: String
- type: String = platform.runtimeDone
- record: PlatformRuntimeDone
```

Đối tượng `PlatformRuntimeDone` có các thuộc tính sau:

- **errorType?** – `String`
- **metrics?** – đối tượng [`RuntimeDoneMetrics`](#26-runtimedonemetrics)
- **requestId** – `String`
- **status** – đối tượng [`Status`](#28-status)
- **spans?** – Danh sách đối tượng [`Span`](#27-span)
- **tracing?** – đối tượng [`TraceContext`](#29-tracecontext)

Sau đây là một `Event` ví dụ thuộc loại `platform.runtimeDone`:

```
{
    "time": "2022-10-12T00:01:15.000Z",
    "type": "platform.runtimeDone",
    "record": {
        "requestId": "6d68ca91-49c9-448d-89b8-7ca3e6dc66aa",
        "status": "success",
        "tracing": {
            "spanId": "54565fb41ac79632",
            "type": "X-Amzn-Trace-Id",
            "value": "Root=1-62e900b2-710d76f009d6e7785905449a;Parent=0efbd19962d95b05;Sampled=1"
        },
        "spans": [
            {
                "name": "someTimeSpan",
                "start": "2022-08-02T12:01:23:521Z",
                "durationMs": 80.0
            }
        ],
        "metrics": {
            "durationMs": 140.0,
            "producedBytes": 16
        }
    }
}
```

### 1.6. `platform.report`

**📘 Theo docs AWS**

Sự kiện `platform.report` chứa báo cáo tổng thể về giai đoạn invoke của Event Function. Đối tượng `Event` `platform.report` có dạng sau:

> **Lambda Managed Instances**
>
> Sự kiện `platform.report` của Lambda Managed Instances có các metric và span khác với function Lambda (default). Với Managed Instances:
>
> - **Span**: Chứa `responseLatency` và `responseDuration` thay vì `extensionOverhead`. Span `extensionOverhead` không có vì extension không thể subscribe sự kiện `INVOKE` trên Managed Instances do mô hình thực thi đồng thời.
> - **Metric**: Chỉ có `durationMs`. Các metric sau không có: `billedDurationMs`, `initDurationMs`, `maxMemoryUsedMB` và `memorySizeMB`. Các metric theo từng invoke này không áp dụng được trong execution environment đồng thời. Để có metric về mức sử dụng tài nguyên, dùng [Monitoring Lambda Managed Instances](03-15-08-00-lambda-managed-instances-monitoring.md) hoặc [Lambda Insights](03-10-06-monitoring-insights.md).

```
Event: Object
- time: String
- type: String = platform.report
- record: PlatformReport
```

Đối tượng `PlatformReport` có các thuộc tính sau:

- **metrics** – đối tượng [`ReportMetrics`](#24-reportmetrics)
- **requestId** – `String`
- **spans?** – Danh sách đối tượng [`Span`](#27-span)
- **status** – đối tượng [`Status`](#28-status)
- **tracing?** – đối tượng [`TraceContext`](#29-tracecontext)

Sau đây là một `Event` ví dụ thuộc loại `platform.report`:

```
{
    "time": "2022-10-12T00:01:15.000Z",
    "type": "platform.report",
    "record": {
        "metrics": {
            "billedDurationMs": 694,
            "durationMs": 693.92,
            "initDurationMs": 397.68,
            "maxMemoryUsedMB": 84,
            "memorySizeMB": 128
        },
        "requestId": "6d68ca91-49c9-448d-89b8-7ca3e6dc66aa",
    }
}
```

### 1.7. `platform.restoreStart`

**📘 Theo docs AWS**

Sự kiện `platform.restoreStart` cho biết một lần khôi phục environment của Event Function đã bắt đầu. Trong một lần khôi phục environment, Lambda tạo environment từ một snapshot đã cache thay vì khởi tạo từ đầu. Để biết thêm thông tin, xem [SnapStart](03-13-00-snapstart.md). Đối tượng `Event` `platform.restoreStart` có dạng sau:

```
Event: Object
- time: String
- type: String = platform.restoreStart
- record: PlatformRestoreStart
```

Đối tượng `PlatformRestoreStart` có các thuộc tính sau:

- **functionName** – `String`
- **functionVersion** – `String`
- **instanceId?** – `String`
- **instanceMaxMemory?** – `String`
- **runtimeVersion?** – `String`
- **runtimeVersionArn?** – `String`

Sau đây là một `Event` ví dụ thuộc loại `platform.restoreStart`:

```
{
    "time": "2022-10-12T00:00:15.064Z",
    "type": "platform.restoreStart",
    "record": {
        "runtimeVersion": "nodejs-14.v3",
        "runtimeVersionArn": "arn",
        "functionName": "myFunction",
        "functionVersion": "$LATEST",
        "instanceId": "82561ce0-53dd-47d1-90e0-c8f5e063e62e",
        "instanceMaxMemory": 256
    }
}
```

### 1.8. `platform.restoreRuntimeDone`

**📘 Theo docs AWS**

Sự kiện `platform.restoreRuntimeDone` cho biết một lần khôi phục environment của Event Function đã hoàn tất. Trong một lần khôi phục environment, Lambda tạo environment từ một snapshot đã cache thay vì khởi tạo từ đầu. Để biết thêm thông tin, xem [SnapStart](03-13-00-snapstart.md). Đối tượng `Event` `platform.restoreRuntimeDone` có dạng sau:

```
Event: Object
- time: String
- type: String = platform.restoreRuntimeDone
- record: PlatformRestoreRuntimeDone
```

Đối tượng `PlatformRestoreRuntimeDone` có các thuộc tính sau:

- **errorType?** – `String`
- **spans?** – Danh sách đối tượng [`Span`](#27-span)
- **status** – đối tượng [`Status`](#28-status)

Sau đây là một `Event` ví dụ thuộc loại `platform.restoreRuntimeDone`:

```
{
    "time": "2022-10-12T00:00:15.064Z",
    "type": "platform.restoreRuntimeDone",
    "record": {
        "status": "success",
        "spans": [
            {
                "name": "someTimeSpan",
                "start": "2022-08-02T12:01:23:521Z",
                "durationMs": 80.0
            }
        ]
    }
}
```

### 1.9. `platform.restoreReport`

**📘 Theo docs AWS**

Sự kiện `platform.restoreReport` chứa báo cáo tổng thể về một lần khôi phục Event Function. Đối tượng `Event` `platform.restoreReport` có dạng sau:

```
Event: Object
- time: String
- type: String = platform.restoreReport
- record: PlatformRestoreReport
```

Đối tượng `PlatformRestoreReport` có các thuộc tính sau:

- **errorType?** – string
- **metrics?** – đối tượng [`RestoreReportMetrics`](#25-restorereportmetrics)
- **spans?** – Danh sách đối tượng [`Span`](#27-span)
- **status** – đối tượng [`Status`](#28-status)

Sau đây là một `Event` ví dụ thuộc loại `platform.restoreReport`:

```
{
    "time": "2022-10-12T00:00:15.064Z",
    "type": "platform.restoreReport",
    "record": {
        "status": "success",
        "metrics": {
            "durationMs": 15.19
        },
        "spans": [
            {
                "name": "someTimeSpan",
                "start": "2022-08-02T12:01:23:521Z",
                "durationMs": 30.0
            }
        ]
    }
}
```

### 1.10. `platform.extension`

**📘 Theo docs AWS**

Sự kiện `extension` chứa log từ code extension. Đối tượng `Event` `extension` có dạng sau:

```
Event: Object
- time: String
- type: String = extension
- record: {}
```

Đối tượng `PlatformExtension` có các thuộc tính sau:

- **events** – Danh sách `String`
- **name** – `String`
- **state** – `String`

Sau đây là một `Event` ví dụ thuộc loại `platform.extension`:

```
{
    "time": "2022-10-12T00:02:15.000Z",
    "type": "platform.extension",
    "record": {
        "events": [ "INVOKE", "SHUTDOWN" ],
        "name": "my-telemetry-extension",
        "state": "Ready"
    }
}
```

**💡 Giải thích thêm**

Phần mô tả và "dạng" ở trên của AWS bị chép nhầm từ mục `extension` (1.14). Theo JSON ví dụ, `platform.extension` báo việc một extension đã đăng ký: tên, trạng thái và các sự kiện nó nhận, không phải log của extension.

### 1.11. `platform.telemetrySubscription`

**📘 Theo docs AWS**

Sự kiện `platform.telemetrySubscription` chứa thông tin về một subscription của extension. Đối tượng `Event` `platform.telemetrySubscription` có dạng sau:

```
Event: Object
- time: String
- type: String = platform.telemetrySubscription
- record: PlatformTelemetrySubscription
```

Đối tượng `PlatformTelemetrySubscription` có các thuộc tính sau:

- **name** – `String`
- **state** – `String`
- **types** – Danh sách `String`

Sau đây là một `Event` ví dụ thuộc loại `platform.telemetrySubscription`:

```
{
    "time": "2022-10-12T00:02:35.000Z",
    "type": "platform.telemetrySubscription",
    "record": {
        "name": "my-telemetry-extension",
        "state": "Subscribed",
        "types": [ "platform", "function" ]
    }
}
```

### 1.12. `platform.logsDropped`

**📘 Theo docs AWS**

Sự kiện `platform.logsDropped` chứa thông tin về các sự kiện bị bỏ. Lambda phát sự kiện `platform.logsDropped` khi một Event Function xuất log với tốc độ quá cao để Lambda xử lý. Khi Lambda không gửi được log tới CloudWatch hoặc tới extension đã subscribe Telemetry API theo kịp tốc độ Event Function tạo ra, nó bỏ bớt log để tránh làm chậm việc thực thi Event Function. Đối tượng `Event` `platform.logsDropped` có dạng sau:

```
Event: Object
- time: String
- type: String = platform.logsDropped
- record: PlatformLogsDropped
```

Đối tượng `PlatformLogsDropped` có các thuộc tính sau:

- **droppedBytes** – `Integer`
- **droppedRecords** – `Integer`
- **reason** – `String`

Sau đây là một `Event` ví dụ thuộc loại `platform.logsDropped`:

```
{
    "time": "2022-10-12T00:02:35.000Z",
    "type": "platform.logsDropped",
    "record": {
        "droppedBytes": 12345,
        "droppedRecords": 123,
        "reason": "Some logs were dropped because the downstream consumer is slower than the logs production rate"
    }
}
```

### 1.13. `function`

**📘 Theo docs AWS**

Sự kiện `function` chứa log từ code Event Function. Đối tượng `Event` `function` có dạng sau:

```
Event: Object
- time: String
- type: String = function
- record: {}
```

Định dạng của field `record` phụ thuộc vào việc log của Event Function ở định dạng plain text hay JSON. Để tìm hiểu thêm về các tùy chọn cấu hình định dạng log, xem [Configuring JSON and plain text log formats](03-10-02-01-monitoring-cloudwatchlogs-logformat.md)

Sau đây là một `Event` ví dụ thuộc loại `function` khi định dạng log là plain text:

```
{
    "time": "2022-10-12T00:03:50.000Z",
    "type": "function",
    "record": "[INFO] Hello world, I am a function!"
}
```

Sau đây là một `Event` ví dụ thuộc loại `function` khi định dạng log là JSON:

```
{
    "time": "2022-10-12T00:03:50.000Z",
    "type": "function",
    "record": {
        "timestamp": "2022-10-12T00:03:50.000Z",
        "level": "INFO",
        "requestId": "79b4f56e-95b1-4643-9700-2807f4e68189",
        "message": "Hello world, I am a function!"
    }
}
```

> **Lưu ý**
>
> Nếu schema version bạn dùng cũ hơn phiên bản `2022-12-13`, thì `"record"` luôn được thể hiện dưới dạng string ngay cả khi định dạng logging của Event Function được cấu hình là JSON. Với Lambda Managed Instances, bạn phải dùng schema version `2025-01-29`.

### 1.14. `extension`

**📘 Theo docs AWS**

Sự kiện `extension` chứa log từ code extension. Đối tượng `Event` `extension` có dạng sau:

```
Event: Object
- time: String
- type: String = extension
- record: {}
```

Định dạng của field `record` phụ thuộc vào việc log của Event Function ở định dạng plain text hay JSON. Để tìm hiểu thêm về các tùy chọn cấu hình định dạng log, xem [Configuring JSON and plain text log formats](03-10-02-01-monitoring-cloudwatchlogs-logformat.md)

Sau đây là một `Event` ví dụ thuộc loại `extension` khi định dạng log là plain text:

```
{
    "time": "2022-10-12T00:03:50.000Z",
    "type": "extension",
    "record": "[INFO] Hello world, I am an extension!"
}
```

Sau đây là một `Event` ví dụ thuộc loại `extension` khi định dạng log là JSON:

```
{
    "time": "2022-10-12T00:03:50.000Z",
    "type": "extension",
    "record": {
       "timestamp": "2022-10-12T00:03:50.000Z",
       "level": "INFO",
       "requestId": "79b4f56e-95b1-4643-9700-2807f4e68189",
       "message": "Hello world, I am an extension!"
    }    
}
```

> **Lưu ý**
>
> Nếu schema version bạn dùng cũ hơn phiên bản `2022-12-13`, thì `"record"` luôn được thể hiện dưới dạng string ngay cả khi định dạng logging của Event Function được cấu hình là JSON. Với Lambda Managed Instances, bạn phải dùng schema version `2025-01-29`.

## 2. Các loại đối tượng dùng chung

**📘 Theo docs AWS**

Mục này trình bày chi tiết các loại đối tượng dùng chung mà Lambda Telemetry API hỗ trợ.

### 2.1. `InitPhase`

**📘 Theo docs AWS**

Một string enum mô tả giai đoạn mà bước khởi tạo diễn ra. Trong hầu hết trường hợp, Lambda chạy code khởi tạo của Event Function trong giai đoạn `init`. Tuy nhiên, trong một số trường hợp lỗi, Lambda có thể chạy lại code khởi tạo của Event Function trong giai đoạn `invoke`. (Đây gọi là *suppressed init*.)

- **Kiểu** – `String`
- **Giá trị hợp lệ** – `init`\|`invoke`\|`snap-start`

### 2.2. `InitReportMetrics`

**📘 Theo docs AWS**

Một đối tượng chứa các metric về một giai đoạn khởi tạo.

- **Kiểu** – `Object`

Đối tượng `InitReportMetrics` có dạng sau:

```
InitReportMetrics: Object
- durationMs: Double
```

Sau đây là một đối tượng `InitReportMetrics` ví dụ:

```
{
    "durationMs": 247.88
}
```

### 2.3. `InitType`

**📘 Theo docs AWS**

Một string enum mô tả cách Lambda khởi tạo environment.

- **Kiểu** – `String`
- **Giá trị hợp lệ** – `on-demand`\|`provisioned-concurrency`

**💡 Giải thích thêm**

Trang [Using the Lambda Logs API](03-17-04-04-runtimes-logs-api.md) còn nhắc tới loại khởi tạo `snap-start`. Khi parse field này, hãy chấp nhận cả giá trị lạ thay vì ném exception, ví dụ đừng gọi thẳng `Enum.valueOf`.

### 2.4. `ReportMetrics`

**📘 Theo docs AWS**

Một đối tượng chứa các metric về một giai đoạn đã hoàn tất.

- **Kiểu** – `Object`

Đối tượng `ReportMetrics` có dạng sau:

```
ReportMetrics: Object
- billedDurationMs: Integer
- durationMs: Double
- initDurationMs?: Double
- maxMemoryUsedMB: Integer
- memorySizeMB: Integer
- restoreDurationMs?: Double
```

Sau đây là một đối tượng `ReportMetrics` ví dụ:

```
{
    "billedDurationMs": 694,
    "durationMs": 693.92,
    "initDurationMs": 397.68,
    "maxMemoryUsedMB": 84,
    "memorySizeMB": 128
}
```

### 2.5. `RestoreReportMetrics`

**📘 Theo docs AWS**

Một đối tượng chứa các metric về một giai đoạn khôi phục đã hoàn tất.

- **Kiểu** – `Object`

Đối tượng `RestoreReportMetrics` có dạng sau:

```
RestoreReportMetrics: Object
- durationMs: Double
```

Sau đây là một đối tượng `RestoreReportMetrics` ví dụ:

```
{
    "durationMs": 15.19
}
```

### 2.6. `RuntimeDoneMetrics`

**📘 Theo docs AWS**

Một đối tượng chứa các metric về một giai đoạn invocation.

- **Kiểu** – `Object`

Đối tượng `RuntimeDoneMetrics` có dạng sau:

```
RuntimeDoneMetrics: Object
- durationMs: Double
- producedBytes?: Integer
```

Sau đây là một đối tượng `RuntimeDoneMetrics` ví dụ:

```
{
    "durationMs": 200.0,
    "producedBytes": 15
}
```

### 2.7. `Span`

**📘 Theo docs AWS**

Một đối tượng chứa chi tiết về một span. Span biểu diễn một đơn vị công việc hoặc thao tác trong một trace. Để biết thêm về span, xem [Span](https://opentelemetry.io/docs/reference/specification/trace/api/#span) trên trang **Tracing API** của website OpenTelemetry Docs.

Lambda hỗ trợ các span sau cho sự kiện `platform.RuntimeDone`:

- Span `responseLatency` mô tả Lambda Event Function mất bao lâu để bắt đầu gửi response.
- Span `responseDuration` mô tả Lambda Event Function mất bao lâu để gửi xong toàn bộ response.
- Span `runtimeOverhead` mô tả Lambda runtime mất bao lâu để báo rằng nó sẵn sàng xử lý lần invoke Event Function tiếp theo. Đây là thời gian runtime cần để gọi API [next invocation](03-06-01-03-01-runtimes-api.md) nhằm lấy event tiếp theo sau khi trả về response của Event Function.

Sau đây là một đối tượng span `responseLatency` ví dụ:

```
{
        "name": "responseLatency", 
        "start": "2022-08-02T12:01:23.521Z",
        "durationMs": 23.02
      }
```

### 2.8. `Status`

**📘 Theo docs AWS**

Một đối tượng mô tả trạng thái của một giai đoạn khởi tạo hoặc invocation. Nếu trạng thái là `failure` hoặc `error`, thì đối tượng `Status` cũng chứa một field `errorType` mô tả lỗi.

- **Kiểu** – `Object`
- **Giá trị trạng thái hợp lệ** – `success`\|`failure`\|`error`\|`timeout`

### 2.9. `TraceContext`

**📘 Theo docs AWS**

Một đối tượng mô tả các thuộc tính của một trace.

- **Kiểu** – `Object`

Đối tượng `TraceContext` có dạng sau:

```
TraceContext: Object
- spanId?: String
- type: TracingType enum
- value: String
```

Sau đây là một đối tượng `TraceContext` ví dụ:

```
{
    "spanId": "073a49012f3c312e",
    "type": "X-Amzn-Trace-Id",
    "value": "Root=1-62e900b2-710d76f009d6e7785905449a;Parent=0efbd19962d95b05;Sampled=1"
}
```

### 2.10. `TracingType`

**📘 Theo docs AWS**

Một string enum mô tả loại tracing trong một đối tượng [`TraceContext`](#29-tracecontext).

- **Kiểu** – `String`
- **Giá trị hợp lệ** – `X-Amzn-Trace-Id`

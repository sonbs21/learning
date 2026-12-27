# Monitoring durable functions

> Nguồn: **AWS Lambda Developer Guide — Monitoring durable functions**
> <https://docs.aws.amazon.com/lambda/latest/dg/durable-monitoring.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [CloudWatch metric](#1-cloudwatch-metric)
   - [1.1. Metric của durable execution](#11-metric-của-durable-execution)
   - [1.2. Metric CloudWatch tiêu chuẩn](#12-metric-cloudwatch-tiêu-chuẩn)
   - [1.3. Tạo CloudWatch alarm](#13-tạo-cloudwatch-alarm)
2. [EventBridge event](#2-eventbridge-event)
   - [2.1. Event thay đổi trạng thái của durable execution](#21-event-thay-đổi-trạng-thái-của-durable-execution)
   - [2.2. Tạo EventBridge rule](#22-tạo-eventbridge-rule)
   - [2.3. Dùng dead-letter queue cùng EventBridge event](#23-dùng-dead-letter-queue-cùng-eventbridge-event)
3. [Tracing bằng AWS X-Ray](#3-tracing-bằng-aws-x-ray)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể giám sát durable functions bằng CloudWatch metric, CloudWatch Logs và tracing. Vì durable functions có thể chạy trong thời gian dài và trải qua nhiều function invocation, việc giám sát chúng đòi hỏi phải hiểu các đặc điểm thực thi riêng, gồm checkpoint, chuyển trạng thái và hành vi replay.

> **Lưu ý**
>
> Để biết thêm về các quota áp dụng cho durable functions, xem [Durable functions quotas](../09%20-%20Lambda%20quotas/09-gettingstarted-limits.md).

## 1. CloudWatch metric

**📘 Theo docs AWS**

Lambda tự động publish metric lên CloudWatch mà không tính thêm phí. Durable functions cung cấp thêm các metric ngoài những metric Lambda tiêu chuẩn, giúp bạn giám sát workflow chạy lâu, việc quản lý trạng thái và mức sử dụng tài nguyên.

### 1.1. Metric của durable execution

**📘 Theo docs AWS**

Lambda phát các metric sau cho durable execution:

| Metric | Mô tả |
| --- | --- |
| ApproximateRunningDurableExecutions | Số durable execution ở trạng thái RUNNING, PAUSING hoặc PAUSED |
| ApproximateRunningDurableExecutionsUtilization | Phần trăm quota số durable execution chạy tối đa của account đang được dùng |
| DurableExecutionDuration | Thời gian thực trôi qua, tính bằng mili giây, mà một durable execution ở trạng thái RUNNING, PAUSING hoặc PAUSED |
| DurableExecutionStarted | Số durable execution đã bắt đầu |
| DurableExecutionStopped | Số durable execution bị stop bằng API StopDurableExecution |
| DurableExecutionSucceeded | Số durable execution hoàn thành thành công |
| DurableExecutionFailed | Số durable execution kết thúc với thất bại |
| DurableExecutionTimedOut | Số durable execution vượt quá execution timeout đã cấu hình |
| DurableExecutionPausing | Số durable execution chuyển sang trạng thái PAUSING vì có một invocation đang diễn ra |
| DurableExecutionPaused | Số durable execution chuyển sang trạng thái PAUSED sau một request PauseDurableExecution |
| DurableExecutionResumed | Số durable execution trở lại trạng thái RUNNING sau một request ResumeDurableExecution |
| DurableExecutionOperations | Tổng tích lũy số thao tác được thực hiện trong một durable execution |
| DurableExecutionStorageWrittenBytes | Tổng tích lũy lượng dữ liệu, tính bằng byte, mà một durable execution lưu lại |

### 1.2. Metric CloudWatch tiêu chuẩn

**📘 Theo docs AWS**

Lambda phát các metric tiêu chuẩn về invocation, hiệu năng và concurrency cho durable functions. Vì một durable execution có thể trải qua nhiều function invocation khi nó đi qua các checkpoint và replay, các metric này hoạt động khác so với function thông thường:

- **Invocations:** Đếm từng function invocation, kể cả replay. Một durable execution có thể tạo ra nhiều điểm dữ liệu invocation.
- **Duration:** Đo từng function invocation riêng. Dùng `DurableExecutionDuration` để biết tổng thời gian của một durable execution.
- **Errors:** Theo dõi các function invocation thất bại. Dùng `DurableExecutionFailed` cho thất bại ở mức execution.

Để xem danh sách đầy đủ các metric Lambda tiêu chuẩn, xem [Types of metrics for Lambda functions](03-10-01-02-monitoring-metrics-types.md).

**💡 Giải thích thêm**

| Muốn biết | Mức invocation | Mức execution |
| --- | --- | --- |
| Đã chạy bao nhiêu lần | `Invocations` (tính cả replay) | `DurableExecutionStarted` |
| Mất bao lâu | `Duration` | `DurableExecutionDuration` (tính cả thời gian chờ) |
| Bao nhiêu lần lỗi | `Errors` | `DurableExecutionFailed` |

### 1.3. Tạo CloudWatch alarm

**📘 Theo docs AWS**

Tạo CloudWatch alarm để nhận thông báo khi metric vượt ngưỡng. Các alarm phổ biến gồm:

- `ApproximateRunningDurableExecutionsUtilization` vượt 80% quota của bạn
- `DurableExecutionFailed` tăng quá một ngưỡng
- `DurableExecutionTimedOut` cho thấy các execution đang timeout
- `DurableExecutionStorageWrittenBytes` tiến gần giới hạn lưu trữ

Để biết thêm thông tin, xem [Using CloudWatch alarms](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/AlarmThatSendsEmail.html).

## 2. EventBridge event

**📘 Theo docs AWS**

Lambda publish các event thay đổi trạng thái durable execution lên EventBridge. Bạn có thể dùng các event này để kích hoạt workflow, gửi thông báo hoặc theo dõi thay đổi vòng đời execution trên các durable function của bạn.

### 2.1. Event thay đổi trạng thái của durable execution

**📘 Theo docs AWS**

Lambda phát một event tới EventBridge mỗi khi một durable execution đổi trạng thái. Các event này có đặc điểm sau:

- **Source:** `aws.lambda`
- **Detail type:** `Durable Execution Status Change`

Event thay đổi trạng thái được publish cho các trạng thái execution sau:

- `RUNNING` - Execution đã bắt đầu
- `SUCCEEDED` - Execution hoàn thành thành công
- `STOPPED` - Execution bị stop bằng API StopDurableExecution
- `FAILED` - Execution thất bại với một lỗi
- `TIMED_OUT` - Execution vượt quá timeout đã cấu hình
- `PAUSING` - Execution đang chờ một invocation đang diễn ra tới checkpoint kế tiếp rồi mới pause
- `PAUSED` - Execution đã pause sau một request PauseDurableExecution
- `RESUMED` - Execution đã resume sau một request ResumeDurableExecution. Trạng thái execution là `RUNNING`.

Nếu bạn pause một execution không có invocation nào đang diễn ra, nó chuyển thẳng sang `PAUSED`, nên Lambda không gửi event `PAUSING`. Để biết thêm về việc pause execution, xem [Pausing and resuming durable executions](03-12-10-02-durable-pause-resume.md).

Việc xóa một execution không gửi event thay đổi trạng thái. Thay vào đó, khi một CloudTrail trail ghi data event `DeleteDurableExecution`, CloudTrail gửi mỗi lời gọi tới EventBridge dưới dạng event `AWS API Call via CloudTrail`. Để biết thêm về việc nhận thông báo khi có người xóa một execution, xem [Audit execution deletions](03-12-10-03-durable-delete.md).

Ví dụ sau cho thấy một event thay đổi trạng thái durable execution:

```json
{
  "version": "0",
  "id": "d019b03c-a8a3-9d58-85de-241e96206538",
  "detail-type": "Durable Execution Status Change",
  "source": "aws.lambda",
  "account": "123456789012",
  "time": "2025-11-20T13:08:22Z",
  "region": "us-east-1",
  "resources": [],
  "detail": {
    "durableExecutionArn": "arn:aws:lambda:us-east-1:123456789012:function:my-function:$LATEST/durable-execution/090c4189-b18b-4296-9d0c-cfd01dc3a122/9f7d84c9-ea3d-3ffc-b3e5-5ec51c34ffc9",
    "durableExecutionName": "order-123",
    "functionArn": "arn:aws:lambda:us-east-1:123456789012:function:my-function:2",
    "status": "RUNNING",
    "startTimestamp": "2025-11-20T13:08:22.345Z"
  }
}
```

Với các trạng thái kết thúc (`SUCCEEDED`, `STOPPED`, `FAILED`, `TIMED_OUT`), event có thêm field `endTimestamp` cho biết execution hoàn thành khi nào.

### 2.2. Tạo EventBridge rule

**📘 Theo docs AWS**

Tạo EventBridge rule để định tuyến các event thay đổi trạng thái durable execution tới các target như Amazon Simple Notification Service, Amazon Simple Queue Service hoặc các Lambda function khác.

Ví dụ sau tạo một rule khớp với mọi thay đổi trạng thái durable execution:

```json
{
  "source": ["aws.lambda"],
  "detail-type": ["Durable Execution Status Change"]
}
```

Ví dụ sau tạo một rule chỉ khớp với các execution thất bại:

```json
{
  "source": ["aws.lambda"],
  "detail-type": ["Durable Execution Status Change"],
  "detail": {
    "status": ["FAILED"]
  }
}
```

Ví dụ sau tạo một rule khớp với các thay đổi trạng thái của một function cụ thể:

```json
{
  "source": ["aws.lambda"],
  "detail-type": ["Durable Execution Status Change"],
  "detail": {
    "functionArn": [{
      "prefix": "arn:aws:lambda:us-east-1:123456789012:function:my-function"
    }]
  }
}
```

Để biết thêm về việc tạo EventBridge rule, xem [Amazon EventBridge tutorials](https://docs.aws.amazon.com/eventbridge/latest/userguide/eb-tutorial.html) trong EventBridge User Guide.

### 2.3. Dùng dead-letter queue cùng EventBridge event

**📘 Theo docs AWS**

EventBridge status change event thông báo theo thời gian thực khi một durable execution chuyển sang trạng thái FAILED, STOPPED hoặc TIMED_OUT, nhưng chúng không chứa event payload gốc đã kích hoạt execution. Để giữ lại event kích hoạt cho việc phân tích hoặc xử lý lại sau này, hãy cấu hình một dead-letter queue (DLQ) trên durable function.

Khi một durable execution thất bại sau một invocation bất đồng bộ, Lambda gửi event kích hoạt gốc tới DLQ đã cấu hình. Hãy dùng EventBridge event và DLQ cùng nhau để có một chiến lược xử lý lỗi toàn diện:

- **EventBridge event** – Kích hoạt cảnh báo ngay lập tức, cập nhật dashboard hoặc khởi động workflow khắc phục khi execution thất bại.
- **Dead-letter queue** – Giữ event payload gốc để bạn có thể kiểm tra điều gì gây ra lỗi, debug vấn đề, và tùy chọn xử lý lại event sau khi khắc phục nguyên nhân gốc.

Để biết về cách cấu hình DLQ trên function, xem [Dead-letter queues](03-08-02-03-invocation-async-retain-records.md).

## 3. Tracing bằng AWS X-Ray

**📘 Theo docs AWS**

Bạn có thể bật X-Ray tracing trên durable functions. Lambda truyền X-Ray trace header vào durable execution, cho phép bạn theo dấu các request xuyên suốt workflow.

Để bật X-Ray tracing bằng Lambda console, chọn function của bạn, rồi chọn Configuration, Monitoring and operations tools, và bật Active tracing ở mục X-Ray.

Để bật X-Ray tracing bằng AWS CLI:

```
aws lambda update-function-configuration \
    --function-name my-durable-function \
    --tracing-config Mode=Active
```

Để bật AWS X-Ray tracing bằng AWS SAM:

```yaml
Resources:
  MyDurableFunction:
    Type: AWS::Serverless::Function
    Properties:
      Tracing: Active
      DurableConfig:
        ExecutionTimeout: 3600
```

Để biết thêm về X-Ray, xem [AWS X-Ray Developer Guide](https://docs.aws.amazon.com/xray/latest/devguide/aws-xray.html).

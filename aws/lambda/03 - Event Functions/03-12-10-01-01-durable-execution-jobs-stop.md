# Stopping executions in bulk

> Nguồn: **AWS Lambda Developer Guide — Stopping executions in bulk**
> <https://docs.aws.amazon.com/lambda/latest/dg/durable-execution-jobs-stop.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Khởi động một stop job](#1-khởi-động-một-stop-job)
   - [1.1. Xem trước stop job bằng dry run](#11-xem-trước-stop-job-bằng-dry-run)
2. [Tiến độ của stop job](#2-tiến-độ-của-stop-job)
3. [Xử lý sự cố stop job](#3-xử-lý-sự-cố-stop-job)
4. [Giới hạn của stop job](#4-giới-hạn-của-stop-job)
5. [Event của stop job trong CloudTrail](#5-event-của-stop-job-trong-cloudtrail)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Để stop nhiều durable execution của một function cùng lúc, gọi [StopDurableExecutionsByFunction](https://docs.aws.amazon.com/lambda/latest/api/API_StopDurableExecutionsByFunction.html). Bạn chỉ định những execution cần stop theo trạng thái, phiên bản function và thời điểm bắt đầu, và Lambda khởi động một [durable execution job](03-12-10-01-00-durable-execution-jobs.md) để stop các execution khớp. Mặc định, job chỉ stop những execution bắt đầu trước khi bạn khởi động job.

Ví dụ, bạn có thể stop hàng loạt execution khi:

- Một bug hoặc một sự cố khiến nhiều execution ở trạng thái hỏng, và bạn muốn kết thúc tất cả.
- Bạn đã deploy bản sửa ở một phiên bản mới, và muốn stop các execution vẫn đang chạy trên phiên bản cũ.
- Bạn muốn dọn dẹp các execution đã pause mà bạn không còn cần.

Mỗi execution mà job stop kết thúc giống như một execution bạn stop bằng [StopDurableExecution](https://docs.aws.amazon.com/lambda/latest/api/API_StopDurableExecution.html). Trạng thái của nó chuyển thành `STOPPED`, và bạn không thể resume nó. Stop một execution không hoàn tác công việc mà các step đã hoàn thành đã làm. Để biết thêm thông tin, xem [Stopping an execution](03-12-10-00-durable-managing-executions.md).

Một job có thể để lại một số execution khớp vẫn còn mở:

- Job không stop một execution trong lúc nó đang `PAUSING`.
- Job tìm execution theo cùng cách như [ListDurableExecutionsByFunction](https://docs.aws.amazon.com/lambda/latest/api/API_ListDurableExecutionsByFunction.html), vốn nhất quán sau cùng, nên nó có thể bỏ sót một execution bắt đầu trước job nhưng chưa có trong danh sách.

Để kiểm tra các execution vẫn còn mở sau khi job kết thúc, gọi [ListDurableExecutionsByFunction](https://docs.aws.amazon.com/lambda/latest/api/API_ListDurableExecutionsByFunction.html). Để stop chúng, khởi động một job khác với cùng phiên bản và trạng thái, và truyền giá trị `StartedBefore` của job đầu tiên làm `--started-before`.

## 1. Khởi động một stop job

**📘 Theo docs AWS**

Để khởi động một stop job, principal cần `lambda:StopDurableExecutionsByFunction` trên function và `lambda:StopDurableExecution` trên các durable execution của function. Để xem chi tiết và một policy ví dụ, xem [Permissions for stopping executions in bulk](03-12-06-durable-security.md).

Gọi [StopDurableExecutionsByFunction](https://docs.aws.amazon.com/lambda/latest/api/API_StopDurableExecutionsByFunction.html) với tên function và các trạng thái của những execution cần stop. Trong ví dụ sau, hãy thay tên function, phiên bản và lý do bằng giá trị của bạn:

```bash
aws lambda stop-durable-executions-by-function \
  --function-name arn:aws:lambda:us-east-1:123456789012:function:myDurableFunction \
  --qualifier 3 \
  --execution-statuses RUNNING PAUSED \
  --stop-reason "Order service outage"
```

Nếu policy của bạn chỉ cấp cho một version ARN, hãy đưa phiên bản vào tên function thay vì dùng `--qualifier`.

Để stop các execution của mọi phiên bản, bỏ `--qualifier` và dùng tên function không có phiên bản.

Response gồm job ID:

```json
{
    "JobId": "0k3m9x2q7vh1z5r8c4EXAMPLE",
    "JobStatus": "IN_PROGRESS",
    "JobType": "StopDurableExecutionsByFunction",
    "StartTimestamp": "2026-07-14T08:30:00Z"
}
```

Trước tiên job đếm các execution khớp với bộ lọc của bạn, rồi stop chúng. Một stop job có thể chạy tới 12 giờ. Nó kết thúc khi đã xử lý mọi execution khớp, khi thất bại, hoặc khi bạn hủy nó. Nếu sau 12 giờ vẫn còn chạy, trạng thái của nó chuyển thành `TIMED_OUT`.

Stop job stop các execution với tốc độ do Lambda quản lý, và không dùng quota request [StopDurableExecution](https://docs.aws.amazon.com/lambda/latest/api/API_StopDurableExecution.html) của bạn. Trong lúc một job chạy, bạn vẫn có thể tự gọi [StopDurableExecution](https://docs.aws.amazon.com/lambda/latest/api/API_StopDurableExecution.html) để stop từng execution.

### 1.1. Xem trước stop job bằng dry run

**📘 Theo docs AWS**

Để xem một job sẽ stop bao nhiêu execution trước khi thực sự stop chúng, thêm `--dry-run`. Job đếm các execution khớp và hoàn thành mà không stop execution nào:

```bash
aws lambda stop-durable-executions-by-function \
  --function-name arn:aws:lambda:us-east-1:123456789012:function:myDurableFunction \
  --execution-statuses RUNNING \
  --dry-run
```

**💡 Giải thích thêm**

Vì execution đã stop không resume được, nên chạy theo thứ tự: `--dry-run` để đếm trước, xem số lượng có hợp lý không, rồi mới chạy thật với đúng các bộ lọc đó.

## 2. Tiến độ của stop job

**📘 Theo docs AWS**

Để lấy tiến độ của một stop job, gọi [GetDurableExecutionJob](https://docs.aws.amazon.com/lambda/latest/api/API_GetDurableExecutionJob.html). Với stop job, response gồm `StopDurableExecutionsByFunctionDetails`. Để biết thêm thông tin, xem [Tracking jobs](03-12-10-01-00-durable-execution-jobs.md).

```json
{
    "JobId": "0k3m9x2q7vh1z5r8c4EXAMPLE",
    "JobStatus": "COMPLETED",
    "JobType": "StopDurableExecutionsByFunction",
    "StartTimestamp": "2026-07-14T08:30:00Z",
    "EndTimestamp": "2026-07-14T08:35:22Z",
    "StopDurableExecutionsByFunctionDetails": {
        "Qualifier": "3",
        "ExecutionStatuses": ["RUNNING", "PAUSED"],
        "StartedBefore": "2026-07-14T08:30:00Z",
        "DryRun": false,
        "ApproximateExecutionsToStopCount": 4800,
        "StoppedExecutionCount": 4795,
        "StopReason": "Order service outage"
    }
}
```

`ApproximateExecutionsToStopCount` là số execution khớp với bộ lọc của bạn khi job đếm chúng. Nó có thể tăng trong lúc job có trạng thái `IN_PROGRESS`. `StoppedExecutionCount` là số execution mà job đã xử lý, gồm cả các execution đã kết thúc sẵn khi job xử lý tới chúng.

Cả hai số đều là xấp xỉ vì các execution có thể đổi trạng thái trong lúc job chạy.

## 3. Xử lý sự cố stop job

**📘 Theo docs AWS**

**Tìm hiểu vì sao một job thất bại**

Nếu một stop job có trạng thái `FAILED` hoặc `TIMED_OUT`, gọi [GetDurableExecutionJob](https://docs.aws.amazon.com/lambda/latest/api/API_GetDurableExecutionJob.html) và xem `FailureReason`. Để stop các execution còn lại sau khi bạn đã khắc phục nguyên nhân, khởi động một job mới với cùng phiên bản và trạng thái, và truyền giá trị `StartedBefore` của job đầu tiên làm `--started-before`. Nếu bạn bỏ `--started-before`, job mới cũng có thể stop các execution bắt đầu sau job đầu tiên.

Một lý do phổ biến khiến job thất bại là principal đã khởi động nó không được phép `lambda:StopDurableExecution`. Job thất bại ở request đầu tiên bị từ chối, và `FailureReason` cho thấy lỗi của request đó:

```json
{
    "JobStatus": "FAILED",
    "FailureReason": "Failed to stop execution arn:aws:lambda:us-east-1:123456789012:function:myDurableFunction:3/durable-execution/my-execution-name/my-execution-id: User: arn:aws:sts::123456789012:assumed-role/my-role/my-session is not authorized to perform: lambda:StopDurableExecution on resource: arn:aws:lambda:us-east-1:123456789012:function:myDurableFunction:3/durable-execution/my-execution-name/my-execution-id because no identity-based policy allows the lambda:StopDurableExecution action",
    ...
}
```

Để khắc phục, hãy cho phép `lambda:StopDurableExecution` trên các durable execution của function, và đảm bảo không có policy nào từ chối nó. Để biết thêm thông tin, xem [Permissions for stopping executions in bulk](03-12-06-durable-security.md).

**Tìm hiểu job nào đã stop một execution và vì sao**

Gọi [GetDurableExecution](https://docs.aws.amazon.com/lambda/latest/api/API_GetDurableExecution.html) cho execution đã stop. Nếu một job đã stop nó, lỗi của execution có loại `StoppedByDurableExecutionJob` và message `Stopped by Job: job-id`:

```bash
aws lambda get-durable-execution \
  --durable-execution-arn arn:aws:lambda:us-east-1:123456789012:function:myDurableFunction:3/durable-execution/my-execution-name/my-execution-id
```

```json
{
    "Status": "STOPPED",
    "Error": {
        "ErrorType": "StoppedByDurableExecutionJob",
        "ErrorMessage": "Stopped by Job: 0k3m9x2q7vh1z5r8c4EXAMPLE"
    },
    ...
}
```

Sau đó gọi [GetDurableExecutionJob](https://docs.aws.amazon.com/lambda/latest/api/API_GetDurableExecutionJob.html) với tên function và job ID đó. Response cho thấy bộ lọc của job, tiến độ của nó và `StopReason` được cung cấp khi job bắt đầu. Lý do này không được sao chép vào các execution.

```bash
aws lambda get-durable-execution-job \
  --function-name arn:aws:lambda:us-east-1:123456789012:function:myDurableFunction \
  --job-id 0k3m9x2q7vh1z5r8c4EXAMPLE
```

## 4. Giới hạn của stop job

**📘 Theo docs AWS**

Các giới hạn sau áp dụng cho stop job, ngoài các quy tắc ở [Job limits](03-12-10-01-00-durable-execution-jobs.md). Bạn không thể tăng chúng.

- **Số stop job đang hoạt động** – 5 cho mỗi account trong mỗi AWS Region, kể cả dry run. Nếu bạn đã có 5 stop job đang hoạt động, [StopDurableExecutionsByFunction](https://docs.aws.amazon.com/lambda/latest/api/API_StopDurableExecutionsByFunction.html) trả về `TooManyRequestsException`.
- **Thời lượng tối đa** – 12 giờ. Một stop job vẫn đang chạy sau 12 giờ kết thúc với trạng thái `TIMED_OUT`.

## 5. Event của stop job trong CloudTrail

**📘 Theo docs AWS**

Khi bạn khởi động một stop job, CloudTrail ghi một management event `StopDurableExecutionsByFunction`. `responseElements` của nó gồm job ID. Sau đó job tạo một data event `StopDurableExecution` cho mỗi execution mà nó stop. Để liên kết một data event với job và với request đã khởi động nó, dùng các field `jobId` và `parentRequestId` trong `additionalEventData`. Để biết thêm thông tin, xem [Logging jobs with CloudTrail](03-12-10-01-00-durable-execution-jobs.md).

Ví dụ sau cho thấy event của một request [StopDurableExecutionsByFunction](https://docs.aws.amazon.com/lambda/latest/api/API_StopDurableExecutionsByFunction.html):

```json
{
  "eventVersion": "1.11",
  "userIdentity": {
    "type": "AssumedRole",
    "principalId": "A1B2C3D4E5F6G7EXAMPLE:my-session",
    "arn": "arn:aws:sts::111122223333:assumed-role/MyOperatorRole/my-session",
    "accountId": "111122223333",
    "sessionContext": {
      "sessionIssuer": {
        "type": "Role",
        "principalId": "A1B2C3D4E5F6G7EXAMPLE",
        "arn": "arn:aws:iam::111122223333:role/MyOperatorRole",
        "accountId": "111122223333",
        "userName": "MyOperatorRole"
      }
    }
  },
  "eventTime": "2026-07-14T08:30:00Z",
  "eventSource": "lambda.amazonaws.com",
  "eventName": "StopDurableExecutionsByFunction",
  "awsRegion": "us-east-1",
  "sourceIPAddress": "192.0.2.1",
  "requestParameters": {
    "functionName": "arn:aws:lambda:us-east-1:111122223333:function:myDurableFunction",
    "executionStatuses": [
      "RUNNING"
    ],
    "stopReason": "Order service outage"
  },
  "responseElements": {
    "jobId": "3n8w1c6r9k2v5x0m7qEXAMPLE",
    "jobStatus": "IN_PROGRESS",
    "jobType": "StopDurableExecutionsByFunction",
    "startTimestamp": 1784017800.123
  },
  "additionalEventData": {
    "functionVersion": "arn:aws:lambda:us-east-1:111122223333:function:myDurableFunction"
  },
  "requestID": "a1b2c3d4-5678-90ab-cdef-EXAMPLE11111",
  "eventID": "a1b2c3d4-5678-90ab-cdef-EXAMPLE22222",
  "readOnly": false,
  "resources": [
    {
      "accountId": "111122223333",
      "type": "AWS::Lambda::Function",
      "ARN": "arn:aws:lambda:us-east-1:111122223333:function:myDurableFunction"
    }
  ],
  "eventType": "AwsApiCall",
  "managementEvent": true,
  "recipientAccountId": "111122223333",
  "eventCategory": "Management"
}
```

Ví dụ sau cho thấy một event `StopDurableExecution` của một lần stop do job trong ví dụ trước thực hiện:

```json
{
  "eventVersion": "1.11",
  "userIdentity": {
    "type": "AssumedRole",
    "principalId": "A1B2C3D4E5F6G7EXAMPLE:my-session",
    "arn": "arn:aws:sts::111122223333:assumed-role/MyOperatorRole/my-session",
    "accountId": "111122223333",
    "sessionContext": {
      "sessionIssuer": {
        "type": "Role",
        "principalId": "A1B2C3D4E5F6G7EXAMPLE",
        "arn": "arn:aws:iam::111122223333:role/MyOperatorRole",
        "accountId": "111122223333",
        "userName": "MyOperatorRole"
      }
    },
    "invokedBy": "lambda.amazonaws.com"
  },
  "eventTime": "2026-07-14T08:30:01Z",
  "eventSource": "lambda.amazonaws.com",
  "eventName": "StopDurableExecution",
  "awsRegion": "us-east-1",
  "sourceIPAddress": "lambda.amazonaws.com",
  "userAgent": "lambda.amazonaws.com",
  "requestParameters": {
    "error": "HIDDEN_DUE_TO_SECURITY_REASONS",
    "durableExecutionArn": "arn:aws:lambda:us-east-1:111122223333:function:myDurableFunction:$LATEST/durable-execution/my-execution-name/a1b2c3d4-5678-90ab-cdef-EXAMPLE33333"
  },
  "responseElements": {
    "stopTimestamp": 1784017801.456
  },
  "additionalEventData": {
    "jobId": "3n8w1c6r9k2v5x0m7qEXAMPLE",
    "parentRequestId": "a1b2c3d4-5678-90ab-cdef-EXAMPLE11111",
    "functionVersion": "arn:aws:lambda:us-east-1:111122223333:function:myDurableFunction:$LATEST"
  },
  "requestID": "a1b2c3d4-5678-90ab-cdef-EXAMPLE44444",
  "eventID": "a1b2c3d4-5678-90ab-cdef-EXAMPLE55555",
  "readOnly": false,
  "resources": [
    {
      "accountId": "111122223333",
      "type": "AWS::Lambda::Function",
      "ARN": "arn:aws:lambda:us-east-1:111122223333:function:myDurableFunction"
    }
  ],
  "eventType": "AwsApiCall",
  "managementEvent": false,
  "recipientAccountId": "111122223333",
  "eventCategory": "Data"
}
```

Data event chỉ được ghi nếu bạn cấu hình một trail ghi Lambda data event. Để biết thêm thông tin, xem [CloudTrail logging](03-12-06-durable-security.md).

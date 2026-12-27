# Pausing and resuming durable executions

> Nguồn: **AWS Lambda Developer Guide — Pausing and resuming durable executions**
> <https://docs.aws.amazon.com/lambda/latest/dg/durable-pause-resume.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Điều kiện cần](#1-điều-kiện-cần)
2. [Pause một execution](#2-pause-một-execution)
3. [Resume một execution](#3-resume-một-execution)
4. [Stop một execution đã pause](#4-stop-một-execution-đã-pause)
5. [Trạng thái execution trong lúc pause](#5-trạng-thái-execution-trong-lúc-pause)
6. [Những gì vẫn chạy khi execution bị pause](#6-những-gì-vẫn-chạy-khi-execution-bị-pause)
7. [Execution timeout trong lúc pause](#7-execution-timeout-trong-lúc-pause)
8. [Giám sát các execution đã pause](#8-giám-sát-các-execution-đã-pause)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể pause một durable execution đang chạy và resume nó sau mà không mất tiến độ. Trong lúc một execution bị pause, không phần code nào của nó chạy cho tới khi bạn resume. Khi bạn resume execution, nó tiếp tục từ checkpoint cuối cùng trên cùng phiên bản function.

Mỗi request pause áp dụng cho một execution. Để pause nhiều execution, ví dụ mọi execution đang chạy của một function, hãy liệt kê chúng bằng [ListDurableExecutionsByFunction](https://docs.aws.amazon.com/lambda/latest/api/API_ListDurableExecutionsByFunction.html) và gọi [PauseDurableExecution](https://docs.aws.amazon.com/lambda/latest/api/API_PauseDurableExecution.html) cho từng cái. Pause không ngăn các execution mới bắt đầu. Để ngăn cả các execution mới, hãy tắt các event source mapping của function hoặc ngừng invoke function.

Ví dụ, bạn có thể pause execution khi:

- Một dependency downstream đang suy giảm, và các invocation tiếp theo có thể dùng hết lượt retry hoặc ghi dữ liệu không nhất quán.
- Đang có một đợt deploy, và bạn không muốn các execution gọi vào những hệ thống đang thay đổi.
- Một execution hoạt động khác thường, và bạn muốn ngăn nó tiếp tục trong lúc điều tra.

Nếu bạn invoke function với execution name của một execution đang bị pause, Lambda trả về execution hiện có. Execution đó vẫn ở trạng thái pause, và Lambda không khởi động execution mới.

## 1. Điều kiện cần

**📘 Theo docs AWS**

Việc pause và resume cần các action `lambda:PauseDurableExecution` và `lambda:ResumeDurableExecution` trên durable execution ARN. Để biết thêm thông tin, xem [Permissions for managing durable executions](03-12-06-durable-security.md).

Nếu durable function của bạn dùng AWS Key Management Service (AWS KMS) customer managed key, các request pause và resume cần `kms:Decrypt` trên key. Lambda cũng mã hóa lý do pause và resume bằng key đó. Để biết thêm thông tin, xem [Encrypting AWS Lambda durable execution data](03-12-07-durable-encryption.md).

Để pause một execution trong lúc một invocation đang diễn ra, hãy dùng một trong các phiên bản AWS Durable Execution SDK sau trở lên:

- JavaScript và TypeScript (`@aws/durable-execution-sdk-js`) – 2.5.0
- Python (`aws-durable-execution-sdk-python`) – 2.1.0
- Java (`aws-durable-execution-sdk-java`) – 2.3.0
- Go (`github.com/aws/aws-durable-execution-sdk-go`) – 1.0.0
- Rust (`aws-durable-execution-sdk`) – 1.0.0
- C# (.NET) (`Amazon.Lambda.DurableExecution`) – 2.2.0

## 2. Pause một execution

**📘 Theo docs AWS**

Để pause một execution, gọi [PauseDurableExecution](https://docs.aws.amazon.com/lambda/latest/api/API_PauseDurableExecution.html) với execution ARN. Bạn có thể kèm một lý do, Lambda sẽ ghi nó vào lịch sử execution. Trong ví dụ sau, hãy thay execution ARN và lý do bằng giá trị của bạn:

```bash
aws lambda pause-durable-execution \
  --durable-execution-arn arn:aws:lambda:us-east-1:123456789012:function:myDurableFunction:my-function-version/durable-execution/my-execution-name/my-execution-id \
  --reason "Payment service outage"
```

Lệnh này dùng các tùy chọn sau:

- `--durable-execution-arn` – ARN của durable execution cần pause.
- `--reason` – (Không bắt buộc) Mô tả vì sao bạn pause execution.

Mặc định, execution timeout cũng tạm dừng. Để nó tiếp tục chạy, thêm `--no-execution-timeout-paused`. Để biết thêm thông tin, xem [Execution timeout trong lúc pause](#7-execution-timeout-trong-lúc-pause).

Để kiểm tra trạng thái, gọi [GetDurableExecution](https://docs.aws.amazon.com/lambda/latest/api/API_GetDurableExecution.html). Trong lúc execution đang `PAUSING` hoặc `PAUSED`, response gồm `PauseDetails`:

```json
{
    "Status": "PAUSED",
    "PauseDetails": {
        "PauseRequestTimestamp": "2026-06-14T10:20:00Z",
        "Reason": "Payment service outage",
        "ExecutionTimeoutPaused": true
    },
    ...
}
```

Response chỉ gồm lý do nếu bạn đặt `IncludeExecutionData` là `true`, cũng là giá trị mặc định.

Mỗi execution có thể nhận tới 1.000 request pause và resume. Sau khi một execution đạt quota này, [PauseDurableExecution](https://docs.aws.amazon.com/lambda/latest/api/API_PauseDurableExecution.html) trả về `ServiceQuotaExceededException`. Bạn vẫn có thể resume execution nếu nó đang bị pause, nhưng không thể pause nó lần nữa. Để biết thêm thông tin, xem [Durable functions](../09%20-%20Lambda%20quotas/09-gettingstarted-limits.md) trong [Lambda quotas](../09%20-%20Lambda%20quotas/09-gettingstarted-limits.md).

**💡 Giải thích thêm**

AWS CLI 2.32.21 chưa có lệnh `pause-durable-execution`. Nếu CLI báo lệnh không hợp lệ, hãy cập nhật AWS CLI.

## 3. Resume một execution

**📘 Theo docs AWS**

Để resume một execution, gọi [ResumeDurableExecution](https://docs.aws.amazon.com/lambda/latest/api/API_ResumeDurableExecution.html). Bạn có thể resume một execution đang `PAUSED` hoặc `PAUSING`. Trong ví dụ sau, hãy thay execution ARN và lý do bằng giá trị của bạn:

```bash
aws lambda resume-durable-execution \
  --durable-execution-arn arn:aws:lambda:us-east-1:123456789012:function:myDurableFunction:my-function-version/durable-execution/my-execution-name/my-execution-id \
  --reason "Payment service recovered"
```

Lệnh này dùng các tùy chọn sau:

- `--durable-execution-arn` – ARN của durable execution cần resume.
- `--reason` – (Không bắt buộc) Mô tả vì sao bạn resume execution.

Sau khi trạng thái chuyển thành `RUNNING`, điều xảy ra tiếp theo phụ thuộc vào trạng thái của execution:

- Nếu lần pause đã ngắt một invocation, hoặc một thao tác đã hoàn thành trong lúc execution bị pause, Lambda invoke function của bạn khi execution được resume.
- Nếu execution vẫn đang chờ các thao tác còn dang dở, Lambda invoke function của bạn khi chúng hoàn thành.

Nếu bạn gọi [ResumeDurableExecution](https://docs.aws.amazon.com/lambda/latest/api/API_ResumeDurableExecution.html) sau khi pause nhưng trước khi trạng thái chuyển thành `PAUSING` hoặc `PAUSED`, Lambda trả về `ResourceConflictException`. Hãy kiểm tra trạng thái bằng [GetDurableExecution](https://docs.aws.amazon.com/lambda/latest/api/API_GetDurableExecution.html) rồi thử lại.

## 4. Stop một execution đã pause

**📘 Theo docs AWS**

Để kết thúc một execution `PAUSED` hoặc `PAUSING` mà không resume nó, gọi [StopDurableExecution](https://docs.aws.amazon.com/lambda/latest/api/API_StopDurableExecution.html). Để biết thêm thông tin, xem [Stopping an execution](03-12-10-00-durable-managing-executions.md).

## 5. Trạng thái execution trong lúc pause

**📘 Theo docs AWS**

Khi bạn pause một execution, trạng thái mới của nó phụ thuộc vào việc function của bạn có đang chạy lúc Lambda xử lý yêu cầu pause hay không:

- **Function của bạn không chạy** – Execution đang chờ, ví dụ chờ một wait, một callback, độ trễ retry step hoặc một child execution. Trạng thái chuyển từ `RUNNING` thành `PAUSED`.
- **Function của bạn đang chạy** – Trạng thái chuyển thành `PAUSING`. Code của bạn tiếp tục chạy cho tới khi lưu checkpoint kế tiếp, chẳng hạn khi một step hoàn thành. Lambda lưu checkpoint đó và kết thúc invocation, rồi trạng thái chuyển thành `PAUSED`.

Trạng thái không thay đổi trong lúc gọi [PauseDurableExecution](https://docs.aws.amazon.com/lambda/latest/api/API_PauseDurableExecution.html), nên [GetDurableExecution](https://docs.aws.amazon.com/lambda/latest/api/API_GetDurableExecution.html) vẫn có thể báo `RUNNING` sau khi lời gọi thành công. Để xác nhận trạng thái mới, gọi lại [GetDurableExecution](https://docs.aws.amazon.com/lambda/latest/api/API_GetDurableExecution.html).

Trong lúc execution đang `PAUSING`:

- Một step đang chạy lúc bạn pause execution sẽ hoàn thành và lưu kết quả của nó.
- Nếu invocation trả về kết quả hoặc lỗi trước khi tới một checkpoint khác, execution thành công hoặc thất bại như bình thường và không bị pause.
- Execution có thể ở trạng thái `PAUSING` trong suốt thời gian invocation cần để tới checkpoint kế tiếp, tối đa bằng function timeout.
- Gọi lại [PauseDurableExecution](https://docs.aws.amazon.com/lambda/latest/api/API_PauseDurableExecution.html) không có tác dụng. Lý do và các tùy chọn của request pause đầu tiên vẫn có hiệu lực.
- Gọi [ResumeDurableExecution](https://docs.aws.amazon.com/lambda/latest/api/API_ResumeDurableExecution.html) sẽ hủy lần pause, và invocation đang chạy tiếp tục qua checkpoint kế tiếp.

**💡 Giải thích thêm**

| Lúc gọi pause | Trạng thái đi qua |
| --- | --- |
| Function đang chờ (wait, callback...) | `RUNNING` → `PAUSED` |
| Function đang chạy code | `RUNNING` → `PAUSING` → (checkpoint kế tiếp) → `PAUSED` |
| Function đang chạy và kết thúc trước checkpoint kế tiếp | `RUNNING` → `PAUSING` → thành công hoặc thất bại |

## 6. Những gì vẫn chạy khi execution bị pause

**📘 Theo docs AWS**

Pause ngăn Lambda invoke function của bạn. Nó không dừng các thao tác đang dang dở:

- Thời lượng wait vẫn trôi qua.
- Hệ thống bên ngoài vẫn có thể hoàn thành callback và gửi heartbeat, và callback vẫn có thể timeout.
- Các chained invocation và child execution tiếp tục chạy. Pause một execution cha không pause các child execution của nó.
- Độ trễ retry step vẫn trôi qua.

Lambda ghi các lần hoàn thành này vào lịch sử execution. Khi bạn resume execution, function của bạn xử lý tất cả chúng trong invocation kế tiếp.

Một execution đã pause vẫn còn mở. Nó được tính vào quota số durable execution đang chạy, và bạn tiếp tục trả tiền cho dữ liệu execution mà Lambda lưu. Vì Lambda không invoke function của bạn, một execution đã pause không phát sinh phí invocation.

## 7. Execution timeout trong lúc pause

**📘 Theo docs AWS**

Tham số `ExecutionTimeoutPaused` của [PauseDurableExecution](https://docs.aws.amazon.com/lambda/latest/api/API_PauseDurableExecution.html) kiểm soát [execution timeout](03-12-01-durable-basic-concepts.md) có tiếp tục chạy trong lúc execution bị pause hay không:

- `true` (mặc định) – Execution timeout dừng lại khi trạng thái chuyển thành `PAUSED`. Khi bạn resume execution, Lambda kéo dài timeout thêm đúng khoảng thời gian execution đã bị pause. Kể cả khi timeout được tạm dừng, một execution vẫn timeout sau 366 ngày kể từ khi bắt đầu.
- `false` – Execution timeout tiếp tục chạy, và execution có thể timeout trong lúc bị pause.

Trong cả hai trường hợp, execution timeout tiếp tục chạy khi trạng thái là `PAUSING`, vì code function của bạn vẫn đang chạy.

Để xem khi nào một execution sẽ timeout, gọi [GetDurableExecution](https://docs.aws.amazon.com/lambda/latest/api/API_GetDurableExecution.html) và xem `ExpectedExecutionTimeoutTimestamp`. Nếu `ExecutionTimeoutPaused` là `true` (mặc định), hạn chót của execution phụ thuộc vào lúc bạn resume nó. Trong lúc execution bị pause, `ExpectedExecutionTimeoutTimestamp` cho thấy thời điểm muộn nhất có thể, 366 ngày sau khi execution bắt đầu. Khi bạn resume execution, giá trị này chuyển thành hạn chót ban đầu cộng thời gian execution đã bị pause, tối đa 366 ngày sau khi execution bắt đầu. Nếu `ExecutionTimeoutPaused` là `false`, giá trị không thay đổi.

**💡 Giải thích thêm**

Ví dụ: execution timeout 24 giờ, pause ở giờ thứ 10 và resume sau 5 giờ.

| `ExecutionTimeoutPaused` | Hạn chót tính từ lúc bắt đầu | Còn lại sau khi resume |
| --- | --- | --- |
| `true` | 24 + 5 = 29 giờ | 14 giờ |
| `false` | 24 giờ | 9 giờ |

## 8. Giám sát các execution đã pause

**📘 Theo docs AWS**

Để tìm các execution đã pause, gọi [ListDurableExecutionsByFunction](https://docs.aws.amazon.com/lambda/latest/api/API_ListDurableExecutionsByFunction.html) với bộ lọc trạng thái `PAUSED` hoặc `PAUSING`. Danh sách này nhất quán sau cùng, nên một thay đổi trạng thái có thể xuất hiện trong [GetDurableExecution](https://docs.aws.amazon.com/lambda/latest/api/API_GetDurableExecution.html) trước khi xuất hiện trong danh sách.

Lambda ghi các event `ExecutionPaused` và `ExecutionResumed` vào lịch sử execution. Bạn có thể xem chúng bằng [GetDurableExecutionHistory](https://docs.aws.amazon.com/lambda/latest/api/API_GetDurableExecutionHistory.html):

```json
{
    "EventType": "ExecutionPaused",
    "EventId": 12,
    "EventTimestamp": "2026-06-14T10:30:00Z",
    "ExecutionPausedDetails": {
        "PauseRequestTimestamp": "2026-06-14T10:20:00Z",
        "Reason": {
            "Payload": "Payment service outage",
            "Truncated": false
        },
        "ExecutionTimeoutPaused": true
    }
}
```

`EventTimestamp` là lúc execution được pause hoặc resume, còn `PauseRequestTimestamp` hoặc `ResumeRequestTimestamp` là lúc bạn gửi request.

Để giám sát việc pause và resume trên các execution của bạn, dùng [CloudWatch metric](03-12-12-durable-monitoring.md) và [EventBridge status change event](03-12-12-durable-monitoring.md) cho durable execution.

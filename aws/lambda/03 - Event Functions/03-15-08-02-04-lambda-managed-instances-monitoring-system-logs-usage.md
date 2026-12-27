# Using capacity provider system logs

> Nguồn: **AWS Lambda Developer Guide — Using capacity provider system logs**
> <https://docs.aws.amazon.com/lambda/latest/dg/lambda-managed-instances-monitoring-system-logs-usage.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Tìm và truy vấn system log](#1-tìm-và-truy-vấn-system-log)
2. [Log FunctionLifecycle](#2-log-functionlifecycle)
3. [Log ExecutionEnvironmentLifecycle](#3-log-executionenvironmentlifecycle)
4. [Log Autoscaling](#4-log-autoscaling)
5. [Log InstanceLifecycle](#5-log-instancelifecycle)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

System log của capacity provider ghi lại những gì Lambda làm thay bạn. Chủ đề này giải thích cách tìm log, cách lọc chúng, và cách đọc và liên hệ từng loại log. Để xem danh sách đầy đủ các sự kiện và field metadata, xem [Capacity provider system log event reference](03-15-08-02-03-lambda-managed-instances-monitoring-system-log-events.md).

**💡 Giải thích thêm**

| Gặp vấn đề | Đọc loại log |
| --- | --- |
| Publish xong nhưng phiên bản không active | `FunctionLifecycle` trước, rồi theo reason code |
| Code lỗi lúc khởi tạo | `ExecutionEnvironmentLifecycle` |
| Bị throttle mà không scale thêm | `Autoscaling` |
| Không khởi chạy được instance | `InstanceLifecycle` |

## 1. Tìm và truy vấn system log

**📘 Theo docs AWS**

Lambda gửi system log tới log group của capacity provider trong CloudWatch Logs. Để tìm log group và xem log, xem [Viewing CloudWatch logs for capacity providers](03-15-08-02-05-02-lambda-managed-instances-cwl-view-logs.md).

Mỗi log entry là một đối tượng JSON, nên bạn có thể chọn sự kiện theo bất kỳ field nào. Dùng field `operation` để chọn loại log, và các field `metadata` để thu hẹp tới một function, một instance hoặc một execution environment.

Để tìm log từ AWS CLI, dùng `filter-log-events` với một filter pattern. Ví dụ sau trả về các cảnh báo và lỗi trong một giờ qua:

```bash
aws logs filter-log-events \
  --log-group-name /aws/lambda/capacity-provider/my-capacity-provider \
  --start-time $(($(date +%s) - 3600))000 \
  --filter-pattern '{ $.level = "WARN" || $.level = "ERROR" }'
```

Để phân tích log, ví dụ đếm hoặc nhóm các sự kiện, dùng CloudWatch Logs Insights. Truy vấn sau liệt kê các sự kiện gần nhất của một function:

```
fields @timestamp, level, operation, message
| filter metadata.functionName = "my-function"
| sort @timestamp desc
| limit 100
```

Một số sự kiện áp dụng cho toàn bộ capacity provider thay vì một function, ví dụ các lần khởi chạy instance và giới hạn vCPU của capacity provider. Các sự kiện này không có `functionName`. Để đưa chúng vào khi lọc theo function, thêm điều kiện `NOT EXISTS`:

```
{ $.metadata.functionName = "my-function" || $.metadata.functionName NOT EXISTS }
```

**💡 Giải thích thêm**

Có hai cú pháp khác nhau, không dùng lẫn được:

- **Filter pattern** `{ $.level = "ERROR" }`: dùng cho `filter-log-events`, ô tìm kiếm của log group, metric filter và subscription filter.
- **Logs Insights** `filter level = "ERROR" | ...`: dùng trong trang Logs Insights, có thể đếm và nhóm.

## 2. Log FunctionLifecycle

**📘 Theo docs AWS**

Log `FunctionLifecycle` ghi lại từng phiên bản function trên capacity provider khi nó được kích hoạt, được cập nhật cấu hình scaling, bị vô hiệu hóa và bị xóa.

- **Chọn các sự kiện của một phiên bản function:** Lọc theo `operation` và `functionVersionArn`. Để theo dõi một phiên bản từ đầu đến cuối, sắp xếp các sự kiện theo thời gian.

```
{ $.operation = "FunctionLifecycle" && $.metadata.functionVersionArn = "arn:aws:lambda:us-east-1:111122223333:function:my-function:1" }
```

- **Đọc trạng thái:** Mỗi sự kiện có `lastUpdateStatus` (`InProgress`, `Successful` hoặc `Failed`).
- **Đọc các lần thất bại:** Các lần thất bại được ghi ở mức lỗi. `Function version activation failed.` có reason code trong `stateReasonCode`, và `Function scaling configuration update failed.` có nó trong `lastUpdateStatusReasonCode`. Reason code cho bạn biết cần kiểm tra log nào tiếp theo:

```
{ $.operation = "FunctionLifecycle" && $.level = "ERROR" && $.metadata.functionVersionArn = "arn:aws:lambda:us-east-1:111122223333:function:my-function:1" }
```

  - Reason code bắt đầu bằng `FunctionError.` nghĩa là các execution environment không khởi tạo được. Log `ExecutionEnvironmentLifecycle` của phiên bản function cho thấy từng lần thất bại và `reasonCode` của nó.
  - Reason code về AWS KMS key, subnet hoặc security group nghĩa là một cài đặt của capacity provider gây ra lỗi. Sự kiện cũng chứa cài đặt đó trong `kmsKeyArn`, `subnetIds` hoặc `securityGroupIds`. Để biết chi tiết, xem [Capacity provider settings in failure events](03-15-08-02-03-lambda-managed-instances-monitoring-system-log-events.md).
  - Reason code về capacity, như `CapacityProviderScalingLimitExceeded`, nghĩa là Lambda không lấy đủ capacity. Log `Autoscaling` và `InstanceLifecycle` cho thấy giới hạn đã chạm tới hoặc các lần khởi chạy instance thất bại.
- **Xem capacity vẫn còn thiếu:** Trong khi một phiên bản function chờ capacity, các sự kiện `No available capacity: requesting new instance launch.` có `executionEnvironmentDeficit`, là số execution environment vẫn cần instance.
- **Liên hệ với các log khác:** Một lần thất bại `FunctionLifecycle` thường là hệ quả của các sự kiện trước đó. Xem các sự kiện `InstanceLifecycle`, `Autoscaling` và `ExecutionEnvironmentLifecycle` của cùng capacity provider và function trong những phút trước lần thất bại.

## 3. Log ExecutionEnvironmentLifecycle

**📘 Theo docs AWS**

Log `ExecutionEnvironmentLifecycle` ghi lại từng execution environment mà Lambda tạo và terminate cho một phiên bản function trên các instance của capacity provider.

- **Chọn các sự kiện của một phiên bản function:** Lọc theo `operation` và `functionVersionArn` để xem mọi execution environment mà Lambda đã tạo, terminate hoặc bị thất bại cho phiên bản đó.

```
{ $.operation = "ExecutionEnvironmentLifecycle" && $.metadata.functionVersionArn = "arn:aws:lambda:us-east-1:111122223333:function:my-function:1" }
```

- **Theo dõi một execution environment:** Mọi sự kiện của một execution environment dùng chung `cloudWatchLogStreamName` của nó. Để thu hẹp kết quả tới một execution environment, thêm điều kiện trên field đó.

```
{ $.operation = "ExecutionEnvironmentLifecycle" && $.metadata.cloudWatchLogStreamName = "log-stream-name" }
```

- **Mở log của function:** `cloudWatchLogStreamName` cũng là tên log stream chứa log của chính function từ execution environment đó. Mở nó trong log group của function để xem output và lỗi từ code của bạn, như lỗi khởi tạo.
- **Đọc các lần thất bại:** Các lần thất bại được ghi ở mức lỗi. Các sự kiện `Execution environment failed.` có `reasonCode`. Để biết các giá trị có thể có, xem [Execution environment failure reason codes](03-15-08-02-03-lambda-managed-instances-monitoring-system-log-events.md). Sự kiện timeout khởi tạo có `initElapsedTimeMs` và `initConfiguredTimeoutMs`.

```
{ $.operation = "ExecutionEnvironmentLifecycle" && $.level = "ERROR" && $.metadata.functionVersionArn = "arn:aws:lambda:us-east-1:111122223333:function:my-function:1" }
```

- **Tìm instance chứa nó:** `instanceId` là Amazon EC2 instance chứa execution environment. Dùng nó để tìm các sự kiện `InstanceLifecycle` liên quan của instance đó.

## 4. Log Autoscaling

**📘 Theo docs AWS**

Log `Autoscaling` ghi lại các quyết định scaling mà Lambda đưa ra cho từng phiên bản function, và các giới hạn ngăn nó scale.

- **Xem các quyết định scaling:** Các sự kiện `Scale-out triggered` và `Scale-in triggered` có `action`, các `resources` dẫn tới quyết định, và mức sử dụng hiện tại của từng tài nguyên.

```
{ $.operation = "Autoscaling" && $.level = "INFO" && ($.metadata.action = "scaleOut" || $.metadata.action = "scaleIn") }
```

- **Tìm điều gì chặn việc scale:** Các giới hạn scaling được ghi ở mức cảnh báo. Mỗi cảnh báo nêu tên giới hạn và có giá trị hiện tại của nó, ví dụ `maxExecutionEnvironments` và `executionEnvironmentCount`, hoặc `currentVCPU` và `vCPULimit`.

```
{ $.operation = "Autoscaling" && $.level = "WARN" }
```

- **Đưa vào các sự kiện của capacity provider:** Các sự kiện giới hạn vCPU và scale về 0 áp dụng cho toàn bộ capacity provider và không có các field về function. Đưa chúng vào bằng điều kiện `NOT EXISTS` mô tả trong [Tìm và truy vấn system log](#1-tìm-và-truy-vấn-system-log).
- **Xem scaling theo thời gian:** Truy vấn CloudWatch Logs Insights sau đếm từng loại sự kiện scaling theo khoảng 5 phút:

```
filter operation = "Autoscaling"
| stats count(*) by bin(5m), message
```

## 5. Log InstanceLifecycle

**📘 Theo docs AWS**

Log `InstanceLifecycle` ghi lại các Amazon EC2 instance mà Lambda khởi chạy, terminate và thay thế cho capacity provider. Các sự kiện này áp dụng cho toàn bộ capacity provider và không có các field về function.

- **Theo dõi một lần khởi chạy:** Sự kiện `Launching instance` và sự kiện `Launched` hoặc `Failed to launch` của cùng một lần dùng chung `launchRequestId`. Truy vấn CloudWatch Logs Insights sau cho thấy sự kiện đầu và cuối của từng lần khởi chạy:

```
filter operation = "InstanceLifecycle" and ispresent(metadata.launchRequestId)
| stats earliest(message) as firstEvent, latest(message) as lastEvent,
        min(@timestamp) as startTime, max(@timestamp) as endTime
  by metadata.launchRequestId
```

- **Đọc các lần khởi chạy thất bại:** Một sự kiện `Failed to launch` có thông báo lỗi từ Amazon EC2 và mã lỗi Amazon EC2 trong `errorCode`. Với lỗi subnet và security group, nó cũng có `subnetIds` hoặc `securityGroupIds`.
- **Theo dõi một instance:** Sau khi khởi chạy, các sự kiện của một instance có `instanceId` của nó. Lọc theo `instanceId` để xem khi nào instance được khởi chạy, trượt health check và bị terminate.

```
{ $.operation = "InstanceLifecycle" && $.metadata.instanceId = "i-0123456789abcdef0" }
```

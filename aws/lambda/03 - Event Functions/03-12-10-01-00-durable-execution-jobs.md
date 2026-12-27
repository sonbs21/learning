# Durable execution jobs

> Nguồn: **AWS Lambda Developer Guide — Durable execution jobs**
> <https://docs.aws.amazon.com/lambda/latest/dg/durable-execution-jobs.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Theo dõi job](#1-theo-dõi-job)
2. [Hủy một job](#2-hủy-một-job)
3. [Giới hạn của job](#3-giới-hạn-của-job)
4. [Ghi log job bằng CloudTrail](#4-ghi-log-job-bằng-cloudtrail)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Một *durable execution job* (job) tác động lên nhiều execution của một durable function bằng một request. Bạn mô tả các execution bằng bộ lọc, như trạng thái và phiên bản function, và Lambda tìm rồi xử lý chúng ở nền, nên bạn không cần biết execution ARN của chúng. Job không ngăn các execution mới bắt đầu.

Mỗi job có một job ID và một loại job. Loại job là tên của thao tác đã khởi động job. Lambda hỗ trợ các loại job sau:

- `StopDurableExecutionsByFunction` – Stop các execution đang chạy hoặc đã pause. Để biết thêm thông tin, xem [Stopping executions in bulk](03-12-10-01-01-durable-execution-jobs-stop.md).

Mỗi loại job có thao tác riêng để khởi động job, nhưng bạn theo dõi và hủy mọi loại job theo cùng một cách. Để theo dõi job, dùng [ListDurableExecutionJobs](https://docs.aws.amazon.com/lambda/latest/api/API_ListDurableExecutionJobs.html) hoặc [GetDurableExecutionJob](https://docs.aws.amazon.com/lambda/latest/api/API_GetDurableExecutionJob.html). Để hủy một job, dùng [CancelDurableExecutionJob](https://docs.aws.amazon.com/lambda/latest/api/API_CancelDurableExecutionJob.html).

**Các trang con**

- [Stopping executions in bulk](03-12-10-01-01-durable-execution-jobs-stop.md)

**💡 Giải thích thêm**

Các lệnh job khá mới: AWS CLI 2.32.21 chưa có chúng. Nếu CLI báo lệnh không hợp lệ, hãy cập nhật AWS CLI.

## 1. Theo dõi job

**📘 Theo docs AWS**

Để kiểm tra trạng thái và tiến độ của một job, gọi [GetDurableExecutionJob](https://docs.aws.amazon.com/lambda/latest/api/API_GetDurableExecutionJob.html) với tên function và job ID:

```bash
aws lambda get-durable-execution-job \
  --function-name arn:aws:lambda:us-east-1:123456789012:function:myDurableFunction \
  --job-id 0k3m9x2q7vh1z5r8c4EXAMPLE
```

Dùng tên function hoặc ARN không có phiên bản để lấy bất kỳ job nào của function. Nếu bạn đưa phiên bản vào, Lambda chỉ trả về job nếu nó được khởi động cho phiên bản đó.

Response gồm job ID, loại, trạng thái, thời điểm bắt đầu và kết thúc, và `FailureReason` nếu job thất bại hoặc timeout. Nó cũng gồm một đối tượng chi tiết theo loại job, như `StopDurableExecutionsByFunctionDetails`, với bộ lọc và tiến độ của job.

Trạng thái cuối cùng của một job không hoàn tác công việc của nó. Ví dụ, các execution mà một stop job đã stop vẫn ở trạng thái đã stop, kể cả khi job bị hủy, thất bại hoặc timeout.

Để tìm các job của một function, gọi [ListDurableExecutionJobs](https://docs.aws.amazon.com/lambda/latest/api/API_ListDurableExecutionJobs.html). Danh sách bắt đầu từ job gần nhất. Bạn có thể lọc theo phiên bản, trạng thái job, loại job và việc job có phải dry run hay không:

```bash
aws lambda list-durable-execution-jobs \
  --function-name arn:aws:lambda:us-east-1:123456789012:function:myDurableFunction \
  --qualifier 3 \
  --job-statuses IN_PROGRESS CANCELLING
```

Nếu policy của bạn chỉ cấp cho một version ARN, hãy đưa phiên bản vào tên function thay vì dùng `--qualifier`.

Lambda giữ mỗi job ít nhất 90 ngày sau khi nó kết thúc. Nếu bạn xóa function, các job của nó không còn nữa.

## 2. Hủy một job

**📘 Theo docs AWS**

Để dừng một job đang chạy, gọi [CancelDurableExecutionJob](https://docs.aws.amazon.com/lambda/latest/api/API_CancelDurableExecutionJob.html):

```bash
aws lambda cancel-durable-execution-job \
  --function-name arn:aws:lambda:us-east-1:123456789012:function:myDurableFunction \
  --job-id 0k3m9x2q7vh1z5r8c4EXAMPLE
```

Trạng thái job chuyển thành `CANCELLING`, rồi thành `CANCELLED`. Nếu job hoàn thành, thất bại hoặc timeout trước khi xử lý việc hủy, nó kết thúc với trạng thái đó. Các execution mà job đã stop vẫn ở trạng thái đã stop.

## 3. Giới hạn của job

**📘 Theo docs AWS**

Các giới hạn sau áp dụng cho các job đang hoạt động, tức các job đang `IN_PROGRESS` hoặc `CANCELLING`, kể cả dry run. Giá trị phụ thuộc vào loại job.

- **Một job đang hoạt động cho mỗi phiên bản function** – Một job bạn khởi động bằng tên function không có qualifier bao trùm mọi phiên bản và chặn mọi job khác cùng loại cho function đó. Một job cho một phiên bản chặn các job cho phiên bản đó và các job cho mọi phiên bản. Các job cho những phiên bản khác nhau có thể chạy cùng lúc.
- **Số job đang hoạt động mỗi account** – Mỗi account có thể có một số lượng giới hạn job đang hoạt động của từng loại trong mỗi AWS Region, tính trên mọi function của nó.
- **Thời lượng tối đa** – Một job không xong trong thời lượng tối đa của loại đó sẽ kết thúc với trạng thái `TIMED_OUT`.

Nếu một job mới xung đột với một job đang hoạt động cho cùng phiên bản function, hoặc sẽ vượt giới hạn job đang hoạt động của account, Lambda từ chối request. Hãy hủy một job đang hoạt động hoặc chờ một job kết thúc, rồi thử lại. Để biết giới hạn của từng loại job, xem trang của loại job đó, như [Stop job limits](03-12-10-01-01-durable-execution-jobs-stop.md), và [Durable functions](../09%20-%20Lambda%20quotas/09-gettingstarted-limits.md) trong [Lambda quotas](../09%20-%20Lambda%20quotas/09-gettingstarted-limits.md).

## 4. Ghi log job bằng CloudTrail

**📘 Theo docs AWS**

**Event của các thao tác job**

AWS CloudTrail ghi các thao tác job dưới dạng management event. Chúng gồm thao tác khởi động từng loại job, như [StopDurableExecutionsByFunction](https://docs.aws.amazon.com/lambda/latest/api/API_StopDurableExecutionsByFunction.html), cùng với [ListDurableExecutionJobs](https://docs.aws.amazon.com/lambda/latest/api/API_ListDurableExecutionJobs.html), [GetDurableExecutionJob](https://docs.aws.amazon.com/lambda/latest/api/API_GetDurableExecutionJob.html) và [CancelDurableExecutionJob](https://docs.aws.amazon.com/lambda/latest/api/API_CancelDurableExecutionJob.html).

Ví dụ sau cho thấy event của một request [CancelDurableExecutionJob](https://docs.aws.amazon.com/lambda/latest/api/API_CancelDurableExecutionJob.html):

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
  "eventTime": "2026-07-14T08:31:00Z",
  "eventSource": "lambda.amazonaws.com",
  "eventName": "CancelDurableExecutionJob",
  "awsRegion": "us-east-1",
  "sourceIPAddress": "192.0.2.1",
  "requestParameters": {
    "jobId": "3n8w1c6r9k2v5x0m7qEXAMPLE",
    "functionName": "arn:aws:lambda:us-east-1:111122223333:function:myDurableFunction"
  },
  "responseElements": {
    "jobId": "3n8w1c6r9k2v5x0m7qEXAMPLE",
    "jobStatus": "CANCELLING",
    "jobType": "StopDurableExecutionsByFunction"
  },
  "additionalEventData": {
    "functionVersion": "arn:aws:lambda:us-east-1:111122223333:function:myDurableFunction"
  },
  "requestID": "a1b2c3d4-5678-90ab-cdef-EXAMPLE66666",
  "eventID": "a1b2c3d4-5678-90ab-cdef-EXAMPLE77777",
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

**Tìm job đã thực hiện một request**

CloudTrail cũng ghi các request mà một job thực hiện cho từng execution. Ví dụ, một job `StopDurableExecutionsByFunction` tạo một data event `StopDurableExecution` cho mỗi execution mà nó stop. Lambda thực hiện các request này dưới danh nghĩa principal đã khởi động job, và `userIdentity` có thêm `invokedBy` để cho thấy Lambda đã thực hiện request.

Để tìm job đã thực hiện một request, hãy xem `additionalEventData` của event:

- `jobId` – ID của job. Dùng nó với [GetDurableExecutionJob](https://docs.aws.amazon.com/lambda/latest/api/API_GetDurableExecutionJob.html).
- `parentRequestId` – `requestID` của event ứng với request đã khởi động job.

Để xem các event ví dụ của một stop job, xem [Stop job events in CloudTrail](03-12-10-01-01-durable-execution-jobs-stop.md). Data event chỉ được ghi nếu bạn cấu hình một trail ghi Lambda data event. Để biết thêm thông tin, xem [CloudTrail logging](03-12-06-durable-security.md).

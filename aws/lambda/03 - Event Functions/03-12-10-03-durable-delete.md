# Deleting durable executions

> Nguồn: **AWS Lambda Developer Guide — Deleting durable executions**
> <https://docs.aws.amazon.com/lambda/latest/dg/durable-delete.html>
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
2. [Xóa một execution](#2-xóa-một-execution)
   - [2.1. Xóa một execution vừa kết thúc](#21-xóa-một-execution-vừa-kết-thúc)
   - [2.2. Xóa nhiều execution](#22-xóa-nhiều-execution)
3. [Điều gì xảy ra trong lúc xóa](#3-điều-gì-xảy-ra-trong-lúc-xóa)
4. [Kiểm toán việc xóa execution](#4-kiểm-toán-việc-xóa-execution)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể xóa một durable execution sau khi nó đạt trạng thái kết thúc: `SUCCEEDED`, `FAILED`, `STOPPED` hoặc `TIMED_OUT`. Khi bạn xóa một execution, Lambda gỡ mọi dữ liệu của nó, gồm lịch sử, dữ liệu checkpoint, và input payload cùng output payload.

Lambda tự động xóa dữ liệu execution khi hết [retention period](03-12-01-durable-basic-concepts.md). Bạn có thể xóa một execution để gỡ dữ liệu của nó sớm hơn, ví dụ để đáp ứng yêu cầu tuân thủ.

Xóa một execution không gỡ dữ liệu mà Lambda hoặc function của bạn đã lưu ở nơi khác. Các dữ liệu sau vẫn còn cho tới khi bạn xóa chúng hoặc chúng hết hạn theo cài đặt lưu giữ riêng:

- Log của function trong Amazon CloudWatch Logs.
- Bản ghi AWS CloudTrail về các lời gọi tới execution, mà bạn giữ làm dấu vết kiểm toán.
- CloudWatch metric.
- Dữ liệu mà function của bạn đã ghi vào các service khác.
- Các child execution mà execution đã khởi động qua chained invoke.

> **Quan trọng**
>
> Việc xóa là vĩnh viễn. Sau khi Lambda xóa một execution, bạn không thể lấy lại chi tiết, lịch sử hoặc kết quả của nó.

> **Lưu ý**
>
> Xóa một execution không giảm phí lưu trữ của nó. Lambda tính phí dữ liệu được lưu giữ của một execution cho toàn bộ retention period, kể cả khi bạn xóa execution trước khi khoảng đó kết thúc. Để giảm phí lưu trữ, hãy đặt retention period ngắn hơn. Retention period mới áp dụng cho các execution bắt đầu sau khi bạn thay đổi. Để biết thêm thông tin, xem [AWS Lambda Pricing](https://aws.amazon.com/lambda/pricing/).

## 1. Điều kiện cần

**📘 Theo docs AWS**

Để xóa một execution, bạn cần quyền `lambda:DeleteDurableExecution` trên durable execution ARN. Chỉ cấp quyền này cho những principal được phép gỡ vĩnh viễn dữ liệu execution. Để biết thêm thông tin, xem [Permissions for managing durable executions](03-12-06-durable-security.md).

Nếu durable function của bạn dùng AWS Key Management Service (AWS KMS) customer managed key, việc xóa một execution không cần quyền trên key. Để biết thêm thông tin, xem [Encrypting AWS Lambda durable execution data](03-12-07-durable-encryption.md).

Nếu bạn ghi Lambda data event trong AWS CloudTrail, CloudTrail ghi lại từng lời gọi [DeleteDurableExecution](https://docs.aws.amazon.com/lambda/latest/api/API_DeleteDurableExecution.html). Dùng các bản ghi này để kiểm toán việc xóa. Để biết thêm thông tin, xem [Kiểm toán việc xóa execution](#4-kiểm-toán-việc-xóa-execution).

## 2. Xóa một execution

**📘 Theo docs AWS**

Để xóa một execution đang chạy hoặc đã pause, trước tiên hãy stop nó bằng [StopDurableExecution](https://docs.aws.amazon.com/lambda/latest/api/API_StopDurableExecution.html). Để biết thêm thông tin, xem [Stopping an execution](03-12-10-00-durable-managing-executions.md) và [Pausing and resuming durable executions](03-12-10-02-durable-pause-resume.md).

**Để xóa một execution, làm theo:**

1. Chạy lệnh AWS CLI sau:

```bash
aws lambda delete-durable-execution \
  --durable-execution-arn arn:aws:lambda:us-east-1:111122223333:function:my-durable-function:my-function-version/durable-execution/my-execution-name/my-execution-id
```

   Thay giá trị của `--durable-execution-arn` bằng ARN của execution cần xóa.

   Response gồm thời điểm Lambda chấp nhận yêu cầu xóa:

```json
{
    "DeletionRequestTimestamp": "2026-06-14T10:20:00Z"
}
```

2. Để xác nhận việc xóa đã xong, gọi [GetDurableExecution](https://docs.aws.amazon.com/lambda/latest/api/API_GetDurableExecution.html) với cùng ARN. Sau khi Lambda xóa execution, lời gọi trả về `ResourceNotFoundException`.

Sau khi Lambda xóa một execution, bạn có thể dùng lại cùng execution name. Một invocation với tên đó khởi động một execution mới, có cùng execution ARN.

**💡 Giải thích thêm**

AWS CLI 2.32.21 chưa có lệnh `delete-durable-execution`. Nếu CLI báo lệnh không hợp lệ, hãy cập nhật AWS CLI.

### 2.1. Xóa một execution vừa kết thúc

**📘 Theo docs AWS**

Trạng thái execution nhất quán sau cùng. [DeleteDurableExecution](https://docs.aws.amazon.com/lambda/latest/api/API_DeleteDurableExecution.html) có thể trả về `ResourceConflictException` với một execution vừa đạt trạng thái kết thúc. Hãy thử lại request sau đó.

### 2.2. Xóa nhiều execution

**📘 Theo docs AWS**

[DeleteDurableExecution](https://docs.aws.amazon.com/lambda/latest/api/API_DeleteDurableExecution.html) xóa một execution. Để xóa nhiều execution, ví dụ mọi execution bắt đầu trước một ngày nào đó, hãy liệt kê chúng bằng [ListDurableExecutionsByFunction](https://docs.aws.amazon.com/lambda/latest/api/API_ListDurableExecutionsByFunction.html) và gọi [DeleteDurableExecution](https://docs.aws.amazon.com/lambda/latest/api/API_DeleteDurableExecution.html) cho từng cái.

## 3. Điều gì xảy ra trong lúc xóa

**📘 Theo docs AWS**

Lambda xóa một execution bất đồng bộ:

- Trạng thái execution chuyển thành `DELETING`. [GetDurableExecution](https://docs.aws.amazon.com/lambda/latest/api/API_GetDurableExecution.html) và [ListDurableExecutionsByFunction](https://docs.aws.amazon.com/lambda/latest/api/API_ListDurableExecutionsByFunction.html) báo trạng thái này cho tới khi việc xóa kết thúc. Để tìm các execution đang bị xóa, gọi [ListDurableExecutionsByFunction](https://docs.aws.amazon.com/lambda/latest/api/API_ListDurableExecutionsByFunction.html) với bộ lọc trạng thái `DELETING`.
- Gọi lại [DeleteDurableExecution](https://docs.aws.amazon.com/lambda/latest/api/API_DeleteDurableExecution.html) trong lúc execution đang `DELETING` sẽ thành công và không bắt đầu lần xóa thứ hai.
- Khi việc xóa kết thúc, [GetDurableExecution](https://docs.aws.amazon.com/lambda/latest/api/API_GetDurableExecution.html), [GetDurableExecutionHistory](https://docs.aws.amazon.com/lambda/latest/api/API_GetDurableExecutionHistory.html) và [DeleteDurableExecution](https://docs.aws.amazon.com/lambda/latest/api/API_DeleteDurableExecution.html) trả về `ResourceNotFoundException` cho execution ARN đó, và execution không còn xuất hiện trong kết quả của [ListDurableExecutionsByFunction](https://docs.aws.amazon.com/lambda/latest/api/API_ListDurableExecutionsByFunction.html).
- Xóa một execution cha không xóa các child execution của nó. Hãy xóa riêng từng execution con, hoặc để nó hết hạn khi kết thúc retention period của nó.
- Lambda không phát EventBridge status change event cho việc xóa. Để kiểm toán việc xóa, dùng CloudTrail data event như mô tả ở [Điều kiện cần](#1-điều-kiện-cần).

## 4. Kiểm toán việc xóa execution

**📘 Theo docs AWS**

Để tìm ra ai đã xóa một execution, hãy bật ghi data event trước khi việc xóa diễn ra. CloudTrail không ghi lại các lời gọi được thực hiện khi việc ghi log đang tắt.

Để chỉ ghi các lần xóa, không ghi mọi lần invoke và checkpoint, hãy dùng một advanced event selector lọc theo tên event. Lệnh AWS CLI sau chỉ ghi các lời gọi `DeleteDurableExecution`. Thay *my-trail* bằng tên trail của bạn.

```bash
aws cloudtrail put-event-selectors \
   --trail-name my-trail \
   --advanced-event-selectors '[{
     "Name": "Log durable execution deletions",
     "FieldSelectors": [
       { "Field": "eventCategory", "Equals": ["Data"] },
       { "Field": "resources.type", "Equals": ["AWS::Lambda::Function"] },
       { "Field": "eventName", "Equals": ["DeleteDurableExecution"] }
     ]
   }]'
```

Selector có các field sau:

- `eventCategory` – `Data` chọn data event. Lambda ghi các thao tác durable execution dưới dạng data event.
- `resources.type` – `AWS::Lambda::Function`. CloudTrail liệt kê function sở hữu execution là resource.
- `eventName` – Các thao tác cần ghi.

Để biết thêm về advanced event selector, xem [Log data events for trails by using advanced event selectors](https://docs.aws.amazon.com/awscloudtrail/latest/userguide/logging-data-events-with-cloudtrail.html#creating-data-event-selectors-advanced) trong CloudTrail User Guide.

Ví dụ sau cho thấy một log entry CloudTrail của một lời gọi `DeleteDurableExecution`. `userIdentity` cho thấy ai đã thực hiện lời gọi, và `requestParameters` chứa ARN của execution đã xóa.

```json
{
  "eventVersion": "1.11",
  "userIdentity": {
    "type": "AssumedRole",
    "principalId": "A1B2C3D4E5F6G7EXAMPLE:mySessionName",
    "arn": "arn:aws:sts::111122223333:assumed-role/MyRole/mySessionName",
    "accountId": "111122223333"
  },
  "eventTime": "2026-11-18T17:41:16Z",
  "eventSource": "lambda.amazonaws.com",
  "eventName": "DeleteDurableExecution",
  "awsRegion": "us-east-1",
  "sourceIPAddress": "192.0.2.1",
  "requestParameters": {
    "durableExecutionArn": "arn:aws:lambda:us-east-1:111122223333:function:my-function:$LATEST/durable-execution/my-execution/a1b2c3d4-5678-90ab-cdef-EXAMPLE11111"
  },
  "responseElements": {
    "deletionRequestTimestamp": 1795023676.71
  },
  "additionalEventData": {
    "functionVersion": "arn:aws:lambda:us-east-1:111122223333:function:my-function:$LATEST"
  },
  "requestID": "a1b2c3d4-5678-90ab-cdef-EXAMPLE22222",
  "eventID": "a1b2c3d4-5678-90ab-cdef-EXAMPLE33333",
  "readOnly": false,
  "resources": [
    {
      "accountId": "111122223333",
      "type": "AWS::Lambda::Function",
      "ARN": "arn:aws:lambda:us-east-1:111122223333:function:my-function"
    }
  ],
  "eventType": "AwsApiCall",
  "managementEvent": false,
  "recipientAccountId": "111122223333",
  "eventCategory": "Data"
}
```

Để nhận thông báo khi có người xóa một execution, tạo một Amazon EventBridge rule trên default event bus. Khi trail của bạn ghi data event `DeleteDurableExecution`, CloudTrail cũng gửi mỗi lời gọi `DeleteDurableExecution` được ghi tới EventBridge dưới dạng event `AWS API Call via CloudTrail`. Không có trail đó, EventBridge không nhận được event nào cho việc xóa. Event pattern sau khớp với các lời gọi này. Để biết cách tạo rule và gửi các event khớp tới một target như Amazon SNS topic, xem [AWS service events delivered via AWS CloudTrail](https://docs.aws.amazon.com/eventbridge/latest/userguide/eb-service-event-cloudtrail.html) trong EventBridge User Guide.

```json
{
  "source": ["aws.lambda"],
  "detail-type": ["AWS API Call via CloudTrail"],
  "detail": {
    "eventName": ["DeleteDurableExecution"]
  }
}
```

**💡 Giải thích thêm**

`put-event-selectors` thay thế các event selector hiện có của trail. Nếu trail đang ghi loại event khác, hãy đưa cả các selector cũ vào lệnh, hoặc dùng một trail riêng.

# Configuring error handling settings for Lambda asynchronous invocations

> Nguồn: **AWS Lambda Developer Guide — Configuring error handling settings for Lambda asynchronous invocations**
> <https://docs.aws.amazon.com/lambda/latest/dg/invocation-async-configuring.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Dùng các thiết lập sau để cấu hình cách Lambda xử lý lỗi và retry cho asynchronous function invocation:

- [MaximumEventAgeInSeconds](https://docs.aws.amazon.com/lambda/latest/api/API_PutFunctionEventInvokeConfig.html#lambda-PutFunctionEventInvokeConfig-request-MaximumEventAgeInSeconds): Thời gian tối đa, tính bằng giây, mà Lambda giữ một event trong queue event bất đồng bộ trước khi loại bỏ nó.
- [MaximumRetryAttempts](https://docs.aws.amazon.com/lambda/latest/api/API_PutFunctionEventInvokeConfig.html#lambda-PutFunctionEventInvokeConfig-request-MaximumRetryAttempts): Số lần tối đa mà Lambda retry event khi function trả về lỗi.

Dùng Lambda console hoặc AWS CLI để cấu hình thiết lập xử lý lỗi trên một Event Function, một version hoặc một alias.

### 0.1 Console

**Để cấu hình xử lý lỗi**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn một Event Function.
3. Chọn **Configuration** rồi chọn **Asynchronous invocation**.
4. Trong **Asynchronous invocation**, chọn **Edit**.
5. Cấu hình các thiết lập sau.
   - **Maximum age of event** – Thời gian tối đa Lambda giữ một event trong queue event bất đồng bộ, tối đa 6 giờ.
   - **Retry attempts** – Số lần Lambda retry khi function trả về lỗi, từ 0 tới 2.
6. Chọn **Save**.

### 0.2 AWS CLI

Để cấu hình asynchronous invocation bằng AWS CLI, dùng lệnh [put-function-event-invoke-config](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/put-function-event-invoke-config.html). Ví dụ sau cấu hình một Event Function với tuổi event tối đa là 1 giờ và không retry.

```
aws lambda put-function-event-invoke-config \
  --function-name error \
  --maximum-event-age-in-seconds 3600 \
  --maximum-retry-attempts 0
```

Lệnh `put-function-event-invoke-config` ghi đè mọi cấu hình hiện có trên function, version hoặc alias. Để cấu hình một tùy chọn mà không đặt lại các tùy chọn khác, dùng [update-function-event-invoke-config](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/update-function-event-invoke-config.html). Ví dụ sau cấu hình Lambda gửi một record tới standard SQS queue tên `destination` khi một event không xử lý được.

```
aws lambda update-function-event-invoke-config \
  --function-name my-function \
  --destination-config '{"OnFailure":{"Destination": "arn:aws:sqs:us-east-1:123456789012:destination"}}'
```

Bạn sẽ thấy output sau:

```
{
    "LastModified": 1573686021.479,
    "FunctionArn": "arn:aws:lambda:us-east-1:123456789012:function:my-function:$LATEST",
    "MaximumRetryAttempts": 0,
    "MaximumEventAgeInSeconds": 3600,
    "DestinationConfig": {
        "OnSuccess": {},
        "OnFailure": {}
    }
}
```

Khi một invocation event vượt quá tuổi tối đa hoặc thất bại ở mọi lần retry, Lambda loại bỏ nó. Để giữ một bản copy của các event bị loại bỏ, cấu hình một [destination](03-08-02-03-invocation-async-retain-records.md) cho event thất bại.

**💡 Giải thích thêm**

| Lệnh | Các tùy chọn bạn không ghi trong lệnh |
| --- | --- |
| `put-function-event-invoke-config` | Bị đặt lại, vì lệnh ghi đè toàn bộ cấu hình cũ |
| `update-function-event-invoke-config` | Giữ nguyên |

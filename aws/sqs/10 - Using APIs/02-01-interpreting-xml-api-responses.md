# Đọc hiểu các XML API response của Amazon SQS (Interpreting Amazon SQS XML API responses)

> Nguồn: [Interpreting Amazon SQS XML API responses](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-xml-api-responses.html)

Khi bạn gửi một request tới Amazon SQS, nó trả về một XML response chứa kết quả của request. Để hiểu cấu trúc và chi tiết của các response này, hãy tham khảo các [API action](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_Operations.html) cụ thể trong *Amazon Simple Queue Service API Reference*.

## Cấu trúc XML response thành công (Successful XML response structure)

Nếu request thành công, phần tử response chính được đặt tên theo action, có thêm hậu tố `Response` (ví dụ, `ActionNameResponse`).

Phần tử này chứa các phần tử con sau:

- **`ActionNameResult`** – Chứa một phần tử dành riêng cho action. Ví dụ, phần tử `CreateQueueResult` chứa phần tử `QueueUrl`, trong đó chứa URL của queue vừa được tạo.
- **`ResponseMetadata`** – Chứa `RequestId`, trong đó chứa Universal Unique Identifier (UUID) của request.

Sau đây là ví dụ một response thành công ở định dạng XML:

```xml
<CreateQueueResponse
   xmlns=https://sqs.us-east-2.amazonaws.com/doc/2012-11-05/
   xmlns:xsi=http://www.w3.org/2001/XMLSchema-instance
   xsi:type=CreateQueueResponse>
   <CreateQueueResult>
      <QueueUrl>https://sqs.us-east-2.amazonaws.com/770098461991/queue2</QueueUrl>
   </CreateQueueResult>
   <ResponseMetadata>
      <RequestId>cb919c0a-9bce-4afe-9b48-9bdf2412bb67</RequestId>
   </ResponseMetadata>
</CreateQueueResponse>
```

## Cấu trúc XML error response (XML error response structure)

Nếu request không thành công, Amazon SQS luôn trả về phần tử response chính `ErrorResponse`. Phần tử này chứa một phần tử `Error` và một phần tử `RequestId`.

Phần tử `Error` chứa các phần tử con sau:

- **`Type`** – Cho biết lỗi là lỗi của producer hay consumer.
- **`Code`** – Cho biết loại lỗi.
- **`Message`** – Mô tả tình trạng lỗi ở dạng dễ đọc.
- **`Detail`** – (Tùy chọn) Cung cấp thêm chi tiết về lỗi.

Phần tử `RequestId` chứa UUID của request.

Sau đây là ví dụ một error response ở định dạng XML:

```xml
<ErrorResponse>
   <Error>
      <Type>Sender</Type>
      <Code>InvalidParameterValue</Code>
      <Message>
         Value (quename_nonalpha) for parameter QueueName is invalid.
         Must be an alphanumeric String of 1 to 80 in length.
      </Message>
   </Error>
   <RequestId>42d59b56-7407-4c4a-be0f-4c88daeea257</RequestId>
</ErrorResponse>
```

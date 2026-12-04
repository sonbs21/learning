# Đọc hiểu các JSON API response của Amazon SQS (Interpreting Amazon SQS JSON API responses)

> Nguồn: [Interpreting Amazon SQS JSON API responses](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-json-api-responses.html)

Khi bạn gửi một request tới Amazon SQS, nó trả về một JSON response chứa kết quả. Cấu trúc response phụ thuộc vào API action mà bạn đã dùng.

Để hiểu chi tiết các response này, xem:

- API action cụ thể trong [API actions](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_Operations.html) của *Amazon Simple Queue Service API Reference*
- [Amazon SQS AWS JSON protocol FAQs](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-json-faqs.html)

## Cấu trúc JSON response thành công (Successful JSON response structure)

Nếu request thành công, phần tử response chính là `x-amzn-RequestId`, chứa Universal Unique Identifier (UUID) của request, cùng với các trường (field) response khác được đính kèm. Ví dụ, response của [`CreateQueue`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_CreateQueue.html) sau đây chứa trường `QueueUrl`, trong đó chứa URL của queue vừa được tạo.

```xml
HTTP/1.1 200 OK
x-amzn-RequestId: <requestId>
Content-Length: <PayloadSizeBytes>
Date: <Date>
Content-Type: application/x-amz-json-1.0
{
    "QueueUrl":"https://sqs.us-east-1.amazonaws.com/111122223333/MyQueue"
}
```

## Cấu trúc JSON error response (JSON error response structure)

Nếu request không thành công, Amazon SQS trả về response chính, bao gồm HTTP header và body.

Trong HTTP header, `x-amzn-RequestId` chứa UUID của request. `x-amzn-query-error` chứa hai thông tin: loại lỗi (type of error), và lỗi đó là lỗi của producer hay consumer.

Trong response body, `"__type"` cho biết các chi tiết lỗi khác, và `Message` mô tả tình trạng lỗi ở dạng dễ đọc.

Sau đây là ví dụ một error response ở định dạng JSON:

```xml
HTTP/1.1 400 Bad Request
x-amzn-RequestId: 66916324-67ca-54bb-a410-3f567a7a0571
x-amzn-query-error: AWS.SimpleQueueService.NonExistentQueue;Sender
Content-Length: <PayloadSizeBytes>
Date: <Date>
Content-Type: application/x-amz-json-1.0
{
    "__type": "com.amazonaws.sqs#QueueDoesNotExist",
    "message": "The specified queue does not exist."
}
```

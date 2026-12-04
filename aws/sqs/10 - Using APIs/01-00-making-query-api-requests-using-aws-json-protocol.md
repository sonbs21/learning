# Thực hiện query API request bằng AWS JSON protocol trong Amazon SQS (Making query API requests using AWS JSON protocol in Amazon SQS)

> Nguồn: [Making query API requests using AWS JSON protocol in Amazon SQS](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-making-api-requests-json.html)

Chủ đề này giải thích cách xây dựng một endpoint của Amazon SQS, thực hiện các POST request, và đọc hiểu (interpret) các response.

> **Lưu ý (Note)**
>
> AWS JSON protocol được hỗ trợ cho hầu hết các ngôn ngữ. Để xem danh sách đầy đủ các ngôn ngữ được hỗ trợ, xem [What languages are supported for AWS JSON protocol used in Amazon SQS APIs?](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-json-faqs.html#json-protocol-supported-languages).

## Xây dựng một endpoint (Constructing an endpoint)

Để làm việc với các Amazon SQS queue, bạn phải xây dựng một endpoint. Để biết thông tin về các endpoint của Amazon SQS, xem các trang sau trong *Amazon Web Services General Reference*:

- [Regional endpoints](https://docs.aws.amazon.com/general/latest/gr/rande.html#regional-endpoints)
- [Amazon Simple Queue Service endpoints and quotas](https://docs.aws.amazon.com/general/latest/gr/sqs-service.html)

Mỗi endpoint của Amazon SQS là độc lập. Ví dụ, nếu hai queue cùng tên *MyQueue*, một queue có endpoint `sqs.us-east-2.amazonaws.com` còn queue kia có endpoint `sqs.eu-west-2.amazonaws.com`, thì hai queue này không chia sẻ bất kỳ dữ liệu nào với nhau.

Sau đây là ví dụ về một endpoint thực hiện request tạo queue.

```
POST / HTTP/1.1
Host: sqs.us-west-2.amazonaws.com
X-Amz-Target: AmazonSQS.CreateQueue
X-Amz-Date: <Date>
Content-Type: application/x-amz-json-1.0
Authorization: <AuthParams>
Content-Length: <PayloadSizeBytes>
Connection: Keep-Alive 
{
    "QueueName":"MyQueue",
    "Attributes": {
        "VisibilityTimeout": "40"
    },
    "tags": {
        "QueueType": "Production"
    }
}
```

> **Lưu ý (Note)**
>
> Tên queue và queue URL có phân biệt chữ hoa chữ thường (case sensitive).
>
> Cấu trúc của *`AUTHPARAMS`* phụ thuộc vào chữ ký (signature) của API request. Để biết thêm thông tin, xem [Signing AWS API Requests](https://docs.aws.amazon.com/general/latest/gr/signing_aws_api_requests.html) trong *Amazon Web Services General Reference*.

## Thực hiện một POST request (Making a POST request)

Một POST request của Amazon SQS gửi các query parameter dưới dạng một form trong body của HTTP request.

Sau đây là ví dụ về một HTTP header với `X-Amz-Target` được đặt là `AmazonSQS.<operationName>`, và một HTTP header với `Content-Type` được đặt là `application/x-amz-json-1.0`.

```
POST / HTTP/1.1
Host: sqs.<region>.<domain>
X-Amz-Target: AmazonSQS.SendMessage
X-Amz-Date: <Date>
Content-Type: application/x-amz-json-1.0
Authorization: <AuthParams>
Content-Length: <PayloadSizeBytes>
Connection: Keep-Alive 
{
    "QueueUrl": "https://sqs.<region>.<domain>/<awsAccountId>/<queueName>/",
    "MessageBody": "This is a test message"
}
```

HTTP POST request này gửi một message tới một Amazon SQS queue.

> **Lưu ý (Note)**
>
> Cả hai HTTP header `X-Amz-Target` và `Content-Type` đều là bắt buộc.
>
> HTTP client của bạn có thể thêm các mục khác vào HTTP request, tùy theo phiên bản HTTP của client.

**Các chủ đề (Topics)**

- [Interpreting Amazon SQS JSON API responses](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-json-api-responses.html)
- [Amazon SQS AWS JSON protocol FAQs](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-json-faqs.html)

# Thực hiện query API request bằng AWS query protocol trong Amazon SQS (Making query API requests using AWS query protocol in Amazon SQS)

> Nguồn: [Making query API requests using AWS query protocol in Amazon SQS](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-making-api-requests-xml.html)

Chủ đề này giải thích cách xây dựng một endpoint của Amazon SQS, thực hiện các GET và POST request, và đọc hiểu các response.

## Xây dựng một endpoint (Constructing an endpoint)

Để làm việc với các Amazon SQS queue, bạn phải xây dựng một endpoint. Để biết thông tin về các endpoint của Amazon SQS, xem các trang sau trong *Amazon Web Services General Reference*:

- [Regional endpoints](https://docs.aws.amazon.com/general/latest/gr/rande.html#sqs_region)
- [Amazon Simple Queue Service endpoints and quotas](https://docs.aws.amazon.com/general/latest/gr/sqs-service.html)

Mỗi endpoint của Amazon SQS là độc lập. Ví dụ, nếu hai queue cùng tên *MyQueue*, một queue có endpoint `sqs.us-east-2.amazonaws.com` còn queue kia có endpoint `sqs.eu-west-2.amazonaws.com`, thì hai queue này không chia sẻ bất kỳ dữ liệu nào với nhau.

Sau đây là ví dụ về một endpoint thực hiện request tạo queue.

```
https://sqs.eu-west-2.amazonaws.com/   
?Action=CreateQueue
&DefaultVisibilityTimeout=40
&QueueName=MyQueue
&Version=2012-11-05
&AUTHPARAMS
```

> **Lưu ý (Note)**
>
> Tên queue và queue URL có phân biệt chữ hoa chữ thường (case sensitive).
>
> Cấu trúc của *`AUTHPARAMS`* phụ thuộc vào chữ ký (signature) của API request. Để biết thêm thông tin, xem [Signing AWS API Requests](https://docs.aws.amazon.com/general/latest/gr/signing_aws_api_requests.html) trong *Amazon Web Services General Reference*.

## Thực hiện một GET request (Making a GET request)

Một GET request của Amazon SQS có cấu trúc là một URL gồm các phần sau:

- **Endpoint** – Resource mà request tác động lên ([tên queue và URL](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-queue-message-identifiers.html#queue-name-url)), ví dụ: `https://sqs.us-east-2.amazonaws.com/123456789012/MyQueue`
- **Action** – [Action](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_Operations.html) bạn muốn thực hiện trên endpoint. Dấu chấm hỏi (`?`) ngăn cách endpoint với action, ví dụ: `?Action=SendMessage&MessageBody=Your%20Message%20Text`
- **Parameters** – Các request parameter bất kỳ. Mỗi parameter được ngăn cách bằng dấu `&`, ví dụ: `&Version=2012-11-05&AUTHPARAMS`

Sau đây là ví dụ một GET request gửi message tới một Amazon SQS queue.

```
https://sqs.us-east-2.amazonaws.com/123456789012/MyQueue
?Action=SendMessage&MessageBody=Your%20message%20text
&Version=2012-11-05
&AUTHPARAMS
```

> **Lưu ý (Note)**
>
> Tên queue và queue URL có phân biệt chữ hoa chữ thường (case sensitive).
>
> Vì GET request là URL, bạn phải URL-encode tất cả giá trị parameter. Vì URL không cho phép dấu cách, mỗi dấu cách được URL-encode thành `%20`. Phần còn lại của ví dụ không được URL-encode để dễ đọc hơn.

## Thực hiện một POST request (Making a POST request)

Một POST request của Amazon SQS gửi các query parameter dưới dạng một form trong body của HTTP request.

Sau đây là ví dụ về một HTTP header với `Content-Type` được đặt là `application/x-www-form-urlencoded`.

```
POST /123456789012/MyQueue HTTP/1.1
Host: sqs.us-east-2.amazonaws.com
Content-Type: application/x-www-form-urlencoded
```

Sau header là một GET request dạng [form-urlencoded](https://www.w3.org/MarkUp/html-spec/html-spec_8.html#SEC8.2) gửi message tới một Amazon SQS queue. Mỗi parameter được ngăn cách bằng dấu `&`.

```
Action=SendMessage
&MessageBody=Your+Message+Text
&Expires=2020-10-15T12%3A00%3A00Z
&Version=2012-11-05
&AUTHPARAMS
```

> **Lưu ý (Note)**
>
> Chỉ HTTP header `Content-Type` là bắt buộc. `AUTHPARAMS` giống như trong GET request.
>
> HTTP client của bạn có thể thêm các mục khác vào HTTP request, tùy theo phiên bản HTTP của client.

**Các chủ đề (Topics)**

- [Interpreting Amazon SQS XML API responses](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-xml-api-responses.html)

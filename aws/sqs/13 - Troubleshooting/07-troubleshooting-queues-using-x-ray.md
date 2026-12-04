# Xử lý sự cố Amazon Simple Queue Service queue bằng AWS X-Ray (Troubleshooting Amazon Simple Queue Service queues using AWS X-Ray)

> Nguồn: [Troubleshooting Amazon Simple Queue Service queues using AWS X-Ray](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-troubleshooting-using-x-ray.html)

AWS X-Ray thu thập dữ liệu về các request mà ứng dụng của bạn phục vụ, và cho phép bạn xem và lọc dữ liệu để xác định các vấn đề tiềm ẩn cũng như cơ hội tối ưu. Với bất kỳ request nào tới ứng dụng của bạn được trace (theo dõi), bạn có thể xem thông tin chi tiết về request, response, và các lời gọi mà ứng dụng thực hiện tới các AWS resource phía sau (downstream), microservice, database và HTTP web API.

Để gửi AWS X-Ray trace header thông qua Amazon SQS, bạn có thể làm một trong các cách sau:

- Dùng [tracing header](https://docs.aws.amazon.com/xray/latest/devguide/xray-concepts.html#xray-concepts-tracingheader) `X-Amzn-Trace-Id`.
- Dùng [message system attribute](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-message-metadata.html#sqs-message-system-attributes) `AWSTraceHeader`.

Để thu thập dữ liệu về lỗi và độ trễ, bạn phải instrument (gắn công cụ đo) client [`AmazonSQS`](https://docs.aws.amazon.com/sdk-for-java/latest/reference/index.html?com/amazonaws/services/sqs/AmazonSQSClient.html) bằng [AWS X-Ray SDK](https://docs.aws.amazon.com/xray-sdk-for-java/latest/javadoc/index.html).

Bạn có thể dùng AWS X-Ray console để xem bản đồ kết nối (map of connections) giữa Amazon SQS và các service khác mà ứng dụng của bạn dùng. Bạn cũng có thể dùng console để xem các metric như độ trễ trung bình (average latency) và tỷ lệ lỗi (failure rate). Để biết thêm thông tin, xem [Amazon SQS and AWS X-Ray](https://docs.aws.amazon.com/xray/latest/devguide/xray-services-sqs.html) trong *AWS X-Ray Developer Guide*.

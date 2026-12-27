# Logic đánh giá của Amazon SQS Access Policy Language (Amazon SQS Access Policy Language evaluation logic)

> Nguồn: [Amazon SQS Access Policy Language evaluation logic](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-creating-custom-policies-evaluation-logic.html)

Tại thời điểm đánh giá, Amazon SQS xác định một request từ người khác (không phải chủ sở hữu resource) nên được cho phép hay bị từ chối. Logic đánh giá tuân theo một số quy tắc cơ bản:

- Theo mặc định, mọi request dùng resource của bạn đến từ bất kỳ ai ngoài bạn đều bị từ chối.
- Một *[Allow](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-creating-custom-policies-key-concepts.html#allow)* ghi đè mọi *[Default-deny](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-creating-custom-policies-key-concepts.html#default-deny)*.
- Một *[Explicit-deny](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-creating-custom-policies-key-concepts.html#explicit-deny)* ghi đè mọi **allow**.
- Thứ tự đánh giá các policy không quan trọng.

Sơ đồ sau mô tả chi tiết cách Amazon SQS đánh giá các quyết định về permission truy cập.

![Lưu đồ mô tả cách Amazon SQS đánh giá các quyết định về permission truy cập.](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/images/AccessPolicyLanguage_Evaluation_Flow.png)

1. Quyết định bắt đầu với một **default-deny**.
2. Code thực thi (enforcement code) đánh giá tất cả các policy áp dụng cho request (dựa trên resource, principal, action và condition). Thứ tự mà enforcement code đánh giá các policy không quan trọng.
3. Enforcement code tìm một chỉ thị **explicit-deny** có thể áp dụng cho request. Nếu tìm thấy dù chỉ một, enforcement code trả về quyết định **deny** và quá trình kết thúc.
4. Nếu không tìm thấy chỉ thị **explicit-deny** nào, enforcement code tìm bất kỳ chỉ thị **allow** nào có thể áp dụng cho request. Nếu tìm thấy dù chỉ một, enforcement code trả về quyết định **allow** và quá trình kết thúc (service tiếp tục xử lý request).
5. Nếu không tìm thấy chỉ thị **allow** nào, quyết định cuối cùng là **deny** (vì không có **explicit-deny** hay **allow**, đây được coi là một **default-deny**).

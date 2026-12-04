# Mối quan hệ giữa từ chối tường minh và từ chối mặc định trong Amazon SQS Access Policy Language (Relationships between explicit and default denials in the Amazon SQS Access Policy Language)

> Nguồn: [Relationships between explicit and default denials in the Amazon SQS Access Policy Language](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-creating-custom-policies-relationships-between-explicit-default-denials.html)

Nếu một Amazon SQS policy không áp dụng trực tiếp cho một request, request đó cho kết quả *[Default-deny](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-creating-custom-policies-key-concepts.html#default-deny)*. Ví dụ, nếu một user yêu cầu permission dùng Amazon SQS nhưng policy duy nhất áp dụng cho user lại chỉ cho phép dùng DynamoDB, request cho kết quả **default-deny**.

Nếu một condition trong statement không được thỏa mãn, request cho kết quả **default-deny**. Nếu tất cả condition trong statement đều được thỏa mãn, request cho kết quả hoặc *[Allow](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-creating-custom-policies-key-concepts.html#allow)* hoặc *[Explicit-deny](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-creating-custom-policies-key-concepts.html#explicit-deny)* dựa trên giá trị của element *[Effect](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-creating-custom-policies-key-concepts.html#effect)* trong policy. Policy không chỉ định phải làm gì nếu condition không được thỏa mãn, nên kết quả mặc định trong trường hợp này là **default-deny**. Ví dụ, bạn muốn chặn các request đến từ Nam Cực (Antarctica). Bạn viết Policy A1 chỉ cho phép request nếu nó không đến từ Nam Cực. Sơ đồ sau minh họa Amazon SQS policy đó.

![Policy A1, có Effect bằng Allow, và Condition là nếu request không đến từ Nam Cực.](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/images/sqs-security-custom-policy-allow-request-if-not-from-antarctica.png)

Nếu một user gửi request từ Mỹ, condition được thỏa mãn (request không đến từ Nam Cực), và request cho kết quả **allow**. Tuy nhiên, nếu một user gửi request từ Nam Cực, condition không được thỏa mãn và request mặc định là **default-deny**. Bạn có thể đổi kết quả thành **explicit-deny** bằng cách viết Policy A2 từ chối tường minh request nếu nó đến từ Nam Cực. Sơ đồ sau minh họa policy đó.

![Policy A2, có Effect bằng Deny, và Condition là nếu request đến từ Nam Cực.](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/images/sqs-security-custom-policy-explicitly-deny-request-if-from-antarctica.png)

Nếu một user gửi request từ Nam Cực, condition được thỏa mãn và request cho kết quả **explicit-deny**.

Sự phân biệt giữa **default-deny** và **explicit-deny** quan trọng vì một **allow** có thể ghi đè cái trước nhưng không thể ghi đè cái sau. Ví dụ, Policy B cho phép request nếu chúng đến vào ngày 1 tháng 6 năm 2010. Sơ đồ sau so sánh việc kết hợp policy này với Policy A1 và Policy A2.

![So sánh song song giữa kịch bản 1 và kịch bản 2.](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/images/sqs-security-custom-policy-compare-allow-request-deny-request-policies-override.png)

Trong Kịch bản 1 (Scenario 1), Policy A1 cho kết quả **default-deny** và Policy B cho kết quả **allow** vì policy cho phép các request đến vào ngày 1 tháng 6 năm 2010. **Allow** từ Policy B ghi đè **default-deny** từ Policy A1, và request được cho phép.

Trong Kịch bản 2 (Scenario 2), Policy B2 cho kết quả **explicit-deny** và Policy B cho kết quả **allow**. **Explicit-deny** từ Policy A2 ghi đè **allow** từ Policy B, và request bị từ chối.

> **Ghi chú của người dịch:** trong câu về Kịch bản 2, bản gốc ghi "Policy B2" nhưng thực ra là **Policy A2** (policy từ chối tường minh request từ Nam Cực), như câu ngay sau đó cho thấy.

# Thiết lập long polling trong Amazon SQS (Setting-up long polling in Amazon SQS)

> Nguồn: [Setting-up long polling in Amazon SQS](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/best-practices-setting-up-long-polling.html)

Khi thời gian chờ (wait time) của API action [`ReceiveMessage`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_ReceiveMessage.html) lớn hơn 0, *long polling* sẽ có hiệu lực. Thời gian chờ tối đa của long polling là 20 giây. Long polling giúp giảm chi phí sử dụng Amazon SQS bằng cách giảm số lượng response rỗng (empty response — khi không có message nào sẵn có cho một request `ReceiveMessage`) và response rỗng giả (false empty response — khi có message sẵn có nhưng không được đưa vào response). Để biết thêm thông tin, xem [Amazon SQS short and long polling](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-short-and-long-polling.html).

Để xử lý message tối ưu, hãy sử dụng các chiến lược sau:

- Trong hầu hết các trường hợp, bạn có thể đặt wait time của `ReceiveMessage` là 20 giây. Nếu 20 giây là quá dài với ứng dụng của bạn, hãy đặt wait time ngắn hơn (tối thiểu 1 giây). Nếu bạn không dùng AWS SDK để truy cập Amazon SQS, hoặc nếu bạn cấu hình AWS SDK có wait time ngắn hơn, bạn có thể phải sửa đổi Amazon SQS client để hoặc cho phép các request dài hơn, hoặc dùng wait time ngắn hơn cho long polling.
- Nếu bạn triển khai long polling cho nhiều queue, hãy dùng một thread cho mỗi queue thay vì một thread duy nhất cho tất cả các queue. Dùng một thread riêng cho mỗi queue cho phép ứng dụng xử lý message ở từng queue ngay khi chúng sẵn có; còn dùng một thread duy nhất để poll nhiều queue có thể khiến ứng dụng không xử lý được các message đang sẵn có ở những queue khác trong lúc nó chờ (tới 20 giây) một queue không có message nào.

> **Quan trọng (Important)**
>
> Để tránh lỗi HTTP, hãy đảm bảo HTTP response timeout của các request `ReceiveMessage` dài hơn tham số `WaitTimeSeconds`. Để biết thêm thông tin, xem [ReceiveMessage](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_ReceiveMessage.html).

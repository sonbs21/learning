# Xử lý message kịp thời trong Amazon SQS (Processing messages in a timely manner in Amazon SQS)

> Nguồn: [Processing messages in a timely manner in Amazon SQS](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/best-practices-processing-messages-timely-manner.html)

Việc đặt visibility timeout phụ thuộc vào thời gian ứng dụng của bạn cần để xử lý và xóa một message. Ví dụ, nếu ứng dụng cần 10 giây để xử lý một message mà bạn đặt visibility timeout là 15 phút, bạn sẽ phải chờ một khoảng thời gian khá lâu mới có thể thử xử lý lại message nếu lần xử lý trước thất bại. Ngược lại, nếu ứng dụng cần 10 giây để xử lý một message nhưng bạn chỉ đặt visibility timeout là 2 giây, một consumer khác sẽ nhận được message trùng lặp (duplicate) trong khi consumer ban đầu vẫn đang xử lý message đó.

Để đảm bảo có đủ thời gian xử lý message, hãy sử dụng một trong các chiến lược sau:

- Nếu bạn biết (hoặc có thể ước lượng hợp lý) thời gian cần để xử lý một message, hãy kéo dài *visibility timeout* của message tới thời gian tối đa cần để xử lý và xóa message đó. Để biết thêm thông tin, xem [Configuring the Visibility Timeout](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-visibility-timeout.html#configuring-visibility-timeout).
- Nếu bạn không biết thời gian cần để xử lý một message, hãy tạo một *heartbeat* cho tiến trình consumer: chỉ định visibility timeout ban đầu (ví dụ, 2 phút), rồi — chừng nào consumer vẫn còn đang xử lý message — cứ mỗi phút lại kéo dài visibility timeout thêm 2 phút.

> **Quan trọng (Important)**
>
> Visibility timeout tối đa là 12 giờ tính từ thời điểm Amazon SQS nhận được request `ReceiveMessage`. Việc kéo dài visibility timeout không đặt lại (reset) mốc tối đa 12 giờ này.
>
> Ngoài ra, bạn có thể không đặt được timeout của một message riêng lẻ lên đủ 12 giờ (tức 43.200 giây), vì bộ đếm thời gian (timer) bắt đầu chạy từ request `ReceiveMessage`. Ví dụ, nếu bạn nhận một message và ngay lập tức đặt mức tối đa 12 giờ bằng một lời gọi `ChangeMessageVisibility` với `VisibilityTimeout` bằng 43.200 giây, lời gọi đó nhiều khả năng sẽ thất bại. Tuy nhiên, dùng giá trị 43.195 giây sẽ hoạt động, trừ khi có độ trễ đáng kể giữa lúc yêu cầu message qua `ReceiveMessage` và lúc cập nhật visibility timeout. Nếu consumer của bạn cần nhiều hơn 12 giờ, hãy cân nhắc sử dụng Step Functions.

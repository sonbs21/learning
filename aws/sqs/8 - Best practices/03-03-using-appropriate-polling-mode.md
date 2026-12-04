# Sử dụng polling mode phù hợp trong Amazon SQS (Using the appropriate polling mode in Amazon SQS)

> Nguồn: [Using the appropriate polling mode in Amazon SQS](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/best-practices-using-appropriate-polling-mode.html)

- Long polling cho phép bạn tiêu thụ (consume) message từ Amazon SQS queue ngay khi chúng trở nên sẵn có.
  - Để giảm chi phí sử dụng Amazon SQS và giảm số lượng lần nhận rỗng (empty receive) đối với một queue rỗng (các response của action `ReceiveMessage` không trả về message nào), hãy bật long polling. Để biết thêm thông tin, xem [Amazon SQS Long Polling](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-short-and-long-polling.html).
  - Để tăng hiệu quả khi poll bằng nhiều thread với nhiều lần nhận (multiple receives), hãy giảm số lượng thread.
  - Trong hầu hết các trường hợp, long polling được ưu tiên hơn short polling.
- Short polling trả về response ngay lập tức, kể cả khi queue được poll đang rỗng.
  - Để đáp ứng yêu cầu của một ứng dụng cần response ngay lập tức cho request `ReceiveMessage`, hãy dùng short polling.
  - Short polling được tính phí giống như long polling.

# Best practices for Lambda durable functions

> Nguồn: **AWS Lambda Developer Guide — Best practices for Lambda durable functions**
> <https://docs.aws.amazon.com/lambda/latest/dg/durable-best-practices.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Phiên bản và alias của function](#1-phiên-bản-và-alias-của-function)
2. [Giám sát](#2-giám-sát)
3. [Xử lý lỗi](#3-xử-lý-lỗi)
4. [Tài nguyên liên quan](#4-tài-nguyên-liên-quan)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Durable functions dùng mô hình thực thi dựa trên replay, đòi hỏi cách lập trình khác với các Lambda function truyền thống. Xem [Best practices](https://docs.aws.amazon.com/durable-execution/patterns/best-practices/) trong AWS Durable Execution SDK Developer Guide để có hướng dẫn về cách viết và test code durable workflow.

Các khuyến nghị sau là best practice cho việc deploy, invoke và giám sát Lambda durable functions.

## 1. Phiên bản và alias của function

**📘 Theo docs AWS**

Hãy invoke function bằng số phiên bản hoặc alias để ghim các execution vào những phiên bản code cụ thể. Đảm bảo các phiên bản code mới có thể xử lý trạng thái từ các phiên bản cũ. Đừng đổi tên step hoặc thay đổi hành vi của chúng theo cách làm hỏng replay. Nếu bạn đổi tên một step hoặc thay đổi hành vi của nó trong khi các execution đang chạy, các execution đó có thể không tiếp tục được hoặc cho kết quả sai. Điều này xảy ra vì runtime không còn khớp được trạng thái đã lưu với định nghĩa step mong đợi.

**💡 Giải thích thêm**

Ví dụ với `$LATEST`: một execution đã chạy xong step `process-payment` rồi vào wait. Trong lúc đó bạn đổi tên step thành `charge-payment` và deploy. Khi replay, trạng thái đã lưu mang tên cũ, không khớp với step tên mới, nên execution có thể lỗi hoặc cho kết quả sai. Execution chạy trên phiên bản đã publish không gặp chuyện này, vì nó tiếp tục trên đúng code cũ.

## 2. Giám sát

**📘 Theo docs AWS**

Bật structured logging với execution ID và tên step. Thiết lập CloudWatch alarm cho tỷ lệ lỗi và thời lượng execution. Dùng tracing để nhận ra điểm nghẽn. Để có hướng dẫn chi tiết, xem [Monitoring and debugging](03-12-12-durable-monitoring.md).

## 3. Xử lý lỗi

**📘 Theo docs AWS**

Ngoài việc cấu hình chiến lược retry cho các lỗi tạm thời, hãy cấu hình một dead-letter queue (DLQ) trên durable function để giữ lại event từ các execution thất bại vĩnh viễn. Khi một durable execution đạt trạng thái kết thúc (FAILED, STOPPED hoặc TIMED_OUT) sau một invocation bất đồng bộ, Lambda gửi event kích hoạt gốc tới DLQ. Nhờ đó, bạn có thể kiểm tra, debug và tùy chọn xử lý lại các event lỗi mà không mất chúng.

Để cấu hình DLQ, đặt property `DeadLetterConfig` trên function là ARN của một Amazon SQS queue hoặc Amazon SNS topic. Để biết thêm thông tin, xem [Dead-letter queues](03-08-02-03-invocation-async-retain-records.md).

Làm theo các best practice sau về xử lý lỗi với durable functions:

- **Cấu hình DLQ cho invocation bất đồng bộ** – Luôn gắn một dead-letter queue khi invoke durable functions bất đồng bộ. Khác với invocation bất đồng bộ của các function không có durable execution, Lambda không tự động retry durable execution khi thất bại. Một DLQ được cấu hình đúng giữ lại các event dẫn tới execution thất bại vĩnh viễn. Hãy đảm bảo DLQ có đúng quyền và đủ dung lượng để nhận message.
- **Dùng chiến lược retry trong step** – Cấu hình chiến lược retry tường minh với backoff phù hợp cho các lỗi tạm thời. Để có hướng dẫn cấu hình retry, xem [Retries for durable functions](03-12-09-02-durable-execution-sdk-retries.md).
- **Kết hợp DLQ với thông báo EventBridge** – Dùng EventBridge rule để cảnh báo các thay đổi trạng thái FAILED, STOPPED và TIMED_OUT theo thời gian thực, và dùng DLQ để giữ event payload gốc cho việc phân tích hoặc xử lý lại sau này.
- **Giám sát độ sâu của DLQ** – Tạo một CloudWatch alarm trên metric `ApproximateNumberOfMessagesVisible` của DLQ để phát hiện khi lỗi đang tích tụ.

## 4. Tài nguyên liên quan

**📘 Theo docs AWS**

- [AWS Durable Execution SDK Developer Guide](https://docs.aws.amazon.com/durable-execution/)
- [Monitoring Lambda durable functions](03-12-12-durable-monitoring.md)
- [Retries for Lambda durable functions](03-12-09-02-durable-execution-sdk-retries.md)
- [Testing Lambda durable functions](03-12-11-durable-testing.md)

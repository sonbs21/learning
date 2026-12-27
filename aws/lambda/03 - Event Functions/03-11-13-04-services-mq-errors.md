# Troubleshoot Amazon MQ event source mapping errors

> Nguồn: **AWS Lambda Developer Guide — Troubleshoot Amazon MQ event source mapping errors**
> <https://docs.aws.amazon.com/lambda/latest/dg/services-mq-errors.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Nội dung](#0-nội-dung)

---

## 0. Nội dung

**📘 Theo docs AWS**

Khi một Lambda Event Function gặp lỗi không thể khôi phục, Amazon MQ consumer của bạn ngừng xử lý record. Các consumer khác có thể tiếp tục xử lý, miễn là chúng không gặp cùng lỗi đó. Để xác định nguyên nhân có thể khiến consumer dừng, kiểm tra field `StateTransitionReason` trong chi tiết trả về của `EventSourceMapping` để tìm một trong các mã sau:

**`ESM_CONFIG_NOT_VALID`**

Cấu hình event source mapping không hợp lệ.

**`EVENT_SOURCE_AUTHN_ERROR`**

Lambda không authenticate được event source.

**`EVENT_SOURCE_AUTHZ_ERROR`**

Lambda không có các permission cần thiết để truy cập event source.

**`FUNCTION_CONFIG_NOT_VALID`**

Cấu hình của function không hợp lệ.

Record cũng không được xử lý nếu Lambda bỏ chúng vì kích thước. Giới hạn kích thước cho Lambda record là 6 MB. Để gửi lại message khi có function error, bạn có thể dùng một dead-letter queue (DLQ). Để biết thêm thông tin, xem [Message Redelivery and DLQ Handling](https://activemq.apache.org/message-redelivery-and-dlq-handling) trên website Apache ActiveMQ và [Reliability Guide](https://www.rabbitmq.com/reliability.html) trên website RabbitMQ.

> **Lưu ý**
>
> Lambda không hỗ trợ custom redelivery policy. Thay vào đó, Lambda dùng một policy với các giá trị mặc định từ trang [Redelivery Policy](https://activemq.apache.org/redelivery-policy) trên website Apache ActiveMQ, với `maximumRedeliveries` đặt là 6.

**💡 Giải thích thêm**

Hai mã dễ nhầm: `AUTHN` (authentication) là Lambda không đăng nhập được vào event source, còn `AUTHZ` (authorization) là Lambda thiếu permission truy cập event source.

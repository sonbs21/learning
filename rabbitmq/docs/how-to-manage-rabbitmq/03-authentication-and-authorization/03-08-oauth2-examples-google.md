# Dùng Google làm server OAuth 2.0 (Use Google as OAuth 2.0 server)

> Nguồn: <https://www.rabbitmq.com/docs/oauth2-examples-google>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

**Google không được hỗ trợ**

Lý do chính là Google không phát hành access token dạng JWT mà phát hành access token dạng opaque. Để hỗ trợ access token opaque, RabbitMQ sẽ phải gửi một request HTTP ra ngoài để chuyển access token opaque thành access token JWT.

Trong thư mục [`/conf/google`](https://github.com/rabbitmq/rabbitmq-oauth2-tutorial/tree/next/conf/google), bạn có thể tìm thấy cấu hình dùng để kết nối management UI của RabbitMQ với các endpoint OAuth 2.0 của Google. Với cấu hình này, bạn có thể tới được điểm user đã được Google xác thực, rồi cuối cùng nhận thông báo lỗi "Not Authorized" trong Management UI của RabbitMQ.

Lý do là RabbitMQ không kiểm tra được access token vì nó không hợp lệ.

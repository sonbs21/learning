# So sánh RabbitMQ (Compare RabbitMQ)

> Nguồn: <https://www.rabbitmq.com/docs/compare>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

Phần lớn bài so sánh broker bạn tìm thấy trên mạng được viết để bán cho bạn thứ gì đó. Nhưng chọn hệ thống nhắn tin là một quyết định kiến trúc mà bạn phải sống cùng trong nhiều năm.

Các trang này do chính đội ngũ xây dựng RabbitMQ viết. Chúng tôi cố gắng khách quan nhất có thể, và sẵn sàng thừa nhận những chỗ broker khác hoạt động tốt hơn hoặc hợp hơn với trường hợp cụ thể. Mục tiêu của chúng tôi chỉ đơn giản là giúp bạn ra quyết định có đủ thông tin.

Nếu bạn thấy điều gì không chính xác hoặc không công bằng, [hãy cho chúng tôi biết](https://github.com/rabbitmq/rabbitmq-website/discussions).

<a id="comparisons"></a>
## Các bài so sánh (Comparisons)

* [**RabbitMQ và Apache Kafka®**](./01-kafka.md): Kafka từng chỉ dành cho streaming còn RabbitMQ chỉ dành cho nhắn tin và hàng đợi. Ngày nay cả hai làm được cả hai việc: RabbitMQ có log nhân bản từ năm 2021, và Kafka có ngữ nghĩa queue từ năm 2026. Bài này trình bày hai thiết kế giống nhau ở đâu, khác nhau ở đâu và cách chọn. Để xem tóm tắt mức cao, bạn có thể nhảy thẳng tới phần [các trường hợp sử dụng](./01-kafka.md#use-cases).

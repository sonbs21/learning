# Resources

## Knowledge

- [Apache Kafka — Introduction](https://kafka.apache.org/intro) — định nghĩa gốc: event, topic, partition, retention. Nguồn tin cậy nhất cho khái niệm. Dùng cho bài 1.
- [Apache Kafka — Quickstart](https://kafka.apache.org/quickstart) — lệnh chạy Kafka 4.4.0 bằng Docker, tạo topic, console producer/consumer.
- [Apache Kafka — Documentation](https://kafka.apache.org/44/) — tài liệu đầy đủ (config, design, API). Tra cứu khi cần chi tiết.
- [Jay Kreps — The Log: What every software engineer should know about real-time data's unifying abstraction](https://engineering.linkedin.com/distributed-systems/log-what-every-software-engineer-should-know-about-real-time-datas-unifying) — bài viết của người tạo ra Kafka về ý tưởng "log". Đọc khi đã quen topic/offset.
- [Apache Kafka Design — Replication & Durability](https://kafka.apache.org/44/design/design/#replication) — leader/ISR, committed, acks + min.insync.replicas. Nguồn chính bài 10–11.
- [Spring Boot 3.5 — Apache Kafka Support](https://docs.spring.io/spring-boot/3.5/reference/messaging/kafka.html) — auto-configuration, KafkaTemplate, @KafkaListener, spring.kafka.*. Nguồn chính bài 12.
- [Spring for Apache Kafka 3.3 Reference](https://docs.spring.io/spring-kafka/reference/3.3/) — committing offsets (AckMode), error handling (DefaultErrorHandler, DLT). Nguồn chính bài 13 trở đi.
- `../roadmap/` — roadmap 16 tuần tự soạn trước đó; dùng làm khung thứ tự chủ đề, không coi là nguồn chính.

## Wisdom

(Chưa tìm. Ứng viên: Confluent Community Forum, r/apachekafka — kiểm chứng trước khi giới thiệu.)

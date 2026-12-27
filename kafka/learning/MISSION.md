# Mission: Hiểu Kafka tận gốc và tự xây hệ thống event-driven

## Why
Hiểu Apache Kafka đến tận bản chất (một distributed append-only log), không chỉ "gửi/nhận được message". Mục tiêu là tự thiết kế và xây được hệ thống event-driven, và giải thích được *vì sao* nó chạy như vậy.

## Success looks like
- Giải thích bằng lời của mình và chứng minh bằng lab: event, topic, partition, offset, consumer group, replication.
- Tự chọn key, số partition, retention cho một luồng dữ liệu, và nói được đánh đổi.
- Viết producer/consumer bằng Java client thuần, rồi bằng Spring Kafka.
- Biết khi nào mất event, khi nào trùng event, và xử lý được (acks, idempotence, commit offset, retry, DLT).
- Tự xây một dự án: mở rộng cửa hàng online (khoá Spring) sang event-driven: đơn hàng → thanh toán, kho, thông báo qua Kafka.

## Constraints
- Bắt đầu từ con số 0: chưa biết gì về Kafka hay message broker.
- Đã biết Java (khoá java-core) và đang học Spring Boot (khoá java-spring).
- Hình thức như khoá Spring: bài ngắn, mỗi bài một ý, lab chạy thật, quiz + thử thách.
- Môi trường: Docker, `apache/kafka:4.4.0` (KRaft, một broker), Java 21, Maven.

## Out of scope (hiện tại)
- Vận hành cluster production (security, upgrade, DR) — để sau.
- Kafka trên cloud có quản lý (Confluent Cloud, MSK).

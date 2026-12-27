# Using Lambda with Apache Kafka

> Nguồn: **AWS Lambda Developer Guide — Using Lambda with Apache Kafka**
> <https://docs.aws.amazon.com/lambda/latest/dg/with-kafka-esm.html>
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

Lambda hỗ trợ [Apache Kafka](https://kafka.apache.org/) làm [event source](03-08-03-00-invocation-eventsourcemapping.md). Apache Kafka là một nền tảng event streaming mã nguồn mở, được thiết kế để xử lý các data pipeline thời gian thực và ứng dụng streaming có throughput cao. Có hai cách chính để dùng Lambda với Apache Kafka:

- [Dùng Lambda với Amazon MSK](03-11-01-01-00-with-msk.md) – Amazon Managed Streaming for Apache Kafka (Amazon MSK) là một service được AWS quản lý hoàn toàn. Amazon MSK giúp tự động hóa việc quản lý hạ tầng Kafka của bạn, gồm cấp phát (provisioning), vá lỗi (patching) và scaling.
- [Dùng Lambda với self-managed Apache Kafka](03-11-01-02-00-with-kafka.md) – Theo thuật ngữ của AWS, self-managed cluster bao gồm cả các Kafka cluster không do AWS host. Ví dụ, bạn vẫn có thể dùng Lambda với một Kafka cluster được host ở một cloud provider ngoài AWS như [Confluent Cloud](https://www.confluent.io/confluent-cloud/) hoặc [Redpanda](https://www.redpanda.com/).

Khi quyết định giữa Amazon MSK và self-managed Apache Kafka, hãy cân nhắc nhu cầu vận hành và yêu cầu kiểm soát của bạn. Amazon MSK là lựa chọn tốt hơn nếu bạn muốn AWS giúp bạn nhanh chóng quản lý một hệ thống Kafka scale được, sẵn sàng cho production, với chi phí vận hành tối thiểu. Nó đơn giản hóa bảo mật, giám sát và high availability, giúp bạn tập trung phát triển ứng dụng thay vì quản lý hạ tầng. Ngược lại, self-managed Apache Kafka phù hợp hơn với các trường hợp chạy trên môi trường không do AWS host, gồm cả cluster on-premises.

**Các trang con**

- [Using Lambda with Amazon MSK](03-11-01-01-00-with-msk.md)
- [Using Lambda with self-managed Apache Kafka](03-11-01-02-00-with-kafka.md)
- [Apache Kafka event poller scaling modes in Lambda](03-11-01-03-kafka-scaling-modes.md)
- [Apache Kafka polling and stream starting positions in Lambda](03-11-01-04-kafka-starting-positions.md)
- [Polling Kafka topics in Queue mode](03-11-01-05-polling-kafka-queue.md)
- [Customizable consumer group ID in Lambda](03-11-01-06-kafka-consumer-group-id.md)
- [Filtering events from Amazon MSK and self-managed Apache Kafka event sources](03-11-01-07-kafka-filtering.md)
- [Using schema registries with Kafka event sources in Lambda](03-11-01-08-services-consume-kafka-events.md)
- [Low latency processing for Kafka event sources](03-11-01-09-with-kafka-low-latency.md)
- [Configuring error handling controls for Kafka event sources](03-11-01-10-kafka-retry-configurations.md)
- [Capturing discarded batches for Amazon MSK and self-managed Apache Kafka event sources](03-11-01-11-kafka-on-failure.md)
- [Using a Kafka topic as an on-failure destination](03-11-01-12-kafka-on-failure-destination.md)
- [Kafka event source mapping logging](03-11-01-13-esm-logging.md)
- [Troubleshooting Kafka event source mapping errors](03-11-01-14-with-kafka-troubleshoot.md)

**💡 Giải thích thêm**

| | Amazon MSK | Self-managed Apache Kafka |
| --- | --- | --- |
| Ai lo hạ tầng Kafka | AWS | Bạn, hoặc cloud provider khác |
| Hợp khi | Muốn ít việc vận hành | Cluster nằm ngoài AWS hoặc on-premises |

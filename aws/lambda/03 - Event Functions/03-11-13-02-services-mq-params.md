# Event source mapping parameters

> Nguồn: **AWS Lambda Developer Guide — Event source mapping parameters**
> <https://docs.aws.amazon.com/lambda/latest/dg/services-mq-params.html>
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

Mọi loại event source của Lambda dùng chung các API operation [CreateEventSourceMapping](https://docs.aws.amazon.com/lambda/latest/api/API_CreateEventSourceMapping.html) và [UpdateEventSourceMapping](https://docs.aws.amazon.com/lambda/latest/api/API_UpdateEventSourceMapping.html). Tuy nhiên, chỉ một số tham số áp dụng cho Amazon MQ và RabbitMQ.

| Tham số | Bắt buộc | Mặc định | Ghi chú |
| --- | --- | --- | --- |
| BatchSize | N | 100 | Tối đa: 10.000 |
| Enabled | N | true | không có |
| FunctionName | Y | N/A | không có |
| FilterCriteria | N | N/A | [Control which events Lambda sends to your Event Function](03-08-04-invocation-eventfiltering.md) |
| MaximumBatchingWindowInSeconds | N | 500 ms | [Batching behavior](03-08-03-00-invocation-eventsourcemapping.md) |
| Queues | N | N/A | Tên của Amazon MQ broker destination queue cần tiêu thụ. |
| SourceAccessConfigurations | N | N/A | Với ActiveMQ, là credential BASIC\_AUTH. Với RabbitMQ, có thể chứa cả credential BASIC\_AUTH và thông tin VIRTUAL\_HOST. |

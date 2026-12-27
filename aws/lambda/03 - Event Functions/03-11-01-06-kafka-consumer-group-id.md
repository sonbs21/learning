# Customizable consumer group ID in Lambda

> Nguồn: **AWS Lambda Developer Guide — Customizable consumer group ID in Lambda**
> <https://docs.aws.amazon.com/lambda/latest/dg/kafka-consumer-group-id.html>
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

Khi thiết lập Amazon MSK hoặc self-managed Apache Kafka làm event source, bạn có thể chỉ định một [consumer group](https://developer.confluent.io/learn-more/kafka-on-the-go/consumer-groups/) ID. Consumer group ID này là định danh có sẵn của Kafka consumer group mà bạn muốn Lambda Event Function tham gia. Bạn có thể dùng tính năng này để chuyển liền mạch các hệ thống xử lý record Kafka đang chạy từ consumer khác sang Lambda.

Kafka phân phối message cho mọi consumer trong một consumer group. Nếu bạn chỉ định một consumer group ID đang có các consumer khác hoạt động, Lambda chỉ nhận một phần message từ Kafka topic. Nếu bạn muốn Lambda xử lý mọi message trong topic, hãy tắt các consumer khác trong consumer group đó.

Ngoài ra, nếu bạn chỉ định một consumer group ID và Kafka tìm thấy một consumer group hợp lệ có sẵn với cùng ID, Lambda bỏ qua [StartingPosition](03-11-01-04-kafka-starting-positions.md) của event source mapping. Thay vào đó, Lambda bắt đầu xử lý record theo offset đã commit của consumer group. Nếu bạn chỉ định một consumer group ID và Kafka không tìm thấy consumer group nào có sẵn, Lambda cấu hình event source với `StartingPosition` đã chỉ định.

Consumer group ID bạn chỉ định phải là duy nhất trong mọi Kafka event source của bạn. Sau khi tạo một Kafka event source mapping có chỉ định consumer group ID, bạn không thể cập nhật giá trị này.

**💡 Giải thích thêm**

| Consumer group ID bạn đưa | Lambda bắt đầu đọc từ |
| --- | --- |
| Đã tồn tại trong Kafka | Offset đã commit của group; `StartingPosition` bị bỏ qua |
| Chưa tồn tại | `StartingPosition` bạn chỉ định |

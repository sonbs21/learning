# Apache Kafka polling and stream starting positions in Lambda

> Nguồn: **AWS Lambda Developer Guide — Apache Kafka polling and stream starting positions in Lambda**
> <https://docs.aws.amazon.com/lambda/latest/dg/kafka-starting-positions.html>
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

[Tham số StartingPosition](https://docs.aws.amazon.com/lambda/latest/api/API_CreateEventSourceMapping.html#lambda-CreateEventSourceMapping-request-StartingPosition) cho Lambda biết khi nào bắt đầu đọc message từ Amazon MSK hoặc self-managed Apache Kafka stream của bạn. Có ba tùy chọn:

- **Latest** – Lambda bắt đầu đọc ngay sau record gần nhất trong Kafka topic.
- **Trim horizon** – Lambda bắt đầu đọc từ record cuối cùng chưa bị trim trong Kafka topic. Đây cũng là record cũ nhất trong topic.
- **At timestamp** – Lambda bắt đầu đọc từ một vị trí xác định bằng timestamp, tính theo Unix time (giây). Dùng [tham số StartingPositionTimestamp](https://docs.aws.amazon.com/lambda/latest/api/API_CreateEventSourceMapping.html#lambda-CreateEventSourceMapping-request-StartingPositionTimestamp) để chỉ định timestamp.

Việc poll stream trong lúc tạo hoặc cập nhật event source mapping có tính eventually consistent:

- Khi tạo event source mapping, có thể mất vài phút để bắt đầu poll event từ stream.
- Khi cập nhật event source mapping, có thể mất tới 90 giây để dừng và bắt đầu lại việc poll event từ stream.

Hành vi này nghĩa là nếu bạn chỉ định `LATEST` làm starting position cho stream, event source mapping có thể bỏ sót event trong lúc tạo hoặc cập nhật. Để đảm bảo không bỏ sót event nào, hãy chỉ định `TRIM_HORIZON` hoặc `AT_TIMESTAMP`.

**💡 Giải thích thêm**

| Giá trị | Đọc từ đâu | Có thể sót event khi tạo/cập nhật |
| --- | --- | --- |
| `LATEST` | Sau record mới nhất | Có |
| `TRIM_HORIZON` | Record cũ nhất còn trong topic | Không |
| `AT_TIMESTAMP` | Mốc thời gian bạn đưa | Không |

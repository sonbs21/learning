# Message (Messages)

> Cấu trúc message của Kafka, gồm header và payload key/value dạng mờ (opaque).
>
> Nguồn: <https://kafka.apache.org/44/implementation/messages/> (Apache Kafka 4.4, Apache License 2.0)

Message gồm một header có độ dài thay đổi, một mảng byte key dạng mờ (opaque) có độ dài thay đổi, và một mảng byte value dạng mờ có độ dài thay đổi. Định dạng của header được mô tả ở phần tiếp theo. Để key và value ở dạng mờ là quyết định đúng đắn: hiện nay các thư viện serialization đang tiến bộ rất nhiều, và bất kỳ lựa chọn cụ thể nào cũng khó phù hợp với mọi mục đích sử dụng. Không cần phải nói, một ứng dụng cụ thể dùng Kafka nhiều khả năng sẽ quy định một kiểu serialization cụ thể như một phần trong cách sử dụng của nó. Interface `RecordBatch` đơn giản chỉ là một iterator duyệt qua các message, với các method chuyên biệt để đọc và ghi hàng loạt vào một NIO `Channel`.

---

Trang trước: [Tầng mạng](01-network-layer.md) · Trang tiếp theo: [Định dạng message](03-message-format.md)

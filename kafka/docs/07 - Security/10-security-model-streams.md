# Mô hình bảo mật của Kafka Streams (Kafka Streams Security Model)

> Mở rộng mô hình bảo mật của Apache Kafka cho Kafka Streams: principal, ACL cần thiết, state cục bộ và những trường hợp không phải lỗ hổng.
>
> Nguồn: <https://kafka.apache.org/44/security/security-model-streams/> (Apache Kafka 4.4, Apache License 2.0)

Trang này mở rộng [mô hình bảo mật của Apache Kafka](08-security-model.md) cho Kafka Streams. Từ góc nhìn của cluster, một ứng dụng Streams là một Kafka client thông thường và kế thừa mô hình xác thực, phân quyền và mã hóa đường truyền của broker thông qua cùng các cấu hình client `ssl.*` và `sasl.*`.

## Những điều bạn cần biết (Things You Need To Know)

- **Streams là một thư viện client, không phải một dịch vụ.** Nó chạy bên trong tiến trình của ứng dụng của bạn, nên ranh giới bảo mật của nó là ranh giới của ứng dụng; không có bề mặt mạng Streams riêng nào cần bảo mật.
- **Một ứng dụng Streams xác thực dưới một principal duy nhất.** Principal đó cần ACL bao phủ các source topic, các internal topic repartition/changelog của nó (thường là `<application.id>-*`), và consumer group `<application.id>`.
- **State cục bộ nằm trên đĩa.** Các state store và changelog của chúng chỉ được bảo vệ ở mức của hệ thống file trên host và cách broker xử lý dữ liệu lưu trữ (at-rest); Kafka không mã hóa chúng.

## Những trường hợp đã biết không phải lỗ hổng (Known Non-Findings)

Phù hợp với [cách phân loại của mô hình cốt lõi](08-security-model.md), những điều sau đây, tự bản thân chúng, không phải là lỗ hổng bảo mật:

- **Các vấn đề ở mức ứng dụng trong một topology Streams.** Streams chạy bên trong ứng dụng của người dùng, nên lỗi trong processor do người dùng cung cấp, trong việc xử lý state, hay trong code topology đều nằm trong ranh giới tin cậy của ứng dụng, không phải của broker.
- **State cục bộ có thể đọc được trên host.** Các state store và changelog trên đĩa được bảo vệ bởi hệ thống file của host, không phải bởi Kafka; việc đọc chúng đòi hỏi quyền truy cập cục bộ, vốn nằm ngoài mô hình.

---

Trang trước: [Mô hình bảo mật của Kafka Connect](09-security-model-connect.md)

# Tổng quan về bảo mật (Security Overview)

> Các biện pháp bảo mật mà Kafka hiện hỗ trợ: xác thực, mã hóa và phân quyền.
>
> Nguồn: <https://kafka.apache.org/44/security/security-overview/> (Apache Kafka 4.4, Apache License 2.0)

Hiện tại các biện pháp bảo mật sau được hỗ trợ:

1. Xác thực (authentication — xác minh danh tính bên kết nối) các kết nối tới broker từ client (producer và consumer), từ các broker khác và từ các công cụ, dùng SSL hoặc SASL. Kafka hỗ trợ các cơ chế SASL sau:
   * SASL/GSSAPI (Kerberos) - từ phiên bản 0.9.0.0
   * SASL/PLAIN - từ phiên bản 0.10.0.0
   * SASL/SCRAM-SHA-256 và SASL/SCRAM-SHA-512 - từ phiên bản 0.10.2.0
   * SASL/OAUTHBEARER - từ phiên bản 2.0

2. Mã hóa (encryption) dữ liệu truyền giữa broker và client, giữa các broker với nhau, hoặc giữa broker và các công cụ, bằng SSL (Lưu ý rằng hiệu năng sẽ giảm khi bật SSL, mức độ giảm phụ thuộc vào loại CPU và hiện thực JVM.)

3. Phân quyền (authorization — kiểm soát ai được làm gì) cho các thao tác đọc / ghi của client

4. Cơ chế phân quyền có thể thay thế dạng plugin (pluggable) và hỗ trợ tích hợp với các dịch vụ phân quyền bên ngoài

Cần lưu ý rằng bảo mật là tùy chọn - Kafka hỗ trợ các cluster không bảo mật, cũng như kết hợp lẫn lộn các client có xác thực, không xác thực, có mã hóa và không mã hóa. Các hướng dẫn bên dưới giải thích cách cấu hình và sử dụng các tính năng bảo mật ở cả client lẫn broker.

---

Trang trước: [Các replica đủ điều kiện làm leader](<../06 - Operations/12-eligible-leader-replicas.md>) · Trang tiếp theo: [Cấu hình listener](02-listener-configuration.md)

# Cấu hình listener (Listener Configuration)

> Cách khai báo các listener (cổng lắng nghe kết nối) trên Kafka server, gán giao thức bảo mật cho từng listener, và cấu hình listener cho broker/controller trong KRaft.
>
> Nguồn: <https://kafka.apache.org/44/security/listener-configuration/> (Apache Kafka 4.4, Apache License 2.0)

Để bảo mật một Kafka cluster, cần bảo mật các kênh dùng để giao tiếp với các server. Mỗi server phải định nghĩa tập các listener (điểm lắng nghe kết nối) dùng để nhận request từ client cũng như từ các server khác. Mỗi listener có thể được cấu hình để xác thực client bằng nhiều cơ chế khác nhau và để đảm bảo lưu lượng giữa server và client được mã hóa. Phần này cung cấp kiến thức nhập môn về cấu hình listener.

Kafka server hỗ trợ lắng nghe kết nối trên nhiều port. Điều này được cấu hình qua thuộc tính `listeners` trong cấu hình server, nhận một danh sách các listener cần bật, phân tách bằng dấu phẩy. Mỗi server phải định nghĩa ít nhất một listener. Định dạng của mỗi listener được định nghĩa trong `listeners` như sau:

```text
{LISTENER_NAME}://{hostname}:{port}
```

`LISTENER_NAME` thường là một tên mang tính mô tả, thể hiện mục đích của listener. Ví dụ, nhiều cấu hình dùng một listener riêng cho lưu lượng của client, nên có thể gọi listener tương ứng là `CLIENT` trong cấu hình:

```java-properties
listeners=CLIENT://localhost:9092
```

Giao thức bảo mật (security protocol) của mỗi listener được định nghĩa trong một cấu hình riêng: `listener.security.protocol.map`. Giá trị là một danh sách, phân tách bằng dấu phẩy, ánh xạ mỗi listener tới giao thức bảo mật của nó. Ví dụ, cấu hình giá trị sau chỉ định rằng listener `CLIENT` sẽ dùng SSL còn listener `BROKER` sẽ dùng plaintext (văn bản thuần, không mã hóa).

```java-properties
listener.security.protocol.map=CLIENT:SSL,BROKER:PLAINTEXT
```

Các lựa chọn có thể có (không phân biệt hoa thường) cho giao thức bảo mật như sau:

  1. PLAINTEXT
  2. SSL
  3. SASL_PLAINTEXT
  4. SASL_SSL

Giao thức plaintext không cung cấp bảo mật nào và không cần cấu hình bổ sung. Trong các phần tiếp theo, tài liệu này trình bày cách cấu hình các giao thức còn lại.

Nếu mỗi listener cần thiết dùng một giao thức bảo mật riêng, cũng có thể dùng tên giao thức bảo mật làm tên listener trong `listeners`. Với ví dụ ở trên, ta có thể bỏ qua việc định nghĩa các listener `CLIENT` và `BROKER` bằng định nghĩa sau:

```java-properties
listeners=SSL://localhost:9092,PLAINTEXT://localhost:9093
```

Tuy nhiên, chúng tôi khuyến nghị người dùng đặt tên tường minh cho các listener vì điều đó làm rõ mục đích sử dụng của từng listener.

Trong các listener thuộc danh sách này, có thể khai báo listener dùng cho giao tiếp giữa các broker (inter-broker) bằng cách đặt cấu hình `inter.broker.listener.name` thành tên của listener đó. Mục đích chính của inter-broker listener là sao chép partition (partition replication). Nếu không được định nghĩa, inter-broker listener sẽ được xác định theo giao thức bảo mật trong `security.inter.broker.protocol`, mặc định là `PLAINTEXT`.

Trong một KRaft cluster, broker là bất kỳ server nào có vai trò `broker` được bật trong `process.roles`, và controller là bất kỳ server nào có vai trò `controller` được bật. Cấu hình listener phụ thuộc vào vai trò. Listener được định nghĩa bởi `inter.broker.listener.name` chỉ được dùng cho các request giữa các broker. Ngược lại, controller phải dùng listener riêng, được định nghĩa bởi cấu hình `controller.listener.names`. Giá trị này không được trùng với inter-broker listener.

Controller nhận request cả từ các controller khác lẫn từ broker. Vì lý do này, ngay cả khi một server không bật vai trò `controller` (tức nó chỉ là broker), nó vẫn phải định nghĩa controller listener cùng mọi thuộc tính bảo mật cần thiết để cấu hình listener đó. Ví dụ, ta có thể dùng cấu hình sau trên một broker độc lập (standalone):

```java-properties
process.roles=broker
listeners=BROKER://localhost:9092
inter.broker.listener.name=BROKER
controller.quorum.bootstrap.servers=localhost:9093
controller.listener.names=CONTROLLER
listener.security.protocol.map=BROKER:SASL_SSL,CONTROLLER:SASL_SSL
```

Trong ví dụ này, controller listener vẫn được cấu hình để dùng giao thức bảo mật `SASL_SSL`, nhưng nó không nằm trong `listeners` vì broker không tự mở (expose) controller listener. Port dùng trong trường hợp này lấy từ cấu hình `controller.quorum.voters`, nơi định nghĩa danh sách đầy đủ các controller.

Với các KRaft server bật cả vai trò broker lẫn controller, cấu hình cũng tương tự. Khác biệt duy nhất là controller listener phải nằm trong `listeners`:

```java-properties
process.roles=broker,controller
listeners=BROKER://localhost:9092,CONTROLLER://localhost:9093
inter.broker.listener.name=BROKER
controller.quorum.bootstrap.servers=localhost:9093
controller.listener.names=CONTROLLER
listener.security.protocol.map=BROKER:SASL_SSL,CONTROLLER:SASL_SSL
```

Bắt buộc host và port được định nghĩa trong `controller.quorum.bootstrap.servers` phải được định tuyến tới các controller listener đang được mở. Ví dụ, ở đây listener `CONTROLLER` được gắn (bind) vào localhost:9093. Chuỗi kết nối định nghĩa bởi `controller.quorum.bootstrap.servers` khi đó cũng phải dùng localhost:9093, như trong ví dụ này.

Controller sẽ chấp nhận request trên tất cả listener được định nghĩa bởi `controller.listener.names`. Thông thường chỉ có một controller listener, nhưng có thể có nhiều hơn. Ví dụ, điều này cung cấp cách để chuyển listener đang hoạt động từ port hoặc giao thức bảo mật này sang port hoặc giao thức khác thông qua việc khởi động lại lần lượt (roll) cluster (một lần roll để mở listener mới, và một lần roll để gỡ listener cũ). Khi có nhiều controller listener được định nghĩa, listener đầu tiên trong danh sách sẽ được dùng cho các request gửi đi (outbound).

Theo thông lệ trong Kafka, client dùng một listener riêng. Điều này cho phép các listener nội bộ cluster được cô lập ở cấp mạng. Với controller listener trong KRaft, listener này nên được cô lập vì client dù sao cũng không làm việc với nó. Client được kỳ vọng kết nối tới bất kỳ listener nào khác được cấu hình trên broker. Mọi request dành cho controller sẽ được chuyển tiếp (forward) như mô tả bên dưới

Trong phần tiếp theo, tài liệu này trình bày cách bật SSL trên một listener để mã hóa cũng như xác thực. Phần sau đó sẽ trình bày các cơ chế xác thực bổ sung dùng SASL.

---

Trang trước: [Tổng quan về bảo mật](01-security-overview.md) · Trang tiếp theo: [Mã hóa và xác thực bằng SSL](03-encryption-and-authentication-using-ssl.md)

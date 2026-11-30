# Bổ sung tính năng bảo mật vào cluster đang chạy (Incorporating Security Features in a Running Cluster)

> Cách bật SSL/SASL cho một Kafka cluster đang chạy theo từng giai đoạn khởi động lại lần lượt, không gây gián đoạn.
>
> Nguồn: <https://kafka.apache.org/44/security/incorporating-security-features-in-a-running-cluster/> (Apache Kafka 4.4, Apache License 2.0)

Bạn có thể bảo mật một cluster đang chạy bằng một hoặc nhiều giao thức được hỗ trợ đã trình bày trước đó. Việc này được thực hiện theo từng giai đoạn:

  * Khởi động lại lần lượt (incrementally bounce) các node trong cluster để mở thêm (các) port được bảo mật.
  * Khởi động lại các client để dùng port được bảo mật thay vì port PLAINTEXT (giả sử bạn đang bảo mật kết nối client-broker).
  * Khởi động lại lần lượt cluster một lần nữa để bật bảo mật giữa broker với broker (nếu cần)
  * Một lần khởi động lại lần lượt cuối cùng để đóng port PLAINTEXT.

Các bước cụ thể để cấu hình SSL và SASL được mô tả trong mục 7.3 và 7.4 (xem [Mã hóa và xác thực bằng SSL](03-encryption-and-authentication-using-ssl.md) và [Xác thực bằng SASL](04-authentication-using-sasl.md)). Hãy làm theo các bước đó để bật bảo mật cho (các) giao thức bạn mong muốn.

Hiện thực bảo mật cho phép bạn cấu hình các giao thức khác nhau cho cả giao tiếp broker-client lẫn broker-broker. Chúng phải được bật trong các lần khởi động lại riêng biệt. Một port PLAINTEXT phải được để mở suốt quá trình để các broker và/hoặc client có thể tiếp tục giao tiếp.

Khi thực hiện khởi động lại lần lượt, hãy dừng các broker một cách sạch sẽ bằng SIGTERM. Một thực hành tốt nữa là chờ các replica vừa khởi động lại quay trở lại danh sách ISR trước khi chuyển sang node tiếp theo.

Ví dụ, giả sử ta muốn mã hóa cả giao tiếp broker-client lẫn broker-broker bằng SSL. Trong lần khởi động lại lần lượt đầu tiên, một port SSL được mở trên mỗi node:

```java-properties
listeners=PLAINTEXT://broker1:9091,SSL://broker1:9092
```

Sau đó ta khởi động lại các client, đổi cấu hình của chúng để trỏ tới port được bảo mật vừa mở:

```java-properties
bootstrap.servers = [broker1:9092,...]
security.protocol = SSL
...etc
```

Trong lần khởi động lại server lần lượt thứ hai, ta chỉ thị Kafka dùng SSL làm giao thức broker-broker (sẽ dùng cùng port SSL):

```java-properties
listeners=PLAINTEXT://broker1:9091,SSL://broker1:9092
security.inter.broker.protocol=SSL
```

Trong lần khởi động lại cuối cùng, ta bảo mật cluster bằng cách đóng port PLAINTEXT:

```java-properties
listeners=SSL://broker1:9092
security.inter.broker.protocol=SSL
```

Ngoài ra, ta có thể chọn mở nhiều port để có thể dùng các giao thức khác nhau cho giao tiếp broker-broker và broker-client. Giả sử ta muốn dùng mã hóa SSL xuyên suốt (tức là cho cả giao tiếp broker-broker và broker-client) nhưng cũng muốn thêm xác thực SASL cho kết nối broker-client. Ta sẽ đạt được điều này bằng cách mở thêm hai port trong lần khởi động lại đầu tiên:

```java-properties
listeners=PLAINTEXT://broker1:9091,SSL://broker1:9092,SASL_SSL://broker1:9093
```

Sau đó ta khởi động lại các client, đổi cấu hình của chúng để trỏ tới port vừa mở, được bảo mật bằng SASL & SSL:

```java-properties
bootstrap.servers = [broker1:9093,...]
security.protocol = SASL_SSL
...etc
```

Lần khởi động lại server thứ hai sẽ chuyển cluster sang dùng giao tiếp broker-broker được mã hóa qua port SSL mà ta đã mở trước đó trên port 9092:

```java-properties
listeners=PLAINTEXT://broker1:9091,SSL://broker1:9092,SASL_SSL://broker1:9093
security.inter.broker.protocol=SSL
```

Lần khởi động lại cuối cùng bảo mật cluster bằng cách đóng port PLAINTEXT.

```java-properties
listeners=SSL://broker1:9092,SASL_SSL://broker1:9093
security.inter.broker.protocol=SSL
```

---

Trang trước: [Phân quyền và ACL](05-authorization-and-acls.md) · Trang tiếp theo: [Mô hình bảo mật](08-security-model.md)

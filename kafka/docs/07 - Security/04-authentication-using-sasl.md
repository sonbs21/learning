# Xác thực bằng SASL (Authentication using SASL)

> Cấu hình JAAS và SASL cho Kafka broker/client với các cơ chế GSSAPI (Kerberos), PLAIN, SCRAM, OAUTHBEARER, cùng xác thực bằng delegation token.
>
> Nguồn: <https://kafka.apache.org/44/security/authentication-using-sasl/> (Apache Kafka 4.4, Apache License 2.0)

### Cấu hình JAAS (JAAS configuration)

Kafka dùng Java Authentication and Authorization Service ([JAAS](https://docs.oracle.com/javase/8/docs/technotes/guides/security/jaas/JAASRefGuide.html) — dịch vụ xác thực và phân quyền của Java) để cấu hình SASL (Simple Authentication and Security Layer — tầng xác thực và bảo mật đơn giản).

#### Cấu hình JAAS cho Kafka broker (JAAS configuration for Kafka brokers)

`KafkaServer` là tên section trong file JAAS được mỗi KafkaServer/Broker sử dụng. Section này cung cấp các tùy chọn cấu hình SASL cho broker, bao gồm cả mọi kết nối SASL client mà broker tạo ra để giao tiếp giữa các broker. Nếu nhiều listener được cấu hình dùng SASL, tên section có thể được thêm tiền tố là tên listener viết thường theo sau bởi dấu chấm, ví dụ `sasl_ssl.KafkaServer`.

Broker cũng có thể cấu hình JAAS bằng thuộc tính cấu hình broker `sasl.jaas.config`. Tên thuộc tính phải có tiền tố listener bao gồm cả cơ chế SASL, tức là `listener.name.{listenerName}.{saslMechanism}.sasl.jaas.config`. Chỉ được chỉ định một login module trong giá trị cấu hình. Nếu nhiều cơ chế được cấu hình trên một listener, phải cung cấp cấu hình cho từng cơ chế với tiền tố listener và cơ chế. Ví dụ,

```java-properties
listener.name.sasl_ssl.scram-sha-256.sasl.jaas.config=org.apache.kafka.common.security.scram.ScramLoginModule required \
    username="admin" \
    password="admin-secret";
listener.name.sasl_ssl.plain.sasl.jaas.config=org.apache.kafka.common.security.plain.PlainLoginModule required \
    username="admin" \
    password="admin-secret" \
    user_admin="admin-secret" \
    user_alice="alice-secret";
```

Nếu cấu hình JAAS được định nghĩa ở nhiều cấp khác nhau, thứ tự ưu tiên được dùng là:

* Thuộc tính cấu hình broker `listener.name.{listenerName}.{saslMechanism}.sasl.jaas.config`
* Section `{listenerName}.KafkaServer` của cấu hình JAAS tĩnh
* Section `KafkaServer` của cấu hình JAAS tĩnh

Xem GSSAPI (Kerberos), PLAIN, SCRAM, hoặc OAUTHBEARER cho môi trường non-production/production để có các ví dụ cấu hình broker.

#### Cấu hình JAAS cho Kafka client (JAAS configuration for Kafka clients)

Client có thể cấu hình JAAS bằng thuộc tính cấu hình client sasl.jaas.config hoặc dùng file cấu hình JAAS tĩnh tương tự như broker.

##### Cấu hình JAAS bằng thuộc tính cấu hình client (JAAS configuration using client configuration property)

Client có thể chỉ định cấu hình JAAS như một thuộc tính của producer hoặc consumer mà không cần tạo file cấu hình vật lý. Chế độ này cũng cho phép các producer và consumer khác nhau trong cùng một JVM dùng các thông tin xác thực (credentials) khác nhau bằng cách chỉ định thuộc tính khác nhau cho mỗi client. Nếu cả system property cấu hình JAAS tĩnh `java.security.auth.login.config` lẫn thuộc tính client `sasl.jaas.config` đều được chỉ định, thuộc tính client sẽ được dùng.

Xem GSSAPI (Kerberos), PLAIN, SCRAM, hoặc OAUTHBEARER cho môi trường non-production/production để có các ví dụ cấu hình client.

##### Cấu hình JAAS bằng file cấu hình tĩnh (JAAS configuration using static config file)

Để cấu hình xác thực SASL trên client bằng file cấu hình JAAS tĩnh:

1. Thêm một file cấu hình JAAS có section đăng nhập client tên là `KafkaClient`. Cấu hình một login module trong `KafkaClient` cho cơ chế đã chọn như mô tả trong các ví dụ thiết lập GSSAPI (Kerberos), PLAIN, SCRAM, hoặc OAUTHBEARER non-production/production. Ví dụ, thông tin xác thực GSSAPI có thể được cấu hình như sau:

   ```text
   KafkaClient {
       com.sun.security.auth.module.Krb5LoginModule required
       useKeyTab=true
       storeKey=true
       keyTab="/etc/security/keytabs/kafka_client.keytab"
       principal="kafka-client-1@EXAMPLE.COM";
   };
   ```

2. Truyền vị trí file cấu hình JAAS làm tham số JVM cho mỗi JVM của client. Ví dụ:

   ```text
   -Djava.security.auth.login.config=/etc/kafka/kafka_client_jaas.conf
   ```

### Cấu hình SASL (SASL configuration)

SASL có thể được dùng với PLAINTEXT hoặc SSL làm tầng truyền tải (transport layer), tương ứng với giao thức bảo mật SASL_PLAINTEXT hoặc SASL_SSL. Nếu dùng SASL_SSL, thì SSL cũng phải được cấu hình.

#### Các cơ chế SASL (SASL mechanisms)

Kafka hỗ trợ các cơ chế SASL sau:

* GSSAPI (Kerberos)
* PLAIN
* SCRAM-SHA-256
* SCRAM-SHA-512
* OAUTHBEARER
#### Cấu hình SASL cho Kafka broker (SASL configuration for Kafka brokers)

1. Cấu hình một port SASL trong server.properties, bằng cách thêm ít nhất một trong SASL_PLAINTEXT hoặc SASL_SSL vào tham số _listeners_, tham số này chứa một hoặc nhiều giá trị phân tách bằng dấu phẩy:

   ```java-properties
   listeners=SASL_PLAINTEXT://host.name:port
   ```

   Nếu bạn chỉ cấu hình một port SASL (hoặc nếu bạn muốn các Kafka broker xác thực lẫn nhau bằng SASL) thì hãy đảm bảo đặt cùng giao thức SASL cho giao tiếp giữa các broker:

   ```java-properties
   security.inter.broker.protocol=SASL_PLAINTEXT (or SASL_SSL)
   ```

2. Chọn một hoặc nhiều cơ chế được hỗ trợ để bật trên broker và làm theo các bước cấu hình SASL cho cơ chế đó. Để bật nhiều cơ chế trên broker, làm theo các bước ở đây.
#### Cấu hình SASL cho Kafka client (SASL configuration for Kafka clients)

Xác thực SASL chỉ được hỗ trợ cho Java Kafka producer và consumer mới, API cũ không được hỗ trợ.

Để cấu hình xác thực SASL trên client, chọn một cơ chế SASL đã được bật trên broker để xác thực client và làm theo các bước cấu hình SASL cho cơ chế đã chọn.

Lưu ý: Khi thiết lập kết nối tới broker qua SASL, client có thể thực hiện tra cứu DNS ngược (reverse DNS lookup) địa chỉ của broker. Do cách JRE hiện thực tra cứu DNS ngược, client có thể gặp SASL handshake chậm nếu không dùng tên miền đầy đủ (FQDN), cho cả `bootstrap.servers` của client lẫn `advertised.listeners` của broker.

### Xác thực bằng SASL/Kerberos (Authentication using SASL/Kerberos)

#### Điều kiện tiên quyết (Prerequisites)

1. **Kerberos**
   Nếu tổ chức của bạn đã dùng một Kerberos server (ví dụ, qua Active Directory), không cần cài một server mới chỉ cho Kafka. Nếu chưa, bạn sẽ cần cài một server; nhà cung cấp bản Linux của bạn nhiều khả năng có sẵn package cho Kerberos và một hướng dẫn ngắn về cách cài đặt và cấu hình ([Ubuntu](https://help.ubuntu.com/community/Kerberos), [Redhat](https://access.redhat.com/documentation/en-US/Red_Hat_Enterprise_Linux/6/html/Managing_Smart_Cards/installing-kerberos.html)). Lưu ý rằng nếu bạn dùng Oracle Java, bạn sẽ cần tải các file JCE policy cho phiên bản Java của mình và sao chép chúng vào $JAVA_HOME/jre/lib/security.

2. **Tạo Kerberos Principal (Create Kerberos Principals)**
   Nếu bạn dùng Kerberos hoặc Active Directory server của tổ chức, hãy yêu cầu quản trị viên Kerberos cấp một principal (danh tính được xác thực) cho mỗi Kafka broker trong cluster và cho mọi user hệ điều hành sẽ truy cập Kafka bằng xác thực Kerberos (qua client và công cụ).

   Nếu bạn tự cài Kerberos, bạn sẽ cần tự tạo các principal này bằng các lệnh sau:

   ```bash
   $ sudo /usr/sbin/kadmin.local -q 'addprinc -randkey kafka/{hostname}@{REALM}'
   $ sudo /usr/sbin/kadmin.local -q "ktadd -k /etc/security/keytabs/{keytabname}.keytab kafka/{hostname}@{REALM}"
   ```

3. **Đảm bảo mọi host đều truy cập được bằng hostname** - Kerberos yêu cầu tất cả host của bạn đều có thể được phân giải bằng FQDN của chúng.
#### Cấu hình Kafka Broker (Configuring Kafka Brokers)

1. Thêm một file JAAS đã chỉnh sửa phù hợp, tương tự như file dưới đây, vào thư mục cấu hình của mỗi Kafka broker; trong ví dụ này ta gọi nó là kafka_server_jaas.conf (lưu ý rằng mỗi broker nên có keytab riêng):

   ```text
   KafkaServer {
       com.sun.security.auth.module.Krb5LoginModule required
       useKeyTab=true
       storeKey=true
       keyTab="/etc/security/keytabs/kafka_server.keytab"
       principal="kafka/kafka1.hostname.com@EXAMPLE.COM";
   };
   ```

   Section `KafkaServer` trong file JAAS cho broker biết principal nào cần dùng và vị trí của keytab (file chứa khóa của principal) nơi principal này được lưu. Nó cho phép broker đăng nhập bằng keytab được chỉ định trong section này.

2. Truyền vị trí file JAAS và (tùy chọn) file krb5 làm tham số JVM cho mỗi Kafka broker (xem [tại đây](https://docs.oracle.com/javase/8/docs/technotes/guides/security/jgss/tutorials/KerberosReq.html) để biết thêm chi tiết):

   ```text
   -Djava.security.krb5.conf=/etc/kafka/krb5.conf
   -Djava.security.auth.login.config=/etc/kafka/kafka_server_jaas.conf
   ```

3. Đảm bảo các keytab được cấu hình trong file JAAS có thể đọc được bởi user hệ điều hành dùng để khởi động kafka broker.

4. Cấu hình port SASL và các cơ chế SASL trong server.properties như mô tả ở đây. Ví dụ:

   ```java-properties
   listeners=SASL_PLAINTEXT://host.name:port
   security.inter.broker.protocol=SASL_PLAINTEXT
   sasl.mechanism.inter.broker.protocol=GSSAPI
   sasl.enabled.mechanisms=GSSAPI
   ```

   Ta cũng phải cấu hình service name trong server.properties, giá trị này phải khớp với tên principal của các kafka broker. Trong ví dụ trên, principal là "kafka/kafka1.hostname.com@EXAMPLE.com", nên:

   ```java-properties
   sasl.kerberos.service.name=kafka
   ```

#### Cấu hình Kafka Client (Configuring Kafka Clients)

Để cấu hình xác thực SASL trên client:
1. Client (producer, consumer, connect worker, v.v.) sẽ xác thực với cluster bằng principal riêng của chúng (thường trùng tên với user chạy client), vì vậy hãy lấy hoặc tạo các principal này khi cần. Sau đó cấu hình thuộc tính cấu hình JAAS cho mỗi client. Các client khác nhau trong một JVM có thể chạy dưới các user khác nhau bằng cách chỉ định các principal khác nhau. Thuộc tính `sasl.jaas.config` trong producer.properties hoặc consumer.properties mô tả cách các client như producer và consumer có thể kết nối tới Kafka Broker. Sau đây là ví dụ cấu hình cho một client dùng keytab (khuyến nghị cho các tiến trình chạy lâu dài):

   ```java-properties
   sasl.jaas.config=com.sun.security.auth.module.Krb5LoginModule required \
       useKeyTab=true \
       storeKey=true \
       keyTab="/etc/security/keytabs/kafka_client.keytab" \
       principal="kafka-client-1@EXAMPLE.COM";
   ```

   Với các tiện ích dòng lệnh như kafka-console-consumer hoặc kafka-console-producer, có thể dùng kinit cùng với "useTicketCache=true" như sau:

   ```java-properties
   sasl.jaas.config=com.sun.security.auth.module.Krb5LoginModule required \
       useTicketCache=true;
   ```

Ngoài ra, cấu hình JAAS cho client cũng có thể được chỉ định làm tham số JVM, tương tự như broker như mô tả ở đây. Client dùng section đăng nhập tên `KafkaClient`. Tùy chọn này chỉ cho phép một user cho mọi kết nối client từ một JVM.
2. Đảm bảo các keytab được cấu hình trong cấu hình JAAS có thể đọc được bởi user hệ điều hành dùng để khởi động kafka client.
3. Tùy chọn truyền vị trí file krb5 làm tham số JVM cho mỗi JVM của client (xem [tại đây](https://docs.oracle.com/javase/8/docs/technotes/guides/security/jgss/tutorials/KerberosReq.html) để biết thêm chi tiết):

   ```text
   -Djava.security.krb5.conf=/etc/kafka/krb5.conf
   ```

4. Cấu hình các thuộc tính sau trong producer.properties hoặc consumer.properties:

   ```java-properties
   security.protocol=SASL_PLAINTEXT (or SASL_SSL)
   sasl.mechanism=GSSAPI
   sasl.kerberos.service.name=kafka
   ```

### Xác thực bằng SASL/PLAIN (Authentication using SASL/PLAIN)

SASL/PLAIN là một cơ chế xác thực username/password đơn giản, thường được dùng cùng TLS để mã hóa nhằm hiện thực xác thực an toàn. Kafka hỗ trợ một hiện thực mặc định cho SASL/PLAIN, có thể được mở rộng để dùng trong production như mô tả ở đây.

Với hiện thực mặc định của `principal.builder.class`, username được dùng làm `Principal` đã xác thực cho việc cấu hình ACL, v.v.
#### Cấu hình Kafka Broker (Configuring Kafka Brokers)

1. Thêm một file JAAS đã chỉnh sửa phù hợp, tương tự như file dưới đây, vào thư mục cấu hình của mỗi Kafka broker; trong ví dụ này ta gọi nó là kafka_server_jaas.conf:

   ```text
   KafkaServer {
       org.apache.kafka.common.security.plain.PlainLoginModule required
       username="admin"
       password="admin-secret"
       user_admin="admin-secret"
       user_alice="alice-secret";
   };
   ```

   Cấu hình này định nghĩa hai user (_admin_ và _alice_). Các thuộc tính `username` và `password` trong section `KafkaServer` được broker dùng để khởi tạo kết nối tới các broker khác. Trong ví dụ này, _admin_ là user cho giao tiếp giữa các broker. Tập thuộc tính `user__userName_` định nghĩa mật khẩu cho tất cả user kết nối tới broker, và broker xác thực mọi kết nối client, bao gồm cả kết nối từ các broker khác, bằng các thuộc tính này.
2. Truyền vị trí file cấu hình JAAS làm tham số JVM cho mỗi Kafka broker:

   ```text
   -Djava.security.auth.login.config=/etc/kafka/kafka_server_jaas.conf
   ```

3. Cấu hình port SASL và các cơ chế SASL trong server.properties như mô tả ở đây. Ví dụ:

   ```java-properties
   listeners=SASL_SSL://host.name:port
   security.inter.broker.protocol=SASL_SSL
   sasl.mechanism.inter.broker.protocol=PLAIN
   sasl.enabled.mechanisms=PLAIN
   ```

#### Cấu hình Kafka Client (Configuring Kafka Clients)

Để cấu hình xác thực SASL trên client:
1. Cấu hình thuộc tính cấu hình JAAS cho mỗi client trong producer.properties hoặc consumer.properties. Login module mô tả cách các client như producer và consumer có thể kết nối tới Kafka Broker. Sau đây là ví dụ cấu hình cho một client với cơ chế PLAIN:

   ```java-properties
   sasl.jaas.config=org.apache.kafka.common.security.plain.PlainLoginModule required \
       username="alice" \
       password="alice-secret";
   ```

   Các tùy chọn `username` và `password` được client dùng để cấu hình user cho kết nối client. Trong ví dụ này, client kết nối tới broker với tư cách user _alice_. Các client khác nhau trong một JVM có thể kết nối dưới các user khác nhau bằng cách chỉ định username và password khác nhau trong `sasl.jaas.config`.

Ngoài ra, cấu hình JAAS cho client cũng có thể được chỉ định làm tham số JVM, tương tự như broker như mô tả ở đây. Client dùng section đăng nhập tên `KafkaClient`. Tùy chọn này chỉ cho phép một user cho mọi kết nối client từ một JVM.

2. Cấu hình các thuộc tính sau trong producer.properties hoặc consumer.properties:

   ```java-properties
   security.protocol=SASL_SSL
   sasl.mechanism=PLAIN
   ```

#### Dùng SASL/PLAIN trong production (Use of SASL/PLAIN in production)

* SASL/PLAIN chỉ nên được dùng với SSL làm tầng truyền tải để đảm bảo mật khẩu dạng rõ (clear password) không bị truyền trên đường mạng mà không được mã hóa.
* Hiện thực mặc định của SASL/PLAIN trong Kafka chỉ định username và password trong file cấu hình JAAS như minh họa ở đây. Từ Kafka phiên bản 2.0 trở đi, bạn có thể tránh lưu mật khẩu dạng rõ trên đĩa bằng cách cấu hình callback handler riêng lấy username và password từ một nguồn bên ngoài, dùng các tùy chọn cấu hình `sasl.server.callback.handler.class` và `sasl.client.callback.handler.class`.
* Trong các hệ thống production, các server xác thực bên ngoài có thể hiện thực việc xác thực mật khẩu. Từ Kafka phiên bản 2.0 trở đi, bạn có thể cắm (plug in) callback handler riêng dùng server xác thực bên ngoài để xác minh mật khẩu bằng cách cấu hình `sasl.server.callback.handler.class`.
### Xác thực bằng SASL/SCRAM (Authentication using SASL/SCRAM)

Salted Challenge Response Authentication Mechanism (SCRAM) là một họ các cơ chế SASL giải quyết các mối lo về bảo mật của những cơ chế truyền thống thực hiện xác thực username/password như PLAIN và DIGEST-MD5. Cơ chế này được định nghĩa trong [RFC 5802](https://tools.ietf.org/html/rfc5802). Kafka hỗ trợ [SCRAM-SHA-256](https://tools.ietf.org/html/rfc7677) và SCRAM-SHA-512, có thể dùng cùng TLS để thực hiện xác thực an toàn. Với hiện thực mặc định của `principal.builder.class`, username được dùng làm `Principal` đã xác thực cho việc cấu hình ACL, v.v. Hiện thực SCRAM mặc định trong Kafka lưu các credential SCRAM trong metadata log. Xem mục Các cân nhắc về bảo mật để biết thêm chi tiết.

#### Tạo SCRAM Credential (Creating SCRAM Credentials)

Hiện thực SCRAM trong Kafka dùng metadata log làm kho lưu credential. Có thể tạo credential trong metadata log bằng `kafka-storage.sh` hoặc `kafka-configs.sh`. Với mỗi cơ chế SCRAM được bật, credential phải được tạo bằng cách thêm một cấu hình mang tên cơ chế. Credential cho giao tiếp giữa các broker phải được tạo trước khi khởi động Kafka broker. `kafka-storage.sh` có thể định dạng (format) storage với các credential ban đầu. Credential của client có thể được tạo và cập nhật động, và credential đã cập nhật sẽ được dùng để xác thực các kết nối mới. `kafka-configs.sh` có thể dùng để tạo và cập nhật credential sau khi Kafka broker đã khởi động.

Tạo SCRAM credential ban đầu cho user _admin_ với mật khẩu _admin-secret_ :

```bash
$ bin/kafka-storage.sh format -t $(bin/kafka-storage.sh random-uuid) \
    -c config/server.properties \
    --add-scram 'SCRAM-SHA-256=[name="admin",password="admin-secret"]'
```

Tạo SCRAM credential cho user _alice_ với mật khẩu _alice-secret_ (xem mục Cấu hình Kafka Client để biết cấu hình client):

```bash
$ bin/kafka-configs.sh --bootstrap-server localhost:9092 --alter \
    --add-config 'SCRAM-SHA-256=[iterations=8192,password=alice-secret]' \
    --entity-type users --entity-name alice --command-config client.properties
```

Số vòng lặp (iteration count) mặc định là 4096 được dùng nếu không chỉ định iterations. Một salt ngẫu nhiên được tạo nếu không chỉ định. Danh tính SCRAM, gồm salt, iterations, StoredKey và ServerKey, được lưu trong metadata log. Xem [RFC 5802](https://tools.ietf.org/html/rfc5802) để biết chi tiết về danh tính SCRAM và từng trường.

Có thể liệt kê các credential hiện có bằng tùy chọn _\--describe_:

```bash
$ bin/kafka-configs.sh --bootstrap-server localhost:9092 --describe \
    --entity-type users --entity-name alice --command-config client.properties
```

Có thể xóa credential cho một hoặc nhiều cơ chế SCRAM bằng tùy chọn _\--alter --delete-config_:

```bash
$ bin/kafka-configs.sh --bootstrap-server localhost:9092 --alter \
    --delete-config 'SCRAM-SHA-256' --entity-type users --entity-name alice \
    --command-config client.properties
```

#### Cấu hình Kafka Broker (Configuring Kafka Brokers)
1. Thêm một file JAAS đã chỉnh sửa phù hợp, tương tự như file dưới đây, vào thư mục cấu hình của mỗi Kafka broker; trong ví dụ này ta gọi nó là kafka_server_jaas.conf:

   ```text
   KafkaServer {
       org.apache.kafka.common.security.scram.ScramLoginModule required
       username="admin"
       password="admin-secret";
   };
   ```

   Các thuộc tính `username` và `password` trong section `KafkaServer` được broker dùng để khởi tạo kết nối tới các broker khác. Trong ví dụ này, _admin_ là user cho giao tiếp giữa các broker.
2. Truyền vị trí file cấu hình JAAS làm tham số JVM cho mỗi Kafka broker:

   ```text
   -Djava.security.auth.login.config=/etc/kafka/kafka_server_jaas.conf
   ```

3. Cấu hình port SASL và các cơ chế SASL trong server.properties như mô tả ở đây. Ví dụ:

   ```java-properties
   listeners=SASL_SSL://host.name:port
   security.inter.broker.protocol=SASL_SSL
   sasl.mechanism.inter.broker.protocol=SCRAM-SHA-256 (or SCRAM-SHA-512)
   sasl.enabled.mechanisms=SCRAM-SHA-256 (or SCRAM-SHA-512)
   ```

#### Cấu hình Kafka Client (Configuring Kafka Clients)

Để cấu hình xác thực SASL trên client:
1. Cấu hình thuộc tính cấu hình JAAS cho mỗi client trong producer.properties hoặc consumer.properties. Login module mô tả cách các client như producer và consumer có thể kết nối tới Kafka Broker. Sau đây là ví dụ cấu hình cho một client với các cơ chế SCRAM:

   ```java-properties
   sasl.jaas.config=org.apache.kafka.common.security.scram.ScramLoginModule required \
       username="alice" \
       password="alice-secret";
   ```

   Các tùy chọn `username` và `password` được client dùng để cấu hình user cho kết nối client. Trong ví dụ này, client kết nối tới broker với tư cách user _alice_. Các client khác nhau trong một JVM có thể kết nối dưới các user khác nhau bằng cách chỉ định username và password khác nhau trong `sasl.jaas.config`.

Ngoài ra, cấu hình JAAS cho client cũng có thể được chỉ định làm tham số JVM, tương tự như broker như mô tả ở đây. Client dùng section đăng nhập tên `KafkaClient`. Tùy chọn này chỉ cho phép một user cho mọi kết nối client từ một JVM.

2. Cấu hình các thuộc tính sau trong producer.properties hoặc consumer.properties:

   ```java-properties
   security.protocol=SASL_SSL
   sasl.mechanism=SCRAM-SHA-256 (or SCRAM-SHA-512)
   ```

#### Các cân nhắc về bảo mật cho SASL/SCRAM (Security Considerations for SASL/SCRAM)

* Hiện thực mặc định của SASL/SCRAM trong Kafka lưu các credential SCRAM trong metadata log. Điều này phù hợp để dùng trong production ở những hệ thống mà các KRaft controller được bảo mật và nằm trong mạng riêng.
* Kafka chỉ hỗ trợ các hàm băm mạnh SHA-256 và SHA-512 với số vòng lặp tối thiểu là 4096. Hàm băm mạnh kết hợp với mật khẩu mạnh và số vòng lặp cao giúp chống lại tấn công brute force (dò vét cạn) nếu bảo mật của KRaft controller bị xâm phạm.
* SCRAM chỉ nên được dùng với mã hóa TLS để ngăn chặn việc nghe lén các trao đổi SCRAM. Điều này giúp chống lại tấn công từ điển (dictionary) hoặc brute force và chống mạo danh nếu bảo mật của KRaft controller bị xâm phạm.
* Từ Kafka phiên bản 2.0 trở đi, kho credential SASL/SCRAM mặc định có thể được thay thế bằng các callback handler tùy chỉnh thông qua cấu hình `sasl.server.callback.handler.class`, trong những hệ thống mà KRaft controller không được bảo mật.
* Để biết thêm chi tiết về các cân nhắc bảo mật, xem [RFC 5802](https://tools.ietf.org/html/rfc5802#section-9).
### Xác thực bằng SASL/OAUTHBEARER (Authentication using SASL/OAUTHBEARER)

[OAuth 2 Authorization Framework](https://tools.ietf.org/html/rfc6749) "cho phép một ứng dụng bên thứ ba có được quyền truy cập giới hạn vào một dịch vụ HTTP, hoặc thay mặt cho chủ sở hữu tài nguyên (resource owner) bằng cách điều phối một tương tác phê duyệt giữa chủ sở hữu tài nguyên và dịch vụ HTTP, hoặc bằng cách cho phép ứng dụng bên thứ ba tự mình có được quyền truy cập." Cơ chế SASL OAUTHBEARER cho phép dùng framework này trong ngữ cảnh SASL (tức là không phải HTTP); nó được định nghĩa trong [RFC 7628](https://tools.ietf.org/html/rfc7628). Hiện thực OAUTHBEARER mặc định trong Kafka tạo và xác thực các [Unsecured JSON Web Token](https://tools.ietf.org/html/rfc7515#appendix-A.5) (JWT không bảo mật) và chỉ phù hợp để dùng trong các hệ thống Kafka không phải production. Xem mục Các cân nhắc về bảo mật để biết thêm chi tiết. Các phiên bản gần đây của Apache Kafka đã bổ sung các hiện thực OAUTHBEARER sẵn sàng cho production, hỗ trợ tương tác với một identity provider (nhà cung cấp danh tính) tuân thủ chuẩn OAuth 2.0. Cả hai chế độ được mô tả dưới đây, có ghi chú ở những chỗ áp dụng.

Với hiện thực mặc định của `principal.builder.class`, principalName của OAuthBearerToken được dùng làm `Principal` đã xác thực cho việc cấu hình ACL, v.v.
#### Cấu hình Kafka Broker cho môi trường non-production (Configuring Non-production Kafka Brokers)

Hiện thực mặc định của SASL/OAUTHBEARER trong Kafka tạo và xác thực các [Unsecured JSON Web Token](https://tools.ietf.org/html/rfc7515#appendix-A.5). Dù chỉ phù hợp cho mục đích không phải production, nó cung cấp sự linh hoạt để tạo các token tùy ý trong môi trường DEV hoặc TEST.

1. Thêm một file JAAS đã chỉnh sửa phù hợp, tương tự như file dưới đây, vào thư mục cấu hình của mỗi Kafka broker; trong ví dụ này ta gọi nó là kafka_server_jaas.conf:

   ```text
   KafkaServer {
       org.apache.kafka.common.security.oauthbearer.OAuthBearerLoginModule required
       unsecuredLoginStringClaim_sub="admin";
   };
   ```

   Thuộc tính `unsecuredLoginStringClaim_sub` trong section `KafkaServer` được broker dùng khi nó khởi tạo kết nối tới các broker khác. Trong ví dụ này, _admin_ sẽ xuất hiện trong claim subject (`sub`) và sẽ là user cho giao tiếp giữa các broker.

Sau đây là các tùy chọn JAAS module được hỗ trợ ở phía broker để xác thực [Unsecured JSON Web Token](https://tools.ietf.org/html/rfc7515#appendix-A.5):   
<table>  
<tr>  
<th>

Tùy chọn JAAS Module để xác thực Unsecured Token
</th>  
<th>

Mô tả
</th> </tr>  
<tr>  
<td>

`unsecuredValidatorPrincipalClaimName="value"`
</td>  
<td>

Đặt thành một giá trị không rỗng nếu bạn muốn kiểm tra sự tồn tại của một claim `String` cụ thể chứa tên principal; mặc định là kiểm tra sự tồn tại của claim '`sub`'.
</td> </tr>  
<tr>  
<td>

`unsecuredValidatorScopeClaimName="value"`
</td>  
<td>

Đặt thành một tên claim tùy chỉnh nếu bạn muốn tên của claim `String` hoặc `String List` chứa scope của token là một tên khác với '`scope`'.
</td> </tr>  
<tr>  
<td>

`unsecuredValidatorRequiredScope="value"`
</td>  
<td>

Đặt thành một danh sách các giá trị scope phân tách bằng dấu cách nếu bạn muốn kiểm tra claim `String/String List` chứa scope của token để đảm bảo nó chứa một số giá trị nhất định.
</td> </tr>  
<tr>  
<td>

`unsecuredValidatorAllowableClockSkewMs="value"`
</td>  
<td>

Đặt thành một số nguyên dương nếu bạn muốn cho phép độ lệch đồng hồ (clock skew) tối đa một số mili giây dương nhất định (mặc định là 0).
</td> </tr> </table>

2. Truyền vị trí file cấu hình JAAS làm tham số JVM cho mỗi Kafka broker:

   ```text
   -Djava.security.auth.login.config=/etc/kafka/kafka_server_jaas.conf
   ```

3. Cấu hình port SASL và các cơ chế SASL trong server.properties như mô tả ở đây. Ví dụ:

   ```java-properties
   listeners=SASL_SSL://host.name:port (or SASL_PLAINTEXT if non-production)
   security.inter.broker.protocol=SASL_SSL (or SASL_PLAINTEXT if non-production)
   sasl.mechanism.inter.broker.protocol=OAUTHBEARER
   sasl.enabled.mechanisms=OAUTHBEARER
   ```

#### Cấu hình Kafka Broker cho môi trường production (Configuring Production Kafka Brokers)

1. Thêm một file JAAS đã chỉnh sửa phù hợp, tương tự như file dưới đây, vào thư mục cấu hình của mỗi Kafka broker; trong ví dụ này ta gọi nó là kafka_server_jaas.conf:

   ```text
   KafkaServer {
       org.apache.kafka.common.security.oauthbearer.OAuthBearerLoginModule required ;
   };
   ```

2. Truyền vị trí file cấu hình JAAS làm tham số JVM cho mỗi Kafka broker:

   ```text
   -Djava.security.auth.login.config=/etc/kafka/kafka_server_jaas.conf
   ```

3. Cấu hình port SASL và các cơ chế SASL trong server.properties như mô tả ở đây. Ví dụ:

   ```java-properties
   listeners=SASL_SSL://host.name:port
   security.inter.broker.protocol=SASL_SSL
   sasl.mechanism.inter.broker.protocol=OAUTHBEARER
   sasl.enabled.mechanisms=OAUTHBEARER
   listener.name.<listener name>.oauthbearer.sasl.server.callback.handler.class=org.apache.kafka.common.security.oauthbearer.OAuthBearerValidatorCallbackHandler
   listener.name.<listener name>.oauthbearer.sasl.oauthbearer.jwks.endpoint.url=https://example.com/oauth2/v1/keys
   listener.name.<listener name>.oauthbearer.sasl.oauthbearer.expected.audience=my-kafka-cluster
   listener.name.<listener name>.oauthbearer.sasl.oauthbearer.expected.issuer=https://example.com
   ```

   Khi `sasl.oauthbearer.jwks.endpoint.url` được đặt, broker sẽ thất bại khi khởi động trừ khi `sasl.oauthbearer.expected.audience` và `sasl.oauthbearer.expected.issuer` cũng được đặt. Để chấp nhận token mà không xác minh claim `aud` hoặc `iss`, hãy đặt `sasl.oauthbearer.allow.unverified.audience` hoặc `sasl.oauthbearer.allow.unverified.issuer` thành `true`. Cách này không an toàn và rất không được khuyến khích.

Cấu hình broker cho OAUTHBEARER bao gồm:
   * sasl.oauthbearer.allow.unverified.audience
   * sasl.oauthbearer.allow.unverified.issuer
   * sasl.oauthbearer.clock.skew.seconds
   * sasl.oauthbearer.expected.audience
   * sasl.oauthbearer.expected.issuer
   * sasl.oauthbearer.jwks.endpoint.refresh.ms
   * sasl.oauthbearer.jwks.endpoint.retry.backoff.max.ms
   * sasl.oauthbearer.jwks.endpoint.retry.backoff.ms
   * sasl.oauthbearer.jwks.endpoint.url
   * sasl.oauthbearer.scope.claim.name
   * sasl.oauthbearer.sub.claim.name
#### Cấu hình Kafka Client cho môi trường non-production (Configuring Non-production Kafka Clients)

Để cấu hình xác thực SASL trên client:
1. Cấu hình thuộc tính cấu hình JAAS cho mỗi client trong producer.properties hoặc consumer.properties. Login module mô tả cách các client như producer và consumer có thể kết nối tới Kafka Broker. Sau đây là ví dụ cấu hình cho một client với cơ chế OAUTHBEARER:

   ```java-properties
   sasl.jaas.config=org.apache.kafka.common.security.oauthbearer.OAuthBearerLoginModule required \
       unsecuredLoginStringClaim_sub="alice";
   ```

   Tùy chọn `unsecuredLoginStringClaim_sub` được client dùng để cấu hình claim subject (`sub`), thứ quyết định user cho kết nối client. Trong ví dụ này, client kết nối tới broker với tư cách user _alice_. Các client khác nhau trong một JVM có thể kết nối dưới các user khác nhau bằng cách chỉ định các claim subject (`sub`) khác nhau trong `sasl.jaas.config`.

Hiện thực mặc định của SASL/OAUTHBEARER trong Kafka tạo và xác thực các [Unsecured JSON Web Token](https://tools.ietf.org/html/rfc7515#appendix-A.5). Dù chỉ phù hợp cho mục đích không phải production, nó cung cấp sự linh hoạt để tạo các token tùy ý trong môi trường DEV hoặc TEST.

Sau đây là các tùy chọn JAAS module được hỗ trợ ở phía client (và ở phía broker nếu OAUTHBEARER là giao thức giữa các broker):   
<table>  
<tr>  
<th>

Tùy chọn JAAS Module để tạo Unsecured Token
</th>  
<th>

Mô tả
</th> </tr>  
<tr>  
<td>

`unsecuredLoginStringClaim_<claimname>="value"`
</td>  
<td>

Tạo một claim `String` với tên và giá trị cho trước. Có thể chỉ định bất kỳ tên claim hợp lệ nào ngoại trừ '`iat`' và '`exp`' (các claim này được tạo tự động).
</td> </tr>  
<tr>  
<td>

`unsecuredLoginNumberClaim_<claimname>="value"`
</td>  
<td>

Tạo một claim `Number` với tên và giá trị cho trước. Có thể chỉ định bất kỳ tên claim hợp lệ nào ngoại trừ '`iat`' và '`exp`' (các claim này được tạo tự động).
</td> </tr>  
<tr>  
<td>

`unsecuredLoginListClaim_<claimname>="value"`
</td>  
<td>

Tạo một claim `String List` với tên cho trước và các giá trị được phân tách từ giá trị cho trước, trong đó ký tự đầu tiên được dùng làm ký tự phân cách. Ví dụ: `unsecuredLoginListClaim_fubar="|value1|value2"`. Có thể chỉ định bất kỳ tên claim hợp lệ nào ngoại trừ '`iat`' và '`exp`' (các claim này được tạo tự động).
</td> </tr>  
<tr>  
<td>

`unsecuredLoginExtension_<extensionname>="value"`
</td>  
<td>

Tạo một extension `String` với tên và giá trị cho trước. Ví dụ: `unsecuredLoginExtension_traceId="123"`. Tên extension hợp lệ là bất kỳ chuỗi ký tự chữ cái thường hoặc hoa nào. Ngoài ra, tên extension "auth" được dành riêng. Giá trị extension hợp lệ là bất kỳ tổ hợp ký tự nào có mã ASCII từ 1-127. </tr>  
<tr>  
<td>

`unsecuredLoginPrincipalClaimName`
</td>  
<td>

Đặt thành một tên claim tùy chỉnh nếu bạn muốn tên của claim `String` chứa tên principal là một tên khác với '`sub`'.
</td> </tr>
<tr>  
<td>

`unsecuredLoginLifetimeSeconds`
</td>  
<td>

Đặt thành một số nguyên nếu muốn thời gian hết hạn của token khác với giá trị mặc định 3600 giây (tức 1 giờ). Claim '`exp`' sẽ được đặt để phản ánh thời điểm hết hạn.
</td> </tr>  
<tr>  
<td>

`unsecuredLoginScopeClaimName`
</td>  
<td>

Đặt thành một tên claim tùy chỉnh nếu bạn muốn tên của claim `String` hoặc `String List` chứa scope của token là một tên khác với '`scope`'.
</td> </tr> </table>

Ngoài ra, cấu hình JAAS cho client cũng có thể được chỉ định làm tham số JVM, tương tự như broker như mô tả ở đây. Client dùng section đăng nhập tên `KafkaClient`. Tùy chọn này chỉ cho phép một user cho mọi kết nối client từ một JVM.

2. Cấu hình các thuộc tính sau trong producer.properties hoặc consumer.properties:

   ```java-properties
   security.protocol=SASL_SSL (or SASL_PLAINTEXT if non-production)
   sasl.mechanism=OAUTHBEARER
   ```

3. Hiện thực mặc định của SASL/OAUTHBEARER phụ thuộc vào thư viện jackson-databind. Vì đây là một dependency tùy chọn, người dùng phải tự cấu hình nó làm dependency thông qua công cụ build của mình.
#### Cấu hình Kafka Client cho môi trường production (Configuring Production Kafka Clients)

Để cấu hình xác thực SASL trên client:
1. Cấu hình thuộc tính cấu hình JAAS cho mỗi client trong producer.properties hoặc consumer.properties. Login module mô tả cách các client như producer và consumer có thể kết nối tới Kafka Broker. Sau đây là ví dụ cấu hình cho một client với cơ chế OAUTHBEARER:

   ```java-properties
   sasl.jaas.config=org.apache.kafka.common.security.oauthbearer.OAuthBearerLoginModule required ;
   ```

Ngoài ra, cấu hình JAAS cho client cũng có thể được chỉ định làm tham số JVM, tương tự như broker như mô tả ở đây. Client dùng section đăng nhập tên `KafkaClient`. Tùy chọn này chỉ cho phép một user cho mọi kết nối client từ một JVM.

2. Cấu hình các thuộc tính sau trong producer.properties hoặc consumer.properties. Thuộc tính `sasl.oauthbearer.jwt.retriever.class` mặc định là `DefaultJwtRetriever`, lớp này tự động ủy quyền (delegate) cho `ClientCredentialsJwtRetriever` với các URL token endpoint HTTP/HTTPS và cho `FileJwtRetriever` với các URL `file://`. Trong hầu hết trường hợp, không cần đặt tường minh thuộc tính này.

Ví dụ, nếu dùng grant type (kiểu cấp quyền) OAuth `client_credentials` với một client secret để giao tiếp với OAuth identity provider, cấu hình có thể trông như sau:

   ```java-properties
   security.protocol=SASL_SSL
   sasl.mechanism=OAUTHBEARER
   sasl.oauthbearer.client.credentials.client.id=jdoe
   sasl.oauthbearer.client.credentials.client.secret=$3cr3+
   sasl.oauthbearer.scope=my-application-scope
   sasl.oauthbearer.token.endpoint.url=https://example.com/oauth2/v1/token
   ```

Ngoài ra, grant type `client_credentials` cũng hỗ trợ xác thực bằng client assertion như định nghĩa trong [RFC 7523](https://tools.ietf.org/html/rfc7523). Thay vì gửi client secret, client xác thực bằng cách xuất trình một JWT assertion đã ký cho OAuth identity provider. Cách này tăng cường bảo mật vì khóa bí mật không bao giờ rời khỏi client và các assertion có thời gian sống ngắn. Xem [KIP-1258](https://cwiki.apache.org/confluence/display/KAFKA/KIP-1258) để biết chi tiết.

Khi dùng client assertion với các JWT được sinh động (khuyến nghị), cấu hình có thể trông như sau:

   ```java-properties
   security.protocol=SASL_SSL
   sasl.mechanism=OAUTHBEARER
   sasl.oauthbearer.token.endpoint.url=https://example.com/oauth2/v1/token
   sasl.oauthbearer.assertion.private.key.file=/path/to/private-key.pem
   sasl.oauthbearer.assertion.algorithm=RS256
   sasl.oauthbearer.assertion.claim.iss=my-kafka-client
   sasl.oauthbearer.assertion.claim.sub=my-service-account
   sasl.oauthbearer.assertion.claim.aud=https://example.com
   sasl.oauthbearer.assertion.claim.exp.seconds=300
   sasl.oauthbearer.assertion.claim.jti.include=true
   sasl.oauthbearer.scope=my-application-scope
   ```

Ngoài ra, có thể đọc một JWT assertion được sinh sẵn từ file. Điều này hữu ích khi assertion được sinh bởi một tiến trình bên ngoài hoặc một trình quản lý bí mật (secrets manager):

   ```java-properties
   security.protocol=SASL_SSL
   sasl.mechanism=OAUTHBEARER
   sasl.oauthbearer.token.endpoint.url=https://example.com/oauth2/v1/token
   sasl.oauthbearer.assertion.file=/path/to/assertion.jwt
   sasl.oauthbearer.scope=my-application-scope
   ```

Với các assertion được sinh động, có thể cung cấp thêm các claim tĩnh qua một file template JSON bằng `sasl.oauthbearer.assertion.template.file`. Template hỗ trợ các section `header` và `payload`, giá trị của chúng sẽ được gộp vào JWT được sinh ra:

   ```json
   {
     "header": {
       "kid": "my-key-id"
     },
     "payload": {
       "iss": "my-kafka-client",
       "sub": "my-service-account",
       "aud": "https://example.com"
     }
   }
   ```

Khi có mặt cả cấu hình client assertion lẫn client secret, `ClientCredentialsJwtRetriever` dùng thứ tự ưu tiên ba tầng:

1. **Assertion dạng file** (`sasl.oauthbearer.assertion.file`) — ưu tiên cao nhất
2. **Assertion được sinh cục bộ** (`sasl.oauthbearer.assertion.claim.iss` cùng khóa bí mật) — ưu tiên thứ hai
3. **Client secret** (`sasl.oauthbearer.client.credentials.client.secret`) — phương án dự phòng

Việc lựa chọn này được thực hiện tại thời điểm cấu hình. Một khi phương thức đã được chọn, nó được giữ nguyên suốt vòng đời của client; các lỗi lúc chạy không khiến client chuyển sang phương thức thay thế.

Hoặc, nếu dùng grant type OAuth `urn:ietf:params:oauth:grant-type:jwt-bearer` để giao tiếp với OAuth identity provider, phải cấu hình tường minh `JwtBearerJwtRetriever` vì retriever mặc định ủy quyền cho `ClientCredentialsJwtRetriever`:

   ```java-properties
   security.protocol=SASL_SSL
   sasl.mechanism=OAUTHBEARER
   sasl.oauthbearer.jwt.retriever.class=org.apache.kafka.common.security.oauthbearer.JwtBearerJwtRetriever
   sasl.oauthbearer.assertion.private.key.file=/path/to/private.key
   sasl.oauthbearer.assertion.algorithm=RS256
   sasl.oauthbearer.assertion.claim.exp.seconds=600
   sasl.oauthbearer.assertion.template.file=/path/to/template.json
   sasl.oauthbearer.scope=my-application-scope
   sasl.oauthbearer.token.endpoint.url=https://example.com/oauth2/v1/token
   ```

Cấu hình client cho OAUTHBEARER bao gồm:
   * sasl.oauthbearer.assertion.algorithm
   * sasl.oauthbearer.assertion.claim.aud
   * sasl.oauthbearer.assertion.claim.exp.seconds
   * sasl.oauthbearer.assertion.claim.iss
   * sasl.oauthbearer.assertion.claim.jti.include
   * sasl.oauthbearer.assertion.claim.nbf.seconds
   * sasl.oauthbearer.assertion.claim.sub
   * sasl.oauthbearer.assertion.file
   * sasl.oauthbearer.assertion.private.key.file
   * sasl.oauthbearer.assertion.private.key.passphrase
   * sasl.oauthbearer.assertion.template.file
   * sasl.oauthbearer.client.credentials.client.id
   * sasl.oauthbearer.client.credentials.client.secret
   * sasl.oauthbearer.header.urlencode
   * sasl.oauthbearer.jwt.retriever.class
   * sasl.oauthbearer.jwt.validator.class
   * sasl.oauthbearer.scope
   * sasl.oauthbearer.token.endpoint.url
3. Hiện thực mặc định của SASL/OAUTHBEARER phụ thuộc vào thư viện jackson-databind. Vì đây là một dependency tùy chọn, người dùng phải tự cấu hình nó làm dependency thông qua công cụ build của mình.
#### Làm mới token cho SASL/OAUTHBEARER (Token Refresh for SASL/OAUTHBEARER)

Kafka định kỳ làm mới (refresh) mọi token trước khi nó hết hạn để client có thể tiếp tục tạo kết nối tới broker. Các tham số ảnh hưởng đến cách thuật toán làm mới hoạt động được chỉ định trong cấu hình producer/consumer/broker như sau. Xem tài liệu về các thuộc tính này ở chỗ khác để biết chi tiết. Các giá trị mặc định thường hợp lý, khi đó không cần đặt tường minh các tham số cấu hình này.   
<table>  
<tr>  
<th>

Thuộc tính cấu hình Producer/Consumer/Broker
</th> </tr>  
<tr>  
<td>

`sasl.login.refresh.window.factor`
</td> </tr>  
<tr>  
<td>

`sasl.login.refresh.window.jitter`
</td> </tr>  
<tr>  
<td>

`sasl.login.refresh.min.period.seconds`
</td> </tr>  
<tr>  
<td>

`sasl.login.refresh.min.buffer.seconds`
</td> </tr> </table>
#### Dùng SASL/OAUTHBEARER an toàn/trong production (Secure/Production Use of SASL/OAUTHBEARER)

Kafka cung cấp sẵn các hiện thực JWT retriever cho production: `ClientCredentialsJwtRetriever` cho grant type `client_credentials` (hỗ trợ cả xác thực bằng client secret lẫn client assertion) và `JwtBearerJwtRetriever` cho grant type `jwt-bearer`. Có thể cấu hình chúng qua `sasl.oauthbearer.jwt.retriever.class` như minh họa trong các ví dụ trên. Ngoài ra, các trường hợp dùng production có thể cung cấp một hiện thực tùy chỉnh của `org.apache.kafka.common.security.auth.AuthenticateCallbackHandler` có thể xử lý một instance của `org.apache.kafka.common.security.oauthbearer.OAuthBearerTokenCallback`, và khai báo nó qua tùy chọn cấu hình `sasl.login.callback.handler.class` đối với client không phải broker, hoặc qua tùy chọn cấu hình `listener.name.sasl_ssl.oauthbearer.sasl.login.callback.handler.class` đối với broker (khi SASL/OAUTHBEARER là giao thức giữa các broker).

Các trường hợp dùng production cũng sẽ cần viết một hiện thực của `org.apache.kafka.common.security.auth.AuthenticateCallbackHandler` có thể xử lý một instance của `org.apache.kafka.common.security.oauthbearer.OAuthBearerValidatorCallback` và khai báo nó qua tùy chọn cấu hình broker `listener.name.sasl_ssl.oauthbearer.sasl.server.callback.handler.class`.
#### Các cân nhắc về bảo mật cho SASL/OAUTHBEARER (Security Considerations for SASL/OAUTHBEARER)

* Hiện thực mặc định của SASL/OAUTHBEARER trong Kafka tạo và xác thực các [Unsecured JSON Web Token](https://tools.ietf.org/html/rfc7515#appendix-A.5). Điều này chỉ phù hợp cho mục đích không phải production.
* Trong môi trường production, OAUTHBEARER chỉ nên được dùng với mã hóa TLS để ngăn chặn việc nghe lén token.
* Hiện thực SASL/OAUTHBEARER không bảo mật mặc định có thể được thay thế (và bắt buộc phải thay thế trong môi trường production) bằng các callback handler tùy chỉnh cho login và SASL Server, hoặc bằng các hiện thực JWT retriever có sẵn như mô tả ở trên.
* Khi dùng xác thực bằng client assertion, khóa bí mật không bao giờ rời khỏi client và không được truyền qua mạng, khác với client secret. Hãy dùng thời gian hết hạn assertion ngắn (ví dụ 300 giây qua `sasl.oauthbearer.assertion.claim.exp.seconds`) và bật việc đưa JTI vào (`sasl.oauthbearer.assertion.claim.jti.include=true`) để chống lại tấn công phát lại (replay attack).
* Để biết thêm chi tiết về các cân nhắc bảo mật của OAuth 2 nói chung, xem [RFC 6749, Section 10](https://tools.ietf.org/html/rfc6749#section-10).
### Bật nhiều cơ chế SASL trên một broker (Enabling multiple SASL mechanisms in a broker)

1. Chỉ định cấu hình cho login module của tất cả các cơ chế được bật trong section `KafkaServer` của file cấu hình JAAS. Ví dụ:

   ```text
   KafkaServer {
       com.sun.security.auth.module.Krb5LoginModule required
       useKeyTab=true
       storeKey=true
       keyTab="/etc/security/keytabs/kafka_server.keytab"
       principal="kafka/kafka1.hostname.com@EXAMPLE.COM";

       org.apache.kafka.common.security.plain.PlainLoginModule required
       username="admin"
       password="admin-secret"
       user_admin="admin-secret"
       user_alice="alice-secret";
   };
   ```

2. Bật các cơ chế SASL trong server.properties:

   ```java-properties
   sasl.enabled.mechanisms=GSSAPI,PLAIN,SCRAM-SHA-256,SCRAM-SHA-512,OAUTHBEARER
   ```

3. Chỉ định giao thức bảo mật SASL và cơ chế cho giao tiếp giữa các broker trong server.properties nếu cần:

   ```java-properties
   security.inter.broker.protocol=SASL_PLAINTEXT (or SASL_SSL)
   sasl.mechanism.inter.broker.protocol=GSSAPI (or one of the other enabled mechanisms)
   ```

4. Làm theo các bước riêng cho từng cơ chế trong GSSAPI (Kerberos), PLAIN, SCRAM, và OAUTHBEARER non-production/production để cấu hình SASL cho các cơ chế được bật.
### Thay đổi cơ chế SASL trong một cluster đang chạy (Modifying SASL mechanism in a Running Cluster)

Có thể thay đổi cơ chế SASL trong một cluster đang chạy theo trình tự sau:

1. Bật cơ chế SASL mới bằng cách thêm cơ chế đó vào `sasl.enabled.mechanisms` trong server.properties của mỗi broker. Cập nhật file cấu hình JAAS để bao gồm cả hai cơ chế như mô tả ở đây. Khởi động lại (bounce) lần lượt các node trong cluster.
2. Khởi động lại các client dùng cơ chế mới.
3. Để đổi cơ chế cho giao tiếp giữa các broker (nếu cần), đặt `sasl.mechanism.inter.broker.protocol` trong server.properties thành cơ chế mới và khởi động lại lần lượt cluster một lần nữa.
4. Để gỡ cơ chế cũ (nếu cần), xóa cơ chế cũ khỏi `sasl.enabled.mechanisms` trong server.properties và xóa các mục của cơ chế cũ khỏi file cấu hình JAAS. Khởi động lại lần lượt cluster một lần nữa.
### Xác thực bằng Delegation Token (Authentication using Delegation Tokens)

Xác thực dựa trên delegation token (token ủy quyền) là một cơ chế xác thực gọn nhẹ để bổ sung cho các phương thức SASL/SSL hiện có. Delegation token là bí mật dùng chung (shared secret) giữa kafka broker và client. Delegation token sẽ giúp các framework xử lý phân phối khối lượng công việc tới các worker sẵn có trong một môi trường bảo mật, mà không tốn thêm chi phí phân phối Kerberos TGT/keytab hoặc keystore khi dùng SSL hai chiều. Xem [KIP-48](https://cwiki.apache.org/confluence/x/tfmnAw) để biết thêm chi tiết.

Với hiện thực mặc định của `principal.builder.class`, chủ sở hữu (owner) của delegation token được dùng làm `Principal` đã xác thực cho việc cấu hình ACL, v.v.

Các bước điển hình khi dùng delegation token là:

1. User xác thực với Kafka cluster qua SASL hoặc SSL, và lấy một delegation token. Có thể làm việc này bằng Admin API hoặc dùng script `kafka-delegation-tokens.sh`.
2. User truyền delegation token một cách an toàn tới các Kafka client để xác thực với Kafka cluster.
3. Chủ sở hữu/người gia hạn (owner/renewer) token có thể gia hạn/làm hết hạn delegation token.
#### Quản lý token (Token Management)

Một secret (khóa bí mật) được dùng để sinh và xác minh delegation token. Secret này được cung cấp qua tùy chọn cấu hình `delegation.token.secret.key`. Phải cấu hình cùng một secret key trên tất cả broker. Các controller cũng phải được cấu hình secret bằng cùng tùy chọn cấu hình đó. Nếu secret không được đặt hoặc đặt thành chuỗi rỗng, việc xác thực bằng delegation token và các thao tác API sẽ thất bại.

Chi tiết token được lưu cùng với các metadata khác trên các node controller, và delegation token phù hợp để dùng khi các controller nằm trong mạng riêng hoặc khi mọi giao tiếp giữa broker và controller đều được mã hóa. Hiện tại, secret này được lưu dạng văn bản thuần (plain text) trong file cấu hình server.properties. Chúng tôi dự định cho phép cấu hình những điều này trong một bản phát hành Kafka tương lai.

Một token có thời gian sống hiện tại (current life) và thời gian sống tối đa có thể gia hạn (maximum renewable life). Mặc định, token phải được gia hạn mỗi 24 giờ một lần, tối đa trong 7 ngày. Có thể cấu hình các giá trị này bằng các tùy chọn cấu hình `delegation.token.expiry.time.ms` và `delegation.token.max.lifetime.ms`.

Token cũng có thể bị hủy một cách tường minh. Nếu một token không được gia hạn trước thời điểm hết hạn của nó, hoặc nếu token đã vượt quá thời gian sống tối đa, nó sẽ bị xóa khỏi bộ đệm (cache) của tất cả broker.

#### Tạo Delegation Token (Creating Delegation Tokens)

Có thể tạo token bằng Admin API hoặc dùng script `kafka-delegation-tokens.sh`. Các request delegation token (create/renew/expire/describe) chỉ nên được gửi trên các kênh đã xác thực bằng SASL hoặc SSL. Không thể yêu cầu token nếu lần xác thực ban đầu được thực hiện qua delegation token. User có thể tạo token cho chính mình hoặc cho người khác bằng cách chỉ định tham số `--owner-principal`. Owner/renewer có thể gia hạn hoặc làm hết hạn token. Owner/renewer luôn có thể describe (xem chi tiết) token của chính mình. Để describe các token khác, cần thêm quyền DESCRIBE_TOKEN trên resource User đại diện cho chủ sở hữu của token. Các ví dụ dùng script `kafka-delegation-tokens.sh` được đưa ra dưới đây.

Tạo một delegation token:

```bash
$ bin/kafka-delegation-tokens.sh --bootstrap-server localhost:9092 --create \
    --max-life-time-period -1 --command-config client.properties \
    --renewer-principal User:user1
```

Tạo một delegation token cho một chủ sở hữu khác:

```bash
$ bin/kafka-delegation-tokens.sh --bootstrap-server localhost:9092 --create \
    --max-life-time-period -1 --command-config client.properties \
    --renewer-principal User:user1 --owner-principal User:owner1
```

Gia hạn một delegation token:

```bash
$ bin/kafka-delegation-tokens.sh --bootstrap-server localhost:9092 --renew \
    --renew-time-period -1 --command-config client.properties --hmac ABCDEFGHIJK
```

Làm hết hạn một delegation token:

```bash
$ bin/kafka-delegation-tokens.sh --bootstrap-server localhost:9092 --expire \
    --expiry-time-period -1 --command-config client.properties --hmac ABCDEFGHIJK
```

Có thể xem chi tiết các token hiện có bằng tùy chọn --describe:

```bash
$ bin/kafka-delegation-tokens.sh --bootstrap-server localhost:9092 --describe \
    --command-config client.properties --owner-principal User:user1
```

#### Xác thực bằng token (Token Authentication)

Xác thực bằng delegation token dựa trên (piggyback) cơ chế xác thực SASL/SCRAM hiện tại. Ta phải bật cơ chế SASL/SCRAM trên Kafka cluster như mô tả ở đây.

Cấu hình Kafka Client:

1. Cấu hình thuộc tính cấu hình JAAS cho mỗi client trong producer.properties hoặc consumer.properties. Login module mô tả cách các client như producer và consumer có thể kết nối tới Kafka Broker. Sau đây là ví dụ cấu hình cho một client dùng xác thực bằng token:

   ```java-properties
   sasl.jaas.config=org.apache.kafka.common.security.scram.ScramLoginModule required \
       username="tokenID123" \
       password="lAYYSFmLs4bTjf+lTZ1LCHR/ZZFNA==" \
       tokenauth="true";
   ```

   Các tùy chọn `username` và `password` được client dùng để cấu hình token id và token HMAC. Còn tùy chọn `tokenauth` được dùng để báo cho server biết về việc xác thực bằng token. Trong ví dụ này, client kết nối tới broker bằng token id: _tokenID123_. Các client khác nhau trong một JVM có thể kết nối bằng các token khác nhau bằng cách chỉ định chi tiết token khác nhau trong `sasl.jaas.config`.

Ngoài ra, cấu hình JAAS cho client cũng có thể được chỉ định làm tham số JVM, tương tự như broker như mô tả ở đây. Client dùng section đăng nhập tên `KafkaClient`. Tùy chọn này chỉ cho phép một user cho mọi kết nối client từ một JVM.

#### Quy trình xoay vòng secret thủ công (Procedure to manually rotate the secret):

Cần triển khai lại (re-deployment) khi secret cần được xoay vòng (rotate). Trong quá trình này, các client đã kết nối sẽ tiếp tục hoạt động. Nhưng mọi request kết nối mới và các request renew/expire với token cũ có thể thất bại. Các bước như sau.

1. Làm hết hạn tất cả token hiện có.
2. Xoay vòng secret bằng rolling upgrade (nâng cấp lần lượt), và
3. Sinh các token mới

Chúng tôi dự định tự động hóa việc này trong một bản phát hành Kafka tương lai.

---

Trang trước: [Mã hóa và xác thực bằng SSL](03-encryption-and-authentication-using-ssl.md) · Trang tiếp theo: [Phân quyền và ACL](05-authorization-and-acls.md)

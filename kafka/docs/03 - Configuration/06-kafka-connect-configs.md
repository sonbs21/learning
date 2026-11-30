# Cấu hình Kafka Connect (Kafka Connect Configs)

> Tài liệu tham khảo cấu hình Kafka Connect.
>
> Nguồn: <https://kafka.apache.org/44/configuration/kafka-connect-configs/> (Apache Kafka 4.4, Apache License 2.0)

> **Ghi chú của người dịch:** Ba bảng dưới được chuyển từ các bảng sinh tự động [connect_config.html](https://kafka.apache.org/44/generated/connect_config.html), [source_connector_config.html](https://kafka.apache.org/44/generated/source_connector_config.html) và [sink_connector_config.html](https://kafka.apache.org/44/generated/sink_connector_config.html), giữ nguyên thứ tự gốc (sắp theo mức quan trọng `high` → `medium` → `low`, rồi theo tên). Tên cấu hình, giá trị và tên class giữ nguyên. Ô "Mặc định" để trống nghĩa là cấu hình này không có giá trị mặc định và bắt buộc phải đặt. Các cấu hình có mô tả giống hệt bên producer/consumer dùng chung bản dịch với trang [Cấu hình Producer](04-producer-configs.md) và [Cấu hình Consumer](05-consumer-configs.md).

## Cấu hình framework Kafka Connect

Dưới đây là các cấu hình của framework Kafka Connect.

### `bootstrap.servers`

Danh sách các cặp host/port dùng để thiết lập kết nối ban đầu tới Kafka cluster. Client dùng danh sách này để khởi động (bootstrap) và khám phá toàn bộ tập Kafka broker. Thứ tự các server trong danh sách không quan trọng, nhưng chúng tôi khuyên nên đưa vào nhiều hơn một server để đảm bảo khả năng chống chịu khi có server bị down. Danh sách này không cần chứa toàn bộ các broker, vì Kafka client tự động quản lý và cập nhật kết nối tới cluster một cách hiệu quả. Danh sách phải có dạng `host1:port1,host2:port2,...`.

| | |
|---|---|
| Kiểu | `list` |
| Mặc định | |
| Giá trị hợp lệ | |
| Mức quan trọng | `high` |

### `config.storage.topic`

Tên Kafka topic nơi lưu cấu hình của các connector.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | |
| Giá trị hợp lệ | |
| Mức quan trọng | `high` |

### `group.id`

Chuỗi duy nhất định danh nhóm Connect cluster mà worker này thuộc về.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | |
| Giá trị hợp lệ | |
| Mức quan trọng | `high` |

### `key.converter`

Class converter dùng để chuyển đổi giữa định dạng của Kafka Connect và dạng serialize được ghi vào Kafka. Nó điều khiển định dạng của key trong các message được ghi vào hoặc đọc từ Kafka; và vì độc lập với connector, nó cho phép mọi connector làm việc với mọi định dạng serialization. Ví dụ các định dạng phổ biến gồm JSON và Avro.

| | |
|---|---|
| Kiểu | `class` |
| Mặc định | |
| Giá trị hợp lệ | |
| Mức quan trọng | `high` |

### `offset.storage.topic`

Tên Kafka topic nơi lưu offset của các source connector.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | |
| Giá trị hợp lệ | |
| Mức quan trọng | `high` |

### `status.storage.topic`

Tên Kafka topic nơi lưu trạng thái của connector và task.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | |
| Giá trị hợp lệ | |
| Mức quan trọng | `high` |

### `value.converter`

Class converter dùng để chuyển đổi giữa định dạng của Kafka Connect và dạng serialize được ghi vào Kafka. Nó điều khiển định dạng của value trong các message được ghi vào hoặc đọc từ Kafka; và vì độc lập với connector, nó cho phép mọi connector làm việc với mọi định dạng serialization. Ví dụ các định dạng phổ biến gồm JSON và Avro.

| | |
|---|---|
| Kiểu | `class` |
| Mặc định | |
| Giá trị hợp lệ | |
| Mức quan trọng | `high` |

### `exactly.once.source.support`

Có bật hỗ trợ exactly-once cho các source connector trong cluster hay không, bằng cách dùng transaction để ghi source record cùng source offset của chúng, và bằng cách chủ động chặn (fence out) các thế hệ task cũ trước khi khởi động thế hệ mới.

Để bật hỗ trợ exactly-once cho source trên một cluster mới, đặt thuộc tính này là 'enabled'. Để bật trên một cluster đang có, trước tiên đặt là 'preparing' trên mọi worker trong cluster, sau đó đặt là 'enabled'. Có thể dùng rolling upgrade cho cả hai lần thay đổi. Để biết thêm về tính năng này, xem [tài liệu hỗ trợ exactly-once cho source](https://kafka.apache.org/documentation.html#connect_exactlyoncesource).

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `disabled` |
| Giá trị hợp lệ | `(case insensitive) [DISABLED, ENABLED, PREPARING]` |
| Mức quan trọng | `high` |

### `heartbeat.interval.ms`

Khoảng thời gian dự kiến giữa các lần gửi heartbeat tới group coordinator khi dùng cơ chế quản lý group của Kafka. Heartbeat được dùng để đảm bảo phiên (session) của worker luôn hoạt động và để hỗ trợ việc rebalance khi có thành viên mới tham gia hoặc rời group. Giá trị phải nhỏ hơn `session.timeout.ms`, và thường không nên cao hơn 1/3 giá trị đó. Có thể điều chỉnh thấp hơn nữa để kiểm soát thời gian dự kiến cho các lần rebalance thông thường.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `3000 (3 seconds)` |
| Giá trị hợp lệ | |
| Mức quan trọng | `high` |

### `rebalance.timeout.ms`

Thời gian tối đa cho phép mỗi worker tham gia group sau khi một lần rebalance bắt đầu. Về cơ bản, đây là giới hạn thời gian cần để mọi task flush dữ liệu đang chờ và commit offset. Nếu vượt quá timeout, worker sẽ bị loại khỏi group, gây lỗi commit offset. `connections.max.idle.ms` nên được đặt lớn hơn hoặc bằng timeout này để tránh đóng kết nối tới group coordinator trong lúc đang rebalance.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `60000 (1 minute)` |
| Giá trị hợp lệ | |
| Mức quan trọng | `high` |

### `sasl.oauthbearer.expected.audience`

Thiết lập (phân tách bằng dấu phẩy) để broker dùng nhằm xác minh rằng JWT được cấp cho một trong các audience mong đợi. JWT sẽ được kiểm tra claim OAuth chuẩn "aud", và broker sẽ so khớp (các) giá trị trong claim "aud" của JWT xem có trùng khớp chính xác không. Nếu không khớp, broker sẽ từ chối JWT và xác thực thất bại. Bắt buộc nếu đặt sasl.oauthbearer.jwks.endpoint.url, có thể bỏ qua bằng sasl.oauthbearer.allow.unverified.audience.

| | |
|---|---|
| Kiểu | `list` |
| Mặc định | `""` |
| Giá trị hợp lệ | |
| Mức quan trọng | `high` |

### `sasl.oauthbearer.expected.issuer`

Thiết lập để broker dùng nhằm xác minh rằng JWT được tạo bởi issuer mong đợi. JWT sẽ được kiểm tra claim OAuth chuẩn "iss", và broker sẽ so khớp chính xác với giá trị trong claim "iss" của JWT. Nếu không khớp, broker sẽ từ chối JWT và xác thực thất bại. Bắt buộc nếu đặt sasl.oauthbearer.jwks.endpoint.url, có thể bỏ qua bằng sasl.oauthbearer.allow.unverified.issuer.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `high` |

### `session.timeout.ms`

Timeout dùng để phát hiện worker bị lỗi. Worker gửi heartbeat định kỳ để báo cho broker biết nó vẫn còn sống. Nếu broker không nhận được heartbeat nào trước khi session timeout này hết hạn, broker sẽ loại worker khỏi group và khởi động một lần rebalance. Lưu ý rằng giá trị phải nằm trong khoảng cho phép được cấu hình ở broker qua `group.min.session.timeout.ms` và `group.max.session.timeout.ms`.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `10000 (10 seconds)` |
| Giá trị hợp lệ | |
| Mức quan trọng | `high` |

### `ssl.key.password`

Mật khẩu của private key trong file key store, hoặc của PEM key được chỉ định trong 'ssl.keystore.key'.

| | |
|---|---|
| Kiểu | `password` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `high` |

### `ssl.keystore.certificate.chain`

Chuỗi chứng chỉ (certificate chain) theo định dạng chỉ định bởi 'ssl.keystore.type'. SSL engine factory mặc định chỉ hỗ trợ định dạng PEM với danh sách chứng chỉ X.509.

| | |
|---|---|
| Kiểu | `password` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `high` |

### `ssl.keystore.key`

Private key theo định dạng chỉ định bởi 'ssl.keystore.type'. SSL engine factory mặc định chỉ hỗ trợ định dạng PEM với key PKCS#8. Nếu key được mã hoá, mật khẩu key phải được chỉ định qua 'ssl.key.password'.

| | |
|---|---|
| Kiểu | `password` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `high` |

### `ssl.keystore.location`

Vị trí file key store. Với client đây là tuỳ chọn, có thể dùng cho xác thực hai chiều (two-way authentication) của client.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `high` |

### `ssl.keystore.password`

Mật khẩu store của file key store. Với client đây là tuỳ chọn, chỉ cần khi đã cấu hình 'ssl.keystore.location'. Mật khẩu key store không được hỗ trợ với định dạng PEM.

| | |
|---|---|
| Kiểu | `password` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `high` |

### `ssl.truststore.certificates`

Các chứng chỉ tin cậy theo định dạng chỉ định bởi 'ssl.truststore.type'. SSL engine factory mặc định chỉ hỗ trợ định dạng PEM với chứng chỉ X.509.

| | |
|---|---|
| Kiểu | `password` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `high` |

### `ssl.truststore.location`

Vị trí file trust store.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `high` |

### `ssl.truststore.password`

Mật khẩu của file trust store. Nếu không đặt mật khẩu, file trust store đã cấu hình vẫn được dùng, nhưng việc kiểm tra tính toàn vẹn (integrity checking) bị tắt. Mật khẩu trust store không được hỗ trợ với định dạng PEM.

| | |
|---|---|
| Kiểu | `password` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `high` |

### `client.dns.lookup`

Điều khiển cách client dùng việc tra cứu DNS. Nếu đặt là `use_all_dns_ips`, client kết nối lần lượt tới từng địa chỉ IP được trả về cho đến khi thiết lập được kết nối thành công. Sau khi mất kết nối, IP tiếp theo sẽ được dùng. Khi đã dùng hết mọi IP một lượt, client phân giải lại (các) IP từ hostname (tuy nhiên cả JVM lẫn hệ điều hành đều cache kết quả tra cứu DNS). Nếu đặt là `resolve_canonical_bootstrap_servers_only`, mỗi địa chỉ bootstrap sẽ được phân giải thành một danh sách tên chuẩn (canonical name). Sau giai đoạn bootstrap, hành vi giống như `use_all_dns_ips`.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `use_all_dns_ips` |
| Giá trị hợp lệ | `[use_all_dns_ips, resolve_canonical_bootstrap_servers_only]` |
| Mức quan trọng | `medium` |

### `connections.max.idle.ms`

Đóng các kết nối nhàn rỗi (idle) sau số mili giây được chỉ định bởi cấu hình này.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `540000 (9 minutes)` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `connector.client.config.override.policy`

Tên class hoặc bí danh (alias) của một hiện thực `ConnectorClientConfigOverridePolicy`. Định nghĩa những cấu hình client nào connector được phép ghi đè. Chính sách mặc định là `All`, nghĩa là cấu hình connector có thể ghi đè mọi thuộc tính client. Các chính sách khác có trong framework gồm `Allowlist` để chỉ định các cấu hình được phép qua `connector.client.config.override.allowlist`, `None` để không cho connector ghi đè thuộc tính client, và `Principal` (nay đã deprecated) để chỉ cho connector ghi đè client principal.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `All` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `internal.topics.automatic.creation.enable`

Có tự động tạo các topic nội bộ mà Connect sử dụng hay không. Bao gồm các topic offset, config và status, cũng như các topic offset riêng của connector được cấu hình qua 'offsets.storage.topic' trong cấu hình source connector.

| | |
|---|---|
| Kiểu | `boolean` |
| Mặc định | `true` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `receive.buffer.bytes`

Kích thước buffer nhận TCP (SO_RCVBUF) dùng khi đọc dữ liệu. Nếu giá trị là -1, giá trị mặc định của hệ điều hành sẽ được dùng.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `32768 (32 kibibytes)` |
| Giá trị hợp lệ | `[-1,...]` |
| Mức quan trọng | `medium` |

### `request.timeout.ms`

Cấu hình này điều khiển thời gian tối đa client chờ phản hồi của một request. Nếu không nhận được phản hồi trước khi hết timeout, client sẽ gửi lại request nếu cần, hoặc đánh dấu request thất bại nếu đã hết số lần thử lại.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `40000 (40 seconds)` |
| Giá trị hợp lệ | `[0,...]` |
| Mức quan trọng | `medium` |

### `sasl.client.callback.handler.class`

Tên đầy đủ (fully qualified) của class SASL client callback handler hiện thực interface AuthenticateCallbackHandler.

| | |
|---|---|
| Kiểu | `class` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `sasl.jaas.config`

Các tham số JAAS login context cho kết nối SASL, theo định dạng dùng trong file cấu hình JAAS. Định dạng file cấu hình JAAS được mô tả [tại đây](https://docs.oracle.com/javase/8/docs/technotes/guides/security/jgss/tutorials/LoginConfigFile.html). Định dạng của giá trị là: `loginModuleClass controlFlag (optionName=optionValue)*;`. Với broker, cấu hình phải có tiền tố listener và tên SASL mechanism viết thường. Ví dụ: listener.name.sasl_ssl.scram-sha-256.sasl.jaas.config=com.example.ScramLoginModule required;

| | |
|---|---|
| Kiểu | `password` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `sasl.kerberos.service.name`

Tên Kerberos principal mà Kafka chạy dưới danh nghĩa. Có thể định nghĩa trong cấu hình JAAS của Kafka hoặc trong cấu hình Kafka.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `sasl.login.callback.handler.class`

Tên đầy đủ của class SASL login callback handler hiện thực interface AuthenticateCallbackHandler. Với broker, cấu hình login callback handler phải có tiền tố listener và tên SASL mechanism viết thường. Ví dụ: listener.name.sasl_ssl.scram-sha-256.sasl.login.callback.handler.class=com.example.CustomScramLoginCallbackHandler

| | |
|---|---|
| Kiểu | `class` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `sasl.login.class`

Tên đầy đủ của class hiện thực interface Login. Với broker, cấu hình login phải có tiền tố listener và tên SASL mechanism viết thường. Ví dụ: listener.name.sasl_ssl.scram-sha-256.sasl.login.class=com.example.CustomScramLogin

| | |
|---|---|
| Kiểu | `class` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `sasl.mechanism`

SASL mechanism dùng cho kết nối của client. Có thể là bất kỳ mechanism nào có security provider hỗ trợ. GSSAPI là mechanism mặc định.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `GSSAPI` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `sasl.oauthbearer.allow.unverified.audience`

Thiết lập (tuỳ chọn) cho phép broker kiểm tra JWT mà không xác minh audience. Mặc định, broker yêu cầu phải đặt sasl.oauthbearer.expected.audience mỗi khi cấu hình sasl.oauthbearer.jwks.endpoint.url, và từ chối mọi JWT có claim "aud" không khớp một trong các audience mong đợi. Khi đặt là true, yêu cầu đó được gỡ bỏ: claim "aud" không còn được kiểm tra và JWT mang bất kỳ audience nào (hoặc không có) đều được chấp nhận. Để audience không được xác minh là không an toàn và rất không được khuyến khích; chỉ bật cho những hệ thống chủ ý chấp nhận token bất kể audience mà token nhắm tới. Giá trị mặc định là 'false'.

| | |
|---|---|
| Kiểu | `boolean` |
| Mặc định | `false` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `sasl.oauthbearer.allow.unverified.issuer`

Thiết lập (tuỳ chọn) cho phép broker kiểm tra JWT mà không xác minh issuer. Mặc định, broker yêu cầu phải đặt sasl.oauthbearer.expected.issuer mỗi khi cấu hình sasl.oauthbearer.jwks.endpoint.url, và từ chối mọi JWT có claim "iss" không khớp issuer mong đợi. Khi đặt là true, yêu cầu đó được gỡ bỏ: claim "iss" không còn được kiểm tra và JWT mang bất kỳ issuer nào (hoặc không có) đều được chấp nhận. Để issuer không được xác minh là không an toàn và rất không được khuyến khích; chỉ bật cho những hệ thống chủ ý chấp nhận token bất kể issuer nào đã phát hành chúng. Giá trị mặc định là 'false'.

| | |
|---|---|
| Kiểu | `boolean` |
| Mặc định | `false` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `sasl.oauthbearer.assertion.algorithm`

Thuật toán mà Apache Kafka client dùng để ký assertion gửi tới identity provider. Nó cũng được dùng làm giá trị của header OAuth `alg` (Algorithm) trong JWT assertion.

_Lưu ý_: Nếu có giá trị cho `sasl.oauthbearer.assertion.file`, cấu hình này sẽ bị bỏ qua.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `RS256` |
| Giá trị hợp lệ | `(case insensitive) [ES256, RS256]` |
| Mức quan trọng | `medium` |

### `sasl.oauthbearer.assertion.claim.aud`

Claim JWT `aud` (Audience) sẽ được đưa vào JWT assertion của client tạo ra ở local.

_Lưu ý_: Nếu có giá trị cho `sasl.oauthbearer.assertion.file`, cấu hình này sẽ bị bỏ qua.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `sasl.oauthbearer.assertion.claim.iss`

Giá trị dùng làm claim `iss` (Issuer), sẽ được đưa vào JWT assertion của client tạo ra ở local.

_Lưu ý_: Nếu có giá trị cho `sasl.oauthbearer.assertion.file`, cấu hình này sẽ bị bỏ qua.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `sasl.oauthbearer.assertion.claim.jti.include`

Cờ xác định JWT assertion có sinh một ID duy nhất cho JWT và đưa nó vào claim `jti` (JWT ID) hay không.

_Lưu ý_: Nếu có giá trị cho `sasl.oauthbearer.assertion.file`, cấu hình này sẽ bị bỏ qua.

| | |
|---|---|
| Kiểu | `boolean` |
| Mặc định | `false` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `sasl.oauthbearer.assertion.claim.sub`

Giá trị dùng làm claim `sub` (Subject), sẽ được đưa vào JWT assertion của client tạo ra ở local.

_Lưu ý_: Nếu có giá trị cho `sasl.oauthbearer.assertion.file`, cấu hình này sẽ bị bỏ qua.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `sasl.oauthbearer.assertion.file`

File chứa một JWT assertion _được sinh sẵn_.

Phần hiện thực bên dưới cache nội dung file để tránh tốn hiệu năng khi nạp file ở mỗi lần truy cập. Cơ chế cache sẽ phát hiện khi file thay đổi để nạp lại file khi có sửa đổi. Điều này cho phép xoay vòng (rotation) assertion "trực tiếp" mà không cần khởi động lại Kafka client.

File chứa assertion ở định dạng JWT ba phần đã serialize:

1. Phần _header_ là JWT header mã hoá base 64, chứa các giá trị như `alg` (Algorithm), `typ` (Type, luôn là giá trị literal `JWT`), v.v.
2. Phần _payload_ gồm tập các JWT claim mã hoá base 64, như `aud` (Audience), `iss` (Issuer), `sub` (Subject), v.v.
3. Phần _signature_ là phần _header_ và _payload_ nối lại rồi được ký bằng một private key.

Xem [RFC 7519](https://datatracker.ietf.org/doc/html/rfc7519) và [RFC 7515](https://datatracker.ietf.org/doc/html/rfc7515) để biết thêm chi tiết về định dạng JWT và JWS.

_Lưu ý_: Nếu có giá trị cho `sasl.oauthbearer.assertion.file`, mọi cấu hình `sasl.oauthbearer.assertion.`* khác đều bị bỏ qua.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `sasl.oauthbearer.assertion.private.key.file`

File chứa một private key theo định dạng PEM chuẩn, dùng để ký JWT assertion gửi tới identity provider.

Phần hiện thực bên dưới cache nội dung file để tránh tốn hiệu năng khi nạp file ở mỗi lần truy cập. Cơ chế cache sẽ phát hiện khi file thay đổi để nạp lại file khi có sửa đổi. Điều này cho phép xoay vòng private key "trực tiếp" mà không cần khởi động lại Kafka client.

_Lưu ý_: Nếu có giá trị cho `sasl.oauthbearer.assertion.file`, cấu hình này sẽ bị bỏ qua.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `sasl.oauthbearer.assertion.private.key.passphrase`

Passphrase (tuỳ chọn) để giải mã file private key được chỉ định bởi `sasl.oauthbearer.assertion.private.key.file`.

_Lưu ý_: Nếu file được trỏ tới bởi `sasl.oauthbearer.assertion.private.key.file` bị sửa trên hệ thống file lúc đang chạy và được tạo với passphrase khác trước, client sẽ không thể truy cập file private key vì passphrase giờ đã lỗi thời. Vì vậy, khi dùng passphrase cho private key, hoặc dùng cùng một passphrase mỗi lần, hoặc — để an toàn hơn — khởi động lại Kafka client với cấu hình passphrase mới.

_Lưu ý_: Nếu có giá trị cho `sasl.oauthbearer.assertion.file`, cấu hình này sẽ bị bỏ qua.

| | |
|---|---|
| Kiểu | `password` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `sasl.oauthbearer.assertion.template.file`

Cấu hình tuỳ chọn này chỉ định file chứa các JWT header và/hoặc payload claim sẽ được dùng khi tạo JWT assertion.

Không phải identity provider nào cũng yêu cầu cùng một tập claim; có provider yêu cầu một claim nhất định, trong khi provider khác lại cấm nó. Để linh hoạt nhất, cấu hình này cho phép người dùng cung cấp các giá trị header tĩnh và các claim sẽ được đưa vào JWT.

_Lưu ý_: Nếu có giá trị cho `sasl.oauthbearer.assertion.file`, cấu hình này sẽ bị bỏ qua.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `sasl.oauthbearer.client.credentials.client.id`

ID (được định nghĩa trong/bởi OAuth identity provider) để định danh client đang yêu cầu token.

Trước đây client ID được lưu như một phần của cấu hình `sasl.jaas.config` với key `clientId`. Để tương thích ngược, tuỳ chọn JAAS `clientId` vẫn có thể dùng, nhưng đã bị deprecated và sẽ bị loại bỏ ở một phiên bản tương lai.

Thứ tự ưu tiên:

- `sasl.oauthbearer.client.credentials.client.id` từ cấu hình
- `clientId` từ JAAS

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `sasl.oauthbearer.client.credentials.client.secret`

Secret (do người dùng định nghĩa hoặc được cấp sẵn, tuỳ identity provider) của client đang yêu cầu token.

Trước đây client secret được lưu như một phần của cấu hình `sasl.jaas.config` với key `clientSecret`. Để tương thích ngược, tuỳ chọn JAAS `clientSecret` vẫn có thể dùng, nhưng đã bị deprecated và sẽ bị loại bỏ ở một phiên bản tương lai.

Thứ tự ưu tiên:

- `sasl.oauthbearer.client.credentials.client.secret` từ cấu hình
- `clientSecret` từ JAAS

| | |
|---|---|
| Kiểu | `password` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `sasl.oauthbearer.jwks.endpoint.url`

URL của OAuth/OIDC provider, nơi có thể lấy [JWKS (JSON Web Key Set)](https://datatracker.ietf.org/doc/html/rfc7517#section-5) của provider. URL có thể dựa trên HTTP(S) hoặc dựa trên file. Nếu URL dựa trên HTTP(S), dữ liệu JWKS sẽ được lấy từ OAuth/OIDC provider qua URL đã cấu hình khi broker khởi động. Mọi key hiện có lúc đó sẽ được cache trên broker cho các request đến. Nếu nhận được một request xác thực cho JWT có giá trị claim header "kid" chưa có trong cache, endpoint JWKS sẽ được truy vấn lại theo nhu cầu. Tuy nhiên, broker poll URL này mỗi sasl.oauthbearer.jwks.endpoint.refresh.ms mili giây để làm mới cache với các key sắp tới, trước khi nhận bất kỳ request JWT nào có chứa chúng. Nếu URL dựa trên file, broker sẽ nạp file JWKS từ vị trí đã cấu hình khi khởi động. Trong trường hợp JWT chứa giá trị header "kid" không có trong file JWKS, broker sẽ từ chối JWT và xác thực thất bại.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `sasl.oauthbearer.jwt.retriever.class`

Tên class đầy đủ của một hiện thực `JwtRetriever`, dùng để yêu cầu token từ identity provider.

Giá trị cấu hình mặc định là một class duy trì tương thích ngược với các phiên bản Apache Kafka trước. Hiện thực mặc định dùng cấu hình để quyết định hiện thực cụ thể nào sẽ được tạo.

Các hiện thực khác được cung cấp gồm:

- `org.apache.kafka.common.security.oauthbearer.ClientCredentialsJwtRetriever`
- `org.apache.kafka.common.security.oauthbearer.DefaultJwtRetriever`
- `org.apache.kafka.common.security.oauthbearer.FileJwtRetriever`
- `org.apache.kafka.common.security.oauthbearer.JwtBearerJwtRetriever`

| | |
|---|---|
| Kiểu | `class` |
| Mặc định | `org.apache.kafka.common.security.oauthbearer.DefaultJwtRetriever` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `sasl.oauthbearer.jwt.validator.class`

Tên class đầy đủ của một hiện thực `JwtValidator`, dùng để kiểm tra JWT từ identity provider.

Validator mặc định (`org.apache.kafka.common.security.oauthbearer.DefaultJwtValidator`) duy trì tương thích ngược với các phiên bản Apache Kafka trước. Validator mặc định dùng cấu hình để quyết định hiện thực cụ thể nào sẽ được tạo.

Các hiện thực `JwtValidator` có sẵn gồm:

- `org.apache.kafka.common.security.oauthbearer.BrokerJwtValidator`
- `org.apache.kafka.common.security.oauthbearer.ClientJwtValidator`
- `org.apache.kafka.common.security.oauthbearer.DefaultJwtValidator`

| | |
|---|---|
| Kiểu | `class` |
| Mặc định | `org.apache.kafka.common.security.oauthbearer.DefaultJwtValidator` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `sasl.oauthbearer.scope`

Đây là mức truy cập mà một ứng dụng client được cấp đối với một tài nguyên hoặc API, được đưa vào request lấy token. Nếu cung cấp, nó nên khớp với một hoặc nhiều scope đã cấu hình trong identity provider.

Trước đây scope được lưu như một phần của cấu hình `sasl.jaas.config` với key `scope`. Để tương thích ngược, tuỳ chọn JAAS `scope` vẫn có thể dùng, nhưng đã bị deprecated và sẽ bị loại bỏ ở một phiên bản tương lai.

Thứ tự ưu tiên:

- `sasl.oauthbearer.scope` từ cấu hình
- `scope` từ JAAS

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `sasl.oauthbearer.token.endpoint.url`

URL của OAuth/OIDC identity provider. Nếu URL dựa trên HTTP(S), đó là URL token endpoint của issuer, nơi các request đăng nhập sẽ được gửi tới dựa trên cấu hình trong `sasl.oauthbearer.jwt.retriever.class`. Nếu URL dựa trên file, nó chỉ định một file chứa access token (ở dạng JWT đã serialize) do OAuth/OIDC identity provider cấp, dùng cho việc phân quyền.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `security.protocol`

Giao thức dùng để giao tiếp với broker.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `PLAINTEXT` |
| Giá trị hợp lệ | `(case insensitive) [SASL_SSL, PLAINTEXT, SSL, SASL_PLAINTEXT]` |
| Mức quan trọng | `medium` |

### `send.buffer.bytes`

Kích thước buffer gửi TCP (SO_SNDBUF) dùng khi gửi dữ liệu. Nếu giá trị là -1, giá trị mặc định của hệ điều hành sẽ được dùng.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `131072 (128 kibibytes)` |
| Giá trị hợp lệ | `[-1,...]` |
| Mức quan trọng | `medium` |

### `ssl.enabled.protocols`

Danh sách các giao thức được bật cho kết nối SSL. Mặc định là 'TLSv1.2,TLSv1.3'. Nghĩa là client và server sẽ ưu tiên TLSv1.3 nếu cả hai cùng hỗ trợ, và ngược lại sẽ quay về TLSv1.2 (giả sử cả hai đều hỗ trợ ít nhất TLSv1.2). Giá trị mặc định này phù hợp với hầu hết các trường hợp. Nếu cấu hình này được đặt là danh sách rỗng, Kafka sẽ dùng các giao thức được bật mặc định trong SSLEngine bên dưới, có thể bao gồm thêm các giao thức khác tuỳ phiên bản JVM. Xem thêm tài liệu cấu hình `ssl.protocol` để hiểu nó ảnh hưởng thế nào tới hành vi thương lượng phiên bản TLS.

| | |
|---|---|
| Kiểu | `list` |
| Mặc định | `TLSv1.2,TLSv1.3` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `ssl.keystore.type`

Định dạng file của file key store. Với client đây là tuỳ chọn. Các giá trị hiện được hỗ trợ bởi `ssl.engine.factory.class` mặc định là [JKS, PKCS12, PEM].

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `JKS` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `ssl.protocol`

Giao thức SSL dùng để tạo SSLContext. Mặc định là 'TLSv1.3', phù hợp với hầu hết các trường hợp. Lựa chọn thay thế phổ biến là 'TLSv1.2'. Các giá trị cho phép của cấu hình này phụ thuộc vào JVM. Client dùng giá trị mặc định cho cấu hình này và cho 'ssl.enabled.protocols' sẽ hạ xuống 'TLSv1.2' nếu server không hỗ trợ 'TLSv1.3'. Tuy nhiên, nếu cấu hình này được đặt là 'TLSv1.2', client sẽ không dùng 'TLSv1.3' ngay cả khi nó nằm trong `ssl.enabled.protocols` và server chỉ hỗ trợ 'TLSv1.3'.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `TLSv1.3` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `ssl.provider`

Tên security provider dùng cho kết nối SSL. Giá trị mặc định là security provider mặc định của JVM.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `ssl.truststore.type`

Định dạng file của file trust store. Các giá trị hiện được hỗ trợ bởi `ssl.engine.factory.class` mặc định là [JKS, PKCS12, PEM].

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `JKS` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `worker.sync.timeout.ms`

Khi worker mất đồng bộ với các worker khác và cần đồng bộ lại cấu hình, chờ tối đa khoảng thời gian này trước khi bỏ cuộc, rời group, và chờ một khoảng backoff rồi mới tham gia lại.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `3000 (3 seconds)` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `worker.unsync.backoff.ms`

Khi worker mất đồng bộ với các worker khác và không bắt kịp trong khoảng `worker.sync.timeout.ms`, worker sẽ rời Connect cluster trong khoảng thời gian này rồi mới tham gia lại.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `300000 (5 minutes)` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `access.control.allow.methods`

Đặt các method được hỗ trợ cho request cross origin bằng cách đặt header Access-Control-Allow-Methods. Giá trị mặc định của header Access-Control-Allow-Methods cho phép request cross origin với GET, POST và HEAD.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `""` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `access.control.allow.origin`

Giá trị đặt cho header Access-Control-Allow-Origin đối với các request REST API. Để bật truy cập cross origin, đặt giá trị này là domain của ứng dụng được phép truy cập API, hoặc '*' để cho phép truy cập từ mọi domain. Giá trị mặc định chỉ cho phép truy cập từ domain của REST API.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `""` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `admin.listeners`

Danh sách URI, phân tách bằng dấu phẩy, mà Admin REST API sẽ lắng nghe. Các giao thức được hỗ trợ là HTTP và HTTPS. Chuỗi rỗng hoặc trống sẽ tắt tính năng này. Hành vi mặc định là dùng listener thông thường (được chỉ định bởi thuộc tính 'listeners'). Một danh sách URL hợp lệ phân tách bằng dấu phẩy, ví dụ: http://localhost:8080,https://localhost:8443.

| | |
|---|---|
| Kiểu | `list` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `bootstrap.resolve.timeout.ms`

Kafka Connect không hỗ trợ phân giải bootstrap bất đồng bộ; cấu hình này bị bỏ qua và luôn được coi là `0` (phân giải đồng bộ).

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `0` |
| Giá trị hợp lệ | `[0,...]` |
| Mức quan trọng | `low` |

### `client.id`

Một chuỗi id gửi tới server khi thực hiện request. Mục đích là để có thể truy vết nguồn gốc request vượt ra ngoài ip/port, bằng cách cho phép đưa tên ứng dụng logic vào log request phía server.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `""` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `config.providers`

Các tên bí danh (alias), phân tách bằng dấu phẩy, cho các class hiện thực interface `ConfigProvider`. Điều này cho phép nạp dữ liệu cấu hình (như mật khẩu, API key và các thông tin xác thực khác) từ nguồn bên ngoài. Ví dụ, xem [Configuration Providers](https://kafka.apache.org/documentation/#config_providers).

| | |
|---|---|
| Kiểu | `list` |
| Mặc định | `""` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `config.storage.replication.factor`

Replication factor dùng khi tạo topic lưu cấu hình.

| | |
|---|---|
| Kiểu | `short` |
| Mặc định | `3` |
| Giá trị hợp lệ | `Positive number not larger than the number of brokers in the Kafka cluster, or -1 to use the broker's default` |
| Mức quan trọng | `low` |

### `connect.protocol`

Chế độ tương thích của Kafka Connect Protocol.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `sessioned` |
| Giá trị hợp lệ | `[eager, compatible, sessioned]` |
| Mức quan trọng | `low` |

### `header.converter`

Class HeaderConverter dùng để chuyển đổi giữa định dạng của Kafka Connect và dạng serialize được ghi vào Kafka. Nó điều khiển định dạng của giá trị header trong các message được ghi vào hoặc đọc từ Kafka; và vì độc lập với connector, nó cho phép mọi connector làm việc với mọi định dạng serialization. Ví dụ các định dạng phổ biến gồm JSON và Avro. Mặc định, SimpleHeaderConverter được dùng để serialize giá trị header thành chuỗi và deserialize chúng bằng cách suy ra schema.

| | |
|---|---|
| Kiểu | `class` |
| Mặc định | `org.apache.kafka.connect.storage.SimpleHeaderConverter` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `header.converter.plugin.version`

Phiên bản của header converter.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `inter.worker.key.generation.algorithm`

Thuật toán dùng để sinh key cho request nội bộ. Thuật toán 'HmacSHA256' sẽ được dùng làm mặc định trên các JVM hỗ trợ nó; trên các JVM khác, không có giá trị mặc định và phải chỉ định thủ công giá trị cho thuộc tính này trong cấu hình worker.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `HmacSHA256` |
| Giá trị hợp lệ | `Any KeyGenerator algorithm supported by the worker JVM` |
| Mức quan trọng | `low` |

### `inter.worker.key.size`

Kích thước key dùng để ký các request nội bộ, tính bằng bit. Nếu là null, kích thước key mặc định của thuật toán sinh key sẽ được dùng.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `inter.worker.key.ttl.ms`

TTL (thời gian sống) của các session key được sinh ra, dùng để kiểm tra request nội bộ (tính bằng mili giây).

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `3600000 (1 hour)` |
| Giá trị hợp lệ | `[0,...,2147483647]` |
| Mức quan trọng | `low` |

### `inter.worker.signature.algorithm`

Thuật toán dùng để ký các request nội bộ. Thuật toán 'HmacSHA256' sẽ được dùng làm mặc định trên các JVM hỗ trợ nó; trên các JVM khác, không có giá trị mặc định và phải chỉ định thủ công giá trị cho thuộc tính này trong cấu hình worker.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `HmacSHA256` |
| Giá trị hợp lệ | `Any MAC algorithm supported by the worker JVM` |
| Mức quan trọng | `low` |

### `inter.worker.verification.algorithms`

Danh sách các thuật toán được phép dùng để xác minh request nội bộ; danh sách này phải bao gồm thuật toán dùng cho thuộc tính `inter.worker.signature.algorithm`. (Các) thuật toán '[HmacSHA256]' sẽ được dùng làm mặc định trên các JVM cung cấp chúng; trên các JVM khác, không có giá trị mặc định và phải chỉ định thủ công giá trị cho thuộc tính này trong cấu hình worker.

| | |
|---|---|
| Kiểu | `list` |
| Mặc định | `HmacSHA256` |
| Giá trị hợp lệ | `A list of one or more MAC algorithms, each supported by the worker JVM` |
| Mức quan trọng | `low` |

### `key.converter.plugin.version`

Phiên bản của key converter.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `listeners`

Danh sách URI, phân tách bằng dấu phẩy, mà REST API sẽ lắng nghe. Các giao thức được hỗ trợ là HTTP và HTTPS. Chỉ định hostname là 0.0.0.0 để bind vào mọi interface. Để trống hostname để bind vào interface mặc định. Ví dụ danh sách listener hợp lệ: HTTP://myhost:8083,HTTPS://myhost:8084

| | |
|---|---|
| Kiểu | `list` |
| Mặc định | `http://:8083` |
| Giá trị hợp lệ | `List of comma-separated URLs, ex: http://localhost:8080,https://localhost:8443.` |
| Mức quan trọng | `low` |

### `metadata.cluster.check.enable`

Client có gửi thông tin cluster và node khi kết nối tới broker hay không, để broker có thể kiểm tra kết nối bị định tuyến sai (misrouted). Cấu hình này bị bỏ qua nếu việc rebootstrap bị tắt bằng cấu hình `metadata.recovery.strategy=none`. Nếu client kết nối tới broker cũ hơn Apache Kafka 4.4, không có kiểm tra nào được thực hiện và cấu hình này không có tác dụng.

| | |
|---|---|
| Kiểu | `boolean` |
| Mặc định | `true` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `metadata.max.age.ms`

Khoảng thời gian tính bằng mili giây mà sau đó Kafka ép làm mới metadata, ngay cả khi chưa thấy thay đổi leader của partition nào, để chủ động phát hiện broker hoặc partition mới.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `300000 (5 minutes)` |
| Giá trị hợp lệ | `[0,...]` |
| Mức quan trọng | `low` |

### `metadata.recovery.rebootstrap.trigger.ms`

Nếu một client được cấu hình rebootstrap bằng `metadata.recovery.strategy=rebootstrap` không thể lấy metadata từ bất kỳ broker nào trong metadata đã biết gần nhất trong khoảng thời gian này, client sẽ lặp lại quá trình bootstrap bằng cấu hình `bootstrap.servers`.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `300000 (5 minutes)` |
| Giá trị hợp lệ | `[0,...]` |
| Mức quan trọng | `low` |

### `metadata.recovery.strategy`

Điều khiển cách client phục hồi khi không broker nào mà nó biết còn khả dụng. Nếu đặt là `none`, client sẽ thất bại. Nếu đặt là `rebootstrap`, client lặp lại quá trình bootstrap bằng `bootstrap.servers`. Rebootstrap hữu ích khi client giao tiếp với broker thưa thớt đến mức tập broker có thể thay đổi hoàn toàn trước khi client làm mới metadata. Việc phục hồi metadata được kích hoạt khi mọi broker đã biết gần nhất đồng thời có vẻ không khả dụng. Broker được coi là không khả dụng khi bị ngắt kết nối và không có lần thử lại nào đang diễn ra. Hãy cân nhắc tăng `reconnect.backoff.ms` và `reconnect.backoff.max.ms`, đồng thời giảm `socket.connection.setup.timeout.ms` và `socket.connection.setup.timeout.max.ms` cho client. Rebootstrap cũng được kích hoạt nếu không thể thiết lập kết nối tới bất kỳ broker nào trong `metadata.recovery.rebootstrap.trigger.ms` mili giây, hoặc nếu server yêu cầu rebootstrap.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `rebootstrap` |
| Giá trị hợp lệ | `(case insensitive) [REBOOTSTRAP, NONE]` |
| Mức quan trọng | `low` |

### `metric.reporters`

Danh sách các class dùng làm metrics reporter. Hiện thực interface `org.apache.kafka.common.metrics.MetricsReporter` cho phép cắm các class sẽ được thông báo khi có metric mới được tạo. Khi đặt reporter tuỳ chỉnh mà vẫn cần `org.apache.kafka.common.metrics.JmxReporter`, phải thêm nó vào danh sách một cách tường minh.

| | |
|---|---|
| Kiểu | `list` |
| Mặc định | `org.apache.kafka.common.metrics.JmxReporter` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `metrics.num.samples`

Số mẫu (sample) được duy trì để tính metrics.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `2` |
| Giá trị hợp lệ | `[1,...]` |
| Mức quan trọng | `low` |

### `metrics.recording.level`

Mức ghi nhận cao nhất cho metrics. Có ba mức ghi nhận metrics — info, debug và trace. Mức INFO chỉ ghi các metric thiết yếu cần cho việc giám sát hiệu năng và sức khoẻ hệ thống. Nó thu thập dữ liệu quan trọng mà không thu quá nhiều chi tiết, phù hợp cho môi trường production nơi muốn overhead tối thiểu. Mức DEBUG ghi hầu hết các metric, cung cấp thông tin chi tiết hơn về hoạt động của hệ thống. Nó hữu ích cho môi trường phát triển và kiểm thử, nơi bạn cần hiểu sâu hơn để debug và tinh chỉnh ứng dụng. Mức TRACE ghi mọi metric có thể, nắm bắt mọi chi tiết về hiệu năng và hoạt động của hệ thống. Nó phù hợp nhất cho môi trường được kiểm soát cần phân tích chuyên sâu, dù có thể gây overhead đáng kể.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `INFO` |
| Giá trị hợp lệ | `[INFO, DEBUG]` |
| Mức quan trọng | `low` |

### `metrics.sample.window.ms`

Cửa sổ thời gian dùng để tính một mẫu metrics.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `30000 (30 seconds)` |
| Giá trị hợp lệ | `[0,...]` |
| Mức quan trọng | `low` |

### `offset.flush.interval.ms`

Khoảng thời gian giữa các lần thử commit offset cho task.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `60000 (1 minute)` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `offset.flush.timeout.ms`

Số mili giây tối đa chờ record được flush và dữ liệu offset của partition được commit vào offset storage, trước khi huỷ quá trình và khôi phục dữ liệu offset để commit ở lần thử sau. Thuộc tính này không có tác dụng với các source connector chạy với hỗ trợ exactly-once.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `5000 (5 seconds)` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `offset.storage.partitions`

Số partition dùng khi tạo topic lưu offset.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `25` |
| Giá trị hợp lệ | `Positive number, or -1 to use the broker's default` |
| Mức quan trọng | `low` |

### `offset.storage.replication.factor`

Replication factor dùng khi tạo topic lưu offset.

| | |
|---|---|
| Kiểu | `short` |
| Mặc định | `3` |
| Giá trị hợp lệ | `Positive number not larger than the number of brokers in the Kafka cluster, or -1 to use the broker's default` |
| Mức quan trọng | `low` |

### `plugin.discovery`

Phương thức dùng để phát hiện các plugin có trong classpath và trong cấu hình plugin.path. Có thể là một trong các giá trị sau, với ý nghĩa:

- only_scan: Chỉ phát hiện plugin bằng reflection. Các plugin không phát hiện được bằng ServiceLoader sẽ không ảnh hưởng tới việc khởi động worker.
- hybrid_warn: Phát hiện plugin bằng cả reflection lẫn ServiceLoader. Các plugin không phát hiện được bằng ServiceLoader sẽ in cảnh báo trong lúc worker khởi động.
- hybrid_fail: Phát hiện plugin bằng cả reflection lẫn ServiceLoader. Các plugin không phát hiện được bằng ServiceLoader sẽ khiến worker khởi động thất bại.
- service_load: Chỉ phát hiện plugin bằng ServiceLoader. Khởi động nhanh hơn các chế độ khác. Các plugin không phát hiện được bằng ServiceLoader có thể không dùng được.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `hybrid_warn` |
| Giá trị hợp lệ | `(case insensitive) [ONLY_SCAN, SERVICE_LOAD, HYBRID_WARN, HYBRID_FAIL]` |
| Mức quan trọng | `low` |

### `plugin.path`

Danh sách các đường dẫn, phân tách bằng dấu phẩy (,), chứa plugin (connector, converter, transformation). Một đường dẫn có thể là một archive plugin (JAR hoặc ZIP), hoặc một thư mục chứa plugin. Khi đường dẫn là thư mục, mỗi thư mục con trực tiếp hoặc archive bên trong được nạp riêng biệt và có thể là:

- a) một thư mục chứa các JAR hoặc ZIP gồm plugin và các dependency của chúng
- b) một uber-jar gồm plugin và các dependency của chúng
- c) một thư mục chứa cấu trúc thư mục package của các class plugin và các dependency của chúng

Mỗi thư mục con trực tiếp được quét đệ quy, nên archive, class và dependency có thể nằm trong các thư mục con lồng nhau. Nhiều plugin đặt dưới cùng một thư mục con trực tiếp sẽ dùng chung một class loader. Để cô lập việc nạp class, hãy đặt mỗi plugin cùng các dependency của nó trong một thư mục con trực tiếp riêng, nằm dưới một đường dẫn được liệt kê trong plugin.path. Symlink sẽ được đi theo để phát hiện dependency hoặc plugin.

Ví dụ: `plugin.path=/usr/local/share/java,/usr/local/share/kafka/plugins,/opt/connectors`

Với `plugin.path=/opt/connectors`, hãy đặt mỗi plugin trong một thư mục con trực tiếp riêng của /opt/connectors. Một plugin có thể là một thư mục như /opt/connectors/my-plugin/ (dependency có thể lồng bên trong, ví dụ /opt/connectors/my-plugin/lib/dep.jar), hoặc một uber-jar như /opt/connectors/another-plugin.jar.

Không dùng biến của config provider trong thuộc tính này, vì đường dẫn thô được bộ quét của worker sử dụng trước khi các config provider được khởi tạo và dùng để thay thế biến.

| | |
|---|---|
| Kiểu | `list` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `reconnect.backoff.max.ms`

Thời gian tối đa tính bằng mili giây phải chờ khi kết nối lại tới một broker đã liên tục kết nối thất bại. Nếu được cung cấp, backoff cho mỗi host sẽ tăng theo cấp số nhân sau mỗi lần kết nối thất bại liên tiếp, cho đến giá trị tối đa này. Sau khi tính mức tăng backoff, 20% jitter ngẫu nhiên được thêm vào để tránh bão kết nối.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `1000 (1 second)` |
| Giá trị hợp lệ | `[0,...]` |
| Mức quan trọng | `low` |

### `reconnect.backoff.ms`

Thời gian cơ sở phải chờ trước khi thử kết nối lại tới một host. Điều này tránh việc kết nối lặp đi lặp lại tới một host trong một vòng lặp dày đặc. Backoff này áp dụng cho mọi lần client thử kết nối tới broker. Đây là giá trị backoff ban đầu và sẽ tăng theo cấp số nhân sau mỗi lần kết nối thất bại liên tiếp, tối đa tới giá trị `reconnect.backoff.max.ms`.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `50` |
| Giá trị hợp lệ | `[0,...]` |
| Mức quan trọng | `low` |

### `response.http.headers.config`

Các quy tắc cho header HTTP trong response của REST API.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `""` |
| Giá trị hợp lệ | `Comma-separated header rules, where each header rule is of the form '[action] [header name]:[header value]' and optionally surrounded by double quotes if any part of a header rule contains a comma` |
| Mức quan trọng | `low` |

### `rest.advertised.host.name`

Nếu được đặt, đây là hostname sẽ được cung cấp cho các worker khác để kết nối tới.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `rest.advertised.listener`

Đặt listener được quảng bá (advertised, HTTP hoặc HTTPS) sẽ được cung cấp cho các worker khác sử dụng.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `rest.advertised.port`

Nếu được đặt, đây là port sẽ được cung cấp cho các worker khác để kết nối tới.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `rest.extension.classes`

Tên các class `ConnectRestExtension`, phân tách bằng dấu phẩy, được nạp và gọi theo thứ tự chỉ định. Hiện thực interface `ConnectRestExtension` cho phép bạn đưa vào REST API của Connect các tài nguyên do người dùng định nghĩa, như filter. Thường dùng để thêm các khả năng tuỳ chỉnh như logging, bảo mật, v.v.

| | |
|---|---|
| Kiểu | `list` |
| Mặc định | `""` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `retry.backoff.max.ms`

Thời gian tối đa tính bằng mili giây phải chờ khi thử lại một request tới broker đã liên tục thất bại. Nếu được cung cấp, backoff cho mỗi client sẽ tăng theo cấp số nhân sau mỗi request thất bại, cho đến giá trị tối đa này. Để tránh mọi client cùng thử lại đồng loạt, một jitter ngẫu nhiên với hệ số 0.2 sẽ được áp vào backoff, khiến backoff rơi vào khoảng từ thấp hơn 20% đến cao hơn 20% so với giá trị tính được. Nếu `retry.backoff.ms` được đặt cao hơn `retry.backoff.max.ms`, thì `retry.backoff.max.ms` sẽ được dùng làm backoff cố định ngay từ đầu, không tăng theo cấp số nhân.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `1000 (1 second)` |
| Giá trị hợp lệ | `[0,...]` |
| Mức quan trọng | `low` |

### `retry.backoff.ms`

Thời gian chờ trước khi thử lại một request thất bại tới một topic partition. Điều này tránh việc gửi request lặp đi lặp lại trong một vòng lặp dày đặc ở một số kịch bản lỗi. Đây là giá trị backoff ban đầu và sẽ tăng theo cấp số nhân sau mỗi request thất bại, tối đa tới giá trị `retry.backoff.max.ms`.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `100` |
| Giá trị hợp lệ | `[0,...]` |
| Mức quan trọng | `low` |

### `sasl.kerberos.kinit.cmd`

Đường dẫn lệnh kinit của Kerberos.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `/usr/bin/kinit` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `sasl.kerberos.min.time.before.relogin`

Thời gian ngủ của login thread giữa các lần thử làm mới.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `60000` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `sasl.kerberos.ticket.renew.jitter`

Phần trăm jitter ngẫu nhiên được thêm vào thời gian gia hạn.

| | |
|---|---|
| Kiểu | `double` |
| Mặc định | `0.05` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `sasl.kerberos.ticket.renew.window.factor`

Login thread sẽ ngủ cho đến khi đạt tỷ lệ (window factor) chỉ định của khoảng thời gian từ lần làm mới gần nhất tới lúc ticket hết hạn, khi đó nó sẽ thử gia hạn ticket.

| | |
|---|---|
| Kiểu | `double` |
| Mặc định | `0.8` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `sasl.login.connect.timeout.ms`

Giá trị (tuỳ chọn) tính bằng mili giây cho timeout kết nối tới nhà cung cấp xác thực bên ngoài. Hiện chỉ áp dụng cho OAUTHBEARER.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `sasl.login.read.timeout.ms`

Giá trị (tuỳ chọn) tính bằng mili giây cho timeout đọc từ nhà cung cấp xác thực bên ngoài. Hiện chỉ áp dụng cho OAUTHBEARER.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `sasl.login.refresh.buffer.seconds`

Khoảng thời gian đệm (buffer) trước khi thông tin xác thực (credential) hết hạn cần duy trì khi làm mới credential, tính bằng giây. Nếu một lần làm mới đáng lẽ xảy ra gần thời điểm hết hạn hơn số giây đệm này, lần làm mới sẽ được dời lên sớm hơn để giữ được nhiều thời gian đệm nhất có thể. Giá trị hợp lệ từ 0 đến 3600 (1 giờ); nếu không chỉ định, giá trị mặc định 300 (5 phút) được dùng. Giá trị này và sasl.login.refresh.min.period.seconds đều bị bỏ qua nếu tổng của chúng vượt quá thời gian sống còn lại của credential. Hiện chỉ áp dụng cho OAUTHBEARER.

| | |
|---|---|
| Kiểu | `short` |
| Mặc định | `300` |
| Giá trị hợp lệ | `[0,...,3600]` |
| Mức quan trọng | `low` |

### `sasl.login.refresh.min.period.seconds`

Thời gian tối thiểu mong muốn mà login refresh thread chờ trước khi làm mới credential, tính bằng giây. Giá trị hợp lệ từ 0 đến 900 (15 phút); nếu không chỉ định, giá trị mặc định 60 (1 phút) được dùng. Giá trị này và sasl.login.refresh.buffer.seconds đều bị bỏ qua nếu tổng của chúng vượt quá thời gian sống còn lại của credential. Hiện chỉ áp dụng cho OAUTHBEARER.

| | |
|---|---|
| Kiểu | `short` |
| Mặc định | `60` |
| Giá trị hợp lệ | `[0,...,900]` |
| Mức quan trọng | `low` |

### `sasl.login.refresh.window.factor`

Login refresh thread sẽ ngủ cho đến khi đạt tỷ lệ (window factor) chỉ định so với thời gian sống của credential, khi đó nó sẽ thử làm mới credential. Giá trị hợp lệ từ 0.5 (50%) đến 1.0 (100%), tính cả hai đầu; nếu không chỉ định, giá trị mặc định 0.8 (80%) được dùng. Hiện chỉ áp dụng cho OAUTHBEARER.

| | |
|---|---|
| Kiểu | `double` |
| Mặc định | `0.8` |
| Giá trị hợp lệ | `[0.5,...,1.0]` |
| Mức quan trọng | `low` |

### `sasl.login.refresh.window.jitter`

Lượng jitter ngẫu nhiên tối đa, tương đối so với thời gian sống của credential, được thêm vào thời gian ngủ của login refresh thread. Giá trị hợp lệ từ 0 đến 0.25 (25%), tính cả hai đầu; nếu không chỉ định, giá trị mặc định 0.05 (5%) được dùng. Hiện chỉ áp dụng cho OAUTHBEARER.

| | |
|---|---|
| Kiểu | `double` |
| Mặc định | `0.05` |
| Giá trị hợp lệ | `[0.0,...,0.25]` |
| Mức quan trọng | `low` |

### `sasl.login.retry.backoff.max.ms`

Giá trị (tuỳ chọn) tính bằng mili giây cho thời gian chờ tối đa giữa các lần thử đăng nhập tới nhà cung cấp xác thực bên ngoài. Việc đăng nhập dùng thuật toán backoff theo cấp số nhân, với thời gian chờ ban đầu dựa trên thiết lập sasl.login.retry.backoff.ms, và thời gian chờ sẽ nhân đôi giữa các lần thử cho đến thời gian chờ tối đa do thiết lập sasl.login.retry.backoff.max.ms chỉ định. Hiện chỉ áp dụng cho OAUTHBEARER.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `10000 (10 seconds)` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `sasl.login.retry.backoff.ms`

Giá trị (tuỳ chọn) tính bằng mili giây cho thời gian chờ ban đầu giữa các lần thử đăng nhập tới nhà cung cấp xác thực bên ngoài. Việc đăng nhập dùng thuật toán backoff theo cấp số nhân, với thời gian chờ ban đầu dựa trên thiết lập sasl.login.retry.backoff.ms, và thời gian chờ sẽ nhân đôi giữa các lần thử cho đến thời gian chờ tối đa do thiết lập sasl.login.retry.backoff.max.ms chỉ định. Hiện chỉ áp dụng cho OAUTHBEARER.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `100` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `sasl.oauthbearer.assertion.claim.exp.seconds`

Số giây _trong tương lai_ mà JWT còn hiệu lực. Giá trị này được dùng để xác định claim JWT `exp` (Expiration) dựa trên thời gian hệ thống hiện tại lúc tạo JWT.

Công thức sinh claim `exp` rất đơn giản:

```text
Let:

  x = the current timestamp in seconds, on client
  y = the value of this configuration

Then:

  exp = x + y
```

(Tức là: gọi x là timestamp hiện tại tính bằng giây trên client, y là giá trị cấu hình này; khi đó exp = x + y.)

_Lưu ý_: Nếu có giá trị cho `sasl.oauthbearer.assertion.file`, cấu hình này sẽ bị bỏ qua.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `300` |
| Giá trị hợp lệ | `[0,...,86400]` |
| Mức quan trọng | `low` |

### `sasl.oauthbearer.assertion.claim.nbf.seconds`

Số giây _trong quá khứ_ mà từ đó JWT bắt đầu có hiệu lực. Giá trị này được dùng để xác định claim JWT `nbf` (Not Before) dựa trên thời gian hệ thống hiện tại lúc tạo JWT.

Công thức sinh claim `nbf` rất đơn giản:

```text
Let:

  x = the current timestamp in seconds, on client
  y = the value of this configuration

Then:

  nbf = x - y
```

(Tức là: gọi x là timestamp hiện tại tính bằng giây trên client, y là giá trị cấu hình này; khi đó nbf = x - y.)

_Lưu ý_: Nếu có giá trị cho `sasl.oauthbearer.assertion.file`, cấu hình này sẽ bị bỏ qua.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `60` |
| Giá trị hợp lệ | `[0,...,3600]` |
| Mức quan trọng | `low` |

### `sasl.oauthbearer.clock.skew.seconds`

Giá trị (tuỳ chọn) tính bằng giây cho phép độ lệch thời gian giữa OAuth/OIDC identity provider và broker.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `30` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `sasl.oauthbearer.header.urlencode`

Thiết lập (tuỳ chọn) cho phép OAuth client mã hoá URL (URL-encode) client_id và client_secret trong authorization header theo RFC6749, xem [tại đây](https://datatracker.ietf.org/doc/html/rfc6749#section-2.3.1) để biết thêm chi tiết. Giá trị mặc định là 'false' để tương thích ngược.

| | |
|---|---|
| Kiểu | `boolean` |
| Mặc định | `false` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `sasl.oauthbearer.jwks.endpoint.refresh.ms`

Giá trị (tuỳ chọn) tính bằng mili giây mà broker chờ giữa các lần làm mới cache JWKS (JSON Web Key Set) chứa các key dùng để xác minh chữ ký của JWT.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `3600000 (1 hour)` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `sasl.oauthbearer.jwks.endpoint.retry.backoff.max.ms`

Giá trị (tuỳ chọn) tính bằng mili giây cho thời gian chờ tối đa giữa các lần thử lấy JWKS (JSON Web Key Set) từ nhà cung cấp xác thực bên ngoài. Việc lấy JWKS dùng thuật toán backoff theo cấp số nhân, với thời gian chờ ban đầu dựa trên thiết lập sasl.oauthbearer.jwks.endpoint.retry.backoff.ms, và thời gian chờ sẽ nhân đôi giữa các lần thử cho đến thời gian chờ tối đa do thiết lập sasl.oauthbearer.jwks.endpoint.retry.backoff.max.ms chỉ định.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `10000 (10 seconds)` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `sasl.oauthbearer.jwks.endpoint.retry.backoff.ms`

Giá trị (tuỳ chọn) tính bằng mili giây cho thời gian chờ ban đầu giữa các lần thử lấy JWKS (JSON Web Key Set) từ nhà cung cấp xác thực bên ngoài. Việc lấy JWKS dùng thuật toán backoff theo cấp số nhân, với thời gian chờ ban đầu dựa trên thiết lập sasl.oauthbearer.jwks.endpoint.retry.backoff.ms, và thời gian chờ sẽ nhân đôi giữa các lần thử cho đến thời gian chờ tối đa do thiết lập sasl.oauthbearer.jwks.endpoint.retry.backoff.max.ms chỉ định.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `100` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `sasl.oauthbearer.scope.claim.name`

Claim OAuth cho scope thường có tên "scope", nhưng thiết lập (tuỳ chọn) này có thể cung cấp một tên khác cho scope trong các claim của JWT payload, nếu OAuth/OIDC provider dùng tên khác cho claim đó.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `scope` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `sasl.oauthbearer.sub.claim.name`

Claim OAuth cho subject thường có tên "sub", nhưng thiết lập (tuỳ chọn) này có thể cung cấp một tên khác cho subject trong các claim của JWT payload, nếu OAuth/OIDC provider dùng tên khác cho claim đó.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `sub` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `scheduled.rebalance.max.delay.ms`

Độ trễ tối đa được lên lịch để chờ một hoặc nhiều worker đã rời đi quay lại, trước khi rebalance và phân công lại connector và task của chúng cho group. Trong khoảng thời gian này, connector và task của các worker đã rời đi vẫn chưa được phân công.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `300000 (5 minutes)` |
| Giá trị hợp lệ | `[0,...,2147483647]` |
| Mức quan trọng | `low` |

### `socket.connection.setup.timeout.max.ms`

Thời gian tối đa client chờ kết nối socket được thiết lập. Timeout thiết lập kết nối sẽ tăng theo cấp số nhân sau mỗi lần kết nối thất bại liên tiếp, cho đến giá trị tối đa này. Để tránh bão kết nối (connection storm), một hệ số ngẫu nhiên 0.2 sẽ được áp vào timeout, cho ra một khoảng ngẫu nhiên từ thấp hơn 20% đến cao hơn 20% so với giá trị tính được.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `30000 (30 seconds)` |
| Giá trị hợp lệ | `[0,...]` |
| Mức quan trọng | `low` |

### `socket.connection.setup.timeout.ms`

Thời gian client chờ kết nối socket được thiết lập. Nếu kết nối không được tạo trước khi hết timeout, client sẽ đóng socket channel. Đây là giá trị backoff ban đầu và sẽ tăng theo cấp số nhân sau mỗi lần kết nối thất bại liên tiếp, tối đa tới giá trị `socket.connection.setup.timeout.max.ms`.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `10000 (10 seconds)` |
| Giá trị hợp lệ | `[0,...]` |
| Mức quan trọng | `low` |

### `ssl.cipher.suites`

Danh sách các cipher suite. Cipher suite là một tổ hợp có tên của các thuật toán xác thực, mã hoá, MAC và trao đổi khoá, dùng để thương lượng các thiết lập bảo mật cho một kết nối mạng dùng giao thức TLS hoặc SSL. Mặc định, mọi cipher suite có sẵn đều được hỗ trợ.

| | |
|---|---|
| Kiểu | `list` |
| Mặc định | `""` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `ssl.client.auth`

Cấu hình để Kafka broker yêu cầu xác thực client. Các thiết lập phổ biến:

- `ssl.client.auth=required` Nếu đặt là required, xác thực client là bắt buộc.
- `ssl.client.auth=requested` Nghĩa là xác thực client là tuỳ chọn. Khác với required, nếu đặt tuỳ chọn này, client có thể chọn không cung cấp thông tin xác thực về chính nó.
- `ssl.client.auth=none` Nghĩa là không cần xác thực client.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `none` |
| Giá trị hợp lệ | `[required, requested, none]` |
| Mức quan trọng | `low` |

### `ssl.endpoint.identification.algorithm`

Thuật toán định danh endpoint, dùng để xác minh hostname của server bằng chứng chỉ của server.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `https` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `ssl.engine.factory.class`

Class kiểu org.apache.kafka.common.security.auth.SslEngineFactory để cung cấp các đối tượng SSLEngine. Giá trị mặc định là org.apache.kafka.common.security.ssl.DefaultSslEngineFactory. Ngoài ra, đặt giá trị này là org.apache.kafka.common.security.ssl.CommonNameLoggingSslEngineFactory sẽ ghi log, ở mức INFO, common name của các chứng chỉ SSL đã hết hạn mà client dùng để xác thực tại bất kỳ broker nào. Lưu ý rằng việc này sẽ gây một độ trễ nhỏ khi thiết lập kết nối mới từ client mTLS tới broker, do có thêm code để kiểm tra chuỗi chứng chỉ client cung cấp. Lưu ý thêm rằng hiện thực này dùng một truststore tuỳ chỉnh dựa trên truststore Java chuẩn, do đó có thể bị coi là rủi ro bảo mật vì chưa trưởng thành bằng truststore chuẩn.

| | |
|---|---|
| Kiểu | `class` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `ssl.keymanager.algorithm`

Thuật toán mà key manager factory dùng cho kết nối SSL. Giá trị mặc định là thuật toán key manager factory được cấu hình cho Java Virtual Machine.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `SunX509` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `ssl.secure.random.implementation`

Hiện thực SecureRandom PRNG dùng cho các thao tác mật mã SSL.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `ssl.trustmanager.algorithm`

Thuật toán mà trust manager factory dùng cho kết nối SSL. Giá trị mặc định là thuật toán trust manager factory được cấu hình cho Java Virtual Machine.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `PKIX` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `status.storage.partitions`

Số partition dùng khi tạo topic lưu trạng thái.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `5` |
| Giá trị hợp lệ | `Positive number, or -1 to use the broker's default` |
| Mức quan trọng | `low` |

### `status.storage.replication.factor`

Replication factor dùng khi tạo topic lưu trạng thái.

| | |
|---|---|
| Kiểu | `short` |
| Mặc định | `3` |
| Giá trị hợp lệ | `Positive number not larger than the number of brokers in the Kafka cluster, or -1 to use the broker's default` |
| Mức quan trọng | `low` |

### `task.shutdown.graceful.timeout.ms`

Thời gian chờ các task tắt một cách êm (gracefully). Đây là tổng thời gian, không phải cho từng task. Mọi task đều được kích hoạt tắt, sau đó lần lượt được chờ theo thứ tự.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `5000 (5 seconds)` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `topic.creation.enable`

Có cho phép tự động tạo các topic mà source connector sử dụng hay không, khi source connector được cấu hình với các thuộc tính `topic.creation.`. Mỗi task sẽ dùng một admin client để tạo topic của mình và không phụ thuộc vào việc Kafka broker tự động tạo topic.

| | |
|---|---|
| Kiểu | `boolean` |
| Mặc định | `true` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `topic.tracking.allow.reset`

Nếu đặt là true, cho phép các request của người dùng đặt lại (reset) tập topic đang hoạt động của mỗi connector.

| | |
|---|---|
| Kiểu | `boolean` |
| Mặc định | `true` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `topic.tracking.enable`

Bật theo dõi tập topic đang hoạt động của mỗi connector trong lúc chạy.

| | |
|---|---|
| Kiểu | `boolean` |
| Mặc định | `true` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `value.converter.plugin.version`

Phiên bản của value converter.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

## Cấu hình Source Connector (Source Connector Configs)

Dưới đây là các cấu hình của source connector.

### `name`

Tên duy nhất toàn cục dùng cho connector này.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | |
| Giá trị hợp lệ | `non-empty string without ISO control characters` |
| Mức quan trọng | `high` |

### `connector.class`

Tên hoặc bí danh của class cho connector này. Phải là subclass của org.apache.kafka.connect.connector.Connector. Nếu connector là org.apache.kafka.connect.file.FileStreamSinkConnector, bạn có thể chỉ định tên đầy đủ này, hoặc dùng "FileStreamSink" hay "FileStreamSinkConnector" để cấu hình ngắn gọn hơn một chút.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | |
| Giá trị hợp lệ | |
| Mức quan trọng | `high` |

### `connector.plugin.version`

Phiên bản của connector.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `null` |
| Giá trị hợp lệ | `org.apache.kafka.connect.runtime.ConnectorConfig$PluginVersionValidator@2cdf8d8a` |
| Mức quan trọng | `medium` |

### `tasks.max`

Số task tối đa dùng cho connector này.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `1` |
| Giá trị hợp lệ | `[1,...]` |
| Mức quan trọng | `high` |

### `tasks.max.enforce`

(Deprecated) Có buộc connector tuân thủ thuộc tính tasks.max hay không. Mặc định, connector sinh ra quá nhiều task sẽ thất bại, và các tập task hiện có vượt quá thuộc tính tasks.max cũng sẽ bị đánh dấu thất bại. Nếu thuộc tính này được đặt là false, connector sẽ được phép sinh nhiều hơn số task tối đa, và các tập task hiện có vượt quá tasks.max sẽ được phép chạy. Thuộc tính này đã bị deprecated và sẽ bị loại bỏ trong một bản phát hành major sắp tới.

| | |
|---|---|
| Kiểu | `boolean` |
| Mặc định | `true` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `key.converter`

Class converter dùng để chuyển đổi giữa định dạng của Kafka Connect và dạng serialize được ghi vào Kafka. Nó điều khiển định dạng của key trong các message được ghi vào hoặc đọc từ Kafka; và vì độc lập với connector, nó cho phép mọi connector làm việc với mọi định dạng serialization. Ví dụ các định dạng phổ biến gồm JSON và Avro.

| | |
|---|---|
| Kiểu | `class` |
| Mặc định | `null` |
| Giá trị hợp lệ | `A concrete subclass of org.apache.kafka.connect.storage.Converter, A class with a public, no-argument constructor` |
| Mức quan trọng | `low` |

### `key.converter.plugin.version`

Phiên bản của key converter.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `null` |
| Giá trị hợp lệ | `org.apache.kafka.connect.runtime.ConnectorConfig$PluginVersionValidator@30946e09` |
| Mức quan trọng | `low` |

### `value.converter`

Class converter dùng để chuyển đổi giữa định dạng của Kafka Connect và dạng serialize được ghi vào Kafka. Nó điều khiển định dạng của value trong các message được ghi vào hoặc đọc từ Kafka; và vì độc lập với connector, nó cho phép mọi connector làm việc với mọi định dạng serialization. Ví dụ các định dạng phổ biến gồm JSON và Avro.

| | |
|---|---|
| Kiểu | `class` |
| Mặc định | `null` |
| Giá trị hợp lệ | `A concrete subclass of org.apache.kafka.connect.storage.Converter, A class with a public, no-argument constructor` |
| Mức quan trọng | `low` |

### `value.converter.plugin.version`

Phiên bản của value converter.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `null` |
| Giá trị hợp lệ | `org.apache.kafka.connect.runtime.ConnectorConfig$PluginVersionValidator@5cb0d902` |
| Mức quan trọng | `low` |

### `header.converter`

Class HeaderConverter dùng để chuyển đổi giữa định dạng của Kafka Connect và dạng serialize được ghi vào Kafka. Nó điều khiển định dạng của giá trị header trong các message được ghi vào hoặc đọc từ Kafka; và vì độc lập với connector, nó cho phép mọi connector làm việc với mọi định dạng serialization. Ví dụ các định dạng phổ biến gồm JSON và Avro. Mặc định, SimpleHeaderConverter được dùng để serialize giá trị header thành chuỗi và deserialize chúng bằng cách suy ra schema.

| | |
|---|---|
| Kiểu | `class` |
| Mặc định | `null` |
| Giá trị hợp lệ | `A concrete subclass of org.apache.kafka.connect.storage.HeaderConverter, A class with a public, no-argument constructor` |
| Mức quan trọng | `low` |

### `header.converter.plugin.version`

Phiên bản của header converter.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `null` |
| Giá trị hợp lệ | `org.apache.kafka.connect.runtime.ConnectorConfig$PluginVersionValidator@46fbb2c1` |
| Mức quan trọng | `low` |

### `config.action.reload`

Hành động Connect nên thực hiện với connector khi thay đổi trong các external configuration provider dẫn tới thay đổi thuộc tính cấu hình của connector. Giá trị 'none' nghĩa là Connect sẽ không làm gì. Giá trị 'restart' nghĩa là Connect sẽ khởi động lại/nạp lại connector với các thuộc tính cấu hình đã cập nhật. Việc khởi động lại thực tế có thể được lên lịch vào thời điểm sau nếu external configuration provider cho biết một giá trị cấu hình sẽ hết hạn trong tương lai.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `restart` |
| Giá trị hợp lệ | `[none, restart]` |
| Mức quan trọng | `low` |

### `transforms`

Các bí danh (alias) cho những transformation sẽ được áp dụng lên record.

| | |
|---|---|
| Kiểu | `list` |
| Mặc định | `""` |
| Giá trị hợp lệ | `non-null string, unique transformation aliases` |
| Mức quan trọng | `low` |

### `predicates`

Các bí danh cho những predicate được dùng bởi transformation.

| | |
|---|---|
| Kiểu | `list` |
| Mặc định | `""` |
| Giá trị hợp lệ | `non-null string, unique predicate aliases` |
| Mức quan trọng | `low` |

### `errors.retry.timeout`

Thời gian tối đa, tính bằng mili giây, mà một thao tác thất bại sẽ được thử lại. Mặc định là 0, nghĩa là không thử lại. Dùng -1 để thử lại vô hạn.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `0` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `errors.retry.delay.max.ms`

Khoảng thời gian tối đa, tính bằng mili giây, giữa các lần thử lại liên tiếp. Khi đạt giới hạn này, jitter sẽ được thêm vào độ trễ để tránh hiện tượng thundering herd.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `60000 (1 minute)` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `errors.tolerance`

Hành vi chấp nhận lỗi (tolerate) trong lúc connector hoạt động. 'none' là giá trị mặc định, nghĩa là mọi lỗi sẽ khiến task của connector thất bại ngay lập tức; 'all' đổi hành vi thành bỏ qua các record có vấn đề.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `none` |
| Giá trị hợp lệ | `[none, all]` |
| Mức quan trọng | `medium` |

### `errors.log.enable`

Nếu là true, ghi mỗi lỗi cùng chi tiết về thao tác thất bại và record có vấn đề vào log ứng dụng của Connect. Mặc định là 'false', để chỉ những lỗi không được chấp nhận mới bị báo cáo.

| | |
|---|---|
| Kiểu | `boolean` |
| Mặc định | `false` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `errors.log.include.messages`

Có đưa vào log record Connect gây ra lỗi hay không. Với sink record, topic, partition, offset và timestamp sẽ được ghi log. Với source record, key và value (cùng schema của chúng), mọi header, cùng timestamp, Kafka topic, Kafka partition, source partition và source offset sẽ được ghi log. Mặc định là 'false', để ngăn key, value và header của record bị ghi vào file log.

| | |
|---|---|
| Kiểu | `boolean` |
| Mặc định | `false` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `topic.creation.groups`

Các nhóm cấu hình cho những topic do source connector tạo ra.

| | |
|---|---|
| Kiểu | `list` |
| Mặc định | `""` |
| Giá trị hợp lệ | `non-null string, unique topic creation groups` |
| Mức quan trọng | `low` |

### `exactly.once.support`

Các giá trị được phép là requested, required. Nếu đặt là "required", buộc thực hiện kiểm tra trước (preflight check) cho connector để đảm bảo nó có thể cung cấp ngữ nghĩa exactly-once với cấu hình đã cho. Một số connector có khả năng cung cấp ngữ nghĩa exactly-once nhưng không báo cho Connect biết rằng chúng hỗ trợ điều này; khi đó, cần tham khảo kỹ tài liệu của connector trước khi tạo nó, và giá trị của thuộc tính này nên đặt là "requested". Ngoài ra, nếu giá trị là "required" nhưng worker thực hiện kiểm tra trước lại chưa bật hỗ trợ exactly-once cho source connector, các request tạo hoặc kiểm tra connector sẽ thất bại.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `requested` |
| Giá trị hợp lệ | `(case insensitive) [REQUIRED, REQUESTED]` |
| Mức quan trọng | `medium` |

### `transaction.boundary`

Các giá trị được phép: poll, interval, connector. Nếu đặt là 'poll', một producer transaction mới sẽ được bắt đầu và commit cho mỗi batch record mà mỗi task của connector này cung cấp cho Connect. Nếu đặt là 'connector', sẽ dựa vào ranh giới transaction do connector định nghĩa; lưu ý rằng không phải connector nào cũng có khả năng tự định nghĩa ranh giới transaction, và khi đó, mọi nỗ lực khởi tạo connector với giá trị này sẽ thất bại. Cuối cùng, nếu đặt là 'interval', transaction chỉ được commit sau khi một khoảng thời gian do người dùng định nghĩa trôi qua.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `poll` |
| Giá trị hợp lệ | `(case insensitive) [INTERVAL, POLL, CONNECTOR]` |
| Mức quan trọng | `medium` |

### `transaction.boundary.interval.ms`

Nếu 'transaction.boundary' được đặt là 'interval', xác định khoảng thời gian giữa các lần commit producer transaction của các task thuộc connector. Nếu không đặt, mặc định lấy giá trị của thuộc tính cấp worker 'offset.flush.interval.ms'. Không có tác dụng nếu chỉ định transaction.boundary khác.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `null` |
| Giá trị hợp lệ | `[0,...]` |
| Mức quan trọng | `low` |

### `offsets.storage.topic`

Tên của một topic offset riêng dùng cho connector này. Nếu để trống hoặc không chỉ định, tên topic offset toàn cục của worker sẽ được dùng. Nếu được chỉ định, topic offset sẽ được tạo nếu chưa tồn tại trên Kafka cluster mà connector này nhắm tới (cluster này có thể khác với cluster dùng cho topic offset toàn cục của worker, nếu thuộc tính bootstrap.servers của producer thuộc connector đã được ghi đè so với của worker). Chỉ áp dụng ở chế độ distributed; ở chế độ standalone, đặt thuộc tính này không có tác dụng.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `null` |
| Giá trị hợp lệ | `non-empty string` |
| Mức quan trọng | `low` |

## Cấu hình Sink Connector (Sink Connector Configs)

Dưới đây là các cấu hình của sink connector.

### `name`

Tên duy nhất toàn cục dùng cho connector này.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | |
| Giá trị hợp lệ | `non-empty string without ISO control characters` |
| Mức quan trọng | `high` |

### `connector.class`

Tên hoặc bí danh của class cho connector này. Phải là subclass của org.apache.kafka.connect.connector.Connector. Nếu connector là org.apache.kafka.connect.file.FileStreamSinkConnector, bạn có thể chỉ định tên đầy đủ này, hoặc dùng "FileStreamSink" hay "FileStreamSinkConnector" để cấu hình ngắn gọn hơn một chút.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | |
| Giá trị hợp lệ | |
| Mức quan trọng | `high` |

### `connector.plugin.version`

Phiên bản của connector.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `null` |
| Giá trị hợp lệ | `org.apache.kafka.connect.runtime.ConnectorConfig$PluginVersionValidator@3eb07fd3` |
| Mức quan trọng | `medium` |

### `tasks.max`

Số task tối đa dùng cho connector này.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `1` |
| Giá trị hợp lệ | `[1,...]` |
| Mức quan trọng | `high` |

### `topics`

Danh sách các topic cần tiêu thụ, phân tách bằng dấu phẩy.

| | |
|---|---|
| Kiểu | `list` |
| Mặc định | `""` |
| Giá trị hợp lệ | |
| Mức quan trọng | `high` |

### `topics.regex`

Biểu thức chính quy (regex) chỉ định các topic cần tiêu thụ. Bên dưới, regex được biên dịch thành một `java.util.regex.Pattern`. Chỉ nên chỉ định một trong hai: topics hoặc topics.regex.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `""` |
| Giá trị hợp lệ | `valid regex` |
| Mức quan trọng | `high` |

### `tasks.max.enforce`

(Deprecated) Có buộc connector tuân thủ thuộc tính tasks.max hay không. Mặc định, connector sinh ra quá nhiều task sẽ thất bại, và các tập task hiện có vượt quá thuộc tính tasks.max cũng sẽ bị đánh dấu thất bại. Nếu thuộc tính này được đặt là false, connector sẽ được phép sinh nhiều hơn số task tối đa, và các tập task hiện có vượt quá tasks.max sẽ được phép chạy. Thuộc tính này đã bị deprecated và sẽ bị loại bỏ trong một bản phát hành major sắp tới.

| | |
|---|---|
| Kiểu | `boolean` |
| Mặc định | `true` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `key.converter`

Class converter dùng để chuyển đổi giữa định dạng của Kafka Connect và dạng serialize được ghi vào Kafka. Nó điều khiển định dạng của key trong các message được ghi vào hoặc đọc từ Kafka; và vì độc lập với connector, nó cho phép mọi connector làm việc với mọi định dạng serialization. Ví dụ các định dạng phổ biến gồm JSON và Avro.

| | |
|---|---|
| Kiểu | `class` |
| Mặc định | `null` |
| Giá trị hợp lệ | `A concrete subclass of org.apache.kafka.connect.storage.Converter, A class with a public, no-argument constructor` |
| Mức quan trọng | `low` |

### `key.converter.plugin.version`

Phiên bản của key converter.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `null` |
| Giá trị hợp lệ | `org.apache.kafka.connect.runtime.ConnectorConfig$PluginVersionValidator@446cdf90` |
| Mức quan trọng | `low` |

### `value.converter`

Class converter dùng để chuyển đổi giữa định dạng của Kafka Connect và dạng serialize được ghi vào Kafka. Nó điều khiển định dạng của value trong các message được ghi vào hoặc đọc từ Kafka; và vì độc lập với connector, nó cho phép mọi connector làm việc với mọi định dạng serialization. Ví dụ các định dạng phổ biến gồm JSON và Avro.

| | |
|---|---|
| Kiểu | `class` |
| Mặc định | `null` |
| Giá trị hợp lệ | `A concrete subclass of org.apache.kafka.connect.storage.Converter, A class with a public, no-argument constructor` |
| Mức quan trọng | `low` |

### `value.converter.plugin.version`

Phiên bản của value converter.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `null` |
| Giá trị hợp lệ | `org.apache.kafka.connect.runtime.ConnectorConfig$PluginVersionValidator@799f7e29` |
| Mức quan trọng | `low` |

### `header.converter`

Class HeaderConverter dùng để chuyển đổi giữa định dạng của Kafka Connect và dạng serialize được ghi vào Kafka. Nó điều khiển định dạng của giá trị header trong các message được ghi vào hoặc đọc từ Kafka; và vì độc lập với connector, nó cho phép mọi connector làm việc với mọi định dạng serialization. Ví dụ các định dạng phổ biến gồm JSON và Avro. Mặc định, SimpleHeaderConverter được dùng để serialize giá trị header thành chuỗi và deserialize chúng bằng cách suy ra schema.

| | |
|---|---|
| Kiểu | `class` |
| Mặc định | `null` |
| Giá trị hợp lệ | `A concrete subclass of org.apache.kafka.connect.storage.HeaderConverter, A class with a public, no-argument constructor` |
| Mức quan trọng | `low` |

### `header.converter.plugin.version`

Phiên bản của header converter.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `null` |
| Giá trị hợp lệ | `org.apache.kafka.connect.runtime.ConnectorConfig$PluginVersionValidator@4b85612c` |
| Mức quan trọng | `low` |

### `config.action.reload`

Hành động Connect nên thực hiện với connector khi thay đổi trong các external configuration provider dẫn tới thay đổi thuộc tính cấu hình của connector. Giá trị 'none' nghĩa là Connect sẽ không làm gì. Giá trị 'restart' nghĩa là Connect sẽ khởi động lại/nạp lại connector với các thuộc tính cấu hình đã cập nhật. Việc khởi động lại thực tế có thể được lên lịch vào thời điểm sau nếu external configuration provider cho biết một giá trị cấu hình sẽ hết hạn trong tương lai.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `restart` |
| Giá trị hợp lệ | `[none, restart]` |
| Mức quan trọng | `low` |

### `transforms`

Các bí danh (alias) cho những transformation sẽ được áp dụng lên record.

| | |
|---|---|
| Kiểu | `list` |
| Mặc định | `""` |
| Giá trị hợp lệ | `non-null string, unique transformation aliases` |
| Mức quan trọng | `low` |

### `predicates`

Các bí danh cho những predicate được dùng bởi transformation.

| | |
|---|---|
| Kiểu | `list` |
| Mặc định | `""` |
| Giá trị hợp lệ | `non-null string, unique predicate aliases` |
| Mức quan trọng | `low` |

### `errors.retry.timeout`

Thời gian tối đa, tính bằng mili giây, mà một thao tác thất bại sẽ được thử lại. Mặc định là 0, nghĩa là không thử lại. Dùng -1 để thử lại vô hạn.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `0` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `errors.retry.delay.max.ms`

Khoảng thời gian tối đa, tính bằng mili giây, giữa các lần thử lại liên tiếp. Khi đạt giới hạn này, jitter sẽ được thêm vào độ trễ để tránh hiện tượng thundering herd.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `60000 (1 minute)` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `errors.tolerance`

Hành vi chấp nhận lỗi (tolerate) trong lúc connector hoạt động. 'none' là giá trị mặc định, nghĩa là mọi lỗi sẽ khiến task của connector thất bại ngay lập tức; 'all' đổi hành vi thành bỏ qua các record có vấn đề.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `none` |
| Giá trị hợp lệ | `[none, all]` |
| Mức quan trọng | `medium` |

### `errors.log.enable`

Nếu là true, ghi mỗi lỗi cùng chi tiết về thao tác thất bại và record có vấn đề vào log ứng dụng của Connect. Mặc định là 'false', để chỉ những lỗi không được chấp nhận mới bị báo cáo.

| | |
|---|---|
| Kiểu | `boolean` |
| Mặc định | `false` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `errors.log.include.messages`

Có đưa vào log record Connect gây ra lỗi hay không. Với sink record, topic, partition, offset và timestamp sẽ được ghi log. Với source record, key và value (cùng schema của chúng), mọi header, cùng timestamp, Kafka topic, Kafka partition, source partition và source offset sẽ được ghi log. Mặc định là 'false', để ngăn key, value và header của record bị ghi vào file log.

| | |
|---|---|
| Kiểu | `boolean` |
| Mặc định | `false` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `errors.deadletterqueue.topic.name`

Tên topic dùng làm dead letter queue (DLQ) cho các message gây lỗi khi được xử lý bởi sink connector này, hoặc bởi các transformation hay converter của nó. Mặc định tên topic để trống, nghĩa là không có message nào được ghi vào DLQ.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `""` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `errors.deadletterqueue.topic.replication.factor`

Replication factor dùng để tạo topic dead letter queue khi topic đó chưa tồn tại.

| | |
|---|---|
| Kiểu | `short` |
| Mặc định | `3` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `errors.deadletterqueue.context.headers.enable`

Nếu là true, thêm các header chứa ngữ cảnh lỗi vào những message được ghi vào dead letter queue. Để tránh xung đột với header của record gốc, mọi key của header ngữ cảnh lỗi sẽ bắt đầu bằng `__connect.errors.`

| | |
|---|---|
| Kiểu | `boolean` |
| Mặc định | `false` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

---

Trang trước: [Cấu hình Consumer](05-consumer-configs.md) · Trang tiếp theo: [Cấu hình Kafka Streams](07-kafka-streams-configs.md)

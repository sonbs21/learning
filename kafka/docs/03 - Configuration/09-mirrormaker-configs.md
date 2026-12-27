# Cấu hình MirrorMaker (MirrorMaker Configs)

> Tài liệu tham khảo cấu hình Kafka MirrorMaker.
>
> Nguồn: <https://kafka.apache.org/44/configuration/mirrormaker-configs/> (Apache Kafka 4.4, Apache License 2.0)

Dưới đây là cấu hình của các connector tạo nên MirrorMaker 2.

> **Ghi chú của người dịch:** Bốn bảng dưới được chuyển từ các bảng sinh tự động [mirror_connector_config.html](https://kafka.apache.org/44/generated/mirror_connector_config.html), [mirror_source_config.html](https://kafka.apache.org/44/generated/mirror_source_config.html), [mirror_checkpoint_config.html](https://kafka.apache.org/44/generated/mirror_checkpoint_config.html) và [mirror_heartbeat_config.html](https://kafka.apache.org/44/generated/mirror_heartbeat_config.html), giữ nguyên thứ tự gốc. Tên cấu hình, giá trị và tên class giữ nguyên. Ô "Mặc định" để trống nghĩa là cấu hình này không có giá trị mặc định. Các cấu hình có mô tả giống hệt các trang cấu hình trước dùng chung bản dịch.

## Cấu hình chung của MirrorMaker (MirrorMaker Common Configs)

Dưới đây là các cấu hình chung áp dụng cho cả ba connector.

### `source.cluster.alias`

Bí danh (alias) của source cluster.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | |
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

### `target.cluster.alias`

Bí danh của target cluster. Dùng trong việc báo cáo metrics.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `target` |
| Giá trị hợp lệ | |
| Mức quan trọng | `high` |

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

### `admin.timeout.ms`

Timeout cho các tác vụ quản trị, ví dụ phát hiện topic mới.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `60000 (1 minute)` |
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

### `enabled`

Có replicate từ source sang target (source->target) hay không.

| | |
|---|---|
| Kiểu | `boolean` |
| Mặc định | `true` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `forwarding.admin.class`

Class kế thừa ForwardingAdmin để định nghĩa việc quản lý tài nguyên cluster tuỳ chỉnh (topic, config, v.v.). Class phải có constructor với chữ ký `(Map config)`, được dùng để cấu hình một KafkaAdminClient và cũng có thể dùng để cấu hình client cho các hệ thống bên ngoài nếu cần.

| | |
|---|---|
| Kiểu | `class` |
| Mặc định | `org.apache.kafka.clients.admin.ForwardingAdmin` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `metric.reporters`

Danh sách các class dùng làm metrics reporter. Hiện thực interface `org.apache.kafka.common.metrics.MetricsReporter` cho phép cắm các class sẽ được thông báo khi có metric mới được tạo. Khi đặt reporter tuỳ chỉnh mà vẫn cần `org.apache.kafka.common.metrics.JmxReporter`, phải thêm nó vào danh sách một cách tường minh.

| | |
|---|---|
| Kiểu | `list` |
| Mặc định | `org.apache.kafka.common.metrics.JmxReporter` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `replication.policy.class`

Class định nghĩa quy ước đặt tên cho remote topic.

| | |
|---|---|
| Kiểu | `class` |
| Mặc định | `org.apache.kafka.connect.mirror.DefaultReplicationPolicy` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `replication.policy.internal.topic.separator.enabled`

Có dùng replication.policy.separator để điều khiển tên các topic dùng cho checkpoint và offset sync hay không. Mặc định, separator tuỳ chỉnh được dùng trong tên các topic này; tuy nhiên, nếu nâng cấp MirrorMaker 2 từ các phiên bản cũ chưa cho phép tuỳ chỉnh tên các topic này, có thể cần đặt thuộc tính này là 'false' để tiếp tục dùng tên cũ cho các topic đó.

| | |
|---|---|
| Kiểu | `boolean` |
| Mặc định | `true` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `replication.policy.separator`

Ký tự phân tách (separator) dùng trong quy ước đặt tên remote topic.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `.` |
| Giá trị hợp lệ | |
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

### `ssl.cipher.suites`

Danh sách các cipher suite. Cipher suite là một tổ hợp có tên của các thuật toán xác thực, mã hoá, MAC và trao đổi khoá, dùng để thương lượng các thiết lập bảo mật cho một kết nối mạng dùng giao thức TLS hoặc SSL. Mặc định, mọi cipher suite có sẵn đều được hỗ trợ.

| | |
|---|---|
| Kiểu | `list` |
| Mặc định | `""` |
| Giá trị hợp lệ | |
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
| Giá trị hợp lệ | `org.apache.kafka.connect.runtime.ConnectorConfig$PluginVersionValidator@66cd51c3` |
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
| Giá trị hợp lệ | `org.apache.kafka.connect.runtime.ConnectorConfig$PluginVersionValidator@4dcbadb4` |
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
| Giá trị hợp lệ | `org.apache.kafka.connect.runtime.ConnectorConfig$PluginVersionValidator@4e515669` |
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
| Giá trị hợp lệ | `org.apache.kafka.connect.runtime.ConnectorConfig$PluginVersionValidator@17d10166` |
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

## Cấu hình MirrorMaker Source (MirrorMaker Source Configs)

Dưới đây là cấu hình của source connector của MirrorMaker 2, dùng để replicate topic.

### `config.properties.exclude`

Các thuộc tính cấu hình topic không nên được replicate. Hỗ trợ tên thuộc tính và regex, phân tách bằng dấu phẩy.

| | |
|---|---|
| Kiểu | `list` |
| Mặc định | `follower.replication.throttled.replicas,leader.replication.throttled.replicas,message.timestamp.difference.max.ms,log.message.timestamp.before.max.ms,log.message.timestamp.after.max.ms,message.timestamp.type,unclean.leader.election.enable,min.insync.replicas` |
| Giá trị hợp lệ | |
| Mức quan trọng | `high` |

### `topics`

Các topic cần replicate. Hỗ trợ tên topic và regex, phân tách bằng dấu phẩy.

| | |
|---|---|
| Kiểu | `list` |
| Mặc định | `.*` |
| Giá trị hợp lệ | |
| Mức quan trọng | `high` |

### `topics.exclude`

Các topic bị loại trừ. Hỗ trợ tên topic và regex, phân tách bằng dấu phẩy. Loại trừ được ưu tiên hơn bao gồm.

| | |
|---|---|
| Kiểu | `list` |
| Mặc định | `mm2.*\.internal,.*\.replica,__.*` |
| Giá trị hợp lệ | |
| Mức quan trọng | `high` |

### `config.property.filter.class`

ConfigPropertyFilter cần dùng. Chọn ra các thuộc tính cấu hình topic sẽ được replicate.

| | |
|---|---|
| Kiểu | `class` |
| Mặc định | `org.apache.kafka.connect.mirror.DefaultConfigPropertyFilter` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `consumer.poll.timeout.ms`

Timeout khi poll source cluster.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `1000 (1 second)` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `emit.offset-syncs.enabled`

Có lưu offset mới của các record đã replicate vào topic offset-syncs hay không. MirrorCheckpointConnector sẽ không thể đồng bộ offset của group hoặc phát checkpoint nếu emit.checkpoints.enabled và/hoặc sync.group.offsets.enabled được bật trong khi emit.offset-syncs.enabled bị tắt.

| | |
|---|---|
| Kiểu | `boolean` |
| Mặc định | `true` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `heartbeats.replication.enabled`

Có replicate các topic heartbeats ngay cả khi bộ lọc topic không bao gồm chúng hay không. Nếu đặt là true, các topic heartbeats được replication policy nhận diện sẽ luôn được replicate, bất kể cấu hình bộ lọc topic. Nếu đặt là false, topic heartbeats chỉ được replicate nếu bộ lọc topic cho phép.

| | |
|---|---|
| Kiểu | `boolean` |
| Mặc định | `true` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `metric.names.formats`

Đã deprecated. Định dạng tên khi phát metrics. Giá trị hợp lệ là legacy và new. Khi đặt là legacy, metrics có tên dạng `kafka.connect.mirror:type=MirrorSourceConnector,source={SOURCE},target={TARGET},topic={TOPIC},partition={PARTITION}`. Khi đặt là new, metrics có tên dạng `kafka.connect:type=plugins,connector={CONNECTOR},task={TASK},source={SOURCE},target={TARGET},topic={TOPIC},partition={PARTITION}`. Khi đặt là "legacy,new", connector sẽ phát metrics với cả hai tên; điều này hữu ích khi chuyển sang định dạng mới, nhưng làm gấp đôi lượng metrics được phát ra.

Trong Kafka 5.0, định dạng legacy và cấu hình này sẽ bị loại bỏ, và metrics sẽ luôn dùng tên mới.

| | |
|---|---|
| Kiểu | `list` |
| Mặc định | `legacy` |
| Giá trị hợp lệ | `[legacy, new]` |
| Mức quan trọng | `low` |

### `offset-syncs.topic.location`

Vị trí (source/target) của topic offset-syncs.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `source` |
| Giá trị hợp lệ | `[source, target]` |
| Mức quan trọng | `low` |

### `offset-syncs.topic.replication.factor`

Replication factor cho topic offset-syncs.

| | |
|---|---|
| Kiểu | `short` |
| Mặc định | `3` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `offset.lag.max`

Định nghĩa ngưỡng độ trễ tối đa (downstream offset - downstream offset đã đồng bộ gần nhất) trước khi MirrorSourceTask sinh một record offset-sync (ánh xạ offset upstream-downstream) trong lúc replicate partition. Trên thực tế: đặt giá trị này là 100 sẽ sinh một offset-sync ít nhất sau mỗi 100 record. Giảm giá trị này làm tăng độ chính xác của các checkpoint offset consumer do MirrorCheckpointTask tạo ra dựa trên offset-sync. Điều này đặc biệt có lợi cho các consumer có độ trễ thấp đang đọc ở cuối topic. Ngược lại, khi consumer hoạt động với độ trễ cao, độ chính xác của checkpoint có thể giảm do các tối ưu nội bộ. Đặt giá trị này là 0 sẽ buộc sinh một offset-sync cho mọi record được replicate. Dù điều này tối đa hoá độ chính xác, nó có thể gây overhead về hiệu năng và lưu trữ với các topic có throughput cao. Giá trị cao hơn có thể giảm dung lượng của topic offset-sync, nhưng có thể dẫn tới trùng lặp record quá mức (consumer xử lý lại) khi failover. Số partition * offset.lag.max = Số record trùng lặp xấp xỉ (giá trị thực tế có thể thấp hơn hoặc thậm chí cao hơn tuỳ thời điểm và độ trễ của consumer).

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `100` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `refresh.topics.enabled`

Có định kỳ kiểm tra topic và partition mới hay không.

| | |
|---|---|
| Kiểu | `boolean` |
| Mặc định | `true` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `refresh.topics.interval.seconds`

Tần suất làm mới danh sách topic.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `600` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `replication.factor`

Replication factor cho các remote topic mới được tạo.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `2` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `sync.topic.acls.enabled`

Có định kỳ cấu hình ACL của remote topic cho khớp với topic upstream tương ứng hay không.

| | |
|---|---|
| Kiểu | `boolean` |
| Mặc định | `true` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `sync.topic.acls.interval.seconds`

Tần suất đồng bộ ACL của topic.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `600` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `sync.topic.configs.enabled`

Có định kỳ cấu hình remote topic cho khớp với topic upstream tương ứng hay không.

| | |
|---|---|
| Kiểu | `boolean` |
| Mặc định | `true` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `sync.topic.configs.interval.seconds`

Tần suất đồng bộ cấu hình topic.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `600` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `topic.filter.class`

TopicFilter cần dùng. Chọn ra các topic sẽ được replicate.

| | |
|---|---|
| Kiểu | `class` |
| Mặc định | `org.apache.kafka.connect.mirror.DefaultTopicFilter` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

## Cấu hình MirrorMaker Checkpoint (MirrorMaker Checkpoint Configs)

Dưới đây là cấu hình của checkpoint connector của MirrorMaker 2, dùng để phát các checkpoint offset của consumer.

### `groups`

Các consumer group cần replicate. Hỗ trợ group ID và regex, phân tách bằng dấu phẩy.

| | |
|---|---|
| Kiểu | `list` |
| Mặc định | `.*` |
| Giá trị hợp lệ | |
| Mức quan trọng | `high` |

### `groups.exclude`

Các group bị loại trừ. Hỗ trợ group ID và regex, phân tách bằng dấu phẩy. Loại trừ được ưu tiên hơn bao gồm.

| | |
|---|---|
| Kiểu | `list` |
| Mặc định | `console-consumer-.*,connect-.*,__.*` |
| Giá trị hợp lệ | |
| Mức quan trọng | `high` |

### `checkpoints.topic.replication.factor`

Replication factor cho topic checkpoints.

| | |
|---|---|
| Kiểu | `short` |
| Mặc định | `3` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `consumer.poll.timeout.ms`

Timeout khi poll source cluster.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `1000 (1 second)` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `emit.checkpoints.enabled`

Có replicate offset của consumer sang target cluster hay không.

| | |
|---|---|
| Kiểu | `boolean` |
| Mặc định | `true` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `emit.checkpoints.interval.seconds`

Tần suất phát checkpoint.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `60` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `group.filter.class`

GroupFilter cần dùng. Chọn ra các consumer group sẽ được replicate.

| | |
|---|---|
| Kiểu | `class` |
| Mặc định | `org.apache.kafka.connect.mirror.DefaultGroupFilter` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `metric.names.formats`

Đã deprecated. Định dạng tên khi phát metrics. Giá trị hợp lệ là legacy và new. Khi đặt là legacy, metrics có tên dạng `kafka.connect.mirror:type=MirrorCheckpointConnector,source={SOURCE},target={TARGET},group={GROUP},topic={TOPIC},partition={PARTITION}`. Khi đặt là new, metrics có tên dạng `kafka.connect:type=plugins,connector={CONNECTOR},task={TASK},source={SOURCE},target={TARGET},group={GROUP},topic={TOPIC},partition={PARTITION}`. Khi đặt là "legacy,new", connector sẽ phát metrics với cả hai tên; điều này hữu ích khi chuyển sang định dạng mới, nhưng làm gấp đôi lượng metrics được phát ra.

Trong Kafka 5.0, định dạng legacy và cấu hình này sẽ bị loại bỏ, và metrics sẽ luôn dùng tên mới.

| | |
|---|---|
| Kiểu | `list` |
| Mặc định | `legacy` |
| Giá trị hợp lệ | `[legacy, new]` |
| Mức quan trọng | `low` |

### `offset-syncs.topic.location`

Vị trí (source/target) của topic offset-syncs.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `source` |
| Giá trị hợp lệ | `[source, target]` |
| Mức quan trọng | `low` |

### `refresh.groups.enabled`

Có định kỳ kiểm tra consumer group mới hay không.

| | |
|---|---|
| Kiểu | `boolean` |
| Mặc định | `true` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `refresh.groups.interval.seconds`

Tần suất làm mới danh sách group.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `600` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `sync.group.offsets.enabled`

Có định kỳ ghi các offset đã chuyển đổi (translated offset) vào topic __consumer_offsets ở target cluster hay không, miễn là không có consumer nào đang hoạt động của group đó kết nối tới target cluster.

| | |
|---|---|
| Kiểu | `boolean` |
| Mặc định | `false` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `sync.group.offsets.interval.seconds`

Tần suất đồng bộ offset của consumer group.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `60` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `topic.filter.class`

TopicFilter cần dùng. Chọn ra các topic sẽ được replicate.

| | |
|---|---|
| Kiểu | `class` |
| Mặc định | `org.apache.kafka.connect.mirror.DefaultTopicFilter` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

## Cấu hình MirrorMaker HeartBeat (MirrorMaker HeartBeat Configs)

Dưới đây là cấu hình của heartbeat connector của MirrorMaker 2, dùng để kiểm tra kết nối giữa các connector và các cluster.

### `emit.heartbeats.enabled`

Có phát heartbeat tới target cluster hay không.

| | |
|---|---|
| Kiểu | `boolean` |
| Mặc định | `true` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `emit.heartbeats.interval.seconds`

Tần suất phát heartbeat.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `1` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `heartbeats.topic.replication.factor`

Replication factor cho topic heartbeats.

| | |
|---|---|
| Kiểu | `short` |
| Mặc định | `3` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

---

Trang trước: [Cấu hình Admin](08-admin-configs.md) · Trang tiếp theo: [Thuộc tính hệ thống](10-system-properties.md)

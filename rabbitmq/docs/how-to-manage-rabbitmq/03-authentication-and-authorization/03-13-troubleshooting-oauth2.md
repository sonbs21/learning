# Xử lý sự cố OAuth 2 (Troubleshooting OAuth 2)

> Nguồn: <https://www.rabbitmq.com/docs/troubleshooting-oauth2>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="overview"></a>
## Tổng quan (Overview)

Hướng dẫn này trình bày các lỗi thường gặp nhất khi dùng [OAuth 2.0](./03-02-oauth2.md) và [management plugin](../../how-to-use-rabbitmq/06-plugins/06-01-management.md), cùng cách chẩn đoán chúng.

<a id="troubleshooting-client-connections"></a>
## Xử lý sự cố connection của client (Troubleshooting Client Connections)

### Giới hạn độ dài tối đa của JWT token (Maximum JWT Token Length Limit)

#### Các bước tái hiện (Steps to reproduce)

Client có thể gặp exception vượt giới hạn frame tối đa của giao thức nhắn tin khi kết nối tới một node được cấu hình dùng JWT token để xác thực và phân quyền.

#### Xử lý sự cố (Troubleshooting)

Tùy nội dung được mã hóa, độ dài của JWT token có thể chênh lệch rất nhiều. Các giao thức nhắn tin RabbitMQ hỗ trợ có giới hạn thực tế về độ dài frame tối đa.

Giá trị mặc định thường cao hơn nhiều so với độ dài JWT token có thể gặp trong thực tế, ví dụ với AMQP 0-9-1 và [RabbitMQ Stream Protocol](../../how-to-use-rabbitmq/04-streams/04-01-stream.md), mặc định là 128 kB. Tuy nhiên, có thể ghi đè giới hạn frame tối đa [qua `rabbitmq.conf`](../02-configuration/02-00-configure.md) và qua cấu hình của client library.

Nếu client cung cấp token dài mà giới hạn được cấu hình thấp hơn, connection sẽ bị từ chối với "frame length exceeded", "frame is too large" và các thông báo lỗi tương tự trong [log của server](../02-configuration/02-02-logging.md).

Ví dụ, với AMQP 0-9-1 nó trông như sau:

```
2025-03-15 05:55:21.689185+00:00 [info] <0.2771.0> accepting AMQP connection <0.2771.0> (10.8.121.164:45024 -> 10.8.121.141:5672)
2025-03-15 05:55:24.745906+00:00 [error] <0.2771.0> closing AMQP connection <0.2771.0> (10.8.121.164:45024 -> 10.8.121.141:5672):
2025-03-15 05:55:24.745906+00:00 [error] <0.2771.0> {handshake_error,starting,0,
2025-03-15 05:55:24.745906+00:00 [error] <0.2771.0>                  {amqp_error,frame_error,
2025-03-15 05:55:24.745906+00:00 [error] <0.2771.0>                              "type 1, all octets = <<>>: {frame_too_large,6307,4088}",
2025-03-15 05:55:24.745906+00:00 [error] <0.2771.0>                              none}}
```

Có hai giải pháp:

1. Tăng giá trị `initial_frame_max` trong `rabbitmq.conf`, hoặc `rabbit.initial_frame_max` trong `advanced.config`
2. Giảm kích thước nội dung token, ví dụ bằng cách bỏ một số scope RabbitMQ không dùng, hoặc tối ưu (đơn giản hóa) chúng

#### Tăng giới hạn kích thước frame ban đầu (Increase the Initial Frame Size Limit)

Ví dụ `rabbitmq.conf` sau tăng giới hạn kích thước frame ban đầu lên 8192 byte (từ mặc định 4096 byte):

```ini
initial_frame_max = 8192
```

cùng ví dụ đó với `advanced.config`:

```erl
[
  {rabbit, [
    {initial_frame_max, 8192}
  ]}
].
```

#### Giảm kích thước payload của JWT token (Reduce the JWT Token Payload Size)

Thường có thể giảm kích thước JWT token bằng cách bỏ một số scope RabbitMQ không dùng. Cách khác là tạo một JWT token mới với tập scope hẹp hơn, nhờ đó kích thước nhỏ hơn.

<a id="management-ui"></a>
## Xử lý sự cố OAuth 2 trong management UI (Troubleshooting OAuth 2 in the management UI)

<a id="openid-discovery-endpoint-not-reachable-error"></a>
### Không tới được OpenId Discovery endpoint (OpenId Discovery endpoint not reachable)

#### Các bước tái hiện (Steps to reproduce)

Mở URL gốc của management UI trong trình duyệt. Thay vì nút "Click here to login", bạn thấy thông báo lỗi sau:

```
OAuth resource [rabbitmq] not available. OpenId Discovery endpoint https://<the_issuer_url>/.well-known/openid-configuration not reachable
```

#### Xử lý sự cố (Troubleshooting)

Đây là các nguyên nhân thường gặp nhất:

* Không tới được endpoint, ví dụ có tường lửa chặn truy cập hoặc dịch vụ đích đang ngừng
* Endpoint có [chứng chỉ TLS không được tin cậy](../06-networking/06-02-ssl.md#peer-verification) bởi trình duyệt
* Trình duyệt chặn truy cập vì chính sách [CORS](https://en.wikipedia.org/wiki/Cross-origin_resource_sharing)

Cách nhanh nhất để xác định nguyên nhân gốc là mở console JavaScript của trình duyệt và tìm `net::ERR_`. Các lỗi dễ gặp nhất là:

* `net::ERR_CONNECTION_REFUSED`: endpoint đang ngừng hoặc không tới được
* `net::ERR_CERT_AUTHORITY_INVALID`: [chứng chỉ TLS của endpoint không được tin cậy](../06-networking/06-02-ssl.md#peer-verification) bởi trình duyệt. Để tin cậy chứng chỉ này, bấm vào URL trong thông báo lỗi và làm theo hướng dẫn

Nếu không có lỗi nào khớp `net::ERR`, hãy tìm `CORS`. Nếu có lỗi tương tự như sau

```
Access to fetch at 'https://<the_issuer_url>>/.well-known/openid-configuration' from origin
'<rabbitmq_url_to_management_ui>' has been blocked by CORS policy
```

thì trình duyệt đang chặn phản hồi do endpoint trả về, vì vậy phản hồi không được chuyển tới management UI. Nguyên nhân là chính sách [CORS](https://en.wikipedia.org/wiki/Cross-origin_resource_sharing). Hãy đề nghị quản trị viên của Identity Provider thêm URL của management UI vào danh sách **origin** được phép.

<a id="openid-discovery-endpoint-not-compliant-error"></a>
### OpenId Discovery endpoint không tuân chuẩn (OpenId Discovery endpoint not compliant)

#### Các bước tái hiện (Steps to reproduce)

Mở url gốc của management UI trong trình duyệt. Thay vì nút "Click here to login", bạn thấy thông báo lỗi sau:

```
OAuth resource [rabbitmq] not available. OpenId Discovery endpoint https://<the_issuer_url>/.well-known/openid-configuration not compliant
```

#### Xử lý sự cố (Troubleshooting)

Vấn đề này xảy ra khi endpoint không trả về payload JSON khớp với [OpenId Connect Discovery Configuration](https://openid.net/specs/openid-connect-discovery-1_0.html#ProviderConfig). Các nguyên nhân có thể là:

- Payload do endpoint trả về không tuân chuẩn vì nó rỗng hoặc thiếu thông tin quan trọng. Để xác định nguyên nhân gốc, mở console JavaScript của trình duyệt và tìm một trong các thông báo lỗi có thể gặp sau:
  - `Payload does not contain openid configuration` Lỗi này xảy ra khi payload rỗng hoặc không phải payload JSON.
  - `Missing authorization_endpoint` Lỗi này xảy ra khi thiếu thuộc tính JSON `authorization_endpoint`.
  - `Missing token_endpoint` Lỗi này xảy ra khi thiếu thuộc tính JSON `token_endpoint`.
  - `Missing jwks_uri` Lỗi này xảy ra khi thiếu thuộc tính JSON `jwks_uri`.
- URL sai. Hãy lấy url đúng của OpenId Connect Discovery endpoint từ quản trị viên nhà cung cấp danh tính.

<a id="not-authorized-error"></a>
### Không được phân quyền (Not authorized)

#### Các bước tái hiện (Steps to reproduce)

Mở URL gốc của management UI trong trình duyệt. Bấm nút "Click here to logon" và nhập thông tin xác thực mà nhà cung cấp danh tính yêu cầu.

Bạn được chuyển hướng trở lại management UI với lỗi sau:

```
Not authorized
```

#### Xử lý sự cố (Troubleshooting)

Vấn đề này xảy ra khi token không có đủ scope hoặc quyền để truy cập management UI. Bạn cần ít nhất một trong các scope sau hoặc scope tương đương:

* `rabbitmq.tag:administrator`.
* `rabbitmq.tag:management`.
* `rabbitmq.tag:monitoring`.
* `rabbitmq.tag:policymaker`.

Làm theo các bước sau để biết token mang những scope hoặc quyền nào:

1. Mở công cụ nhà phát triển của trình duyệt (ví dụ trong Chrome hoặc Firefox, bấm chuột phải vào trang và chọn mục *Inspect*)
2. Vào tab *Application*
3. Chọn *Storage* > *Local Storage* ở khung bên trái
4. Bấm vào mục trong cây khớp với URL của management UI
5. Chọn Key *rabbitmq.credentials* ở khung bên phải
6. Sao chép giá trị của nó
7. Vào https://jwt.io
8. Dán giá trị vào trường văn bản *Encoded*
9. Xem trường văn bản *Decoded* của payload
10. Tìm thuộc tính `scope` trong payload của token, hoặc giá trị cấu hình trong `auth_oauth2.additional_scopes_key` nếu có
11. Khi đã tìm thấy đúng thuộc tính scope của token, tìm trong giá trị của nó bất kỳ scope nào liệt kê ở trên. Nếu dùng [auth_oauth2.scope_prefix](./03-02-oauth2.md#scope-prefix), phải tính tới nó: scope sẽ có tên như  `myprefix_tag:administrator`. Nếu dùng [bí danh scope](./03-03-oauth2-examples.md#using-scope-aliases), tìm bí danh scope ánh xạ sang một trong các scope liệt kê ở trên

<a id="openid-discovery-endpoint-bad-certificate"></a>
### Không tới được OpenId Discovery endpoint do chứng chỉ sai (OpenId Discovery endpoint unreachable due to bad certificate)

Vấn đề này không nhất thiết chỉ có ở management UI, nó cũng có thể xảy ra khi một ứng dụng xác thực qua một trong các giao thức nhắn tin. Nó xảy ra khi RabbitMQ phải tải cấu hình OpenId Connect qua url cấu hình trong `auth_oauth2.issuer` mà issuer dùng chứng chỉ wildcard. Nghĩa là thuộc tính CN của chứng chỉ không khớp chính xác tên miền của issuer. Điều này rất phổ biến ở các bản triển khai SaaS.

#### Các bước tái hiện (Steps to reproduce)

1. Mở URL gốc của management UI trong trình duyệt.
2. Bấm "Click here to login".
3. Nhập thông tin xác thực.
4. Bạn được chuyển hướng trở lại RabbitMQ nhưng với lỗi "No Authorized".

#### Xử lý sự cố (Troubleshooting)

1. Mở log của RabbitMQ
2. Tìm `{bad_cert,hostname_check_failed}`
3. Nếu thấy một mục như vậy, nghĩa là RabbitMQ đã thử liên lạc với URL trong `auth_oauth2.issuer` và issuer trình ra một chứng chỉ wildcard
4. Để khắc phục, thêm dòng sau vào `rabbitmq.conf`: `auth_oauth2.https.hostname_verification = wildcard`, hoặc `auth_oauth2.oauth_providers.<my_oauth_provider_name>.https.hostname_verification = wildcard` nếu dùng nhiều nhà cung cấp danh tính

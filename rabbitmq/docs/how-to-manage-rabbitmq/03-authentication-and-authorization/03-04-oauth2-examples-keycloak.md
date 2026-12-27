# Dùng Keycloak làm server OAuth 2.0 (Use Keycloak as OAuth 2.0 server)

> Nguồn: <https://www.rabbitmq.com/docs/oauth2-examples-keycloak>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

Hướng dẫn này giải thích cách thiết lập OAuth 2.0 cho RabbitMQ với Keycloak làm Authorization Server theo các luồng sau:

* Truy cập [management UI](../../how-to-use-rabbitmq/06-plugins/06-01-management.md) qua trình duyệt
* Truy cập HTTP API management
* Xác thực và phân quyền ứng dụng

<a id="keycloak-jwt-payloads"></a>
## Payload JWT của Keycloak (Keycloak JWT payloads)

Keycloak có thể phát hành hai loại payload JWT.

Một loại payload nằm trong [Requesting Party Token](./03-02-oauth2.md#requesting-party-token). RabbitMQ hỗ trợ loại token này và lấy scope từ nó. Bạn không cần cấu hình gì.

Loại payload thứ hai như sau:

```json
{
  "realm_access": {
    "roles": [
      "offline_access",
      "uma_authorization",
      "rabbitmq.tag:management",
    ]
  },
  "resource_access": {
    "account": {
      "roles": [
        "manage-account",
        "manage-account-links",
        "view-profile",
        "rabbitmq.write:*/*"
      ]
    }
  },
  "roles": "rabbitmq.read:*/*",
  "scope": "profile email"
}
```

> **Thông tin (info)**
>
> Nói chính xác, claim `roles` không thuộc các claim chính thức của Keycloak. Nó là claim tùy chỉnh do người dùng cấu hình từ bảng điều khiển quản trị Keycloak.

RabbitMQ không đọc scope từ token này trừ khi bạn cấu hình như vậy. Ví dụ, để cấu hình RabbitMQ lấy scope từ `roles` dưới claim `realm_access`, thêm biến cấu hình sau:

```json
auth_oauth2.additional_scopes_key = realm_access.roles
```

Để cấu hình RabbitMQ đọc thêm từ claim `resource_access`, sửa cấu hình trên như sau:

```json
auth_oauth2.additional_scopes_key = realm_access.roles resource_access.account.roles
```

Cuối cùng, nếu cũng muốn dùng scope trong claim `roles`, sửa cấu hình trên:

```json
auth_oauth2.additional_scopes_key = roles realm_access.roles resource_access.account.roles
```

RabbitMQ đọc scope từ mọi nguồn đó.

<a id="prerequisites-to-follow-this-guide"></a>
## Điều kiện tiên quyết để làm theo hướng dẫn (Prerequisites to follow this guide)

* Docker
* make
* Bản clone cục bộ của [repository GitHub](https://github.com/rabbitmq/rabbitmq-oauth2-tutorial/tree/next), nhánh `next`, chứa mọi file cấu hình và script dùng trong ví dụ này
* Thêm mục sau vào `/etc/hosts`:

  ```console
  localhost keycloak rabbitmq
  ```

<a id="deploy-keycloak"></a>
## Triển khai Keycloak (Deploy Keycloak)

1. Trước hết, triển khai Keycloak. Nó được cấu hình sẵn mọi scope, user và client cần thiết.

2. Khởi động server Keycloak bằng cách chạy:

   ```bash
   make start-keycloak
   ```

Có một realm Keycloak riêng tên `Test` được cấu hình như sau:

* Một khóa ký [rsa](https://keycloak:8443/admin/master/console/#/test/realm-settings/keys). Dùng `admin`:`admin` khi được hỏi thông tin xác thực để vào trang quản trị Keycloak
* Một [rsa provider](https://keycloak:8443/admin/master/console/#/test/realm-settings/keys/providers)
* Ba client: `rabbitmq-client-code` cho management UI của RabbitMQ, `mgt_api_client` để truy cập qua management API và `producer` để truy cập qua giao thức AMQP.

<a id="start-rabbitmq"></a>
## Khởi động RabbitMQ (Start RabbitMQ)

Chạy lệnh dưới đây để khởi động RabbitMQ được cấu hình với server `Keycloak` đã khởi động ở phần trước. Đây là [rabbitmq.conf](https://github.com/rabbitmq/rabbitmq-oauth2-tutorial/blob/next/conf/keycloak/rabbitmq.conf) dùng cho Keycloak.

```bash
export MODE=keycloak
make start-rabbitmq
```

> **Thông tin (info)**
>
> RabbitMQ được triển khai có bật TLS, và Keycloak được cấu hình với `redirect_url` tương ứng dùng HTTPS.

> **Quan trọng (important)**
>
> RabbitMQ được cấu hình đọc scope từ claim tùy chỉnh [extra_scope](https://github.com/rabbitmq/rabbitmq-oauth2-tutorial/blob/next/conf/keycloak/rabbitmq.conf#L11), và theo mặc định từ claim tiêu chuẩn `scope`. Tuy nhiên, nếu scope của bạn nằm sâu trong cấu trúc map/list như `authorization.permissions.scopes`, hoặc dưới `realm_access.roles` hay `resource_access.account.roles`, có thể cấu hình RabbitMQ dùng các vị trí đó. Xem thêm ở phần [Dùng trường khác của token cho scope](./03-02-oauth2.md#use-different-token-field).

<a id="access-management-api"></a>
## Truy cập management API (Access Management API)

Để truy cập management api, chạy lệnh sau. Nó dùng client [mgt_api_client](https://keycloak:8443/admin/master/console/#/test/clients/c5be3c24-0c88-4672-a77a-79002fcc9a9d/settings) có scope [rabbitmq.tag:administrator](https://keycloak:8443/admin/master/console/#/test/client-scopes/f6e6dd62-22bf-4421-910e-e6070908764c/settings).

```bash
make curl-keycloak url=https://localhost:15671/api/overview client_id=mgt_api_client secret=LWOuYqJ8gjKg3D2U8CJZDuID3KiRZVDa realm=test
```

<a id="application-authentication-and-authorization-with-perftest"></a>
## Xác thực và phân quyền ứng dụng với PerfTest (Application authentication and authorization with PerfTest)

Để thử xác thực OAuth 2.0 với giao thức AMQP, bạn dùng công cụ PerfTest của RabbitMQ, vốn dùng RabbitMQ Java Client.

Trước hết lấy token rồi truyền nó làm tham số cho make target `start-perftest-producer-with-token`.

```bash
make start-perftest-producer-with-token PRODUCER=producer TOKEN=$(bin/keycloak/token producer kbOFBXI9tANgKUq8vXHLhT6YhbivgXxn test)
```

> **Thông tin (info)**
>
> Khởi tạo ứng dụng bằng một token có một nhược điểm: ứng dụng không thể dùng connection quá thời gian sống của token. Xem phần tiếp theo, minh họa cách làm mới token.

<a id="application-authentication-and-authorization-with-pika"></a>
## Xác thực và phân quyền ứng dụng với Pika (Application authentication and authorization with Pika)

Phần sau thử xác thực OAuth 2.0 với giao thức AMQP và thư viện Pika. Các thử nghiệm này minh họa cụ thể cách làm mới token trên một connection AMQP đang hoạt động.

Ứng dụng Python mẫu nằm [trên GitHub](https://github.com/rabbitmq/rabbitmq-oauth2-tutorial/tree/next/pika-client).

Để chạy code mẫu này, làm như sau:

```bash
python3 --version
pip install pika
pip install requests
python3 pika-client/producer.py producer kbOFBXI9tANgKUq8vXHLhT6YhbivgXxn
```

> **Mẹo (tip)**
>
> Nếu không có `pip`, hãy thử hai lệnh sau để cài:

```bash
python3 -m venv venv
source venv/bin/activate
```

> **Quan trọng (important)**
>
> Bảo đảm bạn cài pika 1.3.

<a id="access-management-ui"></a>
## Truy cập [management UI](../../how-to-use-rabbitmq/06-plugins/06-01-management.md) (Access management UI)

1. Vào https://localhost:15671.
2. Bấm nút duy nhất trên trang, nút này chuyển hướng tới Keycloak để xác thực.
3. Nhập `rabbit_admin` và `rabbit_admin`, bạn sẽ được chuyển hướng trở lại RabbitMQ Management ở trạng thái đã đăng nhập.

<a id="stop-keycloak"></a>
## Dừng Keycloak (Stop Keycloak)

```bash
make stop-keycloak
```

<a id="notes-about-setting-up-keycloak"></a>
## Ghi chú về việc thiết lập Keycloak (Notes about setting up Keycloak)

### Cấu hình client (Configure client)

Với ứng dụng backend dùng **Client Credentials flow**, bạn có thể tạo một **Client** với:

* **Access Type**: `public`
* Tắt `Standard Flow`, `Implicit Flow` và `Direct Access Grants`
* Bật **Service Accounts Enabled**. Nếu không bật, bạn sẽ không có tab `Credentials`
* Trong tab `Credentials`, bạn có `client id`

### Cấu hình client scope (Configure client scopes)

*Default Client Scope* là các scope tự động được cấp cho mọi token. Còn *Optional Client Scope* là các scope chỉ được cấp nếu được yêu cầu tường minh trong luồng request phân quyền/token.

### Đưa vào claim aud phù hợp (Include appropriate aud claim)

Bạn phải cấu hình một **Token Mapper** loại **Hardcoded claim** với giá trị `resource_server_id` của RabbitMQ. Có thể cấu hình **Token Mapper** cho một **Client scope** hoặc cho một **Client**.

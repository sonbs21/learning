# Dùng OAuth2 Proxy và Keycloak làm server OAuth 2.0 (Use OAuth2 Proxy and Keycloak as OAuth 2.0 server)

> Nguồn: <https://www.rabbitmq.com/docs/oauth2-examples-proxy>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

Hướng dẫn này giải thích cách thiết lập OAuth 2.0 cho RabbitMQ với [OAuth2 Proxy](https://oauth2-proxy.github.io/oauth2-proxy/) làm Authorization Server theo các luồng sau:

* Truy cập Management UI của RabbitMQ bằng trình duyệt qua OAuth2 Proxy

```plain
                    [ Keycloak ] 3. authenticate
                      /|\  |
                       |   | 4. token
        2.redirect     |  \|/                                        [ RabbitMQ ]
                [ Oauth2-Proxy ]       ----5. forward with token-->  [  http    ]
                      /|\
                       |
            1. rabbit_admin from a browser
```

<a id="prerequisites-for-using-oauth-2-proxy-and-keycloak"></a>
## Điều kiện tiên quyết để dùng OAuth 2 Proxy và Keycloak (Prerequisites for Using OAuth 2 Proxy and Keycloak)

* Docker
* make
* Bản clone cục bộ của [repository GitHub](https://github.com/rabbitmq/rabbitmq-oauth2-tutorial/tree/next), nhánh `next`, chứa mọi file cấu hình và script dùng trong ví dụ này.
* Các mục sau trong file /etc/hosts. Không có các mục này, bạn sẽ gặp lỗi DNS trong trình duyệt.

```
localhost keycloak rabbitmq oauth2-proxy
```

> **Thông tin (info)**
>
> `make start-keycloak` hoặc `make start-oauth2-proxy` sẽ tạo chứng chỉ TLS và các private key cần thiết. Các chứng chỉ này có ngày hết hạn.
>
> Nếu có thông báo lỗi gợi ý chứng chỉ hết hạn hoặc không hợp lệ, hãy dừng Keycloak và `oauth-proxy` rồi chạy `make clean-certs` để tạo lại chứng chỉ và private key, sau đó khởi động lại Keycloak và proxy

<a id="deploy-keycloak"></a>
## Triển khai Keycloak (Deploy Keycloak)

Triển khai Keycloak bằng lệnh sau:

```bash
make start-keycloak
```

Để truy cập giao diện quản lý Keycloak, vào https://keycloak:8443/ và nhập `admin` làm username và mật khẩu.

Có một **realm Keycloak** riêng tên `Test` được cấu hình như sau:

* Khóa ký [rsa](https://keycloak:8443/admin/master/console/#/realms/test/keys)
* [rsa provider](https://keycloak:8443/admin/master/console/#/realms/test/keys/providers)
* Client `rabbitmq-proxy-client`

<a id="start-oauth2-proxy"></a>
## Khởi động OAuth2 Proxy (Start OAuth2 Proxy)

Để khởi động OAuth2 Proxy, chạy lệnh sau:

```
make start-oauth2-proxy
```

Oauth2 Proxy được cấu hình bằng [cấu hình Alpha](https://github.com/rabbitmq/rabbitmq-oauth2-tutorial/tree/next/conf/oauth2-proxy/alpha-config.yaml). Kiểu cấu hình này chèn access token vào header HTTP **Authorization**.

<a id="start-rabbitmq"></a>
## Khởi động RabbitMQ (Start RabbitMQ)

Để khởi động RabbitMQ, chạy lệnh sau:

```
MODE=oauth2-proxy make start-rabbitmq
```

**LƯU Ý**: Oauth2 Proxy đòi hỏi claim `aud` khớp với id của client. Tuy nhiên RabbitMQ đòi hỏi trường `aud` khớp với `rabbitmq`, tức `resource_server_id` được chỉ định. Vì không thể cấu hình keycloak với cả hai giá trị, [rabbitmq.conf](https://github.com/rabbitmq/rabbitmq-oauth2-tutorial/tree/next/conf/oauth2-proxy/rabbitmq.conf) có thiết lập dưới đây để tắt kiểm tra claim audience.

```ini
auth_oauth2.verify_aud = false
```

<a id="access-management-ui"></a>
## Truy cập [management UI](../../how-to-use-rabbitmq/06-plugins/06-01-management.md) (Access management UI)

Vào https://oauth2-proxy:8442/, bấm link **Sign in with Keycloak OIDC**, rồi nhập thông tin xác thực `rabbit_admin` làm username và `rabbit_admin` làm mật khẩu. Bạn sẽ được chuyển hướng tới management UI của RabbitMQ.

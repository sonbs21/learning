# Dùng forward proxy tường minh và Keycloak làm server OAuth 2.0 (Use an explicit forward proxy and Keycloak as OAuth 2.0 server)

> Nguồn: <https://www.rabbitmq.com/docs/oauth2-examples-forward-proxy>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

> **Cảnh báo (warning)**
>
> Để chạy ví dụ này, bạn cần dùng [docker image Tanzu RabbitMQ](https://techdocs.broadcom.com/us/en/vmware-tanzu/data-solutions/tanzu-rabbitmq-oci/4-0/tanzu-rabbitmq-oci-image/overview.html) bản thương mại. Hỗ trợ **forward proxy** là tính năng thương mại.

Hướng dẫn này giải thích cách thiết lập OAuth 2.0 cho RabbitMQ để truy cập Authorization Server qua một forward proxy tường minh.

* Truy cập Management UI của RabbitMQ bằng trình duyệt qua OAuth2 Proxy

```plain
                    [ Keycloak ]  
                        /|\  
                         |   
     2.http request (*)  |                                            [ RabbitMQ ]
                [ forward-proxy ]      <----1. http request (*)---    [  http    ]
            
```

RabbitMQ thiết lập một connection HTTP với Keycloak qua forward-proxy trong bất kỳ tình huống nào sau đây:

- Bạn đã cấu hình `auth_oauth2.issuer` để RabbitMQ tải cấu hình OpenID qua OpenID discovery endpoint.
- Bạn đã cấu hình `auth_oauth2.issuer` hoặc `auth_oauth2.jwks_url` để RabbitMQ tải các khóa ký của token.

<a id="prerequisites-for-using-oauth-2-vith-a-forward-proxy"></a>
## Điều kiện tiên quyết để dùng OAuth 2 với forward proxy (Prerequisites for Using OAuth 2 vith a forward proxy)

* Docker
* make
* Bản clone cục bộ của [repository GitHub](https://github.com/rabbitmq/rabbitmq-oauth2-tutorial/tree/next), nhánh `next`, chứa mọi file cấu hình và script dùng trong ví dụ này.
* Các mục sau trong file /etc/hosts. Không có các mục này, bạn sẽ gặp lỗi DNS trong trình duyệt.

```
localhost keycloak rabbitmq forward-proxy
```

> **Thông tin (info)**
>
> `make start-keycloak` sẽ tạo chứng chỉ TLS và các private key khi cần. Các chứng chỉ này có ngày hết hạn.
>
> Nếu thấy thông báo lỗi gợi ý chứng chỉ hết hạn hoặc không hợp lệ, hãy dừng Keycloak, chạy `make clean-certs` để tạo lại chứng chỉ và private key, rồi khởi động lại Keycloak và proxy.

<a id="deploy-keycloak"></a>
## Triển khai Keycloak (Deploy Keycloak)

Triển khai keycloak trên mạng riêng tên `keycloak_net` bằng cách chạy:

```bash
PROVIDER_NETWORK=keycloak_net make start-keycloak
```

Để truy cập giao diện quản lý Keycloak, vào https://keycloak:8443/ và nhập `admin` làm username và mật khẩu.

Có một **realm Keycloak** riêng tên `Test` được cấu hình như sau:

* Khóa ký [rsa](https://keycloak:8443/admin/master/console/#/realms/test/keys)
* [rsa provider](https://keycloak:8443/admin/master/console/#/realms/test/keys/providers)
* Client `rabbitmq-proxy-client`

<a id="start-forward-proxy"></a>
## Khởi động forward proxy (Start Forward Proxy)

Triển khai và khởi động forward-proxy trong hai mạng, `keycloak_net` và `rabbitmq_net`, bằng cách chạy:

```bash
PROVIDER_NETWORK=keycloak_net make start-forward-proxy
```

Forward proxy được cấu hình bằng [httpd.conf](https://github.com/rabbitmq/rabbitmq-oauth2-tutorial/tree/next/conf/forward-proxy/httpd/httpd.conf). Kiểu cấu hình này chèn access token vào header HTTP **Authorization**.

<a id="start-rabbitmq"></a>
## Khởi động RabbitMQ (Start RabbitMQ)

Triển khai RabbitMQ trong mạng riêng `rabbitmq_net` và khởi động bằng cách chạy:

```
export IMAGE=<Tanzu RabbitMQ OCI image name>
export IMAGE_TAG=<Tanzu RabbitMQ OCI image tag>
MODE=forward-proxy OAUTH_PROVIDER=keycloak make start-rabbitmq
```

<a id="access-management-ui"></a>
## Truy cập [management UI](../../how-to-use-rabbitmq/06-plugins/06-01-management.md) (Access management UI)

Vào https://rabbitmq:15671/, tiến hành đăng nhập và nhập thông tin xác thực `rabbit_admin` làm username và `rabbit_admin` làm mật khẩu khi Keycloak hỏi. Bạn sẽ được chuyển hướng trở lại management UI của RabbitMQ.

Management UI chạy trong trình duyệt đi thẳng tới keycloak. Nói cách khác, nó không đi qua forward-proxy. Nếu muốn management UI đi qua forward-proxy, bạn phải cấu hình trình duyệt. Việc đó nằm ngoài phạm vi ví dụ này.

Tuy nhiên, để kiểm tra token mà management UI nhận từ keycloak, RabbitMQ phải kết nối tới keycloak qua forward-proxy. Điều này cần thiết để tải khóa ký, và để tải cấu hình OpenID nếu bạn chỉ cấu hình URL `issuer`.

<a id="access-management-api"></a>
## Truy cập management API (Access Management API)

Để truy cập management API, chạy lệnh sau. Nó dùng client [mgt_api_client](https://keycloak:8443/admin/master/console/#/test/clients/c5be3c24-0c88-4672-a77a-79002fcc9a9d/settings), có scope [rabbitmq.tag:administrator](https://keycloak:8443/admin/master/console/#/test/client-scopes/f6e6dd62-22bf-4421-910e-e6070908764c/settings).

```bash
make curl-keycloak url=https://localhost:15671/api/overview client_id=mgt_api_client secret=LWOuYqJ8gjKg3D2U8CJZDuID3KiRZVDa realm=test
```

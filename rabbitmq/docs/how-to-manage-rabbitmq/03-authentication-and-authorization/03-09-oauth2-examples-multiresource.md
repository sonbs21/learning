# Dùng nhiều server và/hoặc audience OAuth 2.0 (Using Multiple OAuth 2.0 Servers and/or Audiences)

> Nguồn: <https://www.rabbitmq.com/docs/oauth2-examples-multiresource>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

Hướng dẫn này giải thích cách thiết lập OAuth 2.0 cho RabbitMQ với nhiều tài nguyên OAuth theo các luồng sau:

* Xác thực và phân quyền ứng dụng
* Truy cập [management UI](../../how-to-use-rabbitmq/06-plugins/06-01-management.md)

<a id="prerequisites"></a>
## Điều kiện tiên quyết (Prerequisites)

* Docker
* Bản clone cục bộ của [repository GitHub](https://github.com/rabbitmq/rabbitmq-oauth2-tutorial/tree/next), nhánh `next`, chứa mọi file cấu hình và script dùng trong ví dụ này
* Thêm mục sau vào `/etc/hosts`:

```
localhost keycloak devkeycloak prodkeycloak rabbitmq
```

<a id="single-oauth-20-vs-multiple-oauth-20-resources"></a>
## Một tài nguyên OAuth 2.0 so với nhiều tài nguyên OAuth 2.0 (Single OAuth 2.0 vs Multiple OAuth 2.0 resources)

Mọi ví dụ cho tới giờ, trừ ví dụ này, đều cấu hình một **resource_server_id** duy nhất và do đó một **server OAuth 2.0** duy nhất.

Trong một số tình huống, một số user management và/hoặc ứng dụng được đăng ký ở các server OAuth 2 khác nhau, hoặc đăng ký ở cùng một server OAuth 2 nhưng tham chiếu tới RabbitMQ bằng các giá trị audience khác nhau. Để hỗ trợ tình huống này, phải khai báo số tài nguyên OAuth 2 bằng số audience và/hoặc authorization server.

Ba tình huống sau minh họa các cấu hình bạn có thể gặp:

* [Tình huống 1](./03-09-oauth2-examples-multiresource.md#scenario1): client nhắn tin (AMQP) và user management được đăng ký ở cùng một server OAuth 2.0, **keycloak**, nhưng với audience khác nhau, vd. lần lượt là `rabbit_prod` và `rabbit_dev`.
* [Tình huống 2](./03-09-oauth2-examples-multiresource.md#scenario2): mỗi tài nguyên được quản lý ở một realm riêng (tức tài nguyên `rabbit_prod` -> realm https://keycloak:8443/realms/prod, tài nguyên `rabbit_dev` -> https://keycloak:8443/realms/dev), tất cả dùng cùng một server OAuth 2 (IDP), trong ví dụ này truy cập ở `keycloak`.
* [Tình huống 3](./03-09-oauth2-examples-multiresource.md#scenario3): mỗi tài nguyên được quản lý ở một server OAuth 2 (IDP) và realm riêng (tức `rabbit_dev` -> https://devkeycloak:8443/realms/dev, `rabbit_prod` -> https://prodkeycloak:8442/realms/prod).

> *Ghi chú của người dịch:* ở tình huống 3, trang gốc viết `rabbit_dev` cho cả hai tài nguyên; tài nguyên thứ hai phải là `rabbit_prod`.

<a id="scenario1"></a>
## Tình huống 1: client nhắn tin (AMQP) và user management đăng ký ở cùng server OAuth 2.0 nhưng với audience khác nhau (Scenario 1: Messaging (AMQP) Clients and Management Users Registered in the Same OAuth 2.0 Server but with Different Audiences)

RabbitMQ được cấu hình hai tài nguyên OAuth2, một tên `rabbit_prod` và một tên `rabbit_dev`. Giả sử đội production tham chiếu tới RabbitMQ bằng audience `rabbit_prod`, còn đội phát triển bằng audience `rabbit_dev`. Vì cả hai đội đăng ký ở cùng server OAuth2, bạn sẽ cấu hình các thiết lập của nó như `issuer` ở cấp gốc để cả hai tài nguyên dùng chung cấu hình.

### Thử ứng dụng truy cập giao thức AMQP với audience riêng (Test applications accessing AMQP protocol with their own audience)

Đây là tóm tắt cấu hình trong [rabbitmq.scenario1.conf](https://github.com/rabbitmq/rabbitmq-oauth2-tutorial/blob/next/conf/multi-keycloak/rabbitmq.scenario1.conf):

Có hai client OAuth2 (`prod_producer` và `dev_producer`) khai báo trong Keycloak và được cấu hình truy cập audience tương ứng: `rabbit_prod` và `rabbit_dev`. Plugin OAuth 2 của RabbitMQ được cấu hình như sau:

* Với hai tài nguyên: `rabbit_prod` và `rabbit_dev`:

    ```ini
    auth_oauth2.resource_servers.1.id = rabbit_prod
    auth_oauth2.resource_servers.2.id = rabbit_dev
    ```

* Với các thiết lập chung cho hai tài nguyên trên:

    ```ini
    auth_oauth2.preferred_username_claims.1 = preferred_username
    auth_oauth2.preferred_username_claims.2 = user_name
    auth_oauth2.preferred_username_claims.3 = email
    auth_oauth2.issuer = https://keycloak:8443/realms/test
    auth_oauth2.scope_prefix = rabbitmq.
    ```

* Với một nhà cung cấp oauth:

    ```ini
    auth_oauth2.oauth_providers.keycloak.issuer = https://keycloak:8443/realms/test
    auth_oauth2.oauth_providers.keycloak.https.cacertfile = /etc/rabbitmq/keycloak-ca_certificate.pem
    auth_oauth2.oauth_providers.keycloak.https.verify = verify_peer
    auth_oauth2.oauth_providers.keycloak.https.hostname_verification = wildcard
    auth_oauth2.default_oauth_provider = keycloak
    ```

Làm theo các bước sau để triển khai Keycloak và RabbitMQ:

1. Khởi chạy Keycloak. Xem [trang quản trị](https://localhost:8443/admin/master/console/#/test) với thông tin xác thực `admin:admin`:

    ```bash
    make start-keycloak
    ```

    > **Mẹo (tip)**
    >
    > Nên theo dõi log cho tới khi keycloak khởi tạo xong: `docker logs keycloak -f`

2. Khởi chạy RabbitMQ với [rabbitmq.scenario1.conf](https://github.com/rabbitmq/rabbitmq-oauth2-tutorial/blob/next/conf/multi-keycloak/rabbitmq.scenario1.conf):

    ```bash
    MODE="multi-keycloak" CONF="rabbitmq.scenario1.conf" make start-rabbitmq
    ```

3. Khởi chạy producer AMQP đã đăng ký trong Keycloak với **client_id** `prod_producer`, có quyền truy cập tài nguyên `rabbit_prod` và các scope `rabbitmq.read:*/* rabbitmq.write:*/* rabbitmq.configure:*/*`:

    ```bash
    make start-perftest-producer-with-token PRODUCER=prod_producer TOKEN=$(bin/keycloak/token prod_producer PdLHb1w8RH1oD5bpppgy8OF9G6QeRpL9)
    ```

    Đây là access token được tạo cho `prod_producer`.

    ```json
    {
      "exp": 1690974839,
      "iat": 1690974539,
      "jti": "c8edec50-5f29-4bd0-b25b-d7a46dc3474e",
      "aud": "rabbit_prod",
      "sub": "826065e7-bb58-4b65-bbf7-8982d6cca6c8",
      "typ": "Bearer",
      "azp": "prod_producer",
      "acr": "1",
      "realm_access": {
        "roles": [
          "default-roles-test",
          "offline_access",
          "producer",
          "uma_authorization"
        ]
      },
      "resource_access": {
        "account": {
          "roles": [
            "manage-account",
            "manage-account-links",
            "view-profile"
          ]
        }
      },
      "scope": "profile email rabbitmq.read:*/* rabbitmq.write:*/* rabbitmq.configure:*/*",
      "clientId": "prod_producer",
      "clientHost": "172.18.0.1",
      "email_verified": false,
      "preferred_username": "service-account-prod_producer",
      "clientAddress": "172.18.0.1"
    }
    ```

4. Tương tự, khởi chạy producer AMQP `dev_producer`, cũng đã đăng ký trong Keycloak nhưng có quyền truy cập tài nguyên `rabbit_dev`:

    ```bash
    make start-perftest-producer-with-token PRODUCER=dev_producer TOKEN=$(bin/keycloak/token dev_producer z1PNm47wfWyulTnAaDOf1AggTy3MxX2H)
    ```

### Thử management UI được truy cập qua hai tài nguyên riêng (Test Management UI accessed via two separate resources)

Đây là tóm tắt cấu hình để bật OAuth 2.0 trong management UI:

* Có hai user khai báo trong Keycloak: `prod_user` và `dev_user`.
* Hai tài nguyên `rabbit_prod` và `rabbit_dev` được khai báo trong management plugin của RabbitMQ, mỗi tài nguyên có OAuth 2 client riêng (`rabbit_prod_mgt_ui` và `rabbit_dev_mgt_ui`), scope riêng và nhãn gắn với tài nguyên:

    ```ini
    management.oauth_resource_servers.1.id = rabbit_prod
    management.oauth_resource_servers.1.client_id = rabbit_prod_mgt_ui
    management.oauth_resource_servers.1.label = RabbitMQ Production
    management.oauth_resource_servers.1.scopes = openid profile rabbitmq.tag:administrator

    management.oauth_resource_servers.2.id = rabbit_dev
    management.oauth_resource_servers.2.client_id = rabbit_dev_mgt_ui
    management.oauth_resource_servers.2.label = RabbitMQ Development
    management.oauth_resource_servers.2.scopes = openid profile rabbitmq.tag:management
    ```

    > **Lưu ý (note)**
    >
    > Vì chỉ có một server OAuth2, cả hai tài nguyên dùng chung nhà cung cấp oauth tên **keycloak**.

* Mỗi OAuth2 client, `rabbit_prod_mgt_ui` và `rabbit_dev_mgt_ui`, được khai báo trong Keycloak sao cho chỉ phát hành được token cho audience tương ứng, lần lượt là `rabbit_prod` và `rabbit_dev`.

Làm theo các bước sau để thử luồng management UI với hai tài nguyên OAuth:

1. Vào [Management UI của RabbitMQ](https://localhost:15671).
2. Chọn tài nguyên `RabbitMQ Production`.
3. Đăng nhập bằng `prod_user`:`prod_user`.
4. Keycloak hỏi bạn có cho phép các scope cho `prod_user` hay không.
5. Giờ bạn sẽ được chuyển hướng tới Management UI với user `prod_user`.

Giờ hãy đăng xuất và lặp lại các bước đó cho user `dev_user`. Với user này, RabbitMQ được cấu hình chỉ yêu cầu scope `rabbitmq.tag:management`.

> **Cảnh báo (warning)**
>
> Ở bước 3, nếu đăng nhập bằng `dev_user`, RabbitMQ sẽ không cấp quyền cho `dev_user`, vì RabbitMQ được cấu hình yêu cầu scope `rabbitmq.tag:administrator` cho `RabbitMQ Production`.
>
> `dev_user` không có scope `rabbitmq.tag:administrator`, nó có scope `rabbitmq.tag:management`. Trong tình huống này, `dev_user` nhận được token không có scope nào mà RabbitMQ hỗ trợ.

<a id="scenario2"></a>
## Tình huống 2: hai tài nguyên OAuth 2 ở realm riêng dưới số nhà cung cấp OAuth tương ứng (Scenario 2: Two OAuth 2 Resources on Dedicated Realm Under as Many OAuth Providers)

Tình huống này dùng cùng nhà cung cấp OAuth 2.0 tên **keycloak**, nhưng lần này có hai realm, `dev` và `prod`:

- Dưới realm `dev` có các user và client được cấp quyền truy cập tài nguyên `rabbit_dev`:
	- `dev_producer` (mật khẩu: `SBuw1L5a7Y2aQfWfbsgXlEKGTNaEHxO8`).
	- `rabbit_dev_admin` (mật khẩu: `rabbit_dev_admin`).
	- `rabbit_dev_mgt_api`.
- Dưới realm `prod` có các user và client được cấp quyền truy cập tài nguyên `rabbit_prod`:
	- `prod_producer` với audience `rabbit_prod` (mật khẩu: `PdLHb1w8RH1oD5bpppgy8OF9G6QeRpL9`).
	- `rabbit_prod_admin` (mật khẩu: `rabbit_prod_admin`).

Dù chỉ có một nhà cung cấp OAuth vật lý, bạn cần cấu hình RabbitMQ với hai nhà cung cấp OAuth 2.0. Mỗi tenant có url `issuer` riêng. File cấu hình dùng cho tình huống này là [rabbitmq.scenario2.conf](https://github.com/rabbitmq/rabbitmq-oauth2-tutorial/blob/next/conf/multi-keycloak/rabbitmq.scenario2.conf). Để tiện theo dõi, đây là phần liên quan:

```ini
...
## Oauth providers
auth_oauth2.oauth_providers.devkeycloak.issuer = https://keycloak:8443/realms/dev
auth_oauth2.oauth_providers.devkeycloak.https.cacertfile = /etc/rabbitmq/keycloak-ca_certificate.pem
auth_oauth2.oauth_providers.devkeycloak.https.verify = verify_peer
auth_oauth2.oauth_providers.devkeycloak.https.hostname_verification = wildcard

auth_oauth2.oauth_providers.prodkeycloak.issuer = https://keycloak:8443/realms/prod
auth_oauth2.oauth_providers.prodkeycloak.https.cacertfile = /etc/rabbitmq/keycloak-ca_certificate.pem
auth_oauth2.oauth_providers.prodkeycloak.https.verify = verify_peer
auth_oauth2.oauth_providers.prodkeycloak.https.hostname_verification = wildcard

...
```

Làm theo các bước sau để triển khai Keycloak và RabbitMQ:

1. Khởi chạy Keycloak.

```bash
make start-keycloak
```

> **Mẹo (tip)**
>
> Chạy `docker ps | grep keycloak` để kiểm tra khi nào bản keycloak đã khởi động. Nên theo dõi log cho tới khi khởi tạo xong: `docker logs keycloak -f`

2. Khởi chạy RabbitMQ.

```bash
MODE=multi-keycloak OAUTH_PROVIDER=keycloak CONF=rabbitmq.scenario2.conf make start-rabbitmq
```

3. Khởi chạy producer AMQP đã đăng ký trong Keycloak với **client_id** `prod_producer`, có quyền truy cập tài nguyên `rabbit_prod` và các scope `rabbitmq.read:*/* rabbitmq.write:*/* rabbitmq.configure:*/*`:

```bash
make start-perftest-producer-with-token PRODUCER=prod_producer TOKEN=$(bin/keycloak/token prod_producer sIqZ5flmSz3r6uKXMSz8CWGeScdTpqq0 prod)
```

4. Khởi chạy producer AMQP đã đăng ký trong Keycloak với **client_id** `dev_producer`, có quyền truy cập tài nguyên `rabbit_dev` và các scope `rabbitmq.read:*/* rabbitmq.write:*/* rabbitmq.configure:*/*`:

```bash
make start-perftest-producer-with-token PRODUCER=dev_producer TOKEN=$(bin/keycloak/token dev_producer SBuw1L5a7Y2aQfWfbsgXlEKGTNaEHxO8 dev)
```

5. Dừng cả hai producer:

```bash
make stop-perftest-producer PRODUCER=dev_producer
make stop-perftest-producer PRODUCER=prod_producer
```

6. Kiểm tra `rabbit_dev_mgt_api` truy cập được Management API, vì token của nó cấp quyền truy cập `rabbit_dev`:

```bash
make curl-keycloak url=https://localhost:15671/api/overview client_id=rabbit_dev_mgt_api secret=La1Mvj7Qvt8iAqHisZyAguEE8rUpg014 realm=dev
```

Bạn sẽ thấy ở standard output khối json ứng với endpoint `/overview` trong management api của RabbitMQ.

7. Kiểm tra `mgt_api_client` không truy cập được Management API, vì token của nó không cấp quyền truy cập `rabbit_dev` hay `rabbit_prod`:

```bash
make curl-keycloak url=https://localhost:15671/api/overview client_id=mgt_api_client secret=La1Mvj7Qvt8iAqHisZyAguEE8rUpg014 realm=test
```

Bạn sẽ thấy ở standard output nội dung sau:

```json
{"error":"not_authorized","reason":"Not_Authorized"}
```

8. Kiểm tra truy cập Management UI:

	- Vào https://localhost:15671.
	- Chọn tài nguyên OAuth 2.0 *RabbitMQ Development*.
	- Bấm "Click here to login".
	- Xác thực với Keycloak bằng `rabbit_dev_admin` / `rabbit_dev_admin`.
	- Kiểm tra user được chuyển hướng trở lại Management UI.
	- Bấm Logout.
	- Lặp lại với *RabbitMQ Production* và user `rabbit_prod_admin` / `rabbit_prod_admin`.

9. Tắt RabbitMQ và Keycloak

```bash
make stop-keycloak
make stop-rabbitmq
```

<a id="scenario3"></a>
## Tình huống 3: hai tài nguyên OAuth 2 ở các nhà cung cấp OAuth 2 riêng (Scenario 3: Two OAuth 2 Resources on Dedicated OAuth 2 Providers)

Tình huống này dùng hai nhà cung cấp OAuth 2.0 riêng tên `devkeycloak` và `prodkeycloak`, thiết lập như sau:

- `devkeycloak` có thiết lập sau dưới realm `dev` và cấp quyền truy cập tài nguyên `rabbit_dev`:
	- `dev_producer` với audience `rabbit_dev` (mật khẩu: `SBuw1L5a7Y2aQfWfbsgXlEKGTNaEHxO8`).
	- `rabbit_dev_admin` (mật khẩu: `rabbit_dev_admin`).
	- `rabbit_dev_mgt_api`.
- `prodkeycloak` có thiết lập sau dưới realm `prod` và cấp quyền truy cập tài nguyên `rabbit_prod`:
	- `prod_producer` với audience `rabbit_prod` (mật khẩu: `PdLHb1w8RH1oD5bpppgy8OF9G6QeRpL9`).
	- `rabbit_prod_admin` (mật khẩu: `rabbit_prod_admin`).

Xem phần `oauth_providers` trong file cấu hình [rabbitmq.scenario3.conf](https://github.com/rabbitmq/rabbitmq-oauth2-tutorial/blob/next/conf/multi-keycloak/rabbitmq.scenario3.conf) dùng cho tình huống này. Giống tình huống 2, có hai nhà cung cấp OAuth, nhưng lần này URL trỏ tới hai hostname khác nhau. Để tiện theo dõi, đây là phần liên quan:

```ini
...

## Oauth providers
auth_oauth2.oauth_providers.devkeycloak.issuer = https://devkeycloak:8443/realms/dev
auth_oauth2.oauth_providers.devkeycloak.https.cacertfile = /etc/rabbitmq/keycloak-ca_certificate.pem
auth_oauth2.oauth_providers.devkeycloak.https.verify = verify_peer
auth_oauth2.oauth_providers.devkeycloak.https.hostname_verification = wildcard

auth_oauth2.oauth_providers.prodkeycloak.issuer = https://prodkeycloak:8442/realms/prod
auth_oauth2.oauth_providers.prodkeycloak.https.cacertfile = /etc/rabbitmq/keycloak-ca_certificate.pem
auth_oauth2.oauth_providers.prodkeycloak.https.verify = verify_peer
auth_oauth2.oauth_providers.prodkeycloak.https.hostname_verification = wildcard

...
```

Làm theo các bước sau để triển khai hai Keycloak và RabbitMQ:

1. Khởi chạy Keycloak.

```bash
make start-dev-keycloak
make start-prod-keycloak
```

> **Mẹo (tip)**
>
> Chạy `docker ps | grep keycloak` để thấy hai bản đã khởi động.

2. Khởi chạy RabbitMQ.

```bash
MODE=multi-keycloak CONF=rabbitmq.scenario3.conf make start-rabbitmq
```

3. Khởi chạy producer AMQP đã đăng ký trong Keycloak với **client_id** `prod_producer`, có quyền truy cập tài nguyên `rabbit_prod` và các scope `rabbitmq.read:*/* rabbitmq.write:*/* rabbitmq.configure:*/*`:

```bash
make start-perftest-producer-with-token PRODUCER=prod_producer TOKEN=$(bin/prodkeycloak/token prod_producer PdLHb1w8RH1oD5bpppgy8OF9G6QeRpL9)
```

4. Khởi chạy producer AMQP đã đăng ký trong Keycloak với **client_id** `dev_producer`, có quyền truy cập tài nguyên `rabbit_dev` và các scope `rabbitmq.read:*/* rabbitmq.write:*/* rabbitmq.configure:*/*`:

```bash
make start-perftest-producer-with-token PRODUCER=dev_producer TOKEN=$(bin/devkeycloak/token dev_producer z1PNm47wfWyulTnAaDOf1AggTy3MxX2H)
```

5. Dừng cả hai producer:

```bash
make stop-perftest-producer PRODUCER=dev_producer
make stop-perftest-producer PRODUCER=prod_producer
```

6. Kiểm tra `rabbit_dev_mgt_api` truy cập được Management API, vì token của nó cấp quyền truy cập `rabbit_dev`:

```bash
make curl-dev-keycloak url=https://localhost:15671/api/overview client_id=rabbit_dev_mgt_api secret=p7v6DksWkcb6TUYK6payswovC0LqhU6A
```

Bạn sẽ thấy ở standard output khối json ứng với endpoint `/overview` trong management api của RabbitMQ.

7. Kiểm tra `mgt_api_client` không truy cập được Management API, vì token của nó không cấp quyền truy cập `rabbit_dev` hay `rabbit_prod`:

```bash
make curl-keycloak url=https://localhost:15671/api/overview client_id=mgt_api_client secret=La1Mvj7Qvt8iAqHisZyAguEE8rUpg014 realm=test
```

Bạn sẽ thấy ở standard output nội dung sau:

```json
{"error":"not_authorized","reason":"Not_Authorized"}
```

8. Kiểm tra truy cập Management UI:

	- Vào https://localhost:15671.
	- Chọn tài nguyên OAuth 2.0 *RabbitMQ Development*.
	- Bấm "Click here to login".
	- Xác thực với Keycloak bằng `rabbit_dev_admin` / `rabbit_dev_admin`.
	- Kiểm tra user được chuyển hướng trở lại Management UI.
	- Bấm Logout.
	- Lặp lại với *RabbitMQ Production* và user `rabbit_prod_admin` / `rabbit_prod_admin`.

9. Tắt RabbitMQ và hai Keycloak:

```bash
make stop-dev-keycloak
make stop-prod-keycloak
make stop-rabbitmq
```

# Các ví dụ xác thực OAuth 2.0 (OAuth 2.0 Authentication Examples)

> Nguồn: <https://www.rabbitmq.com/docs/oauth2-examples>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="overview"></a>
## Tổng quan (Overview)

Hướng dẫn kiểu tutorial này có hai mục tiêu chính:

1. Tìm hiểu cách ứng dụng và người dùng cuối [xác thực](./03-00-access-control.md) với server RabbitMQ bằng OAuth 2.0 thay cho cặp username/mật khẩu truyền thống hoặc chứng chỉ x.509.
2. Tìm hiểu những gì cần làm để thiết lập RabbitMQ Server với cơ chế xác thực OAuth 2.0 trên một số authorization server.

Hướng dẫn đi kèm [một repository GitHub công khai](https://github.com/rabbitmq/rabbitmq-oauth2-tutorial/tree/next) chứa mọi script cần để triển khai các ví dụ minh họa.

<a id="toc"></a>
## Mục lục (Table of Contents)

### Cơ bản (Basics)

* [Điều kiện tiên quyết để làm theo hướng dẫn](#prerequisites)
* [Bắt đầu với UAA và RabbitMQ](#getting-started-with-uaa-and-rabbitmq)

### Truy cập management UI (Management UI Access)

* [Truy cập management UI bằng token OAuth 2.0](#access-management-ui)
* [Đăng nhập do Service Provider khởi tạo](#service-provider-initiated-logon)
* [Đăng nhập do Identity Provider khởi tạo](#identity-provider-initiated-logon)

### Dùng [JWT token trong nhiều giao thức](#access-other-protocols) để truy cập RabbitMQ (Using JWT tokens in several protocols to access RabbitMQ)

* [Management REST API](#management-rest-api)
* [AMQP 0-9-1](#amqp-protocol) (và [scope cho topic exchange](#using-topic-exchanges) ở một phần riêng)
* [AMQP 1.0](#amqp10-protocol)
* [JMS](#jms-clients)
* [MQTT](#mqtt-protocol)

### Khóa ký, bí danh scope, Rich Authorization Request (Signing Keys, Scope Aliases, Rich Authorization Requests)

* [Cách dùng cấu hình OAuth 2.0 nâng cao](#advanced-configuration)
* [Dùng trường scope tùy chỉnh](#using-custom-scope-field)
* [Dùng nhiều khóa ký bất đối xứng](#using-multiple-asymmetrical-signing-keys)
* [Dùng bí danh scope](#using-scope-aliases)
* [Dùng thay thế biến trong scope](#using-var-expansion)
* [Claim ưu tiên cho username](#preferred-username-claims)
* [Dùng token Rich Authorization Request](#use-rar-tokens)

### Ví dụ cho từng nhà cung cấp danh tính OAuth 2.0 (Examples for Specific OAuth 2.0 Identity Providers)

 * [Keycloak](./03-04-oauth2-examples-keycloak.md)
 * [Auth0](./03-05-oauth2-examples-auth0.md)
 * [Microsoft Entra ID](./03-06-oauth2-examples-entra-id.md) (trước đây gọi là Azure Active Directory)
 * [OAuth2 Proxy](./03-10-oauth2-examples-proxy.md)
 * [Okta](./03-07-oauth2-examples-okta.md)
 * [Google](./03-08-oauth2-examples-google.md)  **KHÔNG ĐƯỢC HỖ TRỢ**
 * [Nhiều server OAuth 2.0 và/hoặc audience](./03-09-oauth2-examples-multiresource.md)

### Ví dụ cho Tanzu RabbitMQ (tính năng chỉ có ở bản thương mại) (Examples for Tanzu RabbitMQ (commercial-only feature))

 * [Forward proxy](./03-11-oauth2-examples-forward-proxy.md)

<a id="prerequisites"></a>
## Điều kiện tiên quyết cho các ví dụ trong hướng dẫn này (Prerequisites Used by the Examples in This Guide)

 * Đã cài Docker
 * Đã cài Ruby
 * make
 * Bản clone cục bộ của [repository GitHub](https://github.com/rabbitmq/rabbitmq-oauth2-tutorial/tree/next), nhánh `next`, chứa mọi file cấu hình và script dùng trong ví dụ này.
 * File `/etc/hosts` phải có các mục sau:

  ```
  127.0.0.1 localhost uaa rabbitmq
  ```

<a id="getting-started-with-uaa-and-rabbitmq"></a>
## Bắt đầu với UAA và RabbitMQ (Getting started with UAA and RabbitMQ)

Để minh họa OAuth 2.0, bạn cần ít nhất một authorization server OAuth 2.0 và RabbitMQ được cấu hình phù hợp với authorization server đã chọn. Hướng dẫn này dùng [UAA](https://docs.cloudfoundry.org/concepts/architecture/uaa.html) làm authorization server để minh họa cấu hình cơ bản và nâng cao cho việc truy cập Management UI và các giao thức nhắn tin.

Hướng dẫn cũng minh họa cách cấu hình RabbitMQ dùng các authorization server khác ngoài [UAA](https://docs.cloudfoundry.org/concepts/architecture/uaa.html), như [Keycloak](./03-04-oauth2-examples-keycloak.md). Mục lục của hướng dẫn có danh sách đầy đủ các authorization server.

Chạy hai lệnh sau để khởi động UAA và RabbitMQ được cấu hình cho UAA:

  1. `make start-uaa` để chạy server UAA
  2. `make start-rabbitmq` để khởi động server RabbitMQ

Lệnh cuối khởi động RabbitMQ với một file cấu hình cụ thể, [rabbitmq.conf](https://github.com/rabbitmq/rabbitmq-oauth2-tutorial/blob/next/conf/uaa/rabbitmq.conf).

<a id="access-management-ui"></a>
## Truy cập [management UI](../../how-to-use-rabbitmq/06-plugins/06-01-management.md) bằng token OAuth 2.0 (Access management UI using OAuth 2.0 tokens)

Có thể cấu hình Management UI của RabbitMQ theo một trong hai chế độ đăng nhập sau:

* [Đăng nhập do Service Provider khởi tạo](#service-provider-initiated-logon): đây là chế độ đăng nhập OAuth 2.0 mặc định và truyền thống. Khi user vào Management UI của RabbitMQ, giao diện hiện nút có nhãn `Click here to logon`. Khi user bấm vào, quá trình đăng nhập bắt đầu bằng việc chuyển hướng tới **authorization server** đã cấu hình.
* [Đăng nhập do Identity Provider khởi tạo](#identity-provider-initiated-logon): chế độ này ngược với chế độ trên. Trước hết user phải truy cập endpoint `/login` của RabbitMQ Management với một token. Nếu token hợp lệ, user được phép truy cập Management UI của RabbitMQ. Chế độ này rất hữu ích cho website cho phép user vào Management UI của RabbitMQ bằng một cú bấm. Website ban đầu lấy token thay mặt user rồi chuyển hướng user tới endpoint `/login` của RabbitMQ Management.

<a id="service-provider-initiated-logon"></a>
### Đăng nhập do Service Provider khởi tạo (Service-Provider initiated logon)

Lần đầu người dùng cuối vào management UI, họ được chuyển hướng tới nhà cung cấp OAuth 2.0 đã cấu hình để xác thực. Sau khi xác thực thành công, user được chuyển hướng trở lại RabbitMQ với một access token hợp lệ. RabbitMQ kiểm tra token và xác định user cùng các quyền từ token.

```plain
    [ UAA ] <----2. auth----    [ RabbitMQ ]
            ----3. redirect-->  [  http    ]
                                  /|\
                                   |
                            1. rabbit_admin from a browser
```

Ở bước 2, nếu đây là lần đầu user truy cập tài nguyên RabbitMQ, UAA sẽ hỏi user có cho phép ứng dụng RabbitMQ hay không, như ảnh chụp dưới đây.

![cho phép ứng dụng](https://raw.githubusercontent.com/rabbitmq/rabbitmq-website/main/docs/oauth2-examples/authorize-app.png)

UAA đã được cấu hình sẵn hai user:

* `rabbit_admin:rabbit_admin`
* và `rabbit_monitor:rabbit_monitor`

> **Mẹo (tip)**
>
> Trước hết hãy vào https://uaa:8443 để trình duyệt tin cậy chứng chỉ tự ký của `uaa`. Nếu không, management UI sẽ không kết nối được tới `uaa`.

Giờ hãy mở [management UI của node cục bộ](http://localhost:15672) và đăng nhập bằng một trong hai user đó.

Đây là token do UAA phát hành cho user `rabbit_admin` qua luồng chuyển hướng vừa thấy ở trên. Nó được ký bằng khóa đối xứng.

![JWT token](https://raw.githubusercontent.com/rabbitmq/rabbitmq-website/main/docs/oauth2-examples/admin-token-signed-sym-key.png)

Để cấu hình Management UI của RabbitMQ với OAuth 2.0, cần các mục cấu hình sau trong `rabbitmq.conf`:

```ini
# ...
management.oauth_enabled = true
management.oauth_client_id = rabbit_client_code
auth_oauth2.issuer = https://uaa:8443
# ...
```

> **Mẹo (tip)**
>
> Chỉ cần đặt `management.oauth_provider_url` khi bạn chưa cấu hình `auth_oauth2.issuer` và/hoặc hai URL này khác nhau.

<a id="identity-provider-initiated-logon"></a>
### Đăng nhập do Identity Provider khởi tạo (Identity-Provider initiated logon)

Giống đăng nhập do Service Provider khởi tạo, với đăng nhập do IdP khởi tạo, user vào Management UI của RabbitMQ với một token hợp lệ. Các tình huống sau là ví dụ về đăng nhập do IdP khởi tạo:

* RabbitMQ nằm sau một cổng web cho phép user đi thẳng tới RabbitMQ khi đã được xác thực đầy đủ.
* Có một OAuth2 proxy nằm giữa user và RabbitMQ, chặn các request của họ và chuyển tiếp tới RabbitMQ, chèn token vào header HTTP `Authorization`.

Tình huống sau được minh họa [ở đây](./03-10-oauth2-examples-proxy.md). Tình huống trước được trình bày ở phần tiếp theo.

#### Đăng nhập do IdP khởi tạo bằng endpoint login (Idp-initiated Logon using the Login Endpoint)

Một cổng web cho user đã xác thực của mình tùy chọn đi tới RabbitMQ bằng cách gửi một form mang token OAuth trong trường form `access_token` như sau:

```plain
    [ Idp | WebPortal ] ----> 2. /login [access_token: TOKEN]----   [ RabbitMQ Cluster ]
              /|\                                                               |
               |                                                                |
     1. rabbit_admin from a browser <-----3. 302 redirect to RabbitMQ w/cookie--+

```

Nếu access token hợp lệ, RabbitMQ chuyển hướng user tới trang **Overview** cùng một cookie mang token đã kiểm tra. Khi RabbitMQ trả về trang **Overview**, nó xóa cookie.

Theo mặc định, Management UI của RabbitMQ được cấu hình **đăng nhập do Service Provider khởi tạo**. Để cấu hình **đăng nhập do Identity Provider khởi tạo**, cần các mục cấu hình sau trong `rabbitmq.conf`:

```ini
# ...
management.oauth_enabled = true
management.oauth_initiated_logon_type = idp_initiated
management.oauth_provider_url = http://localhost:8080
# ...
```

> **Mẹo (tip)**
>
> Chỉ cần đặt `management.oauth_provider_url` khi bạn chưa cấu hình `auth_oauth2.issuer` và/hoặc hai URL này khác nhau.

**Quan trọng**: khi user đăng xuất, phiên RabbitMQ của họ hết hạn, hoặc token hết hạn, user được đưa tới trang đích của RabbitMQ Management, nơi có nút **Click here to login**. User không bao giờ được tự động chuyển hướng về url cấu hình trong `auth_oauth2.issuer`. Chỉ khi user bấm **Click here to login**, họ mới được chuyển hướng tới url cấu hình trong `auth_oauth2.issuer`.

Tình huống này được minh họa [ở đây](./03-12-oauth2-examples-idp-initiated.md).

<a id="access-other-protocols"></a>
## Dùng JWT token trong nhiều giao thức để truy cập RabbitMQ (Using JWT tokens in several protocols to access RabbitMQ)

Các phần con sau minh họa cách dùng access token với bất kỳ giao thức nhắn tin nào và cả để truy cập HTTP API management.

<a id="management-rest-api"></a>
### Management REST API (Management REST api)

Trong tình huống này, một agent giám sát dùng HTTP API của RabbitMQ để thu thập thông tin giám sát. Vì nó không phải người dùng cuối hay con người, ta gọi nó là *service account*. *Service account* này có thể là client `mgt_api_client` mà bạn đã tạo trong UAA với *user tag* `monitoring`.

*Agent giám sát* này dùng luồng cấp quyền *client credentials* hoặc *password* để xác thực (1) với UAA và nhận lại JWT token (2). Khi có token, nó gửi (3) một request HTTP tới endpoint management của RabbitMQ, truyền JWT token trong header `Authorization` dưới dạng *Bearer token*.

```plain
[ UAA ]                  [ RabbitMQ ]
  /|\                    [  http    ]
    |                          /|\
    |                       3.http://broker:15672/api/overview passing JWT token
    |                           |
    +-----1.auth---------  monitoring agent
    --------2.JWT-------->
```

Lệnh sau khởi chạy trình duyệt với client `mgt_api_client` và một JWT token đã lấy trước đó từ UAA:

```bash
make curl-uaa url=http://localhost:15672/api/overview client_id=mgt_api_client secret=mgt_api_client
```

<a id="amqp-protocol"></a>
### Giao thức AMQP (AMQP protocol)

Một ứng dụng kết nối tới RabbitMQ bằng giao thức AMQP và trình JWT Token làm thông tin xác thực. Ứng dụng bạn sẽ dùng là [PerfTest](https://github.com/rabbitmq/rabbitmq-perf-test), vốn không phải ứng dụng hiểu OAuth 2.0. Ứng dụng hiểu OAuth 2.0 được trình bày ở tình huống bốn.

Thay vào đó, bạn khởi chạy ứng dụng với một token đã lấy trước từ UAA. Đây chỉ là để thử truy cập AMQP bằng JWT Token. Dĩ nhiên ứng dụng nên tự lấy JWT Token trước khi kết nối tới RabbitMQ, và cũng nên làm mới được nó trước khi kết nối lại. RabbitMQ kiểm tra token trước khi chấp nhận. Nếu token đã hết hạn, RabbitMQ từ chối connection.

Trước hết, ứng dụng muốn kết nối tới RabbitMQ bằng OAuth 2.0 phải trình JWT token hợp lệ. Để lấy token, ứng dụng trước tiên phải xác thực (`1.`) với UAA. Nếu xác thực thành công, nó nhận lại JWT token (`2.`) và dùng token để kết nối (`3.`) tới RabbitMQ.

```plain
[ UAA ]                  [ RabbitMQ ]
  /|\                    [  amqp    ]
    |                          /|\
    |                       3.connect passing JWT
    |                           |
    +-----1.auth---------  amqp application
    --------2.JWT-------->
```

Trước đó bạn đã cấu hình UAA với 2 client OAuth 2.0 sau:

 * `consumer`
 * `producer`

Để lấy JWT token, phải dùng một client OAuth 2.0. Ứng dụng dùng `Oauth client grant flow` để lấy JWT token.

Đây là token do UAA phát hành cho client OAuth 2.0 `consumer`.

![JWT token](https://raw.githubusercontent.com/rabbitmq/rabbitmq-website/main/docs/oauth2-examples/consumer-token-signed-with-sym-key.png)

Để khởi chạy ứng dụng consumer, chạy lệnh sau:

```bash
make start-perftest-consumer
```

Để xem log của consumer:

```bash
docker logs consumer -f
```

Để khởi chạy ứng dụng producer, chạy lệnh sau:

```bash
make start-perftest-producer
```

Để xem log của producer:

```bash
docker logs producer -f
```

Để dừng mọi ứng dụng, chạy lệnh sau:

```bash
make stop-all-apps
```

<a id="jms-clients"></a>
### Giao thức JMS (JMS protocol)

Trong trường hợp này, bạn minh họa một ứng dụng JMS cơ bản đọc JWT token qua một biến môi trường (`TOKEN`) và dùng nó làm mật khẩu khi xác thực với RabbitMQ.

**Cực kỳ quan trọng** là phải cấp quyền cần thiết cho *exchange* `jms.durable.queues`.

Ứng dụng gửi message JMS cần các quyền sau:

* `rabbitmq.configure:*/jms.durable.queues`
* `rabbitmq.write:*/jms.durable.queues`
* `rabbitmq.read:*/jms.durable.queues`

Các quyền này cấp truy cập trên mọi virtual host.

Trước khi thử ứng dụng publisher và subscriber, bạn cần build một image cục bộ cho ứng dụng jms cơ bản bằng lệnh sau:

```bash
make build-jms-client
```

Để thử ứng dụng JMS gửi một message và xác thực qua OAuth 2.0, chạy lệnh này:

```bash
make start-jms-publisher
```

Nó gửi một message tới queue tên `q-test-queue`

Ứng dụng đăng ký nhận từ một queue JMS cần các quyền sau:

 * `rabbitmq.write:*/jms.durable.queues`

Các quyền này cấp truy cập tới mọi virtual host.

Để thử ứng dụng JMS đăng ký nhận từ một queue và xác thực qua OAuth 2.0, chạy lệnh này:

```bash
make start-jms-subscriber
```

Nó đăng ký nhận từ queue tên `q-test-queue`

<a id="mqtt-protocol"></a>
### Giao thức MQTT (MQTT protocol)

Tình huống này tìm hiểu trường hợp bạn xác thực bằng JWT token với cổng MQTT của RabbitMQ.

Lưu ý: trong ví dụ này, RabbitMQ đã được cấu hình với [plugin `rabbitmq_mqtt`](../../how-to-use-rabbitmq/06-plugins/06-11-mqtt.md).

Việc này không khác gì dùng giao thức AMQP hay JMS, điều quan trọng là truyền username rỗng và JWT token làm mật khẩu. Tuy nhiên, **điều thực sự khác** là cách bạn mã hóa quyền. Trong trường hợp này, bạn làm như trường hợp trước, khi tự tạo JWT token thay vì yêu cầu từ UAA. Đây là các scope cần để publish một message vào một topic mqtt ([scopes-for-mqtt.json](https://github.com/rabbitmq/rabbitmq-oauth2-tutorial/blob/next/jwts/scopes-for-mqtt.json))

```javascript
{
  "scope": [
    "rabbitmq.write:*/*/*",
    "rabbitmq.configure:*/*/*",
    "rabbitmq.read:*/*/*"

  ],
  "extra_scope": "rabbitmq.tag:management",
  "aud": [
    "rabbitmq"
  ]
}
```

`rabbitmq.write:*/*/*` nghĩa là cho phép thao tác write trên vhost bất kỳ, exchange bất kỳ và topic bất kỳ. Thực ra nó là "routing-key" bất kỳ, vì giá trị đó được chuyển thành topic/queue.

Bạn sẽ publish một message mqtt bằng lệnh sau. Nếu chưa chạy trường hợp nào ở trên, bạn cần khởi chạy rabbitmq trước như sau: `make start-rabbitmq`.

```bash
make start-mqtt-publish TOKEN=$(bin/jwt_token scopes-for-mqtt.json legacy-token-key private.pem public.pem)
```

> QUAN TRỌNG: nếu bạn thử truy cập Management UI và xác thực với UAA bằng rabbit_admin, bạn sẽ không thể bind một queue với routing_key `test` vào exchange `amq.topic`, vì user đó trong UAA không có các quyền cần thiết. Trong token tự tạo, ta đã tự cấp đúng các quyền/scope.

<a id="amqp10-protocol"></a>
### Giao thức AMQP 1.0 (AMQP 1.0 protocol)

Trong trường hợp này, bạn minh họa một ứng dụng AMQP 1.0 cơ bản đọc JWT token từ biến môi trường `PASSWORD`. Sau đó ứng dụng dùng token làm mật khẩu khi xác thực với RabbitMQ.

Trước khi thử ứng dụng publisher và subscriber, bạn cần build một image cục bộ cho ứng dụng AMQP 1.0 cơ bản bằng lệnh sau:

```bash
make build-amqp1_0-client
```

Khởi chạy RabbitMQ bằng lệnh sau. Lệnh này khởi động RabbitMQ được cấu hình với UAA làm authorization server:

```bash
make start-rabbitmq
```

Khởi chạy UAA:

```bash
make start-uaa
```

Rồi gửi một message. Nó dùng *client_id*  `jms_producer`, khai báo trong UAA, để lấy token:

```bash
make start-amqp1_0-publisher
```

<a id="using-topic-exchanges"></a>
## Dùng topic exchange (Using Topic Exchanges)

Phần này giải thích những scope nào cần cho ứng dụng dùng topic exchange.

> **Quan trọng (important)**
>
> Không user và/hoặc client nào khai báo trong các authorization server của tutorial này có scope phù hợp cho topic exchange. Ở phần [MQTT](#mqtt-protocol), ứng dụng đã dùng token tự tạo với các scope phù hợp, vì định tuyến của giao thức đó hoàn toàn dựa trên topic.

Để bind và/hoặc unbind một queue với/khỏi topic exchange, bạn cần các scope sau:

**Cho consumer**

| Quyền | Ví dụ |
|---|---|
| quyền **write** trên queue và routing key -> `rabbitmq.write:<vhost>/<queue>/<routingkey>` | `rabbitmq.write:*/*/*` |
| quyền **read** trên exchange và routing key -> `rabbitmq.read:<vhost>/<exchange>/<routingkey>` | `rabbitmq.read:*/*/*` |

> *Ghi chú của người dịch:* trang gốc viết `rabbitmq.write:<vhost>/<exchange>/<routingkey>` ở dòng quyền **read**; đã sửa theo cột ví dụ.

**Cho publisher**

| Quyền | Ví dụ |
|---|---|
| quyền **write** trên exchange và routing key -> `rabbitmq.write:<vhost>/<exchange>/<routingkey>` | `rabbitmq.write:*/*/*` |

Backend phân quyền OAuth 2.0 hỗ trợ thay thế biến khi kiểm tra quyền trên topic. Nó hỗ trợ bất kỳ claim JWT nào có giá trị là chuỗi thuần, cùng biến `vhost`.

Ví dụ, nếu một user đã kết nối với token dưới đây tới vhost `prod`, họ sẽ có quyền write để gửi tới exchange bất kỳ bắt đầu bằng `x-prod-` và routing key bất kỳ bắt đầu bằng `u-bob-`:

```json
{
  "sub" : "bob",
  "scope" : [ "rabbitmq.write:*/q-{vhost}-*/u-{sub}-*" ]
}
```

<a id="advanced-configuration"></a>
## Các chủ đề cấu hình OAuth 2.0 nâng cao (Advanced OAuth 2.0 Configuration Topics)

<a id="using-custom-scope-field"></a>
### Dùng trường scope tùy chỉnh (Using a Custom Scope Field)

Một số authorization server không thể đưa scope RabbitMQ vào trường `scope` tiêu chuẩn của JWT. Thay vào đó, chúng có thể đưa scope RabbitMQ vào một trường JWT tùy chọn.

Có thể cấu hình RabbitMQ tìm scope ở một trường khác như dưới đây:

```ini
...
auth_oauth2.additional_scopes_key = extra_scope
...
```

Để thử tính năng này, bạn sẽ tạo một token, ký nó và dùng nó để gọi một endpoint management của RabbitMQ. Lệnh dưới đây cho phép gọi bất kỳ endpoint management nào bằng một token, ở đây là `overview`.

```bash
make curl-with-token URL=http://localhost:15672/api/overview TOKEN=$(bin/jwt_token scope-and-extra-scope.json legacy-token-key private.pem public.pem)
```

Bạn dùng script python `bin/jwt_token.py` để tạo JWT token tối thiểu mà RabbitMQ kiểm tra được:

```javascript
{
  "scope": [

  ],
  "extra_scope": [
    "rabbitmq.tag:management"
  ],
  "aud": [
    "rabbitmq"
  ]
}
```

<a id="using-multiple-asymmetrical-signing-keys"></a>
### Dùng nhiều khóa ký bất đối xứng (Using Multiple Asymmetrical Signing Keys)

Tình huống này tìm hiểu trường hợp JWT token có thể được ký bằng các khóa ký bất đối xứng khác nhau.

Có hai cách cấu hình RabbitMQ với nhiều khóa ký:

 * Cấu hình **tĩnh** qua `rabbitmq.conf` như ở [trang tài liệu của plugin](./03-02-oauth2.md#configure-signing-keys).
 * Thêm khóa **động** vào một node RabbitMQ đang chạy mà không cần khởi động lại.

Trước hết, bạn thêm khóa ký thứ hai tên `legacy-token-2-key` có public key là `conf/public-2.pem`:

```bash
docker exec -it rabbitmq rabbitmqctl add_signing_key legacy-token-2-key --pem-file=/conf/public-2.pem
Adding OAuth signing key "legacy-token-2-key" filename: "/conf/public-2.pem"
```

Sau đó bạn phát hành một token bằng private key tương ứng và dùng nó để truy cập endpoint management `/api/overview`.

```bash
make curl-with-token URL=http://localhost:15672/api/overview TOKEN=$(bin/jwt_token scope-and-extra-scope.json legacy-token-2-key private-2.pem public-2.pem)
```

`bin/jwt_token` tìm các file private key và public key trong thư mục `conf` và các file jwt trong `jwts`.

<a id="using-scope-aliases"></a>
### Dùng bí danh scope (Using Scope Aliases)

Ví dụ này minh họa cách dùng scope tùy chỉnh với RabbitMQ.

Nhà cung cấp danh tính **UAA** đã được cấu hình hai client (`producer_with_roles` và `consumer_with_roles`) với các scope tùy chỉnh sau:

`producer_with_roles` có

- `api://rabbitmq:producer`.

`consumer_with_roles` có

- `api://rabbitmq:Read.All`.
- `api://rabbitmq:Write.All`.
- `api://rabbitmq:Configure.All`.
- `api://rabbitmq:Administrator`.

Để biết thêm về bí danh scope, xem [phần](./03-02-oauth2.md#scope-aliases) giải thích chi tiết hơn.

#### Cách cấu hình bí danh scope (How to Configure Scope Aliases)

Đây là cấu hình cần để ánh xạ các scope tùy chỉnh đó sang scope RabbitMQ.

> **Mẹo (tip)**
>
> Từ RabbitMQ 4.1, có thể cấu hình **bí danh scope** theo kiểu cấu hình [giống ini](../02-configuration/02-00-configure.md#config-file). Các phiên bản trước chỉ hỗ trợ kiểu Erlang cũ.

```ini
auth_oauth2.scope_aliases.1.alias = api://rabbitmq:Read.All
auth_oauth2.scope_aliases.1.scope = rabbitmq.read:*/*

auth_oauth2.scope_aliases.2.alias = api://rabbitmq:Write.All
auth_oauth2.scope_aliases.2.scope = rabbitmq.write:*/*

auth_oauth2.scope_aliases.3.alias = api://rabbitmq:Configure.All
auth_oauth2.scope_aliases.3.scope = rabbitmq.configure:*/*

auth_oauth2.scope_aliases.3.alias = api://rabbitmq:Administrator
auth_oauth2.scope_aliases.3.scope = rabbitmq.tag:administrator

auth_oauth2.scope_aliases.4.alias = api://rabbitmq:producer
auth_oauth2.scope_aliases.4.scope = rabbitmq.read:*/* rabbitmq.write:*/* rabbitmq.configure:*/* rabbitmq.tag:management

```

#### Cấu hình RabbitMQ (RabbitMQ Configuration)

Trong repository tutorial OAuth 2.0 có hai file cấu hình RabbitMQ dùng được ngay cho UAA:

* [conf/uaa/advanced-scope-aliases.config](https://github.com/rabbitmq/rabbitmq-oauth2-tutorial/blob/next/conf/uaa/advanced-scope-aliases.config): cấu hình một tập bí danh scope.
* [conf/uaa/rabbitmq.conf](https://github.com/rabbitmq/rabbitmq-oauth2-tutorial/blob/next/conf/uaa/rabbitmq.conf): cấu hình phần oauth2 còn lại, ngoài việc cấu hình `extra_scope` là một claim nữa để đọc scope

#### Demo 1: khởi chạy RabbitMQ với scope tùy chỉnh trong trường scope (Demo 1: Launch RabbitMQ with custom scopes in scope field)

Để khởi chạy RabbitMQ với ánh xạ scope và với *scope tùy chỉnh* trong trường `scope`, chạy lệnh sau:

```bash
ADVANCED=advanced-scope-aliases.config make start-rabbitmq
```

Lệnh này dừng RabbitMQ nếu nó đang chạy.

Khởi chạy ứng dụng producer với client `producer_with_roles`

```bash
make start-perftest-producer PRODUCER=producer_with_roles
```

Để xem log:

```bash
docker logs producer_with_roles -f
```

Khởi chạy ứng dụng consumer với client `consumer_with_roles`

```bash
make start-perftest-consumer CONSUMER=consumer_with_roles
```

Để xem log: docker logs consumer_with_roles -f

Truy cập management api với client `producer_with_roles`

```bash
make curl url=http://localhost:15672/api/overview client_id=producer_with_roles secret=producer_with_roles_secret
```

Để dừng các ứng dụng perf-test, chạy:

```bash
make stop-perftest-producer PRODUCER=producer_with_roles
make stop-perftest-consumer CONSUMER=consumer_with_roles
```

#### Demo 2: khởi chạy RabbitMQ với scope tùy chỉnh trong trường scope bổ sung (Demo 2: Launch RabbitMQ with custom scopes in extra scope field)

Để khởi chạy RabbitMQ với ánh xạ scope và với *scope tùy chỉnh* trong `extra_scope`, chạy lệnh sau:

```bash
make start-rabbitmq
```

Lệnh này dừng RabbitMQ nếu nó đang chạy

Không thể dùng UAA để phát hành token, vì không cấu hình UAA dùng trường tùy chỉnh cho scope được. Thay vào đó, bạn tự phát hành token bằng lệnh `bin/jwt_token`.

Khởi chạy ứng dụng producer với token [producer-role-in-scope.json](https://github.com/rabbitmq/rabbitmq-oauth2-tutorial/blob/next/jwts/producer-roles-in-extra-scope.json):

```bash
make start-perftest-producer-with-token PRODUCER=producer_with_roles TOKEN=$(bin/jwt_token producer-role-in-extra-scope.json legacy-token-key private.pem public.pem)
```

Để xem log:

```bash
docker logs producer_with_roles -f
```

Khởi chạy ứng dụng consumer với token [consumer-roles-in-extra-scope.json](https://github.com/rabbitmq/rabbitmq-oauth2-tutorial/blob/next/jwts/consumer-roles-in-extra-scope.json):

```bash
make start-perftest-consumer-with-token CONSUMER=consumer_with_roles TOKEN=$(bin/jwt_token consumer-roles-in-extra-scope.json legacy-token-key private.pem public.pem)
```

Truy cập management api với token [producer-roles-in-extra-scope.json](https://github.com/rabbitmq/rabbitmq-oauth2-tutorial/blob/next/jwts/producer-roles-in-extra-scope.json)

```bash
make curl-with-token URL="http://localhost:15672/api/overview" TOKEN=$(bin/jwt_token producer-roles-in-extra-scope.json legacy-token-key private.pem public.pem)
```

Để dừng các ứng dụng `perf-test`, chạy:

```bash
make stop-perftest-producer PRODUCER=producer_with_roles
make stop-perftest-consumer CONSUMER=consumer_with_roles
```

<a id="using-var-expansion"></a>
### Dùng thay thế biến trong scope (Using variable expansion in scopes)

Có lúc nên định nghĩa một scope dùng biến ở một trong các chỗ:

* Phần vhost của scope
* Phần tài nguyên và/hoặc phần routing key

Tên biến có thể là `vhost`, có giá trị khớp với vhost bạn đang truy cập, hoặc bất kỳ claim đơn giá trị nào trong token, như `user_name`.

Để minh họa tính năng này:

1. Khởi động nhà cung cấp Oauth Keycloak và RabbitMQ theo các bước ở [Keycloak](./03-04-oauth2-examples-keycloak.md). Keycloak đã được cấu hình sẵn để phát hành token với scope `rabbitmq.configure:*/q-{user_name}`.
2. Đăng nhập management UI tại `http://localhost:15672` với username `rabbit_admin`.
3. Thử tạo một queue tên `test`. Thao tác này sẽ thất bại với lỗi phân quyền.
4. Tạo một queue tên `q-rabbit_admin`. Thao tác này sẽ được phép.

Không cần cấu hình gì trong RabbitMQ, nhưng phiên bản phải là RabbitMQ 4.1.1 trở lên.

<a id="preferred-username-claims"></a>
### Claim ưu tiên cho username (Preferred username claims)

RabbitMQ cần xác định username gắn với token để hiển thị trong Management UI. Theo mặc định, RabbitMQ tìm claim `sub` trước, nếu không có thì dùng `client_id`.

Phần lớn authorization server trả về GUID của user trong claim `sub` thay vì username hay địa chỉ email, thứ mà user nhận ra được. Khi claim `sub` không mang *username thân thiện*, bạn có thể cấu hình một hoặc nhiều claim để lấy username từ token.

Với cấu hình này:

```ini
...
auth_oauth2.resource_server_id = rabbitmq
auth_oauth2.preferred_username_claims.1 = user_name
auth_oauth2.preferred_username_claims.2 = email
...
```

RabbitMQ tìm claim `user_name` trước, nếu không có thì tìm `email`. Nếu đều không có, nó dùng cơ chế tra cứu mặc định, tìm `sub` rồi tới `client_id`.

<a id="use-rar-tokens"></a>
### Dùng token Rich Authorization Request (Use Rich Authorization Request Tokens)

Phần mở rộng [Rich Authorization Request](https://oauth.net/2/rich-authorization-requests/) cho client OAuth 2.0 cách yêu cầu quyền chi tiết trong request phân quyền. Nó rời khỏi khái niệm scope là nhãn văn bản và định nghĩa một mô hình quyền tinh vi hơn.

RabbitMQ hỗ trợ JWT token tuân theo phần mở rộng này. Dưới đây là một đoạn JWT token mẫu:

```javascript
{
  "authorization_details": [
    { "type" : "rabbitmq",
      "locations": ["cluster:finance/vhost:primary-*"],
      "actions": [ "read", "write", "configure"  ]
    },
    { "type" : "rabbitmq",
      "locations": ["cluster:finance", "cluster:inventory", ],
      "actions": ["tag:administrator" ]
    }
  ]
}
```

*Chuẩn bị môi trường*

Để minh họa khả năng mới này, bạn phải triển khai RabbitMQ với file cấu hình phù hợp ở [conf/uaa/rabbitmq-for-rar-tokens.config](https://github.com/rabbitmq/rabbitmq-oauth2-tutorial/blob/next/conf/uaa/rabbitmq-for-rar-tokens.config).

```bash
export CONFIG=rabbitmq-for-rar-tokens.config
make start-rabbitmq
```

**LƯU Ý**: không cần chạy server OAuth 2.0 nào như UAA, vì bạn tự tạo token và ký bằng chính cặp khóa private-public mà RabbitMQ được cấu hình.

*Dùng Rich Authorization Token để truy cập HTTP API management*

Bạn sẽ dùng token này [jwts/rar-token.json](https://github.com/rabbitmq/rabbitmq-oauth2-tutorial/blob/next/jwts/rar-token.json) để truy cập một endpoint của Management HTTP API.

```bash
make curl-with-token URL=http://localhost:15672/api/overview TOKEN=$(bin/jwt_token rar-token.json legacy-token-key private.pem public.pem)
```

Lưu ý: bạn đang dùng curl để tới URL với một TOKEN tạo bằng lệnh bin/jwt_token. Lệnh này nhận payload JWT, tên khóa ký và các chứng chỉ private và public để ký token

*Dùng Rich Authorization Token để xác thực và phân quyền ứng dụng*

Lần này, bạn dùng chính token ở phần trước để truy cập giao thức AMQP qua công cụ PerfTest, đóng vai trò ứng dụng producer AMQP:

```bash
make start-perftest-producer-with-token PRODUCER=producer_with_roles TOKEN=$(bin/jwt_token rar-token.json legacy-token-key private.pem public.pem)
```

Lệnh trên khởi chạy ứng dụng ở chế độ nền, bạn có thể xem log bằng lệnh này:

```bash
docker logs producer_with_roles -f
```

Để biết thêm về khả năng mới này, xem [hướng dẫn OAuth 2](./03-02-oauth2.md#rich-authorization-request).

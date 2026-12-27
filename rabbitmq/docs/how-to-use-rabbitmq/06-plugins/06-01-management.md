# Management plugin (Management Plugin)

> Nguồn: <https://www.rabbitmq.com/docs/management>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="overview"></a>
## Tổng quan (Overview)

Management plugin của RabbitMQ cung cấp API qua HTTP để quản lý và [giám sát](../../how-to-monitor-rabbitmq/monitoring.md) các node và cluster RabbitMQ, cùng giao diện trên trình duyệt và công cụ dòng lệnh [rabbitmqadmin](../../how-to-manage-rabbitmq/01-cli/01-01-management-cli.md).

Nó định kỳ thu thập và tổng hợp dữ liệu về nhiều mặt của hệ thống. Các metric này được hiển thị cho người vận hành trong UI. [Hệ thống giám sát](../../how-to-monitor-rabbitmq/monitoring.md) có thể dùng API mà nó cung cấp, tuy nhiên [Prometheus](../../how-to-monitor-rabbitmq/01-prometheus.md) là **lựa chọn được khuyến nghị** để lưu trữ dài hạn, cảnh báo, trực quan hóa, phân tích biểu đồ, v.v.

Plugin còn cung cấp công cụ [phân tích mức dùng bộ nhớ](#memory) của node, và các tính năng khác liên quan tới giám sát, metric, quản lý user, quyền và topology. Trước đây nó còn cung cấp chức năng [xuất và nhập định nghĩa](../../how-to-manage-rabbitmq/04-policies-and-parameters/04-03-definitions.md). Nay đó là các tính năng lõi của RabbitMQ, không đòi hỏi hay phụ thuộc vào plugin này.

Hướng dẫn này trình bày:

- [Cách dùng cơ bản](#usage) của management UI
- [HTTP API](#http-api) do management plugin cung cấp
- [Cấu hình](#configuration) chung của plugin
- [Reverse proxy (Nginx hoặc Apache)](#http-api-proxy) đặt trước HTTP API
- Cách [bật HTTPS cho management UI](#single-listener-https) và API bên dưới nó
- Plugin này [hoạt động trong cluster nhiều node](#clustering) thế nào
- Cách [tắt thu thập metric](#disable-stats) để chỉ dùng [Prometheus](../../how-to-monitor-rabbitmq/01-prometheus.md) cho việc giám sát
- Cách tạo [user có quyền hạn chế, chỉ để giám sát](#monitoring-permissions)
- Cách [mã hóa thông tin đăng nhập HTTP Basic mà management UI lưu](#credentials-encryption)
- [Xác thực bằng OAuth 2](#oauth2-authentication)
- [Strict transport security](#hsts), [Content security policy](#csp), [cross-origin resource sharing](#cors), và [các header khác liên quan tới bảo mật](#other-security-headers), gồm cả [ẩn response header Allow](#hide-allow-header)
- [Khoảng thời gian thu thập thống kê](#statistics-interval)
- [Chế độ tốc độ message](#rates-mode) (độ chi tiết của tốc độ) và [thời gian giữ dữ liệu](#sample-retention)
- [Ghi log yêu cầu HTTP API](#http-logging)
- Cách đặt [thời gian hết hạn phiên đăng nhập management UI](#login-session-timeout)
- Cách [đặt lại cơ sở dữ liệu thống kê](#reset-stats) mà plugin này dùng

Plugin còn có các điểm mở rộng mà plugin khác, như [rabbitmq-top](https://github.com/rabbitmq/rabbitmq-server/tree/main/deps/rabbitmq_top) hoặc [rabbitmq-shovel-management](https://github.com/rabbitmq/rabbitmq-shovel-management), dùng để mở rộng UI.

<a id="external-monitoring"></a>
## Management UI và hệ thống giám sát bên ngoài (Management UI and External Monitoring Systems)

> **Quan trọng (important)**
>
> Hãy ưu tiên các lựa chọn giám sát bên ngoài khi có thể. [Giám sát ở cấp hạ tầng và kernel](../../how-to-monitor-rabbitmq/monitoring.md) cũng cực kỳ quan trọng trong mọi hệ thống production.

Management UI và [HTTP API](#http-api) của nó là một [lựa chọn giám sát](../../how-to-monitor-rabbitmq/monitoring.md) có sẵn trong RabbitMQ. Nó tiện cho việc phát triển và cho những môi trường khó hoặc không thể đưa vào hệ thống giám sát bên ngoài.

Tuy nhiên, management UI có một số hạn chế:

 * Hệ thống giám sát gắn chặt với hệ thống được giám sát
 * Có chi phí phụ nhất định
 * Chỉ lưu dữ liệu gần đây (cỡ vài giờ, không phải vài ngày hay vài tháng)
 * Giao diện người dùng ở mức cơ bản
 * Thiết kế của nó [coi trọng sự dễ dùng hơn tính sẵn sàng cao nhất có thể](#clustering)
 * Quyền truy cập management UI được điều khiển bằng [hệ thống tag quyền của RabbitMQ](../../how-to-manage-rabbitmq/03-authentication-and-authorization/03-00-access-control.md) (hoặc theo một quy ước về scope của JWT token)

Các dịch vụ lưu trữ và trực quan hóa metric dài hạn như [Prometheus và Grafana](../../how-to-monitor-rabbitmq/01-prometheus.md) hoặc [ELK stack](https://www.elastic.co/elastic-stack/) phù hợp hơn cho hệ thống production. Chúng mang lại:

 * Tách hệ thống giám sát khỏi hệ thống được giám sát
 * Chi phí phụ thấp hơn
 * Lưu metric dài hạn
 * Truy cập thêm các metric liên quan, như metric của [Erlang runtime](../../how-to-manage-rabbitmq/09-operations/09-02-runtime.md)
 * Giao diện người dùng mạnh hơn và tùy biến được nhiều hơn
 * Dễ chia sẻ dữ liệu metric: cả trạng thái metric lẫn dashboard
 * Quyền truy cập metric không gắn riêng với RabbitMQ
 * Thu thập và tổng hợp metric theo từng node, chịu được lỗi của từng node tốt hơn

RabbitMQ hỗ trợ chính thức và đầy đủ [Prometheus và Grafana](../../how-to-monitor-rabbitmq/01-prometheus.md) từ bản 3.8. Nên dùng chúng trong môi trường production.

<a id="getting-started"></a>
## Bắt đầu (Getting Started)

Management plugin có sẵn trong bản phân phối RabbitMQ. Như mọi [plugin](./06-00-plugins.md) khác, phải bật nó trước khi dùng. Dùng [rabbitmq-plugins](https://www.rabbitmq.com/docs/man/rabbitmq-plugins.8) để làm việc đó:

```bash
rabbitmq-plugins enable rabbitmq_management
```

Không cần khởi động lại node sau khi kích hoạt plugin.

Khi triển khai tự động, có thể bật plugin qua [file danh sách plugin được bật](./06-00-plugins.md#enabled-plugins-file).

<a id="usage"></a>
## Cách dùng (Usage)

<a id="usage-ui"></a>
### Truy cập Management UI (Management UI Access)

Có thể truy cập management UI bằng trình duyệt web ở `http://node-hostname:15672/`, trong đó `node-hostname` là hostname của node.

Ví dụ, với node chạy trên máy có hostname `warp10.local`, user có [đủ đặc quyền](#permissions) có thể truy cập ở `http://warp10.local:15672/` hoặc `http://localhost:15672/` (miễn là `localhost` được phân giải đúng).

Lưu ý rằng cổng của UI và HTTP API, thường là 15672, không hỗ trợ connection AMQP 0-9-1, AMQP 1.0, STOMP hay MQTT. Các client đó phải dùng [cổng riêng](../../how-to-manage-rabbitmq/06-networking/06-01-networking.md#ports).

User phải được [cấp quyền](#permissions) để truy cập management UI.

<a id="usage-highlights"></a>
### Các tính năng đáng chú ý (Notable Features)

Management UI là một ứng dụng một trang (single page application) dựa trên [HTTP API](#http-api). Một số tính năng gồm:

 * Khai báo, liệt kê và xóa exchange, [queue](../03-queues/03-00-queues.md), binding, user, [virtual host](../../how-to-manage-rabbitmq/02-configuration/02-03-vhosts.md) và [quyền của user](../../how-to-manage-rabbitmq/03-authentication-and-authorization/03-00-access-control.md).
 * Giám sát độ dài queue, tốc độ message (toàn cục và theo từng queue, exchange hoặc channel), mức dùng tài nguyên của queue, hoạt động GC của node, tốc độ dữ liệu của connection client, và nhiều thứ khác.
 * Giám sát mức dùng tài nguyên của node: [socket và file descriptor](../../how-to-manage-rabbitmq/06-networking/06-01-networking.md#open-file-handle-limit), [phân tích chi tiết mức dùng bộ nhớ](../../how-to-manage-rabbitmq/08-resource-management/08-02-memory-use.md), dung lượng đĩa còn trống và băng thông trên các link giao tiếp giữa các node.
 * Quản lý user (nếu user hiện tại có quyền quản trị).
 * Quản lý [policy và runtime parameter](../../how-to-manage-rabbitmq/04-policies-and-parameters/04-02-parameters.md) (nếu user hiện tại có đủ quyền).
 * [Xuất schema](../../how-to-manage-rabbitmq/09-operations/09-01-backup.md) (vhost, user, quyền, queue, exchange, binding, parameter, policy) và [nhập nó khi node khởi động](../../how-to-manage-rabbitmq/04-policies-and-parameters/04-03-definitions.md). Có thể dùng việc này để [khôi phục](../../how-to-manage-rabbitmq/09-operations/09-01-backup.md) hoặc để tự động hóa việc thiết lập node và cluster mới.
 * Buộc đóng connection client, xóa sạch (purge) queue.
 * Gửi và nhận message (có ích trong môi trường phát triển và khi xử lý sự cố).

Ứng dụng UI hỗ trợ các phiên bản gần đây của trình duyệt Google Chrome, Safari, Firefox và Microsoft Edge.

<a id="usage-ui-clusters"></a>
### Truy cập Management UI trong cluster (Management UI Access in Clusters)

Có thể dùng bất kỳ node nào của cluster có bật plugin `rabbitmq_management` để truy cập management UI hoặc để công cụ giám sát thu thập dữ liệu. Node đó sẽ liên hệ các node khác để lấy thống kê của chúng, rồi tổng hợp và trả kết quả cho client.

Để truy cập management UI, user phải xác thực và có một số quyền nhất định (được phân quyền). Nội dung này có ở [phần sau](#permissions).

<a id="permissions"></a>
## Truy cập và quyền (Access and Permissions)

Management UI đòi hỏi [xác thực và phân quyền](../../how-to-manage-rabbitmq/03-authentication-and-authorization/03-00-access-control.md), giống như RabbitMQ đòi hỏi ở các client kết nối tới. Ngoài việc xác thực thành công, quyền truy cập management UI được điều khiển bằng tag của user. Tag được quản lý bằng [rabbitmqctl](https://www.rabbitmq.com/docs/man/rabbitmqctl.8#set_user_tags). User mới tạo mặc định không có tag nào.

Xem [Hướng dẫn triển khai](../../how-to-manage-rabbitmq/09-operations/09-04-production-checklist.md) để biết các khuyến nghị chung về quản lý user và thông tin đăng nhập.

| Tag | Khả năng |
| --- | --- |
| (Không có) | Không được truy cập management plugin |
| management | Mọi thứ user làm được qua các giao thức nhắn tin, cộng với:<br>• Liệt kê các virtual host mà họ đăng nhập được qua AMQP<br>• Xem mọi queue, exchange và binding trong các virtual host "của họ"<br>• Xem và đóng channel và connection của chính họ<br>• Xem thống kê "toàn cục" trên mọi virtual host của họ, gồm cả hoạt động của user khác trong đó |
| policymaker | Mọi thứ "management" làm được, cộng với:<br>• Xem, tạo và xóa policy và parameter cho các virtual host mà họ đăng nhập được qua AMQP |
| monitoring | Mọi thứ "management" làm được, cộng với:<br>• Liệt kê mọi virtual host, kể cả những virtual host họ không truy cập được bằng giao thức nhắn tin<br>• Xem connection và channel của user khác<br>• Xem dữ liệu ở cấp node như mức dùng bộ nhớ và clustering<br>• Xem thống kê thực sự toàn cục của mọi virtual host |
| administrator | Mọi thứ "policymaker" và "monitoring" làm được, cộng với:<br>• Tạo và xóa virtual host<br>• Xem, tạo và xóa user<br>• Xem, tạo và xóa quyền<br>• Đóng connection của user khác |

Lưu ý rằng vì "administrator" làm được mọi thứ "monitoring" làm được, và "monitoring" làm được mọi thứ "management" làm được, mỗi user thường chỉ cần tối đa một tag.

[Quyền đối với tài nguyên](../../how-to-manage-rabbitmq/03-authentication-and-authorization/03-00-access-control.md) thông thường của RabbitMQ vẫn áp dụng cho monitoring và administrator; việc một user là monitoring hay administrator không có nghĩa là họ được toàn quyền truy cập exchange, queue và binding qua management plugin hay bằng cách khác.

Mọi user chỉ liệt kê được đối tượng trong những virtual host mà họ có quyền nào đó.

<a id="monitoring-permissions"></a>
### Quyền truy cập chỉ để giám sát (chỉ đọc) (Monitoring-Only (Read-Only) Access)

Một số user được tạo riêng cho [mục đích quan sát](../../how-to-monitor-rabbitmq/monitoring.md). Cụ thể hơn, những user này cần liệt kê mọi đối tượng và xem metric của chúng, nhưng không có [quyền](../../how-to-manage-rabbitmq/03-authentication-and-authorization/03-00-access-control.md) thêm hay xóa thực thể ([queue](../03-queues/03-00-queues.md), [stream](../04-streams/04-00-streams.md), exchange, binding, v.v.). Họ cũng không cần publish hay tiêu thụ message.

Có thể làm việc này bằng cách

1. Tạo user có tag `monitoring`
2. Cấp cho user các quyền (`configure`, `read`, `write`) rỗng (không khớp đối tượng nào)

Cả hai bước có thể thực hiện bằng management UI hoặc [HTTP API](#http-api), hoặc, nếu các lựa chọn đó không có hay không tối ưu, bằng [công cụ CLI](../../how-to-manage-rabbitmq/01-cli/01-00-cli.md):

 * [`rabbitmqctl add_user`](https://www.rabbitmq.com/docs/man/rabbitmqctl.8#add_user) để tạo user
 * [`rabbitmqctl set_permissions`](https://www.rabbitmq.com/docs/man/rabbitmqctl.8#set_permissions) để cấp cho user các quyền mong muốn, và cuối cùng
 * [`rabbitmqctl set_user_tags`](https://www.rabbitmq.com/docs/man/rabbitmqctl.8#set_user_tags) để gắn tag `monitoring`, cho phép họ truy cập management UI

### Ví dụ dòng lệnh: tạo user chỉ có quyền giám sát (Command Line Examples: Create a User with Monitoring-Only Access)

Ví dụ sau tạo một user truy cập được toàn bộ management UI/HTTP API (tức mọi virtual host và mọi tính năng quản lý):

**bash**

```bash
# See the Access Control guide to learn about user management.
#
# Password is provided as a command line argument.
# Note that certain characters such as !, &, $, #, and so on must be escaped to avoid
# special interpretation by the shell.
rabbitmqctl add_user 'monitoring' '2a55f70a841f18b97c3a7db939b7adc9e34a0f1b'

# tag user 'monitoring' with a tag of the same name
rabbitmqctl set_user_tags 'monitoring' 'monitoring'

# grant the user empty permissions
rabbitmqctl set_permissions --vhost 'vhost-name' 'monitoring' '^$' '^$' '^$'
```

**PowerShell**

```PowerShell
# See the Access Control guide to learn about user management.
#
# password is provided as a command line argument
rabbitmqctl.bat add_user 'monitoring' '9a55f70a841f18b97c3a7db939b7adc9e34a0f1d'

# passwords with special characters must be quoted correctly
rabbitmqctl.bat add_user 'monitoring' '"w63pnZ&LnYMO(t"'

# grant the user empty permissions
rabbitmqctl.bat set_permissions --vhost 'vhost-name' 'monitoring' '^$' '^$' '^$'
```

**cmd**

```batch
rem See the Access Control guide to learn about user management.

rem password is provided as a command line argument
rabbitmqctl.bat add_user "monitoring" "9a55f70a841f18b97c3a7db939b7adc9e34a0f1d"

rem passwords with special characters must be quoted correctly
rabbitmqctl.bat add_user "monitoring" "w63pnZ&LnYMO(t"

rem grant the user empty permissions
rabbitmqctl set_permissions --vhost "vhost-name" "monitoring" "^$" "^$" "^$"
```

<a id="credentials-encryption"></a>
## Mã hóa thông tin đăng nhập HTTP Basic (Encrypted HTTP Basic Credentials)

Theo mặc định, management UI lưu thông tin đăng nhập HTTP Basic (cặp `username:password`) trong `localStorage` của trình duyệt dưới dạng chuỗi mã hóa Base64. Vì vậy, bất kỳ ai đọc được `localStorage`, ví dụ qua công cụ dành cho nhà phát triển của trình duyệt hoặc qua lỗ hổng XSS, đều có thể lấy lại tên user và mật khẩu dạng rõ.

Khi đặt `management.credential_encryption_secret`, sau khi đăng nhập thành công, server trả về một bearer token có giá trị là dạng đã mã hóa của cặp `username:password`. Management UI lưu token đó trong `localStorage`, giống như trước đây nó lưu `username:password` mã hóa Base64, và dùng token cho mọi yêu cầu API sau đó.

Tính năng này chỉ áp dụng cho thông tin đăng nhập HTTP Basic mà management UI dùng. Nó không ảnh hưởng tới JWT token, OAuth 2.0 access token hay bất kỳ cơ chế xác thực nào khác.

Tính năng này là **tùy chọn phải tự bật**, và không có tác dụng nếu chưa cấu hình. Khi đã cấu hình, server vẫn chấp nhận xác thực HTTP `Basic` thông thường, nên các REST API client và công cụ dòng lệnh dùng Basic auth không bị ảnh hưởng.

> **Quan trọng (important)**
>
> Khóa bí mật phải **giống hệt nhau trên mọi node** của cluster, vì node nào cũng có thể xử lý yêu cầu của management UI. Nếu các node có khóa không khớp, những user có yêu cầu được chuyển tới node có khóa khác sẽ gặp lỗi xác thực.

Để bật mã hóa thông tin đăng nhập HTTP Basic, đặt khóa bí mật là một chuỗi bất kỳ:

```ini
management.credential_encryption_secret = change-me-to-a-long-random-string
```

Để tránh lưu khóa bí mật ở dạng rõ, dùng tính năng [mã hóa giá trị cấu hình](../../how-to-manage-rabbitmq/02-configuration/02-00-configure.md#configuration-encryption) của RabbitMQ. Mã hóa giá trị bằng `rabbitmqctl encrypt_conf_value` rồi dùng kết quả, với tiền tố `encrypted:`, trong file cấu hình:

```ini
management.credential_encryption_secret = encrypted:<ciphertext produced by rabbitmqctl encrypt_conf_value>
```

<a id="oauth2-authentication"></a>
## Xác thực bằng OAuth 2 (Authenticating with OAuth 2)

Có thể cấu hình RabbitMQ dùng [OAuth 2.0 access token mã hóa dạng JWT](https://github.com/rabbitmq/rabbitmq-server/tree/main/deps/rabbitmq_auth_backend_oauth2) để xác thực ứng dụng client. Tuy nhiên, để dùng xác thực OAuth 2.0 trong management UI, bạn phải cấu hình riêng.

Có hai cách bắt đầu xác thực OAuth 2.0 trong management UI:

- *Đăng nhập do bên cung cấp dịch vụ khởi tạo (Service-Provided Initiated login)*. Đây là phương thức OAuth và là cách mặc định để bắt đầu xác thực trong management UI. Nó dùng [OAuth 2.0 Authorization Code Flow với PKCE](https://datatracker.ietf.org/doc/html/rfc7636) để chuyển hướng user tới nhà cung cấp OAuth 2.0 đã cấu hình để xác thực. Khi đã xác thực, user nhận được access token, rồi được đưa trở lại management UI và tự động đăng nhập. Management UI được kiểm thử với các nhà cung cấp OAuth 2.0 sau:

  - [UAA](https://github.com/cloudfoundry/uaa)
  - [Keycloak](https://www.keycloak.org/)
  - [Auth0](https://auth0.com/)
  - [Azure](https://docs.microsoft.com/en-us/azure/active-directory/fundamentals/auth-oauth2)
  - [OAuth2 Proxy](https://oauth2-proxy.github.io/oauth2-proxy/)
  - [Okta](https://www.okta.com)

- *Đăng nhập do bên cung cấp danh tính khởi tạo (Identity-Provider Initiated login)*. Với kiểu đăng nhập này, user phải tới RabbitMQ kèm sẵn access token. Kiểu xác thực này thường gặp ở các cổng thông tin (portal) cho user đã xác thực truy cập nhiều ứng dụng/dịch vụ. Một trong các dịch vụ đó có thể là một hoặc nhiều cluster RabbitMQ. Khi user yêu cầu truy cập một cluster RabbitMQ, portal chuyển user tới management UI của RabbitMQ kèm access token được cấp cho user và cluster đó. Kiểu xác thực này được trình bày ở phần con [Đăng nhập do bên cung cấp danh tính khởi tạo](#idp-initiated-logon).

Để cấu hình OAuth 2.0 trong management UI, bạn cần một [cấu hình tối thiểu](#minimum-configuration). Tuy nhiên, có thể cần cấu hình thêm tùy trường hợp sử dụng:

- [Client secret](#configure-client-secret)
- [Cho phép xác thực Basic và OAuth 2 với HTTP API của management](#allow-basic-auth-for-http-api)
- [Cho phép xác thực Basic và OAuth 2 với management UI](#allow-basic-auth-for-mgt-ui)
- [Đăng xuất khỏi management UI](#about-logout-workflow)
- [Cấu hình tham số bổ sung cho authorization endpoint và token endpoint](#extra-endpoint-params)
- [Lưu ý đặc biệt về `connect-src` trong header CSP](#csp-header)
- [Đăng nhập do bên cung cấp danh tính khởi tạo](#idp-initiated-logon)
- [Đăng xuất khi đăng nhập do bên cung cấp danh tính khởi tạo](#idp-initiated-logout)
- [Hỗ trợ nhiều tài nguyên OAuth 2.0](#support-multiple-resources)
- [Chọn trước hoặc định trước cơ chế xác thực](#preselect-auth-mechanism)
- [Xử lý sự cố](#troubleshooting)

<a id="minimum-configuration"></a>
### Cấu hình tối thiểu (Minimum configuration)

Phần đầu tiên là cấu hình tối thiểu để dùng xác thực OAuth 2.0 trong management UI. Các phần sau giải thích cách cấu hình thêm OAuth 2.0 tùy trường hợp sử dụng.

Giả sử có cấu hình [OAuth 2.0 plugin](../../how-to-manage-rabbitmq/03-authentication-and-authorization/03-02-oauth2.md) như sau:

```ini
auth_oauth2.resource_server_id = new_resource_server_id
auth_oauth2.issuer = https://my-oauth2-provider.com/realm/rabbitmq
```

Để dùng xác thực OAuth 2.0, áp dụng cấu hình sau cho management UI:

```ini
management.oauth_enabled = true
management.oauth_client_id = rabbit_user_client
management.oauth_scopes = <SPACE-SEPARATED LIST OF SCOPES. See below>
```

- `oauth_enabled` là trường bắt buộc

- `oauth_client_id` là trường bắt buộc. Đây là OAuth Client Id gắn với cluster RabbitMQ này trong nhà cung cấp OAuth, và được dùng để yêu cầu token thay mặt user.

- `oauth_scopes` là trường bắt buộc, phải luôn được đặt, trừ khi nhà cung cấp OAuth tự động cấp các scope gắn với `oauth_client_id`. `oauth_scopes` là danh sách các chuỗi phân cách bằng dấu cách, cho biết ứng dụng đang yêu cầu những quyền nào. Phần lớn nhà cung cấp OAuth chỉ cấp token với các scope được yêu cầu trong lúc xác thực user. RabbitMQ gửi trường này cùng `oauth_client_id` trong lúc xác thực user. Nếu không đặt trường này, RabbitMQ mặc định dùng `openid profile`.

Với cấu hình trên, khi user vào management UI, hai việc sau diễn ra:

1. RabbitMQ dùng URL trong `auth_oauth2.issuer` để tải cấu hình của OpenID Provider. Xem thêm trong [hướng dẫn OAuth 2.0](../../how-to-manage-rabbitmq/03-authentication-and-authorization/03-02-oauth2.md#discovery-endpoint-params)

    > **Cảnh báo (warning)**
    >
    > Nếu RabbitMQ không tải được cấu hình của nhà cung cấp OpenID, nó hiển thị thông báo lỗi, và lựa chọn xác thực OAuth 2.0 bị tắt trong management UI.

    > **Cảnh báo (warning)**
    >
    > `management.oauth_metadata_url` và `management.oauth_resource_servers.$id.oauth_metadata_url` đã bị phản đối (deprecated). Nên cấu hình đường dẫn của endpoint OpenId Discovery như giải thích [ở đây](../../how-to-manage-rabbitmq/03-authentication-and-authorization/03-02-oauth2.md#discovery-endpoint-params). Hai thiết lập này sẽ không còn trong RabbitMQ 4.2.0. Trong thời gian chờ, RabbitMQ vẫn hỗ trợ chúng cho tới khi bạn cập nhật cấu hình.

    > **Mẹo (tip)**
    >
    > Nếu trước đây bạn cấu hình `auth_oauth2.metadata_url` vì nhà cung cấp dùng URL endpoint OpenId Discovery hơi khác, thì từ RabbitMQ 4.1 bạn nên cấu hình đúng đường dẫn và/hoặc thêm các tham số bổ sung. Đọc [phần này của tài liệu](../../how-to-manage-rabbitmq/03-authentication-and-authorization/03-02-oauth2.md#discovery-endpoint-params) để biết cách làm. `auth_oauth2.metadata_url` có thể bị phản đối trong các phiên bản sau.

2. RabbitMQ hiển thị một nút có nhãn "Click here to login". Khi user bấm nút, management UI bắt đầu OAuth 2.0 Authorization Code Flow, chuyển hướng user tới bên cung cấp danh tính để xác thực và lấy token.

<a id="configure-client-secret"></a>
### Cấu hình client secret (Configure client secret)

**Quan trọng**: theo góc nhìn của OAuth 2.0, management UI là một **ứng dụng công khai (public app)**, nghĩa là nó không thể lưu an toàn thông tin bí mật như *client_secret*. Vì vậy RabbitMQ không nên phải xuất trình client_secret khi xác thực user.

Tuy nhiên, có thể có nhà cung cấp OAuth đòi hỏi *client_secret*, hoặc cho yêu cầu xác thực user ban đầu, hoặc cho yêu cầu làm mới token. Ví dụ, server UAA cần `client_secret` để làm mới token. Với những trường hợp này, có thể cấu hình `oauth_client_secret` như sau:

```ini
management.oauth_enabled = true
management.oauth_client_id = rabbit_user_client
management.oauth_client_secret = rabbit_user_client
management.oauth_scopes = openid profile rabbitmq.*
```

<a id="allow-basic-auth-for-http-api"></a>
### Cho phép xác thực Basic và OAuth 2 với HTTP API của management (Allow Basic and OAuth 2 authentication for Management HTTP API)

Khi dùng `management.oauth_enabled = true`, vẫn có thể xác thực bằng [HTTP basic authentication](https://en.wikipedia.org/wiki/Basic_access_authentication) với HTTP API. Nghĩa là cả hai ví dụ sau đều hoạt động:

```bash
# swap <token> for an actual token
curl -i -u ignored:<token> http://localhost:15672/api/vhosts
```

cũng như

```bash
curl -i --header "authorization: Basic <encoded credentials>" http://localhost:15672/api/vhosts
```

Để chuyển sang chỉ dùng OAuth 2 khi truy cập management qua HTTP, đặt khóa cấu hình `management.disable_basic_auth` là `true`:

```ini
...
management.disable_basic_auth = true
...
```

Khi đặt `management.disable_basic_auth` là `true`, chỉ phương thức ủy quyền `Bearer` (dựa trên token) hoạt động, ví dụ:

```bash
# swap <token> for an actual token
curl -i --header "authorization: Bearer <token>" http://localhost:15672/api/vhosts
```

Điều này đúng với mọi endpoint trừ `GET /definitions` và `POST /definitions`. Hai endpoint đó cần truyền token trong tham số `token` của chuỗi truy vấn.

<a id="allow-basic-auth-for-mgt-ui"></a>
### Cho phép xác thực Basic và OAuth 2 với management UI (Allow Basic and OAuth 2 authentication for management UI)

Khi dùng `management.oauth_enabled = true`, vẫn có thể xác thực bằng [HTTP basic authentication](https://en.wikipedia.org/wiki/Basic_access_authentication) trong management UI.

Theo mặc định, `management.oauth_disable_basic_auth` có giá trị `true`, nghĩa là khi bật OAuth 2, management UI chỉ chấp nhận xác thực OAuth 2. Management UI hiển thị một nút có nhãn **Click here to login** như trong ảnh chụp màn hình dưới đây:

![Một tài nguyên OAuth 2.0, với oauth_disable_basic_auth = true](https://raw.githubusercontent.com/rabbitmq/rabbitmq-website/main/docs/management/management-oauth.png)

Để hỗ trợ cả OAuth 2.0 và Basic Authentication, đặt khóa cấu hình `management.oauth_disable_basic_auth` là `false`:

```ini
...
management.oauth_disable_basic_auth = false
...
```

Giờ management UI hiển thị biểu mẫu đăng nhập bằng tên user/mật khẩu cho Basic Authentication, bên cạnh nút **Click here to login** cho xác thực OAuth 2:

![Một tài nguyên OAuth 2.0, với oauth_disable_basic_auth = false](https://raw.githubusercontent.com/rabbitmq/rabbitmq-website/main/docs/management/management-oauth-with-basic-auth.png)

<a id="about-logout-workflow"></a>
### Đăng xuất khỏi management UI (Logging out of the management UI)

RabbitMQ hiện thực đặc tả [OpenID Connect RP-Initiated Logout 1.0](https://openid.net/specs/openid-connect-rpinitiated-1_0.html) để đăng xuất user khỏi management UI và khỏi nhà cung cấp OAuth. Nó hoạt động như sau:

  1. User bấm **Logout**.
  2. Nếu [endpoint OpenId Connect Discovery](https://openid.net/specs/openid-connect-discovery-1_0.html#ProviderConfigurationRequest) trả về `end_session_endpoint`, management UI gửi yêu cầu đăng xuất tới endpoint đó để đóng phiên của user ở nhà cung cấp OAuth. Khi yêu cầu hoàn tất, user cũng được đăng xuất khỏi management UI.
  3. Nếu không có `end_session_endpoint` nào được trả về, user chỉ được đăng xuất khỏi management UI.

> **Thông tin (info)**
>
> Nếu [endpoint OpenId Connect Discovery](https://openid.net/specs/openid-connect-discovery-1_0.html#ProviderConfigurationRequest) không trả về `end_session_endpoint`, bạn có thể cấu hình nó trong [OAuth 2.0 authentication backend plugin](../../how-to-manage-rabbitmq/03-authentication-and-authorization/03-02-oauth2.md#configure-end-session-endpoint).

> **Cảnh báo (warning)**
>
> RabbitMQ 3.13.1 và các phiên bản cũ hơn đòi hỏi [endpoint OpenId Connect Discovery](https://openid.net/specs/openid-connect-discovery-1_0.html#ProviderConfigurationRequest) phải trả về `end_session_endpoint` thì xác thực OAuth 2.0 mới hoạt động.

Còn hai kịch bản khác có thể gây ra đăng xuất. Kịch bản thứ nhất là khi OAuth token hết hạn. Dù RabbitMQ làm mới token ở chế độ nền trước khi nó hết hạn, nếu token vẫn hết hạn thì user bị đăng xuất. Kịch bản thứ hai là khi phiên management UI vượt quá thời gian tối đa được phép, cấu hình ở [Thời gian hết hạn phiên đăng nhập](#login-session-timeout).

<a id="extra-endpoint-params"></a>
### Cấu hình tham số bổ sung cho authorization endpoint và token endpoint (Configure extra parameters for authorization and token endpoints)

Một số nhà cung cấp OAuth 2.0 đòi hỏi thêm tham số trong yêu cầu gửi tới **authorization endpoint** và/hoặc **token endpoint**. Đây là các tham số tùy chỉnh. Management UI đã gửi sẵn mọi tham số mà luồng OAuth 2.0 Authorization Code đòi hỏi.

Đây là ví dụ đặt tham số bổ sung tên `audience` cho cả hai endpoint, **authorization** và **token**:

```ini
management.oauth_authorization_endpoint_params.audience = some-audience-id
management.oauth_token_endpoint_params.audience = some-audience-id
```

Có thể cấu hình bao nhiêu tham số tùy ý.

<a id="csp-header"></a>
### Lưu ý đặc biệt về `connect-src` trong header CSP (Special attention to CSP header `connect-src`)

Để hỗ trợ giao thức OAuth 2.0, RabbitMQ thực hiện các lời gọi REST bất đồng bộ tới [endpoint OpenId Connect Discovery](https://openid.net/specs/openid-connect-discovery-1_0.html#ProviderConfigurationRequest). Nếu bạn ghi đè [header CSP](#csp) mặc định, phải bảo đảm chỉ thị CSP `connect-src` cho phép [endpoint OpenId Connect Discovery](https://openid.net/specs/openid-connect-discovery-1_0.html#ProviderConfigurationRequest).

Ví dụ, nếu cấu hình header CSP với giá trị `default-src 'self'`, thì theo mặc định bạn đang đặt `connect-src 'self'`, nghĩa là từ chối cho RabbitMQ truy cập mọi endpoint bên ngoài; do đó OAuth 2.0 bị vô hiệu.

Ngoài `connect-src`, RabbitMQ còn cần các chỉ thị CSP `unsafe-eval` và `unsafe-inline`, nếu không chức năng OAuth 2.0 có thể không hoạt động.

<a id="idp-initiated-logon"></a>
### Đăng nhập do bên cung cấp danh tính khởi tạo (Identity-Provider initiated logon)

Theo mặc định, management UI dùng **authorization code flow** của OAuth 2.0 để xác thực và phân quyền user. Tuy nhiên, có những kịch bản mà user muốn được tự động chuyển tới RabbitMQ mà không phải qua thêm luồng đăng nhập nào. Dùng OAuth 2.0 proxy và cổng thông tin web có thể tránh được các luồng đăng nhập thêm đó. Chỉ với một lần bấm, user đi thẳng tới management UI với token được lấy ngầm phía sau. Đây gọi là **đăng nhập do bên cung cấp danh tính khởi tạo**.

RabbitMQ có thiết lập `management.oauth_initiated_logon_type`, giá trị mặc định là `sp_initiated`. Để dùng **đăng nhập do bên cung cấp danh tính khởi tạo**, đặt nó là `idp_initiated`.

```ini
management.oauth_enabled = true
management.oauth_initiated_logon_type = idp_initiated
management.oauth_provider_url = https://my-web-portal
```

Với các thiết lập trên, management UI mở endpoint HTTP `/login`, chấp nhận `content-type: application/x-www-form-urlencoded` và chờ JWT token ở trường biểu mẫu `access_token`. Đây là endpoint mà cổng thông tin web sẽ chuyển hướng user tới để vào management UI. Ngoài ra, RabbitMQ còn chấp nhận JWT token trong header HTTP `Authorization` khi user vào management UI.

Với kiểu đăng nhập `sp_initiated`, không cần cấu hình `oauth_provider_url` nếu đã đặt `auth_oauth2.issuer`. Tuy nhiên, với luồng `idp_initiated`, URL `auth_oauth2.issuer` không nhất thiết là URL cần đưa user tới để xác thực. Khi đó, `management.oauth_provider_url` ghi đè URL `auth_oauth2.issuer`.

<a id="idp-initiated-logout"></a>
### Đăng xuất khi đăng nhập do bên cung cấp danh tính khởi tạo (Logout from Identity-Provider logon)

Nếu đã cấu hình `end_session_endpoint`, khi đăng xuất user được chuyển hướng tới endpoint đó. Nếu không, user được chuyển hướng tới `management.oauth_provider_url`. Dùng `end_session_endpoint` khi bên cung cấp danh tính phải đóng phiên của user và dọn dẹp trước khi chuyển hướng tới URL gốc của bên cung cấp danh tính.

Ví dụ sau dùng bên cung cấp danh tính `keycloak`. `end_session_endpoint` trỏ tới endpoint `sign_out` của một proxy:

```ini
auth_oauth2.issuer = https://keycloak:8443/realms/test
auth_oauth2.end_session_endpoint = https://localhost:8442/oauth2/sign_out?rd=https://keycloak:8443/realms/test/protocol/openid-connect/logout
```

<a id="support-multiple-resources"></a>
### Hỗ trợ nhiều tài nguyên OAuth 2.0 (Support multiple OAuth 2.0 resources)

#### Điều kiện tiên quyết (Prerequisite)

Để cấu hình nhiều tài nguyên OAuth 2.0 trong management UI, trước hết hãy [cấu hình chúng trong OAuth 2.0 plugin](../../how-to-manage-rabbitmq/03-authentication-and-authorization/03-02-oauth2.md#multiple-resource-servers). Giả sử bạn có cấu hình OAuth 2.0 plugin sau, gồm bốn tài nguyên OAuth 2.0:

```ini
auth_oauth2.issuer = http://some_idp_url
auth_oauth2.scope_prefix = rabbitmq.
auth_oauth2.resource_servers.1.id = rabbit_prod
auth_oauth2.resource_servers.2.id = rabbit_dev
auth_oauth2.resource_servers.3.id = rabbit_qa
auth_oauth2.resource_servers.4.id = rabbit_internal
```

Các phần tiếp theo cấu hình những tài nguyên này trong management UI.

#### Tài nguyên OAuth 2.0 hiển thị với user thế nào (How OAuth 2.0 resources are presented to users)

Khi có nhiều hơn một tài nguyên OAuth 2.0 được cấu hình trong management UI, RabbitMQ hiển thị một menu thả xuống bên cạnh nút có nhãn **Click here to logon**. Menu có một lựa chọn cho mỗi tài nguyên. Nhãn của lựa chọn mặc định là ID của tài nguyên, nhưng bạn có thể ghi đè.

> **Thông tin (info)**
>
> Các tài nguyên được liệt kê theo thứ tự cấu hình.

Có thể cấu hình một số tài nguyên dùng kiểu đăng nhập `sp_initiated` và số khác dùng `idp_initiated`. Có thể tắt một tài nguyên để nó không xuất hiện trong menu thả xuống.

#### Tùy chọn: đặt thiết lập chung cho mọi tài nguyên (Optionally set common settings for all resources)

Nếu đa số tài nguyên có chung một số giá trị cấu hình, đặt chúng như sau:

```ini
management.oauth_enabled = true
management.oauth_initiated_logon_type = sp_initiated
management.oauth_scopes = openid rabbitmq.tag:management rabbitmq.read:*/*
```

Ở đây ta đã cấu hình rằng mọi tài nguyên, hoặc đa số chúng, dùng kiểu đăng nhập `sp_initiated`, và các scope yêu cầu từ Authorization Server là `openid rabbitmq.tag:management rabbitmq.read:*/*`.

> **Thông tin (info)**
>
> `sp_initiated` là giá trị mặc định của `management.oauth_initiated_logon_type`, nên bạn không cần cấu hình nó.

#### Ghi đè oauth_initiated_logon_type mặc định cho từng tài nguyên (Override default oauth_initiated_logon_type for each resource)

Giả sử tài nguyên `rabbit_qa` cần kiểu đăng nhập `idp_initiated`, nhưng kiểu đăng nhập cấu hình cho mọi tài nguyên lại là `sp_initiated`. Cấu hình dưới đây ghi đè kiểu đăng nhập và cả URL của nhà cung cấp OAuth.

```ini
management.oauth_resource_servers.3.id = rabbit_qa
management.oauth_resource_servers.3.label = RabbitMQ QA
management.oauth_resource_servers.3.oauth_initiated_logon_type = idp_initiated
management.oauth_resource_servers.3.oauth_provider_url = http://qa_url
```

#### Đặt oauth_client_id, nếu cần, và nhãn cho từng tài nguyên (Set oauth_client_id setting, if required, and the label for each resource)

Tiếp theo, cấu hình `oauth_client_id` cho mỗi tài nguyên dùng kiểu đăng nhập `sp_initiated`.

Đây là thiết lập tối thiểu cho kiểu đăng nhập `sp_initiated`. Ví dụ sau hiển thị tài nguyên `rabbit_prod` với `oauth_client_id` và `label` của nó. Nếu không chỉ định `label`, management UI dùng `id` thay thế.

```ini
management.oauth_resource_servers.1.id = rabbit_prod
management.oauth_resource_servers.1.oauth_client_id = rabbit_prod_mgt_ui
management.oauth_resource_servers.1.label = RabbitMQ Production
```

Với cấu hình này, khi user chọn `RabbitMQ Production`, RabbitMQ bắt đầu *Authorization Code flow*, đưa user tới URL cấu hình trong `auth_oauth2.issuer` với các thiết lập sau:

- `client_id` : `rabbit_prod_mgt_ui`
- `resource` : `rabbit_prod`
- `scopes` : `openid rabbitmq.tag:management rabbitmq.read:*/*`

#### Cấu hình tham số bổ sung cho authorization endpoint và token endpoint (Configure extra parameters for authorization and token endpoints)

Một số nhà cung cấp OAuth 2.0 đòi hỏi thêm tham số trong yêu cầu gửi tới **authorization endpoint** và/hoặc **token endpoint**. Đây là các tham số tùy chỉnh và được chỉ định theo từng tài nguyên. Management UI đã gửi sẵn mọi tham số mà luồng OAuth 2.0 Authorization Code đòi hỏi.

Đây là ví dụ đặt tham số bổ sung tên `audience` cho cả hai endpoint của tài nguyên `some-resource-id`:

```ini
management.oauth_resource_servers.2.id = some-resource-id
management.oauth_resource_servers.2.oauth_authorization_endpoint_params.audience = some-resource-id
management.oauth_resource_servers.2.oauth_token_endpoint_params.audience = some-resource-id
```

#### Tùy chọn: không hiển thị một số tài nguyên trong management UI (Optionally do not expose some resources in the management UI)

Có thể bạn không muốn hiển thị mọi tài nguyên đã cấu hình trong OAuth 2.0 plugin. Trong ví dụ sau, tài nguyên `rabbit_internal` không được hiển thị, mà dành cho ứng dụng xác thực qua một trong các giao thức nhắn tin.

```ini
management.oauth_resource_servers.4.id = rabbit_internal
management.oauth_resource_servers.4.disabled = true
```

#### Ảnh chụp management UI không có Basic Authentication (Management UI screenshot without Basic Authentication)

Đây là bố cục management UI với cấu hình ở trên khi đã tắt basic authentication trong management UI (`management.oauth_disable_basic_auth = true`).

![Nhiều hơn một tài nguyên OAuth 2.0, với oauth_disable_basic_auth = true](https://raw.githubusercontent.com/rabbitmq/rabbitmq-website/main/docs/management/management-oauth-many.png)

#### Ảnh chụp management UI có Basic Authentication (Management UI screenshot with Basic Authentication)

Còn đây là management UI khi bật Basic Authentication (`management.oauth_disable_basic_auth = false`).

![Nhiều hơn một tài nguyên OAuth 2.0, với oauth_disable_basic_auth = false](https://raw.githubusercontent.com/rabbitmq/rabbitmq-website/main/docs/management/management-oauth-many-with-basic-auth.png)

<a id="preselect-auth-mechanism"></a>
### Chọn trước hoặc định trước cơ chế xác thực (Preselect or predetermine authentication mechanism)

Theo mặc định, khi vào trang chủ management UI, user thấy mọi cơ chế xác thực hiện có và chọn được cơ chế muốn dùng. Tuy nhiên, trong một số kịch bản, user có thể được đưa tới management UI với cơ chế xác thực đã chọn sẵn hoặc định sẵn. Nhờ vậy hệ thống bên ngoài có thể dẫn user vào một luồng xác thực cụ thể.

Để chọn trước hoặc định trước cơ chế xác thực, phải đưa user tới endpoint `/login` với các tham số yêu cầu phù hợp. Sau đó management UI chuyển hướng họ về trang chủ, được cấu hình theo cơ chế xác thực ưu tiên.

Các tham số yêu cầu sau điều khiển hành vi này:

#### Chế độ chọn trước (`preferred_auth_mechanism`) (Preselection Mode)

Dùng tham số yêu cầu `preferred_auth_mechanism` để chọn trước một phương thức xác thực mà vẫn hiển thị mọi lựa chọn.

- **Tài nguyên OAuth 2.0**: `/login?preferred_auth_mechanism=oauth2:rabbit_dev`

  - Mở rộng phần OAuth 2.0 và thu gọn phần basic authentication ở trang chủ
  - Chọn sẵn OAuth 2.0 resource server, như `rabbit_dev`

- **Basic authentication**: `/login?preferred_auth_mechanism=basic`

  - Mở rộng phần basic authentication và thu gọn phần OAuth 2.0

#### Chế độ nghiêm ngặt (`strict_auth_mechanism`) (Strict Mode)

Dùng tham số `strict_auth_mechanism` để chỉ hiển thị phương thức xác thực được chỉ định. Các phương thức khác bị ẩn.

- **Chỉ tài nguyên OAuth 2.0**: `/login?strict_auth_mechanism=oauth2:rabbit_dev`

  - Chỉ hiển thị nút **Click here to login** cho resource server `rabbit_dev`
  - Không hiển thị lựa chọn xác thực nào khác

- **Chỉ basic authentication**: `/login?strict_auth_mechanism=basic`

  - Chỉ hiển thị biểu mẫu basic authentication
  - Không hiển thị lựa chọn OAuth 2.0 nào

<a id="troubleshooting"></a>
### Xử lý sự cố (Troubleshooting)

[Xử lý sự cố truy cập management UI trong cluster có bật OAuth 2](../../how-to-manage-rabbitmq/03-authentication-and-authorization/03-13-troubleshooting-oauth2.md#management-ui) là hướng dẫn đi kèm, dành riêng cho các vấn đề thường gặp với OAuth 2.

<a id="http-api"></a>
## HTTP API (HTTP API)

<a id="http-api-endpoints"></a>
### Các endpoint của API (API Endpoints)

Xem [tham chiếu HTTP API](https://www.rabbitmq.com/docs/http-api-reference).

<a id="http-api-monitoring"></a>
### HTTP API và việc giám sát (HTTP API and Monitoring)

API này dành cho các tác vụ quan sát cơ bản. Nên dùng [Prometheus và Grafana](../../how-to-monitor-rabbitmq/01-prometheus.md) để lưu metric dài hạn, cảnh báo, phát hiện bất thường, v.v.

Có thể dùng bất kỳ node nào của cluster đã kích hoạt plugin `rabbitmq-management` để truy cập management UI hoặc HTTP API. Node đó sẽ liên hệ các node khác để lấy thống kê của chúng, rồi tổng hợp và trả kết quả cho client.

Khi dùng API trong cluster nhiều node, không cần liên hệ từng node qua HTTP API. Thay vào đó, hãy liên hệ một node ngẫu nhiên hoặc load balancer đặt trước cluster.

<a id="http-api-clients"></a>
### Client và công cụ cho HTTP API (HTTP API Clients and Tooling)

[rabbitmqadmin v2](../../how-to-manage-rabbitmq/01-cli/01-01-management-cli.md) là công cụ dòng lệnh tương tác với HTTP API.

Để tìm HTTP API client cho một số ngôn ngữ, xem [Công cụ cho nhà phát triển](https://www.rabbitmq.com/client-libraries/devtools).

<a id="http-body-size-limit"></a>
### Giới hạn kích thước phần thân yêu cầu HTTP (Maximum HTTP Request Body Limit)

Một vài endpoint HTTP API của RabbitMQ có thể nhận dữ liệu lớn, đáng chú ý nhất là endpoint dùng để [nhập định nghĩa](../../how-to-manage-rabbitmq/04-policies-and-parameters/04-03-definitions.md).

Giới hạn mặc định của phần thân yêu cầu HTTP là 20 MiB. Nếu cluster không dùng file định nghĩa lớn như vậy, có thể giảm giới hạn:

``` ini
# lowers the maximum HTTP request body size that will be accepted
# to 1 MiB
management.http.max_body_size = 1000000
```

Khi client gửi yêu cầu có phần thân vượt giới hạn, phản hồi `400 Bad Request` sẽ được trả về.

<a id="http-api-proxy"></a>
### Đặt reverse proxy trước HTTP API (Using a Reverse Proxy in front of the HTTP API)

Có thể cần đặt reverse proxy trước cluster RabbitMQ. Việc thiết lập reverse proxy cho RabbitMQ có thể đòi hỏi xử lý cẩn thận dấu gạch chéo được mã hóa trong đường dẫn nếu dùng virtual host mặc định (`/`).

Nếu không dùng virtual host mặc định, không cần các thiết lập bổ sung để hỗ trợ URI được mã hóa. Nói cách khác, cấu hình Nginx và Apache sẽ chỉ cần mức tối thiểu chuẩn như mọi dịch vụ HTTP khác.

#### Nginx (Nginx)

Nếu cấu hình truy cập HTTP API của RabbitMQ ở vị trí gốc (`/`), location không được có dấu gạch chéo ở cuối:

```nginxconf
# trailing slash in the location must be omitted only if default RabbitMQ virtual host is used
location / {
    proxy_pass http://rabbitmq-host:15672;
}
```

Nếu dùng vị trí khác để chuyển tiếp yêu cầu tới HTTP API, phải dùng quy tắc [viết lại URI](https://nginx.org/en/docs/http/ngx_http_rewrite_module.html#rewrite):

```nginxconf
# these rewrites are only if default RabbitMQ virtual host is used
location ~* /rabbitmq/api/(.*?)/(.*) {
    proxy_pass http://rabbitmq-host:15672/api/$1/%2F/$2?$query_string;
}

location ~* /rabbitmq/(.*) {
    rewrite ^/rabbitmq/(.*)$ /$1 break;
    proxy_pass http://rabbitmq-host:15672;
}
```

#### Apache (Apache)

Để hỗ trợ dấu gạch chéo được mã hóa trong URI, Apache đòi hỏi người dùng bật tường minh [`AllowEncodedSlashes`](https://httpd.apache.org/docs/2.4/mod/core.html)

```apacheconf
# required only if default RabbitMQ virtual host is used
AllowEncodedSlashes On
```

cho virtual host của Apache. Apache cần bật cả [mod_proxy](https://httpd.apache.org/docs/2.4/mod/mod_proxy.html) và [mod_proxy_http](https://httpd.apache.org/docs/2.4/mod/mod_proxy_http.html). Location cũng cần [thiết lập `nocanon`](https://httpd.apache.org/docs/2.4/mod/mod_proxy.html):

```apacheconf
ProxyPassReverse / http://rabbitmq-host:15672/
# "nocanon" is required only if default RabbitMQ virtual host is used
ProxyPass / http://rabbitmq-host:15672/ nocanon
```

<a id="configuration"></a>
## Cấu hình (Configuration)

Có một số tùy chọn cấu hình ảnh hưởng tới management plugin. Chúng được quản lý qua [file cấu hình](../../how-to-manage-rabbitmq/02-configuration/02-00-configure.md#configuration-files) chính của RabbitMQ.

Có thể cấu hình HTTP API và management UI dùng cổng hoặc giao diện mạng khác, bật HTTPS, v.v.

Tuy hiếm khi cần, có thể cấu hình nhiều listener (cổng), ví dụ để vừa bật HTTPS vừa giữ hỗ trợ cho client chỉ dùng được HTTP (không có TLS).

<a id="single-listener-port"></a>
### Cổng (Port)

Cổng được cấu hình bằng khóa `management.tcp.port`:

```ini
management.tcp.port = 15672
```

Có thể cấu hình giao diện mạng mà endpoint API dùng, tương tự [listener của giao thức nhắn tin](../../how-to-manage-rabbitmq/06-networking/06-01-networking.md#interfaces), bằng khóa `management.tcp.ip`:

```ini
management.tcp.ip = 0.0.0.0
```

Để kiểm tra node đang chạy dùng giao diện mạng và cổng nào, dùng `rabbitmq-diagnostics`:

```bash
rabbitmq-diagnostics -s listeners
# => Interface: [::], port: 15672, protocol: http, purpose: HTTP API
# => Interface: [::], port: 15671, protocol: https, purpose: HTTP API over TLS (HTTPS)
```

hoặc [các công cụ như `lsof`, `ss` hay `netstat`](../../how-to-manage-rabbitmq/06-networking/06-03-troubleshooting-networking.md#ports).

<a id="single-listener-https"></a>
### HTTPS (HTTPS)

Có thể cấu hình management plugin dùng HTTPS. Xem [hướng dẫn về TLS](../../how-to-manage-rabbitmq/06-networking/06-02-ssl.md) để tìm hiểu về tổ chức cấp chứng chỉ (CA), chứng chỉ và file khóa riêng.

```ini
management.ssl.port       = 15671
management.ssl.cacertfile = /path/to/ca_certificate.pem
management.ssl.certfile   = /path/to/server_certificate.pem
management.ssl.keyfile    = /path/to/server_key.pem
## This key must only be used if private key is password protected
# management.ssl.password   = bunnies
```

Có thể cấu hình thêm [các tùy chọn TLS](../../how-to-manage-rabbitmq/06-networking/06-02-ssl.md) cho listener HTTPS.

```ini
management.ssl.port       = 15671
management.ssl.cacertfile = /path/to/ca_certificate.pem
management.ssl.certfile   = /path/to/server_certificate.pem
management.ssl.keyfile    = /path/to/server_key.pem
## This key must only be used if private key is password protected
# management.ssl.password   = bunnies

management.ssl.honor_cipher_order   = true
management.ssl.honor_ecc_order      = true
management.ssl.client_renegotiation = false
management.ssl.secure_renegotiate   = true

management.ssl.versions.1 = tlsv1.2
management.ssl.versions.2 = tlsv1.1

management.ssl.ciphers.1 = ECDHE-ECDSA-AES256-GCM-SHA384
management.ssl.ciphers.2 = ECDHE-RSA-AES256-GCM-SHA384
management.ssl.ciphers.3 = ECDHE-ECDSA-AES256-SHA384
management.ssl.ciphers.4 = ECDHE-RSA-AES256-SHA384
management.ssl.ciphers.5 = ECDH-ECDSA-AES256-GCM-SHA384
management.ssl.ciphers.6 = ECDH-RSA-AES256-GCM-SHA384
management.ssl.ciphers.7 = ECDH-ECDSA-AES256-SHA384
management.ssl.ciphers.8 = ECDH-RSA-AES256-SHA384
management.ssl.ciphers.9 = DHE-RSA-AES256-GCM-SHA384

## Usually RabbitMQ nodes do not perform peer verification of HTTP API clients
## but it can be enabled if needed. Clients then will have to be configured with
## a certificate and private key pair.
##
## See ./ssl#peer-verification for details.
# management.ssl.verify = verify_peer
# management.ssl.fail_if_no_peer_cert = true
```

Dưới đây là cùng ví dụ đó ở [định dạng cấu hình cổ điển](../../how-to-manage-rabbitmq/02-configuration/02-00-configure.md#erlang-term-config-file).

> **Cảnh báo (warning)**
>
> Ví dụ theo định dạng cấu hình cổ điển chủ yếu được đưa ra cho đầy đủ. **Rất nên** dùng định dạng `rabbitmq.conf` hiện đại để cấu hình plugin này.

```erlang
%% The classic config format example is provided primarily for completeness sake,
%% using the modern `rabbitmq.conf` format for configuring this plugin is highly recommended.
[
  {rabbitmq_management,
   [
    {ssl_config, [{port,     15671},
                  {ssl,      true},
                  {cacertfile, "/path/to/ca_certificate.pem"},
                  {certfile,   "/path/to/server_certificate.pem"},
                  {keyfile,    "/path/to/server_key.pem"},

                  %% don't do peer verification to HTTPS clients
                  {verify,               verify_none},
                  {fail_if_no_peer_cert, false},

                  {client_renegotiation, false},
                  {secure_renegotiate,   true},
                  {honor_ecc_order,      true},
                  {honor_cipher_order,   true},

                  {versions,['tlsv1.2']},
                  {ciphers, ["ECDHE-ECDSA-AES256-GCM-SHA384",
                             "ECDHE-RSA-AES256-GCM-SHA384",
                             "ECDHE-ECDSA-AES256-SHA384",
                             "ECDHE-RSA-AES256-SHA384",
                             "ECDH-ECDSA-AES256-GCM-SHA384",
                             "ECDH-RSA-AES256-GCM-SHA384",
                             "ECDH-ECDSA-AES256-SHA384",
                             "ECDH-RSA-AES256-SHA384",
                             "DHE-RSA-AES256-GCM-SHA384"
                            ]}
                ]}
   ]}
 ].
```

<a id="multiple-listeners"></a>
### Dùng đồng thời HTTP và HTTPS (Using HTTP and HTTPS Together)

Có thể dùng cả HTTP và HTTPS trên các cổng khác nhau:

```ini
management.tcp.port       = 15672

management.ssl.port       = 15671
management.ssl.cacertfile = /path/to/ca_certificate.pem
management.ssl.certfile   = /path/to/server_certificate.pem
management.ssl.keyfile    = /path/to/server_key.pem
```

Cũng các khóa cấu hình này dùng được để cấu hình một listener duy nhất (chỉ HTTP hoặc HTTPS), và chúng giống các khóa mà [Web STOMP](./06-10-web-stomp.md) và [Web MQTT](./06-12-web-mqtt.md) dùng.

<a id="advanced-options"></a>
### Tùy chọn HTTP nâng cao (Advanced HTTP Options)

[Cowboy](https://github.com/ninenines/cowboy), web server nhúng mà management plugin dùng, có một số tùy chọn để tùy chỉnh hành vi của server. Phần lớn tùy chọn được đưa vào từ RabbitMQ 3.7.9.

#### Nén phản hồi (Response Compression)

Nén phản hồi được bật mặc định. Để bật tường minh, dùng `management.tcp.compress`:

```ini
management.tcp.compress = true
```

#### Thời gian chờ khi client không hoạt động (Client Inactivity Timeouts)

Một số endpoint HTTP API phản hồi nhanh, số khác có thể phải trả về hoặc truyền dần một tập dữ liệu lớn cho client (ví dụ hàng nghìn connection), hoặc thực hiện thao tác tốn thời gian tỉ lệ với đầu vào (ví dụ [nhập một file định nghĩa lớn](../../how-to-manage-rabbitmq/04-policies-and-parameters/04-03-definitions.md)). Khi đó, thời gian xử lý yêu cầu có thể vượt quá một số thời gian chờ ở web server cũng như ở HTTP client.

Có thể tăng thời gian chờ của Cowboy bằng các tùy chọn `management.tcp.idle_timeout`, `management.tcp.inactivity_timeout`, `management.tcp.request_timeout`.

 * `management.tcp.inactivity_timeout` điều khiển thời gian chờ khi connection TCP của client HTTP(S) không hoạt động. Khi hết thời gian này, HTTP server sẽ đóng connection.
 * `management.tcp.request_timeout` điều khiển khoảng thời gian client phải gửi một yêu cầu HTTP.
 * `management.tcp.idle_timeout` điều khiển khoảng thời gian client phải gửi thêm dữ liệu (nếu có) trong phạm vi một yêu cầu HTTP.

Nếu có load balancer hoặc proxy giữa HTTP client và HTTP server của management, giá trị `inactivity_timeout` và `idle_timeout` nên ít nhất bằng, và thường lớn hơn, các giá trị thời gian chờ và thời gian không hoạt động mà load balancer dùng.

Dưới đây là vài đoạn cấu hình ví dụ thay đổi các thời gian chờ:

```ini
# Configures HTTP (non-encrypted) listener timeouts
management.tcp.idle_timeout       = 120000
management.tcp.inactivity_timeout = 120000
management.tcp.request_timeout    = 10000
```

```ini
# Configures HTTPS (TLS-enabled) listener timeouts
management.ssl.idle_timeout       = 120000
management.ssl.inactivity_timeout = 120000
management.ssl.request_timeout    = 10000
```

Mọi giá trị tính bằng mili giây. Giá trị mặc định của chúng khác nhau:

 * `management.tcp.inactivity_timeout` mặc định là 300 giây
 * `management.tcp.request_timeout` mặc định là 60 giây
 * `management.tcp.idle_timeout` mặc định là 5 giây

Nếu cần đổi inactivity timeout hoặc idle timeout, giá trị `management.tcp.inactivity_timeout` nên bằng hoặc lớn hơn `management.tcp.idle_timeout`.

`management.tcp.request_timeout` thường không cần tăng, vì client gửi yêu cầu ngay sau khi thiết lập connection TCP.

<a id="http-logging"></a>
### Ghi log yêu cầu HTTP (HTTP Request Logging)

Theo mặc định, node RabbitMQ không [ghi log](../../how-to-manage-rabbitmq/02-configuration/02-02-logging.md) yêu cầu HTTP API nào.

Để bật ghi log truy cập HTTP API, dùng khóa `management.http_log_dir` để cấu hình đường dẫn một thư mục mà node có thể tạo các file log truy cập trong đó:

```ini
management.http_log_dir = /path/to/a/writeable/directory
```

Để thay đổi có hiệu lực, khởi động lại plugin hoặc node.

<a id="statistics-interval"></a>
### Khoảng thời gian thống kê (Statistics Interval)

Theo mặc định, server phát ra sự kiện thống kê mỗi 5 giây (`5000` ms). Các giá trị tốc độ message hiển thị trong management plugin được tính trên khoảng thời gian này.

Tăng giá trị này sẽ giảm mức dùng CPU của việc thu thập thống kê trong môi trường có nhiều thực thể phát ra thống kê, như [connection](../07-protocols/07-02-connections.md), [channel](../05-channels-and-reliability/05-00-channels.md), [queue](../03-queues/03-00-queues.md).

Để làm vậy, đặt khóa cấu hình `collect_statistics_interval` thành khoảng thời gian mong muốn tính bằng mili giây, rồi khởi động lại node:

```ini
# 15s
collect_statistics_interval = 15000
```

<a id="rates-mode"></a>
### Tốc độ message (Message Rates)

Theo mặc định, management plugin hiển thị tốc độ message toàn cục và theo từng queue, channel, exchange và vhost. Đây gọi là tốc độ message *cơ bản* (basic).

Nó còn có thể hiển thị tốc độ message cho mọi tổ hợp channel tới exchange, exchange tới queue, và queue tới channel. Đây gọi là tốc độ message *chi tiết* (detailed). Tốc độ chi tiết bị tắt mặc định, vì chúng có thể tốn nhiều bộ nhớ khi có nhiều tổ hợp channel, queue và exchange.

Ngoài ra, có thể tắt hẳn tốc độ message. Việc này giúp giảm mức dùng CPU của plugin.

Chế độ tốc độ message được điều khiển bằng khóa cấu hình `management.rates_mode`:

```ini
# supported values: basic, detailed, none
management.rates_mode = basic
```

Các giá trị được hỗ trợ là `basic` (mặc định), `detailed` và `none`.

<a id="sample-retention"></a>
### Thời gian giữ mẫu (điểm dữ liệu) (Sample (Data Point) Retention)

Management plugin giữ lại mẫu của một số dữ liệu như tốc độ message và độ dài queue. Tùy dữ liệu được giữ bao lâu, một số lựa chọn khoảng thời gian trên biểu đồ của UI có thể không đầy đủ hoặc không có.

Có ba chính sách:

 * `global`: giữ dữ liệu của trang tổng quan và trang virtual host bao lâu
 * `basic`: giữ dữ liệu của từng connection, channel, exchange và queue bao lâu
 * `detailed`: giữ dữ liệu tốc độ message giữa các cặp connection, channel, exchange và queue bao lâu (hiển thị ở mục "Message rates breakdown")

Dưới đây là một cấu hình ví dụ:

```ini
management.sample_retention_policies.global.minute  = 5
management.sample_retention_policies.global.hour    = 60
management.sample_retention_policies.global.day = 1200

management.sample_retention_policies.basic.minute = 5
management.sample_retention_policies.basic.hour   = 60

management.sample_retention_policies.detailed.10 = 5
```

Cấu hình trong ví dụ trên giữ dữ liệu toàn cục với độ phân giải 5 giây (lấy mẫu mỗi 5 giây) trong một phút, rồi độ phân giải 1 phút (60 giây) trong 1 giờ, rồi độ phân giải 20 phút trong một ngày. Nó giữ dữ liệu cơ bản với độ phân giải 5 giây trong 1 phút, độ phân giải 1 phút (60 giây) trong 1 giờ, và chỉ giữ dữ liệu chi tiết trong 10 giây.

Cả ba chính sách đều bắt buộc, và mỗi chính sách phải có ít nhất một thiết lập thời gian giữ.

<a id="disable-stats"></a>
### Tắt thống kê và thu thập metric (Disable Statistics and Metric Collection)

Có thể tắt thống kê trong UI và [HTTP API](#http-api) để chỉ dùng chúng cho thao tác. Điều này có thể hữu ích nếu đang dùng giải pháp giám sát bên ngoài như [Prometheus và Grafana](../../how-to-monitor-rabbitmq/01-prometheus.md). Nếu tắt thống kê theo bất kỳ cách nào dưới đây, mọi biểu đồ và thống kê chi tiết sẽ bị ẩn trong UI.

Để tắt hoàn toàn việc thu thập metric nội bộ, phải đặt cờ `disable_metrics_collector` trong plugin `rabbitmq_management_agent`. [Prometheus plugin](../../how-to-monitor-rabbitmq/01-prometheus.md) vẫn hoạt động ngay cả khi đã tắt thu thập.

```ini
management_agent.disable_metrics_collector = true
```

Tắt thu thập metric là lựa chọn nên ưu tiên khi dùng với hệ thống giám sát bên ngoài, vì nó giảm chi phí phụ mà việc thu thập và tổng hợp thống kê gây ra cho broker. Nếu chỉ tắt thống kê tạm thời, hoặc một số truy vấn [HTTP API](#http-api) không cần thống kê, có thể tắt việc tổng hợp thống kê trong plugin `rabbitmq_management`. Cờ tắt cũng có thể truyền trong chuỗi truy vấn của URI.

Vì hiện tại [Prometheus plugin](../../how-to-monitor-rabbitmq/01-prometheus.md) chưa báo cáo được tổng số của từng queue, có một tùy chọn cấu hình cho phép liệt kê `messages`, `messages_ready` và `messages_unacknowledged` ở endpoint `queues`.

Dưới đây là cấu hình ví dụ tắt thống kê nhưng vẫn trả về tổng số của từng queue ở trang `queues`:

```ini
management.disable_stats = true
management.enable_queue_totals = true
```

<a id="csp"></a>
### Content Security Policy (Content Security Policy (CSP))

Có thể cấu hình giá trị [header CSP](https://developer.mozilla.org/en-US/docs/Web/HTTP/CSP) mà phản hồi HTTP API dùng. Giá trị mặc định là `script-src 'self' 'unsafe-eval' 'unsafe-inline'; object-src 'self'`:

```ini
management.csp.policy = script-src 'self' 'unsafe-eval' 'unsafe-inline'; object-src 'self'
```

Giá trị có thể là bất kỳ chuỗi header CSP hợp lệ nào:

```ini
management.csp.policy = default-src https://rabbitmq.eng.example.local
```

Cũng có thể dùng ký tự đại diện:

```ini
management.csp.policy = default-src 'self' *.eng.example.local
```

Có thể dùng [chỉ thị `frame-ancestors`](https://developer.mozilla.org/en-US/docs/Web/HTTP/Headers/Content-Security-Policy/frame-ancestors) của CSP để ngăn việc nhúng management UI vào frame, giảm nguy cơ một số kiểu tấn công cross-frame scripting:

```ini
# prohibits iframe embedding of the UI
management.csp.policy = frame-ancestors 'none'
```

<a id="hsts"></a>
### Strict Transport Security (Strict Transport Security (HSTS))

Có thể cấu hình giá trị [header Strict Transport Security](https://developer.mozilla.org/en-US/docs/Web/HTTP/Headers/Strict-Transport-Security) mà phản hồi HTTP API dùng:

```ini
management.hsts.policy = max-age=31536000; includeSubDomains
```

<a id="cors"></a>
### Cross-origin Resource Sharing (Cross-origin Resource Sharing (CORS))

Theo mặc định, ứng dụng management UI từ chối truy cập từ các trang web có origin khác với nó, bằng cơ chế [Cross-Origin Resource Sharing](https://developer.mozilla.org/en-US/docs/Web/HTTP/CORS), còn gọi là CORS. Có thể cho phép một số origin:

```ini
management.cors.allow_origins.1 = https://origin1.org
management.cors.allow_origins.2 = https://origin2.org
```

Có thể cho phép mọi origin dùng API bằng ký tự đại diện. Điều này **rất không được khuyến khích** với những hệ thống mà ứng dụng UI có thể lộ ra công chúng.

```ini
management.cors.allow_origins.1 = *
```

Các yêu cầu pre-flight của CORS được trình duyệt lưu cache. Management plugin mặc định đặt thời gian hết hạn là 30 phút. Có thể thay đổi giá trị này; nó được cấu hình bằng giây:

```ini
management.cors.allow_origins.1 = https://origin1.org
management.cors.allow_origins.2 = https://origin2.org
management.cors.max_age         = 3600
```

<a id="other-security-headers"></a>
### Các header khác liên quan tới bảo mật (Other Security-related Headers)

Có thể đặt thêm vài header liên quan tới bảo mật cho phản hồi của management UI và HTTP API. Lưu ý rằng một số header đã được thay thế bằng CORS và các phát triển mới hơn trong lĩnh vực bảo mật trình duyệt.

Các header được hỗ trợ:

 * [`X-Frame-Options`](https://developer.mozilla.org/en-US/docs/Web/HTTP/Headers/X-Frame-Options)
 * [`X-Xss-Protection`](https://developer.mozilla.org/en-US/docs/Web/HTTP/Headers/X-XSS-Protection)
 * [`X-Content-Type-Options`](https://developer.mozilla.org/en-US/docs/Web/HTTP/Headers/X-Content-Type-Options)
 * [`Referrer-Policy`](https://developer.mozilla.org/en-US/docs/Web/HTTP/Headers/Referrer-Policy): `no-referrer` và `same-origin` ngăn việc gửi origin của management UI tới trang bên ngoài; nếu không có header này, trình duyệt mặc định dùng `strict-origin-when-cross-origin`, vốn có gửi origin

```ini
management.headers.content_type_options = nosniff
management.headers.xss_protection = 1; mode=block
management.headers.frame_options = DENY
management.headers.referrer_policy = no-referrer
```

Có thể kết hợp chúng với các header CORS, HSTS, CSP nói trên:

```ini
management.hsts.policy = max-age=31536000; includeSubDomains
management.csp.policy = default-src 'self'; script-src 'self' 'unsafe-eval'

management.headers.content_type_options = nosniff
management.headers.xss_protection = 1; mode=block
management.headers.frame_options = DENY
management.headers.referrer_policy = no-referrer
```

<a id="hide-allow-header"></a>
#### Ẩn response header Allow (Hiding the Allow Response Header)

Theo mặc định, management plugin thêm response header [`Allow`](https://developer.mozilla.org/en-US/docs/Web/HTTP/Headers/Allow) vào mọi phản hồi HTTP. Header này liệt kê mọi phương thức HTTP mà route khớp chấp nhận. Trong một số trường hợp, đội vận hành muốn ẩn thông tin này.

Khi đặt `management.http.hide_allow_header` là `true`, header `Allow` bị xóa khỏi mọi phản hồi **trừ** `405 Method Not Allowed`, nơi [RFC 9110](https://www.rfc-editor.org/rfc/rfc9110#section-10.2.1) đòi hỏi phải có nó:

```ini
management.http.hide_allow_header = true
```

Thiết lập này mặc định bị tắt (`false`).

<a id="login-session-timeout"></a>
### Thời gian hết hạn phiên đăng nhập (Login Session Timeout)

Sau khi user đăng nhập, phiên đăng nhập web UI mặc định hết hạn sau 8 giờ. Có thể cấu hình thời gian khác bằng thiết lập `login_session_timeout`.

Giá trị phải là số nguyên: nó điều khiển độ dài phiên đăng nhập tính bằng phút. Khi hết thời gian, user sẽ bị đăng xuất.

Ví dụ sau đặt thời gian hết hạn phiên là 1 giờ:

```ini
management.login_session_timeout = 60
```

<a id="path-prefix"></a>
### Tiền tố đường dẫn (Path Prefix)

Một số môi trường đòi hỏi tiền tố tùy chỉnh cho mọi yêu cầu HTTP tới management plugin. Thiết lập `management.path_prefix` cho phép đặt một tiền tố tùy ý cho mọi bộ xử lý yêu cầu HTTP trong management plugin.

Đặt `management.path_prefix` là `/my-prefix` nghĩa là mọi yêu cầu API dùng URI `host:port/my-prefix/api/[...]`

Trang đăng nhập management UI sẽ có URI `host:port/my-prefix/`. Lưu ý rằng trong trường hợp này *bắt buộc* phải có dấu gạch chéo ở cuối.

```ini
management.path_prefix = /my-prefix
```

<a id="require-definition-json-extension"></a>
### Chỉ cho tải lên file định nghĩa JSON (Restricting Definition Upload to JSON Files)

Một số hệ thống đòi hỏi kiểm tra chặt phần mở rộng tên file khi tải lên file định nghĩa. Khi bật, cả management UI và server đều kiểm tra rằng file tải lên có phần mở rộng `.json`.

Ở phía client, management UI đặt thuộc tính `accept=".json"` cho ô chọn file, báo trình duyệt chỉ hiển thị file `.json` trong hộp chọn file. Ở phía server, phần mở rộng tên file được kiểm tra độc lập trước khi file được xử lý.

Thiết lập cấu hình mới là `management.require_definition_json_extension`. Mặc định nó là `false` để tương thích ngược. Bất kể giá trị của nó, server luôn kiểm tra nội dung tải lên là JSON hợp lệ trước khi nhập.

```ini
management.require_definition_json_extension = true
```

Khi bật, file có phần mở rộng khác hoặc không có phần mở rộng bị từ chối với lỗi HTTP 400.

<a id="example-config"></a>
### Ví dụ (Example)

Một file cấu hình ví dụ cho RabbitMQ bật ghi log yêu cầu, tăng khoảng thời gian thống kê lên 10 giây, và đặt tường minh một số tham số liên quan khác về giá trị mặc định, sẽ trông như sau:

```ini
listeners.tcp.default = 5672

collect_statistics_interval = 10000

## Note: this uses the core `load_definitions` key over
## now deprecated `management.load_definitions`
# load_definitions = /path/to/exported/definitions.json

management.tcp.port = 15672
management.tcp.ip   = 0.0.0.0

management.ssl.port       = 15671
management.ssl.ip         = 0.0.0.0
management.ssl.cacertfile = /path/to/ca_certificate.pem
management.ssl.certfile   = /path/to/server_certificate.pem
management.ssl.keyfile    = /path/to/server_key.pem

management.http_log_dir = /path/to/rabbit/logs/http

management.rates_mode = basic

# Configure how long aggregated data (such as message rates and queue
# lengths) is retained.
# Your can use 'minute', 'hour' and 'day' keys or integer key (in seconds)
management.sample_retention_policies.global.minute    = 5
management.sample_retention_policies.global.hour  = 60
management.sample_retention_policies.global.day = 1200

management.sample_retention_policies.basic.minute   = 5
management.sample_retention_policies.basic.hour = 60

management.sample_retention_policies.detailed.10 = 5
```

<a id="load-definitions"></a>
## Nạp định nghĩa (schema) lúc khởi động (Loading Definitions (Schema) at Startup)

Node và cluster lưu những thông tin có thể coi là schema, metadata hoặc topology. User, vhost, queue, exchange, binding, runtime parameter đều thuộc loại này.

Có thể xuất và nhập định nghĩa qua [`rabbitmqctl`](../../how-to-manage-rabbitmq/01-cli/01-00-cli.md), [`rabbitmqadmin`](../../how-to-manage-rabbitmq/01-cli/01-01-management-cli.md) hoặc HTTP API do plugin này cung cấp.

Xem [hướng dẫn về định nghĩa](../../how-to-manage-rabbitmq/04-policies-and-parameters/04-03-definitions.md).

<a id="clustering"></a>
## Thu thập metric và HTTP API trong cluster (Metrics Collection and HTTP API in Clusters)

<a id="clustering-client-requests"></a>
### Yêu cầu của client (Client Requests)

Management plugin nhận biết được cluster. Có thể bật nó trên một hoặc nhiều node trong cluster, và xem được thông tin về toàn cluster dù kết nối tới node nào.

<a id="clustering-subset-of-nodes"></a>
### Chạy Management plugin trên một phần node (Running Management Plugin on a Subset of Nodes)

Có thể chỉ triển khai management plugin trên một phần node của cluster. Khi đó chỉ các node chạy plugin mới phục vụ được yêu cầu HTTP API của client. Để thu thập được metric của mọi node, vẫn phải bật plugin `rabbitmq-management-agent` trên từng node, nếu không sẽ không có metric của node đó.

<a id="clustering-inter-node-connectivity"></a>
### Truy vấn tổng hợp trong cluster (Aggregation Queries in Clusters)

Trong cluster, HTTP API thực hiện truy vấn trên toàn cluster khi xử lý yêu cầu của client, nghĩa là nó có thể bị ảnh hưởng bởi phân vùng mạng, mạng chậm và node không phản hồi.

Thời gian chờ của truy vấn tổng hợp giữa các node được điều khiển bằng [cơ chế net tick](../../how-to-manage-rabbitmq/06-networking/06-05-nettick.md). Giảm giá trị này có thể giúp giảm độ trễ do các node vừa mất phản hồi gây ra. Giá trị thấp hơn 10 giây **có thể tạo ra báo động giả và phải tránh**.

Trái với HTTP API, [endpoint giám sát Prometheus](../../how-to-monitor-rabbitmq/01-prometheus.md) chỉ phục vụ dữ liệu cục bộ của node, và thường không bị ảnh hưởng khi node khác trong cluster lỗi hoặc không sẵn sàng.

<a id="proxy"></a>
## Thiết lập proxy (reverse HTTP) ((Reverse HTTP) Proxy Setup)

Có thể đưa web UI ra qua bất kỳ proxy nào tuân theo RFC 1738. Cấu hình Apache mẫu sau minh họa các chỉ thị tối thiểu cần có để Apache tuân theo. Nó giả định management web UI ở cổng mặc định 15672:

```ini
AllowEncodedSlashes      NoDecode
ProxyPass         "/api" http://localhost:15672/api nocanon
ProxyPass         "/"    http://localhost:15672/
ProxyPassReverse  "/"    http://localhost:15672/
```

<a id="reset-stats"></a>
## Khởi động lại cơ sở dữ liệu thống kê (Restarting Statistics Database)

Cơ sở dữ liệu thống kê được lưu hoàn toàn trong bộ nhớ. Toàn bộ nội dung của nó là tạm thời và nên được coi như vậy.

Trong các phiên bản hiện đại, mỗi node có cơ sở dữ liệu thống kê riêng, chứa phần thống kê ghi nhận trên node đó.

Có thể khởi động lại cơ sở dữ liệu thống kê trên một node bằng `rabbitmqctl` hoặc endpoint HTTP API:

```
DELETE /api/reset/:node
```

```bash
rabbitmqctl eval 'rabbit_mgmt_storage:reset().'
```

Để đặt lại toàn bộ cơ sở dữ liệu thống kê trên mọi node, dùng

```
DELETE /api/reset
```

```bash
rabbitmqctl eval 'rabbit_mgmt_storage:reset_all().'
```

<a id="memory"></a>
## Phân tích mức dùng bộ nhớ và quản lý bộ nhớ (Memory Usage Analysis and Memory Management)

Có thể dùng management UI để xem mức dùng bộ nhớ của node, gồm cả phân tích chi tiết theo từng loại. Xem chi tiết ở hướng dẫn [Phân tích mức dùng bộ nhớ](../../how-to-manage-rabbitmq/08-resource-management/08-02-memory-use.md).

Cơ sở dữ liệu management được xây dựng từ các thống kê phát ra định kỳ, theo khoảng thời gian thống kê đã mô tả ở trên, hoặc khi một số thành phần được tạo/khai báo (ví dụ mở connection hay channel mới, khai báo queue) hoặc bị đóng/xóa. Tốc độ message không ảnh hưởng trực tiếp tới mức dùng bộ nhớ của cơ sở dữ liệu management.

Tổng lượng bộ nhớ mà cơ sở dữ liệu thống kê dùng tùy thuộc vào kích thước topology (ví dụ số queue), số connection và channel đồng thời, khoảng thời gian phát sự kiện, chế độ tốc độ đang dùng và các chính sách giữ dữ liệu.

Các thực thể phát ra thống kê (connection, channel, queue, node) làm việc đó theo định kỳ. Có thể cấu hình khoảng thời gian bằng khóa `collect_statistics_interval`:

```ini
# sets the interval to 30 seconds
collect_statistics_interval = 30000
```

Tăng khoảng thời gian lên 30-60 giây sẽ giảm mức dùng CPU và đỉnh mức dùng bộ nhớ ở những hệ thống có nhiều connection, channel và queue. Đổi lại, metric của các thực thể đó chỉ được làm mới mỗi 30-60 giây. Điều này có thể hoàn toàn hợp lý trong hệ thống production [được giám sát từ bên ngoài](../../how-to-monitor-rabbitmq/monitoring.md#monitoring-frequency), nhưng khiến management UI kém tiện hơn với người vận hành.

Có thể giới hạn mức dùng bộ nhớ của các tiến trình thu thập thống kê channel và thống kê chung bằng cách đặt kích thước tối đa của hàng đợi tồn đọng qua tham số `stats_event_max_backlog`. Nếu hàng đợi tồn đọng đầy, thống kê mới của channel và queue sẽ bị bỏ cho tới khi những thống kê trước đó được xử lý.

Cũng có thể đổi khoảng thời gian thống kê trong lúc chạy. Việc này không ảnh hưởng tới connection, channel hay queue đang có. Chỉ các thực thể phát thống kê mới bị ảnh hưởng.

```bash
rabbitmqctl eval 'application:set_env(rabbit, collect_statistics_interval, 60000).'
```

Có thể khởi động lại cơ sở dữ liệu thống kê (xem ở trên), nhờ đó buộc nó giải phóng toàn bộ bộ nhớ. Trang Overview của management UI có các nút đặt lại cơ sở dữ liệu thống kê cho từng node cũng như cho mọi node trong cluster.

<a id="publishing-consuming"></a>
## Publish và tiêu thụ qua HTTP API (Publishing and Consuming over HTTP API)

Có thể publish và tiêu thụ message bằng [HTTP API](#http-api). Cách nhắn tin này không được khuyến khích: hãy ưu tiên một trong các giao thức nhắn tin nhị phân mà RabbitMQ hỗ trợ. Publish và tiêu thụ theo cách đó hiệu quả hơn đáng kể, và cho phép dùng nhiều tính năng của giao thức nhắn tin như [confirm](../05-channels-and-reliability/05-02-confirms.md).

Publish qua HTTP API có thể có ích trong những môi trường không dùng được [connection nhắn tin sống lâu](../07-protocols/07-02-connections.md).

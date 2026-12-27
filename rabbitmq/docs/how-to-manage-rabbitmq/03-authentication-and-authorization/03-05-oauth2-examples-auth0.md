# Dùng [auth0.com](https://auth0.com) làm server OAuth 2.0 (Use auth0.com as OAuth 2.0 server)

> Nguồn: <https://www.rabbitmq.com/docs/oauth2-examples-auth0>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

Hướng dẫn này giải thích cách thiết lập OAuth 2.0 cho RabbitMQ với Auth0 làm Authorization Server theo các luồng sau:

* Truy cập [management UI](../../how-to-use-rabbitmq/06-plugins/06-01-management.md) qua trình duyệt
* Truy cập HTTP API management
* Xác thực và phân quyền ứng dụng

<a id="prerequisites-to-follow-this-guide"></a>
## Điều kiện tiên quyết để làm theo hướng dẫn (Prerequisites to follow this guide)

* Có tài khoản [Auth0](https://auth0.com/)
* Docker
* Bản clone cục bộ của [repository GitHub](https://github.com/rabbitmq/rabbitmq-oauth2-tutorial/tree/next), nhánh `next`, chứa mọi file cấu hình và script dùng trong ví dụ này.

<a id="create-rabbitmq-api"></a>
## Tạo API RabbitMQ (Create RabbitMQ API)

Trong Auth0, tài nguyên được ánh xạ sang Application API.

1. Sau khi đăng nhập tài khoản Auth0, vào **dashboard > Applications > APIs > Create an API**.
2. Đặt tên là `rabbitmq`. Điều quan trọng ở đây là `identifier`, phải mang tên *resource_server_id* đã cấu hình trong RabbitMQ. `identifier` này được đưa vào trường JWT `audience`. Trong trường hợp của ta, nó là `rabbitmq`.
3. Chọn `RS256` làm thuật toán ký.
4. Bật **RBAC**.
5. Bật **Add Permissions in the Access Token**.

### Cấu hình quyền trong API RabbitMQ (Configure permissions in RabbitMQ API)

1. Sửa API vừa tạo có tên `rabbitmq`.
2. Vào Permissions và thêm các quyền (scope) mà api này có thể cấp. Bạn sẽ thêm các scope sau:

	* `rabbitmq.read:*/*`
	* `rabbitmq.write:*/*`
	* `rabbitmq.configure:*/*`
	* `rabbitmq.tag:administrator`

### Tạo OAuth client cho management UI (Create an OAuth client for the Management UI)

Theo mặc định, với mỗi API ta tạo, một *Application* được tạo ra với tên là `identifier` của API. Một *Application* ứng với một **OAuth client**.

Vào **dashboard > Applications**, bạn sẽ thấy ứng dụng của mình trong danh sách. Một ứng dụng cho ta *client_id*, *client_secret* và một endpoint http gọi là *Domain*, nơi yêu cầu token.

<a id="create-application-rabbitmq-management"></a>
## Tạo Application rabbitmq-management (Create Application rabbitmq-management)

Một ứng dụng cho ta client-id và client-secret để management UI xác thực thay mặt người dùng cuối.

Trong phần settings, chọn:

* Application type : `Single Page applications`
* Allowed Callback URLs: `https://localhost:15671/js/oidc-oauth/login-callback.html`
* Allowed Web Origins: `https://localhost:15671`
* Allowed Origins (CORS): `https://localhost:15671`

<a id="create-a-user-for-management-ui-access"></a>
## Tạo user để truy cập management UI (Create a User for Management UI Access)

### Tạo user (Create user)

1. Vào **User Management** > **Users**.
2. Tạo một user. Đây là user bạn sẽ dùng để đăng nhập qua management UI.

### Tạo quyền và cấp quyền (Create permissions and grant them)

1. Vào **Roles**.
2. Tạo role tên `rabbitmq.tag:administrator`.
3. Vào **Permissions** và chọn mọi quyền.
4. Vào **Users** và bảo đảm user của ta có trong danh sách, nếu không thì thêm user đó vào danh sách user có role này.

<a id="configure-rabbitmq-to-authenticate-with-auth0"></a>
## Cấu hình RabbitMQ xác thực với Auth0 (Configure RabbitMQ to authenticate with Auth0)

Để cấu hình RabbitMQ, bạn cần lấy các thông tin sau từ Auth0:

1. Vào **dashboard > Applications > Applications**.
2. Bấm vào ứng dụng `rabbitmq-management`.
3. Ghi lại giá trị *Client ID*
4. Và ghi lại giá trị *Domain*
5. Dùng các giá trị ở hai trường *Client ID* và *Domain* đó trong file cấu hình RabbitMQ

Sao chép file cấu hình [conf/auth0/rabbitmq.conf.tmpl](https://github.com/rabbitmq/rabbitmq-oauth2-tutorial/blob/main/conf/auth0/rabbitmq.conf.tmpl) thành `rabbitmq.conf` (cùng thư mục với `rabbitmq.conf.tmpl`).

Sửa `rabbitmq.conf` như sau:

1. Thay `{Client ID}` bằng giá trị đã lấy ở trên.
2. Làm tương tự với `{Domain}`

> **Quan trọng (important)**
>
> Từ RabbitMQ 4.1.x, bạn phải cấu hình RabbitMQ đưa vào một tham số URI tên `audience` có giá trị khớp với giá trị của `auth_oauth2.resource_server_id`.
>
> Các phiên bản RabbitMQ trước luôn gửi tham số URI này. Nếu không cấu hình tham số URI bổ sung này, Auth0 coi token là không hợp lệ và RabbitMQ hiển thị lỗi "No authorized".
>
> [Hai dòng cấu hình này](https://github.com/rabbitmq/rabbitmq-oauth2-tutorial/blob/next/conf/auth0/rabbitmq.conf.tmpl#L8-L9) cấu hình tham số `audience` với giá trị `rabbitmq`.

<a id="start-rabbitmq"></a>
## Khởi động RabbitMQ (Start RabbitMQ)

Chạy các lệnh sau để khởi động RabbitMQ:

```bash
export MODE=auth0
make start-rabbitmq
```

<a id="verify-management-ui-flows"></a>
## Kiểm tra các luồng của management UI (Verify Management UI flows)

1. Vào management UI `https://localhost:15671`.
2. Bấm nút duy nhất, xác thực bằng user Auth0 thứ hai của bạn. Bạn sẽ được chuyển hướng trở lại management UI.

**Auth0** phát hành một access token như dưới đây. Claim `scope` chứa các scope được yêu cầu, cấu hình trong `management.oauth_scopes`, còn claim `permissions` chứa mọi scope bạn đã cấu hình cho user này trong Auth0. RabbitMQ đọc scope từ claim `scope` nhưng cũng đọc từ claim có tên cấu hình trong `auth_oauth2.additional_scopes_key`, giá trị là `permissions`.

```javascript
{
  "iss": "https://dev-tm5ebsbbdcbqddcj.us.auth0.com/",
  "sub": "auth0|66d980b862efcd9f5144f42a",
  "aud": [
    "rabbitmq",
    "https://dev-tm5ebsbbdcbqddcj.us.auth0.com/userinfo"
  ],
  "iat": 1725533554,
  "exp": 1725619954,
  "scope": "openid profile rabbitmq.tag:administrator",
  "azp": "IC1fqsSjkQq2cVsYyHUuQyq30OAYuUv2",
  "permissions": [
    "rabbitmq.configure:*/*",
    "rabbitmq.read:*/*",
    "rabbitmq.tag:administrator",
    "rabbitmq.write:*/*"
  ]
}
```

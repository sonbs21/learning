# Dùng Microsoft Entra ID (trước đây gọi là Microsoft Azure AD) làm server OAuth 2.0 (Use Microsoft Entra ID (formerly known as Microsoft Azure AD) as OAuth 2.0 server)

> Nguồn: <https://www.rabbitmq.com/docs/oauth2-examples-entra-id>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

Hướng dẫn này giải thích cách thiết lập OAuth 2.0 cho RabbitMQ với Microsoft Entra ID làm Authorization Server theo các luồng sau:

 * Truy cập management UI qua trình duyệt bằng Entra ID (API phiên bản 2.0)

<a id="prerequisites-to-follow-this-guide"></a>
## Điều kiện tiên quyết để làm theo hướng dẫn (Prerequisites to follow this guide)

* Có [tài khoản Azure](https://portal.azure.com)
* Docker
* OpenSSL
* Bản clone cục bộ của [repository GitHub](https://github.com/rabbitmq/rabbitmq-oauth2-tutorial/tree/next) (nhánh `next`), chứa mọi file cấu hình và script dùng trong ví dụ này.

<a id="register-your-app"></a>
## Đăng ký ứng dụng (Register your app)

Khi dùng **Entra ID làm server OAuth 2.0**, ứng dụng client của bạn (ở đây là RabbitMQ) cần một cách để tin cậy các security token do **Microsoft identity platform** phát hành cho nó.

1. Bước đầu để thiết lập sự tin cậy đó là **đăng ký ứng dụng** với identity platform trong Entra ID.

   > **Mẹo (tip)**
   >
   > Tìm hiểu thêm về [đăng ký ứng dụng trong Entra ID](https://docs.microsoft.com/en-us/azure/active-directory/develop/quickstart-register-app)

2. Sau khi đăng nhập tài khoản ở [Entra ID Portal](https://portal.azure.com), vào **Entra ID** (dùng thanh tìm kiếm nếu không dễ thấy).
3. Ở menu điều hướng bên trái, bấm **App Registrations**. Sau đó chọn **New registration**.
4. Ở khung **Register an application**, cung cấp thông tin sau:

    * **Name**: tên bạn muốn đặt cho ứng dụng (vd: *rabbitmq-oauth2*)
    * **Supported Account Types**: chọn **Accounts in this organizational directory only (Default Directory only - Single tenant)** (hướng dẫn này tập trung vào lựa chọn này cho đơn giản)
    * Ở danh sách thả xuống **Select a platform**, chọn **Single-page application (SPA)**
    * Cấu hình **Redirect URI** là: `https://localhost:15671/js/oidc-oauth/login-callback.html`

    > **Quan trọng (important)**
    >
    > Entra ID chỉ cho phép URI `https` làm **Redirect URI**. Để biết cách [bật HTTPS cho management UI của RabbitMQ](../../how-to-use-rabbitmq/06-plugins/06-01-management.md#single-listener-https) trên cổng `15671`, xem hướng dẫn về management UI.

5. Bấm **Register**.

   ![Ứng dụng OAuth 2.0 trên Entra ID](https://raw.githubusercontent.com/rabbitmq/rabbitmq-website/main/docs/oauth2-examples-entra-id/entra-id-oauth-registered-app.png)

   Ghi lại các giá trị sau, vì bạn sẽ cần chúng để cấu hình `rabbitmq_auth_backend_oauth2` phía RabbitMQ:

   * Directory (tenant ID)
   * Application (client) ID

<a id="create-oauth-20-roles-for-your-app"></a>
## Tạo role OAuth 2.0 cho ứng dụng (Create OAuth 2.0 roles for your app)

Role của ứng dụng được định nghĩa bằng [Entra ID portal](https://portal.azure.com) trong quá trình đăng ký ứng dụng. Khi một user đăng nhập ứng dụng, Entra ID phát ra claim `roles` cho mỗi role mà user hoặc service principal được cấp (bạn sẽ xem nó ở cuối tutorial này).

> **Thông tin (info)**
>
> Để tìm hiểu thêm về role trong Entra ID, xem [tài liệu Entra ID](https://docs.microsoft.com/en-us/azure/active-directory/develop/howto-add-app-roles-in-azure-ad-apps)

1. Vẫn ở [Entra ID Portal](https://portal.azure.com), quay lại trang chủ **Entra ID**.

2. Ở menu bên trái, bấm **App Registrations** rồi bấm **tên ứng dụng** để mở khung **Overview** của ứng dụng.

### Tạo role cho phép truy cập management UI (Create a role to allow access to Management UI)

1. Ở menu bên trái, bấm **App Roles**.

2. Sau đó bấm **Create App Role** để tạo một role OAuth 2.0 dùng để cấp quyền truy cập Management UI của RabbitMQ.

3. Ở menu bên phải vừa mở, cung cấp thông tin được yêu cầu:

    * **Display Name**: tên bạn muốn đặt cho role (vd: *Management UI Admin*)
    * **Allowed member types**: Both (Users/Groups + Applications)
    * **Value**: `{Application_ID}.tag:administrator` (trong đó *Application_ID* là giá trị *Application (client) ID* đã ghi lại trước đó trong tutorial này)
    * **Description**: mô tả ngắn role này để làm gì (ở đây chỉ là cấp quyền admin cho Management UI của RabbitMQ)
    * **Do you want to enable this app role**: `yes` (tích vào ô)

4. Bấm **Apply**.

### Tạo role cấp quyền configure trên mọi tài nguyên (Create a role to grant configure permission on all resources)

1. Bấm **Create App Role** lần nữa. Giờ bạn sẽ tạo một role OAuth 2.0 dùng để cấp quyền configure cho mọi tài nguyên trên mọi vhost của RabbitMQ.

2. Ở menu bên phải vừa mở, điền form như sau:

    * **Display Name**: tên bạn muốn đặt cho role (vd: *Configure All Vhosts*)
    * **Allowed member types**: Both (Users/Groups + Applications)
    * **Value**: `{Application_ID}.configure:*/*` (trong đó *Application_ID* là giá trị *Application (client) ID* đã ghi lại trước đó trong tutorial này)
    * **Description**: mô tả ngắn role này để làm gì (ở đây là cấp quyền configure mọi tài nguyên trên mọi vhost có trên bản RabbitMQ)
    * **Do you want to enable this app role**: `yes` (tích vào ô)

3. Bấm **Apply**.

<a id="assign-app-roles-to-users"></a>
## Gán role của ứng dụng cho user (Assign App Roles to Users)

Giờ đã tạo một số role cho ứng dụng, bạn vẫn cần gán chúng cho một số user.

1. Vẫn ở [Entra ID Portal](https://portal.azure.com), quay lại trang chủ **Entra ID** và ở menu bên trái, bấm **Enterprise Applications**.

2. Ở menu bên trái mới, chọn **Manage -> All applications**. Dùng **Search Bar** và/hoặc các bộ lọc có sẵn để tìm ứng dụng của bạn.

    ![Enterprise Applications trên Entra ID](https://raw.githubusercontent.com/rabbitmq/rabbitmq-website/main/docs/oauth2-examples-entra-id/entra-id-enterprise-application.png)

3. Bấm vào ứng dụng vừa tạo mà bạn muốn gán role cho user/group, rồi ở menu điều hướng bên trái, chọn **Manage -> Users and groups**.

4. Bấm **Add user/group** để mở khung **Add Assignment**.

5. Bên dưới **Users**, bấm *None Selected* và ở khung **Users** vừa mở bên phải, tìm và chọn các user/group bạn muốn gán role.

6. Sau khi chọn user và group, bấm nút **Select**.

7. Quay lại khung **Add assignment**, bên dưới **Select a Role**, bấm *None Selected* và ở khung **Select a role** vừa mở bên phải, tìm và chọn role bạn muốn gán cho các user đã chọn.

    > **Mẹo (tip)**
    >
    > Nếu ứng dụng chỉ có một role, role đó được tự động chọn và mặc định bị làm mờ.

8. Chọn một role (mỗi lần chỉ chọn được một role), bấm nút **Select**, rồi bấm nút **Assign** để hoàn tất việc gán user và group cho ứng dụng.

9. Lặp lại các thao tác cho mọi role bạn muốn gán.

<a id="create-a-scope-for-management-ui-access"></a>
## Tạo scope để truy cập management UI (Create a Scope for Management UI Access)

Còn một bước cấu hình cuối. Không có bước này, `access_token` do **Entra ID** trả về không hợp lệ. RabbitMQ không kiểm tra được chữ ký của nó vì `access_token` đó dành cho tài nguyên của Microsoft. Trước hết, bạn cần tạo một scope gắn với ứng dụng đã đăng ký cho management UI của RabbitMQ như sau:

1. Vào **App registrations**.
2. Bấm vào ứng dụng của bạn.
3. Vào mục **Manage** ở menu trái và chọn **Expose an API**.
4. Bấm **Add a scope**.
5. Nhập một tên, vd. `management-ui`. Nhập cùng tên đó cho **Admin consent display name** cùng một mô tả rồi lưu.
6. Scope có tên `api://{Application (client) ID}/{scope_name}`.

Xem phần cuối để biết scope này được dùng để cấu hình RabbitMQ như thế nào.

<a id="configure-custom-signing-keys"></a>
## Cấu hình khóa ký tùy chỉnh (Configure Custom Signing Keys)

Tạo khóa ký cho ứng dụng là tùy chọn, nhưng nếu đã tạo khóa tùy chỉnh thì phải cấu hình RabbitMQ tương ứng. Trong ví dụ sau, thay `{Application(client) ID}` bằng *Application(client) ID* thực tế.

```ini
auth_oauth2.discovery_endpoint_params.appid = {Application(client) ID}
```

Xem thêm tài liệu Microsoft Entra về [cấu hình khóa ký tùy chỉnh](https://learn.microsoft.com/en-us/entra/identity-platform/jwt-claims-customization#validate-token-signing-key).

<a id="configure-rabbitmq-to-use-entra-id-as-oauth-20-authentication-backend"></a>
## Cấu hình RabbitMQ dùng Entra ID làm backend xác thực OAuth 2.0 (Configure RabbitMQ to Use Entra ID as OAuth 2.0 Authentication Backend)

Cấu hình phía **Entra ID** đã xong. Tiếp theo, cấu hình RabbitMQ dùng các tài nguyên này.

Sao chép [rabbitmq.conf.tmpl](https://github.com/rabbitmq/rabbitmq-oauth2-tutorial/tree/next/conf/entra/rabbitmq.conf.tmpl) từ repository tutorial thành `rabbitmq.conf`. File phải nằm cùng thư mục với `rabbitmq.conf.tmpl`.

Sửa file `rabbitmq.conf` mới như sau:

1. Thay `{Directory (tenant) ID}` bằng giá trị đã ghi lại trước đó là **Directory (tenant) ID**
2. Thay `{Application(client) ID}` bằng giá trị đã ghi lại là **Application (client) ID**
3. Nếu bạn quyết định cấu hình ứng dụng với khóa ký tùy chỉnh, cần bỏ chú thích dòng cấu hình sau. Điều này bắt buộc, nếu không endpoint `jwks_uri` do OpenID Discovery endpoint công bố sẽ không chứa khóa ký tùy chỉnh của ứng dụng.

> *Ghi chú của người dịch:* ở mục 1, trang gốc viết nhầm là lấy giá trị **Application (client) ID**.

```ini
#...

management.oauth_enabled = true
management.oauth_client_id = {Application(client) ID}
management.oauth_scopes = openid profile api://{Application(client) ID}/rabbitmq

auth_oauth2.resource_server_id = {Application(client) ID}
auth_oauth2.additional_scopes_key = roles
auth_oauth2.issuer = https://login.microsoftonline.com/{Directory (tenant) ID}/v2.0

#...
```

<a id="start-rabbitmq"></a>
## Khởi động RabbitMQ (Start RabbitMQ)

Chạy các lệnh sau để chạy docker image RabbitMQ:

```bash
export MODE=entra
make start-rabbitmq
```

Lệnh này khởi động một container Docker tên `rabbitmq`, có Management UI/API của RabbitMQ bật HTTPS và được cấu hình dùng Entra ID của bạn làm backend xác thực OAuth 2.0, dựa trên thông tin bạn đã cung cấp trong `rabbitmq.conf` ở các bước trước của tutorial này.

<a id="automatic-generation-of-a-tls-certificate-and-key-pair"></a>
## Tự động tạo chứng chỉ TLS và cặp khóa (Automatic generation of a TLS Certificate and Key Pair)

> **Quan trọng (important)**
>
> Entra ID chỉ cho phép URI `https` làm **Redirect URI**. Để biết cách [bật HTTPS cho management UI của RabbitMQ](../../how-to-use-rabbitmq/06-plugins/06-01-management.md#single-listener-https) trên cổng `15671`, xem hướng dẫn về management UI.

Khi bạn chạy `make start-rabbitmq` lần đầu với `MODE=entra`, trước khi RabbitMQ được triển khai, một chứng chỉ TLS được tạo cho RabbitMQ để nó lắng nghe trên cổng HTTPS 15671.

Script tạo các file sau trong `conf/entra/certs`:

* **cacert.pem**: một certificate authority tùy chỉnh dùng để tạo và ký chứng chỉ tự ký cho RabbitMQ
* **cert.pem**: một chứng chỉ tự ký (cn=localhost)
* **key.pem**: private key gắn với chứng chỉ `cert.pem`

Các file này sẽ được mount vào container `rabbitmq` ở phần sau của tutorial, nơi chúng được dùng để cấu hình HTTPS cho Management UI và HTTP API của RabbitMQ.

<a id="verify-rabbitmq-management-ui-access"></a>
## Kiểm tra truy cập management UI của RabbitMQ (Verify RabbitMQ Management UI access)

Vào Management UI của RabbitMQ `https://localhost:15671`. Tùy trình duyệt, bỏ qua các cảnh báo bảo mật (do bạn đang dùng chứng chỉ tự ký) để tiếp tục.

Ở trang Management UI của RabbitMQ, bấm nút **Click here to log in**, xác thực bằng **user Entra ID** của bạn. Lần đầu, nhiều khả năng bạn sẽ phải cho phép (tùy chính sách áp dụng cho Entra AD phía bạn).

> **Mẹo (tip)**
>
> Ở lần đăng nhập đầu, bạn có thể gặp lỗi tên `AADSTS90008`. Đây là [vấn đề đã biết](https://docs.microsoft.com/en-us/ansrs/questions/671457/after-34accept34-on-consent-prompt-on-azure-sso-lo.html#answer-893848).
>
> Bấm nút **Click here to log in** lần nữa và lỗi sẽ biến mất.

Cuối cùng, bạn sẽ được chuyển hướng trở lại Management UI của RabbitMQ.

Entra AD phát hành một access token như dưới đây. Các quyền được quản lý trong claim `roles`. Bạn đã cấu hình RabbitMQ với `{extra_scopes_source, <<"roles">>},`, nghĩa là RabbitMQ dùng các scope trong claim `roles` để xác định quyền cho user đã đăng nhập.

```javascript
{
  "aud": "30b61ef8-72d7-4e40-88f2-6e16c8d3fd88",
  "iss": "https://sts.windows.net/1ffc6121-590e-4aa5-bf47-c348674069cb/",
  "iat": 1655740039,
  "nbf": 1655740039,
  "exp": 1655744211,
  "acr": "1",
  "aio": "AUQAu/8TAAAAjvwucwL4nZe83vNZvg6A7sAPscI9zsGvRs8EuT7aVhubpmhRnxJ+X7nbkISoP5eBBMxoi2yiCclnH2Ocjjzsqw==",
  "amr": [
    "wia"
  ],
  "appid": "30b61ef8-72d7-4e40-88f2-6e16c8d3fd88",
  "appidacr": "1",
  "email": "baptiste.daroit@company.com",
  "idp": "https://sts.windows.net/b3f4f7c2-72ce-4192-aba4-d6c7719b5766/",
  "in_corp": "true",
  "ipaddr": "xxx.xxx.xxx.xxx",
  "name": "Baptiste DA ROIT",
  "oid": "cf2df3b4-03df-4e1e-b5c0-f232932aaead",
  "rh": "0.AR8AgCG80x7L90C1mhVBBXQzQjgoklctsdBMtgYVWFwc4tgfAMQ.",
  "roles": [
    "30b61ef8-72d7-4e40-88f2-6e16c8d3fd88.tag:monitoring",
    "30b61ef8-72d7-4e40-88f2-6e16c8d3fd88.configure:*/*"
  ],
  "scp": "User.Read",
  "sub": "6aBzW3a1FOTTrnlZEuC1SmwG0sRjVgQU49DvrYK6Rqg",
  "tid": "1ffc6121-590e-4aa5-bf47-c348674069cb",
  "unique_name": "baptiste.daroit@company.com",
  "uti": "QHqwThTqQEK9iMdnRuD_AA",
  "ver": "1.0"
}
```

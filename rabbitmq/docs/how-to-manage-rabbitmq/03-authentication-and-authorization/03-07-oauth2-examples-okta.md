# Dùng Okta làm server OAuth 2.0 (Use Okta as OAuth 2.0 server)

> Nguồn: <https://www.rabbitmq.com/docs/oauth2-examples-okta>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

Minh họa cách xác thực bằng giao thức OAuth 2.0 với Okta làm Authorization Server theo các luồng sau:

1. Truy cập [management UI](../../how-to-use-rabbitmq/06-plugins/06-01-management.md) qua trình duyệt

<a id="prerequisites-to-follow-this-guide"></a>
## Điều kiện tiên quyết để làm theo hướng dẫn (Prerequisites to follow this guide)

* Có [tài khoản Okta](https://www.okta.com)
* Docker
* Bản clone cục bộ của [repository GitHub](https://github.com/rabbitmq/rabbitmq-oauth2-tutorial/tree/next), nhánh `next`, chứa mọi file cấu hình và script dùng trong ví dụ này.

<a id="create-your-app-integration-in-okta-ui"></a>
## Tạo app integration trong giao diện Okta (Create your app integration in Okta UI)

Khi dùng **Okta làm server OAuth 2.0**, ứng dụng client của bạn (ở đây là RabbitMQ) cần một cách để tin cậy các security token do **Okta OIDC Sign-In Widget** phát hành cho nó.

Bước đầu để thiết lập sự tin cậy đó là **tạo ứng dụng** với identity platform trong Okta. Để tìm hiểu thêm về đăng ký ứng dụng trong Okta, xem [tài liệu Okta](https://help.okta.com/en-us/Content/Topics/Apps/Apps_App_Integration_Wizard_OIDC.htm).

Sau khi đăng nhập tài khoản ở [Okta](https://www.okta.com), làm theo các bước dưới đây:

1. Trong Admin Console, vào Applications.
1. Bấm Create App Integration.
1. Để tạo app integration OIDC, chọn **OIDC - OpenID Connect** làm Sign-in method.
1. Chọn loại ứng dụng để tích hợp với Okta. Chọn **Single-Page Application(SPA)**.
1. Bấm Next.

App Integration Wizard cho OIDC có ba phần:

Trong General Settings, cung cấp thông tin sau:

  - **Name**: tên app integration: đặt tên cho app integration của bạn (vd: *rabbitmq-oauth2*)
  - **Grant type**: chọn **Authorization Code** và **Refresh Token**
  - **Redirect URI**:
    * Ở **Sign-in redirect URIs**, nhập https://localhost:15671/js/oidc-oauth/login-callback.html
    * Cấu hình **Sign-out redirect URIs** là https://localhost:15671

Trong Trusted Origins (cho app integration loại Web và Native), chọn **giữ giá trị mặc định**.

Trong Assignments, chọn **Allow everyone in your organization to access**.

> **Cảnh báo (warning)**
>
> Hãy tắt `Federation Broker Mode`. Thử nghiệm của chúng tôi cho thấy nếu bật `Federation Broker Mode` (điều Okta khuyến nghị) thì không thể gán ứng dụng này cho group và user.

Cuối cùng, chuẩn bị sao chép và lưu một giá trị sẽ hiện ở một trong các màn hình tiếp theo, rồi bấm **Save**.

> **Quan trọng (important)**
>
> Sau khi bấm **Save**, ghi lại các giá trị sau, chúng cần cho việc cấu hình RabbitMQ sau này:
>
> * **ClientID**

<a id="create-okta-oauth-20-authorization-server-scopes-and-claims"></a>
## Tạo Authorization Server, scope và claim OAuth 2.0 trong Okta (Create Okta OAuth 2.0 Authorization Server, Scopes and Claims)

Authorization server dùng để xác thực user và phát hành access token dùng để truy cập tài nguyên được bảo vệ. Trong Okta, có thể dùng authorization server để định nghĩa scope, về bản chất là các quyền xác định user truy cập được tài nguyên nào. Bằng cách định nghĩa scope, bạn kiểm soát được mức truy cập của từng user tới tài nguyên.

Đây là các bước tạo scope cho group `admin` và `dev` bằng authorization server mặc định trong Okta:

1. Đăng nhập tài khoản Okta và vào tab **Authorization Servers** trong Okta Console ở **Security-> API**.

2. Bấm vào authorization server mặc định có sẵn.

> **Mẹo (tip)**
>
> Ghi lại các trường sau gắn với authorization server mặc định, vì bạn sẽ cần chúng sau này để cấu hình RabbitMQ.
>
> * **Issuer**.
> * **Metadata URI**.

3. Bấm tab **Scopes** rồi bấm nút **Add Scope**.

4. Nhập `admin` làm tên scope và mô tả nếu muốn.

5. Lặp lại bước 4 để tạo scope cho `dev`.

6. Lưu thay đổi.

Và dưới đây là các bước tạo claim cho **role** để phân biệt group `admin` và `dev` khi xác thực bằng authorization server mặc định trong Okta:

1. Đăng nhập tài khoản Okta và vào tab **Authorization Servers** trong Okta Console ở **Security-> API**.

2. Bấm vào authorization server mặc định có sẵn.

3. Bấm tab **Claims** rồi bấm nút **Add Claim**.

4. Nhập `role` làm tên claim.

5. Chọn **Access Token** ở Include in token type.

6. Chọn **Expression** ở Value type

7. Ở trường **Value**, nhập biểu thức sau:
  `isMemberOfGroupName("admin") ? "admin" : isMemberOfGroupName("monitoring") ? "monitoring" : ""`

8. Bấm create.

**Lưu ý**: biểu thức trên trả về một claim tên `role` với giá trị `admin` nếu user là thành viên group `admin`, và `monitoring` nếu user là thành viên group `monitoring`:

### Tạo group cho phép truy cập management UI (Create Groups to Allow Access to Management UI)

1. Đăng nhập Okta Admin Dashboard và vào trang **Groups** bằng cách bấm tab **Groups** ở menu trên cùng.

2. Bấm nút **Add Group** ở góc trên bên phải trang.

3. Trong hộp thoại **Add Group**, nhập tên group ở trường **Group Name**. Bạn cũng có thể nhập mô tả ở trường **Description**, dù không bắt buộc.

4. Nếu muốn thêm thành viên ngay, bấm nút **Add People** ở phần **Members** của hộp thoại. Bạn có thể tìm user theo tên hoặc địa chỉ email, và thêm họ vào group bằng cách chọn tên rồi bấm nút **Add**.

5. Nếu muốn đặt quy tắc cho group, bấm tab **Rules** trong hộp thoại. Quy tắc group cho phép tự động thêm hoặc bớt user khỏi group theo các tiêu chí như tên miền email, chức danh hoặc phòng ban.

6. Khi cấu hình xong, bấm nút **Create Group** để tạo group.

<a id="assign-app-and-users-to-groups"></a>
## Gán ứng dụng và user vào group (Assign App and Users to Groups)

Bước tiếp theo là gán một user vào một group trong Okta và cấp cho họ quyền truy cập ứng dụng gắn với group đó. Trong trường hợp của ta, ta muốn gán một số user vào group `dev` và `admin`, và gán ứng dụng `rabbitmq-oauth2` cho cả hai group.

1. Đăng nhập Okta Admin Dashboard và vào trang **Users** bằng cách bấm tab **Directory** ở menu trên cùng, rồi chọn **People**.

2. Tìm user bạn muốn gán vào group và bấm tên họ để mở hồ sơ user.

3. Trong hồ sơ user, bấm tab **Groups** để xem các group mà user đang là thành viên.

4. Để thêm user vào một group, bấm nút **Add Group** ở góc trên bên phải trang. Chọn group bạn muốn từ danh sách group có sẵn, rồi bấm nút **Add** để thêm user vào group.

5. Để cấp cho user quyền truy cập ứng dụng gắn với group, vào tab **Applications** trong hồ sơ user. Tìm ứng dụng bạn muốn cấp quyền và bấm tên ứng dụng để mở cài đặt.

6. Trong cài đặt ứng dụng, bấm tab **Assignments** để xem các user và group đang được gán cho ứng dụng.

7. Để thêm user vào ứng dụng, bấm nút **Assign** ở góc trên bên phải trang. Chọn group bạn muốn gán user từ danh sách group có sẵn, rồi bấm nút **Assign** để gán user vào ứng dụng cho group đó.

8. Lặp lại các bước 4-7 để thêm user vào các group và ứng dụng khác.

Sau khi thêm user vào đúng các group và ứng dụng, họ sẽ truy cập được ứng dụng và mọi tài nguyên gắn với các group đó.

<a id="create-access-policy-and-rule"></a>
## Tạo access policy và rule (Create access policy and rule)

Bước này là cần thiết, nếu không token sẽ không mang scope nào được cấp cho user.

1. Tạo access policy theo [hướng dẫn này](https://developer.okta.com/docs/guides/customize-authz-server/main/#create-access-policies).
2. Tạo rule cho access policy theo [hướng dẫn này](https://developer.okta.com/docs/guides/customize-authz-server/main/#create-rules-for-each-access-policy).

<a id="optional-test-the-tokens-issued-by-okta"></a>
## [Tùy chọn] Thử các token do Okta phát hành ([Optional] Test the tokens issued by Okta)

Bước này hoàn toàn tùy chọn nhưng có thể giúp bạn tiết kiệm thời gian.

1. Vào **default Authorization Server**.
2. Bấm tab **Token Preview**.
3. Điền mọi trường. Ở **grant type**, chọn `Authorization Code`.
4. Bấm nút **Preview Token**.
5. Kiểm tra claim `role` xem có chứa các role bạn đã gán cho user không.

<a id="configure-rabbitmq-to-use-okta-as-oauth-20-authentication-backend"></a>
## Cấu hình RabbitMQ dùng Okta làm backend xác thực OAuth 2.0 (Configure RabbitMQ to use Okta as OAuth 2.0 Authentication Backend)

Cấu hình phía Okta đã xong. Bước tiếp theo là cấu hình RabbitMQ dùng các tài nguyên đã tạo.

Các giá trị sau sẽ cần ở các bước tiếp theo:

* **okta_client_app_ID**: ứng dụng Okta đã đăng ký ở trên để dùng với RabbitMQ
* **okta-Issuer**: **default Authorization server**
* **okta-Metadata-URI**: **default Authorization server**

Sao chép [rabbitmq.conf.tmpl](https://github.com/rabbitmq/rabbitmq-oauth2-tutorial/tree/next/conf/okta/rabbitmq.conf.tmpl) thành `rabbitmq.conf` (cùng thư mục với `rabbitmq.conf.tmpl`). Có một file cấu hình thứ hai, [advanced.config](https://github.com/rabbitmq/rabbitmq-oauth2-tutorial/tree/next/conf/okta/advanced.config), bạn giữ nguyên. Đây là cấu hình nâng cao của RabbitMQ, ánh xạ scope RabbitMQ sang các quyền đã cấu hình trong Okta.

Sửa `rabbitmq.conf` như sau:

1. Thay `{okta_client_app_ID}` bằng **okta_client_app_ID** của bạn
2. Thay `{okta-issuer}` bằng **okta-Issuer** của bạn
3. Bảo đảm **okta-Metadata-URI** khớp với giá trị `{okta-issuer}/.well-known/oauth-authorization-server` hoặc `{okta-issuer}/.well-known/openid-configuration`
4. Nếu không, bạn cần xác định đường dẫn theo sau uri trong `{okta-issuer}` và cập nhật `auth_oauth2.discovery_endpoint_path` cho phù hợp. Chẳng hạn, nếu **okta-Metadata-URI** là `{okta-issuer}/some-other-endpoint`, bạn cập nhật `auth_oauth2.discovery_endpoint_path` thành giá trị `some-other-endpoint`.

Ánh xạ các role đã cấu hình trong Okta, như `monitoring` và `admin`, được cấu hình ở cuối file `rabbitmq.conf`. Ví dụ:

```ini
#...
auth_oauth2.scope_aliases.admin = okta.read:*/* okta.write:*/* okta.configure:*/* okta.tag:administrator
auth_oauth2.scope_aliases.monitoring = okta.tag:management okta.read:*/
#...
```

### Về OpenId Discovery Endpoint (About OpenId Discovery Endpoint)

RabbitMQ dùng đường dẫn discovery endpoint OpenId tiêu chuẩn `.well-known/openid-configuration`. Okta hỗ trợ đường dẫn này bên cạnh `.well-known/oauth-authorization-server`. Khác biệt duy nhất quan sát được khi viết hướng dẫn này là đường dẫn sau trả về nhiều giá trị hơn trong thuộc tính json `claims_supported`.

File cấu hình mẫu của RabbitMQ trong ví dụ này để dòng dưới ở dạng chú thích, nghĩa là RabbitMQ dùng đường dẫn tiêu chuẩn. Nếu gặp vấn đề, hãy thử bỏ chú thích dòng này.

```
#auth_oauth2.discovery_endpoint_path = .well-known/oauth-authorization-server
```

<a id="start-rabbitmq"></a>
## Khởi động RabbitMQ (Start RabbitMQ)

Chạy các lệnh sau để chạy docker image RabbitMQ:

```
export MODE=okta
make start-rabbitmq
```

<a id="verify-rabbitmq-management-ui-access"></a>
## Kiểm tra truy cập management UI của RabbitMQ (Verify RabbitMQ Management UI Access)

Vào Management UI của RabbitMQ `https://localhost:15671`. Tùy trình duyệt, bỏ qua các cảnh báo bảo mật (do dùng [chứng chỉ tự ký](../06-networking/06-02-ssl.md#peer-verification)) để tiếp tục.

Ở trang Management UI của RabbitMQ, bấm nút **Click here to log in**, xác thực bằng **user okta** của bạn.

Khi đăng nhập thành công, bạn sẽ được chuyển hướng trở lại Management UI của RabbitMQ.

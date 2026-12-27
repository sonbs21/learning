# Dùng đăng nhập do Identity Provider khởi tạo (Use Identity Provider Initiated Logon)

> Nguồn: <https://www.rabbitmq.com/docs/oauth2-examples-idp-initiated>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

Bài này cho biết cách thiết lập đăng nhập do Identity Provider khởi tạo, dùng UAA làm authorization server và một ứng dụng web Node.js mẫu làm cổng web.

Cổng web đóng vai trò nhà cung cấp danh tính, cho phép user truy cập management UI bằng một cú bấm nhờ một token OAuth 2.0 đã lấy trước từ authorization server.

```
      | Idp (for example, UAA) |
            /\
             | 2. get token
             |
     | Web app Portal |  ---------> | RabbitMQ | <---+
           /\                  |         |           | 4. 302 direct to overview page
            |                  |         |           |    with cookie
            |                  |         +-----------+
            |                  |
    1. user requests             3. POST https://rabbitmq:15671/login
          access                    with access_token
       to the management UI

```

Truy cập [management UI](../../how-to-use-rabbitmq/06-plugins/06-01-management.md) từ trình duyệt.

<a id="prerequisites-to-follow-this-guide"></a>
## Điều kiện tiên quyết để làm theo hướng dẫn (Prerequisites to follow this guide)

* Docker
* Bản clone cục bộ của [repository GitHub](https://github.com/rabbitmq/rabbitmq-oauth2-tutorial/tree/next), nhánh `next`, chứa mọi file cấu hình và script dùng trong ví dụ này

> **Thông tin (info)**
>
> Các lệnh dùng để khởi động UAA, RabbitMQ và cổng web tự động tạo các chứng chỉ x.509 cần cho HTTPS.

<a id="deploy-uaa"></a>
## Triển khai UAA (Deploy UAA)

Để khởi động UAA, chạy:

```bash
make start-uaa
```

Để kiểm tra UAA có đang chạy không, chạy:

```bash
docker ps | grep uaa
```

<a id="deploy-rabbitmq"></a>
## Triển khai RabbitMQ (Deploy RabbitMQ)

Để khởi động RabbitMQ, chạy:

```bash
export MODE=portal
OAUTH_PROVIDER=uaa make start-rabbitmq
```

> **Mẹo (tip)**
>
> Bảo đảm RabbitMQ được triển khai đúng phiên bản bạn mong đợi bằng cách tìm `Running RabbitMQ (<image>:<image_tag>) with` trong `docker logs rabbitmq`.

> **Thông tin (info)**
>
> Để khởi động một phiên bản RabbitMQ cụ thể, hãy chạy lệnh này thay thế:

```bash
MODE=portal OAUTH_PROVIDER=uaa IMAGE=rabbitmq IMAGE_TAG=<YourVersion> make start-rabbitmq
```

<a id="deploy-portal"></a>
## Triển khai Portal (Deploy Portal)

Để khởi động Portal, chạy:

```bash
make start-portal
```

<a id="verify-management-ui-flows"></a>
## Kiểm tra các luồng của management UI (Verify management UI flows)

Để kiểm tra các luồng của management UI:

1. Vào portal `https://localhost:3000`.
2. Bấm nút **https://localhost:15671 for rabbit_idp_user**, nút này chuyển hướng bạn tới management UI của RabbitMQ ở trạng thái đã xác thực.

> **Thông tin (info)**
>
> `rabbit_idp_user` là OAuth Client mà portal dùng để lấy access token cho việc thử luồng này. OAuth Client này được khai báo trong UAA.

> **Cảnh báo (warning)**
>
> Khi vào `https://localhost:3000`, bạn nhận được cảnh báo của trình duyệt vì lỗi `net::ERR_CERT_AUTHORITY_INVALID`. Lý do là portal dùng chứng chỉ tự ký. Bấm `Proceed to localhost (unsafe)` để chấp nhận.

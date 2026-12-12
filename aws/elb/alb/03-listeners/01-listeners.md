# Listener của Application Load Balancer

> Nguồn: [Listeners for your Application Load Balancers](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/load-balancer-listeners.html)

- **Listener** là tiến trình kiểm tra các yêu cầu kết nối theo **protocol và port** bạn cấu hình.
- Trước khi dùng ALB, phải thêm **ít nhất một listener**. Không có listener, load balancer **không nhận được traffic** từ client.
- Các **rule** của listener quyết định cách load balancer định tuyến request tới target đã đăng ký (như EC2 instance).

**Nội dung:**
- [Cấu hình listener](#cấu-hình-listener) · [Attribute của listener](#attribute-của-listener) · [Default action](#default-action)
- [Tạo HTTP listener](02-create-http-listener.md) · [SSL certificate](03-ssl-certificates.md) · [Security policy](04-security-policies.md) · [Tạo HTTPS listener](05-create-https-listener.md) · [Cập nhật HTTPS listener](06-update-https-listener.md)
- [Listener rule](07-listener-rules/01-listener-rules.md) · [Mutual TLS](08-mutual-tls/01-mutual-tls.md) · [Xác thực người dùng](09-user-authentication.md) · [JWT verification](10-jwt-verification.md) · [X-Forwarded header](11-x-forwarded-headers.md) · [Sửa HTTP header](12-header-modification/01-header-modification.md) · [Xóa listener](13-delete-listener.md)

## Cấu hình listener

Listener hỗ trợ:
- **Protocol:** HTTP, HTTPS
- **Port:** 1–65535

- Dùng **HTTPS listener** để **giảm tải việc mã hóa/giải mã** cho load balancer, giúp ứng dụng tập trung vào business logic. Nếu protocol là HTTPS, phải triển khai **ít nhất một SSL server certificate** trên listener. Xem [Tạo HTTPS listener](05-create-https-listener.md).
- Nếu cần **target tự giải mã** HTTPS thay vì load balancer, tạo **Network Load Balancer** với **TCP listener port 443**. Với TCP listener, load balancer chuyển traffic mã hóa tới target **không giải mã**. Xem [User Guide for Network Load Balancers](https://docs.aws.amazon.com/elasticloadbalancing/latest/network/).

### WebSockets
- ALB **hỗ trợ sẵn WebSocket**. Có thể nâng cấp kết nối HTTP/1.1 thành WebSocket (`ws` hoặc `wss`) bằng **HTTP connection upgrade**.
- Khi nâng cấp, kết nối TCP dùng cho request (tới load balancer và tới target) trở thành **kết nối WebSocket persistent** giữa client và target, đi qua load balancer.
- Dùng được WebSocket với cả HTTP và HTTPS listener. Các tùy chọn của listener áp dụng cho cả kết nối WebSocket lẫn traffic HTTP.
- WebSocket **không hỗ trợ** cho request định tuyến tới target group **bật target optimizer**.
- Xem [How the WebSocket Protocol Works](https://docs.aws.amazon.com/AmazonCloudFront/latest/DeveloperGuide/distribution-working-with.websockets.html#distribution-working-with.websockets.how-it-works).

### HTTP/2
- ALB hỗ trợ sẵn **HTTP/2 với HTTPS listener**. Gửi được tới **128 request song song** trên một kết nối HTTP/2.
- Có thể dùng **protocol version** để gửi request tới target bằng HTTP/2 — xem [Target group](../04-target-groups/01-target-groups.md).
- Vì HTTP/2 dùng front-end connection hiệu quả hơn, bạn có thể thấy **ít kết nối hơn** giữa client và load balancer.
- **Không dùng được server-push** của HTTP/2.

**Mutual TLS** của ALB hỗ trợ HTTP/2 ở cả mode passthrough và verify. Xem [Mutual TLS](08-mutual-tls/01-mutual-tls.md).

Xem thêm [Request routing](https://docs.aws.amazon.com/elasticloadbalancing/latest/userguide/how-elastic-load-balancing-works.html#request-routing).

## Attribute của listener

| Attribute | Mô tả |
|---|---|
| `routing.http.request.x_amzn_mtls_clientcert_serial_number.header_name` | Đổi tên header request **X-Amzn-Mtls-Clientcert-Serial-Number**. |
| `routing.http.request.x_amzn_mtls_clientcert_issuer.header_name` | Đổi tên header **X-Amzn-Mtls-Clientcert-Issuer**. |
| `routing.http.request.x_amzn_mtls_clientcert_subject.header_name` | Đổi tên header **X-Amzn-Mtls-Clientcert-Subject**. |
| `routing.http.request.x_amzn_mtls_clientcert_validity.header_name` | Đổi tên header **X-Amzn-Mtls-Clientcert-Validity**. |
| `routing.http.request.x_amzn_mtls_clientcert_leaf.header_name` | Đổi tên header **X-Amzn-Mtls-Clientcert-Leaf**. |
| `routing.http.request.x_amzn_mtls_clientcert.header_name` | Đổi tên header **X-Amzn-Mtls-Clientcert**. |
| `routing.http.request.x_amzn_tls_version.header_name` | Đổi tên header **X-Amzn-Tls-Version**. |
| `routing.http.request.x_amzn_tls_cipher_suite.header_name` | Đổi tên header **X-Amzn-Tls-Cipher-Suite**. |
| `routing.http.response.server.enabled` | Cho phép hoặc xóa header response **server**. |
| `routing.http.response.strict_transport_security.header_value` | Báo trình duyệt chỉ truy cập site qua HTTPS; mọi lần truy cập HTTP sau đó tự chuyển sang HTTPS. |
| `routing.http.response.access_control_allow_origin.header_value` | Các origin được phép truy cập server. |
| `routing.http.response.access_control_allow_methods.header_value` | Các HTTP method được phép khi truy cập từ origin khác. |
| `routing.http.response.access_control_allow_headers.header_value` | Các header được dùng trong request. |
| `routing.http.response.access_control_allow_credentials.header_value` | Trình duyệt có gửi credential (cookie, xác thực) khi gửi request hay không. |
| `routing.http.response.access_control_expose_headers.header_value` | Các header trình duyệt được phép lộ cho client gửi request. |
| `routing.http.response.access_control_max_age.header_value` | Thời gian (giây) được cache kết quả preflight request. |
| `routing.http.response.content_security_policy.header_value` | Các hạn chế trình duyệt thực thi để giảm rủi ro một số loại tấn công. |
| `routing.http.response.x_content_type_options.header_value` | MIME type khai báo trong header **Content-Type** có phải được tuân theo, không đổi hay không. |
| `routing.http.response.x_frame_options.header_value` | Trình duyệt có được hiển thị trang trong **frame**, **iframe**, **embed** hoặc **object** hay không. |

## Default action

- Mỗi listener có một **default action**, còn gọi là **default rule**.
- Default rule **không xóa được** và **luôn được thực hiện cuối cùng**.
- Có thể tạo thêm rule, gồm **priority**, một hoặc nhiều **action**, một hoặc nhiều **condition**. Thêm hoặc sửa rule bất kỳ lúc nào. Xem [Listener rule](07-listener-rules/01-listener-rules.md).

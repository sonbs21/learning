# Sửa HTTP header cho ALB

> Nguồn: [HTTP header modification for your Application Load Balancer](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/header-modification.html)

ALB hỗ trợ **sửa HTTP header** cho cả **request** và **response**, giúp kiểm soát traffic và bảo mật tốt hơn **mà không phải sửa code ứng dụng**. Bật tính năng: xem [Bật sửa HTTP header](02-enable-header-modification.md).

## Đổi tên header mTLS/TLS

Cho phép cấu hình **tên** các header mTLS và TLS mà ALB sinh ra và thêm vào request — hỗ trợ ứng dụng mong đợi header theo định dạng riêng.

| Header | Mô tả |
|---|---|
| `X-Amzn-Mtls-Clientcert-Serial-Number` | Giúp target định danh và xác minh certificate cụ thể mà client trình trong TLS handshake. |
| `X-Amzn-Mtls-Clientcert-Issuer` | Giúp target xác thực client certificate bằng cách định danh CA đã cấp. |
| `X-Amzn-Mtls-Clientcert-Subject` | Cung cấp chi tiết về thực thể được cấp certificate — dùng cho định danh, xác thực, phân quyền và log trong mTLS. |
| `X-Amzn-Mtls-Clientcert-Validity` | Giúp target kiểm tra certificate còn trong thời hạn (chưa hết hạn, không dùng quá sớm). |
| `X-Amzn-Mtls-Clientcert-Leaf` | Cung cấp **leaf certificate** của client từ mTLS handshake để server xác thực client và xác minh chuỗi certificate. |
| `X-Amzn-Mtls-Clientcert` | Mang **toàn bộ client certificate** để target xác minh tính xác thực, kiểm tra chuỗi và xác thực client. |
| `X-Amzn-TLS-Version` | Cho biết **phiên bản TLS** đã dùng — đánh giá mức bảo mật, xử lý sự cố, tuân thủ. |
| `X-Amzn-TLS-Cipher-Suite` | Cho biết **tổ hợp thuật toán mật mã** đã dùng trong TLS — đánh giá bảo mật, xử lý lỗi tương thích, tuân thủ policy. |

## Thêm response header

- **Insert header** cho phép ALB thêm các **response header liên quan bảo mật**, gồm **HSTS**, **CORS** và **CSP**.
- Mặc định các header này **rỗng**; khi rỗng, ALB **không sửa** header đó.
- Khi bật một response header, ALB **thêm header với giá trị đã cấu hình vào mọi response**. Nếu response của target **đã có** header đó, ALB **thay giá trị** bằng giá trị đã cấu hình; nếu chưa, ALB thêm mới.

| Header | Mô tả |
|---|---|
| `Strict-Transport-Security` | Bắt trình duyệt **chỉ dùng HTTPS** trong một khoảng thời gian, chống man-in-the-middle, hạ cấp protocol và lỗi người dùng — đảm bảo traffic client↔target luôn được mã hóa. |
| `Access-Control-Allow-Origin` | Kiểm soát **origin nào** được truy cập resource trên target, cho phép dùng chéo origin an toàn và chặn truy cập trái phép. |
| `Access-Control-Allow-Methods` | Liệt kê **HTTP method** được phép trong request chéo origin. |
| `Access-Control-Allow-Headers` | Liệt kê các header tùy chỉnh/không đơn giản mà client được gửi trong request chéo origin. |
| `Access-Control-Allow-Credentials` | Client có nên gửi **credential** (cookie, HTTP auth, client certificate) trong request chéo origin không. |
| `Access-Control-Expose-Headers` | Liệt kê các response header bổ sung mà client được đọc trong request chéo origin. |
| `Access-Control-Max-Age` | Thời gian trình duyệt được **cache kết quả preflight**, giảm số request OPTIONS lặp lại. |
| `Content-Security-Policy` | Ngăn tấn công injection như **XSS** bằng cách kiểm soát script, style, ảnh và resource khác mà site được tải/chạy. |
| `X-Content-Type-Options` | Với directive `no-sniff`, ngăn trình duyệt **đoán MIME type** — nội dung chỉ được hiểu theo `Content-Type` khai báo. |
| `X-Frame-Options` | Chống **click-jacking** bằng cách kiểm soát trang có được nhúng trong frame không. Giá trị như `DENY`, `SAMEORIGIN` ngăn nội dung bị nhúng vào frame không tin cậy. |

## Tắt header

- Cho phép **xóa header `server:awselb/2.0`** khỏi response, giảm lộ thông tin cụ thể về server.
- Attribute: **`routing.http.response.server.enabled`** — `true` hoặc `false`, mặc định **`true`**.

## Giới hạn

- Giá trị header gồm:
  - Chữ và số: `a-z`, `A-Z`, `0-9`
  - Ký tự đặc biệt: ``_ :;.,\/'?!(){}[]@<>=-+*#&`|~^%``
- Giá trị attribute **không quá 1K byte**.
- ELB chỉ **kiểm tra cơ bản** giá trị header có hợp lệ không; **không** xác nhận được giá trị có được hỗ trợ cho header cụ thể hay không.
- Đặt **giá trị rỗng** cho attribute → ALB **quay về hành vi mặc định**.

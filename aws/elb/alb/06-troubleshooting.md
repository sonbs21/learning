# Xử lý sự cố ALB

> Nguồn: [Troubleshoot your Application Load Balancers](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/load-balancer-troubleshooting.html)

**Nội dung:**
- [Target đã đăng ký không in service](#target-đã-đăng-ký-không-in-service)
- [Client không kết nối được load balancer internet-facing](#client-không-kết-nối-được-load-balancer-internet-facing)
- [Request gửi tới custom domain không tới load balancer](#request-gửi-tới-custom-domain-không-tới-load-balancer)
- [HTTPS trả về "NET::ERR_CERT_COMMON_NAME_INVALID"](#https-trả-về-neterr_cert_common_name_invalid)
- [Load balancer có processing time tăng cao](#load-balancer-có-processing-time-tăng-cao)
- [Load balancer trả response code 000](#load-balancer-trả-response-code-000)
- [Load balancer sinh lỗi HTTP](#load-balancer-sinh-lỗi-http)
- [Target sinh lỗi HTTP](#target-sinh-lỗi-http)
- [Certificate ACM không dùng được](#certificate-acm-không-dùng-được)
- [Không hỗ trợ multi-line header](#không-hỗ-trợ-multi-line-header)
- [Xử lý target không khỏe bằng resource map](#xử-lý-target-không-khỏe-bằng-resource-map)
- [Xử lý sự cố target optimizer](#xử-lý-sự-cố-target-optimizer)

## Target đã đăng ký không in service

Target mất lâu hơn mong đợi để vào trạng thái `InService` có thể đang **trượt health check**. Target không in service tới khi **qua một health check**. Xem [Health check](04-target-groups/03-health-checks/01-health-checks.md). Kiểm tra lần lượt:

**Security group không cho phép traffic**
- Security group của instance phải cho phép traffic từ load balancer trên **health check port** và **health check protocol**. Thêm rule vào security group của instance cho phép mọi traffic từ **security group của load balancer**.
- Security group của load balancer phải cho phép traffic **tới instance**.

**Network ACL không cho phép traffic**
- NACL của **subnet chứa instance** phải cho phép **inbound** trên health check port và **outbound** trên **ephemeral port (1024–65535)**.
- NACL của **subnet chứa node load balancer** phải cho phép **inbound** trên ephemeral port và **outbound** trên health check port và ephemeral port.

**Ping path không tồn tại**
- Tạo một trang trên target để làm health check và chỉ định path của nó làm **ping path**.

**Kết nối timeout**
- Từ trong mạng, kiểm tra kết nối trực tiếp tới **private IP** của target bằng health check protocol. Nếu thất bại, instance có thể đang **quá tải** → thêm target hoặc tăng capacity.
- Nếu kết nối được, có thể trang health check **phản hồi chậm hơn timeout** → dùng trang đơn giản hơn hoặc chỉnh thiết lập health check.

**Target không trả success code**
- Mặc định success code là **200**. Có thể chỉ định thêm success code khi cấu hình health check (xem [Matcher](04-target-groups/03-health-checks/01-health-checks.md#thiết-lập-health-check)).

**Response của target sai định dạng hoặc lỗi kết nối**
- Ứng dụng trên target phải phản hồi health check request. Header **`Host`** của health check request là **private IP của target**, kèm port nếu **không phải port mặc định**. Ví dụ target IP `10.0.0.10`, health check port `8080` → `Host: 10.0.0.10:8080`; port `80` → `Host: 10.0.0.10`. Có thể cần cấu hình **virtual host** hoặc config mặc định để phản hồi.
- Thuộc tính health check request:
  - `User-Agent` là **`ELB-HealthChecker/2.0`**.
  - Ký tự kết thúc dòng header là **CRLF**.
  - Header kết thúc ở **dòng trống đầu tiên** theo sau bởi CRLF.

## Client không kết nối được load balancer internet-facing

- **Load balancer nằm trong subnet private** → phải chỉ định **subnet public** (subnet có route tới **Internet Gateway** của VPC) cho load balancer.
- **Security group hoặc NACL không cho phép traffic** → security group của load balancer và NACL của subnet phải cho phép **inbound từ client** và **outbound tới client** trên **listener port**.

## Request gửi tới custom domain không tới load balancer

1. Tìm IP mà **custom domain** phân giải ra:
   - Linux, macOS, Unix: `dig example.com`
   - Windows (Command Prompt): `nslookup example.com`
2. Tìm IP mà **DNS name của load balancer** phân giải ra, bằng lệnh tương tự.
3. So sánh hai kết quả — **IP phải khớp**.

Nếu dùng **Route 53** host domain, xem [My domain is unavailable on the internet](https://docs.aws.amazon.com/Route53/latest/DeveloperGuide/troubleshooting-domain-unavailable.html).

## HTTPS trả về "NET::ERR_CERT_COMMON_NAME_INVALID"

Nguyên nhân có thể:
- Domain trong HTTPS request **không khớp** alternate name nào trong **ACM certificate** của listener.
- Dùng **DNS name mặc định** của load balancer. Không cấp được public certificate cho `*.amazonaws.com` → **không dùng được DNS name mặc định cho HTTPS**.

## Load balancer có processing time tăng cao

Load balancer tính processing time khác nhau tùy cấu hình:
- Có **AWS WAF** gắn với ALB và client gửi **HTTP POST** → thời gian gửi dữ liệu POST được tính vào trường **`request_processing_time`** của access log. Đây là **hành vi bình thường** với WAF.
- **Không** có WAF và client gửi HTTP POST → thời gian gửi dữ liệu POST tính vào trường **`target_processing_time`**. Đây cũng là hành vi bình thường.

## Load balancer trả response code 000

Với kết nối **HTTP/2**, nếu một kết nối phục vụ **hơn 10.000 request**, load balancer gửi frame **GOAWAY** và đóng kết nối bằng **TCP FIN**.

## Load balancer sinh lỗi HTTP

Load balancer gửi mã lỗi cho client, ghi request vào access log, và tăng metric **`HTTPCode_ELB_4XX_Count`** hoặc **`HTTPCode_ELB_5XX_Count`**. Xem [CloudWatch metric](05-monitoring/02-cloudwatch-metrics.md) và [Access log](05-monitoring/03-access-logs/01-access-logs.md).

### HTTP 400: Bad request
- Client gửi request **sai định dạng**, không đúng đặc tả HTTP.
- Request header vượt **16K mỗi request line**, **16K mỗi header**, hoặc **64K toàn bộ header**.
- Client **đóng kết nối** trước khi gửi xong body.

### HTTP 401: Unauthorized
Listener rule cấu hình xác thực người dùng, nhưng:
- `OnUnauthenticatedRequest` đặt **deny** user chưa xác thực, hoặc **IdP từ chối** truy cập.
- Claim IdP trả về **vượt kích thước tối đa** load balancer hỗ trợ.
- Client gửi request **HTTP/1.0 không có header host** → load balancer không tạo được redirect URL.
- Scope yêu cầu **không trả về ID token**.
- Không hoàn tất đăng nhập trước khi **client login timeout** hết hạn. Xem [Client login timeout](03-listeners/09-user-authentication.md#client-login-timeout).
- Xác thực **JWT** thất bại:
  - Không có header Authorization (`JWTHeaderNotPresent`).
  - Token sai định dạng (`JWTRequestFormatInvalid`): token sai/thiếu header, payload hoặc signature; thiếu prefix "Bearer"; dùng kiểu xác thực khác như "Basic"; có header Authorization nhưng không có token; có nhiều token.
  - Xác minh chữ ký thất bại (`JWTSignatureValidationFailed`): chữ ký không khớp; public key không hợp lệ hoặc không chuyển thành decoding key được; kích thước public key không phải 2K; token ký bằng thuật toán không hỗ trợ; KID của token không có trong JWKS endpoint.
  - Thiếu claim bắt buộc (`JWTClaimNotPresent`).
  - Định dạng claim không khớp cấu hình (`JWTClaimFormatInvalid`).

### HTTP 403: Forbidden
- Request bị chặn bởi **AWS WAF web ACL** đang **giám sát** request tới ALB.

### HTTP 405: Method not allowed
- Client dùng method **TRACE** — ALB **không hỗ trợ**.

### HTTP 408: Request timeout
- Client **không gửi dữ liệu** trước khi **idle timeout** hết hạn. Gửi **TCP keep-alive không ngăn** được timeout này.
- Cách xử lý: gửi **ít nhất 1 byte** trước khi mỗi chu kỳ idle timeout kết thúc, hoặc **tăng idle timeout**.

### HTTP 413: Payload too large
- Target là **Lambda** và body request **vượt 1 MB**.
- Request header vượt **16K mỗi request line**, **16K mỗi header**, hoặc **64K toàn bộ header**.

### HTTP 414: URI too long
- URL hoặc query string parameter của request **quá lớn**.

### HTTP 460
- Load balancer nhận request từ client, nhưng client **đóng kết nối trước khi idle timeout** của load balancer hết hạn.
- Cách xử lý: kiểm tra **timeout của client không lớn hơn** idle timeout của load balancer; đảm bảo target **phản hồi trước** client timeout; hoặc tăng client timeout bằng idle timeout của load balancer (nếu client cho phép).

### HTTP 463
- Header **`X-Forwarded-For`** có **quá nhiều IP**. Giới hạn trên là **30**.

### HTTP 464
Protocol của request **không tương thích** với protocol version của target group:
- Request **HTTP/1.1**, target group protocol version **gRPC** hoặc **HTTP/2**.
- Request **gRPC**, target group protocol version **HTTP/1.1**.
- Request **HTTP/2** và **không phải POST**, target group protocol version **gRPC**.

### HTTP 500: Internal server error
- Lỗi khi thực thi rule của **AWS WAF web ACL**.
- Load balancer **không giao tiếp được** với **token endpoint** hoặc **user info endpoint** của IdP. Kiểm tra: DNS của IdP **phân giải công khai** được; security group của load balancer và NACL của VPC **cho phép outbound** tới endpoint; VPC có **truy cập internet** (load balancer internal → dùng **NAT gateway**).
- User claim nhận từ IdP **lớn hơn 11 KB**.
- Token endpoint hoặc user info endpoint của IdP phản hồi **lâu hơn 5 giây**.
- Load balancer **không tới được JWKS endpoint**, hoặc endpoint không phản hồi trong **5 giây**.
- Response JWKS **lớn hơn 150 KB** hoặc có **hơn 10 key**.
- Bật **target optimizer** và agent gặp lỗi bất ngờ — xem [Xử lý sự cố target optimizer](#xử-lý-sự-cố-target-optimizer).

### HTTP 501: Not implemented
- Header **`Transfer-Encoding`** có giá trị **không hỗ trợ**. Giá trị hỗ trợ: **`chunked`** và **`identity`**. Có thể dùng header `Content-Encoding` thay thế.
- Request **WebSocket** được định tuyến tới target group **bật target optimizer**.

### HTTP 502: Bad gateway
- Target **gửi TCP RST** khi load balancer cố kết nối.
- Load balancer nhận **phản hồi bất ngờ** khi kết nối, như **ICMP "Destination unreachable (Host unreachable)"**. Kiểm tra traffic được phép từ **subnet của load balancer** tới target trên **target port**.
- Target **đóng kết nối** bằng TCP RST hoặc TCP FIN khi load balancer **còn request đang chờ**. Kiểm tra **keep-alive duration** của target có **ngắn hơn** idle timeout của load balancer không.
- Response của target **sai định dạng** hoặc chứa **HTTP header không hợp lệ**.
- **Response header** của target **vượt 32K**.
- **Deregistration delay hết hạn** với request đang được xử lý bởi target đã deregister → **tăng delay** để thao tác dài kịp hoàn tất.
- Target là **Lambda** và body response **vượt 1 MB**.
- Lambda **không phản hồi** trước khi hết **timeout** của nó.
- Lambda **trả lỗi** hoặc bị **throttle** bởi dịch vụ Lambda.
- Lỗi **SSL handshake** khi kết nối tới target.

Xem thêm [How do I troubleshoot Application Load Balancer HTTP 502 errors](https://repost.aws/knowledge-center/elb-alb-troubleshoot-502-errors) trên AWS re:Post.

### HTTP 503: Service unavailable
- Target group **không có target đăng ký**, hoặc mọi target ở trạng thái **`unused`**.
- Request tới target group **bật target optimizer** bị từ chối vì **không có target sẵn sàng** nhận request.

### HTTP 504: Gateway timeout
- Load balancer **không thiết lập được kết nối** tới target trước **connection timeout (10 giây)**.
- Đã kết nối nhưng target **không phản hồi** trước khi **idle timeout** hết hạn.
- **NACL** của subnet **không cho phép** traffic từ target tới node load balancer trên **ephemeral port (1024–65535)**.
- Target trả header **`content-length` lớn hơn** body thật → load balancer chờ byte còn thiếu và timeout.
- Target **Lambda** không phản hồi trước connection timeout.
- **SSL handshake timeout (10 giây)** khi kết nối tới target.

### HTTP 505: Version not supported
- Load balancer nhận request với **phiên bản HTTP không mong đợi**, ví dụ request HTTP/2 trên kết nối HTTP/1.

### HTTP 507: Insufficient Storage
- **Redirect URL quá dài**.

### HTTP 561: Unauthorized
- Listener rule cấu hình xác thực người dùng, nhưng **IdP trả về mã lỗi** khi xác thực. Kiểm tra trường `error_reason` trong [access log](05-monitoring/03-access-logs/01-access-logs.md#mã-lý-do-lỗi).

### HTTP 562: JWKS Request Failed
- JWKS endpoint **không trả status 200–299**.
- Hoặc response **không hợp lệ**: không phải JSON; có ký tự không hợp lệ; sai định dạng JWKS; thiếu hoặc sai attribute bắt buộc; thuật toán public key không hỗ trợ; public key không chuyển thành decoding key được; kích thước public key không phải 2K.

## Target sinh lỗi HTTP

Load balancer chuyển **response hợp lệ** từ target cho client, **kể cả lỗi HTTP**. Lỗi do target sinh được đếm trong metric **`HTTPCode_Target_4XX_Count`** và **`HTTPCode_Target_5XX_Count`**.

## Certificate ACM không dùng được

Khi dùng HTTPS listener với ALB, ACM yêu cầu **xác minh quyền sở hữu domain** trước khi cấp certificate. Bỏ qua bước này → certificate ở trạng thái **`Pending Validation`** và **không dùng được**. Xem [Email validation](https://docs.aws.amazon.com/acm/latest/userguide/email-validation.html) và [DNS validation](https://docs.aws.amazon.com/acm/latest/userguide/dns-validation.html).

## Không hỗ trợ multi-line header

ALB **không hỗ trợ multi-line header**, kể cả header media type **`message/http`**. Khi nhận multi-line header, ALB **thêm dấu `:`** trước khi chuyển tới target.

## Xử lý target không khỏe bằng resource map

[Resource map](02-load-balancers/10-view-resource-map.md) có hai view:
- **Overview** (mặc định) — mọi resource của load balancer.
- **Unhealthy Target Map** — **chỉ target không khỏe** trong mỗi target group.

Bật **Show resource details** để xem tóm tắt health check và thông báo lỗi của mọi resource; nếu không, chọn từng resource để xem.

- **Cột Target groups** — tóm tắt số target khỏe/không khỏe. Nếu **mọi target** trong một target group trượt health check → kiểm tra **cấu hình target group**. Chọn tên target group để mở trang chi tiết ở tab mới.
- **Cột Targets** — target ID và trạng thái sức khỏe, kèm **reason code** khi thất bại. Nếu **chỉ một target** trượt → kiểm tra **resource và ứng dụng** của target đó. Chọn target ID để mở trang chi tiết ở tab mới.
- **Export** — xuất view hiện tại ra **PDF**.

**Reason code và cách xử lý:**
- **Unhealthy: HTTP Response Mismatch** — kiểm tra ứng dụng trên target trả **đúng response** cho health check; hoặc sửa health check request cho khớp response của ứng dụng.
- **Unhealthy: Request timed out** — kiểm tra security group và NACL của target và ALB; kiểm tra resource của target; kiểm tra trạng thái ứng dụng; kiểm tra log ứng dụng xem có phản hồi health check không. Xem [Reason code](04-target-groups/03-health-checks/01-health-checks.md#reason-code).
- **Unhealthy: FailedHealthChecks** — kiểm tra trạng thái ứng dụng; kiểm tra target **lắng nghe** trên health check port.

**Lưu ý TLS cho HTTPS listener:** security policy front-end quyết định policy back-end:

| Policy front-end | Policy back-end |
|---|---|
| FIPS post-quantum | `ELBSecurityPolicy-TLS13-1-0-FIPS-PQ-2025-09` |
| FIPS | `ELBSecurityPolicy-TLS13-1-0-FIPS-2023-04` |
| Post-quantum | `ELBSecurityPolicy-TLS13-1-0-PQ-2025-09` |
| TLS 1.3 | `ELBSecurityPolicy-TLS13-1-0-2021-06` |
| Mọi policy TLS khác | `ELBSecurityPolicy-2016-08` |

Kiểm tra: target cung cấp **server certificate và key** theo định dạng policy yêu cầu; target hỗ trợ **ít nhất một cipher và protocol khớp** với policy back-end. Xem [Security policy](03-listeners/04-security-policies.md).

## Xử lý sự cố target optimizer

Giám sát bằng [metric Target Optimizer](05-monitoring/02-cloudwatch-metrics.md#metric-target-optimizer).

**Lỗi cấu hình:**
- `HTTPCode_ELB_502_Count` — load balancer nhận **TCP RST từ agent** khi kết nối.
- `HTTPCode_ELB_504_Count` — load balancer **không kết nối được agent** trước idle timeout.
- `HTTPCode_Target_5XX_Count` — agent nhận **TCP RST từ ứng dụng** trên target khi kết nối (chỉ khi lỗi không phải do chính ứng dụng sinh).
- Cách xử lý: kiểm tra **security group** của target đúng; agent chạy với **cấu hình mong đợi**; ứng dụng chạy và **lắng nghe** đúng `TARGET_CONTROL_DESTINATION_ADDRESS` đã đặt cho agent.

**Lỗi 503 (`HTTPCode_ELB_503_Count`):**
- 503 liên tục → **không đủ target sẵn sàng** nhận request. Metric `TargetControlRequestRejectCount` cho biết số request bị từ chối; `TargetControlWorkQueueLength` giảm **gần 0**.
- Cách xử lý: **thêm target**, hoặc **tăng** `TARGET_CONTROL_MAX_CONCURRENCY` trên agent.

**Lỗi health check:**
- Nếu health check port **trùng** port trong `TARGET_CONTROL_DATA_ADDRESS`, health check **đi qua agent**. Health check thất bại với 502 hoặc timeout → xem phần **Lỗi cấu hình** ở trên.

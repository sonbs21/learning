# Access log của ALB

> Nguồn: [Access logs for your Application Load Balancer](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/load-balancer-access-logs.html)

- ELB cung cấp **access log** ghi thông tin chi tiết về request gửi tới load balancer: **thời điểm nhận request**, **IP client**, **latency**, **request path**, **response của server**. Dùng để phân tích mẫu traffic và xử lý sự cố.
- Access log là tính năng **tùy chọn**, **tắt mặc định**. Bật xong, ELB lưu log thành **file nén** trong **S3 bucket** bạn chỉ định. Tắt được bất kỳ lúc nào.
- Bạn trả phí **lưu trữ S3**, nhưng **không** trả phí băng thông ELB gửi log lên S3. Xem [Amazon S3 pricing](https://aws.amazon.com/s3/pricing/).

> **Quan trọng:** Log "legacy" (mô tả ở đây) vẫn dùng được, nhưng ALB nay có **log nâng cao qua CloudWatch Logs**, gửi được tới **CloudWatch Logs**, **Amazon Data Firehose** và **Amazon S3**. Cấu hình ở tab **Integrations** của load balancer. Xem [CloudWatch Logs cho ALB](../06-cloudwatch-logs.md).

**Nội dung:**
- [File access log](#file-access-log)
- [Entry của access log](#entry-của-access-log)
- [Ví dụ entry](#ví-dụ-entry)
- [Cấu hình thông báo giao log](#cấu-hình-thông-báo-giao-log)
- [Xử lý file access log](#xử-lý-file-access-log)
- [Bật access log](02-enable-access-logs.md) · [Tắt access log](03-disable-access-logs.md)

## File access log

- ELB công bố **một file log cho mỗi node** load balancer **mỗi 5 phút**. Việc giao log là **eventually consistent**. Load balancer có thể giao **nhiều log cho cùng khoảng thời gian** — thường khi site có traffic cao.

Định dạng tên file:

```
bucket[/prefix]/AWSLogs/aws-account-id/elasticloadbalancing/region/yyyy/mm/dd/aws-account-id_elasticloadbalancing_region_app.load-balancer-id_end-time_ip-address_random-string.log.gz
```

- *bucket* — tên S3 bucket.
- *prefix* — (tùy chọn) prefix (phân cấp logic) trong bucket. **Không** được chứa chuỗi `AWSLogs`. Xem [Organizing objects using prefixes](https://docs.aws.amazon.com/AmazonS3/latest/userguide/using-prefixes.html).
- `AWSLogs` — ELB tự thêm phần tên file bắt đầu bằng `AWSLogs` sau tên bucket và prefix.
- *aws-account-id* — ID account của chủ sở hữu.
- *region* — Region của load balancer và S3 bucket.
- *yyyy/mm/dd* — ngày giao log.
- *load-balancer-id* — resource ID của load balancer; dấu `/` được thay bằng `.`.
- *end-time* — thời điểm **kết thúc** khoảng ghi log. Ví dụ `20140215T2340Z` chứa request trong khoảng **23:35–23:40 UTC**.
- *ip-address* — IP của node load balancer xử lý request (load balancer internal → IP private).
- *random-string* — chuỗi ngẫu nhiên do hệ thống sinh.

Ví dụ có prefix:

```
s3://amzn-s3-demo-logging-bucket/logging-prefix/AWSLogs/123456789012/elasticloadbalancing/us-east-2/2022/05/01/123456789012_elasticloadbalancing_us-east-2_app.my-loadbalancer.1234567890abcdef_20220215T2340Z_172.160.001.192_20sg8hgm.log.gz
```

Ví dụ không có prefix:

```
s3://amzn-s3-demo-logging-bucket/AWSLogs/123456789012/elasticloadbalancing/us-east-2/2022/05/01/123456789012_elasticloadbalancing_us-east-2_app.my-loadbalancer.1234567890abcdef_20220215T2340Z_172.160.001.192_20sg8hgm.log.gz
```

Có thể lưu log trong bucket **vô thời hạn**, hoặc dùng **S3 lifecycle rule** để archive/xóa tự động. Xem [Object lifecycle management](https://docs.aws.amazon.com/AmazonS3/latest/userguide/object-lifecycle-mgmt.html).

## Entry của access log

- ELB ghi log **mọi request** gửi tới load balancer, **kể cả** request **không tới được target** (request sai định dạng, không có target khỏe…).
- **Mỗi request một entry** (WebSocket: **mỗi kết nối một entry**). Với WebSocket, entry chỉ được ghi **sau khi kết nối đóng**. Upgrade thất bại → entry giống HTTP/HTTPS thường.

> **Quan trọng:** ELB ghi log theo kiểu **best-effort**. Dùng access log để hiểu **bản chất** request, **không phải** để đếm đầy đủ mọi request.

### Cú pháp

Các trường cách nhau bằng **dấu cách**. Trường mới được **thêm vào cuối**. Trước khi một trường mới được phát hành, có thể xuất hiện dấu `-` ở cuối; hãy cấu hình parser **dừng sau trường cuối cùng đã được tài liệu hóa**.

| # | Trường | Mô tả |
|---|---|---|
| 1 | `type` | Loại request/kết nối: `http`, `https` (HTTP qua TLS), `h2` (HTTP/2 qua TLS), `grpcs` (gRPC qua TLS), `ws` (WebSocket), `wss` (WebSocket qua TLS). Bỏ qua giá trị khác. |
| 2 | `time` | Thời điểm load balancer **gửi response cho client** (ISO 8601). WebSocket: thời điểm **đóng kết nối**. |
| 3 | `elb` | Resource ID của load balancer. Có thể chứa `/` — chú ý khi parse. |
| 4 | `client:port` | IP và port của client. Nếu có **proxy** đứng trước load balancer, đây là IP của proxy. |
| 5 | `target:port` | IP và port của target xử lý request. `-` nếu client gửi request không đầy đủ, target là **Lambda**, hoặc **AWS WAF** đã chặn request. |
| 6 | `request_processing_time` | Thời gian (giây, độ chính xác ms) từ khi load balancer nhận request tới khi gửi cho target. `-1` nếu **không dispatch được** (target đóng kết nối trước idle timeout, request sai định dạng, hoặc không thiết lập được kết nối TCP với target trong **10 giây**). Bật **WAF** hoặc target **Lambda** → thời gian client gửi dữ liệu POST tính vào đây. |
| 7 | `target_processing_time` | Thời gian (giây) từ khi gửi request cho target tới khi target **bắt đầu gửi response header**. `-1` nếu không dispatch được hoặc target **không phản hồi trước idle timeout**. **Không bật WAF** → thời gian client gửi dữ liệu POST tính vào đây. |
| 8 | `response_processing_time` | Thời gian (giây) từ khi nhận response header từ target tới khi load balancer **bắt đầu gửi response cho client**. Gồm thời gian xếp hàng và lấy kết nối. `-1` nếu không nhận được response từ target. |
| 9 | `elb_status_code` | Status code do **load balancer**, **rule fixed-response**, hoặc **custom response của WAF** (action Block) sinh. `000` nếu áp dụng chuyển tiếp HTTP/2 RST_STREAM (mã được chuyển nằm ở trường 35). |
| 10 | `target_status_code` | Status code của response từ target. `-` nếu không có kết nối hoặc target không phản hồi. |
| 11 | `received_bytes` | Kích thước request (byte) nhận từ client. HTTP: gồm header. WebSocket: tổng byte nhận từ client trên kết nối. |
| 12 | `sent_bytes` | Kích thước response (byte) gửi cho client. HTTP: gồm header và body. WebSocket: tổng byte gửi. **Không** tính TCP header và TLS handshake → **không khớp** `DataTransfer-Out-Bytes` trong Cost Explorer. |
| 13 | `"request_line"` | Request line từ client trong dấu ngoặc kép: **method**, **protocol://host:port/uri**, **phiên bản HTTP**. URL được ghi **như client gửi**. |
| 14 | `"user_agent"` | User-Agent của client, trong ngoặc kép. Bị **cắt** nếu quá **8 KB**. |
| 15 | `ssl_cipher` | [HTTPS listener] SSL cipher. `-` nếu không phải HTTPS. |
| 16 | `ssl_protocol` | [HTTPS listener] SSL protocol. `-` nếu không phải HTTPS. |
| 17 | `target_group_arn` | ARN của target group. |
| 18 | `"trace_id"` | Nội dung header **`X-Amzn-Trace-Id`**, trong ngoặc kép. |
| 19 | `"domain_name"` | [HTTPS] Domain **SNI** client gửi trong TLS handshake. `-` nếu client không hỗ trợ SNI, hoặc domain không khớp certificate và **default certificate** được trình. |
| 20 | `"chosen_cert_arn"` | [HTTPS] ARN certificate trình cho client. `session-reused` nếu session được dùng lại. `-` nếu không phải HTTPS. |
| 21 | `matched_rule_priority` | Priority của rule khớp request (**1–50.000**). `0` nếu thực hiện **default action**. `-1` nếu có lỗi khi đánh giá rule. `-` cho lỗi khác. |
| 22 | `request_creation_time` | Thời điểm load balancer **nhận request** từ client (ISO 8601). |
| 23 | `"actions_executed"` | Các action đã thực hiện, phân tách bằng dấu phẩy (xem [Action đã thực hiện](#action-đã-thực-hiện)). `-` nếu không có action nào (ví dụ request sai định dạng). |
| 24 | `"redirect_url"` | URL đích của redirect trong header **location**. `-` nếu không redirect. |
| 25 | `"error_reason"` | Mã lý do lỗi (xem [Mã lý do lỗi](#mã-lý-do-lỗi)), chỉ có khi request thất bại. `-` nếu action không có `authenticate` và target không phải Lambda. |
| 26 | `"target:port_list"` | Danh sách IP:port target xử lý request, cách nhau bằng dấu cách. Hiện chỉ có **một** phần tử, khớp trường 5. Các trường hợp `-` giống trường 5. |
| 27 | `"target_status_code_list"` | Danh sách status code từ target. Hiện chỉ có **một** phần tử, khớp trường 10. `-` nếu target không phản hồi. |
| 28 | `"classification"` | Phân loại **desync mitigation** với request **không tuân thủ RFC 7230**: `Acceptable`, `Ambiguous`, `Severe`. `-` nếu tuân thủ. |
| 29 | `"classification_reason"` | Mã lý do phân loại (xem [Lý do phân loại](#lý-do-phân-loại)). `-` nếu tuân thủ. |
| 30 | `conn_trace_id` | **ID truy vết kết nối** — ID mờ (opaque) duy nhất cho mỗi kết nối. Các request sau trên cùng kết nối client mang ID này → dùng làm **khóa nối** giữa connection log và access log. |
| 31 | `"transformed_host"` | Header Host **sau** host header rewrite. `-` nếu không có transform, transform thất bại, thành công nhưng **không đổi gì**, hoặc request gốc không có header Host (ví dụ HTTP/1.0). |
| 32 | `"transformed_uri"` | URI **sau** URL rewrite. `-` nếu không có transform, thất bại, hoặc không đổi. |
| 33 | `"request_transform_status"` | Trạng thái rewrite (xem [Mã trạng thái transform](#mã-trạng-thái-transform)). `-` nếu không có rewrite. |
| 34 | `ip_address` | IP của node load balancer xử lý request. Load balancer internal → IP private. |
| 35 | `target_error_code` | Mã lỗi **HTTP/2 RST_STREAM** (hex) target gửi. Chỉ ghi nếu target group bật chuyển tiếp lỗi RST_STREAM và mã là một trong: `0x7` REFUSED_STREAM, `0x8` CANCEL, `0xb` ENHANCE_YOUR_CALM, `0x2` INTERNAL_ERROR. Ngược lại `-`. |
| 36 | `elb_error_code` | Mã lỗi RST_STREAM (hex) **load balancer** sinh khi reset stream. `-` nếu không sinh. |

### Action đã thực hiện

Giá trị có thể có của trường `actions_executed`:
- `authenticate` — xác thực session, xác thực user, thêm thông tin user vào request header.
- `fixed-response` — trả fixed response.
- `forward` — chuyển request tới target.
- `redirect` — redirect request sang URL khác.
- `rewrite` — viết lại URL của request.
- `waf` — chuyển request tới **AWS WAF**. Nếu đây là action **cuối cùng** → WAF đã **từ chối** request. Mặc định ghi `403` vào `elb_status_code`; nếu cấu hình custom response thì ghi mã đó.
- `waf-failed` — chuyển request tới WAF **thất bại**.

### Lý do phân loại

Request **không tuân thủ RFC 7230** (desync mitigation):

| Mã | Mô tả | Phân loại |
|---|---|---|
| `AmbiguousUri` | URI chứa ký tự điều khiển. | Ambiguous |
| `BadContentLength` | Header Content-Length không parse được hoặc không phải số hợp lệ. | Severe |
| `BadHeader` | Header chứa ký tự null hoặc carriage return. | Severe |
| `BadTransferEncoding` | Header Transfer-Encoding có giá trị sai. | Severe |
| `BadUri` | URI chứa ký tự null hoặc carriage return. | Severe |
| `BadMethod` | Method sai định dạng. | Severe |
| `BadVersion` | Version sai định dạng. | Severe |
| `BothTeClPresent` | Có **cả** Transfer-Encoding và Content-Length. | Ambiguous |
| `DuplicateContentLength` | Nhiều header Content-Length **cùng giá trị**. | Ambiguous |
| `EmptyHeader` | Header rỗng hoặc dòng chỉ có khoảng trắng. | Ambiguous |
| `GetHeadZeroContentLength` | Content-Length = 0 với request GET hoặc HEAD. | Acceptable |
| `MultipleContentLength` | Nhiều header Content-Length **khác giá trị**. | Severe |
| `MultipleTransferEncodingChunked` | Nhiều header `Transfer-Encoding: chunked`. | Severe |
| `NonCompliantHeader` | Header chứa ký tự non-ASCII hoặc ký tự điều khiển. | Acceptable |
| `NonCompliantVersion` | Version có giá trị sai. | Acceptable |
| `SpaceInUri` | URI chứa khoảng trắng chưa encode. | Acceptable |
| `SuspiciousHeader` | Header chuẩn hóa thành Transfer-Encoding hoặc Content-Length. | Ambiguous |
| `SuspiciousTeClPresent` | Có cả TE và CL, ít nhất một cái đáng ngờ. | Severe |
| `UndefinedContentLengthSemantics` | Content-Length với GET hoặc HEAD. | Ambiguous |
| `UndefinedTransferEncodingSemantics` | Transfer-Encoding với GET hoặc HEAD. | Ambiguous |

### Mã lý do lỗi

**Authenticate action** (metric tăng ghi trong ngoặc):

| Mã | Mô tả |
|---|---|
| `AuthInvalidCookie` | Cookie xác thực không hợp lệ. (`ELBAuthFailure`) |
| `AuthInvalidGrantError` | Authorization grant code từ token endpoint không hợp lệ. (`ELBAuthFailure`) |
| `AuthInvalidIdToken` | ID token không hợp lệ. (`ELBAuthFailure`) |
| `AuthInvalidStateParam` | Tham số state không hợp lệ. (`ELBAuthFailure`) |
| `AuthInvalidTokenResponse` | Response từ token endpoint không hợp lệ. (`ELBAuthFailure`) |
| `AuthInvalidUserinfoResponse` | Response từ user info endpoint không hợp lệ. (`ELBAuthFailure`) |
| `AuthMissingCodeParam` | Response xác thực thiếu query parameter `code`. (`ELBAuthFailure`) |
| `AuthMissingHostHeader` | Response xác thực thiếu header host. (`ELBAuthError`) |
| `AuthMissingStateParam` | Response xác thực thiếu query parameter `state`. (`ELBAuthFailure`) |
| `AuthTokenEpRequestFailed` | Token endpoint trả lỗi (không phải 2XX). (`ELBAuthError`) |
| `AuthTokenEpRequestTimeout` | Không tới được token endpoint hoặc không phản hồi trong **5 giây**. (`ELBAuthError`) |
| `AuthUnhandledException` | Exception không được xử lý. (`ELBAuthError`) |
| `AuthUserinfoEpRequestFailed` | User info endpoint của IdP trả lỗi (không phải 2XX). (`ELBAuthError`) |
| `AuthUserinfoEpRequestTimeout` | Không tới được user info endpoint hoặc không phản hồi trong **5 giây**. (`ELBAuthError`) |
| `AuthUserinfoResponseSizeExceeded` | Claim IdP trả vượt **11K byte**. (`ELBAuthUserClaimsSizeExceeded`) |

**jwt-validation action** (đều tăng `JWTValidationFailureCount`):

| Mã | Mô tả |
|---|---|
| `JWTHeaderNotPresent` | Không có header Authorization. |
| `JWTRequestFormatInvalid` | Token sai định dạng/thiếu header, payload hoặc signature; thiếu prefix `Bearer `; dùng kiểu xác thực khác như `Basic `; có header Authorization nhưng không có token; có nhiều token. |
| `JWKSRequestTimeout` | Không tới được JWKS endpoint hoặc không phản hồi trong **5 giây**. |
| `JWKSResponseSizeExceeded` | Response vượt **150KB** hoặc có hơn **10 key**. |
| `JWKSRequestFailed` | JWKS endpoint trả mã không phải 2XX. |
| `JWKSResponseInvalid` | Response không phải JSON, có ký tự không hợp lệ, sai định dạng JWKS, thiếu/sai attribute, thuật toán key không hỗ trợ, key không chuyển đổi được, hoặc kích thước public key không phải 2K. |
| `JWTSignatureValidationError` | Chữ ký không khớp, thuật toán không hỗ trợ, hoặc KID không có trong JWKS. |
| `JWTClaimNotPresent` | Thiếu claim bắt buộc. |
| `JWTClaimFormatInvalid` | Định dạng claim không khớp cấu hình. |
| `JWTClaimValueInvalid` | Giá trị claim không hợp lệ. |
| `JWTValidationInternalError` | Lỗi bất ngờ khi xác minh. |

**Weighted target group:**
- `AWSALBTGCookieInvalid` — cookie `AWSALBTG` không hợp lệ (ví dụ cookie value đã **URL encode**).
- `WeightedTargetGroupsUnhandledException` — exception không được xử lý.

**Lambda target** (U = tăng `LambdaUserError`, I = tăng `LambdaInternalError`):

| Mã | Mô tả | Metric |
|---|---|---|
| `LambdaAccessDenied` | Load balancer không có quyền gọi function. | U |
| `LambdaBadRequest` | Header hoặc body request không chỉ chứa ký tự UTF-8. | U |
| `LambdaConnectionError` | Load balancer không kết nối được Lambda. | I |
| `LambdaConnectionTimeout` | Kết nối tới Lambda hết thời gian chờ. | I |
| `LambdaEC2AccessDeniedException` | EC2 từ chối truy cập khi khởi tạo function. | U |
| `LambdaEC2ThrottledException` | EC2 throttle khi khởi tạo function. | U |
| `LambdaEC2UnexpectedException` | Exception EC2 bất ngờ khi khởi tạo function. | U |
| `LambdaENILimitReachedException` | Vượt giới hạn ENI trong VPC của function. | U |
| `LambdaInvalidResponse` | Response của function sai định dạng hoặc thiếu trường bắt buộc. | U |
| `LambdaInvalidRuntimeException` | Phiên bản runtime không hỗ trợ. | U |
| `LambdaInvalidSecurityGroupIDException` | Security group ID không hợp lệ. | U |
| `LambdaInvalidSubnetIDException` | Subnet ID không hợp lệ. | U |
| `LambdaInvalidZipFileException` | Không giải nén được file zip. | U |
| `LambdaKMSAccessDeniedException` | Bị từ chối truy cập KMS key để giải mã biến môi trường. | U |
| `LambdaKMSDisabledException` | KMS key bị tắt. | U |
| `LambdaKMSInvalidStateException` | KMS key ở trạng thái không hợp lệ. | U |
| `LambdaKMSNotFoundException` | Không tìm thấy KMS key. | U |
| `LambdaRequestTooLarge` | Body request vượt **1 MB**. | U |
| `LambdaResourceNotFound` | Không tìm thấy function. | U |
| `LambdaResponseTooLarge` | Response vượt **1 MB**. | U |
| `LambdaServiceException` | Lỗi nội bộ của Lambda. | I |
| `LambdaSubnetIPAddressLimitReachedException` | Subnet hết IP trống cho truy cập VPC. | U |
| `LambdaThrottling` | Bị throttle vì quá nhiều request. | U |
| `LambdaUnhandled` | Function gặp exception không xử lý. | U |
| `LambdaUnhandledException` | Load balancer gặp exception không xử lý. | I |
| `LambdaWebsocketNotSupported` | WebSocket không hỗ trợ với Lambda. | U |

**Lỗi khi chuyển tới AWS WAF:**

| Mã | Mô tả |
|---|---|
| `WAFConnectionError` | Load balancer không kết nối được WAF. |
| `WAFConnectionTimeout` | Kết nối tới WAF hết thời gian chờ. |
| `WAFResponseReadTimeout` | Request tới WAF hết thời gian chờ. |
| `WAFServiceError` | WAF trả lỗi 5XX. |
| `WAFUnhandledException` | Load balancer gặp exception không xử lý. |

### Mã trạng thái transform

| Mã | Mô tả |
|---|---|
| `TransformBufferTooSmall` | Kết quả vượt buffer nội bộ — đơn giản hóa regex. |
| `TransformCompileError` | Biên dịch regex thất bại. |
| `TransformCompileTooBig` | Regex sau biên dịch quá lớn — đơn giản hóa regex. |
| `TransformInvalidHost` | Host rewrite tạo ra host không hợp lệ. |
| `TransformInvalidPath` | URL rewrite tạo ra path không hợp lệ. |
| `TransformRegexSyntaxError` | Lỗi cú pháp regex. |
| `TransformReplaceError` | Thay thế thất bại. |
| `TransformSuccess` | Rewrite thành công. |

## Ví dụ entry

Trang gốc có 7 ví dụ (mỗi entry thực tế nằm **trên một dòng**). Các giá trị chính:

| Ví dụ | Giá trị đáng chú ý |
|---|---|
| **HTTP** (listener 80 → target 80) | `type` `http`; client `192.168.131.39:2817`; target `10.0.0.1:80`; thời gian `0.000 0.001 0.000`; status `200 200`; byte `34 366`; request `"GET http://www.example.com:80/ HTTP/1.1"`; UA `"curl/7.46.0"`; cipher/protocol `- -`; action `"forward"`; `conn_trace_id` `TID_1234abcd5678ef90` |
| **HTTPS** (443 → 80) | cipher `ECDHE-RSA-AES128-GCM-SHA256`, protocol `TLSv1.2`; `domain_name` `www.example.com`; ARN certificate ACM; action `"authenticate,forward"`; `transformed_host` `m.example.com`; `request_transform_status` `TransformSuccess` |
| **HTTP/2** | `type` `h2`; client `10.0.1.252:48160`; target `10.0.0.66:9000`; request `"GET https://10.0.2.105:773/ HTTP/2.0"`; action `"redirect"`; `redirect_url` `"https://example.com:80/"` |
| **WebSocket** | `type` `ws`; client `10.0.0.140:40914`; target `10.0.1.192:8010`; status `101 101`; byte `218 587`; request `"GET http://10.0.0.30:80/ HTTP/1.1"`; action `"forward"` |
| **Secured WebSocket** | `type` `wss`; client `10.0.0.140:44244`; target `10.0.0.171:8010`; byte `218 786`; `ECDHE-RSA-AES128-GCM-SHA256` / `TLSv1.2` |
| **Lambda thành công** | `type` `http`; `target:port` `-`; status `200 200`; action `"forward"` |
| **Lambda thất bại** | `target:port` `-`; `elb_status_code` `502`; `target_status_code` `-`; action `"forward"`; `error_reason` `"LambdaInvalidResponse"` |

Minh họa entry HTTP (người dịch dựng lại theo cú pháp ở trên, ngắt dòng cho dễ đọc):

```
http 2018-07-02T22:23:00.186641Z app/my-loadbalancer/50dc6c495c0c9188
192.168.131.39:2817 10.0.0.1:80 0.000 0.001 0.000 200 200 34 366
"GET http://www.example.com:80/ HTTP/1.1" "curl/7.46.0" - -
arn:aws:elasticloadbalancing:us-east-2:123456789012:targetgroup/my-targets/73e2d6bc24d8a067
"Root=1-58337262-36d228ad5d99923122bbe354" "-" "-"
0 2018-07-02T22:22:48.364000Z "forward" "-" "-" "10.0.0.1:80" "200" "-" "-"
TID_1234abcd5678ef90 "-" "-" "-"
```

> Ghi chú người dịch: khối trên là **minh họa**, không phải bản sao nguyên văn trang gốc (timestamp, trace ID là giá trị mẫu, và chưa có các trường 34–36). Dòng chính xác xem trang gốc.

## Cấu hình thông báo giao log

- Dùng **Amazon S3 Event Notifications** để nhận thông báo khi ELB giao log vào bucket.
- ELB giao log bằng **`PutObject`**, **`CreateMultipartUpload`** và **`POST Object`**. Đưa **cả ba** event tạo object vào cấu hình để nhận đủ thông báo. Xem [Amazon S3 Event Notifications](https://docs.aws.amazon.com/AmazonS3/latest/userguide/EventNotifications.html).

## Xử lý file access log

- File access log được **nén**. Tải về phải **giải nén** mới xem được.
- Traffic lớn có thể sinh **hàng gigabyte** log; xử lý từng dòng có thể không kham nổi → dùng công cụ phân tích **song song**:
  - **Amazon Athena** — truy vấn dữ liệu S3 bằng SQL chuẩn. Xem [Querying Application Load Balancer logs](https://docs.aws.amazon.com/athena/latest/ug/application-load-balancer-logs.html).
  - [Loggly](https://documentation.solarwinds.com/en/success_center/loggly/content/admin/s3-ingestion-auto.htm)
  - [Splunk](https://splunk.github.io/splunk-add-on-for-amazon-web-services/)
  - [Sumo Logic](https://www.sumologic.com/application/elb/)

> Ghi chú người dịch: các link Loggly/Splunk/Sumo Logic ở trên do người dịch bổ sung theo trang hiện hành của từng hãng, có thể khác link trong trang gốc.

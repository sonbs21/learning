# Health check cho target group của ALB

> Nguồn: [Health checks for Application Load Balancer target groups](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/target-group-health-checks.html)

- ALB **định kỳ gửi request** tới target đã đăng ký để kiểm tra trạng thái — gọi là **health check**.
- Mỗi **node** load balancer chỉ định tuyến request tới **target khỏe** trong các AZ đã bật. Mỗi node kiểm tra sức khỏe từng target theo thiết lập health check của target group mà target đăng ký.
- Sau khi đăng ký, target phải **qua một health check** để được coi là khỏe.
- Sau mỗi health check, node **đóng kết nối** đã mở cho health check đó.
- **Fail open:** nếu **mọi target** trong target group đều không khỏe, load balancer định tuyến tới **tất cả** chúng bất kể trạng thái. Nếu mọi target hỏng **cùng lúc ở mọi AZ**, traffic tới mọi target ở mọi AZ theo thuật toán load balancing.
- Health check **không hỗ trợ WebSocket**.
- Xem thêm [Sức khỏe target group](../01-target-groups.md#sức-khỏe-target-group) và [Health check log](../../05-monitoring/05-health-check-logs/01-health-check-logs.md) (lưu ở S3, giúp xử lý sự cố).

**Nội dung:**
- [Thiết lập health check](#thiết-lập-health-check)
- [Trạng thái sức khỏe target](#trạng-thái-sức-khỏe-target)
- [Reason code](#reason-code)
- [Kiểm tra sức khỏe target](02-check-target-health.md)
- [Cập nhật thiết lập health check](03-update-health-check-settings.md)

## Thiết lập health check

- Health check request được gửi mỗi **HealthCheckIntervalSeconds**, dùng port, protocol, path đã cấu hình. Mỗi request **độc lập**, kết quả có hiệu lực **trong cả interval**. Thời gian target phản hồi **không ảnh hưởng** interval cho request tiếp theo.
- Sau **UnhealthyThresholdCount** lần **thất bại liên tiếp** → target bị **đưa ra khỏi dịch vụ**.
- Sau **HealthyThresholdCount** lần **thành công liên tiếp** → target được **đưa trở lại** dịch vụ.
- **Deregister** target làm **giảm `HealthyHostCount`** nhưng **không tăng `UnhealthyHostCount`**.

| Thiết lập | Mô tả |
|---|---|
| **HealthCheckProtocol** | Protocol dùng cho health check: **HTTP** hoặc **HTTPS**. Mặc định **HTTP**. Đều dùng method **HTTP GET**. |
| **HealthCheckPort** | Port dùng cho health check. Mặc định là **port mà target nhận traffic** từ load balancer. |
| **HealthCheckPath** | Đích của health check. Protocol version HTTP/1.1 hoặc HTTP/2: URI hợp lệ (`/path?query`), mặc định **`/`**. Protocol version gRPC: path của custom health check method dạng `/package.service/method`, mặc định **`/AWS.ALB/healthcheck`**. |
| **HealthCheckTimeoutSeconds** | Thời gian (giây) không nhận phản hồi thì coi là thất bại. **2–120 giây**. Mặc định **5 giây** (target `instance`/`ip`), **30 giây** (`lambda`). |
| **HealthCheckIntervalSeconds** | Khoảng thời gian gần đúng (giây) giữa các health check của một target. **5–300 giây**. Mặc định **30 giây** (`instance`/`ip`), **35 giây** (`lambda`). |
| **HealthyThresholdCount** | Số lần **thành công liên tiếp** để target không khỏe được coi là khỏe. **2–10**. Mặc định **5**. |
| **UnhealthyThresholdCount** | Số lần **thất bại liên tiếp** để target bị coi là không khỏe. **2–10**. Mặc định **2**. |
| **Matcher** | Mã dùng để xác định response thành công (console gọi là **Success codes**). HTTP/1.1, HTTP/2: **200–499**, chỉ định nhiều giá trị (`"200,202"`) hoặc khoảng (`"200-299"`); mặc định **200**. gRPC: **0–99**, nhiều giá trị (`"0,1"`) hoặc khoảng (`"0-5"`); mặc định **12**. |

## Trạng thái sức khỏe target

- Trước khi load balancer gửi health check, target phải **được đăng ký** với target group, target group phải được **dùng trong listener rule**, và **AZ của target phải được bật** cho load balancer.
- Target phải **qua health check ban đầu** mới nhận request; sau đó trạng thái là `Healthy`.

| Giá trị | Mô tả | Reason code liên quan |
|---|---|---|
| `initial` | Đang đăng ký target hoặc đang chạy health check ban đầu. | `Elb.RegistrationInProgress`, `Elb.InitialHealthChecking` |
| `healthy` | Target khỏe. | Không có |
| `unhealthy` | Target không phản hồi health check hoặc trượt health check. | `Target.ResponseCodeMismatch`, `Target.Timeout`, `Target.FailedHealthChecks`, `Elb.InternalError` |
| `unused` | Target chưa đăng ký, target group không dùng trong listener rule, target ở AZ chưa bật, hoặc target ở trạng thái stopped/terminated. | `Target.NotRegistered`, `Target.NotInUse`, `Target.InvalidState`, `Target.IpUnusable` |
| `draining` | Target đang deregister và connection draining đang diễn ra. | `Target.DeregistrationInProgress` |
| `unavailable` | Health check bị **tắt** cho target group. | `Target.HealthCheckDisabled` |

## Reason code

- Nếu trạng thái khác `Healthy`, API trả về **reason code** và mô tả; console hiển thị cùng mô tả.
- Mã bắt đầu bằng **`Elb`** xuất phát từ **phía load balancer**; mã bắt đầu bằng **`Target`** xuất phát từ **phía target**.
- Xem thêm [Xử lý sự cố – target không in service](../../06-troubleshooting.md#target-đã-đăng-ký-không-in-service).

| Reason code | Mô tả |
|---|---|
| `Elb.InitialHealthChecking` | Đang chạy health check ban đầu |
| `Elb.InternalError` | Health check thất bại do lỗi nội bộ |
| `Elb.RegistrationInProgress` | Đang đăng ký target |
| `Target.DeregistrationInProgress` | Đang hủy đăng ký target |
| `Target.FailedHealthChecks` | Health check thất bại |
| `Target.HealthCheckDisabled` | Health check bị tắt |
| `Target.InvalidState` | Target ở trạng thái stopped / terminated / terminated hoặc stopped / trạng thái không hợp lệ |
| `Target.IpUnusable` | IP không dùng làm target được vì đang được một load balancer dùng |
| `Target.NotInUse` | Target group không được cấu hình nhận traffic từ load balancer; hoặc target ở AZ chưa bật cho load balancer |
| `Target.NotRegistered` | Target chưa đăng ký vào target group |
| `Target.ResponseCodeMismatch` | Health check thất bại với các mã: [*code*] |
| `Target.Timeout` | Request hết thời gian chờ |

# Target group của ALB

> Nguồn: [Target groups for your Application Load Balancers](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/load-balancer-target-groups.html)

- **Target group** định tuyến request tới các **target đã đăng ký** (như EC2 instance) bằng protocol và port bạn chỉ định.
- Một target có thể đăng ký với **nhiều target group**. Health check được cấu hình **theo từng target group**.
- Health check chạy trên mọi target của target group được **listener rule tham chiếu**.
- Mỗi listener rule có target group và condition; khi condition thỏa, traffic đi tới target group đó.
- Mỗi target group chỉ dùng được với **một load balancer**.

**Nội dung:**
- [Cấu hình định tuyến](#cấu-hình-định-tuyến) · [Target type](#target-type) · [Loại địa chỉ IP](#loại-địa-chỉ-ip) · [Protocol version](#protocol-version) · [Target đã đăng ký](#target-đã-đăng-ký) · [Target Optimizer](#target-optimizer) · [Attribute của target group](#attribute-của-target-group) · [Sức khỏe target group](#sức-khỏe-target-group)
- [Tạo target group](02-create-target-group.md) · [Health check](03-health-checks/01-health-checks.md) · [Sửa attribute](04-edit-target-group-attributes.md) · [Đăng ký target](05-register-targets.md) · [Lambda làm target](06-lambda-functions.md) · [Tag](07-tag-target-group.md) · [Xóa target group](08-delete-target-group.md)

## Cấu hình định tuyến

- Mặc định, load balancer gửi request tới target bằng **protocol và port** chỉ định khi tạo target group. Có thể **ghi đè port** cho từng target khi đăng ký.
- Protocol: **HTTP, HTTPS**. Port: **1–65535**.
- Nếu target group dùng **HTTPS** hoặc health check **HTTPS**:
  - Nếu có HTTPS listener dùng **policy TLS 1.3** → kết nối tới target dùng `ELBSecurityPolicy-TLS13-1-0-2021-06`.
  - Ngược lại → dùng `ELBSecurityPolicy-2016-08`.
- Load balancer **không xác minh certificate** của target → dùng được certificate **tự ký** hoặc **hết hạn**. Vì load balancer và target nằm trong VPC, traffic được **xác thực ở mức packet**, nên không bị man-in-the-middle hay spoofing kể cả khi certificate của target không hợp lệ. Traffic **ra ngoài AWS** không có các bảo vệ này.

## Target type

Chọn khi tạo target group, **không đổi được** sau đó:
- **`instance`** — target chỉ định bằng **instance ID**.
- **`ip`** — target là **địa chỉ IP**.
- **`lambda`** — target là **Lambda function**.

Với target type `ip`, IP phải thuộc một trong các CIDR:
- Các subnet của VPC chứa target group
- `10.0.0.0/8` (RFC 1918)
- `100.64.0.0/10` (RFC 6598)
- `172.16.0.0/12` (RFC 1918)
- `192.168.0.0/16` (RFC 1918)

> **Quan trọng:** **Không** chỉ định được IP **public routable**.

- Các CIDR này cho phép đăng ký: instance trong **VPC peered** (cùng hoặc khác Region), resource AWS định địa chỉ bằng IP và port (như database), và resource **on-premises** kết nối qua **Direct Connect** hoặc **Site-to-Site VPN**.

> **Lưu ý:** ALB triển khai trong **Local Zone** chỉ chuyển traffic tới target `ip` nằm **cùng Local Zone**.

- Target theo **instance ID** → load balancer định tuyến tới **primary private IP** của **primary network interface**.
- Target theo **IP** → định tuyến tới **bất kỳ private IP** nào của một hoặc nhiều network interface. Cho phép nhiều ứng dụng trên một instance **dùng cùng port**, và mỗi network interface có **security group riêng**.
- Target group `lambda` → đăng ký **một Lambda function**; load balancer gọi function mỗi khi nhận request cho nó. Xem [Lambda làm target](06-lambda-functions.md).
- Dùng được **Amazon ECS** làm target — xem [ECS Developer Guide](https://docs.aws.amazon.com/AmazonECS/latest/developerguide/service-load-balancing.html).

## Loại địa chỉ IP

- **`ipv4`** — load balancer giao tiếp với target bằng IPv4.
- **`ipv6`** — load balancer giao tiếp với target bằng IPv6.

Lưu ý:
- Target group IPv4 → target phải nhận traffic IPv4; IPv6 → nhận IPv6.
- **Không** dùng target group IPv6 với load balancer loại `ipv4`.
- **Không** đăng ký Lambda function vào target group IPv6.

## Protocol version

- Mặc định ALB gửi request tới target bằng **HTTP/1.1**. Có thể chọn **HTTP/2** hoặc **gRPC**.

| Protocol của request | Protocol version | Kết quả |
|---|---|---|
| HTTP/1.1 | HTTP/1.1 | Thành công |
| HTTP/2 | HTTP/1.1 | Thành công |
| gRPC | HTTP/1.1 | Lỗi |
| HTTP/1.1 | HTTP/2 | Lỗi |
| HTTP/2 | HTTP/2 | Thành công |
| gRPC | HTTP/2 | Thành công nếu target hỗ trợ gRPC |
| HTTP/1.1 | gRPC | Lỗi |
| HTTP/2 | gRPC | Thành công nếu là request POST |
| gRPC | gRPC | Thành công |

**Lưu ý với gRPC:**
- Listener protocol chỉ **HTTPS**; action chỉ **`forward`**; target type chỉ **`instance`** và **`ip`**.
- Load balancer phân tích gRPC và định tuyến theo **package, service, method**.
- Hỗ trợ **unary**, **client-side streaming**, **server-side streaming**, **bidirectional streaming**.
- Phải có **custom health check method** dạng `/package.service/method`, và chỉ định **gRPC status code** dùng khi kiểm tra response thành công.
- **Không** dùng Lambda làm target.

**Lưu ý với HTTP/2:**
- Listener protocol chỉ **HTTPS**; action chỉ **`forward`**; target type chỉ **`instance`** và **`ip`**.
- Hỗ trợ streaming và unary.
- Tối đa **128 stream** mỗi kết nối HTTP/2 của client.

## Target đã đăng ký

- Load balancer là **điểm tiếp xúc duy nhất** của client, phân phối traffic tới các target khỏe. Mỗi target group phải có ít nhất một target đăng ký ở **mỗi AZ** bật cho load balancer.
- Khi tải tăng, đăng ký thêm target. Target mới bắt đầu nhận traffic khi **đăng ký xong** và **qua health check ban đầu đầu tiên**, **bất kể** healthy threshold.
- **Hủy đăng ký (deregister)** gỡ target khỏi target group, load balancer ngừng định tuyến tới nó. Target vào trạng thái **`draining`** cho tới khi request đang xử lý hoàn tất. Có thể đăng ký lại sau.
- Target theo instance ID + **Auto Scaling group** gắn target group → instance mới **tự động được đăng ký**.

**Giới hạn:**
- **Không** đăng ký IP của **ALB khác trong cùng VPC**. Nếu ALB kia ở VPC peered thì được.
- **Không** đăng ký instance ở VPC peered **bằng instance ID**; phải dùng **IP**.

## Target Optimizer

- Áp **số request đồng thời tối đa** cho mỗi target, nhờ một **agent** cài trên target.
- Bật bằng cách chỉ định **target control port** cho target group — port này mang **traffic quản lý** giữa agent và load balancer.
- **Chỉ bật được khi tạo** target group; target control port **không đổi được** sau đó.
- Chi tiết: [Đăng ký target – Target Optimizer](05-register-targets.md#target-optimizer).

## Attribute của target group

Sửa attribute sau khi tạo: xem [Sửa attribute target group](04-edit-target-group-attributes.md).

**Hỗ trợ cho target type `instance` và `ip`:**

| Attribute | Mô tả |
|---|---|
| `deregistration_delay.timeout_seconds` | Thời gian chờ trước khi target đang deregister chuyển từ `draining` sang `unused`. **0–3600 giây**, mặc định **300**. |
| `load_balancing.algorithm.type` | Thuật toán định tuyến: `round_robin`, `least_outstanding_requests`, `weighted_random`. Mặc định `round_robin`. |
| `load_balancing.algorithm.anomaly_mitigation` | Chỉ khi type là `weighted_random`. Bật/tắt anomaly mitigation: `on` / `off`. Mặc định `off`. |
| `load_balancing.cross_zone.enabled` | Cross-zone load balancing: `true`, `false`, `use_load_balancer_configuration`. Mặc định `use_load_balancer_configuration`. |
| `slow_start.duration_seconds` | Thời gian target mới nhận phần request **tăng tuyến tính**. **30–900 giây** (15 phút). Mặc định **0** (tắt). |
| `stickiness.enabled` | Bật sticky session: `true` / `false`. Mặc định `false`. |
| `stickiness.app_cookie.cookie_name` | Tên cookie ứng dụng. **Không** được bắt đầu bằng `AWSALB`, `AWSALBAPP`, `AWSALBTG` (dành cho load balancer). |
| `stickiness.app_cookie.duration_seconds` | Thời hạn cookie do ứng dụng tạo. Tối thiểu **1 giây**, tối đa **604800 giây** (7 ngày). Mặc định **86400** (1 ngày). |
| `stickiness.lb_cookie.duration_seconds` | Thời hạn cookie do load balancer tạo. 1 giây – 7 ngày. Mặc định **86400** (1 ngày). |
| `stickiness.type` | Loại stickiness: `lb_cookie` hoặc `app_cookie`. |
| `target_group_health.dns_failover.minimum_healthy_targets.count` | Số target khỏe tối thiểu; dưới mức này IP của node load balancer ở zone đó bị **đánh dấu không khỏe trong DNS**. `off` hoặc 1 – số target tối đa. Mặc định **1**. `off` = tắt DNS failover. |
| `target_group_health.dns_failover.minimum_healthy_targets.percentage` | Như trên nhưng theo **phần trăm**: `off` hoặc 1–100. Mặc định `off`. |
| `target_group_health.unhealthy_state_routing.minimum_healthy_targets.count` | Số target khỏe tối thiểu; dưới mức này load balancer gửi traffic tới **mọi target** của zone, kể cả target không khỏe. 1 – số target tối đa. Mặc định **1**. |
| `target_group_health.unhealthy_state_routing.minimum_healthy_targets.percentage` | Như trên theo phần trăm: `off` hoặc 1–100. Mặc định `off`. |
| `routing.http2.rst_stream_error_forwarding.enabled` | Chỉ cho target group protocol version **HTTP2** hoặc **GRPC**. `true` → load balancer chuyển mã lỗi `RST_STREAM` của target tới client thay vì trả **HTTP 502**. Mặc định `false`. |

**Hỗ trợ cho target type `lambda`:**

| Attribute | Mô tả |
|---|---|
| `lambda.multi_value_headers.enabled` | Header của request/response trao đổi giữa load balancer và Lambda có chứa **mảng giá trị** thay vì chuỗi hay không. `true` / `false`. Mặc định `false`. Xem [Multi-value header](06-lambda-functions.md#multi-value-header). |

> Ghi chú người dịch: mô tả 2 attribute `dns_failover` ở trang gốc viết "DNS fail away is disabled" — lỗi gõ của "DNS failover".

## Sức khỏe target group

- Mặc định target group được coi là **khỏe** khi có **ít nhất một target khỏe**. Với fleet lớn, một target khỏe là **không đủ** → có thể đặt **ngưỡng số lượng hoặc phần trăm** target khỏe tối thiểu và hành động khi thấp hơn ngưỡng.
- Hai hành động:
  - **DNS failover** — khi số target khỏe trong một zone dưới ngưỡng, **IP của node load balancer** ở zone đó bị **đánh dấu không khỏe trong DNS** → client không phân giải tới zone đó; traffic dồn sang zone khỏe.
  - **Routing failover** — khi dưới ngưỡng, load balancer gửi traffic tới **mọi target** trên node đó, **kể cả target không khỏe** (fail open). Tăng khả năng mọi request được xử lý thay vì dồn quá tải vào số ít target khỏe.

### Yêu cầu và lưu ý
- Với **target optimizer**: đặt **health check port** của target group trùng port của `TARGET_CONTROL_DATA_ADDRESS` (port traffic ứng dụng của agent), để target **trượt health check khi agent không khỏe**.
- **Không** dùng với target **Lambda**. Nếu ALB là target của **NLB** hoặc **Global Accelerator**, **không** đặt ngưỡng DNS failover.
- Đặt cả **count** và **percentage** cho cùng một hành động → hành động kích hoạt khi **một trong hai** bị vi phạm.
- Đặt ngưỡng cho **cả hai** hành động → ngưỡng **DNS failover phải ≥** ngưỡng **routing failover**.
- Phần trăm được tính **động** theo tổng số target đăng ký.
- **Cross-zone tắt** → ngưỡng áp **theo từng zone**. **Cross-zone bật** → ngưỡng áp cho **tổng target** trên mọi zone bật.
- DNS failover ảnh hưởng **mọi target group** của load balancer. Đảm bảo các zone còn lại đủ **capacity**, nhất là khi cross-zone tắt.
- IP bị loại khỏi DNS có thể còn trong **DNS cache** của client tới khi **TTL (60 giây)** hết hạn.
- Nhiều target group gắn với load balancer mà chỉ một target group không khỏe trong một zone → DNS health check **vẫn qua** nếu ít nhất một target group khác khỏe ở zone đó.
- **Mọi zone** đều bị coi là không khỏe → load balancer gửi traffic tới **mọi zone**.
- Ngoài số target, các yếu tố khác (như **sức khỏe zone**) cũng có thể kích hoạt DNS failover.

**Giám sát:** xem [CloudWatch metric – sức khỏe target group](../05-monitoring/02-cloudwatch-metrics.md#metric-sức-khỏe-target-group).

### Ví dụ
- 2 AZ (A và B), mỗi AZ 10 target. Ngưỡng DNS failover **50%**, routing failover **50%**. **6 target ở AZ B** hỏng.
- **Cross-zone tắt:** AZ A có 10/10 khỏe → tiếp tục phục vụ. AZ B có 4/10 (**40%**) < 50% → AZ B bị đánh dấu **không khỏe trong DNS**; routing failover gửi traffic tới **mọi target ở AZ B**, kể cả target hỏng.
- **Cross-zone bật:** 14/20 khỏe (**70%**) > 50% → traffic phân phối cho **14 target khỏe**.

### Route 53 DNS failover
- Route 53 dùng **alias record** với **Evaluate target health** để kiểm tra sức khỏe target group.
- Mọi target group khỏe, hoặc target group đạt ngưỡng, hoặc có ít nhất một target khỏe → record **qua** health check; routing policy áp dụng bình thường (failover trả về primary).
- Có target group **không khỏe** → alias record **trượt** health check; failover policy chuyển traffic sang **secondary**.
- **Mọi target group rỗng** (không target) → record bị coi là không khỏe và failover.
- Xem [Configuring DNS failover](https://docs.aws.amazon.com/Route53/latest/DeveloperGuide/dns-failover-configuring.html).

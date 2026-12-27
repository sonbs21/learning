# CloudWatch metric cho ALB

> Nguồn: [CloudWatch metrics for your Application Load Balancer](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/load-balancer-cloudwatch-metrics.html)

- ELB công bố **data point** lên Amazon CloudWatch cho load balancer và target. CloudWatch cho phép lấy thống kê về các data point dưới dạng **chuỗi thời gian** gọi là **metric**.
- Metric là **biến được giám sát**, data point là **giá trị** của biến theo thời gian; mỗi data point có **timestamp** và (tùy chọn) **đơn vị đo**. Ví dụ: tổng số target khỏe theo thời gian.
- Có thể tạo **CloudWatch alarm** trên metric, thực hiện hành động (ví dụ gửi email) khi metric ra ngoài khoảng chấp nhận được.
- ELB **chỉ báo metric khi có request** đi qua load balancer. Khi có request, metric được đo và gửi theo **chu kỳ 60 giây**. Không có request hoặc không có dữ liệu → metric **không được báo**.
- Metric của ALB **không tính health check request**.
- Xem [Amazon CloudWatch User Guide](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/).

**Nội dung:**
- [Metric của ALB](#metric-của-alb)
- [Dimension](#dimension)
- [Statistic](#statistic)
- [Xem CloudWatch metric](#xem-cloudwatch-metric)

## Metric của ALB

Mọi metric nằm trong namespace **`AWS/ApplicationELB`**. Viết tắt dimension trong các bảng: **LB** = `LoadBalancer`, **AZ** = `AvailabilityZone`, **TG** = `TargetGroup`.

### Metric load balancer

| Metric | Mô tả | Điều kiện báo | Statistic | Dimension |
|---|---|---|---|---|
| `ActiveConnectionCount` | Tổng số kết nối TCP **đồng thời** đang active, từ client tới load balancer và từ load balancer tới target. | Khác 0 | Chỉ **Sum** có ý nghĩa | LB; AZ+LB |
| `AppCookieNonStickinessCount` | Số request load balancer chọn target mới vì **không dùng được** sticky session application-based có sẵn (request đầu của client mới, không có cookie, cookie không giải mã được, trỏ target chưa đăng ký, cookie sai định dạng hoặc hết hạn). | Bật application-based stickiness trên target group | Chỉ **Sum** | LB; AZ+LB |
| `BYoIPUtilPercentage` | Phần trăm sử dụng của IP pool. | Bật BYoIP trên load balancer | Chỉ **Average** | LB+TG; LB+TG+AZ |
| `ClientTLSNegotiationErrorCount` | Số kết nối TLS **do client khởi tạo** không thiết lập được session với load balancer vì lỗi TLS (không khớp cipher/protocol, hoặc client không xác minh được server certificate). | Khác 0 | Chỉ **Sum** | LB; AZ+LB |
| `DesyncMitigationMode_NonCompliant_Request_Count` | Số request **không tuân thủ RFC 7230**. | Khác 0 | Hữu ích nhất: **Sum** | LB; AZ+LB |
| `DroppedInvalidHeaderRequestCount` | Số request load balancer **gỡ header có trường không hợp lệ** trước khi định tuyến. Chỉ khi `routing.http.drop_invalid_header_fields.enabled` = `true`. | Khác 0 | Mọi statistic | AZ+LB |
| `ExcessiveLowReputationPackets` | Số packet từ nguồn **độc hại đã biết** vượt rate limit — sẽ bị drop nếu load balancer ở chế độ chặn chủ động. | Khác 0 | Chỉ **Sum** | LB; AZ+LB |
| `ForwardedInvalidHeaderRequestCount` | Số request **có header không hợp lệ** vẫn được định tuyến. Chỉ khi `routing.http.drop_invalid_header_fields.enabled` = `false`. | Luôn báo | Mọi statistic | AZ+LB |
| `GrpcRequestCount` | Số request **gRPC** xử lý qua IPv4 và IPv6. | Khác 0 | Hữu ích nhất: **Sum**. Min, Max, Average đều trả 1. | LB+TG; AZ+LB+TG; TG; AZ+TG |
| `HTTP_Fixed_Response_Count` | Số action **fixed-response** thành công. | Khác 0 | Chỉ **Sum** | LB; AZ+LB |
| `HTTP_Redirect_Count` | Số action **redirect** thành công. | Khác 0 | Chỉ **Sum** | LB; AZ+LB |
| `HTTP_Redirect_Url_Limit_Exceeded_Count` | Số action redirect **thất bại** vì URL trong header Location của response **vượt 8K**. | Khác 0 | Chỉ **Sum** | LB; AZ+LB |
| `HTTPCode_ELB_3XX_Count` | Số mã HTTP **3XX** sinh ra **từ load balancer** (không tính từ target). | Khác 0 | Chỉ **Sum** | LB; AZ+LB |
| `HTTPCode_ELB_4XX_Count` | Số mã **4XX** sinh ra từ load balancer. Lỗi client do request **sai định dạng hoặc không đầy đủ**; các request này **không tới target**, trừ trường hợp load balancer trả [HTTP 460](../06-troubleshooting.md#http-460). | Khác 0 | Hữu ích nhất: **Sum**. Min, Max, Average đều trả 1. | LB; AZ+LB |
| `HTTPCode_ELB_5XX_Count` | Số mã **5XX** sinh ra từ load balancer. | Khác 0 | Hữu ích nhất: **Sum**. Min, Max, Average đều trả 1. | LB; AZ+LB |
| `HTTPCode_ELB_500_Count` | Số mã **500** từ load balancer. | Khác 0 | Chỉ **Sum** | LB; AZ+LB |
| `HTTPCode_ELB_502_Count` | Số mã **502** từ load balancer. | Khác 0 | Chỉ **Sum** | LB; AZ+LB |
| `HTTPCode_ELB_503_Count` | Số mã **503** từ load balancer. | Khác 0 | Chỉ **Sum** | LB; AZ+LB |
| `HTTPCode_ELB_504_Count` | Số mã **504** từ load balancer. | Khác 0 | Chỉ **Sum** | LB; AZ+LB |
| `IPv6ProcessedBytes` | Tổng byte xử lý qua **IPv6**. Đã gồm trong `ProcessedBytes`. | Khác 0 | Hữu ích nhất: **Sum** | LB; AZ+LB |
| `IPv6RequestCount` | Số request **IPv6** nhận được. | Khác 0 | Hữu ích nhất: **Sum**. Min, Max, Average đều trả 1. | LB; AZ+LB |
| `LowReputationPacketsDropped` | Số packet từ nguồn độc hại đã biết **bị drop**. Ghi nhận khi bảo vệ DDoS mức resource chặn request. | Khác 0 | Chỉ **Sum** | LB; AZ+LB |
| `LowReputationRequestsDenied` | Số HTTP request **bị từ chối với HTTP 403**. Ghi nhận khi bảo vệ DDoS mức resource chặn request. | Khác 0 | Chỉ **Sum** | LB; AZ+LB |
| `NewConnectionCount` | Số kết nối TCP **mới** thiết lập từ client tới load balancer và từ load balancer tới target. | Khác 0 | Hữu ích nhất: **Sum** | LB; AZ+LB |
| `NonStickyRequestCount` | Số request load balancer chọn target mới vì không dùng được sticky session có sẵn (không có cookie, cookie trỏ target không thuộc target group, cookie sai định dạng/hết hạn, lỗi nội bộ khi đọc cookie). | Bật stickiness trên target group | Chỉ **Sum** | LB; AZ+LB |
| `ProcessedBytes` | Tổng byte load balancer xử lý qua IPv4 và IPv6 (header + payload). Gồm traffic tới/từ client và Lambda, traffic WebSocket, và traffic từ IdP khi bật xác thực người dùng. | Khác 0 | Hữu ích nhất: **Sum** | LB; AZ+LB |
| `RejectedConnectionCount` | Số kết nối **bị từ chối** vì load balancer đạt **số kết nối tối đa**. | Khác 0 | Hữu ích nhất: **Sum** | LB; AZ+LB |
| `RequestCount` | Số request xử lý qua IPv4 và IPv6. Chỉ tăng khi node load balancer **chọn được target**. Request bị từ chối trước khi chọn target **không tính**. | Có target đăng ký | Hữu ích nhất: **Sum** | LB; LB+AZ; LB+TG; LB+AZ+TG |
| `RuleEvaluations` | Số rule được đánh giá khi xử lý request. **Không tính default rule**. Gồm cả **10 lượt đánh giá rule miễn phí** mỗi request. | Khác 0 | Hữu ích nhất: **Sum** | LB |

### Metric LCU

| Metric | Mô tả | Điều kiện báo | Statistic | Dimension |
|---|---|---|---|---|
| `ConsumedLCUs` | Số **LCU** load balancer dùng. Bạn trả tiền theo **LCU mỗi giờ**. Luôn thể hiện **mức dùng thực**, kể cả khi có LCU reservation (ví dụ reserve 1.000, dùng 600 → báo 600). Có reservation: trả cho phần **Reserved** + phần **dùng vượt**. Không có: trả cho tổng mức dùng. Xem [ELB pricing](https://aws.amazon.com/elasticloadbalancing/pricing/). | Luôn báo | Mọi statistic | LB |
| `PeakLCUs` | Số LCU **tối đa** dùng tại một thời điểm. Chỉ áp dụng khi dùng **LCU Reservation**. | Luôn báo | Hữu ích nhất: **Sum** và **Max** | LB |
| `ReservedLCUs` | Metric **tính tiền** cho capacity đã reserve, theo **phút**. Tổng `ReservedLCUs` trong một khoảng là số tiền bị tính. Ví dụ reserve 500 LCU trong một giờ → giá trị mỗi phút là **8,33**. Xem [Giám sát reservation](../02-load-balancers/12-lcu-reservations/04-monitor-reservation.md). | Khác 0 | Mọi statistic | LB |
| `CapacityUtilization` | Phần trăm capacity khả dụng của load balancer đang dùng, **0–100**. Có thể chạm **100** trong chốc lát khi lưu lượng tăng đột biến vượt khả năng tự scale. Nếu **cao kéo dài** → đặt hoặc tăng **LCU reservation**. | Luôn báo | Hữu ích nhất: **Max** | LB |

### Metric target

| Metric | Mô tả | Điều kiện báo | Statistic | Dimension |
|---|---|---|---|---|
| `AnomalousHostCount` | Số host bị phát hiện **bất thường** (ATW). | Luôn báo | Chỉ **Minimum** và **Maximum** | TG+LB; TG+AZ+LB |
| `HealthyHostCount` | Số target **khỏe**. | Có target đăng ký | Hữu ích nhất: **Average, Minimum, Maximum** | LB+TG; LB+AZ+TG |
| `HTTPCode_Target_2XX_Count`, `HTTPCode_Target_3XX_Count`, `HTTPCode_Target_4XX_Count`, `HTTPCode_Target_5XX_Count` | Số mã HTTP **do target sinh ra** (không tính mã do load balancer sinh). | Có target đăng ký | Hữu ích nhất: **Sum**. Min, Max, Average đều trả 1. | LB; AZ+LB; TG+LB; TG+AZ+LB |
| `MitigatedHostCount` | Số target **đang bị mitigation** (ATW). | Luôn báo | Hữu ích nhất: **Average, Minimum, Maximum** | TG+LB; TG+AZ+LB |
| `RequestCountPerTarget` | **Số request trung bình mỗi target** trong target group. Phải chỉ định dimension `TargetGroup`. Không áp dụng cho Lambda. = tổng request target group nhận **÷ số target khỏe**; không có target khỏe → ÷ **tổng số target đăng ký**. | Luôn báo | Chỉ **Sum** hợp lệ (giá trị là **trung bình**, không phải tổng) | TG; TG+AZ; LB+TG; LB+AZ+TG |
| `TargetConnectionErrorCount` | Số kết nối **không thiết lập được** giữa load balancer và target. Không áp dụng cho Lambda. **Không tăng** khi kết nối health check thất bại. | Khác 0 | Hữu ích nhất: **Sum** | LB; AZ+LB; TG+LB; TG+AZ+LB |
| `TargetResponseTime` | Thời gian (giây) từ khi request **rời load balancer** tới khi target **bắt đầu gửi response header**. Tương đương trường `target_processing_time` trong access log. | Khác 0 | Hữu ích nhất: **Average** và **pNN.NN** (percentile) | LB; AZ+LB; TG+LB; TG+AZ+LB |
| `TargetTLSNegotiationErrorCount` | Số kết nối TLS **do load balancer khởi tạo** không thiết lập được session với target (ví dụ không khớp cipher/protocol). Không áp dụng cho Lambda. | Khác 0 | Hữu ích nhất: **Sum** | LB; AZ+LB; TG+LB; TG+AZ+LB |
| `UnHealthyHostCount` | Số target **không khỏe**. Deregister target làm giảm `HealthyHostCount` nhưng **không tăng** `UnHealthyHostCount`. | Có target đăng ký | Hữu ích nhất: **Average, Minimum, Maximum** | LB+TG; LB+AZ+TG |
| `ActiveZonalShiftHostCount` | Số target bị coi là **disabled do zonal shift**. | Khi có giá trị | Hữu ích nhất: **Sum** | LB+TG; AZ+LB+TG |

### Metric sức khỏe target group

Xem [Sức khỏe target group](../04-target-groups/01-target-groups.md#sức-khỏe-target-group).

| Metric | Mô tả | Statistic | Dimension |
|---|---|---|---|
| `HealthyStateDNS` | Số zone **đạt** yêu cầu healthy state của **DNS**. | Hữu ích nhất: **Max** | LB+TG; AZ+LB+TG |
| `HealthyStateRouting` | Số zone **đạt** yêu cầu healthy state của **routing**. | Hữu ích nhất: **Max** | LB+TG; AZ+LB+TG |
| `UnhealthyRoutingRequestCount` | Số request được định tuyến bằng **routing failover** (fail open). | Hữu ích nhất: **Sum** | LB+TG; AZ+LB+TG |
| `UnhealthyStateDNS` | Số zone **không đạt** yêu cầu healthy state DNS và bị **đánh dấu không khỏe trong DNS**. | Hữu ích nhất: **Min** | LB+TG; AZ+LB+TG |
| `UnhealthyStateRouting` | Số zone **không đạt** yêu cầu healthy state routing → load balancer gửi traffic tới **mọi target** trong zone, kể cả target không khỏe. | Hữu ích nhất: **Min** | LB+TG; AZ+LB+TG |

### Metric Lambda

Cho Lambda function đăng ký làm target:

| Metric | Mô tả | Điều kiện báo | Statistic | Dimension |
|---|---|---|---|---|
| `LambdaInternalError` | Số request tới Lambda thất bại do lỗi **nội bộ** của load balancer hoặc AWS Lambda. Xem mã lỗi ở trường `error_reason` của access log. | Khác 0 | Chỉ **Sum** | TG; TG+LB |
| `LambdaTargetProcessedBytes` | Tổng byte load balancer xử lý cho request tới và response từ Lambda. | Khác 0 | Chỉ **Sum** | LB |
| `LambdaUserError` | Số request tới Lambda thất bại do **vấn đề của Lambda function** (load balancer không có quyền gọi; JSON response sai định dạng hoặc thiếu trường bắt buộc; body request/response vượt **1 MB**). Xem trường `error_reason`. | Khác 0 | Chỉ **Sum** | TG; TG+LB |

### Metric xác thực người dùng

| Metric | Mô tả | Điều kiện báo | Statistic | Dimension |
|---|---|---|---|---|
| `ELBAuthError` | Số lần xác thực không hoàn tất vì authenticate action **cấu hình sai**, load balancer **không kết nối được IdP**, hoặc **lỗi nội bộ**. Xem `error_reason`. | Khác 0 | Chỉ **Sum** | LB; AZ+LB |
| `ELBAuthFailure` | Số lần xác thực không hoàn tất vì IdP **từ chối** user, hoặc authorization code bị **dùng nhiều lần**. Xem `error_reason`. | Khác 0 | Chỉ **Sum** | LB; AZ+LB |
| `ELBAuthLatency` | Thời gian (ms) truy vấn IdP lấy ID token và thông tin user. Thao tác lỗi → thời gian tới khi lỗi. | Khác 0 | Mọi statistic có ý nghĩa | LB; AZ+LB |
| `ELBAuthRefreshTokenSuccess` | Số lần load balancer **làm mới user claim** thành công bằng refresh token của IdP. | Khác 0 | Chỉ **Sum** | LB; AZ+LB |
| `ELBAuthSuccess` | Số authenticate action **thành công**. Tăng ở **cuối** luồng xác thực, sau khi lấy được user claim từ IdP. | Khác 0 | Hữu ích nhất: **Sum** | LB; AZ+LB |
| `ELBAuthUserClaimsSizeExceeded` | Số lần IdP trả user claim **vượt 11K byte**. | Khác 0 | Chỉ **Sum** | LB; AZ+LB |

### Metric Target Optimizer

Điều kiện báo cho mọi dòng: target group **bật target optimizer** và giá trị khác 0. Dimension: LB; AZ+LB.

| Metric | Mô tả | Statistic |
|---|---|---|
| `TargetControlRequestCount` | Số request ALB chuyển tới agent. | Chỉ **Sum** |
| `TargetControlRequestRejectCount` | Số request ALB **từ chối** vì **không có target sẵn sàng** nhận request. Tăng vọt khi `TargetControlWorkQueueLength` bằng 0. | Chỉ **Sum** |
| `TargetControlActiveChannelCount` | Số **control channel** đang active giữa ALB và agent. Với một load balancer, nên **bằng số agent**; thấp hơn → agent cấu hình sai hoặc không khả dụng. | Chỉ **Sum** |
| `TargetControlNewChannelCount` | Số control channel **mới** tạo. Tăng khi thêm target mới có agent vào target group. | Chỉ **Sum** |
| `TargetControlChannelErrorCount` | Số control channel **không thiết lập được** hoặc gặp lỗi bất ngờ. Có lỗi → agent đó (và target của nó) **không nhận traffic ứng dụng**. | Chỉ **Sum** |
| `TargetControlWorkQueueLength` | Số **tín hiệu** ALB nhận từ agent xin request. Lấy từ snapshot **mỗi 1 phút** → không thấy thay đổi dưới 1 phút. | Chỉ **Sum** |
| `TargetControlProcessedBytes` | Số byte ALB xử lý cho traffic tới target group bật target optimizer. | Hữu ích nhất: **Sum** |

## Dimension

| Dimension | Mô tả |
|---|---|
| `AvailabilityZone` | Lọc dữ liệu metric theo **Availability Zone**. |
| `LoadBalancer` | Lọc theo **load balancer**. Dạng `app/load-balancer-name/1234567890123456` (phần cuối ARN của load balancer). |
| `TargetGroup` | Lọc theo **target group**. Dạng `targetgroup/target-group-name/1234567890123456` (phần cuối ARN của target group). |

## Statistic

- CloudWatch cung cấp **statistic** — tổng hợp dữ liệu metric trong một khoảng thời gian. Khi yêu cầu statistic, dữ liệu trả về được nhận diện bằng tên metric và **dimension** (cặp name/value định danh duy nhất một metric). Ví dụ: thống kê request cho mọi EC2 instance khỏe sau load balancer ở một AZ cụ thể.
- **Minimum** và **Maximum** phản ánh giá trị nhỏ/lớn nhất của các data point mà **từng node** load balancer báo trong mỗi cửa sổ lấy mẫu.
  - Ví dụ: node A có `HealthyHostCount` Min 2, Max 10, Avg 6; node B có Min 1, Max 5, Avg 3 → load balancer có **Min 1, Max 10, Average khoảng 4**.
- **Khuyến nghị:** giám sát `UnHealthyHostCount` **khác 0** trên statistic **Minimum**, và đặt alarm khi giá trị khác 0 kéo dài **hơn một data point**. Minimum phát hiện khi target bị **mọi node và mọi AZ** coi là không khỏe. Alarm trên **Average** hoặc **Maximum** hữu ích để **cảnh báo sớm** các vấn đề tiềm ẩn.
- Tự động khắc phục: dùng health check của load balancer với **EC2 Auto Scaling** hoặc **Amazon ECS**.
- **Sum** là tổng giá trị trên mọi node. Chỉ áp dụng cho metric được tổng hợp trên mọi node.
- **SampleCount** là số mẫu đo, thường **không hữu ích**. Ví dụ với `HealthyHostCount`, SampleCount là số mẫu các node báo, **không phải** số host khỏe.
- **Percentile (pNN.NN)** — tối đa 2 chữ số thập phân (ví dụ `p95.45`), cho biết vị trí tương đối của một giá trị trong tập dữ liệu. `p95` là giá trị mà **95%** dữ liệu nằm dưới. Percentile cho thấy **phân phối** tốt hơn average.
  - Ví dụ: hầu hết request được trả từ cache trong **1–2 ms**, nhưng **100–200 ms** khi cache rỗng. Maximum phản ánh trường hợp chậm nhất (~200 ms), Average không cho thấy phân phối. Percentile cho thấy bức tranh đầy đủ hơn — dùng **p99** làm ngưỡng alarm để đặt mục tiêu "không quá 1% request mất hơn 2 ms".

> Ghi chú người dịch: câu cuối trang gốc ghi "2 ms", không khớp với ví dụ 100–200 ms phía trước — có thể là lỗi; hãy coi số liệu này là minh họa.

## Xem CloudWatch metric

- Xem trong **Amazon EC2 console** dưới dạng biểu đồ giám sát — chỉ hiện data point khi load balancer **active và đang nhận request**.
- Hoặc xem trong **CloudWatch console**, hoặc bằng **AWS CLI**.

### Console (EC2)

**Lọc theo target group:**
1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
2. Trong thanh điều hướng, chọn **Target Groups**.
3. Chọn target group, rồi tab **Monitoring**.
4. (Tùy chọn) Lọc theo thời gian: chọn khoảng ở **Showing data for**.
5. Xem lớn một metric: chọn biểu đồ của nó.

**Lọc theo load balancer:**
1. Mở Amazon EC2 console.
2. Trong thanh điều hướng, chọn **Load Balancers**.
3. Chọn load balancer, rồi tab **Monitoring**.
4. (Tùy chọn) Chọn khoảng thời gian ở **Showing data for**.
5. Xem lớn một metric: chọn biểu đồ của nó.

### CloudWatch console
1. Mở CloudWatch console tại [https://console.aws.amazon.com/cloudwatch/](https://console.aws.amazon.com/cloudwatch/).
2. Trong thanh điều hướng, chọn **Metrics**.
3. Chọn namespace **ApplicationELB**.
4. (Tùy chọn) Xem một metric trên mọi dimension: nhập tên metric vào ô tìm kiếm.
5. (Tùy chọn) Lọc theo dimension:
   - **Per AppELB Metrics** — chỉ metric báo cho load balancer. Xem một load balancer: nhập tên vào ô tìm kiếm.
   - **Per AppELB, per TG Metrics** — chỉ metric báo cho target group.
   - **Per AppELB, per AZ Metrics** — metric báo cho load balancer theo AZ.
   - **Per AppELB, per AZ, per TG Metrics** — metric theo AZ và target group.

### AWS CLI

Liệt kê metric có sẵn bằng [`list-metrics`](https://docs.aws.amazon.com/cli/latest/reference/cloudwatch/list-metrics.html):

```bash
aws cloudwatch list-metrics --namespace AWS/ApplicationELB
```

Lấy statistic của metric bằng [`get-metric-statistics`](https://docs.aws.amazon.com/cli/latest/reference/cloudwatch/get-metric-statistics.html). CloudWatch coi **mỗi tổ hợp dimension** là **một metric riêng**; không lấy được statistic cho tổ hợp dimension **chưa được công bố** — phải dùng **đúng dimension** đã dùng khi tạo metric. Ví dụ lấy `UnHealthyHostCount` của một target group:

```bash
aws cloudwatch get-metric-statistics --namespace AWS/ApplicationELB \
--metric-name UnHealthyHostCount --statistics Average  --period 3600 \
--dimensions Name=LoadBalancer,Value=app/my-load-balancer/50dc6c495c0c9188 \
Name=TargetGroup,Value=targetgroup/my-targets/73e2d6bc24d8a067 \
--start-time 2016-04-18T00:00:00Z --end-time 2016-04-21T00:00:00Z
```

Ví dụ output:

```json
{
    "Datapoints": [
        {
            "Timestamp": "2016-04-18T22:00:00Z",
            "Average": 0.0,
            "Unit": "Count"
        },
        {
            "Timestamp": "2016-04-18T04:00:00Z",
            "Average": 0.0,
            "Unit": "Count"
        },
        ...
    ],
    "Label": "UnHealthyHostCount"
}
```

# Metric của proxy

> Nguồn: [Proxy metrics](https://docs.aws.amazon.com/elasticloadbalancing/latest/elbproxy/monitoring-metrics.html)

- ELB for Envoy publish **data point** lên CloudWatch cho proxy. CloudWatch cho phép lấy các data point đó dưới dạng chuỗi thời gian có thứ tự, gọi là **metric**. Dùng metric để xác nhận proxy hoạt động như mong đợi.
- Có thể tạo **CloudWatch alarm** theo dõi một metric; alarm gửi thông báo hoặc thực hiện hành động khi metric vượt ngưỡng bạn đặt.
- Proxy **chỉ gửi metric khi có request đi qua**. Khoảng thời gian không có dữ liệu thì CloudWatch không báo metric nào.

Bảng metric proxy publish lên CloudWatch, kèm **statistic có ý nghĩa nhất** cho mỗi metric:

**Request**

| Metric | Mô tả | Statistic |
|---|---|---|
| `RequestCount` | Số request proxy đã hoàn thành. Không tính kết nối bị reset trước khi gửi bất kỳ response nào. | Sum |

**Mã response trả về client (downstream)**

| Metric | Mô tả | Statistic |
|---|---|---|
| `HTTPCode_Downstream_2XX_Count` | Số response HTTP 2XX trả về client, **gồm cả response do proxy tự sinh**. | Sum |
| `HTTPCode_Downstream_3XX_Count` | Số response HTTP 3XX trả về client, gồm cả response do proxy tự sinh. | Sum |
| `HTTPCode_Downstream_4XX_Count` | Số response HTTP 4XX trả về client, gồm cả response do proxy tự sinh. | Sum |
| `HTTPCode_Downstream_5XX_Count` | Số response HTTP 5XX trả về client, gồm cả response do proxy tự sinh. | Sum |

**Mã response từ target (upstream)**

| Metric | Mô tả | Statistic |
|---|---|---|
| `HTTPCode_Upstream_2XX_Count` | Số response HTTP 2XX do target sinh ra. | Sum |
| `HTTPCode_Upstream_3XX_Count` | Số response HTTP 3XX do target sinh ra. | Sum |
| `HTTPCode_Upstream_4XX_Count` | Số response HTTP 4XX do target sinh ra. | Sum |
| `HTTPCode_Upstream_5XX_Count` | Số response HTTP 5XX do target sinh ra. | Sum |

**Lỗi kết nối và TLS**

| Metric | Mô tả | Statistic |
|---|---|---|
| `UpstreamConnectionErrorCount` | Số kết nối từ proxy tới target **không thiết lập được**. | Sum |
| `ClientTLSNegotiationErrorCount` | Số kết nối TLS từ client **không thiết lập được phiên TLS**. | Sum |
| `UpstreamTLSNegotiationErrorCount` | Số kết nối TLS từ proxy tới target không thiết lập được phiên TLS. | Sum |

**Độ trễ**

| Metric | Mô tả | Statistic |
|---|---|---|
| `UpstreamResponseTime` | Thời gian từ lúc request rời proxy tới khi proxy nhận response từ target. | Average |

> **Lưu ý:**
> - Metric `HTTPCode_Downstream_*` đếm **mọi** response trả về client, kể cả response proxy tự sinh. Metric `HTTPCode_Upstream_*` chỉ đếm response **target** sinh ra. So sánh cùng một class giữa hai nhóm cho biết **đại khái** response xuất phát từ đâu, nhưng không chính xác tuyệt đối. Proxy **không** publish số đếm 1XX, và tổng các class response **không bằng chính xác** `RequestCount` (vì `RequestCount` bỏ qua kết nối bị reset trước khi có response).
> - Nếu chuyển từ **Application Load Balancer**: proxy **không** publish `HTTPCode_ELB_4XX_Count` hay `HTTPCode_ELB_5XX_Count`. Dùng tổng `HTTPCode_Downstream_4XX_Count` và `HTTPCode_Downstream_5XX_Count` thay thế.

> **Lưu ý:** Proxy báo `UpstreamResponseTime` theo **mili giây**. Nếu chuyển từ ALB: metric tương đương `TargetResponseTime` của ALB tính theo **giây**.

## Statistic

CloudWatch cung cấp statistic dựa trên data point proxy publish. Các statistic hữu ích nhất:

- **Sum** — tổng giá trị trong khoảng thời gian. Có ý nghĩa nhất với các metric đếm như `RequestCount` và `HTTPCode_*`.
- **Average** — Sum chia cho số mẫu. Dùng cho metric độ trễ `UpstreamResponseTime`.
- **Minimum**, **Maximum**, **SampleCount** — cũng có, nhưng ít hữu ích với các metric đếm.

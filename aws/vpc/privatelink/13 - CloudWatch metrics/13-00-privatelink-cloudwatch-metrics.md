# CloudWatch metrics for AWS PrivateLink

> Nguồn: **AWS PrivateLink Guide — CloudWatch metrics for AWS PrivateLink**
> <https://docs.aws.amazon.com/vpc/latest/privatelink/privatelink-cloudwatch-metrics.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Metric và dimension của endpoint](#1-metric-và-dimension-của-endpoint)
2. [Metric và dimension của endpoint service](#2-metric-và-dimension-của-endpoint-service)
3. [Metric của resource endpoint và service-network endpoint](#3-metric-của-resource-endpoint-và-service-network-endpoint)
4. [Xem các CloudWatch metric](#4-xem-các-cloudwatch-metric)
5. [Dùng các quy tắc Contributor Insights dựng sẵn](#5-dùng-các-quy-tắc-contributor-insights-dựng-sẵn)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

AWS PrivateLink publish các data point tới Amazon CloudWatch cho interface endpoint, Gateway Load Balancer endpoint và endpoint service của bạn. CloudWatch cho phép bạn lấy số liệu thống kê về các data point đó dưới dạng một tập dữ liệu chuỗi thời gian có thứ tự, gọi là *metric*. Hãy coi metric là một biến cần giám sát, còn các data point là giá trị của biến đó theo thời gian. Mỗi data point có một timestamp đi kèm và một đơn vị đo tùy chọn.

Bạn có thể dùng metric để xác minh hệ thống đang hoạt động như mong đợi. Ví dụ, bạn có thể tạo một CloudWatch alarm để giám sát một metric được chỉ định và khởi động một hành động (chẳng hạn gửi thông báo tới một địa chỉ email) nếu metric vượt ra ngoài khoảng mà bạn coi là chấp nhận được.

Metric được publish cho mọi interface endpoint, Gateway Load Balancer endpoint và endpoint service. Chúng không được publish cho gateway endpoint. Metric của resource VPC endpoint và service-network VPC endpoint được Amazon VPC Lattice publish vào namespace `AWS/VpcLattice`, không phải vào `AWS/PrivateLinkEndpoints`. Để biết thêm thông tin, xem [Metric của resource endpoint và service-network endpoint](#resource-endpoint-service-network-endpoint-metrics). Mặc định, AWS PrivateLink gửi metric tới CloudWatch theo khoảng một phút, không mất thêm phí.

Để biết thêm thông tin, xem [Amazon CloudWatch User Guide](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/).

---

<a id="endpoint-metrics-dimensions"></a>

## 1. Metric và dimension của endpoint

**📘 Theo docs AWS**

Namespace `AWS/PrivateLinkEndpoints` có các metric sau cho interface endpoint và Gateway Load Balancer endpoint.

| Metric | Mô tả |
| --- | --- |
| ActiveConnections | Số kết nối đang hoạt động đồng thời. Bao gồm các kết nối ở trạng thái SYN\_SENT và ESTABLISHED.<br />**Tiêu chí báo cáo**: Endpoint nhận được lưu lượng trong khoảng một phút.<br />**Statistics**: Các statistic hữu ích nhất là `Average`, `Maximum` và `Minimum`.<br />**Dimension**:<br />• `Endpoint Type`, `Service Name`, `VPC Endpoint Id`, `VPC Id`<br />• `Endpoint Type`, `Service Name`, `Subnet Id`, `VPC Endpoint Id`, `VPC Id` |
| BytesProcessed | Số byte trao đổi giữa endpoint và endpoint service, gộp cả hai chiều. Đây là số byte tính phí cho chủ sở hữu endpoint. Hóa đơn hiển thị giá trị này theo GB.<br />**Tiêu chí báo cáo**: Endpoint nhận được lưu lượng trong khoảng một phút.<br />**Statistics**: Các statistic hữu ích nhất là `Average`, `Sum`, `Maximum` và `Minimum`.<br />**Dimension**:<br />• `Endpoint Type`, `Service Name`, `VPC Endpoint Id`, `VPC Id`<br />• `Endpoint Type`, `Service Name`, `Subnet Id`, `VPC Endpoint Id`, `VPC Id` |
| NewConnections | Số kết nối mới được thiết lập qua endpoint.<br />**Tiêu chí báo cáo**: Endpoint nhận được lưu lượng trong khoảng một phút.<br />**Statistics**: Các statistic hữu ích nhất là `Average`, `Sum`, `Maximum` và `Minimum`.<br />**Dimension**:<br />• `Endpoint Type`, `Service Name`, `VPC Endpoint Id`, `VPC Id`<br />• `Endpoint Type`, `Service Name`, `Subnet Id`, `VPC Endpoint Id`, `VPC Id` |
| PacketsDropped | Số packet bị endpoint drop. Metric này có thể không ghi nhận mọi packet bị drop. Giá trị tăng có thể cho thấy endpoint hoặc endpoint service không khỏe mạnh.<br />**Tiêu chí báo cáo**: Endpoint nhận được lưu lượng trong khoảng một phút.<br />**Statistics**: Các statistic hữu ích nhất là `Average`, `Sum` và `Maximum`.<br />**Dimension**:<br />• `Endpoint Type`, `Service Name`, `VPC Endpoint Id`, `VPC Id`<br />• `Endpoint Type`, `Service Name`, `Subnet Id`, `VPC Endpoint Id`, `VPC Id` |
| RstPacketsReceived | Số RST packet mà endpoint nhận được. Metric này bao gồm RST packet do load balancer gửi cũng như do các target của endpoint service gửi. Giá trị tăng có thể cho thấy endpoint service không khỏe mạnh. Metric này chỉ có với các endpoint ở cùng Region với endpoint service.<br />**Tiêu chí báo cáo**: Endpoint nhận được lưu lượng trong khoảng một phút.<br />**Statistics**: Các statistic hữu ích nhất là `Average`, `Sum` và `Maximum`.<br />**Dimension**:<br />• `Endpoint Type`, `Service Name`, `VPC Endpoint Id`, `VPC Id`<br />• `Endpoint Type`, `Service Name`, `Subnet Id`, `VPC Endpoint Id`, `VPC Id` |

Để lọc các metric này, dùng các dimension sau.

| Dimension | Mô tả |
| --- | --- |
| Endpoint Type | Lọc dữ liệu metric theo loại endpoint (Interface \| GatewayLoadBalancer). |
| Service Name | Lọc dữ liệu metric theo service name. |
| Subnet Id | Lọc dữ liệu metric theo subnet. |
| VPC Endpoint Id | Lọc dữ liệu metric theo VPC endpoint. |
| VPC Id | Lọc dữ liệu metric theo VPC. |

---

<a id="endpoint-service-metrics-dimensions"></a>

## 2. Metric và dimension của endpoint service

**📘 Theo docs AWS**

Namespace `AWS/PrivateLinkServices` có các metric sau cho endpoint service.

| Metric | Mô tả |
| --- | --- |
| ActiveConnections | Số kết nối đang hoạt động tối đa từ client tới target qua các endpoint. Giá trị tăng có thể cho thấy cần thêm target vào load balancer.<br />**Tiêu chí báo cáo**: Một endpoint đang kết nối tới endpoint service gửi lưu lượng trong khoảng một phút.<br />**Statistics**: Các statistic hữu ích nhất là `Average` và `Maximum`.<br />**Dimension**:<br />• `Service Id`<br />• `Az`, `Service Id`<br />• `Load Balancer Arn`, `Service Id`<br />• `Az`, `Load Balancer Arn`, `Service Id`<br />• `Service Id`, `VPC Endpoint Id` |
| BytesProcessed | Số byte trao đổi giữa endpoint service và endpoint, theo cả hai chiều.<br />**Tiêu chí báo cáo**: Một endpoint đang kết nối tới endpoint service gửi lưu lượng trong khoảng một phút.<br />**Statistics**: Các statistic hữu ích nhất là `Average`, `Sum` và `Maximum`.<br />**Dimension**:<br />• `Service Id`<br />• `Az`, `Service Id`<br />• `Load Balancer Arn`, `Service Id`<br />• `Az`, `Load Balancer Arn`, `Service Id`<br />• `Service Id`, `VPC Endpoint Id` |
| EndpointsCount | Số endpoint đang kết nối tới endpoint service.<br />**Tiêu chí báo cáo**: Có giá trị khác 0 trong khoảng năm phút.<br />**Statistics**: Các statistic hữu ích nhất là `Average` và `Maximum`.<br />**Dimension**:<br />• `Service Id` |
| NewConnections | Số kết nối mới được thiết lập từ client tới target qua các endpoint. Giá trị tăng có thể cho thấy cần thêm target vào load balancer.<br />**Tiêu chí báo cáo**: Một endpoint đang kết nối tới endpoint service gửi lưu lượng trong khoảng một phút.<br />**Statistics**: Các statistic hữu ích nhất là `Average`, `Sum` và `Maximum`.<br />**Dimension**:<br />• `Service Id`<br />• `Az`, `Service Id`<br />• `Load Balancer Arn`, `Service Id`<br />• `Az`, `Load Balancer Arn`, `Service Id`<br />• `Service Id`, `VPC Endpoint Id` |
| RstPacketsSent | Số RST packet mà endpoint service gửi tới các endpoint. Giá trị tăng có thể cho thấy có target không khỏe mạnh.<br />**Tiêu chí báo cáo**: Một endpoint đang kết nối tới endpoint service gửi lưu lượng trong khoảng một phút.<br />**Statistics**: Các statistic hữu ích nhất là `Average`, `Sum` và `Maximum`.<br />**Dimension**:<br />• `Service Id`<br />• `Az`, `Service Id`<br />• `Load Balancer Arn`, `Service Id`<br />• `Az`, `Load Balancer Arn`, `Service Id`<br />• `Service Id`, `VPC Endpoint Id` |
| RstPacketsGenerated | Số RST packet do các load balancer của endpoint service sinh ra.<br />**Tiêu chí báo cáo**: Một endpoint đang kết nối tới endpoint service gửi lưu lượng trong khoảng một phút.<br />**Statistics**: Các statistic hữu ích nhất là `Average`, `Sum` và `Maximum`.<br />**Dimension**:<br />• `Service Id`<br />• `Az`, `Service Id`<br />• `Load Balancer Arn`, `Service Id`<br />• `Az`, `Load Balancer Arn`, `Service Id`<br />• `Service Id`, `VPC Endpoint Id` |

Để lọc các metric này, dùng các dimension sau.

| Dimension | Mô tả |
| --- | --- |
| Az | Lọc dữ liệu metric theo Availability Zone. |
| Load Balancer Arn | Lọc dữ liệu metric theo load balancer. |
| Service Id | Lọc dữ liệu metric theo endpoint service. |
| VPC Endpoint Id | Lọc dữ liệu metric theo VPC endpoint. |

**💡 Giải thích thêm**

- Hai namespace là **hai góc nhìn**: `AWS/PrivateLinkEndpoints` dành cho phía **consumer** (chủ endpoint), `AWS/PrivateLinkServices` dành cho phía **provider** (chủ endpoint service).
- Mỗi dòng dưới chữ **Dimension** trong bảng là một **tổ hợp** dimension mà metric được báo cáo theo.

---

<a id="resource-endpoint-service-network-endpoint-metrics"></a>

## 3. Metric của resource endpoint và service-network endpoint

**📘 Theo docs AWS**

> **Quan trọng**
>
> Metric của resource VPC endpoint và service-network VPC endpoint được publish vào namespace `AWS/VpcLattice`, không phải vào `AWS/PrivateLinkEndpoints`.

Namespace `AWS/VpcLattice` có các metric sau cho resource VPC endpoint và service-network VPC endpoint.

| Metric | Mô tả |
| --- | --- |
| BytesProcessed | Số byte được xử lý giữa client và tài nguyên, gộp cả hai chiều.<br />**Statistics**: `Sum`. |
| PacketsDropped | Số packet bị drop trên đường tới tài nguyên.<br />**Statistics**: `Sum`. |
| NewFlows | Số flow (kết nối) mới được thiết lập với tài nguyên trong khoảng một phút.<br />**Statistics**: `Sum`. |
| ActiveFlows | Số flow hiện đang được thiết lập với tài nguyên, gồm cả các flow nhàn rỗi vẫn còn được theo dõi.<br />**Statistics**: `Average` và `Maximum`. |

Dimension: `VPC Endpoint Id`; `VPC Endpoint Id`, `AvailabilityZone`.

Chủ sở hữu tài nguyên nhận được các metric tương ứng cho resource gateway và resource configuration của mình. Để xem danh sách đầy đủ các metric và dimension, xem [CloudWatch metrics for Amazon VPC Lattice](https://docs.aws.amazon.com/vpc-lattice/latest/ug/monitoring-cloudwatch.html) trong *Amazon VPC Lattice User Guide*.

---

<a id="view-privatelink-metrics"></a>

## 4. Xem các CloudWatch metric

**📘 Theo docs AWS**

Bạn có thể xem các CloudWatch metric này bằng Amazon VPC console, CloudWatch console hoặc AWS CLI như sau.

**Để xem metric bằng Amazon VPC console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Endpoints**. Chọn endpoint của bạn rồi chọn tab **Monitoring**.
1. Trong navigation pane, chọn **Endpoint services**. Chọn endpoint service của bạn rồi chọn tab **Monitoring**.

**Để xem metric bằng CloudWatch console**

1. Mở CloudWatch console tại [https://console.aws.amazon.com/cloudwatch/](https://console.aws.amazon.com/cloudwatch/).
1. Trong navigation pane, chọn **Metrics**.
1. Chọn namespace **AWS/PrivateLinkEndpoints**.
1. Chọn namespace **AWS/PrivateLinkServices**.
1. Với resource VPC endpoint và service-network VPC endpoint, chọn namespace **AWS/VpcLattice**.

**Để xem metric bằng AWS CLI**

Dùng lệnh [list-metrics](https://docs.aws.amazon.com/cli/latest/reference/cloudwatch/list-metrics.html) sau để liệt kê các metric hiện có của interface endpoint và Gateway Load Balancer endpoint:

```
aws cloudwatch list-metrics --namespace AWS/PrivateLinkEndpoints
```

Dùng lệnh [list-metrics](https://docs.aws.amazon.com/cli/latest/reference/cloudwatch/list-metrics.html) sau để liệt kê các metric hiện có của endpoint service:

```
aws cloudwatch list-metrics --namespace AWS/PrivateLinkServices
```

Dùng lệnh [list-metrics](https://docs.aws.amazon.com/cli/latest/reference/cloudwatch/list-metrics.html) sau để liệt kê các metric hiện có của resource VPC endpoint và service-network VPC endpoint:

```
aws cloudwatch list-metrics --namespace AWS/VpcLattice
```

---

<a id="privatelink-contributor-insights"></a>

## 5. Dùng các quy tắc Contributor Insights dựng sẵn

**📘 Theo docs AWS**

AWS PrivateLink cung cấp các quy tắc Contributor Insights dựng sẵn cho endpoint service, giúp bạn tìm ra những endpoint đóng góp nhiều nhất vào từng metric được hỗ trợ. Để biết thêm thông tin, xem [Contributor Insights](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/ContributorInsights.html) trong *Amazon CloudWatch User Guide*.

AWS PrivateLink cung cấp các quy tắc sau:

- `VpcEndpointService-ActiveConnectionsByEndpointId-v1` – Xếp hạng endpoint theo số kết nối đang hoạt động.
- `VpcEndpointService-BytesByEndpointId-v1` – Xếp hạng endpoint theo số byte được xử lý.
- `VpcEndpointService-NewConnectionsByEndpointId-v1` – Xếp hạng endpoint theo số kết nối mới.
- `VpcEndpointService-RstPacketsByEndpointId-v1` – Xếp hạng endpoint theo số RST packet được gửi tới endpoint.

Trước khi dùng được một quy tắc dựng sẵn, bạn phải bật nó. Sau khi bạn bật một quy tắc, nó bắt đầu thu thập dữ liệu contributor. Để biết về phí của Contributor Insights, xem [Amazon CloudWatch Pricing](https://aws.amazon.com/cloudwatch/pricing/).

Bạn phải có các quyền sau để dùng Contributor Insights:

- `cloudwatch:DeleteInsightRules` – Để xóa các quy tắc Contributor Insights.
- `cloudwatch:DisableInsightRules` – Để tắt các quy tắc Contributor Insights.
- `cloudwatch:GetInsightRuleReport` – Để lấy dữ liệu.
- `cloudwatch:ListManagedInsightRules` – Để liệt kê các quy tắc Contributor Insights hiện có.
- `cloudwatch:PutManagedInsightRules` – Để bật các quy tắc Contributor Insights.

<a id="enable-contributor-insights"></a>

### 5.1. Bật các quy tắc Contributor Insights

Dùng các quy trình sau để bật các quy tắc dựng sẵn của AWS PrivateLink bằng AWS Management Console hoặc AWS CLI.

**Để bật các quy tắc Contributor Insights cho AWS PrivateLink bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Endpoint services**.
1. Chọn endpoint service của bạn.
1. Ở tab **Contributor Insights**, chọn **Enable**.
1. (Tùy chọn) Mặc định, mọi quy tắc đều được bật. Để chỉ bật một số quy tắc cụ thể, chọn các quy tắc không nên bật rồi chọn **Actions**, **Disable rule**. Khi được yêu cầu xác nhận, chọn **Disable**.

**Để bật các quy tắc Contributor Insights cho AWS PrivateLink bằng AWS CLI**

1. Dùng lệnh [list-managed-insight-rules](https://docs.aws.amazon.com/cli/latest/reference/cloudwatch/list-managed-insight-rules.html) như sau để liệt kê các quy tắc hiện có. Với tùy chọn `--resource-arn`, chỉ định ARN của endpoint service.

   ```
   aws cloudwatch list-managed-insight-rules --resource-arn arn:aws:ec2:region:account-id:vpc-endpoint-service/vpc-svc-0123456789EXAMPLE
   ```

1. Trong output của lệnh `list-managed-insight-rules`, sao chép tên template từ trường `TemplateName`. Dưới đây là một ví dụ về trường này.

   ```json
   "TemplateName": "VpcEndpointService-NewConnectionsByEndpointId-v1"
   ```

1. Dùng lệnh [put-managed-insight-rules](https://docs.aws.amazon.com/cli/latest/reference/cloudwatch/put-managed-insight-rules.html) như sau để bật quy tắc. Bạn phải chỉ định tên template và ARN của endpoint service.

   ```
   aws cloudwatch put-managed-insight-rules --managed-rules TemplateName=VpcEndpointService-NewConnectionsByEndpointId-v1,ResourceARN=arn:aws:ec2:region:account-id:vpc-endpoint-service/vpc-svc-0123456789EXAMPLE
   ```

<a id="disable-contributor-insights"></a>

### 5.2. Tắt các quy tắc Contributor Insights

Bạn có thể tắt các quy tắc dựng sẵn của AWS PrivateLink bất cứ lúc nào. Sau khi bạn tắt một quy tắc, nó ngừng thu thập dữ liệu contributor, nhưng dữ liệu contributor hiện có được giữ cho tới khi đủ 15 ngày tuổi. Sau khi tắt một quy tắc, bạn có thể bật lại để tiếp tục thu thập dữ liệu contributor.

**Để tắt các quy tắc Contributor Insights cho AWS PrivateLink bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Endpoint services**.
1. Chọn endpoint service của bạn.
1. Ở tab **Contributor Insights**, chọn **Disable all** để tắt mọi quy tắc. Hoặc mở rộng panel **Rules**, chọn các quy tắc cần tắt, rồi chọn **Actions**, **Disable rule**.
1. Khi được yêu cầu xác nhận, chọn **Disable**.

**Để tắt các quy tắc Contributor Insights cho AWS PrivateLink bằng AWS CLI**

Dùng lệnh [disable-insight-rules](https://docs.aws.amazon.com/cli/latest/reference/cloudwatch/disable-insight-rules.html) để tắt một quy tắc.

<a id="delete-contributor-insights"></a>

### 5.3. Xóa các quy tắc Contributor Insights

Dùng các quy trình sau để xóa các quy tắc dựng sẵn của AWS PrivateLink bằng AWS Management Console hoặc AWS CLI. Sau khi bạn xóa một quy tắc, nó ngừng thu thập dữ liệu contributor và AWS xóa dữ liệu contributor hiện có.

**Để xóa các quy tắc Contributor Insights cho AWS PrivateLink bằng console**

1. Mở CloudWatch console tại [https://console.aws.amazon.com/cloudwatch/](https://console.aws.amazon.com/cloudwatch/).
1. Trong navigation pane, chọn **Insights**, **Contributor Insights**.
1. Mở rộng panel **Rules** rồi chọn các quy tắc.
1. Chọn **Actions**, **Delete rule**.
1. Khi được yêu cầu xác nhận, chọn **Delete**.

**Để xóa các quy tắc Contributor Insights cho AWS PrivateLink bằng AWS CLI**

Dùng lệnh [delete-insight-rules](https://docs.aws.amazon.com/cli/latest/reference/cloudwatch/delete-insight-rules.html) để xóa một quy tắc.

**💡 Giải thích thêm**

- **Tắt**: dữ liệu cũ còn giữ tới 15 ngày, bật lại được. **Xóa**: dữ liệu cũ mất luôn.

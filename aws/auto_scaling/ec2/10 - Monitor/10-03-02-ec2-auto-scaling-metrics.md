# Amazon CloudWatch metrics for Amazon EC2 Auto Scaling

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Amazon CloudWatch metrics for Amazon EC2 Auto Scaling**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/ec2-auto-scaling-metrics.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên metric, dimension, statistic (`Average`, `Sum`…), tên lệnh CLI giữ nguyên. *Reporting criteria* dịch là "Điều kiện báo cáo".
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [10-03-00-ec2-auto-scaling-cloudwatch-monitoring.md](10-03-00-ec2-auto-scaling-cloudwatch-monitoring.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Auto Scaling group metrics](#1-auto-scaling-group-metrics)
   - [1.1 Metric theo capacity unit](#11-metric-theo-capacity-unit)
   - [1.2 Metric cho warm pool](#12-metric-cho-warm-pool)
2. [Dimension cho Auto Scaling group metrics](#2-dimension-cho-auto-scaling-group-metrics)
3. [Predictive scaling metrics và dimension](#3-predictive-scaling-metrics-và-dimension)
4. [Bật Auto Scaling group metrics (console)](#4-bật-auto-scaling-group-metrics-console)
5. [Bật Auto Scaling group metrics (AWS CLI)](#5-bật-auto-scaling-group-metrics-aws-cli)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Amazon EC2 Auto Scaling publish các metric sau trong namespace `AWS/AutoScaling`. Các Auto Scaling group metric thực sự có sẵn phụ thuộc vào việc bạn có bật group metrics hay không, và bạn đã bật những group metric nào. Group metrics có sẵn với granularity một phút, không tốn thêm phí, nhưng bạn phải bật chúng.

Khi bạn bật Auto Scaling group metrics, Amazon EC2 Auto Scaling gửi dữ liệu lấy mẫu tới CloudWatch mỗi phút theo cơ chế best-effort. Trong những trường hợp hiếm hoi khi CloudWatch bị gián đoạn dịch vụ, dữ liệu không được bổ sung lại (backfill) để lấp các khoảng trống trong lịch sử group metric.

**💡 Giải thích thêm**

- Group metrics: miễn phí, granularity 1 phút, **mặc định tắt** — phải bật.
- Gửi theo best-effort: nếu CloudWatch gián đoạn thì khoảng trống trong lịch sử sẽ không được lấp lại.

---

## 1. Auto Scaling group metrics

**📘 Theo docs AWS**

Với các metric này, bạn có được khả năng quan sát gần như liên tục lịch sử của Auto Scaling group, chẳng hạn các thay đổi về kích thước group theo thời gian.

| Metric | Mô tả |
| --- | --- |
| GroupMinSize | Kích thước tối thiểu của Auto Scaling group.<br />**Điều kiện báo cáo**: Được báo cáo nếu metrics collection được bật. |
| GroupMaxSize | Kích thước tối đa của Auto Scaling group.<br />**Điều kiện báo cáo**: Được báo cáo nếu metrics collection được bật. |
| GroupDesiredCapacity | Số instance mà Auto Scaling group cố gắng duy trì.<br />**Điều kiện báo cáo**: Được báo cáo nếu metrics collection được bật. |
| GroupInServiceInstances | Số instance đang chạy như một phần của Auto Scaling group. Metric này không bao gồm instance đang pending hoặc đang terminate.<br />**Điều kiện báo cáo**: Được báo cáo nếu metrics collection được bật. |
| GroupPendingInstances | Số instance đang pending. Một instance pending chưa in service. Metric này không bao gồm instance đang in service hoặc đang terminate.<br />**Điều kiện báo cáo**: Được báo cáo nếu metrics collection được bật. |
| GroupStandbyInstances | Số instance ở trạng thái `Standby`. Instance ở trạng thái này vẫn đang chạy nhưng không chủ động in service.<br />**Điều kiện báo cáo**: Được báo cáo nếu metrics collection được bật. |
| GroupTerminatingInstances | Số instance đang trong quá trình terminate. Metric này không bao gồm instance đang in service, pending, hoặc đang quay về warm pool sau khi Auto Scaling group scale in.<br />**Điều kiện báo cáo**: Được báo cáo nếu metrics collection được bật. |
| GroupTerminatingRetainedInstances | Số instance ở trạng thái `Terminating:Retained`.<br />**Điều kiện báo cáo**: Được báo cáo nếu metrics collection được bật. |
| GroupTotalInstances | Tổng số instance trong Auto Scaling group. Metric này xác định số instance đang in service, pending và terminating.<br />**Điều kiện báo cáo**: Được báo cáo nếu metrics collection được bật. |

### 1.1 Metric theo capacity unit

**📘 Theo docs AWS**

Khi bạn cấu hình một mixed instances group để đo desired capacity bằng các đơn vị khác nhau, chẳng hạn bằng cách gán weight dựa trên số vCPU của mỗi instance type, các metric sau đếm số đơn vị (unit) mà Auto Scaling group đang dùng. Nếu bạn không cấu hình mixed instances group để đo desired capacity bằng đơn vị khác, các metric sau vẫn được điền giá trị, nhưng bằng với các metric được định nghĩa trong bảng trước. Để biết thêm thông tin, xem [Setup overview for creating a mixed instances group](../07%20-%20Auto%20Scaling%20groups/07-01-03-01-mixed-instances-groups-set-up-overview.md).

| Metric | Mô tả |
| --- | --- |
| GroupInServiceCapacity | Số capacity unit đang chạy như một phần của Auto Scaling group.<br />**Điều kiện báo cáo**: Được báo cáo nếu metrics collection được bật. |
| GroupPendingCapacity | Số capacity unit đang pending.<br />**Điều kiện báo cáo**: Được báo cáo nếu metrics collection được bật. |
| GroupStandbyCapacity | Số capacity unit ở trạng thái `Standby`.<br />**Điều kiện báo cáo**: Được báo cáo nếu metrics collection được bật. |
| GroupTerminatingCapacity | Số capacity unit đang trong quá trình terminate.<br />**Điều kiện báo cáo**: Được báo cáo nếu metrics collection được bật. |
| GroupTerminatingRetainedCapacity | Số capacity unit tương ứng với các instance ở trạng thái `Terminating:Retained`.<br />**Điều kiện báo cáo**: Được báo cáo nếu metrics collection được bật. |
| GroupTotalCapacity | Tổng số capacity unit trong Auto Scaling group.<br />**Điều kiện báo cáo**: Được báo cáo nếu metrics collection được bật. |

**💡 Giải thích thêm**

`Group...Instances` đếm **số instance**; `Group...Capacity` đếm **số unit** (theo weight). Không dùng weight → hai nhóm có giá trị bằng nhau.

### 1.2 Metric cho warm pool

**📘 Theo docs AWS**

Amazon EC2 Auto Scaling cũng báo cáo các metric sau cho những Auto Scaling group có warm pool. Để biết thêm thông tin, xem [Decrease latency for applications with long boot times using warm pools](../07%20-%20Auto%20Scaling%20groups/07-08-00-ec2-auto-scaling-warm-pools.md).

| Metric | Mô tả |
| --- | --- |
| WarmPoolMinSize | Kích thước tối thiểu của warm pool.<br />**Điều kiện báo cáo**: Được báo cáo nếu metrics collection được bật. |
| WarmPoolDesiredCapacity | Lượng capacity mà Amazon EC2 Auto Scaling cố gắng duy trì trong warm pool.<br />Giá trị này bằng maximum size của Auto Scaling group trừ desired capacity của nó, hoặc, nếu được đặt, bằng maximum prepared capacity của Auto Scaling group trừ desired capacity.<br />Tuy nhiên, khi minimum size của warm pool bằng hoặc lớn hơn hiệu giữa maximum size (hoặc, nếu được đặt, maximum prepared capacity) và desired capacity của Auto Scaling group, thì warm pool desired capacity sẽ bằng `WarmPoolMinSize`.<br />**Điều kiện báo cáo**: Được báo cáo nếu metrics collection được bật. |
| WarmPoolPendingCapacity | Lượng capacity trong warm pool đang pending. Bao gồm các instance đang quay về warm pool sau khi Auto Scaling group scale in. Metric này không bao gồm instance đang running, stopped hoặc terminating.<br />**Điều kiện báo cáo**: Được báo cáo nếu metrics collection được bật. |
| WarmPoolPendingRetainedCapacity | Theo dõi các instance retained đang quay về warm pool.<br />**Điều kiện báo cáo**: Được báo cáo nếu metrics collection được bật. |
| WarmPoolTerminatingCapacity | Lượng capacity trong warm pool đang trong quá trình terminate. Metric này không bao gồm instance đang running, stopped hoặc pending.<br />**Điều kiện báo cáo**: Được báo cáo nếu metrics collection được bật. |
| WarmPoolTerminatingRetainedCapacity | Theo dõi các instance retained đang terminate khỏi warm pool.<br />**Điều kiện báo cáo**: Được báo cáo nếu metrics collection được bật. |
| WarmPoolWarmedCapacity | Lượng capacity sẵn sàng để vào Auto Scaling group khi scale out. Metric này không bao gồm instance đang pending hoặc terminating.<br />**Điều kiện báo cáo**: Được báo cáo nếu metrics collection được bật. |
| WarmPoolTotalCapacity | Tổng capacity của warm pool, bao gồm instance đang running, stopped, pending hoặc terminating.<br />**Điều kiện báo cáo**: Được báo cáo nếu metrics collection được bật. |
| GroupAndWarmPoolDesiredCapacity | Desired capacity của Auto Scaling group và warm pool cộng lại.<br />**Điều kiện báo cáo**: Được báo cáo nếu metrics collection được bật. |
| GroupAndWarmPoolTotalCapacity | Tổng capacity của Auto Scaling group và warm pool cộng lại. Bao gồm instance đang running, stopped, pending, terminating hoặc in service.<br />**Điều kiện báo cáo**: Được báo cáo nếu metrics collection được bật. |

**💡 Giải thích thêm**

Cách tính `WarmPoolDesiredCapacity` theo bảng trên:

```
X = (maximum prepared capacity nếu đã đặt, ngược lại maximum size) − desired capacity
nếu WarmPoolMinSize >= X  → WarmPoolDesiredCapacity = WarmPoolMinSize
ngược lại                 → WarmPoolDesiredCapacity = X
```

---

## 2. Dimension cho Auto Scaling group metrics

**📘 Theo docs AWS**

Bạn có thể dùng các dimension sau để lọc các metric được liệt kê trong các bảng trước.

| Dimension | Mô tả |
| --- | --- |
| AutoScalingGroupName | Lọc theo tên của một Auto Scaling group. |

---

## 3. Predictive scaling metrics và dimension

**📘 Theo docs AWS**

Namespace `AWS/AutoScaling` bao gồm các metric sau cho predictive scaling.

Các metric có độ phân giải (resolution) một giờ.

Bạn có thể đánh giá độ chính xác của dự báo bằng cách so sánh giá trị dự báo với giá trị thực tế. Để biết thêm thông tin về việc đánh giá độ chính xác dự báo bằng các metric này, xem [Monitor predictive scaling metrics with CloudWatch](../08%20-%20Scale%20your%20group/08-07-03-01-monitor-predictive-scaling-cloudwatch.md).

| Metric | Mô tả | Dimension |
| --- | --- | --- |
| PredictiveScalingLoadForecast | Lượng load dự kiến được ứng dụng của bạn tạo ra.<br />Statistic `Average`, `Minimum` và `Maximum` hữu ích, nhưng statistic `Sum` thì không.<br />**Điều kiện báo cáo**: Được báo cáo sau khi dự báo ban đầu được tạo. | AutoScalingGroupName, PolicyName, PairIndex |
| PredictiveScalingCapacityForecast | Lượng capacity dự kiến cần để đáp ứng nhu cầu ứng dụng. Giá trị này dựa trên load forecast và mức target utilization mà bạn muốn duy trì cho các instance Auto Scaling.<br />Statistic `Average`, `Minimum` và `Maximum` hữu ích, nhưng statistic `Sum` thì không.<br />**Điều kiện báo cáo**: Được báo cáo sau khi dự báo ban đầu được tạo. | AutoScalingGroupName, PolicyName |
| PredictiveScalingMetricPairCorrelation | Mức tương quan (correlation) giữa scaling metric và giá trị trung bình theo instance của load metric. Predictive scaling giả định tương quan cao. Vì vậy, nếu bạn thấy giá trị thấp cho metric này, tốt hơn là không dùng metric pair.<br />Statistic `Average`, `Minimum` và `Maximum` hữu ích, nhưng statistic `Sum` thì không.<br />**Điều kiện báo cáo**: Được báo cáo sau khi dự báo ban đầu được tạo. | AutoScalingGroupName, PolicyName, PairIndex |

> **Lưu ý**
> Dimension `PairIndex` trả về thông tin liên quan tới chỉ số (index) của cặp load-scaling metric do Amazon EC2 Auto Scaling gán. Hiện tại, giá trị hợp lệ duy nhất là `0`.

**💡 Giải thích thêm**

| | Group metrics | Predictive scaling metrics |
|---|---|---|
| Resolution | 1 phút | 1 giờ |
| Có khi | Đã enable metrics collection | Sau khi dự báo ban đầu được tạo |
| Dimension | `AutoScalingGroupName` | `AutoScalingGroupName`, `PolicyName` (+ `PairIndex` cho 2 metric) |
| Statistic nên dùng | — | `Average`, `Minimum`, `Maximum` (không dùng `Sum`) |

---

## 4. Bật Auto Scaling group metrics (console)

**📘 Theo docs AWS**

**Bật group metrics**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/), và chọn **Auto Scaling Groups** trong navigation pane.
2. Đánh dấu ô chọn bên cạnh Auto Scaling group của bạn.

   Một split pane mở ra ở cuối trang.
3. Trên tab **Monitoring**, đánh dấu ô **Auto Scaling group metrics collection**, **Enable** nằm ở đầu trang dưới mục **Auto Scaling**.

**Tắt group metrics**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/), và chọn **Auto Scaling Groups** trong navigation pane.
2. Chọn Auto Scaling group của bạn.
3. Trên tab **Monitoring**, bỏ đánh dấu ô **Auto Scaling group metrics collection**, **Enable**.

---

## 5. Bật Auto Scaling group metrics (AWS CLI)

**📘 Theo docs AWS**

**Bật Auto Scaling group metrics**
Bật một hoặc nhiều group metric bằng lệnh [enable-metrics-collection](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/enable-metrics-collection.html). Ví dụ, lệnh sau bật một metric duy nhất cho Auto Scaling group được chỉ định.

```
aws autoscaling enable-metrics-collection --auto-scaling-group-name my-asg \
  --metrics GroupDesiredCapacity --granularity "1Minute"
```

Nếu bạn bỏ qua tùy chọn `--metrics`, tất cả metric sẽ được bật.

```
aws autoscaling enable-metrics-collection --auto-scaling-group-name my-asg \
  --granularity "1Minute"
```

**Tắt Auto Scaling group metrics**
Dùng lệnh [disable-metrics-collection](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/disable-metrics-collection.html) để tắt tất cả group metric.

```
aws autoscaling disable-metrics-collection --auto-scaling-group-name my-asg
```

**💡 Giải thích thêm**

| Muốn | Lệnh |
|---|---|
| Bật 1 vài metric | `enable-metrics-collection --metrics <tên> --granularity "1Minute"` |
| Bật tất cả | `enable-metrics-collection --granularity "1Minute"` (bỏ `--metrics`) |
| Tắt tất cả | `disable-metrics-collection` |

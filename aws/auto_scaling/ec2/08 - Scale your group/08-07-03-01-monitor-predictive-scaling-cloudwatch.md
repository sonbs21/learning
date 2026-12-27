# Monitor predictive scaling metrics with CloudWatch

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Monitor predictive scaling metrics with CloudWatch**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/monitor-predictive-scaling-cloudwatch.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên metric, namespace, statistic, *mean absolute percentage error (MAPE)*, tên tab/nút trên console và JSON giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [08-07-03-00-predictive-scaling-graphs.md](08-07-03-00-predictive-scaling-graphs.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Trực quan hóa dữ liệu dự báo lịch sử](#1-trực-quan-hóa-dữ-liệu-dự-báo-lịch-sử)
2. [Tạo metric độ chính xác bằng metric math](#2-tạo-metric-độ-chính-xác-bằng-metric-math)
   - [2.1 Trực quan hóa metric độ chính xác và đặt alarm](#21-trực-quan-hóa-metric-độ-chính-xác-và-đặt-alarm)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Tùy nhu cầu, bạn có thể thích truy cập dữ liệu theo dõi predictive scaling từ Amazon CloudWatch thay vì Amazon EC2 Auto Scaling console. Sau khi bạn tạo predictive scaling policy, policy thu thập dữ liệu dùng để dự báo tải và capacity tương lai. Sau khi dữ liệu này được thu thập, nó được tự động lưu vào CloudWatch theo các khoảng đều đặn. Khi đó, bạn có thể dùng CloudWatch để hình dung policy hoạt động tốt thế nào theo thời gian. Bạn cũng có thể tạo CloudWatch alarm để thông báo cho bạn khi các chỉ số hiệu năng thay đổi vượt giới hạn bạn định nghĩa trong CloudWatch.

---

## 1. Trực quan hóa dữ liệu dự báo lịch sử

**📘 Theo docs AWS**

Bạn có thể xem dữ liệu dự báo load và capacity của một predictive scaling policy trong CloudWatch. Việc này có ích khi trực quan hóa dự báo so với các CloudWatch metric khác trong một biểu đồ. Nó cũng có ích khi xem khoảng thời gian rộng hơn để thấy xu hướng theo thời gian. Bạn có thể truy cập tới 15 tháng metric lịch sử để có góc nhìn tốt hơn về hiệu quả của policy.

Để biết thêm, xem [Predictive scaling metrics and dimensions](../10%20-%20Monitor/10-03-02-ec2-auto-scaling-metrics.md#3-predictive-scaling-metrics-và-dimension).

**Để xem dữ liệu dự báo lịch sử bằng CloudWatch console**

1. Mở CloudWatch console tại [https://console.aws.amazon.com/cloudwatch/](https://console.aws.amazon.com/cloudwatch/).
2. Ở navigation pane, chọn **Metrics** rồi **All metrics**.
3. Chọn metric namespace **Auto Scaling**.
4. Chọn một trong các tùy chọn sau để xem metric dự báo load hoặc dự báo capacity:
   - **Predictive Scaling Load Forecasts**
   - **Predictive Scaling Capacity Forecasts**
5. Trong ô tìm kiếm, nhập tên predictive scaling policy hoặc tên Auto Scaling group, rồi nhấn Enter để lọc kết quả.
6. Để vẽ biểu đồ một metric, chọn check box cạnh metric. Để đổi tên biểu đồ, chọn biểu tượng bút chì. Để đổi khoảng thời gian, chọn một trong các giá trị định sẵn hoặc chọn **custom**. Để biết thêm, xem [Graphing a metric](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/graph_a_metric.html) trong *Amazon CloudWatch User Guide*.
7. Để đổi statistic, chọn tab **Graphed metrics**. Chọn tiêu đề cột hoặc một giá trị riêng, rồi chọn statistic khác. Dù bạn có thể chọn bất kỳ statistic nào cho mỗi metric, không phải statistic nào cũng hữu ích cho metric **PredictiveScalingLoadForecast** và **PredictiveScalingCapacityForecast**. Ví dụ, statistic **Average**, **Minimum** và **Maximum** hữu ích, nhưng statistic **Sum** thì không.
8. Để thêm metric khác vào biểu đồ, dưới **Browse**, chọn **All**, tìm metric cụ thể, rồi chọn check box cạnh nó. Bạn có thể thêm tối đa 10 metric.

   Ví dụ, để thêm giá trị thực tế của CPU utilization vào biểu đồ, chọn namespace **EC2** rồi chọn **By Auto Scaling Group**. Sau đó, chọn check box cho metric **CPUUtilization** và Auto Scaling group cụ thể.
9. (Tùy chọn) Để thêm biểu đồ vào một CloudWatch dashboard, chọn **Actions**, **Add to dashboard**.

**💡 Giải thích thêm**

| Điểm | Theo trang |
|---|---|
| Namespace | **Auto Scaling** |
| Metric | `PredictiveScalingLoadForecast`, `PredictiveScalingCapacityForecast` |
| Lịch sử | Tới 15 tháng |
| Statistic nên dùng | Average, Minimum, Maximum — **không** dùng Sum |
| Số metric mỗi biểu đồ | Tối đa 10 (ví dụ: thêm `CPUUtilization` thực tế để so với dự báo) |

---

## 2. Tạo metric độ chính xác bằng metric math

**📘 Theo docs AWS**

Với metric math, bạn có thể query nhiều CloudWatch metric và dùng math expression để tạo time series mới dựa trên các metric này. Bạn có thể trực quan hóa các time series kết quả trên CloudWatch console và thêm chúng vào dashboard. Để biết thêm về metric math, xem [Using metric math](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/using-metric-math.html) trong *Amazon CloudWatch User Guide*.

Dùng metric math, bạn có thể vẽ dữ liệu mà Amazon EC2 Auto Scaling tạo ra cho predictive scaling theo nhiều cách khác nhau. Điều này giúp bạn theo dõi hiệu năng policy theo thời gian, và giúp bạn hiểu tổ hợp metric của mình có thể cải thiện được không.

Ví dụ, bạn có thể dùng một metric math expression để theo dõi [mean absolute percentage error](https://en.wikipedia.org/wiki/Mean_absolute_percentage_error) (MAPE). Metric MAPE giúp theo dõi chênh lệch giữa giá trị dự báo và giá trị thực tế quan sát được trong một cửa sổ dự báo. Thay đổi giá trị MAPE có thể cho thấy hiệu năng của policy có đang giảm dần theo thời gian khi bản chất ứng dụng thay đổi hay không. MAPE tăng báo hiệu khoảng cách lớn hơn giữa giá trị dự báo và giá trị thực tế.

**Ví dụ: Metric math expression**

Để bắt đầu với loại biểu đồ này, bạn có thể tạo một metric math expression như trong ví dụ sau.

```json
{
  "MetricDataQueries": [
    {
      "Expression": "TIME_SERIES(AVG(ABS(m1-m2)/m1))",
      "Id": "e1",
      "Period": 3600,
      "Label": "MeanAbsolutePercentageError",
      "ReturnData": true
    },
    {
      "Id": "m1",
      "Label": "ActualLoadValues",
      "MetricStat": {
        "Metric": {
          "Namespace": "AWS/EC2",
          "MetricName": "CPUUtilization",
          "Dimensions": [
            {
              "Name": "AutoScalingGroupName",
              "Value": "my-asg"
            }
          ]
        },
        "Period": 3600,
        "Stat": "Sum"
      },
      "ReturnData": false
    },
    {
      "Id": "m2",
      "Label": "ForecastedLoadValues",
      "MetricStat": {
        "Metric": {
          "Namespace": "AWS/AutoScaling",
          "MetricName": "PredictiveScalingLoadForecast",
          "Dimensions": [
            {
              "Name": "AutoScalingGroupName",
              "Value": "my-asg"
            },
            {
              "Name": "PolicyName",
              "Value": "my-predictive-scaling-policy"
            },
            {
              "Name": "PairIndex",
              "Value": "0"
            }
          ]
        },
        "Period": 3600,
        "Stat": "Average"
      },
      "ReturnData": false
    }
  ]
}
```

Thay vì một metric duy nhất, có một mảng các cấu trúc metric data query cho `MetricDataQueries`. Mỗi phần tử trong `MetricDataQueries` lấy một metric hoặc thực hiện một math expression. Phần tử đầu tiên, `e1`, là math expression. Expression được chỉ định đặt tham số `ReturnData` là `true`, cuối cùng tạo ra một time series duy nhất. Với mọi metric khác, giá trị `ReturnData` là `false`.

Trong ví dụ, expression được chỉ định dùng giá trị thực tế và giá trị dự báo làm input và trả về metric mới (MAPE). `m1` là CloudWatch metric chứa giá trị tải thực tế (giả định CPU utilization là load metric ban đầu được chỉ định cho policy tên `my-predictive-scaling-policy`). `m2` là CloudWatch metric chứa giá trị tải dự báo. Cú pháp toán học của metric MAPE như sau:

*Average of (abs ((Actual - Forecast)/(Actual)))*

**💡 Giải thích thêm**

| Id | Là gì | Stat | `ReturnData` |
|---|---|---|---|
| `m1` | Tải thực tế: `CPUUtilization` của group (namespace `AWS/EC2`) | Sum, period 3600 | `false` |
| `m2` | Tải dự báo: `PredictiveScalingLoadForecast` (dimension group + policy + `PairIndex` 0) | Average, period 3600 | `false` |
| `e1` | MAPE = `TIME_SERIES(AVG(ABS(m1-m2)/m1))` | period 3600 | `true` |

MAPE càng tăng → dự báo càng lệch so với thực tế.

### 2.1 Trực quan hóa metric độ chính xác và đặt alarm

**📘 Theo docs AWS**

Để trực quan hóa dữ liệu metric độ chính xác, chọn tab **Metrics** trên CloudWatch console. Bạn có thể vẽ biểu đồ dữ liệu từ đó. Để biết thêm, xem [Adding a math expression to a CloudWatch graph](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/using-metric-math.html#adding-metrics-expression-console) trong *Amazon CloudWatch User Guide*.

Bạn cũng có thể đặt alarm trên một metric bạn đang theo dõi từ phần **Metrics**. Khi đang ở tab **Graphed metrics**, chọn biểu tượng **Create alarm** dưới cột **Actions**. Biểu tượng **Create alarm** là một cái chuông nhỏ. Để biết thêm và các tùy chọn thông báo, xem [Creating a CloudWatch alarm based on a metric math expression](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/Create-alarm-on-metric-math-expression.html) và [Notifying users on alarm changes](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/Notify_Users_Alarm_Changes.html) trong *Amazon CloudWatch User Guide*.

Ngoài ra, bạn có thể dùng [GetMetricData](https://docs.aws.amazon.com/AmazonCloudWatch/latest/APIReference/API_GetMetricData.html) và [PutMetricAlarm](https://docs.aws.amazon.com/AmazonCloudWatch/latest/APIReference/API_PutMetricAlarm.html) để thực hiện phép tính bằng metric math và tạo alarm dựa trên output.

**💡 Giải thích thêm**

| Muốn | Console | API |
|---|---|---|
| Vẽ MAPE | Tab **Metrics** → thêm math expression | `GetMetricData` |
| Alarm trên MAPE | **Graphed metrics** → biểu tượng chuông **Create alarm** | `PutMetricAlarm` |

# Create a target tracking policy using high-resolution metrics for faster response

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Create a target tracking policy using high-resolution metrics for faster response**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/policy-creating-high-resolution-metrics.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *High-resolution metric*, *metric period*, *metric math*, hàm `FILL` và JSON giữ nguyên như trang gốc.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [08-06-01-00-as-scaling-target-tracking.md](08-06-01-00-as-scaling-target-tracking.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [AWS Region](#1-aws-region)
2. [Target tracking policy với high-resolution metric hoạt động thế nào](#2-target-tracking-policy-với-high-resolution-metric-hoạt-động-thế-nào)
3. [Ví dụ](#3-ví-dụ)
4. [Lưu ý](#4-lưu-ý)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Target tracking hỗ trợ high-resolution CloudWatch metric với data point cấp giây, được publish ở khoảng thời gian ngắn hơn một phút. Hãy cấu hình target tracking policy để theo dõi mức sử dụng qua high-resolution CloudWatch metric cho các ứng dụng có mẫu nhu cầu biến động, như API phục vụ client, dịch vụ live streaming, website thương mại điện tử, và xử lý dữ liệu theo yêu cầu. Để khớp capacity với nhu cầu chính xác hơn, target tracking dùng việc theo dõi chi tiết này để phát hiện và phản ứng nhanh hơn với nhu cầu và mức sử dụng EC2 instance đang thay đổi.

Để biết thêm về cách publish metric ở high resolution, xem [Publish custom metrics](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/publishingMetrics.html) trong *Amazon CloudWatch User Guide*. Để truy cập và publish EC2 metric, như CPU utilization ở high resolution, bạn có thể muốn dùng [CloudWatch agent](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/Install-CloudWatch-Agent.html).

---

## 1. AWS Region

**📘 Theo docs AWS**

Target tracking dùng high-resolution metric có ở mọi AWS Region trừ các Region AWS GovCloud (US).

---

## 2. Target tracking policy với high-resolution metric hoạt động thế nào

**📘 Theo docs AWS**

Bạn tạo target tracking policy bằng cách định nghĩa metric muốn theo dõi và target value muốn duy trì cho metric. Để scale theo high-resolution metric, chỉ định tên metric và đặt metric period mà target tracking dùng để quan sát metric này ở giá trị nhỏ hơn 60 giây. Hiện khoảng nhỏ nhất được hỗ trợ là 10 giây. Bạn có thể publish metric ở khoảng ngắn hơn mức này.

> **Lưu ý**
> Không hỗ trợ metric period lớn hơn 60.

Bạn có thể cấu hình target tracking trên một CloudWatch metric duy nhất, hoặc query nhiều CloudWatch metric và dùng math expression để tạo một time series duy nhất mới dựa trên các metric này. Cả hai cách đều cho phép bạn định nghĩa metric period.

**💡 Giải thích thêm**

| Metric period | Hỗ trợ? |
|---|---|
| < 10 giây | Không (10 giây là nhỏ nhất); metric vẫn có thể được publish dày hơn |
| 10 – < 60 giây | Có — đây là high-resolution |
| > 60 | Không |

---

## 3. Ví dụ

**📘 Theo docs AWS**

**Ví dụ 1**

Ví dụ sau tạo target tracking policy dựa trên một high-resolution CloudWatch metric. Metric được publish ở độ phân giải 10 giây. Bằng cách định nghĩa period, bạn có thể cho target tracking theo dõi metric này ở mức chi tiết 10 giây. Thay mỗi giá trị mẫu bằng thông tin của bạn.

```
$ cat ~/config.json
{
  "TargetValue": 100.0,
  "CustomizedMetricSpecification": {
      "MetricName": "MyHighResolutionMetric",
      "Namespace": "MyNamespace",
      "Dimensions": [
        {
          "Name": "MyOptionalDimensionName",
          "Value": "MyOptionalMetricDimensionValue"
        }
      ],
      "Statistic": "Average",
      "Unit": "None"
      "Period": "10                  
  }
}
```

**Ví dụ 2**

Bạn có thể dùng metric math expression để kết hợp nhiều metric thành một time series duy nhất để scale. Metric math đặc biệt hữu ích để chuyển metric hiện có thành giá trị trung bình trên mỗi instance. Việc chuyển đổi metric là thiết yếu vì target tracking giả định metric tỉ lệ nghịch với capacity của Auto Scaling group. Như vậy khi capacity tăng, metric nên giảm theo gần đúng cùng tỉ lệ.

Ví dụ, giả sử bạn có một metric thể hiện số pending job ứng dụng cần xử lý. Bạn có thể dùng metric math để chia số pending job cho running capacity của Auto Scaling group. Auto Scaling publish capacity metric ở mức chi tiết 1 phút, nên sẽ không có giá trị nào cho metric này ở các khoảng dưới một phút. Nếu bạn muốn dùng độ phân giải cao hơn để scale, điều này có thể dẫn tới lệch period giữa capacity và metric pending job. Để tránh lệch này, AWS khuyến nghị dùng FILL expression để lấp giá trị thiếu bằng số capacity ghi nhận ở timestamp phút trước.

Ví dụ sau dùng metric math để chia metric pending job cho capacity. Về period, cả hai metric được đặt 10 giây. Vì metric capacity được publish theo khoảng 1 phút, ví dụ dùng thao tác FILL trên metric capacity.

Để dùng metric math sửa đổi nhiều metric

```json
{
    "CustomizedMetricSpecification": {
        "Metrics": [
            {
                "Label": "Pending jobs to be processed",
                "Id": "m1",
                "MetricStat": {
                    "Metric": {
                        "MetricName": "MyPendingJobsMetric",
                        "Namespace": "Custom",
                    },
                    "Stat": "Sum"
                    "Period": 10
                },
                "ReturnData": false
            },
            {
                "Label": "Get the running instance capacity (matching the period to that of the m1)",
                "Id": "m2",
                "MetricStat": {
                    "Metric": {
                        "MetricName": "GroupInServiceInstances",
                        "Namespace": "AWS/AutoScaling",
                        "Dimensions": [
                            {
                                "Name": "AutoScalingGroupName",
                                "Value": "my-asg"
                            }
                        ]
                    },
                    "Stat": "Average"
                    "Period": 10
                },
                "ReturnData": false
            },
            {
                "Label": "Calculate the pending job per capacity (note the use of the FILL expression)",
                "Id": "e1",
                "Expression": "m1 / FILL(m2,REPEAT)",
                "ReturnData": true
            }
        ]
    },
    "TargetValue": 100
}
```

**💡 Giải thích thêm**

Ví dụ 2 theo từng phần:

| Id | Là gì | Period | `ReturnData` |
|---|---|---|---|
| `m1` | `MyPendingJobsMetric` (Sum) | 10 | `false` |
| `m2` | `GroupInServiceInstances` của group (Average), publish mỗi 1 phút | 10 | `false` |
| `e1` | `m1 / FILL(m2,REPEAT)` = pending job **trên mỗi instance** | | `true` (giá trị dùng để scale) |

`FILL(m2,REPEAT)` lấp các điểm 10 giây còn thiếu của `m2` bằng giá trị capacity của phút trước, nên `m1` và `m2` khớp period.

Ghi chú về chính trang gốc: JSON của cả hai ví dụ có lỗi cú pháp (thiếu dấu phẩy sau `"Unit": "None"` và sau `"Stat": ...`, dấu ngoặc kép không đóng ở `"Period": "10`, dấu phẩy thừa sau `"Namespace": "Custom"`). Bản dịch giữ nguyên như trang gốc; cần sửa trước khi dùng.

---

## 4. Lưu ý

**📘 Theo docs AWS**

Hãy cân nhắc những điều sau khi dùng target tracking và high-resolution metric.

- Để đảm bảo bạn không bị thiếu data point có thể dẫn tới kết quả automatic scaling không mong muốn, CloudWatch metric phải được publish ở độ phân giải bằng hoặc cao hơn period bạn chỉ định.
- Định nghĩa target value là giá trị metric trên-mỗi-instance-mỗi-phút mà bạn muốn duy trì cho Auto Scaling group. Đặt target value phù hợp là rất quan trọng nếu bạn dùng metric có giá trị có thể nhân lên theo period của metric. Ví dụ, mọi count-based metric như request count hay pending job dùng statistic SUM sẽ có giá trị metric khác nhau tùy period được chọn. Bạn vẫn nên giả định rằng mình đang đặt target theo trung bình mỗi phút.
- Dù không có phí bổ sung khi dùng Amazon EC2 Auto Scaling, bạn phải trả tiền cho các tài nguyên như Amazon EC2 instance, CloudWatch metric và CloudWatch alarm. Các high-resolution alarm được tạo trong ví dụ trên có giá khác với CloudWatch alarm tiêu chuẩn. Để biết thêm về giá CloudWatch, xem [Amazon CloudWatch Pricing](https://aws.amazon.com/cloudwatch/pricing/).
- Target tracking yêu cầu metric thể hiện mức sử dụng trung bình trên mỗi instance của EC2 instance. Để đạt điều này, bạn có thể dùng [metric math operations](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/using-metric-math.html) như một phần cấu hình target tracking policy. Chia metric cho running capacity của Auto Scaling group. Đảm bảo cùng một metric period được định nghĩa cho mỗi metric dùng để tạo một time series duy nhất. Nếu các metric này publish ở khoảng khác nhau, hãy dùng thao tác FILL trên metric có khoảng lớn hơn để lấp data point thiếu.

**💡 Giải thích thêm**

| Lưu ý | Ý chính |
|---|---|
| Độ phân giải publish | Phải ≥ độ mịn của period (publish 10 giây thì period ≥ 10 giây) |
| Target value | Luôn nghĩ theo **mỗi instance, mỗi phút**, kể cả khi period < 60 với metric SUM |
| Chi phí | High-resolution alarm có giá khác alarm tiêu chuẩn |
| Metric per-instance | Chia cho running capacity; cùng period; dùng FILL cho metric publish thưa hơn |

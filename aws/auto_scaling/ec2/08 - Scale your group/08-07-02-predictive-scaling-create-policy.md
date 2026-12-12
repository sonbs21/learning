# Create a predictive scaling policy for an Auto Scaling group

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Create a predictive scaling policy for an Auto Scaling group**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/predictive-scaling-create-policy.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *Load metric*, *scaling metric*, *capacity metric*, *target utilization*, tên thiết lập trên console, lệnh CLI và JSON giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [08-07-00-ec2-auto-scaling-predictive-scaling.md](08-07-00-ec2-auto-scaling-predictive-scaling.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Tạo predictive scaling policy (console)](#1-tạo-predictive-scaling-policy-console)
   - [1.1 Predefined metric](#11-predefined-metric)
   - [1.2 Custom metric](#12-custom-metric)
2. [Tạo predictive scaling policy (AWS CLI)](#2-tạo-predictive-scaling-policy-aws-cli)
   - [Ví dụ 1: Tạo dự báo nhưng không scale](#ví-dụ-1-tạo-dự-báo-nhưng-không-scale)
   - [Ví dụ 2: Dự báo và scale](#ví-dụ-2-dự-báo-và-scale)
   - [Ví dụ 3: Có thể scale cao hơn maximum capacity](#ví-dụ-3-có-thể-scale-cao-hơn-maximum-capacity)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Các quy trình sau giúp bạn tạo predictive scaling policy bằng AWS Management Console hoặc AWS CLI.

Nếu Auto Scaling group là group mới, nó phải cung cấp ít nhất 24 giờ dữ liệu trước khi Amazon EC2 Auto Scaling có thể tạo dự báo cho nó.

---

## 1. Tạo predictive scaling policy (console)

**📘 Theo docs AWS**

Nếu đây là lần đầu bạn tạo predictive scaling policy, AWS khuyến nghị dùng console để tạo nhiều predictive scaling policy ở chế độ *forecast only*. Việc này cho phép bạn thử tác động tiềm năng của các metric và target value khác nhau. Bạn có thể tạo nhiều predictive scaling policy cho mỗi Auto Scaling group, nhưng chỉ **một** trong các policy có thể được dùng để scale thực sự.

### 1.1 Predefined metric

**📘 Theo docs AWS**

Dùng quy trình sau để tạo predictive scaling policy bằng predefined metric (CPU, network I/O, hoặc Application Load Balancer request count per target). Cách dễ nhất để tạo predictive scaling policy là dùng predefined metric. Nếu bạn muốn dùng custom metric, xem [Tạo predictive scaling policy trên console (custom metric)](#12-custom-metric).

**Để tạo predictive scaling policy**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/), và chọn **Auto Scaling Groups** ở navigation pane.
2. Chọn check box cạnh Auto Scaling group.

   Một split pane mở ra ở cuối trang.
3. Trên tab **Automatic scaling**, trong **Scaling policies**, chọn **Create predictive scaling policy**.
4. Nhập tên cho policy.
5. Bật **Scale based on forecast** để cho Amazon EC2 Auto Scaling quyền bắt đầu scale ngay.

   Để giữ policy ở chế độ *forecast only*, để **Scale based on forecast** tắt.
6. Ở **Metrics**, chọn metric từ danh sách tùy chọn. Các tùy chọn gồm **CPU**, **Network In**, **Network Out**, **Application Load Balancer request count**, và **Custom metric pair**.

   Nếu bạn chọn **Application Load Balancer request count per target**, chọn một target group ở **Target group**. **Application Load Balancer request count per target** chỉ được hỗ trợ nếu bạn đã attach một Application Load Balancer target group vào Auto Scaling group.

   Nếu bạn chọn **Custom metric pair**, chọn từng metric từ danh sách thả xuống cho **Load metric** và **Scaling metric**.
7. Ở **Target utilization**, nhập target value mà Amazon EC2 Auto Scaling nên duy trì. Amazon EC2 Auto Scaling scale out capacity cho tới khi mức sử dụng trung bình bằng target utilization, hoặc cho tới khi đạt số instance tối đa bạn đã chỉ định.

   | Nếu scaling metric là... | Thì target utilization thể hiện... |
   |---|---|
   | CPU | Phần trăm CPU mà mỗi instance lý tưởng nên dùng. |
   | Network In | Số byte trung bình mỗi phút mà mỗi instance lý tưởng nên nhận. |
   | Network Out | Số byte trung bình mỗi phút mà mỗi instance lý tưởng nên gửi ra. |
   | Application Load Balancer request count per target | Số request trung bình mỗi phút mà mỗi instance lý tưởng nên nhận. |
8. (Tùy chọn) Ở **Pre-launch instances**, chọn bạn muốn instance được launch sớm bao lâu trước khi dự báo cho thấy tải tăng.
9. (Tùy chọn) Ở **Max capacity behavior**, chọn có cho Amazon EC2 Auto Scaling scale out cao hơn maximum capacity của group khi capacity dự đoán vượt maximum đã định nghĩa hay không. Bật thiết lập này cho phép scale out xảy ra trong các giai đoạn traffic được dự báo ở mức cao nhất.
10. (Tùy chọn) Ở **Buffer maximum capacity above the forecasted capacity**, chọn lượng capacity bổ sung dùng khi capacity dự đoán gần hoặc vượt maximum capacity. Giá trị được chỉ định dưới dạng phần trăm so với capacity dự đoán. Ví dụ, nếu buffer là 10, nghĩa là buffer 10%. Do đó, nếu capacity dự đoán là 50 và maximum capacity là 40, maximum capacity hiệu lực là 55.

    Nếu đặt là 0, Amazon EC2 Auto Scaling có thể scale capacity cao hơn maximum capacity để bằng nhưng không vượt capacity dự đoán.
11. Chọn **Create predictive scaling policy**.

**💡 Giải thích thêm**

| Thiết lập | Ý nghĩa |
|---|---|
| **Scale based on forecast** | Tắt = *forecast only*; bật = scale thật |
| **Metrics** | CPU, Network In/Out, ALB request count (cần target group đã attach), hoặc **Custom metric pair** (Load + Scaling metric) |
| **Target utilization** | Mức trung bình **mỗi instance** cần giữ (bảng ở bước 7) |
| **Pre-launch instances** | Launch sớm bao lâu trước tải dự báo |
| **Max capacity behavior** | Cho phép vượt max khi dự báo vượt max |
| **Buffer maximum capacity…** | % thêm so với capacity dự đoán: dự đoán 50, buffer 10% → max hiệu lực 55 (dù max đặt 40); buffer 0 → tối đa bằng dự đoán (50) |

### 1.2 Custom metric

**📘 Theo docs AWS**

Dùng quy trình sau để tạo predictive scaling policy bằng custom metric. Custom metric có thể gồm các metric khác do CloudWatch cung cấp hoặc metric bạn publish lên CloudWatch. Để dùng CPU, network I/O, hoặc Application Load Balancer request count per target, xem [Tạo predictive scaling policy trên console (predefined metric)](#11-predefined-metric).

Để tạo predictive scaling policy dùng custom metric, bạn phải làm như sau:

- Bạn phải cung cấp các raw query cho phép Amazon EC2 Auto Scaling tương tác với metric trong CloudWatch. Để biết thêm, xem [Advanced predictive scaling policy using custom metrics](08-07-05-00-predictive-scaling-customized-metric-specification.md). Để chắc chắn Amazon EC2 Auto Scaling có thể lấy dữ liệu metric từ CloudWatch, hãy xác nhận mỗi query đều trả về data point. Xác nhận bằng CloudWatch console hoặc CloudWatch API operation [GetMetricData](https://docs.aws.amazon.com/AmazonCloudWatch/latest/APIReference/API_GetMetricData.html).

  > **Lưu ý**
  > AWS cung cấp các JSON payload mẫu trong JSON editor trên Amazon EC2 Auto Scaling console. Các ví dụ này cho bạn tham chiếu về các cặp key-value cần thiết để thêm các CloudWatch metric khác do AWS cung cấp hoặc metric bạn đã publish lên CloudWatch trước đó. Bạn có thể dùng chúng làm điểm bắt đầu, rồi tùy chỉnh theo nhu cầu.
- Nếu bạn dùng bất kỳ metric math nào, bạn phải tự xây dựng JSON cho khớp với kịch bản riêng. Để biết thêm, xem [Use metric math expressions](08-07-05-01-01-using-math-expression-examples.md). Trước khi dùng metric math trong policy, hãy xác nhận các metric query dựa trên metric math expression là hợp lệ và trả về một time series duy nhất. Xác nhận bằng CloudWatch console hoặc CloudWatch API operation [GetMetricData](https://docs.aws.amazon.com/AmazonCloudWatch/latest/APIReference/API_GetMetricData.html).

Nếu bạn mắc lỗi trong query do cung cấp dữ liệu sai, như sai tên Auto Scaling group, dự báo sẽ không có dữ liệu nào. Để khắc phục sự cố custom metric, xem [Considerations for custom metrics in a predictive scaling policy](08-07-05-02-custom-metrics-troubleshooting.md).

**Để tạo predictive scaling policy**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/), và chọn **Auto Scaling Groups** ở navigation pane.
2. Chọn check box cạnh Auto Scaling group.

   Một split pane mở ra ở cuối trang.
3. Trên tab **Automatic scaling**, trong **Scaling policies**, chọn **Create predictive scaling policy**.
4. Nhập tên cho policy.
5. Bật **Scale based on forecast** để cho Amazon EC2 Auto Scaling quyền bắt đầu scale ngay.

   Để giữ policy ở chế độ *forecast only*, để **Scale based on forecast** tắt.
6. Ở **Metrics**, chọn **Custom metric pair**.
   1. Ở **Load metric**, chọn **Custom CloudWatch metric** để dùng custom metric. Xây dựng JSON payload chứa định nghĩa load metric cho policy và dán vào ô JSON editor, thay thế nội dung đang có trong ô.
   2. Ở **Scaling metric**, chọn **Custom CloudWatch metric** để dùng custom metric. Xây dựng JSON payload chứa định nghĩa scaling metric cho policy và dán vào ô JSON editor, thay thế nội dung đang có trong ô.
   3. (Tùy chọn) Để thêm custom capacity metric, chọn check box **Add custom capacity metric**. Xây dựng JSON payload chứa định nghĩa capacity metric cho policy và dán vào ô JSON editor, thay thế nội dung đang có trong ô.

      Bạn chỉ cần bật tùy chọn này để tạo time series mới cho capacity nếu dữ liệu capacity metric trải trên nhiều Auto Scaling group. Trong trường hợp này, bạn phải dùng metric math để tổng hợp dữ liệu thành một time series duy nhất.
7. Ở **Target utilization**, nhập target value mà Amazon EC2 Auto Scaling nên duy trì. Amazon EC2 Auto Scaling scale out capacity cho tới khi mức sử dụng trung bình bằng target utilization, hoặc cho tới khi đạt số instance tối đa bạn đã chỉ định.
8. (Tùy chọn) Ở **Pre-launch instances**, chọn bạn muốn instance được launch sớm bao lâu trước khi dự báo cho thấy tải tăng.
9. (Tùy chọn) Ở **Max capacity behavior**, chọn có cho Amazon EC2 Auto Scaling scale out cao hơn maximum capacity của group khi capacity dự đoán vượt maximum đã định nghĩa hay không. Bật thiết lập này cho phép scale out xảy ra trong các giai đoạn traffic được dự báo ở mức cao nhất.
10. (Tùy chọn) Ở **Buffer maximum capacity above the forecasted capacity**, chọn lượng capacity bổ sung dùng khi capacity dự đoán gần hoặc vượt maximum capacity. Giá trị được chỉ định dưới dạng phần trăm so với capacity dự đoán. Ví dụ, nếu buffer là 10, nghĩa là buffer 10%. Do đó, nếu capacity dự đoán là 50 và maximum capacity là 40, maximum capacity hiệu lực là 55.

    Nếu đặt là 0, Amazon EC2 Auto Scaling có thể scale capacity cao hơn maximum capacity để bằng nhưng không vượt capacity dự đoán.
11. Chọn **Create predictive scaling policy**.

**💡 Giải thích thêm**

Khác với 1.1 chỉ ở bước 6, nơi bạn dán JSON cho từng metric:

| Metric | Bắt buộc? |
|---|---|
| **Load metric** | Có |
| **Scaling metric** | Có |
| **Add custom capacity metric** | Chỉ khi dữ liệu capacity trải trên nhiều Auto Scaling group (gộp bằng metric math) |

Trước khi dùng: kiểm tra mỗi query trả về data point (metric math thì phải ra một time series) bằng console hoặc `GetMetricData`. Query sai (ví dụ sai tên group) → dự báo trống.

---

## 2. Tạo predictive scaling policy (AWS CLI)

**📘 Theo docs AWS**

Dùng AWS CLI như sau để cấu hình predictive scaling policy cho Auto Scaling group. Thay mỗi giá trị mẫu bằng thông tin của bạn.

Để biết thêm về các CloudWatch metric bạn có thể chỉ định, xem [PredictiveScalingMetricSpecification](https://docs.aws.amazon.com/autoscaling/ec2/APIReference/API_PredictiveScalingMetricSpecification.html) trong *Amazon EC2 Auto Scaling API Reference*.

### Ví dụ 1: Tạo dự báo nhưng không scale

**📘 Theo docs AWS**

Policy mẫu sau cho thấy một cấu hình policy hoàn chỉnh dùng metric CPU utilization cho predictive scaling với target utilization `40`. Chế độ `ForecastOnly` được dùng mặc định, trừ khi bạn chỉ định rõ chế độ nào. Lưu cấu hình này vào file tên `config.json`.

```json
{
    "MetricSpecifications": [
        {
            "TargetValue": 40,
            "PredefinedMetricPairSpecification": {
                "PredefinedMetricType": "ASGCPUUtilization"
            }
        }
    ]
}
```

Để tạo policy từ command line, chạy lệnh [put-scaling-policy](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/put-scaling-policy.html) với file cấu hình được chỉ định, như ví dụ sau.

```bash
aws autoscaling put-scaling-policy --policy-name cpu40-predictive-scaling-policy \
  --auto-scaling-group-name my-asg --policy-type PredictiveScaling \
  --predictive-scaling-configuration file://config.json
```

Nếu thành công, lệnh này trả về Amazon Resource Name (ARN) của policy.

```json
{
  "PolicyARN": "arn:aws:autoscaling:region:account-id:scalingPolicy:2f4f5048-d8a8-4d14-b13a-d1905620f345:autoScalingGroupName/my-asg:policyName/cpu40-predictive-scaling-policy",
  "Alarms": []
}
```

### Ví dụ 2: Dự báo và scale

**📘 Theo docs AWS**

Với policy cho phép Amazon EC2 Auto Scaling dự báo và scale, thêm thuộc tính `Mode` với giá trị `ForecastAndScale`. Ví dụ sau cho thấy một cấu hình policy dùng metric Application Load Balancer request count. Target utilization là `1000`, và predictive scaling được đặt ở chế độ `ForecastAndScale`.

```json
{
    "MetricSpecifications": [
        {
            "TargetValue": 1000,
            "PredefinedMetricPairSpecification": {
                "PredefinedMetricType": "ALBRequestCount",
                "ResourceLabel": "app/my-alb/778d41231b141a0f/targetgroup/my-alb-target-group/943f017f100becff"
            }
        }
    ],
    "Mode": "ForecastAndScale"
}
```

Để tạo policy này, chạy lệnh [put-scaling-policy](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/put-scaling-policy.html) với file cấu hình được chỉ định, như ví dụ sau.

```bash
aws autoscaling put-scaling-policy --policy-name alb1000-predictive-scaling-policy \
  --auto-scaling-group-name my-asg --policy-type PredictiveScaling \
  --predictive-scaling-configuration file://config.json
```

Nếu thành công, lệnh này trả về Amazon Resource Name (ARN) của policy.

```json
{
  "PolicyARN": "arn:aws:autoscaling:region:account-id:scalingPolicy:19556d63-7914-4997-8c81-d27ca5241386:autoScalingGroupName/my-asg:policyName/alb1000-predictive-scaling-policy",
  "Alarms": []
}
```

### Ví dụ 3: Có thể scale cao hơn maximum capacity

**📘 Theo docs AWS**

Ví dụ sau cho thấy cách tạo policy có thể scale cao hơn giới hạn maximum size của group khi bạn cần nó xử lý tải cao hơn bình thường. Mặc định, Amazon EC2 Auto Scaling không scale EC2 capacity cao hơn maximum capacity đã định nghĩa. Tuy nhiên, có thể hữu ích nếu cho nó scale cao hơn với capacity nhiều hơn một chút để tránh vấn đề hiệu năng hoặc tính khả dụng.

Để chừa chỗ cho Amazon EC2 Auto Scaling cấp phát thêm capacity khi capacity được dự đoán ở mức hoặc rất gần maximum size của group, chỉ định các thuộc tính `MaxCapacityBreachBehavior` và `MaxCapacityBuffer`, như ví dụ sau. Bạn phải chỉ định `MaxCapacityBreachBehavior` với giá trị `IncreaseMaxCapacity`. Số instance tối đa group có thể có phụ thuộc vào giá trị `MaxCapacityBuffer`.

```json
{
    "MetricSpecifications": [
        {
            "TargetValue": 70,
            "PredefinedMetricPairSpecification": {
                "PredefinedMetricType": "ASGCPUUtilization"
            }
        }
    ],
    "MaxCapacityBreachBehavior": "IncreaseMaxCapacity",
    "MaxCapacityBuffer": 10
}
```

Trong ví dụ này, policy được cấu hình dùng buffer 10% (`"MaxCapacityBuffer": 10`), nên nếu capacity dự đoán là 50 và maximum capacity là 40, thì maximum capacity hiệu lực là 55. Một policy có thể scale capacity cao hơn maximum capacity để bằng nhưng không vượt capacity dự đoán sẽ có buffer 0 (`"MaxCapacityBuffer": 0`).

Để tạo policy này, chạy lệnh [put-scaling-policy](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/put-scaling-policy.html) với file cấu hình được chỉ định, như ví dụ sau.

```bash
aws autoscaling put-scaling-policy --policy-name cpu70-predictive-scaling-policy \
  --auto-scaling-group-name my-asg --policy-type PredictiveScaling \
  --predictive-scaling-configuration file://config.json
```

Nếu thành công, lệnh này trả về Amazon Resource Name (ARN) của policy.

```json
{
  "PolicyARN": "arn:aws:autoscaling:region:account-id:scalingPolicy:d02ef525-8651-4314-bf14-888331ebd04f:autoScalingGroupName/my-asg:policyName/cpu70-predictive-scaling-policy",
  "Alarms": []
}
```

**💡 Giải thích thêm**

| Ví dụ | Metric (`PredefinedMetricPairSpecification`) | Target | Thuộc tính thêm | Kết quả |
|---|---|---|---|---|
| 1 | `ASGCPUUtilization` | 40 | — | `ForecastOnly` (mặc định) |
| 2 | `ALBRequestCount` + `ResourceLabel` | 1000 | `"Mode": "ForecastAndScale"` | Dự báo và scale |
| 3 | `ASGCPUUtilization` | 70 | `MaxCapacityBreachBehavior: IncreaseMaxCapacity`, `MaxCapacityBuffer: 10` | Có thể vượt max (dự đoán 50 → max hiệu lực 55) |

Mọi ví dụ đều dùng `--policy-type PredictiveScaling` và `--predictive-scaling-configuration`; output có `"Alarms": []` (predictive scaling không tạo alarm).

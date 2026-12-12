# Use metric math expressions

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Use metric math expressions**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/using-math-expression-examples.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *Metric math*, *search expression*, *blue/green deployment*, tên trường JSON, lệnh CLI và JSON giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [08-07-05-01-00-construct-json-custom-metrics.md](08-07-05-01-00-construct-json-custom-metrics.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Hiểu metric math](#1-hiểu-metric-math)
2. [Ví dụ policy kết hợp metric bằng metric math (AWS CLI)](#2-ví-dụ-policy-kết-hợp-metric-bằng-metric-math-aws-cli)
3. [Ví dụ policy dùng trong kịch bản blue/green deployment (AWS CLI)](#3-ví-dụ-policy-dùng-trong-kịch-bản-bluegreen-deployment-aws-cli)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Phần sau cung cấp thông tin và ví dụ về predictive scaling policy cho thấy cách bạn có thể dùng metric math trong policy.

---

## 1. Hiểu metric math

**📘 Theo docs AWS**

Nếu tất cả những gì bạn muốn là tổng hợp dữ liệu metric hiện có, CloudWatch metric math giúp bạn tiết kiệm công sức và chi phí publish thêm một metric lên CloudWatch. Bạn có thể dùng bất kỳ metric nào AWS cung cấp, và cũng có thể dùng metric bạn định nghĩa như một phần của ứng dụng. Ví dụ, bạn có thể muốn tính Amazon SQS queue backlog trên mỗi instance. Bạn có thể làm việc này bằng cách lấy số message xấp xỉ có sẵn để lấy ra khỏi queue và chia số đó cho running capacity của Auto Scaling group.

Để biết thêm, xem [Using metric math](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/using-metric-math.html) trong *Amazon CloudWatch User Guide*.

Nếu bạn chọn dùng metric math expression trong predictive scaling policy, hãy cân nhắc các điểm sau:

- Các phép metric math dùng data point của tổ hợp duy nhất gồm metric name, namespace và các cặp key/value dimension của metric.
- Bạn có thể dùng bất kỳ toán tử số học nào (+ - * / ^), hàm thống kê (như AVG hoặc SUM), hoặc hàm khác mà CloudWatch hỗ trợ.
- Bạn có thể dùng cả metric lẫn kết quả của các math expression khác trong công thức của math expression.
- Metric math expression có thể gồm các phép tổng hợp khác nhau. Tuy nhiên, best practice là kết quả tổng hợp cuối cùng dùng `Average` cho scaling metric và `Sum` cho load metric.
- Mọi expression dùng trong metric specification cuối cùng phải trả về một time series duy nhất.

Để dùng metric math, làm như sau:

- Chọn một hoặc nhiều CloudWatch metric. Sau đó, tạo expression. Để biết thêm, xem [Using metric math](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/using-metric-math.html) trong *Amazon CloudWatch User Guide*.
- Xác minh metric math expression hợp lệ bằng CloudWatch console hoặc CloudWatch API [GetMetricData](https://docs.aws.amazon.com/AmazonCloudWatch/latest/APIReference/API_GetMetricData.html).

**💡 Giải thích thêm**

| Quy tắc | Ý chính |
|---|---|
| Kết quả cuối | Một time series duy nhất |
| Tổng hợp cuối cùng | Scaling metric → `Average`; load metric → `Sum` |
| Kiểm tra | CloudWatch console hoặc `GetMetricData` |

---

## 2. Ví dụ policy kết hợp metric bằng metric math (AWS CLI)

**📘 Theo docs AWS**

Đôi khi, thay vì chỉ định metric trực tiếp, bạn có thể cần xử lý dữ liệu của nó theo cách nào đó trước. Ví dụ, bạn có thể có một ứng dụng lấy việc từ một Amazon SQS queue, và bạn có thể muốn dùng số item trong queue làm tiêu chí cho predictive scaling. Số message trong queue không tự nó quyết định số instance bạn cần. Do đó, cần làm thêm để tạo một metric có thể dùng để tính backlog trên mỗi instance. Để biết thêm, xem [Scaling policy based on Amazon SQS](08-06-04-00-as-using-sqs-queue.md).

Sau đây là một predictive scaling policy mẫu cho kịch bản này. Nó chỉ định scaling metric và load metric dựa trên Amazon SQS metric `ApproximateNumberOfMessagesVisible`, là số message có sẵn để lấy ra khỏi queue. Nó cũng dùng Amazon EC2 Auto Scaling metric `GroupInServiceInstances` và một math expression để tính backlog trên mỗi instance cho scaling metric.

```json
aws autoscaling put-scaling-policy --policy-name my-sqs-custom-metrics-policy \
  --auto-scaling-group-name my-asg --policy-type PredictiveScaling \
  --predictive-scaling-configuration file://config.json
{
  "MetricSpecifications": [
    {
      "TargetValue": 100,
      "CustomizedScalingMetricSpecification": {
        "MetricDataQueries": [
          {
            "Label": "Get the queue size (the number of messages waiting to be processed)",
            "Id": "queue_size",
            "MetricStat": {
              "Metric": {
                "MetricName": "ApproximateNumberOfMessagesVisible",
                "Namespace": "AWS/SQS",
                "Dimensions": [
                  {
                    "Name": "QueueName",
                    "Value": "my-queue"
                  }
                ]
              },
              "Stat": "Sum"
            },
            "ReturnData": false
          },
          {
            "Label": "Get the group size (the number of running instances)",
            "Id": "running_capacity",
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
              "Stat": "Sum"
            },
            "ReturnData": false
          },
          {
            "Label": "Calculate the backlog per instance",
            "Id": "scaling_metric",
            "Expression": "queue_size / running_capacity",
            "ReturnData": true
          }
        ]
      },
      "CustomizedLoadMetricSpecification": {
        "MetricDataQueries": [
          {
            "Id": "load_metric",
            "MetricStat": {
              "Metric": {
                "MetricName": "ApproximateNumberOfMessagesVisible",
                "Namespace": "AWS/SQS",
                "Dimensions": [
                  {
                    "Name": "QueueName",
                    "Value": "my-queue"
                  }
                ],
              },
              "Stat": "Sum"
            },
            "ReturnData": true
          }
        ]
      }
    }
  ]
}
```

Ví dụ trả về ARN của policy.

```json
{
  "PolicyARN": "arn:aws:autoscaling:region:account-id:scalingPolicy:2f4f5048-d8a8-4d14-b13a-d1905620f345:autoScalingGroupName/my-asg:policyName/my-sqs-custom-metrics-policy",
  "Alarms": []
}
```

**💡 Giải thích thêm**

| Phần | Id | Nội dung | `ReturnData` |
|---|---|---|---|
| Scaling metric | `queue_size` | `ApproximateNumberOfMessagesVisible` (Sum) | `false` |
| Scaling metric | `running_capacity` | `GroupInServiceInstances` (Sum) | `false` |
| Scaling metric | `scaling_metric` | `queue_size / running_capacity` = backlog mỗi instance | `true` |
| Load metric | `load_metric` | `ApproximateNumberOfMessagesVisible` (Sum) = tổng message của cả queue | `true` |

Ghi chú về chính trang gốc: khối mẫu gộp lệnh CLI và nội dung `config.json` vào cùng một khối đánh dấu `json`; trong `load_metric` có dấu phẩy thừa sau `]` của `Dimensions`. Bản dịch giữ nguyên như trang gốc.

---

## 3. Ví dụ policy dùng trong kịch bản blue/green deployment (AWS CLI)

**📘 Theo docs AWS**

Một search expression cung cấp tùy chọn nâng cao, trong đó bạn có thể query một metric từ nhiều Auto Scaling group và thực hiện math expression trên chúng. Điều này đặc biệt hữu ích cho blue/green deployment.

> **Lưu ý**
> *Blue/green deployment* là một phương pháp deploy trong đó bạn tạo hai Auto Scaling group riêng biệt nhưng giống hệt nhau. Chỉ một trong các group nhận production traffic. Traffic người dùng ban đầu được hướng tới Auto Scaling group trước đó ("blue"), trong khi một group mới ("green") được dùng để kiểm thử và đánh giá phiên bản mới của ứng dụng hoặc dịch vụ. Traffic người dùng được chuyển sang Auto Scaling group green sau khi deployment mới được kiểm thử và chấp nhận. Sau đó bạn có thể xóa group blue khi deployment thành công.

Khi Auto Scaling group mới được tạo như một phần của blue/green deployment, lịch sử metric của mỗi group có thể được tự động đưa vào predictive scaling policy mà bạn không phải thay đổi metric specification. Để biết thêm, xem [Using EC2 Auto Scaling predictive scaling policies with Blue/Green deployments](https://aws.amazon.com/blogs/compute/retaining-metrics-across-blue-green-deployment-for-predictive-scaling/) trên AWS Compute Blog.

Policy mẫu sau cho thấy cách làm việc này. Trong ví dụ này, policy dùng metric `CPUUtilization` do Amazon EC2 phát ra. Nó dùng Amazon EC2 Auto Scaling metric `GroupInServiceInstances` và một math expression để tính giá trị scaling metric trên mỗi instance. Nó cũng chỉ định một capacity metric specification để lấy metric `GroupInServiceInstances`.

Search expression tìm `CPUUtilization` của các instance trong nhiều Auto Scaling group dựa trên tiêu chí tìm kiếm chỉ định. Nếu sau này bạn tạo một Auto Scaling group mới khớp cùng tiêu chí tìm kiếm, `CPUUtilization` của các instance trong Auto Scaling group mới được tự động đưa vào.

```json
aws autoscaling put-scaling-policy --policy-name my-blue-green-predictive-scaling-policy \
  --auto-scaling-group-name my-asg --policy-type PredictiveScaling \
  --predictive-scaling-configuration file://config.json
{
  "MetricSpecifications": [
    {
      "TargetValue": 25,
      "CustomizedScalingMetricSpecification": {
        "MetricDataQueries": [
          {
            "Id": "load_sum",
            "Expression": "SUM(SEARCH('{AWS/EC2,AutoScalingGroupName} MetricName=\"CPUUtilization\" ASG-myapp', 'Sum', 300))",
            "ReturnData": false
          },
          {
            "Id": "capacity_sum",
            "Expression": "SUM(SEARCH('{AWS/AutoScaling,AutoScalingGroupName} MetricName=\"GroupInServiceInstances\" ASG-myapp', 'Average', 300))",
            "ReturnData": false
          },
          {
            "Id": "weighted_average",
            "Expression": "load_sum / capacity_sum",
            "ReturnData": true
          }
        ]
      },
      "CustomizedLoadMetricSpecification": {
        "MetricDataQueries": [
          {
            "Id": "load_sum",
            "Expression": "SUM(SEARCH('{AWS/EC2,AutoScalingGroupName} MetricName=\"CPUUtilization\" ASG-myapp', 'Sum', 3600))"
          }
        ]
      },
      "CustomizedCapacityMetricSpecification": {
        "MetricDataQueries": [
          {
            "Id": "capacity_sum",
            "Expression": "SUM(SEARCH('{AWS/AutoScaling,AutoScalingGroupName} MetricName=\"GroupInServiceInstances\" ASG-myapp', 'Average', 300))"
          }
        ]
      }
    }
  ]
}
```

Ví dụ trả về ARN của policy.

```json
{
  "PolicyARN": "arn:aws:autoscaling:region:account-id:scalingPolicy:2f4f5048-d8a8-4d14-b13a-d1905620f345:autoScalingGroupName/my-asg:policyName/my-blue-green-predictive-scaling-policy",
  "Alarms": []
}
```

**💡 Giải thích thêm**

| Specification | Id | Expression | Ý nghĩa |
|---|---|---|---|
| Scaling | `load_sum` | `SUM(SEARCH(... CPUUtilization ASG-myapp, 'Sum', 300))` | Tổng CPU của mọi group khớp `ASG-myapp` |
| Scaling | `capacity_sum` | `SUM(SEARCH(... GroupInServiceInstances ASG-myapp, 'Average', 300))` | Tổng số instance InService của các group đó |
| Scaling | `weighted_average` | `load_sum / capacity_sum` | CPU trung bình mỗi instance (`ReturnData: true`) |
| Load | `load_sum` | Như trên nhưng period 3600 | Tổng tải theo giờ |
| Capacity | `capacity_sum` | Như trên | Capacity gộp qua nhiều group |

Vì dùng `SEARCH` theo tiêu chí `ASG-myapp`, group "green" mới tạo khớp tiêu chí sẽ tự được gộp vào, nên không phải sửa policy và không mất lịch sử metric.

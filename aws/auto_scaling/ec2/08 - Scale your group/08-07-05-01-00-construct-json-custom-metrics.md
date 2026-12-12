# Constructing the JSON for custom metrics

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Constructing the JSON for custom metrics**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/construct-json-custom-metrics.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên trường JSON (`CustomizedScalingMetricSpecification`…), lệnh CLI và JSON giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [08-07-05-00-predictive-scaling-customized-metric-specification.md](08-07-05-00-predictive-scaling-customized-metric-specification.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Ví dụ predictive scaling policy với custom load metric và scaling metric (AWS CLI)](#1-ví-dụ-predictive-scaling-policy-với-custom-load-metric-và-scaling-metric-aws-cli)
2. [Trang con](#2-trang-con)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Phần sau chứa các ví dụ về cách cấu hình predictive scaling để query dữ liệu từ CloudWatch. Có hai cách khác nhau để cấu hình tùy chọn này, và cách bạn chọn ảnh hưởng tới định dạng bạn dùng để xây dựng JSON cho predictive scaling policy. Khi bạn dùng metric math, định dạng JSON còn thay đổi thêm tùy theo phép metric math được thực hiện.

1. Để tạo policy lấy dữ liệu trực tiếp từ các CloudWatch metric khác do AWS cung cấp hoặc metric bạn publish lên CloudWatch, xem [Ví dụ predictive scaling policy với custom load metric và scaling metric (AWS CLI)](#1-ví-dụ-predictive-scaling-policy-với-custom-load-metric-và-scaling-metric-aws-cli).
2. Để tạo policy có thể query nhiều CloudWatch metric và dùng math expression để tạo time series mới dựa trên các metric này, xem [Use metric math expressions](08-07-05-01-01-using-math-expression-examples.md).

**💡 Giải thích thêm**

| Cách | Khi nào | Ở đâu |
|---|---|---|
| Metric trực tiếp | Dùng nguyên một metric có sẵn hoặc tự publish | Mục 1 trang này |
| Metric math | Kết hợp nhiều metric thành time series mới | Trang con 08-07-05-01-01 |

---

## 1. Ví dụ predictive scaling policy với custom load metric và scaling metric (AWS CLI)

**📘 Theo docs AWS**

Để tạo predictive scaling policy với custom load metric và scaling metric bằng AWS CLI, lưu đối số cho `--predictive-scaling-configuration` trong một file JSON tên `config.json`.

Bạn bắt đầu thêm custom metric bằng cách thay các giá trị có thể thay thế trong ví dụ sau bằng giá trị metric của bạn và target utilization của bạn.

```json
{
  "MetricSpecifications": [
    {
      "TargetValue": 50,
      "CustomizedScalingMetricSpecification": {
        "MetricDataQueries": [
          {
            "Id": "scaling_metric",
            "MetricStat": {
              "Metric": {
                "MetricName": "MyUtilizationMetric",
                "Namespace": "MyNameSpace",
                "Dimensions": [
                  {
                    "Name": "MyOptionalMetricDimensionName",
                    "Value": "MyOptionalMetricDimensionValue"
                  }
                ]
              },
              "Stat": "Average"
            }
          }
        ]
      },
      "CustomizedLoadMetricSpecification": {
        "MetricDataQueries": [
          {
            "Id": "load_metric",
            "MetricStat": {
              "Metric": {
                "MetricName": "MyLoadMetric",
                "Namespace": "MyNameSpace",
                "Dimensions": [
                  {
                    "Name": "MyOptionalMetricDimensionName",
                    "Value": "MyOptionalMetricDimensionValue"
                  }
                ]
              },
              "Stat": "Sum"
            }
          }
        ]
      }
    }
  ]
}
```

Để biết thêm, xem [MetricDataQuery](https://docs.aws.amazon.com/autoscaling/ec2/APIReference/API_MetricDataQuery.html) trong *Amazon EC2 Auto Scaling API Reference*.

> **Lưu ý**
> Sau đây là một số tài nguyên bổ sung có thể giúp bạn tìm metric name, namespace, dimension và statistic của CloudWatch metric:
> - Để biết các metric có sẵn của dịch vụ AWS, xem [AWS services that publish CloudWatch metrics](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/aws-services-cloudwatch-metrics.html) trong *Amazon CloudWatch User Guide*.
> - Để lấy chính xác metric name, namespace và dimension (nếu có) của một CloudWatch metric bằng AWS CLI, xem [list-metrics](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/cloudwatch/list-metrics.html).

Để tạo policy này, chạy lệnh [put-scaling-policy](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/put-scaling-policy.html) với file JSON làm input, như ví dụ sau.

```bash
aws autoscaling put-scaling-policy --policy-name my-predictive-scaling-policy \
  --auto-scaling-group-name my-asg --policy-type PredictiveScaling \
  --predictive-scaling-configuration file://config.json
```

Nếu thành công, lệnh này trả về Amazon Resource Name (ARN) của policy.

```json
{
  "PolicyARN": "arn:aws:autoscaling:region:account-id:scalingPolicy:2f4f5048-d8a8-4d14-b13a-d1905620f345:autoScalingGroupName/my-asg:policyName/my-predictive-scaling-policy",
  "Alarms": []
}
```

**💡 Giải thích thêm**

Cấu trúc `config.json`:

```
MetricSpecifications[]
  TargetValue: 50
  CustomizedScalingMetricSpecification.MetricDataQueries[]  → MyUtilizationMetric, Stat "Average"
  CustomizedLoadMetricSpecification.MetricDataQueries[]     → MyLoadMetric,        Stat "Sum"
```

Scaling metric dùng **Average** (mỗi instance), load metric dùng **Sum** (cả group).

---

## 2. Trang con

- [08-07-05-01-01 — Use metric math expressions](08-07-05-01-01-using-math-expression-examples.md)

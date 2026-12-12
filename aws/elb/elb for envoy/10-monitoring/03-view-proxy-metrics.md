# Xem metric của proxy

> Nguồn: [View proxy metrics](https://docs.aws.amazon.com/elasticloadbalancing/latest/elbproxy/monitoring-view-metrics.html)

Xem metric của proxy bằng Console hoặc AWS CLI.

## Console

Tab **Monitoring** ở trang chi tiết proxy hiển thị đồ thị metric. Cũng có thể xem cùng metric này trong CloudWatch console.

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
2. Trong thanh điều hướng, chọn **Proxies**.
3. Chọn tên proxy để mở trang chi tiết.
4. Chọn tab **Monitoring** để xem đồ thị.

## AWS CLI

Chạy lệnh `get-metric-statistics` của CloudWatch. Lọc dữ liệu bằng dimension **`LoadBalancer`**, với giá trị là **ARN của proxy**. Namespace là **`AWS/ProxyELB`**.

```bash
aws cloudwatch get-metric-statistics \
    --namespace AWS/ProxyELB \
    --metric-name RequestCount \
    --dimensions Name=LoadBalancer,Value=<proxy-arn> \
    --start-time <start-time> \
    --end-time <end-time> \
    --period 60 \
    --statistics Sum
```

Thay `<proxy-arn>` bằng ARN của proxy, `<start-time>` và `<end-time>` bằng khoảng thời gian cần xem.

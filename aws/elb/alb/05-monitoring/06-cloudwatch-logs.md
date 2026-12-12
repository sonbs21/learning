# CloudWatch Logs cho ALB

> Nguồn: [CloudWatch Logs for your Application Load Balancer](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/load-balancer-cloudwatch-logs.html)

- **CloudWatch Logs** hỗ trợ log của ALB dưới dạng **vended logs**, giúp tăng khả năng quan sát và debug mẫu traffic dễ hơn.
- Đích giao log: **Amazon CloudWatch Logs**, **Amazon Data Firehose**, **Amazon S3** (S3 hỗ trợ định dạng **Apache Parquet**).
- Loại log hỗ trợ:
  - **Access log**
  - **Connection log**
  - **Health check log**
- Cấu hình ở tab **Integrations** của load balancer trong console.

> **Quan trọng:** Log "legacy" (gửi thẳng vào S3) vẫn dùng được; cấu hình của chúng nằm ở tab **Attributes** của load balancer. Xem [Access log](03-access-logs/01-access-logs.md), [Connection log](04-connection-logs/01-connection-logs.md), [Health check log](05-health-check-logs/01-health-check-logs.md).

- Khi log nằm trong CloudWatch Logs, có thể dùng:
  - **CloudWatch Logs Insights** để truy vấn,
  - **metric filter** để tạo metric từ log,
  - **Live Tail** để xem log theo thời gian thực.
- Bật log cần user có **một số quyền nhất định**, và AWS cũng phải được cấp quyền **giao log** tới đích. Quyền theo từng đích: xem [Enable logging from AWS services](https://docs.aws.amazon.com/AmazonCloudWatch/latest/logs/AWS-logs-and-resource-policy.html).
- Giá: xem [CloudWatch pricing](https://aws.amazon.com/cloudwatch/pricing/) (phần vended logs).

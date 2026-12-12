# Monitor your Amazon EC2 Auto Scaling groups

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Monitor your Amazon EC2 Auto Scaling groups**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/as-monitoring-features.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên dịch vụ (CloudWatch, CloudTrail, EventBridge, Health Dashboard, Compute Optimizer, Security Hub CSPM, SNS) và *health check* giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Các công cụ theo dõi](#1-các-công-cụ-theo-dõi)
2. [Các trang con](#2-các-trang-con)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Theo dõi (monitoring) là một phần quan trọng của việc duy trì độ tin cậy, tính khả dụng và hiệu năng của Amazon EC2 Auto Scaling và các giải pháp AWS Cloud của bạn. AWS cung cấp các công cụ theo dõi sau để quan sát Amazon EC2 Auto Scaling, báo khi có gì sai, và tự động hành động khi phù hợp:

---

## 1. Các công cụ theo dõi

**📘 Theo docs AWS**

**Health checks**

Amazon EC2 Auto Scaling định kỳ thực hiện health check trên các instance trong Auto Scaling group. Nếu một instance không qua health check, nó bị đánh dấu unhealthy và sẽ bị terminate trong khi Amazon EC2 Auto Scaling launch một instance mới thay thế. Để biết thêm, xem [Health checks for instances in an Auto Scaling group](10-01-00-ec2-auto-scaling-health-checks.md).

**AWS Health Dashboard**

Health Dashboard hiển thị thông tin, và cũng cung cấp thông báo được kích hoạt bởi thay đổi health của tài nguyên AWS. Thông tin được trình bày theo hai cách: trên một dashboard hiển thị các sự kiện gần đây và sắp tới được sắp xếp theo danh mục, và trong một event log đầy đủ hiển thị mọi sự kiện trong 90 ngày qua. Để biết thêm, xem [Health Dashboard notifications for Amazon EC2 Auto Scaling](10-02-monitoring-personal-health-dashboard.md).

**CloudTrail**

Với AWS CloudTrail, bạn có thể theo dõi các lời gọi tới Amazon EC2 Auto Scaling API do account AWS của bạn thực hiện hoặc được thực hiện thay cho account. CloudTrail lưu thông tin trong các log file ở Amazon S3 bucket bạn chỉ định. Bạn có thể dùng các log file này để theo dõi hoạt động của Auto Scaling group. Log gồm những request nào đã được gửi, địa chỉ IP nguồn của request, ai gửi request, khi nào request được gửi, v.v. Để biết thêm, xem [Log Amazon EC2 Auto Scaling API calls with AWS CloudTrail](10-04-logging-using-cloudtrail.md).

**Thu thập log cho Amazon EC2 instance**

Bạn có thể dùng CloudWatch để thu thập log từ hệ điều hành của EC2 instance. Để biết thêm, xem [Collect metrics and logs from Amazon EC2 instances and on-premises servers with the CloudWatch agent](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/Install-CloudWatch-Agent.html) và [View log data sent to CloudWatch Logs](https://docs.aws.amazon.com/AmazonCloudWatch/latest/logs/Working-with-log-groups-and-streams.html#ViewingLogData) trong *Amazon CloudWatch User Guide*.

Để biết về các dịch vụ AWS khác có thể giúp bạn ghi log và thu thập dữ liệu về workload, xem hướng dẫn [Logging and monitoring guide for application owners](https://docs.aws.amazon.com/prescriptive-guidance/latest/logging-monitoring-for-application-owners/introduction.html) trong *AWS Prescriptive Guidance*.

**Amazon CloudWatch**

Amazon CloudWatch giúp bạn phân tích log và theo dõi theo thời gian thực các metric của tài nguyên AWS và ứng dụng đang chạy. Bạn có thể thu thập và theo dõi metric, tạo dashboard tùy chỉnh, và đặt alarm để thông báo cho bạn hoặc hành động khi một metric chỉ định đạt ngưỡng bạn chỉ định. Ví dụ, bạn có thể được thông báo khi hoạt động mạng đột ngột cao hơn hoặc thấp hơn giá trị kỳ vọng của một metric. Để biết thêm về việc dùng dịch vụ này để theo dõi metric của Auto Scaling group và instance, xem [Monitor CloudWatch metrics for your Auto Scaling groups and instances](10-03-00-ec2-auto-scaling-cloudwatch-monitoring.md).

CloudWatch cũng theo dõi các metric sử dụng AWS API cho Amazon EC2 Auto Scaling. Bạn có thể dùng các metric này để cấu hình alarm cảnh báo khi lượng lời gọi API vượt một ngưỡng bạn định nghĩa. Để biết thêm, xem [AWS usage metrics](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/AWS-API-Usage-Metrics.html) trong *Amazon CloudWatch User Guide*.

**AWS Compute Optimizer**

Compute Optimizer cung cấp khuyến nghị về Amazon EC2 instance giúp bạn quyết định có nên chuyển sang instance type mới hay không. Nó phân tích instance type của một Auto Scaling group có tối ưu không và tạo khuyến nghị để giảm chi phí và cải thiện hiệu năng workload. Để biết thêm, xem [Get instance type recommendations with AWS Compute Optimizer](../11%20-%20Work%20with%20other%20services/11-05-asg-getting-recommendations.md).

**Amazon EventBridge**

Amazon EventBridge là một dịch vụ event bus serverless giúp dễ dàng kết nối ứng dụng với dữ liệu từ nhiều nguồn. EventBridge chuyển một luồng dữ liệu thời gian thực từ ứng dụng của bạn, ứng dụng Software-as-a-Service (SaaS), và các dịch vụ AWS rồi định tuyến dữ liệu đó tới các target như Lambda. Việc này cho phép bạn theo dõi các sự kiện xảy ra trong dịch vụ, và xây dựng kiến trúc hướng sự kiện. Để biết thêm, xem [Use EventBridge to handle Auto Scaling events](../11%20-%20Work%20with%20other%20services/11-08-00-automating-ec2-auto-scaling-with-eventbridge.md).

**AWS Security Hub CSPM**

Dùng [AWS Security Hub CSPM](https://docs.aws.amazon.com/securityhub/latest/userguide/what-is-securityhub.html) để theo dõi việc sử dụng Amazon EC2 Auto Scaling liên quan tới các best practice bảo mật. Security Hub CSPM dùng các *security control* dạng phát hiện để đánh giá cấu hình tài nguyên và các *security standard* để giúp bạn tuân thủ nhiều framework tuân thủ khác nhau. Để biết thêm về việc dùng Security Hub CSPM đánh giá tài nguyên Amazon EC2 Auto Scaling, xem [Amazon EC2 Auto Scaling controls](https://docs.aws.amazon.com/securityhub/latest/userguide/autoscaling-controls.html) trong *AWS Security Hub User Guide*.

**Amazon Simple Notification Service**

Bạn có thể cấu hình Auto Scaling group gửi thông báo Amazon SNS khi Amazon EC2 Auto Scaling launch hoặc terminate instance. Để biết thêm, xem [Amazon SNS notification options for Amazon EC2 Auto Scaling](10-05-ec2-auto-scaling-sns-notifications.md).

**💡 Giải thích thêm**

| Công cụ | Dùng để (theo trang) |
|---|---|
| Health checks | Phát hiện instance unhealthy → thay |
| AWS Health Dashboard | Sự kiện health của tài nguyên AWS, log 90 ngày |
| CloudTrail | Ai gọi Auto Scaling API, khi nào, từ IP nào (log vào S3) |
| CloudWatch (agent / Logs) | Log hệ điều hành của instance |
| CloudWatch (metric, alarm) | Metric của group/instance; API usage metric |
| Compute Optimizer | Khuyến nghị instance type |
| EventBridge | Định tuyến sự kiện Auto Scaling tới target (Lambda…) |
| Security Hub CSPM | Đánh giá cấu hình theo best practice bảo mật |
| SNS | Thông báo khi launch/terminate instance |

---

## 2. Các trang con

- [10-01 — Health checks](10-01-00-ec2-auto-scaling-health-checks.md)
- [10-02 — Monitor with Health Dashboard](10-02-monitoring-personal-health-dashboard.md)
- [10-03 — Monitor CloudWatch metrics](10-03-00-ec2-auto-scaling-cloudwatch-monitoring.md)
- [10-04 — Log API calls using CloudTrail](10-04-logging-using-cloudtrail.md)
- [10-05 — Amazon SNS notification options](10-05-ec2-auto-scaling-sns-notifications.md)

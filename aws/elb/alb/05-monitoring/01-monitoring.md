# Giám sát ALB

> Nguồn: [Monitor your Application Load Balancers](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/load-balancer-monitoring.html)

Các tính năng dùng để giám sát load balancer, phân tích mẫu traffic và xử lý sự cố với load balancer và target:

- **[CloudWatch metric](02-cloudwatch-metrics.md)** — lấy thống kê về các data point của load balancer và target dưới dạng chuỗi thời gian (**metric**). Dùng để xác minh hệ thống chạy như mong đợi.
- **[Access log](03-access-logs/01-access-logs.md)** — ghi thông tin chi tiết về request gửi tới load balancer, lưu thành file log trong **Amazon S3**. Dùng để phân tích mẫu traffic và xử lý sự cố target.
- **[Connection log](04-connection-logs/01-connection-logs.md)** — ghi thuộc tính các request gửi tới load balancer, lưu trong S3: **IP và port client**, **thông tin client certificate**, kết quả kết nối, **TLS cipher**. Dùng để xem xét mẫu request và xu hướng.
- **[Health check log](05-health-check-logs/01-health-check-logs.md)** — ghi chi tiết các health check gửi tới target đã đăng ký, lưu trong S3. Dùng để xử lý sự cố target.
- **[CloudWatch Logs](06-cloudwatch-logs.md)** — tùy chọn log nâng cao, gửi tới CloudWatch Logs, Data Firehose hoặc S3.
- **[Request tracing](07-request-tracing.md)** — theo dõi HTTP request. Load balancer thêm **header chứa trace identifier** vào mỗi request nhận được.
- **[CloudTrail log](https://docs.aws.amazon.com/elasticloadbalancing/latest/userguide/cloudtrail-logs.html)** — ghi các lời gọi **ELB API**, lưu trong S3. Cho biết lời gọi nào được thực hiện, **từ IP nào**, **ai** gọi, **khi nào**…

> Ghi chú người dịch: trang gốc không liệt kê CloudWatch Logs trong danh sách này; mục đó được thêm để tiện điều hướng.

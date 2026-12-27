# Dùng log để xử lý sự cố proxy

> Nguồn: [Use logs to troubleshoot a proxy](https://docs.aws.amazon.com/elasticloadbalancing/latest/elbproxy/troubleshooting-logs.html)

- Proxy publish **log tiến trình Envoy** lên CloudWatch Logs. Dùng các log này để điều tra **request thất bại** và **vấn đề cấu hình**. Log được publish ở đâu và cách xem: xem [Log của proxy](../10-monitoring/04-proxy-logs.md).
- Nếu mức log mặc định không đủ chi tiết, hãy **tăng mức log**. Xem [Đặt mức log của Envoy](../10-monitoring/06-set-envoy-log-level.md).

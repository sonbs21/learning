# Giám sát proxy

> Nguồn: [Monitor a proxy](https://docs.aws.amazon.com/elasticloadbalancing/latest/elbproxy/monitoring.html)

ELB for Envoy publish **metric** và **log** để bạn giám sát sức khỏe và hiệu năng của proxy:
- Mỗi proxy gửi **metric** tới **Amazon CloudWatch**.
- Proxy publish **log tiến trình Envoy** tới **Amazon CloudWatch Logs** trong account của bạn.
- Bạn cũng có thể **thu thập thống kê Envoy** trực tiếp từ proxy.

**Nội dung:**
- [Metric của proxy](02-proxy-metrics.md)
- [Xem metric của proxy](03-view-proxy-metrics.md)
- [Log của proxy](04-proxy-logs.md)
- [Định dạng application log](05-application-log-format.md)
- [Đặt mức log của Envoy](06-set-envoy-log-level.md)
- [Thu thập thống kê Envoy](07-collect-envoy-statistics.md)

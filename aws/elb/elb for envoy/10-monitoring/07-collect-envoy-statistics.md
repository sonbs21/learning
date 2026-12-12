# Thu thập thống kê Envoy

> Nguồn: [Collect Envoy statistics](https://docs.aws.amazon.com/elasticloadbalancing/latest/elbproxy/monitoring-envoy-stats.html)

Nếu bật **Envoy admin interface** trên proxy, bạn có thể **tự thu thập thống kê Envoy** từ proxy. Xem [Dùng Envoy admin interface an toàn](../05-envoy-configuration/05-envoy-admin-interface.md).

> Ghi chú người dịch: ngoài ra có thể đẩy thống kê tới collector của bạn bằng trường bootstrap `stats_sinks` (ví dụ OpenTelemetry stats sink) — xem [Cấu hình bootstrap](../05-envoy-configuration/02-how-envoy-runs.md#cấu-hình-bootstrap).

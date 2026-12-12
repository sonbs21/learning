# Log của proxy

> Nguồn: [Proxy logs](https://docs.aws.amazon.com/elasticloadbalancing/latest/elbproxy/monitoring-logs.html)

- Mỗi proxy publish **log tiến trình Envoy** lên **CloudWatch Logs** bằng **proxy role**. Đây là **application log** về tiến trình proxy (khởi động, cấu hình, lỗi kết nối…), **tách biệt** với **access log theo từng request** — loại access log bạn xuất bằng network access logger trong cấu hình Envoy.
- Vì proxy dùng proxy role để publish application log, **proxy role phải có quyền ghi vào CloudWatch Logs**. Xem [Tạo proxy role](../02-set-up.md#tạo-proxy-role).
- VPC của proxy phải có **đường mạng tới CloudWatch Logs**, qua internet gateway hoặc VPC endpoint.
- Proxy publish log vào log group **`/aws/elb-proxy/<proxy-name>`**. Trong log group, mỗi **log stream** được đặt tên theo **ID của ENI** của proxy, ví dụ `eni-0123456789abcdef0`. Vì đây là các network interface trong VPC của proxy, tên stream cho biết **interface nào** sinh ra log.
- Mặc định proxy log ở mức **`warn`**.

## Nếu không thấy log

Nếu proxy không publish log, hoặc không tìm thấy log mong đợi, kiểm tra:

1. **Account, Region và stream** — xem đúng account và Region của proxy, trong log group `/aws/elb-proxy/<proxy-name>`. Chọn log stream của ENI cần xem, và khoảng thời gian bao trùm sự kiện.
2. **Quyền của proxy role** — role trong `roleArn` phải cho phép `logs:CreateLogGroup`, `logs:CreateLogStream`, `logs:PutLogEvents` trên các log group và stream của proxy. Trust policy phải cho phép `elasticloadbalancing.amazonaws.com`. Kiểm tra các **deny** trong permissions boundary và **SCP** của AWS Organizations. Role phải cho phép:

   ```
   logs:CreateLogGroup
   logs:CreateLogStream
   logs:PutLogEvents
   ```

3. **Kết nối VPC** — subnet của proxy phải tới được CloudWatch Logs qua **HTTPS (TCP 443)**, với DNS, route, security group và network ACL hoạt động. Dùng **interface VPC endpoint của CloudWatch Logs**, hoặc route tới endpoint public (ví dụ **NAT gateway** cho subnet private). Xem [Using CloudWatch Logs with interface VPC endpoints](https://docs.aws.amazon.com/AmazonCloudWatch/latest/logs/cloudwatch-logs-and-interface-VPC.html).
4. **Mức log** — ELB for Envoy chỉ ghi log ở mức **bằng hoặc cao hơn** mức đã cấu hình (mặc định `warn`), nên proxy "yên ắng" có thể **không ghi gì**. Thiếu log group hoặc stream **không phải là bằng chứng** của lỗi quyền hay kết nối, vì group và stream chỉ được tạo khi có bản ghi được publish. Xem [Đặt mức log của Envoy](06-set-envoy-log-level.md).

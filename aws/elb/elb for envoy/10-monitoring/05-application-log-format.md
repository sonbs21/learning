# Định dạng application log

> Nguồn: [Application log format](https://docs.aws.amazon.com/elasticloadbalancing/latest/elbproxy/monitoring-log-format.html)

Mặc định, ELB for Envoy ghi application log của Envoy ở **định dạng text**. Bạn có thể chuyển sang **JSON** trong cấu hình bootstrap.

Định dạng text mặc định dùng pattern:

```
[%Y-%m-%d %T.%e][%t][%l][%n] [%g:%#] %v
```

Các trường lần lượt là: **timestamp**, **thread ID**, **mức độ (severity)**, **tên component**, **file nguồn và dòng**, và **thông điệp**. Một dòng log mặc định trông như sau:

```
[2026-11-16 22:41:58.487][3105][critical][main] [external/envoy/source/server/config_validation/server.cc:76] error initializing configuration 'envoy.yaml'
```

- Đổi pattern text: đặt `application_log_config.log_format.text_format` trong bootstrap. Các format flag: xem [Envoy command line options](https://www.envoyproxy.io/docs/envoy/v1.40.0/operations/cli#cmdoption-log-format).
- Lấy **log JSON có cấu trúc**: đặt `application_log_config.log_format.json_format`:

```yaml
application_log_config:
  log_format:
    json_format:
      timestamp: "%Y-%m-%dT%T.%e%z"
      thread_id: "%t"
      level: "%l"
      component: "%n"
      source: "%g:%#"
      message: "%j"
```

- Dùng **`%j`** cho thông điệp để ký tự đặc biệt được **escape cho JSON**. Các flag thông điệp `%v` và `%_` **không được hỗ trợ** trong `json_format`. Xem [Printing logs in JSON format](https://www.envoyproxy.io/docs/envoy/v1.40.0/configuration/observability/application_logging#printing-logs-in-json-format).

Thêm block này khi tạo proxy (xem [Tạo proxy](../04-proxies/03-create-proxy.md)), hoặc áp dụng cho proxy hiện có bằng `update-proxy-configuration`:

```bash
aws elb-proxy update-proxy-configuration \
    --proxy-identifier <proxy-arn> \
    --configuration-file configurationBytes@=file:///tmp/envoy.yaml
```

ELB for Envoy hỗ trợ mức log **toàn cục** và **theo component**. **Không hỗ trợ** log chi tiết theo từng file nguồn. Xem [Đặt mức log của Envoy](06-set-envoy-log-level.md).

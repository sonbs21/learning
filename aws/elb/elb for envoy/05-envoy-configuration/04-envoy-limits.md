# Giới hạn cấu hình Envoy và tính năng không hỗ trợ

> Nguồn: [Envoy configuration limits and unsupported features](https://docs.aws.amazon.com/elasticloadbalancing/latest/elbproxy/envoy-limits.html)

Phần này liệt kê các giới hạn ELB for Envoy áp dụng cho cấu hình Envoy, các hạn chế với Lua script, và các tính năng Envoy không được hỗ trợ.

## Giới hạn chung

ELB for Envoy giới hạn kích thước file cấu hình, kích thước archive và số entry trong archive — xem [Quotas](../12-quotas.md).

Ngoài ra:
- Chỉ chọn được phiên bản Envoy trong **tập đang được hỗ trợ**, và ELB for Envoy kiểm tra cấu hình theo schema của phiên bản đó.
- **Schema chấp nhận không có nghĩa mọi extension đều có sẵn.** Bản build Envoy của ELB for Envoy có thể không có mọi extension mà schema mô tả. Khi đó cấu hình sẽ thất bại ở giai đoạn **`envoy --mode validate`** chứ không phải ở API.
- **Thời gian drain kết nối cố định 60 giây.** Nếu bạn gửi cập nhật cấu hình trong khi cập nhật trước **vẫn đang drain**, ELB for Envoy **kết thúc ngay tiến trình Envoy cũ nhất**, có thể **đóng cưỡng bức** các kết nối còn lại. → Giãn cách các lần cập nhật liên tiếp **ít nhất bằng thời gian drain**.
- ELB for Envoy **không expose** admin interface của Envoy. Nếu bật nó trong bootstrap, xem [Dùng admin interface an toàn](05-envoy-admin-interface.md) để biết các kiểm soát truy cập, HTTP path và method được hỗ trợ.

Giới hạn kiểm tra của AWS WAF: xem [AWS WAF](../07-aws-waf.md#giới-hạn-kiểm-tra-của-aws-waf).

## Hạn chế với Lua

ELB for Envoy chạy code Lua trong cấu hình với **tập thư viện chuẩn bị giới hạn**. Hạn chế áp dụng cho **Lua HTTP filter** (`envoy.filters.http.lua`), **Lua cluster specifier** (`envoy.router.cluster_specifier_plugin.lua`), và **Lua string matcher** (`envoy.string_matcher.lua`).

| Thư viện | Hạn chế |
|---|---|
| `io`, `debug`, `package`, `ffi`, `jit` | **Không có.** |
| Base function | Không có `load`, `loadstring`, `loadfile`, `dofile`, `require`, `module`, `getfenv`, `setfenv`, `newproxy`, `collectgarbage`. |
| `string` | Không có `string.dump`; `getmetatable` trên string trả về `false`. |
| `os` | Chỉ có `os.clock`, `os.date`, `os.difftime`, `os.time`. |

Phần còn lại của các thư viện base, `string`, `table`, `math`, `bit` đều dùng được. Script phải là **mã nguồn Lua dạng text** — Envoy **từ chối Lua bytecode đã biên dịch sẵn**.

## Tính năng không hỗ trợ

ELB for Envoy **không hỗ trợ** các tính năng Envoy sau:

- **Envoy dynamic modules** (các extension `envoy.*.dynamic_modules`).
- **Access logger dạng file, stderr, stdout** (`envoy.access_loggers.file`, `envoy.access_loggers.stderr`, `envoy.access_loggers.stdout`) và trường `admin.access_log_path`. Envoy từ chối resource dùng bất kỳ cái nào trong số này — kể cả resource nhận qua xDS hoặc nạp từ file trong archive — và cập nhật mang resource đó **không được áp dụng**. Để xuất access log, dùng **network access logger**: `envoy.access_loggers.open_telemetry`, `envoy.access_loggers.http_grpc`, `envoy.access_loggers.tcp_grpc`, hoặc `envoy.access_loggers.fluentd`.
- **Các trường network namespace.** Envoy luôn tạo socket trong network namespace mặc định của proxy. Không hỗ trợ trường địa chỉ `network_namespace_filepath`, local address selector `filter_state_override`, và filter-state key `envoy.network.upstream_bind_override.network_namespace`.
- **Cờ CLI của Envoy.** ELB for Envoy quản lý command line của Envoy nên bạn không đặt được các cờ này. Điều chỉnh mức log bằng proxy attribute `envoy.log_level` và `envoy.component_log_level`. Xem [Troubleshoot](../11-troubleshooting/01-troubleshooting.md).
- **Runtime WebAssembly (Wasm) khác V8.** ELB for Envoy chỉ hỗ trợ runtime **V8** (`envoy.wasm.runtime.v8`) cho Wasm filter, access logger, bootstrap extension và stat sink. Cấu hình Wasm để trống `vm_config.runtime` sẽ dùng V8; cấu hình chỉ định runtime khác sẽ bị Envoy từ chối.

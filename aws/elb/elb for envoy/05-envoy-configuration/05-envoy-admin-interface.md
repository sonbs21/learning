# Dùng Envoy admin interface an toàn

> Nguồn: [Use the Envoy admin interface securely](https://docs.aws.amazon.com/elasticloadbalancing/latest/elbproxy/envoy-admin-interface.html)

- Admin interface của Envoy **bị tắt** trừ khi file bootstrap có block `admin`. ELB for Envoy **không expose** admin interface cho bạn.
- Nếu bật, hãy **hạn chế truy cập**, vì các endpoint như `/config_dump` có thể **làm lộ secret** trong cấu hình.
- Request HTTP admin của khách hàng **chỉ hỗ trợ method `GET` và `HEAD`**, và chỉ trên các path liệt kê ở [Path và method được hỗ trợ](#path-và-method-được-hỗ-trợ).

**Trước khi bắt đầu:**
- Một proxy có file bootstrap mà bạn có thể cập nhật. Xem [Cập nhật cấu hình proxy](03-update-proxy-configuration.md).
- Quyền truy cập các security group gắn với proxy.

## Các bước bật và bảo vệ admin interface

1. Trong file bootstrap, thêm block `admin` **bind vào địa chỉ loopback `127.0.0.1`**. Admin interface bind vào `127.0.0.1` **không truy cập được từ VPC hay Internet**; chỉ Envoy và các listener bạn định nghĩa mới tới được.

2. > ⚠️ **Cảnh báo:** Các endpoint như `/config_dump` có thể làm lộ secret nhúng trong cấu hình. Chỉ expose endpoint thực sự cần, và giới hạn cho client chẩn đoán đáng tin cậy.

   **Chỉ expose endpoint cần thiết, qua một listener bạn kiểm soát.** Định nghĩa một cluster trỏ tới địa chỉ admin, và chỉ route một số path cụ thể tới nó. Cách này cho phép bạn thêm **TLS, filter xác thực và security group rule** phía trước admin endpoint — những thứ admin interface **không hỗ trợ sẵn**.

   Ví dụ sau bind admin interface vào loopback và chỉ expose endpoint thống kê **Prometheus** cho scraper, trên **port 19001**:

   ```yaml
   admin:
     address:
       socket_address:
         address: 127.0.0.1
         port_value: 9901

   static_resources:
     listeners:
     - name: stats_listener
       address:
         socket_address:
           address: 0.0.0.0
           port_value: 19001
       filter_chains:
       - filters:
         - name: envoy.filters.network.http_connection_manager
           typed_config:
             "@type": type.googleapis.com/envoy.extensions.filters.network.http_connection_manager.v3.HttpConnectionManager
             stat_prefix: admin_stats
             http_filters:
             - name: envoy.filters.http.router
               typed_config:
                 "@type": type.googleapis.com/envoy.extensions.filters.http.router.v3.Router
             route_config:
               name: admin_routes
               virtual_hosts:
               - name: admin_endpoints
                 domains: ["*"]
                 routes:
                 - match:
                     path: /stats/prometheus
                     headers:
                     - name: ":method"
                       string_match:
                         exact: GET
                   route:
                     cluster: admin_cluster

     clusters:
     - name: admin_cluster
       type: STATIC
       load_assignment:
         cluster_name: admin_cluster
         endpoints:
         - lb_endpoints:
           - endpoint:
               address:
                 socket_address:
                   address: 127.0.0.1
                   port_value: 9901
   ```

3. Thêm **inbound security group rule** chỉ cho phép listener port từ các host cần nó. Với ví dụ trên, chỉ cho phép port 19001 từ scraper. Xem [Security group rules](https://docs.aws.amazon.com/vpc/latest/userguide/security-group-rules.html).

4. Truy cập interface qua DNS name **`internal-`** của proxy — tên này phân giải ra **IP private trong VPC**. Xem [DNS name](../04-proxies/02-how-proxies-work.md#dns-name).

## Path và method được hỗ trợ

Admin interface hỗ trợ `GET` và `HEAD` trên các path sau:

| Path | Method hỗ trợ |
|---|---|
| `/stats` | GET, HEAD |
| `/stats/prometheus` | GET, HEAD |
| `/clusters` | GET, HEAD |
| `/config_dump` | GET, HEAD |
| `/ready` | GET, HEAD |
| `/listeners` | GET, HEAD |

- Path và method khác — kể cả `POST` tới path được hỗ trợ — trả về **HTTP 404** (unknown-path) của Envoy.
- So khớp path là **chính xác** và **không tính query string**: `/stats` **không** mở `/stats/recentlookups` hay các điều khiển `/clear`, `/disable`, `/enable` của nó. Path `/help` và `/` **không có**.
- Các query parameter chẩn đoán được hỗ trợ vẫn dùng được, ví dụ `/stats?format=json` và `/stats?format=prometheus`.
- Cài đặt `admin.allow_paths` có thể **thu hẹp thêm** các path này nhưng **không thêm** endpoint hay method. Request `GET`/`HEAD` hợp lệ nhưng bị `admin.allow_paths` loại trừ nhận **HTTP 403**; path/method không hỗ trợ vẫn nhận **HTTP 404**.
- Để đổi mức log, dùng proxy attribute `envoy.log_level` và `envoy.component_log_level` (xem [Troubleshoot](../11-troubleshooting/01-troubleshooting.md)).

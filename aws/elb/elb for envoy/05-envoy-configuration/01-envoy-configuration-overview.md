# Cấu hình Envoy cho ELB for Envoy

> Nguồn: [Envoy configuration for ELB for Envoy](https://docs.aws.amazon.com/elasticloadbalancing/latest/elbproxy/envoy-configuration.html)

**Envoy** là proxy hiệu năng cao, mã nguồn mở, dùng làm edge proxy và service proxy. Bạn định nghĩa cách Envoy **lắng nghe**, **định tuyến request** và **kết nối tới upstream target** thông qua cấu hình Envoy. Với ELB for Envoy, bạn cung cấp cấu hình đó và ELB for Envoy chạy nó trên proxy. Xem [Envoy documentation](https://www.envoyproxy.io/docs/envoy/v1.40.0/).

Envoy nhận cấu hình theo **hai cách**, như sơ đồ sau:

![Envoy configuration](https://docs.aws.amazon.com/elasticloadbalancing/latest/elbproxy/images/envoy-config.png)

*Sơ đồ:* Một Envoy data plane instance giữ **static resources** từ file bootstrap (node identity, admin port, định nghĩa `xds_cluster`) và **dynamic resources** trong bộ nhớ: listener (LDS), route (RDS), upstream cluster (CDS), endpoint đang sống (EDS), TLS secret (SDS). `xds_cluster` trong bootstrap trỏ Envoy tới một **xDS control plane server** (như Istio hoặc go-control-plane), server này stream các dynamic resource tới Envoy qua **gRPC ADS stream** bằng xDS API.

**Cấu hình bootstrap**
- File bootstrap là **cấu hình tĩnh** Envoy đọc khi khởi động: node identity (ID và zone), admin interface, và static resources.
- Trong ELB for Envoy, file bootstrap chính là **file cấu hình bạn cung cấp** khi tạo hoặc cập nhật proxy. Các trường được hỗ trợ: xem [Cấu hình bootstrap](02-how-envoy-runs.md#cấu-hình-bootstrap).

**Cấu hình động (dynamic)**
- Envoy cũng có thể nhận resource **lúc runtime**, giữ trong bộ nhớ và cập nhật **không cần restart**, qua các discovery service:
  - `LDS` — listener
  - `RDS` — route
  - `CDS` — upstream cluster
  - `EDS` — endpoint
  - `SDS` — TLS secret

**xDS control plane**
- Các discovery service ở trên chính là các **xDS API**, được phục vụ bởi **xDS control plane** (ví dụ Istio hoặc go-control-plane).
- File bootstrap khai báo một `xds_cluster` trỏ Envoy tới control plane; Envoy mở **gRPC stream** (thường là **ADS — aggregated discovery service**) để nhận cập nhật resource liên tục.
- **Bạn tự chạy xDS control plane; ELB for Envoy không cung cấp.**

Chương này mô tả cách proxy chạy cấu hình và cách cập nhật nó.

**Nội dung:**
1. [Proxy chạy Envoy như thế nào](02-how-envoy-runs.md)
2. [Cập nhật cấu hình proxy](03-update-proxy-configuration.md)
3. [Giới hạn cấu hình Envoy và tính năng không hỗ trợ](04-envoy-limits.md)
4. [Dùng Envoy admin interface an toàn](05-envoy-admin-interface.md)
5. [Gọi Lambda function từ proxy](06-invoke-lambda.md)

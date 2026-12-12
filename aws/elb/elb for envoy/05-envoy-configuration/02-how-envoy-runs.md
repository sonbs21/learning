# Proxy chạy Envoy như thế nào

> Nguồn: [How the proxy runs Envoy](https://docs.aws.amazon.com/elasticloadbalancing/latest/elbproxy/how-envoy-runs.html)

Proxy chạy Envoy với cấu hình bạn cung cấp: một **file cấu hình bootstrap Envoy** và (tùy chọn) **archive chứa file phụ trợ**. ELB for Envoy chạy tiến trình Envoy, vá lỗi và co giãn theo traffic. Phần này mô tả những tính năng Envoy nào dùng được trong bootstrap và qua xDS, và ELB for Envoy **thêm gì** vào cấu hình của bạn.

**Nội dung:**
- [Phiên bản Envoy](#phiên-bản-envoy)
- [Cấu hình bootstrap](#cấu-hình-bootstrap)
- [Kiểm tra hợp lệ cấu hình](#kiểm-tra-hợp-lệ-cấu-hình)
- [Cách ELB for Envoy chạy tiến trình Envoy](#cách-elb-for-envoy-chạy-tiến-trình-envoy)
- [Configuration archive](#configuration-archive)
- [Cập nhật cấu hình và drain kết nối](#cập-nhật-cấu-hình-và-drain-kết-nối)
- [Cấu hình động (xDS)](#cấu-hình-động-xds)
- [ELB for Envoy thêm gì vào cấu hình](#elb-for-envoy-thêm-gì-vào-cấu-hình)

## Phiên bản Envoy

- Chọn phiên bản Envoy khi tạo proxy qua trường `proxyVersion`, dạng **major.minor**.
- Khi ra mắt, ELB for Envoy **chỉ hỗ trợ Envoy `1.40`**; `CreateProxy` từ chối mọi phiên bản khác.
- Trong một phiên bản, ELB for Envoy **tự áp dụng bản vá (patch release)** và cập nhật hệ điều hành.

## Cấu hình bootstrap

File bạn truyền vào `configurationFile` là tài liệu **bootstrap YAML** của Envoy. ELB for Envoy **chỉ chấp nhận** các trường bootstrap sau và **từ chối** file đặt bất kỳ trường nào khác. Xem thêm [Kiểm tra hợp lệ cấu hình](#kiểm-tra-hợp-lệ-cấu-hình) và [Envoy configuration](01-envoy-configuration-overview.md).

| Trường | Mục đích |
|---|---|
| `static_resources` | Listener, cluster và secret định nghĩa tĩnh. |
| `dynamic_resources` | Cấu hình LDS, CDS, ADS cho xDS control plane. Xem [Cấu hình động (xDS)](#cấu-hình-động-xds). |
| `hds_config` | Cấu hình Health Discovery Service cho sức khỏe endpoint của cluster. |
| `stats_sinks` | Đẩy thống kê Envoy tới collector của bạn, ví dụ OpenTelemetry stats sink. |
| `stats_config` | Kiểm soát cách thống kê Envoy được gắn tag và xử lý. |
| `admin` | Admin interface của Envoy. Xem [Dùng admin interface an toàn](05-envoy-admin-interface.md). |
| `application_log_config` | Định dạng application log của Envoy, ví dụ log JSON có cấu trúc. |
| `cluster_manager` | Cài đặt áp dụng cho mọi upstream cluster, như `local_cluster_name` và `upstream_bind_config`. |
| `node.cluster` | Tên cluster trong node identity gửi tới xDS control plane. Bỏ qua → ELB for Envoy dùng **tên proxy**. **Các trường `node` khác không được chấp nhận.** |

ELB for Envoy gửi application log của Envoy tới **Amazon CloudWatch Logs**, và bạn có thể đẩy thống kê Envoy bằng `stats_sinks`. Xem [Giám sát proxy](../10-monitoring/01-monitoring-overview.md).

## Kiểm tra hợp lệ cấu hình

`CreateProxy` và `UpdateProxyConfiguration` kiểm tra file cấu hình **đồng bộ** với schema bootstrap của Envoy theo `proxyVersion` đã chọn. Kiểm tra:
- Tài liệu là **YAML hợp lệ**.
- **Trường lạ bị từ chối**, và mọi kiểu extension `typed_config` phải tồn tại trong API của phiên bản Envoy đó.
- Các **ràng buộc cấp trường** khai báo trong proto của Envoy được thỏa mãn.

Vi phạm schema → lời gọi thất bại với **`ValidationException`** nêu tên trường lỗi.

**Qua được kiểm tra này không đảm bảo tiến trình khởi động được.** Envoy còn kiểm tra thêm khi khởi động (ví dụ file được tham chiếu có tồn tại không). Trước khi start hoặc restart Envoy, ELB for Envoy chạy **`envoy --mode validate`** trên toàn bộ cấu hình. Cấu hình thất bại ở giai đoạn 2 này **không được áp dụng**. Khi cập nhật, **cấu hình đang chạy trước đó tiếp tục phục vụ traffic**.

## Cách ELB for Envoy chạy tiến trình Envoy

Envoy chạy như một tiến trình **không đặc quyền, trong sandbox**:
- Tiến trình thấy một **filesystem root riêng** chứa file cấu hình và archive đã giải nén.
- Có thể **bind trực tiếp port đặc quyền** (dưới 1024).
- Bind listener trên **network interface trong VPC của bạn**. Security group kiểm soát khả năng truy cập.

**ELB for Envoy sở hữu command line của Envoy.** Nó đặt:
- Các cờ node identity: `--service-node` = instance ID, `--service-cluster` = tên proxy (trừ khi bootstrap đặt `node.cluster`), `--service-zone` = Availability Zone.
- Các bộ đếm thời gian drain.
- Mức log lấy từ proxy attribute.

**Bạn không thể tự đặt cờ CLI của Envoy.**

## Configuration archive

Nếu cấu hình bootstrap tham chiếu tới file trên đĩa (certificate, response body, file seed xDS…), hãy đóng gói chúng thành **file ZIP** và truyền vào `configurationArchive`:

- ELB for Envoy giải nén archive vào thư mục mà Envoy coi là **filesystem root**. Ví dụ entry `etc/envoy/response.html` đọc được tại `/etc/envoy/response.html`.
- File `envoy.yaml` ở gốc archive **bị bỏ qua**. Bootstrap chính thức luôn là `configurationFile` bạn cung cấp.
- Khi **chỉ cập nhật archive**, ELB for Envoy đặt file mới vào chỗ **mà không restart Envoy**. Các filter đọc file cục bộ qua data source có [`watched_directory`](https://www.envoyproxy.io/docs/envoy/latest/api-v3/config/core/v3/base.proto#envoy-v3-api-msg-config-core-v3-datasource) sẽ nhận nội dung mới lúc runtime. Đây là cách **xoay certificate** hoặc cập nhật resource xDS dạng file **không cần restart**.

## Cập nhật cấu hình và drain kết nối

- Cập nhật **file cấu hình** qua `UpdateProxyConfiguration` sẽ **restart Envoy** bằng cơ chế [hot restart](https://www.envoyproxy.io/docs/envoy/latest/intro/arch_overview/operations/hot_restart): tiến trình mới tiếp quản listener, tiến trình cũ **drain** (rút dần) các kết nối hiện có rồi thoát.
- Trong lúc drain: kết nối **HTTP/1.1** nhận header `Connection: close`, kết nối **HTTP/2** nhận frame `GOAWAY`. **Thời gian drain cố định 60 giây.**
- ELB for Envoy **không chủ động đóng** kết nối TCP và WebSocket khi drain — việc drain dựa vào client **định kỳ tái tạo kết nối**.
- **Chỉ cập nhật archive thì không restart Envoy.** Lấy cấu hình đang lưu bằng `GetProxyConfigurationContents`. Quy trình cập nhật: xem [Cập nhật cấu hình proxy](03-update-proxy-configuration.md).

## Cấu hình động (xDS)

- ELB for Envoy hỗ trợ mô hình cấu hình động của Envoy. Định nghĩa các cluster của xDS control plane trong `static_resources` và trỏ `dynamic_resources` (LDS, CDS hoặc ADS) tới chúng — giống như khi bạn tự chạy Envoy.
- ELB for Envoy **không giới hạn** loại cập nhật động mà Envoy nhận. Ngữ nghĩa của Envoy vẫn áp dụng, bao gồm việc **resource định nghĩa tĩnh không thể bị ghi đè động**.
- Để cập nhật endpoint của control plane hoặc xoay TLS certificate của nó **không cần restart**: nạp chúng từ file trong configuration archive bằng data source `watched_directory`, hoặc phục vụ chúng từ chính control plane.

## ELB for Envoy thêm gì vào cấu hình

ELB for Envoy chèn một số **phần tử managed** vào cấu hình mà Envoy nạp. Chúng áp dụng cho cả resource tĩnh lẫn resource nhận qua xDS. Bạn **không cần và không thể** tự cấu hình chúng.

- **Extension health và quản lý** — ELB for Envoy thêm bootstrap extension phục vụ các endpoint health/quản lý nội bộ. Chúng chạy trong **network namespace riêng**, nên **không xung đột** với listener hay loopback port của bạn.
- **TLS Inspector với JA3 và JA4 fingerprinting** — ELB for Envoy đặt listener filter [TLS Inspector](https://www.envoyproxy.io/docs/envoy/latest/configuration/listeners/listener_filters/tls_inspector), có bật **fingerprint JA3 và JA4**, ở **đầu filter chain của mọi listener**. Nếu cấu hình của bạn đã khai báo TLS Inspector, ELB for Envoy **thay thế** bằng bản có fingerprinting. Fingerprint được dùng cho kiểm tra AWS WAF. Xem [AWS WAF](../07-aws-waf.md).
- **AWS WAF filter và cluster** — khi proxy gắn web ACL, ELB for Envoy chèn **AWS WAF filter** vào HTTP filter chain của mọi `HttpConnectionManager` và thêm một **managed cluster** cho AWS WAF data plane. Xem [AWS WAF](../07-aws-waf.md).

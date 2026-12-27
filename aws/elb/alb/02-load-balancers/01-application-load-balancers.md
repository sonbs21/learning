# Application Load Balancer

> Nguồn: [Application Load Balancers](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/application-load-balancers.html)

**Load balancer** là **điểm liên lạc duy nhất** của client. Client gửi request tới load balancer, và load balancer gửi request tới các target như EC2 instance.

Để cấu hình load balancer, bạn:
- tạo [target group](../04-target-groups/01-target-groups.md) và đăng ký target vào đó;
- tạo [listener](../03-listeners/01-listeners.md) để nhận yêu cầu kết nối từ client;
- tạo listener rule để định tuyến request tới target trong một hoặc nhiều target group.

Xem thêm [ELB hoạt động như thế nào](../../docs/02-how-elastic-load-balancing-works.md).

**Nội dung:**
- [Subnet cho load balancer](#subnet-cho-load-balancer)
- [Security group của load balancer](#security-group-của-load-balancer)
- [Trạng thái load balancer](#trạng-thái-load-balancer)
- [Attribute của load balancer](#attribute-của-load-balancer)
- [Loại địa chỉ IP](#loại-địa-chỉ-ip)
- [Quản lý địa chỉ IP của ALB](#quản-lý-địa-chỉ-ip-của-alb)
- [IPAM IP address pool](#ipam-ip-address-pool)
- [Kết nối của load balancer](#kết-nối-của-load-balancer)
- [Cross-zone load balancing](#cross-zone-load-balancing)
- [DNS name](#dns-name)
- Các bài con: [Tạo load balancer](02-create-load-balancer.md) · [Cập nhật AZ](03-update-availability-zones.md) · [Cập nhật security group](04-update-security-groups.md) · [Cập nhật loại IP](05-update-ip-address-type.md) · [Cập nhật IPAM pool](06-update-ipam-pools.md) · [Sửa attribute](07-edit-load-balancer-attributes.md) · [Gắn tag](08-tag-load-balancer.md) · [Xóa load balancer](09-delete-load-balancer.md) · [Resource map](10-view-resource-map.md) · [Zonal shift](11-zonal-shift/01-zonal-shift.md) · [LCU reservation](12-lcu-reservations/01-lcu-reservations.md) · [Tích hợp](13-integrations.md)

## Subnet cho load balancer

Khi tạo ALB, bạn phải **bật các zone chứa target**. Để bật một zone, chỉ định **một subnet** trong zone đó. ELB tạo **một load balancer node** trong mỗi zone bạn chỉ định.

**Lưu ý:**
- Load balancer hiệu quả nhất khi **mỗi zone đã bật có ít nhất một target** đã đăng ký.
- Target đăng ký ở zone **chưa bật** sẽ **không nhận traffic** từ load balancer.
- Nếu bật nhiều zone, chúng phải **cùng loại** — ví dụ không thể bật đồng thời một Availability Zone và một Local Zone.
- Có thể chỉ định subnet được **share** với bạn.
- ELB tạo network interface trong các subnet của load balancer. Các interface này được **giữ chỗ (reserved)** để load balancer vẫn thực hiện được bảo trì khi subnet sắp hết IP. Mô tả của chúng là **"ENI reserved by ELB for subnet"**.

ALB hỗ trợ các loại subnet: **Availability Zone subnet**, **Local Zone subnet**, **Outpost subnet**.

### Availability Zone subnet

Phải chọn **ít nhất 2 subnet thuộc Availability Zone**, với ràng buộc:
- Mỗi subnet thuộc **một AZ khác nhau**.
- Để co giãn đúng, mỗi subnet phải có CIDR **tối thiểu `/27`** (ví dụ `10.0.0.0/27`) và **ít nhất 8 IP trống**. Load balancer dùng các IP này để scale out và kết nối tới target. Thiếu IP, ALB có thể gặp khó khi thay node và rơi vào trạng thái `failed`.

> **Lưu ý:** Nếu subnet của ALB **hết IP khả dụng khi đang scale**, ALB chạy **thiếu capacity**. Các node cũ vẫn phục vụ traffic, nhưng lần scale bị kẹt có thể gây lỗi **5xx** hoặc **timeout** khi thiết lập kết nối.

### Local Zone subnet

Có thể chỉ định subnet trong Local Zone. Các tính năng **không hỗ trợ** với Local Zone subnet:
- Lambda function làm target
- Mutual TLS authentication
- Tích hợp AWS WAF

### Outpost subnet

Có thể chỉ định **một** Outpost subnet. Ràng buộc:
- Phải đã cài và cấu hình Outpost trong data center on-premises, với kết nối mạng ổn định giữa Outpost và AWS Region của nó. Xem [AWS Outposts User Guide](https://docs.aws.amazon.com/outposts/latest/userguide/).
- Load balancer cần **2 instance `large`** trên Outpost cho các node. Nó co giãn bằng cách **tăng kích thước node từng bậc**: `large` → `xlarge` → `2xlarge` → `4xlarge`. Khi node đã ở kích thước lớn nhất mà vẫn cần thêm capacity, nó **thêm instance `4xlarge`** làm node. Nếu thiếu capacity instance hoặc thiếu IP, load balancer báo một event lên [AWS Health Dashboard](https://docs.aws.amazon.com/health/latest/ug/getting-started-health-dashboard.html) và chuyển sang trạng thái `active_impaired`.
- Có thể đăng ký target bằng instance ID hoặc IP. Target đăng ký ở **AWS Region** của Outpost **không được dùng**.
- **Không hỗ trợ:** tích hợp AWS Global Accelerator, Lambda làm target, mutual TLS, sticky session, xác thực người dùng, tích hợp AWS WAF, target optimizer, health check log, connection log, capacity unit reservation, JWT verification, automated target weights, FIPS security policy.

ALB trên Outpost có thể chạy trên instance **c5/c5d, m5/m5d, r5/r5d, c7i, m7i, r7i**:

| Loại instance | Kích thước | EBS volume (GB) |
|---|---|---|
| c5/c5d | large, xlarge, 2xlarge, 4xlarge | 25 mỗi loại |
| m5/m5d | large, xlarge, 2xlarge, 4xlarge | 25 mỗi loại |
| r5/r5d | large, xlarge, 2xlarge, 4xlarge | 25 mỗi loại |
| c7i | large, xlarge, 2xlarge, 4xlarge | 25 mỗi loại |
| m7i | large, xlarge, 2xlarge, 4xlarge | 25 mỗi loại |
| r7i | large, xlarge, 2xlarge, 4xlarge | 25 mỗi loại |

## Security group của load balancer

- **Security group** đóng vai trò **firewall** kiểm soát traffic vào/ra load balancer. Bạn chọn port và protocol cho traffic inbound và outbound.
- Rule của security group phải cho phép traffic **cả hai chiều** trên **listener port** và **health check port**. Mỗi khi thêm listener hoặc đổi health check port của target group, hãy xem lại rule để cho phép traffic trên port mới theo cả hai chiều.
- Xem [Rule khuyến nghị](04-update-security-groups.md#rule-khuyến-nghị).

## Trạng thái load balancer

| Trạng thái | Ý nghĩa |
|---|---|
| `provisioning` | Load balancer đang được thiết lập. |
| `active` | Đã thiết lập xong và sẵn sàng định tuyến traffic. |
| `active_impaired` | Đang định tuyến traffic nhưng **không có đủ tài nguyên để co giãn**. |
| `failed` | Không thiết lập được load balancer. |

## Attribute của load balancer

Bạn cấu hình ALB bằng cách sửa attribute — xem [Sửa attribute của load balancer](07-edit-load-balancer-attributes.md).

| Attribute | Mô tả |
|---|---|
| `access_logs.s3.enabled` | Bật access log lưu trong S3. Mặc định `false`. |
| `access_logs.s3.bucket` | Tên S3 bucket cho access log. **Bắt buộc nếu bật access log.** Xem [Bật access log](../05-monitoring/03-access-logs/02-enable-access-logs.md). |
| `access_logs.s3.prefix` | Prefix cho vị trí trong S3 bucket. |
| `client_keep_alive.seconds` | Giá trị client keepalive (giây). Mặc định **3600**. |
| `deletion_protection.enabled` | Bật deletion protection. Mặc định `false`. |
| `idle_timeout.timeout_seconds` | Idle timeout (giây). Mặc định **60**. |
| `ipv6.deny_all_igw_traffic` | Chặn truy cập load balancer qua **internet gateway (IGW)**, tránh truy cập ngoài ý muốn vào load balancer internal qua IGW. Đặt `false` cho load balancer internet-facing, `true` cho internal. **Không** chặn truy cập không qua IGW (peering, Transit Gateway, Direct Connect, Site-to-Site VPN). |
| `routing.http.desync_mitigation_mode` | Cách xử lý request có thể gây rủi ro bảo mật cho ứng dụng: `monitor`, `defensive`, `strictest`. Mặc định `defensive`. |
| `routing.http.drop_invalid_header_fields.enabled` | Header có tên không hợp lệ bị load balancer **xóa** (`true`) hay **chuyển tới target** (`false`). Mặc định `false`. Tên header hợp lệ phải khớp regex `[-A-Za-z0-9]+` (theo HTTP Field Name Registry): chỉ chữ, số, gạch nối. |
| `routing.http.preserve_host_header.enabled` | ALB giữ nguyên header `Host` và gửi tới target không thay đổi. Mặc định `false`. |
| `routing.http.x_amzn_tls_version_and_cipher_suite.enabled` | Thêm header `x-amzn-tls-version` (phiên bản TLS đã thương lượng) và `x-amzn-tls-cipher-suite` (cipher suite đã thương lượng) — định dạng OpenSSL — vào request trước khi gửi tới target. Mặc định `false`. |
| `routing.http.x_amzn_tls_kx.enabled` | Thêm header `x-amzn-tls-kx` (key exchange group đã thương lượng, tên theo IANA TLS Supported Groups registry). Mặc định `false`. **Độc lập** với attribute ở trên — bật một hoặc cả hai. |
| `routing.http.xff_client_port.enabled` | Header `X-Forwarded-For` giữ **source port** mà client dùng để kết nối tới load balancer. Mặc định `false`. |
| `routing.http.xff_header_processing.mode` | Sửa, giữ hay xóa header `X-Forwarded-For` trước khi gửi tới target: `append` (mặc định — thêm IP client của hop cuối), `preserve` (giữ nguyên), `remove` (xóa). |
| `routing.http2.enabled` | Client được kết nối bằng HTTP/2. `true`: client dùng HTTP/2 hoặc HTTP/1.1. `false`: chỉ HTTP/1.1. Mặc định `true`. |
| `waf.fail_open.enabled` | Load balancer có bật AWS WAF vẫn định tuyến request tới target nếu **không chuyển được request tới AWS WAF**. Mặc định `false`. |

> **Lưu ý:** Attribute `routing.http.drop_invalid_header_fields.enabled` được đưa ra để chống **HTTP desync**. Sau đó `routing.http.desync_mitigation_mode` được thêm để bảo vệ toàn diện hơn. **Không bắt buộc dùng cả hai** — chọn cái phù hợp yêu cầu ứng dụng.

## Loại địa chỉ IP

Bạn đặt loại IP mà client dùng để truy cập load balancer (cả internet-facing lẫn internal):

| Loại | Client dùng |
|---|---|
| `ipv4` | Chỉ IPv4 (ví dụ `192.0.2.1`). |
| `dualstack` | IPv4 (ví dụ `192.0.2.1`) và IPv6 (ví dụ `2001:0db8:85a3:0:0:8a2e:0370:7334`). |
| `dualstack-without-public-ipv4` | Chỉ IPv6. |

**Lưu ý:**
- Load balancer giao tiếp với target theo **loại IP của target group**.
- Ở chế độ dualstack, ELB cung cấp bản ghi DNS **AAAA**. Client IPv4 phân giải bản ghi **A**, client IPv6 phân giải bản ghi **AAAA**.
- Truy cập load balancer **internal dualstack** qua IGW **bị chặn**. Truy cập không qua IGW (peering, Transit Gateway, Direct Connect, Site-to-Site VPN) không bị ảnh hưởng.
- **Xác thực của ALB** chỉ hỗ trợ **IPv4** khi kết nối tới Identity Provider (IdP) hoặc endpoint Amazon Cognito. Không có IPv4 public thì load balancer không hoàn tất được xác thực → lỗi **HTTP 500**.

Xem [Cập nhật loại địa chỉ IP](05-update-ip-address-type.md).

## Quản lý địa chỉ IP của ALB

- ALB dùng **Elastic IPv4 public** từ [public IPv4 address pool của EC2](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/using-instance-addressing.html). Các IP này hiển thị trong account qua CLI [`describe-addresses`](https://docs.aws.amazon.com/cli/latest/reference/ec2/describe-addresses.html), API, hoặc mục **Elastic IPs** trên console.
- Mỗi IP gắn với ALB được đánh dấu attribute **`service_managed`** = `"ALB"`.
- Các IP này **thấy được nhưng do dịch vụ ALB quản lý hoàn toàn** — không sửa hay release được. ALB trả IP về pool khi không dùng nữa.
- CloudTrail ghi các API call liên quan tới EIP của ALB, ví dụ `AllocateAddress`, do service principal `elasticloadbalancing.amazonaws.com` thực hiện.

> **Lưu ý:** IP do ALB cấp phát **không tính vào giới hạn EIP** của account.

## IPAM IP address pool

- **IPAM IP address pool** là tập các dải IP liên tục (CIDR) tạo bằng **Amazon VPC IP Address Manager (IPAM)**. Nó giúp tổ chức địa chỉ IPv4 theo nhu cầu routing và bảo mật, và cho phép **mang dải IPv4 public của bạn** lên AWS để dùng với ALB.
- IPAM pool **luôn được ưu tiên** khi khởi chạy EC2 instance và tạo ALB. IP không còn dùng sẽ khả dụng lại ngay.
- Bắt đầu bằng cách tạo IPAM pool. Xem [Bring your IP addresses to IPAM](https://docs.aws.amazon.com/vpc/latest/ipam/tutorials-byoip-ipam.html).

**Lưu ý:**
- **Không hỗ trợ** IPAM IPv6 pool.
- IPAM IPv4 pool **không hỗ trợ** với load balancer **internal** hoặc loại IP `dualstack-without-public-ipv4`.
- Không xóa được IP trong IPAM pool khi load balancer đang dùng nó.
- Khi chuyển sang IPAM pool khác, kết nối hiện có bị đóng theo **HTTP client keepalive duration** của load balancer.
- IPAM pool có thể [share giữa nhiều account](https://docs.aws.amazon.com/vpc/latest/ipam/choose-single-user-or-orgs-ipam.html).
- Không tốn thêm phí khi dùng IPAM pool với load balancer, nhưng có thể có phí IPAM tùy tier.
- Nếu IPAM pool **hết IP**, ELB dùng **IPv4 do AWS quản lý** thay thế — **tốn thêm phí**. Để tránh, thêm dải IP vào pool. Xem [Amazon VPC pricing](https://aws.amazon.com/vpc/pricing/).

## Kết nối của load balancer

Khi xử lý một request, load balancer duy trì **hai kết nối**:
- với **client** → **front-end connection**;
- với **target** → **back-end connection**.

## Cross-zone load balancing

- Với ALB, cross-zone load balancing **luôn bật mặc định** và **không đổi được ở cấp load balancer**. Xem [Cross-zone load balancing](../../docs/02-how-elastic-load-balancing-works.md).
- Có thể **tắt ở cấp target group** — xem [Sửa attribute của target group](../04-target-groups/04-edit-target-group-attributes.md).

## DNS name

Mỗi ALB nhận một DNS name mặc định theo cú pháp `name-id.elb.region.amazonaws.com`, ví dụ `my-load-balancer-1234567890abcdef.elb.us-east-2.amazonaws.com`.

Muốn dùng tên miền riêng: đăng ký tên miền với nhà đăng ký được công nhận, rồi tạo bản ghi DNS trỏ request tới ALB. Ví dụ với Route 53, tạo **alias record** trỏ tới ALB. Xem [Routing traffic to an ELB load balancer](https://docs.aws.amazon.com/Route53/latest/DeveloperGuide/routing-to-elb-load-balancer.html).

ALB có **một IP cho mỗi AZ đã bật** (IP của các node). DNS name phân giải ra các IP này. Ví dụ với tên miền riêng `example.applicationloadbalancer.com`:

Linux hoặc Mac:
```bash
$ dig +short example.applicationloadbalancer.com
```

Windows:
```
C:\> nslookup example.applicationloadbalancer.com
```

ALB cũng có bản ghi DNS cho từng node, dạng `az.name-id.elb.region.amazonaws.com`:

Linux hoặc Mac:
```bash
$ dig +short us-east-2b.my-load-balancer-1234567890abcdef.elb.us-east-2.amazonaws.com
```

Windows:
```
C:\> nslookup us-east-2b.my-load-balancer-1234567890abcdef.elb.us-east-2.amazonaws.com
```

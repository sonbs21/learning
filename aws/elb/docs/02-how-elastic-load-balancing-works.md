# Elastic Load Balancing hoạt động như thế nào

> Nguồn: [How Elastic Load Balancing works](https://docs.aws.amazon.com/elasticloadbalancing/latest/userguide/how-elastic-load-balancing-works.html)

Load balancer nhận traffic đến từ client và định tuyến request tới các **target đã đăng ký** (ví dụ EC2 instance) ở một hoặc nhiều Availability Zone.

- Load balancer giám sát sức khỏe các target và chỉ gửi traffic tới target khỏe mạnh. Khi phát hiện target **không khỏe (unhealthy)**, nó **ngừng** gửi traffic tới target đó; khi target khỏe lại, traffic được **gửi lại**.
- Bạn cấu hình cách load balancer nhận traffic bằng **một hoặc nhiều listener**. **Listener** là tiến trình kiểm tra các yêu cầu kết nối. Listener được cấu hình với:
  - protocol + port cho kết nối **client → load balancer**,
  - protocol + port cho kết nối **load balancer → target**.

**Nội dung:**
- [Availability Zone và load balancer node](#availability-zone-và-load-balancer-node)
- [Định tuyến request](#định-tuyến-request)
- [Scheme của load balancer](#scheme-của-load-balancer)
- [Loại địa chỉ IP](#loại-địa-chỉ-ip)
- [Network MTU của load balancer](#network-mtu-của-load-balancer)

## Availability Zone và load balancer node

- Khi bạn **bật (enable) một AZ** cho load balancer, ELB tạo một **load balancer node** trong AZ đó.
- Target đăng ký ở AZ **không được bật** sẽ **không nhận traffic**.
- Best practice: đảm bảo **mỗi AZ được bật có ít nhất một target** đã đăng ký.
- AWS khuyến nghị bật **nhiều AZ** cho mọi load balancer. **Application Load Balancer bắt buộc bật ít nhất 2 AZ.**
- Nếu một AZ không khả dụng hoặc không còn target khỏe, load balancer chuyển traffic sang target khỏe ở AZ khác.
- Sau khi **tắt** một AZ, các target trong AZ đó **vẫn được đăng ký** nhưng **không nhận traffic**.

### Cross-zone load balancing

Các node của load balancer phân phối request từ client tới các target đã đăng ký:

- **Bật cross-zone:** mỗi node phân phối traffic tới target ở **tất cả** các AZ được bật.
- **Tắt cross-zone:** mỗi node chỉ phân phối traffic tới target **trong AZ của chính nó**.

**Ví dụ** (thuật toán mặc định là round robin): 2 AZ được bật — AZ A có **2** target, AZ B có **8** target. Client gửi request, Route 53 trả về IP của một trong các node → mỗi node nhận **50%** traffic từ client.

| | Mỗi target ở AZ A | Mỗi target ở AZ B |
|---|---|---|
| **Bật** cross-zone | 10% | 10% |
| **Tắt** cross-zone | 25% (50% / 2) | 6,25% (50% / 8) |

Mặc định theo loại load balancer:

- **Application Load Balancer:** cross-zone **luôn bật ở cấp load balancer**, nhưng **có thể tắt ở cấp target group**. Xem [Turn off cross-zone load balancing](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/edit-target-group-attributes.html#cross_zone_console_disable).
- **Network Load Balancer và Gateway Load Balancer:** cross-zone **tắt mặc định**; có thể bật/tắt bất cứ lúc nào sau khi tạo. Xem [Cross-zone load balancing](https://docs.aws.amazon.com/elasticloadbalancing/latest/network/edit-target-group-attributes.html#target-group-cross-zone).
- **Classic Load Balancer:** tùy cách tạo — tạo bằng **API/CLI** thì **tắt mặc định**; tạo bằng **Console** thì **bật mặc định**. Có thể đổi bất cứ lúc nào. Xem [Enable cross-zone load balancing](https://docs.aws.amazon.com/elasticloadbalancing/latest/classic/enable-disable-crosszone-lb.html#enable-cross-zone).

### Zonal shift

**Zonal shift** là tính năng của **Amazon Application Recovery Controller (ARC)**. Chỉ với một thao tác, bạn có thể **chuyển tài nguyên load balancer ra khỏi một AZ đang gặp sự cố**, và tiếp tục hoạt động bằng các AZ khỏe mạnh khác trong cùng Region.

- ARC tạo zonal shift **ngay lập tức**. Các kết nối đang xử lý ở AZ bị ảnh hưởng có thể mất một chút thời gian (thường **tối đa vài phút**) để hoàn tất.
- Xem [How a zonal shift works](https://docs.aws.amazon.com/r53recovery/latest/dg/arc-zonal-shift.how-it-works.html).

Trước khi dùng zonal shift, cần lưu ý:

- Hỗ trợ với **Network Load Balancer**, dù cross-zone bật hay tắt.
- Mỗi lần chỉ zonal shift **một AZ** cho một load balancer, không thể nhiều AZ.
- Khi có nhiều sự cố hạ tầng ảnh hưởng dịch vụ, AWS có thể **chủ động gỡ IP của load balancer theo zone khỏi DNS**. Hãy kiểm tra năng lực (capacity) hiện tại của các AZ trước khi zonal shift.
- Nếu **tắt cross-zone** mà shift IP của một zone đi, AZ bị ảnh hưởng **cũng mất năng lực target**.

Xem thêm [Best practices for zonal shifts](https://docs.aws.amazon.com/r53recovery/latest/dg/route53-arc-best-practices.zonal-shifts.html).

## Định tuyến request

- Trước khi gửi request, client phân giải **DNS name** của load balancer bằng DNS server. DNS name thuộc domain `amazonaws.com` do Amazon quản lý. DNS trả về **một hoặc nhiều địa chỉ IP** — chính là IP của các node của load balancer.
- Với **Network Load Balancer**, ELB tạo **một network interface cho mỗi AZ được bật** → mỗi node có **IP tĩnh**. Khi tạo NLB, bạn có thể gắn thêm **một Elastic IP** cho mỗi network interface.
- Khi traffic thay đổi, ELB tự co giãn load balancer và cập nhật DNS. **TTL của bản ghi DNS là 60 giây**, nên IP có thể được ánh xạ lại nhanh chóng.
- **Client tự chọn** IP nào để gửi request. Node nhận request sẽ chọn **một target khỏe mạnh** và gửi request tới target qua **IP private** của target.

Xem [Routing traffic to an ELB load balancer](https://docs.aws.amazon.com/Route53/latest/DeveloperGuide/routing-to-elb-load-balancer.html).

### Thuật toán định tuyến

**Application Load Balancer** — node nhận request làm như sau:
1. Duyệt các **listener rule theo thứ tự ưu tiên** để chọn rule áp dụng.
2. Chọn target từ target group của rule đó bằng **thuật toán của target group** (mặc định **round robin**). Việc định tuyến **độc lập theo từng target group**, kể cả khi một target nằm trong nhiều target group.

**Network Load Balancer** — node nhận kết nối làm như sau:
1. Chọn target bằng **flow hash** dựa trên: protocol, source IP + port, destination IP + port, TCP sequence number.
2. Mỗi **kết nối TCP** đi tới **một target duy nhất trong suốt vòng đời kết nối**. Các kết nối khác nhau từ cùng một client có thể tới các target khác nhau.

**Gateway Load Balancer** — dùng **5-tuple flow hash** để chọn appliance (thiết bị ảo). Khi flow đã thiết lập, mọi packet của flow luôn tới **cùng một appliance**. Traffic giữa load balancer và appliance dùng giao thức **GENEVE trên port 6081**.

**Classic Load Balancer:**
- Listener **TCP**: thuật toán **round robin**.
- Listener **HTTP/HTTPS**: thuật toán **least outstanding requests** (ít request đang chờ nhất).

### Kết nối HTTP

- **Classic Load Balancer** dùng **kết nối mở sẵn (pre-open)**; **Application Load Balancer thì không**.
- Cả hai đều dùng **connection multiplexing**: request từ nhiều client trên nhiều kết nối front-end có thể được gửi tới một target qua **một kết nối backend duy nhất** → giảm độ trễ và tải cho ứng dụng.
  - Muốn **ngăn multiplexing**: tắt keep-alive bằng header `Connection: close` trong HTTP response.
- Cả hai hỗ trợ **pipelined HTTP** ở kết nối front-end, **không** hỗ trợ ở kết nối backend.

**Application Load Balancer:**
- Method hỗ trợ: `GET`, `HEAD`, `POST`, `PUT`, `DELETE`, `OPTIONS`, `PATCH`.
- Protocol front-end: HTTP/0.9, HTTP/1.0, HTTP/1.1, HTTP/2.
  - **HTTP/2 chỉ dùng được với HTTPS listener**; một kết nối HTTP/2 có thể gửi tới **128 request song song**.
  - Hỗ trợ **nâng cấp lên WebSocket**. Sau khi nâng cấp, **listener routing rule và tích hợp AWS WAF không còn áp dụng**.
- Protocol backend: mặc định **HTTP/1.1**; có thể dùng **HTTP/2 hoặc gRPC** qua cài đặt protocol version. Xem [Protocol version](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/load-balancer-target-groups.html#target-group-protocol-version).
- Keep-alive ở backend được hỗ trợ mặc định. Với request HTTP/1.0 từ client **không có header Host**, load balancer tự tạo header Host chứa **DNS name của load balancer** cho request HTTP/1.1 gửi tới backend.

**Classic Load Balancer:**
- Protocol front-end: HTTP/0.9, HTTP/1.0, HTTP/1.1. Backend dùng HTTP/1.1, keep-alive mặc định.
- Với request HTTP/1.0 không có Host header, header Host được tạo chứa **IP của load balancer node** (khác ALB là DNS name).

### HTTP header

- ALB và CLB tự động thêm các header **`X-Forwarded-For`**, **`X-Forwarded-Proto`** và **`X-Forwarded-Port`** vào request.
- ALB **chuyển hostname trong header Host sang chữ thường** trước khi gửi tới target.
- Với front-end HTTP/2, tên header là chữ thường. Khi gửi tới target qua HTTP/1.1, các header sau được đổi sang dạng hoa-thường: `X-Forwarded-For`, `X-Forwarded-Proto`, `X-Forwarded-Port`, `Host`, `X-Amzn-Trace-Id`, `Upgrade`, `Connection`. Các header khác giữ chữ thường.
- ALB và CLB **tôn trọng header `Connection`** của request từ client khi trả response về client.
- Với HTTP/1.1 có header `Expect: 100-Continue`: load balancer **trả ngay `HTTP/1.1 100 Continue`** mà không kiểm tra `Content-Length`. Header `Expect` **không** được chuyển tới target.
- Với HTTP/2 trên ALB: **không hỗ trợ** `Expect: 100-Continue` — ALB không trả `HTTP/2 100 Continue` và không chuyển header này tới target.

### Giới hạn HTTP header

Đây là **giới hạn cứng**, không thay đổi được (ALB):

| Thành phần | Giới hạn |
|---|---|
| Request line | 16 K |
| Một header | 16 K |
| Toàn bộ response header | 32 K |
| Toàn bộ request header | 64 K |

## Scheme của load balancer

Khi tạo load balancer, bạn chọn **internal** hoặc **internet-facing**.

- **Internet-facing:** node có **IP public**. DNS name được phân giải công khai ra IP public của node → client từ Internet truy cập được.
- **Internal:** node chỉ có **IP private**. DNS name được phân giải **công khai** ra **IP private** của node → chỉ client **có quyền truy cập VPC** của load balancer mới gửi request được.

Cả hai loại đều gửi request tới target qua **IP private** → **target không cần IP public**.

**Ví dụ kiến trúc nhiều tầng (multi-tier):** một load balancer internet-facing đứng trước web server, một load balancer internal đứng trước application server. Web server nhận request từ load balancer internet-facing rồi gửi request tới application server qua load balancer internal. Application server chỉ nhận request từ load balancer internal.

## Loại địa chỉ IP

**Loại IP của load balancer** (client dùng để kết nối tới load balancer):

- **IPv4 only** — client dùng IPv4 public và private. Subnet phải có dải IPv4.
- **Dualstack** — client dùng IPv4 và IPv6 (public và private). Subnet phải có cả dải IPv4 và IPv6.
- **Dualstack without public IPv4** — client dùng IPv6 public/private và IPv4 **private**. Subnet phải có cả hai dải. **Không hỗ trợ với scheme `internal`.**

| Loại load balancer | IPv4 only | Dualstack | Dualstack without public IPv4 |
|---|---|---|---|
| Application Load Balancer | Có | Có | Có |
| Network Load Balancer | Có | Có | Không |
| Gateway Load Balancer | Có | Có | Không |
| Classic Load Balancer | Có | Không | Không |

**Loại IP của target group** (load balancer dùng để gửi request tới target):

- **IPv4 only** — load balancer dùng IPv4 private; target phải đăng ký bằng IPv4 trong target group IPv4.
- **IPv6 only** — load balancer dùng IPv6; target phải có IPv6 trong target group IPv6. **Phải dùng với load balancer dualstack.**

| Protocol của target group | IPv4 only | IPv6 only |
|---|---|---|
| HTTP và HTTPS | Có | Có |
| TCP | Có | Có |
| TLS | Có | Có |
| UDP và TCP_UDP | Có | Có |
| GENEVE | - | - |

## Network MTU của load balancer

- **MTU (Maximum Transmission Unit)** là kích thước packet lớn nhất (tính bằng byte) có thể gửi qua mạng. Traffic qua **internet gateway** có MTU **1500**. Packet lớn hơn sẽ bị **phân mảnh (fragment)**, hoặc bị **drop** nếu cờ *Don't Fragment* được đặt trong IP header.
- **Không cấu hình được** MTU trên node của load balancer. **Jumbo frame (MTU 9001)** là chuẩn cho ALB, NLB và CLB. **Gateway Load Balancer hỗ trợ MTU 8500** — xem [Maximum transmission unit (MTU)](https://docs.aws.amazon.com/elasticloadbalancing/latest/gateway/gateway-load-balancers.html#mtu).
- **Path MTU** là kích thước packet lớn nhất được hỗ trợ trên đường đi giữa hai host. **Path MTU Discovery (PMTUD)** dùng để xác định path MTU — đặc biệt quan trọng khi client hoặc target **không hỗ trợ jumbo frame**.
- Khi packet quá lớn, host nhận hoặc thiết bị trên đường đi sẽ drop packet và trả về thông điệp ICMP:
  `Destination Unreachable: Fragmentation Needed and Don't Fragment was Set (Type 3, Code 4)`.
  Bên gửi khi đó sẽ chia nhỏ payload và gửi lại.
- Nếu packet lớn liên tục bị drop → nhiều khả năng **PMTUD không hoạt động**. Hãy đảm bảo PMTUD hoạt động end-to-end và jumbo frame được bật trên client và target. Xem [Path MTU Discovery](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/network_mtu.html#path_mtu_discovery).

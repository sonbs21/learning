# Sửa attribute của ALB

> Nguồn: [Edit attributes for your Application Load Balancer](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/edit-load-balancer-attributes.html)

Sau khi tạo ALB, bạn có thể sửa attribute của nó.

**Nội dung:**
- [Connection idle timeout](#connection-idle-timeout)
- [HTTP client keepalive duration](#http-client-keepalive-duration)
- [Deletion protection](#deletion-protection)
- [Desync mitigation mode](#desync-mitigation-mode)
- [Host header preservation](#host-header-preservation)

## Connection idle timeout

**Connection idle timeout** là khoảng thời gian một kết nối client hoặc target **không hoạt động** (không gửi/nhận dữ liệu) trước khi load balancer đóng kết nối.

- Để thao tác dài như upload file hoàn tất, gửi **ít nhất 1 byte** trước khi hết mỗi chu kỳ idle timeout, và tăng idle timeout nếu cần.
- **Khuyến nghị:** đặt idle timeout của **ứng dụng lớn hơn** idle timeout của load balancer. Nếu không, khi ứng dụng đóng kết nối TCP tới load balancer không đúng cách, load balancer có thể gửi request tới ứng dụng **trước khi** nhận gói báo kết nối đã đóng → load balancer trả **HTTP 502 Bad Gateway** cho client.
- ALB **không hỗ trợ HTTP/2 PING frame**; chúng **không reset** idle timeout.
- **Mặc định: 60 giây.**

### Console
1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
2. Trong thanh điều hướng, chọn **Load Balancers**.
3. Chọn load balancer.
4. Ở tab **Attributes**, chọn **Edit**.
5. Ở **Traffic configuration**, nhập giá trị **Connection idle timeout**. Khoảng hợp lệ: **1–4000 giây**.
6. Chọn **Save changes**.

### AWS CLI
Dùng lệnh [`modify-load-balancer-attributes`](https://docs.aws.amazon.com/cli/latest/reference/elbv2/modify-load-balancer-attributes.html) với attribute `idle_timeout.timeout_seconds` (1–4000 giây):

```bash
aws elbv2 modify-load-balancer-attributes \
    --load-balancer-arn load-balancer-arn \
    --attributes "Key=idle_timeout.timeout_seconds,Value=120"
```

### CloudFormation
Cập nhật resource [`AWS::ElasticLoadBalancingV2::LoadBalancer`](https://docs.aws.amazon.com/AWSCloudFormation/latest/TemplateReference/aws-resource-elasticloadbalancingv2-loadbalancer.html) với attribute `idle_timeout.timeout_seconds`:

```yaml
Resources:
  myLoadBalancer:
    Type: 'AWS::ElasticLoadBalancingV2::LoadBalancer'
    Properties:
      Name: my-alb
      Type: application
      Scheme: internal
      Subnets: 
        - !Ref subnet-AZ1
        - !Ref subnet-AZ2
      SecurityGroups: 
        - !Ref mySecurityGroup
      LoadBalancerAttributes: 
        - Key: "idle_timeout.timeout_seconds"
          Value: "120"
```

## HTTP client keepalive duration

**HTTP client keepalive duration** là thời gian **tối đa** ALB duy trì một kết nối HTTP persistent với client. Hết thời gian này, ALB **nhận thêm một request** rồi trả response **đóng kết nối một cách êm (graceful)**:
- Client **HTTP 1.x**: load balancer gửi header `Connection: close`.
- Client **HTTP/2**: load balancer gửi frame `GOAWAY`.

**Giới hạn:**
- Mặc định **3600 giây (1 giờ)**.
- **Không tắt được**, không đặt thấp hơn **60 giây**.
- Tối đa **604800 giây (7 ngày)**.
- Thời gian bắt đầu tính **khi kết nối HTTP được thiết lập lần đầu**, vẫn chạy trong lúc không có traffic, và chỉ reset khi có kết nối mới.

Khi traffic được chuyển khỏi một AZ bị suy giảm bằng zonal shift hoặc zonal autoshift, client có kết nối đang mở có thể **tiếp tục gửi request tới vị trí bị suy giảm** cho tới khi kết nối lại. Để phục hồi nhanh hơn, cân nhắc **giảm keepalive**. Xem [Limit the time that clients stay connected to your endpoints](https://docs.aws.amazon.com/r53recovery/latest/dg/route53-arc-best-practices.zonal-shifts.html#arc-zonal-shift.existing-connections).

> **Lưu ý:** Khi load balancer chuyển loại IP của ALB sang `dualstack-without-public-ipv4`, nó **chờ mọi kết nối đang hoạt động hoàn tất**. Để rút ngắn thời gian chuyển, cân nhắc giảm HTTP client keepalive duration.

ALB gán giá trị keepalive **lúc kết nối ban đầu**. Khi bạn cập nhật, có thể tồn tại đồng thời các kết nối với giá trị khác nhau: **kết nối cũ giữ giá trị cũ**, **kết nối mới nhận giá trị mới**.

### Console
1. Mở Amazon EC2 console, chọn **Load Balancers**, chọn load balancer.
2. Ở tab **Attributes**, chọn **Edit**.
3. Ở **Traffic configuration**, nhập **HTTP client keepalive duration**. Khoảng hợp lệ: **60–604800 giây**.
4. Chọn **Save changes**.

### AWS CLI
Dùng `modify-load-balancer-attributes` với attribute `client_keep_alive.seconds` (60–604800 giây):

```bash
aws elbv2 modify-load-balancer-attributes \
    --load-balancer-arn load-balancer-arn \
    --attributes "Key=client_keep_alive.seconds,Value=7200"
```

### CloudFormation

```yaml
Resources:
  myLoadBalancer:
    Type: 'AWS::ElasticLoadBalancingV2::LoadBalancer'
    Properties:
      Name: my-alb
      Type: application
      Scheme: internal
      Subnets: 
        - !Ref subnet-AZ1
        - !Ref subnet-AZ2
      SecurityGroups: 
        - !Ref mySecurityGroup
      LoadBalancerAttributes: 
        - Key: "client_keep_alive.seconds"
          Value: "7200"
```

## Deletion protection

- Ngăn **vô tình xóa** load balancer.
- **Mặc định: tắt.**
- Nếu bật, phải **tắt trước** khi xóa load balancer.

### Console
1. Mở Amazon EC2 console, chọn **Load Balancers**, chọn load balancer.
2. Ở tab **Attributes**, chọn **Edit**.
3. Ở **Protection**, bật hoặc tắt **Deletion protection**.
4. Chọn **Save changes**.

### AWS CLI
Dùng `modify-load-balancer-attributes` với attribute `deletion_protection.enabled`:

```bash
aws elbv2 modify-load-balancer-attributes \
    --load-balancer-arn load-balancer-arn \
    --attributes "Key=deletion_protection.enabled,Value=true"
```

### CloudFormation

```yaml
Resources:
  myLoadBalancer:
    Type: 'AWS::ElasticLoadBalancingV2::LoadBalancer'
    Properties:
      Name: my-alb
      Type: application
      Scheme: internal
      Subnets: 
        - !Ref subnet-AZ1
        - !Ref subnet-AZ2
      SecurityGroups: 
        - !Ref mySecurityGroup
      LoadBalancerAttributes: 
        - Key: "deletion_protection.enabled"
          Value: "true"
```

## Desync mitigation mode

- Bảo vệ ứng dụng khỏi vấn đề do **HTTP desync**. ALB **phân loại từng request theo mức đe dọa**, cho phép request an toàn và giảm thiểu rủi ro theo mode đã chọn.
- Các mode: **monitor**, **defensive**, **strictest**.
- **Mặc định: defensive** — giảm thiểu bền vững HTTP desync mà vẫn giữ tính sẵn sàng của ứng dụng.
- Mode **strictest** đảm bảo ứng dụng chỉ nhận request tuân thủ [RFC 7230](https://tools.ietf.org/html/rfc7230).
- Thư viện **http_desync_guardian** phân tích request HTTP để ngăn tấn công HTTP desync. Xem [HTTP Desync Guardian](https://github.com/aws/http-desync-guardian) trên GitHub.

**Phân loại:**
- **Compliant** — tuân thủ RFC 7230, không có mối đe dọa bảo mật nào đã biết.
- **Acceptable** — không tuân thủ RFC 7230, nhưng không có mối đe dọa đã biết.
- **Ambiguous** — không tuân thủ RFC 7230 và **có rủi ro**, vì các web server và proxy khác nhau có thể xử lý nó khác nhau.
- **Severe** — rủi ro bảo mật cao. Load balancer **chặn** request, trả **400** cho client và **đóng kết nối client**.

Nếu request không tuân thủ RFC 7230, load balancer tăng metric **`DesyncMitigationMode_NonCompliant_Request_Count`** — xem [CloudWatch metric](../05-monitoring/02-cloudwatch-metrics.md). Phân loại của từng request xuất hiện trong **access log**; nếu không tuân thủ, log có thêm **mã lý do phân loại** — xem [Access log](../05-monitoring/03-access-logs/01-access-logs.md).

Bảng cách ALB xử lý request theo mode và phân loại:

| Phân loại | Monitor | Defensive | Strictest |
|---|---|---|---|
| Compliant | Cho phép | Cho phép | Cho phép |
| Acceptable | Cho phép | Cho phép | **Chặn** |
| Ambiguous | Cho phép | Cho phép¹ | **Chặn** |
| Severe | Cho phép | **Chặn** | **Chặn** |

¹ Định tuyến request nhưng **đóng kết nối client và target**. Có thể **tốn thêm phí** nếu load balancer nhận nhiều request Ambiguous ở mode Defensive, vì số kết nối mới mỗi giây tăng làm tăng **LCU** dùng mỗi giờ. Dùng metric `NewConnectionCount` để so sánh số kết nối mới giữa mode Monitor và Defensive.

### Console
1. Mở Amazon EC2 console, chọn **Load Balancers**, chọn load balancer.
2. Ở tab **Attributes**, chọn **Edit**.
3. Ở **Traffic configuration** > **Packet handling**, chọn **Desync mitigation mode**: **Defensive**, **Strictest** hoặc **Monitor**.
4. Chọn **Save changes**.

### AWS CLI
Dùng `modify-load-balancer-attributes` với attribute `routing.http.desync_mitigation_mode` (`monitor`, `defensive`, `strictest`; mặc định `defensive`):

```bash
aws elbv2 modify-load-balancer-attributes \
    --load-balancer-arn load-balancer-arn \
    --attributes "Key=routing.http.desync_mitigation_mode,Value=monitor"
```

### CloudFormation

```yaml
Resources:
  myLoadBalancer:
    Type: 'AWS::ElasticLoadBalancingV2::LoadBalancer'
    Properties:
      Name: my-alb
      Type: application
      Scheme: internal
      Subnets: 
        - !Ref subnet-AZ1
        - !Ref subnet-AZ2
      SecurityGroups: 
        - !Ref mySecurityGroup
      LoadBalancerAttributes: 
        - Key: "routing.http.desync_mitigation_mode"
          Value: "monitor"
```

## Host header preservation

- Khi bật **Preserve host header**, ALB **giữ nguyên header `Host`** và gửi tới target **không sửa đổi**.
- Nếu nhận **nhiều header `Host`**, ALB giữ **tất cả**.
- Listener rule chỉ áp dụng cho **header `Host` đầu tiên**.

Khi **không bật** (mặc định):
- **Listener port không mặc định** (khác 80/443): port được **nối vào** header Host nếu client chưa thêm. Ví dụ `Host: www.example.com` thành `Host: www.example.com:8080` nếu listener port là 8080.
- **Listener port mặc định** (80/443): port **không được nối** vào header Host gửi đi; port có sẵn trong header Host đến **bị xóa**.

| Tình huống | Request mẫu | Host trong request | Tắt preservation (mặc định) | Bật preservation |
|---|---|---|---|---|
| Gửi trên listener HTTP/HTTPS mặc định | `GET /index.html HTTP/1.1` `Host: example.com` | example.com | example.com | example.com |
| Gửi trên listener HTTP mặc định, Host có port (80 hoặc 443) | `GET /index.html HTTP/1.1` `Host: example.com:80` | example.com:80 | example.com | example.com:80 |
| Request có absolute path | `GET https://dns_name/index.html HTTP/1.1` `Host: example.com` | example.com | dns_name | example.com |
| Gửi trên listener port không mặc định (ví dụ 8080) | `GET /index.html HTTP/1.1` `Host: example.com` | example.com | example.com:8080 | example.com |
| Gửi trên port không mặc định, Host có port (ví dụ 8080) | `GET /index.html HTTP/1.1` `Host: example.com:8080` | example.com:8080 | example.com:8080 | example.com:8080 |

### Console
1. Mở Amazon EC2 console, chọn **Load Balancers**, chọn load balancer.
2. Ở tab **Attributes**, chọn **Edit**.
3. Ở **Packet handling**, bật **Preserve host header**.
4. Chọn **Save changes**.

### AWS CLI
Dùng `modify-load-balancer-attributes` với attribute `routing.http.preserve_host_header.enabled` = `true`:

```bash
aws elbv2 modify-load-balancer-attributes \
    --load-balancer-arn load-balancer-arn \
    --attributes "Key=routing.http.preserve_host_header.enabled,Value=true"
```

### CloudFormation

```yaml
Resources:
  myLoadBalancer:
    Type: 'AWS::ElasticLoadBalancingV2::LoadBalancer'
    Properties:
      Name: my-alb
      Type: application
      Scheme: internal
      Subnets: 
        - !Ref subnet-AZ1
        - !Ref subnet-AZ2
      SecurityGroups: 
        - !Ref mySecurityGroup
      LoadBalancerAttributes: 
        - Key: "routing.http.preserve_host_header.enabled"
          Value: "true"
```

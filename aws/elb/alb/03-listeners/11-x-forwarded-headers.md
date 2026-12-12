# HTTP header và ALB

> Nguồn: [HTTP headers and Application Load Balancers](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/x-forwarded-headers.html)

- HTTP header được **thêm tự động**. Mỗi trường header là cặp tên–giá trị cách nhau bằng dấu hai chấm, các trường phân tách bằng **CR** và **LF**.
- Các trường header chuẩn được định nghĩa trong [RFC 2616, Message Headers](https://datatracker.ietf.org/doc/html/rfc2616).
- Một số header không chuẩn, được ứng dụng dùng rộng rãi, có prefix **`X-Forwarded`**. ALB hỗ trợ 3 header: **`X-Forwarded-For`**, **`X-Forwarded-Proto`**, **`X-Forwarded-Port`**.

Xem thêm [Request routing](https://docs.aws.amazon.com/elasticloadbalancing/latest/userguide/how-elastic-load-balancing-works.html#request-routing).

## X-Forwarded-For

- Dùng để biết **IP của client** khi đi qua load balancer HTTP/HTTPS. Vì load balancer đứng giữa client và server, access log của server **chỉ chứa IP của load balancer** nếu không dùng header này.
- Điều khiển bằng attribute **`routing.http.xff_header_processing.mode`** — sửa, giữ, hoặc xóa header trước khi ALB gửi request tới target. Giá trị: `append`, `preserve`, `remove`. Mặc định **`append`**.

> **Quan trọng:** Dùng header `X-Forwarded-For` **thận trọng** vì rủi ro bảo mật. Các mục trong header chỉ đáng tin nếu được thêm bởi các hệ thống được bảo mật đúng cách trong mạng.

### Append
- **Mode mặc định.** ALB lưu IP client vào `X-Forwarded-For` và chuyển tới server.
- Request gốc **không có** header → ALB **tạo mới** với giá trị là IP client.
- Header **đã có** → ALB **nối thêm** IP client. Header có thể chứa nhiều IP cách nhau bằng dấu phẩy.

```
X-Forwarded-For: client-ip-address
```

Ví dụ client IPv4 `203.0.113.7`:
```
X-Forwarded-For: 203.0.113.7
```

Ví dụ client IPv6 `2001:DB8::21f:5bff:febf:ce22:8a2e`:
```
X-Forwarded-For: 2001:DB8::21f:5bff:febf:ce22:8a2e
```

**Giữ port của client:** khi attribute **`routing.http.xff_client_port.enabled`** bật, header chứa thêm **port của client**, nối sau IP bằng dấu hai chấm:

```
IPv4 -- X-Forwarded-For: client-ip-address:client-port-number
```
```
IPv6 -- X-Forwarded-For: [client-ip-address]:client-port-number
```

Với IPv6, khi ALB nối IP client vào header có sẵn, nó đặt địa chỉ trong **ngoặc vuông**.

Ví dụ IPv4 `12.34.56.78`, port `8080`:
```
X-Forwarded-For: 12.34.56.78:8080
```

Ví dụ IPv6 `2001:db8:85a3:8d3:1319:8a2e:370:7348`, port `8080`:
```
X-Forwarded-For: [2001:db8:85a3:8d3:1319:8a2e:370:7348]:8080
```

### Preserve
ALB **không sửa** header `X-Forwarded-For` trước khi gửi tới target.

### Remove
ALB **xóa** header `X-Forwarded-For` trước khi gửi tới target.

> Nếu `routing.http.xff_client_port.enabled` bật mà mode là `preserve` hoặc `remove`, ALB **bỏ qua** việc giữ port client: giữ nguyên header (`preserve`) hoặc xóa nó (`remove`).

**Bảng ví dụ** (IP của hop cuối là `127.0.0.1`):

| Request | Ví dụ | append | preserve | remove |
|---|---|---|---|---|
| Không có header XFF | `GET /index.html HTTP/1.1`<br>`Host: example.com` | `X-Forwarded-For: 127.0.0.1` | Không có | Không có |
| Có header XFF với một IP | `GET /index.html HTTP/1.1`<br>`Host: example.com`<br>`X-Forwarded-For: 127.0.0.4` | `X-Forwarded-For: 127.0.0.4, 127.0.0.1` | `X-Forwarded-For: 127.0.0.4` | Không có |
| Có header XFF với nhiều IP | `GET /index.html HTTP/1.1`<br>`Host: example.com`<br>`X-Forwarded-For: 127.0.0.4, 127.0.0.8` | `X-Forwarded-For: 127.0.0.4, 127.0.0.8, 127.0.0.1` | `X-Forwarded-For: 127.0.0.4, 127.0.0.8` | Không có |

### Console
1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
2. Trong thanh điều hướng, chọn **Load Balancers**, chọn load balancer.
3. Ở tab **Attributes**, chọn **Edit**.
4. Ở **Traffic configuration** > **Packet handling**, mục **X-Forwarded-For header**, chọn **Append** (mặc định), **Preserve** hoặc **Remove**.
5. Chọn **Save changes**.

### AWS CLI
Dùng lệnh [`modify-load-balancer-attributes`](https://docs.aws.amazon.com/cli/latest/reference/elbv2/modify-load-balancer-attributes.html) với attribute `routing.http.xff_header_processing.mode`:

```bash
aws elbv2 modify-load-balancer-attributes \
    --load-balancer-arn load-balancer-arn \
    --attributes "Key=routing.http.xff_header_processing.mode,Value=preserve"
```

### CloudFormation
Cập nhật resource [`AWS::ElasticLoadBalancingV2::LoadBalancer`](https://docs.aws.amazon.com/AWSCloudFormation/latest/TemplateReference/aws-resource-elasticloadbalancingv2-loadbalancer.html):

```yaml
Resources:
  myLoadBalancer:
    Type: AWS::ElasticLoadBalancingV2::LoadBalancer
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
        - Key: "routing.http.xff_header_processing.mode"
          Value: "preserve"
```

## X-Forwarded-Proto

- Cho biết **protocol** (HTTP hoặc HTTPS) mà client dùng để kết nối tới load balancer. Access log của server chỉ ghi protocol giữa load balancer và server, không ghi protocol phía client.
- ALB lưu protocol phía client vào header này và chuyển tới server. Ứng dụng dùng nó để **render redirect tới đúng URL**.

```
X-Forwarded-Proto: originatingProtocol
```

Ví dụ request client gửi qua HTTPS:
```
X-Forwarded-Proto: https
```

## X-Forwarded-Port

Cho biết **port đích** mà client dùng để kết nối tới load balancer.

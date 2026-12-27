# Terminate TLS bằng ACM certificate

> Nguồn: [Terminate TLS with an ACM certificate](https://docs.aws.amazon.com/elasticloadbalancing/latest/elbproxy/tls-acm-certificate.html)

Với ELB for Envoy, bạn có thể **terminate TLS** trên proxy bằng certificate từ **AWS Certificate Manager (ACM)**:
1. **Gắn (associate)** certificate với proxy.
2. Cập nhật cấu hình proxy để listener **tham chiếu certificate bằng ARN**.

Proxy cung cấp certificate **lúc runtime**, nên bạn **không phải nhúng private key** vào cấu hình.

## Điều kiện tiên quyết

- Một certificate trong ACM, **cùng account và Region** với proxy.
- ARN của proxy đang tồn tại.
- Quyền gọi **`acm:CreateCertificateRelation`** trên certificate. ELB for Envoy gắn certificate **bằng credential của bạn**.

## Gắn certificate

Gắn bằng Console hoặc AWS CLI. **Không gắn được bằng CloudFormation.** Liên kết bắt đầu ở trạng thái **`associate-in-progress`**. Khi trạng thái là **`active`**, certificate sẵn sàng cho proxy và bạn có thể tham chiếu nó trong cấu hình.

### Console
1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
2. Trong thanh điều hướng, chọn **Proxies**.
3. Chọn proxy cần cập nhật để mở trang chi tiết.
4. Chọn tab **Certificates**.
5. Chọn **Associate certificates**.
6. Trong bảng **Certificates**, chọn các certificate cần gắn.
7. Chọn **Save changes**.

Xác nhận certificate xuất hiện trong mục **Already-associated certificates** của tab **Certificates**.

### AWS CLI

```bash
aws elb-proxy associate-certificate \
  --proxy-identifier <proxy-arn> \
  --certificate-identifier arn:aws:acm:us-east-1:123456789012:certificate/11111111-2222-3333-4444-555555555555
```

Thay `<proxy-arn>` và ARN certificate mẫu bằng giá trị của bạn.

Kiểm tra trạng thái liên kết bằng `list-certificate-associations` cho tới khi là `active`:

```bash
aws elb-proxy list-certificate-associations --proxy-identifier <proxy-arn>
```

Response liệt kê từng liên kết certificate và trạng thái của nó.

## Tham chiếu certificate trong listener

Khi liên kết đã `active`, tham chiếu certificate trong `DownstreamTlsContext` của listener. Đặt tên certificate **bằng ARN** trong `common_tls_context.tls_certificate_sds_secret_configs`. Vì ELB for Envoy cung cấp certificate, entry này **không có `sds_config`**.

```yaml
transport_socket:
  name: envoy.transport_sockets.tls
  typed_config:
    "@type": type.googleapis.com/envoy.extensions.transport_sockets.tls.v3.DownstreamTlsContext
    common_tls_context:
      tls_certificate_sds_secret_configs:
      - name: "arn:aws:acm:us-east-1:123456789012:certificate/11111111-2222-3333-4444-555555555555"
```

Thay ARN mẫu bằng ARN certificate đã gắn. Sau khi sửa listener, áp dụng cấu hình mới — xem [Cập nhật cấu hình proxy](05-envoy-configuration/03-update-proxy-configuration.md).

## Cấu hình mẫu đầy đủ

Cấu hình sau lắng nghe trên **port 443**, terminate TLS bằng ACM certificate, và trả về một chuỗi cố định. **Gắn certificate vào proxy trước khi áp dụng cấu hình.**

```yaml
admin:
  address:
    socket_address:
      address: 127.0.0.1
      port_value: 9901

static_resources:
  listeners:
  - name: https_listener
    address:
      socket_address:
        address: 0.0.0.0
        port_value: 443
    filter_chains:
    - transport_socket:
        name: envoy.transport_sockets.tls
        typed_config:
          "@type": type.googleapis.com/envoy.extensions.transport_sockets.tls.v3.DownstreamTlsContext
          common_tls_context:
            tls_certificate_sds_secret_configs:
            - name: "arn:aws:acm:us-east-1:123456789012:certificate/11111111-2222-3333-4444-555555555555"
      filters:
      - name: envoy.filters.network.http_connection_manager
        typed_config:
          "@type": type.googleapis.com/envoy.extensions.filters.network.http_connection_manager.v3.HttpConnectionManager
          stat_prefix: ingress_https
          route_config:
            name: local_route
            virtual_hosts:
            - name: local_service
              domains: ["*"]
              routes:
              - match:
                  prefix: "/"
                direct_response:
                  status: 200
                  body:
                    inline_string: "Your proxy is running with an ACM certificate\n"
          http_filters:
          - name: envoy.filters.http.router
            typed_config:
              "@type": type.googleapis.com/envoy.extensions.filters.http.router.v3.Router
```

## Kiểm tra certificate

Gửi request cho một domain có trong certificate bằng lệnh `curl` sau. Tùy chọn `--connect-to` gửi request tới proxy **mà không cần thay đổi DNS**:

```bash
curl -v --connect-to www.example.com:443:<proxy-dns-name>:443 https://www.example.com/
```

Thay `www.example.com` bằng domain trong certificate, `<proxy-dns-name>` bằng `dnsName` của proxy (lấy từ `get-proxy`).

Output hiển thị certificate mà proxy trả về và response:

```
* Server certificate:
*   subject: CN=www.example.com
*   subjectAltName: "www.example.com" matches cert's "www.example.com"
< HTTP/1.1 200 OK
< content-length: 46
< content-type: text/plain
< server: envoy
Your proxy is running with an ACM certificate
```

## Gỡ certificate

Khi không còn cần certificate trên proxy, gỡ bằng Console hoặc AWS CLI. **Không gỡ được bằng CloudFormation.**

### Console
1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
2. Trong thanh điều hướng, chọn **Proxies**.
3. Chọn proxy cần cập nhật để mở trang chi tiết.
4. Chọn tab **Certificates**.
5. Chọn các certificate cần gỡ (chọn được nhiều).
6. Chọn **Disassociate**.
7. Trong hộp thoại xác nhận:
   - Nếu chọn **một** certificate: chọn **Disassociate**.
   - Nếu chọn **nhiều** certificate: nhập **confirm** rồi chọn **Disassociate**.

Console gỡ từng certificate và hiển thị cái nào thành công, cái nào thất bại.

### AWS CLI

```bash
aws elb-proxy disassociate-certificate \
  --proxy-identifier <proxy-arn> \
  --certificate-identifier <certificate-arn>
```

Thay `<proxy-arn>` và `<certificate-arn>` (ARN certificate cần gỡ).

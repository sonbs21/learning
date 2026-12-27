# Gọi Lambda function từ proxy

> Nguồn: [Invoke Lambda functions from a proxy](https://docs.aws.amazon.com/elasticloadbalancing/latest/elbproxy/invoke-lambda.html)

Bạn có thể cấu hình Envoy gọi **AWS Lambda function** bằng filter **`envoy.filters.http.aws_lambda`**. Proxy định tuyến request khớp tới một cluster trỏ tới Lambda endpoint, và Envoy **ký mỗi lần gọi** bằng credential của **proxy role**.

Ví dụ sau lắng nghe trên port 80:
- request tới `/lambda` → gọi `my-function`,
- request tới `/other` → gọi `my-other-function`,
- mọi request khác → nhận phản hồi `healthy` **mà không gọi function**.

## Điều kiện tiên quyết

- Một hoặc nhiều Lambda function và **ARN** của từng function.
- Proxy role có identity policy cho phép **`lambda:InvokeFunction`** trên từng function. Xem [Quyền](#quyền).
- **Kết nối mạng** từ subnet của proxy tới Lambda endpoint. Xem [Mạng](#mạng).

## Cấu hình filter aws_lambda

Cấu hình Envoy sau gọi Lambda function cho request khớp route `/lambda` và `/other`:

```yaml
static_resources:
  listeners:
    - name: listener_0
      address:
        socket_address:
          address: "::"
          port_value: 80
          ipv4_compat: true
      filter_chains:
        - filters:
            - name: envoy.filters.network.http_connection_manager
              typed_config:
                "@type": type.googleapis.com/envoy.extensions.filters.network.http_connection_manager.v3.HttpConnectionManager
                stat_prefix: ingress_http
                route_config:
                  name: local_route
                  virtual_hosts:
                    - name: local_service
                      domains: ["*"]
                      routes:
                        - match:
                            prefix: "/lambda"
                          route:
                            cluster: lambda_egress_gateway
                        - match:
                            prefix: "/other"
                          route:
                            cluster: lambda_egress_gateway
                          typed_per_filter_config:
                            envoy.filters.http.aws_lambda:
                              "@type": type.googleapis.com/envoy.extensions.filters.http.aws_lambda.v3.PerRouteConfig
                              invoke_config:
                                arn: "arn:aws:lambda:us-east-1:123456789012:function:my-other-function"
                                payload_passthrough: false
                        - match:
                            prefix: "/"
                          direct_response:
                            status: 200
                            body:
                              inline_string: "healthy"
                http_filters:
                  - name: envoy.filters.http.aws_lambda
                    typed_config:
                      "@type": type.googleapis.com/envoy.extensions.filters.http.aws_lambda.v3.Config
                      arn: "arn:aws:lambda:us-east-1:123456789012:function:my-function"
                      payload_passthrough: false
                  - name: envoy.filters.http.router
                    typed_config:
                      "@type": type.googleapis.com/envoy.extensions.filters.http.router.v3.Router
  clusters:
    - name: lambda_egress_gateway
      type: LOGICAL_DNS
      dns_lookup_family: V4_ONLY
      connect_timeout: 5s
      lb_policy: ROUND_ROBIN
      metadata:
        filter_metadata:
          com.amazonaws.lambda:
            egress_gateway: true
      load_assignment:
        cluster_name: lambda_egress_gateway
        endpoints:
          - lb_endpoints:
              - endpoint:
                  address:
                    socket_address:
                      address: "lambda.us-east-1.amazonaws.com"
                      port_value: 443
      transport_socket:
        name: envoy.transport_sockets.tls
        typed_config:
          "@type": type.googleapis.com/envoy.extensions.transport_sockets.tls.v3.UpstreamTlsContext
          sni: "lambda.us-east-1.amazonaws.com"
          common_tls_context:
            validation_context:
              trusted_ca:
                filename: /etc/ssl/certs/ca-certificates.crt
```

- Thay các ARN mẫu `arn:aws:lambda:us-east-1:123456789012:function:my-function` và `...:my-other-function` bằng ARN function của bạn.
- Thay `lambda.us-east-1.amazonaws.com` bằng Lambda endpoint của Region chứa function.

## Credential

Envoy ký mỗi lần gọi Lambda bằng credential của **proxy role** mà ELB for Envoy cung cấp cho proxy.

> ⚠️ **Quan trọng:** **Không** đặt `credentials` hoặc `credentials_profile` trong cấu hình filter `aws_lambda` hoặc trong `invoke_config` của route. Đặt một trong hai sẽ khiến Envoy ký bằng credential khác thay vì credential của proxy role.

## Quyền

Identity policy của proxy role phải cho phép `lambda:InvokeFunction` trên mọi function mà cấu hình gọi. Thêm statement sau vào policy của proxy role:

```json
{
    "Effect": "Allow",
    "Action": "lambda:InvokeFunction",
    "Resource": [
        "arn:aws:lambda:us-east-1:123456789012:function:my-function",
        "arn:aws:lambda:us-east-1:123456789012:function:my-other-function"
    ]
}
```

Thay các ARN trong `Resource` bằng ARN function của bạn. Các quyền khác và trust policy của role: xem [Tạo proxy role](../02-set-up.md#tạo-proxy-role).

## Lambda cluster

- Cluster gửi request tới Lambda **phải mang filter metadata** `com.amazonaws.lambda` với `egress_gateway: true`. **Thiếu metadata này**, filter `aws_lambda` **không gọi function** cho request được route tới cluster.
- Route `/` không có cluster nên request của nó **không bao giờ gọi function**.
- Cluster kết nối tới `lambda.<region>.amazonaws.com` trên **port 443 qua TLS**, và xác minh certificate của endpoint bằng **CA bundle** tại `/etc/ssl/certs/ca-certificates.crt`.

## Mạng

Proxy kết nối tới Lambda endpoint từ subnet của nó. Subnet phải có **route** tới `lambda.<region>.amazonaws.com`, và security group của proxy phải cho phép **outbound HTTPS (TCP 443)** tới đó.

## Response

- Với `payload_passthrough: false`, function trả về một **JSON object**, và Envoy dùng `statusCode`, `headers`, `body` làm status code, header và body của HTTP response. Ví dụ, function trả về object sau sinh ra response `200` với body `Hello from Lambda`:

  ```json
  {
      "statusCode": 200,
      "headers": {"content-type": "text/plain"},
      "body": "Hello from Lambda"
  }
  ```

- Khi Lambda trả lỗi, Envoy trả **nguyên vẹn** response của Lambda cho client. Ví dụ, nếu proxy role thiếu quyền `lambda:InvokeFunction`, client nhận response **`403`** của Lambda, trong đó nêu tên proxy role là bên gọi.

## Áp dụng và kiểm tra cấu hình

Sau khi thêm filter, cluster và quyền, áp dụng cấu hình cho proxy:
- Proxy có sẵn: xem [Cập nhật cấu hình proxy](03-update-proxy-configuration.md).
- Đặt cấu hình khi tạo proxy: xem [Tạo proxy](../04-proxies/03-create-proxy.md).

**Kiểm tra proxy gọi được function:**
1. Gửi HTTP request tới một route đã cấu hình, ví dụ `/lambda`, qua proxy.
2. Xác nhận response đến từ function.
3. Gửi request tới route `/` và xác nhận nó trả về `healthy` mà không gọi function.

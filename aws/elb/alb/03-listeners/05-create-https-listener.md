# Tạo HTTPS listener cho ALB

> Nguồn: [Create an HTTPS listener for your Application Load Balancer](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/create-https-listener.html)

- Listener kiểm tra yêu cầu kết nối. Bạn định nghĩa listener khi tạo load balancer và có thể thêm bất kỳ lúc nào.
- Để tạo HTTPS listener, phải triển khai **ít nhất một SSL server certificate** trên load balancer — xem [SSL certificate](03-ssl-certificates.md). Load balancer dùng server certificate để **terminate front-end connection** rồi **giải mã** request từ client trước khi gửi tới target.
- Phải chỉ định **security policy** để thương lượng kết nối an toàn giữa client và load balancer — xem [Security policy](04-security-policies.md).
- Nếu cần chuyển traffic mã hóa tới target **mà load balancer không giải mã**, tạo **Network Load Balancer** hoặc **Classic Load Balancer** với **TCP listener port 443**.

Tạo HTTP listener: xem [Tạo HTTP listener](02-create-http-listener.md).

## Điều kiện tiên quyết

- Để thêm action forward vào default rule, phải có target group khả dụng — xem [Tạo target group](../04-target-groups/02-create-target-group.md).
- Có thể dùng cùng target group ở nhiều listener, nhưng các listener phải **cùng load balancer**; target group không được dùng bởi listener của load balancer khác.
- ALB **không hỗ trợ key ED25519**.

## Thêm HTTPS listener

- Cấu hình listener với protocol và port cho kết nối client → load balancer — xem [Cấu hình listener](01-listeners.md#cấu-hình-listener).
- Secure listener phải có **security policy** và **certificate**. Thêm certificate vào certificate list: xem [Thêm certificate](06-update-https-listener.md#thêm-certificate-vào-certificate-list).
- Phải cấu hình **default rule**; có thể thêm rule khác sau — xem [Listener rule](07-listener-rules/01-listener-rules.md).

### Console
1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
2. Trong thanh điều hướng, chọn **Load Balancers**.
3. Chọn load balancer.
4. Ở tab **Listeners and rules**, chọn **Add listener**.
5. Ở **Protocol**, chọn **HTTPS**. Giữ port mặc định hoặc nhập port khác.
6. (Tùy chọn) Ở **Pre-routing action**, chọn:
   - **Authenticate user** — chọn identity provider và nhập thông tin. Xem [Xác thực người dùng](09-user-authentication.md).
   - **Validate token** — nhập JWKS endpoint, issuer và các claim bổ sung. Xem [JWT verification](10-jwt-verification.md).
7. Ở **Routing action**, chọn:
   - **Forward to target groups** — chọn target group; thêm target group khác bằng **Add target group**, xem lại trọng số. Phải bật **group-level stickiness** nếu bất kỳ target group nào bật stickiness. Chưa có → **Create target group**.
   - **Redirect to URL** — nhập URL ở tab **URI parts** hoặc **Full URL**; **Status code** chọn HTTP 302 (tạm thời) hoặc HTTP 301 (vĩnh viễn).
   - **Return fixed response** — nhập **Response code**; tùy chọn **Content type** và **Response body**.
8. Ở **Security policy**, policy khuyến nghị được chọn sẵn; có thể chọn policy khác.
9. Ở **Default SSL/TLS certificate**, chọn default certificate (certificate này cũng được **thêm vào SNI list**):
   - **From ACM** — chọn từ **Certificate (from ACM)**.
   - **From IAM** — chọn từ **Certificate (from IAM)**.
   - **Import certificate** — chọn đích **Import to ACM** hoặc **Import to IAM**. Ở **Certificate private key**, dán nội dung file private key (PEM). Ở **Certificate body**, dán nội dung file public key certificate (PEM). Ở **Certificate Chain**, dán nội dung file certificate chain (PEM) — trừ khi dùng certificate tự ký và không cần trình duyệt chấp nhận ngầm.
10. (Tùy chọn) Bật mutual authentication: ở **Client certificate handling**, bật **Mutual authentication (mTLS)**.
    - Mode mặc định là **passthrough**. Nếu chọn **Verify with trust store**:
      - Mặc định, kết nối với client certificate **hết hạn bị từ chối**. Để đổi, mở **Advanced mTLS settings**, ở **Client certificate expiration** chọn **Allow expired client certificates**.
      - Ở **Trust store**, chọn trust store có sẵn, hoặc **New trust store** và nhập thông tin.
11. (Tùy chọn) Thêm tag: mở **Listener tags**, chọn **Add new tag**.
12. Chọn **Add listener**.

> Ghi chú người dịch: bước 6 trang gốc viết "issues" — có lẽ là lỗi gõ của "issuer".

### AWS CLI
Dùng lệnh [`create-listener`](https://docs.aws.amazon.com/cli/latest/reference/elbv2/create-listener.html). Ví dụ tạo HTTPS listener với default rule chuyển traffic tới target group:

```bash
aws elbv2 create-listener \
    --load-balancer-arn load-balancer-arn \
    --protocol HTTPS \
    --port 443 \
    --default-actions Type=forward,TargetGroupArn=target-group-arn \
    --ssl-policy ELBSecurityPolicy-TLS13-1-2-2021-06 \
    --certificates certificate-arn
```

> Ghi chú người dịch: theo CLI reference, `--certificates` nhận dạng `CertificateArn=certificate-arn`.

### CloudFormation
Định nghĩa resource [`AWS::ElasticLoadBalancingV2::Listener`](https://docs.aws.amazon.com/AWSCloudFormation/latest/TemplateReference/aws-resource-elasticloadbalancingv2-listener.html):

```yaml
Resources:
  myHTTPSListener:
    Type: 'AWS::ElasticLoadBalancingV2::Listener'
    Properties: 
      LoadBalancerArn: !Ref myLoadBalancer
      Protocol: HTTPS
      Port: 443
      DefaultActions:
        - Type: "forward"
          TargetGroupArn: !Ref myTargetGroup
      SslPolicy: ELBSecurityPolicy-TLS13-1-2-2021-06
      Certificates: 
        - CertificateArn: certificate-arn
```

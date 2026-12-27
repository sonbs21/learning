# Bật sửa HTTP header cho ALB

> Nguồn: [Enable HTTP header modification for your Application Load Balancer](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/enable-header-modification.html)

Header modification **tắt mặc định** và phải **bật trên từng listener**. Xem [Sửa HTTP header](01-header-modification.md).

## Console
1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
2. Trong thanh điều hướng, chọn **Load Balancers**.
3. Chọn ALB.
4. Ở tab **Listeners and rules**, chọn protocol và port để mở trang chi tiết listener.
5. Ở tab **Attributes**, chọn **Edit**. Attribute của listener được nhóm lại; chọn tính năng muốn bật.
6. **[HTTPS listener] Modifiable mTLS/TLS header names**
   1. Mở **Modifiable mTLS/TLS header names**.
   2. Bật các request header muốn đổi tên và nhập tên mới. Xem [Đổi tên header mTLS/TLS](01-header-modification.md#đổi-tên-header-mtlstls).
7. **Add response headers**
   1. Mở **Add response headers**.
   2. Bật các response header muốn thêm và nhập giá trị. Xem [Thêm response header](01-header-modification.md#thêm-response-header).
8. **ALB server response header** — bật hoặc tắt **Server header**.
9. Chọn **Save changes**.

## AWS CLI
Dùng lệnh [`modify-listener-attributes`](https://docs.aws.amazon.com/cli/latest/reference/elbv2/modify-listener-attributes.html). Danh sách attribute: xem [bên dưới](#attribute-sửa-header).

```bash
aws elbv2 modify-listener-attributes \
    --listener-arn listener-arn \
    --attributes "Key=attribute-name,Value=attribute-value"
```

## CloudFormation
Cập nhật resource [`AWS::ElasticLoadBalancingV2::Listener`](https://docs.aws.amazon.com/AWSCloudFormation/latest/TemplateReference/aws-resource-elasticloadbalancingv2-listener.html):

```yaml
Resources:
  myHTTPlistener:
    Type: 'AWS::ElasticLoadBalancingV2::Listener'
    Properties:
      LoadBalancerArn: !Ref myLoadBalancer
      Protocol: HTTP
      Port: 80
      DefaultActions:
        - Type: "forward"
          TargetGroupArn: !Ref myTargetGroup
      ListenerAttributes:
        - Key: "attribute-name"
          Value: "attribute-value"
```

> Ghi chú người dịch: trang gốc thụt lề `Type`/`Properties` ngang `myHTTPlistener`; đã sửa lại.

## Attribute sửa header

**Đổi tên request header (8 attribute):**

| Attribute | Đổi tên header |
|---|---|
| `routing.http.request.x_amzn_mtls_clientcert_serial_number.header_name` | X-Amzn-Mtls-Clientcert-Serial-Number |
| `routing.http.request.x_amzn_mtls_clientcert_issuer.header_name` | X-Amzn-Mtls-Clientcert-Issuer |
| `routing.http.request.x_amzn_mtls_clientcert_subject.header_name` | X-Amzn-Mtls-Clientcert-Subject |
| `routing.http.request.x_amzn_mtls_clientcert_validity.header_name` | X-Amzn-Mtls-Clientcert-Validity |
| `routing.http.request.x_amzn_mtls_clientcert_leaf.header_name` | X-Amzn-Mtls-Clientcert-Leaf |
| `routing.http.request.x_amzn_mtls_clientcert.header_name` | X-Amzn-Mtls-Clientcert |
| `routing.http.request.x_amzn_tls_version.header_name` | X-Amzn-Tls-Version |
| `routing.http.request.x_amzn_tls_cipher_suite.header_name` | X-Amzn-Tls-Cipher-Suite |

**Header server:**
- `routing.http.response.server.enabled` — cho phép hoặc xóa header response server.

**Thêm response header (10 attribute):**

| Attribute | Header được thêm |
|---|---|
| `routing.http.response.strict_transport_security.header_value` | **Strict-Transport-Security** — báo trình duyệt chỉ dùng HTTPS, tự chuyển HTTP sang HTTPS. |
| `routing.http.response.access_control_allow_origin.header_value` | **Access-Control-Allow-Origin** — origin được truy cập server. |
| `routing.http.response.access_control_allow_methods.header_value` | **Access-Control-Allow-Methods** — HTTP method được phép từ origin khác. |
| `routing.http.response.access_control_allow_headers.header_value` | **Access-Control-Allow-Headers** — header được phép trong request chéo origin. |
| `routing.http.response.access_control_allow_credentials.header_value` | **Access-Control-Allow-Credentials** — trình duyệt có gửi credential trong request chéo origin không. |
| `routing.http.response.access_control_expose_headers.header_value` | **Access-Control-Expose-Headers** — header trình duyệt được lộ cho client. |
| `routing.http.response.access_control_max_age.header_value` | **Access-Control-Max-Age** — số giây cache kết quả preflight. |
| `routing.http.response.content_security_policy.header_value` | **Content-Security-Policy** — hạn chế do trình duyệt thực thi để giảm rủi ro tấn công. |
| `routing.http.response.x_content_type_options.header_value` | **X-Content-Type-Options** — có phải tuân theo MIME type trong **Content-Type** không. |
| `routing.http.response.x_frame_options.header_value` | **X-Frame-Options** — trình duyệt có được hiển thị trang trong **frame**, **iframe**, **embed**, **object** không. |

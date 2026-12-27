# Thêm listener rule cho ALB

> Nguồn: [Add a listener rule for your Application Load Balancer](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/add-rule.html)

Bạn định nghĩa **default rule** khi tạo listener, và có thể thêm rule khác bất kỳ lúc nào. Mỗi rule phải có **action** và **condition**, có thể có **transform**. Xem [Loại action](02-action-types.md), [Loại condition](03-condition-types.md), [Transform](04-transforms.md).

## Console

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
2. Trong thanh điều hướng, chọn **Load Balancers**.
3. Chọn load balancer.
4. Ở tab **Listeners and rules**, chọn chữ trong cột **Protocol:Port** để mở trang chi tiết listener.
5. Ở tab **Rules**, chọn **Add rule**.
6. (Tùy chọn) Để đặt tên rule, mở **Name and tags** và nhập tên. Thêm tag: **Add additional tags**.
7. Với mỗi condition, chọn **Add condition**, chọn loại và nhập giá trị:
   - **Host header** — chọn kiểu match và nhập host header.
     - **Value matching:** tối đa 128 ký tự, không phân biệt hoa thường. Ký tự cho phép: a-z, A-Z, 0-9; ký tự đặc biệt `-_.`; wildcard `*`, `?`. Phải có ít nhất một `.`; sau `.` cuối chỉ có chữ cái.
     - **Regex matching:** tối đa 128 ký tự.
   - **Path** — chọn kiểu match và nhập path.
     - **Value matching:** tối đa 128 ký tự, **phân biệt** hoa thường. Ký tự cho phép: a-z, A-Z, 0-9; ký tự đặc biệt `_-.$/~"'@:+&`; wildcard `*`, `?`.
     - **Regex matching:** tối đa 128 ký tự.
   - **Query string** — nhập cặp key:value, hoặc value không có key. Tối đa 128 ký tự, không phân biệt hoa thường. Ký tự cho phép: a-z, A-Z, 0-9; ký tự đặc biệt `_-.$/~"'@:+&()!,;=`; wildcard `*`, `?`.
   - **HTTP request method** — nhập method. Tối đa 40 ký tự, **phân biệt** hoa thường. Ký tự cho phép: A-Z và `-_.`. **Không** hỗ trợ wildcard.
   - **HTTP header** — chọn kiểu match, nhập tên header và chuỗi so sánh.
     - **HTTP header name:** rule đánh giá request có header này.
       - Value matching: tối đa 40 ký tự, không phân biệt hoa thường. Ký tự cho phép: a-z, A-Z, 0-9 và ``*?-!#$%&'+.^_`|~``. **Không** hỗ trợ wildcard.
       - Regex matching: tối đa 128 ký tự.
     - **HTTP header value:** chuỗi so với giá trị header.
       - Value matching: tối đa 128 ký tự, không phân biệt hoa thường. Ký tự cho phép: a-z, A-Z, 0-9; khoảng trắng; ký tự đặc biệt ``!"#$%&'()+,./:;<=>@[]^_`{|}~-``; wildcard `*`, `?`.
       - Regex matching: tối đa 128 ký tự.
   - **Source IP** — IP nguồn dạng **CIDR**. Hỗ trợ IPv4 và IPv6. Không hỗ trợ wildcard.
8. (Tùy chọn) Thêm transform: **Add transform**, chọn loại, nhập regex cần khớp và chuỗi thay thế.
9. (Tùy chọn, chỉ HTTPS listener) Ở **Pre-routing action**, chọn:
   - **Authenticate user** — chọn identity provider và nhập thông tin. Xem [Xác thực người dùng](../09-user-authentication.md).
   - **Validate token** — nhập JWKS endpoint, issuer và claim bổ sung. Xem [JWT verification](../10-jwt-verification.md).
10. Ở **Routing action**, chọn:
    - **Forward to target groups** — chọn target group; thêm cái khác bằng **Add target group** và xem lại trọng số. Phải bật **group-level stickiness** nếu bất kỳ target group nào bật stickiness.
    - **Redirect to URL** — nhập URL ở tab **URI parts** hoặc **Full URL**; **Status code**: HTTP 302 (tạm thời) hoặc HTTP 301 (vĩnh viễn).
    - **Return fixed response** — nhập **Response code**; tùy chọn **Content type** và **Response body**.
11. Chọn **Next**.
12. Ở **Priority**, nhập giá trị **1–50.000**. Rule được đánh giá theo priority từ thấp đến cao.
13. Chọn **Next**.
14. Ở trang **Review and create**, chọn **Create**.

## AWS CLI

Dùng lệnh [`create-rule`](https://docs.aws.amazon.com/cli/latest/reference/elbv2/create-rule.html). Ví dụ tạo rule có action `forward` và condition `host-header`:

```bash
aws elbv2 create-rule \
    --listener-arn listener-arn \
    --priority 10 \
    --conditions "Field=host-header,Values=example.com,www.example.com" \
    --actions "Type=forward,TargetGroupArn=target-group-arn"
```

Để tạo action forward chia traffic giữa hai target group, dùng `--actions` sau:

```bash
    --actions '[{
        "Type":"forward",
        "ForwardConfig":{
          "TargetGroups":[
            {"TargetGroupArn":"target-group-1-arn","Weight":50},
            {"TargetGroupArn":"target-group-2-arn","Weight":50}
          ]
        }
    }]'
```

Rule có action `fixed-response` và condition `source-ip`:

```bash
aws elbv2 create-rule \
    --listener-arn listener-arn \
    --priority 20 \
    --conditions '[{"Field":"source-ip","SourceIpConfig":{"Values":["192.168.1.0/24","10.0.0.0/16"]}}]' \
    --actions "Type=fixed-response,FixedResponseConfig={StatusCode=403,ContentType=text/plain,MessageBody='Access denied'}"
```

Rule có action `redirect` và condition `http-header`:

```bash
aws elbv2 create-rule \
    --listener-arn listener-arn \
    --priority 30 \
    --conditions '[{"Field":"http-header","HttpHeaderConfig":{"HttpHeaderName":"User-Agent","Values":["*Mobile*","*Android*","*iPhone*"]}}]' \
    --actions "Type=redirect,RedirectConfig={Host=m.example.com,StatusCode=HTTP_302}"
```

## CloudFormation

Định nghĩa resource [`AWS::ElasticLoadBalancingV2::ListenerRule`](https://docs.aws.amazon.com/AWSCloudFormation/latest/TemplateReference/aws-resource-elasticloadbalancingv2-listenerrule.html). Ví dụ rule có action `forward` và condition `host-header`:

```yaml
Resources:
    myForwardListenerRule:
     Type: 'AWS::ElasticLoadBalancingV2::ListenerRule'
     Properties:
       ListenerArn: !Ref myListener
       Priority: 10
       Conditions:
         - Field: host-header
           Values:
             - example.com
             - www.example.com
       Actions:
         - Type: forward
           TargetGroupArn: !Ref myTargetGroup
```

Chia traffic giữa hai target group khi condition thỏa — định nghĩa `Actions` như sau:

```yaml
       Actions:
         - Type: forward
           ForwardConfig:
             TargetGroups:
               - TargetGroupArn: !Ref TargetGroup1
                 Weight: 50
               - TargetGroupArn: !Ref TargetGroup2
                 Weight: 50
```

Rule có action `fixed-response` và condition `source-ip`:

```yaml
Resources:
    myFixedResponseListenerRule:
     Type: 'AWS::ElasticLoadBalancingV2::ListenerRule'
     Properties:
       ListenerArn: !Ref myListener
       Priority: 20
       Conditions:
         - Field: source-ip
           SourceIpConfig:
             Values:
                - 192.168.1.0/24
                - 10.0.0.0/16
       Actions:
         - Type: fixed-response
           FixedResponseConfig:
             StatusCode: 403
             ContentType: text/plain
             MessageBody: "Access denied"
```

Rule có action `redirect` và condition `http-header`:

```yaml
Resources:
    myRedirectListenerRule:
     Type: 'AWS::ElasticLoadBalancingV2::ListenerRule'
     Properties:
       ListenerArn: !Ref myListener
       Priority: 30
       Conditions:
         - Field: http-header
           HttpHeaderConfig:
             HttpHeaderName: User-Agent
             Values: 
               - "*Mobile*"
               - "*Android*"
               - "*iPhone*"
       Actions:
         - Type: redirect
           RedirectConfig:
             Host: m.example.com
             StatusCode: HTTP_302
```

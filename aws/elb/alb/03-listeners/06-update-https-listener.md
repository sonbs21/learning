# Cập nhật HTTPS listener cho ALB

> Nguồn: [Update an HTTPS listener for your Application Load Balancer](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/listener-update-certificates.html)

Sau khi tạo HTTPS listener, có thể **thay default certificate**, **cập nhật certificate list**, hoặc **thay security policy**.

**Nội dung:**
- [Thay default certificate](#thay-default-certificate)
- [Thêm certificate vào certificate list](#thêm-certificate-vào-certificate-list)
- [Gỡ certificate khỏi certificate list](#gỡ-certificate-khỏi-certificate-list)
- [Cập nhật security policy](#cập-nhật-security-policy)
- [Sửa HTTP header](#sửa-http-header)

## Thay default certificate

Xem thêm [Default certificate](03-ssl-certificates.md#default-certificate).

### Console
1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
2. Trong thanh điều hướng, chọn **Load Balancers**.
3. Chọn load balancer.
4. Ở tab **Listeners and rules**, chọn chữ trong cột **Protocol:Port** để mở trang chi tiết listener.
5. Ở tab **Certificates**, chọn **Change default**.
6. Trong bảng **ACM and IAM certificates**, chọn default certificate mới.
7. (Tùy chọn) Mặc định ô **Add previous default certificate to listener certificate list** được chọn. **Nên giữ**, trừ khi hiện không có listener certificate nào cho SNI và bạn dựa vào **TLS session resumption**.
8. Chọn **Save as default**.

### AWS CLI
Dùng lệnh [`modify-listener`](https://docs.aws.amazon.com/cli/latest/reference/elbv2/modify-listener.html):

```bash
aws elbv2 modify-listener \
    --listener-arn listener-arn \
    --certificates CertificateArn=new-default-certificate-arn
```

### CloudFormation
Cập nhật resource [`AWS::ElasticLoadBalancingV2::Listener`](https://docs.aws.amazon.com/AWSCloudFormation/latest/TemplateReference/aws-resource-elasticloadbalancingv2-listener.html):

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
        - CertificateArn: new-default-certificate-arn
```

## Thêm certificate vào certificate list

- Nếu tạo listener bằng Console, default certificate **đã được thêm** vào list; nếu không, list **rỗng**.
- Thêm default certificate vào list đảm bảo certificate này **vẫn được dùng với SNI** kể cả khi bị thay khỏi vai trò default. Xem [SSL certificate](03-ssl-certificates.md).

### Console
1. Mở Amazon EC2 console, chọn **Load Balancers**, chọn load balancer.
2. Ở tab **Listeners and rules**, chọn chữ trong cột **Protocol:Port**.
3. Chọn tab **Certificates**.
4. Để thêm default certificate vào list, chọn **Add default to list**.
5. Để thêm certificate không phải default:
   1. Chọn **Add certificate**.
   2. Certificate đã được ACM/IAM quản lý: đánh dấu và chọn **Include as pending below**.
   3. Certificate chưa được ACM/IAM quản lý: chọn **Import certificate**, điền form, chọn **Import**.
   4. Chọn **Add pending certificates**.

### AWS CLI
Dùng lệnh [`add-listener-certificates`](https://docs.aws.amazon.com/cli/latest/reference/elbv2/add-listener-certificates.html):

```bash
aws elbv2 add-listener-certificates \
    --listener-arn listener-arn \
    --certificates \
        CertificateArn=certificate-arn-1 \
        CertificateArn=certificate-arn-2 \
        CertificateArn=certificate-arn-3
```

### CloudFormation
Định nghĩa resource [`AWS::ElasticLoadBalancingV2::ListenerCertificate`](https://docs.aws.amazon.com/AWSCloudFormation/latest/TemplateReference/aws-resource-elasticloadbalancingv2-listenercertificate.html):

```yaml
Resources: 
  myCertificateList:
    Type: 'AWS::ElasticLoadBalancingV2::ListenerCertificate'
    Properties:
      ListenerArn: !Ref myTLSListener
      Certificates:
        - CertificateArn: "certificate-arn-1"
        - CertificateArn: "certificate-arn-2"
        - CertificateArn: "certificate-arn-3"
```

## Gỡ certificate khỏi certificate list

- Sau khi gỡ, listener **không tạo kết nối** bằng certificate đó được nữa.
- Để không ảnh hưởng client, **thêm certificate mới và xác nhận kết nối hoạt động** trước khi gỡ certificate cũ.
- Để gỡ default certificate, xem [Thay default certificate](#thay-default-certificate).

### Console
1. Mở Amazon EC2 console, chọn **Load Balancers**, chọn load balancer.
2. Ở tab **Listeners and rules**, chọn chữ trong cột **Protocol:Port**.
3. Ở tab **Certificates**, đánh dấu certificate và chọn **Remove**.
4. Khi được hỏi, nhập **confirm** và chọn **Remove**.

### AWS CLI
Dùng lệnh [`remove-listener-certificates`](https://docs.aws.amazon.com/cli/latest/reference/elbv2/remove-listener-certificates.html):

```bash
aws elbv2 remove-listener-certificates \
    --listener-arn listener-arn \
    --certificates CertificateArn=certificate-arn
```

## Cập nhật security policy

- Khi có security policy mới, có thể cập nhật HTTPS listener để dùng nó. ALB **không hỗ trợ** policy tùy chỉnh — xem [Security policy](04-security-policies.md).
- Cập nhật security policy có thể **gây gián đoạn** nếu load balancer đang xử lý lượng traffic lớn. Để giảm rủi ro, tạo thêm load balancer để chia tải, hoặc yêu cầu [LCU reservation](../02-load-balancers/12-lcu-reservations/01-lcu-reservations.md).

### Tương thích
Mọi secure listener trên **cùng một load balancer** phải dùng policy **tương thích**. Để chuyển mọi secure listener sang policy không tương thích với policy hiện tại: gỡ hết trừ một secure listener, đổi policy của listener đó, rồi tạo lại các secure listener khác.

| Cặp policy | Tương thích? |
|---|---|
| FIPS post-quantum ↔ FIPS | **Có** |
| Post-quantum ↔ FIPS hoặc FIPS post-quantum | **Có** |
| TLS (không FIPS, không PQ) ↔ FIPS hoặc FIPS post-quantum | **Không** |
| TLS (không FIPS, không PQ) ↔ post-quantum | **Không** |

### Console
1. Mở Amazon EC2 console, chọn **Load Balancers**, chọn load balancer.
2. Ở tab **Listeners and rules**, chọn chữ trong cột **Protocol:Port**.
3. Ở tab **Security**, chọn **Edit secure listener settings**.
4. Ở **Secure listener settings** > **Security policy**, chọn policy mới.
5. Chọn **Save changes**.

### AWS CLI
Dùng lệnh [`modify-listener`](https://docs.aws.amazon.com/cli/latest/reference/elbv2/modify-listener.html):

```bash
aws elbv2 modify-listener \
    --listener-arn listener-arn \
    --ssl-policy ELBSecurityPolicy-TLS13-1-2-Res-2021-06
```

### CloudFormation
Cập nhật resource `AWS::ElasticLoadBalancingV2::Listener` với policy mới:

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

## Sửa HTTP header

HTTP header modification cho phép **đổi tên** một số header do load balancer sinh ra, **chèn** một số response header, và **tắt** header response server. ALB hỗ trợ sửa cả request header và response header. Xem [Bật sửa HTTP header](12-header-modification/02-enable-header-modification.md).

# Cấu hình mutual TLS trên ALB

> Nguồn: [Configuring mutual TLS on an Application Load Balancer](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/configuring-mtls-with-elb.html)

- Dùng **mTLS passthrough**: chỉ cần cấu hình listener **chấp nhận mọi certificate** từ client. ALB gửi toàn bộ chuỗi client certificate tới target qua HTTP header để bạn hiện thực xác thực/phân quyền trong ứng dụng. Xem [Tạo HTTPS listener](../05-create-https-listener.md).
- Dùng **mTLS verify**: ALB thực hiện xác thực client certificate X.509 khi thương lượng TLS. Các bước:
  1. Tạo resource **trust store** mới.
  2. Upload **CA bundle** và (tùy chọn) **revocation list**.
  3. Gắn trust store vào listener đã cấu hình xác minh client certificate.

**Nội dung:**
- [Tạo trust store](#tạo-trust-store)
- [Gắn trust store](#gắn-trust-store)
- [Thay CA certificate bundle](#thay-ca-certificate-bundle)
- [Thêm certificate revocation list](#thêm-certificate-revocation-list)
- [Xóa certificate revocation list](#xóa-certificate-revocation-list)
- [Xóa trust store](#xóa-trust-store)

## Tạo trust store

Nếu thêm trust store khi tạo load balancer hoặc listener, nó **tự động được gắn** với listener mới. Nếu không, bạn phải tự gắn.

**Điều kiện tiên quyết:** có **certificate bundle** từ CA.

### Console
Ví dụ sau tạo trust store ở mục **Trust Store** của console (cũng có thể tạo khi tạo listener).
1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
2. Trong thanh điều hướng, chọn **Trust Stores**.
3. Chọn **Create trust store**.
4. **Trust store configuration:**
   1. **Trust store name:** nhập tên.
   2. **Certificate authority bundle:** nhập đường dẫn Amazon S3 tới CA bundle.
   3. (Tùy chọn) **Object version:** chọn phiên bản cũ của CA bundle; nếu không, dùng phiên bản hiện tại.
5. (Tùy chọn) **Revocations:** thêm certificate revocation list.
   1. Chọn **Add new CRL** và nhập vị trí CRL trong Amazon S3.
   2. (Tùy chọn) **Object version:** chọn phiên bản cũ của CRL.
6. (Tùy chọn) Mở **Trust store tags** và nhập tối đa **50 tag**.
7. Chọn **Create trust store**.

### AWS CLI
Dùng lệnh [`create-trust-store`](https://docs.aws.amazon.com/cli/latest/reference/elbv2/create-trust-store.html):

```bash
aws elbv2 create-trust-store \
    --name my-trust-store \
    --ca-certificates-bundle-s3-bucket amzn-s3-demo-bucket \
    --ca-certificates-bundle-s3-key certificates/ca-bundle.pem
```

### CloudFormation
Định nghĩa resource [`AWS::ElasticLoadBalancingV2::TrustStore`](https://docs.aws.amazon.com/AWSCloudFormation/latest/TemplateReference/aws-resource-elasticloadbalancingv2-truststore.html):

```yaml
Resources:
  myTrustStore:
    Type: 'AWS::ElasticLoadBalancingV2::TrustStore'
    Properties:
      Name: my-trust-store
      CaCertificatesBundleS3Bucket: amzn-s3-demo-bucket
      CaCertificatesBundleS3Key: certificates/ca-bundle.pem
```

## Gắn trust store

Sau khi tạo, phải **gắn trust store vào listener** thì ALB mới dùng được. **Mỗi secure listener chỉ có một trust store**, nhưng **một trust store gắn được vào nhiều listener**.

### Console
Có thể gắn trust store vào listener có sẵn (dưới đây), hoặc gắn khi tạo HTTPS listener — xem [Tạo HTTPS listener](../05-create-https-listener.md).
1. Mở Amazon EC2 console, chọn **Load Balancers**, chọn load balancer.
2. Ở tab **Listeners and rules**, chọn link trong cột **Protocol:Port** để mở trang chi tiết secure listener.
3. Ở tab **Security**, chọn **Edit secure listener settings**.
4. Nếu chưa bật mTLS, chọn **Mutual authentication (mTLS)** ở **Client certificate handling**, rồi chọn **Verify with trust store**.
5. Ở **Trust store**, chọn trust store.
6. Chọn **Save changes**.

### AWS CLI
Dùng lệnh [`modify-listener`](https://docs.aws.amazon.com/cli/latest/reference/elbv2/modify-listener.html):

```bash
aws elbv2 modify-listener \
    --listener-arn listener-arn \
    --mutual-authentication "Mode=verify,TrustStoreArn=trust-store-arn"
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
        - CertificateArn: certificate-arn
      MutualAuthentication:
        - Mode: verify
          TrustStoreArn: trust-store-arn
```

## Thay CA certificate bundle

- **CA certificate bundle** là thành phần **bắt buộc** của trust store — tập các **root và intermediate certificate** tin cậy đã được CA xác thực.
- Một trust store chỉ có **một CA bundle** tại một thời điểm, nhưng có thể **thay bất kỳ lúc nào** sau khi tạo.

### Console
1. Mở Amazon EC2 console, chọn **Trust Stores**.
2. Chọn trust store.
3. Chọn **Actions**, **Replace CA bundle**.
4. Ở **Certificate authority bundle**, nhập vị trí Amazon S3 của CA bundle mới.
5. (Tùy chọn) **Object version:** chọn phiên bản cũ; nếu không, dùng phiên bản hiện tại.
6. Chọn **Replace CA bundle**.

> Ghi chú người dịch: bước 5 trang gốc ghi "certificate revocation list" — có lẽ là lỗi chép, ý là CA bundle.

### AWS CLI
Dùng lệnh [`modify-trust-store`](https://docs.aws.amazon.com/cli/latest/reference/elbv2/modify-trust-store.html):

```bash
aws elbv2 modify-trust-store \
    --trust-store-arn trust-store-arn \
    --ca-certificates-bundle-s3-bucket amzn-s3-demo-bucket-new \
    --ca-certificates-bundle-s3-key certificates/new-ca-bundle-pem
```

### CloudFormation

```yaml
Resources:
  myTrustStore:
    Type: 'AWS::ElasticLoadBalancingV2::TrustStore'
    Properties:
      Name: my-trust-store
      CaCertificatesBundleS3Bucket: amzn-s3-demo-bucket-new
      CaCertificatesBundleS3Key: certificates/new-ca-bundle.pem
```

## Thêm certificate revocation list

- Tùy chọn, có thể tạo **certificate revocation list (CRL)** cho trust store. CRL do CA phát hành, chứa dữ liệu các certificate **đã bị thu hồi**. ALB chỉ hỗ trợ CRL định dạng **PEM**.
- Mỗi CRL thêm vào trust store được gán một **revocation ID**, **tăng dần** và **không đổi được**.
- ALB **không thu hồi được** certificate có **serial number âm** trong CRL.

### Console
1. Mở Amazon EC2 console, chọn **Trust Stores**.
2. Chọn trust store để xem trang chi tiết.
3. Ở tab **Certificate revocation lists**, chọn **Actions**, **Add revocation list**.
4. Ở **Certificate revocation list**, nhập vị trí Amazon S3 của CRL.
5. (Tùy chọn) **Object version:** chọn phiên bản cũ của CRL.
6. Chọn **Add revocation list**.

### AWS CLI
Dùng lệnh [`add-trust-store-revocations`](https://docs.aws.amazon.com/cli/latest/reference/elbv2/add-trust-store-revocations.html):

```bash
aws elbv2 add-trust-store-revocations \
    --trust-store-arn trust-store-arn \
    --revocation-contents "S3Bucket=amzn-s3-demo-bucket,S3Key=crl/revoked-list.crl,RevocationType=CRL"
```

### CloudFormation
Định nghĩa resource [`AWS::ElasticLoadBalancingV2::TrustStoreRevocation`](https://docs.aws.amazon.com/AWSCloudFormation/latest/TemplateReference/aws-resource-elasticloadbalancingv2-truststorerevocation.html):

```yaml
Resources:
  myRevocationContents:
    Type: 'AWS::ElasticLoadBalancingV2::TrustStoreRevocation'
    Properties:
      TrustStoreArn: !Ref myTrustStore
      RevocationContents:
        - RevocationType: CRL
          S3Bucket: amzn-s3-demo-bucket
          S3Key: crl/revoked-list.crl
```

> Ghi chú người dịch: trang gốc viết `AWS:ElasticLoadBalancingV2::TrustStoreRevocation` (thiếu một dấu `:`); đã sửa thành `AWS::`.

## Xóa certificate revocation list

Khi không cần CRL nữa, có thể xóa. Khi xóa CRL khỏi trust store, **revocation ID của nó cũng bị xóa** và **không được dùng lại** trong suốt vòng đời trust store.

### Console
1. Mở Amazon EC2 console, chọn **Trust Stores**.
2. Chọn trust store.
3. Ở tab **Certificate revocation lists**, chọn **Actions**, **Delete revocation list**.
4. Khi được hỏi, nhập **confirm**.
5. Chọn **Delete**.

### AWS CLI
Dùng lệnh [`remove-trust-store-revocations`](https://docs.aws.amazon.com/cli/latest/reference/elbv2/remove-trust-store-revocations.html):

```bash
aws elbv2 remove-trust-store-revocations \
    --trust-store-arn trust-store-arn \
    --revocation-ids id-1 id-2 id-3
```

## Xóa trust store

Khi không dùng trust store nữa, có thể xóa. **Không xóa được** trust store đang **gắn với listener**.

### Console
1. Mở Amazon EC2 console, chọn **Trust Stores**.
2. Chọn trust store.
3. Chọn **Delete**.
4. Khi được hỏi, nhập `confirm` rồi chọn **Delete**.

### AWS CLI
Dùng lệnh [`delete-trust-store`](https://docs.aws.amazon.com/cli/latest/reference/elbv2/delete-trust-store.html):

```bash
aws elbv2 delete-trust-store \
    --trust-store-arn trust-store-arn
```

# Bật access log cho ALB

> Nguồn: [Enable access logs for your Application Load Balancer](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/enable-access-logging.html)

Khi bật access log, phải chỉ định **S3 bucket** lưu log. Bucket phải có **bucket policy** cấp cho ELB quyền ghi vào bucket.

**Nội dung:**
- [Bước 1: Tạo S3 bucket](#bước-1-tạo-s3-bucket)
- [Bước 2: Gắn policy vào S3 bucket](#bước-2-gắn-policy-vào-s3-bucket)
- [Bước 3: Cấu hình access log](#bước-3-cấu-hình-access-log)
- [Bước 4: Xác minh quyền bucket](#bước-4-xác-minh-quyền-bucket)
- [Xử lý sự cố](#xử-lý-sự-cố)

## Bước 1: Tạo S3 bucket

Dùng bucket có sẵn hoặc tạo bucket riêng cho access log.

**Yêu cầu:**
- Bucket phải **cùng Region** với load balancer. Bucket và load balancer có thể thuộc **account khác nhau**.
- Tùy chọn mã hóa phía server **duy nhất** được hỗ trợ: **Amazon S3-managed keys (SSE-S3)**. Xem [SSE-S3](https://docs.aws.amazon.com/AmazonS3/latest/userguide/UsingServerSideEncryption.html).

**Tạo bucket bằng S3 console:**
1. Mở Amazon S3 console tại [https://console.aws.amazon.com/s3/](https://console.aws.amazon.com/s3/).
2. Chọn **Create bucket**.
3. Ở trang **Create bucket**:
   1. **Bucket name:** tên duy nhất trên mọi S3 bucket. Một số Region có thêm hạn chế — xem [Bucket restrictions and limitations](https://docs.aws.amazon.com/AmazonS3/latest/userguide/BucketRestrictions.html).
   2. **AWS Region:** chọn Region đã tạo load balancer.
   3. **Default encryption:** chọn **Amazon S3-managed keys (SSE-S3)**.
   4. Chọn **Create bucket**.

## Bước 2: Gắn policy vào S3 bucket

- Bucket policy là tập lệnh JSON viết bằng **access policy language**, định nghĩa quyền truy cập bucket. Mỗi statement gồm một quyền và nhiều phần tử.
- Bucket có sẵn đã có policy → có thể **thêm statement** cho access log của ELB. Khi đó nên đánh giá lại tập quyền kết quả.

### Bucket policy

Policy cấp quyền cho **log delivery service**:

```json
{
  "Version": "2012-10-17",
  "Statement": [
    {
      "Effect": "Allow",
      "Principal": {
        "Service": "logdelivery.elasticloadbalancing.amazonaws.com"
      },
      "Action": "s3:PutObject",
      "Resource": "arn:aws:s3:::amzn-s3-demo-bucket/prefix/AWSLogs/123456789012/*"
    }
  ]
}
```

- `Resource`: ARN vị trí access log theo mẫu trên. **Luôn đưa account ID của load balancer** vào resource path → chỉ load balancer của account đó ghi được vào bucket.
- ARN phụ thuộc việc có dùng **prefix** ở bước 3 hay không.

| Trường hợp | ARN |
|---|---|
| Có prefix (bucket `amzn-s3-demo-logging-bucket`, prefix `logging-prefix`) | `arn:aws:s3:::amzn-s3-demo-logging-bucket/logging-prefix/AWSLogs/123456789012/*` |
| Có prefix — AWS GovCloud (US) | `arn:aws-us-gov:s3:::amzn-s3-demo-logging-bucket/logging-prefix/AWSLogs/123456789012/*` |
| Không prefix | `arn:aws:s3:::amzn-s3-demo-logging-bucket/AWSLogs/123456789012/*` |
| Không prefix — AWS GovCloud (US) | `arn:aws-us-gov:s3:::amzn-s3-demo-logging-bucket/AWSLogs/123456789012/*` |

### Legacy bucket policy

- Các Region có trước **tháng 8/2022** trước đây cần policy cấp quyền cho **account ELB riêng theo Region**. Policy cũ vẫn được hỗ trợ, nhưng **khuyến nghị thay** bằng policy mới ở trên. Region **không có** trong danh sách **không hỗ trợ** policy cũ.
- Account ID dùng cho `Principal` trong policy cũ:

| Region | Account ID |
|---|---|
| US East (N. Virginia) | 127311923021 |
| US East (Ohio) | 033677994240 |
| US West (N. California) | 027434742980 |
| US West (Oregon) | 797873946194 |
| Africa (Cape Town) | 098369216593 |
| Asia Pacific (Hong Kong) | 754344448648 |
| Asia Pacific (Jakarta) | 589379963580 |
| Asia Pacific (Mumbai) | 718504428378 |
| Asia Pacific (Osaka) | 383597477331 |
| Asia Pacific (Seoul) | 600734575887 |
| Asia Pacific (Singapore) | 114774131450 |
| Asia Pacific (Sydney) | 783225319266 |
| Asia Pacific (Tokyo) | 582318560864 |
| Canada (Central) | 985666609251 |
| Europe (Frankfurt) | 054676820928 |
| Europe (Ireland) | 156460612806 |
| Europe (London) | 652711504416 |
| Europe (Milan) | 635631232127 |
| Europe (Paris) | 009996457667 |
| Europe (Stockholm) | 897822967062 |
| Middle East (Bahrain) | 076674570225 |
| South America (São Paulo) | 507241528517 |
| AWS GovCloud (US-East) | 190560391635 |
| AWS GovCloud (US-West) | 048591011584 |

### Outposts Zones

Dùng policy sau cho load balancer trong **Outposts Zones**:

```json
{
    "Effect": "Allow",
    "Principal": {
        "Service": "logdelivery.elb.amazonaws.com"
    },
    "Action": "s3:PutObject",
    "Resource": "arn:aws:s3:::amzn-s3-demo-bucket/prefix/AWSLogs/123456789012/*",
    "Condition": {
        "StringEquals": {
            "s3:x-amz-acl": "bucket-owner-full-control"
        }
    }
}
```

- ARN có prefix: `arn:aws:s3:::amzn-s3-demo-logging-bucket/logging-prefix/AWSLogs/123456789012/*`
- ARN không prefix: `arn:aws:s3:::amzn-s3-demo-logging-bucket/AWSLogs/123456789012/*`

> Ghi chú người dịch: khối trên chỉ là **một statement** (không có `Version`/`Statement` bao ngoài) — phải đặt vào trong mảng `Statement` của policy đầy đủ. Principal ở đây là `logdelivery.elb.amazonaws.com`, khác policy chuẩn.

### Best practice bảo mật

- Dùng **đường dẫn resource đầy đủ** gồm **account ID**, không chỉ ARN của bucket. **Không** dùng wildcard `*` ở phần account ID.
- Dùng condition key **`aws:SourceArn`** (`ArnLike`) để chỉ cho phép load balancer trong một Region và account cụ thể ghi log, ví dụ: `arn:aws:elasticloadbalancing:region:123456789012:loadbalancer/*`.
- Dùng **`aws:SourceOrgId`** (`StringEquals`) kết hợp `aws:SourceArn` để chỉ cho phép load balancer trong một **organization**: `aws:SourceArn` = `arn:aws:elasticloadbalancing:*:*:loadbalancer/*`, `aws:SourceOrgId` = `o-1234567890`.
- Nếu có statement **Deny** chặn service principal trừ danh sách cho phép → thêm `logdelivery.elasticloadbalancing.amazonaws.com` vào danh sách:
  - Dùng condition `aws:PrincipalServiceNamesList` trong `StringNotEqualsIfExists` → thêm vào cạnh `service.amazonaws.com`.
  - Dùng `NotPrincipal` → thêm vào danh sách `Service`. **Khuyến nghị** dùng cách condition key thay vì `NotPrincipal`.

### Gắn bucket policy

**Console:**
1. Mở Amazon S3 console tại [https://console.aws.amazon.com/s3/](https://console.aws.amazon.com/s3/).
2. Chọn tên bucket để mở trang chi tiết.
3. Chọn **Permissions**, rồi **Bucket policy**, **Edit**.
4. Cập nhật bucket policy để cấp quyền cần thiết.
5. Chọn **Save changes**.

**AWS CLI** — lệnh [`put-bucket-policy`](https://docs.aws.amazon.com/cli/latest/reference/s3api/put-bucket-policy.html), policy lưu trong file `.json`:

```bash
aws s3api put-bucket-policy \
    --bucket amzn-s3-demo-bucket \
    --policy file://access-log-policy.json
```

## Bước 3: Cấu hình access log

**Yêu cầu:** bucket đáp ứng [bước 1](#bước-1-tạo-s3-bucket), đã gắn policy ở [bước 2](#bước-2-gắn-policy-vào-s3-bucket). Prefix (nếu có) **không** chứa chuỗi `AWSLogs`.

> **Cảnh báo:** **Tắt access log trước khi xóa bucket**. Nếu không, khi có ai đó ở **account khác** tạo bucket **trùng tên** với policy phù hợp, ELB có thể ghi access log của load balancer bạn vào bucket mới đó.

### Console
1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
2. Trong thanh điều hướng, chọn **Load Balancers**.
3. Chọn tên load balancer để mở trang chi tiết.
4. Ở tab **Attributes**, chọn **Edit**.
5. Ở **Monitoring**, bật **Access logs**.
6. Ở **S3 URI**, nhập URI:
   - Có prefix: `s3://amzn-s3-demo-logging-bucket/logging-prefix`
   - Không prefix: `s3://amzn-s3-demo-logging-bucket`
7. Chọn **Save changes**.

### AWS CLI
Dùng lệnh [`modify-load-balancer-attributes`](https://docs.aws.amazon.com/cli/latest/reference/elbv2/modify-load-balancer-attributes.html):

```bash
aws elbv2 modify-load-balancer-attributes \
    --load-balancer-arn load-balancer-arn \
    --attributes \
        Key=access_logs.s3.enabled,Value=true \
        Key=access_logs.s3.bucket,Value=amzn-s3-demo-logging-bucket \
        Key=access_logs.s3.prefix,Value=logging-prefix
```

### CloudFormation
Cập nhật [`AWS::ElasticLoadBalancingV2::LoadBalancer`](https://docs.aws.amazon.com/AWSCloudFormation/latest/TemplateReference/aws-resource-elasticloadbalancingv2-loadbalancer.html):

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
        - Key: "access_logs.s3.enabled"
          Value: "true"
        - Key: "access_logs.s3.bucket"
          Value: "amzn-s3-demo-logging-bucket"
        - Key: "access_logs.s3.prefix"
          Value: "logging-prefix"
```

> Ghi chú người dịch: lệnh CLI và YAML ở trên được dựng theo đúng mẫu của trang bật connection log / health check log (trang access log dùng cùng cấu trúc, đổi tiền tố attribute thành `access_logs.s3.*`).

## Bước 4: Xác minh quyền bucket

Sau khi bật access log, ELB **kiểm tra bucket** và tạo **file test** để xác nhận policy cấp đủ quyền. File test **không phải** log thật và không chứa record mẫu.

1. Mở Amazon S3 console tại [https://console.aws.amazon.com/s3/](https://console.aws.amazon.com/s3/).
2. Chọn tên bucket chỉ định cho access log.
3. Tìm file test **`ELBAccessLogTestFile`**:
   - Có prefix: `amzn-s3-demo-logging-bucket/prefix/AWSLogs/123456789012/ELBAccessLogTestFile`
   - Không prefix: `amzn-s3-demo-logging-bucket/AWSLogs/123456789012/ELBAccessLogTestFile`

## Xử lý sự cố

Nhận lỗi **access denied**, nguyên nhân có thể:
- Bucket policy **không cấp quyền** ghi access log cho ELB. Kiểm tra: dùng **đúng policy cho Region**; resource ARN dùng **đúng tên bucket** đã chỉ định khi bật access log; resource ARN **không có prefix** nếu bạn không chỉ định prefix khi bật.
- Bucket dùng tùy chọn mã hóa phía server **không hỗ trợ** — phải dùng **SSE-S3**.

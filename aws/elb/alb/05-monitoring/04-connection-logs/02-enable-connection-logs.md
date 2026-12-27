# Bật connection log cho ALB

> Nguồn: [Enable connection logs for your Application Load Balancer](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/enable-connection-logging.html)

Khi bật connection log, phải chỉ định **S3 bucket** lưu log. Bucket phải có **bucket policy** cấp cho ELB quyền ghi vào bucket.

**Nội dung:**
- [Bước 1: Tạo S3 bucket](#bước-1-tạo-s3-bucket)
- [Bước 2: Gắn policy vào S3 bucket](#bước-2-gắn-policy-vào-s3-bucket)
- [Bước 3: Cấu hình connection log](#bước-3-cấu-hình-log)
- [Bước 4: Xác minh quyền bucket](#bước-4-xác-minh-quyền-bucket)
- [Xử lý sự cố](#xử-lý-sự-cố)

## Bước 1: Tạo S3 bucket

Dùng bucket có sẵn hoặc tạo bucket riêng cho connection log.

**Yêu cầu:**
- Bucket phải **cùng Region** với load balancer. Bucket và load balancer có thể thuộc **account khác nhau**.
- Tùy chọn mã hóa phía server **duy nhất** được hỗ trợ: **Amazon S3-managed keys (SSE-S3)**.

**Tạo bucket bằng S3 console:**
1. Mở Amazon S3 console tại [https://console.aws.amazon.com/s3/](https://console.aws.amazon.com/s3/).
2. Chọn **Create bucket**.
3. Ở trang **Create bucket**:
   1. **Bucket name:** tên duy nhất trên mọi S3 bucket. Một số Region có thêm hạn chế — xem [Bucket restrictions and limitations](https://docs.aws.amazon.com/AmazonS3/latest/userguide/BucketRestrictions.html).
   2. **AWS Region:** chọn Region đã tạo load balancer.
   3. **Default encryption:** chọn **Amazon S3-managed keys (SSE-S3)**.
   4. Chọn **Create bucket**.

## Bước 2: Gắn policy vào S3 bucket

- Bucket policy là tập lệnh JSON viết bằng **access policy language**. Bucket có sẵn đã có policy → có thể **thêm statement** cho connection log của ELB; nên đánh giá lại tập quyền kết quả.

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

- `Resource`: ARN vị trí log theo mẫu trên. **Luôn đưa account ID của load balancer** vào resource path → chỉ load balancer của account đó ghi được vào bucket.
- ARN phụ thuộc việc có dùng **prefix** ở bước 3 hay không:

| Trường hợp | ARN |
|---|---|
| Có prefix (bucket `amzn-s3-demo-logging-bucket`, prefix `logging-prefix`) | `arn:aws:s3:::amzn-s3-demo-logging-bucket/logging-prefix/AWSLogs/123456789012/*` |
| Có prefix — AWS GovCloud (US) | `arn:aws-us-gov:s3:::amzn-s3-demo-logging-bucket/logging-prefix/AWSLogs/123456789012/*` |
| Không prefix | `arn:aws:s3:::amzn-s3-demo-logging-bucket/AWSLogs/123456789012/*` |
| Không prefix — AWS GovCloud (US) | `arn:aws-us-gov:s3:::amzn-s3-demo-logging-bucket/AWSLogs/123456789012/*` |

### Legacy bucket policy

Các Region có trước **tháng 8/2022** trước đây cần policy cấp quyền cho **account ELB riêng theo Region**. Vẫn được hỗ trợ nhưng **khuyến nghị thay** bằng policy mới. Danh sách account ID theo Region giống hệt trang access log — xem [Legacy bucket policy](../03-access-logs/02-enable-access-logs.md#legacy-bucket-policy).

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

### Best practice bảo mật
- Dùng **đường dẫn resource đầy đủ**, không chỉ ARN của bucket.
- Đưa phần **account ID** vào ARN.
- **Không** dùng wildcard `*` ở phần account ID.

### Gắn bucket policy

**Console:**
1. Mở Amazon S3 console tại [https://console.aws.amazon.com/s3/](https://console.aws.amazon.com/s3/).
2. Chọn tên bucket để mở trang chi tiết.
3. Chọn **Permissions**, rồi **Bucket policy**, **Edit**.
4. Cập nhật bucket policy để cấp quyền cần thiết.
5. Chọn **Save changes**.

**AWS CLI** — lệnh [`put-bucket-policy`](https://docs.aws.amazon.com/cli/latest/reference/s3api/put-bucket-policy.html):

```bash
aws s3api put-bucket-policy \
    --bucket amzn-s3-demo-bucket \
    --policy file://access-log-policy.json
```

## Bước 3: Cấu hình log

**Yêu cầu:** bucket đáp ứng bước 1, đã gắn policy ở bước 2. Prefix (nếu có) **không** chứa chuỗi `AWSLogs`.

> **Quản lý bucket:** **tắt connection log trước khi xóa bucket**. Nếu không, khi ai đó ở **account khác** tạo bucket **trùng tên** với policy phù hợp, ELB có thể ghi connection log của load balancer bạn vào bucket mới đó.

### Console
1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
2. Trong thanh điều hướng, chọn **Load Balancers**.
3. Chọn tên load balancer để mở trang chi tiết.
4. Ở tab **Attributes**, chọn **Edit**.
5. Ở **Monitoring**, bật **Connection logs**.
6. Ở **S3 URI**, nhập URI:
   - Có prefix: `s3://bucket-name/prefix`
   - Không prefix: `s3://bucket-name`
7. Chọn **Save changes**.

### AWS CLI
Dùng lệnh [`modify-load-balancer-attributes`](https://docs.aws.amazon.com/cli/latest/reference/elbv2/modify-load-balancer-attributes.html):

```bash
aws elbv2 modify-load-balancer-attributes \
    --load-balancer-arn load-balancer-arn \
    --attributes \
        Key=connection_logs.s3.enabled,Value=true \
        Key=connection_logs.s3.bucket,Value=amzn-s3-demo-logging-bucket \
        Key=connection_logs.s3.prefix,Value=logging-prefix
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
        - Key: "connection_logs.s3.enabled"
          Value: "true"
        - Key: "connection_logs.s3.bucket"
          Value: "amzn-s3-demo-logging-bucket"
        - Key: "connection_logs.s3.prefix"
          Value: "logging-prefix"
```

## Bước 4: Xác minh quyền bucket

Sau khi bật, ELB **kiểm tra bucket** và tạo **file test** để xác nhận policy cấp đủ quyền. File test **không phải** log thật và không chứa record mẫu.

1. Mở Amazon S3 console tại [https://console.aws.amazon.com/s3/](https://console.aws.amazon.com/s3/).
2. Chọn tên bucket chỉ định cho connection log.
3. Tìm file test **`ELBConnectionLogTestFile`**:
   - Có prefix: `amzn-s3-demo-logging-bucket/prefix/AWSLogs/123456789012/ELBConnectionLogTestFile`
   - Không prefix: `amzn-s3-demo-logging-bucket/AWSLogs/123456789012/ELBConnectionLogTestFile`

## Xử lý sự cố

Nhận lỗi **access denied**, nguyên nhân có thể:
- Bucket policy **không cấp quyền** ghi connection log cho ELB. Kiểm tra: dùng **đúng policy cho Region**; resource ARN dùng **đúng tên bucket** đã chỉ định khi bật; resource ARN **không có prefix** nếu bạn không chỉ định prefix.
- Bucket dùng tùy chọn mã hóa phía server **không hỗ trợ** — phải dùng **SSE-S3**.

> Ghi chú người dịch: trang gốc ở bước 2 tham chiếu "step 3" bằng link sang trang **access log** (`enable-access-logging.md#enable-access-logs`) — có lẽ chép nhầm; bước 3 đúng là mục [Bước 3](#bước-3-cấu-hình-log) của trang này. Bảng account ID của legacy policy giống hệt trang access log nên chỉ dẫn link, không chép lại.

# Dùng Lambda function làm target của ALB

> Nguồn: [Use Lambda functions as targets of an Application Load Balancer](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/lambda-functions.html)

- Có thể đăng ký **Lambda function** làm target và cấu hình listener rule chuyển request tới target group của nó. Load balancer **gọi (invoke)** function và truyền nội dung request dạng **JSON**.
- Load balancer gọi Lambda **trực tiếp**, không qua kết nối mạng → security group của ALB **không cần rule outbound** cho việc này.

**Giới hạn:**
- Lambda function và target group phải **cùng account** và **cùng Region**.
- Body request tối đa gửi tới Lambda: **1 MB**. Xem thêm [HTTP header limits](https://docs.aws.amazon.com/elasticloadbalancing/latest/userguide/how-elastic-load-balancing-works.html#http-header-limits).
- JSON response tối đa Lambda gửi về: **1 MB**.
- **Không hỗ trợ WebSocket** — upgrade request bị từ chối với **HTTP 400**.
- **Không hỗ trợ Local Zone**.
- **Không hỗ trợ ATW** (Automatic Target Weights).

**Demo:** [Lambda target on Application Load Balancer](https://exampleloadbalancer.com/lambda_demo.html).

**Nội dung:**
- [Chuẩn bị Lambda function](#chuẩn-bị-lambda-function)
- [Tạo target group cho Lambda](#tạo-target-group-cho-lambda)
- [Nhận event từ load balancer](#nhận-event-từ-load-balancer)
- [Phản hồi load balancer](#phản-hồi-load-balancer)
- [Multi-value header](#multi-value-header)
- [Bật health check](#bật-health-check)
- [Đăng ký Lambda function](#đăng-ký-lambda-function)
- [Hủy đăng ký Lambda function](#hủy-đăng-ký-lambda-function)

## Chuẩn bị Lambda function

**Quyền gọi Lambda function**
- Tạo target group và đăng ký function bằng **Console** → quyền được **tự thêm** vào function policy.
- Dùng **AWS CLI** → sau khi tạo target group và đăng ký function, chạy lệnh [`add-permission`](https://docs.aws.amazon.com/cli/latest/reference/lambda/add-permission.html) để cấp cho ELB quyền gọi function. Khuyến nghị dùng condition key **`aws:SourceAccount`** và **`aws:SourceArn`** để chỉ cho phép target group gọi function. Xem [The confused deputy problem](https://docs.aws.amazon.com/IAM/latest/UserGuide/confused-deputy.html).

```bash
aws lambda add-permission \
    --function-name lambda-function-arn-with-alias-name \
    --statement-id elb1 \
    --principal elasticloadbalancing.amazonaws.com \
    --action lambda:InvokeFunction \
    --source-arn target-group-arn \
    --source-account target-group-account-id
```

**Versioning**
- Mỗi target group đăng ký được **một Lambda function**.
- Để load balancer luôn gọi **phiên bản hiện tại**, tạo **function alias** và đưa alias vào ARN khi đăng ký. Xem [Lambda function aliases](https://docs.aws.amazon.com/lambda/latest/dg/configuration-aliases.html).

**Function timeout**
- Load balancer **chờ tới khi** function phản hồi hoặc **timeout**. Đặt timeout theo thời gian chạy dự kiến. Xem [Configure Lambda function timeout](https://docs.aws.amazon.com/lambda/latest/dg/configuration-timeout.html) và [Lambda quotas](https://docs.aws.amazon.com/lambda/latest/dg/gettingstarted-limits.html).

## Tạo target group cho Lambda

Target group dùng trong định tuyến request. Request khớp listener rule chuyển tới target group này → load balancer gọi Lambda function đã đăng ký.

### Console
1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
2. Trong thanh điều hướng, ở **Load Balancing**, chọn **Target Groups**.
3. Chọn **Create target group**.
4. Ở **Choose a target type**, chọn **Lambda function**.
5. Ở **Target group name**, nhập tên.
6. (Tùy chọn) Bật health check: chọn **Enable** ở mục **Health checks**.
7. (Tùy chọn) Mở **Tags**; với mỗi tag chọn **Add new tag**, nhập key và value.
8. Chọn **Next**.
9. Sẵn sàng đăng ký: chọn **Select a Lambda function** và chọn từ danh sách, hoặc **Enter a Lambda function ARN** và nhập ARN. Chưa sẵn sàng: chọn **Register Lambda function later** và đăng ký sau ([Đăng ký target](05-register-targets.md)).
10. Chọn **Create target group**.

### AWS CLI
Tạo target group type `lambda` bằng [`create-target-group`](https://docs.aws.amazon.com/cli/latest/reference/elbv2/create-target-group.html):

```bash
aws elbv2 create-target-group \
    --name my-target-group \
    --target-type lambda
```

Đăng ký Lambda function bằng [`register-targets`](https://docs.aws.amazon.com/cli/latest/reference/elbv2/register-targets.html):

```bash
aws elbv2 register-targets \
    --target-group-arn target-group-arn \
    --targets Id=lambda-function-arn
```

### CloudFormation
Định nghĩa [`AWS::ElasticLoadBalancingV2::TargetGroup`](https://docs.aws.amazon.com/AWSCloudFormation/latest/TemplateReference/aws-resource-elasticloadbalancingv2-targetgroup.html). Chưa sẵn sàng đăng ký → bỏ property `Targets`, thêm sau.

```yaml
Resources:
  myTargetGroup:
    Type: 'AWS::ElasticLoadBalancingV2::TargetGroup'
    Properties:
      Name: my-target-group
      TargetType: lambda
      Tags: 
        - Key: 'department'
          Value: '123'
      Targets:
        - Id: !Ref myLambdaFunction
```

## Nhận event từ load balancer

- Load balancer hỗ trợ gọi Lambda cho request qua cả **HTTP** và **HTTPS**, gửi **event dạng JSON**.
- Load balancer thêm các header vào mọi request: `X-Amzn-Trace-Id`, `X-Forwarded-For`, `X-Forwarded-Port`, `X-Forwarded-Proto`.
- Có header **`content-encoding`** → load balancer **Base64-encode** body và đặt `isBase64Encoded` = `true`.
- Không có `content-encoding` → tùy content type:
  - `text/*`, `application/json`, `application/javascript`, `application/xml` → gửi body **nguyên vẹn**, `isBase64Encoded` = `false`.
  - Loại khác → Base64-encode body, `isBase64Encoded` = `true`.

Ví dụ event:

```json
{
    "requestContext": {
        "elb": {
            "targetGroupArn": "arn:aws:elasticloadbalancing:region:123456789012:targetgroup/my-target-group/6d0ecf831eec9f09"
        }
    },
    "httpMethod": "GET",
    "path": "/",
    "queryStringParameters": {parameters},
    "headers": {
        "accept": "text/html,application/xhtml+xml",
        "accept-language": "en-US,en;q=0.8",
        "content-type": "text/plain",
        "cookie": "cookies",
        "host": "lambda-846800462-us-east-2.elb.amazonaws.com",
        "user-agent": "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_11_6)",
        "x-amzn-trace-id": "Root=1-5bdb40ca-556d8b0c50dc66f0511bf520",
        "x-forwarded-for": "72.21.198.66",
        "x-forwarded-port": "443",
        "x-forwarded-proto": "https"
    },
    "isBase64Encoded": false,
    "body": "request_body"
}
```

## Phản hồi load balancer

- Response từ Lambda phải có **trạng thái Base64 encoding**, **status code** và **header**. **Body** có thể bỏ.
- Body là **nội dung nhị phân** → Base64-encode và đặt `isBase64Encoded` = `true`. Load balancer giải mã và gửi nhị phân cho client.
- Load balancer **không tôn trọng** hop-by-hop header như `Connection` hay `Transfer-Encoding`. Có thể bỏ `Content-Length` vì load balancer **tự tính**.

Ví dụ response từ function **nodejs**:

```json
{
    "isBase64Encoded": false,
    "statusCode": 200,
    "statusDescription": "200 OK",
    "headers": {
        "Set-cookie": "cookies",
        "Content-Type": "application/json"
    },
    "body": "Hello from Lambda (optional)"
}
```

Template Lambda dùng với ALB: xem [application-load-balancer-serverless-app](https://github.com/aws/elastic-load-balancing-tools/tree/master/application-load-balancer-serverless-app) trên GitHub. Hoặc mở Lambda console → **Applications** → **Create an application** → chọn từ AWS Serverless Application Repository:
- ALB-Lambda-Target-UploadFiletoS3
- ALB-Lambda-Target-BinaryResponse
- ALB-Lambda-Target-WhatisMyIP

## Multi-value header

- Nếu request/response có header **nhiều giá trị** hoặc **lặp lại nhiều lần**, hoặc query parameter **nhiều giá trị cho cùng key** → bật **multi-value header**. Khi đó header và query parameter trao đổi với Lambda dùng **mảng** thay vì chuỗi.
- **Không bật** → load balancer dùng **giá trị cuối cùng** nhận được.

### Request có multi-value header

Ví dụ request: `http://www.example.com?&myKey=val1&myKey=val2`

Định dạng mặc định — load balancer dùng giá trị cuối và gửi `queryStringParameters`:

```json
"queryStringParameters": { "myKey": "val2"},
```

Bật multi-value header — gửi `multiValueQueryStringParameters`:

```json
"multiValueQueryStringParameters": { "myKey": ["val1", "val2"] },
```

Client gửi 2 cookie trong header:

```json
"cookie": "name1=value1",
"cookie": "name2=value2",
```

Định dạng mặc định — gửi `headers` với cookie cuối:

```json
"headers": {
    "cookie": "name2=value2",
    ...
},
```

Bật multi-value header — gửi `multiValueHeaders` với cả hai:

```json
"multiValueHeaders": {
    "cookie": ["name1=value1", "name2=value2"],
    ...
},
```

Query parameter **URL-encoded** → load balancer **không giải mã**; phải giải mã trong Lambda.

### Response có multi-value header

Dùng `multiValueHeaders` nếu đã bật multi-value header, ngược lại dùng `headers`.

Định dạng mặc định, một cookie:

```json
{
  "headers": {
      "Set-cookie": "cookie-name=cookie-value;Domain=myweb.com;Secure;HttpOnly",
      "Content-Type": "application/json"
  }
}
```

Bật multi-value header, nhiều cookie:

```json
{
  "multiValueHeaders": {
      "Set-cookie": ["cookie-name=cookie-value;Domain=myweb.com;Secure;HttpOnly","cookie-name=cookie-value;Expires=May 8, 2019"],
      "Content-Type": ["application/json"]
  }
}
```

> Ghi chú người dịch: 2 ví dụ response ở trang gốc có dấu phẩy thừa trước `}` cuối (JSON không hợp lệ); đã bỏ.

Load balancer có thể gửi header tới client **theo thứ tự khác** với response của Lambda — **đừng dựa vào thứ tự header**.

### Bật multi-value header
Bật/tắt được cho target group type `lambda`.

**Console:** mở EC2 console → **Target Groups** → chọn target group → tab **Attributes** → **Edit** → bật **Multi value headers** → **Save changes**.

**AWS CLI** — attribute `lambda.multi_value_headers.enabled`:

```bash
aws elbv2 modify-target-group-attributes \
    --target-group-arn target-group-arn \
    --attributes "Key=lambda.multi_value_headers.enabled,Value=true"
```

**CloudFormation:**

```yaml
Resources:
  myTargetGroup:
    Type: 'AWS::ElasticLoadBalancingV2::TargetGroup'
    Properties:
      Name: my-target-group
      TargetType: lambda
      Tags: 
        - Key: 'department'
          Value: '123'
      Targets:
        - Id: !Ref myLambdaFunction
      TargetGroupAttributes:
        - Key: "lambda.multi_value_headers.enabled"
          Value: "true"
```

## Bật health check

- Health check **tắt mặc định** với target group type `lambda`.
- Có thể bật để hỗ trợ **DNS failover** với **Amazon Route 53**: Lambda function kiểm tra một dịch vụ phía sau trước khi phản hồi; nếu dịch vụ hỏng, phản hồi thất bại được chuyển tới Route 53, Route 53 **failover** sang stack dự phòng.
- Health check bị **tính phí** như invocation Lambda bình thường.
- Nhận diện health check event bằng user-agent **`ELB-HealthChecker/2.0`**.

Định dạng health check event:

```json
{
    "requestContext": {
        "elb": {
            "targetGroupArn": "arn:aws:elasticloadbalancing:region:123456789012:targetgroup/my-target-group/6d0ecf831eec9f09"
        }
    },
    "httpMethod": "GET",  
    "path": "/",  
    "queryStringParameters": {},  
    "headers": {
        "user-agent": "ELB-HealthChecker/2.0"
    },  
    "body": "",  
    "isBase64Encoded": false
}
```

**Console:** EC2 console → **Target Groups** → chọn target group → tab **Health checks** → **Edit** → **Health checks** chọn **Enable** → (tùy chọn) cập nhật thiết lập → **Save changes**.

**AWS CLI** — lệnh [`modify-target-group`](https://docs.aws.amazon.com/cli/latest/reference/elbv2/modify-target-group.html):

```bash
aws elbv2 modify-target-group \
    --target-group-arn target-group-arn \
    --health-check-enabled
```

**CloudFormation:**

```yaml
Resources:
  myTargetGroup:
    Type: 'AWS::ElasticLoadBalancingV2::TargetGroup'
    Properties:
      Name: my-target-group
      TargetType: lambda
      HealthCheckEnabled: true
      Tags: 
        - Key: 'department'
          Value: '123'
      Targets:
        - Id: !Ref myLambdaFunction
```

## Đăng ký Lambda function

- Mỗi target group đăng ký được **một** Lambda function.
- Muốn **thay function**: tạo target group **mới**, đăng ký function mới vào đó, rồi cập nhật listener rule dùng target group mới.

**Console:** EC2 console → **Target Groups** → chọn target group → tab **Targets**, nếu chưa có function thì chọn **Register target** → chọn function hoặc nhập ARN → **Register**.

**AWS CLI:**

```bash
aws elbv2 register-targets \
    --target-group-arn target-group-arn \
    --targets Id=lambda-function-arn
```

**CloudFormation:**

```yaml
Resources:
  myTargetGroup:
    Type: 'AWS::ElasticLoadBalancingV2::TargetGroup'
    Properties:
      Name: my-target-group
      TargetType: lambda
      Tags: 
        - Key: 'department'
          Value: '123'
      Targets:
        - Id: !Ref myLambdaFunction
```

## Hủy đăng ký Lambda function

- Không cần gửi traffic tới function nữa → deregister. Sau khi deregister, request **đang xử lý thất bại** với **lỗi HTTP 5XX**.
- Thay function: dùng cách tạo target group mới như trên.

**Console:** EC2 console → **Target Groups** → chọn target group → tab **Targets**, chọn target, **Deregister** → khi được hỏi chọn **Deregister**.

**AWS CLI:**

```bash
aws elbv2 deregister-targets \
    --target-group-arn target-group-arn \
    --targets Id=lambda-function-arn
```

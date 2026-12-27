# Process Application Load Balancer requests with Lambda

> Nguồn: **AWS Lambda Developer Guide — Process Application Load Balancer requests with Lambda**
> <https://docs.aws.amazon.com/lambda/latest/dg/services-alb.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

> **Phần đã lược:** phần 1 ở trang gốc có code Python cho Event Handler của Powertools. Theo chính trang này, tiện ích đó chỉ có cho Python, nên file này bỏ đoạn code đó.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Event Handler của Powertools for AWS Lambda](#1-event-handler-của-powertools-for-aws-lambda)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể dùng Lambda Event Function để xử lý request từ một Application Load Balancer. Elastic Load Balancing hỗ trợ Lambda Event Function làm target cho Application Load Balancer. Dùng các rule của load balancer để định tuyến HTTP request tới một function, dựa trên path hoặc giá trị header. Xử lý request và trả về một HTTP response từ Lambda Event Function.

Elastic Load Balancing gọi Lambda Event Function của bạn theo kiểu đồng bộ, với một event chứa request body và metadata.

**Ví dụ Application Load Balancer request event**

```
{
    "requestContext": {
        "elb": {
            "targetGroupArn": "arn:aws:elasticloadbalancing:us-east-1:123456789012:targetgroup/lambda-279XGJDqGZ5rsrHC2Fjr/49e9d65c45c6791a"
        }
    },
    "httpMethod": "GET",
    "path": "/lambda",
    "queryStringParameters": {
        "query": "1234ABCD"
    },
    "headers": {
        "accept": "text/html,application/xhtml+xml,application/xml;q=0.9,image/webp,image/apng,*/*;q=0.8",
        "accept-encoding": "gzip",
        "accept-language": "en-US,en;q=0.9",
        "connection": "keep-alive",
        "host": "lambda-alb-123578498.us-east-1.elb.amazonaws.com",
        "upgrade-insecure-requests": "1",
        "user-agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/71.0.3578.98 Safari/537.36",
        "x-amzn-trace-id": "Root=1-5c536348-3d683b8b04734faae651f476",
        "x-forwarded-for": "72.12.164.125",
        "x-forwarded-port": "80",
        "x-forwarded-proto": "http",
        "x-imforwards": "20"
    },
    "body": "",
    "isBase64Encoded": False
}
```

Function xử lý event và trả về một response document cho load balancer ở dạng JSON. Elastic Load Balancing chuyển document này thành một HTTP response thành công hoặc lỗi, rồi trả về cho người dùng.

**Ví dụ định dạng response document**

```
{
    "statusCode": 200,
    "statusDescription": "200 OK",
    "isBase64Encoded": False,
    "headers": {
        "Content-Type": "text/html"
    },
    "body": "<h1>Hello from Lambda!</h1>"
}
```

Để cấu hình một Application Load Balancer làm trigger cho function, cấp cho Elastic Load Balancing permission chạy function, tạo một target group định tuyến request tới function, và thêm một rule vào load balancer để gửi request tới target group đó.

Dùng lệnh `add-permission` để thêm một permission statement vào resource-based policy của function.

```
aws lambda add-permission --function-name alb-function \
--statement-id load-balancer --action "lambda:InvokeFunction" \
--principal elasticloadbalancing.amazonaws.com
```

Bạn sẽ thấy output sau:

```
{
    "Statement": "{\"Sid\":\"load-balancer\",\"Effect\":\"Allow\",\"Principal\":{\"Service\":\"elasticloadbalancing.amazonaws.com\"},\"Action\":\"lambda:InvokeFunction\",\"Resource\":\"arn:aws:lambda:us-west-2:123456789012:function:alb-function\"}"
}
```

Để xem hướng dẫn cấu hình listener và target group của Application Load Balancer, xem [Lambda functions as a target](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/lambda-functions.html) trong *User Guide for Application Load Balancers*.

**💡 Giải thích thêm**

Ba việc cần làm để nối load balancer với function:

1. Cấp permission cho `elasticloadbalancing.amazonaws.com` gọi function.
2. Tạo target group trỏ tới function.
3. Thêm rule vào load balancer để gửi request tới target group đó.

Hai đoạn JSON mẫu viết `"isBase64Encoded": False` theo kiểu Python. Trong JSON hợp lệ, giá trị này phải là `false` viết thường.

## 1. Event Handler của Powertools for AWS Lambda

**📘 Theo docs AWS**

Event handler trong bộ công cụ Powertools for AWS Lambda cung cấp routing, middleware, cấu hình CORS, tạo OpenAPI spec, kiểm tra request, xử lý lỗi và nhiều tính năng hữu ích khác khi viết Lambda Event Function được gọi bởi một Application Load Balancer. Tiện ích Event Handler có cho Python. Để biết thêm thông tin, xem [Event Handler REST API](https://docs.aws.amazon.com/powertools/python/latest/core/event_handler/api_gateway/) trong *tài liệu Powertools for AWS Lambda (Python)*.

# Tutorial: Creating a webhook endpoint using a Lambda function URL

> Nguồn: **AWS Lambda Developer Guide — Tutorial: Creating a webhook endpoint using a Lambda function URL**
> <https://docs.aws.amazon.com/lambda/latest/dg/urls-webhook-tutorial.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

> **Phần đã lược:** tutorial này có tab Python và Node.js, không có bản Java. Bản dịch chỉ giữ tab Python.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Điều kiện tiên quyết](#1-điều-kiện-tiên-quyết)
2. [Tạo Lambda Event Function](#2-tạo-lambda-event-function)
3. [Tạo secret key](#3-tạo-secret-key)
4. [Tạo function URL endpoint](#4-tạo-function-url-endpoint)
5. [Test Event Function trong console](#5-test-event-function-trong-console)
6. [Test Event Function bằng HTTP request](#6-test-event-function-bằng-http-request)
7. [Dọn dẹp tài nguyên](#7-dọn-dẹp-tài-nguyên)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Trong tutorial này, bạn tạo một Lambda function URL để triển khai một webhook endpoint. Webhook là một cách giao tiếp event-driven, gọn nhẹ, tự động gửi dữ liệu giữa các ứng dụng qua HTTP. Bạn có thể dùng webhook để nhận cập nhật ngay lập tức về các event xảy ra ở hệ thống khác, như khi khách hàng mới đăng ký trên website, một khoản thanh toán được xử lý, hoặc một file được upload.

Với Lambda, webhook có thể triển khai bằng Lambda function URL hoặc API Gateway. Function URL là lựa chọn tốt cho webhook đơn giản, không cần các tính năng như phân quyền nâng cao hoặc validate request.

> **Mẹo**
>
> Nếu bạn không chắc giải pháp nào phù hợp nhất với use case của mình, xem [Select a method to invoke your Lambda Event Function using an HTTP request](03-08-09-04-furls-http-invoke-decision.md).

## 1. Điều kiện tiên quyết

**📘 Theo docs AWS**

Để hoàn thành tutorial này, bạn phải cài Python (phiên bản 3.8 trở lên) hoặc Node.js (phiên bản 18 trở lên) trên máy.

Để test endpoint bằng HTTP request, tutorial dùng [curl](https://curl.se/), một công cụ command line để truyền dữ liệu bằng nhiều giao thức mạng. Xem [tài liệu curl](https://curl.se/docs/install.html) để biết cách cài nếu bạn chưa có.

## 2. Tạo Lambda Event Function

**📘 Theo docs AWS**

Trước tiên, tạo Lambda Event Function sẽ chạy khi có HTTP request gửi tới webhook endpoint. Trong ví dụ này, ứng dụng gửi sẽ gửi một cập nhật mỗi khi có thanh toán được gửi đi, và cho biết trong body của HTTP request là thanh toán có thành công hay không. Lambda Event Function phân tích request và hành động theo trạng thái thanh toán. Trong ví dụ này, code chỉ in ra order ID của khoản thanh toán, nhưng trong ứng dụng thật, bạn có thể thêm đơn hàng vào database hoặc gửi thông báo.

Function cũng triển khai phương thức xác thực phổ biến nhất dùng cho webhook, là hash-based message authentication (HMAC). Với phương thức này, cả ứng dụng gửi lẫn ứng dụng nhận cùng dùng chung một secret key. Ứng dụng gửi dùng một thuật toán hash để tạo ra chữ ký duy nhất từ key này cùng với nội dung message, và đưa chữ ký vào webhook request dưới dạng một HTTP header. Ứng dụng nhận sau đó lặp lại bước này, tạo chữ ký bằng secret key, và so sánh giá trị thu được với chữ ký gửi trong request header. Nếu kết quả khớp, request được coi là hợp lệ.

Tạo function bằng Lambda console với runtime Python hoặc Node.js.

**Tạo Lambda Event Function**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Tạo một function 'Hello world' cơ bản bằng cách sau:
   1. Chọn **Create Event Function**.
   2. Chọn **Author from scratch**.
   3. Với **Function name**, nhập **myLambdaWebhook**.
   4. Với **Runtime**, chọn **python3.14**.
   5. Chọn **Create Event Function**.
3. Trong khung **Code source**, thay code hiện có bằng cách copy và dán đoạn sau:

```python
import json
import hmac
import hashlib
import os

def lambda_handler(event, context):
    
    # Get the webhook secret from environment variables
    webhook_secret = os.environ['WEBHOOK_SECRET']
    
    # Verify the webhook signature
    if not verify_signature(event, webhook_secret):
        return {
            'statusCode': 401,
            'body': json.dumps({'error': 'Invalid signature'})
        }
    
    try:
        # Parse the webhook payload
        payload = json.loads(event['body'])
        
        # Handle different event types
        event_type = payload.get('type')
        
        if event_type == 'payment.success':
            # Handle successful payment
            order_id = payload.get('orderId')
            print(f"Processing successful payment for order {order_id}")
            
            # Add your business logic here
            # For example, update database, send notifications, etc.
            
        elif event_type == 'payment.failed':
            # Handle failed payment
            order_id = payload.get('orderId')
            print(f"Processing failed payment for order {order_id}")
            
            # Add your business logic here
            
        else:
            print(f"Received unhandled event type: {event_type}")
        
        # Return success response
        return {
            'statusCode': 200,
            'body': json.dumps({'received': True})
        }
        
    except json.JSONDecodeError:
        return {
            'statusCode': 400,
            'body': json.dumps({'error': 'Invalid JSON payload'})
        }
    except Exception as e:
        print(f"Error processing webhook: {e}")
        return {
            'statusCode': 500,
            'body': json.dumps({'error': 'Internal server error'})
        }

def verify_signature(event, webhook_secret):
    """
    Verify the webhook signature using HMAC
    """
    try:
        # Get the signature from headers
        signature = event['headers'].get('x-webhook-signature')

        if not signature:
            print("Error: Missing webhook signature in headers")
            return False
        
        # Get the raw body (return an empty string if the body key doesn't exist)
        body = event.get('body', '')
        
        # Create HMAC using the secret key
        expected_signature = hmac.new(
            webhook_secret.encode('utf-8'),
            body.encode('utf-8'),
            hashlib.sha256
        ).hexdigest()
        
        # Compare the expected signature with the received signature to authenticate the message
        is_valid = hmac.compare_digest(signature, expected_signature)
        if not is_valid:
            print(f"Error: Invalid signature. Received: {signature}, Expected: {expected_signature}")
            return False
            
        return True
    except Exception as e:
        print(f"Error verifying signature: {e}")
        return False
```

4. Trong mục **DEPLOY**, chọn **Deploy** để cập nhật code của function.

**💡 Giải thích thêm**

HMAC trả lời câu hỏi "request này có đúng do bên giữ secret key gửi, và nội dung có bị sửa không?":

1. Bên gửi tính chữ ký từ secret key và body, rồi đặt vào header `x-webhook-signature`.
2. Function tính lại chữ ký từ cùng secret key và body nhận được.
3. Hai chữ ký giống nhau thì xử lý tiếp. Khác nhau thì từ chối.

## 3. Tạo secret key

**📘 Theo docs AWS**

Để Lambda Event Function xác thực webhook request, nó dùng một secret key chia sẻ với ứng dụng gọi. Trong ví dụ này, key được lưu trong một biến môi trường. Trong ứng dụng production, đừng đưa thông tin nhạy cảm như mật khẩu vào code function. Thay vào đó, [tạo một AWS Secrets Manager secret](https://docs.aws.amazon.com/secretsmanager/latest/userguide/create_secret.html) rồi [dùng AWS Parameters and Secrets Lambda extension](03-11-16-with-secrets-manager.md) để lấy credential trong Lambda Event Function.

**Tạo và lưu webhook secret key**

1. Tạo một chuỗi dài, ngẫu nhiên bằng một bộ sinh số ngẫu nhiên an toàn về mật mã. Bạn có thể dùng các đoạn code sau bằng Python hoặc Node.js để tạo và in ra một secret 32 ký tự, hoặc dùng cách bạn muốn.

**Code ví dụ để tạo secret**

```python
import secrets
webhook_secret = secrets.token_urlsafe(32)
print(webhook_secret)
```

2. Lưu chuỗi đã tạo thành một biến môi trường của function bằng cách sau:
   1. Trong tab **Configuration** của function, chọn **Environment variables**.
   2. Chọn **Edit**.
   3. Chọn **Add environment variable**.
   4. Với **Key**, nhập **WEBHOOK\_SECRET**, rồi với **Value**, nhập secret bạn đã tạo ở bước trước.
   5. Chọn **Save**.

Bạn sẽ cần dùng lại secret này ở phần sau của tutorial để test function, nên hãy ghi lại ngay bây giờ.

## 4. Tạo function URL endpoint

**📘 Theo docs AWS**

Tạo một endpoint cho webhook bằng Lambda function URL. Vì bạn dùng auth type `NONE` để tạo endpoint có truy cập công khai, bất kỳ ai có URL đều gọi được function. Để tìm hiểu thêm về kiểm soát truy cập function URL, xem [Control access to Lambda function URLs](03-08-09-01-urls-auth.md). Nếu bạn cần các tùy chọn xác thực nâng cao hơn cho webhook, hãy cân nhắc dùng API Gateway.

**Tạo function URL endpoint**

1. Trong tab **Configuration** của Event Function, chọn **Function URL**.
2. Chọn **Create function URL**.
3. Với **Auth type**, chọn **NONE**.
4. Chọn **Save**.

Endpoint của function URL bạn vừa tạo hiển thị trong khung **Function URL**. Copy endpoint để dùng ở phần sau của tutorial.

## 5. Test Event Function trong console

**📘 Theo docs AWS**

Trước khi dùng HTTP request để gọi Event Function qua URL endpoint, hãy test nó trong console để xác nhận code hoạt động như mong đợi.

Để kiểm tra Event Function trong console, trước tiên bạn tính webhook signature bằng secret đã tạo trước đó trong tutorial, với JSON payload test sau:

```json
{
    "type": "payment.success", 
    "orderId": "1234",
    "amount": "99.99"
}
```

Dùng một trong các ví dụ code Python hoặc Node.js sau để tính webhook signature bằng secret của bạn.

**Tính webhook signature**

1. Lưu code sau thành file tên `calculate_signature.py`. Thay webhook secret trong code bằng giá trị của bạn.

```python
import secrets
import hmac
import json
import hashlib

webhook_secret = "arlbSDCP86n_1H90s0fL_Qb2NAHBIBQOyGI0X4Zay4M"

body = json.dumps({"type": "payment.success", "orderId": "1234", "amount": "99.99"})

signature = hmac.new(
            webhook_secret.encode('utf-8'),
            body.encode('utf-8'),
            hashlib.sha256
        ).hexdigest()

print(signature)
```

2. Tính chữ ký bằng cách chạy lệnh sau từ chính thư mục bạn đã lưu code. Copy chữ ký mà code in ra.

```
python calculate_signature.py
```

Giờ bạn có thể test code function bằng một HTTP request test trong console.

**Test Event Function trong console**

1. Chọn tab **Code** của Event Function.
2. Trong mục **TEST EVENTS**, chọn **Create new test event**
3. Với **Event Name**, nhập **myEvent**.
4. Thay JSON hiện có bằng cách copy và dán đoạn sau vào khung **Event JSON**. Thay webhook signature bằng giá trị bạn đã tính ở bước trước.

```json
{
  "headers": {
    "Content-Type": "application/json",
    "x-webhook-signature": "2d672e7a0423fab740fbc040e801d1241f2df32d2ffd8989617a599486553e2a"
  },
  "body": "{\"type\": \"payment.success\", \"orderId\": \"1234\", \"amount\": \"99.99\"}"
}
```

5. Chọn **Save**.
6. Chọn **Invoke**.

   Bạn sẽ thấy output tương tự như sau:

```
Status: Succeeded
Test Event Name: myEvent

Response:
{
  "statusCode": 200,
  "body": "{\"received\": true}"
}

Function Logs:
START RequestId: 50cc0788-d70e-453a-9a22-ceaa210e8ac6 Version: $LATEST
Processing successful payment for order 1234
END RequestId: 50cc0788-d70e-453a-9a22-ceaa210e8ac6
REPORT RequestId: 50cc0788-d70e-453a-9a22-ceaa210e8ac6	Duration: 1.55 ms	Billed Duration: 2 ms	Memory Size: 128 MB	Max Memory Used: 36 MB	Init Duration: 136.32 ms
```

## 6. Test Event Function bằng HTTP request

**📘 Theo docs AWS**

Dùng công cụ command line curl để test webhook endpoint.

**Test Event Function bằng HTTP request**

1. Trong terminal hoặc chương trình shell, chạy lệnh curl sau. Thay URL bằng giá trị function URL endpoint của bạn, và thay webhook signature bằng chữ ký bạn đã tính bằng secret key của mình.

```
curl -X POST https://ryqgmbx5xjzxahif6frvzikpre0bpvpf.lambda-url.us-west-2.on.aws/ \
-H "Content-Type: application/json" \
-H "x-webhook-signature: d5f52b76ffba65ff60ea73da67bdf1fc5825d4db56b5d3ffa0b64b7cb85ef48b" \
-d '{"type": "payment.success", "orderId": "1234", "amount": "99.99"}'
```

   Bạn sẽ thấy output sau:

```
{"received": true}
```

2. Kiểm tra CloudWatch log của function để xác nhận nó đã phân tích payload đúng, bằng cách sau:
   1. Mở trang [Logs group](https://console.aws.amazon.com/cloudwatch/home#logsV2:log-groups) trong Amazon CloudWatch console.
   2. Chọn log group của function (`/aws/lambda/myLambdaWebhook`).
   3. Chọn log stream gần nhất.

      Bạn sẽ thấy output tương tự như sau trong log của function:

```
Processing successful payment for order 1234
```

3. Xác nhận code phát hiện được chữ ký không hợp lệ bằng cách chạy lệnh curl sau. Thay URL bằng function URL endpoint của bạn.

```
curl -X POST https://ryqgmbx5xjzxahif6frvzikpre0bpvpf.lambda-url.us-west-2.on.aws/ \
-H "Content-Type: application/json" \
-H "x-webhook-signature: abcdefg" \
-d '{"type": "payment.success", "orderId": "1234", "amount": "99.99"}'
```

   Bạn sẽ thấy output sau:

```
{"error": "Invalid signature"}
```

## 7. Dọn dẹp tài nguyên

**📘 Theo docs AWS**

Giờ bạn có thể xóa các tài nguyên đã tạo cho tutorial này, trừ khi muốn giữ lại. Bằng cách xóa các tài nguyên AWS không còn dùng, bạn tránh được các khoản phí không cần thiết cho AWS account.

**Để xóa Lambda Event Function**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn Event Function bạn đã tạo.
3. Chọn **Actions**, **Delete**.
4. Gõ **confirm** vào ô nhập văn bản rồi chọn **Delete**.

Khi bạn tạo Lambda Event Function trong console, Lambda cũng tạo một [execution role](03-23-01-00-lambda-intro-execution-role.md) cho function.

**Để xóa execution role**

1. Mở [trang Roles](https://console.aws.amazon.com/iam/home#/roles) của IAM console.
2. Chọn execution role mà Lambda đã tạo. Role có định dạng tên `myLambdaWebhook-role-<random string>`.
3. Chọn **Delete**.
4. Nhập tên role vào ô nhập văn bản rồi chọn **Delete**.

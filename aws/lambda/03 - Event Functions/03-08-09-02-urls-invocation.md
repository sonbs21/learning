# Invoking Lambda function URLs

> Nguồn: **AWS Lambda Developer Guide — Invoking Lambda function URLs**
> <https://docs.aws.amazon.com/lambda/latest/dg/urls-invocation.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

> **Ghi chú:** ở mục 2.2 và 2.3, trang gốc đặt các ví dụ output trong ô bảng. Bản dịch tách chúng thành các khối code nối tiếp nhau cho dễ đọc; nội dung giữ nguyên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Cơ bản về gọi function URL](#1-cơ-bản-về-gọi-function-url)
2. [Request payload và response payload](#2-request-payload-và-response-payload)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Function URL là một HTTP(S) endpoint dành riêng cho Lambda Event Function. Bạn có thể tạo và cấu hình function URL qua Lambda console hoặc Lambda API.

> **Mẹo**
>
> Lambda có hai cách để gọi function qua HTTP endpoint: function URL và Amazon API Gateway. Nếu bạn không chắc cách nào phù hợp nhất với use case của mình, xem [Select a method to invoke your Lambda Event Function using an HTTP request](03-08-09-04-furls-http-invoke-decision.md).

Khi bạn tạo function URL, Lambda tự động sinh ra một URL endpoint duy nhất cho bạn. Sau khi tạo function URL, URL endpoint của nó không bao giờ thay đổi. Function URL endpoint có định dạng sau:

```
https://<url-id>.lambda-url.<region>.on.aws
```

> **Lưu ý**
>
> Function URL không được hỗ trợ ở mọi AWS Region. Để kiểm tra nơi có sẵn, xem [AWS Regional Services](https://builder.aws.com/build/capabilities/explore?tab=service-feature) và lọc theo `Feature Name = Function URLs`.

Function URL hỗ trợ dual stack, gồm IPv4 và IPv6. Sau khi cấu hình function URL, bạn có thể gọi function qua HTTP(S) endpoint của nó bằng trình duyệt web, curl, Postman hoặc bất kỳ HTTP client nào. Để gọi function URL, bạn phải có permission `lambda:InvokeFunctionUrl` và `lambda:InvokeFunction`. Xem thêm [Access control](03-08-09-01-urls-auth.md).

## 1. Cơ bản về gọi function URL

**📘 Theo docs AWS**

Nếu function URL dùng auth type `AWS_IAM`, bạn phải ký từng HTTP request bằng [AWS Signature Version 4 (SigV4)](https://docs.aws.amazon.com/general/latest/gr/signature-version-4.html). Các công cụ như [Postman](https://quickstarts.postman.com/guide/aws/index.html?index=..%2F..index#2) có sẵn cách ký request bằng SigV4.

Nếu không dùng công cụ để ký HTTP request tới function URL, bạn phải tự ký từng request bằng SigV4. Khi function URL nhận một request, Lambda cũng tính chữ ký SigV4. Lambda chỉ xử lý request nếu các chữ ký khớp nhau. Để biết cách tự ký request bằng SigV4, xem [Signing AWS requests with Signature Version 4](https://docs.aws.amazon.com/general/latest/gr/sigv4_signing.html) trong *Amazon Web Services General Reference Guide*.

Nếu function URL dùng auth type `NONE`, bạn không phải ký request bằng SigV4. Bạn có thể gọi function bằng trình duyệt web, curl, Postman hoặc bất kỳ HTTP client nào.

Để test request `GET` đơn giản tới function, dùng trình duyệt web. Ví dụ, nếu function URL là `https://abcdefg.lambda-url.us-east-1.on.aws`, và nó nhận một tham số chuỗi `message`, request URL có thể như sau:

```
https://abcdefg.lambda-url.us-east-1.on.aws/?message=HelloWorld
```

Để test các HTTP request khác, như request `POST`, bạn có thể dùng công cụ như curl. Ví dụ, nếu muốn đưa một ít dữ liệu JSON vào request `POST` tới function URL, bạn có thể dùng lệnh curl sau:

```
curl -v 'https://abcdefg.lambda-url.us-east-1.on.aws/?message=HelloWorld' \
-H 'content-type: application/json' \
-d '{ "example": "test" }'
```

## 2. Request payload và response payload

**📘 Theo docs AWS**

Khi một client gọi function URL, Lambda map request thành một event object trước khi truyền nó tới function. Sau đó response của function được map thành một HTTP response mà Lambda gửi về cho client qua function URL.

Định dạng event của request và response theo cùng schema với [Amazon API Gateway payload format version 2.0](https://docs.aws.amazon.com/apigateway/latest/developerguide/http-api-develop-integrations-lambda.html#http-api-develop-integrations-lambda.proxy-format).

### 2.1 Định dạng request payload

**📘 Theo docs AWS**

Request payload có cấu trúc sau:

```
{
  "version": "2.0",
  "routeKey": "$default",
  "rawPath": "/my/path",
  "rawQueryString": "parameter1=value1&parameter1=value2&parameter2=value",
  "cookies": [
    "cookie1",
    "cookie2"
  ],
  "headers": {
    "header1": "value1",
    "header2": "value1,value2"
  },
  "queryStringParameters": {
    "parameter1": "value1,value2",
    "parameter2": "value"
  },
  "requestContext": {
    "accountId": "123456789012",
    "apiId": "<urlid>",
    "authentication": null,
    "authorizer": {
        "iam": {
                "accessKey": "AKIA...",
                "accountId": "111122223333",
                "callerId": "AIDA...",
                "cognitoIdentity": null,
                "principalOrgId": null,
                "userArn": "arn:aws:iam::111122223333:user/example-user",
                "userId": "AIDA..."
        }
    },
    "domainName": "<url-id>.lambda-url.us-west-2.on.aws",
    "domainPrefix": "<url-id>",
    "http": {
      "method": "POST",
      "path": "/my/path",
      "protocol": "HTTP/1.1",
      "sourceIp": "123.123.123.123",
      "userAgent": "agent"
    },
    "requestId": "id",
    "routeKey": "$default",
    "stage": "$default",
    "time": "12/Mar/2020:19:03:58 +0000",
    "timeEpoch": 1583348638390
  },
  "body": "Hello from client!",
  "pathParameters": null,
  "isBase64Encoded": false,
  "stageVariables": null
}
```

| Tham số | Mô tả | Ví dụ |
| --- | --- | --- |
| `version` | Phiên bản payload format của event này. Hiện Lambda function URL hỗ trợ [payload format version 2.0](https://docs.aws.amazon.com/apigateway/latest/developerguide/http-api-develop-integrations-lambda.html#http-api-develop-integrations-lambda.proxy-format). | `2.0` |
| `routeKey` | Function URL không dùng tham số này. Lambda đặt nó thành `$default` làm placeholder. | `$default` |
| `rawPath` | Đường dẫn của request. Ví dụ, nếu request URL là `https://{url-id}.lambda-url.{region}.on.aws/example/test/demo`, thì giá trị raw path là `/example/test/demo`. | `/example/test/demo` |
| `rawQueryString` | Chuỗi thô chứa các tham số query string của request. Các ký tự được hỗ trợ gồm `a-z`, `A-Z`, `0-9`, `.`, `_`, `-`, `%`, `&`, `=` và `+`. | `"?parameter1=value1&parameter2=value2"` |
| `cookies` | Một mảng chứa mọi cookie được gửi trong request. | `["Cookie_1=Value_1", "Cookie_2=Value_2"]` |
| `headers` | Danh sách request header, dưới dạng cặp key-value. | `{"header1": "value1", "header2": "value2"}` |
| `queryStringParameters` | Các tham số query của request. Ví dụ, nếu request URL là `https://{url-id}.lambda-url.{region}.on.aws/example?name=Jane`, thì giá trị `queryStringParameters` là một JSON object có key `name` và value `Jane`. | `{"name": "Jane"}` |
| `requestContext` | Một object chứa thông tin bổ sung về request, như `requestId`, thời điểm của request, và identity của bên gọi nếu được cấp quyền qua AWS Identity and Access Management (IAM). |   |
| `requestContext.accountId` | AWS account ID của chủ sở hữu function. | `"123456789012"` |
| `requestContext.apiId` | ID của function URL. | `"33anwqw8fj"` |
| `requestContext.authentication` | Function URL không dùng tham số này. Lambda đặt nó thành `null`. | `null` |
| `requestContext.authorizer` | Một object chứa thông tin về identity của bên gọi, nếu function URL dùng auth type `AWS_IAM`. Nếu không, Lambda đặt nó thành `null`. |   |
| `requestContext.authorizer.iam.accessKey` | Access key của identity bên gọi. | `"AKIAIOSFODNN7EXAMPLE"` |
| `requestContext.authorizer.iam.accountId` | AWS account ID của identity bên gọi. | `"111122223333"` |
| `requestContext.authorizer.iam.callerId` | ID (user ID) của bên gọi. | `"AIDACKCEVSQ6C2EXAMPLE"` |
| `requestContext.authorizer.iam.cognitoIdentity` | Function URL không dùng tham số này. Lambda đặt nó thành `null` hoặc bỏ nó khỏi JSON. | `null` |
| `requestContext.authorizer.iam.principalOrgId` | Principal org ID gắn với identity của bên gọi. | `"AIDACKCEVSQORGEXAMPLE"` |
| `requestContext.authorizer.iam.userArn` | Amazon Resource Name (ARN) của user thuộc identity bên gọi. | `"arn:aws:iam::111122223333:user/example-user"` |
| `requestContext.authorizer.iam.userId` | User ID của identity bên gọi. | `"AIDACOSFODNN7EXAMPLE2"` |
| `requestContext.domainName` | Tên domain của function URL. | `"<url-id>.lambda-url.us-west-2.on.aws"` |
| `requestContext.domainPrefix` | Domain prefix của function URL. | `"<url-id>"` |
| `requestContext.http` | Một object chứa chi tiết về HTTP request. |   |
| `requestContext.http.method` | HTTP method dùng trong request này. Giá trị hợp lệ gồm `GET`, `POST`, `PUT`, `HEAD`, `OPTIONS`, `PATCH` và `DELETE`. | `GET` |
| `requestContext.http.path` | Đường dẫn của request. Ví dụ, nếu request URL là `https://{url-id}.lambda-url.{region}.on.aws/example/test/demo`, thì giá trị path là `/example/test/demo`. | `/example/test/demo` |
| `requestContext.http.protocol` | Giao thức của request. | `HTTP/1.1` |
| `requestContext.http.sourceIp` | Địa chỉ IP nguồn của kết nối TCP trực tiếp gửi request. | `123.123.123.123` |
| `requestContext.http.userAgent` | Giá trị request header User-Agent. | `Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) Gecko/20100101 Firefox/42.0` |
| `requestContext.requestId` | ID của invocation request. Bạn có thể dùng ID này để lần theo invocation log liên quan tới function. | `e1506fd5-9e7b-434f-bd42-4f8fa224b599` |
| `requestContext.routeKey` | Function URL không dùng tham số này. Lambda đặt nó thành `$default` làm placeholder. | `$default` |
| `requestContext.stage` | Function URL không dùng tham số này. Lambda đặt nó thành `$default` làm placeholder. | `$default` |
| `requestContext.time` | Timestamp của request. | `"07/Sep/2021:22:50:22 +0000"` |
| `requestContext.timeEpoch` | Timestamp của request, theo Unix epoch time. | `"1631055022677"` |
| `body` | Body của request. Nếu content type của request là binary, body được mã hóa base64. | `{"key1": "value1", "key2": "value2"}` |
| `pathParameters` | Function URL không dùng tham số này. Lambda đặt nó thành `null` hoặc bỏ nó khỏi JSON. | `null` |
| `isBase64Encoded` | `TRUE` nếu body là binary payload và được mã hóa base64. Ngược lại là `FALSE`. | `FALSE` |
| `stageVariables` | Function URL không dùng tham số này. Lambda đặt nó thành `null` hoặc bỏ nó khỏi JSON. | `null` |

**💡 Giải thích thêm**

Các field hay dùng trong code: `rawPath` và `requestContext.http.method` để định tuyến, `queryStringParameters` để đọc query, `body` để đọc nội dung. Nhớ kiểm tra `isBase64Encoded` trước khi đọc `body`.

### 2.2 Định dạng response payload

**📘 Theo docs AWS**

Khi function trả về response, Lambda phân tích response và chuyển nó thành một HTTP response. Response payload của function có định dạng sau:

```
{
   "statusCode": 201,
    "headers": {
        "Content-Type": "application/json",
        "My-Custom-Header": "Custom Value"
    },
    "body": "{ \"message\": \"Hello, world!\" }",
    "cookies": [
        "Cookie_1=Value1; Expires=21 Oct 2021 07:48 GMT",
        "Cookie_2=Value2; Max-Age=78000"
    ],
    "isBase64Encoded": false
}
```

Lambda tự suy ra định dạng response cho bạn. Nếu function trả về JSON hợp lệ và không trả về `statusCode`, Lambda giả định như sau:

- `statusCode` là `200`.

  > **Lưu ý**
  >
  > `statusCode` hợp lệ nằm trong khoảng từ 100 tới 599.
- `content-type` là `application/json`.
- `body` là response của function.
- `isBase64Encoded` là `false`.

Các ví dụ sau cho thấy output của Lambda Event Function được map thành response payload như thế nào, và response payload được map thành HTTP response cuối cùng như thế nào. Khi client gọi function URL, họ thấy HTTP response.

**Ví dụ output cho response dạng chuỗi**

Output của Lambda Event Function:

```
"Hello, world!"
```

Response output đã được diễn giải:

```
{
  "statusCode": 200,
  "body": "Hello, world!",
  "headers": {
    "content-type": "application/json"
  },
  "isBase64Encoded": false
}
```

HTTP response (client nhìn thấy):

```http
HTTP/2 200
date: Wed, 08 Sep 2021 18:02:24 GMT
content-type: application/json
content-length: 15

"Hello, world!"
```

**Ví dụ output cho response dạng JSON**

Output của Lambda Event Function:

```
{
  "message": "Hello, world!"
}
```

Response output đã được diễn giải:

```
{
  "statusCode": 200,
  "body": {
    "message": "Hello, world!"
  },
  "headers": {
    "content-type": "application/json"
  },
  "isBase64Encoded": false
}
```

HTTP response (client nhìn thấy):

```http
HTTP/2 200
date: Wed, 08 Sep 2021 18:02:24 GMT
content-type: application/json
content-length: 34

{
  "message": "Hello, world!"
}
```

**Ví dụ output cho response tùy chỉnh**

Output của Lambda Event Function:

```
{
   "statusCode": 201,
    "headers": {
        "Content-Type": "application/json",
        "My-Custom-Header": "Custom Value"
    },
    "body": JSON.stringify({
        "message": "Hello, world!"
    }),
    "isBase64Encoded": false
}
```

Response output đã được diễn giải:

```
{
   "statusCode": 201,
    "headers": {
        "Content-Type": "application/json",
        "My-Custom-Header": "Custom Value"
    },
    "body": JSON.stringify({
        "message": "Hello, world!"
    }),
    "isBase64Encoded": false
}
```

HTTP response (client nhìn thấy):

```http
HTTP/2 201
date: Wed, 08 Sep 2021 18:02:24 GMT
content-type: application/json
content-length: 27
my-custom-header: Custom Value

{
  "message": "Hello, world!"
}
```

### 2.3 Cookie

**📘 Theo docs AWS**

Để trả về cookie từ function, đừng tự thêm header `set-cookie`. Thay vào đó, đưa cookie vào object response payload. Lambda tự động diễn giải và thêm chúng thành các header `set-cookie` trong HTTP response, như ví dụ sau.

Output của Lambda Event Function:

```
{
   "statusCode": 201,
    "headers": {
        "Content-Type": "application/json",
        "My-Custom-Header": "Custom Value"
    },
    "body": JSON.stringify({
        "message": "Hello, world!"
    }),
    "cookies": [
        "Cookie_1=Value1; Expires=21 Oct 2021 07:48 GMT",
        "Cookie_2=Value2; Max-Age=78000"
    ],
    "isBase64Encoded": false
}
```

HTTP response (client nhìn thấy):

```http
HTTP/2 201
date: Wed, 08 Sep 2021 18:02:24 GMT
content-type: application/json
content-length: 27
my-custom-header: Custom Value
set-cookie: Cookie_1=Value2; Expires=21 Oct 2021 07:48 GMT
set-cookie: Cookie_2=Value2; Max-Age=78000

{
  "message": "Hello, world!"
}
```

# Invoking a Lambda Event Function using an Amazon API Gateway endpoint

> Nguồn: **AWS Lambda Developer Guide — Invoking a Lambda Event Function using an Amazon API Gateway endpoint**
> <https://docs.aws.amazon.com/lambda/latest/dg/services-apigateway.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

> **Phần đã lược:** phần 8 ở trang gốc có code Python và TypeScript cho event handler của Powertools. Theo chính trang này, event handler không có bản Java, nên file này bỏ hai đoạn code đó.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Chọn loại API](#1-chọn-loại-api)
2. [Thêm endpoint cho Lambda Event Function](#2-thêm-endpoint-cho-lambda-event-function)
3. [Proxy integration](#3-proxy-integration)
4. [Định dạng event](#4-định-dạng-event)
5. [Định dạng response](#5-định-dạng-response)
6. [Permission](#6-permission)
7. [Ứng dụng mẫu](#7-ứng-dụng-mẫu)
8. [Event handler của Powertools for AWS Lambda](#8-event-handler-của-powertools-for-aws-lambda)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể tạo một web API có HTTP endpoint cho Lambda Event Function bằng Amazon API Gateway. API Gateway cung cấp các công cụ để tạo và viết tài liệu cho web API định tuyến HTTP request tới Lambda Event Function. Bạn có thể bảo vệ truy cập tới API bằng các cơ chế authentication và authorization. API của bạn có thể phục vụ traffic qua internet, hoặc chỉ truy cập được bên trong VPC.

> **Mẹo**
>
> Lambda có hai cách gọi function qua HTTP endpoint: API Gateway và Lambda function URL. Nếu chưa chắc cách nào hợp với use case của bạn nhất, xem [Select a method to invoke your Lambda Event Function using an HTTP request](03-11-02-03-apig-http-invoke-decision.md).

Các resource trong API định nghĩa một hoặc nhiều method, chẳng hạn GET hoặc POST. Mỗi method có một integration định tuyến request tới một Lambda Event Function hoặc một loại integration khác. Bạn có thể định nghĩa riêng từng resource và method, hoặc dùng các loại resource và method đặc biệt để khớp với mọi request theo một mẫu. Một [proxy resource](https://docs.aws.amazon.com/apigateway/latest/developerguide/set-up-lambda-proxy-integrations.html) bắt mọi path nằm dưới một resource. Method `ANY` bắt mọi HTTP method.

**Các trang con**

- [Tutorial: Using Lambda with API Gateway](03-11-02-01-services-apigateway-tutorial.md)
- [Handling Lambda errors with an API Gateway API](03-11-02-02-services-apigateway-errors.md)
- [Select a method to invoke your Lambda Event Function using an HTTP request](03-11-02-03-apig-http-invoke-decision.md)

## 1. Chọn loại API

**📘 Theo docs AWS**

API Gateway hỗ trợ ba loại API gọi được Lambda Event Function:

- [HTTP API](https://docs.aws.amazon.com/apigateway/latest/developerguide/http-api.html): một RESTful API nhẹ, độ trễ thấp.
- [REST API](https://docs.aws.amazon.com/apigateway/latest/developerguide/apigateway-rest-api.html): một RESTful API tùy biến được, nhiều tính năng.
- [WebSocket API](https://docs.aws.amazon.com/apigateway/latest/developerguide/apigateway-websocket-api.html): một web API duy trì kết nối lâu dài với client để giao tiếp hai chiều đồng thời (full-duplex).

HTTP API và REST API đều là RESTful API, xử lý HTTP request và trả về response. HTTP API mới hơn và được xây dựng bằng API Gateway version 2 API. Các tính năng sau là mới ở HTTP API:

**Tính năng của HTTP API**

- **Deploy tự động** – Khi bạn sửa route hoặc integration, thay đổi được deploy tự động tới các stage đã bật automatic deployment.
- **Default stage** – Bạn có thể tạo một default stage (`$default`) để phục vụ request ở path gốc của URL. Với stage có tên, bạn phải đưa tên stage vào đầu path.
- **Cấu hình CORS** – Bạn có thể cấu hình API để thêm CORS header vào response trả ra, thay vì tự thêm trong function code.

REST API là loại RESTful API kinh điển mà API Gateway hỗ trợ từ khi ra mắt. Hiện REST API có nhiều tính năng tùy biến, tích hợp và quản lý hơn.

**Tính năng của REST API**

- **Các loại integration** – REST API hỗ trợ custom Lambda integration. Với custom integration, bạn có thể chỉ gửi body của request tới function, hoặc áp dụng một transform template lên request body trước khi gửi tới function.
- **Kiểm soát truy cập** – REST API hỗ trợ nhiều lựa chọn hơn cho authentication và authorization.
- **Monitoring và tracing** – REST API hỗ trợ AWS X-Ray tracing và thêm các tùy chọn logging.

Để xem so sánh chi tiết, xem [Choose between HTTP APIs and REST APIs](https://docs.aws.amazon.com/apigateway/latest/developerguide/http-api-vs-rest.html) trong *API Gateway Developer Guide*.

WebSocket API cũng dùng API Gateway version 2 API và hỗ trợ một tập tính năng tương tự. Dùng WebSocket API cho các ứng dụng hưởng lợi từ một kết nối lâu dài giữa client và API. WebSocket API cung cấp giao tiếp full-duplex, nghĩa là cả client và API đều có thể gửi message liên tục mà không cần chờ response.

HTTP API hỗ trợ một định dạng event đơn giản hơn (version 2.0). Để xem ví dụ event từ một HTTP API, xem [Create AWS Lambda proxy integrations for HTTP APIs in API Gateway](https://docs.aws.amazon.com/apigateway/latest/developerguide/http-api-develop-integrations-lambda.html).

Để biết thêm thông tin, xem [Create AWS Lambda proxy integrations for HTTP APIs in API Gateway](https://docs.aws.amazon.com/apigateway/latest/developerguide/http-api-develop-integrations-lambda.html).

**💡 Giải thích thêm**

| Bạn cần | Loại API |
| --- | --- |
| Nhẹ, độ trễ thấp, tự deploy, cấu hình sẵn CORS | HTTP API |
| Custom integration, nhiều lựa chọn authentication/authorization, X-Ray tracing | REST API |
| Kết nối lâu dài, hai bên gửi message bất cứ lúc nào | WebSocket API |

## 2. Thêm endpoint cho Lambda Event Function

**📘 Theo docs AWS**

**Để thêm một public endpoint cho Lambda Event Function**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn một function.
3. Trong **Function overview**, chọn **Add trigger**.
4. Chọn **API Gateway**.
5. Chọn **Create an API** hoặc **Use an existing API**.
   1. **New API:** Với **API type**, chọn **HTTP API**. Để biết thêm thông tin, xem [Chọn loại API](#1-chọn-loại-api).
   2. **Existing API:** Chọn API trong danh sách thả xuống hoặc nhập API ID (ví dụ, r3pmxmplak).
6. Với **Security**, chọn **Open**.
7. Chọn **Add**.

## 3. Proxy integration

**📘 Theo docs AWS**

API của API Gateway gồm các stage, resource, method và integration. Stage và resource quyết định path của endpoint:

**Định dạng path của API**

- `/prod/` – Stage `prod` và resource gốc.
- `/prod/user` – Stage `prod` và resource `user`.
- `/dev/{proxy+}` – Mọi route trong stage `dev`.
- `/` – (HTTP API) Default stage và resource gốc.

Một Lambda integration ánh xạ một tổ hợp path và HTTP method tới một Lambda Event Function. Bạn có thể cấu hình API Gateway để truyền nguyên body của HTTP request (custom integration), hoặc để gói request body vào một tài liệu chứa toàn bộ thông tin của request, gồm header, resource, path và method.

Để biết thêm thông tin, xem [Lambda proxy integrations in API Gateway](https://docs.aws.amazon.com/apigateway/latest/developerguide/set-up-lambda-proxy-integrations.html).

## 4. Định dạng event

**📘 Theo docs AWS**

Amazon API Gateway gọi function của bạn theo kiểu [đồng bộ](03-08-01-invocation-sync.md), với một event chứa biểu diễn JSON của HTTP request. Với custom integration, event là body của request. Với proxy integration, event có cấu trúc định sẵn. Để xem ví dụ proxy event từ một API Gateway REST API, xem [Input format of a Lambda function for proxy integration](https://docs.aws.amazon.com/apigateway/latest/developerguide/set-up-lambda-proxy-integrations.html#api-gateway-simple-proxy-for-lambda-input-format) trong *API Gateway Developer Guide*.

## 5. Định dạng response

**📘 Theo docs AWS**

API Gateway chờ response từ function rồi chuyển kết quả cho bên gọi. Với custom integration, bạn định nghĩa một integration response và một method response để chuyển output của function thành HTTP response. Với proxy integration, function phải trả về một biểu diễn của response theo một định dạng cụ thể.

Ví dụ sau cho thấy một response object từ một function Node.js. Response object này biểu diễn một HTTP response thành công chứa một tài liệu JSON.

**Ví dụ index.mjs – Response object của proxy integration (Node.js)**

```json
var response = {
      "statusCode": 200,
      "headers": {
        "Content-Type": "application/json"
      },
      "isBase64Encoded": false,
      "multiValueHeaders": { 
        "X-Custom-Header": ["My value", "My other value"],
      },
      "body": "{\n  \"TotalCodeSize\": 104330022,\n  \"FunctionCount\": 26\n}"
    }
```

Lambda runtime serialize response object thành JSON và gửi nó tới API. API parse response và dùng nó để tạo một HTTP response, rồi gửi tới client đã tạo request ban đầu.

**Ví dụ HTTP response**

```
< HTTP/1.1 200 OK
  < Content-Type: application/json
  < Content-Length: 55
  < Connection: keep-alive
  < x-amzn-RequestId: 32998fea-xmpl-4268-8c72-16138d629356
  < X-Custom-Header: My value
  < X-Custom-Header: My other value
  < X-Amzn-Trace-Id: Root=1-5e6aa925-ccecxmplbae116148e52f036
  <
  {
    "TotalCodeSize": 104330022,
    "FunctionCount": 26
  }
```

**💡 Giải thích thêm**

| | Custom integration | Proxy integration |
| --- | --- | --- |
| Event function nhận | Body của request | Tài liệu có đủ header, resource, path, method và body |
| Response function trả | Tùy bạn, API Gateway chuyển đổi qua integration response và method response | Phải đúng định dạng: `statusCode`, `headers`, `body`… |

Trong ví dụ, `body` là một **chuỗi** chứa JSON (các dấu `"` bên trong được escape), không phải một object. Mỗi giá trị trong `multiValueHeaders` trở thành một dòng header riêng: `X-Custom-Header` xuất hiện hai lần trong HTTP response.

## 6. Permission

**📘 Theo docs AWS**

Amazon API Gateway có được permission gọi function từ [resource-based policy](03-23-02-02-00-access-control-resource-based.md) của function. Bạn có thể cấp permission gọi cho cả một API, hoặc cấp quyền giới hạn cho một stage, resource hay method.

Khi bạn thêm API vào function bằng Lambda console, bằng API Gateway console, hoặc trong một AWS SAM template, resource-based policy của function được cập nhật tự động. Sau đây là một function policy ví dụ.

**Ví dụ function policy**

```json
{
  "Version":"2012-10-17",		 	 	 
  "Id": "default",
  "Statement": [
    {
      "Sid": "nodejs-apig-functiongetEndpointPermissionProd-BWDBXMPLXE2F",
      "Effect": "Allow",
      "Principal": {
        "Service": "apigateway.amazonaws.com"
      },
      "Action": "lambda:InvokeFunction",
      "Resource": "arn:aws:lambda:us-east-2:111122223333:function:nodejs-apig-function-1G3MXMPLXVXYI",
      "Condition": {
        "StringEquals": {
          "aws:SourceAccount": "111122223333"
        },
        "ArnLike": {
          "aws:SourceArn": "arn:aws:execute-api:us-east-2:111122223333:ktyvxmpls1/*/GET/"
        }
      }
    }
  ]
}
```

Bạn có thể tự quản lý permission trong function policy bằng các API operation sau:

- [AddPermission](https://docs.aws.amazon.com/lambda/latest/api/API_AddPermission.html)
- [RemovePermission](https://docs.aws.amazon.com/lambda/latest/api/API_RemovePermission.html)
- [GetPolicy](https://docs.aws.amazon.com/lambda/latest/api/API_GetPolicy.html)

Để cấp permission gọi cho một API đã có, dùng lệnh `add-permission`. Ví dụ:

```
aws lambda add-permission \
  --function-name my-function \
  --statement-id apigateway-get --action lambda:InvokeFunction \
  --principal apigateway.amazonaws.com \
  --source-arn "arn:aws:execute-api:us-east-2:123456789012:mnh1xmpli7/default/GET/"
```

Bạn sẽ thấy output sau:

```
{
    "Statement": "{\"Sid\":\"apigateway-test-2\",\"Effect\":\"Allow\",\"Principal\":{\"Service\":\"apigateway.amazonaws.com\"},\"Action\":\"lambda:InvokeFunction\",\"Resource\":\"arn:aws:lambda:us-east-2:123456789012:function:my-function\",\"Condition\":{\"ArnLike\":{\"AWS:SourceArn\":\"arn:aws:execute-api:us-east-2:123456789012:mnh1xmpli7/default/GET\"}}}"
}
```

> **Lưu ý**
>
> Nếu function và API ở hai AWS Region khác nhau, Region identifier trong source ARN phải khớp với Region của function, không phải Region của API. Khi API Gateway gọi một function, nó dùng một resource ARN dựa trên ARN của API nhưng được sửa lại cho khớp với Region của function.

Source ARN trong ví dụ này cấp permission cho một integration trên method GET của resource gốc trong default stage của một API có ID `mnh1xmpli7`. Bạn có thể dùng dấu sao trong source ARN để cấp permission cho nhiều stage, method hoặc resource.

**Các mẫu resource**

- `mnh1xmpli7/*/GET/*` – Method GET trên mọi resource ở mọi stage.
- `mnh1xmpli7/prod/ANY/user` – Method ANY trên resource `user` trong stage `prod`.
- `mnh1xmpli7/*/*/*` – Mọi method trên mọi resource ở mọi stage.

Để biết chi tiết về cách xem policy và gỡ statement, xem [Working with resource-based policies in Lambda](03-23-02-02-00-access-control-resource-based.md).

**💡 Giải thích thêm**

Phần cuối của source ARN đọc theo thứ tự `API ID / stage / method / resource`.

Output mẫu không khớp hẳn với lệnh phía trên nó: lệnh đặt `--statement-id apigateway-get`, còn output ghi `"Sid": "apigateway-test-2"`. Khi chạy thật, `Sid` là giá trị bạn truyền vào.

## 7. Ứng dụng mẫu

**📘 Theo docs AWS**

Ứng dụng mẫu [API Gateway with Node.js](https://github.com/awsdocs/aws-lambda-developer-guide/tree/main/sample-apps/nodejs-apig) gồm một function cùng một AWS SAM template tạo REST API có bật AWS X-Ray tracing. Nó cũng có các script để deploy, gọi function, test API và dọn dẹp.

## 8. Event handler của Powertools for AWS Lambda

**📘 Theo docs AWS**

Event handler trong bộ công cụ Powertools for AWS Lambda cung cấp routing, middleware, cấu hình CORS, tạo OpenAPI spec, kiểm tra request, xử lý lỗi và nhiều tính năng hữu ích khác khi viết Lambda Event Function được gọi bởi API Gateway endpoint (HTTP hoặc REST). Tiện ích event handler có cho Python và TypeScript/JavaScript. Để biết thêm thông tin, xem [Event Handler REST API](https://docs.aws.amazon.com/powertools/python/latest/core/event_handler/api_gateway/) trong *tài liệu Powertools for AWS Lambda (Python)* và [Event Handler HTTP API](https://docs.aws.amazon.com/powertools/typescript/latest/features/event-handler/http/) trong *tài liệu Powertools for AWS Lambda (TypeScript)*.

# Select a method to invoke your Lambda Event Function using an HTTP request

> Nguồn: **AWS Lambda Developer Guide — Select a method to invoke your Lambda Event Function using an HTTP request**
> <https://docs.aws.amazon.com/lambda/latest/dg/furls-http-invoke-decision.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Các lựa chọn khi chọn cách gọi qua HTTP](#1-các-lựa-chọn-khi-chọn-cách-gọi-qua-http)
2. [Khuyến nghị nếu bạn đã biết yêu cầu của mình](#2-khuyến-nghị-nếu-bạn-đã-biết-yêu-cầu-của-mình)
3. [Điều cần cân nhắc khi chọn cách gọi Lambda Event Function](#3-điều-cần-cân-nhắc-khi-chọn-cách-gọi-lambda-event-function)
4. [Chọn cách gọi Lambda Event Function](#4-chọn-cách-gọi-lambda-event-function)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Nhiều use case phổ biến của Lambda liên quan tới việc gọi Event Function bằng một HTTP request. Ví dụ, bạn có thể muốn một web application gọi function qua request từ trình duyệt. Lambda Event Function cũng có thể dùng để tạo REST API đầy đủ, xử lý tương tác của user từ mobile app, xử lý dữ liệu từ dịch vụ bên ngoài qua HTTP call, hoặc tạo webhook tùy chỉnh.

Các mục sau giải thích bạn có những lựa chọn nào để gọi Lambda qua HTTP, và cung cấp thông tin giúp bạn quyết định đúng cho use case cụ thể của mình.

## 1. Các lựa chọn khi chọn cách gọi qua HTTP

**📘 Theo docs AWS**

Lambda có hai cách chính để gọi function bằng HTTP request: [function URL](03-08-09-00-urls-configuration.md) và [API Gateway](03-11-02-00-services-apigateway.md). Các khác biệt chính giữa hai lựa chọn này như sau:

- **Lambda function URL** cung cấp một HTTP endpoint đơn giản, trực tiếp cho Lambda Event Function. Chúng được tối ưu cho sự đơn giản và hiệu quả chi phí, và là con đường nhanh nhất để đưa một Lambda Event Function ra ngoài qua HTTP.
- **API Gateway** là dịch vụ nâng cao hơn để xây dựng API đầy đủ tính năng. API Gateway được tối ưu để xây dựng và quản lý API production ở quy mô lớn, và cung cấp bộ công cụ toàn diện cho bảo mật, giám sát và quản lý traffic.

## 2. Khuyến nghị nếu bạn đã biết yêu cầu của mình

**📘 Theo docs AWS**

Nếu bạn đã rõ yêu cầu của mình, đây là các khuyến nghị cơ bản của chúng tôi:

Chúng tôi khuyến nghị **[function URL](03-08-09-00-urls-configuration.md)** cho ứng dụng đơn giản hoặc prototype, khi bạn chỉ cần các phương thức xác thực cơ bản và cách xử lý request/response cơ bản, và muốn giữ chi phí cùng độ phức tạp ở mức tối thiểu.

**[API Gateway](03-11-02-00-services-apigateway.md)** là lựa chọn tốt hơn cho ứng dụng production ở quy mô lớn, hoặc cho các trường hợp cần tính năng nâng cao hơn như hỗ trợ [OpenAPI Description](https://www.openapis.org/), nhiều tùy chọn xác thực, custom domain name, hoặc xử lý request/response phong phú gồm throttling, caching và biến đổi request/response.

## 3. Điều cần cân nhắc khi chọn cách gọi Lambda Event Function

**📘 Theo docs AWS**

Khi chọn giữa function URL và API Gateway, bạn cần cân nhắc các yếu tố sau:

- Nhu cầu xác thực, chẳng hạn bạn có cần OAuth hoặc Amazon Cognito để xác thực user hay không
- Yêu cầu về scaling và độ phức tạp của API bạn muốn triển khai
- Bạn có cần các tính năng nâng cao như validate request và định dạng request/response hay không
- Yêu cầu về giám sát
- Mục tiêu chi phí

Khi hiểu các yếu tố này, bạn có thể chọn lựa chọn cân bằng tốt nhất giữa yêu cầu về bảo mật, độ phức tạp và chi phí.

Thông tin sau tóm tắt các khác biệt chính giữa hai lựa chọn.

### 3.1 Xác thực

**📘 Theo docs AWS**

- **Function URL** cung cấp các tùy chọn xác thực cơ bản qua AWS Identity and Access Management (IAM). Bạn có thể cấu hình endpoint là công khai (không xác thực) hoặc yêu cầu xác thực IAM. Với xác thực IAM, bạn có thể dùng AWS credential tiêu chuẩn hoặc IAM role để kiểm soát truy cập. Cách này dễ thiết lập, nhưng cung cấp ít tùy chọn so với các phương thức xác thực khác.
- **API Gateway** cho bạn dùng nhiều tùy chọn xác thực toàn diện hơn. Ngoài xác thực IAM, bạn có thể dùng [Lambda authorizer](https://docs.aws.amazon.com/apigateway/latest/developerguide/apigateway-use-lambda-authorizer.html) (logic xác thực tùy chỉnh), [Amazon Cognito](https://docs.aws.amazon.com/cognito/latest/developerguide/what-is-amazon-cognito.html) user pool, và các flow OAuth2.0. Sự linh hoạt này cho phép bạn triển khai các cơ chế xác thực phức tạp, gồm nhà cung cấp xác thực bên thứ ba, xác thực dựa trên token và xác thực đa yếu tố.

### 3.2 Xử lý request/response

**📘 Theo docs AWS**

- **Function URL** cung cấp khả năng xử lý HTTP request và response cơ bản. Chúng hỗ trợ các HTTP method tiêu chuẩn và có sẵn hỗ trợ cross-origin resource sharing (CORS). Chúng xử lý được JSON payload và query parameter một cách tự nhiên, nhưng không có khả năng biến đổi hoặc validate request. Việc xử lý response cũng đơn giản như vậy – client nhận response từ Lambda Event Function đúng như Lambda trả về.
- **API Gateway** cung cấp khả năng xử lý request và response tinh vi. Bạn có thể định nghĩa request validator, biến đổi request và response bằng mapping template, thiết lập request/response header, và triển khai response caching. API Gateway cũng hỗ trợ binary payload và custom domain name, và có thể sửa response trước khi chúng tới client. Bạn có thể thiết lập model để validate và biến đổi request/response bằng JSON Schema.

### 3.3 Scaling

**📘 Theo docs AWS**

- **Function URL** scale trực tiếp theo giới hạn concurrency của Lambda Event Function và xử lý traffic tăng đột biến bằng cách scale function lên tới giới hạn concurrency tối đa đã cấu hình. Khi đạt giới hạn đó, Lambda trả lời các request thêm vào bằng response HTTP 429. Không có cơ chế queue tích hợp sẵn, nên việc xử lý scaling phụ thuộc hoàn toàn vào cấu hình của Lambda Event Function. Mặc định, Lambda Event Function có giới hạn 1.000 concurrent execution mỗi AWS Region.
- **API Gateway** cung cấp thêm khả năng scaling bên trên khả năng scaling của Lambda. Nó có sẵn queue request và kiểm soát throttling, cho phép bạn quản lý traffic tăng đột biến êm hơn. Mặc định, API Gateway xử lý được tối đa 10.000 request mỗi giây mỗi region, với burst capacity 5.000 request mỗi giây. Nó cũng cung cấp công cụ để throttle request ở các cấp khác nhau (API, stage hoặc method) nhằm bảo vệ backend của bạn.

### 3.4 Giám sát

**📘 Theo docs AWS**

- **Function URL** cung cấp khả năng giám sát cơ bản qua Amazon CloudWatch metric, gồm số request, độ trễ và tỷ lệ lỗi. Bạn dùng được các metric và log Lambda tiêu chuẩn, cho thấy các request thô đi vào function. Chúng cho bạn khả năng quan sát vận hành thiết yếu, nhưng các metric chủ yếu tập trung vào việc chạy function.
- **API Gateway** cung cấp khả năng giám sát toàn diện, gồm các tùy chọn metric chi tiết, logging và tracing. Bạn có thể giám sát API call, độ trễ, tỷ lệ lỗi và tỷ lệ cache hit/miss qua CloudWatch. API Gateway cũng tích hợp với AWS X-Ray cho distributed tracing và cung cấp định dạng log tùy chỉnh được.

### 3.5 Chi phí

**📘 Theo docs AWS**

- **Function URL** theo mô hình giá Lambda tiêu chuẩn – bạn chỉ trả tiền cho function invocation và thời gian tính toán. Bản thân URL endpoint không có phí bổ sung. Điều này khiến nó là lựa chọn hiệu quả về chi phí cho API đơn giản hoặc ứng dụng có traffic thấp, nếu bạn không cần các tính năng bổ sung của API Gateway.
- **API Gateway** có [free tier](https://aws.amazon.com/api-gateway/pricing/#Free_Tier) gồm một triệu API call nhận được cho REST API và một triệu API call nhận được cho HTTP API. Sau đó, API Gateway tính phí cho API call, truyền dữ liệu và caching (nếu bật). Xem [trang giá](https://aws.amazon.com/api-gateway/pricing/) của API Gateway để hiểu chi phí cho use case của bạn.

### 3.6 Các tính năng khác

**📘 Theo docs AWS**

- **Function URL** được thiết kế cho sự đơn giản và tích hợp trực tiếp với Lambda. Chúng hỗ trợ cả HTTP lẫn HTTPS endpoint, có sẵn hỗ trợ CORS, và cung cấp dual-stack endpoint (IPv4 và IPv6). Chúng thiếu các tính năng nâng cao, nhưng rất phù hợp với các tình huống bạn cần một cách nhanh, đơn giản để đưa Lambda Event Function ra ngoài qua HTTP.
- **API Gateway** có thêm nhiều tính năng như API versioning, quản lý stage, API key cho usage plan, tài liệu API qua Swagger/OpenAPI, WebSocket API, private API bên trong VPC, và tích hợp WAF để tăng bảo mật. Nó cũng hỗ trợ canary deployment, mock integration để test, và tích hợp với các dịch vụ AWS khác ngoài Lambda.

**💡 Giải thích thêm**

| | Function URL | API Gateway |
| --- | --- | --- |
| Xác thực | IAM hoặc công khai | IAM, Lambda authorizer, Cognito, OAuth2.0 |
| Validate, biến đổi request/response | Không | Có |
| Khi vượt giới hạn | Trả về 429, không có queue | Có queue request và throttling nhiều cấp |
| Custom domain name, WAF, WebSocket | Trang này chỉ nêu cho API Gateway | Có |
| Phí ngoài Lambda | Không | Có, sau free tier |
| Hợp với | App đơn giản, prototype | Production quy mô lớn, cần tính năng nâng cao |

## 4. Chọn cách gọi Lambda Event Function

**📘 Theo docs AWS**

Giờ bạn đã đọc về các tiêu chí chọn giữa Lambda function URL và API Gateway cùng các khác biệt chính giữa chúng, bạn có thể chọn lựa chọn đáp ứng tốt nhất nhu cầu của mình và dùng các tài nguyên sau để bắt đầu.

### 4.1 Function URL

**📘 Theo docs AWS**

**Bắt đầu với function URL bằng các tài nguyên sau**

- Làm theo tutorial [Creating a Lambda Event Function with a function URL](03-08-09-05-urls-webhook-tutorial.md)
- Tìm hiểu thêm về function URL trong chương [Creating and managing Lambda function URLs](03-08-09-00-urls-configuration.md) của hướng dẫn này
- Thử tutorial có hướng dẫn trong console **Create a simple web app** bằng cách sau:

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Mở help panel bằng cách chọn biểu tượng ở góc trên bên phải màn hình.

   ![Sơ đồ cho thấy thanh công cụ Lambda console và biểu tượng help panel ở góc trên bên phải](https://docs.aws.amazon.com/lambda/latest/dg/images/console_help_screenshot.png)
3. Chọn **Tutorials**.
4. Trong **Create a simple web app**, chọn **Start tutorial**.

### 4.2 API Gateway

**📘 Theo docs AWS**

**Bắt đầu với Lambda và API Gateway bằng các tài nguyên sau**

- Làm theo tutorial [Using Lambda with API Gateway](03-11-02-01-services-apigateway-tutorial.md) để tạo một REST API tích hợp với backend là một Lambda Event Function.
- Tìm hiểu thêm về các loại API mà API Gateway cung cấp trong các mục sau của *Amazon API Gateway Developer Guide*:
  - [API Gateway REST APIs](https://docs.aws.amazon.com/apigateway/latest/developerguide/apigateway-rest-api.html)
  - [API Gateway HTTP APIs](https://docs.aws.amazon.com/apigateway/latest/developerguide/http-api.html)
  - [API Gateway WebSocket APIs](https://docs.aws.amazon.com/apigateway/latest/developerguide/apigateway-websocket-api.html)
- Thử một hoặc nhiều ví dụ trong mục [Tutorials and workshops](https://docs.aws.amazon.com/apigateway/latest/developerguide/api-gateway-tutorials.html) của *Amazon API Gateway Developer Guide*.

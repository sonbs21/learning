# Select a method to invoke your Lambda Event Function using an HTTP request

> Nguồn: **AWS Lambda Developer Guide — Select a method to invoke your Lambda Event Function using an HTTP request**
> <https://docs.aws.amazon.com/lambda/latest/dg/apig-http-invoke-decision.html>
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
3. [Những điều cần cân nhắc khi chọn cách gọi Lambda Event Function](#3-những-điều-cần-cân-nhắc-khi-chọn-cách-gọi-lambda-event-function)
   - [3.1. Authentication](#31-authentication)
   - [3.2. Xử lý request/response](#32-xử-lý-requestresponse)
   - [3.3. Scaling](#33-scaling)
   - [3.4. Monitoring](#34-monitoring)
   - [3.5. Chi phí](#35-chi-phí)
   - [3.6. Các tính năng khác](#36-các-tính-năng-khác)
4. [Chọn cách gọi Lambda Event Function](#4-chọn-cách-gọi-lambda-event-function)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Nhiều use case phổ biến của Lambda cần gọi Event Function bằng HTTP request. Ví dụ, bạn có thể muốn một web application gọi function qua một request từ trình duyệt. Lambda Event Function cũng có thể được dùng để tạo REST API đầy đủ, xử lý tương tác người dùng từ mobile app, xử lý dữ liệu từ service bên ngoài qua HTTP call, hoặc tạo webhook tùy chỉnh.

Các phần sau giải thích bạn có những lựa chọn nào để gọi Lambda qua HTTP, và cung cấp thông tin giúp bạn quyết định đúng cho use case của mình.

## 1. Các lựa chọn khi chọn cách gọi qua HTTP

**📘 Theo docs AWS**

Lambda có hai cách chính để gọi function bằng HTTP request: [function URL](03-08-09-00-urls-configuration.md) và [API Gateway](03-11-02-00-services-apigateway.md). Khác biệt chính giữa hai lựa chọn này như sau:

- **Lambda function URL** cung cấp một HTTP endpoint đơn giản, trực tiếp cho một Lambda Event Function. Chúng được tối ưu cho sự đơn giản và tiết kiệm chi phí, và là con đường nhanh nhất để đưa một Lambda Event Function ra HTTP.
- **API Gateway** là một service nâng cao hơn để xây dựng các API đầy đủ tính năng. API Gateway được tối ưu cho việc xây dựng và quản lý production API ở quy mô lớn, và cung cấp các công cụ toàn diện cho bảo mật, monitoring và quản lý traffic.

## 2. Khuyến nghị nếu bạn đã biết yêu cầu của mình

**📘 Theo docs AWS**

Nếu bạn đã rõ yêu cầu của mình, đây là các khuyến nghị cơ bản của chúng tôi:

Chúng tôi khuyến nghị **[function URL](03-08-09-00-urls-configuration.md)** cho các ứng dụng đơn giản hoặc prototype, khi bạn chỉ cần các cách authentication và xử lý request/response cơ bản, và muốn giữ chi phí cùng độ phức tạp ở mức tối thiểu.

**[API Gateway](03-11-02-00-services-apigateway.md)** là lựa chọn tốt hơn cho các ứng dụng production ở quy mô lớn, hoặc khi bạn cần các tính năng nâng cao hơn như hỗ trợ [OpenAPI Description](https://www.openapis.org/), nhiều lựa chọn authentication, custom domain name, hoặc xử lý request/response phong phú gồm throttling, caching và biến đổi request/response.

## 3. Những điều cần cân nhắc khi chọn cách gọi Lambda Event Function

**📘 Theo docs AWS**

Khi chọn giữa function URL và API Gateway, bạn cần cân nhắc các yếu tố sau:

- Nhu cầu authentication, chẳng hạn bạn có cần OAuth hoặc Amazon Cognito để xác thực người dùng không
- Yêu cầu scaling và độ phức tạp của API bạn muốn triển khai
- Bạn có cần các tính năng nâng cao như kiểm tra request và định dạng request/response không
- Yêu cầu monitoring
- Mục tiêu chi phí

Khi hiểu các yếu tố này, bạn có thể chọn phương án cân bằng tốt nhất giữa yêu cầu về bảo mật, độ phức tạp và chi phí.

Thông tin sau tóm tắt các khác biệt chính giữa hai lựa chọn.

### 3.1. Authentication

**📘 Theo docs AWS**

- **Function URL** cung cấp các lựa chọn authentication cơ bản qua AWS Identity and Access Management (IAM). Bạn có thể cấu hình endpoint là public (không authentication) hoặc yêu cầu IAM authentication. Với IAM authentication, bạn có thể dùng AWS credential tiêu chuẩn hoặc IAM role để kiểm soát truy cập. Tuy thiết lập đơn giản, cách này cho ít lựa chọn hơn so với các cách authentication khác.
- **API Gateway** cho bạn nhiều lựa chọn authentication toàn diện hơn. Ngoài IAM authentication, bạn có thể dùng [Lambda authorizer](https://docs.aws.amazon.com/apigateway/latest/developerguide/apigateway-use-lambda-authorizer.html) (logic authentication tùy chỉnh), user pool của [Amazon Cognito](https://docs.aws.amazon.com/cognito/latest/developerguide/what-is-amazon-cognito.html), và các luồng OAuth2.0. Sự linh hoạt này cho phép bạn triển khai các cơ chế authentication phức tạp, gồm nhà cung cấp authentication bên thứ ba, authentication dựa trên token và multi-factor authentication.

### 3.2. Xử lý request/response

**📘 Theo docs AWS**

- **Function URL** cung cấp khả năng xử lý HTTP request và response cơ bản. Chúng hỗ trợ các HTTP method tiêu chuẩn và có sẵn hỗ trợ cross-origin resource sharing (CORS). Chúng xử lý JSON payload và query parameter một cách tự nhiên, nhưng không có khả năng biến đổi hay kiểm tra request. Việc xử lý response cũng đơn giản như vậy: client nhận response từ Lambda Event Function đúng như Lambda trả về.
- **API Gateway** cung cấp khả năng xử lý request và response tinh vi. Bạn có thể định nghĩa request validator, biến đổi request và response bằng mapping template, thiết lập request/response header, và triển khai response caching. API Gateway cũng hỗ trợ binary payload và custom domain name, và có thể sửa response trước khi chúng tới client. Bạn có thể thiết lập model để kiểm tra và biến đổi request/response bằng JSON Schema.

### 3.3. Scaling

**📘 Theo docs AWS**

- **Function URL** scale trực tiếp theo giới hạn concurrency của Lambda Event Function, và xử lý traffic tăng đột biến bằng cách scale function tới giới hạn concurrency tối đa đã cấu hình. Khi đạt giới hạn đó, Lambda trả về HTTP 429 cho các request tiếp theo. Không có cơ chế xếp hàng tích hợp sẵn, nên việc scale phụ thuộc hoàn toàn vào cấu hình của Lambda Event Function. Mặc định, Lambda Event Function có giới hạn 1.000 concurrent execution cho mỗi AWS Region.
- **API Gateway** cung cấp thêm khả năng scaling ngoài scaling của chính Lambda. Nó có sẵn cơ chế xếp hàng request và throttling, cho phép bạn quản lý traffic tăng đột biến êm hơn. Mặc định, API Gateway có thể xử lý tới 10.000 request mỗi giây cho mỗi Region, với burst capacity là 5.000 request mỗi giây. Nó cũng cung cấp công cụ để throttle request ở các mức khác nhau (API, stage hoặc method) nhằm bảo vệ backend.

### 3.4. Monitoring

**📘 Theo docs AWS**

- **Function URL** cung cấp monitoring cơ bản qua các metric của Amazon CloudWatch, gồm số request, độ trễ và tỷ lệ lỗi. Bạn có các Lambda metric và log tiêu chuẩn, cho thấy các request thô đi vào function. Tuy điều này cho bạn khả năng quan sát vận hành thiết yếu, các metric chủ yếu tập trung vào việc thực thi function.
- **API Gateway** cung cấp khả năng monitoring toàn diện, gồm metric chi tiết, logging và các tùy chọn tracing. Bạn có thể theo dõi API call, độ trễ, tỷ lệ lỗi và tỷ lệ cache hit/miss qua CloudWatch. API Gateway cũng tích hợp với AWS X-Ray để tracing phân tán, và cung cấp định dạng logging tùy chỉnh được.

### 3.5. Chi phí

**📘 Theo docs AWS**

- **Function URL** theo mô hình giá Lambda tiêu chuẩn: bạn chỉ trả tiền cho function invocation và thời gian tính toán. Không có phí thêm cho bản thân URL endpoint. Điều này làm nó thành lựa chọn tiết kiệm cho API đơn giản hoặc ứng dụng ít traffic, nếu bạn không cần các tính năng bổ sung của API Gateway.
- **API Gateway** có một [free tier](https://aws.amazon.com/api-gateway/pricing/#Free_Tier) gồm một triệu API call nhận được cho REST API và một triệu API call nhận được cho HTTP API. Sau đó, API Gateway tính phí cho API call, data transfer và caching (nếu bật). Xem [trang giá](https://aws.amazon.com/api-gateway/pricing/) của API Gateway để hiểu chi phí cho use case của bạn.

### 3.6. Các tính năng khác

**📘 Theo docs AWS**

- **Function URL** được thiết kế cho sự đơn giản và tích hợp trực tiếp với Lambda. Chúng hỗ trợ cả HTTP và HTTPS endpoint, có sẵn hỗ trợ CORS, và cung cấp endpoint dual-stack (IPv4 và IPv6). Tuy thiếu các tính năng nâng cao, chúng rất hợp với các tình huống bạn cần một cách nhanh, đơn giản để đưa Lambda Event Function ra HTTP.
- **API Gateway** có nhiều tính năng bổ sung như API versioning, quản lý stage, API key cho usage plan, tài liệu API qua Swagger/OpenAPI, WebSocket API, private API trong một VPC, và tích hợp WAF để tăng bảo mật. Nó cũng hỗ trợ canary deployment, mock integration để test, và tích hợp với các AWS service khác ngoài Lambda.

**💡 Giải thích thêm**

| Tiêu chí | Function URL | API Gateway |
| --- | --- | --- |
| Authentication | Public hoặc IAM | IAM, Lambda authorizer, Amazon Cognito, OAuth2.0 |
| Kiểm tra, biến đổi request/response | Không | Có |
| Khi traffic tăng đột biến | Trả 429 khi chạm giới hạn concurrency | Có sẵn xếp hàng và throttling ở nhiều mức |
| Tracing phân tán | Trang này không nhắc tới | Tích hợp X-Ray |
| Phí thêm ngoài Lambda | Không | Có, sau free tier |

## 4. Chọn cách gọi Lambda Event Function

**📘 Theo docs AWS**

Giờ bạn đã đọc về các tiêu chí chọn giữa Lambda function URL và API Gateway cùng khác biệt chính giữa chúng, bạn có thể chọn phương án đáp ứng nhu cầu tốt nhất và dùng các tài nguyên sau để bắt đầu.

**Function URL**

**Bắt đầu với function URL bằng các tài nguyên sau**

- Làm theo tutorial [Creating a Lambda Event Function with a function URL](03-08-09-05-urls-webhook-tutorial.md)
- Tìm hiểu thêm về function URL trong chương [Creating and managing Lambda function URLs](03-08-09-00-urls-configuration.md) của hướng dẫn này
- Thử tutorial có hướng dẫn trong console **Create a simple web app** bằng cách làm như sau:

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Mở help panel bằng cách chọn biểu tượng ở góc trên bên phải màn hình.

   ![Hình cho thấy thanh công cụ của Lambda console và biểu tượng help panel ở góc trên bên phải](https://docs.aws.amazon.com/lambda/latest/dg/images/console_help_screenshot.png)

3. Chọn **Tutorials**.
4. Trong **Create a simple web app**, chọn **Start tutorial**.

**API Gateway**

**Bắt đầu với Lambda và API Gateway bằng các tài nguyên sau**

- Làm theo tutorial [Using Lambda with API Gateway](03-11-02-01-services-apigateway-tutorial.md) để tạo một REST API tích hợp với Lambda Event Function làm backend.
- Tìm hiểu thêm về các loại API mà API Gateway cung cấp trong các phần sau của *Amazon API Gateway Developer Guide*:
  - [API Gateway REST APIs](https://docs.aws.amazon.com/apigateway/latest/developerguide/apigateway-rest-api.html)
  - [API Gateway HTTP APIs](https://docs.aws.amazon.com/apigateway/latest/developerguide/http-api.html)
  - [API Gateway WebSocket APIs](https://docs.aws.amazon.com/apigateway/latest/developerguide/apigateway-websocket-api.html)
- Thử một hoặc nhiều ví dụ trong phần [Tutorials and workshops](https://docs.aws.amazon.com/apigateway/latest/developerguide/api-gateway-tutorials.html) của *Amazon API Gateway Developer Guide*.

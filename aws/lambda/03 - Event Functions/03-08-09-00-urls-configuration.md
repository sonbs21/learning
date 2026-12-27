# Creating and managing Lambda function URLs

> Nguồn: **AWS Lambda Developer Guide — Creating and managing Lambda function URLs**
> <https://docs.aws.amazon.com/lambda/latest/dg/urls-configuration.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Tạo function URL (console)](#1-tạo-function-url-console)
2. [Tạo function URL (AWS CLI)](#2-tạo-function-url-aws-cli)
3. [Thêm function URL vào CloudFormation template](#3-thêm-function-url-vào-cloudformation-template)
4. [Cross-origin resource sharing (CORS)](#4-cross-origin-resource-sharing-cors)
5. [Throttle function URL](#5-throttle-function-url)
6. [Vô hiệu hóa function URL](#6-vô-hiệu-hóa-function-url)
7. [Xóa function URL](#7-xóa-function-url)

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

Function URL hỗ trợ dual stack, gồm IPv4 và IPv6. Sau khi cấu hình function URL cho function, bạn có thể gọi function qua HTTP(S) endpoint của nó bằng trình duyệt web, curl, Postman hoặc bất kỳ HTTP client nào.

> **Lưu ý**
>
> Bạn chỉ có thể truy cập function URL qua Internet công cộng. Lambda Event Function có hỗ trợ AWS PrivateLink, nhưng function URL thì không.

Lambda function URL dùng [resource-based policy](03-23-02-02-00-access-control-resource-based.md) cho bảo mật và kiểm soát truy cập. Function URL cũng hỗ trợ các tùy chọn cấu hình cross-origin resource sharing (CORS).

Bạn có thể áp dụng function URL cho bất kỳ function alias nào, hoặc cho function version chưa publish `$LATEST`. Bạn không thể thêm function URL vào function version nào khác.

Để thêm function URL vào một [durable function](03-12-00-durable-functions.md), đặt durable execution timeout của function thành 1.800 giây (30 phút) hoặc ít hơn.

Mục sau cho thấy cách tạo và quản lý function URL bằng Lambda console, AWS CLI và CloudFormation template. Để xem tutorial từng bước về cách dùng function URL làm webhook endpoint, xem [Tutorial: Creating a webhook endpoint using a Lambda function URL](03-08-09-05-urls-webhook-tutorial.md).

**Các trang con**

- [Control access to Lambda function URLs](03-08-09-01-urls-auth.md)
- [Invoking Lambda function URLs](03-08-09-02-urls-invocation.md)
- [Monitoring Lambda function URLs](03-08-09-03-urls-monitoring.md)
- [Select a method to invoke your Lambda Event Function using an HTTP request](03-08-09-04-furls-http-invoke-decision.md)
- [Tutorial: Creating a webhook endpoint using a Lambda function URL](03-08-09-05-urls-webhook-tutorial.md)

## 1. Tạo function URL (console)

**📘 Theo docs AWS**

Làm theo các bước sau để tạo function URL bằng console.

### 1.1 Tạo function URL cho function hiện có

**📘 Theo docs AWS**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn tên Event Function mà bạn muốn tạo function URL.
3. Chọn tab **Configuration**, rồi chọn **Function URL**.
4. Chọn **Create function URL**.
5. Với **Auth type**, chọn **AWS\_IAM** hoặc **NONE**. Để biết thêm về xác thực của function URL, xem [Access control](03-08-09-01-urls-auth.md).
6. (Tùy chọn) Chọn **Configure cross-origin resource sharing (CORS)**, rồi cấu hình các thiết lập CORS cho function URL. Để biết thêm về CORS, xem [Cross-origin resource sharing (CORS)](#4-cross-origin-resource-sharing-cors).
7. Chọn **Save**.

Thao tác này tạo một function URL cho version chưa publish `$LATEST` của function. Function URL xuất hiện trong mục **Function overview** của console.

### 1.2 Tạo function URL cho alias hiện có

**📘 Theo docs AWS**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn tên Event Function có alias mà bạn muốn tạo function URL.
3. Chọn tab **Aliases**, rồi chọn tên alias mà bạn muốn tạo function URL.
4. Chọn tab **Configuration**, rồi chọn **Function URL**.
5. Chọn **Create function URL**.
6. Với **Auth type**, chọn **AWS\_IAM** hoặc **NONE**. Để biết thêm về xác thực của function URL, xem [Access control](03-08-09-01-urls-auth.md).
7. (Tùy chọn) Chọn **Configure cross-origin resource sharing (CORS)**, rồi cấu hình các thiết lập CORS cho function URL. Để biết thêm về CORS, xem [Cross-origin resource sharing (CORS)](#4-cross-origin-resource-sharing-cors).
8. Chọn **Save**.

Thao tác này tạo một function URL cho function alias. Function URL xuất hiện trong mục **Function overview** của console cho alias đó.

### 1.3 Tạo function mới có function URL

**📘 Theo docs AWS**

**Để tạo Event Function mới có function URL (console)**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn **Create Event Function**.
3. Trong **Basic information**, làm như sau:
   1. Với **Function name**, nhập tên cho function, chẳng hạn **my-function**.
   2. Với **Runtime**, chọn runtime ngôn ngữ bạn muốn, chẳng hạn **Node.js 24**.
   3. Với **Architecture**, chọn **x86\_64** hoặc **arm64**.
   4. Mở rộng **Permissions**, rồi chọn tạo execution role mới hoặc dùng role hiện có.
4. Mở rộng **Advanced settings**, rồi chọn **Function URL**.
5. Với **Auth type**, chọn **AWS\_IAM** hoặc **NONE**. Để biết thêm về xác thực của function URL, xem [Access control](03-08-09-01-urls-auth.md).
6. (Tùy chọn) Chọn **Configure cross-origin resource sharing (CORS)**. Khi bạn chọn tùy chọn này lúc tạo function, function URL mặc định cho phép request từ mọi origin. Bạn có thể sửa các thiết lập CORS của function URL sau khi tạo function. Để biết thêm về CORS, xem [Cross-origin resource sharing (CORS)](#4-cross-origin-resource-sharing-cors).
7. Chọn **Create Event Function**.

Thao tác này tạo một function mới có function URL cho version chưa publish `$LATEST` của function. Function URL xuất hiện trong mục **Function overview** của console.

## 2. Tạo function URL (AWS CLI)

**📘 Theo docs AWS**

Để tạo function URL cho một Lambda Event Function hiện có bằng AWS Command Line Interface (AWS CLI), chạy lệnh sau:

```
aws lambda create-function-url-config \
    --function-name my-function \
    --qualifier prod \ // optional
    --auth-type AWS_IAM
    --cors-config {AllowOrigins="https://example.com"} // optional
```

Lệnh này thêm một function URL vào qualifier **prod** của function **my-function**. Để biết thêm về các tham số cấu hình này, xem [CreateFunctionUrlConfig](https://docs.aws.amazon.com/lambda/latest/api/API_CreateFunctionUrlConfig.html) trong API reference.

> **Lưu ý**
>
> Để tạo function URL bằng AWS CLI, function phải tồn tại từ trước.

**💡 Giải thích thêm**

Lệnh trên chép nguyên từ docs gốc và không chạy được. Trước khi dùng, sửa bốn chỗ:

- Bỏ các đoạn `// optional`, vì shell không hiểu kiểu comment này. Chúng chỉ cho biết tùy chọn đó không bắt buộc.
- Thêm dấu `\` vào cuối dòng `--auth-type`.
- Đổi `--cors-config` thành `--cors`, là tên tùy chọn trong [AWS CLI Command Reference](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/create-function-url-config.html).
- Bỏ cặp ngoặc nhọn quanh giá trị CORS: `--cors AllowOrigins="https://example.com"`.

## 3. Thêm function URL vào CloudFormation template

**📘 Theo docs AWS**

Để thêm tài nguyên `AWS::Lambda::Url` vào CloudFormation template, dùng cú pháp sau:

### 3.1 JSON

```
{
  "Type" : "AWS::Lambda::Url",
  "Properties" : {
      "AuthType" : String,
      "Cors" : Cors,
      "Qualifier" : String,
      "TargetFunctionArn" : String
    }
}
```

### 3.2 YAML

```
Type: AWS::Lambda::Url
Properties: 
  AuthType: String
  Cors: 
    Cors
  Qualifier: String
  TargetFunctionArn: String
```

### 3.3 Tham số

**📘 Theo docs AWS**

- (Bắt buộc) `AuthType` – Định nghĩa loại xác thực cho function URL. Giá trị có thể là `AWS_IAM` hoặc `NONE`. Để chỉ cho phép user đã xác thực truy cập, đặt thành `AWS_IAM`. Để bỏ qua xác thực IAM và cho phép bất kỳ user nào gửi request tới function, đặt thành `NONE`.
- (Tùy chọn) `Cors` – Định nghĩa [các thiết lập CORS](#4-cross-origin-resource-sharing-cors) cho function URL. Để thêm `Cors` vào tài nguyên `AWS::Lambda::Url` trong CloudFormation, dùng cú pháp sau.

**Ví dụ AWS::Lambda::Url.Cors (JSON)**

```
{
  "AllowCredentials" : Boolean,
  "AllowHeaders" : [ String, ... ],
  "AllowMethods" : [ String, ... ],
  "AllowOrigins" : [ String, ... ],
  "ExposeHeaders" : [ String, ... ],
  "MaxAge" : Integer
}
```

**Ví dụ AWS::Lambda::Url.Cors (YAML)**

```
  AllowCredentials: Boolean
  AllowHeaders: 
    - String
  AllowMethods: 
    - String
  AllowOrigins: 
    - String
  ExposeHeaders: 
    - String
  MaxAge: Integer
```

- (Tùy chọn) `Qualifier` – Tên alias.
- (Bắt buộc) `TargetFunctionArn` – Tên hoặc Amazon Resource Name (ARN) của Lambda Event Function. Các định dạng tên hợp lệ gồm:
  - **Function name** – `my-function`
  - **Function ARN** – `arn:aws:lambda:us-west-2:123456789012:function:my-function`
  - **Partial ARN** – `123456789012:function:my-function`

## 4. Cross-origin resource sharing (CORS)

**📘 Theo docs AWS**

Để định nghĩa cách các origin khác nhau truy cập function URL, dùng [cross-origin resource sharing (CORS)](https://developer.mozilla.org/en-US/docs/Web/HTTP/CORS). Chúng tôi khuyến nghị cấu hình CORS nếu bạn định gọi function URL từ một domain khác. Lambda hỗ trợ các CORS header sau cho function URL.

| CORS header | Property cấu hình CORS | Giá trị ví dụ |
| --- | --- | --- |
| [Access-Control-Allow-Origin](https://developer.mozilla.org/en-US/docs/Web/HTTP/Headers/Access-Control-Allow-Origin) | `AllowOrigins` | `*` (cho phép mọi origin)<br>`https://www.example.com`<br>`http://localhost:60905` |
| [Access-Control-Allow-Methods](https://developer.mozilla.org/en-US/docs/Web/HTTP/Headers/Access-Control-Allow-Methods) | `AllowMethods` | `GET`, `POST`, `DELETE`, `*` |
| [Access-Control-Allow-Headers](https://developer.mozilla.org/en-US/docs/Web/HTTP/Headers/Access-Control-Allow-Headers) | `AllowHeaders` | `Date`, `Keep-Alive`, `X-Custom-Header` |
| [Access-Control-Expose-Headers](https://developer.mozilla.org/en-US/docs/Web/HTTP/Headers/Access-Control-Expose-Headers) | `ExposeHeaders` | `Date`, `Keep-Alive`, `X-Custom-Header` |
| [Access-Control-Allow-Credentials](https://developer.mozilla.org/en-US/docs/Web/HTTP/Headers/Access-Control-Allow-Credentials) | `AllowCredentials` | `TRUE` |
| [Access-Control-Max-Age](https://developer.mozilla.org/en-US/docs/Web/HTTP/Headers/Access-Control-Max-Age) | `MaxAge` | `5` (mặc định), `300` |

Khi bạn cấu hình CORS cho function URL bằng Lambda console hoặc AWS CLI, Lambda tự động thêm các CORS header vào mọi response đi qua function URL. Hoặc bạn có thể tự thêm CORS header vào response của function. Nếu có header xung đột, hành vi phụ thuộc vào loại request:

- Với preflight request như request OPTIONS, các CORS header đã cấu hình trên function URL được ưu tiên. Lambda chỉ trả về các CORS header này trong response.
- Với request không phải preflight như request GET hoặc POST, Lambda trả về cả các CORS header đã cấu hình trên function URL lẫn các CORS header do function trả về. Việc này có thể gây ra CORS header trùng lặp trong response. Bạn có thể thấy lỗi tương tự như sau: `The 'Access-Control-Allow-Origin' header contains multiple values '*, *', but only one is allowed`.

Nói chung, chúng tôi khuyến nghị cấu hình mọi thiết lập CORS trên function URL, thay vì tự gửi CORS header trong response của function.

## 5. Throttle function URL

**📘 Theo docs AWS**

Throttling giới hạn tốc độ mà function xử lý request. Điều này hữu ích trong nhiều tình huống, như ngăn function làm quá tải tài nguyên downstream, hoặc xử lý một đợt request tăng đột ngột.

Bạn có thể throttle tốc độ request mà Lambda Event Function xử lý qua function URL bằng cách cấu hình reserved concurrency. Reserved concurrency giới hạn số concurrent invocation tối đa của function. Số request tối đa mỗi giây (RPS) của function bằng 10 lần reserved concurrency đã cấu hình. Ví dụ, nếu bạn cấu hình function với reserved concurrency là 100, thì RPS tối đa là 1.000.

Mỗi khi concurrency của function vượt reserved concurrency, function URL trả về HTTP status code `429`. Nếu function nhận request vượt mức RPS tối đa 10x dựa trên reserved concurrency đã cấu hình, bạn cũng nhận lỗi HTTP `429`. Để biết thêm về reserved concurrency, xem [Configuring reserved concurrency for an Event Function](03-09-01-configuration-concurrency.md).

## 6. Vô hiệu hóa function URL

**📘 Theo docs AWS**

Trong trường hợp khẩn cấp, bạn có thể muốn từ chối mọi traffic tới function URL. Để vô hiệu hóa function URL, đặt reserved concurrency về 0. Việc này throttle mọi request tới function URL, dẫn tới các response có HTTP status `429`. Để kích hoạt lại function URL, xóa cấu hình reserved concurrency, hoặc đặt cấu hình thành một giá trị lớn hơn 0.

**💡 Giải thích thêm**

| Reserved concurrency | Kết quả |
| --- | --- |
| 100 | Tối đa 100 invocation cùng lúc và 1.000 request mỗi giây, vượt thì nhận `429` |
| 0 | Mọi request nhận `429`, tức function URL bị tắt |

## 7. Xóa function URL

**📘 Theo docs AWS**

Khi xóa một function URL, bạn không thể khôi phục nó. Tạo function URL mới sẽ cho ra một địa chỉ URL khác.

> **Lưu ý**
>
> Nếu bạn xóa một function URL có auth type `NONE`, Lambda không tự động xóa resource-based policy đi kèm. Nếu muốn xóa policy này, bạn phải tự xóa.

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn tên Event Function.
3. Chọn tab **Configuration**, rồi chọn **Function URL**.
4. Chọn **Delete**.
5. Nhập từ *delete* vào ô để xác nhận việc xóa.
6. Chọn **Delete**.

> **Lưu ý**
>
> Khi bạn xóa một function có function URL, Lambda xóa function URL bất đồng bộ. Nếu bạn tạo ngay một function mới trùng tên trong cùng account, function URL gốc có thể được gắn vào function mới thay vì bị xóa.

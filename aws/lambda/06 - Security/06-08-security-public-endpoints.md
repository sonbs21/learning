# Securing workloads with public endpoints

> Nguồn: **AWS Lambda Developer Guide — Securing workloads with public endpoints**
> <https://docs.aws.amazon.com/lambda/latest/dg/security-public-endpoints.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Xác thực và cấp quyền](#1-xác-thực-và-cấp-quyền)
2. [Bảo vệ API endpoint](#2-bảo-vệ-api-endpoint)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Với các workload có thể truy cập công khai, AWS cung cấp một số tính năng và dịch vụ có thể giúp giảm thiểu một số rủi ro nhất định. Phần này trình bày việc xác thực và cấp quyền cho người dùng ứng dụng và bảo vệ các API endpoint.

## 1. Xác thực và cấp quyền

**📘 Theo docs AWS**

Xác thực liên quan tới danh tính, còn cấp quyền liên quan tới hành động. Dùng xác thực để kiểm soát ai có thể invoke một Lambda function, rồi dùng cấp quyền để kiểm soát họ có thể làm gì. Với nhiều ứng dụng, IAM là đủ để quản lý cả hai cơ chế kiểm soát.

Với các ứng dụng có người dùng bên ngoài, như ứng dụng web hoặc mobile, cách phổ biến là dùng [JSON Web Token](https://jwt.io/introduction/) (JWT) để quản lý xác thực và cấp quyền. Khác với cách quản lý mật khẩu truyền thống dựa trên server, JWT được truyền từ client trong mỗi request. Chúng là một cách an toàn về mặt mật mã để xác minh danh tính và các claim bằng dữ liệu được truyền từ client. Với các ứng dụng dựa trên Lambda, bạn có thể bảo mật mọi lời gọi tới từng API endpoint mà không phụ thuộc vào một server xác thực trung tâm.

Bạn có thể [triển khai JWT với Amazon Cognito](https://docs.aws.amazon.com/cognito/latest/developerguide/amazon-cognito-user-pools-using-tokens-with-identity-providers.html), một dịch vụ thư mục người dùng có thể xử lý đăng ký, xác thực, khôi phục tài khoản và các thao tác quản lý tài khoản phổ biến khác. [Amplify Framework](https://docs.amplify.aws/start/getting-started/auth/q/integration/react) cung cấp các thư viện để đơn giản hóa việc tích hợp dịch vụ này vào ứng dụng frontend. Bạn cũng có thể cân nhắc các dịch vụ đối tác bên thứ ba như [Auth0](https://auth0.com/).

Vì vai trò bảo mật quan trọng của một dịch vụ identity provider, điều quan trọng là dùng công cụ chuyên nghiệp để bảo vệ ứng dụng của bạn. Không nên tự viết dịch vụ để xử lý xác thực hoặc cấp quyền. Bất kỳ lỗ hổng nào trong các thư viện tự viết đều có thể gây hậu quả đáng kể cho bảo mật của workload và dữ liệu của nó.

**💡 Giải thích thêm**

| Bên gọi | Nên dùng |
| --- | --- |
| Dịch vụ AWS, hệ thống nội bộ | IAM |
| Người dùng web hoặc mobile | JWT, cấp bởi Amazon Cognito hoặc dịch vụ tương tự |

JWT được ký chứ không được mã hóa: ai giữ token cũng đọc được nội dung, nên đừng đặt dữ liệu bí mật vào đó.

## 2. Bảo vệ API endpoint

**📘 Theo docs AWS**

Với các ứng dụng serverless, cách được ưu tiên để phục vụ công khai một ứng dụng backend là dùng Amazon API Gateway. Nó có thể giúp bạn bảo vệ một API khỏi người dùng độc hại hoặc các đợt tăng vọt traffic.

API Gateway cung cấp hai loại endpoint cho lập trình viên serverless: [REST API](https://docs.aws.amazon.com/apigateway/latest/developerguide/apigateway-rest-api.html) và [HTTP API](https://docs.aws.amazon.com/apigateway/latest/developerguide/http-api.html). Cả hai đều hỗ trợ [cấp quyền bằng AWS Lambda](https://docs.aws.amazon.com/apigateway/latest/developerguide/apigateway-use-lambda-authorizer.html), IAM hoặc Amazon Cognito. Khi dùng IAM hoặc Amazon Cognito, các request đến được đánh giá, và nếu chúng thiếu một token bắt buộc hoặc chứa thông tin xác thực không hợp lệ, request bị từ chối. Bạn không bị tính phí cho các request này và chúng không được tính vào bất kỳ throttling quota nào.

Bất kỳ ai trên internet công cộng cũng có thể truy cập các API route không xác thực, vì vậy nên hạn chế dùng các API không xác thực. Nếu bạn phải dùng API không xác thực, điều quan trọng là bảo vệ chúng trước các rủi ro phổ biến, như tấn công [từ chối dịch vụ](https://en.wikipedia.org/wiki/Denial-of-service_attack) (DoS). [Áp dụng AWS WAF](https://docs.aws.amazon.com/apigateway/latest/developerguide/apigateway-control-access-aws-waf.html) cho các API này có thể giúp bảo vệ ứng dụng khỏi các tấn công SQL injection và cross-site scripting (XSS). API Gateway cũng triển khai [throttling](https://docs.aws.amazon.com/apigateway/latest/developerguide/api-gateway-request-throttling.html) ở mức AWS account và ở mức từng client khi dùng API key.

Trong nhiều trường hợp, chức năng do API không xác thực cung cấp có thể đạt được bằng một cách tiếp cận khác. Ví dụ, một ứng dụng web có thể cung cấp danh sách cửa hàng bán lẻ từ một DynamoDB table cho người dùng chưa đăng nhập. Request này có thể xuất phát từ một ứng dụng web frontend hoặc từ bất kỳ nguồn nào khác gọi URL endpoint. Sơ đồ này so sánh ba giải pháp:

![Sơ đồ bảo mật Lambda function với kiểm soát truy cập endpoint công khai và ranh giới mạng.](https://docs.aws.amazon.com/lambda/latest/dg/images/security-ops-figure-5.png)

1. API không xác thực này có thể được gọi bởi bất kỳ ai trên internet. Trong một cuộc tấn công từ chối dịch vụ, có thể làm cạn giới hạn API throttling, Lambda concurrency hoặc DynamoDB provisioned read capacity trên table bên dưới.
2. Một CloudFront distribution phía trước API endpoint với cấu hình [time-to-live](https://docs.aws.amazon.com/AmazonCloudFront/latest/DeveloperGuide/Expiration.html) (TTL) phù hợp sẽ hấp thụ phần lớn traffic trong một cuộc tấn công DoS, mà không thay đổi giải pháp lấy dữ liệu bên dưới.
3. Ngoài ra, với dữ liệu tĩnh hiếm khi thay đổi, CloudFront distribution có thể phục vụ dữ liệu từ một Amazon S3 bucket.

**💡 Giải thích thêm**

Ba giải pháp trong ví dụ đi từ dễ bị tấn công nhất tới an toàn nhất: gọi thẳng API, thêm cache CloudFront, rồi bỏ hẳn API và phục vụ file tĩnh.

WAF chỉ là một lớp bảo vệ thêm. Code Java vẫn phải tự chống SQL injection, ví dụ bằng `PreparedStatement` thay vì ghép chuỗi SQL.

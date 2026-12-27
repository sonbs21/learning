# AWS Lambda Web Functions

> Nguồn: **AWS Lambda Developer Guide — AWS Lambda Web Functions**
> <https://docs.aws.amazon.com/lambda/latest/dg/web-functions.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Khi nào dùng Web Functions](#1-khi-nào-dùng-web-functions)
2. [Web Functions hoạt động thế nào](#2-web-functions-hoạt-động-thế-nào)
3. [Lợi ích chính](#3-lợi-ích-chính)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Với AWS Lambda Web Functions, bạn có thể chạy ứng dụng web và API backend dưới dạng ứng dụng HTTP serverless. Dùng Node.js HTTP server tiêu chuẩn hoặc ứng dụng web Python với các framework và cấu trúc ứng dụng quen thuộc.

Bạn deploy code dưới dạng file .zip. Lambda tạo một HTTPS endpoint, quản lý các execution environment, và scale ứng dụng theo traffic, kể cả về không khi nhàn rỗi. Để giảm độ trễ cho người dùng phân bố toàn cầu, bạn có thể deploy trên nhiều AWS Region phía sau một endpoint duy nhất. Lambda dùng định tuyến dựa trên độ trễ để gửi mỗi request tới một trong các Region đó. Bạn trả tiền cho request, thời gian CPU hoạt động, bộ nhớ tiêu thụ trong suốt vòng đời của mỗi execution environment, và truyền dữ liệu.

**Các trang con**

- [Core concepts](https://docs.aws.amazon.com/lambda/latest/dg/web-functions-how-it-works.html)
- [Creating a Lambda Web Function](https://docs.aws.amazon.com/lambda/latest/dg/web-functions-create.html)
- [Deploying Web Functions](https://docs.aws.amazon.com/lambda/latest/dg/web-functions-deploying.html)
- [HTTP requests and responses](https://docs.aws.amazon.com/lambda/latest/dg/web-functions-http.html)
- [Configuring networking for AWS Lambda Web Functions](https://docs.aws.amazon.com/lambda/latest/dg/web-functions-networking.html)
- [Scaling behavior for Lambda Web Functions](https://docs.aws.amazon.com/lambda/latest/dg/web-functions-scaling.html)
- [Execution environment lifecycle](https://docs.aws.amazon.com/lambda/latest/dg/web-functions-env-lifecycle.html)
- [Lambda Web Function runtimes](04-08-00-web-functions-runtimes.md)
- [Configuring Lambda Web Functions](https://docs.aws.amazon.com/lambda/latest/dg/web-functions-configuration.html)
- [Lambda Web Function permissions](https://docs.aws.amazon.com/lambda/latest/dg/web-functions-permissions.html)
- [Lambda Web Function endpoint access control](https://docs.aws.amazon.com/lambda/latest/dg/web-functions-endpoint-access-control.html)
- [Encryption at rest for Web Functions](https://docs.aws.amazon.com/lambda/latest/dg/web-functions-encryption.html)
- [Monitoring Lambda Web Functions](https://docs.aws.amazon.com/lambda/latest/dg/web-functions-monitoring.html)
- [Web Function sample applications](https://docs.aws.amazon.com/lambda/latest/dg/web-functions-samples.html)
- [Best practices for Lambda Web Functions](https://docs.aws.amazon.com/lambda/latest/dg/web-functions-best-practices.html)
- [Testing Lambda Web Functions](https://docs.aws.amazon.com/lambda/latest/dg/web-functions-testing.html)
- [Troubleshooting Lambda Web Functions](https://docs.aws.amazon.com/lambda/latest/dg/web-functions-troubleshooting.html)

**💡 Giải thích thêm**

**Web Functions chưa hỗ trợ Java.** Tại thời điểm dịch (12/2026), trang [runtime](04-08-00-web-functions-runtimes.md) chỉ liệt kê Node.js và Python. Với ứng dụng web Java, hãy dùng Event Function đặt sau API Gateway hoặc function URL.

| | Event Functions (chương 03) | Web Functions |
| --- | --- | --- |
| Bạn viết | Một handler nhận event | Một HTTP server bình thường |
| Mỗi execution environment xử lý | Thường một request tại một thời điểm | Nhiều request cùng lúc |
| Hợp với | Queue, file upload, event nói chung | Web app, API |
| Java | Có | Không |

## 1. Khi nào dùng Web Functions

**📘 Theo docs AWS**

Dùng Web Functions cho các workload nhận và phản hồi trực tiếp HTTP traffic. Các use case phổ biến gồm:

- **Ứng dụng web** – Deploy ứng dụng full-stack hoặc front-end phục vụ HTML, asset và API route từ một lần deploy duy nhất.
- **REST và GraphQL API** – Xây dựng API backend phục vụ lượng request lớn.
- **Microservice** – Chạy các HTTP service scale độc lập theo traffic, kể cả về không khi nhàn rỗi.
- **Server-side rendering (SSR)** – Phục vụ các trang được render trên server lúc có request thay vì được build sẵn. Một Web Function chạy trực tiếp production server của framework. Nó xử lý SSR request, streaming và API route mà không cần một lớp hosting riêng. Nó cũng scale theo traffic. Cách này phù hợp với ứng dụng render nội dung cá nhân hóa hoặc thay đổi thường xuyên ở mỗi request.
- **Streaming response** – Stream output tới client ngay khi được tạo ra, như response từ một large language model.

Với việc xử lý hướng sự kiện, như xử lý message trong queue hoặc file upload, hãy dùng [Lambda Event Functions](../03%20-%20Event%20Functions/03-00-lambda-functions-chapter.md).

## 2. Web Functions hoạt động thế nào

**📘 Theo docs AWS**

Một Web Function chứa các revision và endpoint. Một revision là một snapshot bất biến của code và cấu hình. Một endpoint định tuyến HTTP request tới một hoặc hai revision. Lambda chạy server của bạn trong các execution environment, mỗi environment xử lý nhiều request đồng thời. Lambda scale các execution environment này theo traffic. Để biết chi tiết, xem [Core concepts](https://docs.aws.amazon.com/lambda/latest/dg/web-functions-how-it-works.html).

**💡 Giải thích thêm**

So với Event Function: *revision* gần giống *version*, còn *endpoint* gần giống *alias* kèm sẵn một URL. Endpoint chia được traffic cho hai revision, dùng để thử bản mới với một phần nhỏ người dùng.

## 3. Lợi ích chính

**📘 Theo docs AWS**

Web Functions mang lại các lợi ích sau cho ứng dụng web và API backend:

- **Trải nghiệm phát triển web tiêu chuẩn** – Deploy Node.js HTTP server hoặc ứng dụng web Python tiêu chuẩn. Dùng các web framework quen thuộc và cấu trúc ứng dụng bình thường của bạn.
- **Scale thích ứng** – Mỗi execution environment phục vụ nhiều request đồng thời, giống một web server tiêu chuẩn. Nhờ vậy, ít execution environment hơn xử lý được nhiều traffic hơn. Các execution environment có sẵn có thể hấp thụ những đợt tăng traffic nhỏ, nên ít request hơn phải chờ một execution environment mới khởi động.
- **Tính phí theo mức sử dụng** – Bạn trả tiền cho request, thời gian CPU mà ứng dụng và runtime chủ động tiêu thụ, bộ nhớ trong suốt vòng đời của mỗi execution environment, và truyền dữ liệu. Một request đang chờ truy vấn database hoặc lời gọi API bên ngoài tiêu thụ ít CPU trong lúc chờ. Tuy nhiên, bộ nhớ vẫn tiếp tục được tính khi execution environment còn tồn tại, gồm cả thời gian nhàn rỗi giữa các request.
- **Response streaming** – Stream response tới client khi ứng dụng tạo ra chúng, không cần cấu hình thêm.
- **Scale về không** – Lambda xóa các execution environment nhàn rỗi khi không có traffic và tạo mới khi có request tới. Một request có thể phải chờ trong lúc một execution environment khởi tạo. Để biết chi tiết về cách scale và throttle hoạt động, xem [Scaling behavior for Lambda Web Functions](https://docs.aws.amazon.com/lambda/latest/dg/web-functions-scaling.html).
- **HTTPS endpoint có sẵn** – Mỗi endpoint cung cấp một HTTPS domain có TLS. Bạn chọn xác thực IAM hoặc xác thực do ứng dụng quản lý cho mỗi endpoint. Để biết chi tiết, xem [Lambda Web Function endpoint access control](https://docs.aws.amazon.com/lambda/latest/dg/web-functions-endpoint-access-control.html). Để dùng custom domain hoặc bảo vệ bằng AWS WAF, đặt một Amazon CloudFront distribution phía trước endpoint.
- **Kiểm soát traffic ở mức endpoint** – Đặt một giới hạn tốc độ request (request mỗi giây) trên mỗi HTTPS endpoint, được Lambda áp dụng ở từng Region, và một số execution environment tối đa (`maxEnvironments`), cũng được áp dụng ở từng Region. Kết hợp lại, chúng cho phép bạn đặt trần cho traffic mà một endpoint chấp nhận. Chúng cũng cho phép bạn giới hạn lượng tải mà endpoint chuyển tới các phụ thuộc phía sau như database và API bên ngoài. Để biết thêm thông tin, xem [Scaling behavior for Lambda Web Functions](https://docs.aws.amazon.com/lambda/latest/dg/web-functions-scaling.html).

**💡 Giải thích thêm**

Cách tính phí khác Event Function: khi request chờ database, Web Function gần như không tính CPU, nhưng bộ nhớ vẫn tính **cả lúc nhàn rỗi**, cho tới khi environment bị xóa.

# Open-source repositories

> Nguồn: **AWS Lambda Developer Guide — Open-source repositories**
> <https://docs.aws.amazon.com/lambda/latest/dg/runtimes-open-source.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

AWS Lambda cung cấp nhiều công cụ, thư viện và thành phần mã nguồn mở để giúp bạn build, tùy chỉnh và tối ưu ứng dụng serverless. Các tài nguyên này gồm runtime interface client, thư viện event, container base image, công cụ phát triển và project mẫu, do AWS bảo trì và có trên GitHub. Với các repository mã nguồn mở này, bạn có thể mở rộng khả năng của Lambda, build runtime của riêng mình, xử lý event từ nhiều dịch vụ AWS, và hiểu sâu hơn về hiệu năng của function. Trang này giới thiệu tổng quan các project mã nguồn mở chính hỗ trợ việc phát triển với Lambda.

## 1. Runtime Interface Client

**📘 Theo docs AWS**

Lambda Runtime Interface Client (RIC) là các thư viện mã nguồn mở triển khai [Runtime API](03-06-01-03-01-runtimes-api.md) và quản lý tương tác giữa code function và dịch vụ Lambda. Các client này đảm nhận việc nhận invocation event, truyền thông tin context và báo lỗi.

Các runtime interface client mà Lambda-managed runtime và container base image dùng đều được publish dưới dạng mã nguồn mở. Khi bạn build runtime của riêng mình, dù là [customer-managed runtime](03-06-00-runtimes-customer-managed.md) hay bring your own language (BYOL), bạn có thể dùng các thư viện mã nguồn mở này để đơn giản hóa việc triển khai. Các GitHub repository mã nguồn mở sau chứa source code của các Lambda RIC:

- [Node.js Runtime Interface Client](https://github.com/aws/aws-lambda-nodejs-runtime-interface-client)
- [Python Runtime Interface Client](https://github.com/aws/aws-lambda-python-runtime-interface-client)
- [Java Runtime Interface Client](https://github.com/aws/aws-lambda-java-libs/tree/main/aws-lambda-java-runtime-interface-client)
- [Ruby Runtime Interface Client](https://github.com/aws/aws-lambda-ruby-runtime-interface-client)
- [.NET Runtime Interface Client](https://github.com/aws/aws-lambda-dotnet)
- [Rust Runtime Interface Client](https://github.com/aws/aws-lambda-rust-runtime)
- [Go Runtime Interface Client](https://github.com/aws/aws-lambda-go)
- [Swift Runtime Interface Client](https://github.com/awslabs/swift-aws-lambda-runtime) (thử nghiệm)
- [C++ Runtime Interface Client](https://github.com/awslabs/aws-lambda-cpp) (thử nghiệm)

Để biết thêm về cách dùng các client này để build runtime của riêng bạn, xem [Building runtime images from scratch](03-06-01-02-cmr-images-from-scratch.md) và [Supporting a new programming language for AWS Lambda Event Functions](03-06-01-03-00-runtimes-custom.md).

## 2. Thư viện event

**📘 Theo docs AWS**

Các thư viện event của Lambda cung cấp định nghĩa type và tiện ích hỗ trợ để xử lý event từ nhiều dịch vụ AWS. Các thư viện này giúp bạn parse và xử lý dữ liệu event theo cách type-safe, giúp làm việc dễ hơn với event từ các dịch vụ như Amazon S3, Amazon DynamoDB và Amazon API Gateway.

Với các ngôn ngữ biên dịch, AWS cung cấp các thư viện event sau:

- [Java Event Library](https://github.com/aws/aws-lambda-java-libs/tree/main/aws-lambda-java-events)
- [.NET Event Libraries](https://github.com/aws/aws-lambda-dotnet/tree/master/Libraries/src)
- [Go Event Library](https://github.com/aws/aws-lambda-go/tree/main/events)
- [Rust Event Library](https://github.com/aws/aws-lambda-rust-runtime/tree/main/lambda-events)

Với các ngôn ngữ thông dịch như Node.js, Python và Ruby, event có thể được parse trực tiếp thành JSON object mà không cần thư viện riêng. Tuy nhiên, developer dùng Node.js và Python có thể dùng Powertools for AWS Lambda, vốn cung cấp sẵn schema cho các AWS event, có type hint, kiểm tra dữ liệu và chức năng tương tự những gì thư viện của các ngôn ngữ biên dịch cung cấp.

- [Powertools for TypeScript](https://docs.aws.amazon.com/powertools/typescript/latest/features/parser/#built-in-schemas)
- [Powertools for Python](https://docs.aws.amazon.com/powertools/python/latest/utilities/parser/#built-in-models)

## 3. Container base image

**📘 Theo docs AWS**

AWS cung cấp các container base image mã nguồn mở mà bạn có thể dùng làm điểm khởi đầu để build container image cho Lambda Event Function. Các base image này có runtime interface client và các thành phần khác cần để chạy function trong Lambda execution environment.

Để biết thêm về các base image có sẵn và cách dùng, xem repository [AWS Lambda Base Images](https://github.com/aws/aws-lambda-base-images) và [Create a Lambda Event Function using a container image](03-07-02-images-create.md).

Bạn cũng có thể dùng các base image này để build một [customer-managed runtime](03-06-00-runtimes-customer-managed.md). Xem thêm [Building a runtime image from a Lambda base image](03-06-01-01-cmr-base-images.md).

## 4. Công cụ phát triển

**📘 Theo docs AWS**

AWS cung cấp thêm các công cụ phát triển mã nguồn mở để giúp bạn build và tối ưu Lambda Event Function:

### 4.1 Powertools for AWS Lambda

Powertools for AWS Lambda đơn giản hóa việc phát triển serverless bằng các tiện ích thiết yếu: ngăn xử lý trùng lặp, batch processing để xử lý nhiều record, và một thư viện Kafka consumer. Các tính năng này giúp bạn giảm thiểu độ phức tạp của code và chi phí vận hành.

Bạn cũng có thể dùng các tính năng có sẵn như kiểm tra event theo schema, structured logging và tracing, và tích hợp parameter store. Chúng được thiết kế để tăng tốc việc tạo Lambda function sẵn sàng cho production, đồng thời tuân theo các best practice well-architected của AWS.

GitHub repository:

- [Python](https://github.com/aws-powertools/powertools-lambda-python)
- [TypeScript](https://github.com/aws-powertools/powertools-lambda-typescript)
- [Java](https://github.com/aws-powertools/powertools-lambda-java)
- [.NET](https://github.com/aws-powertools/powertools-lambda-dotnet)

### 4.2 Công cụ phát triển cho Java

- [Java Profiler (thử nghiệm)](https://github.com/aws/aws-lambda-java-libs/tree/main/experimental/aws-lambda-java-profiler) - Công cụ để profile các Java Lambda function.
- [Java Libraries](https://github.com/aws/aws-lambda-java-libs) - Repository chứa bộ sưu tập đầy đủ các thư viện và công cụ Java để phát triển với Lambda, gồm các project chính như tiện ích test JUnit và công cụ profiling.
- [Serverless Java Container](https://github.com/aws/serverless-java-container) - Thư viện bạn có thể dùng để chạy các ứng dụng Java hiện có trên Lambda với rất ít thay đổi.

### 4.3 Công cụ phát triển cho .NET

Repository [AWS Lambda .NET](https://github.com/aws/aws-lambda-dotnet) cung cấp các thư viện và công cụ .NET để phát triển với Lambda, gồm các project chính như AWS Lambda tools cho .NET CLI và .NET Core server để host ứng dụng .NET Core.

## 5. Project mẫu

**📘 Theo docs AWS**

Khám phá bộ sưu tập đầy đủ các project và ứng dụng Lambda mẫu tại [Serverless Land repositories](https://serverlessland.com/repos). Các mẫu này minh họa nhiều use case, mẫu tích hợp và best practice của Lambda để giúp bạn bắt đầu với ứng dụng serverless.

**💡 Giải thích thêm**

Với người học Java, các mục đáng xem nhất trong trang này:

| Bạn cần | Project |
| --- | --- |
| Class có sẵn cho event của S3, DynamoDB, API Gateway | Java Event Library |
| Structured logging, tracing, chống xử lý trùng | Powertools for AWS Lambda (Java) |
| Đưa ứng dụng Java có sẵn lên Lambda | Serverless Java Container |
| Tự build runtime hoặc image | Java Runtime Interface Client |

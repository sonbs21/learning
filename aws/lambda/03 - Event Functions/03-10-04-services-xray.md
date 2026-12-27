# Visualize Lambda Event Function invocations using AWS X-Ray

> Nguồn: **AWS Lambda Developer Guide — Visualize Lambda Event Function invocations using AWS X-Ray**
> <https://docs.aws.amazon.com/lambda/latest/dg/services-xray.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Hiểu X-Ray trace](#1-hiểu-x-ray-trace)
2. [Hành vi tracing mặc định trong Lambda](#2-hành-vi-tracing-mặc-định-trong-lambda)
3. [Permission của execution role](#3-permission-của-execution-role)
4. [Bật Active tracing bằng Lambda API](#4-bật-active-tracing-bằng-lambda-api)
5. [Bật Active tracing bằng CloudFormation](#5-bật-active-tracing-bằng-cloudformation)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể dùng AWS X-Ray để trực quan hóa các thành phần của ứng dụng, xác định điểm nghẽn hiệu năng, và xử lý sự cố các request dẫn tới lỗi. Lambda Event Function gửi dữ liệu trace tới X-Ray, và X-Ray xử lý dữ liệu để sinh ra service map và các bản tóm tắt trace có thể tìm kiếm.

Lambda hỗ trợ hai chế độ tracing cho X-Ray: `Active` và `PassThrough`. Với `Active` tracing, Lambda tự động tạo trace segment cho các Event Function invocation và gửi chúng tới X-Ray. Chế độ `PassThrough` thì chỉ truyền tracing context tới các service downstream.

Nếu bạn đã bật `Active` tracing cho Event Function, Lambda tự động gửi trace tới X-Ray cho các request được lấy mẫu. Thông thường, một service upstream, như Amazon API Gateway hoặc một ứng dụng chạy trên Amazon EC2 có gắn X-Ray SDK, quyết định có trace request đến hay không, rồi thêm quyết định lấy mẫu đó dưới dạng tracing header. Lambda dùng header đó để quyết định có gửi trace hay không. Trace từ các message producer upstream, như Amazon SQS, tự động được liên kết với trace từ các Lambda Event Function downstream, tạo góc nhìn từ đầu tới cuối của toàn bộ ứng dụng. Xem thêm [Tracing event-driven applications](https://docs.aws.amazon.com/xray/latest/devguide/xray-tracelinking.html) trong *AWS X-Ray Developer Guide*.

> **Lưu ý**
>
> X-Ray tracing hiện không được hỗ trợ cho Lambda Event Function có event source mapping Amazon Managed Streaming for Apache Kafka (Amazon MSK), self-managed Apache Kafka, Amazon MQ với ActiveMQ và RabbitMQ, hoặc Amazon DocumentDB.

Để bật hoặc tắt active tracing trên Lambda Event Function bằng console, làm theo các bước sau:

**Để bật active tracing**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn một Event Function.
3. Chọn **Configuration** rồi chọn **Monitoring and operations tools**.
4. Trong **Additional monitoring tools**, chọn **Edit**.
5. Trong **CloudWatch Application Signals and AWS X-Ray**, chọn **Enable** cho **Lambda service traces**.
6. Chọn **Save**.

Event Function cần permission để tải dữ liệu trace lên X-Ray. Khi bạn bật tracing trong Lambda console, Lambda thêm các permission cần thiết vào [execution role](03-23-01-00-lambda-intro-execution-role.md) của Event Function. Nếu không, hãy thêm policy [AWSXRayDaemonWriteAccess](https://console.aws.amazon.com/iam/home#/policies/arn:aws:iam::aws:policy/AWSXRayDaemonWriteAccess) vào execution role.

X-Ray không trace mọi request tới ứng dụng. X-Ray áp dụng một thuật toán lấy mẫu để bảo đảm tracing hiệu quả, mà vẫn cho một mẫu đại diện cho mọi request. Tỷ lệ lấy mẫu là 1 request mỗi giây và 5 phần trăm số request thêm vào. Bạn không thể cấu hình tỷ lệ lấy mẫu X-Ray cho function.

## 1. Hiểu X-Ray trace

**📘 Theo docs AWS**

Trong X-Ray, một *trace* ghi lại thông tin về một request được xử lý bởi một hoặc nhiều *service*. Lambda ghi 2 segment cho mỗi trace, tạo ra hai node trên service graph. Hình sau làm nổi bật hai node này:

![Một X-Ray service map với một function.](https://docs.aws.amazon.com/lambda/latest/dg/images/xray-servicemap-function.png)

Node đầu tiên bên trái đại diện cho dịch vụ Lambda, nơi nhận invocation request. Node thứ hai đại diện cho Lambda Event Function cụ thể của bạn.

Segment ghi cho dịch vụ Lambda, `AWS::Lambda`, bao gồm mọi bước cần thiết để chuẩn bị Lambda execution environment. Việc này gồm lập lịch MicroVM, tạo mới hoặc giải đóng băng một execution environment với các tài nguyên bạn đã cấu hình, cũng như tải code function và mọi layer.

Segment `AWS::Lambda::Function` là phần công việc do Event Function thực hiện.

> **Lưu ý**
>
> AWS hiện đang triển khai các thay đổi cho dịch vụ Lambda. Do các thay đổi này, bạn có thể thấy khác biệt nhỏ giữa cấu trúc và nội dung của system log message và trace segment do các Lambda Event Function khác nhau trong AWS account phát ra.
>
> Thay đổi này ảnh hưởng tới các subsegment của function segment. Các đoạn sau mô tả cả định dạng cũ lẫn mới của các subsegment này.
>
> Các thay đổi này sẽ được triển khai trong những tuần tới, và mọi function ở mọi AWS Region trừ các region China và GovCloud sẽ chuyển sang dùng log message và trace segment định dạng mới.

**Cấu trúc segment AWS X-Ray Lambda kiểu cũ**

Cấu trúc X-Ray kiểu cũ của segment `AWS::Lambda` trông như sau:

![Sơ đồ cấu trúc của X-Ray trace kiểu cũ có chứa invocation segment.](https://docs.aws.amazon.com/lambda/latest/dg/images/V2_sandbox_images/v1_XRay_structure.png)

Ở định dạng này, function segment có các subsegment `Initialization`, `Invocation` và `Overhead`. Riêng với [SnapStart](03-13-00-snapstart.md), còn có subsegment `Restore` (không thể hiện trên sơ đồ này).

Subsegment `Initialization` đại diện cho init phase trong vòng đời Lambda execution environment. Trong phase này, Lambda khởi tạo extension, khởi tạo runtime, và chạy code khởi tạo của function.

Subsegment `Invocation` đại diện cho invoke phase, khi Lambda gọi function handler. Nó bắt đầu bằng việc đăng ký runtime và extension, và kết thúc khi runtime sẵn sàng gửi response.

(Chỉ với Lambda SnapStart) Subsegment `Restore` cho biết thời gian Lambda cần để khôi phục một snapshot, load runtime, và chạy mọi [runtime hook](03-13-03-00-snapstart-runtime-hooks.md) sau khi khôi phục. Quá trình khôi phục snapshot có thể gồm thời gian dành cho các hoạt động bên ngoài MicroVM. Thời gian này được báo trong subsegment `Restore`. Bạn không bị tính phí cho thời gian dành bên ngoài MicroVM để khôi phục snapshot.

Subsegment `Overhead` đại diện cho phase xảy ra từ lúc runtime gửi response tới lúc có tín hiệu cho lần gọi tiếp theo. Trong thời gian này, runtime hoàn tất mọi việc liên quan tới một lần gọi và chuẩn bị đóng băng sandbox.

> **Quan trọng**
>
> Bạn có thể dùng X-Ray SDK để mở rộng subsegment `Invocation` với các subsegment thêm cho downstream call, annotation và metadata. Bạn không thể truy cập trực tiếp function segment hoặc ghi lại công việc thực hiện bên ngoài phạm vi gọi handler.

Để biết thêm về các phase của Lambda execution environment, xem [Understanding the Lambda execution environment lifecycle](03-01-01-02-lambda-runtime-environment.md).

Một trace ví dụ dùng cấu trúc X-Ray kiểu cũ được thể hiện trong sơ đồ sau.

![Sơ đồ một X-Ray trace ví dụ kiểu cũ có chứa invocation segment.](https://docs.aws.amazon.com/lambda/latest/dg/images/V2_sandbox_images/my-function-2-v1.png)

Chú ý hai segment trong ví dụ. Cả hai đều tên **my-function**, nhưng một cái có origin là `AWS::Lambda` và cái kia có origin là `AWS::Lambda::Function`. Nếu segment `AWS::Lambda` báo lỗi, dịch vụ Lambda có vấn đề. Nếu segment `AWS::Lambda::Function` báo lỗi, Event Function của bạn có vấn đề.

> **Lưu ý**
>
> Đôi khi, bạn có thể thấy một khoảng trống lớn giữa phase khởi tạo và phase invocation của function trong X-Ray trace. Với function dùng [provisioned concurrency](03-09-02-provisioned-concurrency.md), lý do là Lambda khởi tạo function instance từ rất lâu trước khi gọi. Với Event Function dùng [unreserved (on-demand) concurrency](03-09-00-lambda-concurrency.md), Lambda có thể chủ động khởi tạo một function instance, kể cả khi không có invocation nào. Về mặt hiển thị, cả hai trường hợp này đều hiện thành một khoảng trống thời gian giữa phase khởi tạo và phase invocation.

**Cấu trúc segment AWS X-Ray Lambda kiểu mới**

Cấu trúc X-Ray kiểu mới của segment `AWS::Lambda` trông như sau:

![Sơ đồ cấu trúc của X-Ray trace kiểu mới không có invocation segment.](https://docs.aws.amazon.com/lambda/latest/dg/images/V2_sandbox_images/v2_XRay_structure.png)

Ở định dạng mới này, subsegment `Init` đại diện cho init phase trong vòng đời Lambda execution environment như trước.

Không có invocation segment trong định dạng mới. Thay vào đó, các subsegment của khách hàng được gắn trực tiếp vào segment `AWS::Lambda::Function`. Segment này chứa các metric sau dưới dạng annotation:

- `aws.responseLatency` - thời gian function chạy
- `aws.responseDuration` - thời gian truyền response tới khách hàng
- `aws.runtimeOverhead` - thời gian thêm mà runtime cần để hoàn tất
- `aws.extensionOverhead` - thời gian thêm mà extension cần để hoàn tất

Một trace ví dụ dùng cấu trúc X-Ray kiểu mới được thể hiện trong sơ đồ sau.

![Sơ đồ một X-Ray trace ví dụ kiểu mới không có invocation segment.](https://docs.aws.amazon.com/lambda/latest/dg/images/V2_sandbox_images/my-function-2-v2.png)

Chú ý hai segment trong ví dụ. Cả hai đều tên **my-function**, nhưng một cái có origin là `AWS::Lambda` và cái kia có origin là `AWS::Lambda::Function`. Nếu segment `AWS::Lambda` báo lỗi, dịch vụ Lambda có vấn đề. Nếu segment `AWS::Lambda::Function` báo lỗi, Event Function của bạn có vấn đề.

Xem các chủ đề sau để có phần giới thiệu tracing trong Lambda theo từng ngôn ngữ:

- [Instrumenting Node.js code in AWS Lambda](https://docs.aws.amazon.com/lambda/latest/dg/nodejs-tracing.html)
- [Instrumenting Python code in AWS Lambda](https://docs.aws.amazon.com/lambda/latest/dg/python-tracing.html)
- [Instrumenting Ruby code in AWS Lambda](https://docs.aws.amazon.com/lambda/latest/dg/ruby-tracing.html)
- [Instrumenting Java code in AWS Lambda](03-04-05-09-java-tracing.md)
- [Instrumenting Go code in AWS Lambda](https://docs.aws.amazon.com/lambda/latest/dg/golang-tracing.html)
- [Instrumenting C# code in AWS Lambda](https://docs.aws.amazon.com/lambda/latest/dg/csharp-tracing.html)

Để xem danh sách đầy đủ các service hỗ trợ active instrumentation, xem [Supported AWS services](https://docs.aws.amazon.com/xray/latest/devguide/xray-usage.html#xray-usage-codechanges) trong AWS X-Ray Developer Guide.

## 2. Hành vi tracing mặc định trong Lambda

**📘 Theo docs AWS**

Nếu bạn không bật `Active` tracing, Lambda mặc định dùng chế độ tracing `PassThrough`.

Ở chế độ `PassThrough`, Lambda chuyển tiếp X-Ray tracing header tới các service downstream, nhưng không tự động gửi trace. Điều này đúng kể cả khi tracing header chứa quyết định lấy mẫu request. Nếu service upstream không cung cấp X-Ray tracing header, Lambda sinh một header và quyết định không lấy mẫu. Tuy nhiên, bạn có thể tự gửi trace bằng cách gọi các thư viện tracing từ code Event Function.

> **Lưu ý**
>
> Trước đây, Lambda tự động gửi trace khi các service upstream, như Amazon API Gateway, thêm tracing header. Bằng cách không tự động gửi trace, Lambda cho bạn quyền chọn trace những Event Function quan trọng với bạn. Nếu giải pháp của bạn phụ thuộc vào hành vi tracing thụ động này, hãy chuyển sang `Active` tracing.

**💡 Giải thích thêm**

| | `PassThrough` (mặc định) | `Active` |
| --- | --- | --- |
| Chuyển tracing header cho downstream | Có | Không nêu riêng trên trang này |
| Lambda tự tạo và gửi segment | Không | Có, với request được lấy mẫu |
| Muốn thấy function trên service map | Phải tự gửi trace từ code | Có sẵn |

## 3. Permission của execution role

**📘 Theo docs AWS**

Lambda cần các permission sau để gửi dữ liệu trace tới X-Ray. Thêm chúng vào [execution role](03-23-01-00-lambda-intro-execution-role.md) của Event Function.

- [xray:PutTraceSegments](https://docs.aws.amazon.com/xray/latest/api/API_PutTraceSegments.html)
- [xray:PutTelemetryRecords](https://docs.aws.amazon.com/xray/latest/api/API_PutTelemetryRecords.html)

Các permission này có trong managed policy [AWSXRayDaemonWriteAccess](https://console.aws.amazon.com/iam/home?#/policies/arn:aws:iam::aws:policy/AWSXRayDaemonWriteAccess).

## 4. Bật `Active` tracing bằng Lambda API

**📘 Theo docs AWS**

Để quản lý cấu hình tracing bằng AWS CLI hoặc AWS SDK, dùng các thao tác API sau:

- [UpdateFunctionConfiguration](https://docs.aws.amazon.com/lambda/latest/api/API_UpdateFunctionConfiguration.html)
- [GetFunctionConfiguration](https://docs.aws.amazon.com/lambda/latest/api/API_GetFunctionConfiguration.html)
- [CreateFunction](https://docs.aws.amazon.com/lambda/latest/api/API_CreateFunction.html)

Lệnh AWS CLI ví dụ sau bật active tracing trên một function tên **my-function**.

```
aws lambda update-function-configuration --function-name my-function \
--tracing-config Mode=Active
```

Chế độ tracing là một phần của cấu hình riêng cho version khi bạn publish một version của function. Bạn không thể đổi chế độ tracing trên một version đã publish.

## 5. Bật `Active` tracing bằng CloudFormation

**📘 Theo docs AWS**

Để bật tracing trên một tài nguyên `AWS::Lambda::Function` trong CloudFormation template, dùng property `TracingConfig`.

**Ví dụ [function-inline.yml](https://github.com/awsdocs/aws-lambda-developer-guide/blob/master/templates/function-inline.yml) – Cấu hình tracing**

```
Resources:
  function:
    Type: AWS::Lambda::Function
    Properties:
      TracingConfig:
        Mode: Active
      ...
```

Với tài nguyên `AWS::Serverless::Function` của AWS Serverless Application Model (AWS SAM), dùng property `Tracing`.

**Ví dụ [template.yml](https://github.com/awsdocs/aws-lambda-developer-guide/tree/main/sample-apps/blank-nodejs/template.yml) – Cấu hình tracing**

```
Resources:
  function:
    Type: AWS::Serverless::Function
    Properties:
      Tracing: Active
      ...
```

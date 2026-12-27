# Activating and managing Lambda SnapStart

> Nguồn: **AWS Lambda Developer Guide — Activating and managing Lambda SnapStart**
> <https://docs.aws.amazon.com/lambda/latest/dg/snapstart-activate.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Bật SnapStart (console)](#1-bật-snapstart-console)
2. [Bật SnapStart (AWS CLI)](#2-bật-snapstart-aws-cli)
3. [Bật SnapStart (API)](#3-bật-snapstart-api)
4. [Lambda SnapStart và trạng thái Event Function](#4-lambda-snapstart-và-trạng-thái-event-function)
5. [Cập nhật snapshot](#5-cập-nhật-snapshot)
6. [Dùng SnapStart với AWS SDK](#6-dùng-snapstart-với-aws-sdk)
7. [Dùng SnapStart với CloudFormation, AWS SAM và AWS CDK](#7-dùng-snapstart-với-cloudformation-aws-sam-và-aws-cdk)
8. [Xóa snapshot](#8-xóa-snapshot)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Để dùng SnapStart, hãy bật SnapStart trên một Lambda Event Function mới hoặc đã có. Sau đó, publish và invoke một phiên bản function.

## 1. Bật SnapStart (console)

**📘 Theo docs AWS**

**Để bật SnapStart cho một Event Function, làm theo:**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn tên một Event Function.
3. Chọn **Configuration**, rồi chọn **General configuration**.
4. Trên khung **General configuration**, chọn **Edit**.
5. Trên trang **Edit basic settings**, ở **SnapStart**, chọn **Published versions**.
6. Chọn **Save**.
7. [Publish một phiên bản function](03-07-15-configuration-versions.md). Lambda khởi tạo code của bạn, tạo một snapshot của execution environment đã khởi tạo, rồi cache snapshot để truy cập với độ trễ thấp.
8. [Invoke phiên bản function](03-07-15-configuration-versions.md).

## 2. Bật SnapStart (AWS CLI)

**📘 Theo docs AWS**

**Để bật SnapStart cho một Event Function đã có, làm theo:**

1. Cập nhật cấu hình function bằng cách chạy lệnh [update-function-configuration](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/update-function-configuration.html) với tùy chọn **--snap-start**.

```
aws lambda update-function-configuration \
  --function-name my-function \
  --snap-start ApplyOn=PublishedVersions
```

2. Publish một phiên bản function bằng lệnh [publish-version](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/publish-version.html).

```
aws lambda publish-version \
  --function-name my-function
```

3. Xác nhận SnapStart đã được bật cho phiên bản function bằng cách chạy lệnh [get-function-configuration](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/get-function-configuration.html) và chỉ định số phiên bản. Ví dụ sau chỉ định version 1.

```
aws lambda get-function-configuration \
  --function-name my-function:1
```

   Nếu response cho thấy [OptimizationStatus](https://docs.aws.amazon.com/lambda/latest/api/API_SnapStartResponse.html) là `On` và [State](https://docs.aws.amazon.com/lambda/latest/api/API_GetFunctionConfiguration.html#lambda-GetFunctionConfiguration-response-State) là `Active`, thì SnapStart đã được bật và đã có snapshot cho phiên bản function được chỉ định.

```
"SnapStart": { 
    "ApplyOn": "PublishedVersions",
    "OptimizationStatus": "On"
 },
 "State": "Active",
```

4. Invoke phiên bản function bằng cách chạy lệnh [invoke](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/invoke.html) và chỉ định phiên bản. Ví dụ sau invoke version 1.

```
aws lambda invoke \
  --cli-binary-format raw-in-base64-out \
  --function-name my-function:1 \
  --payload '{ "name": "Bob" }' \
  response.json
```

   Tùy chọn **cli-binary-format** là bắt buộc nếu bạn dùng AWS CLI version 2. Để đặt nó làm cài đặt mặc định, chạy `aws configure set cli-binary-format raw-in-base64-out`. Để biết thêm thông tin, xem [AWS CLI supported global command line options](https://docs.aws.amazon.com/cli/latest/userguide/cli-configure-options.html#cli-configure-options-list) trong *AWS Command Line Interface User Guide for Version 2*.

**Để bật SnapStart khi tạo một Event Function mới, làm theo:**

1. Tạo một function bằng cách chạy lệnh [create-function](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/create-function.html) với tùy chọn **--snap-start**. Ở **--role**, chỉ định Amazon Resource Name (ARN) của [execution role](03-23-01-00-lambda-intro-execution-role.md).

> **Lưu ý**
>
> Nếu bạn dùng SnapStart với một container image function dùng base image khác các AWS base image của Lambda cho Java (phiên bản 11+), Python (phiên bản 3.12+) và .NET (phiên bản 8+), hãy làm theo hướng dẫn ở [Implementing SnapStart hooks for container images](03-13-03-04-snapstart-runtime-hooks-custom.md) để image của bạn tương thích với SnapStart.

```
aws lambda create-function \
  --function-name my-function \
  --runtime "java25" \
  --zip-file fileb://my-function.zip \
  --handler my-function.handler \
  --role arn:aws:iam::111122223333:role/lambda-ex \
  --snap-start ApplyOn=PublishedVersions
```

2. Tạo một phiên bản bằng lệnh [publish-version](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/publish-version.html).

```
aws lambda publish-version \
  --function-name my-function
```

3. Xác nhận SnapStart đã được bật cho phiên bản function bằng cách chạy lệnh [get-function-configuration](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/get-function-configuration.html) và chỉ định số phiên bản. Ví dụ sau chỉ định version 1.

```
aws lambda get-function-configuration \
  --function-name my-function:1
```

   Nếu response cho thấy [OptimizationStatus](https://docs.aws.amazon.com/lambda/latest/api/API_SnapStartResponse.html) là `On` và [State](https://docs.aws.amazon.com/lambda/latest/api/API_GetFunctionConfiguration.html#lambda-GetFunctionConfiguration-response-State) là `Active`, thì SnapStart đã được bật và đã có snapshot cho phiên bản function được chỉ định.

```
"SnapStart": { 
     "ApplyOn": "PublishedVersions",
     "OptimizationStatus": "On"
  },
  "State": "Active",
```

4. Invoke phiên bản function bằng cách chạy lệnh [invoke](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/invoke.html) và chỉ định phiên bản. Ví dụ sau invoke version 1.

```
aws lambda invoke \
  --cli-binary-format raw-in-base64-out \
  --function-name my-function:1 \
  --payload '{ "name": "Bob" }' \
  response.json
```

   Tùy chọn **cli-binary-format** là bắt buộc nếu bạn dùng AWS CLI version 2. Để đặt nó làm cài đặt mặc định, chạy `aws configure set cli-binary-format raw-in-base64-out`. Để biết thêm thông tin, xem [AWS CLI supported global command line options](https://docs.aws.amazon.com/cli/latest/userguide/cli-configure-options.html#cli-configure-options-list) trong *AWS Command Line Interface User Guide for Version 2*.

**💡 Giải thích thêm**

- Lệnh `create-function` ở trên dùng runtime `java25` nhưng `--handler my-function.handler` lại là dạng tên của ngôn ngữ khác. Với Java, handler là tên class đầy đủ, ví dụ `--handler example.Handler` hoặc `example.Handler::handleRequest`.
- Bật `--snap-start` chỉ có tác dụng cho các phiên bản publish **sau đó**. Vì vậy luôn phải có bước `publish-version`, và phải invoke kèm số phiên bản (`my-function:1`).

## 3. Bật SnapStart (API)

**📘 Theo docs AWS**

**Để bật SnapStart, làm theo:**

1. Làm một trong các cách sau:
   - Tạo một Event Function mới có bật SnapStart bằng API action [CreateFunction](https://docs.aws.amazon.com/lambda/latest/api/API_CreateFunction.html) với tham số [SnapStart](https://docs.aws.amazon.com/lambda/latest/api/API_SnapStart.html).
   - Bật SnapStart cho một Event Function đã có bằng action [UpdateFunctionConfiguration](https://docs.aws.amazon.com/lambda/latest/api/API_UpdateFunctionConfiguration.html) với tham số [SnapStart](https://docs.aws.amazon.com/lambda/latest/api/API_SnapStart.html).
2. Publish một phiên bản function bằng action [PublishVersion](https://docs.aws.amazon.com/lambda/latest/api/API_PublishVersion.html). Lambda khởi tạo code của bạn, tạo một snapshot của execution environment đã khởi tạo, rồi cache snapshot để truy cập với độ trễ thấp.
3. Xác nhận SnapStart đã được bật cho phiên bản function bằng action [GetFunctionConfiguration](https://docs.aws.amazon.com/lambda/latest/api/API_GetFunctionConfiguration.html). Chỉ định số phiên bản để xác nhận SnapStart đã được bật cho phiên bản đó. Nếu response cho thấy [OptimizationStatus](https://docs.aws.amazon.com/lambda/latest/api/API_SnapStartResponse.html) là `On` và [State](https://docs.aws.amazon.com/lambda/latest/api/API_GetFunctionConfiguration.html#lambda-GetFunctionConfiguration-response-State) là `Active`, thì SnapStart đã được bật và đã có snapshot cho phiên bản function được chỉ định.

```
"SnapStart": { 
        "ApplyOn": "PublishedVersions",
        "OptimizationStatus": "On"
     },
     "State": "Active",
```

4. Invoke phiên bản function bằng action [Invoke](https://docs.aws.amazon.com/lambda/latest/api/API_Invoke.html).

## 4. Lambda SnapStart và trạng thái Event Function

**📘 Theo docs AWS**

Các trạng thái function sau có thể xảy ra khi bạn dùng SnapStart.

**Pending**

Lambda đang khởi tạo code của bạn và chụp snapshot của execution environment đã khởi tạo. Mọi invocation hoặc API action khác tác động lên phiên bản function đều thất bại.

**Active**

Việc tạo snapshot đã hoàn tất và bạn có thể invoke function. Để dùng SnapStart, bạn phải invoke phiên bản function đã publish, không phải phiên bản chưa publish ($LATEST).

**Inactive**

Trạng thái `Inactive` có thể xảy ra khi Lambda định kỳ tạo lại snapshot của function để áp dụng các bản cập nhật phần mềm. Khi đó, nếu function của bạn khởi tạo thất bại, function có thể chuyển sang trạng thái `Inactive`.

Với các function dùng runtime Java, Lambda xóa snapshot sau 14 ngày không có invocation. Nếu bạn invoke phiên bản function sau 14 ngày, Lambda trả về response `SnapStartNotReadyException` và bắt đầu khởi tạo một snapshot mới. Hãy chờ tới khi phiên bản function đạt trạng thái `Active`, rồi invoke lại.

**Failed**

Lambda gặp lỗi khi chạy code khởi tạo hoặc khi tạo snapshot.

**💡 Giải thích thêm**

Với Java, nếu function ít được gọi (có thể cách nhau hơn 14 ngày), lần gọi đầu sau khoảng nghỉ sẽ lỗi `SnapStartNotReadyException`. Bên gọi cần retry sau khi phiên bản về lại `Active`.

## 5. Cập nhật snapshot

**📘 Theo docs AWS**

Lambda tạo một snapshot cho mỗi phiên bản function đã publish. Để cập nhật snapshot, hãy publish một phiên bản function mới.

## 6. Dùng SnapStart với AWS SDK

**📘 Theo docs AWS**

Để thực hiện các lời gọi AWS SDK từ function của bạn, Lambda sinh một bộ credential ngắn hạn bằng cách assume execution role của function. Các credential này có sẵn dưới dạng biến môi trường trong lúc function được invoke. Bạn không cần cung cấp credential cho SDK trực tiếp trong code. Mặc định, credential provider chain lần lượt kiểm tra từng nơi bạn có thể đặt credential và chọn nơi đầu tiên có sẵn, thường là các biến môi trường (`AWS_ACCESS_KEY_ID`, `AWS_SECRET_ACCESS_KEY` và `AWS_SESSION_TOKEN`).

> **Lưu ý**
>
> Khi SnapStart được bật, Lambda runtime tự động dùng container credential (`AWS_CONTAINER_CREDENTIALS_FULL_URI` và `AWS_CONTAINER_AUTHORIZATION_TOKEN`) thay cho các biến môi trường access key. Việc này ngăn credential hết hạn trước khi function được khôi phục.

**💡 Giải thích thêm**

Hệ quả: đừng tự đọc `AWS_ACCESS_KEY_ID` hay `AWS_SESSION_TOKEN` bằng `System.getenv(...)` trong function dùng SnapStart. Hãy để client của AWS SDK dùng credential provider chain mặc định.

## 7. Dùng SnapStart với CloudFormation, AWS SAM và AWS CDK

**📘 Theo docs AWS**

- **AWS CloudFormation:** Khai báo entity [SnapStart](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/aws-properties-lambda-function-snapstart.html) trong template của bạn.
- **AWS Serverless Application Model (AWS SAM):** Khai báo property [SnapStart](https://docs.aws.amazon.com/serverless-application-model/latest/developerguide/sam-resource-function.html#sam-function-snapstart) trong template của bạn.
- **AWS Cloud Development Kit (AWS CDK):** Dùng kiểu [SnapStartProperty](https://docs.aws.amazon.com/cdk/api/v2/java/software/amazon/awscdk/services/lambda/CfnFunction.SnapStartProperty.html).

## 8. Xóa snapshot

**📘 Theo docs AWS**

Lambda xóa snapshot khi:

- Bạn xóa function hoặc phiên bản function.
- **Chỉ với runtime Java** — Bạn không invoke phiên bản function trong 14 ngày. Sau 14 ngày không có invocation, phiên bản function chuyển sang trạng thái [Inactive](#4-lambda-snapstart-và-trạng-thái-event-function). Nếu bạn invoke phiên bản function sau 14 ngày, Lambda trả về response `SnapStartNotReadyException` và bắt đầu khởi tạo một snapshot mới. Hãy chờ tới khi phiên bản function đạt trạng thái [Active](#4-lambda-snapstart-và-trạng-thái-event-function), rồi invoke lại.

Lambda gỡ mọi resource gắn với các snapshot đã xóa, tuân thủ General Data Protection Regulation (GDPR).

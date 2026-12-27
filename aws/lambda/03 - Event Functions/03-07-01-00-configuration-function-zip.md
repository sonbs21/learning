# Deploying Lambda Event Functions as .zip file archives

> Nguồn: **AWS Lambda Developer Guide — Deploying Lambda Event Functions as .zip file archives**
> <https://docs.aws.amazon.com/lambda/latest/dg/configuration-function-zip.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

> **Phần đã lược:** ở mục 1, trang gốc có tab link tới trang đóng gói của từng ngôn ngữ. Bản dịch chỉ giữ tab Java.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Tạo function](#1-tạo-function)
2. [Dùng code editor trong console](#2-dùng-code-editor-trong-console)
3. [Cập nhật code function](#3-cập-nhật-code-function)
4. [Đổi runtime](#4-đổi-runtime)
5. [Đổi kiến trúc](#5-đổi-kiến-trúc)
6. [Dùng Lambda API](#6-dùng-lambda-api)
7. [Tải code function về](#7-tải-code-function-về)
8. [CloudFormation](#8-cloudformation)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Khi tạo một Lambda Event Function, bạn đóng gói code function thành một deployment package. Lambda hỗ trợ hai loại deployment package: container image và file nén .zip. Quy trình tạo function phụ thuộc vào loại deployment package. Để cấu hình function định nghĩa bằng container image, xem [Create a Lambda Event Function using a container image](03-07-02-images-create.md).

Bạn có thể dùng Lambda console và Lambda API để tạo function định nghĩa bằng file nén .zip. Bạn cũng có thể upload file .zip mới để thay đổi code function.

Theo mặc định, khi bạn upload một file .zip, Lambda lưu một bản copy của source code trong Lambda-managed storage. Với [self-managed S3 code storage](03-07-03-configuration-self-managed-storage.md), Lambda đọc source code từ S3 bucket của bạn trong các thao tác tạo và cập nhật function, và không lưu bản copy riêng của source code. Lambda vẫn tạo một dạng biểu diễn nội bộ đã tối ưu của code để phục vụ invocation. Source code trong S3 không bị truy cập ở mỗi lần cold start.

> **Lưu ý**
>
> Bạn không thể đổi [loại deployment package](https://docs.aws.amazon.com/lambda/latest/api/API_CreateFunction.html#lambda-CreateFunction-request-PackageType) (.zip hoặc container image) của function hiện có. Ví dụ, bạn không thể chuyển một function container image sang dùng file nén .zip. Bạn phải tạo function mới.

Chủ đề con: [Encrypting Lambda .zip deployment packages](03-07-01-01-encrypt-zip-package.md).

## 1. Tạo function

**📘 Theo docs AWS**

Khi tạo function định nghĩa bằng file nén .zip, bạn chọn code template, phiên bản ngôn ngữ và execution role cho function. Bạn thêm code function sau khi Lambda tạo function.

**Để tạo function**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn **Create Event Function**.
3. Chọn **Author from scratch** hoặc **Use a blueprint** để tạo function.
4. Dưới **Basic information**, làm các việc sau:
   1. Ở **Function name**, nhập tên function. Tên function dài tối đa 64 ký tự.
   2. Ở **Runtime**, chọn phiên bản ngôn ngữ dùng cho function.
   3. (Tùy chọn) Ở **Architecture**, chọn instruction set architecture dùng cho function. Kiến trúc mặc định là x86\_64. Khi build deployment package cho function, đảm bảo nó tương thích với [instruction set architecture](03-07-06-foundation-arch.md) này.
5. (Tùy chọn) Dưới **Permissions**, mở rộng **Change default execution role**. Bạn có thể tạo **Execution role** mới hoặc dùng role có sẵn.
6. (Tùy chọn) Mở rộng **Advanced settings**. Bạn có thể chọn **Code signing configuration** cho function. Bạn cũng có thể cấu hình một Amazon VPC cho function truy cập.
7. Chọn **Create Event Function**.

Lambda tạo function mới. Giờ bạn có thể dùng console để thêm code function và cấu hình các tham số, tính năng khác của function. Để xem hướng dẫn deploy code, xem trang handler của runtime mà function dùng.

Java: [Deploy Java Lambda Event Functions with .zip or JAR file archives](03-04-05-02-java-package.md).

## 2. Dùng code editor trong console

**📘 Theo docs AWS**

Console tạo Lambda function với một file source duy nhất. Với các ngôn ngữ scripting, bạn có thể sửa file này và thêm file khác bằng code editor có sẵn. Để lưu thay đổi, chọn **Save**. Sau đó, để chạy code, chọn **Test**.

Khi bạn lưu code function, Lambda console tạo một deployment package dạng file nén .zip. Khi bạn phát triển code function bên ngoài console (dùng IDE), bạn cần [tạo deployment package](https://docs.aws.amazon.com/lambda/latest/dg/nodejs-package.html) để upload code lên Lambda function.

## 3. Cập nhật code function

**📘 Theo docs AWS**

Với các ngôn ngữ scripting (Node.js, Python và Ruby), bạn có thể sửa code function trong code editor nhúng sẵn. Nếu code lớn hơn 3MB, hoặc nếu bạn cần thêm thư viện, hoặc với các ngôn ngữ mà editor không hỗ trợ (Java, Go, C#), bạn phải upload code function dưới dạng file nén .zip. Nếu file nén .zip nhỏ hơn 50 MB, bạn có thể upload nó từ máy của mình. Nếu file lớn hơn 50 MB, upload file lên function từ một Amazon S3 bucket.

**Để upload code function dưới dạng file nén .zip**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn function cần cập nhật và chọn tab **Code**.
3. Dưới **Code source**, chọn **Upload from**.
4. Chọn **.zip file**, rồi chọn **Upload**.
   1. Trong hộp chọn file, chọn image version mới, chọn **Open**, rồi chọn **Save**.
5. (Thay cho bước 4) Chọn **Amazon S3 location**.
   1. Trong ô văn bản, nhập S3 link URL của file nén .zip.
   2. Dưới **Code storage mode**, chọn một trong các mục sau:
      - **Copy mode (default)**
      - **Reference mode**
   3. Chọn **Save**.

Khi cập nhật code function từ Amazon S3 bucket bằng AWS CLI, bạn có thể chỉ định code storage mode. Đặt `S3ObjectStorageMode` thành `REFERENCE` để dùng [self-managed S3 code storage](03-07-03-configuration-self-managed-storage.md), hoặc `COPY` (mặc định) để dùng Lambda-managed storage. Bạn có thể đổi storage mode ở mỗi lần cập nhật.

```
aws lambda update-function-code \
  --function-name my-function \
  --s3-bucket my-bucket \
  --s3-key my-function.zip \
  --s3-object-version abc123 \
  --s3-object-storage-mode REFERENCE
```

**💡 Giải thích thêm**

Với Java, code editor trong console không dùng được, nên bạn luôn upload package:

| Kích thước file | Cách upload |
| --- | --- |
| Nhỏ hơn 50 MB | Từ máy của bạn |
| Lớn hơn 50 MB | Từ Amazon S3 bucket |

Ở bước 4, docs gốc viết "image version mới". Theo ngữ cảnh, file cần chọn là file .zip.

## 4. Đổi runtime

**📘 Theo docs AWS**

Nếu bạn cập nhật cấu hình function để dùng runtime mới, có thể bạn cần cập nhật code function cho tương thích với runtime mới. Nếu bạn cập nhật cấu hình function để dùng một runtime khác, bạn **phải** cung cấp code function mới tương thích với runtime và kiến trúc đó. Để xem hướng dẫn tạo deployment package cho code function, xem trang handler của runtime mà function dùng.

Các base image Node.js 20, Python 3.12, Java 21, .NET 8, Ruby 3.3 trở lên dựa trên Amazon Linux 2023 minimal container image. Các base image cũ hơn dùng Amazon Linux 2. AL2023 có một số ưu điểm so với Amazon Linux 2, gồm deployment footprint nhỏ hơn và phiên bản mới hơn của các thư viện như `glibc`. Xem thêm [Introducing the Amazon Linux 2023 runtime for AWS Lambda](https://aws.amazon.com/blogs/compute/introducing-the-amazon-linux-2023-runtime-for-aws-lambda/) trên AWS Compute Blog.

**Để đổi runtime**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn function cần cập nhật và chọn tab **Code**.
3. Cuộn xuống mục **Runtime settings**, nằm dưới code editor.
4. Chọn **Edit**.
   1. Ở **Runtime**, chọn runtime identifier.
   2. Ở **Handler**, chỉ định tên file và handler của function.
   3. Ở **Architecture**, chọn instruction set architecture dùng cho function.
5. Chọn **Save**.

## 5. Đổi kiến trúc

**📘 Theo docs AWS**

Trước khi đổi được instruction set architecture, bạn cần đảm bảo code function tương thích với kiến trúc đích.

Nếu bạn dùng Node.js, Python hoặc Ruby và sửa code function trong editor nhúng sẵn, code hiện có có thể chạy mà không cần sửa.

Tuy nhiên, nếu bạn cung cấp code function bằng deployment package dạng file nén .zip, bạn phải chuẩn bị file nén .zip mới được biên dịch và build đúng cho runtime và instruction-set architecture đích. Để xem hướng dẫn, xem trang handler của function runtime.

**Để đổi instruction set architecture**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn function cần cập nhật và chọn tab **Code**.
3. Dưới **Runtime settings**, chọn **Edit**.
4. Ở **Architecture**, chọn instruction set architecture dùng cho function.
5. Chọn **Save**.

## 6. Dùng Lambda API

**📘 Theo docs AWS**

Để tạo và cấu hình function dùng file nén .zip, dùng các thao tác API sau:

- [CreateFunction](https://docs.aws.amazon.com/lambda/latest/api/API_CreateFunction.html)
- [UpdateFunctionCode](https://docs.aws.amazon.com/lambda/latest/api/API_UpdateFunctionCode.html)
- [UpdateFunctionConfiguration](https://docs.aws.amazon.com/lambda/latest/api/API_UpdateFunctionConfiguration.html)

## 7. Tải code function về

**📘 Theo docs AWS**

Bạn có thể tải về version chưa publish hiện tại (`$LATEST`) của file .zip code function từ Lambda console. Để làm vậy, trước tiên đảm bảo bạn có các permission IAM sau:

- `iam:GetPolicy`
- `iam:GetPolicyVersion`
- `iam:GetRole`
- `iam:GetRolePolicy`
- `iam:ListAttachedRolePolicies`
- `iam:ListRolePolicies`
- `iam:ListRoles`

**Để tải file .zip code function**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn function mà bạn muốn tải file .zip code function.
3. Trong **Function overview**, chọn nút **Download**, rồi chọn **Download function code .zip**.
   1. Hoặc chọn **Download AWS SAM file** để tạo và tải về một SAM template dựa trên cấu hình function. Bạn cũng có thể chọn **Download both** để tải cả file .zip và SAM template.

## 8. CloudFormation

**📘 Theo docs AWS**

Bạn có thể dùng CloudFormation để tạo Lambda function dùng file nén .zip. Trong CloudFormation template, resource `AWS::Lambda::Function` chỉ định Lambda function. Để xem mô tả các thuộc tính trong resource `AWS::Lambda::Function`, xem [AWS::Lambda::Function](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/aws-resource-lambda-function.html) trong *AWS CloudFormation User Guide*.

Trong resource `AWS::Lambda::Function`, đặt các thuộc tính sau để tạo function định nghĩa bằng file nén .zip:

- AWS::Lambda::Function
  - PackageType – Đặt thành `Zip`.
  - Code – Nhập tên Amazon S3 bucket và tên file .zip vào các trường `S3Bucket` và `S3Key`. Với Node.js hoặc Python, bạn có thể cung cấp source code inline của Lambda function.
  - Runtime – Đặt giá trị runtime.
  - Architecture – Đặt giá trị kiến trúc thành `arm64` để dùng bộ xử lý AWS Graviton. Theo mặc định, giá trị kiến trúc là `x86_64`.
  - S3ObjectStorageMode – (Tùy chọn) Đặt thành `REFERENCE` để dùng [self-managed S3 code storage](03-07-03-configuration-self-managed-storage.md). Đặt thành `COPY` (mặc định) để dùng Lambda-managed storage.

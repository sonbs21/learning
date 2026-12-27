# Encrypting Lambda .zip deployment packages

> Nguồn: **AWS Lambda Developer Guide — Encrypting Lambda .zip deployment packages**
> <https://docs.aws.amazon.com/lambda/latest/dg/encrypt-zip-package.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Tạo customer managed key](#1-tạo-customer-managed-key)
2. [Dùng customer managed key cho .zip deployment package](#2-dùng-customer-managed-key-cho-zip-deployment-package)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

AWS Lambda luôn cung cấp mã hóa phía server khi lưu trữ (at rest) cho .zip deployment package và chi tiết cấu hình function bằng một AWS KMS key. Theo mặc định, Lambda dùng một [AWS owned key](https://docs.aws.amazon.com/kms/latest/developerguide/concepts.html#aws-owned-cmk). Nếu hành vi mặc định này phù hợp với quy trình của bạn, bạn không cần thiết lập gì thêm. AWS không tính phí khi bạn dùng key này.

Nếu muốn, bạn có thể cung cấp một AWS KMS customer managed key thay thế. Bạn có thể làm vậy để kiểm soát việc xoay vòng (rotation) KMS key, hoặc để đáp ứng yêu cầu của tổ chức về quản lý KMS key. Khi bạn dùng customer managed key, chỉ những user trong tài khoản của bạn có quyền truy cập KMS key mới xem hoặc quản lý được code hoặc cấu hình của function.

Customer managed key chịu phí AWS KMS tiêu chuẩn. Xem thêm [AWS Key Management Service pricing](https://aws.amazon.com/kms/pricing/).

## 1. Tạo customer managed key

**📘 Theo docs AWS**

Bạn có thể tạo một symmetric customer managed key bằng AWS Management Console hoặc AWS KMS API.

**Để tạo symmetric customer managed key**

Làm theo các bước trong [Creating symmetric KMS keys](https://docs.aws.amazon.com/kms/latest/developerguide/create-keys.html#create-symmetric-cmk) trong *AWS Key Management Service Developer Guide*.

### 1.1 Permission

**Key policy**

[Key policy](https://docs.aws.amazon.com/kms/latest/developerguide/key-policies.html) kiểm soát truy cập customer managed key của bạn. Mỗi customer managed key phải có đúng một key policy, chứa các statement xác định ai được dùng key và dùng thế nào. Xem thêm [How to change a key policy](https://docs.aws.amazon.com/kms/latest/developerguide/key-policy-modifying.html#key-policy-modifying-how-to) trong *AWS Key Management Service Developer Guide*.

Khi bạn dùng customer managed key để mã hóa .zip deployment package, Lambda không thêm [grant](https://docs.aws.amazon.com/kms/latest/developerguide/grants.html) vào key. Thay vào đó, AWS KMS key policy của bạn phải cho phép Lambda gọi các thao tác AWS KMS API sau thay mặt bạn:

- [kms:GenerateDataKey](https://docs.aws.amazon.com/kms/latest/APIReference/API_GenerateDataKey.html)
- [kms:Decrypt](https://docs.aws.amazon.com/kms/latest/APIReference/API_Decrypt.html)

Key policy ví dụ sau cho phép mọi Lambda function trong tài khoản 111122223333 gọi các thao tác AWS KMS cần thiết với customer managed key được chỉ định:

**Ví dụ: AWS KMS key policy**

```json
{
    "Version":"2012-10-17",		 	 	 
    "Statement": [
        {
            "Effect": "Allow",
            "Principal": {
                "Service": "lambda.amazonaws.com"
            },
            "Action": [
                "kms:GenerateDataKey",
                "kms:Decrypt"
            ],
            "Resource": "arn:aws:kms:us-east-1:111122223333:key/key-id",
            "Condition": {
                "StringLike": {
                "kms:EncryptionContext:aws:lambda:FunctionArn": "arn:aws:lambda:us-east-1:111122223333:function:*"
                }
            }
        }
    ]
}
```

Để biết thêm về [khắc phục sự cố truy cập key](https://docs.aws.amazon.com/kms/latest/developerguide/policy-evaluation.html#example-no-iam), xem *AWS Key Management Service Developer Guide*.

**Permission của principal**

Khi bạn dùng customer managed key để mã hóa .zip deployment package, chỉ những [principal](https://docs.aws.amazon.com/IAM/latest/UserGuide/intro-structure.html) có quyền truy cập key đó mới truy cập được .zip deployment package. Ví dụ, principal không có quyền truy cập customer managed key không tải được .zip package bằng presigned S3 URL có trong response của [GetFunction](https://docs.aws.amazon.com/lambda/latest/api/API_GetFunction.html). Mục `Code` của response trả về một `AccessDeniedException`.

**Ví dụ: AWS KMS AccessDeniedException**

```json
{
    "Code": {
        "RepositoryType": "S3",
        "Error": {
            "ErrorCode": "AccessDeniedException",
            "Message": "KMS access is denied. Check your KMS permissions. KMS Exception: AccessDeniedException KMS Message: User: arn:aws:sts::111122223333:assumed-role/LambdaTestRole/session is not authorized to perform: kms:Decrypt on resource: arn:aws:kms:us-east-1:111122223333:key/key-id with an explicit deny in a resource-based policy"
        },
        "SourceKMSKeyArn": "arn:aws:kms:us-east-1:111122223333:key/key-id"
    },
	...
```

Để biết thêm về permission cho AWS KMS key, xem [Authentication and access control for AWS KMS](https://docs.aws.amazon.com/kms/latest/developerguide/control-access.html).

## 2. Dùng customer managed key cho .zip deployment package

**📘 Theo docs AWS**

Dùng các tham số API sau để cấu hình customer managed key cho .zip deployment package:

- [SourceKMSKeyArn](https://docs.aws.amazon.com/lambda/latest/api/API_FunctionCode.html#lambda-Type-FunctionCode-SourceKMSKeyArn): Mã hóa .zip deployment package nguồn (file bạn upload).
- [KMSKeyArn](https://docs.aws.amazon.com/lambda/latest/api/API_CreateFunction.html#lambda-CreateFunction-request-KMSKeyArn): Mã hóa [biến môi trường](03-07-08-01-configuration-envvars-encryption.md) và snapshot của [Lambda SnapStart](03-13-00-snapstart.md).
- [DurableConfig.KMSKeyArn](https://docs.aws.amazon.com/lambda/latest/api/API_DurableConfig.html): Mã hóa [dữ liệu durable execution](03-12-07-durable-encryption.md). Key này độc lập với `KMSKeyArn` ở cấp function.

Khi `SourceKMSKeyArn` và `KMSKeyArn` đều được chỉ định, Lambda dùng key `KMSKeyArn` để mã hóa bản đã giải nén của package mà Lambda dùng để gọi function. Khi `SourceKMSKeyArn` được chỉ định nhưng `KMSKeyArn` thì không, Lambda dùng một [AWS managed key](https://docs.aws.amazon.com/kms/latest/developerguide/concepts.html#aws-managed-cmk) để mã hóa bản đã giải nén của package.

> **Lưu ý**
>
> Với function và layer dùng [self-managed S3 code storage](03-07-03-configuration-self-managed-storage.md), Lambda không lưu bản copy của source code. Code của bạn ở lại trong S3 bucket của bạn, và mã hóa at rest cho source code do cấu hình S3 bucket của bạn quản lý. Lambda sẽ dùng `KMSKeyArn` để mã hóa bản đã giải nén của package mà Lambda dùng để gọi function. Xem thêm [Protecting data with server-side encryption](https://docs.aws.amazon.com/AmazonS3/latest/userguide/serv-side-encryption.html) trong *Amazon Simple Storage Service User Guide*.

**💡 Giải thích thêm**

| Tham số | Mã hóa cái gì |
| --- | --- |
| `SourceKMSKeyArn` | File .zip bạn upload |
| `KMSKeyArn` | Biến môi trường, snapshot SnapStart, bản đã giải nén của package |
| `DurableConfig.KMSKeyArn` | Dữ liệu durable execution |

Docs gốc chưa thống nhất về key dùng cho bản đã giải nén khi thiếu `KMSKeyArn`: đoạn trên viết "AWS managed key", còn phần AWS CLI bên dưới viết "AWS owned key".

### 2.1 Dùng Lambda console

**📘 Theo docs AWS**

**Để thêm mã hóa bằng customer managed key khi tạo function**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn **Create Event Function**.
3. Chọn **Author from scratch** hoặc **Container image**.
4. Dưới **Basic information**, làm các việc sau:
   1. Ở **Function name**, nhập tên function.
   2. Ở **Runtime**, chọn phiên bản ngôn ngữ dùng cho function.
5. Mở rộng **Advanced settings**, rồi chọn **Enable encryption with an AWS KMS customer managed key**.
6. Chọn một customer managed key.
7. Chọn **Create Event Function**.

Để gỡ mã hóa bằng customer managed key, hoặc để dùng key khác, bạn phải upload lại .zip deployment package.

**Để thêm mã hóa bằng customer managed key vào function hiện có**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn tên của một function.
3. Trong khung **Code source**, chọn **Upload from**.
4. Chọn **.zip file** hoặc **Amazon S3 location**.

   ![Upload file .zip từ khung Code source.](https://docs.aws.amazon.com/lambda/latest/dg/images/upload-zip.png)

5. Upload file hoặc nhập vị trí Amazon S3.
6. Chọn **Enable encryption with an AWS KMS customer managed key**.
7. Chọn một customer managed key.
8. Chọn **Save**.

### 2.2 Dùng AWS CLI

**Để thêm mã hóa bằng customer managed key khi tạo function**

Trong ví dụ [create-function](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/create-function.html) sau:

- `--code`: Chỉ định đường dẫn cục bộ tới .zip deployment package (`ZipFile`) và customer managed key để mã hóa nó (`SourceKMSKeyArn`).
- `--kms-key-arn`: Chỉ định customer managed key để mã hóa biến môi trường và bản đã giải nén của deployment package.

```
aws lambda create-function \
  --function-name myFunction \
  --runtime nodejs24.x \
  --handler index.handler \
  --role arn:aws:iam::111122223333:role/service-role/my-lambda-role \
  --code ZipFile=fileb://myFunction.zip,SourceKMSKeyArn=arn:aws:kms:us-east-1:111122223333:key/key-id \
  --kms-key-arn arn:aws:kms:us-east-1:111122223333:key/key2-id
```

Trong ví dụ [create-function](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/create-function.html) sau:

- `--code`: Chỉ định vị trí của file .zip trong một Amazon S3 bucket (`S3Bucket`, `S3Key`, `S3ObjectVersion`) và customer managed key để mã hóa nó (`SourceKMSKeyArn`).
- `--kms-key-arn`: Chỉ định customer managed key để mã hóa biến môi trường và bản đã giải nén của deployment package.

```
aws lambda create-function \
  --function-name myFunction \
  --runtime nodejs24.x --handler index.handler \
  --role arn:aws:iam::111122223333:role/service-role/my-lambda-role \
  --code S3Bucket=amzn-s3-demo-bucket,S3Key=myFileName.zip,S3ObjectVersion=myObjectVersion,SourceKMSKeyArn=arn:aws:kms:us-east-1:111122223333:key/key-id \
  --kms-key-arn arn:aws:kms:us-east-1:111122223333:key/key2-id
```

**Để thêm mã hóa bằng customer managed key vào function hiện có**

Trong ví dụ [update-function-code](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/update-function-code.html) sau:

- `--zip-file`: Chỉ định đường dẫn cục bộ tới .zip deployment package.
- `--source-kms-key-arn`: Chỉ định customer managed key để mã hóa bản nén của deployment package. Lambda dùng một AWS owned key để mã hóa package đã giải nén cho function invocation. Nếu bạn muốn dùng customer managed key để mã hóa bản đã giải nén của package, chạy lệnh [update-function-configuration](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/update-function-configuration.html) với tùy chọn `--kms-key-arn`.

```
aws lambda update-function-code \
  --function-name myFunction \
  --zip-file fileb://myFunction.zip \
  --source-kms-key-arn arn:aws:kms:us-east-1:111122223333:key/key-id
```

Trong ví dụ [update-function-code](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/update-function-code.html) sau:

- `--s3-bucket`: Chỉ định vị trí của file .zip trong một Amazon S3 bucket.
- `--s3-key`: Chỉ định Amazon S3 key của deployment package.
- `--s3-object-version`: Với object có versioning, version của object deployment package cần dùng.
- `--source-kms-key-arn`: Chỉ định customer managed key để mã hóa bản nén của deployment package. Lambda dùng một AWS owned key để mã hóa package đã giải nén cho function invocation. Nếu bạn muốn dùng customer managed key để mã hóa bản đã giải nén của package, chạy lệnh [update-function-configuration](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/update-function-configuration.html) với tùy chọn `--kms-key-arn`.

```
aws lambda update-function-code \
  --function-name myFunction \
  --s3-bucket amzn-s3-demo-bucket \
  --s3-key myFileName.zip \
  --s3-object-version myObject Version
  --source-kms-key-arn arn:aws:kms:us-east-1:111122223333:key/key-id
```

**💡 Giải thích thêm**

Lệnh trên chép nguyên từ docs gốc và thiếu dấu `\` ở cuối dòng `--s3-object-version`. Thêm `\` vào đó trước khi chạy.

**📘 Theo docs AWS**

**Để gỡ mã hóa bằng customer managed key khỏi function hiện có**

Trong ví dụ [update-function-code](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/update-function-code.html) sau, `--zip-file` chỉ định đường dẫn cục bộ tới .zip deployment package. Khi bạn chạy lệnh này mà không có tùy chọn `--source-kms-key-arn`, Lambda dùng một AWS owned key để mã hóa bản nén của deployment package.

```
aws lambda update-function-code \
  --function-name myFunction \
  --zip-file fileb://myFunction.zip
```

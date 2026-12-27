# Self-managed S3 code storage

> Nguồn: **AWS Lambda Developer Guide — Self-managed S3 code storage**
> <https://docs.aws.amazon.com/lambda/latest/dg/configuration-self-managed-storage.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Thiết lập self-managed S3 code storage](#1-thiết-lập-self-managed-s3-code-storage)
2. [Cấu hình permission](#2-cấu-hình-permission)
3. [Tạo function với self-managed S3 storage](#3-tạo-function-với-self-managed-s3-storage)
4. [Dùng self-managed S3 storage với layer](#4-dùng-self-managed-s3-storage-với-layer)
5. [Chuyển đổi giữa các storage mode](#5-chuyển-đổi-giữa-các-storage-mode)
6. [Vòng đời của function với self-managed storage](#6-vòng-đời-của-function-với-self-managed-storage)
7. [Dùng khác tài khoản và khác Region](#7-dùng-khác-tài-khoản-và-khác-region)
8. [Những điều cần cân nhắc](#8-những-điều-cần-cân-nhắc)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Theo mặc định, khi bạn tạo hoặc cập nhật một Lambda Event Function hoặc layer từ file nén .zip, Lambda lưu một bản copy của code trong Lambda-managed storage. Mỗi tài khoản AWS có quota 300 GB cho Lambda-managed storage ở mỗi Region.

Với self-managed S3 code storage, bạn có thể cấu hình Lambda tham chiếu code trực tiếp từ một S3 bucket trong tài khoản của bạn. Lambda không lưu bản copy của code, nên code không bị tính vào quota Lambda-managed storage. Lambda truy cập code trực tiếp từ S3 bucket của bạn.

Self-managed S3 code storage dùng được cho mọi function và layer được tạo và cập nhật bằng file nén .zip. Nó tương thích với mọi S3 storage class, trừ S3 Glacier Flexible Retrieval, S3 Glacier Deep Archive, và các tier Archive Access và Deep Archive Access của S3 Intelligent-Tiering.

> **Lưu ý**
>
> Self-managed S3 code storage không thay đổi kích thước .zip deployment package tối đa, vẫn là 250 MB (đã giải nén).

## 1. Thiết lập self-managed S3 code storage

**📘 Theo docs AWS**

Để dùng self-managed S3 code storage, hoàn thành các bước sau:

1. Tạo một S3 bucket hoặc dùng bucket có sẵn trong tài khoản của bạn.
2. Bật [S3 versioning](https://docs.aws.amazon.com/AmazonS3/latest/userguide/Versioning.html) cho bucket. Lambda cần S3 versioning để theo dõi phải dùng version nào của source object. Mỗi lần bạn upload một .zip package mới, S3 tạo một version mới để Lambda phân biệt được các bản cập nhật.
3. Upload .zip deployment package lên S3 bucket.
4. Cấp cho Lambda service principal các permission `s3:GetObject` và `s3:GetObjectVersion` với source object. Xem [Cấu hình permission](#2-cấu-hình-permission).
5. Tạo hoặc cập nhật function hoặc layer, chỉ định S3 object, S3 key, S3 object version, và đặt `S3ObjectStorageMode` thành `REFERENCE`.

## 2. Cấu hình permission

**📘 Theo docs AWS**

Để dùng self-managed S3 code storage, cấp cho Lambda service principal (`lambda.amazonaws.com`) permission truy cập các source object của bạn. Thêm S3 bucket policy sau:

```json
{
  "Version": "2012-10-17",		 	 	 
  "Statement": [
    {
      "Sid": "LambdaSelfManagedCodeAccess",
      "Effect": "Allow",
      "Action": [
        "s3:GetObject",
        "s3:GetObjectVersion"
      ],
      "Resource": [
        "arn:aws:s3:::my-bucket/my-function.zip"
      ],
      "Principal": {
        "Service": "lambda.amazonaws.com"
      },
      "Condition": {
        "ArnLike": {
          "aws:SourceArn": "arn:aws:lambda:us-east-1:111122223333:function:my-function"
        }
      }
    }
  ]
}
```

S3 bucket policy này tách biệt với execution role của function. Bucket policy là một resource-based policy cấp cho Lambda service principal (`lambda.amazonaws.com`) permission lấy một code object cụ thể để Lambda tối ưu function của bạn. Nó không cấp permission cho principal nào khác, và không cấp permission gọi function. [Execution role](03-23-01-00-lambda-intro-execution-role.md) của function là một IAM identity riêng mà Lambda assume khi chạy function; bạn cấp permission invoke và các permission lúc chạy khác qua các IAM policy gắn vào role đó. Việc cấp cho Lambda service principal quyền truy cập object trong bucket không cho phép các identity khác truy cập các object đó hoặc gọi function của bạn.

## 3. Tạo function với self-managed S3 storage

**📘 Theo docs AWS**

Bạn có thể tạo function với self-managed S3 code storage bằng console, AWS CLI hoặc AWS CloudFormation.

> **Lưu ý**
>
> Code editor của Lambda console không dùng được với function ở Reference mode. Để sửa code function, cập nhật file .zip trong S3 bucket và cập nhật function.

### 3.1 Dùng console

Khi cập nhật function từ một vị trí S3 trong Lambda console, bạn có thể chọn code storage mode.

**Để cập nhật function dùng Reference mode (console)**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn function cần cập nhật và chọn tab **Code**.
3. Dưới **Code source**, chọn **Update**, rồi chọn **Update from a file in Amazon S3**.
4. Ở **Amazon S3 link URL**, nhập S3 link URL của file .zip.
5. Dưới **Code storage mode**, chọn **Reference mode**.
6. Chọn **Save**.

Sau khi bạn cấu hình Reference mode, mục **Code properties** trên tab **Code** của function hiển thị **Code storage mode: Reference** và **S3 location** trỏ tới S3 bucket của bạn.

### 3.2 Dùng AWS CLI

Dùng lệnh `create-function` với tham số `S3ObjectStorageMode=REFERENCE`:

```
aws lambda create-function \
  --function-name my-function \
  --runtime python3.12 \
  --role arn:aws:iam::111122223333:role/lambda-execution-role \
  --handler lambda_function.lambda_handler \
  --code S3Bucket=my-bucket,\
S3Key=my-function.zip,\
S3ObjectVersion=abc123def456,\
S3ObjectStorageMode=REFERENCE
```

Để cập nhật function hiện có dùng self-managed S3 storage:

```
aws lambda update-function-code \
  --function-name my-function \
  --s3-bucket my-bucket \
  --s3-key my-function.zip \
  --s3-object-version abc123def456 \
  --s3-object-storage-mode REFERENCE
```

> **Quan trọng**
>
> Bạn phải chỉ định `S3ObjectStorageMode=REFERENCE` ở mọi lời gọi `update-function-code`. Nếu bạn bỏ qua `S3ObjectStorageMode`, giá trị mặc định là `COPY` và Lambda lưu code của bạn trong Lambda-managed storage.

### 3.3 Dùng AWS CloudFormation

Trong CloudFormation template, đặt `S3ObjectStorageMode` thành `REFERENCE` trong thuộc tính `Code` của resource `AWS::Lambda::Function`:

```yaml
Resources:
  MyFunction:
    Type: AWS::Lambda::Function
    Properties:
      FunctionName: my-function
      Runtime: python3.12
      Handler: lambda_function.lambda_handler
      Role: !GetAtt LambdaExecutionRole.Arn
      Code:
        S3Bucket: my-bucket
        S3Key: my-function.zip
        S3ObjectVersion: abc123def456
        S3ObjectStorageMode: REFERENCE
```

## 4. Dùng self-managed S3 storage với layer

**📘 Theo docs AWS**

Bạn cũng có thể dùng self-managed S3 code storage cho layer version. Dùng lệnh `publish-layer-version` với `S3ObjectStorageMode=REFERENCE`:

```
aws lambda publish-layer-version \
  --layer-name my-layer \
  --content S3Bucket=my-bucket,S3Key=my-layer.zip,S3ObjectStorageMode=REFERENCE \
  --compatible-runtimes python3.12
```

Bạn có thể kết hợp tùy ý Lambda-managed storage và self-managed storage cho code function và code layer.

## 5. Chuyển đổi giữa các storage mode

**📘 Theo docs AWS**

Bạn có thể chuyển giữa Lambda-managed và self-managed S3 code storage khi cập nhật code function hoặc publish layer version mới. Đặt `S3ObjectStorageMode` thành `COPY` hoặc `REFERENCE`:

- `COPY` (mặc định) – Lambda copy source code của bạn vào Lambda-managed storage.
- `REFERENCE` – Lambda tham chiếu source code trực tiếp từ S3 bucket của bạn mà không lưu bản copy.

Khi bạn chuyển từ `COPY` sang `REFERENCE`, Lambda xóa bản copy source code do Lambda quản lý. Khi bạn chuyển từ `REFERENCE` sang `COPY`, Lambda tạo một bản copy source code trong Lambda-managed storage. Chuyển sang `COPY` thất bại nếu bạn vượt giới hạn Lambda-managed code storage.

## 6. Vòng đời của function với self-managed storage

**📘 Theo docs AWS**

Lambda định kỳ truy cập source object từ S3 bucket của bạn để tối ưu lại code function. Bạn phải duy trì quyền truy cập source object để function vẫn active.

- Nếu Lambda mất quyền truy cập source object của một function, function chuyển sang trạng thái `Inactive`. Để khôi phục function, khôi phục quyền truy cập source object và cập nhật function.
- Nếu Lambda mất quyền truy cập source object của một layer, function vẫn `Active`. Bạn có thể cập nhật cấu hình function (không cập nhật layer), cập nhật code function, hoặc cập nhật cấu hình function với layer mới. Tuy nhiên, cập nhật cấu hình function với layer không truy cập được sẽ thất bại.

## 7. Dùng khác tài khoản và khác Region

**📘 Theo docs AWS**

Bạn có thể tạo function và layer từ source code trong S3 bucket ở tài khoản khác và ở Region khác. Lấy object khác Region phát sinh thêm chi phí truyền dữ liệu S3. Xem chi tiết tại [S3 pricing](https://aws.amazon.com/s3/pricing/).

## 8. Những điều cần cân nhắc

**📘 Theo docs AWS**

- Self-managed S3 code storage chỉ dùng được cho function và layer dạng file nén .zip. Function container image tiếp tục dùng Amazon ECR.
- Kích thước .zip deployment package tối đa (250 MB đã giải nén) không đổi.
- Bạn trả phí lưu trữ Amazon S3 tiêu chuẩn cho code lưu trong các bucket tự quản lý. Lambda không tính phí lấy object S3 trong cùng Region.
- Self-managed S3 code storage tương thích với mọi S3 storage class, trừ S3 Glacier Flexible Retrieval, S3 Glacier Deep Archive, và các tier Archive Access và Deep Archive Access của S3 Intelligent-Tiering.
- Bạn có thể dùng các tính năng S3 như S3 Cross-Region Replication để chia sẻ artifact giữa các Region và S3 lifecycle policy để quản lý object.

**💡 Giải thích thêm**

| | `COPY` (mặc định) | `REFERENCE` |
| --- | --- | --- |
| Lambda lưu bản copy source code | Có | Không |
| Tính vào quota 300 GB | Có | Không |

Với `REFERENCE`, bạn phải duy trì quyền truy cập source object. Nếu Lambda mất quyền truy cập source object của function, function chuyển sang `Inactive`.

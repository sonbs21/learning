# Tutorial: Creating and using a customer-managed runtime

> Nguồn: **AWS Lambda Developer Guide — Tutorial: Creating and using a customer-managed runtime**
> <https://docs.aws.amazon.com/lambda/latest/dg/cmr-tutorial.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Điều kiện tiên quyết](#1-điều-kiện-tiên-quyết)
2. [Thiết lập shell](#2-thiết-lập-shell)
3. [Bước 1: Tạo execution role](#3-bước-1-tạo-execution-role)
4. [Bước 2: Tạo runtime](#4-bước-2-tạo-runtime)
5. [Bước 3: Build runtime image](#5-bước-3-build-runtime-image)
6. [Bước 4: Push runtime image lên Amazon ECR](#6-bước-4-push-runtime-image-lên-amazon-ecr)
7. [Bước 5: Tạo runtime version](#7-bước-5-tạo-runtime-version)
8. [Bước 6: Tạo runtime alias](#8-bước-6-tạo-runtime-alias)
9. [Bước 7: Tạo function dùng runtime](#9-bước-7-tạo-function-dùng-runtime)
10. [Bước 8: Gọi function](#10-bước-8-gọi-function)
11. [Bước 9: Cập nhật runtime image](#11-bước-9-cập-nhật-runtime-image)
12. [Bước 10: Tạo runtime version cho bản cập nhật](#12-bước-10-tạo-runtime-version-cho-bản-cập-nhật)
13. [Bước 11: Cập nhật runtime alias sang version mới](#13-bước-11-cập-nhật-runtime-alias-sang-version-mới)
14. [Bước 12: Gọi function với runtime đã cập nhật](#14-bước-12-gọi-function-với-runtime-đã-cập-nhật)
15. [Dọn dẹp tài nguyên](#15-dọn-dẹp-tài-nguyên)
16. [Bước tiếp theo](#16-bước-tiếp-theo)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Trong tutorial này, bạn dùng AWS CLI để tạo một customer-managed runtime và dùng runtime đó trong một Lambda Event Function. Sau đó bạn cập nhật runtime và thấy bản cập nhật tới function mà không cần thay đổi gì trong code function.

Bạn đóng cả hai vai trò. Với vai trò *runtime publisher*, bạn build một runtime image, tạo runtime, tạo runtime version và tạo runtime alias. Với vai trò *runtime consumer*, bạn tạo một function dùng runtime thông qua alias. Để biết thêm về hai vai trò, xem [Runtime publishers and runtime consumers](03-06-00-runtimes-customer-managed.md).

Runtime image trong tutorial này bắt đầu từ Lambda base image cho Python 3.14 và thêm một file text nhỏ, gọi là *marker file*. Function đọc marker file và trả về nội dung file. Response cho biết function đã dùng runtime version nào.

Trong tutorial này, bạn hoàn thành các việc sau:

- Build một runtime image và push image lên Amazon Elastic Container Registry (Amazon ECR)
- Tạo runtime, runtime version và runtime alias
- Tạo và gọi một function dùng runtime alias
- Rollout một bản cập nhật runtime bằng cách trỏ alias tới runtime version mới

**Thời gian hoàn thành** – Khoảng 30 phút.

**Chi phí hoàn thành** – Không tính thêm phí cho customer-managed runtime. Áp dụng phí Lambda tiêu chuẩn cho function invocation, và phí lưu trữ Amazon ECR tiêu chuẩn cho các runtime image. Các invocation trong tutorial này nhiều khả năng nằm trong AWS Free Tier. Để tránh phí tiếp diễn, hoàn thành các bước ở [Dọn dẹp tài nguyên](#15-dọn-dẹp-tài-nguyên). Xem thêm [Pricing](03-06-00-runtimes-customer-managed.md).

**💡 Giải thích thêm**

Bạn đổi vai trò giữa các bước:

| Bước | Vai trò | Kết quả |
| --- | --- | --- |
| 2–6 | Runtime publisher | Runtime có version `v1` và alias `prod` |
| 7–8 | Runtime consumer | Function chạy với `v1` |
| 9–12 | Runtime publisher | Alias trỏ sang `v2`, function chạy với `v2` |

## 1. Điều kiện tiên quyết

**📘 Theo docs AWS**

Trước khi bắt đầu, đảm bảo bạn có:

- AWS CLI phiên bản 2.40.3 trở lên, đã cấu hình credential cho tài khoản AWS của bạn. Để kiểm tra phiên bản, chạy `aws --version`. Để cài đặt hoặc cập nhật AWS CLI, xem [Installing or updating to the latest version of the AWS CLI](https://docs.aws.amazon.com/cli/latest/userguide/getting-started-install.html) trong *AWS Command Line Interface User Guide*.
- [Docker CLI](https://docs.docker.com/get-docker), hoặc một công cụ tương thích như Podman. Các lệnh trong tutorial này dùng Docker.
- Một Bash shell và lệnh **zip**. Trên Windows, bạn có thể dùng Windows Subsystem for Linux (WSL).
- Permission IAM để tạo và xóa runtime, runtime version và runtime alias. Để tạo runtime version, bạn còn cần `ecr:BatchGetImage` và `ecr:GetDownloadUrlForLayer` trên Amazon ECR repository chứa image. Để xem danh sách đầy đủ các IAM action, xem [IAM actions](03-06-06-cmr-permissions.md).
- Permission IAM để dùng runtime alias trong function, gồm `lambda:AssociateRuntimeAlias`. Xem thêm [Before you begin](03-06-03-cmr-using.md).
- Permission để tạo và xóa Amazon ECR repository, IAM role và Lambda function.

Trong tutorial này, runtime và function ở cùng tài khoản. Một identity-based policy là đủ để dùng runtime. Để chia sẻ runtime với tài khoản khác, xem [Sharing and controlling access to customer-managed runtimes](03-06-06-cmr-permissions.md).

## 2. Thiết lập shell

**📘 Theo docs AWS**

Các lệnh trong tutorial này dùng biến shell cho account ID, AWS Region và Amazon ECR repository URI của bạn. Đặt các biến trước khi bắt đầu, và chạy mọi lệnh trong cùng một phiên shell.

**Để thiết lập shell**

1. Tạo một thư mục làm việc cho các file của tutorial, và chuyển vào thư mục đó.

```bash
mkdir cmr-tutorial && cd cmr-tutorial
```

2. Đặt các biến shell. Thay `123456789012` bằng account ID của bạn, và `us-east-1` bằng Region bạn muốn dùng.

```bash
export ACCOUNT_ID=123456789012
export AWS_REGION=us-east-1
export REPO_URI=${ACCOUNT_ID}.dkr.ecr.${AWS_REGION}.amazonaws.com/my-runtime
```

   AWS CLI gửi request tới Region trong biến môi trường `AWS_REGION`. Runtime, Amazon ECR repository và function đều phải ở cùng Region.

## 3. Bước 1: Tạo execution role

**📘 Theo docs AWS**

Mỗi function cần một execution role cấp cho function permission truy cập tài nguyên AWS. Function bạn tạo ở phần sau của tutorial này dùng role đó. Tạo role trước, vì role mới có thể mất vài giây mới dùng được.

Role trong tutorial này cho phép function ghi log vào Amazon CloudWatch Logs. Xem thêm [Defining Lambda Event Function permissions with an execution role](03-23-01-00-lambda-intro-execution-role.md).

**Để tạo execution role**

1. Tạo file tên `trust-policy.json` với nội dung sau. Trust policy cho phép Lambda assume role.

```json
{
  "Version": "2012-10-17",
  "Statement": [
    {
      "Effect": "Allow",
      "Principal": {
        "Service": "lambda.amazonaws.com"
      },
      "Action": "sts:AssumeRole"
    }
  ]
}
```

2. Để tạo role tên `cmr-tutorial-role`, chạy lệnh `create-role`.

```bash
aws iam create-role \
  --role-name cmr-tutorial-role \
  --assume-role-policy-document file://trust-policy.json
```

3. Để cho phép function ghi log, gắn managed policy `AWSLambdaBasicExecutionRole` vào role.

```bash
aws iam attach-role-policy \
  --role-name cmr-tutorial-role \
  --policy-arn arn:aws:iam::aws:policy/service-role/AWSLambdaBasicExecutionRole
```

## 4. Bước 2: Tạo runtime

**📘 Theo docs AWS**

Runtime là tài nguyên cấp cao nhất của một customer-managed runtime. Function tham chiếu runtime bằng ARN của nó. Runtime là cha của các runtime version và runtime alias bạn tạo sau. Xem thêm [Creating a runtime](03-06-02-00-cmr-create.md).

**Để tạo runtime**

1. Để tạo runtime tên `my-runtime`, chạy lệnh `create-runtime`.

```bash
aws lambda-core create-runtime \
  --name my-runtime \
  --description "Tutorial runtime based on the Python 3.14 base image" \
  --license-info "None"
```

   Tên runtime chỉ được chứa chữ thường, chữ số, dấu gạch ngang, dấu gạch dưới và dấu chấm. Bạn sẽ thấy output tương tự như sau:

```json
{
    "Arn": "arn:aws:lambda:us-east-1:123456789012:runtime/my-runtime",
    "Name": "my-runtime",
    "Description": "Tutorial runtime based on the Python 3.14 base image",
    "LicenseInfo": "None",
    "Created": "2026-10-08T09:00:00.000Z",
    "LastModified": "2026-10-08T09:00:00.000Z"
}
```

2. Để lưu runtime ARN vào một biến shell cho các bước sau, chạy lệnh `get-runtime`.

```bash
export RUNTIME_ARN=$(aws lambda-core get-runtime \
  --runtime-name my-runtime \
  --query Arn \
  --output text)
echo ${RUNTIME_ARN}
```

   Bạn sẽ thấy output tương tự như sau:

```bash
arn:aws:lambda:us-east-1:123456789012:runtime/my-runtime
```

Function chưa dùng được runtime. Trước hết, runtime cần một version và một alias.

## 5. Bước 3: Build runtime image

**📘 Theo docs AWS**

Container image định nghĩa nội dung của mỗi runtime version. Image chứa hệ điều hành và language runtime. Image cũng chứa runtime interface client, thành phần chạy code function của bạn. Ở bước này, bạn bắt đầu từ Lambda base image cho Python 3.14 và thêm marker file. Xem thêm [Building a runtime image from a Lambda base image](03-06-01-01-cmr-base-images.md) và [Building runtime images](03-06-01-00-cmr-building-images.md).

**Để build runtime image**

1. Tạo file tên `Dockerfile` với nội dung sau:

```dockerfile
FROM public.ecr.aws/lambda/python:3.14-x86_64
RUN echo "Customer-managed runtime - Version 1" > /var/runtime/runtime-info.txt
```

   Dòng `FROM` dùng biến thể x86\_64 của base image. Dòng `RUN` ghi marker file vào `/var/runtime`, nơi chứa code và thư viện của runtime.

2. Để build image, chạy lệnh `docker build`.

```bash
docker build --platform linux/amd64 --tag ${REPO_URI}:v1 .
```

   Tùy chọn `--platform linux/amd64` build image x86\_64 trên bất kỳ máy tính nào. Tag `v1` xác định image đầu tiên. Tutorial này dùng x86\_64 vì function trong tutorial dùng x86\_64, và một runtime version chỉ hỗ trợ các kiến trúc có trong image của nó. Để build cho arm64 thay thế, dùng base image `python:3.14-arm64` và `--platform linux/arm64`, rồi tạo function với `--architectures arm64`. Để biết thêm về image đa kiến trúc, xem [Architectures](03-06-01-00-cmr-building-images.md).

## 6. Bước 4: Push runtime image lên Amazon ECR

**📘 Theo docs AWS**

Lambda đọc runtime image từ một Amazon ECR repository ở cùng Region với runtime. Ở bước này, bạn tạo repository, cho phép Lambda đọc từ repository, và push image. Xem thêm [Amazon ECR requirements](03-06-02-01-cmr-versions.md).

**Để push runtime image lên Amazon ECR**

1. Để tạo repository tên `my-runtime`, chạy lệnh `create-repository`.

```bash
aws ecr create-repository --repository-name my-runtime
```

   Output có `repositoryUri`, khớp với giá trị của `REPO_URI`.

2. Tạo file tên `ecr-policy.json` với nội dung sau. Repository policy cho phép Lambda service principal đọc image từ repository.

```json
{
  "Version": "2012-10-17",
  "Statement": [
    {
      "Sid": "LambdaReadAccess",
      "Effect": "Allow",
      "Principal": {
        "Service": "lambda.amazonaws.com"
      },
      "Action": [
        "ecr:BatchGetImage",
        "ecr:DescribeImages",
        "ecr:GetDownloadUrlForLayer"
      ]
    }
  ]
}
```

3. Để áp dụng policy cho repository, chạy lệnh `set-repository-policy`.

```bash
aws ecr set-repository-policy \
  --repository-name my-runtime \
  --policy-text file://ecr-policy.json
```

4. Để xác thực Docker với Amazon ECR registry của bạn, chạy lệnh sau.

```bash
aws ecr get-login-password | docker login \
  --username AWS \
  --password-stdin ${ACCOUNT_ID}.dkr.ecr.${AWS_REGION}.amazonaws.com
```

   Bạn sẽ thấy thông báo `Login Succeeded`.

5. Để upload image, chạy lệnh `docker push`.

```bash
docker push ${REPO_URI}:v1
```

## 7. Bước 5: Tạo runtime version

**📘 Theo docs AWS**

Một runtime version trỏ tới một container image trong Amazon ECR. Runtime version là bất biến. Để đổi nội dung runtime sau này, bạn tạo runtime version mới. Xem thêm [Runtime versions](03-06-02-01-cmr-versions.md).

**Để tạo runtime version**

1. Để tạo runtime version tên `v1` từ image, chạy lệnh `create-runtime-version`.

```bash
aws lambda-core create-runtime-version \
  --runtime-name my-runtime \
  --name v1 \
  --image-uri ${REPO_URI}:v1
```

   Bạn sẽ thấy output tương tự như sau. Lambda phân giải image tag thành digest và đọc kiến trúc từ image.

```json
{
    "Name": "v1",
    "Arn": "arn:aws:lambda:us-east-1:123456789012:runtime/my-runtime/version/v1",
    "ResolvedUri": "123456789012.dkr.ecr.us-east-1.amazonaws.com/my-runtime@sha256:4f6a8c0e2b4d6f8a0c2e4b6d8f0a2c4e6b8d0f2a4c6e8b0d2f4a6c8e0b2d4f6a",
    "State": "CREATING",
    "Platforms": [
        {
            "Architecture": "amd64",
            "Os": "linux",
            "Digest": "sha256:4f6a8c0e2b4d6f8a0c2e4b6d8f0a2c4e6b8d0f2a4c6e8b0d2f4a6c8e0b2d4f6a"
        }
    ],
    "Compatibility": {
        "IntegrationModels": [
            "RuntimeAPI"
        ],
        "Architectures": [
            "x86_64"
        ],
        "ManagedInstances": "NotSupported"
    },
    "Created": "2026-10-08T09:10:00.000Z",
    "LastModified": "2026-10-08T09:10:00.000Z"
}
```

2. Runtime version bắt đầu ở trạng thái `CREATING` trong khi Lambda xử lý image. Để chờ tới khi runtime version sẵn sàng, chạy lệnh sau.

```bash
aws lambda-core wait runtime-version-active --runtime-name my-runtime --name v1
```

   Nếu trạng thái của runtime version là `FAILED`, lệnh trả về lỗi. Xem thêm [If the version fails](03-06-02-01-cmr-versions.md).

## 8. Bước 6: Tạo runtime alias

**📘 Theo docs AWS**

Runtime alias là một con trỏ có tên tới một runtime version. Function dùng runtime thông qua alias. Khi bạn trỏ alias tới runtime version mới, các function dùng alias chuyển sang version mới mà không cần cập nhật function. Xem thêm [Runtime aliases](03-06-02-02-cmr-aliases.md).

**Để tạo runtime alias**

1. Để tạo alias tên `prod` trỏ tới runtime version `v1`, chạy lệnh `create-runtime-alias`.

```bash
aws lambda-core create-runtime-alias \
  --runtime-name my-runtime \
  --name prod \
  --runtime-version v1
```

   Alias lấy tính tương thích từ runtime version mà nó trỏ tới. Bạn không thể đặt trực tiếp tính tương thích trên alias.

   Ví dụ sau cho thấy một đoạn trích của output:

```json
{
    "Name": "prod",
    "Arn": "arn:aws:lambda:us-east-1:123456789012:runtime/my-runtime/alias/prod",
    "RuntimeVersion": "v1",
    "RuntimeVersionArn": "arn:aws:lambda:us-east-1:123456789012:runtime/my-runtime/version/v1",
    "State": "CREATING"
}
```

2. Để chờ tới khi alias sẵn sàng, chạy lệnh sau.

```bash
aws lambda-core wait runtime-alias-active --runtime-name my-runtime --name prod
```

## 9. Bước 7: Tạo function dùng runtime

**📘 Theo docs AWS**

Giờ bạn chuyển sang vai trò runtime consumer. Để dùng customer-managed runtime, đặt runtime của function thành `custom`, và chỉ định runtime ARN cùng tên alias. Bạn deploy code function dưới dạng file nén .zip, giống như với Lambda-managed runtime. Xem thêm [Using a customer-managed runtime](03-06-03-cmr-using.md).

**Để tạo function dùng runtime**

1. Tạo file tên `lambda_function.py` với nội dung sau. Handler đọc marker file từ runtime và trả về nội dung file.

```python
def lambda_handler(event, context):
    with open("/var/runtime/runtime-info.txt") as runtime_info:
        content = runtime_info.read()
    return {"statusCode": 200, "body": content}
```

2. Để đóng gói code function, tạo một file nén .zip.

```bash
zip function.zip lambda_function.py
```

3. Để tạo function, chạy lệnh `create-function`. Ở `--role`, dùng ARN của execution role `cmr-tutorial-role` mà bạn đã tạo ở [Bước 1](#3-bước-1-tạo-execution-role).

```bash
aws lambda create-function \
  --function-name my-cmr-function \
  --runtime custom \
  --runtime-config RuntimeArn=${RUNTIME_ARN},RuntimeAlias=prod \
  --handler lambda_function.lambda_handler \
  --zip-file fileb://function.zip \
  --role arn:aws:iam::${ACCOUNT_ID}:role/cmr-tutorial-role \
  --architectures x86_64
```

   Function phải dùng một kiến trúc mà runtime version hỗ trợ. Runtime image trong tutorial này chỉ hỗ trợ x86\_64.

   Ví dụ sau cho thấy một đoạn trích của output:

```json
{
    "FunctionName": "my-cmr-function",
    "FunctionArn": "arn:aws:lambda:us-east-1:123456789012:function:my-cmr-function",
    "Runtime": "custom",
    "RuntimeConfig": {
        "RuntimeArn": "arn:aws:lambda:us-east-1:123456789012:runtime/my-runtime",
        "RuntimeAlias": "prod"
    },
    "Handler": "lambda_function.lambda_handler",
    "Architectures": [
        "x86_64"
    ],
    "State": "Pending"
}
```

   > **Lưu ý**
   >
   > Nếu bạn vừa tạo role vài giây trước, lệnh có thể thất bại với lỗi `The role defined for the function cannot be assumed by Lambda`. Chờ khoảng 10 giây rồi chạy lại lệnh.

4. Để chờ tới khi function sẵn sàng được gọi, chạy lệnh sau.

```bash
aws lambda wait function-active-v2 --function-name my-cmr-function
```

Theo mặc định, function dùng runtime update mode **Auto**. Ở mode **Auto**, Lambda phân giải alias thành một runtime version mỗi lần Lambda tạo execution environment mới cho function. Xem thêm [Controlling runtime updates](03-06-03-cmr-using.md).

## 10. Bước 8: Gọi function

**📘 Theo docs AWS**

Gọi function để xác nhận function chạy trên runtime của bạn.

**Để gọi function**

1. Để gọi function và lưu response vào file, chạy lệnh `invoke`.

```bash
aws lambda invoke --function-name my-cmr-function response.json
```

   Bạn sẽ thấy output sau:

```json
{
    "StatusCode": 200,
    "ExecutedVersion": "$LATEST"
}
```

2. Để xem response của function, hiển thị nội dung của `response.json`.

```bash
cat response.json
```

   Bạn sẽ thấy output sau:

```json
{"statusCode": 200, "body": "Customer-managed runtime - Version 1\n"}
```

   Response chứa marker file từ runtime version `v1`. Marker file xác nhận function đã dùng customer-managed runtime của bạn.

3. (Tùy chọn) Để kiểm tra function dùng runtime version nào, chạy lệnh `get-function-configuration`.

```bash
aws lambda get-function-configuration \
  --function-name my-cmr-function \
  --query RuntimeVersionConfig
```

   Bạn sẽ thấy output tương tự như sau:

```json
{
    "RuntimeVersionArn": "arn:aws:lambda:us-east-1:123456789012:runtime/my-runtime/version/v1"
}
```

   Để biết các cách khác để kiểm tra runtime version, xem [Check which runtime version your function uses](03-06-03-cmr-using.md).

## 11. Bước 9: Cập nhật runtime image

**📘 Theo docs AWS**

Ở các bước 9 đến 12, bạn quay lại vai trò runtime publisher và publish một bản cập nhật cho runtime. Sau đó bạn rollout bản cập nhật thông qua runtime alias. Với customer-managed runtime, bạn có thể cập nhật runtime cho nhiều function cùng lúc. Bạn không cần cập nhật từng function. Để rollout bản cập nhật, bạn build image mới, tạo runtime version mới, và trỏ alias tới version mới. Trong tutorial này, bản cập nhật thay đổi marker file. Xem thêm [Deploying runtime updates](03-06-04-cmr-deploy-updates.md).

Mỗi bản cập nhật runtime bắt đầu bằng một container image mới. Dùng image tag mới cho mỗi lần build, để mỗi runtime version chỉ một image khác nhau.

**Để build và push runtime image đã cập nhật**

1. Thay nội dung của `Dockerfile` bằng nội dung sau:

```dockerfile
FROM public.ecr.aws/lambda/python:3.14-x86_64
RUN echo "Customer-managed runtime - Version 2 (updated)" > /var/runtime/runtime-info.txt
```

2. Để build image đã cập nhật với tag `v2`, chạy lệnh `docker build`.

```bash
docker build --platform linux/amd64 --tag ${REPO_URI}:v2 .
```

3. Để upload image đã cập nhật, chạy lệnh `docker push`.

```bash
docker push ${REPO_URI}:v2
```

   Nếu push thất bại với lỗi xác thực, chạy lại lệnh `docker login` ở [Bước 4](#6-bước-4-push-runtime-image-lên-amazon-ecr).

## 12. Bước 10: Tạo runtime version cho bản cập nhật

**📘 Theo docs AWS**

Tạo runtime version `v2` từ image đã cập nhật. Không function nào dùng runtime version mới cho tới khi bạn trỏ một alias tới version đó.

**Để tạo runtime version mới**

1. Để tạo runtime version `v2`, chạy lệnh `create-runtime-version`.

```bash
aws lambda-core create-runtime-version \
  --runtime-name my-runtime \
  --name v2 \
  --image-uri ${REPO_URI}:v2
```

2. Để chờ tới khi runtime version mới sẵn sàng, chạy lệnh sau.

```bash
aws lambda-core wait runtime-version-active --runtime-name my-runtime --name v2
```

   Nếu trạng thái của runtime version là `FAILED`, lệnh trả về lỗi. Xem thêm [If the version fails](03-06-02-01-cmr-versions.md).

## 13. Bước 11: Cập nhật runtime alias sang version mới

**📘 Theo docs AWS**

Trỏ alias `prod` tới runtime version `v2`. Các function dùng alias ở mode **Auto** bắt đầu dùng `v2` ở lần cold start tiếp theo. Bạn không cần cập nhật các function. Xem thêm [Update an alias to roll out a runtime update](03-06-02-02-cmr-aliases.md).

**Để cập nhật runtime alias**

1. Để trỏ alias tới runtime version `v2`, chạy lệnh `update-runtime-alias`.

```bash
aws lambda-core update-runtime-alias \
  --runtime-name my-runtime \
  --name prod \
  --runtime-version v2
```

   Ví dụ sau cho thấy một đoạn trích của output. Alias ở trạng thái `UPDATING` cho tới khi Lambda hoàn thành việc cập nhật.

```json
{
    "Name": "prod",
    "Arn": "arn:aws:lambda:us-east-1:123456789012:runtime/my-runtime/alias/prod",
    "RuntimeVersion": "v2",
    "RuntimeVersionArn": "arn:aws:lambda:us-east-1:123456789012:runtime/my-runtime/version/v2",
    "State": "UPDATING"
}
```

2. Để chờ tới khi việc cập nhật alias hoàn thành, chạy lệnh sau.

```bash
aws lambda-core wait runtime-alias-active --runtime-name my-runtime --name prod
```

3. Để xác nhận alias trỏ tới runtime version `v2`, chạy lệnh `get-runtime-alias`.

```bash
aws lambda-core get-runtime-alias \
  --runtime-name my-runtime \
  --name prod \
  --query "[State, RuntimeVersion]"
```

   Output hiển thị `ACTIVE` và `v2`:

```json
[
    "ACTIVE",
    "v2"
]
```

## 14. Bước 12: Gọi function với runtime đã cập nhật

**📘 Theo docs AWS**

Các execution environment đang chạy giữ runtime version trước đó cho tới khi Lambda thay thế chúng. Nếu bạn gọi function ngay, response có thể vẫn hiển thị `Version 1`. Các execution environment mới dùng runtime version `v2`.

Trong production, Lambda thay thế execution environment theo thời gian. Bản cập nhật tới các function dần dần. Trong tutorial này, bạn đổi một biến môi trường trên function để Lambda khởi động execution environment mới ngay. Thay đổi này chỉ ảnh hưởng tới thời điểm bản cập nhật xuất hiện. Function nhận `v2` qua alias, không phải qua việc cập nhật function.

**Để gọi function với runtime đã cập nhật**

1. Để khởi động execution environment mới, thêm một biến môi trường vào function.

```bash
aws lambda update-function-configuration \
  --function-name my-cmr-function \
  --environment "Variables={TUTORIAL_STEP=update}"
```

2. Để chờ tới khi việc cập nhật hoàn thành, chạy lệnh sau.

```bash
aws lambda wait function-updated-v2 --function-name my-cmr-function
```

3. Để gọi function, chạy lệnh `invoke`.

```bash
aws lambda invoke --function-name my-cmr-function response.json
```

4. Để xem response của function, hiển thị nội dung của `response.json`.

```bash
cat response.json
```

   Bạn sẽ thấy output sau:

```json
{"statusCode": 200, "body": "Customer-managed runtime - Version 2 (updated)\n"}
```

   Response chứa marker file từ runtime version `v2`. Bạn không thay đổi code function hay runtime configuration của function.

Để roll back một bản cập nhật runtime, trỏ alias về runtime version trước đó. Xem thêm [Roll back a runtime update](03-06-02-02-cmr-aliases.md).

## 15. Dọn dẹp tài nguyên

**📘 Theo docs AWS**

Để tránh phí tiếp diễn, xóa các tài nguyên bạn đã tạo trong tutorial này. Xóa tài nguyên runtime theo thứ tự: alias, rồi các runtime version, rồi runtime.

Lambda không xóa tài nguyên runtime ngay. Thay vào đó, Lambda lên lịch xóa từng tài nguyên sau một thời gian chờ. Trong thời gian chờ, bạn có thể khôi phục tài nguyên. Các lệnh sau dùng thời gian chờ tối thiểu là 7 ngày. Xem thêm [Deleting and restoring runtimes](03-06-09-cmr-delete.md).

**Để dọn dẹp tài nguyên**

1. Để xóa function, chạy lệnh `delete-function`.

```bash
aws lambda delete-function --function-name my-cmr-function
```

2. Để xóa runtime alias, chạy lệnh `delete-runtime-alias`.

```bash
aws lambda-core delete-runtime-alias \
  --runtime-name my-runtime \
  --name prod \
  --recovery-window-in-days 7
```

3. Để xóa cả hai runtime version, chạy lệnh `delete-runtime-version` cho từng version.

```bash
aws lambda-core delete-runtime-version \
  --runtime-name my-runtime \
  --name v1 \
  --recovery-window-in-days 7
aws lambda-core delete-runtime-version \
  --runtime-name my-runtime \
  --name v2 \
  --recovery-window-in-days 7
```

4. Để xóa runtime, chạy lệnh `delete-runtime`.

```bash
aws lambda-core delete-runtime \
  --runtime-name my-runtime \
  --recovery-window-in-days 7
```

   Bạn có thể xóa runtime sau khi alias và các version của runtime đã được lên lịch xóa.

5. (Tùy chọn) Để xác nhận runtime đã được lên lịch xóa, chạy lệnh `get-runtime`.

```bash
aws lambda-core get-runtime --runtime-name my-runtime --query State
```

   Output là `"PENDING_DELETION"`.

6. Để xóa Amazon ECR repository và cả hai image, chạy lệnh `delete-repository`.

```bash
aws ecr delete-repository --repository-name my-runtime --force
```

   Runtime version được khôi phục cần image ban đầu. Nếu bạn có thể sẽ khôi phục các runtime version, giữ repository cho tới khi Lambda xóa vĩnh viễn các version. Xem thêm [Container images and charges](03-06-09-cmr-delete.md).

7. Để gỡ managed policy khỏi execution role, chạy lệnh `detach-role-policy`.

```bash
aws iam detach-role-policy \
  --role-name cmr-tutorial-role \
  --policy-arn arn:aws:iam::aws:policy/service-role/AWSLambdaBasicExecutionRole
```

8. Để xóa execution role, chạy lệnh `delete-role`.

```bash
aws iam delete-role --role-name cmr-tutorial-role
```

9. Lambda đã tạo một log group tên `/aws/lambda/my-cmr-function` trong Amazon CloudWatch Logs. Để xóa log group, chạy lệnh `delete-log-group`.

   Trước khi chạy lệnh, chờ ít nhất 1 phút sau invocation cuối cùng để Lambda gửi xong log event. Nếu không, Lambda có thể tạo lại log group.

```bash
aws logs delete-log-group --log-group-name /aws/lambda/my-cmr-function
```

10. (Tùy chọn) Để gỡ các runtime image khỏi máy tính của bạn, chạy lệnh `docker rmi`. Lệnh `docker build` đã lưu một bản copy của mỗi image trên máy, và việc xóa Amazon ECR repository không gỡ chúng.

```bash
docker rmi ${REPO_URI}:v1 ${REPO_URI}:v2
```

> **Lưu ý**
>
> Runtime, runtime version và runtime alias đã lên lịch xóa vẫn giữ tên và được tính vào quota của bạn cho tới khi Lambda xóa vĩnh viễn chúng. Để chạy lại tutorial này trước lúc đó, khôi phục các tài nguyên runtime hoặc dùng tên khác. Xem thêm [Restoring a runtime, runtime version, or runtime alias](03-06-09-cmr-delete.md) và [Customer-managed runtimes](../09%20-%20Lambda%20quotas/09-gettingstarted-limits.md) trong [Lambda quotas](../09%20-%20Lambda%20quotas/09-gettingstarted-limits.md).

## 16. Bước tiếp theo

**📘 Theo docs AWS**

Để tìm hiểu thêm, xem các chủ đề sau:

- Để biết nên đưa gì vào runtime image, xem [Building runtime images](03-06-01-00-cmr-building-images.md).
- Để tự viết runtime interface client, xem [Tutorial: Creating a Bash runtime](03-06-01-03-02-runtimes-walkthrough.md).
- Để biết cách rollout bản cập nhật runtime an toàn, xem [Deploying runtime updates](03-06-04-cmr-deploy-updates.md).
- Để biết runtime consumer thiết lập function thế nào, xem [Using a customer-managed runtime](03-06-03-cmr-using.md).
- Để chia sẻ runtime với tài khoản khác, xem [Sharing and controlling access to customer-managed runtimes](03-06-06-cmr-permissions.md).

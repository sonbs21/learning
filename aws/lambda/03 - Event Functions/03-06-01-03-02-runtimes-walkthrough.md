# Tutorial: Creating a Bash runtime

> Nguồn: **AWS Lambda Developer Guide — Tutorial: Creating a Bash runtime**
> <https://docs.aws.amazon.com/lambda/latest/dg/runtimes-walkthrough.html>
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
2. [Bash runtime hoạt động như thế nào](#2-bash-runtime-hoạt-động-như-thế-nào)
3. [Bước 1: Tạo execution role](#3-bước-1-tạo-execution-role)
4. [Bước 2: Viết runtime interface client](#4-bước-2-viết-runtime-interface-client)
5. [Bước 3: Build và push runtime image](#5-bước-3-build-và-push-runtime-image)
6. [Bước 4: Tạo runtime, runtime version và alias](#6-bước-4-tạo-runtime-runtime-version-và-alias)
7. [Bước 5: Tạo và gọi function](#7-bước-5-tạo-và-gọi-function)
8. [Dọn dẹp](#8-dọn-dẹp)
9. [Bước tiếp theo](#9-bước-tiếp-theo)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Trong hướng dẫn này, bạn viết một runtime interface client (RIC) tối giản bằng Bash. Bạn build RIC vào một runtime image, và tạo một customer-managed runtime từ image đó. Sau đó bạn tạo và gọi một Lambda Event Function dùng runtime này.

Hướng dẫn cho thấy cách một runtime dùng Lambda runtime API. Dùng cùng cách này để thêm hỗ trợ cho một ngôn ngữ mới. Để biết các yêu cầu mà mọi runtime phải đáp ứng, xem [Supporting a new programming language for AWS Lambda Event Functions](03-06-01-03-00-runtimes-custom.md). Để biết API mà runtime gọi, xem [Using the Lambda runtime API](03-06-01-03-01-runtimes-api.md). Để biết runtime image gồm những gì, xem [Building runtime images](03-06-01-00-cmr-building-images.md).

Một số bước giống với hướng dẫn chính về customer-managed runtime. Để xem các bước cơ bản trên một Lambda base image, gồm cả cách cập nhật runtime, xem [Tutorial: Creating and using a customer-managed runtime](03-06-10-cmr-tutorial.md).

**Chi phí để hoàn thành** – Không có phí bổ sung cho customer-managed runtime. Áp dụng phí Lambda tiêu chuẩn cho function invocation, và phí lưu trữ Amazon ECR tiêu chuẩn cho runtime image. Để tránh phát sinh phí, hãy hoàn thành các bước trong phần [Dọn dẹp](#8-dọn-dẹp).

## 1. Điều kiện tiên quyết

**📘 Theo docs AWS**

Hướng dẫn này giả định bạn có một số kiến thức về các thao tác Lambda cơ bản và Lambda console. Nếu chưa, hãy làm theo hướng dẫn trong [Create a Lambda function with the console](03-02-getting-started.md) để tạo Lambda function đầu tiên.

Để hoàn thành các bước sau, bạn cần [AWS CLI version 2](https://docs.aws.amazon.com/cli/latest/userguide/getting-started-install.html). Các lệnh và output mong đợi được liệt kê trong các khối riêng:

```
aws --version
```

Bạn sẽ thấy output sau:

```
aws-cli/2.13.27 Python/3.11.6 Linux/4.14.328-248.540.amzn2.x86_64 exe/x86_64.amzn.2
```

Với các lệnh dài, ký tự escape (`\`) được dùng để tách một lệnh thành nhiều dòng.

Trên Linux và macOS, dùng shell và package manager bạn thích.

> **Lưu ý**
>
> Trên Windows, một số lệnh Bash CLI bạn thường dùng với Lambda (như `zip`) không được các terminal có sẵn của hệ điều hành hỗ trợ. Để có một phiên bản Ubuntu và Bash tích hợp với Windows, [cài Windows Subsystem for Linux](https://docs.microsoft.com/en-us/windows/wsl/install-win10). Các lệnh CLI ví dụ trong guide này dùng định dạng Linux. Các lệnh có JSON inline phải được định dạng lại nếu bạn dùng Windows CLI.

Bạn cũng cần:

- AWS CLI phiên bản 2.40.3 trở lên. Để kiểm tra phiên bản, chạy `aws --version`. Để cài hoặc cập nhật AWS CLI, xem [Installing or updating to the latest version of the AWS CLI](https://docs.aws.amazon.com/cli/latest/userguide/getting-started-install.html) trong *AWS Command Line Interface User Guide*.
- [Docker CLI](https://docs.docker.com/get-docker), hoặc công cụ tương thích như Podman. Các lệnh trong hướng dẫn này dùng Docker.
- Permission IAM để tạo và xóa runtime, runtime version và runtime alias. Để tạo runtime version, bạn còn cần `ecr:BatchGetImage` và `ecr:GetDownloadUrlForLayer` trên Amazon ECR repository chứa image. Để xem danh sách đầy đủ các IAM action, xem [IAM actions](03-06-06-cmr-permissions.md).
- Permission IAM để dùng runtime alias trong function, gồm `lambda:AssociateRuntimeAlias`. Xem thêm [Before you begin](03-06-03-cmr-using.md).
- Permission để tạo và xóa Amazon ECR repository và Lambda function.
- Permission IAM để tạo và xóa execution role của function, và để truyền role cho Lambda: `iam:CreateRole`, `iam:AttachRolePolicy`, `iam:PassRole`, `iam:DetachRolePolicy` và `iam:DeleteRole`.

**💡 Giải thích thêm**

Output mẫu của docs là `aws-cli/2.13.27`, nhưng danh sách yêu cầu lại ghi **2.40.3 trở lên**. Hãy theo con số 2.40.3.

## 2. Bash runtime hoạt động như thế nào

**📘 Theo docs AWS**

Runtime trong hướng dẫn này chỉ có một phần: một Bash script tên `bootstrap`. Script `bootstrap` chính là RIC. Script nối code function với Lambda thông qua runtime API.

Runtime image bắt đầu từ Lambda OS-only base image, `provided:al2023`. `ENTRYPOINT` của base image là `/lambda-entrypoint.sh`. Khi Lambda khởi động một execution environment, `/lambda-entrypoint.sh` đặt environment variable `_HANDLER` thành handler của function. Sau đó `/lambda-entrypoint.sh` chạy `/var/runtime/bootstrap`. Xem thêm [Choosing an entrypoint](03-06-01-02-cmr-images-from-scratch.md).

Runtime định nghĩa định dạng handler. Bash runtime dùng định dạng `file.function`. Ví dụ, handler `function.handler` chỉ tới hàm `handler` trong file `function.sh`.

Script `bootstrap` làm các việc sau:

1. Đọc tên file từ `_HANDLER`, và nạp `$LAMBDA_TASK_ROOT/file.sh`. Lambda giải nén code function vào thư mục trong `LAMBDA_TASK_ROOT`.
2. Gửi request `GET` tới đường dẫn `/runtime/invocation/next` để lấy invocation event tiếp theo. Request chờ tới khi có event. Xem thêm [Next invocation](03-06-01-03-01-runtimes-api.md).
3. Đọc header `Lambda-Runtime-Aws-Request-Id` và header `Lambda-Runtime-Invocation-Id` từ response.
4. Gọi hàm handler với dữ liệu event.
5. Gửi output của handler trong request `POST` tới đường dẫn `/runtime/invocation/AwsRequestId/response`. Request có header `Lambda-Runtime-Invocation-Id` với giá trị từ bước 3. Xem thêm [Invocation response](03-06-01-03-01-runtimes-api.md).
6. Quay lại bước 2 cho event tiếp theo.

> **Lưu ý**
>
> Bash runtime là một ví dụ tối giản. Script `bootstrap` không báo lỗi cho Lambda, và không cung cấp thông tin context cho handler. Một runtime cho production báo lỗi bằng method [Initialization error](03-06-01-03-01-runtimes-api.md) và [Invocation error](03-06-01-03-01-runtimes-api.md). Để biết mọi trách nhiệm của runtime, xem [Requirements](03-06-01-03-00-runtimes-custom.md).

## 3. Bước 1: Tạo execution role

**📘 Theo docs AWS**

Function bạn tạo ở phần sau của hướng dẫn cần một execution role. Hãy tạo role trước, vì một role mới có thể mất vài giây mới dùng được.

Trong hướng dẫn này, bạn tạo một role chỉ cấp permission cơ bản: managed policy `AWSLambdaBasicExecutionRole` cho phép function ghi log vào Amazon CloudWatch Logs. Nếu function cần gọi các dịch vụ AWS khác, thêm các permission cần thiết vào role, hoặc dùng execution role khác. Xem thêm [Defining Lambda Event Function permissions with an execution role](03-23-01-00-lambda-intro-execution-role.md).

**Để tạo execution role**

1. Để tạo role tên `bash-tutorial-role` mà Lambda có thể assume, chạy lệnh `create-role`.

```bash
aws iam create-role \
  --role-name bash-tutorial-role \
  --assume-role-policy-document '{"Version":"2012-10-17","Statement":[{"Effect":"Allow","Principal":{"Service":"lambda.amazonaws.com"},"Action":"sts:AssumeRole"}]}'
```

2. Để cho phép function ghi log, gắn managed policy `AWSLambdaBasicExecutionRole` vào role.

```bash
aws iam attach-role-policy \
  --role-name bash-tutorial-role \
  --policy-arn arn:aws:iam::aws:policy/service-role/AWSLambdaBasicExecutionRole
```

## 4. Bước 2: Viết runtime interface client

**📘 Theo docs AWS**

Tạo script `bootstrap`. Ở bước tiếp theo, bạn cài script vào `/var/runtime/bootstrap` trong runtime image.

**Để viết runtime interface client**

1. Tạo thư mục cho project, và chuyển vào thư mục đó.

```bash
mkdir bash-runtime-tutorial && cd bash-runtime-tutorial
```

2. Tạo file tên `bootstrap` với nội dung sau:

```bash
#!/bin/bash

set -euo pipefail

# Initialization - load function handler
source $LAMBDA_TASK_ROOT/"$(echo $_HANDLER | cut -d. -f1).sh"

# Processing
while true
do
  HEADERS="$(mktemp)"
  # Get an event. The HTTP request will block until one is received
  EVENT_DATA=$(curl -sS -LD "$HEADERS" "http://${AWS_LAMBDA_RUNTIME_API}/2018-06-01/runtime/invocation/next")

  # Extract request ID by scraping response headers received above
  REQUEST_ID=$(grep -Fi Lambda-Runtime-Aws-Request-Id "$HEADERS" | tr -d '[:space:]' | cut -d: -f2)

  # Extract invocation ID for cross-wiring protection, if present
  INVOCATION_ID=$(grep -Fi Lambda-Runtime-Invocation-Id "$HEADERS" | tr -d '[:space:]' | cut -d: -f2 || true)

  # Run the handler function from the script
  RESPONSE=$($(echo "$_HANDLER" | cut -d. -f2) "$EVENT_DATA")

  # Send the response, echoing the invocation ID
  curl -sS "http://${AWS_LAMBDA_RUNTIME_API}/2018-06-01/runtime/invocation/$REQUEST_ID/response"  -d "$RESPONSE" \
    ${INVOCATION_ID:+--header "Lambda-Runtime-Invocation-Id: $INVOCATION_ID"}

  # Remove the temporary headers file
  rm -f "$HEADERS"
done
```

   Script lấy endpoint của runtime API từ environment variable `AWS_LAMBDA_RUNTIME_API`. Để lấy request ID, script lưu các response header vào một file tạm, rồi đọc header `Lambda-Runtime-Aws-Request-Id` từ file đó. Sau khi gửi response, script xóa file. Header `Lambda-Runtime-Invocation-Id` có thể không có, ví dụ khi bạn test runtime ở local bằng runtime interface emulator. Trong trường hợp đó, script tiếp tục mà không có nó.

**💡 Giải thích thêm**

Đối chiếu script với 6 việc ở [mục 2](#2-bash-runtime-hoạt-động-như-thế-nào):

| Dòng trong script | Việc |
| --- | --- |
| `source $LAMBDA_TASK_ROOT/...` | 1. Nạp file handler |
| `curl ... /runtime/invocation/next` | 2. Chờ và lấy event |
| Hai lệnh `grep` | 3. Lấy request ID và invocation ID từ header |
| `RESPONSE=$(...)` | 4. Gọi handler |
| `curl ... /response` | 5. Gửi kết quả |
| `while true` | 6. Lặp lại |

## 5. Bước 3: Build và push runtime image

**📘 Theo docs AWS**

Mỗi runtime version lấy nội dung từ một container image trong Amazon Elastic Container Registry (Amazon ECR). Runtime image trong hướng dẫn này thêm script `bootstrap` vào OS-only base image. Để biết thêm về cách build runtime image không có Lambda language base image, xem [Building runtime images from scratch](03-06-01-02-cmr-images-from-scratch.md).

**Để build runtime image**

1. Tạo file tên `Dockerfile` với nội dung sau:

```dockerfile
FROM public.ecr.aws/lambda/provided:al2023

# Install the runtime interface client.
COPY bootstrap /var/runtime/bootstrap
RUN chmod 755 /var/runtime/bootstrap

# Keep the inherited ENTRYPOINT, /lambda-entrypoint.sh. Don't set CMD.
```

   Runtime image kế thừa `ENTRYPOINT` của base image, vốn chạy `/var/runtime/bootstrap`.

2. Đặt các biến shell cho account ID, AWS Region và URI của Amazon ECR repository. Thay `123456789012` bằng account ID của bạn, và `us-east-1` bằng Region bạn muốn dùng.

```bash
export ACCOUNT_ID=123456789012
export AWS_REGION=us-east-1
export REPO_URI=${ACCOUNT_ID}.dkr.ecr.${AWS_REGION}.amazonaws.com/bash-runtime
```

   AWS CLI gửi request tới Region trong environment variable `AWS_REGION`. Runtime, Amazon ECR repository và function đều phải ở cùng Region. Chạy các lệnh còn lại trong cùng phiên shell.

3. Để build runtime image, chạy lệnh `docker build`.

```bash
docker build --platform linux/amd64 --tag ${REPO_URI}:v1 .
```

   Tùy chọn `--platform linux/amd64` build image x86\_64 trên bất kỳ máy tính nào.

Tiếp theo, tạo một Amazon ECR repository, cho phép Lambda đọc từ repository, và push runtime image. Xem thêm [Amazon ECR requirements](03-06-02-01-cmr-versions.md).

**Để push runtime image lên Amazon ECR**

1. Để tạo repository tên `bash-runtime`, chạy lệnh `create-repository`.

```bash
aws ecr create-repository --repository-name bash-runtime
```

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
  --repository-name bash-runtime \
  --policy-text file://ecr-policy.json
```

4. Để xác thực Docker với Amazon ECR registry của bạn, chạy lệnh sau.

```bash
aws ecr get-login-password | docker login \
  --username AWS \
  --password-stdin ${ACCOUNT_ID}.dkr.ecr.${AWS_REGION}.amazonaws.com
```

   Bạn sẽ thấy thông báo `Login Succeeded`.

5. Để upload runtime image, chạy lệnh `docker push`.

```bash
docker push ${REPO_URI}:v1
```

## 6. Bước 4: Tạo runtime, runtime version và alias

**📘 Theo docs AWS**

Function dùng customer-managed runtime thông qua ba tài nguyên. Runtime là tài nguyên cha. Một runtime version trỏ tới một runtime image. Một runtime alias trỏ tới một runtime version. Xem thêm [Creating a runtime](03-06-02-00-cmr-create.md), [Runtime versions](03-06-02-01-cmr-versions.md) và [Runtime aliases](03-06-02-02-cmr-aliases.md).

**Để tạo runtime**

1. Để tạo runtime tên `bash-runtime`, chạy lệnh `create-runtime`.

```bash
aws lambda-core create-runtime \
  --name bash-runtime \
  --description "Minimal Bash runtime"
```

   Bạn sẽ thấy output tương tự như sau:

```json
{
    "Arn": "arn:aws:lambda:us-east-1:123456789012:runtime/bash-runtime",
    "Name": "bash-runtime",
    "Description": "Minimal Bash runtime",
    "LicenseInfo": "",
    "Created": "2026-10-08T09:00:00.000Z",
    "LastModified": "2026-10-08T09:00:00.000Z"
}
```

2. Để lưu runtime ARN vào một biến shell cho các bước sau, chạy lệnh `get-runtime`.

```bash
export RUNTIME_ARN=$(aws lambda-core get-runtime \
  --runtime-name bash-runtime \
  --query Arn \
  --output text)
echo ${RUNTIME_ARN}
```

**Để tạo runtime version**

1. Để tạo runtime version tên `v1` từ runtime image, chạy lệnh `create-runtime-version`.

```bash
aws lambda-core create-runtime-version \
  --runtime-name bash-runtime \
  --name v1 \
  --image-uri ${REPO_URI}:v1
```

   Ví dụ sau là một đoạn trích của output. Lambda phân giải image tag thành digest và đọc platform (kiến trúc và OS) từ runtime image.

```json
{
    "Name": "v1",
    "Arn": "arn:aws:lambda:us-east-1:123456789012:runtime/bash-runtime/version/v1",
    "ResolvedUri": "123456789012.dkr.ecr.us-east-1.amazonaws.com/bash-runtime@sha256:0a1afafd0777718289b2301be0926e267ef17bd9440521e141d51364e7a5fbb5",
    "State": "CREATING",
    "Platforms": [
        {
            "Architecture": "amd64",
            "Os": "linux",
            "Digest": "sha256:0a1afafd0777718289b2301be0926e267ef17bd9440521e141d51364e7a5fbb5"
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
    }
}
```

2. Để chờ tới khi runtime version sẵn sàng, chạy lệnh sau.

```bash
aws lambda-core wait runtime-version-active --runtime-name bash-runtime --name v1
```

   Nếu trạng thái của runtime version là `FAILED`, lệnh trả về lỗi. Xem thêm [If the version fails](03-06-02-01-cmr-versions.md).

**Để tạo runtime alias**

1. Để tạo alias tên `prod` trỏ tới runtime version `v1`, chạy lệnh `create-runtime-alias`.

```bash
aws lambda-core create-runtime-alias \
  --runtime-name bash-runtime \
  --name prod \
  --runtime-version v1
```

   Ví dụ sau là một đoạn trích của output.

```json
{
    "Name": "prod",
    "Arn": "arn:aws:lambda:us-east-1:123456789012:runtime/bash-runtime/alias/prod",
    "RuntimeVersion": "v1",
    "RuntimeVersionArn": "arn:aws:lambda:us-east-1:123456789012:runtime/bash-runtime/version/v1",
    "State": "CREATING"
}
```

2. Để chờ tới khi alias sẵn sàng, chạy lệnh sau.

```bash
aws lambda-core wait runtime-alias-active --runtime-name bash-runtime --name prod
```

## 7. Bước 5: Tạo và gọi function

**📘 Theo docs AWS**

Tạo một function dùng Bash runtime. File nén .zip của function chỉ chứa handler script. Runtime image cung cấp script `bootstrap`. Xem thêm [Using a customer-managed runtime](03-06-03-cmr-using.md).

**Để tạo và gọi function**

1. Tạo file tên `function.sh` với nội dung sau. Hàm `handler` nhận dữ liệu event, ghi dữ liệu event ra `stderr`, và trả về response.

```bash
function handler () {
  EVENT_DATA=$1
  echo "$EVENT_DATA" 1>&2;
  RESPONSE="Echoing request: '$EVENT_DATA'"

  echo $RESPONSE
}
```

2. Để cho handler script quyền thực thi và thêm script vào file nén .zip, chạy các lệnh sau.

```bash
chmod 755 function.sh
zip function.zip function.sh
```

3. Để tạo function, chạy lệnh `create-function`. Với `--role`, dùng ARN của execution role `bash-tutorial-role` bạn đã tạo ở [Bước 1](#3-bước-1-tạo-execution-role).

```bash
aws lambda create-function \
  --function-name bash-function \
  --runtime custom \
  --runtime-config RuntimeArn=${RUNTIME_ARN},RuntimeAlias=prod \
  --handler function.handler \
  --zip-file fileb://function.zip \
  --role arn:aws:iam::${ACCOUNT_ID}:role/bash-tutorial-role \
  --architectures x86_64
```

   Handler `function.handler` cho Bash runtime biết cần nạp `function.sh` và gọi hàm `handler`. Function phải dùng một kiến trúc mà runtime version hỗ trợ. Runtime image trong hướng dẫn này chỉ hỗ trợ x86\_64.

   > **Lưu ý**
   >
   > Nếu bạn vừa tạo role vài giây trước, lệnh có thể thất bại với lỗi `The role defined for the function cannot be assumed by Lambda`. Chờ khoảng 10 giây rồi chạy lại lệnh.

4. Để chờ tới khi function sẵn sàng được gọi, chạy lệnh sau.

```bash
aws lambda wait function-active-v2 --function-name bash-function
```

5. Để gọi function, chạy lệnh `invoke`.

```bash
aws lambda invoke \
  --function-name bash-function \
  --payload '{"text":"Hello"}' \
  --cli-binary-format raw-in-base64-out \
  response.txt
```

   Tùy chọn **cli-binary-format** là bắt buộc nếu bạn dùng AWS CLI version 2. Để đặt nó làm mặc định, chạy `aws configure set cli-binary-format raw-in-base64-out`. Xem thêm [AWS CLI supported global command line options](https://docs.aws.amazon.com/cli/latest/userguide/cli-configure-options.html#cli-configure-options-list) trong *AWS Command Line Interface User Guide for Version 2*.

   Bạn sẽ thấy output sau:

```json
{
    "StatusCode": 200,
    "ExecutedVersion": "$LATEST"
}
```

6. Để xem response của function, hiển thị nội dung của `response.txt`.

```bash
cat response.txt
```

   Bạn sẽ thấy output sau:

```text
Echoing request: '{"text":"Hello"}'
```

   Response đến từ hàm `handler`, đi qua script `bootstrap` trong customer-managed runtime của bạn.

## 8. Dọn dẹp

**📘 Theo docs AWS**

Lambda không tính phí lưu trữ runtime, runtime version và alias của nó, hay function. Tuy nhiên, Amazon ECR tính phí lưu trữ runtime image. Khi xong hướng dẫn này, hãy xóa các tài nguyên bạn đã tạo. Xóa các tài nguyên runtime theo thứ tự: alias, rồi runtime version, rồi runtime.

Lambda không xóa tài nguyên runtime ngay. Trước tiên, Lambda lên lịch xóa từng tài nguyên. Bạn có thể khôi phục tài nguyên trong thời gian chờ. Các lệnh sau dùng thời gian chờ tối thiểu là 7 ngày. Xem thêm [Deleting and restoring runtimes](03-06-09-cmr-delete.md).

**Để dọn dẹp tài nguyên**

1. Để xóa function, chạy lệnh `delete-function`.

```bash
aws lambda delete-function --function-name bash-function
```

2. Để xóa runtime alias, chạy lệnh `delete-runtime-alias`.

```bash
aws lambda-core delete-runtime-alias \
  --runtime-name bash-runtime \
  --name prod \
  --recovery-window-in-days 7
```

3. Để xóa runtime version, chạy lệnh `delete-runtime-version`.

```bash
aws lambda-core delete-runtime-version \
  --runtime-name bash-runtime \
  --name v1 \
  --recovery-window-in-days 7
```

4. Để xóa runtime, chạy lệnh `delete-runtime`.

```bash
aws lambda-core delete-runtime \
  --runtime-name bash-runtime \
  --recovery-window-in-days 7
```

   Bạn có thể xóa runtime sau khi alias và version của nó đã được lên lịch xóa.

5. (Tùy chọn) Để xác nhận runtime đã được lên lịch xóa, chạy lệnh `get-runtime`.

```bash
aws lambda-core get-runtime --runtime-name bash-runtime --query State
```

   Output là `"PENDING_DELETION"`.

6. Để xóa Amazon ECR repository và runtime image, chạy lệnh `delete-repository`.

```bash
aws ecr delete-repository --repository-name bash-runtime --force
```

   Một runtime version được khôi phục cần image gốc. Nếu bạn có thể sẽ khôi phục runtime version, hãy giữ repository cho tới khi Lambda xóa vĩnh viễn version đó. Xem thêm [Container images and charges](03-06-09-cmr-delete.md).

7. Để gỡ managed policy khỏi execution role, chạy lệnh `detach-role-policy`.

```bash
aws iam detach-role-policy \
  --role-name bash-tutorial-role \
  --policy-arn arn:aws:iam::aws:policy/service-role/AWSLambdaBasicExecutionRole
```

8. Để xóa execution role, chạy lệnh `delete-role`.

```bash
aws iam delete-role --role-name bash-tutorial-role
```

9. Lambda đã tạo một log group tên `/aws/lambda/bash-function` trong Amazon CloudWatch Logs. Để xóa log group, chạy lệnh `delete-log-group`.

   Trước khi chạy lệnh, chờ ít nhất 1 phút sau invocation cuối cùng để Lambda gửi xong các log event. Nếu không, Lambda có thể tạo lại log group.

```bash
aws logs delete-log-group --log-group-name /aws/lambda/bash-function
```

10. (Tùy chọn) Để xóa runtime image khỏi máy tính, chạy lệnh `docker rmi`. Lệnh `docker build` đã lưu một bản copy của image ở local, và việc xóa Amazon ECR repository không xóa bản đó.

```bash
docker rmi ${REPO_URI}:v1
```

> **Lưu ý**
>
> Runtime, runtime version và runtime alias đã lên lịch xóa vẫn giữ tên của chúng và vẫn tính vào quota cho tới khi Lambda xóa vĩnh viễn. Để chạy lại hướng dẫn này trước thời điểm đó, hãy khôi phục các tài nguyên runtime hoặc dùng tên khác. Xem thêm [Restoring a runtime, runtime version, or runtime alias](03-06-09-cmr-delete.md) và [Customer-managed runtimes](../09%20-%20Lambda%20quotas/09-gettingstarted-limits.md) trong [Lambda quotas](../09%20-%20Lambda%20quotas/09-gettingstarted-limits.md).

## 9. Bước tiếp theo

**📘 Theo docs AWS**

Để tìm hiểu thêm, xem các chủ đề sau:

- Để rollout một bản cập nhật runtime bằng cách trỏ alias sang runtime version mới, xem [Tutorial: Creating and using a customer-managed runtime](03-06-10-cmr-tutorial.md).
- Để tìm hiểu cần đưa gì vào runtime image, xem [Building runtime images](03-06-01-00-cmr-building-images.md).
- Để tìm hiểu về mọi method mà runtime có thể gọi, xem [Using the Lambda runtime API](03-06-01-03-01-runtimes-api.md).

# Working with Lambda environment variables

> Nguồn: **AWS Lambda Developer Guide — Working with Lambda environment variables**
> <https://docs.aws.amazon.com/lambda/latest/dg/configuration-envvars.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

> **Phần đã lược:** ví dụ đặt log level ở mục 2 chỉ có bản Python và Node.js; bản dịch giữ bản Python. Ví dụ đọc biến môi trường ở mục 3 chỉ giữ bản Java.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Tạo biến môi trường Lambda](#1-tạo-biến-môi-trường-lambda)
2. [Tình huống ví dụ cho biến môi trường](#2-tình-huống-ví-dụ-cho-biến-môi-trường)
3. [Đọc biến môi trường Lambda](#3-đọc-biến-môi-trường-lambda)
4. [Các biến môi trường runtime định nghĩa sẵn](#4-các-biến-môi-trường-runtime-định-nghĩa-sẵn)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể dùng biến môi trường để điều chỉnh hành vi của function mà không cần cập nhật code. Biến môi trường là một cặp chuỗi được lưu trong cấu hình riêng theo version của function. Lambda runtime đưa các biến môi trường tới code của bạn, và đặt thêm các biến môi trường chứa thông tin về function và invocation request.

> **Lưu ý**
>
> Để tăng tính bảo mật, chúng tôi khuyến nghị dùng AWS Secrets Manager thay cho biến môi trường để lưu database credential và các thông tin nhạy cảm khác như API key hoặc authorization token. Xem thêm [Use Secrets Manager secrets in Lambda Event Functions](03-11-16-with-secrets-manager.md).

Biến môi trường không được đánh giá (evaluate) trước function invocation. Mọi giá trị bạn định nghĩa được coi là chuỗi nguyên văn và không được mở rộng. Hãy đánh giá biến trong code function của bạn.

## 1. Tạo biến môi trường Lambda

**📘 Theo docs AWS**

Bạn có thể cấu hình biến môi trường trong Lambda bằng Lambda console, AWS Command Line Interface (AWS CLI), AWS Serverless Application Model (AWS SAM), hoặc bằng một AWS SDK.

### 1.1 Console

Bạn định nghĩa biến môi trường trên version chưa publish của function. Khi bạn publish một version, các biến môi trường bị khóa cho version đó cùng với các [thiết lập cấu hình riêng theo version](03-07-15-configuration-versions.md) khác.

Bạn tạo biến môi trường cho function bằng cách định nghĩa một key và một value. Function dùng tên của key để lấy giá trị của biến môi trường.

**Để đặt biến môi trường trong Lambda console**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn một function.
3. Chọn tab **Configuration**, rồi chọn **Environment variables**.
4. Dưới **Environment variables**, chọn **Edit**.
5. Chọn **Add environment variable**.
6. Nhập một key và value.

   **Yêu cầu**

   - Key bắt đầu bằng chữ cái và có ít nhất hai ký tự.
   - Key chỉ chứa chữ cái, chữ số và dấu gạch dưới (`_`).
   - Key không phải là key [được Lambda dành riêng](#4-các-biến-môi-trường-runtime-định-nghĩa-sẵn).
   - Tổng kích thước của mọi biến môi trường không vượt quá 4 KB.

7. Chọn **Save**.

**Để tạo danh sách biến môi trường trong code editor của console**

Bạn có thể tạo danh sách biến môi trường trong Lambda code editor. Đây là cách nhanh để tra cứu biến môi trường trong lúc viết code.

1. Chọn tab **Code**.
2. Cuộn xuống mục **ENVIRONMENT VARIABLES** của code editor. Các biến môi trường hiện có được liệt kê ở đây:

   ![Mục Environment variables của code editor trong Lambda console.](https://docs.aws.amazon.com/lambda/latest/dg/images/env-var.png)

3. Để tạo biến môi trường mới, chọn dấu cộng (![Dấu cộng.](https://docs.aws.amazon.com/lambda/latest/dg/images/add-plus.png)):

   ![Thêm biến môi trường trong code editor của Lambda console.](https://docs.aws.amazon.com/lambda/latest/dg/images/create-env-var.png)

Biến môi trường vẫn được mã hóa khi liệt kê trong code editor của console. Nếu bạn đã bật encryption helper cho mã hóa in transit, các thiết lập đó không đổi. Xem thêm [Securing Lambda environment variables](03-07-08-01-configuration-envvars-encryption.md).

Danh sách biến môi trường là read-only và chỉ có trên Lambda console. File này không có trong file nén .zip khi bạn tải code function về, và bạn không thể thêm biến môi trường bằng cách upload file này.

### 1.2 AWS CLI

Ví dụ sau đặt hai biến môi trường trên function tên `my-function`.

```
aws lambda update-function-configuration \
  --function-name my-function \
  --environment "Variables={BUCKET=amzn-s3-demo-bucket,KEY=file.txt}"
```

Khi bạn áp dụng biến môi trường bằng lệnh `update-function-configuration`, toàn bộ nội dung của cấu trúc `Variables` bị thay thế. Để giữ các biến môi trường hiện có khi thêm biến mới, đưa mọi giá trị hiện có vào request.

Để lấy cấu hình hiện tại, dùng lệnh `get-function-configuration`.

```
aws lambda get-function-configuration \
  --function-name my-function
```

Bạn sẽ thấy output sau:

```
{
    "FunctionName": "my-function",
    "FunctionArn": "arn:aws:lambda:us-east-2:111122223333:function:my-function",
    "Runtime": "nodejs24.x",
    "Role": "arn:aws:iam::111122223333:role/lambda-role",
    "Environment": {
        "Variables": {
            "BUCKET": "amzn-s3-demo-bucket",
            "KEY": "file.txt"
        }
    },
    "RevisionId": "0894d3c1-2a3d-4d48-bf7f-abade99f3c15",
    ...
}
```

Bạn có thể truyền revision ID từ output của `get-function-configuration` làm tham số cho `update-function-configuration`. Việc này đảm bảo các giá trị không thay đổi giữa lúc bạn đọc cấu hình và lúc bạn cập nhật nó.

Để cấu hình encryption key của function, đặt tùy chọn `KMSKeyARN`.

```
aws lambda update-function-configuration \
  --function-name my-function \
  --kms-key-arn arn:aws:kms:us-east-2:111122223333:key/055efbb4-xmpl-4336-ba9c-538c7d31f599
```

### 1.3 AWS SAM

Bạn có thể dùng [AWS Serverless Application Model](https://docs.aws.amazon.com/serverless-application-model/latest/developerguide/serverless-getting-started.html) để cấu hình biến môi trường cho function. Cập nhật các thuộc tính [Environment](https://docs.aws.amazon.com/serverless-application-model/latest/developerguide/sam-resource-function.html#sam-function-environment) và [Variables](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/aws-properties-lambda-function-environment.html#cfn-lambda-function-environment-variables) trong file `template.yaml` rồi chạy [sam deploy](https://docs.aws.amazon.com/serverless-application-model/latest/developerguide/sam-cli-command-reference-sam-deploy.html).

**Ví dụ template.yaml**

```yaml
AWSTemplateFormatVersion: '2010-09-09'
Transform: AWS::Serverless-2016-10-31
Description: An AWS Serverless Application Model template describing your function.
Resources:
  my-function:
    Type: AWS::Serverless::Function
    Properties:
      CodeUri: .
      Description: ''
      MemorySize: 128
      Timeout: 120
      Handler: index.handler
      Runtime: nodejs24.x
      Architectures:
        - x86_64
      EphemeralStorage:
        Size: 10240
      Environment:
        Variables:
          BUCKET: amzn-s3-demo-bucket
          KEY: file.txt
      # Other function properties...
```

### 1.4 AWS SDK

Để quản lý biến môi trường bằng một AWS SDK, dùng các thao tác API sau.

- [UpdateFunctionConfiguration](https://docs.aws.amazon.com/lambda/latest/api/API_UpdateFunctionConfiguration.html)
- [GetFunctionConfiguration](https://docs.aws.amazon.com/lambda/latest/api/API_GetFunctionConfiguration.html)
- [CreateFunction](https://docs.aws.amazon.com/lambda/latest/api/API_CreateFunction.html)

Để tìm hiểu thêm, xem [tài liệu AWS SDK](https://aws.amazon.com/developer/tools/) cho ngôn ngữ lập trình bạn dùng.

## 2. Tình huống ví dụ cho biến môi trường

**📘 Theo docs AWS**

Bạn có thể dùng biến môi trường để tùy chỉnh hành vi của function trong môi trường test và môi trường production. Ví dụ, bạn có thể tạo hai function có cùng code nhưng cấu hình khác nhau. Một function kết nối tới database test, và function kia kết nối tới database production. Trong tình huống này, bạn dùng biến môi trường để truyền hostname và các chi tiết kết nối database khác cho function.

Ví dụ sau cho thấy cách định nghĩa database host và tên database dưới dạng biến môi trường.

![Biến môi trường trong Lambda console.](https://docs.aws.amazon.com/lambda/latest/dg/images/console-env.png)

Nếu bạn muốn môi trường test tạo ra nhiều thông tin debug hơn môi trường production, bạn có thể đặt một biến môi trường để cấu hình môi trường test dùng logging chi tiết hơn hoặc tracing chi tiết hơn.

Ví dụ, trong môi trường test, bạn có thể đặt một biến môi trường với key `LOG_LEVEL` và một value cho biết log level là debug hoặc trace. Trong code của Lambda function, bạn có thể dùng biến môi trường này để đặt log level.

Ví dụ code sau bằng Python minh họa cách làm. Ví dụ giả định biến môi trường của bạn có giá trị `DEBUG`.

**Ví dụ: Code Python đặt log level**

```python
import os
import logging

# Initialize the logger
logger = logging.getLogger()

# Get the log level from the environment variable and default to INFO if not set
log_level = os.environ.get('LOG_LEVEL', 'INFO')

# Set the log level
logger.setLevel(log_level)

def lambda_handler(event, context):
    # Produce some example log outputs
    logger.debug('This is a log with detailed debug information - shown only in test environment')
    logger.info('This is a log with standard information - shown in production and test environments')
```

## 3. Đọc biến môi trường Lambda

**📘 Theo docs AWS**

Để đọc biến môi trường trong code function, dùng phương thức chuẩn của ngôn ngữ lập trình của bạn. Với Java:

```java
String region = System.getenv("AWS_REGION");
```

Lambda lưu biến môi trường một cách an toàn bằng cách mã hóa chúng at rest. Bạn có thể [cấu hình Lambda dùng encryption key khác](03-07-08-01-configuration-envvars-encryption.md), mã hóa giá trị biến môi trường ở phía client, hoặc đặt biến môi trường trong một CloudFormation template với AWS Secrets Manager.

## 4. Các biến môi trường runtime định nghĩa sẵn

**📘 Theo docs AWS**

Các [runtime](03-05-00-lambda-runtimes.md) của Lambda đặt một số biến môi trường trong lúc khởi tạo. Hầu hết các biến môi trường này cho biết thông tin về function hoặc runtime. Key của các biến môi trường này là *dành riêng (reserved)* và không thể đặt trong cấu hình function của bạn.

**Các biến môi trường dành riêng**

- `_HANDLER` – Vị trí handler được cấu hình trên function.
- `_X_AMZN_TRACE_ID` – [X-Ray tracing header](03-10-04-services-xray.md). Biến môi trường này thay đổi ở mỗi invocation.
  - Biến môi trường này không được định nghĩa cho OS-only runtime (họ runtime `provided`). Bạn có thể đặt `_X_AMZN_TRACE_ID` cho custom runtime bằng response header `Lambda-Runtime-Trace-Id` từ [Next invocation](03-06-01-03-01-runtimes-api.md).
  - Với Java runtime phiên bản 17 trở lên, biến môi trường này không được dùng. Thay vào đó, Lambda lưu thông tin tracing trong system property `com.amazonaws.xray.traceHeader`.
- `AWS_DEFAULT_REGION` – AWS Region mặc định nơi Lambda function được thực thi.
- `AWS_REGION` – AWS Region nơi Lambda function được thực thi. Nếu được định nghĩa, giá trị này ghi đè `AWS_DEFAULT_REGION`.
  - Để biết thêm về việc dùng các biến môi trường AWS Region với AWS SDK, xem [AWS Region](https://docs.aws.amazon.com/sdkref/latest/guide/feature-region.html#feature-region-sdk-compat) trong *AWS SDKs and Tools Reference Guide*.
- `AWS_EXECUTION_ENV` – [Runtime identifier](03-05-00-lambda-runtimes.md), có tiền tố `AWS_Lambda_` (ví dụ `AWS_Lambda_java8`). Biến môi trường này không được định nghĩa cho OS-only runtime (họ runtime `provided`).
- `AWS_LAMBDA_FUNCTION_NAME` – Tên của function.
- `AWS_LAMBDA_FUNCTION_MEMORY_SIZE` – Lượng memory function dùng được, tính bằng MB.
- `AWS_LAMBDA_FUNCTION_VERSION` – Version của function đang được thực thi.
- `AWS_LAMBDA_INITIALIZATION_TYPE` – Kiểu khởi tạo của function, là `on-demand`, `provisioned-concurrency`, `snap-start` hoặc `lambda-managed-instances`. Để biết thêm, xem [Configuring provisioned concurrency](03-09-02-provisioned-concurrency.md), [Improving startup performance with Lambda SnapStart](03-13-00-snapstart.md) hoặc [Lambda Managed Instances](03-15-00-lambda-managed-instances.md).
- `AWS_LAMBDA_LOG_GROUP_NAME`, `AWS_LAMBDA_LOG_STREAM_NAME` – Tên của Amazon CloudWatch Logs group và stream của function. Các [biến môi trường](#4-các-biến-môi-trường-runtime-định-nghĩa-sẵn) `AWS_LAMBDA_LOG_GROUP_NAME` và `AWS_LAMBDA_LOG_STREAM_NAME` không có trong function Lambda SnapStart.
- `AWS_ACCESS_KEY`, `AWS_ACCESS_KEY_ID`, `AWS_SECRET_ACCESS_KEY`, `AWS_SESSION_TOKEN` – Các access key lấy từ [execution role](03-23-01-00-lambda-intro-execution-role.md) của function.
- `AWS_LAMBDA_RUNTIME_API` – ([Custom runtime](03-06-01-03-00-runtimes-custom.md)) Host và port của [runtime API](03-06-01-03-01-runtimes-api.md).
- `LAMBDA_TASK_ROOT` – Đường dẫn tới code Lambda function của bạn.
- `LAMBDA_RUNTIME_DIR` – Đường dẫn tới các thư viện runtime.
- `AWS_LAMBDA_MAX_CONCURRENCY` – (Chỉ Lambda Managed Instances) Số invocation đồng thời tối đa mà Lambda gửi tới một execution environment.
- `AWS_LAMBDA_METADATA_API` – Địa chỉ server của [metadata endpoint](03-07-18-configuration-metadata-endpoint.md) theo định dạng `{ipv4_address}:{port}` (ví dụ `169.254.100.1:9001`).
- `AWS_LAMBDA_METADATA_TOKEN` – Một authentication token duy nhất cho execution environment hiện tại, dùng để xác thực request tới [metadata endpoint](03-07-18-configuration-metadata-endpoint.md). Lambda tự động tạo token này lúc khởi tạo.

Các biến môi trường bổ sung sau không phải là dành riêng, và có thể mở rộng trong cấu hình function.

**Các biến môi trường không dành riêng**

- `LANG` – Locale của runtime (`en_US.UTF-8`).
- `PATH` – Đường dẫn thực thi (`/usr/local/bin:/usr/bin/:/bin:/opt/bin`).
- `LD_LIBRARY_PATH` – Đường dẫn thư viện hệ thống (`/var/lang/lib:/lib64:/usr/lib64:$LAMBDA_RUNTIME_DIR:$LAMBDA_RUNTIME_DIR/lib:$LAMBDA_TASK_ROOT:$LAMBDA_TASK_ROOT/lib:/opt/lib`).
- `NODE_PATH` – ([Node.js](https://docs.aws.amazon.com/lambda/latest/dg/lambda-nodejs.html)) Đường dẫn thư viện Node.js (`/opt/nodejs/node12/node_modules/:/opt/nodejs/node_modules:$LAMBDA_RUNTIME_DIR/node_modules`).
- `NODE_OPTIONS` – ([Node.js](https://docs.aws.amazon.com/lambda/latest/dg/lambda-nodejs.html)) Với Node.js runtime, bạn có thể dùng `NODE_OPTIONS` để bật lại các tính năng thử nghiệm mà Lambda tắt theo mặc định.
- `PYTHONPATH` – ([Python](https://docs.aws.amazon.com/lambda/latest/dg/lambda-python.html)) Đường dẫn thư viện Python (`$LAMBDA_RUNTIME_DIR`).
- `GEM_PATH` – ([Ruby](https://docs.aws.amazon.com/lambda/latest/dg/lambda-ruby.html)) Đường dẫn thư viện Ruby (`$LAMBDA_TASK_ROOT/vendor/bundle/ruby/3.3.0:/opt/ruby/gems/3.3.0`).
- `AWS_XRAY_CONTEXT_MISSING` – Với X-Ray tracing, Lambda đặt biến này thành `LOG_ERROR` để tránh X-Ray SDK ném runtime error.
- `AWS_XRAY_DAEMON_ADDRESS` – Với X-Ray tracing, địa chỉ IP và port của X-Ray daemon.
- `AWS_LAMBDA_DOTNET_PREJIT` – ([.NET](https://docs.aws.amazon.com/lambda/latest/dg/lambda-csharp.html)) Đặt biến này để bật hoặc tắt các tối ưu runtime riêng của .NET. Các giá trị gồm `always`, `never` và `provisioned-concurrency`. Xem thêm [Configuring provisioned concurrency for an Event Function](03-09-02-provisioned-concurrency.md).
- `TZ` – Múi giờ của môi trường (`:UTC`). Execution environment dùng NTP để đồng bộ đồng hồ hệ thống.

Các giá trị mẫu ở trên phản ánh các runtime mới nhất. Sự có mặt của từng biến hoặc giá trị của chúng có thể khác ở các runtime cũ hơn.

**💡 Giải thích thêm**

Các điểm riêng cho Java trên trang này: từ Java 17, đọc trace ID bằng system property `com.amazonaws.xray.traceHeader`, không phải bằng biến `_X_AMZN_TRACE_ID`. Nếu function bật SnapStart, đừng dựa vào hai biến tên log group và log stream.

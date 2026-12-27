# Enabling tenant isolation for Lambda Event Functions

> Nguồn: **AWS Lambda Developer Guide — Enabling tenant isolation for Lambda Event Functions**
> <https://docs.aws.amazon.com/lambda/latest/dg/tenant-isolation-configure.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Bật tenant isolation (console)](#1-bật-tenant-isolation-console)
2. [Bật tenant isolation (AWS CLI)](#2-bật-tenant-isolation-aws-cli)
3. [Bật tenant isolation (API)](#3-bật-tenant-isolation-api)
4. [Bật tenant isolation (CloudFormation)](#4-bật-tenant-isolation-cloudformation)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Để kích hoạt tenant isolation mode, hãy tạo một Lambda Event Function mới. Bạn không thể bật tenant isolation trên các Event Function đã có.

## 1. Bật tenant isolation (console)

**📘 Theo docs AWS**

**Để tạo một Lambda Event Function bằng console, làm theo:**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn **Create Event Function**.
3. Chọn **Author from scratch**.
4. Trong khung **Basic information**, ở **Function name**, nhập `image-analysis`.
5. Ở **Runtime**, chọn bất kỳ [Lambda runtime được hỗ trợ](03-05-00-lambda-runtimes.md) nào.
6. Dưới phần cấu hình bổ sung, ở **Tenant isolation mode**, chọn **Enable**.
7. Xem lại các cài đặt, và chọn **Create Event Function**.

## 2. Bật tenant isolation (AWS CLI)

**📘 Theo docs AWS**

**Tạo Event Function có tenant isolation**

Khi tạo một Event Function mới bằng CLI, thêm tùy chọn `--tenancy-config '{"TenantIsolationMode": "PER_TENANT"}'` vào request [create-function](https://docs.aws.amazon.com/cli/latest/reference/lambda/create-function.html). Ví dụ:

```bash
aws lambda create-function \
    --function-name image-analysis \
    --runtime nodejs24.x \
    --zip-file fileb://image-analysis-function.zip \
    --handler image-analysis-function.handler \
    --role arn:aws:iam:123456789012:role/execution-role \
    --tenancy-config '{"TenantIsolationMode": "PER_TENANT"}'
```

**💡 Giải thích thêm**

- ARN của role trong mẫu thiếu một dấu `:`. IAM ARN không có Region nên phải là hai dấu liền nhau: `arn:aws:iam::123456789012:role/execution-role`.
- Bản tương đương cho Java:

  ```bash
  aws lambda create-function \
      --function-name image-analysis \
      --runtime java25 \
      --zip-file fileb://target/image-analysis.jar \
      --handler example.TenantHandler \
      --role arn:aws:iam::123456789012:role/execution-role \
      --tenancy-config '{"TenantIsolationMode": "PER_TENANT"}'
  ```

## 3. Bật tenant isolation (API)

**📘 Theo docs AWS**

**Để bật tenant isolation bằng Lambda API, làm theo:**

1. Tạo một Event Function mới có bật tenant isolation bằng API action [CreateFunction](https://docs.aws.amazon.com/lambda/latest/api/API_CreateFunction.html) với tham số `TenancyConfig`.
2. Xác nhận tenant isolation đã được bật cho Event Function bằng action [GetFunctionConfiguration](https://docs.aws.amazon.com/lambda/latest/api/API_GetFunctionConfiguration.html). Nếu response cho thấy `TenantIsolationMode` là `PER_TENANT`, thì tenant isolation đã được bật cho Event Function:

```
"TenancyConfig": { 
        "TenantIsolationMode": "PER_TENANT"
     }
```

Invoke phiên bản function bằng action [Invoke](https://docs.aws.amazon.com/lambda/latest/api/API_Invoke.html). Để biết thêm thông tin, xem [Invoking Lambda Event Functions with tenant isolation](03-14-02-tenant-isolation-invoke.md).

## 4. Bật tenant isolation (CloudFormation)

**📘 Theo docs AWS**

Template CloudFormation sau tạo một Lambda Event Function mới có bật tenant isolation:

```
MyLambdaFunction:
    Type: AWS::Lambda::Function
    Properties:
      FunctionName: my-sample-python-lambda
      Runtime: python3.14
      Role: !GetAtt LambdaExecutionRole.Arn
      Handler: index.lambda_handler
      TenancyConfig:
        TenantIsolationMode: PER_TENANT
      Code:
        ZipFile: |
          import json

          def lambda_handler(event, context):
              return {
                  'statusCode': 200,
                  'body': json.dumps(f'Hello from Lambda! Tenant-ID: {context.tenant_id}')
              }
      Timeout: 10
      MemorySize: 128
```

**💡 Giải thích thêm**

- Phần quyết định là `TenancyConfig` với `TenantIsolationMode: PER_TENANT`; các dòng khác giống một function thường.
- Mẫu viết code Python ngay trong template bằng `ZipFile`. Java không dùng được cách này vì cần biên dịch: hãy upload file JAR lên S3 và thay khối `Code`:

  ```yaml
  Runtime: java25
  Handler: example.TenantHandler
  Code:
    S3Bucket: my-bucket
    S3Key: image-analysis.jar
  ```

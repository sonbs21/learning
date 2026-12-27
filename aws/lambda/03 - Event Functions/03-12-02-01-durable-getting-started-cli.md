# Deploy and invoke Lambda durable functions with the AWS CLI

> Nguồn: **AWS Lambda Developer Guide — Deploy and invoke Lambda durable functions with the AWS CLI**
> <https://docs.aws.amazon.com/lambda/latest/dg/durable-getting-started-cli.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Điều kiện cần](#1-điều-kiện-cần)
2. [Tạo execution role](#2-tạo-execution-role)
3. [Tạo durable function](#3-tạo-durable-function)
4. [Publish một phiên bản](#4-publish-một-phiên-bản)
5. [Invoke durable function](#5-invoke-durable-function)
6. [Quản lý các durable execution](#6-quản-lý-các-durable-execution)
7. [Cập nhật code của function](#7-cập-nhật-code-của-function)
8. [Xem log của function](#8-xem-log-của-function)
9. [Dọn dẹp resource](#9-dọn-dẹp-resource)
10. [Bước tiếp theo](#10-bước-tiếp-theo)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Dùng AWS CLI để tạo và deploy Lambda durable functions bằng các lệnh mệnh lệnh (imperative). Cách này cho bạn kiểm soát trực tiếp từng bước của quá trình deploy.

## 1. Điều kiện cần

**📘 Theo docs AWS**

- Cài đặt và cấu hình AWS CLI. Để xem hướng dẫn, xem [Installing the AWS CLI](https://docs.aws.amazon.com/cli/latest/userguide/getting-started-install.html).
- Tạo một deployment package chứa code function và durable execution SDK.
- Tạo một IAM execution role có quyền checkpoint.

## 2. Tạo execution role

**📘 Theo docs AWS**

Tạo một IAM role có quyền cho việc thực thi Lambda cơ bản và các thao tác checkpoint.

**Để tạo execution role, làm theo:**

1. Tạo một tài liệu trust policy cho phép Lambda assume role. Lưu thành `trust-policy.json`:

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

2. Tạo role:

```bash
aws iam create-role \
  --role-name durable-function-role \
  --assume-role-policy-document file://trust-policy.json
```

3. Gắn durable execution policy cho các thao tác checkpoint và thực thi cơ bản:

```bash
aws iam attach-role-policy \
  --role-name durable-function-role \
  --policy-arn arn:aws:iam::aws:policy/service-role/AWSLambdaBasicDurableExecutionRolePolicy
```

Managed policy `AWSLambdaBasicDurableExecutionRolePolicy` gồm các quyền cần thiết cho thao tác checkpoint (`lambda:CheckpointDurableExecution` và `lambda:GetDurableExecutionState`) và thực thi Lambda cơ bản.

## 3. Tạo durable function

**📘 Theo docs AWS**

Tạo durable function của bạn với tham số `--durable-config`.

**Để tạo một durable function, làm theo:**

1. Đóng gói code function cùng dependency vào một file .zip:

```bash
zip -r function.zip index.mjs node_modules/
```

> **Lưu ý**
>
> Với durable functions viết bằng Java, bạn cần biên dịch code function và dependency vào một file .zip hoặc Java Archive (JAR) duy nhất. Để biết thêm thông tin, xem [Deploy Java Lambda functions with .zip or JAR file archives](03-04-05-02-java-package.md).

2. Tạo function với durable execution được bật:

```bash
aws lambda create-function \
  --function-name myDurableFunction \
  --runtime nodejs22.x \
  --role arn:aws:iam::123456789012:role/durable-function-role \
  --handler index.handler \
  --zip-file fileb://function.zip \
  --durable-config '{"ExecutionTimeout": 3600, "RetentionPeriodInDays": 7}'
```

> **Lưu ý**
>
> Bạn chỉ có thể bật durable execution khi tạo function. Bạn không thể bật nó trên function đã có.

**💡 Giải thích thêm**

Với Java, ba tùy chọn khác đi. Ví dụ với class `example.OrderProcessor` ở [trang trước](03-12-02-00-durable-getting-started.md), sau khi build một JAR chứa cả dependency:

```bash
aws lambda create-function \
  --function-name myDurableFunction \
  --runtime java21 \
  --role arn:aws:iam::123456789012:role/durable-function-role \
  --handler example.OrderProcessor \
  --zip-file fileb://target/order-processor.jar \
  --durable-config '{"ExecutionTimeout": 3600, "RetentionPeriodInDays": 7}'
```

Tên file JAR ở trên chỉ là ví dụ. Theo trang [Supported runtimes for durable functions](03-12-08-01-durable-supported-runtimes.md), các runtime Java dùng được là `java17`, `java21` và `java25`.

## 4. Publish một phiên bản

**📘 Theo docs AWS**

Mặc dù durable functions có thể được invoke bằng version qualifier `$LATEST`, bạn phải luôn dùng một qualified ARN trỏ tới một phiên bản ổn định để đảm bảo code của bạn thực thi tất định.

```bash
aws lambda publish-version \
  --function-name myDurableFunction \
  --description "Initial version"
```

Lệnh trả về ARN của phiên bản. Hãy để ý số phiên bản (ví dụ, `:1`) ở cuối ARN.

Tùy chọn, tạo một alias trỏ tới phiên bản đó:

```bash
aws lambda create-alias \
  --function-name myDurableFunction \
  --name prod \
  --function-version 1
```

## 5. Invoke durable function

**📘 Theo docs AWS**

Invoke durable function của bạn bằng qualified ARN (phiên bản hoặc alias).

> **Lưu ý**
>
> **Invocation idempotent:** Để tránh các execution trùng lặp khi retry những invocation thất bại, bạn có thể cung cấp một execution name để đảm bảo ngữ nghĩa thực thi nhiều nhất một lần (at-most-once). Xem [Idempotency](03-12-09-03-durable-execution-idempotency.md) để biết chi tiết.

**Invocation đồng bộ**

Với các execution hoàn thành trong 30 phút, hãy dùng invocation đồng bộ:

```bash
aws lambda invoke \
  --function-name myDurableFunction:1 \
  --payload '{"orderId": "order-12345"}' \
  --cli-binary-format raw-in-base64-out \
  response.json
```

Hoặc dùng alias:

```bash
aws lambda invoke \
  --function-name myDurableFunction:prod \
  --payload '{"orderId": "order-12345"}' \
  --cli-binary-format raw-in-base64-out \
  response.json
```

**Invocation bất đồng bộ**

Với các execution chạy lâu, hãy dùng invocation bất đồng bộ:

```bash
aws lambda invoke \
  --function-name myDurableFunction:prod \
  --invocation-type Event \
  --payload '{"orderId": "order-12345"}' \
  --cli-binary-format raw-in-base64-out \
  response.json
```

Với invocation bất đồng bộ, Lambda trả về ngay. Function tiếp tục thực thi ở nền.

> **Lưu ý**
>
> Bạn có thể dùng `$LATEST` để làm prototype và test trong console. Với workload production, hãy dùng một phiên bản đã publish hoặc alias.

## 6. Quản lý các durable execution

**📘 Theo docs AWS**

Dùng các lệnh sau để quản lý và giám sát các execution của durable function.

**Liệt kê execution**

Liệt kê mọi execution của một durable function:

```bash
aws lambda list-durable-executions-by-function \
  --function-name myDurableFunction
```

**Lấy chi tiết execution**

Lấy chi tiết về một execution cụ thể:

```bash
aws lambda get-durable-execution \
  --durable-execution-arn arn:aws:lambda:us-east-1:123456789012:function:myDurableFunction:my-function-version/durable-execution/my-execution-name/my-execution-id
```

**Lấy lịch sử execution**

Xem lịch sử checkpoint của một execution:

```bash
aws lambda get-durable-execution-history \
  --durable-execution-arn arn:aws:lambda:us-east-1:123456789012:function:myDurableFunction:my-function-version/durable-execution/my-execution-name/my-execution-id
```

**Stop một execution**

Stop một durable execution đang chạy:

```bash
aws lambda stop-durable-execution \
  --durable-execution-arn arn:aws:lambda:us-east-1:123456789012:function:myDurableFunction:my-function-version/durable-execution/my-execution-name/my-execution-id
```

**Pause một execution**

Pause một durable execution đang chạy để Lambda ngừng invoke function của bạn. Trong ví dụ sau, hãy thay execution ARN và lý do bằng giá trị của bạn:

```bash
aws lambda pause-durable-execution \
  --durable-execution-arn arn:aws:lambda:us-east-1:123456789012:function:myDurableFunction:my-function-version/durable-execution/my-execution-name/my-execution-id \
  --reason "Investigating downstream errors"
```

Lệnh này dùng các tùy chọn sau:

- `--durable-execution-arn` – ARN của durable execution cần pause.
- `--reason` – (Không bắt buộc) Mô tả vì sao bạn pause execution.

**Resume một execution**

Resume một durable execution đang bị pause từ checkpoint cuối cùng của nó. Trong ví dụ sau, hãy thay execution ARN bằng giá trị của bạn:

```bash
aws lambda resume-durable-execution \
  --durable-execution-arn arn:aws:lambda:us-east-1:123456789012:function:myDurableFunction:my-function-version/durable-execution/my-execution-name/my-execution-id
```

Lệnh này dùng tùy chọn sau:

- `--durable-execution-arn` – ARN của durable execution đang bị pause cần resume.

Để biết thêm về việc pause và resume execution, xem [Pausing and resuming durable executions](03-12-10-02-durable-pause-resume.md).

Để xóa một durable execution đã đạt trạng thái kết thúc, cùng với dữ liệu của nó, hãy chạy lệnh sau:

```bash
aws lambda delete-durable-execution \
  --durable-execution-arn arn:aws:lambda:us-east-1:123456789012:function:myDurableFunction:my-function-version/durable-execution/my-execution-name/my-execution-id
```

## 7. Cập nhật code của function

**📘 Theo docs AWS**

Cập nhật code của durable function và publish một phiên bản mới:

**Để cập nhật và publish một phiên bản mới, làm theo:**

1. Cập nhật code của function:

```bash
aws lambda update-function-code \
  --function-name myDurableFunction \
  --zip-file fileb://function.zip
```

2. Chờ việc cập nhật hoàn tất:

```bash
aws lambda wait function-updated \
  --function-name myDurableFunction
```

3. Publish một phiên bản mới:

```bash
aws lambda publish-version \
  --function-name myDurableFunction \
  --description "Updated order processing logic"
```

4. Cập nhật alias để trỏ tới phiên bản mới:

```bash
aws lambda update-alias \
  --function-name myDurableFunction \
  --name prod \
  --function-version 2
```

> **Quan trọng**
>
> Các execution đang chạy tiếp tục dùng phiên bản mà chúng đã bắt đầu. Các invocation mới dùng phiên bản mà alias vừa được cập nhật.

## 8. Xem log của function

**📘 Theo docs AWS**

Xem log của durable function trong CloudWatch Logs:

```bash
aws logs tail /aws/lambda/myDurableFunction --follow
```

Lọc log của một execution cụ thể:

```bash
aws logs filter-log-events \
  --log-group-name /aws/lambda/myDurableFunction \
  --filter-pattern "exec-abc123"
```

## 9. Dọn dẹp resource

**📘 Theo docs AWS**

Xóa durable function và các resource liên quan:

```bash
# Delete the function
aws lambda delete-function --function-name myDurableFunction

# Delete the IAM role policies
aws iam detach-role-policy \
  --role-name durable-function-role \
  --policy-arn arn:aws:iam::aws:policy/service-role/AWSLambdaBasicExecutionRole

aws iam detach-role-policy \
  --role-name durable-function-role \
  --policy-arn arn:aws:iam::aws:policy/service-role/AWSLambdaBasicDurableExecutionRolePolicy

# Delete the role
aws iam delete-role --role-name durable-function-role
```

**💡 Giải thích thêm**

Đoạn trên gỡ hai policy, nhưng ở mục 2 bạn chỉ gắn một (`AWSLambdaBasicDurableExecutionRolePolicy`). Lệnh gỡ `AWSLambdaBasicExecutionRole` vì vậy sẽ báo lỗi do policy đó chưa từng được gắn; bỏ qua lệnh này là được.

## 10. Bước tiếp theo

**📘 Theo docs AWS**

Sau khi deploy durable function bằng AWS CLI:

- Giám sát execution bằng các lệnh `list-durable-executions-by-function` và `get-durable-execution`
- Xem các thao tác checkpoint trong data event của AWS CloudTrail
- Đặt CloudWatch alarm cho các execution thất bại hoặc chạy lâu
- Tự động hóa việc deploy bằng shell script hoặc CI/CD pipeline

Để biết thêm về các lệnh AWS CLI cho Lambda, xem [AWS CLI Command Reference](https://docs.aws.amazon.com/cli/latest/reference/lambda/index.html).

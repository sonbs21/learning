# Encrypting AWS Lambda durable execution data

> Nguồn: **AWS Lambda Developer Guide — Encrypting AWS Lambda durable execution data**
> <https://docs.aws.amazon.com/lambda/latest/dg/durable-encryption.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Cách mã hóa hoạt động](#1-cách-mã-hóa-hoạt-động)
2. [Những gì được mã hóa](#2-những-gì-được-mã-hóa)
3. [Thiết lập mã hóa bằng customer managed key](#3-thiết-lập-mã-hóa-bằng-customer-managed-key)
   - [3.1. Tạo customer managed key](#31-tạo-customer-managed-key)
   - [3.2. Quyền](#32-quyền)
   - [3.3. Cấu hình customer managed key trên durable function](#33-cấu-hình-customer-managed-key-trên-durable-function)
4. [Đọc dữ liệu durable execution](#4-đọc-dữ-liệu-durable-execution)
5. [Chained invoke](#5-chained-invoke)
6. [Cache data key](#6-cache-data-key)
7. [Khi customer managed key không khả dụng](#7-khi-customer-managed-key-không-khả-dụng)
8. [Giám sát KMS key cho durable functions](#8-giám-sát-kms-key-cho-durable-functions)
9. [Các chủ đề mã hóa liên quan](#9-các-chủ-đề-mã-hóa-liên-quan)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Với [AWS Lambda durable functions](03-12-00-durable-functions.md), bạn có thể xây dựng các ứng dụng nhiều bước, chống chịu lỗi, chạy được tới một năm, dùng checkpoint để phục hồi mỗi execution sau lỗi bằng cách replay phần việc đã hoàn thành.

Lambda luôn mã hóa dữ liệu durable execution khi lưu trữ. Ngoài ra, bạn có thể cấu hình AWS KMS customer managed key của riêng mình trên function để kiểm soát việc xoay vòng key, theo dõi kiểm toán hoặc đáp ứng tuân thủ. Với customer managed key, chỉ những principal mà bạn cho phép mới đọc được dữ liệu execution.

## 1. Cách mã hóa hoạt động

**📘 Theo docs AWS**

Một Lambda durable execution dùng cùng một KMS key mà nó đã bắt đầu trong suốt vòng đời của nó. Việc thay đổi hoặc gỡ key trên function chỉ ảnh hưởng tới các execution bắt đầu sau thay đổi đó. Xem [Khi customer managed key không khả dụng](#7-khi-customer-managed-key-không-khả-dụng) để biết một durable execution hoạt động ra sao khi key của nó không khả dụng.

Customer managed key phát sinh phí AWS KMS tiêu chuẩn. Để biết chi tiết giá, xem [AWS Key Management Service pricing](https://aws.amazon.com/kms/pricing/).

## 2. Những gì được mã hóa

**📘 Theo docs AWS**

Khi bạn cấu hình customer managed key trên một durable function, Lambda dùng key đó để mã hóa các dữ liệu durable execution sau khi lưu trữ:

- Input payload mà bạn truyền trong mỗi request `Invoke`.
- Dữ liệu checkpoint được API `CheckpointDurableExecution` lưu lại, gồm kết quả step, lỗi step và đầu vào của chained invoke.
- Kết quả và lỗi của execution.
- Kết quả và lỗi của callback mà bạn gửi qua `SendDurableExecutionCallbackSuccess` và `SendDurableExecutionCallbackFailure`.

**Key ở mức function và key của durable execution độc lập với nhau**

`KMSKeyArn` ở mức function, thứ mã hóa [biến môi trường](03-07-08-01-configuration-envvars-encryption.md), [deployment package .zip](03-07-01-01-encrypt-zip-package.md) và snapshot [SnapStart](03-13-05-snapstart-security.md), tách biệt với `KMSKeyArn` trong `DurableConfig`, thứ mã hóa dữ liệu durable execution. Đặt cái này không đặt cái kia. Bạn có thể dùng cùng một KMS key cho cả hai, hoặc dùng các KMS key khác nhau.

## 3. Thiết lập mã hóa bằng customer managed key

**📘 Theo docs AWS**

Thiết lập mã hóa bằng customer managed key cho một durable function là một quy trình ba bước. Hãy hoàn thành các bước sau theo thứ tự.

### 3.1. Tạo customer managed key

**📘 Theo docs AWS**

Durable functions hỗ trợ các KMS key mã hóa đối xứng nằm cùng AWS Region với function. Không hỗ trợ key khác Region. Để tạo một customer managed key đối xứng, làm theo các bước [tạo KMS key mã hóa đối xứng](https://docs.aws.amazon.com/kms/latest/developerguide/create-keys.html#create-symmetric-cmk) trong *AWS Key Management Service Developer Guide*.

### 3.2. Quyền

**📘 Theo docs AWS**

Bạn cấp quyền AWS KMS thông qua key policy của KMS key.

Việc cấu hình customer managed key cần quyền AWS KMS trên principal tạo hoặc cập nhật function. Việc invoke một durable function không cần quyền AWS KMS ở phía bên gọi; Lambda thực hiện mã hóa bằng service principal của nó.

#### Key policy

[Key policy](https://docs.aws.amazon.com/kms/latest/developerguide/key-policies.html) kiểm soát quyền truy cập vào customer managed key. Mỗi customer managed key phải có đúng một key policy. Trong key policy, `Resource: "*"` chỉ tham chiếu tới KMS key mà policy được gắn vào, không phải mọi KMS key trong account của bạn.

Key policy của một durable function chỉ cấp cho mỗi principal những AWS KMS action mà nó cần, được giới hạn theo service và function ARN. Các phần sau mô tả các statement, điều kiện và một ví dụ hoàn chỉnh.

**Các policy statement bắt buộc**

Policy cấp các khả năng sau:

- **Enable IAM user Permissions**. Cấp cho account root quyền truy cập vô điều kiện để quản lý key. Statement này không dùng điều kiện nào, vì giới hạn nó sẽ khiến bạn không thể xoay vòng, cập nhật hoặc xóa key.
- **Allow Lambda to use this key for durable functions**. Cấp cho Lambda service principal quyền `kms:GenerateDataKey` và `kms:Decrypt`.
- **Allow the function execution role to decrypt durable execution data**. Cấp cho execution role quyền `kms:Decrypt` để đọc trạng thái và đưa execution tiến lên.
- **Allow the function author to describe this key**. Cấp `kms:DescribeKey` để Lambda có thể xác thực rằng key là đối xứng và đang được bật trong lúc `CreateFunction` hoặc `UpdateFunctionConfiguration`.
- **Allow the function author to validate this key for a specific function**. Cấp `kms:GenerateDataKey` và `kms:Decrypt` để Lambda có thể xác thực quyền và khả năng truy cập key với encryption context của function trong lúc `CreateFunction` hoặc `UpdateFunctionConfiguration`. Việc này xác nhận key policy chấp nhận lời gọi cho đúng function này trước khi function được tạo hoặc cập nhật.
- **Allow durable execution operators**. Cấp cho người vận hành quyền `kms:Decrypt` cho các lời gọi tới `GetDurableExecution`, `GetDurableExecutionHistory` với `IncludeExecutionData=true`, `GetDurableExecutionState`, `StopDurableExecution`, `PauseDurableExecution`, `ResumeDurableExecution` và các API callback. `DeleteDurableExecution`, `StopDurableExecutionsByFunction`, `ListDurableExecutionJobs`, `GetDurableExecutionJob` và `CancelDurableExecutionJob` không dùng key, nên không cần statement trong key policy. Các lời gọi `StopDurableExecution` mà một job `StopDurableExecutionsByFunction` thực hiện cũng không dùng key.

Best practice là dùng các principal riêng cho execution role, người viết function và người vận hành durable execution, để mỗi danh tính chỉ có những khả năng mà nó cần.

**Các điều kiện policy được khuyến nghị**

Policy dùng các điều kiện sau để thu hẹp quyền truy cập:

- [kms:ViaService](https://docs.aws.amazon.com/kms/latest/developerguide/policy-conditions.html#conditions-kms-via-service) giới hạn việc dùng key vào các request đi qua Lambda. Áp dụng điều kiện này cho các statement của execution role, người viết function và người vận hành sẽ ngăn họ dùng key trực tiếp qua AWS KMS.
- [aws:SourceArn](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_condition-keys.html#condition-keys-sourcearn) và [aws:SourceAccount](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_condition-keys.html#condition-keys-sourceaccount) bảo vệ khỏi [vấn đề confused deputy giữa các service](https://docs.aws.amazon.com/IAM/latest/UserGuide/confused-deputy.html). Lambda chuyển tiếp các giá trị này khi gọi AWS KMS bằng credential của chính service. Điều kiện này chỉ áp dụng cho statement của Lambda service principal. Các statement của execution role, người viết function và người vận hành gọi AWS KMS bằng credential forward access session của bên gọi, vốn không mang các header này.
- [kms:EncryptionContext:aws:lambda:FunctionArn](https://docs.aws.amazon.com/kms/latest/developerguide/policy-conditions.html#conditions-kms-encryption-context) giới hạn key vào một function cụ thể. Lambda thêm giá trị này vào encryption context trong mọi lời gọi AWS KMS cho dữ liệu durable execution.

Ví dụ sau kết hợp các statement và điều kiện ở trên.

**Ví dụ: key policy cho durable functions**

```json
{
    "Version": "2012-10-17",
    "Statement": [
        {
            "Sid": "Enable IAM User Permissions",
            "Effect": "Allow",
            "Principal": { "AWS": "arn:aws:iam::111122223333:root" },
            "Action": "kms:*",
            "Resource": "*"
        },
        {
            "Sid": "Allow Lambda to use this key for durable functions",
            "Effect": "Allow",
            "Principal": { "Service": "lambda.amazonaws.com" },
            "Action": [ "kms:GenerateDataKey", "kms:Decrypt" ],
            "Resource": "*",
            "Condition": {
                "StringEquals": {
                    "aws:SourceAccount": "111122223333",
                    "aws:SourceArn": "arn:aws:lambda:us-east-1:111122223333:function:myDurableFunction",
                    "kms:EncryptionContext:aws:lambda:FunctionArn": "arn:aws:lambda:us-east-1:111122223333:function:myDurableFunction"
                }
            }
        },
        {
            "Sid": "Allow the function execution role to decrypt durable execution data",
            "Effect": "Allow",
            "Principal": { "AWS": "arn:aws:iam::111122223333:role/myDurableFunctionRole" },
            "Action": "kms:Decrypt",
            "Resource": "*",
            "Condition": {
                "StringEquals": {
                    "kms:ViaService": "lambda.us-east-1.amazonaws.com",
                    "kms:EncryptionContext:aws:lambda:FunctionArn": "arn:aws:lambda:us-east-1:111122223333:function:myDurableFunction"
                }
            }
        },
        {
            "Sid": "Allow the function author to describe this key",
            "Effect": "Allow",
            "Principal": { "AWS": "arn:aws:iam::111122223333:role/FunctionAuthor" },
            "Action": "kms:DescribeKey",
            "Resource": "*",
            "Condition": {
                "StringEquals": {
                    "kms:ViaService": "lambda.us-east-1.amazonaws.com"
                }
            }
        },
        {
            "Sid": "Allow the function author to validate this key for a specific function",
            "Effect": "Allow",
            "Principal": { "AWS": "arn:aws:iam::111122223333:role/FunctionAuthor" },
            "Action": [ "kms:GenerateDataKey", "kms:Decrypt" ],
            "Resource": "*",
            "Condition": {
                "StringEquals": {
                    "kms:ViaService": "lambda.us-east-1.amazonaws.com",
                    "kms:EncryptionContext:aws:lambda:FunctionArn": "arn:aws:lambda:us-east-1:111122223333:function:myDurableFunction"
                }
            }
        },
        {
            "Sid": "Allow durable execution operators",
            "Effect": "Allow",
            "Principal": { "AWS": "arn:aws:iam::111122223333:role/DurableExecutionOperator" },
            "Action": "kms:Decrypt",
            "Resource": "*",
            "Condition": {
                "StringEquals": {
                    "kms:ViaService": "lambda.us-east-1.amazonaws.com",
                    "kms:EncryptionContext:aws:lambda:FunctionArn": "arn:aws:lambda:us-east-1:111122223333:function:myDurableFunction"
                }
            }
        }
    ]
}
```

Để biết thêm về AWS KMS key policy, xem [How to change a key policy](https://docs.aws.amazon.com/kms/latest/developerguide/key-policy-modifying.html#key-policy-modifying-how-to) trong *AWS Key Management Service Developer Guide*.

**💡 Giải thích thêm**

| Principal | Action | Để làm gì |
| --- | --- | --- |
| Account root | `kms:*` | Quản lý key |
| `lambda.amazonaws.com` | `GenerateDataKey`, `Decrypt` | Mã hóa và giải mã dữ liệu execution |
| Execution role | `Decrypt` | Đọc trạng thái khi chạy |
| Người viết function | `DescribeKey`, `GenerateDataKey`, `Decrypt` | Kiểm tra key lúc tạo/cập nhật function |
| Người vận hành | `Decrypt` | Đọc, stop, pause, resume execution và gửi callback |

### 3.3. Cấu hình customer managed key trên durable function

**📘 Theo docs AWS**

Bạn cấu hình customer managed key cho dữ liệu durable execution thông qua field `KMSKeyArn` của đối tượng `DurableConfig`. Đặt nó khi bạn tạo function bằng [CreateFunction](https://docs.aws.amazon.com/lambda/latest/api/API_CreateFunction.html); cập nhật nó trên một durable function đã có bằng [UpdateFunctionConfiguration](https://docs.aws.amazon.com/lambda/latest/api/API_UpdateFunctionConfiguration.html).

**Lambda console**

**Để cấu hình customer managed key trên một durable function đã có, làm theo:**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn một durable function.
3. Chọn **Configuration**, rồi chọn **Durable execution** trên thanh điều hướng bên trái.
4. Chọn **Edit**.
5. Ở **Encryption**, chọn **Use a customer managed key**, rồi chọn một KMS key trong danh sách.
6. Chọn **Save**.

**AWS CLI**

**Để cấu hình customer managed key khi tạo function**

Trong ví dụ [create-function](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/create-function.html) sau, tùy chọn `--durable-config` chỉ định ARN của customer managed key cùng với execution timeout và retention period của durable execution.

```
aws lambda create-function \
  --function-name myDurableFunction \
  --runtime nodejs24.x \
  --handler index.handler \
  --role arn:aws:iam::111122223333:role/myDurableFunctionRole \
  --zip-file fileb://function.zip \
  --durable-config '{"KMSKeyArn":"arn:aws:kms:us-east-1:111122223333:key/key-id","ExecutionTimeout":3600,"RetentionPeriodInDays":30}'
```

**Để cấu hình customer managed key trên một durable function đã có**

Dùng lệnh [update-function-configuration](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/update-function-configuration.html). Hãy đưa vào mọi field `DurableConfig` mà bạn muốn giữ, vì `--durable-config` thay thế toàn bộ đối tượng.

```
aws lambda update-function-configuration \
  --function-name myDurableFunction \
  --durable-config '{"KMSKeyArn":"arn:aws:kms:us-east-1:111122223333:key/key-id","ExecutionTimeout":3600,"RetentionPeriodInDays":30}'
```

**Để gỡ customer managed key khỏi một durable function**

Bỏ `KMSKeyArn` khỏi `--durable-config`. Các execution hiện có tiếp tục dùng customer managed key mà chúng đã bắt đầu. Các execution mới dùng cách mã hóa mặc định.

```
aws lambda update-function-configuration \
  --function-name myDurableFunction \
  --durable-config '{"ExecutionTimeout":3600,"RetentionPeriodInDays":30}'
```

**AWS CloudFormation**

Trong một resource `AWS::Lambda::Function`, đặt property `KMSKeyArn` của `DurableConfig`:

```yaml
Resources:
  MyDurableFunction:
    Type: AWS::Lambda::Function
    Properties:
      FunctionName: myDurableFunction
      Runtime: nodejs24.x
      Handler: index.handler
      Role: !GetAtt MyDurableFunctionRole.Arn
      Code:
        ZipFile: |
          // Your durable function code
      DurableConfig:
        KMSKeyArn: "arn:aws:kms:us-east-1:111122223333:key/key-id"
        ExecutionTimeout: 3600
        RetentionPeriodInDays: 30
```

> **Quan trọng**
>
> Mỗi durable execution dùng customer managed key được cấu hình trên function tại thời điểm nó bắt đầu. Việc thay đổi hoặc gỡ key chỉ ảnh hưởng tới các execution bắt đầu sau thay đổi; các execution đang chạy tiếp tục dùng key mà chúng đã bắt đầu cho tới khi hoàn thành hoặc thất bại.

## 4. Đọc dữ liệu durable execution

**📘 Theo docs AWS**

Hai API đọc trả về dữ liệu durable execution:

- `GetDurableExecution` trả về trạng thái hiện tại của một execution, gồm input payload, dữ liệu checkpoint mới nhất và thông tin kết quả hoặc lỗi.
- `GetDurableExecutionHistory` trả về danh sách có thứ tự các event mà execution đã phát ra, cho thấy đầu vào và kết quả của checkpoint, đầu vào và kết quả của chained invoke, và kết quả cuối cùng.

Cả hai API nhận tham số request `IncludeExecutionData`. Khi `IncludeExecutionData` là `true`, Lambda dùng credential của bên gọi để gọi `kms:Decrypt` trên customer managed key. Sau đó Lambda trả về dữ liệu execution đã giải mã trong response. Danh tính của bên gọi phải có `kms:Decrypt` trên customer managed key.

Khi `IncludeExecutionData` là `false`, Lambda không gọi AWS KMS hay giải mã dữ liệu execution, và response đặt `ExecutionDataIncluded` là `false`. Response vẫn gồm `DurableConfig`, trong đó lặp lại ARN của customer managed key mà execution đã dùng. `IncludeExecutionData` mặc định là `false`, nên các bên gọi chỉ cần metadata không cần quyền AWS KMS.

**Ví dụ: response của `GetDurableExecution` với `IncludeExecutionData=false`**

```json
{
    "DurableExecutionArn": "arn:aws:lambda:us-east-1:111122223333:function:myDurableFunction:execution:exec-abc123",
    "DurableExecutionName": "exec-abc123",
    "FunctionArn": "arn:aws:lambda:us-east-1:111122223333:function:myDurableFunction",
    "StartTimestamp": 1733256000,
    "Status": "RUNNING",
    "ExecutionDataIncluded": false,
    "DurableConfig": {
        "ExecutionTimeout": 3600,
        "KMSKeyArn": "arn:aws:kms:us-east-1:111122223333:key/key-id",
        "RetentionPeriodInDays": 30
    }
}
```

**💡 Giải thích thêm**

- **Docs AWS mâu thuẫn về giá trị mặc định.** Trang này nói `IncludeExecutionData` mặc định là `false`, còn [API reference của GetDurableExecution](https://docs.aws.amazon.com/lambda/latest/api/API_GetDurableExecution.html) và trang [Pausing and resuming durable executions](03-12-10-02-durable-pause-resume.md) ghi mặc định là `true`. Hãy luôn truyền giá trị này tường minh.
- ARN trong JSON mẫu (`...:myDurableFunction:execution:exec-abc123`) khác dạng ARN mà trang [Security and permissions](03-12-06-durable-security.md) mô tả (`...:qualifier/durable-execution/execution-name/execution-id`). Khi viết policy, theo dạng ở trang Security.

## 5. Chained invoke

**📘 Theo docs AWS**

Khi một durable function dùng chained invoke để gọi một durable function khác, Lambda coi child execution là một durable execution độc lập: nó có execution ID riêng, luồng checkpoint riêng và customer managed key riêng. Cấu hình customer managed key của function cha không ảnh hưởng tới dữ liệu của function con, và ngược lại.

**Quyền**

Lambda service principal phải có `kms:GenerateDataKey` và `kms:Decrypt` trên customer managed key của function con. Nếu function cha và function con dùng các customer managed key khác nhau, bạn cấp quyền cho service principal trên từng key riêng. Execution role của function cha không cần quyền trên customer managed key của function con.

**Xác định key nào đã mã hóa execution nào**

Cả `GetDurableExecution` và `ListDurableExecutionsByFunction` đều trả về ARN của customer managed key đã mã hóa từng execution. Dùng các API này để xác nhận key nào có hiệu lực khi một execution cha hoặc con bắt đầu.

## 6. Cache data key

**📘 Theo docs AWS**

Để giảm số lời gọi AWS KMS và tăng tính sẵn sàng khi service bị gián đoạn, Lambda cache một data key được sinh từ customer managed key của bạn trong tối đa 15 phút. Khi cache còn hiệu lực, Lambda dùng lại cùng data key đó cho các thao tác trong một execution và cho các execution bắt đầu trong khoảng cache.

**Chi phí**

Chi phí AWS KMS cho mỗi execution luôn thấp vì Lambda gọi `GenerateDataKey` nhiều nhất một lần mỗi khoảng cache, không phải một lần mỗi checkpoint. Ở tốc độ request cao, chi phí mỗi execution còn giảm thêm vì nhiều execution dùng chung mỗi data key được cache. Bạn bị tính phí cho những lời gọi AWS KMS mà Lambda thực sự thực hiện, không phải cho mỗi checkpoint hay lần đọc.

**Ổn định tĩnh (static stability)**

Data key được giữ trong cache tối đa 15 phút. Các thay đổi với key của bạn có hiệu lực ở lần làm mới cache kế tiếp. Trong các đợt gián đoạn service kéo dài, Lambda tiếp tục phục vụ từ cache, giữ cho các execution đang chạy tiếp tục chạy.

**CloudTrail**

Việc cache data key khiến bạn thấy ít event `GenerateDataKey` trong CloudTrail hơn số execution hoặc checkpoint. Xem [Giám sát KMS key cho durable functions](#8-giám-sát-kms-key-cho-durable-functions) để có các event ví dụ.

## 7. Khi customer managed key không khả dụng

**📘 Theo docs AWS**

Nếu customer managed key mà một execution đã bắt đầu bị vô hiệu hóa, được lên lịch xóa, hoặc bị thu hồi quyền truy cập qua key policy, execution không thể tiến thêm được nữa. Ở checkpoint kế tiếp, Lambda làm execution thất bại với một lỗi AWS KMS không thể retry. Việc khôi phục quyền truy cập key không tự động tiếp tục execution. Bạn phải bắt đầu một execution mới.

Các API đọc hoặc ghi payload cũng thất bại khi key không khả dụng. Chúng có thể trả về một trong các exception sau:

- `KMSAccessDeniedException`: Lambda không giải mã được dữ liệu durable execution vì quyền truy cập KMS key bị từ chối.
- `KMSDisabledException`: Lambda không giải mã được dữ liệu durable execution vì KMS key bị vô hiệu hóa.
- `KMSInvalidStateException`: Lambda không giải mã được dữ liệu durable execution vì trạng thái của KMS key không hợp lệ cho `Decrypt`.
- `KMSNotFoundException`: Lambda không giải mã được dữ liệu durable execution vì không tìm thấy KMS key.

Việc khôi phục quyền truy cập KMS key giúp các API đọc này lại thành công với các execution đã thất bại. Các execution đã thất bại vẫn ở trạng thái thất bại; bạn phải bắt đầu một execution mới.

Để xem metadata của execution khi KMS key không khả dụng, gọi `GetDurableExecution` với `IncludeExecutionData=false`. Lời gọi này trả về trạng thái, các timestamp và `DurableConfig` (gồm ARN của KMS key) của execution mà không gọi AWS KMS.

Vì Lambda cache data key, việc vô hiệu hóa key không có hiệu lực ngay lập tức. Để biết chi tiết, xem [Cache data key](#6-cache-data-key).

> **Quan trọng**
>
> Xóa một KMS key mà các execution đang chạy hoặc đang được lưu giữ còn phụ thuộc vào sẽ hủy vĩnh viễn các execution đó và lịch sử của chúng.

## 8. Giám sát KMS key cho durable functions

**📘 Theo docs AWS**

Khi bạn dùng customer managed key với một durable function, bạn có thể dùng [AWS CloudTrail](https://docs.aws.amazon.com/awscloudtrail/latest/userguide/cloudtrail-user-guide.html) để theo dõi các lời gọi AWS KMS mà Lambda thực hiện thay bạn. Để xem hướng dẫn chung về tìm kiếm các event AWS KMS, xem [Searching AWS KMS API activity](https://docs.aws.amazon.com/kms/latest/developerguide/logging-using-cloudtrail.html#searching-kms-ct).

Để xác nhận Lambda đang dùng key của bạn đúng như ý định, hãy tìm các field sau trong mỗi event:

- `eventName`: một trong `GenerateDataKey`, `Decrypt` hoặc `DescribeKey`
- `eventSource`: `kms.amazonaws.com`
- `userIdentity.invokedBy`: `lambda.amazonaws.com`
- `requestParameters.encryptionContext.aws:lambda:FunctionArn`: ARN của durable function

Các ví dụ sau là CloudTrail event từ một lời gọi `CreateFunction` hoặc `UpdateFunctionConfiguration` cấu hình customer managed key trên một durable function. Lambda thực hiện ba lời gọi AWS KMS để xác thực key: một `DescribeKey` thật, và `GenerateDataKey` cùng `Decrypt` ở dạng dry-run.

**GenerateDataKey**

Khi bạn đặt hoặc thay đổi `KMSKeyArn` trong `DurableConfig`, Lambda thực hiện một `GenerateDataKey` dry-run trên customer managed key để xác thực rằng key policy cho phép Lambda sinh data key cho encryption context của function này. Dry-run không thực hiện công việc mật mã nào nhưng vẫn ghi một CloudTrail event đầy đủ. Event ví dụ sau ghi lại thao tác `GenerateDataKey` dry-run:

```
{
    "eventVersion": "1.11",
    "userIdentity": {
        "type": "AssumedRole",
        "principalId": "AROA123456789EXAMPLE:example",
        "arn": "arn:aws:sts::111122223333:assumed-role/FunctionAuthor/example",
        "accountId": "111122223333",
        "accessKeyId": "ASIA123456789EXAMPLE",
        "sessionContext": {
            "sessionIssuer": {
                "type": "Role",
                "principalId": "AROA123456789EXAMPLE",
                "arn": "arn:aws:iam::111122223333:role/FunctionAuthor",
                "accountId": "111122223333",
                "userName": "FunctionAuthor"
            },
            "attributes": {
                "creationDate": "2026-01-15T16:54:42Z",
                "mfaAuthenticated": "false"
            }
        },
        "invokedBy": "lambda.amazonaws.com"
    },
    "eventTime": "2026-01-15T16:55:00Z",
    "eventSource": "kms.amazonaws.com",
    "eventName": "GenerateDataKey",
    "awsRegion": "us-east-1",
    "sourceIPAddress": "lambda.amazonaws.com",
    "userAgent": "lambda.amazonaws.com",
    "errorCode": "DryRunOperationException",
    "errorMessage": "The request would have succeeded, but the DryRun option is set.",
    "requestParameters": {
        "encryptionContext": {
            "aws:lambda:FunctionArn": "arn:aws:lambda:us-east-1:111122223333:function:myDurableFunction"
        },
        "dryRun": true,
        "keyId": "arn:aws:kms:us-east-1:111122223333:key/key-id",
        "keySpec": "AES_256"
    },
    "responseElements": null,
    "additionalEventData": {
        "keyMaterialId": "a1b2c3d4e5f6a7b8c9d0e1f2a3b4c5d6e7f8a9b0c1d2e3f4a5b6c7d8e9f0EXAMPLE"
    },
    "requestID": "a1b2c3d4-5678-90ab-cdef-EXAMPLEaaaaa",
    "eventID": "a1b2c3d4-5678-90ab-cdef-EXAMPLEbbbbb",
    "readOnly": true,
    "resources": [
        {
            "accountId": "111122223333",
            "type": "AWS::KMS::Key",
            "ARN": "arn:aws:kms:us-east-1:111122223333:key/key-id"
        }
    ],
    "eventType": "AwsApiCall",
    "managementEvent": true,
    "recipientAccountId": "111122223333",
    "eventCategory": "Management"
}
```

**Decrypt**

Khi bạn đặt hoặc thay đổi `KMSKeyArn` trong `DurableConfig`, Lambda cũng thực hiện một `Decrypt` dry-run trên customer managed key để xác thực rằng key policy cho phép Lambda giải mã dữ liệu cho encryption context của function này. Dry-run dùng `IGNORE_CIPHERTEXT`, nên không cần ciphertext thật. Event ví dụ sau ghi lại thao tác `Decrypt` dry-run:

```
{
    "eventVersion": "1.11",
    "userIdentity": {
        "type": "AssumedRole",
        "principalId": "AROA123456789EXAMPLE:example",
        "arn": "arn:aws:sts::111122223333:assumed-role/FunctionAuthor/example",
        "accountId": "111122223333",
        "accessKeyId": "ASIA123456789EXAMPLE",
        "sessionContext": {
            "sessionIssuer": {
                "type": "Role",
                "principalId": "AROA123456789EXAMPLE",
                "arn": "arn:aws:iam::111122223333:role/FunctionAuthor",
                "accountId": "111122223333",
                "userName": "FunctionAuthor"
            },
            "attributes": {
                "creationDate": "2026-01-15T16:54:42Z",
                "mfaAuthenticated": "false"
            }
        },
        "invokedBy": "lambda.amazonaws.com"
    },
    "eventTime": "2026-01-15T16:55:00Z",
    "eventSource": "kms.amazonaws.com",
    "eventName": "Decrypt",
    "awsRegion": "us-east-1",
    "sourceIPAddress": "lambda.amazonaws.com",
    "userAgent": "lambda.amazonaws.com",
    "errorCode": "DryRunOperationException",
    "errorMessage": "The request would have succeeded, but the DryRun option is set.",
    "requestParameters": {
        "encryptionContext": {
            "aws:lambda:FunctionArn": "arn:aws:lambda:us-east-1:111122223333:function:myDurableFunction"
        },
        "dryRun": true,
        "keyId": "arn:aws:kms:us-east-1:111122223333:key/key-id",
        "dryRunModifiers": ["IGNORE_CIPHERTEXT"],
        "encryptionAlgorithm": "SYMMETRIC_DEFAULT"
    },
    "responseElements": null,
    "additionalEventData": {
        "keyMaterialId": "a1b2c3d4e5f6a7b8c9d0e1f2a3b4c5d6e7f8a9b0c1d2e3f4a5b6c7d8e9f0EXAMPLE"
    },
    "requestID": "a1b2c3d4-5678-90ab-cdef-EXAMPLEaaaaa",
    "eventID": "a1b2c3d4-5678-90ab-cdef-EXAMPLEbbbbb",
    "readOnly": true,
    "resources": [
        {
            "accountId": "111122223333",
            "type": "AWS::KMS::Key",
            "ARN": "arn:aws:kms:us-east-1:111122223333:key/key-id"
        }
    ],
    "eventType": "AwsApiCall",
    "managementEvent": true,
    "recipientAccountId": "111122223333",
    "eventCategory": "Management"
}
```

**DescribeKey**

Khi bạn đặt hoặc thay đổi `KMSKeyArn` trong `DurableConfig`, Lambda gọi `DescribeKey` để xác nhận key là đối xứng và đang được bật trước khi chấp nhận thay đổi. Khác với các lời gọi thăm dò `GenerateDataKey` và `Decrypt`, đây là lời gọi thật, không phải dry-run. Event ví dụ sau ghi lại thao tác `DescribeKey`:

```
{
    "eventVersion": "1.11",
    "userIdentity": {
        "type": "AssumedRole",
        "principalId": "AROA123456789EXAMPLE:example",
        "arn": "arn:aws:sts::111122223333:assumed-role/FunctionAuthor/example",
        "accountId": "111122223333",
        "accessKeyId": "ASIA123456789EXAMPLE",
        "sessionContext": {
            "sessionIssuer": {
                "type": "Role",
                "principalId": "AROA123456789EXAMPLE",
                "arn": "arn:aws:iam::111122223333:role/FunctionAuthor",
                "accountId": "111122223333",
                "userName": "FunctionAuthor"
            },
            "attributes": {
                "creationDate": "2026-01-15T16:54:42Z",
                "mfaAuthenticated": "false"
            }
        },
        "invokedBy": "lambda.amazonaws.com"
    },
    "eventTime": "2026-01-15T16:55:00Z",
    "eventSource": "kms.amazonaws.com",
    "eventName": "DescribeKey",
    "awsRegion": "us-east-1",
    "sourceIPAddress": "lambda.amazonaws.com",
    "userAgent": "lambda.amazonaws.com",
    "requestParameters": {
        "keyId": "arn:aws:kms:us-east-1:111122223333:key/key-id"
    },
    "responseElements": null,
    "requestID": "a1b2c3d4-5678-90ab-cdef-EXAMPLEaaaaa",
    "eventID": "a1b2c3d4-5678-90ab-cdef-EXAMPLEbbbbb",
    "readOnly": true,
    "resources": [
        {
            "accountId": "111122223333",
            "type": "AWS::KMS::Key",
            "ARN": "arn:aws:kms:us-east-1:111122223333:key/key-id"
        }
    ],
    "eventType": "AwsApiCall",
    "managementEvent": true,
    "recipientAccountId": "111122223333",
    "eventCategory": "Management"
}
```

## 9. Các chủ đề mã hóa liên quan

**📘 Theo docs AWS**

- [Data encryption at rest for Lambda](../06%20-%20Security/06-01-01-security-encryption-at-rest.md)
- [Securing Lambda environment variables](03-07-08-01-configuration-envvars-encryption.md)
- [Encrypting Lambda .zip deployment packages](03-07-01-01-encrypt-zip-package.md)
- [Security model for Lambda SnapStart](03-13-05-snapstart-security.md)
- [Configure Lambda durable functions](03-12-03-durable-configuration.md)

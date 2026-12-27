# Security and permissions for Lambda durable functions

> Nguồn: **AWS Lambda Developer Guide — Security and permissions for Lambda durable functions**
> <https://docs.aws.amazon.com/lambda/latest/dg/durable-security.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Quyền IAM cho durable functions](#1-quyền-iam-cho-durable-functions)
   - [1.1. Quyền của execution role](#11-quyền-của-execution-role)
   - [1.2. Quyền để quản lý durable execution](#12-quyền-để-quản-lý-durable-execution)
   - [1.3. Quyền cho durable execution job](#13-quyền-cho-durable-execution-job)
   - [1.4. Quyền để gửi callback](#14-quyền-để-gửi-callback)
2. [Mã hóa trạng thái](#2-mã-hóa-trạng-thái)
   - [2.1. Tự mã hóa bằng serializer và deserializer tùy chỉnh](#21-tự-mã-hóa-bằng-serializer-và-deserializer-tùy-chỉnh)
3. [Ghi log bằng CloudTrail](#3-ghi-log-bằng-cloudtrail)
4. [Cân nhắc khi dùng chéo account](#4-cân-nhắc-khi-dùng-chéo-account)
5. [Các tính năng bảo mật kế thừa từ Lambda](#5-các-tính-năng-bảo-mật-kế-thừa-từ-lambda)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

AWS Lambda durable functions cần các quyền IAM cụ thể để chạy và quản lý durable execution. Hãy tuân theo nguyên tắc đặc quyền tối thiểu bằng cách chỉ cấp những quyền mà mỗi principal cần.

## 1. Quyền IAM cho durable functions

**📘 Theo docs AWS**

Với hầu hết các API action của durable execution, Lambda ủy quyền request dựa trên durable execution ARN, không phải function ARN. Một durable execution là sub-resource của một phiên bản function, và ARN của nó nối dài function ARN:

`arn:aws:lambda:region:account-id:function:function-name:qualifier/durable-execution/execution-name/execution-id`

Qualifier trong một durable execution ARN luôn là `$LATEST` hoặc một số phiên bản.

Nếu policy của bạn chỉ định một unqualified function ARN trong phần tử Resource, Lambda từ chối request, vì một unqualified ARN không bao giờ khớp với durable execution ARN. Để cấp quyền truy cập, hãy nối thêm một mẫu qualifier vào function ARN:

- `arn:aws:lambda:us-east-1:123456789012:function:my-function:*` – Khớp với durable execution của mọi phiên bản.
- `arn:aws:lambda:us-east-1:123456789012:function:my-function:1/durable-execution/*` – Chỉ khớp với durable execution của version 1.

Hầu hết policy dùng dạng `:*` vì số phiên bản có thể thay đổi sau mỗi lần deploy.

**Alias không áp dụng cho quyền trên durable execution**

Bạn có thể invoke một durable function qua alias, nhưng ARN của execution được tạo ra chứa số phiên bản mà alias phân giải tới.

**💡 Giải thích thêm**

| `Resource` trong policy | Khớp durable execution ARN? |
| --- | --- |
| `...:function:my-function` | Không, request bị từ chối |
| `...:function:my-function:*` | Có, mọi phiên bản |
| `...:function:my-function:1/durable-execution/*` | Có, chỉ version 1 |
| `...:function:my-function:prod` (alias) | Không, vì ARN của execution chứa số phiên bản |

### 1.1. Quyền của execution role

**📘 Theo docs AWS**

Execution role của durable function phải có quyền tạo checkpoint và lấy trạng thái execution. Policy sau cho thấy các quyền tối thiểu cần có:

```json
{
    "Version": "2012-10-17",		 	 	 
    "Statement": [
        {
            "Effect": "Allow",
            "Action": [
                "lambda:CheckpointDurableExecution",
                "lambda:GetDurableExecutionState"
            ],
            "Resource": "arn:aws:lambda:region:account-id:function:function-name:*"
        }
    ]
}
```

Khi bạn tạo durable function bằng console, Lambda tự động thêm các quyền này vào execution role. Nếu bạn tạo function bằng AWS CLI hoặc AWS CloudFormation, hãy tự thêm các quyền này vào execution role.

Để Lambda assume được execution role của bạn, trust policy của role phải chỉ định Lambda service principal (`lambda.amazonaws.com`) là service được tin cậy. Ví dụ sau cho thấy một trust policy cấp cho Lambda quyền assume role.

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

**Nguyên tắc đặc quyền tối thiểu**

Hãy giới hạn phần tử `Resource` vào các function ARN cụ thể thay vì dùng wildcard. Việc này giới hạn execution role chỉ thực hiện thao tác checkpoint cho những function cần tới.

**Ví dụ: quyền được giới hạn cho nhiều function**

```json
{
    "Version": "2012-10-17",		 	 	 
    "Statement": [
        {
            "Effect": "Allow",
            "Action": [
                "lambda:CheckpointDurableExecution",
                "lambda:GetDurableExecutionState"
            ],
            "Resource": [
                "arn:aws:lambda:us-east-1:123456789012:function:orderProcessor:*",
                "arn:aws:lambda:us-east-1:123456789012:function:paymentHandler:*"
            ]
        }
    ]
}
```

Ngoài ra, bạn có thể dùng AWS managed policy `AWSLambdaBasicDurableExecutionRolePolicy`, vốn gồm các quyền durable execution cần thiết cùng các quyền thực thi Lambda cơ bản cho Amazon CloudWatch Logs.

### 1.2. Quyền để quản lý durable execution

**📘 Theo docs AWS**

Lambda ủy quyền các action `lambda:GetDurableExecution`, `lambda:GetDurableExecutionHistory`, `lambda:StopDurableExecution`, `lambda:PauseDurableExecution`, `lambda:ResumeDurableExecution` và `lambda:DeleteDurableExecution` dựa trên durable execution ARN. Chỉ cấp `lambda:DeleteDurableExecution` cho những principal được phép gỡ vĩnh viễn dữ liệu execution.

Để liệt kê các durable execution của một function, dùng `lambda:ListDurableExecutionsByFunction`. Lambda ủy quyền action này dựa trên function ARN trong request. Các quy tắc khớp ARN sau được áp dụng:

- Policy cấp cho unqualified function ARN chỉ khớp với các request dùng tên function không có qualifier.
- Policy cấp cho qualified ARN chỉ khớp với các request dùng tên function có qualifier.

Để biết thêm thông tin, xem [Referencing functions in the Resource section of policies](03-23-02-04-lambda-api-permissions-ref.md).

Để khớp với các request dùng cả hai dạng tên function, hãy đưa cả unqualified và qualified function ARN vào, như policy sau:

```json
{
    "Version": "2012-10-17",		 	 	 
    "Statement": [
        {
            "Sid": "ManageDurableExecutions",
            "Effect": "Allow",
            "Action": [
                "lambda:GetDurableExecution",
                "lambda:GetDurableExecutionHistory",
                "lambda:StopDurableExecution",
                "lambda:PauseDurableExecution",
                "lambda:ResumeDurableExecution",
                "lambda:DeleteDurableExecution"
            ],
            "Resource": "arn:aws:lambda:us-east-1:123456789012:function:myDurableFunction:*"
        },
        {
            "Sid": "ListDurableExecutions",
            "Effect": "Allow",
            "Action": "lambda:ListDurableExecutionsByFunction",
            "Resource": [
                "arn:aws:lambda:us-east-1:123456789012:function:myDurableFunction",
                "arn:aws:lambda:us-east-1:123456789012:function:myDurableFunction:*"
            ]
        }
    ]
}
```

### 1.3. Quyền cho durable execution job

**📘 Theo docs AWS**

Các job action gồm action khởi động từng loại job, như `lambda:StopDurableExecutionsByFunction`, cùng với `lambda:ListDurableExecutionJobs`, `lambda:GetDurableExecutionJob` và `lambda:CancelDurableExecutionJob`. Lambda ủy quyền chúng dựa trên function ARN trong request, giống như `lambda:ListDurableExecutionsByFunction`. Để biết thêm thông tin, xem [Durable execution jobs](03-12-10-01-00-durable-execution-jobs.md). Các quy tắc khớp ARN sau được áp dụng:

- Policy cấp cho unqualified function ARN chỉ khớp với các request dùng tên function không có qualifier.
- Policy cấp cho qualified ARN chỉ khớp với các request dùng tên function có qualifier. Để khởi động job cho một phiên bản với policy như vậy, hãy đưa phiên bản vào tên function, ví dụ `arn:aws:lambda:us-east-1:123456789012:function:myDurableFunction:3`.

Bạn không thể dùng alias làm qualifier trong thao tác job. Hãy dùng số phiên bản hoặc `$LATEST`. Với function dùng Lambda Managed Instances, bạn cũng có thể dùng `$LATEST.PUBLISHED`. Mọi qualifier khác trả về `InvalidParameterValueException`.

Lambda từ chối mọi job action khi account của bên gọi không sở hữu function, kể cả khi resource-based policy của function có cấp quyền truy cập.

**Quyền để stop hàng loạt execution**

Một job `StopDurableExecutionsByFunction` stop từng execution bằng cách gọi [StopDurableExecution](https://docs.aws.amazon.com/lambda/latest/api/API_StopDurableExecution.html) dưới danh nghĩa principal đã khởi động job. Lambda ủy quyền từng lời gọi dựa trên durable execution ARN, nên principal đó cần cả hai quyền sau:

- `lambda:StopDurableExecutionsByFunction` trên function
- `lambda:StopDurableExecution` trên các durable execution của function

Policy sau cho phép các thao tác job và các lời gọi `StopDurableExecution` mà job thực hiện:

```json
{
    "Version": "2012-10-17",		 	 	 
    "Statement": [
        {
            "Sid": "ManageBulkStopJobs",
            "Effect": "Allow",
            "Action": [
                "lambda:StopDurableExecutionsByFunction",
                "lambda:ListDurableExecutionJobs",
                "lambda:GetDurableExecutionJob",
                "lambda:CancelDurableExecutionJob"
            ],
            "Resource": [
                "arn:aws:lambda:us-east-1:123456789012:function:myDurableFunction",
                "arn:aws:lambda:us-east-1:123456789012:function:myDurableFunction:*"
            ]
        },
        {
            "Sid": "StopEachExecution",
            "Effect": "Allow",
            "Action": "lambda:StopDurableExecution",
            "Resource": "arn:aws:lambda:us-east-1:123456789012:function:myDurableFunction:*"
        }
    ]
}
```

Lambda chỉ kiểm tra `lambda:StopDurableExecutionsByFunction` khi bạn khởi động job, và kiểm tra `lambda:StopDurableExecution` ở mỗi lần stop mà job thực hiện:

- Nếu bạn gỡ hoặc từ chối `lambda:StopDurableExecutionsByFunction`, job đang chạy vẫn tiếp tục. Thay đổi này chỉ chặn các job mới.
- Nếu bạn gỡ hoặc từ chối `lambda:StopDurableExecution`, trạng thái job chuyển thành `FAILED` ở lần stop bị từ chối kế tiếp, và `FailureReason` cho thấy lỗi từ chối truy cập của lần stop đó. Các thay đổi về quyền có tính [nhất quán sau cùng](https://docs.aws.amazon.com/IAM/latest/UserGuide/troubleshoot_general.html#troubleshoot_general_eventual-consistency), nên job có thể tiếp tục stop các execution trước khi thay đổi có hiệu lực. Các execution mà job đã stop vẫn ở trạng thái đã stop. Để biết thêm thông tin, xem [Find out why a job failed](03-12-10-01-01-durable-execution-jobs-stop.md).

**Hạn chế stop job theo trạng thái execution**

Để kiểm soát một principal được stop hàng loạt những execution nào, dùng condition key `lambda:ExecutionStatuses`. Lambda chỉ đánh giá nó cho `lambda:StopDurableExecutionsByFunction`, khi bạn khởi động job. Giá trị của nó là danh sách trạng thái trong `ExecutionStatuses` của request, nên hãy dùng một set operator như `ForAnyValue` hoặc `ForAllValues`.

Ví dụ, để cho phép các job chỉ stop execution `PAUSED`, dùng `ForAllValues:StringEquals` trong một statement `Allow`:

```json
{
    "Effect": "Allow",
    "Action": "lambda:StopDurableExecutionsByFunction",
    "Resource": [
        "arn:aws:lambda:us-east-1:123456789012:function:myDurableFunction",
        "arn:aws:lambda:us-east-1:123456789012:function:myDurableFunction:*"
    ],
    "Condition": {
        "ForAllValues:StringEquals": {
            "lambda:ExecutionStatuses": ["PAUSED"]
        }
    }
}
```

Để từ chối mọi job stop execution `RUNNING`, dùng `ForAnyValue:StringEquals` trong một statement `Deny`:

```json
{
    "Effect": "Deny",
    "Action": "lambda:StopDurableExecutionsByFunction",
    "Resource": [
        "arn:aws:lambda:us-east-1:123456789012:function:myDurableFunction",
        "arn:aws:lambda:us-east-1:123456789012:function:myDurableFunction:*"
    ],
    "Condition": {
        "ForAnyValue:StringEquals": {
            "lambda:ExecutionStatuses": ["RUNNING"]
        }
    }
}
```

**💡 Giải thích thêm**

| Toán tử | Điều kiện đúng khi | Dùng trong ví dụ |
| --- | --- | --- |
| `ForAllValues:StringEquals` | **Mọi** trạng thái trong request đều nằm trong danh sách | `Allow` chỉ `PAUSED` |
| `ForAnyValue:StringEquals` | **Ít nhất một** trạng thái trong request nằm trong danh sách | `Deny` nếu có `RUNNING` |

### 1.4. Quyền để gửi callback

**📘 Theo docs AWS**

Hệ thống bên ngoài gửi kết quả callback dùng các action `lambda:SendDurableExecutionCallbackSuccess`, `lambda:SendDurableExecutionCallbackFailure` và `lambda:SendDurableExecutionCallbackHeartbeat`.

```json
{
    "Version": "2012-10-17",		 	 	 
    "Statement": [
        {
            "Sid": "SendCallbacks",
            "Effect": "Allow",
            "Action": [
                "lambda:SendDurableExecutionCallbackSuccess",
                "lambda:SendDurableExecutionCallbackFailure",
                "lambda:SendDurableExecutionCallbackHeartbeat"
            ],
            "Resource": "arn:aws:lambda:us-east-1:123456789012:function:myDurableFunction:*"
        }
    ]
}
```

Lambda ủy quyền các request callback dựa trên ARN của durable execution đã tạo callback đó.

## 2. Mã hóa trạng thái

**📘 Theo docs AWS**

Lambda durable functions mã hóa dữ liệu execution khi lưu trữ. Mỗi function execution giữ trạng thái cô lập mà các execution khác không truy cập được. Bạn có thể cấu hình customer managed key để mã hóa dữ liệu durable execution. Để biết thêm thông tin, xem [Encrypting AWS Lambda durable execution data](03-12-07-durable-encryption.md).

Dữ liệu checkpoint gồm:

- Kết quả và lỗi của step
- Đầu vào của chained invoke

Để xem danh sách đầy đủ dữ liệu durable execution được mã hóa khi lưu trữ, xem [What is encrypted](03-12-07-durable-encryption.md).

Mọi dữ liệu được mã hóa khi truyền bằng TLS khi Lambda đọc hoặc ghi dữ liệu checkpoint.

### 2.1. Tự mã hóa bằng serializer và deserializer tùy chỉnh

**📘 Theo docs AWS**

Với các yêu cầu bảo mật quan trọng, bạn có thể tự hiện thực cơ chế mã hóa và giải mã bằng serializer và deserializer tùy chỉnh (SerDer) thông qua durable SDK. Cách này cho bạn toàn quyền kiểm soát key mã hóa và thuật toán dùng để bảo vệ dữ liệu checkpoint.

> **Quan trọng**
>
> Khi dùng mã hóa tùy chỉnh, bạn không còn xem được kết quả các thao tác trong Lambda console và trong API response. Dữ liệu checkpoint xuất hiện ở dạng đã mã hóa trong lịch sử execution và không thể xem được nếu không giải mã.

Execution role của function cần quyền `kms:Encrypt` và `kms:Decrypt` cho AWS KMS key dùng trong phần hiện thực SerDer tùy chỉnh.

## 3. Ghi log bằng CloudTrail

**📘 Theo docs AWS**

Lambda ghi các thao tác durable execution sau dưới dạng data event trong AWS CloudTrail. Bạn có thể dùng CloudTrail để kiểm toán thời điểm tạo checkpoint, theo dõi thay đổi trạng thái execution, và giám sát việc truy cập và xóa dữ liệu durable execution.

Các thao tác durable execution xuất hiện trong log CloudTrail với những tên event sau:

- `CheckpointDurableExecution` – Được ghi khi một step hoàn thành và tạo checkpoint.
- `GetDurableExecutionState` – Được ghi khi Lambda lấy trạng thái execution trong lúc replay.
- `SendDurableExecutionCallbackSuccess`, `SendDurableExecutionCallbackFailure` và `SendDurableExecutionCallbackHeartbeat` – Được ghi khi một hệ thống bên ngoài hoàn thành một callback hoặc gửi heartbeat cho nó.
- `StopDurableExecution` – Được ghi khi một execution đang chạy bị stop.
- `PauseDurableExecution` – Được ghi khi bạn pause một execution.
- `ResumeDurableExecution` – Được ghi khi bạn resume một execution đang bị pause.
- `DeleteDurableExecution` – Được ghi khi bạn gọi `DeleteDurableExecution`. Các execution mà Lambda gỡ khi hết retention period không tạo CloudTrail event.

`GetDurableExecution`, `GetDurableExecutionHistory`, `ListDurableExecutionsByFunction` và các thao tác job (`StopDurableExecutionsByFunction`, `ListDurableExecutionJobs`, `GetDurableExecutionJob` và `CancelDurableExecutionJob`) được ghi dưới dạng management event. Mỗi execution mà một job `StopDurableExecutionsByFunction` stop sẽ tạo một data event `StopDurableExecution`. Để biết thêm thông tin, xem [Logging jobs with CloudTrail](03-12-10-01-00-durable-execution-jobs.md).

Để chỉ ghi log các lần xóa, tìm xem ai đã xóa một execution, hoặc nhận thông báo khi có người xóa, xem [Audit execution deletions](03-12-10-03-durable-delete.md).

Để bật ghi data event cho durable functions, hãy cấu hình một CloudTrail trail ghi Lambda data event. Để biết thêm thông tin, xem [Logging data events](https://docs.aws.amazon.com/awscloudtrail/latest/userguide/logging-data-events-with-cloudtrail.html) trong CloudTrail User Guide.

Ví dụ sau cho thấy một log entry CloudTrail của một lời gọi `CheckpointDurableExecution` ghi lại một step. Durable execution SDK thực hiện lời gọi này bằng execution role của function, nên `userIdentity` cho thấy role đó và `inScopeOf` cho thấy function. CloudTrail không ghi kết quả của step. `payload` của mỗi lần cập nhật và `result` của mỗi step xuất hiện dưới dạng `HIDDEN_DUE_TO_SECURITY_REASONS`.

```json
{
  "eventVersion": "1.11",
  "userIdentity": {
    "type": "AssumedRole",
    "principalId": "A1B2C3D4E5F6G7EXAMPLE:my-function",
    "arn": "arn:aws:sts::111122223333:assumed-role/MyExecutionRole/my-function",
    "accountId": "111122223333",
    "sessionContext": {
      "sessionIssuer": {
        "type": "Role",
        "principalId": "A1B2C3D4E5F6G7EXAMPLE",
        "arn": "arn:aws:iam::111122223333:role/MyExecutionRole",
        "accountId": "111122223333",
        "userName": "MyExecutionRole"
      }
    },
    "inScopeOf": {
      "issuerType": "AWS::Lambda::Function",
      "credentialsIssuedTo": "arn:aws:lambda:us-east-1:111122223333:function:my-function"
    }
  },
  "eventTime": "2026-11-18T21:48:18Z",
  "eventSource": "lambda.amazonaws.com",
  "eventName": "CheckpointDurableExecution",
  "awsRegion": "us-east-1",
  "sourceIPAddress": "192.0.2.1",
  "requestParameters": {
    "updates": [
      {
        "id": "a1b2c3d4EXAMPLE",
        "type": "STEP",
        "action": "SUCCEED",
        "name": "process-order",
        "subType": "Step",
        "payload": "HIDDEN_DUE_TO_SECURITY_REASONS"
      }
    ],
    "durableExecutionArn": "arn:aws:lambda:us-east-1:111122223333:function:my-function:$LATEST/durable-execution/my-execution/a1b2c3d4-5678-90ab-cdef-EXAMPLE11111",
    "clientToken": "a1b2c3d4-5678-90ab-cdef-EXAMPLE22222",
    "checkpointToken": "AQIDAHhEXAMPLE"
  },
  "responseElements": {
    "checkpointToken": "AQIDAHhEXAMPLE",
    "newExecutionState": {
      "operations": [
        {
          "id": "a1b2c3d4EXAMPLE",
          "type": "STEP",
          "name": "process-order",
          "subType": "Step",
          "status": "SUCCEEDED",
          "stepDetails": {
            "attempt": 1,
            "result": "HIDDEN_DUE_TO_SECURITY_REASONS"
          }
        }
      ]
    }
  },
  "additionalEventData": {
    "functionVersion": "arn:aws:lambda:us-east-1:111122223333:function:my-function:$LATEST"
  },
  "requestID": "a1b2c3d4-5678-90ab-cdef-EXAMPLE33333",
  "eventID": "a1b2c3d4-5678-90ab-cdef-EXAMPLE44444",
  "readOnly": false,
  "resources": [
    {
      "accountId": "111122223333",
      "type": "AWS::Lambda::Function",
      "ARN": "arn:aws:lambda:us-east-1:111122223333:function:my-function"
    }
  ],
  "eventType": "AwsApiCall",
  "managementEvent": false,
  "recipientAccountId": "111122223333",
  "eventCategory": "Data"
}
```

## 4. Cân nhắc khi dùng chéo account

**📘 Theo docs AWS**

Nếu bạn invoke durable functions giữa các AWS account, account gọi cần quyền `lambda:InvokeFunction`, nhưng các thao tác checkpoint luôn dùng execution role trong account của function. Account gọi không thể truy cập trực tiếp dữ liệu checkpoint hoặc trạng thái execution.

Sự cô lập này đảm bảo dữ liệu checkpoint luôn an toàn trong account của function, ngay cả khi được invoke từ account bên ngoài.

## 5. Các tính năng bảo mật kế thừa từ Lambda

**📘 Theo docs AWS**

Durable functions kế thừa mọi tính năng bảo mật, quản trị và tuân thủ của Lambda. Chúng gồm kết nối VPC, mã hóa biến môi trường, dead-letter queue, reserved concurrency, function URL, code signing, và các chứng nhận tuân thủ như SOC, PCI DSS và HIPAA.

Để biết thông tin chi tiết về các tính năng bảo mật của Lambda, xem [Security in AWS Lambda](../06%20-%20Security/06-00-lambda-security.md) trong Lambda Developer Guide. Cân nhắc bảo mật bổ sung duy nhất cho durable functions là các quyền IAM được ghi trong hướng dẫn này.

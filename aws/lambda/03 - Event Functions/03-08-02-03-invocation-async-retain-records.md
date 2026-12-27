# Capturing records of Lambda asynchronous invocations

> Nguồn: **AWS Lambda Developer Guide — Capturing records of Lambda asynchronous invocations**
> <https://docs.aws.amazon.com/lambda/latest/dg/invocation-async-retain-records.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Thêm destination](#1-thêm-destination)
2. [Thêm dead-letter queue](#2-thêm-dead-letter-queue)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Lambda có thể gửi record của asynchronous invocation tới một trong các dịch vụ AWS sau.

- **Amazon SQS** – Một standard SQS queue
- **Amazon SNS** – Một standard SNS topic
- **Amazon S3** – Một Amazon S3 bucket (chỉ khi thất bại)
- **AWS Lambda** – Một Lambda function
- **Amazon EventBridge** – Một EventBridge event bus

Invocation record chứa chi tiết về request và response ở định dạng JSON. Bạn có thể cấu hình destination riêng cho event được xử lý thành công và event thất bại ở mọi lần xử lý. Hoặc bạn có thể cấu hình một standard Amazon SQS queue hay standard Amazon SNS topic làm dead-letter queue cho event bị loại bỏ. Với dead-letter queue, Lambda chỉ gửi nội dung của event, không kèm chi tiết về response.

Nếu Lambda không gửi được record tới destination bạn đã cấu hình, nó gửi metric `DestinationDeliveryFailures` tới Amazon CloudWatch. Việc này có thể xảy ra nếu cấu hình của bạn có loại destination không được hỗ trợ, như Amazon SQS FIFO queue hoặc Amazon SNS FIFO topic. Lỗi gửi cũng có thể xảy ra do lỗi permission và giới hạn kích thước. Để biết thêm về các metric của Lambda invocation, xem [Invocation metrics](03-10-01-02-monitoring-metrics-types.md).

> **Lưu ý**
>
> Để ngăn một Event Function được kích hoạt, bạn có thể đặt reserved concurrency của function về 0. Khi bạn đặt reserved concurrency về 0 cho một function được gọi bất đồng bộ, Lambda bắt đầu gửi event mới tới [dead-letter queue](#2-thêm-dead-letter-queue) hoặc on-failure [event destination](#1-thêm-destination) đã cấu hình, không retry lần nào. Để xử lý các event được gửi trong lúc reserved concurrency bằng 0, bạn phải lấy chúng ra từ dead-letter queue hoặc on-failure event destination.

## 1. Thêm destination

**📘 Theo docs AWS**

Để giữ lại record của asynchronous invocation, thêm một destination vào Event Function. Bạn có thể chọn gửi invocation thành công hoặc thất bại tới destination. Mỗi function có thể có nhiều destination, nên bạn có thể cấu hình destination riêng cho event thành công và event thất bại. Mỗi record gửi tới destination là một tài liệu JSON chứa chi tiết về invocation. Giống các thiết lập xử lý lỗi, bạn có thể cấu hình destination trên một Event Function, function version hoặc alias.

> **Mẹo**
>
> Bạn cũng có thể giữ lại record của invocation thất bại cho các loại event source mapping sau: [Amazon Kinesis](03-11-11-03-kinesis-on-failure-destination.md), [Amazon DynamoDB](03-11-06-03-services-dynamodb-errors.md) và [Apache Kafka (Amazon MSK và self-managed Apache Kafka)](03-11-01-11-kafka-on-failure.md).

Bảng sau liệt kê các destination được hỗ trợ cho record của asynchronous invocation. Để Lambda gửi được record tới destination bạn chọn, hãy bảo đảm [execution role](03-23-01-00-lambda-intro-execution-role.md) của Event Function cũng có các permission liên quan. Bảng cũng mô tả cách mỗi loại destination nhận JSON invocation record.

| Loại destination | Permission bắt buộc | Định dạng JSON riêng của destination |
| --- | --- | --- |
| Amazon SQS queue | [sqs:SendMessage](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_SendMessage.html) | Lambda truyền invocation record tới destination dưới dạng `Message`. |
| Amazon SNS topic | [sns:Publish](https://docs.aws.amazon.com/sns/latest/api/API_Publish.html) | Lambda truyền invocation record tới destination dưới dạng `Message`. |
| Amazon S3 bucket (chỉ khi thất bại) | [s3:PutObject](https://docs.aws.amazon.com/AmazonS3/latest/API/API_PutObject.html)<br>[s3:ListBucket](https://docs.aws.amazon.com/AmazonS3/latest/API/API_ListObjectsV2.html) | • Lambda lưu invocation record thành một JSON object trong destination bucket.<br>• Tên S3 object theo quy ước đặt tên sau: `aws/lambda/async/<function-name>/YYYY/MM/DD/YYYY-MM-DDTHH.MM.SS-<Random UUID>` |
| Lambda Event Function | [lambda:InvokeFunction](https://docs.aws.amazon.com/lambda/latest/api/API_Invoke.html) | Lambda truyền invocation record tới function dưới dạng payload. |
| EventBridge | [events:PutEvents](https://docs.aws.amazon.com/eventbridge/latest/APIReference/API_PutEvents.html) | • Lambda truyền invocation record dưới dạng `detail` trong lệnh gọi PutEvents.<br>• Giá trị của event field `source` là `lambda`.<br>• Giá trị của event field `detail-type` là "Lambda Function Invocation Result - Success" hoặc "Lambda Function Invocation Result - Failure".<br>• Event field `resource` chứa Amazon Resource Name (ARN) của function và của destination.<br>• Với các event field khác, xem [Amazon EventBridge events](https://docs.aws.amazon.com/eventbridge/latest/userguide/eb-events.html). |

> **Lưu ý**
>
> Với Amazon S3 destination, nếu bạn đã bật mã hóa trên bucket bằng một KMS key, Event Function cũng cần permission [kms:GenerateDataKey](https://docs.aws.amazon.com/kms/latest/APIReference/API_GenerateDataKey.html).

> **Quan trọng**
>
> Khi dùng Amazon SNS làm destination, hãy nhớ Amazon SNS có giới hạn kích thước message tối đa là 256 KB. Nếu payload của async invocation gần tới 1 MB, invocation record (gồm payload gốc cộng metadata bổ sung) có thể vượt giới hạn của Amazon SNS và gây lỗi gửi. Hãy cân nhắc dùng Amazon SQS hoặc Amazon S3 destination cho payload lớn hơn.

Các bước sau mô tả cách cấu hình destination cho function bằng Lambda console và AWS CLI.

**Console**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn một Event Function.
3. Trong **Function overview**, chọn **Add destination**.
4. Với **Source**, chọn **Asynchronous invocation**.
5. Với **Condition**, chọn một trong các tùy chọn sau:
   - **On failure** – Gửi record khi event thất bại ở mọi lần xử lý hoặc vượt quá tuổi tối đa.
   - **On success** – Gửi record khi function xử lý thành công một asynchronous invocation.
6. Với **Destination type**, chọn loại tài nguyên nhận invocation record.
7. Với **Destination**, chọn một tài nguyên.
8. Chọn **Save**.

**AWS CLI**

Để cấu hình destination bằng AWS CLI, chạy lệnh [update-function-event-invoke-config](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/update-function-event-invoke-config.html). Ví dụ sau cấu hình Lambda gửi một record tới standard SQS queue tên `destination` khi một event không xử lý được.

```
aws lambda update-function-event-invoke-config \
  --function-name my-function \
  --destination-config '{"OnFailure":{"Destination": "arn:aws:sqs:us-east-1:123456789012:destination"}}'
```

### 1.1 Best practice bảo mật cho Amazon S3 destination

**📘 Theo docs AWS**

Xóa một S3 bucket đang được cấu hình làm destination mà không gỡ destination khỏi cấu hình function có thể tạo ra rủi ro bảo mật. Nếu một user khác biết tên destination bucket của bạn, họ có thể tạo lại bucket đó trong AWS account của họ. Record của các invocation thất bại sẽ được gửi tới bucket của họ, có thể làm lộ dữ liệu từ function của bạn.

> **Cảnh báo**
>
> Để bảo đảm invocation record từ Event Function không thể bị gửi tới một S3 bucket ở AWS account khác, thêm một condition vào execution role của function để giới hạn permission `s3:PutObject` ở các bucket trong account của bạn.

Ví dụ sau là một IAM policy giới hạn permission `s3:PutObject` của function ở các bucket trong account của bạn. Policy này cũng cấp cho Lambda permission `s3:ListBucket` mà nó cần để dùng một S3 bucket làm destination.

```json
{
    "Version": "2012-10-17",		 	 	 
    "Statement": [
        {
            "Sid": "S3BucketResourceAccountWrite",
            "Effect": "Allow",
            "Action": [
                "s3:PutObject",
                "s3:ListBucket"
            ],
            "Resource": [
                "arn:aws:s3:::*/*",
                "arn:aws:s3:::*"
            ],
            "Condition": {
                "StringEquals": {
                    "s3:ResourceAccount": "111122223333"
                }
            }
        }
    ]
}
```

Để thêm một permissions policy vào execution role của function bằng AWS Management Console hoặc AWS CLI, xem hướng dẫn trong các quy trình sau:

**Console**

**Để thêm permissions policy vào execution role của function (console)**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn Lambda Event Function có execution role mà bạn muốn sửa.
3. Trong tab **Configuration**, chọn **Permissions**.
4. Trong tab **Execution role**, chọn **Role name** của function để mở trang role đó trong IAM console.
5. Thêm permissions policy vào role bằng cách sau:
   1. Trong khung **Permissions policies**, chọn **Add permissions** rồi chọn **Create inline policy**.
   2. Trong **Policy editor**, chọn **JSON**.
   3. Dán policy bạn muốn thêm vào editor (thay cho JSON hiện có), rồi chọn **Next**.
   4. Trong **Policy details**, nhập **Policy name**.
   5. Chọn **Create policy**.

**AWS CLI**

**Để thêm permissions policy vào execution role của Event Function (CLI)**

1. Tạo một tài liệu JSON policy có các permission bắt buộc và lưu vào một thư mục trên máy.
2. Dùng lệnh IAM CLI `put-role-policy` để thêm các permission vào execution role của function. Chạy lệnh sau từ thư mục bạn đã lưu tài liệu JSON policy, và thay tên role, tên policy và tài liệu policy bằng giá trị của bạn.

```
aws iam put-role-policy \
--role-name my_lambda_role \
--policy-name LambdaS3DestinationPolicy \
--policy-document file://my_policy.json
```

### 1.2 Ví dụ invocation record

**📘 Theo docs AWS**

Khi một invocation khớp với condition, Lambda gửi [một tài liệu JSON](#1-thêm-destination) chứa chi tiết về invocation tới destination. Ví dụ sau là invocation record của một event đã thất bại ba lần xử lý do lỗi của Event Function.

**Ví dụ**

```json
{
    "version": "1.0",
    "timestamp": "2019-11-14T18:16:05.568Z",
    "requestContext": {
        "requestId": "e4b46cbf-b738-xmpl-8880-a18cdf61200e",
        "functionArn": "arn:aws:lambda:us-east-1:123456789012:function:my-function:$LATEST",
        "condition": "RetriesExhausted",
        "approximateInvokeCount": 3
    },
    "requestPayload": {
        "ORDER_IDS": [
            "9e07af03-ce31-4ff3-xmpl-36dce652cb4f",
            "637de236-e7b2-464e-xmpl-baf57f86bb53",
            "a81ddca6-2c35-45c7-xmpl-c3a03a31ed15"
        ]
    },
    "responseContext": {
        "statusCode": 200,
        "executedVersion": "$LATEST",
        "functionError": "Unhandled"
    },
    "responsePayload": {
        "errorMessage": "RequestId: e4b46cbf-b738-xmpl-8880-a18cdf61200e Process exited before completing request"
    }
}
```

Invocation record chứa chi tiết về event, về response, và lý do record được gửi.

### 1.3 Trace request tới destination

**📘 Theo docs AWS**

Bạn có thể dùng AWS X-Ray để xem một view liên kết của từng request khi nó được đưa vào queue, được Lambda Event Function xử lý, và được chuyển tới dịch vụ đích. Khi bạn bật X-Ray tracing cho một function hoặc một dịch vụ gọi function, Lambda thêm một X-Ray header vào request và truyền header đó tới dịch vụ đích. Trace từ các dịch vụ upstream được tự động liên kết với trace từ các Lambda Event Function downstream và dịch vụ đích, tạo thành một view end-to-end của toàn bộ ứng dụng. Để biết thêm về tracing, xem [Visualize Lambda Event Function invocations using AWS X-Ray](03-10-04-services-xray.md).

## 2. Thêm dead-letter queue

**📘 Theo docs AWS**

Thay cho [on-failure destination](#1-thêm-destination), bạn có thể cấu hình Event Function với một dead-letter queue để lưu các event bị loại bỏ và xử lý tiếp sau. Dead-letter queue hoạt động giống on-failure destination ở chỗ nó được dùng khi một event thất bại ở mọi lần xử lý hoặc hết hạn mà chưa được xử lý. Tuy nhiên, bạn chỉ có thể thêm hoặc gỡ dead-letter queue ở cấp function. Các Event Function version dùng cùng thiết lập dead-letter queue với version chưa publish ($LATEST). On-failure destination còn hỗ trợ thêm nhiều loại đích và đưa chi tiết về response của function vào invocation record.

Để xử lý lại event trong dead-letter queue, bạn có thể đặt nó làm [event source](03-08-03-00-invocation-eventsourcemapping.md) cho Lambda Event Function. Hoặc bạn có thể lấy event ra thủ công.

Bạn có thể chọn một Amazon SQS standard queue hoặc Amazon SNS standard topic làm dead-letter queue. FIFO queue và Amazon SNS FIFO topic không được hỗ trợ.

- [Amazon SQS queue](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-create-queue.html) – Queue giữ các event thất bại cho tới khi chúng được lấy ra. Chọn Amazon SQS standard queue nếu bạn dự kiến chỉ một thực thể, như một Lambda Event Function hoặc CloudWatch alarm, xử lý event thất bại. Xem thêm [Using Lambda with Amazon SQS](03-11-17-00-with-sqs.md).
- [Amazon SNS topic](https://docs.aws.amazon.com/sns/latest/gsg/CreateTopic.html) – Topic chuyển tiếp các event thất bại tới một hoặc nhiều đích. Chọn Amazon SNS standard topic nếu bạn dự kiến nhiều thực thể cùng hành động trên một event thất bại. Ví dụ, bạn có thể cấu hình topic gửi event tới một địa chỉ email, một Lambda Event Function và/hoặc một HTTP endpoint. Xem thêm [Invoking Lambda Event Functions with Amazon SNS notifications](03-11-20-00-with-sns.md).

Để gửi event tới queue hoặc topic, Event Function cần thêm permission. Thêm một policy có [các permission bắt buộc](#1-thêm-destination) vào [execution role](03-23-01-00-lambda-intro-execution-role.md) của function. Nếu queue hoặc topic đích được mã hóa bằng customer managed AWS KMS key, hãy bảo đảm cả execution role của function lẫn [resource-based policy](https://docs.aws.amazon.com/kms/latest/developerguide/key-policies.html) của key đều có các permission liên quan.

Sau khi tạo đích và cập nhật execution role của Event Function, thêm dead-letter queue vào function. Bạn có thể cấu hình nhiều function gửi event tới cùng một đích.

**Console**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn một Event Function.
3. Chọn **Configuration** rồi chọn **Asynchronous invocation**.
4. Trong **Asynchronous invocation**, chọn **Edit**.
5. Đặt **Dead-letter queue service** thành **Amazon SQS** hoặc **Amazon SNS**.
6. Chọn queue hoặc topic đích.
7. Chọn **Save**.

**AWS CLI**

Để cấu hình dead-letter queue bằng AWS CLI, dùng lệnh [update-function-configuration](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/update-function-configuration.html).

```
aws lambda update-function-configuration \
  --function-name my-function \
  --dead-letter-config TargetArn=arn:aws:sns:us-east-1:123456789012:my-topic
```

Lambda gửi event tới dead-letter queue nguyên trạng, kèm thông tin bổ sung trong các attribute. Bạn có thể dùng thông tin này để xác định lỗi mà function đã trả về, hoặc để đối chiếu event với log hay một AWS X-Ray trace.

**Các message attribute của dead-letter queue**

- **RequestID** (String) – ID của invocation request. Request ID xuất hiện trong log của function. Bạn cũng có thể dùng X-Ray SDK để ghi request ID vào một attribute trong trace. Sau đó bạn có thể tìm trace theo request ID trong X-Ray console.
- **ErrorCode** (Number) – HTTP status code.
- **ErrorMessage** (String) – 1 KB đầu tiên của error message.

Nếu Lambda không gửi được message tới dead-letter queue, nó xóa event và phát ra metric [DeadLetterErrors](03-10-01-02-monitoring-metrics-types.md). Việc này có thể xảy ra vì thiếu permission, hoặc nếu tổng kích thước message vượt giới hạn của queue hoặc topic đích. Ví dụ, giả sử một Amazon SNS notification có body gần 1 MB kích hoạt một function và gây ra lỗi. Khi đó, dữ liệu event mà Amazon SNS thêm vào, cộng với các attribute mà Lambda thêm vào, có thể làm message vượt kích thước tối đa cho phép trong dead-letter queue.

Nếu bạn dùng Amazon SQS làm event source, hãy cấu hình dead-letter queue trên chính Amazon SQS queue, không phải trên Lambda Event Function. Xem thêm [Using Lambda with Amazon SQS](03-11-17-00-with-sqs.md).

**💡 Giải thích thêm**

| | On-failure destination | Dead-letter queue |
| --- | --- | --- |
| Dùng khi | Event thất bại mọi lần xử lý hoặc hết hạn | Giống bên trái |
| Cấu hình ở cấp | Function, version hoặc alias | Chỉ function |
| Đích hỗ trợ | SQS, SNS, S3, Lambda, EventBridge | SQS standard queue, SNS standard topic |
| Nội dung nhận được | Event và chi tiết response | Event nguyên trạng, kèm các attribute về lỗi |

# Tutorial: Using Lambda with Amazon SQS

> Nguồn: **AWS Lambda Developer Guide — Tutorial: Using Lambda with Amazon SQS**
> <https://docs.aws.amazon.com/lambda/latest/dg/with-sqs-example.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

> **Phần đã lược:** trang gốc có function code cho .NET, Go, Java, JavaScript, TypeScript, PHP, Python, Ruby và Rust. File này giữ code **Java**, và giữ code **JavaScript** vì các lệnh đóng gói và tạo function của tutorial viết cho Node.js.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Điều kiện cần](#1-điều-kiện-cần)
   - [1.1. Cài AWS Command Line Interface](#11-cài-aws-command-line-interface)
2. [Tạo execution role](#2-tạo-execution-role)
3. [Tạo Event Function](#3-tạo-event-function)
4. [Test Event Function](#4-test-event-function)
5. [Tạo Amazon SQS queue](#5-tạo-amazon-sqs-queue)
6. [Cấu hình event source](#6-cấu-hình-event-source)
7. [Gửi một message test](#7-gửi-một-message-test)
8. [Kiểm tra CloudWatch log](#8-kiểm-tra-cloudwatch-log)
9. [Dọn dẹp resource](#9-dọn-dẹp-resource)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Trong tutorial này, bạn tạo một Lambda Event Function tiêu thụ message từ một [Amazon Simple Queue Service (Amazon SQS)](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/welcome.html) queue. Lambda Event Function chạy mỗi khi có message mới được thêm vào queue. Function ghi các message vào một Amazon CloudWatch Logs stream. Sơ đồ sau cho thấy các AWS resource bạn dùng để hoàn thành tutorial.

![Sơ đồ gồm Amazon SQS message, Lambda Event Function và CloudWatch Logs stream.](https://docs.aws.amazon.com/lambda/latest/dg/images/sqs_tut_resources.png)

Để hoàn thành tutorial này, bạn thực hiện các bước sau:

1. Tạo một Lambda Event Function ghi message vào CloudWatch Logs.
2. Tạo một Amazon SQS queue.
3. Tạo một Lambda event source mapping. Event source mapping đọc Amazon SQS queue và gọi Lambda Event Function khi có message mới được thêm vào.
4. Test thiết lập bằng cách thêm message vào queue và theo dõi kết quả trong CloudWatch Logs.

## 1. Điều kiện cần

### 1.1. Cài AWS Command Line Interface

**📘 Theo docs AWS**

Nếu bạn chưa cài AWS Command Line Interface, làm theo các bước trong [Installing or updating the latest version of the AWS CLI](https://docs.aws.amazon.com/cli/latest/userguide/getting-started-install.html) để cài.

Tutorial này cần một terminal hoặc shell dòng lệnh để chạy lệnh. Trên Linux và macOS, dùng shell và package manager bạn thích.

> **Lưu ý**
>
> Trên Windows, một số lệnh Bash CLI thường dùng với Lambda (như `zip`) không được các terminal có sẵn của hệ điều hành hỗ trợ. Để có phiên bản Ubuntu và Bash tích hợp với Windows, [cài Windows Subsystem for Linux](https://docs.microsoft.com/en-us/windows/wsl/install-win10).

## 2. Tạo execution role

**📘 Theo docs AWS**

![Bước 1: tạo execution role.](https://docs.aws.amazon.com/lambda/latest/dg/images/sqs_tut_steps1.png)

[Execution role](03-23-01-00-lambda-intro-execution-role.md) là một AWS Identity and Access Management (IAM) role cấp cho Lambda Event Function permission truy cập các AWS service và resource. Để cho phép function đọc item từ Amazon SQS, gắn permissions policy **AWSLambdaSQSQueueExecutionRole**.

**Để tạo execution role và gắn Amazon SQS permissions policy**

1. Mở [trang Roles](https://console.aws.amazon.com/iam/home#/roles) của IAM console.
2. Chọn **Create role**.
3. Với **Trusted entity type**, chọn **AWS service**.
4. Với **Use case**, chọn **Lambda**.
5. Chọn **Next**.
6. Trong ô tìm kiếm **Permissions policies**, nhập **AWSLambdaSQSQueueExecutionRole**.
7. Chọn policy **AWSLambdaSQSQueueExecutionRole**, rồi chọn **Next**.
8. Dưới **Role details**, với **Role name**, nhập **lambda-sqs-role**, rồi chọn **Create role**.

Sau khi tạo role, ghi lại Amazon Resource Name (ARN) của execution role. Bạn sẽ cần nó ở các bước sau.

## 3. Tạo Event Function

**📘 Theo docs AWS**

![Bước 2: tạo Lambda Event Function.](https://docs.aws.amazon.com/lambda/latest/dg/images/sqs_tut_steps2.png)

Tạo một Lambda Event Function xử lý các Amazon SQS message. Function code ghi body của Amazon SQS message vào CloudWatch Logs.

Tutorial này dùng runtime Node.js 24, nhưng chúng tôi cũng cung cấp code ví dụ bằng các ngôn ngữ runtime khác. Bạn có thể chọn tab trong ô sau để xem code cho runtime bạn quan tâm. Code JavaScript bạn sẽ dùng ở bước này nằm trong ví dụ đầu tiên của tab **JavaScript**.

**Java — SDK for Java 2.x**

Có nhiều hơn trên GitHub. Tìm ví dụ hoàn chỉnh và cách thiết lập, chạy nó trong repository [Serverless examples](https://github.com/aws-samples/serverless-snippets/tree/main/integration-sqs-to-lambda).

Tiêu thụ một SQS event với Lambda bằng Java.

```java
// Copyright Amazon.com, Inc. or its affiliates. All Rights Reserved.
// SPDX-License-Identifier: Apache-2.0
import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.SQSEvent;
import com.amazonaws.services.lambda.runtime.events.SQSEvent.SQSMessage;

public class Function implements RequestHandler<SQSEvent, Void> {
    @Override
    public Void handleRequest(SQSEvent sqsEvent, Context context) {
        for (SQSMessage msg : sqsEvent.getRecords()) {
            processMessage(msg, context);
        }
        context.getLogger().log("done");
        return null;
    }

    private void processMessage(SQSMessage msg, Context context) {
        try {
            context.getLogger().log("Processed message " + msg.getBody());

            // TODO: Do interesting work based on the new message

        } catch (Exception e) {
            context.getLogger().log("An error occurred");
            throw e;
        }

    }
}
```

**JavaScript — SDK for JavaScript (v3)**

Có nhiều hơn trên GitHub. Tìm ví dụ hoàn chỉnh và cách thiết lập, chạy nó trong repository [Serverless examples](https://github.com/aws-samples/serverless-snippets/blob/main/integration-sqs-to-lambda).

Tiêu thụ một SQS event với Lambda bằng JavaScript.

```javascript
// Copyright Amazon.com, Inc. or its affiliates. All Rights Reserved.
// SPDX-License-Identifier: Apache-2.0
exports.handler = async (event, context) => {
  for (const message of event.Records) {
    await processMessageAsync(message);
  }
  console.info("done");
};

async function processMessageAsync(message) {
  try {
    console.log(`Processed message ${message.body}`);
    // TODO: Do interesting work based on the new message
    await Promise.resolve(1); //Placeholder for actual async work
  } catch (err) {
    console.error("An error occurred");
    throw err;
  }
}
```

**Để tạo một Node.js Lambda Event Function**

1. Tạo một thư mục cho project, rồi chuyển vào thư mục đó.

```
mkdir sqs-tutorial
cd sqs-tutorial
```

2. Sao chép code JavaScript mẫu vào một file mới tên `index.js`.
3. Tạo một deployment package bằng lệnh `zip` sau.

```
zip function.zip index.js
```

4. Tạo một Lambda Event Function bằng lệnh AWS CLI [create-function](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/create-function.html). Với tham số `role`, nhập ARN của execution role bạn đã tạo trước đó.

> **Lưu ý**
>
> Lambda Event Function và Amazon SQS queue phải ở cùng AWS Region.

```
aws lambda create-function --function-name ProcessSQSRecord \
--zip-file fileb://function.zip --handler index.handler --runtime nodejs24.x \
--role arn:aws:iam::111122223333:role/lambda-sqs-role
```

**💡 Giải thích thêm**

Các bước 2–4 chỉ đúng cho code JavaScript. Nếu dùng code Java:

- Thay bước 2 và 3 bằng việc build một file JAR hoặc .zip chứa class và các dependency. Xem [Deploy Java Lambda Event Functions with .zip or JAR file archives](03-04-05-02-java-package.md).
- Ở bước 4, đổi `--zip-file` sang file bạn build ra, `--runtime` sang một runtime Java, và `--handler` thành `Function::handleRequest`. Class `Function` trong mẫu không khai báo package. Nếu bạn đặt nó vào package, thêm tên package vào trước, ví dụ `example.Function::handleRequest`.

Code Java bắt exception, ghi log, rồi **ném lại** (`throw e`). Nếu nuốt exception, Lambda sẽ coi batch là thành công và xóa message khỏi queue.

## 4. Test Event Function

**📘 Theo docs AWS**

![Bước 3: test Lambda Event Function.](https://docs.aws.amazon.com/lambda/latest/dg/images/sqs_tut_steps3.png)

Tự gọi Lambda Event Function bằng lệnh AWS CLI `invoke` và một Amazon SQS event mẫu.

**Để gọi Lambda Event Function với một event mẫu**

1. Lưu JSON sau thành một file tên `input.json`. JSON này mô phỏng một event mà Amazon SQS có thể gửi tới Lambda Event Function, trong đó `"body"` chứa message thật từ queue. Trong ví dụ này, message là `"test"`.

   **Ví dụ Amazon SQS event**

   Đây là một event test, bạn không cần đổi message hay account number.

```
{
    "Records": [
        {
            "messageId": "059f36b4-87a3-44ab-83d2-661975830a7d",
            "receiptHandle": "AQEBwJnKyrHigUMZj6rYigCgxlaS3SLy0a...",
            "body": "test",
            "attributes": {
                "ApproximateReceiveCount": "1",
                "SentTimestamp": "1545082649183",
                "SenderId": "AIDAIENQZJOLO23YVJ4VO",
                "ApproximateFirstReceiveTimestamp": "1545082649185"
            },
            "messageAttributes": {},
            "md5OfBody": "098f6bcd4621d373cade4e832627b4f6",
            "eventSource": "aws:sqs",
            "eventSourceARN": "arn:aws:sqs:us-east-1:111122223333:my-queue",
            "awsRegion": "us-east-1"
        }
    ]
}
```

2. Chạy lệnh AWS CLI [invoke](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/invoke.html) sau. Lệnh này trả về CloudWatch log trong response. Để biết thêm về cách lấy log, xem [Access logs with the AWS CLI](03-10-02-03-02-monitoring-cloudwatchlogs-view.md).

```
aws lambda invoke --function-name ProcessSQSRecord --payload file://input.json out --log-type Tail \
--query 'LogResult' --output text --cli-binary-format raw-in-base64-out | base64 --decode
```

   Tùy chọn **cli-binary-format** là bắt buộc nếu bạn dùng AWS CLI version 2. Để đặt đây làm thiết lập mặc định, chạy `aws configure set cli-binary-format raw-in-base64-out`. Để biết thêm thông tin, xem [AWS CLI supported global command line options](https://docs.aws.amazon.com/cli/latest/userguide/cli-configure-options.html#cli-configure-options-list) trong *AWS Command Line Interface User Guide for Version 2*.

3. Tìm log `INFO` trong response. Đây là nơi Lambda Event Function ghi message body. Bạn sẽ thấy log trông như sau:

```
2023-09-11T22:45:04.271Z	348529ce-2211-4222-9099-59d07d837b60	INFO	Processed message test
2023-09-11T22:45:04.288Z	348529ce-2211-4222-9099-59d07d837b60	INFO	done
```

**💡 Giải thích thêm**

Log mẫu là của code JavaScript. Code Java dùng `context.getLogger().log(...)`, nên hãy tìm dòng `Processed message test` thay vì tìm theo chữ `INFO`.

## 5. Tạo Amazon SQS queue

**📘 Theo docs AWS**

![Bước 4: tạo Amazon SQS queue.](https://docs.aws.amazon.com/lambda/latest/dg/images/sqs_tut_steps4.png)

Tạo một Amazon SQS queue mà Lambda Event Function có thể dùng làm event source. Lambda Event Function và Amazon SQS queue phải ở cùng AWS Region.

**Để tạo queue**

1. Mở [Amazon SQS console](https://console.aws.amazon.com/sqs).
2. Chọn **Create queue**.
3. Nhập tên cho queue. Giữ mọi tùy chọn khác ở thiết lập mặc định.
4. Chọn **Create queue**.

Sau khi tạo queue, ghi lại ARN của nó. Bạn cần ARN này ở bước tiếp theo khi gắn queue với Lambda Event Function.

## 6. Cấu hình event source

**📘 Theo docs AWS**

![Bước 5: cấu hình event source mapping.](https://docs.aws.amazon.com/lambda/latest/dg/images/sqs_tut_steps5.png)

Kết nối Amazon SQS queue với Lambda Event Function bằng cách tạo một [event source mapping](03-08-03-00-invocation-eventsourcemapping.md). Event source mapping đọc Amazon SQS queue và gọi Lambda Event Function khi có message mới được thêm vào.

Để tạo một mapping giữa Amazon SQS queue và Lambda Event Function, dùng lệnh AWS CLI [create-event-source-mapping](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/create-event-source-mapping.html). Ví dụ:

```
aws lambda create-event-source-mapping --function-name ProcessSQSRecord  --batch-size 10 \
--event-source-arn arn:aws:sqs:us-east-1:111122223333:my-queue
```

Để lấy danh sách event source mapping, dùng lệnh [list-event-source-mappings](https://awscli.amazonaws.com/v2/documentation/api/2.1.29/reference/lambda/list-event-source-mappings.html). Ví dụ:

```
aws lambda list-event-source-mappings --function-name ProcessSQSRecord
```

## 7. Gửi một message test

**📘 Theo docs AWS**

![Bước 6: gửi một Amazon SQS message test để gọi Lambda Event Function bằng Amazon SQS console.](https://docs.aws.amazon.com/lambda/latest/dg/images/sqs_tut_steps6.png)

**Để gửi một Amazon SQS message tới Lambda Event Function**

1. Mở [Amazon SQS console](https://console.aws.amazon.com/sqs).
2. Chọn queue bạn đã tạo trước đó.
3. Chọn **Send and receive messages**.
4. Dưới **Message body**, nhập một message test, như "this is a test message."
5. Chọn **Send message**.

Lambda poll queue để tìm cập nhật. Khi có message mới, Lambda gọi function với event data mới này từ queue. Nếu function handler trả về mà không có exception, Lambda coi message đã được xử lý thành công và bắt đầu đọc các message mới trong queue. Sau khi xử lý thành công một message, Lambda tự động xóa nó khỏi queue. Nếu handler ném exception, Lambda coi batch message là chưa được xử lý thành công, và Lambda gọi function với cùng batch message đó.

## 8. Kiểm tra CloudWatch log

**📘 Theo docs AWS**

![Bước 7: xác minh Lambda Event Function đã xử lý Amazon SQS message bằng cách kiểm tra CloudWatch Logs log group.](https://docs.aws.amazon.com/lambda/latest/dg/images/sqs_tut_steps7.png)

**Để xác nhận Event Function đã xử lý message**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn function **ProcessSQSRecord**.
3. Chọn **Monitor**.
4. Chọn **View CloudWatch logs**.
5. Trong CloudWatch console, chọn **Log stream** của function.
6. Tìm log `INFO`. Đây là nơi Lambda Event Function ghi message body. Bạn sẽ thấy message đã gửi từ Amazon SQS queue. Ví dụ:

```
2023-09-11T22:49:12.730Z b0c41e9c-0556-5a8b-af83-43e59efeec71 INFO Processed message this is a test message.
```

## 9. Dọn dẹp resource

**📘 Theo docs AWS**

Giờ bạn có thể xóa các resource đã tạo cho tutorial này, trừ khi muốn giữ lại. Bằng cách xóa các AWS resource không còn dùng, bạn tránh được các khoản phí không cần thiết cho AWS account.

**Để xóa execution role**

1. Mở [trang Roles](https://console.aws.amazon.com/iam/home#/roles) của IAM console.
2. Chọn execution role bạn đã tạo.
3. Chọn **Delete**.
4. Nhập tên của role vào ô nhập và chọn **Delete**.

**Để xóa Lambda Event Function**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn Event Function bạn đã tạo.
3. Chọn **Actions**, **Delete**.
4. Gõ **confirm** vào ô nhập và chọn **Delete**.

**Để xóa Amazon SQS queue**

1. Đăng nhập vào AWS Management Console và mở Amazon SQS console tại [https://console.aws.amazon.com/sqs/](https://console.aws.amazon.com/sqs/).
2. Chọn queue bạn đã tạo.
3. Chọn **Delete**.
4. Nhập **confirm** vào ô nhập.
5. Chọn **Delete**.

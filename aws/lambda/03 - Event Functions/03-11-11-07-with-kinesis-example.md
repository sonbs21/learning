# Tutorial: Using Lambda with Kinesis Data Streams

> Nguồn: **AWS Lambda Developer Guide — Tutorial: Using Lambda with Kinesis Data Streams**
> <https://docs.aws.amazon.com/lambda/latest/dg/with-kinesis-example.html>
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
4. [Test Lambda Event Function](#4-test-lambda-event-function)
5. [Tạo Kinesis stream](#5-tạo-kinesis-stream)
6. [Thêm event source trong AWS Lambda](#6-thêm-event-source-trong-aws-lambda)
7. [Test toàn bộ thiết lập](#7-test-toàn-bộ-thiết-lập)
8. [Dọn dẹp resource](#8-dọn-dẹp-resource)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Trong tutorial này, bạn tạo một Lambda Event Function để tiêu thụ event từ một Amazon Kinesis data stream.

1. Ứng dụng của bạn ghi record vào stream.
2. AWS Lambda poll stream và, khi phát hiện record mới trong stream, gọi Lambda Event Function của bạn.
3. AWS Lambda chạy Lambda Event Function bằng cách assume execution role mà bạn đã chỉ định khi tạo Lambda Event Function.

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

Tạo [execution role](03-23-01-00-lambda-intro-execution-role.md) cho function permission truy cập các AWS resource.

**Để tạo execution role**

1. Mở [trang Roles](https://console.aws.amazon.com/iam/home#/roles) trong IAM console.
2. Chọn **Create role**.
3. Tạo một role với các thuộc tính sau.
   - **Trusted entity** – **AWS Lambda**.
   - **Permissions** – **AWSLambdaKinesisExecutionRole**.
   - **Role name** – **lambda-kinesis-role**.

Policy **AWSLambdaKinesisExecutionRole** có các permission mà function cần để đọc item từ Kinesis và ghi log vào CloudWatch Logs.

## 3. Tạo Event Function

**📘 Theo docs AWS**

Tạo một Lambda Event Function xử lý các Kinesis message. Function code ghi event ID và event data của Kinesis record vào CloudWatch Logs.

Tutorial này dùng runtime Node.js 24, nhưng chúng tôi cũng cung cấp code ví dụ bằng các ngôn ngữ runtime khác. Bạn có thể chọn tab trong ô sau để xem code cho runtime bạn quan tâm. Code JavaScript bạn sẽ dùng ở bước này nằm trong ví dụ đầu tiên của tab **JavaScript**.

**Java — SDK for Java 2.x**

Có nhiều hơn trên GitHub. Tìm ví dụ hoàn chỉnh và cách thiết lập, chạy nó trong repository [Serverless examples](https://github.com/aws-samples/serverless-snippets/tree/main/integration-kinesis-to-lambda).

Tiêu thụ một Kinesis event với Lambda bằng Java.

```java
// Copyright Amazon.com, Inc. or its affiliates. All Rights Reserved.
// SPDX-License-Identifier: Apache-2.0
package example;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.LambdaLogger;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.KinesisEvent;

public class Handler implements RequestHandler<KinesisEvent, Void> {
    @Override
    public Void handleRequest(final KinesisEvent event, final Context context) {
        LambdaLogger logger = context.getLogger();
        if (event.getRecords().isEmpty()) {
            logger.log("Empty Kinesis Event received");
            return null;
        }
        for (KinesisEvent.KinesisEventRecord record : event.getRecords()) {
            try {
                logger.log("Processed Event with EventId: "+record.getEventID());
                String data = new String(record.getKinesis().getData().array());
                logger.log("Data:"+ data);
                // TODO: Do interesting work based on the new data
            }
            catch (Exception ex) {
                logger.log("An error occurred:"+ex.getMessage());
                throw ex;
            }
        }
        logger.log("Successfully processed:"+event.getRecords().size()+" records");
        return null;
    }

}
```

**JavaScript — SDK for JavaScript (v3)**

Có nhiều hơn trên GitHub. Tìm ví dụ hoàn chỉnh và cách thiết lập, chạy nó trong repository [Serverless examples](https://github.com/aws-samples/serverless-snippets/blob/main/integration-kinesis-to-lambda).

Tiêu thụ một Kinesis event với Lambda bằng JavaScript.

```javascript
// Copyright Amazon.com, Inc. or its affiliates. All Rights Reserved.
// SPDX-License-Identifier: Apache-2.0
exports.handler = async (event, context) => {
  for (const record of event.Records) {
    try {
      console.log(`Processed Kinesis Event - EventID: ${record.eventID}`);
      const recordData = await getRecordDataAsync(record.kinesis);
      console.log(`Record Data: ${recordData}`);
      // TODO: Do interesting work based on the new data
    } catch (err) {
      console.error(`An error occurred ${err}`);
      throw err;
    }
  }
  console.log(`Successfully processed ${event.Records.length} records.`);
};

async function getRecordDataAsync(payload) {
  var data = Buffer.from(payload.data, "base64").toString("utf-8");
  await Promise.resolve(1); //Placeholder for actual async work
  return data;
}
```

**Để tạo Event Function**

1. Tạo một thư mục cho project, rồi chuyển vào thư mục đó.

```
mkdir kinesis-tutorial
cd kinesis-tutorial
```

2. Sao chép code JavaScript mẫu vào một file mới tên `index.js`.
3. Tạo một deployment package.

```
zip function.zip index.js
```

4. Tạo một Lambda Event Function bằng lệnh `create-function`.

```
aws lambda create-function --function-name ProcessKinesisRecords \
--zip-file fileb://function.zip --handler index.handler --runtime nodejs24.x \
--role arn:aws:iam::111122223333:role/lambda-kinesis-role
```

**💡 Giải thích thêm**

Các bước 2–4 chỉ đúng cho code JavaScript. Nếu dùng code Java:

- Thay bước 2 và 3 bằng việc build một file JAR hoặc .zip chứa class và các dependency. Xem [Deploy Java Lambda Event Functions with .zip or JAR file archives](03-04-05-02-java-package.md).
- Ở bước 4, đổi `--zip-file` sang file bạn build ra, `--runtime` sang một runtime Java, và `--handler` thành `example.Handler::handleRequest` (package `example`, class `Handler`).

Code Java bắt exception, ghi log, rồi **ném lại** (`throw ex`). Nếu nuốt exception, Lambda sẽ coi batch là thành công và record lỗi không được retry.

## 4. Test Lambda Event Function

**📘 Theo docs AWS**

Tự gọi Lambda Event Function bằng lệnh `invoke` của AWS Lambda CLI và một Kinesis event mẫu.

**Để test Lambda Event Function**

1. Sao chép JSON sau vào một file và lưu thành `input.txt`.

```
{
    "Records": [
        {
            "kinesis": {
                "kinesisSchemaVersion": "1.0",
                "partitionKey": "1",
                "sequenceNumber": "49590338271490256608559692538361571095921575989136588898",
                "data": "SGVsbG8sIHRoaXMgaXMgYSB0ZXN0Lg==",
                "approximateArrivalTimestamp": 1545084650.987
            },
            "eventSource": "aws:kinesis",
            "eventVersion": "1.0",
            "eventID": "shardId-000000000006:49590338271490256608559692538361571095921575989136588898",
            "eventName": "aws:kinesis:record",
            "invokeIdentityArn": "arn:aws:iam::111122223333:role/lambda-kinesis-role",
            "awsRegion": "us-east-2",
            "eventSourceARN": "arn:aws:kinesis:us-east-2:111122223333:stream/lambda-stream"
        }
    ]
}
```

2. Dùng lệnh `invoke` để gửi event tới function.

```
aws lambda invoke --function-name ProcessKinesisRecords \
--cli-binary-format raw-in-base64-out \
--payload file://input.txt outputfile.txt
```

   Tùy chọn **cli-binary-format** là bắt buộc nếu bạn dùng AWS CLI version 2. Để đặt đây làm thiết lập mặc định, chạy `aws configure set cli-binary-format raw-in-base64-out`. Để biết thêm thông tin, xem [AWS CLI supported global command line options](https://docs.aws.amazon.com/cli/latest/userguide/cli-configure-options.html#cli-configure-options-list) trong *AWS Command Line Interface User Guide for Version 2*.

   Response được lưu vào `out.txt`.

**💡 Giải thích thêm**

Trang gốc ghi response nằm trong `out.txt`, nhưng lệnh phía trên lưu vào `outputfile.txt`. Hãy mở `outputfile.txt`.

## 5. Tạo Kinesis stream

**📘 Theo docs AWS**

Dùng lệnh `create-stream` để tạo một stream.

```
aws kinesis create-stream --stream-name lambda-stream --shard-count 1
```

Chạy lệnh `describe-stream` sau để lấy stream ARN.

```
aws kinesis describe-stream --stream-name lambda-stream
```

Bạn sẽ thấy output sau:

```
{
    "StreamDescription": {
        "Shards": [
            {
                "ShardId": "shardId-000000000000",
                "HashKeyRange": {
                    "StartingHashKey": "0",
                    "EndingHashKey": "340282366920746074317682119384634633455"
                },
                "SequenceNumberRange": {
                    "StartingSequenceNumber": "49591073947768692513481539594623130411957558361251844610"
                }
            }
        ],
        "StreamARN": "arn:aws:kinesis:us-east-1:111122223333:stream/lambda-stream",
        "StreamName": "lambda-stream",
        "StreamStatus": "ACTIVE",
        "RetentionPeriodHours": 24,
        "EnhancedMonitoring": [
            {
                "ShardLevelMetrics": []
            }
        ],
        "EncryptionType": "NONE",
        "KeyId": null,
        "StreamCreationTimestamp": 1544828156.0
    }
}
```

Bạn dùng stream ARN ở bước tiếp theo để gắn stream với Lambda Event Function.

## 6. Thêm event source trong AWS Lambda

**📘 Theo docs AWS**

Chạy lệnh AWS CLI `add-event-source` sau.

```
aws lambda create-event-source-mapping --function-name ProcessKinesisRecords \
--event-source  arn:aws:kinesis:us-east-1:111122223333:stream/lambda-stream \
--batch-size 100 --starting-position LATEST
```

Ghi lại mapping ID để dùng sau. Bạn có thể lấy danh sách event source mapping bằng cách chạy lệnh `list-event-source-mappings`.

```
aws lambda list-event-source-mappings --function-name ProcessKinesisRecords \
--event-source arn:aws:kinesis:us-east-1:111122223333:stream/lambda-stream
```

Trong response, bạn có thể xác minh giá trị status là `enabled`. Event source mapping có thể được tắt để tạm dừng poll mà không mất record nào.

**💡 Giải thích thêm**

Trang gốc gọi lệnh này là `add-event-source`, nhưng lệnh thật là `create-event-source-mapping`, đúng như trong đoạn code.

## 7. Test toàn bộ thiết lập

**📘 Theo docs AWS**

Để test event source mapping, thêm các event record vào Kinesis stream. Giá trị `--data` là một chuỗi mà CLI mã hóa thành base64 trước khi gửi tới Kinesis. Bạn có thể chạy cùng lệnh này nhiều lần để thêm nhiều record vào stream.

```
aws kinesis put-record --stream-name lambda-stream --partition-key 1 \
--data "Hello, this is a test."
```

Lambda dùng execution role để đọc record từ stream. Sau đó nó gọi Lambda Event Function của bạn, truyền vào các batch record. Function giải mã dữ liệu từ mỗi record và ghi log, gửi output tới CloudWatch Logs. Xem log trong [CloudWatch console](https://console.aws.amazon.com/cloudwatch).

**💡 Giải thích thêm**

Với AWS CLI version 2, lệnh `put-record` trên thiếu một tùy chọn. Mặc định, version 2 coi giá trị `--data` là base64 **có sẵn**, không tự mã hóa. Khi thử với version 2.32.21, lệnh không báo lỗi gì nhưng bỏ dấu cách và dấu câu rồi gửi đi `Hellothisisatest`, nên function sẽ in ra ký tự lạ thay vì câu gốc. Thêm tùy chọn đã dùng ở [phần 4](#4-test-lambda-event-function):

```bash
aws kinesis put-record --stream-name lambda-stream --partition-key 1 \
--cli-binary-format raw-in-base64-out \
--data "Hello, this is a test."
```

## 8. Dọn dẹp resource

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

**Để xóa Kinesis stream**

1. Đăng nhập vào AWS Management Console và mở Kinesis console tại [https://console.aws.amazon.com/kinesis](https://console.aws.amazon.com/kinesis).
2. Chọn stream bạn đã tạo.
3. Chọn **Actions**, **Delete**.
4. Nhập **delete** vào ô nhập.
5. Chọn **Delete**.

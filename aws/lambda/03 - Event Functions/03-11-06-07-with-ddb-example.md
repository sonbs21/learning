# Tutorial: Using AWS Lambda with Amazon DynamoDB streams

> Nguồn: **AWS Lambda Developer Guide — Tutorial: Using AWS Lambda with Amazon DynamoDB streams**
> <https://docs.aws.amazon.com/lambda/latest/dg/with-ddb-example.html>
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
5. [Tạo DynamoDB table có bật stream](#5-tạo-dynamodb-table-có-bật-stream)
6. [Thêm event source trong AWS Lambda](#6-thêm-event-source-trong-aws-lambda)
7. [Test toàn bộ thiết lập](#7-test-toàn-bộ-thiết-lập)
8. [Bước tiếp theo](#8-bước-tiếp-theo)
9. [Dọn dẹp resource](#9-dọn-dẹp-resource)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Trong tutorial này, bạn tạo một Lambda Event Function để tiêu thụ event từ một Amazon DynamoDB stream.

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
   - **Trusted entity** – Lambda.
   - **Permissions** – **AWSLambdaDynamoDBExecutionRole**.
   - **Role name** – **lambda-dynamodb-role**.

**AWSLambdaDynamoDBExecutionRole** có các permission mà function cần để đọc item từ DynamoDB và ghi log vào CloudWatch Logs.

## 3. Tạo Event Function

**📘 Theo docs AWS**

Tạo một Lambda Event Function xử lý các DynamoDB event. Function code ghi một phần dữ liệu event đến vào CloudWatch Logs.

**Java — SDK for Java 2.x**

Có nhiều hơn trên GitHub. Tìm ví dụ hoàn chỉnh và cách thiết lập, chạy nó trong repository [Serverless examples](https://github.com/aws-samples/serverless-snippets/tree/main/integration-ddb-to-lambda).

Tiêu thụ một DynamoDB event với Lambda bằng Java.

```java
import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.DynamodbEvent;
import com.amazonaws.services.lambda.runtime.events.DynamodbEvent.DynamodbStreamRecord;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

public class example implements RequestHandler<DynamodbEvent, Void> {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    @Override
    public Void handleRequest(DynamodbEvent event, Context context) {
        System.out.println(GSON.toJson(event));
        event.getRecords().forEach(this::logDynamoDBRecord);
        return null;
    }

    private void logDynamoDBRecord(DynamodbStreamRecord record) {
        System.out.println(record.getEventID());
        System.out.println(record.getEventName());
        System.out.println("DynamoDB Record: " + GSON.toJson(record.getDynamodb()));
    }
}
```

**JavaScript — SDK for JavaScript (v3)**

Có nhiều hơn trên GitHub. Tìm ví dụ hoàn chỉnh và cách thiết lập, chạy nó trong repository [Serverless examples](https://github.com/aws-samples/serverless-snippets/tree/main/integration-ddb-to-lambda).

Tiêu thụ một DynamoDB event với Lambda bằng JavaScript.

```javascript
// Copyright Amazon.com, Inc. or its affiliates. All Rights Reserved.
// SPDX-License-Identifier: Apache-2.0
exports.handler = async (event, context) => {
    console.log(JSON.stringify(event, null, 2));
    event.Records.forEach(record => {
        logDynamoDBRecord(record);
    });
};

const logDynamoDBRecord = (record) => {
    console.log(record.eventID);
    console.log(record.eventName);
    console.log(`DynamoDB Record: ${JSON.stringify(record.dynamodb)}`);
};
```

**Để tạo Event Function**

1. Sao chép code mẫu vào một file tên `example.js`.
2. Tạo một deployment package.

```
zip function.zip example.js
```

3. Tạo một Lambda Event Function bằng lệnh `create-function`.

```
aws lambda create-function --function-name ProcessDynamoDBRecords \
    --zip-file fileb://function.zip --handler example.handler --runtime nodejs24.x \
    --role arn:aws:iam::111122223333:role/lambda-dynamodb-role
```

**💡 Giải thích thêm**

Ba bước trên chỉ đúng cho code JavaScript. Nếu dùng code Java:

- Thay bước 1 và 2 bằng việc build một file JAR hoặc .zip chứa class và các dependency (trong đó có Gson). Xem [Deploy Java Lambda Event Functions with .zip or JAR file archives](03-04-05-02-java-package.md).
- Ở bước 3, đổi `--zip-file` sang file bạn build ra, `--runtime` sang một runtime Java, và `--handler` thành `example::handleRequest` (class trong mẫu tên là `example`, không nằm trong package nào).

Các phần còn lại của tutorial giữ nguyên cho cả hai ngôn ngữ.

## 4. Test Lambda Event Function

**📘 Theo docs AWS**

Ở bước này, bạn tự gọi Lambda Event Function bằng lệnh `invoke` của AWS Lambda CLI và DynamoDB event mẫu sau. Sao chép nội dung sau vào một file tên `input.txt`.

**Ví dụ input.txt**

```
{
   "Records":[
      {
         "eventID":"1",
         "eventName":"INSERT",
         "eventVersion":"1.0",
         "eventSource":"aws:dynamodb",
         "awsRegion":"us-east-1",
         "dynamodb":{
            "Keys":{
               "Id":{
                  "N":"101"
               }
            },
            "NewImage":{
               "Message":{
                  "S":"New item!"
               },
               "Id":{
                  "N":"101"
               }
            },
            "SequenceNumber":"111",
            "SizeBytes":26,
            "StreamViewType":"NEW_AND_OLD_IMAGES"
         },
         "eventSourceARN":"stream-ARN"
      },
      {
         "eventID":"2",
         "eventName":"MODIFY",
         "eventVersion":"1.0",
         "eventSource":"aws:dynamodb",
         "awsRegion":"us-east-1",
         "dynamodb":{
            "Keys":{
               "Id":{
                  "N":"101"
               }
            },
            "NewImage":{
               "Message":{
                  "S":"This item has changed"
               },
               "Id":{
                  "N":"101"
               }
            },
            "OldImage":{
               "Message":{
                  "S":"New item!"
               },
               "Id":{
                  "N":"101"
               }
            },
            "SequenceNumber":"222",
            "SizeBytes":59,
            "StreamViewType":"NEW_AND_OLD_IMAGES"
         },
         "eventSourceARN":"stream-ARN"
      },
      {
         "eventID":"3",
         "eventName":"REMOVE",
         "eventVersion":"1.0",
         "eventSource":"aws:dynamodb",
         "awsRegion":"us-east-1",
         "dynamodb":{
            "Keys":{
               "Id":{
                  "N":"101"
               }
            },
            "OldImage":{
               "Message":{
                  "S":"This item has changed"
               },
               "Id":{
                  "N":"101"
               }
            },
            "SequenceNumber":"333",
            "SizeBytes":38,
            "StreamViewType":"NEW_AND_OLD_IMAGES"
         },
         "eventSourceARN":"stream-ARN"
      }
   ]
}
```

Chạy lệnh `invoke` sau.

```
aws lambda invoke --function-name ProcessDynamoDBRecords \
    --cli-binary-format raw-in-base64-out \
    --payload file://input.txt outputfile.txt
```

Tùy chọn **cli-binary-format** là bắt buộc nếu bạn dùng AWS CLI version 2. Để đặt đây làm thiết lập mặc định, chạy `aws configure set cli-binary-format raw-in-base64-out`. Để biết thêm thông tin, xem [AWS CLI supported global command line options](https://docs.aws.amazon.com/cli/latest/userguide/cli-configure-options.html#cli-configure-options-list) trong *AWS Command Line Interface User Guide for Version 2*.

Function trả về chuỗi `message` trong response body.

Xác minh output trong file `outputfile.txt`.

**💡 Giải thích thêm**

Code mẫu hiện tại không trả về chuỗi `message` như trang gốc nói: bản Java `return null`, bản JavaScript không `return` gì. Vì vậy đừng lo nếu `outputfile.txt` chỉ có `null`. Kết quả thật nằm trong CloudWatch Logs.

## 5. Tạo DynamoDB table có bật stream

**📘 Theo docs AWS**

Tạo một Amazon DynamoDB table có bật stream.

**Để tạo DynamoDB table**

1. Mở [DynamoDB console](https://console.aws.amazon.com/dynamodb).
2. Chọn **Create table**.
3. Tạo một table với các thiết lập sau.
   - **Table name** – **lambda-dynamodb-stream**
   - **Primary key** – **id** (string)
4. Chọn **Create**.

**Để bật stream**

1. Mở [DynamoDB console](https://console.aws.amazon.com/dynamodb).
2. Chọn **Tables**.
3. Chọn table **lambda-dynamodb-stream**.
4. Trong **Exports and streams**, chọn **DynamoDB stream details**.
5. Chọn **Turn on**.
6. Với **View type**, chọn **Key attributes only**.
7. Chọn **Turn on stream**.

Ghi lại stream ARN. Bạn cần nó ở bước tiếp theo khi gắn stream với Lambda Event Function. Để biết thêm thông tin về việc bật stream, xem [Capturing table activity with DynamoDB Streams](https://docs.aws.amazon.com/amazondynamodb/latest/developerguide/Streams.html).

## 6. Thêm event source trong AWS Lambda

**📘 Theo docs AWS**

Tạo một event source mapping trong AWS Lambda. Event source mapping này gắn DynamoDB stream với Lambda Event Function của bạn. Sau khi bạn tạo event source mapping này, AWS Lambda bắt đầu poll stream.

Chạy lệnh AWS CLI `create-event-source-mapping` sau. Sau khi lệnh chạy, ghi lại UUID. Bạn sẽ cần UUID này để chỉ tới event source mapping trong các lệnh, ví dụ khi xóa event source mapping.

```
aws lambda create-event-source-mapping --function-name ProcessDynamoDBRecords \
    --batch-size 100 --starting-position LATEST --event-source DynamoDB-stream-arn
```

Lệnh này tạo một mapping giữa DynamoDB stream đã chỉ định và Lambda Event Function. Bạn có thể gắn một DynamoDB stream với nhiều Lambda Event Function, và gắn cùng một Lambda Event Function với nhiều stream. Tuy nhiên, các Lambda Event Function chia sẻ read throughput của stream mà chúng dùng chung.

Bạn có thể lấy danh sách event source mapping bằng cách chạy lệnh sau.

```
aws lambda list-event-source-mappings
```

Danh sách trả về mọi event source mapping bạn đã tạo, và với mỗi mapping, nó hiển thị `LastProcessingResult` cùng các thông tin khác. Field này được dùng để đưa ra thông báo hữu ích nếu có vấn đề. Các giá trị như `No records processed` (cho biết AWS Lambda chưa bắt đầu poll hoặc không có record nào trong stream) và `OK` (cho biết AWS Lambda đã đọc thành công record từ stream và gọi Lambda Event Function của bạn) cho biết không có vấn đề gì. Nếu có vấn đề, bạn nhận được một thông báo lỗi.

Nếu bạn có nhiều event source mapping, dùng tham số function name để thu hẹp kết quả.

```
aws lambda list-event-source-mappings --function-name ProcessDynamoDBRecords
```

## 7. Test toàn bộ thiết lập

**📘 Theo docs AWS**

Test trải nghiệm từ đầu tới cuối. Khi bạn cập nhật table, DynamoDB ghi các event record vào stream. Khi AWS Lambda poll stream, nó phát hiện record mới trong stream và thay bạn gọi Lambda Event Function bằng cách truyền event tới function.

1. Trong DynamoDB console, thêm, cập nhật và xóa các item trong table. DynamoDB ghi record của các hành động này vào stream.
2. AWS Lambda poll stream, và khi phát hiện cập nhật trong stream, nó gọi Lambda Event Function bằng cách truyền dữ liệu event mà nó tìm thấy trong stream.
3. Function chạy và tạo log trong Amazon CloudWatch. Bạn có thể xác minh các log được báo cáo trong Amazon CloudWatch console.

## 8. Bước tiếp theo

**📘 Theo docs AWS**

Tutorial này cho bạn thấy những điều cơ bản về xử lý DynamoDB stream event với Lambda. Với workload production, hãy cân nhắc triển khai logic partial batch response để xử lý thất bại của từng record hiệu quả hơn. [Tiện ích batch processor](https://docs.aws.amazon.com/powertools/python/latest/utilities/batch/) của Powertools for AWS Lambda có cho Python, TypeScript, .NET và Java, và cung cấp một giải pháp vững chắc cho việc này, tự động xử lý sự phức tạp của partial batch response và giảm số lần retry cho các record đã xử lý thành công.

## 9. Dọn dẹp resource

**📘 Theo docs AWS**

Giờ bạn có thể xóa các resource đã tạo cho tutorial này, trừ khi muốn giữ lại. Bằng cách xóa các AWS resource không còn dùng, bạn tránh được các khoản phí không cần thiết cho AWS account.

**Để xóa Lambda Event Function**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn Event Function bạn đã tạo.
3. Chọn **Actions**, **Delete**.
4. Gõ **confirm** vào ô nhập và chọn **Delete**.

**Để xóa execution role**

1. Mở [trang Roles](https://console.aws.amazon.com/iam/home#/roles) của IAM console.
2. Chọn execution role bạn đã tạo.
3. Chọn **Delete**.
4. Nhập tên của role vào ô nhập và chọn **Delete**.

**Để xóa DynamoDB table**

1. Mở [trang Tables](https://console.aws.amazon.com/dynamodbv2#tables) của DynamoDB console.
2. Chọn table bạn đã tạo.
3. Chọn **Delete**.
4. Nhập **delete** vào ô nhập.
5. Chọn **Delete table**.

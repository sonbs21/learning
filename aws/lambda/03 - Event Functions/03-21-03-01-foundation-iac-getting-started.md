# Using Event Functions in AWS SAM and Infrastructure Composer

> Nguồn: **AWS Lambda Developer Guide — Using Event Functions in AWS SAM and Infrastructure Composer**
> <https://docs.aws.amazon.com/lambda/latest/dg/foundation-iac-getting-started.html>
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
2. [Tạo một Event Function](#2-tạo-một-event-function)
3. [Xem AWS SAM template của function](#3-xem-aws-sam-template-của-function)
4. [Dùng AWS Infrastructure Composer để thiết kế ứng dụng serverless](#4-dùng-aws-infrastructure-composer-để-thiết-kế-ứng-dụng-serverless)
5. [Deploy ứng dụng serverless bằng AWS SAM (tùy chọn)](#5-deploy-ứng-dụng-serverless-bằng-aws-sam-tùy-chọn)
   - [5.1. Code function Python đã cập nhật](#51-code-function-python-đã-cập-nhật)
6. [Test ứng dụng đã deploy (tùy chọn)](#6-test-ứng-dụng-đã-deploy-tùy-chọn)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Trong tutorial này, bạn có thể bắt đầu dùng IaC với Lambda bằng cách tạo một AWS SAM template từ một Lambda function có sẵn, rồi xây dựng một ứng dụng serverless trong Infrastructure Composer bằng cách thêm các tài nguyên AWS khác.

Khi thực hiện tutorial này, bạn sẽ học một số khái niệm nền tảng, như cách chỉ định tài nguyên AWS trong AWS SAM. Bạn cũng sẽ học cách dùng Infrastructure Composer để xây dựng một ứng dụng serverless có thể deploy bằng AWS SAM hoặc CloudFormation.

Để hoàn thành tutorial này, bạn sẽ thực hiện các bước sau:

- Tạo một Lambda function ví dụ
- Dùng Lambda console để xem AWS SAM template của function
- Export cấu hình function sang AWS Infrastructure Composer và thiết kế một ứng dụng serverless đơn giản dựa trên cấu hình đó
- Lưu một AWS SAM template đã cập nhật mà bạn có thể dùng làm cơ sở để deploy ứng dụng serverless

**💡 Giải thích thêm**

Tutorial dùng Python vì tạo được code ngay trên console. Dev Java vẫn nên đọc để hiểu cấu trúc SAM template. Bản Java của function và phần template cần đổi nằm ở mục 5.1.

Ứng dụng hoàn chỉnh: message vào **SQS queue** → **Lambda function** đọc message → ghi item vào **DynamoDB table**.

## 1. Điều kiện cần

**📘 Theo docs AWS**

Trong tutorial này, bạn dùng tính năng [local sync](https://docs.aws.amazon.com/application-composer/latest/dg/reference-features-local-sync.html) của Infrastructure Composer để lưu template và các file code vào máy build local. Để dùng tính năng này, bạn cần một trình duyệt hỗ trợ File System Access API, vốn cho phép ứng dụng web đọc, ghi và lưu file trong hệ thống file local. Chúng tôi khuyến nghị dùng Google Chrome hoặc Microsoft Edge. Để biết thêm về File System Access API, xem [What is the File System Access API?](https://docs.aws.amazon.com/application-composer/latest/dg/reference-fsa.html#reference-fsa-api)

## 2. Tạo một Event Function

**📘 Theo docs AWS**

Ở bước đầu này, bạn tạo một Lambda function để dùng cho phần còn lại của tutorial. Để đơn giản, bạn dùng Lambda console để tạo một function 'Hello world' cơ bản với runtime Python 3.11.

**Để tạo một Event Function 'Hello world' bằng console, làm theo:**

1. Mở [Lambda console](https://console.aws.amazon.com/lambda).
2. Chọn **Create Event Function**.
3. Giữ nguyên lựa chọn **Author from scratch**, và trong **Basic information**, nhập **LambdaIaCDemo** cho **Function name**.
4. Với **Runtime**, chọn **Python 3.11**.
5. Chọn **Create Event Function**.

## 3. Xem AWS SAM template của function

**📘 Theo docs AWS**

Trước khi export cấu hình function sang Infrastructure Composer, dùng Lambda console để xem cấu hình hiện tại của function dưới dạng một AWS SAM template. Bằng cách làm theo các bước trong mục này, bạn sẽ học về cấu trúc của một AWS SAM template và cách định nghĩa các tài nguyên như Lambda function để bắt đầu chỉ định một ứng dụng serverless.

**Để xem AWS SAM template của function, làm theo:**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn function bạn vừa tạo (`LambdaIaCDemo`).
3. Trong pane **Function overview**, chọn **Template**.

   Thay cho sơ đồ biểu diễn cấu hình function, bạn sẽ thấy một AWS SAM template của function. Template sẽ trông như sau.

```YAML
# This AWS SAM template has been generated from your function's 
# configuration. If your function has one or more triggers, note 
# that the AWS resources associated with these triggers aren't fully 
# specified in this template and include placeholder values.Open this template 
# in AWS Application Composer or your favorite IDE and modify 
# it to specify a serverless application with other AWS resources. 
AWSTemplateFormatVersion: '2010-09-09'
Transform: AWS::Serverless-2016-10-31
Description: An AWS Serverless Specification template describing your function.
Resources:
  LambdaIaCDemo:
    Type: AWS::Serverless::Function
    Properties:
      CodeUri: .
      Description: ''
      MemorySize: 128
      Timeout: 3
      Handler: lambda_function.lambda_handler
      Runtime: python3.11
      Architectures:
        - x86_64
      EventInvokeConfig:
        MaximumEventAgeInSeconds: 21600
        MaximumRetryAttempts: 2
      EphemeralStorage:
        Size: 512
      RuntimeManagementConfig:
        UpdateRuntimeOn: Auto
      SnapStart:
        ApplyOn: None
      PackageType: Zip
      Policies:
        Statement:
          - Effect: Allow
            Action:
              - logs:CreateLogGroup
            Resource: arn:aws:logs:us-east-1:123456789012:*
          - Effect: Allow
            Action:
              - logs:CreateLogStream
              - logs:PutLogEvents
            Resource:
              - >-
                arn:aws:logs:us-east-1:123456789012:log-group:/aws/lambda/LambdaIaCDemo:*
```

Hãy dành chút thời gian xem YAML template của function và hiểu một số khái niệm chính.

Template bắt đầu bằng khai báo `Transform: AWS::Serverless-2016-10-31`. Khai báo này là bắt buộc vì ở bên dưới, AWS SAM template được deploy qua CloudFormation. Dùng câu lệnh `Transform` xác định template là một file AWS SAM template.

Tiếp theo khai báo `Transform` là phần `Resources`. Đây là nơi định nghĩa các tài nguyên AWS bạn muốn deploy bằng AWS SAM template. AWS SAM template có thể chứa kết hợp tài nguyên AWS SAM và tài nguyên CloudFormation. Lý do là trong lúc deploy, AWS SAM template được mở rộng thành CloudFormation template, nên mọi cú pháp CloudFormation hợp lệ đều có thể thêm vào một AWS SAM template.

Lúc này, chỉ có một tài nguyên được định nghĩa trong phần `Resources` của template, là Lambda function `LambdaIaCDemo`. Để thêm một Lambda function vào AWS SAM template, bạn dùng loại tài nguyên `AWS::Serverless::Function`. `Properties` của một tài nguyên Lambda function định nghĩa runtime, function handler và các tùy chọn cấu hình khác của function. Đường dẫn tới source code của function mà AWS SAM dùng để deploy function cũng được định nghĩa ở đây. Để tìm hiểu thêm về tài nguyên Lambda function trong AWS SAM, xem [AWS::Serverless::Function](https://docs.aws.amazon.com/serverless-application-model/latest/developerguide/sam-resource-function.html) trong *AWS SAM Developer Guide*.

Ngoài các thuộc tính và cấu hình của function, template cũng chỉ định một AWS Identity and Access Management (IAM) policy cho function. Policy này cho function quyền ghi log vào Amazon CloudWatch Logs. Khi bạn tạo một function trong Lambda console, Lambda tự động gắn policy này vào function. Để tìm hiểu thêm về cách chỉ định IAM policy cho một function trong AWS SAM template, xem thuộc tính `policies` trên trang [AWS::Serverless::Function](https://docs.aws.amazon.com/serverless-application-model/latest/developerguide/sam-resource-function.html) của *AWS SAM Developer Guide*.

Để tìm hiểu thêm về cấu trúc của AWS SAM template, xem [AWS SAM template anatomy](https://docs.aws.amazon.com/serverless-application-model/latest/developerguide/sam-specification-template-anatomy.html).

## 4. Dùng AWS Infrastructure Composer để thiết kế ứng dụng serverless

**📘 Theo docs AWS**

Để bắt đầu xây dựng một ứng dụng serverless đơn giản, lấy AWS SAM template của function làm điểm xuất phát, bạn export cấu hình function sang Infrastructure Composer và kích hoạt chế độ local sync của Infrastructure Composer. Local sync tự động lưu code function và AWS SAM template vào máy build local, và giữ template đã lưu được đồng bộ khi bạn thêm các tài nguyên AWS khác trong Infrastructure Composer.

**Để export function sang Infrastructure Composer, làm theo:**

1. Trong pane **Function Overview**, chọn **Export to Application Composer**.

   Để export cấu hình và code function sang Infrastructure Composer, Lambda tạo một Amazon S3 bucket trong account của bạn để lưu tạm dữ liệu này.
2. Trong hộp thoại, chọn **Confirm and create project** để chấp nhận tên mặc định cho bucket này và export cấu hình cùng code function sang Infrastructure Composer.
3. (Tùy chọn) Để chọn tên khác cho Amazon S3 bucket mà Lambda tạo, nhập một tên mới và chọn **Confirm and create project**. Tên Amazon S3 bucket phải duy nhất trên toàn cầu và tuân theo [quy tắc đặt tên bucket](https://docs.aws.amazon.com/AmazonS3/latest/userguide/bucketnamingrules.html).

   Chọn **Confirm and create project** sẽ mở Infrastructure Composer console. Trên *canvas*, bạn sẽ thấy Lambda function.
4. Từ dropdown **Menu**, chọn **Activate local sync**.
5. Trong hộp thoại mở ra, chọn **Select folder** và chọn một thư mục trên máy build local.
6. Chọn **Activate** để kích hoạt local sync.

Để export function sang Infrastructure Composer, bạn cần quyền dùng một số API action nhất định. Nếu không export được function, xem [Required permissions](03-11-03-services-appcomposer.md) và đảm bảo bạn có các quyền cần thiết.

> **Lưu ý**
>
> [Giá Amazon S3](https://aws.amazon.com/s3/pricing) tiêu chuẩn áp dụng cho bucket mà Lambda tạo khi bạn export một function sang Infrastructure Composer. Các object mà Lambda đưa vào bucket tự động bị xóa sau 10 ngày, nhưng Lambda không xóa chính bucket đó.
>
> Để tránh phát sinh thêm phí cho AWS account, làm theo hướng dẫn trong [Deleting a bucket](https://docs.aws.amazon.com/AmazonS3/latest/userguide/delete-bucket.html) sau khi bạn đã export function sang Infrastructure Composer. Để biết thêm về Amazon S3 bucket mà Lambda tạo, xem [Using AWS Lambda with AWS Infrastructure Composer](03-11-03-services-appcomposer.md).

**Để thiết kế ứng dụng serverless trong Infrastructure Composer**

Sau khi kích hoạt local sync, các thay đổi bạn thực hiện trong Infrastructure Composer được phản ánh vào AWS SAM template lưu trên máy build local. Giờ bạn có thể kéo thả thêm các tài nguyên AWS vào canvas của Infrastructure Composer để xây dựng ứng dụng. Trong ví dụ này, bạn thêm một Amazon SQS queue đơn giản làm trigger cho Lambda function và một DynamoDB table để function ghi dữ liệu vào.

1. Thêm một Amazon SQS trigger vào Lambda function bằng cách làm như sau:

   1. Trong ô tìm kiếm ở palette **Resources**, nhập **SQS**.
   2. Kéo tài nguyên **SQS Queue** vào canvas và đặt nó bên trái Lambda function.
   3. Chọn **Details**, và với **Logical ID** nhập **LambdaIaCQueue**.
   4. Chọn **Save**.
   5. Nối tài nguyên Amazon SQS và Lambda bằng cách bấm vào cổng **Subscription** trên card SQS queue và kéo nó tới cổng bên trái trên card Lambda function. Việc xuất hiện một đường nối giữa hai tài nguyên cho biết kết nối thành công. Infrastructure Composer cũng hiển thị một thông báo ở cuối canvas cho biết hai tài nguyên đã được nối thành công.
2. Thêm một Amazon DynamoDB table để Lambda function ghi dữ liệu vào bằng cách làm như sau:

   1. Trong ô tìm kiếm ở palette **Resources**, nhập **DynamoDB**.
   2. Kéo tài nguyên **DynamoDB Table** vào canvas và đặt nó bên phải Lambda function.
   3. Chọn **Details**, và với **Logical ID** nhập **LambdaIaCTable**.
   4. Chọn **Save**.
   5. Nối DynamoDB table với Lambda function bằng cách bấm vào cổng bên phải của card Lambda function và kéo nó tới cổng bên trái trên card DynamoDB.

Giờ bạn đã thêm các tài nguyên này, hãy xem AWS SAM template đã cập nhật mà Infrastructure Composer tạo ra.

**Để xem AWS SAM template đã cập nhật, làm theo:**

- Trên canvas của Infrastructure Composer, chọn **Template** để chuyển từ chế độ xem canvas sang chế độ xem template.

AWS SAM template giờ sẽ chứa thêm các tài nguyên và thuộc tính sau:

- Một Amazon SQS queue có định danh `LambdaIaCQueue`

```YAML
LambdaIaCQueue:
    Type: AWS::SQS::Queue
    Properties:
      MessageRetentionPeriod: 345600
```

  Khi bạn thêm một Amazon SQS queue bằng Infrastructure Composer, Infrastructure Composer đặt thuộc tính `MessageRetentionPeriod`. Bạn cũng có thể đặt thuộc tính `FifoQueue` bằng cách chọn **Details** trên card SQS Queue và chọn hoặc bỏ chọn **Fifo queue**.

  Để đặt các thuộc tính khác cho queue, bạn có thể sửa template thủ công để thêm chúng. Để tìm hiểu thêm về tài nguyên `AWS::SQS::Queue` và các thuộc tính của nó, xem [AWS::SQS::Queue](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/aws-resource-sqs-queue.html) trong *CloudFormation User Guide*.
- Một thuộc tính `Events` trong định nghĩa Lambda function, chỉ định Amazon SQS queue làm trigger cho function

```YAML
Events:
  LambdaIaCQueue:
    Type: SQS
    Properties:
      Queue: !GetAtt LambdaIaCQueue.Arn
      BatchSize: 1
```

  Thuộc tính `Events` gồm một loại event và một tập thuộc tính phụ thuộc vào loại đó. Để tìm hiểu về các AWS service bạn có thể cấu hình để trigger một Lambda function và các thuộc tính bạn có thể đặt, xem [EventSource](https://docs.aws.amazon.com/serverless-application-model/latest/developerguide/sam-property-function-eventsource.html) trong *AWS SAM Developer Guide*.
- Một DynamoDB table có định danh `LambdaIaCTable`

```YAML
LambdaIaCTable:
    Type: AWS::DynamoDB::Table
    Properties:
      AttributeDefinitions:
        - AttributeName: id
          AttributeType: S
      BillingMode: PAY_PER_REQUEST
      KeySchema:
        - AttributeName: id
          KeyType: HASH
      StreamSpecification:
        StreamViewType: NEW_AND_OLD_IMAGES
```

  Khi bạn thêm một DynamoDB table bằng Infrastructure Composer, bạn có thể đặt các key của table bằng cách chọn **Details** trên card DynamoDB table và sửa các giá trị key. Infrastructure Composer cũng đặt giá trị mặc định cho một số thuộc tính khác gồm `BillingMode` và `StreamViewType`.

  Để tìm hiểu thêm về các thuộc tính này và các thuộc tính khác bạn có thể thêm vào AWS SAM template, xem [AWS::DynamoDB::Table](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/aws-resource-dynamodb-table.html) trong *CloudFormation User Guide*.
- Một IAM policy mới cho function quyền thực hiện các thao tác CRUD trên DynamoDB table bạn đã thêm.

```YAML
Policies:
...
  - DynamoDBCrudPolicy:
    TableName: !Ref LambdaIaCTable
```

AWS SAM template cuối cùng, đầy đủ sẽ trông như sau.

```YAML
AWSTemplateFormatVersion: '2010-09-09'
Transform: AWS::Serverless-2016-10-31
Description: An AWS Serverless Specification template describing your function.
Resources:
  LambdaIaCDemo:
    Type: AWS::Serverless::Function
    Properties:
      CodeUri: .
      Description: ''
      MemorySize: 128
      Timeout: 3
      Handler: lambda_function.lambda_handler
      Runtime: python3.11
      Architectures:
        - x86_64
      EventInvokeConfig:
        MaximumEventAgeInSeconds: 21600
        MaximumRetryAttempts: 2
      EphemeralStorage:
        Size: 512
      RuntimeManagementConfig:
        UpdateRuntimeOn: Auto
      SnapStart:
        ApplyOn: None
      PackageType: Zip
      Policies:
        - Statement:
            - Effect: Allow
              Action:
                - logs:CreateLogGroup
              Resource: arn:aws:logs:us-east-1:594035263019:*
            - Effect: Allow
              Action:
                - logs:CreateLogStream
                - logs:PutLogEvents
              Resource:
                - arn:aws:logs:us-east-1:594035263019:log-group:/aws/lambda/LambdaIaCDemo:*
        - DynamoDBCrudPolicy:
            TableName: !Ref LambdaIaCTable
      Events:
        LambdaIaCQueue:
          Type: SQS
          Properties:
            Queue: !GetAtt LambdaIaCQueue.Arn
            BatchSize: 1
      Environment:
        Variables:
          LAMBDAIACTABLE_TABLE_NAME: !Ref LambdaIaCTable
          LAMBDAIACTABLE_TABLE_ARN: !GetAtt LambdaIaCTable.Arn
  LambdaIaCQueue:
    Type: AWS::SQS::Queue
    Properties:
      MessageRetentionPeriod: 345600
  LambdaIaCTable:
    Type: AWS::DynamoDB::Table
    Properties:
      AttributeDefinitions:
        - AttributeName: id
          AttributeType: S
      BillingMode: PAY_PER_REQUEST
      KeySchema:
        - AttributeName: id
          KeyType: HASH
      StreamSpecification:
        StreamViewType: NEW_AND_OLD_IMAGES
```

**💡 Giải thích thêm**

Trong đoạn `DynamoDBCrudPolicy` rút gọn, `TableName` bị thiếu một mức thụt lề. Hãy theo template đầy đủ ở ngay trên, `TableName` phải nằm **bên trong** `DynamoDBCrudPolicy`.

## 5. Deploy ứng dụng serverless bằng AWS SAM (tùy chọn)

**📘 Theo docs AWS**

Nếu bạn muốn dùng AWS SAM để deploy một ứng dụng serverless bằng template vừa tạo trong Infrastructure Composer, trước tiên bạn cần cài AWS SAM CLI. Để làm việc này, làm theo hướng dẫn trong [Installing the AWS SAM CLI](https://docs.aws.amazon.com/serverless-application-model/latest/developerguide/install-sam-cli.html).

Trước khi deploy ứng dụng, bạn cũng cần cập nhật code function mà Infrastructure Composer đã lưu cùng template. Lúc này, file `lambda_function.py` mà Infrastructure Composer lưu chỉ chứa code 'Hello world' cơ bản mà Lambda cung cấp khi bạn tạo function.

Để cập nhật code function, sao chép code sau và dán vào file `lambda_function.py` mà Infrastructure Composer đã lưu trên máy build local. Bạn đã chỉ định thư mục để Infrastructure Composer lưu file này khi kích hoạt chế độ Local Sync.

Code này nhận một cặp key value trong một message từ Amazon SQS queue bạn đã tạo trong Infrastructure Composer. Nếu cả key và value đều là string, code dùng chúng để ghi một item vào DynamoDB table được định nghĩa trong template.

### 5.1. Code function Python đã cập nhật

**📘 Theo docs AWS**

```Python
import boto3
import os
import json

# define the DynamoDB table that Lambda will connect to
tablename = os.environ['LAMBDAIACTABLE_TABLE_NAME']

# create the DynamoDB resource
dynamo = boto3.client('dynamodb')

def lambda_handler(event, context):
    # get the message out of the SQS event
    message = event['Records'][0]['body']
    data = json.loads(message)
    # write event data to DDB table
    if check_message_format(data):
        key = next(iter(data))
        value = data[key]
        dynamo.put_item(
            TableName=tablename,
            Item={
                'id': {'S': key},
                'Value': {'S': value}
            }
        )
    else:
        raise ValueError("Input data not in the correct format")

# check that the event object contains a single key value  
# pair that can be written to the database
def check_message_format(message):
    if len(message) != 1:
        return False
        
    key, value = next(iter(message.items()))
    
    if not (isinstance(key, str) and isinstance(value, str)):
        return False

    else:
        return True
```

**Để deploy ứng dụng serverless**

Để deploy ứng dụng bằng AWS SAM CLI, thực hiện các bước sau. Để function build và deploy đúng, Python phiên bản 3.11 phải được cài trên máy build và có trong `PATH`.

1. Chạy lệnh sau từ thư mục mà Infrastructure Composer đã lưu các file `template.yaml` và `lambda_function.py`.

```
sam build
```

   Lệnh này tập hợp các build artifact của ứng dụng và đặt chúng đúng định dạng và vị trí để deploy.
2. Để deploy ứng dụng và tạo các tài nguyên Lambda, Amazon SQS và DynamoDB được chỉ định trong AWS SAM template, chạy lệnh sau.

```
sam deploy --guided
```

   Dùng cờ `--guided` nghĩa là AWS SAM sẽ hiển thị các câu hỏi để hướng dẫn bạn qua quá trình deploy. Với lần deploy này, chấp nhận các tùy chọn mặc định bằng cách nhấn Enter.

Trong quá trình deploy, AWS SAM tạo các tài nguyên sau trong AWS account:

- Một CloudFormation [stack](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/cfn-whatis-concepts.html#cfn-concepts-stacks) tên `sam-app`
- Một Lambda function có tên theo định dạng `sam-app-LambdaIaCDemo-99VXPpYQVv1M`
- Một Amazon SQS queue có tên theo định dạng `sam-app-LambdaIaCQueue-xL87VeKsGiIo`
- Một DynamoDB table có tên theo định dạng `sam-app-LambdaIaCTable-CN0S66C0VLNV`

AWS SAM cũng tạo các IAM role và policy cần thiết để Lambda function có thể đọc message từ Amazon SQS queue và thực hiện các thao tác CRUD trên DynamoDB table.

**💡 Giải thích thêm**

Function tương đương bằng Java:

```java
package example;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.SQSEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

public class SqsToDynamoHandler implements RequestHandler<SQSEvent, Void> {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final String TABLE_NAME = System.getenv("LAMBDAIACTABLE_TABLE_NAME");

    private final DynamoDbClient dynamo;

    public SqsToDynamoHandler() {
        this(DynamoDbClient.create());
    }

    SqsToDynamoHandler(DynamoDbClient dynamo) {
        this.dynamo = dynamo;
    }

    @Override
    public Void handleRequest(SQSEvent event, Context context) {
        for (SQSEvent.SQSMessage message : event.getRecords()) {
            Map.Entry<String, JsonNode> entry = parse(message.getBody());
            dynamo.putItem(request -> request
                    .tableName(TABLE_NAME)
                    .item(Map.of(
                            "id", AttributeValue.fromS(entry.getKey()),
                            "Value", AttributeValue.fromS(entry.getValue().textValue()))));
        }
        return null;
    }

    // The message must be a JSON object with exactly one string value
    private static Map.Entry<String, JsonNode> parse(String body) {
        try {
            JsonNode data = MAPPER.readTree(body);
            if (data.isObject() && data.size() == 1 && data.elements().next().isTextual()) {
                return data.fields().next();
            }
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Input data is not valid JSON", e);
        }
        throw new IllegalArgumentException("Input data not in the correct format");
    }
}
```

Khác với bản Python, bản này xử lý mọi message trong batch, nên vẫn đúng khi bạn tăng `BatchSize`. Constructor thứ hai cho phép truyền client giả khi viết unit test.

Trong `template.yaml`, đổi các thuộc tính sau của function, còn lại giữ nguyên:

```yaml
      CodeUri: .            # folder that contains pom.xml
      Handler: example.SqsToDynamoHandler::handleRequest
      Runtime: java21
      MemorySize: 512
      Timeout: 15
```

`pom.xml` cần bốn dependency: `aws-lambda-java-core`, `aws-lambda-java-events`, `software.amazon.awssdk:dynamodb` và `jackson-databind`. Lệnh `sam build` tự nhận ra `pom.xml` và build bằng Maven. `sam deploy` giữ nguyên.

## 6. Test ứng dụng đã deploy (tùy chọn)

**📘 Theo docs AWS**

Để xác nhận ứng dụng serverless đã deploy đúng, gửi một message chứa một cặp key value tới Amazon SQS queue và kiểm tra Lambda ghi một item vào DynamoDB table bằng các giá trị này.

**Để test ứng dụng serverless, làm theo:**

1. Mở trang [Queues](https://console.aws.amazon.com/sqs/v2/home#/queues) của Amazon SQS console và chọn queue mà AWS SAM tạo từ template. Tên có định dạng `sam-app-LambdaIaCQueue-xL87VeKsGiIo`.
2. Chọn **Send and receive messages** và dán JSON sau vào **Message body** trong phần **Send message**.

```JSON
{
    "myKey": "myValue"
}
```

3. Chọn **Send message**.

   Gửi message tới queue khiến Lambda invoke function qua event source mapping được định nghĩa trong AWS SAM template. Để xác nhận Lambda đã invoke function như mong đợi, xác nhận một item đã được thêm vào DynamoDB table.
4. Mở trang [Tables](https://console.aws.amazon.com/dynamodbv2#tables) của DynamoDB console và chọn table của bạn. Tên có định dạng `sam-app-LambdaIaCTable-CN0S66C0VLNV`.
5. Chọn **Explore table items**. Trong pane **Items returned**, bạn sẽ thấy một item có **id** `myKey` và **Value** `myValue`.

**💡 Giải thích thêm**

Tutorial không có bước dọn dẹp. Khi học xong, chạy `sam delete` để xóa stack, và xóa cả S3 bucket đã tạo ở mục 4.

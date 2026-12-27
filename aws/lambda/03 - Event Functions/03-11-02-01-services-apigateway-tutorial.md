# Tutorial: Using Lambda with API Gateway

> Nguồn: **AWS Lambda Developer Guide — Tutorial: Using Lambda with API Gateway**
> <https://docs.aws.amazon.com/lambda/latest/dg/services-apigateway-tutorial.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

> **Phần đã lược:** trang gốc có function code Node.js và Python (không có Java), cùng lệnh `curl` cho Linux/macOS và PowerShell. File này chỉ giữ code **Python** và lệnh **Linux/macOS**.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Tạo permissions policy](#1-tạo-permissions-policy)
2. [Tạo execution role](#2-tạo-execution-role)
3. [Tạo Lambda Event Function](#3-tạo-lambda-event-function)
4. [Test Event Function](#4-test-event-function)
5. [Tạo REST API bằng API Gateway](#5-tạo-rest-api-bằng-api-gateway)
6. [Tạo resource trên REST API](#6-tạo-resource-trên-rest-api)
7. [Tạo method HTTP POST](#7-tạo-method-http-post)
8. [Tạo DynamoDB table](#8-tạo-dynamodb-table)
9. [Test việc tích hợp API Gateway, Lambda và DynamoDB](#9-test-việc-tích-hợp-api-gateway-lambda-và-dynamodb)
10. [Deploy API](#10-deploy-api)
11. [Dùng curl để gọi Event Function qua HTTP request](#11-dùng-curl-để-gọi-event-function-qua-http-request)
12. [Dọn dẹp resource (tùy chọn)](#12-dọn-dẹp-resource-tùy-chọn)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Trong tutorial này, bạn tạo một REST API để gọi một Lambda Event Function bằng HTTP request. Lambda Event Function thực hiện các thao tác tạo, đọc, cập nhật và xóa (CRUD) trên một DynamoDB table. Function này được cung cấp để minh họa, nhưng bạn sẽ học cách cấu hình một API Gateway REST API gọi được bất kỳ Lambda Event Function nào.

![Các service và resource được dùng trong tutorial này.](https://docs.aws.amazon.com/lambda/latest/dg/images/APIG_tut_resources.png)

Dùng API Gateway cho người dùng một HTTP endpoint an toàn để gọi Lambda Event Function, và có thể giúp quản lý lượng lớn lời gọi tới function bằng cách throttle traffic, tự động kiểm tra và authorize các API call. API Gateway cũng cung cấp các cơ chế kiểm soát bảo mật linh hoạt bằng AWS Identity and Access Management (IAM) và Amazon Cognito. Điều này hữu ích cho các use case cần authorize trước khi gọi tới ứng dụng.

> **Mẹo**
>
> Lambda có hai cách gọi function qua HTTP endpoint: API Gateway và Lambda function URL. Nếu chưa chắc cách nào hợp với use case của bạn nhất, xem [Select a method to invoke your Lambda Event Function using an HTTP request](03-11-02-03-apig-http-invoke-decision.md).

Để hoàn thành tutorial này, bạn đi qua các giai đoạn sau:

1. Tạo và cấu hình một Lambda Event Function bằng Python hoặc Node.js để thực hiện các thao tác trên một DynamoDB table.
2. Tạo một REST API trong API Gateway để kết nối tới Lambda Event Function.
3. Tạo một DynamoDB table và test nó với Lambda Event Function trong console.
4. Deploy API và test toàn bộ thiết lập bằng curl trong terminal.

Khi hoàn thành các giai đoạn này, bạn biết cách dùng API Gateway để tạo một HTTP endpoint có thể gọi an toàn một Lambda Event Function ở mọi quy mô. Bạn cũng biết cách deploy API, và cách test nó trong console cũng như bằng cách gửi HTTP request từ terminal.

## 1. Tạo permissions policy

**📘 Theo docs AWS**

Trước khi tạo [execution role](03-23-01-00-lambda-intro-execution-role.md) cho Lambda Event Function, bạn cần tạo một permissions policy để cho function permission truy cập các AWS resource cần thiết. Trong tutorial này, policy cho phép Lambda thực hiện các thao tác CRUD trên một DynamoDB table và ghi vào Amazon CloudWatch Logs.

**Để tạo policy**

1. Mở [trang Policies](https://console.aws.amazon.com/iam/home#/policies) của IAM console.
2. Chọn **Create Policy**.
3. Chọn tab **JSON**, rồi dán custom policy sau vào JSON editor.

```json
{
  "Version":"2012-10-17",		 	 	 
  "Statement": [
    {
      "Sid": "Stmt1428341300017",
      "Action": [
        "dynamodb:DeleteItem",
        "dynamodb:GetItem",
        "dynamodb:PutItem",
        "dynamodb:Query",
        "dynamodb:Scan",
        "dynamodb:UpdateItem"
      ],
      "Effect": "Allow",
      "Resource": "*"
    },
    {
      "Sid": "",
      "Resource": "*",
      "Action": [
        "logs:CreateLogGroup",
        "logs:CreateLogStream",
        "logs:PutLogEvents"
      ],
      "Effect": "Allow"
    }
  ]
}
```

4. Chọn **Next: Tags**.
5. Chọn **Next: Review**.
6. Trong **Review policy**, với **Name** của policy, nhập **lambda-apigateway-policy**.
7. Chọn **Create policy**.

## 2. Tạo execution role

**📘 Theo docs AWS**

[Execution role](03-23-01-00-lambda-intro-execution-role.md) là một AWS Identity and Access Management (IAM) role cấp cho Lambda Event Function permission truy cập các AWS service và resource. Để function thực hiện được các thao tác trên DynamoDB table, bạn gắn permissions policy đã tạo ở bước trước.

**Để tạo execution role và gắn custom permissions policy**

1. Mở [trang Roles](https://console.aws.amazon.com/iam/home#/roles) của IAM console.
2. Chọn **Create role**.
3. Với loại trusted entity, chọn **AWS service**, rồi với use case, chọn **Lambda**.
4. Chọn **Next**.
5. Trong ô tìm kiếm policy, nhập **lambda-apigateway-policy**.
6. Trong kết quả tìm kiếm, chọn policy bạn đã tạo (`lambda-apigateway-policy`), rồi chọn **Next**.
7. Trong **Role details**, với **Role name**, nhập **lambda-apigateway-role**, rồi chọn **Create role**.

## 3. Tạo Lambda Event Function

**📘 Theo docs AWS**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console và chọn **Create Event Function**.
2. Chọn **Author from scratch**.
3. Với **Function name**, nhập `LambdaFunctionOverHttps`.
4. Với **Runtime**, chọn runtime Node.js hoặc Python mới nhất.
5. Trong **Permissions**, mở rộng **Change default execution role**.
6. Chọn **Use an existing role**, rồi chọn role **lambda-apigateway-role** bạn đã tạo trước đó.
7. Chọn **Create Event Function**.
8. Trong khung **Code source**, thay code mặc định bằng code Node.js hoặc Python sau.

**Ví dụ lambda\_function.py**

```python
import boto3

# Define the DynamoDB table that Lambda will connect to
table_name = "lambda-apigateway"

# Create the DynamoDB resource
dynamo = boto3.resource('dynamodb').Table(table_name)

# Define some functions to perform the CRUD operations
def create(payload):
    return dynamo.put_item(Item=payload['Item'])

def read(payload):
    return dynamo.get_item(Key=payload['Key'])

def update(payload):
    return dynamo.update_item(**{k: payload[k] for k in ['Key', 'UpdateExpression', 
    'ExpressionAttributeNames', 'ExpressionAttributeValues'] if k in payload})

def delete(payload):
    return dynamo.delete_item(Key=payload['Key'])

def echo(payload):
    return payload

operations = {
    'create': create,
    'read': read,
    'update': update,
    'delete': delete,
    'echo': echo,
}

def lambda_handler(event, context):
    '''Provide an event that contains the following keys:
      - operation: one of the operations in the operations dict below
      - payload: a JSON object containing parameters to pass to the 
        operation being performed
    '''
    
    operation = event['operation']
    payload = event['payload']
    
    if operation in operations:
        return operations[operation](payload)
        
    else:
        raise ValueError(f'Unrecognized operation "{operation}"')
```

> **Lưu ý**
>
> Trong ví dụ này, tên của DynamoDB table được định nghĩa bằng một biến trong function code. Trong ứng dụng thật, best practice là truyền tham số này qua environment variable và tránh hardcode tên table. Để biết thêm thông tin, xem [Using AWS Lambda environment variables](03-07-08-00-configuration-envvars.md).

9. Trong phần **DEPLOY**, chọn **Deploy** để cập nhật code của function:

   ![Nút Deploy trong code editor của Lambda console](https://docs.aws.amazon.com/lambda/latest/dg/images/getting-started-tutorial/deploy-console.png)

**💡 Giải thích thêm**

Function đọc hai field từ event: `operation` cho biết làm gì, `payload` là tham số cho việc đó.

| `operation` | Lệnh gọi DynamoDB | `payload` cần có |
| --- | --- | --- |
| `create` | `put_item` | `Item` |
| `read` | `get_item` | `Key` |
| `update` | `update_item` | `Key`, `UpdateExpression`, `ExpressionAttributeNames`, `ExpressionAttributeValues` |
| `delete` | `delete_item` | `Key` |
| `echo` | Không gọi | Gì cũng được, trả lại nguyên vẹn |

## 4. Test Event Function

**📘 Theo docs AWS**

Trước khi tích hợp function với API Gateway, hãy xác nhận bạn đã deploy function thành công. Dùng Lambda console để gửi một test event tới function.

1. Trên trang của function trong Lambda console, chọn tab **Test**.

   ![Tab Test của Lambda console.](https://docs.aws.amazon.com/lambda/latest/dg/images/test-tab.png)

2. Cuộn xuống phần **Event JSON** và thay event mặc định bằng nội dung sau. Event này khớp với cấu trúc mà Lambda Event Function mong đợi.

```json
{
    "operation": "echo",
    "payload": {
        "somekey1": "somevalue1",
        "somekey2": "somevalue2"
    }
}
```

3. Chọn **Test**.
4. Trong **Executing function: succeeded**, mở rộng **Details**. Bạn sẽ thấy response sau:

```
{
  "somekey1": "somevalue1",
  "somekey2": "somevalue2"
}
```

## 5. Tạo REST API bằng API Gateway

**📘 Theo docs AWS**

Ở bước này, bạn tạo API Gateway REST API dùng để gọi Lambda Event Function.

**Để tạo API**

1. Mở [API Gateway console](https://console.aws.amazon.com/apigateway).
2. Chọn **Create API**.
3. Trong ô **REST API**, chọn **Build**.
4. Trong **API details**, giữ nguyên lựa chọn **New API**, và với **API Name**, nhập **DynamoDBOperations**.
5. Chọn **Create API**.

## 6. Tạo resource trên REST API

**📘 Theo docs AWS**

Để thêm một HTTP method vào API, trước tiên bạn cần tạo một resource để method đó hoạt động trên. Ở đây bạn tạo resource để quản lý DynamoDB table.

**Để tạo resource**

1. Trong [API Gateway console](https://console.aws.amazon.com/apigateway), trên trang **Resources** của API, chọn **Create resource**.
2. Trong **Resource details**, với **Resource name**, nhập **DynamoDBManager**.
3. Chọn **Create Resource**.

## 7. Tạo method HTTP POST

**📘 Theo docs AWS**

Ở bước này, bạn tạo một method (`POST`) cho resource `DynamoDBManager`. Bạn liên kết method `POST` này với Lambda Event Function, để khi method nhận một HTTP request, API Gateway gọi Lambda Event Function của bạn.

> **Lưu ý**
>
> Cho mục đích của tutorial này, một HTTP method (`POST`) được dùng để gọi một Lambda Event Function duy nhất, thực hiện mọi thao tác trên DynamoDB table. Trong ứng dụng thật, best practice là dùng một Lambda Event Function và HTTP method khác nhau cho mỗi thao tác. Để biết thêm thông tin, xem [The Lambda monolith](https://serverlessland.com/content/service/lambda/guides/aws-lambda-operator-guide/monolith) trong Serverless Land.

**Để tạo method POST**

1. Trên trang **Resources** của API, đảm bảo resource `/DynamoDBManager` đang được chọn. Sau đó, trong khung **Methods**, chọn **Create method**.
2. Với **Method type**, chọn **POST**.
3. Với **Integration type**, giữ nguyên lựa chọn **Lambda function**.
4. Với **Lambda function**, chọn Amazon Resource Name (ARN) của function (`LambdaFunctionOverHttps`).
5. Chọn **Create method**.

## 8. Tạo DynamoDB table

**📘 Theo docs AWS**

Tạo một DynamoDB table rỗng để Lambda Event Function thực hiện các thao tác CRUD trên đó.

**Để tạo DynamoDB table**

1. Mở [trang Tables](https://console.aws.amazon.com/dynamodbv2#tables) của DynamoDB console.
2. Chọn **Create table**.
3. Trong **Table details**, làm như sau:
   1. Với **Table name**, nhập **lambda-apigateway**.
   2. Với **Partition key**, nhập **id**, và giữ kiểu dữ liệu là **String**.
4. Trong **Table settings**, giữ **Default settings**.
5. Chọn **Create table**.

## 9. Test việc tích hợp API Gateway, Lambda và DynamoDB

**📘 Theo docs AWS**

Giờ bạn đã sẵn sàng test việc tích hợp method của API Gateway với Lambda Event Function và DynamoDB table. Bằng API Gateway console, bạn gửi request trực tiếp tới method `POST` qua chức năng test của console. Ở bước này, trước tiên bạn dùng thao tác `create` để thêm một item mới vào DynamoDB table, rồi dùng thao tác `update` để sửa item đó.

**Test 1: Tạo item mới trong DynamoDB table**

1. Trong [API Gateway console](https://console.aws.amazon.com/apigateway), chọn API của bạn (`DynamoDBOperations`).
2. Chọn method **POST** bên dưới resource `DynamoDBManager`.
3. Chọn tab **Test**. Có thể bạn cần chọn nút mũi tên phải để hiện tab này.
4. Trong **Test method**, để trống **Query strings** và **Headers**. Với **Request body**, dán JSON sau:

```json
{
  "operation": "create",
  "payload": {
    "Item": {
      "id": "1234ABCD",
      "number": 5
    }
  }
}
```

5. Chọn **Test**.

   Kết quả hiển thị khi test xong phải có status `200`. Status code này cho biết thao tác `create` đã thành công.

   Để xác nhận, kiểm tra DynamoDB table giờ đã có item mới.

6. Mở [trang Tables](https://console.aws.amazon.com/dynamodbv2#tables) của DynamoDB console và chọn table `lambda-apigateway`.
7. Chọn **Explore table items**. Trong khung **Items returned**, bạn sẽ thấy một item có **id** là `1234ABCD` và **number** là `5`. Ví dụ:

   ![Item test có id 1234ABCD và number 5 đã được thêm vào DynamoDB table.](https://docs.aws.amazon.com/lambda/latest/dg/images/items-returned.png)

**Test 2: Cập nhật item trong DynamoDB table**

1. Trong [API Gateway console](https://console.aws.amazon.com/apigateway), quay lại tab **Test** của method POST.
2. Trong **Test method**, để trống **Query strings** và **Headers**. Với **Request body**, dán JSON sau:

```json
{
    "operation": "update",
    "payload": {
        "Key": {
            "id": "1234ABCD"
        },
        "UpdateExpression": "SET #num = :newNum",
        "ExpressionAttributeNames": {
            "#num": "number"
        },
        "ExpressionAttributeValues": {
            ":newNum": 10
        }
    }
}
```

3. Chọn **Test**.

   Kết quả hiển thị khi test xong phải có status `200`. Status code này cho biết thao tác `update` đã thành công.

   Để xác nhận, kiểm tra item trong DynamoDB table đã được sửa.

4. Mở [trang Tables](https://console.aws.amazon.com/dynamodbv2#tables) của DynamoDB console và chọn table `lambda-apigateway`.
5. Chọn **Explore table items**. Trong khung **Items returned**, bạn sẽ thấy một item có **id** là `1234ABCD` và **number** là `10`.

   ![Item test đã đổi number thành 10.](https://docs.aws.amazon.com/lambda/latest/dg/images/items-returned-2.png)

## 10. Deploy API

**📘 Theo docs AWS**

Để client gọi được API, bạn phải tạo một deployment và một stage gắn với nó. Một stage đại diện cho một snapshot của API, gồm các method và integration của nó.

**Để deploy API**

1. Mở trang **APIs** của [API Gateway console](https://console.aws.amazon.com/apigateway) và chọn API `DynamoDBOperations`.
2. Trên trang **Resources** của API, chọn **Deploy API**.
3. Với **Stage**, chọn **\*New stage\***, rồi với **Stage name**, nhập **test**.
4. Chọn **Deploy**.
5. Trong khung **Stage details**, sao chép **Invoke URL**. Bạn dùng nó ở bước tiếp theo để gọi function bằng HTTP request.

## 11. Dùng curl để gọi Event Function qua HTTP request

**📘 Theo docs AWS**

Giờ bạn có thể gọi Lambda Event Function bằng cách gửi một HTTP request tới API. Ở bước này, bạn tạo một item mới trong DynamoDB table, rồi thực hiện các thao tác đọc, cập nhật và xóa trên item đó.

**Để tạo một item trong DynamoDB table bằng curl**

1. Mở terminal hoặc command prompt trên máy của bạn và chạy lệnh `curl` sau, dùng invoke URL bạn đã sao chép ở bước trước. Lệnh này dùng các tùy chọn sau:
   - `-H`: Thêm một custom header vào request. Ở đây, nó chỉ định content type là JSON.
   - `-d`: Gửi dữ liệu trong request body. Tùy chọn này mặc định dùng method HTTP POST.

```bash
curl https://l8togsqxd8.execute-api.us-east-2.amazonaws.com/test/DynamoDBManager \
-H "Content-Type: application/json" \
-d '{"operation": "create", "payload": {"Item": {"id": "5678EFGH", "number": 15}}}'
```

   Nếu thao tác thành công, bạn sẽ thấy một response được trả về với HTTP status code 200.

2. Bạn cũng có thể dùng DynamoDB console để xác minh item mới đã có trong table bằng cách làm như sau:
   1. Mở [trang Tables](https://console.aws.amazon.com/dynamodbv2#tables) của DynamoDB console và chọn table `lambda-apigateway`.
   2. Chọn **Explore table items**. Trong khung **Items returned**, bạn sẽ thấy một item có **id** là `5678EFGH` và **number** là `15`.

**Để đọc item trong DynamoDB table bằng curl**

- Trong terminal hoặc command prompt, chạy lệnh `curl` sau để đọc giá trị của item bạn vừa tạo. Dùng invoke URL của bạn.

```bash
curl https://l8togsqxd8.execute-api.us-east-2.amazonaws.com/test/DynamoDBManager \
-H "Content-Type: application/json" \
-d '{"operation": "read", "payload": {"Key": {"id": "5678EFGH"}}}'
```

Bạn sẽ thấy output giống một trong các output sau, tùy bạn chọn function code Node.js hay Python (ở đây là output của Python):

```
{"Item":{"id":"5678EFGH","number":15},"ResponseMetadata":{"RequestId":"QNDJICE52E86B82VETR6RKBE5BVV4KQNSO5AEMVJF66Q9ASUAAJG",
"HTTPStatusCode":200,"HTTPHeaders":{"server":"Server","date":"Wed, 31 Jul 2024 00:37:01 GMT","content-type":"application/x-amz-json-1.0",
"content-length":"52","connection":"keep-alive","x-amzn-requestid":"QNDJICE52E86B82VETR6RKBE5BVV4KQNSO5AEMVJF66Q9ASUAAJG","x-amz-crc32":"2589610852"},
"RetryAttempts":0}}
```

**Để cập nhật item trong DynamoDB table bằng curl**

1. Trong terminal hoặc command prompt, chạy lệnh `curl` sau để cập nhật item bạn vừa tạo bằng cách đổi giá trị `number`. Dùng invoke URL của bạn.

```bash
curl https://l8togsqxd8.execute-api.us-east-2.amazonaws.com/test/DynamoDBManager \
-H "Content-Type: application/json" \
-d '{"operation": "update", "payload": {"Key": {"id": "5678EFGH"}, "UpdateExpression": "SET #num = :new_value", "ExpressionAttributeNames": {"#num": "number"}, "ExpressionAttributeValues": {":new_value": 42}}}'
```

2. Để xác nhận giá trị `number` của item đã được cập nhật, chạy lại một lệnh đọc:

```bash
curl https://l8togsqxd8.execute-api.us-east-2.amazonaws.com/test/DynamoDBManager \
-H "Content-Type: application/json" \
-d '{"operation": "read", "payload": {"Key": {"id": "5678EFGH"}}}'
```

**Để xóa item trong DynamoDB table bằng curl**

1. Trong terminal hoặc command prompt, chạy lệnh `curl` sau để xóa item bạn vừa tạo. Dùng invoke URL của bạn.

```bash
curl https://l8togsqxd8.execute-api.us-east-2.amazonaws.com/test/DynamoDBManager \
-H "Content-Type: application/json" \
-d '{"operation": "delete", "payload": {"Key": {"id": "5678EFGH"}}}'
```

2. Xác nhận thao tác xóa đã thành công. Trong khung **Items returned** ở trang **Explore items** của DynamoDB console, xác minh item có **id** `5678EFGH` không còn trong table.

**💡 Giải thích thêm**

Cả bốn thao tác đều gửi POST tới cùng một URL `/DynamoDBManager`. Thứ phân biệt chúng là field `operation` trong request body, không phải HTTP method. Đây chính là điểm mà lưu ý ở [phần 7](#7-tạo-method-http-post) nói không nên làm trong ứng dụng thật.

## 12. Dọn dẹp resource (tùy chọn)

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

**Để xóa API**

1. Mở [trang APIs](https://console.aws.amazon.com/apigateway/main/apis) của API Gateway console.
2. Chọn API bạn đã tạo.
3. Chọn **Actions**, **Delete**.
4. Chọn **Delete**.

**Để xóa DynamoDB table**

1. Mở [trang Tables](https://console.aws.amazon.com/dynamodbv2#tables) của DynamoDB console.
2. Chọn table bạn đã tạo.
3. Chọn **Delete**.
4. Nhập **delete** vào ô nhập.
5. Chọn **Delete table**.

Nếu gặp lỗi khi gọi function qua API Gateway, xem [Handling Lambda errors with an API Gateway API](03-11-02-02-services-apigateway-errors.md).

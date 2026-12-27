# Tutorial: Using AWS Lambda with Amazon DocumentDB Streams

> Nguồn: **AWS Lambda Developer Guide — Tutorial: Using AWS Lambda with Amazon DocumentDB Streams**
> <https://docs.aws.amazon.com/lambda/latest/dg/with-documentdb-tutorial.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

> **Phần đã lược:** trang gốc có function code cho .NET, Go, Java, JavaScript, TypeScript, PHP, Python, Ruby và Rust. File này giữ code **Java**, và giữ code **Python** vì các bước trên console của tutorial dùng Python.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Tạo Amazon DocumentDB cluster](#1-tạo-amazon-documentdb-cluster)
2. [Tạo secret trong Secrets Manager](#2-tạo-secret-trong-secrets-manager)
3. [Kết nối tới cluster](#3-kết-nối-tới-cluster)
4. [Kích hoạt change stream](#4-kích-hoạt-change-stream)
5. [Tạo interface VPC endpoint](#5-tạo-interface-vpc-endpoint)
6. [Tạo execution role](#6-tạo-execution-role)
7. [Tạo Lambda Event Function](#7-tạo-lambda-event-function)
8. [Tạo Lambda event source mapping](#8-tạo-lambda-event-source-mapping)
9. [Test Event Function](#9-test-event-function)
   - [9.1. Thêm một record](#91-thêm-một-record)
   - [9.2. Cập nhật một record](#92-cập-nhật-một-record)
   - [9.3. Xóa một record](#93-xóa-một-record)
10. [Xử lý sự cố](#10-xử-lý-sự-cố)
11. [Dọn dẹp resource](#11-dọn-dẹp-resource)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Trong tutorial này, bạn tạo một Lambda Event Function cơ bản tiêu thụ event từ một Amazon DocumentDB (with MongoDB compatibility) change stream. Để hoàn thành tutorial này, bạn đi qua các giai đoạn sau:

- Thiết lập Amazon DocumentDB cluster, kết nối tới nó, và kích hoạt change stream trên đó.
- Tạo Lambda Event Function, và cấu hình Amazon DocumentDB cluster làm event source cho function.
- Test thiết lập bằng cách thêm item vào Amazon DocumentDB database.

## 1. Tạo Amazon DocumentDB cluster

**📘 Theo docs AWS**

1. Mở [Amazon DocumentDB console](https://console.aws.amazon.com/docdb/home#). Trong **Clusters**, chọn **Create**.
2. Tạo một cluster với cấu hình sau:
   - Với **Cluster type**, chọn **Instance-based cluster**. Đây là tùy chọn mặc định.
   - Trong **Cluster configuration**, đảm bảo **Engine version** 5.0.0 được chọn. Đây là tùy chọn mặc định.
   - Trong **Instance configuration**:
     - Với **DB instance class**, chọn **Memory optimized classes**. Đây là tùy chọn mặc định.
     - Với **Number of regular replica instances**, chọn 1.
     - Với **Instance class**, dùng lựa chọn mặc định.
   - Trong **Authentication**, nhập username cho primary user, rồi chọn **Self managed**. Nhập password, rồi xác nhận lại.
   - Giữ mọi thiết lập mặc định khác.
3. Chọn **Create cluster**.

## 2. Tạo secret trong Secrets Manager

**📘 Theo docs AWS**

Trong khi Amazon DocumentDB đang tạo cluster, tạo một AWS Secrets Manager secret để lưu database credential. Bạn sẽ cung cấp secret này khi tạo Lambda event source mapping ở một bước sau.

**Để tạo secret trong Secrets Manager**

1. Mở [Secrets Manager](https://console.aws.amazon.com/secretsmanager/home#) console và chọn **Store a new secret**.
2. Với **Choose secret type**, chọn các tùy chọn sau:
   - Trong **Basic details**:
     - **Secret type**: Credentials for your Amazon DocumentDB database
     - Trong **Credentials**, nhập đúng username và password bạn đã dùng để tạo Amazon DocumentDB cluster.
     - **Database**: Chọn Amazon DocumentDB cluster của bạn.
     - Chọn **Next**.
3. Với **Configure secret**, chọn các tùy chọn sau:
   - **Secret name**: `DocumentDBSecret`
   - Chọn **Next**.
4. Chọn **Next**.
5. Chọn **Store**.
6. Làm mới console để xác minh bạn đã lưu thành công secret `DocumentDBSecret`.

Ghi lại **Secret ARN**. Bạn sẽ cần nó ở một bước sau.

## 3. Kết nối tới cluster

**📘 Theo docs AWS**

**Kết nối tới Amazon DocumentDB cluster bằng AWS CloudShell**

1. Trên Amazon DocumentDB management console, trong **Clusters**, tìm cluster bạn đã tạo. Chọn cluster bằng cách đánh dấu ô bên cạnh nó.
2. Chọn **Connect to cluster**. Màn hình CloudShell **Run command** xuất hiện.
3. Trong field **New environment name**, nhập một tên duy nhất, chẳng hạn "test", rồi chọn **Create and run**.
4. Khi được hỏi, nhập password. Khi dấu nhắc trở thành `rs0 [direct: primary] <env-name>>`, bạn đã kết nối thành công tới Amazon DocumentDB cluster.

## 4. Kích hoạt change stream

**📘 Theo docs AWS**

Trong tutorial này, bạn sẽ theo dõi các thay đổi ở collection `products` của database `docdbdemo` trong Amazon DocumentDB cluster. Bạn làm việc này bằng cách kích hoạt [change stream](https://docs.aws.amazon.com/documentdb/latest/developerguide/change_streams.html).

**Để tạo một database mới trong cluster**

1. Chạy lệnh sau để tạo một database mới tên `docdbdemo`:

```bash
use docdbdemo
```

2. Trong cửa sổ terminal, dùng lệnh sau để thêm một record vào `docdbdemo`:

```
db.products.insertOne({"hello":"world"})
```

   Bạn sẽ thấy output giống như sau:

```
{
  acknowledged: true,
  insertedId: ObjectId('67f85066ca526410fd531d59')
}
```

3. Tiếp theo, kích hoạt change stream trên collection `products` của database `docdbdemo` bằng lệnh sau:

```
db.adminCommand({modifyChangeStreams: 1,
    database: "docdbdemo",
    collection: "products", 
    enable: true});
```

   Bạn sẽ thấy output giống như sau:

```
{ "ok" : 1, "operationTime" : Timestamp(1680126165, 1) }
```

## 5. Tạo interface VPC endpoint

**📘 Theo docs AWS**

Tiếp theo, tạo các [interface VPC endpoint](https://docs.aws.amazon.com/vpc/latest/privatelink/create-interface-endpoint.html#create-interface-endpoint-aws) để đảm bảo Lambda và Secrets Manager (dùng ở phần sau để lưu credential truy cập cluster) kết nối được tới default VPC của bạn.

**Để tạo interface VPC endpoint**

1. Mở [VPC console](https://console.aws.amazon.com/vpc/home#). Ở menu bên trái, trong **Virtual private cloud**, chọn **Endpoints**.
2. Chọn **Create endpoint**. Tạo một endpoint với cấu hình sau:
   - Với **Name tag**, nhập `lambda-default-vpc`.
   - Với **Service category**, chọn AWS services.
   - Với **Services**, nhập `lambda` vào ô tìm kiếm. Chọn service có dạng `com.amazonaws.<region>.lambda`.
   - Với **VPC**, chọn VPC chứa Amazon DocumentDB cluster. Thường đây là [default VPC](https://docs.aws.amazon.com/vpc/latest/userguide/default-vpc.html).
   - Với **Subnets**, đánh dấu các ô bên cạnh từng Availability Zone. Chọn đúng subnet ID cho từng Availability Zone.
   - Với **IP address type**, chọn IPv4.
   - Với **Security groups**, chọn security group mà Amazon DocumentDB cluster dùng. Thường đây là security group `default`.
   - Giữ mọi thiết lập mặc định khác.
   - Chọn **Create endpoint**.
3. Chọn **Create endpoint** lần nữa. Tạo một endpoint với cấu hình sau:
   - Với **Name tag**, nhập `secretsmanager-default-vpc`.
   - Với **Service category**, chọn AWS services.
   - Với **Services**, nhập `secretsmanager` vào ô tìm kiếm. Chọn service có dạng `com.amazonaws.<region>.secretsmanager`.
   - Với **VPC**, chọn VPC chứa Amazon DocumentDB cluster. Thường đây là [default VPC](https://docs.aws.amazon.com/vpc/latest/userguide/default-vpc.html).
   - Với **Subnets**, đánh dấu các ô bên cạnh từng Availability Zone. Chọn đúng subnet ID cho từng Availability Zone.
   - Với **IP address type**, chọn IPv4.
   - Với **Security groups**, chọn security group mà Amazon DocumentDB cluster dùng. Thường đây là security group `default`.
   - Giữ mọi thiết lập mặc định khác.
   - Chọn **Create endpoint**.

Tới đây là xong phần thiết lập cluster của tutorial này.

**💡 Giải thích thêm**

Phần này chỉ tạo endpoint cho Lambda và Secrets Manager. Nhưng thông báo lỗi ở [phần 10](#10-xử-lý-sự-cố) nói VPC phải kết nối được cả tới **STS**. Nếu gặp lỗi kết nối đó, hãy kiểm tra thêm đường tới STS (ví dụ tạo một endpoint `com.amazonaws.<region>.sts` theo cùng cách).

## 6. Tạo execution role

**📘 Theo docs AWS**

Ở nhóm bước tiếp theo, bạn sẽ tạo Lambda Event Function. Trước tiên, bạn cần tạo execution role cho function permission truy cập cluster. Bạn làm việc này bằng cách tạo một IAM policy trước, rồi gắn policy này vào một IAM role.

**Để tạo IAM policy**

1. Mở [trang Policies](https://console.aws.amazon.com/iam/home#/policies) trong IAM console và chọn **Create policy**.
2. Chọn tab **JSON**. Trong policy sau, thay Secrets Manager resource ARN ở dòng cuối của statement bằng secret ARN bạn có trước đó, rồi sao chép policy vào editor.

```json
{
    "Version":"2012-10-17",		 	 	 
    "Statement": [
        {
            "Sid": "LambdaESMNetworkingAccess",
            "Effect": "Allow",
            "Action": [
                "ec2:CreateNetworkInterface",
                "ec2:DescribeNetworkInterfaces",
                "ec2:DescribeVpcs",
                "ec2:DeleteNetworkInterface",
                "ec2:DescribeSubnets",
                "ec2:DescribeSecurityGroups",
                "kms:Decrypt"
            ],
            "Resource": "*"
        },
        {
            "Sid": "LambdaDocDBESMAccess",
            "Effect": "Allow",
            "Action": [
                "rds:DescribeDBClusters",
                "rds:DescribeDBClusterParameters",
                "rds:DescribeDBSubnetGroups"
            ],
            "Resource": "*"
        },
        {
            "Sid": "LambdaDocDBESMGetSecretValueAccess",
            "Effect": "Allow",
            "Action": [
                "secretsmanager:GetSecretValue"
            ],
            "Resource": "arn:aws:secretsmanager:us-east-1:123456789012:secret:DocumentDBSecret"
        }
    ]
}
```

3. Chọn **Next: Tags**, rồi chọn **Next: Review**.
4. Với **Name**, nhập `AWSDocumentDBLambdaPolicy`.
5. Chọn **Create policy**.

**Để tạo IAM role**

1. Mở [trang Roles](https://console.aws.amazon.com/iam/home#/roles) trong IAM console và chọn **Create role**.
2. Với **Select trusted entity**, chọn các tùy chọn sau:
   - **Trusted entity type**: AWS service
   - **Service or use case**: Lambda
   - Chọn **Next**.
3. Với **Add permissions**, chọn policy `AWSDocumentDBLambdaPolicy` bạn vừa tạo, cùng với `AWSLambdaBasicExecutionRole` để cho function permission ghi vào Amazon CloudWatch Logs.
4. Chọn **Next**.
5. Với **Role name**, nhập `AWSDocumentDBLambdaExecutionRole`.
6. Chọn **Create role**.

## 7. Tạo Lambda Event Function

**📘 Theo docs AWS**

Tutorial này dùng runtime Python 3.14, nhưng chúng tôi cũng cung cấp các file code ví dụ cho runtime khác. Bạn có thể chọn tab trong ô sau để xem code cho runtime bạn quan tâm.

Code nhận một Amazon DocumentDB event đầu vào và xử lý message trong đó.

**Để tạo Lambda Event Function**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn **Create Event Function**.
3. Chọn **Author from scratch**
4. Trong **Basic information**, làm như sau:
   1. Với **Function name**, nhập `ProcessDocumentDBRecords`
   2. Với **Runtime**, chọn **Python 3.14**.
   3. Với **Architecture**, chọn **x86\_64**.
5. Trong tab **Change default execution role**, làm như sau:
   1. Mở rộng tab, rồi chọn **Use an existing role**.
   2. Chọn `AWSDocumentDBLambdaExecutionRole` bạn đã tạo trước đó.
6. Chọn **Create Event Function**.

**Để deploy code của Event Function**

1. Chọn tab **Python** trong ô sau và sao chép code.

**Java — SDK for Java 2.x**

Có nhiều hơn trên GitHub. Tìm ví dụ hoàn chỉnh và cách thiết lập, chạy nó trong repository [Serverless examples](https://github.com/aws-samples/serverless-snippets/tree/main/integration-docdb-to-lambda).

Tiêu thụ một Amazon DocumentDB event với Lambda bằng Java.

```java
import java.util.List;
import java.util.Map;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;

public class Example implements RequestHandler<Map<String, Object>, String> {

    @SuppressWarnings("unchecked")
    @Override
    public String handleRequest(Map<String, Object> event, Context context) {
        List<Map<String, Object>> events = (List<Map<String, Object>>) event.get("events");
        for (Map<String, Object> record : events) {
            Map<String, Object> eventData = (Map<String, Object>) record.get("event");
            processEventData(eventData);
        }

        return "OK";
    }

    @SuppressWarnings("unchecked")
    private void processEventData(Map<String, Object> eventData) {
        String operationType = (String) eventData.get("operationType");
        System.out.println("operationType: %s".formatted(operationType));

        Map<String, Object> ns = (Map<String, Object>) eventData.get("ns");

        String db = (String) ns.get("db");
        System.out.println("db: %s".formatted(db));
        String coll = (String) ns.get("coll");
        System.out.println("coll: %s".formatted(coll));

        Map<String, Object> fullDocument = (Map<String, Object>) eventData.get("fullDocument");
        System.out.println("fullDocument: %s".formatted(fullDocument));
    }

}
```

**Python — SDK for Python (Boto3)**

Có nhiều hơn trên GitHub. Tìm ví dụ hoàn chỉnh và cách thiết lập, chạy nó trong repository [Serverless examples](https://github.com/aws-samples/serverless-snippets/tree/main/integration-docdb-to-lambda).

Tiêu thụ một Amazon DocumentDB event với Lambda bằng Python.

```python
import json

def lambda_handler(event, context):
    for record in event.get('events', []):
        log_document_db_event(record)
    return 'OK'

def log_document_db_event(record):
    event_data = record.get('event', {})
    operation_type = event_data.get('operationType', 'Unknown')
    db = event_data.get('ns', {}).get('db', 'Unknown')
    collection = event_data.get('ns', {}).get('coll', 'Unknown')
    full_document = event_data.get('fullDocument', {})

    print(f"Operation type: {operation_type}")
    print(f"db: {db}")
    print(f"collection: {collection}")
    print("Full document:", json.dumps(full_document, indent=2))
```

2. Trong khung **Code source** trên Lambda console, dán code vào code editor, thay thế code mà Lambda đã tạo.
3. Trong phần **DEPLOY**, chọn **Deploy** để cập nhật code của function:

   ![Nút Deploy trong code editor của Lambda console](https://docs.aws.amazon.com/lambda/latest/dg/images/getting-started-tutorial/deploy-console.png)

**💡 Giải thích thêm**

Muốn dùng Java thay cho Python, bạn không dán code vào console được mà phải build và upload deployment package. Xem [Deploy Java Lambda Event Functions with .zip or JAR file archives](03-04-05-02-java-package.md).

Code Java nhận event dưới dạng `Map<String, Object>` và lấy từng lớp ra theo đúng cấu trúc JSON: `events` → `event` → `operationType`, `ns.db`, `ns.coll`, `fullDocument`. `"...".formatted(...)` cần Java 15 trở lên.

## 8. Tạo Lambda event source mapping

**📘 Theo docs AWS**

Tạo event source mapping để gắn Amazon DocumentDB change stream với Lambda Event Function. Sau khi bạn tạo event source mapping này, AWS Lambda lập tức bắt đầu poll stream.

**Để tạo event source mapping**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) trong Lambda console.
2. Chọn function `ProcessDocumentDBRecords` bạn đã tạo trước đó.
3. Chọn tab **Configuration**, rồi chọn **Triggers** ở menu bên trái.
4. Chọn **Add trigger**.
5. Trong **Trigger configuration**, với source, chọn **Amazon DocumentDB**.
6. Tạo event source mapping với cấu hình sau:
   - **Amazon DocumentDB cluster**: Chọn cluster bạn đã tạo trước đó.
   - **Database name**: docdbdemo
   - **Collection name**: products
   - **Batch size**: 1
   - **Starting position**: Latest
   - **Authentication**: BASIC\_AUTH
   - **Secrets Manager key**: Chọn secret cho Amazon DocumentDB cluster. Nó có tên giống như `rds!cluster-12345678-a6f0-52c0-b290-db4aga89274f`.
   - **Batch window**: 1
   - **Full document configuration**: UpdateLookup
7. Chọn **Add**. Việc tạo event source mapping có thể mất vài phút.

**💡 Giải thích thêm**

Nếu bạn làm đúng [phần 2](#2-tạo-secret-trong-secrets-manager), secret cần chọn ở **Secrets Manager key** tên là `DocumentDBSecret`, không phải tên dạng `rds!cluster-…` như bản gốc mô tả.

## 9. Test Event Function

**📘 Theo docs AWS**

Chờ event source mapping đạt trạng thái **Enabled**. Việc này có thể mất vài phút. Sau đó, test toàn bộ thiết lập từ đầu tới cuối bằng cách thêm, cập nhật và xóa các record trong database. Trước khi bắt đầu:

1. [Kết nối lại tới Amazon DocumentDB cluster](#3-kết-nối-tới-cluster) trong môi trường CloudShell của bạn.
2. Chạy lệnh sau để đảm bảo bạn đang dùng database `docdbdemo`:

```bash
use docdbdemo
```

### 9.1. Thêm một record

**📘 Theo docs AWS**

Thêm một record vào collection `products` của database `docdbdemo`:

```
db.products.insertOne({"name":"Pencil", "price": 1.00})
```

Xác minh function đã xử lý thành công event này bằng cách [kiểm tra CloudWatch Logs](03-10-02-03-02-monitoring-cloudwatchlogs-view.md). Bạn sẽ thấy một log entry như sau:

![CloudWatch log stream cho việc thêm record vào database.](https://docs.aws.amazon.com/lambda/latest/dg/images/documentdb-insert-log.png)

### 9.2. Cập nhật một record

**📘 Theo docs AWS**

Cập nhật record bạn vừa thêm bằng lệnh sau:

```
db.products.updateOne(
    { "name": "Pencil" },
    { $set: { "price": 0.50 }}
)
```

Xác minh function đã xử lý thành công event này bằng cách [kiểm tra CloudWatch Logs](03-10-02-03-02-monitoring-cloudwatchlogs-view.md). Bạn sẽ thấy một log entry như sau:

![CloudWatch log stream cho việc cập nhật record trong database.](https://docs.aws.amazon.com/lambda/latest/dg/images/documentdb-update-log.png)

### 9.3. Xóa một record

**📘 Theo docs AWS**

Xóa record bạn vừa cập nhật bằng lệnh sau:

```
db.products.deleteOne( { "name": "Pencil" } )
```

Xác minh function đã xử lý thành công event này bằng cách [kiểm tra CloudWatch Logs](03-10-02-03-02-monitoring-cloudwatchlogs-view.md). Bạn sẽ thấy một log entry như sau:

![CloudWatch log stream cho việc xóa record khỏi database.](https://docs.aws.amazon.com/lambda/latest/dg/images/documentdb-delete-log.png)

## 10. Xử lý sự cố

**📘 Theo docs AWS**

Nếu bạn không thấy database event nào trong CloudWatch log của function, kiểm tra các điểm sau:

- Đảm bảo Lambda event source mapping (còn gọi là trigger) đang ở trạng thái **Enabled**. Việc tạo event source mapping có thể mất vài phút.
- Nếu event source mapping đã **Enabled** nhưng bạn vẫn không thấy database event trong CloudWatch:
  - Đảm bảo **Database name** trong event source mapping được đặt là `docdbdemo`.

    ![Chi tiết Lambda event source mapping.](https://docs.aws.amazon.com/lambda/latest/dg/images/documentdb-trigger.png)

  - Kiểm tra field **Last processing result** của event source mapping xem có message sau không: "PROBLEM: Connection error. Your VPC must be able to connect to Lambda and STS, as well as Secrets Manager if authentication is required." Nếu thấy lỗi này, đảm bảo bạn đã [tạo các VPC interface endpoint cho Lambda và Secrets Manager](#5-tạo-interface-vpc-endpoint), và các endpoint dùng cùng VPC và subnet mà Amazon DocumentDB cluster dùng.

    ![Chi tiết Lambda event source mapping.](https://docs.aws.amazon.com/lambda/latest/dg/images/documentdb-lastprocessingresult.png)

## 11. Dọn dẹp resource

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

**Để xóa các VPC endpoint**

1. Mở [VPC console](https://console.aws.amazon.com/vpc/home#). Ở menu bên trái, trong **Virtual private cloud**, chọn **Endpoints**.
2. Chọn các endpoint bạn đã tạo.
3. Chọn **Actions**, **Delete VPC endpoints**.
4. Nhập **delete** vào ô nhập.
5. Chọn **Delete**.

**Để xóa Amazon DocumentDB cluster**

1. Mở [Amazon DocumentDB console](https://console.aws.amazon.com/docdb/home#).
2. Chọn Amazon DocumentDB cluster bạn đã tạo cho tutorial này, và tắt deletion protection.
3. Trong trang chính **Clusters**, chọn lại Amazon DocumentDB cluster của bạn.
4. Chọn **Actions**, **Delete**.
5. Với **Create final cluster snapshot**, chọn **No**.
6. Nhập **delete** vào ô nhập.
7. Chọn **Delete**.

**Để xóa secret trong Secrets Manager**

1. Mở [Secrets Manager](https://console.aws.amazon.com/secretsmanager/home#) console.
2. Chọn secret bạn đã tạo cho tutorial này.
3. Chọn **Actions**, **Delete secret**.
4. Chọn **Schedule deletion**.

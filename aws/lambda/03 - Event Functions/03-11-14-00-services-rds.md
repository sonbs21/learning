# Using AWS Lambda with Amazon RDS

> Nguồn: **AWS Lambda Developer Guide — Using AWS Lambda with Amazon RDS**
> <https://docs.aws.amazon.com/lambda/latest/dg/services-rds.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

> **Phần đã lược:** trang gốc có mẫu cấu hình kết nối cho Node.js, Python, Java, .NET, Go, Ruby, và function code cho .NET, Go, Java, JavaScript, TypeScript, PHP, Python, Ruby, Rust. File này chỉ giữ **Java**.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Cấu hình Event Function để làm việc với RDS resource](#1-cấu-hình-event-function-để-làm-việc-với-rds-resource)
   - [1.1. Permissions policy ví dụ](#11-permissions-policy-ví-dụ)
   - [1.2. Yêu cầu SSL/TLS cho kết nối Amazon RDS](#12-yêu-cầu-ssltls-cho-kết-nối-amazon-rds)
2. [Kết nối tới Amazon RDS database trong một Lambda Event Function](#2-kết-nối-tới-amazon-rds-database-trong-một-lambda-event-function)
3. [Xử lý event notification từ Amazon RDS](#3-xử-lý-event-notification-từ-amazon-rds)
4. [Tutorial đầy đủ về Lambda và Amazon RDS](#4-tutorial-đầy-đủ-về-lambda-và-amazon-rds)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể kết nối một Lambda Event Function tới một Amazon Relational Database Service (Amazon RDS) database trực tiếp hoặc qua Amazon RDS Proxy. Kết nối trực tiếp hữu ích trong các tình huống đơn giản, còn proxy được khuyến nghị cho production. Một database proxy quản lý một pool các kết nối database dùng chung, cho phép function đạt mức concurrency cao mà không làm cạn kết nối database.

Để giúp quyết định nên dùng Amazon RDS hay DynamoDB cho workload của bạn, xem [Select a database service for your Lambda-based applications](03-11-14-01-ddb-rds-database-decision.md).

Chúng tôi khuyến nghị dùng Amazon RDS Proxy cho các Lambda Event Function thường xuyên tạo kết nối database ngắn, hoặc mở và đóng số lượng lớn kết nối database. Để biết thêm thông tin, xem [Automatically connecting a Lambda function and a DB instance](https://docs.aws.amazon.com/AmazonRDS/latest/UserGuide/lambda-rds-connect.html) trong Amazon Relational Database Service Developer Guide.

> **Mẹo**
>
> Để nhanh chóng kết nối một Lambda Event Function tới một Amazon RDS database, bạn có thể dùng wizard hướng dẫn trong console. Để mở wizard, làm như sau:
>
> 1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
> 2. Chọn function bạn muốn kết nối tới database.
> 3. Trong tab **Configuration**, chọn **RDS databases**.
> 4. Chọn **Connect to RDS database**.
>
> Sau khi kết nối function tới một database, bạn có thể tạo proxy bằng cách chọn **Add proxy**.

**Các trang con**

- [Select a database service for your Lambda-based applications](03-11-14-01-ddb-rds-database-decision.md)

**💡 Giải thích thêm**

Mỗi execution environment thường giữ kết nối database riêng. Khi function scale lên nhiều environment cùng lúc, số kết nối tăng theo và có thể làm cạn giới hạn của database. RDS Proxy đứng giữa và cho chúng dùng chung một pool.

## 1. Cấu hình Event Function để làm việc với RDS resource

**📘 Theo docs AWS**

Trong Lambda console, bạn có thể cấp phát và cấu hình các Amazon RDS database instance và proxy resource. Bạn làm việc này bằng cách vào **RDS databases** trong tab **Configuration**. Bạn cũng có thể tạo và cấu hình kết nối tới Lambda Event Function trong Amazon RDS console. Khi cấu hình một RDS database instance để dùng với Lambda, lưu ý các tiêu chí sau:

- Để kết nối tới database, function phải nằm trong cùng Amazon VPC nơi database chạy.
- Bạn có thể dùng Amazon RDS database với engine MySQL, MariaDB, PostgreSQL hoặc Microsoft SQL Server.
- Bạn cũng có thể dùng Aurora DB cluster với engine MySQL hoặc PostgreSQL.
- Bạn cần cung cấp một Secrets Manager secret để authenticate với database.
- Một IAM role phải cấp permission dùng secret, và một trust policy phải cho phép Amazon RDS assume role đó.
- IAM principal dùng console để cấu hình Amazon RDS resource và kết nối nó với function phải có các permission sau:

### 1.1. Permissions policy ví dụ

**📘 Theo docs AWS**

> **Lưu ý**
>
> Bạn chỉ cần các permission của Amazon RDS Proxy nếu cấu hình Amazon RDS Proxy để quản lý một pool kết nối database.

```json
{
  "Version":"2012-10-17",		 	 	 
  "Statement": [
    {
      "Effect": "Allow",
      "Action": [
        "ec2:CreateSecurityGroup",
        "ec2:DescribeSecurityGroups",
        "ec2:DescribeSubnets",
        "ec2:DescribeVpcs",
        "ec2:AuthorizeSecurityGroupIngress",
        "ec2:AuthorizeSecurityGroupEgress",
        "ec2:RevokeSecurityGroupEgress",
        "ec2:CreateNetworkInterface",
        "ec2:DeleteNetworkInterface",
        "ec2:DescribeNetworkInterfaces"
      ],
      "Resource": "*"
    },
    {
      "Effect": "Allow",
      "Action": [
        "rds-db:connect",
        "rds:CreateDBProxy",
        "rds:CreateDBInstance",
        "rds:CreateDBSubnetGroup",
        "rds:DescribeDBClusters",
        "rds:DescribeDBInstances",
        "rds:DescribeDBSubnetGroups",
        "rds:DescribeDBProxies",
        "rds:DescribeDBProxyTargets",
        "rds:DescribeDBProxyTargetGroups",
        "rds:RegisterDBProxyTargets",
        "rds:ModifyDBInstance",
        "rds:ModifyDBProxy"
      ],
      "Resource": "*"
    },
    {
      "Effect": "Allow",
      "Action": [
        "lambda:CreateFunction",
        "lambda:ListFunctions",
        "lambda:UpdateFunctionConfiguration"
      ],
      "Resource": "*"
    },
    {
      "Effect": "Allow",
      "Action": [
        "iam:AttachRolePolicy",
        "iam:CreateRole",
        "iam:CreatePolicy"
      ],
      "Resource": "*"
    },
    {
      "Effect": "Allow",
      "Action": [
        "secretsmanager:GetResourcePolicy",
        "secretsmanager:GetSecretValue",
        "secretsmanager:DescribeSecret",
        "secretsmanager:ListSecretVersionIds",
        "secretsmanager:CreateSecret"
      ],
      "Resource": "*"
    }
  ]
}
```

Amazon RDS tính phí proxy theo giờ dựa trên kích thước database instance, xem [RDS Proxy pricing](https://aws.amazon.com/rds/proxy/pricing/) để biết chi tiết. Để biết thêm thông tin chung về kết nối proxy, xem [Using Amazon RDS Proxy](https://docs.aws.amazon.com/AmazonRDS/latest/UserGuide/rds-proxy.html) trong Amazon RDS User Guide.

### 1.2. Yêu cầu SSL/TLS cho kết nối Amazon RDS

**📘 Theo docs AWS**

Để tạo kết nối SSL/TLS an toàn tới một Amazon RDS database instance, Lambda Event Function phải xác minh danh tính của database server bằng một certificate đáng tin cậy. Lambda xử lý các certificate này khác nhau tùy loại deployment package:

- [.zip file archive](03-07-01-00-configuration-function-zip.md): Cách xử lý certificate khác nhau theo runtime:
  - **Node.js 18 trở về trước**: Lambda tự động có sẵn các CA certificate và RDS certificate.
  - **Node.js 20 trở về sau**: Lambda không còn mặc định nạp thêm CA certificate. Đặt environment variable `NODE_EXTRA_CA_CERTS` thành `/var/runtime/ca-cert.pem`.

  Có thể mất tới 4 tuần để Amazon RDS certificate cho các AWS Region mới được thêm vào các Lambda managed runtime.
- [Container image](03-07-02-images-create.md): AWS base image chỉ có CA certificate. Nếu function kết nối tới một Amazon RDS database instance, bạn phải đưa các certificate phù hợp vào container image. Trong Dockerfile, tải [certificate bundle tương ứng với AWS Region nơi bạn host database](https://docs.aws.amazon.com/AmazonRDS/latest/UserGuide/UsingWithRDS.SSL.html#UsingWithRDS.SSL.CertificatesDownload). Ví dụ:

```
RUN curl https://truststore.pki.rds.amazonaws.com/us-east-1/us-east-1-bundle.pem -o /us-east-1-bundle.pem
```

Lệnh này tải Amazon RDS certificate bundle và lưu nó ở đường dẫn tuyệt đối `/us-east-1-bundle.pem` trong thư mục root của container. Khi cấu hình kết nối database trong function code, bạn phải tham chiếu đúng đường dẫn này. Ví dụ:

**Java**

Với các function Java dùng kết nối JDBC, connection string phải có:

- `useSSL=true`
- `requireSSL=true`
- Một tham số `sslCA` trỏ tới vị trí của Amazon RDS certificate trong container image

**Ví dụ Java connection string cho OCI function**

```java
// Define connection string
String connectionString = String.format("jdbc:mysql://%s:%s/%s?useSSL=true&requireSSL=true&sslCA=/us-east-1-bundle.pem", // Path to the certificate in container
        System.getenv("ProxyHostName"),
        System.getenv("Port"),
        System.getenv("DBName"));
```

**💡 Giải thích thêm**

Nếu driver bạn dùng là **MySQL Connector/J**, cách cấu hình certificate như trên không khớp với driver này:

- Nó lấy CA certificate từ property `trustCertificateKeyStoreUrl`, và file phải là Java keystore (JKS hoặc PKCS12), không phải file `.pem` thô.
- Nó chỉ xác minh certificate của server khi `sslMode` là `VERIFY_CA` hoặc `VERIFY_IDENTITY`.

Khi đó, bạn import file `.pem` vào một keystore bằng `keytool -importcert`, rồi trỏ `trustCertificateKeyStoreUrl` tới keystore. Lưu ý mỗi lần chạy, `keytool` chỉ import một certificate, còn file bundle có thể chứa nhiều certificate. Hãy kiểm tra tài liệu của driver và phiên bản bạn đang dùng.

## 2. Kết nối tới Amazon RDS database trong một Lambda Event Function

**📘 Theo docs AWS**

Các ví dụ code sau cho thấy cách viết một Lambda Event Function kết nối tới một Amazon RDS database. Function thực hiện một database request đơn giản và trả về kết quả.

> **Lưu ý**
>
> Các ví dụ code này chỉ đúng cho [.zip deployment package](03-07-01-00-configuration-function-zip.md). Nếu bạn deploy function bằng [container image](03-07-02-images-create.md), bạn phải chỉ định file Amazon RDS certificate trong function code, như giải thích ở [phần trước](#12-yêu-cầu-ssltls-cho-kết-nối-amazon-rds).

**Java — SDK for Java 2.x**

Có nhiều hơn trên GitHub. Tìm ví dụ hoàn chỉnh và cách thiết lập, chạy nó trong repository [Serverless examples](https://github.com/aws-samples/serverless-snippets/tree/main/lambda-function-connect-rds-iam).

Kết nối tới một Amazon RDS database trong Lambda function bằng Java.

```java
import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.rdsdata.RdsDataClient;
import software.amazon.awssdk.services.rdsdata.model.ExecuteStatementRequest;
import software.amazon.awssdk.services.rdsdata.model.ExecuteStatementResponse;
import software.amazon.awssdk.services.rdsdata.model.Field;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class RdsLambdaHandler implements RequestHandler<APIGatewayProxyRequestEvent, APIGatewayProxyResponseEvent> {

    @Override
    public APIGatewayProxyResponseEvent handleRequest(APIGatewayProxyRequestEvent event, Context context) {
        APIGatewayProxyResponseEvent response = new APIGatewayProxyResponseEvent();

        try {
            // Obtain auth token
            String token = createAuthToken();

            // Define connection configuration
            String connectionString = String.format("jdbc:mysql://%s:%s/%s?useSSL=true&requireSSL=true",
                    System.getenv("ProxyHostName"),
                    System.getenv("Port"),
                    System.getenv("DBName"));

            // Establish a connection to the database
            try (Connection connection = DriverManager.getConnection(connectionString, System.getenv("DBUserName"), token);
                 PreparedStatement statement = connection.prepareStatement("SELECT ? + ? AS sum")) {

                statement.setInt(1, 3);
                statement.setInt(2, 2);

                try (ResultSet resultSet = statement.executeQuery()) {
                    if (resultSet.next()) {
                        int sum = resultSet.getInt("sum");
                        response.setStatusCode(200);
                        response.setBody("The selected sum is: " + sum);
                    }
                }
            }

        } catch (Exception e) {
            response.setStatusCode(500);
            response.setBody("Error: " + e.getMessage());
        }

        return response;
    }

    private String createAuthToken() {
        // Create RDS Data Service client
        RdsDataClient rdsDataClient = RdsDataClient.builder()
                .region(Region.of(System.getenv("AWS_REGION")))
                .credentialsProvider(DefaultCredentialsProvider.create())
                .build();

        // Define authentication request
        ExecuteStatementRequest request = ExecuteStatementRequest.builder()
                .resourceArn(System.getenv("ProxyHostName"))
                .secretArn(System.getenv("DBUserName"))
                .database(System.getenv("DBName"))
                .sql("SELECT 'RDS IAM Authentication'")
                .build();

        // Execute request and obtain authentication token
        ExecuteStatementResponse response = rdsDataClient.executeStatement(request);
        Field tokenField = response.records().get(0).get(0);

        return tokenField.stringValue();
    }
}
```

**💡 Giải thích thêm**

Ý tưởng của code: thay vì dùng mật khẩu cố định, function lấy một token tạm thời rồi dùng nó làm mật khẩu khi mở kết nối JDBC.

**Cẩn thận: method `createAuthToken()` trong mẫu này không tạo ra IAM token.** Nó gọi RDS Data API để chạy câu SQL `SELECT 'RDS IAM Authentication'`, và truyền hostname vào chỗ cần ARN (`resourceArn`), truyền tên user vào chỗ cần ARN của secret (`secretArn`). Kể cả khi câu SQL chạy được, kết quả chỉ là chuỗi `RDS IAM Authentication`, không phải token.

Trong AWS SDK for Java 2.x, method đúng là `RdsUtilities.generateAuthenticationToken` (thuộc module `rds`, không phải `rdsdata`):

```java
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.rds.RdsUtilities;

private String createAuthToken() {
    RdsUtilities utilities = RdsUtilities.builder()
            .region(Region.of(System.getenv("AWS_REGION")))
            .credentialsProvider(DefaultCredentialsProvider.create())
            .build();

    return utilities.generateAuthenticationToken(builder -> builder
            .hostname(System.getenv("ProxyHostName"))
            .port(Integer.parseInt(System.getenv("Port")))
            .username(System.getenv("DBUserName")));
}
```

Token này có hiệu lực 15 phút, và được ký ngay trong function chứ không gọi qua mạng. Đoạn sửa này chưa được chạy với database thật.

## 3. Xử lý event notification từ Amazon RDS

**📘 Theo docs AWS**

Bạn có thể dùng Lambda để xử lý event notification từ một Amazon RDS database. Amazon RDS gửi notification tới một Amazon Simple Notification Service (Amazon SNS) topic, và bạn có thể cấu hình topic này để gọi một Lambda Event Function. Amazon SNS bọc message từ Amazon RDS trong event document riêng của nó và gửi tới function.

Để biết thêm thông tin về cách cấu hình Amazon RDS database gửi notification, xem [Using Amazon RDS event notifications](https://docs.aws.amazon.com/AmazonRDS/latest/UserGuide/USER_Events.html).

**Ví dụ Amazon RDS message trong một Amazon SNS event**

```
{
        "Records": [
          {
            "EventVersion": "1.0",
            "EventSubscriptionArn": "arn:aws:sns:us-east-2:123456789012:rds-lambda:21be56ed-a058-49f5-8c98-aedd2564c486",
            "EventSource": "aws:sns",
            "Sns": {
              "SignatureVersion": "1",
              "Timestamp": "2023-01-02T12:45:07.000Z",
              "Signature": "tcc6faL2yUC6dgZdmrwh1Y4cGa/ebXEkAi6RibDsvpi+tE/1+82j...65r==",
              "SigningCertUrl": "https://sns.us-east-2.amazonaws.com/SimpleNotificationService-ac565b8b1a6c5d002d285f9598aa1d9b.pem",
              "MessageId": "95df01b4-ee98-5cb9-9903-4c221d41eb5e",
              "Message": "{\"Event Source\":\"db-instance\",\"Event Time\":\"2023-01-02 12:45:06.000\",\"Identifier Link\":\"https://console.aws.amazon.com/rds/home?region=eu-west-1#dbinstance:id=dbinstanceid\",\"Source ID\":\"dbinstanceid\",\"Event ID\":\"http://docs.amazonwebservices.com/AmazonRDS/latest/UserGuide/USER_Events.html#RDS-EVENT-0002\",\"Event Message\":\"Finished DB Instance backup\"}",
              "MessageAttributes": {},
              "Type": "Notification",
              "UnsubscribeUrl": "https://sns.us-east-2.amazonaws.com/?Action=Unsubscribe&amp;SubscriptionArn=arn:aws:sns:us-east-2:123456789012:test-lambda:21be56ed-a058-49f5-8c98-aedd2564c486",
              "TopicArn":"arn:aws:sns:us-east-2:123456789012:sns-lambda",
              "Subject": "RDS Notification Message"
            }
          }
        ]
      }
```

**💡 Giải thích thêm**

Nội dung từ RDS nằm trong `Records[].Sns.Message`, dưới dạng một **chuỗi** JSON. Function phải parse chuỗi này thêm một lần nữa để lấy được các field như `Event Message`.

## 4. Tutorial đầy đủ về Lambda và Amazon RDS

**📘 Theo docs AWS**

- [Using a Lambda function to access an Amazon RDS database](https://docs.aws.amazon.com/AmazonRDS/latest/UserGuide/rds-lambda-tutorial.html) – Từ Amazon RDS User Guide, tìm hiểu cách dùng Lambda Event Function để ghi dữ liệu vào một Amazon RDS database qua Amazon RDS Proxy. Lambda Event Function đọc record từ một Amazon SQS queue và ghi item mới vào một table trong database mỗi khi có message được thêm vào.

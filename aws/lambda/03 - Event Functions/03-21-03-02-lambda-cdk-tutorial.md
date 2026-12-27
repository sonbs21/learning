# Deploying Event Functions with AWS CDK

> Nguồn: **AWS Lambda Developer Guide — Deploying Event Functions with AWS CDK**
> <https://docs.aws.amazon.com/lambda/latest/dg/lambda-cdk-tutorial.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

> **Phần đã lược:** các tab JavaScript, TypeScript, Python, C# và Go ở bước 1, bước 2 và phần các bước tiếp theo.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Điều kiện cần](#1-điều-kiện-cần)
2. [Bước 1: Thiết lập project AWS CDK](#2-bước-1-thiết-lập-project-aws-cdk)
3. [Bước 2: Định nghĩa AWS CDK stack](#3-bước-2-định-nghĩa-aws-cdk-stack)
4. [Bước 3: Tạo code Event Function](#4-bước-3-tạo-code-event-function)
5. [Bước 4: Deploy AWS CDK stack](#5-bước-4-deploy-aws-cdk-stack)
6. [Bước 5: Test function](#6-bước-5-test-function)
7. [Bước 6: Dọn dẹp tài nguyên](#7-bước-6-dọn-dẹp-tài-nguyên)
8. [Các bước tiếp theo](#8-các-bước-tiếp-theo)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

AWS Cloud Development Kit (AWS CDK) là một framework infrastructure as code (IaC) mà bạn có thể dùng để định nghĩa hạ tầng cloud AWS bằng ngôn ngữ lập trình bạn chọn. Để định nghĩa hạ tầng cloud của riêng mình, trước tiên bạn viết một app (bằng một trong các ngôn ngữ CDK hỗ trợ) chứa một hoặc nhiều stack. Sau đó, bạn synthesize nó thành một CloudFormation template và deploy tài nguyên lên AWS account. Làm theo các bước trong chủ đề này để deploy một Lambda Event Function trả về một event từ một Amazon API Gateway endpoint.

AWS Construct Library, đi kèm CDK, cung cấp các module bạn có thể dùng để mô hình hóa các tài nguyên mà AWS service cung cấp. Với các service phổ biến, thư viện cung cấp các construct chọn lọc với giá trị mặc định thông minh và các thực hành tốt nhất. Bạn có thể dùng module [aws_lambda](https://docs.aws.amazon.com/cdk/api/v2/docs/aws-cdk-lib.aws_lambda-readme.html) để định nghĩa function và các tài nguyên hỗ trợ chỉ với vài dòng code.

**💡 Giải thích thêm**

| Khái niệm | Nghĩa |
| --- | --- |
| Construct | Một khối dựng sẵn, ví dụ `Function` hay `LambdaRestApi` |
| Stack | Một nhóm construct, deploy và xóa cùng nhau |
| App | Chương trình chứa các stack |
| Synthesize | Chạy chương trình để sinh ra CloudFormation template |

## 1. Điều kiện cần

**📘 Theo docs AWS**

Trước khi bắt đầu tutorial này, cài AWS CDK bằng cách chạy lệnh sau.

```
npm install -g aws-cdk
```

**💡 Giải thích thêm**

CDK CLI cần Node.js, kể cả khi bạn viết stack bằng Java. Với Java, bạn cần thêm JDK và Maven.

Nếu account và Region của bạn chưa dùng CDK bao giờ, hãy chạy `cdk bootstrap` một lần trước khi deploy. Lệnh này tạo S3 bucket và các role mà CDK dùng để upload code.

## 2. Bước 1: Thiết lập project AWS CDK

**📘 Theo docs AWS**

Tạo một thư mục cho AWS CDK app mới và khởi tạo project.

```
mkdir hello-lambda
cd hello-lambda
cdk init --language java
```

Import project Maven này vào Java integrated development environment (IDE) của bạn. Ví dụ, trong Eclipse, chọn **File**, **Import**, **Maven**, **Existing Maven Projects**.

> **Lưu ý**
>
> Template ứng dụng của AWS CDK dùng tên thư mục project để sinh tên cho các file nguồn và class. Trong ví dụ này, thư mục tên là `hello-lambda`. Nếu bạn dùng tên thư mục project khác, app của bạn sẽ không khớp với hướng dẫn này.

AWS CDK v2 có các construct ổn định cho mọi AWS service trong một package duy nhất tên `aws-cdk-lib`. Package này được cài làm dependency khi bạn khởi tạo project. Khi làm việc với một số ngôn ngữ lập trình, package được cài khi bạn build project lần đầu.

## 3. Bước 2: Định nghĩa AWS CDK stack

**📘 Theo docs AWS**

Một CDK *stack* là một tập hợp gồm một hoặc nhiều construct, định nghĩa các tài nguyên AWS. Mỗi CDK stack biểu diễn một CloudFormation stack trong CDK app.

Để định nghĩa CDK stack, làm theo hướng dẫn cho ngôn ngữ lập trình bạn dùng. Stack này định nghĩa những thứ sau:

- Logical name của function: `MyFunction`
- Vị trí của code function, được chỉ định trong thuộc tính `code`. Để biết thêm thông tin, xem [Handler code](https://docs.aws.amazon.com/cdk/api/v2/docs/aws-cdk-lib.aws_lambda-readme.html#handler-code) trong *AWS Cloud Development Kit (AWS CDK) API Reference*.
- Logical name của REST API: `HelloApi`
- Logical name của API Gateway endpoint: `ApiGwEndpoint`

Lưu ý rằng mọi CDK stack trong tutorial này dùng [runtime](03-05-00-lambda-runtimes.md) Node.js cho Lambda function. Bạn có thể dùng ngôn ngữ lập trình khác nhau cho CDK stack và Lambda function để tận dụng thế mạnh của từng ngôn ngữ. Ví dụ, bạn có thể dùng TypeScript cho CDK stack để có lợi ích của static typing cho code hạ tầng. Bạn có thể dùng JavaScript cho Lambda function để tận dụng sự linh hoạt và tốc độ phát triển nhanh của một ngôn ngữ dynamic typing.

Mở file `/hello-lambda/src/main/java/com/myorg/HelloLambdaStack.java` và thay nội dung bằng đoạn sau.

```java
package com.myorg;

import software.constructs.Construct;
import software.amazon.awscdk.Stack;
import software.amazon.awscdk.StackProps;
import software.amazon.awscdk.services.apigateway.LambdaRestApi;
import software.amazon.awscdk.services.lambda.Function;

public class HelloLambdaStack extends Stack {
    public HelloLambdaStack(final Construct scope, final String id) {
        this(scope, id, null);
    }

    public HelloLambdaStack(final Construct scope, final String id, final StackProps props) {
        super(scope, id, props);

        Function hello = Function.Builder.create(this, "MyFunction")
                            .runtime(software.amazon.awscdk.services.lambda.Runtime.NODEJS_LATEST)
                            .code(software.amazon.awscdk.services.lambda.Code.fromAsset("lib/lambda-handler"))
                            .handler("index.handler")
                            .build();

        LambdaRestApi api = LambdaRestApi.Builder.create(this, "ApiGwEndpoint")
                                .restApiName("HelloApi")
                                .handler(hello)
                                .build();

    }
}
```

**💡 Giải thích thêm**

Mẫu trên viết stack bằng Java nhưng function lại chạy Node.js. Nếu muốn cả function cũng là Java, dùng stack sau:

```java
package com.myorg;

import software.amazon.awscdk.Duration;
import software.amazon.awscdk.Stack;
import software.amazon.awscdk.StackProps;
import software.amazon.awscdk.services.apigateway.LambdaRestApi;
import software.amazon.awscdk.services.lambda.Code;
import software.amazon.awscdk.services.lambda.Function;
import software.amazon.awscdk.services.lambda.Runtime;
import software.constructs.Construct;

public class HelloLambdaStack extends Stack {

    public HelloLambdaStack(final Construct scope, final String id, final StackProps props) {
        super(scope, id, props);

        Function hello = Function.Builder.create(this, "MyFunction")
                .runtime(Runtime.JAVA_21)
                .code(Code.fromAsset("lambda/target/lambda-1.0.jar"))
                .handler("example.HelloHandler::handleRequest")
                .memorySize(512)
                .timeout(Duration.seconds(15))
                .build();

        LambdaRestApi.Builder.create(this, "ApiGwEndpoint")
                .restApiName("HelloApi")
                .handler(hello)
                .build();
    }
}
```

Constructor của stack này cần ba tham số, nên file `HelloLambdaApp.java` phải truyền cả `StackProps`, ví dụ `StackProps.builder().build()`.

## 4. Bước 3: Tạo code Event Function

**📘 Theo docs AWS**

1. Từ thư mục gốc của project (`hello-lambda`), tạo thư mục `/lib/lambda-handler` cho code Lambda function. Thư mục này được chỉ định trong thuộc tính `code` của AWS CDK stack.
2. Tạo một file mới tên `index.js` trong thư mục `/lib/lambda-handler`. Dán code sau vào file. Function trích một số thuộc tính nhất định từ API request và trả về chúng dưới dạng JSON response.

```javascript
exports.handler = async (event) => {
  // Extract specific properties from the event object
  const { resource, path, httpMethod, headers, queryStringParameters, body } = event;
  const response = {
    resource,
    path,
    httpMethod,
    headers,
    queryStringParameters,
    body,
  };
  return {
    body: JSON.stringify(response, null, 2),
    statusCode: 200,
  };
};
```

**💡 Giải thích thêm**

Với bản Java, tạo một project Maven riêng trong thư mục `lambda/` (artifact `lambda`, phiên bản `1.0`) với handler sau. Project cần `aws-lambda-java-core`, `aws-lambda-java-events`, và plugin Maven Shade để đóng gói dependency vào JAR:

```java
package example;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;

public class HelloHandler
        implements RequestHandler<APIGatewayProxyRequestEvent, APIGatewayProxyResponseEvent> {

    @Override
    public APIGatewayProxyResponseEvent handleRequest(APIGatewayProxyRequestEvent event, Context context) {
        return new APIGatewayProxyResponseEvent()
                .withStatusCode(200)
                .withBody("Hello from Java: " + event.getHttpMethod() + " " + event.getPath());
    }
}
```

Build JAR trước mỗi lần `cdk synth` hoặc `cdk deploy`, vì CDK chỉ upload file có sẵn chứ không tự build:

```bash
mvn -f lambda/pom.xml clean package
```

## 5. Bước 4: Deploy AWS CDK stack

**📘 Theo docs AWS**

1. Từ thư mục gốc của project, chạy lệnh [cdk synth](https://docs.aws.amazon.com/cdk/v2/guide/ref-cli-cmd-synth.html):

```
cdk synth
```

   Lệnh này synthesize một AWS CloudFormation template từ CDK stack. Template là một file YAML dài khoảng 400 dòng, tương tự như sau.

> **Lưu ý**
>
> Nếu bạn gặp lỗi sau, hãy đảm bảo bạn đang ở thư mục gốc của project.

```
--app is required either in command-line, in cdk.json or in ~/.cdk.json
```

   **Ví dụ CloudFormation template**

```yaml
Resources:
  MyFunctionServiceRole3C357FF2:
    Type: AWS::IAM::Role
    Properties:
      AssumeRolePolicyDocument:
        Statement:
          - Action: sts:AssumeRole
            Effect: Allow
            Principal:
              Service: lambda.amazonaws.com
        Version: "2012-10-17"		 	 	 
      ManagedPolicyArns:
        - Fn::Join:
            - ""
            - - "arn:"
              - Ref: AWS::Partition
              - :iam::aws:policy/service-role/AWSLambdaBasicExecutionRole
    Metadata:
      aws:cdk:path: HelloLambdaStack/MyFunction/ServiceRole/Resource
  MyFunction1BAA52E7:
    Type: AWS::Lambda::Function
    Properties:
      Code:
        S3Bucket:
          Fn::Sub: cdk-hnb659fds-assets-${AWS::AccountId}-${AWS::Region}
        S3Key: ab1111111cd32708dc4b83e81a21c296d607ff2cdef00f1d7f48338782f92l3901.zip
      Handler: index.handler
      Role:
        Fn::GetAtt:
          - MyFunctionServiceRole3C357FF2
          - Arn
      Runtime: nodejs24.x
      ...
```

2. Chạy lệnh [cdk deploy](https://docs.aws.amazon.com/cdk/v2/guide/ref-cli-cmd-deploy.html):

```
cdk deploy
```

   Chờ trong khi tài nguyên được tạo. Output cuối cùng có URL của API Gateway endpoint. Ví dụ:

```
Outputs:
HelloLambdaStack.ApiGwEndpoint77F417B1 = https://abcd1234.execute-api.us-east-1.amazonaws.com/prod/
```

## 6. Bước 5: Test function

**📘 Theo docs AWS**

Để invoke Lambda function, sao chép API Gateway endpoint và dán vào trình duyệt web hoặc chạy một lệnh `curl`:

```
curl -s https://abcd1234.execute-api.us-east-1.amazonaws.com/prod/
```

Response là biểu diễn JSON của một số thuộc tính được chọn từ đối tượng event gốc, chứa thông tin về request gửi tới API Gateway endpoint. Ví dụ:

```json
{
  "resource": "/",
  "path": "/",
  "httpMethod": "GET",
  "headers": {
    "Accept": "text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,image/apng,*/*;q=0.8,application/signed-exchange;v=b3;q=0.7",
    "Accept-Encoding": "gzip, deflate, br, zstd",
    "Accept-Language": "en-US,en;q=0.9",
    "CloudFront-Forwarded-Proto": "https",
    "CloudFront-Is-Desktop-Viewer": "true",
    "CloudFront-Is-Mobile-Viewer": "false",
    "CloudFront-Is-SmartTV-Viewer": "false",
    "CloudFront-Is-Tablet-Viewer": "false",
    "CloudFront-Viewer-ASN": "16509",
    "CloudFront-Viewer-Country": "US",
    "Host": "abcd1234.execute-api.us-east-1.amazonaws.com",
     ...
```

**💡 Giải thích thêm**

Với bản Java ở trên, response là dòng chữ `Hello from Java: GET /`.

## 7. Bước 6: Dọn dẹp tài nguyên

**📘 Theo docs AWS**

API Gateway endpoint có thể truy cập công khai. Để tránh các khoản phí ngoài dự kiến, chạy lệnh [cdk destroy](https://docs.aws.amazon.com/cdk/v2/guide/ref-cli-cmd-destroy.html) để xóa stack và mọi tài nguyên liên quan.

```
cdk destroy
```

## 8. Các bước tiếp theo

**📘 Theo docs AWS**

Để biết cách viết AWS CDK app bằng Java, xem [Working with the AWS CDK in Java](https://docs.aws.amazon.com/cdk/v2/guide/work-with-cdk-java.html).

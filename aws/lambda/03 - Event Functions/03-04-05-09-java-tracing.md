# Instrumenting Java code in AWS Lambda

> Nguồn: **AWS Lambda Developer Guide — Instrumenting Java code in AWS Lambda**
> <https://docs.aws.amazon.com/lambda/latest/dg/java-tracing.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Tracing với Powertools và AWS SAM](#1-tracing-với-powertools-và-aws-sam)
2. [Tracing với Powertools và AWS CDK](#2-tracing-với-powertools-và-aws-cdk)
3. [Dùng ADOT để instrument Java function](#3-dùng-adot-để-instrument-java-function)
4. [Dùng X-Ray SDK để instrument Java function](#4-dùng-x-ray-sdk-để-instrument-java-function)
5. [Bật tracing bằng Lambda console](#5-bật-tracing-bằng-lambda-console)
6. [Bật tracing bằng Lambda API](#6-bật-tracing-bằng-lambda-api)
7. [Bật tracing bằng CloudFormation](#7-bật-tracing-bằng-cloudformation)
8. [Đọc hiểu một X-Ray trace](#8-đọc-hiểu-một-x-ray-trace)
9. [Lưu runtime dependency trong layer (X-Ray SDK)](#9-lưu-runtime-dependency-trong-layer-x-ray-sdk)
10. [X-Ray tracing trong các ứng dụng mẫu (X-Ray SDK)](#10-x-ray-tracing-trong-các-ứng-dụng-mẫu-x-ray-sdk)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Lambda tích hợp với AWS X-Ray để giúp bạn trace, debug và tối ưu ứng dụng Lambda. Bạn có thể dùng X-Ray để lần theo một request khi nó đi qua các tài nguyên trong ứng dụng, có thể gồm Lambda function và các dịch vụ AWS khác.

Để gửi dữ liệu tracing tới X-Ray, bạn có thể dùng một trong hai thư viện SDK:

- [AWS Distro for OpenTelemetry (ADOT)](https://aws.amazon.com/otel) – Một bản phân phối OpenTelemetry (OTel) SDK an toàn, sẵn sàng cho production và được AWS hỗ trợ.
- [AWS X-Ray SDK for Java](https://docs.aws.amazon.com/xray/latest/devguide/xray-sdk-java.html) – SDK để tạo và gửi trace data tới X-Ray.
- [Powertools for AWS Lambda (Java)](https://docs.aws.amazon.com/powertools/java/latest/) – Bộ công cụ cho developer để triển khai các best practice Serverless và tăng tốc độ phát triển.

Mỗi SDK đều có cách gửi dữ liệu telemetry của bạn tới dịch vụ X-Ray. Sau đó bạn có thể dùng X-Ray để xem, lọc và tìm hiểu các chỉ số hiệu năng của ứng dụng, nhằm phát hiện vấn đề và cơ hội tối ưu.

> **Quan trọng**
>
> X-Ray SDK và Powertools for AWS Lambda SDK là một phần của giải pháp instrumentation tích hợp chặt chẽ do AWS cung cấp. ADOT Lambda Layer là một phần của tiêu chuẩn chung trong ngành về tracing instrumentation. Nhìn chung nó thu thập nhiều dữ liệu hơn, nhưng có thể không phù hợp với mọi use case. Bạn có thể triển khai tracing đầu cuối trong X-Ray bằng bất kỳ giải pháp nào. Để biết thêm về cách chọn, xem [Choosing between the AWS Distro for Open Telemetry and X-Ray SDKs](https://docs.aws.amazon.com/xray/latest/devguide/xray-instrumenting-your-app.html#xray-instrumenting-choosing).

**💡 Giải thích thêm**

Docs viết "một trong hai thư viện" nhưng liệt kê ba mục. Theo ô Quan trọng, có thể gom thành hai nhóm: **ADOT** (tiêu chuẩn chung của ngành) và **X-Ray SDK / Powertools** (giải pháp của AWS).

**Instrument** nghĩa là gắn thêm phần đo đạc vào code để biết mỗi bước tốn bao lâu.

## 1. Tracing với Powertools và AWS SAM

**📘 Theo docs AWS**

Làm theo các bước dưới đây để tải, build và deploy một ứng dụng Java Hello World mẫu, có tích hợp các module [Powertools for AWS Lambda (Java)](https://docs.aws.amazon.com/powertools/java), bằng AWS SAM. Ứng dụng này triển khai một API backend cơ bản và dùng Powertools để phát log, metric và trace. Nó gồm một Amazon API Gateway endpoint và một Lambda Event Function. Khi bạn gửi GET request tới API Gateway endpoint, Lambda function được gọi, gửi log và metric tới CloudWatch bằng Embedded Metric Format, và gửi trace tới AWS X-Ray. Function trả về thông điệp `hello world`.

**Điều kiện tiên quyết**

Để hoàn thành các bước trong phần này, bạn phải có:

- Java 11 trở lên
- [AWS CLI version 2](https://docs.aws.amazon.com/cli/latest/userguide/getting-started-install.html)
- [AWS SAM CLI version 1.75 trở lên](https://docs.aws.amazon.com/serverless-application-model/latest/developerguide/serverless-sam-cli-install.html). Nếu bạn có phiên bản AWS SAM CLI cũ hơn, xem [Upgrading the AWS SAM CLI](https://docs.aws.amazon.com/serverless-application-model/latest/developerguide/manage-sam-cli-versions.html#manage-sam-cli-versions-upgrade).

**Deploy ứng dụng AWS SAM mẫu**

1. Khởi tạo ứng dụng bằng template Hello World Java.

```
sam init --app-template hello-world-powertools-java --name sam-app --package-type Zip --runtime java11 --no-tracing
```

2. Build ứng dụng.

```
cd sam-app && sam build
```

3. Deploy ứng dụng.

```
sam deploy --guided
```

4. Làm theo các câu hỏi trên màn hình. Để chấp nhận các tùy chọn mặc định, nhấn `Enter`.

   > **Lưu ý**
   >
   > Với câu hỏi **HelloWorldFunction may not have authorization defined, Is this okay?**, hãy nhớ nhập `y`.

5. Lấy URL của ứng dụng đã deploy:

```
aws cloudformation describe-stacks --stack-name sam-app --query 'Stacks[0].Outputs[?OutputKey==`HelloWorldApi`].OutputValue' --output text
```

6. Gọi API endpoint:

```
curl -X GET <URL_FROM_PREVIOUS_STEP>
```

   Nếu thành công, bạn sẽ thấy response sau:

```
{"message":"hello world"}
```

7. Để lấy trace của function, chạy [sam traces](https://docs.aws.amazon.com/serverless-application-model/latest/developerguide/sam-cli-command-reference-sam-traces.html).

```
sam traces
```

   Output của trace trông như sau:

```
New XRay Service Graph
  Start time: 2025-02-03 14:31:48+01:00
  End time: 2025-02-03 14:31:48+01:00
  Reference Id: 0 - (Root) AWS::Lambda - sam-app-HelloWorldFunction-y9Iu1FLJJBGD - Edges: []
   Summary_statistics:
     - total requests: 1
     - ok count(2XX): 1
     - error count(4XX): 0
     - fault count(5XX): 0
     - total response time: 5.587
  Reference Id: 1 - client - sam-app-HelloWorldFunction-y9Iu1FLJJBGD - Edges: [0]
   Summary_statistics:
     - total requests: 0
     - ok count(2XX): 0
     - error count(4XX): 0
     - fault count(5XX): 0
     - total response time: 0

XRay Event [revision 3] at (2025-02-03T14:31:48.500000) with id (1-63dd0cc4-3c869dec72a586875da39777) and duration (5.603s)
 - 5.587s - sam-app-HelloWorldFunction-y9Iu1FLJJBGD [HTTP: 200]
 - 4.053s - sam-app-HelloWorldFunction-y9Iu1FLJJBGD
   - 1.181s - Initialization
   - 4.037s - Invocation
     - 1.981s - ## handleRequest
       - 1.840s - ## getPageContents
   - 0.000s - Overhead
```

8. Đây là một API endpoint public, truy cập được qua internet. Chúng tôi khuyến nghị xóa endpoint sau khi test.

```
sam delete
```

## 2. Tracing với Powertools và AWS CDK

**📘 Theo docs AWS**

Làm theo các bước dưới đây để tải, build và deploy một ứng dụng Java Hello World mẫu, có tích hợp các module [Powertools for AWS Lambda (Java)](https://docs.aws.amazon.com/powertools/java), bằng AWS CDK. Ứng dụng này triển khai một API backend cơ bản và dùng Powertools để phát log, metric và trace. Nó gồm một Amazon API Gateway endpoint và một Lambda Event Function. Khi bạn gửi GET request tới API Gateway endpoint, Lambda function được gọi, gửi log và metric tới CloudWatch bằng Embedded Metric Format, và gửi trace tới AWS X-Ray. Function trả về thông điệp hello world.

**Điều kiện tiên quyết**

Để hoàn thành các bước trong phần này, bạn phải có:

- Java 11 trở lên
- [AWS CLI version 2](https://docs.aws.amazon.com/cli/latest/userguide/getting-started-install.html)
- [AWS CDK version 2](https://docs.aws.amazon.com/cdk/v2/guide/getting_started.html#getting_started_prerequisites)
- [AWS SAM CLI version 1.75 trở lên](https://docs.aws.amazon.com/serverless-application-model/latest/developerguide/serverless-sam-cli-install.html). Nếu bạn có phiên bản AWS SAM CLI cũ hơn, xem [Upgrading the AWS SAM CLI](https://docs.aws.amazon.com/serverless-application-model/latest/developerguide/manage-sam-cli-versions.html#manage-sam-cli-versions-upgrade).

**Deploy ứng dụng AWS CDK mẫu**

1. Tạo thư mục project cho ứng dụng mới.

```
mkdir hello-world
cd hello-world
```

2. Khởi tạo ứng dụng.

```
cdk init app --language java
```

3. Tạo một maven project bằng lệnh sau:

```
mkdir app
cd app
mvn archetype:generate -DgroupId=helloworld -DartifactId=Function -DarchetypeArtifactId=maven-archetype-quickstart -DinteractiveMode=false
```

4. Mở `pom.xml` trong thư mục `hello-world\app\Function` và thay code hiện có bằng code sau, gồm các dependency và maven plugin cho Powertools.

```
<project xmlns="http://maven.apache.org/POM/4.0.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
  xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/maven-v4_0_0.xsd">
  <modelVersion>4.0.0</modelVersion>
  <groupId>helloworld</groupId>
  <artifactId>Function</artifactId>
  <packaging>jar</packaging>
  <version>1.0-SNAPSHOT</version>
  <name>Function</name>
  <url>http://maven.apache.org</url>
<properties>
    <maven.compiler.source>11</maven.compiler.source>
    <maven.compiler.target>11</maven.compiler.target>
    <log4j.version>2.17.2</log4j.version>
</properties>
    <dependencies>
        <dependency>
            <groupId>junit</groupId>
            <artifactId>junit</artifactId>
            <version>3.8.1</version>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>software.amazon.lambda</groupId>
            <artifactId>powertools-tracing</artifactId>
            <version>1.3.0</version>
        </dependency>
        <dependency>
            <groupId>software.amazon.lambda</groupId>
            <artifactId>powertools-metrics</artifactId>
            <version>1.3.0</version>
        </dependency>
        <dependency>
            <groupId>software.amazon.lambda</groupId>
            <artifactId>powertools-logging</artifactId>
            <version>1.3.0</version>
        </dependency>
        <dependency>
            <groupId>com.amazonaws</groupId>
            <artifactId>aws-lambda-java-core</artifactId>
            <version>1.2.2</version>
        </dependency>
        <dependency>
            <groupId>com.amazonaws</groupId>
            <artifactId>aws-lambda-java-events</artifactId>
            <version>3.11.1</version>
        </dependency>
  </dependencies>
<build>
    <plugins>
        <plugin>
            <groupId>org.codehaus.mojo</groupId>
            <artifactId>aspectj-maven-plugin</artifactId>
            <version>1.14.0</version>
            <configuration>
                <source>${maven.compiler.source}</source>
                <target>${maven.compiler.target}</target>
                <complianceLevel>${maven.compiler.target}</complianceLevel>
                <aspectLibraries>
                    <aspectLibrary>
                        <groupId>software.amazon.lambda</groupId>
                        <artifactId>powertools-tracing</artifactId>
                    </aspectLibrary>
                    <aspectLibrary>
                        <groupId>software.amazon.lambda</groupId>
                        <artifactId>powertools-metrics</artifactId>
                    </aspectLibrary>
                    <aspectLibrary>
                        <groupId>software.amazon.lambda</groupId>
                        <artifactId>powertools-logging</artifactId>
                    </aspectLibrary>
                </aspectLibraries>
            </configuration>
            <executions>
                <execution>
                    <goals>
                        <goal>compile</goal>
                    </goals>
                </execution>
            </executions>
        </plugin>
        <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-shade-plugin</artifactId>
                <version>3.4.1</version>
                <executions>
                    <execution>
                        <phase>package</phase>
                        <goals>
                            <goal>shade</goal>
                        </goals>
                        <configuration>
                            <transformers>
                                <transformer
                                        implementation="com.github.edwgiz.maven_shade_plugin.log4j2_cache_transformer.PluginsCacheFileTransformer">
                                </transformer>
                            </transformers>
                            <createDependencyReducedPom>false</createDependencyReducedPom>
                            <finalName>function</finalName>

                        </configuration>
                    </execution>
                </executions>
                <dependencies>
                    <dependency>
                        <groupId>com.github.edwgiz</groupId>
                        <artifactId>maven-shade-plugin.log4j2-cachefile-transformer</artifactId>
                        <version>2.15</version>
                    </dependency>
                </dependencies>
        </plugin>
    </plugins>
</build>
</project>
```

5. Tạo thư mục `hello-world\app\src\main\resource` và tạo `log4j.xml` cho cấu hình log.

```
mkdir -p src/main/resource
cd src/main/resource
touch log4j.xml
```

6. Mở `log4j.xml` và thêm code sau.

```
<?xml version="1.0" encoding="UTF-8"?>
<Configuration>
    <Appenders>
        <Console name="JsonAppender" target="SYSTEM_OUT">
            <JsonTemplateLayout eventTemplateUri="classpath:LambdaJsonLayout.json" />
        </Console>
    </Appenders>
    <Loggers>
        <Logger name="JsonLogger" level="INFO" additivity="false">
            <AppenderRef ref="JsonAppender"/>
        </Logger>
        <Root level="info">
            <AppenderRef ref="JsonAppender"/>
        </Root>
    </Loggers>
</Configuration>
```

7. Mở `App.java` trong thư mục `hello-world\app\Function\src\main\java\helloworld` và thay code hiện có bằng code sau. Đây là code của Lambda function.

```
package helloworld;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import software.amazon.lambda.powertools.logging.Logging;
import software.amazon.lambda.powertools.metrics.Metrics;
import software.amazon.lambda.powertools.tracing.CaptureMode;
import software.amazon.lambda.powertools.tracing.Tracing;

import static software.amazon.lambda.powertools.tracing.CaptureMode.*;

/**
 * Handler for requests to Lambda function.
 */
public class App implements RequestHandler<APIGatewayProxyRequestEvent, APIGatewayProxyResponseEvent> {
    Logger log = LogManager.getLogger(App.class);


    @Logging(logEvent = true)
    @Tracing(captureMode = DISABLED)
    @Metrics(captureColdStart = true)
    public APIGatewayProxyResponseEvent handleRequest(final APIGatewayProxyRequestEvent input, final Context context) {
        Map<String, String> headers = new HashMap<>();
        headers.put("Content-Type", "application/json");
        headers.put("X-Custom-Header", "application/json");

        APIGatewayProxyResponseEvent response = new APIGatewayProxyResponseEvent()
                .withHeaders(headers);
        try {
            final String pageContents = this.getPageContents("https://checkip.amazonaws.com");
            String output = String.format("{ \"message\": \"hello world\", \"location\": \"%s\" }", pageContents);

            return response
                    .withStatusCode(200)
                    .withBody(output);
        } catch (IOException e) {
            return response
                    .withBody("{}")
                    .withStatusCode(500);
        }
    }
    @Tracing(namespace = "getPageContents")
    private String getPageContents(String address) throws IOException {
        log.info("Retrieving {}", address);
        URL url = new URL(address);
        try (BufferedReader br = new BufferedReader(new InputStreamReader(url.openStream()))) {
            return br.lines().collect(Collectors.joining(System.lineSeparator()));
        }
    }
}
```

8. Mở `HelloWorldStack.java` trong thư mục `hello-world\src\main\java\com\myorg` và thay code hiện có bằng code sau. Code này dùng [Lambda Constructor](https://docs.aws.amazon.com/cdk/api/v1/java/aws_cdk.aws_lambda.html) và [ApiGatewayv2 Constructor](https://docs.aws.amazon.com/cdk/api/v2/docs/aws-cdk-lib.aws_apigatewayv2-readme.html) để tạo một REST API và một Lambda Event Function.

```
package com.myorg;

import software.amazon.awscdk.*;
import software.amazon.awscdk.services.apigatewayv2.alpha.*;
import software.amazon.awscdk.services.apigatewayv2.integrations.alpha.HttpLambdaIntegration;
import software.amazon.awscdk.services.apigatewayv2.integrations.alpha.HttpLambdaIntegrationProps;
import software.amazon.awscdk.services.lambda.Code;
import software.amazon.awscdk.services.lambda.Function;
import software.amazon.awscdk.services.lambda.FunctionProps;
import software.amazon.awscdk.services.lambda.Runtime;
import software.amazon.awscdk.services.lambda.Tracing;
import software.amazon.awscdk.services.logs.RetentionDays;
import software.amazon.awscdk.services.s3.assets.AssetOptions;
import software.constructs.Construct;

import java.util.Arrays;
import java.util.List;

import static java.util.Collections.singletonList;
import static software.amazon.awscdk.BundlingOutput.ARCHIVED;

public class HelloWorldStack extends Stack {
    public HelloWorldStack(final Construct scope, final String id) {
        this(scope, id, null);
    }

    public HelloWorldStack(final Construct scope, final String id, final StackProps props) {
        super(scope, id, props);

        List<String> functionPackagingInstructions = Arrays.asList(
                "/bin/sh",
                "-c",
                "cd Function " +
                        "&& mvn clean install " +
                        "&& cp /asset-input/Function/target/function.jar /asset-output/"
        );
        BundlingOptions.Builder builderOptions = BundlingOptions.builder()
                .command(functionPackagingInstructions)
                .image(Runtime.JAVA_11.getBundlingImage())
                .volumes(singletonList(
                        // Mount local .m2 repo to avoid download all the dependencies again inside the container
                        DockerVolume.builder()
                                .hostPath(System.getProperty("user.home") + "/.m2/")
                                .containerPath("/root/.m2/")
                                .build()
                ))
                .user("root")
                .outputType(ARCHIVED);

        Function function = new Function(this, "Function", FunctionProps.builder()
                .runtime(Runtime.JAVA_11)
                .code(Code.fromAsset("app", AssetOptions.builder()
                        .bundling(builderOptions
                                .command(functionPackagingInstructions)
                                .build())
                        .build()))
                .handler("helloworld.App::handleRequest")
                .memorySize(1024)
                .tracing(Tracing.ACTIVE)
                .timeout(Duration.seconds(10))
                .logRetention(RetentionDays.ONE_WEEK)
                .build());

        HttpApi httpApi = new HttpApi(this, "sample-api", HttpApiProps.builder()
                .apiName("sample-api")
                .build());

        httpApi.addRoutes(AddRoutesOptions.builder()
                .path("/")
                .methods(singletonList(HttpMethod.GET))
                .integration(new HttpLambdaIntegration("function", function, HttpLambdaIntegrationProps.builder()
                        .payloadFormatVersion(PayloadFormatVersion.VERSION_2_0)
                        .build()))
                .build());

        new CfnOutput(this, "HttpApi", CfnOutputProps.builder()
                .description("Url for Http Api")
                .value(httpApi.getApiEndpoint())
                .build());
    }
}
```

9. Mở `pom.xml` trong thư mục `hello-world` và thay code hiện có bằng code sau.

```
<?xml version="1.0" encoding="UTF-8"?>
<project xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd"
         xmlns="http://maven.apache.org/POM/4.0.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance">
    <modelVersion>4.0.0</modelVersion>

    <groupId>com.myorg</groupId>
    <artifactId>hello-world</artifactId>
    <version>0.1</version>

    <properties>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
        <cdk.version>2.70.0</cdk.version>
        <constructs.version>[10.0.0,11.0.0)</constructs.version>
        <junit.version>5.7.1</junit.version>
    </properties>

    <build>
        <plugins>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-compiler-plugin</artifactId>
                <version>3.8.1</version>
                <configuration>
                    <source>1.8</source>
                    <target>1.8</target>
                </configuration>
            </plugin>

            <plugin>
                <groupId>org.codehaus.mojo</groupId>
                <artifactId>exec-maven-plugin</artifactId>
                <version>3.0.0</version>
                <configuration>
                    <mainClass>com.myorg.HelloWorldApp</mainClass>
                </configuration>
            </plugin>
        </plugins>
    </build>

    <dependencies>
        <!-- AWS Cloud Development Kit -->
        <dependency>
            <groupId>software.amazon.awscdk</groupId>
            <artifactId>aws-cdk-lib</artifactId>
            <version>${cdk.version}</version>
        </dependency>
        <dependency>
            <groupId>software.constructs</groupId>
            <artifactId>constructs</artifactId>
            <version>${constructs.version}</version>
        </dependency>
        <dependency>
          <groupId>org.junit.jupiter</groupId>
          <artifactId>junit-jupiter</artifactId>
          <version>${junit.version}</version>
          <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>software.amazon.awscdk</groupId>
            <artifactId>apigatewayv2-alpha</artifactId>
            <version>${cdk.version}-alpha.0</version>
        </dependency>
        <dependency>
            <groupId>software.amazon.awscdk</groupId>
            <artifactId>apigatewayv2-integrations-alpha</artifactId>
            <version>${cdk.version}-alpha.0</version>
        </dependency>
    </dependencies>
</project>
```

10. Đảm bảo bạn đang ở thư mục `hello-world` và deploy ứng dụng.

```
cdk deploy
```

11. Lấy URL của ứng dụng đã deploy:

```
aws cloudformation describe-stacks --stack-name HelloWorldStack --query 'Stacks[0].Outputs[?OutputKey==`HttpApi`].OutputValue' --output text
```

12. Gọi API endpoint:

```
curl -X GET <URL_FROM_PREVIOUS_STEP>
```

    Nếu thành công, bạn sẽ thấy response sau:

```
{"message":"hello world"}
```

13. Để lấy trace của function, chạy [sam traces](https://docs.aws.amazon.com/serverless-application-model/latest/developerguide/sam-cli-command-reference-sam-traces.html).

```
sam traces
```

    Output của trace trông như sau:

```
New XRay Service Graph
  Start time: 2025-02-03 14:59:50+00:00
  End time: 2025-02-03 14:59:50+00:00
  Reference Id: 0 - (Root) AWS::Lambda - sam-app-HelloWorldFunction-YBg8yfYtOc9j - Edges: [1]
   Summary_statistics:
     - total requests: 1
     - ok count(2XX): 1
     - error count(4XX): 0
     - fault count(5XX): 0
     - total response time: 0.924
  Reference Id: 1 - AWS::Lambda::Function - sam-app-HelloWorldFunction-YBg8yfYtOc9j - Edges: []
   Summary_statistics:
     - total requests: 1
     - ok count(2XX): 1
     - error count(4XX): 0
     - fault count(5XX): 0
     - total response time: 0.016
  Reference Id: 2 - client - sam-app-HelloWorldFunction-YBg8yfYtOc9j - Edges: [0]
   Summary_statistics:
     - total requests: 0
     - ok count(2XX): 0
     - error count(4XX): 0
     - fault count(5XX): 0
     - total response time: 0

XRay Event [revision 1] at (2025-02-03T14:59:50.204000) with id (1-63dd2166-434a12c22e1307ff2114f299) and duration (0.924s)
 - 0.924s - sam-app-HelloWorldFunction-YBg8yfYtOc9j [HTTP: 200]
 - 0.016s - sam-app-HelloWorldFunction-YBg8yfYtOc9j
   - 0.739s - Initialization
   - 0.016s - Invocation
     - 0.013s - ## lambda_handler
       - 0.000s - ## app.hello
   - 0.000s - Overhead
```

14. Đây là một API endpoint public, truy cập được qua internet. Chúng tôi khuyến nghị xóa endpoint sau khi test.

```
cdk destroy
```

## 3. Dùng ADOT để instrument Java function

**📘 Theo docs AWS**

ADOT cung cấp các Lambda [layer](03-16-00-chapter-layers.md) được quản lý hoàn toàn, đóng gói mọi thứ bạn cần để thu thập dữ liệu telemetry bằng OTel SDK. Bằng cách dùng layer này, bạn có thể instrument Lambda function mà không phải sửa code. Bạn cũng có thể cấu hình layer để khởi tạo OTel theo cách riêng. Xem thêm [Custom configuration for the ADOT Collector on Lambda](https://aws-otel.github.io/docs/getting-started/lambda#custom-configuration-for-the-adot-collector-on-lambda) trong tài liệu ADOT.

Với Java runtime, bạn có thể chọn một trong hai layer:

- **AWS managed Lambda layer for ADOT Java (Auto-instrumentation Agent)** – Layer này tự động biến đổi code function lúc khởi động để thu thập dữ liệu tracing. Để xem hướng dẫn chi tiết cách dùng layer này cùng ADOT Java agent, xem [AWS Distro for OpenTelemetry Lambda Support for Java (Auto-instrumentation Agent)](https://aws-otel.github.io/docs/getting-started/lambda/lambda-java-auto-instr) trong tài liệu ADOT.
- **AWS managed Lambda layer for ADOT Java** – Layer này cũng cung cấp instrumentation có sẵn cho Lambda function, nhưng cần sửa code thủ công một chút để khởi tạo OTel SDK. Để xem hướng dẫn chi tiết, xem [AWS Distro for OpenTelemetry Lambda Support for Java](https://aws-otel.github.io/docs/getting-started/lambda/lambda-java) trong tài liệu ADOT.

Để biết cách chuyển các event của Lambda Telemetry API thành OpenTelemetry span, xem [Converting Lambda Telemetry API `Event` objects to OpenTelemetry Spans](03-17-04-03-telemetry-otel-spans.md).

## 4. Dùng X-Ray SDK để instrument Java function

**📘 Theo docs AWS**

Để ghi lại dữ liệu về các lời gọi mà function thực hiện tới tài nguyên và dịch vụ khác trong ứng dụng, bạn có thể thêm X-Ray SDK for Java vào cấu hình build. Ví dụ sau cho thấy một cấu hình Gradle build có các thư viện kích hoạt tự động instrument cho client của AWS SDK for Java 2.x.

**Ví dụ [build.gradle](https://github.com/awsdocs/aws-lambda-developer-guide/tree/main/sample-apps/s3-java/build.gradle) – Dependency cho tracing**

```
dependencies {
    implementation platform('software.amazon.awssdk:bom:2.16.1')
    implementation platform('com.amazonaws:aws-xray-recorder-sdk-bom:2.11.0')
    ...
    implementation 'com.amazonaws:aws-xray-recorder-sdk-core'
    implementation 'com.amazonaws:aws-xray-recorder-sdk-aws-sdk'
    implementation 'com.amazonaws:aws-xray-recorder-sdk-aws-sdk-v2-instrumentor'
    ...
}
```

Sau khi thêm đúng dependency và thực hiện các thay đổi code cần thiết, hãy bật tracing trong cấu hình function qua Lambda console hoặc API.

## 5. Bật tracing bằng Lambda console

**📘 Theo docs AWS**

Để bật active tracing cho Lambda Event Function bằng console, làm theo các bước sau:

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn một Event Function.
3. Chọn **Configuration**, rồi chọn **Monitoring and operations tools**.
4. Trong **Additional monitoring tools**, chọn **Edit**.
5. Trong **CloudWatch Application Signals and AWS X-Ray**, chọn **Enable** cho **Lambda service traces**.
6. Chọn **Save**.

## 6. Bật tracing bằng Lambda API

**📘 Theo docs AWS**

Để cấu hình tracing cho Lambda function bằng AWS CLI hoặc AWS SDK, dùng các API operation sau:

- [UpdateFunctionConfiguration](https://docs.aws.amazon.com/lambda/latest/api/API_UpdateFunctionConfiguration.html)
- [GetFunctionConfiguration](https://docs.aws.amazon.com/lambda/latest/api/API_GetFunctionConfiguration.html)
- [CreateFunction](https://docs.aws.amazon.com/lambda/latest/api/API_CreateFunction.html)

Lệnh AWS CLI ví dụ sau bật active tracing cho function tên **my-function**.

```
aws lambda update-function-configuration --function-name my-function \
--tracing-config Mode=Active
```

Tracing mode là một phần của cấu hình gắn với version khi bạn publish một version của function. Bạn không thể đổi tracing mode của một version đã publish.

## 7. Bật tracing bằng CloudFormation

**📘 Theo docs AWS**

Để bật tracing cho resource `AWS::Lambda::Function` trong CloudFormation template, dùng thuộc tính `TracingConfig`.

**Ví dụ [function-inline.yml](https://github.com/awsdocs/aws-lambda-developer-guide/blob/master/templates/function-inline.yml) – Cấu hình tracing**

```
Resources:
  function:
    Type: AWS::Lambda::Function
    Properties:
      TracingConfig:
        Mode: Active
      ...
```

Với resource `AWS::Serverless::Function` của AWS Serverless Application Model (AWS SAM), dùng thuộc tính `Tracing`.

**Ví dụ [template.yml](https://github.com/awsdocs/aws-lambda-developer-guide/tree/main/sample-apps/blank-nodejs/template.yml) – Cấu hình tracing**

```
Resources:
  function:
    Type: AWS::Serverless::Function
    Properties:
      Tracing: Active
      ...
```

## 8. Đọc hiểu một X-Ray trace

**📘 Theo docs AWS**

Event Function của bạn cần permission để upload trace data lên X-Ray. Khi bạn bật tracing trong Lambda console, Lambda thêm các permission cần thiết vào [execution role](03-23-01-00-lambda-intro-execution-role.md) của function. Nếu không dùng console, hãy thêm policy [AWSXRayDaemonWriteAccess](https://console.aws.amazon.com/iam/home#/policies/arn:aws:iam::aws:policy/AWSXRayDaemonWriteAccess) vào execution role.

Sau khi cấu hình active tracing, bạn có thể quan sát từng request cụ thể đi qua ứng dụng. [X-Ray service graph](https://docs.aws.amazon.com/xray/latest/devguide/aws-xray.html#xray-concepts-servicegraph) cho thấy thông tin về ứng dụng và mọi thành phần của nó. Ví dụ sau cho thấy một ứng dụng có hai function. Function chính xử lý event và đôi khi trả về lỗi. Function thứ hai ở phía trên xử lý các lỗi xuất hiện trong log group của function đầu tiên, và dùng AWS SDK để gọi X-Ray, Amazon Simple Storage Service (Amazon S3) và Amazon CloudWatch Logs.

![Sơ đồ hai ứng dụng riêng biệt và service map tương ứng trong X-Ray.](https://docs.aws.amazon.com/lambda/latest/dg/images/sample-errorprocessor-servicemap.png)

X-Ray không trace mọi request tới ứng dụng. X-Ray áp dụng một thuật toán lấy mẫu để đảm bảo việc tracing hiệu quả, mà vẫn cung cấp một mẫu đại diện cho mọi request. Tỷ lệ lấy mẫu là 1 request mỗi giây và 5 phần trăm số request còn lại. Bạn không thể cấu hình tỷ lệ lấy mẫu của X-Ray cho function.

Trong X-Ray, một *trace* ghi lại thông tin về một request được một hoặc nhiều *service* xử lý. Lambda ghi 2 segment mỗi trace, tạo ra hai node trên service graph. Hình sau làm nổi bật hai node này:

![X-Ray service map với một function.](https://docs.aws.amazon.com/lambda/latest/dg/images/xray-servicemap-function.png)

Node đầu tiên bên trái đại diện cho dịch vụ Lambda, nơi nhận invocation request. Node thứ hai đại diện cho Lambda function cụ thể của bạn. Ví dụ sau cho thấy một trace với hai segment này. Cả hai đều tên **my-function**, nhưng một cái có origin là `AWS::Lambda` và cái kia có origin là `AWS::Lambda::Function`. Nếu segment `AWS::Lambda` báo lỗi, dịch vụ Lambda đã gặp vấn đề. Nếu segment `AWS::Lambda::Function` báo lỗi, function của bạn đã gặp vấn đề.

![X-Ray trace cho thấy độ trễ của từng subsegment trong một Lambda invocation cụ thể.](https://docs.aws.amazon.com/lambda/latest/dg/images/V2_sandbox_images/my-function-2-v1.png)

Ví dụ này mở rộng segment `AWS::Lambda::Function` để hiển thị ba subsegment của nó.

> **Lưu ý**
>
> AWS hiện đang triển khai các thay đổi đối với dịch vụ Lambda. Do đó, bạn có thể thấy những khác biệt nhỏ về cấu trúc và nội dung của system log message và trace segment do các Lambda Event Function khác nhau trong tài khoản phát ra.
>
> Trace ví dụ ở đây minh họa function segment kiểu cũ. Khác biệt giữa segment kiểu cũ và kiểu mới được mô tả trong các đoạn sau.
>
> Những thay đổi này sẽ được triển khai trong các tuần tới, và mọi function ở tất cả AWS Region, trừ các Region Trung Quốc và GovCloud, sẽ chuyển sang dùng log message và trace segment định dạng mới.

Function segment kiểu cũ chứa các subsegment sau:

- **Initialization** – Thời gian dùng để nạp function và chạy [initialization code](03-01-01-01-foundation-progmodel.md). Subsegment này chỉ xuất hiện ở event đầu tiên mà mỗi instance của function xử lý.
- **Invocation** – Thời gian dùng để chạy handler code.
- **Overhead** – Thời gian Lambda runtime dùng để chuẩn bị xử lý event tiếp theo.

Function segment kiểu mới không chứa subsegment `Invocation`. Thay vào đó, các subsegment của khách hàng được gắn trực tiếp vào function segment. Để biết thêm về cấu trúc của function segment kiểu cũ và kiểu mới, xem [Understanding X-Ray traces](03-10-04-services-xray.md).

> **Lưu ý**
>
> Function dùng [SnapStart](03-13-00-snapstart.md) còn có subsegment `Restore`. Subsegment này cho thấy thời gian Lambda dùng để khôi phục snapshot, nạp runtime và chạy mọi [runtime hook](03-13-03-00-snapstart-runtime-hooks.md) after-restore. Quá trình khôi phục snapshot có thể gồm cả thời gian cho các hoạt động bên ngoài MicroVM. Thời gian này được báo trong subsegment `Restore`. Bạn không bị tính tiền cho thời gian ngoài microVM dùng để khôi phục snapshot.

Bạn cũng có thể instrument HTTP client, ghi lại truy vấn SQL, và tạo các subsegment tùy chỉnh có annotation và metadata. Xem thêm [AWS X-Ray SDK for Java](https://docs.aws.amazon.com/xray/latest/devguide/xray-sdk-java.html) trong *AWS X-Ray Developer Guide*.

> **Giá**
>
> Bạn có thể dùng X-Ray tracing miễn phí mỗi tháng tới một giới hạn nhất định, trong AWS Free Tier. Vượt ngưỡng đó, X-Ray tính tiền cho việc lưu trữ và truy xuất trace. Xem thêm [AWS X-Ray pricing](https://aws.amazon.com/xray/pricing/).

**💡 Giải thích thêm**

- **Trace** = toàn bộ hành trình của một request. **Segment** = phần của một service trong hành trình đó. **Subsegment** = từng bước nhỏ bên trong segment.
- Khi có lỗi, nhìn xem segment nào báo: `AWS::Lambda` là phía dịch vụ, `AWS::Lambda::Function` là phía code của bạn.

## 9. Lưu runtime dependency trong layer (X-Ray SDK)

**📘 Theo docs AWS**

Nếu bạn dùng X-Ray SDK để instrument các AWS SDK client trong code function, deployment package có thể trở nên khá lớn. Để tránh upload runtime dependency mỗi lần cập nhật code function, hãy đóng gói X-Ray SDK trong một [Lambda layer](03-16-00-chapter-layers.md).

Ví dụ sau cho thấy một resource `AWS::Serverless::LayerVersion` lưu AWS SDK for Java và X-Ray SDK for Java.

**Ví dụ [template.yml](https://github.com/awsdocs/aws-lambda-developer-guide/tree/main/sample-apps/blank-java/template.yml) – Layer chứa dependency**

```
Resources:
  function:
    Type: AWS::Serverless::Function
    Properties:
      CodeUri: build/distributions/blank-java.zip
      Tracing: Active
      Layers:
        - !Ref libs
      ...
  libs:
    Type: AWS::Serverless::LayerVersion
    Properties:
      LayerName: blank-java-lib
      Description: Dependencies for the blank-java sample app.
      ContentUri: build/blank-java-lib.zip
      CompatibleRuntimes:
        - java25
```

Với cấu hình này, bạn chỉ cập nhật library layer khi thay đổi runtime dependency. Vì deployment package của function chỉ chứa code của bạn, cách này có thể giúp giảm thời gian upload.

Tạo layer cho dependency đòi hỏi thay đổi cấu hình build để sinh file nén của layer trước khi deploy. Để xem ví dụ chạy được, xem ứng dụng mẫu [java-basic](https://github.com/awsdocs/aws-lambda-developer-guide/tree/main/sample-apps/java-basic) trên GitHub.

## 10. X-Ray tracing trong các ứng dụng mẫu (X-Ray SDK)

**📘 Theo docs AWS**

GitHub repository của guide này có các ứng dụng mẫu minh họa cách dùng X-Ray tracing. Mỗi ứng dụng mẫu có script để deploy và dọn dẹp dễ dàng, một AWS SAM template và các tài nguyên hỗ trợ.

**Các ứng dụng Lambda mẫu bằng Java**

- [example-java](https://github.com/awsdocs/aws-lambda-developer-guide/tree/main/sample-apps/example-java) – Một Java Event Function minh họa cách dùng Lambda để xử lý đơn hàng. Function này cho thấy cách định nghĩa và deserialize một input event object tự tạo, dùng AWS SDK và xuất log.
- [java-basic](https://github.com/awsdocs/aws-lambda-developer-guide/tree/main/sample-apps/java-basic) – Tập hợp các Java function tối giản, có unit test và cấu hình logging thay đổi được.
- [java-events](https://github.com/awsdocs/aws-lambda-developer-guide/tree/main/sample-apps/java-events) – Tập hợp các Java function chứa code khung cho việc xử lý event từ nhiều dịch vụ như Amazon API Gateway, Amazon SQS và Amazon Kinesis. Các function này dùng phiên bản mới nhất của thư viện [aws-lambda-java-events](03-04-05-02-java-package.md) (3.0.0 trở lên). Các ví dụ này không cần AWS SDK làm dependency.
- [s3-java](https://github.com/awsdocs/aws-lambda-developer-guide/tree/main/sample-apps/s3-java) – Một Java function xử lý notification event từ Amazon S3 và dùng Java Class Library (JCL) để tạo thumbnail từ các file ảnh được upload.
- [layer-java](https://github.com/awsdocs/aws-lambda-developer-guide/tree/main/sample-apps/layer-java) – Một Java function minh họa cách dùng Lambda layer để đóng gói dependency tách biệt khỏi code function chính.

Mọi ứng dụng mẫu đều bật sẵn active tracing cho Lambda function. Ví dụ, ứng dụng `s3-java` cho thấy việc tự động instrument client của AWS SDK for Java 2.x, quản lý segment cho test, các subsegment tùy chỉnh, và việc dùng Lambda layer để lưu runtime dependency.

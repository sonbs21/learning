# Use Secrets Manager secrets in Lambda Event Functions

> Nguồn: **AWS Lambda Developer Guide — Use Secrets Manager secrets in Lambda Event Functions**
> <https://docs.aws.amazon.com/lambda/latest/dg/with-secrets-manager.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

> **Phần đã lược:** trang gốc có cách tạo deployment package cho Python, Node.js và Java, cùng code Powertools cho Python, TypeScript, Java và .NET. File này chỉ giữ phần **Java**.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Chọn cách tiếp cận](#1-chọn-cách-tiếp-cận)
2. [Khi nào dùng Secrets Manager với Lambda](#2-khi-nào-dùng-secrets-manager-với-lambda)
3. [Dùng AWS parameters and secrets Lambda extension](#3-dùng-aws-parameters-and-secrets-lambda-extension)
   - [3.1. Dùng Secrets Manager trong một Lambda Event Function](#31-dùng-secrets-manager-trong-một-lambda-event-function)
   - [3.2. Biến môi trường](#32-biến-môi-trường)
   - [3.3. Làm việc với secret rotation](#33-làm-việc-với-secret-rotation)
4. [Dùng parameters utility của Powertools for AWS Lambda](#4-dùng-parameters-utility-của-powertools-for-aws-lambda)
   - [4.1. Lợi ích của parameters utility](#41-lợi-ích-của-parameters-utility)
   - [4.2. Code ví dụ](#42-code-ví-dụ)
   - [4.3. Thiết lập và permission](#43-thiết-lập-và-permission)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

AWS Secrets Manager giúp bạn quản lý credential, API key và các secret khác mà Lambda Event Function của bạn cần. Bạn có hai cách chính để lấy secret trong Lambda Event Function, cả hai đều cho hiệu năng tốt hơn và chi phí thấp hơn so với lấy secret trực tiếp bằng AWS SDK:

- **AWS parameters and secrets Lambda extension** - Giải pháp không phụ thuộc runtime, cung cấp một HTTP interface đơn giản để lấy secret
- **Parameters utility của Powertools for AWS Lambda** - Giải pháp tích hợp vào code, hỗ trợ nhiều provider (Secrets Manager, Parameter Store, AppConfig) với các phép biến đổi có sẵn

Cả hai cách đều giữ cache cục bộ của secret, nên function không cần gọi Secrets Manager ở mỗi invocation. Khi function yêu cầu một secret, cache được kiểm tra trước. Nếu secret có sẵn và chưa hết hạn, nó được trả về ngay. Nếu không, nó được lấy từ Secrets Manager, đưa vào cache, rồi trả về. Cơ chế cache này giúp thời gian phản hồi nhanh hơn và giảm chi phí nhờ giảm tối đa số API call.

## 1. Chọn cách tiếp cận

**📘 Theo docs AWS**

Hãy cân nhắc các yếu tố sau khi chọn giữa extension và Powertools:

Dùng AWS parameters and secrets Lambda extension khi:

- Bạn muốn một giải pháp không phụ thuộc runtime, hoạt động với mọi Lambda runtime
- Bạn không muốn thêm code dependency vào function
- Bạn chỉ cần lấy secret từ Secrets Manager hoặc Parameter Store

Dùng parameters utility của Powertools for AWS Lambda khi:

- Bạn muốn trải nghiệm phát triển tích hợp với code ứng dụng
- Bạn cần hỗ trợ nhiều provider (Secrets Manager, Parameter Store, AppConfig)
- Bạn muốn có sẵn các phép biến đổi dữ liệu (parse JSON, giải mã base64)
- Bạn đang dùng runtime Python, TypeScript, Java hoặc .NET

**💡 Giải thích thêm**

| | Extension | Powertools |
| --- | --- | --- |
| Cách gọi | HTTP request tới server cục bộ | Gọi method trong code |
| Thêm vào function | Một layer | Một code dependency |
| Provider | Secrets Manager, Parameter Store | Thêm AppConfig |
| Parse JSON, giải mã base64 | Tự viết | Có sẵn |

## 2. Khi nào dùng Secrets Manager với Lambda

**📘 Theo docs AWS**

Các tình huống thường gặp khi dùng Secrets Manager với Lambda gồm:

- Lưu database credential mà function dùng để kết nối tới Amazon RDS hoặc các database khác
- Quản lý API key cho các service bên ngoài mà function gọi
- Lưu encryption key hoặc dữ liệu cấu hình nhạy cảm khác
- Tự động rotate credential mà không cần cập nhật function code

## 3. Dùng AWS parameters and secrets Lambda extension

**📘 Theo docs AWS**

AWS parameters and secrets Lambda extension dùng một HTTP interface đơn giản, tương thích với mọi Lambda runtime. Mặc định, nó cache secret trong 300 giây (5 phút) và có thể giữ tối đa 1.000 secret. Bạn có thể [tùy chỉnh các thiết lập này bằng biến môi trường](#32-biến-môi-trường).

### 3.1. Dùng Secrets Manager trong một Lambda Event Function

**📘 Theo docs AWS**

Phần này giả định bạn đã có một Secrets Manager secret. Để tạo secret, xem [Create an AWS Secrets Manager secret](https://docs.aws.amazon.com/secretsmanager/latest/userguide/create_secret.html).

#### Tạo deployment package

Chọn runtime bạn thích và làm theo các bước để tạo một function lấy secret từ Secrets Manager. Function ví dụ lấy một secret từ Secrets Manager và có thể dùng để truy cập database credential, API key hoặc dữ liệu cấu hình nhạy cảm khác trong ứng dụng của bạn.

**Java**

**Để tạo một Java Event Function**

1. Tạo một Maven project:

```
mvn archetype:generate \
    -DgroupId=example \
    -DartifactId=lambda-secrets-demo \
    -DarchetypeArtifactId=maven-archetype-quickstart \
    -DarchetypeVersion=1.4 \
    -DinteractiveMode=false
```

2. Chuyển vào thư mục project:

```
cd lambda-secrets-demo
```

3. Mở `pom.xml` và thay nội dung bằng đoạn sau:

```xml
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <groupId>example</groupId>
    <artifactId>lambda-secrets-demo</artifactId>
    <version>1.0-SNAPSHOT</version>

    <properties>
        <maven.compiler.source>11</maven.compiler.source>
        <maven.compiler.target>11</maven.compiler.target>
    </properties>

    <dependencies>
        <dependency>
            <groupId>com.amazonaws</groupId>
            <artifactId>aws-lambda-java-core</artifactId>
            <version>1.2.1</version>
        </dependency>
        <dependency>
            <groupId>software.amazon.awssdk</groupId>
            <artifactId>auth</artifactId>
            <version>2.25.0</version>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-shade-plugin</artifactId>
                <version>3.2.4</version>
                <executions>
                    <execution>
                        <phase>package</phase>
                        <goals>
                            <goal>shade</goal>
                        </goals>
                        <configuration>
                            <createDependencyReducedPom>false</createDependencyReducedPom>
                            <finalName>function</finalName>
                        </configuration>
                    </execution>
                </executions>
            </plugin>
        </plugins>
    </build>
</project>
```

4. Đổi tên `/lambda-secrets-demo/src/main/java/example/App.java` thành `Hello.java` để khớp với tên Java handler mặc định của Lambda (`example.Hello::handleRequest`):

```
mv src/main/java/example/App.java src/main/java/example/Hello.java
```

5. Mở file `Hello.java` và thay nội dung bằng đoạn sau. Với `secretName`, dùng tên hoặc Amazon Resource Name (ARN) của secret.

```java
package example;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.auth.credentials.AwsSessionCredentials;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class Hello implements RequestHandler<Object, String> {
    private final HttpClient client = HttpClient.newHttpClient();
    private final DefaultCredentialsProvider credentialsProvider = DefaultCredentialsProvider.create();

    @Override
    public String handleRequest(Object input, Context context) {
        try {
            // Replace with the name or ARN of your secret
            String secretName = "arn:aws:secretsmanager:us-east-1:111122223333:secret:SECRET_NAME";
            String endpoint = "http://localhost:2773/secretsmanager/get?secretId=" + secretName;

            // Resolve the session token from the credential provider chain so that this
            // works across all initialization modes, including SnapStart. Resolve inside
            // the handler so the token stays fresh after a SnapStart restore.
            AwsSessionCredentials credentials = (AwsSessionCredentials) credentialsProvider.resolveCredentials();
            String sessionToken = credentials.sessionToken();

            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(endpoint))
                .header("X-Aws-Parameters-Secrets-Token", sessionToken)
                .GET()
                .build();

            HttpResponse<String> response = client.send(request, 
                HttpResponse.BodyHandlers.ofString());

            String secret = response.body();
            secret = secret.substring(secret.indexOf("SecretString") + 15);
            secret = secret.substring(0, secret.indexOf("\""));

            System.out.println("Retrieved secret: " + secret);
            return String.format(
                "{\"statusCode\": %d, \"body\": \"%s\"}",
                response.statusCode(), "Successfully retrieved secret"
            );

        } catch (Exception e) {
            e.printStackTrace();
            return String.format(
                "{\"body\": \"Error retrieving secret: %s\"}", 
                e.getMessage()
            );
        }
    }
}
```

6. Xóa thư mục test. Maven tạo thư mục này mặc định, nhưng ví dụ này không cần tới nó.

```
rm -rf src/test
```

7. Build project:

```
mvn package
```

8. Tải file JAR (`target/function.jar`) về để dùng sau.

**💡 Giải thích thêm**

Luồng của code: lấy session token của function → gửi HTTP GET tới `localhost:2773` kèm token trong header `X-Aws-Parameters-Secrets-Token` → extension trả về JSON → code cắt lấy phần `SecretString`.

Code mẫu có ba điểm không nên mang nguyên vào ứng dụng thật:

- **In secret ra log.** Dòng `System.out.println("Retrieved secret: " + secret)` ghi secret dạng chữ thường vào log. Hãy xóa dòng này.
- **Cắt chuỗi thay vì parse JSON.** Code lấy ký tự từ sau `"SecretString":"` tới dấu `"` đầu tiên. Cách này chỉ đúng khi secret là chuỗi đơn giản. Khi chạy thử riêng đoạn cắt chuỗi với secret dạng JSON như `{"username":"admin","password":"pw"}`, kết quả chỉ là `{\`. Hãy dùng một thư viện JSON để đọc field `SecretString`.
- **Không kiểm tra status code.** Kể cả khi extension trả về lỗi, function vẫn trả về "Successfully retrieved secret". Hãy kiểm tra `response.statusCode()` là 200 trước khi đọc body.

#### Tạo Event Function

**📘 Theo docs AWS**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn **Create Event Function**.
3. Chọn **Author from scratch**.
4. Với **Function name**, nhập **secret-retrieval-demo**.
5. Chọn **Runtime** bạn thích.
6. Chọn **Create Event Function**.

**Để upload deployment package**

1. Trong tab **Code** của function, chọn **Upload from** và chọn **.zip file** (cho Python và Node.js) hoặc **.jar file** (cho Java).
2. Upload deployment package bạn đã tạo trước đó.
3. Chọn **Save**.

#### Thêm extension

**Để thêm AWS Parameters and Secrets Lambda extension dưới dạng layer**

1. Trong tab **Code** của function, cuộn xuống **Layers**.
2. Chọn **Add a layer**.
3. Chọn **AWS layers**.
4. Chọn **AWS-Parameters-and-Secrets-Lambda-Extension**.
5. Chọn version mới nhất.
6. Chọn **Add**.

#### Thêm permission

**Để thêm Secrets Manager permission vào execution role**

1. Chọn tab **Configuration**, rồi chọn **Permissions**.
2. Dưới **Role name**, chọn link tới execution role. Link này mở role trong IAM console.

   ![Link tới execution role.](https://docs.aws.amazon.com/lambda/latest/dg/images/execution-role-console.png)

3. Chọn **Add permissions**, rồi chọn **Create inline policy**.

   ![Gắn policy trong IAM console.](https://docs.aws.amazon.com/lambda/latest/dg/images/create-inline-policy.png)

4. Chọn tab **JSON** và thêm policy sau. Với `Resource`, nhập ARN của secret.

```json
{
    "Version":"2012-10-17",		 	 	 
    "Statement": [
        {
            "Effect": "Allow",
            "Action": "secretsmanager:GetSecretValue",
            "Resource": "arn:aws:secretsmanager:us-east-1:111122223333:secret:SECRET_NAME"
        }
    ]
}
```

5. Chọn **Next**.
6. Nhập tên cho policy.
7. Chọn **Create policy**.

#### Test Event Function

**Để test Event Function**

1. Quay lại Lambda console.
2. Chọn tab **Test**.
3. Chọn **Test**. Bạn sẽ thấy response sau:

   ![Kết quả test thành công.](https://docs.aws.amazon.com/lambda/latest/dg/images/execution-results-secret.png)

### 3.2. Biến môi trường

**📘 Theo docs AWS**

AWS Parameters and Secrets Lambda extension dùng các thiết lập mặc định sau. Bạn có thể ghi đè chúng bằng cách tạo các [biến môi trường](03-07-08-00-configuration-envvars.md) tương ứng. Để xem các thiết lập hiện tại của một function, đặt `PARAMETERS_SECRETS_EXTENSION_LOG_LEVEL` thành `DEBUG`. Extension sẽ ghi thông tin cấu hình của nó vào CloudWatch Logs ở đầu mỗi function invocation.

| Thiết lập | Giá trị mặc định | Giá trị hợp lệ | Biến môi trường | Chi tiết |
| --- | --- | --- | --- | --- |
| HTTP port | 2773 | 1 - 65535 | PARAMETERS\_SECRETS\_EXTENSION\_HTTP\_PORT | Port cho HTTP server cục bộ |
| Cache enabled | TRUE | TRUE \| FALSE | PARAMETERS\_SECRETS\_EXTENSION\_CACHE\_ENABLED | Bật hoặc tắt cache |
| Cache size | 1000 | 0 - 1000 | PARAMETERS\_SECRETS\_EXTENSION\_CACHE\_SIZE | Đặt thành 0 để tắt cache |
| Secrets Manager TTL | 300 giây | 0 - 300 giây | SECRETS\_MANAGER\_TTL | Time-to-live của secret trong cache. Đặt thành 0 để tắt cache. Biến này bị bỏ qua nếu giá trị của PARAMETERS\_SECRETS\_EXTENSION\_CACHE\_SIZE là 0. |
| Parameter Store TTL | 300 giây | 0 - 300 giây | SSM\_PARAMETER\_STORE\_TTL | Time-to-live của parameter trong cache. Đặt thành 0 để tắt cache. Biến này bị bỏ qua nếu giá trị của PARAMETERS\_SECRETS\_EXTENSION\_CACHE\_SIZE là 0. |
| Log level | INFO | DEBUG \| INFO \| WARN \| ERROR \| NONE | PARAMETERS\_SECRETS\_EXTENSION\_LOG\_LEVEL | Mức chi tiết trong log của extension |
| Max connections | 3 | 1 trở lên | PARAMETERS\_SECRETS\_EXTENSION\_MAX\_CONNECTIONS | Số HTTP connection tối đa cho các request tới Parameter Store hoặc Secrets Manager |
| Secrets Manager timeout | 0 (không timeout) | Mọi số nguyên không âm | SECRETS\_MANAGER\_TIMEOUT\_MILLIS | Timeout cho các request tới Secrets Manager (tính bằng mili giây) |
| Parameter Store timeout | 0 (không timeout) | Mọi số nguyên không âm | SSM\_PARAMETER\_STORE\_TIMEOUT\_MILLIS | Timeout cho các request tới Parameter Store (tính bằng mili giây) |

### 3.3. Làm việc với secret rotation

**📘 Theo docs AWS**

Nếu bạn rotate secret thường xuyên, thời gian cache mặc định 300 giây có thể khiến function dùng secret đã cũ. Bạn có hai lựa chọn để đảm bảo function dùng giá trị secret mới nhất:

- Giảm TTL của cache bằng cách đặt biến môi trường `SECRETS_MANAGER_TTL` thành giá trị thấp hơn (tính bằng giây). Ví dụ, đặt thành `60` đảm bảo function không bao giờ dùng một secret cũ hơn một phút.
- Dùng staging label `AWSCURRENT` hoặc `AWSPREVIOUS` trong request lấy secret để đảm bảo bạn nhận đúng version mình muốn:

```
secretsmanager/get?secretId=YOUR_SECRET_NAME&versionStage=AWSCURRENT
```

Chọn cách cân bằng tốt nhất giữa nhu cầu về hiệu năng và độ mới của dữ liệu. TTL thấp hơn nghĩa là gọi Secrets Manager thường xuyên hơn, nhưng đảm bảo bạn làm việc với giá trị secret mới nhất.

## 4. Dùng parameters utility của Powertools for AWS Lambda

**📘 Theo docs AWS**

Parameters utility của Powertools for AWS Lambda cung cấp một interface thống nhất để lấy secret từ nhiều provider, gồm Secrets Manager, Parameter Store và AppConfig. Nó xử lý cache, các phép biến đổi, và cho trải nghiệm phát triển tích hợp hơn so với cách dùng extension.

### 4.1. Lợi ích của parameters utility

**📘 Theo docs AWS**

- **Nhiều provider** - Lấy parameter từ Secrets Manager, Parameter Store và AppConfig bằng cùng một interface
- **Phép biến đổi có sẵn** - Tự động parse JSON, giải mã base64 và các phép biến đổi dữ liệu khác
- **Cache tích hợp** - Cache cấu hình được, có hỗ trợ TTL để giảm số API call
- **Type safety** - Hỗ trợ kiểu chặt chẽ trong TypeScript và các runtime được hỗ trợ khác
- **Xử lý lỗi** - Có sẵn logic retry và xử lý lỗi

### 4.2. Code ví dụ

**📘 Theo docs AWS**

Các ví dụ sau cho thấy cách lấy secret bằng Parameters utility trong các runtime khác nhau:

**Java**

Để xem ví dụ hoàn chỉnh và hướng dẫn thiết lập, xem [tài liệu Parameters utility](https://docs.aws.amazon.com/powertools/java/latest/utilities/parameters/).

Lấy secret từ Secrets Manager bằng Parameters utility của Powertools for AWS Lambda.

```java
import software.amazon.lambda.powertools.logging.Logging;
import software.amazon.lambda.powertools.parameters.SecretsProvider;
import software.amazon.lambda.powertools.parameters.ParamManager;
import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;

public class SecretHandler implements RequestHandler<Object, String> {
    
    private final SecretsProvider secretsProvider = ParamManager.getSecretsProvider();
    
    @Logging
    @Override
    public String handleRequest(Object input, Context context) {
        try {
            // Get secret with caching (default TTL: 5 seconds)
            String secretValue = secretsProvider.get("my-secret-name");
            
            // Get secret with custom TTL (300 seconds)
            String secretWithTtl = secretsProvider.withMaxAge(300).get("my-secret-name");
            
            // Get secret and transform JSON
            MySecret secretJson = secretsProvider.get("my-json-secret", MySecret.class);
            
            return "Successfully retrieved secrets";
            
        } catch (Exception e) {
            return "Error retrieving secret: " + e.getMessage();
        }
    }
    
    public static class MySecret {
        // Define your secret structure here
    }
}
```

**💡 Giải thích thêm**

Code mẫu này không khớp với tài liệu Powertools for AWS Lambda (Java) hiện tại:

| Trong mẫu | Trong tài liệu Powertools hiện tại |
| --- | --- |
| `powertools.parameters.SecretsProvider` | `powertools.parameters.secrets.SecretsProvider` |
| `ParamManager.getSecretsProvider()` | `SecretsProvider.builder()….build()` |
| `withMaxAge(300)` | `withMaxAge(300, SECONDS)`, phải có đơn vị |
| `get(name, MySecret.class)` | Gọi `withTransformation(Transformer.json)` trước |

Bản viết lại theo tài liệu đó (đã compile với Powertools 2.0.0, chưa chạy trên AWS):

```java
import static java.time.temporal.ChronoUnit.SECONDS;
import static software.amazon.lambda.powertools.parameters.transform.Transformer.json;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import software.amazon.awssdk.services.secretsmanager.SecretsManagerClient;
import software.amazon.lambda.powertools.parameters.secrets.SecretsProvider;

public class SecretHandler implements RequestHandler<Object, String> {

    private final SecretsProvider secretsProvider = SecretsProvider.builder()
            .withClient(SecretsManagerClient.builder().build())
            .build();

    @Override
    public String handleRequest(Object input, Context context) {
        String secretValue = secretsProvider.get("my-secret-name");

        String secretWithTtl = secretsProvider
                .withMaxAge(300, SECONDS)
                .get("my-secret-name");

        MySecret secretJson = secretsProvider
                .withTransformation(json)
                .get("my-json-secret", MySecret.class);

        return "Successfully retrieved secrets";
    }

    public static class MySecret {
        // Define your secret structure here
    }
}
```

### 4.3. Thiết lập và permission

**📘 Theo docs AWS**

Để dùng Parameters utility, bạn cần:

1. Cài Powertools for AWS Lambda cho runtime của bạn. Để biết chi tiết, xem [Powertools for AWS Lambda](03-21-04-powertools-for-lambda.md).
2. Thêm các IAM permission cần thiết vào execution role của function. Xem [Managing permissions in AWS Lambda](03-23-00-lambda-permissions.md) để biết chi tiết.
3. Cấu hình các thiết lập tùy chọn qua [biến môi trường](03-07-08-00-configuration-envvars.md).

Các IAM permission bắt buộc giống như với cách dùng extension. Utility tự động xử lý cache và các API call tới Secrets Manager theo cấu hình của bạn.

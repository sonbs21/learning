# Deploy Java Lambda Event Functions with .zip or JAR file archives

> Nguồn: **AWS Lambda Developer Guide — Deploy Java Lambda Event Functions with .zip or JAR file archives**
> <https://docs.aws.amazon.com/lambda/latest/dg/java-package.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Điều kiện tiên quyết](#1-điều-kiện-tiên-quyết)
2. [Công cụ và thư viện](#2-công-cụ-và-thư-viện)
3. [Build deployment package bằng Gradle](#3-build-deployment-package-bằng-gradle)
4. [Dùng layer cho dependency](#4-dùng-layer-cho-dependency)
5. [Build deployment package bằng Maven](#5-build-deployment-package-bằng-maven)
6. [Upload deployment package bằng Lambda console](#6-upload-deployment-package-bằng-lambda-console)
7. [Upload deployment package bằng AWS CLI](#7-upload-deployment-package-bằng-aws-cli)
8. [Upload deployment package bằng AWS SAM](#8-upload-deployment-package-bằng-aws-sam)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Code của AWS Lambda function gồm các script hoặc chương trình đã biên dịch, cùng các dependency của chúng. Bạn dùng một *deployment package* để deploy code function lên Lambda. Lambda hỗ trợ hai loại deployment package: container image và file nén .zip.

Trang này mô tả cách tạo deployment package dạng file .zip hoặc JAR, rồi dùng nó để deploy code function lên AWS Lambda bằng AWS Command Line Interface (AWS CLI).

> **Quan trọng**
>
> Java 25 bắt đầu hỗ trợ Ahead-of-Time (AOT) cache. Chúng tôi đặc biệt khuyến nghị không dùng AOT cache khi deploy function dưới dạng file .zip hoặc JAR, vì cache có thể gây hành vi không mong muốn khi Lambda cập nhật managed runtime. Xem thêm [Ahead-of-time (AOT) and CDS caches](03-04-05-06-java-customization.md).

## 1. Điều kiện tiên quyết

**📘 Theo docs AWS**

AWS CLI là công cụ mã nguồn mở để tương tác với các dịch vụ AWS bằng lệnh trong command line shell. Để hoàn thành các bước trong phần này, bạn phải có [AWS CLI version 2](https://docs.aws.amazon.com/cli/latest/userguide/getting-started-install.html).

## 2. Công cụ và thư viện

**📘 Theo docs AWS**

AWS cung cấp các thư viện sau cho Java function. Chúng có trên [Maven Central Repository](https://search.maven.org/search?q=g:com.amazonaws).

- [com.amazonaws:aws-lambda-java-core](https://github.com/aws/aws-lambda-java-libs/tree/master/aws-lambda-java-core) (bắt buộc) – Định nghĩa các interface cho handler method và context object mà runtime truyền vào handler. Nếu bạn tự định nghĩa kiểu input, đây là thư viện duy nhất bạn cần.
- [com.amazonaws:aws-lambda-java-events](https://github.com/aws/aws-lambda-java-libs/tree/master/aws-lambda-java-events) – Các kiểu input cho event từ những dịch vụ gọi Lambda Event Function.
- [com.amazonaws:aws-lambda-java-log4j2](https://github.com/aws/aws-lambda-java-libs/tree/master/aws-lambda-java-log4j2) – Thư viện appender cho Apache Log4j 2, dùng để thêm request ID của invocation hiện tại vào [function log](03-04-05-08-java-logging.md).
- [AWS SDK for Java 2.0](https://github.com/aws/aws-sdk-java-v2) – AWS SDK chính thức cho ngôn ngữ Java.
- [AWS Lambda Durable Execution SDK for Java](https://github.com/aws/aws-durable-execution-sdk-java) – Xây dựng ứng dụng nhiều bước và AI workflow đáng tin cậy, có thể checkpoint tiến độ, tự phục hồi sau lỗi và tạm dừng thực thi. Xem thêm [Lambda durable functions](03-12-00-durable-functions.md).

Thêm các thư viện này vào build definition như sau:

**Gradle**

```groovy
dependencies {
    implementation 'com.amazonaws:aws-lambda-java-core:1.2.2'
    implementation 'com.amazonaws:aws-lambda-java-events:3.11.1'
    runtimeOnly 'com.amazonaws:aws-lambda-java-log4j2:1.5.1'
    implementation 'software.amazon.lambda.durable:aws-durable-execution-sdk-java:1.0.1'
}
```

**Maven**

```xml
  <dependencies>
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
    <dependency>
      <groupId>com.amazonaws</groupId>
      <artifactId>aws-lambda-java-log4j2</artifactId>
      <version>1.5.1</version>
    </dependency>
    <dependency>
      <groupId>software.amazon.lambda.durable</groupId>
      <artifactId>aws-durable-execution-sdk-java</artifactId>
      <version>1.0.1</version>
    </dependency>
  </dependencies>
```

Để tạo deployment package, hãy biên dịch code function và các dependency thành một file .zip hoặc Java Archive (JAR) duy nhất. Với Gradle, [dùng build type `Zip`](#3-build-deployment-package-bằng-gradle). Với Apache Maven, [dùng Maven Shade plugin](#5-build-deployment-package-bằng-maven). Để upload deployment package, dùng Lambda console, Lambda API hoặc AWS Serverless Application Model (AWS SAM).

> **Lưu ý**
>
> Để giữ deployment package nhỏ, hãy đóng gói dependency của function vào layer. Layer cho phép bạn quản lý dependency độc lập, dùng chung cho nhiều function và chia sẻ với tài khoản khác. Xem thêm [Managing Lambda Event Function dependencies with layers](03-16-00-chapter-layers.md).

## 3. Build deployment package bằng Gradle

**📘 Theo docs AWS**

Để tạo deployment package chứa code function và dependency trong Gradle, dùng build type `Zip`. Đây là ví dụ từ một [file build.gradle mẫu đầy đủ](https://github.com/awsdocs/aws-lambda-developer-guide/blob/main/sample-apps/s3-java/build.gradle):

**Ví dụ build.gradle – Build task**

```
task buildZip(type: Zip) {
    into('lib') {
        from(jar)
        from(configurations.runtimeClasspath)
    }
}
```

Cấu hình build này tạo deployment package trong thư mục `build/distributions`. Bên trong câu lệnh `into('lib')`, task `jar` đóng gói một jar chứa các class chính của bạn vào thư mục tên `lib`. Ngoài ra, task `configurations.runtimeClassPath` copy các thư viện dependency từ classpath của bản build vào cùng thư mục `lib`.

**Ví dụ build.gradle – Dependencies**

```
dependencies {
    ...
    implementation 'com.amazonaws:aws-lambda-java-core:1.2.2'
    implementation 'com.amazonaws:aws-lambda-java-events:3.11.1'
    implementation 'org.apache.logging.log4j:log4j-api:2.17.1'
    implementation 'org.apache.logging.log4j:log4j-core:2.17.1'
    runtimeOnly 'org.apache.logging.log4j:log4j-slf4j18-impl:2.17.1'
    runtimeOnly 'com.amazonaws:aws-lambda-java-log4j2:1.5.1'
    ...
}
```

Lambda nạp các file JAR theo thứ tự bảng chữ cái Unicode. Nếu nhiều file JAR trong thư mục `lib` chứa cùng một class, class đầu tiên được dùng. Bạn có thể dùng shell script sau để xác định các class trùng lặp:

**Ví dụ test-zip.sh**

```
mkdir -p expanded
unzip path/to/my/function.zip -d expanded
find ./expanded/lib -name '*.jar' | xargs -n1 zipinfo -1 | grep '.*.class' | sort | uniq -c | sort
```

## 4. Dùng layer cho dependency

**📘 Theo docs AWS**

Bạn có thể đóng gói dependency của function vào layer để giữ deployment package nhỏ và quản lý dependency độc lập. Xem thêm [Working with layers for Java Lambda Event Functions](03-04-05-04-java-layers.md).

## 5. Build deployment package bằng Maven

**📘 Theo docs AWS**

Để build deployment package bằng Maven, dùng [Maven Shade plugin](https://maven.apache.org/plugins/maven-shade-plugin/). Plugin này tạo một file JAR chứa code function đã biên dịch và toàn bộ dependency của nó.

**Ví dụ pom.xml – Cấu hình plugin**

```xml
      <plugin>
        <groupId>org.apache.maven.plugins</groupId>
        <artifactId>maven-shade-plugin</artifactId>
        <version>3.2.2</version>
        <configuration>
          <createDependencyReducedPom>false</createDependencyReducedPom>
        </configuration>
        <executions>
          <execution>
            <phase>package</phase>
            <goals>
              <goal>shade</goal>
            </goals>
          </execution>
        </executions>
      </plugin>
```

Để build deployment package, dùng lệnh `mvn package`.

```
[INFO] Scanning for projects...
[INFO] -----------------------< com.example:java-maven >-----------------------
[INFO] Building java-maven-function 1.0-SNAPSHOT
[INFO] --------------------------------[ jar ]---------------------------------
...
[INFO] --- maven-jar-plugin:2.4:jar (default-jar) @ java-maven ---
[INFO] Building jar: target/java-maven-1.0-SNAPSHOT.jar
[INFO]
[INFO] --- maven-shade-plugin:3.2.2:shade (default) @ java-maven ---
[INFO] Including com.amazonaws:aws-lambda-java-core:jar:1.2.2 in the shaded jar.
[INFO] Including com.amazonaws:aws-lambda-java-events:jar:3.11.1 in the shaded jar.
[INFO] Including joda-time:joda-time:jar:2.6 in the shaded jar.
[INFO] Including com.google.code.gson:gson:jar:2.8.6 in the shaded jar.
[INFO] Replacing original artifact with shaded artifact.
[INFO] Replacing target/java-maven-1.0-SNAPSHOT.jar with target/java-maven-1.0-SNAPSHOT-shaded.jar
[INFO] ------------------------------------------------------------------------
[INFO] BUILD SUCCESS
[INFO] ------------------------------------------------------------------------
[INFO] Total time:  8.321 s
[INFO] Finished at: 2020-03-03T09:07:19Z
[INFO] ------------------------------------------------------------------------
```

Lệnh này tạo một file JAR trong thư mục `target`.

> **Lưu ý**
>
> Nếu bạn làm việc với [multi-release JAR (MRJAR)](https://openjdk.org/jeps/238), bạn phải đặt MRJAR (tức là shaded JAR do Maven Shade plugin tạo ra) vào thư mục `lib` và nén zip lại trước khi upload deployment package lên Lambda. Nếu không, Lambda có thể không giải nén file JAR đúng cách, khiến file `MANIFEST.MF` bị bỏ qua.

Nếu bạn dùng thư viện appender (`aws-lambda-java-log4j2`), bạn cũng phải cấu hình một transformer cho Maven Shade plugin. Thư viện transformer này gộp các phiên bản của một file cache xuất hiện cả trong thư viện appender lẫn trong Log4j.

**Ví dụ pom.xml – Cấu hình plugin với Log4j 2 appender**

```xml
      <plugin>
        <groupId>org.apache.maven.plugins</groupId>
        <artifactId>maven-shade-plugin</artifactId>
        <version>3.2.2</version>
        <configuration>
          <createDependencyReducedPom>false</createDependencyReducedPom>
        </configuration>
        <executions>
          <execution>
            <phase>package</phase>
            <goals>
              <goal>shade</goal>
            </goals>
            <configuration>
              <transformers>
                <transformer implementation="com.github.edwgiz.maven_shade_plugin.log4j2_cache_transformer.PluginsCacheFileTransformer">
                </transformer>
              </transformers>
            </configuration>
          </execution>
        </executions>
        <dependencies>
          <dependency>
            <groupId>com.github.edwgiz</groupId>
            <artifactId>maven-shade-plugin.log4j2-cachefile-transformer</artifactId>
            <version>2.13.0</version>
          </dependency>
        </dependencies>
      </plugin>
```

**💡 Giải thích thêm**

| | Gradle (`Zip`) | Maven (Shade plugin) |
| --- | --- | --- |
| Kết quả | Một file `.zip`, trong `lib/` có các JAR riêng rẽ | Một file JAR duy nhất, gộp code và mọi dependency |
| Nằm ở | `build/distributions` | `target` |
| Class trùng nhau | JAR đứng trước theo thứ tự tên được dùng | Trang này không nói |

## 6. Upload deployment package bằng Lambda console

**📘 Theo docs AWS**

Để tạo một Event Function mới, trước tiên bạn phải tạo function trong console, rồi upload file .zip hoặc JAR. Để cập nhật function có sẵn, mở trang của function đó, rồi làm theo cùng quy trình để thêm file .zip hoặc JAR đã cập nhật.

Nếu file deployment package nhỏ hơn 50MB, bạn có thể tạo hoặc cập nhật function bằng cách upload file trực tiếp từ máy local. Với file .zip hoặc JAR lớn hơn 50MB, bạn phải upload package lên Amazon S3 bucket trước. Để biết cách upload file lên Amazon S3 bucket bằng AWS Management Console, xem [Getting started with Amazon S3](https://docs.aws.amazon.com/AmazonS3/latest/userguide/GetStartedWithS3.html). Để upload file bằng AWS CLI, xem [Move objects](https://docs.aws.amazon.com/cli/latest/userguide/cli-services-s3-commands.html#using-s3-commands-managing-objects-move) trong *AWS CLI User Guide*.

> **Lưu ý**
>
> Bạn không thể đổi [loại deployment package](https://docs.aws.amazon.com/lambda/latest/api/API_CreateFunction.html#lambda-CreateFunction-request-PackageType) (.zip hoặc container image) của một function có sẵn. Ví dụ, bạn không thể chuyển một function dạng container image sang dùng file .zip. Bạn phải tạo function mới.

**Để tạo Event Function mới (console)**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console và chọn **Create Event Function**.
2. Chọn **Author from scratch**.
3. Trong **Basic information**, làm như sau:
   1. Ở **Function name**, nhập tên function.
   2. Ở **Runtime**, chọn runtime bạn muốn dùng.
   3. (Tùy chọn) Ở **Architecture**, chọn kiến trúc tập lệnh cho function. Mặc định là x86_64. Hãy đảm bảo deployment package .zip của function tương thích với kiến trúc bạn chọn.
4. (Tùy chọn) Trong **Permissions**, mở rộng **Change default execution role**. Bạn có thể tạo **Execution role** mới hoặc dùng role có sẵn.
5. Chọn **Create Event Function**. Lambda tạo một function 'Hello world' cơ bản dùng runtime bạn đã chọn.

**Để upload file .zip hoặc JAR từ máy local (console)**

1. Trong [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console, chọn function bạn muốn upload file .zip hoặc JAR.
2. Chọn tab **Code**.
3. Trong khung **Code source**, chọn **Upload from**.
4. Chọn **.zip or .jar file**.
5. Để upload file .zip hoặc JAR, làm như sau:
   1. Chọn **Upload**, rồi chọn file .zip hoặc JAR trong hộp chọn file.
   2. Chọn **Open**.
   3. Chọn **Save**.

**Để upload file .zip hoặc JAR từ Amazon S3 bucket (console)**

1. Trong [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console, chọn function bạn muốn upload file .zip hoặc JAR mới.
2. Chọn tab **Code**.
3. Trong khung **Code source**, chọn **Upload from**.
4. Chọn **Amazon S3 location**.
5. Dán Amazon S3 link URL của file .zip và chọn **Save**.

## 7. Upload deployment package bằng AWS CLI

**📘 Theo docs AWS**

Bạn có thể dùng [AWS CLI](https://docs.aws.amazon.com/cli/latest/userguide/getting-started-install.html) để tạo function mới hoặc cập nhật function có sẵn bằng file .zip hoặc JAR. Dùng lệnh [create-function](https://docs.aws.amazon.com/cli/latest/reference/lambda/create-function.html) và [update-function-code](https://docs.aws.amazon.com/cli/latest/reference/lambda/create-function.html) để deploy package .zip hoặc JAR. Nếu file nhỏ hơn 50MB, bạn có thể upload package từ một vị trí file trên máy build local. Với file lớn hơn, bạn phải upload package .zip hoặc JAR từ Amazon S3 bucket. Để biết cách upload file lên Amazon S3 bucket bằng AWS CLI, xem [Move objects](https://docs.aws.amazon.com/cli/latest/userguide/cli-services-s3-commands.html#using-s3-commands-managing-objects-move) trong *AWS CLI User Guide*.

> **Lưu ý**
>
> Nếu bạn upload file .zip hoặc JAR từ Amazon S3 bucket bằng AWS CLI, bucket phải nằm cùng AWS Region với function.

Để tạo function mới từ file .zip hoặc JAR bằng AWS CLI, bạn phải chỉ định:

- Tên function (`--function-name`)
- Runtime của function (`--runtime`)
- Amazon Resource Name (ARN) của [execution role](03-23-01-00-lambda-intro-execution-role.md) của function (`--role`)
- Tên handler method trong code function (`--handler`)

Bạn cũng phải chỉ định vị trí file .zip hoặc JAR. Nếu file nằm trong một thư mục trên máy build local, dùng tùy chọn `--zip-file` để chỉ đường dẫn file, như lệnh ví dụ sau.

```bash
aws lambda create-function --function-name myFunction \
--runtime java25 --handler example.handler \
--role arn:aws:iam::123456789012:role/service-role/my-lambda-role \
--zip-file fileb://myFunction.zip
```

Để chỉ định vị trí file .zip trong Amazon S3 bucket, dùng tùy chọn `--code` như lệnh ví dụ sau. Bạn chỉ cần dùng tham số `S3ObjectVersion` với các object có versioning.

```bash
aws lambda create-function --function-name myFunction \
--runtime java25 --handler example.handler \
--role arn:aws:iam::123456789012:role/service-role/my-lambda-role \
--code S3Bucket=amzn-s3-demo-bucket,S3Key=myFileName.zip,S3ObjectVersion=myObjectVersion
```

Để cập nhật function có sẵn bằng CLI, bạn chỉ định tên function bằng tham số `--function-name`. Bạn cũng phải chỉ định vị trí file .zip muốn dùng để cập nhật code. Nếu file .zip nằm trong một thư mục trên máy build local, dùng tùy chọn `--zip-file` để chỉ đường dẫn file, như lệnh ví dụ sau.

```bash
aws lambda update-function-code --function-name myFunction \
--zip-file fileb://myFunction.zip
```

Để chỉ định vị trí file .zip trong Amazon S3 bucket, dùng tùy chọn `--s3-bucket` và `--s3-key` như lệnh ví dụ sau. Bạn chỉ cần dùng tham số `--s3-object-version` với các object có versioning.

```bash
aws lambda update-function-code --function-name myFunction \
--s3-bucket amzn-s3-demo-bucket --s3-key myFileName.zip --s3-object-version myObject Version
```

**💡 Giải thích thêm**

- Trong lệnh cuối, docs viết `myObject Version` có dấu cách. Đây là lỗi gõ: phải viết liền như `myObjectVersion` ở lệnh tạo function phía trên, nếu không shell sẽ tách thành hai tham số.
- `example.handler` trong lệnh chỉ là giá trị giữ chỗ. Với class `OrderHandler` trong package `example`, giá trị đúng là `example.OrderHandler`.

## 8. Upload deployment package bằng AWS SAM

**📘 Theo docs AWS**

Bạn có thể dùng AWS SAM để tự động hóa việc deploy code function, cấu hình và dependency. AWS SAM là phần mở rộng của CloudFormation, cung cấp cú pháp đơn giản hơn để định nghĩa ứng dụng serverless. Template ví dụ sau định nghĩa một function có deployment package nằm trong thư mục `build/distributions` mà Gradle dùng:

**Ví dụ template.yml**

```yaml
AWSTemplateFormatVersion: '2010-09-09'
Transform: 'AWS::Serverless-2016-10-31'
Description: An AWS Lambda application that calls the Lambda API.
Resources:
  function:
    Type: AWS::Serverless::Function
    Properties:
      CodeUri: build/distributions/java-basic.zip
      Handler: example.Handler
      Runtime: java25
      Description: Java function
      MemorySize: 512
      Timeout: 10
      # Function's execution role
      Policies:
        - AWSLambdaBasicExecutionRole
        - AWSLambda_ReadOnlyAccess
        - AWSXrayWriteOnlyAccess
        - AWSLambdaVPCAccessExecutionRole
      Tracing: Active
```

Để tạo function, dùng lệnh `package` và `deploy`. Các lệnh này là phần tùy biến của AWS CLI. Chúng bọc các lệnh khác để upload deployment package lên Amazon S3, viết lại template với URI của object, và cập nhật code của function.

Script ví dụ sau chạy Gradle build và upload deployment package mà nó tạo ra. Nó tạo một CloudFormation stack vào lần chạy đầu tiên. Nếu stack đã tồn tại, script sẽ cập nhật stack đó.

**Ví dụ deploy.sh**

```
#!/bin/bash
set -eo pipefail
aws cloudformation package --template-file template.yml --s3-bucket MY_BUCKET --output-template-file out.yml
aws cloudformation deploy --template-file out.yml --stack-name java-basic --capabilities CAPABILITY_NAMED_IAM
```

Để xem ví dụ hoàn chỉnh chạy được, xem các ứng dụng mẫu sau:

**Các ứng dụng Lambda mẫu bằng Java**

- [example-java](https://github.com/awsdocs/aws-lambda-developer-guide/tree/main/sample-apps/example-java) – Một Java Event Function minh họa cách dùng Lambda để xử lý đơn hàng. Function này cho thấy cách định nghĩa và deserialize một input event object tự tạo, dùng AWS SDK và xuất log.
- [java-basic](https://github.com/awsdocs/aws-lambda-developer-guide/tree/main/sample-apps/java-basic) – Tập hợp các Java function tối giản, có unit test và cấu hình logging thay đổi được.
- [java-events](https://github.com/awsdocs/aws-lambda-developer-guide/tree/main/sample-apps/java-events) – Tập hợp các Java function chứa code khung cho việc xử lý event từ nhiều dịch vụ như Amazon API Gateway, Amazon SQS và Amazon Kinesis. Các function này dùng phiên bản mới nhất của thư viện [aws-lambda-java-events](#2-công-cụ-và-thư-viện) (3.0.0 trở lên). Các ví dụ này không cần AWS SDK làm dependency.
- [s3-java](https://github.com/awsdocs/aws-lambda-developer-guide/tree/main/sample-apps/s3-java) – Một Java function xử lý notification event từ Amazon S3 và dùng Java Class Library (JCL) để tạo thumbnail từ các file ảnh được upload.
- [layer-java](https://github.com/awsdocs/aws-lambda-developer-guide/tree/main/sample-apps/layer-java) – Một Java function minh họa cách dùng Lambda layer để đóng gói dependency tách biệt khỏi code function chính.

**💡 Giải thích thêm**

Docs nói script "chạy Gradle build", nhưng `deploy.sh` ở trên chỉ có bước `package` và `deploy`, không có lệnh Gradle. Bạn cần tự build trước, để có file `.zip` trong `build/distributions`.

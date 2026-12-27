# Deploy Java Lambda Event Functions with container images

> Nguồn: **AWS Lambda Developer Guide — Deploy Java Lambda Event Functions with container images**
> <https://docs.aws.amazon.com/lambda/latest/dg/java-image.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [AWS base image cho Java](#1-aws-base-image-cho-java)
2. [Dùng AWS base image cho Java](#2-dùng-aws-base-image-cho-java)
   - [2.1 Điều kiện tiên quyết](#21-điều-kiện-tiên-quyết)
   - [2.2 Tạo image từ base image](#22-tạo-image-từ-base-image)
   - [2.3 (Tùy chọn) Test image ở local](#23-tùy-chọn-test-image-ở-local)
   - [2.4 Deploy image](#24-deploy-image)
3. [Dùng base image khác với runtime interface client](#3-dùng-base-image-khác-với-runtime-interface-client)
   - [3.1 Điều kiện tiên quyết](#31-điều-kiện-tiên-quyết)
   - [3.2 Tạo image từ base image khác](#32-tạo-image-từ-base-image-khác)
   - [3.3 (Tùy chọn) Test image ở local](#33-tùy-chọn-test-image-ở-local)
   - [3.4 Deploy image](#34-deploy-image)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Có ba cách để build container image cho một Java Lambda Event Function:

- [Dùng AWS base image cho Java](#2-dùng-aws-base-image-cho-java)

  Các [AWS base image](03-07-02-images-create.md) được nạp sẵn một language runtime, một runtime interface client để quản lý tương tác giữa Lambda và code function, và một runtime interface emulator để test ở local.

- [Dùng AWS OS-only base image](03-07-02-images-create.md)

  [AWS OS-only base image](https://gallery.ecr.aws/lambda/provided) chứa một bản phân phối Amazon Linux và [runtime interface emulator](https://github.com/aws/aws-lambda-runtime-interface-emulator/). Các image này thường được dùng để tạo container image cho các ngôn ngữ biên dịch, như [Go](https://docs.aws.amazon.com/lambda/latest/dg/go-image.html#go-image-provided) và [Rust](https://docs.aws.amazon.com/lambda/latest/dg/lambda-rust.html), và cho ngôn ngữ hoặc phiên bản ngôn ngữ mà Lambda không cung cấp base image, như Node.js 19. Bạn cũng có thể dùng OS-only base image để triển khai [custom runtime](03-06-01-03-00-runtimes-custom.md). Để image tương thích với Lambda, bạn phải đưa [runtime interface client cho Java](#3-dùng-base-image-khác-với-runtime-interface-client) vào image.

- [Dùng base image không phải của AWS](#3-dùng-base-image-khác-với-runtime-interface-client)

  Bạn có thể dùng một base image khác từ container registry khác, như Alpine Linux hoặc Debian. Bạn cũng có thể dùng image tùy chỉnh do tổ chức của bạn tạo. Để image tương thích với Lambda, bạn phải đưa [runtime interface client cho Java](#3-dùng-base-image-khác-với-runtime-interface-client) vào image.

> **Mẹo**
>
> Để giảm thời gian cần để Lambda container function chuyển sang trạng thái active, xem [Use multi-stage builds](https://docs.docker.com/build/building/multi-stage/) trong tài liệu Docker. Để build container image hiệu quả, làm theo [Best practices for writing Dockerfiles](https://docs.docker.com/develop/develop-images/dockerfile_best-practices/).

Trang này giải thích cách build, test và deploy container image cho Lambda.

**💡 Giải thích thêm**

| Thành phần | Vai trò | Có sẵn trong AWS base image cho Java? |
| --- | --- | --- |
| Language runtime | Chạy code Java | Có |
| Runtime interface client | Cầu nối giữa Lambda và code của bạn. **Bắt buộc** | Có |
| Runtime interface emulator | Giả lập Lambda để test ở local | Có |

Dùng base image khác thì bạn phải tự thêm runtime interface client. Vì vậy cách đầu tiên là ít việc nhất.

## 1. AWS base image cho Java

**📘 Theo docs AWS**

AWS cung cấp các base image sau cho Java:

| Tag | Runtime | Hệ điều hành | Dockerfile | Ngày deprecation |
| --- | --- | --- | --- | --- |
| 25 | Java 25 | Amazon Linux 2023 | [Dockerfile cho Java 25 trên GitHub](https://github.com/aws/aws-lambda-base-images/blob/java25/Dockerfile.java25) | 30/06/2029 |
| 21 | Java 21 | Amazon Linux 2023 | [Dockerfile cho Java 21 trên GitHub](https://github.com/aws/aws-lambda-base-images/blob/java21/Dockerfile.java21) | 30/06/2029 |
| 17.al2023 | Java 17 | Amazon Linux 2023 | [Dockerfile cho Java 17 trên GitHub](https://github.com/aws/aws-lambda-base-images/blob/java17.al2023/Dockerfile.java17.al2023) | 30/06/2029 |
| 11.al2023 | Java 11 | Amazon Linux 2023 | [Dockerfile cho Java 11 trên GitHub](https://github.com/aws/aws-lambda-base-images/blob/java11.al2023/Dockerfile.java11.al2023) | 30/06/2029 |
| 8.al2023 | Java 8 | Amazon Linux 2023 | [Dockerfile cho Java 8 trên GitHub](https://github.com/aws/aws-lambda-base-images/blob/java8.al2023/Dockerfile.java8.al2023) | 30/06/2029 |
| 17 | Java 17 | Amazon Linux 2 | [Dockerfile cho Java 17 trên GitHub](https://github.com/aws/aws-lambda-base-images/blob/java17/Dockerfile.java17) | 30/06/2027 |
| 11 | Java 11 | Amazon Linux 2 | [Dockerfile cho Java 11 trên GitHub](https://github.com/aws/aws-lambda-base-images/blob/java11/Dockerfile.java11) | 30/06/2027 |
| 8.al2 | Java 8 | Amazon Linux 2 | [Dockerfile cho Java 8 trên GitHub](https://github.com/aws/aws-lambda-base-images/blob/java8.al2/Dockerfile.java8.al2) | 30/06/2027 |

Amazon ECR repository: [gallery.ecr.aws/lambda/java](https://gallery.ecr.aws/lambda/java)

Các base image từ Java 21 trở lên dựa trên [Amazon Linux 2023 minimal container image](https://docs.aws.amazon.com/linux/al2023/ug/minimal-container.html). Các base image trước đó dùng Amazon Linux 2. AL2023 có một số ưu điểm so với Amazon Linux 2, gồm kích thước deploy nhỏ hơn và phiên bản mới hơn của các thư viện như `glibc`.

Các image dựa trên AL2023 dùng `microdnf` (symlink thành `dnf`) làm package manager thay cho `yum`, vốn là package manager mặc định trong Amazon Linux 2. `microdnf` là một bản triển khai độc lập của `dnf`. Để xem danh sách package có trong các image dựa trên AL2023, xem các cột **Minimal Container** trong [Comparing packages installed on Amazon Linux 2023 Container Images](https://docs.aws.amazon.com/linux/al2023/ug/al2023-container-image-types.html). Để biết thêm về khác biệt giữa AL2023 và Amazon Linux 2, xem [Introducing the Amazon Linux 2023 runtime for AWS Lambda](https://aws.amazon.com/blogs/compute/introducing-the-amazon-linux-2023-runtime-for-aws-lambda/) trên AWS Compute Blog.

> **Lưu ý**
>
> Để chạy các image dựa trên AL2023 ở local, kể cả với AWS Serverless Application Model (AWS SAM), bạn phải dùng Docker phiên bản 20.10.10 trở lên.

**💡 Giải thích thêm**

Câu "các base image trước đó dùng Amazon Linux 2" không khớp hoàn toàn với bảng: Java 17, 11 và 8 cũng có bản AL2023, là các tag có đuôi `.al2023`. Tag `17` và `11` không có đuôi vẫn là Amazon Linux 2.

## 2. Dùng AWS base image cho Java

### 2.1 Điều kiện tiên quyết

**📘 Theo docs AWS**

Để hoàn thành các bước trong phần này, bạn phải có:

- Java (ví dụ, [Amazon Corretto](https://aws.amazon.com/corretto))
- [Apache Maven](https://maven.apache.org/) hoặc [Gradle](https://gradle.org/install/)
- [AWS CLI version 2](https://docs.aws.amazon.com/cli/latest/userguide/getting-started-install.html)
- [Docker](https://docs.docker.com/get-docker) (phiên bản tối thiểu 25.0.0)
- [Plugin buildx](https://github.com/docker/buildx/blob/master/README.md) của Docker.

### 2.2 Tạo image từ base image

**📘 Theo docs AWS**

#### Maven

1. Chạy lệnh sau để tạo một Maven project bằng [archetype cho Lambda](https://github.com/aws/aws-sdk-java-v2/tree/master/archetypes/archetype-lambda). Các tham số sau là bắt buộc:

   - **service** – AWS service client sẽ dùng trong Lambda function. Để xem danh sách có sẵn, xem [aws-sdk-java-v2/services](https://github.com/aws/aws-sdk-java-v2/tree/master/services) trên GitHub.
   - **region** – AWS Region nơi bạn muốn tạo Lambda function.
   - **groupId** – Package namespace đầy đủ của ứng dụng.
   - **artifactId** – Tên project. Đây sẽ là tên thư mục của project.

   Trên Linux và macOS, chạy lệnh này:

```
mvn -B archetype:generate \
   -DarchetypeGroupId=software.amazon.awssdk \
   -DarchetypeArtifactId=archetype-lambda -Dservice=s3 -Dregion=US_WEST_2 \
   -DgroupId=com.example.myapp \
   -DartifactId=myapp
```

   Trong PowerShell, chạy lệnh này:

```powershell
mvn -B archetype:generate `
   "-DarchetypeGroupId=software.amazon.awssdk" `
   "-DarchetypeArtifactId=archetype-lambda" "-Dservice=s3" "-Dregion=US_WEST_2" `
   "-DgroupId=com.example.myapp" `
   "-DartifactId=myapp"
```

   Maven archetype cho Lambda được cấu hình sẵn để compile với Java SE 8 và có một dependency tới AWS SDK for Java. Nếu bạn tạo project bằng archetype khác hoặc cách khác, bạn phải [cấu hình Java compiler cho Maven](https://docs.aws.amazon.com/sdk-for-java/latest/developer-guide/setup-project-maven.html#configure-maven-compiler) và [khai báo SDK làm dependency](https://docs.aws.amazon.com/sdk-for-java/latest/developer-guide/setup-project-maven.html#configure-maven-compiler).

2. Mở thư mục `myapp/src/main/java/com/example/myapp` và tìm file `App.java`. Đây là code của Lambda function. Bạn có thể dùng code mẫu có sẵn để test, hoặc thay bằng code của bạn.

3. Quay lại thư mục gốc của project, rồi tạo một Dockerfile mới với cấu hình sau:

   - Đặt thuộc tính `FROM` thành [URI của base image](https://gallery.ecr.aws/lambda/java).
   - Đặt tham số `CMD` thành Lambda function handler.

   Lưu ý rằng Dockerfile ví dụ không có [chỉ thị USER](https://docs.docker.com/reference/dockerfile/#user). Khi bạn deploy container image lên Lambda, Lambda tự động định nghĩa một Linux user mặc định với least-privileged permission. Điều này khác với hành vi Docker tiêu chuẩn, vốn mặc định dùng user `root` khi không có chỉ thị `USER`.

   **Ví dụ Dockerfile**

```dockerfile
FROM public.ecr.aws/lambda/java:21
  
# Copy function code and runtime dependencies from Maven layout
COPY target/classes ${LAMBDA_TASK_ROOT}
COPY target/dependency/* ${LAMBDA_TASK_ROOT}/lib/
    
# Set the CMD to your handler (could also be done as a parameter override outside of the Dockerfile)
CMD [ "com.example.myapp.App::handleRequest" ]
```

4. Compile project và thu thập các runtime dependency.

```
mvn compile dependency:copy-dependencies -DincludeScope=runtime
```

5. Build Docker image bằng lệnh [docker build](https://docs.docker.com/engine/reference/commandline/build/). Ví dụ sau đặt tên image là `docker-image` và gán [tag](https://docs.docker.com/engine/reference/commandline/build/#tag) `test`. Để image tương thích với Lambda, bạn phải dùng tùy chọn `--provenance=false`.

```
docker buildx build --platform linux/amd64 --provenance=false -t docker-image:test .
```

   > **Lưu ý**
   >
   > Lệnh này chỉ định tùy chọn `--platform linux/amd64` để đảm bảo container tương thích với Lambda execution environment, bất kể kiến trúc của máy build. Nếu bạn định tạo Lambda function dùng kiến trúc tập lệnh ARM64, hãy nhớ đổi lệnh sang tùy chọn `--platform linux/arm64`.

#### Gradle

1. Tạo thư mục cho project, rồi chuyển vào thư mục đó.

```
mkdir example
cd example
```

2. Chạy lệnh sau để Gradle sinh một Java application project mới trong thư mục `example` trong môi trường của bạn. Ở **Select build script DSL**, chọn **2: Groovy**.

```
gradle init --type java-application
```

3. Mở thư mục `/example/app/src/main/java/example` và tìm file `App.java`. Đây là code của Lambda function. Bạn có thể dùng code mẫu sau để test, hoặc thay bằng code của bạn.

   **Ví dụ App.java**

```java
package com.example;
import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
public class App implements RequestHandler<Object, String> {
    public String handleRequest(Object input, Context context) {
        return "Hello world!";
    }
}
```

4. Mở file `build.gradle`. Nếu bạn dùng code function mẫu ở bước trước, thay nội dung của `build.gradle` bằng nội dung sau. Nếu bạn dùng code function của riêng mình, sửa file `build.gradle` theo nhu cầu.

   **Ví dụ build.gradle (Groovy DSL)**

```
plugins {
  id 'java'
}
group 'com.example'
version '1.0-SNAPSHOT'
sourceCompatibility = 1.8
repositories {
  mavenCentral()
}
dependencies {
  implementation 'com.amazonaws:aws-lambda-java-core:1.2.1'
}
jar {
  manifest {
      attributes 'Main-Class': 'com.example.App'
  }
}
```

5. Lệnh `gradle init` ở bước 2 cũng sinh một test case giả trong thư mục `app/test`. Trong phạm vi hướng dẫn này, bỏ qua việc chạy test bằng cách xóa thư mục `/test`.

6. Build project.

```
gradle build
```

7. Trong thư mục gốc của project (`/example`), tạo một Dockerfile với cấu hình sau:

   - Đặt thuộc tính `FROM` thành [URI của base image](https://gallery.ecr.aws/lambda/java).
   - Dùng lệnh COPY để copy code function và các runtime dependency vào `{LAMBDA_TASK_ROOT}`, một [environment variable do Lambda định nghĩa](03-07-08-00-configuration-envvars.md).
   - Đặt tham số `CMD` thành Lambda function handler.

   Lưu ý rằng Dockerfile ví dụ không có [chỉ thị USER](https://docs.docker.com/reference/dockerfile/#user). Khi bạn deploy container image lên Lambda, Lambda tự động định nghĩa một Linux user mặc định với least-privileged permission. Điều này khác với hành vi Docker tiêu chuẩn, vốn mặc định dùng user `root` khi không có chỉ thị `USER`.

   **Ví dụ Dockerfile**

```dockerfile
FROM public.ecr.aws/lambda/java:21
  
# Copy function code and runtime dependencies from Gradle layout
COPY app/build/classes/java/main ${LAMBDA_TASK_ROOT}
  
# Set the CMD to your handler (could also be done as a parameter override outside of the Dockerfile)
CMD [ "com.example.App::handleRequest" ]
```

8. Build Docker image bằng lệnh [docker build](https://docs.docker.com/engine/reference/commandline/build/). Ví dụ sau đặt tên image là `docker-image` và gán [tag](https://docs.docker.com/engine/reference/commandline/build/#tag) `test`. Để image tương thích với Lambda, bạn phải dùng tùy chọn `--provenance=false`.

```
docker buildx build --platform linux/amd64 --provenance=false -t docker-image:test .
```

   > **Lưu ý**
   >
   > Lệnh này chỉ định tùy chọn `--platform linux/amd64` để đảm bảo container tương thích với Lambda execution environment, bất kể kiến trúc của máy build. Nếu bạn định tạo Lambda function dùng kiến trúc tập lệnh ARM64, hãy nhớ đổi lệnh sang tùy chọn `--platform linux/arm64`.

**💡 Giải thích thêm**

- Archetype của Maven compile với Java 8, còn Dockerfile mẫu dùng `java:21`. Hai phiên bản khác nhau nhưng không mâu thuẫn: JVM mới chạy được bytecode compile cho Java cũ.
- Dockerfile của Maven copy cả `target/classes` lẫn `target/dependency`. Dockerfile của Gradle chỉ copy class, dù phần chữ nói copy cả runtime dependency. Nếu code của bạn cần thêm thư viện khi chạy, bạn phải tự copy chúng.

### 2.3 (Tùy chọn) Test image ở local

**📘 Theo docs AWS**

1. Khởi động Docker image bằng lệnh **docker run**. Trong ví dụ này, `docker-image` là tên image và `test` là tag.

```
docker run --platform linux/amd64 -p 9000:8080 docker-image:test
```

   Lệnh này chạy image dưới dạng container và tạo một local endpoint tại `localhost:9000/2015-03-31/functions/function/invocations`.

   > **Lưu ý**
   >
   > Nếu bạn build Docker image cho kiến trúc tập lệnh ARM64, hãy nhớ dùng tùy chọn `--platform linux/arm64` thay cho `--platform linux/amd64`.

2. Từ một cửa sổ terminal mới, post một event tới local endpoint.

   **Linux/macOS**

   Trên Linux và macOS, chạy lệnh `curl` sau:

```
curl "http://localhost:9000/2015-03-31/functions/function/invocations" -d '{}'
```

   Lệnh này gọi function với một event rỗng và trả về response. Nếu bạn dùng code function của riêng mình thay cho code mẫu, bạn có thể muốn gọi function với một JSON payload. Ví dụ:

```
curl "http://localhost:9000/2015-03-31/functions/function/invocations" -d '{"payload":"hello world!"}'
```

   **PowerShell**

   Trong PowerShell, chạy lệnh `Invoke-WebRequest` sau:

```powershell
Invoke-WebRequest -Uri "http://localhost:9000/2015-03-31/functions/function/invocations" -Method Post -Body '{}' -ContentType "application/json"
```

   Lệnh này gọi function với một event rỗng và trả về response. Nếu bạn dùng code function của riêng mình thay cho code mẫu, bạn có thể muốn gọi function với một JSON payload. Ví dụ:

```powershell
Invoke-WebRequest -Uri "http://localhost:9000/2015-03-31/functions/function/invocations" -Method Post -Body '{"payload":"hello world!"}' -ContentType "application/json"
```

3. Lấy container ID.

```
docker ps
```

4. Dùng lệnh [docker kill](https://docs.docker.com/engine/reference/commandline/kill/) để dừng container. Trong lệnh này, thay `3766c4ab331c` bằng container ID ở bước trước.

```
docker kill 3766c4ab331c
```

### 2.4 Deploy image

**📘 Theo docs AWS**

**Để upload image lên Amazon ECR và tạo Lambda function**

1. Chạy lệnh [get-login-password](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/ecr/get-login-password.html) để xác thực Docker CLI với Amazon ECR registry của bạn.

   - Đặt giá trị `--region` thành AWS Region nơi bạn muốn tạo Amazon ECR repository.
   - Thay `111122223333` bằng AWS account ID của bạn.

```
aws ecr get-login-password --region us-east-1 | docker login --username AWS --password-stdin 111122223333.dkr.ecr.us-east-1.amazonaws.com
```

2. Tạo một repository trong Amazon ECR bằng lệnh [create-repository](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/ecr/create-repository.html).

```
aws ecr create-repository --repository-name hello-world --region us-east-1 --image-scanning-configuration scanOnPush=true --image-tag-mutability MUTABLE
```

   > **Lưu ý**
   >
   > Amazon ECR repository phải nằm cùng AWS Region với Lambda function.

   Nếu thành công, bạn sẽ thấy response như sau:

```
{
    "repository": {
        "repositoryArn": "arn:aws:ecr:us-east-1:111122223333:repository/hello-world",
        "registryId": "111122223333",
        "repositoryName": "hello-world",
        "repositoryUri": "111122223333.dkr.ecr.us-east-1.amazonaws.com/hello-world",
        "createdAt": "2023-03-09T10:39:01+00:00",
        "imageTagMutability": "MUTABLE",
        "imageScanningConfiguration": {
            "scanOnPush": true
        },
        "encryptionConfiguration": {
            "encryptionType": "AES256"
        }
    }
}
```

3. Copy `repositoryUri` từ output ở bước trước.

4. Chạy lệnh [docker tag](https://docs.docker.com/engine/reference/commandline/tag/) để gắn tag cho local image vào Amazon ECR repository làm phiên bản mới nhất. Trong lệnh này:

   - `docker-image:test` là tên và [tag](https://docs.docker.com/engine/reference/commandline/build/#tag) của Docker image. Đây là tên image và tag bạn đã chỉ định trong lệnh `docker build`.
   - Thay `<ECRrepositoryUri>` bằng `repositoryUri` bạn đã copy. Nhớ thêm `:latest` ở cuối URI.

```
docker tag docker-image:test <ECRrepositoryUri>:latest
```

   Ví dụ:

```
docker tag docker-image:test 111122223333.dkr.ecr.us-east-1.amazonaws.com/hello-world:latest
```

5. Chạy lệnh [docker push](https://docs.docker.com/engine/reference/commandline/push/) để đẩy local image lên Amazon ECR repository. Nhớ thêm `:latest` ở cuối repository URI.

```
docker push 111122223333.dkr.ecr.us-east-1.amazonaws.com/hello-world:latest
```

6. [Tạo execution role](03-23-01-00-lambda-intro-execution-role.md) cho function, nếu bạn chưa có. Bạn cần Amazon Resource Name (ARN) của role ở bước tiếp theo.

7. Tạo Lambda function. Ở `ImageUri`, chỉ định repository URI đã có ở trên. Nhớ thêm `:latest` ở cuối URI.

```
aws lambda create-function \
  --function-name hello-world \
  --package-type Image \
  --code ImageUri=111122223333.dkr.ecr.us-east-1.amazonaws.com/hello-world:latest \
  --role arn:aws:iam::111122223333:role/lambda-ex
```

   > **Lưu ý**
   >
   > Bạn có thể tạo function bằng image nằm trong một tài khoản AWS khác, miễn là image ở cùng Region với Lambda function. Xem thêm [Amazon ECR cross-account permissions](03-07-02-images-create.md).

8. Gọi function.

```
aws lambda invoke --function-name hello-world response.json
```

   Bạn sẽ thấy response như sau:

```
{
  "ExecutedVersion": "$LATEST", 
  "StatusCode": 200
}
```

9. Để xem output của function, kiểm tra file `response.json`.

Để cập nhật code function, bạn phải build lại image, upload image mới lên Amazon ECR repository, rồi dùng lệnh [update-function-code](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/update-function-code.html) để deploy image lên Lambda function.

Lambda phân giải image tag thành một image digest cụ thể. Nghĩa là nếu bạn trỏ image tag đã dùng để deploy function sang một image mới trong Amazon ECR, Lambda không tự động cập nhật function để dùng image mới.

Để deploy image mới lên cùng Lambda function, bạn phải dùng lệnh [update-function-code](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/update-function-code.html), kể cả khi image tag trong Amazon ECR vẫn giữ nguyên. Trong ví dụ sau, tùy chọn `--publish` tạo một version mới của function từ container image đã cập nhật.

```
aws lambda update-function-code \
  --function-name hello-world \
  --image-uri 111122223333.dkr.ecr.us-east-1.amazonaws.com/hello-world:latest \
  --publish
```

**💡 Giải thích thêm**

- Luồng tổng quát: **build image → đăng nhập ECR → tạo repository → tag → push → tạo function → invoke**.
- **Tag** (như `latest`) là nhãn có thể chuyển sang image khác. **Digest** định danh đúng một image cụ thể. Lambda ghi nhớ digest, nên chỉ push lại `latest` thì function vẫn chạy image cũ. Phải chạy `update-function-code`.

## 3. Dùng base image khác với runtime interface client

**📘 Theo docs AWS**

Nếu bạn dùng [OS-only base image](03-07-02-images-create.md) hoặc một base image khác, bạn phải đưa runtime interface client vào image. Runtime interface client mở rộng [Runtime API](03-06-01-03-01-runtimes-api.md), thứ quản lý tương tác giữa Lambda và code function.

Cài runtime interface client cho Java trong Dockerfile, hoặc làm dependency trong project. Ví dụ, để cài runtime interface client bằng Maven, thêm nội dung sau vào file `pom.xml`:

```xml
<dependency>
    <groupId>com.amazonaws</groupId>
    <artifactId>aws-lambda-java-runtime-interface-client</artifactId>
    <version>2.3.2</version>
</dependency>
```

Để xem chi tiết package, xem [AWS Lambda Java Runtime Interface Client](https://mvnrepository.com/artifact/com.amazonaws/aws-lambda-java-runtime-interface-client) trong Maven Central Repository. Bạn cũng có thể xem source code của runtime interface client trong GitHub repository [AWS Lambda Java Support Libraries](https://github.com/aws/aws-lambda-java-libs/tree/main/aws-lambda-java-runtime-interface-client).

Ví dụ sau minh họa cách build container image cho Java bằng một [Amazon Corretto image](https://gallery.ecr.aws/amazoncorretto/amazoncorretto). Amazon Corretto là một bản phân phối Open Java Development Kit (OpenJDK) miễn phí, đa nền tảng và sẵn sàng cho production. Maven project có runtime interface client làm dependency.

### 3.1 Điều kiện tiên quyết

**📘 Theo docs AWS**

Để hoàn thành các bước trong phần này, bạn phải có:

- Java (ví dụ, [Amazon Corretto](https://aws.amazon.com/corretto))
- [Apache Maven](https://maven.apache.org/)
- [AWS CLI version 2](https://docs.aws.amazon.com/cli/latest/userguide/getting-started-install.html)
- [Docker](https://docs.docker.com/get-docker) (phiên bản tối thiểu 25.0.0)
- [Plugin buildx](https://github.com/docker/buildx/blob/master/README.md) của Docker.

### 3.2 Tạo image từ base image khác

**📘 Theo docs AWS**

1. Tạo một Maven project. Các tham số sau là bắt buộc:

   - **groupId** – Package namespace đầy đủ của ứng dụng.
   - **artifactId** – Tên project. Đây sẽ là tên thư mục của project.

   **Linux/macOS**

```
mvn -B archetype:generate \
   -DarchetypeArtifactId=maven-archetype-quickstart \
   -DgroupId=example \
   -DartifactId=myapp \
   -DinteractiveMode=false
```

   **PowerShell**

```powershell
mvn -B archetype:generate `
   -DarchetypeArtifactId=maven-archetype-quickstart `
   -DgroupId=example `
   -DartifactId=myapp `
   -DinteractiveMode=false
```

2. Mở thư mục project.

```
cd myapp
```

3. Mở file `pom.xml` và thay nội dung bằng nội dung sau. File này có [aws-lambda-java-runtime-interface-client](https://github.com/aws/aws-lambda-java-libs/tree/main/aws-lambda-java-runtime-interface-client) làm dependency. Ngoài ra, bạn có thể cài runtime interface client trong Dockerfile. Tuy nhiên, cách đơn giản nhất là đưa thư viện vào làm dependency.

```
<project xmlns="http://maven.apache.org/POM/4.0.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
  xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/maven-v4_0_0.xsd">
  <modelVersion>4.0.0</modelVersion>
  <groupId>example</groupId>
  <artifactId>hello-lambda</artifactId>
  <packaging>jar</packaging>
  <version>1.0-SNAPSHOT</version>
  <name>hello-lambda</name>
  <url>http://maven.apache.org</url>
  <properties>
    <maven.compiler.source>1.8</maven.compiler.source>
    <maven.compiler.target>1.8</maven.compiler.target>
  </properties>
  <dependencies>
    <dependency>
      <groupId>com.amazonaws</groupId>
      <artifactId>aws-lambda-java-runtime-interface-client</artifactId>
      <version>2.3.2</version>
    </dependency>
  </dependencies>
  <build>
    <plugins>
      <plugin>
        <groupId>org.apache.maven.plugins</groupId>
        <artifactId>maven-dependency-plugin</artifactId>
        <version>3.1.2</version>
        <executions>
          <execution>
            <id>copy-dependencies</id>
            <phase>package</phase>
            <goals>
              <goal>copy-dependencies</goal>
            </goals>
          </execution>
        </executions>
      </plugin>
    </plugins>
  </build>
</project>
```

4. Mở thư mục `myapp/src/main/java/com/example/myapp` và tìm file `App.java`. Đây là code của Lambda function. Thay code bằng nội dung sau.

   **Ví dụ function handler**

```java
package example;

public class App {
    public static String sayHello() {
        return "Hello world!";
    }
}
```

5. Lệnh `mvn -B archetype:generate` ở bước 1 cũng sinh một test case giả trong thư mục `src/test`. Trong phạm vi hướng dẫn này, bỏ qua việc chạy test bằng cách xóa toàn bộ thư mục `/test` được sinh ra.

6. Quay lại thư mục gốc của project, rồi tạo một Dockerfile mới. Dockerfile ví dụ sau dùng một [Amazon Corretto image](https://gallery.ecr.aws/amazoncorretto/amazoncorretto). Amazon Corretto là một bản phân phối OpenJDK miễn phí, đa nền tảng và sẵn sàng cho production.

   - Đặt thuộc tính `FROM` thành URI của base image.
   - Đặt `ENTRYPOINT` thành module mà bạn muốn Docker container chạy khi khởi động. Trong trường hợp này, module là runtime interface client.
   - Đặt tham số `CMD` thành Lambda function handler.

   Lưu ý rằng Dockerfile ví dụ không có [chỉ thị USER](https://docs.docker.com/reference/dockerfile/#user). Khi bạn deploy container image lên Lambda, Lambda tự động định nghĩa một Linux user mặc định với least-privileged permission. Điều này khác với hành vi Docker tiêu chuẩn, vốn mặc định dùng user `root` khi không có chỉ thị `USER`.

   **Ví dụ Dockerfile**

```dockerfile
FROM public.ecr.aws/amazoncorretto/amazoncorretto:21 as base

# Configure the build environment
FROM base as build
RUN yum install -y maven
WORKDIR /src

# Cache and copy dependencies
ADD pom.xml .
RUN mvn dependency:go-offline dependency:copy-dependencies

# Compile the function
ADD . .
RUN mvn package 

# Copy the function artifact and dependencies onto a clean base
FROM base
WORKDIR /function

COPY --from=build /src/target/dependency/*.jar ./
COPY --from=build /src/target/*.jar ./

# Set runtime interface client as default command for the container runtime
ENTRYPOINT [ "/usr/bin/java", "-cp", "./*", "com.amazonaws.services.lambda.runtime.api.client.AWSLambda" ]
# Pass the name of the function handler as an argument to the runtime
CMD [ "example.App::sayHello" ]
```

7. Build Docker image bằng lệnh [docker build](https://docs.docker.com/engine/reference/commandline/build/). Ví dụ sau đặt tên image là `docker-image` và gán [tag](https://docs.docker.com/engine/reference/commandline/build/#tag) `test`. Để image tương thích với Lambda, bạn phải dùng tùy chọn `--provenance=false`.

```
docker buildx build --platform linux/amd64 --provenance=false -t docker-image:test .
```

   > **Lưu ý**
   >
   > Lệnh này chỉ định tùy chọn `--platform linux/amd64` để đảm bảo container tương thích với Lambda execution environment, bất kể kiến trúc của máy build. Nếu bạn định tạo Lambda function dùng kiến trúc tập lệnh ARM64, hãy nhớ đổi lệnh sang tùy chọn `--platform linux/arm64`.

**💡 Giải thích thêm**

Đường dẫn ở bước 4 của docs không khớp với lệnh ở bước 1. Với `groupId=example`, Maven tạo `App.java` trong `myapp/src/main/java/example`, đúng với dòng `package example;` trong code mẫu.

### 3.3 (Tùy chọn) Test image ở local

**📘 Theo docs AWS**

Dùng [runtime interface emulator](https://github.com/aws/aws-lambda-runtime-interface-emulator/) để test image ở local. Bạn có thể [build emulator vào image](https://github.com/aws/aws-lambda-runtime-interface-emulator/?tab=readme-ov-file#build-rie-into-your-base-image), hoặc dùng quy trình sau để cài nó trên máy local.

**Để cài và chạy runtime interface emulator trên máy local**

1. Từ thư mục project, chạy lệnh sau để tải runtime interface emulator (kiến trúc x86-64) từ GitHub và cài trên máy local.

   **Linux/macOS**

```
mkdir -p ~/.aws-lambda-rie && \
    curl -Lo ~/.aws-lambda-rie/aws-lambda-rie https://github.com/aws/aws-lambda-runtime-interface-emulator/releases/latest/download/aws-lambda-rie && \
    chmod +x ~/.aws-lambda-rie/aws-lambda-rie
```

   Để cài emulator arm64, thay URL của GitHub repository trong lệnh trên bằng URL sau:

```
https://github.com/aws/aws-lambda-runtime-interface-emulator/releases/latest/download/aws-lambda-rie-arm64
```

   **PowerShell**

```powershell
$dirPath = "$HOME\.aws-lambda-rie"
if (-not (Test-Path $dirPath)) {
    New-Item -Path $dirPath -ItemType Directory
}
      
$downloadLink = "https://github.com/aws/aws-lambda-runtime-interface-emulator/releases/latest/download/aws-lambda-rie"
$destinationPath = "$HOME\.aws-lambda-rie\aws-lambda-rie"
Invoke-WebRequest -Uri $downloadLink -OutFile $destinationPath
```

   Để cài emulator arm64, thay `$downloadLink` bằng giá trị sau:

```
https://github.com/aws/aws-lambda-runtime-interface-emulator/releases/latest/download/aws-lambda-rie-arm64
```

2. Khởi động Docker image bằng lệnh **docker run**. Lưu ý:

   - `docker-image` là tên image và `test` là tag.
   - `/usr/bin/java -cp './*' com.amazonaws.services.lambda.runtime.api.client.AWSLambda example.App::sayHello` là `ENTRYPOINT`, theo sau là `CMD` trong Dockerfile của bạn.

   **Linux/macOS**

```
docker run --platform linux/amd64 -d -v ~/.aws-lambda-rie:/aws-lambda -p 9000:8080 \
    --entrypoint /aws-lambda/aws-lambda-rie \
    docker-image:test \
        /usr/bin/java -cp './*' com.amazonaws.services.lambda.runtime.api.client.AWSLambda example.App::sayHello
```

   **PowerShell**

```powershell
docker run --platform linux/amd64 -d -v "$HOME\.aws-lambda-rie:/aws-lambda" -p 9000:8080 `
--entrypoint /aws-lambda/aws-lambda-rie `
docker-image:test `
    /usr/bin/java -cp './*' com.amazonaws.services.lambda.runtime.api.client.AWSLambda example.App::sayHello
```

   Lệnh này chạy image dưới dạng container và tạo một local endpoint tại `localhost:9000/2015-03-31/functions/function/invocations`.

   > **Lưu ý**
   >
   > Nếu bạn build Docker image cho kiến trúc tập lệnh ARM64, hãy nhớ dùng tùy chọn `--platform linux/arm64` thay cho `--platform linux/amd64`.

3. Post một event tới local endpoint.

   **Linux/macOS**

   Trên Linux và macOS, chạy lệnh `curl` sau:

```
curl "http://localhost:9000/2015-03-31/functions/function/invocations" -d '{}'
```

   Lệnh này gọi function với một event rỗng và trả về response. Nếu bạn dùng code function của riêng mình thay cho code mẫu, bạn có thể muốn gọi function với một JSON payload. Ví dụ:

```
curl "http://localhost:9000/2015-03-31/functions/function/invocations" -d '{"payload":"hello world!"}'
```

   **PowerShell**

   Trong PowerShell, chạy lệnh `Invoke-WebRequest` sau:

```powershell
Invoke-WebRequest -Uri "http://localhost:9000/2015-03-31/functions/function/invocations" -Method Post -Body '{}' -ContentType "application/json"
```

   Lệnh này gọi function với một event rỗng và trả về response. Nếu bạn dùng code function của riêng mình thay cho code mẫu, bạn có thể muốn gọi function với một JSON payload. Ví dụ:

```powershell
Invoke-WebRequest -Uri "http://localhost:9000/2015-03-31/functions/function/invocations" -Method Post -Body '{"payload":"hello world!"}' -ContentType "application/json"
```

4. Lấy container ID.

```
docker ps
```

5. Dùng lệnh [docker kill](https://docs.docker.com/engine/reference/commandline/kill/) để dừng container. Trong lệnh này, thay `3766c4ab331c` bằng container ID ở bước trước.

```
docker kill 3766c4ab331c
```

### 3.4 Deploy image

**📘 Theo docs AWS**

**Để upload image lên Amazon ECR và tạo Lambda function**

1. Chạy lệnh [get-login-password](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/ecr/get-login-password.html) để xác thực Docker CLI với Amazon ECR registry của bạn.

   - Đặt giá trị `--region` thành AWS Region nơi bạn muốn tạo Amazon ECR repository.
   - Thay `111122223333` bằng AWS account ID của bạn.

```
aws ecr get-login-password --region us-east-1 | docker login --username AWS --password-stdin 111122223333.dkr.ecr.us-east-1.amazonaws.com
```

2. Tạo một repository trong Amazon ECR bằng lệnh [create-repository](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/ecr/create-repository.html).

```
aws ecr create-repository --repository-name hello-world --region us-east-1 --image-scanning-configuration scanOnPush=true --image-tag-mutability MUTABLE
```

   > **Lưu ý**
   >
   > Amazon ECR repository phải nằm cùng AWS Region với Lambda function.

   Nếu thành công, bạn sẽ thấy response như sau:

```
{
    "repository": {
        "repositoryArn": "arn:aws:ecr:us-east-1:111122223333:repository/hello-world",
        "registryId": "111122223333",
        "repositoryName": "hello-world",
        "repositoryUri": "111122223333.dkr.ecr.us-east-1.amazonaws.com/hello-world",
        "createdAt": "2023-03-09T10:39:01+00:00",
        "imageTagMutability": "MUTABLE",
        "imageScanningConfiguration": {
            "scanOnPush": true
        },
        "encryptionConfiguration": {
            "encryptionType": "AES256"
        }
    }
}
```

3. Copy `repositoryUri` từ output ở bước trước.

4. Chạy lệnh [docker tag](https://docs.docker.com/engine/reference/commandline/tag/) để gắn tag cho local image vào Amazon ECR repository làm phiên bản mới nhất. Trong lệnh này:

   - `docker-image:test` là tên và [tag](https://docs.docker.com/engine/reference/commandline/build/#tag) của Docker image. Đây là tên image và tag bạn đã chỉ định trong lệnh `docker build`.
   - Thay `<ECRrepositoryUri>` bằng `repositoryUri` bạn đã copy. Nhớ thêm `:latest` ở cuối URI.

```
docker tag docker-image:test <ECRrepositoryUri>:latest
```

   Ví dụ:

```
docker tag docker-image:test 111122223333.dkr.ecr.us-east-1.amazonaws.com/hello-world:latest
```

5. Chạy lệnh [docker push](https://docs.docker.com/engine/reference/commandline/push/) để đẩy local image lên Amazon ECR repository. Nhớ thêm `:latest` ở cuối repository URI.

```
docker push 111122223333.dkr.ecr.us-east-1.amazonaws.com/hello-world:latest
```

6. [Tạo execution role](03-23-01-00-lambda-intro-execution-role.md) cho function, nếu bạn chưa có. Bạn cần Amazon Resource Name (ARN) của role ở bước tiếp theo.

7. Tạo Lambda function. Ở `ImageUri`, chỉ định repository URI đã có ở trên. Nhớ thêm `:latest` ở cuối URI.

```
aws lambda create-function \
  --function-name hello-world \
  --package-type Image \
  --code ImageUri=111122223333.dkr.ecr.us-east-1.amazonaws.com/hello-world:latest \
  --role arn:aws:iam::111122223333:role/lambda-ex
```

   > **Lưu ý**
   >
   > Bạn có thể tạo function bằng image nằm trong một tài khoản AWS khác, miễn là image ở cùng Region với Lambda function. Xem thêm [Amazon ECR cross-account permissions](03-07-02-images-create.md).

8. Gọi function.

```
aws lambda invoke --function-name hello-world response.json
```

   Bạn sẽ thấy response như sau:

```
{
  "ExecutedVersion": "$LATEST", 
  "StatusCode": 200
}
```

9. Để xem output của function, kiểm tra file `response.json`.

Để cập nhật code function, bạn phải build lại image, upload image mới lên Amazon ECR repository, rồi dùng lệnh [update-function-code](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/update-function-code.html) để deploy image lên Lambda function.

Lambda phân giải image tag thành một image digest cụ thể. Nghĩa là nếu bạn trỏ image tag đã dùng để deploy function sang một image mới trong Amazon ECR, Lambda không tự động cập nhật function để dùng image mới.

Để deploy image mới lên cùng Lambda function, bạn phải dùng lệnh [update-function-code](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/update-function-code.html), kể cả khi image tag trong Amazon ECR vẫn giữ nguyên. Trong ví dụ sau, tùy chọn `--publish` tạo một version mới của function từ container image đã cập nhật.

```
aws lambda update-function-code \
  --function-name hello-world \
  --image-uri 111122223333.dkr.ecr.us-east-1.amazonaws.com/hello-world:latest \
  --publish
```

**💡 Giải thích thêm**

Phần deploy này giống hệt [mục 2.4](#24-deploy-image). Khi đã có image, cách đưa lên Lambda không phụ thuộc vào base image bạn chọn.

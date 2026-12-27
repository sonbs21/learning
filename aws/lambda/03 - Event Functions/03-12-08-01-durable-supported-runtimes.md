# Supported runtimes for durable functions

> Nguồn: **AWS Lambda Developer Guide — Supported runtimes for durable functions**
> <https://docs.aws.amazon.com/lambda/latest/dg/durable-supported-runtimes.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

> **Phần đã lược:** các mục cài SDK cho Node.js, Python và C# (.NET), cùng tab Python (Dockerfile và `requirements.txt`) của ví dụ container.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Các Lambda managed runtime](#1-các-lambda-managed-runtime)
   - [1.1. Java](#11-java)
2. [Container image](#2-container-image)
   - [2.1. Ví dụ container](#21-ví-dụ-container)
3. [Cân nhắc về runtime](#3-cân-nhắc-về-runtime)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Durable functions có sẵn cho một số managed runtime và cho OCI container image, để linh hoạt hơn về phiên bản runtime. Bạn có thể tạo durable functions cho Node.js, Python, Java và C# (.NET) bằng managed runtime ngay trong console hoặc bằng chương trình thông qua infrastructure-as-code.

## 1. Các Lambda managed runtime

**📘 Theo docs AWS**

Các managed runtime sau hỗ trợ durable functions khi bạn tạo function trong Lambda console hoặc bằng AWS CLI với tham số `--durable-config '{"ExecutionTimeout": 3600, "RetentionPeriodInDays": 7}'`. Để xem thông tin đầy đủ về Lambda runtime, xem [Lambda runtimes](03-05-00-lambda-runtimes.md).

| Ngôn ngữ | Runtime |
| --- | --- |
| Node.js | nodejs22.x |
| Node.js | nodejs24.x |
| Python | python3.13 |
| Python | python3.14 |
| Java | java17 |
| Java | java21 |
| Java | java25 |
| C# (.NET) | dotnet8 |
| C# (.NET) | dotnet10 |

> **Lưu ý**
>
> Các Lambda runtime Node.js và Python có sẵn durable execution SDK để test và phát triển. Tuy nhiên, chúng tôi khuyến nghị đưa SDK vào deployment package cho production. Việc này đảm bảo nhất quán phiên bản và tránh các bản cập nhật runtime có thể ảnh hưởng tới hành vi của function. Vì Java và C# (.NET) là ngôn ngữ biên dịch, các Lambda runtime Java và .NET không có sẵn durable execution SDK, nên nó phải được đưa vào deployment package của bạn.

### 1.1. Java

**📘 Theo docs AWS**

Thêm một dependency vào `pom.xml`:

```bash
<dependency>
    <groupId>software.amazon.lambda.durable</groupId>
    <artifactId>aws-durable-execution-sdk-java</artifactId>
    <version>VERSION</version>
</dependency>
```

Cài SDK vào project Java của bạn:

```bash
mvn install
```

SDK Java cung cấp cả phiên bản đồng bộ và bất đồng bộ của mỗi method.

**💡 Giải thích thêm**

- Thay `VERSION` bằng phiên bản thật; bản mới nhất trên Maven Central lúc dịch trang này là `3.1.1`.
- Các ví dụ Java trong chương này biên dịch với Java 17, runtime Java thấp nhất trong bảng trên.

## 2. Container image

**📘 Theo docs AWS**

Bạn có thể dùng durable functions với container image để hỗ trợ thêm các phiên bản runtime hoặc cấu hình runtime tùy chỉnh. Container image cho phép bạn dùng các phiên bản runtime không có dưới dạng managed runtime, hoặc tùy chỉnh môi trường runtime của mình.

Để tạo một durable function bằng container image, làm theo:

1. Tạo một Dockerfile dựa trên Lambda base image
2. Cài durable execution SDK vào container của bạn
3. Build và push container image lên Amazon Elastic Container Registry
4. Tạo Lambda function từ container image với durable execution được bật

### 2.1. Ví dụ container

**📘 Theo docs AWS**

Tạo một Dockerfile:

**Java**

Tạo một Dockerfile cho Java 25:

```dockerfile
FROM --platform=linux/amd64 public.ecr.aws/lambda/java:25

# Install Maven
RUN dnf install -y maven

WORKDIR /var/task

# Copy Maven configuration and source code
COPY pom.xml .
COPY src ./src

# Build
RUN mvn clean package -DskipTests

# Move JAR to lib directory
RUN mv target/*.jar lib/

# Set the handler
CMD ["src.path.to.lambdaFunction::handler"]
```

Build và push image:

```bash
# Build the image
docker build -t my-durable-function .

# Tag for ECR
docker tag my-durable-function:latest 123456789012.dkr.ecr.us-east-1.amazonaws.com/my-durable-function:latest

# Push to ECR
docker push 123456789012.dkr.ecr.us-east-1.amazonaws.com/my-durable-function:latest
```

Tạo function với durable execution được bật:

```bash
aws lambda create-function \
  --function-name myDurableFunction \
  --package-type Image \
  --code ImageUri=123456789012.dkr.ecr.us-east-1.amazonaws.com/my-durable-function:latest \
  --role arn:aws:iam::123456789012:role/lambda-execution-role \
  --durable-config '{"ExecutionTimeout": 3600, "RetentionPeriodInDays": 7}'
```

Để biết thêm về việc dùng container image với Lambda, xem [Creating Lambda container images](03-07-02-images-create.md) trong Lambda Developer Guide.

**💡 Giải thích thêm**

Vài điểm cần để ý với Dockerfile Java ở trên (chưa build thử image này):

- `mv target/*.jar lib/` cần thư mục `lib` có sẵn. Nếu build báo không có thư mục, thêm `RUN mkdir -p lib` trước dòng đó.
- `mvn package` mặc định không đưa dependency vào JAR. `pom.xml` phải tạo JAR gồm cả dependency (vd bằng Maven Shade Plugin), nếu không SDK sẽ thiếu lúc chạy.
- `src.path.to.lambdaFunction::handler` chỉ là chỗ giữ chỗ. Với class kế thừa `DurableHandler`, đặt tên class đầy đủ, ví dụ `CMD ["example.OrderProcessor"]`.

## 3. Cân nhắc về runtime

**📘 Theo docs AWS**

**Quản lý phiên bản SDK:** Để giữ toàn quyền kiểm soát dependency và tránh các vấn đề lệch phiên bản có thể xảy ra, chúng tôi khuyến nghị bạn thêm mọi dependency của function vào deployment package, kể cả khi Lambda runtime đã có sẵn một phiên bản của chúng. Điều này gồm cả durable execution SDK. Hãy khóa durable execution SDK vào một phiên bản major trong file dependency. Một phiên bản major mới có thể mang tới các thay đổi khiến các execution đang chạy thất bại. Hãy dùng các phiên bản đánh số hoặc alias cho durable functions ở production thay vì `$LATEST`, để đảm bảo thay đổi phiên bản SDK không ảnh hưởng tới các execution đang chạy.

**Cập nhật runtime:** AWS cập nhật các managed runtime để đưa vào các bản vá bảo mật và sửa lỗi. Các bản cập nhật này có thể gồm phiên bản SDK mới. Để tránh hành vi ngoài dự kiến, hãy đưa SDK vào deployment package và test kỹ trước khi deploy lên production.

**Kích thước container image:** Container image có kích thước tối đa khi giải nén là 10 GB. Durable execution SDK chỉ làm image của bạn lớn thêm rất ít. Hãy tối ưu container bằng cách dùng multi-stage build và loại bỏ các dependency không cần thiết.

**Hiệu năng cold start:** Container image có thể có thời gian cold start dài hơn managed runtime. Durable execution SDK ảnh hưởng rất ít tới hiệu năng cold start. Hãy dùng provisioned concurrency nếu độ trễ cold start là quan trọng với ứng dụng của bạn.

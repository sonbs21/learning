# Working with layers for Java Lambda Event Functions

> Nguồn: **AWS Lambda Developer Guide — Working with layers for Java Lambda Event Functions**
> <https://docs.aws.amazon.com/lambda/latest/dg/java-layers.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Dùng [Lambda layer](03-16-00-chapter-layers.md) để đóng gói code và dependency mà bạn muốn tái sử dụng cho nhiều Event Function. Layer thường chứa thư viện dependency, một runtime cho [bring your own language (BYOL)](03-06-01-03-00-runtimes-custom.md), hoặc file cấu hình. Dùng layer gồm ba bước chung:

1. Đóng gói nội dung layer. Nghĩa là tạo một file .zip chứa các dependency bạn muốn dùng trong Event Function.
2. Tạo layer trong Lambda và publish một layer version của layer đó. Tạo layer trước khi publish layer version đầu tiên. Xem thêm [Create a layer](03-16-01-layers-resource.md).
3. Thêm layer version vào Event Function.

## 1. Đóng gói nội dung layer

**📘 Theo docs AWS**

Để tạo layer, gói các package vào một file .zip đáp ứng các yêu cầu sau:

- Đảm bảo phiên bản Java mà Maven hoặc Gradle dùng giống với phiên bản Java của function bạn định deploy. Ví dụ, với function Java 25, lệnh `mvn -v` phải hiện Java 25 trong output.
- Dependency phải nằm trong thư mục `java/lib`, ở gốc của file .zip. Xem thêm [Layer paths for each Lambda runtime](03-16-02-packaging-layers.md).
- Các package trong layer phải tương thích với Linux. Lambda function chạy trên Amazon Linux.

Bạn có thể tạo layer chứa thư viện Java của bên thứ ba, hoặc các module và package Java của riêng bạn. Quy trình sau dùng Maven. Bạn cũng có thể dùng Gradle để đóng gói nội dung layer.

**Để tạo layer bằng Maven dependency**

1. Tạo một project Apache Maven có file `pom.xml` định nghĩa các dependency.

   Ví dụ sau dùng [Jackson Databind](https://mvnrepository.com/artifact/com.fasterxml.jackson.core/jackson-databind) để xử lý JSON. Phần `<build>` dùng [maven-dependency-plugin](https://mvnrepository.com/artifact/org.apache.maven.plugins/maven-dependency-plugin) để tạo file JAR riêng cho từng dependency, thay vì gộp chúng vào một uber-jar duy nhất. Nếu bạn muốn tạo uber-jar, dùng [maven-shade-plugin](https://maven.apache.org/plugins/maven-shade-plugin/).

   **Ví dụ pom.xml**

```xml
<dependencies>
    <dependency>
        <groupId>com.fasterxml.jackson.core</groupId>
        <artifactId>jackson-databind</artifactId>
        <version>2.17.0</version>
    </dependency>
</dependencies>

<build>
    <plugins>
        <plugin>
            <groupId>org.apache.maven.plugins</groupId>
            <artifactId>maven-compiler-plugin</artifactId>
            <version>3.13.0</version>
            <configuration>
                <source>21</source>
                <target>21</target>
                <release>21</release>
            </configuration>
        </plugin>
        
        <plugin>
            <groupId>org.apache.maven.plugins</groupId>
            <artifactId>maven-dependency-plugin</artifactId>
            <version>3.6.1</version>
            <executions>
                <execution>
                    <id>copy-dependencies</id>
                    <phase>package</phase>
                    <goals>
                        <goal>copy-dependencies</goal>
                    </goals>
                    <configuration>
                        <outputDirectory>${project.build.directory}/lib</outputDirectory>
                    </configuration>
                </execution>
            </executions>
        </plugin>
    </plugins>
</build>
```

2. Build project. Lệnh này tạo mọi file JAR dependency trong thư mục `target/lib/`.

```
mvn clean package
```

3. Tạo cấu trúc thư mục cần thiết cho layer:

```
mkdir -p java/lib
```

4. Copy các file JAR dependency vào thư mục `java/lib`:

```
cp target/lib/*.jar java/lib/
```

5. Nén nội dung layer:

   **Linux/macOS**

```
zip -r layer.zip java/
```

   **PowerShell**

```powershell
Compress-Archive -Path .\java -DestinationPath .\layer.zip
```

Cấu trúc thư mục của file .zip phải như sau:

```
java/              
└── lib/
    ├── jackson-databind-2.17.0.jar
    ├── jackson-core-2.17.0.jar
    └── jackson-annotations-2.17.0.jar
```

> **Lưu ý**
>
> Hãy đảm bảo file .zip có thư mục `java` ở cấp gốc, với `lib` bên trong. Cấu trúc này đảm bảo Lambda tìm và import được thư viện của bạn. Mỗi dependency được giữ thành một file JAR riêng, không gộp vào uber-jar.

**💡 Giải thích thêm**

`pom.xml` mẫu của docs đặt `release` là 21. Theo yêu cầu đầu tiên của chính trang này, nếu function của bạn là Java 25 thì bạn phải đổi giá trị đó cho khớp.

## 2. Tạo layer trong Lambda

**📘 Theo docs AWS**

Hãy tạo layer trước, để bạn có thể thêm mô tả và tag cho layer, và dùng tag-based policy. Xem hướng dẫn tại [Create a layer](03-16-01-layers-resource.md). Sau đó publish một layer version của layer bằng AWS CLI hoặc Lambda console.

### AWS CLI

Chạy lệnh AWS CLI [publish-layer-version](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/publish-layer-version.html) với tên layer bạn đã tạo để publish một layer version:

```
aws lambda publish-layer-version --layer-name my-layer --zip-file fileb://layer.zip --compatible-runtimes java25
```

Tham số [compatible runtimes](https://docs.aws.amazon.com/lambda/latest/api/API_PublishLayerVersion.html#lambda-PublishLayerVersion-request-CompatibleRuntimes) là tùy chọn. Khi được chỉ định, Lambda dùng tham số này để lọc layer trong Lambda console.

### Console

**Để publish một layer version (console)**

1. Mở [trang Layers](https://console.aws.amazon.com/lambda/home#/layers) của Lambda console.
2. Chọn **Create layer**.
3. Ở **Name**, nhập tên layer bạn đã tạo.
4. Chọn **Upload a .zip file**, rồi upload file .zip bạn đã tạo trước đó.
5. (Tùy chọn) Ở **Compatible runtimes**, chọn Java runtime tương ứng với phiên bản Java bạn dùng để build layer.
6. Chọn **Create**.

## 3. Thêm layer vào function

**📘 Theo docs AWS**

### AWS CLI

Để gắn layer vào function, chạy lệnh AWS CLI [update-function-configuration](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/update-function-configuration.html). Với tham số `--layers`, dùng ARN của layer. ARN phải chỉ rõ version (ví dụ, `arn:aws:lambda:us-east-1:123456789012:layer:my-layer:1`). Xem thêm [Layers and layer versions](03-16-00-chapter-layers.md).

```
aws lambda update-function-configuration --function-name my-function --cli-binary-format raw-in-base64-out --layers "arn:aws:lambda:us-east-1:123456789012:layer:my-layer:1"
```

Tùy chọn **cli-binary-format** là bắt buộc nếu bạn dùng AWS CLI version 2. Để đặt nó làm mặc định, chạy `aws configure set cli-binary-format raw-in-base64-out`. Xem thêm [AWS CLI supported global command line options](https://docs.aws.amazon.com/cli/latest/userguide/cli-configure-options.html#cli-configure-options-list) trong *AWS Command Line Interface User Guide for Version 2*.

### Console

**Để thêm layer vào function**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn function.
3. Cuộn xuống phần **Layers**, rồi chọn **Add a layer**.
4. Trong **Choose a layer**, chọn **Custom layers**, rồi chọn layer của bạn.

   > **Lưu ý**
   >
   > Nếu bạn không thêm [compatible runtime](https://docs.aws.amazon.com/lambda/latest/api/API_PublishLayerVersion.html#lambda-PublishLayerVersion-request-CompatibleRuntimes) khi tạo layer, layer sẽ không xuất hiện ở đây. Bạn có thể chỉ định ARN của layer để thay thế.

5. Chọn **Add**.

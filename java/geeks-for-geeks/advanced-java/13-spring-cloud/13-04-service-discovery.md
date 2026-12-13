# Java Spring Boot Microservices – Xây dựng Service Discovery

> Nguồn: https://www.geeksforgeeks.org/java/java-spring-boot-microservices-developing-service-discovery/

Service Discovery là một cơ chế trong microservices cho phép các service tự động đăng ký bản thân và tìm thấy các service khác đang có mà không cần URL hay địa chỉ IP viết cứng. Một Discovery Server (như Netflix Eureka) đóng vai trò sổ đăng ký trung tâm, theo dõi mọi instance service đang chạy, giúp các microservice giao tiếp với nhau liền mạch.

- Tự động đăng ký và tìm kiếm các microservice.
- Loại bỏ nhu cầu viết cứng URL và cổng của service.
- Cho phép giao tiếp động và cân bằng tải giữa các service.

*Ghi chú của người dịch: bài này về cơ bản lặp lại bài [Eureka Server](13-03-eureka-server.md) với tên project khác (`discovery-service`); phần client đăng ký vào server được trình bày ở bài [Đổi cổng mặc định của Eureka Server](13-05-change-default-port-of-eureka-server.md).*

### Các bước xây dựng Service Discovery

#### Bước 1: Tạo project Spring Boot mới trong Spring Initializr

Để tạo một project Spring Boot mới, xem bài [How to Create a Spring Boot Project in Spring Initializr and Run it in IntelliJ IDEA](https://www.geeksforgeeks.org/java/how-to-create-a-spring-boot-project-in-spring-initializr-and-run-it-in-intellij-idea/). Với project này, chọn:

- Project: Maven
- Language: Java
- Packaging: Jar
- Java: 17

Chọn dependency sau khi tạo project:

- Eureka Server

Tạo project và chạy nó trong IntelliJ IDEA theo bài viết trên.

#### Bước 2: Kiểm tra file `pom.xml`

Sau khi tạo project, kiểm tra rằng các dependency cần thiết đã có trong file `pom.xml`.

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="https://maven.apache.org/POM/4.0.0" xmlns:xsi="https://www.w3.org/2001/XMLSchema-instance"
    xsi:schemaLocation="https://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.0.6</version>
        <relativePath/> <!-- lookup parent from repository -->
    </parent>
    <groupId>com.gfg.discovery-service</groupId>
    <artifactId>discovery-service</artifactId>
    <version>0.0.1-SNAPSHOT</version>
    <name>Discovery Service</name>
    <description>Demo project for Discovery Service</description>
    <properties>
        <java.version>17</java.version>
        <spring-cloud.version>2022.0.2</spring-cloud.version>
    </properties>
    <dependencies>
        <dependency>
            <groupId>org.springframework.cloud</groupId>
            <artifactId>spring-cloud-starter-netflix-eureka-server</artifactId>
        </dependency>

        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>
    <dependencyManagement>
        <dependencies>
            <dependency>
                <groupId>org.springframework.cloud</groupId>
                <artifactId>spring-cloud-dependencies</artifactId>
                <version>${spring-cloud.version}</version>
                <type>pom</type>
                <scope>import</scope>
            </dependency>
        </dependencies>
    </dependencyManagement>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>
    <repositories>
        <repository>
            <id>netflix-candidates</id>
            <name>Netflix Candidates</name>
            <url>https://artifactory-oss.prod.netflix.net/artifactory/maven-oss-candidates</url>
            <snapshots>
                <enabled>false</enabled>
            </snapshots>
        </repository>
    </repositories>

</project>
```

*Ghi chú của người dịch: khối `<repositories>` trỏ tới kho "Netflix Candidates" là không cần thiết; các artifact Spring Cloud Netflix (Eureka) đều có trên Maven Central. Có thể bỏ khối này.*

#### Bước 3: Sửa lớp `DiscoveryServiceApplication`

Vào **discovery-service > src > main > java > DiscoveryServiceApplication** và gắn annotation `@EnableEurekaServer`. Dưới đây là code đầy đủ của lớp `DiscoveryServiceApplication`.

```java
package com.gfg.discoveryservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

@SpringBootApplication
@EnableEurekaServer
public class DiscoveryServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(DiscoveryServiceApplication.class, args);
    }

}
```

#### Bước 4: Cấu hình `application.properties`

Bây giờ thực hiện các thay đổi sau trong file `application.properties`.

```properties
server.port=8761
# Starts the Eureka Server on port 8761.
spring.application.name=discovery-service
# Assigns a unique name to the discovery server.
eureka.client.fetch-registry=false
# Prevents the Eureka Server from fetching registry information from another Eureka Server because it is acting as the registry itself.
eureka.client.register-with-eureka=false
# Prevents the Eureka Server from registering itself in its own registry.
```

Ý nghĩa từng dòng:

- `server.port=8761`: khởi động Eureka Server ở cổng 8761.
- `spring.application.name=discovery-service`: gán một tên duy nhất cho discovery server.
- `eureka.client.fetch-registry=false`: ngăn Eureka Server lấy thông tin registry từ một Eureka Server khác, vì chính nó đang đóng vai trò registry.
- `eureka.client.register-with-eureka=false`: ngăn Eureka Server tự đăng ký vào registry của chính nó.

#### Bước 5: Chạy ứng dụng

- Chuột phải vào project
- **Run As -> Spring Boot App**

Nếu ứng dụng khởi động thành công, console sẽ hiển thị log cho biết Eureka Server đã chạy ở cổng 8761.

![](https://media.geeksforgeeks.org/wp-content/cdn-uploads/20230516003601/Console-Image.png)

Bây giờ mở URL sau trong trình duyệt:

```
http://localhost:8761/
```

Bạn sẽ thấy dashboard Spring Eureka như dưới đây.

![](https://media.geeksforgeeks.org/wp-content/cdn-uploads/20230516003558/Eureka-Image.png)

**Giải thích:** project này tạo một Service Discovery Server bằng Netflix Eureka. Nó đóng vai trò sổ đăng ký trung tâm, nơi mọi microservice tự đăng ký, cho phép các service tìm thấy và giao tiếp với nhau một cách động mà không dùng địa chỉ IP hay URL cố định.

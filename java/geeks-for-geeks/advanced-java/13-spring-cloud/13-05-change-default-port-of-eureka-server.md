# Spring Cloud – Đổi cổng mặc định của Eureka Server

> Nguồn: https://www.geeksforgeeks.org/advance-java/spring-cloud-change-default-port-of-eureka-server/

Trong kiến trúc microservices, [Eureka Server](13-03-eureka-server.md) đóng vai trò server [Service Discovery](../14-java-microservices/14-06-service-discovery-and-service-registry.md), theo dõi mọi microservice đã đăng ký. Mặc định Eureka chạy ở cổng 8761, nhưng lập trình viên có thể cấu hình cho nó chạy ở bất kỳ cổng nào theo yêu cầu của project.

- Eureka Server được dùng cho service discovery trong microservices.
- Cổng mặc định của Eureka Server là 8761.
- Có thể cấu hình cổng khác bằng thuộc tính `server.port`.

#### Điều kiện tiên quyết

- Java 17 trở lên
- Spring Boot
- Spring Cloud Netflix Eureka
- Maven
- IntelliJ IDEA / Eclipse / STS
- Kiến thức cơ bản về microservices

### Ví dụ: đổi cổng Eureka Server từ 8761 sang 5000

- Eureka Server (Discovery Service) chạy ở cổng 5000
- Eureka Client (Demo Microservice) tự đăng ký với Eureka Server

#### Bước 1: Tạo project Spring Boot

Để tạo một project Spring Boot mới, xem bài [How to Create a Spring Boot Project in Spring Initializr and Run it in IntelliJ IDEA](https://www.geeksforgeeks.org/java/how-to-create-a-spring-boot-project-in-spring-initializr-and-run-it-in-intellij-idea/). Với project này, chọn:

- Project: Maven
- Language: Java
- Packaging: Jar
- Java: 17

#### Bước 2: Thêm dependency Eureka Server

Đảm bảo project có dependency `spring-cloud-starter-netflix-eureka-server` trong file `pom.xml`.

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

*Ghi chú của người dịch: như ở bài [Service Discovery](13-04-service-discovery.md), khối `<repositories>` "Netflix Candidates" không cần thiết (áp dụng cho cả `pom.xml` của client bên dưới).*

#### Bước 3: Bật Eureka Server

Mở lớp ứng dụng chính và thêm annotation `@EnableEurekaServer`.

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

#### Bước 4: Đổi cổng Eureka Server

Cấu hình file `application.properties`.

```properties
server.port=5000
spring.application.name=discovery-service
eureka.client.fetchRegistry=false
eureka.client.register-with-eureka=false
```

*Ghi chú của người dịch: `fetchRegistry` (camelCase) và `fetch-registry` (kebab-case) đều được Spring Boot chấp nhận nhờ relaxed binding, nhưng tài liệu Spring khuyến nghị dùng thống nhất kebab-case.*

Bây giờ chạy discovery-service. Nếu mọi thứ ổn, bạn sẽ thấy màn hình sau trong console. Xem hình dưới.

![](https://media.geeksforgeeks.org/wp-content/cdn-uploads/20230516003601/Console-Image.png)

Bây giờ mở URL sau trong trình duyệt:

```
http://localhost:5000/
```

Bạn sẽ thấy dashboard Spring Eureka như dưới đây.

![](https://media.geeksforgeeks.org/wp-content/cdn-uploads/20230516003558/Eureka-Image.png)

### Xây dựng microservice (Eureka Client)

#### Bước 1: Tạo project Spring Boot mới trong Spring Initializr

Để tạo một project Spring Boot mới, xem bài [How to Create a Spring Boot Project in Spring Initializr and Run it in IntelliJ IDEA](https://www.geeksforgeeks.org/java/how-to-create-a-spring-boot-project-in-spring-initializr-and-run-it-in-intellij-idea/). Với project này, chọn:

- Project: Maven
- Language: Java
- Packaging: Jar
- Java: 17

Chọn các dependency sau khi tạo project:

- Eureka Discovery Client
- Spring Web

Tạo project và chạy nó trong IntelliJ IDEA theo bài viết trên. Xem hình dưới.

![](https://media.geeksforgeeks.org/wp-content/cdn-uploads/20230516002403/Register-And-Discover-Microservices-Using-Netflix-Eureka-1.png)

#### Bước 2: Thêm dependency Eureka Client

Kiểm tra rằng project có:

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
    <groupId>com.gfg.demomicroservice</groupId>
    <artifactId>demomicroservice</artifactId>
    <version>0.0.1-SNAPSHOT</version>
    <name>Demo Microservice</name>
    <description>Demo project for Spring Boot</description>
    <properties>
        <java.version>17</java.version>
        <spring-cloud.version>2022.0.2</spring-cloud.version>
    </properties>
    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.cloud</groupId>
            <artifactId>spring-cloud-starter-netflix-eureka-client</artifactId>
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

#### Bước 3: Cấu hình thuộc tính cho client

Cập nhật file `application.properties`.

```properties
server.port=9090
spring.application.name=demo-service
eureka.client.service-url.defaultZone=http://localhost:5000/eureka/
```

**Lưu ý:** bạn phải thêm dòng cuối ở trên nếu đổi cổng mặc định của Eureka Server. Nếu không, client mặc định sẽ tìm Eureka ở cổng 8761, dẫn tới exception và đăng ký thất bại. Để hiểu thêm, xem bài "How Eureka Server and Client Communicate with Each Other".

*Ghi chú của người dịch: bài gốc nhắc tên bài viết trên nhưng không kèm link. Khóa `defaultZone` được viết camelCase vì nó là key của một `Map`, không phải tên thuộc tính, nên phải giữ đúng chữ hoa như vậy.*

#### Bước 4: Chạy Eureka Client

Bây giờ chạy microservice vừa xây dựng ở trên. Bạn sẽ thấy DEMO-SERVICE đã được đăng ký với Eureka Server. Xem hình dưới.

![](https://media.geeksforgeeks.org/wp-content/cdn-uploads/20230516004154/Register-And-Discover-Microservices-Using-Netflix-Eureka-2.png)

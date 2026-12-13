# Spring Cloud Gateway

> Nguồn: https://www.geeksforgeeks.org/java/spring-cloud-gateway/

Spring Cloud Gateway là một API Gateway gọn nhẹ, kiểu reactive, xây dựng trên [Spring WebFlux](https://www.geeksforgeeks.org/advance-java/basic-introduction-to-spring-webflux/). Nó đóng vai trò điểm vào duy nhất cho nhiều microservice, nhận request từ client và định tuyến tới service phù hợp. Nó cung cấp các tính năng như định tuyến, lọc, cân bằng tải, bảo mật, giới hạn tần suất (rate limiting) và giám sát.

- Cung cấp định tuyến động dựa trên đường dẫn của request.
- Hỗ trợ pre-filter và post-filter để xử lý request.
- Giúp cài đặt bảo mật, [xác thực](https://www.geeksforgeeks.org/computer-networks/authentication-in-computer-network/) và phân quyền.

### Kiến trúc Spring Cloud Gateway

Các thành phần chính của Spring Cloud Gateway là:

![Spring Cloud Gateway Architecture](https://media.geeksforgeeks.org/wp-content/uploads/20230515200450/Android-amia-client-API-gateway-microservice-01.webp)

*Kiến trúc Spring Cloud Gateway*

#### Route

- Định nghĩa cách request được định tuyến.
- Gồm Route ID, URI, các Predicate và các Filter.

#### Predicate

- Đánh giá request đến dựa trên các điều kiện.
- Nếu điều kiện khớp, request được định tuyến tới service đích.

#### Filter Chain

- Xử lý request và response.
- Thực hiện các việc như ghi log, xác thực, sửa header và kiểm tra request.

#### Luồng request

- Client gửi request tới Gateway.
- Gateway kiểm tra các Route Predicate.
- Route khớp được chọn.
- Request đi qua các pre-filter.
- Request được chuyển tiếp tới microservice.
- Response đi qua các post-filter.
- Gateway trả response về cho client.

### Spring Cloud Gateway – cài đặt từng bước

#### Bước 1: Tạo microservice thứ nhất

Tạo một project Spring Boot mới tên `Microservice1` với cấu hình sau:

- Project: Maven
- Language: Java
- Packaging: Jar
- Java Version: 17
- Dependency: Spring Web

![Project structure of Microservice 1](https://media.geeksforgeeks.org/wp-content/uploads/20230428234940/projectMicro-1.JPG)

*Cấu trúc project của Microservice 1*

Thêm các dependency dưới đây vào `pom.xml`.

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="https://maven.apache.org/POM/4.0.0" 
         xmlns:xsi="https://www.w3.org/2001/XMLSchema-instance"
    xsi:schemaLocation="https://maven.apache.org/POM/4.0.0 
                        https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.0.6</version>
        <relativePath/> <!-- lookup parent from repository -->
    </parent>
    <groupId>com.microservice</groupId>
    <artifactId>Microservice1</artifactId>
    <version>0.0.1-SNAPSHOT</version>
    <name>Microservice1</name>
    <description>Demo project for Spring Boot</description>
    <properties>
        <java.version>17</java.version>
    </properties>
    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>

        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>

</project>
```

#### Bước 2: Cấu hình Microservice 1

Thêm các thuộc tính sau vào `application.properties`:

```properties
spring.application.name=MicroService1
server.port=8081
```

#### Bước 3: Tạo controller cho Microservice 1

Tạo một REST controller với endpoint:

```java
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/serviceA")
public class Controller {
    @GetMapping("/displayMessage")
    public ResponseEntity<String> showMessage(){
        return ResponseEntity.ok("Microservice 1 controller executed");
    }
}
```

*Ghi chú của người dịch: thiếu `import org.springframework.web.bind.annotation.RequestMapping;` nên code không biên dịch được; lớp cũng không có dòng `package` (cần nằm trong package của lớp main để được quét). Áp dụng cho cả controller của Microservice 2.*

#### Bước 5: Tạo microservice thứ hai

*(Bài gốc nhảy từ Bước 3 sang Bước 5; người dịch giữ nguyên số bước.)*

- Tạo một project Spring Boot khác tên `Microservice2`.
- Dependencies: Spring Web

#### Bước 6: Cấu hình Microservice 2

Thêm các thuộc tính sau:

```properties
spring.application.name=MicroService2
server.port=8082
```

#### Bước 7: Tạo controller cho Microservice 2

Tạo một endpoint:

```java
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/serviceB")
public class Controller {
    @GetMapping("/displayMessage")
    public ResponseEntity<String> showMessage(){
        return ResponseEntity.ok("Microservice 2 controller executed");
    }
}
```

Bây giờ cả hai microservice đã sẵn sàng và chạy lần lượt ở cổng 8081 và 8082. Tiếp theo ta tạo một Spring Cloud Gateway chạy ở cổng 8083, rồi xem cả hai microservice có truy cập được qua cổng 8083 hay không.

#### Cài đặt Spring Cloud Gateway

Có hai cách để tạo API gateway.

- **Cấu hình bằng code:** tạo Spring Cloud Gateway dưới dạng Java bean. Các route, predicate, … được tạo như một chương trình Java thông thường.
- **Cấu hình bằng thuộc tính:** tạo các thành phần của Spring Cloud Gateway dưới dạng thuộc tính trong file `application.properties` hoặc `application.yml`.

#### Cài đặt Spring Cloud Gateway bằng thuộc tính

Tạo một ứng dụng Spring Boot riêng làm gateway. Thêm các dependency sau vào file `pom.xml`.

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="https://maven.apache.org/POM/4.0.0" 
         xmlns:xsi="https://www.w3.org/2001/XMLSchema-instance"
    xsi:schemaLocation="https://maven.apache.org/POM/4.0.0
                        https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.0.6</version>
        <relativePath/> <!-- lookup parent from repository -->
    </parent>
    <groupId>com.gateway</groupId>
    <artifactId>Gateway</artifactId>
    <version>0.0.1-SNAPSHOT</version>
    <name>Gateway</name>
    <description>Demo project for Spring Boot</description>
    <properties>
        <java.version>17</java.version>
        <spring-cloud.version>2022.0.2</spring-cloud.version>
    </properties>
    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-webflux</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.cloud</groupId>
            <artifactId>spring-cloud-starter-gateway</artifactId>
        </dependency>

        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>io.projectreactor</groupId>
            <artifactId>reactor-test</artifactId>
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

</project>
```

*Ghi chú của người dịch:*

- *`spring-cloud-starter-gateway` đã kéo theo WebFlux, nên dependency `spring-boot-starter-webflux` là thừa. Gateway (bản WebFlux) không chạy được nếu `spring-boot-starter-web` (Spring MVC) cũng có trên classpath.*
- *Từ Spring Cloud Gateway 4.3 (release train 2025.0), starter được đổi tên thành `spring-cloud-starter-gateway-server-webflux`, và tiền tố thuộc tính chuyển từ `spring.cloud.gateway.*` sang `spring.cloud.gateway.server.webflux.*` (ví dụ `spring.cloud.gateway.server.webflux.routes`); tên cũ bị đánh dấu deprecated. Với phiên bản trong bài (2022.0.2) thì dùng tên cũ như dưới đây.*

Cấu trúc project như sau:

![Project Structure](https://media.geeksforgeeks.org/wp-content/uploads/20230429131936/gateway-struct.JPG)

*Cấu trúc project*

Bây giờ tạo file `application.yml` trong thư mục `resources` với nội dung sau:

```yaml
server:
  port: 8083

spring:
  cloud:
    gateway:
      routes:
        - id: Microservice1
          uri: http://localhost:8081/
          predicates:
            - Path=/serviceA/**
        - id: Microservice2
          uri: http://localhost:8082/
          predicates:
            - Path=/serviceB/**
```

*Ghi chú của người dịch: trong bài gốc, YAML bị mất thụt lề (`port: 8083` nằm sát lề trái, ngang hàng với `server:`), nên không đọc đúng được; người dịch đã khôi phục thụt lề theo cấu trúc khóa. Vì route giữ nguyên path, request `http://localhost:8083/serviceA/displayMessage` được chuyển thành `http://localhost:8081/serviceA/displayMessage`, khớp với `@RequestMapping("/serviceA")` của controller.*

#### Cài đặt Spring Cloud Gateway bằng code

Ở đây cấu trúc project và các dependency vẫn giữ nguyên. Ngoài cấu hình cổng, hãy xóa mọi thứ khác khỏi file YML. Bây giờ tạo một bean trong lớp `GatewayApplication.java` như sau:

```java
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class GatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);
    }

    @Bean
    public RouteLocator routerBuilder(RouteLocatorBuilder routeLocatorBuilder){
        return routeLocatorBuilder.routes()
                        .route("Microservice1",r->r.path("/serviceA/**")
                                .uri("http://localhost:8081/"))
                        .route("Microservice2",r->r.path("/serviceB/**")
                                .uri("http://localhost:8082/")).build();
    }
}
```

Bây giờ, khi chạy ứng dụng gateway theo một trong hai cách trên, ta thấy cả hai microservice đều truy cập được qua một cổng duy nhất như dưới đây.

![Accessing the first microservice](https://media.geeksforgeeks.org/wp-content/uploads/20230429133043/microserice1-out.JPG)

*Truy cập microservice thứ nhất*

![Accessing the second microservice](https://media.geeksforgeeks.org/wp-content/uploads/20230429133043/microserice2-out.JPG)

*Truy cập microservice thứ hai*

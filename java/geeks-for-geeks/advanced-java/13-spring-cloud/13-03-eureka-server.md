# Spring Boot – Eureka Server

> Nguồn: https://www.geeksforgeeks.org/advance-java/spring-boot-eureka-server/

Trong kiến trúc microservices, việc quản lý thủ công địa chỉ mạng của nhiều service sẽ trở nên phức tạp khi ứng dụng lớn dần. Eureka Server đóng vai trò một service registry (sổ đăng ký dịch vụ) tập trung, theo dõi mọi instance microservice đang hoạt động, giúp việc đăng ký và tìm kiếm service diễn ra liền mạch.

- **Service registry** lưu thông tin về mọi microservice đã đăng ký.
- **Đăng ký client** để tự động đăng ký các instance service khi khởi động.
- **Service discovery** giúp các microservice tìm và giao tiếp với nhau một cách động.

### Tại sao dùng Eureka Server trong ứng dụng Spring Boot?

Eureka Server tuân theo nguyên tắc **Đăng ký – Tra cứu – Kết nối** (Register–Lookup–Connect). Cách tiếp cận này đơn giản hóa việc quản lý service trong môi trường phân tán.

- **Service registry tập trung:** duy trì danh mục mọi microservice đang có và địa chỉ mạng của chúng.
- **Tự động đăng ký:** client tự động đăng ký và hủy đăng ký với Eureka Server, giảm cấu hình thủ công.
- **Hỗ trợ cân bằng tải:** cho phép cân bằng tải phía client bằng các thư viện như Ribbon.
- **Giám sát sức khỏe:** hỗ trợ health check để chỉ các instance khỏe mạnh mới được tìm thấy.
- **Tích hợp liền mạch với Spring Cloud:** hoạt động hiệu quả trong hệ sinh thái Spring Cloud, giúp việc mở rộng và triển khai đơn giản hơn.

*Ghi chú của người dịch: Ribbon đã bị gỡ khỏi Spring Cloud từ 2020.0; hiện dùng Spring Cloud LoadBalancer (bài [13-07](13-07-spring-cloud-loadbalancer.md)).*

### Cấu hình Eureka Server

#### Bước 1: Tạo project Spring Boot

Tạo một project Spring Boot bằng [Spring Initializr](13-02-spring-cloud-project-spring-initializr.md).

#### Thêm các dependency:

- Spring Web
- Eureka Server
- Spring DevTools

![Spring_initializr](https://media.geeksforgeeks.org/wp-content/uploads/20260625150238579617/Spring_initializr.png)

#### Bước 2: Kiểm tra các dependency Maven

Kiểm tra các dependency sau trong file `pom.xml` của cả ứng dụng server và client.

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0
         https://maven.apache.org/xsd/maven-4.0.0.xsd">

    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.3.0</version>
        <relativePath/>
    </parent>

    <groupId>org.geeksforgeeks</groupId>
    <artifactId>eureka-server</artifactId>
    <version>0.0.1-SNAPSHOT</version>
    <name>eureka-server</name>
    <description>Spring Boot Eureka Server Example</description>

    <properties>
        <java.version>17</java.version>
        <spring-cloud.version>2023.0.2</spring-cloud.version>
    </properties>

    <dependencies>

        <!-- Spring Web -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>

        <!-- Eureka Server -->
        <dependency>
            <groupId>org.springframework.cloud</groupId>
            <artifactId>spring-cloud-starter-netflix-eureka-server</artifactId>
        </dependency>

        <!-- DevTools -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-devtools</artifactId>
            <scope>runtime</scope>
            <optional>true</optional>
        </dependency>

        <!-- Testing -->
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

</project>
```

*Ghi chú của người dịch: đây chỉ là `pom.xml` của **server**. Ứng dụng client (các service đăng ký vào Eureka) dùng `spring-cloud-starter-netflix-eureka-client` thay cho `...-eureka-server` (xem bài [Service Discovery](13-04-service-discovery.md)).*

#### Bước 3: Cấu hình application properties

Định nghĩa các cấu hình liên quan tới Eureka trong `application.yml` hoặc `application.properties`.

```yaml
server:
  port: 8761
spring:
  application:
    name: EUREKA-SERVER
eureka:
  client:
    register-with-eureka: false
    fetch-registry: false
```

*Ghi chú của người dịch: bản thân Eureka Server cũng chứa một Eureka client; hai thuộc tính `register-with-eureka: false` và `fetch-registry: false` ngăn server tự đăng ký vào chính nó và tự lấy registry, nếu không log sẽ đầy cảnh báo khi chỉ chạy một server.*

#### Bước 4: Bật Eureka Server

Để biến một ứng dụng Spring Boot thành Eureka Server, dùng annotation `@EnableEurekaServer`.

```java
package org.geeksforgeeks.registry.serviceregistry;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

@SpringBootApplication
@EnableEurekaServer
public class ServiceRegistryApplication {

    public static void main(String[] args) {
        SpringApplication.run(ServiceRegistryApplication.class, args);
    }
}
```

#### Bước 5: Chạy ứng dụng

- Chuột phải vào project.
- Chạy `ServiceRegistryApplication`.

Sau khi ứng dụng khởi động thành công, Eureka Server sẽ sẵn sàng ở cổng 8761. Khi Eureka Server đang chạy, truy cập dashboard tại:

URL: `http://localhost:8761`

Dashboard hiển thị mọi microservice đã đăng ký và trạng thái của chúng. Ví dụ các service đã đăng ký:

- API-GATEWAY
- STUDENT-APP
- TEACHER-APP

![Spring-Boot---Eureka-Server](https://media.geeksforgeeks.org/wp-content/uploads/20231010105006/Spring-Boot---Eureka-Server-660.webp)

*Dashboard của Eureka*

*Ghi chú của người dịch: ba service trên chỉ xuất hiện khi bạn đã có các ứng dụng client tương ứng đang chạy và đăng ký vào server; với riêng Eureka Server vừa tạo, danh sách instance sẽ trống.*

### Các trường hợp sử dụng Eureka Server

Eureka Server được dùng rộng rãi trong:

- **Kiến trúc microservices:** thành phần cốt lõi cho việc đăng ký và tìm kiếm service.
- **Hệ thống phân tán:** đơn giản hóa giao tiếp giữa các service và quản lý phụ thuộc.
- **Cân bằng tải và chuyển đổi dự phòng (failover):** phối hợp với các bộ cân bằng tải để phân phối lưu lượng hiệu quả.

### Các lựa chọn thay thế Eureka

Dù Eureka được dùng rộng rãi, các công cụ khác cũng cung cấp tính năng đăng ký và tìm kiếm service:

- **Consul:** do HashiCorp phát triển, hỗ trợ health check, lưu trữ key-value và thiết lập nhiều datacenter.
- **Apache ZooKeeper:** cung cấp service discovery và quản lý cấu hình, thường dùng trong các hệ thống phân tán lớn.
- **Etcd:** gọn nhẹ, lý tưởng cho môi trường dựa trên Kubernetes cần tính sẵn sàng cao.

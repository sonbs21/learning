# Spring Cloud là gì?

> Nguồn: https://www.geeksforgeeks.org/java/what-is-spring-cloud/

Spring Cloud là một phần mở rộng của Spring Framework, giúp đơn giản hóa việc xây dựng các ứng dụng phân tán và ứng dụng theo kiến trúc microservices. Nó hoạt động cùng Spring Boot để cung cấp các công cụ dùng ngay cho những mẫu (pattern) phổ biến trên cloud. Nhờ vậy lập trình viên có thể nhanh chóng phát triển các hệ thống có khả năng mở rộng và chịu lỗi tốt.

- Cung cấp công cụ cho kiến trúc microservices như service discovery (tự tìm dịch vụ) và cân bằng tải (load balancing).
- Hỗ trợ quản lý cấu hình tập trung cho nhiều service.
- Đơn giản hóa các thách thức của hệ thống phân tán như khả năng chịu lỗi và giao tiếp giữa các service.

![what_is_spring_cloud_](https://media.geeksforgeeks.org/wp-content/uploads/20250918155209675451/what_is_spring_cloud_.webp)

*Spring Cloud là gì*

Spring Cloud cung cấp một tập tính năng phong phú cho việc phát triển cloud-native:

- [**Service Discovery:**](../14-java-microservices/14-06-service-discovery-and-service-registry.md) với các công cụ như Eureka, các service có thể đăng ký và tìm thấy nhau một cách động.
- [**Cấu hình tập trung:**](https://www.geeksforgeeks.org/advance-java/managing-configuration-for-microservices-with-spring-cloud-config/) quản lý cấu hình ứng dụng bằng Spring Cloud Config Server.
- [**Cân bằng tải:**](../14-java-microservices/14-09-load-balancing-and-fault-tolerance.md) tích hợp với Spring Cloud LoadBalancer và Ribbon để cân bằng tải phía client.
- [**Circuit breaker và khả năng phục hồi:**](https://www.geeksforgeeks.org/system-design/what-is-circuit-breaker-pattern-in-microservices/) cung cấp khả năng chịu lỗi qua Resilience4j và Hystrix (cũ).
- [**Distributed tracing:**](../14-java-microservices/14-10-distributed-tracing.md) dùng Spring Cloud Sleuth để theo dõi request đi qua các service.
- [**API Gateway:**](13-09-spring-cloud-gateway.md) Spring Cloud Gateway đóng vai trò điểm vào duy nhất cho việc định tuyến, lọc và bảo mật.
- **Messaging:** tích hợp với RabbitMQ, Kafka và các nền tảng nhắn tin khác cho hệ thống hướng sự kiện.

*Ghi chú của người dịch: danh sách trên trộn công nghệ cũ và mới. Netflix Ribbon và Hystrix đã bị gỡ khỏi Spring Cloud từ bản phát hành 2020.0; thay thế lần lượt là Spring Cloud LoadBalancer và Resilience4j (qua Spring Cloud Circuit Breaker). Spring Cloud Sleuth không hỗ trợ Spring Boot 3; với Boot 3 dùng Micrometer Tracing (xem bài [Zipkin](13-11-tracing-services-with-zipkin.md)).*

### Thêm Spring Cloud BOM vào ứng dụng

Spring Cloud cung cấp một Bill of Materials (BOM) để đảm bảo phiên bản các dependency nhất quán trong toàn project.

#### Với Maven

```xml
<properties>
    <spring-cloud.version>2022.0.1</spring-cloud.version>
</properties>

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
```

#### Với Gradle

```groovy
plugins {
  id 'java'
  id 'org.springframework.boot' version '3.0.5'
  id 'io.spring.dependency-management' version '1.1.0'
}

ext {
  set('springCloudVersion', "2022.0.1")
}

dependencyManagement {
  imports {
    mavenBom "org.springframework.cloud:spring-cloud-dependencies:${springCloudVersion}"
  }
}
```

*Ghi chú của người dịch: mỗi phiên bản Spring Cloud (release train) chỉ tương thích với một dải phiên bản Spring Boot nhất định; ví dụ 2022.0.x đi với Boot 3.0/3.1, 2023.0.x đi với Boot 3.2/3.3. Nên chọn theo bảng tương thích trên trang Spring Cloud, hoặc để Spring Initializr tự điền.*

### Các bước tạo một project Spring Cloud mới

#### Bước 1: Mở Spring Initializr

Ta có thể tạo project Spring Cloud mới bằng [Spring Initializr](https://www.geeksforgeeks.org/java/how-to-create-a-spring-boot-project-in-spring-initializr-and-run-it-in-intellij-idea/).

#### Bước 2: Cấu hình thông tin project

Điền các thông tin sau:

- **Name:** tên project của bạn
- **Type:** Maven Project
- **Java Version:** 11 trở lên
- **Packaging:** tùy nhu cầu
- **Language:** tùy nhu cầu
- **Group:** tên gốc duy nhất của công ty hoặc nhóm tạo ra project
- **Artifact:** tên duy nhất của project
- **Version:** mặc định
- **Description:** tùy nhu cầu
- **Package:** tên package của bạn

*Ghi chú của người dịch: Spring Boot 3 (và các bản Spring Cloud 2022.0 trở về sau, như BOM ở trên) yêu cầu Java 17 trở lên; Java 11 chỉ dùng được với Spring Boot 2.x.*

![](https://media.geeksforgeeks.org/wp-content/cdn-uploads/20230407111514/Spring-Cloud-1.png)

#### Bước 3: Thêm dependency

Bấm "Add Dependencies" và tìm các module Spring Cloud như Eureka, Config hoặc OpenFeign.

![](https://media.geeksforgeeks.org/wp-content/cdn-uploads/20230407111509/Spring-Cloud-2.png)

#### Bước 4: Tạo project

Bấm "Generate" để tải về project Spring Cloud đã cấu hình.

![](https://media.geeksforgeeks.org/wp-content/cdn-uploads/20230407111506/Spring-Cloud-3.png)

#### Bước 5: Import project

Giải nén và import project vào IDE như IntelliJ hoặc Eclipse.

#### Bước 6: Thêm các starter (tùy chọn)

Spring Cloud cung cấp các starter có thể thêm vào dưới dạng dependency để bật các tính năng cloud-native trong project. Thêm các thành phần như Spring Cloud LoadBalancer, Eureka Server và OpenFeign tùy theo yêu cầu.

#### Với Maven

```xml
<dependencies>
    <dependency>
        <groupId>org.springframework.cloud</groupId>
        <artifactId>spring-cloud-starter-loadbalancer</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.cloud</groupId>
        <artifactId>spring-cloud-starter-netflix-eureka-server</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.cloud</groupId>
        <artifactId>spring-cloud-starter-openfeign</artifactId>
    </dependency>
    .....
<dependencies>
```

*Ghi chú của người dịch: thẻ đóng cuối cùng phải là `</dependencies>` (bài gốc viết `<dependencies>`).*

#### Với Gradle

```groovy
dependencies {
    implementation("org.springframework.cloud:spring-cloud-starter-loadbalancer")
    implementation("org.springframework.cloud:spring-cloud-starter-netflix-eureka-server")
    implementation("org.springframework.cloud:spring-cloud-starter-openfeign")
    ...........
}
```

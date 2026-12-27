# Spring Boot – Starters

> Nguồn: https://www.geeksforgeeks.org/springboot/spring-boot-starters/

Spring Boot Starters là các gói dependency được cấu hình sẵn giúp đơn giản hóa việc thiết lập project trong [Spring Boot](08-01-introduction-to-spring-boot.md). Chúng gom các thư viện thường dùng lại với nhau, nên lập trình viên không cần tự thêm và quản lý nhiều dependency. Starter giúp phát triển nhanh hơn và giảm độ phức tạp của cấu hình.

- Cung cấp các gói dependency làm sẵn cho từng tính năng cụ thể (web, data, security, v.v.).
- Tự động quản lý các phiên bản thư viện tương thích.
- Giảm cấu hình rườm rà trong `pom.xml` hoặc `build.gradle`.

### Ưu điểm của Spring Boot Starters

Các ưu điểm của việc dùng Starter như sau:

- Tăng năng suất nhờ giảm thời gian cấu hình cho lập trình viên.
- Quản lý POM dễ hơn vì số dependency phải thêm giảm đi.
- Cấu hình dependency đã được kiểm thử, sẵn sàng cho production và được hỗ trợ.
- Không cần nhớ tên và phiên bản của các dependency.

**Ví dụ: Spring Boot Starter Data JPA**

- Dependency duy nhất này tự động bao gồm Hibernate, Spring Data JPA, quản lý transaction và các thư viện cần thiết khác.
- Trước đây, lập trình viên phải tự thêm từng dependency liên quan. Giờ một starter duy nhất lo tất cả.

```xml
<dependencies>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-jpa</artifactId>
    </dependency>
</dependencies>
```

Nó mang lại mọi dependency cần thiết, có thể xem trong tab Maven của IntelliJ IDEA.

![Spring Boot Data JPA dependencies](https://media.geeksforgeeks.org/wp-content/uploads/20210605115604/Screenshot20210605at111910AM.png)

### Quy ước đặt tên

Mọi starter chính thức theo mẫu:

```
spring-boot-starter-*
```

- `*` đại diện cho công nghệ hoặc module cụ thể.
- Nó có thể là web, cơ sở dữ liệu, logging, security hoặc cấu hình.
- Tiền tố dành riêng: `spring-boot` chỉ dùng cho các starter chính thức.

## Starter bên thứ ba

Lập trình viên có thể tạo starter tùy chỉnh cho các cấu hình tái sử dụng.

- Tên KHÔNG được bắt đầu bằng `spring-boot` (dành riêng cho starter chính thức).
- Nên bắt đầu bằng tên project.
- Ví dụ: `gfg-code-template-spring-boot-starter`

## Các loại Spring Boot Starter

Spring Boot cung cấp các starter trong group `org.springframework.boot`, được chia thành ba loại chính:

### 1. Spring Boot Application Starters

Dùng để xây dựng ứng dụng với các công nghệ cụ thể.

| Tên | Mô tả |
| --- | --- |
| spring-boot-starter | Starter cốt lõi, gồm hỗ trợ auto-configuration, logging và YAML |
| spring-boot-starter-activemq | Starter cho JMS messaging dùng Apache ActiveMQ |
| spring-boot-starter-amqp | Starter để dùng Spring AMQP và Rabbit MQ |
| spring-boot-starter-aop | Starter cho lập trình hướng khía cạnh với Spring AOP và AspectJ |
| spring-boot-starter-artemis | Starter cho JMS messaging dùng Apache Artemis |
| spring-boot-starter-batch | Starter để dùng Spring Batch |
| spring-boot-starter-cache | Starter để dùng hỗ trợ caching của Spring Framework |
| spring-boot-starter-data-cassandra | Starter để dùng cơ sở dữ liệu phân tán Cassandra và Spring Data Cassandra |
| spring-boot-starter-data-cassandra-reactive | Starter để dùng cơ sở dữ liệu phân tán Cassandra và Spring Data Cassandra Reactive |
| spring-boot-starter-data-couchbase | Starter để dùng cơ sở dữ liệu hướng tài liệu Couchbase và Spring Data Couchbase |
| spring-boot-starter-data-couchbase-reactive | Starter để dùng cơ sở dữ liệu hướng tài liệu Couchbase và Spring Data Couchbase Reactive |
| spring-boot-starter-data-elasticsearch | Starter để dùng công cụ tìm kiếm và phân tích Elasticsearch và Spring Data Elasticsearch |
| spring-boot-starter-data-jdbc | Starter để dùng Spring Data JDBC |
| spring-boot-starter-data-jpa | Starter để dùng Spring Data JPA với Hibernate |
| spring-boot-starter-data-ldap | Starter để dùng Spring Data LDAP |
| spring-boot-starter-data-mongodb | Starter để dùng cơ sở dữ liệu hướng tài liệu MongoDB và Spring Data MongoDB |
| spring-boot-starter-data-mongodb-reactive | Starter để dùng cơ sở dữ liệu hướng tài liệu MongoDB và Spring Data MongoDB Reactive |
| spring-boot-starter-data-neo4j | Starter để dùng cơ sở dữ liệu đồ thị Neo4j và Spring Data Neo4j |
| spring-boot-starter-data-r2dbc | Starter để dùng Spring Data R2DBC |
| spring-boot-starter-data-redis | Starter để dùng kho dữ liệu key-value Redis với Spring Data Redis và client Lettuce |
| spring-boot-starter-data-redis-reactive | Starter để dùng kho dữ liệu key-value Redis với Spring Data Redis reactive và client Lettuce |
| spring-boot-starter-data-rest | Starter để cung cấp các repository Spring Data qua REST bằng Spring Data REST |
| spring-boot-starter-freemarker | Starter để xây dựng ứng dụng web MVC dùng view FreeMarker |
| spring-boot-starter-groovy-templates | Starter để xây dựng ứng dụng web MVC dùng view Groovy Templates |
| spring-boot-starter-hateoas | Starter để xây dựng ứng dụng web RESTful dựa trên hypermedia với Spring MVC và Spring HATEOAS |
| spring-boot-starter-integration | Starter để dùng Spring Integration |
| spring-boot-starter-jdbc | Starter để dùng JDBC với connection pool HikariCP |
| spring-boot-starter-jersey | Starter để xây dựng ứng dụng web RESTful dùng JAX-RS và Jersey. Một lựa chọn thay thế cho spring-boot-starter-web |
| spring-boot-starter-jooq | Starter để dùng jOOQ truy cập cơ sở dữ liệu SQL. Một lựa chọn thay thế cho spring-boot-starter-data-jpa hoặc spring-boot-starter-jdbc |
| spring-boot-starter-json | Starter để đọc và ghi JSON |
| spring-boot-starter-jta-atomikos | Starter cho JTA transaction dùng Atomikos |
| spring-boot-starter-mail | Starter để dùng Java Mail và hỗ trợ gửi email của Spring Framework |
| spring-boot-starter-mustache | Starter để xây dựng ứng dụng web dùng view Mustache |
| spring-boot-starter-oauth2-client | Starter để dùng tính năng client OAuth2/OpenID Connect của Spring Security |
| spring-boot-starter-oauth2-resource-server | Starter để dùng tính năng resource server OAuth2 của Spring Security |
| spring-boot-starter-quartz | Starter để dùng bộ lập lịch Quartz |
| spring-boot-starter-rsocket | Starter để xây dựng client và server RSocket |
| spring-boot-starter-security | Starter để dùng Spring Security |
| spring-boot-starter-test | Starter để kiểm thử ứng dụng Spring Boot với các thư viện gồm JUnit Jupiter, Hamcrest và Mockito |
| spring-boot-starter-thymeleaf | Starter để xây dựng ứng dụng web MVC dùng view Thymeleaf |
| spring-boot-starter-validation | Starter để dùng Java Bean Validation với Hibernate Validator |
| spring-boot-starter-web | Starter để xây dựng ứng dụng web, kể cả RESTful, dùng Spring MVC. Dùng Tomcat làm container nhúng mặc định. |
| spring-boot-starter-web-services | Starter để dùng Spring Web Services |
| spring-boot-starter-webflux | Starter để xây dựng ứng dụng WebFlux dùng hỗ trợ Reactive Web của Spring Framework |
| spring-boot-starter-websocket | Starter để xây dựng ứng dụng WebSocket dùng hỗ trợ WebSocket của Spring Framework |

### 2. Spring Boot Production Starters

Dùng để giám sát và quản lý ứng dụng trong production.

| Tên | Mô tả |
| --- | --- |
| spring-boot-starter-actuator | Starter để dùng [Actuator](08-16-actuator.md) của Spring Boot, cung cấp các tính năng sẵn sàng cho production giúp giám sát và quản lý ứng dụng |

### 3. Spring Boot Technical Starters

Dùng để thay đổi hoặc cấu hình các công nghệ nền tảng bên dưới.

| Tên | Mô tả |
| --- | --- |
| spring-boot-starter-jetty | Starter để dùng Jetty làm servlet container nhúng. Một lựa chọn thay thế cho spring-boot-starter-tomcat |
| spring-boot-starter-log4j2 | Starter để dùng Log4j2 cho logging. Một lựa chọn thay thế cho spring-boot-starter-logging |
| spring-boot-starter-logging | Starter cho logging dùng Logback. Starter logging mặc định |
| spring-boot-starter-reactor-netty | Starter để dùng Reactor Netty làm HTTP server reactive nhúng. |
| spring-boot-starter-tomcat | Starter để dùng Tomcat làm servlet container nhúng. Starter servlet container mặc định được spring-boot-starter-web sử dụng |
| spring-boot-starter-undertow | Starter để dùng Undertow làm servlet container nhúng. Một lựa chọn thay thế cho spring-boot-starter-tomcat |

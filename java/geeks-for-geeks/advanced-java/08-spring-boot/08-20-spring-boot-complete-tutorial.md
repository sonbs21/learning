# Hướng dẫn Spring Boot

> Nguồn: https://www.geeksforgeeks.org/advance-java/spring-boot/
>
> *Ghi chú của người dịch: đây là trang mục lục tổng hợp của GfG. Những link có bài đã dịch được trỏ về file trong repo này; các link còn lại vẫn trỏ về GfG (bài gốc tiếng Anh). Các bài của phần Spring Boot trong mục lục Advanced Java, theo thứ tự đọc:*
>
> 1. [Giới thiệu Spring Boot](08-01-introduction-to-spring-boot.md)
> 2. [Chạy ứng dụng Spring Boot đầu tiên](08-02-first-spring-boot-application.md)
> 3. [Kiến trúc Spring Boot](08-03-spring-boot-architecture.md)
> 4. [Các annotation của Spring Boot](08-04-spring-boot-annotations.md)
> 5. [Cấu hình bằng application.yml](08-05-configuration-properties-yaml.md)
> 6. [Quản lý dependency](08-06-dependency-management.md)
> 7. [Spring Boot Starters](08-07-starters.md)
> 8. [Giới thiệu RESTful web service](08-08-restful-web-services.md)
> 9. [REST Controller](08-09-rest-controller.md)
> 10. [Ví dụ REST](08-10-spring-boot-rest-example.md)
> 11. [Tạo REST API](08-11-create-rest-api.md)
> 12. [@PathVariable và @RequestParam](08-12-pathvariable-and-requestparam.md)
> 13. [Validation](08-13-validation.md)
> 14. [Kiểm thử REST API](08-14-testing-rest-apis.md)
> 15. [Xử lý exception](08-15-exception-handling.md)
> 16. [Actuator](08-16-actuator.md)
> 17. [DevTools](08-17-devtools.md)
> 18. [Logging](08-18-logging.md)
> 19. [Book Inventory System](08-19-book-inventory-system.md)

Spring Boot là một framework Java xây dựng trên Spring, giúp đơn giản hóa việc phát triển ứng dụng nhờ auto-configuration, server nhúng và rất ít code rườm rà. Nó giúp lập trình viên xây dựng các ứng dụng sẵn sàng cho production cho web, REST API, microservices, bảo mật và triển khai lên cloud.

### Tầm quan trọng của Spring Boot

- **Phát triển nhanh:** nhanh chóng xây dựng ứng dụng sẵn sàng cho production với cấu hình tối thiểu.
- **Auto-Configuration:** giảm code rườm rà, giúp bạn tập trung vào business logic.
- **Thân thiện với microservices:** rất phù hợp để xây dựng và quản lý hệ thống phân tán.
- **Tích hợp liền mạch:** làm việc dễ dàng với cơ sở dữ liệu, bảo mật, hệ thống nhắn tin (messaging) và nền tảng cloud.
- **Được dùng rộng rãi:** được hệ sinh thái Spring hậu thuẫn và được dùng trong các ứng dụng doanh nghiệp thực tế.

## Cơ bản

Bắt đầu bằng việc tìm hiểu Spring Boot, nó khác Spring Framework và Spring MVC thế nào, kiến trúc của nó, và cách thiết lập, chạy ứng dụng Spring Boot đầu tiên.

- [Giới thiệu](08-01-introduction-to-spring-boot.md)
- [Spring vs Spring Boot](https://www.geeksforgeeks.org/java/difference-between-spring-and-spring-boot/)
- [Spring MVC vs Spring Boot](https://www.geeksforgeeks.org/springboot/difference-between-spring-mvc-and-spring-boot/)
- [Kiến trúc Spring Boot](08-03-spring-boot-architecture.md)
- [Maven vs Gradle](https://www.geeksforgeeks.org/java/difference-between-gradle-and-maven/)
- [Spring Initializr](https://www.geeksforgeeks.org/springboot/spring-initializr/)
- Tạo project Spring Boot đầu tiên: [STS](https://www.geeksforgeeks.org/java/how-to-create-and-setup-spring-boot-project-in-spring-tool-suite/), [Eclipse](https://www.geeksforgeeks.org/java/how-to-create-and-setup-spring-boot-project-in-eclipse-ide/) và [IntelliJ IDEA](https://www.geeksforgeeks.org/springboot/how-to-create-a-spring-boot-project-with-intellij-idea/)
- Hiểu về [pom.xml](https://www.geeksforgeeks.org/advance-java/maven-pom/) / [build.gradle](https://www.geeksforgeeks.org/software-engineering/introduction-to-gradle/)
- [Chạy ứng dụng Spring Boot](https://www.geeksforgeeks.org/java/how-to-run-spring-boot-application/)

## Khái niệm cốt lõi

Các khái niệm này là nền tảng để hiểu cách Spring quản lý bean, dependency, cấu hình và các component của ứng dụng.

- [Inversion of Control](../06-spring-core/06-03-spring-ioc-container.md)
- [Dependency Injection](../06-spring-core/06-09-spring-dependency-injection.md)
- [BeanFactory vs. ApplicationContext](https://www.geeksforgeeks.org/springboot/beanfactory-vs-applicationcontext-in-spring/)
- [Vòng đời Spring Bean](../06-spring-core/06-11-bean-life-cycle.md)
- [Tạo một Spring Bean](../06-spring-core/06-08-create-spring-bean-3-ways.md)
- [Scope Singleton, Prototype](https://www.geeksforgeeks.org/java/singleton-and-prototype-bean-scopes-in-java-spring/)
- [Scope tùy chỉnh](../06-spring-core/06-12-bean-scope.md)
- [Spring Autowiring](../06-spring-core/06-10-spring-autowiring.md)
- [DispatcherServlet](../07-spring-mvc/07-02-dispatcher-servlet.md)
- [Component Scanning](https://www.geeksforgeeks.org/springboot/spring-componentscan-annotation-with-example/)
- [@Component, @Service và @Repository](https://www.geeksforgeeks.org/java/difference-between-component-repository-service-and-controller-annotations-in-spring/)

## Tính năng cốt lõi

Spring Boot đi kèm các tính năng cốt lõi như auto-configuration, các starter và cấu hình linh hoạt. Chúng giúp việc thiết lập ứng dụng dễ dàng, nhanh và hiệu quả hơn.

- [Annotations](08-04-spring-boot-annotations.md)
- [Auto-configuration](https://www.geeksforgeeks.org/java/spring-boot-auto-configuration/)
- [Spring Boot – Quản lý dependency](08-06-dependency-management.md)
- [Thực hành tốt cho ứng dụng Spring Boot](https://www.geeksforgeeks.org/java/best-practices-for-structuring-spring-boot-application/)
- [Application Properties](https://www.geeksforgeeks.org/springboot/spring-boot-application-properties/)
- [Cấu hình YAML](08-05-configuration-properties-yaml.md)
- [Actuator](08-16-actuator.md)
- [DevTools](08-17-devtools.md)

## Phát triển REST API

Spring Boot đơn giản hóa việc phát triển REST API để client và server giao tiếp với nhau. Nó giúp lập trình viên xây dựng các web service dễ mở rộng và dễ bảo trì với ít cấu hình hơn.

- [Giới thiệu RESTful Web Services](08-08-restful-web-services.md)
- [@RestController](08-09-rest-controller.md)
- [@RequestMapping](https://www.geeksforgeeks.org/springboot/spring-boot-requestmapping/)
- [@GetMapping và @PostMapping](https://www.geeksforgeeks.org/advance-java/spring-postmapping-and-getmapping-annotation/)
- [@PutMapping và @DeleteMapping](https://www.geeksforgeeks.org/springboot/spring-deletemapping-and-putmapping-annotation/)
- [@PathVariable và @RequestParam](08-12-pathvariable-and-requestparam.md)
- [@RequestBody](https://www.geeksforgeeks.org/springboot/how-to-get-the-body-of-request-in-spring-boot/)
- [Tạo REST API](08-11-create-rest-api.md)
- [Serialization và Deserialization JSON](https://www.geeksforgeeks.org/springboot/json-using-jackson-in-rest-api-implementation-with-spring-boot/)
- [Xử lý exception](08-15-exception-handling.md)
- [Validation](https://www.geeksforgeeks.org/springboot/spring-boot-validation-using-hibernate-validator/)
- [ResponseEntity và HTTP Status Code](https://www.geeksforgeeks.org/advance-java/how-to-use-spring-responseentity-to-manipulate-the-http-response/)
- [Kiến trúc Controller-Service-Repository](https://www.geeksforgeeks.org/java/difference-between-component-repository-service-and-controller-annotations-in-spring/)
- [Tài liệu Swagger/OpenAPI](https://www.geeksforgeeks.org/advance-java/spring-boot-integrating-swagger-openapi/)

## Tích hợp cơ sở dữ liệu và Spring Data JPA

Spring Boot đơn giản hóa việc làm việc với cơ sở dữ liệu và quản lý dữ liệu ứng dụng hiệu quả. Nó giúp lập trình viên xây dựng ứng dụng hướng dữ liệu với ít cấu hình hơn và code gọn hơn.

- [Tích hợp Spring Boot với MySQL](https://www.geeksforgeeks.org/java/spring-boot-integration-with-mysql-as-a-maven-project/)
- [PostgreSQL](https://www.geeksforgeeks.org/springboot/spring-boot-integration-with-postgresql-as-a-maven-project/)
- [MongoDB](https://www.geeksforgeeks.org/springboot/spring-boot-integration-with-mongodb-as-a-maven-project/)
- [Spring Data JPA](https://www.geeksforgeeks.org/java/spring-boot-spring-data-jpa/)
- [Spring Boot JDBC](https://www.geeksforgeeks.org/java/spring-boot-jdbc/)
- [CrudRepository vs JpaRepository](https://www.geeksforgeeks.org/java/spring-boot-difference-between-crudrepository-and-jparepository/)
- [Cơ sở dữ liệu H2](https://www.geeksforgeeks.org/springboot/spring-boot-with-h2-database/)
- [Thao tác CRUD với JPA](https://www.geeksforgeeks.org/java/spring-boot-crud-operations/)
- [Entity và Repository](https://www.geeksforgeeks.org/advance-java/entity-and-repository-in-spring-boot/)
- [Cài đặt One-to-One](https://www.geeksforgeeks.org/advance-java/implement-one-to-one-mapping-in-spring-boot/)
- [Cài đặt One-to-Many](https://www.geeksforgeeks.org/java/how-to-implement-one-to-many-mapping-in-spring-boot/)
- [Cài đặt Many-to-Many](https://www.geeksforgeeks.org/advance-java/implement-many-to-many-mapping-in-spring-boot/)
- [JPQL và Native Query](https://www.geeksforgeeks.org/java/spring-boot-jpa-native-query-with-example/)
- [Phân trang và sắp xếp với JPA](../09-spring-data-jpa/09-12-pagination-and-sorting.md)
- Project: [Todo List API dùng Spring Boot và MySQL](https://www.geeksforgeeks.org/springboot/how-to-create-todo-list-api-using-spring-boot-and-mysql/)

## Lập trình hướng khía cạnh (AOP)

Lập trình hướng khía cạnh (Aspect-Oriented Programming) giúp tách các mối quan tâm cắt ngang (cross-cutting concern) như logging, bảo mật và logic liên quan tới transaction ra khỏi business logic cốt lõi của ứng dụng.

- [Giới thiệu](https://www.geeksforgeeks.org/java/spring-boot-aopaspect-oriented-programming/)
- [Aspect, JoinPoint, Advice](https://www.geeksforgeeks.org/java/spring-aop-aspect-joinpoint-advice/)
- [Các Advice trong Spring Boot](https://www.geeksforgeeks.org/java/usage-of-before-after-around-afterreturning-and-afterthrowing-in-a-single-spring-aop-project/)
- [Before](../12-spring-aop/12-05-before-advice.md)
- [After](../12-spring-aop/12-06-after-advice.md)
- [Around](../12-spring-aop/12-09-around-advice.md)
- [After Throwing](../12-spring-aop/12-08-after-throwing-advice.md)
- [After Returning](../12-spring-aop/12-07-after-returning-advice.md)
- [AOP vs OOP](https://www.geeksforgeeks.org/java/spring-boot-difference-between-aop-and-oop/)
- [AOP vs AspectJ](https://www.geeksforgeeks.org/java/spring-boot-difference-between-aop-and-aspectj/)

## Tính năng nâng cao

Các tính năng nâng cao của Spring Boot giúp lập trình viên xây dựng ứng dụng mạnh mẽ, linh hoạt và sẵn sàng cho production hơn. Chúng đơn giản hóa các tác vụ phát triển thường gặp và cải thiện khả năng bảo trì cũng như hiệu năng ứng dụng.

- [Lập lịch tác vụ](https://www.geeksforgeeks.org/java/spring-boot-scheduling/)
- [Gửi email](https://www.geeksforgeeks.org/springboot/spring-boot-sending-email-via-smtp/)
- [Xử lý file và upload file](https://www.geeksforgeeks.org/java/spring-boot-file-handling/)
- [Caching](https://www.geeksforgeeks.org/java/spring-boot-caching/)
- [Caching với các provider khác](../12-spring-aop/12-12-cache-provider.md)
- [Quản lý transaction](../12-spring-aop/12-11-transaction-management.md)
- [Ánh xạ DTO](https://www.geeksforgeeks.org/java/spring-boot-map-entity-to-dto-using-modelmapper/)
- [Cấu hình ngoại vi (Externalized Configuration)](https://www.geeksforgeeks.org/advance-java/spring-boot-externalized-configuration/)
- [Spring Boot Profiles](https://www.geeksforgeeks.org/springboot/what-is-spring-boot-profiles/)

## Bảo mật Spring Boot

Bảo mật ứng dụng Spring Boot bằng Spring Security. Các chủ đề này bao gồm xác thực, phân quyền, bảo vệ mật khẩu, security filter, xác thực bằng JWT và kiểm soát truy cập theo vai trò.

- [Giới thiệu Spring Security](../11-spring-security/11-01-introduction-to-spring-security.md)
- [Authentication vs Authorization](../11-spring-security/11-04-authentication-and-authorization.md)
- [Mã hóa mật khẩu](https://www.geeksforgeeks.org/advance-java/password-encoding/)
- [Bảo mật REST API](https://www.geeksforgeeks.org/advance-java/securing-rest-apis-with-spring-security/)
- [Xác thực JWT](../11-spring-security/11-14-jwt-authentication.md)
- [Security Filters](https://www.geeksforgeeks.org/advance-java/security-filters-with-spring-boot/)
- Kiểm soát truy cập theo vai trò (Role-Based Access Control)

## Kiểm thử ứng dụng Spring Boot

Kiểm thử Spring Boot giúp đảm bảo ứng dụng hoạt động đúng và tin cậy. Nó cho phép lập trình viên kiểm tra hành vi ứng dụng và phát hiện vấn đề trước khi triển khai.

- [Unit Testing với JUnit](https://www.geeksforgeeks.org/advance-java/introduction-of-junit/)
- [Kiểm thử với Mockito](https://www.geeksforgeeks.org/java/introduction-to-mockito/)
- [Integration Testing với MockMvc](https://www.geeksforgeeks.org/springboot/spring-boot-mockmvc-testing-with-example-project/)
- [Test Slices](https://www.geeksforgeeks.org/advance-java/test-slices-spring-boot/)
- [Integration Testing](https://www.geeksforgeeks.org/advance-java/integration-testing-in-spring-boot/)
- [Dùng ZeroCode để kiểm thử](https://www.geeksforgeeks.org/springboot/how-to-test-spring-boot-project-using-zerocode/)

## Apache Kafka

Apache Kafka là nền tảng nhắn tin phân tán dùng để xây dựng các pipeline dữ liệu thời gian thực và ứng dụng hướng sự kiện. Spring Boot cung cấp tích hợp thuận tiện với Kafka để gửi, nhận và xử lý message.

- [Kafka Producer trong Spring Boot](https://www.geeksforgeeks.org/java/spring-boot-kafka-producer-example/)
- [Kafka Consumer trong Spring Boot](https://www.geeksforgeeks.org/java/spring-boot-kafka-consumer-example/)
- [Gửi message JSON](https://www.geeksforgeeks.org/java/spring-boot-how-to-publish-json-messages-on-apache-kafka/)
- [Nhận message JSON](https://www.geeksforgeeks.org/java/spring-boot-how-to-consume-json-messages-using-apache-kafka/)
- [Gửi message String](https://www.geeksforgeeks.org/java/spring-boot-how-to-publish-string-messages-on-apache-kafka/)
- [Nhận message String](https://www.geeksforgeeks.org/dsa/spring-boot-how-to-consume-string-messages-using-apache-kafka/)
- [Tạo và cấu hình Kafka Topic](https://www.geeksforgeeks.org/java/spring-boot-create-and-configure-topics-in-apache-kafka/)
- [Tích hợp Kafka, Elasticsearch và Grafana](https://www.geeksforgeeks.org/java/spring-boot-consume-message-through-kafka-save-into-elasticsearch-and-plot-into-grafana/)
- [Bật/tắt Kafka Listener động](https://www.geeksforgeeks.org/springboot/spring-boot-start-stop-a-kafka-listener-dynamically/)

## Microservices

Kiến trúc microservices chia ứng dụng thành các service có thể triển khai độc lập. Spring Boot và Spring Cloud cung cấp công cụ để phát triển, giao tiếp giữa và quản lý các service này.

- [Giới thiệu Spring Boot Microservices](../14-java-microservices/14-04-simple-java-microservice-spring-boot.md)
- [Kiến trúc Monolithic vs Microservices](../14-java-microservices/14-02-monolithic-vs-microservices.md)
- Giao tiếp giữa các service (Service-to-Service Communication)
- Giao tiếp dựa trên REST
- [OpenFeign](../13-spring-cloud/13-08-openfeign.md)
- [Service Discovery với Eureka](https://www.geeksforgeeks.org/advance-java/spring-boot-eureka-service-registry/)
- [API Gateway](../14-java-microservices/14-07-api-gateway.md)
- [Cấu hình tập trung](https://www.geeksforgeeks.org/advance-java/managing-configuration-for-microservices-with-spring-cloud-config/)
- [Mẫu Circuit Breaker với Resilience4J](https://www.geeksforgeeks.org/advance-java/spring-boot-circuit-breaker-pattern-with-resilience4j/)
- [Giao tiếp giữa các Spring Microservice](https://www.geeksforgeeks.org/java/different-ways-to-establish-communication-between-spring-microservices/)
- [Triển khai Java Microservices lên AWS Elastic Beanstalk](https://www.geeksforgeeks.org/cloud-computing/deploy-java-microservices-on-aws-elastic-beanstalk/)
- [Project mẫu Microservices](https://www.geeksforgeeks.org/java/java-spring-boot-microservices-sample-project/)

## Docker và triển khai

Spring Boot với Docker và triển khai giúp lập trình viên đóng gói và triển khai ứng dụng hiệu quả trên nhiều môi trường khác nhau. Nó giúp việc phân phối ứng dụng nhất quán, dễ mang đi và dễ quản lý hơn.

- [Giới thiệu Docker](https://www.geeksforgeeks.org/devops/introduction-to-docker/)
- [Docker hóa ứng dụng Spring Boot](https://www.geeksforgeeks.org/java/dockerizing-spring-boot-apps/)
- [Build Docker image cho Spring Boot](https://www.geeksforgeeks.org/springboot/spring-boot-creating-docker-image-using-gradle/)
- [Docker Compose](https://www.geeksforgeeks.org/devops/docker-compose/)
- [Spring Boot với MySQL dùng Docker Compose](https://www.geeksforgeeks.org/devops/dockerize-spring-boot-application-with-mysql/)
- [Spring Boot với Kafka dùng Docker Compose](https://www.geeksforgeeks.org/advance-java/getting-started-with-spring-boot-3-kafka-over-docker-with-docker-composeyaml/)
- Biến môi trường và cấu hình production
- [Logging và giám sát](https://www.geeksforgeeks.org/springboot/monitoring-and-logging-in-spring-boot/)
- Triển khai lên cloud
- [Triển khai lên AWS](https://www.geeksforgeeks.org/devops/deploy-a-spring-boot-application-with-aws/)

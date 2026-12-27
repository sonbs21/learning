# Kiến trúc Spring Framework

> Nguồn: https://www.geeksforgeeks.org/advance-java/spring-framework-architecture/

Spring framework là một framework Java mã nguồn mở được dùng rộng rãi, cung cấp một mô hình lập trình và cấu hình toàn diện để xây dựng ứng dụng doanh nghiệp. Kiến trúc của nó mang tính module và phân tầng, được thiết kế để xây dựng các ứng dụng Java linh hoạt và có khả năng mở rộng.

- Cung cấp cấu trúc dạng module với các tầng như Core, Data Access, Web và Security.
- Dùng Dependency Injection để đạt được liên kết lỏng (loose coupling) giữa các thành phần.
- Hỗ trợ tích hợp với cơ sở dữ liệu, web service và các công cụ doanh nghiệp.

## Kiến trúc Spring Framework

Spring framework mang tính module và gồm nhiều module độc lập nhưng liên kết với nhau. Các module này được chia thành bốn mảng chính:

1. Core Container
2. Data Access/Integration
3. Web
4. Miscellaneous (Khác)

![Spring-Framework_](https://media.geeksforgeeks.org/wp-content/uploads/20250226122317588619/Spring-Framework_.webp)
*Kiến trúc Spring Framework*

Kiến trúc module này đảm bảo tính linh hoạt: lập trình viên chỉ cần đưa vào những module cần cho project, giảm thiểu chi phí thừa.

### 1. Core Container

Core Container cung cấp chức năng nền tảng của Spring framework, bao gồm dependency injection và quản lý bean.

- **Spring Core:** cung cấp nền tảng cho IoC container. Nó quản lý việc tạo đối tượng, nối (wiring) và cấu hình thông qua dependency injection.
- **Spring Beans:** định nghĩa `BeanFactory`, chịu trách nhiệm tạo và quản lý các instance bean. Nó cũng cung cấp `BeanWrapper` để cấu hình và truy cập thuộc tính của bean.
- **Spring Context:** mở rộng `BeanFactory` với các dịch vụ cấp doanh nghiệp như quốc tế hóa (internationalization), nạp tài nguyên, phát sự kiện (event publication) và cấu hình dựa trên annotation thông qua `ApplicationContext`.
- **Spring Expression Language (SpEL):** cung cấp một ngôn ngữ biểu thức mạnh mẽ để truy vấn và thao tác đối tượng lúc runtime.

### 2. Data Access/Integration

Tầng này cung cấp các module để làm việc với cơ sở dữ liệu và các công nghệ lưu trữ (persistence) khác.

- **Spring JDBC:** đơn giản hóa việc tương tác với cơ sở dữ liệu bằng cách loại bỏ code JDBC rườm rà (boilerplate). Nó hỗ trợ quản lý transaction kiểu khai báo (declarative) và chuyển đổi exception (exception translation).
- **Spring ORM:** cung cấp khả năng tích hợp với các công cụ ORM như Hibernate, JPA và MyBatis. Nó đơn giản hóa cấu hình ORM và cho phép quản lý transaction nhất quán.
- **Spring Transaction:** quản lý transaction theo kiểu khai báo hoặc theo kiểu lập trình (programmatic). Nó cung cấp lớp trừu tượng trên các API transaction, tích hợp liền mạch với JDBC, JPA và JTA.

### 3. Tầng Web

Tầng Web cung cấp một bộ module đầy đủ để xây dựng cả ứng dụng web truyền thống lẫn reactive.

- **Spring MVC:** cài đặt mẫu thiết kế Model-View-Controller (MVC). Nó cung cấp công cụ để xử lý HTTP request, kiểm tra dữ liệu (validation), ràng buộc dữ liệu (data binding), và hỗ trợ nhiều công nghệ view như JSP và Thymeleaf.
- **Spring WebFlux:** hỗ trợ xây dựng ứng dụng web reactive, non-blocking bằng Project Reactor. Lý tưởng cho các ứng dụng thông lượng cao, có khả năng mở rộng, tận dụng lập trình hướng sự kiện.
- **Spring Web Services:** đơn giản hóa việc phát triển web service SOAP và RESTful. Nó hỗ trợ thiết kế contract-first với WSDL và cung cấp công cụ để marshalling và unmarshalling các message web service dạng XML.

### 4. Các module khác (Miscellaneous)

Mảng này gồm các module mở rộng khả năng của Spring vượt ra ngoài việc phát triển ứng dụng truyền thống.

- **Spring Security:** cung cấp các cơ chế xác thực (authentication), phân quyền (authorization) và kiểm soát truy cập. Nó hỗ trợ bảo mật dựa trên role và dựa trên biểu thức, đồng thời tích hợp với OAuth2 và JWT theo các chuẩn bảo mật hiện đại.
- **Spring Integration:** cho phép xây dựng kiến trúc hướng message và hướng sự kiện bằng các enterprise integration pattern. Nó hỗ trợ nhiều hệ thống messaging như JMS, AMQP và Kafka.
- **Spring Batch:** hỗ trợ xử lý theo lô (batch processing) với các thành phần tái sử dụng để lập lịch job, quản lý transaction và xử lý khối lượng dữ liệu lớn.
- **Spring Cloud:** cung cấp công cụ để phát triển microservice cloud-native. Nó hỗ trợ service discovery, cấu hình phân tán, circuit breaker và tích hợp với các nền tảng cloud.

## Các nguyên lý cốt lõi của Spring Framework

Kiến trúc của Spring chủ yếu được xây dựng trên hai khái niệm cốt lõi:

- **Dependency Injection (DI):** DI giúp đạt được liên kết lỏng bằng cách để Spring container quản lý việc tạo đối tượng và dependency thông qua `BeanFactory` và `ApplicationContext`.
- **Aspect-Oriented Programming (AOP):** AOP tách các mối quan tâm cắt ngang như ghi log, bảo mật và transaction ra khỏi business logic chính bằng aspect và advice.

## Các lợi ích chính về kiến trúc

- **Tính module:** chỉ dùng những module cần cho project.
- **Liên kết lỏng:** được quản lý thông qua dependency injection và AOP.
- **Tích hợp:** hỗ trợ tích hợp với công cụ ORM, hệ thống messaging và dịch vụ cloud.
- **Cấu hình linh hoạt:** cho phép cấu hình qua XML, annotation hoặc thiết lập dựa trên Java.
- **Khả năng mở rộng và bảo trì:** được thiết kế để hỗ trợ cả kiến trúc monolithic lẫn microservice.

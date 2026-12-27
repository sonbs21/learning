# Advanced Java là gì?

> Nguồn: https://www.geeksforgeeks.org/advance-java/what-is-advanced-java/

Advanced Java là mảng chuyên sâu của lập trình Java, dùng để xây dựng ứng dụng web, ứng dụng doanh nghiệp và ứng dụng làm việc với cơ sở dữ liệu. Nó mở rộng Core Java bằng các API, framework và công cụ mạnh mẽ, giúp lập trình viên tạo ra các hệ thống có khả năng mở rộng, an toàn và hiệu năng cao trong thực tế.

- Xây dựng ứng dụng web động bằng Servlet, JSP và JSF.
- Xử lý khối lượng công việc cấp doanh nghiệp bằng EJB và Spring.
- Quản lý cơ sở dữ liệu hiệu quả bằng JDBC và JPA.
- Viết code gọn gàng, dùng lại được và chia module tốt với các framework như Spring.
- Tích hợp ứng dụng qua API SOAP và REST.

### Kiến trúc của ứng dụng Advanced Java

Kiến trúc Advanced Java định nghĩa cách các thành phần của ứng dụng được tổ chức và tương tác với nhau, giúp chia code thành các tầng để dễ mở rộng và bảo trì hơn.

![introduction-to-Spring-Boot](https://media.geeksforgeeks.org/wp-content/uploads/20260327123123585556/introduction-to-Spring-Boot.webp)

*Kiến trúc*

Các tầng tương tác với nhau để xử lý request của client một cách hiệu quả:

- **Client:** gửi request tới ứng dụng (trình duyệt, ứng dụng di động hoặc API client).
- **Tầng Controller:** nhận request của client và chuyển tiếp tới tầng service.
- **Tầng Service:** chứa logic nghiệp vụ và xử lý request trước khi làm việc với cơ sở dữ liệu.
- **Tầng Repository:** xử lý các thao tác cơ sở dữ liệu bằng JPA/Spring Data và thực hiện các thao tác CRUD.
- **Model (Entity):** biểu diễn cấu trúc dữ liệu được ánh xạ tới các bảng cơ sở dữ liệu.
- **Database:** lưu và truy xuất dữ liệu của ứng dụng.

*Ghi chú của người dịch: kiến trúc phân tầng này là kiểu điển hình của ứng dụng Spring Boot (xem [Kiến trúc Spring Boot](../08-spring-boot/08-01-introduction-to-spring-boot.md)); ứng dụng Servlet/JSP thuần cũng có thể tổ chức theo cùng ý tưởng, với servlet làm controller và JSP làm view.*

### Các công nghệ quan trọng trong Advanced Java

#### 1. Java EE (Jakarta EE)

Một nền tảng để xây dựng các ứng dụng cấp doanh nghiệp, có khả năng mở rộng.

- [**Servlet**](../03-java-servlets/03-01-introduction-java-servlets.md): xử lý request và response của client, tạo nội dung web động.
- [**JSP**](../04-jsp/04-01-introduction-to-jsp.md): nhúng Java vào HTML, đơn giản hóa việc tạo trang web có nội dung động.
- [**JSF**](https://www.geeksforgeeks.org/java/jsf-java-server-faces/): framework giao diện để xây dựng ứng dụng web theo hướng thành phần (component) và hướng sự kiện.
- [**EJB**](https://www.geeksforgeeks.org/java/enterprise-java-beans-ejb/): quản lý logic nghiệp vụ phức tạp, transaction và khả năng mở rộng trong ứng dụng doanh nghiệp.

*Ghi chú của người dịch: từ Jakarta EE 9, các package `javax.*` của nền tảng này đã đổi thành `jakarta.*` (ví dụ `jakarta.servlet`), nên Tomcat 10+ và Spring Boot 3 dùng tên package mới.*

#### 2. JDBC

[JDBC](../02-jdbc/02-07-jdbc-tutorial.md) là viết tắt của Java Database Connectivity; nó kết nối ứng dụng Java với các cơ sở dữ liệu quan hệ bằng truy vấn SQL.

- Thực hiện các thao tác CRUD
- Thực thi truy vấn SQL
- Quản lý transaction

#### 3. Hibernate

[Hibernate](../05-hibernate/05-16-hibernate-tutorial.md) là một framework ORM (Object-Relational Mapping) giúp đơn giản hóa các thao tác cơ sở dữ liệu bằng cách ánh xạ đối tượng Java tới bảng cơ sở dữ liệu.

- Giảm nhu cầu viết SQL
- Cải thiện hiệu năng nhờ caching
- Đơn giản hóa các thao tác cơ sở dữ liệu

#### 4. JPA (Java Persistence API)

[Java Persistence API](https://www.geeksforgeeks.org/java/spring-boot-spring-data-jpa/) là một tập lớp và phương thức để lưu trữ lượng lớn dữ liệu vào cơ sở dữ liệu. JPA là một đặc tả để lưu trữ và quản lý đối tượng Java trong cơ sở dữ liệu bằng ánh xạ đối tượng-quan hệ (ORM).

- [**Spring Data JPA:**](https://www.geeksforgeeks.org/java/spring-boot-spring-data-jpa/) thêm một tầng trừu tượng cao hơn trên JPA, giảm code lặp lại cho các thao tác cơ sở dữ liệu.
- [**Spring Repository:**](../09-spring-data-jpa/09-08-jparepository.md) mở rộng JPA bằng các API cho CRUD, phân trang và sắp xếp qua `CrudRepository` và `PagingAndSortingRepository`.

*Ghi chú của người dịch: JPA (nay gọi là Jakarta Persistence) chủ yếu là một **đặc tả** gồm các interface và annotation; phần cài đặt thật sự do các thư viện như Hibernate cung cấp. Link "Java Persistence API" trong bài gốc trỏ tới bài về Spring Data JPA.*

#### 5. Spring Framework

[Spring Framework](../06-spring-core/06-01-introduction-to-spring-framework.md) là một framework Java mã nguồn mở, gọn nhẹ, giúp đơn giản hóa việc phát triển ứng dụng doanh nghiệp với các tính năng như dependency injection, tính module và hỗ trợ tích hợp.

#### 6. Spring Boot

[Spring Boot](../08-spring-boot/08-01-introduction-to-spring-boot.md) là một framework dựa trên Java, giúp đơn giản hóa việc xây dựng các ứng dụng Spring chạy độc lập, sẵn sàng cho production, với cấu hình tối thiểu và server nhúng sẵn.

#### 7. Các mẫu thiết kế Java

[Các mẫu thiết kế Java (Java Design Patterns)](https://www.geeksforgeeks.org/system-design/java-design-patterns/) là các giải pháp dùng lại được cho những vấn đề phổ biến hay gặp trong giai đoạn thiết kế và phát triển phần mềm.

### Ứng dụng của Advanced Java

- **Hệ thống ngân hàng:** dùng cho giao dịch an toàn, quản lý tài khoản và xử lý tài chính.
- **Nền tảng thương mại điện tử:** vận hành hệ thống mua sắm trực tuyến với các tính năng như thanh toán, đơn hàng và quản lý kho.
- **Ứng dụng doanh nghiệp:** dùng trong ERP, CRM và các hệ thống quản lý kinh doanh quy mô lớn.
- **Ứng dụng web:** xây dựng website động và hệ thống backend bằng Servlet, JSP và Spring.
- **REST API và microservices:** phát triển các API có khả năng mở rộng để giao tiếp giữa các hệ thống phân tán.
- **Ứng dụng trên cloud:** hỗ trợ xây dựng và triển khai ứng dụng trên các nền tảng cloud.

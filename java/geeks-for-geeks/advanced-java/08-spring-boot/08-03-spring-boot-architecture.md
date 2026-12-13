# Kiến trúc Spring Boot

> Nguồn: https://www.geeksforgeeks.org/springboot/spring-boot-architecture/

Spring Boot là một framework xây dựng trên nền [Spring Framework](../06-spring-core/06-01-introduction-to-spring-framework.md), giúp đơn giản hóa việc phát triển ứng dụng nhờ auto-configuration, server nhúng và các tính năng sẵn sàng cho production. Kiến trúc của nó được thiết kế để giảm code rườm rà, giúp xây dựng các ứng dụng [Java](https://www.geeksforgeeks.org/java/java/) độc lập, có khả năng mở rộng và dễ bảo trì.

- Theo kiến trúc phân tầng và theo module để mở rộng tốt hơn
- Có các starter dependency giúp đơn giản hóa việc quản lý dependency
- Cung cấp các tính năng sẵn sàng cho production như giám sát (monitoring) và kiểm tra sức khỏe (health check)

## Các tầng kiến trúc của Spring Boot

Spring Boot gồm bốn tầng sau:

![presentationlayer](https://media.geeksforgeeks.org/wp-content/uploads/20260112154010794308/presentationlayer.webp)
*Các tầng kiến trúc của Spring Boot*

## 1. Presentation Layer (tầng hiển thị)

Presentation Layer đóng vai trò điểm vào của ứng dụng Spring Boot, còn được gọi là tầng controller. Nó chịu trách nhiệm xử lý mọi HTTP request đến và gửi response phù hợp về cho client.

### Trách nhiệm

- Xử lý các HTTP method như GET, POST, PUT, DELETE
- Cung cấp RESTful API thông qua controller
- Thực hiện kiểm tra (validation) request
- Quản lý các điểm vào xác thực (authentication entry point)
- Chuyển đổi đối tượng Java sang JSON và ngược lại
- Chuyển các request đã được kiểm tra tới Business Layer

### Các thành phần thường gặp

- `@RestController` / `@Controller`
- `@RequestMapping`, `@GetMapping`, `@PostMapping`
- `@RequestBody`, `@PathVariable`

## 2. Business Layer (tầng nghiệp vụ)

Business Layer, còn gọi là Service Layer, chứa business logic cốt lõi của ứng dụng. Nó đóng vai trò trung gian giữa Presentation Layer và Persistence Layer.

### Trách nhiệm

- Cài đặt các quy tắc nghiệp vụ và quy trình làm việc
- Xử lý và kiểm tra dữ liệu
- Xử lý logic xác thực (authentication) và phân quyền (authorization) (dùng Spring Security nếu cần)
- Quản lý transaction bằng `@Transactional`
- Giao tiếp với Persistence Layer để lấy hoặc lưu dữ liệu

### Các thành phần thường gặp

- `@Service`
- `@Transactional`

## 3. Persistence Layer (tầng lưu trữ)

Persistence Layer chịu trách nhiệm làm việc với cơ sở dữ liệu và chứa logic truy cập dữ liệu. Nó trừu tượng hóa các thao tác cơ sở dữ liệu bên dưới khỏi phần còn lại của ứng dụng.

### Trách nhiệm

- Ánh xạ đối tượng Java tới bảng cơ sở dữ liệu bằng các ORM framework
- Thực hiện các thao tác CRUD (Create, Read, Update, Delete)
- Quản lý transaction cơ sở dữ liệu
- Hỗ trợ cả cơ sở dữ liệu quan hệ và NoSQL

### Công nghệ sử dụng

- Spring Data JPA
- Hibernate
- R2DBC (cho ứng dụng reactive)

### Các thành phần thường gặp

- `@Repository`
- `JpaRepository`, `CrudRepository`
- `@Entity`, `@Id`, `@Table`

## 4. Database Layer (tầng cơ sở dữ liệu)

Database Layer chứa cơ sở dữ liệu thực tế, nơi dữ liệu ứng dụng được lưu trữ. Nó có thể hỗ trợ:

- Cơ sở dữ liệu quan hệ (MySQL, PostgreSQL, Oracle, SQL Server).
- Cơ sở dữ liệu NoSQL (MongoDB, Cassandra, DynamoDB, Firebase).
- Cơ sở dữ liệu trên cloud để mở rộng.

## Kiến trúc luồng của Spring Boot

![Spring-boot-flow-architecture-660](https://media.geeksforgeeks.org/wp-content/uploads/20260116161026003679/Spring-boot-flow-architecture-660.png)

**Giải thích:**

- Client (frontend hoặc bên gọi API) gửi một HTTP request (GET, POST, PUT, DELETE) tới ứng dụng.
- Request được Controller Layer xử lý, tầng này ánh xạ request tới một handler method cụ thể.
- Service Layer xử lý business logic và giao tiếp với Persistence Layer để lấy hoặc sửa dữ liệu.
- Persistence Layer làm việc với Database Layer bằng Spring Data JPA hoặc R2DBC, thường thông qua một class Repository kế thừa các dịch vụ CRUD.
- Response đã xử lý được trả về dưới dạng JSON.
- Spring Boot Actuator có thể được dùng để giám sát và kiểm tra sức khỏe ứng dụng.

## Giám sát bằng Spring Boot Actuator

Spring Boot cung cấp [Spring Boot Actuator](08-16-actuator.md), thêm các tính năng sẵn sàng cho production vào ứng dụng.

**Các tính năng của Actuator:**

- Kiểm tra sức khỏe (health check)
- Số liệu (metrics) của ứng dụng
- Thông tin môi trường
- Giám sát thread và bộ nhớ
- Các endpoint quản trị tùy chỉnh
- Actuator giúp giám sát sức khỏe và hiệu năng ứng dụng theo thời gian thực.

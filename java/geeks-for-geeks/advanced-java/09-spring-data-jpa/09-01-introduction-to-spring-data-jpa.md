# Spring Data JPA là gì?

> Nguồn: https://www.geeksforgeeks.org/springboot/what-is-spring-data-jpa/

Spring Data JPA là một framework giúp đơn giản hóa việc truy cập cơ sở dữ liệu trong ứng dụng Spring Boot bằng cách cung cấp một lớp trừu tượng bên trên Java Persistence API (JPA). Nó cho phép tích hợp liền mạch với cơ sở dữ liệu quan hệ thông qua Object-Relational Mapping (ORM), loại bỏ nhu cầu viết các câu truy vấn SQL rườm rà.

Với Spring Data JPA, lập trình viên không còn cần:

- Tự viết các class cài đặt DAO.
- Trực tiếp quản lý `EntityManager`.
- Viết đi viết lại các câu truy vấn CRUD.

### Các tính năng chính của Spring Data JPA

- **Trừu tượng hóa repository:** Spring Data JPA cung cấp các interface như `JpaRepository` để thực hiện thao tác CRUD mà không cần viết câu truy vấn SQL.
- **Query method:** ta có thể khai báo các method như `findByName()` hoặc `findByAgeGreaterThan()` và Spring tự động sinh câu truy vấn.
- **Phân trang và sắp xếp:** hỗ trợ phân trang và sắp xếp bằng các method có sẵn như `findAll(Pageable pageable)`.
- **Truy vấn tùy chỉnh:** cho phép viết truy vấn tùy chỉnh bằng annotation `@Query` (JPQL hoặc SQL gốc).
- **Tích hợp với JPA:** làm việc với các JPA provider như Hibernate để ánh xạ đối tượng Java sang bảng cơ sở dữ liệu.

### Các thành phần cốt lõi

- **Entity** -> biểu diễn một bảng trong cơ sở dữ liệu
- **Repository** -> interface cho các thao tác cơ sở dữ liệu
- **Tầng Service** -> chứa business logic
- **JPA Provider** -> phần cài đặt (ví dụ Hibernate)

## Các bước xây dựng ứng dụng Spring Boot với JPA

### Bước 1. Tạo project

1. Dùng [Spring Initializr](https://www.geeksforgeeks.org/springboot/spring-initializr/) hoặc IDE của bạn.
2. Điền các thông tin sau:
   - Project: Maven
   - Language: Java
   - Spring Boot: 3.x (bất kỳ bản 3.x hiện đại nào)
   - Java: 17 (hoặc 21)
3. Thêm các dependency sau:
   - Spring Web
   - Spring Data JPA
   - H2 Database (để kiểm thử nhanh)
4. Cấu trúc project:

Sau khi tạo project, thêm các class sau, khi đó cấu trúc thư mục sẽ như dưới đây:

![Project Structure](https://media.geeksforgeeks.org/wp-content/uploads/20220615132134/projectstructure.gif)

### Bước 2. pom.xml

Nếu dùng Maven, hãy đảm bảo có các dependency này (Initializr sẽ sinh sẵn). Đoạn ví dụ (chỉ phần dependency):

```xml
<dependencies>
  <dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa</artifactId>
  </dependency>

  <dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
  </dependency>

  <dependency>
    <groupId>com.h2database</groupId>
    <artifactId>h2</artifactId>
    <scope>runtime</scope>
  </dependency>

  <dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-test</artifactId>
    <scope>test</scope>
  </dependency>
</dependencies>
```

### Bước 3. Cấu hình datasource (thiết lập nhanh với H2)

Cấu hình datasource của cơ sở dữ liệu trong `src/main/resources/application.properties`:

**application.properties:**

```properties
# H2 config (in-memory)
spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
spring.datasource.username=sa
spring.datasource.password=
spring.datasource.driver-class-name=org.h2.Driver

# JPA / Hibernate
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true

# H2 console (optional)
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console
```

### Bước 4. Định nghĩa class Entity

Hãy xem các file quan trọng của project, bắt đầu với class POJO.

**GeekUserRecord.java:**

```java
package com.gfg.model;

import jakarta.persistence.*;

@Entity
@Table(name = "geek_user")
public class GeekUserRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String email;
    private String gender;
    private Integer numberOfPosts;

    public GeekUserRecord() {}

    // Getters & setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public Integer getNumberOfPosts() { return numberOfPosts; }
    public void setNumberOfPosts(Integer numberOfPosts) { this.numberOfPosts = numberOfPosts; }
}
```

**Giải thích:** biểu diễn một bảng cơ sở dữ liệu bằng một class Java. Các annotation như `@Entity`, `@Table`, `@Id` ánh xạ class và các trường sang bảng và cột. JPA dùng nó để lưu và lấy dữ liệu.

### Bước 5. REST Controller

Giờ hãy xem file controller.

**GeekUserController.java:**

```java
package com.gfg.controller;

import com.gfg.model.GeekUserRecord;
import com.gfg.service.GeekUserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")               // base path
public class GeekUserController {

    private final GeekUserService userService;

    public GeekUserController(GeekUserService userService) {
        this.userService = userService;
    }

    // GET /api/users
    @GetMapping("/users")
    public List<GeekUserRecord> getAllUser() {
        return userService.getAllGeekUsers();
    }

    // POST /api/users
    @PostMapping("/users")
    public ResponseEntity<GeekUserRecord> addUser(@RequestBody GeekUserRecord userRecord) {
        GeekUserRecord saved = userService.addGeekUser(userRecord);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }
}
```

**Giải thích:** xử lý HTTP request và cung cấp REST API. Nó nhận request từ client, gọi tầng service và trả về response. Các annotation như `@GetMapping` và `@PostMapping` định nghĩa các endpoint API.

### Bước 6. Tầng Service

Hãy xem file service.

**GeekUserService.java:**

```java
package com.gfg.service;

import com.gfg.model.GeekUserRecord;
import com.gfg.repository.GeekUserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class GeekUserService {

    private final GeekUserRepository repository;

    public GeekUserService(GeekUserRepository repository) {
        this.repository = repository;
    }

    public List<GeekUserRecord> getAllGeekUsers() {
        return repository.findAll();
    }

    public GeekUserRecord addGeekUser(GeekUserRecord userRecord) {
        return repository.save(userRecord);
    }
}
```

**Giải thích:** chứa business logic và tương tác với tầng repository. Nó xử lý dữ liệu trước khi gửi tới controller hoặc cơ sở dữ liệu. `@Transactional` đảm bảo các thao tác cơ sở dữ liệu an toàn.

### Bước 7. Tạo interface Repository

Giờ ta cần thêm một interface repository, và nó nên kế thừa `CrudRepository`.

**GeekUserRepository.java:**

```java
package com.gfg.repository;

import com.gfg.model.GeekUserRecord;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GeekUserRepository extends JpaRepository<GeekUserRecord, Long> {
    // add custom finder methods if needed, e.g.List<GeekUserRecord> findByName(String name);
}
```

**Giải thích:** đóng vai trò tầng truy cập dữ liệu bằng cách kế thừa `JpaRepository`. Nó cung cấp sẵn các method CRUD như `save()`, `findAll()` mà không cần viết SQL. Spring tự động sinh phần cài đặt truy vấn.

> *Ghi chú của người dịch: code thực tế kế thừa `JpaRepository` (vốn là interface con của `CrudRepository`), không phải trực tiếp `CrudRepository` như câu dẫn nói.*

### Bước 8. Class ứng dụng chính

Giờ ta cần chạy chương trình và kiểm tra kết quả. Để làm vậy, ta chạy file dưới đây.

**SpringDataJPAExampleApplication.java:**

```java
package com.gfg;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SpringDataJPAExampleApplication {
    public static void main(String[] args) {
        SpringApplication.run(SpringDataJPAExampleApplication.class, args);
    }
}
```

## Chạy và kiểm thử ứng dụng

Nhấp chuột phải vào class chính và chạy file như một Java application, ta sẽ thấy kết quả trên console.

**Kết quả:**

![Console-Output](https://media.geeksforgeeks.org/wp-content/uploads/20250317132702338869/Console-Output.gif)
*Chạy và kiểm thử ứng dụng*

Ban đầu vì chưa có bản ghi nào, khi truy cập http://localhost:8080 ta sẽ không thấy dữ liệu. Hãy thêm dữ liệu bằng client [Postman](https://www.geeksforgeeks.org/web-tech/introduction-postman-api-development/). Cần cài Postman để thực hiện thao tác này. URL để thêm user: http://localhost:8080/add-geekuser (hãy nhớ rằng URL này phải khớp với request mapping trong file controller).

![Output](https://media.geeksforgeeks.org/wp-content/uploads/20220615143557/adduser.gif)

Giờ một user đã được thêm. Ta có thể kiểm tra lại bằng http://localhost:8080

![](https://media.geeksforgeeks.org/wp-content/uploads/20220615144039/displayuser.gif)

> *Ghi chú của người dịch: các URL `http://localhost:8080` và `/add-geekuser` (cùng các ảnh) thuộc phiên bản cũ của bài. Với controller hiện tại, hãy dùng `GET http://localhost:8080/api/users` để xem danh sách và `POST http://localhost:8080/api/users` (body JSON, ví dụ `{"name":"Geek","email":"geek@example.com","gender":"M","numberOfPosts":5}`) để thêm user.*

## JPA và Hibernate

| JPA | Hibernate |
| --- | --- |
| Là một đặc tả Java để ánh xạ dữ liệu quan hệ trong ứng dụng Java. Nó không phải là framework. | Hibernate là một ORM framework, nhờ đó có thể lưu trữ dữ liệu bền vững. |
| JPA không cung cấp class cài đặt nào. | Hibernate cung cấp các class cài đặt. |
| Ưu điểm chính là dùng JPQL (Java Persistence Query Language), một ngôn ngữ truy vấn độc lập nền tảng. | Ở đây dùng HQL (Hibernate Query Language). |
| Nằm trong package `javax.persistence`. | Nằm trong package `org.hibernate`. |
| Phần cài đặt của nó có trong Hibernate, EclipseLink, v.v. | Hibernate là một provider của JPA. |
| Việc lưu trữ dữ liệu do `EntityManager` đảm nhiệm. | Việc lưu trữ dữ liệu do `Session` đảm nhiệm. |

> *Ghi chú của người dịch: từ Jakarta EE 9 / JPA 3.0 (dùng trong Spring Boot 3), package là `jakarta.persistence` — chính code ở Bước 4 cũng import `jakarta.persistence.*`.*

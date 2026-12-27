# Spring Boot – JpaRepository kèm ví dụ

> Nguồn: https://www.geeksforgeeks.org/springboot/spring-boot-jparepository-with-example/

`JpaRepository` là một interface trong Spring Data JPA giúp làm việc với cơ sở dữ liệu dễ dàng hơn nhiều. Nó được xây dựng trên nền JPA (Java Persistence API) và cung cấp mọi method cơ bản bạn cần để xử lý dữ liệu.

Với `JpaRepository`, bạn không cần viết câu truy vấn SQL cho các thao tác thông dụng như:

- Lưu dữ liệu
- Cập nhật dữ liệu
- Xóa dữ liệu
- Lấy dữ liệu

Nó còn hỗ trợ sẵn phân trang (chia dữ liệu thành các trang) và sắp xếp (xếp dữ liệu theo thứ tự).

**Cú pháp:**

```java
public interface JpaRepository<T, ID>
        extends PagingAndSortingRepository<T, ID>,
                QueryByExampleExecutor<T>
```

Trong đó:

- **T:** kiểu của entity (ví dụ `User`, `Product`)
- **ID:** kiểu của khóa chính (ví dụ `Long`, `Integer`)

> *Ghi chú của người dịch: từ Spring Data 3 (Spring Boot 3), khai báo thực tế là `JpaRepository<T, ID> extends ListCrudRepository<T, ID>, ListPagingAndSortingRepository<T, ID>, QueryByExampleExecutor<T>` — nhờ vậy `findAll()` trả về `List` thay vì `Iterable`.*

## Các method thường dùng của JpaRepository

Một số method quan trọng nhất có sẵn trong `JpaRepository` được liệt kê dưới đây

**1. saveAll():** lưu tất cả các entity được truyền vào.

```java
<S extends T> List<S> saveAll(Iterable<S> entities)
```

**2. getById():** trả về một tham chiếu tới entity theo ID của nó.

```java
T getById(ID id)
```

> *Ghi chú của người dịch: `getById()` đã bị đánh dấu deprecated; dùng `getReferenceById()` (trả về proxy lười) hoặc `findById()` (trả về `Optional`).*

**3. flush():** đẩy (flush) mọi thay đổi đang chờ xuống cơ sở dữ liệu.

```java
void flush()
```

**4. saveAndFlush():** lưu một entity và flush thay đổi ngay lập tức.

```java
<S extends T> S saveAndFlush(S entity)
```

**5. deleteAllInBatch():** xóa nhiều entity trong một câu truy vấn batch duy nhất.

```java
void deleteAllInBatch(Iterable<T> entities)
```

## Ví dụ cài đặt từng bước

### Bước 1: Tạo project Spring Boot

Dùng [IntelliJ IDEA](https://www.geeksforgeeks.org/springboot/how-to-create-a-spring-boot-project-with-intellij-idea/) hoặc [Spring Initializr](https://start.spring.io/). Thêm các dependency sau:

- Spring Web
- Spring Data JPA
- H2 Database
- Lombok

Đây là code đầy đủ của file **pom.xml**.

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="https://maven.apache.org/POM/4.0.0"
         xmlns:xsi="https://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="https://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    
    <!-- Model version -->
    <modelVersion>4.0.0</modelVersion>
    
    <!-- Parent configuration for Spring Boot -->
    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.0.0</version>
        <relativePath/> <!-- lookup parent from repository -->
    </parent>
    
    <!-- Project metadata -->
    <groupId>com.amiya</groupId>
    <artifactId>Spring-Boot-Demo-Project</artifactId>
    <version>1.0.0-SNAPSHOT</version>
    <name>Spring-Boot-Demo-Project</name>
    <description>Demo project for Spring Boot</description>
    
    <!-- Java version property -->
    <properties>
        <java.version>17</java.version>
    </properties>
    
    <!-- Dependencies required for the project -->
    <dependencies>
        <!-- Spring Boot Starter Web: To build web applications -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        
        <!-- Spring Boot Starter Data JPA: To work with JPA for data access -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa</artifactId>
        </dependency>
        
        <!-- Spring Boot Starter Validation: For Jakarta EE bean validation -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>
        
        <!-- H2 Database: In-memory database for development and testing -->
        <dependency>
            <groupId>com.h2database</groupId>
            <artifactId>h2</artifactId>
            <scope>runtime</scope>
        </dependency>
        
        <!-- Lombok: To reduce boilerplate code in Java classes -->
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>
    </dependencies>
    
    <!-- Build configuration -->
    <build>
        <plugins>
            <!-- Spring Boot Maven Plugin: To package the application as a jar/war -->
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
                <configuration>
                    <excludes>
                        <!-- Exclude Lombok from the final build -->
                        <exclude>
                            <groupId>org.projectlombok</groupId>
                            <artifactId>lombok</artifactId>
                        </exclude>
                    </excludes>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>
```

> *Ghi chú của người dịch: namespace của POM phải dùng `http://` (không phải `https://`).*

### Bước 2: Cấu trúc project

Tạo 4 package như liệt kê dưới đây và tạo một số class, interface bên trong các package này như trong hình

- entity
- repository
- service
- controller

![Packages](https://media.geeksforgeeks.org/wp-content/uploads/20211203234945/crud1.PNG)

### Bước 3: Class Entity

Trong package `entity`, tạo một [class POJO](https://www.geeksforgeeks.org/advance-java/pojo-vs-java-beans/) đơn giản trong file `Department.java`.

```java
package com.amiya.springbootdemoproject.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Represents a Department entity in the application.
 */
@Entity
@Data // Generates getters, setters, toString, equals, and hashCode methods.
@NoArgsConstructor // Generates a no-args constructor.
@AllArgsConstructor // Generates a constructor with all arguments.
@Builder // Generates a builder pattern for creating instances.
public class Department {
    @Id // Specifies the primary key of the entity.
    @GeneratedValue(strategy = GenerationType.AUTO) // Auto-generates the primary key value.
    private Long departmentId; // Unique identifier for the department.
    private String departmentName; // Name of the department.
    private String departmentAddress; // Address of the department.
    private String departmentCode; // Code representing the department.
}
```

### Bước 4: Interface Repository

Trong package `repository`, tạo một interface đơn giản và đặt tên là `DepartmentRepository`. Interface này sẽ kế thừa `JpaRepository` như đã nói ở trên.

![Inside repository package](https://media.geeksforgeeks.org/wp-content/cdn-uploads/20211209003706/Capture268.png)

**Ví dụ:**

```java
package com.amiya.springbootdemoproject.repository;

import com.amiya.springbootdemoproject.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository // Indicates that this interface is a Spring Data repository.
public interface DepartmentRepository extends JpaRepository<Department, Long> {}
```

### Bước 5: Tầng Service

Trong package `service`, tạo một interface tên `DepartmentService` và một class tên `DepartmentServiceImpl`.

**Ví dụ A:**

```java
package com.amiya.springbootdemoproject.service;

import com.amiya.springbootdemoproject.entity.Department;
import java.util.List;
public interface DepartmentService {
    Department saveDepartment(Department department);
    List<Department> fetchDepartmentList();
    Department updateDepartment(Department department, Long departmentId);
    void deleteDepartmentById(Long departmentId);
}
```

**Ví dụ B:**

```java
package com.amiya.springbootdemoproject.service;

import com.amiya.springbootdemoproject.entity.Department;
import com.amiya.springbootdemoproject.repository.DepartmentRepository;
import java.util.List;
import java.util.Objects;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service // Marks this class as a Spring service component.
public class DepartmentServiceImpl implements DepartmentService {

    @Autowired
    private DepartmentRepository departmentRepository; // Injects the DepartmentRepository dependency.

    @Override
    public Department saveDepartment(Department department) {
        // Saves and returns the department entity.
        return departmentRepository.save(department);
    }

    @Override
    public List<Department> fetchDepartmentList() {
        // Retrieves and returns a list of all department entities.
        return (List<Department>) departmentRepository.findAll();
    }

    @Override
    public Department updateDepartment(Department department, Long departmentId) {
        // Finds the existing department by ID.
        Department depDB = departmentRepository.findById(departmentId).get();
        
        // Updates fields if they are not null or empty.
        if (Objects.nonNull(department.getDepartmentName()) && !"".equalsIgnoreCase(department.getDepartmentName())) {
            depDB.setDepartmentName(department.getDepartmentName());
        }
        if (Objects.nonNull(department.getDepartmentAddress()) && !"".equalsIgnoreCase(department.getDepartmentAddress())) {
            depDB.setDepartmentAddress(department.getDepartmentAddress());
        }
        if (Objects.nonNull(department.getDepartmentCode()) && !"".equalsIgnoreCase(department.getDepartmentCode())) {
            depDB.setDepartmentCode(department.getDepartmentCode());
        }
        
        // Saves and returns the updated department entity.
        return departmentRepository.save(depDB);
    }

    @Override
    public void deleteDepartmentById(Long departmentId) {
        // Deletes the department entity by its ID.
        departmentRepository.deleteById(departmentId);
    }
}
```

> *Ghi chú của người dịch: `findById(departmentId).get()` ném `NoSuchElementException` (HTTP 500) nếu ID không tồn tại; nên dùng `orElseThrow(...)` với exception có ý nghĩa và xử lý nó như ở [bài 08-15](../08-spring-boot/08-15-exception-handling.md).*

### Bước 6: Tầng Controller

Trong package `controller`, tạo một class tên `DepartmentController`.

```java
package com.amiya.springbootdemoproject.controller;

import com.amiya.springbootdemoproject.entity.Department;
import com.amiya.springbootdemoproject.service.DepartmentService;
import java.util.List;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
@RestController // Marks this class as a RESTful controller.
public class DepartmentController {

    @Autowired
    private DepartmentService departmentService; // Injects the DepartmentService dependency.
    @PostMapping("/departments")
    public Department saveDepartment(@Valid @RequestBody Department department) {
        return departmentService.saveDepartment(department);
    }
    @GetMapping("/departments")
    public List<Department> fetchDepartmentList() {
        return departmentService.fetchDepartmentList();
    }
 
    @PutMapping("/departments/{id}")
    public Department updateDepartment(@RequestBody Department department, @PathVariable("id") Long departmentId) {
        return departmentService.updateDepartment(department, departmentId);
    }

    @DeleteMapping("/departments/{id}")
    public String deleteDepartmentById(@PathVariable("id") Long departmentId) {
        departmentService.deleteDepartmentById(departmentId);
        return "Deleted Successfully";
    }
}
```

> *Ghi chú của người dịch: `@Valid` ở đây không có tác dụng vì entity `Department` không khai báo ràng buộc validation nào (như `@NotBlank`). Xem [bài 08-13](../08-spring-boot/08-13-validation.md).*

### Bước 7: application.properties

Dưới đây là code của file `application.properties`

```properties
server.port=8082

# H2 Database
spring.h2.console.enabled=true
spring.datasource.url=jdbc:h2:mem:dcbapp
spring.datasource.driverClassName=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=password
spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
```

### Bước 8: Chạy ứng dụng

Giờ chạy ứng dụng và kiểm thử các endpoint bằng Postman, đồng thời xem cơ sở dữ liệu H2.

**Kiểm thử endpoint bằng Postman**

**Endpoint 1:** POST - http://localhost:8082/departments/

![POST request for departments](https://media.geeksforgeeks.org/wp-content/cdn-uploads/20211204001744/crud-2.png)

**Endpoint 2:** GET - http://localhost:8082/departments/

![GET request for departments](https://media.geeksforgeeks.org/wp-content/cdn-uploads/20211204001740/crud-3.png)

**Endpoint 3:** PUT - http://localhost:8082/departments/1

![PUT request for departments](https://media.geeksforgeeks.org/wp-content/cdn-uploads/20211204001738/crud-4.png)

**Endpoint 4:** DELETE - http://localhost:8082/departments/1

![DELETE request for departments](https://media.geeksforgeeks.org/wp-content/cdn-uploads/20211204001735/crud-5.png)

> *Ghi chú của người dịch: từ Spring Boot 3, URL có dấu `/` ở cuối (`/departments/`) không còn khớp với mapping `/departments` và trả về 404 — hãy dùng http://localhost:8082/departments.*

Cơ sở dữ liệu H2 như sau:

![H2 Database](https://media.geeksforgeeks.org/wp-content/cdn-uploads/20211204001733/crud-6.png)

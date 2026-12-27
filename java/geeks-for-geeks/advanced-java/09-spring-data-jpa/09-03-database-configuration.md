# Spring Boot – Tích hợp cơ sở dữ liệu (JPA, Hibernate, MySQL, H2)

> Nguồn: https://www.geeksforgeeks.org/advance-java/spring-boot-database-integration-jpa-hibernate-mysql-h2/
>
> (Mục "Database Configuration" trong mục lục Advanced Java trỏ về bài này.)

Tích hợp cơ sở dữ liệu là phần thiết yếu của hầu hết các ứng dụng [Spring Boot](../08-spring-boot/08-20-spring-boot-complete-tutorial.md), cho phép lưu, lấy, cập nhật và xóa dữ liệu một cách hiệu quả. Spring Boot đơn giản hóa việc kết nối cơ sở dữ liệu bằng cách tích hợp JPA (Java Persistence API) với Hibernate, giúp làm việc dễ dàng với các cơ sở dữ liệu quan hệ như [MySQL](https://www.geeksforgeeks.org/mysql/what-is-mysql/) và H2 với cấu hình tối thiểu.

- Dùng Spring Data JPA và Hibernate để đơn giản hóa thao tác cơ sở dữ liệu.
- Hỗ trợ nhiều cơ sở dữ liệu quan hệ, gồm MySQL, H2, PostgreSQL và Oracle.
- Giảm code rườm rà nhờ tự động xử lý việc ánh xạ entity và các thao tác CRUD.

## Các cách tích hợp cơ sở dữ liệu trong Spring Boot

### Spring JDBC (JdbcTemplate)

[Spring JDBC](../10-spring-jdbc/10-03-jdbc-template.md) (JdbcTemplate) là một framework truy cập dữ liệu gọn nhẹ, đơn giản hóa việc làm việc với JDBC bằng cách giảm code rườm rà. Nó cho phép lập trình viên thực thi trực tiếp câu truy vấn SQL trong khi tự động lo việc quản lý tài nguyên và xử lý exception.

- Lý tưởng cho các ứng dụng cần câu truy vấn SQL tùy chỉnh.
- Phù hợp nhất với ứng dụng cỡ nhỏ đến vừa có thao tác cơ sở dữ liệu đơn giản.

### Java Persistence API (JPA)

[Java Persistence API](https://www.geeksforgeeks.org/java/jpa-introduction/) (JPA) là một đặc tả Java quy định cách các đối tượng Java được ánh xạ sang bảng cơ sở dữ liệu quan hệ. Nó cung cấp một API chuẩn để thực hiện thao tác cơ sở dữ liệu mà không phụ thuộc vào một bản cài đặt ORM cụ thể.

- Ánh xạ class Java sang bảng cơ sở dữ liệu.
- Giảm code SQL rườm rà.

### Hibernate ORM

[Hibernate](../05-hibernate/05-16-hibernate-tutorial.md) ORM là một framework Object-Relational Mapping (ORM) phổ biến, ánh xạ đối tượng Java sang bảng cơ sở dữ liệu. Nó tự động sinh câu truy vấn SQL và quản lý vòng đời lưu trữ của các entity.

- Tự động ánh xạ bảng.
- Quản lý vòng đời entity.
- Lazy loading và eager loading.

### Spring Data JPA

[Spring Data JPA](https://www.geeksforgeeks.org/java/spring-boot-spring-data-jpa/) đơn giản hóa việc truy cập cơ sở dữ liệu bằng cách cung cấp các interface repository để thực hiện thao tác CRUD mà không cần viết câu truy vấn SQL. Nó hoạt động bên trên JPA và thường dùng Hibernate làm bản cài đặt mặc định.

- Có sẵn các thao tác CRUD.
- Phân trang và sắp xếp.
- Các method repository tùy chỉnh.

## Các bước tích hợp MySQL và H2 vào ứng dụng Spring Boot

Làm theo các bước sau để dùng cơ sở dữ liệu MySQL và H2 trong một ứng dụng Spring Boot.

### Bước 1: Tạo project Spring Boot mới

Dùng IDE bạn thích để tạo một project Spring Boot mới với các thiết lập sau:

- Name: spring-boot-database-integration
- Language: Java
- Type: Maven
- Packaging: Jar

Nhấn nút Next.

![Project Metadata](https://media.geeksforgeeks.org/wp-content/uploads/20240814080025/int1.png)

### Bước 2: Thêm các dependency

Thêm các dependency sau vào project Spring Boot.

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="https://maven.apache.org/POM/4.0.0" xmlns:xsi="https://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="https://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.3.2</version>
        <relativePath/> <!-- lookup parent from repository -->
    </parent>
    <groupId>com.gfg</groupId>
    <artifactId>spring-boot-database-integration</artifactId>
    <version>0.0.1-SNAPSHOT</version>
    <name>spring-boot-database-integration</name>
    <description>spring-boot-database-integration</description>
    <url/>
    <licenses>
        <license/>
    </licenses>
    <developers>
        <developer/>
    </developers>
    <scm>
        <connection/>
        <developerConnection/>
        <tag/>
        <url/>
    </scm>
    <properties>
        <java.version>17</java.version>
    </properties>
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
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-devtools</artifactId>
            <scope>runtime</scope>
            <optional>true</optional>
        </dependency>
        <dependency>
            <groupId>com.mysql</groupId>
            <artifactId>mysql-connector-j</artifactId>
            <scope>runtime</scope>
        </dependency>

        <dependency>
            <groupId>com.h2database</groupId>
            <artifactId>h2</artifactId>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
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
                <configuration>
                    <excludes>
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

Cấu trúc project sẽ như sau:

![Project Folder Structure](https://media.geeksforgeeks.org/wp-content/uploads/20240814080058/integratefile.png)

### Bước 3: Cấu hình application properties

Mở `application.properties` và thêm cấu hình MySQL. File này cấu hình các thông tin kết nối cần thiết để tích hợp MySQL vào ứng dụng Spring Boot.

```properties
spring.application.name=spring-boot-database-integration
# MySQL Configuration
spring.datasource.url=jdbc:mysql://localhost:3306/testdb
spring.datasource.username=root
spring.datasource.password=mypassword
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQL8Dialect
```

> *Ghi chú của người dịch: với Spring Boot 3 (Hibernate 6), `MySQL8Dialect` đã lỗi thời — có thể bỏ hẳn dòng dialect (Hibernate tự nhận diện) hoặc dùng `org.hibernate.dialect.MySQLDialect`. Không nên ghi mật khẩu thật trực tiếp vào file; hãy dùng biến môi trường, ví dụ `spring.datasource.password=${DB_PASSWORD}`.*

### Bước 4: Cấu hình application dev properties

Tạo `application-dev.properties` và thêm cấu hình H2. File này thiết lập cơ sở dữ liệu H2 trong bộ nhớ cho mục đích phát triển và kiểm thử.

```properties
# H2 Database Configuration
spring.datasource.url=jdbc:h2:mem:testdb
spring.datasource.driverClassName=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=password
spring.jpa.hibernate.ddl-auto=update
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console
```

> *Ghi chú của người dịch: file `application-dev.properties` chỉ được nạp khi profile `dev` được kích hoạt, ví dụ chạy với `--spring.profiles.active=dev` hoặc thêm `spring.profiles.active=dev` vào `application.properties`. Khi đó cần lưu ý dòng `hibernate.dialect` MySQL ở Bước 3 vẫn được áp dụng; nên bỏ dòng đó để H2 dùng đúng dialect của nó.*

### Bước 5: Entity Customer

`Customer` là class entity biểu diễn bảng `Customer` trong cơ sở dữ liệu. Nó định nghĩa các trường, constructor và các method getter/setter cần cho entity.

```java
package com.gfg.springbootdatabaseintegration;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String firstName;
    private String lastName;
    private String email;

    // Constructors
    public Customer() {
    }

    public Customer(String firstName, String lastName, String email) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
```

### Bước 6: Customer Repository

`CustomerRepository` là một repository Spring Data JPA cung cấp các thao tác CRUD cho entity `Customer`. Nó kế thừa `JpaRepository` để thừa hưởng các method truy cập dữ liệu chuẩn.

```java
package com.gfg.springbootdatabaseintegration;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
}
```

### Bước 7: Customer Controller

`CustomerController` là một REST controller xử lý HTTP request cho các entity `Customer`. Nó cung cấp các endpoint cho thao tác CRUD, cho phép quản lý khách hàng qua các RESTful service.

```java
package com.gfg.springbootdatabaseintegration;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/customers")
public class CustomerController {

    @Autowired
    private CustomerRepository customerRepository;

    @GetMapping
    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    @GetMapping("/{id}")
    public Customer getCustomerById(@PathVariable Long id) {
        Optional<Customer> customer = customerRepository.findById(id);
        return customer.orElse(null);
    }

    @PostMapping
    public Customer createCustomer(@RequestBody Customer customer) {
        return customerRepository.save(customer);
    }

    @PutMapping("/{id}")
    public Customer updateCustomer(@PathVariable Long id, @RequestBody Customer updatedCustomer) {
        Optional<Customer> customer = customerRepository.findById(id);
        if (customer.isPresent()) {
            Customer existingCustomer = customer.get();
            existingCustomer.setFirstName(updatedCustomer.getFirstName());
            existingCustomer.setLastName(updatedCustomer.getLastName());
            existingCustomer.setEmail(updatedCustomer.getEmail());
            return customerRepository.save(existingCustomer);
        }
        return null;
    }

    @DeleteMapping("/{id}")
    public void deleteCustomer(@PathVariable Long id) {
        customerRepository.deleteById(id);
    }
}
```

> *Ghi chú của người dịch: khi không tìm thấy khách hàng, `getCustomerById` và `updateCustomer` trả về `null`, nên client nhận được HTTP 200 với body rỗng thay vì 404. Có thể dùng `ResponseEntity` như ở [bài 08-11](../08-spring-boot/08-11-create-rest-api.md).*

### Bước 8: Class chính

Tạo class ứng dụng Spring Boot.

```java
package com.gfg.springbootdatabaseintegration;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SpringBootDatabaseIntegrationApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringBootDatabaseIntegrationApplication.class, args);
    }

}
```

### Bước 10: Chạy ứng dụng

> *Ghi chú của người dịch: bài gốc nhảy từ Bước 8 sang Bước 10, không có Bước 9.*

Trong Spring Tool Suite (STS) hoặc IntelliJ IDEA, chạy ứng dụng của bạn:

- Nhấp chuột phải vào project
- Run As -> Spring Boot App

Giờ chạy ứng dụng và nó sẽ khởi động ở cổng 8080.

![Application Runs](https://media.geeksforgeeks.org/wp-content/uploads/20240814080345/integraterun-compressed.jpg)

**Giải thích:** ứng dụng này minh họa cách tích hợp cơ sở dữ liệu MySQL và H2 vào ứng dụng Spring Boot bằng Spring Data JPA và Hibernate. Nó thực hiện thao tác CRUD trên entity `Customer` qua REST API, trong khi Hibernate tự động ánh xạ đối tượng Java sang bảng cơ sở dữ liệu. Khi ứng dụng khởi động, log trên console xác nhận kết nối cơ sở dữ liệu đã được thiết lập thành công.
